package com.mrcrayfish.furniture.refurbished.dispenser;

import com.mojang.serialization.MapCodec;
import com.mrcrayfish.furniture.refurbished.block.FryingPanBlock;
import com.mrcrayfish.furniture.refurbished.blockentity.FryingPanBlockEntity;
import com.mrcrayfish.furniture.refurbished.blockentity.GrillBlockEntity;
import com.mrcrayfish.furniture.refurbished.item.PackageItem;
import com.mrcrayfish.furniture.refurbished.network.Network;
import com.mrcrayfish.furniture.refurbished.network.message.MessageToolAnimation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public class PackageDispenseBehaviour implements DispenseBehavior
{
    public static final PackageDispenseBehaviour INSTANCE = new PackageDispenseBehaviour();
    public static final MapCodec<PackageDispenseBehaviour> MAP_CODEC = MapCodec.unit(INSTANCE);

    @Override
    public DispenseResult execute(BlockSource source, ItemStack stack)
    {
        Direction direction = source.state().getValue(DispenserBlock.FACING);
        Vec3 pos = Vec3.atCenterOf(source.pos().relative(direction));
        PackageItem.getPackagedItems(stack).nonEmptyItemCopyStream().forEach(s -> {
            Containers.dropItemStack(source.level(), pos.x, pos.y, pos.z, s);
        });
        stack.shrink(1);
        return DispenseResult.success(stack);
    }

    @Override
    public MapCodec<? extends @NotNull DispenseBehavior> codec()
    {
        return MAP_CODEC;
    }
}
