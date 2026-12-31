/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.gui.SettingsSubject;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.DesktopBalloonPayload;
import dev.jstech.computers.operation.payload.crash.MemoryAskPayload;
import dev.jstech.computers.operation.payload.DesktopWindowsPayload;
import dev.jstech.computers.operation.payload.WindowChangesPayload;
import dev.jstech.computers.operation.payload.DiskFilesPayload;
import dev.jstech.computers.operation.payload.SettingsSnapshotPayload;
import dev.jstech.computers.operation.payload.SetupProgressPayload;
import dev.jstech.computers.operation.payload.UiWindowPayload;
import dev.jstech.computers.operation.payload.desktop.SetupOfferPayload;
import dev.jstech.computers.operation.payload.network.ComputerWifiPayload;
import dev.jstech.computers.operation.payload.network.RemotePayload;
import dev.jstech.computers.operation.payload.program.UpdatePayloads;
import dev.jstech.computers.os.DesktopEffects;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.proc.ProcessTable;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.text.GameText;
import java.util.List;
import java.util.function.Consumer;

/**
 * The desktop in front of the player, as the rest of the client reaches it: what programs, other screens and the
 * handlers of the machine's replies ask of whichever desktop is up. Each call does nothing, or answers empty, while no
 * desktop is up; a request to open or close a window is carried out at the top of the desktop's next frame.
 */
public final class ActiveDesktop {

    private ActiveDesktop() {
    }

    /** Takes a window a Σ# program has open on the machine being looked at. */
    public static void acceptWindow(final UiWindowPayload payload) {
        DesktopRequests.window(payload);
    }

    /** Lets a running app end another program's window, the way a task manager does. */
    public static void requestClose(final String key) {
        DesktopRequests.close(key);
    }

    /**
     * Opens this desktop's terminal and has it run that program, which is what double-clicking one does.
     *
     * <p>A program of the console kind needs a terminal to print into, so it is given one; the window is whatever
     * this desktop calls its terminal, because that is the one the machine has.
     */
    public static void requestRunAtTerminal(final String path) {
        DesktopRequests.open(new OpenRequest.RunAtTerminal(path));
    }

    /** Lets a running app open a file in a program the player picked. */
    public static void requestOpenFileWith(final String programId, final String path) {
        DesktopRequests.open(new OpenRequest.OpenFile(programId, path));
    }

    /** Lets a running app ask the player which program opens a file, as Choose another program does. */
    public static void requestChooseOpener(final String path) {
        DesktopRequests.open(new OpenRequest.ChooseOpener(path));
    }

    /**
     * Lets a running app hand the shell a job: lines typed at the terminal, one after the other. A line with a
     * newline in it is typed as the lines it holds.
     */
    public static void requestTypeAtTerminal(final List<String> lines) {
        if (lines.isEmpty()) {
            return;
        }
        // Every line is typed, a blank one at the end too, as Enter alone.
        DesktopRequests.open(new OpenRequest.TypeAtTerminal(List.of(String.join("\n", lines).split("\n", -1))));
    }

    /** Asks for the Properties window of a file on the desktop, which the explorer knows how to show. */
    public static void requestFileProperties(final String path) {
        DesktopRequests.open(new OpenRequest.Properties(path));
    }

    /**
     * Opens {@code dialog} as a window of its own over the window running {@code owner}: it is listed with the owner
     * on the panel, sits in front of it, and holds it until it is put away. The way an Open or Save window belongs to
     * the program that asked. Nothing happens when no desktop is up or the owner has no window on it.
     */
    public static void openDialogFor(final IDesktopApp owner, final IDesktopApp dialog) {
        final DesktopState desktop = DesktopScreen.current();
        if (desktop != null) {
            desktop.wm().openDialog(owner, dialog);
        }
    }

    /** The platform of the system on the desktop up, Frames when none is: what a build names its program for. */
    public static Platform platform() {
        final DesktopState desktop = DesktopScreen.current();
        return desktop == null ? Platform.FRAMES : desktop.platform();
    }

