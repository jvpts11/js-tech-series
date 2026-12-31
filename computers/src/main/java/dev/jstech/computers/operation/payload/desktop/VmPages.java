/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.desktop;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.proc.ProcessFigures;
import dev.jstech.computers.os.virt.GuestVm;
import dev.jstech.computers.os.virt.Hypervisor;
import dev.jstech.computers.os.virt.VirtualHosts;
import dev.jstech.computers.os.virt.VmLedger;
import dev.jstech.computers.os.virt.ZoneDef;
import dev.jstech.computers.os.virt.Zones;
import dev.jstech.computers.program.VirtualOps;
import dev.jstech.computers.program.cli.ICliVirtual;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.core.text.Text;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;

/**
 * The server side of the virtual machine managers: a verb asked from the window done through the same table the
 * command line uses, and the table sent back with what it came to.
 */
public final class VmPages {

    /* The verbs by the names the window sends. */
    private static final Map<String, ICliVirtual.VmVerb> VERBS = Map.of("create", ICliVirtual.VmVerb.CREATE,
            "start", ICliVirtual.VmVerb.START, "stop", ICliVirtual.VmVerb.STOP, "remove", ICliVirtual.VmVerb.REMOVE,
            "resize", ICliVirtual.VmVerb.RESIZE);
    /* The name a zones table goes under, and the start of a zone verb's name. */
    private static final String ZONES = VmTablePayload.ZONES;
    /* The zone verbs by the names the Container Manager sends. */
    private static final Map<String, Zones.Verb> ZONE_VERBS = Map.of("zones:boot", Zones.Verb.BOOT,
            "zones:halt", Zones.Verb.HALT, "zones:install", Zones.Verb.INSTALL, "zones:set", Zones.Verb.SET);
    /* The global zone's busyness at rest, and what each share of a running zone adds, in thousandths. */
    private static final int GLOBAL_BUSY_PERMILLE = 60;
    private static final int ZONE_BUSY_PER_SHARE = 12;
    /* A running guest's busyness at rest, of its own cores, around which it moves second by second. */
    private static final int GUEST_BUSY_PERMILLE = 420;
    private static final long TICKS_PER_SECOND = 20L;

    private VmPages() {
    }

    /** Does what {@code ask} asks of {@code machine} at {@code now}, and the table after it. */
    public static VmTablePayload answer(final IOsHost machine, final VmCommandPayload ask, final long now) {
        if (ask.verb().startsWith(ZONES)) {
            return zones(machine, ask, now);
        }
        final ICliVirtual.VmVerb verb = VERBS.get(ask.verb());
        if (verb == null) {
            return table(machine, ask.hostPos(), now, Text.EMPTY, true);
        }
        final VirtualHosts.Result done = VirtualOps.VERBS.get(verb).apply(machine, new VirtualOps.Ask(ask.name(),
                VirtualHosts.systemFor(machine, ask.system()), ask.vcpus(), ask.mb(), now));
        return table(machine, ask.hostPos(), now, done.message(), done.ok());
    }

    /**
     * A Solarix server's zones for the Container Manager, as a table named "zones": the global zone
     * first, each zone with its state, its shares as its cores, its memory cap as its memory, and its CPU now. A verb
     * after the name ({@code zones:boot}) moves the zone named along first.
     */
    public static VmTablePayload zones(final IOsHost machine, final VmCommandPayload ask, final long now) {
        Text said = Text.EMPTY;
        boolean ok = true;
        final Zones.Verb verb = ZONE_VERBS.get(ask.verb());
        if (verb != null) {
            final VirtualHosts.Result done = Zones.act(machine, verb, ask.name(), ask.vcpus(), ask.mb());
            said = done.message();
            ok = done.ok();
        }
        final String host = machine instanceof IComputerTerminalHost terminal ? terminal.hostname() : "";
        if (!Zones.available(machine)) {
            return new VmTablePayload(ask.hostPos(), "", host, machine.cpuCores(), machine.ramTotalMb(), 0, 0, 0, 0,
                    0, List.of(), said, ok);
        }
        final long second = now / TICKS_PER_SECOND;
        final List<VmTablePayload.Row> rows = new ArrayList<>();
        rows.add(new VmTablePayload.Row("global", 0, ZoneDef.State.RUNNING.serializedName(), ZoneDef.DEFAULT_SHARES,
                0, true, Math.min(100, ProcessFigures.cpu(GLOBAL_BUSY_PERMILLE, 7, second) / 10)));
        for (final ZoneDef zone : Zones.of(machine)) {
            final boolean running = zone.state() == ZoneDef.State.RUNNING;
            final int busy = running ? ProcessFigures.cpu(zone.shares() * ZONE_BUSY_PER_SHARE, zone.name().hashCode(),
                    second) / 10 : 0;
            rows.add(new VmTablePayload.Row(zone.name(), zone.number(), zone.state().serializedName(), zone.shares(),
                    zone.capMb(), running, Math.min(100, busy)));
        }
        return new VmTablePayload(ask.hostPos(), ZONES, host, machine.cpuCores(), machine.ramTotalMb(), 0,
                ZoneDef.RUNNING_MB, 0, 0, 0, rows, said, ok);
    }

    /** The table of {@code machine}'s guests at {@code now}, with what the last command came to. */
    public static VmTablePayload table(final IOsHost machine, final IHostAddress hostPos, final long now,
                                       final Text said, final boolean ok) {
        final String host = machine instanceof IComputerTerminalHost terminal ? terminal.hostname() : "";
        final Hypervisor hypervisor = VirtualHosts.hypervisorOf(machine).orElse(null);
        if (hypervisor == null) {
            return new VmTablePayload(hostPos, "", host, machine.cpuCores(), machine.ramTotalMb(), 0, 0, 0, 0, 0,
                    List.of(), said, ok);
        }
        final VmLedger ledger = VirtualHosts.ledger(machine, hypervisor);
        final long second = now / TICKS_PER_SECOND;
        final List<VmTablePayload.Row> rows = new ArrayList<>();
        for (final GuestVm guest : VirtualHosts.guests(machine)) {
            final ResourceLocation id = ResourceLocation.tryParse(guest.systemId());
            final OsDef system = id == null ? null : OsRegistry.getOs(id);
            final int busy = guest.running()
                    ? ProcessFigures.cpu(GUEST_BUSY_PERMILLE, guest.number() * 97, second) / 10 : 0;
            rows.add(new VmTablePayload.Row(guest.name(), guest.number(),
                    system == null ? guest.systemId() : system.displayName(), guest.vcpus(), guest.memoryMb(),
                    guest.running(), Math.min(100, busy), guest.running() ? Math.max(0L, now - guest.since()) : 0L));
        }
        return new VmTablePayload(hostPos, hypervisor.shown(), host, ledger.hostCores(), ledger.hostMb(),
                ledger.keptCores(), ledger.keptMb(), ledger.freeCores(), ledger.freeMb(),
                hypervisor.overheadPercent(), rows, said, ok);
    }
}
