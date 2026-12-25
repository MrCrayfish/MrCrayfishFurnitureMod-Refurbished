package com.mrcrayfish.furniture.refurbished.network.play;

import com.mrcrayfish.framework.api.network.MessageContext;
import com.mrcrayfish.furniture.refurbished.blockentity.INameable;
import com.mrcrayfish.furniture.refurbished.blockentity.IPaintable;
import com.mrcrayfish.furniture.refurbished.blockentity.RecycleBinBlockEntity;
import com.mrcrayfish.furniture.refurbished.client.ClientRecipes;
import com.mrcrayfish.furniture.refurbished.computer.app.HomeControl;
import com.mrcrayfish.furniture.refurbished.computer.app.PaddleBall;
import com.mrcrayfish.furniture.refurbished.core.ModItems;
import com.mrcrayfish.furniture.refurbished.crafting.WorkbenchContructingRecipe;
import com.mrcrayfish.furniture.refurbished.electricity.Connection;
import com.mrcrayfish.furniture.refurbished.electricity.IElectricityNode;
import com.mrcrayfish.furniture.refurbished.inventory.*;
import com.mrcrayfish.furniture.refurbished.item.PackageItem;
import com.mrcrayfish.furniture.refurbished.mail.DeliveryResult;
import com.mrcrayfish.furniture.refurbished.mail.DeliveryService;
import com.mrcrayfish.furniture.refurbished.network.Network;
import com.mrcrayfish.furniture.refurbished.network.message.*;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Intersectiond;
import org.joml.Vector3d;

/**
 * Class containing all the handling of network messages on the logical server side
 * <p>
 * Author: MrCrayfish
 */
public class ServerPlayHandler
{
    public static void handleMessageSetName(MessageSetName message, @Nullable Player player)
    {
        if(player == null)
            return;

        Level level = player.level();
        if(level.isLoaded(message.pos()) && level.getBlockEntity(message.pos()) instanceof INameable nameable && player instanceof ServerPlayer serverPlayer)
        {
            nameable.setName(serverPlayer, message.name().trim());
        }
    }

    public static void handleMessageSendPackage(MessageSendPackage message, @Nullable Player player, MessageContext context)
    {
        if(player instanceof ServerPlayer serverPlayer && serverPlayer.containerMenu instanceof PostBoxMenu menu)
        {
            Container container = menu.getContainer();
            if(container.isEmpty())
                return;

            // Check if all items in the container can be sent
            for(int i = 0; i < container.getContainerSize(); i++)
            {
                ItemStack stack = container.getItem(i);
                if(!stack.isEmpty() && DeliveryService.isBannedItem(stack))
                {
                    return;
                }
            }

            DeliveryService.get(serverPlayer.level().getServer()).ifPresent(service -> {
                ItemStack stack = PackageItem.create(container, message.message(), serverPlayer.nameAndId().name());
                DeliveryResult result = service.sendMail(message.mailboxId(), stack);
                if(result.success()) {
                    container.clearContent();
                    container.setChanged();
                    Network.getPlay().sendToPlayer(() -> serverPlayer, new MessageClearMessage());
                    Network.getPlay().sendToPlayer(() -> serverPlayer, new MessageShowDeliveryResult(result));
                } else {
                    result.message().ifPresent(s -> {
                        Network.getPlay().sendToPlayer(() -> serverPlayer, new MessageShowDeliveryResult(result));
                    });
                }
            });
        }
    }

    public static void handleMessageDeleteLink(MessageDeleteLink message, @Nullable Player player)
    {
        if(player != null && player.getMainHandItem().is(ModItems.WRENCH.get()))
        {
            if(player.isSpectator())
                return;

            Level level = player.level();
            Connection c = Connection.of(message.a(), message.b());
            if(level.isLoaded(c.getPosA()) && level.isLoaded(c.getPosB()))
            {
                // Check if the player is near the nodes that are being disconnected
                Vec3 a = Vec3.atCenterOf(c.getPosA());
                Vec3 b = Vec3.atCenterOf(c.getPosB());
                Vec3 eye = player.getEyePosition();
                double distance = Intersectiond.findClosestPointOnLineSegment(a.x, a.y, a.z, b.x, b.y, b.z, eye.x, eye.y, eye.z, new Vector3d()).distance(eye.x, eye.y, eye.z);
                if(distance > player.blockInteractionRange() + 1)
                    return;

                IElectricityNode nodeA = c.getNodeA(level);
                IElectricityNode nodeB = c.getNodeB(level);
                if(nodeA != null && nodeB != null && nodeA.isConnectedToNode(nodeB))
                {
                    nodeA.removeNodeConnection(c);
                    nodeB.removeNodeConnection(c);
                }
                else if(nodeA != null && nodeB == null)
                {
                    nodeA.removeNodeConnection(c);
                }
                else if(nodeA == null && nodeB != null)
                {
                    nodeB.removeNodeConnection(c);
                }
            }
        }
    }

