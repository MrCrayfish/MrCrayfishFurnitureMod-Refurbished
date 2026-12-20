package com.mrcrayfish.furniture.refurbished.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.mrcrayfish.furniture.refurbished.block.TrampolineBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Author: MrCrayfish
 */
@Mixin(Entity.class)
public abstract class EntityMixin implements TrampolineBlock.FallPowerAccess
{
    @Unique
    private float refurbished_furniture$fallPower;

    @Override
    public float refurbished_furniture$fallPower()
    {
        return this.refurbished_furniture$fallPower;
    }

    @Override
    public void refurbished_furniture$resetFallPower()
    {
        this.refurbished_furniture$fallPower = 0;
    }

    @Inject(method = "getBlockJumpFactor", at = @At(value = "RETURN"), cancellable = true)
    private void refurbished_furniture$ModifyJumpFactor(CallbackInfoReturnable<Float> cir)
    {
        Entity entity = (Entity) (Object) this;
        BlockPos pos = entity.getBlockPosBelowThatAffectsMyMovement();
        BlockState state = entity.level().getBlockState(pos);
        if(state.getBlock() instanceof TrampolineBlock block)
        {
            cir.setReturnValue(block.getJumpModifier(entity.level(), state, pos));
        }
    }

    @Inject(method = "move", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getOnPosLegacy()Lnet/minecraft/core/BlockPos;"))
    private void refurbished_furniture$ApplyTrampolinePhysics(MoverType moverType, Vec3 delta, CallbackInfo ci, @Local(name = "movement") Vec3 movement, @Local(name = "movedVertically") boolean movedVertically)
    {
        if(movement.y < 0.0)
        {
            this.refurbished_furniture$fallPower -= (float) movement.y;
        }
    }
}
