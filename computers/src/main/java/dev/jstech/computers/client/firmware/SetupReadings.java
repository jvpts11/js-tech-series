/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.firmware;

import static dev.jstech.computers.client.FirmwareScreenTexts.ARCH_BITS;
import static dev.jstech.computers.client.FirmwareScreenTexts.AUTOMATIC;
import static dev.jstech.computers.client.FirmwareScreenTexts.BESIDE;
import static dev.jstech.computers.client.FirmwareScreenTexts.CORES_AT;
import static dev.jstech.computers.client.FirmwareScreenTexts.COUNT_OF;
import static dev.jstech.computers.client.FirmwareScreenTexts.CPU_TEMPERATURE;
import static dev.jstech.computers.client.FirmwareScreenTexts.DEGRADED;
import static dev.jstech.computers.client.FirmwareScreenTexts.DETECTING;
import static dev.jstech.computers.client.FirmwareScreenTexts.DISK;
import static dev.jstech.computers.client.FirmwareScreenTexts.HEALTHY;
import static dev.jstech.computers.client.FirmwareScreenTexts.LABEL_ARRAY_STATE;
import static dev.jstech.computers.client.FirmwareScreenTexts.LABEL_BOARD;
import static dev.jstech.computers.client.FirmwareScreenTexts.LABEL_BOOT_DISK;
import static dev.jstech.computers.client.FirmwareScreenTexts.LABEL_CONTROLLER;
import static dev.jstech.computers.client.FirmwareScreenTexts.LABEL_CORES;
import static dev.jstech.computers.client.FirmwareScreenTexts.LABEL_CPU_TEMPERATURE;
import static dev.jstech.computers.client.FirmwareScreenTexts.LABEL_GRAPHICS;
import static dev.jstech.computers.client.FirmwareScreenTexts.LABEL_HARDWARE_ERA;
import static dev.jstech.computers.client.FirmwareScreenTexts.LABEL_INSTALL_TARGET;
import static dev.jstech.computers.client.FirmwareScreenTexts.LABEL_ISA;
import static dev.jstech.computers.client.FirmwareScreenTexts.LABEL_MEMBER_DRIVES;
import static dev.jstech.computers.client.FirmwareScreenTexts.LABEL_MEMORY;
import static dev.jstech.computers.client.FirmwareScreenTexts.LABEL_MONITORS;
import static dev.jstech.computers.client.FirmwareScreenTexts.LABEL_POWER_SUPPLY;
import static dev.jstech.computers.client.FirmwareScreenTexts.LABEL_PROCESSOR;
import static dev.jstech.computers.client.FirmwareScreenTexts.LABEL_VIDEO;
import static dev.jstech.computers.client.FirmwareScreenTexts.MONITORS_PORTS;
import static dev.jstech.computers.client.FirmwareScreenTexts.NONE;
import static dev.jstech.computers.client.FirmwareScreenTexts.NO_DISK;
import static dev.jstech.computers.client.FirmwareScreenTexts.PSU_WORN;
import static dev.jstech.computers.client.FirmwareScreenTexts.RAID_CONTROLLER;
import static dev.jstech.computers.client.FirmwareScreenTexts.RAM_SLOTS;
import static dev.jstech.computers.client.FirmwareScreenTexts.RAM_SOLDERED;
import static dev.jstech.computers.client.FirmwareScreenTexts.UNCONFIGURED;

import dev.jstech.computers.config.ComputersServerConfig;
import dev.jstech.computers.hardware.PsuCondition;
import dev.jstech.computers.hardware.PsuSpec;
import dev.jstech.computers.hardware.PsuTexts;
import dev.jstech.computers.operation.payload.FirmwareStatePayload;
import dev.jstech.computers.os.media.MediaDriveType;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * What a firmware reads of the machine, in words: the lines of its pages, each a name and what it says, the same
 * whichever face writes them.
 */
final class SetupReadings {

    /* A fan's turns by how hot it is: what it idles at, and how much faster each degree makes it. */
    private static final int CPU_FAN_IDLE = 420;
    private static final int CPU_FAN_A_DEGREE = 19;
    private static final int CASE_FAN_IDLE = 480;
    private static final int CASE_FAN_A_DEGREE = 9;
    /* No two fans turn quite alike. */
    private static final int BETWEEN_FANS = 5;
    /* The room's warmth, and how much of the processor's over it the board under it takes. */
    private static final int ROOM = 22;
    private static final double BOARD_TAKES = 0.45;

    private SetupReadings() {
    }

