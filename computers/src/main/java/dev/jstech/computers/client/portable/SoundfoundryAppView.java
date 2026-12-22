/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.portable.MobileCanvas.Align;
import dev.jstech.computers.client.portable.TunerState.Shown;
import dev.jstech.computers.client.portable.TunerState.Tab;
import dev.jstech.computers.operation.payload.portable.PortableActionPayload;
import dev.jstech.computers.operation.payload.portable.PortableActionPayload.Action;
import dev.jstech.computers.operation.payload.portable.PortableTunerPayload;
import dev.jstech.computers.operation.payload.portable.PortableTunerPayload.Named;
import dev.jstech.computers.operation.payload.portable.PortableTunerPayload.Song;
import dev.jstech.computers.portable.MobileFamily;
import dev.jstech.computers.portable.PortableKind;
import dev.jstech.computers.portable.PortableSoundfoundry;
import dev.jstech.computers.portable.PortableTuner;
import dev.jstech.computers.portable.TunerAction;
import dev.jstech.core.client.motion.MotionClock;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.function.Predicate;
import org.jetbrains.annotations.Nullable;

/**
 * Soundfoundry on a portable (computers/docs/design/sound.md), dark and orange as on a computer: the songs of the
 * network's Soundfoundry Server, those liked and those on the device, each with its cover, its heart and what keeps
 * it on the device; what plays along the foot, which opens over the whole glass with its cover, its slider and its
 * buttons; the queue; and the computers it can be heard out of.
 */
@PaletteHolder
final class SoundfoundryAppView implements IMobileAppView {

    /** Soundfoundry's dark page, its panels and its orange. */
    private static final Palette<Colours> COLOURS = Palettes.declare(JsComputers.MODID, "mobile/soundfoundry",
            new Colours(0xFF141215, 0xFF221E24, 0xFFFF8A2A, 0xFFF4EFE8, 0xFFA39A8E, 0xFF3A3540, 0xFF57C46A));
    /* Its lists, in the order of their tabs. */
    private static final List<Tab> TABS = List.of(Tab.LIBRARY, Tab.LIKED, Tab.ON_DEVICE);
    private static final int ASK_EVERY = 100;
    private static final float SIDE = 8;
    private static final float ROW = 20;
    private static final float COVER = 15;
    private static final float WORDS_X = SIDE + COVER + 4;
    /* The bar along the foot of a list, with what plays. */
    private static final float FOOT = 23;
    /* The page of the song playing: how far in it is, and the sizes of what is written on it. */
    private static final float IN = 12;
    private static final float TINY = 1.125F;
    private static final float TIMES = 1.275F;
    /* The room its cover leaves for the words over it and everything under it. */
    private static final float OVER_COVER = 21;
    private static final float UNDER_COVER = 88;
    private static final String[] HEART = {"XX.XX", "XXXXX", ".XXX.", "..X.."};
    private static final String[] KEEP = {"..X..", "..X..", "X.X.X", ".XXX.", "..X..", "XXXXX"};
    private static final String[] KEPT = {"....X", "...X.", "X.X..", ".X..."};

    @Override
    public int askEvery() {
        return ASK_EVERY;
    }

    @Override
    @Nullable
    public PortableActionPayload ask(final UUID device, final MobileAppState state) {
        return PortableActionPayload.named(device, Action.TUNER, TunerAction.LOOK.serializedName());
    }

    @Override
    public void paint(final AppPage page) {
        final MobileCanvas c = page.c();
        final Colours k = COLOURS.get();
        final PortableTunerPayload view = PortableApps.tuner(page.device());
        c.rect(0, 0, c.width(), c.height(), k.ground());
        if (view == null) {
            c.text(say(TunerTexts.ASKING), c.width() / 2.0F, c.height() / 2.0F, k.dim(), MobileCanvas.SMALL,
                    Align.CENTRE, false);
            return;
        }
        final TunerState at = page.session().tuner();
        final Song song = view.playing();
        // The song ran to its end here: the server is asked which one it went on to.
        if (song != null && view.now().playing() && at.over(PortableApps.tunerPosition(page.device()), song.millis())) {
            page.state().askSoon();
        }
        switch (at.shown()) {
            case LIST -> list(page, view);
            case PLAYING -> playing(page, view);
            case QUEUE -> queue(page, view);
            case OUTPUTS -> outputs(page, view);
            case SERVERS -> servers(page, view);
        }
    }

