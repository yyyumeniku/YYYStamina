package com.github.yyyumeniku.restatic;

import com.github.yyyumeniku.restatic.capability.stamina.IStamina;
import com.github.yyyumeniku.restatic.capability.stamina.Stamina;
import com.github.yyyumeniku.restatic.capability.stamina.StaminaStorage;
import com.github.yyyumeniku.restatic.event.CapabilityHandler;
import com.github.yyyumeniku.restatic.event.StaminaEventHandler;
import com.github.yyyumeniku.restatic.network.PacketHandler;
import com.github.yyyumeniku.restatic.proxy.CommonProxy;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

@Mod(modid = Tags.MOD_ID, name = Tags.MOD_NAME, version = Tags.VERSION)
public class REStatic {

    @Mod.Instance(Tags.MOD_ID)
    public static REStatic instance;

    @SidedProxy(clientSide = "com.github.yyyumeniku.restatic.proxy.ClientProxy", 
                serverSide = "com.github.yyyumeniku.restatic.proxy.CommonProxy")
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        CapabilityManager.INSTANCE.register(IStamina.class, new StaminaStorage(), Stamina::new);
        MinecraftForge.EVENT_BUS.register(new CapabilityHandler());
        MinecraftForge.EVENT_BUS.register(new StaminaEventHandler());
        PacketHandler.init();
        proxy.preInit(event);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        proxy.init(event);
    }

    @Mod.EventHandler
    public void postInit(FMLPostInitializationEvent event) {
        proxy.postInit(event);
    }
}
