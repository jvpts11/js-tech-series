/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program;

import dev.jstech.computers.audio.SoundOutput;
import dev.jstech.computers.notebook.PowerMode;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.QuincePartitions;
import dev.jstech.computers.os.virt.GuestVm;
import dev.jstech.computers.os.virt.ZoneDef;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import org.jetbrains.annotations.Nullable;

/**
 * The per-computer settings owned by the Settings app and the MC-DOS {@code config} command: the
 * knobs that live on the computer itself (as opposed to the computer name and wallpaper, which stay
 * on {@link ComputerConsoleState}, or the network share, which lives on the disk).
 *
 * <p>This class is pure and carries no Minecraft dependency, so its validation and the
 * {@code config}-command text can be unit-tested without the game. Persistence is done by
 * {@link ComputerConsoleState} reading and writing these plain fields; a live medium (a GPU, monitor,
 * or disk) never appears here.
 *
 * <p>All setters clamp to the documented range rather than rejecting, matching the config policy: an
 * out-of-range value is pinned to the nearest valid one, never accepted blindly.
 */
@TextHolder
public final class ComputerSettings {

    /** The most programs a panel keeps pinned; past that the panel has no room for its windows. */
    public static final int MAX_PINNED = 12;
    /** The most data the Network Interactor keeps starred on one machine. */
    public static final int MAX_FAVOURITES = 64;
    /** The longest a program's id is on a pin or a tile: as long as travels to the desktops showing the machine. */
    public static final int MOST_PROGRAM_ID = 96;
    /** The longest a data id is on a star, for the same reason. */
    public static final int MOST_DATA_ID = 128;
    /** The most items whose recipe choice one machine remembers; the oldest choice makes room past that. */
    public static final int MAX_RECIPE_CHOICES = 64;
    /** The most extensions one machine remembers a program for; the oldest choice makes room past that. */
    public static final int MAX_DEFAULT_APPS = 64;
    /** The most volumes whose letters are remembered: more than the letters there are, for volumes since gone. */
    public static final int MAX_DRIVE_LETTERS = 64;
    /** The most folders one machine opens to the others on its network. */
    public static final int MAX_SHARES = 16;
    /** The most visual effects one machine keeps switched off, far more than any system has. */
    public static final int MAX_EFFECTS_OFF = 32;
    /** The effects' speed as the system made them, in percent of their own time. */
    public static final int EFFECT_SPEED_NORMAL = 100;
    /** The slowest the effects go, in percent of their own time: eight times as long, KDE's slowest step. */
    public static final int EFFECT_SPEED_SLOWEST = 800;

    /** How many names the shell keeps on one machine, which is far more than anybody sets by hand. */
    public static final int MAX_VARIABLES = 64;
    /** The most letters the value of one of them is kept with, longer than any path or list of folders. */
    public static final int MOST_VARIABLE_LETTERS = 1024;
    /** The most programs whose memory block one classic Quince machine remembers. */
    public static final int MAX_PARTITIONS = 64;
    /** What a fresh machine pins: its file explorer. */
    public static final String DEFAULT_PINNED = "files";
    /**
     * The percentage a desktop is drawn at when its machine was told none: three quarters, the size that reads best,
     * and Quince's at the size its systems were designed at.
     */
    public static final int DEFAULT_SCALE = 75;
    public static final int QUINCE_SCALE = 100;

    /*
     * The words of the config listing around its keys and values, which are data a player types back. The listing
     * is the machine's own output, so it is written in English, the language a machine keeps what it prints in.
     */
    private static final TextKey DEFAULT_VALUE = TextKey.of("jsc.config.default_value", "%s (default)");
    private static final TextKey EFFECTS_ALL_ON = TextKey.of("jsc.config.effects_all_on", "all on");
    private static final TextKey EFFECTS_OFF = TextKey.of("jsc.config.effects_off", "%s switched off");
    private static final TextKey STARRED = TextKey.of("jsc.config.starred", "%s starred");
    private static final TextKey READ_WRITE = TextKey.of("jsc.config.read_write", "%s (read and write)");
    private static final TextKey READ_ONLY = TextKey.of("jsc.config.read_only", "%s (read only)");
    private static final TextKey REMOTE_ON =
            TextKey.of("jsc.config.remote_on", "%s (other computers may run programs here)");

    /**
     * One folder this machine opens to the others on its network.
     *
     * @param name     what the others reach it by ({@code \\host\name}): the folder's own name
     * @param path     the folder on this machine, as a DOS path ({@code C:\pub})
     * @param writable whether the others may write into it, or only read
     */
    public record Share(String name, String path, boolean writable) {

        public Share {
            name = name == null ? "" : name.trim();
            path = path == null ? "" : path.trim();
        }
    }

