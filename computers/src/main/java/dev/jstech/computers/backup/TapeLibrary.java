/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.backup;

import dev.jstech.computers.blockentity.AbstractModularCabinetBlockEntity;
import dev.jstech.computers.blockentity.AbstractServerHostBlockEntity;
import dev.jstech.computers.blockentity.IServerHost;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.item.TapeItem;
import dev.jstech.computers.mainframe.AbstractMainframeModuleBlockEntity;
import dev.jstech.computers.rack.NetworkCabinets;
import dev.jstech.computers.rack.RackLayout;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.jstechseries.network.ServerNode;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * One Tape Library as the Backup Service sees it: the 2U unit topped at a row of a rack, or a Mainframe's Tape Library
 * Module, its tapes of its own era and its drive (computers/docs/design/servers-and-racks.md,
 * computers/docs/design/computers.md). A rack's library serves the network of the servers in its rack, a module the
 * network of its Mainframe, and the network calls each by its host's number among its own and the row it is topped at.
 */
public final class TapeLibrary {

    private final ITapeHost host;
    private final int row;
    private final Era era;
    private final int rackNumber;

    private TapeLibrary(final ITapeHost host, final int row, final Era era, final int rackNumber) {
        this.host = host;
        this.row = row;
        this.era = era;
        this.rackNumber = rackNumber;
    }

    /** The library topped at {@code row} of {@code host}, or null when none is; its host numbered 0. */
    @Nullable
    public static TapeLibrary at(final ITapeHost host, final int row) {
        return at(host, row, 0);
    }

    /**
     * Every library of {@code network}: those in the racks of its servers, rack by rack, top row first, then the Tape
     * Library Modules of its Mainframe and of its gateways, numbered on after the racks.
     */
    public static List<TapeLibrary> of(final ServerLevel level, final NetworkUuid network) {
        final List<TapeLibrary> out = new ArrayList<>();
        int number = 0;
        for (final ServerRackBlockEntity rack : racksOf(level, network)) {
            number++;
            for (final RackLayout.Unit unit : rack.mountedUnits()) {
                final TapeLibrary library = unit.role() == RackLayout.Role.LIBRARY
                        ? at(rack, unit.topU(), number) : null;
                if (library != null) {
                    out.add(library);
                }
            }
        }
        for (final AbstractModularCabinetBlockEntity cabinet : cabinetsOf(level, network)) {
            for (final ITapeHost module : cabinet.modules().of(ITapeHost.class)) {
                number++;
                final TapeLibrary library = at(module, 0, number);
                if (library != null) {
                    out.add(library);
                }
            }
        }
        return out;
    }

    /** The library of {@code network} topped at {@code row} of the host at {@code hostPos}, or null when none is. */
    @Nullable
    public static TapeLibrary find(final ServerLevel level, final NetworkUuid network, final long hostPos,
                                   final int row) {
        for (final TapeLibrary library : of(level, network)) {
            if (library.host.tapeHostPos().asLong() == hostPos && library.row == row) {
                return library;
            }
        }
        return null;
    }

    /**
     * The library of {@code network} a job's {@code target} names: the one that stands where it did when the job was
     * made or, with none there any more, the one of its row still beside the computer it was beside, wherever a train
     * or a structure took them both. Null when neither is there.
     */
    @Nullable
    public static TapeLibrary find(final ServerLevel level, final NetworkUuid network,
                                   final BackupJob.Target target) {
        final TapeLibrary there = find(level, network, target.rack(), target.row());
        if (there != null || !target.hasCompany()) {
            return there;
        }
        for (final TapeLibrary library : of(level, network)) {
            if (library.row == target.row() && library.module() == target.drive()
                    && library.company().contains(target.server())) {
                return library;
            }
        }
        return null;
    }

