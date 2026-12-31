/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program;

import dev.jstech.computers.api.machine.ITypedLine;
import dev.jstech.computers.dialup.DialUpState;
import dev.jstech.computers.internet.Firewall;
import dev.jstech.computers.internet.FirewallTags;
import dev.jstech.computers.os.journal.MachineJournal;
import dev.jstech.computers.os.service.ServiceTable;
import dev.jstech.computers.internet.Hostnames;
import dev.jstech.computers.operation.payload.SetupProgressPayload;
import dev.jstech.computers.operation.payload.WireLine;
import dev.jstech.computers.os.PackageManagerKind;
import dev.jstech.computers.os.defrag.MachineDefrag;
import dev.jstech.computers.os.sunray.SunRayRegistry;
import dev.jstech.computers.os.install.InstallerFlow;
import dev.jstech.computers.os.install.SetupJob;
import dev.jstech.computers.os.parts.InstalledCopy;
import dev.jstech.computers.os.parts.SetupChoice;
import dev.jstech.computers.os.proc.ProcessFigures;
import dev.jstech.computers.os.virt.GuestKey;
import dev.jstech.computers.os.work.MachineActivity;
import dev.jstech.computers.os.work.MachineMeter;
import dev.jstech.computers.program.install.LiveInstallState;
import dev.jstech.computers.program.job.JobStorage;
import dev.jstech.computers.program.job.MachineJobs;
import dev.jstech.computers.teracoin.AutoPrints;
import dev.jstech.computers.teracoin.LightkeepClient;
import dev.jstech.computers.teracoin.MinerSettings;
import dev.jstech.computers.teracoin.TeracoinNbt;
import dev.jstech.core.id.StableNames;
import dev.jstech.core.text.LongText;
import dev.jstech.core.text.TextTags;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import org.jetbrains.annotations.Nullable;

/**
 * The per-computer state behind the machine's prompt and desktop, held on the host BlockEntity and saved with its
 * NBT: the command history (so it survives closing the prompt or the Monitor, and a world reload), the programs
 * installed on the computer, the work it does on its own, and its settings.
 *
 * <p>The installed programs are the heart of it and are asked of it directly; they are kept by
 * {@link InstalledPrograms}. Where the shells stand is {@link ShellLocations}, how the desktop is laid out is
 * {@link DesktopLayout}, and how the settings are saved is {@link SettingsStorage}.
 */
public final class ComputerConsoleState {

