/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.Panel;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.client.gui.component.UiContext;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * What every window of the Messenger is: painted with a pen, its fields over what was painted, what was drawn answering
 * the pointer, and a menu over it all. A window is one Messenger's with the others of its computer.
 */
abstract class AbstractMessengerWindow implements IDesktopApp {

    protected final MessengerLink link;
    protected final TaskHits hits = new TaskHits();
    protected final Panel root = new Panel();
    protected final ContextMenu menu = new ContextMenu(MENU_W, MENU_ROW);
    protected OsSkin skin = OsSkin.fallback();
    /* Where its content was last drawn. */
    protected int left;
    protected int top;
    protected int width;
    protected int height;
    /* Where across it the pointer last was, which says what the wheel turns over. */
    protected int pointerX;

    private static final int MENU_W = 118;
    private static final int MENU_ROW = 11;

    AbstractMessengerWindow(final MessengerLink link) {
        this.link = link;
    }

    /** Draws the window's content into that room, laying its fields over it. */
    protected abstract void paint(PagePen pen, int x, int y, int w, int h);

    /** What stands under the content; the page's own ground unless a window has another. */
    protected int ground(final PagePen pen) {
        return pen.page();
    }

    @Override
    public ResourceLocation iconId() {
        return MessengerApp.ID;
    }

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
    }

    /** What is typed in the window's fields, but for a password, which nobody else sees. */
    @Override
    public void shares(final SharedFields fields) {
        fields.panel("page", this.root);
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int w, final int h,
                              final int mouseX, final int mouseY, final float partialTick) {
        this.left = x;
        this.top = y;
        this.width = w;
        this.height = h;
        this.pointerX = mouseX;
        this.hits.clear();
        final boolean under = !this.menu.isOpen();
        final PagePen pen = new PagePen(g, font, this.skin, this.hits, under ? mouseX : -1, under ? mouseY : -1);
        pen.fill(x, y, w, h, this.ground(pen));
        this.paint(pen, x, y, w, h);
        final UiContext ui = new UiContext(this.skin, font, mouseX, mouseY, partialTick);
        this.root.render(g, ui);
    }

    @Override
    public void renderPopups(final GuiGraphics g, final Font font, final int mouseX, final int mouseY,
                             final float partialTick) {
        this.menu.render(g, new UiContext(this.skin, font, mouseX, mouseY, partialTick));
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        if (this.menu.isOpen()) {
            this.menu.mouseClicked(mouseX, mouseY, button);
            return;
        }
        if (!this.root.mouseClicked(mouseX, mouseY, button)) {
            this.hits.press(mouseX, mouseY, button);
        }
    }

    @Override
    public void mouseDragged(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        this.root.mouseDragged(mouseX, mouseY, button);
    }

    @Override
    public void mouseReleased(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        this.root.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean charTyped(final char c) {
        return this.root.charTyped(c);
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        return this.menu.isOpen() ? this.menu.keyPressed(key, scanCode, modifiers)
                : this.root.keyPressed(key, scanCode, modifiers);
    }

    @Override
    public boolean takesTyping() {
        return IDesktopApp.typingIn(this.root);
    }

    /** Whether its menu is open, which has every key until it closes. */
    protected boolean menuOpen() {
        return this.menu.isOpen();
    }

    /** Opens the menu at that point, kept inside the window. */
    protected void openMenu(final List<ContextMenu.Item> items, final int x, final int y) {
        this.menu.open(items, x, y, this.left, this.top, this.width, this.height);
    }

    /** A field of the window's own, one line of so many letters. */
    protected TextField field(final int longest) {
        return this.root.add(new TextField(longest));
    }

    /** Lays a field out at that place, or puts it away. */
    protected static void place(final TextField field, final boolean shown, final int x, final int y, final int w) {
        field.setVisible(shown);
        field.setBounds(x, y, w, PagePen.BUTTON_H);
    }

    /** Where what was drawn under that name stands, for a test to press; null when the last frame drew none. */
    public int @Nullable [] point(final String id) {
        return this.hits.centre(id);
    }
}
