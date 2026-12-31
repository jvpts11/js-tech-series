/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.core;

import com.google.gson.JsonParser;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.JsonOps;
import dev.jstech.core.JsCore;
import dev.jstech.core.client.draw.WorldBuffers;
import dev.jstech.core.client.effect.ClientEffects;
import dev.jstech.core.client.effect.EffectEditorScreen;
import dev.jstech.core.client.effect.EffectEngine;
import dev.jstech.core.client.effect.EffectFileWriter;
import dev.jstech.core.client.effect.EffectTools;
import dev.jstech.core.client.effect.NewEffectScreen;
import dev.jstech.core.client.effect.ScreenEffects;
import dev.jstech.core.client.instancing.Instancing;
import dev.jstech.core.effect.EffectDefinition;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.clienttest.TestShaderPacks;
import it.unimi.dsi.fastutil.objects.Object2ObjectLinkedOpenHashMap;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;

/**
 * Effects as a player sees them: steam rising from a block and drifting with the world's wind; sparks, an arc flash
 * and a laser at night; a tracer drawn out along its path, and the same one not, a dot; a jet attached to what emits
 * it going along with it however fast, a loose one left behind, and one held reaching further; bubbles that live only
 * in water; scorch on the ground; the screen's flash, shake, vignette and
 * the ring of a shockwave; the effects editor open on the real block, an emitter turned off and the file saved; a new
 * effect made from a starting point and opened in the editor; and a rocket's plume lighting the night under a shader
 * pack, run with Iris.
 */
public final class EffectsClientTests {

    private static final BlockPos TOWER = new BlockPos(0, 2, 4);
    private static final BlockPos STAND = new BlockPos(0, 3, -2);
    private static final BlockPos POOL = new BlockPos(3, 1, 4);
    private static final long NIGHT = 18_000L;
    private static final long DAY = 6_000L;
    private static final int WAIT = 300;
    private static final Object TOWER_HOLDER = new Object();
    private static final Logger LOGGER = LogUtils.getLogger();
    /* A pixel's channels past this are a tracer's white; the night is darker. */
    private static final int BRIGHT = 150;
    /* How long over tall a streak is at least, and a dot at most. */
    private static final double STREAK = 4.0;
    private static final double SQUARE_ENOUGH = 3.0;
    /* How far above the middle of the screen the crosshair reaches, in the screen's own units. */
    private static final int CROSSHAIR = 8;
    /*
     * A jet flying two blocks a tick for a second: an attached one's particles, flying a block from it in their life,
     * keep within two blocks of it, where a loose one's are left some eighteen behind; held reaching four times as
     * far, they fly four blocks.
     */
    private static final double FLIES = 2.0;
    private static final int FLIGHT = 20;
    private static final double NEAR = 2.0;
    private static final double LEFT_BEHIND = 10.0;
    private static final double REACH = 4.0;
    private static final double REACHED = 3.0;
    /* How many more pixels of the night sky a rocket's plume lights at least. */
    private static final int PLUME = 400;

    private EffectsClientTests() {
    }

    @ClientTest(timeoutTicks = 900)
    public static void steam_risesFromABlockAndDriftsWithTheWind(final ClientTestContext ctx) {
        ctx.afterTest(() -> ClientEffects.release(TOWER_HOLDER));
        ctx.thenTeleport(0, STAND, Direction.SOUTH)
                .thenServer(0, level -> {
                    clear(ctx, level);
                    for (int y = 2; y <= 4; y++) {
                        level.setBlockAndUpdate(ctx.abs(TOWER.atY(y)), Blocks.STONE_BRICKS.defaultBlockState());
                    }
                })
                .thenWaitUntil(() -> ctx.mc().level != null && ctx.mc().level.getBlockState(ctx.abs(TOWER.atY(4)))
                        .is(Blocks.STONE_BRICKS), WAIT, "the tower on the player's game")
                .then(0, () -> ClientEffects.holdOnBlock(TOWER_HOLDER, rl("steam"), ctx.abs(TOWER.atY(4))))
                .thenWaitUntil(() -> EffectEngine.particles() > 60, WAIT, "the plume to fill out")
                .then(40, () -> ctx.lookAt(Vec3.atCenterOf(ctx.abs(TOWER.atY(6)))))
                .thenScreenshot(10, "steam-plume")
                .then(0, () -> ClientEffects.release(TOWER_HOLDER))
                .thenWaitUntil(() -> EffectEngine.particles() == 0, WAIT, "the plume to thin out once let go")
                .thenServer(0, level -> clear(ctx, level));
    }

