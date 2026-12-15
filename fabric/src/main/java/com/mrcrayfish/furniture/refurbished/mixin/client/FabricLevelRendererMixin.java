package com.mrcrayfish.furniture.refurbished.mixin.client;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mrcrayfish.furniture.refurbished.client.ToolAnimationRenderer;
import com.mrcrayfish.furniture.refurbished.client.electricity.ElectricityRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.chunk.ChunkSectionsToRender;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.oit.OitStage;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public class FabricLevelRendererMixin
{
    @Shadow
    @Final
    private LevelRenderState levelRenderState;

    @Inject(method = "prepareTranslucents", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderSystem;resizeAllAutoStorageIndexBuffers()V"))
    private void refurbished_furniture$RenderPowerableAreaOit(CallbackInfo ci)
    {
        ElectricityRenderer.get().preparePowerableArea(this.levelRenderState.cameraRenderState.pos);
    }

    @Inject(method = "executeOit", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/WeatherEffectRenderer;render(Lnet/minecraft/client/renderer/state/level/WeatherRenderState;Lcom/mojang/renderpearl/api/commands/RenderPass;Lnet/minecraft/client/renderer/oit/OitStage;)V"))
    private void refurbished_furniture$RenderPowerableAreaOit(ChunkSectionsToRender chunkSectionsToRender, FeatureRenderDispatcher.PreparedFrame featureFrame, boolean hasWaterMask, CallbackInfo ci, @Local(name = "stage") OitStage oitStage, @Local(name = "renderPass") RenderPass renderPass)
    {
        ElectricityRenderer.get().renderPowerableArea(oitStage, renderPass);
    }

    @Inject(method = "executeClassicTransparency", at = @At(value = "TAIL"))
    private void refurbished_furniture$RenderPowerableAreaClassic(ChunkSectionsToRender chunkSectionsToRender, ChunkSectionsToRender.ImprovedFogTextures improvedFogTextures, FeatureRenderDispatcher.PreparedFrame featureFrame, RenderPass renderPass, boolean hasWaterMask, CallbackInfo ci)
    {
        ElectricityRenderer.get().renderPowerableArea(null, renderPass);
    }

    // TODO 26.2 do these need to be ended manually?
    /*@Inject(method = "lambda$addMainPass$0", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;checkPoseStack(Lcom/mojang/blaze3d/vertex/PoseStack;)V"))
    private void refurbished_furniture$EndBatch(GpuBufferSlice terrainFog, LevelRenderState levelRenderState, ProfilerFiller profiler, ChunkSectionsToRender chunkSectionsToRender, ResourceHandle entityOutlineTarget, FeatureRenderDispatcher.PreparedFrame featureFrame, ResourceHandle translucentTarget, ResourceHandle mainTarget, ResourceHandle itemEntityTarget, ResourceHandle particleTarget, CallbackInfo ci)
    {
        Minecraft.getInstance().renderBuffers().bufferSource().endBatch(ClientServices.PLATFORM.getTelevisionScreenRenderType(CustomSheets.TV_CHANNELS_SHEET));
    }*/

    @Inject(method = "submitFeatures", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;finalizeGizmoCollection()V"))
    private void refurbished_furniture$Submit(LevelRenderState levelRenderState, SubmitNodeCollector submitNodeCollector, boolean renderOutline, CallbackInfo ci)
    {
        Vec3 camera = levelRenderState.cameraRenderState.pos;
        float partialTicks = levelRenderState.worldPartialTicks;
        ToolAnimationRenderer.get().submit(camera, partialTicks, submitNodeCollector);
    }
}
