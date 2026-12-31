/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.ExaBoards;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.PortableItems;
import dev.jstech.computers.audio.MusicImports;
import dev.jstech.computers.blockentity.ComputerHardwareLayout;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.gui.DroidixStyle;
import dev.jstech.computers.hardware.GpuSpec;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.desktop.DeskGlancePayload;
import dev.jstech.computers.operation.payload.desktop.DeskGlances;
import dev.jstech.computers.operation.payload.desktop.GreeterPayload;
import dev.jstech.computers.operation.payload.desktop.YourPhonePayload;
import dev.jstech.computers.operation.payload.desktop.YourPhones;
import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.GreeterSessions;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.os.fs.FsPaths;
import dev.jstech.computers.os.fs.SystemLayout;
import dev.jstech.computers.portable.MobileFamily;
import dev.jstech.computers.portable.PortableHandover;
import dev.jstech.computers.portable.PortableMirrors;
import dev.jstech.computers.portable.PortableState;
import dev.jstech.computers.portable.Portables;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.CliCommands;
import dev.jstech.core.audio.media.MediaId;
import dev.jstech.core.audio.media.MediaStore;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestMedia;
import dev.jstech.tests.testkit.computers.EraParts;
import dev.jstech.tests.testkit.computers.TestPhones;
import java.io.IOException;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * Droidix on a computer (computers/docs/design/operating-systems.md): the look of its desk kept with the machine, who
 * comes asked at every start, what its widgets tell of the network, and Your phone, which has the phone carried used
 * from the computer and hands it the computer's files.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class DroidixGameTests {

    private static final String ARENA = "empty";
    private static final String NOTE = "64 rails, 6 powered";
    private static final String DIARY = """
            using System.*;
            using Phone.*;
            namespace Diary;
            class MainPage : Page {
                public override void Build(Screen s) { s.Title("Diary"); }
            }
            """;

    private DroidixGameTests() {
    }

    @GameTest(template = ARENA)
    public static void droidixStyle_isKeptWithTheMachine(final GameTestHelper helper) {
        final PersonalComputerBlockEntity machine = machine(helper, TestPhones.COMPUTER);
        final DroidixStyle chosen = DroidixStyle.DEFAULT.withTheme(DroidixStyle.Theme.LIGHT)
                .withLight(DroidixStyle.Light.EMBER);
        final ServerCliComputer cli = new ServerCliComputer(machine, helper.getLevel());
        CliCommands.shellFor(cli, 52).run("config droidixstyle '" + chosen.encoded() + "'", cli);
        helper.assertValueEqual(machine.console().desktop().droidixStyle(), chosen, "the setting takes the style");
        final CompoundTag saved = machine.saveWithoutMetadata(helper.getLevel().registryAccess());
        machine.console().desktop().setDroidixStyle(DroidixStyle.DEFAULT);
        machine.loadWithComponents(saved, helper.getLevel().registryAccess());
        helper.assertValueEqual(machine.console().desktop().droidixStyle(), chosen, "and it comes back from a save");
        helper.succeed();
    }

    /** With one desktop alone, where any other system would open it, Droidix still asks who comes. */
    @GameTest(template = ARENA)
    public static void greeter_isDueAtEveryStart(final GameTestHelper helper) {
        final PersonalComputerBlockEntity machine = machine(helper, TestPhones.COMPUTER);
        machine.togglePower();
        final GreeterPayload due = GreeterPayload.dueAt(machine, IHostAddress.of(machine.getBlockPos()), "a computer");
        helper.assertTrue(due != null && due.greeter().equals(GreeterSessions.Greeter.DROIDIX.serializedName()),
                "Droidix asks who comes; got " + due);
        helper.succeed();
    }

    @GameTest(template = ARENA, timeoutTicks = 800)
    public static void glance_countsTheMachinesOfTheNetwork(final GameTestHelper helper) {
        final TestPhones.Base base = TestPhones.network(helper);
        final PersonalComputerBlockEntity machine = machine(helper, TestPhones.COMPUTER);
        machine.togglePower();
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(machine.networkUuid() != null && base.rack().networkUuid()
                        != null && base.rack().unitHost(0).isRunning(), "the network is up"))
                .thenWaitUntil(() -> {
                    final DeskGlancePayload glance = DeskGlances.of(helper.getLevel(),
                            IHostAddress.of(machine.getBlockPos()), machine.networkUuid());
                    helper.assertTrue(glance.network().total() >= 3, "the Mainframe, the server and the computer are "
                            + "counted; got " + glance.network());
                    helper.assertValueEqual(glance.network().up(), glance.network().total(), "and every one is up");
                    helper.assertTrue(glance.craft().isEmpty(), "nothing crafts");
                })
                .thenExecute(() -> helper.assertValueEqual(DeskGlances.of(helper.getLevel(),
                        IHostAddress.of(machine.getBlockPos()), null).network(), DeskGlancePayload.Network.NONE,
                        "a machine on no network is told of none"))
                .thenSucceed();
    }

    /** In no hand, the phone does what its player does on it only while a computer shows it. */
    @GameTest(template = ARENA)
    public static void phone_isUsedFromTheComputerWhileItShowsIt(final GameTestHelper helper) {
        final ServerPlayer player = TestPhones.player(helper, "Mirror");
        final ItemStack phone = TestPhones.carry(player, PortableItems.SUNSUNG_NEBULA_S10.get());
        final UUID id = Portables.id(phone);
        helper.assertTrue(Portables.held(player, id).isEmpty(), "in no hand, nobody uses it");
        PortableMirrors.use(player, id);
        helper.assertTrue(Portables.held(player, id) == phone, "on the computer's screen, it is used where it is");
        PortableMirrors.leave(player);
        helper.assertTrue(Portables.held(player, id).isEmpty(), "and no more once its window is closed");
        final List<YourPhonePayload.Phone> told = YourPhones.of(player, helper.getLevel());
        helper.assertTrue(told.size() == 1 && told.getFirst().device().equals(id), "Your phone is told of it: " + told);
        TestPhones.carry(player, PortableItems.QPHONE_X.get());
        helper.assertTrue(YourPhones.of(player, helper.getLevel()).isEmpty(), "and of no phone of another family");
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void handover_takesEachFileToWhereThePhoneKeepsIt(final GameTestHelper helper) {
        final PersonalComputerBlockEntity machine = machine(helper, TestPhones.COMPUTER);
        final ServerPlayer player = TestPhones.player(helper, "Handover");
        final ItemStack phone = TestPhones.carry(player, PortableItems.SUNSUNG_NEBULA_S10.get());
        final PortableState state = TestPhones.state(player, phone);
        final OsDef os = machine.installedOs();
        final String desk = SystemLayout.desktopDirFor(os, OsRegistry.kernelOf(os));
        write(machine, FsPaths.join(desk, "rails.txt"), FileType.TXT, NOTE);
        write(machine, FsPaths.join(desk, "diary.apk"), FileType.APK, TestPhones.app(MobileFamily.DROIDIX, "Diary",
                "", DIARY).write());
        write(machine, FsPaths.join(desk, "network.cfg"), FileType.CFG, "name = main");
        final String song = song(helper, machine);
        give(helper, player, machine, phone, state, FsPaths.join(desk, "rails.txt"));
        helper.assertTrue(state.notebook().notes().stream().anyMatch(note -> note.text().equals(NOTE)),
                "a text is a note of the phone's");
        give(helper, player, machine, phone, state, FsPaths.join(desk, "diary.apk"));
        helper.assertTrue(state.own().downloads().containsKey("diary.apk"), "an app's package is among its files");
        give(helper, player, machine, phone, state, song);
        give(helper, player, machine, phone, state, song);
        helper.assertValueEqual(state.songs().songs().size(), 1, "a song is in its music, and once");
        final int notes = state.notebook().notes().size();
        give(helper, player, machine, phone, state, FsPaths.join(desk, "network.cfg"));
        helper.assertValueEqual(state.notebook().notes().size(), notes, "and what it opens nothing of stays out");
        helper.succeed();
    }

    private static void give(final GameTestHelper helper, final ServerPlayer player,
                             final PersonalComputerBlockEntity machine, final ItemStack phone,
                             final PortableState state, final String path) {
        PortableHandover.give(player, helper.getLevel(), machine, Portables.id(phone), state, path);
    }

    private static void write(final PersonalComputerBlockEntity machine, final String path, final FileType type,
                              final String text) {
        DiskFilesystem.write(machine.systemDisk(), path, type, text, Long.MAX_VALUE, FilesystemKind.HIERARCHICAL);
    }

    /* A song in the machine's music folder, as the player's own import leaves it; its path. */
    private static String song(final GameTestHelper helper, final PersonalComputerBlockEntity machine) {
        try {
            final MediaStore store = MediaStore.current().orElseThrow();
            final MediaId song = store.put(TestMedia.tone(4_000, "handover"), "wav");
            MusicImports.keep(helper.getLevel(), IHostAddress.of(machine.getBlockPos()), "", false, "Night.wav", song,
                    store.info(song));
        } catch (final IOException unexpected) {
            throw new IllegalStateException(unexpected);
        }
        final OsDef os = machine.installedOs();
        return FsPaths.join(SystemLayout.musicDirFor(os, OsRegistry.kernelOf(os)), "Night.wav");
    }

    /* A computer of the Exa with Droidix, still off. */
    private static PersonalComputerBlockEntity machine(final GameTestHelper helper, final BlockPos at) {
        // Its back to the line it is on, north of it.
        helper.setBlock(at, ComputingModule.EXA_PERSONAL_COMPUTER.get().defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.SOUTH));
        final PersonalComputerBlockEntity machine = helper.getBlockEntity(at);
        final Item board = ExaBoards.MOTHERBOARD_ATX_EXA_1954.get();
        final ItemStackHandler hardware = machine.getHardware();
        final ComputerHardwareLayout map = machine.hardwareLayout();
        hardware.setStackInSlot(map.motherboardSlot(), new ItemStack(board));
        hardware.setStackInSlot(map.cpuSlot(0), new ItemStack(EraParts.cpuFor(board)));
        hardware.setStackInSlot(map.ramSlot(0), new ItemStack(EraParts.ramFor(board)));
        hardware.setStackInSlot(map.psuSlot(), new ItemStack(EraParts.psuFor(HardwareEra.EXA)));
        hardware.setStackInSlot(map.diskStart(), new ItemStack(EraParts.diskFor(HardwareEra.EXA)));
        hardware.setStackInSlot(map.pcieStart(), new ItemStack(EraParts.cardFor(board, GpuSpec.class)));
        hardware.setStackInSlot(map.coolerStart(), new ItemStack(EraParts.coolerFor(HardwareEra.ADVANCED)));
        helper.assertTrue(machine.installOs(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "droidix")),
                "Droidix goes on a computer of the Exa");
        machine.setSystemWelcome(machine.systemWelcome().met());
        return machine;
    }
}
