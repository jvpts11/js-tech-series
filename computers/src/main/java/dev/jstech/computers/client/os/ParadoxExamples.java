/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.diagram.DataModel;
import dev.jstech.computers.diagram.DataModel.Column;
import dev.jstech.computers.diagram.DataModel.Table;
import dev.jstech.computers.diagram.Drawing;
import dev.jstech.computers.diagram.Drawing.Line;
import dev.jstech.computers.diagram.Drawing.Shape;
import dev.jstech.computers.diagram.automation.AutomationJobs;
import dev.jstech.computers.diagram.classes.ClassDrawing;
import dev.jstech.computers.diagram.network.HallDrawing;
import dev.jstech.computers.diagram.network.HallDrawing.Row;
import dev.jstech.computers.diagram.network.NetworkDrawing;
import dev.jstech.computers.diagram.plan.PlanShapes;
import dev.jstech.computers.diagram.tables.TableDrawing;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.NetworkNodeInfo;
import dev.jstech.computers.operation.payload.paradox.ParadoxFactsPayload;
import dev.jstech.computers.program.iql.query.IqlType;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

/** The drawings the manuals' pictures and the tests show Visual Paradox with, one of each kind, by their names. */
final class ParadoxExamples {

    static final String NETWORK = "MainNetwork";
    private static final String OTHER = "Old Iron";
    private static final String STORM = "jsc:a_storm";
    private static final String SECOND = "0.5";
    private static final Map<String, String> SOURCES = sources();

    private ParadoxExamples() {
    }

    /** The drawing of that name, or null for a name that is none's. */
    @Nullable
    static Drawing drawing(final String name) {
        return switch (name) {
            case "bookshop" -> bookshop();
            case "railway" -> railway();
            case "shop" -> shop();
            case "night" -> nightShift();
            case "greenhouse" -> greenhouse();
            case "network" -> network();
            case "hall" -> newHall();
            default -> null;
        };
    }

    // production

    static String thing(final Item item) {
        return StorageKey.of(item).id();
    }

    private static Shape step(final Drawing drawing, final int x, final int y, final Item machine, final String recipe,
                              final TextKey name, final String seconds, final List<String> takes,
                              final List<String> gives) {
        final Shape out = drawing.add(PlanShapes.STEP, x, y).say(PlanShapes.RECIPE, "minecraft:" + recipe)
                .say(PlanShapes.MACHINE, ParadoxThings.idOf(machine.getDefaultInstance()))
                .say(PlanShapes.NAME, PagePen.say(name)).say(PlanShapes.SECONDS, seconds)
                .list(PlanShapes.TAKES, takes).list(PlanShapes.GIVES, gives);
        out.list(ParadoxPlanPage.MACHINES, List.of(out.says(PlanShapes.MACHINE)));
        return out;
    }

    private static void store(final Drawing drawing, final int x, final int y, final Item item) {
        drawing.add(PlanShapes.STORE, x, y).say(PlanShapes.THING, thing(item)).size(72, 24);
    }

    private static Drawing bookshop() {
        final Drawing out = new Drawing(Drawing.Kind.PLAN, PagePen.say(ParadoxExampleTexts.BOOKSHOP));
        step(out, 98, 118, Items.CRAFTING_TABLE, "paper", ParadoxExampleTexts.PAPER, SECOND,
                List.of(thing(Items.SUGAR_CANE) + " 3"), List.of(thing(Items.PAPER) + " 3")).size(98, 43);
        step(out, 220, 118, Items.CRAFTING_TABLE, "book", ParadoxExampleTexts.BOOK, SECOND,
                List.of(thing(Items.PAPER) + " 3", thing(Items.LEATHER) + " 1"),
                List.of(thing(Items.BOOK) + " 1")).size(98, 55);
        store(out, 8, 130, Items.SUGAR_CANE);
        store(out, 107, 194, Items.LEATHER);
        out.add(PlanShapes.GOAL, 228, 194).say(PlanShapes.THING, thing(Items.BOOK)).say(PlanShapes.RATE, "30")
                .size(82, 24);
        out.add(PlanShapes.NOTE, 290, 16).say(PlanShapes.WORDS, PagePen.say(ParadoxExampleTexts.ROSA)).size(92, 52);
        return out;
    }

