/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.gui.SettingsSubject;
import dev.jstech.computers.gui.UnixStyle;
import dev.jstech.computers.gui.UnixTheme;
import dev.jstech.computers.operation.payload.SetSettingPayload;
import dev.jstech.computers.operation.payload.desktop.DeskGlancePayload;
import dev.jstech.computers.os.DesktopEffects;
import dev.jstech.computers.os.WindowKeys;
import dev.jstech.core.guide.TextTable;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.time.GameCalendar;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * What comes out of the panel of GNOME, KDE Plasma and Cinnamon: under the clock what has come and the calendar, out of
 * GNOME's corner its quick settings, and over the end of Plasma's and Cinnamon's panels the notices and how the machine
 * is. GNOME draws them in its shell's own colours, the others in their theme's.
 */
final class UnixPanes {

    private final DesktopState desktop;
    private final UnixShell shell;
    /** The slider held, or null. */
    @Nullable
    private Slider held;
    /** Where the slider's track starts, for the pointer that moves along it. */
    private float trackX;

    private static final int CALENDAR_W = 268;
    private static final int CALENDAR_H = 206;
    private static final int NOTICES_W = 176;
    private static final int NOTICES_H = 206;
    private static final int STATUS_W = 150;
    private static final int QUICK_W = 160;
    private static final int GAP = 5;
    private static final int CARD_H = 42;
    private static final int CARD_STEP = 46;
    private static final int DAY_STEP_X = 17;
    private static final int DAY_STEP_Y = 13;
    private static final int WEEKS = 5;
    private static final int WEEKS_BEFORE = 3;
    private static final int DAYS = 7;
    private static final int TILE_W = 71;
    private static final int TILE_H = 24;
    private static final int FULL = 100;
    private static final int STEP = 5;
    /* The least the screen is dimmed to from here, which the pane can still be read at. */
    private static final int LEAST_LIGHT = 10;
    private static final int TRACK_W = QUICK_W - 38;
    static final String TALK = "jsc:messenger/talk/";

    UnixPanes(final DesktopState desktop, final UnixShell shell) {
        this.desktop = desktop;
        this.shell = shell;
    }

    /** A pane was brought out: what it shows of what has come has been seen. */
    void opened(final UnixShell.Pane pane) {
        this.held = null;
        if (pane == UnixShell.Pane.CALENDAR || pane == UnixShell.Pane.NOTICES) {
            this.desktop.notices().dismissBalloon();
            this.desktop.notices().markRead();
        } else if (pane == UnixShell.Pane.QUICK) {
            this.desktop.volume().requestState();
        }
    }

    void render(final UnixPen pen, final UnixShell.Pane pane, final int sw, final int sh) {
        final Tone tone = this.tone(pen);
        switch (pane) {
            case CALENDAR -> this.calendar(pen, tone, sw, sh);
            case NOTICES -> this.notices(pen, tone, sw, sh);
            case QUICK -> this.quick(pen, tone, sw);
            case STATUS -> this.status(pen, tone, sw, sh);
            case NOTHING -> { }
        }
    }

    /** The pointer moved with a slider in hand; answers whether one was. */
    boolean dragged(final double mx) {
        if (this.held == null) {
            return false;
        }
        this.slideTo(mx);
        return true;
    }

    void released() {
        this.held = null;
    }

    /* What a pane is drawn in: GNOME's shell keeps its own colours, light on Ubuntu; the others wear their theme's. */
    Tone tone(final UnixPen pen) {
        final UnixInk.Colours c = pen.colours();
        if (pen.ink().desk() != UnixInk.Desk.GNOME || pen.ink().theme() == UnixTheme.UBUNTU && !pen.ink().dark()
                && !pen.ink().glass()) {
            return new Tone(c.win(), pen.ink().glass() || pen.ink().dark() ? c.card() : c.view(), c.ink(), c.dim(),
                    c.line(), c.ink());
        }
        final UnixShell.Colours own = this.shell.colours();
        return new Tone(own.plate(), own.card(), own.ink(), own.dim(), own.track(), own.knob());
    }

