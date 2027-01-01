/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.model.kit;

import com.mojang.blaze3d.platform.NativeImage;
import dev.jstech.core.JsCore;
import dev.jstech.core.model.ItemRelief;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.ApiStatus;

/**
 * The pictures of items as they are in the player's resource packs, each with its layers laid one over the other in
 * their own tints, gathered on sheets of their own: what a machine's model carries on its bones and its screen shows
 * going through it, piece by piece, is drawn from them. A flat item has its picture; a whole block, its side's with its
 * top's under it; anything else (a model of its own shape, or one drawn by code) none. Each is read once, until the
 * resource packs change. On the render thread.
 */
@ApiStatus.Internal
public final class ItemPictures {

    /* The pictures of items with nothing set on them, and of the rest. */
    private static final Map<Item, Optional<Drawn>> PLAIN = new IdentityHashMap<>();
    private static final Map<Key, Optional<Drawn>> READ = new HashMap<>();
    private static final List<Sheet> SHEETS = new ArrayList<>();

    /** How many dots a sheet has to a side. */
    public static final int SHEET = 512;
    /* A picture of a pack of more dots than this is read with dots left out: pieces are drawn far smaller. */
    private static final int MOST_DOTS = 128;
    /* Clear dots between pictures, so none shows at the rim of the next. */
    private static final int GAP = 1;
    private static final long ANY_SEED = 42L;
    private static final int CHANNEL = 0xFF;
    private static final int THERE = 128;
    private static final int UNTINTED = -1;

    private ItemPictures() {
    }

    /** The picture of {@code stack}, or none for one that is neither flat nor a whole block. */
    public static Optional<Drawn> of(final ItemStack stack) {
        if (stack.isEmpty()) {
            return Optional.empty();
        }
        final DataComponentPatch set = stack.getComponentsPatch();
        if (set.isEmpty()) {
            // As most are, and asked about every frame: found by the item alone.
            Optional<Drawn> plain = PLAIN.get(stack.getItem());
            if (plain == null) {
                plain = read(stack);
                PLAIN.put(stack.getItem(), plain);
            }
            return plain;
        }
        final Key key = new Key(stack.getItem(), set);
        final Optional<Drawn> known = READ.get(key);
        if (known != null) {
            return known;
        }
        final Optional<Drawn> read = read(stack);
        READ.put(key, read);
        return read;
    }

    /** Forgets every picture, for the resource packs have loaded again. */
    public static void forget() {
        PLAIN.clear();
        READ.clear();
        SHEETS.forEach(Sheet::close);
        SHEETS.clear();
    }

    private static Optional<Drawn> read(final ItemStack stack) {
        final BakedModel model = Minecraft.getInstance().getItemRenderer().getModel(stack, null, null, 0);
        if (model.isCustomRenderer()) {
            return Optional.empty();
        }
        if (!model.isGui3d()) {
            final List<Layer> front = new ArrayList<>();
            for (final BakedModel pass : model.getRenderPasses(stack, true)) {
                layers(pass.getQuads(null, null, RandomSource.create(ANY_SEED)), Direction.SOUTH, stack, front);
            }
            return front.isEmpty() ? Optional.empty() : Optional.of(drawn(front, List.of()));
        }
        if (!(stack.getItem() instanceof BlockItem) || !wholeBlock(model)) {
            return Optional.empty();
        }
        final List<Layer> side = new ArrayList<>();
        final List<Layer> top = new ArrayList<>();
        layers(model.getQuads(null, Direction.NORTH, RandomSource.create(ANY_SEED)), Direction.NORTH, stack, side);
        layers(model.getQuads(null, Direction.UP, RandomSource.create(ANY_SEED)), Direction.UP, stack, top);
        return Optional.of(drawn(side, top));
    }

    /* Whether a block's model is a cube and nothing else: a face on each side of its block, none within it. */
    private static boolean wholeBlock(final BakedModel model) {
        for (final Direction way : Direction.values()) {
            if (model.getQuads(null, way, RandomSource.create(ANY_SEED)).isEmpty()) {
                return false;
            }
        }
        return model.getQuads(null, null, RandomSource.create(ANY_SEED)).isEmpty();
    }

    private static void layers(final List<BakedQuad> faces, final Direction way, final ItemStack stack,
                               final List<Layer> into) {
        for (final BakedQuad face : faces) {
            if (face.getDirection() != way) {
                continue;
            }
            final int tint = face.isTinted() ? Minecraft.getInstance().getItemColors().getColor(stack,
                    face.getTintIndex()) : UNTINTED;
            final Layer layer = new Layer(face.getSprite(), tint);
            if (!into.contains(layer)) {
                into.add(layer);
            }
        }
    }

    private static Drawn drawn(final List<Layer> side, final List<Layer> top) {
        int dots = 1;
        for (final Layer layer : side) {
            dots = Math.max(dots, layer.sprite().contents().width());
        }
        dots = Math.min(dots, MOST_DOTS);
        final boolean cube = !top.isEmpty();
        final int[] front = laid(side, dots);
        final Place place = room(dots, cube ? 2 * dots : dots);
        place.sheet().write(place, front, dots, 0);
        if (cube) {
            place.sheet().write(place, laid(top, dots), dots, dots);
        }
        final BitSet solid = new BitSet(dots * dots);
        for (int i = 0; i < front.length; i++) {
            solid.set(i, (front[i] >>> 24 & CHANNEL) >= THERE);
        }
        final float dot = 1.0F / SHEET;
        return new Drawn(place.sheet().location(), new ItemRelief.Picture(dots, cube, solid, place.left() * dot,
                place.top() * dot, dot), place.left(), place.top(), average(front));
    }

