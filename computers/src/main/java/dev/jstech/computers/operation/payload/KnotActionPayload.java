/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload;

import java.util.List;
import dev.jstech.computers.host.IHostAddress;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Client to server: what a Knot window asks of the network's KnotHub, about one repository and the folder on this
 * machine that is its working copy.
 *
 * <p>A commit reads the files off this machine's own disk rather than sending their text, so what is kept is what
 * the machine really holds and not what a client said it holds. Pulling and cloning write them back the same way.
 *
 * @param action   what is asked: {@link #LOOK}, {@link #COMMIT}, {@link #PULL}, {@link #CLONE} or {@link #MAKE}
 * @param repo     the repository, by the top folder the hub keeps it under; empty for none yet
 * @param folder   the working copy, a folder of this machine's disk; empty for none yet
 * @param file     the file whose changes are shown, inside the working copy; empty for none
 * @param message  what a commit says: its summary, then a blank line and its description when it has one
 * @param revision the commit the history shows, 0 to show the changes of the working copy instead
 * @param files    the files a commit takes, inside the working copy
 */
public record KnotActionPayload(IHostAddress hostPos, IHostAddress monitorPos, int action, Where where, String file,
                                String message, int revision, List<String> files) implements CustomPacketPayload {

    /** Ask for the state: the hub's repositories, the working copy's changes, the history, and one comparison. */
    public static final int LOOK = 0;

    /** Save the files named, as the working copy has them, in one commit. */
    public static final int COMMIT = 1;

    /** Write the repository's newest files into the working copy. */
    public static final int PULL = 2;

    /** Write a whole repository into a new folder, which becomes its working copy. */
    public static final int CLONE = 3;

    /** Make a repository of a folder: every file in it, in its first commit. */
    public static final int MAKE = 4;

    /** The longest path a request may name, which is also what the answer carries back. */
    public static final int MAX_PATH = 160;

    /** The longest thing that may be said about a commit. */
    public static final int MAX_MESSAGE = 256;

    /** The most files one commit takes. */
    public static final int MAX_FILES = 64;

    public KnotActionPayload {
        files = List.copyOf(files);
    }

    /** The repository and the folder that is its working copy, as one part of the request. */
    public record Where(String repo, String folder) {

        public static final StreamCodec<RegistryFriendlyByteBuf, Where> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.stringUtf8(MAX_PATH), Where::repo,
                ByteBufCodecs.stringUtf8(MAX_PATH), Where::folder,
                Where::new);
    }

    public static final CustomPacketPayload.Type<KnotActionPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "knot_action"));

    public static final StreamCodec<RegistryFriendlyByteBuf, KnotActionPayload> STREAM_CODEC =
            StreamCodec.composite(
                    IHostAddress.STREAM_CODEC, KnotActionPayload::hostPos,
                    IHostAddress.STREAM_CODEC, KnotActionPayload::monitorPos,
                    ByteBufCodecs.VAR_INT, KnotActionPayload::action,
                    Where.STREAM_CODEC, KnotActionPayload::where,
                    StreamCodec.composite(
                            ByteBufCodecs.stringUtf8(MAX_PATH), Asked::file,
                            ByteBufCodecs.stringUtf8(MAX_MESSAGE), Asked::message,
                            ByteBufCodecs.VAR_INT, Asked::revision,
                            ByteBufCodecs.stringUtf8(MAX_PATH).apply(ByteBufCodecs.list(MAX_FILES)), Asked::files,
                            Asked::new), KnotActionPayload::asked,
                    KnotActionPayload::of);

    /* The rest of the request, as one part of it on the wire. */
    private record Asked(String file, String message, int revision, List<String> files) {
    }

    private Asked asked() {
        return new Asked(this.file, this.message, this.revision, this.files);
    }

    private static KnotActionPayload of(final IHostAddress hostPos, final IHostAddress monitorPos, final int action,
                                        final Where where, final Asked asked) {
        return new KnotActionPayload(hostPos, monitorPos, action, where, asked.file(), asked.message(),
                asked.revision(), asked.files());
    }

    @Override
    public CustomPacketPayload.Type<KnotActionPayload> type() {
        return TYPE;
    }
}
