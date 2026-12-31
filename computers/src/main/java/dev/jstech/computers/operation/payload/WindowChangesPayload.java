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
import dev.jstech.computers.os.WindowChange;
import dev.jstech.core.text.TextPatch;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * What changed in what one window of a machine shows, in both directions: from the desktop of the player who did it,
 * and to every desktop at the machine, theirs among them, as the machine took it. Only what changed goes, so a letter
 * typed in a long text is a letter on the wire.
 *
 * @param host     the machine
 * @param window   the window's number, or below nought that of a screen the machine stands at before its desktop
 *                 ({@code SharedGlass})
 * @param revision from a desktop, the revision the changes were made on; from the machine, the one they make
 * @param yours    from the machine, whether they are what the desktop told of being sent these made
 * @param anew     from the machine, whether they are all the window shows rather than what changed in it
 * @param changes  the changes, one for each thing that is another
 */
public record WindowChangesPayload(IHostAddress host, int window, int revision, boolean yours, boolean anew,
                                   List<WindowChange> changes) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<WindowChangesPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "window_changes"));

    /* The longest name of a thing in a window: its place among the parts of its page, and its kind. */
    private static final int MOST_NAME = 128;

    private static final StreamCodec<RegistryFriendlyByteBuf, WindowChange> CHANGE_CODEC = StreamCodec.of(
            (buf, change) -> {
                buf.writeUtf(change.field(), MOST_NAME);
                buf.writeVarInt(change.patch().from());
                buf.writeVarInt(change.patch().to());
                buf.writeUtf(change.patch().added(), OpenWindow.STATE_MAX);
                buf.writeBoolean(change.gone());
            },
            buf -> new WindowChange(buf.readUtf(MOST_NAME),
                    new TextPatch(buf.readVarInt(), buf.readVarInt(), buf.readUtf(OpenWindow.STATE_MAX)),
                    buf.readBoolean()));

    public static final StreamCodec<RegistryFriendlyByteBuf, WindowChangesPayload> STREAM_CODEC =
            StreamCodec.composite(
                    IHostAddress.STREAM_CODEC, WindowChangesPayload::host,
                    ByteBufCodecs.VAR_INT, WindowChangesPayload::window,
                    ByteBufCodecs.VAR_INT, WindowChangesPayload::revision,
                    ByteBufCodecs.BOOL, WindowChangesPayload::yours,
                    ByteBufCodecs.BOOL, WindowChangesPayload::anew,
                    CHANGE_CODEC.apply(ByteBufCodecs.list()), WindowChangesPayload::changes,
                    WindowChangesPayload::new);

    public WindowChangesPayload {
        changes = changes.stream().filter(change -> change.field().length() <= MOST_NAME).toList();
    }

    @Override
    public CustomPacketPayload.Type<WindowChangesPayload> type() {
        return TYPE;
    }
}
