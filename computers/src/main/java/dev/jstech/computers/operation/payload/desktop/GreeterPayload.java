/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.desktop;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.os.GreeterSessions;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsDisks;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * A Linux machine's greeter, to whoever opened its desktop: which greeter it is, the sessions its desktops give, the
 * one last logged into, and the machine's name. Sent only while one is due: more than one desktop installed, and nobody
 * logged in through it since the machine started.
 *
 * @param hostPos the machine
 * @param greeter the greeter's name ({@code lightdm}, {@code gdm}, {@code sddm})
 * @param system  the system's id, whose name the greeter may wear
 * @param sessions the sessions offered, each a desktop id and a way ({@code jsc:kde_plasma|1})
 * @param chosen  the session last logged into, or the first
 * @param machine the machine's name
 */
public record GreeterPayload(IHostAddress hostPos, String greeter, String system, List<String> sessions, String chosen,
                             String machine) implements CustomPacketPayload {

    /** The most sessions a greeter lists. */
    public static final int MOST_SESSIONS = 12;
    /** The most letters of the machine's name the greeter is sent, which is what its wire form takes. */
    public static final int MOST_NAME = 64;

    public static final CustomPacketPayload.Type<GreeterPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "greeter"));

    public static final StreamCodec<RegistryFriendlyByteBuf, GreeterPayload> STREAM_CODEC = StreamCodec.composite(
            IHostAddress.STREAM_CODEC, GreeterPayload::hostPos,
            ByteBufCodecs.stringUtf8(16), GreeterPayload::greeter,
            ByteBufCodecs.stringUtf8(64), GreeterPayload::system,
            ByteBufCodecs.stringUtf8(80).apply(ByteBufCodecs.list(MOST_SESSIONS)), GreeterPayload::sessions,
            ByteBufCodecs.stringUtf8(80), GreeterPayload::chosen,
            ByteBufCodecs.stringUtf8(MOST_NAME), GreeterPayload::machine,
            GreeterPayload::new);

    public GreeterPayload {
        sessions = List.copyOf(sessions);
    }

    /** The greeter due at that machine as its desktop opens, or null when none is. */
    @Nullable
    public static GreeterPayload dueAt(final IOsHost machine, final IHostAddress at, final String name) {
        final OsDef system = machine.installedOs();
        if (system == null || machine.console() == null || machine.console().greeted()) {
            return null;
        }
        final List<String> desktops = desktopsOf(system, machine.console()).stream()
                .map(ResourceLocation::toString).toList();
        if (desktops.isEmpty() || !GreeterSessions.greets(desktops)
                && !GreeterSessions.asksAlways(system.id().toString())) {
            return null;
        }
        final List<String> sessions = GreeterSessions.sessionsOf(desktops);
        final String remembered = machine.console().settings().session();
        final String chosen = sessions.contains(remembered) ? remembered
                : machine.bootedDesktopId() == null ? sessions.getFirst()
                : GreeterSessions.key(machine.bootedDesktopId().toString(), 0);
        /*
         * A greeter names the machine as its network does, by its hostname, which is what a real one's bar reads; the
         * name handed in is its model's, kept for a machine that has no hostname.
         */
        final String hostname = machine instanceof IComputerTerminalHost terminal ? terminal.hostname() : "";
        final String shown = hostname == null || hostname.isBlank() ? name : hostname;
        return new GreeterPayload(at, GreeterSessions.greeterOf(system.id().toString(), desktops).serializedName(),
                system.id().toString(), sessions.subList(0, Math.min(MOST_SESSIONS, sessions.size())), chosen,
                shown.length() > MOST_NAME ? shown.substring(0, MOST_NAME) : shown);
    }

    /** The desktops a greeter of that system lets in to: those installed, or its own where it asks at every start. */
    public static List<ResourceLocation> desktopsOf(final OsDef system, final ComputerConsoleState console) {
        return GreeterSessions.asksAlways(system.id().toString())
                ? system.bundledDesktop().map(List::of).orElse(List.of())
                : OsDisks.installedDesktopIds(system, console);
    }

    @Override
    public CustomPacketPayload.Type<GreeterPayload> type() {
        return TYPE;
    }
}