    /** Closes the window running {@code app}, when it is up, the way its own Close button does. */
    public static void closeWindowFor(final IDesktopApp app) {
        final DesktopState desktop = DesktopScreen.current();
        if (desktop != null) {
            desktop.wm().closeOf(app);
        }
    }

    /**
     * Opens {@code app} in a window of its own under {@code key}, as a program that runs another does: Framer opening a
     * Frames program on Linux. Nothing happens when no desktop is up.
     */
    public static void openApp(final String key, final IDesktopApp app) {
        final DesktopState desktop = DesktopScreen.current();
        if (desktop != null) {
            desktop.wm().open(key, app);
        }
    }

    /**
     * Drops {@code menu} with {@code items} in it at a point of the desktop up, held inside it, for a program outside
     * this package. Nothing drops when no desktop is up.
     */
    public static void dropMenu(final ContextMenu menu, final List<ContextMenu.Item> items, final int x,
                                final int y) {
        PageMenus.drop(menu, items, x, y);
    }

    /** Whether the desktop up has Autopilot, for a program with a button of its own that opens it. */
    public static boolean hasAutopilot() {
        final DesktopState desktop = DesktopScreen.current();
        return desktop != null && FramesAutopilot.on(desktop);
    }

    /** Opens Autopilot's pane on the desktop up, or closes it again. */
    public static void toggleAutopilot() {
        final DesktopState desktop = DesktopScreen.current();
        if (desktop != null) {
            FramesAutopilot.toggle(desktop);
        }
    }

    /** The folder of the player's own on the computer {@code host}, as its system writes it. */
    public static String homeOf(final IHostAddress host) {
        return DrivePaths.parentOf(FilesApp.desktopDirAt(host, !platform().unixLike()));
    }

    /** Puts away the window running {@code dialog}, when it is up. */
    public static void closeDialog(final IDesktopApp dialog) {
        closeWindowFor(dialog);
    }

    /**
     * Starts one of this machine's programs by its id, the way a shortcut to it does.
     *
     * <p>For a program that offers another as a way out of itself: a welcome pointing at This PC, and whatever comes
     * to want the same. Nothing happens when this machine has no such program, which is the honest answer on a
     * computer where it was never installed.
     */
    public static void openProgramById(final String path) {
        final DesktopState desktop = DesktopScreen.current();
        if (desktop != null) {
            desktop.opener().startProgram(path);
        }
    }

    /**
     * Brings the window of that key forward, or opens it the way a session coming back would, for a program that has
     * a second window of its own: Soundfoundry's sharing window, say. The key is the id its window factory is
     * registered under ({@link ProgramClient#register}), so the window comes back with the session like any other.
     */
    public static void openOrFocus(final String key) {
        final DesktopState desktop = DesktopScreen.current();
        if (desktop != null) {
            desktop.opener().openOrFocus(key);
        }
    }

    /**
     * What this desktop knows the first window of the player's program with that process number by, or empty while it
     * has none up.
     */
    static String programWindow(final int pid) {
        final DesktopState desktop = DesktopScreen.current();
        if (desktop == null) {
            return "";
        }
        final int program = ProcessTable.programIdOf(pid, desktop.platform() == Platform.FRAMES);
        for (final DesktopWindow open : desktop.wm().all()) {
            if (open.app() instanceof SigmaWindowApp app && app.isOf(program)) {
                return open.appKey();
            }
        }
        return "";
    }

    /** Opens what goes by {@code key} the way a press on its notice does: a conversation in its own window. */
    static void openFromNotice(final String key) {
        final DesktopState desktop = DesktopScreen.current();
        if (desktop != null) {
            desktop.opener().openFromNotice(key);
        }
    }

    /**
     * The id of the wallpaper actually hanging on the desktop right now: the player's own choice when they made one,
     * else whatever the desktop ships with on the platform it runs on; empty while no desktop is up.
     */
    public static String currentWallpaperId() {
        final DesktopState desktop = DesktopScreen.current();
        return desktop == null ? "" : desktop.wallpaperId();
    }

