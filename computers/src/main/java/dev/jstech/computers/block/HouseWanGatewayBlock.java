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

/**
 * A maker's own WAN Gateway Computer (computers/docs/design/network.md): Sun's carrier-grade Netra line, one an era of
 * SPARC, and Pakard's Integrum cx line, one an era of the Itanic, each in its house's look over the gateway's cabinet
 * and taking its house's server board of its era, so it runs its house's system. In every other way it is a gateway.
 */
public class HouseWanGatewayBlock extends WanGatewayBlock {

    /* The model its cabinet is drawn with, its own: sun_netra_t1, pakard_integrum_cx2600. */
    private final String model;

    public static final MapCodec<HouseWanGatewayBlock> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            propertiesCodec(),
            EraCodecs.CODEC.fieldOf("era").forGetter(HouseWanGatewayBlock::era),
            Codec.STRING.fieldOf("model").forGetter(HouseWanGatewayBlock::cabinetModel)
    ).apply(i, HouseWanGatewayBlock::new));

    public HouseWanGatewayBlock(final Properties properties, final Era era, final String model) {
        super(properties, era);
        this.model = model;
    }

    @Override
    public String cabinetModel() {
        return model;
    }

    @Override
    protected MapCodec<? extends HouseWanGatewayBlock> codec() {
        return CODEC;
    }
}
