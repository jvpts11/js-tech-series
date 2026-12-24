/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.hardware;

import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

/**
 * Immutable specification of a motherboard, the chassis that bounds an assembly: which CPU socket and how many of
 * them, how many RAM slots and which generations they accept, how many expansion slots and their bus generation, and
 * how many disks. Its device ports come with its era, as {@link MachinePorts} counts them.
 *
 * <p>Its slots come in groups, as a real chipset lays them (computers/docs/design/hardware.md): the video slot, then
 * the slots for other cards, each group of a bus, a width and the lanes it is wired with. A card goes in the slot of
 * the seat it is put in, so the groups are in the order their slots stand on the board, the first seat first.
 *
 * <p>Some boards of a time when one bus was taking over from another carry slots of both, as a server board of the
 * mid-1990s had ISA slots beside its PCI ones: {@code olderBus} is the bus of those, or null on a board of one bus.
 *
 * @param pcieGeneration the bus of its first group, its video slot's
 * @param pcieSlots      how many slots its groups have
 * @param olderBus       the older bus the board also has slots of, or null when it has only {@code pcieGeneration}'s
 * @param slotGroups     its slots, group by group, in the order they stand
 * @param soldered       the processor soldered on it, as the SPARKstations 1 and 5 carried theirs, or null on a board
 *                       whose processors sit in its sockets; a board with one has the {@link CpuSocketId#SOLDERED}
 *                       socket and one processor seat, which takes nothing else
 */
