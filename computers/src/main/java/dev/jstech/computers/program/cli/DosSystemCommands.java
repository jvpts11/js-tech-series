/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.internet.NetTools;
import dev.jstech.computers.operation.payload.desktop.DesktopPower;
import dev.jstech.computers.os.Branding;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.SystemProcesses;
import dev.jstech.computers.program.cli.tab.MachineNames;
import dev.jstech.computers.program.cli.tab.Offered;
import dev.jstech.computers.program.cli.tab.WordAt;
import dev.jstech.computers.program.tty.TtyScript;
import dev.jstech.computers.program.tty.TtyScriptProcess;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * What a Frames' prompt says about the system it is a prompt of: its version, what the machine is, what is running on
 * it, where a command's file is, and how to turn it off.
 *
 * <p>The words each of these prints are the system's own output, laid out in columns other programs read, so they are
 * data and read the same in every language, as the figures beside them do.
 */
final class DosSystemCommands {

    /* Frames 95's, whose prompt opens on its name and its copyright alone and says this only when asked. */
    private static final String NINETY_FIVE = "frames_95";
    private static final String NINETY_FIVE_VERSION = "4.00.950";
    private static final String MAKER = "Midsoft ";
    private static final String DOS_VERSION = " Version 1.0";

    private DosSystemCommands() {
    }

    /** The commands, in the order help lists them. */
    static List<ICliCommand> all() {
        return List.of(new Ver(), new Title(), new SystemInfo(), new Tasklist(), new Where(), new Shutdown());
    }

    /** The version of the system {@code computer} runs, or of its newest kin for one nobody gave a number. */
    private static String version(final ICliComputer.SystemInfo info) {
        final String build = NINETY_FIVE.equals(info.distroId()) ? NINETY_FIVE_VERSION
                : Branding.systemBuild(info.os());
        return build.isEmpty() ? "10.0" : build;
    }

    /** What the system calls itself where it says its version. */
    static String said(final ICliComputer.SystemInfo info) {
        final String line = NINETY_FIVE.equals(info.distroId())
                ? Branding.houseOf(info.os()).name() + " " + info.os() : Branding.systemLine(info.os());
        return line + " [Version " + version(info) + "]";
    }

    /** {@code ver}: the system's own name and version, as it says them at the head of its prompt. */
    @TextHolder
    static final class Ver implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.dos.ver.summary", "show the system's version");

        @Override public CommandScope scope() {
            return CommandScope.on(CommandScope.DOS_SYSTEMS);
        }

        @Override public String name() { return "ver"; }

        @Override public CommandGroup group() { return CommandGroup.MACHINE; }

        @Override public Text summary() { return SUMMARY.text(); }

