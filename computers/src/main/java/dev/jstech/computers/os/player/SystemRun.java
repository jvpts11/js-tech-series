/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.player;

import dev.jstech.computers.vm.program.SystemScreen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * What a system a player wrote has said while it runs on a machine (computers/docs/design/player-systems.md):
 * the picture of its coming up, the look of its panic page, the services it registered and started, the desktop it
 * started, the program the input goes to, and its text screen.
 *
 * <p>Kept with the machine, so a world closed and opened again finds the system as it was. A fresh start of the machine
 * starts it fresh.
 */
public final class SystemRun {

    private final SystemScreen screen = new SystemScreen();
    private final Map<String, String> registered = new LinkedHashMap<>();
    private final Map<String, Integer> started = new LinkedHashMap<>();
    /* What has been typed for a program the system handed the input to, until Enter sends it. */
    private final StringBuilder typed = new StringBuilder();
    /* The keyboard's codes not yet read at its port, oldest first, for a kernel the player wrote. */
    private final Deque<Integer> keys = new ArrayDeque<>();
    /*
     * The program whose console the tty of a kernel the player wrote shows, and how many of the lines it has written
     * in all were shown: counted that way, since a full console keeps as many lines however many more are written.
     */
    private int shownPid;
    private long shownLines;
    private String logo = "";
    private String line = "";
    private int progress;
    private boolean done;
    private String page = OWN;
    private String background = "";
    private String text = "";
    private int rebootAfter = NO_REBOOT;
    private String halted = "";
    private List<String> trace = List.of();
    @Nullable
    private ResourceLocation desktop;
    private int focus = SYSTEM_PID;
    private boolean pictureChanged;
    private boolean screenChanged;
    /* How many ticks a changed screen has waited for the page on it to be written whole. */
    private int screenWaited;

    /** The machine's process 1, which the system is. */
    public static final int SYSTEM_PID = 1;
    /* How long a screen being written is held back at most, in ticks. */
    private static final int MOST_SCREEN_WAIT = 20;
    /** A panic page that stays until the machine is restarted. */
    public static final int NO_REBOOT = -1;
    /** The pages a system's panic may come down on: the mod's blue, red or kernel-panic text, or its own. */
    public static final List<String> PAGES = List.of("blue", "red", "console", "own");
    /** The page a system's panic comes down on unless it chooses another: its own. */
    public static final String OWN = "own";
    /** The longest line a program the system handed the input to is typed at once. */
    public static final int MOST_TYPED = 256;
    /** The most keyboard codes waiting at the port; a key pressed past them is lost, as a full buffer loses it. */
    public static final int MOST_KEYS = 64;
    /* Where a save keeps the colours chosen for what is written next, and how far the tty got in which console. */
    private static final String COLOURS = "Colours";
    private static final String SHOWN_PID = "ShownPid";
    private static final String SHOWN_LINES = "ShownLines";

    /** Forgets everything the last run said, as a machine starting the system again does. */
    public void reset() {
        this.screen.colours("lightgray", "black");
        this.screen.clear();
        this.registered.clear();
        this.started.clear();
        this.keys.clear();
        this.shownPid = 0;
        this.shownLines = 0L;
        this.logo = "";
        this.line = "";
        this.progress = 0;
        this.done = false;
        this.page = OWN;
        this.background = "";
        this.text = "";
        this.rebootAfter = NO_REBOOT;
        this.halted = "";
        this.trace = List.of();
        this.desktop = null;
        this.focus = SYSTEM_PID;
        this.pictureChanged = true;
        this.screenChanged = true;
    }

    public SystemScreen screen() {
        return this.screen;
    }

    /** Marks the text screen as changed, for whoever watches to be sent it. */
    public void screenChanged() {
        this.screenChanged = true;
    }

    /**
     * Whether the text screen changed since it was last sent and is ready to be, asked once a tick; answering yes
     * forgets it. While whoever writes on it is {@code drawing}, in the middle of a turn that took more than a tick,
     * the screen waits for it to finish, so a page is seen whole and not half written; one that never stops writing is
     * shown as it stands once a second.
     */
    public boolean takeScreenChange(final boolean drawing) {
        if (!this.screenChanged || drawing && ++this.screenWaited < MOST_SCREEN_WAIT) {
            return false;
        }
        this.screenChanged = false;
        this.screenWaited = 0;
        return true;
    }

