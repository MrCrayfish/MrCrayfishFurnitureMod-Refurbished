package com.mrcrayfish.furniture.refurbished.client;

import com.mrcrayfish.framework.api.datagen.FrameworkModelProvider;
import com.mrcrayfish.framework.api.registry.RegistryContainer;
import com.mrcrayfish.furniture.refurbished.Constants;
import com.mrcrayfish.furniture.refurbished.data.*;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterRecipeBookSearchCategoriesEvent;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;
import net.neoforged.neoforge.data.event.PackGenerator;

import java.util.concurrent.CompletableFuture;

/**
 * Author: MrCrayfish
 */
@EventBusSubscriber(modid = Constants.MOD_ID, value = Dist.CLIENT)
public class ClientFurnitureMod
{
    @SubscribeEvent
    private static void onClientSetup(FMLClientSetupEvent event)
    {
        event.enqueueWork(ClientBootstrap::init);
    }

    @SubscribeEvent
    private static void onRegisterBlockColors(RegisterColorHandlersEvent.BlockTintSources event)
    {
        ClientBootstrap.registerBlockTintSources(event::register);
    }

    @SubscribeEvent
    private static void onRegisterGuiOverlays(RegisterGuiLayersEvent event)
    {
        ClientBootstrap.registerHudOverlays((id, overlay) -> {
            event.registerAboveAll(id, overlay::draw);
        });
    }

    @SubscribeEvent
    private static void onGatherDataRegistry(GatherDataRegistryEntriesEvent event)
    {
        event.add(CommonRecipeProvider.create()).add(Registries.LOOT_TABLE, new CommonLootTableProvider());
    }

    @SubscribeEvent
    private static void onRegisterRecipeCategories(RegisterRecipeBookSearchCategoriesEvent event)
    {
        ClientBootstrap.registerRecipeBookCategories(searchCategory -> {
            event.register(searchCategory.category(), searchCategory.included().get());
        });
    }

    @SubscribeEvent
    private static void onGatherData(GatherDataEvent.Client event)
    {
        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        PackGenerator packGenerator = event.getPackGenerator(output);
        packGenerator.createWorldRegistryObjects(RegistriesProvider.BUILDER);
        event.createBlockAndItemTags(NeoForgeBlockTagsProvider::new, NeoForgeItemTagsProvider::new);
        event.addProvider(new FrameworkModelProvider(output, CommonBlockStatesGenerator::new, CommonItemModelsGenerator::new));
    }
}
