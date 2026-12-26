package com.mrcrayfish.furniture.refurbished;

import com.mrcrayfish.framework.FrameworkSetup;
import com.mrcrayfish.framework.api.datagen.FrameworkModelProvider;
import com.mrcrayfish.furniture.refurbished.blockentity.CuttingBoardBlockEntity;
import com.mrcrayfish.furniture.refurbished.blockentity.KitchenSinkBlockEntity;
import com.mrcrayfish.furniture.refurbished.blockentity.StorageJarBlockEntity;
import com.mrcrayfish.furniture.refurbished.blockentity.fluid.FluidContainer;
import com.mrcrayfish.furniture.refurbished.core.*;
import com.mrcrayfish.furniture.refurbished.data.*;
import com.mrcrayfish.furniture.refurbished.network.Network;
import com.mrcrayfish.furniture.refurbished.network.message.MessageSyncCuttingBoardRecipes;
import com.mrcrayfish.furniture.refurbished.network.message.MessageWorkbench;
import com.mrcrayfish.furniture.refurbished.platform.FabricFluidHelper;
import com.mrcrayfish.furniture.refurbished.util.Utils;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricDynamicRegistryProvider;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.references.ItemIds;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;

public class FurnitureMod implements ModInitializer, DataGeneratorEntrypoint
{
    public static final Fluid MILK = Registry.register(BuiltInRegistries.FLUID, Utils.id("milk"), new Fluid(Fluid.Properties.of().bucketItem(ItemIds.MILK_BUCKET))
    {
        @Override
        protected boolean canBeReplacedWith(FluidState state, BlockGetter level, BlockPos pos, FluidState other, Direction direction)
        {
            return true;
        }

        @Override
        protected Vec3 getFlow(BlockGetter getter, BlockPos pos, FluidState state)
        {
            return Vec3.ZERO;
        }

        @Override
        public int getTickDelay(LevelReader reader)
        {
            return 0;
        }

        @Override
        public float getHeight(FluidState state, BlockGetter getter, BlockPos pos)
        {
            return 0;
        }

        @Override
        public float getOwnHeight(FluidState state)
        {
            return 0;
        }

        @Override
        protected BlockState createLegacyBlock(FluidState state)
        {
            return Blocks.AIR.defaultBlockState();
        }

        @Override
        public boolean isSource(FluidState state)
        {
            return true;
        }

        @Override
        public boolean isFalling(FluidState fluidState)
        {
            return true;
        }

        @Override
        public int getAmount(FluidState state)
        {
            return 8;
        }

        @Override
        public VoxelShape getShape(FluidState state, BlockGetter getter, BlockPos pos)
        {
            return Shapes.empty();
        }

        @Override
        public Optional<SoundEvent> getPickupSound()
        {
            return Optional.of(SoundEvents.BUCKET_FILL);
        }
    });

