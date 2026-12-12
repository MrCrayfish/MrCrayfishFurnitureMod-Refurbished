package com.mrcrayfish.furniture.refurbished.core;

import com.mrcrayfish.framework.api.client.registry.ClientRegistryEntry;
import com.mrcrayfish.framework.api.registry.RegistryContainer;
import com.mrcrayfish.furniture.refurbished.client.renderer.entity.SeatRenderer;
import com.mrcrayfish.furniture.refurbished.entity.Seat;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import org.jetbrains.annotations.NotNull;

@RegistryContainer(clientOnly = true)
public class ModEntityRenderers
{
    public static final ClientRegistryEntry<EntityRendererProvider<@NotNull Seat>> SEAT = ClientRegistryEntry.entityRendererProvider(ModEntities.SEAT, () -> SeatRenderer::new);
}
