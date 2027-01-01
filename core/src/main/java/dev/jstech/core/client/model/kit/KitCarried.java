/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.model.kit;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.jstech.core.model.BakedGeometry;
import dev.jstech.core.model.ItemPiece;
import dev.jstech.core.model.ItemRelief;
import dev.jstech.core.model.ModelBone;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * The items a model carries on its bones: a faceless bone named {@code <anything>_item_<channel>} is where the item of
 * that channel is drawn, at the bone's place, turn and size, and one ending in {@code _cut1} to {@code _cut3} or
 * {@code _bit1} to {@code _bit4} only that piece of it. What a thing carries now is one more model of the same bones,
 * shared by every thing that carries the same, so it is drawn with its bones' pose the way its own faces are.
 */
final class KitCarried {

    /* A carrier's models by what is on them, in the order of its channels. */
    private static final Map<KitModel, Carrier> CARRIERS = new IdentityHashMap<>();
    /* How a bone that is a place for an item is named. */
    private static final Pattern PLACE = Pattern.compile("(?:^|_)item_([a-z]+?)(?:_((?:cut|bit)\\d))?$");
    /* So many loads of one model are kept at once; past them, all are laid anew as they are seen. */
    private static final int MOST_LOADS = 64;
    /* A bone shrunk to nothing carries nothing; and how large one drawn in place of a piece is. */
    private static final float SHRUNK = 1.0e-9F;
    private static final float PIECE = 0.5F;

    private KitCarried() {
    }

    /** Whether the bone named {@code bone} is a place where an item is drawn. */
    static boolean isPlace(final String bone) {
        return PLACE.matcher(bone).find();
    }

    /** What {@code model}'s bones carry now, {@code at} saying what each channel holds. */
    static Carried of(final KitModel model, final Function<String, ItemStack> at) {
        final Carrier carrier = CARRIERS.computeIfAbsent(model, KitCarried::carrier);
        if (carrier.places().isEmpty()) {
            return Carried.NOTHING;
        }
        final ItemPictures.Drawn[] drawn = new ItemPictures.Drawn[carrier.channels().size()];
        ItemStack[] odd = null;
        boolean anything = false;
        for (int i = 0; i < drawn.length; i++) {
            final ItemStack stack = at.apply(carrier.channels().get(i));
            drawn[i] = ItemPictures.of(stack).orElse(null);
            anything |= drawn[i] != null;
            if (drawn[i] == null && !stack.isEmpty()) {
                odd = odd == null ? new ItemStack[drawn.length] : odd;
                odd[i] = stack;
            }
        }
        return new Carried(anything ? laid(model, carrier, new Load(drawn)) : null, odd, carrier.places());
    }

    /* The model of that load on those bones, laid the first time anything carries it. */
    private static KitModel laid(final KitModel model, final Carrier carrier, final Load load) {
        final KitModel known = carrier.loads().get(load);
        if (known != null) {
            return known;
        }
        if (carrier.loads().size() >= MOST_LOADS) {
            carrier.loads().values().forEach(KitCarried::letGo);
            carrier.loads().clear();
        }
        final KitModel made = lay(model, carrier, load.drawn());
        carrier.loads().put(load, made);
        return made;
    }

    /**
     * Draws the items {@code instance} carries that have no picture of their own (one of its own shape, or drawn by
     * code) as the game draws them: whole where the whole goes, and smaller in place of the first of its pieces.
     */
    static void drawOdd(final KitInstance instance, final Carried carried, final PoseStack poses,
                        final MultiBufferSource buffers, final int light, final int overlay,
                        @Nullable final Level level) {
        if (carried.odd() == null) {
            return;
        }
        final float size = KitRenderer.PIXEL * instance.model().scale();
        for (final Place place : carried.places()) {
            final boolean whole = place.piece() == ItemPiece.WHOLE;
            final ItemStack stack = carried.odd()[place.channel()];
            if (stack == null || !whole && place.piece() != ItemPiece.CUT_1 && place.piece() != ItemPiece.BIT_1
                    || Math.abs(instance.world()[place.bone()].determinant()) < SHRUNK) {
                continue;
            }
            poses.pushPose();
            poses.scale(size, size, size);
            poses.mulPose(instance.world()[place.bone()]);
            final float back = (whole ? 1.0F : PIECE) / size;
            poses.scale(back, back, back);
            Minecraft.getInstance().getItemRenderer().renderStatic(stack, ItemDisplayContext.FIXED, light, overlay,
                    poses, buffers, level, place.bone());
            poses.popPose();
        }
    }

