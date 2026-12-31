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
import java.util.function.IntPredicate;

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
    private final List<Integer> cardSeats;
    @Nullable
    private final GpuBridgeSpec bridge;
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
    private static final TextKey TOO_WIDE = TextKey.of("jsc.build.too_wide",
            "an %s card does not go in an %s slot");
    /* The least of its throughput a card keeps however old or narrow its slot: slow, not a wall. */
    private static final double SLOT_FLOOR = 0.125;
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
     * @param cardSeats  the seat each card sits in, counted from 0 along the board, in the cards' order
     * @param bridge     the bridge across its linked graphics cards, or null
     */
    public ComputerBuild(final MotherboardSpec motherboard, final List<CpuSpec> cpus,
                         final List<IExpansionCardSpec> pcieCards, final List<RamSpec> rams,
                         final PsuSpec psu, final List<DiskSpec> disks, final List<DiskSpec> frontDisks,
                         final List<Integer> cardSeats, @Nullable final GpuBridgeSpec bridge) {
        this.motherboard = Objects.requireNonNull(motherboard, "motherboard must not be null");
        this.psu = Objects.requireNonNull(psu, "psu must not be null");
        this.cpus = List.copyOf(cpus); // defensive copies, reject null elements
        this.pcieCards = List.copyOf(pcieCards);
        this.rams = List.copyOf(rams);
        this.disks = List.copyOf(disks);
        this.frontDisks = List.copyOf(frontDisks);
        this.cardSeats = List.copyOf(cardSeats);
        this.bridge = bridge;
        if (this.cardSeats.size() != this.pcieCards.size()) {
            throw new IllegalArgumentException("every card has its seat: " + this.pcieCards.size() + " cards, "
                    + this.cardSeats.size() + " seats");
        }
        this.powerDraw = drawOfParts();
    }

    /** A build with no bridge across its cards. */
    public ComputerBuild(final MotherboardSpec motherboard, final List<CpuSpec> cpus,
                         final List<IExpansionCardSpec> pcieCards, final List<RamSpec> rams,
                         final PsuSpec psu, final List<DiskSpec> disks, final List<DiskSpec> frontDisks,
                         final List<Integer> cardSeats) {
        this(motherboard, cpus, pcieCards, rams, psu, disks, frontDisks, cardSeats, null);
    }

    /** A build whose cards sit in the board's first seats, one after another. */
    public ComputerBuild(final MotherboardSpec motherboard, final List<CpuSpec> cpus,
                         final List<IExpansionCardSpec> pcieCards, final List<RamSpec> rams,
                         final PsuSpec psu, final List<DiskSpec> disks, final List<DiskSpec> frontDisks) {
        this(motherboard, cpus, pcieCards, rams, psu, disks, frontDisks, inOrder(pcieCards.size()));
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

    /** The seat each card sits in, counted from 0 along the board, in the cards' order. */
    public List<Integer> cardSeats() {
        return cardSeats;
    }

    /** The bridge across its linked graphics cards, or null. */
    @Nullable
    public GpuBridgeSpec bridge() {
        return bridge;
    }

    /** The same build fed by {@code supply} instead of its own: an AI Server on its rack's Power Shelf. */
    public ComputerBuild withSupply(final PsuSpec supply) {
        return new ComputerBuild(motherboard, cpus, pcieCards, rams, supply, disks, frontDisks, cardSeats, bridge);
    }

    /**
     * The same build fed by {@code supply}, with only the cards whose seat {@code fed} says has its watts: a Mining
     * Computer's, whose cards are shared among up to four supplies ({@link RigPower}).
     */
    public ComputerBuild fedBy(final IntPredicate fed, final PsuSpec supply) {
        final List<IExpansionCardSpec> cards = new ArrayList<>(pcieCards.size());
        final List<Integer> seats = new ArrayList<>(cardSeats.size());
        for (int i = 0; i < pcieCards.size(); i++) {
            if (fed.test(cardSeats.get(i))) {
                cards.add(pcieCards.get(i));
                seats.add(cardSeats.get(i));
            }
        }
        return new ComputerBuild(motherboard, cpus, cards, rams, supply, disks, frontDisks, seats, bridge);
    }

    /**
     * The same build with {@code more} cards beside its own, each behind a switch past the board's own slots, as a
     * rack's Accelerator Pool lends them over CXL: each runs at the board's best slot of its bus, and none of them
     * takes one of the board's slots.
     */
    public ComputerBuild withCardsBehindSwitch(final List<IExpansionCardSpec> more) {
        if (more.isEmpty()) {
            return this;
        }
        final List<IExpansionCardSpec> cards = new ArrayList<>(pcieCards);
        final List<Integer> seats = new ArrayList<>(cardSeats);
        int seat = motherboard.pcieSlots();
        for (final int taken : cardSeats) {
            seat = Math.max(seat, taken + 1);
        }
        for (final IExpansionCardSpec card : more) {
            cards.add(card);
            seats.add(seat++);
        }
        return new ComputerBuild(motherboard, cpus, cards, rams, psu, disks, frontDisks, seats, bridge);
    }

    /**
     * The same build with every card on a GPU baseboard, an AI Server's, instead of in the board's slots: each runs at
     * the bus the board has for it, and no slot's width keeps one out or its lanes hold it back, so the baseboard's
     * eight are eight whatever slots the board has.
     */
    public ComputerBuild onBaseboard() {
        final List<Integer> seats = new ArrayList<>(pcieCards.size());
        for (int i = 0; i < pcieCards.size(); i++) {
            seats.add(motherboard.pcieSlots() + i);
        }
        return new ComputerBuild(motherboard, cpus, pcieCards, rams, psu, disks, frontDisks, seats, bridge);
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
     * The graphics memory this machine can actually use, in MB: all its cards hold. A slot older or narrower than its
     * card slows the card ({@link Graphics#cut}) and never takes its memory, which is soldered on the card itself.
     *
     * <p>This is the single place the sum is computed, so every caller sees the same number.
     */
    public int effectiveVramMb() {
        int sum = 0;
        for (final Graphics unit : graphics()) {
            sum += unit.vramMb();
        }
        return sum;
    }

    /**
     * The machine's graphics (computers/docs/design/hardware.md): each card on its own, and the cards linked into one
     * as one, where its first card sits.
     */
    public List<Graphics> graphics() {
        final LinkedGraphics linked = linkedGraphics();
        final List<Graphics> out = new ArrayList<>();
        for (int i = 0; i < pcieCards.size(); i++) {
            if (!(pcieCards.get(i) instanceof GpuSpec gpu)) {
                continue;
            }
            if (linked == null || !linked.joins(i)) {
                out.add(new Graphics(gpu, 1, slotFactorAt(i), 1.0, gpu.vramMb()));
            } else if (i == linked.cards().getFirst()) {
                double cut = 1.0;
                for (final int at : linked.cards()) {
                    cut = Math.min(cut, slotFactorAt(at));
                }
                out.add(new Graphics(gpu, linked.cards().size(), cut, linked.gain(), linked.vramMb()));
            }
        }
        return out;
    }

    /**
     * The graphics as the parallel queues of Operations take them, one each: a card on its own, and the cards a bridge
     * joins together. Cards that link over the bus by themselves keep a queue each: no bridge was put across them to
     * trade their queues for one stronger, and a Mainframe full of them would work fewer Operations at once for it.
     */
    public List<Graphics> queueGraphics() {
        final LinkedGraphics linked = linkedGraphics();
        if (linked == null || linked.link().bridged()) {
            return graphics();
        }
        final List<Graphics> out = new ArrayList<>();
        for (int i = 0; i < pcieCards.size(); i++) {
            if (pcieCards.get(i) instanceof GpuSpec gpu) {
                out.add(new Graphics(gpu, 1, slotFactorAt(i), 1.0, gpu.vramMb()));
            }
        }
        return out;
    }

    /** The graphics cards linked into one, or null when none are. */
    @Nullable
    public LinkedGraphics linkedGraphics() {
        return linkCheck(bridge).linked();
    }

    /** Whether the cards link with {@code over} across them in place of the build's own bridge, and why not. */
    public LinkedGraphics.Check linkCheck(@Nullable final GpuBridgeSpec over) {
        return LinkedGraphics.check(pcieCards, lanes(motherboard, cardSeats), over);
    }

    /**
     * The lanes each card gets from its slot on {@code board}, the cards sitting in {@code seats}: those its slot is
     * wired with, fewer when it shares them with a filled slot of its pair; x16 for a slot of a bus before PCI
     * Express, which has no lanes to count.
     */
    public static List<SlotWidth> lanes(final MotherboardSpec board, final List<Integer> seats) {
        final List<SlotWidth> out = new ArrayList<>(seats.size());
        for (int i = 0; i < seats.size(); i++) {
            final ExpansionSlotGroup group = board.slotAt(seats.get(i));
            out.add(group == null || group.bus().family() != ExpansionBus.PCIE ? SlotWidth.X16
                    : lanesOf(board, seats, i, group));
        }
        return out;
    }

    /** Whether any card is seated in a slot older or narrower than itself, and so held below its rated speed. */
    public boolean hasBandwidthLimitedCard() {
        for (int i = 0; i < pcieCards.size(); i++) {
            if (slotFactorAt(i) < 1.0) {
                return true;
            }
        }
        return false;
    }

    /** Each graphics card's {@link #slotFactor}, in the order {@link #gpus} lists them, each in its own slot. */
    public List<Double> gpuSlotFactors() {
        final List<Double> out = new ArrayList<>();
        for (int i = 0; i < pcieCards.size(); i++) {
            if (pcieCards.get(i) instanceof GpuSpec) {
                out.add(slotFactorAt(i));
            }
        }
        return out;
    }

    /**
     * How much of its throughput {@code card} keeps in the slot it sits in (computers/docs/design/hardware.md): each
     * generation the slot is older than the card halves it, and so does each halving of the card's lanes the slot is
     * wired short of, a slot sharing its lanes with a filled one of its pair giving half; never below an eighth. A
     * card with no speed of its own keeps it all. Of two cards alike, it is the first one's.
     */
    public double slotFactor(final IExpansionCardSpec card) {
        final int at = pcieCards.indexOf(card);
        return at < 0 ? card.bus().bandwidthFactorIn(motherboard.slotFor(card.bus())) : slotFactorAt(at);
    }

    /* The slot factor of the card at {@code at} in the card list, in the slot it sits in. */
    private double slotFactorAt(final int at) {
        final IExpansionCardSpec card = pcieCards.get(at);
        final ExpansionSlotGroup group = motherboard.slotAt(cardSeats.get(at));
        if (group == null) {
            return card.bus().bandwidthFactorIn(motherboard.slotFor(card.bus()));
        }
        int steps = Math.max(0, card.bus().generation() - group.bus().generation());
        if (card.hasSpeed() && group.bus().busFamily() == ExpansionBus.PCIE) {
            steps += card.width().stepsShortOf(lanesOf(motherboard, cardSeats, at, group));
        }
        return steps == 0 ? 1.0 : Math.max(SLOT_FLOOR, Math.pow(0.5, steps));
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
         * One base CPU queue plus one extra parallel queue per graphics card, cards a bridge links into one counting
         * as one: separate cards give more queues, bridged ones a stronger single queue.
         */
        return 1 + queueGraphics().size();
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
                && psu.equals(build.psu) && disks.equals(build.disks) && frontDisks.equals(build.frontDisks)
                && cardSeats.equals(build.cardSeats) && Objects.equals(bridge, build.bridge);
    }

    @Override
    public int hashCode() {
        return Objects.hash(motherboard, cpus, pcieCards, rams, psu, disks, frontDisks, cardSeats, bridge);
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

        // Only the cards in the board's slots take one: a card behind a module's switch takes none.
        final long onBoard = cardSeats.stream().filter(seat -> seat < motherboard.pcieSlots()).count();
        if (onBoard > motherboard.pcieSlots()) {
            problems.add(TOO_MANY_CARDS.with(onBoard, motherboard.pcieSlots()));
        }
        for (int i = 0; i < pcieCards.size(); i++) {
            final IExpansionCardSpec card = pcieCards.get(i);
            // The slot of the card's own seat: a card goes where it was put, as on a real board.
            final ExpansionSlotGroup slot = motherboard.slotAt(cardSeats.get(i));
            // Behind a module's switch a card runs on the board's bus for it, which it has to fit.
            final PcieGeneration behind = slot == null && cardSeats.get(i) >= motherboard.pcieSlots()
                    ? motherboard.slotFor(card.bus()) : null;
            if (behind != null && !card.fits(behind)) {
                problems.add(WRONG_BUS.with(card.bus().busFamily().label(), behind.busFamily().label()));
            } else if (slot != null && !card.fits(slot.bus())) {
                problems.add(WRONG_BUS.with(card.bus().busFamily().label(), slot.bus().busFamily().label()));
            } else if (slot != null && !slot.takes(card)) {
                problems.add(TOO_WIDE.with(card.width().label(), slot.width().label()));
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
            if (ram.form() != motherboard.formFactor().memory()
                    || !motherboard.acceptedRam().contains(ram.generation())) {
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

    /*
     * The lanes the card at {@code at} gets from its slot {@code group}: those it is wired with, or, when its group
     * shares them with another of its pair that holds a card too, no more than half the wider one's, as a board made
     * for two linked cards runs both at x8 and its first slot at x16 alone.
     */
    private static SlotWidth lanesOf(final MotherboardSpec board, final List<Integer> seats, final int at,
                                     final ExpansionSlotGroup group) {
        if (group.pair() == 0) {
            return group.wired();
        }
        for (int i = 0; i < seats.size(); i++) {
            final ExpansionSlotGroup other = board.slotAt(seats.get(i));
            if (i != at && other != null && other != group && other.pair() == group.pair()) {
                final SlotWidth wider = other.wired().lanes() > group.wired().lanes() ? other.wired() : group.wired();
                final SlotWidth shared = wider.halved();
                return shared.lanes() < group.wired().lanes() ? shared : group.wired();
            }
        }
        return group.wired();
    }

    /* The seats 0 to {@code count} - 1, a card in each in the order they stand. */
    private static List<Integer> inOrder(final int count) {
        final List<Integer> seats = new ArrayList<>(count);
        for (int seat = 0; seat < count; seat++) {
            seats.add(seat);
        }
        return seats;
    }

    /**
     * One of the machine's graphics (computers/docs/design/hardware.md): a card on its own, or cards linked into one.
     *
     * @param card   the card, the first of a linked group
     * @param cards  how many cards it is
     * @param cut    what its slot leaves it, the least a linked card's slot leaves
     * @param gain   what its cards give together, times one; 1 for a card on its own
     * @param vramMb its video memory: the card's, or the group's, mirrored or pooled
     */
    public record Graphics(GpuSpec card, int cards, double cut, double gain, int vramMb) {

        /** What it does in items per tick, its slot's cut and its link's gain counted; never below one. */
        public long power() {
            return Math.max(1L, Math.round(card.power() * cut * gain));
        }
    }
}
