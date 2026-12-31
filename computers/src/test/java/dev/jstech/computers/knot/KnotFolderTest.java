/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.knot;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class KnotFolderTest {

    private Folder files;
    private KnotFolder knot;
    private long now;

    @BeforeEach
    void setUp() {
        this.files = new Folder();
        this.knot = KnotFolder.make(this.files);
        this.now = 100L;
    }

    /** A folder in memory, with room for so many files. */
    private static final class Folder implements IKnotFiles {

        private final Map<String, String> all = new TreeMap<>();

        @Override
        public String read(final String path) {
            return this.all.get(path);
        }

        @Override
        public boolean write(final String path, final String text) {
            this.all.put(path, text);
            return true;
        }

        @Override
        public void delete(final String path) {
            this.all.remove(path);
        }

        @Override
        public Set<String> sources() {
            return this.all.keySet().stream().filter(path -> !path.startsWith(KnotFolder.OWN))
                    .collect(Collectors.toCollection(TreeSet::new));
        }
    }

    private String commit(final String message, final String... pathsAndTexts) {
        for (int i = 0; i < pathsAndTexts.length; i += 2) {
            this.files.write(pathsAndTexts[i], pathsAndTexts[i + 1]);
            this.knot.add(List.of(pathsAndTexts[i]));
        }
        final KnotFolder.Done done = this.knot.commit("dev", this.now++, message);
        assertTrue(done.ok(), message + " was refused: " + done.refusal());
        return done.commit();
    }

    @Test
    void in_aFolderWithNoRepositoryIsNone() {
        assertNull(KnotFolder.in(new Folder()));
        assertNotNull(KnotFolder.in(this.files));
    }

    @Test
    void state_tellsWhatIsAddedFromWhatIsNot() {
        this.commit("First", "a.sgs", "one\ntwo", "b.sgs", "three");
        this.files.write("a.sgs", "one\n2");
        this.files.write("c.sgs", "new");
        this.knot.add(List.of("a.sgs"));
        this.files.delete("b.sgs");
        final KnotFolder.State state = this.knot.state();
        assertEquals(List.of("a.sgs"), state.added().stream().map(KnotHistory.Changed::path).toList());
        assertEquals(List.of("b.sgs", "c.sgs"), state.left().stream().map(KnotHistory.Changed::path).toList());
        assertEquals(Set.of("c.sgs"), state.fresh());
        assertEquals(1, state.added().getFirst().added());
        assertEquals(1, state.added().getFirst().removed());
    }

    @Test
    void commit_withNothingAddedIsRefused() {
        assertEquals(KnotFolder.Refusal.NOTHING, this.knot.commit("dev", 1L, "x").refusal());
        this.commit("First", "a.sgs", "one");
        this.files.write("a.sgs", "two");
        assertEquals(KnotFolder.Refusal.NOTHING, this.knot.commit("dev", 2L, "not added").refusal());
    }

    @Test
    void commit_ofAFileTakenAwayTakesItOut() {
        this.commit("First", "a.sgs", "one", "b.sgs", "two");
        this.files.delete("b.sgs");
        this.knot.add(List.of("b.sgs"));
        final String second = this.knot.commit("dev", 5L, "Take b away").commit();
        assertEquals(Set.of("a.sgs"), this.knot.history().files(second).keySet());
    }

    @Test
    void switchTo_writesTheFilesOfTheOtherBranch() {
        this.commit("First", "a.sgs", "one");
        assertTrue(this.knot.switchTo("faster", true).ok());
        this.commit("Second", "a.sgs", "two", "only.sgs", "here");
        assertTrue(this.knot.switchTo(KnotFolder.MAIN, false).ok());
        assertEquals("one", this.files.read("a.sgs"));
        assertNull(this.files.read("only.sgs"));
        assertTrue(this.knot.switchTo("faster", false).ok());
        assertEquals("two", this.files.read("a.sgs"));
        assertEquals("here", this.files.read("only.sgs"));
    }

    @Test
    void switchTo_neverWritesOverWhatIsInNoCommit() {
        this.commit("First", "a.sgs", "one");
        this.knot.switchTo("faster", true);
        this.commit("Second", "a.sgs", "two");
        this.files.write("a.sgs", "mine");
        final KnotFolder.Done done = this.knot.switchTo(KnotFolder.MAIN, false);
        assertEquals(KnotFolder.Refusal.WOULD_LOSE, done.refusal());
        assertEquals(List.of("a.sgs"), done.paths());
        assertEquals("mine", this.files.read("a.sgs"));
        assertEquals("faster", this.knot.branch());
    }

    @Test
    void merge_goesOnWhereNothingWasDoneHere() {
        this.commit("First", "a.sgs", "one");
        this.knot.switchTo("faster", true);
        final String second = this.commit("Second", "a.sgs", "two");
        this.knot.switchTo(KnotFolder.MAIN, false);
        assertEquals(second, this.knot.merge(second, "faster", "dev", 9L).commit());
        assertEquals("two", this.files.read("a.sgs"));
        assertEquals(KnotFolder.Refusal.SAME, this.knot.merge(second, "faster", "dev", 9L).refusal());
    }

    @Test
    void merge_bringsWhatEachSideDidToDifferentPlaces() {
        this.commit("First", "a.sgs", "1\n2\n3\n4\n5", "b.sgs", "b");
        this.knot.switchTo("faster", true);
        this.commit("Top", "a.sgs", "one\n2\n3\n4\n5");
        final String other = this.knot.head();
        this.knot.switchTo(KnotFolder.MAIN, false);
        final String mine = this.commit("Foot", "a.sgs", "1\n2\n3\n4\nfive");
        final KnotFolder.Done done = this.knot.merge(other, "faster", "dev", 20L);
        assertTrue(done.ok());
        assertEquals("one\n2\n3\n4\nfive", this.files.read("a.sgs"));
        assertEquals(List.of(mine, other), this.knot.history().commit(done.commit()).parents());
        assertTrue(this.knot.state().clean());
    }

    @Test
    void merge_ofTheSameLinesWaitsToBeSettled() {
        this.commit("First", "a.sgs", "wait = 100;\nend");
        this.knot.switchTo("faster", true);
        this.commit("Sixty", "a.sgs", "wait = 60;\nend");
        final String other = this.knot.head();
        this.knot.switchTo(KnotFolder.MAIN, false);
        this.commit("Two hundred", "a.sgs", "wait = 200;\nend");
        final KnotFolder.Done done = this.knot.merge(other, "faster", "dev", 20L);
        assertEquals(KnotFolder.Refusal.UNSETTLED, done.refusal());
        assertEquals("<<<<<<< main\nwait = 200;\n=======\nwait = 60;\n>>>>>>> faster\nend", this.files.read("a.sgs"));
        assertEquals(List.of("a.sgs"), this.knot.merging().unsettled());
        assertEquals(KnotFolder.Refusal.UNSETTLED, this.knot.commit("dev", 21L, "early").refusal());
        assertEquals(KnotMerge.From.UNSETTLED, this.knot.sides("a.sgs").getFirst().from());
        this.files.write("a.sgs", "wait = 60;\nend");
        assertTrue(this.knot.settle("a.sgs"));
        final KnotFolder.Done made = this.knot.commit("dev", 22L, "Merge faster");
        assertTrue(made.ok());
        assertTrue(this.knot.history().commit(made.commit()).merges());
        assertNull(this.knot.merging());
    }

    @Test
    void leaveMerge_putsTheFilesBack() {
        this.commit("First", "a.sgs", "1");
        this.knot.switchTo("faster", true);
        this.commit("Other", "a.sgs", "2", "new.sgs", "n");
        final String other = this.knot.head();
        this.knot.switchTo(KnotFolder.MAIN, false);
        this.commit("Mine", "a.sgs", "3");
        this.knot.merge(other, "faster", "dev", 20L);
        assertTrue(this.knot.leaveMerge());
        assertEquals("3", this.files.read("a.sgs"));
        assertNull(this.files.read("new.sgs"));
        assertTrue(this.knot.state().clean());
    }

    @Test
    void push_sendsWhatIsMissingAndRefusesToLoseTheOthersCommits() {
        this.commit("First", "a.sgs", "one");
        final KnotShelf hub = new KnotShelf();
        assertEquals(KnotWire.Sent.NEW_BRANCH, KnotWire.push(this.knot, hub, KnotFolder.MAIN, this.knot.head()));
        assertEquals(KnotWire.Sent.UP_TO_DATE, KnotWire.push(this.knot, hub, KnotFolder.MAIN, this.knot.head()));
        final Folder second = new Folder();
        final KnotFolder clone = KnotFolder.make(second);
        assertTrue(KnotWire.fetch(hub, clone, "origin"));
        assertTrue(clone.merge(clone.seen("origin"), "origin/main", "kai", 1L).ok());
        assertEquals("one", second.read("a.sgs"));
        second.write("a.sgs", "by kai");
        clone.add(List.of("a.sgs"));
        clone.commit("kai", 200L, "Kai's");
        assertEquals(KnotWire.Sent.MOVED, KnotWire.push(clone, hub, KnotFolder.MAIN, clone.head()));
        this.commit("Mine", "b.sgs", "two");
        assertEquals(KnotWire.Sent.BEHIND, KnotWire.push(this.knot, hub, KnotFolder.MAIN, this.knot.head()));
        KnotWire.fetch(hub, this.knot, "origin");
        assertTrue(this.knot.merge(this.knot.seen("origin"), "origin/main", "dev", 300L).ok());
        assertEquals(KnotWire.Sent.MOVED, KnotWire.push(this.knot, hub, KnotFolder.MAIN, this.knot.head()));
        assertEquals("by kai", new KnotHistory(hub).text(this.knot.head(), "a.sgs"));
    }

    @Test
    void remotes_areKeptAndForgotten() {
        this.knot.remote("origin", "http://hub.old-iron.com/dev/netdesk");
        assertEquals(Map.of("origin", "http://hub.old-iron.com/dev/netdesk"), this.knot.remotes());
        this.knot.point(IKnotStore.REMOTES + "origin/main", "abc");
        this.knot.remote("origin", null);
        assertTrue(this.knot.remotes().isEmpty());
        assertTrue(this.knot.refs().isEmpty());
    }

    @Test
    void name_refusesWhatWouldNotBeOne() {
        assertTrue(KnotFolder.name("faster-trains"));
        assertFalse(KnotFolder.name(""));
        assertFalse(KnotFolder.name("two words"));
        assertFalse(KnotFolder.name("../up"));
    }

    @Test
    void log_putsNoCommitBeforeOneThatCameAfterIt() {
        final String first = this.commit("First", "a.sgs", "1");
        this.knot.switchTo("names", true);
        this.now = 50L;
        final String side = this.commit("Side, by a clock behind", "b.sgs", "2");
        this.knot.switchTo(KnotFolder.MAIN, false);
        this.now = 300L;
        final String main = this.commit("Main", "c.sgs", "3");
        final String both = this.knot.merge(side, "names", "dev", 301L).commit();
        final List<String> log = this.knot.history().log(both, 10).stream().map(KnotCommit::id).toList();
        assertEquals(List.of(both, main, side, first), log);
        assertEquals(2, this.knot.history().ahead(both, main));
        assertEquals(first, this.knot.history().parted(main, side));
    }

    @Test
    void graph_keepsMainInTheFirstColumn() {
        this.commit("First", "a.sgs", "1");
        final String main = this.commit("Second", "a.sgs", "2");
        this.knot.switchTo("faster", true);
        this.commit("Third", "a.sgs", "3");
        final List<KnotGraph.Row> rows = KnotGraph.of(this.knot.history().log(this.knot.head(), 10), main);
        assertEquals(List.of(1, 0, 0), rows.stream().map(KnotGraph.Row::column).toList());
        assertTrue(rows.getFirst().lines().contains(new KnotGraph.Line(-1, 0, 1)), rows.getFirst().lines().toString());
    }

    @Test
    void graph_goesStraightDownMainPastWhatLeftIt() {
        this.commit("First", "a.sgs", "1");
        this.knot.switchTo("side", true);
        final String side = this.commit("Side", "b.sgs", "1");
        this.knot.switchTo(KnotFolder.MAIN, false);
        this.commit("Second", "a.sgs", "2");
        this.knot.merge(side, "side", "ada", 50L);
        final List<KnotGraph.Row> rows = KnotGraph.of(this.knot.history().log(this.knot.head(), 10), this.knot.head());
        assertEquals(4, rows.size());
        for (final KnotGraph.Row row : rows) {
            assertEquals(row.commit().title().equals("Side") ? 1 : 0, row.column(), row.commit().title());
        }
    }

    @Test
    void shown_leavesOutWhatNothingHappenedTo() {
        final String before = "1\n2\n3\n4\n5\n6\n7\n8\n9\n10\n11\n12\n13\n14\n15\n16\n17\n18\n19\n20";
        final List<KnotDiff.Line> all = KnotDiff.of(before, before.replace("2\n3", "two\n3").replace("\n18", "\n"));
        final List<KnotDiff.Line> shown = KnotDiff.shown(all);
        assertTrue(shown.size() < all.size());
        assertEquals(1, KnotDiff.count(shown, KnotDiff.Kind.HEAD));
    }
}