    /* The layers one over the other, each in its tint, as the graphics card keeps a dot: alpha, blue, green, red. */
    private static int[] laid(final List<Layer> layers, final int dots) {
        final int[] out = new int[dots * dots];
        for (final Layer layer : layers) {
            final SpriteContents from = layer.sprite().contents();
            for (int y = 0; y < dots; y++) {
                for (int x = 0; x < dots; x++) {
                    final int abgr = layer.sprite().getPixelRGBA(0, x * from.width() / dots, y * from.height() / dots);
                    out[y * dots + x] = over(out[y * dots + x], tinted(abgr, layer.tint()));
                }
            }
        }
        return out;
    }

    private static int tinted(final int abgr, final int argb) {
        if (argb == UNTINTED) {
            return abgr;
        }
        final int red = (abgr & CHANNEL) * (argb >>> 16 & CHANNEL) / CHANNEL;
        final int green = (abgr >>> 8 & CHANNEL) * (argb >>> 8 & CHANNEL) / CHANNEL;
        final int blue = (abgr >>> 16 & CHANNEL) * (argb & CHANNEL) / CHANNEL;
        return abgr & CHANNEL << 24 | blue << 16 | green << 8 | red;
    }

    private static int over(final int under, final int top) {
        final int alpha = top >>> 24 & CHANNEL;
        final int below = under >>> 24 & CHANNEL;
        if (alpha == CHANNEL || below == 0) {
            return top;
        }
        if (alpha == 0) {
            return under;
        }
        int out = Math.max(alpha, below) << 24;
        for (int shift = 0; shift < 24; shift += 8) {
            final int mixed = ((top >>> shift & CHANNEL) * alpha + (under >>> shift & CHANNEL) * (CHANNEL - alpha))
                    / CHANNEL;
            out |= mixed << shift;
        }
        return out;
    }

    /* The average of the dots that are there, {@code 0xRRGGBB}. */
    private static int average(final int[] dots) {
        long red = 0;
        long green = 0;
        long blue = 0;
        long count = 0;
        for (final int abgr : dots) {
            if ((abgr >>> 24 & CHANNEL) >= THERE) {
                red += abgr & CHANNEL;
                green += abgr >>> 8 & CHANNEL;
                blue += abgr >>> 16 & CHANNEL;
                count++;
            }
        }
        return count == 0 ? 0 : (int) (red / count) << 16 | (int) (green / count) << 8 | (int) (blue / count);
    }

    /* Room for a picture on the last sheet, or on a new one. */
    private static Place room(final int wide, final int high) {
        if (!SHEETS.isEmpty()) {
            final Place place = SHEETS.getLast().room(wide, high);
            if (place != null) {
                return place;
            }
        }
        final Sheet sheet = new Sheet(SHEETS.size());
        SHEETS.add(sheet);
        final Place place = sheet.room(wide, high);
        if (place == null) {
            throw new IllegalStateException("a picture of " + wide + " by " + high + " dots fits no sheet");
        }
        return place;
    }

    /**
     * An item's picture on its sheet.
     *
     * @param sheet   the sheet's texture
     * @param picture where on it the picture is and which of its dots are there
     * @param left    its left on the sheet, in dots
     * @param top     its top on the sheet, in dots
     * @param colour  the average of its dots, {@code 0xRRGGBB}
     */
    public record Drawn(ResourceLocation sheet, ItemRelief.Picture picture, int left, int top, int colour) {
    }

    /* An item as the player sees it: what it is and what was set on it. */
    private record Key(Item item, DataComponentPatch set) {
    }

    private record Layer(TextureAtlasSprite sprite, int tint) {
    }

    private record Place(Sheet sheet, int left, int top) {
    }

    /* One texture of pictures, filled row by row. */
    private static final class Sheet {

        private final ResourceLocation location;
        private final DynamicTexture texture = new DynamicTexture(SHEET, SHEET, true);
        private int left;
        private int top;
        private int tallest;

        private Sheet(final int number) {
            this.location = ResourceLocation.fromNamespaceAndPath(JsCore.MODID, "item_pictures/" + number);
            Minecraft.getInstance().getTextureManager().register(this.location, this.texture);
            // Cleared on the graphics card too, which hands out a texture with whatever was there.
            this.texture.upload();
        }

        private ResourceLocation location() {
            return this.location;
        }

        private Place room(final int wide, final int high) {
            if (this.left + wide > SHEET) {
                this.left = 0;
                this.top += this.tallest;
                this.tallest = 0;
            }
            if (this.left + wide > SHEET || this.top + high > SHEET) {
                return null;
            }
            final Place place = new Place(this, this.left, this.top);
            this.left += wide + GAP;
            this.tallest = Math.max(this.tallest, high + GAP);
            return place;
        }

        /* Writes a square of dots {@code down} under the top of {@code place}, here and on the graphics card. */
        private void write(final Place place, final int[] dots, final int side, final int down) {
            final NativeImage image = this.texture.getPixels();
            if (image == null) {
                return;
            }
            for (int i = 0; i < dots.length; i++) {
                image.setPixelRGBA(place.left() + i % side, place.top() + down + i / side, dots[i]);
            }
            this.texture.bind();
            image.upload(0, place.left(), place.top() + down, place.left(), place.top() + down, side, side, false,
                    false);
        }

        private void close() {
            Minecraft.getInstance().getTextureManager().release(this.location);
        }
    }
}
