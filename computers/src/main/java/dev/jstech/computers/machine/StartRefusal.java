/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

/**
 * Why a server does not come up when its switch is pressed, in words for whoever pressed it: a switch that did nothing
 * and said nothing left a player looking for what was wrong with everything else.
 */
@TextHolder
public final class StartRefusal {

    private static final TextKey SUPPLY = TextKey.of("jsc.server.no_start.supply",
            "%s failed: put another in its place and the server starts");
    private static final TextKey SHELF = TextKey.of("jsc.server.no_start.shelf",
            "The Power Shelf that feeds this server failed: replace its modules");
    private static final TextKey HEAT = TextKey.of("jsc.server.no_start.heat",
            "Too hot to start after a thermal shutdown: let it cool first");
    private static final TextKey ENERGY = TextKey.of("jsc.server.no_start.energy",
            "Not enough energy reaches it to start: it draws %s W");

    private StartRefusal() {
    }

    /** Its supply, called {@code supply}, has failed. */
    public static Text supply(final Text supply) {
        return SUPPLY.with(supply);
    }

    /** The Power Shelf it is fed by has failed. */
    public static Text shelf() {
        return SHELF.text();
    }

    /** The cabinet is still too hot from a thermal shutdown. */
    public static Text heat() {
        return HEAT.text();
    }

    /** The line gives less than the {@code watts} it draws. */
    public static Text energy(final double watts) {
        return ENERGY.with(Math.round(watts));
    }

    /** Tells {@code player} why the switch they pressed did nothing; nothing for a server that came up. */
    public static void tell(final Player player, @Nullable final Text why) {
        if (why != null) {
            player.displayClientMessage(GameText.component(why), true);
        }
    }
}
