package com.github.yyyumeniku.restatic.api;

import com.github.yyyumeniku.restatic.capability.stamina.IStamina;
import com.github.yyyumeniku.restatic.capability.stamina.StaminaProvider;
import net.minecraft.entity.player.EntityPlayer;

import javax.annotation.Nullable;

/**
 * Public API for other mods to interact with the REStatic stamina system.
 * 
 * <h2>Stamina System Overview</h2>
 * REStatic uses a float-based stamina system with quarter-point precision (0.25 increments).
 * <ul>
 *   <li>Default max stamina: 10.0 (displayed as 10 icons)</li>
 *   <li>Each icon represents 1.0 stamina point</li>
 *   <li>Each point can be divided into 4 quarters: 0.25, 0.50, 0.75, 1.0</li>
 *   <li>Stamina regenerates at 0.25 per tick cycle (configurable rate)</li>
 * </ul>
 * 
 * <h2>Stamina Constants</h2>
 * Use {@link IStamina} constants for clarity:
 * <ul>
 *   <li>{@code IStamina.QUARTER} = 0.25f</li>
 *   <li>{@code IStamina.HALF} = 0.50f</li>
 *   <li>{@code IStamina.THREE_QUARTERS} = 0.75f</li>
 *   <li>{@code IStamina.FULL} = 1.0f</li>
 * </ul>
 * 
 * <h2>Example Usage</h2>
 * <pre>{@code
 * // Get player's current stamina
 * float stamina = StaminaAPI.getStamina(player);
 * 
 * // Check if player has enough stamina for an action (0.5 stamina cost)
 * if (StaminaAPI.hasStamina(player, IStamina.HALF)) {
 *     StaminaAPI.consumeStamina(player, IStamina.HALF);
 *     // Perform action
 * }
 * 
 * // Add stamina (e.g., from a potion)
 * StaminaAPI.addStamina(player, 2.0f); // Add 2 full points
 * 
 * // Get stamina as percentage
 * float percentage = StaminaAPI.getStaminaPercentage(player); // 0.0 to 1.0
 * 
 * // Modify max stamina
 * StaminaAPI.setMaxStamina(player, 15.0f); // Increase max to 15
 * }</pre>
 */
public final class StaminaAPI {

    private StaminaAPI() {}

    // ==================== CAPABILITY ACCESS ====================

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

    // ==================== STAMINA GETTERS ====================

    /**
     * Gets the current stamina value of a player.
     * @param player The player
     * @return Current stamina (float), or 0 if capability not present
     */
    public static float getStamina(EntityPlayer player) {
        IStamina stamina = getStaminaCapability(player);
        return stamina != null ? stamina.getStamina() : 0f;
    }

    /**
     * Gets the maximum stamina value of a player.
     * @param player The player
     * @return Max stamina (float), or 0 if capability not present
     */
    public static float getMaxStamina(EntityPlayer player) {
        IStamina stamina = getStaminaCapability(player);
        return stamina != null ? stamina.getMaxStamina() : 0f;
    }

    /**
     * Gets the stamina as a percentage (0.0 to 1.0).
     * @param player The player
     * @return Stamina percentage, or 0 if capability not present
     */
    public static float getStaminaPercentage(EntityPlayer player) {
        IStamina stamina = getStaminaCapability(player);
        return stamina != null ? stamina.getStaminaPercentage() : 0f;
    }

    /**
     * Gets the number of full stamina points (floor of current stamina).
     * @param player The player
     * @return Full points, or 0 if capability not present
     */
    public static int getFullPoints(EntityPlayer player) {
        IStamina stamina = getStaminaCapability(player);
        return stamina != null ? stamina.getFullPoints() : 0;
    }

    /**
     * Gets the fractional part of stamina (0.0, 0.25, 0.50, or 0.75).
     * @param player The player
     * @return Fractional stamina, or 0 if capability not present
     */
    public static float getFractionalPart(EntityPlayer player) {
        IStamina stamina = getStaminaCapability(player);
        return stamina != null ? stamina.getFractionalPart() : 0f;
    }

    /**
     * Gets the total number of quarter segments in current stamina.
     * Useful for precise calculations: 4 quarters = 1 full point.
     * @param player The player
     * @return Total quarters, or 0 if capability not present
     */
    public static int getTotalQuarters(EntityPlayer player) {
        IStamina stamina = getStaminaCapability(player);
        return stamina != null ? stamina.getTotalQuarters() : 0;
    }

