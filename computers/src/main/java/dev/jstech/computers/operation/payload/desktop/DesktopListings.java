/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.desktop;

import dev.jstech.computers.gui.CdeScheme;
import dev.jstech.computers.gui.CdeStyle;
import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.hardware.DiskSpec;
import dev.jstech.computers.hardware.X86Level;
import dev.jstech.computers.operation.payload.DesktopFilesPayload;
import dev.jstech.computers.operation.payload.DiskFilesPayload;
import dev.jstech.computers.operation.payload.files.TrashPayloads;
import dev.jstech.computers.os.DefaultPins;
import dev.jstech.computers.os.DesktopEffects;
import dev.jstech.computers.os.DesktopEnvironmentDef;
import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OpenWindow;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.PanelStyle;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.ProgramLoading;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.fs.DiskTrash;
import dev.jstech.computers.os.fs.ProgramFilesProjection;
import dev.jstech.computers.os.fs.RemovedFiles;
import dev.jstech.computers.os.fs.SystemLayout;
import dev.jstech.computers.os.fs.SystemTree;
import dev.jstech.computers.os.fs.TrashFolder;
import dev.jstech.computers.os.install.SetupGate;
import dev.jstech.computers.os.player.PlayerDesktop;
import dev.jstech.computers.os.player.PlayerSystems;
import dev.jstech.computers.os.work.GraphicsLoad;
import dev.jstech.computers.os.work.MachineActivity;
import dev.jstech.computers.os.work.Workloads;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.program.ComputerSettings;
import dev.jstech.computers.program.DesktopLayout;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.computers.remote.RemoteSessions;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import static dev.jstech.computers.operation.payload.files.FileAccess.filesystemKindOf;

/**
 * What a desktop is handed when it opens: the files on it, where its icons were put, the programs that get a
 * launcher of their own, and the preferences its chrome applies.
 */
public final class DesktopListings {

    /** A pin for a file on the desktop, as opposed to a program's launcher, which is kept whatever happens. */
    private static final String FILE_PIN = "file:";
    /* The scale a system without its display driver is drawn at: the largest, its fewest pixels. */
    private static final int BASIC_SCALE = 100;
    /* The CDE scheme a family's workstations come up in, where it is not the default: PK-UX's, in Pakard's colours. */
    private static final Map<Platform, CdeScheme> HOUSE_SCHEMES = Map.of(Platform.PK_UX, CdeScheme.PAKARD);
    /* The desktops that wear a distribution's theme, or one of their own. */
    private static final Set<PanelStyle> UNIX_DESKTOPS = Set.of(PanelStyle.GNOME, PanelStyle.KDE,
            PanelStyle.CINNAMON);

    private DesktopListings() {
    }

    /** Tells a player at the machine's desktop how it stands now, after something of it changed on the server. */
    public static void tell(final ServerPlayer player, final IOsHost computer) {
        PacketDistributor.sendToPlayer(player, of(computer, computer.block() instanceof IComputerTerminalHost terminal
                ? terminal : null));
    }

    /**
     * The scale the machine's desktop is drawn at: the one its settings chose, or, without its display driver (a
     * system file of its own the player deleted), the basic one, as large as it is drawn with the fewest pixels. The
     * desktop, its opening and the Settings window all answer with this, so a scale chosen there is the one drawn at
     * once.
     */
    public static int scaleOf(final IOsHost computer, final ComputerSettings settings) {
        return computer.missingRoles().contains(SystemTree.Role.VIDEO) ? BASIC_SCALE : settings.guiScale();
    }

    /**
     * The CDE look the workstation keeps: its own once the Style Manager has chosen one, else its house's scheme, as a
     * PK-UX workstation came up in Pakard's colours.
     */
    public static CdeStyle cdeStyleOf(final IOsHost computer, final ComputerConsoleState console) {
        final CdeStyle kept = console.desktop().cdeStyle();
        final OsDef system = computer.installedOs();
        final CdeScheme house = system == null ? null : HOUSE_SCHEMES.get(system.platform());
        return house != null && kept.equals(CdeStyle.DEFAULT) ? kept.withPalette(house.label()) : kept;
    }

