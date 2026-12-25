/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.space;

import dev.jstech.space.ship.ShipDesign;
import dev.jstech.space.ship.SmallShipFinishes;
import dev.jstech.space.ship.SmallShipParts;
import dev.jstech.testkit.client.ClientTestHelper;
import dev.jstech.tests.TestShips;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/**
 * The starship parts' interiors on a player's game, each in its maker's style: the Orbiter's airlock in Meridian
 * Orbital's padded white panels, its outer door's leaf shut in the doorway and the world outside hidden; the Hauler's
 * reactor room in Ironside Yards' bare metal; the Courier's docking module in Kosmozavod's turquoise. And a doorway's
 * frame holding still as the eye moves, no face of the wall lying in its plane to fight it.
 */
public final class ShipInteriorsClientTests {

    private static final BlockPos STAND = new BlockPos(0, 2, 0);
    /* The hull's floor over the stand's, in blocks. */
    private static final double HULL = 2;
    /*
     * Where the player's eyes are and what they look at, inside each ship, from the stand's north-west corner. The
     * two ships' panels are compared on the wall across the ship ahead, beside its doorway, clear of the lockers and
     * the lamps, so the same light falls on both.
     */
    private static final Vec3 AIRLOCK_EYES = new Vec3(0, HULL + 1.65, 6.5);
    private static final Vec3 AIRLOCK_WALL = new Vec3(-1.53, HULL + 1.2, 5.65);
    private static final Vec3 OUTER_DOOR = new Vec3(-1.9, HULL + 1.65, 7.15);
    /* Where the Orbiter's pilot sits, on the raised flight deck, and what is ahead through the windscreen. */
    private static final Vec3 PILOT_EYES = new Vec3(0, HULL + 2.1, 4.2);
    private static final Vec3 AHEAD = new Vec3(0, HULL + 2.0, -2);
    /* In the aisle of the Hauler's reactor room, beside its fusion drum, and the bare wall over its doorway. */
    private static final Vec3 AISLE_EYES = new Vec3(-1.0, HULL + 1.65, 10.8);
    private static final Vec3 REACTOR_WALL = new Vec3(-0.45, HULL + 2.45, 8.05);
    private static final Vec3 DOCKING_EYES = new Vec3(0, HULL + 1.65, 6.5);
    private static final Vec3 DOCKING_WALL = new Vec3(1.84, HULL + 2.3, 6.5);
    /*
     * Every section's ceiling has a light: the caged lamp over the light panels of the Hauler's reactor room, and the
     * Courier's docking module's domes beside its hatch.
     */
    private static final Vec3 HAULER_LAMP = new Vec3(0, HULL + 2.75, 9.5);
    private static final Vec3 DOCKING_DOME = new Vec3(1.5, HULL + 2.8, 7.5);
    /* The red wall outside the airlock's door, west of the ship. */
    private static final int WALL_X = -6;
    private static final int PATCH = 1;
    private static final int APART = 30;
    private static final int TINT = 30;
    /* How far green and blue outshine red on Kosmozavod's panels, which the cabin's sloping wall takes dimly. */
    private static final int TURQUOISE = 20;
    private static final int ARRIVE = 600;
    private static final int SETTLE = 10;
    /* How little the patch round the crosshair may change, all three channels together, for the view to be settled. */
    private static final int STEADY = 3;
    private static final int CHANNEL = 0xFF;
    /*
     * Inside the Orbiter's airlock, beside its doorway into the cockpit, and the face of the doorway's frame toward
     * the doorway, where the bulkhead's wall once lay in the frame's plane and fought it as the eye moved.
     */
    private static final Vec3 FRAME_EYES = new Vec3(0.45, HULL + 1.65, 5.45);
    private static final Vec3 FRAME = new Vec3(-0.55, HULL + 1.4, 5.0);
    private static final int STEPS = 8;
    private static final double STEP = 0.002;
    /* The patch on the frame's face, in pixels either way of the middle, inside the strip the wall shared. */
    private static final int FRAME_WIDE = 4;
    private static final int FRAME_TALL = 10;
    /* How far apart two colours are, all three channels together, to count as a pixel that changed. */
    private static final int CHANGED = 60;
    /* At most this much of the patch changes from one look to the next. */
    private static final double FLIPPED = 0.1;