    private void plate(final UnixPen pen, final Tone t, final int x, final int y, final int w, final int h) {
        pen.plate(x, y, w, h, t.plate(), this.shell.shade());
        if (pen.ink().glass()) {
            pen.frame(x, y, w, h, pen.colours().line(), ShellPen.THIN);
            pen.light(x, y + h - ShellPen.THIN, w, ShellPen.THIN);
        } else if (pen.ink().desk() != UnixInk.Desk.GNOME) {
            pen.frame(x, y, w, h, pen.colours().line(), ShellPen.THIN);
        }
        pen.hit("pane", x, y, w, h, () -> { });
    }

    /* Under GNOME's clock, or over the end of a panel at the foot. */
    private int[] placed(final int w, final int h, final int sw, final int sh) {
        final boolean onTop = this.desktop.view().panelOnTop();
        return new int[] {onTop ? (sw - w) / 2 : sw - w - GAP - 3, onTop ? this.shell.top() + GAP
                : sh - this.shell.band() - h - 3};
    }

    private void calendar(final UnixPen pen, final Tone t, final int sw, final int sh) {
        final int[] at = this.placed(CALENDAR_W, CALENDAR_H, sw, sh);
        final int x = at[0];
        final int y = at[1];
        this.plate(pen, t, x, y, CALENDAR_W, CALENDAR_H);
        this.cards(pen, t, x + 8, y + 8, 126, CALENDAR_H - 34);
        this.quiet(pen, t, x + 10, y + CALENDAR_H - 15);
        final int left = x + 144;
        final Minecraft game = Minecraft.getInstance();
        final long time = game.level == null ? 0 : game.level.getDayTime();
        final int today = this.desktop.prefs().dayOfWorld();
        pen.text(ShellPen.say(DroidixDesk.weekday(time)), left, y + 9, t.dim(), ShellPen.SMALL);
        pen.bold(ShellPen.say(UnixTexts.DAY.with(today)), left, y + 18, t.ink(), ShellPen.WORDS);
        final String letters = ShellPen.say(UnixTexts.WEEK);
        for (int i = 0; i < Math.min(DAYS, letters.length()); i++) {
            pen.textMid(letters.substring(i, i + 1), left + 6 + i * DAY_STEP_X, y + 36, t.dim(), ShellPen.TINY);
        }
        // The world's first weeks have none before them: the page begins with the week of its first day, day 0.
        final int before = Math.min(WEEKS_BEFORE, Math.max(0, today / DAYS));
        final int first = today - Math.floorMod(GameCalendar.dayOfWeek(time), DAYS) - before * DAYS;
        for (int i = 0; i < WEEKS * DAYS; i++) {
            final int day = first + i;
            if (day < 0) {
                continue;
            }
            final float cx = left + 6 + i % DAYS * DAY_STEP_X;
            final float cy = y + 46 + i / DAYS * DAY_STEP_Y;
            if (day == today) {
                pen.light(cx - 8, cy - 3, 16, 11);
            }
            pen.textMid(String.valueOf(day), cx, cy, day == today ? pen.ink().onAccent()
                    : day > today ? t.ink() : t.dim(), ShellPen.TINY);
        }
        final DeskGlancePayload glance = DeskGlance.at(this.desktop);
        pen.rect(left - 2, y + 116, 118, 34, t.card());
        pen.text(ShellPen.say(UnixTexts.TODAY), left + 3, y + 120, t.dim(), ShellPen.TINY);
        final DeskGlancePayload.Craft craft = glance.craft().orElse(null);
        if (craft == null) {
            pen.text(ShellPen.say(UnixTexts.NO_EVENTS), left + 3, y + 131, t.ink(), ShellPen.SMALL);
        } else {
            final String what = craft.item().stack(1).getHoverName().getString().toLowerCase(Locale.ROOT);
            pen.text(pen.cut(ShellPen.say(UnixTexts.CRAFTING.with(craft.total(), what)), 108, ShellPen.SMALL),
                    left + 3, y + 129, t.ink(), ShellPen.SMALL);
            if (craft.doneAt() != DeskGlancePayload.UNKNOWN) {
                pen.text(ShellPen.say(UnixTexts.DONE_AT.with(DroidixDesk.clock(craft.doneAt()))), left + 3,
                        y + 139.4F, t.dim(), ShellPen.TINY);
            }
        }
        pen.rect(left - 2, y + 154, 118, 24, t.card());
        pen.text(pen.cut(ShellPen.say(DroidixDesk.weather(glance.sky(), time)), 108, ShellPen.SMALL), left + 3,
                y + 162, t.ink(), ShellPen.SMALL);
    }

