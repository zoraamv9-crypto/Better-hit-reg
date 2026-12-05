package dev.betterhitreg;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

import java.lang.reflect.Method;

/**
 * When you left-click an entity that the server would accept a hit on, play the hurt
 * flash + hurt sound immediately. When the server's own hurt sound arrives shortly
 * after, it is swallowed so the hit isn't doubled.
 */
public class HitregHandler {
    private static final Minecraft mc = Minecraft.getMinecraft();

    private static Method getHurtSound;
    private static Method getSoundVolume;
    private static Method getSoundPitch;
    private static boolean reflectionTried;

    private int pendingId = -1;
    private long pendingAt;
    private boolean playingOwnSound;

    @SubscribeEvent
    public void onMouse(MouseEvent e) {
        if (!Config.enabled || e.button != 0 || !e.buttonstate) return;
        if (mc.currentScreen != null || !mc.inGameHasFocus) return;
        if (mc.thePlayer == null || mc.theWorld == null || mc.playerController == null) return;
        if (mc.playerController.isSpectatorMode()) return;

        MovingObjectPosition mop = mc.objectMouseOver;
        if (mop == null || mop.typeOfHit != MovingObjectPosition.MovingObjectType.ENTITY) return;
        if (!(mop.entityHit instanceof EntityLivingBase) || mop.entityHit instanceof EntityArmorStand) return;

        EntityLivingBase t = (EntityLivingBase) mop.entityHit;
        if (t == mc.thePlayer || t.isDead || t.getHealth() <= 0.0F) return;
        if (Config.playersOnly && !(t instanceof EntityPlayer)) return;
        if (t instanceof EntityPlayer && ((EntityPlayer) t).capabilities.disableDamage) return;
        // Same rule the server uses: no damage while still in the invulnerability window.
        if ((float) t.hurtResistantTime > (float) t.maxHurtResistantTime / 2.0F) return;

        predict(t);
    }

    private void predict(EntityLivingBase t) {
        t.hurtResistantTime = t.maxHurtResistantTime;
        t.maxHurtTime = 10;
        t.hurtTime = t.maxHurtTime;
        t.attackedAtYaw = 0.0F;
        t.limbSwingAmount = 1.5F;

        pendingId = t.getEntityId();
        pendingAt = System.currentTimeMillis();

        if (!Config.sound) return;
        initReflection();
        String name = invokeString(getHurtSound, t);
        if (name == null) return;
        float vol = invokeFloat(getSoundVolume, t, 1.0F);
        float pitch = invokeFloat(getSoundPitch, t, 1.0F);
        playingOwnSound = true;
        try {
            mc.getSoundHandler().playSound(new PositionedSoundRecord(new ResourceLocation(name), vol, pitch,
                    (float) t.posX, (float) t.posY, (float) t.posZ));
        } finally {
            playingOwnSound = false;
        }
    }

    @SubscribeEvent
    public void onSound(PlaySoundEvent e) {
        if (playingOwnSound || pendingId < 0 || e.sound == null || e.name == null) return;
        long age = System.currentTimeMillis() - pendingAt;
        if (age > 1500L) {
            pendingId = -1;
            return;
        }
        if (!Config.sound || !e.name.contains("hurt")) return;
        Entity t = mc.theWorld == null ? null : mc.theWorld.getEntityByID(pendingId);
        if (t == null) return;
        double dx = e.sound.getXPosF() - t.posX;
        double dy = e.sound.getYPosF() - t.posY;
        double dz = e.sound.getZPosF() - t.posZ;
        if (dx * dx + dy * dy + dz * dz > 9.0D) return;

        e.result = null; // swallow the server's duplicate
        pendingId = -1;
        if (Config.alertDelays && mc.thePlayer != null) {
            mc.thePlayer.addChatMessage(new ChatComponentText(
                    "§8[§bHitreg§8] §7server confirmed hit after §f" + age + "ms"));
        }
    }

    private static void initReflection() {
        if (reflectionTried) return;
        reflectionTried = true;
        try {
            getHurtSound = ReflectionHelper.findMethod(EntityLivingBase.class, null,
                    new String[]{"getHurtSound", "func_70621_aR"});
            getSoundVolume = ReflectionHelper.findMethod(EntityLivingBase.class, null,
                    new String[]{"getSoundVolume", "func_70599_aP"});
            getSoundPitch = ReflectionHelper.findMethod(EntityLivingBase.class, null,
                    new String[]{"getSoundPitch", "func_70647_i"});
        } catch (Throwable ignored) {
            // leave whatever failed null; the sound simply won't be predicted
        }
    }

    private static String invokeString(Method m, Object o) {
        if (m == null) return null;
        try {
            Object r = m.invoke(o);
            return r instanceof String ? (String) r : null;
        } catch (Throwable t) {
            return null;
        }
    }

    private static float invokeFloat(Method m, Object o, float def) {
        if (m == null) return def;
        try {
            Object r = m.invoke(o);
            return r instanceof Float ? (Float) r : def;
        } catch (Throwable t) {
            return def;
        }
    }
}
