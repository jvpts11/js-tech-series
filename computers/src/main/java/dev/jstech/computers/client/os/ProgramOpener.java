/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.api.JsComputersApi;
import dev.jstech.computers.gui.SettingsOutline;
import dev.jstech.computers.gui.SettingsSubject;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.SetSettingPayload;
import dev.jstech.computers.operation.payload.UiWindowPayload;
import dev.jstech.computers.os.CdeAppGroup;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.PanelStyle;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.WindowKeys;
import dev.jstech.computers.os.WrittenPaths;
import dev.jstech.computers.os.fs.FileOpeners;
import dev.jstech.computers.os.fs.FsPaths;
import dev.jstech.computers.program.Programs;
import dev.jstech.core.text.GameText;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * How the desktop opens things: a program from its launcher, its key or its name, a file in the program that opens
 * its kind or in one the player picked, a compiled program at the terminal, and the windows the machine's own
 * programs have open. Which program a kind of file belongs to is one answer, kept here, so a double-click, a pick
 * from Open with and a run from the file manager all reach the same one. A window only opens when the machine's
 * memory can hold it.
 */
final class ProgramOpener {

    private final DesktopState desktop;
    private final IHostAddress host;
    private final IHostAddress monitorPos;
    private final ResourceLocation desktopId;
    /**
     * The program chosen with Always for each extension on this machine, as the desktop listing brings it. A choice
     * made here goes in at once, before the server has sent the listing again.
     */
    private final Map<String, String> defaultApps = new HashMap<>();