    /** The folders shared, in the order they were shared. */
    private final List<Share> shares = new ArrayList<>();

    /** Accent colour as an ARGB int; {@code 0} means "use the OS skin's default accent". */
    private int accent;
    /** Whether the taskbar clock shows a 12-hour time; default is 24-hour. */
    private boolean clock12h;
    /** GUI scale 1..4, or {@code 0} for automatic. */
    private int guiScale;
    /** Screen brightness 0..100. */
    private int brightness = 100;
    /** How loud the system plays its sound, 0..100; the machine's own noises (its drives, its fans) are not its. */
    private int volume = 100;
    /** Whether the system's sound is muted, which keeps the volume for when it is turned back on. */
    private boolean muted;
    /** Where the system sends its sound. */
    private SoundOutput soundOutput = SoundOutput.BOTH;
    /** The drive letter files save to by default. */
    private char defaultSaveDrive = 'C';
    /** The printer the Print dialog offers first, by its packed position; 0 for none chosen. */
    private long defaultPrinter;
    /** The session a Linux greeter last logged into ({@code jsc:kde_plasma|1}); empty for none yet. */
    private String session = "";
    /** The virtual machines this server holds, in the order they were made. */
    private final List<GuestVm> guests = new ArrayList<>();
    /** The zones this Solarix server holds, the global zone not among them. */
    private final List<ZoneDef> zones = new ArrayList<>();
    /* Told when the guests or zones change: a running one is a computer of the network its machine is on. */
    private Runnable identityWatcher = () -> { };
    /** The system this Solarix server installs on others over the network with JumpStart, empty for none. */
    private String jumpStartSystem = "";
    /** The machines, by host name, this JumpStart server installs. */
    private final List<String> jumpStartClients = new ArrayList<>();
    /** The Serviceward cluster this PK-UX server defines: its name, empty for none, and its nodes in their order. */
    private String clusterName = "";
    private final List<String> clusterNodes = new ArrayList<>();
    /** The cluster's packages: the services it keeps running on its first node that answers. */
    private final List<String> clusterPackages = new ArrayList<>();
    /**
     * Lines programs keep on the machine under a name of their own: Harborer's containers, a Helmsman cluster's nodes
     * and deployments, Framer's programs, Courier's jobs, the md arrays.
     */
    private final Map<String, List<String>> lines = new LinkedHashMap<>();
    /** Whether inserting removable media opens its folder automatically. */
    private boolean removableAutoOpen = true;
    private boolean autopilot = true;
    /** The chosen theme preset id; {@code ""} means the system default. */
    private String themePreset = "";
    /** Whether the taskbar app strip is centered (Frames 11 look) rather than left-aligned; default centered. */
    private boolean taskbarCentered = true;
    /** Whether the desktop and its programs use the dark theme (Frames 10 and 11 only); default light. */
    private boolean darkMode;
    /** How a notebook spends its battery; a machine that has none pays it no heed. */
    private PowerMode powerMode = PowerMode.BALANCED;
    /**
     * The system's own visual effects switched off on its settings page, by the names its motion profile gives them
     * ({@code minimize}, {@code menus}); every effect is on until it is switched off here.
     */
    private final Set<String> effectsOff = new TreeSet<>();
    /** How long the system's effects take against their own time, in percent: 100 as made, 0 at once. */
    private int effectSpeed = EFFECT_SPEED_NORMAL;
    /**
     * The programs pinned to the panel, by program id path ({@code files}, {@code editor}), in the order
     * they were pinned. A fresh machine pins its file explorer, the way every desktop these imitate did.
     */
    private final List<String> pinned = new ArrayList<>(List.of(DEFAULT_PINNED));
    /** Whether somebody chose them; until then the panel shows what its desktop comes with. */
    private boolean pinsChosen;
    /** The tiles of Frames 10's Start menu, in the player's order and sizes. */
    private final StartTiles startTiles = StartTiles.defaults();
    /** What the Start menu learned of who uses the machine: what each starts and opens, and what is new. */
    private final StartUse startUse = new StartUse();
    /** Default program id per lowercase file extension (e.g. {@code "txt" -> "jsc:editor"}). */
    private final Map<String, String> defaultApps = new LinkedHashMap<>();
    /**
     * The letter each volume was given, by the volume's id, as Frames remembers its mounted devices: a volume keeps
     * its letter when a partition is made or another disk goes in.
     */
    private final Map<String, String> driveLetters = new LinkedHashMap<>();
    /**
     * The data the Network Interactor keeps starred, by data id ({@code item|minecraft:iron_ingot}), in the
     * order the player starred it. Kept by the machine, so every window on it shows the same stars.
     */
    private final List<String> favourites = new ArrayList<>();
    /** The files and folders starred in its file manager, kept by the machine as its favourites are. */
    private final StarredFiles starredFiles = new StarredFiles();
    /**
     * Which recipe the player picked last for an item that more than one recipe makes, by data id: the index
     * into the recipes the network lists for it. The next craft of that item opens on the same recipe.
     */
    private final Map<String, Integer> recipeChoices = new LinkedHashMap<>();
    /**
     * The names the shell knows on this machine, by name in upper case: what a player set with {@code set} or
     * {@code export}. They belong to the machine rather than to a prompt, so a name set at a monitor is still
     * there in a window on the desktop, in a session opened from another machine, and after a restart.
     */
    private final Map<String, String> variables = new LinkedHashMap<>();
    /**
     * The memory blocks the classic Quince systems open programs in, by program id path, as their Get Info set them;
     * a program not here opens in the block its maker suggests.
     */
    private final Map<String, QuincePartitions.Partition> partitions = new LinkedHashMap<>();

