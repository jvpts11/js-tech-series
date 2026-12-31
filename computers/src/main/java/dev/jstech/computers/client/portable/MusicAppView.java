/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.client.portable.IAppKit.Tone;
import dev.jstech.computers.client.portable.MobileCanvas.Align;
import dev.jstech.computers.operation.payload.portable.PortableActionPayload;
import dev.jstech.computers.operation.payload.portable.PortableActionPayload.Action;
import dev.jstech.computers.operation.payload.portable.PortableGalleryPayload;
import dev.jstech.computers.operation.payload.portable.PortableMusicPayload;
import dev.jstech.computers.portable.MobileApp;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.jetbrains.annotations.Nullable;

/**
 * The music player of every portable (computers/docs/design/wireless.md), by its family's name: qTunes, Soundfoundry or
 * the Media Player. The song playing at the top with its time and its buttons, the songs on the device under it, each
 * played by a tap (picked first on Frames Pocket, played by its soft key), and the computers of its network songs are
 * copied from.
 */
final class MusicAppView implements IMobileAppView {

    private static final int ASK_EVERY = 40;
    private static final float SIDE = 5;
    private static final float PLAYER_H = 46;
    private static final String[] PREVIOUS = {"X....X", "X...XX", "X..XXX", "X.XXXX", "X..XXX", "X...XX", "X....X"};
    private static final String[] NEXT = {"X....X", "XX...X", "XXX..X", "XXXX.X", "XXX..X", "XX...X", "X....X"};
    private static final String[] PLAY = {"X.....", "XXX...", "XXXXX.", "XXXXXX", "XXXXX.", "XXX...", "X....."};
    private static final String[] PAUSE = {"XX.XX", "XX.XX", "XX.XX", "XX.XX", "XX.XX", "XX.XX", "XX.XX"};

    @Override
    public int askEvery() {
        return ASK_EVERY;
    }

    @Override
    @Nullable
    public PortableActionPayload ask(final UUID device, final MobileAppState state) {
        return PortableActionPayload.of(device, Action.MUSIC);
    }

    @Override
    public void paint(final AppPage page) {
        final MobileCanvas c = page.c();
        final IAppKit kit = page.kit();
        final PortableMusicPayload view = PortableApps.music(page.device());
        final List<PortableMusicPayload.Song> songs = view == null ? List.of() : view.songs();
        final String name = MobileParts.name(MobileApp.MUSIC, page.frame().model().system());
        float y = kit.bar(c, MobileApp.MUSIC, page.top(), name, count(songs.size()), false);
        y = player(page, view, y + 2);
        y = kit.section(c, y + 2, MobileTexts.say(NotesMusicTexts.ON_THIS_PHONE));
        if (songs.isEmpty()) {
            y = kit.notes(c, y + 2, MobileTexts.say(NotesMusicTexts.NO_SONGS), Tone.DIM) + 2;
        }
        final boolean pocket = kit.picksBeforeOpening();
        final List<PortableGalleryPayload.Target> targets = view == null ? List.of() : view.targets();
        final float listEnd = page.bottom() - 14 - Math.min(2, Math.max(1, targets.size())) * kit.rowPitch();
        final int rows = Math.max(1, (int) ((listEnd - y) / kit.rowPitch()));
        final int from = page.firstRow(songs.size(), rows);
        for (int n = from; n < songs.size() && n < from + rows; n++) {
            final PortableMusicPayload.Song song = songs.get(n);
            final int index = n;
            final boolean on = view.current() == n;
            y = kit.row(c, y, null, song.title(), time(song.millis()), on ? Tone.ACCENT : Tone.DIM,
                    MobileTap.run(() -> tapped(page, index)), pocket && page.state().song() == n);
        }
        y = kit.section(c, Math.max(y + 2, listEnd), MobileTexts.say(NotesMusicTexts.FROM_A_COMPUTER));
        if (targets.isEmpty()) {
            kit.note(c, y + 2, MobileTexts.say(AppTexts.NO_COMPUTERS), Tone.DIM);
        }
        for (final PortableGalleryPayload.Target target : targets) {
            if (y + kit.rowPitch() > page.bottom()) {
                break;
            }
            y = kit.row(c, y, null, target.name(), "", Tone.DIM, MobileTap.run(() ->
                    page.send(PortableActionPayload.numbered(page.device(), Action.MUSIC_FETCH, target.node(), 0L))),
                    false);
        }
        if (view != null && !view.note().isEmpty()) {
            kit.note(c, page.bottom() - 9, MobileTexts.say(view.note()), Tone.ACCENT);
        }
        if (pocket) {
            keys(page, view);
        }
    }

