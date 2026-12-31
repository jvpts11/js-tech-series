/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.jstech.computers.mainframe.MainframeStyle;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.EraCodecs;
import org.jetbrains.annotations.Nullable;

/**
 * Quince's WAN Gateway Computer (computers/docs/design/quince.md), from the Transition on: a WAN Gateway Computer in
 * every way but its cabinet, the gateway's own in Quince's brushed aluminium, and the board it takes, Quince's logic
 * board for the Mainframe of its era, as Quince's hardware takes only its own.
 */
public class QuinceWanGatewayBlock extends WanGatewayBlock {

    public static final MapCodec<QuinceWanGatewayBlock> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            propertiesCodec(),
            EraCodecs.CODEC.fieldOf("era").forGetter(QuinceWanGatewayBlock::era)
    ).apply(i, QuinceWanGatewayBlock::new));

    public QuinceWanGatewayBlock(final Properties properties, final Era era) {
        super(properties, era);
    }

    @Override
    public String cabinetModel() {
        return "quince_wan_gateway_" + era().path();
    }

    /** No modules, as Quince's Mainframe takes none. */
    @Override
    @Nullable
    public MainframeStyle moduleStyle() {
        return null;
    }

    @Override
    protected MapCodec<? extends QuinceWanGatewayBlock> codec() {
        return CODEC;
    }
}
