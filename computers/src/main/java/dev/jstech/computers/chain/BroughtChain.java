/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.chain;

import dev.jstech.computers.api.chain.ChipDef;
import dev.jstech.computers.api.chain.FilmFamily;
import dev.jstech.computers.api.chain.MaskFamily;
import dev.jstech.computers.api.chain.MouldFamily;
import dev.jstech.computers.api.chain.WaferStep;
import dev.jstech.computers.chain.machine.MaskWriting;
import dev.jstech.computers.chain.machine.MouldCutting;
import dev.jstech.computers.lithography.FilmPrinting;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.text.Text;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.Nullable;

/**
 * What other mods bring to the chain through the API: their moulds, films and chips, handed to the machines that make
 * them. The API's own words for the lists and the steps are turned here into the machines', so either may change alone.
 */
public final class BroughtChain {

    private BroughtChain() {
    }

    /** Has the Injection Moulders cut {@code tool}; {@code part} is what is shaped in it, or null for a jig. */
    public static void mould(final ItemLike tool, @Nullable final ItemLike part, final MouldFamily family,
                             final Era era, final Text name) {
        MouldCutting.add(tool, part, kindOf(family), era, name);
    }

    /** Has the printers print {@code film}. */
    public static void film(final ItemLike film, final FilmFamily family, final Text name) {
        FilmPrinting.add(film, kindOf(family), name);
    }

    /** Has the stations write the chip's mask, and the machines and the tooltips know its wafers. */
    public static void chip(final ChipDef chip) {
        MaskWriting.add(kindOf(chip.family()), chip.era(), chip.mask(), chip.name());
        final Map<ChipWafers.Step, Supplier<Item>> wafers = new EnumMap<>(ChipWafers.Step.class);
        chip.wafers().forEach((step, wafer) -> wafers.put(stepOf(step), wafer::asItem));
        ChipWafers.add(new ChipWafers.Wafers(chip.id().toString(), chip.era(), chip.mask()::asItem,
                chip.chip()::asItem, 0, null, wafers));
    }

    private static MouldCutting.Kind kindOf(final MouldFamily family) {
        return switch (family) {
            case SOCKETS -> MouldCutting.Kind.SOCKETS;
            case SLOTS -> MouldCutting.Kind.SLOTS;
            case CONNECTORS -> MouldCutting.Kind.CONNECTORS;
            case FANS -> MouldCutting.Kind.FANS;
            case BEZELS -> MouldCutting.Kind.BEZELS;
            case CABLES -> MouldCutting.Kind.CABLES;
            case JIGS -> MouldCutting.Kind.JIGS;
        };
    }

    private static FilmPrinting.Kind kindOf(final FilmFamily family) {
        return switch (family) {
            case LAYOUTS -> FilmPrinting.Kind.LAYOUTS;
            case PHOTOTOOLS -> FilmPrinting.Kind.PHOTOTOOLS;
        };
    }

    private static MaskWriting.Kind kindOf(final MaskFamily family) {
        return switch (family) {
            case PROCESSORS -> MaskWriting.Kind.PROCESSORS;
            case GRAPHICS -> MaskWriting.Kind.GRAPHICS;
            case MEMORY -> MaskWriting.Kind.MEMORY;
            case PORTABLES -> MaskWriting.Kind.PORTABLES;
            case HASHING -> MaskWriting.Kind.HASHING;
            case LIGHT -> MaskWriting.Kind.LIGHT;
        };
    }

    private static ChipWafers.Step stepOf(final WaferStep step) {
        return switch (step) {
            case EXPOSED -> ChipWafers.Step.EXPOSED;
            case ETCHED -> ChipWafers.Step.ETCHED;
            case DOPED -> ChipWafers.Step.DOPED;
            case FINISHED -> ChipWafers.Step.FINISHED;
        };
    }
}
