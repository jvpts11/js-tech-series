/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.core;

import com.mojang.logging.LogUtils;
import dev.jstech.core.client.light.ColouredLights;
import dev.jstech.core.client.light.LightCubes;
import dev.jstech.core.light.LampBlockEntity;
import dev.jstech.core.light.LightCube;
import dev.jstech.core.light.LightingSettings;
import dev.jstech.tests.TestLights;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.slf4j.Logger;

/**
 * Places lit by the Core's light, as a player sees them: a machine hall with a red alarm, a cold lamp and a lantern; a
 * street after dusk, with a lamp a post stands before; and three lamps of plain colours that meet on a wall and a
 * floor. Each with the light on and off, the frames a second of the hall measured in both; a machine in the hall red on
 * the alarm's side, as the blocks beside it are; and a computer's screen lighting the desk before it.
 */
public final class LightScenesClientTests {

    private static final Logger LOGGER = LogUtils.getLogger();
    /* Where the middle of a place's floor is, the player standing before it. */
    private static final int MIDDLE_X = 0;
    private static final int FLOOR = 2;
    private static final int MIDDLE_Z = 10;
    private static final int SETTLE = 10;
    private static final int WAIT = 400;
    private static final long NIGHT = 18_000L;
    private static final long DAY = 6_000L;
    private static final long FULL_DAY = 24_000L;
    private static final long DUSK = 13_000L;
    private static final int FOV = 56;
    private static final int BRIGHT = 13;
    private static final int TICKS_A_SECOND = 20;
    private static final int SECONDS = 4;
    /* The most of a frame the light may take, in milliseconds: a sixteenth of one at sixty a second. */
    private static final double MOST_MILLIS = 1.0;
    private static final double MILLIS = 1000.0;
    private static final int UNCAPPED = 260;

    private LightScenesClientTests() {
    }

    @ClientTest(timeoutTicks = 3000)
    public static void hall_isLitInTheColoursOfItsLamps(final ClientTestContext ctx) {
        final double[] frames = new double[3];
        final int[] saved = new int[3];
        view(ctx, saved);
        ctx.thenServer(0, level -> {
            level.setDayTime(NIGHT);
            hall(ctx, level);
        }).thenBuild(SETTLE, world -> {
            world.placeRunningMainframe(at(3, 0, 3));
            world.placeSeededRack(at(-5, 0, 4), Direction.NORTH);
        });
        stand(ctx, 0, 1, -6);
        final BlockPos alarm = at(-5, 4, 5);
        ctx.thenWaitUntil(() -> night(ctx), WAIT, "night on the player's game")
                .thenWaitUntil(() -> ColouredLights.spread() >= 3, WAIT, "the hall's lamps to be found")
                .then(SETTLE, () -> look(ctx, 0.4, 1.7, 3.75))
                .thenWaitUntil(() -> shining(ctx, alarm) >= BRIGHT, WAIT, "the alarm at its brightest")
                .thenScreenshot(1, "light-hall-new")
                .then(0, () -> {
                    final LightCube cube = around(ctx, at(3, 0, 3));
                    ctx.assertTrue(cube != null, "lamps light the machine in the hall");
                    final LightCube rack = around(ctx, at(-4, 0, 3));
                    ctx.assertTrue(rack != null, "and the rack by the alarm");
                    final int west = LightCube.side(-1, 0, 0);
                    ctx.assertTrue(rack.share(west, 0) > rack.share(west, 2),
                            "the rack is redder than blue on the alarm's side: " + rack.share(west, 0) + " red, "
                                    + rack.share(west, 2) + " blue");
                });
        frames(ctx, frames, 0);
        ctx.then(0, () -> LightingSettings.FILE.set(LightingSettings.BLOOM, 0.0));
        frames(ctx, frames, 2);
        ctx.then(0, () -> LightingSettings.FILE.set(LightingSettings.BLOOM, 1.0))
                .then(0, () -> LightingSettings.FILE.set(LightingSettings.ENABLED, false))
                .thenWaitUntil(() -> ColouredLights.spread() == 0, WAIT, "the light to let go of its lamps")
                .thenScreenshot(SETTLE * 2, "light-hall-off");
        frames(ctx, frames, 1);
        ctx.then(0, () -> {
            final double taken = MILLIS / frames[0] - MILLIS / frames[1];
            LOGGER.info("[JSC-BENCH] hall with the light on {} fps, with no glow {} fps, off {} fps: {} ms a frame",
                    Math.round(frames[0]), Math.round(frames[2]), Math.round(frames[1]),
                    String.format(Locale.ROOT, "%.3f", taken));
            ctx.assertTrue(taken < MOST_MILLIS, "the light takes little of a frame: " + taken + " ms, " + frames[0]
                    + " frames a second with it and " + frames[1] + " without");
        }).then(0, () -> LightingSettings.FILE.set(LightingSettings.ENABLED, true));
        clear(ctx);
    }