    private final Deque<String> history = new ArrayDeque<>();
    private final InstalledPrograms programs = new InstalledPrograms();
    /**
     * The work this machine does with nobody at it: lines left running and lines to be run at an hour.
     *
     * <p>They belong to the computer and not to whoever typed them, so they go with it through a save and
     * carry on while the player is away, which is the whole reason for having them.
     */
    private final MachineJobs jobs = new MachineJobs();
    private final ComputerSettings settings = new ComputerSettings();
    private final ShellLocations locations = new ShellLocations();
    /*
     * Told when this system's hostname, guests or zones change, which the network its machine is on keeps an index of;
     * nobody for a console no machine holds (a disk's tooltip, a manual's picture).
     */
    private Runnable identityWatcher = () -> { };
    /* Who is told of a program put on this system or taken off it, by its id: the machine holding it, or nobody. */
    private BiConsumer<String, Boolean> programWatcher = (program, installed) -> { };
    /*
     * MC-DOS mode: asked for by Frames 95's Shut Down, taken by the next boot, which then comes up at the prompt
     * rather than the desktop until the machine starts again. Kept in memory, as a real one kept it for one start.
     */
    private boolean dosModeAsked;
    private boolean dosMode;
    /* Whether a greeter has been logged in through since the machine last started; in memory, as a login is. */
    private boolean greeted;
    /*
     * The run's process bookkeeping, in memory as a running system's is: the priority each process was given, the
     * roster processes ended since the machine started, and until when its network is down after the process keeping
     * it was ended (Long.MAX_VALUE for until it is started again).
     */
    private final Map<Integer, ProcessFigures.Priority> priorities = new HashMap<>();
    /* What the last command of each terminal ended with, for the ones that did not work; not saved. */
    private final Map<Integer, Integer> exitStatuses = new HashMap<>();
    private final Set<String> endedProcesses = new HashSet<>();
    /* The number each window's program goes by in this run, by the window's key, the first one of it opened first. */
    private final Map<String, List<Integer>> windowNumbers = new HashMap<>();
    private int nextWindowNumber;
    private long networkDownUntil;
    /* Who has each shared folder mounted, and since which tick, as an NFS server's mount table keeps it for the run. */
    private final Map<String, Map<String, Long>> mounts = new HashMap<>();
    /* The Sun Ray units that spoke to this server and the sessions it keeps under their cards, for the run. */
    private final SunRayRegistry sunRays = new SunRayRegistry();
    /* What its disk, its line and its graphics card really move, which its system monitors show, for the run. */
    private final MachineMeter meter = new MachineMeter();
    private final DesktopLayout desktop = new DesktopLayout();
    /** Soundfoundry's playlist and how it plays, which go on with the screen closed. */
    private final SoundfoundryState soundfoundry = new SoundfoundryState();
    /*
     * Its terminals, its own prompt and one for each terminal window of its desktop, each with what runs in front of
     * it, a fetch, an unpack, a compile, what was printed on it and where its session goes.
     */
    private final MachineTerminals terminals = new MachineTerminals();
    private String computerName = "";
    /* The hostname set in the system, kept with it on its disk as /etc/hostname is; empty means automatic. */
    private String chosenHostname = "";
    /* The system's firewall, kept with it on its disk as its rules files are. */
    private Firewall firewall = Firewall.OPEN;
    /* The programs it runs as services, kept with it as its unit files are. */
    private final ServiceTable services = new ServiceTable();
    /* What happened on the machine from one start to the next, kept with the system as its logs are. */
    private final MachineJournal journal = new MachineJournal();
    /* The other networks whose certificate authorities it trusts, by their ids, kept as its trust store is. */
    private final Set<String> trustedAuthorities = new LinkedHashSet<>();
    /* Its dial-up connections and how its modem answers, kept as its dialer's settings are. */
    private final DialUpState dialUp = new DialUpState();
    /**
     * Which run of this machine is on the glass, counted up every time the machine starts over.
     *
     * <p>What a terminal has printed belongs to the run of the machine that printed it. A restart ends that
     * run, and the lines from before it are not the new system's: a machine that had an installation typed
     * into it came up showing the whole installation, and a disk swapped for a blank one came up showing the
     * session of the disk that had been taken out.
     *
     * <p>Deliberately not saved. A machine reloaded from disk is a machine whose terminal nobody is looking
     * at, and counting from zero again only means the first terminal opened after a reload starts clean.
     */
    private long session;
    /*
     * The run of the machine in which MC-DOS's PRINT put its resident part in memory, or -1: a restart takes it
     * out again, so the first PRINT of the next run installs it afresh. Not saved, as the run is not.
     */
    private long printResident = -1L;
    /*
     * The program being set up right now, if any. One at a time: a machine installs one thing and
     * then the next, and a second request while one runs is told the machine is busy.
     */
    @Nullable
    private SetupJob setup;
    /* What was last said of a setup, how far it is or how it ended; null before the first since the machine started. */
    @Nullable
    private SetupProgressPayload setupTold;
    /* The line of a program that follows that setup, or null when nobody does; neither this nor the next is saved. */
    @Nullable
    private LineRun setupRun;
    /* The terminal the setup was asked for in, which it keeps as a package manager would: its own prompt when none. */
    private int setupTerminal;
    /* The machine's Defrag: the pass under way, the last one's end and the weekly schedule. Saved. */
    private final MachineDefrag defrag = new MachineDefrag();
    /* The machine's Teracoin miner: the address it pays, its pool and whether it runs in the background. Saved. */
    private final MinerSettings miner = new MinerSettings();
    /* The machine's Lightkeep, Ethera's validator client: whether it runs is saved, its keys are found again. */
    private final LightkeepClient lightkeep = new LightkeepClient();
    /* Its wallets that print by themselves on a 3D printer, each one item, a printer and what it keeps. Saved. */
    private final AutoPrints autoPrints = new AutoPrints();
    /*
     * A live installation medium booted on this computer (the manual Arch / Gentoo install), until it reboots
     * into the installed system. Persisted so a half-done install survives a reload.
     */
    @Nullable
    private LiveInstallState liveInstall;
    /* Whether the machine runs the Rescue Stick, and whether from the stick or from memory; persisted with it. */
    private int rescue;

    public static final int MAX_HISTORY = 100;
    /* The Rescue Stick not running, running from the stick, and running from memory. */
    private static final int RESCUE_OFF = 0;
    private static final int RESCUE_FROM_STICK = 1;
    private static final int RESCUE_IN_MEMORY = 2;
    /** How many other networks' authorities a trust store holds. */
    public static final int MOST_TRUSTED = 32;
    /** The most lines a monitor in the world is told of a terminal: a screenful. */
    public static final int GLASS_LINES = 24;
    /* How many programs' windows one run numbers before it counts them again from nought. */
    private static final int MOST_NUMBERED = 256;

