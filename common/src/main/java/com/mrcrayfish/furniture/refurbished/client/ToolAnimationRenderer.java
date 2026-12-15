package com.mrcrayfish.furniture.refurbished.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mrcrayfish.furniture.refurbished.client.tool.Tool;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Author: MrCrayfish
 */
public class ToolAnimationRenderer
{
    private static ToolAnimationRenderer instance;

    public static ToolAnimationRenderer get()
    {
        if(instance == null)
        {
            instance = new ToolAnimationRenderer();
        }
        return instance;
    }

    private final Map<BlockPos, Animation> animationMap = new HashMap<>();
    private final List<ToolAnimationRenderState> states = new ArrayList<>();

    private ToolAnimationRenderer() {}

    /**
     * Updates the animations and removes any that have finished
     */
    public void tick()
    {
        this.animationMap.entrySet().removeIf(entry -> {
            entry.getValue().tick();
            return entry.getValue().isFinished();
        });
    }

    public void extract()
    {
        this.states.clear();
        this.animationMap.forEach((_, animation) -> {
            this.states.add(animation.extract());
        });
    }

    /**
     * Renders all active animations in the level
     *
     * @param camera      the position of the camera
     * @param partialTick the current partial tick
     * @param collector   the collector for submitting geometry
     */
    public void submit(Vec3 camera, float partialTick, SubmitNodeCollector collector)
    {
        PoseStack poseStack = new PoseStack();
        poseStack.translate(-camera.x, -camera.y, -camera.z);
        this.states.forEach((state) -> {
            poseStack.pushPose();
            poseStack.translate(state.pos.getX() + 0.5, state.pos.getY(), state.pos.getZ() + 0.5);
            poseStack.rotate(Axis.YP.rotation(-Mth.HALF_PI * state.direction.get2DDataValue()));
            state.tool.transformer().accept(poseStack, state.time + partialTick);
            state.itemStackRenderState.submit(poseStack, collector, state.light, OverlayTexture.NO_OVERLAY, 0);
            poseStack.popPose();
        });
    }

    /**
     * Plays the spatula animation
     *
     * @param dispenserPos the block position of the dispenser that activated the tool
     * @param direction    the facing direction of the dispenser
     */
    public void playSpatulaAnimation(BlockPos dispenserPos, Direction direction)
    {
        this.animationMap.put(dispenserPos, new Animation(Tool.SPATULA, dispenserPos.relative(direction), direction));
    }

    /**
     * Plays the knife animation
     *
     * @param dispenserPos the block position of the dispenser that activated the tool
     * @param direction    the facing direction of the dispenser
     */
    public void playKnifeAnimation(BlockPos dispenserPos, Direction direction)
    {
        this.animationMap.put(dispenserPos, new Animation(Tool.KNIFE, dispenserPos.relative(direction), direction));
    }

    private static class Animation
    {
        private final Tool tool;
        private final BlockPos pos;
        private final Direction direction;
        private int time;

        public Animation(Tool tool, BlockPos pos, Direction direction)
        {
            this.tool = tool;
            this.pos = pos;
            this.direction = direction;
        }

        /**
         * @return True if the animation has finished playing
         */
        private boolean isFinished()
        {
            return this.time >= this.tool.animationTime();
        }

        /**
         * Updates the animation time
         */
        private void tick()
        {
            if(this.time < this.tool.animationTime())
            {
                this.time++;
            }
        }

        private ToolAnimationRenderState extract()
        {
            Minecraft mc = Minecraft.getInstance();
            ItemStackRenderState state = new ItemStackRenderState();
            mc.getItemModelResolver().updateForTopItem(state, tool.stackSupplier().get(), ItemDisplayContext.NONE, mc.level, null, 0);
            return new ToolAnimationRenderState(state, this.tool, this.pos, this.direction, getLight(this.pos), this.time);
        }

        private static int getLight(BlockPos toolPos)
        {
            Minecraft mc = Minecraft.getInstance();
            return mc.level != null ? LightCoordsUtil.getLightCoords(mc.level, toolPos) : 0;
        }
    }

    private record ToolAnimationRenderState(ItemStackRenderState itemStackRenderState, Tool tool, BlockPos pos, Direction direction, int light, int time) {}
}
