package com.mrcrayfish.furniture.refurbished.inventory;

import com.mrcrayfish.furniture.refurbished.blockentity.ElectricityGeneratorBlockEntity;
import com.mrcrayfish.furniture.refurbished.blockentity.IPowerSwitch;
import com.mrcrayfish.furniture.refurbished.core.ModMenuTypes;
import com.mrcrayfish.furniture.refurbished.inventory.slot.FuelSlot;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Author: MrCrayfish
 */
public class ElectricityGeneratorMenu extends SimpleContainerMenu implements IPowerSwitchMenu
{
    private final ContainerData data;
    private final Level level;

    public ElectricityGeneratorMenu(int windowId, Inventory playerInventory)
    {
        this(windowId, playerInventory, new SimpleContainer(1), new SimpleContainerData(8));
    }

    public ElectricityGeneratorMenu(int windowId, Inventory playerInventory, Container container, ContainerData data)
    {
        super(ModMenuTypes.ELECTRICITY_GENERATOR.get(), windowId, container);
        checkContainerSize(container, 1);
        checkContainerDataCount(data, 6);
        container.startOpen(playerInventory.player);
        this.data = data;
        this.level = playerInventory.player.level();
        this.addSlot(new FuelSlot(container, this, 0, 26, 42));
        this.addStandardInventorySlots(playerInventory, 8, 84);
        this.addDataSlots(data);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int slotIndex)
    {
        ItemStack stack = ItemStack.EMPTY;
        Slot slot = this.slots.get(slotIndex);
        if(slot.hasItem())
        {
            ItemStack slotStack = slot.getItem();
            stack = slotStack.copy();
            if(slotIndex < this.container.getContainerSize())
            {
                if(!this.moveItemStackTo(slotStack, this.container.getContainerSize(), this.slots.size(), true))
                {
                    return ItemStack.EMPTY;
                }
            }
            else if(this.isFuel(slotStack))
            {
                if(!this.moveItemStackTo(slotStack, 0, this.container.getContainerSize(), false))
                {
                    return ItemStack.EMPTY;
                }
            }
            else if(slotIndex < this.container.getContainerSize() + 27)
            {
                if(!this.moveItemStackTo(slotStack, this.container.getContainerSize() + 27, this.slots.size(), false))
                {
                    return ItemStack.EMPTY;
                }
            }
            else if(!this.moveItemStackTo(slotStack, this.container.getContainerSize(), this.slots.size() - 9, false))
            {
                return ItemStack.EMPTY;
            }

            if(slotStack.isEmpty())
            {
                slot.setByPlayer(ItemStack.EMPTY);
            }
            else
            {
                slot.setChanged();
            }
        }
        return stack;
    }

    public boolean isFuel(ItemStack stack)
    {
        return stack.has(DataComponents.COOKING_FUEL);
    }

    public int getEnergy()
    {
        var high = this.data.get(ElectricityGeneratorBlockEntity.DATA_ENERGY_HIGH);
        var low = this.data.get(ElectricityGeneratorBlockEntity.DATA_ENERGY_LOW);
        return (this.data.get(high) & 0xFFFF) << 16 | (this.data.get(low) & 0xFFFF);
    }

    public int getTotalEnergy()
    {
        var high = this.data.get(ElectricityGeneratorBlockEntity.DATA_TOTAL_ENERGY_HIGH);
        var low = this.data.get(ElectricityGeneratorBlockEntity.DATA_TOTAL_ENERGY_LOW);
        return (this.data.get(high) & 0xFFFF) << 16 | (this.data.get(low) & 0xFFFF);
    }

    public boolean isEnabled()
    {
        return this.data.get(ElectricityGeneratorBlockEntity.DATA_ENABLED) != 0;
    }

    public boolean isOverloaded()
    {
        return this.data.get(ElectricityGeneratorBlockEntity.DATA_OVERLOADED) != 0;
    }

    public boolean isPowered()
    {
        return this.data.get(ElectricityGeneratorBlockEntity.DATA_POWERED) != 0;
    }

    public int getNodeCount()
    {
        return this.data.get(ElectricityGeneratorBlockEntity.DATA_NODE_COUNT);
    }

    @Override
    public void toggle()
    {
        if(this.container instanceof IPowerSwitch powerSwitch)
        {
            powerSwitch.togglePower();
        }
    }
}