    /* The lists of songs under their tabs, and what plays along the foot. */
    private static void list(final AppPage page, final PortableTunerPayload view) {
        final MobileCanvas c = page.c();
        final Colours k = COLOURS.get();
        final TunerState at = page.session().tuner();
        final float w = c.width();
        float y = page.top() + 3;
        final String server = PortableTunerPayload.nameOf(view.servers(), view.server());
        final String title = MobileTexts.say(page.frame().app().word(page.frame().model().system().family()));
        final float titleW = c.text(title, SIDE, y, k.text(), MobileCanvas.NORMAL, Align.LEFT, true);
        final String on = c.fit(server.isEmpty() ? say(TunerTexts.GONE) : server, w - titleW - 3 * SIDE,
                MobileCanvas.SMALL);
        c.text(on, w - SIDE, y + 1.5F, k.dim(), MobileCanvas.SMALL, Align.RIGHT, false);
        c.disc(w - SIDE - c.width(on, MobileCanvas.SMALL) - 4, y + 4, 1.5F, server.isEmpty() ? k.dim() : k.good());
        c.press(titleW + SIDE + 2, y - 2, w - titleW - SIDE - 2, 13, shows(page, Shown.SERVERS));
        y = tabs(page, y + 14);
        final Song song = view.playing();
        final float foot = page.bottom() - (song == null ? 0 : FOOT);
        final float from = y;
        scrolled(page, from, foot, top -> songs(page, view, at.tab(), top));
        if (!view.note().isEmpty()) {
            toast(c, MobileTexts.say(view.note()), foot);
        }
        if (song != null) {
            foot(page, view, song, foot);
        }
    }

    /* The list a tab shows, as the server knows it. */
    private static long from(final Tab tab) {
        return switch (tab) {
            case LIBRARY -> PortableSoundfoundry.FROM_LIBRARY;
            case LIKED -> PortableSoundfoundry.FROM_LIKED;
            case ON_DEVICE -> PortableSoundfoundry.FROM_PHONE;
        };
    }

    private static float tabs(final AppPage page, final float y) {
        final MobileCanvas c = page.c();
        final Colours k = COLOURS.get();
        final TunerState at = page.session().tuner();
        final float each = (c.width() - 2 * SIDE) / TABS.size();
        c.rect(0, y + 11, c.width(), 0.5F, k.track());
        for (int n = 0; n < TABS.size(); n++) {
            final Tab tab = TABS.get(n);
            final TextKey word = switch (tab) {
                case LIBRARY -> TunerTexts.LIBRARY;
                case LIKED -> TunerTexts.LIKED;
                case ON_DEVICE -> TunerTexts.ON_DEVICE;
            };
            final boolean on = at.tab() == tab;
            final float x = SIDE + n * each;
            c.text(c.fit(say(word), each - 2, MobileCanvas.SMALL), x + each / 2, y + 2, on ? k.text() : k.dim(),
                    MobileCanvas.SMALL, Align.CENTRE, false);
            if (on) {
                c.rect(x + 2, y + 10, each - 4, 1.5F, k.orange());
            }
            c.press(x, y - 1, each, 13, MobileTap.run(() -> {
                at.tab(tab);
                page.session().scrolling().top();
            }));
        }
        return y + 13;
    }

    /* The songs of {@code tab} from {@code top}, and under those on the device the computers more come from. */
    private static float songs(final AppPage page, final PortableTunerPayload view, final Tab tab, final float top) {
        final Predicate<Song> in = switch (tab) {
            case LIBRARY -> song -> !song.ref().startsWith(PortableTuner.KEPT);
            case LIKED -> Song::liked;
            case ON_DEVICE -> song -> song.ref().startsWith(PortableTuner.KEPT);
        };
        final Song playing = view.playing();
        float y = top;
        for (final Song song : view.songs()) {
            if (in.test(song)) {
                row(page, song, tab, y, playing != null && playing.ref().equals(song.ref()));
                y += ROW;
            }
        }
        final MobileCanvas c = page.c();
        if (y == top) {
            y = words(c, y + 6, say(switch (tab) {
                case LIBRARY -> view.server().isEmpty() ? TunerTexts.NO_SERVER : TunerTexts.EMPTY_LIBRARY;
                case LIKED -> TunerTexts.NO_LIKES;
                case ON_DEVICE -> TunerTexts.NONE_KEPT;
            }));
        }
        if (tab != Tab.ON_DEVICE || view.folders().isEmpty()) {
            return y;
        }
        c.text(say(TunerTexts.COPY_FROM), SIDE, y + 6, COLOURS.get().dim(), MobileCanvas.SMALL);
        y += 16;
        for (final Named folder : view.folders()) {
            y = place(c, y, folder.name(), false, does(page, TunerAction.COPY, folder.id(), 0L));
        }
        return y;
    }

