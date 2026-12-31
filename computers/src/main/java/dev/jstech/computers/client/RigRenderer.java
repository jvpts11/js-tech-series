/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.jstech.computers.ComputingLooks;
import dev.jstech.computers.blockentity.MiningComputerBlockEntity;
import dev.jstech.computers.hardware.RigGeometry;
import dev.jstech.computers.hardware.RigPower;
import dev.jstech.core.client.model.kit.IKitDriver;
import dev.jstech.core.client.model.kit.IKitExtras;
import dev.jstech.core.client.model.kit.KitBlockEntityRenderer;
import dev.jstech.core.client.model.kit.KitInstance;
import dev.jstech.core.client.model.kit.KitRenderer;
import dev.jstech.core.model.ModelAnimator;
import dev.jstech.core.model.ModelPose;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

/**
 * Draws a Mining Computer as its open frame of three decks (computers/docs/design/teracoin.md), every part in view:
 * the supplies on the lowest, up to four, each with its own colour; the mining board lying face up on the middle one,
 * the processor and the memory on its seats and the disk beside it; and over them on the rails the risers the player
 * put in, each joined to the board by its blue USB cable, with the card seated on it standing, its bracket to the
 * back. A supply's colour is on the cables to the cards it feeds and on their risers' lamps, which are lit while it
 * gives; a wide rig's small screen says how it goes. Every part of the player's is the part's own model.
 */
