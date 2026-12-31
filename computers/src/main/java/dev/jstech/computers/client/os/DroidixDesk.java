/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.gui.DroidixStyle;
import dev.jstech.computers.operation.payload.desktop.DeskGlancePayload;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.time.GameCalendar;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.Nullable;

/**
 * What stands on Droidix's desk under every window: the hour written large with the day under it, and flat cards, each
 * in a tone of its own, with the weather, the network, what is being crafted and, for whoever puts it there, the
 * hottest machine. Each may be dragged elsewhere, or taken off with the right button, and the machine keeps where it
 * was left.
 */
final class DroidixDesk {

    private final DesktopState desktop;
    /** The widget held, where it was taken by, and where it is now. */
    @Nullable
    private DroidixStyle.Kind held;
    private double takenX;
    private double takenY;
    private int heldX;
    private int heldY;
    private boolean moved;

    private static final int CLOCK_W = 130;
    private static final int CLOCK_H = 48;
    private static final int CARD_W = 88;
    private static final int CARD_H = 60;
    private static final int LONG_W = 182;
    private static final int LONG_H = 58;
    private static final int SIDE = 8;
    private static final float HOUR = 4.0F;
    private static final float NUMBER = 2.0F;
    /* How far the groove under a card's meter goes from its ground to its ink, and the share of a card with none. */
    private static final double GROOVE = 0.22;
    private static final double UNMETERED = -1.0;
    private static final List<TextKey> WEEKDAYS = List.of(DroidixTexts.MONDAY, DroidixTexts.TUESDAY,
            DroidixTexts.WEDNESDAY, DroidixTexts.THURSDAY, DroidixTexts.FRIDAY, DroidixTexts.SATURDAY,
            DroidixTexts.SUNDAY);
    /* Where the hottest machine's card goes, which no desk starts with: under the others. */
    private static final DroidixStyle.Widget HEAT = new DroidixStyle.Widget(DroidixStyle.Kind.HEAT, 214, 92);

    DroidixDesk(final DesktopState desktop) {
        this.desktop = desktop;
    }

    /** The day of the world's week that is, by its name. */
    static TextKey weekday(final long dayTime) {
        return WEEKDAYS.get(Math.floorMod(GameCalendar.dayOfWeek(dayTime), WEEKDAYS.size()));
    }

    /** A time of the world's day as a clock with no choice to make shows it. */
    static String clock(final long dayTime) {
        return String.format(Locale.ROOT, "%02d:%02d", GameCalendar.hourOf(dayTime), GameCalendar.minuteOf(dayTime));
    }

    void render(final GuiGraphics g, final int mouseX, final int mouseY) {
        final DroidixPen pen = new DroidixPen(g, this.desktop.textFont(), null, mouseX, mouseY);
        final DeskGlancePayload glance = DeskGlance.at(this.desktop);
        for (final DroidixStyle.Widget widget : this.desktop.prefs().droidixStyle().widgets()) {
            final boolean inHand = widget.kind() == this.held;
            final int x = inHand ? this.heldX : this.xOf(widget);
            final int y = inHand ? this.heldY : this.yOf(widget);
            switch (widget.kind()) {
                case CLOCK -> this.clock(pen, x, y);
                case WEATHER -> this.weather(pen, x, y, glance.sky());
                case NETWORK -> this.network(pen, x, y, glance.network());
                case CRAFT -> this.craft(pen, x, y, glance);
                case HEAT -> this.heat(pen, x, y, glance);
            }
            if (inHand && this.moved) {
                pen.frame(x - 3, y - 3, wide(widget.kind()) + 6, tall(widget.kind()) + 6, pen.colours().accent(),
                        DroidixPen.LINE);
            }
        }
    }

    /** A press on the bare desk: a widget under it is taken with the left button, or asks what to do with the right. */
    boolean pressed(final double mx, final double my, final int button) {
        final DroidixStyle.Widget widget = this.at(mx, my);
        if (widget == null) {
            return false;
        }
        if (button == 1) {
            final DroidixStyle.Kind kind = widget.kind();
            this.desktop.deskMenu().open(List.of(new ContextMenu.Item(GameText.resolve(DroidixTexts.TAKE_OFF), true,
                    () -> this.keep(this.style().withoutWidget(kind)))), (int) mx, (int) my);
            return true;
        }
        this.held = widget.kind();
        this.heldX = this.xOf(widget);
        this.heldY = this.yOf(widget);
        this.takenX = mx - this.heldX;
        this.takenY = my - this.heldY;
        this.moved = false;
        return true;
    }

