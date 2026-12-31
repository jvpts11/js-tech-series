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
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.FloorServerBlockEntity;
import dev.jstech.computers.item.ServerHardwareHandler;
import dev.jstech.core.client.model.kit.IKitDriver;
import dev.jstech.core.client.model.kit.IKitExtras;
import dev.jstech.core.client.model.kit.KitBlockEntityRenderer;
import dev.jstech.core.client.model.kit.KitInstance;
import dev.jstech.core.client.model.kit.KitRenderer;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.model.ModelAnimator;
import dev.jstech.core.model.ModelPose;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;

/**
 * Draws a Floor Server as its approved model (computers/docs/design/computers.md): lying on the floor with its top
 * cover off and the server's own parts in view, the board lying with its processors under their heat sinks, its memory
 * and its cards on their seats, and round them what stands in such a server ({@link CabinetInside}): the wall of five
 * numbered fans, turning while the server runs, the disks' cage and the two supplies' bays, with their watts written on
 * them.
 */
public final class FloorServerRenderer
        implements IKitDriver<FloorServerBlockEntity>, IKitExtras<FloorServerBlockEntity> {

    /*
     * The cover comes off; the slot draws the Floor Server closed, the world opened. What the case's own model has of
     * a server, always the same board, memory, riser, supplies and fans, gives way to what is really in it.
     */
    private static final List<String> NOT_SHOWN = List.of("top_cover", "board", "psu", "riser");
    private static final String[] OLD_MEMORY = DeviceLamps.numbered("ram_", 12);
    private static final String[] OLD_FANS = DeviceLamps.numbered("spin_z_fan_", 5);
    private static final String SEAT_BOARD = "seat_board";
    /* How much larger than in a small computer the board is drawn, as in the real one it fills, and its room. */
    private static final float BOARD_MOST = 1.75F;
    private static final double BOARD_WIDE = 21.0 / 16.0;
    private static final double BOARD_DEEP = 19.4 / 16.0;
    private static final float LYING = 90.0F;
    private static final String CPU_SEAT = "seat_cpu";
    private static final String[] CPU_SEATS = DeviceLamps.numbered("seat_cpu_", ServerHardwareHandler.CPU);
    private static final String[] RAM_SEATS = DeviceLamps.numbered("seat_ram_", ServerHardwareHandler.RAM);
    private static final String[] CARD_SEATS = DeviceLamps.numbered("seat_card_", ServerHardwareHandler.GPU);
    /* How far past the board's edge a card may reach, in pixels, before the chassis's own wall. */
    private static final double CARD_OVER = 1.0;
    private static final String[] SAY_SUPPLIES = DeviceLamps.numbered("say_supply_", Inside.SUPPLIES);
    private static final float SUPPLY_ROOM = 4.6F / 16.0F;
    /* The heat sink a server's processors of each era wear. */
    private static final Map<Era, ResourceLocation> COOLERS = Map.of(
            HardwareEra.VINTAGE, cooler("stock_cooler_vintage"),
            HardwareEra.LEGACY, cooler("stock_cooler_legacy"),
            HardwareEra.TRANSITION, cooler("stock_cooler_transition"),
            HardwareEra.STANDARD, cooler("tower_cooler_standard"),
            HardwareEra.ADVANCED, cooler("tower_cooler_advanced"),
            HardwareEra.EXA, cooler("tower_cooler_exa"));

    private FloorServerRenderer() {
    }

    /** The renderer of the Floor Servers, drawn within each one's whole box. */
    public static BlockEntityRenderer<FloorServerBlockEntity> create(
            final BlockEntityRendererProvider.Context context) {
        final FloorServerRenderer drawn = new FloorServerRenderer();
        return KitBlockEntityRenderer.<FloorServerBlockEntity>look(ComputingLooks.FLOOR_SERVER)
                .driver(drawn)
                .extras(drawn)
                .box(FloorServerBlockEntity::renderBox)
                .build();
    }

    @Override
    public void drive(final FloorServerBlockEntity floor, final ModelAnimator animator, final double seconds) {
    }

    @Override
    public void move(final FloorServerBlockEntity floor, final ModelPose pose, final double seconds) {
        for (final String bone : NOT_SHOWN) {
            DeviceLamps.show(pose, bone, false);
        }
        for (final String bone : OLD_MEMORY) {
            DeviceLamps.show(pose, bone, false);
        }
        for (final String bone : OLD_FANS) {
            DeviceLamps.show(pose, bone, false);
        }
    }

    @Override
    public boolean movesBones() {
        return true;
    }

    @Override
    public void draw(final FloorServerBlockEntity floor, final KitInstance model, final PoseStack poses,
                     final MultiBufferSource buffers, final int light, final int overlay, final float partialTick) {
        final KitInstance inside = CabinetInside.draw(floor, ComputingLooks.FLOOR_SERVER.modelOf(floor),
                ComputingLooks.FLOOR_SERVER.textureOf(floor), Inside.SHOWN, poses, buffers, light, overlay,
                partialTick);
        if (inside == null) {
            return;
        }
        board(floor, inside, new PartModels.Drawer(floor, floor.anyBayOn(), poses, buffers, light, overlay,
                partialTick), poses);
        final ResourceLocation supply = floor.serverPart(ServerHardwareHandler.PSU);
        for (int bay = 0; bay < Inside.SUPPLIES; bay++) {
            if (Inside.supplied(floor, bay)) {
                CabinetInside.supply(inside, SAY_SUPPLIES[bay], supply, SUPPLY_ROOM, CabinetInside.LYING,
                        CabinetInside.words().disk(), poses, buffers, light);
            }
        }
    }

    /*
     * The board lying face up, its ports at the back, as large as its place lets it be, and on its own seats what
     * stands on it: each processor under the heat sink a server of its era has, the memory and the cards.
     */
    private static void board(final FloorServerBlockEntity floor, final KitInstance inside,
                              final PartModels.Drawer drawer, final PoseStack poses) {
        final PartModels.Part board = PartModels.part(floor.serverPart(ServerHardwareHandler.MOBO));
        if (board == null) {
            return;
        }
        poses.pushPose();
        if (KitRenderer.toBone(inside, SEAT_BOARD, poses)) {
            final AABB box = board.model().bounds();
            final float size = (float) Math.min(BOARD_MOST,
                    Math.min(BOARD_WIDE / box.getYsize(), BOARD_DEEP / box.getZsize()));
            poses.mulPose(Axis.ZP.rotationDegrees(LYING));
            poses.scale(size, size, size);
            poses.translate(-box.minX, -box.getCenter().y, -box.maxZ);
            final KitInstance on = drawer.draw(PartModels.Drawer.key(ServerHardwareHandler.MOBO), board, null, null,
                    false, null, null);
            if (on != null) {
                standing(floor, on, drawer);
            }
        }
        poses.popPose();
    }

    /* What stands on the board {@code on}. A server's coolers come with it, so they are its era's and in no slot. */
    private static void standing(final FloorServerBlockEntity floor, final KitInstance on,
                                 final PartModels.Drawer drawer) {
        final ResourceLocation cooler = COOLERS.get(floor.hostEra());
        for (int k = 0; k < ServerHardwareHandler.CPU; k++) {
            final int cpu = ServerHardwareHandler.CPU_START + k;
            drawer.processor(cpu, floor.serverPart(cpu), ServerHardwareHandler.SLOTS + k, cooler, on,
                    k == 0 && on.pose().index(CPU_SEATS[0]) < 0 ? CPU_SEAT : CPU_SEATS[k], null, null);
        }
        for (int k = 0; k < ServerHardwareHandler.RAM; k++) {
            final int at = ServerHardwareHandler.RAM_START + k;
            drawer.slot(at, floor.serverPart(at), on, RAM_SEATS[k]);
        }
        drawer.cards(on, ServerHardwareHandler.GPU, k -> ServerHardwareHandler.GPU_START + k,
                k -> floor.serverPart(ServerHardwareHandler.GPU_START + k), k -> CARD_SEATS[k], CARD_OVER);
    }

    private static ResourceLocation cooler(final String part) {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, part);
    }

    /**
     * What the inside shows of the server's parts: its supplies in their bays, one up to the Legacy and the pair its
     * supply stands for after it, the cables only between parts that are in, and the fans turning while it runs.
     */
    private static final class Inside implements IKitDriver<FloorServerBlockEntity> {

        static final Inside SHOWN = new Inside();
        static final int SUPPLIES = 2;
        private static final String[] IN = DeviceLamps.numbered("supply_", SUPPLIES);
        private static final String[] EMPTY = DeviceLamps.numbered("empty_", SUPPLIES);
        private static final ModelFacts<PartModels.Spins> FANS = new ModelFacts<>(model -> PartModels.Spins.of(
                model.bones()));

        /* Whether there is a supply in {@code bay}: an older server has one, in the bay beside its board. */
        static boolean supplied(final FloorServerBlockEntity floor, final int bay) {
            return floor.serverPart(ServerHardwareHandler.PSU) != null
                    && (bay == SUPPLIES - 1 || !floor.hostEra().isAtMost(HardwareEra.LEGACY));
        }

        @Override
        public void drive(final FloorServerBlockEntity floor, final ModelAnimator animator, final double seconds) {
        }

        @Override
        public void move(final FloorServerBlockEntity floor, final ModelPose pose, final double seconds) {
            for (int bay = 0; bay < SUPPLIES; bay++) {
                final boolean in = supplied(floor, bay);
                DeviceLamps.show(pose, IN[bay], in);
                DeviceLamps.show(pose, EMPTY[bay], !in);
            }
            final boolean board = floor.serverPart(ServerHardwareHandler.MOBO) != null;
            DeviceLamps.show(pose, "power", board && floor.serverPart(ServerHardwareHandler.PSU) != null);
            DeviceLamps.show(pose, "data", board);
            if (floor.anyBayOn()) {
                FANS.of(pose.model()).turn(pose, PartModels.fanTurn(seconds));
            }
        }

        @Override
        public boolean movesBones() {
            return true;
        }
    }
}
