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
import dev.jstech.computers.operation.payload.portable.PortableActionPayload;
import dev.jstech.computers.operation.payload.portable.PortableActionPayload.Action;
import dev.jstech.computers.portable.MobileSystem;
import dev.jstech.core.client.motion.MotionClock;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * The icons of a portable's home (computers/docs/design/wireless.md), as every family lays them: in rows on as many
 * pages as they take, dragged from side to side, with the dots of the pages under them; coming in from round the screen
 * as the lock lets go, on qOS; and shaking, each with its cross, while they are put in another order.
 */
@PaletteHolder
final class HomeGrid {

    /** The dots of the pages, an icon's cross, its disc and its mark, and the veil over one still on its way. */
    private static final Palette<Colours> COLOURS = Palettes.declare(JsComputers.MODID, "mobile/home",
            new Colours(0xFFFFFFFF, 0x66FFFFFF, 0xE6D8D8DC, 0xFF3A3A3C, 0x9C000000));
    /* How long the icons take to come in, and how far round the screen they come from. */
    static final double COMES_IN = 420.0;
    private static final float FROM_AFAR = 1.3F;
    private static final float FROM_LARGE = 0.7F;
    /* How far an icon shakes, in degrees, and how long a shake takes, in milliseconds. */
    private static final float SHAKES = 2.6F;
    private static final double SHAKE = 260.0;
    private static final float CROSS = 4;
    private static final float DOT = 1.5F;
    /* How far a name may run over its own cell, both sides together, before it is cut. */
    private static final float SPILL = 4;
    /*
     * How far apart two names keep, how far in a row that would have to cut one otherwise, and how far the plate behind
     * a name goes past it on each side.
     */
    private static final float APART = 2.5F;
    private static final float CLOSE = 1.25F;
    private static final float PLATE = 1.5F;

    private HomeGrid() {
    }

    /** Lays {@code tiles} on the home {@code f} shows, as {@code grid} says, each drawn by {@code painter}. */
    static void paint(final MobileCanvas c, final MobileFrame f, final Grid grid, final List<HomeTile> tiles,
                      final IPainter painter) {
        final int rows = Math.max(1, (int) ((grid.bottom() - grid.top()) / grid.pitch()));
        final int each = rows * grid.columns();
        final int pages = Math.max(1, (tiles.size() + each - 1) / each);
        final MobileSession session = f.session();
        final float w = c.width();
        float at = 0;
        if (session != null) {
            session.home().pager().of(pages);
            at = session.home().pager().at(MotionClock.now());
        }
        final float cell = w / grid.columns();
        final List<Spot> spots = new ArrayList<>();
        for (int n = 0; n < tiles.size(); n++) {
            final float page = (float) (n / each) - at;
            // Only the pages on the screen are drawn: the one it is on, and the next as it is dragged in.
            if (Math.abs(page) >= 1.0F) {
                continue;
            }
            final int here = n % each;
            spots.add(new Spot(tiles.get(n), cell * (here % grid.columns()) + cell / 2 + page * w,
                    grid.top() + (float) (here / grid.columns()) * grid.pitch(), cell));
        }
        icons(c, f, grid, spots, painter);
        if (pages > 1) {
            final float x = w / 2 - (pages - 1) * 3.5F;
            for (int n = 0; n < pages; n++) {
                c.disc(x + n * 7, grid.bottom() + 3, DOT, n == Math.round(at) ? COLOURS.get().dot()
                        : COLOURS.get().dim());
            }
        }
    }

    /** Lays {@code tiles} in one row from {@code y}, as a dock keeps them, {@code columns} to its width. */
    static void row(final MobileCanvas c, final MobileFrame f, final Grid grid, final List<HomeTile> tiles,
                    final IPainter painter) {
        final float cell = (float) c.width() / grid.columns();
        final List<Spot> spots = new ArrayList<>();
        for (int n = 0; n < tiles.size() && n < grid.columns(); n++) {
            spots.add(new Spot(tiles.get(n), cell * n + cell / 2, grid.top(), cell));
        }
        icons(c, f, grid, spots, painter);
    }

