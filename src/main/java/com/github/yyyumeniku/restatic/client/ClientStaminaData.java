package com.github.yyyumeniku.restatic.client;

import com.github.yyyumeniku.restatic.config.REStaticConfig;
import net.minecraft.client.Minecraft;

/**
 * Client-side stamina data storage.
 * Uses float-based values with quarter-point precision (0.25 increments).
 */
public final class ClientStaminaData {

    private static float stamina = 10.0f;
    private static float maxStamina = 10.0f;
    private static float prevStamina = 10.0f; // For animation
    private static float displayStamina = 10.0f; // Animated display value
    private static int displayTimer = 0;
    private static final float ANIMATION_SPEED = 0.15f; // How fast the animation catches up

    private ClientStaminaData() {}

    public static float getStamina() { return stamina; }
    public static float getMaxStamina() { return maxStamina; }
    public static float getPrevStamina() { return prevStamina; }
    public static float getDisplayStamina() { return displayStamina; }

    public static void setStamina(float value) {
        if (Math.abs(value - stamina) > 0.001f) {
            displayTimer = REStaticConfig.hideDelay + 20;
            prevStamina = stamina; // Store previous for animation
        }
        stamina = value;
    }

    public static void setMaxStamina(float value) { maxStamina = value; }

    public static void tick() {
        if (displayTimer > 0) displayTimer--;
        
        // Animate displayStamina towards actual stamina
        if (Math.abs(displayStamina - stamina) > 0.01f) {
            displayStamina += (stamina - displayStamina) * ANIMATION_SPEED;
        } else {
            displayStamina = stamina;
        }
    }

    public static boolean shouldShowBar() {
        // Don't show in creative mode
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player != null && mc.player.isCreative()) {
            return false;
        }
        return REStaticConfig.showStaminaBar && (!REStaticConfig.hideWhenFull || stamina < maxStamina - 0.001f || displayTimer > 0);
    }
    
    /**
     * Gets the stamina as a percentage (0.0 to 1.0).
     */
    public static float getStaminaPercentage() {
        return maxStamina > 0 ? stamina / maxStamina : 0f;
    }
    
    /**
     * Gets the total number of quarter segments in current stamina.
     * Useful for rendering: 4 quarters = 1 full icon.
     */
    public static int getTotalQuarters() {
        return Math.round(stamina * 4);
    }
    
    /**
     * Gets the total number of quarter segments in max stamina.
     */
    public static int getMaxQuarters() {
        return Math.round(maxStamina * 4);
    }
}
