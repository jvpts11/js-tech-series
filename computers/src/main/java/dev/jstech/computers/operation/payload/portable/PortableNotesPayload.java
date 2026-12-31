/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.portable;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.portable.PortableNotebook;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextBounds;
import dev.jstech.core.text.TextCodecs;
import io.netty.buffer.ByteBuf;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server to client: what a portable's notes app shows (computers/docs/design/wireless.md): its notes, its clipboard,
 * and the computers of its network a note can be shared to as a text file.
 *
 * @param device    the device's id
 * @param notes     its notes, the newest changed first
 * @param clipboard what was last copied on it
 * @param targets   the computers of its network that take a note
 * @param note      what the last thing done in it came to; empty for nothing
 * @param fresh     the number a new note was just given, {@link Fresh#NONE} for none
 */
public record PortableNotesPayload(UUID device, List<Note> notes, String clipboard,
                                   List<PortableGalleryPayload.Target> targets, Text note, Fresh fresh)
        implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<PortableNotesPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
                    "portable_notes"));

    public static final StreamCodec<RegistryFriendlyByteBuf, PortableNotesPayload> STREAM_CODEC =
            StreamCodec.composite(
                    UUIDUtil.STREAM_CODEC, PortableNotesPayload::device,
                    Note.STREAM_CODEC.apply(ByteBufCodecs.list(PortableNotebook.MOST_NOTES)),
                    PortableNotesPayload::notes,
                    ByteBufCodecs.stringUtf8(PortableNotebook.MOST_CLIPBOARD * 3), PortableNotesPayload::clipboard,
                    PortableGalleryPayload.Target.STREAM_CODEC.apply(
                            ByteBufCodecs.list(PortableGalleryPayload.MOST_TARGETS)), PortableNotesPayload::targets,
                    TextCodecs.STREAM_CODEC, PortableNotesPayload::note,
                    Fresh.STREAM_CODEC, PortableNotesPayload::fresh,
                    PortableNotesPayload::new);

    public PortableNotesPayload {
        notes = List.copyOf(notes.subList(0, Math.min(PortableNotebook.MOST_NOTES, notes.size())));
        clipboard = TextBounds.clip(clipboard, PortableNotebook.MOST_CLIPBOARD);
        targets = List.copyOf(targets.subList(0, Math.min(PortableGalleryPayload.MOST_TARGETS, targets.size())));
    }

    @Override
    public CustomPacketPayload.Type<PortableNotesPayload> type() {
        return TYPE;
    }

    /**
     * The device's answer to a note it had not numbered yet, so what is written in it next goes to the same note.
     *
     * @param asked  the number below zero the player's game sent it as; 0 for an answer to something else
     * @param number the number the device gave it, or -1 when it had no room for it
     */
    public record Fresh(int asked, int number) {

        public static final Fresh NONE = new Fresh(0, -1);
        public static final StreamCodec<ByteBuf, Fresh> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.INT, Fresh::asked,
                ByteBufCodecs.INT, Fresh::number,
                Fresh::new);
    }

    /**
     * A note as the app lists it.
     *
     * @param number its number on the device
     * @param title  its title
     * @param text   what is written under it
     * @param day    the day it was last changed
     */
    public record Note(int number, String title, String text, long day) {

        public static final StreamCodec<ByteBuf, Note> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Note::number,
                ByteBufCodecs.stringUtf8(PortableNotebook.MOST_TITLE * 3), Note::title,
                ByteBufCodecs.stringUtf8(PortableNotebook.MOST_TEXT * 3), Note::text,
                ByteBufCodecs.VAR_LONG, Note::day,
                Note::new);

        public Note {
            title = TextBounds.clip(title, PortableNotebook.MOST_TITLE);
            text = TextBounds.clip(text, PortableNotebook.MOST_TEXT);
        }

        /** The note as the device keeps it. */
        public static Note of(final PortableNotebook.Note note) {
            return new Note(note.number(), note.title(), note.text(), note.day());
        }
    }
}
