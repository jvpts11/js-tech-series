/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os;

import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.program.ComputerSettings;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * A Linux distribution's services as systemd keeps them: cron and ssh, which are the machine's own switches, and
 * every service a package installed, which starts with the system as soon as it is installed. A Mainframe's services
 * are none of these: they are the network's.
 */
public final class SystemdUnits {

    /** What every unit's name ends in, which systemctl takes typed or left off. */
    public static final String SUFFIX = ".service";

    private SystemdUnits() {
    }

    /**
     * One unit as {@code systemctl} lists it.
     *
     * @param name        its name without the suffix
     * @param description the line systemctl shows beside it
     * @param active      whether it runs now
     */
    public record Unit(String name, String description, boolean active) {
    }

    /** Every unit on that machine, by name; none off a Linux distribution. */
    public static List<Unit> of(final IOsHost machine) {
        final ComputerConsoleState console = machine.console();
        final OsDef system = machine.installedOs();
        if (console == null || system == null || system.platform() != Platform.LINUX) {
            return List.of();
        }
        final ComputerSettings settings = console.settings();
        final List<Unit> out = new ArrayList<>();
        out.add(new Unit("cron", "Regular background program processing daemon", settings.cronEnabled()));
        out.add(new Unit("ssh", "OpenBSD Secure Shell server", settings.remoteAllowed()));
        for (final ProgramSpec service : OpenBsdServices.installedServices(console)) {
            out.add(new Unit(service.commandName(), service.displayName(), machine.serviceRunning(service)));
        }
        out.sort(Comparator.comparing(Unit::name));
        return out;
    }

    /** The unit a name typed at the prompt means, with its suffix or without; null when the machine has none. */
    @Nullable
    public static Unit find(final IOsHost machine, final String typed) {
        final String name = typed.endsWith(SUFFIX) ? typed.substring(0, typed.length() - SUFFIX.length()) : typed;
        for (final Unit unit : of(machine)) {
            if (unit.name().equals(name)) {
                return unit;
            }
        }
        return null;
    }

    /**
     * Starts or stops that unit now, until the machine starts over.
     *
     * @return false for a unit the machine has none of
     */
    public static boolean start(final IOsHost machine, final String typed, final boolean on) {
        final ComputerConsoleState console = machine.console();
        final Unit unit = find(machine, typed);
        if (unit == null || console == null) {
            return false;
        }
        switch (unit.name()) {
            case "cron" -> console.settings().setCronEnabled(on);
            case "ssh" -> console.settings().setRemoteAllowed(on);
            default -> {
                for (final ProgramSpec service : OpenBsdServices.installedServices(console)) {
                    if (service.commandName().equals(unit.name())) {
                        if (on) {
                            machine.startService(service.id());
                        } else {
                            machine.endService(service.id());
                        }
                    }
                }
            }
        }
        return true;
    }
}
