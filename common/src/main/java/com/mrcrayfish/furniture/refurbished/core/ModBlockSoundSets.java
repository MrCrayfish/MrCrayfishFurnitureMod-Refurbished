package com.mrcrayfish.furniture.refurbished.core;

import com.mrcrayfish.furniture.refurbished.util.Utils;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.sounds.BlockSoundSet;

public class ModBlockSoundSets
{
    public static final ResourceKey<BlockSoundSet> FRYING_PAN = ResourceKey.create(Registries.BLOCK_SOUND_SET, Utils.id("frying_pan"));

    public static void bootstrap(BootstrapContext<BlockSoundSet> context)
    {
        context.register(FRYING_PAN, new BlockSoundSet(ModSounds.FRYING_PAN_COLLECTION.get()));
    }
}
