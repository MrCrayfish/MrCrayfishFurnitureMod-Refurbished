package com.mrcrayfish.furniture.refurbished.client.gui.overlay;

import com.mrcrayfish.furniture.refurbished.ConventionalTags;
import com.mrcrayfish.furniture.refurbished.core.ModItems;
import com.mrcrayfish.furniture.refurbished.crafting.CuttingBoardCombiningRecipe;
import com.mrcrayfish.furniture.refurbished.crafting.CuttingBoardSlicingRecipe;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.SingleRecipeInput;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * Finds the cutting board recipes that are the most useful to show to a player, based on the items
 * placed on the cutting board, the item they're holding, and the items in their inventory.
 * <p>
 * Author: MrCrayfish
 *
 * @param rows     the recipes to show, best first
 * @param hidden   the amount of recipes that also matched but were left out
 * @param starters the items that can be placed first, only when the player needs to know
 */
public record CuttingBoardSuggestions(List<Row> rows, int hidden, List<Starter> starters)
{
    public static final CuttingBoardSuggestions EMPTY = new CuttingBoardSuggestions(List.of(), 0, List.of());

    private static final Comparator<Match> BEST_FIRST = Comparator
        .comparing(Match::slicingRecipe, Comparator.reverseOrder())
        .thenComparing(Match::holdingNext, Comparator.reverseOrder())
        .thenComparingInt(Match::missing)
        .thenComparingInt(match -> match.inputs().size());

    /**
     * Suggests cutting board slicing and combining recipes that match the items currently placed on
     * the cutting board (including nothing placed). Suggestions are sorted based on {@link #BEST_FIRST}
     * putting the recipes in an order that best matches based on the items on the cutting board and the
     * item the player is currently holding.
     *
     * @param placed    the items on the cutting board, in the order they were placed
     * @param held      the item in the main hand of the player
     * @param inventory the inventory of the player
     * @param slicing   all slicing recipes
     * @param combining all combining recipes
     * @param limit     the maximum amount of recipes to show
     * @return a new {@link CuttingBoardSuggestions} instance containing the suggested rows for the overlay helper
     */
    public static CuttingBoardSuggestions find(List<ItemStack> placed, ItemStack held, Container inventory, List<CuttingBoardSlicingRecipe> slicing, List<CuttingBoardCombiningRecipe> combining, int limit)
    {
        Supplies supplies = Supplies.of(inventory);
        List<Match> matches = new ArrayList<>();

        // An item can only be sliced if it's the only item on the cutting board
        ItemStack sliceable = placed.isEmpty() ? held : placed.getFirst();
        if(placed.size() <= 1 && !sliceable.isEmpty())
        {
            for(CuttingBoardSlicingRecipe recipe : slicing)
            {
                if(recipe.input().test(sliceable))
                {
                    List<Input> inputs = List.of(Input.of(recipe.input()), Input.KNIFE);
                    ItemStack result = recipe.assemble(new SingleRecipeInput(sliceable));
                    matches.add(Match.create(true, inputs, result, placed.size(), held, supplies));
                    break; // The cutting board only ever uses the first recipe
                }
            }
        }

        // Suggest the combining recipes that can still be completed from what is on the cutting board
        for(CuttingBoardCombiningRecipe recipe : combining)
        {
            if(startsWith(recipe.getIngredients(), placed))
            {
                List<Input> inputs = recipe.getIngredients().stream().map(Input::of).toList();
                matches.add(Match.create(false, inputs, recipe.getResult().create(), placed.size(), held, supplies));
            }
        }

        // Every recipe matches an empty cutting board. Only keep those which start with the held
        // item, otherwise fallback to the recipes the player has all the items for, and the items
        // to start with.
        List<Starter> starters = List.of();
        if(placed.isEmpty())
        {
            boolean canPlaceHeld = matches.stream().anyMatch(Match::holdingNext);
            matches.removeIf(match -> canPlaceHeld ? !match.holdingNext() : match.missing() > 0);
            if(!canPlaceHeld)
            {
                starters = Starter.findAll(supplies, slicing, combining);
            }
        }

        // Sort all the matches. See #BEST_FIRST for the ordering.
        matches.sort(BEST_FIRST);

        List<Row> rows = matches.stream().limit(limit).map(match -> match.createRow(placed, held, supplies)).toList();
        return new CuttingBoardSuggestions(rows, matches.size() - rows.size(), starters);
    }

