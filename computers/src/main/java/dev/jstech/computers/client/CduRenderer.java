/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.client.chain.ChainMachineRenderer;
import dev.jstech.computers.client.chain.ChainWork;
import dev.jstech.computers.plant.CduBlockEntity;
import dev.jstech.computers.plant.CoolingPlant;
import dev.jstech.core.client.machine.MachineWork;
import dev.jstech.core.client.model.kit.IKitDriver;
import dev.jstech.core.client.model.kit.KitBlockEntityRenderer;
import dev.jstech.core.machine.WorkChannels;
import dev.jstech.core.model.ModelAnimator;
import dev.jstech.core.multiblock.Orientation;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/**
 * Draws the CDU whole from its origin, as its approved design draws it (computers/docs/design/temperature.md): as it
 * begins to move water its pumps spin up and its loops fill, the racks' water coming down hot through its plates and
 * the plant's going up cold between them, and as it stops all of it drains; at rest otherwise.
 */
public final class CduRenderer implements IKitDriver<CduBlockEntity> {

    /* Its model's name under the machines' folder, by which the file of what it gives off lies beside it. */
    private static final String MODEL = "cdu";

    private CduRenderer() {
    }

    /** The renderer of the CDUs. */
    public static BlockEntityRenderer<CduBlockEntity> create(final BlockEntityRendererProvider.Context context) {
        return KitBlockEntityRenderer.<CduBlockEntity>of(CoolingPlant.CDU_MODEL).driver(new CduRenderer())
                .mostlyStill(ChainMachineRenderer::moving, cdu -> 0).build();
    }

    /** The work of {@code cdu}, brought up to now. */
    public static MachineWork work(final CduBlockEntity cdu) {
        return MachineWork.of(cdu, () -> MachineWork.Plan.of(ChainWork.model(MODEL), () -> true, cdu::running,
                working -> WorkChannels.NONE, () -> standing(cdu)));
    }

    @Override
    public void drive(final CduBlockEntity cdu, final ModelAnimator animator, final double seconds) {
        final MachineWork work = work(cdu);
        animator.stage(work.stages(), seconds);
        work.drawn();
    }

    /* How it stands, by the way its front looks. */
    private static Orientation standing(final CduBlockEntity cdu) {
        return switch (cdu.facing()) {
            case EAST -> Orientation.EAST;
            case SOUTH -> Orientation.SOUTH;
            case WEST -> Orientation.WEST;
            default -> Orientation.NORTH;
        };
    }
}
