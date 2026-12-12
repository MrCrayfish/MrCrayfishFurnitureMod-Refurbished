package com.mrcrayfish.furniture.refurbished.platform.services;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mrcrayfish.furniture.refurbished.client.FluidSprites;
import com.mrcrayfish.furniture.refurbished.client.gui.screen.AbstractFreezerScreen;
import com.mrcrayfish.furniture.refurbished.client.gui.screen.AbstractMicrowaveScreen;
import com.mrcrayfish.furniture.refurbished.client.gui.screen.AbstractStoveScreen;
import com.mrcrayfish.furniture.refurbished.inventory.*;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.material.FluidState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Author: MrCrayfish
 */
public interface IClientHelper
{
    int getGuiLeft(AbstractContainerScreen<?> screen);

    int getGuiTop(AbstractContainerScreen<?> screen);

    CreativeModeTab getSelectedCreativeModeTab();

    void setTooltipCache(Tooltip tooltip, List<FormattedCharSequence> lines);

    @Nullable
    FluidSprites getFluidSprites(FluidState state);

    RenderType getElectricityRenderType();

    RenderType getTelevisionScreenRenderType(Identifier id);

    RenderType createPaletteImageRenderType(Identifier id);

    AbstractContainerScreen<@NotNull AbstractContainerMenu> createFreezerScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title);

    AbstractContainerScreen<@NotNull AbstractContainerMenu> createMicrowaveScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title);

    AbstractContainerScreen<@NotNull AbstractContainerMenu> createStoveScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title);

    RenderPipeline.Snippet getMatricesProjectionSnippet();

    RenderPipeline.Snippet getGlobalSnippet();
}
