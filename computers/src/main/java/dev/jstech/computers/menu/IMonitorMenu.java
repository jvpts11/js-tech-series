/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.menu;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.monitor.IScreen;
import dev.jstech.computers.notebook.NotebookCarry;
import dev.jstech.core.menu.MenuValidity;
import java.util.function.Predicate;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * A screen a player holds at a monitor: what the glass is showing, and to whom.
 *
 * <p>A monitor is one screen with one keyboard in front of it. Two players typing at the same one would each be
 * driving a session the other is reading, so whoever is at it keeps it until they walk away, and the one who
 * came second is told the monitor is taken. A notebook held up is its own glass, in the hands of the one using it.
 */
public interface IMonitorMenu {

    /** The glass this screen is on: a monitor's, a computer's own, or a notebook's, held up or on a desk. */
    IHostAddress screenAddress();

    /** The machine this screen shows. */
    IHostAddress hostAddress();

    /**
     * Somebody other than {@code asking} who is at that glass, or null when nobody else is.
     *
     * <p>Handed the players to look through rather than finding them, so the question is the same whoever asks it
     * and a test can put the players in front of it.
     */
    @Nullable
    static Player userOf(final Iterable<? extends Player> players, final IHostAddress screen, final Player asking) {
        for (final Player player : players) {
            if (player != asking && player.containerMenu instanceof IMonitorMenu at
                    && screen.equals(at.screenAddress())) {
                return player;
            }
        }
        return null;
    }

    /**
     * Whether a player still holds a screen of {@code host} on the glass at {@code screen}: a monitor's or a
     * computer's own while it shows that machine and the player stands within {@code reach} of it, a notebook's while
     * the player holds that notebook up.
     */
    static Predicate<Player> atScreen(final Level level, final IHostAddress screen, final IHostAddress host,
                                      final double reach) {
        return switch (screen) {
            case IHostAddress.Block block -> {
                final Predicate<Player> shows = player -> level.getBlockEntity(block.pos()) instanceof IScreen glass
                        && glass.shows(host);
                yield shows.and(MenuValidity.near(level, block.pos(), reach));
            }
            case IHostAddress.Notebook notebook -> player -> NotebookCarry.holds(player, notebook.id());
        };
    }
}
