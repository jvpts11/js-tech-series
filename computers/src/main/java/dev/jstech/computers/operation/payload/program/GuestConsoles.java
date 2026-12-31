/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.program;

import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.virt.GuestKey;
import dev.jstech.computers.os.virt.GuestVm;
import dev.jstech.computers.os.virt.VirtualHosts;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * Finds the virtual machine a hypervisor's console window is typed at. The window names it on every line, since what is
 * typed at a guest that has stopped is for nobody, and never for the server that ran it.
 */
public final class GuestConsoles {

    private GuestConsoles() {
    }

    /** The running virtual machine {@code name} of {@code machine}, or null when it has none of that name running. */
    @Nullable
    public static GuestKey running(final IOsHost machine, final String name) {
        final GuestVm guest = VirtualHosts.find(VirtualHosts.guests(machine), name);
        return guest == null || !guest.running() ? null : GuestKey.vm(guest.number());
    }

    /**
     * Does {@code work} as the virtual machine {@code name} of the computer at {@code at}, which answers as that guest
     * meanwhile; empty, with nothing done, when it does not run.
     */
    static <T> Optional<T> within(final ServerLevel level, final IHostAddress at, final String name,
                                  final Function<GuestKey, T> work) {
        if (!(Hosts.at(level, at) instanceof IOsHost machine)) {
            return Optional.empty();
        }
        final GuestKey guest = running(machine, name);
        // Asked for its root as it answers, so a guest gone in between is never taken for the machine itself.
        return guest == null ? Optional.empty() : machine.asGuest(guest, () -> machine.guestRoot() == null
                ? Optional.empty() : Optional.ofNullable(work.apply(guest)));
    }
}
