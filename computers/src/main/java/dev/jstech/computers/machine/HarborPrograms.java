/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.harbor.Container;
import dev.jstech.computers.os.harbor.Harbor;
import dev.jstech.computers.os.harbor.Harborfile;
import dev.jstech.computers.os.harbor.OwnImage;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.vm.program.IProgramParent;
import dev.jstech.computers.vm.program.ProgramEntry;
import dev.jstech.computers.vm.program.ProgramPriority;
import dev.jstech.core.text.Text;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.world.level.Level;

/**
 * The programs in the containers of a player's own images (computers/docs/design/virtual-machines.md): each runs as a
 * process of the machine, the container's folder its whole disk and only the ports it publishes the machine's. When
 * its program ends, the container stops with the code the program ended with, and keeps what it wrote.
 */
public final class HarborPrograms {

    /* How many of the last lines a container wrote are kept once it stopped. */
    private static final int KEPT_LINES = 60;
    /* How often a machine with containers looks for one whose program ended, in ticks. */
    private static final int LOOK_EVERY = 20;

    private HarborPrograms() {
    }

    /**
     * Gives {@code container} files of its own from {@code image}; false when the disk has no room for them.
     */
    public static boolean lay(final IOsHost machine, final Container container, final OwnImage image) {
        return HarborStore.lay(machine, image, container.id());
    }

    /** The memory the program of {@code container} asks: its heap, as its .config says, and what a process takes. */
    public static int asksMb(final IOsHost machine, final Container container) {
        final OwnImage image = HarborStore.ofContainer(machine, container.id()).orElse(null);
        if (image == null) {
            return 0;
        }
        final String program = HarborStore.rootOf(container.id()) + "/"
                + Harborfile.inside(image.workdir(), image.command().getFirst());
        final int asked = HarborStore.onFiles(machine, 0, files -> {
            final ICliComputer.FsResult config = files.readFile(program + MachineListing.CONFIG);
            return config.ok() ? MachineListing.heapIn(config.message().english()) : 0;
        });
        return (asked > 0 ? Math.min(asked, MachinePrograms.MAX_HEAP_MB)
                : MachinePrograms.defaultHeapMb(machine.displayEra()))
                + MachinePrograms.processMb(machine.displayEra());
    }

    /** Starts the program of {@code container}: the number it runs under, or why it did not start. */
    public static Started start(final IOsHost machine, final Container container) {
        final OwnImage image = HarborStore.ofContainer(machine, container.id()).orElse(null);
        final MachineServices services = machine.services();
        final MachinePrograms running = machine.programs();
        if (image == null || services == null || running == null) {
            return new Started(0, Harbor.NO_IMAGE.with(container.image()));
        }
        return machine.asItself(() -> {
            final String root = HarborStore.rootOf(container.id());
            final ProgramService programs = services.programs();
            if (programs == null) {
                return new Started(0, Harbor.NO_IMAGE.with(container.image()));
            }
            final ProgramLauncher.Launch launch = programs.start(root + "/" + Harborfile.inside(image.workdir(),
                    image.command().getFirst()), image.command().subList(1, image.command().size()),
                    IProgramParent.NONE, ProgramPriority.MEDIUM);
            if (!launch.ok()) {
                return new Started(0, launch.said().isEmpty() ? ProgramService.NO_ROOM.with(launch.name(),
                        launch.roomMb(), launch.freeMb()) : launch.said());
            }
            running.takeEnding(launch.id());
            running.box(launch.id(), new ProgramBox(root, image.workdir(), published(container.ports())));
            return new Started(launch.id(), Text.EMPTY);
        });
    }

    /** Stops the program of {@code container} with its farewell, and keeps the last it wrote. */
    public static void stop(final IOsHost machine, final Container container) {
        final MachinePrograms programs = machine.programs();
        if (programs != null && container.pid() > 0) {
            programs.stop(container.pid());
            programs.takeEnding(container.pid());
            final MachinePrograms.BoxEnding ending = programs.takeBoxEnding(container.pid());
            keep(machine, container.id(), ending == null ? List.of() : ending.written());
        }
    }

