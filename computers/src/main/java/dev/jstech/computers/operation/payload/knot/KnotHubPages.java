/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.knot;

import dev.jstech.computers.internet.HttpUrl;
import dev.jstech.computers.knot.IKnotStore;
import dev.jstech.computers.knot.KnotCommit;
import dev.jstech.computers.knot.KnotDiff;
import dev.jstech.computers.knot.KnotGraph;
import dev.jstech.computers.knot.KnotHistory;
import dev.jstech.computers.knot.KnotHub;
import dev.jstech.computers.knot.KnotLanguage;
import dev.jstech.computers.knot.KnotPath;
import dev.jstech.computers.knot.KnotShelf;
import dev.jstech.computers.knot.KnotWire;
import dev.jstech.computers.operation.payload.KnotStatePayload;
import dev.jstech.computers.operation.payload.knot.KnotHubPayload.Card;
import dev.jstech.computers.operation.payload.knot.KnotHubPayload.Compared;
import dev.jstech.computers.operation.payload.knot.KnotHubPayload.Entry;
import dev.jstech.computers.operation.payload.knot.KnotHubPayload.Head;
import dev.jstech.computers.operation.payload.knot.KnotHubPayload.Matter;
import dev.jstech.computers.operation.payload.knot.KnotHubPayload.Page;
import dev.jstech.computers.operation.payload.knot.KnotHubPayload.Said;
import dev.jstech.computers.operation.payload.knot.KnotHubPayload.Share;
import dev.jstech.computers.operation.payload.knot.KnotHubPayload.Someone;
import dev.jstech.core.text.TextBounds;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;
import java.util.function.UnaryOperator;
import org.jetbrains.annotations.Nullable;

/**
 * Makes a KnotHub's pages out of what the hub keeps: each has only the parts it draws, and nothing its reader may not
 * see.
 *
 * @param hub  the hub
 * @param me   who reads
 * @param mail what somebody's address on the network's Messenger is, by their name, or empty
 * @param now  the world's clock
 */
record KnotHubPages(KnotHub hub, String me, UnaryOperator<String> mail, long now) {

    /** The days a person's page counts commits over, up to today. */
    static final int DAYS = 56;
    private static final long DAY = 24_000L;
    private static final String README = "readme.md";
    /** How far back a list of commits goes on one page. */
    private static final int MOST_COMMITS = 200;
    /** The most lines of one file's comparison a page has. */
    private static final int MOST_LINES = 1_500;

    /** The page at {@code path}, reached by {@code host}; null for one that is not there for whoever asks. */
    @Nullable
    Page of(final KnotPath path, final String host) {
        if (path.page() == KnotPath.Page.HOME) {
            return page().cards(this.cards(this.hub.found(path.words(), this.me))).done();
        }
        if (path.page() == KnotPath.Page.WAITING) {
            return page().matters(this.waiting()).done();
        }
        if (path.page() == KnotPath.Page.PERSON) {
            return this.person(path.owner());
        }
        final KnotHub.Repo repo = this.hub.repo(path.owner(), path.repo());
        if (path.page() == KnotPath.Page.MISSING || repo == null || !KnotHub.reads(repo, this.me)) {
            return null;
        }
        final String branch = path.branch().isEmpty() || path.number() > 0 ? repo.first() : path.branch();
        final Making page = page().head(this.head(repo, branch, host));
        final KnotHistory history = new KnotHistory(repo.shelf());
        return switch (path.page()) {
            case CODE -> this.code(page, repo, history, branch, path.inside());
            case FILE -> {
                final String text = history.text(at(repo, branch), path.inside());
                yield text == null ? null : page.text(text).done();
            }
            case COMMITS -> page.commits(rows(repo, history, history.log(at(repo, branch), MOST_COMMITS))).done();
            case COMMIT -> this.commit(page, repo, history, path.branch());
            case ISSUES -> page.matters(repo.issues().reversed().stream().map(KnotHubPages::matter).toList()).done();
            case ISSUE -> repo.issues().stream().filter(one -> one.number() == path.number()).findFirst()
                    .map(one -> page.matters(List.of(matter(one))).said(said(one.words())).done()).orElse(null);
            case MERGES -> page.matters(repo.asks().reversed().stream().map(KnotHubPages::matter).toList())
                    .entries(this.asked(repo)).done();
            case MERGE -> repo.asks().stream().filter(one -> one.number() == path.number()).findFirst()
                    .map(one -> this.merge(page, repo, one)).orElse(null);
            case RELEASES -> page.said(repo.releases().stream().map(one -> new Said(one.author(), one.at(), one.notes(),
                    one.tag(), one.mirrored())).toList()).done();
            case SETTINGS -> KnotHub.owns(repo, this.me) ? page.done() : null;
            case HOME, WAITING, PERSON, MISSING -> null;
        };
    }