    private static final StableNames<PackageManagerKind> MANAGERS = StableNames.of(PackageManagerKind.class);

    /**
     * A program written by a player and installed from the Mirror.
     *
     * <p>It is not a {@code ProgramSpec}: those are the mod's own and are registered when the game
     * starts, and there is no registering something a player wrote yesterday on a server. So the little
     * the desktop needs in order to give it an icon and run it is kept here, with the machine that
     * installed it.
     *
     * @param entry the listing to run, as a path on this machine's disk
     */
    public record Community(String name, String version, String house, String icon, String entry) {
    }

    /** The per-computer settings owned by the Settings app and the {@code config} command. */
    public ComputerSettings settings() {
        return settings;
    }

    /** The settings alone, written down, as a backup keeps them. */
    public CompoundTag settingsTag() {
        final CompoundTag tag = new CompoundTag();
        SettingsStorage.save(settings, tag);
        return tag;
    }

    /** Puts back settings written down by {@link #settingsTag}, the rest of the console as it is. */
    public void loadSettings(final CompoundTag tag) {
        SettingsStorage.load(settings, tag);
    }

    /** What Soundfoundry plays on this machine. */
    public SoundfoundryState soundfoundry() {
        return soundfoundry;
    }

    /** The work this machine does with nobody at it. */
    public MachineJobs jobs() {
        return this.jobs;
    }

    /** The machine's Teracoin miner. */
    public MinerSettings miner() {
        return this.miner;
    }

    /** The machine's Lightkeep, Ethera's validator client. */
    public LightkeepClient lightkeep() {
        return this.lightkeep;
    }

    /** Its wallets' Auto prints. */
    public AutoPrints autoPrints() {
        return this.autoPrints;
    }

    /** Where this machine's shells stand. */
    public ShellLocations locations() {
        return this.locations;
    }

    /** Asks for the next start to come up in MC-DOS mode, as Frames 95's Shut Down offers. */
    public void askDosMode() {
        this.dosModeAsked = true;
    }

    /** At a boot: takes the request, and says whether this run of the machine is in MC-DOS mode. */
    public boolean takeDosMode() {
        this.dosMode = this.dosModeAsked;
        this.dosModeAsked = false;
        return this.dosMode;
    }

    /** Whether this run of the machine came up in MC-DOS mode. */
    public boolean dosMode() {
        return this.dosMode;
    }

    /** Whether the greeter has been logged in through since the machine last started. */
    public boolean greeted() {
        return this.greeted;
    }

    /** Marks the greeter logged in through, or (at a start) not yet. */
    public void setGreeted(final boolean done) {
        this.greeted = done;
    }

    /** The priority a task manager gave the process numbered {@code pid}, normal when none. */
    public ProcessFigures.Priority priorityOf(final int pid) {
        return priorities.getOrDefault(pid, ProcessFigures.Priority.NORMAL);
    }

    /** Gives that process a priority, as Set priority or renice does. */
    public void setPriority(final int pid, final ProcessFigures.Priority priority) {
        if (priority == ProcessFigures.Priority.NORMAL) {
            priorities.remove(pid);
        } else {
            priorities.put(pid, priority);
        }
    }

    /** Whether the roster process of that image was ended this run. */
    public boolean processEnded(final String image) {
        return endedProcesses.contains(image);
    }

    /** Ends a roster process for the rest of the run, or brings it back when it is started again. */
    public void setProcessEnded(final String image, final boolean ended) {
        if (ended) {
            endedProcesses.add(image);
        } else {
            endedProcesses.remove(image);
        }
    }

    /** Whether the machine's network is down at {@code now}, the process keeping it having been ended. */
    public boolean networkDown(final long now) {
        return now < networkDownUntil;
    }

    /** Takes the network down until {@code until}, or brings it back with 0. */
    public void setNetworkDownUntil(final long until) {
        this.networkDownUntil = until;
    }

    /** A start begins a fresh run: no priorities, nothing ended, the network up, nobody mounting its shares. */
    public void startRun() {
        priorities.clear();
        endedProcesses.clear();
        networkDownUntil = 0L;
        mounts.clear();
        sunRays.clear();
    }

    /** What the machine's disk, line and graphics card move, a second at a time ({@link MachineActivity}). */
    public MachineMeter meter() {
        return meter;
    }

    /** The Sun Ray units and sessions this machine serves, as a Sun Ray server. */
    public SunRayRegistry sunRays() {
        return sunRays;
    }

    /** That {@code host} reached the folder this machine shares at {@code path}, at tick {@code now}. */
    public void noteMount(final String path, final String host, final long now) {
        mounts.computeIfAbsent(path, any -> new HashMap<>()).putIfAbsent(host, now);
    }

