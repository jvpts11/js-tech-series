/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.desktop;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.os.fs.FsPaths;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextBounds;
import dev.jstech.core.text.TextCodecs;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * A machine's shared folders for the Solaris Management Console: each with whether others may write and who has it
 * mounted since when, and the other machines' shares this one reaches at /net. Asked with {@code ask} set and answered
 * with it clear.
 *
 * @param hostPos   the machine
 * @param ask       whether this is the window asking, rather than the machine answering
 * @param change    what the window asks to be shared or not, a verb and its words ("share /export/home write",
 *                  "unshare /export/home"); empty when it only asks how things stand
 * @param host      the machine's name
 * @param shares    its shared folders
 * @param reachable the other machines' shares, as host:/path
 * @param said      what the change came to, for the window to say; empty when none was asked
 */
public record NfsSharesPayload(IHostAddress hostPos, boolean ask, String change, String host, List<Row> shares,
                               List<String> reachable, Text said) implements CustomPacketPayload {

    /* More shares than a machine can have, and more machines than a network has to mount them. */
    private static final int MOST_SHARES = 32;
    private static final int MOST_MACHINES = 1_024;
    private static final int TEXT_MAX = 128;
    /* A path as long as a disk holds, and the words round it. */
    private static final int CHANGE_MAX = FsPaths.MAX_PATH_LENGTH + 16;

    public static final CustomPacketPayload.Type<NfsSharesPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "nfs_shares"));

    public static final StreamCodec<RegistryFriendlyByteBuf, NfsSharesPayload> STREAM_CODEC =
            StreamCodec.of(NfsSharesPayload::write, NfsSharesPayload::read);

    public NfsSharesPayload {
        shares = List.copyOf(shares.subList(0, Math.min(MOST_SHARES, shares.size())));
        reachable = List.copyOf(reachable.subList(0, Math.min(MOST_MACHINES, reachable.size())));
    }

    /** The window asking for the machine's shares. */
    public static NfsSharesPayload asking(final IHostAddress hostPos) {
        return changing(hostPos, "");
    }

    /** The window asking for {@code change} to be made, and for how the shares stand after it. */
    public static NfsSharesPayload changing(final IHostAddress hostPos, final String change) {
        return new NfsSharesPayload(hostPos, true, change, "", List.of(), List.of(), Text.EMPTY);
    }

    @Override
    public CustomPacketPayload.Type<NfsSharesPayload> type() {
        return TYPE;
    }

    /**
     * One shared folder.
     *
     * @param path     the folder
     * @param writable whether others may write in it
     * @param mounts   who has it mounted, as host and the game tick they first reached it
     */
    public record Row(String path, boolean writable, List<Mount> mounts) {

        public Row {
            mounts = List.copyOf(mounts.subList(0, Math.min(MOST_MACHINES, mounts.size())));
        }
    }

    /** A machine that has a share mounted, since the game tick {@code since}. */
    public record Mount(String host, long since) {
    }

    private static void write(final RegistryFriendlyByteBuf buf, final NfsSharesPayload p) {
        IHostAddress.STREAM_CODEC.encode(buf, p.hostPos());
        buf.writeBoolean(p.ask());
        // Cut to what the other side reads: a longer path or name would fail the write and drop the player.
        buf.writeUtf(TextBounds.clip(p.change(), CHANGE_MAX), CHANGE_MAX);
        TextCodecs.STREAM_CODEC.encode(buf, p.said());
        buf.writeUtf(TextBounds.clip(p.host(), TEXT_MAX), TEXT_MAX);
        buf.writeVarInt(p.shares().size());
        for (final Row row : p.shares()) {
            buf.writeUtf(TextBounds.clip(row.path(), TEXT_MAX), TEXT_MAX);
            buf.writeBoolean(row.writable());
            buf.writeVarInt(row.mounts().size());
            for (final Mount mount : row.mounts()) {
                buf.writeUtf(TextBounds.clip(mount.host(), TEXT_MAX), TEXT_MAX);
                buf.writeVarLong(mount.since());
            }
        }
        buf.writeVarInt(p.reachable().size());
        for (final String one : p.reachable()) {
            buf.writeUtf(TextBounds.clip(one, TEXT_MAX), TEXT_MAX);
        }
    }

    private static NfsSharesPayload read(final RegistryFriendlyByteBuf buf) {
        final IHostAddress hostPos = IHostAddress.STREAM_CODEC.decode(buf);
        final boolean ask = buf.readBoolean();
        final String change = buf.readUtf(CHANGE_MAX);
        final Text said = TextCodecs.STREAM_CODEC.decode(buf);
        final String host = buf.readUtf(TEXT_MAX);
        final int count = Math.max(0, Math.min(buf.readVarInt(), MOST_SHARES));
        final List<Row> shares = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            final String path = buf.readUtf(TEXT_MAX);
            final boolean writable = buf.readBoolean();
            final int mountCount = Math.max(0, Math.min(buf.readVarInt(), MOST_MACHINES));
            final List<Mount> mounts = new ArrayList<>(mountCount);
            for (int m = 0; m < mountCount; m++) {
                mounts.add(new Mount(buf.readUtf(TEXT_MAX), buf.readVarLong()));
            }
            shares.add(new Row(path, writable, mounts));
        }
        final int reachCount = Math.max(0, Math.min(buf.readVarInt(), MOST_MACHINES));
        final List<String> reachable = new ArrayList<>(reachCount);
        for (int i = 0; i < reachCount; i++) {
            reachable.add(buf.readUtf(TEXT_MAX));
        }
        return new NfsSharesPayload(hostPos, ask, change, host, shares, reachable, said);
    }
}
