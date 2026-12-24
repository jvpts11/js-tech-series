/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.desktop;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.core.text.TextBounds;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * The Sun Ray administration's view of a server: asked by the window with an action or none ({@code end:<card>} ends
 * a session, {@code restart:<unit>} restarts a unit), answered by the server with its units and sessions.
 *
 * @param hostPos       the server
 * @param ask           whether this is the window asking
 * @param action        what the window asks done, empty for nothing; in an answer, what came of a unit's restart
 * @param server        the server's name
 * @param units         its units
 * @param sessions      its sessions
 * @param windows       how many windows the server's session shows
 * @param windowsMb     the memory those windows hold
 */
public record SunRayAdminPayload(IHostAddress hostPos, boolean ask, String action, String server, List<Desk> units,
                                 List<Session> sessions, int windows, int windowsMb) implements CustomPacketPayload {

    /** Starts the action that restarts a unit, its name after it. */
    public static final String RESTART = "restart:";
    /** Starts an answer's action when the unit named after it started over. */
    public static final String RESTARTED = "restarted:";
    /** Starts an answer's action when the unit named after it was to start over and did not answer. */
    public static final String UNANSWERED = "unanswered:";
    private static final int MAX = 32;
    private static final int TEXT_MAX = 64;

    public static final CustomPacketPayload.Type<SunRayAdminPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "sun_ray_admin"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SunRayAdminPayload> STREAM_CODEC =
            StreamCodec.of(SunRayAdminPayload::write, SunRayAdminPayload::read);

    public SunRayAdminPayload {
        units = List.copyOf(units.subList(0, Math.min(MAX, units.size())));
        sessions = List.copyOf(sessions.subList(0, Math.min(MAX, sessions.size())));
    }

    /** The window asking, with {@code action} or none. */
    public static SunRayAdminPayload asking(final IHostAddress hostPos, final String action) {
        return new SunRayAdminPayload(hostPos, true, action, "", List.of(), List.of(), 0, 0);
    }

    @Override
    public CustomPacketPayload.Type<SunRayAdminPayload> type() {
        return TYPE;
    }

    /** One unit: its name, hardware address, the card in it as a short number (empty for none), its user, address. */
    public record Desk(String name, String ethernet, String card, String user, String address) {
    }

    /** One session: its card's short number, its user, when and where it started, when it moved, where it shows. */
    public record Session(String card, String user, long startedAt, String startedOn, long movedAt, String unit) {
    }

    private static void write(final RegistryFriendlyByteBuf buf, final SunRayAdminPayload p) {
        IHostAddress.STREAM_CODEC.encode(buf, p.hostPos());
        buf.writeBoolean(p.ask());
        // Cut to what the other side reads: a longer name would fail the write and drop the player.
        writeText(buf, p.action());
        writeText(buf, p.server());
        buf.writeVarInt(p.units().size());
        for (final Desk u : p.units()) {
            writeText(buf, u.name());
            writeText(buf, u.ethernet());
            writeText(buf, u.card());
            writeText(buf, u.user());
            writeText(buf, u.address());
        }
        buf.writeVarInt(p.sessions().size());
        for (final Session s : p.sessions()) {
            writeText(buf, s.card());
            writeText(buf, s.user());
            buf.writeVarLong(s.startedAt());
            writeText(buf, s.startedOn());
            buf.writeLong(s.movedAt());
            writeText(buf, s.unit());
        }
        buf.writeVarInt(p.windows());
        buf.writeVarInt(p.windowsMb());
    }

    private static SunRayAdminPayload read(final RegistryFriendlyByteBuf buf) {
        final IHostAddress hostPos = IHostAddress.STREAM_CODEC.decode(buf);
        final boolean ask = buf.readBoolean();
        final String action = buf.readUtf(TEXT_MAX);
        final String server = buf.readUtf(TEXT_MAX);
        final int unitCount = Math.max(0, Math.min(buf.readVarInt(), MAX));
        final List<Desk> units = new ArrayList<>(unitCount);
        for (int i = 0; i < unitCount; i++) {
            units.add(new Desk(buf.readUtf(TEXT_MAX), buf.readUtf(TEXT_MAX), buf.readUtf(TEXT_MAX),
                    buf.readUtf(TEXT_MAX), buf.readUtf(TEXT_MAX)));
        }
        final int sessionCount = Math.max(0, Math.min(buf.readVarInt(), MAX));
        final List<Session> sessions = new ArrayList<>(sessionCount);
        for (int i = 0; i < sessionCount; i++) {
            sessions.add(new Session(buf.readUtf(TEXT_MAX), buf.readUtf(TEXT_MAX), buf.readVarLong(),
                    buf.readUtf(TEXT_MAX), buf.readLong(), buf.readUtf(TEXT_MAX)));
        }
        return new SunRayAdminPayload(hostPos, ask, action, server, units, sessions, buf.readVarInt(),
                buf.readVarInt());
    }

    private static void writeText(final RegistryFriendlyByteBuf buf, final String text) {
        buf.writeUtf(TextBounds.clip(text, TEXT_MAX), TEXT_MAX);
    }
}
