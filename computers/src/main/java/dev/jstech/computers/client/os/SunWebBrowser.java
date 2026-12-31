/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/**
 * The browser a Solarix administration tool is open in, over {@link SunWebConsole}'s page: its menus, Back, Forward
 * and Reload with the address, and the tool's tabs, each of which is a page of its own to the browser, so that Back
 * goes to the tab shown before. Shared by ZFS Administration, the Container Manager and the Sun Ray administration.
 */
@TextHolder
final class SunWebBrowser {

    private final Supplier<List<String>> tabs;
    private final IntSupplier shown;
    private final IntConsumer show;
    private final Runnable reload;
    private final ProgramMenus menus;
    /* The tabs left, the last of them first, and those come back from. */
    private final Deque<Integer> behind = new ArrayDeque<>();
    private final Deque<Integer> ahead = new ArrayDeque<>();
    private int lastX;
    private int lastY;

    private static final int MENU_H = ProgramMenus.HEIGHT;
    private static final int BAR_H = SunWebConsole.BAR_H;
    private static final TextKey FILE = TextKey.of("jsc.sun_web_console.file", "File");
    private static final TextKey VIEW = TextKey.of("jsc.sun_web_console.view", "View");
    private static final TextKey GO = TextKey.of("jsc.sun_web_console.go", "Go");
    private static final TextKey HELP = TextKey.of("jsc.sun_web_console.help", "Help");
    private static final TextKey BACK = TextKey.of("jsc.sun_web_console.back", "Back");
    private static final TextKey FORWARD = TextKey.of("jsc.sun_web_console.forward", "Forward");
    private static final TextKey RELOAD = TextKey.of("jsc.sun_web_console.reload", "Reload");
    /* The bar's buttons, from its left edge. */
    private static final List<TextKey> BUTTONS = List.of(BACK, FORWARD, RELOAD);

    /**
     * The browser of the tool {@code app}, which is the mod's program {@code program}: {@code tabs} are its tabs'
     * names, {@code shown} the one in front, {@code show} puts another there and {@code reload} asks the machine again.
     */
    SunWebBrowser(final IDesktopApp app, final String program, final Supplier<List<String>> tabs,
                  final IntSupplier shown, final IntConsumer show, final Runnable reload) {
        this.tabs = tabs;
        this.shown = shown;
        this.show = show;
        this.reload = reload;
        this.menus = new ProgramMenus(app, program).file(FILE, List::of)
                .add(VIEW, () -> List.of(ProgramMenus.item(RELOAD, true, this.reload))).add(GO, this::places)
                .help(HELP);
    }

    /** Draws the browser's bar and the console's head under it; the page is the tool's, {@link #menus} comes last. */
    void head(final GuiGraphics g, final Font font, final OsSkin skin, final int x, final int y, final int w,
              final String host, final String path, final String name) {
        lastX = x;
        lastY = y;
        final int barY = y + MENU_H;
        int bx = x + 4;
        for (final TextKey label : BUTTONS) {
            final String words = GameText.resolve(label);
            final int bw = font.width(words) + 10;
            skin.button(g, font, bx, barY + 1, bw, BAR_H - 3, words, false, false, false, works(label));
            bx += bw + 3;
        }
        skin.field(g, bx + 4, barY + 1, x + w - bx - 8, BAR_H - 3, false);
        Draw.text(g, font, Texts.clip(font, "https://" + host + ":6789/" + path, x + w - bx - 14), bx + 7, barY + 3,
                skin.text());
        SunWebConsole.head(g, font, skin, x, y, w, host, name, tabs.get(), shown.getAsInt());
    }

    /** Draws the menus over everything else of the window. */
    void menus(final GuiGraphics g, final UiContext ctx, final int x, final int y, final int w, final int h) {
        menus.render(g, ctx, x, y, w, h);
    }

    /** Whether a click was the browser's: on its menus, its bar or the tool's tabs. */
    boolean clicked(final double mouseX, final double mouseY, final int button) {
        if (menus.clicked(mouseX, mouseY, button)) {
            return true;
        }
        final Font font = Minecraft.getInstance().font;
        final int barY = lastY + MENU_H;
        if (mouseY >= barY && mouseY < barY + BAR_H) {
            press(font, mouseX);
            return true;
        }
        final int tabY = SunWebConsole.tabRowY(lastY);
        if (mouseY < tabY || mouseY >= tabY + SunWebConsole.TAB_H) {
            return false;
        }
        final int at = SunWebConsole.tabAt(font, lastX, tabs.get(), mouseX);
        if (at >= 0) {
            go(at);
        }
        return true;
    }

    /** Whether a key was for the menu that is open. */
    boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        return menus.keyPressed(key, scanCode, modifiers);
    }

    boolean menuOpen() {
        return menus.isOpen();
    }

    /* Opens a tab, leaving the one shown behind it. */
    private void go(final int tab) {
        if (tab != shown.getAsInt()) {
            behind.push(shown.getAsInt());
            ahead.clear();
            show.accept(tab);
        }
    }

    private void turn(final Deque<Integer> from, final Deque<Integer> to) {
        if (!from.isEmpty()) {
            to.push(shown.getAsInt());
            show.accept(from.pop());
        }
    }

    private boolean works(final TextKey label) {
        return label == RELOAD || !(label == BACK ? behind : ahead).isEmpty();
    }

    private void press(final Font font, final double mouseX) {
        int bx = lastX + 4;
        for (final TextKey label : BUTTONS) {
            final int bw = font.width(GameText.resolve(label)) + 10;
            if (mouseX >= bx && mouseX < bx + bw) {
                run(label);
                return;
            }
            bx += bw + 3;
        }
    }

    private void run(final TextKey label) {
        if (label == RELOAD) {
            reload.run();
        } else if (label == BACK) {
            turn(behind, ahead);
        } else {
            turn(ahead, behind);
        }
    }

    /* The Go menu: Back, Forward, and the tool's own tabs, the one shown dim. */
    private List<ContextMenu.Item> places() {
        final List<ContextMenu.Item> out = new ArrayList<>();
        out.add(ProgramMenus.item(BACK, works(BACK), () -> run(BACK)));
        out.add(ProgramMenus.item(FORWARD, works(FORWARD), () -> run(FORWARD)));
        out.add(ContextMenu.Item.separator());
        final List<String> names = tabs.get();
        for (int i = 0; i < names.size(); i++) {
            final int tab = i;
            out.add(new ContextMenu.Item(names.get(i), i != shown.getAsInt(), () -> go(tab)));
        }
        return out;
    }
}