    private static Drawing railway() {
        final Drawing out = new Drawing(Drawing.Kind.PLAN, PagePen.say(ParadoxExampleTexts.RAILWAY));
        step(out, 98, 60, Items.BLAST_FURNACE, "iron_ingot_from_blasting_raw_iron", ParadoxExampleTexts.SMELT, "5",
                List.of(thing(Items.RAW_IRON) + " 1"), List.of(thing(Items.IRON_INGOT) + " 1")).size(98, 43);
        step(out, 98, 150, Items.CRAFTING_TABLE, "stick", ParadoxExampleTexts.STICKS, SECOND,
                List.of(thing(Items.OAK_PLANKS) + " 2"), List.of(thing(Items.STICK) + " 4")).size(98, 43);
        step(out, 222, 96, Items.CRAFTING_TABLE, "rail", ParadoxExampleTexts.RAILS, SECOND,
                List.of(thing(Items.IRON_INGOT) + " 6", thing(Items.STICK) + " 1"),
                List.of(thing(Items.RAIL) + " 16")).size(98, 55);
        store(out, 8, 72, Items.RAW_IRON);
        store(out, 8, 162, Items.OAK_PLANKS);
        out.add(PlanShapes.GOAL, 230, 176).say(PlanShapes.THING, thing(Items.RAIL)).say(PlanShapes.RATE, "256")
                .size(82, 24);
        return out;
    }

    /** What a network says of the machines of the example plans: short of the ones that smelt. */
    static ParadoxFactsPayload facts(final IHostAddress host, final Drawing drawing) {
        final Map<String, Long> stock = new LinkedHashMap<>();
        stock.put(thing(Items.RAIL), 212L);
        stock.put(thing(Items.IRON_INGOT), 1_840L);
        stock.put(thing(Items.RAW_IRON), 96L);
        stock.put(thing(Items.STICK), 64L);
        final Map<String, ParadoxFactsPayload.Runs> runs = new LinkedHashMap<>();
        for (final Shape step : drawing.of(PlanShapes.STEP)) {
            final boolean smelts = step.says(PlanShapes.MACHINE).equals("minecraft:blast_furnace");
            final List<Float> spans = new ArrayList<>();
            for (int i = 0; i < 61; i++) {
                spans.add(smelts ? 5.0F + i / 7 % 2 : 1.0F + i / 8 % 2 * 0.1F);
            }
            runs.put(ParadoxRecipes.timeKey(step), new ParadoxFactsPayload.Runs(40, smelts ? 5.2F : 0.5F, spans));
        }
        return new ParadoxFactsPayload(host, NETWORK, Map.of("minecraft:blast_furnace", 3, "minecraft:crafting_table",
                2), stock, runs, List.of(new ParadoxFactsPayload.Offer(thing(Items.IRON_INGOT), OTHER, 4_096L)),
                new ParadoxFactsPayload.Arrival("minecraft:blast_furnace", 3, 8), true);
    }

    // a database

    private static Drawing shop() {
        final Drawing out = new Drawing(Drawing.Kind.TABLES, "shop");
        out.about(PagePen.say(ParadoxTableTexts.ON.with(NETWORK)));
        out.add(TableDrawing.AREA, 8, 24).say(TableDrawing.NAME, PagePen.say(ParadoxExampleTexts.COUNTER))
                .size(238, 200);
        table(out, "customers", 16, 48, 0, new Column("who", IqlType.TEXT).keyed(true),
                new Column("since", IqlType.TIME), new Column("credit", IqlType.REAL));
        table(out, "sales", 132, 42, 1, new Column("id", IqlType.INT).keyed(true),
                new Column("who", IqlType.TEXT).from("customers(who)"),
                new Column("item", IqlType.ITEM).from("prices(item)"), new Column("qty", IqlType.INT),
                new Column("at", IqlType.TIME));
        final Shape prices = table(out, "prices", 132, 142, 2, new Column("item", IqlType.ITEM).keyed(true),
                new Column("price", IqlType.REAL), new Column("until", IqlType.TIME));
        final Shape goods = table(out, "goods", 266, 60, 0, new Column("item", IqlType.ITEM).keyed(true),
                new Column("qty", IqlType.INT), new Column("shelf", IqlType.TEXT));
        goods.say(TableDrawing.ITEMS, "1");
        out.join(new Line(prices.id(), goods.id(), TableDrawing.DRAWN, ""));
        out.add(TableDrawing.NOTE, 262, 184).say("words", PagePen.say(ParadoxExampleTexts.PRICES)).size(116, 40);
        return out;
    }

    private static Shape table(final Drawing drawing, final String name, final int x, final int y, final int hue,
                               final Column... columns) {
        final Shape out = drawing.add(TableDrawing.TABLE, x, y).say(TableDrawing.NAME, name)
                .say(TableDrawing.HUE, Integer.toString(hue));
        TableDrawing.columns(out, List.of(columns));
        return out;
    }