    /** Who has the folder at {@code path} mounted this run, each with the tick they first reached it. */
    public Map<String, Long> mountsOf(final String path) {
        return Map.copyOf(mounts.getOrDefault(path, Map.of()));
    }

    /** How this machine's desktop is laid out. */
    public DesktopLayout desktop() {
        return this.desktop;
    }

    /** The command history, oldest first. */
    public List<String> history() {
        return new ArrayList<>(history);
    }

    /** Appends a command, de-duplicating so a repeated command moves to the end, capped at {@link #MAX_HISTORY}. */
    public void pushHistory(final String line) {
        if (line == null || line.isBlank()) {
            return;
        }
        history.remove(line);
        history.addLast(line);
        while (history.size() > MAX_HISTORY) {
            history.removeFirst();
        }
    }

    public Set<String> installed() {
        return programs.installed();
    }

    public boolean isInstalled(final String programId) {
        return programs.isInstalled(programId);
    }

    /** Installs a program by id; returns false if it was already installed. A fresh copy is a package. */
    public boolean install(final String programId) {
        final boolean installed = programs.install(programId);
        if (installed) {
            programWatcher.accept(programId, true);
        }
        return installed;
    }

    /**
     * Installs a program a person asked for, which the Start menu marks as new until it is started; one that came
     * with the machine or its system is no news to anybody and goes in with {@link #install}.
     */
    public boolean installNew(final String programId) {
        final boolean installed = install(programId);
        if (installed) {
            settings.startUse().installed(programId);
        }
        return installed;
    }

    public boolean uninstall(final String programId) {
        final boolean removed = programs.uninstall(programId);
        if (removed) {
            settings.startUse().removed(programId);
            programWatcher.accept(programId, false);
        }
        return removed;
    }

    /** How that program was set up here: the parts it went without, its folder and what it takes on the disk. */
    public InstalledCopy copyOf(final String programId) {
        return programs.copyOf(programId);
    }

    /** Writes down how an installed program was set up; one that is not installed is not recorded. */
    public void keepCopy(final String programId, final InstalledCopy copy) {
        programs.keepCopy(programId, copy);
    }

    /** What the programs set up here take on the disk together, in megabytes. */
    public int programsMb() {
        return programs.sizeMb();
    }

    /** The version a package was installed at, or {@code ""} when it predates version tracking. */
    public String installedVersion(final String programId) {
        return programs.version(programId);
    }

    public void setInstalledVersion(final String programId, final String version) {
        programs.setVersion(programId, version);
    }

    /**
     * Every installed package behind the version this build ships for it, each against its own version: a
     * version is part of a program's face, so an update brings each one up to what this build of it is.
     */
    public List<String> outdatedPackages() {
        return programs.outdated();
    }

    /** Whether that installed program was built on this machine from source. */
    public boolean builtFromSource(final String programId) {
        return programs.builtFromSource(programId);
    }

    /** Every installed program built on this machine from source. */
    public Set<String> builtFromSource() {
        return programs.builtFromSource();
    }

    /** Records that an installed program was built here from source; a program not installed is not recorded. */
    public void markBuiltFromSource(final String programId) {
        programs.markBuiltFromSource(programId);
    }

    /** Every player-written program installed here. */
    public Collection<Community> community() {
        return programs.community();
    }

    /** One of them, or null. */
    @Nullable
    public Community communityProgram(final String name) {
        return programs.communityProgram(name);
    }

    /** Records one as installed. */
    public void addCommunity(final Community program) {
        programs.addCommunity(program);
    }

    /** Forgets one; false when it was not installed. */
    public boolean removeCommunity(final String name) {
        return programs.removeCommunity(name);
    }

    /** What the last command at the terminal being spoken for ended with, 0 when it worked or none has run. */
    public int exitStatus() {
        return this.exitStatuses.getOrDefault(AtTerminal.now(), 0);
    }

    /** Keeps what a command at the terminal being spoken for ended with. */
    public void setExitStatus(final int status) {
        if (status == 0) {
            this.exitStatuses.remove(AtTerminal.now());
        } else {
            this.exitStatuses.put(AtTerminal.now(), status);
        }
    }

    /** What the machine is setting up, or null when nothing. */
    @Nullable
    public SetupJob setup() {
        return setup;
    }

    /**
     * Starts a setup; the caller has already checked the machine can take the program. The terminal being spoken for
     * is the one that asked for it, and the machine's own prompt when no terminal did.
     */
    public void beginSetup(final SetupJob job) {
        this.setup = job;
        this.setupTerminal = AtTerminal.now();
    }