    @ClientTest(timeoutTicks = 900)
    public static void sparksArcAndLaser_atNight(final ClientTestContext ctx) {
        final Vec3 arc = Vec3.atCenterOf(ctx.abs(TOWER.atY(3)));
        ctx.thenTeleport(0, STAND, Direction.SOUTH)
                .thenServer(0, level -> {
                    clear(ctx, level);
                    level.setDayTime(NIGHT);
                    level.setBlockAndUpdate(ctx.abs(TOWER.atY(2)), Blocks.IRON_BLOCK.defaultBlockState());
                })
                .thenWaitUntil(() -> night(ctx), WAIT, "night on the player's game")
                .then(2, () -> {
                    ClientEffects.play(rl("arc_flash"), arc, new Vec3(0, 1, 0));
                    ClientEffects.play(rl("sparks"), arc.add(-2, 0, 0), new Vec3(0, 1, 0));
                    ClientEffects.play(rl("laser"), arc.add(2, 1.5, -3), new Vec3(0, 0, 1), arc.add(2, 0, 4));
                    ctx.lookAt(arc.add(0, 1, 0));
                })
                .thenScreenshot(4, "sparks-arc-laser-at-night")
                .thenAssert(0, () -> EffectEngine.particles() > 20, "sparks fly")
                .thenServer(0, level -> {
                    level.setDayTime(DAY);
                    clear(ctx, level);
                });
    }

    @ClientTest(timeoutTicks = 900)
    public static void tracers_streakAlongTheWayTheyGo(final ClientTestContext ctx) {
        final Vec3 from = Vec3.atCenterOf(ctx.abs(new BlockPos(-6, 5, 10)));
        final Vec3 east = new Vec3(1, 0, 0);
        final double[] shapes = new double[2];
        ctx.thenTeleport(0, STAND, Direction.SOUTH)
                .thenServer(0, level -> {
                    clear(ctx, level);
                    level.setDayTime(NIGHT);
                })
                .thenWaitUntil(() -> night(ctx), WAIT, "night on the player's game")
                // Looking a little below the tracer's way, so it crosses the sky above the crosshair.
                .then(2, () -> ctx.lookAt(from.add(5, -1.5, 0)))
                .then(10, () -> ClientEffects.play(tests("test_tracer"), from, east))
                .thenAssert(2, () -> EffectEngine.particles() > 0, "the tracer flies")
                .then(1, () -> shapes[0] = longOverTall(ctx))
                .thenScreenshot(0, "tracer-streaks")
                .then(20, () -> ClientEffects.play(tests("test_tracer_square"), from, east))
                .then(3, () -> shapes[1] = longOverTall(ctx))
                .then(0, () -> LOGGER.info("[CT] a tracer drawn out is {} times as long as tall, one not {}",
                        shapes[0], shapes[1]))
                .thenAssert(0, () -> shapes[0] > STREAK && shapes[1] < SQUARE_ENOUGH, "a tracer drawn out along "
                        + "its path is long and thin, and the same one not drawn out a dot; the log says how long")
                .thenServer(0, level -> {
                    level.setDayTime(DAY);
                    clear(ctx, level);
                });
    }

