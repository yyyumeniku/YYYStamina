package com.github.yyyumeniku.restatic.network.message;

import com.github.yyyumeniku.restatic.client.ClientStaminaData;

import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public final class StaminaSyncMessage implements IMessage {

    private float stamina;
    private float maxStamina;

    public StaminaSyncMessage() {}

    public StaminaSyncMessage(float stamina, float maxStamina, int regenCooldown) {
        this.stamina = stamina;
        this.maxStamina = maxStamina;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        stamina = buf.readFloat();
        maxStamina = buf.readFloat();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeFloat(stamina);
        buf.writeFloat(maxStamina);
    }

    public static final class Handler implements IMessageHandler<StaminaSyncMessage, IMessage> {
        @Override
        public IMessage onMessage(StaminaSyncMessage msg, MessageContext ctx) {
            net.minecraft.client.Minecraft.getMinecraft().addScheduledTask(() -> {
                ClientStaminaData.setMaxStamina(msg.maxStamina);
                ClientStaminaData.setStamina(msg.stamina);
            });
            return null;
        }
    }
}