    /** This library as a job writes it down: where it stands, its row, and a computer that is where it is. */
    public BackupJob.Target target() {
        final List<UUID> company = company();
        final long at = host.tapeHostPos().asLong();
        return company.isEmpty() ? BackupJob.Target.library(at, row)
                : BackupJob.Target.library(at, row, company.getFirst(), module());
    }

    /**
     * The racks holding {@code network}'s servers, in the order the network lists its servers, and after them those on
     * its cable with every server off: a library works off its rack's own cable, whatever the servers beside it do.
     */
    public static List<ServerRackBlockEntity> racksOf(final ServerLevel level, final NetworkUuid network) {
        final NetworkSystem system = NetworkSystem.get(level);
        final Set<ServerRackBlockEntity> racks = new LinkedHashSet<>();
        for (final ServerNode server : system.serversOf(network)) {
            system.locationOf(server.nodeUuid()).ifPresent(at -> {
                if (Loaded.blockEntity(level, BlockPos.of(at.rackPos())) instanceof ServerRackBlockEntity rack) {
                    racks.add(rack);
                }
            });
        }
        for (final AbstractServerHostBlockEntity cabinet : NetworkCabinets.on(network)) {
            if (cabinet instanceof ServerRackBlockEntity rack && !rack.isRemoved() && rack.getLevel() == level) {
                racks.add(rack);
            }
        }
        return List.copyOf(racks);
    }

    /** What it is held in: a rack, or a Mainframe's Tape Library Module. */
    public ITapeHost host() {
        return host;
    }

    /** The row it is topped at; a module's is 0. */
    public int row() {
        return row;
    }

    /** Its host's number among its network's, from 1, or 0 when it was found without its network. */
    public int rackNumber() {
        return rackNumber;
    }

    /** The format of the tapes it takes, those of its own era. */
    public TapeFormat format() {
        return TapeFormat.of(era);
    }

    /** The drive, which winds one tape at a time. */
    public TapeDrive drive() {
        return host.tapeDrive(row);
    }

    /** What its drive is doing for the Backup Service, or null when nothing. */
    @Nullable
    public TapeWork work() {
        return host.tapeWork(row);
    }

    /** How many slots it has. */
    public int slots() {
        return host.tapeSlots(row).size();
    }

    /** The tape in slot {@code n}, counted from 0, or an empty stack. */
    public ItemStack tape(final int n) {
        final List<Integer> slots = host.tapeSlots(row);
        return n >= 0 && n < slots.size() ? host.tapes().getStackInSlot(slots.get(n)) : ItemStack.EMPTY;
    }

    /** What the tape in slot {@code n} holds; blank for an empty slot. */
    public TapeContents contents(final int n) {
        return TapeItem.contents(tape(n));
    }

    /** Writes onto the tape in slot {@code n} what it holds now. */
    public void write(final int n, final TapeContents contents) {
        final ItemStack tape = tape(n);
        if (!tape.isEmpty()) {
            TapeItem.setContents(tape, contents);
            host.tapesWritten();
        }
    }

    /** Takes the tape out of slot {@code n}, answering it, or an empty stack for an empty slot. */
    public ItemStack take(final int n) {
        final List<Integer> slots = host.tapeSlots(row);
        if (n < 0 || n >= slots.size()) {
            return ItemStack.EMPTY;
        }
        return host.tapes().extractItem(slots.get(n), 1, false);
    }

    /** How many of its slots hold a tape. */
    public int tapes() {
        int held = 0;
        for (int n = 0; n < slots(); n++) {
            held += tape(n).isEmpty() ? 0 : 1;
        }
        return held;
    }

    /** How much of its tapes is written, in items of its era. */
    public long usedItems() {
        long used = 0L;
        for (int n = 0; n < slots(); n++) {
            used += tape(n).isEmpty() ? 0L : contents(n).used();
        }
        return used;
    }

