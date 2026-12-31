/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.knot;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import org.jetbrains.annotations.Nullable;

/**
 * A repository in a folder of a machine: its files as they are being worked on, and everything it was, in the folder's
 * own {@code .knot}. It needs no network and no hub; the remotes it knows are addresses to send to and bring from.
 *
 * <p>{@code .knot} holds {@code HEAD}, the branch in hand; {@code refs}, every name and its commit; {@code index}, the
 * files as the next commit will have them; {@code config}, the remotes; {@code MERGE} while two branches are being
 * brought together; and {@code objects}, every version of everything by its id. A file somebody edited into nonsense
 * there reads as if it were not there.
 */
public final class KnotFolder implements IKnotStore {

    private final IKnotFiles files;
    private final KnotHistory history = new KnotHistory(this);
    /** The name of the folder with all of it. */
    public static final String OWN = ".knot";
    public static final String MAIN = "main";
    private static final String HEAD = OWN + "/HEAD";
    private static final String REFS = OWN + "/refs";
    private static final String INDEX = OWN + "/index";
    private static final String CONFIG = OWN + "/config";
    private static final String MERGE = OWN + "/MERGE";
    private static final String FETCHED = OWN + "/FETCHED";
    private static final String OBJECTS = OWN + "/objects/";
    private static final String REMOTE = "remote ";
    private static final int MOST_NAME = 40;

    private KnotFolder(final IKnotFiles files) {
        this.files = files;
    }

    /** The repository in {@code files}, or null when the folder is none. */
    @Nullable
    public static KnotFolder in(final IKnotFiles files) {
        return files.read(HEAD) == null ? null : new KnotFolder(files);
    }

    /** Makes one there with nothing in it; the one there already is given as it is. Null when the disk took it not. */
    @Nullable
    public static KnotFolder make(final IKnotFiles files) {
        final KnotFolder there = in(files);
        return there != null ? there : files.write(HEAD, MAIN) ? new KnotFolder(files) : null;
    }

    // what it keeps

    @Nullable
    @Override
    public String object(final String id) {
        return this.files.read(OBJECTS + id);
    }

    @Override
    public boolean keep(final String id, final String content) {
        return this.object(id) != null || this.files.write(OBJECTS + id, content);
    }

    @Override
    public Map<String, String> refs() {
        return pairs(this.files.read(REFS), ' ');
    }

    @Override
    public boolean point(final String ref, @Nullable final String commit) {
        final Map<String, String> all = this.refs();
        if (commit == null) {
            all.remove(ref);
        } else {
            all.put(ref, commit);
        }
        return this.files.write(REFS, written(all, ' '));
    }

    public KnotHistory history() {
        return this.history;
    }

    // where it is

    /** The branch in hand, though nothing may have been committed on it yet. */
    public String branch() {
        final String head = this.files.read(HEAD);
        return head == null || head.isBlank() ? MAIN : head.strip();
    }

    /** The commit the branch in hand is at, or null before its first. */
    @Nullable
    public String head() {
        return this.refs().get(HEADS + this.branch());
    }

    /** The branches here, by name, each with the commit it is at. */
    public Map<String, String> branches() {
        final Map<String, String> out = new TreeMap<>();
        this.refs().forEach((ref, commit) -> {
            if (ref.startsWith(HEADS)) {
                out.put(ref.substring(HEADS.length()), commit);
            }
        });
        return out;
    }

    /** What a remote had of the branch in hand when it was last asked, or null. */
    @Nullable
    public String seen(final String remote) {
        return this.refs().get(REMOTES + remote + "/" + this.branch());
    }

    /** The remotes, by name, each with its address. */
    public Map<String, String> remotes() {
        final Map<String, String> out = new LinkedHashMap<>();
        final String config = this.files.read(CONFIG);
        if (config != null) {
            for (final String line : config.split("\n")) {
                final int gap = line.startsWith(REMOTE) ? line.indexOf(' ', REMOTE.length()) : -1;
                if (gap > 0) {
                    out.put(line.substring(REMOTE.length(), gap), line.substring(gap + 1).strip());
                }
            }
        }
        return out;
    }

