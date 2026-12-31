/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.autopilot;

import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.hardware.CpuSpec;
import dev.jstech.computers.hardware.EraStorage;
import dev.jstech.computers.machine.DriveTable;
import dev.jstech.computers.operation.payload.files.FileAccess;
import dev.jstech.computers.operation.payload.files.FilePayloads;
import dev.jstech.computers.os.DesktopEnvironmentDef;
import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.FramesTree;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.time.GameCalendar;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.regex.Pattern;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * Frames 12's Autopilot on the machine (computers/docs/design/operating-systems.md): Midsoft's small model on the
 * neural processor, answering from what the computer knows of itself and acting inside it. What changes a setting it
 * does at once; what changes the player's files it only plans, and does when asked again with the player's yes, as
 * the real one asks first. It runs on Frames 12 alone, and only on a processor whose neural processor is strong
 * enough; on a weaker one the shell runs its basic look without it.
 */
@TextHolder
public final class Autopilot {

    /** The least a processor's neural processor gives, in INT8 TOPS, for Autopilot to run on it. */
    public static final int LEAST_TOPS = 40;

    private static final ResourceLocation FRAMES_12 = ResourceLocation.fromNamespaceAndPath("jsc", "frames_12");
    private static final String SCREENSHOT = "screenshot";
    private static final String DEFAULT_FOLDER = "Screenshots";
    /* The person's folders a request may name first, each the edition's own place for it. */
    private static final Map<String, Function<FramesTree, String>> FOLDERS = Map.of(
            "pictures", FramesTree::pictures, "my pictures", FramesTree::pictures,
            "documents", FramesTree::documents, "my documents", FramesTree::documents,
            "desktop", FramesTree::desktop, "downloads", FramesTree::downloads);

    /* What is said around a program's name: "the calculator", "the calculator app.". */
    private static final Pattern SAID_AROUND = Pattern.compile("^the\\s+|(\\s+(app|program))?\\.?$");

