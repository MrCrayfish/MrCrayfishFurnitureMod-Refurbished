package com.mrcrayfish.furniture.refurbished.platform;

import com.mrcrayfish.furniture.refurbished.inventory.FreezerMenu;
import com.mrcrayfish.furniture.refurbished.inventory.MicrowaveMenu;
import com.mrcrayfish.furniture.refurbished.inventory.StoveMenu;
import com.mrcrayfish.furniture.refurbished.platform.services.IMenuHelper;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerData;

/**
 * Author: MrCrayfish
 */
public class NeoForgeMenuHelper implements IMenuHelper
{
    @Override
    public FreezerMenu createFreezerMenu(int windowId, Inventory playerInventory)
    {
        return new FreezerMenu(windowId, playerInventory);
    }

    @Override
    public FreezerMenu createFreezerMenu(int windowId, Inventory playerInventory, Container container, ContainerData data)
    {
        return new FreezerMenu(windowId, playerInventory, container, data);
    }

    @Override
    public StoveMenu createStoveMenu(int windowId, Inventory playerInventory)
    {
        return new StoveMenu(windowId, playerInventory);
    }

    @Override
    public StoveMenu createStoveMenu(int windowId, Inventory playerInventory, Container container, ContainerData data)
    {
        return new StoveMenu(windowId, playerInventory, container, data);
    }

    @Override
    public MicrowaveMenu createMicrowaveMenu(int windowId, Inventory playerInventory)
    {
        return new MicrowaveMenu(windowId, playerInventory);
    }

    @Override
    public MicrowaveMenu createMicrowaveMenu(int windowId, Inventory playerInventory, Container container, ContainerData data)
    {
        return new MicrowaveMenu(windowId, playerInventory, container, data);
    }
}
