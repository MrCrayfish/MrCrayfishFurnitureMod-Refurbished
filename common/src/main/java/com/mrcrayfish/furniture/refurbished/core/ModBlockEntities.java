package com.mrcrayfish.furniture.refurbished.core;

import com.mrcrayfish.framework.api.registry.RegistryContainer;
import com.mrcrayfish.framework.api.registry.RegistryEntry;
import com.mrcrayfish.furniture.refurbished.blockentity.*;
import com.mrcrayfish.furniture.refurbished.platform.Services;
import com.mrcrayfish.furniture.refurbished.util.Utils;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

/**
 * Author: MrCrayfish
 */
@RegistryContainer
public class ModBlockEntities
{
    public static final RegistryEntry<BlockEntityType<WorkbenchBlockEntity>> WORKBENCH = RegistryEntry.blockEntity(Utils.id("workbench"), WorkbenchBlockEntity::new, () -> new Block[] {
            ModBlocks.WORKBENCH.get(),
    });

    public static final RegistryEntry<BlockEntityType<DrawerBlockEntity>> DRAWER = RegistryEntry.blockEntity(Utils.id("drawer"), DrawerBlockEntity::new, () -> new Block[]{
            ModBlocks.DRAWER_OAK.get(),
            ModBlocks.DRAWER_SPRUCE.get(),
            ModBlocks.DRAWER_BIRCH.get(),
            ModBlocks.DRAWER_JUNGLE.get(),
            ModBlocks.DRAWER_ACACIA.get(),
            ModBlocks.DRAWER_DARK_OAK.get(),
            ModBlocks.DRAWER_MANGROVE.get(),
            ModBlocks.DRAWER_CHERRY.get(),
            ModBlocks.DRAWER_CRIMSON.get(),
            ModBlocks.DRAWER_WARPED.get(),
            ModBlocks.DRAWER_PALE_OAK.get(),
            ModBlocks.DRAWER_POPLAR.get(),
    });

    public static final RegistryEntry<BlockEntityType<CrateBlockEntity>> CRATE = RegistryEntry.blockEntity(Utils.id("crate"), CrateBlockEntity::new, () -> new Block[]{
            ModBlocks.CRATE_OAK.get(),
            ModBlocks.CRATE_SPRUCE.get(),
            ModBlocks.CRATE_BIRCH.get(),
            ModBlocks.CRATE_JUNGLE.get(),
            ModBlocks.CRATE_ACACIA.get(),
            ModBlocks.CRATE_DARK_OAK.get(),
            ModBlocks.CRATE_MANGROVE.get(),
            ModBlocks.CRATE_CHERRY.get(),
            ModBlocks.CRATE_CRIMSON.get(),
            ModBlocks.CRATE_WARPED.get(),
            ModBlocks.CRATE_PALE_OAK.get(),
            ModBlocks.CRATE_POPLAR.get(),
    });

