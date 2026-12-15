/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.block;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.jstech.computers.hardware.FrontArea;
import dev.jstech.computers.hardware.HouseWorkstation;
import dev.jstech.computers.hardware.HouseWorkstations;
import org.jetbrains.annotations.Nullable;

/**
 * One of Sun's workstations (computers/docs/design/computers.md), a Workstation Computer of closed hardware: it takes
 * only its own board, is drawn by the model of the machine it is, and lays out its seats as its board does. A pizza box
 * opens by its lid and has its power switch behind; a tower opens on its left side and has its button on its front.
 */
public class HouseWorkstationBlock extends PersonalComputerBlock {

    /** A workstation by the model it is drawn with, as its blocks keep it. */
    static final Codec<HouseWorkstation> MACHINE = Codec.STRING.comapFlatMap(model -> {
        final HouseWorkstation found = HouseWorkstations.byModel(model);
        return found == null ? DataResult.error(() -> "no workstation is drawn as " + model)
                : DataResult.success(found);
    }, HouseWorkstation::model);
    public static final MapCodec<HouseWorkstationBlock> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            propertiesCodec(),
            MACHINE.fieldOf("machine").forGetter(HouseWorkstationBlock::machine)
    ).apply(i, HouseWorkstationBlock::new));

    private final HouseWorkstation machine;

    public HouseWorkstationBlock(final Properties properties, final HouseWorkstation machine) {
        super(properties, machine.era(), CaseStyle.SOLE, machine.front());
        this.machine = machine;
    }

    /** Which workstation it is. */
    public HouseWorkstation machine() {
        return machine;
    }

    @Override
    public String machineName() {
        return "workstation_computer";
    }

    @Override
    public String caseModel() {
        return machine.model();
    }

    /** The bays its front shows. */
    @Override
    public int caseBays() {
        return machine.bays().size();
    }

    @Override
    public boolean drawsSupplyLead() {
        return false;
    }

    @Override
    protected MapCodec<? extends HouseWorkstationBlock> codec() {
        return CODEC;
    }

    /** A pizza box's switch, at its back. */
    @Override
    @Nullable
    protected FrontArea powerBehind() {
        return machine.pizza() ? machine.power() : null;
    }
}