    /** The terminal the setup under way keeps until it is done, as a package manager keeps the one it was typed at. */
    public int setupTerminal() {
        return this.setupTerminal;
    }

    /** What was last said of a setup, or null when none has run since the machine started. */
    @Nullable
    public SetupProgressPayload setupTold() {
        return this.setupTold;
    }

    /** Keeps what is being said of a setup, for a window that is come back to after it was said. */
    public void setSetupTold(final SetupProgressPayload said) {
        this.setupTold = said;
    }

    /** Forgets the setup, done or cancelled. */
    public void clearSetup() {
        this.setup = null;
    }

    /** The machine's Defrag: the pass under way, the last one's end and the weekly schedule. */
    public MachineDefrag defrag() {
        return defrag;
    }

    /** The live installation in progress, or null when the computer is not booted from a live medium. */
    @Nullable
    public LiveInstallState liveInstall() {
        return liveInstall;
    }

    /** Boots a live medium: starts a fresh manual installation of the given distribution. */
    public void startLiveInstall(final LiveInstallState.Distro distro) {
        startLiveInstall(distro, false);
    }

    /** The same, from the medium or, with {@code overNetwork}, from the Mirror through the network boot. */
    public void startLiveInstall(final LiveInstallState.Distro distro, final boolean overNetwork) {
        this.liveInstall = new LiveInstallState(distro, overNetwork);
    }

    /** Ends the live session (the install completed, or the medium was abandoned). */
    public void clearLiveInstall() {
        this.liveInstall = null;
    }

    /**
     * Whether the machine runs the Rescue Stick (computers/docs/design/storage-devices.md): started from the stick, it
     * runs the rescue tools in place of its own system, until it is turned off, started from its disk, or the stick is
     * taken out without its system copied into memory.
     */
    public boolean rescue() {
        return this.rescue != RESCUE_OFF;
    }

    /** Whether the Rescue Stick's system was copied into memory, so the stick may come out. */
    public boolean rescueInMemory() {
        return this.rescue == RESCUE_IN_MEMORY;
    }

    /** Starts the machine from the Rescue Stick, its system read from the stick as it runs. */
    public void startRescue() {
        this.rescue = RESCUE_FROM_STICK;
    }

    /** The Rescue Stick's system is copied into memory: the stick can come out now. */
    public void rescueToMemory() {
        if (rescue()) {
            this.rescue = RESCUE_IN_MEMORY;
        }
    }

    /** Ends the rescue: the machine was turned off, started from its disk, or the stick was taken out. */
    public void endRescue() {
        this.rescue = RESCUE_OFF;
    }

    /** The machine's terminals: its own prompt and one for each terminal window of its desktop. */
    public MachineTerminals terminals() {
        return this.terminals;
    }

    /** What is running in front of the terminal being spoken for ({@link AtTerminal}), which may be nothing. */
    public TerminalForeground foreground() {
        return this.terminals.now().foreground();
    }

    /** Has {@code typed} write down what the setup under way prints from here on, and how it ends. */
    public void followSetup(final LineRun typed) {
        this.setupRun = typed;
    }

    /** Whether the setup under way is the one {@code typed} follows. */
    public boolean setupFollowedBy(final LineRun typed) {
        return this.setupRun == typed;
    }

    /** That the setup printed {@code lines}, for whoever follows it. */
    public void setupSaid(final List<WireLine> lines) {
        if (this.setupRun != null) {
            this.setupRun.lines(lines);
        }
    }

    /** That the setup is over, done or cancelled, for whoever follows it. */
    public void setupOver(final ITypedLine.End how) {
        if (this.setupRun != null) {
            this.setupRun.ended(how);
            this.setupRun = null;
        }
    }

    /**
     * Says that what stood in front of the terminal being spoken for was stopped by somebody at none of the screens
     * showing it, which are told at the next tick that the prompt is back.
     */
    public void promptBack() {
        this.terminals.now().promptBack();
    }

    /** Whether that was said of the terminal being spoken for since this was last asked. */
    public boolean takePromptBack() {
        return this.terminals.now().takePromptBack();
    }

    /** Which run of this machine is on the glass. */
    public long session() {
        return this.session;
    }

    /** Puts PRINT's resident part in memory for this run of the machine; whether it was not already there. */
    public boolean installPrint() {
        if (this.printResident == this.session) {
            return false;
        }
        this.printResident = this.session;
        return true;
    }

