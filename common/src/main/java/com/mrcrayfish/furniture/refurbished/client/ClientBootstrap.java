package com.mrcrayfish.furniture.refurbished.client;

import com.mrcrayfish.framework.api.event.FrameworkPlayerEvents;
import com.mrcrayfish.framework.api.event.client.FrameworkClientConnectionEvents;
import com.mrcrayfish.framework.api.event.client.FrameworkClientTickEvents;
import com.mrcrayfish.furniture.refurbished.block.StoveBlock;
import com.mrcrayfish.furniture.refurbished.client.audio.AudioManager;
import com.mrcrayfish.furniture.refurbished.client.gui.overlay.CuttingBoardHelperOverlay;
import com.mrcrayfish.furniture.refurbished.client.gui.overlay.NodeIndicatorOverlay;
import com.mrcrayfish.furniture.refurbished.client.registration.BlockTintSourceRegister;
import com.mrcrayfish.furniture.refurbished.client.registration.HudOverlayRegister;
import com.mrcrayfish.furniture.refurbished.client.registration.RecipeCategoryRegister;
import com.mrcrayfish.furniture.refurbished.client.renderer.blockentity.CeilingFanBlockEntityRenderer;
import com.mrcrayfish.furniture.refurbished.computer.Display;
import com.mrcrayfish.furniture.refurbished.computer.app.CoinMiner;
import com.mrcrayfish.furniture.refurbished.computer.app.HomeControl;
import com.mrcrayfish.furniture.refurbished.computer.app.Marketplace;
import com.mrcrayfish.furniture.refurbished.computer.app.PaddleBall;
import com.mrcrayfish.furniture.refurbished.computer.client.graphics.CoinMinerGraphics;
import com.mrcrayfish.furniture.refurbished.computer.client.graphics.HomeControlGraphics;
import com.mrcrayfish.furniture.refurbished.computer.client.graphics.MarketplaceGraphics;
import com.mrcrayfish.furniture.refurbished.computer.client.graphics.PaddleBallGraphics;
import com.mrcrayfish.furniture.refurbished.core.ModBlocks;
import com.mrcrayfish.furniture.refurbished.core.ModExtraModels;
import com.mrcrayfish.furniture.refurbished.core.ModSearchRecipeBookCategories;
import com.mrcrayfish.furniture.refurbished.image.TextureCache;
import com.mrcrayfish.furniture.refurbished.util.Utils;
import net.minecraft.client.color.block.BlockTintSources;
import net.minecraft.world.inventory.RecipeBookType;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.FoliageColor;

import java.util.List;

/**
 * Author: MrCrayfish
 */
