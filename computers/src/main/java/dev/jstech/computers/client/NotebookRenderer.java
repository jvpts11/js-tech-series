/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.jstech.computers.ComputingLooks;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.block.NotebookBlock;
import dev.jstech.computers.block.NotebookDock;
import dev.jstech.computers.blockentity.NotebookBlockEntity;
import dev.jstech.computers.client.monitor.MonitorPainter;
import dev.jstech.computers.client.monitor.MonitorPictureCache;
import dev.jstech.computers.client.monitor.MonitorScreenRenderer;
import dev.jstech.computers.gui.MonitorGlass;
import dev.jstech.computers.monitor.IMonitorPicture;
import dev.jstech.core.client.live.LiveScreen;
import dev.jstech.core.client.live.LiveScreens;
import dev.jstech.core.client.model.kit.IKitDriver;
import dev.jstech.core.client.model.kit.KitBlockEntityRenderer;
import dev.jstech.core.client.model.kit.KitInstance;
import dev.jstech.core.client.model.kit.KitRenderer;
import dev.jstech.core.live.LiveRate;
import dev.jstech.core.model.ModelAnimator;
import dev.jstech.core.model.ModelBone;
import dev.jstech.core.model.ModelCube;
import dev.jstech.core.model.ModelPose;
import dev.jstech.core.moving.MovingStructures;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3fc;

/**
 * Draws a notebook on a desk as its own model (computers/docs/design/computers.md): its base, its lid open, leaning as
 * its model leans it, or closed down on the base while it sleeps, and on its glass the live picture its machine shows,
 * riding with the lid, as a Personal Computer's monitor shows it. The picture lies on the model's own glass, so it
 * meets the model whatever notebook it is.
 */
@PaletteHolder
public final class NotebookRenderer implements IKitDriver<NotebookBlockEntity> {

    /* The lid's bone, turned on its hinge, and the glass's, which rides with it. */
    private static final String LID = "lid";
    private static final String LIVE = "live";
    /* A model's sixteenths of a block, how far in front of the glass the picture stands, the texture pixels a unit. */
    private static final float PIXEL = 1.0F / 16.0F;
    private static final float LIFT = 0.008F;
    private static final int SCALE = 2;
    /* How far the lid turns from open down onto the base: upright, and the lean back it stands open at. */
    private static final float UPRIGHT = 90.0F;
    /* The bones a dock raises: the base and the lid, the glass riding on the lid. */
    private static final String BASE = "base";
    private static final List<String> RAISED = List.of(BASE, LID);
    /** What the glass of one switched off is tinted with, over the picture its model has there. */
    private static final Palette<Colours> COLOURS = Palettes.declare(JsComputers.MODID, "notebook/glass",
            new Colours(0xFF000000));

    private NotebookRenderer() {
    }

    /** The renderer of the notebooks on a desk. */
    public static BlockEntityRenderer<NotebookBlockEntity> create(final BlockEntityRendererProvider.Context context) {
        return KitBlockEntityRenderer.<NotebookBlockEntity>look(ComputingLooks.NOTEBOOK)
                .driver(new NotebookRenderer())
                .extras(NotebookRenderer::glass)
                .build();
    }

    /* Nothing on it plays: its lid is turned by its state. */
    @Override
    public void drive(final NotebookBlockEntity notebook, final ModelAnimator animator, final double seconds) {
    }

    /*
     * Asleep, its lid is closed down on the base: turned forward by upright and its lean. In the Core's space a turn
     * about X that leans the lid back is positive (the model file's -20 reads as 20), so forward is negative.
     */
    @Override
    public void move(final NotebookBlockEntity notebook, final ModelPose pose, final double seconds) {
        final int lid = pose.index(LID);
        if (lid >= 0 && !notebook.lidOpen()) {
            pose.addEuler(lid, -(UPRIGHT + (float) notebook.model().shape().lean()), 0.0F, 0.0F);
        }
        // Switched off, its glass is dark: the picture painted on the model is only what one lit far away shows.
        final int live = pose.index(LIVE);
        if (live >= 0 && MonitorPictureCache.of(notebook.getBlockPos()) instanceof IMonitorPicture.Dark) {
            pose.setTint(live, COLOURS.get().dark());
        }
        final NotebookDock dock = notebook.getBlockState().getValue(NotebookBlock.DOCK);
        if (dock != NotebookDock.NONE) {
            onDock(pose, dock);
        }
    }

