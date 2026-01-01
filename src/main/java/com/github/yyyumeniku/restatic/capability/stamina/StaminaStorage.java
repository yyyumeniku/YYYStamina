package com.github.yyyumeniku.restatic.capability.stamina;

import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.common.capabilities.Capability;

public class StaminaStorage implements Capability.IStorage<IStamina> {

    @Override
    public NBTBase writeNBT(Capability<IStamina> capability, IStamina instance, EnumFacing side) {
        NBTTagCompound nbt = new NBTTagCompound();
        nbt.setInteger("stamina", instance.getStamina());
        nbt.setInteger("maxStamina", instance.getMaxStamina());
        nbt.setInteger("regenCooldown", instance.getRegenCooldown());
        nbt.setInteger("regenRate", instance.getRegenRate());
        return nbt;
    }

    @Override
    public void readNBT(Capability<IStamina> capability, IStamina instance, EnumFacing side, NBTBase nbt) {
        if (nbt instanceof NBTTagCompound) {
            NBTTagCompound compound = (NBTTagCompound) nbt;
            instance.setMaxStamina(compound.getInteger("maxStamina"));
            instance.setStamina(compound.getInteger("stamina"));
            instance.setRegenCooldown(compound.getInteger("regenCooldown"));
            instance.setRegenRate(compound.getInteger("regenRate"));
        }
    }
}