    // lists and people

    private List<Card> cards(final List<KnotHub.Repo> repos) {
        return repos.stream().map(this::card).sorted(Comparator.comparingLong(Card::at).reversed()).toList();
    }

    private Card card(final KnotHub.Repo repo) {
        final KnotHistory history = new KnotHistory(repo.shelf());
        final KnotCommit last = history.commit(repo.at(repo.first()));
        final List<Share> languages = languages(repo, history, repo.first());
        return new Card(repo.owner(), repo.name(), repo.about(), repo.open(),
                languages.isEmpty() ? "" : languages.getFirst().name(), repo.stars().size(),
                last == null ? repo.since() : last.at(), repo.forkedFrom());
    }

    @Nullable
    private Page person(final String name) {
        final KnotHub.Person known = this.hub.person(name);
        final boolean mine = name.equalsIgnoreCase(this.me);
        if (known == null && !mine) {
            return null;
        }
        final String called = known == null ? this.me : known.name();
        final List<Integer> days = new ArrayList<>(Collections.nCopies(DAYS, 0));
        final long today = this.now / DAY;
        // A commit is in every fork and every branch it reached, and is counted once.
        final Map<String, Long> made = new HashMap<>();
        for (final KnotHub.Repo repo : this.hub.found("", this.me)) {
            new KnotHistory(repo.shelf()).log(repo.shelf().refs().values(), KnotHistory.MOST).stream()
                    .filter(one -> one.author().equalsIgnoreCase(called)).forEach(one -> made.put(one.id(), one.at()));
        }
        for (final long at : made.values()) {
            final long ago = today - at / DAY;
            if (ago >= 0 && ago < DAYS) {
                final int day = DAYS - 1 - (int) ago;
                days.set(day, days.get(day) + 1);
            }
        }
        return page().person(new Someone(called, this.mail.apply(called), known == null ? "" : known.about(),
                known == null ? this.now : known.since(), days)).cards(this.cards(this.hub.of(called, this.me))).done();
    }

    // a repository's top

    private Head head(final KnotHub.Repo repo, final String branch, final String host) {
        final KnotHistory history = new KnotHistory(repo.shelf());
        final String at = at(repo, branch);
        final KnotCommit last = history.commit(at);
        final List<Share> people = new ArrayList<>();
        if (!repo.owner().equals(KnotHub.NETWORK)) {
            people.add(new Share(repo.owner(), Share.OWNS));
        }
        repo.writers().forEach(one -> people.add(new Share(one, Share.WRITES)));
        return new Head(repo.owner(), repo.name(), repo.about(), repo.topics(), repo.forkedFrom(),
                repo.at(branch) == null && at != null ? KnotCommit.shortOf(at) : branch, repo.branches(),
                List.of(repo.stars().size(), this.hub.forks(repo),
                        (int) repo.issues().stream().filter(KnotHub.Issue::open).count(),
                        (int) repo.asks().stream().filter(KnotHub.Ask::open).count(), repo.releases().size(),
                        history.log(at, KnotHistory.MOST).size()),
                List.of(repo.stars().stream().anyMatch(this.me::equalsIgnoreCase), KnotHub.writes(repo, this.me),
                        KnotHub.owns(repo, this.me), repo.open(), repo.issuesOn(), repo.forksOn()),
                last == null ? List.of() : List.of(last.author(), last.title(), last.id()),
                last == null ? 0L : last.at(), people, languages(repo, history, branch), host + "/" + repo.path());
    }