    /* The disk itself, however it is said; a place that begins on it; and what is said after a folder's name. */
    private static final Pattern ROOT = Pattern.compile("^(?:c:?/?|(?:the\\s+)?(?:c:?\\s+)?(?:drive|disk))$",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern ROOTED = Pattern.compile("^c:/+", Pattern.CASE_INSENSITIVE);
    private static final Pattern SAID_OF_FOLDER = Pattern.compile("\\s+(?:folder|directory)$",
            Pattern.CASE_INSENSITIVE);
    private static final Pattern NOT_IN_A_NAME = Pattern.compile("[\\\\/:*?\"<>|]");
    private static final String NEW_FOLDER = "New folder";

    private static final TextKey MADE_FOLDER = TextKey.of("jsc.autopilot.made_folder", "Made a folder called %s.");
    private static final TextKey FOLDER_THERE = TextKey.of("jsc.autopilot.folder_there",
            "There is a folder called %s there already.");
    private static final TextKey NOT_A_NAME = TextKey.of("jsc.autopilot.not_a_name",
            "I can't make a folder called %s there.");
    private static final TextKey NOT_HERE = TextKey.of("jsc.autopilot.not_here",
            "Autopilot is Frames 12's, and needs a neural processor of %s TOPS or more; this PC's gives %s.");
    private static final TextKey DARK_ON = TextKey.of("jsc.autopilot.dark_on", "Dark mode is on.");
    private static final TextKey DARK_OFF = TextKey.of("jsc.autopilot.dark_off", "Dark mode is off.");
    private static final TextKey DARK_DONE = TextKey.of("jsc.autopilot.dark_done", "Settings > Personalize > Dark");
    private static final TextKey LIGHT_DONE = TextKey.of("jsc.autopilot.light_done",
            "Settings > Personalize > Light");
    private static final TextKey FOUND_SHOTS = TextKey.of("jsc.autopilot.found_shots",
            "I found %s screenshots, in Downloads and on the Desktop. I would put them here:");
    private static final TextKey NO_SHOTS = TextKey.of("jsc.autopilot.no_shots",
            "I found no screenshots in Downloads or on the Desktop.");
    private static final TextKey MOVED = TextKey.of("jsc.autopilot.moved", "Moved %s files to %s.");
    private static final TextKey SPACE = TextKey.of("jsc.autopilot.space", "%s is free on the system disk.");
    private static final TextKey ABOUT = TextKey.of("jsc.autopilot.about",
            "This PC has %s with %s cores, %s of memory, and a neural processor of %s TOPS.");
    private static final TextKey OPENING = TextKey.of("jsc.autopilot.opening", "Opening %s.");
    private static final TextKey NO_PROGRAM = TextKey.of("jsc.autopilot.no_program",
            "I can't find a program called %s.");
    private static final TextKey NOT_INSTALLED = TextKey.of("jsc.autopilot.not_installed",
            "%s isn't installed on this PC.");
    private static final TextKey ALREADY_HERE = TextKey.of("jsc.autopilot.already_here",
            "%s is on this PC already.");
    private static final TextKey WOULD_INSTALL = TextKey.of("jsc.autopilot.would_install",
            "I would install this from the network's mirror:");
    private static final TextKey TIME = TextKey.of("jsc.autopilot.time", "It is %s, day %s of this world.");
    private static final TextKey NO_FILE = TextKey.of("jsc.autopilot.no_file", "I can't find %s on this PC.");
    private static final TextKey HELP = TextKey.of("jsc.autopilot.help", "I can turn dark mode on or off, make a"
            + " folder, put your screenshots in one, open or install a program, tell you what a file is, and tell you"
            + " the time and about this PC and its disk.");

    private Autopilot() {
    }

    /**
     * What Autopilot answered: its words, what it did or would do a row each, whether one of those rows waits for the
     * player's yes, and a program it opens, empty for none.
     */
    public record Reply(List<Text> said, List<Row> plan, boolean asks, String open) {

        public Reply {
            said = List.copyOf(said);
            plan = List.copyOf(plan);
        }
    }

    /**
     * One row of what it did or would do.
     *
     * @param text  where: the setting it changed, the folder it puts files in
     * @param count how many files go there, or nought for a row that is about none
     * @param done  whether it is done, rather than waiting for the player's yes
     */
    public record Row(Text text, int count, boolean done) {
    }

    /** What it says as it opens the program of that name. */
    public static Text opening(final String program) {
        return OPENING.with(program);
    }

    /**
     * Whether Autopilot runs on that machine: Frames 12, on a processor with a neural processor strong enough, where
     * nobody switched it off in the settings.
     */
    public static boolean runsOn(final IOsHost machine) {
        return FRAMES_12.equals(machine.installedDesktopId()) && tops(machine) >= LEAST_TOPS
                && (machine.console() == null || machine.console().settings().autopilot());
    }

    /** The INT8 TOPS of the machine's neural processor, which its processor carries; nothing without one. */
    public static int tops(final IOsHost machine) {
        final ComputerBuild build = machine.currentBuild();
        return build == null || build.cpus().isEmpty() ? 0 : build.cpus().getFirst().npuTops();
    }

    /**
     * Answers a request on that machine, doing at once what changes only a setting and, with {@code confirmed},
     * what changes files too.
     */
    public static Reply ask(final IOsHost machine, final IComputerTerminalHost terminal, final ServerLevel level,
                            final String request, final boolean confirmed) {
        if (!runsOn(machine)) {
            return new Reply(List.of(NOT_HERE.with(LEAST_TOPS, tops(machine))), List.of(), false, "");
        }
        final List<Text> said = new ArrayList<>();
        final List<Row> plan = new ArrayList<>();
        boolean asks = false;
        String open = "";
        for (final AutopilotIntents.Intent intent : AutopilotIntents.parse(request)) {
            switch (intent.kind()) {
                case DARK_ON, DARK_OFF -> {
                    final boolean dark = intent.kind() == AutopilotIntents.Kind.DARK_ON;
                    new ServerCliComputer(terminal, level).setConfig("darkmode", dark ? "on" : "off");
                    said.add((dark ? DARK_ON : DARK_OFF).text());
                    plan.add(new Row((dark ? DARK_DONE : LIGHT_DONE).text(), 0, true));
                }
                case MOVE_SCREENSHOTS -> asks |= screenshots(machine, intent.argument(), confirmed, said, plan);
                case MAKE_FOLDER -> folder(machine, intent.argument(), said, plan);
                case FREE_SPACE -> said.add(SPACE.with(freeSpace(machine)));
                case ABOUT_PC -> said.add(about(machine));
                case ABOUT_FILE -> said.add(file(machine, level, intent.argument()));
                case OPEN -> {
                    final ProgramSpec program = programNamed(machine, intent.argument());
                    if (program == null) {
                        said.add(NO_PROGRAM.with(intent.argument()));
                    } else if (!opensHere(machine, program)) {
                        said.add(NOT_INSTALLED.with(program.displayName()));
                    } else {
                        said.add(OPENING.with(program.displayName()));
                        open = program.id().toString();
                    }
                }
                case INSTALL -> asks |= install(machine, terminal, level, intent.argument(), confirmed, said, plan);
                case TIME -> {
                    final long time = level.getDayTime();
                    said.add(TIME.with(String.format(Locale.ROOT, "%02d:%02d", GameCalendar.hourOf(time),
                            GameCalendar.minuteOf(time)), GameCalendar.day(time)));
                }
                case HELP -> said.add(HELP.text());
            }
        }
        return new Reply(said, plan, asks, open);
    }

    /*
     * A program installed as pckmgr installs it, from the network's mirror: planned first, and begun only once the
     * player says yes, since it takes room on the disk and time. Answers whether the plan waits for the yes.
     */
    private static boolean install(final IOsHost machine, final IComputerTerminalHost terminal,
                                   final ServerLevel level, final String asked, final boolean confirmed,
                                   final List<Text> said, final List<Row> plan) {
        final ProgramSpec program = programNamed(machine, asked);
        if (program == null) {
            said.add(NO_PROGRAM.with(asked));
            return false;
        }
        if (opensHere(machine, program)) {
            said.add(ALREADY_HERE.with(program.displayName()));
            return false;
        }
        if (!confirmed) {
            said.add(WOULD_INSTALL.text());
            plan.add(new Row(Text.literal(program.displayName()), 0, false));
            return true;
        }
        final ICliComputer.OpResult begun = new ServerCliComputer(terminal, level)
                .packageInstall(program.commandName(), false).said();
        said.add(begun.message());
        if (begun.ok()) {
            plan.add(new Row(Text.literal(program.displayName()), 0, true));
        }
        return false;
    }

    /*
     * A folder made where it was asked for, on the Desktop when no place was said, and called what it was, New folder
     * when it was called nothing. It touches no file there is, so it is made at once.
     */
    private static void folder(final IOsHost machine, final String asked, final List<Text> said,
                               final List<Row> plan) {
        final int slash = asked.lastIndexOf('/');
        final String place = asked.substring(0, Math.max(0, slash)).trim();
        final String name = asked.substring(slash + 1).isBlank() ? NEW_FOLDER : asked.substring(slash + 1).trim();
        final ItemStack disk = machine.systemDisk();
        final FramesTree tree = FramesTree.of(machine.installedOs());
        if (disk == null || disk.isEmpty() || NOT_IN_A_NAME.matcher(name).find()) {
            said.add(NOT_A_NAME.with(name));
            return;
        }
        final String within = place.isEmpty() ? tree.desktop() : ROOT.matcher(place).matches() ? ""
                : ROOTED.matcher(place).find() ? ROOTED.matcher(place).replaceFirst("")
                : folderSaid(tree, disk, SAID_OF_FOLDER.matcher(place).replaceAll(""));
        final String path = within.isEmpty() ? name : within + "/" + name;
        if (DiskFilesystem.isFolder(disk, path)) {
            said.add(FOLDER_THERE.with(name));
            return;
        }
        if (!DiskFilesystem.mkdirs(disk, path, FilesystemKind.HIERARCHICAL)) {
            said.add(NOT_A_NAME.with(name));
            return;
        }
        machine.setChanged();
        said.add(MADE_FOLDER.with(name));
        plan.add(new Row(Text.literal("C:\\" + path.replace('/', '\\')), 0, true));
    }

    /* The folder of that name: one of the person's own, one that lies in one of those, or one new on the Desktop. */
    private static String folderSaid(final FramesTree tree, final ItemStack disk, final String place) {
        final int slash = place.indexOf('/');
        if (FOLDERS.containsKey((slash < 0 ? place : place.substring(0, slash)).toLowerCase(Locale.ROOT))) {
            return destination(tree, place);
        }
        for (final String home : List.of(tree.desktop(), tree.documents(), tree.downloads(), tree.pictures())) {
            if (DiskFilesystem.isFolder(disk, home + "/" + place)) {
                return home + "/" + place;
            }
        }
        return tree.desktop() + "/" + place;
    }

    /*
     * The screenshots on the Desktop and in Downloads: found and planned, or moved into the folder once confirmed.
     * Answers whether the plan waits for the player's yes.
     */
    private static boolean screenshots(final IOsHost machine, final String asked, final boolean confirmed,
                                       final List<Text> said, final List<Row> plan) {
        final ItemStack disk = machine.systemDisk();
        if (disk == null || disk.isEmpty()) {
            said.add(NO_SHOTS.text());
            return false;
        }
        final FramesTree tree = FramesTree.of(machine.installedOs());
        final List<String> found = new ArrayList<>();
        for (final String folder : List.of(tree.downloads(), tree.desktop())) {
            for (final DiskFilesystem.FileEntry entry : DiskFilesystem.list(disk, folder,
                    FilesystemKind.HIERARCHICAL)) {
                final String name = entry.path().substring(entry.path().lastIndexOf('/') + 1);
                if (name.toLowerCase(Locale.ROOT).startsWith(SCREENSHOT)) {
                    found.add(entry.path());
                }
            }
        }
        if (found.isEmpty()) {
            said.add(NO_SHOTS.text());
            return false;
        }
        final String target = destination(tree, asked);
        final String shown = target.substring(target.lastIndexOf('/') + 1);
        if (!confirmed) {
            said.add(FOUND_SHOTS.with(found.size()));
            plan.add(new Row(Text.literal(shown), found.size(), false));
            return true;
        }
        DiskFilesystem.mkdirs(disk, target, FilesystemKind.HIERARCHICAL);
        int moved = 0;
        for (final String path : found) {
            if (DiskFilesystem.move(disk, path, target, FilesystemKind.HIERARCHICAL)) {
                moved++;
            }
        }
        machine.setChanged();
        said.add(MOVED.with(moved, shown));
        plan.add(new Row(Text.literal(shown), moved, true));
        return false;
    }

    /*
     * Where a folder asked for is on the disk: under the person's Pictures, Documents, Desktop or Downloads when it
     * starts with one of them, else under Pictures; Pictures/Screenshots when none was asked for.
     */
    static String destination(final FramesTree tree, final String asked) {
        if (asked.isBlank()) {
            return tree.pictures() + "/" + DEFAULT_FOLDER;
        }
        final int slash = asked.indexOf('/');
        final String first = (slash < 0 ? asked : asked.substring(0, slash)).toLowerCase(Locale.ROOT);
        final Function<FramesTree, String> named = FOLDERS.get(first);
        return named == null ? tree.pictures() + "/" + asked
                : named.apply(tree) + (slash < 0 ? "" : asked.substring(slash));
    }

    /*
     * What a file is, or a folder, read where it was said to be: a path on the system disk or on a medium in one of the
     * drives, or a name alone, looked for in the folders a person keeps things in.
     */
    private static Text file(final IOsHost machine, final ServerLevel level, final String asked) {
        final String path = asked.replaceFirst("^[Cc]:/", "").replaceFirst("/+$", "");
        final String name = path.substring(path.lastIndexOf('/') + 1);
        final List<String> places = new ArrayList<>(List.of(path));
        if (path.indexOf('/') < 0) {
            final FramesTree tree = FramesTree.of(machine.installedOs());
            for (final String folder : List.of(tree.desktop(), tree.documents(), tree.downloads(), tree.pictures(),
                    tree.music(), tree.videos())) {
                places.add(folder + "/" + path);
            }
        }
        for (final String place : places) {
            final Optional<String> read = FilePayloads.readDiskFile(level, machine, place);
            if (read.isPresent()) {
                return FileWords.of(name, read.get());
            }
            final ItemStack disk = FileAccess.volumeOf(level, machine, place);
            final String folder = place.startsWith("media:") ? FileAccess.mediaSubPath(place) : place;
            if (!disk.isEmpty() && (folder.isEmpty() || DiskFilesystem.isFolder(disk, folder))) {
                final List<String> names = new ArrayList<>(DiskFilesystem.listDirs(disk, folder,
                        FilesystemKind.HIERARCHICAL));
                for (final DiskFilesystem.FileEntry entry : DiskFilesystem.list(disk, folder,
                        FilesystemKind.HIERARCHICAL)) {
                    names.add(entry.path().substring(entry.path().lastIndexOf('/') + 1));
                }
                return FileWords.folder(names);
            }
        }
        return NO_FILE.with(name.isEmpty() ? asked : name);
    }

    /* What is free on the system disk, as a person reads a size. */
    private static String freeSpace(final IOsHost machine) {
        final ItemStack disk = machine.systemDisk();
        if (disk == null || disk.isEmpty()) {
            return "0 MB";
        }
        final double mb = DriveTable.freeWeightOf(disk) * (double) EraStorage.mbPerItem(DiskFilesystem.eraOf(disk))
                / StorageKey.MB_EQ_PER_ITEM;
        return mb >= 1_024.0 ? String.format(Locale.ROOT, "%.1f GB", mb / 1_024.0)
                : String.format(Locale.ROOT, "%.0f MB", mb);
    }

    /* The processor named as its part is, read in the player's language, its cores, the memory and the NPU. */
    private static Text about(final IOsHost machine) {
        final ComputerBuild build = machine.currentBuild();
        final CpuSpec cpu = build == null || build.cpus().isEmpty() ? null : build.cpus().getFirst();
        Text model = Text.literal(cpu == null ? "" : cpu.isa().name());
        for (final ItemStack part : machine.hardwareStacks()) {
            if (!part.isEmpty() && HardwareRegistry.cpu(part) != null) {
                model = GameText.of(part.getHoverName());
                break;
            }
        }
        final long gb = Math.max(1L, machine.ramTotalMb() / 1_024L);
        return ABOUT.with(model, cpu == null ? 0 : cpu.cores(), gb + " GB", cpu == null ? 0 : cpu.npuTops());
    }

    /* Whether that program has a window to open on this machine's desktop: the desktop's own, or one installed. */
    private static boolean opensHere(final IOsHost machine, final ProgramSpec program) {
        final DesktopEnvironmentDef desktop = OsRegistry.getDesktop(machine.installedDesktopId());
        final ComputerConsoleState console = machine.console();
        return Programs.launchedFromDesktop(program) && (desktop != null && desktop.bundles(program.id())
                || console != null && console.isInstalled(program.id().toString()));
    }

    /*
     * The program a request names, by the name the desktop shows it under first, "File Explorer", then by its own
     * name or its command's; "the" before it and "app" or "program" after it are only how it is said.
     */
    @Nullable
    private static ProgramSpec programNamed(final IOsHost machine, final String name) {
        final String wanted = SAID_AROUND.matcher(name.trim().toLowerCase(Locale.ROOT)).replaceAll("");
        final DesktopEnvironmentDef desktop = OsRegistry.getDesktop(machine.installedDesktopId());
        ProgramSpec named = null;
        for (final ProgramSpec program : OsRegistry.programs()) {
            if (desktop != null && desktop.nameOf(program).text().english().equalsIgnoreCase(wanted)
                    && opensHere(machine, program)) {
                return program;
            }
            if (named == null && (program.displayName().equalsIgnoreCase(wanted)
                    || program.commandName().equalsIgnoreCase(wanted))) {
                named = program;
            }
        }
        return named;
    }
}
