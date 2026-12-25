/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests;

import dev.jstech.computers.ai.Architecture;
import dev.jstech.computers.api.ComputersRegisterEvent;
import dev.jstech.computers.api.ai.LanguageModelDef;
import dev.jstech.computers.api.chain.ChipDef;
import dev.jstech.computers.api.chain.FilmFamily;
import dev.jstech.computers.api.chain.MaskFamily;
import dev.jstech.computers.api.chain.MouldFamily;
import dev.jstech.computers.api.chain.WaferStep;
import dev.jstech.computers.api.event.ComputerEvent;
import dev.jstech.computers.api.machine.ComputerBehaviour;
import dev.jstech.computers.api.machine.FileKindDef;
import dev.jstech.computers.api.machine.IComputer;
import dev.jstech.computers.api.machine.IOwnComputer;
import dev.jstech.computers.api.machine.IOwnMainframeModule;
import dev.jstech.computers.api.machine.IProgramWork;
import dev.jstech.computers.api.machine.MainframeModuleBehaviour;
import dev.jstech.computers.api.machine.OwnComputer;
import dev.jstech.computers.api.machine.OwnComputers;
import dev.jstech.computers.api.machine.OwnDevices;
import dev.jstech.computers.api.machine.OwnMainframeModule;
import dev.jstech.computers.api.machine.OwnMonitor;
import dev.jstech.computers.api.machine.OwnPrinter;
import dev.jstech.computers.api.machine.OwnRackUnit;
import dev.jstech.computers.api.machine.OwnScanner;
import dev.jstech.computers.api.network.NetworkResourceDef;
import dev.jstech.computers.api.planner.IPlannerRule;
import dev.jstech.computers.api.planner.PlanCandidate;
import dev.jstech.computers.api.portable.PhoneAppDef;
import dev.jstech.computers.api.shell.IShellCall;
import dev.jstech.computers.api.shell.IShellCommand;
import dev.jstech.computers.api.web.WebAnswer;
import dev.jstech.computers.block.CaseStyle;
import dev.jstech.computers.block.MonitorKind;
import dev.jstech.computers.engine.EngineDef;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.mainframe.MainframeStyle;
import dev.jstech.computers.os.HostScope;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.ProgramKind;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.printer.PrinterModel;
import dev.jstech.computers.program.cli.CommandScope;
import dev.jstech.core.blockentity.IntField;
import dev.jstech.core.content.BlockEntry;
import dev.jstech.core.content.IItemLook;
import dev.jstech.core.content.ItemEntry;
import dev.jstech.core.gui.Tube;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.util.DeclarationError;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;

/**
 * An add-on for J's Computers made with its public API alone, as another mod makes one: a computer, a printer, a
 * scanner, a monitor, a rack unit and a Mainframe module of its own, a program that works on the server and keeps a
 * site, a command, a kind of file, a language model, an architecture, a resource, a phone app, a repository and an
 * engine that plans its own way. What each does is as small as shows it is done.
 */
@TextHolder
public final class TestAddon {

    private static final TextKey PLOTTER_NAME = TextKey.of("jstests.addon.plotter", "Lab Plotter");
    private static final TextKey COUNTER_SAYS = TextKey.of("jstests.addon.counter_unit", "Counts the rack's ticks");
    private static final TextKey MANA_NAME = TextKey.of("jstests.addon.mana", "Mana");
    private static final TextKey LAB_FILE = TextKey.of("jstests.addon.lab_file", "Lab notes");
    private static final TextKey PROBE_SUMMARY = TextKey.of("jstests.addon.probe", "Says what the lab probe sees");

    /** The program the add-on's work, site and command come with. */
    public static final ResourceLocation PROBE = id("lab_probe");
    /** Another program, whose package goes by the path of the probe's id, as a window and its terminal twin may. */
    public static final ResourceLocation PROBE_GLASS = id("lab_probe_glass");
    public static final ResourceLocation MODEL = id("babble");
    public static final ResourceLocation MANA = id("mana");
    public static final ResourceLocation PHONE_APP = id("lab_pocket");
    /** The engine whose planner prefers the plan with the most steps, which no other engine would. */
    public static final ResourceLocation ENGINE = id("lab_engine");
    /** The system the add-on's repository is of, which no mod ships: the mirrors list it all the same. */
    public static final ResourceLocation SYSTEM = id("lab_os");
    public static final String REPOSITORY = "lab";
    /** The command the probe comes with. */
    public static final String COMMAND = "labprobe";
    public static final String ARCHITECTURE = "jstests:perceiver";
    /** What the probe holds of its computer's memory, in megabytes. */
    public static final int PROBE_MB = 3;
    public static final int COUNTER_WATTS = 120;
    public static final int COUNTER_COOLS = 450;

