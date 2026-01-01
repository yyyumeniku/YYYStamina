package com.github.yyyumeniku.restatic.capability.stamina;

import com.github.yyyumeniku.restatic.Tags;

import net.minecraft.nbt.NBTBase;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityInject;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;

public class StaminaProvider implements ICapabilitySerializable<NBTBase> {

    public static final ResourceLocation NAME = new ResourceLocation(Tags.MOD_ID, "stamina");

    @CapabilityInject(IStamina.class)
    public static final Capability<IStamina> STAMINA_CAP = null;

    private final IStamina instance = new Stamina();

    @Override
    public boolean hasCapability(Capability<?> capability, EnumFacing facing) {
        return capability == STAMINA_CAP;
    }

    @Override
    public <T> T getCapability(Capability<T> capability, EnumFacing facing) {
        return capability == STAMINA_CAP ? STAMINA_CAP.cast(instance) : null;
    }

    @Override
    public NBTBase serializeNBT() {
        return STAMINA_CAP.getStorage().writeNBT(STAMINA_CAP, instance, null);
    }

    @Override
    public void deserializeNBT(NBTBase nbt) {
        STAMINA_CAP.getStorage().readNBT(STAMINA_CAP, instance, null, nbt);
    }
}
