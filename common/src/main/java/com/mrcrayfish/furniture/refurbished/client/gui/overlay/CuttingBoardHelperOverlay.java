package com.mrcrayfish.furniture.refurbished.client.gui.overlay;

import com.mrcrayfish.furniture.refurbished.Components;
import com.mrcrayfish.furniture.refurbished.Config;
import com.mrcrayfish.furniture.refurbished.blockentity.CuttingBoardBlockEntity;
import com.mrcrayfish.furniture.refurbished.client.ClientRecipes;
import com.mrcrayfish.furniture.refurbished.client.gui.screen.WorkbenchScreen;
import com.mrcrayfish.furniture.refurbished.client.util.ScreenHelper;
import com.mrcrayfish.furniture.refurbished.util.Utils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Shows a small list of recipes when looking at a cutting board. Each row is a recipe, with the
 * inputs from left to right in the order they need to be used. If the cutting board is empty and the
 * player isn't holding something that can be placed, the items they can start with are also shown.
 * <p>
 * Author: MrCrayfish
 */
public class CuttingBoardHelperOverlay implements IHudOverlay
{
    private static final int MAX_ROWS = 3;
    private static final int LEFT = 5;
    private static final int PADDING = 4;
    private static final int SLOT_SIZE = 18;
    private static final int ROW_SPACING = 2;
    private static final int ARROW_WIDTH = 15;
    private static final int FOOTER_HEIGHT = 11;
    private static final int TITLE_HEIGHT = 11;
    private static final int DIVIDER_HEIGHT = 5;
    private static final int STARTER_COLUMNS_PER_PAGE = 6;
    private static final int STARTER_ROWS_PER_PAGE = 2;
    private static final int SECONDS_PER_PAGE = 2;
    private static final int UPDATE_INTERVAL = 250;

    private static final int BACKGROUND_COLOUR = 0x99000000;
    private static final int NEXT_COLOUR = 0x66FFFFFF;
    private static final int NEXT_HELD_COLOUR = 0xCC37AE37;
    private static final int PLACED_COLOUR = 0x99000000;
    private static final int ARROW_COLOUR = 0xFFAAAAAA;
    private static final int FOOTER_COLOUR = 0xFFAAAAAA;
    private static final int DIVIDER_COLOUR = 0x33FFFFFF;

    private CuttingBoardSuggestions suggestions = CuttingBoardSuggestions.EMPTY;
    private @Nullable Target lastTarget;
    private long lastUpdate;

    @Override
    public void draw(GuiGraphicsExtractor extractor)
    {
        if(!Config.CLIENT.showCuttingBoardHelper.get())
            return;

        Minecraft mc = Minecraft.getInstance();
        if(mc.level == null || mc.player == null || mc.player.isSpectator())
            return;

        if(!(mc.hitResult instanceof BlockHitResult result) || result.getType() != HitResult.Type.BLOCK)
            return;

        if(!(mc.level.getBlockEntity(result.getBlockPos()) instanceof CuttingBoardBlockEntity cuttingBoard))
            return;

        this.updateSuggestions(mc, cuttingBoard);

        if(!this.suggestions.isEmpty())
        {
            this.drawSuggestions(mc, extractor);
        }
    }

    /**
     * Updates the suggestions, but only when the player is looking at something different or after
     * a short interval, which catches any inventory changes. There may be hundreds of recipes, so
     * it's not something to be done every frame.
     */
    private void updateSuggestions(Minecraft mc, CuttingBoardBlockEntity cuttingBoard)
    {
        ItemStack held = mc.player.getMainHandItem();
        List<ItemStack> placed = cuttingBoard.getPlaced();
        Target target = new Target(cuttingBoard.getBlockPos(), held.getItem(), placed.stream().map(ItemStack::getItem).toList());
        long time = Util.getMillis();
        if(target.equals(this.lastTarget) && time - this.lastUpdate < UPDATE_INTERVAL)
            return;

        this.lastTarget = target;
        this.lastUpdate = time;
        this.suggestions = ClientRecipes.get().map(recipes -> {
            return CuttingBoardSuggestions.find(placed, held, mc.player.getInventory(), recipes.slicingRecipes(), recipes.combiningRecipes(), MAX_ROWS);
        }).orElse(CuttingBoardSuggestions.EMPTY);
    }