    @ClientTest(timeoutTicks = 900)
    public static void attached_goesAlongWithWhatEmitsIt(final ClientTestContext ctx) {
        final Vec3 from = Vec3.atCenterOf(ctx.abs(new BlockPos(-12, 6, 10)));
        final Vec3 west = new Vec3(-1, 0, 0);
        final long[] start = new long[1];
        // An emitter flying east two blocks a tick, as fast as a ship cruising through the air.
        final Supplier<Vec3> flying = () -> from.add(FLIES * (ctx.mc().level.getGameTime() - start[0]), 0, 0);
        final double[] spread = new double[3];
        ctx.thenTeleport(0, STAND, Direction.SOUTH)
                .thenServer(0, level -> clear(ctx, level))
                .then(2, () -> {
                    start[0] = ctx.mc().level.getGameTime();
                    ClientEffects.hold(TOWER_HOLDER, tests("test_attached"), flying, () -> west);
                })
                .then(FLIGHT, () -> spread[0] = EffectEngine.farthestFrom(flying.get()))
                .then(0, () -> ClientEffects.release(TOWER_HOLDER))
                .thenWaitUntil(() -> EffectEngine.particles() == 0, WAIT, "the attached jet to die away")
                .then(0, () -> {
                    start[0] = ctx.mc().level.getGameTime();
                    ClientEffects.hold(TOWER_HOLDER, tests("test_loose"), flying, () -> west);
                })
                .then(FLIGHT, () -> spread[1] = EffectEngine.farthestFrom(flying.get()))
                .then(0, () -> ClientEffects.release(TOWER_HOLDER))
                .thenWaitUntil(() -> EffectEngine.particles() == 0, WAIT, "the loose jet to die away")
                .then(0, () -> ClientEffects.holdReaching(TOWER_HOLDER, tests("test_attached"), () -> from,
                        () -> west, 1.0F, () -> REACH))
                .then(FLIGHT, () -> spread[2] = EffectEngine.farthestFrom(from))
                .then(0, () -> ClientEffects.release(TOWER_HOLDER))
                .then(0, () -> LOGGER.info("[CT] attached {} from its emitter, loose {}, reaching {} times {}",
                        spread[0], spread[1], REACH, spread[2]))
                .thenAssert(0, () -> spread[0] < NEAR, "an attached jet keeps to what emits it; the log says how")
                .thenAssert(0, () -> spread[1] > LEFT_BEHIND, "a loose one is left behind along the way it went")
                .thenAssert(0, () -> spread[2] > REACHED && spread[2] < REACH + 1,
                        "held reaching four times as far, it flies four times as far")
                .thenServer(0, level -> clear(ctx, level));
    }

    @ClientTest(timeoutTicks = 900)
    public static void bubbles_liveOnlyInWater(final ClientTestContext ctx) {
        ctx.thenTeleport(0, STAND, Direction.SOUTH)
                .thenServer(0, level -> {
                    clear(ctx, level);
                    // A pool sunk into the ground, the grass round it holding it in.
                    for (int x = -1; x <= 1; x++) {
                        for (int z = -1; z <= 1; z++) {
                            level.setBlockAndUpdate(ctx.abs(POOL.offset(x, 0, z)), Blocks.WATER.defaultBlockState());
                        }
                    }
                })
                .thenWaitUntil(() -> ctx.mc().level != null && !ctx.mc().level.getFluidState(ctx.abs(POOL))
                        .isEmpty(), WAIT, "the pool on the player's game")
                .then(0, () -> ClientEffects.hold(TOWER_HOLDER, rl("bubbles"), () -> Vec3.atCenterOf(ctx.abs(POOL))
                        .add(0, -0.3, 0), () -> new Vec3(0, 1, 0)))
                .thenWaitUntil(() -> EffectEngine.particles() > 5, WAIT, "bubbles to rise")
                .then(30, () -> ctx.lookAt(Vec3.atCenterOf(ctx.abs(POOL))))
                .thenScreenshot(4, "bubbles-in-water")
                .then(0, () -> ClientEffects.release(TOWER_HOLDER))
                .thenServer(0, level -> {
                    clear(ctx, level);
                    for (int x = -1; x <= 1; x++) {
                        for (int z = -1; z <= 1; z++) {
                            level.setBlockAndUpdate(ctx.abs(POOL.offset(x, 0, z)), Blocks.GRASS_BLOCK
                                    .defaultBlockState());
                        }
                    }
                });
    }