    @ClientTest(timeoutTicks = 2400)
    public static void street_glowsWhereItsLampsAreSeen(final ClientTestContext ctx) {
        view(ctx, new int[3]);
        ctx.thenServer(0, level -> {
            level.setDayTime(NIGHT);
            street(ctx, level);
        }).thenBuild(SETTLE, world -> world.placeRunningMainframe(at(-3, 0, 1)));
        stand(ctx, 1, 0, -7);
        ctx.thenWaitUntil(() -> night(ctx), WAIT, "night on the player's game")
                .thenWaitUntil(() -> ColouredLights.spread() >= 4, WAIT, "the street's lamps to be found")
                .then(SETTLE, () -> look(ctx, 0.1, 1.6, 3.75))
                .thenScreenshot(SETTLE * 2, "light-street-new")
                .then(0, () -> LightingSettings.FILE.set(LightingSettings.ENABLED, false))
                .thenScreenshot(SETTLE * 4, "light-street-off")
                .then(0, () -> LightingSettings.FILE.set(LightingSettings.ENABLED, true));
        clear(ctx);
    }

    @ClientTest(timeoutTicks = 2400)
    public static void colours_meetAsLight(final ClientTestContext ctx) {
        view(ctx, new int[3]);
        ctx.thenServer(0, level -> {
            level.setDayTime(NIGHT);
            lab(ctx, level);
        });
        stand(ctx, 0, 2, -4);
        final BlockPos alarm = at(-6, 4, 8);
        ctx.thenWaitUntil(() -> night(ctx), WAIT, "night on the player's game")
                .thenWaitUntil(() -> ColouredLights.spread() >= 3, WAIT, "the three lamps to be found")
                .then(SETTLE, () -> look(ctx, 0.5, 1.6, 5.6))
                .thenWaitUntil(() -> shining(ctx, alarm) >= BRIGHT, WAIT, "the alarm at its brightest")
                .thenScreenshot(1, "light-lab-new")
                .then(0, () -> LightingSettings.FILE.set(LightingSettings.ENABLED, false))
                .thenScreenshot(SETTLE * 4, "light-lab-off")
                .then(0, () -> LightingSettings.FILE.set(LightingSettings.ENABLED, true));
        clear(ctx);
    }

    /* A lit screen in a dark room lights what is before it, and by the game's own light the place stays dark. */
    @ClientTest(timeoutTicks = 2400)
    public static void screen_lightsTheDeskBeforeIt(final ClientTestContext ctx) {
        final BlockPos monitor = new BlockPos(6, 2, 2);
        final BlockPos before = monitor.east();
        view(ctx, new int[3]);
        ctx.thenServer(0, level -> {
            level.setDayTime(NIGHT);
            for (final BlockPos floor : BlockPos.betweenClosed(new BlockPos(6, 1, -2), new BlockPos(12, 1, 6))) {
                level.setBlock(ctx.abs(floor), Blocks.WHITE_CONCRETE.defaultBlockState(), Block.UPDATE_ALL);
            }
        }).thenBuild(0, world -> {
            world.buildCraftingNetwork();
            world.placeMonitor(monitor, Direction.EAST);
        }).thenTeleport(SETTLE, new BlockPos(10, 2, 2), Direction.WEST)
                .thenWaitUntil(() -> night(ctx), WAIT, "night on the player's game")
                .thenWaitUntil(() -> ColouredLights.lights(ctx.abs(before)), WAIT, "the screen to light the desk")
                .thenAssert(0, () -> ctx.mc().level.getBrightness(LightLayer.BLOCK, ctx.abs(before)) == 0,
                        "the game's own light there stays dark")
                .then(0, () -> ctx.lookAt(Vec3.atBottomCenterOf(ctx.abs(before))))
                .thenScreenshot(SETTLE * 2, "light-screen-on-the-desk")
                .thenServer(0, level -> {
                    level.setDayTime(DAY);
                    for (final BlockPos floor : BlockPos.betweenClosed(new BlockPos(6, 1, -2),
                            new BlockPos(12, 1, 6))) {
                        level.setBlock(ctx.abs(floor), Blocks.GRASS_BLOCK.defaultBlockState(), Block.UPDATE_ALL);
                    }
                });
    }

