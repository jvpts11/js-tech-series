/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.notebook;

import dev.jstech.computers.JsComputers;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * What a notebook carried by a player is now, told to that player's client a few times a second: a notebook in a hand
 * stands in no block, so the block updates that tell a client of a computer on a desk never reach it. Its desktop on
 * the client reads its machine from this as it reads a desk computer's from its block.
 *
 * @param notebook  the notebook's identity
 * @param model     which notebook it is, by id
 * @param state     what its machine tells a client, as a block entity's update tag
 */
public record NotebookMirrorPayload(UUID notebook, String model, CompoundTag state) implements CustomPacketPayload {

    /* A notebook's id is short; the room is generous. */
    private static final int MAX_MODEL = 64;

    public static final CustomPacketPayload.Type<NotebookMirrorPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "notebook_mirror"));
    public static final StreamCodec<RegistryFriendlyByteBuf, NotebookMirrorPayload> STREAM_CODEC =
            StreamCodec.composite(
                    UUIDUtil.STREAM_CODEC, NotebookMirrorPayload::notebook,
                    ByteBufCodecs.stringUtf8(MAX_MODEL), NotebookMirrorPayload::model,
                    ByteBufCodecs.COMPOUND_TAG, NotebookMirrorPayload::state,
                    NotebookMirrorPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
