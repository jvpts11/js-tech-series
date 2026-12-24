/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.cluster.ClusterBook;
import dev.jstech.computers.crafting.CraftPlanner;
import dev.jstech.computers.crafting.ProcessingPattern;
import dev.jstech.computers.database.Database;
import dev.jstech.computers.database.DatabaseStore;
import dev.jstech.computers.database.DbColumn;
import dev.jstech.computers.database.DbTable;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.operation.HandLocks;
import dev.jstech.computers.operation.NetworkIndex;
import dev.jstech.computers.operation.NetworkUpdateOperation;
import dev.jstech.computers.operation.index.ItemLocation;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.os.raid.MdArrays;
import dev.jstech.computers.program.IqlEngine;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.iql.query.IqlType;
import dev.jstech.computers.program.iql.query.IqlValue;
import dev.jstech.computers.storage.DriveVolumes;
import dev.jstech.computers.storage.LocalStore;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.workshop.UpdateAction;
import dev.jstech.computers.workshop.UpdateDoor;
import dev.jstech.computers.workshop.UpdateDrawer;
import dev.jstech.computers.workshop.UpdateRequest;
import dev.jstech.computers.workshop.WorkshopCard;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.CraftingRig;
import dev.jstech.tests.testkit.computers.NetworkFixtures;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * What a network never loses sight of: the items of the two disks of a software mirror, which count as one; a hold a
 * waiting request may spend; the room of a write under way; the item an UPDATE brings back; the chance a craft has to
 * run again for; a long text in a database; and what a server and its cluster are set to.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class DataKeptGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 6;
    private static final BlockPos AT = new BlockPos(4, 2, 4);
    private static final BlockPos PC = new BlockPos(5, 2, 3);
    private static final BlockPos PC_CABLE = new BlockPos(4, 2, 3);
    /* The second disk's bay, beside the one the system is on. */
    private static final int SECOND = 1;
    private static final long PLENTY = Long.MAX_VALUE / 4;
    private static final StorageKey DIAMOND = StorageKey.of(Items.DIAMOND);
    private static final StorageKey IRON = StorageKey.of(Items.IRON_INGOT);
    private static final ResourceLocation UBUNTU = ResourceLocation.fromNamespaceAndPath("jsc", "ubuntu");
    /* A chain long enough that weighing every way of every step of it against the others would never end. */
    private static final List<Item> CHAIN = List.of(Items.COAL, Items.CHARCOAL, Items.STICK, Items.STRING,
            Items.FEATHER, Items.FLINT, Items.LEATHER, Items.PAPER, Items.BOOK, Items.BRICK, Items.CLAY_BALL,
            Items.SUGAR, Items.EGG, Items.BONE, Items.BLAZE_ROD, Items.GUNPOWDER, Items.QUARTZ, Items.EMERALD,
            Items.DIAMOND, Items.SLIME_BALL);
    /* How many recipes make each thing of the chain out of the one before. */
    private static final int WAYS = 3;
    /* More than one string of a saved file holds. */
    private static final int LONG_TEXT = 200_000;

    private DataKeptGameTests() {
    }

    /**
     * A mirror counts as one disk, as large as the smaller of its two; what both held is on the first, once; it
     * publishes one share, the same on both; and stopped, each disk has its own room again.
     */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void mirror_countsItsTwoDisksAsOne(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = withSecondDisk(helper, DiskSize.TB_1);
        final long first = alone(pc, 0).capacity();
        final long second = alone(pc, SECOND).capacity();
        helper.assertValueEqual(pc.localStore().capacity(), first + second, "the room of the two apart");
        helper.assertValueEqual(alone(pc, 0).insert(DIAMOND, 40L), 40L, "what the first takes");
        helper.assertValueEqual(alone(pc, SECOND).insert(DIAMOND, 50L), 50L, "what the second takes");

        final MdArrays.Result made = MdArrays.create(pc, "md0", List.of("sda", "sdb"), 0L);
        helper.assertTrue(made.ok(), "the mirror is made; said " + made.message().english());
        helper.assertValueEqual(pc.localStore().capacity(), Math.min(first, second), "the mirror's room");
        helper.assertValueEqual(pc.localStore().count(DIAMOND), 90L, "what the mirror holds");
        helper.assertValueEqual(alone(pc, 0).count(DIAMOND), 90L, "what is on its first disk");
        helper.assertValueEqual(alone(pc, SECOND).count(DIAMOND), 0L, "what is counted again on its second");
        pc.setDiskPrivacy(0, 500);
        helper.assertValueEqual(DriveVolumes.publicPermille(pc.diskInSlot(SECOND)), 500, "the share of its copy");

        helper.assertTrue(MdArrays.stop(pc, "md0").ok(), "the mirror is stopped");
        helper.assertValueEqual(pc.localStore().capacity(), first + second, "the room of the two apart again");
        helper.assertValueEqual(pc.localStore().count(DIAMOND), 90L, "what the two hold, stopped");
        helper.succeed();
    }

    /** Filled to the last item, a mirror still fits whole on the disk that stays when the other is pulled out. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void mirror_filledUpFitsOnTheDiskThatStays(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = withSecondDisk(helper, DiskSize.TB_1);
        // The larger one holds what the mirror keeps, so it is the one filled.
        helper.assertValueEqual(alone(pc, SECOND).insert(DIAMOND, 1L), 1L, "what the second takes");
        helper.assertTrue(MdArrays.create(pc, "md0", List.of("sda", "sdb"), 0L).ok(), "the mirror is made");
        final long all = pc.localStore().insert(DIAMOND, PLENTY) + 1L;
        helper.assertValueEqual(all, pc.localStore().capacity(), "what the full mirror holds");
        final ItemStack pulled = pc.getHardware().extractItem(PersonalComputerBlockEntity.DISK_SLOTS_START + SECOND,
                1, false);
        helper.assertValueEqual(alone(pc, 0).count(DIAMOND), all, "what the disk that stays holds");
        helper.assertValueEqual(new LocalStore(List.of(pulled), () -> { }).count(DIAMOND), 0L, "what left with it");
        helper.succeed();
    }

    /** Two disks holding more than one of them has room for make no mirror, and mdadm says why. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void mirror_refusedWhenOneDiskHasNoRoomForBoth(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = withSecondDisk(helper, DiskSize.GB_500);
        final long first = alone(pc, 0).insert(DIAMOND, PLENTY);
        final long second = alone(pc, SECOND).insert(DIAMOND, PLENTY);
        helper.assertTrue(first > 0L && second > 0L, "both are full");
        final MdArrays.Result made = MdArrays.create(pc, "md0", List.of("sda", "sdb"), 0L);
        helper.assertTrue(!made.ok() && made.message().english().contains("does not fit"),
                "mdadm refuses and says why; said " + made.message().english());
        helper.assertTrue(MdArrays.views(pc, 0L).isEmpty(), "no array is made");
        helper.assertValueEqual(pc.localStore().count(DIAMOND), first + second, "what the two hold still");
        helper.succeed();
    }

    /**
     * A mirror from when each of its disks counted for itself holds items on both: all of them are counted, and they
     * come together on the first when the mirror is looked at.
     */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void mirror_withItemsOnBothDisksBringsThemTogether(final GameTestHelper helper) {
        final PersonalComputerBlockEntity pc = withSecondDisk(helper, DiskSize.GB_500);
        helper.assertTrue(MdArrays.create(pc, "md0", List.of("sda", "sdb"), 0L).ok(), "the mirror is made");
        alone(pc, 0).insert(DIAMOND, 10L);
        alone(pc, SECOND).insert(DIAMOND, 20L);
        helper.assertValueEqual(pc.localStore().count(DIAMOND), 30L, "what is counted while it is on both");
        helper.assertValueEqual(MdArrays.views(pc, 0L).size(), 1, "the arrays shown");
        helper.assertValueEqual(alone(pc, 0).count(DIAMOND), 30L, "what is on the first disk once looked at");
        helper.assertValueEqual(pc.localStore().count(DIAMOND), 30L, "what is counted then");
        helper.succeed();
    }

    /** A request that waits for items others hold leaves the hold it may spend as it is until it can have it all. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void waitingRequest_spendsItsHoldOnlyOnceItGoesAhead(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork network = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        network.seed(Items.IRON_INGOT, 64);
        final MainframeBlockEntity mainframe = network.mainframe();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(iql(helper, mainframe, "LOCK 40 iron_ingot AS 'mine'").ok(), "the first hold");
                    helper.assertTrue(iql(helper, mainframe, "LOCK 24 iron_ingot AS 'other'").ok(), "the second");
                    final IqlEngine.Outcome drop = iql(helper, mainframe, "DROP 64 iron_ingot USING LOCK 'mine'");
                    helper.assertTrue(drop.ok(), "the DROP starts; got " + drop.message());
                })
                .thenExecuteAfter(SETTLE, () -> {
                    final HandLocks.HandLock mine = mainframe.networkIndex().handLocks().named("mine");
                    helper.assertTrue(mine != null && mine.amount() == 40L, "while it waits the hold is whole; got "
                            + (mine == null ? "none" : mine.amount()));
                    helper.assertValueEqual(mainframe.networkIndex().available(IRON), 0L, "what anybody else may take");
                    helper.assertTrue(iql(helper, mainframe, "UNLOCK 'other'").ok(), "the other lets go");
                })
                .thenWaitUntil(() -> helper.assertTrue(
                        mainframe.networkIndex().grossAvailable(IRON, null) == 0L, "then it drops all 64"))
                .thenSucceed();
    }

    /** Asked for all there is, a request that took all there is is done, not short of an endless number. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void requestForAll_isDoneOnceItTookAllThereWas(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork network = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        network.seed(Items.IRON_INGOT, 64);
        final MainframeBlockEntity mainframe = network.mainframe();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final IqlEngine.Outcome drop = iql(helper, mainframe, "DROP ALL iron_ingot");
                    helper.assertTrue(drop.ok(), "the DROP starts; got " + drop.message());
                })
                .thenWaitUntil(() -> helper.assertTrue(lastDrop(mainframe) != -1, "it settles"))
                .thenExecute(() -> helper.assertValueEqual(lastDrop(mainframe), OperationRecord.STATUS_COMPLETED,
                        "how it ended"))
                // The catalogue is read again a moment after the storage changes.
                .thenWaitUntil(() -> helper.assertValueEqual(mainframe.networkIndex().grossAvailable(IRON, null), 0L,
                        "what is left"))
                .thenSucceed();
    }

    /** The room a write has yet to fill is nobody else's until it wrote it or gave up, however many ticks it takes. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void roomOfAWriteUnderWay_isKeptFromTheNext(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork network = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        final NetworkIndex index = network.mainframe().networkIndex();
        final UUID write = UUID.randomUUID();
        final ItemLocation[] before = new ItemLocation[1];
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(!free(helper, network).isEmpty(), "the network has a server"))
                .thenExecuteAfter(SETTLE, () -> {
                    before[0] = free(helper, network).getFirst();
                    index.reserveRoom(write, Map.of(before[0].server(), 100L), StorageKey.MB_EQ_PER_ITEM);
                })
                .thenExecuteAfter(2, () -> {
                    helper.assertValueEqual(freeOn(helper, network, before[0].server()),
                            before[0].quantity() - 100L * StorageKey.MB_EQ_PER_ITEM, "the room left ticks later");
                    index.wroteRoom(write, before[0].server(), 40L * StorageKey.MB_EQ_PER_ITEM);
                })
                .thenExecuteAfter(2, () -> {
                    helper.assertValueEqual(freeOn(helper, network, before[0].server()),
                            before[0].quantity() - 60L * StorageKey.MB_EQ_PER_ITEM, "the room left once it wrote 40");
                    index.letRoomGo(write);
                })
                .thenExecuteAfter(2, () -> helper.assertValueEqual(freeOn(helper, network, before[0].server()),
                        before[0].quantity(), "the room once it gave up"))
                .thenSucceed();
    }

    /** From when the card's drawer takes the item until it is back in storage it is in one of the two at every tick. */
    @GameTest(template = ARENA, timeoutTicks = 900)
    public static void update_keepsTheItemInTheDrawerUntilItIsWritten(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        TestCables.lay(helper, PC_CABLE, ComputingModule.ETHERNET_CABLE);
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper).placeRunningPersonalComputer(PC);
        final NetworkUpdateOperation[] op = new NetworkUpdateOperation[1];
        final boolean[] reached = new boolean[1];
        final boolean[] missing = new boolean[1];
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    pc.getHardware().setStackInSlot(PersonalComputerBlockEntity.GPU_SLOTS_START + 1,
                            UpdateDoor.cardItem(WorkshopCard.FURNACE));
                    net.seed(Items.RAW_IRON, 1);
                })
                .thenWaitUntil(() -> helper.assertTrue(pc.networkUuid() != null && net.storage(helper.getLevel())
                        .count(Items.RAW_IRON) == 1L, "the network holds the raw iron and the computer is on it"))
                .thenExecute(() -> op[0] = net.mainframe().networkOperations().update(new UpdateRequest(
                        pc.getBlockPos(), StorageKey.of(Items.RAW_IRON), 1L, UpdateAction.SMELT, 0, "", null, null,
                        null, "test")))
                .thenWaitUntil(() -> {
                    long inDrawer = 0L;
                    for (int slot = 0; slot < UpdateDrawer.SLOTS; slot++) {
                        inDrawer += pc.updateDrawer().slot(slot).getCount();
                    }
                    reached[0] |= inDrawer > 0L;
                    missing[0] |= reached[0] && inDrawer
                            + net.rack().getServerStorage(0).count(Items.IRON_INGOT) == 0L;
                    helper.assertTrue(op[0] != null && op[0].isDone(), "the UPDATE ends");
                })
                .thenExecute(() -> {
                    helper.assertTrue(reached[0], "the drawer took the item");
                    helper.assertFalse(missing[0], "and it was never in neither");
                    helper.assertValueEqual(net.rack().getServerStorage(0).count(Items.IRON_INGOT), 1L,
                            "the ingots back in storage");
                })
                .thenSucceed();
    }

    /**
     * A thing wanted both for what a machine always gives and for what it gives by chance keeps the two apart in its
     * plan, so the machine is fed again until the chance comes out.
     */
    @GameTest(template = ARENA)
    public static void plan_keepsTheStepRunForAChanceApart(final GameTestHelper helper) {
        final StorageKey sand = StorageKey.of(Items.SAND);
        final StorageKey flint = StorageKey.of(Items.FLINT);
        final ProcessingPattern sieve = new ProcessingPattern(
                List.of(new ProcessingPattern.ProcessingInput(StorageKey.of(Items.GRAVEL), 1L)),
                List.of(new ProcessingPattern.ProcessingOutput(sand, 1L, ProcessingPattern.FULL_CHANCE),
                        new ProcessingPattern.ProcessingOutput(flint, 1L, 10)),
                ProcessingPattern.DEFAULT_TIMEOUT_TICKS);
        final ProcessingPattern both = new ProcessingPattern(
                List.of(new ProcessingPattern.ProcessingInput(sand, 4L),
                        new ProcessingPattern.ProcessingInput(flint, 1L)),
                List.of(new ProcessingPattern.ProcessingOutput(DIAMOND, 1L, ProcessingPattern.FULL_CHANCE)),
                ProcessingPattern.DEFAULT_TIMEOUT_TICKS);
        final CraftPlanner.Plan plan = CraftPlanner.plan(DIAMOND, 1, List.of(), List.of(sieve, both),
                Map.of(StorageKey.of(Items.GRAVEL), 64L));
        helper.assertTrue(plan.feasible(), "there is gravel for both; missing " + plan.missing());
        helper.assertTrue(plan.steps().stream().anyMatch(step -> flint.equals(step.target())
                && step.targetDemand() == 1L), "one step runs until the flint is out; steps " + plan.steps());
        helper.succeed();
    }

    /** A request short at the bottom of a deep tree of many recipes is answered, whatever ways there are up it. */
    @GameTest(template = ARENA)
    public static void plan_ofADeepTreeThatFallsShortIsAnswered(final GameTestHelper helper) {
        final List<ProcessingPattern> machines = new ArrayList<>();
        for (int step = 1; step < CHAIN.size(); step++) {
            for (int way = 0; way < WAYS; way++) {
                // Told apart by their time alone, as the same recipe in three machines is.
                machines.add(CraftingRig.pattern(CHAIN.get(step - 1), CHAIN.get(step),
                        ProcessingPattern.DEFAULT_TIMEOUT_TICKS + way));
            }
        }
        final StorageKey last = StorageKey.of(CHAIN.getLast());
        helper.assertFalse(CraftPlanner.plan(last, 1, List.of(), machines, Map.of()).feasible(),
                "with nothing to start from there is no way");
        helper.assertTrue(CraftPlanner.plan(last, 1, List.of(), machines, Map.of(StorageKey.of(CHAIN.getFirst()), 1L))
                .feasible(), "and with one of the first there is");
        helper.succeed();
    }

    /** A text longer than one string of a saved file holds comes back whole from a table. */
    @GameTest(template = ARENA)
    public static void longText_isSavedWholeInATable(final GameTestHelper helper) {
        final String text = "x".repeat(LONG_TEXT);
        final DbTable table = new DbTable("notes", false,
                List.of(new DbColumn("body", IqlType.TEXT, false, false, null)), List.of());
        table.rows().add(List.of(IqlValue.text(text)));
        final Database database = new Database(UUID.randomUUID(), "library");
        database.putTable(table);
        final Database again = DatabaseStore.read(throughAFile(DatabaseStore.written(database)));
        final IqlValue cell = again.tables().values().iterator().next().rows().getFirst().getFirst();
        helper.assertTrue(cell instanceof IqlValue.Text(final String value) && value.equals(text),
                "the text reads back as it was written, all " + LONG_TEXT + " of it; got " + cell.shown().length());
        helper.succeed();
    }

    /** With every alert turned off none is on, and one turned on again is the only one. */
    @GameTest(template = ARENA)
    public static void clusterAlerts_allTurnedOffStayOff(final GameTestHelper helper) {
        final MinecraftServer server = helper.getLevel().getServer();
        final NetworkUuid network = new NetworkUuid(UUID.randomUUID());
        helper.assertValueEqual(ClusterBook.alertOn(server, network), ClusterBook.EVERY_ALERT, "what is on at first");
        for (final String kind : ClusterBook.EVERY_ALERT) {
            ClusterBook.alertOn(server, network, kind, false);
        }
        helper.assertTrue(ClusterBook.alertOn(server, network).isEmpty(), "none is on once all are off");
        ClusterBook.alertOn(server, network, ClusterBook.Alerts.HEAT, true);
        helper.assertTrue(ClusterBook.alertOn(server, network).equals(Set.of(ClusterBook.Alerts.HEAT)),
                "one turned on is the only one");
        helper.succeed();
    }

    /** A server told apart from a copy of it is guarded by the password it had, and is found by what it was. */
    @GameTest(template = ARENA)
    public static void serverToldApart_keepsItsPassword(final GameTestHelper helper) {
        final MinecraftServer server = helper.getLevel().getServer();
        final NodeUuid was = new NodeUuid(UUID.randomUUID());
        final NodeUuid now = new NodeUuid(UUID.randomUUID());
        ClusterBook.setAdmin(server, was, "hunter2");
        ClusterBook.renewed(server, was, now);
        helper.assertTrue(ClusterBook.guarded(server, now) && ClusterBook.admits(server, now, "hunter2")
                && !ClusterBook.admits(server, now, ""), "the same password lets a manager in, and none does not");
        helper.assertTrue(ClusterBook.hadBeen(server, now, was) && !ClusterBook.hadBeen(server, was, now),
                "it is known by the server it was");
        ClusterBook.setAdmin(server, was, "");
        ClusterBook.setAdmin(server, now, "");
        helper.succeed();
    }

    /* A running computer, and a second, blank disk of that size beside its own of 500 GB. */
    private static PersonalComputerBlockEntity withSecondDisk(final GameTestHelper helper, final DiskSize size) {
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(AT, UBUNTU);
        pc.getHardware().setStackInSlot(PersonalComputerBlockEntity.DISK_SLOTS_START + SECOND,
                new ItemStack(ComputingModule.disk(StorageTier.SSD, size)));
        return pc;
    }

    /* One disk of the computer read by itself, in no mirror. */
    private static LocalStore alone(final PersonalComputerBlockEntity pc, final int disk) {
        return new LocalStore(List.of(pc.diskInSlot(disk)), () -> { });
    }

    private static List<ItemLocation> free(final GameTestHelper helper,
                                           final TestWorldBuilder.CraftingNetwork network) {
        final ServerLevel level = helper.getLevel();
        return network.mainframe().networkIndex().freeSpace(level, network.mainframe().networkUuid());
    }

    private static long freeOn(final GameTestHelper helper, final TestWorldBuilder.CraftingNetwork network,
                               final NodeUuid server) {
        return free(helper, network).stream().filter(place -> place.server().equals(server))
                .mapToLong(ItemLocation::quantity).findFirst().orElse(0L);
    }

    /* The tag as a file of the world gives it back. */
    private static CompoundTag throughAFile(final CompoundTag tag) {
        final ByteArrayOutputStream written = new ByteArrayOutputStream();
        try {
            NbtIo.write(tag, new DataOutputStream(written));
            return NbtIo.read(new DataInputStream(new ByteArrayInputStream(written.toByteArray())));
        } catch (final IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /* The status the newest settled DROP ended in, or -1 while none has. */
    private static byte lastDrop(final MainframeBlockEntity mainframe) {
        for (final OperationRecord row : mainframe.recentOperations()) {
            if (row.type() == OperationRecord.TYPE_DROP) {
                return row.status();
            }
        }
        return -1;
    }

    private static IqlEngine.Outcome iql(final GameTestHelper helper, final MainframeBlockEntity mainframe,
                                         final String statement) {
        return NetworkFixtures.runIql(mainframe, new ServerCliComputer(mainframe, helper.getLevel()), statement);
    }
}
