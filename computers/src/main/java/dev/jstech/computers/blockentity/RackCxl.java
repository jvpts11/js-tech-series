/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import dev.jstech.computers.eventlog.EventLevel;
import dev.jstech.computers.eventlog.NetworkEvents;
import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.hardware.DiskSpec;
import dev.jstech.computers.hardware.RamSpec;
import dev.jstech.computers.item.RackUnitItem;
import dev.jstech.computers.item.ServerItem;
import dev.jstech.computers.neural.NeuralDemand;
import dev.jstech.computers.os.MachineMemory;
import dev.jstech.computers.os.RamLedger;
import dev.jstech.computers.rack.CxlLending;
import dev.jstech.computers.rack.RackLayout;
import dev.jstech.computers.registry.HardwareRegistry;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;

/**
 * A rack's CXL lending at work (computers/docs/design/servers-and-racks.md): every second, with a CXL Switch mounted,
 * who of its servers borrows which of its Memory Pools' modules and its Accelerator Pools' cards
 * ({@link CxlLending}), and what each server's pinned reserve is. A server's pooled memory counts in full in its
 * memory, and at half in the items it moves a tick, CXL's memory answering about twice as slowly as its own. A pool
 * taken out or a module pulled is gone from the next second's loans, and the server shrinks with it.
 */
final class RackCxl {

    private final AbstractServerHostBlockEntity rack;
    private final Map<Integer, Reserve> reserves = new HashMap<>();
    private CxlLending.Loans loans = CxlLending.Loans.NONE;

    /* How often the loans are worked out again, in ticks: a second. */
    private static final int EVERY = 20;
    private static final String RESERVES = "CxlReserves";

    RackCxl(final AbstractServerHostBlockEntity rack) {
        this.rack = rack;
    }

    /**
     * What the player pinned for the server in a row: the memory, in megabytes, and the cards it is lent whatever its
     * demand.
     */
    record Reserve(long mb, int cards) {

        static final Reserve NONE = new Reserve(0L, 0);
    }

    /** Each second, who borrows what now; true when the loans changed, so the rack's players are told. */
    boolean tick(final ServerLevel level) {
        if (level.getGameTime() % EVERY != 0) {
            return false;
        }
        final List<Integer> modules = rack.frontSlotsOf(RackLayout.SlotRole.MODULE);
        final long[] moduleMb = new long[modules.size()];
        for (int m = 0; m < moduleMb.length; m++) {
            moduleMb[m] = moduleMb(rack.getFrontSlots().getStackInSlot(modules.get(m)));
        }
        final List<CxlLending.Borrower> borrowers = borrowers();
        final CxlLending.Loans now = CxlLending.lend(hasSwitch(), borrowers, moduleMb, cardsHeld().size(), loans);
        if (now.equals(loans)) {
            return false;
        }
        final Map<Integer, Long> before = new HashMap<>();
        for (final CxlLending.Borrower server : borrowers) {
            before.put(server.slot(), pooledMb(server.slot()));
        }
        loans = now;
        for (final CxlLending.Borrower server : borrowers) {
            lostFrom(level, server, before.getOrDefault(server.slot(), 0L));
        }
        return true;
    }

    /** The loans as they stand. */
    CxlLending.Loans loans() {
        return loans;
    }

    /** The memory lent to the server in {@code row}, in megabytes. */
    long pooledMb(final int row) {
        final List<Integer> modules = rack.frontSlotsOf(RackLayout.SlotRole.MODULE);
        long mb = 0L;
        for (final int m : loans.modulesOf(row)) {
            mb += m < modules.size() ? moduleMb(rack.getFrontSlots().getStackInSlot(modules.get(m))) : 0L;
        }
        return mb;
    }

    /** The buffer items the pooled memory of the server in {@code row} adds: at half, CXL answering slower. */
    long pooledBufferItems(final int row) {
        return pooledMb(row) / RamLedger.MB_PER_BUFFER_ITEM / 2L;
    }

    /** The cards lent to the server in {@code row}, as their stacks in their sleds. */
    List<ItemStack> pooledCards(final int row) {
        final List<ItemStack> held = cardsHeld();
        final List<ItemStack> out = new ArrayList<>();
        for (final int c : loans.cardsOf(row)) {
            if (c < held.size()) {
                out.add(held.get(c));
            }
        }
        return out;
    }