    public int accent() {
        return accent;
    }

    public void setAccent(final int argb) {
        this.accent = argb;
    }

    public boolean clock12h() {
        return clock12h;
    }

    public void setClock12h(final boolean value) {
        this.clock12h = value;
    }

    public int guiScale() {
        return guiScale;
    }

    /**
     * How big the desktop draws everything, as a percentage of its designed size: 100 is that size,
     * anything down to 50 fits more on the glass at the cost of smaller text, and 0 means the default,
     * which the desktop keeps at three quarters.
     */
    public void setGuiScale(final int scale) {
        this.guiScale = scale <= 0 ? 0 : clamp(scale, 50, 100);
    }

    public int brightness() {
        return brightness;
    }

    public void setBrightness(final int value) {
        this.brightness = clamp(value, 0, 100);
    }

    public int volume() {
        return volume;
    }

    public void setVolume(final int value) {
        this.volume = clamp(value, 0, 100);
    }

    public boolean muted() {
        return muted;
    }

    public void setMuted(final boolean value) {
        this.muted = value;
    }

    public SoundOutput soundOutput() {
        return soundOutput;
    }

    public void setSoundOutput(final SoundOutput output) {
        this.soundOutput = output == null ? SoundOutput.BOTH : output;
    }

    /** How loud the system's sound plays, 0 to 1: nothing while it is muted. */
    public float soundLevel() {
        return muted ? 0.0F : volume / 100.0F;
    }

    public char defaultSaveDrive() {
        return defaultSaveDrive;
    }

    /** The printer the Print dialog offers first, by its packed position; 0 for none chosen. */
    public long defaultPrinter() {
        return defaultPrinter;
    }

    /** Makes that printer the one the Print dialog offers first, as a Printers folder's Set As Default does. */
    public void setDefaultPrinter(final long pos) {
        this.defaultPrinter = pos;
    }

    /** The session a Linux greeter last logged into; empty for none yet. */
    public String session() {
        return session;
    }

    /** Remembers the session a greeter logged into, which the next start comes up in. */
    public void setSession(final String chosen) {
        this.session = chosen == null ? "" : chosen;
    }

    /** The virtual machines this server holds, in the order they were made. */
    public List<GuestVm> guests() {
        return List.copyOf(guests);
    }

    /** Replaces the virtual machines this server holds, as the hypervisor's commands change them. */
    public void setGuests(final List<GuestVm> held) {
        if (guests.equals(held)) {
            return;
        }
        guests.clear();
        guests.addAll(held);
        identityWatcher.run();
    }

    /** The zones this Solarix server holds, in the order they were made. */
    public List<ZoneDef> zones() {
        return List.copyOf(zones);
    }

    /** Replaces the zones, as zonecfg and zoneadm change them. */
    public void setZones(final List<ZoneDef> held) {
        if (zones.equals(held)) {
            return;
        }
        zones.clear();
        zones.addAll(held);
        identityWatcher.run();
    }

    /** Who is told when the guests or zones change: the machine these settings' system runs on. */
    void watchIdentity(final Runnable watcher) {
        identityWatcher = watcher;
    }

    /** The system this server installs on others with JumpStart, empty for none. */
    public String jumpStartSystem() {
        return jumpStartSystem;
    }

    /** Makes this server a JumpStart install server for {@code system}, or none with an empty one. */
    public void setJumpStartSystem(final String system) {
        this.jumpStartSystem = system == null ? "" : system;
    }

    /** The machines, by host name, this JumpStart server installs. */
    public List<String> jumpStartClients() {
        return List.copyOf(jumpStartClients);
    }

    /** Replaces the machines this JumpStart server installs. */
    public void setJumpStartClients(final List<String> clients) {
        jumpStartClients.clear();
        jumpStartClients.addAll(clients);
    }

