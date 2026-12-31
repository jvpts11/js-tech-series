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
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.block.MonitorBlock;
import dev.jstech.computers.block.MonitorKind;
import dev.jstech.computers.block.MonitorPanel;
import dev.jstech.computers.blockentity.MonitorBlockEntity;
import dev.jstech.computers.gui.MonitorGlass;
import dev.jstech.computers.gui.PanelGlass;
import dev.jstech.computers.monitor.IMonitorPicture;
import dev.jstech.core.client.live.LiveScreen;
import dev.jstech.core.client.live.LiveScreens;
import dev.jstech.core.gui.Tube;
import dev.jstech.core.jstechseries.peripheral.PeripheralLine;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.live.LiveRate;
import dev.jstech.core.moving.MovingStructures;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Shows a monitor's face in the world: what its machine shows, live, on its glass, as close as {@link LiveRate} lets a
 * viewer read it, and only its light from further off.
 *
 * <p>A monitor alone shows the picture on its own glass. A big screen is drawn whole by its bottom-left monitor: one
 * bezel round all of it, one chin under it, and the picture across its whole glass; the corner monitor's own power
 * button stands out of the chin, a part of its model.
 */
@PaletteHolder
public final class MonitorScreenRenderer implements BlockEntityRenderer<MonitorBlockEntity> {

    /** The bezel and the chin of a big screen of each kind of flat panel, as their single panels wear them. */
    private static final Palette<Bezels> BEZELS = Palettes.declare(JsComputers.MODID, "monitor/bezels", new Bezels(
            0xFF1C1E22, 0xFFA3A9B1, 0xFF1A1C20, 0xFF1A1C20, 0xFF141518, 0xFF181A1D, 0xFF07080A, 0xFF9699A0,
            0xFFC4C8CC, 0xFF0C0D10, 0xFF8A8F96, 0xFF3FD6F0));
    /*
     * How far in front of the face the picture is drawn, in blocks, and a big screen's picture in front of its frame:
     * over a tenth of a sixteenth, which the depth the game draws by still tells apart from afar.
     */
    private static final float LIFT = 0.008F;
    /* How far past its blocks a screen's box reaches, to take in the picture lifted off the glass. */
    private static final double BOX_MARGIN = 0.05;
    private static final float FRONT = MonitorKind.FRONT;
    /* The picture is drawn this many texture pixels to each unit it is laid out in, more on a big screen. */
    private static final int SCALE = 2;
    private static final int MOST_SCALE = 4;
    /* A chin this thin or thinner has its maker's mark close under the glass. */
    private static final int THIN_CHIN = 14;

