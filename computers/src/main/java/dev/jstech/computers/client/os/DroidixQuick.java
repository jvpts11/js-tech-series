/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.audio.SoundfoundryStates;
import dev.jstech.computers.gui.DroidixStyle;
import dev.jstech.computers.gui.SettingsSubject;
import dev.jstech.computers.operation.payload.SetSettingPayload;
import dev.jstech.computers.operation.payload.SettingsSnapshotPayload;
import dev.jstech.computers.operation.payload.SoundfoundryActionPayload;
import dev.jstech.computers.operation.payload.SoundfoundryStatePayload;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * Droidix's one pane from the bar at the top of the PC's screen: six tiles that say how something stands and change it
 * when pressed, the volume and the brightness, what is playing while something is, and under them what has come
 * ({@link DroidixNotices}).
 */
final class DroidixQuick {

    private final DesktopState desktop;
    private final DroidixShell shell;
    private final DroidixNotices notices;
    /** The slider held, or null. */
    @Nullable
    private Slider held;
    /** Whether the computers of the network may watch this one's screen, as the machine last said. */
    private boolean casting;
    private long askedMusicAt;

    static final int WIDE = 176;
    private static final int Y = 18;
    private static final int SIDE = 8;
    private static final int TILE_W = 78;
    private static final int TILE_H = 25;
    private static final int TILES_Y = 24;
    private static final int SLIDERS_Y = 113;
    private static final int SLIDER_STEP = 18;
    private static final int SLIDER_H = 14;
    private static final int UNDER = 149;
    private static final int MUSIC_H = 30;
    private static final int GAP = 3;
    private static final int FULL = 100;
    private static final int STEP = 5;
    /* The least the screen is dimmed to from here, which the pane can still be read at. */
    private static final int LEAST_LIGHT = 10;
    private static final double SOFTER = 0.25;
    private static final long MUSIC_EVERY_MS = 2_000L;
    private static final ResourceLocation MUSIC =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "media_player");

    DroidixQuick(final DesktopState desktop, final DroidixShell shell, final DroidixNotices notices) {
        this.desktop = desktop;
        this.shell = shell;
        this.notices = notices;
    }

    /** Opened: what may have been changed elsewhere since is asked for. */
    void opened() {
        this.held = null;
        this.desktop.volume().requestState();
        YourPhoneApp.askFor(this.desktop.hostPos());
        this.askMusic();
    }

    /** The machine said how its settings are. */
    void accept(final SettingsSnapshotPayload payload) {
        this.casting = payload.remoteAllowed();
    }

    void render(final DroidixPen pen, final int sw, final int sh) {
        if (Util.getMillis() - this.askedMusicAt > MUSIC_EVERY_MS) {
            this.askMusic();
        }
        final DroidixInk.Colours c = pen.colours();
        final SoundfoundryStates.Known music = this.music();
        final int x = left(sw);
        final int above = UNDER + (music == null ? 0 : MUSIC_H + GAP);
        final int room = sh - DroidixShell.BAND - Y - 4 - above;
        pen.panel(x, Y, WIDE, above + this.notices.height(room));
        pen.hit("quick", x, Y, WIDE, above + this.notices.height(room), () -> { });
        pen.text(DroidixPen.say(DroidixTexts.QUICK_SETTINGS), x + 9, Y + 9, c.ink(), DroidixPen.WORDS);
        this.tiles(pen, x, sw);
        final VolumePopup sound = this.desktop.volume();
        this.slider(pen, x, 0, sound.muted() ? DroidixMarks.MUTED : DroidixMarks.SOUND,
                sound.muted() ? 0 : sound.volume(), Slider.VOLUME);
        this.slider(pen, x, 1, DroidixMarks.SUN, this.desktop.prefs().brightness(), Slider.LIGHT);
        if (music != null) {
            this.music(pen, x + SIDE, Y + UNDER, music);
        }
        this.notices.render(pen, x, Y + above, WIDE, room);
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

    private static int left(final int sw) {
        return sw - WIDE - SIDE;
    }

    private void tiles(final DroidixPen pen, final int x, final int sw) {
        final DroidixStyle style = this.desktop.prefs().droidixStyle();
        final boolean on = this.desktop.onNetwork();
        final String network = DeskGlance.at(this.desktop).network().name();
        this.tile(pen, x, 0, DroidixTexts.PUT_NETWORK, on ? named(network) : DroidixPen.say(DroidixTexts.UNPLUGGED),
                on, () -> this.network(sw));
        this.tile(pen, x, 1, DroidixTexts.NIGHT_LIGHT, DroidixPen.say(switch (style.nightLight()) {
            case OFF -> DroidixTexts.OFF;
            case ON -> DroidixTexts.ON;
            case DUSK -> DroidixTexts.AT_DUSK;
        }), style.nightLight() != DroidixStyle.NightLight.OFF, () -> this.keep(style.withNightLight(
                switch (style.nightLight()) {
                    case OFF -> DroidixStyle.NightLight.DUSK;
                    case DUSK -> DroidixStyle.NightLight.ON;
                    case ON -> DroidixStyle.NightLight.OFF;
                })));
        // Shown to nobody while the computer is on no network, however it was left.
        this.tile(pen, x, 2, DroidixTexts.CAST, DroidixPen.say(!this.casting ? DroidixTexts.OFF
                : on ? DroidixTexts.CASTING : DroidixTexts.UNPLUGGED), this.casting && on,
                () -> this.cast(!this.casting));
        final boolean dark = this.desktop.prefs().droidixDark();
        this.tile(pen, x, 3, DroidixTexts.DARK_THEME, DroidixPen.say(switch (style.theme()) {
            case DARK -> DroidixTexts.ON;
            case LIGHT -> DroidixTexts.OFF;
            case DUSK -> DroidixTexts.AT_DUSK;
        }), dark, () -> this.keep(style.withTheme(dark ? DroidixStyle.Theme.LIGHT : DroidixStyle.Theme.DARK)));
        final boolean quiet = this.desktop.notices().quiet();
        this.tile(pen, x, 4, DroidixTexts.DO_NOT_DISTURB, DroidixPen.say(quiet ? DroidixTexts.ON : DroidixTexts.OFF),
                quiet, () -> this.desktop.notices().toggleQuiet());
        final String phone = YourPhoneApp.near(this.desktop.hostPos());
        this.tile(pen, x, 5, YourPhoneTexts.TITLE, phone.isEmpty() ? DroidixPen.say(DroidixTexts.NO_PHONE) : phone,
                !phone.isEmpty(), () -> {
                    this.shell.close();
                    ActiveDesktop.openProgramById("your_phone");
                });
    }

    private void tile(final DroidixPen pen, final int left, final int index, final TextKey name, final String says,
                      final boolean on, final Runnable pressed) {
        final DroidixInk.Colours c = pen.colours();
        final int x = left + SIDE + index % 2 * (TILE_W + 4);
        final int y = Y + TILES_Y + index / 2 * (TILE_H + GAP);
        final float room = TILE_W - 12;
        pen.rect(x, y, TILE_W, TILE_H, on ? c.accent() : c.high());
        pen.hover(x, y, TILE_W, TILE_H);
        final String label = DroidixPen.say(name);
        final float size = pen.wide(label, DroidixPen.SMALL) <= room ? DroidixPen.SMALL : DroidixPen.TINY;
        pen.text(pen.cut(label, room, size), x + 7, y + 5, on ? c.onAccent() : c.ink(), size);
        pen.text(pen.cut(says, room, DroidixPen.SMALL), x + 7, y + 14, on
                ? PagePen.mix(c.onAccent(), c.accent(), SOFTER) : c.dim(), DroidixPen.SMALL);
        pen.hit("tile." + index, x, y, TILE_W, TILE_H, pressed);
    }

    private void slider(final DroidixPen pen, final int left, final int row, final String[] mark, final int value,
                        final Slider which) {
        final DroidixInk.Colours c = pen.colours();
        final int x = left + SIDE;
        final int y = Y + SLIDERS_Y + row * SLIDER_STEP;
        final float wide = WIDE - 2 * SIDE;
        pen.rect(x, y, wide, SLIDER_H, c.high());
        pen.rect(x, y, wide * value / FULL, SLIDER_H, c.chosen());
        pen.glyph(mark, x + 5, y + (SLIDER_H - mark.length) / 2, value > FULL / 10 ? c.onChosen() : c.ink());
        pen.hit("slider." + which.name, x, y, wide, SLIDER_H, () -> {
            this.held = which;
            this.slideTo(this.shell.pressedX());
        });
    }

    private void slideTo(final double mx) {
        final int from = left(this.desktop.view().width()) + SIDE;
        final int at = (int) Math.round((mx - from) * FULL / (WIDE - 2 * SIDE) / STEP) * STEP;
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

    /* What the machine plays or holds in the middle of a song, or null while it plays nothing. */
    @Nullable
    private SoundfoundryStates.Known music() {
        final SoundfoundryStates.Known known = SoundfoundryStates.of(this.desktop.hostPos());
        return known == null || known.state().status() == SoundfoundryStatePayload.STOPPED
                || known.state().current() < 0 || known.state().current() >= known.songs().size() ? null : known;
    }

    /* The song with how far through it is, and the three buttons. */
    private void music(final DroidixPen pen, final int x, final int y, final SoundfoundryStates.Known known) {
        final DroidixInk.Colours c = pen.colours();
        final float wide = WIDE - 2 * SIDE;
        final SoundfoundryStatePayload.Song song = known.songs().get(known.state().current());
        final float room = wide - 28 - 48;
        pen.rect(x, y, wide, MUSIC_H, c.card());
        pen.icon(MUSIC, x + 4, y + 5, DroidixPen.SHELF_ICON);
        pen.text(pen.cut(song.title(), room, DroidixPen.SMALL), x + 28, y + 6, c.ink(), DroidixPen.SMALL);
        pen.text(pen.cut(song.artist(), room, DroidixPen.TINY), x + 28, y + 15, c.dim(), DroidixPen.TINY);
        final long millis = known.state().playing().millis();
        pen.meter(x + 28, y + 24, room - 4, millis <= 0 ? 0.0 : known.position() / (double) millis, 2, null);
        final boolean plays = known.state().status() == SoundfoundryStatePayload.PLAYING;
        this.command(pen, "music.before", DroidixMarks.BEFORE, x + wide - 41, y + 15,
                SoundfoundryActionPayload.PREVIOUS);
        this.command(pen, "music.play", plays ? DroidixMarks.PAUSE : DroidixMarks.PLAY, x + wide - 25, y + 15,
                plays ? SoundfoundryActionPayload.PAUSE : SoundfoundryActionPayload.PLAY);
        this.command(pen, "music.next", DroidixMarks.NEXT, x + wide - 9, y + 15, SoundfoundryActionPayload.NEXT);
    }

    private void command(final DroidixPen pen, final String id, final String[] mark, final float cx, final float cy,
                         final int action) {
        pen.hover(cx - 8, cy - 7, 16, 14);
        pen.glyphMid(mark, cx, cy, pen.colours().ink());
        pen.hit(id, cx - 8, cy - 7, 16, 14, () -> this.play(action));
    }

    private void askMusic() {
        this.askedMusicAt = Util.getMillis();
        this.play(SoundfoundryActionPayload.LOOK);
    }

    private void play(final int action) {
        PacketDistributor.sendToServer(new SoundfoundryActionPayload(this.desktop.hostPos(), action,
                action == SoundfoundryActionPayload.LOOK ? SoundfoundryStates.revisionOf(this.desktop.hostPos()) : -1,
                0L, List.of(), List.of()));
    }

    /* The Wi-Fi networks where the PC has a card for them, or the page of its network. */
    private void network(final int sw) {
        this.shell.close();
        if (this.desktop.wifi().offered()) {
            this.desktop.wifi().toggle(sw - WIDE / 2);
        } else {
            this.setting(SettingsApp.PAGE_NETWORK);
        }
    }

    private void cast(final boolean on) {
        this.casting = on;
        PacketDistributor.sendToServer(new SetSettingPayload(this.desktop.hostPos(), "remote", on ? "on" : "off"));
    }

    private void setting(final SettingsSubject page) {
        this.desktop.opener().openSettingsPage(page);
    }

    private void keep(final DroidixStyle style) {
        this.desktop.prefs().keepDroidixStyle(style);
    }

    private static String named(final String network) {
        final Text said = network.isEmpty() ? DroidixTexts.CONNECTED.text() : Text.literal(network);
        return DroidixPen.say(said);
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
}
