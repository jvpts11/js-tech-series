/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.block.IComputerCase;
import dev.jstech.computers.blockentity.AbstractSmallComputerBlockEntity;
import dev.jstech.computers.blockentity.ComputerHardwareLayout;
import dev.jstech.computers.hardware.GpuSpec;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.core.client.model.kit.KitModels;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Consumer;
import java.util.function.ToDoubleFunction;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/**
 * The cables inside an open computer (computers/docs/design/hardware.md), each there once what it joins is: the
 * supply's to the board, to the processor's corner of it, to each graphics card that asks for more than its slot gives
 * and to each drive, a disk in its cage or one in a bay; each drive's own to the board; each case fan's, and the front
 * panel's. The drives' run in the gap between the supply and the backs of the drives, the rest come through the holes
 * of the tray they pass behind, so a case fills with cables as its parts go in and each can be followed by eye. They
 * look their age: coloured wires and folded grey ribbons to the Legacy, sleeved ones and red data cables after, white
 * ones in a case that lights its fans in every colour. The Exa's boards take their cables from behind, so its cases
 * show none, and neither do the machines whose cases never did.
 */
@PaletteHolder
final class CaseCables {

    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "block/case_cables",
            new Colours(0xFFE3B72E, 0xFFC0392B, 0xFF1C1D20, 0xFFE8EAEE, 0xFFD9772B, 0xFF3F9E4D, 0xFF3A6FC4, 0xFF9DA3AB,
                    0xFF2C2E33));
    private static final Map<AbstractSmallComputerBlockEntity, Kept> KEPT = new WeakHashMap<>();
    /* How far each cable of a name has grown, for the computers still being built. */
    private static final Map<AbstractSmallComputerBlockEntity, ToDoubleFunction<String>> GROWN = new WeakHashMap<>();
    /** Whose a cable is: the board's, the cards', the processor's, the drives' power and the drives' data. */
    static final String ATX = "atx";
    static final String CARD = "card";
    static final String EPS = "eps";
    static final String DISK = "disk";
    static final String TOLD = "data";
    /* The ones a builder joins, in order: a drive's data goes in with its power. */
    private static final List<String> PLUGGED = List.of(ATX, CARD, EPS, DISK);
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
            "textures/model/computer/case_cable.png");
    private static final float PIXEL = 1.0F / 16.0F;
    /* From farther than this, in blocks, the cables are too small to see. */
    private static final float SEEN = 24.0F;
    /* A main wire's half thickness, a drive's wire's, a data cable's, and a ribbon's half width with its wires. */
    private static final float WIRE = 0.12F;
    private static final float THIN = 0.09F;
    private static final float DATA = 0.12F;
    private static final float RIBBON = 0.72F;
    private static final int RIBBON_WIRES = 6;
    private static final float PLUG_LENGTH = 0.55F;
    /* How far off the board a cable runs along it. */
    private static final float OFF = 1.1F;
    /* Where a case's tray is, a hair off it, its cables' holes ahead of the board, and the run under its roof. */
    private static final float TRAY = 0.95F;
    private static final float HOLES = 1.45F;
    private static final float ROOF = 15.1F;
    /* The supply's front, its corner toward the open side, and the gap between it and the drives' backs. */
    private static final float SUPPLY_FRONT = 9.5F;
    private static final float SUPPLY_EDGE = 8.4F;
    private static final float GAP = 9.0F;
    /* How far behind a disk its cables turn, and how far apart two cables going the same way lie. */
    private static final float BEHIND = 0.8F;
    private static final float ASIDE = 0.35F;
    /* The supply's cover: its top, and where its hole for the cards is along the case. */
    private static final float COVER_TOP = 4.0F;
    private static final float COVER_HOLE = 4.6F;
    /* Where a supply's own cables leave it, from the corner it is seated by, and how much lower its drives' do. */
    private static final Vector3fc PLUG = new Vector3f(-6.3F, 1.7F, -6.1F);
    private static final float LOWER = 1.2F;
    /* A card asking for more than its slot gives has a plug of its own. */
    private static final int SLOT_WATTS = 75;
    private static final Vector3fc OUT = new Vector3f(1, 0, 0);
    private static final Vector3fc REARWARD = new Vector3f(0, 0, 1);

    private CaseCables() {
    }

    /**
     * Draws {@code computer}'s cables, {@code poses} standing where its case does, the middle of its floor. {@code led}
     * says its supply is drawn with a cable of its own to the board, and {@code lights} whether its fans run through
     * every colour.
     */
    static void draw(final AbstractSmallComputerBlockEntity computer, final IComputerCase chassis, final boolean led,
                     final boolean lights, final PoseStack poses, final MultiBufferSource buffers, final int light,
                     final int overlay) {
        final Era era = chassis.chassisEra();
        if (!chassis.drawsSupplyLead() || era.isAtLeast(HardwareEra.EXA)
                || poses.last().pose().getTranslation(new Vector3f()).length() > SEEN) {
            return;
        }
        final List<Laid> cables = cables(computer, era, led, lights);
        final ToDoubleFunction<String> grown = GROWN.get(computer);
        final List<CableLoom.Strand> strands = new ArrayList<>();
        for (final Laid cable : cables) {
            final double share = grown == null || cable.run().name().isEmpty() ? 1
                    : grown.applyAsDouble(cable.run().name());
            if (share >= 1) {
                strands.addAll(cable.strands());
            } else if (share >= 0) {
                strands.addAll(cable.run().strands(share));
            }
        }
        if (strands.isEmpty()) {
            return;
        }
        poses.pushPose();
        poses.translate(-0.5F, 0, -0.5F);
        poses.scale(PIXEL, PIXEL, PIXEL);
        final PoseStack.Pose at = poses.last();
        final VertexConsumer out = buffers.getBuffer(RenderType.entitySolid(TEXTURE));
        for (final CableLoom.Strand strand : strands) {
            strand.emit(out, at, light, overlay);
        }
        poses.popPose();
    }

    /**
     * Has {@code computer} drawn with each cable of a name only as far as {@code grown} says, from its plug on: whole
     * from 1, none of it under 0, and at 0 its plug alone; whole, all of them, with none. For one still being built.
     */
    static void grow(final AbstractSmallComputerBlockEntity computer, final @Nullable ToDoubleFunction<String> grown) {
        if (grown == null) {
            GROWN.remove(computer);
        } else {
            GROWN.put(computer, grown);
        }
    }

    /**
     * The plugs whoever puts {@code computer} together joins once its parts are in, in their order: the board's, the
     * cards', the processor's and the drives', each there only when the computer is drawn with that cable. {@code led}
     * as {@link #draw} has it.
     */
    static List<Plug> plugs(final AbstractSmallComputerBlockEntity computer, final IComputerCase chassis,
                            final boolean led) {
        final Era era = chassis.chassisEra();
        if (!chassis.drawsSupplyLead() || era.isAtLeast(HardwareEra.EXA)) {
            return List.of();
        }
        final List<Plug> plugs = new ArrayList<>();
        final List<Laid> cables = cables(computer, era, led, false);
        for (final String name : PLUGGED) {
            cables.stream().map(Laid::run).filter(run -> run.name().equals(name)).findFirst()
                    .ifPresent(run -> plugs.add(new Plug(name, run.plugAt(), run.faces(), run.wide())));
        }
        // Bent in no light's colours, they are bent again as they are first drawn.
        KEPT.remove(computer);
        return plugs;
    }

    /**
     * Where the first cable of {@code name} reaches as it has grown {@code share} of its length from its plug, in
     * pixels from the corner of {@code computer}'s block; none for one it is not drawn with.
     */
    static @Nullable Vector3f tip(final AbstractSmallComputerBlockEntity computer, final String name,
                                  final double share) {
        final Kept kept = KEPT.get(computer);
        return kept == null ? null : kept.cables().stream().map(Laid::run).filter(run -> run.name().equals(name))
                .findFirst().map(run -> run.tip(share)).orElse(null);
    }

    /** Draws a plug on its way to its socket, {@code poses} standing where it goes in. */
    static void drawPlug(final Plug plug, final PoseStack poses, final MultiBufferSource buffers, final int light,
                         final int overlay) {
        final int sleeve = PALETTE.get().sleeve();
        final CableLoom loom = new CableLoom(sleeve);
        final float[] box = plug.box();
        loom.box(new Vector3f(box[0], box[1], box[2]), new Vector3f(box[3], box[4], box[5]), sleeve);
        poses.pushPose();
        poses.scale(PIXEL, PIXEL, PIXEL);
        final VertexConsumer out = buffers.getBuffer(RenderType.entitySolid(TEXTURE));
        loom.laid().forEach(strand -> strand.emit(out, poses.last(), light, overlay));
        poses.popPose();
    }

    /* The computer's cables, bent again only when its parts change. */
    private static List<Laid> cables(final AbstractSmallComputerBlockEntity computer, final Era era,
                                     final boolean led, final boolean lights) {
        final ComputerHardwareLayout layout = computer.hardwareLayout();
        final ResourceLocation[] parts = new ResourceLocation[computer.getHardware().getSlots()];
        for (int slot = 0; slot < parts.length; slot++) {
            parts[slot] = computer.installedPart(slot);
        }
        final Kept kept = KEPT.get(computer);
        if (kept != null && kept.models() == KitModels.reloadedAt() && Arrays.equals(kept.parts(), parts)) {
            return kept.cables();
        }
        final Map<String, Matrix4f> seats = ComputerRenderer.seats(computer);
        final List<Laid> cables = seats.isEmpty() ? List.of()
                : new Harness(layout, parts, seats, era, led, lights).runs().stream()
                .map(run -> new Laid(run, run.strands(1))).toList();
        KEPT.put(computer, new Kept(parts, KitModels.reloadedAt(), cables));
        return cables;
    }

    /**
     * A plug to be joined: whose cable it is, where it goes in, in pixels from the corner of its computer's block, the
     * way it stands out of its socket, and how wide it is.
     */
    record Plug(String name, Vector3f at, Vector3fc faces, float wide) {

        private static final float DEEP = 0.1F;
        private static final float LONG = 1.3F;
        private static final float HALF_THICK = 0.42F;

        /** Its least corner and its most, in pixels from where it goes in. */
        float[] box() {
            return this.faces.x() > 0
                    ? new float[] {-DEEP, -this.wide / 2, -HALF_THICK, LONG, this.wide / 2, HALF_THICK}
                    : new float[] {-this.wide / 2, -HALF_THICK, -DEEP, this.wide / 2, HALF_THICK, LONG};
        }
    }

    /** Bends a cable along a way. */
    @FunctionalInterface
    private interface IBend {
        void along(CableLoom loom, Vector3f[] way);
    }

    /*
     * One cable: whose it is, empty for one no plug of the builder's joins; the way it runs, and whether its plug is at
     * the way's end or at its start; the way the plug stands out of its socket and how wide it is; how it is bent; and
     * its connectors.
     */
    private record Run(String name, Vector3f[] way, boolean plugLast, Vector3fc faces, float wide, IBend bend,
                       Consumer<CableLoom> ends) {

        /* Its connectors, and as much of it as {@code share} says of its length from its plug on. */
        List<CableLoom.Strand> strands(final double share) {
            final CableLoom loom = new CableLoom(PALETTE.get().sleeve());
            this.ends.accept(loom);
            final Vector3f[] grown = share >= 1 ? this.way : this.grown(share);
            if (grown.length > 1) {
                this.bend.along(loom, grown);
            }
            return loom.laid();
        }

        Vector3f plugAt() {
            return new Vector3f(this.plugLast ? this.way[this.way.length - 1] : this.way[0]);
        }

        /* Where it reaches, grown {@code share} of its length. */
        Vector3f tip(final double share) {
            final Vector3f[] grown = this.grown(share);
            return new Vector3f(this.plugLast ? grown[0] : grown[grown.length - 1]);
        }

        /* The points of its way that lie within {@code share} of its length from its plug, in the way's own order. */
        private Vector3f[] grown(final double share) {
            float whole = 0;
            for (int i = 0; i + 1 < this.way.length; i++) {
                whole += this.way[i].distance(this.way[i + 1]);
            }
            float left = (float) Math.clamp(share, 0.0, 1.0) * whole;
            final List<Vector3f> points = new ArrayList<>();
            points.add(this.plugAt());
            for (int i = 1; i < this.way.length && left > THIN; i++) {
                final Vector3f from = points.getLast();
                final Vector3f to = this.way[this.plugLast ? this.way.length - 1 - i : i];
                final float run = from.distance(to);
                points.add(run <= left ? to : new Vector3f(from).lerp(to, left / run));
                left -= run;
            }
            return (this.plugLast ? points.reversed() : points).toArray(new Vector3f[0]);
        }
    }

    /* A cable and all of it, bent. */
    private record Laid(Run run, List<CableLoom.Strand> strands) {
    }

    /** What the cables are coloured: the supply's wires, a ribbon, a sleeve, and the data and front panel's. */
    private record Colours(int yellow, int red, int black, int white, int orange, int green, int blue, int grey,
                           int sleeve) {
    }

    /* A computer's cables: the parts they were bent for, when the models were read, and the cables. */
    private record Kept(ResourceLocation[] parts, long models, List<Laid> cables) {
    }

    /**
     * Lays one computer's cables, everything in pixels from its block's corner, the case facing north: each runs
     * straight and turns square round what stands in its way, as a tidy builder's do, its wires side by side.
     */
    private static final class Harness {

        private final ComputerHardwareLayout layout;
        private final ResourceLocation[] parts;
        private final Map<String, Matrix4f> seats;
        private final Era era;
        private final boolean led;
        private final Colours colours = PALETTE.get();
        private final List<Run> runs = new ArrayList<>();
        private final int[] power;
        private final int[] ribbon;
        private final int plug;
        private final int data;

        Harness(final ComputerHardwareLayout layout, final ResourceLocation[] parts,
                final Map<String, Matrix4f> seats, final Era era, final boolean led, final boolean lights) {
            this.layout = layout;
            this.parts = parts;
            this.seats = seats;
            this.era = era;
            this.led = led;
            final Colours c = this.colours;
            this.power = this.old() ? new int[] {c.yellow(), c.black(), c.black(), c.red()}
                    : era.isAtMost(HardwareEra.TRANSITION) ? new int[] {c.black(), c.yellow(), c.black(), c.red()}
                    : lights ? new int[] {c.white(), c.grey(), c.white(), c.grey()}
                    : new int[] {c.black(), c.white(), c.black(), c.grey()};
            this.ribbon = new int[] {c.grey(), c.white(), c.red()};
            this.plug = this.old() || lights ? c.white() : c.sleeve();
            this.data = lights ? c.white() : era.isAtMost(HardwareEra.STANDARD) ? c.red() : c.black();
        }

        List<Run> runs() {
            final Box board = this.box(this.layout.motherboardSlot());
            if (board == null) {
                return this.runs;
            }
            final Matrix4f supply = this.seats.get(PartModels.Drawer.key(this.layout.psuSlot()));
            final Vector3f from = supply == null ? null
                    : supply.transformPosition(new Vector3f(PLUG).mul(PIXEL)).div(PIXEL);
            // Whether the supply hangs at the top of the case, over the board, rather than stand on its floor.
            final boolean above = this.era.isAtMost(HardwareEra.TRANSITION);
            final boolean covered = this.era.isAtLeast(HardwareEra.ADVANCED);
            if (from != null) {
                this.board(board, from, above);
                for (int k = 0; k < this.layout.pcieCount(); k++) {
                    final int slot = this.layout.pcieStart() + k;
                    final Box card = this.box(slot);
                    if (card != null && this.plugs(slot)) {
                        this.card(card, from, above, covered);
                    }
                }
            }
            // Under a cover the drives' cables are hidden with the supply they come from.
            if (!covered) {
                this.drives(board, from, above);
            }
            for (int k = 0; k < this.layout.fanCount(); k++) {
                this.fan(this.box(this.layout.fanStart() + k));
            }
            this.panel(board);
            return this.runs;
        }

        /* One of the supply's, its wires {@code half} thick side by side along {@code way}, to the plug at its end. */
        private void powered(final String name, final float half, final int[] wires, final boolean combed,
                             final Vector3fc faces, final Vector3f... way) {
            final Vector3f end = way[way.length - 1];
            this.runs.add(new Run(name, way, true, faces, 2 * half * wires.length,
                    (loom, run) -> loom.cable(half, wires, combed, run),
                    loom -> loom.plug(end, faces, half, wires.length, PLUG_LENGTH, this.plug)));
        }

        /* A few thin wires no plug of the builder's joins. */
        private void loose(final int[] wires, final Vector3f... way) {
            this.runs.add(new Run("", way, true, OUT, 0, (loom, run) -> loom.cable(THIN * 0.8F, wires, false, run),
                    loom -> { }));
        }

        /* The board's own cable from the supply, to its front edge, and the processor's, to its corner at the back. */
        private void board(final Box board, final Vector3f from, final boolean above) {
            final float face = board.high().x();
            if (!this.led) {
                final float y = board.low().y() + 0.72F * (board.high().y() - board.low().y());
                final Vector3f end = new Vector3f(face + 0.35F, y, board.low().z() + 0.7F);
                if (above) {
                    // Along behind the bays to the front, straight down the board's edge, and into it.
                    this.powered(ATX, WIRE, twice(this.power), !this.old(), OUT, from,
                            new Vector3f(from.x(), from.y(), HOLES), new Vector3f(face + OFF, from.y(), HOLES),
                            new Vector3f(face + OFF, y, HOLES), new Vector3f(face + OFF, y, end.z()), end);
                } else {
                    this.powered(ATX, WIRE, twice(this.power), true, OUT, new Vector3f(TRAY, y, HOLES),
                            new Vector3f(face + OFF, y, HOLES), new Vector3f(face + OFF, y, end.z()), end);
                }
            }
            if (!this.old()) {
                final float z = board.high().z() - 3.4F;
                final float y = Math.min(15.3F, board.high().y() + 0.6F);
                final Vector3f end = new Vector3f(face + 0.35F, board.high().y() - 0.45F, z);
                this.powered(EPS, WIRE, this.power, true, OUT, new Vector3f(TRAY, y, z),
                        new Vector3f(face + 1.0F, y, z), new Vector3f(face + 1.0F, end.y(), z), end);
            }
        }

        /*
         * A graphics card's power: out of the supply's front, or of the hole in its cover, in one straight run beside
         * the open side to the card's height, and into its edge.
         */
        private void card(final Box card, final Vector3f from, final boolean above, final boolean covered) {
            final float x = card.high().x() + 0.75F;
            final float y = (card.low().y() + card.high().y()) / 2;
            final float z = Math.clamp(covered ? COVER_HOLE : GAP, card.low().z() + 1.2F, card.high().z() - 1.2F);
            final Vector3f end = new Vector3f(card.high().x() - 0.1F, y, z);
            if (covered) {
                this.powered(CARD, WIRE, this.power, true, OUT, new Vector3f(2.0F, COVER_TOP, z),
                        new Vector3f(2.0F, COVER_TOP + 0.6F, z), new Vector3f(x, COVER_TOP + 0.6F, z),
                        new Vector3f(x, y, z), end);
            } else {
                final float out = above ? from.y() - LOWER : from.y() + LOWER / 2;
                this.powered(CARD, WIRE, this.power, true, OUT, new Vector3f(x, out, SUPPLY_FRONT),
                        new Vector3f(x, out, z), new Vector3f(x, y, z), end);
            }
        }

        /* Each drive's power from the supply and its data from the board: the disks in their cage, then the bays'. */
        private void drives(final Box board, @Nullable final Vector3f from, final boolean above) {
            int nth = 0;
            for (int k = 0; k < this.layout.diskCount(); k++) {
                final Box disk = this.box(this.layout.diskStart() + k);
                // A drive on the board itself has no cable.
                if (disk == null || disk.high().x() - disk.low().x() < 1.0F) {
                    continue;
                }
                final float y = (disk.low().y() + disk.high().y()) / 2;
                final float wide = disk.high().x() - disk.low().x();
                final Vector3f fed = new Vector3f(disk.high().x() - 0.24F * wide, y, disk.high().z());
                final Vector3f told = new Vector3f(disk.high().x() - 0.62F * wide, y, disk.high().z());
                if (from != null) {
                    this.feed(fed, from.y() - (above ? LOWER : 0), false);
                }
                this.tell(board, told, disk.high().z() + BEHIND, above, false, nth++);
            }
            for (int bay = 0; bay < this.layout.bayCount(); bay++) {
                final Matrix4f fed = this.seats.get(ComputerRenderer.bayPower(bay));
                final Matrix4f told = this.seats.get(ComputerRenderer.bayData(bay));
                if (this.parts[this.layout.bayStart() + bay] == null || fed == null || told == null) {
                    continue;
                }
                if (from != null) {
                    this.feed(fed.getTranslation(new Vector3f()).div(PIXEL), from.y() - LOWER, !above);
                }
                this.tell(board, told.getTranslation(new Vector3f()).div(PIXEL), GAP, above, !above, nth++);
            }
        }

        /*
         * A drive's power, into its back at {@code end}: from the supply's front at the height {@code out}, along the
         * gap; or {@code overhead}, from behind the tray, under the roof and down.
         */
        private void feed(final Vector3f end, final float out, final boolean overhead) {
            if (overhead) {
                this.powered(DISK, THIN, this.power, true, REARWARD, new Vector3f(TRAY, ROOF, GAP),
                        new Vector3f(end.x(), ROOF, GAP), new Vector3f(end.x(), end.y(), GAP), end);
            } else {
                this.powered(DISK, THIN, this.power, !this.old(), REARWARD,
                        new Vector3f(SUPPLY_EDGE, out, SUPPLY_FRONT), new Vector3f(SUPPLY_EDGE, out, GAP),
                        new Vector3f(end.x(), out, GAP), new Vector3f(end.x(), end.y(), GAP), end);
            }
        }

        /*
         * A drive's data, from its back at {@code from}: down or up the gap at {@code turn} and to the board's lower
         * front corner, a ribbon to the Legacy and a thin cable after; or {@code overhead}, away behind the tray.
         */
        private void tell(final Box board, final Vector3f from, final float turn, final boolean above,
                          final boolean overhead, final int nth) {
            if (overhead) {
                final float y = ROOF - ASIDE;
                this.told(loom -> loom.plug(from, REARWARD, DATA, 2, PLUG_LENGTH, this.plug), from,
                        new Vector3f(from.x(), from.y(), turn), new Vector3f(from.x(), y, turn),
                        new Vector3f(TRAY, y, turn));
                return;
            }
            final Vector3f header = new Vector3f(board.high().x() + 0.35F, board.low().y() + 1.3F + nth * ASIDE,
                    board.low().z() + 1.1F);
            final float out = header.x() + 0.7F;
            // Over the disks' cage where the board stands above it; at the header's own height where it stands behind.
            final float run = above ? header.y() : board.low().y() - ASIDE;
            final Vector3f[] way = {from, new Vector3f(from.x(), from.y(), turn), new Vector3f(from.x(), run, turn),
                new Vector3f(out, run, turn), new Vector3f(out, run, header.z()),
                new Vector3f(out, header.y(), header.z()), header};
            if (this.old()) {
                this.runs.add(new Run(TOLD, straight(way), false, REARWARD, 2 * RIBBON,
                        (loom, along) -> loom.ribbon(RIBBON, THIN / 2, RIBBON_WIRES, this.ribbon, along),
                        loom -> loom.plug(from, REARWARD, RIBBON, 1, PLUG_LENGTH, this.colours.black())));
                return;
            }
            this.told(loom -> {
                loom.plug(header, OUT, DATA, 2, PLUG_LENGTH, this.plug);
                loom.plug(from, REARWARD, DATA, 2, PLUG_LENGTH, this.plug);
            }, way);
        }

        /* A drive's thin data cable along {@code way}, its plug in the drive at the way's start. */
        private void told(final Consumer<CableLoom> ends, final Vector3f... way) {
            this.runs.add(new Run(TOLD, way, false, REARWARD, 4 * DATA,
                    (loom, run) -> loom.cable(DATA, new int[] {this.data}, false, run), ends));
        }

        /* A case fan's three wires, from its corner straight into the tray it is wired behind. */
        private void fan(@Nullable final Box fan) {
            if (fan == null) {
                return;
            }
            final Vector3f middle = new Vector3f(fan.low()).add(fan.high()).mul(0.5F);
            final Colours c = this.colours;
            this.loose(this.old() ? new int[] {c.black(), c.red(), c.yellow()}
                            : new int[] {c.black(), c.black(), c.sleeve()},
                    new Vector3f(fan.low().x() + 0.2F, middle.y(), middle.z()),
                    new Vector3f(TRAY, middle.y(), middle.z()));
        }

        /* The front panel's few thin wires, to the pins at the board's lower front corner. */
        private void panel(final Box board) {
            final float x = board.high().x() + 0.5F;
            final float y = board.low().y() - 0.9F;
            final float z = board.low().z() + 1.6F;
            this.loose(new int[] {this.colours.white(), this.colours.green(), this.colours.orange()},
                    new Vector3f(TRAY, y, HOLES), new Vector3f(x, y, HOLES), new Vector3f(x, y, z),
                    new Vector3f(x, board.low().y() + 0.4F, z));
        }

        private boolean old() {
            return this.era.isAtMost(HardwareEra.LEGACY);
        }

        /* Whether the card in {@code slot} asks for more than its slot gives. */
        private boolean plugs(final int slot) {
            final HardwareRegistry.Part part = this.parts[slot] == null ? null
                    : HardwareRegistry.part(BuiltInRegistries.ITEM.get(this.parts[slot]));
            return part != null && part.spec() instanceof GpuSpec card && card.tdpWatts() > SLOT_WATTS;
        }

        private static int[] twice(final int[] colours) {
            final int[] out = Arrays.copyOf(colours, colours.length * 2);
            System.arraycopy(colours, 0, out, colours.length, colours.length);
            return out;
        }

        /* The points of a way with none twice in a row, since a ribbon folds only where it turns. */
        private static Vector3f[] straight(final Vector3f... way) {
            final List<Vector3f> out = new ArrayList<>();
            for (final Vector3f point : way) {
                if (out.isEmpty() || out.getLast().distance(point) > THIN) {
                    out.add(point);
                }
            }
            return out.toArray(new Vector3f[0]);
        }

        /* Where the part in {@code slot} stands: its least corner and its most; none for an empty slot. */
        private @Nullable Box box(final int slot) {
            final Matrix4f seat = this.seats.get(PartModels.Drawer.key(slot));
            final float[] reach = seat == null || this.parts[slot] == null ? null : PartModels.reach(this.parts[slot]);
            if (reach == null) {
                return null;
            }
            final Vector3f low = new Vector3f(Float.MAX_VALUE);
            final Vector3f high = new Vector3f(-Float.MAX_VALUE);
            for (int c = 0; c < 8; c++) {
                final Vector3f corner = seat.transformPosition(new Vector3f(reach[(c & 1) == 0 ? 0 : 3],
                        reach[(c & 2) == 0 ? 1 : 4], reach[(c & 4) == 0 ? 2 : 5]).mul(PIXEL)).div(PIXEL);
                low.min(corner);
                high.max(corner);
            }
            return new Box(low, high);
        }
    }

    /** A part's least corner and its most, in pixels from the block's corner. */
    private record Box(Vector3f low, Vector3f high) {
    }
}
