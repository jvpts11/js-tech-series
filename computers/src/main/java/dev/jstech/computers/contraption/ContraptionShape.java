/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.contraption;

import dev.jstech.core.id.IStableName;
import dev.jstech.core.id.StableNames;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/** What sort of moving thing a contraption is, for its sign and for what it is called with no name. */
@TextHolder
public enum ContraptionShape implements IStableName {
    SHIP("ship", TextKey.of("jsc.contraption.shape.ship", "Ship")),
    TRAIN("train", TextKey.of("jsc.contraption.shape.train", "Train")),
    CART("cart", TextKey.of("jsc.contraption.shape.cart", "Cart")),
    LIFT("lift", TextKey.of("jsc.contraption.shape.lift", "Crane or lift")),
    TURNING("turning", TextKey.of("jsc.contraption.shape.turning", "Turning machine")),
    OTHER("other", TextKey.of("jsc.contraption.shape.other", "Contraption"));

    private final String name;
    private final TextKey word;
    private static final StableNames<ContraptionShape> NAMES = StableNames.of(ContraptionShape.class);

    ContraptionShape(final String name, final TextKey word) {
        this.name = name;
        this.word = word;
    }

    @Override
    public String serializedName() {
        return this.name;
    }

    public TextKey word() {
        return this.word;
    }

    /** The one saved or sent under {@code name}, or {@link #OTHER} for a name none has. */
    public static ContraptionShape named(final String name) {
        return NAMES.byName(name, OTHER);
    }
}