    /* The song playing, its time and its buttons; returns where the list starts under it. */
    private static float player(final AppPage page, @Nullable final PortableMusicPayload view, final float top) {
        final MobileCanvas c = page.c();
        final IAppKit kit = page.kit();
        final float w = c.width();
        kit.card(c, SIDE, top, w - 2 * SIDE, PLAYER_H);
        final PortableMusicPayload.Song song = view == null ? null : view.currentSong();
        if (song == null) {
            kit.note(c, top + PLAYER_H / 2 - 4, MobileTexts.say(NotesMusicTexts.NOTHING_PLAYING), Tone.DIM);
            return top + PLAYER_H;
        }
        final float x = SIDE + 4;
        c.text(c.fit(song.title(), w - 2 * x, MobileCanvas.SMALL), x, top + 4, kit.ink(Tone.TEXT),
                MobileCanvas.SMALL, Align.LEFT, true);
        c.text(c.fit(song.artist(), w - 2 * x, MobileCanvas.SMALL), x, top + 13, kit.ink(Tone.ACCENT),
                MobileCanvas.SMALL);
        final long at = Math.min(song.millis(), position(page.device(), view));
        final float share = song.millis() <= 0 ? 0 : (float) at / song.millis();
        kit.meter(c, x, top + 23, w - 2 * x, share, Tone.ACCENT);
        c.text(time(at), x, top + 27, kit.ink(Tone.DIM), MobileCanvas.SMALL);
        c.text("-" + time(song.millis() - at), w - x, top + 27, kit.ink(Tone.DIM), MobileCanvas.SMALL, Align.RIGHT,
                false);
        final float by = top + PLAYER_H - 11;
        final int ink = kit.ink(Tone.TEXT);
        c.glyph(PREVIOUS, w / 2 - 26, by, ink, 1);
        c.press(w / 2 - 32, by - 3, 16, 13, MobileTap.run(() -> act(page, Action.MUSIC_PREVIOUS, 0)));
        c.glyph(view.playing() ? PAUSE : PLAY, w / 2 - 3, by, ink, 1);
        c.press(w / 2 - 8, by - 3, 16, 13, MobileTap.run(() -> act(page, view.playing() ? Action.MUSIC_PAUSE
                : Action.MUSIC_PLAY, -1)));
        c.glyph(NEXT, w / 2 + 20, by, ink, 1);
        c.press(w / 2 + 16, by - 3, 16, 13, MobileTap.run(() -> act(page, Action.MUSIC_NEXT, 0)));
        return top + PLAYER_H;
    }

    /* Frames Pocket's soft keys: Play the song picked, and the Menu with the player's buttons and Delete. */
    private static void keys(final AppPage page, @Nullable final PortableMusicPayload view) {
        final MobileAppState state = page.state();
        final boolean playing = view != null && view.playing();
        page.keys(new IAppKit.Entry(MobileTexts.say(NotesMusicTexts.PLAY), MobileTap.run(() ->
                act(page, Action.MUSIC_PLAY, state.song()))), List.of(
                new IAppKit.Entry(MobileTexts.say(playing ? NotesMusicTexts.PAUSE : NotesMusicTexts.PLAY),
                        MobileTap.run(() -> act(page, playing ? Action.MUSIC_PAUSE : Action.MUSIC_PLAY, -1))),
                new IAppKit.Entry(MobileTexts.say(NotesMusicTexts.NEXT),
                        MobileTap.run(() -> act(page, Action.MUSIC_NEXT, 0))),
                new IAppKit.Entry(MobileTexts.say(NotesMusicTexts.PREVIOUS),
                        MobileTap.run(() -> act(page, Action.MUSIC_PREVIOUS, 0))),
                new IAppKit.Entry(MobileTexts.say(NotesMusicTexts.DELETE), MobileTap.run(() -> {
                    act(page, Action.MUSIC_DELETE, state.song());
                    state.pickSong(-1);
                }))), -1);
    }

    /* A song's row tapped: played at once, or on Frames Pocket picked for its soft key. */
    private static void tapped(final AppPage page, final int index) {
        if (page.kit().picksBeforeOpening() && page.state().song() != index) {
            page.state().pickSong(index);
            return;
        }
        page.state().pickSong(index);
        act(page, Action.MUSIC_PLAY, index);
    }

    private static void act(final AppPage page, final Action action, final int amount) {
        page.send(PortableActionPayload.numbered(page.device(), action, "", amount));
    }

    /* How far into its song the device is now: where the server last said, run on since if it plays. */
    private static long position(final UUID device, final PortableMusicPayload view) {
        return view.positionMs() + (view.playing() ? PortableApps.musicAge(device) : 0L);
    }

    /* A time as a player shows it, minutes and seconds. */
    private static String time(final long millis) {
        final long seconds = Math.max(0L, millis) / 1_000L;
        return String.format(Locale.ROOT, "%d:%02d", seconds / 60L, seconds % 60L);
    }

    private static String count(final int songs) {
        return songs == 1 ? MobileTexts.say(NotesMusicTexts.ONE_SONG)
                : MobileTexts.say(NotesMusicTexts.SONGS.with(songs));
    }
}
