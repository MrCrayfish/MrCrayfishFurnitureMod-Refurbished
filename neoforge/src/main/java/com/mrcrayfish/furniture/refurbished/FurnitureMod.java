package com.mrcrayfish.furniture.refurbished;

import com.mrcrayfish.furniture.refurbished.blockentity.fluid.FluidContainer;
import com.mrcrayfish.furniture.refurbished.blockentity.fluid.IFluidContainerBlock;
import com.mrcrayfish.furniture.refurbished.core.ModBlockEntities;
import com.mrcrayfish.furniture.refurbished.network.Network;
import com.mrcrayfish.furniture.refurbished.network.message.MessageSyncCuttingBoardRecipes;
import com.mrcrayfish.furniture.refurbished.network.message.MessageWorkbench;
import com.mrcrayfish.furniture.refurbished.platform.NeoForgeFluidHelper;
import net.minecraft.core.Direction;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.transfer.item.VanillaContainerWrapper;
import net.neoforged.neoforge.transfer.item.WorldlyContainerWrapper;

@Mod(Constants.MOD_ID)
public class FurnitureMod
{
    public FurnitureMod(IEventBus bus)
    {
        NeoForgeMod.enableMilkFluid();
        bus.addListener(this::onCommonSetup);
        bus.addListener(this::onRegisterCapabilities);
        NeoForge.EVENT_BUS.addListener(this::onDatapackSync);
    }

    private void onCommonSetup(FMLCommonSetupEvent event)
    {
        event.enqueueWork(Bootstrap::init);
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
        var recipeMap = event.getPlayerList().getServer().getRecipeManager().recipeMap();
        MessageWorkbench.SyncRecipes workbenchRecipes = MessageWorkbench.SyncRecipes.create(recipeMap);
        MessageSyncCuttingBoardRecipes cuttingBoardRecipes = MessageSyncCuttingBoardRecipes.create(recipeMap);
        event.getRelevantPlayers().forEach(player -> {
            Network.getPlay().sendToPlayer(() -> player, workbenchRecipes);
            Network.getPlay().sendToPlayer(() -> player, cuttingBoardRecipes);
        });
    }
}