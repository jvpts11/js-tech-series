/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.moving;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.jstech.core.client.multiblock.FormedMeshes;
import dev.jstech.core.moving.MovingStructures;
import dev.jstech.core.moving.StructureFrame;
import dev.jstech.core.moving.StructurePose;
import dev.jstech.core.moving.StructureRays;
import dev.jstech.core.moving.StructureSeatEntity;
import dev.jstech.core.moving.YardLayout;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.client.event.RenderHighlightEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;

/**
 * The player aiming at a block of a moving structure: the game's aim hits the block through the rays that see
 * structures, with the place it was hit at in the world, as every reader of the game's aim takes it (how far the aim
 * reaches, for one, which Create reads to know whether a click is on its contraptions). The player's click must name
 * the place on the block itself, where the server checks it, so the same place in the yard's places is kept beside
 * the aim ({@link #onBlock}) and the click is turned to it as the game sends it. And the outline round the block aimed
 * at is drawn where the block is, turned as the structure is.
 */
public final class StructureAim {

    /* The outline's colour, as the game's own: black, less than half seen. */
    private static final float OUTLINE_ALPHA = 0.4F;
    /* How far into its tick the frame whose aim is being found is drawn; none while no aim is being found. */
    private static float aiming = Float.NaN;
    /*
     * The game's aim at a block aboard a moving structure, as the game found it in the world, and the same aim with
     * its place on the block in the yard's places, read from the frame the aim was found for; none while the game's
     * aim is on no structure's block.
     */
    private static @Nullable BlockHitResult aimInWorld;
    private static @Nullable BlockHitResult aimOnBlock;

    private StructureAim() {
    }

    static void listen() {
        NeoForge.EVENT_BUS.addListener(RenderHighlightEvent.Block.class, StructureAim::onHighlight);
    }

    /**
     * The game is about to find the player's aim for a frame drawn {@code partialTick} into its tick: the rays meet
     * the structures as that frame draws them ({@code IStructureBody#aimFrame}), not as they stand at its tick's end,
     * which, going, would put the crosshair on another block than the one drawn under it.
     */
    public static void beforePick(final float partialTick) {
        aiming = partialTick;
        // A sitter's eyes stand in their seat's back: their aim passes through their own seat to what is before it.
        final Entity camera = Minecraft.getInstance().getCameraEntity();
        StructureRays.passing(camera != null && camera.getVehicle() instanceof StructureSeatEntity seat
                ? seat.seat() : null);
    }

    /** The game found the player's aim for the frame. */
    public static void aimed() {
        aiming = Float.NaN;
        StructureRays.passing(null);
    }

    /**
     * After the game aimed: an aim at a structure's block keeps the place it met in the world, and the same place on
     * the block in the yard's places, read from the frame the aim was found for, is kept beside it.
     */
    public static void afterPick(final Minecraft game) {
        aimInWorld = null;
        aimOnBlock = null;
        if (!(game.hitResult instanceof BlockHitResult hit) || game.level == null) {
            return;
        }
        final BlockPos block = hit.getBlockPos();
        final Vec3 at = hit.getLocation();
        if (!YardLayout.isYardBlock(block.getX()) || YardLayout.isYard(at.x)) {
            return;
        }
        final ClientStructure structure = ClientMovingStructures.byPlot(YardLayout.plotOfBlock(block.getX(),
                block.getZ()));
        if (structure == null) {
            return;
        }
        final StructureFrame frame = structure.aimFrame();
        final Vec3 onBlock = new Vec3(frame.yardX(at.x, at.y, at.z), frame.yardY(at.x, at.y, at.z),
                frame.yardZ(at.x, at.y, at.z));
        aimInWorld = hit;
        aimOnBlock = new BlockHitResult(onBlock, hit.getDirection(), block, hit.isInside());
    }

    /**
     * {@code hit} as the block it is on names it: the game's aim at a block aboard a moving structure, with its place
     * on the block in the yard's places, where the block stands and the server checks a click; any other hit as it
     * is.
     */
    public static BlockHitResult onBlock(final BlockHitResult hit) {
        final BlockHitResult aboard = aimOnBlock;
        return aboard != null && hit == aimInWorld ? aboard : hit;
    }

    /* How far into its tick the frame whose aim is being found is drawn; not a number while none is. */
    static float aimingAt() {
        return aiming;
    }

    private static void onHighlight(final RenderHighlightEvent.Block event) {
        final BlockPos block = event.getTarget().getBlockPos();
        if (!YardLayout.isYardBlock(block.getX())) {
            return;
        }
        final Minecraft game = Minecraft.getInstance();
        final Level level = game.level;
        final ClientStructure structure = level == null ? null : ClientMovingStructures.byPlot(
                YardLayout.plotOfBlock(block.getX(), block.getZ()));
        event.setCanceled(true);
        if (structure == null || MovingStructures.at(level, block) != structure) {
            return;
        }
        final BlockState state = level.getBlockState(block);
        if (state.isAir()) {
            return;
        }
        final VoxelShape shape = state.getShape(level, block, CollisionContext.of(event.getCamera().getEntity()));
        final Vec3 camera = event.getCamera().getPosition();
        final StructurePose drawn = structure.drawnAt(event.getDeltaTracker().getGameTimeDeltaPartialTick(false));
        final PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(drawn.x() - camera.x, drawn.y() - camera.y, drawn.z() - camera.z);
        pose.mulPose(new Quaternionf((float) drawn.qx(), (float) drawn.qy(), (float) drawn.qz(), (float) drawn.qw()));
        pose.translate((float) (block.getX() - structure.pivotX()), (float) (block.getY() - structure.pivotY()),
                (float) (block.getZ() - structure.pivotZ()));
        final PoseStack.Pose at = pose.last();
        final VertexConsumer lines = event.getMultiBufferSource().getBuffer(RenderType.lines());
        // A block of a formed structure aboard is outlined by its model's faces, or the whole piece aimed at, as on
        // the ground, by the place aimed at on it in the yard's places, as the block's.
        final Vec3 aimed = onBlock(event.getTarget()).getLocation();
        if (FormedMeshes.outline(level, block, state, aimed, (x1, y1, z1, x2, y2, z2) ->
                FormedMeshes.line(lines, at, (float) x1, (float) y1, (float) z1, (float) x2, (float) y2,
                        (float) z2))) {
            pose.popPose();
            return;
        }
        shape.forAllEdges((x1, y1, z1, x2, y2, z2) -> {
            final float dx = (float) (x2 - x1);
            final float dy = (float) (y2 - y1);
            final float dz = (float) (z2 - z1);
            final float length = Mth.sqrt(dx * dx + dy * dy + dz * dz);
            lines.addVertex(at, (float) x1, (float) y1, (float) z1).setColor(0F, 0F, 0F, OUTLINE_ALPHA)
                    .setNormal(at, dx / length, dy / length, dz / length);
            lines.addVertex(at, (float) x2, (float) y2, (float) z2).setColor(0F, 0F, 0F, OUTLINE_ALPHA)
                    .setNormal(at, dx / length, dy / length, dz / length);
        });
        pose.popPose();
    }
}