    /**
     * The look the machine's own desktop keeps, as that desktop reads it: Droidix's, that of GNOME, Plasma and
     * Cinnamon, or CDE's for every other.
     */
    public static String lookOf(final IOsHost computer, final ComputerConsoleState console) {
        final OsDef system = computer.installedOs();
        if (system != null && system.platform() == Platform.DROIDIX) {
            return console.desktop().droidixStyle().encoded();
        }
        final DesktopEnvironmentDef desktop = OsRegistry.getDesktop(computer.bootedDesktopId());
        return desktop != null && UNIX_DESKTOPS.contains(desktop.panelStyle()) ? console.desktop().unixStyle().encoded()
                : cdeStyleOf(computer, console).encoded();
    }

    /**
     * The listing for that machine.
     *
     * @param computer the machine as a system host, or null when it is not one, which gets an empty desktop, as a
     *                 rack showing no one server does
     * @param terminal the machine as a terminal host, whose console lists the programs players published
     */
    static DesktopFilesPayload of(@Nullable final IOsHost computer, @Nullable final IComputerTerminalHost terminal) {
        final List<DesktopFilesPayload.WireCommunity> community = community(terminal);
        // A rack that shows no one server (none left in it, or two and no KVM Switch) has no desktop to list either.
        if (computer == null || computer.console() == null) {
            return new DesktopFilesPayload(List.of(), "", "", "", List.of(), List.of(), List.of(),
                    new DesktopFilesPayload.Prefs(0, 100, false, true, false, 0, DesktopEffects.ALL_ON), community,
                    List.of(), List.of(), Map.of(),
                    false, Map.of(), (float) ProgramLoading.REFERENCE_MB_PER_SECOND, List.of());
        }
        final ComputerConsoleState console = computer.console();
        final ComputerSettings settings = console.settings();
        final ItemStack disk = computer.systemDisk();
        final TrashFolder trash = TrashPayloads.trashOf(computer);
        final boolean trashFull = trash != null && !disk.isEmpty() && DiskTrash.holdsAnything(disk, trash);
        final List<DiskFilesPayload.WireFile> files = desktopFiles(computer, disk);
        // What the system goes without, for files of its own the player deleted, and the programs whose file is gone.
        final Set<SystemTree.Role> missing = computer.missingRoles();
        final int scale = scaleOf(computer, settings);
        return new DesktopFilesPayload(files, console.desktop().wallpaper(), lookOf(computer, console),
                console.computerName(), installedApps(computer), sourceBuilt(console), iconCells(computer, files),
                new DesktopFilesPayload.Prefs(settings.accent(), settings.brightness(), settings.clock12h(),
                        settings.taskbarCentered(), settings.darkMode(), scale,
                        MachineEffects.of(computer, settings)),
                community, pinsOf(computer), settings.startTiles().encoded(), settings.defaultApps(), trashFull,
                versions(console),
                (float) loadRate(computer, disk), partitions(settings), RemovedFiles.names(missing),
                List.copyOf(ProgramFilesProjection.missingPrograms(computer)), leftOut(console), unfit(computer),
                MachineActivity.onItsCard(computer, GraphicsLoad.WHOLE));
    }

    /** The programs on the machine's panel: those somebody chose, or the ones its desktop comes with. */
    public static List<String> pinsOf(final IOsHost computer) {
        final ComputerConsoleState console = computer.console();
        if (console != null && console.settings().pinsChosen()) {
            return console.settings().pinned();
        }
        return DefaultPins.of(OsRegistry.getDesktop(computer.bootedDesktopId()));
    }

    /**
     * The programs a Preinstaller wrote onto the machine's disk while it was in no machine, that this one cannot run:
     * a program its own setup put in was asked about then, and opens as it always did.
     */
    public static List<DesktopFilesPayload.WireUnfit> unfit(final IOsHost computer) {
        final List<DesktopFilesPayload.WireUnfit> out = new ArrayList<>();
        for (final String program : computer.console().installed()) {
            final ProgramSpec spec = computer.console().copyOf(program).loose()
                    ? OsRegistry.getProgram(ResourceLocation.tryParse(program)) : null;
            if (spec != null) {
                SetupGate.cannotRun(computer, spec).ifPresent(why ->
                        out.add(new DesktopFilesPayload.WireUnfit(spec.id().getPath(), why)));
            }
        }
        return out;
    }

