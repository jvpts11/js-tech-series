/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.abandoned;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import org.jetbrains.annotations.Nullable;

/**
 * The name of the house a Hyperscale Datacenter belongs to, laid as the campus generates
 * (computers/docs/design/survival.md): its letters across the front, a few fallen from a ruin, and in the lobby a sign
 * on a band of the house's ground colour, lit while the place works.
 */
final class HouseFront {

    /* The share of a ruin's letters' blocks that have fallen. */
    private static final float FALLEN = 0.07F;
    private static final int SIGN_LINES = 4;
    /* The sign's line its name stands on. */
    private static final int NAME_LINE = 1;

    private HouseFront() {
    }

    /** The block marked at {@code placed} as {@code house}'s: a cell of its front, its lobby's wall or its sign. */
    static StructureTemplate.StructureBlockInfo lay(final HyperscaleHouse house,
                                                    final StructureTemplate.StructureBlockInfo placed,
                                                    final CompoundTag mark, final boolean working,
                                                    final RandomSource random,
                                                    final HolderLookup.Provider registries) {
        return switch (mark.getString("house")) {
            case "front" -> of(placed, switch (house.at(mark.getInt("column"), mark.getInt("row"))) {
                case LETTER -> !working && random.nextFloat() < FALLEN ? block(house.ground())
                        : block(house.letters());
                case GROUND -> block(house.ground());
                case NONE -> Blocks.AIR.defaultBlockState();
            }, null);
            case "sign" -> of(placed, placed.state(), sign(house, working, registries));
            default -> of(placed, block(house.ground()), null);
        };
    }

    /* The sign's words as the game saves them: the name on its second line, white on the dark wood. */
    private static CompoundTag sign(final HyperscaleHouse house, final boolean working,
                                    final HolderLookup.Provider registries) {
        final CompoundTag tag = new CompoundTag();
        tag.put("front_text", side(house.shown(), working, registries));
        tag.put("back_text", side("", false, registries));
        tag.putBoolean("is_waxed", false);
        return tag;
    }

    private static CompoundTag side(final String name, final boolean glowing,
                                    final HolderLookup.Provider registries) {
        final ListTag lines = new ListTag();
        for (int line = 0; line < SIGN_LINES; line++) {
            lines.add(StringTag.valueOf(Component.Serializer.toJson(line == NAME_LINE ? Component.literal(name)
                    : Component.empty(), registries)));
        }
        final CompoundTag text = new CompoundTag();
        text.put("messages", lines);
        text.putString("color", DyeColor.WHITE.getSerializedName());
        text.putBoolean("has_glowing_text", glowing);
        return text;
    }

    private static BlockState block(final String name) {
        return BuiltInRegistries.BLOCK.get(ResourceLocation.withDefaultNamespace(name)).defaultBlockState();
    }

    private static StructureTemplate.StructureBlockInfo of(final StructureTemplate.StructureBlockInfo placed,
                                                           final BlockState state,
                                                           final @Nullable CompoundTag nbt) {
        return new StructureTemplate.StructureBlockInfo(placed.pos(), state, nbt);
    }
}
