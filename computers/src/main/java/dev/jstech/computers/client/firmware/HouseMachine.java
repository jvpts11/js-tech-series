/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.firmware;

import dev.jstech.computers.operation.payload.FirmwareHouseState;
import dev.jstech.computers.operation.payload.FirmwareStatePayload;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import java.util.List;
import java.util.Locale;

/**
 * The machine as its maker's firmware reads it out: its numbers, which are worked out from its name and so are always
 * the same ones, and its devices by the kind they are. Asked anew at every frame, since what is in a machine is what a
 * player is at its firmware to change.
 */
final class HouseMachine {

    private final Setup setup;

    private static final int SERIALS = 100_000_000;
    private static final int HEX_DIGITS = 0xFFFFFF;
    private static final int GB = 1_024;
    private static final int TB = 1_024 * 1_024;

    HouseMachine(final Setup setup) {
        this.setup = setup;
    }

    /** What the machine is and holds; an empty one until it has said. */
    FirmwareStatePayload.Machine machine() {
        final FirmwareStatePayload state = setup.state();
        return state == null ? FirmwareStatePayload.Machine.NONE : state.machine();
    }

    FirmwareHouseState house() {
        return setup.house();
    }

    /** The machine's name, a player's own or its model's. */
    String name() {
        return GameText.resolve(machine().name());
    }

    String processors() {
        return GameText.resolve(machine().cpuName());
    }

    String board() {
        return GameText.resolve(machine().boardName());
    }

    /** Its serial number, eight digits. */
    int serial() {
        return Math.floorMod(seed(), SERIALS);
    }

    /** The last three bytes of its network address, as six hexadecimal digits. */
    String hex() {
        return String.format(Locale.ROOT, "%06x", seed() & HEX_DIGITS);
    }

    /** The same, a colon between each two. */
    String address() {
        final String hex = hex();
        return hex.substring(0, 2) + ":" + hex.substring(2, 4) + ":" + hex.substring(4);
    }

    /** Everything it could start from, in the order it goes through them, what it cannot start last. */
    List<FirmwareStatePayload.Entry> devices() {
        return setup.rows();
    }

    /** Its disks, by their place in it; one with several systems is there once for each. */
    List<FirmwareStatePayload.Entry> disks() {
        return ofKind(FirmwareStatePayload.KIND_DISK);
    }

    /** The drives and the ports a medium goes in, with what is in each. */
    List<FirmwareStatePayload.Entry> drives() {
        return ofKind(FirmwareStatePayload.KIND_MEDIA);
    }

    /** What the machine starts by itself, or null for nothing. */
    FirmwareStatePayload.Entry first() {
        for (final FirmwareStatePayload.Entry e : devices()) {
            if (e.bootable() && e.kind() != FirmwareStatePayload.KIND_NETWORK) {
                return e;
            }
        }
        return null;
    }

    /** What a device is, by its model. */
    static String device(final FirmwareStatePayload.Entry e) {
        return GameText.resolve(e.device());
    }

    /** The system a device holds, or what the firmware has to say of one that holds none. */
    static String holds(final FirmwareStatePayload.Entry e) {
        return GameText.resolve(e.label());
    }

    /** An amount of memory or of room, in the largest unit it comes to. */
    static String amount(final long mb) {
        if (mb >= TB) {
            final long tenths = mb * 10 / TB;
            return tenths / 10 + (tenths % 10 == 0 ? "" : "." + tenths % 10) + " TB";
        }
        return mb >= GB ? mb / GB + " GB" : mb + " MB";
    }

    /** Why the machine's last start came to nothing, in the player's words; empty when it did not say. */
    String complaint() {
        final Text said = house().complaint();
        return said.isEmpty() ? "" : GameText.resolve(said);
    }

    private List<FirmwareStatePayload.Entry> ofKind(final int kind) {
        final FirmwareStatePayload state = setup.state();
        return state == null ? List.of() : state.entries().stream().filter(e -> e.kind() == kind).toList();
    }

    private int seed() {
        return house().host().toLowerCase(Locale.ROOT).hashCode();
    }
}
