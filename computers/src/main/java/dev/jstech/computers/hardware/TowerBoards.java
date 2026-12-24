/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.hardware;

import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.Set;

/**
 * The boards each of the towers takes, era by era, as the tower cases of the time did: Baby-AT and AT in the Vintage,
 * the consumer ATX after it; the workstation's EATX for the Workstation Computer in every era and the Cluster
 * Management Computer from the Legacy on; never for the Personal Computer or the Crafting Computer
 * (computers/docs/design/hardware.md).
 *
 * <p>An EATX board may carry two sockets, and a tower that takes one seats a second row for them: a second processor
 * and four more modules, used only while a two-socket board is in.
 */
public final class TowerBoards {

    private static final Set<FormFactor> VINTAGE = Set.of(FormFactor.BABY_AT, FormFactor.AT);
    private static final Set<FormFactor> CONSUMER = Set.of(FormFactor.ATX);
    private static final Set<FormFactor> CLUSTER = Set.of(FormFactor.ATX, FormFactor.EATX);
    private static final Set<FormFactor> WORKSTATION = Set.of(FormFactor.EATX);

    private TowerBoards() {
    }

    /** The boards a Personal Computer of {@code era} takes: a consumer's, never a workstation's. */
    public static Set<FormFactor> personalComputer(final Era era) {
        return era == HardwareEra.VINTAGE ? VINTAGE : CONSUMER;
    }

    /**
     * The boards a Personal Computer of {@code era} took before there was a Workstation Computer: the workstation's
     * EATX too, from the Transition on. One built on it then keeps running on it.
     */
    public static Set<FormFactor> personalComputerBefore(final Era era) {
        return era == HardwareEra.VINTAGE ? VINTAGE : era == HardwareEra.LEGACY ? CONSUMER : CLUSTER;
    }

    /** The boards a Workstation Computer of any era takes: the workstation's EATX, with one socket or two. */
    public static Set<FormFactor> workstationComputer(final Era era) {
        return WORKSTATION;
    }

    /** The boards a Cluster Management Computer of {@code era} takes. */
    public static Set<FormFactor> clusterManagementComputer(final Era era) {
        return era == HardwareEra.VINTAGE ? VINTAGE : CLUSTER;
    }

    /** The boards a Crafting Computer of {@code era} takes. */
    public static Set<FormFactor> craftingComputer(final Era era) {
        return era == HardwareEra.VINTAGE ? VINTAGE : CONSUMER;
    }

    /** Whether a tower that takes {@code boards} seats a second row, for a two-socket workstation board. */
    public static boolean secondRow(final Set<FormFactor> boards) {
        return boards.contains(FormFactor.EATX);
    }
}
