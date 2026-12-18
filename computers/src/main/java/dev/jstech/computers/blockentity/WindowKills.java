/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import dev.jstech.computers.os.OpenWindow;
import dev.jstech.computers.os.RamLedger;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerLevel;

/**
 * A window's program ended from the machine, as a kill of its process at a prompt or a task manager's End task ends
 * it: the window leaves the desktop's list of open windows, and the desktop showing the machine closes it, saying
 * nothing, as its own close box would.
 */
public final class WindowKills {

    private WindowKills() {
    }

    /**
     * Closes the window the machine's memory ledger numbers {@code ledgerId}: the latest window of its program;
     * answers whether one was open to close.
     */
    public static boolean end(final AbstractComputerBlockEntity machine, final ServerLevel level, final int ledgerId) {
        for (final RamLedger.Entry entry : machine.ramLedger().entries()) {
            if (entry.kind() != RamLedger.Kind.WINDOW || entry.id() != ledgerId) {
                continue;
            }
            final List<OpenWindow> open = new ArrayList<>(machine.openWindows());
            for (int i = open.size() - 1; i >= 0; i--) {
                if (open.get(i).key().equals(entry.key())) {
                    open.remove(i);
                    machine.setOpenWindows(open);
                    machine.setChanged();
                    ClientReplication.windowsEnded(machine.consoleViewers(level), machine.hostAddress(),
                            List.of(entry.key()), false);
                    return true;
                }
            }
            return false;
        }
        return false;
    }
}
