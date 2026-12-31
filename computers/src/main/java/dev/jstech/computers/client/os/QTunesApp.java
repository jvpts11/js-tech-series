/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.client.HostMemory;
import dev.jstech.computers.client.audio.SoundfoundryStates;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.RequestSettingsPayload;
import dev.jstech.computers.operation.payload.SoundfoundryActionPayload;
import dev.jstech.computers.operation.payload.SoundfoundryStatePayload;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.ScrollBar;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * qTunes, Quince's music player (computers/docs/design/quince.md): the machine's songs in its library, with the song
 * playing over them and the buttons that go back, play and go on. What plays is the machine's own player, the one every
 * music program on it shares, so qTunes and any other player at the same machine show the same song.
 */
@TextHolder
final class QTunesApp implements IDesktopApp {

    private final IHostAddress host;
    /** The row picked in the library. */
    private int picked = -1;
    private int scroll;
    private long lookedAt;
    private long lastClickAt;
    /* Where the controls and the library were last drawn. */
    private int controlsX;
    private int controlsY;
    private int listY;
    private int listX;
    private int sourcesW;
    /*
     * The Import button's place, and the song being imported with when it started, or null for none: the song itself,
     * since the library may change while it goes on and another stand in its row.
     */
    private int importX;
    @Nullable
    private SoundfoundryStatePayload.Song importing;
    private long importStartedAt;
    private boolean importAltivec;

    private static final TextKey LIBRARY = TextKey.of("jsc.quince.qtunes.library", "Library");
    private static final TextKey PARTY_SHUFFLE = TextKey.of("jsc.quince.qtunes.party_shuffle", "Party Shuffle");
    private static final TextKey RECENTLY_ADDED = TextKey.of("jsc.quince.qtunes.recently_added", "Recently Added");
    private static final List<TextKey> SOURCES = List.of(LIBRARY, PARTY_SHUFFLE, RECENTLY_ADDED);
    private static final TextKey NAME = TextKey.of("jsc.quince.qtunes.name", "Name");
    private static final TextKey TIME = TextKey.of("jsc.quince.qtunes.time", "Time");
    private static final TextKey ARTIST = TextKey.of("jsc.quince.qtunes.artist", "Artist");
    private static final TextKey ALBUM = TextKey.of("jsc.quince.qtunes.album", "Album");
    private static final TextKey NOTHING = TextKey.of("jsc.quince.qtunes.nothing", "No songs on this computer yet.");
    private static final TextKey NO_CARD = TextKey.of("jsc.quince.qtunes.no_card", "This computer has no sound card");
    /* How wide the sources' column stands: its longest name, "Recently Added", and its edges. */
    private static final int SOURCES_W = 86;
    private static final long LOOK_EVERY = 1000L;
    private static final long DOUBLE_CLICK = 300L;
    private static final int ROW = 11;
    private static final int TOP_H = 30;
    private static final int BUTTON = 13;
    private static final TextKey IMPORT = TextKey.of("jsc.quince.qtunes.import", "Import");
    private static final TextKey IMPORTING = TextKey.of("jsc.quince.qtunes.importing", "Importing \"%s\"");
    private static final TextKey IMPORT_SPEED = TextKey.of("jsc.quince.qtunes.import_speed", "%sx, %s left");
    /*
     * How many times as fast as it plays a song is imported, in hundredths: a PowerPC with AltiVec encodes four
     * samples at a time, so four times as fast.
     */
    private static final int IMPORT_HUNDREDTHS = 365;
    private static final int ALTIVEC_TIMES = 4;
    private static final int IMPORT_W = 40;
    /** The songs each machine has imported while this client runs, by title, which the library marks. */
    private static final Map<IHostAddress, Set<String>> IMPORTED = HostMemory.ofAll();

    QTunesApp(final IHostAddress host) {
        this.host = host;
        // The machine says whether its processor has AltiVec, which sets how fast a song imports.
        PacketDistributor.sendToServer(new RequestSettingsPayload(host));
    }

    @Override
    public String title() {
        return QuinceAboutApp.programName("qtunes");
    }

    @Override
    public int defaultWidth() {
        return 370;
    }

    @Override
    public int defaultHeight() {
        return 170;
    }