@ApiStatus.Experimental
public record MotherboardSpec(FormFactor formFactor,
                              Era era,
                              CpuSocketId socket,
                              int cpuSlots,
                              Set<RamGeneration> acceptedRam,
                              int ramSlots,
                              PcieGeneration pcieGeneration,
                              int pcieSlots,
                              int diskSlots,
                              @Nullable PcieGeneration olderBus,
                              List<ExpansionSlotGroup> slotGroups,
                              @Nullable CpuSpec soldered) {

    /* How many of a two-bus board's slots are of the older bus, the last of its slots. */
    private static final int OLDER_SLOTS = 2;

    /** A board whose processors sit in its sockets, its slots standing in {@code slotGroups}. */
    public MotherboardSpec(final FormFactor formFactor, final Era era, final CpuSocketId socket,
                           final int cpuSlots, final Set<RamGeneration> acceptedRam, final int ramSlots,
                           final PcieGeneration pcieGeneration, final int pcieSlots, final int diskSlots,
                           @Nullable final PcieGeneration olderBus, final List<ExpansionSlotGroup> slotGroups) {
        this(formFactor, era, socket, cpuSlots, acceptedRam, ramSlots, pcieGeneration, pcieSlots, diskSlots, olderBus,
                slotGroups, null);
    }

    /** A board with slots of one bus, every one as wide as the bus's widest card. */
    public MotherboardSpec(final FormFactor formFactor, final Era era, final CpuSocketId socket,
                           final int cpuSlots, final Set<RamGeneration> acceptedRam, final int ramSlots,
                           final PcieGeneration pcieGeneration, final int pcieSlots, final int diskSlots) {
        this(formFactor, era, socket, cpuSlots, acceptedRam, ramSlots, pcieGeneration, pcieSlots, diskSlots, null);
    }

    /**
     * A board with slots of its bus and, as its last two, slots of {@code olderBus}, every one as wide as can be; its
     * first slot is of its own bus however few it has.
     */
    public MotherboardSpec(final FormFactor formFactor, final Era era, final CpuSocketId socket,
                           final int cpuSlots, final Set<RamGeneration> acceptedRam, final int ramSlots,
                           final PcieGeneration pcieGeneration, final int pcieSlots, final int diskSlots,
                           @Nullable final PcieGeneration olderBus) {
        this(formFactor, era, socket, cpuSlots, acceptedRam, ramSlots, pcieGeneration, pcieSlots, diskSlots, olderBus,
                plainGroups(pcieGeneration, pcieSlots, olderBus));
    }

    public MotherboardSpec {
        Objects.requireNonNull(formFactor, "formFactor must not be null");
        Objects.requireNonNull(era, "era must not be null");
        Objects.requireNonNull(socket, "socket must not be null");
        Objects.requireNonNull(pcieGeneration, "pcieGeneration must not be null");
        acceptedRam = Set.copyOf(acceptedRam); // defensive copy + null-checks elements
        if (acceptedRam.isEmpty()) {
            throw new IllegalArgumentException("acceptedRam must not be empty");
        }
        if (cpuSlots <= 0) {
            throw new IllegalArgumentException("cpuSlots must be > 0; got " + cpuSlots);
        }
        if (ramSlots <= 0) {
            throw new IllegalArgumentException("ramSlots must be > 0; got " + ramSlots);
        }
        if (pcieSlots < 0) {
            throw new IllegalArgumentException("pcieSlots must be >= 0; got " + pcieSlots);
        }
        if (diskSlots < 0) {
            throw new IllegalArgumentException("diskSlots must be >= 0; got " + diskSlots);
        }
        if (soldered != null && (socket != CpuSocketId.SOLDERED || cpuSlots != 1)) {
            throw new IllegalArgumentException("a board with its processor soldered has the soldered socket and one "
                    + "seat; got " + socket + " and " + cpuSlots);
        }
        slotGroups = List.copyOf(slotGroups);
        final int grouped = slotGroups.stream().mapToInt(ExpansionSlotGroup::count).sum();
        if (grouped != pcieSlots) {
            throw new IllegalArgumentException("its groups have " + grouped + " slots, and the board says "
                    + pcieSlots);
        }
    }

    /**
     * A board whose slots stand in {@code groups}, as its real chipset lays them, the video slot's first: its bus is
     * the first group's, and a group of another family of bus is its older one.
     */
    public static MotherboardSpec grouped(final FormFactor formFactor, final Era era, final CpuSocketId socket,
                                          final int cpuSlots, final Set<RamGeneration> acceptedRam,
                                          final int ramSlots, final int diskSlots, final ExpansionSlotGroup... groups) {
        final PcieGeneration bus = groups.length == 0 ? PcieGeneration.PCI : groups[0].bus();
        PcieGeneration older = null;
        int slots = 0;
        for (final ExpansionSlotGroup group : groups) {
            slots += group.count();
            if (older == null && group.bus().busFamily() != bus.busFamily()) {
                older = group.bus();
            }
        }
        return new MotherboardSpec(formFactor, era, socket, cpuSlots, acceptedRam, ramSlots, bus, slots, diskSlots,
                older, List.of(groups));
    }

    /**
     * This board with {@code cpu} soldered on it in place of a socket: the {@link CpuSocketId#SOLDERED} socket and
     * one seat, which the soldered processor fills.
     */
    public MotherboardSpec withSoldered(final CpuSpec cpu) {
        return new MotherboardSpec(formFactor, era, CpuSocketId.SOLDERED, 1, acceptedRam, ramSlots, pcieGeneration,
                pcieSlots, diskSlots, olderBus, slotGroups, Objects.requireNonNull(cpu, "cpu"));
    }

    /** The group of the slot at {@code seat}, counted from 0 along the board; null past its last slot. */
    @Nullable
    public ExpansionSlotGroup slotAt(final int seat) {
        int first = 0;
        for (final ExpansionSlotGroup group : slotGroups) {
            if (seat >= first && seat < first + group.count()) {
                return group;
            }
            first += group.count();
        }
        return null;
    }

    /**
     * Whether the board has its sound built in, so a machine plays without a sound card. Boards had it from the
     * Transition on, as the HD Audio of the late 2000s; the boards before it give only the speaker in the case.
     */
    public boolean hasOnBoardAudio() {
        return era.isAtLeast(HardwareEra.TRANSITION);
    }

    /**
     * Whether the board drives a screen by itself: a server board carries a management controller with a plain screen
     * output for its console, and an all-in-one's board its graphics. Any other board shows a picture only through a
     * graphics card, or through a processor with graphics on its die.
     */
    public boolean hasOwnVideo() {
        return formFactor.drivesAScreen();
    }

    /**
     * Whether the board carries its Wi-Fi, speaking its era's, so its machine joins a Wi-Fi with no card: an
     * all-in-one's board does, from the first era that had Wi-Fi on (computers/docs/design/wireless.md).
     */
    public boolean hasBuiltInWifi() {
        return formFactor.carriesWifi() && era.isAtLeast(HardwareEra.LEGACY);
    }

    /** Whether {@code card} goes in one of the board's slots: of its bus, and wide enough or with a riser. */
    public boolean takes(final IExpansionCardSpec card) {
        for (final ExpansionSlotGroup group : slotGroups) {
            if (group.takes(card)) {
                return true;
            }
        }
        return false;
    }

    /** The slot a card on {@code bus} sits in: one of the older bus when it is of that one, else of the board's own. */
    public PcieGeneration slotFor(final PcieGeneration bus) {
        return olderBus != null && bus.compatibleWith(olderBus) ? olderBus : pcieGeneration;
    }

    /*
     * The groups of a board that says only its bus and how many slots: all of them full width, the older bus last. The
     * first is always the board's own, its video slot, so the older bus never takes every slot of a small board.
     */
    private static List<ExpansionSlotGroup> plainGroups(final PcieGeneration bus, final int slots,
                                               @Nullable final PcieGeneration olderBus) {
        final List<ExpansionSlotGroup> groups = new ArrayList<>();
        final int older = olderBus == null ? 0 : Math.clamp(slots - 1L, 0, OLDER_SLOTS);
        if (slots - older > 0) {
            groups.add(full(slots - older, bus));
        }
        if (older > 0) {
            groups.add(full(older, olderBus));
        }
        return groups;
    }

    /* Slots of {@code bus} as wide as its widest card: x16 for PCI Express, no width before it. */
    private static ExpansionSlotGroup full(final int count, final PcieGeneration bus) {
        return bus.busFamily() == ExpansionBus.PCIE ? ExpansionSlotGroup.of(count, bus, SlotWidth.X16)
                : ExpansionSlotGroup.legacy(count, bus);
    }
}
