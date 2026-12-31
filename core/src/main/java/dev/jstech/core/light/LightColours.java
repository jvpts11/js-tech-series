/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.light;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.jstech.core.JsCore;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.BeaconBeamBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;
import org.jetbrains.annotations.Nullable;

/**
 * The colour of light, as data maps a mod or a data pack fills, sent to every player: the colour each block that gives
 * light gives it in ({@code data/<namespace>/data_maps/block/light_colours.json}), the light an item gives while it is
 * held or lies on the ground ({@code item/held_lights.json}), the light a kind of mob gives
 * ({@code entity_type/entity_lights.json}), and the colour a block gives the light passing through it
 * ({@code block/light_tints.json}). A block the map says nothing of gives white light, as strong as its level; one that
 * is dimmer than its level says, as a screen or a row of small lamps is, says how strong it is and how big its glow is
 * beside its colour. A held block that gives light gives its own level in its colour; stained glass tints light its own
 * colour unless the map says otherwise.
 *
 * <pre>{@code
 * { "values": { "minecraft:redstone_torch": "#FF3018", "mymod:alarm_lamp": "#FF2010" } }
 * { "values": { "mymod:wall_panel": { "colour": "#A0D0FF", "strength": 0.2, "glow": 0.3 } } }
 * { "values": { "mymod:flashlight": { "level": 13, "colour": "#FFF4E0" } } }
 * }</pre>
 */
public final class LightColours {

    /** A colour as a file writes it: {@code "#RRGGBB"}. */
    public static final Codec<Integer> COLOUR = Codec.STRING.comapFlatMap(LightColours::read, LightColours::write);
    /** Each block's light: its colour and, where its level does not say it, its strength and the size of its glow. */
    public static final DataMapType<Block, Shine> BLOCKS = DataMapType.builder(id("light_colours"),
            Registries.BLOCK, Shine.CODEC).synced(Shine.CODEC, false).build();
    /** The light an item gives held or on the ground. */
    public static final DataMapType<Item, Glow> HELD = DataMapType.builder(id("held_lights"), Registries.ITEM,
            Glow.CODEC).synced(Glow.CODEC, false).build();
    /** The light a kind of mob gives. */
    public static final DataMapType<EntityType<?>, Glow> ENTITIES = DataMapType.builder(id("entity_lights"),
            Registries.ENTITY_TYPE, Glow.CODEC).synced(Glow.CODEC, false).build();
    /**
     * The colour each block gives the light that passes through it ({@code block/light_tints.json}), as stained glass
     * does; a block the map says nothing of gives its beacon beam's colour if it colours one, as the game's stained
     * glass and its panes do, and leaves light as it is otherwise.
     */
    public static final DataMapType<Block, Integer> TINTS = DataMapType.builder(id("light_tints"),
            Registries.BLOCK, COLOUR).synced(COLOUR, false).build();
    /** The light of whatever burns: a fire's level and colour. */
    public static final Glow BURNING = new Glow(LightMath.BRIGHTEST, 0xFFA040);

    private static final int HEX = 16;
    private static final int DIGITS = 6;

    private LightColours() {
    }

    /** Hands the mod's bus the data maps, once, from the Core's constructor. */
    public static void listen(final IEventBus modBus) {
        modBus.addListener(RegisterDataMapTypesEvent.class, event -> {
            event.register(BLOCKS);
            event.register(HELD);
            event.register(ENTITIES);
            event.register(TINTS);
        });
    }

    /** The colour of the light {@code state} gives: the map's, or white. */
    public static int of(final BlockState state) {
        return shine(state).colour();
    }

    /** The light {@code state} gives beside its level: the map's, or white and as strong as its level. */
    public static Shine shine(final BlockState state) {
        final Shine shine = state.getBlockHolder().getData(BLOCKS);
        return shine == null ? Shine.PLAIN : shine;
    }

    /** Whether the map says of what colour {@code state}'s light is. */
    public static boolean told(final BlockState state) {
        return state.getBlockHolder().getData(BLOCKS) != null;
    }

    /** The colour {@code state} gives light passing through it: the map's, its beacon beam's, or white for none. */
    public static int tint(final BlockState state) {
        final Integer colour = state.getBlockHolder().getData(TINTS);
        if (colour != null) {
            return colour;
        }
        return state.getBlock() instanceof BeaconBeamBlock glass ? glass.getColor().getTextureDiffuseColor()
                & LightMath.WHITE : LightMath.WHITE;
    }

    /** Whether {@code state} gives light passing through it a colour. */
    public static boolean tints(final BlockState state) {
        return tint(state) != LightMath.WHITE;
    }