    @Override
    public void shares(final SharedFields fields) {
        fields.number("song", () -> this.picked, told -> this.picked = told)
                .number("scroll", () -> this.scroll, told -> this.scroll = Math.max(0, told));
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mouseX, final int mouseY, final float partialTick) {
        look();
        final QuinceLook.Colours c = QuinceLook.PULP.colours();
        final SoundfoundryStates.Known known = SoundfoundryStates.of(this.host);
        final List<SoundfoundryStatePayload.Song> songs = known == null ? List.of() : known.songs();
        final SoundfoundryStatePayload state = known == null ? null : known.state();
        // The controls and the song playing, in its lit box.
        this.controlsX = x + 8;
        this.controlsY = y + 8;
        final boolean playing = state != null && state.status() == SoundfoundryStatePayload.PLAYING;
        for (int k = 0; k < 3; k++) {
            final int cx = this.controlsX + k * (BUTTON + 4);
            QuinceArt.disc(g, cx + BUTTON / 2, this.controlsY + BUTTON / 2, BUTTON / 2, c.frame(), 0);
            QuinceArt.disc(g, cx + BUTTON / 2, this.controlsY + BUTTON / 2, BUTTON / 2 - 1, c.button(), 0);
            final String mark = k == 0 ? "|<" : k == 1 ? (playing ? "||" : ">") : ">|";
            Draw.textCentered(g, font, mark, cx + BUTTON / 2, this.controlsY + 3, c.ink());
        }
        final int lcdX = x + 70;
        final int lcdW = width - 140;
        QuinceArt.roundRect(g, lcdX, y + 3, lcdX + lcdW, y + TOP_H - 4, 4, c.frame());
        QuinceArt.roundRect(g, lcdX + 1, y + 4, lcdX + lcdW - 1, y + TOP_H - 5, 3, c.defaultTop());
        final SoundfoundryStatePayload.Song now = current(songs, state);
        this.importX = x + width - IMPORT_W - 6;
        renderImport(g, font, c, songs, y);
        if (this.importing != null) {
            renderImportProgress(g, font, c, songs, lcdX, lcdW, y);
        } else if (now != null) {
            Draw.textCentered(g, font, clip(font, now.title(), lcdW - 8), lcdX + lcdW / 2, y + 6,
                    c.ink());
            Draw.textCentered(g, font, clip(font, now.artist(), lcdW - 8), lcdX + lcdW / 2, y + 15,
                    c.ink());
        } else if (state != null && !state.device()) {
            // With nothing to play through, the box says so, or Play would seem to do nothing at all.
            Draw.textCentered(g, font, clip(font, GameText.resolve(NO_CARD), lcdW - 8), lcdX + lcdW / 2, y + 10,
                    c.ink());
        } else {
            QuinceArt.fruit(g, QuinceLook.PULP, lcdX + lcdW / 2 - 5, y + 8, false);
        }
        // The sources down the left, the library picked.
        this.sourcesW = SOURCES_W;
        final int top = y + TOP_H;
        g.fill(x, top, x + this.sourcesW, y + height, c.sidebar());
        g.fill(x + this.sourcesW, top, x + this.sourcesW + 1, y + height, c.shade());
        for (int i = 0; i < SOURCES.size(); i++) {
            final int sy = top + 3 + i * ROW;
            if (i == 0 || i == 1 && state != null && state.shuffle()) {
                g.fill(x + 1, sy - 1, x + this.sourcesW - 1, sy + ROW - 1, c.select());
            }
            Draw.text(g, font, GameText.resolve(SOURCES.get(i)), x + 4, sy, c.ink());
        }
        // The library: the songs, the one playing marked.
        this.listX = x + this.sourcesW + 1;
        final int lw = width - this.sourcesW - 1;
        g.fill(this.listX, top, this.listX + lw, top + ROW, c.face());
        final int timeX = this.listX + lw * 38 / 100;
        final int artistX = timeX + 32;
        final int albumX = artistX + (this.listX + lw - artistX) / 2;
        Draw.text(g, font, GameText.resolve(NAME), this.listX + 3, top + 2, c.ink());
        Draw.text(g, font, GameText.resolve(TIME), timeX, top + 2, c.ink());
        Draw.text(g, font, GameText.resolve(ARTIST), artistX, top + 2, c.ink());
        Draw.text(g, font, GameText.resolve(ALBUM), albumX, top + 2, c.ink());
        this.listY = top + ROW;
        if (songs.isEmpty()) {
            Draw.text(g, font, GameText.resolve(NOTHING), this.listX + 4, this.listY + 4, c.dim());
            return;
        }
        final int rows = Math.max(1, (y + height - this.listY) / ROW);
        this.scroll = Math.max(0, Math.min(this.scroll, Math.max(0, songs.size() - rows)));
        for (int i = 0; i < rows && this.scroll + i < songs.size(); i++) {
            final int index = this.scroll + i;
            final SoundfoundryStatePayload.Song song = songs.get(index);
            final int ry = this.listY + i * ROW;
            final boolean lit = index == this.picked;
            g.fill(this.listX, ry, this.listX + lw, ry + ROW, lit ? c.select() : i % 2 == 0 ? c.light() : c.track());
            final int ink = lit ? c.selectInk() : song.present() ? c.ink() : c.dim();
            if (IMPORTED.getOrDefault(this.host, Set.of()).contains(song.title())) {
                Draw.text(g, font, "v", this.listX + 2, ry + 2, lit ? c.selectInk() : c.select());
            }
            Draw.text(g, font, clip(font, song.title(), timeX - this.listX - 14), this.listX + 10,
                    ry + 2, ink);
            Draw.text(g, font, minutes(song.millis()), timeX, ry + 2, ink);
            Draw.text(g, font, clip(font, song.artist(), albumX - artistX - 8), artistX, ry + 2,
                    ink);
            Draw.text(g, font, clip(font, song.album(), this.listX + lw - albumX - 2 - ScrollBar.BESIDE), albumX,
                    ry + 2, ink);
        }
        ScrollBar.beside(g, c.face(), c.dim(), this.listX + lw, this.listY, rows * ROW, this.scroll, rows,
                songs.size(), to -> this.scroll = to);
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        if (mouseX >= this.importX && mouseX < this.importX + IMPORT_W && mouseY < this.controlsY + TOP_H - 8) {
            startImport();
            return;
        }
        if (mouseY >= this.controlsY && mouseY < this.controlsY + BUTTON) {
            // On a button only: the room left of the first and the gaps between them press nothing.
            final double off = mouseX - this.controlsX;
            final int k = off < 0 || off % (BUTTON + 4) >= BUTTON ? -1 : (int) (off / (BUTTON + 4));
            if (k == 0) {
                send(SoundfoundryActionPayload.PREVIOUS, 0);
            } else if (k == 1) {
                final SoundfoundryStates.Known known = SoundfoundryStates.of(this.host);
                final boolean playing = known != null
                        && known.state().status() == SoundfoundryStatePayload.PLAYING;
                send(playing ? SoundfoundryActionPayload.PAUSE : SoundfoundryActionPayload.PLAY,
                        playing || this.picked < 0 ? -1 : this.picked);
            } else if (k == 2) {
                send(SoundfoundryActionPayload.NEXT, 0);
            }
            return;
        }
        if (mouseX < this.listX && mouseY >= this.listY - ROW + 3 + ROW && mouseY < this.listY - ROW + 3 + 2 * ROW) {
            // Party Shuffle plays the library in no order, as the real one mixed it.
            send(SoundfoundryActionPayload.SHUFFLE, 0);
            return;
        }
        if (mouseX >= this.listX && mouseY >= this.listY) {
            final int index = this.scroll + (int) ((mouseY - this.listY) / ROW);
            final long now = Util.getMillis();
            if (index == this.picked && now - this.lastClickAt < DOUBLE_CLICK) {
                send(SoundfoundryActionPayload.PLAY, index);
            }
            this.picked = index;
            this.lastClickAt = now;
        }
    }

