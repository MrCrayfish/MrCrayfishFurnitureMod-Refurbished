package com.mrcrayfish.furniture.refurbished.core;

import com.mrcrayfish.framework.api.client.registry.ClientRegistryEntry;
import com.mrcrayfish.framework.api.registry.RegistryContainer;
import com.mrcrayfish.furniture.refurbished.client.gui.screen.*;
import com.mrcrayfish.furniture.refurbished.inventory.*;
import com.mrcrayfish.furniture.refurbished.platform.ClientServices;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.jetbrains.annotations.NotNull;

@SuppressWarnings("unchecked")
@RegistryContainer(clientOnly = true)
public class ModMenuScreens
{
    public static final ClientRegistryEntry<MenuScreens.ScreenConstructor<@NotNull AbstractContainerMenu, @NotNull AbstractContainerScreen<@NotNull AbstractContainerMenu>>> FREEZER = ClientRegistryEntry.menuScreen(ModMenuTypes.FREEZER, () -> ClientServices.PLATFORM::createFreezerScreen);
    public static final ClientRegistryEntry<MenuScreens.ScreenConstructor<@NotNull AbstractContainerMenu, @NotNull AbstractContainerScreen<@NotNull AbstractContainerMenu>>> MICROWAVE = ClientRegistryEntry.menuScreen(ModMenuTypes.MICROWAVE, () -> ClientServices.PLATFORM::createMicrowaveScreen);
    public static final ClientRegistryEntry<MenuScreens.ScreenConstructor<@NotNull AbstractContainerMenu, @NotNull AbstractContainerScreen<@NotNull AbstractContainerMenu>>> STOVE = ClientRegistryEntry.menuScreen(ModMenuTypes.STOVE, () -> ClientServices.PLATFORM::createStoveScreen);
    public static final ClientRegistryEntry<MenuScreens.ScreenConstructor<@NotNull PostBoxMenu, @NotNull PostBoxScreen>> POST_BOX = ClientRegistryEntry.menuScreen(ModMenuTypes.POST_BOX, () -> PostBoxScreen::new);
    public static final ClientRegistryEntry<MenuScreens.ScreenConstructor<@NotNull ElectricityGeneratorMenu, @NotNull ElectricityGeneratorScreen>> ELECTRICITY_GENERATOR = ClientRegistryEntry.menuScreen(ModMenuTypes.ELECTRICITY_GENERATOR, () -> ElectricityGeneratorScreen::new);
    public static final ClientRegistryEntry<MenuScreens.ScreenConstructor<@NotNull RecycleBinMenu, @NotNull RecyclingBinScreen>> RECYCLE_BIN = ClientRegistryEntry.menuScreen(ModMenuTypes.RECYCLE_BIN, () -> RecyclingBinScreen::new);
    public static final ClientRegistryEntry<MenuScreens.ScreenConstructor<@NotNull ComputerMenu, @NotNull ComputerScreen>> COMPUTER = ClientRegistryEntry.menuScreen(ModMenuTypes.COMPUTER, () -> ComputerScreen::new);
    public static final ClientRegistryEntry<MenuScreens.ScreenConstructor<@NotNull DoorMatMenu, @NotNull DoorMatScreen>> DOOR_MAT = ClientRegistryEntry.menuScreen(ModMenuTypes.DOOR_MAT, () -> DoorMatScreen::new);
    public static final ClientRegistryEntry<MenuScreens.ScreenConstructor<@NotNull WorkbenchMenu, @NotNull WorkbenchScreen>> WORKBENCH = ClientRegistryEntry.menuScreen(ModMenuTypes.WORKBENCH, () -> WorkbenchScreen::new);
}
