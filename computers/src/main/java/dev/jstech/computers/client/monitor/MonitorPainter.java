/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.monitor;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.os.OffscreenDesktop;
import dev.jstech.computers.client.os.ShellViews;
import dev.jstech.computers.client.term.TermFace;
import dev.jstech.computers.client.term.TermPalette;
import dev.jstech.computers.client.term.TermText;
import dev.jstech.computers.gui.MonitorGlass;
import dev.jstech.computers.gui.layout.CommandPromptLayout;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.monitor.IMonitorPicture;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.operation.payload.DesktopFilesPayload;
import dev.jstech.computers.operation.payload.DesktopWindowsPayload;
import dev.jstech.computers.operation.payload.RequestFaceListingPayload;
import dev.jstech.computers.operation.payload.UiWindowPayload;
import dev.jstech.computers.operation.payload.WireLine;
import dev.jstech.computers.os.OpenWindow;
import dev.jstech.computers.os.OsMotions;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.VramLedger;
import dev.jstech.computers.program.cli.CliStyle;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.live.LiveGraphics;
import dev.jstech.core.client.motion.MotionClock;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.motion.MotionKinds;
import dev.jstech.core.moving.MovingStructures;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * Draws what a monitor's face shows from the server's description of it, into the picture the world shows: the glass
 * of the machine's own screen, at the glass's own size.
 *
 * <p>A desktop is the machine's own desktop drawn with no screen open, with the windows the machine has open; a
 * screen of text or a console is drawn in the inks of the terminals. Whatever the tube does to the colours is done
 * after, to the whole picture.
 */
@PaletteHolder
public final class MonitorPainter {

    /** The inks of a text screen on a monitor's face. */
    private static final Palette<Inks> INKS = Palettes.declare(JsComputers.MODID, "monitor/picture", new Inks(
            0xFF000000, 0xFFFFFFFF, 0xFFC0C0C0, 0xFF808080, 0xFF55FF55, 0xFFFF5555, 0xFFC0C0C0, 0xFF000000,
            0xFFFFFF55));
    private static final int ROW = 10;
    private static final int MARGIN = 6;
    /* What a monitor's glass keeps clear round itself, which an area for the desktop leaves for it. */
    private static final int GLASS_SIDES = MonitorGlass.BESIDE;
    private static final int GLASS_ENDS = MonitorGlass.ABOVE_AND_BELOW;
    /*
     * A desktop drawn for a face goes once it has not been drawn for this many ticks: out of sight, not merely waiting
     * its turn, since a face let go while still in sight was built again at every picture, its windows lost and its
     * machine asked what its desktop holds each time.
     */
    private static final long UNSEEN_TICKS = 100L;
    /* The desktops drawn for faces at once, past which the first made go: far past what a room of screens shows. */
    private static final int MOST_KEPT = 512;
    /* How often a face asks again what its desktop holds, in ticks: every five seconds. */
    private static final long LISTING_EVERY = 100L;
    private static final Map<BlockPos, Shown> DESKTOPS = new LinkedHashMap<>() {
        @Override
        protected boolean removeEldestEntry(final Map.Entry<BlockPos, Shown> eldest) {
            return size() > MOST_KEPT;
        }
    };

    private MonitorPainter() {
    }

    /** Draws {@code picture}, the face of the monitor at {@code monitor}, into an area of that size. */
    public static void paint(final GuiGraphics g, final int width, final int height, final IMonitorPicture picture,
                             final BlockPos monitor, final float partialTick) {
        final Inks inks = INKS.get();
        g.fill(0, 0, width, height, inks.ground());
        // A touch monitor whose screen the player's game holds shows that screen, live under the finger.
        if (TouchScreens.paint(g, monitor, partialTick)) {
            return;
        }
        if (!(picture instanceof IMonitorPicture.Session)) {
            SessionFaces.forget(monitor);
        }
        switch (picture) {
            case IMonitorPicture.Dark dark -> {
                // The glass with nothing on it is the ground already laid.
            }
            case IMonitorPicture.Console console -> console(g, width, height, console, inks);
            case IMonitorPicture.Desktop desktop -> desktop(g, width, height, desktop, monitor, partialTick);
            // A session is drawn by the very screen it opens, so the face is what a player at it sees.
            case IMonitorPicture.Session session -> SessionFaces.paint(g, width, session, monitor, partialTick);
        }
    }