    /** What the example's server has of that database: one table not yet, and one with a column less. */
    static DataModel server() {
        final DataModel out = new DataModel("shop");
        final Drawing drawn = shop();
        for (final Shape one : drawn.of(TableDrawing.TABLE)) {
            final String name = one.says(TableDrawing.NAME);
            if (!name.equals("sales")) {
                out.add(new Table(name, 0, 0, 0)).with(TableDrawing.columns(one).stream()
                        .filter(column -> !column.name().equals("until")).toArray(Column[]::new));
            }
        }
        return out;
    }

    // automation

    private static Shape does(final Drawing drawing, final String type, final int x, final int y, final String kind,
                              final String job) {
        return drawing.add(type, x, y).say(AutomationJobs.KIND, kind).say("job", job);
    }

    private static Drawing nightShift() {
        final Drawing out = new Drawing(Drawing.Kind.AUTOMATION, PagePen.say(ParadoxExampleTexts.NIGHT_SHIFT));
        out.add(AutomationJobs.HEADING, 8, 14).say(AutomationJobs.WORDS, PagePen.say(ParadoxExampleTexts.RAILS));
        out.add(AutomationJobs.HEADING, 8, 129).say(AutomationJobs.WORDS, PagePen.say(ParadoxExampleTexts.STORMS));
        out.add(AutomationJobs.HEADING, 252, 129)
                .say(AutomationJobs.WORDS, PagePen.say(ParadoxExampleTexts.EVERY_WEEK));
        final Shape low = does(out, AutomationJobs.WHEN, 8, 32, AutomationJobs.BELOW, "")
                .say(AutomationJobs.THING, thing(Items.RAIL)).say(AutomationJobs.AMOUNT, "640");
        final Shape enough = does(out, AutomationJobs.IF, 126, 23, AutomationJobs.ABOVE, "")
                .say(AutomationJobs.THING, thing(Items.IRON_INGOT)).say(AutomationJobs.AMOUNT, "320");
        final Shape craft = does(out, AutomationJobs.DO, 246, 32, AutomationJobs.CRAFT, "rail_low")
                .say(AutomationJobs.THING, thing(Items.RAIL)).say(AutomationJobs.AMOUNT, "640");
        final Shape bring = does(out, AutomationJobs.DO, 246, 80, AutomationJobs.BRING, "iron_low")
                .say(AutomationJobs.THING, thing(Items.IRON_INGOT)).say(AutomationJobs.AMOUNT, "320")
                .say(AutomationJobs.FROM, OTHER);
        final Shape coming = does(out, AutomationJobs.WHEN, 8, 142, AutomationJobs.EVENT, "")
                .say(AutomationJobs.EVENT, STORM).say(AutomationJobs.STAGE, "COMING");
        final Shape off = does(out, AutomationJobs.DO, 140, 142, AutomationJobs.BUS, "storm_in")
                .say(AutomationJobs.NAME, "Ore in").say(AutomationJobs.STATE, "off");
        final Shape past = does(out, AutomationJobs.WHEN, 8, 178, AutomationJobs.EVENT, "")
                .say(AutomationJobs.EVENT, STORM).say(AutomationJobs.STAGE, "ENDED");
        final Shape on = does(out, AutomationJobs.DO, 140, 178, AutomationJobs.BUS, "storm_out")
                .say(AutomationJobs.NAME, "Ore in").say(AutomationJobs.STATE, "on");
        final Shape sunday = does(out, AutomationJobs.WHEN, 252, 142, AutomationJobs.CLOCK, "")
                .say(AutomationJobs.CLOCK, "02:00").say(AutomationJobs.DAY, "Sunday");
        final Shape copy = does(out, AutomationJobs.DO, 252, 184, AutomationJobs.BACKUP, "backup_week")
                .say(AutomationJobs.NAME, "Nightly");
        out.join(new Line(low.id(), enough.id(), AutomationJobs.THEN, ""));
        out.join(new Line(enough.id(), craft.id(), AutomationJobs.YES, ""));
        out.join(new Line(enough.id(), bring.id(), AutomationJobs.NO, ""));
        out.join(new Line(coming.id(), off.id(), AutomationJobs.THEN, ""));
        out.join(new Line(past.id(), on.id(), AutomationJobs.THEN, ""));
        out.join(new Line(sunday.id(), copy.id(), AutomationJobs.THEN, ""));
        return out;
    }

