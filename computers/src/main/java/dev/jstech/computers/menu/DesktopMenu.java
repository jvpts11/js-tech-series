/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.menu;

import dev.jstech.computers.registry.ComputingMenus;
import dev.jstech.computers.blockentity.IWatchedConsole;
import dev.jstech.computers.glasses.GlassesDesktop;
import dev.jstech.computers.gui.layout.NetworkInteractorLayout;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.DesktopWindowsPayload;
import dev.jstech.computers.operation.payload.MachineAtPayload;
import dev.jstech.computers.remote.RemoteSessions;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.EraCodecs;
import dev.jstech.core.menu.CoreMenu;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.function.Predicate;

/**
 * The server-side menu the Frames desktop opens on. It carries the bound monitor and host positions plus
 * the installed OS id and the machine name, so the client can rebuild the desktop shell. Being a real
 * menu (rather than a client-only screen) gives the desktop a synchronised carried cursor and lets the
 * inventory slots a window shows be true container slots, the basis for drag, shift-click and moving
 * items for real.
 *
 * <p>It holds the player's 36 inventory slots ({@link NetworkInteractorSlot}, indices 0-35 in vanilla
 * order: 27 main + 9 hotbar). Their on-screen position is rewritten every tick by the desktop screen to
 * the focused Network Interactor window's inventory zone, and they are gated by {@link #slotsActive()} so
 * they only render and accept input while that window is the front, non-minimized one. The vanilla
 * container then drives the cursor, drag, and shift-click for free.
 */
public class DesktopMenu extends CoreMenu implements IMonitorMenu {

    /** Count of player inventory slots: 27 main + 9 hotbar. */
    public static final int INVENTORY_SLOTS = 36;
    /** How far the desktop's screen reaches, at the monitor showing the host. */
    private static final double REACH = 8.0;

    /** The vanilla inventory index for a menu slot: menu slots 0-26 are main (inv 9-35), 27-35 the hotbar (inv 0-8). */
    private static int inventoryIndexFor(final int menuSlot) {
        return menuSlot < 27 ? menuSlot + 9 : menuSlot - 27;
    }

    private final Inventory playerInventory;
    private final IHostAddress screen;
    private final IHostAddress host;
    private final ResourceLocation osId;
    private final String name;
    /** The host computer's RAM in megabytes, and what its system, desktop and services already hold of it. */
    private final int ramTotalMb;
    private final int ramReservedMb;
    /** The host's era, which says what each window it opens holds; null when the machine has none to tell. */
    @Nullable
    private final Era era;
    /* The machine's open windows as the desktop opened, read from the open buffer on the player's game. */
    @Nullable
    private DesktopWindowsPayload openingWindows;
    /* The scale the machine's desktop is drawn at, in percent, 0 for its system's own; read from the open buffer. */
    private int openingScale;
    /* What the player wears and holds in the other hand, which the 36 slots of this menu do not tell. */
    private final ShownInventory shownInventory;

    /** Whether the 36 inventory slots are live this frame (true only while a Network Interactor window is focused). */
    private boolean slotsActive;
    /** The slot-zone origin/viewport the slots were last laid out at, so a relayout only happens when it moves. */
    private int laidOutX = Integer.MIN_VALUE;
    private int laidOutY = Integer.MIN_VALUE;
    private int laidOutVpTop = Integer.MIN_VALUE;
    private int laidOutVpBottom = Integer.MIN_VALUE;

    // The desktop environment the screen draws (the OS's bundled one, or the Linux package installed).
    private final ResourceLocation desktopId;

    public DesktopMenu(final int containerId, final Inventory playerInventory, final IHostAddress screen,
                       final IHostAddress host, final ResourceLocation osId, final String name,
                       final int ramTotalMb, final int ramReservedMb) {
        this(containerId, playerInventory, screen, host, osId, osId, name, ramTotalMb, ramReservedMb);
    }

    public DesktopMenu(final int containerId, final Inventory playerInventory, final IHostAddress screen,
                       final IHostAddress host, final ResourceLocation osId, final ResourceLocation desktopId,
                       final String name, final int ramTotalMb, final int ramReservedMb) {
        this(containerId, playerInventory, screen, host, osId, desktopId, name, ramTotalMb, ramReservedMb, null);
    }

