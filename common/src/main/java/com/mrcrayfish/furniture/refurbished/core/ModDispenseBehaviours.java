package com.mrcrayfish.furniture.refurbished.core;

import com.mrcrayfish.furniture.refurbished.dispenser.SpatulaDispenseBehaviour;
import com.mrcrayfish.furniture.refurbished.util.Utils;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;

import java.util.List;

public class ModDispenseBehaviours
{
    public static final ResourceKey<List<DispenseBehavior>> SPATULA = key("spatula");
    public static final ResourceKey<List<DispenseBehavior>> KNIFE = key("knife");
    public static final ResourceKey<List<DispenseBehavior>> PACKAGE = key("package");

    private static ResourceKey<List<DispenseBehavior>> key(String id)
    {
        return ResourceKey.create(Registries.DISPENSE_BEHAVIOR, Utils.id(id));
    }

    public static void bootstrap(BootstrapContext<List<DispenseBehavior>> context)
    {
        context.register(SPATULA, List.of(SpatulaDispenseBehaviour.INSTANCE));
        context.register(KNIFE, List.of(SpatulaDispenseBehaviour.INSTANCE));
        context.register(PACKAGE, List.of(SpatulaDispenseBehaviour.INSTANCE));
    }
}