public class ClientBootstrap
{
    public static void init()
    {
        CreativeFilters.get();

        // Events
        FrameworkClientTickEvents.END_CLIENT.register(() -> {
            TextureCache.get().tick();
            ToolAnimationRenderer.get().tick();
            AudioManager.get().update();
        });
        FrameworkClientConnectionEvents.LOGGING_OUT.register(connection -> {
            AudioManager.get().resetSounds();
        });
        FrameworkPlayerEvents.CHANGE_DIMENSION.register((player, oldDimension, newDimension) -> {
            AudioManager.get().resetSounds();
        });

        // Bind ceiling fan blocks to models
        CeilingFanBlockEntityRenderer.registerFanBlade(ModBlocks.CEILING_FAN_OAK_LIGHT.get(), ModExtraModels.OAK_LIGHT_CEILING_FAN_BLADE::getModel);
        CeilingFanBlockEntityRenderer.registerFanBlade(ModBlocks.CEILING_FAN_SPRUCE_LIGHT.get(), ModExtraModels.SPRUCE_LIGHT_CEILING_FAN_BLADE::getModel);
        CeilingFanBlockEntityRenderer.registerFanBlade(ModBlocks.CEILING_FAN_BIRCH_LIGHT.get(), ModExtraModels.BIRCH_LIGHT_CEILING_FAN_BLADE::getModel);
        CeilingFanBlockEntityRenderer.registerFanBlade(ModBlocks.CEILING_FAN_JUNGLE_LIGHT.get(), ModExtraModels.JUNGLE_LIGHT_CEILING_FAN_BLADE::getModel);
        CeilingFanBlockEntityRenderer.registerFanBlade(ModBlocks.CEILING_FAN_ACACIA_LIGHT.get(), ModExtraModels.ACACIA_LIGHT_CEILING_FAN_BLADE::getModel);
        CeilingFanBlockEntityRenderer.registerFanBlade(ModBlocks.CEILING_FAN_DARK_OAK_LIGHT.get(), ModExtraModels.DARK_OAK_LIGHT_CEILING_FAN_BLADE::getModel);
        CeilingFanBlockEntityRenderer.registerFanBlade(ModBlocks.CEILING_FAN_CHERRY_LIGHT.get(), ModExtraModels.CHERRY_LIGHT_CEILING_FAN_BLADE::getModel);
        CeilingFanBlockEntityRenderer.registerFanBlade(ModBlocks.CEILING_FAN_MANGROVE_LIGHT.get(), ModExtraModels.MANGROVE_LIGHT_CEILING_FAN_BLADE::getModel);
        CeilingFanBlockEntityRenderer.registerFanBlade(ModBlocks.CEILING_FAN_CRIMSON_LIGHT.get(), ModExtraModels.CRIMSON_LIGHT_CEILING_FAN_BLADE::getModel);
        CeilingFanBlockEntityRenderer.registerFanBlade(ModBlocks.CEILING_FAN_WARPED_LIGHT.get(), ModExtraModels.WARPED_LIGHT_CEILING_FAN_BLADE::getModel);
        CeilingFanBlockEntityRenderer.registerFanBlade(ModBlocks.CEILING_FAN_PALE_OAK_LIGHT.get(), ModExtraModels.PALE_OAK_LIGHT_CEILING_FAN_BLADE::getModel);
        CeilingFanBlockEntityRenderer.registerFanBlade(ModBlocks.CEILING_FAN_POPLAR_LIGHT.get(), ModExtraModels.POPLAR_LIGHT_CEILING_FAN_BLADE::getModel);
        CeilingFanBlockEntityRenderer.registerFanBlade(ModBlocks.CEILING_FAN_OAK_DARK.get(), ModExtraModels.OAK_DARK_CEILING_FAN_BLADE::getModel);
        CeilingFanBlockEntityRenderer.registerFanBlade(ModBlocks.CEILING_FAN_SPRUCE_DARK.get(), ModExtraModels.SPRUCE_DARK_CEILING_FAN_BLADE::getModel);
        CeilingFanBlockEntityRenderer.registerFanBlade(ModBlocks.CEILING_FAN_BIRCH_DARK.get(), ModExtraModels.BIRCH_DARK_CEILING_FAN_BLADE::getModel);
        CeilingFanBlockEntityRenderer.registerFanBlade(ModBlocks.CEILING_FAN_JUNGLE_DARK.get(), ModExtraModels.JUNGLE_DARK_CEILING_FAN_BLADE::getModel);
        CeilingFanBlockEntityRenderer.registerFanBlade(ModBlocks.CEILING_FAN_ACACIA_DARK.get(), ModExtraModels.ACACIA_DARK_CEILING_FAN_BLADE::getModel);
        CeilingFanBlockEntityRenderer.registerFanBlade(ModBlocks.CEILING_FAN_DARK_OAK_DARK.get(), ModExtraModels.DARK_OAK_DARK_CEILING_FAN_BLADE::getModel);
        CeilingFanBlockEntityRenderer.registerFanBlade(ModBlocks.CEILING_FAN_CHERRY_DARK.get(), ModExtraModels.CHERRY_DARK_CEILING_FAN_BLADE::getModel);
        CeilingFanBlockEntityRenderer.registerFanBlade(ModBlocks.CEILING_FAN_MANGROVE_DARK.get(), ModExtraModels.MANGROVE_DARK_CEILING_FAN_BLADE::getModel);
        CeilingFanBlockEntityRenderer.registerFanBlade(ModBlocks.CEILING_FAN_CRIMSON_DARK.get(), ModExtraModels.CRIMSON_DARK_CEILING_FAN_BLADE::getModel);
        CeilingFanBlockEntityRenderer.registerFanBlade(ModBlocks.CEILING_FAN_WARPED_DARK.get(), ModExtraModels.WARPED_DARK_CEILING_FAN_BLADE::getModel);
        CeilingFanBlockEntityRenderer.registerFanBlade(ModBlocks.CEILING_FAN_PALE_OAK_DARK.get(), ModExtraModels.PALE_OAK_DARK_CEILING_FAN_BLADE::getModel);
        CeilingFanBlockEntityRenderer.registerFanBlade(ModBlocks.CEILING_FAN_POPLAR_DARK.get(), ModExtraModels.POPLAR_DARK_CEILING_FAN_BLADE::getModel);

        // Bind computer programs to graphics handler
        Display.get().bind(PaddleBall.class, PaddleBallGraphics::new);
        Display.get().bind(HomeControl.class, HomeControlGraphics::new);
        Display.get().bind(Marketplace.class, MarketplaceGraphics::new);
        Display.get().bind(CoinMiner.class, CoinMinerGraphics::new);
    }

