/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.series;

import com.mojang.blaze3d.platform.NativeImage;
import dev.jstech.core.multiblock.IStructureShape;
import dev.jstech.core.multiblock.IStructureTerminal;
import dev.jstech.core.multiblock.Projectables;
import dev.jstech.core.multiblock.Quota;
import dev.jstech.core.multiblock.ShapePreview;
import dev.jstech.core.text.GameText;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Every machine of the mods as it stands in the world, set down as a player sets it, and every large machine whole: each
 * draws something, and none of it in the game's picture for a texture that is missing. The pictures are kept in the
 * game's folder, under {@code models}, with a list of what each one is, for a sheet of them all.
 */
public final class MachineModelsClientTests {

    private static final List<String> MODS = List.of("jsc", "jsindustrial");
    private static final BlockPos STAND = new BlockPos(0, 2, 0);
    /* The yard: what stands at once, so far apart, from this place on. */
    private static final BlockPos YARD = new BlockPos(10, 2, -44);
    private static final int ROWS = 8;
    private static final int COLUMNS = 3;
    private static final int APART = 11;
    private static final int LARGE_ROWS = 4;
    private static final int LARGE_APART = 24;
    private static final int LARGE_COLUMNS = 2;
    private static final int SETTLE = 24;
    private static final int LARGE_SETTLE = 90;
    private static final int CLEARED = 4;
    /* The part of a picture that may be magenta: some things here are that colour. */
    private static final double MAGENTA = 0.01;
    private static final int OPAQUE = 40;
    private static final int LEAST = 200;
    private static final Path FOLDER = Path.of("models");

    private MachineModelsClientTests() {
    }

    @ClientTest(timeoutTicks = 4000)
    public static void machines_ofTheFirstHalfAreDrawn(final ClientTestContext ctx) {
        final List<Block> all = machines();
        single(ctx, "machines-1", all.subList(0, all.size() / 2));
    }

    @ClientTest(timeoutTicks = 4000)
    public static void machines_ofTheSecondHalfAreDrawn(final ClientTestContext ctx) {
        final List<Block> all = machines();
        single(ctx, "machines-2", all.subList(all.size() / 2, all.size()));
    }

    @ClientTest(timeoutTicks = 4000)
    public static void machines_ofManyBlocksAreDrawnWhole(final ClientTestContext ctx) {
        final Album album = new Album("structures");
        final List<ResourceLocation> all = Projectables.all().keySet().stream()
                .filter(id -> MODS.contains(id.getNamespace())).toList();
        final int yard = LARGE_ROWS * LARGE_COLUMNS;
        ctx.thenTeleport(0, STAND, Direction.EAST);
        for (int from = 0; from < all.size(); from += yard) {
            final List<ResourceLocation> now = all.subList(from, Math.min(all.size(), from + yard));
            ctx.thenServer(0, level -> {
                for (int i = 0; i < now.size(); i++) {
                    raise(level, now.get(i), ctx.abs(large(i)));
                }
            }).then(LARGE_SETTLE, () -> {
                for (int i = 0; i < now.size(); i++) {
                    final List<BlockPos> places = standing(ctx, large(i), LARGE_APART);
                    ctx.assertTrue(whole(ctx, places), now.get(i) + " is whole once its blocks are laid");
                    album.take(ctx, now.get(i), GameText.resolve(Projectables.name(now.get(i))), places, "whole");
                }
            }).thenServer(0, level -> {
                for (int i = 0; i < now.size(); i++) {
                    clear(level, ctx.abs(large(i)), LARGE_APART);
                }
            }).then(CLEARED, () -> { });
        }
        ctx.then(0, () -> album.close(ctx));
    }

    /* Every block of the mods that has an item to be set down with: machines, and what large machines are built of. */
    private static List<Block> machines() {
        return BuiltInRegistries.BLOCK.stream().filter(block -> block.asItem() instanceof BlockItem
                && MODS.contains(BuiltInRegistries.BLOCK.getKey(block).getNamespace())).toList();
    }