    /* A machine hall at night, closed: an alarm on one side, a cold lamp over the Mainframe, a lantern in its middle. */
    private static void hall(final ClientTestContext ctx, final ServerLevel level) {
        fill(ctx, level, -7, -1, -9, 7, 5, 6, Blocks.LIGHT_GRAY_CONCRETE);
        fill(ctx, level, -6, 0, -8, 6, 4, 5, Blocks.AIR);
        fill(ctx, level, -6, -1, -8, 6, -1, 5, Blocks.POLISHED_DEEPSLATE);
        fill(ctx, level, -6, 5, -8, 6, 5, 5, Blocks.DEEPSLATE_TILES);
        fill(ctx, level, -6, 0, 6, 6, 0, 6, Blocks.POLISHED_ANDESITE);
        fill(ctx, level, -3, 0, 5, -3, 4, 5, Blocks.POLISHED_DEEPSLATE);
        fill(ctx, level, 2, 0, 5, 2, 4, 5, Blocks.POLISHED_DEEPSLATE);
        put(ctx, level, -5, 4, 5, TestLights.ALARM_LAMP.get().defaultBlockState());
        put(ctx, level, -5, 5, 5, Blocks.REDSTONE_BLOCK.defaultBlockState());
        put(ctx, level, 5, 4, 3, Blocks.SEA_LANTERN.defaultBlockState());
        put(ctx, level, -1, 3, 3, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
        put(ctx, level, -1, 4, 3, Blocks.CHAIN.defaultBlockState());
    }

    /* A village street after dusk: a lantern on its post, a window lit from inside, a green lamp and another lantern. */
    private static void street(final ClientTestContext ctx, final ServerLevel level) {
        fill(ctx, level, -14, -1, -6, 14, -1, 13, Blocks.MOSS_BLOCK);
        fill(ctx, level, 0, -1, -6, 2, -1, 4, Blocks.DIRT_PATH);
        fill(ctx, level, -9, 0, 5, -3, 3, 10, Blocks.OAK_PLANKS);
        for (final int x : new int[] {-9, -6, -3}) {
            fill(ctx, level, x, 0, 5, x, 3, 5, Blocks.OAK_LOG);
        }
        for (int step = 0; step < 4; step++) {
            fill(ctx, level, -10 + step, 4 + step, 4, -2 - step, 4 + step, 11, Blocks.SPRUCE_PLANKS);
        }
        put(ctx, level, -8, 1, 5, Blocks.SHROOMLIGHT.defaultBlockState());
        fill(ctx, level, 6, 0, 6, 12, 4, 11, Blocks.STONE_BRICKS);
        fill(ctx, level, 6, 5, 6, 12, 5, 11, Blocks.POLISHED_ANDESITE);
        put(ctx, level, 8, 3, 6, Blocks.VERDANT_FROGLIGHT.defaultBlockState());
        fill(ctx, level, 1, 0, 3, 1, 3, 3, Blocks.STRIPPED_SPRUCE_LOG);
        put(ctx, level, 0, 3, 3, Blocks.STRIPPED_SPRUCE_LOG.defaultBlockState());
        put(ctx, level, 0, 2, 3, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
        put(ctx, level, 4, 0, 2, Blocks.BARREL.defaultBlockState());
        put(ctx, level, 4, 1, 2, Blocks.LANTERN.defaultBlockState());
        put(ctx, level, 5, 0, 1, Blocks.BARREL.defaultBlockState());
        put(ctx, level, 3, 0, 0, Blocks.BARREL.defaultBlockState());
    }

    /* Three lamps of plain colours before one wall, over one floor. */
    private static void lab(final ClientTestContext ctx, final ServerLevel level) {
        fill(ctx, level, -13, -1, -12, 13, 8, 9, Blocks.WHITE_CONCRETE);
        fill(ctx, level, -12, 0, -11, 12, 7, 8, Blocks.AIR);
        fill(ctx, level, -12, 0, 9, 12, 0, 9, Blocks.LIGHT_GRAY_CONCRETE);
        for (final int[] post : new int[][] {{-6, 4}, {6, 4}, {0, 6}}) {
            fill(ctx, level, post[0], 0, post[1], post[0], 1, post[1], Blocks.POLISHED_ANDESITE);
        }
        put(ctx, level, -6, 4, 8, TestLights.ALARM_LAMP.get().defaultBlockState());
        put(ctx, level, -6, 5, 8, Blocks.REDSTONE_BLOCK.defaultBlockState());
        put(ctx, level, 0, 4, 8, TestLights.FRAGILE_LAMP.get().defaultBlockState());
        put(ctx, level, 6, 4, 8, Blocks.SEA_LANTERN.defaultBlockState());
    }

    /* The game as a picture is taken of it: no hand and no bars, the view as wide as the places were drawn for. */
    private static void view(final ClientTestContext ctx, final int[] saved) {
        final Minecraft mc = ctx.mc();
        saved[0] = mc.options.fov().get();
        saved[1] = mc.options.framerateLimit().get();
        saved[2] = mc.options.enableVsync().get() ? 1 : 0;
        ctx.afterTest(() -> {
            mc.options.hideGui = false;
            mc.options.fov().set(saved[0]);
            mc.options.framerateLimit().set(saved[1]);
            mc.options.enableVsync().set(saved[2] == 1);
            LightingSettings.FILE.set(LightingSettings.ENABLED, true);
            ctx.serverPlayer().serverLevel().getServer().execute(() -> empty(ctx, ctx.serverPlayer().serverLevel()));
        });
        ctx.then(0, () -> {
            mc.options.hideGui = true;
            mc.options.fov().set(FOV);
            mc.getToasts().clear();
        }).thenServer(0, level -> empty(ctx, level));
    }

    /* Stands the player in the place, on a block nobody sees where that is off its floor. */
    private static void stand(final ClientTestContext ctx, final int x, final int y, final int z) {
        ctx.thenServer(0, level -> {
            if (y > 0) {
                put(ctx, level, x, y - 1, z, Blocks.BARRIER.defaultBlockState());
            }
        }).thenTeleport(SETTLE, at(x, y, z), Direction.SOUTH);
    }

    private static void look(final ClientTestContext ctx, final double x, final double y, final double z) {
        final BlockPos middle = ctx.abs(at(0, 0, 0));
        ctx.lookAt(new Vec3(middle.getX() + x, middle.getY() + y, middle.getZ() + z));
    }

    /* Reads the frames a second for a few seconds, let run as fast as they come. */
    private static void frames(final ClientTestContext ctx, final double[] into, final int at) {
        final FrameRate rate = new FrameRate();
        ctx.then(0, () -> {
            ctx.mc().options.enableVsync().set(false);
            ctx.mc().options.framerateLimit().set(UNCAPPED);
        }).thenWaitUntil(rate, (SECONDS + 3) * TICKS_A_SECOND, "the frames to be counted")
                .then(0, () -> into[at] = rate.mean());
    }

    /* The light on a whole block standing at {@code at}. */
    private static LightCube around(final ClientTestContext ctx, final BlockPos at) {
        final Vec3 stands = Vec3.atLowerCornerOf(ctx.abs(at)).subtract(ctx.mc().gameRenderer.getMainCamera()
                .getPosition());
        return LightCubes.on(new Matrix4f().translation((float) stands.x, (float) stands.y, (float) stands.z),
                new AABB(0, 0, 0, 1, 1, 1), 0);
    }

    private static int shining(final ClientTestContext ctx, final BlockPos at) {
        final ClientLevel level = ctx.mc().level;
        return level != null && level.getBlockEntity(ctx.abs(at)) instanceof LampBlockEntity lamp ? lamp.shining() : 0;
    }

    private static boolean night(final ClientTestContext ctx) {
        final ClientLevel level = ctx.mc().level;
        return level != null && level.getDayTime() % FULL_DAY > DUSK;
    }

    private static void clear(final ClientTestContext ctx) {
        ctx.thenServer(0, level -> {
            level.setDayTime(DAY);
            empty(ctx, level);
        });
    }

    /* Everything the places are made of, back to air, over the arena's own ground. */
    private static void empty(final ClientTestContext ctx, final ServerLevel level) {
        fill(ctx, level, -14, 0, -12, 14, 9, 13, Blocks.AIR);
        fill(ctx, level, -14, -1, -12, 14, -1, 13, Blocks.GRASS_BLOCK);
    }

    private static BlockPos at(final int x, final int y, final int z) {
        return new BlockPos(MIDDLE_X + x, FLOOR + y, MIDDLE_Z + z);
    }

    private static void put(final ClientTestContext ctx, final ServerLevel level, final int x, final int y, final int z,
                            final BlockState state) {
        level.setBlock(ctx.abs(at(x, y, z)), state, Block.UPDATE_ALL);
    }

    private static void fill(final ClientTestContext ctx, final ServerLevel level, final int x0, final int y0,
                             final int z0, final int x1, final int y1, final int z1, final Block block) {
        for (int x = x0; x <= x1; x++) {
            for (int y = y0; y <= y1; y++) {
                for (int z = z0; z <= z1; z++) {
                    level.setBlock(ctx.abs(at(x, y, z)), block.defaultBlockState(), Block.UPDATE_CLIENTS
                            | Block.UPDATE_KNOWN_SHAPE);
                }
            }
        }
    }

    /* The frames a second, read once a second while it is waited on, the first left out. */
    private static final class FrameRate implements BooleanSupplier {

        private int ticks;
        private int read;
        private double sum;

        @Override
        public boolean getAsBoolean() {
            this.ticks++;
            if (this.ticks > TICKS_A_SECOND && this.ticks % TICKS_A_SECOND == 0) {
                this.sum += Minecraft.getInstance().getFps();
                this.read++;
            }
            return this.read >= SECONDS;
        }

        private double mean() {
            return this.read == 0 ? 0 : this.sum / this.read;
        }
    }
}
