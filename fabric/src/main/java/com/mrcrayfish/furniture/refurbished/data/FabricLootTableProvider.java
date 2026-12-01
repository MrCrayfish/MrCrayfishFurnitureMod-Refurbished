package com.mrcrayfish.furniture.refurbished.data;

import com.mrcrayfish.framework.Registration;
import com.mrcrayfish.furniture.refurbished.Constants;
import com.mrcrayfish.furniture.refurbished.block.DoorMatBlock;
import com.mrcrayfish.furniture.refurbished.core.ModDataComponents;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.CopyComponentsFunction;
import net.minecraft.world.level.storage.loot.functions.CopyNameFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

import java.util.concurrent.CompletableFuture;

public class FabricLootTableProvider extends FabricBlockLootSubProvider
{
    public FabricLootTableProvider(
            FabricPackOutput output,
            CompletableFuture<HolderLookup.Provider> registries)
    {
        super(output, registries);
    }

    @Override
    public void generate()
    {
        Registration.get(Registries.BLOCK)
                .stream()
                .filter(entry -> entry.getId().getNamespace().equals(Constants.MOD_ID))
                .forEach(entry -> {
                    Block block = (Block) entry.get();

                    if (block instanceof DropWithName) {
                        this.add(block, this::createDropWithName);
                    } else if (block instanceof DoorMatBlock) {
                        this.add(block, this::createDoorMatLootPool);
                    } else {
                        this.dropSelf(block);
                    }
                });
    }

    private LootTable.Builder createDoorMatLootPool(Block block)
    {
        return LootTable.lootTable()
                .withPool(this.applyExplosionCondition(block, LootPool.lootPool()
                        .setRolls(ContextIntProviders.exactly(1))
                        .add(LootItem.lootTableItem(block)
                                .apply(CopyComponentsFunction.copyComponentsFromBlockEntity(
                                                LootContextParams.BLOCK_ENTITY)
                                        .include(ModDataComponents.PALETTE_IMAGE.get())))));
    }

    private LootTable.Builder createDropWithName(Block block)
    {
        return LootTable.lootTable()
                .withPool(this.applyExplosionCondition(block, LootPool.lootPool()
                        .setRolls(ContextIntProviders.exactly(1))
                        .add(LootItem.lootTableItem(block)
                                .apply(CopyNameFunction.copyName(
                                        LootContext.BlockEntityTarget.BLOCK_ENTITY)))));
    }
}