    /** The pointer moved with a widget in hand; answers whether one was. */
    boolean dragged(final double mx, final double my) {
        if (this.held == null) {
            return false;
        }
        final int x = (int) Math.round(mx - this.takenX);
        final int y = (int) Math.round(my - this.takenY);
        this.moved |= Math.abs(x - this.heldX) + Math.abs(y - this.heldY) > 1;
        this.heldX = Math.max(0, Math.min(this.desktop.view().width() - wide(this.held), x));
        this.heldY = Math.max(this.desktop.view().workAreaTop(), Math.min(this.desktop.view().workAreaBottom()
                - tall(this.held), y));
        return true;
    }

    /** The button let go: the widget stays where it was put. */
    void released() {
        if (this.held != null && this.moved) {
            this.keep(this.style().withWidget(this.held, this.heldX, this.heldY));
        }
        this.held = null;
        this.moved = false;
    }

    /** The widgets off the desk, each as an entry of the desk's menu that puts it where it first stood. */
    List<ContextMenu.Item> missing() {
        final List<ContextMenu.Item> out = new ArrayList<>();
        final List<DroidixStyle.Widget> all = new ArrayList<>(DroidixStyle.STARTING);
        all.add(HEAT);
        for (final DroidixStyle.Widget widget : all) {
            if (this.style().widget(widget.kind()) == null) {
                out.add(new ContextMenu.Item(GameText.resolve(nameOf(widget.kind())), true, () ->
                        this.keep(this.style().withWidget(widget.kind(), widget.x(), widget.y()))));
            }
        }
        return out;
    }

    /** What a widget is called where one is chosen. */
    static TextKey nameOf(final DroidixStyle.Kind kind) {
        return switch (kind) {
            case CLOCK -> DroidixTexts.PUT_CLOCK;
            case WEATHER -> DroidixTexts.WEATHER;
            case NETWORK -> DroidixTexts.PUT_NETWORK;
            case CRAFT -> DroidixTexts.PUT_CRAFT;
            case HEAT -> DroidixTexts.PUT_HEAT;
        };
    }

    /** The weather, and until when where it changes before a day is out. */
    static Text weather(final DeskGlancePayload.Sky sky, final long now) {
        final boolean known = sky.changesAt() > now && sky.changesAt() - now < GameCalendar.DAY_TICKS;
        final String until = known ? clock(sky.changesAt()) : "";
        return switch (sky.kind()) {
            case DeskGlancePayload.Sky.RAIN -> known ? DroidixTexts.RAIN_UNTIL.with(until) : DroidixTexts.RAIN.text();
            case DeskGlancePayload.Sky.STORM -> known ? DroidixTexts.STORM_UNTIL.with(until)
                    : DroidixTexts.STORM.text();
            default -> known ? DroidixTexts.CLEAR_UNTIL.with(until) : DroidixTexts.CLEAR.text();
        };
    }

    private DroidixStyle style() {
        return this.desktop.prefs().droidixStyle();
    }

    private void keep(final DroidixStyle style) {
        this.desktop.prefs().keepDroidixStyle(style);
    }

    @Nullable
    private DroidixStyle.Widget at(final double mx, final double my) {
        final List<DroidixStyle.Widget> all = this.style().widgets();
        for (int i = all.size() - 1; i >= 0; i--) {
            final DroidixStyle.Widget one = all.get(i);
            final int x = this.xOf(one);
            final int y = this.yOf(one);
            if (mx >= x && mx < x + wide(one.kind()) && my >= y && my < y + tall(one.kind())) {
                return one;
            }
        }
        return null;
    }

    /* Where a widget stands on this glass: where it was left, or as near as a smaller one has room for. */
    private int xOf(final DroidixStyle.Widget widget) {
        return Math.max(0, Math.min(this.desktop.view().width() - wide(widget.kind()), widget.x()));
    }

    private int yOf(final DroidixStyle.Widget widget) {
        return Math.max(this.desktop.view().workAreaTop(), Math.min(this.desktop.view().workAreaBottom()
                - tall(widget.kind()), widget.y()));
    }

    private void clock(final DroidixPen pen, final int x, final int y) {
        final long now = dayTime();
        final int ink = pen.colours().bar();
        pen.text(this.desktop.prefs().clockText(), x, y, ink, HOUR);
        pen.text(DroidixPen.say(DroidixTexts.WEEKDAY.with(weekday(now).text(), GameCalendar.day(now))), x + 1,
                y + 38, ink, DroidixPen.WORDS);
    }

    private void weather(final DroidixPen pen, final int x, final int y, final DeskGlancePayload.Sky sky) {
        final DroidixInk.Colours c = pen.colours();
        card(pen, x, y, new Card(DroidixStyle.Kind.WEATHER, DroidixPen.say(DroidixTexts.DEGREES.with(sky.celsius())),
                DroidixPen.say(weather(sky, dayTime())), UNMETERED, c.sky(), c.onSky()));
    }

