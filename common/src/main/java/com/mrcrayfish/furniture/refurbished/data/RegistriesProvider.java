package com.mrcrayfish.furniture.refurbished.data;

import com.mrcrayfish.furniture.refurbished.core.ModBlockSoundSets;
import com.mrcrayfish.furniture.refurbished.core.ModDamageTypes;
import com.mrcrayfish.furniture.refurbished.core.ModDispenseBehaviours;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;

/**
 * Author: MrCrayfish
 */
public class RegistriesProvider
{
    public static final RegistrySetBuilder BUILDER = new RegistrySetBuilder()
        .add(Registries.DAMAGE_TYPE, ModDamageTypes::bootstrap)
        .add(Registries.BLOCK_SOUND_SET, ModBlockSoundSets::bootstrap)
        .add(Registries.DISPENSE_BEHAVIOR, ModDispenseBehaviours::bootstrap);
}
