package dev.betterhitreg;

import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

@Mod(modid = BetterHitreg.MODID, name = "BetterHitreg", version = "1.0.8",
        clientSideOnly = true, acceptedMinecraftVersions = "[1.8.9]")
public class BetterHitreg {
    public static final String MODID = "betterhitreg";

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent e) {
        Config.load(e.getSuggestedConfigurationFile());
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent e) {
        MinecraftForge.EVENT_BUS.register(new HitregHandler());
        ClientCommandHandler.instance.registerCommand(new HitregCommand());
    }
}