    /* A song: its cover, its title and who plays it, its heart, and the arrow that keeps it or the bin that lets go. */
    private static void row(final AppPage page, final Song song, final Tab tab, final float y, final boolean on) {
        final MobileCanvas c = page.c();
        final Colours k = COLOURS.get();
        final float w = c.width();
        if (y > page.bottom() || y < -ROW) {
            return;
        }
        cover(page, song, SIDE, y + 2, COVER);
        final float room = w - WORDS_X - 32;
        c.text(c.fit(song.title(), room, MobileCanvas.SMALL), WORDS_X, y + 2.5F, on ? k.orange() : k.text(),
                MobileCanvas.SMALL);
        c.text(c.fit(song.artist().isEmpty() ? time(song.millis()) : song.artist(), room, TIMES), WORDS_X, y + 11,
                k.dim(), TIMES);
        c.press(0, y, w - 30, ROW, does(page, TunerAction.PLAY, song.ref(), from(tab)));
        c.glyph(HEART, w - 27, y + 8, song.liked() ? k.orange() : k.track(), 1);
        c.press(w - 30, y, 14, ROW, does(page, TunerAction.LIKE, song.ref(), 0L));
        final boolean bin = tab == Tab.ON_DEVICE;
        c.glyph(bin ? MobileGlyphs.TRASH : song.kept() ? KEPT : KEEP, w - 13, y + 7, song.kept() && !bin ? k.good()
                : k.dim(), 1);
        c.press(w - 16, y, 16, ROW, does(page, song.kept() ? TunerAction.FORGET : TunerAction.KEEP, song.ref(), 0L));
    }

    /* What plays, along the foot of a list: touched, it opens; its button pauses it where it is. */
    private static void foot(final AppPage page, final PortableTunerPayload view, final Song song, final float y) {
        final MobileCanvas c = page.c();
        final Colours k = COLOURS.get();
        final float w = c.width();
        c.rect(0, y, w, FOOT, k.panel());
        c.rect(0, y, w, 1, k.track());
        c.rect(0, y, w * share(page, song), 1, k.orange());
        cover(page, song, SIDE, y + 4, COVER);
        final float room = w - WORDS_X - 20;
        c.text(c.fit(song.title(), room, MobileCanvas.SMALL), WORDS_X, y + 4.5F, k.text(), MobileCanvas.SMALL);
        final String heard = view.output().isEmpty() ? song.artist()
                : PortableTunerPayload.nameOf(view.outputs(), view.output());
        c.text(c.fit(heard, room, TIMES), WORDS_X, y + 13, view.output().isEmpty() ? k.dim() : k.orange(), TIMES);
        c.press(0, y, w - 18, FOOT, shows(page, Shown.PLAYING));
        c.glyph(view.now().playing() ? MobileGlyphs.PAUSE : MobileGlyphs.PLAY, w - 15, y + 8, k.text(), 1.5F);
        c.press(w - 18, y, 18, FOOT, does(page, TunerAction.PAUSE, "", 0L));
    }