    /**
     * The number that window goes by in this run of the machine, given it the first time it is asked for: the
     * {@code nth} open window of the program under {@code key}, counted from nought in the order they opened.
     */
    public int windowNumber(final String key, final int nth) {
        // Windows are named by the players' games: past any real desktop's, the numbers are handed out afresh.
        if (this.windowNumbers.size() >= MOST_NUMBERED && !this.windowNumbers.containsKey(key)) {
            this.windowNumbers.clear();
            this.nextWindowNumber = 0;
        }
        final List<Integer> given = this.windowNumbers.computeIfAbsent(key, fresh -> new ArrayList<>(1));
        while (given.size() <= nth) {
            given.add(this.nextWindowNumber++);
        }
        return given.get(nth);
    }

    /** The machine started over: whatever a terminal printed belongs to the run that has just ended. */
    public void newSession() {
        this.session++;
        this.windowNumbers.clear();
        this.nextWindowNumber = 0;
        /* Whatever was running in front of its terminals went down with the machine, unfinished. */
        this.terminals.clear();
    }

    /**
     * Notes lines the terminal being spoken for printed, after a clear of its glass when {@code clear}: a line printed
     * over the last one takes its place, the way a bar grows where it stands.
     */
    public void printed(final boolean clear, final List<WireLine> lines) {
        this.terminals.now().printed(clear, lines);
    }

    /** The lines on the glass of the terminal being spoken for, oldest first, as far back as a window scrolls. */
    public List<WireLine> glass() {
        return this.terminals.now().glass();
    }

    /** The player-given computer name ({@code ""} means unset). */
    public String computerName() {
        return computerName;
    }

    /**
     * Names the computer, cut to the length a name may be.
     *
     * <p>Cut here, at the machine that keeps it, rather than only where it is typed. The name rides on
     * several packets to the screens that show it, some of which refuse a string past their own length by
     * throwing rather than by trimming, so a name that was never cut at the source would take the player's
     * desktop down instead of simply reading short.
     */
    public void setComputerName(final String name) {
        final String given = name == null ? "" : name;
        this.computerName = given.length() <= InstallerFlow.MOST_NAME_LETTERS ? given
                : given.substring(0, InstallerFlow.MOST_NAME_LETTERS);
    }

    /** The hostname set in this system, {@code ""} while it keeps the automatic one. */
    public String chosenHostname() {
        return chosenHostname;
    }

    /**
     * Sets this system's hostname; {@code ""} goes back to the automatic one. Refused, and nothing set, unless it is a
     * hostname as DNS takes it ({@link Hostnames#valid}).
     */
    public boolean setChosenHostname(final String name) {
        if (!name.isEmpty() && !Hostnames.valid(name)) {
            return false;
        }
        if (!name.equals(this.chosenHostname)) {
            this.chosenHostname = name;
            identityWatcher.run();
        }
        return true;
    }

    /** Who is told when this system's hostname, guests or zones change: the machine holding it, for its network. */
    public void watchIdentity(final Runnable watcher) {
        identityWatcher = watcher;
        settings.watchIdentity(watcher);
    }

    /**
     * Who is told when a program is put on this system, or taken off it: its id, and whether it is there now. What a
     * disk already carried when it was read is not told.
     */
    public void watchPrograms(final BiConsumer<String, Boolean> watcher) {
        programWatcher = watcher;
    }

    /** This system's firewall (computers/docs/design/internet.md). */
    public Firewall firewall() {
        return firewall;
    }

    /** Sets this system's firewall, as its own tools write it. */
    public void setFirewall(final Firewall now) {
        this.firewall = now == null ? Firewall.OPEN : now;
    }

    /** The programs this system runs as services (computers/docs/design/internet.md). */
    public ServiceTable services() {
        return services;
    }

    /** What happened on the machine since this system was put on it. */
    public MachineJournal journal() {
        return journal;
    }

    /**
     * Whether this system trusts the certificate authority of the network {@code network} (its id), added to its trust
     * store; its own network's it trusts whatever the store holds (computers/docs/design/internet.md).
     */
    public boolean trustsAuthority(final String network) {
        return trustedAuthorities.contains(network);
    }

    /** Adds the authority of the network {@code network} to the trust store; false when it was there already. */
    public boolean trustAuthority(final String network) {
        return trustedAuthorities.size() < MOST_TRUSTED && trustedAuthorities.add(network);
    }

    /** The networks whose authorities the trust store holds, in the order they were added. */
    public List<String> trustedAuthorities() {
        return List.copyOf(trustedAuthorities);
    }

    /** This system's dial-up connections and how its modem answers (computers/docs/design/internet.md). */
    public DialUpState dialUp() {
        return dialUp;
    }

    /**
     * The packed position of the machine the terminal being spoken for has a session on, or null when its shell is this
     * machine's own.
     */
    @Nullable
    public Long sshTarget() {
        final MachineTerminal.Far far = this.terminals.now().far();
        return far == null ? null : far.target();
    }

