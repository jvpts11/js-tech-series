/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.notebook;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.hardware.CaseCooling;
import dev.jstech.computers.hardware.CaseParts;
import dev.jstech.computers.hardware.ComputerDef;
import dev.jstech.computers.hardware.CpuDesign;
import dev.jstech.computers.hardware.CpuSocketId;
import dev.jstech.computers.hardware.CpuSpec;
import dev.jstech.computers.hardware.ExpansionSlotGroup;
import dev.jstech.computers.hardware.FormFactor;
import dev.jstech.computers.hardware.GpuLink;
import dev.jstech.computers.hardware.GpuSpec;
import dev.jstech.computers.hardware.Microarchitecture;
import dev.jstech.computers.hardware.MotherboardSpec;
import dev.jstech.computers.hardware.PcieGeneration;
import dev.jstech.computers.hardware.PsuSpec;
import dev.jstech.computers.hardware.RamForm;
import dev.jstech.computers.hardware.RamGeneration;
import dev.jstech.computers.hardware.RamSpec;
import dev.jstech.computers.hardware.SlotWidth;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.os.HostScope;
import dev.jstech.computers.portable.MobileGraphics;
import dev.jstech.computers.portable.MobileProcessor;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * What a notebook's machine is made of, from its entry in the catalogue (computers/docs/design/computers.md): its own
 * board with the processor soldered on it, the graphics soldered beside it, its memory soldered or in SO-DIMM seats,
 * its storage soldered or in seats of its kind, the supply its charger is, and the small cooling of a notebook. The
 * processor and graphics keep the capacity and the power the catalogue reckons for them, whatever their design.
 *
 * <p>Pure: no part of the game.
 */
public final class NotebookParts {

    /* Every id below is the mod's own. */
    private static final String ID = JsComputers.MODID + ":";
    /**
     * The board of every notebook: its own, soldered, never sold apart; it drives the notebook's screen and carries
     * its Wi-Fi from the first era that had Wi-Fi on.
     */
    public static final FormFactor BOARD =
            FormFactor.declare(new FormFactor(ID + "notebook", "Notebook", true, true, RamForm.SO_DIMM));
    /**
     * The board of a notebook whose Wi-Fi is a card in a slot of its own, as the Mini PCI and Mini PCI Express cards of
     * their years were: it carries none of its own.
     */
    public static final FormFactor CARD_BOARD =
            FormFactor.declare(new FormFactor(ID + "notebook_wifi_card", "Notebook", true, false, RamForm.SO_DIMM));
    /** The storage a notebook's system keeps, as a Personal Computer's does. */
    public static final int STORAGE_SLOTS = 18;
    /** The expansion bays of a notebook every part of which swaps, as a Formwork's four. */
    public static final int EXPANSION_BAYS = 4;
    /* The last year notebooks with memory in seats still took their Wi-Fi as a card. */
    private static final int LAST_WIFI_CARD_YEAR = 2019;
    /* A processor's capacity is its cores times their clock times its design's efficiency, times 40, over this. */
    private static final long CPU_SCALE = 1000L * 1000L * 10L;
    private static final long CPU_FACTOR = 40L;
    private static final long ONE_THREAD = 10L;
    /* A graphics chip's power is its units times their clock times its design's efficiency, over this. */
    private static final long GPU_SCALE = 1000L * 1000L;
    /* An item of memory is a quarter of a megabyte, as the desk parts count. */
    private static final long MB_PER_MEMORY_ITEM = 4L;
    /* How many times its usual draw a notebook can carry away as heat: little, so a gaming one slows down fast. */
    private static final double COOLING_FACTOR = 2.5;
    private static final int LEAST_COOLING_WATTS = 10;
    /* By era, Vintage to Exa: what its charger gives, in watts, and the bus its graphics are on. */
    private static final List<Integer> CHARGER_WATTS = List.of(45, 72, 90, 65, 100, 140);
    private static final List<PcieGeneration> BUSES = List.of(PcieGeneration.PCI, PcieGeneration.AGP_4X,
            PcieGeneration.PCIE_1_0, PcieGeneration.PCIE_3_0, PcieGeneration.PCIE_4_0, PcieGeneration.PCIE_5_0);
    /* By era, the bus of the Wi-Fi card's slot: its era's Wi-Fi card's, the Exa's taking the Advanced's. */
    private static final List<PcieGeneration> WIFI_CARD_BUSES = List.of(PcieGeneration.PCI, PcieGeneration.PCI,
            PcieGeneration.PCIE_2_0, PcieGeneration.PCIE_3_0, PcieGeneration.PCIE_4_0, PcieGeneration.PCIE_4_0);
    /* The memory generations notebooks took, each from the year it came in. */
    private static final List<Map.Entry<Integer, RamGeneration>> MEMORY_FROM = List.of(
            Map.entry(1997, RamGeneration.SDRAM), Map.entry(2002, RamGeneration.DDR),
            Map.entry(2005, RamGeneration.DDR2), Map.entry(2009, RamGeneration.DDR3),
            Map.entry(2015, RamGeneration.DDR4), Map.entry(2020, RamGeneration.DDR5));

