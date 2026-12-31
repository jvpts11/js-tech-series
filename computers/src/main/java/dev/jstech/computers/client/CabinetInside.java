/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.hardware.DiskSpec;
import dev.jstech.computers.hardware.PsuSpec;
import dev.jstech.computers.item.HardwareTooltip;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.core.client.model.kit.IKitDriver;
import dev.jstech.core.client.model.kit.KitAnimations;
import dev.jstech.core.client.model.kit.KitClock;
import dev.jstech.core.client.model.kit.KitInstance;
import dev.jstech.core.client.model.kit.KitRenderer;
import dev.jstech.core.model.IAnimationListener;
import dev.jstech.core.model.ModelDefinition;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

/**
 * What stands inside an open cabinet round the player's parts, the plates, the cages, the cables and the covers of its
 * empty places, drawn by a model of its own beside the cabinet's: {@code inside_<cabinet>} in the folder of its
 * pictures. Drawn only while the cabinet is open, so a closed one costs nothing. And what is written there of the parts
 * that are in: a disk's size on its sled's label, a supply's watts on its front.
 */
@PaletteHolder
final class CabinetInside {

    /** The way a label on a cabinet's front stands: read from the north, its letters upright. */
    static final Matrix4f FRONT = facing(-1, 0, 0, 0, -1, 0, 0, 0, -1);
    /** The way a label lying on a supply stands: read from above, along the machine to its back. */
    static final Matrix4f LYING = facing(0, 0, 1, -1, 0, 0, 0, 1, 0);

    /** The letters on a disk's white label, on the dark front of a supply and on an older one's light front. */
    private static final Palette<Words> WORDS = Palettes.declare(JsComputers.MODID, "block/cabinet_inside",
            new Words(0xFF101216, 0xFFF0A63A, 0xFF22252A));
    private static final Beside INSIDE = Beside.named("inside");
    private static final String MODELS = "geo/";
    private static final String MODEL_END = ".geo.json";
    /* A dot of a letter, in blocks: a line too long for its place is written narrower, never lower. */
    private static final float LETTER = 1.4f / 8.0f / 16.0f;

    private CabinetInside() {
    }

    /** What is written inside: on a disk's label, on a supply's front, and on a supply's up to the Legacy. */
    record Words(int disk, int supply, int oldSupply) {
    }

    /**
     * A kind of model that stands beside a cabinet's own, named {@code <name>_<cabinet>} in the folder of its pictures,
     * and the files found of it so far, by the cabinet's own model.
     */
    record Beside(String name, Map<ResourceLocation, Files> found) {

        static Beside named(final String name) {
            return new Beside(name, new HashMap<>());
        }

        /**
         * The model beside {@code model}, painted with {@code texture}, as {@code driver} poses it for {@code cabinet}
         * this frame, not drawn yet; null for a cabinet with none.
         */
        <T extends BlockEntity> @Nullable KitInstance posed(final T cabinet, final ResourceLocation model,
                                                            final ResourceLocation texture,
                                                            final IKitDriver<T> driver, final float partialTick) {
            final Files files = found.computeIfAbsent(model, of -> Files.beside(of, texture, name));
            final PartModels.@Nullable Part part = PartModels.from(files.geo(), files.texture());
            if (part == null) {
                return null;
            }
            final KitInstance instance = KitAnimations.part(cabinet, name, part.model());
            instance.animate(KitClock.frame(), KitClock.seconds(partialTick), driver, cabinet,
                    IAnimationListener.NONE);
            return instance;
        }
    }

    /** A model and its picture. */
    record Files(ResourceLocation geo, ResourceLocation texture) {

        /* Those called {@code kind}_<name>, geo and picture, in the folder a cabinet's pictures are in. */
        static Files beside(final ResourceLocation model, final ResourceLocation texture, final String kind) {
            final String name = kind + '_' + model.getPath().substring(MODELS.length(),
                    model.getPath().length() - MODEL_END.length());
            final String pictures = texture.getPath().substring(0, texture.getPath().lastIndexOf('/') + 1);
            final String folder = pictures.substring(pictures.lastIndexOf('/', pictures.length() - 2) + 1);
            return new Files(model.withPath(MODELS + folder + name + MODEL_END),
                    texture.withPath(pictures + name + ".png"));
        }
    }

