/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.gui.SettingsOutline;
import dev.jstech.computers.gui.SettingsSubject;
import dev.jstech.computers.operation.payload.DiskFilesPayload;
import dev.jstech.computers.program.SumReader;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.client.gui.component.TypedText;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.OptionalDouble;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * Quince's search, behind the glass at the right of the menu bar (computers/docs/design/quince.md): programs, pages of
 * the preferences, what lies on the desktop, and sums. On Quince OS X a field drops from the glass, with what is found
 * in rows by what each is; from the flat faces on it is a box in the middle of the screen, large, its answers under it.
 */
@TextHolder
final class QuinceSearch {

    private final DesktopState desktop;
    private final TypedText typed = new TypedText(MOST);
    private List<Hit> hits = List.of();
    private int on;
    private boolean open;
    /* Where it was last drawn: its corner, its size, and how far down the first row is. */
    private int[] box = {0, 0, 0, 0, 0};

    private static final int MOST = 60;
    private static final int MOST_PROGRAMS = 6;
    private static final int MOST_PAGES = 4;
    private static final int MOST_FILES = 5;
    private static final int ROW = 13;
    private static final int DROPPED_W = 210;
    private static final int KIND_W = 66;
    private static final int BOX_W = 280;
    private static final int BOX_HEAD = 26;
    private static final int DROPPED_HEAD = 17;
    /* How much larger than the rest the words of the box in the middle are. */
    private static final float LARGE = 1.33F;

    private static final TextKey NAME = TextKey.of("jsc.quince.search.name", "Limelight");
    private static final TextKey ASK = TextKey.of("jsc.quince.search.ask", "Limelight Search");
    private static final TextKey SUMS = TextKey.of("jsc.quince.search.sums", "Calculator");
    private static final TextKey FILES = TextKey.of("jsc.quince.search.files", "Documents");
    private static final TextKey PREFERENCES = TextKey.of("jsc.quince.search.preferences", "Preferences");
    private static final TextKey MORE = TextKey.of("jsc.quince.search.more", "Look in the Seeker...");
    private static final TextKey EQUALS = TextKey.of("jsc.quince.search.equals", "%s = %s");

    QuinceSearch(final DesktopState desktop) {
        this.desktop = desktop;
    }

    /* Something found: what it is, what it is called, its program's picture, and what opening it does. */
    private record Hit(TextKey kind, String name, ResourceLocation icon, Runnable opens) {
    }

    boolean isOpen() {
        return this.open;
    }

    void toggle() {
        final boolean now = !this.open;
        this.desktop.closeMenus();
        this.open = now;
        this.typed.clear();
        this.hits = List.of();
        this.on = 0;
    }

    void close() {
        this.open = false;
    }

    /** A letter typed while it is open; it takes every one. */
    boolean typed(final char c) {
        if (!this.open) {
            return false;
        }
        if (this.typed.type(c)) {
            this.look();
        }
        return true;
    }

    /** A key while it is open: Escape puts it away, the arrows go along what was found, Enter opens it. */
    boolean key(final int key, final int modifiers) {
        if (!this.open) {
            return false;
        }
        switch (key) {
            case GLFW.GLFW_KEY_ESCAPE -> this.close();
            case GLFW.GLFW_KEY_UP -> this.on = Math.max(0, this.on - 1);
            case GLFW.GLFW_KEY_DOWN -> this.on = Math.min(Math.max(0, this.hits.size() - 1), this.on + 1);
            case GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER -> this.open(this.on);
            default -> {
                final String before = this.typed.text();
                this.typed.press(key, modifiers);
                if (!before.equals(this.typed.text())) {
                    this.look();
                }
            }
        }
        return true;
    }

    /** A press while it is open: on something found, which opens; in the box, which stays; anywhere else, it goes. */
    void click(final double mx, final double my) {
        final boolean in = mx >= this.box[0] && mx < this.box[0] + this.box[2] && my >= this.box[1]
                && my < this.box[1] + this.box[3];
        if (!in) {
            this.close();
            return;
        }
        final int row = (int) Math.floor((my - this.box[4]) / ROW);
        if (my >= this.box[4] && row < this.hits.size()) {
            this.open(row);
        }
    }

