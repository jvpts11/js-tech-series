/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.client.gui.viewport.CellLook;
import dev.jstech.core.client.gui.viewport.Viewport3D;
import dev.jstech.core.client.gui.viewport.ViewportLook;
import dev.jstech.core.client.gui.viewport.ViewportScene;
import dev.jstech.core.gui.viewport.Orbit3D;
import dev.jstech.core.gui.viewport.ViewState;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 3DMarc's four games: a mine cart's gallery, an airship over the clouds, a village and an island in the sea, each
 * built of the game's own blocks. The eye goes round them, and moves only as often as the card draws a frame, so a
 * slow one stutters as it did.
 */
final class MarcScene {

    private final ViewportScene scene = new ViewportScene();
    private Viewport3D view;
    private int game = -1;
    private boolean toFit;
    private Orbit3D.State home = START;

    private static final Orbit3D.State START = new Orbit3D.State(0, 0, 0, 35.0, 20.0, 30.0, 50.0);
    /* How far the eye goes round in a second, in degrees, and how close it stays to what is drawn. */
    private static final double TURN = 14.0;
    private static final double CLOSER = 0.78;
    /* The mine cart's gallery is open on one side only: where the eye stands to it, and how far it sways. */
    private static final double BEFORE_THE_GALLERY = 145.0;
    private static final double SWAY = 32.0;
    private static final double THOUSAND = 1_000.0;

    MarcScene() {
        this.view = this.viewOf(0);
    }

    /* A view with a game's sky behind it. */
    private Viewport3D viewOf(final int which) {
        final MarcLook.Colours c = MarcLook.PALETTE.get();
        final ViewportLook standard = ViewportLook.standard();
        final int[] sky = switch (which) {
            case 0 -> new int[] {c.mineTop(), c.mineFoot()};
            case 1 -> new int[] {c.airTop(), c.airFoot()};
            case 2 -> new int[] {c.villageTop(), c.villageFoot()};
            default -> new int[] {c.seaTop(), c.seaFoot()};
        };
        return new Viewport3D(this.scene, START).look(new ViewportLook(ViewportLook.Style.TEXTURED, sky[0], sky[1], 0,
                standard.grid(), standard.edge(), standard.picked(), standard.ghostAlpha(), standard.wrong(), c.ink(),
                false, false, false)).showsHover(false);
    }

    /** Shows one of the games. */
    void show(final int which) {
        if (which == this.game) {
            return;
        }
        this.game = which;
        this.view.dispose();
        this.scene.clear();
        switch (which) {
            case 0 -> this.mine();
            case 1 -> this.airship();
            case 2 -> this.village();
            default -> this.sea();
        }
        this.scene.touched();
        this.view = this.viewOf(which);
        this.toFit = true;
    }

    /**
     * Draws it.
     *
     * @param millis how long the game has gone on
     * @param frames how many frames a second the card draws, or 0 for as many as the screen does
     */
    void draw(final GuiGraphics g, final UiContext ctx, final int x, final int y, final int w, final int h,
              final long millis, final double frames) {
        this.view.setBounds(x, y, w, h);
        if (this.toFit) {
            this.toFit = false;
            this.view.fit();
            this.home = this.view.camera().state();
        }
        final double seconds = frames <= 0.0 ? millis / THOUSAND : Math.floor(millis / THOUSAND * frames) / frames;
        final Orbit3D.State from = this.home;
        // Round the others the eye goes on and on; before the gallery it only sways, since there is rock behind it.
        final double yaw = this.game == 0 ? from.yaw() + BEFORE_THE_GALLERY + SWAY * Math.sin(seconds * 0.4)
                : from.yaw() + seconds * TURN;
        this.view.restore(new ViewState(new Orbit3D.State(from.x(), from.y(), from.z(), yaw, 16.0 + 7.0 * Math.sin(
                seconds * 0.5), from.distance() * CLOSER, from.fov()), this.view.layers()));
        this.view.render(g, ctx);
    }

    void dispose() {
        this.view.dispose();
    }

    // the four games

    private void put(final int x, final int y, final int z, final Block block) {
        this.put(x, y, z, block.defaultBlockState());
    }

    private void put(final int x, final int y, final int z, final BlockState state) {
        this.scene.put(x, y, z, state, CellLook.NORMAL);
    }