    private static List<Share> languages(final KnotHub.Repo repo, final KnotHistory history, final String branch) {
        final Map<String, Integer> weights = new HashMap<>();
        history.files(at(repo, branch)).forEach((path, id) -> {
            if (KnotLanguage.of(path) != null) {
                final String text = repo.shelf().object(id);
                weights.put(path, text == null ? 0 : text.length());
            }
        });
        return KnotLanguage.parts(weights).stream().map(one -> new Share(one.language().shown(), one.hundredths()))
                .toList();
    }

    /* The commit a branch is at, a tag names, or an id is the whole of. */
    @Nullable
    private static String at(final KnotHub.Repo repo, final String name) {
        final String branch = repo.at(name);
        final String tag = branch == null ? repo.shelf().refs().get(IKnotStore.TAGS + name) : branch;
        return tag != null ? tag : new KnotHistory(repo.shelf()).commit(name) == null ? null : name;
    }

    // its files

    private Page code(final Making page, final KnotHub.Repo repo, final KnotHistory history, final String branch,
                      final String folder) {
        final String at = at(repo, branch);
        final Map<String, String> files = history.files(at);
        final String prefix = folder.isEmpty() ? "" : folder + "/";
        // What stands right in the folder, each with everything of it below, folders first and each by its name.
        final Map<String, List<String>> here = new TreeMap<>();
        final Map<String, List<String>> folders = new TreeMap<>();
        for (final String path : files.keySet()) {
            if (path.startsWith(prefix)) {
                final String rest = path.substring(prefix.length());
                final int slash = rest.indexOf('/');
                (slash < 0 ? here : folders).computeIfAbsent(slash < 0 ? rest : rest.substring(0, slash),
                        name -> new ArrayList<>()).add(path);
            }
        }
        final Map<String, List<String>> all = new LinkedHashMap<>(folders);
        here.forEach((name, paths) -> all.put(name, paths));
        final Map<String, KnotCommit> last = lastTouched(repo, history, at, all);
        final List<Entry> entries = new ArrayList<>();
        all.forEach((name, paths) -> {
            final KnotCommit one = last.get(name);
            entries.add(new Entry(name, folders.containsKey(name), one == null ? "" : one.title(),
                    one == null ? 0L : one.at()));
        });
        final String readme = here.keySet().stream().filter(README::equalsIgnoreCase).findFirst().orElse(null);
        final String words = readme == null ? null : history.text(at, prefix + readme);
        return page.entries(entries).text(words == null ? "" : words).said(repo.releases().stream().limit(1)
                .map(one -> new Said(one.author(), one.at(), "", one.tag(), one.mirrored())).toList()).done();
    }

    /* The last commit that changed each thing in a folder: the newest whose files there are not its first parent's. */
    private static Map<String, KnotCommit> lastTouched(final KnotHub.Repo repo, final KnotHistory history,
                                                       @Nullable final String at,
                                                       final Map<String, List<String>> things) {
        final Map<String, KnotCommit> out = new HashMap<>();
        final Map<String, List<String>> left = new HashMap<>(things);
        KnotCommit commit = history.commit(at);
        Map<String, String> now = history.files(at);
        for (int i = 0; i < KnotHistory.MOST && commit != null && !left.isEmpty(); i++) {
            KnotCommit older = null;
            Map<String, String> was = Map.of();
            // A merge changed what came by it only where none of its parents had it so already.
            for (final String parent : commit.parents()) {
                final Map<String, String> theirs = history.files(parent);
                if (older == null || same(now, theirs, left) > same(now, was, left)) {
                    older = history.commit(parent);
                    was = theirs;
                }
            }
            final KnotCommit made = commit;
            final Map<String, String> tree = now;
            final Map<String, String> before = was;
            left.entrySet().removeIf(thing -> {
                final boolean touched = thing.getValue().stream()
                        .anyMatch(path -> !Objects.equals(tree.get(path), before.get(path)));
                if (touched) {
                    out.put(thing.getKey(), made);
                }
                return touched;
            });
            commit = older;
            now = was;
        }
        return out;
    }

