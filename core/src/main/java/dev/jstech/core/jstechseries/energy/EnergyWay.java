/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.jstechseries.energy;

import dev.jstech.core.id.IStableId;
import dev.jstech.core.id.StableIds;

/**
 * Which way a portable energy interface passes energy with the one it meets, as its player set it: by itself, the one
 * that stands gives to the one that is carried, which is what a platform and a train want; or always giving, or always
 * taking, for a train that brings energy to a base.
 */
public enum EnergyWay implements IStableId {

    BY_ITSELF(0),
    GIVES(1),
    TAKES(2);

    private static final StableIds<EnergyWay> IDS = StableIds.of(EnergyWay.class);

    private final int id;

    EnergyWay(final int id) {
        this.id = id;
    }

    @Override
    public int id() {
        return this.id;
    }

    /** The one with that id, by itself for one there is not. */
    public static EnergyWay byId(final int id) {
        return IDS.byId(id, BY_ITSELF);
    }

    /** The one a use of the hand turns it to. */
    public EnergyWay next() {
        return switch (this) {
            case BY_ITSELF -> GIVES;
            case GIVES -> TAKES;
            case TAKES -> BY_ITSELF;
        };
    }

    /**
     * What one set to {@code this} does while it meets one set to {@code theirs}: nothing when both are set to the same
     * side of it, since neither would take what the other gives.
     *
     * @param aboard       whether it is carried by a moving structure
     * @param theirs       how the other is set
     * @param theirsAboard whether the other is carried
     * @param first        whether it comes before the other in the world, which settles two set to themselves that both
     *                     stand, or are both carried
     */
    public Role meeting(final boolean aboard, final EnergyWay theirs, final boolean theirsAboard,
                        final boolean first) {
        if (this == BY_ITSELF && theirs == BY_ITSELF) {
            final boolean gives = aboard == theirsAboard ? first : theirsAboard;
            return gives ? Role.GIVES : Role.TAKES;
        }
        if (this == theirs) {
            return Role.RESTS;
        }
        return this == GIVES || theirs == TAKES ? Role.GIVES : Role.TAKES;
    }

    /** What an interface does now: nothing, giving what its line gives it to the other, or giving its line the other's. */
    public enum Role {
        RESTS, GIVES, TAKES
    }
}
