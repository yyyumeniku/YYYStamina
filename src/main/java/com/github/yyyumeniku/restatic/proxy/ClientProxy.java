package com.github.yyyumeniku.restatic.proxy;

import com.github.yyyumeniku.restatic.client.gui.StaminaBarGui;

import net.minecraft.client.Minecraft;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;

public class ClientProxy extends CommonProxy {

    @Override
    public void init(FMLInitializationEvent event) {
        super.init(event);
        MinecraftForge.EVENT_BUS.register(new StaminaBarGui(Minecraft.getMinecraft()));
    }
}