    /**
     * Determines whether this {@code CuttingBoardSuggestions} instance contains no rows and no starters.
     *
     * @return {@code true} if both the internal list of rows and the list of starters are empty; otherwise {@code false}.
     */
    public boolean isEmpty()
    {
        return this.rows.isEmpty() && this.starters.isEmpty();
    }

    /**
     * Checks whether the provided {@link List} of {@link Ingredient}s matches the beginning
     * sequence of a list of {@link ItemStack}s.
     *
     * @param ingredients a list of {@link Ingredient} objects representing the recipe pattern that should be matched.
     * @param placed      a list of {@link ItemStack} objects currently placed on the board, in the order they were added.
     * @return {@code true} if every ingredient in {@code ingredients} matches the corresponding item
     * in {@code placed} and {@code ingredients} is longer than {@code placed}; {@code false} otherwise.
     */
    private static boolean startsWith(List<Ingredient> ingredients, List<ItemStack> placed)
    {
        if(ingredients.size() <= placed.size())
            return false;

        for(int i = 0; i < placed.size(); i++)
        {
            if(!ingredients.get(i).test(placed.get(i)))
            {
                return false;
            }
        }
        return true;
    }

    /**
     * A lightweight value object representing a candidate starter item for the cutting board.
     *
     * @param stack the item that start a slicing and/or combining recipe
     * @param owned if the player has the item in their inventory
     */
    public record Starter(ItemStack stack, boolean owned)
    {
        /**
         * @return every item that can be placed first, starting with those the player has
         */
        private static List<Starter> findAll(Supplies supplies, List<CuttingBoardSlicingRecipe> slicing, List<CuttingBoardCombiningRecipe> combining)
        {
            // Many recipes start with the same ingredient, so only look at each of them once
            Set<Ingredient> ingredients = new LinkedHashSet<>();
            combining.forEach(recipe -> ingredients.add(recipe.getIngredients().getFirst()));
            slicing.forEach(recipe -> ingredients.add(recipe.input()));

            Set<Item> owned = supplies.stacks().stream()
                .map(ItemStack::getItem)
                .collect(Collectors.toSet());
            return ingredients.stream()
                .flatMap(Ingredient::items)
                .distinct()
                .map(ItemStack::new)
                .map(stack -> new Starter(stack, owned.contains(stack.getItem())))
                .sorted(Comparator.comparing(Starter::owned, Comparator.reverseOrder()))
                .toList();
        }
    }

    public enum State
    {
        /** Already on the cutting board */
        PLACED,
        /** Next to be used, and the player is holding it */
        NEXT_HELD,
        /** Next to be used */
        NEXT,
        /** Next to be used, but the player doesn't have it */
        NEXT_MISSING,
        /** Used at a later step */
        LATER,
        /** Used at a later step, but the player doesn't have it */
        LATER_MISSING;

        public boolean isMissing()
        {
            return this == NEXT_MISSING || this == LATER_MISSING;
        }
    }

    /**
     * Represents a row to display in the overlay
     *
     * @param inputs the items to use on the cutting board, in order
     * @param result the item that will be created
     */
    public record Row(List<Slot> inputs, ItemStack result) {}

    /**
     * Represents a slot in a row. A slot holds the possible {@link ItemStack}s for the slot, and
     * the current {@link State}.
     *
     * @param options the items that can be used for this slot, never empty
     * @param state   the state of the slot
     */
    public record Slot(List<ItemStack> options, State state)
    {
        public ItemStack getDisplayStack(long seconds)
        {
            return this.options.get((int) (seconds % this.options.size()));
        }
    }

    /**
     * Represents a selectable input used when generating cutting board recipe suggestions.
     */
    private record Input(Predicate<ItemStack> predicate, Supplier<List<ItemStack>> options)
    {
        private static final Input KNIFE = new Input(stack -> stack.is(ConventionalTags.Items.TOOLS_KNIVES), () -> List.of(new ItemStack(ModItems.KNIFE.get())));

        private static Input of(Ingredient ingredient)
        {
            return new Input(ingredient, () -> {
                List<ItemStack> options = ingredient.items().map(ItemStack::new).toList();
                return options.isEmpty() ? List.of(ItemStack.EMPTY) : options;
            });
        }
    }

