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
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.identity.MachineIdentities;
import dev.jstech.computers.item.ServerItem;
import dev.jstech.computers.os.FileSystemType;
import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.disk.DiskLayout;
import dev.jstech.computers.os.disk.DiskPartitions;
import dev.jstech.computers.os.disk.PartitionRole;
import dev.jstech.computers.os.fs.DiskFiles;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.rack.ServerConsoles;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.computers.storage.DriveVolumes;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.persistence.Identity;
import dev.jstech.core.persistence.IdentityLedger;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.ServerStacks;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * A server, a disk or a computer copied with its data (a creative player's middle click, a structure block, a world
 * editor) carries the ids of the one it was copied from (computers/docs/design/implementation.md). The first to stand
 * in a machine keeps them; a copy becomes its own, holding what the other holds, whether the other is loaded or not;
 * and one merely moved keeps its ids.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class CopiedIdentityGameTests {

    private static final String ARENA = "empty";
    private static final BlockPos FIRST = new BlockPos(2, 1, 2);
    private static final BlockPos SECOND = new BlockPos(8, 1, 2);
    private static final StorageKey DIAMOND = StorageKey.of(Items.DIAMOND);
    private static final long HELD = 64L;
    /* The ticks a machine takes to look at what was put in it, with room to spare. */
    private static final int SETTLED = 5;
    /* Something a session keeps, so that a machine that runs with it writes it back. */
    private static final String HOSTNAME = "Hostname";
    /* How far a chunk nothing loads is, in blocks. */
    private static final int FAR = 100_000;

    private CopiedIdentityGameTests() {
    }

    @GameTest(template = ARENA)
    public static void copiedServer_inAnotherRackBecomesItsOwnWithWhatItHad(final GameTestHelper helper) {
        final ServerRackBlockEntity first = rack(helper, FIRST);
        final ServerRackBlockEntity second = rack(helper, SECOND);
        first.getServers().setStackInSlot(0, usedServer("original"));
        first.insertDrive(0, usedDrive());
        final UUID[] original = new UUID[1];
        helper.runAfterDelay(SETTLED, () -> {
            original[0] = ServerItem.nodeUuid(first.getServers().getStackInSlot(0));
            second.getServers().setStackInSlot(0, first.getServers().getStackInSlot(0).copy());
            second.insertDrive(0, first.getFrontSlots().getStackInSlot(0).copy());
        });
        helper.runAfterDelay(SETTLED * 2, () -> {
            final ItemStack kept = first.getServers().getStackInSlot(0);
            final ItemStack copy = second.getServers().getStackInSlot(0);
            helper.assertTrue(original[0].equals(ServerItem.nodeUuid(kept)), "the first keeps its id");
            helper.assertTrue(ServerItem.nodeUuid(copy) != null && !original[0].equals(ServerItem.nodeUuid(copy)),
                    "the copy has an id of its own");
            helper.assertFalse(id(kept).equals(id(copy)), "and a session of its own");
            helper.assertTrue(sessionName(copy).equals("original"), "which starts as the other's: "
                    + sessionName(copy));
            final ItemStack keptDrive = first.getFrontSlots().getStackInSlot(0);
            final ItemStack copiedDrive = second.getFrontSlots().getStackInSlot(0);
            helper.assertTrue(DriveVolumes.peek(copiedDrive).count(DIAMOND) == HELD, "its drive holds the same items");
            DriveVolumes.of(copiedDrive).take(DIAMOND, HELD);
            helper.assertTrue(DriveVolumes.peek(keptDrive).count(DIAMOND) == HELD,
                    "and what is taken from it stays in the other's");
            DriveVolumes.erase(copiedDrive);
            DiskFiles.clear(copiedDrive);
            helper.assertTrue(DriveVolumes.peek(keptDrive).count(DIAMOND) == HELD && DiskFiles.hasFiles(keptDrive),
                    "formatting the copy leaves the other whole");
            helper.succeed();
        });
    }

    /* Two copies of one drive in one server counted what the drive held twice, and gave it out twice. */
    @GameTest(template = ARENA)
    public static void copiedDrives_inOneServerNeverShareWhatTheyHold(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = rack(helper, FIRST);
        rack.getServers().setStackInSlot(0, usedServer("server"));
        final ItemStack drive = usedDrive();
        rack.insertDrive(0, drive.copy());
        rack.insertDrive(0, drive.copy());
        helper.runAfterDelay(SETTLED, () -> {
            final ItemStack one = rack.getFrontSlots().getStackInSlot(0);
            final ItemStack other = rack.getFrontSlots().getStackInSlot(1);
            helper.assertFalse(volume(one).equals(volume(other)), "each drive has a volume of its own");
            helper.assertTrue(rack.getServerStorage(0).count(DIAMOND) == HELD * 2, "each with what it was copied with");
            final long got = rack.getServerStorage(0).extract(DIAMOND, HELD * 2);
            helper.assertTrue(got == HELD * 2 && rack.getServerStorage(0).count(DIAMOND) == 0L,
                    "what is given out is gone from them: " + got);
            helper.succeed();
        });
    }

    @GameTest(template = ARENA)
    public static void movedServer_keepsItsIds(final GameTestHelper helper) {
        final ServerRackBlockEntity first = rack(helper, FIRST);
        final ServerRackBlockEntity second = rack(helper, SECOND);
        first.getServers().setStackInSlot(0, usedServer("moved"));
        final UUID[] was = new UUID[2];
        helper.runAfterDelay(SETTLED, () -> {
            final ItemStack server = first.getServers().getStackInSlot(0);
            was[0] = ServerItem.nodeUuid(server);
            was[1] = id(server);
            // As a pipe moves it: into the one before it is out of the other, in the same tick.
            second.getServers().setStackInSlot(0, server.copy());
            first.getServers().extractItem(0, 1, false);
        });
        helper.runAfterDelay(SETTLED * 2, () -> {
            final ItemStack moved = second.getServers().getStackInSlot(0);
            helper.assertTrue(was[0].equals(ServerItem.nodeUuid(moved)) && was[1].equals(id(moved)),
                    "the same server, in another rack");
            final IdentityLedger.Holder holder = IdentityLedger.get(helper.getLevel().getServer())
                    .holderOf(new Identity(MachineIdentities.NODE, was[0]));
            helper.assertTrue(holder != null && holder.block().pos().equals(helper.absolutePos(SECOND)),
                    "written down where it now is: " + holder);
            helper.succeed();
        });
    }

    /* The original stands in a chunk nothing has loaded: the book alone tells the copy apart. */
    @GameTest(template = ARENA)
    public static void copyOfASleepingServer_becomesItsOwn(final GameTestHelper helper) {
        final ItemStack server = usedServer("asleep");
        final UUID node = ServerItem.nodeUuid(server);
        final IdentityLedger ledger = IdentityLedger.get(helper.getLevel().getServer());
        final Identity identity = new Identity(MachineIdentities.NODE, node);
        final GlobalPos far = GlobalPos.of(helper.getLevel().dimension(),
                helper.absolutePos(FIRST).offset(FAR, 0, FAR));
        ledger.hold(identity, new IdentityLedger.Holder(far, 0));
        final ServerRackBlockEntity rack = rack(helper, FIRST);
        rack.getServers().setStackInSlot(0, server);
        helper.runAfterDelay(SETTLED, () -> {
            helper.assertFalse(node.equals(ServerItem.nodeUuid(rack.getServers().getStackInSlot(0))),
                    "the copy takes an id of its own");
            helper.assertTrue(ledger.holderOf(identity) != null && ledger.holderOf(identity).block().equals(far),
                    "and the one asleep keeps its");
            ledger.letGo(identity, far);
            helper.succeed();
        });
    }

    @GameTest(template = ARENA)
    public static void brokenRacksServer_keepsItsIdsInTheNext(final GameTestHelper helper) {
        final ServerRackBlockEntity first = rack(helper, FIRST);
        first.getServers().setStackInSlot(0, usedServer("broken"));
        final ItemStack[] out = new ItemStack[1];
        helper.runAfterDelay(SETTLED, () -> {
            out[0] = first.getServers().getStackInSlot(0).copy();
            helper.destroyBlock(FIRST);
            rack(helper, SECOND).getServers().setStackInSlot(0, out[0].copy());
        });
        helper.runAfterDelay(SETTLED * 2, () -> {
            final ItemStack now = ((ServerRackBlockEntity) helper.getBlockEntity(SECOND)).getServers()
                    .getStackInSlot(0);
            helper.assertTrue(ServerItem.nodeUuid(out[0]).equals(ServerItem.nodeUuid(now)), "the same server");
            helper.succeed();
        });
    }

    /* What a partition that is not open holds is kept with the disk's table, under ids of its own. */
    @GameTest(template = ARENA)
    public static void copiedDisk_separatesEveryPartition(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = rack(helper, FIRST);
        rack.getServers().setStackInSlot(0, usedServer("partitions"));
        final ItemStack disk = new ItemStack(ComputingModule.disk(StorageTier.NVME, DiskSize.TB_1));
        final DiskLayout empty = DiskLayout.empty(DiskPartitions.layout(disk).scheme(),
                DiskPartitions.layout(disk).diskMb());
        final long half = empty.reachMb() / 2;
        final DiskLayout two = empty.create(0L, half, FileSystemType.NTFS, PartitionRole.DATA).layout()
                .create(half, half, FileSystemType.NTFS, PartitionRole.DATA).layout();
        DiskPartitions.relayout(disk, two);
        DiskPartitions.open(disk, 1);
        final ItemStack closed = DiskPartitions.view(disk, 2);
        DriveVolumes.of(closed).add(DIAMOND, HELD);
        DiskPartitions.commit(disk, closed);
        rack.insertDrive(0, disk.copy());
        rack.insertDrive(0, disk.copy());
        helper.runAfterDelay(SETTLED, () -> {
            final ItemStack one = DiskPartitions.view(rack.getFrontSlots().getStackInSlot(0), 2);
            final ItemStack other = DiskPartitions.view(rack.getFrontSlots().getStackInSlot(1), 2);
            helper.assertFalse(volume(one).equals(volume(other)), "each closed partition has a volume of its own");
            helper.assertTrue(DriveVolumes.peek(one).count(DIAMOND) == HELD
                    && DriveVolumes.peek(other).count(DIAMOND) == HELD, "with what it held");
            helper.succeed();
        });
    }

    @GameTest(template = ARENA)
    public static void clonedComputer_takesANodeOfItsOwn(final GameTestHelper helper) {
        helper.setBlock(FIRST, ComputingModule.PERSONAL_COMPUTER.get());
        final PersonalComputerBlockEntity first = (PersonalComputerBlockEntity) helper.getBlockEntity(FIRST);
        final UUID node = first.nodeUuid().value();
        helper.runAfterDelay(SETTLED, () -> clone(helper, FIRST, SECOND));
        helper.runAfterDelay(SETTLED * 2, () -> {
            final PersonalComputerBlockEntity copy = (PersonalComputerBlockEntity) helper.getBlockEntity(SECOND);
            helper.assertTrue(node.equals(first.nodeUuid().value()), "the first keeps its node");
            helper.assertFalse(node.equals(copy.nodeUuid().value()), "the clone takes another");
            helper.succeed();
        });
    }

    /* Two bases with one network id ran as one network with no cable between them. */
    @GameTest(template = ARENA)
    public static void clonedMainframe_laysDownANetworkOfItsOwn(final GameTestHelper helper) {
        final MainframeBlockEntity first = place(helper, ComputingModule.MAINFRAME.get(), FIRST,
                MainframeBlockEntity.class);
        final UUID network = first.nativeNetworkUuid().value();
        final CompoundTag saved = first.saveWithFullMetadata(helper.getLevel().registryAccess());
        final MainframeBlockEntity copy = place(helper, ComputingModule.MAINFRAME.get(), SECOND,
                MainframeBlockEntity.class);
        helper.runAfterDelay(SETTLED, () -> load(helper, copy, saved));
        // A machine looks again now and then with nothing told, as after a load over what it was.
        helper.succeedWhen(() -> {
            helper.assertTrue(network.equals(first.nativeNetworkUuid().value()), "the first keeps its network");
            helper.assertFalse(network.equals(copy.nativeNetworkUuid().value()), "the clone lays down its own");
        });
    }

    @GameTest(template = ARENA)
    public static void ledger_comesBackFromItsFile(final GameTestHelper helper) {
        final IdentityLedger ledger = new IdentityLedger();
        final Identity identity = new Identity(MachineIdentities.NODE, UUID.randomUUID());
        final IdentityLedger.Holder holder = new IdentityLedger.Holder(
                GlobalPos.of(helper.getLevel().dimension(), new BlockPos(-5, 70, 9)), 1_003);
        ledger.hold(identity, holder);
        final CompoundTag file = ledger.save(new CompoundTag(), helper.getLevel().registryAccess());
        final IdentityLedger read = IdentityLedger.factory().deserializer()
                .apply(file, helper.getLevel().registryAccess());
        helper.assertTrue(read.size() == 1 && holder.equals(read.holderOf(identity)),
                "where it was: " + read.holderOf(identity));
        helper.succeed();
    }

    /* A server that has run: with a node, and a session that says {@code name}. */
    private static ItemStack usedServer(final String name) {
        final ItemStack server = ServerStacks.defaultServer();
        server.set(ComputingComponents.SERVER_NODE_UUID.get(), UUID.randomUUID());
        final CompoundTag session = new CompoundTag();
        session.putString(HOSTNAME, name);
        ServerConsoles.write(server, session);
        return server;
    }

    /* A drive with items and a file on it. */
    private static ItemStack usedDrive() {
        final ItemStack drive = new ItemStack(ComputingModule.disk(StorageTier.NVME, DiskSize.TB_1));
        DriveVolumes.of(drive).add(DIAMOND, HELD);
        DiskFilesystem.write(drive, "notes.txt", FileType.TXT, "kept", Long.MAX_VALUE, FilesystemKind.HIERARCHICAL);
        return drive;
    }

    private static UUID volume(final ItemStack drive) {
        return drive.get(ComputingComponents.DISK_VOLUME.get());
    }

    private static UUID id(final ItemStack server) {
        return server.get(ComputingComponents.SERVER_CONSOLE_ID.get());
    }

    private static String sessionName(final ItemStack server) {
        final CompoundTag session = ServerConsoles.of(server);
        return session == null ? "" : session.getString(HOSTNAME);
    }

    private static ServerRackBlockEntity rack(final GameTestHelper helper, final BlockPos at) {
        return place(helper, ComputingModule.SERVER_RACK.get(), at, ServerRackBlockEntity.class);
    }

    /* The block at {@code from} copied to {@code to} with its data, as /clone copies it. */
    private static void clone(final GameTestHelper helper, final BlockPos from, final BlockPos to) {
        final CompoundTag saved = helper.getBlockEntity(from).saveWithFullMetadata(helper.getLevel().registryAccess());
        helper.setBlock(to, helper.getBlockState(from));
        load(helper, helper.getBlockEntity(to), saved);
    }

    private static void load(final GameTestHelper helper, final BlockEntity copy, final CompoundTag saved) {
        copy.loadWithComponents(saved, helper.getLevel().registryAccess());
        copy.setChanged();
    }

    /* {@code block} facing north at {@code at}, raised whole as a player's placing raises it. */
    private static <T> T place(final GameTestHelper helper, final Block block, final BlockPos at, final Class<T> type) {
        final BlockState state = block.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.NORTH);
        helper.setBlock(at, state);
        block.setPlacedBy(helper.getLevel(), helper.absolutePos(at), state, null, ItemStack.EMPTY);
        if (!type.isInstance(helper.getBlockEntity(at))) {
            throw new IllegalStateException("no " + type.getSimpleName() + " at " + at);
        }
        return type.cast(helper.getBlockEntity(at));
    }
}