    public static final BlockEntry<? extends Block> COMPUTER = OwnComputers.block(TestSounds.CONTENT, "lab_computer",
                    new OwnComputer(HardwareEra.STANDARD, CaseStyle.NEUTRAL, HostScope.PERSONAL_COMPUTER, null,
                            LabBehaviour::new))
            .named("Test Lab Computer").tab(TestItems.ITEMS).register();
    public static final BlockEntry<? extends Block> PRINTER = OwnDevices.printer(TestSounds.CONTENT, "lab_plotter",
                    new OwnPrinter(HardwareEra.STANDARD, PrinterModel.Sheet.PLAIN, PrinterModel.Ink.CLEAN, 12,
                            "plotter", PLOTTER_NAME, null))
            .named("Test Lab Plotter").tab(TestItems.ITEMS).register();
    public static final BlockEntry<? extends Block> SCANNER = OwnDevices.scanner(TestSounds.CONTENT, "lab_scanner",
                    new OwnScanner(HardwareEra.STANDARD, 7, null))
            .named("Test Lab Scanner").tab(TestItems.ITEMS).register();
    public static final BlockEntry<? extends Block> MONITOR = OwnDevices.monitor(TestSounds.CONTENT, "lab_monitor",
                    new OwnMonitor(HardwareEra.STANDARD, Tube.GREEN, MonitorKind.Build.PANEL, MonitorKind.Rim.EXA,
                            new OwnMonitor.Area(3, 3, 61, 42), new OwnMonitor.Area(53, 52, 58, 57)))
            .named("Test Lab Monitor").tab(TestItems.ITEMS).register();
    public static final ItemEntry<? extends Item> COUNTER = OwnDevices.rackUnit(TestSounds.CONTENT, "lab_counter",
                    new OwnRackUnit(HardwareEra.STANDARD, OwnRackUnit.Face.TRAYS, COUNTER_WATTS, COUNTER_COOLS, true,
                            COUNTER_SAYS, seat -> seen(seat.level(), seat.rack()).add("unit " + seat.row() + " "
                                    + (seat.on() ? "on" : "off") + " with " + seat.computers().size())))
            .named("Test Lab Counter").look(IItemLook.parent("minecraft:item/clock")).tab(TestItems.ITEMS).register();
    /** Drawn from a module of J's Computers' own, so the test mod needs no art of a module. */
    public static final BlockEntry<? extends Block> MODULE = OwnDevices.mainframeModule(TestSounds.CONTENT,
                    "lab_module", new OwnMainframeModule(MainframeStyle.STANDARD,
                            ResourceLocation.fromNamespaceAndPath("jsc", "standard_storage_module"), LabModule::new))
            .named("Test Lab Module").tab(TestItems.ITEMS).register();

    /* What the add-on makes on the chain, each a thing of the game no recipe of the chain takes, so it needs no art. */
    public static final Item MOULD = Items.DISC_FRAGMENT_5;
    public static final Item MOULDED = Items.PRIZE_POTTERY_SHERD;
    public static final Item FILM = Items.EXPLORER_POTTERY_SHERD;
    public static final Item CHIP_MASK = Items.ANGLER_POTTERY_SHERD;
    public static final Item CHIP = Items.ARCHER_POTTERY_SHERD;
    public static final Map<WaferStep, ItemLike> WAFERS = Map.of(
            WaferStep.EXPOSED, Items.ARMS_UP_POTTERY_SHERD, WaferStep.ETCHED, Items.BLADE_POTTERY_SHERD,
            WaferStep.DOPED, Items.BREWER_POTTERY_SHERD, WaferStep.FINISHED, Items.BURN_POTTERY_SHERD);

    /* What the add-on saw happen at each place, for the tests to read: what its work did, and the events it heard. */
    private static final Map<String, List<String>> SEEN = new ConcurrentHashMap<>();
    /* What refused a second program of a path another mod's has, as the game loaded. */
    private static volatile String refused = "";

    private TestAddon() {
    }

    /** Declares the blocks and the item, and the computer's entry; from the mod's constructor. */
    public static void declare(final IEventBus modEventBus) {
        modEventBus.addListener(ComputersRegisterEvent.class, event -> event.ownComputer(COMPUTER.get()));
    }

