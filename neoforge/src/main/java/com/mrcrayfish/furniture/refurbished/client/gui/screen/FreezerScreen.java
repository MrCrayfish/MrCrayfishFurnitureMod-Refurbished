package com.mrcrayfish.furniture.refurbished.client.gui.screen;

import com.mrcrayfish.furniture.refurbished.Components;
import com.mrcrayfish.furniture.refurbished.client.gui.recipe.FreezerRecipeBookComponent;
import com.mrcrayfish.furniture.refurbished.client.gui.widget.OnOffSlider;
import com.mrcrayfish.furniture.refurbished.client.util.ScreenHelper;
import com.mrcrayfish.furniture.refurbished.inventory.FreezerMenu;
import com.mrcrayfish.furniture.refurbished.network.Network;
import com.mrcrayfish.furniture.refurbished.network.message.MessageTogglePower;
import com.mrcrayfish.furniture.refurbished.util.Utils;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

/**
 * Author: MrCrayfish
 */
public class FreezerScreen extends ElectricityContainerRecipeBookScreen<FreezerMenu>
{
    private static final Identifier TEXTURE = Utils.id("textures/gui/container/freezer.png");

    protected OnOffSlider slider;

    public FreezerScreen(FreezerMenu menu, Inventory inventory, Component title)
    {
        super(menu, inventory, title, new FreezerRecipeBookComponent(menu));
    }

    @Override
    protected void init()
    {
        super.init();
        this.slider = this.addRenderableWidget(new OnOffSlider(this.leftPos + this.imageWidth - 22 - 6, this.topPos + 5, Components.GUI_TOGGLE_POWER, btn -> {
            Network.getPlay().sendToServer(new MessageTogglePower());
        }));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor extractor)
    {
        this.slider.setEnabled(this.menu.isEnabled());
        super.extractRenderState(extractor);
    }

    @Override
    protected void onRecipeBookButtonClick()
    {
        this.slider.setPosition(this.leftPos + this.imageWidth - 22 - 6, this.topPos + 5);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor extractor)
    {
        super.extractBackground(extractor);
        extractor.blit(GuiPipeline.TEXTURED, TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight, 256, 256);
        if(this.menu.getMaxProcessTime() > 0 && this.menu.getProcessTime() >= 0)
        {
            int width = (int) Math.ceil(25 * (this.menu.getProcessTime() / (float) this.menu.getMaxProcessTime()));
            extractor.blit(GuiPipeline.TEXTURED, TEXTURE, this.leftPos + 71, this.topPos + 34, 176, 0, width, 17, 256, 256);
        }
        if(this.menu.getProcessTime() > 0 && this.menu.getMaxProcessTime() > 0 && ScreenHelper.isMouseWithinBounds(extractor, this.leftPos + 71, this.topPos + 34, 25, 17))
        {
            extractor.setTooltipForNextFrame(Utils.translation("gui", "progress", this.menu.getProcessTime(), Components.GUI_SLASH, this.menu.getMaxProcessTime()), extractor.mouseX(), extractor.mouseY());
        }
    }

    @Override
    protected ScreenPosition getRecipeBookButtonPosition()
    {
        return new ScreenPosition(this.leftPos + 14, this.height / 2 - 49);
    }
}
