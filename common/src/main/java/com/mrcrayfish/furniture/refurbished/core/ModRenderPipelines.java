package com.mrcrayfish.furniture.refurbished.core;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.*;
import com.mrcrayfish.framework.api.client.pipeline.FrameworkRenderPipeline;
import com.mrcrayfish.framework.api.registry.RegistryContainer;
import com.mrcrayfish.furniture.refurbished.platform.ClientServices;
import com.mrcrayfish.furniture.refurbished.util.Utils;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPassLayouts;
import net.minecraft.client.renderer.pipeline.RenderPipelines;

@RegistryContainer(clientOnly = true)
public class ModRenderPipelines
{
    public static final FrameworkRenderPipeline.Simple ELECTRICITY = FrameworkRenderPipeline.simple(
        RenderPipeline.builder(ClientServices.PLATFORM.getMatricesProjectionSnippet())
            .withLocation(Utils.id("pipeline/electricity"))
            .withVertexShader("core/position_tex_color")
            .withFragmentShader("core/position_tex_color")
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
            .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
            .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withDepthStencilState(DepthStencilState.DEFAULT)
            .build(),
        RenderPassLayouts.COLOR_DEPTH);

    public static final FrameworkRenderPipeline.Simple ELECTRICITY_BLIT = FrameworkRenderPipeline.simple(
        RenderPipeline.builder()
            .withLocation(Utils.id("pipeline/electricity_blit"))
            .withVertexShader("core/screentriangle")
            .withFragmentShader("core/blit_screen")
            .withBindGroupLayout(BindGroupLayouts.IN_SAMPLER)
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
            .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
            .build(),
        RenderPassLayouts.COLOR_ONLY);

    public static final FrameworkRenderPipeline.Oit POWERABLE_AREA = FrameworkRenderPipeline.oitBuilder(Utils.id("powerable_area"))
        .setup(() -> RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
            .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
            .withLocation(Utils.id("pipeline/powerable_area"))
            .withVertexShader(Utils.id("core/powerable_area"))
            .withFragmentShader(Utils.id("core/powerable_area"))
            .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
            .withCull(true)
            .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX)
            .withPrimitiveTopology(PrimitiveTopology.QUADS) )
        .oitSetup(builder -> builder
            .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
            .withShaderDefine("OIT_ADDITIVE"))
        .nonOitSetup(builder -> builder
            .withBindGroupLayout(BindGroupLayouts.PROJECTION)
            .withColorTargetState(new ColorTargetState(BlendFunction.OVERLAY))
            .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, true, 3.0F, 3.0F)))
        .build();
}
