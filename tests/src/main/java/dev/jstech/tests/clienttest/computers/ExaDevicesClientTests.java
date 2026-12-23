/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.JsComputers;
import dev.jstech.testkit.client.ClientTestFailure;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.Vec3;

/**
 * The Exa's devices as they stand on the ground, a row to a picture, their fronts to the player: each drawn with its
 * own model and textures, in the world and in the hand, none of them the game's missing one.
 */
public final class ExaDevicesClientTests {

    private static final List<List<String>> ROWS = List.of(
            List.of("exa_printer", "exa_scanner", "exa_speaker", "exa_extended_cd_drive", "exa_vinyl_rw_drive"),
            List.of("exa_pattern_encoder", "exa_mobile_device_charging_dock", "exa_redstone_interface", "exa_ups",
                    "exa_access_point"),
            List.of("exa_hub", "exa_router", "exa_optical_router", "exa_repeater", "exa_hbw_interface"),
            // The Mining Computer last: its frame runs a block to its left.
            List.of("exa_server_router", "exa_electronics_workbench", "exa_personal_computer", "mining_computer_exa"));
    /* Two blocks from one device to the next, and the rows end to end, so none stands behind another. */
    private static final int APART = 2;
    private static final int ROW = 13;
    private static final int GROUND = 2;
    private static final int SETTLE = 20;

    private ExaDevicesClientTests() {
    }

    @ClientTest(timeoutTicks = 600)
    public static void devices_areDrawnWithTheirOwnModels(final ClientTestContext ctx) {
        ctx.afterTest(() -> ctx.mc().options.hideGui = false);
        ctx.thenServer(0, level -> {
            for (int row = 0; row < ROWS.size(); row++) {
                for (int at = 0; at < ROWS.get(row).size(); at++) {
                    lay(level, ctx.abs(place(row, at)), ROWS.get(row).get(at));
                }
            }
        }).then(SETTLE, () -> {
            ctx.mc().options.hideGui = true;
            final List<String> missing = new ArrayList<>();
            for (int row = 0; row < ROWS.size(); row++) {
                for (int at = 0; at < ROWS.get(row).size(); at++) {
                    final String id = ROWS.get(row).get(at);
                    final BlockState state = ctx.mc().level.getBlockState(ctx.abs(place(row, at)));
                    ctx.assertTrue(state.is(block(id)), id + " stands where it was laid: " + state);
                    if (missing(state) || missing(new ItemStack(block(id)))) {
                        missing.add(id);
                    }
                }
            }
            ctx.assertTrue(missing.isEmpty(), "drawn with the missing texture: " + missing);
        });
        for (int row = 0; row < ROWS.size(); row++) {
            final BlockPos middle = place(row, ROWS.get(row).size() / 2);
            ctx.thenServer(SETTLE, level -> {
                // Hanging in front of the row, flying so it does not fall, to look a little down on it.
                final ServerPlayer player = ctx.serverPlayer();
                player.getAbilities().flying = true;
                player.onUpdateAbilities();
                final Vec3 feet = Vec3.atBottomCenterOf(ctx.abs(middle)).add(0, 0.6, 4.6);
                player.teleportTo(level, feet.x, feet.y, feet.z, Direction.NORTH.toYRot(), 0F);
            })
                    .then(SETTLE, () -> ctx.lookAt(Vec3.atCenterOf(ctx.abs(middle))))
                    .thenScreenshot(SETTLE, "exa-devices-" + (row + 1));
        }
    }

    private static BlockPos place(final int row, final int at) {
        return new BlockPos(row * ROW + at * APART, GROUND, 2);
    }

    /* Sets the device {@code id} down as a player does, its front to the south. */
    private static void lay(final ServerLevel level, final BlockPos at, final String id) {
        BlockState state = block(id).defaultBlockState();
        if (state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            state = state.setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.SOUTH);
        } else if (state.hasProperty(BlockStateProperties.FACING)) {
            state = state.setValue(BlockStateProperties.FACING, Direction.SOUTH);
        }
        level.setBlock(at, state, Block.UPDATE_ALL);
        state.getBlock().setPlacedBy(level, at, state, null, new ItemStack(state.getBlock()));
    }

    private static Block block(final String id) {
        return BuiltInRegistries.BLOCK.getOptional(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, id))
                .orElseThrow(() -> new ClientTestFailure("no block " + id));
    }

    private static boolean missing(final BlockState state) {
        return isMissing(Minecraft.getInstance().getBlockRenderer().getBlockModelShaper().getBlockModel(state)
                .getParticleIcon().contents().name());
    }

    /* An item drawn by code of its own has no texture to ask its model for; it is seen in the pictures. */
    private static boolean missing(final ItemStack stack) {
        final BakedModel model = Minecraft.getInstance().getItemRenderer().getModel(stack, null, null, 0);
        return !model.isCustomRenderer() && isMissing(model.getParticleIcon().contents().name());
    }

    private static boolean isMissing(final ResourceLocation sprite) {
        return sprite.equals(MissingTextureAtlasSprite.getLocation());
    }
}
