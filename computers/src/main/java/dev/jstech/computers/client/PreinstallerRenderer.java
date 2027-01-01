/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import com.google.gson.JsonObject;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.chain.machine.ChainMachine;
import dev.jstech.computers.chain.machine.ChainMachineBlockEntity;
import dev.jstech.computers.chain.machine.PreinstallerBlockEntity;
import dev.jstech.computers.chain.machine.PreinstallerTexts;
import dev.jstech.computers.chain.machine.Preinstalls;
import dev.jstech.computers.client.chain.ChainMachineRenderer;
import dev.jstech.computers.client.chain.ChainRigs;
import dev.jstech.computers.client.chain.JobPlaces;
import dev.jstech.computers.client.chain.JobWork;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.core.client.model.kit.IKitDriver;
import dev.jstech.core.client.model.kit.IKitExtras;
import dev.jstech.core.client.model.kit.KitBlockEntityRenderer;
import dev.jstech.core.client.model.kit.KitInstance;
import dev.jstech.core.model.JobClock.Moment;
import dev.jstech.core.model.ModelAnimator;
import dev.jstech.core.model.WorkStages.Stage;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/**
 * Draws the formed Preinstaller from its terminal (computers/docs/design/survival.md), as its approved mock draws it:
 * an arm takes the system's disc off the stack to the reader, the computer comes out through its gate of light and
 * docks while the firmware and then the system are written, shown as a hologram, and goes back in; a loose board comes
 * up on its nest under the pins, and a loose disk up into the dock. Its model moves all of it, by how far the job has
 * gone; what it works on is the mod's own model of it, carried by the model's place for it, the computer with its parts
 * drawn as the small computers are; and its console's screen shows the job, the firmware's bar in amber and the
 * system's in green, and DONE.
 */