    public void setSshTarget(@Nullable final Long packedPos) {
        setSshTarget(packedPos, -1, null);
    }

    /**
     * Connects this session to the machine at {@code packedPos}: to its server in row {@code slot} when it is a rack
     * (-1 for a machine of its own), and inside it to its guest {@code guest} (null for the machine itself).
     */
    public void setSshTarget(@Nullable final Long packedPos, final int slot, @Nullable final GuestKey guest) {
        setSshTarget(packedPos, slot, guest, null);
    }

    /** The same, on the federated network {@code across}; null for a machine of this one's own network. */
    public void setSshTarget(@Nullable final Long packedPos, final int slot, @Nullable final GuestKey guest,
                             @Nullable final NetworkUuid across) {
        this.terminals.now().setFar(packedPos == null ? null
                : new MachineTerminal.Far(packedPos, slot, guest, across));
    }

    /** The federated network the machine this session reaches is on, null for one of this machine's own or none. */
    @Nullable
    public NetworkUuid sshNetwork() {
        final MachineTerminal.Far far = this.terminals.now().far();
        return far == null ? null : far.across();
    }

    /** The row of the rack's server the session reaches, -1 for a machine of its own or none. */
    public int sshSlot() {
        final MachineTerminal.Far far = this.terminals.now().far();
        return far == null ? -1 : far.slot();
    }

    /** The guest the session reaches inside its machine, null for the machine itself or none. */
    @Nullable
    public GuestKey sshGuest() {
        final MachineTerminal.Far far = this.terminals.now().far();
        return far == null ? null : far.guest();
    }

    /**
     * Closes a session whose far end no longer answers, as the line typed into it finds out: that line was meant for
     * the other machine, so the shell it comes back to drops it and says so ({@link #takeLostSession}).
     */
    public void loseSession() {
        this.terminals.now().loseFar();
    }

    /** Whether the line about to be run was typed into a session that has just been lost; asking takes it back. */
    public boolean takeLostSession() {
        return this.terminals.now().takeLostFar();
    }

    /**
     * Erases everything the software layer remembered, because the disk it conceptually lived on was just
     * formatted: command history, where the shells stood, installed programs, and any builds. The next system
     * starts from a genuinely clean console.
     */
    public void wipeSoftware() {
        history.clear();
        locations.clear();
        // What a player installed from the Mirror, which version of each program, and which were built here, were
        // on that disk too.
        programs.clear();
        // Whatever was being built went with the system it was being built for.
        terminals.clear();
        // A setup half done was installing onto the system that is gone; finishing it would put a program on the
        // freshly formatted one.
        setup = null;
        // And the playlist named songs on that disk.
        final CompoundTag nothing = new CompoundTag();
        SoundfoundryStorage.load(soundfoundry, nothing);
        /*
         * What the system knew of its network was in files of that disk too: its hostname, the rules of its firewall,
         * the services installed on it, the authorities it trusted, its dialer's settings and the folders it shared.
         */
        setChosenHostname("");
        firewall = Firewall.OPEN;
        services.load(nothing);
        journal.clear();
        trustedAuthorities.clear();
        dialUp.load(nothing);
        settings.setShares(List.of());
    }

    public void save(final CompoundTag tag) {
        final ListTag historyTag = new ListTag();
        for (final String line : history) {
            historyTag.add(StringTag.valueOf(line));
        }
        tag.put("History", historyTag);
        JobStorage.save(this.jobs, tag);
        if (setup != null) {
            // A setup half done goes with the machine, so the world coming back finds it still copying.
            final CompoundTag job = new CompoundTag();
            job.putString("Program", setup.programId());
            job.putString("Name", setup.name());
            job.putString("House", setup.house());
            job.putInt("SizeMb", setup.sizeMb());
            job.put("Source", TextTags.write(setup.source()));
            job.putBoolean("Removing", setup.removing());
            job.putInt("Total", setup.ticksTotal());
            job.putInt("Left", setup.ticksLeft());
            job.putString("Via", setup.manager().serializedName());
            job.putString("Package", setup.packageName());
            final SetupChoice choice = setup.choice();
            if (choice != null) {
                final ListTag parts = new ListTag();
                choice.parts().forEach(part -> parts.add(StringTag.valueOf(part)));
                job.put("Parts", parts);
                job.putString("Folder", choice.folder());
            }
            if (setupTerminal != AtTerminal.PROMPT) {
                job.putInt("Terminal", setupTerminal);
            }
            tag.put("Setup", job);
        }
        programs.save(tag);
        defrag.save(tag);
        TeracoinNbt.save(miner, tag);
        if (lightkeep.running()) {
            tag.putBoolean("Lightkeep", true);
        }
        TeracoinNbt.save(autoPrints, tag);
        if (rescue != RESCUE_OFF) {
            tag.putInt("Rescue", rescue);
        }
        if (liveInstall != null) {
            LongText.put(tag, "LiveInstall", liveInstall.serialize());
        }
        final MachineTerminal prompt = terminals.at(AtTerminal.PROMPT);
        if (prompt.inUse()) {
            tag.put("Foreground", prompt.save());
        }
        final ListTag windows = terminals.save();
        if (!windows.isEmpty()) {
            tag.put("Terminals", windows);
        }
        ShellLocationTags.save(locations, terminals.windowNumbers(), tag);
        desktop.save(tag);
        if (!computerName.isEmpty()) {
            tag.putString("ComputerName", computerName);
        }
        // Written empty too: a system with none was saved while a computer's name was its hostname.
        tag.putString("Hostname", chosenHostname);
        FirewallTags.save(firewall, tag);
        services.save(tag);
        journal.save(tag);
        if (!trustedAuthorities.isEmpty()) {
            final ListTag trusted = new ListTag();
            trustedAuthorities.forEach(network -> trusted.add(StringTag.valueOf(network)));
            tag.put("TrustedCAs", trusted);
        }
        dialUp.save(tag);
        SettingsStorage.save(settings, tag);
        SoundfoundryStorage.save(soundfoundry, tag);
    }

