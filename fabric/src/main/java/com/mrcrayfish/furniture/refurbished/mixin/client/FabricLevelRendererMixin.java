package com.mrcrayfish.furniture.refurbished.mixin.client;

import com.mojang.renderpearl.api.commands.RenderPass;
import com.mrcrayfish.furniture.refurbished.client.electricity.ElectricityRenderer;
import net.minecraft.client.renderer.WorldBorderRenderer;
import net.minecraft.client.renderer.state.level.WorldBorderRenderState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldBorderRenderer.class)
public class FabricLevelRendererMixin
{
    @Inject(method = "render", at = @At("HEAD"))
    private void refurbished_furniture$RenderPowerableArea(
            WorldBorderRenderState state,
            RenderPass renderPass,
            Vec3 cameraPos,
            double renderDistance,
            CallbackInfo ci)
    {
        ElectricityRenderer.get().renderPowerableArea(cameraPos, renderPass);
    }
}