/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.moving;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.jstech.core.JsCore;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;

/**
 * Rides a moving structure of another mod, a contraption of Create's: each tick the structure stands where that one
 * has the origin of its own places, turned as it turns them, so its blocks go on where they stood among the other
 * mod's blocks ({@link StructureRides}). While the other one is not in the level the structure stands where it is.
 *
 * @param mover the other mod's structure ridden, by its entity's id
 */
public record RideMotion(UUID mover) implements IStructureMotion {

    public static final ResourceLocation TYPE = ResourceLocation.fromNamespaceAndPath(JsCore.MODID, "ride");
    public static final MapCodec<RideMotion> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            UUIDUtil.CODEC.fieldOf("mover").forGetter(RideMotion::mover)
    ).apply(instance, RideMotion::new));

    @Override
    public Step step(final StructurePose now, final Context context) {
        final Entity ridden = context.world() instanceof ServerLevel level ? level.getEntity(mover) : null;
        final StructurePose there = ridden == null ? null : ForeignMovers.poseOf(ridden, 1f);
        // Where the other one stands still, so does it: held still, it tells nobody anything.
        return new Step(there == null || there.equals(now) ? now : there, this);
    }

    @Override
    public ResourceLocation type() {
        return TYPE;
    }

    /* It finds the structure it rides in the level, on the server's own thread. */
    @Override
    public boolean readsWorld() {
        return true;
    }
}
