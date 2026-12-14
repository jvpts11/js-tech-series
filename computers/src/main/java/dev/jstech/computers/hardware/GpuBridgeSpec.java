/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.hardware;

import java.util.Objects;
import org.jetbrains.annotations.ApiStatus;

/**
 * A bridge across linked graphics cards (computers/docs/design/hardware.md): the link it carries and how many cards it
 * reaches. The high-bandwidth bridge Envya made for its Pascal cards reaches two.
 *
 * @param link          the link it carries
 * @param ways          how many cards it reaches, 2 to 4
 * @param highBandwidth whether it is the high-bandwidth bridge
 */
@ApiStatus.Experimental
public record GpuBridgeSpec(GpuLink link, int ways, boolean highBandwidth) {

    public GpuBridgeSpec {
        Objects.requireNonNull(link, "link");
        if (ways < 2 || ways > 4) {
            throw new IllegalArgumentException("a bridge reaches 2 to 4 cards; got " + ways);
        }
        if (!link.bridged()) {
            throw new IllegalArgumentException("a bridge carries a link that needs one; got " + link);
        }
    }
}