    private static void single(final ClientTestContext ctx, final String name, final List<Block> all) {
        final Album album = new Album(name);
        final int yard = ROWS * COLUMNS;
        ctx.thenTeleport(0, STAND, Direction.EAST);
        for (int from = 0; from < all.size(); from += yard) {
            final List<Block> now = all.subList(from, Math.min(all.size(), from + yard));
            ctx.thenServer(0, level -> {
                for (int i = 0; i < now.size(); i++) {
                    place(level, ctx.serverPlayer(), now.get(i), ctx.abs(middle(i)));
                }
            }).then(SETTLE, () -> {
                for (int i = 0; i < now.size(); i++) {
                    album.take(ctx, BuiltInRegistries.BLOCK.getKey(now.get(i)), now.get(i).getName().getString(),
                            standing(ctx, corner(i), APART), now.get(i).getClass().getSimpleName());
                }
            }).thenServer(0, level -> {
                for (int i = 0; i < now.size(); i++) {
                    clear(level, ctx.abs(corner(i)), APART);
                }
            }).then(CLEARED, () -> { });
        }
        ctx.then(0, () -> album.close(ctx));
    }

    private static BlockPos corner(final int index) {
        return YARD.offset(index / ROWS * APART, 0, index % ROWS * APART);
    }

    private static BlockPos middle(final int index) {
        return corner(index).offset(APART / 2, 0, APART / 2);
    }

    private static BlockPos large(final int index) {
        return YARD.offset(index / LARGE_ROWS * LARGE_APART, 0, index % LARGE_ROWS * LARGE_APART);
    }

    /* Sets the block down on the ground as a player looking south does, so its front is to the north. */
    private static void place(final ServerLevel level, final ServerPlayer player, final Block block,
                              final BlockPos at) {
        player.setYRot(0.0F);
        player.setXRot(0.0F);
        final ItemStack stack = new ItemStack(block);
        final BlockHitResult hit = new BlockHitResult(Vec3.atBottomCenterOf(at), Direction.UP, at.below(), false);
        ((BlockItem) block.asItem()).place(new BlockPlaceContext(player, InteractionHand.MAIN_HAND, stack, hit));
        if (level.isEmptyBlock(at)) {
            level.setBlock(at, turned(block.defaultBlockState()), Block.UPDATE_ALL);
        }
    }

    /* Lays a large machine's blocks, its terminal last, its least corner at {@code corner}. */
    private static void raise(final ServerLevel level, final ResourceLocation id, final BlockPos corner) {
        final ShapePreview shape = Projectables.preview(id, 0).orElseThrow();
        final BlockPos terminal = corner.offset(-shape.minX(), -shape.minY(), -shape.minZ());
        final Map<ShapePreview.Ghost, String> asked = asked(Projectables.get(id).orElseThrow(), shape);
        for (final boolean last : List.of(false, true)) {
            for (final ShapePreview.Ghost ghost : shape.ghosts()) {
                final String entry = asked.get(ghost);
                final Block block = blockOf(entry == null ? ghost.first() : entry);
                if (ghost.terminal() == last && block != Blocks.AIR) {
                    final BlockState state = turned(block.defaultBlockState());
                    level.setBlock(terminal.offset(ghost.x(), ghost.y(), ghost.z()), entry != null
                            && state.hasProperty(HorizontalDirectionalBlock.FACING) ? state.setValue(
                                    HorizontalDirectionalBlock.FACING, Direction.SOUTH) : state, Block.UPDATE_ALL);
                }
            }
        }
    }

    /* The entries a large machine must have at least one of, each at a place of its back that takes it. */
    private static Map<ShapePreview.Ghost, String> asked(final IStructureShape shape, final ShapePreview preview) {
        final Map<ShapePreview.Ghost, String> out = new HashMap<>();
        for (final Quota quota : shape.quotas()) {
            if (quota.limit().least() == 0 || preview.ghosts().stream().anyMatch(ghost -> ghost.first() != null
                    && quota.counts().matches(ghost.first()))) {
                continue;
            }
            for (final ShapePreview.Ghost ghost : preview.ghosts()) {
                final Optional<String> taken = ghost.blocks().stream().filter(quota.counts()::matches).findFirst();
                if (taken.isPresent() && !out.containsKey(ghost)) {
                    out.put(ghost, taken.get());
                    break;
                }
            }
        }
        return out;
    }

