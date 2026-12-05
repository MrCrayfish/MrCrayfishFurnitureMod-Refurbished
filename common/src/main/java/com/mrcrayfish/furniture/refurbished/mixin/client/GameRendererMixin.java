package com.mrcrayfish.furniture.refurbished.mixin.client;

import com.mrcrayfish.furniture.refurbished.client.electricity.WrenchHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class GameRendererMixin
{
    @Inject(method = "renderLevel", at = @At(value = "HEAD"))
    private void refurbished_furniture$RenderLevelHead(CallbackInfo ci)
    {
        WrenchHandler.get().startRenderLevel(Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(true));
    }
}
