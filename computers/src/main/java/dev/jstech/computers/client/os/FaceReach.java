/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.core.moving.MovingStructures;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

/**
 * What a window drawn on a monitor's face in the world may ask its machine: what it shows, read as anybody looking at
 * the glass may read it, by a player near enough the machine for the face to be in sight, and less often than at the
 * screen, since a face is only looked at.
 */
public final class FaceReach {

    /** How often a window on a face asks its machine again for what it shows. */
    public static final long ASK_EVERY_MS = 5_000L;

    private FaceReach() {
    }

    /** Whether this player is near enough the machine at {@code host} for a face showing it to ask it anything. */
    public static boolean near(final BlockPos host) {
        final LocalPlayer player = Minecraft.getInstance().player;
        return player != null && player.distanceToSqr(MovingStructures.inWorld(player.level(),
                Vec3.atCenterOf(host))) <= ComputerAccess.FACE_REACH * ComputerAccess.FACE_REACH;
    }

    /**
     * Whether a window last asking at {@code askedAt} asks its machine now: at the screen once {@code everyMs} has gone
     * by; on a face once {@link #ASK_EVERY_MS} has, and only from near enough.
     */
    public static boolean due(final BlockPos host, final long askedAt, final long now, final long everyMs) {
        if (!OffscreenDesktop.drawingFace()) {
            return now - askedAt >= everyMs;
        }
        return now - askedAt >= Math.max(everyMs, ASK_EVERY_MS) && near(host);
    }
}