    private void notices(final UnixPen pen, final Tone t, final int sw, final int sh) {
        final int count = this.desktop.notices().history().size();
        final int tall = Math.min(NOTICES_H, 44 + Math.max(1, count) * CARD_STEP);
        final int[] at = this.placed(NOTICES_W, tall, sw, sh);
        final int x = at[0];
        final int y = at[1];
        this.plate(pen, t, x, y, NOTICES_W, tall);
        pen.bold(ShellPen.say(UnixTexts.NOTIFICATIONS), x + 8, y + 7, t.ink(), ShellPen.SMALL);
        this.cards(pen, t, x + 6, y + 20, NOTICES_W - 12, tall - 42);
        this.quiet(pen, t, x + 8, y + tall - 14);
    }

    /* What has come, newest first, as many as there is room for; and a word that clears it all under them. */
    private void cards(final UnixPen pen, final Tone t, final int x, final int y, final int w, final int room) {
        final List<DesktopNotices.Notice> all = this.desktop.notices().history();
        if (all.isEmpty()) {
            pen.textMid(ShellPen.say(UnixTexts.NO_NOTICES), x + w / 2.0F, y + room / 2.0F - 6, t.dim(),
                    ShellPen.SMALL);
            return;
        }
        final int shown = Math.min(all.size(), Math.max(1, room / CARD_STEP));
        for (int i = 0; i < shown; i++) {
            this.card(pen, t, all.get(i), x, y + i * CARD_STEP, w);
        }
        final String clear = ShellPen.say(UnixTexts.CLEAR);
        final float wide = pen.wide(clear, ShellPen.SMALL);
        final float cx = x + w - wide - 2;
        final float cy = y + room + 11 - (w > 150 ? 3 : 0);
        pen.text(clear, cx, cy, pen.over(cx - 2, cy - 3, wide + 4, 12) ? t.ink() : pen.colours().accent(),
                ShellPen.SMALL);
        pen.hit("clear", cx - 3, cy - 4, wide + 6, 14, this.desktop.notices()::clearAll);
    }

    private void card(final UnixPen pen, final Tone t, final DesktopNotices.Notice notice, final int x, final int y,
                      final int w) {
        pen.rect(x, y, w, CARD_H, t.card());
        final boolean over = pen.over(x, y, w, CARD_H);
        if (over) {
            pen.rect(x, y, w, CARD_H, this.shell.colours().over());
        }
        icon(this.desktop, pen, notice.opens(), x + 5, y + 6, 16);
        final String when = notice.time().equals(this.desktop.prefs().clockText()) ? ShellPen.say(UnixTexts.NOW)
                : notice.time();
        final float whenW = pen.wide(when, ShellPen.TINY);
        pen.bold(pen.cut(notice.title(), w - 42 - whenW, ShellPen.SMALL), x + 26, y + 6, t.ink(), ShellPen.SMALL);
        pen.hit("notice", x, y, w, CARD_H, () -> this.show(notice));
        if (over) {
            pen.glyph(DroidixMarks.CROSS, x + w - 10, y + 6, t.ink());
            pen.hit("notice.close", x + w - 14, y + 2, 13, 13, () -> this.desktop.notices().forget(notice));
        } else {
            pen.textTo(when, x + w - 5, y + 6.6F, t.dim(), ShellPen.TINY);
        }
        int at = y + 17;
        for (final String line : TextTable.wrap(notice.body(), (int) ((w - 32) / ShellPen.SMALL),
                this.desktop.textFont()::width).stream().limit(2).toList()) {
            pen.text(line, x + 26, at, t.dim(), ShellPen.SMALL);
            at += 10;
        }
    }

