/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.machine;

import dev.jstech.computers.block.MonitorKind;
import dev.jstech.core.gui.Tube;
import dev.jstech.core.jstechseries.tier.Era;

/**
 * A monitor of a mod's own, declared with {@link OwnDevices#monitor}: it shows its computer's screen in the world and
 * opens it, sleeps and wakes, and joins the panels beside it as this mod's own do.
 *
 * <p>Its models are made by hand, in the mod's files under {@code models/block/monitor/}: the monitor's id for it
 * switched off, {@code _on} for it lit, {@code _sleep} for its lamp amber (from the Legacy era on), and {@code _bare}
 * with no button, for the panels of a big screen past its corner (a flat one alone).
 *
 * @param era    the era it belongs to
 * @param tube   what reaches its glass of the colours a machine draws
 * @param build  how it is built: a tube, a panel that joins others, one a player touches, or a projector
 * @param rim    what its bezel is made of, which a big screen of its panels is framed in
 * @param glass  where on its front the glass is
 * @param button where on its front the power button is
 */
public record OwnMonitor(Era era, Tube tube, MonitorKind.Build build, MonitorKind.Rim rim, Area glass, Area button) {

    /** A box on the front, in sixty-fourths of it from its top left as the front is seen. */
    public record Area(int left, int top, int right, int bottom) {
    }
}
