/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.desktop;

import dev.jstech.computers.host.IHostAddress;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Disks and the machine's md arrays: asked, with {@code stop:NAME} to stop one, answered with each array as it stands
 * and the disks it stands on.
 *
 * @param hostPos the machine
 * @param ask     whether this is the window asking
 * @param action  what to do, empty for nothing
 * @param arrays  the arrays
 */
public record MdPayload(IHostAddress hostPos, boolean ask, String action, List<Array> arrays)
        implements CustomPacketPayload {

    private static final int MAX = 8;
    private static final int TEXT = 64;

    public static final CustomPacketPayload.Type<MdPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "md"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MdPayload> STREAM_CODEC =
            StreamCodec.of(MdPayload::write, MdPayload::read);

    public MdPayload {
        arrays = List.copyOf(arrays.subList(0, Math.min(MAX, arrays.size())));
    }

    @Override
    public CustomPacketPayload.Type<MdPayload> type() {
        return TYPE;
    }

    /** An array: its name and size, its state, how far a rebuild is and its minutes left, and its disks. */
    public record Array(String name, long sizeMb, String state, int progress, long minutesLeft, List<Member> members) {

        public Array {
            members = List.copyOf(members.subList(0, Math.min(MAX, members.size())));
        }
    }

    /** One disk of an array: its device, model and size, and how it stands (in_sync, rebuilding or gone). */
    public record Member(String device, String model, long sizeMb, String status) {
    }

    private static void write(final RegistryFriendlyByteBuf buf, final MdPayload p) {
        IHostAddress.STREAM_CODEC.encode(buf, p.hostPos());
        buf.writeBoolean(p.ask());
        buf.writeUtf(clip(p.action()), TEXT);
        buf.writeVarInt(p.arrays().size());
        for (final Array a : p.arrays()) {
            buf.writeUtf(clip(a.name()), TEXT);
            buf.writeVarLong(a.sizeMb());
            buf.writeUtf(clip(a.state()), TEXT);
            buf.writeVarInt(a.progress());
            buf.writeVarLong(a.minutesLeft());
            buf.writeVarInt(a.members().size());
            for (final Member m : a.members()) {
                buf.writeUtf(clip(m.device()), TEXT);
                buf.writeUtf(clip(m.model()), TEXT);
                buf.writeVarLong(m.sizeMb());
                buf.writeUtf(clip(m.status()), TEXT);
            }
        }
    }

    private static MdPayload read(final RegistryFriendlyByteBuf buf) {
        final IHostAddress hostPos = IHostAddress.STREAM_CODEC.decode(buf);
        final boolean ask = buf.readBoolean();
        final String action = buf.readUtf(TEXT);
        final int count = Math.max(0, Math.min(buf.readVarInt(), MAX));
        final List<Array> arrays = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            final String name = buf.readUtf(TEXT);
            final long size = buf.readVarLong();
            final String state = buf.readUtf(TEXT);
            final int progress = buf.readVarInt();
            final long left = buf.readVarLong();
            final int memberCount = Math.max(0, Math.min(buf.readVarInt(), MAX));
            final List<Member> members = new ArrayList<>(memberCount);
            for (int k = 0; k < memberCount; k++) {
                members.add(new Member(buf.readUtf(TEXT), buf.readUtf(TEXT), buf.readVarLong(), buf.readUtf(TEXT)));
            }
            arrays.add(new Array(name, size, state, progress, left, members));
        }
        return new MdPayload(hostPos, ask, action, arrays);
    }

    private static String clip(final String text) {
        return text.length() > TEXT ? text.substring(0, TEXT) : text;
    }
}