    @ClientTest(timeoutTicks = 900)
    public static void screen_flashesShakesAndBendsAtAShockwave(final ClientTestContext ctx) {
        ctx.thenTeleport(0, STAND, Direction.SOUTH)
                .thenServer(0, level -> {
                    clear(ctx, level);
                    level.setBlockAndUpdate(ctx.abs(TOWER.atY(2)), Blocks.IRON_BLOCK.defaultBlockState());
                })
                .then(10, () -> {
                    ctx.lookAt(Vec3.atCenterOf(ctx.abs(TOWER.atY(2))));
                    ClientEffects.playOnBlock(rl("scorch"), ctx.abs(TOWER.atY(2)));
                    ScreenEffects.fire(Vec3.atCenterOf(ctx.abs(TOWER.atY(3))), 0.3F, 0.6F, 1.0F, 1.5F);
                    ScreenEffects.vignette(rl("test"), 0xFF << 24 | 0x30FF60, 0.8F);
                })
                .thenAssert(2, ScreenEffects::active, "the screen's effects are on")
                .thenScreenshot(6, "screen-shockwave-vignette-scorch")
                .thenServer(0, level -> clear(ctx, level));
    }

    @ClientTest(timeoutTicks = 900)
    public static void editor_playsOnTheBlockTurnsAnEmitterOffAndSaves(final ClientTestContext ctx) {
        final Path root = temporary();
        ctx.afterTest(() -> {
            EffectFileWriter.writeInto(null);
            deleted(root);
        });
        ctx.thenTeleport(0, STAND, Direction.SOUTH)
                .thenServer(0, level -> {
                    clear(ctx, level);
                    for (int y = 2; y <= 4; y++) {
                        level.setBlockAndUpdate(ctx.abs(TOWER.atY(y)), Blocks.STONE_BRICKS.defaultBlockState());
                    }
                })
                .then(10, () -> {
                    EffectFileWriter.writeInto(root);
                    ctx.lookAt(Vec3.atCenterOf(ctx.abs(TOWER.atY(4))));
                    EffectTools.edit(ctx.mc(), ctx.mc().level, ctx.mc().player, rl("sparks"),
                            ctx.abs(TOWER.atY(4)));
                })
                .thenWaitUntil(() -> ctx.mc().screen instanceof EffectEditorScreen, WAIT, "the editor to open")
                .thenWaitUntil(() -> EffectEngine.particles() > 10, WAIT, "the effect to play on the block")
                .thenScreenshot(20, "effects-editor")
                .then(0, () -> ((EffectEditorScreen) ctx.mc().screen).enable(0, false))
                .thenAssert(2, () -> !((EffectEditorScreen) ctx.mc().screen).definition().emitters().getFirst()
                        .enabled(), "the sparks turned off")
                .thenAssert(0, () -> {
                    final Path saved = ((EffectEditorScreen) ctx.mc().screen).save();
                    return saved != null && saved.startsWith(root) && !read(saved).emitters().getFirst().enabled();
                }, "the file written, the sparks off in it")
                .then(0, () -> ctx.mc().setScreen(null))
                .thenServer(0, level -> clear(ctx, level));
    }

    @ClientTest(timeoutTicks = 900)
    public static void newEffect_startsFromSmokeAndOpensInTheEditor(final ClientTestContext ctx) {
        final Path root = temporary();
        ctx.afterTest(() -> {
            EffectFileWriter.writeInto(null);
            deleted(root);
        });
        ctx.thenTeleport(0, STAND, Direction.SOUTH)
                .thenServer(0, level -> {
                    clear(ctx, level);
                    for (int y = 2; y <= 4; y++) {
                        level.setBlockAndUpdate(ctx.abs(TOWER.atY(y)), Blocks.STONE_BRICKS.defaultBlockState());
                    }
                })
                .then(10, () -> {
                    EffectFileWriter.writeInto(root);
                    ctx.lookAt(Vec3.atCenterOf(ctx.abs(TOWER.atY(4))));
                    ctx.mc().setScreen(new NewEffectScreen(ctx.abs(TOWER.atY(4)), ResourceLocation
                            .fromNamespaceAndPath("jstests", "test_tower"), List.of()));
                })
                .then(4, () -> ((NewEffectScreen) ctx.mc().screen).startFrom(0))
                .thenWaitUntil(() -> EffectEngine.particles() > 10, WAIT, "the smoke to play as it starts")
                .thenScreenshot(20, "new-effect")
                .thenAssert(0, () -> ((NewEffectScreen) ctx.mc().screen).create(), "the file made")
                .thenAssert(2, () -> ctx.mc().screen instanceof EffectEditorScreen, "opened in the editor")
                .thenAssert(0, () -> Files.exists(root.resolve("assets/jstests/effects/test_tower_smoke.json")),
                        "under the block's mod")
                .then(0, () -> ctx.mc().setScreen(null))
                .thenServer(0, level -> clear(ctx, level));
    }

