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

    @Inject(method = "render", at = @At(value = "HEAD"))
    private void refurbished_furniture$RenderPowerableArea(WorldBorderRenderState state, RenderPass renderPass, Vec3 cameraPos, double renderDistance, CallbackInfo ci)
    {
        ElectricityRenderer.get().renderPowerableArea(cameraPos);
    }

    // TODO 26.2 do these need to be ended manually?
    /*@Inject(method = "lambda$addMainPass$0", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;checkPoseStack(Lcom/mojang/blaze3d/vertex/PoseStack;)V"))
    private void refurbished_furniture$EndBatch(GpuBufferSlice terrainFog, LevelRenderState levelRenderState, ProfilerFiller profiler, ChunkSectionsToRender chunkSectionsToRender, ResourceHandle entityOutlineTarget, FeatureRenderDispatcher.PreparedFrame featureFrame, ResourceHandle translucentTarget, ResourceHandle mainTarget, ResourceHandle itemEntityTarget, ResourceHandle particleTarget, CallbackInfo ci)
    {
        Minecraft.getInstance().renderBuffers().bufferSource().endBatch(ClientServices.PLATFORM.getTelevisionScreenRenderType(CustomSheets.TV_CHANNELS_SHEET));
    }*/
}
