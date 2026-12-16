/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.hardware;

import dev.jstech.computers.rack.RackChassis;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Every Floor Server (computers/docs/design/computers.md): Sun's Enterprise 450 in the Vintage, a generic one in each
 * era after, which takes the rack servers' boards, and Pakard's Integrum rx4640 and rx3600 in the Legacy and the
 * Transition, on Pakard's zx1 and zx2. Their fronts' trays are their models': the counts of drives are estimates,
 * weighed in play.
 */
public final class FloorServers {

    public static final FloorServer SUN_ENTERPRISE_450 = FloorServer.of("sun_enterprise_450", HardwareEra.VINTAGE,
            Set.of(HouseBoards.SUN_ENTERPRISE_450), 2, 3);
    public static final FloorServer LEGACY = FloorServer.of("floor_server_legacy", HardwareEra.LEGACY,
            RackChassis.serverBoards(), 2, 3);
    public static final FloorServer TRANSITION = FloorServer.of("floor_server_transition", HardwareEra.TRANSITION,
            RackChassis.serverBoards(), 2, 4);
    public static final FloorServer STANDARD = FloorServer.of("floor_server", HardwareEra.STANDARD,
            RackChassis.serverBoards(), 2, 6);
    public static final FloorServer ADVANCED = FloorServer.of("floor_server_advanced", HardwareEra.ADVANCED,
            RackChassis.serverBoards(), 3, 8);
    public static final FloorServer EXA = FloorServer.of("floor_server_exa", HardwareEra.EXA,
            RackChassis.serverBoards(), 2, 8);
    public static final FloorServer PAKARD_INTEGRUM_RX4640 = FloorServer.of("pakard_integrum_rx4640",
            HardwareEra.LEGACY, Set.of(HouseBoards.PAKARD_ZX1), 2, 4);
    public static final FloorServer PAKARD_INTEGRUM_RX3600 = FloorServer.of("pakard_integrum_rx3600",
            HardwareEra.TRANSITION, Set.of(HouseBoards.PAKARD_ZX2), 2, 4);

    public static final List<FloorServer> ALL = List.of(SUN_ENTERPRISE_450, LEGACY, TRANSITION, STANDARD, ADVANCED, EXA,
            PAKARD_INTEGRUM_RX4640, PAKARD_INTEGRUM_RX3600);

    private FloorServers() {
    }

    /** The Floor Server whose model is called {@code name}, if one is. */
    public static Optional<FloorServer> named(final String name) {
        return ALL.stream().filter(floor -> floor.model().equals(name)).findFirst();
    }
}
