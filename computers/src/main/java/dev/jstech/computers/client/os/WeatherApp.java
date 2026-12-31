/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import static dev.jstech.computers.gui.layout.WeatherLayout.BAR_H;
import static dev.jstech.computers.gui.layout.WeatherLayout.BAR_W;
import static dev.jstech.computers.gui.layout.WeatherLayout.BAR_Y;
import static dev.jstech.computers.gui.layout.WeatherLayout.BUTTON_W;
import static dev.jstech.computers.gui.layout.WeatherLayout.CARD_H;
import static dev.jstech.computers.gui.layout.WeatherLayout.CARD_TEXT_X;
import static dev.jstech.computers.gui.layout.WeatherLayout.CARD_TOP;
import static dev.jstech.computers.gui.layout.WeatherLayout.CARD_W;
import static dev.jstech.computers.gui.layout.WeatherLayout.DAYS;
import static dev.jstech.computers.gui.layout.WeatherLayout.DAY_Y;
import static dev.jstech.computers.gui.layout.WeatherLayout.DESC_PITCH;
import static dev.jstech.computers.gui.layout.WeatherLayout.DESC_Y;
import static dev.jstech.computers.gui.layout.WeatherLayout.FIELD_H;
import static dev.jstech.computers.gui.layout.WeatherLayout.FIELD_W;
import static dev.jstech.computers.gui.layout.WeatherLayout.FIELD_X;
import static dev.jstech.computers.gui.layout.WeatherLayout.ICON_PIXEL;
import static dev.jstech.computers.gui.layout.WeatherLayout.NOTE_PITCH;
import static dev.jstech.computers.gui.layout.WeatherLayout.REACH_LABEL_X;
import static dev.jstech.computers.gui.layout.WeatherLayout.REACH_VALUE_X;
import static dev.jstech.computers.gui.layout.WeatherLayout.REACH_Y;
import static dev.jstech.computers.gui.layout.WeatherLayout.SAVE_X;
import static dev.jstech.computers.gui.layout.WeatherLayout.SETTINGS_FIELDS;
import static dev.jstech.computers.gui.layout.WeatherLayout.STATUS_H;
import static dev.jstech.computers.gui.layout.WeatherLayout.SURE_Y;
import static dev.jstech.computers.gui.layout.WeatherLayout.TITLE_X;
import static dev.jstech.computers.gui.layout.WeatherLayout.TITLE_Y;
import static dev.jstech.computers.gui.layout.WeatherLayout.TODAY_COLUMNS;
import static dev.jstech.computers.gui.layout.WeatherLayout.cardX;
import static dev.jstech.computers.gui.layout.WeatherLayout.fieldRow;
import static dev.jstech.computers.gui.layout.WeatherLayout.noteY;
import static dev.jstech.computers.gui.layout.WeatherLayout.reachRow;
import static dev.jstech.computers.gui.layout.WeatherLayout.row;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.gui.layout.WeatherLayout;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.SupercomputerAppPayload;
import dev.jstech.computers.operation.payload.SupercomputerAppReplyPayload;
import dev.jstech.computers.operation.payload.supercomputer.AnswerText;
import dev.jstech.computers.operation.payload.supercomputer.WeatherAnswers;
import dev.jstech.computers.supercomputer.SupercomputerTexts;
import dev.jstech.computers.weather.WeatherDays;
import dev.jstech.computers.weather.WeatherReach;
import dev.jstech.computers.weather.WeatherWords;
import dev.jstech.core.client.gui.component.Button;
import dev.jstech.core.client.gui.component.Checkbox;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Panel;
import dev.jstech.core.client.gui.component.TabStrip;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.client.gui.component.UiComponent;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.weather.cycle.Sky;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import org.jetbrains.annotations.Nullable;

/**
 * The Weather program (computers/docs/design/servers-and-racks.md): the next days' weather as its computer, or the
 * network's last WEATHER job on a supercomputer, works it out, with how sure it is of each day; today's spells and the
 * world events it sees coming; and how the network runs its forecasts.
 */