        @Override public void run(final CliContext ctx) {
            final ICliComputer.SystemInfo info = ctx.computer().systemInfo();
            if (info == null) {
                ctx.out().error(CliTexts.NO_SYSTEM);
                return;
            }
            ctx.out().blank();
            // MC-DOS's name has no version in it: it says the one its disk tools say.
            ctx.out().line(ctx.computer().platform() == Platform.FRAMES ? said(info) : info.os() + DOS_VERSION);
        }
    }

    /**
     * {@code title}: names the window it is typed in. The window reads the name off the line itself, so the machine
     * has nothing to do but know the word; at a terminal with no window it changes nothing, as at a real one.
     */
    @TextHolder
    static final class Title implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.dos.title.summary", "name this prompt's window");
        private static final TextKey USAGE = TextKey.of("jsc.cli.dos.title.usage", "[name]");

        @Override public CommandScope scope() {
            return CommandScope.on(Platform.FRAMES);
        }

        @Override public String name() { return "title"; }

        @Override public CommandGroup group() { return CommandGroup.MACHINE; }

        @Override public Text summary() { return SUMMARY.text(); }

        @Override public Text usage() { return USAGE.text(); }

        @Override public void run(final CliContext ctx) {
            // The window has taken the name off the line already.
        }
    }

    /** {@code systeminfo}: the machine and its system, one figure to a line, from Frames XP on. */
    @TextHolder
    static final class SystemInfo implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.dos.systeminfo.summary",
                "show what this machine and its system are");
        /* Where the figures begin, past the longest of the names in front of them. */
        private static final int FIGURES_AT = 27;

        @Override public CommandScope scope() {
            return CommandScope.on(Platform.FRAMES).fromEdition(2);
        }

        @Override public String name() { return "systeminfo"; }

        @Override public CommandGroup group() { return CommandGroup.MACHINE; }

        @Override public Text summary() { return SUMMARY.text(); }

        @Override public void run(final CliContext ctx) {
            final ICliComputer computer = ctx.computer();
            final ICliComputer.SystemInfo info = computer.systemInfo();
            if (info == null) {
                ctx.out().error(CliTexts.NO_SYSTEM);
                return;
            }
            final ICliComputer.MemoryUse memory = computer.memory();
            ctx.out().blank();
            row(ctx, "Host Name", info.hostname().toUpperCase(Locale.ROOT));
            row(ctx, "OS Name", MAKER + info.os());
            row(ctx, "OS Version", version(info) + " N/A Build " + version(info).replaceFirst("^\\d+\\.\\d+\\.", ""));
            row(ctx, "OS Manufacturer", MAKER + "Corporation");
            row(ctx, "System Type", type(computer));
            row(ctx, "Processor(s)", "1 Processor(s) Installed.");
            ctx.out().line(" ".repeat(FIGURES_AT) + "[01]: " + DosNames.processor(computer) + " ~" + info.cpu());
            row(ctx, "Total Physical Memory", CliText.group(memory.totalMb()) + " MB");
            row(ctx, "Available Physical Memory", CliText.group(Math.max(0, memory.totalMb() - memory.usedMb()))
                    + " MB");
            final ICliComputer.SwapUse swap = computer.swap();
            if (swap.sizeMb() > 0) {
                row(ctx, "Page File: Max Size", CliText.group(swap.sizeMb()) + " MB");
                row(ctx, "Page File: In Use", CliText.group(swap.usedMb()) + " MB");
            }
            row(ctx, "Domain", NetTools.self(computer.hostBlock()).map(NetTools.Self::zone).filter(
                    zone -> !zone.isEmpty()).orElse("WORKGROUP"));
        }

        private static void row(final CliContext ctx, final String name, final String figure) {
            ctx.out().line(CliText.pad(name + ":", FIGURES_AT) + figure);
        }

        private static String type(final ICliComputer computer) {
            final String processor = DosNames.processor(computer);
            return switch (processor) {
                case "AMD64" -> "x64-based PC";
                case "x86" -> "X86-based PC";
                case "IA64" -> "Itanium-based System";
                default -> processor + "-based PC";
            };
        }
    }

    /** {@code tasklist}: what the machine is running, each task on a line of its own with its number and its memory. */
    @TextHolder
    static final class Tasklist implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.dos.tasklist.summary",
                "list the tasks this computer is running");
        private static final TextKey USAGE = TextKey.of("jsc.cli.dos.tasklist.usage",
                "[/FI \"IMAGENAME eq <name>\"] [/NH]");
        private static final TextKey ABOUT = TextKey.of("jsc.cli.dos.tasklist.about", "Lists what the machine is"
                + " running, with the number each answers to and the memory it holds. /FI keeps the tasks of one name,"
                + " or with \"PID eq 4\" the one of a number, and /NH leaves the heads of the columns out. Stop a task"
                + " with TASKKILL.");
        private static final TextKey NOTHING = TextKey.of("jsc.cli.dos.tasklist.nothing",
                "INFO: No tasks are running which match the specified criteria.");
        private static final TextKey BAD_FILTER = TextKey.of("jsc.cli.dos.tasklist.bad_filter",
                "ERROR: The search filter cannot be recognized.");
        /* The columns: a name of up to 25 letters, as the real one keeps, the number, and what it holds. */
        private static final int NAME_W = 25;
        private static final int LEAST_NAME_W = 12;
        private static final int PID_W = 8;
        private static final int MEMORY_W = 12;

        @Override public CommandScope scope() {
            return CommandScope.on(Platform.FRAMES).fromEdition(2);
        }

        @Override public String name() { return "tasklist"; }

        @Override public CommandGroup group() { return CommandGroup.MACHINE; }

        @Override public Text summary() { return SUMMARY.text(); }

        @Override public Text usage() { return USAGE.text(); }

        @Override public List<Text> description() { return List.of(ABOUT.text()); }

        @Override public List<String> seeAlso() { return List.of("taskkill"); }

        @Override public Offered next(final WordAt at) { return at.following("[/FI] [/NH]"); }

        @Override public void run(final CliContext ctx) {
            String filter = "";
            boolean heads = true;
            for (int i = 0; i < ctx.argCount(); i++) {
                if (ctx.arg(i).equalsIgnoreCase("/nh")) {
                    heads = false;
                } else if (ctx.arg(i).equalsIgnoreCase("/fi")) {
                    filter = ctx.arg(++i);
                }
            }
            final String[] asked = filter.isBlank() ? new String[0] : filter.strip().split("\\s+", 3);
            if (asked.length != 0 && (asked.length != 3 || !asked[1].equalsIgnoreCase("eq")
                    || !asked[0].equalsIgnoreCase("imagename") && !asked[0].equalsIgnoreCase("pid"))) {
                ctx.out().error(BAD_FILTER);
                return;
            }
            final List<ICliComputer.SigmaProcess> running = new ArrayList<>(ctx.computer().systemProcesses());
            running.addAll(ctx.computer().sigmaProcesses());
            running.removeIf(one -> asked.length != 0 && !(asked[0].equalsIgnoreCase("pid")
                    ? String.valueOf(one.id()).equals(asked[2]) : image(one).equalsIgnoreCase(asked[2])));
            if (running.isEmpty()) {
                ctx.out().line(NOTHING);
                return;
            }
            // A narrow window takes its room from the names, each cut a letter short of the next column.
            final int nameW = Math.clamp(ctx.out().width() - PID_W - MEMORY_W - 2L, LEAST_NAME_W, NAME_W);
            if (heads) {
                ctx.out().blank();
                ctx.out().header(columns("Image Name", "PID", "Mem Usage", nameW));
                ctx.out().header("=".repeat(nameW) + " " + "=".repeat(PID_W) + " " + "=".repeat(MEMORY_W));
            }
            for (final ICliComputer.SigmaProcess one : running) {
                ctx.out().line(columns(image(one), String.valueOf(one.id()),
                        CliText.group(Math.max(0L, one.heldBytes() / 1024L)) + " K", nameW));
            }
        }

        private static String columns(final String name, final String pid, final String memory, final int nameW) {
            final String shown = name.length() > nameW ? name.substring(0, nameW) : name;
            return shown + " ".repeat(nameW - shown.length() + 1) + CliText.padLeft(pid, PID_W) + " "
                    + CliText.padLeft(memory, MEMORY_W);
        }

        /*
         * The file a task was started from, by its own name, which is what this list has always gone by; the system's
         * own process is the kernel at work and is listed as System, no file of the kernel's.
         */
        private static String image(final ICliComputer.SigmaProcess one) {
            final boolean nameless = one.file() == null || one.file().isBlank()
                    || one.id() == SystemProcesses.firstPid(Platform.FRAMES);
            final String file = nameless ? one.name() : one.file();
            return file.substring(Math.max(file.lastIndexOf('\\'), file.lastIndexOf('/')) + 1);
        }
    }

    /** {@code where}: the whole path of the file a name runs, looked for where the prompt itself looks. */
    @TextHolder
    static final class Where implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.dos.where.summary", "show which file a name runs");
        private static final TextKey USAGE = TextKey.of("jsc.cli.dos.where.usage", "<name>");
        private static final TextKey NOT_FOUND = TextKey.of("jsc.cli.dos.where.not_found",
                "INFO: Could not find files for the given pattern(s).");
        private static final TextKey BUILT_IN = TextKey.of("jsc.cli.dos.where.built_in",
                "INFO: %s is built into the system's prompt and has no file of its own.");
        private static final List<String> RUNS = List.of("", ".exe", ".com", ".bat", ".cmd", ".ms1");
        private static final String LISTING = ".asm";
        private static final String DRIVE = "C:\\";

        @Override public CommandScope scope() {
            return CommandScope.on(Platform.FRAMES).fromEdition(2);
        }

        @Override public String name() { return "where"; }

        @Override public CommandGroup group() { return CommandGroup.MACHINE; }

        @Override public Text summary() { return SUMMARY.text(); }

        @Override public Text usage() { return USAGE.text(); }

        @Override public Offered next(final WordAt at) { return MachineNames.commands(at); }

        @Override public void run(final CliContext ctx) {
            if (!ctx.hasArgs()) {
                ctx.out().error(CliTexts.USAGE.with(name().toUpperCase(Locale.ROOT), usage()));
                return;
            }
            final ICliComputer computer = ctx.computer();
            final String wanted = ctx.arg(0);
            final ICliCommand command = ctx.shell().find(wanted, computer);
            final boolean known = command != null && command.available(computer);
            // A program's command shows the program's own file; one that brings several names keeps them beside it.
            final String packaged = known && command.scope().fromAPackage()
                    ? command.scope().packageId().substring(command.scope().packageId().indexOf(':') + 1) : "";
            final Set<String> found = new LinkedHashSet<>();
            for (final String folder : folders(computer)) {
                final ICliComputer.FsResult listed = computer.listDisk(folder);
                if (!listed.ok()) {
                    continue;
                }
                for (final ICliComputer.FsEntry entry : listed.entries()) {
                    if (entry.isDir()) {
                        continue;
                    }
                    if (runs(entry.name(), wanted) || listingOf(folder, entry.name(), wanted)) {
                        found.add(inside(folder, entry.name()));
                    } else if (!packaged.isEmpty() && entry.name().equalsIgnoreCase(packaged + ".exe")) {
                        found.add(inside(folder, wanted.toLowerCase(Locale.ROOT) + ".exe"));
                    }
                }
            }
            if (!found.isEmpty()) {
                found.forEach(ctx.out()::line);
            } else if (known) {
                ctx.out().line(BUILT_IN.with(command.name()));
            } else {
                ctx.out().error(NOT_FOUND);
            }
        }

        /* Where a name is looked for: here, on the PATH, with the system, and in each program's own folder. */
        private static List<String> folders(final ICliComputer computer) {
            final List<String> out = new ArrayList<>();
            out.add(computer.currentLocation().dosPath());
            out.addAll(ByNameProgram.pathDirectories(computer));
            out.add(DRIVE + "Frames");
            out.add(DRIVE + "Frames\\System");
            for (final String programs : List.of(DRIVE + "Program Files", DRIVE + "Program Files (x86)")) {
                final ICliComputer.FsResult listed = computer.listDisk(programs);
                if (listed.ok()) {
                    listed.entries().stream().filter(ICliComputer.FsEntry::isDir)
                            .forEach(folder -> out.add(inside(programs, folder.name())));
                }
            }
            return out;
        }

        /* A package's program keeps its listing in the folder that goes by its name, whatever the listing is called. */
        private static boolean listingOf(final String folder, final String file, final String wanted) {
            return folder.substring(folder.lastIndexOf('\\') + 1).equalsIgnoreCase(wanted)
                    && file.toLowerCase(Locale.ROOT).endsWith(LISTING);
        }

        private static boolean runs(final String file, final String wanted) {
            return RUNS.stream().anyMatch(ending -> file.equalsIgnoreCase(wanted + ending));
        }

        private static String inside(final String folder, final String name) {
            return folder.endsWith("\\") ? folder + name : folder + "\\" + name;
        }
    }

    /** {@code shutdown}: turns the machine off or starts it again, at once or after so many seconds. */
    @TextHolder
    static final class Shutdown implements ICliCommand {

        private static final TextKey SUMMARY = TextKey.of("jsc.cli.dos.shutdown.summary",
                "turn this computer off, or start it again");
        private static final TextKey USAGE = TextKey.of("jsc.cli.dos.shutdown.usage", "/s | /r | /a [/t <seconds>]");
        private static final TextKey ABOUT = TextKey.of("jsc.cli.dos.shutdown.about",
                "Shuts the system down as its Start menu does: /s turns the computer off and /r starts it again. /t"
                        + " waits that many seconds first, counting them at this prompt, and Ctrl+C there calls it"
                        + " off.");
        private static final TextKey OFF = TextKey.of("jsc.cli.dos.shutdown.option.off", "turn the computer off");
        private static final TextKey AGAIN = TextKey.of("jsc.cli.dos.shutdown.option.again", "start it again");
        private static final TextKey SECONDS = TextKey.of("jsc.cli.dos.shutdown.option.seconds",
                "wait that many seconds first, up to 600");
        private static final TextKey ABORT = TextKey.of("jsc.cli.dos.shutdown.option.abort",
                "call off a shutdown that is waiting");
        private static final TextKey GOES_OFF = TextKey.of("jsc.cli.dos.shutdown.goes_off",
                "Frames will shut down in %s s. Press Ctrl+C to stop it.");
        private static final TextKey GOES_AGAIN = TextKey.of("jsc.cli.dos.shutdown.goes_again",
                "Frames will restart in %s s. Press Ctrl+C to stop it.");
        private static final TextKey NONE_WAITING = TextKey.of("jsc.cli.dos.shutdown.none_waiting",
                "Unable to abort the system shutdown because no shutdown was in progress.(1116)");
        private static final TextKey NO_MACHINE = TextKey.of("jsc.cli.dos.shutdown.no_machine",
                "There is no machine here to shut down.");
        private static final int TICKS_A_SECOND = 20;
        private static final int MOST_SECONDS = 600;

        @Override public CommandScope scope() {
            return CommandScope.on(Platform.FRAMES).fromEdition(2);
        }

        @Override public String name() { return "shutdown"; }

        @Override public CommandGroup group() { return CommandGroup.MACHINE; }

        @Override public Text summary() { return SUMMARY.text(); }

        @Override public Text usage() { return USAGE.text(); }

        @Override public List<Text> description() { return List.of(ABOUT.text()); }

        @Override public List<Option> options() {
            return List.of(new Option("/s", OFF), new Option("/r", AGAIN), new Option("/t <seconds>", SECONDS),
                    new Option("/a", ABORT));
        }

        @Override public List<String> seeAlso() { return List.of("reboot"); }

        @Override public void run(final CliContext ctx) {
            boolean off = false;
            boolean again = false;
            boolean abort = false;
            int seconds = 0;
            for (int i = 0; i < ctx.argCount(); i++) {
                final String word = ctx.arg(i).replace('-', '/').toLowerCase(Locale.ROOT);
                switch (word) {
                    case "/s", "/p" -> off = true;
                    case "/r", "/g" -> again = true;
                    case "/a" -> abort = true;
                    case "/f" -> { }
                    case "/t" -> seconds = MachineFacts.whole(ctx.arg(++i));
                    default -> seconds = -1;
                }
            }
            if (abort) {
                // One that is waiting holds the prompt it was typed at, so wherever this is typed none is.
                ctx.out().error(NONE_WAITING);
                return;
            }
            if (off == again || seconds < 0 || seconds > MOST_SECONDS) {
                ctx.out().error(CliTexts.USAGE.with(name(), usage()));
                return;
            }
            if (!(ctx.computer().hostBlock() instanceof IOsHost machine)) {
                ctx.out().error(NO_MACHINE);
                return;
            }
            if (again && seconds == 0) {
                ctx.computer().requestReboot();
                return;
            }
            final boolean restarts = again;
            final TtyScript.Builder script = TtyScript.script();
            if (seconds > 0) {
                final int total = seconds;
                script.redraw(total * TICKS_A_SECOND, progress -> CliLine.plain((restarts ? GOES_AGAIN : GOES_OFF)
                        .with(Math.max(0, (int) Math.ceil(total * (1.0 - progress))))));
            }
            // On the machine's own tick, once the prompt's answer is out: the machine goes down after it, not under it.
            script.pause(1).effect(() -> DesktopPower.down(machine, restarts));
            ctx.out().start(new TtyScriptProcess(script.done()));
        }
    }
}
