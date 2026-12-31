/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests;

import com.mojang.logging.LogUtils;
import dev.jstech.computers.api.JsComputersApi;
import dev.jstech.core.registry.StableNamespaces;
import dev.jstech.testkit.client.ClientTestRunner;
import dev.jstech.testkit.gametest.Arenas;
import dev.jstech.tests.testkit.ChunkLoadWatch;
import dev.jstech.tests.testkit.TestSettings;
import dev.jstech.tests.testkit.TestShowcaseSettings;
import dev.jstech.tests.testkit.TestStates;
import dev.jstech.tests.testkit.ToyLanguage;
import dev.jstech.tests.testkit.computers.TestComponents;
import dev.jstech.tests.testkit.computers.TestDesktopPrograms;
import dev.jstech.tests.testkit.computers.TestEngines;
import dev.jstech.tests.testkit.computers.TestFetchCommand;
import dev.jstech.tests.testkit.computers.TestPlanner;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.gametest.GameTestHooks;
import org.slf4j.Logger;

/**
 * The test mod of the J's Tech Series: a development tool, never published and never to be installed. It
 * carries the GameTests, the client tests and the test kit for every mod, so a test may span several mods
 * and no shipped jar holds test code. It adds nothing to the game.
 */
@Mod(JsTests.MODID)
public final class JsTests {

    public static final String MODID = "jstests";

    public static final Logger LOGGER = LogUtils.getLogger();