    /** Forgets every model, as the models or the items' pictures are read again. On the render thread. */
    static void forget() {
        CARRIERS.values().forEach(carrier -> carrier.loads().values().forEach(KitCarried::letGo));
        CARRIERS.clear();
    }

    private static void letGo(final KitModel model) {
        KitInstancing.forget(model);
        KitPosed.forget(model);
    }

    private static Carrier carrier(final KitModel model) {
        final List<String> channels = new ArrayList<>();
        final List<Place> places = new ArrayList<>();
        final List<ModelBone> bones = model.data().bones();
        for (int bone = 0; bone < bones.size(); bone++) {
            final Matcher named = PLACE.matcher(bones.get(bone).name());
            if (!named.find()) {
                continue;
            }
            if (!channels.contains(named.group(1))) {
                channels.add(named.group(1));
            }
            places.add(new Place(bone, channels.indexOf(named.group(1)),
                    ItemPiece.named(named.group(2) == null ? "" : named.group(2)).orElse(ItemPiece.WHOLE)));
        }
        return new Carrier(List.copyOf(channels), List.copyOf(places), new HashMap<>());
    }

    private static KitModel lay(final KitModel model, final Carrier carrier, final ItemPictures.Drawn[] load) {
        final List<ResourceLocation> sheets = new ArrayList<>();
        final List<List<BakedGeometry.Part>> parts = new ArrayList<>();
        for (int bone = 0; bone < model.data().bones().size(); bone++) {
            parts.add(List.of());
        }
        final Map<Shape, float[]> shapes = new HashMap<>();
        for (final Place place : carrier.places()) {
            final ItemPictures.@Nullable Drawn drawn = load[place.channel()];
            if (drawn == null) {
                continue;
            }
            if (!sheets.contains(drawn.sheet())) {
                sheets.add(drawn.sheet());
            }
            final float[] corners = shapes.computeIfAbsent(new Shape(place.channel(), place.piece()),
                    shape -> ItemRelief.of(drawn.picture(), shape.piece()));
            parts.set(place.bone(), List.of(new BakedGeometry.Part(sheets.indexOf(drawn.sheet()), false, corners)));
        }
        return KitStills.made(model, model.data().bones(), parts, sheets);
    }

    /**
     * What a model carries now.
     *
     * @param model  the items with a picture, as one more model of its bones, or none
     * @param odd    those without one, by their channels, or none at all
     * @param places where its items go
     */
    record Carried(@Nullable KitModel model, ItemStack @Nullable [] odd, List<Place> places) {

        /** Nothing. */
        static final Carried NOTHING = new Carried(null, null, List.of());
    }

    /* A bone that is a place for an item: which channel's, and which piece of it. */
    record Place(int bone, int channel, ItemPiece piece) {
    }

    private record Shape(int channel, ItemPiece piece) {
    }

    /* A model's places, the channels they are of, and the models laid for what they have carried. */
    private record Carrier(List<String> channels, List<Place> places, Map<Load, KitModel> loads) {
    }

    /* The pictures on each channel, told apart by which pictures they are. */
    private record Load(ItemPictures.@Nullable Drawn[] drawn) {

        @Override
        public boolean equals(final Object other) {
            if (!(other instanceof Load load) || load.drawn.length != this.drawn.length) {
                return false;
            }
            for (int i = 0; i < this.drawn.length; i++) {
                if (this.drawn[i] != load.drawn[i]) {
                    return false;
                }
            }
            return true;
        }

        @Override
        public int hashCode() {
            return Arrays.stream(this.drawn).mapToInt(System::identityHashCode).reduce(1,
                    (all, one) -> all * 31 + one);
        }
    }
}