    /** The icon of what a notice opens: the Messenger's for a conversation, the settings' where it opens nothing. */
    static void icon(final DesktopState desktop, final UnixPen pen, final String opens, final float x, final float y,
                     final float side) {
        final String key = opens.startsWith(TALK) ? MessengerApp.KEY : opens;
        final ResourceLocation program = key.isEmpty() ? null : desktop.programIdFor(key);
        pen.icon(program == null ? UnixShell.SETTINGS : program, desktop.icons(), x, y, side);
    }

    private void show(final DesktopNotices.Notice notice) {
        this.desktop.notices().forget(notice);
        this.shell.closePane();
        if (!notice.opens().isEmpty()) {
            this.desktop.opener().openFromNotice(notice.opens());
        }
    }

    /* Do Not Disturb, with its switch. */
    private void quiet(final UnixPen pen, final Tone t, final int x, final int y) {
        final String words = ShellPen.say(UnixTexts.DO_NOT_DISTURB);
        final float wide = pen.text(words, x, y, t.ink(), ShellPen.SMALL);
        final boolean on = this.desktop.notices().quiet();
        final float at = x + wide + 8;
        if (on) {
            pen.light(at, y - 2, 18, 9);
        } else {
            pen.rect(at, y - 2, 18, 9, t.track());
        }
        pen.rect(on ? at + 10 : at + 1, y - 1, 7, 7, on ? pen.ink().onAccent() : t.knob());
        pen.hit("quiet", x - 2, y - 4, wide + 30, 13, this.desktop.notices()::toggleQuiet);
    }

    private void quick(final UnixPen pen, final Tone t, final int sw) {
        final int x = sw - QUICK_W - 8;
        final int y = this.shell.top() + GAP;
        final List<DesktopWindow> behind = this.behind();
        this.plate(pen, t, x, y, QUICK_W, behind.isEmpty() ? 158 : 200);
        UnixFace.who(pen, x + 9, y + 7, 16);
        pen.bold(pen.cut(UnixFace.player(), 66, ShellPen.SMALL), x + 30, y + 11, t.ink(), ShellPen.SMALL);
        this.square(pen, t, "settings", DroidixMarks.GEAR, x + QUICK_W - 58, y + 8, () -> {
            this.shell.closePane();
            this.desktop.opener().openOrFocus(WindowKeys.of(UnixShell.SETTINGS));
        });
        this.square(pen, t, "lock", UnixMarks.LOCK, x + QUICK_W - 41, y + 8, this.shell::lock);
        this.square(pen, t, "power", DroidixMarks.POWER, x + QUICK_W - 24, y + 8, this.shell::shutDown);
        final VolumePopup sound = this.desktop.volume();
        this.slider(pen, t, x, y + 32, UnixFace.sound(this.desktop), sound.muted() ? 0 : sound.volume(),
                Slider.VOLUME);
        this.slider(pen, t, x, y + 48, DroidixMarks.SUN, this.desktop.prefs().brightness(), Slider.LIGHT);
        this.tiles(pen, t, x, y + 68, sw);
        if (!behind.isEmpty()) {
            this.background(pen, t, behind, x + 8, y + 154);
        }
    }

