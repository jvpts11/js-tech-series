/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import com.mojang.logging.LogUtils;
import dev.jstech.computers.chain.machine.ChainMachine;
import dev.jstech.computers.chain.machine.ChainMachineBlockEntity;
import dev.jstech.computers.chain.machine.ChainMachines;
import dev.jstech.core.client.effect.EffectEngine;
import dev.jstech.core.client.instancing.Instancing;
import dev.jstech.core.client.model.kit.KitInstancing;
import dev.jstech.core.client.model.kit.KitTally;
import dev.jstech.core.model.DrawingSettings;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.clienttest.FrameRate;
import dev.jstech.tests.clienttest.TestShaderPacks;
import dev.jstech.tests.testkit.BenchReport;
import dev.jstech.tests.testkit.computers.ChainMachineSite;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

/**
 * A yard with one of every chain machine, all at work and in sight, as a big factory is: their models reach the
 * graphics card the fast ways, with a shader pack, without one, and once a pack is turned off again, never corner by
 * corner, which brings a game to a few frames a second. The frames a second each way go to the bench's report.
 */
public final class ChainYardClientTests {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final BlockPos CORNER = new BlockPos(-32, 2, 4);
    /* The yard: so many machines across, one every so many blocks each way, more than the longest is long. */
    private static final int ACROSS = 8;
    private static final int PITCH = 8;
    private static final int TALLEST = 7;
    private static final BlockPos STAND = new BlockPos(0, 14, -8);
    private static final float LOOKING_DOWN = 30F;
    private static final BlockPos LOOKED_AT = new BlockPos(0, 2, 18);
    private static final BlockPos BEHIND = new BlockPos(0, 2, -34);
    private static final long DAY = 6_000L;
    private static final int WAIT = 600;
    private static final int SETTLE = 20;
    /* The machines in sight of so many at least, for the counts to tell of a yard and not of a corner of one. */
    private static final int SEEN = 20;
    /* The faces a frame may hand over corner by corner: a console's words, and nothing that grows with the yard. */
    private static final int FEW = 100;
    private static final String RUNNING = "Running";
    private static final String BENCH = "chain_yard";

    private ChainYardClientTests() {
    }

    @ClientTest(timeoutTicks = 6000)
    public static void yardAtWork_isNeverDrawnCornerByCorner(final ClientTestContext ctx) {
        final List<ChainMachine> machines = List.copyOf(ChainMachines.all());
        final List<BlockPos> terminals = new ArrayList<>();
        final FrameRate.Uncapped uncapped = new FrameRate.Uncapped(ctx.mc());
        final BenchReport report = new BenchReport(BENCH).put("machines", machines.size());
        ctx.afterTest(() -> {
            uncapped.restore();
            together(true);
            if (TestShaderPacks.here()) {
                TestShaderPacks.draw(null);
            }
            ctx.server().execute(() -> clear(ctx, ctx.serverLevel(), machines.size()));
        });
        ctx.thenServer(0, level -> {
                    // Hanging over the yard's edge, flying so it does not fall, to look across all of it.
                    final ServerPlayer player = ctx.serverPlayer();
                    final Vec3 over = Vec3.atCenterOf(ctx.abs(STAND));
                    player.getAbilities().flying = true;
                    player.onUpdateAbilities();
                    player.teleportTo(level, over.x, over.y, over.z, 0F, LOOKING_DOWN);
                    level.setDayTime(DAY);
                    clear(ctx, level, machines.size());
                })
                .thenBuild(2, world -> {
                    for (int i = 0; i < machines.size(); i++) {
                        terminals.add(ChainMachineSite.lay(machines.get(i), cell(i), world::setBlock));
                    }
                })
                .thenWaitUntilServer(level -> terminals.stream().allMatch(at -> level.getBlockEntity(ctx.abs(at))
                        instanceof ChainMachineBlockEntity built && built.formed()), WAIT, "every machine to form",
                        level -> "one stands unformed")
                .thenWaitUntil(() -> terminals.stream().allMatch(at -> machine(ctx, at) != null
                        && machine(ctx, at).formed()), WAIT, "every machine to stand formed on the player's game")
                .then(SETTLE, () -> {
                    ctx.lookAt(Vec3.atCenterOf(ctx.abs(LOOKED_AT)));
                    uncapped.apply();
                })
                .thenScreenshot(SETTLE, "chain-yard-at-rest")
                .thenServer(0, level -> terminals.forEach(at -> work(ctx, level, at)))
                .thenWaitUntil(() -> terminals.stream().allMatch(at -> machine(ctx, at) != null
                        && machine(ctx, at).formed() && machine(ctx, at).running()), WAIT,
                        "every machine to be at work on the player's game")
                .thenWaitUntil(() -> KitInstancing.drawnLastFrame() >= SEEN, WAIT, "the yard to be drawn together",
                        ChainYardClientTests::tally)
                .thenScreenshot(SETTLE, "chain-yard")
                .then(0, () -> {
                    few(ctx, "without a pack");
                    ctx.assertTrue(terminals.stream().allMatch(at -> machine(ctx, at).running()),
                            "every machine is still at work");
                });
        counted(ctx, report, "fps");
        if (TestShaderPacks.here()) {
            ctx.then(0, () -> TestShaderPacks.draw(TestShaderPacks.DEFERRED))
                    .thenWaitUntil(Instancing::shaderPack, TestShaderPacks.WAIT, "the pack to draw the world")
                    .thenWaitUntil(() -> KitTally.keptLastFrame() >= SEEN, WAIT,
                            "what stands still of the yard to be kept on the graphics card",
                            ChainYardClientTests::tally)
                    .thenScreenshot(SETTLE, "chain-yard-under-a-pack")
                    .then(0, () -> {
                        few(ctx, "under a pack");
                        ctx.assertTrue(KitTally.posedLastFrame() >= SEEN, "what moves is posed on the graphics card: "
                                + tally());
                        ctx.assertTrue(KitTally.facesInBulkLastFrame() < KitTally.posedLastFrame() * FEW,
                                "and little of it is handed over at all: " + tally());
                    });
            counted(ctx, report, "fps_under_a_pack");
            ctx.then(0, () -> report.put("faces_in_bulk_under_a_pack", KitTally.facesInBulkLastFrame())
                            .put("posed_under_a_pack", KitTally.posedLastFrame()))
                    // What the pack takes by itself: the same land with the yard behind the player.
                    .then(0, () -> ctx.lookAt(Vec3.atCenterOf(ctx.abs(BEHIND))));
            counted(ctx, report, "fps_under_a_pack_looking_away");
            ctx.then(0, () -> ctx.lookAt(Vec3.atCenterOf(ctx.abs(LOOKED_AT))))
                    .then(0, () -> together(false))
                    .thenWaitUntil(() -> KitTally.facesOneByOneLastFrame() > SEEN * FEW, WAIT,
                            "the yard to be drawn corner by corner")
                    .thenScreenshot(SETTLE, "chain-yard-under-a-pack-one-by-one");
            counted(ctx, report, "fps_under_a_pack_one_by_one");
            ctx.then(0, () -> {
                        together(true);
                        TestShaderPacks.draw(null);
                    })
                    .thenWaitUntil(() -> !Instancing.shaderPack(), TestShaderPacks.WAIT, "the pack to be put away")
                    .thenWaitUntil(() -> KitInstancing.drawnLastFrame() >= SEEN, WAIT,
                            "the yard to be drawn together again once the pack is turned off",
                            ChainYardClientTests::tally)
                    .then(SETTLE, () -> few(ctx, "once the pack is turned off"));
            counted(ctx, report, "fps_once_the_pack_is_off");
        }
        ctx.then(0, () -> {
            LOGGER.info("[JSC-BENCH] {} {}", BENCH, report.summary());
            try {
                report.write();
            } catch (final IOException failed) {
                LOGGER.warn("[JSC-BENCH] the numbers of {} could not be written", BENCH, failed);
            }
        })
                // Machines taken down let go of what they gave off, and the next test finds nothing in the air.
                .thenServer(0, level -> clear(ctx, level, machines.size()))
                .thenWaitUntil(() -> EffectEngine.particles() == 0, WAIT, "the yard's smoke to clear",
                        () -> EffectEngine.particles() + " particles are left");
    }

