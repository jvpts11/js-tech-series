/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.diagram.Drawing;
import dev.jstech.computers.operation.payload.NetworkNodeInfo;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.text.TextKey;
import java.util.List;

/** The first page of Visual Paradox: what can be drawn, what is there to be read, and the drawings opened last. */
final class ParadoxHome {

    private final ParadoxApp app;
    private int scroll;
    private static final int RAIL_W = 104;
    private static final int LEAST_RAIL = 400;
    private static final int CARD_H = 78;
    private static final int ROW_H = 16;
    private static final int GAP = 6;
    private static final String[] DIAMOND = {"......X......", "....XX.XX....", "..XX.....XX..", "XX.........XX",
        "..XX.....XX..", "....XX.XX....", "......X......"};
    private static final String[] TRIANGLE = {"..X..", ".X.X.", "XXXXX"};

    ParadoxHome(final ParadoxApp app) {
        this.app = app;
    }

    private enum Card {
        PRODUCTION(ParadoxTexts.PRODUCTION, ParadoxTexts.PRODUCTION_SAYS, Drawing.Kind.PLAN),
        DATABASE(ParadoxTexts.DATABASE, ParadoxTexts.DATABASE_SAYS, Drawing.Kind.TABLES),
        NETWORK(ParadoxTexts.NETWORK, ParadoxTexts.NETWORK_SAYS, Drawing.Kind.NETWORK),
        AUTOMATION(ParadoxTexts.AUTOMATION, ParadoxTexts.AUTOMATION_SAYS, Drawing.Kind.AUTOMATION),
        CLASSES(ParadoxTexts.CLASSES, ParadoxTexts.CLASSES_SAYS, Drawing.Kind.CLASSES),
        THERE(ParadoxTexts.THERE, ParadoxTexts.THERE_SAYS, null);

        private final TextKey name;
        private final TextKey says;
        private final Drawing.Kind kind;

        Card(final TextKey name, final TextKey says, final Drawing.Kind kind) {
            this.name = name;
            this.says = says;
            this.kind = kind;
        }

        int colour() {
            final ParadoxPalette.Kinds k = ParadoxPalette.kinds();
            return switch (this) {
                case PRODUCTION -> ParadoxPalette.get().step();
                case DATABASE -> k.data();
                case NETWORK -> k.network();
                case AUTOMATION -> k.when();
                case CLASSES -> k.classes();
                case THERE -> k.there();
            };
        }
    }

    /** The colour a kind of drawing goes by, and its sign. */
    static int colourOf(final Drawing.Kind kind) {
        return switch (kind) {
            case PLAN -> Card.PRODUCTION.colour();
            case TABLES -> Card.DATABASE.colour();
            case NETWORK, HALL -> Card.NETWORK.colour();
            case AUTOMATION -> Card.AUTOMATION.colour();
            case CLASSES -> Card.CLASSES.colour();
        };
    }

    static String[] signOf(final Drawing.Kind kind) {
        return switch (kind) {
            case PLAN -> ParadoxSigns.STEP;
            case TABLES -> ParadoxSigns.TABLE;
            case NETWORK, HALL -> ParadoxSigns.RACK;
            case AUTOMATION -> ParadoxSigns.IF;
            case CLASSES -> ParadoxSigns.CLASS;
        };
    }

    /** What there is to be read, each drawn in a page of its own. */
    List<ContextMenu.Item> readItems() {
        return List.of(ParadoxApp.item(ParadoxTexts.READ_NETWORK, "", true, () ->
                        ((ParadoxNetworkPage) this.app.begin(Drawing.Kind.NETWORK)).read()),
                ParadoxApp.item(ParadoxTexts.READ_HALL, "", true, () ->
                        ((ParadoxHallPage) this.app.begin(Drawing.Kind.HALL)).read()),
                ParadoxApp.item(ParadoxTexts.READ_DATABASE, "", true, () ->
                        ((ParadoxTablesPage) this.app.begin(Drawing.Kind.TABLES)).read()),
                ParadoxApp.item(ParadoxTexts.READ_PROJECT, "", true, () ->
                        ((ParadoxClassesPage) this.app.begin(Drawing.Kind.CLASSES)).read()));
    }