    private void tiles(final UnixPen pen, final Tone t, final int x, final int y, final int sw) {
        final UnixStyle style = this.desktop.prefs().unixStyle();
        final boolean wifi = this.desktop.wifiSignal() >= 0;
        final boolean wired = this.desktop.onNetwork() && !wifi;
        final String network = DeskGlance.at(this.desktop).network().name();
        final String named = network.isEmpty() ? ShellPen.say(UnixTexts.CONNECTED) : network;
        final boolean dark = this.desktop.prefs().unixPanel().dark();
        final boolean light = this.desktop.prefs().effects().speed() == 0;
        final List<Tile> all = new ArrayList<>(List.of(
                new Tile("wired", DroidixMarks.CABLE, UnixTexts.WIRED, wired ? named
                        : ShellPen.say(UnixTexts.UNPLUGGED), wired, () -> this.setting(SettingsApp.PAGE_NETWORK)),
                new Tile("wifi", DroidixMarks.WIFI, UnixTexts.WIFI, wifi ? named : ShellPen.say(
                        !this.desktop.hasWifiCard() ? UnixTexts.NO_CARD : this.desktop.wifiRadio()
                                ? UnixTexts.UNPLUGGED : UnixTexts.OFF), wifi, () -> this.wifi(sw)),
                new Tile("night_light", DroidixMarks.LAMP, UnixTexts.NIGHT_LIGHT, "", style.warm(),
                        () -> this.desktop.prefs().keepUnixStyle(style.withWarm(!style.warm()))),
                new Tile("effects", UnixMarks.METER, UnixTexts.EFFECTS, ShellPen.say(light ? UnixTexts.FASTEST
                        : UnixTexts.BALANCED), light, () -> this.effects(light)),
                new Tile("quiet", DroidixMarks.BELL, UnixTexts.QUIET, "", this.desktop.notices().quiet(),
                        this.desktop.notices()::toggleQuiet)));
        // The Exa's glass is dark by day and by night, so there it has nothing to choose.
        if (!pen.ink().glass()) {
            all.add(2, new Tile("dark", DroidixMarks.MOON, UnixTexts.DARK_STYLE, "", dark, () -> this.desktop.prefs()
                    .keepUnixStyle(style.withTone(dark ? UnixStyle.Tone.LIGHT : UnixStyle.Tone.DARK))));
        }
        for (int i = 0; i < all.size(); i++) {
            this.tile(pen, t, all.get(i), x + 8 + i % 2 * (TILE_W + 2), y + i / 2 * (TILE_H + 4));
        }
    }

    private void tile(final UnixPen pen, final Tone t, final Tile tile, final int x, final int y) {
        if (tile.on()) {
            pen.light(x, y, TILE_W, TILE_H);
        } else {
            pen.rect(x, y, TILE_W, TILE_H, t.card());
        }
        if (pen.over(x, y, TILE_W, TILE_H)) {
            pen.rect(x, y, TILE_W, TILE_H, this.shell.colours().over());
        }
        final int ink = tile.on() ? pen.ink().onAccent() : t.ink();
        pen.glyphMid(tile.mark(), x + 10, y + 12, ink);
        final String name = ShellPen.say(tile.name());
        final float size = pen.wide(name, ShellPen.SMALL) < 51 ? ShellPen.SMALL : ShellPen.TINY;
        final boolean two = !tile.says().isEmpty();
        pen.text(pen.cut(name, 51, size), x + 18, y + (two ? 4.6F : 9), ink, size);
        if (two) {
            pen.text(pen.cut(tile.says(), 51, ShellPen.TINY), x + 18, y + 14.4F, tile.on() ? ink : t.dim(),
                    ShellPen.TINY);
        }
        pen.hit("tile." + tile.id(), x, y, TILE_W, TILE_H, tile.pressed());
    }

    private void square(final UnixPen pen, final Tone t, final String id, final String[] mark, final int x,
                        final int y, final Runnable pressed) {
        pen.rect(x, y, 14.67F, 14.67F, t.card());
        if (pen.over(x, y, 14.67F, 14.67F)) {
            pen.rect(x, y, 14.67F, 14.67F, this.shell.colours().over());
        }
        pen.glyphMid(mark, x + 7.33F, y + 7.33F, t.ink());
        pen.hit(id, x, y, 14.67F, 14.67F, pressed);
    }

    private void slider(final UnixPen pen, final Tone t, final int left, final int y, final String[] mark,
                        final int value, final Slider which) {
        final float share = value / (float) FULL;
        pen.glyph(mark, left + 14 - mark[0].length() / 2.0F, y, t.ink());
        pen.rect(left + 26, y + 2, TRACK_W, 2, t.track());
        pen.light(left + 26, y + 2, TRACK_W * share, 2);
        pen.rect(left + 23 + TRACK_W * share, y - 0.5F, 7, 7, t.knob());
        this.trackX = left + 26;
        pen.hit("slider." + which.name, left + 22, y - 4, TRACK_W + 8, 14, () -> {
            this.held = which;
            this.slideTo(this.shell.pressedX());
        });
    }

    private void slideTo(final double mx) {
        final int at = (int) Math.round((mx - this.trackX) * FULL / TRACK_W / STEP) * STEP;
        final int value = Math.max(0, Math.min(FULL, at));
        if (this.held == Slider.VOLUME) {
            final VolumePopup sound = this.desktop.volume();
            if (value != sound.volume() || sound.muted()) {
                sound.apply(value, false, sound.output());
            }
        } else if (Math.max(LEAST_LIGHT, value) != this.desktop.prefs().brightness()) {
            this.desktop.prefs().keepBrightness(Math.max(LEAST_LIGHT, value));
        }
    }

