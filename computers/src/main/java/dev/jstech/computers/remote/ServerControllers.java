/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.remote;

import dev.jstech.computers.blockentity.AbstractServerHostBlockEntity;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.NetworkDns;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.boot.BootSequence;
import dev.jstech.core.id.IStableId;
import dev.jstech.core.id.StableIds;
import dev.jstech.core.text.Text;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;

/**
 * A server's management controller (computers/docs/design/programs.md): it answers on the server's management port at
 * {@code <server>-mgmt} even with the system off, shows what the server is and how it stands, turns it on and off
 * and resets it, and shows its screen from the power-on self-test on, as a real server's remote access controller
 * does. Every server in a cabinet or standing on the floor has one.
 */
public final class ServerControllers {

    /** What a controller's name ends with: the server's own, then this. */
    public static final String SUFFIX = "-mgmt";

    private ServerControllers() {
    }

    /** What a controller is asked to do, travelling by its id from the page to the server. */
    public enum Action implements IStableId {
        POWER_ON(0),
        POWER_OFF(1),
        RESET(2);

        private final int id;

        private static final StableIds<Action> IDS = StableIds.of(Action.class);

        Action(final int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }

        /** The action of id {@code id}, or switching on for one no action has. */
        public static Action byId(final int id) {
            return IDS.byId(id, POWER_ON);
        }
    }

    /** What is on the server's own screen now, which its controller shows from anywhere; it travels by its id. */
    public enum Screen implements IStableId {
        /** Nothing: the server has no power, or no parts that make a computer. */
        DARK(0),
        /** Its system closing down. */
        CLOSING(1),
        /** The power-on self-test. */
        SELF_TEST(2),
        /** The end of a self-test that found nothing to start. */
        NO_SYSTEM(3),
        /** Its boot manager, waiting for a choice. */
        BOOT_MENU(4),
        /** Its system coming up. */
        STARTING(5),
        /** Its system, up. */
        UP(6),
        /** A setup: its firmware's, or that of a system being installed. */
        SETUP(7);

        private final int id;

        private static final StableIds<Screen> IDS = StableIds.of(Screen.class);

        Screen(final int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }

        /** The screen of id {@code id}, or a dark one for an id none has. */
        public static Screen byId(final int id) {
            return IDS.byId(id, DARK);
        }
    }

    /**
     * The controller {@code name} names, as {@code from} reaches it: {@code srv-web-mgmt} or its full name, on the
     * network {@code from} is on.
     */
    public static Optional<Found> find(final ServerLevel level, final IOsHost from, final String name) {
        final NetworkUuid network = from.networkUuid();
        if (network == null) {
            return Optional.empty();
        }
        String asked = name.trim().toLowerCase(Locale.ROOT);
        final String zone = "." + NetworkDns.zone(level.getServer(), network).toLowerCase(Locale.ROOT);
        if (asked.endsWith(zone)) {
            asked = asked.substring(0, asked.length() - zone.length());
        }
        if (!asked.endsWith(SUFFIX)) {
            return Optional.empty();
        }
        final String server = asked.substring(0, asked.length() - SUFFIX.length());
        for (final NetworkHosts.Host host : HostIndex.hostsOf(level, network)) {
            // A guest of a server answers to no controller: the controller is the physical server's.
            if (host.block() instanceof AbstractServerHostBlockEntity cabinet && host.guest() == null
                    && host.hostname().equalsIgnoreCase(server)) {
                return Optional.of(new Found(cabinet, host.slot(), host, network));
            }
        }
        // One switched off left the network with its server, and the controller, on power of its own, did not.
        return NetworkHosts.switchedOff(network, server)
                .flatMap(host -> host.block() instanceof AbstractServerHostBlockEntity cabinet
                        ? Optional.of(new Found(cabinet, host.slot(), host, network)) : Optional.empty());
    }

