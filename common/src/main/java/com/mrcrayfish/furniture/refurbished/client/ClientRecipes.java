package com.mrcrayfish.furniture.refurbished.client;

import com.google.common.collect.ImmutableList;
import com.mrcrayfish.furniture.refurbished.crafting.CuttingBoardCombiningRecipe;
import com.mrcrayfish.furniture.refurbished.crafting.CuttingBoardSlicingRecipe;
import com.mrcrayfish.furniture.refurbished.crafting.WorkbenchContructingRecipe;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.List;
import java.util.Optional;

/**
 * Author: MrCrayfish
 */
public class ClientRecipes
{
    private List<RecipeHolder<WorkbenchContructingRecipe>> workbenchRecipes = List.of();
    private List<CuttingBoardSlicingRecipe> slicingRecipes = List.of();
    private List<CuttingBoardCombiningRecipe> combiningRecipes = List.of();

    public void acceptWorkbenchRecipes(List<RecipeHolder<WorkbenchContructingRecipe>> recipes)
    {
        this.workbenchRecipes = ImmutableList.copyOf(recipes);
    }

    public void acceptCuttingBoardRecipes(List<RecipeHolder<?>> recipes)
    {
        ImmutableList.Builder<CuttingBoardSlicingRecipe> slicing = ImmutableList.builder();
        ImmutableList.Builder<CuttingBoardCombiningRecipe> combining = ImmutableList.builder();
        for(RecipeHolder<?> holder : recipes)
        {
            if(holder.value() instanceof CuttingBoardSlicingRecipe recipe)
            {
                slicing.add(recipe);
            }
            else if(holder.value() instanceof CuttingBoardCombiningRecipe recipe)
            {
                combining.add(recipe);
            }
        }
        this.slicingRecipes = slicing.build();
        this.combiningRecipes = combining.build();
    }

    public List<RecipeHolder<WorkbenchContructingRecipe>> workbenchRecipes()
    {
        return this.workbenchRecipes;
    }

    public List<CuttingBoardSlicingRecipe> slicingRecipes()
    {
        return this.slicingRecipes;
    }

    public List<CuttingBoardCombiningRecipe> combiningRecipes()
    {
        return this.combiningRecipes;
    }

    public interface Access
    {
        ClientRecipes refurbished_furniture$clientRecipes();
    }

    public static Optional<ClientRecipes> get()
    {
        return Optional.ofNullable(Minecraft.getInstance().getConnection()).map(listener -> {
            return ((Access) listener).refurbished_furniture$clientRecipes();
        });
    }
}
