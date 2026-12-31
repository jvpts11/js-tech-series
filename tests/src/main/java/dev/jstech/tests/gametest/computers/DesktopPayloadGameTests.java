/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.crafting.NetworkRecipe;
import dev.jstech.computers.crafting.ProcessingPattern;
import dev.jstech.computers.eventlog.EventLevel;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.machine.ServerRoles;
import dev.jstech.computers.messenger.MessengerRoom;
import dev.jstech.computers.messenger.Mood;
import dev.jstech.computers.messenger.Tie;
import dev.jstech.computers.operation.payload.AskSetupPayload;
import dev.jstech.computers.operation.payload.MessengerDeskPayload;
import dev.jstech.computers.operation.payload.MessengerFoundPayload;
import dev.jstech.computers.operation.payload.MessengerPicturePayload;
import dev.jstech.computers.operation.payload.MessengerStatePayload;
import dev.jstech.computers.operation.payload.NetworkServicePayload;
import dev.jstech.computers.operation.payload.RequestNetworkPulsePayload;
import dev.jstech.computers.operation.payload.ServerTasksPayload;
import dev.jstech.computers.operation.payload.WindowChangesPayload;
import dev.jstech.computers.operation.payload.desktop.BeginSetupPayload;
import dev.jstech.computers.operation.payload.desktop.JournalPayload;
import dev.jstech.computers.operation.payload.desktop.SetupOfferPayload;
import dev.jstech.computers.operation.payload.desktop.StartUsePayload;
import dev.jstech.computers.operation.payload.desktop.StartedPayload;
import dev.jstech.computers.operation.payload.desktop.YourPhoneActPayload;
import dev.jstech.computers.operation.payload.firmware.FirmwareListingPayload;
import dev.jstech.computers.operation.payload.firmware.RecoveryAnswerPayload;
import dev.jstech.computers.operation.payload.paradox.ParadoxSendPayload;
import dev.jstech.computers.operation.payload.paradox.ParadoxSentPayload;
import dev.jstech.computers.operation.payload.paradox.RequestParadoxNetworkPayload;
import dev.jstech.computers.operation.payload.program.ProgramGlassPayload;
import dev.jstech.computers.operation.payload.studio.StudioBuildPayload;
import dev.jstech.computers.operation.payload.studio.StudioBuildTimePayload;
import dev.jstech.computers.os.WindowChange;
import dev.jstech.computers.os.journal.JournalEntry;
import dev.jstech.computers.os.journal.JournalMark;
import dev.jstech.computers.os.journal.JournalSource;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.audio.media.MediaPieceTakenPayload;
import dev.jstech.core.audio.media.MediaUploadTakenPayload;
import dev.jstech.core.text.Text;
import dev.jstech.tests.JsTests;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * What a desktop, a terminal, a setup and a firmware say to the server and are told by it comes out of the wire as it
 * went in, with nothing left over: whoever sits at a computer two players share reads it on both sides.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class DesktopPayloadGameTests {

    private static final String ARENA = "empty";
    private static final IHostAddress HOST = IHostAddress.of(new BlockPos(12, -40, 900));

    private DesktopPayloadGameTests() {
    }

    @GameTest(template = ARENA)
    public static void windows_roundTrip(final GameTestHelper helper) {
        there(helper, WindowChangesPayload.STREAM_CODEC, new WindowChangesPayload(HOST, 41, 7, true, false,
                WindowChange.between(Map.of("text", "one two", "row", "3", "old", "x"),
                        Map.of("text", "one and two", "row", "4", "new", "y"))));
        there(helper, StartUsePayload.STREAM_CODEC, new StartUsePayload(HOST, List.of(new StartUsePayload.Times(
                "jsc:editor", 12)), List.of("C:\\notes.txt"), List.of("jsc:event_viewer")));
        there(helper, StartedPayload.STREAM_CODEC, new StartedPayload(HOST, true, "C:\\notes.txt"));
        there(helper, YourPhoneActPayload.STREAM_CODEC, new YourPhoneActPayload(HOST, new UUID(4L, 9L),
                YourPhoneActPayload.Act.KEEP, "photo_3.png"));
        there(helper, StudioBuildPayload.STREAM_CODEC, new StudioBuildPayload(HOST, 5, 14_208, true, true));
        there(helper, StudioBuildTimePayload.STREAM_CODEC, new StudioBuildTimePayload(5, 64));
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void programsGlass_roundTrips(final GameTestHelper helper) {
        there(helper, ProgramGlassPayload.STREAM_CODEC, new ProgramGlassPayload(3, true, List.of(
                new ProgramGlassPayload.Row(0, "SCORE 12", List.of(new ProgramGlassPayload.Run(5, 0xFFFFFF, 0x0000AA),
                        new ProgramGlassPayload.Run(3, 0xFFFF55, 0x000000))),
                new ProgramGlassPayload.Row(24, "", List.of())), 9, 24, false));
        there(helper, ProgramGlassPayload.STREAM_CODEC, new ProgramGlassPayload(3, false, List.of(), 0, 0, true));
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void setup_roundTrips(final GameTestHelper helper) {
        there(helper, AskSetupPayload.STREAM_CODEC, new AskSetupPayload(HOST, "jsc:virtual_studio"));
        there(helper, BeginSetupPayload.STREAM_CODEC, new BeginSetupPayload(HOST, new BlockPos(3, 4, 5).asLong(), 1,
                List.of("core", "samples"), "D:\\Tools", "jsc:virtual_studio"));
        there(helper, SetupOfferPayload.STREAM_CODEC, new SetupOfferPayload(HOST, 0L, -1, "jsc:virtual_studio",
                "Virtual Studio", Text.literal("mirror"), List.of(new SetupOfferPayload.Check(Text.literal("Memory"),
                Text.literal("2 GB"), true)), Text.EMPTY, 41_200L, 12.5, true, List.of("core"), List.of(
                new SetupOfferPayload.Blocked("samples", Text.literal("not on this disc"))), "C:\\Program Files"));
        there(helper, ServerTasksPayload.STREAM_CODEC, new ServerTasksPayload(HOST, "srv01", List.of(
                new ServerRoles.Role("jsc:iql_server", Text.literal("Database"), Text.literal("4 tables"), "")),
                new ServerTasksPayload.Facts("10.0.0.7", true, "iron.com", false, true, 3), "mirror", true));
        there(helper, ServerTasksPayload.Request.STREAM_CODEC, new ServerTasksPayload.Request(HOST));
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void journalAndFirmware_roundTrip(final GameTestHelper helper) {
        there(helper, JournalPayload.STREAM_CODEC, new JournalPayload(HOST, "srv01", List.of(new JournalEntry(48_120L, 3,
                EventLevel.ERROR, JournalSource.KERNEL, JournalMark.FELL, "", Text.literal("out of memory")))));
        there(helper, JournalPayload.Ask.STREAM_CODEC, new JournalPayload.Ask(HOST));
        there(helper, FirmwareListingPayload.STREAM_CODEC, new FirmwareListingPayload(HOST, List.of(
                new FirmwareListingPayload.Line("EFI", true, 0L, 24_000L),
                new FirmwareListingPayload.Line("bootx64.efi", false, 812L, 24_300L))));
        there(helper, RecoveryAnswerPayload.STREAM_CODEC, new RecoveryAnswerPayload(HOST, Text.literal("Disk is well.")));
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void network_roundTrips(final GameTestHelper helper) {
        there(helper, NetworkServicePayload.STREAM_CODEC, new NetworkServicePayload(HOST, "srv01", "jsc:mirror", true));
        there(helper, RequestNetworkPulsePayload.STREAM_CODEC, new RequestNetworkPulsePayload(HOST, "srv01"));
        final ProcessingPattern smelts = new ProcessingPattern(List.of(new ProcessingPattern.ProcessingInput(
                StorageKey.of(Items.RAW_IRON), 1)), List.of(new ProcessingPattern.ProcessingOutput(
                StorageKey.of(Items.IRON_INGOT), 1, 100)), 200);
        there(helper, ParadoxSendPayload.STREAM_CODEC, new ParadoxSendPayload(HOST, "plan.vpx", List.of(
                new ParadoxSendPayload.Recipe(List.of("minecraft:furnace"), NetworkRecipe.ofProcessing(smelts), 3)),
                new ParadoxSendPayload.How(true, false, true, true), List.of("iql CREATE JOB iron ...")));
        there(helper, ParadoxSentPayload.STREAM_CODEC, new ParadoxSentPayload(HOST, "Iron Network", true,
                Text.literal("sent"), List.of(new ParadoxSentPayload.Row(3, 2, 1, 0, 0, "crafting-1"))));
        there(helper, RequestParadoxNetworkPayload.STREAM_CODEC, new RequestParadoxNetworkPayload(HOST));
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void messengersDesk_roundTrips(final GameTestHelper helper) {
        there(helper, MessengerDeskPayload.STREAM_CODEC, new MessengerDeskPayload(true, "srv01", "iron.net", 91_204L, 2,
                true, false, 48_000L, List.of(new MessengerDeskPayload.Account("kai@iron.net", "Kai", "", Mood.BUSY, 4,
                40_000L, "shop-1", true)), List.of(new MessengerDeskPayload.Room("r1", "Smelters",
                MessengerRoom.Reach.OPEN, "kai@iron.net", 5, 210, 8_000L)), List.of(new MessengerDeskPayload.Kept("r1",
                "Kai, Mira", false, 210, 8_000L, 47_000L)), Text.literal("kept")));
        there(helper, MessengerFoundPayload.STREAM_CODEC, new MessengerFoundPayload("smelt", List.of(
                new MessengerStatePayload.Person("kai@iron.net", "kai", "Kai", "", "Iron Network", Mood.FREE, "at work",
                        Tie.ASKED, 40_000L, "Smelters")), List.of(new MessengerStatePayload.Room("r1", "Smelters",
                "Who smelts what", MessengerRoom.Reach.OPEN, "Iron Network", 5, 2, "guest"))));
        there(helper, MessengerPicturePayload.STREAM_CODEC, new MessengerPicturePayload("a1b2", "PIX 2 2 0102"));
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void soundPieces_roundTrip(final GameTestHelper helper) {
        there(helper, MediaUploadTakenPayload.STREAM_CODEC, new MediaUploadTakenPayload(12, 5_400_000));
        there(helper, MediaPieceTakenPayload.STREAM_CODEC, new MediaPieceTakenPayload());
        helper.succeed();
    }

    private static <T> void there(final GameTestHelper helper, final StreamCodec<? super RegistryFriendlyByteBuf, T> codec,
                                  final T payload) {
        final String name = payload.getClass().getSimpleName();
        final RegistryFriendlyByteBuf first = new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel()
                .registryAccess());
        final RegistryFriendlyByteBuf second = new RegistryFriendlyByteBuf(Unpooled.buffer(), helper.getLevel()
                .registryAccess());
        try {
            codec.encode(first, payload);
            final byte[] written = ByteBufUtil.getBytes(first);
            final T read = codec.decode(first);
            helper.assertTrue(first.readableBytes() == 0, name + " left " + first.readableBytes() + " bytes unread");
            helper.assertTrue(read.equals(payload), name + " came out as " + read);
            codec.encode(second, read);
            helper.assertTrue(Arrays.equals(written, ByteBufUtil.getBytes(second)), name
                    + " does not write back to the same bytes");
        } finally {
            first.release();
            second.release();
        }
    }
}
