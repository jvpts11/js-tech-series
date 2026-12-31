/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.blockentity.SubframeBlockEntity;
import dev.jstech.computers.gui.layout.AssemblyGeometry;
import dev.jstech.computers.gui.layout.MainframeLayout;
import dev.jstech.computers.menu.MainframeMenu;
import dev.jstech.core.jstechseries.theme.client.JsTechTheme;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/**
 * A Subframe's assembly screen (computers/docs/design/computers.md): the Mainframe's, its two sockets in one row and a
 * seat for a second supply, saying in place of what it moves by itself the Mainframe it adds to and what it adds: its
 * share of a tick in the tooltip, its queues and its memory. Its strip counts the Operations of the network it works
 * for, and where a Mainframe has its failover switch it has its door's.
 */
public class SubframeScreen extends MainframeScreen {

    public SubframeScreen(final MainframeMenu menu, final Inventory inventory, final Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected AssemblyGeometry makeGeometry() {
        return MainframeLayout.subframe();
    }

    @Override
    protected String machineTitle() {
        return GameText.resolve(AssemblyTexts.TITLE_SUBFRAME);
    }

    @Override
    protected List<Readout> readouts() {
        final SubframeBlockEntity subframe = menu.subframe();
        return List.of(subframe == null ? networkReadout() : addsTo(subframe),
                new Readout(GameText.resolve(AssemblyTexts.QUEUES), added(Math.max(0, menu.parallelQueues() - 1)),
                        JsTechTheme.text(), queueLines()),
                new Readout(GameText.resolve(AssemblyTexts.RAM_BUFFER), added(menu.ramBuffer()) + " "
                        + GameText.resolve(AssemblyTexts.ITEMS), JsTechTheme.text()),
                networkReadout(), drawReadout(menu.powerShown(), menu.psu()), tempReadout(menu.thermal()));
    }

    @Override
    protected List<ServiceSwitch> serviceSwitches() {
        final SubframeBlockEntity subframe = menu.subframe();
        return List.of(autoStartSwitch(), new ServiceSwitch(GameText.resolve(AssemblyTexts.FRONT_GRILLE),
                subframe != null && subframe.panelLeftOff(), MainframeMenu.BUTTON_FAILOVER));
    }

    /* The Mainframe it lends to and what it lends in a tick; that it runs the network itself; or why it lends none. */
    private Readout addsTo(final SubframeBlockEntity subframe) {
        final String to = subframe.addsTo();
        final String label = GameText.resolve(AssemblyTexts.ADDS_TO);
        if (subframe.inCharge()) {
            return new Readout(label, GameText.resolve(AssemblyTexts.IN_CHARGE), JsTechTheme.amber(),
                    List.of(GameText.component(AssemblyTexts.ADDS_TO_RUNS)));
        }
        final int lends = subframe.lendsCapacity();
        final Text says = lends > 0 ? AssemblyTexts.ADDS_TO_LENDS.with(JsTechTheme.fmt(lends), to)
                : AssemblyTexts.ADDS_TO_NOTHING.text();
        return new Readout(label, to.isEmpty() ? "--" : to, lends > 0 ? JsTechTheme.accent()
                : to.isEmpty() ? JsTechTheme.dim() : JsTechTheme.amber(), List.of(GameText.component(says)));
    }

    private static String added(final long amount) {
        return GameText.resolve(AssemblyTexts.ADDED.with(JsTechTheme.fmt(amount)));
    }
}
