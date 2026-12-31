/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.diagram.automation;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.diagram.Drawing;
import dev.jstech.computers.diagram.Drawing.Line;
import dev.jstech.computers.diagram.Drawing.Shape;
import dev.jstech.computers.diagram.automation.AutomationJobs.Job;
import dev.jstech.computers.diagram.automation.AutomationJobs.Trouble;
import dev.jstech.computers.program.iql.IqlParser;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class AutomationJobsTest {

    private static final String PLATE = "item|jscore:steel_plate";
    private static final String COKE = "item|jscore:coke_lump";

    @Test
    void of_aQuestion_makesAJobOfItsYesAndOneOfItsNo() {
        final List<Job> jobs = AutomationJobs.of(steel()).jobs();

        assertEquals(List.of("CREATE JOB steel_plate_low AS CRAFT 640 jscore:steel_plate"
                        + " WHEN qty(jscore:steel_plate) < 640 AND qty(jscore:coke_lump) >= 320",
                "CREATE JOB coke_lump_low AS RECEIVE 320 jscore:coke_lump FROM NETWORK 'Old Iron'"
                        + " WHEN qty(jscore:steel_plate) < 640 AND qty(jscore:coke_lump) < 320"),
                jobs.stream().map(Job::written).toList());
        assertEquals(List.of(1, 2, 3), jobs.getFirst().path());
        assertEquals(List.of(1, 2, 4), jobs.getLast().path());
    }

    @Test
    void holds_goesByWhatTheNetworkHasNow() {
        final List<Job> jobs = AutomationJobs.of(steel()).jobs();
        final Map<String, Long> now = Map.of(PLATE, 12L, COKE, 4_000L);

        assertTrue(jobs.getFirst().holds(now, "12:00", "Monday"));
        assertFalse(jobs.getLast().holds(now, "12:00", "Monday"));
    }

    @Test
    void of_whatIsDoneInTurn_isOneJob() {
        final Drawing drawing = new Drawing(Drawing.Kind.AUTOMATION, "Every week");
        when(drawing, AutomationJobs.CLOCK).say(AutomationJobs.CLOCK, "02:00").say(AutomationJobs.DAY, "Sunday");
        todo(drawing, AutomationJobs.BACKUP).say(AutomationJobs.NAME, "Nightly");
        drawing.add(AutomationJobs.TELL, 0, 0).say(AutomationJobs.WORDS, "The week's copy is made");
        join(drawing, 1, 2, AutomationJobs.THEN);
        join(drawing, 2, 3, AutomationJobs.THEN);

        final Job job = AutomationJobs.of(drawing).jobs().getFirst();

        assertEquals("CREATE JOB nightly_week AS { BACKUP Nightly; TELL \"The week's copy is made\" }"
                + " WHEN weekday = 'Sunday' AND clock = '02:00'", job.written());
        assertEquals("02:00", job.clock());
        assertEquals("Sunday", job.day());
    }

    @Test
    void of_anEvent_goesByTheEventAlone() {
        final Drawing drawing = new Drawing(Drawing.Kind.AUTOMATION, "Storms");
        when(drawing, AutomationJobs.EVENT).say(AutomationJobs.EVENT, "jsspace:solar_storm");
        todo(drawing, AutomationJobs.BUS).say(AutomationJobs.NAME, "Ore in").say(AutomationJobs.STATE, "off");
        join(drawing, 1, 2, AutomationJobs.THEN);

        assertEquals("CREATE JOB ore_in_coming AS SET BUS 'Ore in' OFF WHEN EVENT jsspace:solar_storm COMING",
                AutomationJobs.of(drawing).jobs().getFirst().written());

        drawing.add(AutomationJobs.IF, 0, 0).say(AutomationJobs.THING, COKE).say(AutomationJobs.AMOUNT, "1");
        drawing.part(drawing.lines().getFirst());
        join(drawing, 1, 3, AutomationJobs.THEN);
        join(drawing, 3, 2, AutomationJobs.YES);

        assertEquals(List.of(new Trouble(1, Trouble.Kind.ONE_OR_THE_OTHER)),
                AutomationJobs.of(drawing).troubles());
    }

    @Test
    void of_whatIsNotFinished_saysWhereAndWhat() {
        final Drawing drawing = new Drawing(Drawing.Kind.AUTOMATION, "x");
        when(drawing, AutomationJobs.BELOW);
        todo(drawing, AutomationJobs.CRAFT);

        final AutomationJobs.Reading read = AutomationJobs.of(drawing);

        assertTrue(read.jobs().isEmpty());
        assertEquals(List.of(new Trouble(1, Trouble.Kind.UNFINISHED), new Trouble(1, Trouble.Kind.LEADS_NOWHERE),
                new Trouble(2, Trouble.Kind.NEVER_REACHED)), read.troubles());
    }

    /** Every statement a drawing can make is one the network's language reads. */
    @Test
    void written_isReadByTheLanguage() {
        final Drawing drawing = steel();
        todo(drawing, AutomationJobs.REDSTONE).say(AutomationJobs.NAME, "Alarm").say(AutomationJobs.STATE, "on");
        todo(drawing, AutomationJobs.STATEMENT).say(AutomationJobs.WORDS, "SCRUB;");
        drawing.add(AutomationJobs.TELL, 0, 0).say(AutomationJobs.WORDS, "Low on steel")
                .say(AutomationJobs.ROOM, "Factory");
        join(drawing, 3, 5, AutomationJobs.THEN);
        join(drawing, 5, 6, AutomationJobs.THEN);
        join(drawing, 6, 7, AutomationJobs.THEN);

        for (final Job job : AutomationJobs.of(drawing).jobs()) {
            assertTrue(IqlParser.tryParse(job.written()).ok(), job.written());
        }
        for (final Shape shape : drawing.shapes()) {
            final String statement = AutomationJobs.statement(shape);
            assertTrue(statement == null || IqlParser.tryParse(statement).ok(), statement);
        }
    }

    @Test
    void of_aRing_ends() {
        final Drawing drawing = steel();
        join(drawing, 3, 1, AutomationJobs.THEN);
        join(drawing, 3, 2, AutomationJobs.THEN);

        assertEquals(2, AutomationJobs.of(drawing).jobs().size());
    }

    private static Drawing steel() {
        final Drawing out = new Drawing(Drawing.Kind.AUTOMATION, "Night shift");
        when(out, AutomationJobs.BELOW).say(AutomationJobs.THING, PLATE).say(AutomationJobs.AMOUNT, "640");
        out.add(AutomationJobs.IF, 0, 0).say(AutomationJobs.KIND, AutomationJobs.ABOVE)
                .say(AutomationJobs.THING, COKE).say(AutomationJobs.AMOUNT, "320");
        todo(out, AutomationJobs.CRAFT).say(AutomationJobs.THING, PLATE).say(AutomationJobs.AMOUNT, "640");
        todo(out, AutomationJobs.BRING).say(AutomationJobs.THING, COKE).say(AutomationJobs.AMOUNT, "320")
                .say(AutomationJobs.FROM, "Old Iron");
        join(out, 1, 2, AutomationJobs.THEN);
        join(out, 2, 3, AutomationJobs.YES);
        join(out, 2, 4, AutomationJobs.NO);
        return out;
    }

    private static Shape when(final Drawing drawing, final String kind) {
        return drawing.add(AutomationJobs.WHEN, 0, 0).say(AutomationJobs.KIND, kind);
    }

    private static Shape todo(final Drawing drawing, final String kind) {
        return drawing.add(AutomationJobs.DO, 0, 0).say(AutomationJobs.KIND, kind);
    }

    private static void join(final Drawing drawing, final int from, final int to, final String kind) {
        drawing.join(new Line(from, to, kind, ""));
    }
}