    /* The song playing, over the whole glass, as the approved picture of the Nebula S10 drew it. */
    private static void playing(final AppPage page, final PortableTunerPayload view) {
        final MobileCanvas c = page.c();
        final Colours k = COLOURS.get();
        final Song song = view.playing();
        final float w = c.width();
        if (song == null) {
            page.session().tuner().show(Shown.LIST);
            return;
        }
        final float top = page.top() + 3;
        c.glyph(MobileGlyphs.BACK, 5, top + 3, k.text(), 1);
        c.press(0, top - 3, 16, 18, MobileTap.BACK);
        final String server = PortableTunerPayload.nameOf(view.servers(), view.server());
        final boolean own = song.kept() || server.isEmpty();
        final String from = say(own ? TunerTexts.PLAYING_HERE : TunerTexts.PLAYING_FROM).toUpperCase(Locale.ROOT);
        c.text(c.fit(from, w - 26, TINY), w / 2, top, k.dim(), TINY, Align.CENTRE, false);
        c.text(c.fit(own ? here(page) : server, w - 32, MobileCanvas.SMALL), w / 2, top + 6, k.text(),
                MobileCanvas.SMALL, Align.CENTRE, false);
        final float most = page.bottom() - top - OVER_COVER - UNDER_COVER;
        final float s = Math.max(24, Math.min(w - 2 * IN, most));
        // On a glass wider than its cover, everything keeps under it.
        final float x0 = (w - Math.max(s, Math.min(w - 2 * IN, 88))) / 2;
        final float x1 = w - x0;
        cover(page, song, (w - s) / 2, top + OVER_COVER - 3, s);
        float y = top + OVER_COVER - 3 + s + 8;
        c.text(c.fit(song.title(), x1 - x0 - 16, MobileCanvas.SMALL), x0, y, k.text(), MobileCanvas.SMALL, Align.LEFT,
                true);
        c.text(c.fit(song.artist(), x1 - x0 - 16, MobileCanvas.SMALL), x0, y + 8, k.dim(), MobileCanvas.SMALL);
        c.glyph(HEART, x1 - 8, y + 3, song.liked() ? k.orange() : k.track(), 1.5F);
        c.press(x1 - 13, y - 2, 18, 16, does(page, TunerAction.LIKE, song.ref(), 0L));
        y = slider(page, song, x0, x1, y + 22);
        buttons(page, view, x0, x1, y);
        y += 26;
        final String heard = view.output().isEmpty() ? here(page)
                : PortableTunerPayload.nameOf(view.outputs(), view.output());
        c.glyph(MobileGlyphs.CAST, x0, y, k.orange(), 1);
        final float heardW = c.text(c.fit(heard, x1 - x0 - 40, TIMES), x0 + 8, y, k.orange(), TIMES);
        c.press(x0 - 3, y - 4, heardW + 14, 13, shows(page, Shown.OUTPUTS));
        c.text(say(TunerTexts.QUEUE), x1, y, k.dim(), TIMES, Align.RIGHT, false);
        c.press(x1 - 26, y - 4, 30, 13, shows(page, Shown.QUEUE));
        if (!view.note().isEmpty()) {
            toast(c, MobileTexts.say(view.note()), page.bottom());
        }
    }

    /* How far into the song it is, drawn along by a finger; returns where its buttons go. */
    private static float slider(final AppPage page, final Song song, final float x0, final float x1, final float y) {
        final MobileCanvas c = page.c();
        final Colours k = COLOURS.get();
        final TunerState at = page.session().tuner();
        final float along = at.along(share(page, song));
        final float w = x1 - x0;
        c.rect(x0, y, w, 1.5F, k.track());
        c.rect(x0, y, w * along, 1.5F, k.orange());
        c.disc(x0 + w * along, y + 0.75F, 2.5F, k.text());
        c.press(x0, y - 5, w, 11, MobileTap.slide((share, done) -> {
            at.hold(share, done);
            if (done) {
                act(page, TunerAction.SEEK, "", Math.round((double) share * song.millis()));
            }
        }));
        c.text(time(Math.round((double) along * song.millis())), x0, y + 5, k.dim(), TIMES);
        c.text(time(song.millis()), x1, y + 5, k.dim(), TIMES, Align.RIGHT, false);
        return y + 20;
    }

