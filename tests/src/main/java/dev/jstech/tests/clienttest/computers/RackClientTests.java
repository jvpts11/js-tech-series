/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import com.mojang.blaze3d.platform.NativeImage;
import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.block.ServerRackBlock;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.core.content.BlockEntry;
import dev.jstech.core.content.ItemEntry;
import dev.jstech.core.model.DrawingSettings;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.ServerStacks;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The Server Racks of every age side by side, each holding 1U servers of its own age and the ages before it, every
 * server in the shape of its own age (a silver Transition server in a black Transition rack, every age's in the
 * Advanced one); a rack's roof seen from above twice a few ticks apart, its fans' rotors turned and their
 * housings still; and the Supercomputer Racks of the Standard and the Advanced side by side, their livery panels on
 * and then off, each node in the shape of its own age (a Standard node in the Advanced cabinet too), each with the HBW
 * Interface of its age in front of it; and a rack, whose still cabinet is laid out once for each look it has, showing
 * a server the moment it is mounted, as it was once it is taken out, and the same drawn alone as with the others.
 */
public final class RackClientTests {

    private static final int SETTLE = 6;
    /** The racks face south in a row, four blocks apart, each seen from five blocks in front. */
    private static final int SPACING = 4;
    private static final int ROW_Z = 4;
    private static final int AWAY = 5;
    /** The rack whose roof is watched, and where the player hovers in front of it to look down at it. */
    private static final BlockPos ROOF_RACK = new BlockPos(2, 2, 14);
    private static final BlockPos ABOVE = new BlockPos(2, 6, 17);
    private static final float LOOK_DOWN = 35.0F;
    private static final int FAN_GAP = 3;
    /** The two supercomputer cabinets, facing south side by side, well clear of the server racks. */
    private static final BlockPos STANDARD_SUPERCOMPUTER = new BlockPos(0, 2, 24);
    private static final BlockPos ADVANCED_SUPERCOMPUTER = new BlockPos(SPACING, 2, 24);
    /** The rack whose units come and go, and the row they do in. */
    private static final BlockPos CHANGING_RACK = new BlockPos(2, 2, 34);
    private static final int CHANGING_ROW = 3;
    /* How far a channel of a pixel must change to count, and the share of the view a server fills at least. */
    private static final int CHANGED = 24;
    private static final double A_SERVER = 0.02;

    /** Each age's rack and the servers it holds, from the top row down. */
    private static final List<Cabinet> CABINETS = List.of(
            new Cabinet("vintage", ComputingModule.VINTAGE_SERVER_RACK,
                    List.of(ComputingModule.VINTAGE_SERVER, ComputingModule.VINTAGE_SERVER)),
            new Cabinet("legacy", ComputingModule.LEGACY_SERVER_RACK,
                    List.of(ComputingModule.LEGACY_SERVER, ComputingModule.LEGACY_SERVER,
                            ComputingModule.VINTAGE_SERVER)),
            new Cabinet("transition", ComputingModule.TRANSITION_SERVER_RACK,
                    List.of(ComputingModule.TRANSITION_SERVER, ComputingModule.TRANSITION_SERVER,
                            ComputingModule.TRANSITION_SERVER, ComputingModule.LEGACY_SERVER)),
            new Cabinet("standard", ComputingModule.SERVER_RACK,
                    List.of(ComputingModule.SERVER, ComputingModule.SERVER, ComputingModule.TRANSITION_SERVER)),
            new Cabinet("advanced", ComputingModule.ADVANCED_SERVER_RACK,
                    List.of(ComputingModule.ADVANCED_SERVER, ComputingModule.ADVANCED_SERVER,
                            ComputingModule.SERVER, ComputingModule.TRANSITION_SERVER, ComputingModule.LEGACY_SERVER,
                            ComputingModule.VINTAGE_SERVER)));

    private RackClientTests() {
    }

