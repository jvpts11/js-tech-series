/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.machine;

import dev.jstech.computers.ComputingLooks;
import dev.jstech.computers.block.SmallComputerBlock;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.hardware.ComputerDef;
import dev.jstech.computers.item.CabinetBlockItem;
import dev.jstech.core.content.BlockBuilder;
import dev.jstech.core.content.Drops;
import dev.jstech.core.content.IBlockLook;
import dev.jstech.core.content.IBlockModel;
import dev.jstech.core.content.IItemLook;
import dev.jstech.core.content.ModContent;
import java.util.List;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.MapColor;

/**
 * The computers mods bring of their own. Declare the block with J's Core's content kit, starting from {@link #block},
 * and say it is a computer in the register event, with {@code event.ownComputer(BLOCK.get())}: its block entity, its
 * screens, its energy, its heat, its model in the world and its item come with it.
 *
 * <pre>{@code
 * static final BlockEntry<? extends Block> LAB_COMPUTER = OwnComputers.block(CONTENT, "lab_computer",
 *         new OwnComputer(HardwareEra.STANDARD, CaseStyle.NEUTRAL, LAB, rl("lab_computer"), LabBehaviour::new))
 *         .named("Lab Computer").register();
 * }</pre>
 */
public final class OwnComputers {

    /* How a case is fitted into an item slot, as this mod's own small computers are. */
    private static final CabinetBlockItem.Fit FIT = new CabinetBlockItem.Fit(16.0F, 0.0F, -0.5F, 0.0F);
    /* The lamps on the front, dark on the item, and the parts of the bays, which the case as it comes has none of. */
    private static final List<String> AT_REST = List.of(ComputingLooks.COMPUTER_POWER_LAMP,
            ComputingLooks.COMPUTER_DISK_LAMP, ComputingLooks.COMPUTER_BAY_PARTS);

    private OwnComputers() {
    }

    /**
     * Starts the block of {@code computer} in {@code content}, with everything it has as a computer already said; the
     * mod names it, puts it in its tab and registers it.
     */
    public static BlockBuilder<? extends Block> block(final ModContent content, final String id,
                                                      final OwnComputer computer) {
        /*
         * The block shows nothing but the particles a break scatters, those of its case, since its block entity draws
         * it; and without noOcclusion the full cube would block its own light and cull the faces of its neighbours.
         */
        return content.block(id, properties -> new SmallComputerBlock(properties, computer))
                .properties(properties -> properties.mapColor(MapColor.COLOR_GRAY).strength(2.0F).noOcclusion())
                .look(IBlockLook.fixed(new IBlockModel.ParticleOnly(id + "_body",
                        "jsc:block/computer/" + computer.caseStyle().caseName(computer.era()) + "_particle")))
                .geo(ComputingLooks.COMPUTER)
                // The block gives itself back whole, with its parts and its name: a table would give it twice.
                .drops(Drops.NONE)
                .item((block, properties) -> new CabinetBlockItem(block, properties, ComputingLooks.COMPUTER,
                        block.caseModel(), FIT, AT_REST))
                .itemLook(IItemLook.DRAWN_BY_ENTITY);
    }

    /**
     * What {@code computer} takes and how it cools: the boards, the parts and the case of a Personal Computer of its
     * era, as its own machine.
     */
    public static ComputerDef definition(final OwnComputer computer) {
        final ComputerDef personal = PersonalComputerBlockEntity.computer(computer.era(), computer.caseStyle());
        return new ComputerDef(computer.era(), personal.formFactors(), computer.machine(), personal.parts(),
                personal.cooling());
    }
}