    public static final RegistryEntry<BlockEntityType<KitchenDrawerBlockEntity>> KITCHEN_DRAWER = RegistryEntry.blockEntity(Utils.id("kitchen_drawer"), KitchenDrawerBlockEntity::new, () -> new Block[]{
            ModBlocks.KITCHEN_DRAWER_OAK.get(),
            ModBlocks.KITCHEN_DRAWER_SPRUCE.get(),
            ModBlocks.KITCHEN_DRAWER_BIRCH.get(),
            ModBlocks.KITCHEN_DRAWER_JUNGLE.get(),
            ModBlocks.KITCHEN_DRAWER_ACACIA.get(),
            ModBlocks.KITCHEN_DRAWER_DARK_OAK.get(),
            ModBlocks.KITCHEN_DRAWER_MANGROVE.get(),
            ModBlocks.KITCHEN_DRAWER_CHERRY.get(),
            ModBlocks.KITCHEN_DRAWER_CRIMSON.get(),
            ModBlocks.KITCHEN_DRAWER_WARPED.get(),
            ModBlocks.KITCHEN_DRAWER_PALE_OAK.get(),
            ModBlocks.KITCHEN_DRAWER_POPLAR.get(),
            ModBlocks.KITCHEN_DRAWER_WHITE.get(),
            ModBlocks.KITCHEN_DRAWER_ORANGE.get(),
            ModBlocks.KITCHEN_DRAWER_MAGENTA.get(),
            ModBlocks.KITCHEN_DRAWER_LIGHT_BLUE.get(),
            ModBlocks.KITCHEN_DRAWER_YELLOW.get(),
            ModBlocks.KITCHEN_DRAWER_LIME.get(),
            ModBlocks.KITCHEN_DRAWER_PINK.get(),
            ModBlocks.KITCHEN_DRAWER_GRAY.get(),
            ModBlocks.KITCHEN_DRAWER_LIGHT_GRAY.get(),
            ModBlocks.KITCHEN_DRAWER_CYAN.get(),
            ModBlocks.KITCHEN_DRAWER_PURPLE.get(),
            ModBlocks.KITCHEN_DRAWER_BLUE.get(),
            ModBlocks.KITCHEN_DRAWER_BROWN.get(),
            ModBlocks.KITCHEN_DRAWER_GREEN.get(),
            ModBlocks.KITCHEN_DRAWER_RED.get(),
            ModBlocks.KITCHEN_DRAWER_BLACK.get(),
    });

    public static final RegistryEntry<BlockEntityType<KitchenSinkBlockEntity>> KITCHEN_SINK = RegistryEntry.blockEntity(Utils.id("kitchen_sink"), KitchenSinkBlockEntity::new, () -> new Block[]{
            ModBlocks.KITCHEN_SINK_OAK.get(),
            ModBlocks.KITCHEN_SINK_SPRUCE.get(),
            ModBlocks.KITCHEN_SINK_BIRCH.get(),
            ModBlocks.KITCHEN_SINK_JUNGLE.get(),
            ModBlocks.KITCHEN_SINK_ACACIA.get(),
            ModBlocks.KITCHEN_SINK_DARK_OAK.get(),
            ModBlocks.KITCHEN_SINK_MANGROVE.get(),
            ModBlocks.KITCHEN_SINK_CHERRY.get(),
            ModBlocks.KITCHEN_SINK_CRIMSON.get(),
            ModBlocks.KITCHEN_SINK_WARPED.get(),
            ModBlocks.KITCHEN_SINK_PALE_OAK.get(),
            ModBlocks.KITCHEN_SINK_POPLAR.get(),
            ModBlocks.KITCHEN_SINK_WHITE.get(),
            ModBlocks.KITCHEN_SINK_ORANGE.get(),
            ModBlocks.KITCHEN_SINK_MAGENTA.get(),
            ModBlocks.KITCHEN_SINK_LIGHT_BLUE.get(),
            ModBlocks.KITCHEN_SINK_YELLOW.get(),
            ModBlocks.KITCHEN_SINK_LIME.get(),
            ModBlocks.KITCHEN_SINK_PINK.get(),
            ModBlocks.KITCHEN_SINK_GRAY.get(),
            ModBlocks.KITCHEN_SINK_LIGHT_GRAY.get(),
            ModBlocks.KITCHEN_SINK_CYAN.get(),
            ModBlocks.KITCHEN_SINK_PURPLE.get(),
            ModBlocks.KITCHEN_SINK_BLUE.get(),
            ModBlocks.KITCHEN_SINK_BROWN.get(),
            ModBlocks.KITCHEN_SINK_GREEN.get(),
            ModBlocks.KITCHEN_SINK_RED.get(),
            ModBlocks.KITCHEN_SINK_BLACK.get(),
    });