    @ClientTest(timeoutTicks = 900)
    public static void serverRacks_ofEveryAgeHoldTheirServers(final ClientTestContext ctx) {
        ctx.thenBuild(0, world -> {
            for (int i = 0; i < CABINETS.size(); i++) {
                final BlockPos at = rack(i);
                world.setBlock(at, CABINETS.get(i).block().get().defaultBlockState()
                        .setValue(HorizontalDirectionalBlock.FACING, Direction.SOUTH));
                final ServerRackBlockEntity rack = world.blockEntity(at, ServerRackBlockEntity.class);
                final List<ItemEntry<?>> servers = CABINETS.get(i).servers();
                for (int row = 0; row < servers.size(); row++) {
                    rack.getServers().setStackInSlot(row, new ItemStack(servers.get(row).get()));
                }
            }
        });
        for (int i = 0; i < CABINETS.size(); i++) {
            ctx.thenTeleport(SETTLE, rack(i).south(AWAY), Direction.NORTH)
                    .thenScreenshot(SETTLE, CABINETS.get(i).name());
        }
    }

    @ClientTest(timeoutTicks = 600)
    public static void roofFans_turnTheirRotorsInStillHousings(final ClientTestContext ctx) {
        ctx.thenBuild(0, world -> {
            world.setBlock(ROOF_RACK, ComputingModule.ADVANCED_SERVER_RACK.get().defaultBlockState()
                    .setValue(HorizontalDirectionalBlock.FACING, Direction.SOUTH));
            world.blockEntity(ROOF_RACK, ServerRackBlockEntity.class).getServers()
                    .setStackInSlot(0, new ItemStack(ComputingModule.ADVANCED_SERVER.get()));
            // An unseen block to stand on, so the camera holds still above the roof between the two looks.
            world.setBlock(ABOVE.below(), Blocks.BARRIER);
        })
                .thenTeleport(SETTLE, ABOVE, Direction.NORTH)
                .then(SETTLE, () -> ctx.player().setXRot(LOOK_DOWN))
                .thenScreenshot(SETTLE, "roof")
                .thenScreenshot(FAN_GAP, "roof-turned-further");
    }

    @ClientTest(timeoutTicks = 900)
    public static void rack_showsItsUnitsAsTheyComeAndGo(final ClientTestContext ctx) {
        final NativeImage[] first = new NativeImage[1];
        ctx.afterTest(() -> {
            if (first[0] != null) {
                first[0].close();
            }
            DrawingSettings.FILE.set(DrawingSettings.INSTANCING, true);
        });
        ctx.thenBuild(0, world -> cabinet(world, CHANGING_RACK, ComputingModule.SERVER_RACK.get()).getServers()
                        .setStackInSlot(0, ServerStacks.defaultServer()))
                .thenTeleport(SETTLE, CHANGING_RACK.south(AWAY), Direction.NORTH)
                .then(SETTLE * 2, () -> first[0] = front(ctx))
                .thenBuild(0, world -> units(world).setStackInSlot(CHANGING_ROW, ServerStacks.defaultServer()))
                .then(SETTLE, () -> {
                    try (NativeImage mounted = front(ctx)) {
                        final double changed = changed(first[0], mounted);
                        ctx.assertTrue(changed > A_SERVER, "a server just mounted is seen in its row: " + changed
                                + " of the view changed");
                    }
                })
                .thenScreenshot(0, "a-server-mounted")
                .thenBuild(0, world -> units(world).setStackInSlot(CHANGING_ROW, ItemStack.EMPTY))
                .then(SETTLE, () -> looksAsAtFirst(ctx, "server-taken-out", first[0]))
                .then(0, () -> DrawingSettings.FILE.set(DrawingSettings.INSTANCING, false))
                .then(SETTLE, () -> looksAsAtFirst(ctx, "drawn-alone", first[0]));
    }