    /** Whether the picture of the system coming up changed since it was last sent; asking forgets it. */
    public boolean takePictureChange() {
        final boolean was = this.pictureChanged;
        this.pictureChanged = false;
        return was;
    }

    public String logo() {
        return this.logo;
    }

    public void logo(final String path) {
        this.logo = path == null ? "" : path;
        this.pictureChanged = true;
    }

    public String line() {
        return this.line;
    }

    public void line(final String said) {
        this.line = said == null ? "" : said;
        this.pictureChanged = true;
    }

    public int progress() {
        return this.progress;
    }

    public void progress(final int percent) {
        this.progress = Math.max(0, Math.min(100, percent));
        this.pictureChanged = true;
    }

    /** Whether the system said it is up. */
    public boolean done() {
        return this.done;
    }

    public void finish() {
        this.done = true;
        this.progress = 100;
        this.pictureChanged = true;
    }

    public String page() {
        return this.page;
    }

    public void page(final String kind) {
        this.page = kind;
    }

    /** The colour behind the system's own pages, "#RRGGBB" or a name, or empty for the mod's own. */
    public String background() {
        return this.background;
    }

    /** The colour of the text on the system's own pages, or empty for the mod's own. */
    public String text() {
        return this.text;
    }

    public void colours(final String ground, final String writing) {
        this.background = ground;
        this.text = writing;
        this.page = OWN;
        this.pictureChanged = true;
    }

    public int rebootAfter() {
        return this.rebootAfter;
    }

    public void rebootAfter(final int seconds) {
        this.rebootAfter = Math.max(NO_REBOOT, seconds);
    }

    /** The message the system went down with, or empty while it runs. */
    public String halted() {
        return this.halted;
    }

    /** The error under the message: the fault and the calls it came through, with their files and lines. */
    public List<String> trace() {
        return this.trace;
    }

    public void halt(final String message, final List<String> lines) {
        this.halted = message == null || message.isEmpty() ? " " : message;
        this.trace = List.copyOf(lines);
    }

    /** The services the system registered, by name, each with the program it runs. */
    public Map<String, String> registered() {
        return this.registered;
    }

    /** The services up, by name, each with its process. */
    public Map<String, Integer> started() {
        return this.started;
    }

    @Nullable
    public ResourceLocation desktop() {
        return this.desktop;
    }

    public void desktop(@Nullable final ResourceLocation id) {
        this.desktop = id;
    }

    /** The process the input from the monitor goes to: the system's own, or a program it handed it to. */
    public int focus() {
        return this.focus;
    }

    public void focus(final int pid) {
        this.focus = pid;
        this.typed.setLength(0);
    }

    /** Keeps what was typed for the program the input goes to, held to a line's worth. */
    public void type(final String characters) {
        if (this.typed.length() + characters.length() <= MOST_TYPED) {
            this.typed.append(characters);
        }
    }

    /** The line typed so far, which Enter hands over; the next one starts empty. */
    public String takeLine() {
        final String line = this.typed.toString();
        this.typed.setLength(0);
        return line;
    }

    /** Takes back the last character of the line typed so far; false when the line is empty. */
    public boolean untype() {
        if (this.typed.isEmpty()) {
            return false;
        }
        this.typed.setLength(this.typed.length() - 1);
        return true;
    }

    /** Puts a keyboard code at the port; false when the codes waiting fill it. */
    public boolean pushKey(final int code) {
        if (this.keys.size() >= MOST_KEYS) {
            return false;
        }
        this.keys.addLast(code);
        return true;
    }

    /** The oldest keyboard code waiting at the port, which reading takes; 0 when none waits. */
    public int takeKey() {
        final Integer code = this.keys.pollFirst();
        return code == null ? 0 : code;
    }

    /** Whether a keyboard code waits at the port. */
    public boolean hasKey() {
        return !this.keys.isEmpty();
    }

