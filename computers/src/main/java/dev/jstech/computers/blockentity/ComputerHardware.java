/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import dev.jstech.computers.hardware.CaseCooling;
import dev.jstech.computers.hardware.CaseFanSpec;
import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.hardware.CoolerSpec;
import dev.jstech.computers.hardware.CoolingFit;
import dev.jstech.computers.hardware.CpuSpec;
import dev.jstech.computers.hardware.DiskSpec;
import dev.jstech.computers.hardware.ExpansionSlotGroup;
import dev.jstech.computers.hardware.GpuBridgeSpec;
import dev.jstech.computers.hardware.GpuSpec;
import dev.jstech.computers.hardware.IExpansionCardSpec;
import dev.jstech.computers.hardware.MachinePorts;
import dev.jstech.computers.hardware.MotherboardSpec;
import dev.jstech.computers.hardware.PsuConditions;
import dev.jstech.computers.hardware.PsuSpec;
import dev.jstech.computers.hardware.RamSpec;
import dev.jstech.computers.item.GpuBridgeItem;
import dev.jstech.computers.os.BoardFirmware;
import dev.jstech.computers.os.raid.MdArrays;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.core.jstechseries.tier.Era;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.function.IntUnaryOperator;
import java.util.stream.IntStream;

/**
 * The parts installed in one computer: the slots they sit in, and what they add up to.
 *
 * <p>The build is worked out from the slots and kept until something in them changes, since it is read
 * many times a tick and the slots change rarely. What this computer will ACCEPT in a slot is not here:
 * that is the machine's own policy, which each kind of computer settles for itself.
 */
final class ComputerHardware {

    private final AbstractComputerBlockEntity machine;
    private final ComputerHardwareLayout layout;
    private final ItemStackHandler handler;
    @Nullable
    private ComputerBuild cached;
    /* What its cooling comes to, worked out with the build and kept as long. */
    private CoolingFit cooling = CoolingFit.NONE;
    /*
     * Whether those parts make a computer that can be switched on, settled when the build is and not on every
     * ask. The question is asked of every machine on every tick, through isRunning, and answering it walks the
     * four lists of parts and makes a list and a verdict of its own to do it.
     */
    private boolean powered;
    private boolean dirty = true;
    /*
     * Whether its parts were put in under an earlier version's rules, which let any seat hold any card its board took
     * and a Personal Computer take a workstation's board: they go on running as they did until its board is changed.
     */
    private boolean older;
    /** The part each slot held when it last changed, so the one that comes out can be named after it has gone. */
    private final ItemStack[] seated;

    /* The rules its parts were put in under, kept with them; a save from before there was more than one says none. */
    private static final String RULES = "Rules";
    private static final int RULES_TODAY = 1;

    ComputerHardware(final AbstractComputerBlockEntity machine, final ComputerHardwareLayout layout) {
        this.machine = machine;
        this.layout = layout;
        this.seated = new ItemStack[layout.totalSlots()];
        Arrays.fill(this.seated, ItemStack.EMPTY);
        this.handler = new ItemStackHandler(layout.totalSlots()) {
            @Override
            protected void onContentsChanged(final int slot) {
                ComputerHardware.this.dirty = true;
                final ItemStack before = ComputerHardware.this.seated[slot];
                final ItemStack now = getStackInSlot(slot);
                ComputerHardware.this.seated[slot] = now.copy();
                // A part out of its slot, or swapped for another, is a part taken out of the machine.
                if (!before.isEmpty() && (now.isEmpty() || !ItemStack.isSameItem(before, now))) {
                    if (slot == layout.motherboardSlot()) {
                        ComputerHardware.this.older = false;
                    }
                    ComputerHardware.this.machine.partTaken(slot, before);
                }
                ComputerHardware.this.machine.hardwareChanged();
            }

            @Override
            public ItemStack extractItem(final int slot, final int amount, final boolean simulate) {
                if (!simulate && amount > 0) {
                    ComputerHardware.this.diskLeaves(slot, ItemStack.EMPTY);
                }
                return super.extractItem(slot, amount, simulate);
            }

            @Override
            public void setStackInSlot(final int slot, final ItemStack stack) {
                ComputerHardware.this.diskLeaves(slot, stack);
                super.setStackInSlot(slot, stack);
            }

            @Override
            public boolean isItemValid(final int slot, final ItemStack stack) {
                return ComputerHardware.this.machine.isValidForSlot(slot, stack);
            }

            @Override
            public int getSlotLimit(final int slot) {
                return 1;
            }
        };
    }

