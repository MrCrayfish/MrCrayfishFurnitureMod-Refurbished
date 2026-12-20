package com.mrcrayfish.furniture.refurbished.mixin;

import com.mrcrayfish.furniture.refurbished.block.TrampolineBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class NeoForgeEntityMixin
{
    @Shadow
    public boolean verticalCollisionBelow;

    @Inject(method = "restituteMovementAfterCollisions(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;ZZLnet/minecraft/world/phys/Vec3;)V", at = @At(value = "HEAD"), cancellable = true)
    private void refurbished_furniture$ApplyTrampolinePhysics(BlockPos effectPos, BlockState effectState, boolean xCollision, boolean zCollision, Vec3 movement, CallbackInfo ci)
    {
        if(!this.verticalCollisionBelow)
            return;

        Entity entity = (Entity) (Object) this;
        TrampolineBlock.FallPowerAccess access = (TrampolineBlock.FallPowerAccess) entity;
        float fallPower = access.refurbished_furniture$fallPower();
        if(fallPower <= 0)
            return;

        access.refurbished_furniture$resetFallPower();

        BlockPos pos = entity.getOnPosLegacy();
        BlockState state = entity.level().getBlockState(pos);
        if(state.getBlock() instanceof TrampolineBlock block)
        {
            block.applyPhysics(pos, state, entity, fallPower);
            ci.cancel();
        }
    }
}