    /* Counts the frames a second for a while, into {@code report} as {@code name}. */
    private static void counted(final ClientTestContext ctx, final BenchReport report, final String name) {
        final FrameRate frames = new FrameRate();
        ctx.thenWaitUntil(frames, FrameRate.MOST_TICKS, "the frames to be counted")
                .then(0, () -> report.put(name, frames.mean()));
    }

    private static void few(final ClientTestContext ctx, final String when) {
        ctx.assertTrue(KitTally.facesOneByOneLastFrame() <= FEW, when + " next to no face is handed over corner by "
                + "corner: " + tally());
    }

    private static String tally() {
        return KitInstancing.drawnLastFrame() + " things drawn together, " + KitTally.keptLastFrame() + " kept, "
                + KitTally.posedLastFrame() + " posed, " + KitTally.facesInBulkLastFrame() + " faces in bulk, "
                + KitTally.facesOneByOneLastFrame() + " one by one";
    }

    /* Has the machine at {@code at} work as the player's game sees it: what it is told once its server starts it. */
    private static void work(final ClientTestContext ctx, final ServerLevel level, final BlockPos at) {
        ctx.serverPlayer().connection.send(ClientboundBlockEntityDataPacket.create(
                level.getBlockEntity(ctx.abs(at)), (machine, registries) -> {
                    final CompoundTag told = machine.getUpdateTag(registries);
                    told.putBoolean(RUNNING, true);
                    return told;
                }));
    }

    private static ChainMachineBlockEntity machine(final ClientTestContext ctx, final BlockPos at) {
        return ctx.mc().level.getBlockEntity(ctx.abs(at)) instanceof ChainMachineBlockEntity machine ? machine : null;
    }

    private static BlockPos cell(final int index) {
        return CORNER.offset(index % ACROSS * PITCH, 0, index / ACROSS * PITCH);
    }

    private static void together(final boolean on) {
        DrawingSettings.FILE.set(DrawingSettings.INSTANCING, on);
    }

    private static void clear(final ClientTestContext ctx, final ServerLevel level, final int machines) {
        final int deep = (machines + ACROSS - 1) / ACROSS * PITCH;
        BlockPos.betweenClosed(ctx.abs(CORNER), ctx.abs(CORNER.offset(ACROSS * PITCH - 1, TALLEST, deep - 1)))
                .forEach(at -> level.setBlock(at, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS));
    }
}
