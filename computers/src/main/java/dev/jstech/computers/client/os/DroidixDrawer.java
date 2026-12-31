/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.os.web.BrowserApp;
import dev.jstech.computers.gui.SettingsSubject;
import dev.jstech.computers.operation.payload.DiskFilesPayload;
import dev.jstech.computers.operation.payload.program.StorePayloads;
import dev.jstech.computers.os.WindowKeys;
import dev.jstech.core.client.gui.component.ScrollGrips;
import dev.jstech.core.client.gui.component.TypedText;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * Droidix's drawer of apps on the PC: a pane over the desk with the ones started the most over all there are, and a
 * search along its top that, as it is typed into, finds apps, the pages of Settings, files, the web and the Store.
 */
final class DroidixDrawer {

    private final DesktopState desktop;
    private final DroidixShell shell;
    private final TypedText asked = new TypedText(LETTERS);
    /** How many rows of apps are scrolled past, and how many there are to. */
    private int scroll;
    private int most;

    private static final int WIDE = 280;
    private static final int TALL = 262;
    private static final int TOP = 34;
    private static final int COLUMNS = 5;
    private static final int COLUMN_W = 52;
    private static final int ROW_H = 38;
    /* Where every app begins under the search and the ones used most, and how tall the pane's foot is. */
    private static final int ALL_Y = 92;
    private static final int FOOT_H = 45;
    private static final int FACE = 18;
    private static final int WAY_W = 44;
    private static final int LETTERS = 40;
    private static final int MOST_FOUND = 4;
    private static final ResourceLocation CHROMO = id("chromo");
    private static final ResourceLocation SETTINGS = id("settings");
    /* Settings' pages as the search finds them, each with its mark. */
    private static final List<SettingsPage> PAGES = List.of(
            new SettingsPage(SettingsApp.PAGE_NETWORK, DroidixTexts.PAGE_NETWORK, DroidixTexts.PAGE_NETWORK_ABOUT,
                    DroidixMarks.CABLE),
            new SettingsPage(SettingsApp.PAGE_ADDRESS, DroidixTexts.PAGE_ADDRESS, DroidixTexts.PAGE_ADDRESS_ABOUT,
                    DroidixMarks.SPOT),
            new SettingsPage(SettingsApp.PAGE_PERSONALIZE, DroidixTexts.PAGE_LOOK, DroidixTexts.PAGE_LOOK_ABOUT,
                    DroidixMarks.SCREEN),
            new SettingsPage(SettingsApp.PAGE_SYSTEM, DroidixTexts.PAGE_SYSTEM, DroidixTexts.PAGE_SYSTEM_ABOUT,
                    DroidixMarks.GEAR),
            new SettingsPage(SettingsApp.PAGE_STORAGE, DroidixTexts.PAGE_STORAGE, DroidixTexts.PAGE_STORAGE_ABOUT,
                    DroidixMarks.DISK),
            new SettingsPage(SettingsApp.PAGE_PROGRAMS, DroidixTexts.PAGE_APPS, DroidixTexts.PAGE_APPS_ABOUT,
                    DroidixMarks.APPS),
            new SettingsPage(SettingsApp.PAGE_SOUND, DroidixTexts.PAGE_SOUND, DroidixTexts.PAGE_SOUND_ABOUT,
                    DroidixMarks.SPEAK),
            new SettingsPage(SettingsApp.PAGE_USERS, DroidixTexts.PAGE_USERS, DroidixTexts.PAGE_USERS_ABOUT,
                    DroidixMarks.PEOPLE));

    DroidixDrawer(final DesktopState desktop, final DroidixShell shell) {
        this.desktop = desktop;
        this.shell = shell;
    }

    /** Opened again, with nothing typed. */
    void reset() {
        this.asked.clear();
        this.scroll = 0;
    }

    /** What its search holds. */
    String asked() {
        return this.asked.text();
    }

