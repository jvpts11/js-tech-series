/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.virt;

import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.SolarixFamily;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.program.ComputerSettings;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import org.jetbrains.annotations.Nullable;

/**
 * A Solarix server's zones (computers/docs/design/virtual-machines.md), from Solarix 10 on: made with zonecfg,
 * installed, booted and halted with zoneadm. A running zone holds its services' memory; its CPU shares say what part
 * of the busy processors it gets beside the global zone and the others.
 */
@TextHolder
public final class Zones {

    /** The verbs zoneadm and zonecfg answer to. */
    public enum Verb {
        CREATE, SET, DELETE, INSTALL, BOOT, HALT, UNINSTALL
    }

    /* The most zones one server holds. */
    private static final int MOST = 16;
    /* Each verb: the state the zone must stand in, and the state it leaves it in. */
    private static final Map<Verb, ZoneDef.State[]> MOVES = Map.of(
            Verb.INSTALL, new ZoneDef.State[] {ZoneDef.State.CONFIGURED, ZoneDef.State.INSTALLED},
            Verb.BOOT, new ZoneDef.State[] {ZoneDef.State.INSTALLED, ZoneDef.State.RUNNING},
            Verb.HALT, new ZoneDef.State[] {ZoneDef.State.RUNNING, ZoneDef.State.INSTALLED},
            Verb.UNINSTALL, new ZoneDef.State[] {ZoneDef.State.INSTALLED, ZoneDef.State.CONFIGURED});

    private static final TextKey NO_ZONES = TextKey.of("jsc.virt.zones.none",
            "Zones need Solarix 10 or later.");
    private static final TextKey INSIDE_A_GUEST = TextKey.of("jsc.virt.zones.inside_a_guest",
            "Zones are made on the server itself, not inside a zone or a virtual machine.");
    private static final TextKey BAD_NAME = TextKey.of("jsc.virt.zones.bad_name",
            "%s: zone name must be letters, digits, - and _, up to 24, and not global.");
    private static final TextKey EXISTS = TextKey.of("jsc.virt.zones.exists", "%s: zone already exists");
    private static final TextKey NO_SUCH = TextKey.of("jsc.virt.zones.no_such", "%s: No such zone configured");
    private static final TextKey TOO_MANY = TextKey.of("jsc.virt.zones.too_many",
            "This server holds %s zones already.");
    private static final TextKey WRONG_STATE = TextKey.of("jsc.virt.zones.wrong_state",
            "zone '%s': must be %s to do this; it is %s.");
    private static final TextKey DONE = TextKey.of("jsc.virt.zones.done", "zone '%s': %s");
    private static final TextKey SET_DONE = TextKey.of("jsc.virt.zones.set_done",
            "zone '%s': cpu-shares=%s, capped-memory=%sM");
    private static final TextKey SHORT_MEMORY = TextKey.of("jsc.virt.zones.short_memory",
            "zone '%s': not enough memory to boot: %s MB free.");

    private Zones() {
    }

    /** Whether the machine's system has zones: Solarix from 10 on. */
    public static boolean available(final IOsHost machine) {
        final OsDef system = machine.installedOs();
        return system != null && system.platform() == Platform.SOLARIX
                && SolarixFamily.zonesAndDtrace(system.familyRank());
    }

    /** The machine's zones, the global zone not among them. */
    public static List<ZoneDef> of(final IOsHost machine) {
        final ComputerSettings settings = settings(machine);
        return settings == null ? List.of() : settings.zones();
    }

    /** Does {@code verb} on the zone {@code name}; {@code shares} and {@code capMb} size one being made or set. */
    public static VirtualHosts.Result act(final IOsHost machine, final Verb verb, final String name, final int shares,
                                          final int capMb) {
        // Only the machine itself gives a zone its place on the network; one made inside a guest would be nowhere.
        if (machine.guestRoot() != null) {
            return new VirtualHosts.Result(false, INSIDE_A_GUEST.text());
        }
        final ComputerSettings settings = settings(machine);
        if (!available(machine) || settings == null) {
            return new VirtualHosts.Result(false, NO_ZONES.text());
        }
        final List<ZoneDef> zones = new ArrayList<>(settings.zones());
        final ZoneDef zone = find(zones, name);
        final BiFunction<List<ZoneDef>, ZoneDef, Text> step = stepOf(verb);
        final Text refusal = check(machine, verb, name, zone, zones);
        if (refusal != null) {
            return new VirtualHosts.Result(false, refusal);
        }
        // Only set sizes a zone; a new one starts at the default shares and no cap, booting or halting keeps both.
        final ZoneDef sized;
        if (zone == null) {
            sized = new ZoneDef(name, 0, ZoneDef.State.CONFIGURED, shares > 0 ? shares : ZoneDef.DEFAULT_SHARES,
                    Math.max(0, capMb));
        } else if (verb == Verb.SET) {
            sized = zone.sized(shares > 0 ? shares : zone.shares(), capMb >= 0 ? capMb : zone.capMb());
        } else {
            sized = zone;
        }
        final Text said = step.apply(zones, sized);
        settings.setZones(renumbered(zones));
        machine.setChanged();
        return new VirtualHosts.Result(true, said);
    }

