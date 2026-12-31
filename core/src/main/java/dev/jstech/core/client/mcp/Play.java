/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.mcp;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import dev.jstech.core.developer.mcp.McpCall;
import dev.jstech.core.developer.mcp.McpResult;
import dev.jstech.core.developer.mcp.PlayerText;
import dev.jstech.core.developer.mcp.WorldTools;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** What the tools that play as the player share: the game's own thread, a place given, looking at a point, an item. */
final class Play {

    static final String PLACE = "place";
    /** The point of a block a tool looks at, in sixteenths of it, and how far each of its numbers goes. */
    static final String AT = "at";
    static final int SIXTEENTHS = 16;

    private Play() {
    }

    /** {@code read} of the player, on the game's own thread; refused with no world open. */
    static CompletableFuture<McpResult> withPlayer(final Function<LocalPlayer, McpResult> read) {
        final Minecraft game = Minecraft.getInstance();
        return game.submit(() -> game.player == null ? McpResult.failed(McpTexts.NO_WORLD.text())
                : read.apply(game.player));
    }

    /** The place the call names as {@code {x, y, z}} under {@code name}, or none. */
    static Optional<BlockPos> place(final McpCall call, final String name) {
        return call.object(name).flatMap(WorldTools::placeOf);
    }

    /** Turns the player to look at {@code point}, as the mouse turns them. */
    static void lookAt(final LocalPlayer player, final Vec3 point) {
        final Vec3 eye = player.getEyePosition();
        final double dx = point.x - eye.x;
        final double dy = point.y - eye.y;
        final double dz = point.z - eye.z;
        final float yaw = (float) Math.toDegrees(Math.atan2(-dx, dz));
        final float pitch = (float) -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
        player.setYRot(yaw);
        player.setXRot(pitch);
        player.setYHeadRot(yaw);
        player.yRotO = yaw;
        player.xRotO = pitch;
    }

    /**
     * The point of the block at {@code pos} the call asks to look at: its {@link #AT} point, in sixteenths of the
     * block and as fine as a model's coordinates go; else the middle of its shape, on {@code face} when one is named.
     * With a face named, the point may leave out the face's own axis, which is then where the shape ends on that side.
     * None when the point asked is no point of the block: an axis left out, one that is no number, or one outside the
     * block. Read as whole numbers only, a point such as a riser's 3.575 was dropped without a word and the look went
     * to the block's middle instead.
     */
    static Optional<Vec3> pointOf(final McpCall call, final BlockPos pos, final Optional<Direction> face) {
        final Optional<JsonObject> at = call.object(AT);
        final Vec3 corner = Vec3.atLowerCornerOf(pos);
        if (at.isEmpty()) {
            return Optional.of(corner.add(face.map(side -> ShapeAim.on(ShapeAim.boxes(pos), side))
                    .orElseGet(() -> ShapeAim.middle(ShapeAim.boxes(pos)))));
        }
        Vec3 point = Vec3.ZERO;
        boolean ends = false;
        for (final Direction.Axis axis : Direction.Axis.values()) {
            final JsonElement said = at.get().get(axis.getName());
            if (said == null && face.isPresent() && face.get().getAxis() == axis) {
                ends = true;
                continue;
            }
            if (!(said instanceof JsonPrimitive number) || !number.isNumber() || number.getAsDouble() < 0.0
                    || number.getAsDouble() > SIXTEENTHS) {
                return Optional.empty();
            }
            point = point.with(axis, number.getAsDouble() / SIXTEENTHS);
        }
        if (ends) {
            point = point.with(face.get().getAxis(), ShapeAim.edge(ShapeAim.boxes(pos), face.get(), point));
        }
        return Optional.of(corner.add(point));
    }

    /** A place as JSON. */
    static JsonObject place(final BlockPos pos) {
        final JsonObject out = new JsonObject();
        out.addProperty("x", pos.getX());
        out.addProperty("y", pos.getY());
        out.addProperty("z", pos.getZ());
        return out;
    }

    /** A stack as JSON: its item, how many, and a name a player gave it marked as theirs. */
    static JsonObject stack(final ItemStack stack) {
        final JsonObject out = new JsonObject();
        out.addProperty("item", BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
        out.addProperty("count", stack.getCount());
        if (stack.has(DataComponents.CUSTOM_NAME)) {
            out.add("name", PlayerText.mark(stack.getHoverName().getString()));
        }
        return out;
    }

    /** {@code value} as words, as an argument may come. */
    static Optional<String> words(final JsonElement value) {
        return value instanceof JsonPrimitive primitive && primitive.isString() ? Optional.of(primitive.getAsString())
                : Optional.empty();
    }
}
