package com.mrcrayfish.furniture.refurbished.dispenser;

import com.mojang.serialization.MapCodec;
import com.mrcrayfish.furniture.refurbished.block.FryingPanBlock;
import com.mrcrayfish.furniture.refurbished.blockentity.CuttingBoardBlockEntity;
import com.mrcrayfish.furniture.refurbished.blockentity.FryingPanBlockEntity;
import com.mrcrayfish.furniture.refurbished.blockentity.GrillBlockEntity;
import com.mrcrayfish.furniture.refurbished.network.Network;
import com.mrcrayfish.furniture.refurbished.network.message.MessageToolAnimation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import org.jetbrains.annotations.NotNull;

public class KnifeDispenseBehaviour implements DispenseBehavior
{
    public static final KnifeDispenseBehaviour INSTANCE = new KnifeDispenseBehaviour();
    public static final MapCodec<KnifeDispenseBehaviour> MAP_CODEC = MapCodec.unit(INSTANCE);

    @Override
    public DispenseResult execute(BlockSource source, ItemStack stack)
    {
        Direction direction = source.state().getValue(DispenserBlock.FACING);
        BlockPos pos = source.pos().relative(direction);
        if(source.level().getBlockEntity(pos) instanceof CuttingBoardBlockEntity cuttingBoard) {
            if(cuttingBoard.sliceItem(source.level(), false)) {
                stack.hurtAndBreak(1, source.level(), null, item -> {
                    stack.setCount(0);
                });
                Network.getPlay().sendToTrackingBlockEntity(() -> cuttingBoard, new MessageToolAnimation(MessageToolAnimation.Tool.KNIFE, source.pos(), direction));
                return DispenseResult.success(stack);
            }
        }
        return DispenseResult.failure();
    }

    @Override
    public MapCodec<? extends @NotNull DispenseBehavior> codec()
    {
        return MAP_CODEC;
    }
}