    // a program

    private static Map<String, String> sources() {
        final Map<String, String> out = new LinkedHashMap<>();
        out.put("progs/Greenhouse/ITask.sgs", """
                namespace Greenhouse;

                interface ITask {
                    bool Due();
                    void Run();
                }
                """);
        out.put("progs/Greenhouse/Field.sgs", """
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
                """);
        for (final String crop : List.of("Wheat", "Cane")) {
            out.put("progs/Greenhouse/" + crop + ".sgs", """
                    using System.*;
                    namespace Greenhouse;

                    class %s : Field {
                        public override void Run() {
                            Network.Craft(crop, wanted);
                        }
                    }
                    """.formatted(crop));
        }
        out.put("progs/Greenhouse/Keeper.sgs", """
                using System.*;
                namespace Greenhouse;

                class Keeper {
                    private List<ITask> tasks;

                    public void OnInit() {
                        tasks = new List<ITask>();
                    }

                    public void OnTick() {
                        foreach (ITask task in tasks) {
                            if (task.Due()) task.Run();
                        }
                    }
                }
                """);
        return out;
    }

    /** The sources the example's classes are read from, by their paths. */
    static Map<String, String> files() {
        return SOURCES;
    }

    private static Drawing greenhouse() {
        final Drawing out = new Drawing(Drawing.Kind.CLASSES, PagePen.say(ParadoxExampleTexts.GREENHOUSE));
        ClassDrawing.read(out, SOURCES);
        final Map<String, int[]> places = Map.of("ITask", new int[] {66, 14}, "Field", new int[] {66, 86}, "Wheat",
                new int[] {14, 184}, "Cane", new int[] {138, 184}, "Keeper", new int[] {228, 22});
        for (final Shape type : out.of(ClassDrawing.TYPE)) {
            final int[] at = places.get(type.says(ClassDrawing.NAME));
            type.move(at[0], at[1]);
        }
        out.add(ClassDrawing.NOTE, 228, 96).say(ClassDrawing.WORDS, PagePen.say(ParadoxExampleTexts.POTATOES))
                .size(100, 44);
        return out;
    }

    // a network and its room

    private static Shape box(final Drawing drawing, final String role, final String name, final int x, final int y) {
        final Shape out = ParadoxNetworkReader.box(drawing, role).say(NetworkDrawing.NAME, name);
        out.move(x, y);
        return out;
    }

    private static Shape machine(final Drawing drawing, final Shape box, final String name, final int kind,
                                 final String era, final String place) {
        return drawing.add(NetworkDrawing.MACHINE, 0, 0).say(NetworkDrawing.NODE, name)
                .say(NetworkDrawing.NAME, name).say(NetworkDrawing.KIND, Integer.toString(kind))
                .say(NetworkDrawing.ERA, "jsc:" + era).say(NetworkDrawing.PLACE, place)
                .say(NetworkDrawing.IN, Integer.toString(box.id()));
    }

