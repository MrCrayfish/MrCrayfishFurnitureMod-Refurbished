package com.mrcrayfish.furniture.refurbished.client;

import com.mrcrayfish.framework.api.registry.RegistryContainer;
import com.mrcrayfish.furniture.refurbished.Constants;
import com.mrcrayfish.furniture.refurbished.data.CommonRecipeProvider;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterRecipeBookSearchCategoriesEvent;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;

/**
 * Author: MrCrayfish
 */
@RegistryContainer(clientOnly = true)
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
        event.add(CommonRecipeProvider.create());
    }

    @SubscribeEvent
    private static void onRegisterRecipeCategories(RegisterRecipeBookSearchCategoriesEvent event)
    {
        ClientBootstrap.registerRecipeBookCategories(searchCategory -> {
            event.register(searchCategory.category(), searchCategory.included().get());
        });
    }
}
