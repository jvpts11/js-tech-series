/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.moving;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.jstech.core.uuid.StructureUuid;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.nbt.CompoundTag;

/**
 * The structures of a dimension that ride other mods' moving structures, kept with the world in place of the chunks
 * they stand over ({@link StructureRides}): each one's save, as its entity would write it, so it is made again
 * whenever the structure it rides comes back into the level, wherever that is then.
 *
 * @param riders each riding structure's save, by its id
 */
public record RideBook(Map<StructureUuid, CompoundTag> riders) {

    /** A dimension where nothing rides. */
    public static final RideBook EMPTY = new RideBook(Map.of());
    public static final Codec<RideBook> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Rider.CODEC.listOf().fieldOf("riders").forGetter(book -> book.riders().entrySet().stream()
                    .map(entry -> new Rider(entry.getKey(), entry.getValue())).toList())
    ).apply(instance, riders -> {
        final Map<StructureUuid, CompoundTag> byId = new HashMap<>();
        for (final Rider rider : riders) {
            byId.put(rider.structure(), rider.save());
        }
        return new RideBook(byId);
    }));

    public RideBook {
        riders = Map.copyOf(riders);
    }

    /** This book keeping {@code save} for the structure {@code id}, in place of what it kept for it. */
    public RideBook kept(final StructureUuid id, final CompoundTag save) {
        final Map<StructureUuid, CompoundTag> byId = new HashMap<>(riders);
        byId.put(id, save);
        return new RideBook(byId);
    }

    /** This book without the structure {@code id}; one it does not keep changes nothing. */
    public RideBook without(final StructureUuid id) {
        if (!riders.containsKey(id)) {
            return this;
        }
        final Map<StructureUuid, CompoundTag> byId = new HashMap<>(riders);
        byId.remove(id);
        return new RideBook(byId);
    }

    /** One riding structure, as it is written. */
    private record Rider(StructureUuid structure, CompoundTag save) {

        static final Codec<Rider> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                StructureUuid.CODEC.fieldOf("structure").forGetter(Rider::structure),
                CompoundTag.CODEC.fieldOf("save").forGetter(Rider::save)
        ).apply(instance, Rider::new));
    }
}
