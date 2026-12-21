/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.testkit.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.CoolingItems;
import dev.jstech.computers.ExaBoards;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.ai.Architecture;
import dev.jstech.computers.ai.DatasetFile;
import dev.jstech.computers.ai.ModelFile;
import dev.jstech.computers.ai.Offload;
import dev.jstech.computers.blockentity.AbstractServerHostBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.GpuSpec;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.neural.ModelIcons;
import dev.jstech.computers.neural.NeuralMachines;
import dev.jstech.computers.neural.NeuralState;
import dev.jstech.computers.neural.NeuralWork;
import dev.jstech.computers.neural.TrainOperation;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * An AI Rack on the standard crafting network, for the tests of the network's AI (computers/docs/design/ai.md): the
 * rack stands with its back on an HBW cable that runs from the network's, its AI Servers running Debian and the
 * framework asked, and the network's computer the one that makes models and datasets on its disk.
 */
public final class AiFixtures {

    /** Where the AI Rack stands, its back on the cable. */
    public static final BlockPos RACK = new BlockPos(1, 2, 4);
    /** Where the standard crafting network's computer stands. */
    public static final BlockPos COMPUTER = new BlockPos(5, 2, 2);
    /** The dataset the fixtures sample into. */
    public static final String DATASET = "datasets/train.ds";
    /** A small generating model's parameters and window, which every machine trains quickly. */
    public static final long SMALL = 100_000L;
    public static final long SMALL_WINDOW = 4_096L;
    /* The HBW cable from the network's to the rack's back. */
    private static final List<BlockPos> CABLE = List.of(new BlockPos(2, 2, 3), new BlockPos(2, 2, 4));
    private static final ResourceLocation DEBIAN = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "debian");
    private static final ResourceLocation FRAMES_12 =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "frames_12");
    /* The Exa board's slot, after the graphics card's, that takes a full-length card. */
    private static final int EXA_CARD_SLOT = 3;
    private static final String TILE = "#d6f2f2";
    private static final String BY = "IQL";

    private AiFixtures() {
    }

    /**
     * The crafting network with an AI Rack of {@code rack} at {@link #RACK}, {@code servers} AI Servers of
     * {@code server} each with {@code cards} of {@code card}, running {@code framework}, then {@code units}.
     */
    public static TestWorldBuilder.CraftingNetwork build(final TestWorldBuilder world, final Block rack,
                                                         final Item server, final int servers, final Item card,
                                                         final int cards, final ResourceLocation framework,
                                                         final List<Item> units) {
        final TestWorldBuilder.CraftingNetwork net = world.buildCraftingNetwork();
        for (final BlockPos cable : CABLE) {
            world.setBlock(cable, ComputingModule.HBW_CABLE);
        }
        world.setBlock(RACK, rack.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.WEST));
        final ServerRackBlockEntity cabinet = world.blockEntity(RACK, ServerRackBlockEntity.class);
        for (int i = 0; i < servers; i++) {
            final int row = place(cabinet, ServerStacks.aiServerWithCards(server, card, cards));
            cabinet.insertDrive(row, new ItemStack(ComputingModule.disk(StorageTier.NVME, DiskSize.TB_1)));
        }
        for (final Item unit : units) {
            place(cabinet, new ItemStack(unit));
        }
        for (final int row : serverRows(cabinet)) {
            if (!cabinet.unitHost(row).installOs(DEBIAN)) {
                throw new IllegalStateException("Debian did not go on the AI Server in row " + row);
            }
            cabinet.consoleOf(row).install(framework.toString());
        }
        return net;
    }

    /** Seats {@code stack} in the first rows of the rack with room for it, and answers the row it took. */
    public static int place(final ServerRackBlockEntity rack, final ItemStack stack) {
        for (int row = 0; row < AbstractServerHostBlockEntity.CAPACITY_U; row++) {
            if (rack.getServers().insertItem(row, stack.copy(), true).isEmpty()) {
                rack.getServers().insertItem(row, stack, false);
                return row;
            }
        }
        throw new IllegalStateException("the rack has no room for " + stack);
    }

    /** The rows of the rack's AI Servers. */
    public static List<Integer> serverRows(final ServerRackBlockEntity rack) {
        final List<Integer> rows = new ArrayList<>();
        for (int row = 0; row < AbstractServerHostBlockEntity.CAPACITY_U; row++) {
            if (rack.aiServerAt(row)) {
                rows.add(row);
            }
        }
        return rows;
    }

    /** How many of the network's AI Servers are up with a framework. */
    public static long aiServersUp(final ServerLevel level, final NetworkUuid network) {
        return network == null ? 0L : NeuralMachines.on(level, network).stream()
                .filter(found -> found.machine().aiServer() && found.machine().running()
                        && found.machine().framework()).count();
    }

    /** The name the network knows the AI Server in {@code row} of {@code rack} by. */
    public static String machineAt(final ServerLevel level, final NetworkUuid network,
                                   final ServerRackBlockEntity rack, final int row) {
        return NeuralMachines.at(level, network, rack.unitHost(row).nodeUuid()).map(NeuralMachines.Found::name)
                .orElse("");
    }

    /** Makes a model at {@code via}, its icon the item it is for; throws when it is refused. */
    public static void create(final MainframeBlockEntity mainframe, final NodeUuid via, final String name,
                              final Architecture architecture, final long parameters, final long window,
                              final String item) {
        final NeuralWork.Outcome made = NeuralWork.create(mainframe, via, "models/" + name + ".mdl", name,
                ModelIcons.ITEM + item, TILE, architecture, parameters, window);
        if (!made.ok()) {
            throw new IllegalStateException(name + " was not made: " + made.said().english());
        }
    }

    /** Whether the model called {@code name} has its weights written. */
    public static boolean made(final ServerLevel level, final NetworkUuid network, final String name) {
        return network != null && NeuralState.of(level.getServer()).model(network, name)
                .map(entry -> entry.model().made()).orElse(false);
    }

    /** Samples {@code count} of {@code key} at {@code via} into {@link #DATASET}; throws when it is refused. */
    public static void sample(final MainframeBlockEntity mainframe, final NodeUuid via, final StorageKey key,
                              final long count) {
        final NeuralWork.Outcome sampled = NeuralWork.sample(mainframe, key, count, "", via, DATASET, BY);
        if (!sampled.ok()) {
            throw new IllegalStateException("the SAMPLE was refused: " + sampled.said().english());
        }
    }

    /** The dataset at {@link #DATASET}, once the network has seen it. */
    public static Optional<NeuralState.DatasetEntry> dataset(final ServerLevel level, final NetworkUuid network) {
        return network == null ? Optional.empty() : NeuralState.of(level.getServer()).datasets(network).stream()
                .filter(entry -> entry.path().endsWith("train.ds")).findFirst();
    }

    /**
     * A model of {@code architecture} with its weights written and trained on {@code dataset}, made in memory as a test
     * puts one straight on a machine or a disk, without the minutes a real one takes.
     */
    public static ModelFile trained(final String name, final Architecture architecture, final long parameters,
                                    final DatasetFile dataset) {
        return ModelFile.create(UUID.randomUUID(), name, ModelIcons.ITEM + dataset.item(), TILE, architecture,
                parameters, SMALL_WINDOW).writing(ModelFile.WRITTEN).trainedOn(dataset, DATASET);
    }

    /** Loads {@code model} on {@code machine} of {@code network}, held in {@code offload}, as a LOAD leaves it. */
    public static void load(final ServerLevel level, final NetworkUuid network, final NodeUuid machine,
                            final ModelFile model, final Offload offload) {
        NeuralState.of(level.getServer()).load(machine, new NeuralState.Loaded(network, machine,
                "models/" + model.name() + "." + ModelFile.EXTENSION, model, offload));
    }

    /**
     * An Exa Personal Computer at {@code at}, its rear on the cable beside it, built from the parts its board takes
     * with {@code card} beside its graphics card, running Frames 12 with an AI framework and {@code programs}, and on.
     * A Tallas HX1 is an Exa card: an older board takes none.
     */
    public static PersonalComputerBlockEntity exaComputer(final TestWorldBuilder world, final BlockPos at,
                                                          final ItemStack card, final ResourceLocation... programs) {
        world.setBlock(at, ComputingModule.EXA_PERSONAL_COMPUTER.get());
        world.faceRearTowardCable(at);
        final PersonalComputerBlockEntity computer = world.blockEntity(at, PersonalComputerBlockEntity.class);
        final ItemStackHandler hardware = computer.getHardware();
        final Item board = ExaBoards.MOTHERBOARD_ATX_EXA_1954.get();
        hardware.setStackInSlot(PersonalComputerBlockEntity.MOTHERBOARD_SLOT, new ItemStack(board));
        hardware.setStackInSlot(PersonalComputerBlockEntity.CPU_SLOT, new ItemStack(EraParts.cpuFor(board)));
        // The Exa has no stock cooler of its own: its desks carry the Advanced's on.
        hardware.setStackInSlot(computer.hardwareLayout().coolerStart(),
                new ItemStack(EraParts.coolerFor(HardwareEra.ADVANCED)));
        hardware.setStackInSlot(PersonalComputerBlockEntity.RAM_SLOTS_START, new ItemStack(EraParts.ramFor(board)));
        hardware.setStackInSlot(PersonalComputerBlockEntity.PSU_SLOT, new ItemStack(EraParts.psuFor(HardwareEra.EXA)));
        // Fans in every seat: the graphics card and the HX1 give off more than a case with none sheds.
        for (int seat = 0; seat < computer.computer().cooling().fans(); seat++) {
            hardware.setStackInSlot(computer.hardwareLayout().fanStart() + seat,
                    new ItemStack(CoolingItems.ADVANCED_CASE_FAN.get()));
        }
        hardware.setStackInSlot(PersonalComputerBlockEntity.GPU_SLOTS_START,
                new ItemStack(EraParts.cardFor(board, GpuSpec.class)));
        // The board's last slot is a full-length one (its second is x1, which takes no x16 card).
        hardware.setStackInSlot(PersonalComputerBlockEntity.GPU_SLOTS_START + EXA_CARD_SLOT, card);
        hardware.setStackInSlot(PersonalComputerBlockEntity.DISK_SLOTS_START,
                new ItemStack(EraParts.diskFor(HardwareEra.EXA)));
        if (!computer.installOs(FRAMES_12)) {
            throw new IllegalStateException("Frames 12 did not go on the Exa computer");
        }
        computer.console().install(Programs.TENSORSTREAM.toString());
        for (final ResourceLocation program : programs) {
            computer.console().install(program.toString());
        }
        computer.togglePower();
        return computer;
    }

    /** Starts a training of {@code model} on {@link #DATASET}, on the machine named or the fastest. */
    public static TrainOperation train(final MainframeBlockEntity mainframe, final NodeUuid via, final String model,
                                       final String on) {
        final NeuralWork.Outcome started = NeuralWork.train(mainframe, model, DATASET, via, on, 1_000_000L, BY);
        if (!started.ok() || !(started.operation() instanceof TrainOperation training)) {
            throw new IllegalStateException("the training of " + model + " did not start: "
                    + started.said().english());
        }
        return training;
    }
}