    private static long same(final Map<String, String> now, final Map<String, String> was,
                             final Map<String, List<String>> things) {
        return things.values().stream().flatMap(List::stream)
                .filter(path -> Objects.equals(now.get(path), was.get(path))).count();
    }

    // its commits

    private static List<KnotStatePayload.Row> rows(final KnotHub.Repo repo, final KnotHistory history,
                                                   final List<KnotCommit> log) {
        final Map<String, String> refs = repo.shelf().refs();
        final List<KnotStatePayload.Row> out = new ArrayList<>();
        for (final KnotGraph.Row one : KnotGraph.of(log, repo.at(repo.first()))) {
            final List<KnotStatePayload.Label> labels = new ArrayList<>();
            refs.forEach((ref, commit) -> {
                if (commit.equals(one.commit().id())) {
                    labels.add(ref.startsWith(IKnotStore.TAGS) ? new KnotStatePayload.Label(
                            ref.substring(IKnotStore.TAGS.length()), KnotStatePayload.Label.TAG)
                            : new KnotStatePayload.Label(ref.substring(ref.lastIndexOf('/') + 1),
                            KnotStatePayload.Label.BRANCH));
                }
            });
            out.add(new KnotStatePayload.Row(one.commit().id(), one.commit().title(), one.commit().author(),
                    one.commit().at(), one.column(), one.lines(), labels));
        }
        return out;
    }

    @Nullable
    private Page commit(final Making page, final KnotHub.Repo repo, final KnotHistory history, final String id) {
        final KnotCommit commit = history.commit(id);
        return commit == null ? null : page.text(TextBounds.clip(commit.message(), KnotHubPayload.MOST_WORD))
                .commits(rows(repo, history, List.of(commit)))
                .compared(compared(history, commit.parents().isEmpty() ? null : commit.parents().getFirst(),
                        commit.id(), history.changed(commit))).done();
    }

    private static List<Compared> compared(final KnotHistory history, @Nullable final String before, final String after,
                                           final List<KnotHistory.Changed> files) {
        return files.stream().map(one -> new Compared(KnotStatePayload.Change.of(one, false),
                KnotDiff.shown(KnotDiff.of(before == null ? null : history.text(before, one.path()),
                        history.text(after, one.path()))).stream().limit(MOST_LINES)
                        .map(line -> new KnotDiff.Line(line.kind(), line.before(), line.after(),
                                TextBounds.clip(line.text(), KnotStatePayload.MOST_LINE))).toList())).toList();
    }

    // what is asked of it

    private static Matter matter(final KnotHub.Issue one) {
        return new Matter(one.number(), one.title(), one.author(), one.at(), one.open() ? Matter.OPEN : Matter.CLOSED,
                one.words().size(), List.of());
    }

    private static Matter matter(final KnotHub.Ask one) {
        return new Matter(one.number(), one.title(), one.author(), one.at(),
                !one.done().isEmpty() ? Matter.MERGED : one.open() ? Matter.OPEN : Matter.CLOSED, one.words().size(),
                List.of(one.from(), one.branch(), one.into()));
    }

    /* What is open in every repository whoever reads may write to, but the network's own, which are everybody's. */
    private List<Matter> waiting() {
        final List<Matter> out = new ArrayList<>();
        for (final KnotHub.Repo repo : this.hub.found("", this.me)) {
            if (repo.owner().equals(KnotHub.NETWORK) || !KnotHub.writes(repo, this.me)) {
                continue;
            }
            repo.issues().stream().filter(KnotHub.Issue::open).map(KnotHubPages::matter)
                    .forEach(one -> out.add(one.in(repo.path())));
            repo.asks().stream().filter(KnotHub.Ask::open).map(KnotHubPages::matter)
                    .forEach(one -> out.add(one.in(repo.path())));
        }
        out.sort(Comparator.comparingLong(Matter::at).reversed());
        return out;
    }

