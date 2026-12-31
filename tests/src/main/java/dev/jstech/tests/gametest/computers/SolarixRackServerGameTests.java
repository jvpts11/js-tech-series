/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.operation.payload.ThisPcPayload;
import dev.jstech.computers.operation.payload.desktop.ThisPcPayloads;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.sunray.SunRayServers;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.jetbrains.annotations.Nullable;

/**
 * A Solarix on a server in a rack is the system a desk computer's is (computers/docs/design/operating-systems.md): its
 * GNOME says what the machine is on its About page, and the Sun Ray units of its network find it.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class SolarixRackServerGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 10;
    private static final ResourceLocation SOLARIX = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
            "solarix_10");
    private static final ResourceLocation GNOME = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "gnome");
    /* Beside the crafting network's Ethernet cable, which lies south of it. */
    private static final BlockPos UNIT = new BlockPos(4, 2, 1);

    private SolarixRackServerGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 200)
    public static void aboutPage_saysWhatASolarixServerIs(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = TestWorldBuilder.forGameTest(helper).placeSeededRack(new BlockPos(2, 2, 2));
        TestWorldBuilder.takeSystem(rack, 0);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(rack.unitHost(0).installOs(SOLARIX), "Solarix 10 goes on the server");
                    rack.setBootedDesktopId(GNOME);
                    final ThisPcPayload.AboutFacts about = ThisPcPayloads.aboutFactsOf(rack);
                    helper.assertValueEqual(about.operatingSystem().english(), "Solarix 10", "the system by its name");
                    helper.assertValueEqual(about.hostName().english(), rack.hostname(), "the server's own name");
                    helper.assertTrue(about.ramMb() > 0 && about.ramMb() == rack.ramTotalMb() && about.diskMb() > 0,
                            "its memory and its disk; got " + about);
                    helper.assertTrue(about.processor().english().contains("MHz"),
                            "the processor seated in the server; got " + about.processor().english());
                    helper.assertTrue(!about.architecture().english().isEmpty() && about.bits64(),
                            "and what kind of processor it is; got " + about.architecture().english());
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA, timeoutTicks = 300)
    public static void sunRay_findsItsServerInARack(final GameTestHelper helper) {
        final TestWorldBuilder.CraftingNetwork net = TestWorldBuilder.forGameTest(helper).buildCraftingNetwork();
        TestWorldBuilder.takeSystem(net.rack(), 0);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final IOsHost server = net.rack().unitHost(0);
                    helper.assertTrue(server.installOs(SOLARIX), "Solarix 10 goes on the server");
                    helper.assertTrue(found(helper) == null, "a server without the Sun Ray software serves none");
                    server.console().install(SunRayServers.SERVER_SOFTWARE);
                    helper.assertTrue(found(helper) == net.rack(),
                            "a unit on the network's cable finds the server; got " + found(helper));
                })
                .thenSucceed();
    }

    /* The Sun Ray server a unit standing beside the cable would find by its back, or null for none. */
    @Nullable
    private static IOsHost found(final GameTestHelper helper) {
        return SunRayServers.serverFor(helper.getLevel(), helper.absolutePos(UNIT), Direction.SOUTH).orElse(null);
    }
}
