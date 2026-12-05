package com.mrcrayfish.furniture.refurbished.platform;

import com.google.common.collect.ImmutableList;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mrcrayfish.furniture.refurbished.client.FluidSprites;
import com.mrcrayfish.furniture.refurbished.client.NeoForgeRenderType;
import com.mrcrayfish.furniture.refurbished.client.gui.screen.FreezerScreen;
import com.mrcrayfish.furniture.refurbished.client.gui.screen.MicrowaveScreen;
import com.mrcrayfish.furniture.refurbished.client.gui.screen.StoveScreen;
import com.mrcrayfish.furniture.refurbished.inventory.FreezerMenu;
import com.mrcrayfish.furniture.refurbished.inventory.MicrowaveMenu;
import com.mrcrayfish.furniture.refurbished.inventory.StoveMenu;
import com.mrcrayfish.furniture.refurbished.platform.services.IClientHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.data.AtlasIds;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.material.FluidState;

import java.util.List;
import java.util.function.Function;

/**
 * Author: MrCrayfish
 */
public class NeoForgeClientHelper implements IClientHelper
{
    private static final com.mrcrayfish.furniture.refurbished.util.reflection.ReflectedField<net.minecraft.client.gui.screens.inventory.AbstractContainerScreen, Integer> GUI_LEFT = new com.mrcrayfish.furniture.refurbished.util.reflection.ReflectedField<>(net.minecraft.client.gui.screens.inventory.AbstractContainerScreen.class, "leftPos");
    private static final com.mrcrayfish.furniture.refurbished.util.reflection.ReflectedField<net.minecraft.client.gui.screens.inventory.AbstractContainerScreen, Integer> GUI_TOP = new com.mrcrayfish.furniture.refurbished.util.reflection.ReflectedField<>(net.minecraft.client.gui.screens.inventory.AbstractContainerScreen.class, "topPos");

    @Override
    public int getGuiLeft(AbstractContainerScreen<?> screen)
    {
        return GUI_LEFT.get(screen);
    }

    @Override
    public int getGuiTop(AbstractContainerScreen<?> screen)
    {
        return GUI_TOP.get(screen);
    }

    @Override
    public CreativeModeTab getSelectedCreativeModeTab()
    {
        return CreativeModeInventoryScreen.selectedTab;
    }

    @Override
    public void setTooltipCache(Tooltip tooltip, List<FormattedCharSequence> lines)
    {
        tooltip.cachedTooltip = ImmutableList.copyOf(lines);
        tooltip.splitWithLanguage = Language.getInstance();
    }

    @Override
    public FluidSprites getFluidSprites(FluidState state)
    {
        FluidModel model = Minecraft.getInstance().getModelManager().getFluidStateModelSet().get(state);
        return new FluidSprites(model.stillMaterial().sprite(), model.flowingMaterial().sprite());
    }

    @Override
    public RenderType getElectricityRenderType()
    {
        return NeoForgeRenderType.ELECTRICITY;
    }

    @Override
    public RenderType getTelevisionScreenRenderType(Identifier id)
    {
        return NeoForgeRenderType.televisionScreen(id);
    }

    @Override
    public RenderType createPaletteImageRenderType(Identifier id)
    {
        return NeoForgeRenderType.createPaletteImage(id);
    }

    @Override
    @SuppressWarnings("rawtypes")
    public AbstractContainerScreen createFreezerScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title)
    {
        return new FreezerScreen((FreezerMenu) menu, playerInventory, title);
    }

    @Override
    @SuppressWarnings("rawtypes")
    public AbstractContainerScreen createMicrowaveScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title)
    {
        return new MicrowaveScreen((MicrowaveMenu) menu, playerInventory, title);
    }

    @Override
    @SuppressWarnings("rawtypes")
    public AbstractContainerScreen createStoveScreen(AbstractContainerMenu menu, Inventory playerInventory, Component title)
    {
        return new StoveScreen((StoveMenu) menu, playerInventory, title);
    }

    @Override
    public RenderPipeline.Snippet getMatricesProjectionSnippet()
    {
        return RenderPipelines.MATRICES_FOG_SNIPPET;
    }

    @Override
    public RenderPipeline.Snippet getGlobalSnippet()
    {
        return RenderPipelines.GLOBALS_SNIPPET;
    }

    private Function<Identifier, TextureAtlasSprite> getBlockTextures()
    {
        return Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(AtlasIds.BLOCKS)::getSprite;
    }
}
