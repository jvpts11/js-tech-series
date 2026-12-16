/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.block;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.os.boot.BootIdentity;
import dev.jstech.computers.os.boot.BootSequence;
import dev.jstech.computers.os.boot.BootSplash;
import dev.jstech.computers.os.boot.DiskCheck;
import dev.jstech.computers.registry.ClientHook;

/**
 * Opens the client-only screen of a system coming up. Mirrors {@link IPostScreenOpener}: the payload handler lives
 * in common code, so the client registers the screen-opening lambda here during client setup and the dedicated
 * server never touches a screen class.
 */
@FunctionalInterface
public interface ISystemBootScreenOpener {

    /**
     * Shows the system coming up on that machine's monitor.
     *
     * @param pos        the computer
     * @param monitorPos the screen the sequence renders on
     * @param sequence   what the system has to say while it comes up, worked out from the machine
     * @param remaining  what the machine says is left of it
     * @param total      how long the whole thing takes, so the steps and the bar know how far along they are
     * @param endsDark   whether a dark monitor follows rather than a system, as it does for a machine going down
     * @param who        the desktop this machine brings up after the system, the system by name and the machine's
     *                   host name, which a desktop's own loading screen may put on the glass
     * @param check      the check of disks a sudden shutdown left unclean that the coming-up starts with
     */
    void open(IHostAddress pos, IHostAddress monitorPos, BootSequence sequence, int remaining, int total,
              boolean endsDark, BootSplash splash, BootIdentity who, DiskCheck check);

    final class Holder {

        private static final ClientHook<ISystemBootScreenOpener> HOOK = new ClientHook<>();

        private Holder() {
        }

        public static void set(final ISystemBootScreenOpener opener) {
            HOOK.set(opener);
        }

        public static void open(final IHostAddress pos, final IHostAddress monitorPos, final BootSequence sequence,
                                final int remaining, final int total, final boolean endsDark,
                                final BootSplash splash, final BootIdentity who, final DiskCheck check) {
            HOOK.ifPresent(target -> target.open(pos, monitorPos, sequence, remaining, total, endsDark, splash, who,
                    check));
        }
    }
}
