/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.chain.ChainParts;
import dev.jstech.computers.chain.machine.ChainMachine;
import dev.jstech.computers.chain.machine.ChainMachineBlockEntity;
import dev.jstech.computers.chain.machine.ChainMachineBlocks;
import dev.jstech.computers.chain.machine.ChainMachines;
import dev.jstech.computers.chain.machine.ShownWork;
import dev.jstech.computers.client.chain.ChainChannels;
import dev.jstech.computers.client.chain.ChainWork;
import dev.jstech.core.client.model.kit.KitModels;
import dev.jstech.core.jstechseries.SeriesCompounds;
import dev.jstech.core.material.Forms;
import dev.jstech.core.material.MaterialUses;
import dev.jstech.core.model.ModelBone;
import dev.jstech.core.model.ModelData;
import dev.jstech.core.model.WorkStages.Stage;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * What a chain machine shows of its work (computers/docs/design/survival.md): the very things it takes and makes
 * going through its model, from its beginning to its end, and none of them at rest, so an idle Crusher holds no ore and
 * an idle Induction Furnace no charge; a tool left in its slot, which stays in sight; and a charge in the form it
 * falls in.
 */
public final class ChainMachineRendererClientTests {

    private static final int SETTLE = 4;
    private static final int WAIT = 400;
    private static final BlockPos CRUSHER_AT = new BlockPos(2, 2, 4);
    private static final BlockPos FURNACE_AT = new BlockPos(8, 2, 4);
    private static final BlockPos STATION_AT = new BlockPos(14, 2, 4);
    private static final String MODE = "mode_";
    private static final String FEED = "feed";
    private static final String BATCH = "batch";
    private static final String MASK = "mask";
    private static final int LOTS = 8;

    private ChainMachineRendererClientTests() {
    }

    /* An idle Lithography Station shows the mask a player left in its slot, the memory chip's, and none with none. */
    @ClientTest(timeoutTicks = 1200)
    public static void lithography_showsTheMaskLeftInItsSlotIdle(final ClientTestContext ctx) {
        final ChainMachine machine = ChainMachines.byId("lithography_vintage").orElseThrow();
        final BlockPos terminal = terminalOf(machine, STATION_AT);
        ctx.thenBuild(0, world -> build(world::setBlock, machine, STATION_AT))
                .thenWaitUntilServer(level -> serverMachine(ctx, level, terminal).formed(), SETTLE * 30,
                        "the station to form", level -> "it stands unformed")
                .thenWaitUntil(() -> clientMachine(ctx, terminal) != null && clientMachine(ctx, terminal).formed(),
                        SETTLE * 30, "the station to form on the client")
                .thenAssert(SETTLE, () -> carries(machine, MASK), "the station's model has a mask to carry")
                .thenAssert(0, () -> through(ctx, terminal, MASK).isEmpty(),
                        "with no mask in its slot, the station shows none")
                .thenServer(0, level -> serverMachine(ctx, level, terminal).getInventory().insertItem(0,
                        new ItemStack(ChainParts.MEMORY_MASKS.getFirst().get()), false))
                .thenWaitUntil(() -> !clientMachine(ctx, terminal).tools().isEmpty(), SETTLE * 30,
                        "the client to learn of the mask")
                .thenAssert(0, () -> through(ctx, terminal, MASK).is(ChainParts.MEMORY_MASKS.getFirst().get()),
                        "idle, the station shows the memory mask left in its slot");
    }

    @ClientTest(timeoutTicks = 2400)
    public static void crusher_standsEmptyIdleAndShowsItsOreAtWork(final ClientTestContext ctx) {
        idleThenAtWork(ctx, "crusher", CRUSHER_AT, List.of(new ItemStack(ChainParts.FERRITE.get(), LOTS)));
    }

    @ClientTest(timeoutTicks = 2400)
    public static void inductionFurnace_standsColdIdleAndMeltsAtWork(final ClientTestContext ctx) {
        idleThenAtWork(ctx, "induction_furnace", FURNACE_AT, List.of(new ItemStack(Items.CALCITE, LOTS),
                new ItemStack(MaterialUses.item(SeriesCompounds.COKE, Forms.LUMP).get(), LOTS)));
    }

    /* Each thing that falls into the Chemical Reactor falls its own way: of the forms drawn for a charge, one shows. */
    @ClientTest(timeoutTicks = 200)
    public static void reactor_showsItsChargeInOneFormAlone(final ClientTestContext ctx) {
        final ChainMachine machine = ChainMachines.byId("chemical_reactor").orElseThrow();
        ctx.then(0, () -> {
            final ModelData model = KitModels.get(machine.modelId()).orElseThrow().data();
            final Set<String> forms = new TreeSet<>();
            model.bones().stream().map(ModelBone::name).filter(name -> name.startsWith(MODE))
                    .forEach(name -> forms.add(name.substring(0, name.indexOf('_', MODE.length()))));
            ctx.assertTrue(forms.equals(Set.of("mode_lumps", "mode_pieces", "mode_powder")), "its forms: " + forms);
            for (final Item thing : List.of(Items.SAND, Items.IRON_INGOT, Items.COAL)) {
                final String form = ChainChannels.of(machine.id(), new ShownWork(List.of(BuiltInRegistries.ITEM
                        .getKey(thing)), List.of(), List.of(), List.of(), List.of(), List.of())).mode();
                ctx.assertTrue(forms.remove(MODE + form), thing + " falls as " + form + ", left " + forms);
            }
        });
    }

