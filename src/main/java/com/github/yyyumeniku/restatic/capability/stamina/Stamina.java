package com.github.yyyumeniku.restatic.capability.stamina;

import com.github.yyyumeniku.restatic.config.REStaticConfig;

public class Stamina implements IStamina {

    private int stamina;
    private int maxStamina;
    private int regenCooldown;
    private int regenRate;

    public Stamina() {
        this.maxStamina = 20;
        this.stamina = this.maxStamina;
        this.regenCooldown = 0;
        this.regenRate = 8;
    }

    @Override
    public int getStamina() {
        return stamina;
    }

    @Override
    public void setStamina(int stamina) {
        this.stamina = Math.max(0, Math.min(stamina, maxStamina));
    }

    @Override
    public int getMaxStamina() {
        return maxStamina;
    }

    @Override
    public void setMaxStamina(int maxStamina) {
        this.maxStamina = Math.max(1, maxStamina);
        if (this.stamina > this.maxStamina) {
            this.stamina = this.maxStamina;
        }
    }

    @Override
    public void spend(int amount) {
        this.stamina = Math.max(0, this.stamina - amount);
        this.regenCooldown = 40;
    }

    @Override
    public void increase(int amount) {
        this.stamina = Math.min(maxStamina, this.stamina + amount);
    }

    @Override
    public void decrease(int amount) {
        this.stamina = Math.max(0, this.stamina - amount);
    }

    @Override
    public boolean hasEnoughStamina(int amount) {
        return stamina >= amount;
    }

    @Override
    public boolean isExhausted() {
        return stamina <= 0;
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