    ItemStackHandler handler() {
        return this.handler;
    }

    /** Where this computer's slots are: which one takes the board, which ones take disks, and how many. */
    ComputerHardwareLayout layout() {
        return this.layout;
    }

    /** Says the parts have changed, so the build is worked out again the next time anyone asks. */
    void markDirty() {
        this.dirty = true;
    }

    /** What the installed parts add up to, or null when they do not make a computer. */
    @Nullable
    ComputerBuild current() {
        if (this.dirty) {
            this.cached = compute();
            this.powered = this.cached != null && this.cached.isPowered() && !PsuConditions.failed(psu());
            this.cooling = computeCooling();
            this.dirty = false;
        }
        return this.cached;
    }

    /** What its cooling comes to as the parts stand: the case's, its coolers' and its fans' watts. */
    CoolingFit cooling() {
        current();
        return this.cooling;
    }

    /** The cooler over processor {@code index}, or null for none. */
    @Nullable
    CoolerSpec cooler(final int index) {
        return index < this.layout.coolerCount()
                ? HardwareRegistry.cooler(this.handler.getStackInSlot(this.layout.coolerStart() + index)) : null;
    }

    /** The fan seats the water coolers' radiators take, of the case {@code cooling}. */
    Set<Integer> radiatorSeats(final CaseCooling cooling) {
        final List<CoolerSpec> coolers = new ArrayList<>(this.layout.coolerCount());
        for (int i = 0; i < this.layout.coolerCount(); i++) {
            coolers.add(cooler(i));
        }
        return cooling.radiatorSeats(coolers);
    }

    /** Whether the installed parts make a computer that can be switched on: a failed power supply makes none. */
    boolean valid() {
        current();
        return this.powered;
    }

    /** Whether the board in its slot came out of the chain blank: switched on, the machine turns its fans only. */
    boolean firmwareMissing() {
        return BoardFirmware.blank(this.handler.getStackInSlot(this.layout.motherboardSlot()));
    }

    /** The power supply in its slot, the stack itself, which carries the supply's wear; empty for none. */
    ItemStack psu() {
        return this.handler.getStackInSlot(this.layout.psuSlot());
    }

    /**
     * Whether it runs on a board its case takes no more, put in it by an earlier version: a workstation's, in a
     * Personal Computer.
     */
    boolean keepsOlderBoard() {
        final ItemStack board = this.handler.getStackInSlot(this.layout.motherboardSlot());
        return this.older && !this.machine.isAcceptedBoard(board) && this.machine.tookBoardBefore(board);
    }

