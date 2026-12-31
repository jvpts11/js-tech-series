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
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import org.jetbrains.annotations.Nullable;

/**
 * A KnotHub: the repositories people keep on one server, each somebody's, open to whoever reaches the hub or only to
 * its owner and the people they add, with its issues, the merges asked of it, its releases, its stars and its forks.
 * Who somebody is, is the hub's machine's to know; here they are a name.
 */
public final class KnotHub {

    private final Map<String, Repo> repos = new LinkedHashMap<>();
    private final Map<String, Person> people = new LinkedHashMap<>();
    private long version;
    /** Whose repositories are the network's own: every one on it may write there. */
    public static final String NETWORK = "network";
    /** The repository a file pushed by itself goes into. */
    public static final String FILES = "files";
    public static final int MOST_ABOUT = 120;
    public static final int MOST_TITLE = 80;
    public static final int MOST_WORDS = 1_000;
    public static final int MOST_TOPICS = 6;
    private static final String README = "README.md";

    /** Why something asked of the hub was not done. */
    public enum Refusal {
        BAD_NAME,
        TAKEN,
        NO_SUCH,
        NOT_YOURS,
        NO_FORKS,
        NOTHING,
        UNSETTLED
    }

    /** Somebody who has something here: what they say of themselves, and since when. */
    public record Person(String name, String about, long since) {
    }

    /** What somebody wrote under an issue or a merge. */
    public record Word(String author, long at, String text) {
    }

    /** Something to be done, or put right, in a repository. */
    public record Issue(int number, String title, String author, long at, boolean open, List<Word> words) {

        public Issue {
            words = List.copyOf(words);
        }
    }

    /**
     * Somebody asking that a branch be brought into another.
     *
     * @param from  the repository the branch is in, as {@code owner/name}: this one, or a fork of it
     * @param done  the commit it was brought in by, or empty while it was not
     */
    public record Ask(int number, String title, String author, long at, String from, String branch, String into,
                      boolean open, String done, List<Word> words) {

        public Ask {
            words = List.copyOf(words);
        }
    }

    /** A version somebody gave out: its tag, what they said of it, and whether the Mirror has it. */
    public record Release(String tag, String notes, String author, long at, String commit, boolean mirrored) {
    }

    /** How a new repository begins. */
    public record Start(String about, boolean open, boolean readme, boolean issues, boolean forks) {
    }

    /** One repository. */
    public static final class Repo {

        private final String owner;
        private final String name;
        private final KnotShelf shelf;
        private final long since;
        private String about = "";
        private List<String> topics = List.of();
        private boolean open = true;
        private boolean issuesOn = true;
        private boolean forksOn = true;
        private String forkedFrom = "";
        private final Set<String> stars = new LinkedHashSet<>();
        private final Set<String> writers = new LinkedHashSet<>();
        private final List<Issue> issues = new ArrayList<>();
        private final List<Ask> asks = new ArrayList<>();
        private final List<Release> releases = new ArrayList<>();

        public Repo(final String owner, final String name, final KnotShelf shelf, final long since) {
            this.owner = owner;
            this.name = name;
            this.shelf = shelf;
            this.since = since;
        }

        public String owner() {
            return this.owner;
        }

        public String name() {
            return this.name;
        }

        /** The two together, as an address says them. */
        public String path() {
            return this.owner + "/" + this.name;
        }

        public KnotShelf shelf() {
            return this.shelf;
        }

        public long since() {
            return this.since;
        }

        public String about() {
            return this.about;
        }

        public List<String> topics() {
            return this.topics;
        }

        public boolean open() {
            return this.open;
        }

        public boolean issuesOn() {
            return this.issuesOn;
        }

        public boolean forksOn() {
            return this.forksOn;
        }

        public String forkedFrom() {
            return this.forkedFrom;
        }

        public Set<String> stars() {
            return Set.copyOf(this.stars);
        }

        /** Who may write to it beside its owner. */
        public List<String> writers() {
            return List.copyOf(this.writers);
        }

        public List<Issue> issues() {
            return List.copyOf(this.issues);
        }

        public List<Ask> asks() {
            return List.copyOf(this.asks);
        }

        /** Its releases, the newest first. */
        public List<Release> releases() {
            return this.releases.reversed();
        }