    static Words words() {
        return WORDS.get();
    }

    /**
     * Draws the inside of {@code cabinet}, whose own model is {@code model} painted with {@code texture}, where
     * {@code poses} stands, {@code driver} showing what goes with its parts; what was drawn, for what is written on it,
     * or null for a cabinet with no such model.
     */
    static <T extends BlockEntity> @Nullable KitInstance draw(final T cabinet, final ResourceLocation model,
                                                              final ResourceLocation texture,
                                                              final IKitDriver<T> driver, final PoseStack poses,
                                                              final MultiBufferSource buffers, final int light,
                                                              final int overlay, final float partialTick) {
        final KitInstance inside = INSIDE.posed(cabinet, model, texture, driver, partialTick);
        if (inside != null) {
            lay(inside, cabinet, poses, buffers, light, overlay);
        }
        return inside;
    }

    /** Draws {@code instance}, posed for this frame, where {@code poses} stands. */
    static void lay(final KitInstance instance, final BlockEntity cabinet, final PoseStack poses,
                    final MultiBufferSource buffers, final int light, final int overlay) {
        KitRenderer.draw(instance, ModelDefinition.Variant.NONE, cabinet, poses, buffers, light, overlay, null,
                cabinet.getLevel(), true);
    }

    /** The size of the disk {@code item} at the bone {@code at}, no wider than {@code room} blocks. */
    static void disk(final KitInstance on, final String at, @Nullable final ResourceLocation item, final float room,
                     final PoseStack poses, final MultiBufferSource buffers, final int light) {
        final DiskSpec disk = item == null ? null : HardwareRegistry.disk(stack(item));
        if (disk != null) {
            // Its unit against the number, as a disk's label writes it: 4TB, 500GB.
            write(on, at, DiskSpec.sizeLabel(disk.capacityMb()).replace(" ", ""), room, FRONT, words().disk(), poses,
                    buffers, light);
        }
    }

    /** The watts of the supply {@code item} at the bone {@code at}, standing {@code way}, in {@code colour}. */
    static void supply(final KitInstance on, final String at, @Nullable final ResourceLocation item, final float room,
                       final Matrix4f way, final int colour, final PoseStack poses, final MultiBufferSource buffers,
                       final int light) {
        final PsuSpec supply = item == null ? null : HardwareRegistry.psu(stack(item));
        if (supply != null) {
            write(on, at, GameText.resolve(HardwareTooltip.WATTS.with(supply.wattage())), room, way, colour, poses,
                    buffers, light);
        }
    }

    /* Words in the middle of the bone {@code at}, standing {@code way}, no wider than {@code room} blocks. */
    private static void write(final KitInstance on, final String at, final String words, final float room,
                              final Matrix4f way, final int colour, final PoseStack poses,
                              final MultiBufferSource buffers, final int light) {
        final Font font = Minecraft.getInstance().font;
        poses.pushPose();
        if (KitRenderer.toBone(on, at, poses)) {
            poses.mulPose(way);
            final int wide = Math.max(1, font.width(words));
            poses.scale(Math.min(LETTER, room / wide), LETTER, LETTER);
            font.drawInBatch(words, -wide / 2.0F, -font.lineHeight / 2.0F, colour, false, poses.last().pose(), buffers,
                    Font.DisplayMode.POLYGON_OFFSET, 0, light);
        }
        poses.popPose();
    }

    private static ItemStack stack(final ResourceLocation item) {
        return new ItemStack(BuiltInRegistries.ITEM.get(item));
    }

    /* Letters running along the first direction, their feet toward the second, seen from the third. */
    private static Matrix4f facing(final float alongX, final float alongY, final float alongZ, final float downX,
                                   final float downY, final float downZ, final float fromX, final float fromY,
                                   final float fromZ) {
        return new Matrix4f(alongX, alongY, alongZ, 0, downX, downY, downZ, 0, fromX, fromY, fromZ, 0, 0, 0, 0, 1);
    }
}
