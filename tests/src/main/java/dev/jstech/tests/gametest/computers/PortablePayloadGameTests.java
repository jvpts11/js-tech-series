/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.glasses.GlassesActionPayload;
import dev.jstech.computers.glasses.GlassesDesktopPayload;
import dev.jstech.computers.glasses.GlassesViewPayload;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.UiEventPayload;
import dev.jstech.computers.operation.payload.UiWindowPayload;
import dev.jstech.computers.operation.payload.portable.PortableAppPayload;
import dev.jstech.computers.operation.payload.portable.PortableAppPicturePayload;
import dev.jstech.computers.operation.payload.portable.PortableDownloadsPayload;
import dev.jstech.computers.operation.payload.portable.PortableFilesPayload;
import dev.jstech.computers.operation.payload.portable.PortableGalleryPayload;
import dev.jstech.computers.operation.payload.portable.PortableSettingsPayload;
import dev.jstech.computers.operation.payload.portable.PortableShelfPayload;
import dev.jstech.computers.operation.payload.portable.PortableTouchPayload;
import dev.jstech.computers.operation.payload.portable.PortableTunerPayload;
import dev.jstech.computers.operation.payload.portable.PortableWeatherPayload;
import dev.jstech.computers.operation.payload.program.StudioPhonePayload;
import dev.jstech.computers.operation.payload.program.StudioPhonesPayload;
import dev.jstech.computers.portable.MobileFamily;
import dev.jstech.computers.portable.MobileLock;
import dev.jstech.computers.portable.PortableModel;
import dev.jstech.computers.portable.PortableSystem;
import dev.jstech.computers.portable.PortableUse;
import dev.jstech.computers.portable.app.AppCard;
import dev.jstech.computers.portable.app.AppPackage;
import dev.jstech.computers.portable.app.AppPermission;
import dev.jstech.computers.portable.store.AppDownloads;
import dev.jstech.computers.weather.WeatherDays;
import dev.jstech.core.text.Text;
import dev.jstech.core.weather.cycle.Sky;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.TestPhones;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * What goes over the wire for the portables' settings, their apps and the augmented reality glasses: each payload
 * written, read, and written again to the same bytes, with nothing left unread.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class PortablePayloadGameTests {

    private static final String ARENA = "empty";
    private static final IHostAddress HOST = IHostAddress.of(new BlockPos(12, -40, 900));
    private static final UUID DEVICE = UUID.fromString("6f0c2f0e-0a58-4c7c-9d20-6cf4b7d4c001");
    private static final String SOURCE = """
            using Phone.*;
            namespace Plain;
            class MainPage : Page {
                public override void Build(Screen s) { s.Title("Plain"); }
            }
            """;

    private PortablePayloadGameTests() {
    }

    @GameTest(template = ARENA)
    public static void settingsAndWeather_roundTrip(final GameTestHelper helper) {
        final CompoundTag settings = new CompoundTag();
        settings.putInt("brightness", 80);
        roundTrip(helper, PortableSettingsPayload.STREAM_CODEC, new PortableSettingsPayload(DEVICE, settings,
                new CompoundTag(), new PortableSettingsPayload.Guard(MobileLock.PATTERN, 3, 1_200L, 7), "Kai", true,
                List.of(new PortableUse.Share("camera", 61), new PortableUse.Share("ore-finder-apk", 39)),
                Optional.of(PortableSystem.Keeps.COINS)));
        roundTrip(helper, PortableSettingsPayload.STREAM_CODEC, new PortableSettingsPayload(DEVICE, new CompoundTag(),
                new CompoundTag(), new PortableSettingsPayload.Guard(MobileLock.NONE, 0, 0L, 0), "", false, List.of(),
                Optional.empty()));
        roundTrip(helper, PortableWeatherPayload.STREAM_CODEC, new PortableWeatherPayload(DEVICE,
                Text.literal("Plains"), 21, Sky.RAIN, true, "forecaster", 60_000L, 72_000,
                List.of(new WeatherDays.Spell(0, 9_000, Sky.CLEAR, 97),
                        new WeatherDays.Spell(9_000, 12_000, Sky.THUNDER, 60))));
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void apps_roundTrip(final GameTestHelper helper) {
        final AppPackage app = TestPhones.app(MobileFamily.DROIDIX, "Plain", "kind: game\n", SOURCE);
        roundTrip(helper, PortableShelfPayload.STREAM_CODEC, new PortableShelfPayload(DEVICE,
                List.of(AppCard.of(app, app.chars(), 12)),
                List.of(new PortableShelfPayload.Own("maps", "2.1", 3, true)), Text.literal("Plain is installed")));
        roundTrip(helper, PortableDownloadsPayload.STREAM_CODEC, new PortableDownloadsPayload(DEVICE,
                List.of(new AppDownloads.Coming("soundfoundry", 8_192, 5_120), new AppDownloads.Coming(app.id(), 6,
                        0)), true));
        roundTrip(helper, PortableAppPayload.STREAM_CODEC, new PortableAppPayload(DEVICE, app.id(),
                PortableAppPayload.Stands.RUNNING, Optional.of(new UiWindowPayload(HOST, 3, 9L, "Plain", 240, 360,
                false, true, true, List.of())), Optional.of(AppPermission.LOCATION),
                Text.literal("To know where you are"), 40));
        roundTrip(helper, PortableAppPayload.STREAM_CODEC, new PortableAppPayload(DEVICE, app.id(),
                PortableAppPayload.Stands.FAILED, Optional.empty(), Optional.empty(), Text.literal("it stopped"), 0));
        roundTrip(helper, PortableAppPicturePayload.STREAM_CODEC, new PortableAppPicturePayload(DEVICE, app.id(),
                "cover.pix", "8x8 and its dots"));
        roundTrip(helper, PortableTouchPayload.STREAM_CODEC, new PortableTouchPayload(DEVICE, app.id(),
                new UiEventPayload(HOST, 3, 9L, 14L, "text", "typed", 0, 0)));
        roundTrip(helper, PortableFilesPayload.STREAM_CODEC, new PortableFilesPayload(DEVICE,
                List.of(new PortableFilesPayload.FileRow("Plain.apk", 9_120)),
                List.of(new PortableGalleryPayload.Target("node", "Kai's rig", "Wi-Fi")), "node",
                List.of(new PortableFilesPayload.FileRow("progs/plain/bin/Plain.apk", 9_120)), Text.EMPTY));
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void soundfoundry_roundTrips(final GameTestHelper helper) {
        final List<PortableTunerPayload.Named> named = List.of(new PortableTunerPayload.Named("node", "Music server"));
        roundTrip(helper, PortableTunerPayload.STREAM_CODEC, new PortableTunerPayload(DEVICE, named, "node",
                List.of(new PortableTunerPayload.Song("cloud://a/Night Mobs.ogg", "Night Mobs", "Overworld Ensemble",
                        238_000L, "Night Mobs/Overworld", true, false)), List.of(0),
                new PortableTunerPayload.Now(0, true, 61_500L, false, true), named, "", named, Text.EMPTY));
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void studio_roundTrips(final GameTestHelper helper) {
        for (final StudioPhonePayload.Action action : StudioPhonePayload.Action.values()) {
            roundTrip(helper, StudioPhonePayload.STREAM_CODEC, new StudioPhonePayload(HOST, action, DEVICE.toString(),
                    "progs/plain/bin/Plain.apk"));
        }
        roundTrip(helper, StudioPhonesPayload.STREAM_CODEC, new StudioPhonesPayload(HOST,
                List.of(new StudioPhonesPayload.Phone(DEVICE, PortableModel.HIGHTIDE_WAVE)),
                List.of(Text.literal("Deploy: sent")), false));
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void glasses_roundTrip(final GameTestHelper helper) {
        final ResourceLocation iron = ResourceLocation.withDefaultNamespace("iron_ingot");
        final BlockPos at = new BlockPos(3, 70, -8);
        roundTrip(helper, GlassesViewPayload.STREAM_CODEC, new GlassesViewPayload(Text.literal("WAP Works-3"), 78,
                List.of(new GlassesViewPayload.Card(at, Text.literal("Storage B"), Text.literal("Idle"), false, true,
                        62, 18_400, 3_145_728L, 4_194_304L)),
                List.of(new GlassesViewPayload.CableNote(ResourceLocation.fromNamespaceAndPath("jsc",
                        "ethernet_cable"), "IRON")),
                Optional.of(new GlassesViewPayload.Notice(Text.literal("Storage A: disk worn"), false)),
                List.of(new GlassesViewPayload.BusMove(at, Direction.WEST, iron, true))));
        roundTrip(helper, GlassesViewPayload.STREAM_CODEC, new GlassesViewPayload(Text.EMPTY, 5, List.of(), List.of(),
                Optional.empty(), List.of()));
        for (final GlassesActionPayload.Action action : GlassesActionPayload.Action.values()) {
            roundTrip(helper, GlassesActionPayload.STREAM_CODEC, new GlassesActionPayload(action, "1a2b"));
        }
        roundTrip(helper, GlassesDesktopPayload.STREAM_CODEC, new GlassesDesktopPayload(HOST, "MF-01"));
        helper.succeed();
    }

    private static <T> void roundTrip(final GameTestHelper helper,
                                      final StreamCodec<? super RegistryFriendlyByteBuf, T> codec, final T payload) {
        final RegistryFriendlyByteBuf first = new RegistryFriendlyByteBuf(Unpooled.buffer(),
                helper.getLevel().registryAccess());
        final RegistryFriendlyByteBuf second = new RegistryFriendlyByteBuf(Unpooled.buffer(),
                helper.getLevel().registryAccess());
        final String name = payload.getClass().getSimpleName();
        try {
            codec.encode(first, payload);
            final byte[] written = ByteBufUtil.getBytes(first);
            final T read = codec.decode(first);
            helper.assertTrue(first.readableBytes() == 0, name + " left " + first.readableBytes() + " bytes unread");
            codec.encode(second, read);
            helper.assertTrue(Arrays.equals(written, ByteBufUtil.getBytes(second)),
                    name + " does not write back to the same bytes");
        } finally {
            first.release();
            second.release();
        }
    }
}
