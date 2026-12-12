package com.mrcrayfish.furniture.refurbished.core;

import com.mrcrayfish.framework.api.client.registry.ClientRegistryEntry;
import com.mrcrayfish.framework.api.registry.RegistryContainer;
import com.mrcrayfish.furniture.refurbished.client.particle.BounceParticle;
import com.mrcrayfish.furniture.refurbished.client.particle.SteamParticle;
import com.mrcrayfish.furniture.refurbished.client.particle.SuperBounceParticle;
import com.mrcrayfish.furniture.refurbished.client.particle.TapWaterParticle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.core.particles.SimpleParticleType;
import org.jetbrains.annotations.NotNull;

@RegistryContainer(clientOnly = true)
public class ModParticleProviders
{
    public static final ClientRegistryEntry<ParticleProvider<@NotNull SimpleParticleType>> BOUNCE = ClientRegistryEntry.particleProvider(ModParticleTypes.BOUNCE, BounceParticle.Provider::new);
    public static final ClientRegistryEntry<ParticleProvider<@NotNull SimpleParticleType>> SUPER_BOUNCE = ClientRegistryEntry.particleProvider(ModParticleTypes.SUPER_BOUNCE, SuperBounceParticle.Provider::new);
    public static final ClientRegistryEntry<ParticleProvider<@NotNull SimpleParticleType>> STEAM = ClientRegistryEntry.particleProvider(ModParticleTypes.STEAM, SteamParticle.Provider::new);
    public static final ClientRegistryEntry<ParticleProvider<@NotNull SimpleParticleType>> TAP_WATER = ClientRegistryEntry.particleProvider(ModParticleTypes.TAP_WATER, TapWaterParticle.Provider::new);
}