    /** Knows a remote by {@code name} at {@code address}, or forgets it for null. */
    public boolean remote(final String name, @Nullable final String address) {
        final Map<String, String> all = this.remotes();
        if (address == null) {
            all.remove(name);
            for (final String ref : this.refs().keySet()) {
                if (ref.startsWith(REMOTES + name + "/")) {
                    this.point(ref, null);
                }
            }
        } else {
            all.put(name, address);
        }
        final StringBuilder out = new StringBuilder();
        all.forEach((one, at) -> out.append(REMOTE).append(one).append(' ').append(at).append('\n'));
        return this.files.write(CONFIG, out.toString());
    }

    /** The world's day time its remotes were last asked at, or -1 when they never were. */
    public long fetched() {
        final String at = this.files.read(FETCHED);
        try {
            return at == null ? -1L : Long.parseLong(at.strip());
        } catch (final NumberFormatException edited) {
            return -1L;
        }
    }

    public void fetched(final long at) {
        this.files.write(FETCHED, Long.toString(at));
    }

    /** A name a branch, a tag or a remote may have: letters, figures, dots, dashes and underscores. */
    public static boolean name(final String typed) {
        return !typed.isEmpty() && typed.length() <= MOST_NAME && typed.matches("[A-Za-z0-9][A-Za-z0-9._-]*");
    }

    /** The commit a name says: a branch, a tag, a remote's branch as {@code origin/main}, or an id's first letters. */
    @Nullable
    public String named(final String typed) {
        final Map<String, String> refs = this.refs();
        for (final String kind : List.of(HEADS, TAGS, REMOTES)) {
            if (refs.containsKey(kind + typed)) {
                return refs.get(kind + typed);
            }
        }
        return KnotCommit.named(this.history.reach(refs.values()), typed).orElse(null);
    }

    // what is being worked on

    /** Every file as it is now, by path. */
    public Map<String, String> now() {
        final Map<String, String> out = new TreeMap<>();
        // A file already in the repository is one of its own wherever it stands, in a build's folder too.
        for (final String path : union(this.files.sources(), this.staged().keySet())) {
            final String text = this.files.read(path);
            if (text != null) {
                out.put(path, text);
            }
        }
        return out;
    }

    /** The files as the next commit will have them: what was added since the last one, and the rest as it left them. */
    public Map<String, String> staged() {
        final String index = this.files.read(INDEX);
        return index == null ? new TreeMap<>(this.history.files(this.head())) : KnotHistory.tree(index);
    }

    /**
     * What is different: from the last commit to what is added, and from what is added to the files as they are.
     *
     * @param added what the next commit saves
     * @param left  what it does not, a file never added among them
     * @param fresh the ones among those Knot was never told of
     */
    public record State(List<KnotHistory.Changed> added, List<KnotHistory.Changed> left, Set<String> fresh) {

        public boolean clean() {
            return this.added.isEmpty() && this.left.isEmpty();
        }
    }

    public State state() {
        final Map<String, String> last = this.history.files(this.head());
        final Map<String, String> staged = this.staged();
        final Map<String, String> now = this.now();
        final List<KnotHistory.Changed> added = new ArrayList<>();
        for (final String path : union(last.keySet(), staged.keySet())) {
            compare(added, path, this.text(last.get(path)), this.text(staged.get(path)));
        }
        final List<KnotHistory.Changed> left = new ArrayList<>();
        final Set<String> fresh = new TreeSet<>();
        for (final String path : union(staged.keySet(), now.keySet())) {
            if (!staged.containsKey(path)) {
                fresh.add(path);
            }
            compare(left, path, this.text(staged.get(path)), now.get(path));
        }
        return new State(added, left, fresh);
    }

    /** Has the next commit save {@code paths} as they are now, one that is gone as gone; false for want of room. */
    public boolean add(final Collection<String> paths) {
        final Map<String, String> index = this.staged();
        for (final String path : paths) {
            final String text = this.files.read(path);
            if (text == null) {
                index.remove(path);
                continue;
            }
            final String id = KnotIds.ofFile(text);
            if (!this.keep(id, text)) {
                return false;
            }
            index.put(path, id);
        }
        return this.files.write(INDEX, KnotCommit.tree(index));
    }

