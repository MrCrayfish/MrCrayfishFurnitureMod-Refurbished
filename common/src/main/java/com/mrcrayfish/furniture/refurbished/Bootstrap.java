package com.mrcrayfish.furniture.refurbished;

import com.mrcrayfish.framework.api.event.FrameworkPlayerEvents;
import com.mrcrayfish.framework.api.event.FrameworkTickEvents;
import com.mrcrayfish.furniture.refurbished.block.FryingPanBlock;
import com.mrcrayfish.furniture.refurbished.blockentity.CuttingBoardBlockEntity;
import com.mrcrayfish.furniture.refurbished.blockentity.FryingPanBlockEntity;
import com.mrcrayfish.furniture.refurbished.blockentity.GrillBlockEntity;
import com.mrcrayfish.furniture.refurbished.computer.Computer;
import com.mrcrayfish.furniture.refurbished.computer.IService;
import com.mrcrayfish.furniture.refurbished.computer.app.CoinMiner;
import com.mrcrayfish.furniture.refurbished.computer.app.HomeControl;
import com.mrcrayfish.furniture.refurbished.computer.app.Marketplace;
import com.mrcrayfish.furniture.refurbished.computer.app.PaddleBall;
import com.mrcrayfish.furniture.refurbished.core.ModBlocks;
import com.mrcrayfish.furniture.refurbished.core.ModDataComponents;
import com.mrcrayfish.furniture.refurbished.core.ModItems;
import com.mrcrayfish.furniture.refurbished.electricity.LinkManager;
import com.mrcrayfish.furniture.refurbished.image.PaletteImage;
import com.mrcrayfish.furniture.refurbished.item.PackageItem;
import com.mrcrayfish.furniture.refurbished.mail.DeliveryService;
import com.mrcrayfish.furniture.refurbished.network.Network;
import com.mrcrayfish.furniture.refurbished.network.message.MessageToolAnimation;
import com.mrcrayfish.furniture.refurbished.util.Utils;
import com.mrcrayfish.furniture.refurbished.util.reflection.ReflectedMethod;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.core.cauldron.CauldronInteractions;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Prediction;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.phys.Vec3;

/**
 * Author: MrCrayfish
 */
public class Bootstrap
{
    private static final ReflectedMethod<CauldronInteraction.Dispatcher, Void> DISPATCHER_PUT = new ReflectedMethod<>(CauldronInteraction.Dispatcher.class, "put", Item.class, CauldronInteraction.class);

    public static void init()
    {
        registerCauldronBehaviours();
        registerFrameworkEvents();

        Computer computer = Computer.get();
        computer.installProgram(Utils.id("paddle_ball"), PaddleBall::new);
        computer.installProgram(Utils.id("home_control"), HomeControl::new);
        computer.installProgram(Utils.id("marketplace"), Marketplace::new);
        computer.installProgram(Utils.id("coin_miner"), CoinMiner::new);
        computer.installService(PaddleBall.SERVICE);
    }

    private static void registerFrameworkEvents()
    {
        // Link Manager and Delivery Service events
        FrameworkTickEvents.START_SERVER.register(server -> {
            DeliveryService.get(server).ifPresent(service -> service.serverTick(server));
            Computer.get().getServices().forEach(IService::tick);
        });
        FrameworkTickEvents.END_PLAYER.register(player -> {
            MinecraftServer server = player.level().getServer();
            if(server != null) {
                LinkManager.get(server).ifPresent(manager -> manager.onPlayerTick(player));
            }
        });
        FrameworkPlayerEvents.LOGGED_OUT.register(player -> {
            MinecraftServer server = player.level().getServer();
            if(server != null) {
                LinkManager.get(server).ifPresent(manager -> manager.onPlayerLoggedOut(player));
            }
        });
    }

    private static void registerCauldronBehaviours()
    {
        // Adds the ability to remove the art from door mats by interacting with a water cauldron
        DISPATCHER_PUT.invoke(CauldronInteractions.WATER, ModBlocks.DOOR_MAT.get().asItem(), (CauldronInteraction) (state, level, pos, player, hand, stack) -> {
            Block block = Block.byItem(stack.getItem());
            if(block == ModBlocks.DOOR_MAT.get()) {
                PaletteImage image = stack.get(ModDataComponents.PALETTE_IMAGE.get());
                if(image != null) {
                    if(!level.isClientSide()) {
                        ItemStack copy = stack.copyWithCount(1);
                        copy.remove(ModDataComponents.PALETTE_IMAGE.get());
                        stack.shrink(1);
                        if(stack.isEmpty()) {
                            player.setItemInHand(hand, copy);
                        } else if (player.addItem(copy)) {
                            player.inventoryMenu.sendAllDataToRemote();
                        } else {
                            player.drop(copy, false, Prediction.SERVER_ONLY);
                        }
                        LayeredCauldronBlock.lowerFillLevel(state, level, pos);
                    }
                    return InteractionResult.SUCCESS;
                }
            }
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        });
    }
}
