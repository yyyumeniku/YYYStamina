package com.github.yyyumeniku.restatic.event;

import com.github.yyyumeniku.restatic.capability.stamina.StaminaProvider;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class CapabilityHandler {

    @SubscribeEvent
    public void onAttachCapabilities(AttachCapabilitiesEvent<Entity> event) {
        if (event.getObject() instanceof EntityPlayer) {
            if (!event.getObject().hasCapability(StaminaProvider.STAMINA_CAP, null)) {
                event.addCapability(StaminaProvider.NAME, new StaminaProvider());
            }
        }
    }
}
