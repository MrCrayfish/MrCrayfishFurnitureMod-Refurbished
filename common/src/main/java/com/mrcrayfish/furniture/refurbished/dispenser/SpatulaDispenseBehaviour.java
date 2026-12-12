package com.mrcrayfish.furniture.refurbished.dispenser;

import com.mojang.serialization.MapCodec;
import com.mrcrayfish.furniture.refurbished.block.FryingPanBlock;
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

public class SpatulaDispenseBehaviour implements DispenseBehavior
{
    public static final SpatulaDispenseBehaviour INSTANCE = new SpatulaDispenseBehaviour();
    public static final MapCodec<SpatulaDispenseBehaviour> MAP_CODEC = MapCodec.unit(INSTANCE);

    @Override
    public DispenseResult execute(BlockSource source, ItemStack stack)
    {
        Direction direction = source.state().getValue(DispenserBlock.FACING);

        // Handle interaction with grill
        BlockPos pos = source.pos().relative(direction).below();
        if(source.level().getBlockEntity(pos) instanceof GrillBlockEntity grill) {
            if(grill.flipItems()) {
                FryingPanBlock.playSpatulaScoopSound(source.level(), pos.above(), 0);
                Network.getPlay().sendToTrackingBlockEntity(() -> grill, new MessageToolAnimation(MessageToolAnimation.Tool.SPATULA, source.pos(), direction));
                return DispenseResult.success(stack);
            }
        }

        // Handle interaction with frying pan
        pos = source.pos().relative(direction);
        if(source.level().getBlockEntity(pos) instanceof FryingPanBlockEntity fryingPan) {
            if(fryingPan.isFlippingNeeded()) {
                fryingPan.flipItem();
                FryingPanBlock.playSpatulaScoopSound(source.level(), pos, 0.1875);
                Network.getPlay().sendToTrackingBlockEntity(() -> fryingPan, new MessageToolAnimation(MessageToolAnimation.Tool.SPATULA, source.pos(), direction));
                return DispenseResult.success(stack);
            }
        }

        // Otherwise do nothing
        return DispenseResult.failure(); // TODO 26.4 check
    }

    @Override
    public MapCodec<? extends @NotNull DispenseBehavior> codec()
    {
        return MAP_CODEC;
    }
}
