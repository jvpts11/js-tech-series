/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.ImmersionTankBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.plant.ImmersionFluids;
import dev.jstech.core.client.model.kit.IKitDriver;
import dev.jstech.core.client.model.kit.KitAnimations;
import dev.jstech.core.client.model.kit.KitClock;
import dev.jstech.core.client.model.kit.KitInstance;
import dev.jstech.core.client.model.kit.KitRenderer;
import dev.jstech.core.model.IAnimationListener;
import dev.jstech.core.model.ModelAnimator;
import dev.jstech.core.model.ModelDefinition;
import dev.jstech.core.model.ModelPose;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * What is inside an immersion tank (computers/docs/design/servers-and-racks.md): the boards of its servers hanging
 * from their rails, their lamps working; and the liquid they stand in, seen through, its surface as high as there is
 * of it. The oil only moves; the two-phase fluid boils off the chips while the servers run, its bubbles rising and
 * growing to the surface, its vapour over it, and what the cold coil turns back running down in drops.
 */
final class TankInside implements IKitDriver<ImmersionTankBlockEntity> {

    private static final TankInside BOARDS = new TankInside();
    private static final Liquid LIQUID = new Liquid();
    private static final ModelFacts<Bones> BONES = new ModelFacts<>(model -> Bones.of(new ModelPose(model)));
    private static final ResourceLocation INSIDE = file("geo/rack/tank_inside.geo.json");
    private static final ResourceLocation INSIDE_TEXTURE = file("textures/model/rack/tank_inside.png");
    private static final ResourceLocation OIL = file("geo/rack/tank_oil.geo.json");
    private static final ResourceLocation OIL_TEXTURE = file("textures/model/rack/tank_oil.png");
    private static final ResourceLocation TWO_PHASE = file("geo/rack/tank_two_phase.geo.json");
    private static final ResourceLocation TWO_PHASE_TEXTURE = file("textures/model/rack/tank_two_phase.png");
    private static final String INSIDE_KEY = "tank_inside";
    private static final String OIL_KEY = "tank_oil";
    private static final String TWO_PHASE_KEY = "tank_two_phase";
    private static final String TWO_UNITS = "_2u";
    private static final int SEATS = ServerRackBlockEntity.CAPACITY_U;
    private static final int UNITS = 2;
    private static final int LAMPS = 5;
    private static final int BUBBLES = 12;
    private static final int DROPS = 7;
    /* The foot of the liquid, from where a chip boils and where the cold coil is, in the tank's pixels. */
    private static final float FOOT = 2.7F;
    private static final float CHIPS = 7.0F;
    private static final float COIL = 25.4F;
    /* A bubble's size as it leaves the chip and how much it grows on its way, and how far to each side it goes. */
    private static final float BEAD = 0.36F;
    private static final float GROWS = 0.64F;
    private static final float SWAYS = 0.35F;
    private static final float[] BESIDE = {0.0F, 1.3F, 4.05F};
    /* How long a bubble takes to rise and a drop to fall, in seconds, and how many times a second the lamps change. */
    private static final double RISES = 1.2;
    private static final double FALLS = 1.8;
    private static final double LAMP_STEPS = 6.0;
    /* Two numbers with no small ratio between them, so no two bubbles rise in step. */
    private static final double SCATTER_N = 0.6180339887;
    private static final double SCATTER_SEAT = 0.4142135623;

    private TankInside() {
    }

    /** Draws what is inside {@code tank}, {@code poses} standing where its cabinet does. */
    static void draw(final ImmersionTankBlockEntity tank, final PoseStack poses, final MultiBufferSource buffers,
                     final int light, final int overlay, final float partialTick) {
        final double seconds = KitClock.seconds(partialTick);
        part(tank, INSIDE_KEY, INSIDE, INSIDE_TEXTURE, BOARDS, seconds, poses, buffers, light, overlay);
        final ImmersionFluids.Kind fluid = ImmersionFluids.Kind.byId(tank.fluidShown());
        if (fluid == ImmersionFluids.Kind.SINGLE_PHASE) {
            part(tank, OIL_KEY, OIL, OIL_TEXTURE, LIQUID, seconds, poses, buffers, light, overlay);
        } else if (fluid == ImmersionFluids.Kind.TWO_PHASE) {
            part(tank, TWO_PHASE_KEY, TWO_PHASE, TWO_PHASE_TEXTURE, LIQUID, seconds, poses, buffers, light, overlay);
        }
    }

