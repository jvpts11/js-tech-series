/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.vm.program.IProgramParent;
import dev.jstech.computers.vm.program.ProgramPriority;
import dev.jstech.core.text.Text;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * The one place a program is started from a file, whoever asks: the prompt, a program starting another, a program on
 * another machine, a ComputerCraft computer through a Gateway, or the desktop.
 *
 * <p>Every one of them goes the same way. Something installed has to run a file of that kind, the file has to be read,
 * the memory asked for is kept between the default and the most a program may have, and it has to fit in what the
 * machine has free. What comes back is the program's number or the reason it did not start, and each caller says it
 * in its own words.
 */
public final class ProgramLauncher {

    /** Why a program did not start. */
    public enum Refusal {
        /** Nothing installed runs a file of that kind; the file was not read. */
        NO_RUNNER,
        /** The file could not be read; the reader said why. */
        UNREADABLE,
        /** The memory it needs does not fit in what the machine has free. */
        NO_MEMORY,
        /** The language would not start what the file holds; it said why. */
        NOT_STARTED
    }

    /**
     * What came of a start: the number the program runs under and the name it is listed by, or why it did not start,
     * with what that needs to be told (the reader's or the language's message, the memory asked for and the memory
     * free).
     *
     * @param said what the start said, for whoever shows it to a player in that player's language
     */
    public record Launch(int id, String name, Refusal refusal, Text said, int roomMb, int freeMb) {

        /** Whether the program is running. */
        public boolean ok() {
            return this.refusal == null;
        }

        /** What the start said, in the English the machine keeps, for whatever writes it down or compares it. */
        public String message() {
            return this.said.english();
        }
    }

    private ProgramLauncher() {
    }

    /**
     * Starts the program in the file at {@code path} on {@code machine}.
     *
     * @param reader how the caller reads a file: from the machine's own disks, or from another machine's
     * @param heapMb the memory asked for, in megabytes; zero or less takes the default
     */
    public static <M extends BlockEntity & IOsHost> Launch launch(final M machine, final String path,
                                                                  final Function<String, ICliComputer.FsResult> reader,
                                                                  final List<String> args, final IProgramParent parent,
                                                                  final ProgramPriority priority, final int heapMb) {
        return launch(machine, machine, path, reader, args, parent, priority, heapMb);
    }

    /**
     * The same, for a caller that holds the machine as its block and as its system apart: the same machine either way.
     * A server in a rack is reached through its rack, which answers for whichever server is being addressed.
     */
    static Launch launch(final BlockEntity block, final IOsHost machine, final String path,
                         final Function<String, ICliComputer.FsResult> reader, final List<String> args,
                         final IProgramParent parent, final ProgramPriority priority, final int heapMb) {
        final int slash = Math.max(path.lastIndexOf('\\'), path.lastIndexOf('/'));
        final String name = slash < 0 ? path : path.substring(slash + 1);
        // The name's own extension: a dot in the path before it, as in ./bin/Debug/Agent, is none of the file's.
        final int dot = name.lastIndexOf('.');
        final String extension = dot < 0 ? "" : name.substring(dot + 1).toLowerCase(Locale.ROOT);
        // A built program (an .exe, an .app, a Unix's bare name) runs when what it holds is a listing.
        final boolean mayBeBuilt = MachineListing.mayBeBuilt(extension);
        if (!MachinePrograms.runs(extension) && !mayBeBuilt) {
            return new Launch(0, name, Refusal.NO_RUNNER, MachinePrograms.NOTHING_RUNS.with(name, extension), 0, 0);
        }
        final ICliComputer.FsResult file = reader.apply(path);
        if (!file.ok()) {
            return new Launch(0, name, Refusal.UNREADABLE, file.message(), 0, 0);
        }
        if (!MachinePrograms.runs(extension) && !MachineListing.isListing(file.message().english())) {
            return new Launch(0, name, Refusal.NO_RUNNER, MachinePrograms.NOTHING_RUNS.with(name, extension), 0, 0);
        }
        // A built program run by its name takes what the .config beside it asks for, unless its caller says.
        final ICliComputer.FsResult config = heapMb > 0 || !mayBeBuilt ? null
                : reader.apply(path + MachineListing.CONFIG);
        final int asked = heapMb > 0 ? heapMb
                : config != null && config.ok() ? MachineListing.heapIn(config.message().english()) : 0;
        final int room = asked <= 0 ? MachinePrograms.defaultHeapMb(machine.displayEra())
                : Math.min(asked, MachinePrograms.MAX_HEAP_MB);
        /*
         * A system that goes down rather than refuse a program does so here, and a Unix kernel ends what holds the most
         * until the program fits; the earliest systems refuse it.
         */
        final MachinePrograms programs = machine.programs();
        if (programs == null) {
            return new Launch(0, name, Refusal.NO_RUNNER, MachinePrograms.NOTHING_RUNS.with(name, extension), 0, 0);
        }
        // What it holds of the machine's memory is its heap and what any process of the machine's era takes besides.
        final int holds = room + MachinePrograms.processMb(machine.displayEra());
        /*
         * A guest out of its own memory refuses the program: the kernel that would go down or end programs for it is
         * its machine's, and one guest never takes the machine and the others with it.
         */
        if (!machine.ramLedger().fits(holds)
                && (machine.guestRoot() != null || !machine.memoryShort(name, holds))) {
            return new Launch(0, name, Refusal.NO_MEMORY, Text.EMPTY, holds, machine.ramLedger().freeMb());
        }
        final MachinePrograms.Started started =
                programs.start(name, file.message().english(), room, block, args, parent, priority);
        if (!started.ok()) {
            return new Launch(0, name, Refusal.NOT_STARTED, started.said(), room, 0);
        }
        machine.setChanged();
        return new Launch(started.id(), name, null, started.said(), room, 0);
    }
}