@PaletteHolder
public final class PreinstallerRenderer implements IKitDriver<ChainMachineBlockEntity>,
        IKitExtras<ChainMachineBlockEntity> {

    /** The console's screen: the job's word, DONE, the bars' words in use and not, the bars' track and the bars. */
    public static final Palette<Screen> SCREEN = Palettes.declare(JsComputers.MODID, "machine/preinstaller_screen",
            new Screen(0xFF39D6C4, 0xFF5FE07A, 0xFF7D8A9C, 0xFF3C424C, 0xFF1C222C, 0xFFF0B23A, 0xFF5FE07A));
    private static final String MACHINE = "preinstaller";
    private static final float SIXTEENTH = 1F / 16F;
    private static final float PIXELS = 16F;
    /* Where a loose board's foot stands on its nest up under the pins, and a loose disk's in the dock, in blocks. */
    private static final Vector3fc BOARD_AT = new Vector3f(1.0F, 0.6625F, 0.90625F);
    private static final Vector3fc DISK_AT = new Vector3f(-0.125F, 0.71875F, 0.5625F);
    /*
     * A font pixel on the console's face, in sixteenths, as the mock sets its words (three quarters of a texel at
     * eight texels a sixteenth); how far out of the face the screen is drawn, and its words over its bars.
     */
    private static final float WORDS = 0.09375F;
    private static final float OUT = 0.12F;
    private static final float ABOVE = 0.01F;

    private PreinstallerRenderer() {
    }

    /** The renderer of the Preinstaller's terminal. */
    public static BlockEntityRenderer<ChainMachineBlockEntity> create(final ChainMachine machine) {
        final PreinstallerRenderer drawn = new PreinstallerRenderer();
        return KitBlockEntityRenderer.<ChainMachineBlockEntity>formedOnly(machine.modelId())
                .driver(drawn).extras(drawn).mostlyStill(ChainMachineRenderer::moving, terminal -> 0).build();
    }

    @Override
    public void drive(final ChainMachineBlockEntity terminal, final ModelAnimator animator, final double seconds) {
        JobWork.of(terminal).animate(animator, ChainRigs.of(MACHINE), seconds);
    }

    /* What it works on, where its model has brought it, and its console's screen. */
    @Override
    public void draw(final ChainMachineBlockEntity terminal, final KitInstance instance, final PoseStack poses,
                     final MultiBufferSource buffers, final int light, final int overlay, final float partialTick) {
        final JsonObject rig = ChainRigs.of(MACHINE);
        if (!(terminal instanceof PreinstallerBlockEntity preinstaller) || !rig.has("screen")) {
            return;
        }
        final Moment now = JobWork.of(terminal).moment();
        final ItemStack work = preinstaller.working();
        if (now.stage() != Stage.REST && !work.isEmpty()) {
            final String place = switch (preinstaller.station()) {
                case CRADLE -> "computer";
                case BOARD_FIXTURE -> "board";
                case DISK_DOCK -> "disk";
            };
            final Matrix4f moved = JobPlaces.moved(instance, place, preinstaller.service());
            if (moved != null) {
                poses.pushPose();
                poses.mulPose(moved);
                switch (preinstaller.station()) {
                    case CRADLE -> computer(terminal, JobPlaces.at(instance, place, preinstaller.service()), work,
                            poses, buffers, light, overlay, partialTick);
                    // A board lies on its back, a disk stands on its edge.
                    case BOARD_FIXTURE -> standing(terminal, work, new Quaternionf().rotationZ(
                            (float) Math.toRadians(90)), BOARD_AT, poses, buffers, light, overlay, partialTick);
                    case DISK_DOCK -> standing(terminal, work, new Quaternionf().rotationX(
                            (float) Math.toRadians(-90)), DISK_AT, poses, buffers, light, overlay, partialTick);
                }
                poses.popPose();
            }
        }
        screen(rig.getAsJsonObject("screen"), preinstaller, now, poses, buffers);
    }

    /* The computer on its carriage, the middle of its floor at {@code at}; a server drawn as its item. */
    private static void computer(final ChainMachineBlockEntity owner, final Vector3f at, final ItemStack work,
                                 final PoseStack poses, final MultiBufferSource buffers, final int light,
                                 final int overlay, final float partialTick) {
        poses.pushPose();
        poses.translate(at.x() - 0.5F, at.y(), at.z() - 0.5F);
        if (work.has(ComputingComponents.ASSEMBLED_HARDWARE.get())) {
            ComputerDummies.draw(owner, work, slot -> true, false, null, poses, buffers, light, overlay, partialTick);
        } else {
            poses.translate(0.5F, 0.5F, 0.5F);
            Minecraft.getInstance().getItemRenderer().renderStatic(work, ItemDisplayContext.FIXED, light, overlay,
                    poses, buffers, owner.getLevel(), 0);
        }
        poses.popPose();
    }

    /* A part's model turned by {@code turn}, its middle over {@code at} and its foot on it, as the mock stands it. */
    private static void standing(final ChainMachineBlockEntity owner, final ItemStack work, final Quaternionf turn,
                                 final Vector3fc at, final PoseStack poses, final MultiBufferSource buffers,
                                 final int light, final int overlay, final float partialTick) {
        final ResourceLocation item = BuiltInRegistries.ITEM.getKey(work.getItem());
        final float[] reach = PartModels.reach(item);
        if (reach == null) {
            return;
        }
        final Vector3f lo = new Vector3f(Float.MAX_VALUE);
        final Vector3f hi = new Vector3f(-Float.MAX_VALUE);
        for (int corner = 0; corner < 8; corner++) {
            final Vector3f c = new Vector3f(reach[(corner & 1) == 0 ? 0 : 3], reach[(corner & 2) == 0 ? 1 : 4],
                    reach[(corner & 4) == 0 ? 2 : 5]).rotate(turn).div(PIXELS);
            lo.min(c);
            hi.max(c);
        }
        poses.pushPose();
        poses.translate(at.x() - (lo.x() + hi.x()) / 2, at.y() - lo.y(), at.z() - (lo.z() + hi.z()) / 2);
        poses.mulPose(turn);
        PartModels.loose(owner, "loose_part", item, poses, buffers, light, overlay, partialTick);
        poses.popPose();
    }

    /*
     * The console's screen, drawn on its face as its picture's sixteenths read from the face's top left: the job's
     * word, DONE, each bar's word and its track filled as far as it has gone.
     */
    private static void screen(final JsonObject screen, final PreinstallerBlockEntity machine, final Moment now,
                               final PoseStack poses, final MultiBufferSource buffers) {
        if (now.stage() == Stage.REST) {
            return;
        }
        final Vector3f topLeft = ChainRigs.point(screen, "top_left");
        final Screen colours = SCREEN.get();
        poses.pushPose();
        // The face's own top left, from the screen's, which stands 0.9 of a sixteenth in from it each way.
        poses.translate(topLeft.x() + 0.9F * SIXTEENTH, topLeft.y() + 0.9F * SIXTEENTH, topLeft.z());
        poses.mulPose(Axis.YP.rotationDegrees(180));
        poses.scale(SIXTEENTH, -SIXTEENTH, SIXTEENTH);
        // Turned and flipped so, the face's sixteenths run right and down as one stands before it, and out is +z.
        poses.translate(0, 0, OUT);
        final Matrix4f face = poses.last().pose();
        final VertexConsumer fill = buffers.getBuffer(RenderType.textBackground());
        final float firmware = machine.firmwareShare();
        final boolean[] used = {firmware > 0, firmware < 1};
        final float[] filled = {written(now.worked(), 0, firmware), written(now.worked(), firmware, 1)};
        final int[] bars = {colours.firmware(), colours.system()};
        for (int k = 0; k < 2; k++) {
            final float top = 2.25F + k * 1.3F;
            // The track is drawn only past what is filled, so the two never lie on one plane.
            final float end = used[k] ? 5.6F + 4.6F * filled[k] : 5.6F;
            if (end < 10.2F) {
                rect(fill, face, end, top, 10.2F, top + 0.6F, colours.track());
            }
            if (end > 5.6F) {
                rect(fill, face, 5.6F, top, end, top + 0.6F, bars[k]);
            }
        }
        final Font font = Minecraft.getInstance().font;
        words(font, face, buffers, GameText.resolve(switch (machine.station()) {
            case CRADLE -> PreinstallerTexts.COMPUTER;
            case BOARD_FIXTURE -> PreinstallerTexts.MOTHERBOARD;
            case DISK_DOCK -> PreinstallerTexts.DISK;
        }), 1.3F, 1.15F, colours.job());
        if (now.stage() == Stage.FINISH) {
            final String done = GameText.resolve(PreinstallerTexts.DONE);
            words(font, face, buffers, done, 10.2F - font.width(done) * WORDS, 1.15F, colours.done());
        }
        words(font, face, buffers, GameText.resolve(PreinstallerTexts.FIRMWARE), 1.3F, 2.15F,
                used[0] ? colours.word() : colours.unused());
        words(font, face, buffers, GameText.resolve(PreinstallerTexts.SYSTEM), 1.3F, 3.45F,
                used[1] ? colours.word() : colours.unused());
        poses.popPose();
    }

    /* How much of what is written from {@code from} of the work to {@code to} of it is, {@code worked} of it done. */
    static float written(final double worked, final float from, final float to) {
        return to <= from ? 0 : (float) Math.clamp((worked - from) / (to - from), 0.0, 1.0);
    }

    /* A rectangle lit on a console's {@code face}, in the face's own unit. */
    static void rect(final VertexConsumer fill, final Matrix4f face, final float x0, final float y0, final float x1,
                     final float y1, final int argb) {
        fill.addVertex(face, x0, y0, 0).setColor(argb).setLight(LightTexture.FULL_BRIGHT);
        fill.addVertex(face, x0, y1, 0).setColor(argb).setLight(LightTexture.FULL_BRIGHT);
        fill.addVertex(face, x1, y1, 0).setColor(argb).setLight(LightTexture.FULL_BRIGHT);
        fill.addVertex(face, x1, y0, 0).setColor(argb).setLight(LightTexture.FULL_BRIGHT);
    }

    private static void words(final Font font, final Matrix4f face, final MultiBufferSource buffers, final String text,
                              final float x, final float y, final int argb) {
        words(font, face, buffers, text, x, y, ABOVE, WORDS, argb);
    }

    /* Words lit on a console's {@code face}, a dot of theirs {@code size} of the face's unit, {@code above} it. */
    static void words(final Font font, final Matrix4f face, final MultiBufferSource buffers, final String text,
                      final float x, final float y, final float above, final float size, final int argb) {
        final Matrix4f at = new Matrix4f(face).translate(x, y, above).scale(size, size, 1);
        font.drawInBatch(text, 0, 0, argb, false, at, buffers, Font.DisplayMode.POLYGON_OFFSET, 0,
                LightTexture.FULL_BRIGHT);
    }

    /**
     * The console's colours.
     *
     * @param job      the job's word
     * @param done     DONE
     * @param word     a bar's word in use
     * @param unused   a bar's word the job does not use
     * @param track    a bar's track
     * @param firmware the firmware's bar
     * @param system   the system's bar
     */
    public record Screen(int job, int done, int word, int unused, int track, int firmware, int system) {
    }
}