    void scrolled(final double delta) {
        this.scroll -= (int) Math.signum(delta);
    }

    void draw(final ParadoxPen pen, final int x, final int y, final int w, final int h) {
        final PagePen page = pen.page();
        page.fill(x, y, w, h, page.page());
        final int rail = w >= LEAST_RAIL ? RAIL_W : 0;
        if (rail > 0) {
            this.rail(pen, x, y, rail, h);
        }
        final int left = x + rail + 10;
        final int wide = w - rail - 20;
        pen.bold(PagePen.say(ParadoxTexts.WHAT), left, y + 11, page.ink(), ShellPen.WORDS);
        final float each = (wide - 2 * GAP) / 3.0F;
        int place = 0;
        for (final Card one : Card.values()) {
            this.card(pen, one, place, left + place % 3 * (each + GAP), y + 26 + place / 3 * (CARD_H + GAP), each);
            place++;
        }
        final int list = y + 26 + 2 * (CARD_H + GAP) + 6;
        pen.section(left, list, wide, PagePen.say(ParadoxTexts.LAST_OPENED), null);
        final List<ParadoxRecent.Opened> all = this.app.recent().all();
        final int rows = Math.max(0, (y + h - list - 10) / ROW_H);
        this.scroll = Math.max(0, Math.min(this.scroll, all.size() - rows));
        for (int i = 0; i < Math.min(rows, all.size()); i++) {
            this.recent(pen, all.get(i + this.scroll), i, left, list + 9 + i * ROW_H, wide);
        }
        page.scrolled(left + wide + 3, list + 9, rows * ROW_H, this.scroll, all.size(), rows, to -> this.scroll = to);
        if (all.isEmpty()) {
            pen.text(PagePen.say(ParadoxTexts.NONE_OPENED), left + 5, list + 14, page.dim(), ShellPen.SMALL);
        }
    }

    private void rail(final ParadoxPen pen, final int x, final int y, final int w, final int h) {
        final PagePen page = pen.page();
        page.fill(x, y, w, h, page.soft());
        pen.rect(x + w, y, ShellPen.THIN, h, page.line());
        pen.icon(ParadoxApp.ID, page.skin().iconSet(), x + 28, y + 14, 48);
        this.entry(pen, "home.new", ParadoxSigns.NEW, ParadoxTexts.NEW_DIAGRAM, true, x, y + 78, () -> { });
        this.entry(pen, "home.open", ParadoxSigns.STORE, ParadoxTexts.OPEN, false, x, y + 96, this.app::openPicked);
        this.entry(pen, "home.code", ParadoxSigns.CODE, ParadoxTexts.FROM_CODE, false, x, y + 114, () ->
                this.app.show(new ParadoxCodeDialog(this.app)));
    }

    private void entry(final ParadoxPen pen, final String id, final String[] sign, final TextKey name,
                       final boolean on, final int x, final int y, final Runnable pressed) {
        final PagePen page = pen.page();
        if (on || page.over(x + 6, y, 92, 16)) {
            pen.rect(x + 6, y, 92, 16, PagePen.mix(page.soft(), page.ink(), on ? 0.1 : 0.05));
        }
        pen.glyph(sign, x + 14, y + 8 - sign.length / 2.0F, page.ink());
        pen.text(pen.cut(PagePen.say(name), 68, ShellPen.SMALL), x + 27, y + 4.6F, page.ink(), ShellPen.SMALL);
        pen.spot(id, x + 6, y, 92, 16, pressed);
    }

