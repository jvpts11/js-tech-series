/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.hardware;

import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * An assembly of components on a motherboard, with a PSU. It never changes once made, so what it draws and whether it
 * is a working computer are worked out the first time they are asked for and kept: a machine asks both many times a
 * tick, and a rack asks them of every server in it.
 */
@TextHolder
public final class ComputerBuild {

    private final MotherboardSpec motherboard;
    private final List<CpuSpec> cpus;
    private final List<IExpansionCardSpec> pcieCards;
    private final List<RamSpec> rams;
    private final PsuSpec psu;
    private final List<DiskSpec> disks;
    private final List<DiskSpec> frontDisks;
    private final int powerDraw;
    @Nullable
    private BuildValidation validation;

    /* What keeps a build from being a working computer. */
    /** What one of a graphics card's threads adds to what a server sends out, in items per tick. */
    public static final double SERVER_GPU_BONUS_PER_THREAD = 0.05;

    private static final TextKey NO_CPU = TextKey.of("jsc.build.no_cpu", "no CPU installed");
    private static final TextKey NO_RAM = TextKey.of("jsc.build.no_ram", "no RAM installed");
    private static final TextKey TOO_MANY_CPUS =
            TextKey.of("jsc.build.too_many_cpus", "too many CPUs: %s installed, %s sockets");
    private static final TextKey WRONG_SOCKET =
            TextKey.of("jsc.build.wrong_socket", "CPU socket %s does not fit board socket %s");
    private static final TextKey MIXED_ISAS = TextKey.of("jsc.build.mixed_isas",
            "CPU instruction set %s does not match the %s of the other processors");
    private static final TextKey TOO_MANY_CARDS =
            TextKey.of("jsc.build.too_many_cards", "too many PCI-e cards: %s installed, %s PCI-e slots");
    private static final TextKey WRONG_BUS = TextKey.of("jsc.build.wrong_bus",
            "expansion card bus family %s is not compatible with board bus %s");
    private static final TextKey SOUND_CARD_ERA = TextKey.of("jsc.build.sound_card_era",
            "a sound card of the %s era does not sit on a board of the %s era");
    private static final TextKey TOO_MANY_SOUND_CARDS = TextKey.of("jsc.build.too_many_sound_cards",
            "one sound card per machine: %s installed");
    private static final TextKey TOO_MANY_RAM =
            TextKey.of("jsc.build.too_many_ram", "too many RAM modules: %s installed, %s slots");
    private static final TextKey WRONG_RAM =
            TextKey.of("jsc.build.wrong_ram", "RAM generation %s not accepted by board");
    private static final TextKey TOO_MANY_DISKS =
            TextKey.of("jsc.build.too_many_disks", "too many disks: %s installed, %s disk slots");
    private static final TextKey PSU_INSUFFICIENT =
            TextKey.of("jsc.build.psu_insufficient", "PSU insufficient: draw %sW exceeds %sW");

    /**
     * @param disks      the disks in the slots the board wires, which its disk slots are counted against
     * @param frontDisks the disks slid into the case's hot-swap bays, which hold, draw and run as the others do but
     *                   take none of the board's disk slots
     */
    public ComputerBuild(final MotherboardSpec motherboard, final List<CpuSpec> cpus,
                         final List<IExpansionCardSpec> pcieCards, final List<RamSpec> rams,
                         final PsuSpec psu, final List<DiskSpec> disks, final List<DiskSpec> frontDisks) {
        this.motherboard = Objects.requireNonNull(motherboard, "motherboard must not be null");
        this.psu = Objects.requireNonNull(psu, "psu must not be null");
        this.cpus = List.copyOf(cpus); // defensive copies, reject null elements
        this.pcieCards = List.copyOf(pcieCards);
        this.rams = List.copyOf(rams);
        this.disks = List.copyOf(disks);
        this.frontDisks = List.copyOf(frontDisks);
        this.powerDraw = drawOfParts();
    }

    /** A build whose disks are all in the slots the board wires. */
    public ComputerBuild(final MotherboardSpec motherboard, final List<CpuSpec> cpus,
                         final List<IExpansionCardSpec> pcieCards, final List<RamSpec> rams,
                         final PsuSpec psu, final List<DiskSpec> disks) {
        this(motherboard, cpus, pcieCards, rams, psu, disks, List.of());
    }

    public ComputerBuild(final MotherboardSpec motherboard, final List<CpuSpec> cpus,
                         final List<IExpansionCardSpec> pcieCards, final List<RamSpec> rams,
                         final PsuSpec psu) {
        this(motherboard, cpus, pcieCards, rams, psu, List.of());
    }

    public MotherboardSpec motherboard() {
        return motherboard;
    }

    public List<CpuSpec> cpus() {
        return cpus;
    }

    public List<IExpansionCardSpec> pcieCards() {
        return pcieCards;
    }

    public List<RamSpec> rams() {
        return rams;
    }

    public PsuSpec psu() {
        return psu;
    }

    /** The disks in the slots the board wires. */
    public List<DiskSpec> disks() {
        return disks;
    }