    @Override
    public void onInitialize()
    {
        FrameworkSetup.run();
        Bootstrap.init();

        FluidStorage.SIDED.registerForBlockEntity((sink, direction) -> {
            return direction != Direction.DOWN ? ((FabricFluidHelper.FabricFluidContainer) sink.getFluidContainer()).getTank() : null;
        }, ModBlockEntities.KITCHEN_SINK.get());

        FluidStorage.SIDED.registerForBlockEntity((sink, direction) -> {
            return direction != Direction.DOWN ? ((FabricFluidHelper.FabricFluidContainer) sink.getFluidContainer()).getTank() : null;
        }, ModBlockEntities.BASIN.get());

        FluidStorage.SIDED.registerForBlockEntity((sink, direction) -> {
            return direction != Direction.DOWN ? ((FabricFluidHelper.FabricFluidContainer) sink.getFluidContainer()).getTank() : null;
        }, ModBlockEntities.BATH.get());

        FluidStorage.SIDED.registerForBlockEntity((sink, direction) -> {
            return direction != Direction.DOWN ? ((FabricFluidHelper.FabricFluidContainer) sink.getFluidContainer()).getTank() : null;
        }, ModBlockEntities.TOILET.get());

        UseBlockCallback.EVENT.register((player, world, hand, hitResult) -> {
            ItemStack heldItem = player.getItemInHand(hand);
            if(!world.isClientSide() && heldItem.is(ModItems.WRENCH.get())) {
                heldItem.use(world, player, hand);
                return InteractionResult.FAIL;
            }
            return InteractionResult.PASS;
        });

        AttackBlockCallback.EVENT.register((player, level, hand, pos, direction) -> {
            if(!player.isCrouching()) {
                if(level.getBlockEntity(pos) instanceof StorageJarBlockEntity storageJar && !storageJar.isEmpty()) {
                    if(!level.isClientSide()) {
                        storageJar.popItem(player.getDirection().getOpposite());
                    }
                }
                else if(level.getBlockEntity(pos) instanceof CuttingBoardBlockEntity cuttingBoard && !cuttingBoard.isEmpty()) {
                    if(!level.isClientSide()) {
                        cuttingBoard.removeItem();
                    }
                }
            }
            return InteractionResult.PASS;
        });

        // Custom interaction when using milk bucket on kitchen sink
        UseBlockCallback.EVENT.register((player, level, hand, hitResult) -> {
            ItemStack heldItem = player.getItemInHand(hand);
            if(level.getBlockEntity(hitResult.getBlockPos()) instanceof KitchenSinkBlockEntity sink) {
                if(hitResult.getDirection() != Direction.DOWN) {
                    FluidContainer container = sink.getFluidContainer();
                    if(container != null) {
                        if(heldItem.is(Items.MILK_BUCKET)) {
                            if(container.getStoredAmount() < container.getCapacity()) {
                                if(!level.isClientSide()) {
                                    container.push(MILK, FluidConstants.BUCKET, false);
                                }
                                player.setItemInHand(hand, new ItemStack(Items.BUCKET));
                                level.playSound(player, hitResult.getBlockPos(), SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
                                return InteractionResult.SUCCESS;
                            }
                        } else if(heldItem.is(Items.BUCKET)) {
                            if(container.getStoredFluid().defaultFluidState().isSourceOfType(MILK) && container.getStoredAmount() >= FluidConstants.BUCKET) {
                                if(!level.isClientSide()) {
                                    container.pull(FluidConstants.BUCKET, false);
                                }
                                heldItem.shrink(1);
                                if(heldItem.isEmpty()) {
                                    player.setItemInHand(hand, new ItemStack(Items.MILK_BUCKET));
                                } else {
                                    player.addItem(new ItemStack(Items.MILK_BUCKET));
                                }
                                level.playSound(player, hitResult.getBlockPos(), SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
                                return InteractionResult.SUCCESS;
                            }
                        }
                    }
                }
            }
            return InteractionResult.PASS;
        });

        ServerLifecycleEvents.SYNC_DATA_PACK_CONTENTS.register((player, joined) -> {
            var recipeMap = player.level().getServer().getRecipeManager().recipes;
            Network.getPlay().sendToPlayer(() -> player, MessageWorkbench.SyncRecipes.create(recipeMap));
            Network.getPlay().sendToPlayer(() -> player, MessageSyncCuttingBoardRecipes.create(recipeMap));
        });
    }

    @Override
    @SuppressWarnings("UnstableApiUsage")
    public void onInitializeDataGenerator(FabricDataGenerator generator)
    {
        FabricDataGenerator.Pack pack = generator.createPack();
        FabricTagsProvider.BlockTagsProvider blockTagsProvider = pack.addProvider((output, lookup) -> new FabricTagsProvider.BlockTagsProvider(output, lookup) {
            @Override
            protected void addTags(HolderLookup.Provider provider) {
                CommonBlockTagsProvider.addTags(this::tag);
            }
        });
        pack.addProvider((output, lookup) -> new FabricTagsProvider.ItemTagsProvider(output, lookup, blockTagsProvider) {
            @Override
            protected void addTags(HolderLookup.Provider provider) {
                CommonItemTagsProvider.addTags(this::tag);
            }
        });
        pack.addProvider((FabricDataGenerator.Pack.Factory<@NotNull FrameworkModelProvider>) output ->
            new FrameworkModelProvider(output, CommonBlockStatesGenerator::new, CommonItemModelsGenerator::new));

        pack.addProvider((output, lookup) -> new FabricDynamicRegistryProvider(output, lookup) {
            @Override
            protected void configure(HolderLookup.Provider registries, Entries entries) {
                entries.addAll(registries.lookupOrThrow(Registries.DAMAGE_TYPE));
                entries.addAll(registries.lookupOrThrow(Registries.BLOCK_SOUND_SET));
                entries.addAll(registries.lookupOrThrow(Registries.DISPENSE_BEHAVIOR));
                entries.addAll(registries.lookupOrThrow(Registries.RECIPE));
                entries.addAll(registries.lookupOrThrow(Registries.ADVANCEMENT));
                entries.addAll(registries.lookupOrThrow(Registries.LOOT_TABLE));
            }
            @Override
            public String getName() {
                return "Refurbished Dynamic Registries";
            }
        });
    }

    @Override
    public void buildRegistry(RegistrySetBuilder builder)
    {
        builder.add(Registries.DAMAGE_TYPE, ModDamageTypes::bootstrap);
        builder.add(Registries.BLOCK_SOUND_SET, ModBlockSoundSets::bootstrap);
        builder.add(Registries.DISPENSE_BEHAVIOR, ModDispenseBehaviours::bootstrap);
    }

    @Override
    public void buildReloadableRegistry(RegistrySetBuilder builder)
    {
        builder.add(CommonRecipeProvider.create()).add(Registries.LOOT_TABLE, new CommonLootTableProvider());
    }
}
