/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.diagram.classes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.diagram.Drawing;
import dev.jstech.computers.diagram.Drawing.Shape;
import dev.jstech.computers.diagram.classes.ClassDrawing.Tie;
import dev.jstech.computers.sigma.SigmaCompiler;
import dev.jstech.computers.sigma.SourceFile;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class ClassDrawingTest {

    private static final String TASK = """
            namespace Greenhouse;

            interface ITask {
                bool Due();
                void Run();
            }
            """;
    private static final String FIELD = """
            using System;
            namespace Greenhouse;

            abstract class Field : ITask {
                protected string crop;
                protected int wanted = 64; // a stack

                public virtual bool Due() {
                    // More of it is wanted.
                    if (this.wanted > 0) { return true; }
                    return false;
                }

                public abstract void Run();
            }
            """;
    private static final String KEEPER = """
            using System.Collections.Generic;
            namespace Greenhouse;

            class Keeper {
                private List<ITask> tasks = new List<ITask>();
                public Field First { get; set; }

                public Keeper(int many) { }

                public void OnTick() => this.tasks.Clear();
            }

            enum Kind {
                Wheat,
                Cane = 4
            }
            """;

    @Test
    void read_drawsEveryTypeWithItsMembers() {
        final Drawing drawing = greenhouse();

        assertEquals(List.of("ITask", "Field", "Keeper", "Kind"), drawing.of(ClassDrawing.TYPE).stream()
                .map(one -> one.says(ClassDrawing.NAME)).toList());
        final Shape field = type(drawing, "Field");
        assertEquals(List.of("protected string crop", "protected int wanted"), field.list(ClassDrawing.FIELDS));
        assertEquals(List.of("public virtual bool Due()", "public abstract void Run()"),
                field.list(ClassDrawing.METHODS));
        assertTrue(ClassDrawing.has(field, "abstract"));
        assertEquals(List.of("Wheat", "Cane = 4"), type(drawing, "Kind").list(ClassDrawing.CONSTANTS));
        assertEquals(List.of("private List<ITask> tasks", "public Field First"),
                type(drawing, "Keeper").list(ClassDrawing.FIELDS));
        assertEquals("bool Due()", ClassDrawing.bare("public virtual bool Due()"));
        assertEquals('#', ClassDrawing.sign(field, "protected int wanted"));
        assertEquals('+', ClassDrawing.sign(type(drawing, "ITask"), "bool Due()"));
    }

    @Test
    void ties_areWhatEachStandsOnAndHolds() {
        final Drawing drawing = greenhouse();
        final int task = type(drawing, "ITask").id();
        final int field = type(drawing, "Field").id();
        final int keeper = type(drawing, "Keeper").id();

        assertEquals(List.of(new Tie(field, task, Tie.Kind.DOES), new Tie(keeper, task, Tie.Kind.HAS_MANY),
                new Tie(keeper, field, Tie.Kind.HAS)), ClassDrawing.ties(drawing));
    }

    @Test
    void write_withNothingChanged_leavesEverySourceAlone() {
        assertEquals(Map.of(), ClassDrawing.write(greenhouse(), files(), "/src/", "Greenhouse"));
    }

    @Test
    void write_changesWhatIsDrawn_andKeepsWhatIsInTheMethods() {
        final Drawing drawing = greenhouse();
        final Shape field = type(drawing, "Field");
        ClassDrawing.change(field, ClassDrawing.METHODS, 0, "public virtual bool Due(int day)");
        ClassDrawing.add(field, ClassDrawing.METHODS, "protected int Missing()");
        ClassDrawing.remove(field, ClassDrawing.FIELDS, 0);
        ClassDrawing.add(field, ClassDrawing.FIELDS, "protected int day");

        final Map<String, String> written = ClassDrawing.write(drawing, files(), "/src/", "Greenhouse");

        assertEquals(Set.of("/src/Field.sgs"), written.keySet());
        assertEquals("""
                using System;
                namespace Greenhouse;

                abstract class Field : ITask {
                    protected int wanted = 64; // a stack
                    protected int day;

                    public virtual bool Due(int day) {
                        // More of it is wanted.
                        if (this.wanted > 0) { return true; }
                        return false;
                    }

                    public abstract void Run();

                    protected int Missing() {
                        return 0;
                    }
                }
                """, written.get("/src/Field.sgs"));
    }

    @Test
    void write_aNewType_isASourceThatBuilds() {
        final Drawing drawing = greenhouse();
        final Shape wheat = drawing.add(ClassDrawing.TYPE, 0, 0).say(ClassDrawing.KIND, "class")
                .say(ClassDrawing.NAME, "Wheat");
        ClassDrawing.tie(wheat, type(drawing, "Field"), Tie.Kind.EXTENDS);
        ClassDrawing.add(wheat, ClassDrawing.METHODS, "public override void Run()");
        ClassDrawing.tie(wheat, type(drawing, "Keeper"), Tie.Kind.HAS_MANY);

        final Map<String, String> all = new LinkedHashMap<>(files());
        final Map<String, String> written = ClassDrawing.write(drawing, files(), "/src/", "Greenhouse");
        all.putAll(written);

        assertEquals("""
                using System;
                using System.Collections.Generic;

                namespace Greenhouse;

                class Wheat : Field {
                    private List<Keeper> keepers = new List<Keeper>();

                    public override void Run() {
                    }
                }
                """, written.get("/src/Wheat.sgs"));
        final SigmaCompiler.Result built = SigmaCompiler.compile(all.entrySet().stream()
                .map(one -> new SourceFile(one.getKey(), one.getValue())).toList());
        assertTrue(built.diagnostics().stream().noneMatch(one -> one.toString().contains("Wheat")),
                built.diagnostics().toString());
    }

    @Test
    void write_ofAnEnumAndAHead_goesInTheirPlaces() {
        final Drawing drawing = greenhouse();
        ClassDrawing.add(type(drawing, "Kind"), ClassDrawing.CONSTANTS, "Reed");
        ClassDrawing.remove(type(drawing, "Kind"), ClassDrawing.CONSTANTS, 0);
        type(drawing, "Keeper").say(ClassDrawing.NAME, "Gardener").say(ClassDrawing.MODIFIERS, "sealed");

        final String after = ClassDrawing.write(drawing, files(), "/src/", "Greenhouse").get("/src/Keeper.sgs");

        assertTrue(after.contains("sealed class Gardener {\n    private List<ITask> tasks"), after);
        assertTrue(after.endsWith("enum Kind {\n    Cane = 4,\n    Reed\n}\n"), after);
        assertTrue(after.contains("public void OnTick() => this.tasks.Clear();"), after);
    }

    /** Read again after it was written, the drawing is the same and writes nothing more. */
    @Test
    void read_afterWriting_comesToRest() {
        final Drawing drawing = greenhouse();
        final Shape field = type(drawing, "Field");
        ClassDrawing.add(field, ClassDrawing.METHODS, "public void Rest()");
        field.move(120, 40);
        final Map<String, String> files = new LinkedHashMap<>(files());
        files.putAll(ClassDrawing.write(drawing, files, "/src/", "Greenhouse"));

        ClassDrawing.read(drawing, files);

        assertEquals(Map.of(), ClassDrawing.write(drawing, files, "/src/", "Greenhouse"));
        assertEquals(120, type(drawing, "Field").x());
        assertEquals(4, drawing.of(ClassDrawing.TYPE).size());

        files.remove("/src/Keeper.sgs");
        ClassDrawing.read(drawing, files);

        assertEquals(2, drawing.of(ClassDrawing.TYPE).size());
    }

    @Test
    void write_aChangedHead_keepsWhatTheDrawingDoesNotShowOfIt() {
        final Map<String, String> files = Map.of("/a.sgs",
                "record Pair<T>(T One, T Other) : IPair where T : IThing;\nclass Box<T> where T : new() { }\n");
        final Drawing drawing = new Drawing(Drawing.Kind.CLASSES, "x");
        ClassDrawing.read(drawing, files);
        type(drawing, "Pair<T>").say(ClassDrawing.MODIFIERS, "public");
        type(drawing, "Box<T>").list(ClassDrawing.BASES, List.of("IBox"));

        assertEquals("public record Pair<T>(T One, T Other) : IPair where T : IThing;\n"
                + "class Box<T> : IBox where T : new() { }\n",
                ClassDrawing.write(drawing, files, "/", "x").get("/a.sgs"));
    }

    @Test
    void written_isWhatStandsInTheMethods() {
        assertEquals(Set.of(8, 9, 10), ClassDrawing.written(FIELD));
    }

    /** A source somebody is halfway through is still read as far as it goes. */
    @Test
    void of_aBrokenSource_neverHangs() {
        for (int end = 0; end < KEEPER.length(); end += 3) {
            SourceOutline.of(KEEPER.substring(0, end));
        }
        assertEquals(1, SourceOutline.of("class A { void B( { } } class").types().size());
    }

    private static Drawing greenhouse() {
        final Drawing out = new Drawing(Drawing.Kind.CLASSES, "Greenhouse");
        ClassDrawing.read(out, files());
        return out;
    }

    private static Map<String, String> files() {
        final Map<String, String> out = new LinkedHashMap<>();
        out.put("/src/ITask.sgs", TASK);
        out.put("/src/Field.sgs", FIELD);
        out.put("/src/Keeper.sgs", KEEPER);
        return out;
    }

    private static Shape type(final Drawing drawing, final String name) {
        return drawing.of(ClassDrawing.TYPE).stream().filter(one -> one.says(ClassDrawing.NAME).equals(name))
                .findFirst().orElseThrow();
    }
}