    private void network(final DroidixPen pen, final int x, final int y, final DeskGlancePayload.Network network) {
        final DroidixInk.Colours c = pen.colours();
        final boolean none = network.total() == 0;
        card(pen, x, y, new Card(DroidixStyle.Kind.NETWORK, none ? "-" : network.up() + "/" + network.total(),
                DroidixPen.say(none ? DroidixTexts.NO_NETWORK.text() : network.down().isEmpty()
                        ? DroidixTexts.ALL_UP.text() : DroidixTexts.IS_DOWN.with(network.down())), UNMETERED,
                c.chosen(), c.onChosen()));
    }

    /* The crafting's card is as wide as two, with how far it has got along its foot. */
    private void craft(final DroidixPen pen, final int x, final int y, final DeskGlancePayload glance) {
        final DroidixInk.Colours c = pen.colours();
        if (glance.craft().isEmpty()) {
            card(pen, x, y, new Card(DroidixStyle.Kind.CRAFT, "0", DroidixPen.say(DroidixTexts.NO_CRAFT), 0.0,
                    c.clay(), c.onClay()));
            return;
        }
        final DeskGlancePayload.Craft craft = glance.craft().get();
        final String made = craft.made() + " " + craft.item().stack(1).getHoverName().getString()
                .toLowerCase(Locale.ROOT);
        card(pen, x, y, new Card(DroidixStyle.Kind.CRAFT, made, DroidixPen.say(craft.doneAt()
                == DeskGlancePayload.UNKNOWN ? DroidixTexts.OF_STARTING.with(craft.total())
                : DroidixTexts.OF_DONE_AT.with(craft.total(), clock(craft.doneAt()))),
                craft.made() / (double) craft.total(), c.clay(), c.onClay()));
    }

    private void heat(final DroidixPen pen, final int x, final int y, final DeskGlancePayload glance) {
        final DroidixInk.Colours c = pen.colours();
        final DeskGlancePayload.Heat heat = glance.heat().orElse(null);
        card(pen, x, y, new Card(DroidixStyle.Kind.HEAT, heat == null ? "-"
                : DroidixPen.say(DroidixTexts.DEGREES.with(heat.celsius())),
                heat == null ? DroidixPen.say(DroidixTexts.NO_HEAT) : heat.machine(), UNMETERED, c.clay(),
                c.onClay()));
    }

    /* A flat card: what it is about, what it says written large, and a line under it. */
    private static void card(final DroidixPen pen, final int x, final int y, final Card card) {
        final int w = wide(card.kind());
        final int h = tall(card.kind());
        final float room = w - 2 * SIDE;
        final boolean metered = card.share() >= 0;
        pen.rect(x, y, w, h, card.ground());
        pen.text(pen.cut(DroidixPen.say(nameOf(card.kind())), room, DroidixPen.SMALL), x + SIDE, y + 7, card.ink(),
                DroidixPen.SMALL);
        pen.text(pen.cut(card.says(), room, NUMBER), x + SIDE, y + 18, card.ink(), NUMBER);
        final float size = pen.wide(card.under(), DroidixPen.SMALL) <= room ? DroidixPen.SMALL : DroidixPen.TINY;
        pen.text(pen.cut(card.under(), room, size), x + SIDE, y + h - (metered ? 17 : 12), card.ink(), size);
        if (metered) {
            pen.rect(x + SIDE, y + h - 8, room, 3, PagePen.mix(card.ground(), card.ink(), GROOVE));
            pen.rect(x + SIDE, y + h - 8, (float) (room * Math.clamp(card.share(), 0.0, 1.0)), 3, card.ink());
        }
    }

    private static int wide(final DroidixStyle.Kind kind) {
        return switch (kind) {
            case CLOCK -> CLOCK_W;
            case CRAFT -> LONG_W;
            case WEATHER, NETWORK, HEAT -> CARD_W;
        };
    }

    private static int tall(final DroidixStyle.Kind kind) {
        return switch (kind) {
            case CLOCK -> CLOCK_H;
            case CRAFT -> LONG_H;
            case WEATHER, NETWORK, HEAT -> CARD_H;
        };
    }

    private static long dayTime() {
        final Minecraft game = Minecraft.getInstance();
        return game.level == null ? 0L : game.level.getDayTime();
    }

    /**
     * What a card says.
     *
     * @param kind   what it is about
     * @param says   its large words
     * @param under  the line under them
     * @param share  how far along what it tells of is, less than 0 where it has no such thing
     * @param ground its tone
     * @param ink    what it is written in
     */
    private record Card(DroidixStyle.Kind kind, String says, String under, double share, int ground, int ink) {
    }
}