    public static final RegistryEntry<BlockEntityType<GrillBlockEntity>> GRILL = RegistryEntry.blockEntity(Utils.id("grill"), GrillBlockEntity::new, () -> new Block[]{
            ModBlocks.GRILL_WHITE.get(),
            ModBlocks.GRILL_ORANGE.get(),
            ModBlocks.GRILL_MAGENTA.get(),
            ModBlocks.GRILL_LIGHT_BLUE.get(),
            ModBlocks.GRILL_YELLOW.get(),
            ModBlocks.GRILL_LIME.get(),
            ModBlocks.GRILL_PINK.get(),
            ModBlocks.GRILL_GRAY.get(),
            ModBlocks.GRILL_LIGHT_GRAY.get(),
            ModBlocks.GRILL_CYAN.get(),
            ModBlocks.GRILL_PURPLE.get(),
            ModBlocks.GRILL_BLUE.get(),
            ModBlocks.GRILL_BROWN.get(),
            ModBlocks.GRILL_GREEN.get(),
            ModBlocks.GRILL_RED.get(),
            ModBlocks.GRILL_BLACK.get(),
    });

    public static final RegistryEntry<BlockEntityType<CoolerBlockEntity>> COOLER = RegistryEntry.blockEntity(Utils.id("cooler"), CoolerBlockEntity::new, () -> new Block[]{
            ModBlocks.COOLER_WHITE.get(),
            ModBlocks.COOLER_ORANGE.get(),
            ModBlocks.COOLER_MAGENTA.get(),
            ModBlocks.COOLER_LIGHT_BLUE.get(),
            ModBlocks.COOLER_YELLOW.get(),
            ModBlocks.COOLER_LIME.get(),
            ModBlocks.COOLER_PINK.get(),
            ModBlocks.COOLER_GRAY.get(),
            ModBlocks.COOLER_LIGHT_GRAY.get(),
            ModBlocks.COOLER_CYAN.get(),
            ModBlocks.COOLER_PURPLE.get(),
            ModBlocks.COOLER_BLUE.get(),
            ModBlocks.COOLER_BROWN.get(),
            ModBlocks.COOLER_GREEN.get(),
            ModBlocks.COOLER_RED.get(),
            ModBlocks.COOLER_BLACK.get(),
    });

    public static final RegistryEntry<BlockEntityType<FridgeBlockEntity>> FRIDGE = RegistryEntry.blockEntity(Utils.id("fridge"), FridgeBlockEntity::new, () -> new Block[]{
            ModBlocks.FRIDGE_LIGHT.get(),
            ModBlocks.FRIDGE_DARK.get()
    });

    public static final RegistryEntry<BlockEntityType<FreezerBlockEntity>> FREEZER = RegistryEntry.blockEntity(Utils.id("freezer"), Services.BLOCK_ENTITY::createFreezerBlockEntity, () -> new Block[]{
            ModBlocks.FREEZER_LIGHT.get(),
            ModBlocks.FREEZER_DARK.get()
    });

    public static final RegistryEntry<BlockEntityType<ToasterBlockEntity>> TOASTER = RegistryEntry.blockEntity(Utils.id("toaster"), ToasterBlockEntity::new, () -> new Block[]{
            ModBlocks.TOASTER_LIGHT.get(),
            ModBlocks.TOASTER_DARK.get()
    });

    public static final RegistryEntry<BlockEntityType<MicrowaveBlockEntity>> MICROWAVE = RegistryEntry.blockEntity(Utils.id("microwave"), MicrowaveBlockEntity::new, () -> new Block[]{
            ModBlocks.MICROWAVE_LIGHT.get(),
            ModBlocks.MICROWAVE_DARK.get()
    });

    public static final RegistryEntry<BlockEntityType<StoveBlockEntity>> STOVE = RegistryEntry.blockEntity(Utils.id("stove"), Services.BLOCK_ENTITY::createStoveBlockEntity, () -> new Block[]{
            ModBlocks.STOVE_LIGHT.get(),
            ModBlocks.STOVE_DARK.get()
    });

