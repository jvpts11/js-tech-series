/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.ComputingLooks;
import dev.jstech.computers.blockentity.ImmersionTankBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.plant.ImmersionFluids;
import dev.jstech.core.client.model.kit.IKitDriver;
import dev.jstech.core.client.model.kit.KitBlockEntityRenderer;
import dev.jstech.core.model.ModelAnimator;
import dev.jstech.core.model.ModelBone;
import dev.jstech.core.model.ModelData;
import dev.jstech.core.model.ModelPose;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

import java.util.ArrayList;
import java.util.List;

/**
 * Draws the immersion tank from its origin (computers/docs/design/servers-and-racks.md): one model in the racks'
 * family, each seat a bone for every server that can stand in it, only the one seated showing, a 2U server's bone
 * over its two seats; its fluid, the oil or the two-phase fluid with its vapour and coil, the servers seen through it;
 * in two-phase, bubbles rising from the chips while its servers run. Its servers' fans are stopped: none turn.
 */
public final class ImmersionTankRenderer implements IKitDriver<ImmersionTankBlockEntity> {

    private static final String SEAT = "seat_";
    private static final String SINGLE = "fluid_single";
    private static final String TWO_PHASE = "fluid_two_phase";
    private static final String VAPOUR = "vapour";
    private static final String CONDENSER = "condenser";
    private static final String[] BUBBLES = {"bubbles_1", "bubbles_2", "bubbles_3"};
    /* How many times a second the bubbles' rows take their turn. */
    private static final double BUBBLE_STEPS = 4.0;
    /* The bones of the seats, worked out once from their names: seat_<seat>_<unit>. */
    private static final ModelFacts<List<SeatBone>> SEAT_BONES = new ModelFacts<>(ImmersionTankRenderer::seatBonesOf);

    private ImmersionTankRenderer() {
    }

    /** The renderer of the tank, drawn within its whole box. */
    public static BlockEntityRenderer<ImmersionTankBlockEntity> create(
            final BlockEntityRendererProvider.Context context) {
        return KitBlockEntityRenderer.<ImmersionTankBlockEntity>look(ComputingLooks.IMMERSION_TANK)
                .driver(new ImmersionTankRenderer())
                .box(ImmersionTankBlockEntity::renderBox)
                .build();
    }

    /* Nothing in it moves by clips: its seats and fluids are bones shown or hidden. */
    @Override
    public void drive(final ImmersionTankBlockEntity tank, final ModelAnimator animator, final double seconds) {
    }

    @Override
    public void move(final ImmersionTankBlockEntity tank, final ModelPose pose, final double seconds) {
        for (final SeatBone bone : SEAT_BONES.of(pose.model())) {
            final int seated = tank.unitCodeAt(bone.seat());
            pose.setHidden(bone.index(), seated == ServerRackBlockEntity.UNIT_NONE
                    || !bone.unit().equals(ServerRackBlockEntity.UNIT_BONES[seated]));
        }
        final ImmersionFluids.Kind fluid = ImmersionFluids.Kind.byId(tank.fluidShown());
        final boolean twoPhase = fluid == ImmersionFluids.Kind.TWO_PHASE;
        DeviceLamps.show(pose, SINGLE, fluid == ImmersionFluids.Kind.SINGLE_PHASE);
        DeviceLamps.show(pose, TWO_PHASE, twoPhase);
        DeviceLamps.show(pose, VAPOUR, twoPhase);
        DeviceLamps.show(pose, CONDENSER, twoPhase);
        // One row of bubbles at a time, rising in turn, while the fluid boils on running chips.
        final boolean boiling = twoPhase && tank.anyBayOn();
        final int step = (int) Math.floor(seconds * BUBBLE_STEPS) % BUBBLES.length;
        for (int i = 0; i < BUBBLES.length; i++) {
            DeviceLamps.show(pose, BUBBLES[i], boiling && i == step);
        }
    }

    @Override
    public boolean movesBones() {
        return true;
    }

    /* Every bone of the tank's model that is a seat's server. */
    private static List<SeatBone> seatBonesOf(final ModelData model) {
        final List<SeatBone> seats = new ArrayList<>();
        final List<ModelBone> bones = model.bones();
        for (int i = 0; i < bones.size(); i++) {
            final String name = bones.get(i).name();
            if (!name.startsWith(SEAT)) {
                continue;
            }
            final int cut = name.indexOf('_', SEAT.length());
            if (cut > SEAT.length()) {
                try {
                    seats.add(new SeatBone(i, Integer.parseInt(name.substring(SEAT.length(), cut)),
                            name.substring(cut + 1)));
                } catch (final NumberFormatException notASeat) {
                    // A bone named as a seat but numbered as none is no seat's.
                }
            }
        }
        return List.copyOf(seats);
    }

    /**
     * A bone of a seat's server.
     *
     * @param index its place among the model's bones
     * @param seat  the seat it stands in, from the ports' end, which is the rack's row
     * @param unit  the server it shows, as {@link ServerRackBlockEntity#UNIT_BONES} names it
     */
    private record SeatBone(int index, int seat, String unit) {
    }
}
