/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import com.mojang.logging.LogUtils;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

/**
 * The game's block atlas holds none of the art the series' models are painted with: each of those pictures is a
 * texture of its own, and stitched into the atlas besides it took the graphics card's memory for nothing, up to more
 * than some cards can hold. What a block or an item is drawn from stays in it.
 */
public final class ModelArtClientTests {

    private static final Logger LOGGER = LogUtils.getLogger();
    /* The folders of model art, their particles aside, which the game does take from the atlas. */
    private static final Pattern MODEL_ART = Pattern.compile("^(jsc:block/(asic|computer|disc_tower|dock|mainframe"
            + "|media_drive|mining_computer|part|pattern_encoder|portable|printer|printer_3d|rack|scanner|vinyl"
            + "|wireless)|jsindustrial:block/(computer|part))/(?!.*_particle$)");
    private static final List<ResourceLocation> STILL_THERE = List.of(sprite("block/rack_particle"),
            sprite("block/computer/legacy_particle"), sprite("block/chain/machine/machine_casing"));

    private ModelArtClientTests() {
    }

    @ClientTest(timeoutTicks = 100)
    public static void blockAtlas_holdsNoModelArt(final ClientTestContext ctx) {
        ctx.then(0, () -> {
            final TextureAtlas atlas = ctx.mc().getModelManager().getAtlas(TextureAtlas.LOCATION_BLOCKS);
            final List<ResourceLocation> art = new ArrayList<>();
            long pixels = 0;
            for (final TextureAtlasSprite sprite : atlas.getTextures().values()) {
                pixels += (long) sprite.contents().width() * sprite.contents().height();
                if (MODEL_ART.matcher(sprite.contents().name().toString()).find()) {
                    art.add(sprite.contents().name());
                }
            }
            LOGGER.info("[ATLAS] the block atlas holds {} sprites of {} million pixels", atlas.getTextures().size(),
                    pixels / 1_000_000);
            ctx.assertTrue(art.isEmpty(), art.size() + " pictures of models are in the block atlas, as "
                    + (art.isEmpty() ? "none" : art.getFirst()));
            for (final ResourceLocation kept : STILL_THERE) {
                ctx.assertTrue(atlas.getTextures().containsKey(kept), kept + " is what the game draws from");
            }
        });
    }

    private static ResourceLocation sprite(final String path) {
        return ResourceLocation.fromNamespaceAndPath("jsc", path);
    }
}