    /** Whether a window of that key is up on the desktop in front of the player. */
    public static boolean windowOpen(final String key) {
        final DesktopState desktop = DesktopScreen.current();
        return desktop != null && desktop.windowOpen(key);
    }

    /**
     * The name this desktop gives that program, or empty when this machine has no such program.
     *
     * <p>The name is the desktop's, not the program's: the same prompt is called one thing on one edition and
     * something else on another, and a button that offers it should say what this machine calls it.
     */
    public static String programLabel(final String path) {
        final DesktopState desktop = DesktopScreen.current();
        final Launcher launcher = desktop == null ? null : desktop.catalogue().byPath(path);
        return launcher == null ? "" : launcher.label();
    }

    /** The ids of the programs the open desktop's machine has, for a window offering what can open a file. */
    public static List<String> installedProgramIds() {
        final DesktopState desktop = DesktopScreen.current();
        return desktop == null ? List.of() : List.copyOf(desktop.catalogue().installed());
    }

    /**
     * The version the open desktop's machine has that package installed at, or empty when there is no desktop or
     * the machine keeps no record of one.
     */
    public static String installedVersion(final String programId) {
        final DesktopState desktop = DesktopScreen.current();
        return desktop == null ? "" : desktop.packageVersion(programId);
    }

    /** Whether the desktop that is up has a launcher for the program or window {@code key}: it is there to open. */
    public static boolean launches(final String key) {
        final DesktopState desktop = DesktopScreen.current();
        return desktop != null && desktop.catalogue().byKey(key) != null;
    }

    /** What a program is called, for a menu that offers it by id. */
    public static String openerName(final String programId) {
        return ProgramOpener.openerName(programId);
    }

    /**
     * What a window key reads as on the desktop that is up, for a program listing the windows a machine has open (a
     * task manager) by the names the player knows them by; the key itself while no desktop is up.
     */
    public static String windowName(final String key) {
        final DesktopState desktop = DesktopScreen.current();
        return desktop == null ? key : desktop.nameOf(key);
    }

    /**
     * Forgets every per-machine client cache: the programs' insides kept for the machines of the world the player is
     * leaving, and any open request that never found a desktop. Called on logout, so nothing of one world lingers
     * into the next.
     */
    public static void forgetClientState() {
        WindowLayouts.forgetAll();
        KeptConsoles.forgetAll();
        DesktopRequests.forgetAll();
        EmbeddedDesktops.forgetAll();
        RemoteBar.forgetAll();
        ClientDeviceMaps.forgetAll();
        // An explorer no desktop ever put away, one drawn for a manual's picture, is let go here.
        FilesApps.forgetAll();
        CopiedThings.forget();
        TrashApp.forgetAll();
        ThisPcApp.forgetAll();
        ExplorerHome.forgetAll();
        FramesAutopilot.forgetAll();
        StudioDebug.forgetAll();
        MessengerLink.forgetAll();
    }

    /** Applies the system's visual effects, switched on or off on its settings page, to the live desktop at once. */
    public static void applyLiveEffects(final DesktopEffects effects) {
        final DesktopState desktop = DesktopScreen.current();
        if (desktop != null) {
            desktop.prefs().takeEffects(effects);
        }
    }

    /**
     * Raises the modal {@code .dat}-locked error dialog on the desktop that is up, for a program (the Files explorer)
     * that detects a refused {@code .dat} action and has to say so.
     */
    public static void showDatLockedError() {
        final DesktopState desktop = DesktopScreen.current();
        if (desktop != null) {
            desktop.notices().datLocked();
        }
    }

    /**
     * Raises the error for a refused action on an installer's own files: they are generated from the medium's stamp,
     * so there is nothing to rename, copy off, delete or overwrite.
     */
    public static void showInstallerLockedError() {
        final DesktopState desktop = DesktopScreen.current();
        if (desktop != null) {
            desktop.notices().showError(GameText.resolve(DesktopTexts.ERROR),
                    GameText.resolve(DesktopTexts.INSTALLER_LOCKED));
        }
    }