    /**
     * Writes on the screen the lines the program in front printed since the tty last looked, as a terminal shows
     * what the program at it writes; a program newly in front is shown from the first line it still keeps.
     *
     * @param console the lines its console keeps, oldest first, which lets the oldest go once it is full
     * @param written how many lines it has written in all, the ones let go included
     */
    public void showConsole(final int pid, final List<String> console, final long written) {
        if (pid != this.shownPid || written < this.shownLines) {
            this.shownPid = pid;
            this.shownLines = 0L;
        }
        final int fresh = (int) Math.min(console.size(), written - this.shownLines);
        for (final String line : console.subList(console.size() - fresh, console.size())) {
            this.screen.writeLine(line);
            this.screenChanged = true;
        }
        this.shownLines = written;
    }

    public void save(final CompoundTag tag) {
        tag.putString("Logo", this.logo);
        tag.putString("Line", this.line);
        tag.putInt("Progress", this.progress);
        tag.putBoolean("Done", this.done);
        tag.putString("Page", this.page);
        tag.putString("Background", this.background);
        tag.putString("Text", this.text);
        tag.putInt("RebootAfter", this.rebootAfter);
        tag.putString("Halted", this.halted);
        tag.put("Trace", strings(this.trace));
        if (this.desktop != null) {
            tag.putString("Desktop", this.desktop.toString());
        }
        tag.putInt("Focus", this.focus);
        final CompoundTag services = new CompoundTag();
        this.registered.forEach(services::putString);
        tag.put("Registered", services);
        final CompoundTag up = new CompoundTag();
        this.started.forEach(up::putInt);
        tag.put("Started", up);
        // A screen nothing was drawn on is thirty kilobytes of nothing, and every server of every rack has one.
        if (!this.screen.untouched()) {
            tag.put("Rows", strings(this.screen.rows()));
            tag.putIntArray("Fore", this.screen.foregrounds());
            tag.putIntArray("Back", this.screen.backgrounds());
            tag.putIntArray("Cursor", this.screen.cursorAt());
        }
        if (!this.screen.startingColours()) {
            tag.putIntArray(COLOURS, this.screen.chosenColours());
        }
        if (this.shownPid != 0) {
            tag.putInt(SHOWN_PID, this.shownPid);
            tag.putLong(SHOWN_LINES, this.shownLines);
        }
    }

    public void load(final CompoundTag tag) {
        this.reset();
        this.logo = tag.getString("Logo");
        this.line = tag.getString("Line");
        this.progress = tag.getInt("Progress");
        this.done = tag.getBoolean("Done");
        this.page = tag.contains("Page") ? tag.getString("Page") : OWN;
        this.background = tag.getString("Background");
        this.text = tag.getString("Text");
        this.rebootAfter = tag.contains("RebootAfter") ? tag.getInt("RebootAfter") : NO_REBOOT;
        this.halted = tag.getString("Halted");
        this.trace = read(tag.getList("Trace", Tag.TAG_STRING));
        this.desktop = tag.contains("Desktop") ? ResourceLocation.tryParse(tag.getString("Desktop")) : null;
        this.focus = tag.contains("Focus") ? tag.getInt("Focus") : SYSTEM_PID;
        final CompoundTag services = tag.getCompound("Registered");
        for (final String name : services.getAllKeys()) {
            this.registered.put(name, services.getString(name));
        }
        final CompoundTag up = tag.getCompound("Started");
        for (final String name : up.getAllKeys()) {
            this.started.put(name, up.getInt(name));
        }
        this.screen.restore(read(tag.getList("Rows", Tag.TAG_STRING)), tag.getIntArray("Fore"),
                tag.getIntArray("Back"), tag.getIntArray("Cursor"));
        // Absent in a save made before they were kept: the colours a start has, and the console shown over again.
        this.screen.chooseColours(tag.getIntArray(COLOURS));
        this.shownPid = tag.getInt(SHOWN_PID);
        this.shownLines = tag.getLong(SHOWN_LINES);
    }

    private static ListTag strings(final List<String> lines) {
        final ListTag list = new ListTag();
        for (final String one : lines) {
            list.add(StringTag.valueOf(one));
        }
        return list;
    }

    private static List<String> read(final ListTag list) {
        final List<String> out = new ArrayList<>();
        for (int i = 0; i < list.size(); i++) {
            out.add(list.getString(i));
        }
        return out;
    }
}
