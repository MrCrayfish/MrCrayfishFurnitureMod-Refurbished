package com.mrcrayfish.furniture.refurbished.network.message;

import com.mrcrayfish.framework.api.network.MessageContext;
import com.mrcrayfish.framework.api.network.PlayMessageContext;
import com.mrcrayfish.furniture.refurbished.core.ModRecipeTypes;
import com.mrcrayfish.furniture.refurbished.network.play.ClientPlayHandler;
import com.mrcrayfish.furniture.refurbished.network.play.ServerPlayHandler;
import it.unimi.dsi.fastutil.ints.Int2IntOpenHashMap;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeMap;

import java.util.List;
import java.util.Map;

/**
 * Author: MrCrayfish
 */
public final class MessageWorkbench
{
    public record ItemCounts(Map<Integer, Integer> counts)
    {
        public static final StreamCodec<RegistryFriendlyByteBuf, ItemCounts> STREAM_CODEC = StreamCodec.of((buf, message) -> {
            buf.writeVarInt(message.counts.size());
            for(Map.Entry<Integer, Integer> entry : message.counts.entrySet()) {
                buf.writeInt(entry.getKey());
                buf.writeInt(entry.getValue());
            }
        }, buf -> {
            Map<Integer, Integer> counts = new Int2IntOpenHashMap();
            int size = buf.readVarInt();
            while(size-- > 0) {
                int itemId = buf.readInt();
                int count = buf.readInt();
                counts.put(itemId, count);
            }
            return new ItemCounts(counts);
        });

        public static void handle(ItemCounts message, MessageContext context)
        {
            context.execute(() -> ClientPlayHandler.handleMessageWorkbenchItemCounts(message));
            context.setHandled(true);
        }
    }

    public record SelectRecipe(int index)
    {
        public static final StreamCodec<RegistryFriendlyByteBuf, SelectRecipe> STREAM_CODEC = StreamCodec.of((buf, message) -> {
            buf.writeVarInt(message.index);
        }, buf -> {
            return new SelectRecipe(buf.readVarInt());
        });

        public static void handle(SelectRecipe message, PlayMessageContext context)
        {
            context.execute(() -> ServerPlayHandler.handleMessageWorkbenchSelectRecipe(message, context.getPlayer().orElse(null)));
            context.setHandled(true);
        }
    }

    public record SearchNeighbours()
    {
        public static final StreamCodec<RegistryFriendlyByteBuf, SearchNeighbours> STREAM_CODEC = StreamCodec.unit(new SearchNeighbours());

        public static void handle(SearchNeighbours message, PlayMessageContext context)
        {
            context.execute(() -> ServerPlayHandler.handleMessageWorkbenchSearchNeighbours(message, context.getPlayer().orElse(null)));
            context.setHandled(true);
        }
    }

    public record SyncRecipes(List<RecipeHolder<?>> recipes)
    {
        private static final StreamCodec<RegistryFriendlyByteBuf, List<RecipeHolder<?>>> RECIPE_HOLDER_LIST_STREAM_CODEC = RecipeHolder.STREAM_CODEC.apply(ByteBufCodecs.list());

        public static final StreamCodec<RegistryFriendlyByteBuf, SyncRecipes> STREAM_CODEC = StreamCodec.of((buf, message) -> {
            RECIPE_HOLDER_LIST_STREAM_CODEC.encode(buf, message.recipes);
        }, buf -> {
            var recipes = RECIPE_HOLDER_LIST_STREAM_CODEC.decode(buf);
            return new SyncRecipes(recipes);
        });

        public static void handle(SyncRecipes message, PlayMessageContext context)
        {
            context.execute(() -> ClientPlayHandler.handleMessageWorkbenchSyncRecipes(message, context.getPlayer().orElse(null)));
            context.setHandled(true);
        }

        public static SyncRecipes create(RecipeMap recipeMap)
        {
            return new SyncRecipes(List.copyOf(recipeMap.byType(ModRecipeTypes.WORKBENCH_CONSTRUCTING.get())));
        }
    }
}