    @Override
    public boolean mouseScrolled(final double delta) {
        this.scroll = Math.max(0, this.scroll - (int) Math.signum(delta));
        return true;
    }

    /* The Import button: a diamond with a cross in it over its name. */
    private void renderImport(final GuiGraphics g, final Font font, final QuinceLook.Colours c,
                              final List<SoundfoundryStatePayload.Song> songs, final int y) {
        final int cx = this.importX + IMPORT_W / 2;
        QuinceArt.disc(g, cx, y + 9, 7, c.frame(), 0);
        QuinceArt.disc(g, cx, y + 9, 6, c.button(), 0);
        g.fill(cx - 3, y + 8, cx + 4, y + 10, c.ink());
        g.fill(cx - 1, y + 6, cx + 2, y + 13, c.ink());
        Draw.textCentered(g, font, GameText.resolve(IMPORT), cx, y + 18, songs.isEmpty() ? c.dim() : c.ink());
    }

    /*
     * The song importing in the lit box: its name, how many times as fast as it plays it goes and the time left, and
     * the bar under them. Once it is in, it is marked in the library and the box shows the player again.
     */
    private void renderImportProgress(final GuiGraphics g, final Font font, final QuinceLook.Colours c,
                                      final List<SoundfoundryStatePayload.Song> songs, final int lcdX,
                                      final int lcdW, final int y) {
        final SoundfoundryStatePayload.Song song = this.importing;
        // A song taken out of the library while it was being imported is imported no further.
        if (song == null || !lists(songs, song)) {
            this.importing = null;
            return;
        }
        final int hundredths = IMPORT_HUNDREDTHS * (this.importAltivec ? ALTIVEC_TIMES : 1);
        final long encoded = (Util.getMillis() - this.importStartedAt) * hundredths / 100L;
        final long length = Math.max(1L, song.millis());
        if (encoded >= length) {
            IMPORTED.computeIfAbsent(this.host, key -> new HashSet<>()).add(song.title());
            this.importing = null;
            return;
        }
        final long leftMillis = (length - encoded) * 100L / hundredths;
        Draw.textCentered(g, font, clip(font, GameText.resolve(IMPORTING.with(song.title())), lcdW - 8),
                lcdX + lcdW / 2, y + 5, c.ink());
        final String speed = hundredths / 100 + "." + hundredths % 100 / 10;
        Draw.textCentered(g, font, GameText.resolve(IMPORT_SPEED.with(speed, minutes(leftMillis))), lcdX + lcdW / 2,
                y + 13, c.ink());
        final int barW = lcdW - 20;
        g.fill(lcdX + 10, y + TOP_H - 9, lcdX + 10 + barW, y + TOP_H - 7, c.shade());
        g.fill(lcdX + 10, y + TOP_H - 9, lcdX + 10 + (int) (barW * encoded / length), y + TOP_H - 7, c.select());
    }

