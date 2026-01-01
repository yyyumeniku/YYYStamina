package com.github.yyyumeniku.restatic.capability.stamina;

import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.common.capabilities.Capability;

public class StaminaStorage implements Capability.IStorage<IStamina> {

    @Override
    public NBTBase writeNBT(Capability<IStamina> capability, IStamina instance, EnumFacing side) {
        NBTTagCompound nbt = new NBTTagCompound();
        nbt.setFloat("stamina", instance.getStamina());
        nbt.setFloat("maxStamina", instance.getMaxStamina());
        nbt.setInteger("regenCooldown", instance.getRegenCooldown());
        nbt.setInteger("regenRate", instance.getRegenRate());
        return nbt;
    }

    @Override
    public void readNBT(Capability<IStamina> capability, IStamina instance, EnumFacing side, NBTBase nbt) {
        if (nbt instanceof NBTTagCompound) {
            NBTTagCompound compound = (NBTTagCompound) nbt;
            // Support legacy integer-based saves by checking tag type
            if (compound.hasKey("maxStamina")) {
                if (compound.getTagId("maxStamina") == 5) { // Float type
                    instance.setMaxStamina(compound.getFloat("maxStamina"));
                } else {
                    // Legacy integer format - convert to new scale (old 20 = new 10)
                    instance.setMaxStamina(compound.getInteger("maxStamina") / 2.0f);
                }
            }
            if (compound.hasKey("stamina")) {
                if (compound.getTagId("stamina") == 5) { // Float type
                    instance.setStamina(compound.getFloat("stamina"));
                } else {
                    // Legacy integer format - convert to new scale
                    instance.setStamina(compound.getInteger("stamina") / 2.0f);
                }
            }
            instance.setRegenCooldown(compound.getInteger("regenCooldown"));
            instance.setRegenRate(compound.getInteger("regenRate"));
        }
    }
}
