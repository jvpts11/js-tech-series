/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload;

import dev.jstech.computers.program.cli.DosStartCommand;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import java.util.List;

/**
 * What the machine's shell said back to a terminal window on a desktop.
 *
 * <p>A terminal window is a terminal of its own: what is printed on it carries its number, so a second
 * terminal on the same desktop does not see it, while everybody who has that same window in front of
 * them does. Zero is the machine's own prompt, and {@link #EVERYWHERE} is every one of them.
 *
 * <p>{@code replaceLast} says the lines redraw over the last one printed rather than follow it, the way
 * a progress bar at a real terminal grows on the same line instead of filling the screen with copies.
 * {@code informational} says the lines are all there is to it: they neither give the prompt back nor
 * take it away, so a bar drawn while a program has the terminal leaves the program in front.
 */
public record DesktopShellOutputPayload(boolean clear, boolean busy, String prompt, List<WireLine> lines,
                                        String editor, String editorPath, int session, boolean replaceLast,
                                        boolean informational, TerminalKeyboard keyboard)
        implements CustomPacketPayload {

    public static final int MAX_LINES = TerminalWire.MAX_LINES;
    /** The terminal number that stands for every terminal of the machine the player has open. */
    public static final int EVERYWHERE = -1;

    /** A reply that only printed, which is what nearly every command does, on every terminal. */
    public DesktopShellOutputPayload(final boolean clear, final boolean busy, final String prompt,
                                     final List<WireLine> lines) {
        this(clear, busy, prompt, lines, "", "", EVERYWHERE, false, false, TerminalKeyboard.PROMPT);
    }

    /** A reply that only printed, to the session that asked. */
    public DesktopShellOutputPayload(final boolean clear, final boolean busy, final String prompt,
                                     final List<WireLine> lines, final int session) {
        this(clear, busy, prompt, lines, "", "", session, false, false, TerminalKeyboard.PROMPT);
    }

    /** A reply that hands the terminal to an editor, to the session that asked. */
    public DesktopShellOutputPayload(final boolean clear, final boolean busy, final String prompt,
                                     final List<WireLine> lines, final String editor, final String editorPath,
                                     final int session) {
        this(clear, busy, prompt, lines, editor, editorPath, session, false, false, TerminalKeyboard.PROMPT);
    }

    /** A reply that hands the terminal to an editor, for every window. */
    public DesktopShellOutputPayload(final boolean clear, final boolean busy, final String prompt,
                                     final List<WireLine> lines, final String editor, final String editorPath) {
        this(clear, busy, prompt, lines, editor, editorPath, EVERYWHERE, false, false, TerminalKeyboard.PROMPT);
    }

    /** Lines printed while a tool is in front of every terminal, or as it gives the prompt back. */
    public DesktopShellOutputPayload(final String prompt, final List<WireLine> lines,
                                     final TerminalKeyboard keyboard) {
        this(false, keyboard.busy(), prompt, lines, "", "", EVERYWHERE, false, false, keyboard);
    }

    /** Lines the machine prints on its own on terminal {@code terminal}, over the last line or after it. */
    public static DesktopShellOutputPayload informational(final int terminal, final List<WireLine> lines,
                                                          final boolean replaceLast) {
        return new DesktopShellOutputPayload(false, false, "", lines, "", "", terminal, replaceLast, true,
                TerminalKeyboard.PROMPT);
    }

    /** Whether the machine gave the terminal to an editor, or something to the desktop around it. */
    public boolean handsOver() {
        // The root of the system's own disk is a folder with an empty path, and opens like any other.
        return !this.editor.isEmpty() && (!this.editorPath.isEmpty() || DosStartCommand.FOLDER.equals(this.editor));
    }

    public static final CustomPacketPayload.Type<DesktopShellOutputPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "desktop_shell_output"));

    /* Nine fields is past what the composite form takes, so the two halves are written by hand. */
    public static final StreamCodec<RegistryFriendlyByteBuf, DesktopShellOutputPayload> STREAM_CODEC =
            StreamCodec.of(DesktopShellOutputPayload::write, DesktopShellOutputPayload::read);

    private static void write(final RegistryFriendlyByteBuf buf, final DesktopShellOutputPayload payload) {
        ByteBufCodecs.BOOL.encode(buf, payload.clear());
        ByteBufCodecs.BOOL.encode(buf, payload.busy());
        TerminalWire.PROMPT.encode(buf, payload.prompt());
        TerminalWire.LINES_CODEC.encode(buf, payload.lines());
        TerminalWire.EDITOR.encode(buf, payload.editor());
        PayloadCodecs.PATH.encode(buf, payload.editorPath());
        ByteBufCodecs.VAR_INT.encode(buf, payload.session());
        ByteBufCodecs.BOOL.encode(buf, payload.replaceLast());
        ByteBufCodecs.BOOL.encode(buf, payload.informational());
        TerminalKeyboard.STREAM_CODEC.encode(buf, payload.keyboard());
    }

    private static DesktopShellOutputPayload read(final RegistryFriendlyByteBuf buf) {
        final boolean clear = ByteBufCodecs.BOOL.decode(buf);
        final boolean busy = ByteBufCodecs.BOOL.decode(buf);
        final String prompt = TerminalWire.PROMPT.decode(buf);
        final List<WireLine> lines = TerminalWire.LINES_CODEC.decode(buf);
        final String editor = TerminalWire.EDITOR.decode(buf);
        final String editorPath = PayloadCodecs.PATH.decode(buf);
        final int session = ByteBufCodecs.VAR_INT.decode(buf);
        final boolean replaceLast = ByteBufCodecs.BOOL.decode(buf);
        final boolean informational = ByteBufCodecs.BOOL.decode(buf);
        return new DesktopShellOutputPayload(clear, busy, prompt, lines, editor, editorPath, session, replaceLast,
                informational, TerminalKeyboard.STREAM_CODEC.decode(buf));
    }

    /* Copied on the way in, so what the terminal is handed cannot change under it after it arrives. */
    public DesktopShellOutputPayload {
        lines = List.copyOf(lines);
    }

    @Override
    public CustomPacketPayload.Type<DesktopShellOutputPayload> type() {
        return TYPE;
    }
}