    /*
     * On a dock, base and lid stand raised by its plate, moved forward until they end before its row of ports, and
     * leaning as the plate leans: turned about its front edge, back up, which in the Core's space is negative.
     */
    private static void onDock(final ModelPose pose, final NotebookDock dock) {
        float back = 0.0F;
        for (final ModelCube cube : pose.model().bone(BASE).map(ModelBone::cubes).orElse(List.of())) {
            back = Math.max(back, cube.from().z() + cube.size().z());
        }
        final float forward = dock.forward(back);
        final float lean = (float) Math.toRadians(dock.lean());
        for (final String bone : RAISED) {
            final int at = pose.index(bone);
            if (at < 0) {
                continue;
            }
            final Vector3fc pivot = pose.model().bones().get(at).pivot();
            final float up = pivot.y() + dock.height();
            final float along = pivot.z() - forward - NotebookDock.FRONT;
            pose.addEuler(at, -dock.lean(), 0.0F, 0.0F);
            pose.addMove(at, 0.0F, up * Mth.cos(lean) + along * Mth.sin(lean) - pivot.y(),
                    along * Mth.cos(lean) - up * Mth.sin(lean) + NotebookDock.FRONT - pivot.z());
        }
    }

    @Override
    public boolean movesBones() {
        return true;
    }

    /*
     * The dock under it when it stands on one, and the live picture on the glass of a notebook awake, laid on its
     * glass's bone, as its machine shows it.
     */
    private static void glass(final NotebookBlockEntity notebook, final KitInstance instance, final PoseStack poses,
                              final MultiBufferSource buffers, final int light, final int overlay,
                              final float partialTick) {
        final NotebookDock dock = notebook.getBlockState().getValue(NotebookBlock.DOCK);
        if (dock != NotebookDock.NONE) {
            NotebookDockRenderer.drawUnder(notebook, dock, poses, buffers, light, overlay);
        }
        final BlockPos pos = notebook.getBlockPos();
        final Minecraft game = Minecraft.getInstance();
        // A notebook aboard a moving structure is seen where the structure has it in the world now.
        final double distance = game.gameRenderer.getMainCamera().getPosition().distanceToSqr(
                MovingStructures.inWorld(notebook.getLevel(), Vec3.atCenterOf(pos)));
        final IMonitorPicture picture = MonitorPictureCache.of(pos);
        if (!notebook.lidOpen() || !LiveRate.shows(distance) || picture instanceof IMonitorPicture.Dark) {
            return;
        }
        final int bone = instance.pose().index(LIVE);
        if (bone < 0) {
            return;
        }
        final ModelBone live = instance.model().data().bones().get(bone);
        if (live.cubes().isEmpty()) {
            return;
        }
        final ModelCube glass = live.cubes().getFirst();
        poses.pushPose();
        if (KitRenderer.toBone(instance, LIVE, poses)) {
            // From the glass's top left as it is seen (the model's east side), across and down, in model pixels.
            final float east = glass.from().x() + glass.size().x() - live.pivot().x();
            final float top = glass.from().y() + glass.size().y() - live.pivot().y();
            final float front = glass.from().z() - live.pivot().z();
            poses.translate(east * PIXEL, top * PIXEL, front * PIXEL - LIFT);
            poses.scale(-PIXEL, -PIXEL, 1.0F);
            final float[] at = MonitorScreenRenderer.fitted(0.0F, 0.0F, glass.size().x(), glass.size().y());
            final LiveScreen screen = LiveScreens.ask(pos, (g, w, h, partial) -> MonitorPainter.paint(g, w, h,
                    picture, pos, partial), MonitorGlass.WIDTH, MonitorGlass.HEIGHT, SCALE,
                    notebook.model().screen(), distance);
            // A lit screen shines by itself, whatever light falls on it.
            LiveScreens.draw(poses, buffers, screen, at[0], at[1], at[2], at[3], LightTexture.FULL_BRIGHT);
        }
        poses.popPose();
    }

    /** The glass's colours, as the palette above names them. */
    private record Colours(int dark) {
    }
}
