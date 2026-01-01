package com.github.yyyumeniku.restatic.api;

import com.github.yyyumeniku.restatic.capability.stamina.IStamina;
import com.github.yyyumeniku.restatic.capability.stamina.StaminaProvider;
import com.github.yyyumeniku.restatic.client.ClientStaminaData;
import com.github.yyyumeniku.restatic.event.StaminaEventHandler;
import com.github.yyyumeniku.restatic.network.PacketHandler;
import com.github.yyyumeniku.restatic.network.message.StaminaSyncMessage;

import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;

/**
 * Helper API for other mods to interact with the stamina system.
 * Provides server-side, client-side, and generic methods.
 * 
 * <h2>Stamina System Overview</h2>
 * REStatic uses a float-based stamina system with quarter-point precision.
 * <ul>
 *   <li>Values: 0.25, 0.50, 0.75, 1.0, 1.25, ... (increments of 0.25)</li>
 *   <li>Default max stamina: 10.0</li>
 *   <li>Regenerates 0.25 per tick cycle</li>
 * </ul>
 * 
 * <h2>Stamina Constants</h2>
 * Use constants for clarity:
 * <ul>
 *   <li>{@code IStamina.QUARTER} = 0.25f</li>
 *   <li>{@code IStamina.HALF} = 0.50f</li>
 *   <li>{@code IStamina.THREE_QUARTERS} = 0.75f</li>
 *   <li>{@code IStamina.FULL} = 1.0f</li>
 * </ul>
 */
public class StaminaHelper {

    // ==================== SERVER SIDE ====================

    public static float getStamina(EntityPlayerMP player) {
        IStamina stamina = player.getCapability(StaminaProvider.STAMINA_CAP, null);
        return stamina != null ? stamina.getStamina() : 0f;
    }

    public static float getMaxStamina(EntityPlayerMP player) {
        IStamina stamina = player.getCapability(StaminaProvider.STAMINA_CAP, null);
        return stamina != null ? stamina.getMaxStamina() : 10.0f;
    }

    public static void setStamina(EntityPlayerMP player, float amount) {
        IStamina stamina = player.getCapability(StaminaProvider.STAMINA_CAP, null);
        if (stamina != null) {
            stamina.setStamina(amount);
            syncToClient(player);
        }
    }

    public static void setMaxStamina(EntityPlayerMP player, float maxStamina) {
        IStamina stamina = player.getCapability(StaminaProvider.STAMINA_CAP, null);
        if (stamina != null) {
            stamina.setMaxStamina(maxStamina);
            syncToClient(player);
        }
    }

    public static void increaseStamina(EntityPlayerMP player, float amount) {
        IStamina stamina = player.getCapability(StaminaProvider.STAMINA_CAP, null);
        if (stamina != null) {
            stamina.increase(amount);
            syncToClient(player);
        }
    }

    public static void decreaseStamina(EntityPlayerMP player, float amount) {
        IStamina stamina = player.getCapability(StaminaProvider.STAMINA_CAP, null);
        if (stamina != null) {
            stamina.decrease(amount);
            syncToClient(player);
        }
    }

    public static boolean spendStamina(EntityPlayerMP player, float amount) {
        IStamina stamina = player.getCapability(StaminaProvider.STAMINA_CAP, null);
        if (stamina != null && stamina.hasEnoughStamina(amount)) {
            stamina.spend(amount);
            syncToClient(player);
            return true;
        }
        return false;
    }

    public static boolean hasEnoughStamina(EntityPlayerMP player, float amount) {
        IStamina stamina = player.getCapability(StaminaProvider.STAMINA_CAP, null);
        if (stamina == null) return false;
        return stamina.getStamina() >= amount - 0.001f;
    }

    /**
     * Integer version for backwards compatibility.
     */
    public static boolean hasEnoughStamina(EntityPlayerMP player, int amount) {
        return hasEnoughStamina(player, (float) amount);
    }

    public static boolean isExhausted(EntityPlayerMP player) {
        IStamina stamina = player.getCapability(StaminaProvider.STAMINA_CAP, null);
        return stamina != null && stamina.isExhausted();
    }