    /** What the program of {@code container} holds of the machine's memory while it runs, in megabytes. */
    public static int heldMb(final IOsHost machine, final Container container) {
        final MachinePrograms programs = machine.programs();
        final ProgramEntry<IMachineRuntime> entry = programs == null ? null : programs.byId(container.pid());
        return entry == null ? 0 : BlazarSites.memoryMb(programs, container.pid(),
                entry.heapMb() + MachinePrograms.processMb(machine.displayEra()));
    }

    /** The last {@code most} lines {@code container} wrote: its program's while it runs, those kept once stopped. */
    public static List<String> log(final IOsHost machine, final Container container, final int most) {
        final MachinePrograms programs = machine.programs();
        final List<String> lines = new ArrayList<>();
        if (container.running() && programs != null) {
            writtenBy(programs, container.pid()).forEach(line -> lines.add(line.english()));
        } else {
            lines.addAll(HarborStore.onFiles(machine, List.of(), files -> {
                final ICliComputer.FsResult read = files.readFile(HarborStore.logOf(container.id()));
                return read.ok() ? read.message().english().lines().toList() : List.of();
            }));
        }
        return lines.subList(Math.max(0, lines.size() - most), lines.size());
    }

    /** Takes away the files of {@code container}, which was removed. */
    public static void discard(final IOsHost machine, final Container container) {
        HarborStore.discard(machine, container.id());
    }

    /** Once a second, each container whose program ended stops with it; nothing on a machine that runs none. */
    public static void tick(final IOsHost machine, final Level level) {
        final MachinePrograms programs = machine.programs();
        if (programs != null && programs.boxed() && level.getGameTime() % LOOK_EVERY == 0L) {
            Harbor.settle(machine, level.getGameTime());
        }
    }

    /**
     * How the program of a running {@code container} ended, 0 for well and another code for not, with what it wrote
     * kept; none while it still runs.
     */
    public static Optional<Integer> ended(final IOsHost machine, final Container container) {
        final MachinePrograms programs = machine.programs();
        if (programs == null) {
            return Optional.empty();
        }
        final ProgramEntry<IMachineRuntime> entry = programs.byId(container.pid());
        if (entry != null && MachinePrograms.running(entry.process())) {
            return Optional.empty();
        }
        // One that fell stays listed for whoever reads it, holding its memory: the engine takes it away.
        programs.stop(container.pid(), false);
        programs.takeEnding(container.pid());
        final MachinePrograms.BoxEnding ending = programs.takeBoxEnding(container.pid());
        if (ending == null) {
            // Gone with the save it was not in: it left nothing to say of how it ended.
            return Optional.of(0);
        }
        keep(machine, container.id(), ending.written());
        return Optional.of(ending.code());
    }

    private static List<Text> writtenBy(final MachinePrograms programs, final int pid) {
        final ProgramEntry<IMachineRuntime> entry = programs.byId(pid);
        return entry == null ? List.of() : entry.process().consoleText();
    }

    private static void keep(final IOsHost machine, final String id, final List<Text> written) {
        final StringBuilder out = new StringBuilder();
        written.subList(Math.max(0, written.size() - KEPT_LINES), written.size()).forEach(line ->
                out.append(line.english()).append('\n'));
        HarborStore.onFiles(machine, false, files -> files.write(HarborStore.logOf(id), out.toString()));
    }

    private static Map<Integer, Integer> published(final String ports) {
        final int colon = ports.indexOf(':');
        return colon < 0 ? Map.of() : Map.of(Integer.parseInt(ports.substring(0, colon)),
                Integer.parseInt(ports.substring(colon + 1)));
    }

    /** What came of starting a container's program: its number, or 0 and why it did not start. */
    public record Started(int pid, Text why) {
    }
}