    public MonitorScreenRenderer(final BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(final MonitorBlockEntity monitor, final float partialTick, final PoseStack pose,
                       final MultiBufferSource buffers, final int light, final int overlay) {
        final BlockState state = monitor.getBlockState();
        if (!(state.getBlock() instanceof MonitorBlock block)) {
            return;
        }
        final BlockPos pos = monitor.getBlockPos();
        final Vec3 eye = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        // A monitor aboard a moving structure is seen where the structure has it in the world now.
        final double distance = eye.distanceToSqr(MovingStructures.inWorld(monitor.getLevel(), Vec3.atCenterOf(pos)));
        if (!LiveRate.shows(distance)) {
            return;
        }
        final MonitorKind kind = block.kind();
        final MonitorPanel panel = monitor.panel();
        if (panel != null && !panel.origin().equals(pos)) {
            return;
        }
        final int wide = panel == null ? 1 : panel.width();
        final int tall = panel == null ? 1 : panel.height();
        final MonitorBlockEntity screen = monitor.screen();
        final int scale = Math.min(MOST_SCALE, Math.max(SCALE, wide));
        final PanelGlass panelGlass = kind.panel(wide, tall);
        final LiveScreen shown = shown(state, kind, screen, panelGlass.desktop(), scale, distance);
        if (kind.hologram()) {
            // A Network Manager on its Map, or on a machine's parts, stands as a volume rather than a picture.
            final HoloVolumes.Show volume = state.getValue(MonitorBlock.LIT)
                    ? HoloVolumes.of(MonitorPictureCache.of(screen.getBlockPos())) : null;
            if (volume != null || shown != null) {
                HologramTouch.drawn(pos, state.getValue(MonitorBlock.FACING), screen.hologramWidth());
            }
            if (volume != null) {
                // A shader mod hands a block a source wrapped in its own, which the volume cannot draw at once into.
                final MultiBufferSource.BufferSource source = buffers instanceof MultiBufferSource.BufferSource own
                        ? own : Minecraft.getInstance().renderBuffers().bufferSource();
                HoloVolumes.draw(pose, source, volume, state.getValue(MonitorBlock.FACING), screen.hologramWidth());
                return;
            }
            // The Holographic Monitor's picture is light in the air over its plinth, not on a glass of its front.
            if (shown != null) {
                HologramPainter.draw(pose, buffers, shown, state.getValue(MonitorBlock.FACING),
                        screen.hologramWidth(), pos, Math.sqrt(distance));
            }
            return;
        }
        pose.pushPose();
        faceFrame(pose, state.getValue(MonitorBlock.FACING), tall);
        if (panel != null) {
            final LiveScreen frame = LiveScreens.ask(new FrameKey(pos),
                    (g, w, h, partial) -> frame(g, w, h, kind, panelGlass), wide * (int) FRONT, tall * (int) FRONT, 1,
                    Tube.COLOUR, distance);
            LiveScreens.draw(pose, buffers, frame, 0, 0, wide * FRONT, tall * FRONT, light);
            pose.translate(0.0F, 0.0F, -LIFT);
        }
        if (shown != null) {
            // What the screen shows shines by itself, whatever light falls on it.
            final float[] glass = picture(kind, wide, tall);
            LiveScreens.draw(pose, buffers, shown, glass[0], glass[1], glass[2], glass[3], LightTexture.FULL_BRIGHT);
        }
        pose.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(final MonitorBlockEntity monitor) {
        // A big screen is drawn by one corner, and must be drawn while any of it is in view.
        return monitor.panel() != null;
    }

    /*
     * What the screen covers, for the game to tell whether it is in view: the blocks of the whole screen, whichever
     * way it runs, and a little more for the picture drawn just in front of the glass. Built from the two corner
     * blocks' boxes, since a screen running west or north has its far corner at the lower coordinates.
     */
    @Override
    public AABB getRenderBoundingBox(final MonitorBlockEntity monitor) {
        if (monitor.getBlockState().getBlock() instanceof MonitorBlock block && block.kind().hologram()) {
            // The projection over the plinth, half its width past each side of it.
            final int width = monitor.hologramWidth();
            final double side = (width - 1) / 2.0 + BOX_MARGIN;
            return new AABB(monitor.getBlockPos()).expandTowards(0, HologramPainter.reach(width), 0)
                    .inflate(side, BOX_MARGIN, side);
        }
        final MonitorPanel panel = monitor.panel();
        if (panel == null || !panel.origin().equals(monitor.getBlockPos())) {
            return new AABB(monitor.getBlockPos()).inflate(BOX_MARGIN);
        }
        return new AABB(panel.origin()).minmax(new AABB(panel.at(panel.width() - 1, panel.height() - 1)))
                .inflate(BOX_MARGIN);
    }

    /**
     * Turns the pose so units run across the front as it is seen, {@link MonitorKind#FRONT} to a block, from its top
     * left down and to the right, just in front of the face. The front looks against the block's facing; the model's
     * own front is its north face, turned as the block state turns it.
     */
    private static void faceFrame(final PoseStack pose, final Direction facing, final int tall) {
        pose.translate(0.5F, 0.0F, 0.5F);
        pose.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));
        pose.translate(-0.5F, 0.0F, -0.5F);
        // The north face as seen: its left edge is the model's east side, its top the block's top.
        pose.translate(1.0F, tall, -LIFT);
        pose.scale(-1.0F / FRONT, -1.0F / FRONT, 1.0F);
    }

    /**
     * Where the picture goes, in units across the front from its top left, {@link MonitorKind#FRONT} to a block, as
     * {@code {left, top, right, bottom}}: on a monitor alone its own glass; on a big screen the glass inside one bezel
     * and above one chin, whose shape the picture has. The picture keeps its shape, centred where the glass is off it.
     */
    public static float[] picture(final MonitorKind kind, final int wide, final int tall) {
        final PanelGlass glass = kind.panel(wide, tall);
        return fitted(glass.left(), glass.top(), glass.right(), glass.bottom(), glass.desktop());
    }