    public static void registerBlockTintSources(BlockTintSourceRegister register)
    {
        register.apply(List.of(BlockTintSources.foliage()), ModBlocks.HEDGE_OAK.get(), ModBlocks.HEDGE_JUNGLE.get(), ModBlocks.HEDGE_ACACIA.get(), ModBlocks.HEDGE_DARK_OAK.get());
        register.apply(List.of(BlockTintSources.constant(FoliageColor.FOLIAGE_EVERGREEN)), ModBlocks.HEDGE_SPRUCE.get());
        register.apply(List.of(BlockTintSources.constant(FoliageColor.FOLIAGE_BIRCH)), ModBlocks.HEDGE_BIRCH.get());
        register.apply(List.of(BlockTintSources.constant(FoliageColor.FOLIAGE_MANGROVE)), ModBlocks.HEDGE_MANGROVE.get());
        register.apply(List.of(state -> state.hasProperty(StoveBlock.LIT) && state.getValue(StoveBlock.LIT) ? 0xFFFFCBCB : 0xFFFFFFFF), ModBlocks.STOVE_LIGHT.get(), ModBlocks.STOVE_DARK.get());
    }

    public static void registerHudOverlays(HudOverlayRegister register)
    {
        register.apply(Utils.id("power_indicator"), new NodeIndicatorOverlay());
        register.apply(Utils.id("cutting_board_helper"), new CuttingBoardHelperOverlay());
    }

    public static void registerRecipeBookCategories(RecipeCategoryRegister register)
    {
        register.registerSearchCategory(ModSearchRecipeBookCategories.FREEZER);
        register.registerSearchCategory(ModSearchRecipeBookCategories.MICROWAVE);
        register.registerSearchCategory(ModSearchRecipeBookCategories.OVEN);
        register.registerSearchCategory(ModSearchRecipeBookCategories.TOASTER);
        register.registerSearchCategory(ModSearchRecipeBookCategories.GRILL);
        register.registerSearchCategory(ModSearchRecipeBookCategories.CUTTING_BOARD);
    }

    private static void registerIntoRecipeBook(RecipeCategoryRegister register, RecipeType<?> recipeType, RecipeBookType bookType, RecipeBookCategory... categories)
    {
        /*Preconditions.checkArgument(categories.length == 5, "Invalid categories. There must be exactly five.");
        register.applyCategory(bookType, categories);
        register.applyAggregate(categories[0], categories[1], categories[2], categories[3], categories[4]);
        register.applyFinder(recipeType, recipe -> {
            if(recipe instanceof ProcessingRecipe processingRecipe) {
                return switch(processingRecipe.getCategory()) {
                    case BLOCKS -> categories[1];
                    case ITEMS -> categories[2];
                    case FOOD -> categories[3];
                    case MISC -> categories[4];
                };
            }
            return categories[4];
        });*/
    }
}
