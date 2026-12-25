package com.mrcrayfish.furniture.refurbished.blockentity;

import com.mojang.serialization.Codec;
import com.mrcrayfish.furniture.refurbished.Config;
import com.mrcrayfish.furniture.refurbished.block.ElectricityGeneratorBlock;
import com.mrcrayfish.furniture.refurbished.client.audio.AudioManager;
import com.mrcrayfish.furniture.refurbished.core.ModBlockEntities;
import com.mrcrayfish.furniture.refurbished.core.ModSounds;
import com.mrcrayfish.furniture.refurbished.electricity.NodeSearchResult;
import com.mrcrayfish.furniture.refurbished.inventory.BuildableContainerData;
import com.mrcrayfish.furniture.refurbished.inventory.ElectricityGeneratorMenu;
import com.mrcrayfish.furniture.refurbished.util.Utils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.component.CookingFuel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.level.storage.loot.providers.number.ints.ResolvableInt;
import net.minecraft.world.phys.Vec3;

/**
 * Author: MrCrayfish
 */
public class ElectricityGeneratorBlockEntity extends ElectricitySourceLootBlockEntity implements IProcessingBlock, IPowerSwitch, ILevelAudio
{
    public static final int DATA_ENERGY_LOW = 0;
    public static final int DATA_ENERGY_HIGH = 1;
    public static final int DATA_TOTAL_ENERGY_LOW = 2;
    public static final int DATA_TOTAL_ENERGY_HIGH = 3;
    public static final int DATA_ENABLED = 4;
    public static final int DATA_OVERLOADED = 5;
    public static final int DATA_POWERED = 6;
    public static final int DATA_NODE_COUNT = 7;

    protected final Vec3 audioPosition;
    protected int totalEnergy;
    protected int energy;
    protected boolean enabled;
    protected int nodeCount;

    protected final ContainerData data = new BuildableContainerData(builder -> {
        builder.add(DATA_ENERGY_LOW, () -> energy & 0xFFFF, value -> {});
        builder.add(DATA_ENERGY_HIGH, () -> energy >>> 16, value -> {});
        builder.add(DATA_TOTAL_ENERGY_LOW, () -> totalEnergy & 0xFFFF, value -> {});
        builder.add(DATA_TOTAL_ENERGY_HIGH, () -> totalEnergy >>> 16, value -> {});
        builder.add(DATA_ENABLED, () -> enabled ? 1 : 0, value -> {});
        builder.add(DATA_OVERLOADED, () -> overloaded ? 1 : 0, value -> {});
        builder.add(DATA_POWERED, () -> this.isNodePowered() ? 1 : 0, value -> {});
        builder.add(DATA_NODE_COUNT, () -> nodeCount, value -> {});
    });

    public ElectricityGeneratorBlockEntity(BlockPos pos, BlockState state)
    {
        this(ModBlockEntities.ELECTRICITY_GENERATOR.get(), pos, state);
    }

