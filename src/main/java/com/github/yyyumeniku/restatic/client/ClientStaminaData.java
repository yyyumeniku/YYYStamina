package com.github.yyyumeniku.restatic.client;

import com.github.yyyumeniku.restatic.config.REStaticConfig;

public final class ClientStaminaData {

    private static int stamina = 20;
    private static int maxStamina = 20;
    private static int displayTimer = 0;

    private ClientStaminaData() {}

    public static int getStamina() { return stamina; }
    public static int getMaxStamina() { return maxStamina; }

    public static void setStamina(int value) {
        if (value != stamina) displayTimer = REStaticConfig.hideDelay + 20;
        stamina = value;
    }

    public static void setMaxStamina(int value) { maxStamina = value; }

    public static void tick() {
        if (displayTimer > 0) displayTimer--;
    }

    public static boolean shouldShowBar() {
        return REStaticConfig.showStaminaBar && (!REStaticConfig.hideWhenFull || stamina < maxStamina || displayTimer > 0);
    }
}