    /** Leaves {@code paths} out of the next commit, the files themselves untouched. */
    public boolean leaveOut(final Collection<String> paths) {
        final Map<String, String> last = this.history.files(this.head());
        final Map<String, String> index = this.staged();
        for (final String path : paths) {
            if (last.containsKey(path)) {
                index.put(path, last.get(path));
            } else {
                index.remove(path);
            }
        }
        return this.files.write(INDEX, KnotCommit.tree(index));
    }

    /** Why a commit, a switch or a merge was not made. */
    public enum Refusal {
        NOTHING,
        UNSETTLED,
        NO_ROOM,
        WOULD_LOSE,
        NO_SUCH,
        MERGING,
        SAME
    }

    /** What came of one: the commit it left the branch at, or why it was refused, and the files that speaks of. */
    public record Done(@Nullable String commit, @Nullable Refusal refusal, List<String> paths) {

        static Done at(@Nullable final String commit) {
            return new Done(commit, null, List.of());
        }

        static Done not(final Refusal why, final Collection<String> paths) {
            return new Done(null, why, List.copyOf(paths));
        }

        public boolean ok() {
            return this.refusal == null;
        }
    }

    /** Saves what was added as one commit on the branch in hand. */
    public Done commit(final String author, final long at, final String message) {
        final Merging merging = this.merging();
        final Map<String, String> staged = this.staged();
        if (merging != null && !merging.unsettled().isEmpty()) {
            return Done.not(Refusal.UNSETTLED, merging.unsettled());
        }
        final String head = this.head();
        if (merging == null && staged.equals(this.history.files(head)) && head != null
                || head == null && staged.isEmpty()) {
            return Done.not(Refusal.NOTHING, List.of());
        }
        final List<String> parents = new ArrayList<>(2);
        if (head != null) {
            parents.add(head);
        }
        if (merging != null) {
            parents.add(merging.other());
        }
        return this.save(parents, staged, author, at, message);
    }

    private Done save(final List<String> parents, final Map<String, String> tree, final String author, final long at,
                      final String message) {
        final String written = KnotCommit.tree(tree);
        final String treeId = KnotIds.of("tree", written);
        final KnotCommit made = KnotCommit.of(parents, treeId, author, at, message);
        if (!this.keep(treeId, written) || !this.keep(made.id(), made.written())
                || !this.point(HEADS + this.branch(), made.id())) {
            return Done.not(Refusal.NO_ROOM, List.of());
        }
        this.files.delete(INDEX);
        this.files.delete(MERGE);
        return Done.at(made.id());
    }

    // branches

    /** Takes the branch {@code name} in hand, the files written as it has them; {@code make} begins it here. */
    public Done switchTo(final String name, final boolean make) {
        if (this.merging() != null) {
            return Done.not(Refusal.MERGING, List.of());
        }
        final Map<String, String> branches = this.branches();
        if (make) {
            if (branches.containsKey(name)) {
                return Done.not(Refusal.SAME, List.of(name));
            }
            final String head = this.head();
            return (head == null || this.point(HEADS + name, head)) && this.files.write(HEAD, name) ? Done.at(head)
                    : Done.not(Refusal.NO_ROOM, List.of());
        }
        String to = branches.get(name);
        if (to == null) {
            // One only a remote has is begun here where the remote has it.
            for (final Map.Entry<String, String> ref : this.refs().entrySet()) {
                if (ref.getKey().startsWith(REMOTES) && ref.getKey().endsWith("/" + name)) {
                    to = ref.getValue();
                }
            }
            if (to == null) {
                return Done.not(Refusal.NO_SUCH, List.of(name));
            }
        }
        final List<String> lost = this.lost(to);
        if (!lost.isEmpty()) {
            return Done.not(Refusal.WOULD_LOSE, lost);
        }
        final String refused = this.refused(this.head(), to);
        if (refused != null || !this.point(HEADS + name, to) || !this.files.write(HEAD, name)) {
            return Done.not(Refusal.NO_ROOM, refused == null ? List.of() : List.of(refused));
        }
        this.files.delete(INDEX);
        return Done.at(to);
    }