    public static final RegistryEntry<BlockEntityType<RangeHoodBlockEntity>> RANGE_HOOD = RegistryEntry.blockEntity(Utils.id("range_hood"), RangeHoodBlockEntity::new, () -> new Block[]{
            ModBlocks.RANGE_HOOD_LIGHT.get(),
            ModBlocks.RANGE_HOOD_DARK.get()
    });

    public static final RegistryEntry<BlockEntityType<CuttingBoardBlockEntity>> CUTTING_BOARD = RegistryEntry.blockEntity(Utils.id("cutting_board"), CuttingBoardBlockEntity::new, () -> new Block[]{
            ModBlocks.CUTTING_BOARD_OAK.get(),
            ModBlocks.CUTTING_BOARD_SPRUCE.get(),
            ModBlocks.CUTTING_BOARD_BIRCH.get(),
            ModBlocks.CUTTING_BOARD_JUNGLE.get(),
            ModBlocks.CUTTING_BOARD_ACACIA.get(),
            ModBlocks.CUTTING_BOARD_DARK_OAK.get(),
            ModBlocks.CUTTING_BOARD_MANGROVE.get(),
            ModBlocks.CUTTING_BOARD_CHERRY.get(),
            ModBlocks.CUTTING_BOARD_CRIMSON.get(),
            ModBlocks.CUTTING_BOARD_WARPED.get(),
            ModBlocks.CUTTING_BOARD_PALE_OAK.get(),
            ModBlocks.CUTTING_BOARD_POPLAR.get(),
    });

    public static final RegistryEntry<BlockEntityType<FryingPanBlockEntity>> FRYING_PAN = RegistryEntry.blockEntity(Utils.id("frying_pan"), FryingPanBlockEntity::new, () -> new Block[]{
            ModBlocks.FRYING_PAN.get()
    });

    public static final RegistryEntry<BlockEntityType<MailboxBlockEntity>> MAIL_BOX = RegistryEntry.blockEntity(Utils.id("mail_box"), MailboxBlockEntity::new, () -> new Block[]{
            ModBlocks.MAIL_BOX_OAK.get(),
            ModBlocks.MAIL_BOX_SPRUCE.get(),
            ModBlocks.MAIL_BOX_BIRCH.get(),
            ModBlocks.MAIL_BOX_JUNGLE.get(),
            ModBlocks.MAIL_BOX_ACACIA.get(),
            ModBlocks.MAIL_BOX_DARK_OAK.get(),
            ModBlocks.MAIL_BOX_MANGROVE.get(),
            ModBlocks.MAIL_BOX_CHERRY.get(),
            ModBlocks.MAIL_BOX_CRIMSON.get(),
            ModBlocks.MAIL_BOX_WARPED.get(),
            ModBlocks.MAIL_BOX_PALE_OAK.get(),
            ModBlocks.MAIL_BOX_POPLAR.get(),
    });

    public static final RegistryEntry<BlockEntityType<PostBoxBlockEntity>> POST_BOX = RegistryEntry.blockEntity(Utils.id("post_box"), PostBoxBlockEntity::new, () -> new Block[]{
            ModBlocks.POST_BOX.get()
    });

    public static final RegistryEntry<BlockEntityType<DoorbellBlockEntity>> DOORBELL = RegistryEntry.blockEntity(Utils.id("doorbell"), DoorbellBlockEntity::new, () -> new Block[]{
            ModBlocks.DOORBELL.get(),
    });

    public static final RegistryEntry<BlockEntityType<LightswitchBlockEntity>> LIGHTSWITCH = RegistryEntry.blockEntity(Utils.id("lightswitch"), LightswitchBlockEntity::new, () -> new Block[]{
            ModBlocks.LIGHTSWITCH_LIGHT.get(),
            ModBlocks.LIGHTSWITCH_DARK.get()
    });

