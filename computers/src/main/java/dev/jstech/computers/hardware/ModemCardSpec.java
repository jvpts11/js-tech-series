/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.hardware;

import dev.jstech.core.jstechseries.tier.Era;
import java.util.Objects;

/**
 * A PC's modem card (computers/docs/design/peripherals.md): the telephone line in and the phone out, dialling another
 * network's modem over the world's telephone network. Not the WAN Gateway's Modem Card, which is only that gateway's
 * line card.
 *
 * @param era       the era it belongs to
 * @param bus       the slot it takes
 * @param tdpWatts  what it draws
 * @param model     which modem it is
 */
public record ModemCardSpec(Era era, PcieGeneration bus, int tdpWatts, ModemModel model) implements IExpansionCardSpec {

    public ModemCardSpec {
        Objects.requireNonNull(era, "era must not be null");
        Objects.requireNonNull(bus, "bus must not be null");
        Objects.requireNonNull(model, "model must not be null");
    }

    @Override
    public ExpansionCardKind kind() {
        return ExpansionCardKind.MODEM;
    }
}
