/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.MenuBar;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * The menu bar along the top of a small program: every title on it drops a menu, and every line of a menu does
 * something, or says by being dim that it cannot now. A program names its titles and what is of its own in them; the
 * window's Close, Refresh and what the program is, which nearly all of them end with, are written here once.
 */
@TextHolder
final class ProgramMenus {

    private final MenuBar bar = new MenuBar(MENU_W, ROW_H);
    private final IDesktopApp app;
    private final String program;

    /** How tall the bar is. */
    static final int HEIGHT = 11;
    private static final int MENU_W = 118;
    private static final int ROW_H = 11;
    private static final String HELP_VIEWER = "help_viewer";
    private static final TextKey CLOSE = TextKey.of("jsc.program_menu.close", "Close");
    private static final TextKey REFRESH = TextKey.of("jsc.program_menu.refresh", "Refresh");
    private static final TextKey HELP_TOPICS = TextKey.of("jsc.program_menu.help_topics", "Help Topics");
    private static final TextKey ABOUT = TextKey.of("jsc.program_menu.about", "About %s");

    /** The menus of {@code app}, which is the mod's program {@code program}. */
    ProgramMenus(final IDesktopApp app, final String program) {
        this.app = app;
        this.program = program;
    }

    /** The menus of {@code app} where it writes every line itself: {@code lines} says what drops from each title. */
    static ProgramMenus of(final IDesktopApp app, final String program, final List<TextKey> titles,
                           final Function<TextKey, List<ContextMenu.Item>> lines) {
        final ProgramMenus out = new ProgramMenus(app, program);
        for (final TextKey title : titles) {
            out.add(title, () -> lines.apply(title));
        }
        return out;
    }

    /** Adds a title and what drops from it, asked as it opens. */
    ProgramMenus add(final TextKey title, final Supplier<List<ContextMenu.Item>> items) {
        bar.add(GameText.resolve(title), items);
        return this;
    }

    /** Adds the title whose menu ends with closing the window, after {@code own}, the program's own lines in it. */
    ProgramMenus file(final TextKey title, final Supplier<List<ContextMenu.Item>> own) {
        return add(title, () -> {
            final List<ContextMenu.Item> out = new ArrayList<>(own.get());
            if (!out.isEmpty()) {
                out.add(ContextMenu.Item.separator());
            }
            out.add(item(CLOSE, true, () -> ActiveDesktop.closeWindowFor(app)));
            return out;
        });
    }

    /** Adds the title that tells of the program: its help, where the system has a viewer for it, and what it is. */
    ProgramMenus help(final TextKey title) {
        return add(title, this::helpLines);
    }

    /** What that title drops, for a program that writes its own menus. */
    List<ContextMenu.Item> helpLines() {
        final List<ContextMenu.Item> out = new ArrayList<>();
        if (ActiveDesktop.launches(JsComputers.MODID + ":" + HELP_VIEWER)) {
            out.add(item(HELP_TOPICS, true, () -> ActiveDesktop.openProgramById(HELP_VIEWER)));
        }
        out.add(new ContextMenu.Item(GameText.resolve(ABOUT.with(name())), true,
                () -> ActiveDesktop.tell(name(), does())));
        return out;
    }

    /** A line of a menu. */
    static ContextMenu.Item item(final TextKey words, final boolean enabled, final Runnable action) {
        return new ContextMenu.Item(GameText.resolve(words), enabled, action);
    }

    /** The line that asks the machine again. */
    static ContextMenu.Item refresh(final Runnable action) {
        return item(REFRESH, true, action);
    }

    /** The line that opens another of the mod's programs, by the desktop's name for it; dim where it is not there. */
    static ContextMenu.Item opens(final String other) {
        final ProgramSpec spec = OsRegistry.getProgram(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, other));
        final String name = spec == null ? other
                : GameText.resolve(TextKey.of(spec.titleKey(), spec.displayName()));
        return new ContextMenu.Item(name, ActiveDesktop.launches(JsComputers.MODID + ":" + other),
                () -> ActiveDesktop.openProgramById(other));
    }

    /** Draws the bar on top of the window's content, and what has dropped from it over the rest: last of all. */
    void render(final GuiGraphics g, final UiContext ctx, final int x, final int y, final int width,
                final int height) {
        bar.setBounds(x, y, width, HEIGHT);
        bar.setWindow(x, y, width, height);
        bar.render(g, ctx);
    }

    /** Whether a click was the bar's, on a title or in what has dropped from one. */
    boolean clicked(final double mouseX, final double mouseY, final int button) {
        return bar.mouseClicked(mouseX, mouseY, button);
    }

    /** Whether a key was for the menu that is open. */
    boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        return bar.keyPressed(key, scanCode, modifiers);
    }

    /** Whether a menu is open. */
    boolean isOpen() {
        return bar.isOpen();
    }

    /** The bar itself, for a test that clicks its titles. */
    MenuBar bar() {
        return bar;
    }

    private String name() {
        final ProgramSpec spec = spec();
        return spec == null ? app.title() : GameText.resolve(TextKey.of(spec.titleKey(), spec.displayName()));
    }

    private String does() {
        final ProgramSpec spec = spec();
        return spec == null ? app.title() : GameText.resolve(TextKey.of(spec.descriptionKey(), spec.description()));
    }

    private ProgramSpec spec() {
        return OsRegistry.getProgram(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, program));
    }
}