    public static final RegistryEntry<BlockEntityType<LightingBlockEntity>> LIGHTING = RegistryEntry.blockEntity(Utils.id("ceiling_light"), LightingBlockEntity::new, () -> new Block[]{
            ModBlocks.CEILING_LIGHT_LIGHT.get(),
            ModBlocks.CEILING_LIGHT_DARK.get(),
            ModBlocks.LAMP_WHITE.get(),
            ModBlocks.LAMP_ORANGE.get(),
            ModBlocks.LAMP_MAGENTA.get(),
            ModBlocks.LAMP_LIGHT_BLUE.get(),
            ModBlocks.LAMP_YELLOW.get(),
            ModBlocks.LAMP_LIME.get(),
            ModBlocks.LAMP_PINK.get(),
            ModBlocks.LAMP_GRAY.get(),
            ModBlocks.LAMP_LIGHT_GRAY.get(),
            ModBlocks.LAMP_CYAN.get(),
            ModBlocks.LAMP_PURPLE.get(),
            ModBlocks.LAMP_BLUE.get(),
            ModBlocks.LAMP_BROWN.get(),
            ModBlocks.LAMP_GREEN.get(),
            ModBlocks.LAMP_RED.get(),
            ModBlocks.LAMP_BLACK.get()
    });

    public static final RegistryEntry<BlockEntityType<ElectricityGeneratorBlockEntity>> ELECTRICITY_GENERATOR = RegistryEntry.blockEntity(Utils.id("electricity_generator"), ElectricityGeneratorBlockEntity::new, () -> new Block[]{
            ModBlocks.ELECTRICITY_GENERATOR_LIGHT.get(),
            ModBlocks.ELECTRICITY_GENERATOR_DARK.get()
    });

    public static final RegistryEntry<BlockEntityType<StorageJarBlockEntity>> STORAGE_JAR = RegistryEntry.blockEntity(Utils.id("storage_jar"), StorageJarBlockEntity::new, () -> new Block[]{
            ModBlocks.STORAGE_JAR_OAK.get(),
            ModBlocks.STORAGE_JAR_SPRUCE.get(),
            ModBlocks.STORAGE_JAR_BIRCH.get(),
            ModBlocks.STORAGE_JAR_JUNGLE.get(),
            ModBlocks.STORAGE_JAR_ACACIA.get(),
            ModBlocks.STORAGE_JAR_DARK_OAK.get(),
            ModBlocks.STORAGE_JAR_MANGROVE.get(),
            ModBlocks.STORAGE_JAR_CHERRY.get(),
            ModBlocks.STORAGE_JAR_CRIMSON.get(),
            ModBlocks.STORAGE_JAR_WARPED.get(),
            ModBlocks.STORAGE_JAR_PALE_OAK.get(),
            ModBlocks.STORAGE_JAR_POPLAR.get(),
    });

    public static final RegistryEntry<BlockEntityType<RecycleBinBlockEntity>> RECYCLE_BIN = RegistryEntry.blockEntity(Utils.id("recycle_bin"), Services.BLOCK_ENTITY::createRecycleBinBlockEntity, () -> new Block[]{
            ModBlocks.RECYCLE_BIN.get()
    });