    /** The middle of the row that says {@code name}, or null while none does; for the tests. */
    @Nullable
    int[] point(final String name) {
        for (int i = 0; i < this.hits.size(); i++) {
            if (this.hits.get(i).name().equals(name)) {
                return new int[] {this.box[0] + this.box[2] / 2, this.box[4] + i * ROW + ROW / 2};
            }
        }
        return null;
    }

    private void open(final int index) {
        if (index >= 0 && index < this.hits.size()) {
            this.close();
            this.hits.get(index).opens().run();
        }
    }

    private void look() {
        final String asked = this.typed.text().strip();
        final String words = asked.toLowerCase(Locale.ROOT);
        final List<Hit> out = new ArrayList<>();
        this.on = 0;
        if (!words.isEmpty()) {
            final OptionalDouble sum = SumReader.of(asked);
            if (sum.isPresent()) {
                out.add(new Hit(SUMS, GameText.resolve(EQUALS.with(asked, SumReader.written(sum.getAsDouble()))),
                        program("calculator"), () -> this.desktop.opener().startProgram(program("calculator")
                        .toString())));
            }
            this.desktop.launcherList().stream().filter(one -> ProgramNames.holds(one, words)).limit(MOST_PROGRAMS)
                    .forEach(one -> out.add(new Hit(QuinceShell.APPLICATIONS, one.label(), one.programId(),
                            () -> this.desktop.opener().run(one))));
            int pages = 0;
            for (final SettingsSubject subject : SettingsSubject.values()) {
                final String title = GameText.resolve(subject.title());
                if (pages < MOST_PAGES && title.toLowerCase(Locale.ROOT).contains(words) && this.has(subject)) {
                    out.add(new Hit(PREFERENCES, title, program("settings"),
                            () -> this.desktop.opener().openSettingsPage(subject)));
                    pages++;
                }
            }
            int files = 0;
            for (final DiskFilesPayload.WireFile file : this.desktop.deskFiles()) {
                final String path = file.path();
                final String leaf = path.substring(Math.max(path.lastIndexOf('/'), path.lastIndexOf('\\')) + 1);
                if (files < MOST_FILES && leaf.toLowerCase(Locale.ROOT).contains(words)) {
                    out.add(new Hit(FILES, leaf, program(file.directory() ? "files" : "editor"), file.directory()
                            ? () -> this.desktop.opener().openFolder(path)
                            : () -> this.desktop.opener().openFile(path)));
                    files++;
                }
            }
            out.add(new Hit(FILES, GameText.resolve(MORE), program("files"), () ->
                    this.desktop.opener().openSearch(asked)));
        }
        this.hits = List.copyOf(out);
    }

    /* Whether this system's preferences have that subject at all: a phone's desk is nothing of Quince's. */
    private boolean has(final SettingsSubject subject) {
        return SettingsOutline.of(this.desktop.desktopId().getPath(), this.desktop.panelStyle()).holding(subject)
                != null;
    }