    /*
     * What the screen shows now, or nothing: the picture its machine draws while it is lit; else its own menu, saying
     * it has no video memory or that no computer is in reach.
     */
    @Nullable
    private static LiveScreen shown(final BlockState state, final MonitorKind kind, final MonitorBlockEntity screen,
                                    final int desktop, final int scale, final double distance) {
        if (state.getValue(MonitorBlock.LIT)) {
            final BlockPos shownFor = screen.getBlockPos();
            final IMonitorPicture picture = MonitorPictureCache.of(shownFor);
            return LiveScreens.ask(shownFor, (g, w, h, partial) -> MonitorPainter.paint(g, w, h, picture, shownFor,
                    partial), desktop, MonitorGlass.HEIGHT, scale, kind.tube(), distance);
        }
        if (screen.starved()) {
            final long need = screen.starvedNeedKb();
            final long free = screen.starvedFreeKb();
            return LiveScreens.ask(new OsdKey(screen.getBlockPos()), (g, w, h, partial) ->
                    MonitorPainter.outOfVideoMemory(g, w, h, need, free), desktop, MonitorGlass.HEIGHT, scale,
                    kind.tube(), distance);
        }
        if (screen.switchedOn() && screen.noComputerInReach()) {
            // The monitor's own menu says how a monitor finds the computer it hangs from.
            final Era era = kind.era();
            final int reach = PeripheralLine.range(era);
            return LiveScreens.ask(new RuleKey(screen.getBlockPos()), (g, w, h, partial) ->
                    MonitorPainter.noComputer(g, w, h, era, reach), desktop, MonitorGlass.HEIGHT, scale, kind.tube(),
                    distance);
        }
        return null;
    }

    /** The picture on the glass from (x0, y0) to (x1, y1), keeping its shape, centred where the glass is off it. */
    public static float[] fitted(final float x0, final float y0, final float x1, final float y1) {
        return fitted(x0, y0, x1, y1, MonitorGlass.WIDTH);
    }

    /** The same for a picture of a desktop that wide. */
    private static float[] fitted(final float x0, final float y0, final float x1, final float y1, final int desktop) {
        final float gw = x1 - x0;
        final float gh = y1 - y0;
        final float aspect = (float) desktop / MonitorGlass.HEIGHT;
        float w = gw;
        float h = gw / aspect;
        if (h > gh) {
            h = gh;
            w = gh * aspect;
        }
        final float left = x0 + (gw - w) / 2;
        final float top = y0 + (gh - h) / 2;
        return new float[] {left, top, left + w, top + h};
    }

    /* A big screen's front: its bezel round all of it, one chin with the maker's mark, and the dark glass. */
    private static void frame(final GuiGraphics g, final int width, final int height, final MonitorKind kind,
                              final PanelGlass glass) {
        final Bezels bezels = BEZELS.get();
        // Quince's displays are aluminium round their glass; the Standard's is black glass to its rim over aluminium.
        final int bezel = switch (kind.rim()) {
            case STANDARD -> bezels.standard();
            case TRANSITION -> bezels.transition();
            case ADVANCED -> bezels.color();
            case ALUMINIUM -> bezels.quince();
            case BLACK_GLASS -> bezels.quinceGlass();
            case EXA -> bezels.exa();
        };
        final int chin = switch (kind.rim()) {
            case STANDARD -> bezels.standardChin();
            case TRANSITION -> bezels.transitionStrip();
            case ADVANCED -> bezels.colorChin();
            case ALUMINIUM, BLACK_GLASS -> bezels.quince();
            case EXA -> bezels.exa();
        };
        final int glassBottom = glass.bottom();
        g.fill(0, 0, width, height, bezel);
        g.fill(0, glassBottom + 1, width, height, chin);
        g.fill(glass.left(), glass.top(), glass.right(), glassBottom, bezels.glass());
        if (kind.rim() == MonitorKind.Rim.EXA) {
            // The Exa's titanium chin carries its cyan light line under the whole glass.
            g.fill(glass.left(), glassBottom + 2, glass.right(), glassBottom + 3, bezels.exaLine());
        }
        // The maker's mark, higher and finer on a chin too thin for it.
        final boolean thin = glass.chin() <= THIN_CHIN;
        final int mark = width / 2;
        final int markY = glassBottom + (thin ? 4 : 6);
        g.fill(mark - 8, markY, mark + 8, markY + (thin ? 1 : 2), bezels.mark());
    }

    /** The key a big screen's front is kept under, apart from the picture of the monitor at the same place. */
    private record FrameKey(BlockPos origin) {
    }

    /** The key a monitor's own menu is kept under while it says the monitor has no video memory. */
    private record OsdKey(BlockPos monitor) {
    }

    /** The key a monitor's own menu is kept under while it says no computer is in reach. */
    private record RuleKey(BlockPos monitor) {
    }

    private record Bezels(int transition, int transitionStrip, int standard, int standardChin, int color,
                          int colorChin, int glass, int mark, int quince, int quinceGlass, int exa, int exaLine) {
    }
}
