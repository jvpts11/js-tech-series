/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.operation.payload.portable.PortableActionPayload;
import dev.jstech.computers.operation.payload.portable.PortableActionPayload.Action;
import dev.jstech.computers.operation.payload.portable.PortableMusicPayload;
import dev.jstech.computers.portable.MobileApp;
import dev.jstech.computers.portable.MobileFamily;
import dev.jstech.computers.portable.MobileSetting;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * What a portable's quick settings and control centre hold (computers/docs/design/wireless.md), whatever their look:
 * the switches its system has there, each as its settings have it, and the song playing with its buttons.
 */
@TextHolder
final class MobileControls {

    static final TextKey WIFI = TextKey.of("jsc.mobile.controls.wifi", "Wi-Fi");
    static final TextKey SOUND = TextKey.of("jsc.mobile.controls.sound", "Sound");
    static final TextKey ROTATE = TextKey.of("jsc.mobile.controls.rotate", "Rotate");
    static final TextKey DARK_MODE = TextKey.of("jsc.mobile.controls.dark_mode", "Dark mode");
    static final TextKey POWER_SAVING = TextKey.of("jsc.mobile.controls.power_saving", "Power saving");
    static final TextKey LOCATION = TextKey.of("jsc.mobile.controls.location", "Location");
    static final TextKey NOT_PLAYING = TextKey.of("jsc.mobile.controls.not_playing", "Not playing");
    static final TextKey MUSIC = TextKey.of("jsc.mobile.controls.music", "Music");
    static final TextKey TIMER = TextKey.of("jsc.mobile.controls.timer", "Timer");
    static final TextKey CALCULATOR = TextKey.of("jsc.mobile.controls.calculator", "Calculator");
    static final TextKey CAMERA = TextKey.of("jsc.mobile.controls.camera", "Camera");

    private MobileControls() {
    }

    /** The switches of {@code f}'s device, in the order its quick settings have them. */
    static List<Toggle> toggles(final MobileFrame f) {
        final List<Toggle> out = new ArrayList<>();
        add(out, f, MobileGlyphs.WIFI, WIFI, MobileSetting.WIFI);
        add(out, f, f.on(MobileSetting.ALERT_SOUNDS) ? MobileGlyphs.SPEAKER : MobileGlyphs.MUTED, SOUND,
                MobileSetting.ALERT_SOUNDS);
        add(out, f, MobileGlyphs.ROTATE, ROTATE, MobileSetting.ROTATE);
        add(out, f, MobileGlyphs.MOON, DARK_MODE, MobileSetting.DARK_MODE);
        add(out, f, MobileGlyphs.LEAF, POWER_SAVING, MobileSetting.LOW_POWER);
        add(out, f, MobileGlyphs.PIN, LOCATION, MobileSetting.LOCATION);
        if (f.model().system().family() == MobileFamily.DROIDIX) {
            addRecorder(out, f);
        }
        final Song song = song(f);
        out.add(new Toggle(MobileGlyphs.PLAY, MUSIC, song.playing(), song.playOrPause()));
        return out;
    }

    /** The song the device is on, or none, with what its buttons do. */
    static Song song(final MobileFrame f) {
        final UUID device = f.session() == null ? null : f.session().device();
        final PortableMusicPayload music = device == null ? null : PortableApps.music(device);
        final PortableMusicPayload.Song now = music == null ? null : music.currentSong();
        final boolean playing = music != null && music.playing();
        final MobileTap play = playing ? sends(device, Action.MUSIC_PAUSE, 0L) : sends(device, Action.MUSIC_PLAY, -1L);
        return new Song(now == null ? MobileTexts.say(NOT_PLAYING) : now.title(), now == null ? "" : now.artist(),
                playing, play, sends(device, Action.MUSIC_PREVIOUS, 0L), sends(device, Action.MUSIC_NEXT, 0L));
    }

    /** The apps a control centre opens at a touch, those on the device. */
    static List<Toggle> shortcuts(final MobileFrame f) {
        final List<Toggle> out = new ArrayList<>();
        out.add(new Toggle(MobileGlyphs.CLOCK, TIMER, false, MobileTap.run(() -> {
            if (f.session() != null) {
                f.session().clock().page(ClockState.Page.TIMER);
                f.session().tap(MobileTap.open(MobileApp.CLOCK), PacketDistributor::sendToServer);
            }
        })));
        out.add(new Toggle(MobileGlyphs.CALCULATOR, CALCULATOR, false, MobileTap.open(MobileApp.CALCULATOR)));
        if (f.installed().contains(MobileApp.CAMERA)) {
            out.add(new Toggle(MobileGlyphs.IMAGE, CAMERA, false, MobileTap.open(MobileApp.CAMERA)));
        }
        addRecorder(out, f);
        return out;
    }

    /** What drawing the slider of {@code setting} along does on {@code f}'s device. */
    static MobileTap slider(final MobileFrame f, final MobileSetting setting) {
        if (f.session() == null) {
            return MobileTap.run(() -> {
            });
        }
        return MobileTap.slide(SettingsAppView.slide(f.session().settings(), f.session().device(), setting));
    }

    /** How far along the slider of {@code setting} is, from 0 to 1. */
    static float share(final MobileFrame f, final MobileSetting setting) {
        return (f.session() == null ? f.setup().value(setting) : f.session().settings().value(f.setup(), setting))
                / 100.0F;
    }

    private static void add(final List<Toggle> to, final MobileFrame f, final String[] glyph, final TextKey label,
                            final MobileSetting setting) {
        if (setting.on(f.model())) {
            final boolean on = f.on(setting);
            to.add(new Toggle(glyph, label, on, f.session() == null ? MobileTap.DISMISS : MobileTap.run(() ->
                    PacketDistributor.sendToServer(PortableActionPayload.numbered(f.session().device(), Action.SET,
                            setting.serializedName(), on ? 0L : 1L)))));
        }
    }

    /* The recorder of the screen, on a device that films it. */
    private static void addRecorder(final List<Toggle> to, final MobileFrame f) {
        if (f.model().filmsMore()) {
            to.add(new Toggle(MobileGlyphs.RECORD, CameraTexts.SCREEN_RECORDER, MobileParts.filmed(f),
                    MobileTap.run(PortableScreen::recordOrStop)));
        }
    }

    private static MobileTap sends(@Nullable final UUID device, final Action action, final long amount) {
        return MobileTap.run(() -> {
            if (device != null) {
                PacketDistributor.sendToServer(PortableActionPayload.numbered(device, action, "", amount));
            }
        });
    }

    /** A switch, or a way to an app: its glyph, its name, whether it is on, and what touching it does. */
    record Toggle(String[] glyph, TextKey label, boolean on, MobileTap tap) {
    }

    /** The song a device is on: its title, whose it is, whether it plays, and what its three buttons do. */
    record Song(String title, String artist, boolean playing, MobileTap playOrPause, MobileTap previous,
                MobileTap next) {
    }
}
