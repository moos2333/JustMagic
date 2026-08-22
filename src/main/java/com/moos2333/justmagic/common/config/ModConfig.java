package com.moos2333.justmagic.common.config;

import net.minecraftforge.common.config.Config;
import net.minecraftforge.common.config.ConfigManager;
import net.minecraftforge.fml.client.event.ConfigChangedEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import java.io.File;

@Config(modid = "justmagic", name = "justmagic")
public class ModConfig {
    @Config.RangeInt(min = 1, max = 50)
    public static int baseManaCost = 10;

    @Config.RangeInt(min = 1, max = 5)
    public static int selfManaCostMultiplier = 2;

    @Config.RangeDouble(min = 0.5, max = 50.0)
    public static float baseDamage = 10.0f;

    @Config.RangeDouble(min = 10.0, max = 500.0)
    public static float baseMaxMana = 100.0f;

    @Config.RangeDouble(min = 1.0, max = 50.0)
    public static float baseManaRegen = 10.0f;

    @Config.RangeDouble(min = 10.0, max = 200.0)
    public static float baseBattleMaxMana = 80.0f;

    @Config.RangeDouble(min = 1.0, max = 30.0)
    public static float baseBattleManaRegen = 8.0f;

    @Config.RangeInt(min = 20, max = 300)
    public static int combatWindowDuration = 100;

    @Config.RangeInt(min = 10, max = 200)
    public static int overloadCooldown = 60;

    @Config.RangeInt(min = 1, max = 20)
    public static int overloadHealthCost = 4;

    @Config.RangeInt(min = 1, max = 30)
    public static int selfBaseDuration = 5;

    @Config.RangeInt(min = 0, max = 30)
    public static int amplifyDurationBonus = 2;

    @Config.RangeInt(min = 0, max = 20)
    public static int efficientReduction = 5;

    public static void init(File configFile) {}

    @Mod.EventBusSubscriber(modid = "justmagic")
    public static class ConfigHandler {
        @SubscribeEvent
        public static void onConfigChanged(ConfigChangedEvent.OnConfigChangedEvent event) {
            if (event.getModID().equals("justmagic")) {
                ConfigManager.sync("justmagic", Config.Type.INSTANCE);
            }
        }
    }
}