    /** What the player pinned for the server in {@code row}. */
    Reserve reserveOf(final int row) {
        return reserves.getOrDefault(row, Reserve.NONE);
    }

    /** Pins {@code reserve} for the server in {@code row}; none to let it go. */
    void pin(final int row, final Reserve reserve) {
        if (reserve.mb() <= 0L && reserve.cards() <= 0) {
            reserves.remove(row);
        } else {
            reserves.put(row, reserve);
        }
    }

    void save(final CompoundTag tag) {
        final ListTag list = new ListTag();
        for (final Map.Entry<Integer, Reserve> entry : reserves.entrySet()) {
            final CompoundTag one = new CompoundTag();
            one.putInt("Row", entry.getKey());
            one.putLong("Mb", entry.getValue().mb());
            one.putInt("Cards", entry.getValue().cards());
            list.add(one);
        }
        tag.put(RESERVES, list);
    }

    void load(final CompoundTag tag) {
        reserves.clear();
        for (final Tag one : tag.getList(RESERVES, Tag.TAG_COMPOUND)) {
            final CompoundTag reserve = (CompoundTag) one;
            pin(reserve.getInt("Row"), new Reserve(reserve.getLong("Mb"), reserve.getInt("Cards")));
        }
    }

    /*
     * A pool that went down, its box taken out or its modules pulled, as pulling the modules: the server had less
     * than it still needs, so its system weighs its memory again and closes what no longer fits, as each system does
     * when it runs out, and the event log says what happened. Memory given back as its demand fell is no loss.
     */
    private void lostFrom(final ServerLevel level, final CxlLending.Borrower server, final long hadMb) {
        final long nowMb = pooledMb(server.slot());
        final long needMb = Math.max(server.reserveMb(), CxlLending.memoryNeed(server));
        if (nowMb >= hadMb || nowMb >= needMb) {
            return;
        }
        rack.logBay(level, server.slot(), EventLevel.WARN,
                NetworkEvents.CXL_MEMORY_LOST.with(DiskSpec.sizeLabel(hadMb - nowMb)));
        rack.unitHost(server.slot()).weighMemory();
    }

    /** Whether a CXL Switch is mounted: no lending without one. */
    boolean hasSwitch() {
        for (int row = 0; row < AbstractServerHostBlockEntity.CAPACITY_U; row++) {
            if (RackUnitItem.is(rack.getServers().getStackInSlot(row), RackUnitItem.Kind.CXL_SWITCH)) {
                return true;
            }
        }
        return false;
    }

    /* The rack's servers that run, each with its own memory, what its ledger spends and its pinned reserve. */
    private List<CxlLending.Borrower> borrowers() {
        final List<CxlLending.Borrower> out = new ArrayList<>();
        for (int row = 0; row < AbstractServerHostBlockEntity.CAPACITY_U; row++) {
            if (!(rack.getServers().getStackInSlot(row).getItem() instanceof ServerItem)) {
                continue;
            }
            final ComputerBuild build = rack.buildAt(row);
            if (build == null) {
                continue;
            }
            final long ownMb = build.ramBuffer() * RamLedger.MB_PER_BUFFER_ITEM;
            final long usedMb = MachineMemory.ledgerOf(rack.unitHost(row)).usedMb();
            final Reserve reserve = reserveOf(row);
            // A server with models loaded asks for the pool's idle cards, to serve its INFERs faster.
            final int wants = NeuralDemand.serving(rack.getLevel(), rack.unitHost(row)) ? cardsHeld().size() : 0;
            out.add(new CxlLending.Borrower(row, ownMb, usedMb, wants, reserve.mb(), reserve.cards()));
        }
        return out;
    }

    /* The cards in the Accelerator Pools' sleds, in rack order, the empty sleds left out. */
    private List<ItemStack> cardsHeld() {
        final List<ItemStack> out = new ArrayList<>();
        for (final int slot : rack.frontSlotsOf(RackLayout.SlotRole.CARD)) {
            final ItemStack card = rack.getFrontSlots().getStackInSlot(slot);
            if (!card.isEmpty()) {
                out.add(card);
            }
        }
        return out;
    }

    /* What a pool module holds, in megabytes: none for an empty tray. */
    private static long moduleMb(final ItemStack stack) {
        final RamSpec ram = HardwareRegistry.ram(stack);
        return ram == null ? 0L : ram.bufferItems() * RamLedger.MB_PER_BUFFER_ITEM;
    }
}
