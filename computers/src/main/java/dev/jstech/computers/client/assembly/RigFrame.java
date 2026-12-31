/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.assembly;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.gui.layout.AssemblyGeometry;
import dev.jstech.computers.gui.layout.AssemblyGeometry.Box;
import dev.jstech.computers.gui.layout.AssemblyGeometry.Seat;
import dev.jstech.computers.gui.layout.AssemblyGeometry.SeatKind;
import dev.jstech.computers.hardware.RigPower;
import dev.jstech.core.jstechseries.theme.client.JsTechTheme;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * A Mining Computer's frame as its assembly screen shows it, from its front and with its three decks as the machine
 * has them: the cards standing on their risers, the board joined to each riser by its USB cable, and the four places
 * for supplies, each card's power running down to the supply that feeds it in that supply's colour.
 */
@PaletteHolder
public final class RigFrame {

    /* Each era's frame: its bars and their shaded side, what is seen through it, a supply's place and the board. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "screen/rig_frame",
            new Colours(0xFFA8804E, 0xFF7E5C34, 0xFF0A1428, 0xFF0E1C38, 0xFF16351F,
                    0xFF9AA0AA, 0xFF5C626C, 0xFF0B0D11, 0xFF101216, 0xFF15171B,
                    0xFF3C3F46, 0xFF101114, 0xFF1A1C20, 0xFF101216, 0xFF15171B,
                    0xFF3A5668, 0xFF1A2630, 0xFF0A1218, 0xFF0C161D, 0xFF101A22,
                    0xFF0A0B0D, 0xFF000000, 0xFFF0F2F6, 0xFF8A929E));
    private static final float CARD_HEIGHT = 24f;
    private static final int POST = 3;
    /* From the frame's top: the rails of its decks, the cables' runs, and the board. */
    private static final int[] RAILS = {1, 53, 92};
    private static final int UNDER_RISERS = 48;
    private static final int POWER_RUN = 88;
    private static final int INTO_SUPPLY = 97;
    private static final int USB_RUN = 56;
    private static final int USB_LANES = 6;
    private static final int BOARD_Y = 62;
    private static final int BOARD_X = 8;
    private static final int BOARD_W = 118;
    private static final int BOARD_H = 28;
    private static final int PORTS_X = 6;
    private static final int PORTS_W = 104;
    private static final int SEAT = 16;
    private static final int MIDDLE = 8;

    private RigFrame() {
    }

    /** What stands on the rig, for its screen: its risers and cards, how its supplies share them, whether it runs. */
    public record Shown(List<Boolean> risers, List<@Nullable ResourceLocation> cards, List<Boolean> supplies,
                        RigPower power, boolean running, boolean board) {

        /** Whether the card on riser {@code k} is lit: it is there, the rig runs and its supply gives. */
        boolean lit(final int k) {
            return running && cards.get(k) != null && power.feeds(k);
        }
    }