    private static ResourceLocation program(final String path) {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, path);
    }

    void render(final GuiGraphics g, final QuinceLook look, final int sw, final int sh, final int mx, final int my) {
        if (look == QuinceLook.PULP) {
            this.dropped(g, look, sw, mx, my);
        } else {
            this.middle(g, look, sw, sh, mx, my);
        }
    }

    /* Quince OS X's: from under the glass, its name on the blue of what is chosen and the field beside it. */
    private void dropped(final GuiGraphics g, final QuinceLook look, final int sw, final int mx, final int my) {
        final QuinceLook.Colours c = look.colours();
        final Font font = this.desktop.textFont();
        final int x = sw - DROPPED_W - 1;
        final int y = QuinceBars.BAR_H;
        final int h = DROPPED_HEAD + (this.hits.isEmpty() ? 0 : this.hits.size() * ROW + 4);
        this.box = new int[] {x, y, DROPPED_W, h, y + DROPPED_HEAD + 2};
        g.fill(x - 1, y, x + DROPPED_W + 1, y + h + 1, c.menuEdge());
        g.fill(x, y, x + DROPPED_W, y + h, c.menu());
        g.fill(x, y, x + DROPPED_W, y + DROPPED_HEAD, c.hot());
        final String name = GameText.resolve(NAME);
        Draw.text(g, font, name, x + 6, y + 5, c.hotInk());
        final int fx = x + 12 + font.width(name);
        g.fill(fx, y + 3, x + DROPPED_W - 4, y + 14, c.menu());
        Draw.outline(g, fx, y + 3, x + DROPPED_W - 4 - fx, 11, c.menuEdge());
        this.typed.draw(g, font, fx + 3, y + 5, x + DROPPED_W - 10 - fx, c.ink(), TypedText.blinks());
        this.rows(g, font, look, mx, my, KIND_W);
    }

    /* The flat faces' and quinceOS's: one large line in the middle of the screen, what it finds under it. */
    private void middle(final GuiGraphics g, final QuinceLook look, final int sw, final int sh, final int mx,
                        final int my) {
        final QuinceLook.Colours c = look.colours();
        final Font font = this.desktop.textFont();
        final int w = Math.min(BOX_W, sw - 20);
        final int x = (sw - w) / 2;
        final int y = Math.max(QuinceBars.BAR_H + 8, sh / 5);
        final int h = BOX_HEAD + (this.hits.isEmpty() ? 0 : this.hits.size() * ROW + 6);
        this.box = new int[] {x, y, w, h, y + BOX_HEAD + 3};
        g.fill(x - 1, y - 1, x + w + 1, y + h + 1, c.menuEdge());
        g.fill(x, y, x + w, y + h, c.menu());
        Draw.outline(g, x + 9, y + 7, 9, 9, c.dim());
        g.fill(x + 17, y + 15, x + 19, y + 17, c.dim());
        g.fill(x + 19, y + 17, x + 21, y + 19, c.dim());
        g.pose().pushPose();
        g.pose().translate(x + 27F, y + 7F, 0F);
        g.pose().scale(LARGE, LARGE, 1F);
        if (this.typed.isEmpty()) {
            Draw.text(g, font, GameText.resolve(ASK), 0, 0, c.dim());
        }
        this.typed.draw(g, font, 0, 0, Math.round((w - 36) / LARGE), c.ink(), TypedText.blinks());
        g.pose().popPose();
        if (!this.hits.isEmpty()) {
            g.fill(x + 6, y + BOX_HEAD, x + w - 6, y + BOX_HEAD + 1, c.menuEdge());
        }
        this.rows(g, font, look, mx, my, 0);
    }

    /* A row for each thing found; what each is stands before it in a column {@code kinds} wide, or after it for 0. */
    private void rows(final GuiGraphics g, final Font font, final QuinceLook look, final int mx, final int my,
                      final int kinds) {
        final QuinceLook.Colours c = look.colours();
        final int x = this.box[0];
        final int w = this.box[2];
        TextKey before = null;
        for (int i = 0; i < this.hits.size(); i++) {
            final Hit hit = this.hits.get(i);
            final int y = this.box[4] + i * ROW;
            final boolean over = mx >= x && mx < x + w && my >= y && my < y + ROW;
            final boolean hot = i == this.on || over;
            if (hot) {
                g.fill(x + (kinds == 0 ? 3 : kinds), y, x + w - (kinds == 0 ? 3 : 0), y + ROW, c.hot());
            }
            final String kind = GameText.resolve(hit.kind());
            if (kinds > 0) {
                if (hit.kind() != before) {
                    Texts.small(g, font, Texts.clip(font, kind, Texts.smallFits(kinds - 6)),
                            x + kinds - 5 - Texts.smallWidth(font, kind), y + 4, c.dim());
                }
            } else {
                Texts.small(g, font, kind, x + w - 9 - Texts.smallWidth(font, kind), y + 4, hot ? c.hotInk() : c.dim());
            }
            before = hit.kind();
            final int left = x + (kinds == 0 ? 8 : kinds + 3);
            ProgramIcons.draw(g, left, y + 1, 11, 11, hit.icon(), this.desktop.icons());
            final int room = x + w - left - 18 - (kinds == 0 ? Texts.smallWidth(font, kind) + 12 : 0);
            Draw.text(g, font, Texts.clip(font, hit.name(), room), left + 15, y + 3, hot ? c.hotInk() : c.ink());
        }
    }
}
