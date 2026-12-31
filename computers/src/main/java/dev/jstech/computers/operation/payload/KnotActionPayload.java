/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.os.fs.StoredFile;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * A Knot window asking for something done to a repository in a folder of its machine's disk, or only for how it stands.
 *
 * <p>What is committed is read off the machine's own disk rather than sent, so it is what the machine really holds and
 * not what a client said it holds; pulling, cloning and going to a branch write there the same way.
 *
 * @param action what is asked, one of the numbers here
 * @param folder the folder; empty while the window has none
 * @param commit the commit the window shows, by its id, or empty for the changes of the working files
 * @param file   the file whose lines it shows, inside the folder; empty for none
 * @param words  what the action takes besides: see each
 */
public record KnotActionPayload(IHostAddress hostPos, IHostAddress monitorPos, int action, String folder, String commit,
                                String file, List<String> words) implements CustomPacketPayload {

    /** Nothing but how it stands. */
    public static final int LOOK = 0;
    /** Saves the files named after the first word, which is what the commit says. */
    public static final int COMMIT = 1;
    /** Goes to the branch named. */
    public static final int SWITCH = 2;
    /** Begins the branch named, and goes to it. */
    public static final int BRANCH = 3;
    /** Brings in the branch named. */
    public static final int MERGE = 4;
    /** Asks the remote named what it has. */
    public static final int FETCH = 5;
    /** Asks the remote named what it has and brings in its branch of the one in hand. */
    public static final int PULL = 6;
    /** Sends the branch in hand to the remote named. */
    public static final int PUSH = 7;
    /** Begins a repository in the folder. */
    public static final int INIT = 8;
    /** Clones the address named into the folder. */
    public static final int CLONE = 9;
    /** Knows the remote named, at the address after it. */
    public static final int REMOTE = 10;
    /** Settles the file named with the text after it. */
    public static final int SETTLE = 11;
    /** Leaves the merge under way. */
    public static final int LEAVE = 12;
    /** Puts the files named back as the last commit left them. */
    public static final int RESTORE = 13;

    /** The longest path a request may name. */
    public static final int MAX_PATH = 160;
    /** The longest thing a request carries: a whole file, settled. */
    public static final int MAX_WORD = StoredFile.MOST_CHARS;

    public static final CustomPacketPayload.Type<KnotActionPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "knot_action"));

    public static final StreamCodec<RegistryFriendlyByteBuf, KnotActionPayload> STREAM_CODEC =
            StreamCodec.of((buf, one) -> {
                IHostAddress.STREAM_CODEC.encode(buf, one.hostPos());
                IHostAddress.STREAM_CODEC.encode(buf, one.monitorPos());
                buf.writeVarInt(one.action());
                buf.writeUtf(one.folder(), MAX_PATH);
                buf.writeUtf(one.commit(), MAX_PATH);
                buf.writeUtf(one.file(), MAX_PATH);
                buf.writeCollection(one.words(), (to, word) -> to.writeUtf(word, MAX_WORD));
            }, buf -> new KnotActionPayload(IHostAddress.STREAM_CODEC.decode(buf),
                    IHostAddress.STREAM_CODEC.decode(buf),
                    buf.readVarInt(), buf.readUtf(MAX_PATH), buf.readUtf(MAX_PATH), buf.readUtf(MAX_PATH),
                    buf.readList(from -> from.readUtf(MAX_WORD))));

    public KnotActionPayload {
        words = List.copyOf(words);
    }

    @Override
    public CustomPacketPayload.Type<KnotActionPayload> type() {
        return TYPE;
    }
}