    void render(final DroidixPen pen, final int sw, final int sh) {
        final DroidixInk.Colours c = pen.colours();
        final int w = Math.min(WIDE, sw - 16);
        final int h = Math.min(TALL, sh - TOP - DroidixShell.BAND - 4);
        final int x = (sw - w) / 2;
        final int y = TOP;
        pen.panel(x, y, w, h);
        pen.hit("drawer", x, y, w, h, () -> { });
        pen.rect(x + 10, y + 10, w - 20, 18, c.high());
        pen.glyph(DroidixMarks.FIND, x + 16, y + 15, c.dim());
        if (this.asked.isEmpty()) {
            pen.text(pen.cut(DroidixPen.say(DroidixTexts.SEARCH), w - 44, DroidixPen.SMALL), x + 28, y + 16, c.dim(),
                    DroidixPen.SMALL);
            this.apps(pen, x, y, w, h - FOOT_H);
        } else {
            this.asked.draw(pen.graphics(), pen.font(), x + 28, y + 15, w - 56, DroidixPen.WORDS, c.ink(),
                    TypedText.blinks());
            pen.glyph(DroidixMarks.CROSS, x + w - 21, y + 16, c.dim());
            pen.hit("clear", x + w - 26, y + 11, 16, 16, this::reset);
            this.found(pen, x, y, w, h - FOOT_H);
        }
        this.foot(pen, x, y + h - FOOT_H, w);
    }

    void typed(final char letter) {
        if (this.asked.type(letter)) {
            this.scroll = 0;
        }
    }

    /** Enter opens the first thing found; the rest are the search's own. */
    void key(final int key, final int modifiers) {
        if (!this.asked.press(key, modifiers)
                && (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER)) {
            final Runnable first = this.asked.isEmpty() ? null : this.first();
            if (first != null) {
                first.run();
            }
        }
    }

    void scrolled(final int by) {
        this.scroll = Math.max(0, Math.min(this.most, this.scroll + by));
    }

    /* The five started the most, and under them every app, by name, as many rows as there is room for. */
    private void apps(final DroidixPen pen, final int x, final int y, final int w, final int h) {
        final DroidixInk.Colours c = pen.colours();
        final int left = x + (w - COLUMNS * COLUMN_W) / 2;
        pen.text(DroidixPen.say(DroidixTexts.USED_MOST), x + 12, y + 36, c.dim(), DroidixPen.SMALL);
        final List<Launcher> all = this.shell.apps();
        final List<Launcher> often = StartHabits.at(this.desktop.hostPos()).byUse(all);
        for (int i = 0; i < Math.min(COLUMNS, often.size()); i++) {
            // Known by their pictures alone: each is below with its name as well.
            this.cell(pen, often.get(i), left + i * COLUMN_W, y + 43, 26, "often.");
        }
        pen.rect(x + 10, y + 74, w - 20, DroidixPen.LINE, c.line());
        pen.text(DroidixPen.say(DroidixTexts.ALL_APPS), x + 12, y + 80, c.dim(), DroidixPen.SMALL);
        final List<Launcher> named = all.stream().sorted(Comparator.comparing(
                (Launcher one) -> one.label().toLowerCase(Locale.ROOT))).toList();
        final int rows = (named.size() + COLUMNS - 1) / COLUMNS;
        final int shown = Math.max(1, (h - ALL_Y) / ROW_H);
        this.most = Math.max(0, rows - shown);
        this.scroll = Math.min(this.scroll, this.most);
        for (int i = this.scroll * COLUMNS; i < Math.min(named.size(), (this.scroll + shown) * COLUMNS); i++) {
            this.cell(pen, named.get(i), left + i % COLUMNS * COLUMN_W, y + ALL_Y - 3 + (i / COLUMNS - this.scroll)
                    * ROW_H, ROW_H - 2, "app.");
        }
        if (this.most > 0) {
            final float track = shown * ROW_H - 4;
            final float thumb = track * shown / rows;
            final float at = y + ALL_Y + (track - thumb) * this.scroll / this.most;
            pen.rect(x + w - 6, y + ALL_Y, 3, track, c.high());
            pen.rect(x + w - 6, at, 3, thumb, c.line());
            ScrollGrips.upright(pen.graphics(), x + w - 6, y + ALL_Y, 3, track, at, thumb, this.most,
                    to -> this.scroll = to);
        }
    }

