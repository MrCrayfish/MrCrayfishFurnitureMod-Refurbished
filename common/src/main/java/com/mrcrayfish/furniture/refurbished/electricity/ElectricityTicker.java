package com.mrcrayfish.furniture.refurbished.electricity;

import com.mrcrayfish.furniture.refurbished.Config;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import java.lang.ref.WeakReference;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/**
 * Author: MrCrayfish
 */
public final class ElectricityTicker
{
    // A network is searched again after this many ticks even if nothing reported a change
    private static final int MAX_NETWORK_AGE = 40;

    // How often a node checks that both ends of its links agree. Must be a power of two
    private static final int REPAIR_INTERVAL = 128;

    // How long a module that was just loaded keeps its power while the rest of its network loads
    private static final int SETTLE_TICKS = 100;

    private final Level level;
    private final Map<BlockPos, Entry<IModuleNode>> modules = new ConcurrentHashMap<>();
    private final Map<BlockPos, Entry<ISourceNode>> sources = new ConcurrentHashMap<>();
    private final Map<BlockPos, Network> networks = new ConcurrentHashMap<>();
    private boolean powerSourcesDirty;

    public ElectricityTicker(Level level)
    {
        this.level = level;
    }

    /**
     * Adds an electricity node to be ticked
     *
     * @param node a source or module node
     */
    public void addElectricityNode(IElectricityNode node)
    {
        long settleUntil = this.level.getGameTime() + SETTLE_TICKS;
        if(node instanceof IModuleNode module)
        {
            this.modules.put(node.getNodePosition(), new Entry<>(module, settleUntil));
        }
        else if(node instanceof ISourceNode source)
        {
            this.sources.put(node.getNodePosition(), new Entry<>(source, settleUntil));
        }
        this.invalidate(node.getNodePosition());
    }

    public void tick()
    {
        // If ticks are frozen, don't do anything
        if(!this.level.tickRateManager().runsNormally())
            return;

        if(this.level.isClientSide())
        {
            this.tickNodes(this.sources, entry -> this.searchNodes(entry.get()));
            this.refreshPowerSources();
        }
        else
        {
            this.tickNodes(this.sources, entry -> entry.get().earlyNodeTick(this.level));
        }

        this.tickNodes(this.modules, entry -> {
            IModuleNode module = entry.get();
            if(module.isNodeReceivingPower()) {
                entry.settleUntil = 0;
            }
            module.moduleTick(this.level);
        });
    }

    private <T extends IElectricityNode> void tickNodes(Map<BlockPos, Entry<T>> nodes, Consumer<Entry<T>> ticker)
    {
        long time = this.level.getGameTime();
        Iterator<Map.Entry<BlockPos, Entry<T>>> it = nodes.entrySet().iterator();
        while(it.hasNext())
        {
            Map.Entry<BlockPos, Entry<T>> next = it.next();
            BlockPos pos = next.getKey();
            T node = next.getValue().get();
            if(node == null || !node.isNodeValid())
            {
                it.remove();
                this.invalidate(pos);
                continue;
            }

            if(!this.level.shouldTickBlocksAt(pos))
                continue;

            if(!this.level.isClientSide())
            {
                // Spreads repairs at different times by using pos hash
                if(((time + pos.hashCode()) & (REPAIR_INTERVAL - 1)) == 0)
                {
                    node.repairNodeConnections();
                }
            }
            ticker.accept(next.getValue());
        }
    }

    /**
     * Gets the nodes that the given source can reach. The search only runs if something in the
     * powerable area changed since the last call, or if the last search is too old.
     *
     * @param source the source node
     * @return the result of the last search
     */
    public NodeSearchResult searchNodes(ISourceNode source)
    {
        BlockPos pos = source.getNodePosition();
        Network network = this.networks.get(pos);
        if(network == null || !network.isUsable(source, this.level.getGameTime()))
        {
            Network previous = network;
            network = new Network(source, this.level);
            this.networks.put(pos, network);
            this.powerSourcesDirty |= previous == null || !previous.result.nodes().equals(network.result.nodes());
        }
        return network.result;
    }

    /**
     * Drops the cached networks of every source that could reach the given position. Call this if
     * a link, a node, or the ability of a node to pass on power has changed.
     *
     * @param pos the position of the node that changed
     */
    public void invalidate(BlockPos pos)
    {
        if(this.networks.values().removeIf(network -> network.covers(pos)))
        {
            this.powerSourcesDirty = true;
        }
    }

    /**
     * @return True if the module was loaded a moment ago and hasn't received power since
     */
    public boolean isSettling(IModuleNode module)
    {
        Entry<IModuleNode> entry = this.modules.get(module.getNodePosition());
        return entry != null && this.level.getGameTime() < entry.settleUntil;
    }

    /**
     * Updates the known power sources of every module. Only used on the client.
     */
    private void refreshPowerSources()
    {
        if(!this.powerSourcesDirty)
            return;

        this.modules.values().forEach(entry -> {
            IModuleNode module = entry.get();
            if(module != null) {
                module.clearPowerSources();
            }
        });
        // Go through the sources and not the cached networks, since some may have just been dropped
        this.sources.values().forEach(entry -> {
            ISourceNode source = entry.get();
            if(source != null && source.isNodeValid()) {
                this.searchNodes(source).nodes().forEach(node -> node.getPowerSources().add(source.getNodePosition()));
            }
        });
        this.powerSourcesDirty = false;
    }

    public static ElectricityTicker get(Level level)
    {
        return ((ElectricityTicker.Access) level).refurbished_furniture$GetElectricityTicker();
    }

    private static final class Entry<T>
    {
        private final WeakReference<T> node;
        private long settleUntil;

        private Entry(T node, long settleUntil)
        {
            this.node = new WeakReference<>(node);
            this.settleUntil = settleUntil;
        }

        private T get()
        {
            return this.node.get();
        }
    }

    private static final class Network
    {
        private final ISourceNode source;
        private final NodeSearchResult result;
        private final int radius;
        private final long expires;

        private Network(ISourceNode source, Level level)
        {
            this.source = source;
            this.result = source.searchNodeNetwork(level.isClientSide());
            this.radius = Config.SERVER.electricity.powerableAreaRadius.get();
            int age = MAX_NETWORK_AGE / 2 + Math.floorMod(source.getNodePosition().hashCode(), MAX_NETWORK_AGE / 2);
            this.expires = level.getGameTime() + age;
        }

        private boolean isUsable(ISourceNode source, long time)
        {
            if(this.source != source || time >= this.expires || this.expires - time > MAX_NETWORK_AGE)
                return false;

            for(IElectricityNode node : this.result.nodes())
            {
                if(!node.isNodeValid())
                {
                    return false;
                }
            }
            return true;
        }

        private boolean covers(BlockPos pos)
        {
            BlockPos center = this.source.getNodePosition();
            return Math.abs(center.getX() - pos.getX()) <= this.radius && Math.abs(center.getY() - pos.getY()) <= this.radius && Math.abs(center.getZ() - pos.getZ()) <= this.radius;
        }
    }

    public interface Access
    {
        ElectricityTicker refurbished_furniture$GetElectricityTicker();
    }
}