    private static void buttons(final AppPage page, final PortableTunerPayload view, final float x0, final float x1,
                                final float y) {
        final MobileCanvas c = page.c();
        final Colours k = COLOURS.get();
        final float middle = c.width() / 2.0F;
        c.glyph(MobileGlyphs.SHUFFLE, x0, y + 4, view.now().shuffle() ? k.orange() : k.dim(), 1.5F);
        c.press(x0 - 4, y - 2, 16, 18, does(page, TunerAction.SHUFFLE, "", 0L));
        c.glyph(MobileGlyphs.PREVIOUS, middle - 26, y + 2, k.text(), 2);
        c.press(middle - 30, y - 3, 17, 20, does(page, TunerAction.PREVIOUS, "", 0L));
        c.disc(middle, y + 7, 11, k.text());
        if (view.now().playing()) {
            c.glyph(MobileGlyphs.PAUSE, middle - 5, y + 2, k.ground(), 2);
        } else {
            c.glyph(MobileGlyphs.PLAY, middle - 3, y + 2, k.ground(), 2);
        }
        c.press(middle - 12, y - 5, 24, 24, does(page, TunerAction.PAUSE, "", 0L));
        c.glyph(MobileGlyphs.NEXT, middle + 18, y + 2, k.text(), 2);
        c.press(middle + 13, y - 3, 17, 20, does(page, TunerAction.NEXT, "", 0L));
        c.glyph(MobileGlyphs.REPEAT, x1 - 9, y + 3.5F, view.now().repeat() ? k.orange() : k.dim(), 1.5F);
        c.press(x1 - 12, y - 2, 16, 18, does(page, TunerAction.REPEAT, "", 0L));
    }

    /* What is queued, in its order; a song touched is gone to. */
    private static void queue(final AppPage page, final PortableTunerPayload view) {
        final MobileCanvas c = page.c();
        final Colours k = COLOURS.get();
        final float from = head(page, say(TunerTexts.QUEUE));
        scrolled(page, from, page.bottom(), top -> {
            float y = top;
            for (int n = 0; n < view.queue().size(); n++) {
                final Song song = view.queued(n);
                if (song == null) {
                    continue;
                }
                final boolean on = n == view.now().at();
                if (y < page.bottom() && y > -ROW) {
                    cover(page, song, SIDE, y + 2, COVER);
                    final float room = c.width() - WORDS_X - 28;
                    c.text(c.fit(song.title(), room, MobileCanvas.SMALL), WORDS_X, y + 2.5F, on ? k.orange()
                            : k.text(), MobileCanvas.SMALL);
                    c.text(c.fit(song.artist(), room, TIMES), WORDS_X, y + 11, k.dim(), TIMES);
                    c.text(time(song.millis()), c.width() - SIDE, y + 7, k.dim(), TIMES, Align.RIGHT, false);
                    c.press(0, y, c.width(), ROW, does(page, TunerAction.GO, "", n));
                }
                y += ROW;
            }
            return y;
        });
    }

    /* Where it is heard: the device itself, or a computer with speakers. */
    private static void outputs(final AppPage page, final PortableTunerPayload view) {
        final MobileCanvas c = page.c();
        final float from = head(page, say(TunerTexts.LISTEN_ON));
        scrolled(page, from, page.bottom(), top -> {
            float y = place(c, top, here(page), view.output().isEmpty(), hears(page, ""));
            for (final Named output : view.outputs()) {
                y = place(c, y, output.name(), output.id().equals(view.output()), hears(page, output.id()));
            }
            return view.outputs().isEmpty() ? words(c, y + 6, say(TunerTexts.NO_OUTPUTS)) : y;
        });
    }

    private static MobileTap hears(final AppPage page, final String node) {
        return MobileTap.run(() -> {
            act(page, TunerAction.OUTPUT, node, 0L);
            page.session().tuner().show(Shown.PLAYING);
        });
    }

    /* The network's Soundfoundry Servers, the one listened to marked. */
    private static void servers(final AppPage page, final PortableTunerPayload view) {
        final MobileCanvas c = page.c();
        final float from = head(page, say(TunerTexts.SERVERS));
        scrolled(page, from, page.bottom(), top -> {
            float y = top;
            for (final Named server : view.servers()) {
                y = place(c, y, server.name(), server.id().equals(view.server()), MobileTap.run(() -> {
                    act(page, TunerAction.SERVER, server.id(), 0L);
                    page.session().tuner().show(Shown.LIST);
                }));
            }
            return view.servers().isEmpty() ? words(c, y + 6, say(TunerTexts.NO_SERVER)) : y;
        });
    }

    /* The head of a page opened over the lists: an arrow back and its name; returns where the page starts. */
    private static float head(final AppPage page, final String title) {
        final MobileCanvas c = page.c();
        final Colours k = COLOURS.get();
        final float y = page.top() + 3;
        c.glyph(MobileGlyphs.BACK, 5, y + 1.5F, k.text(), 1);
        c.press(0, y - 3, 20, 15, MobileTap.BACK);
        c.text(c.fit(title, c.width() - 24, MobileCanvas.NORMAL), 14, y, k.text(), MobileCanvas.NORMAL, Align.LEFT,
                true);
        return y + 15;
    }