    public static void handleMessageToggleSwitch(MessageTogglePower message, @Nullable Player player)
    {
        if(player != null && player.containerMenu instanceof IPowerSwitchMenu menu)
        {
            menu.toggle();
        }
    }

    public static void handleMessageTennisGame(MessagePaddleBall.Action message, @Nullable Player player)
    {
        if(player != null && player.containerMenu instanceof ComputerMenu menu)
        {
            if(menu.getComputer().getProgram() instanceof PaddleBall game)
            {
                game.update(message.action(), message.data());
            }
        }
    }

    public static void handleMessageComputerOpenProgram(MessageComputerOpenProgram message, @Nullable Player player)
    {
        if(player != null && player.containerMenu instanceof ComputerMenu menu)
        {
            menu.getComputer().launchProgram(message.id());
        }
    }

    public static void handleMessageUpdatePainting(MessageUpdatePainting message, @Nullable Player player)
    {
        // TODO could be interface for paintable menu when needed
        if(player != null && player.containerMenu instanceof DoorMatMenu menu)
        {
            IPaintable paintable = menu.getPaintable();
            if(paintable.isEditable())
            {
                paintable.setImage(message.image());
                paintable.setEditable(false);
                if(player instanceof ServerPlayer serverPlayer)
                {
                    serverPlayer.closeContainer();
                }

            }
        }
    }

    public static void handleMessageHomeControlToggle(MessageHomeControl.Toggle message, @Nullable Player player)
    {
        if(player != null && player.containerMenu instanceof ComputerMenu menu)
        {
            if(menu.getComputer().getProgram() instanceof HomeControl program)
            {
                program.toggleDevice(message.pos());
            }
        }
    }

    public static void handleMessageHomeControlUpdateAll(MessageHomeControl.UpdateAll message, @Nullable Player player)
    {
        if(player != null && player.containerMenu instanceof ComputerMenu menu)
        {
            if(menu.getComputer().getProgram() instanceof HomeControl program)
            {
                program.updateDevices(message.state());
            }
        }
    }

    public static void handleMessageWorkbenchSelectRecipe(MessageWorkbench.SelectRecipe message, @Nullable Player player)
    {
        if(player instanceof ServerPlayer serverPlayer)
        {
            serverPlayer.resetLastActionTime();
            if(player.containerMenu instanceof WorkbenchMenu menu && menu.stillValid(player) && !player.isSpectator())
            {
                if(menu.clickMenuButton(player, message.index()))
                {
                    menu.broadcastChanges();
                }
            }
        }
    }

    public static void handleMessageWorkbenchSearchNeighbours(MessageWorkbench.SearchNeighbours message, @Nullable Player player)
    {
        if(player instanceof ServerPlayer serverPlayer)
        {
            serverPlayer.resetLastActionTime();
            if(serverPlayer.containerMenu instanceof WorkbenchMenu menu && menu.stillValid(serverPlayer) && !serverPlayer.isSpectator())
            {
                menu.toggleSearchNeighbours();
            }
        }
    }

    public static void handleMessageWithdrawExperience(MessageWithdrawExperience message, Player player)
    {
        if(player instanceof ServerPlayer serverPlayer)
        {
            serverPlayer.resetLastActionTime();
            if(player.containerMenu instanceof RecycleBinMenu menu && menu.stillValid(player) && !player.isSpectator())
            {
                if(menu.getContainer() instanceof RecycleBinBlockEntity entity)
                {
                    entity.withdrawExperience(serverPlayer);
                }
            }
        }
    }

    public static void handleMessageWorkbenchSyncRecipes(MessageWorkbench.SyncRecipes message, Player player)
    {
        if(player instanceof LocalPlayer localPlayer)
        {
            var castedRecipes = message.recipes().stream().map(holder -> (RecipeHolder<WorkbenchContructingRecipe>) holder).toList();
            ((ClientRecipes.Access) localPlayer.connection).refurbished_furniture$clientRecipes().accept(castedRecipes);
        }
    }
}
