
package com.mrcrayfish.furniture.refurbished.data;

import com.mrcrayfish.framework.Registration;
import com.mrcrayfish.furniture.refurbished.Constants;
import com.mrcrayfish.furniture.refurbished.block.DoorMatBlock;
import com.mrcrayfish.furniture.refurbished.core.ModDataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.data.loot.LootTableSubProvider;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.flag.FeatureFlags;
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

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Author: MrCrayfish
 */
public class CommonLootTableProvider extends LootTableProvider
{
    public CommonLootTableProvider()
    {
        super(
                Set.of(),
                List.of(new LootTableProvider.SubProviderEntry(
                        FurnitureBlock::new,
                        LootContextParamSets.BLOCK
                ))
        );
    }

    public static class FurnitureBlock extends BlockLootSubProvider
    {
        public FurnitureBlock(LootTableSubProvider.Context context)
        {
            super(Collections.emptySet(), FeatureFlags.REGISTRY.allFlags(), context);
        }

        @Override
        @SuppressWarnings("unchecked")
        public void run()
        {
            this.generate();

            Map<ResourceKey<LootTable>, LootTable.Builder> map;
            try
            {
                Field field = BlockLootSubProvider.class.getDeclaredField("map");
                field.setAccessible(true);
                map = (Map<ResourceKey<LootTable>, LootTable.Builder>) field.get(this);
            }
            catch(ReflectiveOperationException e)
            {
                throw new RuntimeException("Failed to access generated loot table map", e);
            }

            map.forEach((key, builder) -> this.output.accept(key, builder));

            Set<Identifier> missing = new HashSet<>();
            for(Identifier blockId : BuiltInRegistries.BLOCK.keySet())
            {
                if(blockId.getNamespace().equals(Constants.MOD_ID))
                {
                    Optional<ResourceKey<LootTable>> blockLootTableId = BuiltInRegistries.BLOCK.getValue(blockId).getLootTable();
                    if(blockLootTableId.isPresent() && blockLootTableId.get().identifier().getNamespace().equals(Constants.MOD_ID))
                    {
                        if(!map.containsKey(blockLootTableId.get()))
                        {
                            missing.add(blockId);
                        }
                    }
                }
            }

            if(!missing.isEmpty())
            {
                throw new IllegalStateException("Missing loot table(s) for %s".formatted(missing));
            }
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
                                    .apply(CopyComponentsFunction.copyComponentsFromBlockEntity(LootContextParams.BLOCK_ENTITY)
                                            .include(ModDataComponents.PALETTE_IMAGE.get())))));
        }

        private LootTable.Builder createDropWithName(Block block)
        {
            return LootTable.lootTable()
                    .withPool(this.applyExplosionCondition(block, LootPool.lootPool()
                            .setRolls(ContextIntProviders.exactly(1))
                            .add(LootItem.lootTableItem(block)
                                    .apply(CopyNameFunction.copyName(LootContext.BlockEntityTarget.BLOCK_ENTITY)))));
        }
    }
}