    /* A gallery dug through stone, open on one side, with its rails, its props and the ore in its wall. */
    private void mine() {
        for (int x = 0; x < 22; x++) {
            for (int z = 0; z < 7; z++) {
                this.put(x, 0, z, (x * 7 + z * 3) % 5 == 0 ? Blocks.COBBLESTONE : Blocks.STONE);
            }
            for (int y = 1; y < 6; y++) {
                final int seed = (x * 13 + y * 29) % 23;
                this.put(x, y, 6, seed == 0 ? Blocks.DIAMOND_ORE : seed == 4 ? Blocks.GOLD_ORE : seed % 7 == 3
                        ? Blocks.COAL_ORE : seed % 5 == 1 ? Blocks.ANDESITE : Blocks.STONE);
            }
            this.put(x, 6, 6, Blocks.STONE);
            this.put(x, 6, 5, x % 3 == 0 ? Blocks.COBBLESTONE : Blocks.STONE);
            this.put(x, 1, 3, Blocks.POWERED_RAIL);
            if (x % 5 == 2) {
                for (int y = 1; y < 5; y++) {
                    this.put(x, y, 1, Blocks.OAK_FENCE);
                    this.put(x, y, 5, Blocks.OAK_FENCE);
                }
                for (int z = 1; z < 6; z++) {
                    this.put(x, 5, z, Blocks.OAK_PLANKS);
                }
                this.put(x, 4, 3, Blocks.LANTERN);
            }
        }
        this.put(8, 1, 4, Blocks.CHEST);
        this.put(15, 1, 1, Blocks.BARREL);
        this.put(16, 1, 1, Blocks.TNT);
        this.put(4, 1, 4, Blocks.CRAFTING_TABLE);
    }

    /* A long envelope over a hull of dark planks, held to it by masts. */
    private void airship() {
        for (int x = -11; x <= 11; x++) {
            final double across = Math.sqrt(1.0 - x * x / 144.0);
            final int wide = (int) Math.round(5.0 * across);
            for (int y = -wide; y <= wide; y++) {
                for (int z = -wide; z <= wide; z++) {
                    final double out = (y * y + z * z) / (double) Math.max(1, wide * wide);
                    if (out <= 1.05 && out > 0.45) {
                        this.put(x, 15 + y, z, x == -2 || x == 3 || Math.abs(z) == wide && y == 0 ? Blocks.RED_WOOL
                                : Blocks.WHITE_WOOL);
                    }
                }
            }
        }
        for (int x = -7; x <= 7; x++) {
            final int wide = x > 5 ? 1 : x < -5 ? 2 : 3;
            for (int z = -wide; z <= wide; z++) {
                this.put(x, 1, z, (x + z & 1) == 0 ? Blocks.DARK_OAK_PLANKS : Blocks.SPRUCE_PLANKS);
                if (Math.abs(z) < wide) {
                    this.put(x, 0, z, Blocks.DARK_OAK_PLANKS);
                } else {
                    this.put(x, 2, z, x % 3 == 0 ? Blocks.DARK_OAK_LOG : Blocks.SPRUCE_FENCE);
                }
            }
        }
        for (final int x : new int[] {-4, 0, 4}) {
            for (int y = 2; y < 11; y++) {
                this.put(x, y, 2, Blocks.DARK_OAK_LOG);
                this.put(x, y, -2, Blocks.DARK_OAK_LOG);
            }
        }
        for (int z = -2; z <= 2; z++) {
            this.put(6, 3, z, Blocks.SPRUCE_PLANKS);
            this.put(6, 4, z, Blocks.GLASS);
            this.put(6, 5, z, Blocks.SPRUCE_PLANKS);
            this.put(5, 5, z, Blocks.SPRUCE_PLANKS);
        }
        this.put(-6, 2, 0, Blocks.BLAST_FURNACE);
        this.put(-3, 2, 0, Blocks.BARREL);
        this.put(-2, 2, 1, Blocks.BARREL);
        this.put(2, 2, 0, Blocks.CAMPFIRE);
    }

