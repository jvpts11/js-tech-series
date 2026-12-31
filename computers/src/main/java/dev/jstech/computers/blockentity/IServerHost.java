/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import dev.jstech.computers.backup.BackupJobs;
import dev.jstech.computers.datacenter.RackTraffic;
import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.machine.MachinePrograms;
import dev.jstech.computers.knot.KnotHub;
import dev.jstech.computers.messenger.MessengerBook;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.program.SoundfoundryListeners;
import dev.jstech.computers.rack.RaidMode;
import dev.jstech.computers.storage.ServerStore;
import dev.jstech.computers.teracoin.MiningPool;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.text.Text;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

/**
 * A block that hosts network servers (computers/docs/design/computers.md), each at a numbered place in it: a rack's
 * rows, a Floor Server's one. The network finds a server by that address, the block it stands in and its place
 * ({@code NetworkSystem.ServerLocation}), and asks the host about it here: what it is called, whether it runs, the
 * services it runs, the drives it stores items on and how fast it reads them.
 *
 * <p>A server is a {@code ServerItem} held in {@link #getServers()}, carrying its parts, its identity on the network
 * and its console; its drives are the host's, in the bays its place claims.
 */
public interface IServerHost {

    // ---------------------------------------------------------------- the block

    /** Where the host stands: the first half of every server's address in it. */
    BlockPos getBlockPos();

    /** The level the host stands in, or null before it is placed. */
    @Nullable
    Level getLevel();

    /** Whether the host has been taken away, so the servers it held are gone. */
    boolean isRemoved();

    /** Marks the host as needing to be saved. */
    void setChanged();

    /** The era of the host's case, the era its servers are shown in. */
    Era hostEra();

    // ---------------------------------------------------------------- the servers it holds

    /** The servers it holds, a {@code ServerItem} at each place that has one. */
    ItemStackHandler getServers();

    /** The places that hold a server, in order. */
    List<Integer> computerSlots();

    /** The place of the server its own screen and its tools act on now. */
    int soleComputerSlot();

    /** The place of the server its monitors show. */
    int shownRow();

    /** The name the server at {@code slot} goes by. */
    String unitName(int slot);

    /** The name the server at {@code slot} signs the network's logs with. */
    String machineNameIn(int slot);

    /** The console of the server at {@code slot}, or null when there is none there. */
    @Nullable
    ComputerConsoleState consoleOf(int slot);

    /** The name the server its screen acts on answers to on the network; run in {@link #asUnit} for another one. */
    String hostname();

    /** The hostname of the server mounted at {@code slot}; empty for a slot with no server yet a node. */
    String hostnameOf(int slot);

    /** {@code body} run as the server at {@code row}: every machine question in it is asked of that server. */
    <T> T asUnit(int row, Supplier<T> body);

    /** The server at {@code row} as a machine of its own, for what runs on it. */
    IOsHost unitHost(int row);

    /** The network the host's servers are on, or null when it is on none. */
    @Nullable
    NetworkUuid networkUuid();

    /** The system installed on the server its screen shows, or null for none. */
    @Nullable
    OsDef installedOs();

    /** The programs of the server its screen acts on, or null when it has none. */
    @Nullable
    MachinePrograms programs();

    /** The parts of the server at {@code slot} as a machine, or null when it makes none. */
    @Nullable
    ComputerBuild buildIn(int slot);

    // ---------------------------------------------------------------- power

    /** Whether the server at {@code slot} runs its system. */
    boolean unitRunning(int slot);

    /** Whether the switch of the server at {@code slot} is on. */
    boolean bayPowerOn(int slot);

    /** Turns the switch of the server at {@code slot} over. */
    void toggleBayPower(int slot);

    /** Why the server at {@code slot}, switched off, would not come up if switched on; null when it would. */
    @Nullable
    default Text startRefusal(final int slot) {
        return null;
    }

