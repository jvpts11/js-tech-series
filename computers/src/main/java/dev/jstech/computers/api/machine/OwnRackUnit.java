/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.machine;

import dev.jstech.computers.item.RackUnitItem;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.text.TextKey;
import java.util.Objects;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

/**
 * A unit of a mod's own for the racks, declared with {@link OwnDevices#rackUnit}: something that serves the cabinet
 * rather than a computer, bidding for the same rows as the servers.
 *
 * @param era          the era it belongs to: a rack seats the units of its own era and of the earlier ones
 * @param face         what it looks like in the rack, which says how many rows it takes
 * @param watts        what it draws while its row is switched on, which heats the cabinet too
 * @param coolingWatts how much heat it takes away from the cabinet, in watts; none for most
 * @param aiRack       whether an AI Rack seats it besides the other racks
 * @param says         what it does, in a line under its name
 * @param work         what it does on every tick of its rack, or null for nothing of its own
 */
public record OwnRackUnit(Era era, Face face, int watts, int coolingWatts, boolean aiRack, TextKey says,
                          @Nullable IRackUnitWork work) {

    public OwnRackUnit {
        Objects.requireNonNull(era, "era");
        Objects.requireNonNull(face, "face");
        Objects.requireNonNull(says, "says");
        watts = Math.max(0, watts);
        coolingWatts = Math.max(0, coolingWatts);
    }

    /** What it looks like, each drawn in the version of the unit's era: the faces of this mod's own units. */
    public enum Face {
        /** A row of buttons and lamps, one row tall. */
        SWITCH(RackUnitItem.Kind.KVM_SWITCH),
        /** A power supply's bezel with its readout, one row tall. */
        POWER(RackUnitItem.Kind.RACK_UPS),
        /** A battery pack, one row tall. */
        BATTERY(RackUnitItem.Kind.UPS_BATTERY),
        /** A row of outlets, one row tall. */
        OUTLETS(RackUnitItem.Kind.PDU),
        /** Fans behind a grille, one row tall. */
        FANS(RackUnitItem.Kind.COOLING_UNIT),
        /** Trays of memory side by side, two rows tall. */
        TRAYS(RackUnitItem.Kind.CXL_MEMORY_POOL),
        /** Sleds of cards side by side, two rows tall. */
        SLEDS(RackUnitItem.Kind.ACCELERATOR_POOL),
        /** One big machine behind a sculpted door, three rows tall. */
        CABINET(RackUnitItem.Kind.CEREBRUM_CS3);

        private final RackUnitItem.Kind kind;

        Face(final RackUnitItem.Kind kind) {
            this.kind = kind;
        }

        /** How many rows of the rack it takes. */
        public int heightU() {
            return kind.heightU();
        }

        /** The unit of this mod's own that is drawn that way. */
        @ApiStatus.Internal
        public RackUnitItem.Kind drawnAs() {
            return kind;
        }
    }
}
