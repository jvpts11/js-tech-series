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
import dev.jstech.core.client.gui.component.TypedText;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * Start as Frames 11 and Frames 12 have it, a pane that stands clear of the taskbar: a box at its head, the programs
 * kept there with every other a press away, the files opened lately, and the account with the power button along the
 * foot. Each of the two says how large it is, what colours it wears and what more there is on it. A program's name has
 * two lines under its picture, so none is cut that two lines hold.
 *
 * @param <P> what the edition is drawn with
 */
@TextHolder
abstract class PaneStart<P extends ShellPen> {

    private final DesktopState desktop;
    private final Form form;
    /* What can be pressed, as it was drawn last. */
    private final List<ShellPen.Hit> hits = new ArrayList<>();
    /** Whether every program is listed in place of those kept there. */
    private boolean every;

    static final int BOX_X = 11;
    static final int BOX_Y = 10;
    static final int BOX_H = 17;
    static final int RESULT_H = 20;
    static final int FOOT_H = 25;
    private static final int RESULT_ROWS = 9;
    private static final int LATELY = 4;
    private static final int LATELY_H = 24;
    private static final float SMALL_ICON = 16;
    /* The second line of a program's name under its first, and the least size a long word is written in. */
    private static final float NAME_STEP = 8.33F;
    private static final float LEAST_NAME = 0.7F;
    private static final float FACE = 13.33F;
    /* How far in from the pane's right the power's menu begins, for its words to stay over the pane. */
    private static final int POWER_MENU_BACK = 78;
    private static final ResourceLocation PAPER = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "editor");

    private static final TextKey ALL = TextKey.of("jsc.start_12.all_programs", "All programs");
    private static final TextKey RECOMMENDED = TextKey.of("jsc.start_12.recommended", "Recommended");
    private static final TextKey NOTHING_LATELY = TextKey.of("jsc.start_12.nothing_lately",
            "The files you open show up here.");

    PaneStart(final DesktopState desktop, final Form form) {
        this.desktop = desktop;
        this.form = form;
    }

    /** Puts it back as it comes up, on the programs kept there. */
    final void reset() {
        this.every = false;
    }

    final int width() {
        return this.form.w();
    }

    /** As tall as there is room for over a taskbar whose top is {@code tbY}. */
    final int height() {
        return Math.min(this.form.h(), this.desktop.view().height() - DesktopScreen.TASKBAR_H - 8);
    }

    final void render(final GuiGraphics g, final int tbY) {
        this.hits.clear();
        final P pen = this.pen(g, this.hits);
        final Tones c = this.tones(pen);
        final int x = this.desktop.start().left();
        final int y = this.desktop.start().top(tbY);
        final int w = this.form.w();
        final int h = this.height();
        this.pane(pen, x, y, h);
        pen.hit("ground", x, y, w, h, () -> { });
        this.box(pen, x, y);
        if (!this.desktop.start().searchText().isBlank()) {
            this.results(pen, c, x, y, h);
        } else {
            this.programs(pen, c, x, y);
            if (!this.every) {
                this.lately(pen, c, x, y + this.between(pen, x, y), y + h - FOOT_H);
            }
        }
        this.foot(pen, c, x, y + h - FOOT_H);
    }

    /** Presses what was drawn at that point; answers whether it was on the menu at all. */
    final boolean click(final int mx, final int my) {
        return ShellPen.press(this.hits, mx, my);
    }

    /** The rows of its list as {all there are, those it shows}. */
    final int[] rows() {
        if (!this.desktop.start().searchText().isBlank()) {
            return new int[] {this.found().size(), RESULT_ROWS};
        }
        return this.every ? new int[] {StartMenus.tileRows(this.byName().size(), this.form.columns()),
                this.form.everyRows()} : new int[] {this.form.keptRows(), this.form.keptRows()};
    }

    /** The middle of a program's tile, bringing out every program where it is not one of those kept there. */
    @Nullable
    final int[] reveal(final Launcher app, final int tbY) {
        final int x = this.desktop.start().left();
        final int y = this.desktop.start().top(tbY);
        if (!this.every && this.kept().contains(app)) {
            return this.tile(x, y, this.kept().indexOf(app));
        }
        final int index = this.byName().indexOf(app);
        if (index < 0) {
            return null;
        }
        this.every = true;
        this.desktop.start().turnTo(index / this.form.columns());
        return this.tile(x, y, index - this.desktop.start().firstRow(this.rows()[0], this.form.everyRows())
                * this.form.columns());
    }

    /** The middle of what goes by {@code id}, or null while it is not drawn. */
    @Nullable
    final int[] point(final String id) {
        return ShellPen.point(this.hits, id);
    }

    final DesktopState desktop() {
        return this.desktop;
    }

    /** What is found of what is typed. */
    final List<Launcher> found() {
        return this.desktop.start().filtered();
    }

    /** What is typed in its box, or {@code hint} before anything is, with the caret after it. */
    final void typed(final P pen, final int x, final int y, final String hint) {
        final TypedText typed = this.desktop.start().search();
        final Tones c = this.tones(pen);
        if (typed.isEmpty()) {
            pen.text(pen.cut(hint, this.form.w() - 56, ShellPen.SMALL), x + 31, y + 15.67F, c.dim(), ShellPen.SMALL);
        } else {
            typed.draw(pen.graphics(), pen.font(), x + 31, y + 15.67F, this.form.w() - 56, ShellPen.SMALL, c.ink(),
                    TypedText.blinks());
        }
    }

    /** What the edition is drawn with, over what can be pressed of it. */
    protected abstract P pen(GuiGraphics g, List<ShellPen.Hit> hits);

    /** The colours what the two have in common is written in. */
    protected abstract Tones tones(P pen);

    /** Its ground, with what lies under its foot. */
    protected abstract void pane(P pen, int x, int y, int h);

    /** The box at its head. */
    protected abstract void box(P pen, int x, int y);

    /** Draws what stands between the programs and the files, and says how far down the files begin. */
    protected abstract int between(P pen, int x, int y);

    /** Draws what comes after the programs found, at {@code top}; {@code none} when there were none. */
    protected abstract void after(P pen, int x, float top, boolean none);

    /** A row in hand: its pale ground and the bar down its left side. */
    protected final void picked(final P pen, final int x, final float top) {
        final Tones c = this.tones(pen);
        pen.rect(x + BOX_X, top, this.form.w() - 2 * BOX_X, RESULT_H - 1, c.pale());
        pen.rect(x + BOX_X, top, ShellPen.EDGE, RESULT_H - 1, c.link());
    }

    /* The programs kept there, or every one of them, a page of tiles with the way to the other beside its name. */
    private void programs(final P pen, final Tones c, final int x, final int y) {
        final int w = this.form.w();
        pen.bold(ShellPen.say(this.every ? ALL : DesktopTexts.PINNED), x + 12, y + 36, c.ink(), ShellPen.SMALL);
        final String other = ShellPen.say(this.every ? DesktopTexts.BACK : ALL);
        final float wide = pen.wide(other, ShellPen.SMALL);
        final float left = x + w - 12 - wide - 9;
        pen.text(other, this.every ? left + 9 : left, y + 36, c.link(), ShellPen.SMALL);
        pen.glyph(this.every ? UnixMarks.LEFT : UnixMarks.RIGHT, this.every ? left + 2 : x + w - 16, y + 36, c.link());
        pen.hit("all", left - 3, y + 33, wide + 15, 12, () -> {
            this.every = !this.every;
            this.desktop.start().searchAgain();
        });
        final List<Launcher> all = this.every ? this.byName() : this.kept();
        final int[] rows = this.rows();
        final int columns = this.form.columns();
        final int first = this.every ? this.desktop.start().firstRow(rows[0], rows[1]) * columns : 0;
        for (int i = first; i < Math.min(all.size(), first + rows[1] * columns); i++) {
            this.tile(pen, c, this.tile(x, y, i - first), all.get(i));
        }
        if (this.every) {
            this.desktop.start().drawThumb(pen.graphics(), x + w - 6, y + this.form.gridY(),
                    this.form.everyRows() * this.form.tileH(), rows[0], rows[1], c.thumb());
        }
    }

    private void tile(final P pen, final Tones c, final int[] middle, final Launcher app) {
        final float wide = this.form.tileW() - 2.5F;
        final float tall = this.form.tileH() - 2;
        final float left = middle[0] - wide / 2;
        final float top = middle[1] - this.form.tileH() / 2F;
        if (pen.over(left, top, wide, tall)) {
            pen.rect(left, top, wide, tall, c.pale());
        }
        pen.icon(app.programId(), this.desktop.icons(), middle[0] - this.form.icon() / 2, top + 3, this.form.icon());
        // Short of the tile's edges, so the names of two beside each other never touch.
        final float room = this.form.tileW() - 5;
        float at = top + this.form.icon() + 7;
        for (final String line : lines(pen, app.label(), room)) {
            final float size = nameSize(pen, line, room);
            pen.textMid(pen.cut(line, room, size), middle[0], at, c.ink(), size);
            at += NAME_STEP;
        }
        pen.hit("app." + app.programId(), left, top, wide, tall, () -> this.start(app));
    }

    /* The files opened last, two to a row, as many as fit over the foot. */
    private void lately(final P pen, final Tones c, final int x, final int y, final int end) {
        pen.bold(ShellPen.say(RECOMMENDED), x + 12, y, c.ink(), ShellPen.SMALL);
        final List<String> files = StartHabits.at(this.desktop.host()).recent();
        if (files.isEmpty()) {
            pen.text(ShellPen.say(NOTHING_LATELY), x + 13, y + 15, c.dim(), ShellPen.SMALL);
            return;
        }
        final float wide = (this.form.w() - 24) / 2F;
        for (int i = 0; i < Math.min(LATELY, files.size()); i++) {
            final String path = files.get(i);
            final float left = x + 13 + i % 2 * (wide + 2);
            final float top = y + 13 + i / 2 * LATELY_H;
            if (top + SMALL_ICON > end) {
                break;
            }
            if (pen.over(left - 3, top - 3, wide, 22)) {
                pen.rect(left - 3, top - 3, wide, 22, c.pale());
            }
            final String program = this.desktop.opener().openerOf(path);
            pen.icon(program.isEmpty() ? PAPER : ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, program),
                    this.desktop.icons(), left, top, SMALL_ICON);
            pen.text(pen.cut(path.substring(path.lastIndexOf('/') + 1), wide - 26, ShellPen.SMALL), left + 20, top + 1,
                    c.ink(), ShellPen.SMALL);
            pen.text(pen.cut(folder(path), wide - 26, ShellPen.SMALL), left + 20, top + 10, c.dim(), ShellPen.SMALL);
            pen.hit("lately." + i, left - 3, top - 3, wide, 22, () -> {
                this.desktop.start().close();
                this.desktop.opener().openFile(path);
            });
        }
    }

    /* What was typed, looked for among the programs. */
    private void results(final P pen, final Tones c, final int x, final int y, final int h) {
        final List<Launcher> found = this.found();
        final int w = this.form.w();
        pen.bold(ShellPen.say(found.isEmpty() ? DesktopTexts.NO_RESULTS : DesktopTexts.BEST_MATCH), x + 12, y + 36,
                c.ink(), ShellPen.SMALL);
        float top = y + 48;
        final int first = this.desktop.start().firstRow(found.size(), RESULT_ROWS);
        for (int i = first; i < Math.min(found.size(), first + RESULT_ROWS); i++) {
            final Launcher app = found.get(i);
            if (top + RESULT_H > y + h - FOOT_H - RESULT_H) {
                break;
            }
            if (i == 0) {
                this.picked(pen, x, top);
            } else if (pen.over(x + BOX_X, top, w - 2 * BOX_X, RESULT_H)) {
                pen.rect(x + BOX_X, top, w - 2 * BOX_X, RESULT_H - 1, c.pale());
            }
            pen.icon(app.programId(), this.desktop.icons(), x + 15, top + 1.5F, SMALL_ICON);
            final float end = x + 36 + pen.text(app.label(), x + 36, top + 6.33F, c.ink(), ShellPen.SMALL);
            pen.text(pen.cut(about(app), x + w - 16 - end - 6, ShellPen.SMALL), end + 6, top + 6.33F, c.dim(),
                    ShellPen.SMALL);
            pen.hit("app." + app.programId(), x + BOX_X, top, w - 2 * BOX_X, RESULT_H, () -> this.start(app));
            top += RESULT_H;
        }
        this.after(pen, x, top, found.isEmpty());
    }

    private void foot(final P pen, final Tones c, final int x, final int y) {
        final int w = this.form.w();
        final Minecraft game = Minecraft.getInstance();
        if (game.player != null) {
            final GuiGraphics g = pen.graphics();
            g.pose().pushPose();
            g.pose().translate(x + 13, y + 5.67F, 0);
            g.pose().scale(FACE / 8, FACE / 8, 1);
            PlayerFaceRenderer.draw(g, game.player.getSkin(), 0, 0, 8);
            g.pose().popPose();
        }
        pen.text(pen.cut(this.desktop.accountLabel(), 160, ShellPen.SMALL), x + 31, y + 10, c.ink(), ShellPen.SMALL);
        if (pen.over(x + w - 26, y + 4, 18, 18)) {
            pen.rect(x + w - 26, y + 4, 18, 18, c.pale());
        }
        pen.glyphMid(DroidixMarks.POWER, x + w - 17, y + 13, c.dim());
        pen.hit("power", x + w - 26, y + 4, 18, 18, () -> this.desktop.power().menuOver(x + w - POWER_MENU_BACK,
                y + 2, false));
    }

    private void start(final Launcher app) {
        this.desktop.start().choose(app);
        this.desktop.start().close();
    }

    /* The programs kept there: those everybody goes to that this machine has, then others of its own to fill it. */
    private List<Launcher> kept() {
        final int room = this.form.keptRows() * this.form.columns();
        final List<Launcher> all = this.desktop.launcherList();
        final Launcher tasks = this.desktop.catalogue().taskManager();
        final List<Launcher> out = new ArrayList<>();
        for (final String id : this.form.kept()) {
            if (tasks != null && tasks.programId().getPath().equals(id)) {
                out.add(tasks);
                continue;
            }
            for (final Launcher app : all) {
                if (app.programId().getPath().equals(id)) {
                    out.add(app);
                    break;
                }
            }
        }
        for (final Launcher app : all) {
            if (out.size() >= room) {
                break;
            }
            if (!out.contains(app)) {
                out.add(app);
            }
        }
        return out.subList(0, Math.min(out.size(), room));
    }

    private List<Launcher> byName() {
        return UnixShelf.byName(this.desktop.launcherList());
    }

    /* The middle of the tile at a place of the grid. */
    private int[] tile(final int x, final int y, final int place) {
        return new int[] {(int) (x + BOX_X + (place % this.form.columns() + 0.5F) * this.form.tileW()),
                y + this.form.gridY() + place / this.form.columns() * this.form.tileH() + this.form.tileH() / 2};
    }

    /** The size a program's name is written in so it keeps to {@code room}: the small one, or less for a long word. */
    static float nameSize(final ShellPen pen, final String line, final float room) {
        return Math.max(LEAST_NAME, Math.min(ShellPen.SMALL, ShellPen.SMALL * room
                / Math.max(1, pen.wide(line, ShellPen.SMALL))));
    }

    /** A program's name on one line, or on two where it has no room on one and has two words to part. */
    static List<String> lines(final ShellPen pen, final String name, final float room) {
        if (pen.wide(name, ShellPen.SMALL) <= room) {
            return List.of(name);
        }
        int at = name.lastIndexOf(' ');
        while (at > 0 && pen.wide(name.substring(0, at), ShellPen.SMALL) > room) {
            at = name.lastIndexOf(' ', at - 1);
        }
        if (at <= 0) {
            at = name.indexOf(' ');
        }
        return at <= 0 ? List.of(name) : List.of(name.substring(0, at), name.substring(at + 1));
    }

    /* The name of the folder a file is in, or of the disk at its root. */
    private static String folder(final String path) {
        final int slash = path.lastIndexOf('/');
        return slash <= 0 ? GameText.resolve(FileDialogTexts.LOCAL_DISK)
                : path.substring(path.lastIndexOf('/', slash - 1) + 1, slash);
    }

    private static String about(final Launcher app) {
        final ProgramSpec spec = OsRegistry.getProgram(app.programId());
        return spec == null ? "" : GameText.resolve(TextKey.of(spec.descriptionKey(), spec.description()));
    }

    /**
     * How large an edition's is and what it keeps.
     *
     * @param w         how wide the pane is
     * @param h         how tall it is where there is room
     * @param columns   how many programs stand in a row
     * @param tileW     how far one stands from the next
     * @param tileH     how far a row is from the next
     * @param gridY     where the first row begins, from the pane's top
     * @param keptRows  how many rows of programs are kept there
     * @param everyRows how many rows of every program it shows at once
     * @param icon      how large a program's picture is
     * @param kept      the programs kept there, by the path of their ids, those of them the machine has
     */
    record Form(int w, int h, int columns, float tileW, int tileH, int gridY, int keptRows, int everyRows, float icon,
                List<String> kept) {

        Form {
            kept = List.copyOf(kept);
        }
    }

    /** The colours of its words, of the way to somewhere, of the ground in hand and of the mark of how far it is. */
    record Tones(int ink, int dim, int link, int pale, int thumb) {
    }
}
