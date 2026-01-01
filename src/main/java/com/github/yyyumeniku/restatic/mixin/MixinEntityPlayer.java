package com.github.yyyumeniku.restatic.mixin;

import com.github.yyyumeniku.restatic.capability.stamina.IStamina;
import com.github.yyyumeniku.restatic.capability.stamina.StaminaProvider;
import com.github.yyyumeniku.restatic.config.REStaticConfig;

import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityPlayer.class)
public abstract class MixinEntityPlayer {

    @Inject(method = "getAIMoveSpeed", at = @At("RETURN"), cancellable = true)
    private void onGetAIMoveSpeed(CallbackInfoReturnable<Float> cir) {
        if (!REStaticConfig.slowWhenExhausted) return;
        
        EntityPlayer player = (EntityPlayer) (Object) this;
        IStamina stamina = player.getCapability(StaminaProvider.STAMINA_CAP, null);
        
        if (stamina != null && stamina.getStamina() <= 0) {
            float originalSpeed = cir.getReturnValue();
            cir.setReturnValue(originalSpeed * (float) REStaticConfig.exhaustedSpeedMultiplier);
        }
    }
}