    @Override
    public void drive(final ImmersionTankBlockEntity tank, final ModelAnimator animator, final double seconds) {
    }

    /* The boards of the servers seated, their lamps while they run, the light, the coil, and what boils and drips. */
    @Override
    public void move(final ImmersionTankBlockEntity tank, final ModelPose pose, final double seconds) {
        final Bones bones = BONES.of(pose.model());
        final ImmersionFluids.Kind fluid = ImmersionFluids.Kind.byId(tank.fluidShown());
        final boolean twoPhase = fluid == ImmersionFluids.Kind.TWO_PHASE;
        final float surface = FOOT + tank.levelShown();
        final int step = (int) Math.floor(seconds * LAMP_STEPS);
        for (int seat = 0; seat < SEATS; seat++) {
            final int units = units(tank.unitCodeAt(seat));
            final boolean on = units > 0 && tank.bayLit(seat);
            for (int u = 1; u <= UNITS; u++) {
                show(pose, bones.boards()[seat][u - 1], units == u);
                for (int k = 0; k < LAMPS; k++) {
                    show(pose, bones.lamps()[seat][u - 1][k], on && units == u
                            && (k * 3 + seat * 5 + step) % LAMPS < 3);
                }
            }
            final boolean boils = twoPhase && on && surface > CHIPS;
            for (int n = 0; n < BUBBLES; n++) {
                show(pose, bones.bubbles()[seat][n], boils);
                if (boils) {
                    rise(pose, bones.bubbles()[seat][n], seat, n, units, surface, seconds);
                }
            }
        }
        show(pose, bones.light(), fluid != null);
        show(pose, bones.coil(), twoPhase);
        final boolean drips = twoPhase && tank.anyBayOn() && surface < COIL;
        for (int n = 0; n < DROPS; n++) {
            show(pose, bones.drops()[n], drips);
            if (drips) {
                final float down = (float) ((seconds / FALLS + (double) n / DROPS) % 1.0);
                pose.addMove(bones.drops()[n], 0, COIL - (COIL - surface) * down, 0);
            }
        }
    }

    @Override
    public boolean movesBones() {
        return true;
    }

    /* A bubble on its way from a chip of the server at {@code seat} up to the surface, growing as it goes. */
    private static void rise(final ModelPose pose, final int bone, final int seat, final int n, final int units,
                             final float surface, final double seconds) {
        final double part = (seconds / RISES + n * SCATTER_N + seat * SCATTER_SEAT) % 1.0;
        final float up = (float) part;
        // On one side of the board and on the other in turn: past its thickness, whichever it has.
        final float side = n % 2 == 0 ? -BESIDE[1] : BESIDE[1] + (units == UNITS ? BESIDE[2] + BESIDE[1] : 0);
        final float size = BEAD + GROWS * up;
        // The model is mirrored across, so the wide board's other side is the other way too.
        pose.addMove(bone, -side + (float) Math.sin(part * 9 + n) * SWAYS, CHIPS + (surface - CHIPS) * up, 0);
        pose.multiplySize(bone, size, size, size);
    }

    /* How many units the server a seat's code names is high, which here is how thick it hangs; 0 for an empty seat. */
    private static int units(final int code) {
        if (code == ServerRackBlockEntity.UNIT_NONE) {
            return 0;
        }
        return ServerRackBlockEntity.UNIT_BONES[code].contains(TWO_UNITS) ? UNITS : 1;
    }

    private static void show(final ModelPose pose, final int bone, final boolean shown) {
        if (bone >= 0) {
            pose.setHidden(bone, !shown);
        }
    }