    /** The Serviceward cluster's name, empty when this server defines none. */
    public String clusterName() {
        return clusterName;
    }

    /** Names the cluster this server defines, or none with an empty name. */
    public void setClusterName(final String name) {
        this.clusterName = name == null ? "" : name;
    }

    /** The Serviceward cluster's nodes, by host name, in their order. */
    public List<String> clusterNodes() {
        return List.copyOf(clusterNodes);
    }

    /** The lines kept under {@code key}, none for a name nothing was kept under. */
    public List<String> lines(final String key) {
        return lines.getOrDefault(key, List.of());
    }

    /** Keeps {@code held} under {@code key}; an empty list forgets the name. */
    public void setLines(final String key, final List<String> held) {
        if (held.isEmpty()) {
            lines.remove(key);
        } else {
            lines.put(key, List.copyOf(held));
        }
    }

    /** Every name lines are kept under, with its lines, for saving. */
    public Map<String, List<String>> allLines() {
        return Map.copyOf(lines);
    }

    /** Replaces the cluster's nodes, as cmapplyconf does. */
    public void setClusterNodes(final List<String> nodes) {
        clusterNodes.clear();
        clusterNodes.addAll(nodes);
    }

    /** The cluster's packages, by service id. */
    public List<String> clusterPackages() {
        return List.copyOf(clusterPackages);
    }

    /** Replaces the cluster's packages, as cmmakepkg and cmdeleteconf do. */
    public void setClusterPackages(final List<String> packages) {
        clusterPackages.clear();
        clusterPackages.addAll(packages);
    }

    public void setDefaultSaveDrive(final char drive) {
        if (Character.isLetter(drive)) {
            this.defaultSaveDrive = Character.toUpperCase(drive);
        }
    }

    public boolean removableAutoOpen() {
        return removableAutoOpen;
    }

    public void setRemovableAutoOpen(final boolean value) {
        this.removableAutoOpen = value;
    }

    /** Whether Frames 12's assistant is on, on a machine that can run it. */
    public boolean autopilot() {
        return autopilot;
    }

    public void setAutopilot(final boolean value) {
        this.autopilot = value;
    }

    /**
     * Whether the other computers on this machine's network may start programs and run commands here.
     * On by default: the network is the player's own, and a machine that says no says so on purpose.
     */
    private boolean remoteAllowed = true;

    public boolean remoteAllowed() {
        return remoteAllowed;
    }

    public void setRemoteAllowed(final boolean value) {
        this.remoteAllowed = value;
    }

    /**
     * Whether this machine's own scheduler runs the jobs a player put on it with a schedule of their own,
     * FreeBSD's {@code cron_enable}. On by default, as the real service ships; a bsdinstall install lets the
     * player turn it off on the services page.
     */
    private boolean cronEnabled = true;

    public boolean cronEnabled() {
        return cronEnabled;
    }

    public void setCronEnabled(final boolean value) {
        this.cronEnabled = value;
    }

    /**
     * Whether OpenBSD's display manager starts the desktop at boot, its {@code rcctl enable xenodm}. Off by default,
     * which is OpenBSD secure by default: a desktop installed still comes up at the terminal until this is switched
     * on (computers/docs/design/operating-systems.md). No other system reads it.
     */
    private boolean xenodmEnabled;

    public boolean xenodmEnabled() {
        return xenodmEnabled;
    }

    public void setXenodmEnabled(final boolean value) {
        this.xenodmEnabled = value;
    }

    /**
     * The sets OpenBSD's installer left out, as its option bits: what is left out takes no room on the disk, and the
     * man set and the comp set take their commands with them (computers/docs/design/operating-systems.md). None on
     * every other system.
     */
    private int setsLeftOut;

    public int setsLeftOut() {
        return setsLeftOut;
    }

    public void setSetsLeftOut(final int bits) {
        this.setsLeftOut = bits;
    }

    /**
     * How many of OpenBSD's patches {@code syspatch} has installed, in the order the release published them: the
     * patches are the system's own, the same on every machine of it, so how far along the list a machine is says
     * which it has. None on a fresh install and on every other system.
     */
    private int patchesInstalled;

    public int patchesInstalled() {
        return patchesInstalled;
    }

    public void setPatchesInstalled(final int count) {
        this.patchesInstalled = Math.max(0, count);
    }

    /**
     * The services installed on OpenBSD that {@code rcctl enable} switched on, by program id: one installed comes
     * switched off and starts with the system only once it is here (computers/docs/design/operating-systems.md).
     */
    private final Set<String> daemonsEnabled = new TreeSet<>();

    public boolean daemonEnabled(final String programId) {
        return daemonsEnabled.contains(programId);
    }