    /** The disks slid into the case's hot-swap bays. */
    public List<DiskSpec> frontDisks() {
        return frontDisks;
    }

    /** Every disk the build runs: those in the board's slots, then those in the case's hot-swap bays. */
    public List<DiskSpec> allDisks() {
        if (frontDisks.isEmpty()) {
            return disks;
        }
        final List<DiskSpec> all = new ArrayList<>(disks);
        all.addAll(frontDisks);
        return List.copyOf(all);
    }

    /**
     * The instruction set this machine runs, which is its processors'. A build with no processor has none, and
     * {@link #validate()} says so; past validation every processor here answers the same, because a build whose
     * processors disagree is refused there as well.
     */
    @Nullable
    public IsaSpec isa() {
        return this.cpus.isEmpty() ? null : this.cpus.get(0).isa();
    }

    public List<GpuSpec> gpus() {
        final List<GpuSpec> out = new ArrayList<>();
        for (final IExpansionCardSpec card : pcieCards) {
            if (card instanceof GpuSpec gpu) {
                out.add(gpu);
            }
        }
        return out;
    }

    /**
     * The graphics memory this machine can actually use, in MB. A card newer than the slot it sits in
     * still works, but only at the older slot's bandwidth, so it delivers a fraction of what it holds:
     * a modern card in an ancient board runs, and runs badly, which is the honest outcome.
     *
     * <p>This is the single place the sum is computed, so every caller sees the same number.
     */
    public int effectiveVramMb() {
        double sum = 0;
        for (final GpuSpec gpu : gpus()) {
            sum += gpu.vramMb() * gpu.bus().bandwidthFactorIn(motherboard.slotFor(gpu.bus()));
        }
        return (int) Math.round(sum);
    }

    /** Whether any card is seated in a slot older than itself, and so held below its rated speed. */
    public boolean hasBandwidthLimitedCard() {
        for (final IExpansionCardSpec card : pcieCards) {
            if (card.bus().bandwidthFactorIn(motherboard.slotFor(card.bus())) < 1.0) {
                return true;
            }
        }
        return false;
    }

    public List<IExpansionCardSpec> cardsOfKind(final ExpansionCardKind kind) {
        final List<IExpansionCardSpec> out = new ArrayList<>();
        for (final IExpansionCardSpec card : pcieCards) {
            if (card.kind() == kind) {
                out.add(card);
            }
        }
        return out;
    }

    public long totalCapacity() {
        long sum = 0L;
        for (final CpuSpec cpu : cpus) {
            sum += cpu.orchestrationCapacity();
        }
        return sum;
    }

    /**
     * What a server's graphics cards add to what it sends out, in items per tick: each card's threads times
     * {@value #SERVER_GPU_BONUS_PER_THREAD}. It adds to the processor's capacity and never rules it: a card's threads
     * are many, and each is worth a twentieth of an item.
     */
    public long serverGpuBonus() {
        double sum = 0.0;
        for (final GpuSpec gpu : gpus()) {
            sum += gpu.threads() * SERVER_GPU_BONUS_PER_THREAD;
        }
        return Math.round(sum);
    }

    /** The share of the processor's capacity a server's cards add, in whole percent, for its assembly to show. */
    public int serverGpuBonusPercent() {
        final long cpu = totalCapacity();
        return cpu <= 0 ? 0 : (int) Math.round(serverGpuBonus() * 100.0 / cpu);
    }

    public int parallelQueues() {
        /*
         * One base CPU queue plus one extra parallel queue per installed GPU. GPUs are detected
         * the single canonical way, through gpus(), so this never drifts from the GPU accessor.
         */
        return 1 + gpus().size();
    }

    /** The machine's memory, in buffer items: its modules', and what its processors carry in their packages. */
    public long ramBuffer() {
        long sum = packageMemory();
        for (final RamSpec ram : rams) {
            sum += ram.bufferItems();
        }
        return sum;
    }

    /** The memory the processors carry in their packages, in buffer items; 0 for all but Quince's own chips. */
    public long packageMemory() {
        long sum = 0L;
        for (final CpuSpec cpu : cpus) {
            sum += cpu.design().memoryItems();
        }
        return sum;
    }

    public StorageTier fastestDiskTier() {
        StorageTier best = StorageTier.HDD;
        for (final DiskSpec disk : allDisks()) {
            best = best.faster(disk.tier());
        }
        return best;
    }

    /**
     * The lowest staging latency across all installed RAM modules, in ticks. When no RAM is
     * installed this returns zero, and the caller already guards against an empty RAM list through
     * {@link #validate()}, so an empty list here means the build is invalid anyway. Memory in a processor's package
     * sits beside its cores and keeps nothing waiting.
     */
    public int bestRamLatencyTicks() {
        if (packageMemory() > 0) {
            return 0;
        }
        int best = Integer.MAX_VALUE;
        for (final RamSpec ram : rams) {
            best = Math.min(best, ram.latencyTicks());
        }
        return best == Integer.MAX_VALUE ? 0 : best;
    }

