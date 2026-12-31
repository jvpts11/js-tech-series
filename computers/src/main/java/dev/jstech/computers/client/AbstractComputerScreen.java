/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.jstech.computers.client.monitor.ITouchGlass;
import dev.jstech.computers.client.monitor.MonitorTubes;
import dev.jstech.computers.client.os.SharedFields;
import dev.jstech.computers.client.os.SharedScreen;
import dev.jstech.computers.client.theme.MonitorFrameStyle;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.menu.IMonitorMenu;
import dev.jstech.computers.menu.MonitorSessionMenu;
import dev.jstech.core.client.live.TubeFilter;
import dev.jstech.core.client.gui.theme.EraTheme;
import dev.jstech.core.jstechseries.theme.client.EraThemes;
import dev.jstech.core.jstechseries.theme.client.JsTechTheme;
import dev.jstech.core.client.recipeview.IKeepsViewersClear;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.client.gui.screen.CoreContainerScreen;
import dev.jstech.core.client.gui.screen.IPanelScreen;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * Base for the computing container screens. It resolves the screen's per-era skin and binds it for the render pass,
 * so every computing screen paints in the host computer's hardware-era theme; a screen with no host era (a topology
 * element, a board-less assembly, a program with no era source) falls back to the frozen STANDARD skin. It also
 * writes a machine's own words as a text wall. The mouse test against a rectangle and the menu buttons come from
 * J's Core's container screen.
 */