    /** Declares everything else, which a player's game has no use for; from the mod's constructor. */
    public static void register(final IEventBus modEventBus) {
        modEventBus.addListener(ComputersRegisterEvent.class, TestAddon::programs);
        modEventBus.addListener(ComputersRegisterEvent.class, TestAddon::kinds);
        NeoForge.EVENT_BUS.addListener(ComputerEvent.TurnedOn.class, event -> heard(event, "on"));
        NeoForge.EVENT_BUS.addListener(ComputerEvent.TurnedOff.class, event -> heard(event, "off"));
        NeoForge.EVENT_BUS.addListener(ComputerEvent.SystemStarted.class, event -> heard(event, "started"));
        NeoForge.EVENT_BUS.addListener(ComputerEvent.ProgramInstalled.class,
                event -> heard(event, "installed " + event.program()));
        NeoForge.EVENT_BUS.addListener(ComputerEvent.ProgramRemoved.class,
                event -> heard(event, "removed " + event.program()));
        NeoForge.EVENT_BUS.addListener(ComputerEvent.ProgramOpened.class,
                event -> heard(event, "opened " + event.program()));
        NeoForge.EVENT_BUS.addListener(ComputerEvent.ProgramClosed.class,
                event -> heard(event, "closed " + event.program()));
        NeoForge.EVENT_BUS.addListener(ComputerEvent.FileChanged.class,
                event -> heard(event, (event.gone() ? "gone " : "changed ") + event.path()));
    }

    /** What the add-on saw happen at that place of the level, in order. */
    public static List<String> seen(final ServerLevel level, final BlockPos at) {
        return seen(IHostAddress.of(at), level);
    }

    /** What refused the program whose path another mod's program has, as the game loaded. */
    public static String refused() {
        return refused;
    }

    private static List<String> seen(final IHostAddress at, final ServerLevel level) {
        return SEEN.computeIfAbsent(level.dimension().location() + " " + at,
                any -> Collections.synchronizedList(new ArrayList<>()));
    }

    private static void heard(final ComputerEvent event, final String what) {
        seen(event.computer().address(), event.computer().level()).add(what);
    }

    private static void programs(final ComputersRegisterEvent event) {
        event.program(ProgramSpec.of(PROBE, COMMAND, false, EnumSet.allOf(Platform.class), 1, ProgramKind.APP, 0,
                HostScope.ANY).named("Lab Probe").described("Counts what the lab does."));
        event.program(ProgramSpec.of(PROBE_GLASS, PROBE.getPath(), false, EnumSet.allOf(Platform.class), 1,
                ProgramKind.APP, 0, HostScope.ANY).named("Lab Probe Glass").described("Shows what the lab counts."));
        event.work(PROBE, new ProbeWork());
        event.site(PROBE, (computer, question) -> question.path().equals("/lab")
                ? Optional.of(WebAnswer.page("<h1>" + computer.name() + "</h1>" + question.method()))
                : Optional.empty());
        event.shellCommand(new ProbeCommand());
        event.program(ProgramSpec.of(ENGINE, "labengine", false, EnumSet.allOf(Platform.class), 8,
                ProgramKind.NETWORK_ENGINE, 0, HostScope.MAINFRAME).named("Lab Engine")
                .described("Plans a craft with as many steps as it can."));
        event.engine(new EngineDef(ENGINE, "Lab", HardwareEra.SERIES.stream()
                .collect(Collectors.toMap(era -> era, era -> "1.0")), Set.of()), new MostSteps());
        try {
            event.program(ProgramSpec.of(ResourceLocation.fromNamespaceAndPath("another", PROBE.getPath()), "other",
                    false, EnumSet.allOf(Platform.class), 1, ProgramKind.APP, 0, HostScope.ANY));
        } catch (final DeclarationError taken) {
            refused = taken.getMessage();
        }
    }