    /* An app's place, {@code tall} high, its name under its picture where there is room for one. */
    private void cell(final DroidixPen pen, final Launcher app, final int x, final int y, final int tall,
                      final String kind) {
        pen.hover(x, y, COLUMN_W, tall);
        final float middle = x + COLUMN_W / 2.0F;
        pen.icon(app.programId(), middle - DroidixPen.LARGE_ICON / 2, y + 3, DroidixPen.LARGE_ICON);
        if (tall >= ROW_H - 2) {
            final float size = pen.wide(app.label(), DroidixPen.SMALL) <= COLUMN_W + 2 ? DroidixPen.SMALL
                    : DroidixPen.TINY;
            pen.textMid(pen.cut(app.label(), COLUMN_W + 2, size), middle, y + 27, pen.colours().ink(), size);
        }
        pen.hit(kind + app.programId(), x, y, COLUMN_W, tall, () -> this.shell.run(app));
    }

    /* The foot of the pane: who is there and at which computer, and the three ways to leave it. */
    private void foot(final DroidixPen pen, final int x, final int y, final int w) {
        final DroidixInk.Colours c = pen.colours();
        pen.rect(x + DroidixPen.LINE, y, w - 2 * DroidixPen.LINE, FOOT_H - DroidixPen.LINE, c.card());
        final Minecraft game = Minecraft.getInstance();
        if (game.player != null) {
            PlayerFaceRenderer.draw(pen.graphics(), game.player.getSkin(), x + 10, y + 8, FACE);
        }
        final int ways = x + w - 10 - 3 * (WAY_W + 4);
        final float room = ways - x - 38;
        pen.text(pen.cut(game.getUser().getName(), room, DroidixPen.WORDS), x + 34, y + 11, c.ink(),
                DroidixPen.WORDS);
        pen.text(pen.cut(this.desktop.accountLabel(), room, DroidixPen.SMALL), x + 34, y + 22, c.dim(),
                DroidixPen.SMALL);
        pen.button("lock", DroidixPen.say(DroidixTexts.LOCK), ways, y + 9, WAY_W, 17, false, () -> {
            this.shell.close();
            this.desktop.power().lock();
        });
        pen.button("restart", DroidixPen.say(DroidixTexts.RESTART), ways + WAY_W + 4, y + 9, WAY_W, 17, false, () -> {
            this.shell.close();
            this.desktop.power().restart();
        });
        pen.button("turn_off", DroidixPen.say(DroidixTexts.TURN_OFF), ways + 2 * (WAY_W + 4), y + 9, WAY_W, 17,
                c.clay(), c.onClay(), () -> {
                    this.shell.close();
                    this.desktop.power().shutDown();
                });
    }

    /* What goes by what is typed: the app it is most like, Settings' pages, files, the web and the Store. */
    private void found(final DroidixPen pen, final int x, final int y, final int w, final int h) {
        final DroidixInk.Colours c = pen.colours();
        final int half = (w - 30) / 2;
        final Launcher best = this.app();
        int left = y + 36;
        if (best != null) {
            this.best(pen, best, x + 10, left, half);
            left += 66;
        }
        final List<SettingsPage> pages = this.pages();
        if (!pages.isEmpty()) {
            pen.text(DroidixPen.say(DroidixTexts.SETTINGS), x + 12, left, c.dim(), DroidixPen.SMALL);
            left += 12;
            for (final SettingsPage page : pages) {
                if (left + 19 > y + h - 4) {
                    break;
                }
                this.page(pen, page, x + 10, left, half);
                left += 25;
            }
        }
        final int cx = x + 22 + half;
        int right = y + 36;
        final List<DiskFilesPayload.WireFile> files = this.files();
        if (!files.isEmpty()) {
            pen.text(DroidixPen.say(DroidixTexts.FILES), cx, right, c.dim(), DroidixPen.SMALL);
            right += 13;
            for (final DiskFilesPayload.WireFile file : files) {
                this.file(pen, file, cx, right, half);
                right += 24;
            }
            right += 4;
        }
        pen.text(DroidixPen.say(DroidixTexts.ON_THE_WEB), cx, right, c.dim(), DroidixPen.SMALL);
        right += 14;
        final String asking = DroidixPen.say(DroidixTexts.WEB_FOR.with(this.asked()));
        if (pen.over(cx - 2, right - 4, half, 15)) {
            pen.rect(cx - 2, right - 4, half, 15, c.card());
        }
        pen.glyph(DroidixMarks.FIND, cx + 4, right, c.dim());
        pen.text(pen.cut(asking, half - 24, DroidixPen.SMALL), cx + 21, right, c.ink(), DroidixPen.SMALL);
        pen.hit("web", cx - 2, right - 4, half, 15, this::web);
        right += 22;
        final StorePayloads.Row served = this.shell.store().bestFor(this.asked());
        if (served != null) {
            pen.text(DroidixPen.say(DroidixTexts.IN_THE_STORE), cx, right, c.dim(), DroidixPen.SMALL);
            right += 13;
            pen.icon(DroidixStore.idOf(served.program()), cx, right, DroidixPen.ICON);
            pen.text(pen.cut(served.name(), half - 66, DroidixPen.SMALL), cx + 21, right + 4, c.ink(),
                    DroidixPen.SMALL);
            pen.button("get", DroidixPen.say(DroidixTexts.GET), cx + half - 42, right, 38, 15, false, () ->
                    PacketDistributor.sendToServer(new StorePayloads.Get(this.desktop.hostPos(), served.program())));
        }
    }