    /*
     * Builds machine {@code id} at {@code corner}: idle, it rests with nothing going through it; fed {@code inputs},
     * it begins, goes round its loop with the first of them going in and what it makes coming out, ends, and rests
     * empty again.
     */
    private static void idleThenAtWork(final ClientTestContext ctx, final String id, final BlockPos corner,
                                       final List<ItemStack> inputs) {
        final ChainMachine machine = ChainMachines.byId(id).orElseThrow();
        final BlockPos terminal = terminalOf(machine, corner);
        ctx.thenBuild(0, world -> build(world::setBlock, machine, corner))
                .thenWaitUntilServer(level -> serverMachine(ctx, level, terminal).formed(), SETTLE * 30,
                        "the " + id + " to form", level -> "it stands unformed")
                .thenWaitUntil(() -> clientMachine(ctx, terminal) != null && clientMachine(ctx, terminal).formed(),
                        SETTLE * 30, "the " + id + " to form on the client")
                .thenAssert(SETTLE, () -> carries(machine, FEED) && carries(machine, BATCH),
                        "the " + id + "'s model has places for what goes in and what comes out")
                .thenAssert(0, () -> stage(ctx, terminal) == Stage.REST && through(ctx, terminal, FEED).isEmpty()
                        && through(ctx, terminal, BATCH).isEmpty(), "idle, the " + id + " stands empty")
                .thenServer(0, level -> {
                    for (int slot = 0; slot < inputs.size(); slot++) {
                        serverMachine(ctx, level, terminal).getInventory().insertItem(slot, inputs.get(slot).copy(),
                                false);
                    }
                })
                .thenWaitUntil(() -> stage(ctx, terminal) == Stage.START, WAIT, "the " + id + " to begin")
                .thenWaitUntil(() -> stage(ctx, terminal) == Stage.WORKING, WAIT, "the " + id + " to go round")
                .thenAssert(0, () -> through(ctx, terminal, FEED).is(inputs.getFirst().getItem()),
                        "at work, the " + id + " takes in what it was given")
                .thenAssert(0, () -> !through(ctx, terminal, BATCH).isEmpty(),
                        "at work, the " + id + " gives out what it makes")
                .thenServer(0, level -> serverMachine(ctx, level, terminal).control().setOn(false))
                .thenWaitUntil(() -> stage(ctx, terminal) == Stage.FINISH, WAIT, "the " + id + " to end")
                .thenAssert(0, () -> !through(ctx, terminal, BATCH).isEmpty(),
                        "as it ends, the last of what the " + id + " made still goes out")
                .thenWaitUntil(() -> stage(ctx, terminal) == Stage.REST, WAIT, "the " + id + " to rest")
                .thenAssert(SETTLE, () -> through(ctx, terminal, BATCH).isEmpty(),
                        "at rest again, the " + id + " stands empty");
    }

    /* Whether {@code machine}'s model has a place for the thing of {@code channel}. */
    private static boolean carries(final ChainMachine machine, final String channel) {
        return KitModels.get(machine.modelId()).orElseThrow().data().bones().stream().map(ModelBone::name)
                .anyMatch(name -> (name + "_").contains("_item_" + channel + "_"));
    }

    private static Stage stage(final ClientTestContext ctx, final BlockPos terminal) {
        return ChainWork.of(clientMachine(ctx, terminal)).stages().stage();
    }

    /* The thing of {@code channel} the machine at {@code terminal} shows now. */
    private static ItemStack through(final ClientTestContext ctx, final BlockPos terminal, final String channel) {
        return ChainWork.of(clientMachine(ctx, terminal)).channels().item(channel);
    }

    /* Lays {@code machine}'s blocks from {@code corner} facing north, its Machine Terminal at its place. */
    private static void build(final Placer world, final ChainMachine machine, final BlockPos corner) {
        final List<List<String>> layers = machine.layers();
        for (int y = 0; y < layers.size(); y++) {
            for (int z = 0; z < layers.get(y).size(); z++) {
                final String row = layers.get(y).get(z);
                for (int x = 0; x < row.length(); x++) {
                    final char letter = row.charAt(x);
                    final Block block = letter == '#' ? ChainMachines.terminalOf(machine).get()
                            : ChainMachineBlocks.byId(machine.legend().get(letter)).get();
                    final BlockState state = block.defaultBlockState();
                    world.place(corner.offset(x, y, z), state.hasProperty(HorizontalDirectionalBlock.FACING)
                            ? state.setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH) : state);
                }
            }
        }
    }

    /* Where {@link #build} lays the Machine Terminal of {@code machine} built from {@code corner}. */
    private static BlockPos terminalOf(final ChainMachine machine, final BlockPos corner) {
        final List<List<String>> layers = machine.layers();
        for (int y = 0; y < layers.size(); y++) {
            for (int z = 0; z < layers.get(y).size(); z++) {
                final int x = layers.get(y).get(z).indexOf('#');
                if (x >= 0) {
                    return corner.offset(x, y, z);
                }
            }
        }
        throw new IllegalArgumentException(machine.id() + " has no terminal");
    }

    private static ChainMachineBlockEntity serverMachine(final ClientTestContext ctx, final ServerLevel level,
                                                         final BlockPos terminal) {
        return (ChainMachineBlockEntity) level.getBlockEntity(ctx.abs(terminal));
    }

    private static ChainMachineBlockEntity clientMachine(final ClientTestContext ctx, final BlockPos terminal) {
        return ctx.mc().level.getBlockEntity(ctx.abs(terminal)) instanceof ChainMachineBlockEntity found ? found
                : null;
    }

    /* Where the machine's blocks are set: the test's builder. */
    @FunctionalInterface
    private interface Placer {
        void place(BlockPos at, BlockState state);
    }
}