    private static List<Said> said(final List<KnotHub.Word> words) {
        return words.stream().map(one -> new Said(one.author(), one.at(), one.text(), "", false)).toList();
    }

    /* The branches that can be asked to come in: its own, and those of the forks of it the reader sees. */
    private List<Entry> asked(final KnotHub.Repo repo) {
        final List<Entry> out = new ArrayList<>();
        repo.branches().stream().filter(one -> !one.equals(repo.first()))
                .forEach(one -> out.add(new Entry(one, false, repo.path(), 0L)));
        this.hub.found("", this.me).stream().filter(one -> one.forkedFrom().equalsIgnoreCase(repo.path()))
                .forEach(fork -> fork.branches().forEach(one -> out.add(new Entry(one, false, fork.path(), 0L))));
        return out;
    }

    private Page merge(final Making page, final KnotHub.Repo repo, final KnotHub.Ask ask) {
        page.matters(List.of(matter(ask))).said(said(ask.words()));
        final KnotHub.Repo from = this.hub.repo(ask.from());
        final KnotHistory here = new KnotHistory(repo.shelf());
        final KnotCommit done = ask.done().isEmpty() ? null : here.commit(ask.done());
        if (done != null) {
            final String before = done.parents().getFirst();
            return page.commits(rows(repo, here, List.of(done)))
                    .compared(compared(here, before, done.id(), here.between(before, done.id()))).done();
        }
        final String theirs = from == null ? null : from.at(ask.branch());
        final String ours = repo.at(ask.into());
        if (theirs == null || ours == null) {
            return page.done();
        }
        // The two sides are laid side by side in a copy, so looking writes nothing in the repository itself.
        final KnotShelf both = repo.shelf().copy();
        KnotWire.copy(from.shelf(), both, theirs);
        final KnotHistory history = new KnotHistory(both);
        final String parted = history.parted(ours, theirs);
        final List<KnotCommit> fresh = history.log(theirs, KnotHistory.MOST).stream()
                .filter(one -> !history.before(one.id(), ours)).toList();
        return page.commits(rows(repo, history, fresh))
                .compared(compared(history, parted, theirs, history.between(parted, theirs)))
                .able(this.hub.brings(repo, ask)).done();
    }

    /** What a hub reached at {@code host} and {@code port} is written as before a repository's path. */
    static String written(final String host, final int port) {
        return port == HttpUrl.HTTP_PORT || port == HttpUrl.HTTPS_PORT ? host : host + ":" + port;
    }

    private static Making page() {
        return new Making();
    }

    /** A page being put together, part by part. */
    private static final class Making {

        private List<Card> cards = List.of();
        private Someone person;
        private Head head;
        private List<Entry> entries = List.of();
        private String text = "";
        private List<KnotStatePayload.Row> commits = List.of();
        private List<Compared> compared = List.of();
        private List<Matter> matters = List.of();
        private List<Said> said = List.of();
        private boolean able;

        private Making cards(final List<Card> all) {
            this.cards = all;
            return this;
        }

        private Making person(final Someone one) {
            this.person = one;
            return this;
        }

        private Making head(final Head one) {
            this.head = one;
            return this;
        }

        private Making entries(final List<Entry> all) {
            this.entries = all;
            return this;
        }

        private Making text(final String words) {
            this.text = TextBounds.clip(words, KnotHubPayload.MOST_TEXT);
            return this;
        }

        private Making commits(final List<KnotStatePayload.Row> all) {
            this.commits = all;
            return this;
        }

        private Making compared(final List<Compared> all) {
            this.compared = all;
            return this;
        }

        private Making matters(final List<Matter> all) {
            this.matters = all;
            return this;
        }

        private Making said(final List<Said> all) {
            this.said = all;
            return this;
        }

        private Making able(final boolean can) {
            this.able = can;
            return this;
        }

        private Page done() {
            return new Page(this.cards, Optional.ofNullable(this.person), Optional.ofNullable(this.head), this.entries,
                    this.text, this.commits, this.compared, this.matters, this.said, this.able);
        }
    }
}