    /** Draws the frame, its decks and its cables, under the seats, the window's corner at ({@code x}, {@code y}). */
    public static void draw(final GuiGraphics g, final int x, final int y, final AssemblyGeometry geo, final Era era,
                            final Shown shown) {
        final Look look = PALETTE.get().of(era);
        final Box frame = geo.rigFrame();
        final int left = x + frame.x();
        final int top = y + frame.y();
        final int right = left + frame.w();
        g.fill(left, top, right, top + frame.h(), look.shade());
        g.fill(left + 1, top + 1, right - 1, top + frame.h() - 1, look.bay());
        for (final int post : new int[] {left + 1, right - POST - 1}) {
            g.fill(post, top + 1, post + POST, top + frame.h() - 1, look.bar());
            g.fill(post + 1, top + 1, post + 2, top + frame.h() - 1, look.shade());
        }
        for (final int rail : RAILS) {
            g.fill(left + POST + 1, top + rail, right - POST - 1, top + rail + 2, look.bar());
            g.fill(left + POST + 1, top + rail + 2, right - POST - 1, top + rail + 3, look.shade());
        }
        for (int place = 0; place < RigPower.PLACES; place++) {
            final Box at = geo.rigSupply(place);
            g.fill(x + at.x(), y + at.y(), x + at.x() + at.w(), y + at.y() + at.h(), look.place());
            g.fill(x + at.x(), y + at.y(), x + at.x() + at.w(), y + at.y() + 1, look.shade());
            final boolean gives = shown.running() && shown.supplies().get(place) && shown.power().works(place);
            g.fill(x + at.x(), y + at.y(), x + at.x() + 2, y + at.y() + at.h(),
                    gives || !shown.running() && shown.supplies().get(place) ? RigColours.feed(place)
                            : RigColours.dark());
        }
        power(g, x, top, geo, shown);
        if (shown.board()) {
            g.fill(left + BOARD_X, top + BOARD_Y, left + BOARD_X + BOARD_W, top + BOARD_Y + BOARD_H,
                    PALETTE.get().edge());
            g.fill(left + BOARD_X + 1, top + BOARD_Y + 1, left + BOARD_X + BOARD_W - 1, top + BOARD_Y + BOARD_H - 1,
                    look.board());
            usb(g, x, left, top, geo, shown);
        }
    }

    /**
     * Draws over the seats what the frame shows of them: each card standing on its riser, the riser's lamp in the
     * colour of the supply that feeds it, and on each supply's place its watts and how much of them it gives.
     */
    public static void drawOver(final GuiGraphics g, final Font font, final int x, final int y,
                                final AssemblyGeometry geo, final Shown shown) {
        final Colours c = PALETTE.get();
        for (final Seat seat : geo.seats(SeatKind.RISER)) {
            final int k = seat.index();
            final ResourceLocation card = shown.cards().get(k);
            if (card != null) {
                AssemblyPainter.drawStandingCard(g, x + seat.x() + MIDDLE, y + seat.y() - 1, CARD_HEIGHT, card);
            }
            g.fill(x + seat.x() - 1, y + seat.y() + SEAT, x + seat.x() + SEAT + 1, y + seat.y() + SEAT + 1,
                    shown.lit(k) ? RigColours.feed(shown.power().feeder(k)) : RigColours.dark());
        }
        for (int place = 0; place < RigPower.PLACES; place++) {
            if (!shown.supplies().get(place)) {
                continue;
            }
            final Box at = geo.rigSupply(place);
            final int end = x + at.x() + at.w();
            final boolean gives = shown.power().works(place);
            final int watts = shown.power().tops().get(place);
            final String said = watts == 0 ? "--" : watts < 10_000 ? Integer.toString(watts) : watts / 1_000 + "K";
            small(g, font, said, end, y + at.y() + 3, gives ? c.ink() : c.dim());
            small(g, font, "W", end, y + at.y() + 11, c.dim());
            final int from = x + at.x() + 4;
            final int wide = at.w() - 7;
            g.fill(from, y + at.y() + 23, from + wide, y + at.y() + 26, c.trough());
            if (gives && watts > 0) {
                final int filled = Math.clamp(Math.round((float) wide * shown.power().loads().get(place) / watts), 1,
                        wide);
                g.fill(from, y + at.y() + 23, from + filled, y + at.y() + 26, RigColours.feed(place));
            }
        }
    }

    /** Writes {@code word} small on the frame at ({@code x}, {@code y}), on a plate that keeps the cables off it. */
    public static void caption(final GuiGraphics g, final Font font, final String word, final int x, final int y,
                               final Era era) {
        g.fill(x - 1, y - 1, x + Math.round(font.width(word) * JsTechTheme.small()) + 1, y + 7,
                PALETTE.get().of(era).bay());
        JsTechTheme.textS(g, font, word, x, y, PALETTE.get().dim());
    }