    private record Match(List<Input> inputs, ItemStack result, boolean slicingRecipe, boolean holdingNext, int missing)
    {
        /**
         * Determines the state of a recipe match by evaluating the remaining supplies against the
         * inputs starting at {@code placeIndex}.
         *
         * @param slicing    whether the recipe is the slicing variant
         * @param inputs     the ordered list of required inputs for the recipe
         * @param result     the resulting item stack produced by the recipe
         * @param placeIndex the index in {@code inputs} from which to start checking against supplies
         * @param held       the item stack currently held by the player, used to detect if it matches the next input
         * @param supplies   a compact representation of the player's inventory for a quick lookup of available items
         * @return a new {@link Match} instance containing the evaluation results, including whether the held item satisfies the next input and how many required items are missing
         */
        private static Match create(boolean slicing, List<Input> inputs, ItemStack result, int placeIndex, ItemStack held, Supplies supplies)
        {
            boolean holdingNext = !held.isEmpty() && inputs.get(placeIndex).predicate().test(held);
            int missingItemCount = 0;
            int[] remaining = supplies.counts().clone();
            for(int i = placeIndex; i < inputs.size(); i++)
            {
                if(supplies.take(remaining, inputs.get(i).predicate()) == -1)
                {
                    missingItemCount++;
                }
            }
            return new Match(inputs, result, slicing, holdingNext, missingItemCount);
        }

        /**
         * Builds a {@link Row} based on this Match representing the state of the inputs with
         * consideration to the item the player is currently holding and what supplies the player
         * has in their inventory (via a {@link Supplies} view).
         *
         * @param placed   the list of item stacks already placed on the board in order
         * @param held     the item stack currently held by the player, used to determine if it matches the next required input
         * @param supplies a compact view of the player's inventory for a quick lookup of available items
         * @return a {@link Row} containing slots that describe each step of the recipe and the resulting item stack
         */
        private Row createRow(List<ItemStack> placed, ItemStack held, Supplies supplies)
        {
            int placeIndex = placed.size();
            int[] remaining = supplies.counts().clone();
            List<Slot> slots = new ArrayList<>();
            for(int i = 0; i < this.inputs.size(); i++)
            {
                // For all items before the next place index, mark as already placed
                if(i < placeIndex)
                {
                    slots.add(new Slot(List.of(placed.get(i)), State.PLACED));
                    continue;
                }

                Input input = this.inputs.get(i);
                boolean next = i == placeIndex;
                int index = supplies.take(remaining, input.predicate());

                // If the index is -1, no supplies were taken and the input is considered missing
                if(index == -1)
                {
                    var state = next ? State.NEXT_MISSING : State.LATER_MISSING;
                    slots.add(new Slot(input.options().get(), state));
                    continue;
                }

                // If were testing the place index, and the player is holding the next item, create a
                // slot with the input marked as held
                if(next && this.holdingNext)
                {
                    slots.add(new Slot(List.of(held), State.NEXT_HELD));
                    continue;
                }

                // The input was found in the supplies but is used in the next or later ingredients
                // of the recipe.
                slots.add(new Slot(List.of(supplies.stacks().get(index)), next ? State.NEXT : State.LATER));
            }
            return new Row(slots, this.result);
        }
    }

    /**
     * A compact view of the inventory, with the counts of the same item merged. This keeps the
     * number of ingredient tests low when there are a lot of recipes.
     */
    private record Supplies(List<ItemStack> stacks, int[] counts)
    {
        private static Supplies of(Container inventory)
        {
            List<ItemStack> stacks = new ArrayList<>();
            int[] counts = new int[inventory.getContainerSize()];
            for(int i = 0; i < inventory.getContainerSize(); i++)
            {
                ItemStack stack = inventory.getItem(i);
                if(stack.isEmpty())
                    continue;

                int index = 0;
                while(index < stacks.size() && stacks.get(index).getItem() != stack.getItem())
                {
                    index++;
                }
                if(index == stacks.size())
                {
                    stacks.add(stack);
                }
                counts[index] += stack.getCount();
            }
            return new Supplies(stacks, counts);
        }

        /**
         * Takes one item that matches the predicate
         *
         * @return the index of the stack it was taken from, or -1 if there was none
         */
        private int take(int[] remaining, Predicate<ItemStack> predicate)
        {
            for(int i = 0; i < this.stacks.size(); i++)
            {
                if(remaining[i] > 0 && predicate.test(this.stacks.get(i)))
                {
                    remaining[i]--;
                    return i;
                }
            }
            return -1;
        }
    }
}
