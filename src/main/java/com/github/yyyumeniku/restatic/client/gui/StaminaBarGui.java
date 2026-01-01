package com.github.yyyumeniku.restatic.client.gui;

import com.github.yyyumeniku.restatic.Tags;
import com.github.yyyumeniku.restatic.client.ClientStaminaData;
import com.github.yyyumeniku.restatic.config.REStaticConfig;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * Renders the stamina bar HUD with quarter-point precision.
 * 
 * Each icon represents 1.0 stamina and can display 5 states:
 * - Empty (0 quarters)
 * - 1/4 full (1 quarter = 0.25)
 * - 2/4 full (2 quarters = 0.50)
 * - 3/4 full (3 quarters = 0.75)
 * - Full (4 quarters = 1.0)
 */
public final class StaminaBarGui extends Gui {

    private static final ResourceLocation STAMINA_ICONS = new ResourceLocation(Tags.MOD_ID, "textures/gui/stamina_icons.png");
    private final Minecraft mc;
    private static boolean conflictingModsDetected = false;
    private static boolean hasCheckedMods = false;

    public StaminaBarGui(Minecraft mc) {
        this.mc = mc;
    }

    private static void checkForConflictingMods() {
        if (hasCheckedMods) return;
        hasCheckedMods = true;
        
        // Check for mods that add UI elements above the hunger bar
        conflictingModsDetected = Loader.isModLoaded("toughasnails") ||
                                  Loader.isModLoaded("simpledifficulty") ||
                                  Loader.isModLoaded("rustic") ||
                                  Loader.isModLoaded("thirst") ||
                                  Loader.isModLoaded("survive");
    }

    @SubscribeEvent
    public void onRenderGameOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL || mc.player == null) return;

        ClientStaminaData.tick();
        if (!ClientStaminaData.shouldShowBar()) return;

        checkForConflictingMods();

        ScaledResolution res = event.getResolution();
        int x = res.getScaledWidth() / 2 + 10 + REStaticConfig.staminaBarOffsetX;
        
        // Base position: -49 (right above hunger bar)
        // If conflicting mods detected and auto-adjust enabled: -59 (10 pixels higher)
        int baseY = -49;
        if (REStaticConfig.modCompatibility && conflictingModsDetected) {
            baseY = -59;
        }
        int y = res.getScaledHeight() + baseY + REStaticConfig.staminaBarOffsetY;

        GlStateManager.pushMatrix();
        GlStateManager.disableDepth();
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        
        mc.getTextureManager().bindTexture(STAMINA_ICONS);

        float stamina = ClientStaminaData.getStamina();
        float maxStamina = ClientStaminaData.getMaxStamina();
        int iconCount = (int) Math.ceil(maxStamina); // One icon per full stamina point
        
        for (int i = 0; i < iconCount; i++) {
            int iconX = x + (i * 8);
            float iconStamina = stamina - i; // How much stamina this icon represents
            
            // Draw background
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            drawTexturedModalRect(iconX, y, 16, 0, 9, 9);
            
            // Draw foreground based on quarter fill level
            // Each icon shows: empty, 1/4, 1/2, 3/4, or full
            if (iconStamina >= 1.0f) {
                // Full icon (4/4)
                drawTexturedModalRect(iconX, y, 34, 0, 9, 9);
            } else if (iconStamina >= 0.75f) {
                // 3/4 full
                drawTexturedModalRect(iconX, y, 43, 0, 9, 9);
            } else if (iconStamina >= 0.5f) {
                // Half full (2/4)
                drawTexturedModalRect(iconX, y, 25, 0, 9, 9);
            } else if (iconStamina >= 0.25f) {
                // 1/4 full
                drawTexturedModalRect(iconX, y, 52, 0, 9, 9);
            }
            // else: empty (just background)
        }

        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.enableDepth();
        GlStateManager.disableBlend();
        GlStateManager.popMatrix();
    }
}
