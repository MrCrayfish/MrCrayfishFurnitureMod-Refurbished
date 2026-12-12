package com.mrcrayfish.furniture.refurbished.client.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;

/**
 * Author: MrCrayfish
 */
public class AudioHelper
{
    public static void playUISound(SoundEvent event, float pitch, float volume)
    {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(event), pitch, volume));
    }

    // TODO looping ui sound
}
