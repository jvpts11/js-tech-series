/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.vm.program;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.api.language.IProgrammingLanguage.SourceText;
import dev.jstech.computers.sigma.SigmaCompiler;
import dev.jstech.computers.sigma.SourceFile;
import dev.jstech.computers.sigma.blazar.BlazarBuild;
import dev.jstech.computers.vm.listing.AsmProgram;
import dev.jstech.computers.vm.listing.AsmReader;
import dev.jstech.computers.vm.listing.ListingProblem;
import dev.jstech.computers.vm.system.MemberId;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * What a Blazar site holds after a great many requests: each leaves behind the page it was shown, the form it brought
 * and every text put together between them, which the site's runtime lets go of, while what a browser's session holds
 * stays. A program that is no site still frees what it makes by its own word alone.
 */
class SiteMemoryTest {

    private static final long ROOM = 1024L * 1024;
    private static final int PLENTY = 2_000_000;
    private static final int REQUESTS = 600;
    private static final int PORT = 80;
    /* A session outlives twelve of these, so only that many browsers are ever kept at once. */
    private static final int TICKS_BETWEEN = 100;
    private static final String COUNTER = """
            @page "/counter"
            <title>Counter</title>
            <h1>Count: @count</h1>
            <input @bind="step">
            <button @onclick="Add">Add</button>
            <ul>@foreach (int row in Rows()) {<li>One more line of a page as long as pages are, number @row</li>}</ul>
            @code {
                int count = 0;
                int step = 1;
                void Add() { count = count + step; }
                List<int> Rows() {
                    List<int> all = new List<int>();
                    for (int i = 0; i < 20; i++) { all.Add(i); }
                    return all;
                }
            }
            """;

    @Test
    void site_letsGoOfWhatItsRequestsLeftAndKeepsItsSessions() {
        final ProgramImage program = site();
        final Client client = new Client();
        Process process = started(program, client);
        client.visit(process, "GET", "");
        for (int request = 0; request < REQUESTS; request++) {
            client.visit(process, "POST", "_b0=1&_e0=Add");
            assertFalse(process.state() == Process.State.HALTED, "it goes on after " + request + " requests: "
                    + process.message());
            if (request == REQUESTS / 2) {
                // Put away and read back half way, as a world closed and opened does to it.
                process = Process.restore(program, process.save(), client);
            }
        }

        assertTrue(client.body.contains("Count: " + REQUESTS), "the browser's page is the same one all along: "
                + client.body);
    }

    @Test
    void site_keepsNothingOfTheBrowsersThatLeft() {
        final Client client = new Client();
        final Process process = started(site(), client);
        for (int request = 0; request < REQUESTS; request++) {
            client.cookie = "";
            client.visit(process, "GET", "");
            assertFalse(process.state() == Process.State.HALTED, "it goes on after " + request + " browsers: "
                    + process.message());
        }

        assertTrue(client.body.contains("Count: 0"), "each browser has a page of its own: " + client.body);
    }

    @Test
    void program_thatIsNoSiteKeepsWhatItNeverFreed() {
        final ProgramImage program = image(List.of(new SourceFile("Monitor.sgs", "using System.*; namespace Tests; "
                + "class Monitor : IScript { public void OnInit() { } public void OnTick() { "
                + "for (int i = 0; i < 100; i++) { string dropped = \"row \" + i; } } "
                + "public void OnDestroy() { } }")));
        final Process process = new Process(program, ROOM, IHost.still());
        final Values.Obj script = process.create(program.entryPoint());
        process.begin(script, "OnTick");
        process.step(PLENTY);
        final long once = process.heap().used();
        process.begin(script, "OnTick");
        process.step(PLENTY);

        assertTrue(process.heap().used() > once, "the texts of both rounds are held: it never freed them");
        assertTrue(HeapReach.of(process).size() < 10, "though it can reach none of them");
    }

    private static Process started(final ProgramImage program, final Client client) {
        final Process process = new Process(program, ROOM, client);
        process.begin(process.create(program.entryPoint()), "OnInit");
        process.step(PLENTY);
        assertTrue(process.holdsPort(PORT, false), () -> "the site serves its port: " + process.message());
        return process;
    }

    private static ProgramImage site() {
        final BlazarBuild.Built built = BlazarBuild.assemble(List.of(new SourceText("Counter.blz", COUNTER)));
        assertTrue(built.complaints().isEmpty(), built.complaints().toString());
        final List<SourceFile> files = new ArrayList<>();
        built.files().forEach(one -> files.add(new SourceFile(one.name(), one.text())));
        return image(files);
    }

    private static ProgramImage image(final List<SourceFile> files) {
        final SigmaCompiler.Result compiled = SigmaCompiler.compile(files);
        assertTrue(compiled.ok(), () -> String.join("\n", compiled.lines()));
        final AsmReader reader = new AsmReader(compiled.assembly());
        final AsmProgram listing = reader.read();
        assertFalse(reader.hasProblems(), () -> String.join("\n",
                reader.problems().stream().map(ListingProblem::format).toList()));
        return ProgramImage.of(listing);
    }

    /* The machine round the site, its clock moving, and one browser that keeps the session it is given. */
    private static final class Client implements IHost {

        private long now;
        private long requests;
        private String cookie = "";
        private String body = "";

        @Override
        public long tick() {
            return this.now;
        }

        @Override
        public long dayTime() {
            return this.now;
        }

        @Override
        public long day() {
            return 0;
        }

        @Override
        public IWorldFunction bind(final MemberId id) {
            if (!"HttpRequest".equals(id.owner()) || !"Respond".equals(id.name())) {
                return null;
            }
            return (call, target, arguments, line) -> {
                this.body = String.valueOf(arguments[1]);
                for (final String header : HttpObjects.texts(((Values.Obj) target).get(HttpObjects.REPLY_HEADERS))) {
                    if (header.startsWith("Set-Cookie: ")) {
                        this.cookie = header.substring("Set-Cookie: ".length()).split(";")[0];
                    }
                }
                return null;
            };
        }

        void visit(final Process process, final String method, final String form) {
            this.now += TICKS_BETWEEN;
            this.requests++;
            final List<String> headers = this.cookie.isEmpty() ? List.of() : List.of("Cookie: " + this.cookie);
            final HttpDelivery taken = process.deliverHttpRequest(PORT, this.requests, method, "/counter", headers,
                    form, "10.0.0.9", false);
            assertEquals(HttpDelivery.HANDED, taken.status(), "the request reaches the site");
            process.step(PLENTY);
        }
    }
}