    /**
     * The same, on a machine of {@code era}, whose programs hold what programs hold on a machine of that age: the
     * desktop of the machine at {@code host}, on the glass at {@code screen}, a monitor's or a notebook's.
     */
    public DesktopMenu(final int containerId, final Inventory playerInventory, final IHostAddress screen,
                       final IHostAddress host, final ResourceLocation osId, final ResourceLocation desktopId,
                       final String name, final int ramTotalMb, final int ramReservedMb,
                       @Nullable final Era era) {
        super(ComputingMenus.DESKTOP_MENU.get(), containerId, playerInventory,
                validity(playerInventory.player.level(), screen, host));
        this.playerInventory = playerInventory;
        this.screen = screen;
        this.host = host;
        this.osId = osId;
        this.desktopId = desktopId == null ? osId : desktopId;
        this.name = name;
        this.ramTotalMb = ramTotalMb;
        this.ramReservedMb = ramReservedMb;
        this.era = era;
        this.shownInventory = new ShownInventory(playerInventory.player, INVENTORY_SLOTS);
        MachineAtPayload.tell(playerInventory.player, host);
        /*
         * The player's 36 inventory slots in vanilla order: 27 main (indices 9-35) then 9 hotbar (0-8). The
         * x/y are placeholders, and the client recreates them with real positions when a window shows them
         * (Slot.x/y are final in 1.21.1, so following a moving window means rebuilding the slot at the new spot).
         */
        final Slot[] inventorySlots = new Slot[INVENTORY_SLOTS];
        for (int i = 0; i < INVENTORY_SLOTS; i++) {
            inventorySlots[i] = new NetworkInteractorSlot(playerInventory, inventoryIndexFor(i), 0, 0,
                    this::slotsActive, true);
        }
        slots(inventorySlots);
        IWatchedConsole.opened(playerInventory.player, host);
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        shownInventory.tell();
    }

    @Override
    public void removed(final Player player) {
        super.removed(player);
        IWatchedConsole.closed(player, host);
        GlassesDesktop.closed(player, host);
    }

    /** Whether the inventory slots are currently live; the desktop screen sets this each tick. */
    public boolean slotsActive() {
        return slotsActive;
    }

    /** Lets the desktop screen turn the inventory slots on (front Network Interactor window) or off. */
    public void setSlotsActive(final boolean value) {
        if (!value) {
            /*
             * Invalidate the layout cache while the slots are inactive, so the next activation always rebuilds
             * the slot objects, even if a new window opens at exactly the same origin the last one used.
             */
            laidOutX = Integer.MIN_VALUE;
            laidOutY = Integer.MIN_VALUE;
            laidOutVpTop = Integer.MIN_VALUE;
            laidOutVpBottom = Integer.MIN_VALUE;
        }
        this.slotsActive = value;
    }

    /**
     * Client-only: lays the 36 inventory slots out with their top-left at {@code (originX, originY)} in screen
     * space, using the standard 9-wide, 4-row grid with an 18px pitch (3 main rows then the hotbar). Because
     * {@link Slot}'s {@code x}/{@code y} are final, following a moving window means
     * rebuilding each slot at its new spot; this only runs when the origin or viewport actually changed, so a
     * still window (and any in-progress drag) keeps its slot instances. The vanilla index is preserved, so server
     * sync (which is purely by slot index) is unaffected.
     *
     * <p>{@code viewportTop}/{@code viewportBottom} are the screen-space bounds of the window's scrollable band:
     * a row whose 18px cell does not sit fully inside it is built {@code visible == false}, so a window shrunk
     * small enough to scroll the inventory does not render or hit-test rows past its edges.
     */
    public void layoutInventory(final int originX, final int originY, final int viewportTop,
                                final int viewportBottom) {
        if (originX == laidOutX && originY == laidOutY
                && viewportTop == laidOutVpTop && viewportBottom == laidOutVpBottom) {
            return;
        }
        laidOutX = originX;
        laidOutY = originY;
        laidOutVpTop = viewportTop;
        laidOutVpBottom = viewportBottom;
        final int mainCells = 3 * NetworkInteractorLayout.INV_COLS;
        for (int i = 0; i < INVENTORY_SLOTS; i++) {
            final int row = i < mainCells ? i / NetworkInteractorLayout.INV_COLS : 3;
            final int col = i < mainCells ? i % NetworkInteractorLayout.INV_COLS : i - mainCells;
            /*
             * Use the SAME row offset the app draws the slot backgrounds with (which adds the hotbar gap before
             * row 3), so the real slots line up with their backgrounds instead of diverging on the hotbar.
             */
            final int cellTop = originY
                    + NetworkInteractorLayout.rowYOffset(row);
            final boolean visible = cellTop >= viewportTop
                    && cellTop + NetworkInteractorLayout.CELL <= viewportBottom;
            final NetworkInteractorSlot slot =
                    new NetworkInteractorSlot(playerInventory, inventoryIndexFor(i),
                            originX + col * NetworkInteractorLayout.CELL, cellTop, this::slotsActive, visible);
            slot.index = i;
            slots.set(i, slot);
        }
    }