    /*
     * A shader mod's buffers gather what they are given and draw nothing as a single batch is ended, which is how the
     * effects draw: what is drawn late in the frame has buffers of its own then, and the game's otherwise.
     */
    @ClientTest
    public static void lateBuffers_standInOnlyForAnotherModsOwn(final ClientTestContext ctx) {
        final MultiBufferSource.BufferSource gathering = new MultiBufferSource.BufferSource(
                new ByteBufferBuilder(RenderType.TRANSIENT_BUFFER_SIZE), new Object2ObjectLinkedOpenHashMap<>()) {
            @Override
            public void endBatch(final RenderType kind) {
                // Draws nothing, as a shader mod's does.
            }
        };
        ctx.thenAssert(0, () -> {
            final MultiBufferSource.BufferSource plain = MultiBufferSource.immediate(new ByteBufferBuilder(
                    RenderType.TRANSIENT_BUFFER_SIZE));
            return WorldBuffers.atOnce(plain) == plain;
        }, "the game's own buffers are drawn into as they are");
        ctx.thenAssert(0, () -> WorldBuffers.atOnce(gathering) != gathering
                && WorldBuffers.atOnce(gathering).getClass() == MultiBufferSource.BufferSource.class,
                "a stand-in that draws no single batch is passed over for buffers that do");
    }

    /*
     * Run with -PwithIris and a deferred pack in the run's shaderpacks folder; without Iris, the test says only that no
     * pack draws.
     */
    @ClientTest(timeoutTicks = 2400)
    public static void effects_showUnderAShaderPack(final ClientTestContext ctx) {
        if (!TestShaderPacks.here()) {
            ctx.thenAssert(0, () -> !Instancing.shaderPack(), "without Iris no shader pack draws the world");
            return;
        }
        final Vec3 at = Vec3.atCenterOf(ctx.abs(new BlockPos(0, 7, 8)));
        final int[] bright = new int[2];
        ctx.afterTest(() -> {
            ClientEffects.release(TOWER_HOLDER);
            TestShaderPacks.draw(null);
        });
        ctx.thenTeleport(0, STAND, Direction.SOUTH)
                .thenServer(0, level -> {
                    clear(ctx, level);
                    level.setDayTime(NIGHT);
                })
                .thenWaitUntil(() -> night(ctx), WAIT, "night on the player's game")
                .then(0, () -> TestShaderPacks.draw(TestShaderPacks.DEFERRED))
                .thenWaitUntil(Instancing::shaderPack, TestShaderPacks.WAIT, "the pack to draw the world")
                .then(2, () -> ctx.lookAt(at.add(0, -1.5, 0)))
                .then(40, () -> bright[0] = brightInTheSky(ctx))
                .then(0, () -> ClientEffects.hold(TOWER_HOLDER, rl("rocket_plume"), () -> at, () -> new Vec3(0, 1, 0)))
                .thenWaitUntil(() -> EffectEngine.particles() > 60, WAIT, "the plume to fill out")
                .then(10, () -> bright[1] = brightInTheSky(ctx))
                .thenScreenshot(0, "effects-under-a-deferred-pack")
                .then(0, () -> LOGGER.info("[CT] {} bright pixels in the night sky under a pack, {} with a plume",
                        bright[0], bright[1]))
                .thenAssert(0, () -> bright[1] > bright[0] + PLUME, "a plume lights the night sky under a pack too; "
                        + "the log says how much of it")
                .then(0, () -> ClientEffects.release(TOWER_HOLDER))
                .then(0, () -> TestShaderPacks.draw(null))
                .thenWaitUntil(() -> !Instancing.shaderPack(), TestShaderPacks.WAIT, "the pack to be put away")
                .thenServer(0, level -> {
                    level.setDayTime(DAY);
                    clear(ctx, level);
                });
    }

