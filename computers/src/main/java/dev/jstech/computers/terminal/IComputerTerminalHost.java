/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.terminal;

import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.internet.Hostnames;
import dev.jstech.computers.operation.MoveLabels;
import dev.jstech.computers.operation.index.IndexHealth;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.storage.IDataSink;
import dev.jstech.computers.storage.LocalStore;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.uuid.NetworkUuid;
import org.jetbrains.annotations.Nullable;

/**
 * The computer as the terminal and the operations path see it: the monitoring data the Monitor's Local tab shows, the
 * console state and names the shell reports, and the computer's local storage, which operations read and write.
 */
public interface IComputerTerminalHost {

    boolean computerRunning();

    boolean computerBuildValid();

    int networkLinkState();

    long orchestrationCapacity();

    int computerQueues();

    long computerRamBuffer();

    /** What the machine's parts draw, in watts, as its assembly shows it; nothing without a build. */
    int partsWatts();

    /**
     * What they take from the line now, in watts: their draw, by how hard the machine works, over its power supply's
     * efficiency; nothing without one.
     */
    int lineWatts();

    /**
     * The machine's id, which tells it apart from machines of the same name: its kind's short mark and its short id
     * ({@code CC-4a91e2}); empty for a machine with no identity yet.
     */
    String machineId();

    int networkServerCount();

    @Nullable
    NetworkUuid networkUuid();

    int installedCpus();

    int cpuSlots();

    int installedRam();

    int ramSlots();

    int installedGpus();

    int gpuSlots();

    int installedDisks();

    int diskSlots();

    /**
     * The disk slots the board wires, which the installed disks are counted against: the system may see more, a
     * disk slid into a bay of the case's front among them.
     */
    default int wiredDiskSlots() {
        return diskSlots();
    }

    long localStorageUsed();

    long localStorageCapacity();

    IDataSink localStorage();

    LocalStore localStore();

    int usableStorageSlots();

    default int pendingOperations() {
        return 0;
    }

    default int runningOperations() {
        return 0;
    }

    default int completedOperations() {
        return 0;
    }

    default int networkPcCount() {
        return 0;
    }

    default int networkSubframeCount() {
        return 0;
    }

    default int indexedTypes() {
        return 0;
    }

    default int indexedServers() {
        return 0;
    }

    default int activeLocks() {
        return 0;
    }

    /**
     * The storage index's health as the id of an {@link IndexHealth.State},
     * so the terminal can show a permanent status strip. Hosts that own no index report OK.
     */
    default int indexHealthState() {
        return IndexHealth.State.OK.id();
    }

    /** How many item types the index has flagged as unconfirmed or orphaned. */
    default int indexHealthTypeCount() {
        return 0;
    }

    default long networkStorageUsed() {
        return 0L;
    }

    default long networkStorageTotal() {
        return 0L;
    }

    boolean isMainframeHost();

    /**
     * This host's board-derived hardware era, or {@code null} when no motherboard is installed. The terminal uses
     * it to skin the GUI in the host computer's era; a {@code null} era keeps the default look. A board-backed
     * computer overrides this with its installed era; a host with no board reports {@code null}.
     */
    @Nullable
    default Era installedEra() {
        return null;
    }

    /**
     * The hardware era whose skin the terminal GUI should wear: the chassis era for a per-era computer, or the
     * installed board's era otherwise. Defaults to {@link #installedEra()}; a block entity whose chassis fixes a
     * fixed era overrides this to report that chassis era even when no board is installed.
     */
    @Nullable
    default Era displayEra() {
        return installedEra();
    }

    /**
     * Whether this computer exposes the per-disk public/private storage slider. A Server's and a Mainframe's own storage is always fully public, so they return {@code false} and the terminal shows a static "always public" badge instead of a dead control.
     */
    default boolean storageHasSlider() {
        return false;
    }

    /** The number of disk slots whose privacy this computer's slider controls (0 when it has no slider). */
    default int diskPrivacyDiskCount() {
        return 0;
    }

    /** The public-share permille (0..1000) of one disk; the private default when out of range. */
    default int diskPrivacyPermille(final int diskIndex) {
        return 0;
    }

    /** The used data weight stored on one disk, for the slider's per-disk readout. */
    default long diskUsedWeight(final int diskIndex) {
        return 0L;
    }

    /** The capacity data weight of one disk, for the slider's per-disk readout. */
    default long diskCapacityWeight(final int diskIndex) {
        return 0L;
    }

    /**
     * This computer's persistent console state: the Command Prompt history and installed programs.
     * A host that cannot store it (none today) returns {@code null} and the console degrades to a
     * fresh, non-persistent session.
     */
    default ComputerConsoleState console() {
        return null;
    }

    /**
     * This computer's hostname, the short name its network knows it by and the shell's {@code hostname} prints: the
     * one set in its system, else the automatic one of its kind and id ({@code pc-3ee932}), so two computers are never
     * born with one name (computers/docs/design/internet.md). The name a player gives the machine is its description,
     * which is not this. Something that is no machine (a manual's picture) is named as it always was.
     */
    default String hostname() {
        final ComputerConsoleState console = console();
        if (console != null && !console.chosenHostname().isEmpty()) {
            return console.chosenHostname();
        }
        // A machine not yet given its node (in its first tick) is named as a picture is, until it has one.
        if (this instanceof AbstractComputerBlockEntity machine && machine.nodeUuid() != null) {
            return Hostnames.auto(machine.machine().id(), machine.nodeUuid().value());
        }
        String customName = "";
        String osId = "";
        if (this instanceof IOsHost computer) {
            customName = computer.customName();
            final OsDef os = computer.installedOs();
            if (os != null) {
                osId = os.id().getPath();
            }
        }
        return MoveLabels.hostname(
                console == null ? "" : console.computerName(), customName, osId);
    }

    /**
     * The label an Operation's provenance shows for this computer acting through {@code program}, one of the
     * {@link MoveLabels} names: {@code "host (program)"}.
     */
    default String originLabel(final String program) {
        return MoveLabels.via(hostname(), program);
    }
}
