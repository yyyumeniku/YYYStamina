package com.github.yyyumeniku.restatic.config;

import com.github.yyyumeniku.restatic.Tags;
import net.minecraftforge.common.config.Config;
import net.minecraftforge.common.config.ConfigManager;
import net.minecraftforge.fml.client.event.ConfigChangedEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Config(modid = Tags.MOD_ID)
@Config.LangKey("config.restatic.title")
public class REStaticConfig {

    @Config.Comment("Enable stamina consumption while sprinting.")
    public static boolean sprintingConsumesStamina = true;

    @Config.Comment("Stamina cost per tick while sprinting.")
    @Config.RangeInt(min = 1, max = 20)
    public static int sprintingStaminaCost = 1;

    @Config.Comment("Ticks between stamina consumption while sprinting.")
    @Config.RangeInt(min = 1, max = 100)
    public static int sprintingConsumptionRate = 20;

    @Config.Comment("Stop sprinting when exhausted.")
    public static boolean stopSprintingWhenExhausted = true;

    @Config.Comment("Show stamina bar HUD.")
    public static boolean showStaminaBar = true;

    @Config.Comment("X offset for stamina bar.")
    public static int staminaBarOffsetX = 0;

    @Config.Comment("Y offset for stamina bar.")
    public static int staminaBarOffsetY = 0;

    @Config.Comment("Automatically adjust stamina bar position when mods with conflicting HUD elements are detected (e.g. Tough as Nails, Simple Difficulty, Rustic).")
    public static boolean modCompatibility = true;

    @Config.Comment("Hide bar when stamina is full.")
    public static boolean hideWhenFull = false;

    @Config.Comment("Ticks to display bar after becoming full.")
    @Config.RangeInt(min = 0, max = 200)
    public static int hideDelay = 40;

    @Config.Comment("Slow down walking when exhausted (0 stamina).")
    public static boolean slowWhenExhausted = true;

    @Config.Comment("Walking speed multiplier when exhausted (0.0-1.0).")
    @Config.RangeDouble(min = 0.1, max = 1.0)
    public static double exhaustedSpeedMultiplier = 0.5;

    @Config.Comment("Prevent sprinting from draining hunger.")
    public static boolean preventSprintHungerDrain = true;

    @Mod.EventBusSubscriber(modid = Tags.MOD_ID)
    public static class ConfigSyncHandler {
        @SubscribeEvent
        public static void onConfigChanged(ConfigChangedEvent.OnConfigChangedEvent event) {
            if (event.getModID().equals(Tags.MOD_ID)) {
                ConfigManager.sync(Tags.MOD_ID, Config.Type.INSTANCE);
            }
        }
    }
}
