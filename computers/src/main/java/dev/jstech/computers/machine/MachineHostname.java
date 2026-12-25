/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.internet.NameConflicts;
import dev.jstech.computers.os.IOsHost;
import net.minecraft.server.level.ServerLevel;

/** The hostname a machine's system goes by, set from its prompt or from the file the system keeps it in. */
public final class MachineHostname {

    private MachineHostname() {
    }

    /**
     * Gives the system on {@code machine} the hostname {@code name}, or its automatic one back for an empty name.
     * False when that is no hostname, or the machine has no system up to keep it.
     */
    public static boolean set(final IOsHost machine, final String name) {
        if (machine.console() == null || !machine.console().setChosenHostname(name)) {
            return false;
        }
        machine.setChanged();
        // A hostname another computer of the network holds: both desktops say so.
        if (!name.isEmpty() && machine instanceof AbstractComputerBlockEntity computer
                && computer.networkUuid() != null && computer.getLevel() instanceof ServerLevel server) {
            NameConflicts.tell(server, computer.networkUuid(), name);
        }
        return true;
    }
}