    private static Block blockOf(final String named) {
        if (named == null) {
            return Blocks.AIR;
        }
        if (named.startsWith("#")) {
            return BuiltInRegistries.BLOCK.getTag(TagKey.create(Registries.BLOCK, ResourceLocation.parse(
                    named.substring(1)))).filter(set -> set.size() > 0).map(set -> set.get(0).value())
                    .orElse(Blocks.AIR);
        }
        return BuiltInRegistries.BLOCK.get(ResourceLocation.parse(named));
    }

    private static BlockState turned(final BlockState state) {
        return state.hasProperty(HorizontalDirectionalBlock.FACING)
                ? state.setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH) : state;
    }

    private static void clear(final ServerLevel level, final BlockPos corner, final int side) {
        for (final BlockPos pos : BlockPos.betweenClosed(corner, corner.offset(side - 1, side - 1, side - 1))) {
            if (!level.isEmptyBlock(pos)) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS
                        | Block.UPDATE_SUPPRESS_DROPS | Block.UPDATE_KNOWN_SHAPE);
            }
        }
    }

    /* The places of the player's world with something at them, in a cell of the yard. */
    private static List<BlockPos> standing(final ClientTestContext ctx, final BlockPos corner, final int side) {
        final List<BlockPos> out = new ArrayList<>();
        final BlockPos from = ctx.abs(corner);
        for (final BlockPos pos : BlockPos.betweenClosed(from, from.offset(side - 1, side - 1, side - 1))) {
            if (!ctx.mc().level.isEmptyBlock(pos)) {
                out.add(pos.immutable());
            }
        }
        return out;
    }

    private static boolean whole(final ClientTestContext ctx, final List<BlockPos> places) {
        return places.stream().anyMatch(pos -> ctx.mc().level.getBlockEntity(pos) instanceof IStructureTerminal one
                && one.merged());
    }

    /** The pictures one test takes, with a line for each in its list and what was wrong with any. */
    private static final class Album {

        private final String name;
        private final List<String> lines = new ArrayList<>();
        private final List<String> wrong = new ArrayList<>();

        private Album(final String name) {
            this.name = name;
        }

        private void take(final ClientTestContext ctx, final ResourceLocation id, final String called,
                          final List<BlockPos> places, final String kind) {
            if (places.isEmpty()) {
                this.wrong.add(id + " is not there");
                return;
            }
            final String file = this.name + "/" + id.getNamespace() + "-" + id.getPath().replace('/', '_') + ".png";
            try (NativeImage picture = ModelPhotographer.of(ctx.mc().level, places)) {
                int drawn = 0;
                int magenta = 0;
                for (int y = 0; y < picture.getHeight(); y++) {
                    for (int x = 0; x < picture.getWidth(); x++) {
                        final int abgr = picture.getPixelRGBA(x, y);
                        if (abgr >>> 24 > OPAQUE) {
                            drawn++;
                            final int red = abgr & 0xFF;
                            magenta += red > 90 && red == (abgr >> 16 & 0xFF) && (abgr >> 8 & 0xFF) == 0 ? 1 : 0;
                        }
                    }
                }
                if (drawn < LEAST) {
                    this.wrong.add(id + " draws nothing");
                }
                if (magenta > drawn * MAGENTA) {
                    this.wrong.add(id + " has a texture missing");
                }
                final Path to = ctx.mc().gameDirectory.toPath().resolve(FOLDER).resolve(file);
                Files.createDirectories(to.getParent());
                picture.writeToFile(to);
            } catch (final IOException e) {
                throw new UncheckedIOException(e);
            }
            this.lines.add(String.join("\t", id.toString(), called, kind, Integer.toString(places.size()), file));
        }

        private void close(final ClientTestContext ctx) {
            try {
                Files.writeString(ctx.mc().gameDirectory.toPath().resolve(FOLDER).resolve(this.name + ".tsv"),
                        String.join("\n", this.lines) + "\n");
            } catch (final IOException e) {
                throw new UncheckedIOException(e);
            }
            ctx.assertTrue(this.wrong.isEmpty(), this.wrong.size() + " are not drawn as they should be: "
                    + this.wrong);
        }
    }
}