    /* The parts the machine's programs were set up without, each by its program and its own name. */
    private static List<String> leftOut(final ComputerConsoleState console) {
        final List<String> out = new ArrayList<>();
        for (final String program : console.installed()) {
            console.copyOf(program).leftOut().forEach(part -> out.add(DesktopFilesPayload.part(program, part)));
        }
        return out;
    }

    /** The memory blocks a classic Quince system was told to open its programs in. */
    private static List<DesktopFilesPayload.WirePartition> partitions(final ComputerSettings settings) {
        final List<DesktopFilesPayload.WirePartition> out = new ArrayList<>();
        settings.partitions().forEach((program, block) ->
                out.add(new DesktopFilesPayload.WirePartition(program, block.minimumMb(), block.preferredMb())));
        return out;
    }

    /**
     * How fast the machine loads a program: the disk it starts from, at its processor's pace, slower while the open
     * programs ask more than its cores have, and faster on a system whose packages are built for its processor's level.
     */
    public static double loadRate(final IOsHost computer, final ItemStack disk) {
        final int tier = HardwareRegistry.disk(disk) instanceof DiskSpec spec ? spec.tier().speedMultiplier() : 1;
        final List<String> open = new ArrayList<>();
        for (final OpenWindow window : computer.openWindows()) {
            open.add(window.key());
        }
        // The screens it draws again for its remote sessions are work beside its programs'.
        final int remote = RemoteSessions.watching(computer).size() * Workloads.REMOTE_SESSION.cpuPermille();
        final double busy = Workloads.slowdown(Workloads.demand(open) + remote, computer.cpuCores());
        final ComputerBuild build = computer.currentBuild();
        final X86Level level = build == null || build.cpus().isEmpty() ? null : X86Level.of(build.cpus().getFirst());
        final OsDef system = computer.installedOs();
        final double tuned = system == null ? 1.0 : X86Level.tuning(system.id().toString(), level);
        return ProgramLoading.loadRate(tier, computer.cpuCores(), computer.maxCpuMhz()) * tuned / busy;
    }

    /** The version each installed package is at, by id path; a package with no version on record is left out. */
    private static Map<String, String> versions(final ComputerConsoleState console) {
        final Map<String, String> versions = new LinkedHashMap<>();
        for (final String id : console.installed()) {
            final String version = console.installedVersion(id);
            final ResourceLocation program = ResourceLocation.tryParse(id);
            if (!version.isBlank() && program != null) {
                versions.put(program.getPath(), version);
            }
        }
        return versions;
    }

    /**
     * What is in the desktop folder. It only exists on a hierarchical disk: a POSIX kernel keeps it under the home
     * directory, the DOS family under Users/Public.
     */
    private static List<DiskFilesPayload.WireFile> desktopFiles(final IOsHost computer, final ItemStack disk) {
        final List<DiskFilesPayload.WireFile> files = new ArrayList<>();
        final FilesystemKind kind = filesystemKindOf(computer);
        if (disk.isEmpty() || kind != FilesystemKind.HIERARCHICAL) {
            return files;
        }
        final OsDef os = computer.installedOs();
        final String desktopDir = SystemLayout.desktopDirFor(os,
                os == null ? null : OsRegistry.kernelOf(os));
        // The packet's list codec refuses more than MAX_FILES entries, so a crowded folder is clipped here
        // (folders first) instead of making the whole desktop packet fail to encode.
        for (final String dir : DiskFilesystem.listDirs(disk, desktopDir, kind)) {
            if (files.size() >= DesktopFilesPayload.MAX_FILES) {
                return files;
            }
            files.add(new DiskFilesPayload.WireFile(dir, "", 0L, false, true));
        }
        for (final DiskFilesystem.FileEntry entry : DiskFilesystem.list(disk, desktopDir, kind)) {
            if (files.size() >= DesktopFilesPayload.MAX_FILES) {
                break;
            }
            files.add(new DiskFilesPayload.WireFile(entry.path(), entry.type().extension(), entry.weight(),
                    entry.readOnly(), false));
        }
        return files;
    }

