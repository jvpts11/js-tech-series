/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.core.api.client.ISkin;
import dev.jstech.core.client.gui.component.Grounds;
import dev.jstech.core.client.gui.component.Popup;
import dev.jstech.core.client.gui.component.UiContext;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * The window a program's dialog has: the system's own frame and bar round what the program drew in a box over itself,
 * moved and put away as any other, in front of the program that asked. The program answers the clicks and the keys as
 * it did, since it knows what its dialog is for; a dialog of the desktop's own, a question or an error, answers itself.
 */
final class PopupWindowApp implements IDesktopApp {

    private final Popup popup;
    @Nullable
    private final DesktopWindow asker;
    @Nullable
    private final IDesktopApp program;
    /* The look its program draws itself in, where it is not the desktop's. */
    @Nullable
    private final ISkin own;
    private OsSkin skin = OsSkin.fallback();
    private int wide;
    private int tall;
    private int pointerX;
    private int pointerY;

    PopupWindowApp(final Popup popup, @Nullable final DesktopWindow asker, @Nullable final ISkin own) {
        this.popup = popup;
        this.asker = asker;
        this.program = asker == null ? null : asker.app() instanceof FramedApp framed ? framed.inner() : asker.app();
        this.own = own;
        this.wide = popup.roomWide();
        this.tall = popup.roomTall();
    }

    Popup popup() {
        return this.popup;
    }

    /** Whether what it holds came to want another size since it was last asked. */
    boolean outgrown() {
        final boolean other = this.wide != this.popup.roomWide() || this.tall != this.popup.roomTall();
        this.wide = this.popup.roomWide();
        this.tall = this.popup.roomTall();
        return other;
    }

    /** Its window is being closed by its own box, or with the program's: the dialog is put away as Escape does it. */
    void leave() {
        this.popup.close();
    }

    @Override
    public String title() {
        final String said = this.popup.title();
        return said.isEmpty() && this.program != null ? this.program.title() : said;
    }

    @Override
    @Nullable
    public ResourceLocation iconId() {
        return this.program == null ? null : this.program.iconId();
    }

    @Override
    public int defaultWidth() {
        return DesktopWindow.windowWidthFor(this.wide);
    }

    @Override
    public int defaultHeight() {
        return DesktopWindow.windowHeightFor(this.tall);
    }

    @Override
    public boolean fillsWindow() {
        return true;
    }

    @Override
    public void applySkin(final OsSkin value) {
        this.skin = value;
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mouseX, final int mouseY, final float partialTick) {
        this.pointerX = mouseX;
        this.pointerY = mouseY;
        if (this.own != null) {
            Grounds.fill(g, x, y, x + width, y + height, this.own.windowBg());
        }
        this.popup.renderSeated(g, this.drawnBy(font, mouseX, mouseY, partialTick), x, y, width, height);
    }

    /** A list dropped down in it runs past the window's edge, as one does on a desktop. */
    @Override
    public void renderPopups(final GuiGraphics g, final Font font, final int mouseX, final int mouseY,
                             final float partialTick) {
        if (this.popup.overlayOpen()) {
            this.popup.renderOverlay(g, this.drawnBy(font, mouseX, mouseY, partialTick));
        }
    }

    /** While a list is down, a click anywhere is about it, past the window's edge too. */
    @Override
    public boolean modalActive() {
        return this.popup.overlayOpen();
    }

    @Override
    public boolean wantsEscape() {
        return true;
    }

    @Override
    public boolean waiting() {
        return this.program != null && this.program.waiting();
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        if (this.program == null) {
            this.popup.mouseClicked(mouseX, mouseY, button);
        } else {
            this.program.mouseClicked(this.asker, mouseX, mouseY, button);
        }
    }

    @Override
    public void mouseDragged(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        if (this.program == null) {
            this.popup.mouseDragged(mouseX, mouseY, button);
        } else {
            this.program.mouseDragged(this.asker, mouseX, mouseY, button);
        }
    }

    @Override
    public void mouseReleased(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        if (this.program == null) {
            this.popup.mouseReleased(mouseX, mouseY, button);
        } else {
            this.program.mouseReleased(this.asker, mouseX, mouseY, button);
        }
    }

    @Override
    public boolean mouseScrolled(final double delta) {
        return this.program == null ? this.popup.mouseScrolled(this.pointerX, this.pointerY, delta)
                : this.program.mouseScrolled(delta);
    }

    @Override
    public boolean charTyped(final char c) {
        return this.program == null ? this.popup.charTyped(c) : this.program.charTyped(c);
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        return this.program == null ? this.popup.keyPressed(key, scanCode, modifiers)
                : this.program.keyPressed(key, scanCode, modifiers);
    }

    @Override
    public boolean keyReleased(final int key, final int scanCode, final int modifiers) {
        return this.program != null && this.program.keyReleased(key, scanCode, modifiers);
    }

    @Override
    public void renderTooltip(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mouseX, final int mouseY) {
        if (this.program != null) {
            this.program.renderTooltip(g, font, x, y, width, height, mouseX, mouseY);
        }
    }

    @Override
    public void onClosed() {
        this.popup.stand();
    }

    private UiContext drawnBy(final Font font, final int mouseX, final int mouseY, final float partialTick) {
        return new UiContext(this.own != null ? this.own : this.skin, font, mouseX, mouseY, partialTick);
    }
}