    /**
     * Resets every field to its empty value. Defined as loading an empty tag so it can never drift from
     * {@link #load}: a field added there is reset here for free.
     */
    public void clear() {
        load(new CompoundTag());
        // A disk swapped in finds the shells at the top and talking to no machine.
        locations.clear();
        terminals.clear();
    }

    public void load(final CompoundTag tag) {
        history.clear();
        JobStorage.load(this.jobs, tag);
        for (final Tag entry : tag.getList("History", Tag.TAG_STRING)) {
            history.addLast(entry.getAsString());
        }
        // A tampered or legacy tag may hold more entries than the live cap; keep only the most recent.
        while (history.size() > MAX_HISTORY) {
            history.removeFirst();
        }
        programs.load(tag);
        defrag.load(tag);
        TeracoinNbt.load(miner, tag);
        lightkeep.setRunning(tag.getBoolean("Lightkeep"));
        TeracoinNbt.load(autoPrints, tag);
        setup = null;
        if (tag.contains("Setup")) {
            final CompoundTag job = tag.getCompound("Setup");
            setup = new SetupJob(job.getString("Program"), job.getString("Name"),
                    job.getString("House"), job.getInt("SizeMb"), TextTags.read(job.getCompound("Source")),
                    job.getBoolean("Removing"), job.getInt("Total"), job.getInt("Left"),
                    MANAGERS.find(job.getString("Via")), job.getString("Package"),
                    job.contains("Parts") ? new SetupChoice(partsOf(job), job.getString("Folder")) : null);
            setupTerminal = job.getInt("Terminal");
        }
        liveInstall = LongText.has(tag, "LiveInstall")
                ? LiveInstallState.deserialize(LongText.get(tag, "LiveInstall"))
                : null;
        rescue = Math.max(RESCUE_OFF, Math.min(RESCUE_IN_MEMORY, tag.getInt("Rescue")));
        terminals.at(AtTerminal.PROMPT).load(tag.getCompound("Foreground"));
        terminals.load(tag.getList("Terminals", Tag.TAG_COMPOUND));
        ShellLocationTags.load(locations, tag);
        desktop.load(tag);
        computerName = tag.getString("ComputerName");
        // Commands, shares and miners of a world from before hostnames were set apart go on finding it by its name.
        final String hostname = tag.contains("Hostname") ? tag.getString("Hostname")
                : Hostnames.normalize(computerName);
        chosenHostname = Hostnames.valid(hostname) ? hostname : "";
        firewall = FirewallTags.load(tag);
        services.load(tag);
        journal.load(tag);
        trustedAuthorities.clear();
        for (final Tag entry : tag.getList("TrustedCAs", Tag.TAG_STRING)) {
            if (trustedAuthorities.size() < MOST_TRUSTED) {
                trustedAuthorities.add(entry.getAsString());
            }
        }
        dialUp.load(tag);
        SettingsStorage.load(settings, tag);
        SoundfoundryStorage.load(soundfoundry, tag);
    }

    /* The parts a setup under way was asked for. */
    private static Set<String> partsOf(final CompoundTag job) {
        final Set<String> parts = new LinkedHashSet<>();
        job.getList("Parts", Tag.TAG_STRING).forEach(part -> parts.add(part.getAsString()));
        return parts;
    }
}