    public static DesktopMenu fromNetwork(final int containerId, final Inventory playerInventory,
                                          final RegistryFriendlyByteBuf buf) {
        final IHostAddress monitor = IHostAddress.STREAM_CODEC.decode(buf);
        final IHostAddress host = IHostAddress.STREAM_CODEC.decode(buf);
        final ResourceLocation os = buf.readResourceLocation();
        final ResourceLocation desktop = buf.readResourceLocation();
        final String machineName = buf.readUtf();
        final int ramTotalMb = buf.readVarInt();
        final int ramReservedMb = buf.readVarInt();
        final Era era = EraCodecs.orNone(buf.readVarInt());
        final DesktopMenu menu = new DesktopMenu(containerId, playerInventory, monitor, host, os, desktop,
                machineName, ramTotalMb, ramReservedMb, era);
        menu.openingWindows = DesktopWindowsPayload.STREAM_CODEC.decode(buf);
        menu.openingScale = buf.readVarInt();
        return menu;
    }

    /**
     * The machine's open windows as the desktop opened, on the player's game: laid out before the first frame, which
     * showed the bare wallpaper until the machine answered. Null on the server.
     */
    @Nullable
    public DesktopWindowsPayload openingWindows() {
        return openingWindows;
    }

    /** The scale the machine's desktop is drawn at in percent, 0 for its system's own; known before the first frame. */
    public int openingScale() {
        return openingScale;
    }

    /**
     * The full open buffer: positions, OS id, desktop environment id, name, the RAM, what is already held of it, the
     * machine's era, which says what each window holds, the windows it has open, and the scale it is drawn at.
     */
    public static void writeOpenBuffer(final RegistryFriendlyByteBuf buf, final IHostAddress screen,
                                       final IHostAddress host, final ResourceLocation osId,
                                       final ResourceLocation desktopId, final String name,
                                       final int ramTotalMb, final int ramReservedMb,
                                       @Nullable final Era era, final DesktopWindowsPayload windows,
                                       final int scale) {
        IHostAddress.STREAM_CODEC.encode(buf, screen);
        IHostAddress.STREAM_CODEC.encode(buf, host);
        buf.writeResourceLocation(osId);
        buf.writeResourceLocation(desktopId == null ? osId : desktopId);
        buf.writeUtf(name);
        buf.writeVarInt(ramTotalMb);
        buf.writeVarInt(ramReservedMb);
        buf.writeVarInt(EraCodecs.placeOf(era));
        DesktopWindowsPayload.STREAM_CODEC.encode(buf, windows);
        buf.writeVarInt(scale);
    }

    /** The desktop environment the screen draws (equals the OS id for the Frames editions). */
    public ResourceLocation desktopId() {
        return desktopId;
    }

    /** What the host computer may promise in megabytes: its RAM and the swap behind it. */
    public int ramTotalMb() {
        return ramTotalMb;
    }

    /** What the system, its desktop and its services held when the desktop opened, in megabytes. */
    public int ramReservedMb() {
        return ramReservedMb;
    }

    /** The host's era, which says what each window it opens holds; null when the machine has none to tell. */
    @Nullable
    public Era era() {
        return era;
    }

    @Override
    public IHostAddress screenAddress() {
        return screen;
    }

    @Override
    public IHostAddress hostAddress() {
        return host;
    }

    public ResourceLocation osId() {
        return osId;
    }

    public String machineName() {
        return name;
    }

    @Override
    public ItemStack quickMoveStack(final Player player, final int index) {
        // Shift-click deposits through NiShiftInsertPayload, so the menu itself moves nothing.
        return ItemStack.EMPTY;
    }

    /**
     * Valid while the screen still exists and shows this computer (a monitor may be showing it because it is cabled
     * to it, or because a Remote Control session put it there; an all-in-one shows itself on its own glass), the
     * player can still reach that screen, and the machine has not died under it: powering off or pulling the system
     * disk closes the desktop.
     */
    private static Predicate<Player> validity(final Level level, final IHostAddress screen,
                                              final IHostAddress host) {
        /*
         * A remote session (computers/docs/design/programs.md) shows the far desktop on the screen of the computer it
         * was connected from: the screen shows that one, and the session is what joins the two.
         */
        final Predicate<Player> remote = player -> RemoteSessions.of(player.getUUID())
                .filter(session -> session.far().equals(host))
                .map(session -> IMonitorMenu.atScreen(level, screen, session.via(), REACH).test(player))
                .orElse(false);
        // Shown in the air by a pair of glasses, it is there for as long as they are worn and reach the network.
        return IMonitorMenu.atScreen(level, screen, host, REACH).or(remote)
                .or(player -> GlassesDesktop.shows(player, host))
                .and(player -> CommandPromptMenu.sessionAlive(level, host));
    }
}