        /** The branch it is shown at: main, or the first there is; empty while nothing was pushed. */
        public String first() {
            final List<String> all = this.branches();
            return all.contains(KnotFolder.MAIN) ? KnotFolder.MAIN : all.isEmpty() ? "" : all.getFirst();
        }

        public List<String> branches() {
            return this.shelf.refs().keySet().stream().filter(ref -> ref.startsWith(IKnotStore.HEADS))
                    .map(ref -> ref.substring(IKnotStore.HEADS.length())).toList();
        }

        /** The commit a branch is at, or null. */
        @Nullable
        public String at(final String branch) {
            return this.shelf.refs().get(IKnotStore.HEADS + branch);
        }

        /** Sets what a hub read back from a disk, or its owner, says of it. */
        public Repo says(final String words, final List<String> kinds) {
            this.about = cut(words, MOST_ABOUT);
            this.topics = kinds.stream().map(one -> one.toLowerCase(Locale.ROOT)).filter(KnotFolder::name).distinct()
                    .limit(MOST_TOPICS).toList();
            return this;
        }

        public Repo lets(final boolean anybody, final boolean issues, final boolean forks) {
            this.open = anybody;
            this.issuesOn = issues;
            this.forksOn = forks;
            return this;
        }

        public Repo from(final String origin) {
            this.forkedFrom = origin;
            return this;
        }

        /** Puts back what a disk had of it. */
        public Repo holds(final Collection<String> starred, final Collection<String> write,
                          final Collection<Issue> matters, final Collection<Ask> asked,
                          final Collection<Release> given) {
            this.stars.addAll(starred);
            this.writers.addAll(write);
            this.issues.addAll(matters);
            this.asks.addAll(asked);
            this.releases.addAll(given);
            return this;
        }
    }

    /** What came of something asked: what it was done to, or why it was not. */
    public record Did(@Nullable Repo repo, @Nullable Refusal refusal, int number) {

        static Did to(final Repo repo, final int number) {
            return new Did(repo, null, number);
        }

        static Did not(final Refusal why) {
            return new Did(null, why, 0);
        }

        public boolean ok() {
            return this.refusal == null;
        }
    }

    /** A number that grows with every change, so whoever keeps the hub knows when it has something to write down. */
    public long version() {
        return this.version;
    }

    /** Says something was pushed to one of its repositories. */
    public void touched() {
        this.version++;
    }

    public boolean isEmpty() {
        return this.repos.isEmpty() && this.people.isEmpty();
    }

    public Collection<Repo> repos() {
        return List.copyOf(this.repos.values());
    }

    public Collection<Person> people() {
        return List.copyOf(this.people.values());
    }

    /** The repository {@code owner/name}, or null. */
    @Nullable
    public Repo repo(final String owner, final String name) {
        return this.repos.get(key(owner, name));
    }

    /** The repository a path as {@code owner/name} says, or null. */
    @Nullable
    public Repo repo(final String path) {
        final int slash = path.indexOf('/');
        return slash < 0 ? null : this.repo(path.substring(0, slash), path.substring(slash + 1));
    }

    /** Those of {@code owner} that {@code who} may see, the last pushed to first. */
    public List<Repo> of(final String owner, final String who) {
        return this.repos.values().stream().filter(repo -> repo.owner().equalsIgnoreCase(owner)
                && reads(repo, who)).toList();
    }

    /** Those {@code who} may see with {@code words} in their name, their owner's, what they say or their topics. */
    public List<Repo> found(final String words, final String who) {
        final String sought = words.strip().toLowerCase(Locale.ROOT);
        return this.repos.values().stream().filter(repo -> reads(repo, who) && (sought.isEmpty()
                || repo.path().toLowerCase(Locale.ROOT).contains(sought)
                || repo.about().toLowerCase(Locale.ROOT).contains(sought) || repo.topics().contains(sought))).toList();
    }

    /** Whether {@code who} may see a repository. */
    public static boolean reads(final Repo repo, final String who) {
        return repo.open() || writes(repo, who);
    }

    /** Whether {@code who} may push to a repository, and close what was asked of it. */
    public static boolean writes(final Repo repo, final String who) {
        return !who.isEmpty() && (owns(repo, who) || repo.owner().equals(NETWORK)
                || repo.writers.stream().anyMatch(who::equalsIgnoreCase));
    }

    public static boolean owns(final Repo repo, final String who) {
        return repo.owner().equalsIgnoreCase(who);
    }