    /* A computer or a server, one of those chosen from, with a tick by the one it is; returns where the next goes. */
    private static float place(final MobileCanvas c, final float y, final String name, final boolean on,
                               final MobileTap tap) {
        final Colours k = COLOURS.get();
        c.text(c.fit(name, c.width() - 2 * SIDE - 12, MobileCanvas.SMALL), SIDE, y + 4, on ? k.orange() : k.text(),
                MobileCanvas.SMALL);
        if (on) {
            c.glyph(KEPT, c.width() - SIDE - 6, y + 5, k.orange(), 1);
        }
        c.rect(SIDE, y + 14, c.width() - 2 * SIDE, 0.5F, k.track());
        c.press(0, y, c.width(), 15, tap);
        return y + 15;
    }

    /* A page from {@code from} to {@code foot}, scrolled as far as what {@code drawn} draws of it goes. */
    private static void scrolled(final AppPage page, final float from, final float foot, final IPart drawn) {
        final MobileScroll scroll = page.session().scrolling();
        final float down = scroll.at(MotionClock.now());
        final float[] end = new float[1];
        page.c().clipped(0, from, page.width(), foot - from, () -> end[0] = drawn.from(from + 1 - down));
        scroll.limit(end[0] + down - foot, page.frame().model().system().family() == MobileFamily.QOS
                && !MotionClock.reduced());
    }

    /* What the last thing done came to, on a slip over the foot. */
    private static void toast(final MobileCanvas c, final String said, final float foot) {
        final Colours k = COLOURS.get();
        final List<String> lines = c.wrap(said, c.width() - 26, MobileCanvas.SMALL);
        final float h = lines.size() * 8 + 5;
        c.rounded(6, foot - h - 3, c.width() - 12, h, 3, k.track(), null);
        for (int n = 0; n < lines.size(); n++) {
            c.text(lines.get(n), c.width() / 2.0F, foot - h + n * 8, k.text(), MobileCanvas.SMALL, Align.CENTRE,
                    false);
        }
    }

    private static float words(final MobileCanvas c, final float top, final String said) {
        float y = top;
        for (final String line : c.wrap(said, c.width() - 4 * SIDE, MobileCanvas.SMALL)) {
            c.text(line, c.width() / 2.0F, y, COLOURS.get().dim(), MobileCanvas.SMALL, Align.CENTRE, false);
            y += 9;
        }
        return y;
    }

    private static void cover(final AppPage page, final Song song, final float x, final float y, final float size) {
        TunerCovers.draw(page.c(), page.device(), song, x, y, size);
    }

    private static float share(final AppPage page, final Song song) {
        return song.millis() <= 0L ? 0.0F : Math.min(1.0F, (float) PortableApps.tunerPosition(page.device())
                / song.millis());
    }

    /* The device, as it calls itself where its music is heard. */
    private static String here(final AppPage page) {
        return say(page.frame().model().kind() == PortableKind.TABLET ? TunerTexts.THIS_TABLET
                : TunerTexts.THIS_PHONE);
    }

    private static MobileTap shows(final AppPage page, final Shown what) {
        return MobileTap.run(() -> {
            page.session().tuner().show(what);
            page.session().scrolling().top();
        });
    }

    private static MobileTap does(final AppPage page, final TunerAction action, final String ref, final long amount) {
        return MobileTap.run(() -> act(page, action, ref, amount));
    }

    private static void act(final AppPage page, final TunerAction action, final String ref, final long amount) {
        page.send(PortableActionPayload.texted(page.device(), Action.TUNER, action.serializedName(), ref, amount));
    }

    private static String time(final long millis) {
        return GalleryViewer.time(millis);
    }

    private static String say(final TextKey key) {
        return MobileTexts.say(key);
    }

    /** A part of a page drawn from {@code top} down, which says where it ends. */
    @FunctionalInterface
    private interface IPart {
        float from(float top);
    }

    /** Soundfoundry's colours, as the palette above names them. */
    private record Colours(int ground, int panel, int orange, int text, int dim, int track, int good) {
    }
}