    /* The programs that run on with no window on the desk, the newest first: pressed one comes back, or is closed. */
    private void background(final UnixPen pen, final Tone t, final List<DesktopWindow> behind, final int x,
                            final int y) {
        final DesktopWindow window = behind.getFirst();
        pen.rect(x, y, QUICK_W - 16, 38, t.card());
        pen.text(ShellPen.say(UnixTexts.IN_THE_BACKGROUND), x + 6, y + 5, t.dim(), ShellPen.TINY);
        pen.icon(this.desktop.programIdFor(window.groupKey()), this.desktop.icons(), x + 6, y + 15, 16);
        final String name = this.desktop.nameOf(window.groupKey()) + (behind.size() > 1 ? " +" + (behind.size() - 1)
                : "");
        pen.text(pen.cut(name, 96, ShellPen.SMALL), x + 27, y + 20, t.ink(), ShellPen.SMALL);
        pen.hit("behind", x, y + 12, QUICK_W - 34, 24, () -> {
            this.shell.closePane();
            this.desktop.wm().focus(window);
        });
        final boolean over = pen.over(x + QUICK_W - 35, y + 14, 16, 16);
        pen.glyph(DroidixMarks.CROSS, x + QUICK_W - 29, y + 20.4F, over ? t.ink() : t.dim());
        pen.hit("behind.close", x + QUICK_W - 35, y + 14, 16, 16, () -> this.desktop.wm().askClose(window));
    }

    private List<DesktopWindow> behind() {
        final List<DesktopWindow> out = new ArrayList<>();
        for (final DesktopWindow window : this.desktop.wm().all()) {
            if (window.minimized() && !window.dialog()) {
                out.addFirst(window);
            }
        }
        return out;
    }

    /* How the machine is, behind the arrow of the panel: its network, its memory and its battery. */
    private void status(final UnixPen pen, final Tone t, final int sw, final int sh) {
        final List<String> lines = this.desktop.tray().figures();
        final int h = 24 + lines.size() * 12;
        final int[] at = this.placed(STATUS_W, h, sw, sh);
        this.plate(pen, t, at[0], at[1], STATUS_W, h);
        pen.bold(ShellPen.say(UnixTexts.STATUS), at[0] + 8, at[1] + 7, t.ink(), ShellPen.SMALL);
        for (int i = 0; i < lines.size(); i++) {
            pen.text(pen.cut(lines.get(i), STATUS_W - 16, ShellPen.SMALL), at[0] + 8, at[1] + 20 + i * 12,
                    i == 0 ? t.ink() : t.dim(), ShellPen.SMALL);
        }
    }

    private void wifi(final int sw) {
        if (this.desktop.wifi().offered()) {
            this.shell.closePane();
            this.desktop.wifi().toggle(sw - QUICK_W / 2);
        }
    }

    private void setting(final SettingsSubject page) {
        this.shell.closePane();
        this.desktop.opener().openSettingsPage(page);
    }

    private void effects(final boolean light) {
        final int speed = light ? FULL : 0;
        final DesktopEffects now = this.desktop.prefs().effects();
        this.desktop.prefs().takeEffects(new DesktopEffects(now.off(), speed, now.basic()));
        PacketDistributor.sendToServer(new SetSettingPayload(this.desktop.hostPos(), "effectspeed",
                String.valueOf(speed)));
    }

    /** What its two sliders set. */
    private enum Slider {
        VOLUME("volume"),
        LIGHT("light");

        private final String name;

        Slider(final String name) {
            this.name = name;
        }
    }

    /** One of the quick settings: its sign, its name, what it says under it, whether it is on and what it does. */
    private record Tile(String id, String[] mark, TextKey name, String says, boolean on, Runnable pressed) {
    }

    /** A pane's colours: its ground, a card on it, the words, the quieter ones, a slider's track and its knob. */
    record Tone(int plate, int card, int ink, int dim, int track, int knob) {
    }
}
