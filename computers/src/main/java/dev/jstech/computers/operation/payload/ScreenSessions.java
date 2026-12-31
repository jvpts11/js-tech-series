/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload;

import dev.jstech.computers.block.MonitorBlock;
import dev.jstech.computers.blockentity.IServerHost;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.menu.CommandPromptMenu;
import dev.jstech.computers.menu.ComputerTerminalMenu;
import dev.jstech.computers.menu.DesktopMenu;
import dev.jstech.computers.menu.MonitorSessionMenu;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiConsumer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import org.jetbrains.annotations.Nullable;

/**
 * The computer screens the server opened for each player that are not container menus, and the desktop each
 * player last closed.
 *
 * <p>The firmware setup, the power-on self-test, the installer's last prompt and the KVM channel picker are
 * plain screens: the server tells the client what to show and holds no menu for them. What they send back
 * still has to be shown to come from a player the server put that machine in front of. That used to be a note
 * the server kept per player, because those screens were not menus and nothing else knew who was looking at
 * what. They are menus now, so the menu a player has open is the note, and it cannot fall out of step.
 *
 * <p>A desktop that closes tells the machine which windows it leaves open, and that word reaches the server
 * after the menu it came from has already gone. So the desktop a player closes is remembered for a moment,
 * and only for the machine it was showing.
 */
public final class ScreenSessions {

    /** How long a closed desktop's last word is still taken, in ticks. */
    private static final long CLOSING_TICKS = 40;

    /* A desktop closed: where, whose, when, and for a rack's which of its servers it was, -1 for any other machine. */
    private record Closed(ResourceKey<Level> level, IHostAddress host, long tick, int row) {
    }

    private static final Map<UUID, Closed> CLOSED_DESKTOPS = new HashMap<>();

    private ScreenSessions() {
    }

    /** Hands the game's bus what this answers, once, from the mod's constructor. */
    public static void listen() {
        NeoForge.EVENT_BUS.addListener(PlayerContainerEvent.Close.class, ScreenSessions::onMenuClosed);
        NeoForge.EVENT_BUS.addListener(PlayerEvent.PlayerLoggedOutEvent.class, ScreenSessions::onLoggedOut);
    }

    /**
     * Boots every player watching that machine into whatever it comes up as: what the end of a self-test does
     * to the screens that were showing it.
     *
     * <p>The watchers are gathered before any screen is opened, because opening one ends that player's plain
     * screen session and so writes to the very map this reads.
     */
    public static void bootWatchers(final ServerLevel level, final IHostAddress host) {
        /*
         * Asked of the machine rather than assumed: what follows a self-test is whatever the machine is now
         * doing, and that is not always its boot target. A machine told to install something is in its
         * installer when the test ends, and going straight to the boot target dropped the player into the
         * firmware instead, with the installation waiting behind a screen nobody was shown.
         */
        eachWatcher(level, host, (player, monitor) -> MonitorBlock.openSession(player, level, monitor, host));
    }

    /**
     * Hands every player watching that machine to {@code action}, with the monitor each is watching it on.
     *
     * <p>The watchers are gathered before the first is handed over, because putting a screen in front of one ends
     * that player's plain screen session and so writes to the very map this reads.
     */
    public static void eachWatcher(final ServerLevel level, final IHostAddress host,
                                   final BiConsumer<ServerPlayer, IHostAddress> action) {
        final List<ServerPlayer> watching = new ArrayList<>();
        final List<IHostAddress> monitors = new ArrayList<>();
        for (final ServerPlayer player : level.players()) {
            if (player.containerMenu instanceof MonitorSessionMenu session && watches(session, host)) {
                watching.add(player);
                monitors.add(session.screenAddress());
            }
        }
        for (int at = 0; at < watching.size(); at++) {
            action.accept(watching.get(at), monitors.get(at));
        }
    }

    /** The first player watching that machine, for something the machine hands to whoever is in front of it. */
    public static Optional<ServerPlayer> firstWatcher(final ServerLevel level, final IHostAddress host) {
        for (final ServerPlayer player : level.players()) {
            if (player.containerMenu instanceof MonitorSessionMenu session && watches(session, host)) {
                return Optional.of(player);
            }
        }
        return Optional.empty();
    }