    public void setDaemonEnabled(final String programId, final boolean on) {
        if (on) {
            daemonsEnabled.add(programId);
        } else {
            daemonsEnabled.remove(programId);
        }
    }

    public List<String> daemonsEnabled() {
        return List.copyOf(daemonsEnabled);
    }

    public void setDaemonsEnabled(final Iterable<String> programIds) {
        daemonsEnabled.clear();
        programIds.forEach(daemonsEnabled::add);
    }

    public String themePreset() {
        return themePreset;
    }

    public void setThemePreset(final String preset) {
        this.themePreset = preset == null ? "" : preset;
    }

    public boolean taskbarCentered() {
        return taskbarCentered;
    }

    public void setTaskbarCentered(final boolean value) {
        this.taskbarCentered = value;
    }

    public boolean darkMode() {
        return darkMode;
    }

    public void setDarkMode(final boolean value) {
        this.darkMode = value;
    }

    /** How a notebook spends its battery. */
    public PowerMode powerMode() {
        return powerMode;
    }

    public void setPowerMode(final PowerMode mode) {
        this.powerMode = mode;
    }

    /** The visual effects switched off on this machine, by name, in name order. */
    public Set<String> effectsOff() {
        return Collections.unmodifiableSet(effectsOff);
    }

    /** Switches one visual effect on or off; a name that is not a plain word is ignored. */
    public void setEffect(final String name, final boolean on) {
        final String effect = name == null ? "" : name.trim().toLowerCase(Locale.ROOT);
        if (!effect.matches("[a-z0-9_]{1,24}")) {
            return;
        }
        if (on) {
            effectsOff.remove(effect);
        } else if (effectsOff.size() < MAX_EFFECTS_OFF) {
            effectsOff.add(effect);
        }
    }

    /** Replaces the effects switched off (used on load), keeping only the names {@link #setEffect} takes. */
    public void setEffectsOff(final Iterable<String> names) {
        effectsOff.clear();
        for (final String name : names) {
            setEffect(name, false);
        }
    }

    /** How long the effects take against their own time, in percent: 100 as made, 0 at once. */
    public int effectSpeed() {
        return effectSpeed;
    }

    public void setEffectSpeed(final int percent) {
        this.effectSpeed = clamp(percent, 0, EFFECT_SPEED_SLOWEST);
    }

    /** The programs pinned to the panel, by program id path, in the order they were pinned. */
    public List<String> pinned() {
        return Collections.unmodifiableList(pinned);
    }

    /** Replaces the pinned list (used on load): blanks and repeats are dropped, and the list is capped. */
    public void setPinned(final List<String> ids) {
        pinned.clear();
        if (ids != null) {
            for (final String id : ids) {
                keepPin(id);
            }
        }
    }

    /** Whether somebody pinned or unpinned a program; until then the panel shows what its desktop comes with. */
    public boolean pinsChosen() {
        return pinsChosen;
    }

    /** Takes whether the pinned programs were chosen by somebody (used on load). */
    public void setPinsChosen(final boolean chosen) {
        pinsChosen = chosen;
    }

    /** Before the first program is pinned or unpinned: what is changed is the row the desktop came with. */
    public void startPins(final List<String> cameWith) {
        if (!pinsChosen) {
            setPinned(cameWith);
            pinsChosen = true;
        }
    }

    /** Pins a program to the panel, at the end; a program already pinned stays where it is. */
    public boolean pin(final String id) {
        pinsChosen = true;
        return keepPin(id);
    }

    private boolean keepPin(final String id) {
        final String key = normalizeId(id);
        if (key.isEmpty() || key.length() > MOST_PROGRAM_ID || pinned.contains(key)
                || pinned.size() >= MAX_PINNED) {
            return false;
        }
        pinned.add(key);
        return true;
    }

    /** Takes a program off the panel; false when it was not pinned. */
    public boolean unpin(final String id) {
        pinsChosen = true;
        return pinned.remove(normalizeId(id));
    }

    public boolean isPinned(final String id) {
        return pinned.contains(normalizeId(id));
    }

    /** The tiles of Frames 10's Start menu, which the Start menu arranges and the machine keeps. */
    public StartTiles startTiles() {
        return startTiles;
    }

    /** What the Start menu learned of who uses the machine: what each starts and opens, and what is new. */
    public StartUse startUse() {
        return startUse;
    }

    /** A program id as the pinned list keeps it: its path, lower-case, without a {@code jsc:} namespace. */
    static String normalizeId(final String id) {
        if (id == null) {
            return "";
        }
        final String trimmed = id.trim().toLowerCase(Locale.ROOT);
        final int colon = trimmed.indexOf(':');
        return colon >= 0 ? trimmed.substring(colon + 1) : trimmed;
    }

