/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.block;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.EraCodecs;
import dev.jstech.core.jstechseries.tier.HardwareEra;

/**
 * A maker's own Mainframe (computers/docs/design/computers.md): Sun's Starflare, Pakard's Hyperdome and Hyperdome 2,
 * IMB's Exa Mainframe. A Mainframe in every way but its cabinet, drawn by its own model, and the boards it takes, which
 * its computer's entry names: a house's Mainframe takes the boards of its own line alone.
 */
public class HouseMainframeBlock extends MainframeBlock {

    /* Its cabinet's model, starflare_mainframe. */
    private final String cabinet;

    public static final MapCodec<HouseMainframeBlock> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            propertiesCodec(),
            EraCodecs.CODEC.fieldOf("era").forGetter(HouseMainframeBlock::era),
            Codec.STRING.fieldOf("cabinet").forGetter(HouseMainframeBlock::cabinetModel)
    ).apply(i, HouseMainframeBlock::new));

    public HouseMainframeBlock(final Properties properties, final Era era, final String cabinet) {
        super(properties, era);
        this.cabinet = cabinet;
    }

    @Override
    public String cabinetModel() {
        return cabinet;
    }

    /** Of the makers' own Mainframes the Exa's alone is IMB's. */
    @Override
    public boolean madeByImb() {
        return !era().isAtMost(HardwareEra.ADVANCED);
    }

    @Override
    protected MapCodec<? extends HouseMainframeBlock> codec() {
        return CODEC;
    }
}
