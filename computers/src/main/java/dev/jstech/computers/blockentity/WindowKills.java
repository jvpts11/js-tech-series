/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import dev.jstech.computers.operation.payload.desktop.SharedDesktops;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OpenWindow;
import dev.jstech.computers.os.RamLedger;
import dev.jstech.computers.os.WindowKeys;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;

/**
 * A window's program ended from the machine, as a kill of its process at a prompt or a task manager's End task ends
 * it: the window leaves the desktop's list of open windows, and every desktop showing the machine closes it, saying
 * nothing, as its own close box would.
 */
public final class WindowKills {

    private WindowKills() {
    }

    /**
     * Closes the window the machine's memory ledger numbers {@code ledgerId}: the latest window of its program;
     * answers whether one was open to close. A server in a rack is asked as a machine that is its own block is.
     */
    public static boolean end(final IOsHost machine, final ServerLevel level, final int ledgerId) {
        for (final RamLedger.Entry entry : machine.ramLedger().entries()) {
            if (entry.kind() != RamLedger.Kind.WINDOW || entry.id() != ledgerId) {
                continue;
            }
            final List<OpenWindow> open = new ArrayList<>(machine.openWindows());
            for (int i = open.size() - 1; i >= 0; i--) {
                if (open.get(i).key().equals(entry.key())) {
                    open.remove(i);
                    SharedDesktops.set(machine, level, machine.hostAddress(), open);
                    return true;
                }
            }
            return false;
        }
        return false;
    }

    /** Closes every window of the program {@code program}, as taking it off the machine does. */
    public static void endProgram(final IOsHost host, final ServerLevel level, final ResourceLocation program) {
        // Answering as a guest, the windows it lists are still its machine's, and so is the program that stays there.
        if (host.guestRoot() != null) {
            return;
        }
        final String key = WindowKeys.of(program);
        final List<OpenWindow> open = new ArrayList<>(host.openWindows());
        if (open.removeIf(window -> window.key().equals(key))) {
            SharedDesktops.set(host, level, host.hostAddress(), open);
        }
    }
}