    public static final RegistryEntry<BlockEntityType<CeilingFanBlockEntity>> CEILING_FAN = RegistryEntry.blockEntity(Utils.id("ceiling_fan"), CeilingFanBlockEntity::new, () -> new Block[]{
            ModBlocks.CEILING_FAN_OAK_LIGHT.get(),
            ModBlocks.CEILING_FAN_SPRUCE_LIGHT.get(),
            ModBlocks.CEILING_FAN_BIRCH_LIGHT.get(),
            ModBlocks.CEILING_FAN_JUNGLE_LIGHT.get(),
            ModBlocks.CEILING_FAN_ACACIA_LIGHT.get(),
            ModBlocks.CEILING_FAN_DARK_OAK_LIGHT.get(),
            ModBlocks.CEILING_FAN_MANGROVE_LIGHT.get(),
            ModBlocks.CEILING_FAN_CHERRY_LIGHT.get(),
            ModBlocks.CEILING_FAN_CRIMSON_LIGHT.get(),
            ModBlocks.CEILING_FAN_WARPED_LIGHT.get(),
            ModBlocks.CEILING_FAN_PALE_OAK_LIGHT.get(),
            ModBlocks.CEILING_FAN_POPLAR_LIGHT.get(),
            ModBlocks.CEILING_FAN_OAK_DARK.get(),
            ModBlocks.CEILING_FAN_SPRUCE_DARK.get(),
            ModBlocks.CEILING_FAN_BIRCH_DARK.get(),
            ModBlocks.CEILING_FAN_JUNGLE_DARK.get(),
            ModBlocks.CEILING_FAN_ACACIA_DARK.get(),
            ModBlocks.CEILING_FAN_DARK_OAK_DARK.get(),
            ModBlocks.CEILING_FAN_MANGROVE_DARK.get(),
            ModBlocks.CEILING_FAN_CHERRY_DARK.get(),
            ModBlocks.CEILING_FAN_CRIMSON_DARK.get(),
            ModBlocks.CEILING_FAN_WARPED_DARK.get(),
            ModBlocks.CEILING_FAN_PALE_OAK_DARK.get(),
            ModBlocks.CEILING_FAN_POPLAR_DARK.get(),
    });

    public static final RegistryEntry<BlockEntityType<StorageCabinetBlockEntity>> STORAGE_CABINET = RegistryEntry.blockEntity(Utils.id("cabinet"), StorageCabinetBlockEntity::new, () -> new Block[]{
            ModBlocks.STORAGE_CABINET_OAK.get(),
            ModBlocks.STORAGE_CABINET_SPRUCE.get(),
            ModBlocks.STORAGE_CABINET_BIRCH.get(),
            ModBlocks.STORAGE_CABINET_JUNGLE.get(),
            ModBlocks.STORAGE_CABINET_ACACIA.get(),
            ModBlocks.STORAGE_CABINET_DARK_OAK.get(),
            ModBlocks.STORAGE_CABINET_MANGROVE.get(),
            ModBlocks.STORAGE_CABINET_CHERRY.get(),
            ModBlocks.STORAGE_CABINET_CRIMSON.get(),
            ModBlocks.STORAGE_CABINET_WARPED.get(),
            ModBlocks.STORAGE_CABINET_PALE_OAK.get(),
            ModBlocks.STORAGE_CABINET_POPLAR.get(),
            ModBlocks.KITCHEN_STORAGE_CABINET_OAK.get(),
            ModBlocks.KITCHEN_STORAGE_CABINET_SPRUCE.get(),
            ModBlocks.KITCHEN_STORAGE_CABINET_BIRCH.get(),
            ModBlocks.KITCHEN_STORAGE_CABINET_JUNGLE.get(),
            ModBlocks.KITCHEN_STORAGE_CABINET_ACACIA.get(),
            ModBlocks.KITCHEN_STORAGE_CABINET_DARK_OAK.get(),
            ModBlocks.KITCHEN_STORAGE_CABINET_MANGROVE.get(),
            ModBlocks.KITCHEN_STORAGE_CABINET_CHERRY.get(),
            ModBlocks.KITCHEN_STORAGE_CABINET_CRIMSON.get(),
            ModBlocks.KITCHEN_STORAGE_CABINET_WARPED.get(),
            ModBlocks.KITCHEN_STORAGE_CABINET_PALE_OAK.get(),
            ModBlocks.KITCHEN_STORAGE_CABINET_POPLAR.get(),
            ModBlocks.KITCHEN_STORAGE_CABINET_WHITE.get(),
            ModBlocks.KITCHEN_STORAGE_CABINET_ORANGE.get(),
            ModBlocks.KITCHEN_STORAGE_CABINET_MAGENTA.get(),
            ModBlocks.KITCHEN_STORAGE_CABINET_LIGHT_BLUE.get(),
            ModBlocks.KITCHEN_STORAGE_CABINET_YELLOW.get(),
            ModBlocks.KITCHEN_STORAGE_CABINET_LIME.get(),
            ModBlocks.KITCHEN_STORAGE_CABINET_PINK.get(),
            ModBlocks.KITCHEN_STORAGE_CABINET_GRAY.get(),
            ModBlocks.KITCHEN_STORAGE_CABINET_LIGHT_GRAY.get(),
            ModBlocks.KITCHEN_STORAGE_CABINET_CYAN.get(),
            ModBlocks.KITCHEN_STORAGE_CABINET_PURPLE.get(),
            ModBlocks.KITCHEN_STORAGE_CABINET_BLUE.get(),
            ModBlocks.KITCHEN_STORAGE_CABINET_BROWN.get(),
            ModBlocks.KITCHEN_STORAGE_CABINET_GREEN.get(),
            ModBlocks.KITCHEN_STORAGE_CABINET_RED.get(),
            ModBlocks.KITCHEN_STORAGE_CABINET_BLACK.get()
    });

