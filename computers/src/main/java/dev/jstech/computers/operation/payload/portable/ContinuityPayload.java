/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.portable;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.portable.PortableNotebook;
import dev.jstech.core.text.TextBounds;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server to client: what the qPhone the player carries hands the quinceOS computer at {@code host} by Continuity
 * (computers/docs/design/wireless.md): the note left open on it, which the Dock offers to TextPad, and the song that
 * just moved from it to the computer's qTunes.
 *
 * @param host      the computer
 * @param phone     the phone's name
 * @param noteTitle the open note's title, empty for none
 * @param noteText  its text
 * @param song      the song that moved over, empty for none
 */
public record ContinuityPayload(IHostAddress host, String phone, String noteTitle, String noteText, String song)
        implements CustomPacketPayload {

    private static final int MOST_WORDS = 64;

    public static final CustomPacketPayload.Type<ContinuityPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "continuity"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ContinuityPayload> STREAM_CODEC = StreamCodec.of(
            (buf, p) -> {
                IHostAddress.STREAM_CODEC.encode(buf, p.host());
                buf.writeUtf(p.phone(), MOST_WORDS * 3);
                buf.writeUtf(p.noteTitle(), PortableNotebook.MOST_TITLE * 3);
                buf.writeUtf(p.noteText(), PortableNotebook.MOST_TEXT * 3);
                buf.writeUtf(p.song(), MOST_WORDS * 3);
            },
            buf -> new ContinuityPayload(IHostAddress.STREAM_CODEC.decode(buf), buf.readUtf(MOST_WORDS * 3),
                    buf.readUtf(PortableNotebook.MOST_TITLE * 3), buf.readUtf(PortableNotebook.MOST_TEXT * 3),
                    buf.readUtf(MOST_WORDS * 3)));

    public ContinuityPayload {
        phone = TextBounds.clip(phone, MOST_WORDS);
        noteTitle = TextBounds.clip(noteTitle, PortableNotebook.MOST_TITLE);
        noteText = TextBounds.clip(noteText, PortableNotebook.MOST_TEXT);
        song = TextBounds.clip(song, MOST_WORDS);
    }

    /** Whether it hands anything over. */
    public boolean handsOver() {
        return !noteTitle.isEmpty() || !song.isEmpty();
    }

    @Override
    public CustomPacketPayload.Type<ContinuityPayload> type() {
        return TYPE;
    }
}
