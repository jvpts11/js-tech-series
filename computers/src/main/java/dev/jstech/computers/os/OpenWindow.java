/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os;

import dev.jstech.core.text.LongText;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

/**
 * One program window a machine has open: which program, where it floats, whether it is minimized or
 * maximized, and what the program had open. This is the machine's own state, kept on the server, so a
 * computer that was left running comes back to the same windows for anyone who looks at its monitor,
 * and after the game itself was closed.
 *
 * <p>What a program had open is what it says it had: a studio names its solution and the files on its tabs, an
 * explorer its folder, an editor its pages with what is typed on them. It is what a person expects to find on a
 * machine that was left on, and what whoever looks at its monitor, or sits down at it beside somebody else, sees
 * there as it is done; switched off or restarted, a machine has no window open and none of it.
 *
 * @param key       the launcher key of the program
 * @param x         the floating left edge, in desktop pixels
 * @param y         the floating top edge
 * @param w         the floating width
 * @param h         the floating height
 * @param minimized whether the window sits on the panel only
 * @param maximized whether the window fills the work area (its floating bounds are kept underneath)
 * @param state     what the program had open, as the program wrote it, or empty
 * @param workspaces which of the desktop's workspaces the window is on, as a {@link WorkspaceSet}; a desktop
 *                   with one workspace keeps everything on the first
 * @param opened     where the window stands in the order the windows were opened in, which is the order the panel
 *                   lists them in, counted from nought; {@link #NO_ORDER} for one kept before that was written down
 * @param id         the number the window is known by on every desktop showing the machine, for as long as it is open;
 *                   {@link #NO_ID} for one the machine has yet to number
 */
