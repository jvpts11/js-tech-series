/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.ai.Architecture;
import dev.jstech.computers.ai.ModelFile;
import dev.jstech.computers.backup.BackupArchive;
import dev.jstech.computers.backup.BackupHolders;
import dev.jstech.computers.backup.BackupPart;
import dev.jstech.computers.backup.TapeContents;
import dev.jstech.computers.blockentity.HbwInterfaceBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.cluster.GroupInstalls;
import dev.jstech.computers.crafting.CraftingPattern;
import dev.jstech.computers.crafting.HeldIo;
import dev.jstech.computers.crafting.NetworkCraftOperation;
import dev.jstech.computers.crafting.NetworkProcessingOperation;
import dev.jstech.computers.crafting.ProcessingPattern;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.neural.NeuralFiles;
import dev.jstech.computers.neural.NeuralState;
import dev.jstech.computers.neural.NeuralWork;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.slurry.JobKind;
import dev.jstech.computers.slurry.JobState;
import dev.jstech.computers.slurry.Slurry;
import dev.jstech.computers.slurry.SlurryJob;
import dev.jstech.computers.storage.DriveVolumes;
import dev.jstech.computers.storage.LocalStore;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.storage.StorageVolume;
import dev.jstech.computers.storage.StorageVolumes;
import dev.jstech.computers.supercomputer.Supercomputers;
import dev.jstech.core.persistence.SaveFiles;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.CraftingFixtures.Network;
import dev.jstech.tests.testkit.computers.CraftingRig;
import dev.jstech.tests.testkit.computers.NetworkFixtures;
import dev.jstech.tests.testkit.computers.ServerStacks;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import static dev.jstech.tests.testkit.computers.CraftingFixtures.buildCraftingNetwork;
import static dev.jstech.tests.testkit.computers.CraftingFixtures.cobblePattern;
import static dev.jstech.tests.testkit.computers.CraftingFixtures.emptyGrid;
import static dev.jstech.tests.testkit.computers.CraftingFixtures.kiln;
import static dev.jstech.tests.testkit.computers.CraftingFixtures.kilnRig;
import static dev.jstech.tests.testkit.computers.CraftingFixtures.storageKey;

