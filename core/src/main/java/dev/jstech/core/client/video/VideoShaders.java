/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.video;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexSorting;
import dev.jstech.core.JsCore;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.function.Consumer;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

/**
 * The two passes that turn a picture the game drew into what a video keeps, and back, on the graphics card, which does
 * in no time what the processor would spend a good part of a frame on.
 */
final class VideoShaders {

    @Nullable
    private static ShaderInstance take;
    @Nullable
    private static ShaderInstance show;

    private VideoShaders() {
    }

    /** Hands the mod's bus what this answers, once, from the mod's constructor on a player's game. */
    static void listen(final IEventBus modBus) {
        modBus.addListener(RegisterShadersEvent.class, event -> {
            register(event, "video_take", loaded -> take = loaded);
            register(event, "video_show", loaded -> show = loaded);
        });
    }

    /** The pass that takes a picture, or null while the game's shaders are not loaded. */
    @Nullable
    static ShaderInstance take() {
        return take;
    }

    /** The pass that shows one. */
    @Nullable
    static ShaderInstance show() {
        return show;
    }

    /**
     * Fills the target bound with {@code shader}, whose textures and uniforms are set, its rows counted from the first
     * written to. The game's own projection and view are put back after.
     */
    static void fill(final ShaderInstance shader) {
        RenderSystem.backupProjectionMatrix();
        RenderSystem.setProjectionMatrix(new Matrix4f(), VertexSorting.ORTHOGRAPHIC_Z);
        RenderSystem.getModelViewStack().pushMatrix().identity();
        RenderSystem.applyModelViewMatrix();
        RenderSystem.disableBlend();
        RenderSystem.disableDepthTest();
        RenderSystem.disableCull();
        RenderSystem.setShader(() -> shader);
        final BufferBuilder quad = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,
                DefaultVertexFormat.POSITION_TEX);
        quad.addVertex(-1.0F, -1.0F, 0.0F).setUv(0.0F, 0.0F);
        quad.addVertex(1.0F, -1.0F, 0.0F).setUv(1.0F, 0.0F);
        quad.addVertex(1.0F, 1.0F, 0.0F).setUv(1.0F, 1.0F);
        quad.addVertex(-1.0F, 1.0F, 0.0F).setUv(0.0F, 1.0F);
        BufferUploader.drawWithShader(quad.buildOrThrow());
        RenderSystem.enableCull();
        RenderSystem.enableDepthTest();
        RenderSystem.enableBlend();
        RenderSystem.getModelViewStack().popMatrix();
        RenderSystem.applyModelViewMatrix();
        RenderSystem.restoreProjectionMatrix();
    }

    private static void register(final RegisterShadersEvent event, final String name,
                                 final Consumer<ShaderInstance> loaded) {
        try {
            event.registerShader(new ShaderInstance(event.getResourceProvider(),
                    ResourceLocation.fromNamespaceAndPath(JsCore.MODID, name), DefaultVertexFormat.POSITION_TEX),
                    loaded);
        } catch (final IOException missing) {
            throw new UncheckedIOException(missing);
        }
    }
}
