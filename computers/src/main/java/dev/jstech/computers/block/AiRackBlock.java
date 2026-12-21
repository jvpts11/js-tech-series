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
import dev.jstech.computers.rack.RackChassis;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.EraCodecs;

/**
 * The AI Rack (computers/docs/design/ai.md), the third kind of rack beside the Server Rack and the Supercomputer Rack:
 * the same 8U cabinet, with optimised cooling, a far larger base heat budget and its water taken at its roof, that
 * seats only AI Servers and their units. It sits on the data network as a Server Rack does, since what its servers
 * generate goes into the network's storage. Like every rack it has an era, given where it is declared.
 */
public class AiRackBlock extends ServerRackBlock {

    public static final MapCodec<AiRackBlock> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            propertiesCodec(),
            EraCodecs.CODEC.fieldOf("era").forGetter(AiRackBlock::era)
    ).apply(i, AiRackBlock::new));

    public AiRackBlock(final Properties properties, final Era era) {
        super(properties, era);
    }

    @Override
    protected MapCodec<AiRackBlock> codec() {
        return CODEC;
    }

    @Override
    public RackChassis.RackType rackType() {
        return RackChassis.RackType.AI;
    }
}