    /** The starred data ids, in the order they were starred. */
    public List<String> favourites() {
        return Collections.unmodifiableList(favourites);
    }

    /** Replaces the starred list (used on load): blanks and repeats are dropped, and the list is capped. */
    public void setFavourites(final List<String> ids) {
        favourites.clear();
        if (ids != null) {
            for (final String id : ids) {
                favourite(id);
            }
        }
    }

    /** Stars a data id, at the end; one already starred stays where it is. False when there is no room. */
    public boolean favourite(final String id) {
        final String key = id == null ? "" : id.trim();
        if (key.isEmpty() || key.length() > MOST_DATA_ID || favourites.contains(key)
                || favourites.size() >= MAX_FAVOURITES) {
            return false;
        }
        favourites.add(key);
        return true;
    }

    /** Takes the star off a data id; false when it was not starred. */
    public boolean unfavourite(final String id) {
        return favourites.remove(id == null ? "" : id.trim());
    }

    public boolean isFavourite(final String id) {
        return favourites.contains(id == null ? "" : id.trim());
    }

    /** The files and folders starred in its file manager. */
    public StarredFiles starredFiles() {
        return starredFiles;
    }

    /** The folders this machine shares, in the order they were shared. */
    public List<Share> shares() {
        return Collections.unmodifiableList(shares);
    }

    /** Replaces the shares (used on load): blanks and repeats are dropped, and the list is capped. */
    public void setShares(final List<Share> given) {
        shares.clear();
        if (given != null) {
            for (final Share share : given) {
                share(share.path(), share.writable());
            }
        }
    }

    /**
     * Shares a folder under its own name; sharing it again changes whether it may be written to. The
     * name is the last part of the path, or the drive letter for a drive's root. False when there is
     * no room for one more, or when a different folder is already shared under that name: share names are
     * unique, so the first folder is never silently replaced.
     */
    public boolean share(final String path, final boolean writable) {
        final String where = path == null ? "" : path.trim();
        final String name = shareNameOf(where);
        if (name.isEmpty()) {
            return false;
        }
        final Share made = new Share(name, where, writable);
        for (int i = 0; i < shares.size(); i++) {
            if (shares.get(i).name().equalsIgnoreCase(name)) {
                if (!shares.get(i).path().equalsIgnoreCase(where)) {
                    return false;
                }
                shares.set(i, made);
                return true;
            }
        }
        if (shares.size() >= MAX_SHARES) {
            return false;
        }
        shares.add(made);
        return true;
    }

    /** Stops sharing a folder, by its share name or by its path; false when it was not shared. */
    public boolean unshare(final String nameOrPath) {
        final String wanted = nameOrPath == null ? "" : nameOrPath.trim();
        if (wanted.isEmpty()) {
            return false;
        }
        return shares.removeIf(share -> share.name().equalsIgnoreCase(wanted)
                || share.path().equalsIgnoreCase(wanted)
                || share.name().equalsIgnoreCase(shareNameOf(wanted)) && share.path().equalsIgnoreCase(wanted));
    }

    /** The share of that name, or null. */
    public Share shareNamed(final String name) {
        final String wanted = name == null ? "" : name.trim();
        for (final Share share : shares) {
            if (share.name().equalsIgnoreCase(wanted)) {
                return share;
            }
        }
        return null;
    }

