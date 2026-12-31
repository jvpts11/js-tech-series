/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.PortableItems;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.client.portable.MobileTap;
import dev.jstech.computers.client.portable.PortableScreen;
import dev.jstech.computers.client.portable.PortableViews;
import dev.jstech.computers.client.portable.StoreState;
import dev.jstech.computers.operation.payload.portable.PortableActionPayload;
import dev.jstech.computers.operation.payload.portable.PortableActionPayload.Action;
import dev.jstech.computers.portable.MobileApp;
import dev.jstech.computers.portable.MobileFamily;
import dev.jstech.computers.portable.PortableItem;
import dev.jstech.computers.portable.app.AppPackage;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.TestMirrors;
import dev.jstech.tests.testkit.computers.TestPhones;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The stores of the mobile systems as a player sees them (computers/docs/design/wireless.md): each year's own, its
 * list, an app's page, an app on its way and the home it lands on.
 */
public final class PhoneStoreClientTests {

    private static final int SETTLE = 6;
    private static final int DATA = 25;
    private static final int WAIT = 600;
    /* Past the day every app has its second version out. */
    private static final long LATER = 60L * 24_000L + 6_000L;
    private static final BlockPos PLAYER = new BlockPos(5, 2, 8);
    /* One device of each system's look. */
    private static final List<PortableItem> DEVICES = List.of(PortableItems.QPHONE.get(),
            PortableItems.QPHONE_5.get(), PortableItems.QPHONE_X.get(), PortableItems.MOTOROLLER_LANDMARK.get(),
            PortableItems.HIGHTIDE_WAVE.get(), PortableItems.SUNSUNG_NEBULA_S10.get(),
            PortableItems.HIGHTIDE_POCKET_PRO.get());
    private static final List<String> NAMES = List.of("qphone", "qphone_5", "qphone_x", "landmark", "wave", "s10",
            "pocket");
    private static final List<MobileFamily> FAMILIES = List.of(MobileFamily.QOS, MobileFamily.QOS, MobileFamily.QOS,
            MobileFamily.DROIDIX, MobileFamily.DROIDIX, MobileFamily.DROIDIX, MobileFamily.FRAMES_POCKET);
    private static final String ORES = "title: Ore Diary\nabout: Counts what you dug today, and where\n"
            + "colour: #C8642A\n";
    private static final String SOURCE = """
            using Phone.*;
            namespace Diary;
            class MainPage : Page { public override void Build(Screen s) { s.Title("Ore Diary"); } }
            """;

    private PhoneStoreClientTests() {
    }

    /** Every store shows its list, an app's page, one a player made, the app on its way, and the home with it. */
    @ClientTest(timeoutTicks = 12_000)
    public static void stores_openEachAppsPageAndBringIt(final ClientTestContext ctx) {
        ctx.thenBuild(0, world -> {
                    TestPhones.network(world);
                    world.placeRunningPersonalComputer(TestPhones.COMPUTER);
                })
                .thenTeleport(SETTLE, PLAYER, Direction.NORTH)
                .thenWaitUntilServer(level -> computer(ctx, level).networkUuid() != null, WAIT,
                        "the computer to be on the network", level -> "it is on none")
                .thenServer(SETTLE, level -> {
                    level.setDayTime(LATER);
                    TestMirrors.whole(computer(ctx, level));
                    for (final MobileFamily family : MobileFamily.values()) {
                        ctx.assertTrue(TestMirrors.publish(computer(ctx, level), diary(family).write()),
                                "the Mirror takes the package");
                    }
                });
        PhoneSteps.give(ctx, DEVICES);
        for (int slot = 0; slot < DEVICES.size(); slot++) {
            store(ctx, slot);
        }
    }

    private static void store(final ClientTestContext ctx, final int slot) {
        final String name = NAMES.get(slot);
        final MobileApp app = MobileApp.CRYPTO_WALLET;
        final String made = diary(FAMILIES.get(slot)).id();
        PhoneSteps.raise(ctx, slot)
                .then(0, () -> PhoneSteps.tap(ctx, MobileTap.STORE))
                .thenScreenshot(DATA, name + "_store")
                .then(0, () -> PhoneSteps.session(ctx).store().open(app.serializedName()))
                .thenScreenshot(SETTLE, name + "_page")
                .then(0, () -> PhoneSteps.session(ctx).store().open(made))
                .thenScreenshot(SETTLE, name + "_page_of_a_player")
                .then(0, () -> PhoneSteps.session(ctx).store().tab(StoreState.Tab.UPDATES))
                .thenScreenshot(SETTLE, name + "_updates");
        if (slot == 4 || slot == 5) {
            asked(ctx, "prospecting", StoreState.Sheet.ASKS, name + "_asks");
        } else if (slot == 6) {
            asked(ctx, app.serializedName(), StoreState.Sheet.WHERE, name + "_where");
        } else {
            asked(ctx, app.serializedName(), StoreState.Sheet.NO_ROOM, name + "_no_room");
        }
        ctx.then(0, () -> PhoneSteps.session(ctx).store().open(app.serializedName()))
                .then(0, () -> PacketDistributor.sendToServer(PortableActionPayload.named(PhoneSteps.device(ctx),
                        Action.INSTALL, app.serializedName())))
                .thenScreenshot(12, name + "_coming")
                .then(0, () -> PhoneSteps.tap(ctx, MobileTap.HOME))
                .thenScreenshot(2, name + "_home_coming")
                .thenWaitUntil(() -> PortableViews.of(PhoneSteps.device(ctx)).installed().contains(app), WAIT,
                        "the wallet to be on the device")
                .thenScreenshot(SETTLE, name + "_home");
        PhoneSteps.put(ctx);
    }

    /* What a store asks over the page of {@code id}, and back to its first page after it. */
    private static void asked(final ClientTestContext ctx, final String id, final StoreState.Sheet sheet,
                              final String name) {
        ctx.then(0, () -> {
                    PhoneSteps.session(ctx).store().open(id);
                    PhoneSteps.session(ctx).store().sheet(sheet);
                })
                .thenScreenshot(SETTLE, name)
                .then(0, () -> ctx.assertTrue(ctx.screen(PortableScreen.class).presses().stream()
                        .anyMatch(press -> press.tap().equals(MobileTap.BACK)
                                || press.tap().action() == MobileTap.Action.RUN), "it can be answered"))
                .then(0, () -> PhoneSteps.tap(ctx, MobileTap.BACK));
    }

    private static AppPackage diary(final MobileFamily family) {
        return TestPhones.app(family, "Diary", ORES, SOURCE);
    }

    private static PersonalComputerBlockEntity computer(final ClientTestContext ctx, final ServerLevel level) {
        return (PersonalComputerBlockEntity) level.getBlockEntity(ctx.abs(TestPhones.COMPUTER));
    }
}
