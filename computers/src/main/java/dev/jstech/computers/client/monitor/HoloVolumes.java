/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.monitor;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.jstech.computers.blockentity.AbstractCabinetComputerBlockEntity;
import dev.jstech.computers.client.os.NetworkManagerApp;
import dev.jstech.computers.client.os.netmap.NetworkMapCache;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.monitor.IMonitorPicture;
import dev.jstech.computers.operation.payload.DesktopWindowsPayload;
import dev.jstech.computers.operation.payload.NetworkMapPayload;
import dev.jstech.computers.operation.payload.NetworkNodeInfo;
import dev.jstech.computers.operation.payload.RequestNetworkMapPayload;
import dev.jstech.core.client.gui.viewport.ScenePaint;
import dev.jstech.core.client.gui.viewport.ViewportLook;
import dev.jstech.core.client.gui.viewport.ViewportScene;
import dev.jstech.core.gui.viewport.LayerView;
import dev.jstech.core.text.GameText;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.FastColor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.PacketDistributor;
import org.joml.Matrix4f;

/**
 * What a Holographic Monitor draws as a volume rather than a flat picture: the Network Manager's Map, when its window
 * is on the monitor on the Map (machines as boxes where they stand, cables at the floor, pulses running along the busy
 * ones, names floating over them), and a machine part by part, when its page asks for it (its parts in groups, each
 * drawn out of its seat through the machine's open side, named). Both in the hologram's cast, from the same scene model
 * and painter as a 3D view in a window.
 */
final class HoloVolumes {

    /* The window state of a Network Manager on its Map, and on a machine's parts. */
    private static final String MAP = "map";
    private static final String PARTS = "parts:";
    private static final String MANAGER = "network_manager";
    /* How tall the volume stands for its width, and where it starts over the plinth. */
    private static final float FOOT = 0.45F;
    private static final float DEEP_PER_WIDE = 0.75F;
    private static final float TALL_PER_WIDE = 0.6F;
    private static final float LABEL_SCALE = 0.012F;
    /*
     * A machine part by part: how far left of the case its first group stands and each next one further, the case's
     * top, the rows its names rise by, and their letters' size in the volume's own units, so they keep to the volume
     * whatever the plinth's width.
     */
    private static final double PART_GAP = 0.6;
    private static final double PART_STEP = 0.75;
    private static final double CASE_TOP = 2.0;
    private static final double LABEL_ROW = 0.42;
    private static final float PART_LABEL_SCALE = 0.034F;
    private static final long ASK_EVERY_MS = 2000L;
    /* How much of the cast the floor's grid takes. */
    private static final int GRID_ALPHA = 0x66;
    private static final Map<IHostAddress, Long> ASKED = new HashMap<>();

    private HoloVolumes() {
    }

    /** What the monitor's picture asks to be drawn as a volume, or null for its flat picture. */
    @Nullable
    static Show of(@Nullable final IMonitorPicture picture) {
        if (!(picture instanceof IMonitorPicture.Desktop desktop)) {
            return null;
        }
        final List<DesktopWindowsPayload.WireWindow> windows = desktop.windows();
        for (int i = windows.size() - 1; i >= 0; i--) {
            final DesktopWindowsPayload.WireWindow window = windows.get(i);
            if (!window.key().endsWith(MANAGER) || window.toOpenWindow().minimized()) {
                continue;
            }
            if (window.state().startsWith(PARTS)) {
                return new Show(desktop.host(), window.state().substring(PARTS.length()));
            }
            if (window.state().startsWith(MAP)) {
                return new Show(desktop.host(), null);
            }
        }
        return null;
    }