    /** Takes a branch away; the one in hand stays. */
    public Done drop(final String name) {
        if (name.equals(this.branch())) {
            return Done.not(Refusal.SAME, List.of(name));
        }
        if (!this.branches().containsKey(name)) {
            return Done.not(Refusal.NO_SUCH, List.of(name));
        }
        this.point(HEADS + name, null);
        return Done.at(null);
    }

    // bringing two together

    /**
     * Two branches being brought together.
     *
     * @param other     the commit brought in
     * @param name      what it was called
     * @param unsettled the files both sides changed in the same place, still to be settled
     */
    public record Merging(String other, String name, List<String> unsettled) {
    }

    @Nullable
    public Merging merging() {
        final String written = this.files.read(MERGE);
        if (written == null) {
            return null;
        }
        final String[] lines = written.split("\n");
        final int gap = lines[0].indexOf(' ');
        return gap < 0 ? null : new Merging(lines[0].substring(0, gap), lines[0].substring(gap + 1),
                List.of(lines).subList(1, lines.length).stream().filter(line -> !line.isBlank()).toList());
    }

    /**
     * Brings the commit {@code other}, called {@code name}, into the branch in hand. Where nothing was done here since
     * they parted the branch goes on to it; where both changed the same lines of a file the file is left with both
     * sides between marks, to be settled, added and committed.
     */
    public Done merge(final String other, final String name, final String author, final long at) {
        if (this.merging() != null) {
            return Done.not(Refusal.MERGING, List.of());
        }
        final String head = this.head();
        if (head != null && this.history.before(other, head)) {
            return Done.not(Refusal.SAME, List.of());
        }
        if (head == null || this.history.before(head, other)) {
            final List<String> lost = this.lost(other);
            if (!lost.isEmpty()) {
                return Done.not(Refusal.WOULD_LOSE, lost);
            }
            final String refused = this.refused(head, other);
            if (refused != null || !this.point(HEADS + this.branch(), other)) {
                return Done.not(Refusal.NO_ROOM, refused == null ? List.of() : List.of(refused));
            }
            this.files.delete(INDEX);
            return Done.at(other);
        }
        final State state = this.state();
        final List<String> dirty = new ArrayList<>();
        state.added().forEach(one -> dirty.add(one.path()));
        state.left().stream().filter(one -> !state.fresh().contains(one.path())).forEach(one -> dirty.add(one.path()));
        if (!dirty.isEmpty()) {
            return Done.not(Refusal.WOULD_LOSE, dirty);
        }
        return this.together(head, other, name, author, at);
    }

    private Done together(final String head, final String other, final String name, final String author,
                          final long at) {
        final KnotMerge.Trees both = KnotMerge.trees(this, this.history, head, other, this.branch(), name);
        for (final Map.Entry<String, String> file : both.texts().entrySet()) {
            if (file.getValue() == null) {
                this.files.delete(file.getKey());
            } else if (!this.files.write(file.getKey(), file.getValue())) {
                return Done.not(Refusal.NO_ROOM, List.of(file.getKey()));
            }
        }
        if (both.unsettled().isEmpty()) {
            return this.save(List.of(head, other), both.tree(), author, at, "Merge " + name);
        }
        this.files.write(INDEX, KnotCommit.tree(both.tree()));
        this.files.write(MERGE, other + " " + name + "\n" + String.join("\n", both.unsettled()));
        return Done.not(Refusal.UNSETTLED, both.unsettled());
    }

    /** Says a file both sides changed reads as it is now, which is what adding one does. */
    public boolean settle(final String path) {
        final Merging merging = this.merging();
        if (merging == null || !this.add(List.of(path))) {
            return false;
        }
        final List<String> left = new ArrayList<>(merging.unsettled());
        left.remove(path);
        return this.files.write(MERGE, merging.other() + " " + merging.name() + "\n" + String.join("\n", left));
    }

