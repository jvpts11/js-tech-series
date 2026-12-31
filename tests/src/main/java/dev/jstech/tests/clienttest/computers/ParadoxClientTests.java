/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.client.os.DesktopScreen;
import dev.jstech.computers.client.os.ParadoxApp;
import dev.jstech.computers.diagram.Drawing;
import dev.jstech.computers.diagram.Drawing.Line;
import dev.jstech.computers.diagram.Drawing.Shape;
import dev.jstech.computers.diagram.automation.AutomationJobs;
import dev.jstech.computers.diagram.network.NetworkDrawing;
import dev.jstech.computers.diagram.plan.PlanShapes;
import dev.jstech.computers.engine.NetworkEngines;
import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.program.IqlEngine;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.iql.IqlDefinition;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * Visual Paradox as a player uses it: a plan worked out, compared and sent; a database drawn and made on the server;
 * automation tried and turned into jobs; a program's classes read and written back; and a network and its server room
 * read from what stands, with a cable cut and a rack that gets too hot.
 */
public final class ParadoxClientTests {

    private static final int SETTLE = 4;
    private static final int SCREEN_WAIT = 160;
    private static final int BOOT_WAIT = 1_200;
    private static final BlockPos COMPUTER = new BlockPos(5, 2, 3);
    private static final BlockPos COMPUTER_CABLE = new BlockPos(4, 2, 3);
    private static final BlockPos MONITOR = new BlockPos(6, 2, 3);
    private static final BlockPos PLAYER_AT_MONITOR = new BlockPos(8, 2, 3);
    private static final String PARADOX = "jsc:visual_paradox";
    private static final ResourceLocation FRAMES_11 = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
            "frames_11");
    private static final String FOLDER = "progs/Greenhouse";
    private static final String FIELD = """
            using System.*;
            namespace Greenhouse;

            abstract class Field : ITask {
                protected string crop;
                protected int wanted;

                public virtual bool Due() {
                    return Network.Stock().Count(crop) < wanted;
                }

                public abstract void Run();
            }
            """;
    private static final String TASK = """
            namespace Greenhouse;

            interface ITask {
                bool Due();
                void Run();
            }
            """;

    private ParadoxClientTests() {
    }

    /** The first page, a plan with what it takes and lacks, its ways, a free step, and what is sent. */
    @ClientTest(timeoutTicks = 3000)
    public static void paradox_worksAPlanOut(final ClientTestContext ctx) {
        open(ctx, new AtomicReference<>(), new AtomicReference<>())
                .thenScreenshot(6, "paradox-start")
                .then(2, () -> paradox(ctx).openWords(rails().write()))
                .thenWaitUntil(() -> paradox(ctx).words().contains(id(Items.OAK_PLANKS)), SCREEN_WAIT,
                        "the plan to find out what has to be brought", () -> paradox(ctx).words())
                .thenScreenshot(20, "paradox-plan")
                .then(2, () -> paradox(ctx).pickShape(shape(ctx, "Smelt Iron")))
                .thenScreenshot(6, "paradox-step")
                .then(2, () -> ctx.clickDesktop(paradox(ctx).at("tool.ways")))
                .thenScreenshot(6, "paradox-ways")
                .then(2, () -> ctx.clickDesktop(paradox(ctx).at("tool.ways")))
                .then(2, () -> ctx.clickDesktop(paradox(ctx).at("tool.free")))
                .thenScreenshot(6, "paradox-free")
                .then(2, () -> ctx.clickDesktop(paradox(ctx).at("cancel")))
                .then(4, () -> ctx.clickDesktop(paradox(ctx).at("tool.build")))
                .thenScreenshot(30, "paradox-missing")
                .then(2, () -> ctx.key(GLFW.GLFW_KEY_ESCAPE))
                .then(4, () -> ctx.clickDesktop(paradox(ctx).at("tool.send")))
                .thenScreenshot(30, "paradox-send")
                .then(2, () -> ctx.clickDesktop(paradox(ctx).at("cancel")))
                .then(4, () -> ctx.clickDesktop(paradox(ctx).at("tool.live")))
                .thenScreenshot(20, "paradox-live")
                .then(SETTLE, () -> leave(ctx))
                .thenAwaitNoScreen(SCREEN_WAIT);
    }

    /** A thing asked for by its name becomes a goal of a new plan. */
    @ClientTest(timeoutTicks = 3000)
    public static void paradox_startsAPlanFromNothing(final ClientTestContext ctx) {
        open(ctx, new AtomicReference<>(), new AtomicReference<>())
                .then(4, () -> ctx.clickDesktop(paradox(ctx).at("card.0")))
                .then(4, () -> ctx.clickDesktop(paradox(ctx).at("tool.goal")))
                .then(6, () -> type(ctx, "Lantern"))
                .thenScreenshot(4, "paradox-thing")
                .then(2, () -> ctx.key(GLFW.GLFW_KEY_ENTER))
                .thenWaitUntil(() -> paradox(ctx).words().contains(id(Items.LANTERN)), SCREEN_WAIT,
                        "a goal of what was asked for", () -> paradox(ctx).words())
                .thenScreenshot(4, "paradox-goal")
                .then(SETTLE, () -> leave(ctx))
                .thenAwaitNoScreen(SCREEN_WAIT);
    }

    /** A database read from the server, a column added, and only that sent back. */
    @ClientTest(timeoutTicks = 3000)
    public static void paradox_drawsADatabase(final ClientTestContext ctx) {
        final AtomicReference<MainframeBlockEntity> mainframe = new AtomicReference<>();
        open(ctx, mainframe, new AtomicReference<>())
                .then(4, () -> ctx.clickDesktop(paradox(ctx).at("card.1")))
                .then(10, () -> ctx.clickDesktop(paradox(ctx).at("tool.read")))
                .thenWaitUntil(() -> paradox(ctx).words().contains("clients"), SCREEN_WAIT, "the shop's tables",
                        () -> paradox(ctx).words())
                .thenScreenshot(6, "paradox-tables")
                .then(2, () -> paradox(ctx).pickShape(shape(ctx, "clients")))
                .then(4, () -> ctx.clickDesktop(paradox(ctx).at("column.add")))
                .then(4, () -> {
                    type(ctx, "email");
                    ctx.key(GLFW.GLFW_KEY_ENTER);
                })
                .thenWaitUntil(() -> paradox(ctx).words().contains("email"), SCREEN_WAIT, "the column drawn",
                        () -> paradox(ctx).words())
                .thenScreenshot(6, "paradox-column")
                .then(2, () -> ctx.clickDesktop(paradox(ctx).at("send.server")))
                .thenScreenshot(10, "paradox-make")
                .then(2, () -> ctx.clickDesktop(paradox(ctx).at("send")))
                .thenWaitUntilServer(level -> !answer(mainframe.get(), level, "QUERY email FROM shop.clients")
                        .contains("wrong"), SCREEN_WAIT, "the column on the server", level -> answer(mainframe.get(),
                                level, "QUERY email FROM shop.clients"))
                .then(SETTLE, () -> leave(ctx))
                .thenAwaitNoScreen(SCREEN_WAIT);
    }

    /** What would run now lights up, and the drawing becomes jobs of the network. */
    @ClientTest(timeoutTicks = 3000)
    public static void paradox_turnsAutomationIntoJobs(final ClientTestContext ctx) {
        final AtomicReference<MainframeBlockEntity> mainframe = new AtomicReference<>();
        open(ctx, mainframe, new AtomicReference<>())
                .then(2, () -> paradox(ctx).openWords(nightShift().write()))
                .then(30, () -> ctx.clickDesktop(paradox(ctx).at("tool.try")))
                .thenScreenshot(30, "paradox-automation")
                .then(2, () -> ctx.clickDesktop(paradox(ctx).at("send.jobs")))
                .thenWaitUntilServer(level -> jobs(mainframe.get()).containsAll(List.of("rail_low", "iron_out",
                                "new_week")), SCREEN_WAIT, "the three jobs on the network", level ->
                                jobs(mainframe.get()).toString())
                .then(2, () -> paradox(ctx).pickShape(1))
                .thenScreenshot(6, "paradox-when")
                .then(SETTLE, () -> leave(ctx))
                .thenAwaitNoScreen(SCREEN_WAIT);
    }

    /** A program's classes read from its folder, a method added, and the file written with the rest as it was. */
    @ClientTest(timeoutTicks = 3000)
    public static void paradox_drawsAProgramsClasses(final ClientTestContext ctx) {
        final AtomicReference<PersonalComputerBlockEntity> pc = new AtomicReference<>();
        final Drawing drawing = new Drawing(Drawing.Kind.CLASSES, "Greenhouse");
        drawing.choose("folder", FOLDER);
        open(ctx, new AtomicReference<>(), pc)
                .thenServer(2, level -> {
                    DiskFilesystem.mkdirs(pc.get().systemDisk(), FOLDER, FilesystemKind.HIERARCHICAL);
                    source(pc.get(), "Field", FIELD);
                    source(pc.get(), "ITask", TASK);
                })
                .then(4, () -> paradox(ctx).openWords(drawing.write()))
                .thenWaitUntil(() -> shape(ctx, "Field") > 0 && shape(ctx, "ITask") > 0, SCREEN_WAIT,
                        "both types of the project", () -> paradox(ctx).words())
                .then(2, () -> paradox(ctx).pickShape(shape(ctx, "Field")))
                .thenScreenshot(6, "paradox-classes")
                .then(2, () -> ctx.clickDesktop(paradox(ctx).at("see.members")))
                .then(4, () -> ctx.clickDesktop(paradox(ctx).at("add.method")))
                .then(4, () -> {
                    clear(ctx, 20);
                    type(ctx, "public int Missing()");
                    ctx.key(GLFW.GLFW_KEY_ENTER);
                })
                .thenWaitUntil(() -> paradox(ctx).words().contains("Missing"), SCREEN_WAIT, "the method drawn",
                        () -> paradox(ctx).words())
                .thenScreenshot(6, "paradox-members")
                .then(2, () -> ctx.clickDesktop(paradox(ctx).at("tool.write")))
                .thenWaitUntilServer(level -> read(pc.get(), "Field").contains("public int Missing()"), SCREEN_WAIT,
                        "the method in the file", level -> read(pc.get(), "Field"))
                .thenServer(2, level -> ctx.assertTrue(read(pc.get(), "Field")
                        .contains("return Network.Stock().Count(crop) < wanted;"), "what the player wrote stays; got "
                        + read(pc.get(), "Field")))
                .then(SETTLE, () -> leave(ctx))
                .thenAwaitNoScreen(SCREEN_WAIT);
    }

    /** The network as it stands, what falls with one cable of it, and what would keep that on. */
    @ClientTest(timeoutTicks = 3000)
    public static void paradox_cutsACableOfTheNetwork(final ClientTestContext ctx) {
        open(ctx, new AtomicReference<>(), new AtomicReference<>())
                .then(4, () -> ctx.clickDesktop(paradox(ctx).at("card.2")))
                .then(10, () -> ctx.clickDesktop(paradox(ctx).at("tool.read")))
                .thenWaitUntil(() -> machines(ctx) >= 4, SCREEN_WAIT, "the network's machines",
                        () -> paradox(ctx).words())
                .thenScreenshot(6, "paradox-network")
                .then(2, () -> ctx.clickDesktop(paradox(ctx).at("tool.whatif")))
                .thenScreenshot(6, "paradox-cut")
                .then(2, () -> ctx.clickDesktop(paradox(ctx).at("add.help")))
                .then(4, () -> expect(ctx, paradox(ctx).words().contains(" drawn "), "a run drawn to help; got "
                        + paradox(ctx).words()))
                .thenScreenshot(6, "paradox-helped")
                .then(2, () -> ctx.clickDesktop(paradox(ctx).at("tool.whatif")))
                .thenScreenshot(6, "paradox-network-build")
                .then(2, () -> ctx.clickDesktop(paradox(ctx).at("build.it")))
                .thenScreenshot(30, "paradox-network-missing")
                .then(SETTLE, () -> leave(ctx))
                .thenAwaitNoScreen(SCREEN_WAIT);
    }

    /** The racks from their front as they stand, one drawn beside them with more servers than it keeps cool. */
    @ClientTest(timeoutTicks = 3000)
    public static void paradox_drawsTheServerRoom(final ClientTestContext ctx) {
        open(ctx, new AtomicReference<>(), new AtomicReference<>())
                .then(4, () -> paradox(ctx).openWords(new Drawing(Drawing.Kind.HALL, "").write()))
                .then(10, () -> ctx.clickDesktop(paradox(ctx).at("tool.read")))
                .thenWaitUntil(() -> shape(ctx, "Rack A") > 0, SCREEN_WAIT, "the rack that stands",
                        () -> paradox(ctx).words())
                .thenScreenshot(6, "paradox-hall")
                .then(2, () -> ctx.clickDesktop(paradox(ctx).at("tool.whatif")))
                .thenScreenshot(4, "paradox-hall-uncooled")
                .then(SETTLE, () -> leave(ctx))
                .thenAwaitNoScreen(SCREEN_WAIT);
    }

    // what is drawn

    private static String id(final Item item) {
        return StorageKey.of(item).id();
    }

    private static Drawing rails() {
        final Drawing out = new Drawing(Drawing.Kind.PLAN, "Railway");
        step(out, 100, 40, "minecraft:blast_furnace", "Smelt Iron", "5", List.of(id(Items.RAW_IRON) + " 1"),
                List.of(id(Items.IRON_INGOT) + " 1"));
        step(out, 100, 130, "minecraft:crafting_table", "Sticks", "0.5", List.of(id(Items.OAK_PLANKS) + " 2"),
                List.of(id(Items.STICK) + " 4"));
        step(out, 230, 80, "minecraft:crafting_table", "Rails", "0.5", List.of(id(Items.IRON_INGOT) + " 6",
                id(Items.STICK) + " 1"), List.of(id(Items.RAIL) + " 16"));
        out.add(PlanShapes.GOAL, 238, 160).say(PlanShapes.THING, id(Items.RAIL)).say(PlanShapes.RATE, "64")
                .size(82, 24);
        return out;
    }

    private static void step(final Drawing drawing, final int x, final int y, final String machine, final String name,
                             final String seconds, final List<String> takes, final List<String> gives) {
        drawing.add(PlanShapes.STEP, x, y).say(PlanShapes.MACHINE, machine).say(PlanShapes.NAME, name)
                .say(PlanShapes.SECONDS, seconds).list("machines", List.of(machine)).list(PlanShapes.TAKES, takes)
                .list(PlanShapes.GIVES, gives).size(98, 43);
    }

    private static Drawing nightShift() {
        final Drawing out = new Drawing(Drawing.Kind.AUTOMATION, "Night shift");
        final Shape low = out.add(AutomationJobs.WHEN, 8, 32).say(AutomationJobs.KIND, AutomationJobs.BELOW)
                .say(AutomationJobs.THING, id(Items.RAIL)).say(AutomationJobs.AMOUNT, "640");
        final Shape enough = out.add(AutomationJobs.IF, 126, 23).say(AutomationJobs.KIND, AutomationJobs.ABOVE)
                .say(AutomationJobs.THING, id(Items.IRON_INGOT)).say(AutomationJobs.AMOUNT, "32");
        final Shape craft = out.add(AutomationJobs.DO, 254, 32).say(AutomationJobs.KIND, AutomationJobs.CRAFT)
                .say(AutomationJobs.THING, id(Items.RAIL)).say(AutomationJobs.AMOUNT, "640").say("job", "rail_low");
        final Shape none = out.add(AutomationJobs.TELL, 254, 80).say(AutomationJobs.WORDS, "Out of iron")
                .say("job", "iron_out");
        final Shape sunday = out.add(AutomationJobs.WHEN, 252, 142).say(AutomationJobs.KIND, AutomationJobs.CLOCK)
                .say(AutomationJobs.CLOCK, "02:00").say(AutomationJobs.DAY, "Sunday");
        final Shape week = out.add(AutomationJobs.TELL, 252, 184).say(AutomationJobs.WORDS, "A new week")
                .say("job", "new_week");
        out.join(new Line(low.id(), enough.id(), AutomationJobs.THEN, ""));
        out.join(new Line(enough.id(), craft.id(), AutomationJobs.YES, ""));
        out.join(new Line(enough.id(), none.id(), AutomationJobs.NO, ""));
        out.join(new Line(sunday.id(), week.id(), AutomationJobs.THEN, ""));
        return out;
    }

    // what is seen and what there is

    /* The number of the shape called that on the drawing in front, or -1. */
    private static int shape(final ClientTestContext ctx, final String name) {
        final Drawing drawing = Drawing.read(paradox(ctx).words());
        return drawing == null ? -1 : drawing.shapes().stream().filter(one -> one.says("name").equals(name))
                .mapToInt(Shape::id).findFirst().orElse(-1);
    }

    private static int machines(final ClientTestContext ctx) {
        final Drawing drawing = Drawing.read(paradox(ctx).words());
        return drawing == null ? 0 : drawing.of(NetworkDrawing.MACHINE).size();
    }

    private static List<String> jobs(final MainframeBlockEntity mainframe) {
        return mainframe.iqlCatalog().ofType(IqlDefinition.ObjectType.JOB).stream().map(one -> one.name()).toList();
    }

    private static void source(final PersonalComputerBlockEntity pc, final String name, final String words) {
        DiskFilesystem.write(pc.systemDisk(), FOLDER + "/" + name + ".sgs", FileType.SGS, words, Long.MAX_VALUE,
                FilesystemKind.HIERARCHICAL);
    }

    private static String read(final PersonalComputerBlockEntity pc, final String name) {
        return DiskFilesystem.read(pc.systemDisk(), FOLDER + "/" + name + ".sgs").orElse("");
    }

    /* What the server says to a statement: its rows, or "wrong" and why. */
    private static String answer(final MainframeBlockEntity mainframe, final ServerLevel level,
                                 final String statement) {
        final IqlEngine.Outcome outcome = mainframe.networkOperations().query(IqlEngine.viewOf(
                new ServerCliComputer(mainframe, level)), statement, 64);
        return outcome.ok() ? outcome.toString() : "wrong: " + outcome.message();
    }

    private static ClientTestContext open(final ClientTestContext ctx,
                                          final AtomicReference<MainframeBlockEntity> mainframe,
                                          final AtomicReference<PersonalComputerBlockEntity> computer) {
        return ctx.thenBuild(0, world -> {
                    final TestWorldBuilder.CraftingNetwork net = world.buildCraftingNetwork();
                    world.setBlock(COMPUTER_CABLE, ComputingModule.ETHERNET_CABLE);
                    final PersonalComputerBlockEntity pc = world.placeRunningPersonalComputer(COMPUTER, FRAMES_11);
                    pc.console().install(PARADOX);
                    pc.setSystemWelcome(pc.systemWelcome().met().showingAtStartup(false));
                    world.placeMonitor(MONITOR, Direction.EAST);
                    net.mainframe().installEngine(NetworkEngines.MIDSOFT_IQL_SERVER.program());
                    net.mainframe().activateEngine(NetworkEngines.MIDSOFT_IQL_SERVER.program());
                    net.mainframe().installAutomationEngine();
                    net.seed(Items.IRON_INGOT, 64);
                    net.seed(Items.OAK_PLANKS, 128);
                    mainframe.set(net.mainframe());
                    computer.set(pc);
                })
                .thenWaitUntilServer(level -> mainframe.get().networkUuid() != null, SCREEN_WAIT,
                        "the Mainframe to have its network", level -> "none")
                .thenServer(SETTLE, level -> {
                    for (final String statement : List.of("CREATE DATABASE shop",
                            "CREATE TABLE shop.clients (id INT PRIMARY KEY, name TEXT NOT NULL)",
                            "CREATE TABLE shop.orders (id INT PRIMARY KEY, client INT REFERENCES clients(id),"
                                    + " item ITEM, qty INT)")) {
                        final String said = answer(mainframe.get(), level, statement);
                        if (said.contains("wrong")) {
                            throw new IllegalStateException(statement + ": " + said);
                        }
                    }
                })
                .thenTeleport(SETTLE, PLAYER_AT_MONITOR, Direction.WEST)
                .thenRightClick(SETTLE, MONITOR)
                .thenAwaitScreen(DesktopScreen.class, BOOT_WAIT)
                .thenWaitUntil(() -> !ctx.screen(DesktopScreen.class).launcherLabels().isEmpty(), SCREEN_WAIT,
                        "the desktop to list its programs")
                .then(SETTLE, () -> {
                    ctx.mc().getToasts().clear();
                    DesktopScreen.requestOpen(PARADOX);
                })
                .thenWaitUntil(() -> paradox(ctx) != null, SCREEN_WAIT, "Visual Paradox to open");
    }

    private static void type(final ClientTestContext ctx, final String words) {
        words.chars().forEach(letter -> ctx.mc().screen.charTyped((char) letter, 0));
    }

    private static void clear(final ClientTestContext ctx, final int letters) {
        for (int i = 0; i < letters; i++) {
            ctx.key(GLFW.GLFW_KEY_BACKSPACE);
        }
    }

    /* An assertion read when its step runs, so its words may say what the window shows then. */
    private static void expect(final ClientTestContext ctx, final boolean condition, final String message) {
        ctx.assertTrue(condition, message);
    }

    private static void leave(final ClientTestContext ctx) {
        for (int i = 0; i < 6 && ctx.mc().screen != null; i++) {
            ctx.key(GLFW.GLFW_KEY_ESCAPE);
        }
    }

    @Nullable
    private static ParadoxApp paradox(final ClientTestContext ctx) {
        return ctx.mc().screen instanceof DesktopScreen ? ParadoxApp.latest() : null;
    }
}