    private void card(final ParadoxPen pen, final Card card, final int place, final float x, final float y,
                      final float w) {
        final PagePen page = pen.page();
        final int colour = card.colour();
        final boolean over = pen.over(x, y, w, CARD_H);
        pen.rect(x, y, w, CARD_H, pen.colours().paper());
        pen.frame(x, y, w, CARD_H, over || place == 0 ? colour : page.line(), over || place == 0 ? ShellPen.EDGE
                : ShellPen.THIN);
        pen.rect(x + 5, y + 5, w - 10, 38, pen.colours().foot());
        this.little(pen, card, x + w / 2 - 45, y + 7, colour);
        pen.bold(pen.cutBold(PagePen.say(card.name), w - 10, ShellPen.SMALL), x + 6, y + 48, colour, ShellPen.SMALL);
        pen.text(pen.cut(PagePen.say(card.says), w - 10, ShellPen.TINY), x + 6, y + 62, pen.colours().dim(),
                ShellPen.TINY);
        pen.spot("card." + place, x, y, w, CARD_H, () -> {
            if (card.kind != null) {
                this.app.begin(card.kind);
            } else {
                this.app.dropAt("card." + place, this.readItems());
            }
        });
    }

    /* A few strokes of what each kind draws, ninety wide and thirty-four tall. */
    private void little(final ParadoxPen pen, final Card card, final float x, final float y, final int colour) {
        final ParadoxPalette.Colours c = pen.colours();
        switch (card) {
            case PRODUCTION -> {
                final String[] things = {"item|minecraft:coal", "item|minecraft:iron_ingot",
                    "item|minecraft:iron_pickaxe"};
                for (int i = 0; i < things.length; i++) {
                    final float top = y + (i == 1 ? 4 : 14);
                    node(pen, x + 2 + i * 33, top, 20, 17, colour);
                    pen.thing(things[i], x + 6.67F + i * 33, top + 4.67F);
                }
                pen.arrow(new float[] {x + 22, y + 23, x + 28, y + 23, x + 28, y + 12, x + 32, y + 12}, c.flow(), 1.4F,
                        false);
                pen.arrow(new float[] {x + 55, y + 12, x + 61, y + 12, x + 61, y + 23, x + 65, y + 23}, c.flow(),
                        1.4F, false);
            }
            case DATABASE -> {
                final int[][] tables = {{4, 3, 3}, {35, 10, 2}, {66, 3, 3}};
                for (final int[] one : tables) {
                    node(pen, x + one[0], y + one[1], 21, 8 + one[2] * 6, colour);
                    for (int q = 0; q < one[2]; q++) {
                        pen.rect(x + one[0] + 3, y + one[1] + 6 + q * 6, 9, 1.33F, c.quiet());
                        pen.rect(x + one[0] + 14, y + one[1] + 6 + q * 6, 4, 1.33F, c.rule());
                    }
                }
                pen.path(new float[] {x + 25, y + 18, x + 35, y + 18}, c.flow(), 1, 0, 0);
                pen.path(new float[] {x + 56, y + 18, x + 66, y + 18}, c.flow(), 1, 0, 0);
            }
            case NETWORK -> {
                pen.slant(x + 45, y + 10, x + 14, y + 26, colour, 1.4F);
                pen.slant(x + 45, y + 10, x + 45, y + 26, colour, 1.4F);
                pen.slant(x + 45, y + 10, x + 76, y + 26, colour, 1.4F);
                final int[][] machines = {{37, 0, NetworkNodeInfo.KIND_MAINFRAME}, {6, 19, NetworkNodeInfo.KIND_PC},
                    {37, 19, NetworkNodeInfo.KIND_SERVER}, {68, 19, NetworkNodeInfo.KIND_CRAFTING}};
                for (final int[] one : machines) {
                    pen.rect(x + one[0] - 1, y + one[1] - 1, 18, 18, c.foot());
                    MachinePictures.draw(pen.graphics(), Math.round(x + one[0]), Math.round(y + one[1]), one[2], "",
                            pen.page().skin());
                }
            }
            case AUTOMATION -> {
                node(pen, x + 2, y + 9, 20, 15, colour);
                pen.glyph(ParadoxSigns.CLOCK, x + 9.5F, y + 15, colour);
                pen.glyph(DIAMOND, x + 34, y + 8, colour, 1.33F);
                node(pen, x + 66, y, 20, 14, colour);
                node(pen, x + 66, y + 20, 20, 14, colour);
                pen.arrow(new float[] {x + 22, y + 17, x + 31, y + 17}, c.flow(), 1.4F, false);
                pen.arrow(new float[] {x + 51, y + 15, x + 57, y + 15, x + 57, y + 8, x + 63, y + 8}, c.flow(), 1.4F,
                        false);
                pen.arrow(new float[] {x + 57, y + 15, x + 57, y + 28, x + 63, y + 28}, c.flow(), 1.4F, false);
            }
            case CLASSES -> {
                node(pen, x + 33, y, 24, 13, colour);
                node(pen, x + 10, y + 21, 24, 13, colour);
                node(pen, x + 56, y + 21, 24, 13, colour);
                pen.path(new float[] {x + 22, y + 21, x + 22, y + 17, x + 68, y + 17, x + 68, y + 21}, c.flow(), 1, 0,
                        0);
                pen.path(new float[] {x + 45, y + 17, x + 45, y + 15}, c.flow(), 1, 0, 0);
                pen.glyph(TRIANGLE, x + 42.5F, y + 13, c.flow());
            }
            case THERE -> {
                final String[][] signs = {ParadoxSigns.STORE, ParadoxSigns.RACK, ParadoxSigns.TABLE};
                for (int i = 0; i < signs.length; i++) {
                    final float at = x + 6 + i * 30;
                    pen.rect(at, y + 2, 18, 14, c.paper());
                    pen.frame(at, y + 2, 18, 14, c.quiet(), ShellPen.THIN);
                    pen.glyphMid(signs[i], at + 9, y + 9, colour);
                    pen.path(new float[] {at + 9, y + 16, at + 9, y + 21, x + 45, y + 21, x + 45, y + 25}, c.quiet(), 1,
                            0, 0);
                }
                pen.rect(x + 34, y + 25, 22, 9, c.step());
                pen.glyph(ParadoxSigns.EYE, x + 42, y + 28, c.paper());
            }
        }
    }

