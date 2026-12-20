/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.ComputingLooks;
import dev.jstech.computers.blockentity.SeismicStationBlockEntity;
import dev.jstech.core.client.model.kit.IKitDriver;
import dev.jstech.core.client.model.kit.KitBlockEntityRenderer;
import dev.jstech.core.model.ModelAnimator;
import dev.jstech.core.model.ModelPose;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/**
 * Draws a Seismic Survey Station (computers/docs/design/servers-and-racks.md) as its rig: while it records, its
 * reaction mass rises on its guides and strikes the ground, and its beacon turns; at rest it stands still.
 */
public final class SeismicStationRenderer implements IKitDriver<SeismicStationBlockEntity> {

    private static final String CHANNEL = "main";
    private static final String WORK = "work";
    private static final String IDLE = "idle";

    private SeismicStationRenderer() {
    }

    /** The renderer of the stations. */
    public static BlockEntityRenderer<SeismicStationBlockEntity> create(
            final BlockEntityRendererProvider.Context context) {
        return KitBlockEntityRenderer.<SeismicStationBlockEntity>look(ComputingLooks.SEISMIC_STATION)
                .driver(new SeismicStationRenderer()).build();
    }

    @Override
    public void drive(final SeismicStationBlockEntity station, final ModelAnimator animator, final double seconds) {
        animator.play(CHANNEL, station.surveying() ? WORK : IDLE, seconds);
    }

    @Override
    public void move(final SeismicStationBlockEntity station, final ModelPose pose, final double seconds) {
    }
}
