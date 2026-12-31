/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.UiContext;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.glfw.GLFW;

/**
 * A window Visual Paradox opens over its own to ask something or to show what is about to be done: one of a size, with
 * its buttons along the foot, that goes when it is answered or put away.
 */
abstract class ParadoxDialog implements IDesktopApp {

    private final ParadoxApp app;
    private final String title;
    private final int wide;
    private final int tall;
    private final TaskHits hits = new TaskHits();
    private final PageFields fields = new PageFields();
    private final ContextMenu menu = new ContextMenu(110, 11);
    private OsSkin skin = OsSkin.fallback();
    private int mouseX;
    private int mouseY;
    static final int FOOT_H = 22;
    static final int EDGE = 10;

    /** @param wide the room it is drawn in, and {@code tall} */
    ParadoxDialog(final ParadoxApp app, final String title, final int wide, final int tall) {
        this.app = app;
        this.title = title;
        this.wide = wide;
        this.tall = tall;
    }

    /** Draws what it asks, over its foot. */
    abstract void ask(ParadoxPen pen, UiContext ctx, int x, int y, int w, int h);

    /** Draws its foot's own words and buttons; gives nothing, each button drawn from the right. */
    abstract void foot(ParadoxPen pen, int x, int y, int w);

    /** Enter was pressed with nothing typed in. */
    void entered() {
    }

    /** The arrow up, -1, or down, 1, was pressed, typing or not; whether the dialog has a list it goes along. */
    boolean stepped(final int by) {
        return false;
    }

    final ParadoxApp app() {
        return this.app;
    }

    final PageFields fields() {
        return this.fields;
    }

    final void close() {
        ActiveDesktop.closeDialog(this);
    }

    // what every one draws

    /** A button of the foot, its right edge at {@code right}; gives where the next one's is. */
    final int footButton(final ParadoxPen pen, final String id, final int right, final int y, final String label,
                         final boolean primary, final Runnable pressed) {
        final int w = Math.max(48, pen.page().smallW(label) + 14);
        pen.page().button(id, right - w, y + 5, w, label, primary, pressed);
        return right - w - 4;
    }

    final void field(final ParadoxPen pen, final UiContext ctx, final String id, final String value, final int x,
                     final int y, final int w, final Consumer<String> kept) {
        this.fields.draw(pen.page(), ctx, id, value, x, y, w, kept);
    }

    /** A box that drops a list; what it holds is what is chosen now. */
    final void dropDown(final ParadoxPen pen, final String id, final String value, final int x, final int y,
                        final int w, final List<ContextMenu.Item> items) {
        ParadoxApp.dropBox(pen, this.menu, id, value, x, y, w, items);
    }

    /** One of a row of choices as wide as {@code w}; gives where the next one goes. */
    final int choice(final ParadoxPen pen, final String id, final int x, final int y, final int w, final int h,
                     final String label, final boolean on, final Runnable pressed) {
        final PagePen page = pen.page();
        pen.rect(x, y, w, h, on ? page.accent() : page.over(x, y, w, h) ? page.skin().listHover() : page.page());
        pen.frame(x, y, w, h, on ? page.accent() : page.line(), ShellPen.THIN);
        pen.textMid(label, x + w / 2.0F, y + (h - 7) / 2.0F, on ? page.skin().buttonText(true) : page.ink(),
                ShellPen.SMALL);
        pen.spot(id, x, y, w, h, pressed);
        return x + w;
    }

    // the window

    @Override
    public final String title() {
        return this.title;
    }

    @Override
    public final int defaultWidth() {
        return this.wide + 2;
    }

    @Override
    public final int defaultHeight() {
        return this.tall + DesktopWindow.TITLE_H + 2;
    }

    @Override
    public final int minWidth() {
        return this.wide / 2;
    }

    @Override
    public final int minHeight() {
        return this.tall / 2;
    }

    @Override
    public final void applySkin(final OsSkin value) {
        this.skin = value;
    }

    @Override
    public final ResourceLocation iconId() {
        return ParadoxApp.ID;
    }

    @Override
    public final void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                                    final int height, final int mx, final int my, final float partialTick) {
        this.mouseX = mx;
        this.mouseY = my;
        this.hits.clear();
        this.fields.begin();
        final PagePen page = new PagePen(g, font, this.skin, this.hits, this.menu.isOpen() ? -1 : mx,
                this.menu.isOpen() ? -1 : my);
        final ParadoxPen pen = new ParadoxPen(page);
        page.fill(x, y, width, height, page.page());
        final int foot = y + height - FOOT_H;
        this.ask(pen, new UiContext(this.skin, font, mx, my, partialTick), x, y, width, height - FOOT_H);
        page.fill(x, foot, width, FOOT_H, page.soft());
        this.foot(pen, x, foot, width);
    }

    @Override
    public final boolean modalActive() {
        return this.menu.isOpen();
    }

    @Override
    public final void renderModal(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                                  final int height, final int mx, final int my) {
        this.menu.render(g, new UiContext(this.skin, font, mx, my, 0F));
    }

    @Override
    public final boolean wantsEscape() {
        return true;
    }

    @Override
    public final void mouseClicked(final DesktopWindow window, final double mx, final double my, final int button) {
        if (this.menu.isOpen()) {
            this.menu.mouseClicked(mx, my, button);
        } else if (!this.fields.press(mx, my, button)) {
            this.hits.press(mx, my, button);
        }
    }

    @Override
    public final boolean mouseScrolled(final double delta) {
        if (this.menu.isOpen()) {
            return this.menu.mouseScrolled(this.mouseX, this.mouseY, delta);
        }
        this.scrolled(this.mouseX, this.mouseY, delta);
        return true;
    }

    void scrolled(final int mx, final int my, final double delta) {
    }

    @Override
    public final boolean takesTyping() {
        return this.fields.typing();
    }

    @Override
    public final boolean charTyped(final char c) {
        return this.fields.charTyped(c);
    }

    @Override
    public final boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        if (this.menu.isOpen()) {
            return this.menu.keyPressed(key, scanCode, modifiers);
        }
        final boolean enter = key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER;
        if ((key == GLFW.GLFW_KEY_UP || key == GLFW.GLFW_KEY_DOWN) && this.stepped(key == GLFW.GLFW_KEY_UP ? -1 : 1)) {
            return true;
        }
        if (this.fields.typing()) {
            this.fields.keyPressed(key, scanCode, modifiers);
            if (enter || key == GLFW.GLFW_KEY_ESCAPE) {
                this.fields.leave();
            }
            if (enter) {
                this.entered();
            }
            return true;
        }
        if (enter) {
            this.entered();
        } else if (key == GLFW.GLFW_KEY_ESCAPE) {
            this.close();
        }
        return enter || key == GLFW.GLFW_KEY_ESCAPE;
    }

    @Override
    public void onClosed() {
        this.app.closed(this);
    }

    /** Where something is on the desktop, by its name in the window. */
    public final int[] at(final String id) {
        final int[] at = this.hits.centre(id);
        return at == null ? new int[] {0, 0} : at;
    }
}
