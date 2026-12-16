/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.ComputingLooks;
import dev.jstech.computers.block.WanGatewayStructure;
import dev.jstech.computers.blockentity.WanGatewayBlockEntity;
import dev.jstech.core.model.ModelPose;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/**
 * Draws a WAN Gateway Computer as a cabinet does ({@link CabinetRenderer}), and its line bay the way a telecom shelf
 * shows its line cards: a line module for each port whose WAN Interface Card is in, a blank where none is, each with
 * its port's number on a plate at its top, and on each module the green lamp of a line up or, while the gateway runs,
 * the red one of a line down. Its back port carries the same lamp beside its number, as a network card's port does.
 */
public final class WanGatewayRenderer extends CabinetRenderer<WanGatewayBlockEntity> {

    private static final String WORK_CLIP = "animation.wan_gateway.work";
    private static final String[] MODULES = DeviceLamps.numbered("line_", WanGatewayStructure.PORTS, 1);
    private static final String[] BLANKS = DeviceLamps.numbered("line_blank_", WanGatewayStructure.PORTS, 1);
    private static final String[] UP_LAMPS = DeviceLamps.numbered("line_ok_", WanGatewayStructure.PORTS, 1);
    private static final String[] DOWN_LAMPS = DeviceLamps.numbered("line_alarm_", WanGatewayStructure.PORTS, 1);
    /* The back port's lamps and the plates with the port's number on a module and on a blank. */
    private static final String[] PORT_UP_LAMPS = DeviceLamps.numbered("port_ok_", WanGatewayStructure.PORTS, 1);
    private static final String[] PORT_DOWN_LAMPS = DeviceLamps.numbered("port_alarm_", WanGatewayStructure.PORTS, 1);
    private static final String[] MODULE_NUMBERS = new String[WanGatewayStructure.PORTS];
    private static final String[] BLANK_NUMBERS = new String[WanGatewayStructure.PORTS];

    static {
        for (int i = 0; i < WanGatewayStructure.PORTS; i++) {
            MODULE_NUMBERS[i] = MODULES[i] + "_number";
            BLANK_NUMBERS[i] = BLANKS[i] + "_number";
        }
    }

    private WanGatewayRenderer() {
        super(WORK_CLIP);
    }

    /** The renderer of the gateways; the cabinet spans sixteen blocks, so it is drawn within its whole box. */
    public static BlockEntityRenderer<WanGatewayBlockEntity> create(final BlockEntityRendererProvider.Context context) {
        return build(ComputingLooks.WAN_GATEWAY, new WanGatewayRenderer());
    }

    @Override
    protected void moveOwn(final WanGatewayBlockEntity gateway, final ModelPose pose) {
        final boolean running = gateway.visualRunning();
        for (int i = 0; i < WanGatewayStructure.PORTS; i++) {
            final int line = gateway.line(i + 1);
            final boolean module = line != WanGatewayBlockEntity.LINE_NONE;
            final boolean up = line == WanGatewayBlockEntity.LINE_UP;
            final boolean down = running && line == WanGatewayBlockEntity.LINE_DOWN;
            DeviceLamps.show(pose, MODULES[i], module);
            DeviceLamps.show(pose, MODULE_NUMBERS[i], module);
            DeviceLamps.show(pose, BLANKS[i], !module);
            DeviceLamps.show(pose, BLANK_NUMBERS[i], !module);
            DeviceLamps.show(pose, UP_LAMPS[i], up);
            DeviceLamps.show(pose, DOWN_LAMPS[i], down);
            DeviceLamps.show(pose, PORT_UP_LAMPS[i], up);
            DeviceLamps.show(pose, PORT_DOWN_LAMPS[i], down);
        }
    }
}