    /** What a folder is shared as: its own name, or the drive letter when it is a drive's root. */
    public static String shareNameOf(final String path) {
        String trimmed = path == null ? "" : path.trim();
        while (trimmed.endsWith("\\") || trimmed.endsWith("/")) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }
        if (trimmed.isEmpty()) {
            return "";
        }
        final int cut = Math.max(trimmed.lastIndexOf('\\'), trimmed.lastIndexOf('/'));
        final String last = cut < 0 ? trimmed : trimmed.substring(cut + 1);
        if (last.length() == 2 && last.charAt(1) == ':' && Character.isLetter(last.charAt(0))) {
            return String.valueOf(Character.toLowerCase(last.charAt(0)));
        }
        return last;
    }

    /** The blocks the classic Quince systems were told to open programs in, by program id path. */
    public Map<String, QuincePartitions.Partition> partitions() {
        return Collections.unmodifiableMap(partitions);
    }

    /**
     * Sets the block a program opens in on the classic Quince systems; null forgets it, so it opens in its suggested
     * one again. The oldest past the cap makes room.
     */
    public void setPartition(final String program, @Nullable final QuincePartitions.Partition partition) {
        final String key = program == null ? "" : program.trim();
        if (key.isEmpty()) {
            return;
        }
        partitions.remove(key);
        if (partition == null) {
            return;
        }
        while (partitions.size() >= MAX_PARTITIONS) {
            partitions.remove(partitions.keySet().iterator().next());
        }
        partitions.put(key, partition);
    }

    /** Replaces every block at once, as a saved machine brings them back. */
    public void putPartitions(final Map<String, QuincePartitions.Partition> all) {
        partitions.clear();
        all.forEach(this::setPartition);
    }

    /** The recipe the player picked last for a data id, or {@code -1} when none was picked. */
    public int recipeChoice(final String id) {
        return recipeChoices.getOrDefault(id == null ? "" : id.trim(), -1);
    }

    /** Remembers the recipe picked for a data id; a negative index forgets it. The oldest choice goes past the cap. */
    public void setRecipeChoice(final String id, final int index) {
        final String key = id == null ? "" : id.trim();
        if (key.isEmpty()) {
            return;
        }
        recipeChoices.remove(key);
        if (index < 0) {
            return;
        }
        while (recipeChoices.size() >= MAX_RECIPE_CHOICES) {
            recipeChoices.remove(recipeChoices.keySet().iterator().next());
        }
        recipeChoices.put(key, index);
    }

    /** An unmodifiable view of the remembered recipe choices, for serialisation. */
    public Map<String, Integer> recipeChoices() {
        return Collections.unmodifiableMap(recipeChoices);
    }

    /** The names the shell knows on this machine, by name in upper case. */
    public Map<String, String> variables() {
        return Collections.unmodifiableMap(variables);
    }

    /**
     * Gives {@code name} a value on this machine, or forgets it when the value is blank.
     *
     * <p>The name is kept in upper case because that is how every one of these shells writes an environment
     * name, and it means {@code set path=...} and {@code set PATH=...} are the same name rather than two.
     * The name set longest ago goes past the cap, and a value past {@link #MOST_VARIABLE_LETTERS} is cut there: a value
     * made of itself twice over would otherwise double with every line typed.
     */
    public void setVariable(final String name, final String value) {
        if (name == null || name.isBlank()) {
            return;
        }
        final String key = name.trim().toUpperCase(Locale.ROOT);
        variables.remove(key);
        if (value == null || value.isEmpty()) {
            return;
        }
        while (variables.size() >= MAX_VARIABLES) {
            variables.remove(variables.keySet().iterator().next());
        }
        variables.put(key, value.length() > MOST_VARIABLE_LETTERS ? value.substring(0, MOST_VARIABLE_LETTERS) : value);
    }

    /** Replaces the names the shell knows (used on load). */
    public void putVariables(final Map<String, String> map) {
        variables.clear();
        if (map != null) {
            map.forEach(this::setVariable);
        }
    }

    /** Replaces the remembered recipe choices (used on load). */
    public void putRecipeChoices(final Map<String, Integer> map) {
        recipeChoices.clear();
        if (map != null) {
            map.forEach(this::setRecipeChoice);
        }
    }

    /** The default program id for {@code ext} (lowercased), or {@code ""} when none is set. */
    public String defaultApp(final String ext) {
        return defaultApps.getOrDefault(ext == null ? "" : ext.toLowerCase(Locale.ROOT), "");
    }

    /**
     * Makes {@code programId} the program that opens files ending in {@code ext} on this machine; a blank id forgets
     * the choice. The choice made longest ago goes past the cap.
     */
    public void setDefaultApp(final String ext, final String programId) {
        if (ext == null || ext.isBlank()) {
            return;
        }
        final String key = ext.toLowerCase(Locale.ROOT);
        defaultApps.remove(key);
        if (programId == null || programId.isBlank()) {
            return;
        }
        while (defaultApps.size() >= MAX_DEFAULT_APPS) {
            defaultApps.remove(defaultApps.keySet().iterator().next());
        }
        defaultApps.put(key, programId.trim());
    }

    /** An unmodifiable view of the default-app map for serialisation and display. */
    public Map<String, String> defaultApps() {
        return Collections.unmodifiableMap(defaultApps);
    }

    /** Replaces the default-app map (used on load). */
    public void putDefaultApps(final Map<String, String> map) {
        defaultApps.clear();
        if (map != null) {
            map.forEach(this::setDefaultApp);
        }
    }

    /** The letter the volume {@code volume} was given, or 0 when it was never given one. */
    public char driveLetter(final String volume) {
        final String letter = driveLetters.get(volume);
        return letter == null || letter.length() != 1 ? 0 : letter.charAt(0);
    }

    /** Remembers {@code letter} as the volume's; the volume given one longest ago goes past the cap. */
    public void rememberDriveLetter(final String volume, final char letter) {
        driveLetters.remove(volume);
        while (driveLetters.size() >= MAX_DRIVE_LETTERS) {
            driveLetters.remove(driveLetters.keySet().iterator().next());
        }
        driveLetters.put(volume, String.valueOf(letter));
    }

    /** An unmodifiable view of the volumes' letters, for saving. */
    public Map<String, String> driveLetters() {
        return Collections.unmodifiableMap(driveLetters);
    }

    /** Replaces the volumes' letters (used on load). */
    public void putDriveLetters(final Map<String, String> map) {
        driveLetters.clear();
        if (map != null) {
            map.forEach((volume, letter) -> {
                if (letter.length() == 1) {
                    rememberDriveLetter(volume, letter.charAt(0));
                }
            });
        }
    }

    /**
     * Applies one {@code key=value} setting, clamping as needed. Returns {@code true} when the key is
     * one this store takes and the value parsed; {@code false} for an unknown key or an unparseable
     * value (so the caller can route the key elsewhere or report an error). The keys are {@link SettingKey}'s;
     * the computer name, wallpaper, and network share are owned elsewhere and are not handled here.
     *
     * @param key   the setting key (case-insensitive)
     * @param value the raw value
     * @return true if the key was one this store takes and it was applied
     */
    public boolean applySetting(final String key, final String value) {
        return SettingKey.apply(this, key, value);
    }

    /** The percentage a desktop of that system is drawn at when its machine was told none. */
    public static int defaultScale(@Nullable final OsDef os) {
        return os != null && os.platform() == Platform.QUINCE ? QUINCE_SCALE : DEFAULT_SCALE;
    }

    /**
     * Human-readable {@code key   value} lines for the {@code config} command's listing, the scale's default as
     * {@code defaultScale} percent.
     */
    public List<String> summaryLines(final int defaultScale) {
        final List<String> lines = new ArrayList<>();
        lines.add(pad(SettingKey.CLOCK) + (clock12h ? "12h" : "24h"));
        lines.add(pad(SettingKey.THEME) + (themePreset.isEmpty() ? ThemePreset.SYSTEM.id() : themePreset));
        lines.add(pad(SettingKey.TASKBAR) + (taskbarCentered ? "center" : "left"));
        lines.add(pad(SettingKey.DARKMODE) + (darkMode ? "on" : "off"));
        lines.add(pad(SettingKey.POWERMODE) + powerMode.id());
        lines.add(pad(SettingKey.EFFECT) + (effectsOff.isEmpty() ? EFFECTS_ALL_ON.english()
                : EFFECTS_OFF.with(String.join(", ", effectsOff)).english()));
        lines.add(pad(SettingKey.EFFECTSPEED) + effectSpeed + "%");
        lines.add(pad(SettingKey.GUISCALE) + (guiScale == 0 ? DEFAULT_VALUE.with(defaultScale + "%").english()
                : guiScale + "%"));
        lines.add(pad(SettingKey.BRIGHTNESS) + brightness + "%");
        lines.add(pad(SettingKey.VOLUME) + volume + "%");
        lines.add(pad(SettingKey.MUTE) + (muted ? "on" : "off"));
        lines.add(pad(SettingKey.OUTPUT) + soundOutput.id());
        lines.add(pad(SettingKey.SAVEDRIVE) + defaultSaveDrive + ":");
        lines.add(pad(SettingKey.AUTOOPEN) + (removableAutoOpen ? "on" : "off"));
        lines.add(pad(SettingKey.AUTOPILOT) + (autopilot ? "on" : "off"));
        lines.add(pad(SettingKey.ACCENT)
                + (accent == 0 ? "default" : String.format(Locale.ROOT, "#%06X", accent & 0xFFFFFF)));
        lines.add(pad("pinned") + (pinned.isEmpty() ? "none" : String.join(", ", pinned)));
        lines.add(pad("favourites") + (favourites.isEmpty() ? "none" : STARRED.with(favourites.size()).english()));
        final List<String> shared = new ArrayList<>();
        for (final Share share : shares) {
            shared.add((share.writable() ? READ_WRITE : READ_ONLY).with(share.name()).english());
        }
        lines.add(pad("shares") + (shared.isEmpty() ? "none" : String.join(", ", shared)));
        lines.add(pad(SettingKey.REMOTE) + (remoteAllowed ? REMOTE_ON.with("on").english() : "off"));
        lines.add(pad(SettingKey.CRON) + (cronEnabled ? "on" : "off"));
        lines.add(pad(SettingKey.XENODM) + (xenodmEnabled ? "on" : "off"));
        return lines;
    }

    private static String pad(final SettingKey key) {
        return pad(key.key());
    }

    private static String pad(final String key) {
        return String.format(Locale.ROOT, "  %-12s", key);
    }

    private static int clamp(final int value, final int lo, final int hi) {
        return Math.max(lo, Math.min(hi, value));
    }
}