    /* The icons where they stand: in their places, coming in, or shaking. */
    private static void icons(final MobileCanvas c, final MobileFrame f, final Grid grid, final List<Spot> spots,
                              final IPainter painter) {
        final MobileSession session = f.session();
        final boolean moving = session != null && session.home().rearranging();
        final float in = comingIn(session, grid);
        final List<Name> names = in < 1.0F ? List.of() : names(c, grid, spots);
        for (int n = 0; n < spots.size(); n++) {
            final Spot spot = spots.get(n);
            final float size = grid.icon();
            final float cx = spot.cx();
            final float cy = spot.y() + size / 2;
            if (in < 1.0F) {
                // It comes from outside the screen, larger, and settles in its place.
                final float far = 1.0F + FROM_AFAR * (1.0F - in);
                final float large = size * (1.0F + FROM_LARGE * (1.0F - in));
                painter.icon(c, spot.tile().glyph(), c.width() / 2.0F + (cx - c.width() / 2.0F) * far - large / 2,
                        c.height() / 2.0F + (cy - c.height() / 2.0F) * far - large / 2, large);
                continue;
            }
            final Name name = names.isEmpty() ? null : names.get(n);
            if (moving) {
                carried(c, session, grid, spots, spot, name, n, painter);
                continue;
            }
            painter.icon(c, spot.tile().glyph(), cx - size / 2, spot.y(), size);
            if (spot.tile().coming() != null) {
                loading(c, f, cx - size / 2, spot.y(), size, spot.tile().coming().share());
            }
            if (name != null) {
                under(c, grid, spot, name);
            }
            MobileParts.badge(c, cx + size / 2 - 1, spot.y() + 1, spot.tile().badge());
            c.press(cx - spot.cell() / 2, spot.y(), spot.cell(), grid.pitch() - 2, spot.tile().tap());
        }
    }

    /*
     * An icon whose app is on its way: on the first qOS darkened with a bar across its foot, from 2013 on under a veil
     * that opens like a clock.
     */
    private static void loading(final MobileCanvas c, final MobileFrame f, final float x, final float y,
                                final float size, final float share) {
        final Colours k = COLOURS.get();
        if (f.model().system() == MobileSystem.QOS_2007) {
            c.rounded(x, y, size, size, 4, k.veil(), null);
            c.rounded(x + 2.5F, y + size - 8, size - 5, 4, 2, null, k.dot());
            c.rect(x + 3.5F, y + size - 7, (size - 7) * share, 2, k.dot());
            return;
        }
        c.pierced(x, y, size, 5, size * 0.36F, k.veil());
        c.rest(x + size / 2, y + size / 2, size * 0.3F, size * 0.3F, share, k.veil());
    }

    /* An icon while the home is put in another order: shaking, or under the finger that carries it, with its cross. */
    private static void carried(final MobileCanvas c, final MobileSession session, final Grid grid,
                                final List<Spot> spots, final Spot spot, @Nullable final Name name, final int n,
                                final IPainter painter) {
        final MobileHome home = session.home();
        final float size = grid.icon();
        final boolean held = spot.tile().id().equals(home.carried());
        final MobileOverlay finger = session.overlay();
        final float x = held ? finger.fingerX() : spot.cx();
        final float y = held ? finger.fingerY() : spot.y() + size / 2;
        final double turn = MotionClock.reduced() || !grid.shakes() || held ? 0.0
                : Math.sin((MotionClock.now() / SHAKE + n * 0.37) * Math.PI * 2.0) * SHAKES;
        c.turned(x, y, (float) turn, () -> painter.icon(c, spot.tile().glyph(), x - size / 2, y - size / 2, size));
        if (!held && name != null) {
            under(c, grid, spot, name);
        }
        final float left = spot.cx() - spot.cell() / 2;
        c.press(left, spot.y(), spot.cell(), grid.pitch() - 2, MobileTap.drag((along, down, done) -> {
            if (home.carried() == null) {
                home.carry(spot.tile().id());
            }
            final float px = left + along * spot.cell();
            final float py = spot.y() + down * (grid.pitch() - 2);
            final HomeTile there = at(spots, grid, px, py);
            if (there != null) {
                home.put(there.id(), session.home().shown());
            }
            if (done) {
                home.carry(null);
                PacketDistributor.sendToServer(PortableActionPayload.texted(session.device(), Action.ARRANGE, "",
                        String.join(",", home.order()), 0L));
            }
        }));
        if (spot.tile().removable() && !held) {
            final Colours k = COLOURS.get();
            final float bx = spot.cx() - size / 2 + 1;
            c.disc(bx, spot.y() + 1, CROSS, k.cross());
            c.glyph(MobileGlyphs.CROSS, bx - 1.5F, spot.y() - 0.5F, k.mark(), 1);
            c.press(bx - 6, spot.y() - 5, 12, 12, MobileTap.run(() -> home.remove(spot.tile())));
        }
    }

    /* The icon at {@code (x, y)}, or null where none is. */
    @Nullable
    private static HomeTile at(final List<Spot> spots, final Grid grid, final float x, final float y) {
        for (final Spot spot : spots) {
            if (Math.abs(x - spot.cx()) < spot.cell() / 2 && y >= spot.y() && y < spot.y() + grid.pitch()) {
                return spot.tile();
            }
        }
        return null;
    }

    /*
     * The names under {@code spots}, in their order; none where the grid names nothing. Every name is in letters of one
     * size, as a system writes them: one a little longer than its cell runs over it, into the air beside its
     * neighbour's, and one longer still is cut.
     */
    private static List<Name> names(final MobileCanvas c, final Grid grid, final List<Spot> spots) {
        final List<Name> names = new ArrayList<>();
        int from = 0;
        while (grid.named() && from < spots.size()) {
            int to = from + 1;
            while (to < spots.size() && to - from < grid.columns() && spots.get(to).y() == spots.get(from).y()) {
                to++;
            }
            name(c, grid, spots.subList(from, to), names);
            from = to;
        }
        return names;
    }

