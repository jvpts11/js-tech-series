/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.harbor;

import dev.jstech.computers.machine.HarborPrograms;
import dev.jstech.computers.machine.HarborStore;
import dev.jstech.computers.machine.MachinePrograms;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.MachineMemory;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.program.ComputerSettings;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.jetbrains.annotations.Nullable;

/**
 * Harborer's engine on a Linux machine (computers/docs/design/virtual-machines.md): the containers the machine keeps,
 * started, stopped and removed. A running container holds what its image's program holds, up to its limit, and keeps
 * its share of a core busy; it shares the machine's system, so there is no second system to pay for. A program that
 * asks more than its limit is stopped by the system at once, as a real one is. A container of an image a player built
 * runs the program in it, a process of the machine with the container's folder for its disk.
 */
@TextHolder
public final class Harbor {

    /** The settings name the containers are kept under. */
    public static final String KEY = "harbor.containers";
    /** The engine's own memory while any container runs. */
    public static final int ENGINE_MB = 64;
    /** The process the engine is on the machine, and each running container's. */
    public static final String ENGINE = "harborerd";
    public static final String SHIM = "harborer-shim";
    /** Said of an image nobody has. */
    public static final TextKey NO_IMAGE = TextKey.of("jsc.harbor.no_image",
            "Unable to find image '%s' on the network registry.");

    private static final int MOST = 32;
    /* What the machine keeps for its own system before any container is given memory. */
    private static final int SYSTEM_KEEPS_MB = 512;
    /* What the engine holds beside a program of a player's own, which the machine counts as the process it is. */
    private static final int SHIM_MB = 8;
    /* The code a container ends with whose program could not be started, as a shell gives a command it cannot find. */
    private static final int NOT_STARTED = 127;
    /* The first port tried for a program whose own is taken, as a server's second site goes to 8080. */
    private static final int NEXT_PORT = 8_080;

    private static final TextKey NO_MACHINE = TextKey.of("jsc.harbor.no_machine", "No machine to run containers on.");
    private static final TextKey BAD_NAME = TextKey.of("jsc.harbor.bad_name",
            "Invalid container name \"%s\": use lower case letters, digits, dots and dashes.");
    private static final TextKey BAD_PORTS = TextKey.of("jsc.harbor.bad_ports",
            "Invalid port publishing \"%s\": write it as host:container, 8080:80.");
    private static final TextKey EXISTS = TextKey.of("jsc.harbor.exists",
            "The container name \"%s\" is already in use.");
    private static final TextKey TOO_MANY = TextKey.of("jsc.harbor.too_many",
            "This machine keeps at most %s containers.");
    private static final TextKey PORT_TAKEN = TextKey.of("jsc.harbor.port_taken",
            "Port %s is already allocated to %s.");
    private static final TextKey NO_MEMORY = TextKey.of("jsc.harbor.no_memory",
            "Not enough memory: %s asks %s MB and %s MB are free for containers.");
    private static final TextKey NO_ROOM = TextKey.of("jsc.harbor.no_room",
            "No space left on the disk for the files of %s.");
    private static final TextKey STARTED = TextKey.of("jsc.harbor.started",
            "Started %s (container %s), limited to %s MB");
    private static final TextKey KILLED = TextKey.of("jsc.harbor.killed",
            "%s stopped at once: its program asks %s MB and the limit is %s MB (exit 137)");
    private static final TextKey NO_SUCH = TextKey.of("jsc.harbor.no_such", "No such container: %s");
    private static final TextKey ALREADY = TextKey.of("jsc.harbor.already", "%s is already running.");
    private static final TextKey NOT_RUNNING = TextKey.of("jsc.harbor.not_running", "%s is not running.");
    private static final TextKey STOPPED = TextKey.of("jsc.harbor.stopped", "%s");
    private static final TextKey RUNNING_RM = TextKey.of("jsc.harbor.running_rm",
            "You cannot remove a running container %s: stop it first.");

    private Harbor() {
    }

    /** The containers the machine keeps, in the order they were made. */
    public static List<Container> containers(final IOsHost machine) {
        final ComputerSettings settings = settings(machine);
        if (settings == null) {
            return List.of();
        }
        final List<Container> out = new ArrayList<>();
        for (final String line : settings.lines(KEY)) {
            Container.parse(line).ifPresent(out::add);
        }
        return out;
    }

    /** What a container holds of the machine's memory: its program's, up to its limit, while it runs. */
    public static int heldMb(final IOsHost machine, final Container container) {
        if (!container.running()) {
            return 0;
        }
        final int uses = container.own() ? HarborPrograms.heldMb(machine, container)
                : HarborImages.find(container.image()).map(HarborImages.Image::useMb).orElse(64);
        return Math.min(uses, container.memoryMb());
    }

    /**
     * What the engine holds for a running container: all of it for one of the registry's images, and the little beside
     * its program for one of a player's own, whose program is a process the machine counts itself.
     */
    public static int engineMb(final IOsHost machine, final Container container) {
        return container.own() ? SHIM_MB : heldMb(machine, container);
    }

