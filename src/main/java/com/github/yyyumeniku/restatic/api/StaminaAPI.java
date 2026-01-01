package com.github.yyyumeniku.restatic.api;

import com.github.yyyumeniku.restatic.capability.stamina.IStamina;
import com.github.yyyumeniku.restatic.capability.stamina.StaminaProvider;
import net.minecraft.entity.player.EntityPlayer;

import javax.annotation.Nullable;

/**
 * Public API for other mods to interact with the REStatic stamina system.
 * 
 * Example usage:
 * <pre>{@code
 * // Get player's current stamina
 * int stamina = StaminaAPI.getStamina(player);
 * 
 * // Check if player has enough stamina
 * if (StaminaAPI.hasStamina(player, 5)) {
 *     StaminaAPI.consumeStamina(player, 5);
 *     // Do something that requires stamina
 * }
 * 
 * // Add stamina
 * StaminaAPI.addStamina(player, 2);
 * }</pre>
 */
public final class StaminaAPI {

    private StaminaAPI() {}

    /**
     * Gets the stamina capability from a player.
     * @param player The player
     * @return The stamina capability, or null if not present
     */
    @Nullable
    public static IStamina getStaminaCapability(EntityPlayer player) {
        if (player == null) return null;
        return player.getCapability(StaminaProvider.STAMINA_CAP, null);
    }

    /**
     * Gets the current stamina value of a player.
     * @param player The player
     * @return Current stamina, or 0 if capability not present
     */
    public static int getStamina(EntityPlayer player) {
        IStamina stamina = getStaminaCapability(player);
        return stamina != null ? stamina.getStamina() : 0;
    }

    /**
     * Gets the maximum stamina value of a player.
     * @param player The player
     * @return Max stamina, or 0 if capability not present
     */
    public static int getMaxStamina(EntityPlayer player) {
        IStamina stamina = getStaminaCapability(player);
        return stamina != null ? stamina.getMaxStamina() : 0;
    }

    /**
     * Sets the stamina value of a player.
     * @param player The player
     * @param amount The stamina value to set
     */
    public static void setStamina(EntityPlayer player, int amount) {
        IStamina stamina = getStaminaCapability(player);
        if (stamina != null) {
            stamina.setStamina(amount);
        }
    }

    /**
     * Consumes stamina from a player.
     * @param player The player
     * @param amount The amount to consume
     * @return true if stamina was consumed, false if not enough stamina or capability not present
     */
    public static boolean consumeStamina(EntityPlayer player, int amount) {
        IStamina stamina = getStaminaCapability(player);
        if (stamina != null && stamina.hasEnoughStamina(amount)) {
            stamina.spend(amount);
            return true;
        }
        return false;
    }

    /**
     * Adds stamina to a player.
     * @param player The player
     * @param amount The amount to add
     */
    public static void addStamina(EntityPlayer player, int amount) {
        IStamina stamina = getStaminaCapability(player);
        if (stamina != null) {
            stamina.increase(amount);
        }
    }

    /**
     * Checks if a player has at least the specified amount of stamina.
     * @param player The player
     * @param amount The amount to check
     * @return true if player has enough stamina, false otherwise
     */
    public static boolean hasStamina(EntityPlayer player, int amount) {
        IStamina stamina = getStaminaCapability(player);
        return stamina != null && stamina.hasEnoughStamina(amount);
    }

    /**
     * Checks if a player is exhausted (0 stamina).
     * @param player The player
     * @return true if exhausted, false otherwise
     */
    public static boolean isExhausted(EntityPlayer player) {
        IStamina stamina = getStaminaCapability(player);
        return stamina != null && stamina.isExhausted();
    }

    /**
     * Sets the regeneration cooldown for a player.
     * @param player The player
     * @param ticks Cooldown in ticks
     */
    public static void setRegenCooldown(EntityPlayer player, int ticks) {
        IStamina stamina = getStaminaCapability(player);
        if (stamina != null) {
            stamina.setRegenCooldown(ticks);
        }
    }

    /**
     * Gets the regeneration cooldown for a player.
     * @param player The player
     * @return Cooldown in ticks, or 0 if capability not present
     */
    public static int getRegenCooldown(EntityPlayer player) {
        IStamina stamina = getStaminaCapability(player);
        return stamina != null ? stamina.getRegenCooldown() : 0;
    }
}
