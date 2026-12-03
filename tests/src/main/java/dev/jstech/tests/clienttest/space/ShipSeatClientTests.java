/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.space;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.jstech.core.client.mcp.PlaySeeing;
import dev.jstech.core.developer.mcp.McpCall;
import dev.jstech.core.developer.mcp.McpPermission;
import dev.jstech.core.developer.mcp.McpResult;
import dev.jstech.core.developer.mcp.McpSide;
import dev.jstech.core.developer.mcp.McpTool;
import dev.jstech.core.developer.mcp.McpTools;
import dev.jstech.core.developer.mcp.PairedClients;
import dev.jstech.core.client.moving.ClientMovingStructures;
import dev.jstech.core.client.moving.ClientStructure;
import dev.jstech.core.client.moving.StructureAim;
import dev.jstech.core.moving.MovingStructure;
import dev.jstech.core.moving.MovingStructures;
import dev.jstech.core.moving.StructureSeatEntity;
import dev.jstech.core.multiblock.plan.PlanSpot;
import dev.jstech.core.multiblock.plan.PlannedBuild;
import dev.jstech.core.multiblock.shape.CellSpace;
import dev.jstech.core.multiblock.shape.FormedPieceUses;
import dev.jstech.core.multiblock.shape.FormedPlace;
import dev.jstech.space.ship.ShipDesign;
import dev.jstech.space.ship.ShipKitBlocks;
import dev.jstech.space.ship.SmallShipParts;
import dev.jstech.space.shipyard.ShipyardTerminalBlockEntity;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.space.TestShipyards;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.KeyMapping;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * A small ship's pilot seat, on a player's game: aimed at from outside, through its canopy, using it sits no one;
 * from inside the cockpit it is sat in, aimed at by its half over the aisle beside its block, where the aim goes on
 * through to the deck, and by its back, which stands in the block over it; and its pilot getting up stands inside the
 * ship, never out of the hull.
 */
public final class ShipSeatClientTests {

    /* The dock dug into the land where the test stands, as the shipyard's client test builds it. */
    private static final BlockPos CORNER = new BlockPos(-11, -1, 6);
    private static final int X0 = -13;
    private static final int X1 = 13;
    private static final int Z0 = 4;
    private static final int Z1 = 34;
    private static final int Y_BOTTOM = -2;
    private static final int Y_GRASS = 1;
    private static final int Y_TOP = 16;
    private static final int ARRIVE = 600;
    private static final int SETTLE = 20;
    private static final double EYE = 1.62;
    private static final String COCKPIT = "small_orbiter_cockpit";
    /* How far past the seat's box, as an agent is told it to a hundredth, the point aimed at may lie. */
    private static final double BOX_SLACK = 0.05;
    /*
     * Where the player looks from, in the cockpit's model: over the canopy, outside; and standing behind the seat; and
     * at what: the seat's back. The ship's inside the pilot gets up in, from the cockpit's console to the end of the
     * airlock behind it: across, up and along it, in the cockpit's model, within the hull, over the floor and under
     * the roof.
     */
    private static final Vec3 OVER_THE_CANOPY = new Vec3(0.3, 3.6, 3.6);
    private static final Vec3 BEHIND_THE_SEAT = new Vec3(0.5, 0.95 + EYE, 4.85);
    private static final Vec3 SEAT_BACK = new Vec3(-0.1, 1.9, 4.4);
    /* The seat's half over the aisle, drawn beside the block it works by, over no block. */
    private static final Vec3 OVER_THE_AISLE = new Vec3(0.25, 1.4, 4.2);
    /* Away from the seat, towards the back of the cockpit, where an agent's look starts. */
    private static final Vec3 LOOK_AWAY = new Vec3(0.5, 2.2, 7.5);
    private static final double ROOM_X = 1.6;
    private static final double FLOOR = 0.3;
    private static final double ROOF = 2.9;
    private static final double ROOM_Z0 = 2.6;
    private static final double ROOM_Z1 = 8.0;

    private ShipSeatClientTests() {
    }

