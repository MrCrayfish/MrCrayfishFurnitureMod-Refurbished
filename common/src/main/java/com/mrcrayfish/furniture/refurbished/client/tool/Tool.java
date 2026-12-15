package com.mrcrayfish.furniture.refurbished.client.tool;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mrcrayfish.furniture.refurbished.core.ModItems;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

import java.util.function.BiConsumer;
import java.util.function.Supplier;

public enum Tool
{
    SPATULA(() -> new ItemStack(ModItems.SPATULA.get()), 6, (poseStack, time) -> {
        poseStack.translate(0, 0.375, 0);
        poseStack.translate(-0.5, 0, -0.5);
        poseStack.rotate(Axis.XP.rotation(Mth.HALF_PI / 2));
        if(time >= 2) poseStack.rotate(Axis.XN.rotation((Mth.HALF_PI / 2) * ((time - 2) / 2.0F)));
        poseStack.translate(0.5, 0, 0.5);
        poseStack.translate(0, 0, -0.5 + Mth.sin(time / 6F) * 0.375);
        poseStack.rotate(Axis.XP.rotation(Mth.HALF_PI));
        poseStack.rotate(Axis.ZP.rotation(Mth.HALF_PI / 2));
        poseStack.scale(0.75F, 0.75F, 0.75F);
    }),
    KNIFE(() -> new ItemStack(ModItems.KNIFE.get()), 4, (poseStack, time) -> {
        poseStack.translate(0, 0.375, 0);
        poseStack.translate(-0.5, 0, -0.5);
        if(time >= 2) poseStack.rotate(Axis.XP.rotation((Mth.HALF_PI / 2) * ((time - 2) / 2.0F)));
        poseStack.translate(0.5, 0, 0.5);
        poseStack.translate(0, 0, -0.5 + time / 4F * 0.375);
        poseStack.rotate(Axis.XP.rotation(Mth.HALF_PI));
        poseStack.rotate(Axis.YN.rotation(Mth.HALF_PI));
        poseStack.rotate(Axis.ZP.rotation(Mth.HALF_PI / 2));
        poseStack.scale(0.75F, 0.75F, 0.75F);
    });

    private final Supplier<ItemStack> stackSupplier;
    private final int animationTime;
    private final BiConsumer<PoseStack, Float> transformer;

    Tool(Supplier<ItemStack> stack, int animationTime, BiConsumer<PoseStack, Float> transformer)
    {
        this.stackSupplier = stack;
        this.animationTime = animationTime;
        this.transformer = transformer;
    }

    public Supplier<ItemStack> stackSupplier()
    {
        return this.stackSupplier;
    }

    public int animationTime()
    {
        return this.animationTime;
    }

    public BiConsumer<PoseStack, Float> transformer()
    {
        return this.transformer;
    }
}