    /* How many pixels of the band of night sky above the crosshair are bright. */
    private static int brightInTheSky(final ClientTestContext ctx) {
        final int width = ctx.mc().getWindow().getGuiScaledWidth();
        final int height = ctx.mc().getWindow().getGuiScaledHeight();
        int count = 0;
        try (NativeImage frame = ctx.capture(width / 4, height / 8, width / 2, height / 2 - height / 8 - CROSSHAIR)) {
            for (int y = 0; y < frame.getHeight(); y++) {
                for (int x = 0; x < frame.getWidth(); x++) {
                    if ((frame.getPixelRGBA(x, y) & 0xFF) > BRIGHT) {
                        count++;
                    }
                }
            }
        }
        return count;
    }

    /*
     * How many times wider than tall the bright pixels of the band of night sky above the crosshair lie: a tracer's,
     * the crosshair, the hotbar and the hand left out. None bright, none wide.
     */
    private static double longOverTall(final ClientTestContext ctx) {
        final int width = ctx.mc().getWindow().getGuiScaledWidth();
        final int height = ctx.mc().getWindow().getGuiScaledHeight();
        try (NativeImage frame = ctx.capture(width / 4, height / 8, width / 2, height / 2 - height / 8 - CROSSHAIR)) {
            int left = Integer.MAX_VALUE;
            int right = Integer.MIN_VALUE;
            int top = Integer.MAX_VALUE;
            int bottom = Integer.MIN_VALUE;
            for (int y = 0; y < frame.getHeight(); y++) {
                for (int x = 0; x < frame.getWidth(); x++) {
                    final int pixel = frame.getPixelRGBA(x, y);
                    if ((pixel & 0xFF) > BRIGHT && (pixel >> 8 & 0xFF) > BRIGHT && (pixel >> 16 & 0xFF) > BRIGHT) {
                        left = Math.min(left, x);
                        right = Math.max(right, x);
                        top = Math.min(top, y);
                        bottom = Math.max(bottom, y);
                    }
                }
            }
            return right < left ? 0 : (double) (right - left + 1) / (bottom - top + 1);
        }
    }

    private static ResourceLocation tests(final String path) {
        return ResourceLocation.fromNamespaceAndPath(JsTests.MODID, path);
    }

    private static ResourceLocation rl(final String path) {
        return ResourceLocation.fromNamespaceAndPath(JsCore.MODID, path);
    }

    private static boolean night(final ClientTestContext ctx) {
        return ctx.mc().level != null && ctx.mc().level.getDayTime() % 24_000L > 13_000L;
    }

    private static Path temporary() {
        try {
            return Files.createTempDirectory("jscore-effects");
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /* Deletes {@code root} and all it holds, as a test that wrote into it is done; what will not go is left. */
    private static void deleted(final Path root) {
        try (Stream<Path> all = Files.walk(root)) {
            all.sorted(Comparator.reverseOrder()).forEach(path -> path.toFile().delete());
        } catch (final IOException | UncheckedIOException e) {
            // Left for the system to clear, as anything in its temporary folder is.
        }
    }

    private static EffectDefinition read(final Path file) {
        try {
            return EffectDefinition.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseString(Files.readString(file)))
                    .getOrThrow();
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /* Everything the tests place, back to air. */
    private static void clear(final ClientTestContext ctx, final ServerLevel level) {
        for (int x = -3; x <= 4; x++) {
            for (int y = 2; y <= 6; y++) {
                for (int z = 1; z <= 7; z++) {
                    level.setBlockAndUpdate(ctx.abs(new BlockPos(x, y, z)), Blocks.AIR.defaultBlockState());
                }
            }
        }
    }
}
