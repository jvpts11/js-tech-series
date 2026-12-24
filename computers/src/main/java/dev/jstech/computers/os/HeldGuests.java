/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os;

import dev.jstech.computers.os.harbor.Harbor;
import dev.jstech.computers.os.virt.VirtualHosts;
import dev.jstech.computers.os.virt.Zones;

/**
 * The guests of a machine as its memory ledger lists them: a virtual machine, a container or a zone, each under a key
 * that ends it, so a kernel out of memory gets back what one held.
 */
public final class HeldGuests {

    private static final String GUEST = "guest/";
    private static final String CONTAINER = "container/";
    private static final String ZONE = "zone/";

    private HeldGuests() {
    }

    /** The key of the virtual machine {@code name}. */
    public static String guest(final String name) {
        return GUEST + name;
    }

    /** The key of the container {@code name}. */
    public static String container(final String name) {
        return CONTAINER + name;
    }

    /** The key of the zone {@code name}. */
    public static String zone(final String name) {
        return ZONE + name;
    }

    /** Stops the guest of {@code machine} that {@code key} is, at {@code now}; false for a key that is no guest's. */
    public static boolean end(final IOsHost machine, final String key, final long now) {
        if (key.startsWith(GUEST)) {
            return VirtualHosts.stop(machine, key.substring(GUEST.length())).ok();
        }
        if (key.startsWith(CONTAINER)) {
            return Harbor.stop(machine, key.substring(CONTAINER.length()), now).ok();
        }
        return key.startsWith(ZONE)
                && Zones.act(machine, Zones.Verb.HALT, key.substring(ZONE.length()), 0, -1).ok();
    }
}
