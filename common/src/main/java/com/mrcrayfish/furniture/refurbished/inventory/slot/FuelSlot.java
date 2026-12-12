package com.mrcrayfish.furniture.refurbished.inventory.slot;

import com.mrcrayfish.furniture.refurbished.inventory.ElectricityGeneratorMenu;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Author: MrCrayfish
 */
public class FuelSlot extends Slot
{
    private final ElectricityGeneratorMenu menu;

    public FuelSlot(Container container, ElectricityGeneratorMenu menu, int slot, int x, int y)
    {
        super(container, slot, x, y, Section.FUEL);
        this.menu = menu;
    }

    @Override
    public boolean mayPlace(ItemStack stack)
    {
        return this.menu.isFuel(stack);
    }
}
