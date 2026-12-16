package com.mrcrayfish.furniture.refurbished.client.gui.screen;

import com.mrcrayfish.furniture.refurbished.Components;
import com.mrcrayfish.furniture.refurbished.client.gui.recipe.OvenRecipeBookComponent;
import com.mrcrayfish.furniture.refurbished.client.gui.widget.OnOffSlider;
import com.mrcrayfish.furniture.refurbished.inventory.StoveMenu;
import com.mrcrayfish.furniture.refurbished.network.Network;
import com.mrcrayfish.furniture.refurbished.network.message.MessageTogglePower;
import com.mrcrayfish.furniture.refurbished.util.Utils;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;
import net.minecraft.world.entity.player.Inventory;

/**
 * Author: MrCrayfish
 */
public class StoveScreen extends ElectricityContainerRecipeBookScreen<StoveMenu>
{
    private static final Identifier TEXTURE = Utils.id("textures/gui/container/stove.png");

    protected OnOffSlider slider;

    public StoveScreen(StoveMenu menu, Inventory inventory, Component title)
    {
        super(menu, inventory, title, new OvenRecipeBookComponent(menu));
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
    public void extractBackground(GuiGraphicsExtractor extractor)
    {
        super.extractBackground(extractor);
        extractor.blit(GuiPipeline.TEXTURED, TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight, 256, 256);

        int offset = this.menu.isPowered() && this.menu.isEnabled() ? (int) (Util.getMillis() / 100) % 3 : 0;
        extractor.blit(GuiPipeline.TEXTURED, TEXTURE, this.leftPos + 32, this.topPos + 23, 176, 16 + offset * 40, 40, 40, 256, 256);

        for(int i = 0; i < 3; i++)
        {
            int progress = this.menu.getBakingProgress(i);
            int totalProgress = this.menu.getTotalBakingProgress(i);
            if(totalProgress == 0)
                continue;
            int height = (int) Math.ceil(16 * (progress / (float) totalProgress));
            extractor.blit(GuiPipeline.TEXTURED, TEXTURE, this.leftPos + 84 + i * 18, this.topPos + 36, 190, 0, 17, height, 256, 256);
        }
    }

    @Override
    protected void onRecipeBookButtonClick()
    {
        this.slider.setPosition(this.leftPos + this.imageWidth - 22 - 6, this.topPos + 5);
    }

    @Override
    protected ScreenPosition getRecipeBookButtonPosition()
    {
        return new ScreenPosition(this.leftPos + 7, this.height / 2 - 49);
    }
}