    /** The last {@code most} lines a container's log has at {@code now}, {@code count} where one counts something. */
    public static List<String> log(final IOsHost machine, final Container container, final long now, final long count,
                                   final int most) {
        return container.own() ? HarborPrograms.log(machine, container, most)
                : HarborImages.find(container.image()).map(image -> image.logLines(container.name(),
                        container.running() ? (now - container.since()) / 20L : 0L, count, most)).orElse(List.of());
    }

    /** Where the port {@code port} of a new container is published when nobody says: its own, or the next one free. */
    public static String freePorts(final IOsHost machine, final int port) {
        if (port <= 0) {
            return "";
        }
        int outside = port;
        for (int next = NEXT_PORT; holder(machine, containers(machine), String.valueOf(outside)) != null; next++) {
            outside = next;
        }
        return outside + ":" + port;
    }

    /** The port the program of the image {@code ref} listens on, 0 for none said or no such image here. */
    public static int portOf(final IOsHost machine, final String ref) {
        return HarborImages.find(ref).map(HarborImages.Image::port).orElseGet(() ->
                HarborStore.find(machine, ref).map(OwnImage::port).orElse(0));
    }

    /** Makes a container named {@code name} of {@code imageRef} and starts it at {@code now}. */
    public static Result run(final IOsHost machine, final String name, final String imageRef, final int mb,
                             final String ports, final long now) {
        final ComputerSettings settings = settings(machine);
        if (settings == null) {
            return fail(NO_MACHINE.text());
        }
        final Optional<HarborImages.Image> image = HarborImages.find(imageRef);
        final OwnImage own = image.isPresent() ? null : HarborStore.find(machine, imageRef).orElse(null);
        if (image.isEmpty() && own == null) {
            return fail(NO_IMAGE.with(imageRef));
        }
        final List<Container> all = containers(machine);
        final String named = name.isEmpty() ? freeName(all, own == null ? image.get().name() : own.name()) : name;
        if (!Container.validName(named)) {
            return fail(BAD_NAME.with(named));
        }
        if (!Container.validPorts(ports)) {
            return fail(BAD_PORTS.with(ports));
        }
        if (find(all, named) != null) {
            return fail(EXISTS.with(named));
        }
        if (all.size() >= MOST) {
            return fail(TOO_MANY.with(MOST));
        }
        final String id = freeId(all, named);
        Container made = new Container(id, named, own == null ? image.get().ref() : own.ref(), mb, ports, false, now,
                0, 0, own != null);
        if (own != null && !HarborPrograms.lay(machine, made, own)) {
            return fail(NO_ROOM.with(named));
        }
        if (mb <= 0) {
            // With no limit asked for, the one given leaves the image its own memory: only one set by hand is too low.
            made = made.limited(Math.max(Container.DEFAULT_MB, asksMb(machine, made)));
        }
        all.add(made);
        save(machine, settings, all);
        return start(machine, named, now);
    }

    /** Starts the container {@code name} at {@code now}, when its port is free and the machine has its memory. */
    public static Result start(final IOsHost machine, final String name, final long now) {
        settle(machine, now);
        final ComputerSettings settings = settings(machine);
        final List<Container> all = containers(machine);
        final Container container = find(all, name);
        if (settings == null || container == null) {
            return fail(NO_SUCH.with(name));
        }
        if (container.running()) {
            return fail(ALREADY.with(name));
        }
        final String hostPort = hostPort(container.ports());
        final String holder = hostPort.isEmpty() ? null : holder(machine, all, hostPort);
        if (holder != null) {
            return fail(PORT_TAKEN.with(hostPort, holder));
        }
        final int asks = asksMb(machine, container);
        if (asks > container.memoryMb()) {
            all.set(all.indexOf(container), container.stopped(now, Container.KILLED));
            save(machine, settings, all);
            return new Result(false, KILLED.with(name, asks, container.memoryMb()), container.id());
        }
        int held = 0;
        for (final Container other : all) {
            held += heldMb(machine, other);
        }
        final int free = MachineMemory.totalMb(machine) - SYSTEM_KEEPS_MB - ENGINE_MB - held;
        if (asks > free) {
            return fail(NO_MEMORY.with(name, asks, Math.max(0, free)));
        }
        final HarborPrograms.Started started = container.own() ? HarborPrograms.start(machine, container)
                : new HarborPrograms.Started(0, Text.EMPTY);
        final boolean up = !container.own() || started.pid() > 0;
        all.set(all.indexOf(container), up ? container.started(now, started.pid())
                : container.stopped(now, NOT_STARTED));
        save(machine, settings, all);
        return up ? new Result(true, STARTED.with(name, container.id(), container.memoryMb()), container.id())
                : fail(started.why());
    }

