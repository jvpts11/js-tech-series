/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.space;

import com.mojang.serialization.JsonOps;
import dev.jstech.core.multiblock.Orientation;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import dev.jstech.space.api.Propellants;
import dev.jstech.space.api.RocketPart;
import dev.jstech.space.api.RocketParts;
import dev.jstech.space.hangar.DesignDestinations;
import dev.jstech.space.hangar.DesignEdits;
import dev.jstech.space.hangar.DesignReport;
import dev.jstech.space.hangar.DesignTexts;
import dev.jstech.space.hangar.HangarBay;
import dev.jstech.space.hangar.HangarBlocks;
import dev.jstech.space.hangar.HangarStructure;
import dev.jstech.space.hangar.HangarTerminalBlockEntity;
import dev.jstech.space.hangar.RocketDesign;
import dev.jstech.space.rocket.RocketBoilOff;
import dev.jstech.space.rocket.RocketStack;
import dev.jstech.space.rocket.RocketStages;
import dev.jstech.space.rocket.SkeletonPropellants;
import dev.jstech.space.rocket.SkeletonRocketParts;
import dev.jstech.space.rocket.StageMath;
import dev.jstech.space.rocket.TankLoad;
import dev.jstech.space.universe.SolarBody;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.space.TestHangars;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The Rocket Design: where a rocket can go from the Overworld and from the Moon and what each destination asks; each
 * stage's delta-v and the thrust against weight as a rocket leaves the ground; what a design lacks, a stage with
 * propellant and no engine, a rocket taller than a hangar builds; the edits of the screen, a part picked up with what
 * is on its far side from the root, set at a node, turned, stretched, boosters hung round it; and the hangar's
 * terminal keeping the design, saving it as a plan, and sending it to the bay only once it is ready, its Rocket Design
 * table finding it.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class RocketDesignGameTests {

    private static final String ARENA = "empty";
    private static final String HANGAR = "rocket_hangar";
    private static final String BATCH = "jsspace_rocket_design";
    private static final double CLOSE = 1e-6;
    /* The hangar's terminal in the arena's middle; its Rocket Design table, as the hangar's pattern draws it. */
    private static final BlockPos TERMINAL = new BlockPos(40, 2, 42);
    private static final int[] TABLE = {24, 0, 2};
    /* A tank's layers that make a rocket taller than a hangar builds. */
    private static final int TOWERING = 100;
    /* The Moon's ground at noon, in kelvin, and an hour, in seconds. */
    private static final double MOON_IN_THE_SUN = 390;
    private static final double HOUR = 3_600;
    private static final ResourceLocation SEA_ENGINE = SkeletonRocketParts.id("sea_level_engine_3");
    private static final ResourceLocation VACUUM_ENGINE = SkeletonRocketParts.id("vacuum_engine_3");
    private static final ResourceLocation TANK = SkeletonRocketParts.id("tank_3");
    private static final ResourceLocation RING = SkeletonRocketParts.id("separation_ring_3");
    private static final ResourceLocation CAPSULE = SkeletonRocketParts.id("capsule_3");
    private static final ResourceLocation LANDER_DESCENT = SkeletonRocketParts.id("lunar_lander_descent");
    private static final ResourceLocation LANDER_ASCENT = SkeletonRocketParts.id("lunar_lander_ascent");

    private RocketDesignGameTests() {
    }

    @GameTest(template = ARENA)
    public static void destinations_sumTheLegsOfEachTrip(final GameTestHelper helper) {
        final List<DesignDestinations.Reach> overworld = DesignDestinations.from(SolarBody.OVERWORLD);
        helper.assertTrue(overworld.size() == 3 && overworld.get(0).world().isEmpty()
                && Math.abs(overworld.get(0).need() - 9_400) < CLOSE
                && Math.abs(need(overworld, SolarBody.MOON) - 15_200) < CLOSE
                && Math.abs(need(overworld, SolarBody.MARS) - 13_000) < CLOSE,
                "from the Overworld: a low orbit 9,400 m/s, the Moon 15,200, Mars 13,000: " + overworld);
        final List<DesignDestinations.Reach> moon = DesignDestinations.from(SolarBody.MOON);
        helper.assertTrue(Math.abs(moon.get(0).need() - 1_700) < CLOSE
                && Math.abs(need(moon, SolarBody.OVERWORLD) - 2_600) < CLOSE,
                "from the Moon: its low orbit 1,700, home 2,600, braking in the Earth's air: " + moon);
        final DesignDestinations.Budget has = new DesignDestinations.Budget(10_000, OptionalDouble.empty());
        helper.assertTrue(Math.abs(overworld.get(1).shortBy(has) - 5_200) < CLOSE
                && overworld.get(0).shortBy(has) == 0 && Math.abs(overworld.get(0).spare(has) - 600) < CLOSE,
                "short by what it lacks, nothing where it reaches");
        helper.succeed();
    }

    /**
     * A lander's stages are kept for its landing and its way back, as its flight computer keeps them: what they have to
     * spare takes no rocket to the Moon whose other stages do not.
     */
    @GameTest(template = ARENA)
    public static void destinations_countALandersStagesForItsLandingAlone(final GameTestHelper helper) {
        final DesignDestinations.Reach moon = DesignDestinations.from(SolarBody.OVERWORLD).get(1);
        helper.assertTrue(moon.world().equals(Optional.of(SolarBody.MOON)) && Math.abs(moon.landing() - 1_700) < CLOSE,
                "1,700 m/s of the Moon's are its landing: " + moon);
        final DesignDestinations.Budget weak = new DesignDestinations.Budget(13_000, OptionalDouble.of(5_000));
        helper.assertTrue(Math.abs(moon.shortBy(weak) - 500) < CLOSE && moon.spare(weak) == 0,
                "500 short of the 13,500 to its orbit, however much the lander has: " + moon.shortBy(weak));
        final DesignDestinations.Budget able = new DesignDestinations.Budget(14_000, OptionalDouble.of(2_000));
        helper.assertTrue(moon.shortBy(able) == 0 && Math.abs(moon.spare(able) - 500) < CLOSE,
                "with both, 500 to spare: " + moon.spare(able));
        final DesignDestinations.Budget heavy = new DesignDestinations.Budget(14_000, OptionalDouble.of(1_000));
        helper.assertTrue(Math.abs(moon.shortBy(heavy) - 700) < CLOSE, "a lander that cannot brake is short too");

        final Map<ResourceLocation, RocketPart> parts = RocketParts.all(helper.getLevel());
        final DesignReport lone = overworld(parts, RocketStack.of(part(LANDER_DESCENT), part(LANDER_ASCENT)));
        helper.assertTrue(lone.budget().landing().isEmpty() && Math.abs(lone.budget().flying() - lone.deltaV()) < CLOSE,
                "sent up alone, a lander flies on all it has: " + lone.budget());
        helper.succeed();
    }

    /**
     * A lander's ascent stage goes home from the Moon with about a tenth to spare, and still does after an hour in the
     * sun there, its cold propellant boiling off all the while.
     */
    @GameTest(template = ARENA)
    public static void ascentStage_goesHomeFromTheMoonWithATenthToSpare(final GameTestHelper helper) {
        final Map<ResourceLocation, RocketPart> parts = RocketParts.all(helper.getLevel());
        final RocketStack stack = RocketStack.of(part(LANDER_ASCENT));
        final double home = need(DesignDestinations.from(SolarBody.MOON), SolarBody.OVERWORLD);
        final double full = StageMath.deltaV(RocketStages.burns(parts, stack).orElseThrow(), 0);
        helper.assertTrue(full > home * 1.08 && full < home * 1.15, "full, it has a tenth over the " + home
                + " m/s home: " + full);
        final RocketPart ascent = parts.get(LANDER_ASCENT);
        final TankLoad tank = TankLoad.filled(SkeletonPropellants.METHALOX, Propellants.get(helper.getLevel(),
                SkeletonPropellants.METHALOX).orElseThrow(), ascent.propellant());
        final TankLoad after = RocketBoilOff.boil(tank, RocketBoilOff.surface(ascent.diameter(), ascent.height()),
                MOON_IN_THE_SUN, HOUR);
        final double left = StageMath.deltaV(RocketStages.burns(parts, stack, Propellants.all(helper.getLevel()),
                Map.of(0, after)).orElseThrow(), 0);
        helper.assertTrue(left < full && left > home, "after an hour's boil-off it still gets home: " + left);
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void report_givesEachStagesDeltaVAndTheLiftOff(final GameTestHelper helper) {
        final Map<ResourceLocation, RocketPart> parts = RocketParts.all(helper.getLevel());
        final RocketStack stack = two();
        final DesignReport report = DesignReport.of(parts, stack, 1, 1, Optional.of(SolarBody.OVERWORLD),
                Optional.empty());
        final List<StageMath.Burn> burns = RocketStages.burns(parts, stack).orElseThrow();
        helper.assertTrue(report.stages().size() == 2 && report.stages().get(0).engine().orElseThrow()
                .equals(SEA_ENGINE) && report.stages().get(1).engine().orElseThrow().equals(VACUUM_ENGINE),
                "two stages, each with its engine: " + report.stages());
        final double first = StageMath.deltaV(burns.get(0), 0);
        final double second = StageMath.deltaV(burns.get(1), 0);
        helper.assertTrue(Math.abs(report.stages().get(0).deltaV() - first) < CLOSE
                && Math.abs(report.stages().get(1).deltaV() - second) < CLOSE
                && Math.abs(report.deltaV() - first - second) < CLOSE,
                "each burn at its vacuum delta-v, as its flight counts it, summed: " + report.deltaV());
        helper.assertTrue(Math.abs(report.liftOff() - StageMath.thrustToWeight(burns.get(0), 1, 1)) < CLOSE
                && report.liftOff() > 1, "it leaves the Overworld: " + report.liftOff());
        helper.assertTrue(report.height() == RocketStages.height(parts, stack) && report.width() == 3
                && report.seats() == 1, "its height, its width, its seat");
        helper.assertTrue(report.ready() && says(report, DesignTexts.SEAT_ONE) && says(report, DesignTexts.SHIELD)
                && says(report, DesignTexts.TANKS), "ready, its crew, its heat shield and its tanks said: "
                + report.checks());
        final DesignReport moon = DesignReport.of(parts, stack, 0.165, 0, Optional.of(SolarBody.MOON),
                Optional.empty());
        helper.assertTrue(moon.liftOff() > report.liftOff() * 5, "it leaps off the Moon: " + moon.liftOff());
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void report_saysWhatADesignLacks(final GameTestHelper helper) {
        final Map<ResourceLocation, RocketPart> parts = RocketParts.all(helper.getLevel());
        final RocketStack noEngine = RocketStack.of(part(SEA_ENGINE), new RocketStack.Part(TANK, 3), part(RING),
                new RocketStack.Part(TANK, 2), part(CAPSULE));
        final DesignReport report = DesignReport.of(parts, noEngine, 1, 1, Optional.of(SolarBody.OVERWORLD),
                Optional.empty());
        helper.assertTrue(!report.ready() && says(report, DesignTexts.NO_ENGINE)
                && report.checks().get(0).severity() == DesignReport.Severity.FAULT,
                "its second stage has propellant and no engine: not ready, said first: " + report.checks());
        final DesignReport bare = DesignReport.of(parts, RocketStack.of(part(SEA_ENGINE), part(CAPSULE)), 1, 1,
                Optional.of(SolarBody.OVERWORLD), Optional.empty());
        helper.assertTrue(!bare.ready() && says(bare, DesignTexts.NO_PROPELLANT), "an engine with nothing to burn");
        final DesignReport empty = DesignReport.of(parts, new RocketStack(List.of()), 1, 1, Optional.empty(),
                Optional.empty());
        helper.assertTrue(!empty.ready() && says(empty, DesignTexts.NO_PARTS) && empty.destinations().isEmpty(),
                "no parts yet, and no routes from a world that is not the Solar System's");
        final HangarBay bay = new HangarBay(new BlockPos(0, 0, 0), new BlockPos(28, 107, 36), Direction.Axis.X,
                new BlockPos(0, 107, 18), new BlockPos(14, 106, 18));
        final RocketStack towering = RocketStack.of(part(SEA_ENGINE), new RocketStack.Part(TANK, TOWERING),
                part(CAPSULE));
        final DesignReport tall = DesignReport.of(parts, towering, 1, 1, Optional.of(SolarBody.OVERWORLD),
                Optional.of(bay));
        helper.assertTrue(tall.height() > HangarStructure.TALLEST_ROCKET && !tall.ready()
                && says(tall, DesignTexts.TOO_TALL), "taller than the 96 blocks a hangar builds: " + tall.height());
        helper.assertTrue(!says(DesignReport.of(parts, two(), 1, 1, Optional.of(SolarBody.OVERWORLD),
                Optional.of(bay)), DesignTexts.TOO_TALL), "a rocket within them is not");
        final DesignReport crewless = DesignReport.of(parts, RocketStack.of(part(SEA_ENGINE),
                new RocketStack.Part(TANK, 2)), 1, 1, Optional.of(SolarBody.OVERWORLD), Optional.empty());
        helper.assertTrue(!crewless.ready() && says(crewless, DesignTexts.NOTHING_FLIES_IT),
                "with no capsule nor lander, nothing flies it: " + crewless.checks());
        helper.succeed();
    }

    /**
     * A stack out of order is refused, each fault with its reason: an engine not at its stage's foot; a capsule not on
     * top; two capsules; a lander's ascent stage with no descent stage under it; while a lander standing whole, its
     * ascent stage on its descent stage, flies as it is.
     */
    @GameTest(template = ARENA)
    public static void report_refusesAStackOutOfOrderSayingWhy(final GameTestHelper helper) {
        final Map<ResourceLocation, RocketPart> parts = RocketParts.all(helper.getLevel());
        final DesignReport tankUnder = overworld(parts, RocketStack.of(part(TANK), part(SEA_ENGINE), part(CAPSULE)));
        helper.assertTrue(!tankUnder.ready() && says(tankUnder, DesignTexts.ENGINE_NOT_AT_FOOT),
                "an engine over a tank of its stage: " + tankUnder.checks());
        final DesignReport capsuleUnder = overworld(parts, RocketStack.of(part(SEA_ENGINE), part(TANK),
                part(CAPSULE), part(TANK)));
        helper.assertTrue(!capsuleUnder.ready() && says(capsuleUnder, DesignTexts.CAPSULE_NOT_ON_TOP),
                "a tank over the capsule: " + capsuleUnder.checks());
        final DesignReport twice = overworld(parts, RocketStack.of(part(SEA_ENGINE), part(TANK), part(CAPSULE),
                part(CAPSULE)));
        helper.assertTrue(!twice.ready() && says(twice, DesignTexts.CAPSULES), "two capsules: " + twice.checks());
        final DesignReport ascentAlone = overworld(parts, RocketStack.of(part(LANDER_ASCENT)));
        helper.assertTrue(!ascentAlone.ready() && says(ascentAlone, DesignTexts.ASCENT_ALONE),
                "a lander's ascent stage with nothing under it: " + ascentAlone.checks());
        final DesignReport lander = overworld(parts, RocketStack.of(part(LANDER_DESCENT), part(LANDER_ASCENT)));
        helper.assertTrue(!says(lander, DesignTexts.ENGINE_NOT_AT_FOOT) && !says(lander, DesignTexts.ASCENT_ALONE)
                && !says(lander, DesignTexts.LANDER_NOT_ON_TOP) && !says(lander, DesignTexts.NOTHING_FLIES_IT),
                "a lander whole, its ascent stage on its descent stage, stands in order: " + lander.checks());
        helper.assertTrue(!says(overworld(parts, two()), DesignTexts.ENGINE_NOT_AT_FOOT)
                && overworld(parts, two()).ready(), "and two stages, each its engine at its foot, are ready");
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void edits_pickTheFarSideOfTheRootAndSetPartsAtNodes(final GameTestHelper helper) {
        final RocketStack stack = RocketStack.of(part(SEA_ENGINE), part(TANK), part(RING), part(CAPSULE));
        final DesignEdits.Picked above = DesignEdits.pick(stack, 2, 0);
        helper.assertTrue(above.left().sections().size() == 2 && above.taken().size() == 2
                && above.taken().get(0).part().id().equals(RING) && above.root() == 0,
                "over the root, a part takes those above it");
        final DesignEdits.Picked under = DesignEdits.pick(stack, 1, 3);
        helper.assertTrue(under.taken().size() == 2 && under.taken().get(1).part().id().equals(TANK)
                && under.left().sections().get(0).part().id().equals(RING) && under.root() == 1,
                "under the root, a part takes those under it, the root moving down with what is left");
        final DesignEdits.Picked whole = DesignEdits.pick(stack, 0, 0);
        helper.assertTrue(whole.left().sections().isEmpty() && whole.taken().size() == 4, "the root takes all");
        final RocketStack back = DesignEdits.insert(above.left(), 2, above.taken());
        helper.assertTrue(back.equals(stack), "set back at the top node, the rocket is as it was");
        final RocketStack under2 = DesignEdits.insert(stack, 0, part(TANK));
        helper.assertTrue(under2.sections().size() == 5 && under2.sections().get(0).part().id().equals(TANK)
                && DesignEdits.nodes(stack) == 5, "a part set at the bottom node stands under the rest");
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void edits_turnStretchAndHangBoosters(final GameTestHelper helper) {
        RocketStack stack = RocketStack.of(part(SEA_ENGINE), part(TANK), part(CAPSULE));
        for (int i = 0; i < 5; i++) {
            stack = DesignEdits.turn(stack, 2);
        }
        helper.assertTrue(stack.sections().get(2).part().turns() == 1, "five quarter turns are one");
        helper.assertTrue(DesignEdits.stretch(stack, 1, 6).sections().get(1).part().layers() == 6
                && DesignEdits.stretch(stack, 1, 0).sections().get(1).part().layers() == 1
                && DesignEdits.stretch(stack, 1, 1_000).sections().get(1).part().layers() == DesignEdits.MOST_LAYERS,
                "a tank built 6 tall, never under one layer nor over the most");
        final RocketStack hung = DesignEdits.hang(stack, 1, part(TANK), 4);
        helper.assertTrue(hung.sections().get(1).boosters().size() == 4, "the mirror hangs four round it");
        final RocketStack taller = DesignEdits.hang(hung, 1, part(SEA_ENGINE), 1);
        helper.assertTrue(taller.sections().get(1).boosters().stream().allMatch(booster -> booster.size() == 2
                && booster.get(1).id().equals(SEA_ENGINE)), "a segment stacks on each of them");
        helper.assertTrue(DesignEdits.unhang(taller, 1).sections().get(1).boosters().isEmpty(), "and they come off");
        final RocketStack.Part turned = new RocketStack.Part(CAPSULE, 1, 3);
        helper.assertTrue(RocketStack.Part.CODEC.parse(JsonOps.INSTANCE, RocketStack.Part.CODEC.encodeStart(
                JsonOps.INSTANCE, turned).getOrThrow()).getOrThrow().equals(turned),
                "a part keeps its turns when written down");
        helper.succeed();
    }

    @GameTest(template = HANGAR, batch = BATCH, timeoutTicks = 400)
    public static void terminal_keepsTheDesignSavesItAndSendsItWhenReady(final GameTestHelper helper) {
        final ServerLevel level = helper.getLevel();
        final BlockPos at = TestHangars.build(level, helper.absolutePos(TERMINAL), Orientation.NORTH);
        helper.startSequence()
                .thenWaitUntil(() -> helper.assertTrue(((HangarTerminalBlockEntity) level.getBlockEntity(at))
                        .formed(), "the hangar forms"))
                .thenExecute(() -> keepsAndSends(helper, (HangarTerminalBlockEntity) level.getBlockEntity(at)))
                .thenSucceed();
    }

    /* The terminal keeps the design on its screen, saves it as a plan and sends it to the bay once it is ready. */
    private static void keepsAndSends(final GameTestHelper helper, final HangarTerminalBlockEntity terminal) {
        final RocketDesign lacking = new RocketDesign("LACKING", RocketStack.of(part(TANK), part(CAPSULE)));
        terminal.design(lacking);
        helper.assertTrue(terminal.design().equals(lacking), "it keeps the design on its screen");
        helper.assertTrue(!terminal.confirm() && terminal.plan().isEmpty(), "one that is not ready is not sent");
        final RocketDesign unknown = new RocketDesign("UNKNOWN", RocketStack.of(part(SkeletonRocketParts.id(
                "no_such_part"))));
        terminal.design(unknown);
        helper.assertTrue(terminal.design().equals(lacking), "nor kept, one of a part the world does not know");
        final RocketDesign ready = new RocketDesign("ORBITAL I", RocketStack.of(part(SEA_ENGINE),
                new RocketStack.Part(TANK, 3), part(CAPSULE)));
        terminal.design(ready);
        terminal.save();
        terminal.design(ready.with(RocketStack.of(part(SEA_ENGINE), new RocketStack.Part(TANK, 2), part(CAPSULE))));
        terminal.save();
        helper.assertTrue(terminal.plans().size() == 1 && terminal.plans().get(0).stack().sections().get(1).part()
                .layers() == 2, "saved again under its name, its plan is the latest");
        terminal.design(ready);
        helper.assertTrue(terminal.confirm() && terminal.plan().orElseThrow().equals(ready)
                && terminal.plans().get(0).equals(ready), "a ready design is sent to the bay, and kept as a plan");
        terminal.delete(0);
        helper.assertTrue(terminal.plans().isEmpty() && terminal.plan().isPresent(),
                "a plan deleted, the one in the bay stays");
        final BlockPos table = TestHangars.at(terminal.getBlockPos(), Orientation.NORTH, TABLE[0], TABLE[1],
                TABLE[2]);
        helper.assertTrue(helper.getLevel().getBlockState(table).is(HangarBlocks.DESIGN_TABLE.get())
                && HangarTerminalBlockEntity.holding(helper.getLevel(), table).filter(found -> found == terminal)
                .isPresent(), "its Rocket Design table finds its terminal");
        helper.assertTrue(HangarTerminalBlockEntity.holding(helper.getLevel(), helper.absolutePos(new BlockPos(1, 2,
                1))).isEmpty(), "and a place outside the hangar finds none");
    }

    /* A rocket of two stages: a sea-level engine and its tank, the ring, a vacuum engine, its tank, the capsule. */
    private static RocketStack two() {
        return RocketStack.of(part(SEA_ENGINE), new RocketStack.Part(TANK, 6), part(RING), part(VACUUM_ENGINE),
                new RocketStack.Part(TANK, 3), part(CAPSULE));
    }

    private static RocketStack.Part part(final ResourceLocation id) {
        return new RocketStack.Part(id, 1);
    }

    /* The report of {@code stack} leaving the Overworld, in no hangar. */
    private static DesignReport overworld(final Map<ResourceLocation, RocketPart> parts, final RocketStack stack) {
        return DesignReport.of(parts, stack, 1, 1, Optional.of(SolarBody.OVERWORLD), Optional.empty());
    }

    private static double need(final List<DesignDestinations.Reach> reaches, final SolarBody world) {
        return reaches.stream().filter(reach -> reach.world().filter(body -> body == world).isPresent()).findFirst()
                .orElseThrow().need();
    }

    private static boolean says(final DesignReport report, final TextKey key) {
        return report.checks().stream().map(DesignReport.Check::text).anyMatch(text -> text
                instanceof Text.Translated translated && translated.key().equals(key));
    }

}