    /* Starts importing the song picked, or the first not yet in, at the speed the machine's processor sets. */
    private void startImport() {
        final SoundfoundryStates.Known known = SoundfoundryStates.of(this.host);
        final List<SoundfoundryStatePayload.Song> songs = known == null ? List.of() : known.songs();
        if (songs.isEmpty() || this.importing != null) {
            return;
        }
        int index = this.picked >= 0 && this.picked < songs.size() ? this.picked : -1;
        final Set<String> done = IMPORTED.getOrDefault(this.host, Set.of());
        for (int i = 0; index < 0 && i < songs.size(); i++) {
            if (!done.contains(songs.get(i).title())) {
                index = i;
            }
        }
        if (index < 0) {
            return;
        }
        this.importing = songs.get(index);
        this.importStartedAt = Util.getMillis();
        this.importAltivec = QuinceSystemProfilerApp.altivec(this.host);
    }

    /** Asks the machine how its player stands, once a second while the window is up. */
    private void look() {
        final long now = Util.getMillis();
        if (FaceReach.due(this.host, this.lookedAt, now, LOOK_EVERY)) {
            this.lookedAt = now;
            send(SoundfoundryActionPayload.LOOK, SoundfoundryStates.revisionOf(this.host));
        }
    }

    private void send(final int action, final int index) {
        PacketDistributor.sendToServer(new SoundfoundryActionPayload(this.host, action, index, 0L, List.of(),
                List.of()));
    }

    @Nullable
    private static SoundfoundryStatePayload.Song current(final List<SoundfoundryStatePayload.Song> songs,
                                                         @Nullable final SoundfoundryStatePayload state) {
        if (state == null || state.status() == SoundfoundryStatePayload.STOPPED || state.current() < 0
                || state.current() >= songs.size()) {
            return null;
        }
        return songs.get(state.current());
    }

    /* Whether the library still has that song, whichever row it stands in now. */
    private static boolean lists(final List<SoundfoundryStatePayload.Song> songs,
                                 final SoundfoundryStatePayload.Song song) {
        for (final SoundfoundryStatePayload.Song one : songs) {
            if (one.path().equals(song.path()) && one.title().equals(song.title())) {
                return true;
            }
        }
        return false;
    }

    /** The text cut to the room it has, with dots where it was cut. */
    private static String clip(final Font font, final String text, final int room) {
        if (font.width(text) <= room) {
            return text;
        }
        return font.plainSubstrByWidth(text, Math.max(0, room - font.width("..."))) + "...";
    }

    private static String minutes(final long millis) {
        final long seconds = millis / 1000L;
        return seconds / 60 + ":" + (seconds % 60 < 10 ? "0" : "") + seconds % 60;
    }
}