@PaletteHolder
public final class WeatherApp implements IDesktopApp, SupercomputerApps.IWindow {

    private final IHostAddress host;
    private final int window;
    private final Panel root = new Panel();
    private final TabStrip tabs;
    private final TextField machine = new TextField(32);
    private final TextField nodes = new TextField(4);
    private final TextField every = new TextField(4);
    private final Checkbox auto;
    private final Button runNow;
    private final Button save;
    private final Every refresh = new Every(REFRESH_MS);
    private final List<int[]> arrows = new ArrayList<>();
    @Nullable
    private SupercomputerAppReplyPayload reply;
    /* What the last run asked now came to: whether it was sent, and the words. */
    @Nullable
    private String[] sent;
    private boolean autoOn;
    private boolean filled;
    private int tab;
    private int page;
    private OsSkin skin = OsSkin.fallback();

    private static final long REFRESH_MS = 2000L;
    private static final int FORECAST = 0;
    private static final int TODAY = 1;
    private static final int SETTINGS = 2;
    private static final int MOST_DAYS = 10;
    private static final int TODAY_ROWS = 6;
    private static final int TICKS_PER_MINUTE = 1200;
    /* Where a card's words break when they need two lines: the last space before this letter. */
    private static final int CARD_BREAK = 12;
    /* A day sure past this is drawn green, as the forecast's good days; below it amber. */
    private static final int SURE_GREEN = 800;
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "program/weather",
            new Colours(0xFFF2B320, 0xFF9AA4B0, 0xFF59616C, 0xFF2A7FD4, 0xFFF2C40C));
    /* The skies' pictures, each '#' a pixel. */
    private static final String[] SUN = {"..#..#..#..", "...#...#...", "#...###...#", "...#####...", ".#.#####.#.",
        "...#####...", "#...###...#", "...#...#...", "..#..#..#.."};
    private static final String[] CLOUD = {"....####...", "..########.", ".##########", "###########",
        "###########", ".#########."};
    private static final String[] BOLT = {"..###", ".###.", "####.", "..##.", ".##..", "##..."};
    private static final String[] DROPS = {"#..#..#", ".......", "..#..#.", "#......"};
    /* The header row's words, as the computer writes them. */
    private static final int H_REACH = 1;
    private static final int H_BY = 2;
    private static final int H_NODES = 3;
    private static final int H_FLOPS = 4;
    private static final int H_JOB = 5;
    private static final int H_NEXT = 6;
    private static final int H_HELD = 7;
    private static final int H_AT = 8;
    private static final int H_OFFSET = 9;
    private static final int H_ON = 10;
    private static final int H_WANTED = 11;
    private static final int H_AUTO = 12;
    private static final int H_EVERY = 13;
    private static final int H_SERVER = 14;
    private static final int H_NETWORK = 15;
    private static final int H_NAMED = 16;

    public WeatherApp(final IHostAddress host) {
        this.host = host;
        this.window = SupercomputerApps.open(this);
        tabs = root.add(new TabStrip(List.of(GameText.resolve(WeatherTexts.FORECAST),
                GameText.resolve(WeatherTexts.TODAY), GameText.resolve(WeatherTexts.SETTINGS))).fitToLabels(16)
                .setOnSelect(index -> {
                    tab = index;
                    page = 0;
                }));
        root.add(machine);
        root.add(nodes);
        root.add(every);
        auto = root.add(new Checkbox(() -> GameText.resolve(WeatherTexts.AUTO), () -> autoOn,
                () -> autoOn = !autoOn));
        runNow = root.add(new Button(GameText.resolve(WeatherTexts.RUN_NOW), () -> ask(WeatherAnswers.RUN,
                machine.value().trim() + "|" + nodes.value().trim())));
        save = root.add(new Button(GameText.resolve(WeatherTexts.SAVE), () -> ask(WeatherAnswers.SETTINGS,
                String.join("|", machine.value().trim(), nodes.value().trim(), autoOn ? "1" : "0",
                        every.value().trim()))).setPrimary(true));
        ask(WeatherAnswers.OUTLOOK, "");
    }

    @Override
    public String title() {
        final String[] h = header();
        // A network nobody named goes by a number, which says nothing on a title bar.
        return h == null || !ClusterRows.yes(h, H_NAMED) ? GameText.resolve(WeatherTexts.TITLE)
                : GameText.resolve(WeatherTexts.TITLE_OF.with(ClusterRows.word(h, H_NETWORK)));
    }

    @Override
    public int defaultWidth() {
        return DesktopWindow.windowWidthFor(WeatherLayout.WIDTH);
    }

    @Override
    public int defaultHeight() {
        return DesktopWindow.windowHeightFor(WeatherLayout.HEIGHT);
    }

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
    }

    @Override
    public int window() {
        return window;
    }

    @Override
    public int app() {
        return SupercomputerAppPayload.WEATHER;
    }

    @Override
    public void accept(final SupercomputerAppReplyPayload answer) {
        this.reply = answer;
        // What a run asked now came to stays under the buttons until the next one; the forecast asked again keeps it.
        if (answer.action() == WeatherAnswers.RUN) {
            this.sent = ClusterRows.first(answer, "N");
        }
        final String[] h = header();
        if (h != null && !filled) {
            // The settings fields take the network's own once; after that they are the player's to edit.
            filled = true;
            machine.set(ClusterRows.word(h, H_ON));
            nodes.set(ClusterRows.word(h, H_WANTED));
            every.set(ClusterRows.word(h, H_EVERY));
            autoOn = ClusterRows.yes(h, H_AUTO);
        }
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mouseX, final int mouseY, final float partialTick) {
        if (!OffscreenDesktop.drawingFace() && refresh.due()) {
            ask(WeatherAnswers.OUTLOOK, "");
        }
        g.fill(x, y, x + width, y + height, skin.windowBg());
        TabbedWindowLook.tabRow(g, skin, x, y, width);
        TabbedWindowLook.placeTabs(tabs, x, y, width);
        tabs.setSelected(tab);
        arrows.clear();
        for (final UiComponent c : List.of(machine, nodes, every, auto, runNow, save)) {
            c.setVisible(false);
        }
        switch (tab) {
            case TODAY -> today(g, font, x, y, width);
            case SETTINGS -> settings(g, font, x, y, width);
            default -> forecast(g, font, x, y, width);
        }
        root.render(g, new UiContext(skin, font, mouseX, mouseY, partialTick));
        TabbedWindowLook.statusBar(g, font, skin, x, y + height - STATUS_H, width, statusLeft(), statusRight());
    }

    @Override
    public void mouseClicked(final DesktopWindow desktopWindow, final double mouseX, final double mouseY,
                             final int button) {
        if (button != 0) {
            return;
        }
        for (final int[] arrow : arrows) {
            if (mouseX >= arrow[0] && mouseX < arrow[0] + arrow[2] && mouseY >= arrow[1]
                    && mouseY < arrow[1] + arrow[2]) {
                page = Math.max(0, page + arrow[3]);
                return;
            }
        }
        root.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean charTyped(final char c) {
        return root.charTyped(c);
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        return root.keyPressed(key, scanCode, modifiers);
    }

    @Override
    public boolean takesTyping() {
        return IDesktopApp.typingIn(root);
    }

    @Override
    public void shares(final SharedFields fields) {
        // The tab goes first: picking one starts it from its first page.
        fields.component("tab", this.tabs)
                .number("sheet", () -> this.page, told -> this.page = Math.max(0, told))
                .on("filled", () -> this.filled, told -> this.filled = told)
                .on("auto", () -> this.autoOn, told -> this.autoOn = told)
                .panel("page", this.root);
    }

    @Override
    public void onClosed() {
        SupercomputerApps.close(this);
    }

    /** The tab shown: 0 the forecast, 1 today, 2 the settings. */
    public int tab() {
        return tab;
    }

    /** The middle of tab {@code index}, for a test. */
    public int[] tabPoint(final int index) {
        return tabs.tabCenter(index);
    }

    /** The days the forecast reaches into, as the cards show them, for a test. */
    public List<WeatherDays.Day> days() {
        final String[] h = header();
        if (h == null) {
            return List.of();
        }
        final List<WeatherDays.Spell> spells = new ArrayList<>();
        for (final String[] s : ClusterRows.of(reply, "S")) {
            spells.add(new WeatherDays.Spell(ClusterRows.number(s, 1), ClusterRows.number(s, 2),
                    sky(ClusterRows.word(s, 3)), ClusterRows.number(s, 4)));
        }
        return WeatherDays.of(spells, now(h), ClusterRows.number(h, H_REACH), MOST_DAYS);
    }

    private void ask(final int action, final String arg) {
        SupercomputerApps.ask(host, window, SupercomputerAppPayload.WEATHER, action, arg);
    }

    /* The next days as cards, the how-far table and the notes. */
    private void forecast(final GuiGraphics g, final Font font, final int x, final int y, final int width) {
        final String[] h = header();
        if (h == null) {
            Draw.text(g, font, GameText.resolve(WeatherTexts.ASKING), x + TITLE_X, y + TITLE_Y, skin.dim());
            return;
        }
        final int reach = ClusterRows.number(h, H_REACH);
        final List<WeatherDays.Day> days = days();
        final int hours = reach / WeatherReach.HOUR;
        final String title = hours <= 1 ? GameText.resolve(WeatherTexts.NEXT_HOUR)
                : reach < WeatherDays.DAY ? GameText.resolve(WeatherTexts.NEXT_HOURS.with(hours))
                : days.size() <= 1 ? GameText.resolve(WeatherTexts.NEXT_DAY)
                : GameText.resolve(WeatherTexts.NEXT_DAYS.with(Math.min(DAYS, days.size() - page * DAYS)));
        TabbedWindowLook.heading(g, font, title, x + TITLE_X, y + TITLE_Y, skin.text());
        if (days.size() > DAYS) {
            pages(g, font, x, y, width, days.size());
        }
        final int first = Math.min(page * DAYS, Math.max(0, days.size() - 1));
        for (int i = 0; i < DAYS && first + i < days.size(); i++) {
            card(g, font, x + cardX(i), y + CARD_TOP, days.get(first + i));
        }
        final int notes = y + noteY(reachTable(g, font, x, y, h));
        int note = 0;
        if (ClusterRows.yes(h, H_HELD)) {
            Draw.text(g, font, GameText.resolve(WeatherTexts.HELD), x + TITLE_X, notes, skin.dim());
            note++;
        }
        for (final WeatherDays.Day day : days) {
            if (day.sky() == Sky.THUNDER && note == 0) {
                Draw.text(g, font, GameText.resolve(WeatherTexts.THUNDER_NOTE.with(day.number())), x + TITLE_X,
                        notes, skin.dim());
                note++;
            }
        }
        Draw.text(g, font, GameText.resolve(WeatherTexts.SITE_NOTE), x + TITLE_X, notes + note * NOTE_PITCH,
                skin.dim());
    }

    /* The little arrows that turn to the days past the first five. */
    private void pages(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                       final int count) {
        final int size = 9;
        final int right = x + width - TITLE_X;
        final int top = y + TITLE_Y + 1;
        if ((page + 1) * DAYS < count) {
            Draw.text(g, font, ">", right - size + 2, top, skin.text());
            arrows.add(new int[] {right - size, top - 1, size, 1});
        }
        if (page > 0) {
            Draw.text(g, font, "<", right - 2 * size, top, skin.text());
            arrows.add(new int[] {right - 2 * size - 2, top - 1, size, -1});
        }
    }

    /* One day's card: its number, its sky's picture, what the sky does, and how sure, in words and a bar. */
    private void card(final GuiGraphics g, final Font font, final int cx, final int cy, final WeatherDays.Day day) {
        final Tones c = Tones.of(skin);
        g.fill(cx, cy, cx + CARD_W, cy + CARD_H, c.ground());
        g.renderOutline(cx, cy, CARD_W, CARD_H, c.line());
        Draw.text(g, font, GameText.resolve(WeatherTexts.DAY.with(day.number())), cx + CARD_TEXT_X, cy + DAY_Y,
                skin.text());
        picture(g, cx, cy, day.sky());
        final List<String> lines = cardLines(font, describe(day), CARD_W - 2 * CARD_TEXT_X);
        for (int i = 0; i < lines.size() && i < 2; i++) {
            Draw.text(g, font, lines.get(i), cx + CARD_TEXT_X, cy + DESC_Y + i * DESC_PITCH, skin.text());
        }
        Draw.text(g, font, GameText.resolve(WeatherTexts.SURE.with(day.sure() / 10)), cx + CARD_TEXT_X, cy + SURE_Y,
                skin.dim());
        final int bx = cx + CARD_TEXT_X;
        final int by = cy + BAR_Y;
        g.fill(bx, by, bx + BAR_W, by + BAR_H, c.track());
        g.renderOutline(bx, by, BAR_W, BAR_H, c.line());
        g.fill(bx + 1, by + 1, bx + 1 + (BAR_W - 2) * Math.min(1000, day.sure()) / 1000, by + BAR_H - 1,
                day.sure() > SURE_GREEN ? c.good() : c.warn());
    }

    /* The sky's picture in a card: the sun, or a cloud with rain or a bolt under it. */
    private static void picture(final GuiGraphics g, final int cx, final int cy, final Sky sky) {
        final Colours c = PALETTE.get();
        switch (sky) {
            case CLEAR -> pixels(g, SUN, cx + WeatherLayout.SUN[0], cy + WeatherLayout.SUN[1], c.sun());
            case RAIN -> {
                pixels(g, CLOUD, cx + WeatherLayout.CLOUD[0], cy + WeatherLayout.CLOUD[1], c.cloud());
                pixels(g, DROPS, cx + WeatherLayout.DROPS[0], cy + WeatherLayout.DROPS[1], c.drops());
            }
            case THUNDER -> {
                pixels(g, CLOUD, cx + WeatherLayout.CLOUD[0], cy + WeatherLayout.CLOUD[1], c.storm());
                pixels(g, BOLT, cx + WeatherLayout.BOLT[0], cy + WeatherLayout.BOLT[1], c.bolt());
            }
        }
    }

    private static void pixels(final GuiGraphics g, final String[] rows, final int x, final int y, final int color) {
        for (int r = 0; r < rows.length; r++) {
            for (int k = 0; k < rows[r].length(); k++) {
                if (rows[r].charAt(k) == '#') {
                    final int px = x + k * ICON_PIXEL;
                    final int py = y + r * ICON_PIXEL;
                    g.fill(px, py, px + ICON_PIXEL, py + ICON_PIXEL, color);
                }
            }
        }
    }

    /*
     * How far the forecast sees on each computer, the row of what worked this one out marked "as here"; how many rows.
     * A run on another number of nodes than the table's gets a row of its own, among them by how many it took.
     */
    private int reachTable(final GuiGraphics g, final Font font, final int x, final int y, final String[] h) {
        Draw.text(g, font, GameText.resolve(WeatherTexts.REACH_TITLE), x + TITLE_X, y + REACH_Y, skin.text());
        final List<Text> labels = new ArrayList<>(List.of(WeatherTexts.ON_ALONE.text(), WeatherTexts.ON_SERVER.text(),
                WeatherTexts.ON_NODES.with(WeatherReach.FEW), WeatherTexts.ON_MOST.with(WeatherReach.MANY)));
        final List<Integer> reaches = new ArrayList<>(List.of(WeatherReach.ALONE, WeatherReach.SERVER,
                WeatherReach.EIGHT_NODES, WeatherReach.FORTY_EIGHT_NODES));
        final String by = ClusterRows.word(h, H_BY);
        final int on = ClusterRows.number(h, H_NODES);
        final int here;
        if (by.isEmpty()) {
            here = ClusterRows.yes(h, H_SERVER) ? 1 : 0;
        } else if (on == WeatherReach.FEW || on >= WeatherReach.MANY) {
            here = on == WeatherReach.FEW ? 2 : 3;
        } else {
            here = on < WeatherReach.FEW ? 2 : 3;
            labels.add(here, on == 1 ? WeatherTexts.ON_OWN_NODE.with(by) : WeatherTexts.ON_OWN_NODES.with(by, on));
            reaches.add(here, WeatherReach.ofNodes(on));
        }
        for (int i = 0; i < labels.size(); i++) {
            final String ahead = ahead(reaches.get(i));
            Draw.text(g, font, Texts.clip(font, GameText.resolve(labels.get(i)), REACH_VALUE_X - REACH_LABEL_X - 6),
                    x + REACH_LABEL_X, y + reachRow(i), skin.dim());
            Draw.text(g, font, i == here ? GameText.resolve(WeatherTexts.AS_HERE.with(ahead)) : ahead,
                    x + REACH_VALUE_X, y + reachRow(i), skin.text());
        }
        return labels.size();
    }

    /* Today's spells, from now to the next morning, and the world events the forecast sees. */
    private void today(final GuiGraphics g, final Font font, final int x, final int y, final int width) {
        final String[] h = header();
        TabbedWindowLook.heading(g, font, GameText.resolve(WeatherTexts.TODAY_TITLE), x + TITLE_X, y + TITLE_Y,
                skin.text());
        if (h == null) {
            return;
        }
        final TextKey[] heads = {WeatherTexts.FROM, WeatherTexts.TO, WeatherTexts.SKY, WeatherTexts.SURE_COLUMN};
        for (int i = 0; i < heads.length; i++) {
            Draw.text(g, font, GameText.resolve(heads[i]), x + TODAY_COLUMNS[i], y + row(0), skin.dim());
        }
        final long now = now(h);
        final int untilMorning = (int) (WeatherDays.DAY - Math.floorMod(now, WeatherDays.DAY));
        int shown = 0;
        for (final String[] s : ClusterRows.of(reply, "S")) {
            final int from = ClusterRows.number(s, 1);
            if (from >= untilMorning || shown >= TODAY_ROWS) {
                continue;
            }
            final int to = Math.min(ClusterRows.number(s, 2), ClusterRows.number(h, H_REACH));
            final int rowY = y + row(1 + shown);
            Draw.text(g, font, clock(now + from), x + TODAY_COLUMNS[0], rowY, skin.text());
            Draw.text(g, font, clock(now + to), x + TODAY_COLUMNS[1], rowY, skin.text());
            Draw.text(g, font, GameText.resolve(skyWord(sky(ClusterRows.word(s, 3)))), x + TODAY_COLUMNS[2], rowY,
                    skin.text());
            Draw.text(g, font, GameText.resolve(WeatherTexts.PERCENT.with(ClusterRows.number(s, 4) / 10)),
                    x + TODAY_COLUMNS[3], rowY, skin.text());
            shown++;
        }
        final int events = y + row(2 + TODAY_ROWS);
        Draw.text(g, font, GameText.resolve(WeatherTexts.EVENTS), x + TITLE_X, events, skin.text());
        final List<String[]> list = ClusterRows.of(reply, "E");
        if (list.isEmpty()) {
            Draw.text(g, font, GameText.resolve(WeatherTexts.NO_EVENTS), x + TITLE_X, events + NOTE_PITCH,
                    skin.dim());
        }
        final long offset = ClusterRows.longNumber(h, H_OFFSET);
        for (int i = 0; i < list.size() && i < 3; i++) {
            final String[] e = list.get(i);
            final long starts = ClusterRows.longNumber(e, 2) + offset;
            final long ends = ClusterRows.longNumber(e, 3) + offset;
            final String line = GameText.resolve(WeatherTexts.EVENT_LINE.with(AnswerText.read(ClusterRows.word(e, 4)),
                    Math.floorDiv(starts, WeatherDays.DAY) + 1, clock(starts), Math.floorDiv(ends, WeatherDays.DAY) + 1,
                    clock(ends)));
            Draw.text(g, font, Texts.clip(font, line, width - 2 * TITLE_X), x + TITLE_X, events + (i + 1) * NOTE_PITCH,
                    skin.dim());
        }
    }

    /* How the network runs its forecasts: on which supercomputer, with how many nodes, on its own how often. */
    private void settings(final GuiGraphics g, final Font font, final int x, final int y, final int width) {
        TabbedWindowLook.heading(g, font, GameText.resolve(WeatherTexts.SETTINGS_TITLE), x + TITLE_X, y + TITLE_Y,
                skin.text());
        final String[] h = header();
        if (h == null) {
            return;
        }
        if (ClusterRows.word(h, H_NETWORK).isEmpty()) {
            Draw.text(g, font, GameText.resolve(WeatherTexts.NO_NETWORK), x + TITLE_X, y + row(0), skin.dim());
            return;
        }
        final TextKey[] labels = {WeatherTexts.ON_MACHINE, WeatherTexts.NODES, WeatherTexts.EVERY};
        final TextField[] fields = {machine, nodes, every};
        for (int i = 0; i < SETTINGS_FIELDS; i++) {
            final int rowY = y + fieldRow(i);
            Draw.text(g, font, GameText.resolve(labels[i]), x + TITLE_X, rowY + 4, skin.dim());
            fields[i].setVisible(true);
            fields[i].setBounds(x + FIELD_X, rowY, FIELD_W, FIELD_H);
        }
        auto.setVisible(true);
        auto.setBounds(x + FIELD_X, y + fieldRow(SETTINGS_FIELDS), FIELD_W, FIELD_H);
        final int buttons = y + fieldRow(SETTINGS_FIELDS + 1);
        runNow.setVisible(true);
        runNow.setBounds(x + FIELD_X, buttons, BUTTON_W, FIELD_H);
        save.setVisible(true);
        save.setBounds(x + SAVE_X, buttons, BUTTON_W, FIELD_H);
        final int wide = width - 2 * TITLE_X;
        if (sent != null) {
            wrapped(g, font, GameText.resolve(AnswerText.read(ClusterRows.word(sent, 2))), x + TITLE_X,
                    y + fieldRow(SETTINGS_FIELDS + 2), wide,
                    ClusterRows.yes(sent, 1) ? Tones.of(skin).good() : Tones.of(skin).warn());
        }
        wrapped(g, font, GameText.resolve(WeatherTexts.SETTINGS_NOTE), x + TITLE_X,
                y + fieldRow(SETTINGS_FIELDS + 4), wide, skin.dim());
    }

    private String statusLeft() {
        final String[] h = header();
        if (h == null) {
            return GameText.resolve(WeatherTexts.ASKING);
        }
        final String by = ClusterRows.word(h, H_BY);
        if (!by.isEmpty()) {
            return GameText.resolve(WeatherTexts.COMPUTED_ON.with(by, ClusterRows.word(h, H_JOB),
                    ClusterRows.word(h, H_NODES),
                    GameText.resolve(SupercomputerTexts.speed(ClusterRows.decimal(h, H_FLOPS)))));
        }
        return GameText.resolve(ClusterRows.yes(h, H_SERVER) ? WeatherTexts.COMPUTED_SERVER
                : WeatherTexts.COMPUTED_ALONE);
    }

    private String statusRight() {
        final String[] h = header();
        if (h == null) {
            return "";
        }
        final int next = ClusterRows.number(h, H_NEXT);
        return next < 0 ? GameText.resolve(WeatherTexts.WHEN_ASKED)
                : GameText.resolve(WeatherTexts.NEXT_RUN.with((next + TICKS_PER_MINUTE - 1) / TICKS_PER_MINUTE));
    }

    /* The answer's first row: what the forecast is and how it was made. */
    @Nullable
    private String[] header() {
        return reply == null || reply.rows().isEmpty() ? null : reply.cells(0);
    }

    /* The day time at the forecast's moment. */
    private static long now(final String[] h) {
        return ClusterRows.longNumber(h, H_AT) + ClusterRows.longNumber(h, H_OFFSET);
    }

    /* What the sky does on a day, as its card says it. */
    private static String describe(final WeatherDays.Day day) {
        return GameText.resolve(WeatherWords.describe(day));
    }

    /*
     * A card's words in at most two lines: one when they fit; else broken at the last space in the first dozen
     * letters, so the sky and its first time read together ("Rain 09:00" / "to 16:40"); a longer word wrapped.
     */
    private static List<String> cardLines(final Font font, final String text, final int width) {
        if (font.width(text) <= width) {
            return List.of(text);
        }
        final int cut = text.lastIndexOf(' ', CARD_BREAK);
        if (cut > 0 && font.width(text.substring(0, cut)) <= width && font.width(text.substring(cut + 1)) <= width) {
            return List.of(text.substring(0, cut), text.substring(cut + 1));
        }
        final List<String> out = new ArrayList<>();
        for (final FormattedCharSequence line : font.split(Component.literal(text), width)) {
            final StringBuilder words = new StringBuilder();
            line.accept((index, style, codePoint) -> {
                words.appendCodePoint(codePoint);
                return true;
            });
            out.add(words.toString());
        }
        return out;
    }

    /* How far a reach of {@code ticks} sees, in hours or days. */
    private static String ahead(final int ticks) {
        if (ticks < WeatherDays.DAY) {
            return GameText.resolve(WeatherTexts.HOURS_AHEAD.with(ticks / WeatherReach.HOUR));
        }
        final int days = ticks / WeatherDays.DAY;
        return GameText.resolve(days == 1 ? WeatherTexts.ONE_DAY_AHEAD.text() : WeatherTexts.DAYS_AHEAD.with(days));
    }

    private static String clock(final long dayTime) {
        return WeatherWords.clock(WeatherDays.clockMinutes(dayTime));
    }

    private static Sky sky(final String name) {
        for (final Sky sky : Sky.values()) {
            if (sky.name().equals(name)) {
                return sky;
            }
        }
        return Sky.CLEAR;
    }

    private static TextKey skyWord(final Sky sky) {
        return switch (sky) {
            case CLEAR -> WeatherTexts.SKY_CLEAR;
            case RAIN -> WeatherTexts.SKY_RAIN;
            case THUNDER -> WeatherTexts.SKY_THUNDER;
        };
    }

    /* {@code words} on as many lines as {@code width} breaks them into. */
    private static void wrapped(final GuiGraphics g, final Font font, final String words, final int x, final int y,
                                final int width, final int color) {
        int lineY = y;
        for (final FormattedCharSequence line : font.split(Component.literal(words), width)) {
            Draw.text(g, font, line, x, lineY, color);
            lineY += NOTE_PITCH;
        }
    }

    /* The program's own colours: the skies' pictures. */
    private record Colours(int sun, int cloud, int storm, int drops, int bolt) {
    }
}
