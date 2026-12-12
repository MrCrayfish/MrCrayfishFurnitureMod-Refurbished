package com.mrcrayfish.furniture.refurbished.core;

import com.mojang.serialization.MapCodec;
import com.mrcrayfish.framework.api.registry.RegistryContainer;
import com.mrcrayfish.framework.api.registry.RegistryEntry;
import com.mrcrayfish.furniture.refurbished.dispenser.KnifeDispenseBehaviour;
import com.mrcrayfish.furniture.refurbished.dispenser.PackageDispenseBehaviour;
import com.mrcrayfish.furniture.refurbished.dispenser.SpatulaDispenseBehaviour;
import com.mrcrayfish.furniture.refurbished.util.Utils;

@RegistryContainer
public class ModDispenseBehaviourTypes
{
    public static final RegistryEntry<MapCodec<SpatulaDispenseBehaviour>> SPATULA = RegistryEntry.dispenseBehaviourType(Utils.id("spatula"), () -> SpatulaDispenseBehaviour.MAP_CODEC);
    public static final RegistryEntry<MapCodec<KnifeDispenseBehaviour>> KNIFE = RegistryEntry.dispenseBehaviourType(Utils.id("knife"), () -> KnifeDispenseBehaviour.MAP_CODEC);
    public static final RegistryEntry<MapCodec<PackageDispenseBehaviour>> PACKAGE = RegistryEntry.dispenseBehaviourType(Utils.id("package"), () -> PackageDispenseBehaviour.MAP_CODEC);
}