    /**
     * The monitor's own menu, on dark glass, saying it has no signal for want of video memory: what it needs, what is
     * free, and that it lights when the card has room.
     */
    public static void outOfVideoMemory(final GuiGraphics g, final int width, final int height, final long needKb,
                                        final long freeKb) {
        final Inks inks = INKS.get();
        final Font font = Minecraft.getInstance().font;
        g.fill(0, 0, width, height, inks.ground());
        final String title = GameText.resolve(MonitorPaintTexts.NO_VRAM_TITLE);
        final String need = GameText.resolve(MonitorPaintTexts.NO_VRAM_NEED.with(VramLedger.label(needKb),
                VramLedger.label(freeKb)));
        final String wait = GameText.resolve(MonitorPaintTexts.NO_VRAM_WAIT);
        final int boxW = Math.min(width - 2 * MARGIN, Math.max(font.width(need), font.width(wait)) + 4 * MARGIN);
        final int boxH = ROW * 4;
        final int bx = (width - boxW) / 2;
        final int by = (height - boxH) / 2;
        g.fill(bx, by, bx + boxW, by + boxH, inks.pickedText());
        Draw.outline(g, bx, by, boxW, boxH, inks.dim());
        Draw.textCentered(g, font, title, width / 2, by + MARGIN, inks.title());
        Draw.textCentered(g, font, need, width / 2, by + MARGIN + ROW + 2, inks.plain());
        Draw.textCentered(g, font, wait, width / 2, by + MARGIN + 2 * ROW + 2, inks.dim());
    }

    /**
     * The monitor's own menu, on dark glass, saying it has no signal for want of a computer, and the rule it hangs from
     * one by: the nearest, against it or at the end of its era's peripheral cable, up to how far that cable reaches.
     * A monitor with no computer only said NO SIGNAL when clicked, and nothing on its glass.
     */
    public static void noComputer(final GuiGraphics g, final int width, final int height, final Era era,
                                  final int reach) {
        final Inks inks = INKS.get();
        final Font font = Minecraft.getInstance().font;
        g.fill(0, 0, width, height, inks.ground());
        // Inside what the glass shows: the picture runs past it on every side.
        final int boxW = width - 2 * GLASS_SIDES - 2 * MARGIN;
        final List<FormattedCharSequence> rule = font.split(GameText.component(MonitorPaintTexts.NO_COMPUTER_RULE),
                boxW - 2 * MARGIN);
        final List<FormattedCharSequence> reaches = font.split(GameText.component(
                MonitorPaintTexts.NO_COMPUTER_REACH.with(era.text(), reach)), boxW - 2 * MARGIN);
        final int boxH = ROW * (1 + rule.size() + reaches.size()) + 2 * MARGIN;
        final int bx = (width - boxW) / 2;
        final int by = Math.max(GLASS_ENDS, (height - boxH) / 2);
        g.fill(bx, by, bx + boxW, by + boxH, inks.pickedText());
        Draw.outline(g, bx, by, boxW, boxH, inks.dim());
        int y = by + MARGIN;
        Draw.text(g, font, GameText.resolve(MonitorPaintTexts.NO_SIGNAL), bx + MARGIN, y, inks.bad());
        for (final FormattedCharSequence line : rule) {
            y += ROW;
            Draw.text(g, font, line, bx + MARGIN, y, inks.plain());
        }
        for (final FormattedCharSequence line : reaches) {
            y += ROW;
            Draw.text(g, font, line, bx + MARGIN, y, inks.warn());
        }
    }

    /** The desktop drawn for the face of the monitor at {@code monitor}, or null while it draws none. */
    @Nullable
    public static OffscreenDesktop desktopOf(final BlockPos monitor) {
        final Shown shown = DESKTOPS.get(monitor);
        return shown == null ? null : shown.desktop;
    }

    /** The same, for a screen by its address: a notebook's own glass in the hand has no face in the world. */
    @Nullable
    public static OffscreenDesktop desktopOf(final IHostAddress screen) {
        final BlockPos monitor = screen.blockPos();
        return monitor == null ? null : desktopOf(monitor);
    }

    /**
     * The live desktop of {@code systemId} on that screen, for its installer to stand over; null until the face draws
     * that one, so a machine started from a medium never shows the desktop of the system on its disk behind it.
     */
    @Nullable
    public static OffscreenDesktop liveDesktopOf(final IHostAddress screen, final String systemId) {
        final OffscreenDesktop desktop = desktopOf(screen);
        return desktop != null && desktop.runs(systemId) ? desktop : null;
    }

