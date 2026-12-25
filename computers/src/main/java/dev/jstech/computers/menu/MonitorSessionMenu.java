/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.menu;

import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.notebook.NotebookCarry;
import dev.jstech.computers.operation.payload.MachineAtPayload;
import dev.jstech.computers.registry.ComputingMenus;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.core.id.IStableId;
import dev.jstech.core.id.StableIds;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.EraCodecs;
import dev.jstech.core.menu.CoreMenu;
import dev.jstech.core.menu.MenuValidity;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.function.Predicate;

/**
 * A session on a monitor that is not a system: the self-test, the boot manager, the firmware setup, a system
 * coming up, an installer, and the switch that says which machine of a rack a monitor shows.
 *
 * <p>Every one of these used to be a bare screen the server pushed at a player with a packet, which made them
 * a second kind of computer screen with none of the things the first kind gets for free. They wore the newest
 * machine's monitor whatever machine they were on, because nothing told them the era. A recipe viewer never
 * appeared beside them, because a viewer sits beside a menu. And the server was never told when one closed,
 * so a player who walked away was still counted as watching and the next page of an installer was put in
 * front of them in the middle of a field.
 *
 * <p>So they are menus now, like every other computer screen. It holds no slots: what is on the glass keeps
 * arriving by its own packet, and this carries only who is being looked at, on which monitor, and which of
 * the sessions it is, so the client knows which screen to open and the server knows who is still watching.
 */
public class MonitorSessionMenu extends CoreMenu implements IMonitorMenu {

    private final IHostAddress screen;
    private final IHostAddress host;
    @Nullable
    private final Era era;
    private final Phase phase;
    /* What the player picks up while the session stands, which a menu with no slots would not tell. */
    private final ShownInventory shownInventory;

    /** How far from the glass a session survives, the vanilla reach a container is closed past. */
    private static final double REACH = 8.0;

    public MonitorSessionMenu(final int containerId, final Inventory playerInventory, final IHostAddress screen,
                              final IHostAddress host, @Nullable final Era era, final Phase phase) {
        super(ComputingMenus.MONITOR_SESSION_MENU.get(), containerId, playerInventory,
                validity(playerInventory.player.level(), screen, host, phase));
        this.screen = screen;
        this.host = host;
        this.era = era;
        this.phase = phase;
        this.shownInventory = new ShownInventory(playerInventory.player);
        MachineAtPayload.tell(playerInventory.player, host);
    }

    public static MonitorSessionMenu fromNetwork(final int containerId, final Inventory playerInventory,
                                                 final RegistryFriendlyByteBuf buf) {
        final IHostAddress screen = IHostAddress.STREAM_CODEC.decode(buf);
        final IHostAddress host = IHostAddress.STREAM_CODEC.decode(buf);
        final Era era = EraCodecs.orNone(buf.readVarInt());
        final Phase phase = Phase.byId(buf.readVarInt());
        return new MonitorSessionMenu(containerId, playerInventory, screen, host, era, phase);
    }

    /** Writes what the client rebuilds this from: the glass and the machine, the machine's era, and which session. */
    public static void writeOpenBuffer(final RegistryFriendlyByteBuf buf, final IHostAddress screen,
                                       final IHostAddress host, @Nullable final Era era,
                                       final Phase phase) {
        IHostAddress.STREAM_CODEC.encode(buf, screen);
        IHostAddress.STREAM_CODEC.encode(buf, host);
        buf.writeVarInt(EraCodecs.placeOf(era));
        buf.writeVarInt(phase.id());
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        this.shownInventory.tell();
    }

    @Override
    public IHostAddress screenAddress() {
        return this.screen;
    }

    @Override
    public IHostAddress hostAddress() {
        return this.host;
    }

    /** The machine's generation, which is the monitor its screen wears and the skin its setup is drawn in. */
    @Nullable
    public Era hardwareEra() {
        return this.era;
    }

    public Phase phase() {
        return this.phase;
    }