    @Nullable
    public Person person(final String name) {
        return this.people.get(name.toLowerCase(Locale.ROOT));
    }

    /** Knows somebody from now on, as they were first seen here. */
    public Person meet(final String name, final long at) {
        final Person known = this.person(name);
        if (known != null) {
            return known;
        }
        final Person met = new Person(name, "", at);
        this.people.put(name.toLowerCase(Locale.ROOT), met);
        this.version++;
        return met;
    }

    public void about(final String name, final String words, final long at) {
        final Person known = this.meet(name, at);
        this.people.put(name.toLowerCase(Locale.ROOT), new Person(known.name(), cut(words, MOST_ABOUT), known.since()));
        this.version++;
    }

    /** Puts back what a disk had. */
    public void restore(final Repo repo) {
        this.repos.put(key(repo.owner(), repo.name()), repo);
    }

    public void restore(final Person person) {
        this.people.put(person.name().toLowerCase(Locale.ROOT), person);
    }

    /** Forgets everything, as the service is taken off its server. */
    public void clear() {
        this.repos.clear();
        this.people.clear();
        this.version++;
    }

    public long bytes() {
        return this.repos.values().stream().mapToLong(repo -> repo.shelf().bytes()).sum();
    }

    // what people do

    /** Makes a repository of {@code owner}'s, with a first commit of a README when it begins with one. */
    public Did create(final String owner, final String name, final Start start, final long at) {
        if (!KnotFolder.name(name)) {
            return Did.not(Refusal.BAD_NAME);
        }
        if (this.repo(owner, name) != null) {
            return Did.not(Refusal.TAKEN);
        }
        final Repo made = new Repo(owner, name, new KnotShelf(), at).says(start.about(), List.of())
                .lets(start.open(), start.issues(), start.forks());
        if (start.readme()) {
            commit(made.shelf(), KnotFolder.MAIN, Map.of(README, "# " + name + "\n" + start.about() + "\n"), owner, at,
                    "First commit");
        }
        this.restore(made);
        this.meet(owner, at);
        this.version++;
        return Did.to(made, 0);
    }

    /** A copy of a repository for {@code who} to work on, under the same name. */
    public Did fork(final Repo repo, final String who, final long at) {
        if (!repo.forksOn()) {
            return Did.not(Refusal.NO_FORKS);
        }
        if (this.repo(who, repo.name()) != null) {
            return Did.not(Refusal.TAKEN);
        }
        final Repo made = new Repo(who, repo.name(), repo.shelf().copy(), at).says(repo.about(), repo.topics())
                .lets(repo.open(), true, true).from(repo.path());
        this.restore(made);
        this.meet(who, at);
        this.version++;
        return Did.to(made, 0);
    }

    /** How many forks of it there are here. */
    public int forks(final Repo repo) {
        return (int) this.repos.values().stream().filter(one -> one.forkedFrom().equalsIgnoreCase(repo.path())).count();
    }

    /** Gives a star, or takes back the one given. */
    public void star(final Repo repo, final String who) {
        if (!repo.stars.remove(who)) {
            repo.stars.add(who);
        }
        this.version++;
    }

    /** Lets somebody write to a repository, or no longer. */
    public Did lets(final Repo repo, final String by, final String who, final boolean write) {
        if (!owns(repo, by)) {
            return Did.not(Refusal.NOT_YOURS);
        }
        if (who.isBlank()) {
            return Did.not(Refusal.BAD_NAME);
        }
        repo.writers.removeIf(who::equalsIgnoreCase);
        if (write && !owns(repo, who)) {
            repo.writers.add(who);
        }
        this.version++;
        return Did.to(repo, 0);
    }

    /** Sets what a repository says of itself and what it lets others do. */
    public Did set(final Repo repo, final String by, final String about, final List<String> topics, final boolean open,
                   final boolean issues, final boolean forks) {
        if (!owns(repo, by)) {
            return Did.not(Refusal.NOT_YOURS);
        }
        repo.says(about, topics).lets(open, issues, forks);
        this.version++;
        return Did.to(repo, 0);
    }

    /** Takes a repository away, with everything in it. */
    public Did drop(final Repo repo, final String by) {
        if (!owns(repo, by)) {
            return Did.not(Refusal.NOT_YOURS);
        }
        this.repos.remove(key(repo.owner(), repo.name()));
        this.version++;
        return Did.to(repo, 0);
    }

