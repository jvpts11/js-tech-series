/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.PortableItems;
import dev.jstech.computers.audio.MusicImports;
import dev.jstech.computers.audio.SoundfoundryServers;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.blockentity.ServerServices;
import dev.jstech.computers.messenger.MessengerLog;
import dev.jstech.computers.operation.payload.MessengerAct;
import dev.jstech.computers.operation.payload.portable.PortableActionPayload.Action;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.fs.FsPaths;
import dev.jstech.computers.os.fs.RecordingFile;
import dev.jstech.computers.os.fs.SystemLayout;
import dev.jstech.computers.portable.MobileApp;
import dev.jstech.computers.portable.PortableAlert;
import dev.jstech.computers.portable.PortableCamera;
import dev.jstech.computers.portable.PortableDevices;
import dev.jstech.computers.portable.PortableMessenger;
import dev.jstech.computers.portable.PortablePicture;
import dev.jstech.computers.portable.PortableSoundfoundry;
import dev.jstech.computers.portable.PortableState;
import dev.jstech.computers.portable.PortableTuner;
import dev.jstech.computers.portable.Portables;
import dev.jstech.computers.portable.TunerAction;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.program.SongRefs;
import dev.jstech.core.audio.media.MediaId;
import dev.jstech.core.audio.media.MediaInfo;
import dev.jstech.core.audio.media.MediaStore;
import dev.jstech.core.video.VideoEncoder;
import dev.jstech.core.video.VideoFrame;
import dev.jstech.core.video.VideoIndex;
import dev.jstech.core.video.VideoShape;
import dev.jstech.core.video.VideoWriter;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestMedia;
import dev.jstech.tests.testkit.computers.TestPhones;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.List;
import java.util.UUID;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * What a portable films, plays and is told (computers/docs/design/wireless.md): videos kept, cut, liked and sent to a
 * computer as an MP4, only by the devices that film; the network's Soundfoundry Server streamed to it while it is in
 * reach, and songs kept on it; and the messages said while its owner is not reading.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class PortableMediaGameTests {

    private static final String ARENA = "empty";
    private static final VideoShape SMALL = new VideoShape(64, 36, 20);
    private static final int PICTURES = 40;
    private static final int APART = 50;
    /* A picture of a single dot, as a PNG. */
    private static final String DOT = "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAYAAAAfFcSJAAAADUlEQVR42mNk+M9QDwADhgGAWjR9"
            + "awAAAABJRU5ErkJggg==";

    private PortableMediaGameTests() {
    }

    /** A video joins the gallery with its length and small copy, is liked, cut into a new one, and sent as an MP4. */
    @GameTest(template = ARENA, timeoutTicks = 1200)
    public static void gallery_keepsCutsAndSendsAVideo(final GameTestHelper helper) {
        TestPhones.network(helper);
        final PersonalComputerBlockEntity pc = TestWorldBuilder.forGameTest(helper)
                .placeRunningPersonalComputer(TestPhones.COMPUTER);
        final ServerPlayer player = TestPhones.player(helper, "video-test");
        final ItemStack phone = TestPhones.hold(player, PortableItems.QPHONE_X.get());
        final UUID id = Portables.id(phone);
        final PortableCamera camera = PortableCamera.taking(true);
        helper.startSequence()
                .thenWaitUntil(() -> {
                    TestPhones.tick(player, phone);
                    helper.assertTrue(TestPhones.joined(player, phone) && pc.networkUuid() != null, "it is up");
                })
                .thenExecute(() -> {
                    final MediaId video = put(video(SMALL), VideoIndex.FORMAT);
                    helper.assertTrue(camera.refuse(player, id.toString(), "video.jsv", video) == null, "it is taken");
                    helper.assertTrue(camera.received(player, id.toString(), "video.jsv", video, MediaInfo.STILL)
                            .accepted(), "and kept");
                })
                .thenWaitUntil(() -> helper.assertValueEqual(TestPhones.state(player, phone).pictures().size(), 1,
                        "the gallery has it"))
                .thenExecute(() -> {
                    final PortablePicture video = TestPhones.state(player, phone).pictures().getFirst();
                    helper.assertTrue(video.take().video() && video.take().millis() == PICTURES * APART
                            && video.thumbnail().length > 0, "two seconds, with its small copy; got " + video.take());
                    TestPhones.act(player, phone, Action.LIKE_PICTURE, "", "", video.number());
                    helper.assertTrue(TestPhones.state(player, phone).pictures().getFirst().liked(), "liked");
                    TestPhones.act(player, phone, Action.CUT_VIDEO, "", "500 600", video.number());
                    TestPhones.act(player, phone, Action.CUT_VIDEO, "", "500 1500", video.number());
                })
                .thenWaitUntil(() -> helper.assertValueEqual(TestPhones.state(player, phone).pictures().size(), 2,
                        "the second it was cut to is a video of its own, and a tenth of one is none"))
                .thenExecute(() -> {
                    final PortablePicture cut = TestPhones.state(player, phone).pictures().stream()
                            .filter(one -> one.take().millis() == 1_000).findFirst().orElse(null);
                    helper.assertTrue(cut != null && !cut.liked(), "a second long, liked by nobody yet");
                    TestPhones.act(player, phone, Action.SEND_PICTURE, pc.nodeUuid().asString(), "", cut.number());
                    final OsDef os = pc.installedOs();
                    final String path = SystemLayout.videosDirFor(os, OsRegistry.kernelOf(os)) + "/" + cut.fileName();
                    final RecordingFile sent = DiskFilesystem.read(pc.systemDisk(), path).map(RecordingFile::read)
                            .orElse(null);
                    helper.assertTrue(cut.fileName().endsWith(".mp4") && sent != null
                            && sent.media().equals(cut.media()), "it is an MP4 at " + path + "; got " + sent);
                    TestPhones.act(player, phone, Action.DELETE_PICTURE, "", "", cut.number());
                    helper.assertValueEqual(TestPhones.state(player, phone).pictures().size(), 1, "deleted");
                })
                .thenSucceed();
    }

    /** The first qPhone films nothing, a picture is no video, and a video past the era's rows is not its camera's. */
    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void camera_takesOnlyWhatItsEraFilms(final GameTestHelper helper) {
        final ServerPlayer player = TestPhones.player(helper, "camera-test");
        final PortableCamera camera = PortableCamera.taking(true);
        final ItemStack first = TestPhones.hold(player, PortableItems.QPHONE.get());
        final MediaId small = put(video(SMALL), VideoIndex.FORMAT);
        helper.assertTrue(camera.refuse(player, Portables.id(first).toString(), "video.jsv", small) != null,
                "the qPhone of 2007 takes no videos");
        final ItemStack landmark = TestPhones.hold(player, PortableItems.MOTOROLLER_LANDMARK.get());
        final String device = Portables.id(landmark).toString();
        helper.assertTrue(camera.refuse(player, device, "video.jsv", small) == null, "the Landmark does");
        helper.assertTrue(camera.refuse(player, device, "a.png", put(Base64.getDecoder().decode(DOT), "png")) != null,
                "a picture is no video");
        final MediaId tall = put(video(new VideoShape(640, 600, 20)), VideoIndex.FORMAT);
        helper.assertFalse(camera.received(player, device, "video.jsv", tall, MediaInfo.STILL).accepted(),
                "one of 600 rows is not the Landmark's, which films 480");
        player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
        helper.assertTrue(camera.refuse(player, device, "video.jsv", small) != null, "nor from an empty hand");
        helper.succeed();
    }

    /** It streams from the network's server as a listener, keeps a song to play without it, and lets the server go. */
    @GameTest(template = ARENA, timeoutTicks = 1200)
    public static void soundfoundry_streamsFromTheServerAndKeepsASong(final GameTestHelper helper) {
        final TestPhones.Base base = TestPhones.network(helper);
        base.rack().unitHost(0).installOs(ResourceLocation.fromNamespaceAndPath("jsc", "debian"));
        base.rack().consoleOf(0).install(Programs.SOUNDFOUNDRY_SERVER.toString());
        final ServerPlayer player = TestPhones.player(helper, "tuner-test");
        final ItemStack phone = TestPhones.hold(player, PortableItems.SUNSUNG_NEBULA_S10.get());
        final UUID id = Portables.id(phone);
        final ServerLevel level = helper.getLevel();
        final PortableDevices devices = PortableDevices.get(level.getServer());
        helper.startSequence()
                .thenWaitUntil(() -> {
                    TestPhones.tick(player, phone);
                    helper.assertTrue(TestPhones.joined(player, phone) && !SoundfoundryServers.of(level,
                            base.mainframe().networkUuid()).isEmpty(), "the telephone and the server are up");
                })
                .thenExecute(() -> {
                    final ServerServices.Host host = SoundfoundryServers.of(level, base.mainframe().networkUuid())
                            .getFirst();
                    keep(level, host.machine(), "Tin Roof.wav");
                    final PortableState state = devices.find(id);
                    TestPhones.act(player, phone, Action.TUNER, TunerAction.LOOK.serializedName(), "", 0L);
                    final String song = song(host);
                    TestPhones.act(player, phone, Action.TUNER, TunerAction.PLAY.serializedName(), song,
                            PortableSoundfoundry.FROM_LIBRARY);
                    helper.assertTrue(PortableSoundfoundry.on(level, id), "it plays; the song is " + song);
                    helper.assertValueEqual(SoundfoundryServers.listeners(level, host), 1, "as a listener of it");
                    TestPhones.act(player, phone, Action.TUNER, TunerAction.LIKE.serializedName(), song, 0L);
                    helper.assertTrue(state.tuner().liked().contains(song), "liked");
                    TestPhones.act(player, phone, Action.TUNER, TunerAction.KEEP.serializedName(), song, 0L);
                    helper.assertValueEqual(state.songs().songs().size(), 1, "and kept on the telephone");
                    TestPhones.act(player, phone, Action.TUNER, TunerAction.PAUSE.serializedName(), "", 0L);
                    TestPhones.act(player, phone, Action.TUNER, TunerAction.PLAY.serializedName(),
                            kept(state), PortableSoundfoundry.FROM_PHONE);
                    helper.assertValueEqual(SoundfoundryServers.listeners(level, host), 0,
                            "what is on the telephone asks nothing of the server");
                    TestPhones.act(player, phone, Action.TUNER, TunerAction.FORGET.serializedName(),
                            kept(state), 0L);
                    helper.assertTrue(state.songs().songs().isEmpty(), "taken off it again");
                })
                .thenSucceed();
    }

    /** What is said in the lobby comes as an alert to whoever is not in it, and not to who said it. */
    @GameTest(template = ARENA, timeoutTicks = 1200)
    public static void messenger_comesAsAnAlertToWhoIsNotReading(final GameTestHelper helper) {
        final TestPhones.Base base = TestPhones.network(helper);
        base.rack().unitHost(0).installOs(ResourceLocation.fromNamespaceAndPath("jsc", "debian"));
        base.rack().consoleOf(0).install(Programs.MESSENGER_SERVICE.toString());
        final ServerPlayer kai = TestPhones.player(helper, "kai-says");
        final ServerPlayer noe = TestPhones.player(helper, "noe-hears");
        final ItemStack his = TestPhones.hold(kai, PortableItems.HIGHTIDE_WAVE.get());
        final ItemStack theirs = TestPhones.hold(noe, PortableItems.QPHONE_5.get());
        final PortableDevices devices = PortableDevices.get(helper.getLevel().getServer());
        devices.install(Portables.id(his), MobileApp.MESSENGER);
        devices.install(Portables.id(theirs), MobileApp.MESSENGER);
        helper.startSequence()
                .thenWaitUntil(() -> {
                    TestPhones.tick(kai, his);
                    TestPhones.tick(noe, theirs);
                    helper.assertTrue(TestPhones.joined(kai, his) && TestPhones.joined(noe, theirs)
                            && ServerServices.find(helper.getLevel(), base.mainframe().networkUuid(),
                            Programs.MESSENGER_SERVICE) != null, "both and the service are up");
                })
                .thenExecute(() -> {
                    messenger(kai, his, "", MessengerAct.MAKE, "kai", "Kai", "", "", "free");
                    messenger(noe, theirs, "", MessengerAct.MAKE, "noe", "Noe", "", "", "free");
                    messenger(kai, his, MessengerLog.LOBBY, MessengerAct.SAY, "the furnaces are full", "0");
                    helper.assertTrue(messages(noe, theirs).size() == 1 && messages(noe, theirs).getFirst().detail()
                            .english().equals("the furnaces are full"), "told; got " + messages(noe, theirs));
                    helper.assertTrue(messages(kai, his).isEmpty(), "who said it is not");
                    messenger(noe, theirs, "", MessengerAct.LOOK, MessengerLog.LOBBY);
                    messenger(kai, his, MessengerLog.LOBBY, MessengerAct.SAY, "and the silos", "0");
                    helper.assertValueEqual(messages(noe, theirs).size(), 1, "nor is who reads the room");
                })
                .thenSucceed();
    }

    private static void messenger(final ServerPlayer player, final ItemStack phone, final String room,
                                  final MessengerAct act, final String... words) {
        TestPhones.act(player, phone, Action.MESSENGER, room, PortableMessenger.text(act, List.of(words)), 0L);
    }

    private static List<PortableAlert> messages(final ServerPlayer player, final ItemStack phone) {
        return TestPhones.state(player, phone).alerts().stream()
                .filter(alert -> MobileApp.MESSENGER.serializedName().equals(alert.app())).toList();
    }

    /* The song kept on the device, as it names it. */
    private static String kept(final PortableState state) {
        return PortableTuner.kept(state.songs().songs().getFirst().file().media());
    }

    /* The first song of the server's library, as a device names it. */
    private static String song(final ServerServices.Host host) {
        return SongRefs.network(FsPaths.join(MusicImports.musicFolderOf(host.machine()), "Tin Roof.wav"));
    }

    private static void keep(final ServerLevel level, final IOsHost machine, final String name) {
        final MediaId media = put(TestMedia.wav(9_000, name + " on a phone"), "wav");
        try {
            MusicImports.keep(level, machine, "", false, name, media, MediaStore.current().orElseThrow().info(media));
        } catch (final IOException unexpected) {
            throw new IllegalStateException(unexpected);
        }
    }

    /* A video of that shape, two seconds of a slope that brightens. */
    private static byte[] video(final VideoShape shape) {
        try {
            final ByteArrayOutputStream out = new ByteArrayOutputStream();
            final VideoEncoder encoder = new VideoEncoder(shape, 400_000, null, 1);
            try (VideoWriter writer = new VideoWriter(out, shape)) {
                for (int n = 0; n < PICTURES; n++) {
                    final VideoFrame frame = new VideoFrame(shape.width(), shape.height());
                    for (int at = 0; at < frame.luma().length; at++) {
                        frame.luma()[at] = (byte) (at % frame.stride() + 2 * n);
                    }
                    writer.picture(n * APART, encoder.encode(frame, 1.0 / shape.rate(), n % 10 == 0));
                }
                writer.finish(PICTURES * APART);
            }
            return out.toByteArray();
        } catch (final IOException unwritable) {
            throw new IllegalStateException(unwritable);
        }
    }

    private static MediaId put(final byte[] bytes, final String format) {
        try {
            return MediaStore.current().orElseThrow(() -> new IllegalStateException("no media store"))
                    .put(bytes, format);
        } catch (final IOException unwritable) {
            throw new IllegalStateException(unwritable);
        }
    }
}
