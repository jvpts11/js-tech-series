/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.contraption.ContraptionBook;
import dev.jstech.computers.contraption.ContraptionRule;
import dev.jstech.computers.contraption.ContraptionSight;
import dev.jstech.computers.operation.payload.contraption.ContraptionActPayload;
import dev.jstech.computers.operation.payload.contraption.ContraptionHullPayload;
import dev.jstech.computers.operation.payload.contraption.ContraptionPayloads;
import dev.jstech.computers.operation.payload.contraption.ContraptionsPayload;
import dev.jstech.core.moving.MovingStructures;
import dev.jstech.core.moving.StructureResult;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.computers.TestAirship;
import dev.jstech.tests.testkit.computers.TestWifi;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import java.util.Optional;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * What the Contraption Manager does: a ship in the air is reached by the computer aboard, what has a name there is
 * found and worked, a rule acts as its reading comes to be so, and one that is taken away is remembered.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class ContraptionManagerGameTests {

    private static final String ARENA = "airship";
    private static final String BURNER = "redstone/burner";
    private static final String LAMP = "redstone/landing lamp";

    private ContraptionManagerGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 900)
    public static void ship_isReachedWorkedAndRemembered(final GameTestHelper helper) {
        final TestWorldBuilder world = TestWorldBuilder.forGameTest(helper);
        final MainframeBlockEntity mainframe = TestAirship.build(world);
        final StructureResult[] ship = new StructureResult[1];
        final String[] key = {""};
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(TestAirship.name(world), "the computer has both interfaces"))
                .thenExecute(() -> {
                    ship[0] = TestAirship.launch(world);
                    helper.assertTrue(ship[0].ok(), "the ship is made: " + (ship[0].refusal() == null ? "done"
                            : ship[0].refusal().english()));
                })
                .thenWaitUntil(() -> helper.assertTrue(TestAirship.computer(ship[0].structure()) != null
                        && mainframe.networkUuid() != null && TestWifi.pick(helper.getLevel(), TestAirship.computer(
                        ship[0].structure()), mainframe.networkUuid()), "its computer picks the ground's Wi-Fi"))
                .thenWaitUntil(() -> {
                    final List<ContraptionSight.Seen> seen = seen(helper, mainframe);
                    helper.assertTrue(seen.size() == 1 && seen.getFirst().things().size() == 3,
                            "the ship is in reach with its computer and two interfaces; got " + seen);
                })
                .thenExecute(() -> {
                    final ContraptionSight.Seen seen = seen(helper, mainframe).getFirst();
                    key[0] = seen.key();
                    ask(helper, mainframe, key[0], ContraptionActPayload.SET, BURNER, 9, "", null);
                    ask(helper, mainframe, key[0], ContraptionActPayload.NAME, "", 0, "North Wind", null);
                    ask(helper, mainframe, key[0], ContraptionActPayload.PANEL, BURNER, 0, "", null);
                    // The burner gives nine already, so the rule is so from the moment it is written.
                    ask(helper, mainframe, key[0], ContraptionActPayload.RULE, "", 0, "", new ContraptionRule(BURNER,
                            ContraptionRule.Is.OVER, 8, List.of(new ContraptionRule.Act(LAMP, 15)), true));
                    final ContraptionsPayload told = told(helper, mainframe, key[0]);
                    final ContraptionsPayload.Detail detail = told.detail().orElseThrow();
                    helper.assertValueEqual(told.rows().getFirst().name(), "North Wind", "the name its player gave it");
                    helper.assertTrue(detail.stores() == 1 && detail.items() == TestAirship.STOWED,
                            "one barrel and what is in it; got " + detail.stores() + " with " + detail.items());
                    helper.assertTrue(detail.things().stream().anyMatch(one -> one.id().equals(BURNER)
                            && one.value() == 9), "the burner gives nine; got " + detail.things());
                    helper.assertTrue(detail.panel().equals(List.of(BURNER)) && detail.blocks() > 80,
                            "its panel, and its hull counted; got " + detail.panel() + " " + detail.blocks());
                    final ContraptionHullPayload hull = ContraptionPayloads.hull(mainframe.hostAddress(), seen(helper,
                            mainframe).getFirst(), 0);
                    helper.assertTrue(hull.blocks().length > 200 && hull.kinds().size() >= 5,
                            "its blocks to be turned by hand; got " + hull.blocks().length);
                })
                .thenWaitUntil(() -> helper.assertTrue(value(helper, mainframe, LAMP) == 15,
                        "the rule lights the lamp; it gives " + value(helper, mainframe, LAMP)))
                .thenExecute(() -> ask(helper, mainframe, key[0], ContraptionActPayload.STOP_ALL, "", 0, "", null))
                .thenExecute(() -> helper.assertTrue(value(helper, mainframe, LAMP) == 0
                        && value(helper, mainframe, BURNER) == 0, "Stop all leaves nothing given"))
                .thenExecute(() -> {
                    ask(helper, mainframe, key[0], ContraptionActPayload.NAME_THING, BURNER, 0, "Main burner", null);
                    final ContraptionBook.Entry entry = ContraptionBook.of(helper.getLevel().getServer(),
                            mainframe.networkUuid(), key[0]).orElseThrow();
                    helper.assertTrue(entry.panel().equals(List.of("redstone/main burner"))
                                    && entry.rules().getFirst().subject().equals("redstone/main burner"),
                            "the panel and the rules follow a thing to its new name; got " + entry);
                    MovingStructures.takeAway(ship[0].structure());
                })
                .thenWaitUntil(() -> {
                    final ContraptionsPayload told = told(helper, mainframe, key[0]);
                    helper.assertTrue(told.rows().size() == 1 && !told.rows().getFirst().reached()
                            && told.rows().getFirst().name().equals("North Wind"),
                            "taken away, it is remembered out of reach; got " + told.rows());
                })
                .thenSucceed();
    }

    private static List<ContraptionSight.Seen> seen(final GameTestHelper helper, final MainframeBlockEntity mainframe) {
        return ContraptionSight.of(helper.getLevel(), mainframe.networkUuid());
    }

    private static int value(final GameTestHelper helper, final MainframeBlockEntity mainframe, final String thing) {
        return seen(helper, mainframe).stream().map(one -> one.thing(thing)).filter(one -> one != null)
                .mapToInt(ContraptionSight.Thing::value).findFirst().orElse(-1);
    }

    private static ContraptionsPayload told(final GameTestHelper helper, final MainframeBlockEntity mainframe,
                                            final String key) {
        return ContraptionPayloads.of(helper.getLevel(), mainframe.networkUuid(), mainframe.contraptions(),
                mainframe.hostAddress(), Vec3.atCenterOf(mainframe.getBlockPos()), key);
    }

    private static void ask(final GameTestHelper helper, final MainframeBlockEntity mainframe, final String key,
                            final byte action, final String thing, final int number, final String words,
                            final ContraptionRule rule) {
        ContraptionPayloads.act(helper.getLevel(), mainframe.networkUuid(), new ContraptionActPayload(
                mainframe.hostAddress(), mainframe.hostAddress(), key, action, thing, number, words,
                Optional.ofNullable(rule)), seen(helper, mainframe).stream().filter(one -> one.key().equals(key))
                .findFirst().orElse(null));
    }
}
