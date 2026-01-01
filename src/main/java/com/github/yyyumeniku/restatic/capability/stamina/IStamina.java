package com.github.yyyumeniku.restatic.capability.stamina;

public interface IStamina {
    int getStamina();
    void setStamina(int stamina);
    int getMaxStamina();
    void setMaxStamina(int maxStamina);
    void spend(int amount);
    void increase(int amount);
    void decrease(int amount);
    boolean hasEnoughStamina(int amount);
    boolean isExhausted();
    int getRegenCooldown();
    void setRegenCooldown(int cooldown);
    int getRegenRate();
    void setRegenRate(int rate);
}