    private ShipInteriorsClientTests() {
    }

    @ClientTest(timeoutTicks = 1500)
    public static void interiors_areEachInTheirMakersStyle(final ClientTestContext ctx) {
        final int[][] seen = new int[4][];
        ctx.afterTest(() -> ctx.server().execute(() -> {
            ctx.serverLevel().removeBlock(ctx.abs(STAND), false);
            for (final BlockPos pos : wall(ctx)) {
                ctx.serverLevel().removeBlock(pos, false);
            }
            ctx.serverPlayer().setGameMode(GameType.CREATIVE);
        }));
        ctx.thenServer(0, level -> {
            level.setBlockAndUpdate(ctx.abs(STAND), TestShips.DISPLAY.get().defaultBlockState());
            for (final BlockPos pos : wall(ctx)) {
                level.setBlockAndUpdate(pos, Blocks.RED_WOOL.defaultBlockState());
            }
            ctx.serverPlayer().setGameMode(GameType.SPECTATOR);
        });
        show(ctx, ship("ORBITER", List.of("orbiter_cockpit", "airlock", "bay", "reactor_flush"),
                List.of("twin_bells", "side_intakes", "blended_delta", "twin_canted_fins", "blisters", "wheels")));
        stand(ctx, AIRLOCK_EYES);
        ctx.then(2, () -> ctx.lookAt(corner(ctx).add(AIRLOCK_WALL)))
                .thenWaitUntil(steady(ctx), ARRIVE, "the light aboard to settle")
                .then(0, () -> seen[0] = mean(ctx))
                .thenScreenshot(0, "ship-interior-meridian")
                .then(2, () -> ctx.lookAt(corner(ctx).add(OUTER_DOOR)))
                .thenWaitUntil(steady(ctx), ARRIVE, "the light aboard to settle")
                .then(0, () -> seen[1] = mean(ctx))
                .thenScreenshot(0, "ship-interior-outer-door");
        stand(ctx, PILOT_EYES);
        ctx.then(2, () -> ctx.lookAt(corner(ctx).add(AHEAD)))
                .thenScreenshot(SETTLE, "ship-interior-cockpit");
        show(ctx, ship("HAULER", List.of("cab_cockpit", "airlock", "reactor_fins", "ramp"),
                List.of("magnetic_nozzle", "nacelle_intake", "stub_wings", "quads", "legs")));
        stand(ctx, AISLE_EYES);
        ctx.then(2, () -> ctx.lookAt(corner(ctx).add(REACTOR_WALL)))
                .thenWaitUntil(steady(ctx), ARRIVE, "the light aboard to settle")
                .then(0, () -> seen[2] = mean(ctx))
                .thenScreenshot(0, "ship-interior-ironside")
                .then(2, () -> ctx.lookAt(corner(ctx).add(HAULER_LAMP)))
                .thenScreenshot(SETTLE, "ship-interior-ironside-lamp");
        show(ctx, ship("COURIER", List.of("greenhouse_cockpit", "docking", "side_door", "reactor_fins"),
                List.of("cluster", "side_intakes", "swept_wings", "single_fin", "quads", "wheels")));
        stand(ctx, DOCKING_EYES);
        ctx.then(2, () -> ctx.lookAt(corner(ctx).add(DOCKING_WALL)))
                .thenWaitUntil(steady(ctx), ARRIVE, "the light aboard to settle")
                .then(0, () -> seen[3] = mean(ctx))
                .thenScreenshot(0, "ship-interior-kosmozavod")
                .then(2, () -> ctx.lookAt(corner(ctx).add(DOCKING_DOME)))
                .thenScreenshot(SETTLE, "ship-interior-docking-domes")
                .then(0, () -> {
                    final int[] meridian = seen[0];
                    final int[] door = seen[1];
                    final int[] ironside = seen[2];
                    final int[] kosmozavod = seen[3];
                    ctx.assertTrue(meridian[0] - ironside[0] > APART && meridian[1] - ironside[1] > APART
                            && meridian[2] - ironside[2] > APART, "Meridian's white panels are lighter than "
                            + "Ironside's bare metal: " + str(meridian) + " against " + str(ironside));
                    ctx.assertTrue(kosmozavod[1] - kosmozavod[0] > TURQUOISE
                                    && kosmozavod[2] - kosmozavod[0] > TURQUOISE,
                            "Kosmozavod's panels are turquoise: " + str(kosmozavod));
                    ctx.assertTrue(door[0] - door[1] < TINT && door[0] - door[2] < TINT,
                            "the outer door's leaf hides the red wall outside: " + str(door));
                });
    }

