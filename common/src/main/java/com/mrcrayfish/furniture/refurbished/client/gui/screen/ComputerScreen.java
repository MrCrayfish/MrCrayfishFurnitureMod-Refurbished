package com.mrcrayfish.furniture.refurbished.client.gui.screen;

import com.mrcrayfish.furniture.refurbished.Components;
import com.mrcrayfish.furniture.refurbished.client.ClientComputer;
import com.mrcrayfish.furniture.refurbished.computer.client.Desktop;
import com.mrcrayfish.furniture.refurbished.computer.client.DisplayableProgram;
import com.mrcrayfish.furniture.refurbished.computer.client.Window;
import com.mrcrayfish.furniture.refurbished.inventory.ComputerMenu;
import com.mrcrayfish.furniture.refurbished.mixin.client.ScreenAccessor;
import com.mrcrayfish.furniture.refurbished.util.Utils;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.sdl.SDLMouse;
import org.lwjgl.sdl.SDLScancode;

import java.util.List;

/**
 * Author: MrCrayfish
 */
public class ComputerScreen extends ElectricityContainerScreen<ComputerMenu>
{
    public static final Identifier TEXTURE = Utils.id("textures/gui/container/computer.png");
    private static final int DISPLAY_LEFT = 15;
    private static final int DISPLAY_TOP = 15;
    public static final int DISPLAY_WIDTH = 226;
    public static final int DISPLAY_HEIGHT = 120;
    private static final int LOADING_TIME = 20;
    private static final int LOADING_BAR_WIDTH = 100;

    private final Desktop desktop;
    private @Nullable Window window;
    private int loading = LOADING_TIME;

    public ComputerScreen(ComputerMenu menu, Inventory playerInventory, Component title)
    {
        super(menu, playerInventory, title, 256, 150);
        this.desktop = new Desktop(this);
        this.desktop.getShortcuts().forEach(this::addWidget);
        this.getComputer().setScreen(this);
    }

    public ClientComputer getComputer()
    {
        return (ClientComputer) this.menu.getComputer();
    }

    @Nullable
    public Window getOrCreateWindow()
    {
        DisplayableProgram<?> displayable = this.getComputer().getDisplayable();
        if(this.window == null && displayable != null)
        {
            this.window = new Window(displayable, this.getComputer());
            this.addRenderableWidget(this.window.getCloseButton());
            this.updateWindow();
        }
        else if(this.window != null && displayable == null)
        {
            this.removeWidget(this.window.getCloseButton());
            this.window.onClose();
            this.window = null;
        }
        return this.window;
    }

    private void updateWindow()
    {
        if(this.window != null)
        {
            this.window.update(this.leftPos + DISPLAY_LEFT, this.topPos + DISPLAY_TOP, DISPLAY_WIDTH, DISPLAY_HEIGHT);
        }
    }

    @Override
    protected void init()
    {
        super.init();
        this.desktop.update(this.leftPos + DISPLAY_LEFT, this.topPos + DISPLAY_TOP, DISPLAY_WIDTH, DISPLAY_HEIGHT);
    }

    @Override
    protected void repositionElements()
    {
        super.init();
        this.updateWindow();
        this.desktop.update(this.leftPos + DISPLAY_LEFT, this.topPos + DISPLAY_TOP, DISPLAY_WIDTH, DISPLAY_HEIGHT);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor extractor, int mouseX, int mouseY)
    {
        // Stop default labels from rendering
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor extractor, int mouseX, int mouseY, float partialTick)
    {
        super.extractBackground(extractor, mouseX, mouseY, partialTick);

        float frameTime = this.minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(true);

        // Draw background
        extractor.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight, 256, 256);

        // Draw desktop and window
        int displayLeft = this.leftPos + DISPLAY_LEFT;
        int displayTop = this.topPos + DISPLAY_TOP;
        int displayEnd = displayLeft + DISPLAY_WIDTH;
        int displayBottom = displayTop + DISPLAY_HEIGHT;

        // Draw booting screen
        if(this.loading > 0)
        {
            float time = (LOADING_TIME - (this.loading - frameTime)) / (float) LOADING_TIME;
            int loadingBarStart = displayLeft + (DISPLAY_WIDTH - LOADING_BAR_WIDTH) / 2;
            int loadingBarWidth = (int) (LOADING_BAR_WIDTH * time);
            extractor.fill(loadingBarStart - 1, displayBottom - 31, loadingBarStart + LOADING_BAR_WIDTH + 1, displayBottom - 23, 0xFF47403E);
            extractor.fill(loadingBarStart, displayBottom - 30, loadingBarStart + loadingBarWidth, displayBottom - 24, 0xFFFFFFFF);
            extractor.centeredText(this.font, Components.GUI_BOOTING, displayLeft + DISPLAY_WIDTH / 2, displayBottom - 42, 0xFFFFFFFF);
            extractor.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, displayLeft + (DISPLAY_WIDTH - 32) / 2, displayTop + 23, 0, this.imageHeight, 32, 36, 16, 18, 256, 256);
            return;
        }

        extractor.enableScissor(displayLeft, displayTop, displayEnd, displayBottom);
        this.desktop.render(extractor, mouseX, mouseY, partialTick);
        Window window = this.getOrCreateWindow();
        if(window != null) window.render(extractor, this.font, mouseX, mouseY, frameTime);
        extractor.disableScissor();
    }

    @Override
    protected void containerTick()
    {
        if(this.loading > 0)
        {
            this.loading--;
            return;
        }
        if(this.window != null)
        {
            this.window.tick();
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick)
    {
        if(this.loading > 0)
            return false;
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY)
    {
        return this.getFocused() != null && this.isDragging() && event.button() == SDLMouse.SDL_BUTTON_LEFT && this.getFocused().mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double deltaX, double deltaY)
    {
        if(this.getChildAt(mouseX, mouseY).filter((listener) -> listener.mouseScrolled(mouseX, mouseY, deltaX, deltaY)).isPresent())
            return true;
        return super.mouseScrolled(mouseX, mouseY, deltaX, deltaY);
    }

    @Override
    public boolean keyPressed(KeyEvent event)
    {
        if(this.window != null && this.window.getDisplayable().blocksNavigation())
        {
            if(event.key() == SDLScancode.SDL_SCANCODE_UP || event.key() == SDLScancode.SDL_SCANCODE_DOWN || event.key() == SDLScancode.SDL_SCANCODE_LEFT || event.key() == SDLScancode.SDL_SCANCODE_RIGHT)
            {
                return true;
            }
        }
        return super.keyPressed(event);
    }

    public void addWidgets(IWidgetGroup group)
    {
        ScreenAccessor accessor = (ScreenAccessor) this;
        group.getWidgets().forEach(listener -> {
            accessor.getChildren().add(listener);
            if(listener instanceof NarratableEntry entry) {
                accessor.getNarratables().add(entry);
            }
        });
    }

    public void removeWidgets(IWidgetGroup group)
    {
        group.getWidgets().forEach(this::removeWidget);
    }

    @Override
    public List<? extends GuiEventListener> children()
    {
        return super.children();
    }
}