    /** The windows the desktop opens by itself, whatever this desktop calls the programs they belong to. */
    static final String FILES_KEY = WindowKeys.of(Programs.FILES);
    private static final String SETTINGS_KEY = WindowKeys.of(Programs.SETTINGS);
    /** This PC's window, which on the Unix desktops is the About page that renames the computer. */
    private static final String THIS_PC_KEY = "jsc:this_pc";
    private static final String EDITOR_KEY =
            WindowKeys.of(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, FileOpeners.EDITOR));
    /*
     * The programs a file opened while they are up goes to the window of: the Media Player, which keeps one playlist
     * and one song for the machine, so a second window showed the same song with none of what was asked, and the
     * studios, which put each file on a tab of its own. Every other program opens a window to a file.
     */
    private static final Set<String> ONE_WINDOW = Set.of(Programs.MEDIA_PLAYER.getPath(), "virtual_studio",
            "virtual_studio_code", "exposure");
    /*
     * The programs that show one thing of the machine or of its network, so they have one window: asked for again,
     * from Start, an icon or a prompt, that window comes forward, as Settings and the Task Manager do on a real one.
     */
    private static final Set<String> ALONE = Stream.of("settings", "system_properties", "task_manager",
            "device_manager", "frames_firewall", "frames_services", "event_viewer", "quince_console", "borderlink",
            "gateway_manager", "network_manager", "cluster_manager", "neural_manager", "contraption_manager",
            "mirror_server", "storage_insights", "messenger", "media_player", "qtunes", "soundfoundry",
            "quince_store", "droidix_store", "droidix_network", "software_manager", "software_sources",
            "update_manager", "mining_panel", "staking_panel", "shop_manager", "nerdbench", "weather", "your_phone",
            "printers").map(name -> WindowKeys.of(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, name)))
            .collect(Collectors.toUnmodifiableSet());

    ProgramOpener(final DesktopState desktop, final IHostAddress host, final IHostAddress monitorPos,
                  final ResourceLocation desktopId) {
        this.desktop = desktop;
        this.host = host;
        this.monitorPos = monitorPos;
        this.desktopId = desktopId;
    }

    /** What a program is called, for a menu that offers it by id. */
    static String openerName(final String programId) {
        final DesktopState up = DesktopScreen.current();
        final ProgramSpec spec = Programs.get(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, programId));
        if (spec == null) {
            return programId.equals(FileOpeners.EDITOR) ? GameText.resolve(DesktopTexts.EDITOR) : programId;
        }
        // By the name it goes by on the desktop that is up: the editor is Notepad on one and Kate on the next.
        return up != null ? up.nameOf(WindowKeys.of(spec.id())) : GameText.resolve(spec.name());
    }

    /** Takes the programs chosen with Always, as the machine's listing brings them. */
    void takeDefaults(final Map<String, String> chosen) {
        defaultApps.clear();
        defaultApps.putAll(chosen);
    }

    /** Carries out one request to open something. */
    void open(final OpenRequest request) {
        switch (request) {
            case OpenRequest.FilesAt at -> {
                if (desktop.memory().allowOpen(FILES_KEY)) {
                    openFolder(at.dir());
                }
            }
            case OpenRequest.Written written -> {
                final OsDef system = OsRegistry.getOs(desktop.osId());
                final String path = WrittenPaths.onDesktop(WrittenPaths.located(system, written.path()));
                open(written.folder() ? new OpenRequest.FilesAt(path) : new OpenRequest.OpenFile("", path));
            }
            case OpenRequest.RunAtTerminal run -> runAtTerminal(run.path());
            case OpenRequest.TypeAtTerminal typed -> typeAtTerminal(typed.lines());
            case OpenRequest.OpenFile file -> {
                if (file.programId().isEmpty()) {
                    openFile(file.path());
                } else {
                    openIn(file.programId(), file.path());
                }
            }
            case OpenRequest.ChooseOpener choose -> chooseOpener(choose.path());
            case OpenRequest.Window window -> desktop.wm().open(window.key(), window.app().get());
            case OpenRequest.Properties properties -> {
                // A desktop icon's Properties: the file manager on the desktop's folder shows the window.
                if (desktop.memory().allowOpen(FILES_KEY)) {
                    final FilesApp files = new FilesApp(host, desktopId.getPath(), desktop.deskDir(), monitorPos);
                    files.showPropertiesFor(FsPaths.fileName(properties.path()));
                    desktop.wm().open(FILES_KEY, files);
                }
            }
            case OpenRequest.Program program -> {
                // By its window key, or by the name a player typed for it at a shell.
                final String key = desktop.keyFor(program.key());
                if (broughtForward(key)) {
                    return;
                }
                // Asked for on this game, by the player or a program they run, so it runs for this player.
                final IDesktopApp app = openedByHand(key);
                if (app != null && desktop.memory().allowOpen(key)) {
                    desktop.wm().open(key, app);
                } else if (app != null) {
                    // Made and refused: closed at once, so what it said it was waiting for forgets it.
                    app.onClosed();
                }
            }
        }
    }

    /** Opens, redraws or takes away a window one of the machine's Σ# programs has. */
    void acceptProgramWindow(final UiWindowPayload payload) {
        if (!payload.hostPos().equals(host)) {
            return;
        }
        final String key = SigmaWindowApp.keyFor(payload.program(), payload.window());
        final List<DesktopWindow> windows = desktop.wm().all();
        // The phone app a studio started shows inside that studio's emulator, not as a window of the desktop.
        for (final DesktopWindow open : windows) {
            if (open.app() instanceof VirtualStudioApp studio && studio.takeWindow(payload)) {
                return;
            }
        }
        for (final DesktopWindow open : windows) {
            if (open.appKey().equals(key) && open.app() instanceof SigmaWindowApp app) {
                if (payload.open()) {
                    app.accept(payload);
                } else {
                    // The program closed it: the window goes, with its dialogs, without telling the program again.
                    app.closedByProgram();
                    desktop.wm().close(open);
                }
                return;
            }
        }
        if (payload.open()) {
            desktop.wm().open(key, new SigmaWindowApp(host, payload));
        }
    }

    /** Starts a launcher: a program with a window opens it; a player's own program runs at the terminal. */
    void run(final Launcher launcher) {
        if (!launcher.runs().isEmpty()) {
            StartHabits.started(host, launcher.key());
            DesktopRequests.open(new OpenRequest.RunAtTerminal(launcher.runs()));
            return;
        }
        // Its executable deleted, a program no longer opens: its icon says it cannot find the file, as a system did.
        if (launcher.programId() != null && desktop.programGone(launcher.programId())) {
            desktop.notices().showError(launcher.label(), GameText.resolve(DesktopTexts.CANNOT_FIND.with(
                    launcher.label())));
            return;
        }
        if (broughtForward(launcher.key())) {
            StartHabits.started(host, launcher.key());
            return;
        }
        if (desktop.memory().allowOpen(launcher.key())) {
            StartHabits.started(host, launcher.key());
            // A program with no window of its own (the live medium's installer, which hands the machine over) is none.
            final IDesktopApp app = AddonDesktopApp.byHand(launcher.factory());
            if (app != null) {
                desktop.wm().open(launcher.key(), app);
            }
        }
    }

    /** Runs the launcher known by {@code key}, when the desktop has one. */
    void runKeyed(final String key) {
        final Launcher launcher = desktop.catalogue().byKey(key);
        if (launcher != null) {
            run(launcher);
        }
    }

    /**
     * Opens that program's window on this desktop, if this machine has it at all: by its whole id, which is what
     * tells two mods' programs of one name apart, or by its path alone, as this mod names its own.
     */
    void startProgram(final String program) {
        final boolean whole = program.indexOf(':') >= 0;
        final ResourceLocation id = ResourceLocation.tryParse(whole ? program : JsComputers.MODID + ":" + program);
        if (id == null) {
            return;
        }
        Launcher launcher = desktop.catalogue().find(l -> id.equals(l.programId()) && l.factory() != null);
        if (launcher == null && !whole) {
            launcher = desktop.catalogue().find(l -> l.programId() != null && l.programId().getPath().equals(program)
                    && l.factory() != null);
        }
        if (launcher != null) {
            if (!broughtForward(launcher.key())) {
                desktop.wm().open(launcher.key(), AddonDesktopApp.byHand(launcher.factory()));
            }
            return;
        }
        // A program this desktop lists no launcher for, the Task Manager among them, opens by its window's key.
        openOrFocus(WindowKeys.of(id));
    }

    /**
     * Makes a program's window from its key, for restoring a session and for opening by key. The welcome, CDE's
     * Application Manager and the trash have no launcher of their own; a program the desktop shows no launcher for
     * (the Task Manager, or one a file opens in) still opens, and still comes back with the session, by the id its
     * window goes by. Null when nothing answers to the key.
     */
    @Nullable
    IDesktopApp factoryFor(final String key) {
        if (WelcomeApp.KEY.equals(key)) {
            // Its look says which shape it takes, and so how much room it opens with.
            final WelcomeApp welcome = new WelcomeApp(host);
            welcome.applySkin(desktop.prefs().skin());
            return welcome;
        }
        // One thing to set in a window of its own, as the oldest systems open each icon of their settings.
        if (key.startsWith(SettingsSheetApp.KEY)) {
            return new SettingsSheetApp(host, monitorPos, desktopId, key.substring(SettingsSheetApp.KEY.length()));
        }
        if (desktop.panelStyle() == PanelStyle.CDE && ApplicationManagerApp.owns(key)) {
            return new ApplicationManagerApp(ApplicationManagerApp.groupOf(key));
        }
        if (WindowKeys.TRASH.equals(key)) {
            return desktop.trash().window();
        }
        final Launcher launcher = desktop.catalogue().find(l -> l.key().equals(key) && l.factory() != null);
        if (launcher != null) {
            return launcher.factory().get();
        }
        final ResourceLocation id = ResourceLocation.tryParse(key);
        ProgramClient.IDesktopAppFactory factory = id == null ? null : ProgramClient.factory(id);
        // One of several windows of a kind, as a Messenger's conversations are, goes by the kind and its own mark.
        final int mark = id == null ? -1 : id.getPath().lastIndexOf('/');
        if (factory == null && mark > 0) {
            factory = ProgramClient.factory(id.withPath(path -> path.substring(0, mark)));
        }
        return factory == null ? null : factory.create(host, monitorPos, desktopId);
    }

    /** The same, opened by the player's own hand: a program a mod wrote runs for this player. */
    @Nullable
    IDesktopApp openedByHand(final String key) {
        return AddonDesktopApp.byHand(() -> factoryFor(key));
    }

    /* Whether a program that has one window has it up already, which then comes forward instead of a second one. */
    private boolean broughtForward(final String key) {
        final DesktopWindow open = ALONE.contains(key) ? desktop.windowFor(key) : null;
        if (open == null) {
            return false;
        }
        desktop.wm().focus(open);
        return true;
    }

    /** Opens that window, or brings it forward when one of that key is already up. */
    void openOnce(final String key, final Supplier<IDesktopApp> make) {
        final DesktopWindow open = desktop.windowFor(key);
        if (open != null) {
            desktop.wm().focus(open);
            return;
        }
        // Opened by the player's own hand, so a program a mod wrote runs for this player.
        final IDesktopApp app = AddonDesktopApp.byHand(make);
        app.applySkin(desktop.prefs().skin());
        desktop.wm().open(key, app);
    }

    /** Brings the window of that key forward, or opens it by its key when the memory can hold it. */
    void openOrFocus(final String key) {
        for (final DesktopWindow w : desktop.wm().all()) {
            if (!w.dialog() && w.appKey().equals(key)) {
                desktop.wm().focus(w);
                return;
            }
        }
        final IDesktopApp app = openedByHand(key);
        if (app != null && desktop.memory().allowOpen(key)) {
            app.applySkin(desktop.prefs().skin());
            desktop.wm().open(key, app);
        } else if (app != null) {
            // Made and refused: closed at once, so what it said it was waiting for forgets it.
            app.onClosed();
        }
    }

    /**
     * Opens what a notice is about: a program's window, or a conversation of the Messenger, which on a desktop that
     * keeps them in one window is shown in that one.
     */
    void openFromNotice(final String key) {
        if (key.startsWith(MessengerApp.TALK_KEY)) {
            openOrFocus(MessengerApp.KEY);
            for (final DesktopWindow w : List.copyOf(desktop.wm().all())) {
                if (w.app() instanceof MessengerApp messenger) {
                    messenger.openTalkOf(key);
                    return;
                }
            }
            return;
        }
        openOrFocus(key);
    }

    /**
     * Opens the Task Manager, or brings it forward when it is already up. It is the panel menu's destination and has
     * no launcher of its own, exactly as on the desktops this imitates.
     */
    void openTaskManager() {
        if (OsRegistry.getProgram(Programs.TASK_MANAGER) != null) {
            openOrFocus(WindowKeys.of(Programs.TASK_MANAGER));
        }
    }

    /**
     * Opens CDE's Application Manager on a group, or on the groups themselves for null, and brings the window
     * forward instead when it is already up: one window for each, however often it is asked for.
     */
    void openApplicationManager(@Nullable final CdeAppGroup group) {
        openOnce(ApplicationManagerApp.keyOf(group), () -> new ApplicationManagerApp(group));
    }

    /** Opens a file manager at that folder, as a window of the file manager this desktop has. */
    void openFolder(final String dir) {
        desktop.wm().open(FILES_KEY, new FilesApp(host, desktopId.getPath(), dir, monitorPos));
    }

    /** Opens a file manager with its search ready to be typed into, as a menu's Search does. */
    void openSearch() {
        openSearch("");
    }

    /** The same looking for {@code words} already. */
    void openSearch(final String words) {
        if (desktop.memory().allowOpen(FILES_KEY)) {
            final FilesApp files = new FilesApp(host, desktopId.getPath(), "", monitorPos);
            desktop.wm().open(FILES_KEY, files);
            files.startSearching(words);
        }
    }

    /**
     * Opens the settings on a subject, the way a menu entry names what it changes rather than the program: the page of
     * the window, or the sheet of tabs that subject is on where the system opens each thing apart.
     */
    void openSettingsPage(final SettingsSubject subject) {
        final SettingsApp settings = new SettingsApp(host, monitorPos, desktopId);
        final SettingsOutline.Entry entry = settings.outline().holding(subject);
        if (settings.opensSheets() && entry != null) {
            settings.onClosed();
            final String key = SettingsSheetApp.keyOf(entry, settings.outline());
            if (desktop.memory().allowOpen(key)) {
                final IDesktopApp sheet = factoryFor(key);
                if (sheet != null) {
                    desktop.wm().open(key, sheet instanceof SettingsSheetApp tabs ? tabs.showTab(subject) : sheet);
                }
            }
            return;
        }
        if (desktop.memory().allowOpen(SETTINGS_KEY)) {
            desktop.wm().open(SETTINGS_KEY, settings.showPage(subject));
        }
    }

    /**
     * Opens Rename this computer where this desktop keeps the computer's names (computers/docs/design/internet.md):
     * Settings' System page on a Frames, as Frames 10 has its Rename this PC there, and on ChromoOS, which has no
     * program about the machine; and the About page elsewhere.
     */
    void renameComputer() {
        if (desktop.prefs().skin().frames() || desktop.panelStyle() == PanelStyle.CHROMO) {
            if (desktop.memory().allowOpen(SETTINGS_KEY)) {
                desktop.wm().open(SETTINGS_KEY, new SettingsApp(host, monitorPos, desktopId)
                        .showPage(SettingsSubject.SYSTEM).renameWhenReady());
            }
            return;
        }
        final IDesktopApp app = factoryFor(THIS_PC_KEY);
        if (app instanceof ThisPcApp thisPc) {
            thisPc.renameWhenReady();
        }
        if (app != null) {
            desktop.wm().open(THIS_PC_KEY, app);
        }
    }

    /**
     * Opens a file the way a double-click does: in the program chosen with Always for its extension on this
     * computer, else in the one that opens its kind. A file of a kind nothing here knows, and that no language runs,
     * asks the player which program to use.
     */
    void openFile(final String path) {
        final String program = openerOf(path);
        // What was opened heads the recent documents, however it opens; a program is started, not opened.
        if (!program.equals(FileOpeners.RUNTIME) && !runsAsProgram(path)) {
            StartHabits.opened(host, path);
        }
        if (program.isEmpty() && FileOpeners.isUnknownKind(path) && !runsAsProgram(path)) {
            chooseOpener(path);
            return;
        }
        openIn(program, path);
    }

    /** The program a file opens in: the one chosen with Always for its extension, else its kind's; empty for none. */
    String openerOf(final String path) {
        return FileOpeners.defaultFor(path, desktop.catalogue().installed(), defaultApps);
    }

    /**
     * Asks the player which program opens a file, with the Open with chooser over the whole desktop. Always makes the
     * choice this computer's program for the file's extension, written down on the machine.
     */
    void chooseOpener(final String path) {
        final List<String> installed = desktop.catalogue().installed();
        final List<String> programs = FileOpeners.choices(path, installed);
        if (programs.isEmpty()) {
            cannotOpen(path);
            return;
        }
        final String extension = FileOpeners.extensionOf(path);
        final String current = FileOpeners.defaultFor(path, installed, defaultApps);
        final String opener = current.isEmpty() ? "" : openerName(current);
        final String iconSet = desktop.prefs().skin().iconSet();
        desktop.notices().show(new OpenWithPopup(path, extension, programs, opener, iconSet, desktop.textFont(),
                (program, always) -> {
                    if (always) {
                        defaultApps.put(extension, program);
                        PacketDistributor.sendToServer(
                                new SetSettingPayload(host, "defaultapp:" + extension, program));
                    }
                    openIn(program, path);
                }));
    }

    /** Opens a file in a named program, or says why it cannot be opened at all. */
    void openIn(final String programId, final String path) {
        if (programId.isEmpty()) {
            /*
             * Nothing here claims the kind, but a language an addon brought may: its compiled programs have an
             * extension of their own, and opening one of those means running it.
             */
            if (runsAsProgram(path)) {
                runAtTerminal(path);
                return;
            }
            cannotOpen(path);
            return;
        }
        if (programId.equals(FileOpeners.EDITOR)) {
            final EditorApp editor = new EditorApp(host, desktopId);
            desktop.wm().open(EDITOR_KEY, editor);
            editor.openFile(path);
            return;
        }
        if (programId.equals(FileOpeners.RUNTIME)) {
            // A compiled program is run, not read: it gets this desktop's terminal and prints into it.
            runAtTerminal(path);
            return;
        }
        if (FileOpeners.atTerminal(programId)) {
            openAtTerminal(programId, path);
            return;
        }
        final ProgramSpec spec = Programs.get(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, programId));
        final Launcher launcher = spec == null ? null : desktop.catalogue().byProgram(spec.id());
        if (launcher == null) {
            cannotOpen(path);
            return;
        }
        // A program of one window takes the file in the one already open.
        final DesktopWindow taking = ONE_WINDOW.contains(programId) ? desktop.windowFor(launcher.key()) : null;
        if (taking != null) {
            desktop.wm().focus(taking);
            taking.app().openFile(path);
            return;
        }
        final List<DesktopWindow> before = List.copyOf(desktop.wm().all());
        run(launcher);
        /*
         * The window exists once the launcher has run, so the file goes to it straight away: to that one and not to
         * another of the program's, whose own document it would take the place of. A program that opens no files
         * ignores this, which is what lets any program be picked without a special case.
         */
        for (final DesktopWindow w : desktop.wm().all()) {
            if (!w.dialog() && w.appKey().equals(launcher.key()) && !before.contains(w)) {
                w.app().openFile(path);
                return;
            }
        }
    }

    /** What this desktop calls its terminal, or an empty string when it has none installed. */
    String terminalLabel() {
        final Launcher terminal = desktop.catalogue().byProgram(Programs.COMMAND_PROMPT);
        return terminal == null ? "" : terminal.label();
    }

    /** Whether a language on this computer runs files like this one, so opening it means running it. */
    private static boolean runsAsProgram(final String path) {
        final String extension = FileOpeners.extensionOf(path);
        return !extension.isEmpty() && JsComputersApi.languages().runnerOf(extension) != null;
    }

    /** The notice for a file that no program on this machine opens. */
    private void cannotOpen(final String path) {
        desktop.notices().showBalloon(GameText.resolve(DesktopTexts.CANNOT_OPEN),
                GameText.resolve(DesktopTexts.NO_PROGRAM_OPENS.with(FsPaths.fileName(path))));
    }

    /** Runs a program at this desktop's terminal, as if the command had been typed there. */
    private void runAtTerminal(final String path) {
        final ShellApp shell = terminal();
        if (shell != null) {
            shell.runProgram(path);
        }
    }

    /*
     * Opens a file in an editor that takes a terminal: this desktop's own, or a new window of it while something has
     * the glass of the one that is up.
     */
    private void openAtTerminal(final String editor, final String path) {
        final ShellApp shell = terminal();
        if (shell == null) {
            cannotOpen(path);
            return;
        }
        if (shell.openIn(editor, path)) {
            return;
        }
        final Launcher launcher = desktop.catalogue().byProgram(Programs.COMMAND_PROMPT);
        final List<DesktopWindow> before = List.copyOf(desktop.wm().all());
        run(launcher);
        for (final DesktopWindow w : desktop.wm().all()) {
            if (!before.contains(w) && w.app() instanceof ShellApp made) {
                made.openIn(editor, path);
                return;
            }
        }
    }

    /** Types lines at this desktop's terminal, one after the other. */
    private void typeAtTerminal(final List<String> lines) {
        final ShellApp shell = terminal();
        if (shell != null) {
            shell.typeLines(lines);
        }
    }

    /**
     * This desktop's terminal window, brought forward, or opened when there is none: a program that needs the prompt
     * gets the one that is up rather than a second one beside it.
     */
    @Nullable
    private ShellApp terminal() {
        final Launcher launcher = desktop.catalogue().byProgram(Programs.COMMAND_PROMPT);
        if (launcher == null) {
            return null;
        }
        final String key = launcher.key();
        final DesktopWindow open = desktop.windowFor(key);
        if (open != null && open.app() instanceof ShellApp shell) {
            open.setMinimized(false);
            desktop.wm().bringToFront(open);
            return shell;
        }
        final IDesktopApp made = factoryFor(key);
        if (made instanceof ShellApp shell && desktop.memory().allowOpen(key)) {
            desktop.wm().open(key, shell);
            return shell;
        }
        if (made != null) {
            // Made and refused: closed at once, so what it said it was waiting for forgets it.
            made.onClosed();
        }
        return null;
    }
}
