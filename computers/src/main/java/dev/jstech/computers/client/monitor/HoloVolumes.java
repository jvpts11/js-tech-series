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
import dev.jstech.computers.client.HostMemory;
import dev.jstech.computers.client.os.NetworkManagerApp;
import dev.jstech.computers.client.os.netmap.NetworkMapCache;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.monitor.IMonitorPicture;
import dev.jstech.computers.operation.payload.DesktopWindowsPayload;
import dev.jstech.computers.operation.payload.NetworkMapPayload;
import dev.jstech.computers.operation.payload.RequestNetworkMapPayload;
import dev.jstech.computers.os.KeptFields;
import dev.jstech.core.client.gui.viewport.ViewportLook;
import dev.jstech.core.gui.viewport.LayerView;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.Direction;
import net.minecraft.util.FastColor;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * What a Holographic Monitor draws as a volume rather than a flat picture: the Network Manager's Map, when its window
 * is on the monitor on the Map ({@link HoloMap}), and a machine part by part, when its page asks for it
 * ({@link HoloParts}). The machines stand in it as the blocks they are, and the cables, the parts and the floor are the
 * hologram's own light, from the same scene model and painter as a 3D view in a window.
 */
final class HoloVolumes {

    /* The Network Manager's page of the Map, as its window names it. */
    private static final String MAP = "MAP";
    private static final String MANAGER = "network_manager";
    /* Where the volume starts over the plinth, and how wide, deep and tall it is for the projection's width. */
    private static final float FOOT = 0.45F;
    private static final float WIDE_PER_WIDE = 0.9F;
    private static final float DEEP_PER_WIDE = 0.75F;
    private static final float TALL_PER_WIDE = 0.64F;
    /* A letter of the names of a machine's parts, in the volume's own units. */
    private static final float PART_LABEL_SCALE = 0.034F;
    private static final long ASK_EVERY_MS = 2000L;
    /* How much of the cast the floor's grid takes, and how pale a machine that is off stands. */
    private static final int GRID_ALPHA = 0x66;
    private static final float OFF_ALPHA = 0.35F;
    /* How many monitors' volumes are kept made at once. */
    private static final int KEPT = 8;
    private static final Map<IHostAddress, Long> ASKED = new HashMap<>();
    /* A computer's Map by the width of the projection: two of its monitors may be set to different widths. */
    private static final Map<IHostAddress, Map<Integer, HoloMap>> MAPS = HostMemory.ofLatest(KEPT,
            byWidth -> byWidth.values().forEach(HoloMap::close));
    private static final Map<IHostAddress, HoloParts> PARTS = HostMemory.ofLatest(KEPT, HoloParts::close);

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
            final KeptFields state = KeptFields.read(window.state());
            final String parts = state.get(NetworkManagerApp.PARTS_FIELD);
            if (!parts.isEmpty()) {
                return new Show(desktop.host(), parts);
            }
            if (MAP.equals(state.get(NetworkManagerApp.PAGE_FIELD))) {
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
        final double seconds = now / 1000.0;
        if (show.parts() != null) {
            final HoloParts parts = PARTS.computeIfAbsent(show.host(), host -> new HoloParts());
            parts.take(nodeOf(map, show.parts()));
            enter(pose, facing, width, HoloParts.BOX);
            parts.lightPaint().paint(pose, buffers, parts.light(), light(), LayerView.ALL, seconds);
            parts.draw(pose, buffers, machines(), seconds);
            parts.labels().forEach(label -> words(pose, label, PART_LABEL_SCALE, facing));
            pose.popPose();
            return;
        }
        final HoloMap volume = MAPS.computeIfAbsent(show.host(), host -> new HashMap<>())
                .computeIfAbsent(width, across -> new HoloMap());
        volume.take(map, NetworkManagerApp.nodesOf(show.host()), width * WIDE_PER_WIDE, width * TALL_PER_WIDE,
                width * WIDE_PER_WIDE * DEEP_PER_WIDE);
        final double[] box = volume.box();
        if (box == null) {
            return;
        }
        enter(pose, facing, width, box);
        volume.lightPaint().paint(pose, buffers, volume.light(), light(), LayerView.ALL, seconds);
        final ViewportLook look = machines();
        volume.machines().forEach(one -> one.as().draw(pose, buffers, look, one.x(), one.y(), one.z(), one.larger(),
                seconds));
        volume.labels().forEach(label -> words(pose, label, volume.letters(), facing));
        pose.popPose();
    }

    /* Into the volume's own units, its room {@code box} fitted over the plinth and turned with it. */
    private static void enter(final PoseStack pose, final Direction facing, final int width, final double[] box) {
        final float wide = width * WIDE_PER_WIDE;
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
    }

    private static NetworkMapPayload.@Nullable Node nodeOf(@Nullable final NetworkMapPayload map, final String id) {
        if (map != null) {
            for (final NetworkMapPayload.Node node : map.nodes()) {
                if (node.id().equals(id)) {
                    return node;
                }
            }
        }
        return null;
    }

    /* Words floating over the volume, facing whoever looks, as the hologram's names do. */
    private static void words(final PoseStack pose, final HoloLabel label, final float letters,
                              final Direction facing) {
        pose.pushPose();
        pose.translate(label.x(), label.y(), label.z());
        // The volume is turned with its plinth; the words are turned back first, so they face the camera itself
        // rather than the camera turned again, which showed their backs, and those are not drawn.
        pose.mulPose(Axis.YP.rotationDegrees(facing.toYRot()));
        pose.mulPose(Minecraft.getInstance().gameRenderer.getMainCamera().rotation());
        // As the game turns a name over a head toward the camera: upside down on y only, never mirrored on x.
        pose.scale(letters, -letters, letters);
        HoloWords.say(pose, label.text(), label.colour());
        pose.popPose();
    }

    /* The look of what is light alone: the floor, the cables, the parts. */
    private static ViewportLook light() {
        final int cast = HoloColours.cast();
        final int grid = FastColor.ARGB32.color(GRID_ALPHA, FastColor.ARGB32.red(cast), FastColor.ARGB32.green(cast),
                FastColor.ARGB32.blue(cast));
        return new ViewportLook(ViewportLook.Style.HOLOGRAM, 0, 0, 0, grid, cast,
                HoloColours.ink(), 0.5F, HoloColours.alert(), HoloColours.ink(), false, false, false);
    }

    /* The look of the machines: as they are, one that wants looking at framed in the alert's colour, one off pale. */
    private static ViewportLook machines() {
        return new ViewportLook(ViewportLook.Style.TEXTURED, 0, 0, 0, HoloColours.cast(), HoloColours.cast(),
                HoloColours.alert(), OFF_ALPHA, HoloColours.alert(), HoloColours.ink(), false, false, false);
    }

    /**
     * A volume a monitor's picture asks for.
     *
     * @param host  the computer whose Network Manager it shows
     * @param parts the machine shown part by part, by node id, or null for the Map
     */
    record Show(IHostAddress host, @Nullable String parts) {
    }
}