    public long totalStorageItems() {
        long sum = 0L;
        for (final DiskSpec disk : allDisks()) {
            sum += disk.capacityItems();
        }
        return sum;
    }

    public long storageMb() {
        long sum = 0L;
        for (final DiskSpec disk : allDisks()) {
            sum += disk.capacityMb();
        }
        return sum;
    }

    /** What every part draws together, in watts. */
    public int powerDraw() {
        return powerDraw;
    }

    /** Whether it is a working computer, and what keeps it from being one. */
    public BuildValidation validate() {
        BuildValidation known = validation;
        if (known == null) {
            known = check();
            validation = known;
        }
        return known;
    }

    public boolean isPowered() {
        return validate().valid();
    }

    @Override
    public boolean equals(@Nullable final Object other) {
        return this == other || other instanceof ComputerBuild build && motherboard.equals(build.motherboard)
                && cpus.equals(build.cpus) && pcieCards.equals(build.pcieCards) && rams.equals(build.rams)
                && psu.equals(build.psu) && disks.equals(build.disks) && frontDisks.equals(build.frontDisks);
    }

    @Override
    public int hashCode() {
        return Objects.hash(motherboard, cpus, pcieCards, rams, psu, disks, frontDisks);
    }

    private int drawOfParts() {
        int draw = 0;
        for (final CpuSpec cpu : cpus) {
            draw += cpu.tdpWatts();
        }
        for (final IExpansionCardSpec card : pcieCards) {
            draw += card.tdpWatts();
        }
        for (final RamSpec ram : rams) {
            draw += ram.tdpWatts();
        }
        for (final DiskSpec disk : allDisks()) {
            draw += disk.tdpWatts();
        }
        return draw;
    }

    private BuildValidation check() {
        final List<Text> problems = new ArrayList<>();

        if (cpus.isEmpty()) {
            problems.add(NO_CPU.text());
        }
        /*
         * Every computer needs RAM to do work: with a zero buffer the CPU has nothing to stage
         * through and can move nothing. A box without RAM is not a working computer, unless its
         * processor carries memory of its own in its package.
         */
        if (rams.isEmpty() && packageMemory() == 0) {
            problems.add(NO_RAM.text());
        }
        if (cpus.size() > motherboard.cpuSlots()) {
            problems.add(TOO_MANY_CPUS.with(cpus.size(), motherboard.cpuSlots()));
        }
        for (final CpuSpec cpu : cpus) {
            if (!cpu.socket().equals(motherboard.socket())) {
                problems.add(WRONG_SOCKET.with(cpu.socket().display(), motherboard.socket().display()));
            }
        }
        /*
         * One machine, one instruction set. Two processors can share a socket and still understand different
         * instructions, and a program cannot run on half a machine, so a build that mixes them is not a computer.
         */
        if (!cpus.isEmpty()) {
            final IsaSpec first = cpus.get(0).isa();
            for (final CpuSpec cpu : cpus) {
                if (!cpu.isa().equals(first)) {
                    problems.add(MIXED_ISAS.with(cpu.isa().name(), first.name()));
                    break;
                }
            }
        }

        if (pcieCards.size() > motherboard.pcieSlots()) {
            problems.add(TOO_MANY_CARDS.with(pcieCards.size(), motherboard.pcieSlots()));
        }
        for (final IExpansionCardSpec card : pcieCards) {
            if (!motherboard.takes(card)) {
                problems.add(WRONG_BUS.with(card.bus().busFamily().label(),
                        motherboard.pcieGeneration().busFamily().label()));
            }
            if (card instanceof SoundCardSpec sound && sound.era() != motherboard.era()) {
                problems.add(SOUND_CARD_ERA.with(sound.era().named(), motherboard.era().named()));
            }
        }
        final int soundCards = cardsOfKind(ExpansionCardKind.SOUND).size();
        if (soundCards > 1) {
            problems.add(TOO_MANY_SOUND_CARDS.with(soundCards));
        }

        if (rams.size() > motherboard.ramSlots()) {
            problems.add(TOO_MANY_RAM.with(rams.size(), motherboard.ramSlots()));
        }
        for (final RamSpec ram : rams) {
            if (!motherboard.acceptedRam().contains(ram.generation())) {
                problems.add(WRONG_RAM.with(ram.generation().label()));
            }
        }

        // Only the disks in the board's slots take one: a hot-swap bay's disk takes none.
        if (disks.size() > motherboard.diskSlots()) {
            problems.add(TOO_MANY_DISKS.with(disks.size(), motherboard.diskSlots()));
        }

        /*
         * An auto-scaling PSU dimensions its output to the build's draw, so it always satisfies the
         * power requirement; only a fixed-wattage PSU can come up short.
         */
        if (!psu.autoScaling()) {
            final int draw = powerDraw();
            if (draw > psu.wattage()) {
                problems.add(PSU_INSUFFICIENT.with(draw, psu.wattage()));
            }
        }

        return new BuildValidation(problems.isEmpty(), problems);
    }
}
