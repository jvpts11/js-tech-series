/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.block;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.os.FirmwareKind;
import dev.jstech.computers.os.QuincePost;
import dev.jstech.computers.registry.ClientHook;

/**
 * Opens the client-only power-on self-test screen. Mirrors {@link IFirmwareScreenOpener}: the payload
 * handler lives in common code, so the client registers the actual screen-opening lambda here during
 * client setup and the dedicated server never touches a screen class.
 */
@FunctionalInterface
public interface IPostScreenOpener {

    /**
     * Plays the power-on self-test for the given computer on the given monitor.
     *
     * @param pos         the computer
     * @param monitorPos  the screen the sequence renders on
     * @param kind           the firmware variant matching the computer's hardware era
     * @param machineName    the localised display name of the machine
     * @param remainingTicks what is left of the machine's self-test, since the machine keeps that time
     * @param halted         the machine is standing at a self-test that found nothing to boot, so the screen
     *                       opens at the end of it rather than playing one through
     * @param complaint      what the machine found wrong with the system on its disk, in that system's own
     *                       words, or empty when the disk is simply empty and the firmware speaks instead
     * @param quince         what a machine of Quince's puts on the glass besides
     * @param damaged        the id of the system the complaint is about, or empty
     */
    void open(IHostAddress pos, IHostAddress monitorPos, FirmwareKind kind, String machineName, int remainingTicks,
              boolean halted, String complaint, QuincePost quince, String damaged);

    final class Holder {

        private static final ClientHook<IPostScreenOpener> HOOK = new ClientHook<>();

        private Holder() {
        }

        public static void set(final IPostScreenOpener opener) {
            HOOK.set(opener);
        }

        public static void open(final IHostAddress pos, final IHostAddress monitorPos, final FirmwareKind kind,
                                final String machineName, final int remainingTicks, final boolean halted,
                                final String complaint, final QuincePost quince, final String damaged) {
            HOOK.ifPresent(target -> target.open(pos, monitorPos, kind, machineName, remainingTicks, halted,
                    complaint, quince, damaged));
        }
    }
}
