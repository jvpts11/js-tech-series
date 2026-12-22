/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.ComputingLooks;
import dev.jstech.computers.blockentity.QuantumComputerBlockEntity;
import dev.jstech.computers.quantum.QuantumStatus;
import dev.jstech.core.client.model.kit.IKitDriver;
import dev.jstech.core.client.model.kit.KitBlockEntityRenderer;
import dev.jstech.core.model.ModelAnimator;
import dev.jstech.core.model.ModelPose;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.FastColor;

/**
 * Draws the quantum computer from its console (computers/docs/design/quantum.md): the glass case with its gold
 * chandelier, the processor's module at its foot once one is set there, its window lit violet while it works on a
 * problem and breathing as it does, and the line along its cap, cyan once it is cold and amber on its way down.
 */
public final class QuantumComputerRenderer implements IKitDriver<QuantumComputerBlockEntity> {

    private static final String MODULE = "module";
    private static final String GLOW = "qpu_glow";
    private static final String READY = "lamp_ready";
    private static final String COOLING = "lamp_cooling";
    /* How fast the processor's window breathes, in turns a second, and how dim it goes, out of 255. */
    private static final double BREATHS = 0.8;
    private static final int DIMMEST = 120;
    private static final int BRIGHTEST = 255;

    private QuantumComputerRenderer() {
    }

    /** The renderer of the quantum computers, drawn within their whole box. */
    public static BlockEntityRenderer<QuantumComputerBlockEntity> create(
            final BlockEntityRendererProvider.Context context) {
        return KitBlockEntityRenderer.<QuantumComputerBlockEntity>look(ComputingLooks.QUANTUM_COMPUTER)
                .driver(new QuantumComputerRenderer())
                .drawnWhile(QuantumComputerBlockEntity::formed)
                .box(QuantumComputerBlockEntity::renderBox)
                .build();
    }

    /* Nothing in it moves by clips: its module, its window and its lamps are bones shown or hidden. */
    @Override
    public void drive(final QuantumComputerBlockEntity computer, final ModelAnimator animator, final double seconds) {
    }

    @Override
    public void move(final QuantumComputerBlockEntity computer, final ModelPose pose, final double seconds) {
        final QuantumStatus status = computer.shown();
        final boolean fitted = !computer.moduleStack().isEmpty();
        show(pose, MODULE, fitted);
        show(pose, GLOW, fitted && computer.solving());
        show(pose, READY, status == QuantumStatus.ONLINE);
        show(pose, COOLING, status == QuantumStatus.COOLING || status == QuantumStatus.CALIBRATING
                || status.lacking());
        final int glow = pose.index(GLOW);
        if (glow >= 0 && computer.solving()) {
            final double wave = 0.5 + 0.5 * Math.sin(seconds * BREATHS * 2.0 * Math.PI);
            final int bright = (int) Math.round(DIMMEST + (BRIGHTEST - DIMMEST) * wave);
            pose.setTint(glow, FastColor.ARGB32.color(bright, bright, bright));
        }
    }

    @Override
    public boolean movesBones() {
        return true;
    }

    private static void show(final ModelPose pose, final String bone, final boolean shown) {
        final int index = pose.index(bone);
        if (index >= 0) {
            pose.setHidden(index, !shown);
        }
    }
}