    private NotebookParts() {
    }

    /** The processor soldered in {@code model}, doing the work the catalogue reckons for it. */
    public static CpuSpec processor(final NotebookModel model) {
        final MobileProcessor p = model.processor();
        final int cores = p.performanceCores() + p.efficiencyCores();
        final long efficiency = Math.max(1L, Math.round(p.capacity() * (double) CPU_SCALE
                / ((double) cores * p.mhz() * ONE_THREAD * CPU_FACTOR)));
        final Microarchitecture arch = new Microarchitecture(ID + "notebook_" + model.id(), p.design(),
                (int) Math.min(Integer.MAX_VALUE, efficiency));
        final CpuSpec cpu = new CpuSpec(p.era(), p.isa(), CpuSocketId.SOLDERED, cores, p.mhz(),
                (int) Math.max(1L, Math.round(p.watts())), false, CpuDesign.of(arch, ""));
        return p.npuTops() > 0.0 ? cpu.withNpu((int) Math.round(p.npuTops())) : cpu;
    }

    /** The graphics soldered in {@code model}, of the power the catalogue reckons for them. */
    public static GpuSpec graphics(final NotebookModel model) {
        final MobileGraphics g = model.graphics();
        final int units = Math.max(1, g.units());
        final int mhz = Math.max(1, g.mhz());
        final long efficiency = Math.max(1L, Math.round(g.power() * (double) GPU_SCALE / ((double) units * mhz)));
        final Microarchitecture arch = new Microarchitecture(ID + "notebook_graphics_" + model.id(),
                "", (int) Math.min(Integer.MAX_VALUE, efficiency));
        return new GpuSpec(model.era(), bus(model.era()), units, g.memoryMb(),
                (int) Math.max(1L, Math.round(g.watts())), mhz, arch, g.name(), GpuLink.NONE, g.matrix(), true);
    }

    /** The memory generation a notebook of {@code year} took, which its SO-DIMM seats take: EDO before SDRAM. */
    public static RamGeneration memoryGeneration(final int year) {
        RamGeneration generation = RamGeneration.EDO;
        for (final Map.Entry<Integer, RamGeneration> from : MEMORY_FROM) {
            if (year >= from.getKey()) {
                generation = from.getValue();
            }
        }
        return generation;
    }

    /** The memory soldered in {@code model}, none when it sits in seats. */
    public static List<RamSpec> solderedMemory(final NotebookModel model) {
        if (!model.memory().soldered()) {
            return List.of();
        }
        return List.of(new RamSpec(model.era(), memoryGeneration(model.year()),
                Math.max(1L, model.memory().shippedMb() / MB_PER_MEMORY_ITEM), 2, RamForm.SO_DIMM));
    }

    /**
     * How many drives are soldered to {@code model}'s board, none when every drive of it sits in a seat or is a floppy
     * drive. Each is a disk the factory puts in a seat after the seats that swap, which no hand reaches: the system
     * keeps its files on it as on any disk.
     */
    public static int solderedDisks(final NotebookModel model) {
        return model.storage().stream().filter(s -> s.kind() == NotebookStorage.Kind.SOLDERED)
                .mapToInt(NotebookStorage::count).sum();
    }

    /** What each disk seat of {@code model} takes, seat by seat: its drives that swap, in the order they come. */
    public static List<StorageTier> seatTiers(final NotebookModel model) {
        return model.storage().stream().filter(s -> s.kind().swaps())
                .flatMap(s -> Collections.nCopies(s.count(), s.kind().tier()).stream())
                .toList();
    }

