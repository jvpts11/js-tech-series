/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program;

import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.harbor.Harbor;
import dev.jstech.computers.os.virt.VirtualHosts;
import dev.jstech.computers.program.cli.ICliVirtual;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.BiFunction;

/**
 * The hypervisor's verbs, each the work it does on a server: the command line and the virtual machine managers both
 * ask through this table, so a verb behaves the same whichever face asked for it.
 */
public final class VirtualOps {

    /**
     * What a verb is asked: the guest, the system a new one runs, what it is given, and the tick it is asked at.
     *
     * @param name     the guest
     * @param systemId the system a new guest runs, by id; empty for the host's own or none
     * @param vcpus    the cores it is given
     * @param mb       the memory it is given
     * @param now      the game tick
     */
    public record Ask(String name, String systemId, int vcpus, int mb, long now) {
    }

    /** Each verb's work. */
    public static final Map<ICliVirtual.VmVerb, BiFunction<IOsHost, Ask, VirtualHosts.Result>> VERBS =
            new EnumMap<>(Map.of(
                    ICliVirtual.VmVerb.CREATE, (machine, ask) -> VirtualHosts.create(machine, ask.name(),
                            ask.systemId(), ask.vcpus(), ask.mb()),
                    ICliVirtual.VmVerb.START, (machine, ask) -> VirtualHosts.start(machine, ask.name(), ask.now()),
                    ICliVirtual.VmVerb.STOP, (machine, ask) -> VirtualHosts.stop(machine, ask.name()),
                    ICliVirtual.VmVerb.REMOVE, (machine, ask) -> VirtualHosts.remove(machine, ask.name()),
                    ICliVirtual.VmVerb.RESIZE, (machine, ask) -> VirtualHosts.resize(machine, ask.name(),
                            ask.vcpus(), ask.mb())));

    /**
     * What Harborer's engine is asked: the container, the image a new one runs, its limit, its ports and the tick.
     *
     * @param name  the container
     * @param image the image a new one runs
     * @param mb    the memory it may hold
     * @param ports the port it publishes, {@code 8080:80}, or empty
     * @param now   the game tick
     */
    public record HarborAsk(String name, String image, int mb, String ports, long now) {
    }

    /** Each of Harborer's verbs' work, the command line and Harborer Desktop asking alike. */
    public static final Map<ICliVirtual.HarborVerb, BiFunction<IOsHost, HarborAsk, Harbor.Result>> HARBOR =
            new EnumMap<>(Map.of(
                    ICliVirtual.HarborVerb.RUN, (machine, ask) -> Harbor.run(machine, ask.name(), ask.image(),
                            ask.mb(), ask.ports(), ask.now()),
                    ICliVirtual.HarborVerb.START, (machine, ask) -> Harbor.start(machine, ask.name(), ask.now()),
                    ICliVirtual.HarborVerb.STOP, (machine, ask) -> Harbor.stop(machine, ask.name(), ask.now()),
                    ICliVirtual.HarborVerb.REMOVE, (machine, ask) -> Harbor.remove(machine, ask.name(),
                            ask.now())));

    private VirtualOps() {
    }
}
