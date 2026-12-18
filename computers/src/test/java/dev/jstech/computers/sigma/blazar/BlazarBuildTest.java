/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.sigma.blazar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.api.language.IProgrammingLanguage.SourceText;
import dev.jstech.computers.sigma.SigmaCompiler;
import dev.jstech.computers.sigma.SourceFile;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class BlazarBuildTest {

    private static final String COUNTER = """
            @page "/counter"
            <title>Counter</title>
            <h1>Count: @count</h1>
            <input @bind="step">
            <button @onclick="Add">Add</button>
            @foreach (StockInfo row in Network.Stock()) {
                <p>@row.Item <button @onclick="() => Pick(row.Item)">Pick</button></p>
            }
            <p>Picked: @picked</p>
            @code {
                int count = 0;
                int step = 1;
                string picked = "";
                void Add() { count = count + step; }
                void Pick(string item) { picked = item; }
            }
            """;

    @Test
    void assemble_buildsASiteTheCompilerTakes() {
        final BlazarBuild.Built built = BlazarBuild.assemble(List.of(new SourceText("Counter.blz", COUNTER)));
        assertTrue(built.complaints().isEmpty(), built.complaints().toString());
        final SigmaCompiler.Result compiled = SigmaCompiler.compile(files(built));
        assertTrue(compiled.ok(), String.join("\n", compiled.lines()));
    }

    @Test
    void assemble_buildsAPageThatUsesAComponent() {
        final BlazarBuild.Built built = BlazarBuild.assemble(List.of(
                new SourceText("Index.blz", "@page \"/\"\n<h1>Home</h1>\n<Counter Start=\"5\" />\n"),
                new SourceText("Counter.blz", "<p>@Start</p>\n<button @onclick=\"Up\">Up</button>\n"
                        + "@code {\n    public int Start = 0;\n    void Up() { Start++; }\n}\n")));
        assertTrue(built.complaints().isEmpty(), built.complaints().toString());
        final SigmaCompiler.Result compiled = SigmaCompiler.compile(files(built));
        assertTrue(compiled.ok(), String.join("\n", compiled.lines()));
    }

    @Test
    void assemble_addsAnEntryOnlyForASiteWithNoSigmaOfItsOwn() {
        final BlazarBuild.Built bare = BlazarBuild.assemble(List.of(new SourceText("Counter.blz", COUNTER)));
        assertTrue(names(bare).contains(BlazarBuild.ENTRY_FILE));
        final BlazarBuild.Built own = BlazarBuild.assemble(List.of(new SourceText("Counter.blz", COUNTER),
                new SourceText("Site.sgs", "class Site { }")));
        assertTrue(!names(own).contains(BlazarBuild.ENTRY_FILE));
    }

    @Test
    void assemble_saysASiteWithNoPageHasNone() {
        final BlazarBuild.Built built = BlazarBuild.assemble(List.of(new SourceText("Part.blz", "<p>A part.</p>")));
        assertEquals("BLZ008", built.complaints().getFirst().code());
    }

    private static List<SourceFile> files(final BlazarBuild.Built built) {
        final List<SourceFile> out = new ArrayList<>();
        for (final SourceText source : built.files()) {
            out.add(new SourceFile(source.name(), source.text()));
        }
        return out;
    }

    private static List<String> names(final BlazarBuild.Built built) {
        return built.files().stream().map(SourceText::name).toList();
    }
}
