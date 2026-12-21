/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.neural;

import dev.jstech.computers.ExaGraphics;
import dev.jstech.computers.ai.ModelFile;
import dev.jstech.computers.ai.TokensPerTick;
import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.hardware.NpuCardSpec;
import dev.jstech.computers.hardware.PcieGeneration;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.Optional;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Tallas HX1 (computers/docs/design/ai.md): a PCI Express card with one model cast into its silicon, up to nine
 * billion parameters. The model is cast at the lithography, from its file; the card then serves only that model, as if
 * it were always loaded, very fast and on little power, in a Workstation Computer or another strong computer. It never
 * trains nor changes, and it serves no other model: it is no neural processor for the rest.
 */
public final class Hx1Cards {

    /** The card's hardware: an Exa card on PCI Express 6.0, its tokens from its TOPS, and 25 W. */
    public static final NpuCardSpec SPEC = new NpuCardSpec(HardwareEra.EXA, PcieGeneration.PCIE_6_0, 360, 18_432, 25);
    /** The largest model a card is cast with. */
    public static final long MOST_PARAMETERS = 9_000_000_000L;

    private Hx1Cards() {
    }

    /** The model cast into the Tallas HX1 in {@code computer}, when it has one with a model in it. */
    public static Optional<ModelFile> castIn(final IOsHost computer) {
        if (!(computer instanceof AbstractComputerBlockEntity machine)) {
            return Optional.empty();
        }
        final ItemStackHandler slots = machine.getHardware();
        for (int i = 0; i < slots.getSlots(); i++) {
            final Optional<ModelFile> cast = castOn(slots.getStackInSlot(i));
            if (cast.isPresent()) {
                return cast;
            }
        }
        return Optional.empty();
    }

    /** The model cast into {@code card}, when it is a Tallas HX1 with one. */
    public static Optional<ModelFile> castOn(final ItemStack card) {
        if (card.isEmpty() || card.getItem() != ExaGraphics.TALLAS_HX1.get()) {
            return Optional.empty();
        }
        return Optional.ofNullable(card.get(ComputingComponents.CAST_MODEL.get())).map(ModelFile::read);
    }

    /** {@code card} with {@code model} cast into it; a model too large for the card is refused, empty. */
    public static ItemStack cast(final ItemStack card, final ModelFile model) {
        if (model.parameters() > MOST_PARAMETERS || !model.trained()) {
            return ItemStack.EMPTY;
        }
        final ItemStack out = card.copyWithCount(1);
        out.set(ComputingComponents.CAST_MODEL.get(), model.write());
        return out;
    }

    /** The tokens a card generates each tick with its model: its TOPS, as a neural processor's. */
    public static long tokens() {
        return TokensPerTick.infer(0L, 0L, SPEC.tops(), 1_000);
    }

    /** Whether {@code spec} is the HX1's, which serves only its model and adds nothing to the rest. */
    public static boolean isHx1(final Object spec) {
        return SPEC.equals(spec);
    }
}
