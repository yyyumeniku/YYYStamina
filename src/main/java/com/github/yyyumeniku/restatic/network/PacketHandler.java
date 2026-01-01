package com.github.yyyumeniku.restatic.network;

import com.github.yyyumeniku.restatic.Tags;
import com.github.yyyumeniku.restatic.network.message.StaminaSyncMessage;

import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

public class PacketHandler {

    public static final SimpleNetworkWrapper INSTANCE = NetworkRegistry.INSTANCE.newSimpleChannel(Tags.MOD_ID);
    private static int packetId = 0;

    public static void init() {
        INSTANCE.registerMessage(StaminaSyncMessage.Handler.class, StaminaSyncMessage.class, packetId++, Side.CLIENT);
    }
}
