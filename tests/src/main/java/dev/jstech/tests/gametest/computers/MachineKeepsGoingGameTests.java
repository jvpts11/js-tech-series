/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.blockentity.AbstractCabinetComputerBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.blockentity.WanGatewayBlockEntity;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.operation.IPersistentOperation;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.RamLedger;
import dev.jstech.computers.os.harbor.Harbor;
import dev.jstech.computers.os.install.InstallerFlow;
import dev.jstech.computers.os.install.Installers;
import dev.jstech.computers.os.virt.VirtualHosts;
import dev.jstech.computers.os.virt.ZoneDef;
import dev.jstech.computers.os.virt.Zones;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.quantum.CrackOperation;
import dev.jstech.computers.storage.LocalStore;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.teracoin.TeracoinState;
import dev.jstech.core.jstechseries.operation.OperationPriority;
import dev.jstech.core.text.Text;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.NetworkFixtures;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import java.util.SplittableRandom;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * What a machine goes on with when something round it is not as it should be: a gateway dialling with no network of its
 * own, an installer let loose on a disk of stored items, a name saved before hostnames were set apart, a search for a
 * wallet's key when its world is loaded again, and a system whose guests took the last of its memory.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class MachineKeepsGoingGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 10;
    private static final BlockPos AT = new BlockPos(3, 2, 2);
    private static final BlockPos GATEWAY = new BlockPos(4, 2, 1);
    /* The second disk's bay, beside the one the system is on. */
    private static final int SECOND = 1;
    private static final long STOCK = 500L;
    private static final StorageKey DIAMOND = StorageKey.of(Items.DIAMOND);
    private static final ResourceLocation FRAMES_10 = ResourceLocation.fromNamespaceAndPath("jsc", "frames_10");
    private static final ResourceLocation DEBIAN = ResourceLocation.fromNamespaceAndPath("jsc", "debian");
    private static final ResourceLocation SOLARIX = ResourceLocation.fromNamespaceAndPath("jsc", "solarix_10");
    private static final String GUEST = "web";
    private static final String HOSTNAME = "Hostname";
    /* Where a Mainframe's save keeps its Operations under way. */
    private static final String RUNNING = "ActiveOperations";
    /* How much of a search was done as it was saved. */
    private static final double DONE = 0.4;

    private MachineKeepsGoingGameTests() {
    }

    /** A gateway no Mainframe's cable reaches says that of what it dials, rather than look for who would answer it. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void interface_onAGatewayWithNoNetwork_saysSo(final GameTestHelper helper) {
        final WanGatewayBlockEntity gateway = NetworkFixtures.formRunningGateway(helper, GATEWAY, Direction.NORTH);
        gateway.getInventory().setStackInSlot(AbstractCabinetComputerBlockEntity.DISK_SLOTS_START,
                new ItemStack(ComputingModule.disk(StorageTier.HDD, DiskSize.GB_500)));
        gateway.getInventory().setStackInSlot(AbstractCabinetComputerBlockEntity.GPU_SLOTS_START,
                new ItemStack(ComputingModule.ICI_CARD.get()));
        helper.assertTrue(gateway.installOs(TestWorldBuilder.NETWORK_OS), "the gateway takes its system");
        gateway.console().install(Programs.BORDERLINK.toString());
        gateway.setIciTarget(1, "somewhere.com");
        helper.succeedWhen(() -> {
            final List<String> said = gateway.links().iciLines(1).stream().map(Text::english).toList();
            helper.assertTrue(gateway.networkUuid() == null && said.stream()
                    .anyMatch(line -> line.contains("on no network")), "its port says why it is not linked: " + said);
        });
    }

    /** An installer left to choose on a disk that holds stored items, and nothing else, does not take it whole. */
    @GameTest(template = ARENA)
    public static void installer_onADiskOfStoredItems_leavesThemThere(final GameTestHelper helper) {
        final PersonalComputerBlockEntity computer = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(AT, FRAMES_10);
        computer.getHardware().setStackInSlot(PersonalComputerBlockEntity.DISK_SLOTS_START + SECOND,
                new ItemStack(ComputingModule.disk(StorageTier.SSD, DiskSize.GB_500)));
        helper.assertValueEqual(new LocalStore(List.of(computer.diskInSlot(SECOND)), () -> { })
                .insert(DIAMOND, STOCK), STOCK, "the diamonds the second disk takes");
        final InstallerFlow flow = Installers.beginning(computer, helper.getLevel(), OsRegistry.getOs(FRAMES_10),
                10.0);
        flow.select(SECOND);
        helper.assertTrue(flow.target() != null && !flow.target().holdsNothing(), "it lists the disk as holding some");
        helper.assertFalse(flow.plan().wholeDisk(), "and does not mean to erase it");
        Installers.prepareDisk(computer, flow);
        helper.assertValueEqual(new LocalStore(List.of(computer.diskInSlot(SECOND)), () -> { }).view()
                .getOrDefault(DIAMOND, 0L), STOCK, "the diamonds on it once the copy starts");
        helper.succeed();
    }

    /**
     * A system saved while a computer's name was its hostname is found by it still; one of today's, saved with none,
     * keeps the automatic one.
     */
    @GameTest(template = ARENA)
    public static void systemSavedWithItsNameAlone_keepsItAsItsHostname(final GameTestHelper helper) {
        final PersonalComputerBlockEntity computer = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(AT, FRAMES_10);
        computer.setCustomName("Steel Mill");
        final ComputerConsoleState system = computer.console();
        final CompoundTag today = new CompoundTag();
        system.save(today);
        system.load(today);
        helper.assertTrue(system.chosenHostname().isEmpty(), "saved today it has none; got " + system.chosenHostname());

        final CompoundTag before = today.copy();
        before.remove(HOSTNAME);
        system.load(before);
        helper.assertValueEqual(system.chosenHostname(), "steel-mill", "the hostname read from the name");
        helper.assertValueEqual(computer.hostname(), "steel-mill", "the name its network finds it by");
        helper.succeed();
    }

    /** A search for a wallet's key saved with its Mainframe goes on from where it was, and is saved again with it. */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void crack_savedWithTheWorld_goesOnFromWhereItWas(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = TestWorldBuilder.forGameTest(helper).placeRunningMainframe(AT);
        final HolderLookup.Provider registries = helper.getLevel().registryAccess();
        final UUID id = UUID.randomUUID();
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(mainframe.networkUuid() != null, "it runs its network"))
                .thenExecuteAfter(SETTLE, () -> {
                    final CrackOperation search = CrackOperation.restore(asSaved(helper, id), helper.getLevel(),
                            mainframe.networkUuid());
                    helper.assertTrue(search != null, "what a save says of a search is read");
                    final ListTag running = new ListTag();
                    running.add(search.saveState(registries));
                    final CompoundTag saved = mainframe.saveWithoutMetadata(registries);
                    saved.put(RUNNING, running);
                    mainframe.loadWithComponents(saved, registries);
                })
                .thenWaitUntil(() -> helper.assertTrue(mainframe.findOperation(id) instanceof CrackOperation,
                        "the search is under way again; under way " + mainframe.activeOperationRecords()))
                .thenExecute(() -> {
                    helper.assertTrue(mainframe.findOperation(id) instanceof CrackOperation search
                            && search.progress() == DONE, "with what was done of it done");
                    final ListTag again = mainframe.saveWithoutMetadata(registries).getList(RUNNING,
                            Tag.TAG_COMPOUND);
                    helper.assertTrue(again.size() == 1 && again.getCompound(0).getUUID(IPersistentOperation.ID_KEY)
                            .equals(id), "and the next save has it too; it has " + again);
                })
                .thenSucceed();
    }

    /**
     * A kernel out of memory ends the guest that holds the most of it, a container of a Debian and a zone of a
     * Solarix, which gives its memory back, and its own system stays up.
     */
    @GameTest(template = ARENA)
    public static void outOfMemory_endsAGuestAndNotTheSystem(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final PersonalComputerBlockEntity debian = world.placeRunningPersonalComputer(AT, DEBIAN);
        final PersonalComputerBlockEntity solarix = world.placeRunningPersonalComputer(AT.south(3), SOLARIX);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(Harbor.run(debian, GUEST, "webshop", 0, "", 0L).ok(), "a container runs");
                    askForMoreThanIsFree(helper, debian);
                    helper.assertFalse(Harbor.find(Harbor.containers(debian), GUEST).running(),
                            "the container is stopped");

                    for (final Zones.Verb verb : List.of(Zones.Verb.CREATE, Zones.Verb.INSTALL, Zones.Verb.BOOT)) {
                        final VirtualHosts.Result done = Zones.act(solarix, verb, GUEST, 0, -1);
                        helper.assertTrue(done.ok(), verb + ": " + done.message().english());
                    }
                    askForMoreThanIsFree(helper, solarix);
                    helper.assertTrue(Zones.find(Zones.of(solarix), GUEST).state() != ZoneDef.State.RUNNING,
                            "the zone is halted");
                })
                .thenSucceed();
    }

    /* A search for a new wallet's key as a save says it, asked for by a computer that is nowhere in sight now. */
    private static CompoundTag asSaved(final GameTestHelper helper, final UUID id) {
        final CompoundTag tag = new CompoundTag();
        tag.putString(IPersistentOperation.KIND_KEY, CrackOperation.KIND);
        tag.putUUID(IPersistentOperation.ID_KEY, id);
        tag.putString("Address", TeracoinState.of(helper.getLevel().getServer()).chain()
                .createWallet(new SplittableRandom()).address());
        tag.putString("Label", "test");
        tag.putDouble("Done", DONE);
        tag.putByte("Priority", (byte) OperationPriority.DEFAULT.id());
        tag.putUUID("Asker", UUID.randomUUID());
        return tag;
    }

    /* Has a program ask {@code computer} for a megabyte more than is left, which its kernel makes room for. */
    private static void askForMoreThanIsFree(final GameTestHelper helper, final PersonalComputerBlockEntity computer) {
        final RamLedger before = computer.ramLedger();
        final int needMb = before.promisableMb() - before.usedMb() + 1;
        helper.assertTrue(computer.memoryShort("test", needMb), "the kernel says there is room now");
        final RamLedger after = computer.ramLedger();
        helper.assertTrue(after.promisableMb() - after.usedMb() >= needMb, "and there is; free "
                + (after.promisableMb() - after.usedMb()) + " MB of the " + needMb + " asked for");
        helper.assertTrue(computer.isRunning() && computer.crashPage() == null, "its system is up");
    }
}
