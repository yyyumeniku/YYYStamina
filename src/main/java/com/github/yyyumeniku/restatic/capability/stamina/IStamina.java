package com.github.yyyumeniku.restatic.capability.stamina;

/**
 * Interface for the stamina capability.
 * 
 * Stamina uses a float-based system with quarter-point precision (0.25 increments).
 * Valid stamina values: 0, 0.25, 0.50, 0.75, 1.0, 1.25, ... up to maxStamina.
 * 
 * The default max stamina is 10.0, represented visually as 10 icons with 4 segments each.
 */
public interface IStamina {
    /**
     * Gets the current stamina value.
     * @return Current stamina as a float (0.0 to maxStamina)
     */
    float getStamina();
    
    /**
     * Sets the stamina value. Will be clamped between 0 and maxStamina,
     * and rounded to the nearest quarter (0.25).
     * @param stamina The stamina value to set
     */
    void setStamina(float stamina);
    
    /**
     * Gets the maximum stamina value.
     * @return Maximum stamina
     */
    float getMaxStamina();
    
    /**
     * Sets the maximum stamina value.
     * @param maxStamina The maximum stamina (minimum 1.0)
     */
    void setMaxStamina(float maxStamina);
    
    /**
     * Spends stamina and triggers regeneration cooldown.
     * @param amount Amount to spend
     */
    void spend(float amount);
    
    /**
     * Increases stamina without affecting cooldown.
     * @param amount Amount to increase
     */
    void increase(float amount);
    
    /**
     * Decreases stamina without affecting cooldown.
     * @param amount Amount to decrease
     */
    void decrease(float amount);
    
    /**
     * Checks if the player has at least the specified stamina.
     * @param amount Amount to check
     * @return true if current stamina >= amount
     */
    boolean hasEnoughStamina(float amount);
    
    /**
     * Checks if stamina is depleted (0 or below).
     * @return true if exhausted
     */
    boolean isExhausted();
    
    /**
     * Gets the regeneration cooldown in ticks.
     * @return Cooldown ticks remaining
     */
    int getRegenCooldown();
    
    /**
     * Sets the regeneration cooldown.
     * @param cooldown Cooldown in ticks
     */
    void setRegenCooldown(int cooldown);
    
    /**
     * Gets the regeneration rate (ticks per 0.25 stamina recovery).
     * @return Ticks between regeneration
     */
    int getRegenRate();
    
    /**
     * Sets the regeneration rate.
     * @param rate Ticks between regeneration
     */
    void setRegenRate(int rate);
    
    // ==================== QUARTER-BASED HELPER METHODS ====================
    
    /**
     * Stamina unit constant: one quarter (0.25).
     */
    float QUARTER = 0.25f;
    
    /**
     * Stamina unit constant: half (0.50).
     */
    float HALF = 0.50f;
    
    /**
     * Stamina unit constant: three quarters (0.75).
     */
    float THREE_QUARTERS = 0.75f;
    
    /**
     * Stamina unit constant: full point (1.0).
     */
    float FULL = 1.0f;
    
    /**
     * Gets the stamina as a percentage (0.0 to 1.0).
     * @return Stamina percentage
     */
    default float getStaminaPercentage() {
        return getMaxStamina() > 0 ? getStamina() / getMaxStamina() : 0f;
    }
    
    /**
     * Gets the number of full stamina points.
     * @return Full points (floor of stamina)
     */
    default int getFullPoints() {
        return (int) getStamina();
    }
    
    /**
     * Gets the fractional part of stamina (0.0, 0.25, 0.50, or 0.75).
     * @return Fractional stamina
     */
    default float getFractionalPart() {
        return getStamina() - getFullPoints();
    }
    
    /**
     * Gets the number of quarter segments in the current stamina.
     * Useful for rendering: 4 quarters = 1 full icon.
     * @return Total quarters (0 to maxStamina * 4)
     */
    default int getTotalQuarters() {
        return Math.round(getStamina() * 4);
    }
}