    /** Draws {@code show} over the plinth of a monitor facing {@code facing}, {@code width} blocks wide. */
    static void draw(final PoseStack pose, final MultiBufferSource.BufferSource buffers, final Show show,
                     final Direction facing, final int width) {
        final long now = Util.getMillis();
        if (now - ASKED.getOrDefault(show.host(), 0L) > ASK_EVERY_MS) {
            ASKED.put(show.host(), now);
            PacketDistributor.sendToServer(new RequestNetworkMapPayload(show.host()));
        }
        final NetworkMapPayload map = NetworkMapCache.of(show.host());
        final List<NetworkNodeInfo> nodes = NetworkManagerApp.nodesOf(show.host());
        final ViewportScene scene = new ViewportScene();
        final Map<String, Label> labels = new HashMap<>();
        final double[] box = show.parts() == null ? mapScene(scene, nodes, map, labels)
                : partsScene(scene, show.parts(), map, labels);
        if (box == null) {
            return;
        }
        final float wide = width * 0.9F;
        final double spanX = Math.max(1.0, box[3] - box[0]);
        final double spanY = Math.max(1.0, box[4] - box[1]);
        final double spanZ = Math.max(1.0, box[5] - box[2]);
        final float scale = (float) Math.min(Math.min(wide / spanX, wide * DEEP_PER_WIDE / spanZ),
                width * TALL_PER_WIDE / spanY);
        pose.pushPose();
        pose.translate(0.5F, 0.0F, 0.5F);
        pose.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));
        pose.translate(0.0F, FOOT, 0.0F);
        pose.scale(scale, scale, scale);
        pose.translate(-(box[0] + box[3]) / 2.0, -box[1], -(box[2] + box[5]) / 2.0);
        ScenePaint.paint(pose, buffers, scene, look(), LayerView.ALL, now / 1000.0);
        final Font font = Minecraft.getInstance().font;
        // The Map's names keep one size in the world; a machine's parts' keep to its volume, which they crowd.
        final float letters = show.parts() == null ? LABEL_SCALE / scale : PART_LABEL_SCALE;
        for (final Label label : labels.values()) {
            words(pose, buffers, font, label, letters, facing);
        }
        pose.popPose();
    }

    /* The Map as a scene: machines as boxes where they stand, cables at the floor, pulses along the busy ones. */
    @Nullable
    private static double[] mapScene(final ViewportScene scene, final List<NetworkNodeInfo> nodes,
                                     @Nullable final NetworkMapPayload map, final Map<String, Label> labels) {
        if (map == null || map.nodes().isEmpty()) {
            return null;
        }
        final int cast = HoloColours.cast();
        final Map<String, double[]> places = new HashMap<>();
        for (final NetworkMapPayload.Node node : map.nodes()) {
            if (node.pos() != NetworkMapPayload.NO_PLACE) {
                places.put(node.id(), new double[] {BlockPos.getX(node.pos()) + 0.5, BlockPos.getZ(node.pos()) + 0.5});
            }
        }
        for (final NetworkMapPayload.Group group : map.groups()) {
            places.put(group.id(), new double[] {BlockPos.getX(group.pos()) + 0.5, BlockPos.getZ(group.pos()) + 0.5});
        }
        final Map<String, NetworkNodeInfo> byId = new HashMap<>();
        for (final NetworkNodeInfo node : nodes) {
            byId.put(node.id(), node);
        }
        final double[] box = {Double.MAX_VALUE, 0, Double.MAX_VALUE, -Double.MAX_VALUE, 2.5, -Double.MAX_VALUE};
        for (final NetworkMapPayload.Node node : map.nodes()) {
            final double[] at = places.get(node.id());
            if (at == null) {
                continue;
            }
            final NetworkNodeInfo info = byId.get(node.id());
            final double tall = info == null ? 1.0 : switch (info.kind()) {
                case NetworkNodeInfo.KIND_MAINFRAME, NetworkNodeInfo.KIND_SERVER, NetworkNodeInfo.KIND_SUBFRAME,
                        NetworkNodeInfo.KIND_SUPERCOMPUTER_NODE -> 2.0;
                default -> 1.0;
            };
            final int ink = node.state() == NetworkMapPayload.STATE_BUSY || node.state() == NetworkMapPayload.STATE_DOWN
                    ? HoloColours.alert() : cast;
            scene.box(new ViewportScene.Box(at[0] - 0.4, 0.0, at[1] - 0.4, at[0] + 0.4, tall, at[1] + 0.4, ink, true,
                    null));
            if (info != null) {
                labels.put(node.id(), new Label(at[0], tall + 0.35, at[1], info.displayName(), HoloColours.ink()));
            }
            final double[] parent = places.get(node.parent());
            if (parent != null) {
                // The cable along the floor, across then in depth, as cables are laid.
                scene.line(new ViewportScene.Line(at[0], 0.05, at[1], parent[0], 0.05, at[1], cast));
                scene.line(new ViewportScene.Line(parent[0], 0.05, at[1], parent[0], 0.05, parent[1], cast));
                if (node.load() > 0) {
                    scene.pulse(new ViewportScene.Pulse(new double[] {at[0], 0.1, at[1], parent[0], 0.1, at[1],
                        parent[0], 0.1, parent[1]}, 1.5 + node.load() / 25.0, node.id().hashCode() % 7,
                            HoloColours.pulse()));
                }
            }
            box[0] = Math.min(box[0], at[0] - 1);
            box[2] = Math.min(box[2], at[1] - 1);
            box[3] = Math.max(box[3], at[0] + 1);
            box[5] = Math.max(box[5], at[1] + 1);
        }
        if (box[0] > box[3]) {
            return null;
        }
        scene.floor(new ViewportScene.Floor((int) Math.floor(box[0]), (int) Math.floor(box[2]),
                (int) Math.floor(box[3]), (int) Math.floor(box[5]), 0));
        return box;
    }

    /*
     * A machine part by part: its case faint, and its parts in groups, each drawn out of its seat through the case's
     * open side and named: the board, the processors and their coolers, the memory, the cards, the disks, the power.
     */
    @Nullable
    private static double[] partsScene(final ViewportScene scene, final String id,
                                       @Nullable final NetworkMapPayload map, final Map<String, Label> labels) {
        long pos = NetworkMapPayload.NO_PLACE;
        if (map != null) {
            for (final NetworkMapPayload.Node node : map.nodes()) {
                if (node.id().equals(id)) {
                    pos = node.pos();
                }
            }
        }
        final Minecraft game = Minecraft.getInstance();
        if (pos == NetworkMapPayload.NO_PLACE || game.level == null) {
            return null;
        }
        final BlockEntity at = game.level.getBlockEntity(BlockPos.of(pos));
        if (!(at instanceof AbstractCabinetComputerBlockEntity cabinet)) {
            return null;
        }
        final int cast = HoloColours.cast();
        scene.box(new ViewportScene.Box(0.0, 0.0, 0.0, 2.0, 2.0, 1.4, HoloColours.faint(), false, null));
        final Group[] groups = {
            new Group(PartGroup.BOARD, new double[] {1.85, 0.2, 0.1, 1.95, 1.8, 1.3}),
            new Group(PartGroup.PROCESSORS, new double[] {1.55, 1.1, 0.3, 1.85, 1.5, 1.1}),
            new Group(PartGroup.MEMORY, new double[] {1.6, 0.6, 0.25, 1.85, 1.0, 1.15}),
            new Group(PartGroup.CARDS, new double[] {1.2, 0.3, 0.2, 1.55, 0.6, 1.2}),
            new Group(PartGroup.DISKS, new double[] {0.2, 0.1, 0.2, 0.8, 0.5, 1.2}),
            new Group(PartGroup.POWER, new double[] {0.2, 1.4, 0.3, 0.8, 1.8, 1.1})};
        int out = 0;
        for (final Group group : groups) {
            final int count = group.part().installed(cabinet);
            if (count == 0) {
                continue;
            }
            final double[] b = group.box();
            final String name = group.part().name();
            scene.box(new ViewportScene.Box(b[0], b[1], b[2], b[3], b[4], b[5], cast, true, name));
            /*
             * Each group drawn out of the case's open side to its left, the next one further out, so none stands in
             * front of another; its name on a row of its own over the case, the rows rising one per group, over the
             * group it names.
             */
            final double left = -PART_GAP - out * PART_STEP;
            scene.offset(name, left - b[0], 0.0, 0.0);
            labels.put(name, new Label(left + (b[3] - b[0]) / 2.0, CASE_TOP + LABEL_ROW * (out + 1),
                    (b[2] + b[5]) / 2.0, GameText.resolve(PartsTexts.COUNTED.with(
                    GameText.resolve(group.part().words()), count)), HoloColours.ink()));
            out++;
        }
        scene.floor(new ViewportScene.Floor(-1 - out, -1, 2, 2, 0));
        return new double[] {-PART_GAP - out * PART_STEP - 0.4, 0.0, -0.2, 2.2, CASE_TOP + LABEL_ROW * (out + 1.5),
            1.6};
    }

    /* Words floating over the volume, facing whoever looks, as the hologram's names do. */
    private static void words(final PoseStack pose, final MultiBufferSource buffers, final Font font,
                              final Label label, final float letters, final Direction facing) {
        pose.pushPose();
        pose.translate(label.x(), label.y(), label.z());
        // The volume is turned with its plinth; the words are turned back first, so they face the camera itself
        // rather than the camera turned again, which showed their backs, and those are not drawn.
        pose.mulPose(Axis.YP.rotationDegrees(facing.toYRot()));
        pose.mulPose(Minecraft.getInstance().gameRenderer.getMainCamera().rotation());
        // As the game turns a name over a head toward the camera: upside down on y only, never mirrored on x.
        pose.scale(letters, -letters, letters);
        final Matrix4f matrix = pose.last().pose();
        font.drawInBatch(label.text(), -font.width(label.text()) / 2.0F, 0.0F, label.colour(), false, matrix, buffers,
                Font.DisplayMode.SEE_THROUGH, 0, LightTexture.FULL_BRIGHT);
        pose.popPose();
    }

    private static ViewportLook look() {
        final int cast = HoloColours.cast();
        final int grid = FastColor.ARGB32.color(GRID_ALPHA, FastColor.ARGB32.red(cast), FastColor.ARGB32.green(cast),
                FastColor.ARGB32.blue(cast));
        return new ViewportLook(ViewportLook.Style.HOLOGRAM, 0, 0, 0, grid, cast,
                HoloColours.ink(), 0.5F, HoloColours.alert(), HoloColours.ink(), false, false, false);
    }

    /**
     * A volume a monitor's picture asks for.
     *
     * @param host  the computer whose Network Manager it shows
     * @param parts the machine shown part by part, by node id, or null for the Map
     */
    record Show(IHostAddress host, @Nullable String parts) {
    }

    /* Words over a point of the volume. */
    private record Label(double x, double y, double z, String text, int colour) {
    }

    /* A group of parts and where it sits in the case. */
    private record Group(PartGroup part, double[] box) {
    }
}
