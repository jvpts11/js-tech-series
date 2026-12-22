/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.sigma;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.vm.listing.AsmReader;
import dev.jstech.computers.vm.program.IHost;
import dev.jstech.computers.vm.program.IWorldFunction;
import dev.jstech.computers.vm.program.Numbers;
import dev.jstech.computers.vm.program.Process;
import dev.jstech.computers.vm.program.ProgramImage;
import dev.jstech.computers.vm.program.UiWidgets;
import dev.jstech.computers.vm.program.Values;
import dev.jstech.computers.vm.system.MemberId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class PhonePreludeTest {

    private static final String ORE_FINDER = """
            using Phone.*;

            namespace OreFinder;

            class MainPage : Page {
                override void Build(Screen s) {
                    s.Title("Ore Finder");
                    var here = Location.Ask();
                    foreach (var v in Veins.Around(here, 32))
                        s.Row(v.Ore, v.Distance + " m");
                    s.Button("Scan again", Rebuild);
                }
            }
            """;
    private static final String TWO_PAGES = """
            using System.*;
            using Phone.*;

            namespace Notes;

            class First : Page {
                string typed = "";
                bool on = false;

                public override void Build(Screen s) {
                    s.Title("First");
                    s.Section("Name");
                    s.Field("Name", typed, t => typed = t);
                    s.Toggle("Loud", on, b => { on = b; Rebuild(); });
                    s.Row("Second page", "", () => Open(new Second(typed)));
                    s.Text(on ? "loud" : "quiet");
                }
            }

            class Second : Page {
                string name;
                Canvas board;
                int touched = 0;

                public Second(string given) { name = given; }

                public override void Build(Screen s) {
                    s.Title("Hello " + name);
                    board = s.Canvas(40, 30, t => { touched = t.X + t.Y; Storage.SetInt("touched", touched); });
                    s.Text("was " + Storage.GetInt("touched", -1));
                }

                public override void OnTick() {
                    board.Clear(0);
                    board.Rect(1, 2, 3, 4, 255);
                }
            }
            """;

    @Test
    void mainPage_isTheOneCalledSoOrTheFirst() {
        assertEquals("OreFinder.MainPage", PhonePrelude.mainPage(List.of(new SourceFile("A.sgs", ORE_FINDER))));
        assertEquals("Notes.First", PhonePrelude.mainPage(List.of(new SourceFile("A.sgs", TWO_PAGES))));
        assertEquals("", PhonePrelude.mainPage(List.of(new SourceFile("A.sgs", "class A { }"))));
    }

    @Test
    void with_leavesAProgramThatIsNoAppAlone() {
        final List<SourceFile> plain = List.of(new SourceFile("A.sgs", "using System.*;\nclass A { }"));

        assertEquals(plain, PhonePrelude.with(plain));
    }

    @Test
    void compile_buildsTheAppAsWritten() {
        final SigmaCompiler.Result built = SigmaCompiler.compile(List.of(new SourceFile("MainPage.sgs", ORE_FINDER)));

        assertEquals(List.of(), built.lines());
        assertTrue(built.ok());
    }

    @Test
    void build_waitsForAnAnswerThenShowsTheVeins() {
        final Phone phone = new Phone();
        final Process process = start(ORE_FINDER, phone);

        run(process, 40);
        assertEquals("Ore Finder", process.windows().getFirst().get(UiWidgets.TITLE));
        assertEquals(List.of(), shown(process), "nothing shows while the person has not said");
        phone.answers.put("location", 1);
        run(process, 40);

        assertEquals(List.of("ListBox[Iron Ore=6 m, Galena=30 m]", "Button[Scan again]"), shown(process));
        phone.near = 9;
        click(process, "Button");
        assertEquals(List.of("ListBox[Iron Ore=9 m, Galena=30 m]", "Button[Scan again]"), shown(process));
    }

    @Test
    void build_showsNoVeinsWhenThePersonSaidNo() {
        final Phone phone = new Phone();
        phone.answers.put("location", 2);
        final Process process = start(ORE_FINDER, phone);

        run(process, 40);

        assertEquals(List.of("Button[Scan again]"), shown(process));
    }

    @Test
    void pages_openOneOverTheOtherAndGoBack() {
        final Phone phone = new Phone();
        final Process process = start(TWO_PAGES, phone);
        run(process, 20);
        assertEquals(List.of("GroupBox[Name]", "Label[Name]", "TextBox[]", "CheckBox[Loud]",
                "ListBox[Second page=]", "Label[quiet]"), shown(process));

        final long field = idOf(process, "TextBox");
        event(process, field, "text", "Kai");
        event(process, idOf(process, "CheckBox"), "toggle", true);
        assertEquals(field, idOf(process, "TextBox"), "the field typed into stays the same one");
        assertTrue(shown(process).contains("Label[loud]"));
        event(process, idOf(process, "ListBox"), "select", 1);
        assertEquals("Hello Kai", process.windows().getFirst().get(UiWidgets.TITLE));
        assertTrue(shown(process).contains("Label[was -1]"));

        event(process, idOf(process, "Canvas"), "click", 7, 5);
        assertEquals("12", phone.kept.get("touched"));
        event(process, 0L, "close");
        assertEquals("First", process.windows().getFirst().get(UiWidgets.TITLE));
        assertFalse(phone.closed);
        event(process, 0L, "close");
        assertTrue(phone.closed, "back from its first page closes the app");
    }

    private static Process start(final String source, final Phone phone) {
        final SigmaCompiler.Result built = SigmaCompiler.compile(List.of(new SourceFile("App.sgs", source)));
        assertEquals(List.of(), built.lines());
        final ProgramImage image = ProgramImage.of(new AsmReader(built.assembly()).read());
        assertEquals(List.of(), image.problems());
        final Process process = new Process(image, 1 << 22, phone);
        process.begin(process.create(image.entryPoint()), "OnInit");
        return process;
    }

    /* So many ticks of it, each with as many instructions as a phone of 2013 gives. */
    private static void run(final Process process, final int ticks) {
        for (int n = 0; n < ticks; n++) {
            process.step(1_000);
            Phone.now++;
            if (process.readyForTurn("OnTick")) {
                process.begin(process.script(), "OnTick");
            }
        }
        assertEquals("", process.message() == null ? "" : process.message().english());
    }

    private static void click(final Process process, final String kind) {
        event(process, idOf(process, kind), "click");
    }

    private static void event(final Process process, final long widget, final String kind, final Object... values) {
        final long window = Numbers.toLong(process.windows().getFirst().get(UiWidgets.ID));
        assertTrue(process.deliverUiEvent(window, widget, kind, List.of(values)));
        run(process, 20);
    }

    private static long idOf(final Process process, final String kind) {
        return widgets(process).stream().filter(widget -> widget.type().equals(kind)).map(widget ->
                Numbers.toLong(widget.get(UiWidgets.ID))).findFirst().orElseThrow();
    }

    private static List<String> shown(final Process process) {
        return widgets(process).stream().filter(widget -> !widget.type().equals("Column")).map(widget -> {
            final Object said = widget.type().equals("ListBox") ? rows(widget) : widget.get(UiWidgets.TEXT);
            return widget.type() + "[" + (said == null ? "" : said) + "]";
        }).toList();
    }

    private static String rows(final Values.Obj list) {
        final List<Object> names = ((Values.ListValue) list.get(UiWidgets.ITEMS)).items();
        final List<Object> values = ((Values.ListValue) list.get(UiWidgets.RIGHTS)).items();
        final List<String> out = new ArrayList<>();
        for (int n = 0; n < names.size(); n++) {
            out.add(names.get(n) + "=" + values.get(n));
        }
        return String.join(", ", out);
    }

    private static List<Values.Obj> widgets(final Process process) {
        final List<Values.Obj> out = new ArrayList<>();
        if (process.windows().getFirst().get(UiWidgets.CONTENT) instanceof Values.Obj content) {
            under(content, out);
        }
        return out;
    }

    private static void under(final Values.Obj widget, final List<Values.Obj> out) {
        out.add(widget);
        if (widget.get(UiWidgets.CHILDREN) instanceof Values.ListValue children) {
            children.items().forEach(child -> under((Values.Obj) child, out));
        }
        if (widget.get(UiWidgets.CONTENT) instanceof Values.Obj content) {
            under(content, out);
        }
    }

    /* A telephone with no game around it: what its person said, and what the app keeps on it. */
    private static final class Phone implements IHost {

        private final Map<String, Integer> answers = new HashMap<>();
        private final Map<String, String> kept = new HashMap<>();
        private int near = 6;
        private boolean closed;
        private static long now;

        @Override
        public long tick() {
            return now;
        }

        @Override
        public long dayTime() {
            return 0;
        }

        @Override
        public long day() {
            return 0;
        }

        @Override
        public boolean hasDesktop() {
            return true;
        }

        @Override
        public IWorldFunction bind(final MemberId id) {
            return (call, target, arguments, line) -> switch (id.name()) {
                case "Ask" -> answers.getOrDefault(arguments[0], 0);
                case "X", "Y", "Z" -> 0;
                case "Dimension", "Biome" -> "somewhere";
                case "Shown" -> true;
                case "Veins" -> {
                    final Values.ListValue veins = new Values.ListValue();
                    veins.items().add(vein("Iron Ore", near));
                    veins.items().add(vein("Galena", 30));
                    yield veins;
                }
                case "Keep" -> {
                    kept.put((String) arguments[0], (String) arguments[1]);
                    yield true;
                }
                case "Kept" -> kept.get((String) arguments[0]);
                case "Screen" -> null;
                case "Close" -> {
                    closed = true;
                    yield null;
                }
                default -> throw new AssertionError(id.describe());
            };
        }

        private static Values.Obj vein(final String ore, final int distance) {
            final Values.Obj vein = new Values.Obj("VeinInfo");
            vein.set("Ore", ore);
            vein.set("Distance", distance);
            vein.set("Direction", "N");
            vein.set("Strength", 3);
            return vein;
        }
    }
}
