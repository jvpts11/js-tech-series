/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.block;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.os.FirmwareHouse;
import dev.jstech.computers.os.FirmwareKind;
import dev.jstech.computers.registry.ClientHook;

/**
 * Callback that opens the firmware setup screen on the client.
 *
 * <p>This interface lives in common code so the block classes can reference it without importing
 * any client-only class, which is why the one named below is written as a word rather than linked:
 * a link is an import, and importing it here would undo the point of the interface. The client-side
 * implementation is registered in {@code ComputingClientSetup} while the client is handed its
 * screens; until then (on dedicated servers) the holder remains {@code null} and any call is
 * silently skipped.
 */
@FunctionalInterface
public interface IFirmwareScreenOpener {

    /**
     * Opens the firmware setup screen for the given computer.
     *
     * @param pos         the computer
     * @param monitorPos  the screen the setup renders on
     * @param kind        the firmware variant matching the computer's hardware era
     * @param house       whose firmware it is, a PC's or its maker's own
     * @param machineName the localised display name of the machine
     */
    void open(IHostAddress pos, IHostAddress monitorPos, FirmwareKind kind, FirmwareHouse house, String machineName);

    // ─── Static holder ────────────────────────────────────────────────────────

    final class Holder {

        private static final ClientHook<IFirmwareScreenOpener> HOOK = new ClientHook<>();

        private Holder() {
        }

        /** Registers the client-side opener. Called from the client event subscriber. */
        public static void set(final IFirmwareScreenOpener opener) {
            HOOK.set(opener);
        }

        /** Opens the firmware screen if the client-side opener is registered; no-op otherwise. */
        public static void open(final IHostAddress pos, final IHostAddress monitorPos, final FirmwareKind kind,
                                final FirmwareHouse house, final String machineName) {
            HOOK.ifPresent(target -> target.open(pos, monitorPos, kind, house, machineName));
        }
    }
}