    private static void part(final ImmersionTankBlockEntity tank, final String key, final ResourceLocation geo,
                             final ResourceLocation texture, final IKitDriver<ImmersionTankBlockEntity> driver,
                             final double seconds, final PoseStack poses, final MultiBufferSource buffers,
                             final int light, final int overlay) {
        final PartModels.@Nullable Part part = PartModels.from(geo, texture);
        if (part == null) {
            return;
        }
        final KitInstance instance = KitAnimations.part(tank, key, part.model());
        instance.animate(KitClock.frame(), seconds, driver, tank, IAnimationListener.NONE);
        KitRenderer.draw(instance, ModelDefinition.Variant.NONE, tank, poses, buffers, light, overlay, null,
                tank.getLevel(), true);
    }

    private static ResourceLocation file(final String path) {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, path);
    }

    /** The liquid itself: its front as high as it stands, its surface there, and the vapour over it. */
    private static final class Liquid implements IKitDriver<ImmersionTankBlockEntity> {

        private static final ModelFacts<int[]> LEVELS = new ModelFacts<>(model -> levels(new ModelPose(model)));
        private static final String SURFACE = "surface_glass";
        private static final String VAPOUR = "vapour_glass";
        /* The surface lies a hair under the front's own line. */
        private static final float UNDER = 0.3F;

        @Override
        public void drive(final ImmersionTankBlockEntity tank, final ModelAnimator animator, final double seconds) {
        }

        @Override
        public void move(final ImmersionTankBlockEntity tank, final ModelPose pose, final double seconds) {
            final int[] levels = LEVELS.of(pose.model());
            final int level = Math.min(tank.levelShown(), levels.length);
            for (int i = 0; i < levels.length; i++) {
                pose.setHidden(levels[i], i != level - 1);
            }
            lift(pose, SURFACE, level > 0, FOOT + level - UNDER);
            lift(pose, VAPOUR, level > 0 && tank.anyBayOn(), FOOT + level);
        }

        @Override
        public boolean movesBones() {
            return true;
        }

        private static void lift(final ModelPose pose, final String name, final boolean shown, final float to) {
            final int bone = pose.index(name);
            if (bone >= 0) {
                pose.setHidden(bone, !shown);
                pose.addMove(bone, 0, to, 0);
            }
        }

        /* The bone of each height the liquid's front is drawn at, from one pixel up. */
        private static int[] levels(final ModelPose pose) {
            final List<Integer> out = new ArrayList<>();
            for (int bone = pose.index("level_1_glass"); bone >= 0; bone = pose.index("level_" + (out.size() + 1)
                    + "_glass")) {
                out.add(bone);
            }
            return out.stream().mapToInt(Integer::intValue).toArray();
        }
    }

    /** The bones of what is inside, by seat, looked up once. */
    private record Bones(int[][] boards, int[][][] lamps, int[][] bubbles, int[] drops, int light, int coil) {

        static Bones of(final ModelPose pose) {
            final int[][] boards = new int[SEATS][UNITS];
            final int[][][] lamps = new int[SEATS][UNITS][LAMPS];
            final int[][] bubbles = new int[SEATS][BUBBLES];
            final int[] drops = new int[DROPS];
            for (int seat = 0; seat < SEATS; seat++) {
                for (int u = 0; u < UNITS; u++) {
                    boards[seat][u] = pose.index("board_" + seat + "_" + (u + 1));
                    for (int k = 0; k < LAMPS; k++) {
                        lamps[seat][u][k] = pose.index("lamp_" + seat + "_" + (u + 1) + "_" + k + "_glow");
                    }
                }
                for (int n = 0; n < BUBBLES; n++) {
                    bubbles[seat][n] = pose.index("bubble_" + seat + "_" + n + "_glass");
                }
            }
            for (int n = 0; n < DROPS; n++) {
                drops[n] = pose.index("drop_" + n + "_glass");
            }
            return new Bones(boards, lamps, bubbles, drops, pose.index("light_glow"), pose.index("coil"));
        }
    }
}