    private void best(final DroidixPen pen, final Launcher app, final int x, final int y, final int w) {
        final DroidixInk.Colours c = pen.colours();
        pen.rect(x, y, w, 58, c.card());
        pen.icon(app.programId(), x + 8, y + 8, DroidixPen.LARGE_ICON);
        pen.text(pen.cut(app.label(), w - 40, DroidixPen.WORDS), x + 35, y + 9, c.ink(), DroidixPen.WORDS);
        pen.text(DroidixPen.say(DroidixTexts.APP), x + 35, y + 21, c.dim(), DroidixPen.SMALL);
        float at = x + 8 + pen.button("open", DroidixPen.say(DroidixTexts.OPEN), x + 8, y + 36, 38, 15, true,
                () -> this.shell.run(app)) + 8;
        for (final Shortcut shortcut : this.shortcuts(app)) {
            final String label = DroidixPen.say(shortcut.label());
            if (at + pen.wide(label, DroidixPen.SMALL) > x + w - 4) {
                break;
            }
            at += pen.link("shortcut." + shortcut.label().key(), label, at, y + 41, () -> {
                this.shell.close();
                shortcut.opens().run();
            }) + 8;
        }
    }

    private void page(final DroidixPen pen, final SettingsPage page, final int x, final int y, final int w) {
        final DroidixInk.Colours c = pen.colours();
        if (pen.over(x, y - 3, w, 24)) {
            pen.rect(x, y - 3, w, 24, c.card());
        }
        pen.rect(x + 2, y, 19, 19, c.high());
        pen.glyphMid(page.mark(), x + 11.5F, y + 9.5F, c.accent());
        pen.text(pen.cut(DroidixPen.say(page.name()), w - 32, DroidixPen.SMALL), x + 28, y + 1.4F, c.ink(),
                DroidixPen.SMALL);
        pen.text(pen.cut(DroidixPen.say(page.about()), w - 32, DroidixPen.TINY), x + 28, y + 11, c.dim(),
                DroidixPen.TINY);
        pen.hit("page." + page.page(), x, y - 3, w, 24, () -> this.openPage(page));
    }

    private void file(final DroidixPen pen, final DiskFilesPayload.WireFile file, final int x, final int y,
                      final int w) {
        final DroidixInk.Colours c = pen.colours();
        if (pen.over(x - 2, y - 3, w, 21)) {
            pen.rect(x - 2, y - 3, w, 21, c.card());
        }
        FileIcons.draw(pen.graphics(), x - 1, y - 1, FileIcons.kindOfPath(file.path(), file.directory()),
                this.desktop.icons());
        pen.text(pen.cut(DesktopIcons.baseName(file.path()), w - 26, DroidixPen.SMALL), x + 21, y, c.ink(),
                DroidixPen.SMALL);
        final TextKey where = file.directory() ? DroidixTexts.FOLDER
                : this.desktop.deskFiles().contains(file) ? DroidixTexts.FILE : DroidixTexts.RECENT;
        pen.text(DroidixPen.say(where), x + 21, y + 10, c.dim(), DroidixPen.TINY);
        pen.hit("file." + DesktopIcons.baseName(file.path()), x - 2, y - 3, w, 21, () -> this.openFile(file));
    }

