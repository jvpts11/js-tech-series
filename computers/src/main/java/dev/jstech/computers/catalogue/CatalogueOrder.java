/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.catalogue;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * An order sent to the software catalogue and paid for: what was asked, and when it comes down. It keeps what was asked
 * by its id and not the disks, so what they are is worked out as the parcel is packed.
 *
 * @param due   the game tick it comes down at
 * @param lines what was asked
 * @param told  whether its player was told it waits for them to be under a sky
 */
public record CatalogueOrder(long due, List<Line> lines, boolean told) {

    public static final Codec<CatalogueOrder> CODEC = RecordCodecBuilder.create(inst -> inst.group(
            Codec.LONG.fieldOf("due").forGetter(CatalogueOrder::due),
            Line.CODEC.listOf().fieldOf("lines").forGetter(CatalogueOrder::lines),
            Codec.BOOL.optionalFieldOf("told", false).forGetter(CatalogueOrder::told)
    ).apply(inst, CatalogueOrder::new));
    /** How many things an order holds at most, all its lines counted: a parcel's worth. */
    public static final int MOST = 48;

    public CatalogueOrder {
        lines = List.copyOf(lines);
    }

    /** How many things {@code lines} ask for. */
    public static int things(final List<Line> lines) {
        return lines.stream().mapToInt(Line::count).sum();
    }

    /** The same order, its player told that it waits. */
    public CatalogueOrder asTold() {
        return new CatalogueOrder(due, lines, true);
    }

    /** The disks it is sent as. What nothing goes by any more, the mod that brought it gone, is left out. */
    public List<ItemStack> disks() {
        final List<ItemStack> disks = new ArrayList<>();
        for (final Line line : lines) {
            Catalogue.find(line.id(), line.system()).ifPresent(sold -> {
                for (int one = 0; one < line.count(); one++) {
                    sold.disks().forEach(disk -> disks.add(disk.copy()));
                }
            });
        }
        return disks;
    }

    /**
     * One line of an order: so many of one system or program.
     *
     * @param id     the system or the program
     * @param system whether it is a system
     * @param count  how many
     */
    public record Line(ResourceLocation id, boolean system, int count) {

        public static final Codec<Line> CODEC = RecordCodecBuilder.create(inst -> inst.group(
                ResourceLocation.CODEC.fieldOf("id").forGetter(Line::id),
                Codec.BOOL.optionalFieldOf("system", false).forGetter(Line::system),
                Codec.intRange(1, MOST).optionalFieldOf("count", 1).forGetter(Line::count)
        ).apply(inst, Line::new));
        public static final StreamCodec<ByteBuf, Line> STREAM_CODEC = StreamCodec.composite(
                ResourceLocation.STREAM_CODEC, Line::id,
                ByteBufCodecs.BOOL, Line::system,
                ByteBufCodecs.VAR_INT, Line::count,
                Line::new);
    }
}