    private static void kinds(final ComputersRegisterEvent event) {
        event.fileKind(new FileKindDef("lab", LAB_FILE, id("textures/item/quantum_cpu.png"), List.of(PROBE)));
        event.architecture(new Architecture(ARCHITECTURE, HardwareEra.STANDARD, Architecture.Role.GENERATES, 500,
                9_800, 65_536L, 65_536L, 1_000_000L, 0));
        event.languageModel(new LanguageModelDef(MODEL, "Babble", "symbol:mind", "cyan", 1_000_000_000L, 32_768L, 20L));
        event.resource(new NetworkResourceDef(MANA, MANA_NAME, "mB",
                ResourceLocation.withDefaultNamespace("textures/item/amethyst_shard.png"), (level, at, side) -> null));
        event.phoneApp(new PhoneAppDef(PHONE_APP, "Lab Pocket", "Test Lab", "1.0.0", "Says what the lab counts.", false,
                HardwareEra.STANDARD, 0x2E7D6B, Collections.nCopies(12, "XX........XX"), 900));
        event.mirrorRepository(SYSTEM, REPOSITORY, "Lab packages");
        event.mould(MOULD, MOULDED, MouldFamily.FANS, HardwareEra.STANDARD, Text.literal("Lab fan frame"));
        event.film(FILM, FilmFamily.PHOTOTOOLS, Text.literal("Lab board phototool"));
        event.chip(new ChipDef(id("lab_chip"), MaskFamily.PROCESSORS, HardwareEra.STANDARD,
                Text.literal("Lab processor"), CHIP_MASK, CHIP, WAFERS));
    }

    private static ResourceLocation id(final String path) {
        return ResourceLocation.fromNamespaceAndPath(JsTests.MODID, path);
    }

    /** What the lab computer does besides: it counts its ticks while it is on, and keeps the count. */
    public static final class LabBehaviour extends ComputerBehaviour {

        private final IntField ticks;

        LabBehaviour(final IOwnComputer computer) {
            super(computer);
            this.ticks = computer.fields().integer("LabTicks", 0).save();
        }

        @Override
        public void tick(final ServerLevel level) {
            if (computer().running()) {
                ticks.set(ticks.get() + 1);
            }
        }

        /** How many ticks it has been on for. */
        public int ticks() {
            return ticks.get();
        }
    }

    /** What the lab module does: it takes the clicks of a player's hand, and says it is docked. */
    private static final class LabModule extends MainframeModuleBehaviour {

        LabModule(final IOwnMainframeModule module) {
            super(module);
        }

        @Override
        public void tick(final ServerLevel level) {
            if (module().docked() && seen(level, module().pos()).isEmpty()) {
                seen(level, module().pos()).add("docked on " + module().computer().map(IComputer::machine)
                        .map(HostScope::id).orElse("nothing"));
            }
        }

        @Override
        public boolean used(final ItemStack held, final Player player, final InteractionHand hand) {
            if (module().level() instanceof ServerLevel level) {
                seen(level, module().pos()).add("used");
            }
            return true;
        }

        @Override
        public void spill(final ServerLevel level) {
            seen(level, module().pos()).add("spilled");
        }
    }

    /** The probe's work: it says it ran, once, and holds a little memory. */
    private static final class ProbeWork implements IProgramWork {

        @Override
        public void tick(final IComputer computer) {
            final List<String> seen = seen(computer.address(), computer.level());
            if (!seen.contains("worked")) {
                seen.add("worked");
            }
        }

        @Override
        public int memoryMb(final IComputer computer) {
            return PROBE_MB;
        }
    }

    /**
     * The probe's command: it says its arguments back and how much was piped into it, fails when told to, says where it
     * was typed when asked, and takes the whole terminal when asked for its glass.
     */
    private static final class ProbeCommand implements IShellCommand {

        @Override
        public String name() {
            return COMMAND;
        }

        @Override
        public Text summary() {
            return PROBE_SUMMARY.text();
        }

        @Override
        public CommandScope scope() {
            return CommandScope.everywhere().fromPackage(PROBE.toString());
        }

        @Override
        public void run(final IShellCall call) {
            if ("fail".equals(call.arg(0))) {
                call.out().error("the probe fails as told");
                return;
            }
            if ("glass".equals(call.arg(0))) {
                call.openTerminal(PROBE, call.typed().substring("glass".length()).strip());
                return;
            }
            if ("where".equals(call.arg(0))) {
                call.out().line("at " + call.folder());
                return;
            }
            call.out().line("probe: " + String.join(" ", call.args()) + " (" + call.input().size() + " piped)");
        }
    }

    /** A planner that finds the plan with the most steps the cheapest. */
    private static final class MostSteps implements IPlannerRule {

        @Override
        public ResourceLocation id() {
            return TestAddon.id("most_steps");
        }

        @Override
        public Component name() {
            return Component.literal("Most steps");
        }

        @Override
        public Component description() {
            return Component.literal("The more steps a plan has, the better.");
        }

        @Override
        public void weigh(final PlanCandidate candidate) {
            candidate.addCost(1_000_000L - 1_000L * candidate.steps().size() - candidate.cost(),
                    Component.literal("by its steps"));
        }
    }
}
