package dev.betterhitreg;

import net.minecraftforge.common.config.Configuration;

import java.io.File;

public class Config {
    private static Configuration cfg;

    public static boolean enabled = true;
    public static boolean sound = true;
    public static boolean playersOnly = false;
    public static boolean alertDelays = false;

    public static void load(File file) {
        cfg = new Configuration(file);
        sync();
    }

    private static void sync() {
        enabled = cfg.getBoolean("enabled", "general", true, "Register hits instantly on your client");
        sound = cfg.getBoolean("sound", "general", true, "Play the hurt sound instantly too");
        playersOnly = cfg.getBoolean("playersOnly", "general", false, "Only predict hits on other players");
        alertDelays = cfg.getBoolean("alertDelays", "general", false, "Chat message with how many ms the server took to confirm each hit");
        if (cfg.hasChanged()) cfg.save();
    }

    public static void set(String key, boolean value) {
        cfg.get("general", key, value).set(value);
        cfg.save();
        sync();
    }
}
