/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.item;

import dev.jstech.computers.hardware.CpuSpec;
import dev.jstech.computers.hardware.GpuBridgeSpec;
import dev.jstech.computers.hardware.GpuLink;
import dev.jstech.computers.hardware.PcieGeneration;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * The lines every hardware component's tooltip shares. A board seats only parts of its own generation,
 * so the generation has to be readable on the part itself, because otherwise the only way to find out whether
 * two pieces go together is to try them in the slot and watch nothing happen.
 *
 * <p>One place, so the wording cannot drift between a CPU and the memory it has to match.
 */
@TextHolder
public final class HardwareTooltip {

    /** The small print of an expansion card: its tier, what it draws and the slot it takes. */
    public static final TextKey TIER_POWER_BUS =
            TextKey.of("jsc.item.hardware_tooltip.tier_power_bus", "%s  -  %s W  -  %s");

    /** What a part draws: "65 W". */
    public static final TextKey WATTS = TextKey.of("jsc.item.hardware_tooltip.watts", "%s W");

    /** How much an item weighs on a disk of the part's era: "16 MB per item". */
    public static final TextKey MB_PER_ITEM = TextKey.of("jsc.item.hardware_tooltip.mb_per_item", "%s MB per item");

    /** An instruction set and the width of its word: "x86-64, 64-bit". */
    private static final TextKey ISA = TextKey.of("jsc.item.hardware_tooltip.isa", "%s, %s-bit");

    /** The design a chip is built on, with its codename: "Architecture: Centro Conroe". */
    private static final TextKey DESIGN = TextKey.of("jsc.item.hardware_tooltip.design", "Architecture: %s");

    /* The slot a card fits, by the family of its bus. */
    private static final TextKey FITS_ISA = TextKey.of("jsc.item.hardware_tooltip.fits_isa", "Fits an ISA slot");
    private static final TextKey FITS_PCI = TextKey.of("jsc.item.hardware_tooltip.fits_pci", "Fits a PCI slot");
    private static final TextKey FITS_AGP = TextKey.of("jsc.item.hardware_tooltip.fits_agp", "Fits an AGP slot");
    private static final TextKey FITS_PCIE = TextKey.of("jsc.item.hardware_tooltip.fits_pcie", "Fits a PCI-e slot");
    private static final TextKey FITS_SBUS = TextKey.of("jsc.item.hardware_tooltip.fits_sbus", "Fits an SBus slot");
    private static final TextKey BRIDGE = TextKey.of("jsc.item.hardware_tooltip.bridge", "Links %s %s cards into one");
    private static final TextKey LINKS = TextKey.of("jsc.item.hardware_tooltip.links", "Links with other cards: %s");

    private HardwareTooltip() {
    }

    /** What a bridge links: "Links 2 SLX cards into one". */
    public static Component bridgeLine(final GpuBridgeSpec bridge) {
        return GameText.component(BRIDGE.with(bridge.ways(), bridge.link().label()));
    }

    /** Appends how a graphics card links with others, when it does: "Links with other cards: SLX". */
    public static void appendLink(final List<Component> tooltip, final GpuLink link) {
        if (link != GpuLink.NONE) {
            tooltip.add(GameText.component(LINKS.with(link.label())).withStyle(ChatFormatting.DARK_GRAY));
        }
    }

    /** Appends the slot a card fits, by the family of its bus: "Fits a PCI slot". */
    public static void appendSlot(final List<Component> tooltip, final PcieGeneration bus) {
        final TextKey fits = switch (bus.busFamily()) {
            case ISA -> FITS_ISA;
            case PCI -> FITS_PCI;
            case AGP -> FITS_AGP;
            case PCIE -> FITS_PCIE;
            case SBUS -> FITS_SBUS;
        };
        tooltip.add(GameText.component(fits).withStyle(ChatFormatting.DARK_GRAY));
    }

    /**
     * Appends the design a chip is built on, which is what tells two chips of one clock apart: a newer design does
     * more in each tick of it. Nothing is appended for a part whose design and codename are both unnamed.
     *
     * @param label the design and the codename as one name, "Centro Conroe", "Kepler GK110"; names, not words
     */
    public static void appendDesign(final List<Component> tooltip, final String label) {
        if (!label.isEmpty()) {
            tooltip.add(GameText.component(DESIGN.with(label)).withStyle(ChatFormatting.GRAY));
        }
    }

    /**
     * Appends the component's hardware generation, the axis that decides what fits with what, in the
     * colour of that generation's screens so the era reads before the word does.
     */
    public static void appendEra(final List<Component> tooltip, final Era era) {
        if (era == null) {
            return;
        }
        tooltip.add(eraName(era, era.named()));
    }

    /** {@code text} in the colour of {@code era}'s screens: the one styling every era mention shares. */
    public static Component eraName(final Era era, final Text text) {
        return GameText.component(text).withStyle(style -> style.withColor(era.colour()));
    }

    /**
     * How a processor's instruction set reads wherever it is shown: "x86-64, 64-bit". The word size comes from the
     * instruction set rather than from the era, since it is the instruction set's own, and one place says it so a
     * chip's tooltip and a machine's screens cannot come to word it differently.
     */
    public static Text isa(final CpuSpec cpu) {
        return ISA.with(cpu.isa().name(), cpu.isa().bits());
    }
}
