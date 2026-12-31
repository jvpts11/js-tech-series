/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.monitor;

import dev.jstech.computers.gui.HoloPlane;
import dev.jstech.core.moving.MovingStructures;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * A click on what a Holographic Monitor projects, which is a click on the monitor: the picture is light in the air, no
 * block's, and a player presses it all the same. Whatever stands nearer than the picture keeps its own click.
 */
public final class HologramTouch {

    /* The projections drawn lately, by their monitor's block: which way each faces, how wide it is and when. */
    private static final Map<BlockPos, Projection> SEEN = new HashMap<>();
    /* How long after it was last drawn a projection is still there to press, in milliseconds. */
    private static final long GONE_AFTER = 500L;
    /* How far down on the plinth the click lands: the middle of the emitter's face, which opens its computer. */
    private static final double EMITTER = HologramPainter.EMITTER;

    private HologramTouch() {
    }

    /** Hands the game's bus what this answers, once, from the mod's client constructor. */
    public static void listen() {
        NeoForge.EVENT_BUS.addListener(InputEvent.InteractionKeyMappingTriggered.class, HologramTouch::onUse);
    }

    /** The monitor at {@code pos}, facing {@code facing}, projects something {@code width} blocks wide this frame. */
    static void drawn(final BlockPos pos, final Direction facing, final int width) {
        SEEN.put(pos.immutable(), new Projection(facing, width, Util.getMillis()));
    }

    private static void onUse(final InputEvent.InteractionKeyMappingTriggered event) {
        final Minecraft game = Minecraft.getInstance();
        final LocalPlayer player = game.player;
        if (!event.isUseItem() || event.getHand() != InteractionHand.MAIN_HAND || player == null
                || game.gameMode == null || SEEN.isEmpty()) {
            return;
        }
        final long now = Util.getMillis();
        SEEN.values().removeIf(one -> now - one.at() > GONE_AFTER);
        final Vec3 eye = player.getEyePosition();
        final Vec3 look = player.getViewVector(1.0F);
        double nearest = Math.min(player.blockInteractionRange(), distanceOfWhatIsAimedAt(game, eye));
        BlockPos pressed = null;
        for (final Map.Entry<BlockPos, Projection> one : SEEN.entrySet()) {
            final Vec3 foot = MovingStructures.inWorld(player.level(), Vec3.atBottomCenterOf(one.getKey()));
            final double away = HoloPlane.hit(new double[]{eye.x - foot.x, eye.y - foot.y, eye.z - foot.z},
                    new double[]{look.x, look.y, look.z}, one.getValue().facing().getAxis() == Direction.Axis.X,
                    one.getValue().width(), HologramPainter.FOOT);
            if (away >= 0 && away < nearest && player.canInteractWithBlock(one.getKey(), 0.0)) {
                nearest = away;
                pressed = one.getKey();
            }
        }
        if (pressed == null) {
            return;
        }
        event.setCanceled(true);
        event.setSwingHand(true);
        game.gameMode.useItemOn(player, InteractionHand.MAIN_HAND, new BlockHitResult(
                Vec3.atBottomCenterOf(pressed).add(0, EMITTER, 0), Direction.UP, pressed, false));
    }

    /* How far the block or entity under the crosshair is, or further than anything when it is on neither. */
    private static double distanceOfWhatIsAimedAt(final Minecraft game, final Vec3 eye) {
        final HitResult hit = game.hitResult;
        return hit == null || hit.getType() == HitResult.Type.MISS ? Double.MAX_VALUE
                : hit.getLocation().distanceTo(eye);
    }

    private record Projection(Direction facing, int width, long at) {
    }
}