    /**
     * Where each icon was put. A pin for a desktop file that no longer exists is dropped here and forgotten by the
     * machine too, so a stale position never haunts a later file that happens to take the same name. A program's
     * launcher keeps its pin always.
     */
    private static List<DesktopFilesPayload.WireIconCell> iconCells(final IOsHost computer,
                                                                    final List<DiskFilesPayload.WireFile> files) {
        final Set<String> names = new HashSet<>();
        for (final DiskFilesPayload.WireFile file : files) {
            names.add(baseNameOf(file.path()));
        }
        // Pins belong to the machine while desktop files belong to the boot disk, so an unreadable listing (no disk,
        // or a filesystem without folders) or a clipped one proves nothing about which files were deleted.
        final boolean complete = !computer.systemDisk().isEmpty()
                && filesystemKindOf(computer) == FilesystemKind.HIERARCHICAL
                && files.size() < DesktopFilesPayload.MAX_FILES;
        final List<DesktopFilesPayload.WireIconCell> cells = new ArrayList<>();
        boolean pruned = false;
        final DesktopLayout layout = computer.console().desktop();
        for (final Map.Entry<String, Integer> pin : layout.iconCells().entrySet()) {
            final String key = pin.getKey();
            if (complete && key.startsWith(FILE_PIN) && !names.contains(key.substring(FILE_PIN.length()))) {
                layout.clearIconCell(key);
                pruned = true;
                continue;
            }
            cells.add(new DesktopFilesPayload.WireIconCell(key, pin.getValue()));
        }
        if (pruned) {
            computer.setChanged();
        }
        return cells;
    }

    /**
     * The installed programs that open as a window of their own, each allowed by the system, the hardware and the
     * kind of machine. The built-in apps are added on the client, so only installable ones are listed.
     */
    private static List<String> installedApps(final IOsHost computer) {
        final List<String> apps = new ArrayList<>();
        final OsDef os = computer.installedOs();
        // A package, or a program its system's install put on the machine (Linux Mint's own two).
        for (final ProgramSpec spec : OsRegistry.programs()) {
            if (Programs.launchedFromDesktop(spec) && os != null
                    && spec.platforms().contains(os.platform()) && installedAndAllowed(computer, spec)) {
                apps.add(spec.id().getPath());
            }
        }
        return apps;
    }

    /** The installed programs the machine built from source, by id path, whose windows hold a little less. */
    private static List<String> sourceBuilt(final ComputerConsoleState console) {
        final List<String> built = new ArrayList<>();
        for (final String id : console.builtFromSource()) {
            final ResourceLocation program = ResourceLocation.tryParse(id);
            if (program != null) {
                built.add(program.getPath());
            }
        }
        return built;
    }

    /** The programs players published on the Mirror and installed here, each of which gets a launcher. */
    private static List<DesktopFilesPayload.WireCommunity> community(@Nullable final IComputerTerminalHost terminal) {
        final List<DesktopFilesPayload.WireCommunity> community = new ArrayList<>();
        final ComputerConsoleState console = terminal == null ? null : terminal.console();
        if (console != null) {
            for (final ComputerConsoleState.Community one : console.community()) {
                // A desktop is drawn rather than run, so it gets no launcher of its own.
                if (PlayerSystems.knownDesktop(PlayerDesktop.idOf(one.name())) != null) {
                    continue;
                }
                community.add(new DesktopFilesPayload.WireCommunity(one.name(), one.icon(), one.entry()));
            }
        }
        return community;
    }

    /** Whether that program is installed on the computer AND runnable on its current system and hardware. */
    private static boolean installedAndAllowed(final IOsHost computer, final ProgramSpec spec) {
        final String id = spec.id().toString();
        return computer.console().isInstalled(id) && hostScopeAllows(spec, computer)
                && OsRegistry.canRunProgram(computer.installedOsId(), spec.id(), computer.maxCpuMhz(),
                        computer.totalVramMb(), computer.console().builtFromSource(id));
    }

    /** Whether a program's host scope permits it on this computer. */
    private static boolean hostScopeAllows(final ProgramSpec spec, final IOsHost computer) {
        /*
         * A rack answers as the machine it is showing, so scoping to a server means "this session is a rack
         * server", which is exactly where the headless server services belong.
         */
        return spec.hostScope().admits(computer.machine());
    }

    /** The last path segment (after the final {@code /}), or the whole path when it has no slash. */
    private static String baseNameOf(final String path) {
        final int slash = path.lastIndexOf('/');
        return slash >= 0 && slash < path.length() - 1 ? path.substring(slash + 1) : path;
    }
}
