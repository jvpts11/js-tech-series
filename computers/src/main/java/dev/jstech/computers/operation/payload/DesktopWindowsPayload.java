/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.os.OpenWindow;
import dev.jstech.computers.os.SharedWindows;
import dev.jstech.computers.os.WorkspaceSet;
import dev.jstech.core.text.TextBounds;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.ToIntFunction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * The windows open on a machine's desktop, in both directions. Client to server as a player opens, moves and closes
 * them, and as they leave the monitor (the windows are the machine's); server to client when the desktop opens, so the
 * player gets the windows the machine has, and whenever another player at the same machine does something to them. One
 * shape for both, so the two ends cannot describe a window differently.
 *
 * <p>What a window shows goes whole with it the first time ({@link WireWindow#told}), and change by change after that
 * ({@link WindowChangesPayload}).
 *
 * @param host      the machine
 * @param windows   the open windows, front-most last
 * @param workspace which workspace is up on that desktop, counted from nought
 * @param closed    the numbers of the windows the desktop closed since it last said; nobody's, from the machine
 */
public record DesktopWindowsPayload(IHostAddress host, List<WireWindow> windows, int workspace, List<Integer> closed)
        implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<DesktopWindowsPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "desktop_windows"));

    private static final int FLAG_MINIMIZED = 1;
    private static final int FLAG_MAXIMIZED = 2;
    private static final int FLAG_TOLD = 4;
    /* Where a window's place in the opening order starts among its flags. */
    private static final int ORDER_SHIFT = 8;

    /**
     * One window on the wire. What is yes or no about it travels as flags, and the program's state is already cut to
     * what the wire carries by the time it is a window.
     *
     * @param revision how many changes to what it shows the machine had taken when its state was told
     */
    public record WireWindow(String key, int x, int y, int w, int h, int flags, String state, int workspaces, int id,
                             int revision) {

        /*
         * More fields than a composite takes, so the two halves are written out; the key and the state
         * are cut to their caps before writing, since a string over its cap is not a bad packet but a
         * dropped connection. The workspaces travel as the set they are kept as, which is one byte.
         */
        public static final StreamCodec<RegistryFriendlyByteBuf, WireWindow> STREAM_CODEC = StreamCodec.of(
                (buf, window) -> {
                    buf.writeUtf(TextBounds.clip(window.key(), 64), 64);
                    buf.writeVarInt(window.x());
                    buf.writeVarInt(window.y());
                    buf.writeVarInt(window.w());
                    buf.writeVarInt(window.h());
                    buf.writeVarInt(window.flags());
                    buf.writeUtf(OpenWindow.clipState(window.state()), OpenWindow.STATE_MAX);
                    buf.writeVarInt(WorkspaceSet.normalised(window.workspaces()));
                    buf.writeVarInt(window.id());
                    buf.writeVarInt(window.revision());
                },
                buf -> new WireWindow(buf.readUtf(64), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
                        buf.readVarInt(), buf.readVarInt(), buf.readUtf(OpenWindow.STATE_MAX),
                        buf.readVarInt(), buf.readVarInt(), buf.readVarInt()));

        /** The window with all it shows, as of {@code revision}. */
        public static WireWindow of(final OpenWindow window, final int revision) {
            return made(window, OpenWindow.clipState(window.state()), FLAG_TOLD, revision);
        }

        /** The window without what it shows, for whoever knows that already. */
        public static WireWindow known(final OpenWindow window) {
            return made(window, "", 0, 0);
        }

        private static WireWindow made(final OpenWindow window, final String state, final int told,
                                       final int revision) {
            // The place in the opening order rides above the flags, one up so that nothing reads as unknown.
            return new WireWindow(window.key(), window.x(), window.y(), window.w(), window.h(),
                    (window.minimized() ? FLAG_MINIMIZED : 0) | (window.maximized() ? FLAG_MAXIMIZED : 0) | told
                            | (window.opened() + 1) << ORDER_SHIFT,
                    state, window.workspaces(), window.id(), revision);
        }

        /** Whether what the window shows came with it. */
        public boolean told() {
            return (flags & FLAG_TOLD) != 0;
        }

        public OpenWindow toOpenWindow() {
            return new OpenWindow(key, x, y, w, h,
                    (flags & FLAG_MINIMIZED) != 0, (flags & FLAG_MAXIMIZED) != 0, state, workspaces,
                    (flags >>> ORDER_SHIFT) - 1, id);
        }
    }

    public static final StreamCodec<RegistryFriendlyByteBuf, DesktopWindowsPayload> STREAM_CODEC =
            StreamCodec.composite(
                    IHostAddress.STREAM_CODEC, DesktopWindowsPayload::host,
                    WireWindow.STREAM_CODEC.apply(ByteBufCodecs.list(OpenWindow.MAX)),
                    DesktopWindowsPayload::windows,
                    ByteBufCodecs.VAR_INT, DesktopWindowsPayload::workspace,
                    ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list()), DesktopWindowsPayload::closed,
                    DesktopWindowsPayload::new);

    /** The machine's windows, each with all it shows, as a desktop opening at it is told of them. */
    public static DesktopWindowsPayload of(final IHostAddress host, final List<OpenWindow> windows,
                                           final int workspace) {
        final List<WireWindow> wire = new ArrayList<>(windows.size());
        for (final OpenWindow window : windows) {
            wire.add(WireWindow.of(window, SharedWindows.revisionOf(host, window.id())));
        }
        return new DesktopWindowsPayload(host, wire, workspace, List.of());
    }

    /**
     * The windows as whoever knows the others is told of them: only those of {@code fresh} go with what they show.
     */
    public static DesktopWindowsPayload since(final IHostAddress host, final List<OpenWindow> windows,
                                              final int workspace, final Collection<Integer> fresh,
                                              final List<Integer> closed) {
        return made(host, windows, workspace, fresh, closed, window -> SharedWindows.revisionOf(host, window.id()));
    }

    /**
     * The windows as a desktop tells the machine of them: those of {@code fresh}, opened there since it last did, go
     * with what they show, and nobody has done anything in them yet.
     */
    public static DesktopWindowsPayload fromDesktop(final IHostAddress host, final List<OpenWindow> windows,
                                                    final int workspace, final Collection<Integer> fresh,
                                                    final List<Integer> closed) {
        return made(host, windows, workspace, fresh, closed, window -> 0);
    }

    private static DesktopWindowsPayload made(final IHostAddress host, final List<OpenWindow> windows,
                                              final int workspace, final Collection<Integer> fresh,
                                              final List<Integer> closed,
                                              final ToIntFunction<OpenWindow> revision) {
        final List<WireWindow> wire = new ArrayList<>(windows.size());
        for (final OpenWindow window : windows) {
            wire.add(fresh.contains(window.id()) ? WireWindow.of(window, revision.applyAsInt(window))
                    : WireWindow.known(window));
        }
        return new DesktopWindowsPayload(host, wire, workspace, closed);
    }

    public List<OpenWindow> toOpenWindows() {
        final List<OpenWindow> out = new ArrayList<>(windows.size());
        for (final WireWindow window : windows) {
            out.add(window.toOpenWindow());
        }
        return out;
    }

    /** The numbers of the windows whose insides came with them. */
    public List<Integer> fresh() {
        final List<Integer> out = new ArrayList<>();
        for (final WireWindow window : windows) {
            if (window.told()) {
                out.add(window.id());
            }
        }
        return out;
    }

    /*
     * Copied on the way in, so what the desktop is handed cannot change under it after it arrives. As many as a machine
     * keeps and no more: a desktop with more windows open than that would otherwise drop its player at every save of
     * its layout, and the machine keeps only that many anyway.
     */
    public DesktopWindowsPayload {
        windows = List.copyOf(windows.size() > OpenWindow.MAX ? windows.subList(0, OpenWindow.MAX) : windows);
        workspace = WorkspaceSet.clampIndex(workspace);
        closed = List.copyOf(closed);
    }

    @Override
    public CustomPacketPayload.Type<DesktopWindowsPayload> type() {
        return TYPE;
    }
}