    public Did issue(final Repo repo, final String who, final String title, final String words, final long at) {
        if (title.isBlank()) {
            return Did.not(Refusal.NOTHING);
        }
        final int number = next(repo);
        repo.issues.add(new Issue(number, cut(title, MOST_TITLE), who, at, true,
                words.isBlank() ? List.of() : List.of(new Word(who, at, cut(words, MOST_WORDS)))));
        this.version++;
        return Did.to(repo, number);
    }

    /** Asks that a branch, of this repository or of a fork of it, be brought into another of its own. */
    public Did ask(final Repo repo, final String who, final String title, final Repo from, final String branch,
                   final String into, final long at) {
        if (from.at(branch) == null || repo.at(into) == null || from == repo && branch.equals(into)) {
            return Did.not(Refusal.NO_SUCH);
        }
        final int number = next(repo);
        repo.asks.add(new Ask(number, cut(title.isBlank() ? branch : title, MOST_TITLE), who, at, from.path(), branch,
                into, true, "", List.of()));
        this.version++;
        return Did.to(repo, number);
    }

    /** Writes under an issue or a merge, by its number. */
    public Did say(final Repo repo, final int number, final String who, final String words, final long at) {
        if (words.isBlank()) {
            return Did.not(Refusal.NOTHING);
        }
        final Word said = new Word(who, at, cut(words, MOST_WORDS));
        for (int i = 0; i < repo.issues.size(); i++) {
            final Issue one = repo.issues.get(i);
            if (one.number() == number) {
                repo.issues.set(i, new Issue(number, one.title(), one.author(), one.at(), one.open(),
                        with(one.words(), said)));
                this.version++;
                return Did.to(repo, number);
            }
        }
        for (int i = 0; i < repo.asks.size(); i++) {
            final Ask one = repo.asks.get(i);
            if (one.number() == number) {
                repo.asks.set(i, new Ask(number, one.title(), one.author(), one.at(), one.from(), one.branch(),
                        one.into(), one.open(), one.done(), with(one.words(), said)));
                this.version++;
                return Did.to(repo, number);
            }
        }
        return Did.not(Refusal.NO_SUCH);
    }

    /** Closes an issue or a merge, or opens it again; for whoever opened it and whoever may write there. */
    public Did close(final Repo repo, final int number, final String who, final boolean open) {
        for (int i = 0; i < repo.issues.size(); i++) {
            final Issue one = repo.issues.get(i);
            if (one.number() == number) {
                if (!writes(repo, who) && !one.author().equalsIgnoreCase(who)) {
                    return Did.not(Refusal.NOT_YOURS);
                }
                repo.issues.set(i, new Issue(number, one.title(), one.author(), one.at(), open, one.words()));
                this.version++;
                return Did.to(repo, number);
            }
        }
        for (int i = 0; i < repo.asks.size(); i++) {
            final Ask one = repo.asks.get(i);
            if (one.number() == number && one.done().isEmpty()) {
                if (!writes(repo, who) && !one.author().equalsIgnoreCase(who)) {
                    return Did.not(Refusal.NOT_YOURS);
                }
                repo.asks.set(i, new Ask(number, one.title(), one.author(), one.at(), one.from(), one.branch(),
                        one.into(), open, "", one.words()));
                this.version++;
                return Did.to(repo, number);
            }
        }
        return Did.not(Refusal.NO_SUCH);
    }

    /** Brings in what a merge asks for; one whose two sides changed the same lines is settled on a computer first. */
    public Did bring(final Repo repo, final int number, final String who, final long at) {
        if (!writes(repo, who)) {
            return Did.not(Refusal.NOT_YOURS);
        }
        for (int i = 0; i < repo.asks.size(); i++) {
            final Ask one = repo.asks.get(i);
            if (one.number() != number || !one.open()) {
                continue;
            }
            final Repo from = this.repo(one.from());
            final String theirs = from == null ? null : from.at(one.branch());
            final String ours = repo.at(one.into());
            if (theirs == null || ours == null) {
                return Did.not(Refusal.NO_SUCH);
            }
            if (from != repo) {
                KnotWire.copy(from.shelf(), repo.shelf(), theirs);
            }
            final KnotHistory history = new KnotHistory(repo.shelf());
            if (history.before(theirs, ours)) {
                return Did.not(Refusal.NOTHING);
            }
            final KnotMerge.Trees both = KnotMerge.trees(repo.shelf(), history, ours, theirs, one.into(), one.branch());
            if (!both.unsettled().isEmpty()) {
                return Did.not(Refusal.UNSETTLED);
            }
            final String made = keep(repo.shelf(), one.into(), List.of(ours, theirs), both.tree(), who, at,
                    "Merge " + one.branch());
            repo.asks.set(i, new Ask(number, one.title(), one.author(), one.at(), one.from(), one.branch(), one.into(),
                    false, made, one.words()));
            this.version++;
            return Did.to(repo, number);
        }
        return Did.not(Refusal.NO_SUCH);
    }