    /** Hands the face of the monitor at {@code monitor} what its desktop holds, if it still draws a desktop. */
    public static void takeListing(final BlockPos monitor, final DesktopFilesPayload listing) {
        final Shown shown = DESKTOPS.get(monitor);
        if (shown != null) {
            shown.desktop.takeListing(listing);
        }
    }

    /** Hands the game's bus what this answers, once, from the mod's client constructor. */
    public static void listen() {
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, MonitorPainter::onLeave);
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, MonitorPainter::onClientTick);
    }

    public static void onLeave(final ClientPlayerNetworkEvent.LoggingOut event) {
        DESKTOPS.clear();
    }

    /* Lets go of the desktops of faces out of sight; a clock that went back, on another world, lets go of them too. */
    public static void onClientTick(final ClientTickEvent.Post event) {
        final ClientLevel level = Minecraft.getInstance().level;
        if (level != null && !DESKTOPS.isEmpty()) {
            final long now = level.getGameTime();
            DESKTOPS.values().removeIf(shown -> now - shown.paintedAt > UNSEEN_TICKS || now < shown.paintedAt);
        }
    }

    /**
     * A machine at its prompt, in the terminal's own font at the size the open prompt picks for this glass, its rows
     * as far apart as the font is tall: the last lines the console printed, and the prompt under them with its caret.
     */
    private static void console(final GuiGraphics g, final int width, final int height,
                                final IMonitorPicture.Console picture, final Inks inks) {
        // A DOS knows its eighty columns and no more: on a wide screen it is in the middle, as its open prompt is.
        final int glass = picture.platform() == Platform.MC_DOS ? Math.min(width, MonitorGlass.WIDTH) : width;
        final int left = (width - glass) / 2 + CommandPromptLayout.GLASS_LEFT;
        final Font font = Minecraft.getInstance().font;
        final TermFace.Fitted fitted = TermFace.forGlass(
                glass - CommandPromptLayout.GLASS_LEFT - CommandPromptLayout.GLASS_RIGHT_MARGIN,
                CommandPromptLayout.columns(glass, picture.scalePercent()), picture.scalePercent());
        final TermFace face = fitted.face();
        final float scale = fitted.scale();
        final int pitch = Math.max(1, Math.round(face.height() * scale));
        final int rows = Math.max(1, (height - MARGIN * 2) / pitch - 1);
        final List<WireLine> lines = picture.lines();
        int y = MARGIN;
        for (int i = Math.max(0, lines.size() - rows); i < lines.size(); i++) {
            int x = left;
            for (final WireLine.Span span : lines.get(i).spans()) {
                final String text = GameText.resolve(span.text());
                final CliStyle style = CliStyle.byId(span.style());
                final int wide = TermText.width(face, text, scale);
                final int under = TermPalette.under(style, TermPalette.GLASS.get().ground());
                if (under != 0) {
                    g.fill(x, y, x + wide, y + pitch, under);
                }
                TermText.draw(face, g, font, text, x, y, scale, TermPalette.colorOf(style));
                x += wide;
            }
            y += pitch;
        }
        final int prompt = TermPalette.colorOf(CliStyle.PROMPT);
        TermText.draw(face, g, font, picture.prompt(), left, y, scale, prompt);
        // The underline cursor where the next letter goes, blinking to the beat of the system's console.
        if (MotionClock.blinkOn(OsMotions.console(picture.platform()).get().spec(MotionKinds.CARET_BLINK))) {
            final int at = left + TermText.width(face, picture.prompt(), scale);
            g.fill(at, y + pitch - 1, at + Math.max(1, Math.round(face.width() * scale)), y + pitch, prompt);
        }
    }

    /*
     * Whether this player stands near enough the monitor for its machine to answer what its face asks: a face is drawn
     * from further off than it is answered from, and one drawn out there asked every few seconds and was refused each
     * time. Measured as the server measures it, a block short so the two never disagree at the edge.
     */
    private static boolean inReach(final BlockPos monitor) {
        final LocalPlayer player = Minecraft.getInstance().player;
        final double reach = ComputerAccess.GLASS_REACH - 1.0;
        return player != null && player.distanceToSqr(MovingStructures.inWorld(player.level(),
                Vec3.atCenterOf(monitor))) <= reach * reach;
    }

    private static void desktop(final GuiGraphics g, final int width, final int height,
                                final IMonitorPicture.Desktop picture, final BlockPos monitor,
                                final float partialTick) {
        Shown shown = DESKTOPS.get(monitor);
        if (shown == null || !shown.matches(picture)) {
            shown = new Shown(picture, new OffscreenDesktop(picture.host(), IHostAddress.of(monitor), picture.osId(),
                    picture.desktopId(), picture.ramTotalMb(), picture.ramReservedMb()));
            DESKTOPS.put(monitor.immutable(), shown);
        }
        final int programs = OffscreenDesktop.programsGeneration();
        final boolean windowsMoved = !picture.windows().equals(shown.windows) || picture.workspace() != shown.workspace;
        /*
         * What the desktop holds is asked for when the face is made, when its windows change (a player leaving the
         * machine changes them) and every few seconds while it is drawn, for a folder made or a program pinned there.
         */
        final long now = Minecraft.getInstance().level == null ? 0L : Minecraft.getInstance().level.getGameTime();
        shown.paintedAt = now;
        // Not for a window moved or a page typed on, which is told several times a second and changes no folder.
        final boolean others = windowsMoved && !programsOf(picture.windows()).equals(programsOf(shown.windows));
        if ((others || now - shown.askedAt >= LISTING_EVERY) && inReach(monitor)) {
            shown.askedAt = now;
            PacketDistributor.sendToServer(new RequestFaceListingPayload(monitor.immutable()));
        }
        // Monitors joined to this one, or broken off it, give the desktop another width, and its windows another room.
        final boolean again = windowsMoved || programs != shown.programs || !picture.programs().equals(shown.running)
                || width != shown.width;
        if (again) {
            shown.width = width;
            shown.desktop.sizeFor(width + GLASS_SIDES, height + GLASS_ENDS);
            shown.programs = programs;
            shown.running = picture.programs();
            final List<OpenWindow> windows = new ArrayList<>(picture.windows().size());
            for (final DesktopWindowsPayload.WireWindow window : picture.windows()) {
                windows.add(window.toOpenWindow());
            }
            shown.desktop.showWindows(windows, picture.workspace(), picture.programs());
            shown.windows = picture.windows();
            shown.workspace = picture.workspace();
        }
        if (again || !picture.terminals().equals(shown.terminals)) {
            shown.terminals = picture.terminals();
            for (final IMonitorPicture.Terminal terminal : picture.terminals()) {
                ShellViews.mirror(picture.host(), terminal.number(), terminal.wiped(), terminal.lines(),
                        terminal.prompt());
            }
        }
        /*
         * The desktop lays itself out round a monitor's glass on the area it is given, as it does on the game's window;
         * the area is made just big enough for the whole glass, and moved so the glass falls on the picture.
         */
        final int areaWidth = width + GLASS_SIDES;
        final int areaHeight = height + GLASS_ENDS;
        if (g instanceof LiveGraphics live) {
            live.shift(-GLASS_SIDES / 2, -GLASS_ENDS / 2);
        }
        shown.desktop.paint(g, areaWidth, areaHeight, Integer.MIN_VALUE / 2, Integer.MIN_VALUE / 2, partialTick);
    }

    /* Which programs have the windows, whatever is in them and wherever they stand. */
    private static List<String> programsOf(final List<DesktopWindowsPayload.WireWindow> windows) {
        return windows.stream().map(DesktopWindowsPayload.WireWindow::key).sorted().toList();
    }

    /** A desktop drawn for a face, the identity it was made for, and the layout it shows. */
    private static final class Shown {

        private final IMonitorPicture.Desktop made;
        private final OffscreenDesktop desktop;
        private List<DesktopWindowsPayload.WireWindow> windows = List.of();
        private List<UiWindowPayload> running = List.of();
        private List<IMonitorPicture.Terminal> terminals = List.of();
        private int workspace = -1;
        /** How wide the picture its windows were last laid out on was. */
        private int width;
        /** Which hands this client's programs were in when the windows were last shown. */
        private int programs = -1;
        /** The game time what the desktop holds was last asked for; long ago for a face just made. */
        private long askedAt = Long.MIN_VALUE / 2;
        /** The game time the face was last drawn at. */
        private long paintedAt;

        private Shown(final IMonitorPicture.Desktop made, final OffscreenDesktop desktop) {
            this.made = made;
            this.desktop = desktop;
        }

        /* The same machine, system, desktop and memory: the same desktop, whatever windows it has open. */
        private boolean matches(final IMonitorPicture.Desktop other) {
            return made.host().equals(other.host()) && made.osId().equals(other.osId())
                    && made.desktopId().equals(other.desktopId()) && made.ramTotalMb() == other.ramTotalMb()
                    && made.ramReservedMb() == other.ramReservedMb();
        }
    }

    private record Inks(int ground, int title, int plain, int dim, int good, int bad, int pickedBar,
                        int pickedText, int warn) {
    }
}
