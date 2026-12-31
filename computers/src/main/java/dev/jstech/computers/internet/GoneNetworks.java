/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet;

import dev.jstech.computers.backup.BackupSchedule;
import dev.jstech.computers.crafting.MachineTimes;
import dev.jstech.computers.paradox.PlanLoaders;
import dev.jstech.computers.wireless.NetworkWifi;
import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.core.persistence.NetworkRegistry;
import dev.jstech.core.uuid.NetworkUuid;
import net.minecraft.server.level.ServerLevel;

/**
 * What a network that is gone leaves: nothing. A network whose Mainframe is broken, with no Subframe or standby to
 * take over, disappears: its id, its name (and so its domain), its Wi-Fi and its addresses go back to the server, free
 * for another network. The servers keep their files, and a new Mainframe makes a new network that finds them
 * (computers/docs/design/computers.md, computers/docs/design/internet.md).
 */
public final class GoneNetworks {

    private GoneNetworks() {
    }

    /** Frees everything the server kept for {@code network}, which no Mainframe runs any more. */
    public static void forget(final ServerLevel level, final NetworkUuid network) {
        NetworkRegistry.removeNetwork(level, network);
        NetworkNames.forget(level.getServer(), network);
        NetworkWifi.forget(level.getServer(), network);
        Addresses.forget(level.getServer(), network);
        Domains.forget(level.getServer(), network);
        PortForwards.forget(level.getServer(), network);
        NetworkCertificates.forget(level.getServer(), network);
        BackupSchedule.forget(level.getServer(), network);
        MachineTimes.forget(level.getServer(), network);
        PlanLoaders.forget(level.getServer(), network);
        HostIndex.forget(level, network);
        NetworkDns.forget(network);
    }
}