    private static Drawing network() {
        final Drawing out = new Drawing(Drawing.Kind.NETWORK, NETWORK);
        final Shape main = machine(out, box(out, ParadoxNetworkReader.ALONE + "granite", "", 174, 8), "granite",
                NetworkNodeInfo.KIND_MAINFRAME, "advanced", "0 64 0");
        final Shape sub = machine(out, box(out, ParadoxNetworkReader.ALONE + "sub-1", "", 174, 62), "sub-1",
                NetworkNodeInfo.KIND_SUBFRAME, "standard", "20 64 0");
        final Shape rack = box(out, ParadoxNetworkReader.RACK + "Rack A", "Rack A", 6, 60);
        final Shape web = machine(out, rack, "web-01", NetworkNodeInfo.KIND_SERVER, "standard", "20 64 25")
                .list(NetworkDrawing.SERVES, List.of("museum.org"));
        final Shape iql = machine(out, rack, "iql-01", NetworkNodeInfo.KIND_SERVER, "advanced", "20 64 26")
                .list(NetworkDrawing.SERVES, List.of("shop"));
        final Shape files = machine(out, rack, "files-01", NetworkNodeInfo.KIND_SERVER, "standard", "20 64 27")
                .say(NetworkDrawing.KEEPS, "412000");
        final Shape outside = box(out, ParadoxNetworkReader.OUTSIDE, "", 282, 60);
        final Shape wan = machine(out, outside, "wan-1", NetworkNodeInfo.KIND_WAN_GATEWAY, "standard", "-60 64 0")
                .say(NetworkDrawing.TRAFFIC, "312");
        out.add(NetworkDrawing.CLOUD, 0, 0).say(NetworkDrawing.NAME, OTHER)
                .say(ParadoxNetworkReader.GATEWAY, "wan-1").say(NetworkDrawing.IN, Integer.toString(outside.id()));
        final Shape crafting = box(out, ParadoxNetworkReader.CRAFTING, "", 14, 146);
        final Shape one = machine(out, crafting, "craft-1", NetworkNodeInfo.KIND_CRAFTING, "standard", "90 64 9");
        final Shape two = machine(out, crafting, "craft-2", NetworkNodeInfo.KIND_CRAFTING, "advanced", "90 64 10");
        final Shape ridge = machine(out, crafting, "ridge", NetworkNodeInfo.KIND_SUPERCOMPUTER, "standard",
                "90 64 11");
        final Shape desks = box(out, ParadoxNetworkReader.DESKS, "", 228, 146);
        final Shape desk = machine(out, desks, "desk-main", NetworkNodeInfo.KIND_PC, "advanced", "90 64 -9")
                .say(NetworkDrawing.TRAFFIC, "24");
        final Shape shop = machine(out, desks, "workshop", NetworkNodeInfo.KIND_PC, "standard", "90 64 -10");
        final Shape library = machine(out, desks, "library", NetworkNodeInfo.KIND_PC, "legacy", "90 64 -11");
        final String fibre = "backbone_standard";
        final String copper = "backbone_legacy";
        final String ethernet = "access_legacy";
        joined(out, main, fibre, 44, web, iql, files);
        joined(out, main, fibre, 59, wan);
        joined(out, main, copper, 19, sub);
        joined(out, sub, ethernet, 40, one, two, ridge, desk, shop, library);
        out.choose(ParadoxNetworkReader.CRAFTS, "2");
        NetworkDrawing.fill(out);
        return out;
    }

    /* A cable from one machine to where it meets the ones of the others. */
    private static void joined(final Drawing drawing, final Shape from, final String cable, final int blocks,
                               final Shape... to) {
        if (to.length == 1) {
            drawing.join(NetworkDrawing.run(from.id(), to[0].id(), cable, blocks, false));
            return;
        }
        final Shape meeting = drawing.add(NetworkDrawing.MEETING, 0, 0);
        drawing.join(NetworkDrawing.run(from.id(), meeting.id(), cable, blocks, false));
        for (final Shape one : to) {
            drawing.join(NetworkDrawing.run(meeting.id(), one.id(), "", 0, false));
        }
    }

    private static Drawing newHall() {
        final Drawing out = new Drawing(Drawing.Kind.HALL, PagePen.say(ParadoxExampleTexts.NEW_HALL));
        final Row cooling = new Row(0, 1, 40, 1_500, false, "jsc:cooling_unit", "");
        rack(out, 12, "A", List.of(cooling, server(240, "web-01"), server(610, "iql-01"), server(320, "files-01"),
                server(180, "mail-01")));
        rack(out, 142, "B", List.of(cooling, cooling, server(1_400, "ai-1"), server(1_400, "ai-2")));
        for (final Shape one : out.of(HallDrawing.RACK)) {
            final List<Row> rows = new ArrayList<>(HallDrawing.rows(one));
            rows.add(new Row(HallDrawing.CAPACITY - 1, 1, 20, 0, false, "jsc:rack_ups", "UPS"));
            HallDrawing.rows(one, rows);
            one.say(HallDrawing.UPS, "4");
        }
        final Row planned = new Row(0, 1, 620, 0, true, "jsc:compute_server", "");
        rack(out, 272, "C", List.of(planned, planned, planned, planned)).say(HallDrawing.DRAWN, "1")
                .say(HallDrawing.PLACE, "");
        return out;
    }

    private static Row server(final int watts, final String name) {
        return new Row(0, 1, watts, 0, false, "jsc:server", name);
    }

    private static Shape rack(final Drawing drawing, final int x, final String letter, final List<Row> rows) {
        final Shape out = drawing.add(HallDrawing.RACK, x, 4)
                .say(HallDrawing.NAME, PagePen.say(ParadoxNetworkTexts.NEW_RACK.with(letter)))
                .say(HallDrawing.ITEM, "jsc:server_rack").say(HallDrawing.BASE, "1000")
                .say(HallDrawing.PLACE, Integer.toString(x));
        out.size(HallDrawing.WIDTH, HallDrawing.HEIGHT);
        rows.forEach(one -> HallDrawing.mount(out, one));
        return out;
    }
}
