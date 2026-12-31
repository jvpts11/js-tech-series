/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.series;

import dev.jstech.core.energy.WrongClass;
import dev.jstech.core.jstechseries.energy.AbstractPortableEnergyInterfaceBlockEntity;
import dev.jstech.core.jstechseries.energy.JsEnergy;
import dev.jstech.core.jstechseries.energy.PortableEnergyInterfaces;
import dev.jstech.core.jstechseries.energy.PortableJeInterfaceBlockEntity;
import dev.jstech.core.jstechseries.energy.VoltageClass;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import java.util.Objects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

/**
 * The portable energy interfaces as the player sees them: a pair of each energy docked, their connectors out to meet in
 * the gap, the one of J's Energy in each voltage class's colour, and both from behind, where the line goes in.
 */
public final class PortableEnergyInterfaceClientTests {

    private static final int FLOOR = 2;
    private static final int DOCKED_ROW = 4;
    private static final int CLASS_ROW = 14;
    private static final int SETTLE = 10;
    private static final int DOCK_WAIT = 80;
    private static final BlockPos JE_WEST = new BlockPos(0, FLOOR, DOCKED_ROW);
    private static final BlockPos FE_WEST = new BlockPos(6, FLOOR, DOCKED_ROW);

    private PortableEnergyInterfaceClientTests() {
    }

    @ClientTest(timeoutTicks = 900)
    public static void interfaces_dockAndWearTheirColours(final ClientTestContext ctx) {
        if (PortableEnergyInterfaces.JE == null || PortableEnergyInterfaces.FE == null) {
            return;
        }
        ctx.thenGive(0).thenServer(0, level -> {
            put(ctx, level, JE_WEST, Direction.EAST, PortableEnergyInterfaces.JE.get());
            put(ctx, level, JE_WEST.east(3), Direction.WEST, PortableEnergyInterfaces.JE.get());
            become(ctx, level, JE_WEST, VoltageClass.MEDIUM);
            become(ctx, level, JE_WEST.east(3), VoltageClass.MEDIUM);
            put(ctx, level, FE_WEST, Direction.EAST, PortableEnergyInterfaces.FE.get());
            put(ctx, level, FE_WEST.east(3), Direction.WEST, PortableEnergyInterfaces.FE.get());
            for (final VoltageClass voltage : VoltageClass.values()) {
                final BlockPos at = new BlockPos(voltage.rank() * 2, FLOOR, CLASS_ROW);
                // Its back toward the player, in its class's colour.
                put(ctx, level, at, Direction.SOUTH, PortableEnergyInterfaces.JE.get());
                become(ctx, level, at, voltage);
            }
            put(ctx, level, new BlockPos(12, FLOOR, CLASS_ROW), Direction.SOUTH, PortableEnergyInterfaces.FE.get());
        })
                .thenTeleport(SETTLE, new BlockPos(1, FLOOR, 1), Direction.SOUTH)
                .thenWaitUntil(() -> docked(ctx, JE_WEST) && docked(ctx, FE_WEST), DOCK_WAIT, "both pairs to dock")
                .then(0, () -> ctx.lookAt(Vec3.atCenterOf(ctx.abs(JE_WEST.east()))))
                .thenScreenshot(SETTLE * 2, "portable-je")
                .thenTeleport(SETTLE, new BlockPos(7, FLOOR, 1), Direction.SOUTH)
                .then(0, () -> ctx.lookAt(Vec3.atCenterOf(ctx.abs(FE_WEST.east()))))
                .thenScreenshot(SETTLE, "portable-fe")
                .thenTeleport(SETTLE, new BlockPos(7, FLOOR, 8), Direction.SOUTH)
                .thenScreenshot(SETTLE, "portable-backs");
    }

    private static boolean docked(final ClientTestContext ctx, final BlockPos at) {
        return ctx.mc().level != null && ctx.mc().level.getBlockEntity(ctx.abs(at))
                instanceof AbstractPortableEnergyInterfaceBlockEntity face && face.docked()
                && face.drawnReach(1F) > 15F;
    }

    private static void put(final ClientTestContext ctx, final ServerLevel level, final BlockPos at,
                            final Direction facing, final Block block) {
        level.setBlockAndUpdate(ctx.abs(at), block.defaultBlockState().setValue(BlockStateProperties.FACING, facing));
    }

    /* A line of that class meets its back. */
    private static void become(final ClientTestContext ctx, final ServerLevel level, final BlockPos at,
                               final VoltageClass voltage) {
        if (level.getBlockEntity(ctx.abs(at)) instanceof PortableJeInterfaceBlockEntity face) {
            Objects.requireNonNull(face.port(face.facing().getOpposite()), "no port at its back")
                    .meetWrongClass(WrongClass.UNDERVOLTAGE, JsEnergy.classOf(voltage), level.getGameTime());
        }
    }
}