public final class RigRenderer implements IKitDriver<MiningComputerBlockEntity>,
        IKitExtras<MiningComputerBlockEntity> {

    private static final int MOST = MiningComputerBlockEntity.MOST_RISERS;
    private static final String[] RISERS = DeviceLamps.numbered("riser_", MOST);
    private static final String[][] LAMPS_LIT = lamps();
    private static final String[] LAMPS_OUT = named("lamp_", MOST, "_off");
    private static final String[] PLACES = DeviceLamps.numbered("place_", RigPower.PLACES);
    private static final String[] FEEDS_LIT = named("feed_", RigPower.PLACES, "_glow");
    private static final String[] FEEDS_OUT = named("feed_", RigPower.PLACES, "_off");
    private static final String[] SUPPLY_SEATS = DeviceLamps.numbered("seat_psu_", RigPower.PLACES);
    private static final String[] RAM_SEATS = DeviceLamps.numbered("seat_ram_", MiningComputerBlockEntity.RAM_SLOTS);
    private static final String SEAT_BOARD = "seat_board";
    private static final String SEAT_DISK = "seat_disk";
    private static final String SEAT_CPU = "seat_cpu";
    /* The Exa's lines and its fans' rings, lit while it runs. */
    private static final String STRIP = "strip_glow";
    /* What a wide rig's small screen says, and its four bars of so many steps, each supply's load. */
    private static final String SCREEN_OFF = "screen_off";
    private static final String SCREEN_ON = "screen_on_glow";
    private static final String SCREEN_MINING = "screen_mining_glow";
    private static final String[] SCREEN_SUPPLY = named("screen_psu_", RigPower.PLACES, "_glow");
    private static final int STEPS = 8;
    private static final String[][] BARS = bars();
    private static final String DISK = "disk_";
    private static final ModelFacts<PartModels.Spins> FANS = new ModelFacts<>(model -> PartModels.Spins.of(
            model.bones()));
    private static final float PIXEL = 16f;
    private static final float MIDDLE = 8f;
    private static final float QUARTER = 90f;
    private static final float HALF = 180f;
    /* The most a supply with no model for the rig is drawn at, across and up, on its place. */
    private static final float SUPPLY_WIDE = 6.4f;
    private static final float SUPPLY_SLIM = 3.05f;
    private static final float SUPPLY_TALL = 3.9f;

    private RigRenderer() {
    }

    /** The renderer of the Mining Computers, drawn within each rig's whole box. */
    public static BlockEntityRenderer<MiningComputerBlockEntity> create(
            final BlockEntityRendererProvider.Context context) {
        final RigRenderer drawn = new RigRenderer();
        return KitBlockEntityRenderer.<MiningComputerBlockEntity>look(ComputingLooks.MINING_COMPUTER)
                .driver(drawn)
                .extras(drawn)
                .box(MiningComputerBlockEntity::renderBox)
                .build();
    }

    @Override
    public void drive(final MiningComputerBlockEntity rig, final ModelAnimator animator, final double seconds) {
    }

    /*
     * The risers put in, each lamp lit in its supply's colour while the rig runs with a card on it that has its watts;
     * the supplies' stripes, or the bare rails of the places with none; the small screen; and the fans turning.
     */
    @Override
    public void move(final MiningComputerBlockEntity rig, final ModelPose pose, final double seconds) {
        final boolean running = rig.visualRunning();
        final RigPower power = rig.sharing();
        for (int k = 0; k < MOST; k++) {
            final boolean riser = rig.hasRiser(k);
            final int lit = riser && running && rig.cardPart(k) != null && power.feeds(k) ? power.feeder(k) : -1;
            DeviceLamps.show(pose, RISERS[k], riser);
            for (int place = 0; place < RigPower.PLACES; place++) {
                DeviceLamps.show(pose, LAMPS_LIT[k][place], lit == place);
            }
            DeviceLamps.show(pose, LAMPS_OUT[k], riser && lit < 0);
        }
        for (int place = 0; place < RigPower.PLACES; place++) {
            final boolean in = rig.supplyPart(place) != null;
            final boolean gives = in && running && power.works(place);
            DeviceLamps.show(pose, PLACES[place], !in);
            DeviceLamps.show(pose, FEEDS_LIT[place], gives);
            DeviceLamps.show(pose, FEEDS_OUT[place], in && !gives);
            final int steps = gives ? steps(power.loads().get(place), power.tops().get(place)) : 0;
            for (int step = 0; step < STEPS; step++) {
                DeviceLamps.show(pose, BARS[place][step], step < steps);
            }
        }
        final int silent = running ? silent(rig, power) : -1;
        DeviceLamps.show(pose, SCREEN_OFF, !running);
        DeviceLamps.show(pose, SCREEN_ON, running && silent < 0 && !rig.visualMining());
        DeviceLamps.show(pose, SCREEN_MINING, running && silent < 0 && rig.visualMining());
        for (int place = 0; place < RigPower.PLACES; place++) {
            DeviceLamps.show(pose, SCREEN_SUPPLY[place], place == silent);
        }
        DeviceLamps.show(pose, STRIP, running);
        if (running) {
            FANS.of(pose.model()).turn(pose, PartModels.fanTurn(seconds));
        }
    }

    @Override
    public boolean movesBones() {
        return true;
    }

    @Override
    public void draw(final MiningComputerBlockEntity rig, final KitInstance instance, final PoseStack poses,
                     final MultiBufferSource buffers, final int light, final int overlay, final float partialTick) {
        final boolean running = rig.visualRunning();
        final PartModels.Drawer drawer = new PartModels.Drawer(rig, running, poses, buffers, light, overlay,
                partialTick);
        // A supply that gives nothing stands with its fan still.
        final PartModels.Drawer still = new PartModels.Drawer(rig, false, poses, buffers, light, overlay,
                partialTick);
        board(rig, instance, drawer, poses);
        for (int place = 0; place < RigPower.PLACES; place++) {
            final ResourceLocation item = rig.supplyPart(place);
            if (item != null) {
                supply(item, place, instance, rig, rig.sharing().works(place) ? drawer : still, poses);
            }
        }
        final PartModels.Part disk = PartModels.part(rig.installedPart(MiningComputerBlockEntity.DISK_SLOT));
        if (disk != null && disk.kind() != null && disk.kind().startsWith(DISK)) {
            poses.pushPose();
            // The narrow frame has no room on its deck for the disk, which is behind its board.
            if (KitRenderer.toBone(instance, SEAT_DISK, poses)) {
                poses.mulPose(Axis.YP.rotationDegrees(HALF));
                drawer.draw(PartModels.Drawer.key(MiningComputerBlockEntity.DISK_SLOT), disk, null, null, false, null,
                        null);
            }
            poses.popPose();
        }
        cards(rig, drawer, poses);
        RigCables.draw(rig, poses, buffers, light, overlay);
    }

    /*
     * The board turned face up on the middle deck (a quarter turn about the rig's depth), and on its own seats the
     * processor and the memory; the rig has no cooler, cooled by the air it stands in.
     */
    private static void board(final MiningComputerBlockEntity rig, final KitInstance frame,
                              final PartModels.Drawer drawer, final PoseStack poses) {
        final PartModels.Part board = PartModels.part(rig.installedPart(MiningComputerBlockEntity.MOTHERBOARD_SLOT));
        if (board == null) {
            return;
        }
        poses.pushPose();
        if (KitRenderer.toBone(frame, SEAT_BOARD, poses)) {
            poses.mulPose(Axis.YP.rotationDegrees(HALF));
            poses.mulPose(Axis.ZP.rotationDegrees(QUARTER));
            final KitInstance on = drawer.draw(PartModels.Drawer.key(MiningComputerBlockEntity.MOTHERBOARD_SLOT),
                    board, null, null, false, null, null);
            if (on != null) {
                drawer.slot(MiningComputerBlockEntity.CPU_SLOT, rig.installedPart(MiningComputerBlockEntity.CPU_SLOT),
                        on, SEAT_CPU);
                for (int k = 0; k < MiningComputerBlockEntity.RAM_SLOTS; k++) {
                    final int slot = MiningComputerBlockEntity.RAM_SLOTS_START + k;
                    drawer.slot(slot, rig.installedPart(slot), on, RAM_SEATS[k]);
                }
            }
        }
        poses.popPose();
    }

    /* A supply on its place, its front to the front: by its model for the rig, or its own drawn to fit there. */
    private static void supply(final ResourceLocation item, final int place, final KitInstance frame,
                               final MiningComputerBlockEntity rig, final PartModels.Drawer drawer,
                               final PoseStack poses) {
        final boolean slim = RigGeometry.of(rig.rigEra()).width() == RigGeometry.TRANSITION.width();
        final PartModels.Part standing = RigSupplies.of(item, slim);
        final PartModels.Part own = standing == null ? PartModels.part(item) : null;
        final float[] reach = own == null ? null : PartModels.reach(item);
        poses.pushPose();
        if (KitRenderer.toBone(frame, SUPPLY_SEATS[place], poses)) {
            if (standing != null) {
                drawer.draw(SUPPLY_SEATS[place], standing, null, null, false, null, null);
            } else if (reach != null) {
                final float size = Math.min((slim ? SUPPLY_SLIM : SUPPLY_WIDE) / (reach[3] - reach[0]),
                        SUPPLY_TALL / (reach[4] - reach[1]));
                poses.scale(size, size, size);
                poses.translate(-(reach[0] + reach[3]) / 2 / PIXEL, -reach[1] / PIXEL, -reach[5] / PIXEL);
                drawer.draw(SUPPLY_SEATS[place], own, null, null, false, PartModels.Drawer.NO_LEADS, null);
            }
        }
        poses.popPose();
    }

    /* Each card standing on its riser, its bracket to the back, its middle over the riser's. */
    private static void cards(final MiningComputerBlockEntity rig, final PartModels.Drawer drawer,
                              final PoseStack poses) {
        final RigGeometry geometry = RigGeometry.of(rig.rigEra());
        for (int k = 0; k < rig.riserCount(); k++) {
            final ResourceLocation item = rig.cardPart(k);
            final PartModels.Part card = PartModels.part(item);
            final float[] reach = PartModels.reach(item);
            if (card == null || reach == null || !rig.hasRiser(k)) {
                continue;
            }
            poses.pushPose();
            poses.translate(((float) geometry.riserX(k) + (reach[1] + reach[4]) / 2f - MIDDLE) / PIXEL,
                    ((float) RigGeometry.RAIL_Y + RigCables.CARD_LIFT) / PIXEL,
                    (MIDDLE - RigCables.CARD_BACK) / PIXEL);
            poses.mulPose(Axis.YP.rotationDegrees(HALF));
            poses.mulPose(Axis.ZP.rotationDegrees(QUARTER));
            poses.mulPose(Axis.XP.rotationDegrees(HALF));
            drawer.draw(PartModels.Drawer.key(MiningComputerBlockEntity.CARD_SLOTS_START + k), card, null, null,
                    false, null, null);
            poses.popPose();
        }
    }

    /* The first supply the cards are shared among that gives nothing, or -1 when all of them do. */
    private static int silent(final MiningComputerBlockEntity rig, final RigPower power) {
        for (int k = 0; k < rig.riserCount(); k++) {
            if (power.feeder(k) >= 0 && !power.feeds(k)) {
                return power.feeder(k);
            }
        }
        return -1;
    }

    /* How many steps of its bar a supply giving {@code load} of {@code top} watts fills: at least one when it gives. */
    private static int steps(final int load, final int top) {
        return load <= 0 || top <= 0 ? 0 : Math.clamp(Math.round((float) load * STEPS / top), 1, STEPS);
    }

    private static String[] named(final String before, final int count, final String after) {
        final String[] out = new String[count];
        for (int i = 0; i < count; i++) {
            out[i] = before + i + after;
        }
        return out;
    }

    private static String[][] lamps() {
        final String[][] out = new String[MOST][];
        for (int k = 0; k < MOST; k++) {
            out[k] = named("lamp_" + k + "_", RigPower.PLACES, "_glow");
        }
        return out;
    }

    private static String[][] bars() {
        final String[][] out = new String[RigPower.PLACES][];
        for (int place = 0; place < RigPower.PLACES; place++) {
            out[place] = named("bar_" + place + "_", STEPS, "_glow");
        }
        return out;
    }
}