    // ==================== STAMINA SETTERS ====================

    /**
     * Sets the stamina value of a player.
     * Value will be clamped between 0 and maxStamina, and rounded to nearest quarter.
     * @param player The player
     * @param amount The stamina value to set
     */
    public static void setStamina(EntityPlayer player, float amount) {
        IStamina stamina = getStaminaCapability(player);
        if (stamina != null) {
            stamina.setStamina(amount);
        }
    }

    /**
     * Sets the maximum stamina value of a player.
     * @param player The player
     * @param maxStamina The maximum stamina (minimum 1.0)
     */
    public static void setMaxStamina(EntityPlayer player, float maxStamina) {
        IStamina stamina = getStaminaCapability(player);
        if (stamina != null) {
            stamina.setMaxStamina(maxStamina);
        }
    }

    // ==================== STAMINA OPERATIONS ====================

    /**
     * Consumes stamina from a player and triggers regeneration cooldown.
     * @param player The player
     * @param amount The amount to consume
     * @return true if stamina was consumed, false if not enough stamina or capability not present
     */
    public static boolean consumeStamina(EntityPlayer player, float amount) {
        IStamina stamina = getStaminaCapability(player);
        if (stamina != null && stamina.hasEnoughStamina(amount)) {
            stamina.spend(amount);
            return true;
        }
        return false;
    }

    /**
     * Adds stamina to a player without affecting cooldown.
     * @param player The player
     * @param amount The amount to add
     */
    public static void addStamina(EntityPlayer player, float amount) {
        IStamina stamina = getStaminaCapability(player);
        if (stamina != null) {
            stamina.increase(amount);
        }
    }

    /**
     * Removes stamina from a player without affecting cooldown.
     * Unlike consumeStamina, this does not trigger regeneration delay.
     * @param player The player
     * @param amount The amount to remove
     */
    public static void removeStamina(EntityPlayer player, float amount) {
        IStamina stamina = getStaminaCapability(player);
        if (stamina != null) {
            stamina.decrease(amount);
        }
    }

    // ==================== STAMINA CHECKS ====================

    /**
     * Checks if a player has at least the specified amount of stamina (float version).
     * Returns TRUE only if player's current stamina >= amount.
     * Returns FALSE if current stamina < amount or capability not present.
     * 
     * @param player The player
     * @param amount The amount to check (float for quarter-point precision)
     * @return true if player has enough stamina, false otherwise
     */
    public static boolean hasStamina(EntityPlayer player, float amount) {
        IStamina stamina = getStaminaCapability(player);
        if (stamina == null) return false;
        return stamina.getStamina() >= amount - 0.001f; // Direct comparison with epsilon
    }

    /**
     * Checks if a player has at least the specified amount of stamina (int version).
     * Provided for backwards compatibility with mods using integer stamina values.
     * Returns TRUE only if player's current stamina >= amount.
     * Returns FALSE if current stamina < amount or capability not present.
     * 
     * @param player The player
     * @param amount The amount to check (integer, will be compared as float)
     * @return true if player has enough stamina, false otherwise
     */
    public static boolean hasStamina(EntityPlayer player, int amount) {
        return hasStamina(player, (float) amount);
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
     * Checks if stamina is full.
     * @param player The player
     * @return true if stamina equals max stamina
     */
    public static boolean isFull(EntityPlayer player) {
        IStamina stamina = getStaminaCapability(player);
        return stamina != null && stamina.getStamina() >= stamina.getMaxStamina() - 0.001f;
    }

    // ==================== REGENERATION CONTROL ====================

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

    /**
     * Sets the regeneration rate (ticks per 0.25 stamina recovery).
     * Lower values = faster regeneration.
     * @param player The player
     * @param rate Ticks between regeneration (minimum 1)
     */
    public static void setRegenRate(EntityPlayer player, int rate) {
        IStamina stamina = getStaminaCapability(player);
        if (stamina != null) {
            stamina.setRegenRate(rate);
        }
    }

    /**
     * Gets the regeneration rate (ticks per 0.25 stamina recovery).
     * @param player The player
     * @return Ticks between regeneration, or 0 if capability not present
     */
    public static int getRegenRate(EntityPlayer player) {
        IStamina stamina = getStaminaCapability(player);
        return stamina != null ? stamina.getRegenRate() : 0;
    }
}
