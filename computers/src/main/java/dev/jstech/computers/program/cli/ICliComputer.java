/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.program.iql.IqlTable;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Locale;

/**
 * The view of a computer and its network that a CLI command operates on, made of one part for each thing a command
 * reaches: the machine, its drives, the network it reads, the network's work, packages, installation, settings and
 * shares, remote shells and running programs. The server backs it with the real machine and its network, while tests
 * back it with a fake, so command logic is unit-testable without a running game.
 *
 * <p>Every part answers each of its members as a computer without that part would, so a fake writes only what its
 * commands reach. Every effecting call returns an {@link OpResult} describing what happened, never throwing for an
 * ordinary failure (unknown item, no network), so commands can print a clean message.
 */
public interface ICliComputer extends ICliMachine, ICliFiles, ICliNetwork, ICliWifi, ICliModem, ICliOperations,
        ICliPackages, ICliInstallation, ICliConfig, ICliRemote, ICliProcesses, ICliSystems, ICliVirtual {

    /**
     * One server of the network: what it is called, how many items it is holding and how many it could.
     *
     * <p>{@code capacity} counts only what the network may fill, so a personal computer that published a
     * tenth of its disks contributes a tenth of them and no more.
     */
    record ServerUse(String name, long stored, long capacity) {
    }

    /**
     * One mounted drive for {@code df}: its letter, device name, capacity and free space, whether a medium is
     * present, and its file system as {@code df -T} names it ({@code ext4}, {@code vfat}), empty when none is told.
     */
    record MountInfo(char drive, String device, long capacityMbEq, long freeMbEq, boolean ready, String type,
                     long bytesPerItem) {

        private static final long WEIGHT_PER_ITEM = 1000L;
        private static final long BYTES_PER_MB = 1024L * 1024L;

        /** A drive whose file system and era are not told. */
        public MountInfo(final char drive, final String device, final long capacityMbEq, final long freeMbEq,
                         final boolean ready) {
            this(drive, device, capacityMbEq, freeMbEq, ready, "", 0L);
        }

        /**
         * The drive's size in megabytes, as its file system counts them. Its capacity is a weight, thousandths of an
         * item, and an item takes more bytes on a newer era's disk; a drive whose era is not told counts an item as a
         * megabyte.
         */
        public long capacityMb() {
            return megabytes(this.capacityMbEq);
        }

        /** What is free on it in megabytes, counted as its size is. */
        public long freeMb() {
            return megabytes(this.freeMbEq);
        }

        private long megabytes(final long weight) {
            if (weight <= 0L) {
                return 0L;
            }
            if (this.bytesPerItem <= 0L) {
                return weight / WEIGHT_PER_ITEM;
            }
            // Whole items and the thousandths left over apart, so a large disk's bytes never run past a long.
            final long bytes = weight / WEIGHT_PER_ITEM * this.bytesPerItem
                    + weight % WEIGHT_PER_ITEM * this.bytesPerItem / WEIGHT_PER_ITEM;
            return bytes / BYTES_PER_MB;
        }
    }

    /**
     * One printer the machine prints on, for {@code lpstat} and {@code PRINT}.
     *
     * @param queue    the name its queue goes by in {@code lp -d}
     * @param name     the name it was sold under
     * @param printing whether a page is coming out now
     * @param jobs     the documents in its queue, the one printing first
     */
    record PrinterInfo(String queue, String name, boolean printing, List<PrintJobInfo> jobs) {
    }

    /**
     * One document in a printer's queue.
     *
     * @param id        its request id, the queue's name and a number
     * @param user      who sent it
     * @param bytes     how big it is
     * @param submitted the world's time when it was sent
     * @param title     its title, a file's name
     */
    record PrintJobInfo(String id, String user, int bytes, long submitted, String title) {
    }

    /**
     * What became of a file sent to print.
     *
     * @param ok        whether a printer took it
     * @param requestId the request id it became, empty when it was refused
     * @param printer   the queue it went to, empty when none took it
     * @param message   why it was refused, empty when it was taken
     */
    record PrintAnswer(boolean ok, String requestId, String printer, Text message) {

        /** No printer took it, since the machine has none. */
        public static final PrintAnswer NONE = new PrintAnswer(false, "", "", Text.EMPTY);
    }

    /**
     * Everything {@code screenfetch} shows about this machine: the distribution and its id (picks the
     * ASCII logo), kernel line, host and shell, the desktop environment (or the TTY), the terminal its
     * prompt is typed at, by the name it goes by there, the hardware, disk usage, installed package count
     * and the world's uptime in ticks.
     */
    record SystemInfo(String distroId, String os, String kernel, String hostname, String shell,
                      String desktop, String terminal, String cpu, int ramMb, long diskUsedMb, long diskTotalMb,
                      int packages, long uptimeTicks) {
    }

    /**
     * One package on the shelf: its name, description, and whether this computer already has it.
     *
     * <p>{@code community} marks one a player wrote and published, as against one that came with the
     * machines. Both install the same way; a player is entitled to know which is which.
     */
    record PackageInfo(String name, String description, boolean installed, boolean community, String about) {

        public PackageInfo {
            about = about == null ? "" : about;
        }

        /** One a search finds by its name and its description alone. */
        public PackageInfo(final String name, final String description, final boolean installed,
                           final boolean community) {
            this(name, description, installed, community, "");
        }

        /** One that came with the machines. */
        public PackageInfo(final String name, final String description, final boolean installed) {
            this(name, description, installed, false, "");
        }

        /**
         * Whether a typed search term finds this package: the term, trimmed and without regard to case, is in
         * the name, the description, or what the package says it is and does ({@code about}), which a search reads
         * as a real one reads the long description it does not print. An empty term finds everything. Every
         * package manager searches this way.
         */
        public boolean matches(final String term) {
            final String needle = term == null ? "" : term.trim().toLowerCase(Locale.ROOT);
            return needle.isEmpty() || this.name.toLowerCase(Locale.ROOT).contains(needle)
                    || this.description.toLowerCase(Locale.ROOT).contains(needle)
                    || this.about.toLowerCase(Locale.ROOT).contains(needle);
        }
    }

    /**
     * One entry returned by {@link ICliFiles#listDisk}: a file or a subdirectory of the listed directory.
     *
     * @param name     the entry's leaf name (a file name with its extension, or a directory name)
     * @param ext      the file extension without the dot, or {@code ""} for a directory
     * @param weightMbEq the file's disk weight in mB-equivalents ({@code 0} for a directory)
     * @param readOnly true if the entry cannot be written or deleted via the shell
     * @param isDir    true if this entry is a subdirectory rather than a file
     * @param modified the world game time the file was last written; {@code 0} means unknown
     */
    record FsEntry(String name, String ext, long weightMbEq, boolean readOnly, boolean isDir, long modified) {}

    /**
     * The result of a filesystem operation: either a success carrying optional entries + an optional
     * text payload + the answers of the statements a file ran, or a failure carrying an error message.
     */
    final class FsResult {

        private final boolean ok;
        private final Text message;
        private final List<FsEntry> entries;
        private final List<StatementResult> answers;

        private FsResult(final boolean ok, final Text message, final List<FsEntry> entries,
                         final List<StatementResult> answers) {
            this.ok = ok;
            this.message = message;
            this.entries = entries != null ? entries : List.of();
            this.answers = List.copyOf(answers);
        }

        /** A listing result carrying one or more directory entries. */
        public static FsResult listing(final List<FsEntry> entries) {
            return new FsResult(true, Text.EMPTY, entries, List.of());
        }

        /** A text-content result (for {@code type} / {@code cat}): the file's own words, which are data. */
        public static FsResult content(final String text) {
            return new FsResult(true, Text.literal(text), null, List.of());
        }

        /** A simple confirmation message (for {@code del}). */
        public static FsResult ok(final Text message) {
            return new FsResult(true, message, null, List.of());
        }

        /** A confirmation whose words are data, the same in every language. */
        public static FsResult ok(final String message) {
            return ok(Text.literal(message));
        }

        /**
         * What the statements of a file answered, in order, at least one: it went as the last of them did, which is
         * the one refused when any was.
         */
        public static FsResult answered(final List<StatementResult> answers) {
            return new FsResult(answers.getLast().ok(), answers.getLast().said(), null, answers);
        }

        /** A standard failure with a human-readable message. */
        public static FsResult fail(final Text message) {
            return new FsResult(false, message, null, List.of());
        }

        /** A failure the machine read somewhere as English words, which travel as they are. */
        public static FsResult fail(final String message) {
            return fail(Text.literal(message));
        }

        /** Returned when no OS or system disk is present. */
        public static FsResult noOs() {
            return fail(CliTexts.NO_SYSTEM.text());
        }

        public boolean ok() { return ok; }
        public Text message() { return message; }
        public List<FsEntry> entries() { return entries; }
        /** What each statement of a file that was run answered, in order; empty for anything else. */
        public List<StatementResult> answers() { return answers; }
    }

    /** Counts that describe the network at a glance. */
    record NetSummary(boolean linked, int servers, int personalComputers, int subframes,
                      int indexedTypes, boolean mainframePresent) {
    }

    /**
     * One machine a remote shell can reach. A machine can be addressed by any of these: the host
     * name it answers to, the name its owner gave it, or the head of its node id, whichever the
     * player has in front of them.
     *
     * @param hostname the shell host name (what the remote prompt shows)
     * @param name     the player-given machine name, or {@code ""} when unnamed
     * @param nodeId   the short node identifier
     * @param os       the operating system it runs, or {@code ""} when it has none
     * @param type     the kind of machine (Mainframe, Server, Personal Computer, ...)
     * @param running  whether it is powered on right now
     * @param address  its IPv4 address on the network, or {@code ""} when it holds none
     */
    record RemoteHost(String hostname, String name, String nodeId, String os, String type,
                      boolean running, String address) {
    }

    /**
     * One folder a machine opens to the others on its network.
     *
     * @param name     what the others reach it by: {@code \\host\name}
     * @param path     where it is on that machine, as a DOS path
     * @param writable whether the others may write into it as well as read
     */
    record ShareInfo(String name, String path, boolean writable) {
    }

    /** A folder another machine on this network shares, under that machine's host name. */
    record NetworkShare(String hostname, ShareInfo share) {
    }

    /**
     * A lock taken by hand, as the lock list shows it.
     *
     * @param item     what it holds, as the player reads it
     * @param quantity how much it holds
     * @param name     its name, empty for none
     * @param owner    who took it, empty for a job
     * @param left     the time it has left, as a person says it; empty for one kept until unlocked
     * @param id       the registry id of what it holds, which tells two things of one name apart; never drawn
     */
    record LockRow(Text item, long quantity, String name, String owner, String left, String id) {
    }

    /**
     * A line in a storage listing: a name, a quantity, and an optional detail (e.g. where the item lives). The name
     * is read in the player's language where it is a thing's name, and its English is what a search and a program
     * compare against.
     *
     * <p>The id is the registry id of the thing the row is, the short id of the Operation a row of the operations
     * table is, or empty for a row that is neither; two things can share a name, and only the id says which of them a
     * picked row was.
     */
    record StoredItem(Text name, long quantity, Text detail, String id) {

        public StoredItem(final Text name, final long quantity, final Text detail) {
            this(name, quantity, detail, "");
        }

        public StoredItem(final Text name, final long quantity) {
            this(name, quantity, Text.EMPTY);
        }

        /** A row whose words are data. */
        public StoredItem(final String name, final long quantity, final String detail) {
            this(Text.literal(name), quantity, Text.literal(detail));
        }

        /** A row whose name is data, with no detail. */
        public StoredItem(final String name, final long quantity) {
            this(Text.literal(name), quantity, Text.EMPTY);
        }
    }

    /** How much of an item one server holds. */
    record Holding(String server, long quantity) {
    }

    /**
     * What a machine's memory is spent on.
     *
     * @param totalMb    the megabytes installed
     * @param usedMb     the megabytes promised to what is running, which is what says whether one more fits
     * @param heldBytes  what is really held this moment, which is what moves while a program runs
     */
    record MemoryUse(int totalMb, int usedMb, long heldBytes) {
    }

    /**
     * The swap behind a machine's memory (computers/docs/design/hardware.md).
     *
     * @param sizeMb       how big it is
     * @param usedMb       how much is in it, what was promised past the memory
     * @param areas        its swap partitions by the system's own names, on a system that keeps it on them
     * @param pageFile     the page file's name on a Frames, or empty
     * @param programs     how much of each program is in it, and how fast that leaves it running
     * @param speedPercent the share of its speed what is in it runs at, by the disk it is on
     */
    record SwapUse(int sizeMb, int usedMb, List<SwapArea> areas, String pageFile, List<SwapProgram> programs,
                   int speedPercent) {

        /** No swap at all. */
        public static final SwapUse NONE = new SwapUse(0, 0, List.of(), "", List.of(), 100);

        public SwapUse {
            areas = List.copyOf(areas);
            programs = List.copyOf(programs);
        }
    }

    /**
     * One swap partition.
     *
     * @param device its name as the system writes it ({@code /dev/sda5}, {@code /dev/ada0p3})
     * @param sizeMb its size
     * @param usedMb how much of it is in use
     */
    record SwapArea(String device, int sizeMb, int usedMb) {
    }

    /**
     * One thing running, with what it holds and how much of it is in swap.
     *
     * @param pid          its number
     * @param name         its name
     * @param mb           what it was given
     * @param heldBytes    what it holds this moment
     * @param inSwapMb     how much of it is in swap
     * @param speedPercent the share of its speed it runs at for it
     */
    record SwapProgram(int pid, String name, int mb, long heldBytes, int inSwapMb, int speedPercent) {
    }

    /**
     * One thing a name a player typed could stand for: what the machine calls it, what a person calls it, and
     * how much of it the network is holding.
     *
     * <p>A name that fits several is answered with several of these, which is what lets a command show them
     * and ask which rather than guess.
     *
     * @param id       the registry id, which is what names it again without any doubt
     * @param name     what a person calls it
     * @param quantity how much of it the network holds, which is nought for something it has none of
     */
    record ItemMatch(String id, String name, long quantity) {
    }

    /**
     * What is known about one thing the network holds: what it is called, how much there is, where it is, and
     * the recipes that make it and that it goes into.
     *
     * @param name    what a person calls it
     * @param id      the registry id
     * @param stored  how much the network holds
     * @param where   the servers holding it, with how much each holds
     * @param madeBy  one line per way of making it, as the Network Interactor words them
     * @param usedIn  one line per thing it goes into
     */
    record ItemDetail(String name, String id, long stored, List<Holding> where, List<Text> madeBy,
                      List<Text> usedIn) {

        public ItemDetail {
            where = List.copyOf(where);
            madeBy = List.copyOf(madeBy);
            usedIn = List.copyOf(usedIn);
        }
    }

    /**
     * A snapshot of one in-flight operation; {@code id} is the short id {@code cancel} takes. {@code cause} is why it
     * is held up, empty where nothing says; {@code waited} and {@code ran} its ticks so far; {@code settled} the tick
     * it settled at, -1 while it runs; {@code by} who asked for it.
     */
    record ActiveOp(String id, String type, String item, long progress, long total, String status,
                    String priority, String cause, long waited, long ran, long settled, String by) {

        /** A snapshot that says only what the list of operations shows: no cause, no times and no asker. */
        public ActiveOp(final String id, final String type, final String item, final long progress, final long total,
                        final String status, final String priority) {
            this(id, type, item, progress, total, status, priority, "", 0L, 0L, -1L, "");
        }
    }

    /**
     * One operation type's last hour on the network: how many settled, the mean ticks waited and run, the
     * share that fell short in whole percent, and what the type moved.
     */
    record OperationStat(String type, int count, int averageWait, int averageRun, int shortfallPercent, long moved) {
    }

    /** A program installed on the computer: its short command name and full id, for listing. */
    record ProgramInfo(String name, String id) {
    }

    /**
     * One program this computer is running: what it is called, how it is getting on, how much of the
     * room it was given it is holding, and the file it was started from, which says which runtime runs it.
     */
    record SigmaProcess(int id, String name, String state, long heldBytes, long heapBytes, String file) {

        public SigmaProcess(final int id, final String name, final String state, final long heldBytes,
                             final long heapBytes) {
            this(id, name, state, heldBytes, heapBytes, name);
        }
    }

    /** A service the computer hosts and its state, for the process/service manager (e.g. "running"). */
    record ServiceStatus(String name, String state) {
    }

    /**
     * The outcome of an effecting command: whether it was accepted, and a message to print, in whatever language
     * whoever reads it reads.
     */
    record OpResult(boolean ok, Text message) {

        public OpResult {
            message = message == null ? Text.EMPTY : message;
        }

        public static OpResult ok(final Text message) {
            return new OpResult(true, message);
        }

        public static OpResult ok(final TextKey message) {
            return new OpResult(true, message.text());
        }

        public static OpResult fail(final Text message) {
            return new OpResult(false, message);
        }

        public static OpResult fail(final TextKey message) {
            return new OpResult(false, message.text());
        }

        /** An outcome whose words are data, the same in every language: a name, a figure, a line of a file. */
        public static OpResult ok(final String message) {
            return ok(Text.literal(message));
        }

        /** A failure whose words are data, or English that came from somewhere that has only English. */
        public static OpResult fail(final String message) {
            return fail(Text.literal(message));
        }
    }

    /**
     * What a whole statement of the network's language answered: whether it was taken, what it says, the rows a
     * read brought back, and how long a big query holds the prompt before it answers (0 for at once), with what it
     * says while it runs. A query of the databases, whose columns are its own, answers in {@code table} instead of
     * rows of items.
     */
    record StatementResult(boolean ok, Text said, List<StoredItem> rows, IqlTable table, int waitTicks, Text running) {

        public StatementResult {
            said = said == null ? Text.EMPTY : said;
            rows = rows == null ? List.of() : List.copyOf(rows);
            table = table == null ? IqlTable.NONE : table;
            running = running == null ? Text.EMPTY : running;
            waitTicks = Math.max(0, waitTicks);
        }

        public StatementResult(final boolean ok, final Text said, final List<StoredItem> rows) {
            this(ok, said, rows, IqlTable.NONE, 0, Text.EMPTY);
        }
    }
}