    public static void setRegenCooldown(EntityPlayerMP player, int cooldown) {
        IStamina stamina = player.getCapability(StaminaProvider.STAMINA_CAP, null);
        if (stamina != null) {
            stamina.setRegenCooldown(cooldown);
            syncToClient(player);
        }
    }

    public static void syncToClient(EntityPlayerMP player) {
        IStamina stamina = player.getCapability(StaminaProvider.STAMINA_CAP, null);
        if (stamina != null) {
            PacketHandler.INSTANCE.sendTo(new StaminaSyncMessage(
                stamina.getStamina(),
                stamina.getMaxStamina(),
                stamina.getRegenCooldown()
            ), player);
        }
    }

    // ==================== CLIENT SIDE ====================

    public static float getClientStamina() {
        return ClientStaminaData.getStamina();
    }

    public static float getClientMaxStamina() {
        return ClientStaminaData.getMaxStamina();
    }

    public static boolean clientHasEnoughStamina(float amount) {
        return ClientStaminaData.getStamina() >= amount - 0.001f;
    }

    public static boolean isClientExhausted() {
        return ClientStaminaData.getStamina() <= 0.001f;
    }
    
    public static float getClientStaminaPercentage() {
        return ClientStaminaData.getStaminaPercentage();
    }
    
    public static int getClientTotalQuarters() {
        return ClientStaminaData.getTotalQuarters();
    }

    // ==================== GENERIC ====================

    public static float getStamina(EntityPlayer player) {
        if (player instanceof EntityPlayerMP) {
            return getStamina((EntityPlayerMP) player);
        } else if (player instanceof EntityPlayerSP) {
            return getClientStamina();
        }
        IStamina stamina = player.getCapability(StaminaProvider.STAMINA_CAP, null);
        return stamina != null ? stamina.getStamina() : 0f;
    }

    public static float getMaxStamina(EntityPlayer player) {
        if (player instanceof EntityPlayerMP) {
            return getMaxStamina((EntityPlayerMP) player);
        } else if (player instanceof EntityPlayerSP) {
            return getClientMaxStamina();
        }
        IStamina stamina = player.getCapability(StaminaProvider.STAMINA_CAP, null);
        return stamina != null ? stamina.getMaxStamina() : 10.0f;
    }

    public static boolean hasEnoughStamina(EntityPlayer player, float amount) {
        if (player instanceof EntityPlayerMP) {
            return hasEnoughStamina((EntityPlayerMP) player, amount);
        } else if (player instanceof EntityPlayerSP) {
            return clientHasEnoughStamina(amount);
        }
        IStamina stamina = player.getCapability(StaminaProvider.STAMINA_CAP, null);
        if (stamina == null) return false;
        return stamina.getStamina() >= amount - 0.001f;
    }

    /**
     * Integer version for backwards compatibility.
     */
    public static boolean hasEnoughStamina(EntityPlayer player, int amount) {
        return hasEnoughStamina(player, (float) amount);
    }

    public static boolean isExhausted(EntityPlayer player) {
        if (player instanceof EntityPlayerMP) {
            return isExhausted((EntityPlayerMP) player);
        } else if (player instanceof EntityPlayerSP) {
            return isClientExhausted();
        }
        IStamina stamina = player.getCapability(StaminaProvider.STAMINA_CAP, null);
        return stamina != null && stamina.isExhausted();
    }
    
    public static float getStaminaPercentage(EntityPlayer player) {
        if (player instanceof EntityPlayerMP) {
            IStamina stamina = player.getCapability(StaminaProvider.STAMINA_CAP, null);
            return stamina != null ? stamina.getStaminaPercentage() : 0f;
        } else if (player instanceof EntityPlayerSP) {
            return getClientStaminaPercentage();
        }
        IStamina stamina = player.getCapability(StaminaProvider.STAMINA_CAP, null);
        return stamina != null ? stamina.getStaminaPercentage() : 0f;
    }
}
