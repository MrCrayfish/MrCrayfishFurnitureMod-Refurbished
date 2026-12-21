package com.mrcrayfish.furniture.refurbished.client;

import com.mrcrayfish.framework.api.datagen.FrameworkModelProvider;
import com.mrcrayfish.furniture.refurbished.Constants;
import com.mrcrayfish.furniture.refurbished.client.electricity.ElectricityRenderer;
import com.mrcrayfish.furniture.refurbished.core.ModBlockSoundSets;
import com.mrcrayfish.furniture.refurbished.core.ModDamageTypes;
import com.mrcrayfish.furniture.refurbished.core.ModDispenseBehaviours;
import com.mrcrayfish.furniture.refurbished.data.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;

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
    private static void onRegisterGuiOverlays(RegisterHudLayersEvent event)
    {
        ClientBootstrap.registerHudOverlays((id, overlay) -> {
            event.registerAboveAll(id, overlay::draw);
        });
    }

    @SubscribeEvent
    private static void onGatherDataRegistry(GatherDataRegistryEntriesEvent event)
    {
        event.add(CommonRecipeProvider.create());
        event.add(Registries.LOOT_TABLE, new CommonLootTableProvider());
        event.add(Registries.DAMAGE_TYPE, ModDamageTypes::bootstrap);
        event.add(Registries.BLOCK_SOUND_SET, ModBlockSoundSets::bootstrap);
        event.add(Registries.DISPENSE_BEHAVIOR, ModDispenseBehaviours::bootstrap);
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
        event.addProvider(NeoForgeBlockTagsProvider::new);
        event.addProvider(NeoForgeItemTagsProvider::new);
        event.addProvider(output -> new FrameworkModelProvider(output, CommonBlockStatesGenerator::new, CommonItemModelsGenerator::new));
    }

    @SubscribeEvent
    private static void onPrepareRenderBuffers(PrepareRenderBuffersEvent event)
    {
        ElectricityRenderer.get().preparePowerableArea(event.getLevelRenderState().cameraRenderState.pos);
    }

    @SubscribeEvent
    private static void onExtractLevel(ExtractLevelRenderStateEvent event)
    {
        ToolAnimationRenderer.get().extract();
    }

    @SubscribeEvent
    private static void onSubmitCustomGeo(SubmitCustomGeometryEvent event)
    {
        Vec3 camera = event.getLevelRenderState().cameraRenderState.pos;
        float partialTicks = event.getLevelRenderState().worldPartialTicks;
        ToolAnimationRenderer.get().submit(camera, partialTicks, event.getSubmitNodeCollector());
    }
}