    /**
     * Whether that player is already holding this machine's session of that phase.
     *
     * <p>The one question worth asking before opening one: opening a menu tears the client's screen down and
     * builds it again out of whatever the machine last sent, so doing it to somebody already in the session
     * throws away the page that has just arrived and puts back the one before it.
     */
    public static boolean isShowing(final Player player, final IHostAddress host, final Phase phase) {
        return player.containerMenu instanceof MonitorSessionMenu open
                && open.hostAddress().equals(host) && open.phase() == phase;
    }

    // No slots: what is on the glass keeps arriving by its own packet, so there is nothing here to shift-click.
    @Override
    public ItemStack quickMoveStack(final Player player, final int index) {
        return ItemStack.EMPTY;
    }

    /**
     * Open while the machine is still a machine and the player is still at the glass showing it.
     *
     * <p>Reach is measured at the monitor, not at the computer, because that is where the player is standing;
     * a machine opened at itself has no monitor to stand at, so the machine is the place. Nothing here asks
     * what the machine is doing: a self-test that ends, a system that comes up and an installer that finishes
     * all hand over to the next screen themselves, and closing this on them would take the monitor dark in
     * between. Only whether it still has power: a session of a machine that went dark (its supply ran dry, its
     * switch was pressed) ends with it, rather than standing frozen on the glass. A crash page stands past its
     * power, as it goes dark by itself, and a rack's switch shows a rack whatever its machines do.
     */
    private static Predicate<Player> validity(final Level level, final IHostAddress screen, final IHostAddress host,
                                              final Phase phase) {
        final boolean standsDark = phase == Phase.SYSTEM_CRASH || phase == Phase.KVM;
        final Predicate<Player> hostIsMachine = player -> Hosts.at(level, host) instanceof IOsHost machine
                && (standsDark || machine.isRunning());
        /*
         * A monitor switched to another machine of the same rack is no longer showing this one, and what is
         * drawn here belongs to a machine the player is not looking at any more; a monitor broken or replaced
         * shows nothing at all. A machine opened at itself is its own place: its block, or its notebook in hand.
         */
        final Predicate<Player> atGlass = !screen.equals(host) ? IMonitorMenu.atScreen(level, screen, host, REACH)
                : switch (host) {
                    case IHostAddress.Block block -> MenuValidity.near(level, block.pos(), REACH);
                    case IHostAddress.Notebook notebook -> player -> NotebookCarry.holds(player, notebook.id());
                };
        return hostIsMachine.and(atGlass);
    }

    /**
     * Which session a monitor is showing, which is what decides the screen the client opens.
     *
     * <p>Each says which number it goes by rather than being read by its place in this list, so the order
     * they are written in here is nobody's business but the reader's.
     */
    public enum Phase implements IStableId {

        /** The power-on self-test, and the failure it ends on when there is nothing to boot. */
        POST(0),

        /** The boot manager, listing every disk that carries a system. */
        BOOT_MENU(1),

        /** A system coming up, between the self-test ending and the desktop or the prompt opening. */
        SYSTEM_BOOT(2),

        /** The firmware setup: boot order, hardware, storage. */
        FIRMWARE(3),

        /** A system's own installer, on the page it has reached. */
        INSTALLER(4),

        /** The plain copy of a system onto a disk, and what it ends on, finished or refused. */
        INSTALL_PROGRESS(5),

        /** The switch that says which machine of a rack this monitor shows. */
        KVM(6),

        /** The page a system crashed onto, standing until the machine starts over or the monitor goes dark. */
        SYSTEM_CRASH(7),

        /**
         * The text screen of an operating system a player wrote with a shell of its own and no desktop
         * (computers/docs/design/player-systems.md), which the system writes on and hears the keys of.
         */
        PLAYER_SCREEN(8),

        /** The Rescue Stick's boot menu and tools, started in place of the machine's system. */
        RESCUE(9);

        private static final StableIds<Phase> IDS = StableIds.of(Phase.class);

        private final int id;

        Phase(final int id) {
            this.id = id;
        }

        /** The phase that declares {@code id}; an id no phase declares reads as the self-test. */
        public static Phase byId(final int id) {
            return IDS.byId(id, POST);
        }

        @Override
        public int id() {
            return this.id;
        }
    }
}
