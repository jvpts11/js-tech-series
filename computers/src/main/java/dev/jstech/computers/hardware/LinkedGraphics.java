/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.hardware;

import java.util.ArrayList;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * Graphics cards linked into one (computers/docs/design/hardware.md): the link, which of a build's cards it joins,
 * what they give together times one of them, and the video memory the group has. The group has one score, and takes
 * one queue where a bridge links it.
 *
 * @param link   the link that joins them
 * @param cards  the joined cards' places in the build's card list, in the order they sit
 * @param gain   what they give together, times one of them: 1.8 for two, 2.4 for three, 2.8 for four, and 1.5 for two
 *               Pascal cards on a bridge that is not the high-bandwidth one
 * @param vramMb the group's video memory: the smallest card's when the link mirrors it, the sum when it pools it
 */
public record LinkedGraphics(GpuLink link, List<Integer> cards, double gain, int vramMb) {

    /* The fewest lanes a linked card's slot is wired with. */
    private static final int LEAST_LANES = 8;
    /* What two Pascal cards give together on a bridge that is not the high-bandwidth one, times one of them. */
    private static final double NARROW_BRIDGE_GAIN = 1.5;

    public LinkedGraphics {
        cards = List.copyOf(cards);
    }

    /**
     * The graphics cards of a build that link, or null when fewer than two do: every card of the first one's link and
     * of its chip (its chip's family, for CrossWire) in a slot wired with eight lanes or more, as many as the link and
     * the bridge reach; a link that needs a bridge needs one of its kind. A card of another link or chip among them
     * stops the link, as a mismatched pair does not link at all.
     *
     * @param cards  the build's cards, in the order they sit
     * @param lanes  each card's lanes as its slot gives them, in the same order; x16 for a slot of a bus before PCI
     *               Express, which has no lanes to count
     * @param bridge the bridge across them, or null
     */
    @Nullable
    public static LinkedGraphics of(final List<IExpansionCardSpec> cards, final List<SlotWidth> lanes,
                                    @Nullable final GpuBridgeSpec bridge) {
        return check(cards, lanes, bridge).linked();
    }

    /**
     * Whether the cards link, as {@link #of} says, and when they do not, why: what a bridge held over them is told.
     * The two cards of a mismatch are the first card and the first one unlike it.
     */
    public static Check check(final List<IExpansionCardSpec> cards, final List<SlotWidth> lanes,
                              @Nullable final GpuBridgeSpec bridge) {
        final List<Integer> gpus = new ArrayList<>();
        for (int i = 0; i < cards.size(); i++) {
            if (cards.get(i) instanceof GpuSpec gpu && gpu.link() != GpuLink.NONE) {
                gpus.add(i);
            }
        }
        if (gpus.size() < 2) {
            return Check.not(Why.NO_PAIR, -1, -1);
        }
        final GpuSpec first = (GpuSpec) cards.get(gpus.getFirst());
        final GpuLink link = first.link();
        int most = first.arch() == Microarchitectures.PASCAL ? 2 : link.most();
        for (final int at : gpus) {
            final GpuSpec gpu = (GpuSpec) cards.get(at);
            if (gpu.link() != link || !alike(first, gpu)) {
                return Check.not(Why.MISMATCH, gpus.getFirst(), at);
            }
            if (lanes.get(at).lanes() < LEAST_LANES) {
                return Check.not(Why.LANES, at, -1);
            }
        }
        if (link.bridged()) {
            if (bridge == null || bridge.link() != link) {
                return Check.not(Why.OTHER_LINK, gpus.getFirst(), -1);
            }
            most = Math.min(most, bridge.ways());
        }
        final List<Integer> joined = gpus.subList(0, Math.min(gpus.size(), most));
        int vram = link.pooled() ? 0 : Integer.MAX_VALUE;
        for (final int at : joined) {
            final int own = ((GpuSpec) cards.get(at)).vramMb();
            vram = link.pooled() ? vram + own : Math.min(vram, own);
        }
        // A bridge over cards that link by the bus itself is idle: they link all the same, and it is not wanted.
        final Why why = bridge != null && !link.bridged() ? Why.BRIDGELESS : Why.LINKED;
        /* Pascal cards move more over their bridge than the older one carries, so on that one they give less. */
        final boolean held = first.arch() == Microarchitectures.PASCAL && link.bridged()
                && !bridge.highBandwidth();
        final double gain = held ? NARROW_BRIDGE_GAIN : GpuLink.gain(joined.size());
        return new Check(new LinkedGraphics(link, joined, gain, vram), why, gpus.getFirst(), -1);
    }

    /** Whether the card at {@code at} in the build's card list is one of the group. */
    public boolean joins(final int at) {
        return cards.contains(at);
    }

    /*
     * Whether two cards are alike enough to link: one chip for the links that ask it; for the rest one family of
     * chips, the first word of the chip's name (a Polaris 10 with a Polaris 20, a Tahiti with a Tahiti), as a 7970 went
     * with a 7950 and not with a 7850.
     */
    private static boolean alike(final GpuSpec first, final GpuSpec other) {
        if (first.arch() != other.arch()) {
            return false;
        }
        if (first.chip().isEmpty()) {
            return first.equals(other);
        }
        return first.link().sameChip() ? first.chip().equals(other.chip())
                : family(first.chip()).equals(family(other.chip()));
    }

    /* A chip's family, the first word of its name. */
    private static String family(final String chip) {
        final int space = chip.indexOf(' ');
        return space < 0 ? chip : chip.substring(0, space);
    }

    /** Why cards link or do not. */
    public enum Why {
        /** They link. */
        LINKED,
        /** Fewer than two of the cards link at all. */
        NO_PAIR,
        /** Two of them are of another link, chip or family. */
        MISMATCH,
        /** One sits in a slot wired with fewer than eight lanes. */
        LANES,
        /** Their link needs a bridge of its own kind, and the one there is of another or none is. */
        OTHER_LINK,
        /** They link over the bus itself, and a bridge is not wanted. */
        BRIDGELESS
    }

    /**
     * What {@link #check} found.
     *
     * @param linked the cards linked into one, or null
     * @param why    why they link or do not
     * @param first  the first card the reason is about, in the build's card list, or -1
     * @param other  the second, the one unlike the first in a mismatch, or -1
     */
    public record Check(@Nullable LinkedGraphics linked, Why why, int first, int other) {

        static Check not(final Why why, final int first, final int other) {
            return new Check(null, why, first, other);
        }
    }
}