    /**
     * Renders the cutting board suggestions overlay.
     *
     * @param mc        the {@link Minecraft} instance used for accessing fonts and other client resources
     * @param extractor the {@link GuiGraphicsExtractor} that provides drawing methods for the overlay
     */
    private void drawSuggestions(Minecraft mc, GuiGraphicsExtractor extractor)
    {
        List<CuttingBoardSuggestions.Row> rows = this.suggestions.rows();
        int hidden = this.suggestions.hidden();
        int inputsWidth = rows.stream().mapToInt(row -> row.inputs().size()).max().orElse(0) * SLOT_SIZE;
        boolean hasStarters = !this.suggestions.starters().isEmpty();
        int startersWidth = hasStarters ? STARTER_COLUMNS_PER_PAGE * SLOT_SIZE : 0;
        int startersHeight = hasStarters ? TITLE_HEIGHT + SLOT_SIZE + (ROW_SPACING + SLOT_SIZE) * (STARTER_ROWS_PER_PAGE - 1) : 0;
        int rowsWidth = rows.isEmpty() ? 0 : inputsWidth + ARROW_WIDTH + SLOT_SIZE;
        int rowsHeight = rows.isEmpty() ? 0 : rows.size() * (SLOT_SIZE + ROW_SPACING) - ROW_SPACING + (hidden > 0 ? FOOTER_HEIGHT : 0);
        int dividerHeight = hasStarters && !rows.isEmpty() ? DIVIDER_HEIGHT : 0;
        int contentWidth = Math.max(startersWidth, rowsWidth);
        int backgroundWidth = PADDING + contentWidth + PADDING;
        int backgroundHeight = PADDING + startersHeight + dividerHeight + rowsHeight + PADDING;
        int top = (extractor.guiHeight() - backgroundHeight) / 2;
        ScreenHelper.fillRounded(extractor, LEFT, top, backgroundWidth, backgroundHeight, BACKGROUND_COLOUR);

        long seconds = Util.getMillis() / 1000;
        if(hasStarters)
        {
            this.drawStarters(mc, extractor, LEFT + PADDING, top + PADDING, contentWidth, seconds);
        }

        if(dividerHeight > 0)
        {
            int dividerTop = top + PADDING + startersHeight + DIVIDER_HEIGHT / 2;
            extractor.fill(LEFT + PADDING, dividerTop, LEFT + PADDING + contentWidth, dividerTop + 1, DIVIDER_COLOUR);
        }

        int rowTop = top + PADDING + startersHeight + dividerHeight;
        for(CuttingBoardSuggestions.Row row : rows)
        {
            int slotLeft = LEFT + PADDING;
            for(CuttingBoardSuggestions.Slot slot : row.inputs())
            {
                this.drawSlot(extractor, slot, slotLeft, rowTop, seconds);
                slotLeft += SLOT_SIZE;
            }

            // Results are aligned to the right, so they're easy to scan
            int resultLeft = LEFT + PADDING + contentWidth - SLOT_SIZE;
            this.drawArrow(extractor, resultLeft - ARROW_WIDTH + 4, rowTop + SLOT_SIZE / 2);
            extractor.fakeItem(row.result(), resultLeft + 1, rowTop + 1);
            extractor.itemDecorations(mc.font, row.result(), resultLeft + 1, rowTop + 1);
            rowTop += SLOT_SIZE + ROW_SPACING;
        }

        if(hidden > 0)
        {
            Component label = Utils.translation("gui", "more_recipes", hidden);
            extractor.centeredText(mc.font, label, LEFT + backgroundWidth / 2, rowTop + 1, FOOTER_COLOUR);
        }
    }

