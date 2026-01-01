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
 * API for other mods to interact with the stamina system.
 */
public class StaminaHelper {

    // ==================== SERVER SIDE ====================

    public static int getStamina(EntityPlayerMP player) {
        IStamina stamina = player.getCapability(StaminaProvider.STAMINA_CAP, null);
        return stamina != null ? stamina.getStamina() : 0;
    }

    public static int getMaxStamina(EntityPlayerMP player) {
        IStamina stamina = player.getCapability(StaminaProvider.STAMINA_CAP, null);
        return stamina != null ? stamina.getMaxStamina() : 20;
    }

    public static void setStamina(EntityPlayerMP player, int amount) {
        IStamina stamina = player.getCapability(StaminaProvider.STAMINA_CAP, null);
        if (stamina != null) {
            stamina.setStamina(amount);
            syncToClient(player);
        }
    }

    public static void setMaxStamina(EntityPlayerMP player, int maxStamina) {
        IStamina stamina = player.getCapability(StaminaProvider.STAMINA_CAP, null);
        if (stamina != null) {
            stamina.setMaxStamina(maxStamina);
            syncToClient(player);
        }
    }

    public static void increaseStamina(EntityPlayerMP player, int amount) {
        IStamina stamina = player.getCapability(StaminaProvider.STAMINA_CAP, null);
        if (stamina != null) {
            stamina.increase(amount);
            syncToClient(player);
        }
    }

    public static void decreaseStamina(EntityPlayerMP player, int amount) {
        IStamina stamina = player.getCapability(StaminaProvider.STAMINA_CAP, null);
        if (stamina != null) {
            stamina.decrease(amount);
            syncToClient(player);
        }
    }

    public static boolean spendStamina(EntityPlayerMP player, int amount) {
        IStamina stamina = player.getCapability(StaminaProvider.STAMINA_CAP, null);
        if (stamina != null && stamina.hasEnoughStamina(amount)) {
            stamina.spend(amount);
            syncToClient(player);
            return true;
        }
        return false;
    }

    public static boolean hasEnoughStamina(EntityPlayerMP player, int amount) {
        IStamina stamina = player.getCapability(StaminaProvider.STAMINA_CAP, null);
        return stamina != null && stamina.hasEnoughStamina(amount);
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

    public static int getClientStamina() {
        return ClientStaminaData.getStamina();
    }

    public static int getClientMaxStamina() {
        return ClientStaminaData.getMaxStamina();
    }

    public static boolean clientHasEnoughStamina(int amount) {
        return ClientStaminaData.getStamina() >= amount;
    }

    public static boolean isClientExhausted() {
        return ClientStaminaData.getStamina() <= 0;
    }

    // ==================== GENERIC ====================

    public static int getStamina(EntityPlayer player) {
        if (player instanceof EntityPlayerMP) {
            return getStamina((EntityPlayerMP) player);
        } else if (player instanceof EntityPlayerSP) {
            return getClientStamina();
        }
        IStamina stamina = player.getCapability(StaminaProvider.STAMINA_CAP, null);
        return stamina != null ? stamina.getStamina() : 0;
    }

    public static int getMaxStamina(EntityPlayer player) {
        if (player instanceof EntityPlayerMP) {
            return getMaxStamina((EntityPlayerMP) player);
        } else if (player instanceof EntityPlayerSP) {
            return getClientMaxStamina();
        }
        IStamina stamina = player.getCapability(StaminaProvider.STAMINA_CAP, null);
        return stamina != null ? stamina.getMaxStamina() : 20;
    }

    public static boolean hasEnoughStamina(EntityPlayer player, int amount) {
        if (player instanceof EntityPlayerMP) {
            return hasEnoughStamina((EntityPlayerMP) player, amount);
        } else if (player instanceof EntityPlayerSP) {
            return clientHasEnoughStamina(amount);
        }
        IStamina stamina = player.getCapability(StaminaProvider.STAMINA_CAP, null);
        return stamina != null && stamina.hasEnoughStamina(amount);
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
}
