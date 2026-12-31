/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.jstech.computers.ComputingLooks;
import dev.jstech.computers.blockentity.SubframeBlockEntity;
import dev.jstech.computers.mainframe.MainframeSide;
import dev.jstech.core.client.model.kit.KitInstance;
import dev.jstech.core.model.ModelPose;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;

import static dev.jstech.computers.blockentity.AbstractCabinetComputerBlockEntity.DISK_SLOTS;
import static dev.jstech.computers.blockentity.AbstractCabinetComputerBlockEntity.DISK_SLOTS_START;
import static dev.jstech.computers.blockentity.AbstractCabinetComputerBlockEntity.PSU_SLOT;

/**
 * Draws a Subframe: a cabinet as the Mainframe's ({@link CabinetRenderer}), whose parts are behind a door that swings.
 * Its board stands across the cabinet, made to fit between its walls; each disk's front says what it holds and its
 * supply's says its watts; a strip of light over the board comes on with the door.
 */
public final class SubframeRenderer extends CabinetRenderer<SubframeBlockEntity> {

    private static final String WORK_CLIP = "animation.subframe.work";
    private static final String DOOR = "door";
    /* How far the door opens, in degrees. */
    private static final float DOOR_OPEN = 112f;
    private static final String INSIDE_LAMP = "inside_lamp_glow";
    private static final String LAMP_RUN = "lamp_run_glow";
    private static final String LAMP_NET = "lamp_net_glow";
    private static final String LAMP_FAULT = "lamp_fault_glow";
    private static final String SUPPLY = "psu_face";
    private static final String SPARE = "spare_face";
    private static final String SPARE_BLANK = "spare_blank";
    private static final String[] DISK_FACES = DeviceLamps.numbered("disk_face_", DISK_SLOTS);
    private static final String[] DISK_LIGHTS = lit("disk_lamp_");
    /* The width between the cabinet's walls a board has, in blocks, and the most a small one is drawn larger. */
    private static final double BOARD_ROOM = 13.4 / 16.0;
    private static final float BOARD_MOST = 1.27f;
    /* How wide the words on a disk's front and on the supply's may be, in blocks. */
    private static final float DISK_ROOM = 4.4f / 16.0f;
    private static final float SUPPLY_ROOM = 4.0f / 16.0f;

    SubframeRenderer() {
        super(WORK_CLIP, null);
    }

    /** The renderer of the Subframes, drawn within each one's whole box, its door's swing included. */
    public static BlockEntityRenderer<SubframeBlockEntity> create(final BlockEntityRendererProvider.Context context) {
        return build(ComputingLooks.SUBFRAME, new SubframeRenderer());
    }

    @Override
    public void move(final SubframeBlockEntity cabinet, final ModelPose pose, final double seconds) {
        super.move(cabinet, pose, seconds);
        final float open = cabinet.doorAt(seconds);
        final int door = pose.index(DOOR);
        if (door >= 0) {
            pose.addEuler(door, 0f, DOOR_OPEN * open, 0f);
        }
        DeviceLamps.show(pose, INSIDE_LAMP, open > 0f);
    }

    /* What stands inside is drawn only while the door lets it be seen. */
    @Override
    public void draw(final SubframeBlockEntity cabinet, final KitInstance model, final PoseStack poses,
                     final MultiBufferSource buffers, final int light, final int overlay, final float partialTick) {
        if (!cabinet.doorAjar()) {
            return;
        }
        super.draw(cabinet, model, poses, buffers, light, overlay, partialTick);
        words(cabinet, model, DISK_ROOM, SUPPLY_ROOM, poses, buffers, light);
    }

    @Override
    protected void moveOwn(final SubframeBlockEntity cabinet, final ModelPose pose) {
        final boolean running = cabinet.visualRunning();
        final boolean valid = cabinet.visualBuildValid();
        DeviceLamps.show(pose, LAMP_RUN, running && valid);
        DeviceLamps.show(pose, LAMP_NET, running && cabinet.visualNetworked());
        DeviceLamps.show(pose, LAMP_FAULT, running && !valid);
        for (int bay = 0; bay < DISK_SLOTS; bay++) {
            final boolean in = cabinet.hardwareInstalled(DISK_SLOTS_START + bay);
            DeviceLamps.show(pose, DISK_FACES[bay], in);
            DeviceLamps.show(pose, DISK_LIGHTS[bay], in && running);
        }
        final boolean spare = !cabinet.spare().getStackInSlot(0).isEmpty();
        DeviceLamps.show(pose, SUPPLY, cabinet.hardwareInstalled(PSU_SLOT));
        DeviceLamps.show(pose, SPARE, spare);
        DeviceLamps.show(pose, SPARE_BLANK, !spare);
        for (final MainframeSide side : MainframeSide.values()) {
            DeviceLamps.show(pose, side.cover(), cabinet.sideCovers().on(side, cabinet.moduleSides()));
        }
    }

    /**
     * The board as wide as the room between the walls lets it be, a small one a little larger than it was made, its
     * foot on its shelf, its middle at the cabinet's and its back against the back.
     */
    @Override
    protected void fitBoard(final PartModels.Part board, final PoseStack poses) {
        final AABB box = board.model().bounds();
        final float size = (float) Math.min(BOARD_MOST, BOARD_ROOM / box.getZsize());
        poses.scale(size, size, size);
        poses.translate(-box.minX, -box.minY, -box.getCenter().z);
    }

    private static String[] lit(final String bone) {
        final List<String> names = new ArrayList<>();
        for (final String name : DeviceLamps.numbered(bone, DISK_SLOTS)) {
            names.add(name + "_glow");
        }
        return names.toArray(String[]::new);
    }
}
