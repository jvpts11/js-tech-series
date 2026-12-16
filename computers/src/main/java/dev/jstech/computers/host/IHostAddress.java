/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.host;

import io.netty.buffer.ByteBuf;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

/**
 * Where a computer is found: the block it stands in, or, for a notebook, its identity, since the same notebook runs
 * in a player's hand and on a desk. What a player's screen, a payload or a record of the server names a computer by.
 */
@ApiStatus.Experimental
public sealed interface IHostAddress permits IHostAddress.Block, IHostAddress.Notebook {

    /** An address on the wire: a tag, then the block's position or the notebook's identity. */
    StreamCodec<ByteBuf, IHostAddress> STREAM_CODEC = StreamCodec.of(IHostAddress::write, IHostAddress::read);
    /** What starts a notebook's address written as text; a block's is its packed position alone. */
    String NOTEBOOK_MARK = "n";
    /** No machine: what a picture of a screen, or an answer about none, names. */
    IHostAddress NOWHERE = new Block(BlockPos.ZERO);

    /** The computer standing in the block at {@code pos}. */
    static IHostAddress of(final BlockPos pos) {
        return new Block(pos.immutable());
    }

    /** The computer of the notebook {@code id}. */
    static IHostAddress of(final NotebookId id) {
        return new Notebook(id);
    }

    /** Writes {@code address} to {@code buf}, for a payload whose codec is written by hand. */
    static void write(final ByteBuf buf, final IHostAddress address) {
        switch (address) {
            case Block block -> {
                ByteBufCodecs.BOOL.encode(buf, false);
                BlockPos.STREAM_CODEC.encode(buf, block.pos());
            }
            case Notebook notebook -> {
                ByteBufCodecs.BOOL.encode(buf, true);
                UUIDUtil.STREAM_CODEC.encode(buf, notebook.id().value());
            }
        }
    }

    /** Reads an address {@link #write} put in {@code buf}. */
    static IHostAddress read(final ByteBuf buf) {
        return ByteBufCodecs.BOOL.decode(buf) ? new Notebook(new NotebookId(UUIDUtil.STREAM_CODEC.decode(buf)))
                : new Block(BlockPos.STREAM_CODEC.decode(buf));
    }

    /**
     * Reads an address {@link #asText} wrote, or none for text that is not one. A bare number is a block's packed
     * position, the form contexts were written in before notebooks had addresses of their own.
     */
    static Optional<IHostAddress> parse(final String text) {
        try {
            return Optional.of(text.startsWith(NOTEBOOK_MARK)
                    ? new Notebook(new NotebookId(UUID.fromString(text.substring(NOTEBOOK_MARK.length()))))
                    : new Block(BlockPos.of(Long.parseLong(text))));
        } catch (final IllegalArgumentException malformed) {
            return Optional.empty();
        }
    }

    /** The block the computer stands in, or none for a notebook, which is found by its identity. */
    @Nullable
    BlockPos blockPos();

    /** The address as one word, for a program that writes it into text it hands on: see {@link #parse}. */
    String asText();

    /** A computer that is a block: a desk computer, a Mainframe, a rack, a Floor Server. */
    record Block(BlockPos pos) implements IHostAddress {

        @Override
        public BlockPos blockPos() {
            return pos;
        }

        @Override
        public String asText() {
            return Long.toString(pos.asLong());
        }
    }

    /** A notebook's computer, wherever the notebook is. */
    record Notebook(NotebookId id) implements IHostAddress {

        @Override
        public @Nullable BlockPos blockPos() {
            return null;
        }

        @Override
        public String asText() {
            return NOTEBOOK_MARK + id.value();
        }
    }
}
