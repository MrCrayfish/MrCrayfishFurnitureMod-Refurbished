package com.mrcrayfish.furniture.refurbished.network.play;

import com.mrcrayfish.furniture.refurbished.Config;
import com.mrcrayfish.furniture.refurbished.blockentity.FryingPanBlockEntity;
import com.mrcrayfish.furniture.refurbished.blockentity.GrillBlockEntity;
import com.mrcrayfish.furniture.refurbished.blockentity.IWaterTap;
import com.mrcrayfish.furniture.refurbished.blockentity.TelevisionBlockEntity;
import com.mrcrayfish.furniture.refurbished.blockentity.fluid.FluidContainer;
import com.mrcrayfish.furniture.refurbished.blockentity.fluid.IFluidContainerBlock;
import com.mrcrayfish.furniture.refurbished.client.ClientComputer;
import com.mrcrayfish.furniture.refurbished.client.ClientRecipes;
import com.mrcrayfish.furniture.refurbished.client.FurnitureScreens;
import com.mrcrayfish.furniture.refurbished.client.ToolAnimationRenderer;
import com.mrcrayfish.furniture.refurbished.client.electricity.WrenchHandler;
import com.mrcrayfish.furniture.refurbished.client.gui.screen.PostBoxScreen;
import com.mrcrayfish.furniture.refurbished.client.gui.toast.ItemToast;
import com.mrcrayfish.furniture.refurbished.computer.client.graphics.PaddleBallGraphics;
import com.mrcrayfish.furniture.refurbished.crafting.WorkbenchContructingRecipe;
import com.mrcrayfish.furniture.refurbished.inventory.ComputerMenu;
import com.mrcrayfish.furniture.refurbished.inventory.WorkbenchMenu;
import com.mrcrayfish.furniture.refurbished.mail.Mailbox;
import com.mrcrayfish.furniture.refurbished.network.message.*;
import com.mrcrayfish.furniture.refurbished.util.Utils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

/**
 * Class containing all the handling of network messages on the client side
 * <p>
 * Author: MrCrayfish
 */
public class ClientPlayHandler
{
    public static void handleMessageSyncFluid(MessageSyncFluid message)
    {
        Minecraft mc = Minecraft.getInstance();
        Level level = Objects.requireNonNull(mc.level);
        if(level.getBlockEntity(message.pos()) instanceof IFluidContainerBlock block)
        {
            FluidContainer container = block.getFluidContainer();
            if(container != null)
            {
                container.handleSync(level, message.fluid(), message.amount());
            }
        }
    }

    public static void handleMessageFlipAnimation(MessageFlipAnimation message)
    {
        Minecraft mc = Minecraft.getInstance();
        Level level = Objects.requireNonNull(mc.level);
        if(level.getBlockEntity(message.pos()) instanceof GrillBlockEntity grill)
        {
            grill.playFlipAnimation(message.index());
        }
        else if(level.getBlockEntity(message.pos()) instanceof FryingPanBlockEntity fryingPan)
        {
            fryingPan.playFlipAnimation(message.index());
        }
    }

    public static void handleMessageClearMessage(MessageClearMessage message)
    {
        Minecraft mc = Minecraft.getInstance();
        if(mc.gui.screen() instanceof PostBoxScreen postBox)
        {
            postBox.clearMessage();
        }
    }

    public static void handleMessageDoorbell(MessageDoorbellNotification message)
    {
        if(Config.CLIENT.doorbellNotification.get())
        {
            Minecraft mc = Minecraft.getInstance();
            Component title = Utils.translation("gui", "doorbell_rang");
            Component description = Component.literal(message.name());
            mc.gui.toastManager().addToast(new ItemToast(title, description, new ItemStack(Items.BELL)));
        }
    }

    public static void handleMessageSyncLink(MessageSyncLink message)
    {
        WrenchHandler.get().setSelectedNodePos(message.pos());
    }

    public static void handleMessageTelevisionChannel(MessageTelevisionChannel message)
    {
        Minecraft mc = Minecraft.getInstance();
        Level level = Objects.requireNonNull(mc.level);
        if(level.getBlockEntity(message.pos()) instanceof TelevisionBlockEntity television)
        {
            television.setChannelFromId(message.channel());
        }
    }

    public static void handleMessageComputerState(MessageComputerState message)
    {
        Minecraft mc = Minecraft.getInstance();
        if(mc.player.containerMenu instanceof ComputerMenu menu)
        {
            ClientComputer computer = ((ClientComputer) menu.getComputer());
            computer.launchProgram(message.id());
        }
    }