    @ClientTest(timeoutTicks = 1500)
    public static void doorFrame_holdsStillAsTheEyeMoves(final ClientTestContext ctx) {
        final List<int[]> seen = new ArrayList<>();
        ctx.afterTest(() -> ctx.server().execute(() -> {
            ctx.serverLevel().removeBlock(ctx.abs(STAND), false);
            ctx.serverPlayer().setGameMode(GameType.CREATIVE);
        }));
        ctx.thenServer(0, level -> {
            level.setBlockAndUpdate(ctx.abs(STAND), TestShips.DISPLAY.get().defaultBlockState());
            ctx.serverPlayer().setGameMode(GameType.SPECTATOR);
        });
        show(ctx, ship("ORBITER", List.of("orbiter_cockpit", "airlock", "bay", "reactor_flush"), List.of()));
        // A hair at a time toward the doorway, the eye kept on the frame's side where the wall met it.
        for (int step = 0; step < STEPS; step++) {
            final Vec3 eyes = FRAME_EYES.add(0, 0, -step * STEP);
            stand(ctx, eyes);
            ctx.thenWaitUntil(() -> ctx.player().getEyePosition().distanceTo(corner(ctx).add(eyes)) < STEP / 4,
                            ARRIVE, "the player's eyes to move a hair")
                    .then(2, () -> ctx.lookAt(corner(ctx).add(FRAME)))
                    .then(SETTLE, () -> seen.add(patch(ctx)));
        }
        ctx.thenScreenshot(0, "ship-interior-door-frame").then(0, () -> {
            double worst = 0;
            for (int k = 1; k < seen.size(); k++) {
                worst = Math.max(worst, flipped(seen.get(k - 1), seen.get(k)));
            }
            ctx.assertTrue(worst < FLIPPED, "the doorway's frame holds still as the eye moves a hair, no face of the "
                    + "wall fighting it: at worst " + Math.round(worst * 100) + "% of its pixels changed");
        });
    }

    /* Has the stand show {@code design}, in the orbiter's finish, and waits until the player's game has it. */
    private static void show(final ClientTestContext ctx, final ShipDesign design) {
        ctx.thenServer(0, level -> ((TestShips.DisplayEntity) level.getBlockEntity(ctx.abs(STAND)))
                        .show(design, SmallShipFinishes.DEFAULT))
                .thenWaitUntil(() -> ctx.mc().level.getBlockEntity(ctx.abs(STAND))
                        instanceof TestShips.DisplayEntity stand && stand.design().equals(design), ARRIVE,
                        "the stand's " + design.name() + " to reach the player's game");
    }

    /* Floats the player, a spectator, with their eyes at {@code eyes} from the stand's corner. */
    private static void stand(final ClientTestContext ctx, final Vec3 eyes) {
        ctx.thenServer(0, level -> {
            final Vec3 at = corner(ctx).add(eyes);
            ctx.serverPlayer().teleportTo(level, at.x, at.y - ctx.serverPlayer().getEyeHeight(), at.z, 0, 0);
        }).thenWaitUntil(() -> ctx.player().getEyePosition().distanceTo(corner(ctx).add(eyes)) < 0.1, ARRIVE,
                "the player to float inside the ship");
    }

    private static ShipDesign ship(final String name, final List<String> spine, final List<String> hung) {
        return new ShipDesign(name, spine.stream().map(ShipInteriorsClientTests::part).toList(),
                hung.stream().map(ShipInteriorsClientTests::part).toList());
    }

    private static ResourceLocation part(final String path) {
        return SmallShipParts.id("small_" + path);
    }