    /**
     * Whether the second row of a workstation's board has anything to show in a case that takes none: such a board,
     * kept from an earlier version, or what is left in the row once the board is out.
     */
    boolean keepsSecondRow() {
        if (keepsOlderBoard()) {
            return true;
        }
        for (int i = 1; i < this.layout.cpuCount(); i++) {
            if (!this.handler.getStackInSlot(this.layout.cpuSlot(i)).isEmpty()) {
                return true;
            }
        }
        for (int i = this.layout.ramFor(1); i < this.layout.ramCount(); i++) {
            if (!this.handler.getStackInSlot(this.layout.ramSlot(i)).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Its parts came with an assembled computer, which may have been put together by an earlier version: they are
     * judged as that one did when today's rules would leave it dark, or with no picture.
     */
    void placedWithItsParts() {
        this.older = false;
        this.dirty = true;
        if (!valid() || MachinePorts.videoOutputs(current()) == 0) {
            this.older = true;
            this.dirty = true;
            this.older = valid();
            this.dirty = true;
        }
    }

    void save(final CompoundTag tag, final HolderLookup.Provider registries, final String key) {
        final CompoundTag saved = this.handler.serializeNBT(registries);
        if (!this.older) {
            saved.putInt(RULES, RULES_TODAY);
        }
        tag.put(key, saved);
    }

    void load(final CompoundTag tag, final HolderLookup.Provider registries, final String key) {
        if (tag.contains(key)) {
            /*
             * The handler takes its size from what was saved, and a machine saved before its layout grew (the bays
             * came after the disks) would come back short of the new slots. Each part keeps its own slot number, so
             * reading the old parts into a handler of today's size puts every one back where it was.
             */
            final CompoundTag saved = tag.getCompound(key).copy();
            saved.putInt("Size", this.layout.totalSlots());
            this.handler.deserializeNBT(registries, saved);
            for (int slot = 0; slot < this.seated.length; slot++) {
                this.seated[slot] = this.handler.getStackInSlot(slot).copy();
            }
            this.older = saved.getInt(RULES) < RULES_TODAY
                    && !this.handler.getStackInSlot(this.layout.motherboardSlot()).isEmpty();
        }
    }

    /** How many of the layout's 5.25-inch bays the case really has, of the {@code caseBays} on its front. */
    int caseBays(final int caseBays) {
        return Math.min(this.layout.bayCount(), caseBays);
    }

    /** What the whole machine can hold, in mB-equivalent, or nothing when the parts do not make a computer. */
    long capacity() {
        return valid() ? current().totalCapacity() : 0L;
    }

    long ramBuffer() {
        return valid() ? current().ramBuffer() : 0L;
    }

    /*
     * Slot availability as the installed board offers it, read from the board alone with no PSU needed, so the
     * assembly GUI lights up the usable slots the moment a board goes in.
     */

    int boardCpuSlots() {
        final MotherboardSpec board = board();
        return board == null ? 0 : Math.min(this.layout.cpuCount(), board.cpuSlots());
    }

    /* The memory a workstation's case uses goes by the processors its board carries: a second row for a second. */
    int boardRamSlots() {
        final MotherboardSpec board = board();
        return board == null ? 0 : Math.min(this.layout.ramFor(boardCpuSlots()), board.ramSlots());
    }

    /* The memory modules the board seats, as items, so what a module is beyond its spec (a PIM one) can be read. */
    List<ItemStack> seatedRam() {
        final List<ItemStack> found = new ArrayList<>();
        for (int i = 0; i < boardRamSlots(); i++) {
            final ItemStack stack = this.handler.getStackInSlot(this.layout.ramSlot(i));
            if (!stack.isEmpty()) {
                found.add(stack);
            }
        }
        return found;
    }

    int boardPcieSlots() {
        final MotherboardSpec board = board();
        return board == null ? 0 : Math.min(this.layout.pcieCount(), board.pcieSlots());
    }

    int boardDiskSlots() {
        final MotherboardSpec board = board();
        return board == null ? 0 : Math.min(this.layout.diskCount(), board.diskSlots());
    }

    /**
     * The hardware era of the installed motherboard, or null when no board is present. Read from the board
     * alone, so the assembly GUI can adopt the era's skin the moment a board goes in.
     */
    @Nullable
    Era installedEra() {
        final MotherboardSpec board = board();
        return board == null ? null : board.era();
    }

    int installedCpus() {
        final ComputerBuild build = current();
        return build == null ? 0 : build.cpus().size();
    }

    int installedRam() {
        final ComputerBuild build = current();
        return build == null ? 0 : build.rams().size();
    }

    int installedGpus() {
        final ComputerBuild build = current();
        return build == null ? 0 : build.gpus().size();
    }

    /** The best CPU clock in MHz across the installed CPUs, or 0 when the parts make no computer. */
    int maxCpuMhz() {
        final ComputerBuild build = current();
        if (build == null) {
            return 0;
        }
        int max = 0;
        for (final CpuSpec cpu : build.cpus()) {
            max = Math.max(max, cpu.freqMhz());
        }
        return max;
    }

    /**
     * The usable VRAM in MB across the installed GPUs, or 0 when the parts make no computer. A card seated in
     * a slot older or narrower than itself is slower and keeps its memory whole.
     */
    int totalVramMb() {
        final ComputerBuild build = current();
        return build == null ? 0 : build.effectiveVramMb();
    }

    int installedDisks() {
        final ComputerBuild build = current();
        return build == null ? 0 : build.disks().size();
    }

    /** The board installed, or null when the board slot is empty or holds something else. */
    @Nullable
    private MotherboardSpec board() {
        final BuiltInParts builtIn = this.machine.builtInParts();
        return builtIn != null ? builtIn.board()
                : HardwareRegistry.board(this.handler.getStackInSlot(this.layout.motherboardSlot()));
    }

    @Nullable
    private ComputerBuild compute() {
        final BuiltInParts builtIn = this.machine.builtInParts();
        if (builtIn != null) {
            return compute(builtIn);
        }
        final ItemStack boardStack = this.handler.getStackInSlot(this.layout.motherboardSlot());
        final MotherboardSpec motherboard = HardwareRegistry.board(boardStack);
        if (motherboard == null || !this.machine.isAcceptedBoard(boardStack) && !keepsOlderBoard()) {
            /*
             * A board this computer does not accept (wrong form factor or wrong era) yields no build, so a
             * direct setStackInSlot or a board installed before an era gate existed can never run the machine.
             */
            return null;
        }
        final PsuSpec psu = HardwareRegistry.psu(this.handler.getStackInSlot(this.layout.psuSlot()));
        if (psu == null) {
            return null;
        }
        /*
         * Every count is clamped to what the installed board exposes, so a part in a slot the board
         * does not offer is ignored.
         */
        // A processor soldered on the board is the machine's, whatever its seat holds.
        final List<CpuSpec> cpus = motherboard.soldered() != null ? List.of(motherboard.soldered())
                : seated(boardCpuSlots(), this.layout::cpuSlot, stack -> {
                    final CpuSpec cpu = HardwareRegistry.cpu(stack);
                    return cpu == null ? null : this.machine.tuned(stack, cpu);
                });
        final List<RamSpec> rams = new ArrayList<>(seated(boardRamSlots(), this.layout::ramSlot,
                HardwareRegistry::ram));
        for (final ItemStack stack : this.machine.moduleMemory()) {
            add(rams, HardwareRegistry.ram(stack));
        }
        final List<IExpansionCardSpec> pcieCards = new ArrayList<>();
        // Each card keeps the seat it was put in, whose slot of the board it sits in.
        final List<Integer> cardSeats = new ArrayList<>();
        // The cards behind a module's switch sit past the board's own slots, each at the board's best of its bus.
        int behindSwitch = motherboard.pcieSlots();
        for (int i = 0; i < Math.min(this.layout.pcieCount(), motherboard.pcieSlots()); i++) {
            final IExpansionCardSpec card = HardwareRegistry.card(this.handler.getStackInSlot(
                    this.layout.pcieStart() + i));
            if (card == null) {
                continue;
            }
            final ExpansionSlotGroup slot = motherboard.slotAt(i);
            if (!this.older) {
                pcieCards.add(card);
                cardSeats.add(i);
            } else if (slot == null || slot.takes(card)) {
                pcieCards.add(asItWas(card));
                cardSeats.add(i);
            } else if (card.fits(motherboard.slotFor(card.bus()))) {
                // Judged by the whole board, as it was when it was put in; one no slot of it takes is left out.
                pcieCards.add(asItWas(card));
                cardSeats.add(behindSwitch++);
            }
        }
        for (final ItemStack stack : this.machine.moduleCards()) {
            final IExpansionCardSpec card = HardwareRegistry.card(stack);
            if (card != null) {
                pcieCards.add(card);
                cardSeats.add(behindSwitch++);
            }
        }
        final List<DiskSpec> disks = seatedDisks(motherboard);
        // The disks in the case's hot-swap bays, which hold, draw and run as the board's do.
        final List<DiskSpec> frontDisks = new ArrayList<>();
        for (int bay = 0; bay < this.machine.frontDiskSlots(); bay++) {
            add(frontDisks, HardwareRegistry.disk(this.machine.frontDisk(bay)));
        }
        // The bridge across the linked graphics cards, in the case's own slot when it has one.
        final GpuBridgeSpec bridge = this.layout.bridgeSlot() < 0 ? null
                : GpuBridgeItem.of(this.handler.getStackInSlot(this.layout.bridgeSlot()));
        return this.machine.fed(new ComputerBuild(motherboard, cpus, pcieCards, rams, psu, disks, frontDisks, cardSeats,
                bridge));
    }

    /*
     * A machine built with parts no seat holds, as a notebook is: those, and on top the memory and the disks its
     * seats hold, as many as its board has seats for.
     */
    private ComputerBuild compute(final BuiltInParts builtIn) {
        final MotherboardSpec motherboard = builtIn.board();
        final List<RamSpec> rams = new ArrayList<>(builtIn.rams());
        rams.addAll(seated(Math.min(this.layout.ramCount(), motherboard.ramSlots()), this.layout::ramSlot,
                HardwareRegistry::ram));
        final List<DiskSpec> disks = new ArrayList<>(builtIn.disks());
        disks.addAll(seatedDisks(motherboard));
        // The cards built in come first, each in the slot of its place among them; the cards seated follow in theirs.
        final int soldered = builtIn.cards().size();
        final List<IExpansionCardSpec> cards = new ArrayList<>(builtIn.cards());
        final List<Integer> cardSeats = new ArrayList<>(IntStream.range(0, soldered).boxed().toList());
        final int seats = Math.min(this.layout.pcieCount(), Math.max(0, motherboard.pcieSlots() - soldered));
        for (int i = 0; i < seats; i++) {
            final IExpansionCardSpec card = HardwareRegistry.card(this.handler.getStackInSlot(
                    this.layout.pcieStart() + i));
            if (card != null) {
                cards.add(card);
                cardSeats.add(soldered + i);
            }
        }
        return new ComputerBuild(motherboard, builtIn.cpus(), cards, rams, builtIn.psu(), disks, List.of(),
                cardSeats, null);
    }

    /*
     * {@code card} as it was in an earlier version: every graphics card lit a monitor then, and a computer whose only
     * one is a compute card today would have lost its picture.
     */
    private static IExpansionCardSpec asItWas(final IExpansionCardSpec card) {
        return card instanceof GpuSpec gpu ? gpu.withOutputs() : card;
    }

    /* The disks in the disk seats, as many as both the case and {@code board} have. */
    private List<DiskSpec> seatedDisks(final MotherboardSpec board) {
        return seated(Math.min(this.layout.diskCount(), board.diskSlots()), i -> this.layout.diskStart() + i,
                HardwareRegistry::disk);
    }

    /*
     * What the parts in the first {@code count} seats are, seat {@code i} in slot {@code slotOf(i)}; an empty seat
     * and a part of no kind it reads left out.
     */
    private <S> List<S> seated(final int count, final IntUnaryOperator slotOf,
                               final Function<ItemStack, S> spec) {
        final List<S> found = new ArrayList<>(Math.max(0, count));
        for (int i = 0; i < count; i++) {
            add(found, spec.apply(this.handler.getStackInSlot(slotOf.applyAsInt(i))));
        }
        return found;
    }

    /*
     * The coolers over the processors the board seats and the fans in the seats the case has, less those a radiator
     * takes; a computer cooled from outside it has none of this.
     */
    private CoolingFit computeCooling() {
        final CaseCooling cooling = this.machine.computer().cooling();
        if (!this.machine.computer().cooled()) {
            return CoolingFit.NONE;
        }
        final List<CoolerSpec> coolers = new ArrayList<>();
        int bare = 0;
        final int processors = Math.min(boardCpuSlots(), this.layout.coolerCount());
        for (int i = 0; i < processors; i++) {
            final CpuSpec cpu = HardwareRegistry.cpu(this.handler.getStackInSlot(this.layout.cpuSlot(i)));
            // A module carrying its own heat sink is cooled by it, as a stock cooler would have been in its seat.
            final CoolerSpec cooler = cpu != null && cpu.design().heatSinkWatts() > 0
                    ? new CoolerSpec(cpu.era(), CoolerSpec.Kind.STOCK, cpu.design().heatSinkWatts()) : cooler(i);
            coolers.add(cooler);
            // A closed machine's maker built its processors' cooling in: none of them is bare.
            if (cooler == null && cpu != null && !cooling.builtIn()) {
                bare++;
            }
        }
        // A water cooler's radiator holds its seats wherever its pump sits, on a socket the board has or not.
        final Set<Integer> radiators = radiatorSeats(cooling);
        final List<CaseFanSpec> fans = new ArrayList<>();
        final int seats = Math.min(cooling.fans(), this.layout.fanCount());
        int turning = 0;
        for (int seat = 0; seat < seats; seat++) {
            final CaseFanSpec fan = radiators.contains(seat) ? null
                    : HardwareRegistry.caseFan(this.handler.getStackInSlot(this.layout.fanStart() + seat));
            fans.add(fan);
            turning += fan == null ? 0 : 1;
        }
        // What its modules carry away from outside the case adds to what the case, the coolers and the fans do.
        return new CoolingFit(cooling.budgetWatts(coolers, fans) + this.machine.moduleCoolingWatts(), turning,
                seats - radiators.size(), bare);
    }

    /* A disk about to come out of its slot, {@code coming} in its place: a software array it is in keeps its items. */
    private void diskLeaves(final int slot, final ItemStack coming) {
        if (this.layout.isDisk(slot) && this.machine.getLevel() instanceof ServerLevel) {
            MdArrays.diskLeaves(this.machine, this.handler.getStackInSlot(slot), coming);
        }
    }

    private static <S> void add(final List<S> into, final @Nullable S part) {
        if (part != null) {
            into.add(part);
        }
    }
}