    /**
     * Renders the starter item list for the cutting board overlay.
     *
     * @param mc        the {@link Minecraft} instance used for accessing fonts and other client resources
     * @param extractor the {@link GuiGraphicsExtractor} that provides drawing methods for the overlay
     * @param x         the x position of the starter area
     * @param y         the y position of the starter area
     * @param width     the total width of the starter area in pixels
     * @param seconds   elapsed time in seconds, used to determine the current page index
     */
    private void drawStarters(Minecraft mc, GuiGraphicsExtractor extractor, int x, int y, int width, long seconds)
    {
        List<CuttingBoardSuggestions.Starter> starters = this.suggestions.starters();
        extractor.text(mc.font, Components.GUI_START_WITH, x + 1, y, 0xFFFFFFFF);

        int itemPerPage = STARTER_COLUMNS_PER_PAGE * STARTER_ROWS_PER_PAGE;
        int pages = Mth.positiveCeilDiv(starters.size(), itemPerPage);
        int page = (int) (seconds / SECONDS_PER_PAGE % pages);
        if(pages > 1)
        {
            String label = (page + 1) + "/" + pages;
            extractor.text(mc.font, label, x + width - mc.font.width(label), y, FOOTER_COLOUR);
        }

        int start = page * itemPerPage;
        int end = Math.min(start + itemPerPage, starters.size());
        for(int i = start; i < end; i++)
        {
            int index = i - start;
            int slotLeft = x + index % STARTER_COLUMNS_PER_PAGE * SLOT_SIZE;
            int slotTop = y + index / STARTER_COLUMNS_PER_PAGE * (SLOT_SIZE + ROW_SPACING);
            CuttingBoardSuggestions.Starter starter = starters.get(i);
            extractor.fakeItem(starter.stack(), slotLeft + 1, slotTop + TITLE_HEIGHT + 1);
            if(starter.owned())
            {
                this.drawMarker(extractor, slotLeft + 1, slotTop + TITLE_HEIGHT + 1, true);
            }
        }
    }

    /**
     * Renders a single suggestion slot on the overlay.
     *
     * @param extractor the {@link GuiGraphicsExtractor} used for all drawing operations
     * @param slot      the {@link CuttingBoardSuggestions.Slot} representing the suggestion to render
     * @param x         the x position where the slot should be drawn
     * @param y         the y position where the slot should be drawn
     * @param seconds   elapsed time in seconds, used for determining which item stack to display
     */
    private void drawSlot(GuiGraphicsExtractor extractor, CuttingBoardSuggestions.Slot slot, int x, int y, long seconds)
    {
        switch(slot.state())
        {
            case NEXT_HELD -> ScreenHelper.fillRounded(extractor, x, y, SLOT_SIZE, SLOT_SIZE, NEXT_HELD_COLOUR);
            case NEXT, NEXT_MISSING -> ScreenHelper.fillRounded(extractor, x, y, SLOT_SIZE, SLOT_SIZE, NEXT_COLOUR);
        }

        extractor.fakeItem(slot.getDisplayStack(seconds), x + 1, y + 1);

        boolean placed = slot.state() == CuttingBoardSuggestions.State.PLACED;
        if(placed)
        {
            // Fade out since the player is already done with it
            extractor.fill(x + 1, y + 1, x + SLOT_SIZE - 1, y + SLOT_SIZE - 1, PLACED_COLOUR);
        }

        if(placed || slot.state().isMissing())
        {
            this.drawMarker(extractor, x + 1, y + 1, placed);
        }
    }

    /**
     * Draws a small marker icon at the specified screen coordinates.
     *
     * @param extractor a {@link GuiGraphicsExtractor} used to perform the blit operation.
     * @param x         the x position on the screen where the marker should be drawn.
     * @param y         the y position on the screen where the marker should be drawn.
     * @param checked   whether the marker represents a checked state, determining which texture region to use.
     */
    private void drawMarker(GuiGraphicsExtractor extractor, int x, int y, boolean checked)
    {
        extractor.blit(GuiPipeline.TEXTURED, WorkbenchScreen.WORKBENCH_TEXTURE, x, y, checked ? 246 : 240, 40, 6, 5, 256, 256);
    }

    /**
     * Draws a small arrow shape at the specified coordinates.
     *
     * @param extractor the {@link GuiGraphicsExtractor} used to perform drawing operations
     * @param x         the x position of the arrow
     * @param centerY   the y position that represents the vertical center line of the arrow
     */
    private void drawArrow(GuiGraphicsExtractor extractor, int x, int centerY)
    {
        extractor.fill(x, centerY, x + 7, centerY + 1, ARROW_COLOUR);
        extractor.fill(x + 5, centerY - 1, x + 6, centerY + 2, ARROW_COLOUR);
        extractor.fill(x + 4, centerY - 2, x + 5, centerY + 3, ARROW_COLOUR);
    }

    /**
     * A lightweight immutable data holder representing a cutting board target.
     *
     * @param pos    The world position of the cutting board block.
     * @param held   The item currently held by the player.
     * @param placed A list of items that are placed on the cutting board.
     */
    private record Target(BlockPos pos, Item held, List<Item> placed) {}
}