public abstract class AbstractComputerScreen<T extends AbstractContainerMenu> extends CoreContainerScreen<T>
        implements IKeepsViewersClear, ITouchGlass, IPanelScreen {

    /** The skin this screen paints with for the current render pass; STANDARD until {@link #init} resolves it. */
    protected EraTheme theme = EraThemes.STANDARD;
    /**
     * Whether this screen draws a monitor's face in the world rather than the screen a player has open: it is the
     * same screen drawing the same thing, but nobody is at it, so it tells the server nothing and never closes.
     */
    private final boolean face;
    /** What is typed and chosen here, when that is the machine's ({@link #share}); null on one that shares none. */
    @Nullable
    private SharedScreen shared;

    /**
     * Where a label goes when the screen draws none.
     *
     * <p>A computer screen that fills a monitor writes its own headings and has no use for the two a
     * container screen puts up by itself, and there is no switch for turning them off; putting them far
     * enough out is how it is done.
     */
    protected static final int OFF_SCREEN = -10_000;

    /** The size a machine's own words are written at, and the step from one line of them to the next. */
    protected static final float WALL_SCALE = TextWall.SCALE;
    protected static final int WALL_ROW = TextWall.ROW;

    /** A pointer far off the glass, for a face, which nothing on it should light up for. */
    private static final int FAR = -10_000;

    /** Set while a screen is being built to draw a face, which its constructor reads. */
    private static boolean buildingFace;

    protected AbstractComputerScreen(final T menu, final Inventory playerInventory, final Component title) {
        super(menu, playerInventory, title);
        this.face = buildingFace;
    }

    /**
     * Builds a screen to draw a monitor's face in the world, the way {@code make} builds it, laid out as it would be
     * on a game window just bigger than its glass by {@code aroundX} and {@code aroundY}, so the glass stands at half
     * of each from the corner.
     */
    public static <S extends AbstractComputerScreen<?>> S face(final Supplier<S> make, final int aroundX,
                                                               final int aroundY) {
        buildingFace = true;
        final S screen;
        try {
            screen = make.get();
        } finally {
            buildingFace = false;
        }
        screen.init(Minecraft.getInstance(), screen.imageWidth + aroundX, screen.imageHeight + aroundY);
        return screen;
    }

    /** How wide this screen's glass is drawn. */
    public final int glassWidth() {
        return imageWidth;
    }

    /** How tall this screen's glass is drawn. */
    public final int glassHeight() {
        return imageHeight;
    }

    /**
     * Draws this screen as a monitor's face: what it draws when it is open, with no pointer anywhere on it, and
     * without the game's dimming of the world behind it or the tube, which the face is given after.
     */
    public final void paintFace(final GuiGraphics g, final float partialTick) {
        JsTechTheme.bind(theme);
        try {
            renderBg(g, partialTick, FAR, FAR);
            for (final Renderable widget : renderables) {
                widget.render(g, FAR, FAR, partialTick);
            }
            g.pose().pushPose();
            g.pose().translate(leftPos, topPos, 0);
            renderLabels(g, FAR, FAR);
            g.pose().popPose();
        } finally {
            JsTechTheme.unbind();
        }
    }

    /** Moves this screen on by one tick as a monitor's face, as it would move on with the screen open. */
    public final void tickFace() {
        containerTick();
    }

    /**
     * Draws this screen held on a touch monitor's glass, with the finger as the mouse: what it draws when it is open,
     * its slots included, without the game's dimming behind it or anything the rest of the game draws over a screen.
     */
    @Override
    public final void paintTouched(final GuiGraphics g, final int fingerX, final int fingerY, final float partialTick) {
        beforeFrame();
        JsTechTheme.bind(theme);
        try {
            renderBg(g, partialTick, fingerX, fingerY);
            for (final Renderable widget : renderables) {
                widget.render(g, fingerX, fingerY, partialTick);
            }
            RenderSystem.disableDepthTest();
            g.pose().pushPose();
            g.pose().translate(leftPos, topPos, 0);
            hoveredSlot = null;
            for (final Slot slot : menu.slots) {
                if (slot.isActive()) {
                    renderSlot(g, slot);
                    if (isHovering(slot.x, slot.y, 16, 16, fingerX, fingerY)) {
                        hoveredSlot = slot;
                    }
                }
            }
            renderLabels(g, fingerX, fingerY);
            g.pose().popPose();
            RenderSystem.enableDepthTest();
        } finally {
            JsTechTheme.unbind();
        }
        renderOver(g, fingerX, fingerY, partialTick);
    }

    /** A machine's screen is typed at: its prompt, its setup, its menus all take the keyboard. */
    @Override
    public boolean takesTyping() {
        return true;
    }

    /** Never sees itself out while it draws a face: nobody is at it to leave. */
    @Override
    public void onClose() {
        if (!face) {
            // Said while the player is still at the screen: the machine hears nothing from one who has left it.
            if (this.shared != null) {
                this.shared.tell();
            }
            super.onClose();
        }
    }

    /**
     * Has what is typed and chosen here be the machine's, for everybody at its {@code screen}: {@code shares} declares
     * it as a program declares what is in its window, and is asked again each time, since the screen turns its pages.
     */
    protected final void share(final IHostAddress host, final MonitorSessionMenu.Phase screen,
                               final Consumer<SharedFields> shares) {
        this.shared = new SharedScreen(host, screen, shares);
    }

    /** The player pressed a key or clicked, so what the screen shows is theirs to tell the machine. */
    protected final void touched() {
        if (this.shared != null) {
            this.shared.touched();
        }
    }

    /** Shows what somebody at the machine's screen typed and chose on it, while this draws a monitor's face. */
    public final void showShared(final String state) {
        if (this.shared != null) {
            this.shared.show(state);
        }
    }

    /** Whether this screen draws a monitor's face in the world rather than a screen a player has open. */
    protected final boolean onFace() {
        return face;
    }

    /** Tells the server, unless this screen draws a face, which nobody is at to tell it anything. */
    protected final void send(final CustomPacketPayload payload) {
        if (!face) {
            PacketDistributor.sendToServer(payload);
        }
    }

    /**
     * Stands the window where a window {@code anchorHeight} tall would be centred, lifted when the window is now
     * taller so its bottom still ends on the screen. A screen whose height changes after it opens (its state arrived,
     * or another tab is shown) calls this so it never runs off the bottom; returns how far the top moved, for the
     * widgets placed once at open.
     */
    protected final int placeVertically(final int anchorHeight) {
        final int centred = Math.max(0, (height - anchorHeight) / 2);
        final int top = Math.max(0, Math.min(centred, height - imageHeight));
        final int moved = top - topPos;
        topPos = top;
        return moved;
    }

    /** Draws one line of a text wall with its top left corner at {@code (x, y)}. */
    protected void wall(final GuiGraphics g, final String line, final int x, final int y, final int color) {
        TextWall.draw(g, font, line, x, y, color);
    }

    /** The same, centred on {@code cx}. */
    protected void wallCentered(final GuiGraphics g, final String line, final int cx, final int y, final int color) {
        TextWall.centered(g, font, line, cx, y, color);
    }

    /** The same, ending at {@code right} rather than starting at a left edge. */
    protected void wallRight(final GuiGraphics g, final String line, final int right, final int y, final int color) {
        TextWall.right(g, font, line, right, y, color);
    }

    /** How wide that line comes out at wall size, in screen pixels. */
    protected int wallWidth(final String line) {
        return TextWall.width(font, line);
    }

    /** That line cut to the room it has, so a name somebody else chose cannot run past its column. */
    protected String wallClip(final String line, final int room) {
        return TextWall.clip(font, line, room);
    }

    /** That line broken at its spaces into rows no wider than the room they have, at wall size. */
    protected List<String> wallWrap(final String line, final int room) {
        final List<String> rows = new ArrayList<>();
        String row = "";
        for (final String word : line.split(" ")) {
            final String longer = row.isEmpty() ? word : row + " " + word;
            if (!row.isEmpty() && wallWidth(longer) > room) {
                rows.add(row);
                row = word;
            } else {
                row = longer;
            }
        }
        if (!row.isEmpty()) {
            rows.add(row);
        }
        return rows;
    }

    /**
     * The block this screen is shown on, so the frame round it is that block's: a monitor's, or the face of one of
     * Quince's all-in-ones, which is its own screen. Null for a screen shown on no block.
     */
    @Nullable
    protected BlockPos screenPos() {
        final IHostAddress screen = screenAddress();
        return screen == null ? null : screen.blockPos();
    }

    /**
     * The glass this screen is shown on, so the frame round it is that glass's: a monitor's, the face of one of
     * Quince's all-in-ones, or a notebook's lid, held up or on a desk. Null for a screen shown on none.
     */
    @Nullable
    protected IHostAddress screenAddress() {
        return this.menu instanceof IMonitorMenu monitor ? monitor.screenAddress() : null;
    }

    /**
     * The hardware era whose skin this screen should wear, or {@code null} to use the STANDARD default. The base
     * returns {@code null}; a screen running on a host computer overrides this to report its host's era so the GUI
     * adopts that era's skin. Resolved fresh every {@link #containerTick}, so inserting or removing a board repaints
     * the GUI in the new era live.
     */
    @Nullable
    protected Era screenEra() {
        return null;
    }

    /**
     * Outer bounds of the monitor body drawn around this screen's glass (the bezel and its chin), in screen
     * coordinates. A recipe viewer placing its panel beside the monitor reads this so the panel sits next to the
     * bezel rather than over it.
     */
    public MonitorFrameStyle.Geometry frameBounds() {
        return MonitorFrame.boundsOf(leftPos, topPos, imageWidth, imageHeight, screenEra(), screenAddress());
    }

    /** The monitor body: the recipe viewers' lists sit beside it rather than over its bezel. */
    @Override
    public List<Rect2i> areasKeptClear() {
        final MonitorFrameStyle.Geometry body = frameBounds();
        return List.of(new Rect2i(body.x(), body.y(), body.w(), body.h()));
    }

    /*
     * What has to fit the window: on a monitor, the glass and the monitor round it, kept centred as the glass is, so a
     * small window lowers the interface's scale far enough for the frame's top and its chin too; the glass alone left
     * them out of the window. A screen on no monitor draws its image alone.
     */
    @Override
    public int panelWidth() {
        if (!(menu instanceof IMonitorMenu)) {
            return imageWidth;
        }
        final MonitorFrameStyle.Geometry frame = frameBounds();
        return imageWidth + 2 * Math.max(0, Math.max(leftPos - frame.x(), frame.right() - leftPos - imageWidth));
    }

    @Override
    public int panelHeight() {
        if (!(menu instanceof IMonitorMenu)) {
            return imageHeight;
        }
        final MonitorFrameStyle.Geometry frame = frameBounds();
        return imageHeight + 2 * Math.max(0, Math.max(topPos - frame.y(), frame.bottom() - topPos - imageHeight));
    }

    @Override
    protected void init() {
        super.init();
        this.theme = EraThemes.ofNullable(screenEra());
        if (this.shared != null && !face) {
            this.shared.opened();
        }
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        // Re-resolve so a board swap (which changes the host era) updates the skin without reopening the GUI.
        this.theme = EraThemes.ofNullable(screenEra());
        if (this.shared != null && !face) {
            this.shared.tick();
        }
    }

    @Override
    public void removed() {
        if (this.shared != null) {
            this.shared.closed();
        }
        super.removed();
    }

    @Override
    public void render(final GuiGraphics graphics, final int mouseX, final int mouseY, final float partialTick) {
        beforeFrame();
        /*
         * Bind this screen's era skin for the render pass (background, widgets, labels) and always restore the
         * default afterwards, so any unthemed draw stays on the frozen STANDARD look. A subclass that overrides
         * render still routes through here via super.render(), so its background and widgets get the bound skin;
         * its post-super draws are tooltips (vanilla-styled, palette-agnostic) so they are unaffected by the skin.
         */
        JsTechTheme.bind(theme);
        try {
            super.render(graphics, mouseX, mouseY, partialTick);
        } finally {
            JsTechTheme.unbind();
        }
        /*
         * A screen on a monitor reaches the player through the monitor's tube: a monochrome one shows every colour as
         * its phosphor, the sixteen-colour one as the nearest of its sixteen. Done to the whole glass once it is drawn,
         * so whatever drew on it goes through the tube.
         */
        if (menu instanceof IMonitorMenu at) {
            TubeFilter.filterScreen(graphics, leftPos, topPos, imageWidth, imageHeight,
                    MonitorTubes.tubeAt(at.screenAddress().blockPos()));
        }
        renderOver(graphics, mouseX, mouseY, partialTick);
    }

    /** Readies what this screen shows for a frame, before any of it is drawn; nothing by default. */
    protected void beforeFrame() {
    }

    /**
     * Draws what goes over the finished screen (a question it has up, a tooltip of its own), whether it is open or held
     * on a touch monitor's glass; nothing by default.
     */
    protected void renderOver(final GuiGraphics g, final int mouseX, final int mouseY, final float partialTick) {
    }
}