    /** Raises the error for a refused action on one of the folders the system itself lays out, such as lib64. */
    public static void showSystemFolderLockedError() {
        final DesktopState desktop = DesktopScreen.current();
        if (desktop != null) {
            desktop.notices().showError(GameText.resolve(DesktopTexts.ERROR),
                    GameText.resolve(DesktopTexts.SYSTEM_FOLDER_LOCKED));
        }
    }

    /** Hangs a picture on the wall of the desktop that is up, which is what the paint program's last button does. */
    public static void setWallpaperToPicture(final String path) {
        final DesktopState desktop = DesktopScreen.current();
        if (desktop != null && path != null && !path.isEmpty()) {
            desktop.hangPicture(path);
        }
    }

    /** Raises that balloon on whichever desktop is looking at that machine, if one is. */
    public static void raise(final IHostAddress host, final String title, final String body, final String opens) {
        raise(host, title, body, opens, DesktopBalloonPayload.NO_BATTERY, 0L);
    }

    /** The same, with the UPS's battery under its words when {@code batteryPercent} is not negative. */
    public static void raise(final IHostAddress host, final String title, final String body, final String opens,
                             final int batteryPercent, final long batteryMinutes) {
        raise(host, title, body, opens, batteryPercent, batteryMinutes, "", "");
    }

    /**
     * The same, from {@code from} when it is not empty, and with {@code action} offered as a button beside Later
     * when it is not empty, a button that opens {@code opens}.
     */
    public static void raise(final IHostAddress host, final String title, final String body, final String opens,
                             final int batteryPercent, final long batteryMinutes, final String from,
                             final String action) {
        toDesktopOf(host, desktop -> desktop.notices().showBalloon(new DesktopNotices.Said(from, title, body,
                opens, action), batteryPercent < 0 ? null : new DesktopNotices.Battery(batteryPercent,
                batteryMinutes)));
    }

    /**
     * Refreshes the open desktop's server-derived state (installed programs included), so a program installed or
     * removed while the desktop is up gets its launcher without closing the monitor. Called after any action that can
     * change the installed set (a shell command, an install disc, Settings).
     */
    public static void refreshActive() {
        final DesktopState desktop = DesktopScreen.current();
        if (desktop != null) {
            desktop.requestDesktop();
        }
    }

    /** The desktop listing of a remote session's far machine, for its desktop drawn in a window. */
    public static void acceptRemoteListing(final RemotePayload.Listing payload) {
        EmbeddedDesktops.deliver(payload.far(), desktop -> desktop.takeDesktop(payload.listing()));
    }

    /** Takes the removable media a listing names, which are the machine's whichever folder was listed. */
    public static void acceptVolumes(final DiskFilesPayload payload) {
        toDesktopOf(payload.host(), desktop -> desktop.takeVolumes(payload));
    }

    /** Routes what the machine's Wi-Fi card has in reach to the open desktop's Wi-Fi picker. */
    public static void acceptWifi(final ComputerWifiPayload payload) {
        toDesktopOf(payload.hostPos(), desktop -> desktop.wifi().accept(payload));
    }

    /**
     * Routes the machine's settings to the open desktop: its panel shows the sound, and its look is worn at once
     * whoever changed it, the Settings window, Autopilot or a line at the prompt.
     */
    public static void acceptSettings(final SettingsSnapshotPayload payload) {
        toDesktopOf(payload.hostPos(), desktop -> {
            desktop.volume().accept(payload.sound());
            desktop.droidixShell().accept(payload);
            desktop.applyLivePrefs(payload.accent(), payload.brightness(), payload.clock12h(), payload.wallpaper(),
                    payload.taskbarCentered(), payload.darkMode(), payload.guiScale());
        });
    }

    /**
     * Routes what the Mirror has newer for a machine to the windows that show it, Linux Mint's Update Manager and
     * Settings, and to the desktop looking at that machine, whose panel carries the Update Manager's shield.
     */
    public static void acceptUpdates(final UpdatePayloads.Listing payload) {
        UpdateManagerApp.accept(payload);
        SettingsApp.acceptUpdates(payload);
        toDesktopOf(payload.host(), desktop -> desktop.takeUpdates(payload));
    }