    /** Whether a merge can be brought in as it stands: its two sides never changed the same lines. */
    public boolean brings(final Repo repo, final Ask ask) {
        final Repo from = this.repo(ask.from());
        final String theirs = from == null ? null : from.at(ask.branch());
        final String ours = repo.at(ask.into());
        if (theirs == null || ours == null) {
            return false;
        }
        final KnotShelf both = repo.shelf().copy();
        KnotWire.copy(from.shelf(), both, theirs);
        return KnotMerge.trees(both, new KnotHistory(both), ours, theirs, "", "").unsettled().isEmpty();
    }

    /** Gives out a version of the repository as a branch has it now. */
    public Did release(final Repo repo, final String who, final String tag, final String notes, final String branch,
                       final long at) {
        if (!writes(repo, who)) {
            return Did.not(Refusal.NOT_YOURS);
        }
        if (!KnotFolder.name(tag)) {
            return Did.not(Refusal.BAD_NAME);
        }
        if (repo.releases.stream().anyMatch(one -> one.tag().equalsIgnoreCase(tag))) {
            return Did.not(Refusal.TAKEN);
        }
        final String commit = repo.at(branch);
        if (commit == null) {
            return Did.not(Refusal.NO_SUCH);
        }
        repo.shelf().point(IKnotStore.TAGS + tag, commit);
        repo.releases.add(new Release(tag, cut(notes, MOST_WORDS), who, at, commit, false));
        this.version++;
        return Did.to(repo, repo.releases.size());
    }

    /** Says the Mirror has a release now. */
    public void mirrored(final Repo repo, final String tag) {
        repo.releases.replaceAll(one -> one.tag().equals(tag) ? new Release(one.tag(), one.notes(), one.author(),
                one.at(), one.commit(), true) : one);
        this.version++;
    }

    /** Saves {@code files} over what a branch has, as one commit; the commit's id, or null when nothing changed. */
    @Nullable
    public static String commit(final IKnotStore store, final String branch, final Map<String, String> files,
                                final String author, final long at, final String message) {
        final String head = store.refs().get(IKnotStore.HEADS + branch);
        final Map<String, String> was = new KnotHistory(store).files(head);
        final Map<String, String> tree = new LinkedHashMap<>(was);
        files.forEach((path, text) -> {
            if (text == null) {
                tree.remove(path);
            } else {
                final String id = KnotIds.ofFile(text);
                store.keep(id, text);
                tree.put(path, id);
            }
        });
        return tree.equals(was) ? null : keep(store, branch, head == null ? List.of() : List.of(head), tree, author, at,
                message);
    }

    private static String keep(final IKnotStore store, final String branch, final List<String> parents,
                               final Map<String, String> tree, final String author, final long at,
                               final String message) {
        final String written = KnotCommit.tree(tree);
        final String id = KnotIds.of("tree", written);
        final KnotCommit made = KnotCommit.of(parents, id, author, at, message);
        store.keep(id, written);
        store.keep(made.id(), made.written());
        store.point(IKnotStore.HEADS + branch, made.id());
        return made.id();
    }

    private static int next(final Repo repo) {
        return repo.issues.size() + repo.asks.size() + 1;
    }

    private static List<Word> with(final List<Word> words, final Word one) {
        final List<Word> out = new ArrayList<>(words);
        out.add(one);
        return out;
    }

    private static String key(final String owner, final String name) {
        return (owner + "/" + name).toLowerCase(Locale.ROOT);
    }

    private static String cut(final String words, final int most) {
        final String clean = words.strip();
        return clean.length() <= most ? clean : clean.substring(0, most);
    }
}
