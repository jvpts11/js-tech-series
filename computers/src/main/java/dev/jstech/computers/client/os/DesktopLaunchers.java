/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.ClientHosts;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.DesktopFilesPayload;
import dev.jstech.computers.operation.payload.DiskFilesPayload;
import dev.jstech.computers.os.DesktopEnvironmentDef;
import dev.jstech.computers.os.HostScope;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.PanelStyle;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.WindowKeys;
import dev.jstech.computers.program.Programs;
import dev.jstech.core.text.GameText;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * What this desktop can start, built from the one program registry: every program that opens a window and is present
 * on this machine, then the player's own programs installed from the Mirror. A program that ships with the system is
 * present when the desktop bundles it and the machine and the system allow it; one installed later is present when
 * the machine's listing names it. The wallpaper wears the same launchers as icons, with the trash ahead of them.
 */
final class DesktopLaunchers {

    private final DesktopState desktop;
    private final IHostAddress host;
    private final IHostAddress monitorPos;
    private final ResourceLocation desktopId;
    private final ResourceLocation osId;
    /** The desktop environment's descriptor (bundled programs, native names); null if nobody registered it. */
    @Nullable
    private final DesktopEnvironmentDef chrome;
    /** Everything this desktop can start, in the order its menus list it. */
    private final List<Launcher> all = new ArrayList<>();
    /** What the wallpaper wears as icons: the trash first, on every desktop but CDE, and then the programs. */
    private final List<Launcher> icons = new ArrayList<>();
    /** The ids of the programs installed on this machine, by id path, as its listing brings them. */
    private final List<String> installed = new ArrayList<>();
    /** The player's own programs installed from the Mirror. */
    private final List<CommunityLauncher> community = new ArrayList<>();

