package com.mrcrayfish.furniture.refurbished.electricity;

import com.mrcrayfish.furniture.refurbished.core.ModItems;
import com.mrcrayfish.furniture.refurbished.core.ModSounds;
import com.mrcrayfish.furniture.refurbished.network.Network;
import com.mrcrayfish.furniture.refurbished.network.message.MessageSyncLink;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Class to handle creating links between electric nodes
 * <p>
 * Author: MrCrayfish
 */
public class LinkManager
{
    public static final double MAX_LINK_LENGTH = 512; // TODO remove

    public static Optional<LinkManager> get(MinecraftServer server)
    {
        ServerLevel level = server.getLevel(Level.OVERWORLD);
        if(level != null)
        {
            return Optional.of(((Access) level).refurbished_furniture$GetLinkManager());
        }
        return Optional.empty();
    }

    private final Map<UUID, GlobalPos> selectedNodeMap = new HashMap<>();

    public void onNodeInteract(Level level, Player player, IElectricityNode node)
    {
        if(!node.isNodeValid())
            return;

        // Prevent interaction if reached connection limit
        if(node.isNodeConnectionLimitReached())
            return;

        // Start a new link if there is no usable node selected
        IElectricityNode selectedNode = this.getSelectedNode(level, player);
        if(selectedNode == null)
        {
            this.startLinking(level, player, node);
            return;
        }

        // Sources nodes can't connect to other source nodes
        if(selectedNode == node || selectedNode.isSourceNode() && node.isSourceNode())
            return;

        // Prevent interaction if link length has search max length
        int linkLength = (int) (Vec3.atCenterOf(selectedNode.getNodePosition()).distanceTo(Vec3.atCenterOf(node.getNodePosition())) + 0.5);
        if(linkLength > MAX_LINK_LENGTH)
            return;

        // Already linked, skip
        if(!selectedNode.connectToNode(node))
            return;

        // Allows the player to chain links more quickly. Sneaking will continue linking
        if(player.isCrouching() && !node.isNodeConnectionLimitReached())
        {
            this.startLinking(level, player, node);
            return;
        }

        this.stopLinking(player);
        level.playSound(null, node.getNodePosition(), ModSounds.ITEM_WRENCH_CONNECTED_LINK.get(), SoundSource.BLOCKS);
    }

    /**
     * Gets the node the player selected, or null if the player can't link from it any more. This
     * happens if the node was broken, unloaded, reached its link limit, or is in another dimension.
     */
    @Nullable
    private IElectricityNode getSelectedNode(Level level, Player player)
    {
        GlobalPos last = this.selectedNodeMap.get(player.getUUID());
        if(last == null || !last.dimension().equals(level.dimension()) || !level.isLoaded(last.pos()))
            return null;

        if(level.getBlockEntity(last.pos()) instanceof IElectricityNode node && !node.isNodeConnectionLimitReached())
            return node;

        return null;
    }

    private void startLinking(Level level, Player player, IElectricityNode node)
    {
        BlockPos pos = node.getNodePosition();
        this.selectedNodeMap.put(player.getUUID(), GlobalPos.of(level.dimension(), pos));
        level.playSound(null, pos, ModSounds.ITEM_WRENCH_SELECTED_NODE.get(), SoundSource.BLOCKS);
        Network.getPlay().sendToPlayer(() -> (ServerPlayer) player, new MessageSyncLink(pos));
    }

    private void stopLinking(Player player)
    {
        this.selectedNodeMap.remove(player.getUUID());
        Network.getPlay().sendToPlayer(() -> (ServerPlayer) player, new MessageSyncLink(null));
    }

    public void onPlayerTick(Player player)
    {
        GlobalPos last = this.selectedNodeMap.get(player.getUUID());
        if(last == null)
            return;

        if(!player.getMainHandItem().is(ModItems.WRENCH.get()) || !last.dimension().equals(player.level().dimension()))
        {
            this.stopLinking(player);
        }
    }

    public void onPlayerLoggedOut(Player player)
    {
        this.selectedNodeMap.remove(player.getUUID());
    }

    public interface Access
    {
        LinkManager refurbished_furniture$GetLinkManager();
    }
}