    public JsTests(final IEventBus modEventBus, final ModContainer modContainer) {
        LOGGER.warn("J's Tech Series Tests {} loaded. This is a development-only test mod: it is not part of the"
                + " series, adds nothing to the game and must not be installed.", modContainer.getModInfo().getVersion());
        // The test mod's data is no experiment, as a mod of the series' is: its moon opens a world with no warning.
        StableNamespaces.declare(MODID);
        /*
         * The arenas the GameTests run in, made in code: the box the correctness tests run in, a large one for the
         * benchmarks that build a physically huge network, and the room a structure flying up has under the ceiling.
         */
        Arenas.declare(MODID, "empty", 9, 6, 9);
        Arenas.declare(MODID, "bench", 48, 8, 48);
        // Room for two WAN Gateway Computers a long-distance line apart, each with its own place's machines.
        Arenas.declare(MODID, "wan", 16, 6, 16);
        // Room for a small airship over the network on the ground.
        Arenas.declare(MODID, "airship", 10, 14, 18);
        Arenas.declare(MODID, "tall", 12, 32, 12);
        // A deep floor for caves, pits and lava tubes to be hollowed under, with their reach round them.
        Arenas.declare(MODID, "cavern", 41, 24, 41);
        /*
         * A Rocket Hangar, its terminal in the middle so all it watches is in the arena whichever way it is turned,
         * with room past its door for the crawler to roll its tallest rocket out.
         */
        Arenas.declare(MODID, "rocket_hangar", 80, 114, 80);
        // A crawlerway long enough for a crawler-transporter to go along with a launcher on it.
        Arenas.declare(MODID, "crawlerway", 44, 10, 15);
        // A Small Shipyard dug into its ground, with room round it for its crane and its floodlights.
        Arenas.declare(MODID, "shipyard", 26, 20, 30);
        // The same dock turned a quarter, its length across.
        Arenas.declare(MODID, "shipyard_turned", 30, 20, 26);
        // Room for the largest of the abandoned buildings, the datacenter, and the radio station's mast.
        Arenas.declare(MODID, "abandoned", 40, 28, 32);
        // The datacenter turned any way, as the world turns it.
        Arenas.declare(MODID, "abandoned_turned", 40, 14, 40);
        // The Hyperscale Datacenter's campus, and a whole Networked Village up to the lamp of its mast.
        Arenas.declare(MODID, "campus", 98, 13, 66);
        Arenas.declare(MODID, "village", 86, 31, 58);
        // A ship landing pad with a block round it, and a runway's stretch from its beacon, as high as its headroom.
        Arenas.declare(MODID, "ship_pad", 31, 13, 31);
        Arenas.declare(MODID, "runway", 15, 9, 70);
        // Earth for any multiblock of J's Space to be built on from a projector, as tall as the propellant depot; and
        // the launch pad's, its trench dug into it, with a crawlerway before the pad for a crawler to bring a launcher.
        Arenas.declare(MODID, "space_build", 41, 24, 37);
        Arenas.declare(MODID, "launch_pad", 51, 24, 37);
        // The sounds the tests play through the series' sound system, on files the game already has.
        TestBlocks.declare();
        // A thruster, a wheel, a burner, a light block, a levitator and a magnet, to prove the structures' physics.
        TestPhysics.declare();
        // A decoupler, a clamp, tools and seats, for what moving structures do aboard.
        TestAboard.declare();
        // A kiln and a mixer that work in a few ticks, for the autocraft tests to run real recipes through.
        TestMachines.declare();
        // A furnace of several blocks whose casing has ports, to prove the Core's multiblocks.
        TestMultiblocks.declare();
        // A vein and a structure that generate nowhere, and a small moon, to prove the Core's world generation.
        TestWorldGen.declare();
        // A press of two inputs, two outputs, two tanks and an upgrade slot, to prove the Core's machines.
        TestPress.declare();
        // A transmitter, a receiver, a relay and a light sensor, to prove the Core's redstone and signals.
        TestRadios.declare();
        // A machine on the whole machine kit, with energy of a class and tanks of gas, and a repair kit.
        TestKitMachine.declare();
        // Upgrades of every effect, some with a limit of how many fit in a machine.
        TestUpgrades.declare();
        // Litres of copper and iron, a radiator and a heater, to prove the Core's heat.
        TestHeat.declare();
        // A cold store whose places a test chills, to prove what deep cold does.
        TestClimate.declare();
        // A machine that makes heat and a thermocouple, to prove the machines' heat and its readings.
        TestHotMachine.declare();
        // Shafts, gears, a gearbox, a crank, a load, a motor and a dynamo, to prove the Core's mechanical power.
        TestMechanical.declare();
        // A tank of any size the player builds block by block, to prove multiblocks that form in the world.
        TestStructures.declare();
        // A battery of brick ovens declared as J's Industrial declares its multiblocks, to prove its rules.
        TestOvenBattery.declare();
        // A transformer and a battery on J's Industrial's energy contract.
        TestIndustrialEnergy.declare();
        // A tank, a gas vessel, two pumps and J's Core's valves, on J's Industrial's fluid contract.
        TestFluidMachines.declare();
        // A press with an air port and a station of the pneumatic post, on J's Industrial's compressed air.
        TestPneumatics.declare();
        // A pick that says what J's Industrial's prospecting pick and portable scanner say.
        TestProspecting.declare();
        // Suits open and sealed, modules of each rule and a sword, on J's Industrial's modules and tool kinds.
        TestIndustrialGear.declare();
        // Robots that walk, fly and swim, a bolt, a slug and two creatures, to prove the Core's entities.
        TestEntities.declare();
        // A helmet that takes modules, two modules and a robots' charging station.
        TestModules.declare(modEventBus);
        // A van, a trailer, a drone, a boat, their parts and fuels and a fuel pump, to prove the Core's vehicles.
        TestVehicles.declare(modEventBus);
        // A drill, a pick that heats, a chainsaw, an air shovel, a railgun, a wand, a multitool with its modules, a
        // hammer and a magnet, to prove the Core's tools.
        TestTools.declare();
        // Binoculars, two scenes and a screen that shows a camera, to prove the Core's camera.
        TestCameras.declare();
        // A pump's panel whose screen answers the crosshair, to prove the Core's screens in the world.
        TestTouchPanel.declare();
        // Items that hold everything an item can, to prove the Core's items with state.
        TestItems.declare();
        // Two fuses, to prove the Core's protection slot.
        TestFuses.declare();
        // A kind of part declared the Core's way, its item and its plate's model.
        TestParts.declare();
        // Conveyors of every drive and end, to prove the Core's conveyors.
        TestConveyors.declare();
        // A reactor the network reads and an accelerator it gives work to, members through the Core alone.
        TestNetworkMembers.declare(modEventBus);
        // An era between two of the series', an axis, milestones and knowledge, to prove the Core's progression.
        TestProgression.declare();
        // A world of its own with a generator and two modifiers, to prove J's Space's world model.
        TestSpaceWorlds.declare();
        // A pressure suit of the game's iron armour, to prove J's Space's life support before its own suits stand.
        TestSpaceSuits.declare();
        // A kind of data and discoveries, one locked behind another, to prove the Core's research.
        TestResearch.declare();
        // Discoveries for J's Industrial's research computer to work.
        TestCrcResearch.declare();
        // A corrosive liquid and a hot gas, to prove the Core's fluids and pipes.
        TestFluids.declare();
        // Materials in every form and ores in several rocks, to prove the Core's catalogue and the art it draws.
        TestMaterials.declare();
        // A frame of every wood, a tile of every stone and a casing of every metal, to prove the Core's variants.
        TestVariants.declare();
        // The game's stonecutting and a list of fuels declared for the recipe viewers, kinds that are no machine's.
        TestRecipeViews.declare();
        // Large values sent either way, in pieces.
        TestBigPayloads.declare();
        // A registry datapacks fill and notes read from datapack files, both sent to the players.
        TestData.declare();
        // A chapter and a manual, with an entry of every kind of block, to prove the Core's manuals.
        TestGuide.declare();
        // A font made from a TrueType file, to prove the Core's fonts read from outlines.
        TestFonts.declare();
        // A press, a crate, a walker and a helmet drawn with the Core's models, from files of four formats.
        TestModels.declare();
        TestRockets.declare();
        TestShips.declare();
        // Blocks a resource pack in the test mod draws with connected textures, in both formats packs write.
        TestConnected.declare();
        // An alarm lamp, a powered lamp, a floodlight, a beam and a lamp that breaks, to prove the lighting kit.
        TestLights.declare();
        // A landmark, a layer of map markers, a lore and a seal that opens only to a team that knows it.
        TestPlaces.declare();
        // Generation for old chunks, changes of the surface, a storm and fields over the chunks.
        TestWorldChanges.declare();
        // An acid rain and a storm of lightning, the weathers the sky kit is tried with.
        TestSkies.declare();
        // A hazard of the test mod's own and a contamination of the land, to prove the Core's hazard kit.
        TestHazards.declare();
        TestSounds.CONTENT.register(modEventBus);
        // A copy of an item that a modpack's list takes out of the game, to prove the Core leaves it unmade.
        TestRemovedCopy.register(modEventBus);
        // A cable that never shares a block, to show the shared block refusing it company.
        TestCableTypes.register(modEventBus);
        // An energy of the test mod's own with four classes and a unit, to prove the Core's energy kit.
        TestEnergies.register(modEventBus);
        // A state of every scope, on both sides, since the client tests watch them arrive.
        TestStates.register();
        // Two kinds of component for programs' windows, the way another mod adds them, on both sides.
        TestComponents.register(modEventBus);
        // A capability, a part offering it and a screen's call of the test mod's own, to prove the Core's toolkit.
        TestToolkit.register(modEventBus);
        // A menu whose screen is declared in a file, to prove screens as data, values bound by name and styles.
        TestScreens.register(modEventBus);
        // A player's settings with every kind of control, which the settings screen's tests open.
        TestShowcaseSettings.register(modEventBus, modContainer);
        // Parts and a small computer of the test era, declared the way another mod declares its hardware.
        TestHardware.register(modEventBus);
        // An add-on for J's Computers made on its public API alone: a computer and devices of its own, among more.
        TestAddon.declare(modEventBus);
        if (GameTestHooks.isGametestServer()) {
            /*
             * The language API's tests need a language that is not the series' own, and languages are only taken
             * while the game loads; a client run stays as a player sees it.
             */
            JsComputersApi.languages().register(new ToyLanguage());
            // A world's settings file in every format, where the settings tests can read and write them.
            TestSettings.register(modEventBus, modContainer);
            // A permission held only inside a claim, to see the place's contexts reach a permission's rule.
            TestPermissions.register();
        }
        if (GameTestHooks.isGametestServer() || Boolean.getBoolean(ClientTestRunner.PROPERTY)) {
            /*
             * An engine another mod brings, so a Mainframe can be swapped onto one that is not the series' own: on
             * the GameTest server, and in the client tests that replace an engine from the Network Manager.
             */
            TestEngines.register(modEventBus);
            // A rule, a hint, a statistic and a note added to NextgreIQL's planner the way another mod adds them.
            TestPlanner.register(modEventBus);
            // A command that holds the terminal for a while, added the way another mod adds one.
            TestFetchCommand.register();
            // A program with a window of its own that draws a picture, the way another mod adds one.
            TestDesktopPrograms.register(modEventBus);
            // The programs, the kinds of things and the engine of the add-on made on the public API.
            TestAddon.register(modEventBus);
            // Any chunk the series' code loads by reading it is reported with the line that read it.
            ChunkLoadWatch.register();
            // The Core's systems a player's game has off, on, so the tests of each watch it at work.
            TestedSystems.register(modEventBus);
        }
    }
}