    /** Stops the container {@code name} at {@code now}, which gives back what it held. */
    public static Result stop(final IOsHost machine, final String name, final long now) {
        settle(machine, now);
        final ComputerSettings settings = settings(machine);
        final List<Container> all = containers(machine);
        final Container container = find(all, name);
        if (settings == null || container == null) {
            return fail(NO_SUCH.with(name));
        }
        if (!container.running()) {
            return fail(NOT_RUNNING.with(name));
        }
        if (container.own()) {
            HarborPrograms.stop(machine, container);
        }
        all.set(all.indexOf(container), container.stopped(now, 0));
        save(machine, settings, all);
        return new Result(true, STOPPED.with(name), container.id());
    }

    /** Removes the stopped container {@code name}, with the files it kept. */
    public static Result remove(final IOsHost machine, final String name, final long now) {
        settle(machine, now);
        final ComputerSettings settings = settings(machine);
        final List<Container> all = containers(machine);
        final Container container = find(all, name);
        if (settings == null || container == null) {
            return fail(NO_SUCH.with(name));
        }
        if (container.running()) {
            return fail(RUNNING_RM.with(name));
        }
        if (container.own()) {
            HarborPrograms.discard(machine, container);
        }
        all.remove(container);
        save(machine, settings, all);
        return new Result(true, STOPPED.with(name), container.id());
    }

    /** Stops every container, as the machine starting again does: the programs in them went down with it. */
    public static void stopAll(final IOsHost machine, final long now) {
        final ComputerSettings settings = settings(machine);
        final List<Container> all = containers(machine);
        boolean any = false;
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).running()) {
                all.set(i, all.get(i).stopped(now, 0));
                any = true;
            }
        }
        if (any && settings != null) {
            save(machine, settings, all);
        }
    }

    /** Stops, at {@code now}, each container of a player's own image whose program ended, with the code it gave. */
    public static void settle(final IOsHost machine, final long now) {
        final ComputerSettings settings = settings(machine);
        final List<Container> all = containers(machine);
        boolean any = false;
        for (int i = 0; i < all.size(); i++) {
            final Container one = all.get(i);
            final Optional<Integer> ended = one.running() && one.own() ? HarborPrograms.ended(machine, one)
                    : Optional.empty();
            if (ended.isPresent()) {
                all.set(i, one.stopped(now, ended.get()));
                any = true;
            }
        }
        if (any && settings != null) {
            save(machine, settings, all);
        }
    }

    /** The container named {@code name} among {@code all}, or null. */
    @Nullable
    public static Container find(final List<Container> all, final String name) {
        for (final Container container : all) {
            if (container.name().equals(name) || container.id().equals(name)) {
                return container;
            }
        }
        return null;
    }

    /* The memory a container's program asks as it starts. */
    private static int asksMb(final IOsHost machine, final Container container) {
        return container.own() ? HarborPrograms.asksMb(machine, container)
                : HarborImages.find(container.image()).map(HarborImages.Image::useMb).orElse(64);
    }

    /* Who has the machine's port {@code port} now: another container, or a program of the machine; null for nobody. */
    @Nullable
    private static String holder(final IOsHost machine, final List<Container> all, final String port) {
        for (final Container other : all) {
            if (other.running() && port.equals(hostPort(other.ports()))) {
                return other.name();
            }
        }
        final MachinePrograms programs = machine.programs();
        for (final MachinePrograms.OpenPort open : programs == null ? List.<MachinePrograms.OpenPort>of()
                : programs.openPorts()) {
            if (!open.datagrams() && port.equals(String.valueOf(open.port()))) {
                return open.name();
            }
        }
        return null;
    }

    /* The name a container of {@code image} is given with none asked for: the image's, and the first number free. */
    private static String freeName(final List<Container> all, final String image) {
        int number = 1;
        while (find(all, image + "-" + number) != null) {
            number++;
        }
        return image + "-" + number;
    }

    /* A short number no other container has. */
    private static String freeId(final List<Container> all, final String name) {
        int number = all.size() + 1;
        while (find(all, Container.idFor(name, number)) != null) {
            number++;
        }
        return Container.idFor(name, number);
    }

    private static String hostPort(final String ports) {
        final int colon = ports.indexOf(':');
        return colon > 0 ? ports.substring(0, colon) : "";
    }

    private static void save(final IOsHost machine, final ComputerSettings settings, final List<Container> all) {
        final List<String> lines = new ArrayList<>(all.size());
        for (final Container container : all) {
            lines.add(container.serialised());
        }
        settings.setLines(KEY, lines);
        machine.setChanged();
    }

    @Nullable
    private static ComputerSettings settings(final IOsHost machine) {
        final ComputerConsoleState console = machine.console();
        return console == null ? null : console.settings();
    }

    private static Result fail(final Text message) {
        return new Result(false, message, "");
    }

    /** What became of a command: whether it was done, what to say, and the container's number. */
    public record Result(boolean ok, Text message, String id) {
    }
}
