/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.light;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.ApiStatus;

/**
 * Things that shine a little on the player's game and not at all in the game's own light: a computer's screen, which
 * lights the desk before it in a dark room, and yet keeps no monster away and grows no crop. A block entity that shines
 * so says how ({@link IFaintLight}) and is kept here from its loading on the player's game until it goes; its light is
 * drawn as every lamp's is, only while the player has the Core's light on.
 *
 * <pre>{@code
 * public void onLoad() {
 *     super.onLoad();
 *     FaintLights.show(this);
 * }
 *
 * public void setRemoved() {
 *     super.setRemoved();
 *     FaintLights.hide(this);
 * }
 * }</pre>
 */
@ApiStatus.Experimental
public final class FaintLights {

    private static final Set<BlockEntity> SEEN = Collections.synchronizedSet(Collections.newSetFromMap(
            new WeakHashMap<>()));

    private FaintLights() {
    }

    /** Keeps {@code entity} among what shines, on the player's game; on the server it is nothing. */
    public static <T extends BlockEntity & IFaintLight> void show(final T entity) {
        final Level level = entity.getLevel();
        if (level != null && level.isClientSide()) {
            SEEN.add(entity);
        }
    }

    /** Lets {@code entity} go. */
    public static <T extends BlockEntity & IFaintLight> void hide(final T entity) {
        SEEN.remove(entity);
    }

    /** Tells {@code each} what shines in {@code level} now. */
    public static void each(final Level level, final IEach each) {
        final List<BlockEntity> seen;
        synchronized (SEEN) {
            seen = List.copyOf(SEEN);
        }
        for (final BlockEntity entity : seen) {
            if (entity.getLevel() == level && !entity.isRemoved() && entity instanceof IFaintLight light) {
                final int shines = light.faintLevel();
                if (shines > 0) {
                    each.lit(light.faintPlace(), shines, light.faintShine());
                }
            }
        }
    }

    /** A block entity that shines a little. */
    public interface IFaintLight {

        /** How far it lights, as a level from 1 to 15; 0 while it is dark. */
        int faintLevel();

        /** Its colour and how strong it is: a screen about a fifth of a lamp. */
        LightColours.Shine faintShine();

        /** Where its light comes from: the place before its face. */
        BlockPos faintPlace();
    }

    /** Told each thing that shines. */
    @FunctionalInterface
    public interface IEach {

        /** Light of {@code level} and {@code shine} comes from {@code at}. */
        void lit(BlockPos at, int level, LightColours.Shine shine);
    }
}