    private static void node(final ParadoxPen pen, final float x, final float y, final float w, final float h,
                             final int colour) {
        pen.rect(x, y, w, h, pen.colours().paper());
        pen.frame(x, y, w, h, colour, ShellPen.THIN);
        pen.rect(x, y, w, 2.67F, colour);
    }

    private void recent(final ParadoxPen pen, final ParadoxRecent.Opened one, final int place, final int x,
                        final int y, final int w) {
        final PagePen page = pen.page();
        if (page.over(x, y, w, ROW_H - 1)) {
            page.fill(x, y, w, ROW_H - 1, page.skin().listHover());
        }
        final String[] sign = signOf(one.kind());
        final String when = ParadoxRecent.when(one.day());
        pen.glyph(sign, x + 5, y + 8 - sign.length / 2.0F, colourOf(one.kind()));
        pen.text(pen.cut(one.title(), w - 34 - pen.wide(when, ShellPen.SMALL), ShellPen.SMALL), x + 20, y + 4.6F,
                page.ink(), ShellPen.SMALL);
        pen.textTo(when, x + w - 6, y + 4.6F, page.dim(), ShellPen.SMALL);
        pen.rect(x, y + 15, w, ShellPen.THIN, PagePen.mix(page.page(), page.line(), 0.6));
        pen.spot("recent." + place, x, y, w, ROW_H - 1, () -> this.app.open(one.path()));
    }
}