    /**
     * Each player at any screen of that machine on one of its monitors, with the monitor they are looking at: a
     * session of the monitor's own, its desktop, its prompt or its terminal. What happens to the whole machine, as a
     * crash does, is put in front of every one of them, whatever they had up.
     */
    public static void eachAtMachine(final ServerLevel level, final IHostAddress host,
                                     final BiConsumer<ServerPlayer, IHostAddress> action) {
        final List<ServerPlayer> watching = new ArrayList<>();
        final List<IHostAddress> monitors = new ArrayList<>();
        for (final ServerPlayer player : level.players()) {
            final IHostAddress monitor = monitorOf(player.containerMenu, host);
            if (monitor != null) {
                watching.add(player);
                monitors.add(monitor);
            }
        }
        for (int at = 0; at < watching.size(); at++) {
            action.accept(watching.get(at), monitors.get(at));
        }
    }

    /**
     * Whether this player closed that machine's desktop a moment ago.
     *
     * <p>Reach is not asked: a desktop closes when its player walks away, and the windows it leaves open are
     * the machine's all the same.
     */
    static boolean closedDesktopOf(final ServerPlayer player, final IHostAddress host) {
        final Closed closed = CLOSED_DESKTOPS.get(player.getUUID());
        return closed != null && closed.host().equals(host) && closed.level().equals(player.level().dimension())
                && player.level().getGameTime() - closed.tick() <= CLOSING_TICKS;
    }

    /**
     * Closes every screen on the rack at {@code host} but {@code picker}'s, null for none to spare, as it is about to
     * show another of its servers: left open, what was typed, saved or deleted there would go to that server from then
     * on. Another player's own channel picker stays, since it is on no server yet.
     */
    public static void closeOthers(final ServerLevel level, final IHostAddress host,
                                   @Nullable final ServerPlayer picker) {
        eachAtMachine(level, host, (player, monitor) -> {
            if (player != picker) {
                player.closeContainer();
            }
        });
    }

    /**
     * Which of the servers of the rack at {@code host} the desktop {@code player} closed a moment ago was, whose the
     * last word it sends is, whichever server the rack shows by then; -1 for any other machine, and while the player
     * is at a screen of it.
     */
    public static int closedRow(final ServerPlayer player, final IHostAddress host) {
        return closedDesktopOf(player, host) && !ComputerAccess.atScreenOf(player, host)
                ? CLOSED_DESKTOPS.get(player.getUUID()).row() : -1;
    }

    public static void onMenuClosed(final PlayerContainerEvent.Close event) {
        if (event.getContainer() instanceof DesktopMenu desktop) {
            final Level level = event.getEntity().level();
            CLOSED_DESKTOPS.put(event.getEntity().getUUID(), new Closed(level.dimension(), desktop.hostAddress(),
                    level.getGameTime(), Hosts.loaded(level, desktop.hostAddress()) instanceof IServerHost rack
                    ? rack.shownRow() : -1));
        }
    }

    public static void onLoggedOut(final PlayerEvent.PlayerLoggedOutEvent event) {
        CLOSED_DESKTOPS.remove(event.getEntity().getUUID());
    }

    /*
     * Whether that screen shows the machine at {@code host}. The channel bar of a rack's KVM Switch shows none of its
     * servers yet: one started from it goes through its start without taking the bar away.
     */
    private static boolean watches(final MonitorSessionMenu session, final IHostAddress host) {
        return session.hostAddress().equals(host) && session.phase() != MonitorSessionMenu.Phase.KVM;
    }

    /* The glass a player's open menu shows that machine on, or null when it shows another or none. */
    @Nullable
    private static IHostAddress monitorOf(final AbstractContainerMenu menu, final IHostAddress host) {
        return switch (menu) {
            case MonitorSessionMenu session when watches(session, host) -> session.screenAddress();
            case DesktopMenu desktop when desktop.hostAddress().equals(host) -> desktop.screenAddress();
            case CommandPromptMenu prompt when prompt.hostAddress().equals(host) -> prompt.screenAddress();
            case ComputerTerminalMenu terminal when terminal.hostAddress().equals(host) -> terminal.screenAddress();
            default -> null;
        };
    }
}
