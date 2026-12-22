/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers;

import static dev.jstech.computers.registry.ComputingContent.CONTENT;
import static dev.jstech.computers.registry.ComputingContent.shelf;

import dev.jstech.computers.block.QuantumComputerBlock;
import dev.jstech.computers.blockentity.QuantumComputerBlockEntity;
import dev.jstech.computers.chain.machine.ChainFormedBlock;
import dev.jstech.computers.item.CabinetBlockItem;
import dev.jstech.computers.registry.ComputingContent.Shelf;
import dev.jstech.core.content.BlockBuilder;
import dev.jstech.core.content.BlockEntry;
import dev.jstech.core.content.IBlockLook;
import dev.jstech.core.content.IBlockModel;
import dev.jstech.core.content.IItemLook;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.multiblock.BlockMatch;
import dev.jstech.core.multiblock.MultiblockPattern;
import dev.jstech.core.multiblock.MultiblockPatterns;
import dev.jstech.core.multiblock.PortKind;
import dev.jstech.core.multiblock.Projectables;
import dev.jstech.core.text.GameText;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredHolder;

/**
 * IMB's quantum computer (computers/docs/design/quantum.md), a structure 3 wide, 4 tall and 3 deep, drawn whole by its
 * console once it stands: the QPU Chandelier its processor hangs in, in a case of glass; the Dilution Refrigerator that
 * cools it, its head over the chandelier and its compressor under it; the QPU Control Electronics, its back wall; and
 * in its foot's back its ports, the kit's own. The rest of its frame is machine casings.
 */
public final class QuantumDevices {

    /** Its shape, as J's Core keeps it. */
    public static final ResourceLocation STRUCTURE = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
            "quantum_computer");
    public static final int HEIGHT = 4;
    public static final int DEPTH = 3;
    private static final String TEXTURES = "block/quantum/";
    private static final String CASING = "block/chain/machine/machine_casing";

    public static final BlockEntry<Block> CHANDELIER = part("qpu_chandelier").named("QPU Chandelier").register();
    public static final BlockEntry<Block> DILUTION_REFRIGERATOR = part("qpu_dilution_refrigerator")
            .named("Dilution Refrigerator").register();
    public static final BlockEntry<Block> CONTROL_ELECTRONICS = part("qpu_control_electronics")
            .named("QPU Control Electronics").register();
    /** Its console, the terminal of its structure; its item shows the machine whole. */
    public static final BlockEntry<QuantumComputerBlock> COMPUTER = CONTENT.block("quantum_computer",
                    QuantumComputerBlock::new)
            .properties(properties -> properties.mapColor(MapColor.COLOR_BLACK).strength(3.0F)
                    .sound(SoundType.METAL))
            .look(IBlockLook.facing(new IBlockModel.Controller("quantum_computer", CASING,
                    TEXTURES + "quantum_computer_console")).whileOn(ChainFormedBlock.FORMED,
                    new IBlockModel.ParticleOnly("quantum_computer_formed", CASING)))
            .geo(ComputingLooks.QUANTUM_COMPUTER)
            .item((block, properties) -> new CabinetBlockItem(block, properties, ComputingLooks.QUANTUM_COMPUTER,
                    "quantum_computer", ComputingLooks.QUANTUM_FIT, ComputingLooks.QUANTUM_AT_REST))
            .itemLook(IItemLook.DRAWN_BY_ENTITY).tab(shelf(Shelf.SERVER_RACK, HardwareEra.EXA))
            .tag(BlockTags.MINEABLE_WITH_PICKAXE).named("Quantum Computer").register();
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<QuantumComputerBlockEntity>> COMPUTER_BE =
            CONTENT.blockEntity("quantum_computer", QuantumComputerBlockEntity::new, COMPUTER);

    static {
        // Its layers from the bottom, each its rows from the front, each row west to east as it stands facing north.
        MultiblockPatterns.declare(STRUCTURE, MultiblockPattern.builder("quantum_computer")
                .layer("a#a", "ara", "wpc")
                .layer("ggg", "gqg", "deh")
                .layer("ggg", "gqg", "eee")
                .layer("aaa", "ara", "aaa")
                .where('a', own("machine_casing"))
                .where('g', BlockMatch.tag("c:glass_blocks"))
                .where('q', own("qpu_chandelier"))
                .where('r', own("qpu_dilution_refrigerator"))
                .where('e', own("qpu_control_electronics"))
                .where('d', own("data_port"))
                .where('c', own("liquid_inlet")).port('c', PortKind.FLUID_INPUT)
                .where('w', own("liquid_outlet")).port('w', PortKind.FLUID_OUTPUT)
                .where('p', own("power_entry")).port('p', PortKind.ENERGY_INPUT)
                .where('h', own("gas_inlet")).port('h', PortKind.GAS_INPUT)
                .terminal(STRUCTURE.toString())
                .build());
        // It is called what it is, in the projector and the builder as on its console.
        Projectables.addNames(id -> STRUCTURE.equals(id) ? Optional.of(GameText.of(COMPUTER.get().getName()))
                : Optional.empty());
    }

    private QuantumDevices() {
    }

    /** Loads the machine and its parts, which declares them, before the mod's content goes to its event bus. */
    public static void init() {
        // Referencing the class runs the declarations above.
    }

    /* A block of the structure with nothing of its own, drawn whole of its picture, which merges once it stands. */
    private static BlockBuilder<Block> part(final String id) {
        return CONTENT.block(id, Block::new)
                .properties(properties -> properties.mapColor(MapColor.METAL).strength(3.0F).sound(SoundType.METAL))
                .look(IBlockLook.fixed(new IBlockModel.CubeAll(id, TEXTURES + id)))
                .tag(BlockTags.MINEABLE_WITH_PICKAXE).item().tab(shelf(Shelf.SERVER_RACK, HardwareEra.EXA));
    }

    private static BlockMatch own(final String id) {
        return BlockMatch.blocks(JsComputers.MODID + ":" + id);
    }
}