    /* Two houses, a well and trees on a green. */
    private void village() {
        for (int x = 0; x < 20; x++) {
            for (int z = 0; z < 16; z++) {
                final boolean road = z == 7 || z == 8 || x == 10 && z > 8;
                this.put(x, 0, z, road ? Blocks.DIRT_PATH : Blocks.GRASS_BLOCK);
            }
        }
        this.house(2, 1, Blocks.OAK_PLANKS, Blocks.OAK_LOG, Blocks.SPRUCE_PLANKS);
        this.house(12, 1, Blocks.WHITE_TERRACOTTA, Blocks.STRIPPED_OAK_LOG, Blocks.BRICKS);
        this.house(2, 10, Blocks.STONE_BRICKS, Blocks.COBBLESTONE, Blocks.DARK_OAK_PLANKS);
        this.tree(16, 12);
        this.tree(9, 3);
        for (int x = 13; x <= 15; x++) {
            for (int z = 9; z <= 11; z++) {
                this.put(x, 1, z, x == 14 && z == 10 ? Blocks.BLUE_STAINED_GLASS : Blocks.COBBLESTONE);
            }
        }
        this.put(8, 1, 6, Blocks.HAY_BLOCK);
        this.put(8, 2, 6, Blocks.LANTERN);
    }

    private void house(final int x, final int z, final Block wall, final Block post, final Block roof) {
        for (int dx = 0; dx < 6; dx++) {
            for (int dz = 0; dz < 5; dz++) {
                final boolean edge = dx == 0 || dx == 5 || dz == 0 || dz == 4;
                final boolean corner = (dx == 0 || dx == 5) && (dz == 0 || dz == 4);
                for (int y = 1; y <= 3 && edge; y++) {
                    final boolean window = y == 2 && !corner && (dx + dz) % 2 == 0;
                    this.put(x + dx, y, z + dz, corner ? post : window ? Blocks.GLASS : wall);
                }
                final int slope = Math.min(dz, 4 - dz);
                this.put(x + dx, 4 + slope, z + dz, roof);
            }
        }
    }

    private void tree(final int x, final int z) {
        for (int y = 1; y < 5; y++) {
            this.put(x, y, z, Blocks.OAK_LOG);
        }
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                for (int dy = 4; dy <= 6; dy++) {
                    if (Math.abs(dx) + Math.abs(dz) + Math.max(0, dy - 4) <= 3 && (dx != 0 || dz != 0 || dy > 4)) {
                        this.put(x + dx, dy, z + dz, Blocks.OAK_LEAVES);
                    }
                }
            }
        }
    }

    /* An island with a palm and a boat's wreck, in a sea that is deeper the further out it is. */
    private void sea() {
        for (int x = -11; x <= 11; x++) {
            for (int z = -11; z <= 11; z++) {
                final double out = Math.sqrt(x * x + z * z) + Math.sin(x * 0.9) + Math.cos(z * 0.7);
                if (out < 4.5) {
                    this.put(x, 1, z, Blocks.SAND);
                    if (out < 2.6) {
                        this.put(x, 2, z, Blocks.GRASS_BLOCK);
                    }
                } else if (out < 7.0) {
                    this.put(x, 0, z, Blocks.LIGHT_BLUE_CONCRETE_POWDER);
                } else {
                    this.put(x, 0, z, (x * 5 + z * 11) % 9 == 0 ? Blocks.LIGHT_BLUE_CONCRETE : Blocks.BLUE_CONCRETE);
                }
            }
        }
        for (int y = 3; y < 8; y++) {
            this.put(y < 6 ? 0 : 1, y, 0, Blocks.JUNGLE_LOG);
        }
        for (int i = -3; i <= 3; i++) {
            this.put(1 + i, Math.abs(i) == 3 ? 7 : 8, 0, Blocks.JUNGLE_LEAVES);
            this.put(1, Math.abs(i) == 3 ? 7 : 8, i, Blocks.JUNGLE_LEAVES);
        }
        for (int i = 0; i < 5; i++) {
            this.put(6 + i, 1, 6, Blocks.SPRUCE_PLANKS);
            if (i > 0 && i < 4) {
                this.put(6 + i, 1, 7, Blocks.SPRUCE_PLANKS);
                this.put(6 + i, 2, 6, Blocks.SPRUCE_FENCE);
            }
        }
        this.put(8, 3, 6, Blocks.WHITE_WOOL);
        this.put(8, 4, 6, Blocks.WHITE_WOOL);
        this.put(-2, 2, 3, Blocks.CHEST);
    }
}