/**
 * What a network's work never loses, takes twice or keeps for good: what a craft holds over one reload and the next,
 * what its recipes leave in the grid, what its machine makes while its interface is paused, the private part of a
 * disk, the disks' file on the world's own disk, a supercomputer's nodes once their job is cancelled, the models of an
 * add-on that is gone, and the backups the world keeps.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class NothingLostGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 6;
    private static final int LONG = 1_200;
    private static final StorageKey STONE = StorageKey.of(Items.STONE);
    private static final StorageKey DIAMOND = StorageKey.of(Items.DIAMOND);
    private static final ResourceLocation DEBIAN = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "debian");
    // A supercomputer of two nodes on a Mainframe's backbone.
    private static final BlockPos MAINFRAME = new BlockPos(1, 2, 3);
    private static final BlockPos CABLE_A = new BlockPos(2, 2, 3);
    private static final BlockPos CABLE_B = new BlockPos(3, 2, 3);
    private static final BlockPos HUB = new BlockPos(3, 2, 4);
    private static final BlockPos FABRIC = new BlockPos(4, 2, 4);
    private static final BlockPos NODE_RACK = new BlockPos(4, 3, 4);
    private static final int NODES = 2;
    private static final double ENDLESS_WORK = 1.0e30;

    private NothingLostGameTests() {
    }

    // Crafts

    /**
     * What a step restored from a save holds apart is saved with it again, so a second reload loses none of it; the
     * pool it shared with its pipeline is the pipeline's to save, and never comes back twice.
     */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void restoredStep_keepsWhatItHoldsOverASecondReload(final GameTestHelper helper) {
        final Network net = buildCraftingNetwork(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final ServerLevel level = helper.getLevel();
                    final NetworkUuid network = net.mainframe().networkUuid();
                    final HolderLookup.Provider registries = level.registryAccess();
                    final HeldIo pipeline = new HeldIo(level, network);
                    pipeline.insert(DIAMOND, 5L);
                    final NetworkProcessingOperation step = new NetworkProcessingOperation(level, network,
                            cobblePattern(200), 8, List.of(), UUID.randomUUID(), "test", pipeline);
                    final NetworkProcessingOperation once = NetworkProcessingOperation.restore(
                            step.saveState(registries), level, network, List.of(), registries);
                    helper.assertTrue(once != null && once.isNested(), "the step is restored, apart from the network");
                    // What its machine makes meanwhile goes into the pool it keeps for itself.
                    once.io().insert(STONE, 3L);
                    final NetworkProcessingOperation twice = NetworkProcessingOperation.restore(
                            once.saveState(registries), level, network, List.of(), registries);
                    helper.assertTrue(twice != null, "and restored again");
                    twice.abandon();
                    helper.assertValueEqual(net.storage(helper).count(STONE), 3L,
                            "ended, it hands the network the three stone it held all along");
                    helper.assertValueEqual(net.storage(helper).count(DIAMOND), 0L,
                            "and none of what its pipeline held, which the pipeline saves itself");
                })
                .thenSucceed();
    }

    /** A saved craft whose result nothing knows any more still gives back what it had gathered. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void restoredCraft_givesBackItsPoolWhenItsResultIsGone(final GameTestHelper helper) {
        final Network net = buildCraftingNetwork(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final ServerLevel level = helper.getLevel();
                    final NetworkUuid network = net.mainframe().networkUuid();
                    final HeldIo pool = new HeldIo(level, network);
                    pool.insert(DIAMOND, 5L);
                    final CompoundTag saved = new CompoundTag();
                    saved.putString("Result", "a mod's item, its mod gone");
                    saved.putLong("Requested", 1L);
                    saved.put("Pool", pool.save(level.registryAccess()));
                    final NetworkCraftOperation.Restored restored = NetworkCraftOperation.restore(saved,
                            net.mainframe(), level, network, level.registryAccess());
                    helper.assertTrue(restored.operation() == null, "the craft cannot go on");
                    helper.assertValueEqual(net.storage(helper).count(DIAMOND), 5L,
                            "and the diamonds it had gathered are in storage again");
                })
                .thenSucceed();
    }

    /** A craft gives back what its recipe leaves in the grid: a cake's three buckets. */
    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void craft_givesBackTheEmptyBuckets(final GameTestHelper helper) {
        final Network net = buildCraftingNetwork(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    net.seed(Items.MILK_BUCKET, 3);
                    net.seed(Items.SUGAR, 2);
                    net.seed(Items.EGG, 1);
                    net.seed(Items.WHEAT, 3);
                    helper.assertTrue(net.cc().loadPattern(cakePattern()), "the computer keeps the recipe");
                })
                .thenExecuteAfter(SETTLE, () -> helper.assertTrue(net.mainframe().submitNetworkCraft(
                        storageKey(Items.CAKE), 1, false, "test") != null, "the cake is ordered"))
                .thenWaitUntil(() -> helper.assertValueEqual(net.storage(helper).count(Items.CAKE), 1L,
                        "the cake is made"))
                .thenExecute(() -> {
                    helper.assertValueEqual(net.storage(helper).count(Items.MILK_BUCKET), 0L, "the milk is used");
                    helper.assertValueEqual(net.storage(helper).count(Items.BUCKET), 3L, "and its buckets are back");
                })
                .thenSucceed();
    }

    /** What the machine makes while its interface is paused is still the job's, which ends with all of it. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void pausedInterface_stillGivesItsJobWhatItsMachineMakes(final GameTestHelper helper) {
        final Network net = buildCraftingNetwork(helper);
        final CraftingRig rig = kilnRig(helper, net);
        final AtomicReference<NetworkProcessingOperation> job = new AtomicReference<>();
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    net.seed(Items.COBBLESTONE, 16);
                    rig.hold(cobblePattern(200));
                    // The kiln stands still, so everything it is fed is in it as the interface is paused.
                    kiln(rig).setHeld(true);
                })
                .thenExecuteAfter(SETTLE, () -> job.set(net.mainframe().submitNetworkProcessing(cobblePattern(200), 4,
                        "test")))
                .thenWaitUntil(() -> helper.assertValueEqual(rig.inMachine(Items.COBBLESTONE), 4L,
                        "the kiln holds the job's four cobblestone"))
                .thenExecute(() -> {
                    rig.part().setPaused(true, "");
                    kiln(rig).setHeld(false);
                })
                .thenWaitUntil(() -> helper.assertTrue(job.get().isDone(), "the job ends though its interface rests"))
                .thenExecute(() -> {
                    helper.assertValueEqual(job.get().toRecord().status(), OperationRecord.STATUS_COMPLETED,
                            "with all it asked for");
                    helper.assertValueEqual(job.get().produced(), 4L, "its own four stone");
                })
                .thenSucceed();
    }

    /** A request of one thing its machine gives by chance puts one lot in the machine, not as many as it takes. */
    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void chanceRecipe_neverFillsTheMachineForOneItem(final GameTestHelper helper) {
        final Network net = buildCraftingNetwork(helper);
        final CraftingRig rig = kilnRig(helper, net);
        final ProcessingPattern flint = new ProcessingPattern(
                List.of(new ProcessingPattern.ProcessingInput(storageKey(Items.GRAVEL), 1L)),
                List.of(new ProcessingPattern.ProcessingOutput(storageKey(Items.FLINT), 1L, 10)), 200);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    net.seed(Items.GRAVEL, 64);
                    rig.hold(flint);
                    kiln(rig).setHeld(true);
                })
                .thenExecuteAfter(SETTLE, () -> net.mainframe().submitNetworkProcessing(flint, 1, "test"))
                .thenExecuteAfter(40, () -> helper.assertValueEqual(rig.inMachine(Items.GRAVEL), 1L,
                        "one lot waits in the kiln, and the rest of the gravel in storage"))
                .thenExecute(() -> kiln(rig).setHeld(false))
                .thenWaitUntil(() -> helper.assertValueEqual(net.storage(helper).count(Items.FLINT), 1L,
                        "the flint is made of it"))
                .thenSucceed();
    }

    // Storage

    /** Taking all a disk shows leaves the rest of it private, however often it is asked, a reload in between too. */
    @GameTest(template = ARENA)
    public static void publicShare_isNeverFilledByWhatIsPrivate(final GameTestHelper helper) {
        final MinecraftServer server = helper.getLevel().getServer();
        final ItemStack disk = new ItemStack(ComputingModule.disk(StorageTier.NVME, DiskSize.TB_1));
        final LocalStore store = new LocalStore(List.of(disk), () -> { });
        final long held = store.capacity() / 2;
        DriveVolumes.of(disk).add(DIAMOND, held);
        helper.assertTrue(store.setPublicPermille(0, 100), "a tenth of the disk is shown");
        final long shown = store.publicView().getOrDefault(DIAMOND, 0L);
        helper.assertTrue(shown > 0L && shown < held, "part of the diamonds is public: " + shown + " of " + held);
        long taken = 0L;
        for (int i = 0; i < 5; i++) {
            taken += store.extractPublic(DIAMOND, held);
        }
        helper.assertValueEqual(taken, shown, "what was public is all that ever comes out");
        final StorageVolume read = StorageVolumes.factory().deserializer().apply(StorageVolumes.get(server).save(
                new CompoundTag(), server.registryAccess()), server.registryAccess()).find(
                DriveVolumes.peek(disk).id());
        helper.assertTrue(read != null && read.publicItems(store.capacityWeight(), 100).isEmpty(),
                "and a world loaded again shows no more of it");
        helper.assertValueEqual(store.count(DIAMOND), held - shown, "the private ones are all there");
        DriveVolumes.erase(disk);
        helper.succeed();
    }

    /** What the disks hold reaches their file within seconds of a change, long before the world's next save. */
    @GameTest(template = ARENA, timeoutTicks = LONG)
    public static void disksFile_isWrittenSoonAfterTheyChange(final GameTestHelper helper) {
        final MinecraftServer server = helper.getLevel().getServer();
        final ItemStack disk = new ItemStack(ComputingModule.disk(StorageTier.NVME, DiskSize.TB_1));
        DriveVolumes.of(disk).add(DIAMOND, 7L);
        final UUID id = DriveVolumes.peek(disk).id();
        helper.succeedWhen(() -> {
            StorageVolumes.get(server).writeWhenDue(server);
            // Every test's disks are in that file, so it is read once a second only.
            helper.assertTrue(helper.getTick() % 20 == 0 && savedVolume(server, id), "the disk is in the file");
        });
    }

    // Supercomputers

    /** The last job of a queue cancelled lets its nodes go, and a supercomputer broken fails the jobs sent to it. */
    @GameTest(template = ARENA, timeoutTicks = LONG)
    public static void slurry_letsGoOfTheNodesOfAJobThatIsOver(final GameTestHelper helper) {
        placeSupercomputer(helper);
        final int[] id = {0};
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(hub(helper).networkUuid() != null && Supercomputers.figures(
                        helper.getLevel(), hub(helper)).readyNodes() >= NODES, "both nodes are ready"))
                .thenExecute(() -> id[0] = sent(helper))
                .thenWaitUntil(() -> helper.assertTrue(state(helper, id[0]) == JobState.RUNNING
                        && hub(helper).jobNodes() == NODES, "the job holds both nodes"))
                .thenExecute(() -> {
                    helper.assertTrue(Slurry.cancel(helper.getLevel(), hub(helper).networkUuid(), id[0]),
                            "the job, the only one there is, is cancelled");
                    helper.assertValueEqual(hub(helper).jobNodes(), 0, "and its nodes are free at once");
                    id[0] = sent(helper);
                    Slurry.gone(helper.getLevel(), hub(helper).nodeUuid());
                    helper.assertTrue(state(helper, id[0]) == JobState.FAILED,
                            "a job of a supercomputer that is gone fails rather than wait for ever");
                })
                .thenSucceed();
    }

    // The cluster manager's installs

    /** The same program is not put twice at once on one group: a second ask is refused while the first is at it. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void groupInstall_isRefusedWhileTheSameIsUnderWay(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = NetworkFixtures.storageNetwork(helper);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final ServerRackBlockEntity rack = NetworkFixtures.seededRack(helper);
                    rack.unitHost(0).installOs(DEBIAN);
                    final List<GroupInstalls.Target> servers =
                            List.of(new GroupInstalls.Target("srv-1", level -> rack.unitHost(0)));
                    helper.assertTrue(GroupInstalls.start(helper.getLevel(), mainframe.networkUuid(),
                            GroupInstalls.Mode.INSTALL, "web", Programs.DATA_COMPRESSOR, "mirror", servers, 1),
                            "the install starts");
                    helper.assertFalse(GroupInstalls.start(helper.getLevel(), mainframe.networkUuid(),
                            GroupInstalls.Mode.INSTALL, "web", Programs.DATA_COMPRESSOR, "mirror", servers, 1),
                            "the same on the same group is refused meanwhile");
                    helper.assertValueEqual(GroupInstalls.on(mainframe.networkUuid()).size(), 1, "one is under way");
                })
                .thenSucceed();
    }

    // The network's AI

    /** A model on an architecture nothing declares now is kept as it was saved, and is back once something does. */
    @GameTest(template = ARENA)
    public static void neuralState_keepsAModelWhoseArchitectureIsGone(final GameTestHelper helper) {
        final HolderLookup.Provider registries = helper.getLevel().registryAccess();
        final NetworkUuid network = new NetworkUuid(UUID.randomUUID());
        final NeuralState state = new NeuralState();
        state.seeModel(network, new NodeUuid(UUID.randomUUID()), "models/odd.mdl", ModelFile.create(UUID.randomUUID(),
                "odd", "", "", Architecture.MLP, 100_000L, 4_096L));
        final CompoundTag saved = state.save(new CompoundTag(), registries);
        rewrite(saved, "architecture=mlp", "architecture=gonemod:perceiver");
        final NeuralState without = NeuralState.factory().deserializer().apply(saved, registries);
        helper.assertTrue(without.models(network).isEmpty(), "with its add-on gone the model cannot be read");
        final CompoundTag again = without.save(new CompoundTag(), registries);
        rewrite(again, "architecture=gonemod:perceiver", "architecture=mlp");
        final NeuralState back = NeuralState.factory().deserializer().apply(again, registries);
        helper.assertTrue(back.model(network, "odd").isPresent(), "and it is there again once it can");
        helper.succeed();
    }

    /** A model whose file was deleted by any program is found no more, however the catalogue came to know it. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void findModel_forgetsOneWhoseFileIsGone(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = NetworkFixtures.storageNetwork(helper);
        final String path = "models/ghost.mdl";
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final ServerLevel level = helper.getLevel();
                    final NetworkUuid network = mainframe.networkUuid();
                    final ModelFile model = ModelFile.create(UUID.randomUUID(), "ghost", "", "", Architecture.MLP,
                            100_000L, 4_096L).writing(ModelFile.WRITTEN);
                    helper.assertTrue(NeuralFiles.write(level, network, mainframe.nodeUuid(), path, model.write()),
                            "the model is written on the Mainframe's disk");
                    NeuralState.of(level.getServer()).seeModel(network, mainframe.nodeUuid(), path, model);
                    helper.assertTrue(NeuralWork.findModel(level, network, "ghost").isPresent(), "it is found");
                    helper.assertTrue(NeuralFiles.delete(level, network, mainframe.nodeUuid(), path),
                            "its file is deleted, with nothing said to the catalogue");
                    helper.assertTrue(NeuralWork.findModel(level, network, "ghost").isEmpty(), "it is not found again");
                    helper.assertTrue(NeuralState.of(level.getServer()).models(network).isEmpty(),
                            "and the catalogue lists it no more");
                })
                .thenSucceed();
    }

    // Backups

    /** The world keeps only so many backups of a job that nothing in sight holds, the newest of them. */
    @GameTest(template = ARENA)
    public static void backups_nothingHoldsAreLetGoOldestFirst(final GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final BackupArchive archive = BackupArchive.of(level);
        final NetworkUuid network = new NetworkUuid(UUID.randomUUID());
        for (int day = 0; day < BackupHolders.KEPT_UNSEEN + 5; day++) {
            archive.put(new BackupArchive.Backup(UUID.randomUUID(), "nightly", day, day, Set.of(BackupPart.ITEMS), 1L,
                    1L, new CompoundTag(), network.value()));
        }
        BackupHolders.prune(level, network, "nightly", BackupHolders.KEPT_UNSEEN_ON_TAPE);
        helper.assertValueEqual(archive.madeBy(network, "nightly").size(), BackupHolders.KEPT_UNSEEN + 5,
                "tapes put away in a chest still hold what was written on them");
        BackupHolders.prune(level, network, "nightly", BackupHolders.KEPT_UNSEEN);
        final List<BackupArchive.Backup> kept = archive.madeBy(network, "nightly");
        helper.assertValueEqual(kept.size(), BackupHolders.KEPT_UNSEEN, "as many as may lie in a chest are kept");
        helper.assertValueEqual(kept.getLast().madeAt(), 5L, "and the oldest went");
        kept.forEach(backup -> archive.remove(backup.id()));
        helper.succeed();
    }

    /** What a backup cut short left on a tape is taken off it, and its room is the tape's again. */
    @GameTest(template = ARENA)
    public static void tape_hasItsRoomBackWithoutTheBackupCutShort(final GameTestHelper helper) {
        final UUID whole = UUID.randomUUID();
        final UUID cut = UUID.randomUUID();
        final TapeContents tape = TapeContents.BLANK
                .written(new TapeContents.Spot(whole, 0L, 100L, "nightly", 0L, 1L, 1, 1))
                .written(new TapeContents.Spot(cut, 100L, 400L, "nightly", 0L, 1L, 1, 2));
        final TapeContents left = tape.without(cut);
        helper.assertValueEqual(left.used(), 100L, "the tape is written up to the whole backup only");
        helper.assertTrue(left.spotOf(cut) == null && left.spotOf(whole) != null, "which is still on it");
        helper.assertValueEqual(left.head(), 100L, "and its head is no further than that");
        helper.succeed();
    }

    /* A cake, as the game makes it. */
    private static CraftingPattern cakePattern() {
        final List<ItemStack> grid = emptyGrid();
        for (int column = 0; column < 3; column++) {
            grid.set(column, new ItemStack(Items.MILK_BUCKET));
            grid.set(6 + column, new ItemStack(Items.WHEAT));
        }
        grid.set(3, new ItemStack(Items.SUGAR));
        grid.set(4, new ItemStack(Items.EGG));
        grid.set(5, new ItemStack(Items.SUGAR));
        return new CraftingPattern(grid, new ItemStack(Items.CAKE));
    }

    /* Whether the world's file of the disks holds the volume {@code id} now. */
    private static boolean savedVolume(final MinecraftServer server, final UUID id) {
        final Path file = SaveFiles.file(server.overworld(), StorageVolumes.DATA_NAME);
        if (!Files.isRegularFile(file)) {
            return false;
        }
        try {
            final CompoundTag data = NbtIo.readCompressed(file, NbtAccounter.unlimitedHeap()).getCompound("data");
            for (final Tag volume : data.getList("Volumes", Tag.TAG_COMPOUND)) {
                if (((CompoundTag) volume).hasUUID("Id") && ((CompoundTag) volume).getUUID("Id").equals(id)) {
                    return true;
                }
            }
            return false;
        } catch (final IOException unreadable) {
            return false;
        }
    }

    /* Has the text of the one model saved in {@code saved} say {@code to} where it says {@code from}. */
    private static void rewrite(final CompoundTag saved, final String from, final String to) {
        final CompoundTag model = saved.getList("Networks", Tag.TAG_COMPOUND).getCompound(0)
                .getList("Models", Tag.TAG_COMPOUND).getCompound(0);
        model.putString("Text", model.getString("Text").replace(from, to));
    }

    /* A running Mainframe with a supercomputer of two nodes on its backbone, each running Debian. */
    private static void placeSupercomputer(final GameTestHelper helper) {
        TestWorldBuilder.forGameTest(helper).placeRunningMainframe(MAINFRAME);
        TestCables.lay(helper, CABLE_A, ComputingModule.HBW_CABLE);
        TestCables.lay(helper, CABLE_B, ComputingModule.HBW_CABLE);
        helper.setBlock(HUB, ComputingModule.HBW_INTERFACE.get());
        TestCables.lay(helper, FABRIC, ComputingModule.HPC_CABLE);
        helper.setBlock(NODE_RACK, ComputingModule.SUPERCOMPUTER_RACK.get());
        if (!(helper.getBlockEntity(NODE_RACK) instanceof ServerRackBlockEntity rack)) {
            throw new IllegalStateException("no rack at " + NODE_RACK);
        }
        for (final int row : new int[] {0, 2}) {
            rack.getServers().setStackInSlot(row, ServerStacks.defaultSupercomputerNode());
            helper.assertTrue(rack.insertDrive(row, new ItemStack(ComputingModule.disk(StorageTier.NVME,
                    DiskSize.TB_1))) && rack.unitHost(row).installOs(DEBIAN), "node " + row + " runs Debian");
        }
    }

    private static HbwInterfaceBlockEntity hub(final GameTestHelper helper) {
        if (!(helper.getBlockEntity(HUB) instanceof HbwInterfaceBlockEntity hub)) {
            throw new IllegalStateException("no HBW Interface at " + HUB);
        }
        return hub;
    }

    /* A job that never ends on both nodes, sent to the queue; its number. */
    private static int sent(final GameTestHelper helper) {
        final Slurry.Submission sent = Slurry.submit(helper.getLevel(), hub(helper).networkUuid(), hub(helper),
                JobKind.WEATHER, "5", NODES, ENDLESS_WORK, "", null);
        helper.assertTrue(sent.queued() && sent.job() != null, "the job is queued");
        return sent.job().id();
    }

    private static JobState state(final GameTestHelper helper, final int id) {
        return Slurry.job(helper.getLevel(), hub(helper).networkUuid(), id).map(SlurryJob::state).orElse(null);
    }
}
