/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.chain;

import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.text.Text;
import java.util.Map;
import java.util.Objects;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.ApiStatus;

/**
 * A chip of your mod's, made on the chain as this mod's are: its mask written at the Lithography Station of its era
 * from the lithography program's lists, its wafer exposed through it and passed from machine to machine, and the
 * finished wafer cut into the chip at the Packaging Line.
 *
 * <p>The items are your mod's, and so is each step's recipe, which it brings as data, one of the machine's kind: the
 * exposure with the mask as what it does not use up, then the etching, the doping, the finishing and the packaging.
 * This says what they are, so the station shows the wafer it exposes and each wafer says which machine it goes to.
 *
 * @param id     your chip's id
 * @param family the list of the lithography program its mask is on
 * @param era    the era of the station that exposes it, whose masks the computer of the era before writes
 * @param name   what the program calls its mask, "Lab 1 processor"
 * @param mask   its mask
 * @param chip   the chip the finished wafer is cut into
 * @param wafers its wafer after each step: all four, or the exposed and the finished alone for one whose pattern is
 *               evaporated, as a qubit's is
 */
@ApiStatus.Experimental
public record ChipDef(ResourceLocation id, MaskFamily family, Era era, Text name, ItemLike mask, ItemLike chip,
                      Map<WaferStep, ItemLike> wafers) {

    public ChipDef {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(family, "family");
        Objects.requireNonNull(era, "era");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(mask, "mask");
        Objects.requireNonNull(chip, "chip");
        wafers = Map.copyOf(wafers);
        if (!wafers.containsKey(WaferStep.EXPOSED) || !wafers.containsKey(WaferStep.FINISHED)) {
            throw new IllegalArgumentException("the chip " + id + " has no exposed or no finished wafer");
        }
        if (wafers.containsKey(WaferStep.ETCHED) != wafers.containsKey(WaferStep.DOPED)) {
            throw new IllegalArgumentException("the chip " + id + " has a wafer etched and never doped, or doped and"
                    + " never etched");
        }
    }
}
