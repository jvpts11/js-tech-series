/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.ComputingLooks;
import dev.jstech.computers.blockentity.FloorServerBlockEntity;
import dev.jstech.computers.rack.RackChassis;
import dev.jstech.core.client.model.kit.IKitDriver;
import dev.jstech.core.client.model.kit.KitBlockEntityRenderer;
import dev.jstech.core.model.ModelAnimator;
import dev.jstech.core.model.ModelPose;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/**
 * Draws a Floor Server as its approved model (computers/docs/design/computers.md): lying on the floor with its top
 * cover off, the board inside seen from above with its heat sinks, its memory and the cards on its riser, its two
 * supplies at the back and its five fans turning while its server runs. A server holds as many modules as a rack
 * server, so the model's last row of them is never drawn.
 */
public final class FloorServerRenderer implements IKitDriver<FloorServerBlockEntity> {

    /* The cover comes off; the slot draws the Floor Server closed, the world opened. */
    private static final String COVER = "top_cover";
    /* The model's twelve modules, of which the server's memory fills the first. */
    private static final String[] MODULES = DeviceLamps.numbered("ram_", 12);
    private static final ModelFacts<PartModels.Spins> FANS = new ModelFacts<>(model -> PartModels.Spins.of(
            model.bones()));

    private FloorServerRenderer() {
    }

    /** The renderer of the Floor Servers, drawn within each one's whole box. */
    public static BlockEntityRenderer<FloorServerBlockEntity> create(
            final BlockEntityRendererProvider.Context context) {
        return KitBlockEntityRenderer.<FloorServerBlockEntity>look(ComputingLooks.FLOOR_SERVER)
                .driver(new FloorServerRenderer())
                .box(FloorServerBlockEntity::renderBox)
                .build();
    }

    @Override
    public void drive(final FloorServerBlockEntity floor, final ModelAnimator animator, final double seconds) {
    }

    @Override
    public void move(final FloorServerBlockEntity floor, final ModelPose pose, final double seconds) {
        DeviceLamps.show(pose, COVER, false);
        for (int k = 0; k < MODULES.length; k++) {
            DeviceLamps.show(pose, MODULES[k], k < RackChassis.MEMORY);
        }
        if (floor.anyBayOn()) {
            FANS.of(pose.model()).turn(pose, PartModels.fanTurn(seconds));
        }
    }

    @Override
    public boolean movesBones() {
        return true;
    }
}