    /**
     * Whether {@code model}'s Wi-Fi is a card in a slot of its own, which comes out: a notebook with Wi-Fi whose memory
     * sits in seats, up to the year notebooks stopped taking it as a card, and every Formwork. A thin one whose memory
     * is soldered has its Wi-Fi soldered too.
     */
    public static boolean wifiCard(final NotebookModel model) {
        return model.era().isAtLeast(HardwareEra.LEGACY) && !model.memory().soldered()
                && (model.year() <= LAST_WIFI_CARD_YEAR || model.modular());
    }

    /** The expansion bays of {@code model}: a Formwork's four, none on any other. */
    public static int expansionBays(final NotebookModel model) {
        return model.modular() ? EXPANSION_BAYS : 0;
    }

    /**
     * The board of {@code model}: its processor soldered on it, its graphics in its first slot, its Wi-Fi card's slot
     * after it when its Wi-Fi is a card, and its memory and disks, what is soldered among them as the graphics are
     * among its slots, so a machine's build counts the soldered parts against the board as it counts the seated ones.
     */
    public static MotherboardSpec board(final NotebookModel model) {
        final ExpansionSlotGroup graphics = ExpansionSlotGroup.of(1, bus(model.era()), SlotWidth.X16);
        final ExpansionSlotGroup[] groups = wifiCard(model) ? new ExpansionSlotGroup[] {graphics,
                ExpansionSlotGroup.of(1, byEra(WIFI_CARD_BUSES, model.era()), SlotWidth.X1)}
                : new ExpansionSlotGroup[] {graphics};
        final int memory = model.memory().seats() + solderedMemory(model).size();
        final int disks = model.diskSeats() + solderedDisks(model);
        return MotherboardSpec.grouped(formFactor(model), model.era(), CpuSocketId.SOLDERED, 1,
                Set.of(memoryGeneration(model.year())), memory, disks, groups).withSoldered(processor(model));
    }

    /** The form factor of {@code model}'s board: one with its Wi-Fi soldered, or one taking a Wi-Fi card. */
    public static FormFactor formFactor(final NotebookModel model) {
        return wifiCard(model) ? CARD_BOARD : BOARD;
    }

    /** The supply a notebook is: its charger of its era, its watts what the charger gives. */
    public static PsuSpec supply(final NotebookModel model) {
        return new PsuSpec(chargerWatts(model.era()), 90, true, PsuSpec.DEFAULT_LIFE_DAYS, 1);
    }

    /** What a notebook's charger of {@code era} gives, in watts: 45 to 140, as the chargers of their time did. */
    public static int chargerWatts(final Era era) {
        return byEra(CHARGER_WATTS, era);
    }

    /**
     * A notebook's cooling: built into it, and small. Its heat pipe and fan are made for the two chips soldered under
     * them, so it takes away what its processor and its graphics are rated at, or a few times its usual draw where
     * that is more. A notebook at rest, which draws a third of what its parts are rated at, stays cool; one worked
     * flat out, its memory and disks adding their heat to the chips', slows down.
     */
    public static CaseCooling cooling(final NotebookModel model) {
        final double chips = model.processor().watts() + model.graphics().watts();
        final long watts = Math.round(Math.max(model.averageWatts() * COOLING_FACTOR, chips));
        return new CaseCooling((int) Math.max(LEAST_COOLING_WATTS, watts), 0, 0, 0, true);
    }

    /**
     * What a notebook's machine is: a Personal Computer in its role, on its own board, with its processor, its
     * memory seats, its graphics, its Wi-Fi card's seat when it has one, its disk seats with its soldered disks after
     * them, and its own cooling.
     */
    public static ComputerDef computer(final NotebookModel model) {
        return new ComputerDef(model.era(), Set.of(formFactor(model)), HostScope.PERSONAL_COMPUTER,
                new CaseParts(1, model.memory().seats(), wifiCard(model) ? 1 : 0,
                        model.diskSeats() + solderedDisks(model), 0, STORAGE_SLOTS, 0), cooling(model));
    }

    /* The bus a notebook of {@code era} carries its graphics on. */
    private static PcieGeneration bus(final Era era) {
        return byEra(BUSES, era);
    }

    /*
     * The value of {@code values}, Vintage to Exa, for {@code era}: an era an add-on brings takes the series' era
     * before it, and one after the Exa the Exa's.
     */
    private static <T> T byEra(final List<T> values, final Era era) {
        return values.get(Math.min(HardwareEra.seriesLevel(era), values.size() - 1));
    }
}