    /* What Enter does: the first thing found, or the web when nothing here goes by it. */
    @Nullable
    private Runnable first() {
        final Launcher app = this.app();
        if (app != null) {
            return () -> this.shell.run(app);
        }
        final List<SettingsPage> pages = this.pages();
        if (!pages.isEmpty()) {
            return () -> this.openPage(pages.getFirst());
        }
        final List<DiskFilesPayload.WireFile> files = this.files();
        return files.isEmpty() ? this::web : () -> this.openFile(files.getFirst());
    }

    /* The app whose name starts with what is typed, or holds it. */
    @Nullable
    private Launcher app() {
        final String wanted = this.asked().strip().toLowerCase(Locale.ROOT);
        return this.shell.apps().stream().filter(one -> ProgramNames.holds(one, wanted))
                .min(Comparator.comparing((Launcher one) -> !one.label().toLowerCase(Locale.ROOT).startsWith(wanted))
                        .thenComparing(Launcher::label)).orElse(null);
    }

    private List<SettingsPage> pages() {
        final String wanted = this.asked().strip().toLowerCase(Locale.ROOT);
        return PAGES.stream().filter(page -> (DroidixPen.say(page.name()) + " " + DroidixPen.say(page.about()))
                .toLowerCase(Locale.ROOT).contains(wanted)).limit(MOST_FOUND).toList();
    }

    /* The files on the desk that go by what is typed, and those opened lately. */
    private List<DiskFilesPayload.WireFile> files() {
        final String wanted = this.asked().strip().toLowerCase(Locale.ROOT);
        final List<DiskFilesPayload.WireFile> out = new ArrayList<>();
        for (final DiskFilesPayload.WireFile file : this.desktop.deskFiles()) {
            if (DesktopIcons.baseName(file.path()).toLowerCase(Locale.ROOT).contains(wanted)) {
                out.add(file);
            }
        }
        for (final String path : StartHabits.at(this.desktop.hostPos()).recent()) {
            if (DesktopIcons.baseName(path).toLowerCase(Locale.ROOT).contains(wanted)
                    && out.stream().noneMatch(file -> file.path().equals(path))) {
                out.add(new DiskFilesPayload.WireFile(path, "", 0L, false, false));
            }
        }
        return out.subList(0, Math.min(MOST_FOUND, out.size()));
    }

    /* Where an app may be opened at besides its start. */
    private List<Shortcut> shortcuts(final Launcher app) {
        if (SETTINGS.equals(app.programId())) {
            return List.of(new Shortcut(DroidixTexts.PAGE_SOUND, () -> this.setting(SettingsApp.PAGE_SOUND)),
                    new Shortcut(DroidixTexts.PAGE_STORAGE, () -> this.setting(SettingsApp.PAGE_STORAGE)),
                    new Shortcut(DroidixTexts.PAGE_USERS, () -> this.setting(SettingsApp.PAGE_USERS)));
        }
        return List.of();
    }

    private void setting(final SettingsSubject page) {
        this.desktop.opener().openSettingsPage(page);
    }

    private void openPage(final SettingsPage page) {
        this.shell.close();
        this.setting(page.page());
    }

    private void openFile(final DiskFilesPayload.WireFile file) {
        this.shell.close();
        if (file.directory()) {
            this.desktop.opener().openFolder(file.path());
        } else {
            this.desktop.opener().openFile(file.path());
        }
    }

    /* Asks the web in the browser there is. */
    private void web() {
        final String wanted = this.asked().strip();
        this.shell.close();
        this.desktop.opener().openOrFocus(WindowKeys.of(CHROMO));
        for (final DesktopWindow window : this.desktop.wm().all()) {
            if (window.app() instanceof BrowserApp browser) {
                browser.engine().go(wanted);
                return;
            }
        }
    }

    private static ResourceLocation id(final String path) {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, path);
    }

    /** One of Settings' pages: which, its name, what is on it and its mark. */
    private record SettingsPage(SettingsSubject page, TextKey name, TextKey about, String[] mark) {
    }

    /** A place an app opens at. */
    private record Shortcut(TextKey label, Runnable opens) {
    }
}
