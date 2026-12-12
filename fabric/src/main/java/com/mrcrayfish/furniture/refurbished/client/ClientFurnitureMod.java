package com.mrcrayfish.furniture.refurbished.client;

import com.mrcrayfish.furniture.refurbished.FurnitureMod;
import com.mrcrayfish.furniture.refurbished.client.electricity.WrenchHandler;
import com.mrcrayfish.furniture.refurbished.core.ModItems;
import com.mrcrayfish.furniture.refurbished.util.Utils;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderingRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.event.client.player.ClientPreAttackCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.resources.model.sprite.Material;

/**
 * Author: MrCrayfish
 */
public class ClientFurnitureMod implements ClientModInitializer
{
    @Override
    public void onInitializeClient()
    {
        ClientBootstrap.init();
        ClientBootstrap.registerBlockTintSources(BlockColorRegistry::register);
        ClientBootstrap.registerHudOverlays((id, overlay) -> HudElementRegistry.addLast(id, overlay::draw));
        ClientPreAttackCallback.EVENT.register((_, _, _) -> {
            Minecraft mc = Minecraft.getInstance();
            if(mc.player != null && mc.level != null) {
                if(mc.player.getMainHandItem().is(ModItems.WRENCH.get())) {
                    return WrenchHandler.get().onPerformAttack(mc.level);
                }
            }
            return false;
        });
        FluidRenderingRegistry.register(FurnitureMod.MILK, new FluidModel.Unbaked(new Material(Utils.id("block/milk_still")), new Material(Utils.id("block/milk_still")), null, null));
    }
}
