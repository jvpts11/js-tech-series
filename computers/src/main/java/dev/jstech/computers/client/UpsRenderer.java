/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.jstech.computers.ComputingLooks;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.UpsBlockEntity;
import dev.jstech.computers.power.UpsGauge;
import dev.jstech.computers.power.UpsReading;
import dev.jstech.computers.power.UpsTexts;
import dev.jstech.core.client.model.kit.IKitDriver;
import dev.jstech.core.client.model.kit.IKitExtras;
import dev.jstech.core.client.model.kit.KitBlockEntityRenderer;
import dev.jstech.core.client.model.kit.KitInstance;
import dev.jstech.core.model.ModelAnimator;
import dev.jstech.core.model.ModelBone;
import dev.jstech.core.model.ModelData;
import dev.jstech.core.model.ModelPose;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Draws an MF PowerGuard as the UPS of its era, how it stands on its front: the green lamp while the line carries the
 * load, blinking in bypass as a real one warns of an overload; the amber one while the battery carries it; the red one
 * that asks for a new battery once the battery is near its end; and its gauge, how full the battery is, in the way of
 * its age: a needle on the Vintage's meter, a column or a row of lights on the others, lit from the lowest, the next
 * one blinking while the battery charges, with its percent written on the glass of those that have one.
 */
@PaletteHolder
public final class UpsRenderer implements IKitDriver<UpsBlockEntity>, IKitExtras<UpsBlockEntity> {

    /** The percent on the glass. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "block/ups",
            new Colours(0xFFDDF6F4));
    private static final ModelFacts<Gauge> GAUGES = new ModelFacts<>(Gauge::of);
    private static final String LIGHT = "gauge_";
    private static final String NEEDLE = "needle";
    private static final String PERCENT = "percent";
    private static final float PIXEL = 1.0F / 16.0F;
    /* How tall the percent's letters stand on the glass, in blocks a pixel of the font. */
    private static final float WORDS = 0.35F * PIXEL;
    private static final float HALF_LINE = 4.0F;

    private UpsRenderer() {
    }

    /** The renderer of the MF PowerGuards. */
    public static BlockEntityRenderer<UpsBlockEntity> create(final BlockEntityRendererProvider.Context context) {
        final UpsRenderer drawn = new UpsRenderer();
        return KitBlockEntityRenderer.<UpsBlockEntity>look(ComputingLooks.UPS).driver(drawn).extras(drawn).build();
    }

    /* Nothing on it plays by itself: its lamps and its gauge are bones shown, hidden and turned. */
    @Override
    public void drive(final UpsBlockEntity ups, final ModelAnimator animator, final double seconds) {
    }

    @Override
    public void move(final UpsBlockEntity ups, final ModelPose pose, final double seconds) {
        final UpsReading reading = ups.reading();
        final UpsReading.Mode mode = reading.mode();
        final boolean blink = DeviceLamps.blinkLit(ups.getLevel());
        final boolean line = mode == UpsReading.Mode.ON_LINE || mode == UpsReading.Mode.BYPASS && blink;
        DeviceLamps.show(pose, ComputingLooks.UPS_LINE_LAMP, line);
        DeviceLamps.show(pose, ComputingLooks.UPS_BATTERY_LAMP, mode == UpsReading.Mode.ON_BATTERY);
        DeviceLamps.show(pose, ComputingLooks.UPS_REPLACE_LAMP, reading.nearEnd());
        final Gauge gauge = GAUGES.of(pose.model());
        final int lit = UpsGauge.lit(reading.permille(), gauge.lights().length);
        final boolean charging = mode == UpsReading.Mode.ON_LINE && reading.percent() < UpsGauge.FULL_PERCENT;
        for (int i = 0; i < gauge.lights().length; i++) {
            pose.setHidden(gauge.lights()[i], i >= lit && !(charging && i == lit && blink));
        }
        if (gauge.needle() >= 0) {
            pose.addEuler(gauge.needle(), 0, 0, UpsGauge.needle(reading.permille()));
        }
    }

    @Override
    public boolean movesBones() {
        return true;
    }

    /* The percent on the glass, where its model marks the place. */
    @Override
    public void draw(final UpsBlockEntity ups, final KitInstance instance, final PoseStack poses,
                     final MultiBufferSource buffers, final int light, final int overlay, final float partialTick) {
        final Gauge gauge = GAUGES.of(instance.model().data());
        if (gauge.percent() == null || !ups.reading().present()) {
            return;
        }
        final Font font = Minecraft.getInstance().font;
        final String text = GameText.resolve(UpsTexts.PERCENT.with(ups.reading().percent()));
        poses.pushPose();
        poses.translate(gauge.percent().x() * PIXEL, gauge.percent().y() * PIXEL, gauge.percent().z() * PIXEL);
        poses.mulPose(Axis.YP.rotationDegrees(180));
        poses.scale(WORDS, -WORDS, WORDS);
        final Matrix4f at = poses.last().pose();
        font.drawInBatch(text, -font.width(text) / 2.0F, -HALF_LINE, PALETTE.get().percent(), false, at, buffers,
                Font.DisplayMode.POLYGON_OFFSET, 0, LightTexture.FULL_BRIGHT);
        poses.popPose();
    }

    /** The percent on the glass. */
    private record Colours(int percent) {
    }

    /**
     * What a UPS's model shows its charge with, worked out once from its bones: its lights from the lowest, its needle
     * (-1 for none), and where its percent is written, in the model's pixels (none on one with no glass).
     */
    private record Gauge(int[] lights, int needle, @Nullable Vector3f percent) {

        static Gauge of(final ModelData model) {
            final List<ModelBone> bones = model.bones();
            final List<Integer> lights = new ArrayList<>();
            int needle = -1;
            Vector3f percent = null;
            for (int i = 0; i < bones.size(); i++) {
                final String name = bones.get(i).name();
                if (name.startsWith(LIGHT)) {
                    lights.add(i);
                } else if (name.equals(NEEDLE)) {
                    needle = i;
                } else if (name.equals(PERCENT)) {
                    percent = new Vector3f(bones.get(i).pivot());
                }
            }
            lights.sort((a, b) -> Integer.compare(number(bones.get(a).name()), number(bones.get(b).name())));
            return new Gauge(lights.stream().mapToInt(Integer::intValue).toArray(), needle, percent);
        }

        private static int number(final String light) {
            return Integer.parseInt(light.substring(LIGHT.length()));
        }
    }
}