    /**
     * The machine ended those windows: the desktop looking at it closes them, and when its kernel ended them for their
     * memory says why, naming the programs in the order they went; a kill at a prompt closes one with nothing said.
     */
    public static void memoryKilled(final IHostAddress host, final List<String> windows, final boolean outOfMemory) {
        toDesktopOf(host, desktop -> desktop.memoryKilled(windows, outOfMemory));
    }

    /**
     * The machine ran out of memory and asks what to force quit, as Quince's later systems ask; an empty list takes the
     * question down.
     */
    public static void memoryAsked(final IHostAddress host, final List<MemoryAskPayload.Asked> programs) {
        toDesktopOf(host, desktop -> desktop.memoryAsked(programs));
    }

    /** Restores the windows the machine has open, and follows what somebody else at it does to them. */
    public static void applyWindows(final DesktopWindowsPayload payload) {
        toDesktopOf(payload.host(), desktop -> desktop.takeWindows(payload));
    }

    /** What somebody at the machine did in one of its windows. */
    public static void applyChanges(final WindowChangesPayload payload) {
        toDesktopOf(payload.host(), desktop -> desktop.takeChanges(payload));
    }

    /**
     * Whether the copy of {@code program} on the machine the desktop is of was set up with that part; every one was,
     * as far as a program knows, while no desktop is up.
     */
    public static boolean hasPart(final String program, final String part) {
        final DesktopState desktop = DesktopScreen.current();
        return desktop == null || desktop.hasPart(program, part);
    }

    /** A machine answering a disc's setup that asks first, whose window opens on that desktop. */
    public static void acceptSetupOffer(final SetupOfferPayload payload) {
        toDesktopOf(payload.hostPos(), desktop -> desktop.takeSetupOffer(payload));
    }

    /** A machine saying how the program it is setting up is going, which its Setup window shows. */
    public static void acceptSetup(final SetupProgressPayload payload) {
        toDesktopOf(payload.hostPos(), desktop -> desktop.takeSetup(payload));
    }

    /*
     * Hands {@code delivery} the desktop showing the machine at {@code host}: a remote session's in a window, with it
     * up (computers/docs/design/programs.md), else the one in front of the player; nothing when neither shows it.
     */
    private static void toDesktopOf(final IHostAddress host, final Consumer<DesktopState> delivery) {
        if (EmbeddedDesktops.deliver(host, delivery)) {
            return;
        }
        final DesktopState desktop = DesktopScreen.current();
        if (desktop != null && desktop.host().equals(host)) {
            delivery.accept(desktop);
        }
    }

    /**
     * Asks the player a question over the whole desktop, running {@code yes} only when the answer is Yes: what
     * deletes a thing for good asks this first.
     */
    static void ask(final String title, final String message, final Runnable yes) {
        final DesktopState desktop = DesktopScreen.current();
        if (desktop != null) {
            desktop.notices().ask(title, message, yes);
        }
    }

    /** Opens this computer's settings on one of their subjects. */
    static void openSettingsPage(final SettingsSubject subject) {
        final DesktopState desktop = DesktopScreen.current();
        if (desktop != null) {
            desktop.opener().openSettingsPage(subject);
        }
    }

    /** The name of the machine whose desktop is up, as its account shows it; empty with no desktop up. */
    static String machineName() {
        final DesktopState desktop = DesktopScreen.current();
        return desktop == null ? "" : desktop.accountLabel();
    }

    /** The name people gave the computer whose desktop is up; empty when nobody named it or with no desktop up. */
    static String computerName() {
        final DesktopState desktop = DesktopScreen.current();
        return desktop == null ? "" : desktop.computerName();
    }

    /** The edition of the server whose desktop is up; empty on a system that has none or with no desktop up. */
    static String serverEdition() {
        final DesktopState desktop = DesktopScreen.current();
        final ServerLook look = desktop == null ? null : desktop.serverLook();
        return look == null ? "" : look.edition();
    }

    /** Tells the player something over the whole desktop, in a note they close with OK. */
    public static void tell(final String title, final String message) {
        ask(title, message, null);
    }
}