    public ElectricityGeneratorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state)
    {
        super(type, pos, state, 1);
        this.audioPosition = Vec3.atCenterOf(pos).add(0, -0.375, 0);
    }

    @Override
    public int getNodeMaximumConnections()
    {
        return Config.SERVER.electricity.maximumLinksPerElectricityGenerator.get();
    }

    @Override
    protected Component getDefaultName()
    {
        return Utils.translation("container", "electricity_generator");
    }

    @Override
    protected AbstractContainerMenu createMenu(int windowId, Inventory playerInventory)
    {
        if(!this.enabled)
        {
            this.searchNodeNetwork(false);
        }
        return new ElectricityGeneratorMenu(windowId, playerInventory, this, this.data);
    }

    @Override
    public boolean isMatchingContainerMenu(AbstractContainerMenu menu)
    {
        return menu instanceof ElectricityGeneratorMenu generator && generator.getContainer() == this;
    }

    @Override
    public SoundEvent getSound()
    {
        return ModSounds.BLOCK_ELECTRICITY_GENERATOR_ENGINE.get();
    }

    @Override
    public SoundSource getSource()
    {
        return SoundSource.BLOCKS;
    }

    @Override
    public Vec3 getAudioPosition()
    {
        return this.audioPosition;
    }

    @Override
    public boolean canPlayAudio()
    {
        return this.isNodePowered() && !this.isRemoved();
    }

    @Override
    public int getAudioHash()
    {
        return this.worldPosition.hashCode();
    }

    @Override
    public boolean isAudioEqual(ILevelAudio other)
    {
        return other == this;
    }

    @Override
    public boolean isNodePowered()
    {
        BlockState state = this.getBlockState();
        if(state.hasProperty(ElectricityGeneratorBlock.POWERED))
        {
            return state.getValue(ElectricityGeneratorBlock.POWERED);
        }
        return false;
    }

    @Override
    public void setNodePowered(boolean powered)
    {
        BlockState state = this.getBlockState();
        if(state.hasProperty(ElectricityGeneratorBlock.POWERED))
        {
            this.level.setBlock(this.worldPosition, state.setValue(ElectricityGeneratorBlock.POWERED, powered), Block.UPDATE_ALL);
        }
    }

    @Override
    public void togglePower()
    {
        this.enabled = !this.enabled;
        if(this.enabled)
        {
            NodeSearchResult result = this.searchNodeNetwork(false);
            if(!result.overloaded())
            {
                if(this.overloaded)
                {
                    this.overloaded = false;
                }
            }
            else
            {
                this.enabled = false;
            }
        }
        this.setChanged();
    }

    @Override
    public void onNodeOverloaded()
    {
        this.enabled = false;
        this.setChanged();
    }

    @Override
    public NodeSearchResult searchNodeNetwork(boolean cancelAtLimit)
    {
        NodeSearchResult result = super.searchNodeNetwork(cancelAtLimit);
        this.nodeCount = result.nodes().size();
        return result;
    }

    @Override
    public EnergyMode getEnergyMode()
    {
        return EnergyMode.ONLY_WHEN_PROCESSING;
    }

    @Override
    public int getEnergy()
    {
        // Free generator power
        if(Config.SERVER.electricity.cheats.freeGeneratorPower.get())
        {
            return 1;
        }
        return this.energy;
    }

    @Override
    public void addEnergy(int energy)
    {
        // Prevent removing energy if generator should provide free power
        if(energy < 0 && Config.SERVER.electricity.cheats.freeGeneratorPower.get())
            return;

        // Clamp energy to zero and positive numbers only
        this.energy = Math.max(0, this.energy + energy);

        // Make sure energy is saved by marking chunk as needing to be saved
        if(this.level != null)
        {
            this.level.blockEntityChanged(this.worldPosition);
        }
    }

    @Override
    public boolean requiresEnergy()
    {
        return true;
    }

    @Override
    public int retrieveEnergy(boolean simulate)
    {
        ItemStack stack = this.getItem(0);
        if(!stack.isEmpty())
        {
            int energy = this.getFuelTime(this.level, stack) * Config.SERVER.electricity.fuelToPowerRatio.get();
            if(energy > 0)
            {
                if(!simulate)
                {
                    ItemStackTemplate remainder = stack.getItem().getCraftingRemainder();
                    stack.shrink(1);
                    if(remainder != null)
                    {
                        if(stack.isEmpty())
                        {
                            this.setItem(0, remainder.create());
                        }
                        else
                        {
                            // Fallback and drop the item into the world
                            Vec3 pos = Vec3.atCenterOf(this.getBlockPos()).add(0, 0.5, 0);
                            Containers.dropItemStack(this.level, pos.x, pos.y, pos.z, remainder.create());
                        }
                    }
                    if(this.totalEnergy != energy)
                    {
                        this.totalEnergy = energy;
                        this.setChanged();
                    }
                }
                return energy;
            }
        }
        return 0;
    }

    @Override
    public int updateAndGetTotalProcessingTime()
    {
        return this.getTotalProcessingTime();
    }

    @Override
    public int getTotalProcessingTime()
    {
        return 1;
    }

    @Override
    public int getProcessingTime()
    {
        return 0;
    }

    @Override
    public void setProcessingTime(int time)
    {
        if(this.isNodePowered())
        {
            if(time == 0)
            {
                this.setNodePowered(false);
            }
        }
        else if(time == 1)
        {
            this.setNodePowered(true);
        }
    }

    @Override
    public void onCompleteProcess() {}

    @Override
    public boolean canProcess()
    {
        return this.enabled && !this.isNodeOverloaded();
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, ElectricityGeneratorBlockEntity generator)
    {
        AudioManager.get().playLevelAudio(generator);
    }

    @Override
    public void loadAdditional(ValueInput input)
    {
        super.loadAdditional(input);
        input.read("Enabled", Codec.BOOL).ifPresent(value -> this.enabled = value);
        input.getInt("Energy").ifPresent(value -> this.energy = Math.max(0, value));
        input.getInt("TotalEnergy").ifPresent(value -> this.totalEnergy = value);
    }

    @Override
    protected void saveAdditional(ValueOutput output)
    {
        super.saveAdditional(output);
        output.store("Enabled", Codec.BOOL, this.enabled);
        output.putInt("Energy", this.energy);
        output.putInt("TotalEnergy", this.totalEnergy);
    }

    @Override
    public void earlyNodeTick(Level level)
    {
        if(!level.isClientSide())
        {
            this.processTick();
        }
        super.earlyNodeTick(level);
    }

    private int getFuelTime(Level level, ItemStack fuelStack)
    {
        if(level instanceof ServerLevel serverLevel)
        {
            return ResolvableInt.getFromItem(fuelStack, DataComponents.COOKING_FUEL, CookingFuel::burnTime, this.getLootContext(serverLevel), 0);
        }
        return 0;
    }

    @Override
    public boolean canPlaceItem(int slotIndex, ItemStack stack)
    {
        return this.isFuel(stack) && super.canPlaceItem(slotIndex, stack);
    }

    @Override
    public boolean canTakeItem(Container container, int slotIndex, ItemStack stack)
    {
        return !this.isFuel(stack);
    }

    private boolean isFuel(ItemStack stack)
    {
        return stack.has(DataComponents.COOKING_FUEL);
    }
}