    /* Each card's power, from the riser it stands on down past the board to the supply that feeds it. */
    private static void power(final GuiGraphics g, final int x, final int top, final AssemblyGeometry geo,
                              final Shown shown) {
        for (final Seat seat : geo.seats(SeatKind.RISER)) {
            final int k = seat.index();
            final int feeder = shown.power().feeder(k);
            if (shown.cards().get(k) == null || feeder < 0) {
                continue;
            }
            final int colour = shown.power().works(feeder) ? RigColours.feed(feeder) : RigColours.dead(feeder);
            final int from = x + seat.x() + MIDDLE + 5;
            final Box place = geo.rigSupply(feeder);
            final int into = x + place.x() + place.w() / 2 + (k % 2 == 0 ? -3 : 3);
            g.fill(from, top + UNDER_RISERS, from + 1, top + POWER_RUN, colour);
            g.fill(Math.min(from, into), top + POWER_RUN, Math.max(from, into) + 1, top + POWER_RUN + 1, colour);
            g.fill(into, top + POWER_RUN, into + 1, top + INTO_SUPPLY, colour);
        }
    }

    /*
     * The USB cable of each riser that is in, from its port at the board's head: they run as a comb, the ones that go
     * farthest on the lowest lanes, so none crosses another's way down.
     */
    private static void usb(final GuiGraphics g, final int x, final int left, final int top,
                            final AssemblyGeometry geo, final Shown shown) {
        final int risers = geo.risers();
        final int plug = RigColours.plug();
        final int usb = RigColours.usb();
        final List<Integer> lanes = IntStream.range(0, risers).boxed().sorted(Comparator.comparingInt((Integer k) ->
                -Math.abs(left + port(k, risers) - (x + geo.riserX(k) + MIDDLE)))).toList();
        for (int k = 0; k < risers; k++) {
            if (!shown.risers().get(k)) {
                continue;
            }
            final int port = left + port(k, risers);
            final int riser = x + geo.riserX(k) + MIDDLE - 3;
            final int lane = top + USB_RUN + lanes.indexOf(k) % USB_LANES;
            g.fill(port, lane, port + 1, top + BOARD_Y + 3, usb);
            g.fill(Math.min(port, riser), lane, Math.max(port, riser) + 1, lane + 1, usb);
            g.fill(riser, top + UNDER_RISERS - 1, riser + 1, lane, usb);
            g.fill(port - 1, top + BOARD_Y + 1, port + 2, top + BOARD_Y + 4, plug);
            g.fill(port, top + BOARD_Y + 1, port + 1, top + BOARD_Y + 3, usb);
        }
    }

    /* Where riser {@code k}'s port is along the board, from the frame's left. */
    private static int port(final int k, final int risers) {
        return BOARD_X + PORTS_X + k * PORTS_W / Math.max(1, risers - 1);
    }

    /* A few small figures ending at {@code right}. */
    private static void small(final GuiGraphics g, final Font font, final String text, final int right, final int y,
                              final int colour) {
        JsTechTheme.textS(g, font, text, right - Math.round(font.width(text) * JsTechTheme.small()), y, colour);
    }

    /* One era's frame. */
    private record Look(int bar, int shade, int bay, int place, int board) {
    }

    private record Colours(int oakBar, int oakShade, int oakBay, int oakPlace, int oakBoard,
                           int aluminiumBar, int aluminiumShade, int aluminiumBay, int aluminiumPlace,
                           int aluminiumBoard, int blackBar, int blackShade, int blackBay, int blackPlace,
                           int blackBoard, int exaBar, int exaShade, int exaBay, int exaPlace, int exaBoard, int edge,
                           int trough, int ink, int dim) {

        Look of(final Era era) {
            if (era.isAtLeast(HardwareEra.EXA)) {
                return new Look(exaBar, exaShade, exaBay, exaPlace, exaBoard);
            }
            if (era.isAtLeast(HardwareEra.ADVANCED)) {
                return new Look(blackBar, blackShade, blackBay, blackPlace, blackBoard);
            }
            return era.isAtLeast(HardwareEra.STANDARD)
                    ? new Look(aluminiumBar, aluminiumShade, aluminiumBay, aluminiumPlace, aluminiumBoard)
                    : new Look(oakBar, oakShade, oakBay, oakPlace, oakBoard);
        }
    }
}
