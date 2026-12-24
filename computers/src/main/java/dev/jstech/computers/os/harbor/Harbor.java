/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.harbor;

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
 * asks more than its limit is stopped by the system at once, as a real one is.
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

    private static final int MOST = 32;
    /* What the machine keeps for its own system before any container is given memory. */
    private static final int SYSTEM_KEEPS_MB = 512;

    private static final TextKey NO_MACHINE = TextKey.of("jsc.harbor.no_machine", "No machine to run containers on.");
    private static final TextKey BAD_NAME = TextKey.of("jsc.harbor.bad_name",
            "Invalid container name \"%s\": use lower case letters, digits, dots and dashes.");
    private static final TextKey BAD_PORTS = TextKey.of("jsc.harbor.bad_ports",
            "Invalid port publishing \"%s\": write it as host:container, 8080:80.");
    private static final TextKey NO_IMAGE = TextKey.of("jsc.harbor.no_image",
            "Unable to find image '%s' on the network registry.");
    private static final TextKey EXISTS = TextKey.of("jsc.harbor.exists",
            "The container name \"%s\" is already in use.");
    private static final TextKey TOO_MANY = TextKey.of("jsc.harbor.too_many",
            "This machine keeps at most %s containers.");
    private static final TextKey PORT_TAKEN = TextKey.of("jsc.harbor.port_taken",
            "Port %s is already allocated to %s.");
    private static final TextKey NO_MEMORY = TextKey.of("jsc.harbor.no_memory",
            "Not enough memory: %s asks %s MB and %s MB are free for containers.");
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
    public static int heldMb(final Container container) {
        if (!container.running()) {
            return 0;
        }
        final int uses = HarborImages.find(container.image()).map(HarborImages.Image::useMb).orElse(64);
        return Math.min(uses, container.memoryMb());
    }

    /** Makes a container named {@code name} of {@code imageRef} and starts it at {@code now}. */
    public static Result run(final IOsHost machine, final String name, final String imageRef, final int mb,
                             final String ports, final long now) {
        final ComputerSettings settings = settings(machine);
        if (settings == null) {
            return fail(NO_MACHINE.text());
        }
        final Optional<HarborImages.Image> image = HarborImages.find(imageRef);
        if (image.isEmpty()) {
            return fail(NO_IMAGE.with(imageRef));
        }
        final List<Container> all = containers(machine);
        final String named = name.isEmpty() ? freeName(all, image.get().name()) : name;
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
        // With no limit asked for, the one given leaves the image its own memory: only a limit set by hand is too low.
        final Container made = new Container(Container.idFor(named, all.size() + 1), named, image.get().ref(),
                mb <= 0 ? Math.max(Container.DEFAULT_MB, image.get().useMb()) : mb, ports, false, now, 0);
        all.add(made);
        save(machine, settings, all);
        return start(machine, named, now);
    }

    /** Starts the container {@code name} at {@code now}, when its port is free and the machine has its memory. */
    public static Result start(final IOsHost machine, final String name, final long now) {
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
        for (final Container other : all) {
            if (other.running() && !hostPort.isEmpty() && hostPort.equals(hostPort(other.ports()))) {
                return fail(PORT_TAKEN.with(hostPort, other.name()));
            }
        }
        final HarborImages.Image image = HarborImages.find(container.image()).orElse(null);
        final int asks = image == null ? 64 : image.useMb();
        if (asks > container.memoryMb()) {
            all.set(all.indexOf(container), container.stopped(now, Container.KILLED));
            save(machine, settings, all);
            return new Result(false, KILLED.with(name, asks, container.memoryMb()), container.id());
        }
        int held = 0;
        for (final Container other : all) {
            held += heldMb(other);
        }
        final int free = MachineMemory.totalMb(machine) - SYSTEM_KEEPS_MB - ENGINE_MB - held;
        if (asks > free) {
            return fail(NO_MEMORY.with(name, asks, Math.max(0, free)));
        }
        all.set(all.indexOf(container), container.started(now));
        save(machine, settings, all);
        return new Result(true, STARTED.with(name, container.id(), container.memoryMb()), container.id());
    }

    /** Stops the container {@code name} at {@code now}, which gives back what it held. */
    public static Result stop(final IOsHost machine, final String name, final long now) {
        final ComputerSettings settings = settings(machine);
        final List<Container> all = containers(machine);
        final Container container = find(all, name);
        if (settings == null || container == null) {
            return fail(NO_SUCH.with(name));
        }
        if (!container.running()) {
            return fail(NOT_RUNNING.with(name));
        }
        all.set(all.indexOf(container), container.stopped(now, 0));
        save(machine, settings, all);
        return new Result(true, STOPPED.with(name), container.id());
    }

    /** Removes the stopped container {@code name}. */
    public static Result remove(final IOsHost machine, final String name) {
        final ComputerSettings settings = settings(machine);
        final List<Container> all = containers(machine);
        final Container container = find(all, name);
        if (settings == null || container == null) {
            return fail(NO_SUCH.with(name));
        }
        if (container.running()) {
            return fail(RUNNING_RM.with(name));
        }
        all.remove(container);
        save(machine, settings, all);
        return new Result(true, STOPPED.with(name), container.id());
    }

    /** Stops every container, as the machine starting again does. */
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

    /* The name a container of {@code image} is given with none asked for: the image's, and the first number free. */
    private static String freeName(final List<Container> all, final String image) {
        int number = 1;
        while (find(all, image + "-" + number) != null) {
            number++;
        }
        return image + "-" + number;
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