    /** What the machine is made of. */
    static List<Line> system(@Nullable final FirmwareStatePayload state) {
        final List<Line> out = new ArrayList<>();
        final FirmwareStatePayload.Machine machine = state == null ? null : state.machine();
        if (machine == null) {
            return List.of(new Line(say(LABEL_PROCESSOR), say(DETECTING), Tone.QUIET));
        }
        out.add(line(LABEL_PROCESSOR, machine.cpuName().isEmpty() ? NONE.text() : machine.cpuName()));
        if (machine.hasCpu()) {
            out.add(line(LABEL_ISA, ARCH_BITS.with(machine.cpuArch(), machine.cpuBits())));
            out.add(line(LABEL_CORES, CORES_AT.with(machine.cores(), machine.cpuMhz())));
        }
        out.add(line(LABEL_MEMORY, machine.ramSlots() == 0 && machine.ramMb() > 0
                ? RAM_SOLDERED.with(machine.ramMb())
                : RAM_SLOTS.with(machine.ramMb(), machine.ramModules(), machine.ramSlots())));
        out.add(line(LABEL_BOARD, machine.boardName().isEmpty() ? NONE.text() : machine.boardName()));
        out.add(line(LABEL_HARDWARE_ERA, machine.eraLabel()));
        out.add(line(LABEL_BOOT_DISK, bootDisk(state)));
        out.add(line(LABEL_INSTALL_TARGET, installTarget(state)));
        return out;
    }

    /**
     * The cards in the machine and what is plugged into them.
     *
     * @param adapter whether the card is called a video adapter, as firmwares did before the graphic ones
     */
    static List<Line> cards(@Nullable final FirmwareStatePayload state, final boolean adapter) {
        final List<Line> out = new ArrayList<>();
        final FirmwareStatePayload.Machine machine = state == null ? null : state.machine();
        if (machine == null) {
            return List.of(new Line(say(LABEL_VIDEO), say(DETECTING), Tone.QUIET));
        }
        out.add(line(adapter ? LABEL_VIDEO : LABEL_GRAPHICS, machine.gpuName().isEmpty() ? NONE.text()
                : machine.gpuName()));
        out.add(line(LABEL_MONITORS, MONITORS_PORTS.with(machine.monitors(), machine.ports())));
        out.add(line(LABEL_CONTROLLER, state.raid().present() ? RAID_CONTROLLER.text() : NONE.text()));
        if (state.network() != null) {
            out.add(line(SetupTexts.NETWORK_BOOT, state.network().device()));
        }
        return out;
    }

    /** How warm the machine is, its fans and its power supply; the supply in the warning colour when it is failing. */
    static List<Line> health(@Nullable final FirmwareStatePayload state) {
        final List<Line> out = new ArrayList<>();
        if (state == null) {
            return List.of(new Line(say(LABEL_CPU_TEMPERATURE), say(DETECTING), Tone.QUIET));
        }
        final FirmwareStatePayload.Thermal thermal = state.thermal();
        if (thermal != null) {
            out.add(line(LABEL_CPU_TEMPERATURE, CPU_TEMPERATURE.with(thermal.celsius())));
            out.add(line(SetupTexts.BOARD_TEMPERATURE, CPU_TEMPERATURE.with(board(thermal))));
            out.addAll(fans(thermal));
            if (thermal.lastTrip() > 0) {
                out.add(new Line(say(SetupTexts.LAST_TRIP), GameText.resolve(CPU_TEMPERATURE.with(
                        thermal.lastTrip())), Tone.WARNS));
            }
        }
        final FirmwareStatePayload.Tuning tuning = state.tuning();
        if (tuning != null && !tuning.cooler().isEmpty()) {
            out.add(line(SetupTexts.CPU_COOLER, tuning.cooler()));
        }
        final FirmwareStatePayload.Psu psu = state.psu();
        out.add(line(LABEL_POWER_SUPPLY, psu == null ? NONE.text() : psu.name()));
        if (psu != null && ComputersServerConfig.psuFailures()) {
            final PsuSpec spec = psu.spec();
            final PsuCondition condition = psu.condition();
            final int failed = condition.failedUnits(spec);
            out.add(new Line(say(SetupTexts.SUPPLY_WEAR), GameText.resolve(failed > 0
                    ? PsuTexts.NOTE_UNITS.with(failed, spec.units())
                    : PSU_WORN.with(PsuTexts.percent(condition.worst(spec)))),
                    condition.degraded(spec) ? Tone.WARNS : Tone.PLAIN));
        }
        return out;
    }

    /** The processor's fan and the case's, each with its turns; the case's seats without a fan are left out. */
    static List<Line> fans(final FirmwareStatePayload.Thermal thermal) {
        final List<Line> out = new ArrayList<>();
        out.add(line(SetupTexts.CPU_FAN, SetupTexts.RPM.with(CPU_FAN_IDLE + CPU_FAN_A_DEGREE
                * Math.max(0, thermal.celsius()))));
        for (int fan = 0; fan < thermal.fans(); fan++) {
            out.add(line(SetupTexts.CASE_FAN.with(fan + 1), SetupTexts.RPM.with(CASE_FAN_IDLE + CASE_FAN_A_DEGREE
                    * Math.max(0, thermal.celsius()) - fan * BETWEEN_FANS)));
        }
        return out;
    }