    @Nullable
    private static PaddleBallGraphics getPaddleGame()
    {
        Minecraft mc = Minecraft.getInstance();
        if(mc.player.containerMenu instanceof ComputerMenu menu)
        {
            ClientComputer computer = ((ClientComputer) menu.getComputer());
            if(computer.getDisplayable() instanceof PaddleBallGraphics game)
            {
                return game;
            }
        }
        return null;
    }

    public static void handleMessageTennisGamePaddlePosition(MessagePaddleBall.PaddlePosition message)
    {
        PaddleBallGraphics game = getPaddleGame();
        if(game != null)
        {
            game.updatePaddles(message.playerPos(), message.opponentPos());
        }
    }

    public static void handleMessageTennisGameBallUpdate(MessagePaddleBall.BallUpdate message)
    {
        PaddleBallGraphics game = getPaddleGame();
        if(game != null)
        {
            game.updateBall(message.ballX(), message.ballY(), message.velocityX(), message.velocityY());
        }
    }

    public static void handleMessagePaddleBallEvent(MessagePaddleBall.Event message)
    {
        PaddleBallGraphics game = getPaddleGame();
        if(game != null)
        {
            game.handleEvent(message.data());
        }
    }

    public static void handleMessagePaddleBallOpponentName(MessagePaddleBall.OpponentName message)
    {
        PaddleBallGraphics game = getPaddleGame();
        if(game != null)
        {
            game.handleOpponentName(message.name());
        }
    }

    public static void handleMessageToolAnimation(MessageToolAnimation message)
    {
        switch(message.tool())
        {
            case SPATULA -> ToolAnimationRenderer.get().playSpatulaAnimation(message.pos(), message.direction());
            case KNIFE -> ToolAnimationRenderer.get().playKnifeAnimation(message.pos(), message.direction());
        }
    }

    public static void handleMessageFlushItem(MessageFlushItem message)
    {
        Minecraft mc = Minecraft.getInstance();
        if(mc.level != null && mc.level.getEntity(message.entityId()) instanceof ItemEntity entity)
        {
            Vec3 pos = Vec3.atCenterOf(message.pos());
            // TODO 1.21.10 can't reimplement at this time
            //EntityRenderState entityRenderState = mc.getEntityRenderDispatcher().extractEntity(entity, 1.0F);
            //mc.particleEngine.add(new ItemFlushParticle(dispatcher, buffers, mc.level, entity, pos));
            mc.level.removeEntity(message.entityId(), Entity.RemovalReason.DISCARDED);
        }
    }

    public static void handleMessageWaterTapAnimation(MessageWaterTapAnimation message)
    {
        Minecraft mc = Minecraft.getInstance();
        if(mc.level != null && mc.level.getBlockEntity(message.pos()) instanceof IWaterTap tap)
        {
            tap.playWaterAnimation();
        }
    }

    public static void handleMessageWorkbenchItemCounts(MessageWorkbench.ItemCounts message)
    {
        Minecraft mc = Minecraft.getInstance();
        if(mc.player != null && mc.player.containerMenu instanceof WorkbenchMenu menu)
        {
            menu.updateItemCounts(message.counts());
        }
    }

    public static void handleMessageNameMailbox(MessageNameMailbox message)
    {
        FurnitureScreens.openNameableScreen(message.pos(), Utils.translation("gui", "set_mailbox_name"), Mailbox.MAX_NAME_LENGTH);
    }

    public static void handleMessageShowDeliveryResult(MessageShowDeliveryResult message)
    {
        Minecraft mc = Minecraft.getInstance();
        if(mc.gui.screen() instanceof PostBoxScreen postBox)
        {
            postBox.showResponse(message.result());
        }
    }

    public static void handleMessageSyncCuttingBoardRecipes(MessageSyncCuttingBoardRecipes message)
    {
        ClientRecipes.get().ifPresent(recipes -> recipes.acceptCuttingBoardRecipes(message.recipes()));
    }

    public static void handleMessageWorkbenchSyncRecipes(MessageWorkbench.SyncRecipes message, Player player)
    {
        if(player instanceof LocalPlayer localPlayer)
        {
            var castedRecipes = message.recipes().stream().map(holder -> (RecipeHolder<WorkbenchContructingRecipe>) holder).toList();
            ((ClientRecipes.Access) localPlayer.connection).refurbished_furniture$clientRecipes().acceptWorkbenchRecipes(castedRecipes);
        }
    }
}