public record OpenWindow(String key, int x, int y, int w, int h, boolean minimized, boolean maximized,
                         String state, int workspaces, int opened, int id) {

    /** The most windows a machine remembers; more than this is not a desktop anyone left on purpose. */
    public static final int MAX = 32;
    /** A window whose place in the opening order is not known. */
    public static final int NO_ORDER = -1;
    /** A window with no number yet. */
    public static final int NO_ID = 0;

    /**
     * The most a program's state may take: a good many whole files not saved yet. Most are a few paths; an editor's is
     * the text on its pages. One that grew past this is cut at a line, so what survives is still whole paths and not
     * the front half of one.
     */
    public static final int STATE_MAX = 262_144;
    /** The most the states of all of a machine's windows take together. */
    public static final int STATES_MAX = 1_048_576;

    /* The fields a terminal window names its terminal under: the word itself, or more of them with a point after it. */
    private static final String TERMINAL = "term";

    public OpenWindow {
        state = clipState(state);
        workspaces = WorkspaceSet.normalised(workspaces);
        opened = Math.max(NO_ORDER, opened);
    }

    /** A window the machine has yet to number. */
    public OpenWindow(final String key, final int x, final int y, final int w, final int h,
                      final boolean minimized, final boolean maximized, final String state, final int workspaces,
                      final int opened) {
        this(key, x, y, w, h, minimized, maximized, state, workspaces, opened, NO_ID);
    }

    /** A window whose place in the opening order is not told. */
    public OpenWindow(final String key, final int x, final int y, final int w, final int h,
                      final boolean minimized, final boolean maximized, final String state, final int workspaces) {
        this(key, x, y, w, h, minimized, maximized, state, workspaces, NO_ORDER);
    }

    /** A window with nothing of its own to remember. */
    public OpenWindow(final String key, final int x, final int y, final int w, final int h,
                      final boolean minimized, final boolean maximized) {
        this(key, x, y, w, h, minimized, maximized, "", WorkspaceSet.only(0));
    }

    /** A window on the first workspace, which is where every window of a desktop with only one is. */
    public OpenWindow(final String key, final int x, final int y, final int w, final int h,
                      final boolean minimized, final boolean maximized, final String state) {
        this(key, x, y, w, h, minimized, maximized, state, WorkspaceSet.only(0));
    }

    /** A number for a window just opened, which no other has: they are drawn from far too many to come up twice. */
    public static int freshId() {
        return ThreadLocalRandom.current().nextInt(1, Integer.MAX_VALUE);
    }

    /** {@code windows} with a number for each that has none, or that has another's. */
    public static List<OpenWindow> numbered(final List<OpenWindow> windows) {
        final Set<Integer> given = new HashSet<>();
        final List<OpenWindow> out = new ArrayList<>(windows.size());
        for (final OpenWindow window : windows) {
            if (window.id != NO_ID && given.add(window.id)) {
                out.add(window);
            } else {
                final OpenWindow made = window.withId(freshId());
                given.add(made.id);
                out.add(made);
            }
        }
        return out;
    }

    /** The numbers of the terminals {@code windows} show, by what each says of itself. */
    public static Set<Integer> terminals(final List<OpenWindow> windows) {
        final Set<Integer> out = new HashSet<>();
        for (final OpenWindow window : windows) {
            for (final Map.Entry<String, String> field : KeptFields.of(window.state).entrySet()) {
                if (field.getKey().equals(TERMINAL) || field.getKey().startsWith(TERMINAL + ".")) {
                    try {
                        out.add(Integer.parseInt(field.getValue()));
                    } catch (final NumberFormatException none) {
                        // A field of that name that is no terminal's.
                        continue;
                    }
                }
            }
        }
        return out;
    }

    /** Whether its program says it has {@code file} open. */
    public boolean hasOpen(final String file) {
        return !file.isEmpty() && KeptFields.of(this.state).containsValue(file);
    }

    /** Whether its program says it stands in {@code folder}, or in one under it. */
    public boolean standsIn(final String folder) {
        return folder.isEmpty() || KeptFields.of(this.state).values().stream().anyMatch(told -> told.equals(folder)
                || told.startsWith(folder + "/") || told.startsWith(folder + "\\"));
    }

    /** Whether the window shows while that workspace is up. */
    public boolean on(final int shown) {
        return WorkspaceSet.holds(this.workspaces, shown);
    }

    /** {@code state} cut to what the wire carries, at a line boundary; null reads as nothing. */
    public static String clipState(final String state) {
        if (state == null) {
            return "";
        }
        if (state.length() <= STATE_MAX) {
            return state;
        }
        final int cut = state.lastIndexOf('\n', STATE_MAX);
        return cut <= 0 ? "" : state.substring(0, cut);
    }

    /**
     * {@code windows} with no more told of them than a machine keeps: the front-most keep their states first, and one
     * whose state no longer fits comes back as its program opens.
     */
    public static List<OpenWindow> fitted(final List<OpenWindow> windows) {
        int left = STATES_MAX;
        final OpenWindow[] out = windows.toArray(new OpenWindow[0]);
        for (int i = out.length - 1; i >= 0; i--) {
            if (out[i].state.length() > left) {
                out[i] = out[i].withoutState();
            }
            left -= out[i].state.length();
        }
        return List.of(out);
    }

    /** The same window with nothing told of what its program has open. */
    public OpenWindow withoutState() {
        return this.withState("");
    }

    /** The same window with its program showing {@code now}. */
    public OpenWindow withState(final String now) {
        return new OpenWindow(this.key, this.x, this.y, this.w, this.h, this.minimized, this.maximized, now,
                this.workspaces, this.opened, this.id);
    }

    /** The same window at another place in the opening order. */
    public OpenWindow openedAt(final int place) {
        return new OpenWindow(this.key, this.x, this.y, this.w, this.h, this.minimized, this.maximized, this.state,
                this.workspaces, place, this.id);
    }

    /** The same window under another number. */
    public OpenWindow withId(final int number) {
        return new OpenWindow(this.key, this.x, this.y, this.w, this.h, this.minimized, this.maximized, this.state,
                this.workspaces, this.opened, number);
    }

    public CompoundTag save() {
        final CompoundTag tag = new CompoundTag();
        tag.putString("Key", key);
        tag.putInt("X", x);
        tag.putInt("Y", y);
        tag.putInt("W", w);
        tag.putInt("H", h);
        tag.putBoolean("Min", minimized);
        tag.putBoolean("Max", maximized);
        if (!state.isEmpty()) {
            LongText.put(tag, "State", state);
        }
        // Left out on the first workspace alone, which is what reading nothing comes back as.
        if (workspaces != WorkspaceSet.only(0)) {
            tag.putInt("Workspaces", workspaces);
        }
        if (opened != NO_ORDER) {
            tag.putInt("Opened", opened);
        }
        if (id != NO_ID) {
            tag.putInt("Id", id);
        }
        return tag;
    }

    public static OpenWindow load(final CompoundTag tag) {
        return new OpenWindow(tag.getString("Key"), tag.getInt("X"), tag.getInt("Y"),
                tag.getInt("W"), tag.getInt("H"), tag.getBoolean("Min"), tag.getBoolean("Max"),
                LongText.get(tag, "State"), tag.getInt("Workspaces"),
                tag.contains("Opened") ? tag.getInt("Opened") : NO_ORDER, tag.getInt("Id"));
    }

    public static ListTag saveAll(final List<OpenWindow> windows) {
        final ListTag list = new ListTag();
        for (final OpenWindow window : windows) {
            list.add(window.save());
        }
        return list;
    }

    public static List<OpenWindow> loadAll(final ListTag list) {
        final List<OpenWindow> out = new ArrayList<>(list.size());
        for (final Tag entry : list) {
            if (entry instanceof CompoundTag tag && out.size() < MAX) {
                out.add(load(tag));
            }
        }
        return numbered(out);
    }
}