    /** Every zone halted, as when the server starts: a zone runs only while its system does. */
    public static void haltAll(final IOsHost machine) {
        final ComputerSettings settings = settings(machine);
        if (settings == null || settings.zones().isEmpty()) {
            return;
        }
        final List<ZoneDef> halted = new ArrayList<>();
        for (final ZoneDef zone : settings.zones()) {
            halted.add(zone.state() == ZoneDef.State.RUNNING ? zone.in(ZoneDef.State.INSTALLED) : zone);
        }
        settings.setZones(renumbered(halted));
    }

    /** The zone named {@code name} among {@code zones}, or null. */
    @Nullable
    public static ZoneDef find(final List<ZoneDef> zones, final String name) {
        for (final ZoneDef zone : zones) {
            if (zone.name().equals(name)) {
                return zone;
            }
        }
        return null;
    }

    /* Why the verb cannot be done, or null when it can. */
    @Nullable
    private static Text check(final IOsHost machine, final Verb verb, final String name, @Nullable final ZoneDef zone,
                              final List<ZoneDef> zones) {
        if (verb == Verb.CREATE) {
            if (!GuestVm.validName(name) || name.equals("global")) {
                return BAD_NAME.with(name);
            }
            if (zone != null) {
                return EXISTS.with(name);
            }
            return zones.size() >= MOST ? TOO_MANY.with(MOST) : null;
        }
        if (zone == null) {
            return NO_SUCH.with(name);
        }
        final ZoneDef.State[] move = MOVES.get(verb);
        if (move != null && zone.state() != move[0]) {
            return WRONG_STATE.with(name, move[0].serializedName(), zone.state().serializedName());
        }
        if (verb == Verb.DELETE && zone.state() != ZoneDef.State.CONFIGURED) {
            return WRONG_STATE.with(name, ZoneDef.State.CONFIGURED.serializedName(), zone.state().serializedName());
        }
        final int free = machine.ramLedger().promisableMb() - machine.ramLedger().usedMb();
        return verb == Verb.BOOT && free < ZoneDef.RUNNING_MB ? SHORT_MEMORY.with(name, Math.max(0, free)) : null;
    }

    /* What each verb does to the list: makes, sets, deletes, or moves the zone along. */
    private static BiFunction<List<ZoneDef>, ZoneDef, Text> stepOf(final Verb verb) {
        if (verb == Verb.CREATE) {
            return (zones, zone) -> {
                zones.add(zone);
                return DONE.with(zone.name(), "configured");
            };
        }
        if (verb == Verb.SET) {
            return (zones, zone) -> {
                zones.set(indexOf(zones, zone.name()), zone);
                return SET_DONE.with(zone.name(), zone.shares(), zone.capMb());
            };
        }
        if (verb == Verb.DELETE) {
            return (zones, zone) -> {
                zones.remove(indexOf(zones, zone.name()));
                return DONE.with(zone.name(), "deleted");
            };
        }
        final ZoneDef.State next = MOVES.get(verb)[1];
        return (zones, zone) -> {
            zones.set(indexOf(zones, zone.name()), find(zones, zone.name()).in(next));
            return DONE.with(zone.name(), next.serializedName());
        };
    }

    private static int indexOf(final List<ZoneDef> zones, final String name) {
        for (int i = 0; i < zones.size(); i++) {
            if (zones.get(i).name().equals(name)) {
                return i;
            }
        }
        return -1;
    }

    /*
     * The running zones numbered as zoneadm numbers them: each keeps the number it booted with until it halts, since
     * what runs in it goes by that number, and one just booted takes the next past all of them; the rest have none.
     */
    private static List<ZoneDef> renumbered(final List<ZoneDef> zones) {
        int last = 0;
        for (final ZoneDef zone : zones) {
            last = Math.max(last, zone.state() == ZoneDef.State.RUNNING ? zone.number() : 0);
        }
        final List<ZoneDef> out = new ArrayList<>();
        for (final ZoneDef zone : zones) {
            final int number = zone.state() != ZoneDef.State.RUNNING ? 0
                    : zone.number() > 0 ? zone.number() : ++last;
            out.add(new ZoneDef(zone.name(), number, zone.state(), zone.shares(), zone.capMb()));
        }
        return out;
    }

    @Nullable
    private static ComputerSettings settings(final IOsHost machine) {
        final ComputerConsoleState console = machine.console();
        return console == null ? null : console.settings();
    }
}
