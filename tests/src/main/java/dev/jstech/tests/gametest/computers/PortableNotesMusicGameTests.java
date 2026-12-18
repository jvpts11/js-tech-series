/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import com.mojang.authlib.GameProfile;
import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.CoolingItems;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.PortableItems;
import dev.jstech.computers.QuinceItems;
import dev.jstech.computers.block.AccessPointBlock;
import dev.jstech.computers.blockentity.ComputerHardwareLayout;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.portable.PortableActionPayload;
import dev.jstech.computers.operation.payload.portable.PortableActionPayload.Action;
import dev.jstech.computers.audio.MusicImports;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.fs.FsPaths;
import dev.jstech.computers.os.fs.SystemLayout;
import dev.jstech.computers.portable.Continuity;
import dev.jstech.computers.portable.MobileApp;
import dev.jstech.computers.portable.MobileFamily;
import dev.jstech.computers.portable.PortableDevices;
import dev.jstech.computers.portable.PortableItem;
import dev.jstech.computers.portable.PortableModel;
import dev.jstech.computers.portable.PortableMusic;
import dev.jstech.computers.portable.PortableNotebook;
import dev.jstech.computers.portable.PortableState;
import dev.jstech.computers.portable.PortableTexts;
import dev.jstech.computers.portable.Portables;
import dev.jstech.computers.wireless.AccessPointMount;
import dev.jstech.core.audio.media.MediaId;
import dev.jstech.core.audio.media.MediaInfo;
import dev.jstech.core.audio.media.MediaSessions;
import dev.jstech.core.audio.media.MediaStore;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestMedia;
import dev.jstech.tests.testkit.computers.EraParts;
import dev.jstech.tests.testkit.computers.TestWifi;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.io.IOException;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.items.ItemStackHandler;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The notes app and the music player of every portable (computers/docs/design/wireless.md): a note kept on the device,
 * copied to its clipboard and shared to a computer as a text file; songs copied onto it from a computer's music folder
 * and let go again; both on every family, the music player by each family's own name.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class PortableNotesMusicGameTests {

    private static final String ARENA = "empty";
    private static final BlockPos MAINFRAME = new BlockPos(1, 2, 2);
    private static final BlockPos ACCESS_POINT = new BlockPos(5, 2, 2);
    private static final BlockPos COMPUTER = new BlockPos(4, 2, 3);
    private static final BlockPos NEAR = new BlockPos(5, 2, 6);
    private static final BlockPos QUINCE = new BlockPos(7, 2, 6);

    private PortableNotesMusicGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 800)
    public static void notes_keepANoteCopyItAndShareItAsText(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = network(helper);
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(COMPUTER);
        final ServerPlayer player = player(helper);
        final ItemStack phone = hold(player, PortableItems.QPHONE.get());
        final UUID id = Portables.id(phone);
        final PortableDevices devices = PortableDevices.get(helper.getLevel().getServer());
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(mainframe.networkUuid() != null && pc.networkUuid() != null,
                        "the network and the computer are up"))
                .thenExecuteFor(Portables.LOOK_EVERY * 2, () -> tick(player, phone))
                .thenExecute(() -> {
                    act(helper, player, PortableActionPayload.texted(id, Action.NOTE_SAVE, "Quarry report",
                            "Cobblestone 512, Redstone 256", -1L));
                    final PortableState state = devices.find(id);
                    helper.assertValueEqual(state.notebook().notes().size(), 1, "the note is kept on the device");
                    final PortableNotebook.Note note = state.notebook().notes().getFirst();
                    helper.assertTrue(state.notebook().open() != null && state.notebook().open().number()
                            == note.number(), "and is the one open, which Continuity hands over");
                    act(helper, player, PortableActionPayload.texted(id, Action.COPY, "", "Redstone 256", 0L));
                    helper.assertValueEqual(state.notebook().clipboard(), "Redstone 256",
                            "a line copied is on the device's clipboard");
                    act(helper, player, PortableActionPayload.numbered(id, Action.NOTE_SHARE,
                            pc.nodeUuid().asString(), note.number()));
                    final OsDef os = pc.installedOs();
                    final String dir = SystemLayout.documentsDirFor(os, os == null ? null : OsRegistry.kernelOf(os));
                    helper.assertTrue(DiskFilesystem.read(pc.systemDisk(), FsPaths.join(dir, "Quarry report.txt"))
                            .map(text -> text.contains("Redstone 256")).orElse(false),
                            "shared, the note is a text file in the computer's documents");
                    act(helper, player, PortableActionPayload.numbered(id, Action.NOTE_DELETE, "", note.number()));
                    helper.assertTrue(state.notebook().notes().isEmpty() && state.notebook().open() == null,
                            "deleted, it is gone and no longer open");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 800)
    public static void music_copiesTheSongsOfAComputersMusicFolder(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = network(helper);
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(COMPUTER);
        final ServerPlayer player = player(helper);
        final ItemStack phone = hold(player, PortableItems.QPHONE.get());
        final UUID id = Portables.id(phone);
        final PortableDevices devices = PortableDevices.get(helper.getLevel().getServer());
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(mainframe.networkUuid() != null && pc.networkUuid() != null,
                        "the network and the computer are up"))
                .thenExecuteFor(Portables.LOOK_EVERY * 2, () -> tick(player, phone))
                .thenExecute(() -> {
                    keepSong(helper, pc, "Night Mobs.wav");
                    act(helper, player, PortableActionPayload.numbered(id, Action.MUSIC_FETCH,
                            pc.nodeUuid().asString(), 0L));
                    final PortableState state = devices.find(id);
                    helper.assertValueEqual(state.songs().songs().size(), 1, "the computer's song is on the phone");
                    helper.assertTrue(state.used() > 0L, "and takes room by its bytes");
                    act(helper, player, PortableActionPayload.numbered(id, Action.MUSIC_FETCH,
                            pc.nodeUuid().asString(), 0L));
                    helper.assertValueEqual(state.songs().songs().size(), 1, "copied again, it is not doubled");
                    act(helper, player, PortableActionPayload.numbered(id, Action.MUSIC_DELETE, "", 0L));
                    helper.assertTrue(state.songs().songs().isEmpty(), "deleted, it is gone");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 800)
    public static void music_stopsOnceThePhoneIsPutDown(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = network(helper);
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(COMPUTER);
        final ServerPlayer player = player(helper);
        final ItemStack phone = hold(player, PortableItems.QPHONE.get());
        final UUID id = Portables.id(phone);
        final String key = PortableMusic.keyOf(id);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(mainframe.networkUuid() != null && pc.networkUuid() != null,
                        "the network and the computer are up"))
                .thenExecuteFor(Portables.LOOK_EVERY * 2, () -> tick(player, phone))
                .thenExecute(() -> {
                    keepSong(helper, pc, "Night Mobs.wav");
                    act(helper, player, PortableActionPayload.numbered(id, Action.MUSIC_FETCH,
                            pc.nodeUuid().asString(), 0L));
                    act(helper, player, PortableActionPayload.numbered(id, Action.MUSIC_PLAY, "", 0L));
                    helper.assertTrue(MediaSessions.has(helper.getLevel(), key), "the phone plays the song");
                })
                .thenExecuteFor(20, () -> tick(player, phone))
                .thenExecute(() -> helper.assertTrue(MediaSessions.has(helper.getLevel(), key),
                        "carried, it goes on playing"))
                .thenWaitUntil(() -> helper.assertFalse(MediaSessions.has(helper.getLevel(), key),
                        "put down, it falls silent in a moment"))
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 800)
    public static void continuity_handsTheOpenNoteAndTheSongToAQuinceComputer(final GameTestHelper helper) {
        final MainframeBlockEntity mainframe = network(helper);
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(COMPUTER);
        final PersonalComputerBlockEntity quince = quince(helper);
        final ServerPlayer player = player(helper);
        final ItemStack phone = hold(player, PortableItems.QPHONE.get());
        final UUID id = Portables.id(phone);
        final PortableDevices devices = PortableDevices.get(helper.getLevel().getServer());
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(mainframe.networkUuid() != null && pc.networkUuid() != null,
                        "the network and the computer are up"))
                .thenExecuteFor(Portables.LOOK_EVERY * 2, () -> tick(player, phone))
                .thenExecute(() -> {
                    keepSong(helper, pc, "Night Mobs.wav");
                    act(helper, player, PortableActionPayload.numbered(id, Action.MUSIC_FETCH,
                            pc.nodeUuid().asString(), 0L));
                    act(helper, player, PortableActionPayload.numbered(id, Action.MUSIC_PLAY, "", 0L));
                    act(helper, player, PortableActionPayload.texted(id, Action.NOTE_SAVE, "Shopping",
                            "Glass, redstone", -1L));
                    helper.assertTrue(devices.find(id).notebook().open() != null, "the phone has a note open");
                    Continuity.sat(player, helper.getLevel(), IHostAddress.of(quince.getBlockPos()), quince);
                    helper.assertFalse(MediaSessions.has(helper.getLevel(), PortableMusic.keyOf(id)),
                            "the phone stops its song");
                    helper.assertTrue(quince.console().soundfoundry().songs().stream()
                                    .anyMatch(song -> song.endsWith("Night Mobs.wav")),
                            "and the Quince computer has it on its list; got "
                                    + quince.console().soundfoundry().songs());
                    helper.assertTrue(MediaSessions.has(helper.getLevel(), quince.musicPlayer().key()),
                            "playing it on from there");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void notesAndMusic_comeWithEveryFamily(final GameTestHelper helper) {
        for (final PortableModel model : PortableModel.values()) {
            helper.assertTrue(MobileApp.factory(model).contains(MobileApp.NOTES)
                    && MobileApp.factory(model).contains(MobileApp.MUSIC),
                    model.serializedName() + " comes with the notes app and the music player");
        }
        helper.assertTrue(MobileApp.MUSIC.word(MobileFamily.QOS) == PortableTexts.MUSIC_QOS
                && MobileApp.MUSIC.word(MobileFamily.DROIDIX) == PortableTexts.MUSIC_DROIDIX
                && MobileApp.MUSIC.word(MobileFamily.FRAMES_POCKET) == PortableTexts.MUSIC_FRAMES_POCKET,
                "the music player goes by each family's own name");
        helper.succeed();
    }

    /* A running Mainframe with a router, an Ethernet line and an access point the phone joins. */
    private static MainframeBlockEntity network(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final MainframeBlockEntity mainframe = world.placeRunningMainframe(MAINFRAME);
        world.setBlock(new BlockPos(2, 2, 2), ComputingModule.HBW_CABLE);
        world.setBlock(new BlockPos(3, 2, 2), ComputingModule.PERSONAL_ROUTER.get());
        world.setBlock(new BlockPos(4, 2, 2), ComputingModule.ETHERNET_CABLE);
        helper.setBlock(ACCESS_POINT, ComputingModule.TRANSITION_ACCESS_POINT.get().defaultBlockState()
                .setValue(HorizontalDirectionalBlock.FACING, Direction.EAST)
                .setValue(AccessPointBlock.MOUNT, AccessPointMount.DESK));
        return mainframe;
    }

    /* A qRusset of the Transition built whole beside the network, Quince OS X on its disk, switched on. */
    private static PersonalComputerBlockEntity quince(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        world.setBlock(QUINCE, ComputingModule.QRUSSET_WHITE.get());
        final PersonalComputerBlockEntity machine = world.blockEntity(QUINCE, PersonalComputerBlockEntity.class);
        final Item board = QuinceItems.BOARD_QRUSSET_WHITE.get();
        final ItemStackHandler hardware = machine.getHardware();
        final ComputerHardwareLayout map = machine.hardwareLayout();
        hardware.setStackInSlot(map.motherboardSlot(), new ItemStack(board));
        hardware.setStackInSlot(map.psuSlot(), new ItemStack(EraParts.psuFor(HardwareEra.TRANSITION)));
        hardware.setStackInSlot(map.cpuSlot(0), new ItemStack(EraParts.cpuFor(board)));
        hardware.setStackInSlot(map.ramSlot(0), new ItemStack(EraParts.ramFor(board)));
        hardware.setStackInSlot(map.coolerStart(), new ItemStack(CoolingItems.TRANSITION_STOCK_COOLER.get()));
        hardware.setStackInSlot(map.diskStart(), new ItemStack(ComputingModule.disk(StorageTier.SSD, DiskSize.GB_500)));
        helper.assertTrue(machine.installOs(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "quince_os_x")),
                "Quince OS X installs on the qRusset");
        machine.togglePower();
        return machine;
    }

    /* A short song kept in {@code pc}'s music folder as {@code name}. */
    private static void keepSong(final GameTestHelper helper, final PersonalComputerBlockEntity pc,
                                 final String name) {
        final MediaId song = put(TestMedia.wav(1_500, name + " " + helper.absolutePos(COMPUTER)));
        helper.assertTrue(MusicImports.keep(helper.getLevel(), pc, "", false, name, song, info(song)).accepted(),
                "the computer keeps a song in its music folder");
    }

    private static ServerPlayer player(final GameTestHelper helper) {
        final ServerPlayer player = FakePlayerFactory.get(helper.getLevel(),
                new GameProfile(UUID.randomUUID(), "notes-test"));
        player.getInventory().clearContent();
        player.setPos(Vec3.atCenterOf(helper.absolutePos(NEAR)));
        return player;
    }

    private static ItemStack hold(final ServerPlayer player, final PortableItem item) {
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(item));
        final ItemStack held = player.getItemInHand(InteractionHand.MAIN_HAND);
        tick(player, held);
        return held;
    }

    private static void tick(final ServerPlayer player, final ItemStack stack) {
        TestWifi.pickInReach(player, stack);
        stack.getItem().inventoryTick(stack, player.level(), player, 0, true);
    }

    private static void act(final GameTestHelper helper, final ServerPlayer player,
                            final PortableActionPayload action) {
        Portables.act(action, player, helper.getLevel());
    }

    private static MediaId put(final byte[] wav) {
        try {
            return MediaStore.current().orElseThrow().put(wav, "wav");
        } catch (final IOException unexpected) {
            throw new IllegalStateException("the media store could not keep the WAV", unexpected);
        }
    }

    private static MediaInfo info(final MediaId media) {
        try {
            return MediaStore.current().orElseThrow().info(media);
        } catch (final IOException unexpected) {
            throw new IllegalStateException("the media store could not read " + media, unexpected);
        }
    }
}