    /** How warm the board is, in °C: what the processor on it leaves in it over the room. */
    static int board(final FirmwareStatePayload.Thermal thermal) {
        return (int) Math.round(ROOM + Math.max(0, thermal.celsius() - ROOM) * BOARD_TAKES);
    }

    /** The storage controller, its drives and the state of its array; empty for a machine with none. */
    static List<Line> controller(final FirmwareStatePayload state) {
        final FirmwareStatePayload.RaidInfo raid = state.raid();
        if (!raid.present()) {
            return List.of();
        }
        final boolean degraded = raid.members() > 0 && raid.drives() < raid.members();
        return List.of(line(LABEL_CONTROLLER, RAID_CONTROLLER.text()),
                line(LABEL_MEMBER_DRIVES, raid.members() > 0 ? COUNT_OF.with(raid.drives(), raid.members())
                        : Text.literal(Integer.toString(raid.drives()))),
                new Line(say(LABEL_ARRAY_STATE), say(raid.members() == 0 ? UNCONFIGURED : degraded ? DEGRADED
                        : HEALTHY), degraded ? Tone.WARNS : Tone.PLAIN));
    }

    /** The disk the machine starts from, and the system it starts: the slot alone says only half of that. */
    static Text bootDisk(final FirmwareStatePayload state) {
        for (final FirmwareStatePayload.Entry e : state.entries()) {
            if (e.kind() == FirmwareStatePayload.KIND_DISK && e.ref() == state.bootSlot()) {
                return BESIDE.with(DISK.with(diskNumber(state, e.ref())), e.label());
            }
        }
        return AUTOMATIC.text();
    }

    /** The disk a system would be installed on, with what is on it now. */
    static Text installTarget(final FirmwareStatePayload state) {
        for (final FirmwareStatePayload.Entry e : state.entries()) {
            if (e.kind() == FirmwareStatePayload.KIND_DISK && e.ref() == state.installTargetSlot()) {
                return BESIDE.with(DISK.with(diskNumber(state, e.ref())), e.label());
            }
        }
        return NO_DISK.text();
    }

    /**
     * The number a disk goes by: its place among the machine's disks, as the self-test counts them, never the bay it
     * sits in, which on a rack's server is far past the disks it has.
     */
    static int diskNumber(final FirmwareStatePayload state, final long slot) {
        final List<Long> disks = state.entries().stream().filter(e -> e.kind() == FirmwareStatePayload.KIND_DISK)
                .map(FirmwareStatePayload.Entry::ref).distinct().toList();
        final int at = disks.indexOf(slot);
        return at < 0 ? (int) slot : at;
    }

    /** Where a boot device is: its disk by number and size, or the kind of drive it is. */
    static String where(final FirmwareStatePayload state, final FirmwareStatePayload.Entry e) {
        if (e.kind() != FirmwareStatePayload.KIND_DISK) {
            return GameText.resolve(e.device());
        }
        final Text disk = DISK.with(diskNumber(state, e.ref()));
        return GameText.resolve(e.size().isEmpty() ? disk : SetupTexts.DISK_OF_SIZE.with(disk, e.size()));
    }

    /** What a boot device is drawn as. */
    static DevicePicture picture(final FirmwareStatePayload.Entry e) {
        if (e.kind() == FirmwareStatePayload.KIND_DISK) {
            return DevicePicture.DISK;
        }
        if (e.kind() == FirmwareStatePayload.KIND_NETWORK) {
            return DevicePicture.NETWORK;
        }
        final boolean stick = e.device().equals(MediaDriveType.DOCK_STATION.driveName())
                || e.device().equals(MediaDriveType.USB_PORT.driveName());
        return stick ? DevicePicture.STICK : DevicePicture.DISC;
    }

    static String say(final TextKey key) {
        return GameText.resolve(key.text());
    }

    private static Line line(final TextKey name, final Text value) {
        return line(name.text(), value);
    }

    private static Line line(final Text name, final Text value) {
        return new Line(GameText.resolve(name), GameText.resolve(value), Tone.PLAIN);
    }

    /** One line of a page: what it is, what it says, and how it is said. */
    record Line(String name, String value, Tone tone) {
    }

    /** How a line's value is said. */
    enum Tone {
        PLAIN,
        /** Something is wrong with it. */
        WARNS,
        /** There is nothing to say yet. */
        QUIET
    }
}