    /**
     * Throws the switch of the server at {@code slot} to {@code on}; whether it is now as asked, which a server the
     * host has no energy for, or whose supply failed, does not come to.
     */
    boolean setBayPower(int slot, boolean on);

    /** How long the server at {@code slot} has been up at game tick {@code now}. */
    long upTicks(int slot, long now);

    /** Whether the host has a power distribution unit that lays its switches open to the network. */
    boolean hasPdu();

    /** {@code capacity} cut as the host's heat throttles its servers. */
    long throttled(long capacity);

    /** What the host's servers have moved across the network. */
    RackTraffic traffic();

    // ---------------------------------------------------------------- services

    /** Whether the server at {@code slot} has {@code program} installed. */
    boolean hasService(int slot, ResourceLocation program);

    /** Whether the server at {@code slot} runs {@code program} now. */
    boolean serviceUp(int slot, ResourceLocation program);

    /** Writes the state of the services of the server at {@code slot} onto its item. */
    void flushServices(int slot);

    /** Forgets what {@code program}, uninstalled from the server at {@code slot}, kept. */
    void serviceUninstalled(int slot, ResourceLocation program);

    /** What the server at {@code slot} keeps for the Messenger, or null when that place holds no server. */
    @Nullable
    MessengerBook messengerAt(int slot);

    /** The mining pool the server at {@code slot} runs, or null for none. */
    @Nullable
    MiningPool miningPoolAt(int slot);

    /** The backup jobs of the server at {@code slot}, or null when it runs no backup service. */
    @Nullable
    BackupJobs backupsAt(int slot);

    /** The repositories the server at {@code slot} keeps, or null when it runs no KnotHub. */
    @Nullable
    KnotHub knotAt(int slot);

    /** The listeners of the server at {@code slot}, or null when it runs no Soundfoundry server. */
    @Nullable
    SoundfoundryListeners listenersAt(int slot);

    // ---------------------------------------------------------------- storage

    /** What the server at {@code slot} stores on its drives. */
    ServerStore getServerStorage(int slot);

    /** How many times what the server at {@code slot} stores has changed, for the network's index. */
    long storageModCount(int slot);

    /** Notes that what the server at {@code slot} stores has changed. */
    void markStorageChanged(int slot);

    /** The drives the server at {@code slot} claims in its bays. */
    List<ItemStack> claimedDriveStacks(int slot);

    /** Puts {@code drive} in the first free bay the server at {@code slot} claims; whether there was one. */
    boolean insertDrive(int slot, ItemStack drive);

    /** The items the server at {@code slot} can store. */
    long bayStorageItems(int slot);

    /** How much the read cache of the server at {@code slot} cuts its reads, in percent. */
    int cacheCutPercent(int slot);

    /** Whether the server at {@code slot} has a drive array controller. */
    boolean hasRaidController(int slot);

    /** How the array of the server at {@code slot} is laid out. */
    RaidMode raidModeOf(int slot);

    /**
     * Lays the array of the server at {@code slot} out as {@code mode}, stamping the drives it forms with; whether
     * there was a server there to set it on.
     */
    boolean setRaidMode(int slot, RaidMode mode);

    /** How many drives the array of the server at {@code slot} holds. */
    int raidMemberCount(int slot);

    /** How much the array of the server at {@code slot} promises to store. */
    long raidPromisedVolume(int slot);

    /** The sizes of the drives in the array of the server at {@code slot}. */
    List<Long> raidDriveSizes(int slot);

    /** Whether the array of the server at {@code slot} has failed. */
    boolean raidFailed(int slot);

    /** Whether the array of the server at {@code slot} is rebuilding onto a drive put back. */
    boolean raidRebuilding(int slot);

    /**
     * Corrupts {@code share} of every drive the server at {@code slot} claims, its items and its system files, each
     * drive when {@code chance} draws it, as a network conflict does; how many drives were hit.
     */
    int corruptBay(int slot, double share, double chance, RandomSource random);
}