    /** How the server behind {@code found} stands, as its controller says it. */
    public static State stateOf(final ServerLevel level, final Found found) {
        final AbstractServerHostBlockEntity cabinet = found.cabinet();
        final int slot = found.slot();
        final IOsHost unit = cabinet.unitHost(slot);
        final OsDef os = unit == null ? null : unit.installedOs();
        final String zone = NetworkDns.zone(level.getServer(), found.network());
        final String hostname = found.host().hostname().toLowerCase(Locale.ROOT);
        final Screen screen = unit == null || !cabinet.unitRunning(slot) ? Screen.DARK : screenOf(unit);
        return new State(found.host().description().isBlank() ? hostname : found.host().description(), hostname,
                hostname + SUFFIX + "." + zone, found.host().address(level, found.network()).ipv4().toString(),
                cabinet.bayPowerOn(slot), cabinet.unitRunning(slot), os == null ? "" : os.displayName(),
                unit == null ? 0 : unit.installedCpus(), unit == null ? 0 : unit.maxCpuMhz(),
                unit == null ? 0 : unit.ramLedger().totalMb(), unit == null ? 0 : disksIn(unit), screen,
                screen == Screen.STARTING ? startedSoFar(unit) : List.of(),
                unit == null ? ControllerReadings.NONE : ControllerReadings.of(level, found, unit));
    }

    /* How many disks are in the server: its bays with nothing in them are no disks. */
    private static int disksIn(final IOsHost unit) {
        return (int) unit.diskStacks().stream().filter(disk -> !disk.isEmpty()).count();
    }

    /** Does {@code action} to the server behind {@code found}. */
    public static void act(final Found found, final Action action) {
        final AbstractServerHostBlockEntity cabinet = found.cabinet();
        switch (action) {
            case POWER_ON -> cabinet.setBayPower(found.slot(), true);
            case POWER_OFF -> cabinet.setBayPower(found.slot(), false);
            case RESET -> {
                // A reset cuts the power and gives it back at once, as the controller's reset does.
                cabinet.setBayPower(found.slot(), false);
                cabinet.setBayPower(found.slot(), true);
            }
        }
    }

    /* What a running server's screen shows, by the phase its start or its end is in, as its own monitor would. */
    private static Screen screenOf(final IOsHost unit) {
        if (unit.goingDown()) {
            return Screen.CLOSING;
        }
        if (unit.haltedAtPost()) {
            return Screen.NO_SYSTEM;
        }
        if (unit.needsPost() || unit.postRemaining() > 0) {
            return Screen.SELF_TEST;
        }
        if (unit.atBootMenu()) {
            return Screen.BOOT_MENU;
        }
        if (unit.booting()) {
            return Screen.STARTING;
        }
        return unit.hasOs() && !unit.installationWaiting() ? Screen.UP : Screen.SETUP;
    }

    /* The steps the system coming up on {@code unit} has reached, as its own screen lists them. */
    private static List<Text> startedSoFar(final IOsHost unit) {
        final BootSequence sequence = unit.bootSequence();
        final int total = unit.bootTotal();
        return sequence.lines().subList(0, sequence.shownAt(total - unit.bootRemaining(), total)).stream()
                .map(BootSequence.Line::label).toList();
    }

    /**
     * A controller found: the cabinet, the server's place in it, the server as the network lists it, and the network.
     */
    public record Found(AbstractServerHostBlockEntity cabinet, int slot, NetworkHosts.Host host, NetworkUuid network) {
    }

    /**
     * How a server stands, as its controller says it.
     *
     * @param name      the name its owner gave it, else its hostname
     * @param hostname  its hostname
     * @param mgmt      the controller's full name
     * @param address   the address it answers at
     * @param powered   whether its power is on
     * @param running   whether it is on with parts that make a computer
     * @param os        its system's name, empty for none
     * @param cpus      how many processors it holds
     * @param cpuMhz    their clock
     * @param ramMb     its memory
     * @param disks     how many disks it holds
     * @param screen    what is on its own screen
     * @param started   the steps its system has reached while it comes up, empty at any other time
     * @param readings  what it reads of the server's parts, its power, its heat and its log
     */
    public record State(String name, String hostname, String mgmt, String address, boolean powered, boolean running,
                        String os, int cpus, int cpuMhz, int ramMb, int disks, Screen screen, List<Text> started,
                        ControllerReadings readings) {
    }
}