    @ClientTest(timeoutTicks = 900)
    public static void supercomputerRacks_showTheirNodesUnderTheirPanels(final ClientTestContext ctx) {
        ctx.thenBuild(0, world -> {
            final ServerRackBlockEntity standard = cabinet(world, STANDARD_SUPERCOMPUTER,
                    ComputingModule.SUPERCOMPUTER_RACK.get());
            standard.getServers().setStackInSlot(0, ServerStacks.defaultSupercomputerNode());
            standard.getServers().setStackInSlot(2, ServerStacks.defaultSupercomputerNode());
            final ServerRackBlockEntity advanced = cabinet(world, ADVANCED_SUPERCOMPUTER,
                    ComputingModule.ADVANCED_SUPERCOMPUTER_RACK.get());
            advanced.getServers().setStackInSlot(0, ServerStacks.advancedSupercomputerNode());
            advanced.getServers().setStackInSlot(2, ServerStacks.advancedSupercomputerNode());
            advanced.getServers().setStackInSlot(4, ServerStacks.defaultSupercomputerNode());
            world.setBlock(STANDARD_SUPERCOMPUTER.offset(1, 0, 1), ComputingModule.HBW_INTERFACE.get());
            world.setBlock(ADVANCED_SUPERCOMPUTER.offset(1, 0, 1), ComputingModule.ADVANCED_HBW_INTERFACE.get());
        })
                .thenTeleport(SETTLE, STANDARD_SUPERCOMPUTER.south(AWAY), Direction.NORTH)
                .thenScreenshot(SETTLE, "supercomputer-standard")
                .thenTeleport(SETTLE, ADVANCED_SUPERCOMPUTER.south(AWAY), Direction.NORTH)
                .thenScreenshot(SETTLE, "supercomputer-advanced")
                .thenBuild(0, world -> {
                    world.blockEntity(STANDARD_SUPERCOMPUTER, ServerRackBlockEntity.class).toggleServicePanel();
                    world.blockEntity(ADVANCED_SUPERCOMPUTER, ServerRackBlockEntity.class).toggleServicePanel();
                })
                .thenScreenshot(SETTLE, "supercomputer-advanced-open")
                .thenTeleport(SETTLE, STANDARD_SUPERCOMPUTER.south(AWAY), Direction.NORTH)
                .thenScreenshot(SETTLE, "supercomputer-standard-open");
    }

    private static ServerRackBlockEntity cabinet(final TestWorldBuilder world, final BlockPos at, final Block block) {
        world.setBlock(at, block.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.SOUTH));
        return world.blockEntity(at, ServerRackBlockEntity.class);
    }

    private static BlockPos rack(final int index) {
        return new BlockPos(index * SPACING, 2, ROW_Z);
    }

    private static ItemStackHandler units(final TestWorldBuilder world) {
        return world.blockEntity(CHANGING_RACK, ServerRackBlockEntity.class).getServers();
    }

    /* The middle of the view, a third of it each way: the rack's rows, clear of its roof, whose fans turn. */
    private static NativeImage front(final ClientTestContext ctx) {
        final int width = ctx.mc().getWindow().getGuiScaledWidth();
        final int height = ctx.mc().getWindow().getGuiScaledHeight();
        return ctx.capture(width / 3, height / 3, width / 3, height / 3);
    }

    private static void looksAsAtFirst(final ClientTestContext ctx, final String label, final NativeImage first) {
        try (NativeImage now = front(ctx)) {
            ctx.assertSamePicture(label, now, first);
        }
    }

    /* The share of the pixels that changed by more than a little in some channel. */
    private static double changed(final NativeImage before, final NativeImage after) {
        int out = 0;
        for (int y = 0; y < before.getHeight(); y++) {
            for (int x = 0; x < before.getWidth(); x++) {
                final int was = before.getPixelRGBA(x, y);
                final int is = after.getPixelRGBA(x, y);
                boolean differs = false;
                for (int shift = 0; shift <= 16; shift += 8) {
                    differs |= Math.abs((was >> shift & 0xFF) - (is >> shift & 0xFF)) > CHANGED;
                }
                out += differs ? 1 : 0;
            }
        }
        return (double) out / (before.getWidth() * before.getHeight());
    }

    /** An age's rack and the servers seated in it, from the top row down. */
    private record Cabinet(String name, BlockEntry<ServerRackBlock> block, List<ItemEntry<?>> servers) {
    }
}