    public static final RegistryEntry<BlockEntityType<PlateBlockEntity>> PLATE = RegistryEntry.blockEntity(Utils.id("plate"), PlateBlockEntity::new, () -> new Block[]{
            ModBlocks.PLATE.get()
    });

    public static final RegistryEntry<BlockEntityType<BasinBlockEntity>> BASIN = RegistryEntry.blockEntity(Utils.id("basin"), BasinBlockEntity::new, () -> new Block[]{
            ModBlocks.BASIN_OAK.get(),
            ModBlocks.BASIN_SPRUCE.get(),
            ModBlocks.BASIN_BIRCH.get(),
            ModBlocks.BASIN_JUNGLE.get(),
            ModBlocks.BASIN_ACACIA.get(),
            ModBlocks.BASIN_DARK_OAK.get(),
            ModBlocks.BASIN_MANGROVE.get(),
            ModBlocks.BASIN_CHERRY.get(),
            ModBlocks.BASIN_CRIMSON.get(),
            ModBlocks.BASIN_WARPED.get(),
            ModBlocks.BASIN_PALE_OAK.get(),
            ModBlocks.BASIN_POPLAR.get(),
            ModBlocks.BASIN_WHITE.get(),
            ModBlocks.BASIN_ORANGE.get(),
            ModBlocks.BASIN_MAGENTA.get(),
            ModBlocks.BASIN_LIGHT_BLUE.get(),
            ModBlocks.BASIN_YELLOW.get(),
            ModBlocks.BASIN_LIME.get(),
            ModBlocks.BASIN_PINK.get(),
            ModBlocks.BASIN_GRAY.get(),
            ModBlocks.BASIN_LIGHT_GRAY.get(),
            ModBlocks.BASIN_CYAN.get(),
            ModBlocks.BASIN_PURPLE.get(),
            ModBlocks.BASIN_BLUE.get(),
            ModBlocks.BASIN_BROWN.get(),
            ModBlocks.BASIN_GREEN.get(),
            ModBlocks.BASIN_RED.get(),
            ModBlocks.BASIN_BLACK.get()
    });

