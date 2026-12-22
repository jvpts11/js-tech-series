/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import com.mojang.blaze3d.platform.NativeImage;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.operation.payload.portable.PortableActionPayload;
import dev.jstech.computers.operation.payload.portable.PortableActionPayload.Action;
import dev.jstech.computers.operation.payload.portable.PortableAppPicturePayload;
import dev.jstech.computers.os.fs.PixImage;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * The pictures the apps made by players show (computers/docs/design/wireless.md): those they brought in their
 * packages, each asked of the server the first time a screen shows it and kept as a texture, and those of the
 * device's gallery. All of them are let go when the player leaves the world.
 */
final class OwnPictures {

    /** What a picture of the device's gallery goes by in an app, its number after it. */
    static final String PHOTO = "photo:";

    /* What each is, by its app and its file; empty for one on its way, or that its app never brought. */
    private static final Map<PictureOf, Optional<Made>> KEPT = new HashMap<>();
    private static long nextTexture;

    private OwnPictures() {
    }

    /** A picture came. */
    static void take(final PortableAppPicturePayload told) {
        final PixImage image = PixImage.decode(told.picture());
        put(new PictureOf(told.app(), told.file()), image == null ? Optional.empty() : Optional.of(made(image)));
    }

    /** The app {@code app} of an emulator comes with {@code pictures}, by their files' names, and no others. */
    static void bring(final String app, final Map<String, String> pictures) {
        forget(app);
        pictures.forEach((file, written) -> {
            final PixImage image = PixImage.decode(written);
            put(new PictureOf(app, file), image == null ? Optional.empty() : Optional.of(made(image)));
        });
    }

    /** Draws the picture {@code path} of the app {@code app} of {@code device}, whole, in the middle of a place. */
    static void draw(final MobileCanvas c, final UUID device, final String app, final String path, final float x,
                     final float y, final float w, final float h) {
        if (path.startsWith(PHOTO)) {
            final ResourceLocation photo = photo(device, path.substring(PHOTO.length()));
            if (photo != null) {
                fitted(c, new Made(photo, GalleryTextures.WIDTH, GalleryTextures.HEIGHT), x, y, w, h);
            }
            return;
        }
        final PictureOf which = new PictureOf(app, path.substring(path.lastIndexOf('/') + 1));
        final Optional<Made> known = KEPT.get(which);
        if (known == null) {
            KEPT.put(which, Optional.empty());
            PacketDistributor.sendToServer(PortableActionPayload.texted(device, Action.OWN_PICTURE, app, which.file(),
                    0L));
        } else {
            known.ifPresent(made -> fitted(c, made, x, y, w, h));
        }
    }

    /** The app {@code app} was put on a device anew: its pictures are asked for again. */
    static void forget(final String app) {
        KEPT.entrySet().removeIf(entry -> {
            if (!entry.getKey().app().equals(app)) {
                return false;
            }
            entry.getValue().ifPresent(OwnPictures::release);
            return true;
        });
    }

    /** Lets every texture go. */
    static void clear() {
        KEPT.values().forEach(made -> made.ifPresent(OwnPictures::release));
        KEPT.clear();
    }

    private static void put(final PictureOf which, final Optional<Made> made) {
        final Optional<Made> before = KEPT.put(which, made);
        if (before != null) {
            before.ifPresent(OwnPictures::release);
        }
    }

    @Nullable
    private static ResourceLocation photo(final UUID device, final String number) {
        try {
            return GalleryTextures.of(device, Integer.parseInt(number));
        } catch (final NumberFormatException noNumber) {
            return null;
        }
    }

    private static Made made(final PixImage image) {
        final NativeImage texels = new NativeImage(image.width(), image.height(), false);
        for (int y = 0; y < image.height(); y++) {
            for (int x = 0; x < image.width(); x++) {
                final int index = image.get(x, y);
                texels.setPixelRGBA(x, y, PixImage.isTransparent(index) ? 0
                        : FastColor.ABGR32.fromArgb32(PixImage.colourOf(index)));
            }
        }
        final ResourceLocation id = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
                "phone_app_picture/" + nextTexture++);
        Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(texels));
        return new Made(id, image.width(), image.height());
    }

    private static void fitted(final MobileCanvas c, final Made made, final float x, final float y, final float w,
                               final float h) {
        final float scale = Math.min(w / made.width(), h / made.height());
        final float wide = made.width() * scale;
        final float tall = made.height() * scale;
        c.picture(made.texture(), made.width(), made.height(), x + (w - wide) / 2, y + (h - tall) / 2, wide, tall);
    }

    private static void release(final Made made) {
        Minecraft.getInstance().getTextureManager().release(made.texture());
    }

    /* A picture of an app, by its file's name. */
    private record PictureOf(String app, String file) {
    }

    /* A picture as a texture, and how large it is in texels. */
    private record Made(ResourceLocation texture, int width, int height) {
    }
}