    @ClientTest(timeoutTicks = 3000)
    public static void seat_isSatInFromTheCockpitNotThroughItsCanopyAndGotUpFromIntoIt(final ClientTestContext ctx) {
        final BlockPos[] terminal = new BlockPos[1];
        final PlannedBuild[] plan = new PlannedBuild[1];
        final MovingStructure[] ship = new MovingStructure[1];
        final ServerLevel[] built = new ServerLevel[1];
        final BlockPos[] seat = new BlockPos[1];
        final KeyMapping crouch = ctx.mc().options.keyShift;
        final ShipDesign design = new ShipDesign("JS-07", List.of(part("orbiter_cockpit"), part("airlock"),
                part("reactor_flush")), List.of(part("twin_bells"), part("blended_delta"), part("wheels")));
        ctx.afterTest(() -> {
            crouch.setDown(false);
            ctx.server().execute(() -> {
                ctx.serverPlayer().stopRiding();
                ctx.serverPlayer().getAbilities().flying = false;
                ctx.serverPlayer().setGameMode(GameType.CREATIVE);
                if (ship[0] != null) {
                    MovingStructures.takeAway(ship[0]);
                }
                if (built[0] != null) {
                    clear(ctx, built[0]);
                }
            });
        });
        ctx.thenServer(0, level -> {
            built[0] = level;
            clear(ctx, level);
            terminal[0] = TestShipyards.build(level, ctx.abs(CORNER));
        }).thenWaitUntilServer(level -> level.getBlockEntity(terminal[0]) instanceof ShipyardTerminalBlockEntity dock
                && dock.formed(), ARRIVE, "the dock to form", level -> "not formed")
                .thenServer(0, level -> {
                    final ShipyardTerminalBlockEntity dock = (ShipyardTerminalBlockEntity) level
                            .getBlockEntity(terminal[0]);
                    dock.design(design);
                    ctx.assertTrue(dock.confirm(), "the ship is sent to the dock");
                    plan[0] = dock.build().orElseThrow();
                    for (final PlanSpot spot : plan[0].plan().spots()) {
                        level.setBlockAndUpdate(plan[0].where(spot), BuiltInRegistries.BLOCK.get(spot.block())
                                .defaultBlockState());
                    }
                })
                .thenServer(SETTLE, level -> ship[0] = ((ShipyardTerminalBlockEntity) level.getBlockEntity(
                        terminal[0])).release(null).orElseThrow())
                .thenWaitUntilServer(level -> ship[0].ready(), ARRIVE, "its blocks to come into the structure",
                        level -> "arriving")
                .thenWaitUntil(() -> drawn(ship[0]), ARRIVE, "the ship to be drawn on the player's game")
                .thenServer(0, level -> seat[0] = BlockPos.containing(MovingStructures.toYard(ship[0],
                        Vec3.atCenterOf(plan[0].where(plan[0].plan().spots().stream().filter(each -> each.block()
                                .equals(ShipKitBlocks.PILOT_SEAT.getId())).findFirst().orElseThrow())))));
        // Over the canopy, outside, the seat in the crosshair as if seen through the glass: using it sits no one.
        look(ctx, plan, OVER_THE_CANOPY, SEAT_BACK);
        ctx.then(SETTLE, () -> ctx.mc().gameMode.useItemOn(ctx.player(), InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(seat[0]), Direction.UP, seat[0], false)))
                .thenServer(SETTLE, level -> ctx.assertTrue(!ctx.serverPlayer().isPassenger(), "used through its"
                        + " canopy from outside, the seat sits no one: " + ctx.serverPlayer().getVehicle()));
        // Standing behind it in the cockpit, aiming at it: using it sits the player.
        look(ctx, plan, BEHIND_THE_SEAT, SEAT_BACK);
        // Its back stands up into the block over the seat: aimed at there, it is the seat that is used.
        ctx.then(SETTLE, () -> {
            ctx.assertTrue(ctx.mc().hitResult instanceof BlockHitResult hit && (hit.getBlockPos().equals(seat[0])
                    || FormedPieceUses.worksBy(ctx.mc().level, hit.getBlockPos(),
                    StructureAim.onBlock(hit).getLocation()).filter(seat[0]::equals).isPresent()),
                    "from the cockpit, the player aims at the seat: "
                    + ctx.mc().hitResult);
            // What an agent is told of it: the cockpit's seat by name, the box round it, and the ship it is aboard.
            final JsonObject looked = PlaySeeing.lookedAtBlock(ctx.mc(), ctx.player()).orElseThrow();
            final JsonObject piece = looked.getAsJsonObject("piece");
            ctx.assertTrue(piece != null && "seat".equals(piece.get("name").getAsString()) && piece.get("model")
                    .getAsString().endsWith(COCKPIT) && looked.has("aboard") && looked.getAsJsonObject("aboard")
                    .get("structure").getAsString().equals(ship[0].id().value().toString()), "the agent is told it "
                    + "aims at "
                    + "the cockpit's seat aboard the ship: " + looked);
            final JsonObject box = piece.getAsJsonObject("box");
            final Vec3 from = new Vec3(box.getAsJsonObject("from").get("x").getAsDouble(), box.getAsJsonObject("from")
                    .get("y").getAsDouble(), box.getAsJsonObject("from").get("z").getAsDouble());
            final Vec3 to = new Vec3(box.getAsJsonObject("to").get("x").getAsDouble(), box.getAsJsonObject("to")
                    .get("y").getAsDouble(), box.getAsJsonObject("to").get("z").getAsDouble());
            final JsonObject at = looked.getAsJsonObject("at");
            ctx.assertTrue(new AABB(from, to).inflate(BOX_SLACK).contains(new Vec3(at.get("x").getAsDouble(),
                    at.get("y").getAsDouble(), at.get("z").getAsDouble())), "the seat's box in the world holds the "
                    + "point aimed at in the world: " + looked);
            ctx.mc().gameMode.useItemOn(ctx.player(), InteractionHand.MAIN_HAND, (BlockHitResult) ctx.mc().hitResult);
        }).thenWaitUntil(() -> ctx.player().getVehicle() instanceof StructureSeatEntity, ARRIVE,
                "from the cockpit, the player to sit in the seat")
                // Getting up, crouching: they stand in the cockpit, on its deck, under its roof.
                .then(SETTLE, () -> crouch.setDown(true))
                .thenWaitUntil(() -> !(ctx.player().getVehicle() instanceof StructureSeatEntity), ARRIVE,
                        "the pilot to get up")
                .then(SETTLE, () -> crouch.setDown(false))
                .thenServer(SETTLE, level -> {
                    final Vec3 at = inModel(plan[0], ship[0], ctx.serverPlayer().position());
                    ctx.assertTrue(Math.abs(at.x) < ROOM_X && at.y > FLOOR && at.y < ROOF && at.z > ROOM_Z0
                            && at.z < ROOM_Z1, "got up, the pilot stands inside the ship, in the cockpit's model at "
                            + at);
                });
        // Behind it again, aiming at its half over the aisle: the aim goes on through to the deck, and it is the seat
        // drawn there that is used.
        look(ctx, plan, BEHIND_THE_SEAT, OVER_THE_AISLE);
        ctx.then(SETTLE, () -> {
            ctx.assertTrue(ctx.mc().hitResult instanceof BlockHitResult, "aiming at the seat's half over the aisle,"
                    + " the player aims at a block: " + ctx.mc().hitResult);
            ctx.mc().gameMode.useItemOn(ctx.player(), InteractionHand.MAIN_HAND, (BlockHitResult) ctx.mc().hitResult);
        }).thenWaitUntil(() -> ctx.player().getVehicle() instanceof StructureSeatEntity, ARRIVE,
                "aimed at the seat's half over the aisle, the player to sit in it")
                .then(SETTLE, () -> crouch.setDown(true))
                .thenWaitUntil(() -> !(ctx.player().getVehicle() instanceof StructureSeatEntity), ARRIVE,
                        "the pilot to get up again")
                .then(SETTLE, () -> crouch.setDown(false));
        // An agent sits in it by the piece's name alone: looking away from it, it looks at the seat, then uses it.
        look(ctx, plan, BEHIND_THE_SEAT, LOOK_AWAY);
        final CompletableFuture<?>[] called = new CompletableFuture<?>[1];
        ctx.then(SETTLE, () -> called[0] = agent("player_look_at", "{\"piece\":\"seat\"}"))
                .thenWaitUntil(() -> called[0].isDone(), ARRIVE, "the agent's look to end")
                .then(0, () -> {
                    final McpResult looked = (McpResult) called[0].join();
                    ctx.assertTrue(!looked.error() && looked.structured().get("within_reach").getAsBoolean(),
                            "the agent looks at the seat by its name: " + looked.content());
                    called[0] = agent("player_use", "{}");
                })
                .thenWaitUntil(() -> called[0].isDone(), ARRIVE, "the agent's use to end")
                .thenWaitUntil(() -> ctx.player().getVehicle() instanceof StructureSeatEntity, ARRIVE,
                        "looked at by its name and used, the seat to sit the player");
    }

    /* Calls the MCP tool {@code name} of the player's game with {@code args}, in the game, as a client let act. */
    private static CompletableFuture<McpResult> agent(final String name, final String args) {
        final McpTool tool = McpTools.find(McpSide.GAME, name).orElseThrow().tool();
        final PairedClients.PairedClient client = new PairedClients().pair("test", "1", McpPermission.ACT, null, 0);
        return tool.handler().run(new McpCall(client, tool, JsonParser.parseString(args).getAsJsonObject()));
    }

    /* The player, flying, their eyes at {@code eye} of the cockpit's model, looking at {@code target} of it. */
    private static void look(final ClientTestContext ctx, final PlannedBuild[] plan, final Vec3 eye,
                             final Vec3 target) {
        ctx.thenServer(0, level -> {
            final Vec3 from = inWorld(plan[0], eye);
            final Vec3 along = inWorld(plan[0], target).subtract(from);
            ctx.serverPlayer().setGameMode(GameType.CREATIVE);
            ctx.serverPlayer().getAbilities().flying = true;
            ctx.serverPlayer().onUpdateAbilities();
            ctx.serverPlayer().teleportTo(level, from.x, from.y - EYE, from.z,
                    (float) Math.toDegrees(Math.atan2(-along.x, along.z)),
                    (float) Math.toDegrees(-Math.atan2(along.y, along.horizontalDistance())));
        });
    }

    /* Where the point {@code at} of the cockpit's model is in the world, as the ship stood let go. */
    private static Vec3 inWorld(final PlannedBuild plan, final Vec3 at) {
        final PlanSpot spot = cockpitSpot(plan);
        final FormedPlace place = spot.place().orElseThrow();
        final double[] turned = new double[3];
        CellSpace.toWorld(new double[] {at.x - place.x(), at.y - place.y(), at.z - place.z()}, place.turn(), turned);
        final BlockPos block = plan.where(spot);
        return new Vec3(block.getX() + turned[0], block.getY() + turned[1], block.getZ() + turned[2]);
    }

    /* Where {@code world} is in the cockpit's model, aboard {@code ship} as it stands now. */
    private static Vec3 inModel(final PlannedBuild plan, final MovingStructure ship, final Vec3 world) {
        final PlanSpot spot = cockpitSpot(plan);
        final FormedPlace place = spot.place().orElseThrow();
        final BlockPos block = BlockPos.containing(MovingStructures.toYard(ship, Vec3.atCenterOf(plan.where(spot))));
        final Vec3 yard = MovingStructures.toYard(ship, world);
        final double[] own = new double[3];
        CellSpace.toModel(new double[] {yard.x - block.getX(), yard.y - block.getY(), yard.z - block.getZ()},
                place.turn(), own);
        return new Vec3(own[0] + place.x(), own[1] + place.y(), own[2] + place.z());
    }

    /* A block of the plan standing for a block of the cockpit's model. */
    private static PlanSpot cockpitSpot(final PlannedBuild plan) {
        return plan.plan().spots().stream().filter(spot -> spot.place().isPresent() && spot.place().get().model()
                .getPath().endsWith("/" + COCKPIT)).findFirst().orElseThrow();
    }

    /* Whether the ship has reached the player's game and been built there. */
    private static boolean drawn(final MovingStructure ship) {
        final ClientStructure seen = ship == null ? null : ClientMovingStructures.byPlot(ship.plot());
        return seen != null && seen.ready() && seen.meshes().built() > 0 && !seen.meshes().waiting();
    }

    private static ResourceLocation part(final String path) {
        return SmallShipParts.id("small_" + path);
    }

    private static void clear(final ClientTestContext ctx, final ServerLevel level) {
        for (int x = X0; x <= X1; x++) {
            for (int z = Z0; z <= Z1; z++) {
                for (int y = Y_BOTTOM; y <= Y_TOP; y++) {
                    final Block block = y == Y_BOTTOM ? Blocks.BEDROCK : y < Y_GRASS ? Blocks.DIRT
                            : y == Y_GRASS ? Blocks.GRASS_BLOCK : Blocks.AIR;
                    level.setBlock(ctx.abs(new BlockPos(x, y, z)), block.defaultBlockState(), Block.UPDATE_CLIENTS);
                }
            }
        }
    }
}
