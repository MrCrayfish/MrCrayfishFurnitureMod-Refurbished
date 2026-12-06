package com.mrcrayfish.furniture.refurbished.data;

import com.mrcrayfish.framework.Registration;
import com.mrcrayfish.furniture.refurbished.Constants;
import com.mrcrayfish.furniture.refurbished.block.DoorMatBlock;
import com.mrcrayfish.furniture.refurbished.core.ModDataComponents;
import com.mrcrayfish.furniture.refurbished.util.reflection.ReflectedField;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.CopyComponentsFunction;
import net.minecraft.world.level.storage.loot.functions.CopyNameFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

/**
 * Author: MrCrayfish
 */
public class CommonLootTableProvider extends LootTableProvider
{
    public CommonLootTableProvider()
    {
        super(Set.of(), List.of(new LootTableProvider.SubProviderEntry(FurnitureBlock::new, LootContextParamSets.BLOCK)));
    }

    public static class FurnitureBlock extends BlockLootSubProvider
    {
        protected FurnitureBlock(LootTableSubProvider.Context output)
        {
            super(Collections.emptySet(), FeatureFlagSet.of(), output);
        }

        private final java.util.Map<ResourceKey<LootTable>, LootTable.Builder> custom = new java.util.LinkedHashMap<>();

        @Override
        public void add(Block block, LootTable.Builder builder)
        {
            this.custom.put(block.getLootTable().orElseThrow(), builder);
        }

        @Override
        public void run()
        {
            this.generate();
            this.custom.forEach(this.output::accept);
        }

        @Override
        public void generate()
        {
            Registration.get(Registries.BLOCK).stream().filter(entry -> entry.getId().getNamespace().equals(Constants.MOD_ID)).forEach(entry -> {
                Block block = (Block) entry.get();
                if(block instanceof DropWithName) {
                    this.add(block, this::createDropWithName);
                } else if(block instanceof DoorMatBlock) {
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
                        .apply(CopyComponentsFunction.copyComponentsFromBlockEntity(LootContextParams.BLOCK_ENTITY)
                            .include(ModDataComponents.PALETTE_IMAGE.get())))));
        }

        private LootTable.Builder createDropWithName(Block block)
        {
            return LootTable.lootTable()
                .withPool(this.applyExplosionCondition(block, LootPool.lootPool()
                    .setRolls(ContextIntProviders.exactly(1))
                    .add(LootItem.lootTableItem(block)
                        .apply(CopyNameFunction.copyName(LootContext.BlockEntityTarget.BLOCK_ENTITY))))); // TODO test 1.21.11
        }
    }
}
