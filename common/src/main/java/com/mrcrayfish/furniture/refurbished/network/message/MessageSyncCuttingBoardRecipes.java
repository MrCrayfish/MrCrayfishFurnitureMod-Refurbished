package com.mrcrayfish.furniture.refurbished.network.message;

import com.mrcrayfish.framework.api.network.MessageContext;
import com.mrcrayfish.furniture.refurbished.core.ModRecipeTypes;
import com.mrcrayfish.furniture.refurbished.network.play.ClientPlayHandler;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeMap;

import java.util.ArrayList;
import java.util.List;

public record MessageSyncCuttingBoardRecipes(List<RecipeHolder<?>> recipes)
{
    public static final StreamCodec<RegistryFriendlyByteBuf, MessageSyncCuttingBoardRecipes> STREAM_CODEC = RecipeHolder.STREAM_CODEC
        .apply(ByteBufCodecs.list())
        .map(MessageSyncCuttingBoardRecipes::new, MessageSyncCuttingBoardRecipes::recipes);

    public static MessageSyncCuttingBoardRecipes create(RecipeMap map)
    {
        List<RecipeHolder<?>> recipes = new ArrayList<>();
        recipes.addAll(map.byType(ModRecipeTypes.CUTTING_BOARD_SLICING.get()));
        recipes.addAll(map.byType(ModRecipeTypes.CUTTING_BOARD_COMBINING.get()));
        return new MessageSyncCuttingBoardRecipes(recipes);
    }

    public static void handle(MessageSyncCuttingBoardRecipes message, MessageContext context)
    {
        context.execute(() -> ClientPlayHandler.handleMessageSyncCuttingBoardRecipes(message));
        context.setHandled(true);
    }
}
