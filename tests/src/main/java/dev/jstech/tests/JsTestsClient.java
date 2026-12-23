/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests;

import dev.jstech.core.client.config.CoreConfigScreen;
import dev.jstech.core.client.dimension.TravelScreens;
import dev.jstech.core.client.gui.data.DataScreens;
import dev.jstech.core.client.gui.data.IScreenLogic;
import dev.jstech.core.client.model.CoreModels;
import dev.jstech.core.connect.IJoinRule;
import dev.jstech.tests.clienttest.ClientTestSuite;
import dev.jstech.tests.clienttest.TestAddonClient;
import dev.jstech.tests.clienttest.TestGuideClient;
import dev.jstech.tests.clienttest.TestHud;
import dev.jstech.tests.clienttest.TestPassageScreen;
import dev.jstech.tests.clienttest.TestTouchPanelClient;
import dev.jstech.tests.clienttest.computers.TestClientParts;
import dev.jstech.tests.clienttest.core.TestFanMotion;
import dev.jstech.tests.clienttest.core.TestThirdPerson;
import dev.jstech.tests.clienttest.core.TestTooltips;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

/**
 * The test mod on a player's game: the connected panel drawn from five of the game's concrete colours, one a tile,
 * so a screenshot shows which tile each quarter of a face took.
 */
@Mod(value = JsTests.MODID, dist = Dist.CLIENT)
public final class JsTestsClient {

    /** Alone, across, upright, inner corner, whole: red, yellow, blue, lime and white. */
    public static final List<ResourceLocation> PANEL_TILES = List.of(
            ResourceLocation.withDefaultNamespace("block/red_concrete"),
            ResourceLocation.withDefaultNamespace("block/yellow_concrete"),
            ResourceLocation.withDefaultNamespace("block/blue_concrete"),
            ResourceLocation.withDefaultNamespace("block/lime_concrete"),
            ResourceLocation.withDefaultNamespace("block/white_concrete"));

    public JsTestsClient(final IEventBus modEventBus, final ModContainer container) {
        // Its settings on the Core's settings screen, as a mod of the series hands it to the game.
        container.registerExtensionPoint(IConfigScreenFactory.class, CoreConfigScreen::new);
        CoreModels.connected(TestBlocks.CONNECTED_PANEL, IJoinRule.sameBlock(), PANEL_TILES);
        // The test machine's screen, declared in a file; its button counts its presses.
        modEventBus.addListener(RegisterMenuScreensEvent.class, event -> DataScreens.register(event,
                TestScreens.MENU.get(), TestScreens.FILE, menu -> screen -> screen.onAction("press",
                        TestScreens.PRESSED::incrementAndGet).preview("pressed ten times",
                        () -> TestScreens.PRESSED.set(10))));
        // A screen that shows its menu's slots wrongly on purpose, for the studio to find.
        modEventBus.addListener(RegisterMenuScreensEvent.class, event -> DataScreens.register(event,
                TestScreens.SLOT_CHECK_MENU.get(), TestScreens.SLOT_CHECK_FILE, menu -> IScreenLogic.none()));
        // The dial's renderer and the picture program's window, as another mod registers them.
        TestClientParts.register();
        // What the add-on made on J's Computers' public API draws, as another mod registers it.
        TestAddonClient.register();
        // The fan part's turning blade, as another mod hands the Core a moving part.
        TestFanMotion.register(modEventBus);
        // Two HUD elements in one corner, for the HUD kit's test.
        TestHud.declare();
        // The manuals' special block of the test mod, registered as another mod registers one.
        TestGuideClient.register();
        // A passage between dimensions shown through a screen of the test mod's own.
        TravelScreens.register(TestPassageScreen.ID, TestPassageScreen::new);
        // What the test mod says in tooltips, as another mod says it through the Core.
        TestTooltips.declare();
        // The pump's panel, a screen in the world built of the Core's components.
        TestTouchPanelClient.register(modEventBus);
        // A camera in the third person, as another mod puts one.
        TestThirdPerson.register();
        // Every client test of the series, a suite for each mod, handed to the Core's test kit, which runs them.
        ClientTestSuite.register();
    }
}