    /* The red wall west of the airlock: four blocks high and long, beside its door. */
    private static List<BlockPos> wall(final ClientTestContext ctx) {
        final BlockPos base = BlockPos.containing(corner(ctx)).offset(WALL_X, 0, 0);
        return BlockPos.betweenClosedStream(base.offset(0, 0, 5), base.offset(0, 6, 9)).map(BlockPos::immutable)
                .toList();
    }

    /* The stand's north-west corner, where the ship's nose meets its centre line at the stand's floor. */
    private static Vec3 corner(final ClientTestContext ctx) {
        return Vec3.atLowerCornerOf(ctx.abs(STAND));
    }

    /*
     * Whether what the camera sees has settled, asked once a tick: the patch round the crosshair the same as SETTLE
     * ticks before, the light of the ship's panels spread through its blocks and its meshes built in it, however long
     * the light takes on this machine.
     */
    private static BooleanSupplier steady(final ClientTestContext ctx) {
        final int[][] before = new int[1][];
        final int[] asked = new int[1];
        return () -> {
            if (++asked[0] % SETTLE != 0) {
                return false;
            }
            final int[] now = mean(ctx);
            final boolean same = before[0] != null && Math.abs(now[0] - before[0][0])
                    + Math.abs(now[1] - before[0][1]) + Math.abs(now[2] - before[0][2]) < STEADY;
            before[0] = now;
            return same;
        };
    }

    /* The mean colour, red, green and blue, of a patch at the middle of the screen, round the crosshair. */
    private static int[] mean(final ClientTestContext ctx) {
        final int x = ctx.mc().getWindow().getGuiScaledWidth() / 2;
        final int y = ctx.mc().getWindow().getGuiScaledHeight() / 2;
        final long[] sum = new long[3];
        int count = 0;
        try (ClientTestHelper.FrameSampler frame = ctx.sampleFrame()) {
            for (int dx = -PATCH * 3; dx <= PATCH * 3; dx++) {
                for (int dy = -PATCH * 3; dy <= PATCH * 3; dy++) {
                    if (Math.abs(dx) <= PATCH && Math.abs(dy) <= PATCH) {
                        continue;
                    }
                    final int argb = frame.pixel(x + dx, y + dy);
                    sum[0] += argb >> 16 & CHANNEL;
                    sum[1] += argb >> 8 & CHANNEL;
                    sum[2] += argb & CHANNEL;
                    count++;
                }
            }
        }
        return new int[] {(int) (sum[0] / count), (int) (sum[1] / count), (int) (sum[2] / count)};
    }

    private static String str(final int[] colour) {
        return "(" + colour[0] + ", " + colour[1] + ", " + colour[2] + ")";
    }

    /* The pixels of a patch at the middle of the screen, row by row. */
    private static int[] patch(final ClientTestContext ctx) {
        final int x = ctx.mc().getWindow().getGuiScaledWidth() / 2;
        final int y = ctx.mc().getWindow().getGuiScaledHeight() / 2;
        final int[] out = new int[(2 * FRAME_WIDE + 1) * (2 * FRAME_TALL + 1)];
        int at = 0;
        try (ClientTestHelper.FrameSampler frame = ctx.sampleFrame()) {
            for (int dy = -FRAME_TALL; dy <= FRAME_TALL; dy++) {
                for (int dx = -FRAME_WIDE; dx <= FRAME_WIDE; dx++) {
                    out[at++] = frame.pixel(x + dx, y + dy);
                }
            }
        }
        return out;
    }

    /* How much of a patch changed colour from one look to the next, from nought to one. */
    private static double flipped(final int[] before, final int[] after) {
        int changed = 0;
        for (int i = 0; i < before.length; i++) {
            final int a = before[i];
            final int b = after[i];
            final int apart = Math.abs((a >> 16 & CHANNEL) - (b >> 16 & CHANNEL))
                    + Math.abs((a >> 8 & CHANNEL) - (b >> 8 & CHANNEL)) + Math.abs((a & CHANNEL) - (b & CHANNEL));
            if (apart > CHANGED) {
                changed++;
            }
        }
        return changed / (double) before.length;
    }
}
