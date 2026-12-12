package com.mrcrayfish.furniture.refurbished.core;

import com.mrcrayfish.framework.api.client.registry.ClientRegistryEntry;
import com.mrcrayfish.framework.api.registry.RegistryContainer;
import com.mrcrayfish.furniture.refurbished.blockentity.*;
import com.mrcrayfish.furniture.refurbished.client.renderer.blockentity.*;
import com.mrcrayfish.furniture.refurbished.client.renderer.blockentity.state.*;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import org.jetbrains.annotations.NotNull;

@RegistryContainer(clientOnly = true)
public class ModBlockEntityRenderers
{
    public static final ClientRegistryEntry<BlockEntityRendererProvider<@NotNull KitchenSinkBlockEntity, @NotNull FluidEntityRenderState>> KITCHEN_SINK = ClientRegistryEntry.blockEntityRendererProvider(ModBlockEntities.KITCHEN_SINK, () -> KitchenSinkBlockEntityRenderer::new);
    public static final ClientRegistryEntry<BlockEntityRendererProvider<@NotNull GrillBlockEntity, @NotNull GrillRenderState>> GRILL = ClientRegistryEntry.blockEntityRendererProvider(ModBlockEntities.GRILL, () -> GrillBlockEntityRenderer::new);
    public static final ClientRegistryEntry<BlockEntityRendererProvider<@NotNull ToasterBlockEntity, @NotNull ToasterRenderState>> TOASTER = ClientRegistryEntry.blockEntityRendererProvider(ModBlockEntities.TOASTER, () -> ToasterBlockEntityRenderer::new);
    public static final ClientRegistryEntry<BlockEntityRendererProvider<@NotNull CuttingBoardBlockEntity, @NotNull CuttingBoardRenderState>> CUTTING_BOARD = ClientRegistryEntry.blockEntityRendererProvider(ModBlockEntities.CUTTING_BOARD, () -> CuttingBoardBlockEntityRenderer::new);
    public static final ClientRegistryEntry<BlockEntityRendererProvider<@NotNull FryingPanBlockEntity, @NotNull FryingPanRenderState>> FRYING_PAN = ClientRegistryEntry.blockEntityRendererProvider(ModBlockEntities.FRYING_PAN, () -> FryingPanBlockEntityRenderer::new);
    public static final ClientRegistryEntry<BlockEntityRendererProvider<@NotNull StorageJarBlockEntity, @NotNull StorageJarRenderState>> STORAGE_JAR = ClientRegistryEntry.blockEntityRendererProvider(ModBlockEntities.STORAGE_JAR, () -> StorageJarRenderer::new);
    public static final ClientRegistryEntry<BlockEntityRendererProvider<@NotNull CeilingFanBlockEntity, @NotNull CeilingFanRenderState>> CEILING_FAN = ClientRegistryEntry.blockEntityRendererProvider(ModBlockEntities.CEILING_FAN, () -> CeilingFanBlockEntityRenderer::new);
    public static final ClientRegistryEntry<BlockEntityRendererProvider<@NotNull PlateBlockEntity, @NotNull PlateRenderState>> PLATE = ClientRegistryEntry.blockEntityRendererProvider(ModBlockEntities.PLATE, () -> PlateBlockEntityRenderer::new);
    public static final ClientRegistryEntry<BlockEntityRendererProvider<@NotNull BasinBlockEntity, @NotNull FluidEntityRenderState>> BASIN = ClientRegistryEntry.blockEntityRendererProvider(ModBlockEntities.BASIN, () -> BasinBlockEntityRenderer::new);
    public static final ClientRegistryEntry<BlockEntityRendererProvider<@NotNull ToiletBlockEntity, @NotNull FluidEntityRenderState>> TOILET = ClientRegistryEntry.blockEntityRendererProvider(ModBlockEntities.TOILET, () -> ToiletBlockEntityRenderer::new);
    public static final ClientRegistryEntry<BlockEntityRendererProvider<@NotNull BathBlockEntity, @NotNull FluidEntityRenderState>> BATH = ClientRegistryEntry.blockEntityRendererProvider(ModBlockEntities.BATH, () -> BathBlockEntityRenderer::new);
    public static final ClientRegistryEntry<BlockEntityRendererProvider<@NotNull TelevisionBlockEntity, @NotNull TelevisionRenderState>> TELEVISION = ClientRegistryEntry.blockEntityRendererProvider(ModBlockEntities.TELEVISION, () -> TelevisionBlockEntityRenderer::new);
    public static final ClientRegistryEntry<BlockEntityRendererProvider<@NotNull ComputerBlockEntity, @NotNull ComputerRenderState>> COMPUTER = ClientRegistryEntry.blockEntityRendererProvider(ModBlockEntities.COMPUTER, () -> ComputerBlockEntityRenderer::new);
    public static final ClientRegistryEntry<BlockEntityRendererProvider<@NotNull DoorMatBlockEntity, @NotNull DoorMatRenderState>> DOOR_MAT = ClientRegistryEntry.blockEntityRendererProvider(ModBlockEntities.DOOR_MAT, () -> DoorMatBlockEntityRenderer::new);
}
