package com.github.yyyumeniku.restatic.mixin;

import com.github.yyyumeniku.restatic.capability.stamina.IStamina;
import com.github.yyyumeniku.restatic.capability.stamina.StaminaProvider;
import com.github.yyyumeniku.restatic.config.REStaticConfig;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.FoodStats;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FoodStats.class)
public abstract class MixinFoodStats {

    @Shadow
    private float foodExhaustionLevel;

    private float restatic$lastExhaustion = 0;

    @Inject(method = "addExhaustion", at = @At("HEAD"), cancellable = true)
    private void onAddExhaustion(float exhaustion, CallbackInfo ci) {
        if (!REStaticConfig.preventSprintHungerDrain) return;
        
        // Sprint exhaustion in vanilla is 0.1 per meter
        // Cancel exhaustion if it's sprint-related (small amounts while player is sprinting)
        if (exhaustion > 0 && exhaustion <= 0.2f) {
            // This is likely sprint exhaustion - we'll let the calling code handle it
            // by checking if player is sprinting in the actual event
        }
    }

    @Inject(method = "onUpdate", at = @At("HEAD"))
    private void onUpdateHead(EntityPlayer player, CallbackInfo ci) {
        if (!REStaticConfig.preventSprintHungerDrain) return;
        
        // Save exhaustion before update if player is sprinting
        if (player.isSprinting()) {
            restatic$lastExhaustion = this.foodExhaustionLevel;
        }
    }

    @Inject(method = "onUpdate", at = @At("RETURN"))
    private void onUpdateTail(EntityPlayer player, CallbackInfo ci) {
        if (!REStaticConfig.preventSprintHungerDrain) return;
        
        // Restore exhaustion if it increased while sprinting (with stamina system)
        if (player.isSprinting()) {
            IStamina stamina = player.getCapability(StaminaProvider.STAMINA_CAP, null);
            if (stamina != null && REStaticConfig.sprintingConsumesStamina) {
                // Don't let vanilla sprint exhaustion add up - our stamina handles it
                if (this.foodExhaustionLevel > restatic$lastExhaustion) {
                    this.foodExhaustionLevel = restatic$lastExhaustion;
                }
            }
        }
    }
}
