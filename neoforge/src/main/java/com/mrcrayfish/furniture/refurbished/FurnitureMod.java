package com.mrcrayfish.furniture.refurbished;

import com.mrcrayfish.framework.api.datagen.FrameworkModelProvider;
import com.mrcrayfish.furniture.refurbished.blockentity.fluid.FluidContainer;
import com.mrcrayfish.furniture.refurbished.blockentity.fluid.IFluidContainerBlock;
import com.mrcrayfish.furniture.refurbished.core.ModBlockEntities;
import com.mrcrayfish.furniture.refurbished.core.ModRecipeTypes;
import com.mrcrayfish.furniture.refurbished.crafting.WorkbenchContructingRecipe;
import com.mrcrayfish.furniture.refurbished.data.*;
import com.mrcrayfish.furniture.refurbished.network.Network;
import com.mrcrayfish.furniture.refurbished.network.message.MessageWorkbench;
import com.mrcrayfish.furniture.refurbished.platform.NeoForgeFluidHelper;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import net.neoforged.neoforge.transfer.item.WorldlyContainerWrapper;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

@Mod(Constants.MOD_ID)
@SuppressWarnings("deprecation")
public class FurnitureMod
{
    public FurnitureMod(IEventBus bus)
    {
        NeoForgeMod.enableMilkFluid();
        bus.addListener(this::onCommonSetup);
        bus.addListener(this::onGatherData);
        bus.addListener(this::onRegisterCapabilities);
        NeoForge.EVENT_BUS.addListener(this::onDatapackSync);
    }

    private void onCommonSetup(FMLCommonSetupEvent event)
    {
        event.enqueueWork(Bootstrap::init);
    }

    @SuppressWarnings("unchecked")
    private void onGatherData(GatherDataEvent.Client event)
    {
        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        CompletableFuture<HolderLookup.Provider> lookupProvider = event.getWorldLookupProvider();
        event.addProvider(new TagsProvider<Block>(output, Registries.BLOCK, lookupProvider) {
            @Override
            protected void addTags(HolderLookup.Provider provider) {
                CommonBlockTagsProvider.addTags(this::tag);
            }
        });
        event.addProvider(new TagsProvider<Item>(output, Registries.ITEM, lookupProvider) {
            @Override
            protected void addTags(HolderLookup.Provider provider) {
                CommonItemTagsProvider.addTags(this::tag);
            }
        });
        event.addProvider(DatapackBuiltinEntriesProvider.forWorldLayer(output, Constants.MOD_ID + "_world_registries", lookupProvider, RegistriesProvider.WORLD_BUILDER, Set.of(Constants.MOD_ID)));
        event.addProvider(DatapackBuiltinEntriesProvider.forReloadableLayer(output, Constants.MOD_ID + "_registries", lookupProvider, event.getReloadableLookupProvider(), RegistriesProvider.RELOADABLE_BUILDER, Set.of(Constants.MOD_ID)));
        event.addProvider(new FrameworkModelProvider(output, CommonBlockStatesGenerator::new, CommonItemModelsGenerator::new));
    }

    private void onRegisterCapabilities(RegisterCapabilitiesEvent event)
    {
        event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlockEntities.FREEZER.get(), (entity, context) -> {
            return context == Direction.DOWN ? new WorldlyContainerWrapper(entity, Direction.DOWN) : VanillaContainerWrapper.of(entity);
        });

        event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlockEntities.STOVE.get(), (entity, context) -> {
            return context == Direction.DOWN ? new WorldlyContainerWrapper(entity.getContainer(), Direction.DOWN) : VanillaContainerWrapper.of(entity);
        });

        event.registerBlockEntity(Capabilities.Item.BLOCK, ModBlockEntities.RECYCLE_BIN.get(), (entity, context) -> {
            return context == Direction.DOWN ? new WorldlyContainerWrapper(entity, Direction.DOWN) : new WorldlyContainerWrapper(entity, Direction.UP);
        });

        this.registerFluidHandler(event, ModBlockEntities.BATH.get());
        this.registerFluidHandler(event, ModBlockEntities.KITCHEN_SINK.get());
        this.registerFluidHandler(event, ModBlockEntities.BASIN.get());
        this.registerFluidHandler(event, ModBlockEntities.TOILET.get());
    }

    private <T extends BlockEntity & IFluidContainerBlock> void registerFluidHandler(RegisterCapabilitiesEvent event, BlockEntityType<T> type)
    {
        event.registerBlockEntity(Capabilities.Fluid.BLOCK, type, (entity, direction) -> {
            FluidContainer container = entity.getFluidContainer();
            return container != null ? ((NeoForgeFluidHelper.NeoForgeFluidContainer) container).getTank() : null;
        });
    }

    private void onDatapackSync(OnDatapackSyncEvent event)
    {
        RecipeManager manager = event.getPlayerList().getServer().getRecipeManager();
        List<RecipeHolder<WorkbenchContructingRecipe>> recipes = List.copyOf(manager.recipeMap().byType(ModRecipeTypes.WORKBENCH_CONSTRUCTING.get()));
        event.getRelevantPlayers().forEach(player -> {
            Network.getPlay().sendToPlayer(() -> player, new MessageWorkbench.SyncRecipes(recipes));
        });
    }
}