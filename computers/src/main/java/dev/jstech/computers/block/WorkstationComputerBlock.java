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
import dev.jstech.computers.hardware.CaseBays;
import dev.jstech.computers.hardware.CaseFrontLayout;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.EraCodecs;

/**
 * The Workstation Computer (computers/docs/design/computers.md): the Personal Computer's role, a desktop at its monitor
 * and the player's way into the network, with a workstation's capacity, two processors side by side, eight modules,
 * seven slots and four disks, on the workstation's EATX boards. One sober case each era, from the Vintage to the Exa,
 * never the PC's three styles. It is a Personal Computer in everything the machine does, its entity the PC's.
 */
public class WorkstationComputerBlock extends PersonalComputerBlock {

    public static final MapCodec<WorkstationComputerBlock> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            propertiesCodec(),
            EraCodecs.CODEC.fieldOf("era").forGetter(WorkstationComputerBlock::era)
    ).apply(i, WorkstationComputerBlock::new));

    public WorkstationComputerBlock(final Properties properties, final Era era) {
        super(properties, era, CaseStyle.SOLE, CaseFrontLayout.workstation(era));
    }

    @Override
    public String machineName() {
        return "workstation_computer";
    }

    /** Its own case's bays, which are not always its era's tower's. */
    @Override
    public int caseBays() {
        return CaseBays.workstation(chassisEra());
    }

    /** Its case's model, one each era: {@code computer_standard_workstation_computer}. */
    @Override
    public String caseModel() {
        return "computer_" + CaseStyle.caseAge(chassisEra()) + "_" + machineName();
    }

    @Override
    protected MapCodec<? extends WorkstationComputerBlock> codec() {
        return CODEC;
    }
}
