/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.os.SharedFields;
import dev.jstech.computers.gui.layout.InstallerLayout;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.InstallerActionPayload;
import dev.jstech.computers.os.install.InstallPlan;
import dev.jstech.computers.os.install.InstallerFlow;
import dev.jstech.computers.os.install.InstallerPage;
import dev.jstech.core.client.gui.component.TypedText;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.lwjgl.glfw.GLFW;

/**
 * NonStop OS's System Generation, on the console Tandem gave its operators (computers/docs/design/operating-systems.md):
 * a screen in blocks, green on near black, with its keys along the foot. It asks which volume becomes {@code $SYSTEM}
 * and what the node is called, and then tells each step for both processors at once and both halves of the volume
 * filling together.
 */
@PaletteHolder
@TextHolder
final class InstallerNonStop implements IOwnInstallerPage {

    private final Consumer<InstallerActionPayload> send;
    private final IHostAddress host;
    private final IHostAddress monitor;
    private InstallerFlow flow;
    private int selected;
    /* The slot of a volume with something on it, waiting for the key that initializes it, or none. */
    private int confirming = InstallerFlow.NO_DISK;
    private final TypedText typing = new TypedText(InstallerFlow.MOST_NAME_LETTERS);
    private Text refused = Text.EMPTY;

    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "installer/nonstop",
            new Colours(0xFF04100C, 0xFF7AE0B0, 0xFF3A8A68, 0xFFE8FFF4, 0xFFFFC860, 0xFF0C3A2A, 0xFF3A8A68));

    private static final TextKey GENERATION = TextKey.of("jsc.install.nonstop.generation", "SYSTEM GENERATION");
    private static final TextKey DAY = TextKey.of("jsc.install.nonstop.day", "DAY %s  %s");
    private static final TextKey STEP = TextKey.of("jsc.install.nonstop.step", "STEP");
    private static final TextKey WHAT = TextKey.of("jsc.install.nonstop.what", "WHAT");
    private static final TextKey CPU = TextKey.of("jsc.install.nonstop.cpu", "CPU %s");
    private static final TextKey DONE = TextKey.of("jsc.install.nonstop.done", "DONE");
    private static final TextKey MIRRORED = TextKey.of("jsc.install.nonstop.mirrored", "THE MIRRORED VOLUME");
    private static final TextKey PRIMARY = TextKey.of("jsc.install.nonstop.primary", "$SYSTEM-P  PRIMARY");
    private static final TextKey MIRROR = TextKey.of("jsc.install.nonstop.mirror", "$SYSTEM-M  MIRROR");
    private static final TextKey EITHER = TextKey.of("jsc.install.nonstop.either",
            "IN A PAIR EITHER SERVER MAY STOP: THE OTHER GOES ON FROM THE SAME RECORD.");
    private static final TextKey RECORD = TextKey.of("jsc.install.nonstop.record", "RECORD %s OF %s");
    private static final TextKey WHICH = TextKey.of("jsc.install.nonstop.which", "WHICH VOLUME BECOMES $SYSTEM?");
    private static final TextKey VOLUME = TextKey.of("jsc.install.nonstop.volume", "VOLUME");
    private static final TextKey SIZE = TextKey.of("jsc.install.nonstop.size", "SIZE");
    private static final TextKey HOLDS = TextKey.of("jsc.install.nonstop.holds", "HOLDS");
    private static final TextKey EMPTY = TextKey.of("jsc.install.nonstop.empty", "NOTHING");
    private static final TextKey GOES = TextKey.of("jsc.install.nonstop.goes",
            "INITIALIZING IT TAKES AWAY WHAT IT HOLDS. PRESS F1 TO GO ON.");
    private static final TextKey CALLED = TextKey.of("jsc.install.nonstop.called", "WHAT IS THIS NODE CALLED?");
    private static final TextKey READY = TextKey.of("jsc.install.nonstop.ready",
            "SYSTEM GENERATION IS COMPLETE. LOAD THE SYSTEM TO START IT.");
    private static final TextKey KEYS_DISK = TextKey.of("jsc.install.nonstop.keys_disk",
            "F1-INITIALIZE    UP/DOWN-SELECT    F3-CANCEL");
    private static final TextKey KEYS_NAME = TextKey.of("jsc.install.nonstop.keys_name", "F1-GO ON    F3-CANCEL");
    private static final TextKey KEYS_COPY = TextKey.of("jsc.install.nonstop.keys_copy",
            "ESC-LEAVE THE CONSOLE, THE GENERATION GOES ON");
    private static final TextKey KEYS_DONE = TextKey.of("jsc.install.nonstop.keys_done", "F1-LOAD THE SYSTEM");

    /* The screen is written in rows and columns, as its own was. */
    private static final float COLUMN = 4.5F;
    private static final float ROW = 7.6F;
    private static final int COLUMNS = 84;
    private static final int LEFT = 3;
    private static final int TOP = 4;
    private static final int LAST_ROW = 32;
    private static final int FIRST_CPU = 46;
    private static final int SECOND_CPU = 62;
    private static final int BAR_FROM = 28;
    private static final int BAR_WIDE = 44;
    private static final int CARET_TICKS = 10;
    /* How many columns the band the system's name is typed on has for it. */
    private static final int NAME_COLUMNS = 31;
    private static final int PERMILLE = 1_000;
    /* A record of its volumes is two kilobytes, so this many to a megabyte. */
    private static final long RECORDS_A_MB = 512L;
    private static final long DAY_TICKS = 24_000L;

    InstallerNonStop(final InstallerFlow flow, final IHostAddress host, final IHostAddress monitor,
                     final Consumer<InstallerActionPayload> send) {
        this.send = send;
        this.host = host;
        this.monitor = monitor;
        this.accept(flow, false);
    }

    @Override
    public void accept(final InstallerFlow given, final boolean samePage) {
        this.flow = given;
        if (!samePage) {
            this.selected = 0;
            this.confirming = InstallerFlow.NO_DISK;
            this.refused = Text.EMPTY;
            this.typing.set(given.page() == InstallerPage.NAME ? given.computerName() : "");
        }
    }

    @Override
    public void paint(final GuiGraphics g, final Font font, final int x, final int y, final int ticksDone,
                      final int blink, final int mouseX, final int mouseY) {
        final Colours c = PALETTE.get();
        g.fill(x, y, x + InstallerLayout.WIDTH, y + InstallerLayout.HEIGHT, c.ground());
        final Page page = new Page(g, font, x + LEFT, y + TOP);
        page.band(0, 0, COLUMNS, c.ink());
        page.put(1, 0, this.flow.systemName().toUpperCase(Locale.ROOT), c.ground());
        page.put(30, 0, of(GENERATION.text()), c.ground());
        page.put(66, 0, clock(), c.ground());
        page.put(2, 2, "\\" + (this.flow.computerName().isBlank() ? "TANDEM" : this.flow.computerName().toUpperCase(
                Locale.ROOT)) + ".$SYSTEM.ZSYSGEN", c.dim());
        final TextKey keys = switch (this.flow.page()) {
            case DISK -> this.volumes(page, c);
            case NAME -> this.node(page, blink, c);
            case COPY -> this.steps(page, ticksDone, c);
            default -> this.complete(page, c);
        };
        if (!this.refused.isEmpty()) {
            page.put(2, 30, of(this.refused), c.hot());
        }
        page.band(0, LAST_ROW, COLUMNS, c.band());
        page.put(1, LAST_ROW, of(keys.text()), c.bright());
    }

    @Override
    public boolean key(final int key, final int modifiers) {
        final boolean go = key == GLFW.GLFW_KEY_F1 || key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER;
        if (key == GLFW.GLFW_KEY_F3) {
            // Its own cancels with the shifted F16, which no keyboard here has.
            if (this.flow.page() == InstallerPage.DISK || this.flow.page() == InstallerPage.NAME) {
                this.act(InstallerActionPayload.ACTION_QUIT, 0);
            }
            return true;
        }
        switch (this.flow.page()) {
            case DISK -> this.diskKey(key, go);
            case NAME -> this.nameKey(key, modifiers, go);
            case COPY -> {
            }
            default -> {
                if (go) {
                    this.act(InstallerActionPayload.ACTION_REBOOT, 0);
                }
            }
        }
        return true;
    }

    @Override
    public boolean typed(final char letter) {
        if (this.flow.page() == InstallerPage.NAME) {
            this.typing.type(letter);
        }
        return true;
    }

    @Override
    public void shares(final String page, final SharedFields fields) {
        fields.text(page + "name", this.typing::text, this.typing::follow)
                .number(page + "row", () -> this.selected, to -> this.selected = Math.max(0, to))
                .number(page + "confirming", () -> this.confirming, to -> this.confirming = to);
    }

    @Override
    public boolean click(final double mouseX, final double mouseY) {
        return false;
    }

    // What each page is

    private TextKey volumes(final Page page, final Colours c) {
        page.put(2, 4, of(WHICH.text()), c.bright());
        page.put(3, 7, of(VOLUME.text()), c.dim());
        page.put(46, 7, of(SIZE.text()), c.dim());
        page.put(60, 7, of(HOLDS.text()), c.dim());
        final List<InstallerFlow.Disk> disks = this.flow.disks();
        for (int i = 0; i < disks.size(); i++) {
            final InstallerFlow.Disk disk = disks.get(i);
            final int row = 9 + i * 2;
            final boolean on = i == this.selected;
            if (on) {
                page.band(1, row, COLUMNS - 2, c.band());
            }
            page.put(3, row, page.cut("$DATA" + i + "  " + disk.label().toUpperCase(Locale.ROOT), 42), on ? c.bright()
                    : c.ink());
            page.put(46, row, disk.sizeMb() + " MB", on ? c.bright() : c.ink());
            page.put(60, row, page.cut(disk.holds().isEmpty() ? of(EMPTY.text())
                    : disk.holds().toUpperCase(Locale.ROOT), 22), disk.holds().isEmpty() ? c.dim() : c.hot());
        }
        if (this.confirming != InstallerFlow.NO_DISK) {
            page.put(2, 28, of(GOES.text()), c.hot());
        }
        return KEYS_DISK;
    }

    private TextKey node(final Page page, final int blink, final Colours c) {
        page.put(2, 4, of(CALLED.text()), c.bright());
        page.band(2, 7, 34, c.band());
        page.put(3, 7, "\\", c.bright());
        page.typed(4, 7, NAME_COLUMNS, this.typing, c.bright(), blink / CARET_TICKS % 2 == 0);
        return KEYS_NAME;
    }

    private TextKey steps(final Page page, final int ticksDone, final Colours c) {
        page.put(2, 4, of(STEP.text()), c.dim());
        page.put(10, 4, of(WHAT.text()), c.dim());
        page.put(FIRST_CPU, 4, of(CPU.with(0)), c.dim());
        page.put(SECOND_CPU, 4, of(CPU.with(1)), c.dim());
        final List<InstallerFlow.Step> steps = this.flow.steps();
        final int at = this.flow.stepAt(ticksDone);
        for (int i = 0; i < steps.size(); i++) {
            final int row = 6 + i * 2;
            final boolean now = i == at;
            if (now) {
                page.band(1, row, COLUMNS - 2, c.band());
            }
            page.put(3, row, Integer.toString(i + 1), now ? c.bright() : c.ink());
            page.put(10, row, of(steps.get(i).label()), now ? c.bright() : i < at ? c.ink() : c.dim());
            final String state = i < at ? of(DONE.text()) : now ? this.flow.stepPermille(ticksDone) / 10 + " %" : "-";
            final int ink = i < at ? c.bright() : now ? c.hot() : c.dim();
            page.put(FIRST_CPU, row, state, ink);
            page.put(SECOND_CPU, row, state, ink);
        }
        this.halves(page, ticksDone, c);
        page.put(2, 26, of(EITHER.text()), c.bright());
        final long records = this.flow.footprintMb() * RECORDS_A_MB;
        page.put(2, 28, of(RECORD.with(String.format(Locale.ROOT, "%,d", records * this.flow.permille(ticksDone)
                / PERMILLE), String.format(Locale.ROOT, "%,d", records))), c.dim());
        return KEYS_COPY;
    }

    /* The two halves of the volume in their box, each filling at the same pace. */
    private void halves(final Page page, final int ticksDone, final Colours c) {
        page.box(1, 17, 82, 7, of(MIRRORED.text()), c.dim(), c.bright());
        final TextKey[] names = {PRIMARY, MIRROR};
        final int permille = this.flow.permille(ticksDone);
        for (int i = 0; i < names.length; i++) {
            final int row = 19 + i * 2;
            page.put(4, row, of(names[i].text()), c.ink());
            page.bar(BAR_FROM, row, BAR_WIDE, permille, c.ink(), c.trough());
            page.put(75, row, permille / 10 + " %", c.bright());
        }
    }

    private TextKey complete(final Page page, final Colours c) {
        this.halves(page, this.flow.ticksTotal(), c);
        page.put(2, 5, of(READY.text()), c.bright());
        return KEYS_DONE;
    }

    // What is done with it

    private void diskKey(final int key, final boolean go) {
        final List<InstallerFlow.Disk> disks = this.flow.disks();
        if (disks.isEmpty()) {
            return;
        }
        if (key == GLFW.GLFW_KEY_UP || key == GLFW.GLFW_KEY_DOWN) {
            this.selected = Math.floorMod(this.selected + (key == GLFW.GLFW_KEY_UP ? -1 : 1), disks.size());
            this.confirming = InstallerFlow.NO_DISK;
            this.refused = Text.EMPTY;
            return;
        }
        if (!go) {
            return;
        }
        final InstallerFlow.Disk disk = disks.get(Math.min(this.selected, disks.size() - 1));
        final InstallPlan.Plan plan = InstallPlan.erasing(this.flow, disk);
        if (!plan.ok()) {
            this.refused = InstallPlan.reason(plan.problem(), this.flow.systemName());
            return;
        }
        this.act(InstallerActionPayload.ACTION_SELECT_DISK, disk.slot());
        if (!disk.holds().isEmpty() && this.confirming != disk.slot()) {
            this.confirming = disk.slot();
            return;
        }
        if (this.confirming == disk.slot()) {
            this.act(InstallerActionPayload.ACTION_ERASE, disk.slot());
        }
        this.confirming = InstallerFlow.NO_DISK;
        this.act(InstallerActionPayload.ACTION_NEXT, 0);
    }

    private void nameKey(final int key, final int modifiers, final boolean go) {
        if (!this.typing.press(key, modifiers) && go && !this.typing.text().isBlank()) {
            this.send.accept(InstallerActionPayload.named(this.host, this.monitor, this.typing.text().trim()));
            this.act(InstallerActionPayload.ACTION_NEXT, 0);
        }
    }

    private void act(final int action, final int value) {
        this.send.accept(InstallerActionPayload.of(this.host, this.monitor, action, value));
    }

    private static String clock() {
        final Minecraft game = Minecraft.getInstance();
        final long now = game.level == null ? 0L : game.level.getDayTime();
        final long minutes = (now % DAY_TICKS * 60L / 1_000L + 360L) % 1_440L;
        return of(DAY.with(now / DAY_TICKS, String.format(Locale.ROOT, "%02d:%02d", minutes / 60L, minutes % 60L)));
    }

    private static String of(final Text words) {
        return GameText.resolve(words);
    }

    /** The screen as rows and columns, each thing put where its console put it. */
    private record Page(GuiGraphics g, Font font, int x, int y) {

        private int atX(final float column) {
            return this.x + Math.round(column * COLUMN);
        }

        private int atY(final float row) {
            return this.y + Math.round(row * ROW);
        }

        private void put(final int column, final int row, final String words, final int ink) {
            TextWall.draw(this.g, this.font, words, this.atX(column), this.atY(row) + 1, ink);
        }

        /* What is being typed, in the capitals its terminal writes everything in. */
        private void typed(final int column, final int row, final int columns, final TypedText typed, final int ink,
                           final boolean caret) {
            typed.draw(new TypedText.ILetters() {

                @Override
                public int width(final String words) {
                    return TextWall.width(Page.this.font, words.toUpperCase(Locale.ROOT));
                }

                @Override
                public void write(final String words, final int atX, final int atY, final int colour) {
                    TextWall.draw(Page.this.g, Page.this.font, words.toUpperCase(Locale.ROOT), atX, atY, colour);
                }

                @Override
                public void light(final int atX, final int atY, final int width, final int colour) {
                    Page.this.g.fill(atX, atY - 1, atX + width, atY + TextWall.ROW - 1, colour);
                }

                @Override
                public void caret(final int atX, final int atY, final int colour) {
                    TextWall.draw(Page.this.g, Page.this.font, "_", atX, atY, colour);
                }
            }, this.atX(column), this.atY(row) + 1, Math.round(columns * COLUMN), ink, caret);
        }

        private String cut(final String words, final int columns) {
            final int room = Math.round(columns * COLUMN);
            String fits = words;
            while (fits.length() > 1 && TextWall.width(this.font, fits) > room) {
                fits = fits.substring(0, fits.length() - 1);
            }
            return fits;
        }

        private void band(final int column, final int row, final int columns, final int colour) {
            this.g.fill(this.atX(column), this.atY(row), this.atX(column + columns), this.atY(row + 1), colour);
        }

        /* A frame of one line with its name set into the top of it. */
        private void box(final int column, final int row, final int columns, final int rows, final String name,
                         final int line, final int ink) {
            final int left = this.atX(column + 0.5F);
            final int right = this.atX(column + columns - 0.5F);
            final int top = this.atY(row + 0.5F);
            final int foot = this.atY(row + rows - 0.5F);
            final int from = this.atX(column + 3);
            this.g.fill(left, top, from - 3, top + 1, line);
            this.g.fill(from + TextWall.width(this.font, name) + 3, top, right, top + 1, line);
            this.g.fill(left, foot, right, foot + 1, line);
            this.g.fill(left, top, left + 1, foot, line);
            this.g.fill(right - 1, top, right, foot + 1, line);
            this.put(column + 3, row, name, ink);
        }

        private void bar(final int column, final int row, final int columns, final int permille, final int full,
                         final int trough) {
            final int left = this.atX(column);
            final int right = this.atX(column + columns);
            final int middle = left + (right - left) * permille / PERMILLE;
            // What is still to come is the light shade such a screen had: every other dot of its cells.
            for (int down = this.atY(row); down < this.atY(row + 1); down++) {
                for (int across = middle + (middle + down & 1); across < right; across += 2) {
                    this.g.fill(across, down, across + 1, down + 1, trough);
                }
            }
            this.g.fill(left, this.atY(row), middle, this.atY(row + 1), full);
        }
    }

    /**
     * Its colours: the ground, the green it writes in, the darker one of its headings and lines, the white of what
     * matters, the amber of what is under way or is lost, the ground of a row and of its keys, and a bar's trough.
     */
    private record Colours(int ground, int ink, int dim, int bright, int hot, int band, int trough) {
    }
}
