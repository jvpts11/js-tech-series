/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.os.edit.ViDialect;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;

/**
 * The editors that take a terminal instead of opening a window, by the word that starts them.
 *
 * <p>They are not desktop programs and have no window factory, so this is their equivalent: the verb a
 * player types, and how the editor behind it reads a keyboard. An addon adds its own the same way.
 */
public final class TtyEditors {

    /** A fresh reader of the keyboard per editor opened, since each keeps its own state. */
    private static final Map<String, Supplier<TtyEditor.IKeys>> FLAVOURS = new LinkedHashMap<>();

    static {
        register("vim", VimKeys::new);
        register("emacs", EmacsKeys::new);
        register("nano", NanoKeys::new);
        /*
         * The pager takes the terminal the same way an editor does, and for the same reason: reading a long
         * file is moving through it. It only never writes.
         */
        register("less", LessKeys::new);
        register("more", LessKeys::new);
        /*
         * The network view takes the terminal for the same reason again: a list that is moved through, picked
         * from and acted on is not something a prompt can hold. It writes nothing to a disk either; what it
         * changes is the network.
         */
        register("interac", InteracTuiKeys::new);
        // The Vintage systems' diagnostics take it for the same reason: buttons and a list worked with the keys.
        register("msd", MsdKeys::new);
        // Midsoft Lithography takes it to show its station and the masks it writes, worked with the keys.
        register("litho", LithoKeys::new);
        // The Neural Manager takes it to show the network's AI, its keys opening a line for a statement.
        register("neuralmgr", NeuralKeys::new);
        // Morton SysInfo takes it for its boxes, its index beside other machines' and its graph.
        register("si", MortonKeys::new);
        // AutodeckCAD takes it on a computer with no desktop, drawing in the phosphor's green as the Vintage's did.
        register("adk", AutodeckKeys::new);
        // MC-DOS's DEFRAG takes it to draw its map of clusters in colour while it repairs a disk.
        register("defrag", DefragKeys::new);
        // MC-DOS's menu shell and System V's PACE, which take the glass to draw screens of their own.
        register("dosshell", DosShellKeys::new);
        register("pace", PaceKeys::new);
        // UNIX System V's Snake, which takes the glass as the games of a system with no desktop did.
        register("snake", SnakeKeys::new);
        register("kubiki", KubikiKeys::new);
        // fetch takes the glass to turn the system's logo beside its readout, until a key gives it back.
        register("fetch", FetchKeys::new);
        /*
         * vi is the same engine as vim, wearing a system's own voice: FreeBSD's nvi and UNIX System V's
         * original. Which of these a hand-over names is the machine's choice, made from the platform it runs
         * on, not the player's; the verb itself is typed the same on both.
         */
        register("vi-freebsd", () -> new VimKeys(ViDialect.NVI));
        register("vi-unix", () -> new VimKeys(ViDialect.SYSTEM_V));
        register("ee", EeKeys::new);
        /*
         * The help readers that take the glass to show the manuals of the player's game beside the machine's
         * commands: the DOS family's HELP in its sixteen colours, Linux's info, and man reading a manual's entry on
         * UNIX and FreeBSD, as their pager.
         */
        register("help", DosHelpKeys::new);
        register("info", InfoKeys::new);
        register("man", ManualPageKeys::new);
    }

    private TtyEditors() {
    }

    /** Registers the editor a verb starts. Safe to call from any mod's client setup. */
    public static void register(final String verb, final Supplier<TtyEditor.IKeys> flavour) {
        FLAVOURS.put(verb.toLowerCase(Locale.ROOT), flavour);
    }

    /** How the editor that verb starts reads a keyboard, or null when no editor answers to it. */
    public static TtyEditor.IKeys flavourOf(final String verb) {
        final Supplier<TtyEditor.IKeys> flavour = FLAVOURS.get(verb.toLowerCase(Locale.ROOT));
        return flavour == null ? null : flavour.get();
    }
}
