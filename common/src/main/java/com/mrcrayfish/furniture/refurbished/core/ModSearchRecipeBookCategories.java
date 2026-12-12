package com.mrcrayfish.furniture.refurbished.core;

import net.minecraft.world.item.crafting.RecipeBookCategory;

import java.util.function.Supplier;

public final class ModSearchRecipeBookCategories
{
    public static final SearchCategory FREEZER = new SearchCategory(() -> new RecipeBookCategory[] {
        ModRecipeBookCategories.FREEZER_BLOCKS.get(),
        ModRecipeBookCategories.FREEZER_FOOD.get(),
        ModRecipeBookCategories.FREEZER_ITEMS.get(),
        ModRecipeBookCategories.FREEZER_MISC.get()
    });
    public static final SearchCategory MICROWAVE = new SearchCategory(() -> new RecipeBookCategory[] {
        ModRecipeBookCategories.MICROWAVE_BLOCKS.get(),
        ModRecipeBookCategories.MICROWAVE_FOOD.get(),
        ModRecipeBookCategories.MICROWAVE_ITEMS.get(),
        ModRecipeBookCategories.MICROWAVE_MISC.get()
    });
    public static final SearchCategory OVEN = new SearchCategory(() -> new RecipeBookCategory[] {
        ModRecipeBookCategories.OVEN_BLOCKS.get(),
        ModRecipeBookCategories.OVEN_FOOD.get(),
        ModRecipeBookCategories.OVEN_ITEMS.get(),
        ModRecipeBookCategories.OVEN_MISC.get()
    });
    public static final SearchCategory TOASTER = new SearchCategory(() -> new RecipeBookCategory[] {
        ModRecipeBookCategories.TOASTER.get()
    });
    public static final SearchCategory GRILL = new SearchCategory(() -> new RecipeBookCategory[] {
        ModRecipeBookCategories.GRILL.get()
    });
    public static final SearchCategory CUTTING_BOARD = new SearchCategory(() -> new RecipeBookCategory[] {
        ModRecipeBookCategories.CUTTING_BOARD.get()
    });

    public record SearchCategory(RecipeBookCategory category, Supplier<RecipeBookCategory[]> included)
    {
        public SearchCategory(Supplier<RecipeBookCategory[]> included)
        {
            this(new RecipeBookCategory(), included);
        }
    }
}
