package dev.betterhitreg;

import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;

import java.util.Arrays;
import java.util.List;

public class HitregCommand extends CommandBase {
    private static final String[] KEYS = {"toggle", "sound", "playersonly", "alertdelays", "status"};

    @Override
    public String getCommandName() {
        return "hitreg";
    }

    @Override
    public String getCommandUsage(ICommandSender sender) {
        return "/hitreg <toggle|sound|playersonly|alertdelays|status>";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean canCommandSenderUseCommand(ICommandSender sender) {
        return true;
    }

    @Override
    public void processCommand(ICommandSender sender, String[] args) throws CommandException {
        String a = args.length == 0 ? "status" : args[0].toLowerCase();
        switch (a) {
            case "toggle":
                Config.set("enabled", !Config.enabled);
                msg(sender, "custom hitreg " + state(Config.enabled));
                break;
            case "sound":
                Config.set("sound", !Config.sound);
                msg(sender, "instant hurt sound " + state(Config.sound));
                break;
            case "playersonly":
                Config.set("playersOnly", !Config.playersOnly);
                msg(sender, "players only " + state(Config.playersOnly));
                break;
            case "alertdelays":
                Config.set("alertDelays", !Config.alertDelays);
                msg(sender, "alert delays " + state(Config.alertDelays));
                break;
            default:
                msg(sender, "custom hitreg " + state(Config.enabled)
                        + "§7, sound " + state(Config.sound)
                        + "§7, players only " + state(Config.playersOnly)
                        + "§7, alert delays " + state(Config.alertDelays));
                msg(sender, "usage: " + getCommandUsage(sender));
        }
    }

    @Override
    public List<String> addTabCompletionOptions(ICommandSender sender, String[] args, BlockPos pos) {
        return args.length == 1 ? getListOfStringsMatchingLastWord(args, KEYS) : null;
    }

    private static String state(boolean b) {
        return b ? "§aon§7" : "§coff§7";
    }

    private static void msg(ICommandSender s, String text) {
        s.addChatMessage(new ChatComponentText("§8[§bHitreg§8] §7" + text));
    }
}