    public static final RegistryEntry<BlockEntityType<ToiletBlockEntity>> TOILET = RegistryEntry.blockEntity(Utils.id("toilet"), ToiletBlockEntity::new, () -> new Block[]{
            ModBlocks.TOILET_OAK.get(),
            ModBlocks.TOILET_SPRUCE.get(),
            ModBlocks.TOILET_BIRCH.get(),
            ModBlocks.TOILET_JUNGLE.get(),
            ModBlocks.TOILET_ACACIA.get(),
            ModBlocks.TOILET_DARK_OAK.get(),
            ModBlocks.TOILET_MANGROVE.get(),
            ModBlocks.TOILET_CHERRY.get(),
            ModBlocks.TOILET_CRIMSON.get(),
            ModBlocks.TOILET_WARPED.get(),
            ModBlocks.TOILET_PALE_OAK.get(),
            ModBlocks.TOILET_POPLAR.get(),
            ModBlocks.TOILET_WHITE.get(),
            ModBlocks.TOILET_ORANGE.get(),
            ModBlocks.TOILET_MAGENTA.get(),
            ModBlocks.TOILET_LIGHT_BLUE.get(),
            ModBlocks.TOILET_YELLOW.get(),
            ModBlocks.TOILET_LIME.get(),
            ModBlocks.TOILET_PINK.get(),
            ModBlocks.TOILET_GRAY.get(),
            ModBlocks.TOILET_LIGHT_GRAY.get(),
            ModBlocks.TOILET_CYAN.get(),
            ModBlocks.TOILET_PURPLE.get(),
            ModBlocks.TOILET_BLUE.get(),
            ModBlocks.TOILET_BROWN.get(),
            ModBlocks.TOILET_GREEN.get(),
            ModBlocks.TOILET_RED.get(),
            ModBlocks.TOILET_BLACK.get()
    });

    public static final RegistryEntry<BlockEntityType<BathBlockEntity>> BATH = RegistryEntry.blockEntity(Utils.id("bath"), BathBlockEntity::new, () -> new Block[]{
            ModBlocks.BATH_OAK.get(),
            ModBlocks.BATH_SPRUCE.get(),
            ModBlocks.BATH_BIRCH.get(),
            ModBlocks.BATH_JUNGLE.get(),
            ModBlocks.BATH_ACACIA.get(),
            ModBlocks.BATH_DARK_OAK.get(),
            ModBlocks.BATH_MANGROVE.get(),
            ModBlocks.BATH_CHERRY.get(),
            ModBlocks.BATH_CRIMSON.get(),
            ModBlocks.BATH_WARPED.get(),
            ModBlocks.BATH_PALE_OAK.get(),
            ModBlocks.BATH_POPLAR.get(),
            ModBlocks.BATH_WHITE.get(),
            ModBlocks.BATH_ORANGE.get(),
            ModBlocks.BATH_MAGENTA.get(),
            ModBlocks.BATH_LIGHT_BLUE.get(),
            ModBlocks.BATH_YELLOW.get(),
            ModBlocks.BATH_LIME.get(),
            ModBlocks.BATH_PINK.get(),
            ModBlocks.BATH_GRAY.get(),
            ModBlocks.BATH_LIGHT_GRAY.get(),
            ModBlocks.BATH_CYAN.get(),
            ModBlocks.BATH_PURPLE.get(),
            ModBlocks.BATH_BLUE.get(),
            ModBlocks.BATH_BROWN.get(),
            ModBlocks.BATH_GREEN.get(),
            ModBlocks.BATH_RED.get(),
            ModBlocks.BATH_BLACK.get()
    });

    public static final RegistryEntry<BlockEntityType<TelevisionBlockEntity>> TELEVISION = RegistryEntry.blockEntity(Utils.id("television"), TelevisionBlockEntity::new, () -> new Block[]{
            ModBlocks.TELEVISION.get()
    });

    public static final RegistryEntry<BlockEntityType<ComputerBlockEntity>> COMPUTER = RegistryEntry.blockEntity(Utils.id("computer"), ComputerBlockEntity::new, () -> new Block[]{
            ModBlocks.COMPUTER.get()
    });

    public static final RegistryEntry<BlockEntityType<DoorMatBlockEntity>> DOOR_MAT = RegistryEntry.blockEntity(Utils.id("door_mat"), DoorMatBlockEntity::new, () -> new Block[]{
            ModBlocks.DOOR_MAT.get()
    });
}