    /** The room left on tape {@code n} for one more backup, in items: none once it keeps all the backups it may. */
    public long roomOn(final int n) {
        return tape(n).isEmpty() || contents(n).spots().size() >= TapeContents.MOST_SPOTS ? 0L
                : Math.max(0L, format().capacityItems() - contents(n).used());
    }

    /** The room left on all its tapes together, which a backup spanning them may fill. */
    public long room() {
        long room = 0L;
        for (int n = 0; n < slots(); n++) {
            room += roomOn(n);
        }
        return room;
    }

    /** The slot of the first tape with any room left, where the next part of a backup goes; -1 for none. */
    public int tapeWithAnyRoom() {
        for (int n = 0; n < slots(); n++) {
            if (roomOn(n) > 0L) {
                return n;
            }
        }
        return -1;
    }

    /** How many tapes a backup of {@code size} items takes, filling each one's room in turn; 0 when they cannot. */
    public int partsFor(final long size) {
        long left = size;
        int parts = 0;
        for (int n = 0; n < slots() && left > 0L; n++) {
            final long room = roomOn(n);
            if (room > 0L) {
                left -= room;
                parts++;
            }
        }
        return left > 0L ? 0 : parts;
    }

    /** The slot of the tape holding {@code backup}, or -1 when none of its tapes does. */
    public int tapeHolding(final UUID backup) {
        for (int n = 0; n < slots(); n++) {
            if (!tape(n).isEmpty() && contents(n).spotOf(backup) != null) {
                return n;
            }
        }
        return -1;
    }

    /** The slot of the tape holding part {@code part} of {@code backup}, or -1 when none of its tapes does. */
    public int tapeHolding(final UUID backup, final int part) {
        for (int n = 0; n < slots(); n++) {
            if (!tape(n).isEmpty() && contents(n).spotOf(backup, part) != null) {
                return n;
            }
        }
        return -1;
    }

    /* The computers that are where it is, by their nodes: the servers of its rack, or the Mainframe it is docked on. */
    private List<UUID> company() {
        final List<UUID> out = new ArrayList<>();
        if (host instanceof IServerHost rack) {
            for (final int slot : rack.computerSlots()) {
                final NodeUuid node = rack.unitHost(slot).nodeUuid();
                if (node != null) {
                    out.add(node.value());
                }
            }
        } else if (host instanceof AbstractMainframeModuleBlockEntity module && module.mainframe() != null
                && module.mainframe().nodeUuid() != null) {
            out.add(module.mainframe().nodeUuid().value());
        }
        return out;
    }

    /* Which of its Mainframe's Tape Library Modules it is, from 0; -1 for a rack's library. */
    private int module() {
        return host instanceof AbstractMainframeModuleBlockEntity module && module.mainframe() != null
                ? module.mainframe().modules().of(ITapeHost.class).indexOf(host) : -1;
    }

    /* The loaded cabinets of {@code network} that take modules: its Mainframe first, then its gateways. */
    private static List<AbstractModularCabinetBlockEntity> cabinetsOf(final ServerLevel level,
                                                                      final NetworkUuid network) {
        final List<AbstractModularCabinetBlockEntity> out = new ArrayList<>();
        final NetworkSystem system = NetworkSystem.get(level);
        system.mainframePositionOf(network).ifPresent(pos -> addCabinet(level, pos, out));
        for (final NetworkSystem.PersonalComputerNode node : system.personalComputersOf(network)) {
            addCabinet(level, node.pos(), out);
        }
        return out;
    }

    private static void addCabinet(final ServerLevel level, final long pos,
                                   final List<AbstractModularCabinetBlockEntity> into) {
        if (Loaded.blockEntity(level, BlockPos.of(pos)) instanceof AbstractModularCabinetBlockEntity cabinet) {
            into.add(cabinet);
        }
    }

    @Nullable
    private static TapeLibrary at(final ITapeHost host, final int row, final int number) {
        final Era era = host.libraryEra(row);
        return era == null ? null : new TapeLibrary(host, row, era, number);
    }
}