    /* Adds the names of one row to {@code names}: where not all of them fit, the longest gives way bit by bit. */
    private static void name(final MobileCanvas c, final Grid grid, final List<Spot> row, final List<Name> names) {
        final float cell = row.getFirst().cell();
        final String[] labels = new String[row.size()];
        final float[] widths = new float[row.size()];
        for (int n = 0; n < labels.length; n++) {
            labels[n] = c.fit(row.get(n).tile().label(), cell + SPILL, MobileCanvas.SMALL);
            widths[n] = c.width(labels[n], MobileCanvas.SMALL);
        }
        float[] middles = laid(widths, cell, c.width(), grid);
        while (middles == null) {
            int longest = 0;
            for (int n = 1; n < widths.length; n++) {
                longest = widths[n] > widths[longest] ? n : longest;
            }
            final String cut = c.fit(labels[longest], widths[longest] - 1, MobileCanvas.SMALL);
            final float width = c.width(cut, MobileCanvas.SMALL);
            if (width >= widths[longest]) {
                // Nothing is left of any of them to cut: a screen this narrow shows its icons with no names.
                Arrays.fill(labels, "");
                Arrays.fill(widths, 0.0F);
            } else {
                labels[longest] = cut;
                widths[longest] = width;
            }
            middles = laid(widths, cell, c.width(), grid);
        }
        // A page being dragged takes its names along with its icons.
        final float left = row.getFirst().cx() - cell / 2;
        for (int n = 0; n < labels.length; n++) {
            names.add(new Name(labels[n], left + middles[n], widths[n] / 2));
        }
    }

    /* Where a row's names go, closer to one another where it takes that; null when they do not fit so either. */
    @Nullable
    private static float[] laid(final float[] widths, final float cell, final float width, final Grid grid) {
        final float plates = grid.plate() == 0 ? 0.0F : 2 * PLATE;
        final float[] apart = NameRow.lay(widths, cell, width, APART + plates);
        return apart != null ? apart : NameRow.lay(widths, cell, width, CLOSE + plates);
    }

    private static void under(final MobileCanvas c, final Grid grid, final Spot spot, final Name name) {
        if (name.text().isEmpty()) {
            return;
        }
        if (grid.plate() != 0) {
            c.rounded(name.middle() - name.half() - PLATE, spot.y() + grid.icon() + 0.5F, 2 * (name.half() + PLATE),
                    8.5F, 2, grid.plate(), null);
        }
        c.text(name.text(), name.middle(), spot.y() + grid.icon() + 2, grid.ink(), MobileCanvas.SMALL, Align.CENTRE,
                false);
    }

    /* How far the icons have come in since the lock let go, from 0 to 1; 1 where they do not come in. */
    private static float comingIn(@Nullable final MobileSession session, final Grid grid) {
        final MobileSession.Transition t = session == null ? null : session.transition();
        if (t == null || t.kind() != MobileSession.Kind.UNLOCKED || !grid.shakes() || MotionClock.reduced()) {
            return 1.0F;
        }
        final double p = Math.max(0.0, Math.min(1.0, (MotionClock.now() - t.at()) / COMES_IN));
        return (float) (1.0 - Math.pow(1.0 - p, 3));
    }

    /** Draws the icon named {@code glyph}, {@code size} pixels square at {@code (x, y)}, in its look's own style. */
    @FunctionalInterface
    interface IPainter {

        void icon(MobileCanvas c, String glyph, float x, float y, float size);
    }

    /**
     * How a look lays its icons.
     *
     * @param top     where the first row starts
     * @param bottom  where the last must end, the dots of the pages under it
     * @param columns how many to a row
     * @param pitch   how far apart the rows are
     * @param icon    how large an icon is
     * @param ink     the colour of the names under them
     * @param named   whether their names are under them; a dock's are not
     * @param shakes  whether they come in as the lock lets go and shake while they are moved, as qOS's do
     * @param plate   the colour behind each name, over a wallpaper as light as the names; 0 for none
     */
    record Grid(float top, float bottom, int columns, float pitch, float icon, int ink, boolean named,
                boolean shakes, int plate) {

        Grid(final float top, final float bottom, final int columns, final float pitch, final float icon,
             final int ink, final boolean named, final boolean shakes) {
            this(top, bottom, columns, pitch, icon, ink, named, shakes, 0);
        }
    }

    /* Where an icon stands this frame: the middle of it across, its top, and the width it has. */
    private record Spot(HomeTile tile, float cx, float y, float cell) {
    }

    /* An icon's name as it is written: cut if it had to be, with its middle across and half its width. */
    private record Name(String text, float middle, float half) {
    }

    /** The home's colours, as the palette above names them. */
    private record Colours(int dot, int dim, int cross, int mark, int veil) {
    }
}