    /** The two sides of a file being settled, and what it was before. */
    public List<KnotMerge.Part> sides(final String path) {
        final Merging merging = this.merging();
        final String head = this.head();
        if (merging == null || head == null) {
            return List.of();
        }
        final String parted = this.history.parted(head, merging.other());
        return KnotMerge.of(this.history.text(parted, path), this.history.text(head, path),
                this.history.text(merging.other(), path));
    }

    /** Leaves a merge: the files go back to what the branch in hand has. */
    public boolean leaveMerge() {
        final Merging merging = this.merging();
        if (merging == null) {
            return false;
        }
        final Map<String, String> ours = this.history.files(this.head());
        for (final String path : union(ours.keySet(), this.history.files(merging.other()).keySet())) {
            if (ours.containsKey(path)) {
                this.files.write(path, this.text(ours.get(path)));
            } else {
                this.files.delete(path);
            }
        }
        this.files.delete(INDEX);
        this.files.delete(MERGE);
        return true;
    }

    /** Puts the files {@code paths} back as the last commit left them. */
    public void restore(final Collection<String> paths) {
        final Map<String, String> last = this.history.files(this.head());
        for (final String path : paths) {
            final String text = this.text(last.get(path));
            if (text == null) {
                this.files.delete(path);
            } else {
                this.files.write(path, text);
            }
        }
        this.leaveOut(paths);
    }

    // the pieces

    /** The files whose changes, in no commit, writing the commit {@code to} would write over. */
    private List<String> lost(final String to) {
        final Map<String, String> last = this.history.files(this.head());
        final Map<String, String> next = this.history.files(to);
        final List<String> out = new ArrayList<>();
        this.now().forEach((path, text) -> {
            final String id = KnotIds.ofFile(text);
            if (!id.equals(last.get(path)) && !id.equals(next.get(path))
                    && !same(last.get(path), next.get(path))) {
                out.add(path);
            }
        });
        return out;
    }

    /**
     * Writes the files that differ between two commits as the second has them; answers the one the disk did not take,
     * or null when it took them all.
     */
    @Nullable
    private String refused(@Nullable final String from, final String to) {
        final Map<String, String> was = this.history.files(from);
        final Map<String, String> is = this.history.files(to);
        for (final String path : union(was.keySet(), is.keySet())) {
            if (same(was.get(path), is.get(path))) {
                continue;
            }
            if (!is.containsKey(path)) {
                this.files.delete(path);
            } else if (!this.files.write(path, this.text(is.get(path)))) {
                return path;
            }
        }
        return null;
    }

    @Nullable
    private String text(@Nullable final String id) {
        return id == null ? null : this.object(id);
    }

    private static void compare(final List<KnotHistory.Changed> out, final String path, @Nullable final String was,
                                @Nullable final String is) {
        if (was == null ? is == null : was.equals(is)) {
            return;
        }
        final List<KnotDiff.Line> lines = KnotDiff.of(was, is);
        out.add(new KnotHistory.Changed(path, was == null ? KnotHistory.Kind.ADDED : is == null
                ? KnotHistory.Kind.DELETED : KnotHistory.Kind.MODIFIED, KnotDiff.count(lines, KnotDiff.Kind.ADDED),
                KnotDiff.count(lines, KnotDiff.Kind.REMOVED)));
    }

    private static boolean same(@Nullable final String one, @Nullable final String other) {
        return one == null ? other == null : one.equals(other);
    }

    private static Set<String> union(final Collection<String> one, final Collection<String> other) {
        final Set<String> out = new TreeSet<>(one);
        out.addAll(other);
        return new LinkedHashSet<>(out);
    }

    private static Map<String, String> pairs(@Nullable final String written, final char between) {
        final Map<String, String> out = new LinkedHashMap<>();
        if (written != null) {
            for (final String line : written.split("\n")) {
                final int gap = line.indexOf(between);
                if (gap > 0) {
                    out.put(line.substring(0, gap), line.substring(gap + 1).strip());
                }
            }
        }
        return out;
    }

    private static String written(final Map<String, String> pairs, final char between) {
        final StringBuilder out = new StringBuilder();
        pairs.forEach((name, value) -> out.append(name).append(between).append(value).append('\n'));
        return out.toString();
    }
}
