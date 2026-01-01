package com.github.yyyumeniku.restatic.event;

import com.github.yyyumeniku.restatic.capability.stamina.IStamina;
import com.github.yyyumeniku.restatic.capability.stamina.StaminaProvider;
import com.github.yyyumeniku.restatic.config.REStaticConfig;
import com.github.yyyumeniku.restatic.network.PacketHandler;
import com.github.yyyumeniku.restatic.network.message.StaminaSyncMessage;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerRespawnEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerChangedDimensionEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class StaminaEventHandler {

    private static final Map<UUID, int[]> playerCounters = new HashMap<>();

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        EntityPlayer player = event.player;
        if (player.world.isRemote) return;

        IStamina stamina = player.getCapability(StaminaProvider.STAMINA_CAP, null);
        if (stamina == null) return;

        UUID id = player.getUniqueID();
        int[] counters = playerCounters.computeIfAbsent(id, k -> new int[2]);
        boolean changed = false;
        boolean exhausted = stamina.isExhausted();

        // Prevent sprinting when exhausted
        if (exhausted && player.isSprinting()) {
            player.setSprinting(false);
        }

        // Sprint stamina consumption - now uses 0.25 (quarter) increments
        if (REStaticConfig.sprintingConsumesStamina && player.isSprinting()) {
            if (++counters[0] >= REStaticConfig.sprintingConsumptionRate) {
                counters[0] = 0;
                float cost = REStaticConfig.sprintingStaminaCost * IStamina.QUARTER; // Convert to quarter-based
                if (stamina.hasEnoughStamina(cost)) {
                    stamina.spend(cost);
                    changed = true;
                } else if (REStaticConfig.stopSprintingWhenExhausted) {
                    player.setSprinting(false);
                }
            }
        } else {
            counters[0] = 0;
        }

        // Regeneration - regenerates 0.25 (quarter) per tick cycle
        if (stamina.getRegenCooldown() > 0) {
            stamina.setRegenCooldown(stamina.getRegenCooldown() - 1);
            changed = true;
        } else if (stamina.getStamina() < stamina.getMaxStamina() && 
                   player.getFoodStats().getFoodLevel() >= 6) {
            if (++counters[1] >= stamina.getRegenRate()) {
                counters[1] = 0;
                stamina.increase(IStamina.QUARTER); // Regenerate 0.25 per cycle
                changed = true;
            }
        } else {
            counters[1] = 0;
        }

        if (changed && player instanceof EntityPlayerMP) {
            syncStaminaToClient((EntityPlayerMP) player);
        }
    }

    @SubscribeEvent
    public void onPlayerLoggedIn(PlayerLoggedInEvent event) {
        if (event.player instanceof EntityPlayerMP) {
            syncStaminaToClient((EntityPlayerMP) event.player);
        }
    }

    @SubscribeEvent
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        if (event.player instanceof EntityPlayerMP) {
            playerCounters.remove(event.player.getUniqueID());
            syncStaminaToClient((EntityPlayerMP) event.player);
        }
    }

    @SubscribeEvent
    public void onPlayerChangedDimension(PlayerChangedDimensionEvent event) {
        if (event.player instanceof EntityPlayerMP) {
            syncStaminaToClient((EntityPlayerMP) event.player);
        }
    }

    public static void syncStaminaToClient(EntityPlayerMP player) {
        IStamina stamina = player.getCapability(StaminaProvider.STAMINA_CAP, null);
        if (stamina != null) {
            PacketHandler.INSTANCE.sendTo(new StaminaSyncMessage(
                stamina.getStamina(), stamina.getMaxStamina(), stamina.getRegenCooldown()
            ), player);
        }
    }
}