    /** The light {@code stack} gives held or on the ground: the map's, else its block's own light; none for none. */
    public static @Nullable Glow held(final ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        final Glow mapped = stack.getItemHolder().getData(HELD);
        if (mapped != null) {
            return mapped;
        }
        if (stack.getItem() instanceof BlockItem item) {
            final BlockState state = item.getBlock().defaultBlockState();
            final int level = state.getLightEmission();
            return level > 0 ? new Glow(level, of(state)) : null;
        }
        return null;
    }

    /** The light {@code entity} gives of itself: a fire's while it burns, else its kind's; none for none. */
    public static @Nullable Glow of(final Entity entity) {
        if (entity.isOnFire()) {
            return BURNING;
        }
        return BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(entity.getType()).getData(ENTITIES);
    }

    /** A colour written {@code #RRGGBB}. */
    public static String write(final int colour) {
        return String.format(Locale.ROOT, "#%06X", colour & LightMath.WHITE);
    }

    private static DataResult<Integer> read(final String text) {
        final String digits = text.startsWith("#") ? text.substring(1) : text;
        // Hex digits only: a sign the number reader would take otherwise makes a wrong colour, not an error.
        if (digits.length() != DIGITS || !digits.chars().allMatch(c -> Character.digit(c, HEX) >= 0)) {
            return DataResult.error(() -> "a colour of light is written #RRGGBB, not " + text);
        }
        try {
            return DataResult.success(Integer.parseInt(digits, HEX));
        } catch (final NumberFormatException e) {
            return DataResult.error(() -> "a colour of light is written #RRGGBB, not " + text);
        }
    }

    private static ResourceLocation id(final String path) {
        return ResourceLocation.fromNamespaceAndPath(JsCore.MODID, path);
    }

    /**
     * How a block's light looks beside its level, which the game counts.
     *
     * @param colour   its colour, {@code 0xRRGGBB}
     * @param strength how strong it is beside itself, 1 for the brightest lamp; {@link #BY_LEVEL} for as its level is
     * @param glow     how big its glow is, 1 for one as big as the block's shape makes it, 0 for none
     */
    public record Shine(int colour, double strength, double glow) {

        /** The strength of a light its level says all of. */
        public static final double BY_LEVEL = -1;
        /** White, as strong as its level. */
        public static final Shine PLAIN = new Shine(LightMath.WHITE);

        private static final double MOST_STRENGTH = 2;
        private static final double MOST_GLOW = 4;
        /** As a file writes it: a colour alone, or {@code {"colour": "#A0D0FF", "strength": 0.2, "glow": 0.3}}. */
        public static final Codec<Shine> CODEC = Codec.either(COLOUR, RecordCodecBuilder.<Shine>create(instance ->
                instance.group(COLOUR.optionalFieldOf("colour", LightMath.WHITE).forGetter(Shine::colour),
                        Codec.doubleRange(0, MOST_STRENGTH).optionalFieldOf("strength").forGetter(shine ->
                                shine.strength() < 0 ? Optional.empty() : Optional.of(shine.strength())),
                        Codec.doubleRange(0, MOST_GLOW).optionalFieldOf("glow", 1.0).forGetter(Shine::glow))
                        .apply(instance, (colour, strength, glow) -> new Shine(colour, strength.orElse(BY_LEVEL),
                                glow)))).xmap(either -> either.map(Shine::new, shine -> shine), shine ->
                shine.plain() ? Either.left(shine.colour()) : Either.right(shine));

        /** Light of {@code colour} as strong as its level, its glow as big as its block. */
        public Shine(final int colour) {
            this(colour, BY_LEVEL, 1);
        }

        /** How strong it is on a block of {@code level}. */
        public double strengthAt(final int level) {
            return this.strength < 0 ? LightFall.strength(level) : this.strength;
        }

        private boolean plain() {
            return this.strength < 0 && this.glow == 1;
        }
    }

    /**
     * Light something gives of itself.
     *
     * @param level  its level, from 1 to 15
     * @param colour its colour, {@code 0xRRGGBB}
     */
    public record Glow(int level, int colour) {

        /** As a file writes it: {@code {"level": 13, "colour": "#FFF4E0"}}, the colour white if left out. */
        public static final Codec<Glow> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.intRange(1, LightMath.BRIGHTEST).fieldOf("level").forGetter(Glow::level),
                COLOUR.optionalFieldOf("colour", LightMath.WHITE).forGetter(Glow::colour))
                .apply(instance, Glow::new));
    }
}
