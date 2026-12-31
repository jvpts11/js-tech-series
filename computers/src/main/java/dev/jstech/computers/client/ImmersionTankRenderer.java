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
import dev.jstech.computers.blockentity.ImmersionTankBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.core.client.model.kit.IKitDriver;
import dev.jstech.core.client.model.kit.IKitExtras;
import dev.jstech.core.client.model.kit.KitBlockEntityRenderer;
import dev.jstech.core.client.model.kit.KitInstance;
import dev.jstech.core.model.ModelAnimator;
import dev.jstech.core.model.ModelBone;
import dev.jstech.core.model.ModelData;
import dev.jstech.core.model.ModelPose;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

/**
 * Draws the immersion tank from its origin (computers/docs/design/servers-and-racks.md): its cabinet, one model in the
 * racks' family, each seat a bone for every server that can stand in it, the front it shows looking up out of the
 * tank, only the one seated showing, a 2U server's over its two seats; and what is inside it, the servers' boards and
 * the liquid they stand in ({@link TankInside}). Its servers' fans are stopped: none turn.
 */
public final class ImmersionTankRenderer implements IKitDriver<ImmersionTankBlockEntity>,
        IKitExtras<ImmersionTankBlockEntity> {

    private static final String SEAT = "seat_";
    /* The bones of the seats, worked out once from their names: seat_<seat>_<unit>. */
    private static final ModelFacts<List<SeatBone>> SEAT_BONES = new ModelFacts<>(ImmersionTankRenderer::seatBonesOf);

    private ImmersionTankRenderer() {
    }

    /** The renderer of the tank, drawn within its whole box. */
    public static BlockEntityRenderer<ImmersionTankBlockEntity> create(
            final BlockEntityRendererProvider.Context context) {
        final ImmersionTankRenderer drawn = new ImmersionTankRenderer();
        return KitBlockEntityRenderer.<ImmersionTankBlockEntity>look(ComputingLooks.IMMERSION_TANK)
                .driver(drawn)
                .extras(drawn)
                .box(ImmersionTankBlockEntity::renderBox)
                .build();
    }

    /* Nothing in it moves by clips: its seats are bones shown or hidden. */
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
    }

    @Override
    public boolean movesBones() {
        return true;
    }

    @Override
    public void draw(final ImmersionTankBlockEntity tank, final KitInstance instance, final PoseStack poses,
                     final MultiBufferSource buffers, final int light, final int overlay, final float partialTick) {
        TankInside.draw(tank, poses, buffers, light, overlay, partialTick);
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
