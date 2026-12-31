/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.light;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderType;

/**
 * The layers light's glow is drawn in, writing no depth so glows over glows add. Coloured corners and no picture, so
 * no shader's cut-off of faint pixels shows an edge where a glow fades out.
 */
public final class LightRenderTypes extends RenderType {

    private static final int BUFFER = 1536;
    /*
     * Light laid over a picture as light is seen over it: as much as the picture leaves dark, so a glow over a bright
     * wall never burns it white. The corners' colours come already as strong as the glow is there.
     */
    private static final TransparencyStateShard SCREEN = new TransparencyStateShard("jscore_light_screen", () -> {
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE_MINUS_DST_COLOR, GlStateManager.DestFactor.ONE);
    }, () -> {
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
    });
    /** Glow in the world, light added and hidden behind walls: the shafts of spotlights. */
    public static final RenderType GLOW = create("jscore_light_glow", DefaultVertexFormat.POSITION_COLOR,
            VertexFormat.Mode.QUADS, BUFFER, false, true, CompositeState.builder()
                    .setShaderState(POSITION_COLOR_SHADER)
                    .setTransparencyState(LIGHTNING_TRANSPARENCY)
                    .setWriteMaskState(COLOR_WRITE)
                    .setCullState(NO_CULL)
                    .setDepthTestState(LEQUAL_DEPTH_TEST)
                    .createCompositeState(false));
    /** The glow about a lamp, which what stands before the lamp hides. */
    public static final RenderType HALO = halo("jscore_light_halo", LEQUAL_DEPTH_TEST);
    /**
     * The glow about a lamp seen through water or stained glass, which the game draws as if nothing were behind them:
     * hidden by nothing drawn, and fainter by as much of the lamp as is out of sight.
     */
    public static final RenderType VEILED = halo("jscore_light_halo_veiled", NO_DEPTH_TEST);

    /* Never made: the class only reaches the game's render states, which only a render type may. */
    private LightRenderTypes() {
        super("jscore_light", DefaultVertexFormat.POSITION, VertexFormat.Mode.QUADS, 0, false, false, () -> { },
                () -> { });
    }

    private static RenderType halo(final String name, final DepthTestStateShard depth) {
        return create(name, DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS, BUFFER, false, true,
                CompositeState.builder()
                        .setShaderState(POSITION_COLOR_SHADER)
                        .setTransparencyState(SCREEN)
                        .setWriteMaskState(COLOR_WRITE)
                        .setCullState(NO_CULL)
                        .setDepthTestState(depth)
                        .createCompositeState(false));
    }
}
