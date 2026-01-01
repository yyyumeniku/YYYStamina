package com.github.yyyumeniku.restatic.capability.stamina;

import com.github.yyyumeniku.restatic.config.REStaticConfig;

/**
 * Implementation of the stamina capability with quarter-point precision.
 * 
 * Stamina values are rounded to the nearest 0.25 increment for consistency.
 * Default max stamina is 10.0 (displayed as 10 icons with 4 segments each).
 */
public class Stamina implements IStamina {

    private float stamina;
    private float maxStamina;
    private int regenCooldown;
    private int regenRate;

    public Stamina() {
        this.maxStamina = 10.0f;
        this.stamina = this.maxStamina;
        this.regenCooldown = 0;
        this.regenRate = 8; // Ticks per 0.25 stamina recovery
    }
    
    /**
     * Rounds a stamina value to the nearest quarter (0.25).
     */
    private static float roundToQuarter(float value) {
        return Math.round(value * 4) / 4.0f;
    }

    @Override
    public float getStamina() {
        return stamina;
    }

    @Override
    public void setStamina(float stamina) {
        this.stamina = roundToQuarter(Math.max(0, Math.min(stamina, maxStamina)));
    }

    @Override
    public float getMaxStamina() {
        return maxStamina;
    }

    @Override
    public void setMaxStamina(float maxStamina) {
        this.maxStamina = roundToQuarter(Math.max(1.0f, maxStamina));
        if (this.stamina > this.maxStamina) {
            this.stamina = this.maxStamina;
        }
    }

    @Override
    public void spend(float amount) {
        this.stamina = roundToQuarter(Math.max(0, this.stamina - amount));
        this.regenCooldown = 40;
    }

    @Override
    public void increase(float amount) {
        this.stamina = roundToQuarter(Math.min(maxStamina, this.stamina + amount));
    }

    @Override
    public void decrease(float amount) {
        this.stamina = roundToQuarter(Math.max(0, this.stamina - amount));
    }

    @Override
    public boolean hasEnoughStamina(float amount) {
        return stamina >= amount - 0.001f; // Small epsilon for float comparison
    }

    @Override
    public boolean isExhausted() {
        return stamina <= 0.001f;
    }

    @Override
    public int getRegenCooldown() {
        return regenCooldown;
    }

    @Override
    public void setRegenCooldown(int cooldown) {
        this.regenCooldown = Math.max(0, cooldown);
    }

    @Override
    public int getRegenRate() {
        return regenRate;
    }

    @Override
    public void setRegenRate(int rate) {
        this.regenRate = Math.max(1, rate);
    }
}