    /** What a player's own program is known by, ahead of the listing it starts at: it has no window to go by. */
    private static final String RUN_KEY = "run:";
    /** The file explorer, which the startup disk on Quince's desktops opens at the root. */
    private static final ResourceLocation FILES = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "files");
    /** The startup disk's picture on Quince's desktops, drawn from the program pictures of each set. */
    private static final ResourceLocation QUINCE_DISK_ICON =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "quince_disk");
    /** A disc's picture on Quince's desktops, the disc each set draws for its optical drives. */
    private static final ResourceLocation QUINCE_DISC_ICON =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "quince_disc");
    /* The drives whose volume is a disc. */
    private static final Set<String> OPTICAL = Set.of("cd_drive", "dvd_drive", "blu_ray_drive");
    /* The system disk's root as the explorer asks for it: no path, where "/" would ask for a folder of that name. */
    private static final String DISK_ROOT = "";

    DesktopLaunchers(final DesktopState desktop, final IHostAddress host, final IHostAddress monitorPos,
                     final ResourceLocation desktopId, final ResourceLocation osId,
                     @Nullable final DesktopEnvironmentDef chrome) {
        this.desktop = desktop;
        this.host = host;
        this.monitorPos = monitorPos;
        this.desktopId = desktopId;
        this.osId = osId;
        this.chrome = chrome;
    }

    /** Everything this desktop can start, in the order its menus list it. */
    List<Launcher> all() {
        return all;
    }

    /** What the wallpaper wears as icons, ahead of the files of the desktop folder. */
    List<Launcher> icons() {
        return icons;
    }

    /**
     * The Frames' Task Manager, which no menu lists and their search finds; null on the systems whose System Monitor
     * is the one searched for.
     */
    @Nullable
    Launcher taskManager() {
        final ProgramSpec spec = desktop.platform() == Platform.FRAMES ? OsRegistry.getProgram(Programs.TASK_MANAGER)
                : null;
        if (spec == null) {
            return null;
        }
        final ProgramClient.IDesktopAppFactory factory = ProgramClient.factory(spec.id());
        return new Launcher(WindowKeys.of(spec.id()), labelOf(spec), spec.id(),
                () -> factory.create(host, monitorPos, desktopId));
    }

    /** The programs installed on this machine, by id path. */
    List<String> installed() {
        return installed;
    }

    /**
     * Takes the programs a listing names: the installed ones and the player's own. Returns whether either changed,
     * which is when the launchers have to be built again, so a program installed or removed while the desktop is up
     * gets or loses its launcher at once.
     */
    boolean take(final List<String> programs, final List<DesktopFilesPayload.WireCommunity> theirs) {
        final Set<String> before = new HashSet<>(installed);
        final List<CommunityLauncher> theirsBefore = List.copyOf(community);
        installed.clear();
        installed.addAll(programs);
        community.clear();
        for (final DesktopFilesPayload.WireCommunity one : theirs) {
            community.add(new CommunityLauncher(one.name(), one.icon(), one.entry()));
        }
        return !before.equals(new HashSet<>(installed)) || !theirsBefore.equals(community);
    }

    /**
     * Builds the launchers again from the program registry. A program that ships with the system is gated here by
     * the desktop that bundles it, the machine it may run on (the Network Manager on a Mainframe) and the system's
     * rank; an installed one was gated by the server, which only lists it when it passed.
     */
    void build() {
        all.clear();
        final OsDef system = osId == null ? null : OsRegistry.getOs(osId);
        final Platform platform = desktop.platform();
        for (final ProgramSpec spec : OsRegistry.programs()) {
            // A hybrid runs headless and has its panel where there is a desktop (BorderLink, Lithography): it is
            // launched as an app is, or its window could never be opened.
            if (!Programs.launchedFromDesktop(spec) || !spec.platforms().contains(platform)
                    || !ProgramClient.hasWindow(spec.id())) {
                continue;
            }
            if (spec.preinstalled()) {
                /*
                 * A program that ships with a system rather than with its desktop (Linux Mint's own two, the live
                 * medium's installer) is on the machine because that system's install put it there; Sun's and
                 * Pakard's own tools are on every machine of theirs, from the version that brought each.
                 */
                if (chrome != null && !chrome.bundles(spec.id()) && !installed.contains(spec.id().getPath())
                        && !Programs.isSystemTool(spec.id())) {
                    continue;
                }
                if (!hostScopeAllows(spec.hostScope())) {
                    continue;
                }
                if (system != null && OsRegistry.belowRank(system, spec)) {
                    continue;
                }
            } else if (!installed.contains(spec.id().getPath())) {
                continue;
            }
            final ProgramClient.IDesktopAppFactory factory = ProgramClient.factory(spec.id());
            // A program is given the desktop's id, its skin and icon key; the Frames editions' id is their system's.
            all.add(new Launcher(WindowKeys.of(spec.id()), labelOf(spec), spec.id(),
                    () -> factory.create(host, monitorPos, desktopId)));
        }
        /*
         * Then whatever the player installed from the Mirror. These are not the mod's programs and have no window of
         * their own: starting one gets it a terminal, exactly as opening it in the file explorer would. The icon id
         * is one the artwork can grow into; until it does they wear the generic one, which is what the icons fall
         * back to.
         */
        for (final CommunityLauncher one : community) {
            all.add(new Launcher(RUN_KEY + one.entry(), one.name(),
                    ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "sigma_" + one.icon()), null,
                    one.entry()));
        }
        rebuildIcons();
    }

    /** Makes the wallpaper's icons again, after the programs or the trash's picture changed. */
    void rebuildIcons() {
        icons.clear();
        // A player's desktop lists what it starts in its menu alone (computers/docs/design/player-systems.md).
        if (desktop.panelStyle() == PanelStyle.PLAYER) {
            return;
        }
        /*
         * Quince's desktops show the startup disk first, at the top of the right edge; opening it opens the Seeker at
         * the disk's root, which the explorer names with no path at all.
         */
        if (desktop.quince()) {
            icons.add(new Launcher(WindowKeys.of(FILES), GameText.resolve(DiskFilesPayload.QUINCE_DISK),
                    QUINCE_DISK_ICON, () -> new FilesApp(host, desktopId.getPath(), DISK_ROOT, monitorPos)));
            // Then every other volume mounted, each by its whole name, opening the Seeker at its root.
            for (final DiskFilesPayload.WireVolume volume : desktop.volumes()) {
                // A disc in an optical drive wears a disc; a disk and a stick the startup disk's picture.
                final ResourceLocation picture = OPTICAL.contains(volume.icon()) ? QUINCE_DISC_ICON : QUINCE_DISK_ICON;
                icons.add(new Launcher(WindowKeys.of(FILES) + "/" + volume.key(), GameText.resolve(volume.label()),
                        picture, () -> new FilesApp(host, desktopId.getPath(), volume.key(), monitorPos)));
            }
        }
        final DeskTrash trash = desktop.trash();
        if (trash.onWallpaper()) {
            icons.add(trash.launcher());
        }
        // Droidix keeps its apps in the drawer: only the player's own things and the trash lie on its desk.
        if (desktop.panelStyle() == PanelStyle.DROIDIX) {
            return;
        }
        // A system tool the desktop keeps under its menu (the Disk Defragmenter) has no icon of its own.
        for (final Launcher launcher : all) {
            if (chrome == null || launcher.programId() == null
                    || chrome.onWallpaper(launcher.programId()) && !Programs.isSystemTool(launcher.programId())) {
                icons.add(launcher);
            }
        }
    }

    /** The first launcher that answers {@code test}, or null. */
    @Nullable
    Launcher find(final Predicate<Launcher> test) {
        for (final Launcher launcher : all) {
            if (test.test(launcher)) {
                return launcher;
            }
        }
        return null;
    }

    /** The launcher known by that key, or null. */
    @Nullable
    Launcher byKey(final String key) {
        return find(l -> l.key().equals(key));
    }

    /** The launcher that reads as that label on this desktop, or null. */
    @Nullable
    Launcher byLabel(final String label) {
        return find(l -> l.label().equals(label));
    }

    /**
     * The launcher of the program whose file the disk names {@code name}: its label in English, as its file and its
     * bundle in Quince's Applications are named whatever language the player reads; or null.
     */
    @Nullable
    Launcher byDiskName(final String name) {
        return find(l -> {
            final ProgramSpec spec = l.programId() == null ? null : OsRegistry.getProgram(l.programId());
            return spec != null && (chrome != null ? chrome.launcherLabel(spec).text().english()
                    : spec.displayName()).equals(name);
        });
    }

    /**
     * The launcher of the program {@code typed} names, by what it reads as here first and then by any other name it
     * has, the Task Manager among them though no list shows it; or null.
     */
    @Nullable
    Launcher named(final String typed) {
        final Launcher labelled = find(l -> l.label().equalsIgnoreCase(typed.strip()));
        final Launcher known = labelled != null ? labelled : find(l -> ProgramNames.answers(l, typed));
        final Launcher taskManager = known == null ? taskManager() : null;
        return taskManager != null && ProgramNames.answers(taskManager, typed) ? taskManager : known;
    }

    /** The launcher of a program, or null when this desktop does not offer it. */
    @Nullable
    Launcher byProgram(final ResourceLocation id) {
        return find(l -> id.equals(l.programId()));
    }

    /** The launcher of the program with that id path, or null. */
    @Nullable
    Launcher byPath(final String path) {
        return find(l -> l.programId().getPath().equals(path));
    }

    /** The labels of the launchers, in order. */
    List<String> labels() {
        final List<String> out = new ArrayList<>();
        for (final Launcher launcher : all) {
            out.add(launcher.label());
        }
        return out;
    }

    /**
     * What a program is called on this desktop: the desktop environment's native name for it (Dolphin, Konsole,
     * Nautilus...), its own name otherwise; the shell reads "Megashell" on Frames 11.
     */
    String labelOf(final ProgramSpec spec) {
        return GameText.resolve(chrome != null ? chrome.launcherLabel(spec) : spec.name());
    }

    /**
     * Whether a program's host scope allows it on this machine, as the machine's entry names it; a rack shows the
     * desktop of the server mounted in it, so a rack host is a server session.
     */
    private boolean hostScopeAllows(final HostScope scope) {
        return scope == HostScope.ANY
                || ClientHosts.at(host) instanceof IOsHost machine && scope.admits(machine.machine());
    }

    /** A player's own program on this desktop: what to call it, what to draw, and what to run. */
    private record CommunityLauncher(String name, String icon, String entry) {
    }
}
