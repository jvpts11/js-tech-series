/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import dev.jstech.computers.knot.KnotBefore;
import dev.jstech.computers.knot.KnotHub;
import dev.jstech.computers.knot.KnotShelf;
import dev.jstech.computers.program.KnotRepository;
import dev.jstech.core.text.LongText;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;

/**
 * Writes down what a KnotHub keeps, on the item of the server that runs it, and reads it back: its people, and each
 * repository with its objects, its names, its issues, merges and releases. What an older world wrote, one history of
 * files, is read too, each of its repositories becoming its first author's. A row somebody edited into nonsense is
 * dropped rather than taken as a reason to fail the whole load.
 */
final class KnotNbt {

    private static final String HUB = "KnotHub";
    /* What a hub wrote before its repositories were anybody's. */
    private static final String BEFORE = "KnotFiles";
    /* Whether a revision with an empty text is the file taken out of the repository, or a file with nothing in it. */
    private static final String GONE = "Gone";

    private KnotNbt() {
    }

    /** Writes what a hub is keeping, or nothing at all when it is keeping nothing. */
    static void save(final CompoundTag tag, final KnotHub hub) {
        if (hub.isEmpty()) {
            return;
        }
        final CompoundTag out = new CompoundTag();
        final ListTag people = new ListTag();
        for (final KnotHub.Person person : hub.people()) {
            final CompoundTag one = new CompoundTag();
            one.putString("Name", person.name());
            one.putString("About", person.about());
            one.putLong("Since", person.since());
            people.add(one);
        }
        out.put("People", people);
        final ListTag repos = new ListTag();
        hub.repos().forEach(repo -> repos.add(written(repo)));
        out.put("Repos", repos);
        tag.put(HUB, out);
    }

    /** Reads it back into a fresh hub, which is what the caller then holds. */
    static void load(final CompoundTag tag, final KnotHub hub) {
        final CompoundTag from = tag.getCompound(HUB);
        for (final Tag one : from.getList("People", Tag.TAG_COMPOUND)) {
            final CompoundTag person = (CompoundTag) one;
            if (!person.getString("Name").isBlank()) {
                hub.restore(new KnotHub.Person(person.getString("Name"), person.getString("About"),
                        person.getLong("Since")));
            }
        }
        for (final Tag one : from.getList("Repos", Tag.TAG_COMPOUND)) {
            final CompoundTag repo = (CompoundTag) one;
            if (!repo.getString("Owner").isBlank() && !repo.getString("Name").isBlank()) {
                hub.restore(read(repo));
            }
        }
        if (tag.contains(BEFORE)) {
            final KnotRepository before = new KnotRepository("main");
            loadBefore(tag, before);
            KnotBefore.take(before, hub);
        }
    }

    private static CompoundTag written(final KnotHub.Repo repo) {
        final CompoundTag out = new CompoundTag();
        out.putString("Owner", repo.owner());
        out.putString("Name", repo.name());
        out.putLong("Since", repo.since());
        out.putString("About", repo.about());
        out.put("Topics", words(repo.topics()));
        out.putBoolean("Open", repo.open());
        out.putBoolean("IssuesOn", repo.issuesOn());
        out.putBoolean("ForksOn", repo.forksOn());
        out.putString("ForkedFrom", repo.forkedFrom());
        out.put("Stars", words(repo.stars()));
        out.put("Writers", words(repo.writers()));
        final ListTag objects = new ListTag();
        repo.shelf().objects().forEach((id, content) -> {
            final CompoundTag one = new CompoundTag();
            one.putString("Id", id);
            LongText.put(one, "Is", content);
            objects.add(one);
        });
        out.put("Objects", objects);
        final ListTag refs = new ListTag();
        repo.shelf().refs().forEach((ref, commit) -> {
            final CompoundTag one = new CompoundTag();
            one.putString("Ref", ref);
            one.putString("At", commit);
            refs.add(one);
        });
        out.put("Refs", refs);
        final ListTag issues = new ListTag();
        for (final KnotHub.Issue issue : repo.issues()) {
            final CompoundTag one = matter(issue.number(), issue.title(), issue.author(), issue.at(), issue.open(),
                    issue.words());
            issues.add(one);
        }
        out.put("Issues", issues);
        final ListTag asks = new ListTag();
        for (final KnotHub.Ask ask : repo.asks()) {
            final CompoundTag one = matter(ask.number(), ask.title(), ask.author(), ask.at(), ask.open(), ask.words());
            one.putString("From", ask.from());
            one.putString("Branch", ask.branch());
            one.putString("Into", ask.into());
            one.putString("Done", ask.done());
            asks.add(one);
        }
        out.put("Asks", asks);
        final ListTag releases = new ListTag();
        for (final KnotHub.Release release : repo.releases().reversed()) {
            final CompoundTag one = new CompoundTag();
            one.putString("Tag", release.tag());
            one.putString("Notes", release.notes());
            one.putString("By", release.author());
            one.putLong("At", release.at());
            one.putString("Commit", release.commit());
            one.putBoolean("Mirrored", release.mirrored());
            releases.add(one);
        }
        out.put("Releases", releases);
        return out;
    }

    private static KnotHub.Repo read(final CompoundTag from) {
        final KnotShelf shelf = new KnotShelf();
        for (final Tag one : from.getList("Objects", Tag.TAG_COMPOUND)) {
            shelf.keep(((CompoundTag) one).getString("Id"), LongText.get((CompoundTag) one, "Is"));
        }
        for (final Tag one : from.getList("Refs", Tag.TAG_COMPOUND)) {
            final String at = ((CompoundTag) one).getString("At");
            if (shelf.object(at) != null) {
                shelf.point(((CompoundTag) one).getString("Ref"), at);
            }
        }
        final List<KnotHub.Issue> issues = new ArrayList<>();
        for (final Tag tag : from.getList("Issues", Tag.TAG_COMPOUND)) {
            final CompoundTag one = (CompoundTag) tag;
            issues.add(new KnotHub.Issue(one.getInt("N"), one.getString("Title"), one.getString("By"),
                    one.getLong("At"), one.getBoolean("Open"), said(one)));
        }
        final List<KnotHub.Ask> asks = new ArrayList<>();
        for (final Tag tag : from.getList("Asks", Tag.TAG_COMPOUND)) {
            final CompoundTag one = (CompoundTag) tag;
            asks.add(new KnotHub.Ask(one.getInt("N"), one.getString("Title"), one.getString("By"), one.getLong("At"),
                    one.getString("From"), one.getString("Branch"), one.getString("Into"), one.getBoolean("Open"),
                    one.getString("Done"), said(one)));
        }
        final List<KnotHub.Release> releases = new ArrayList<>();
        for (final Tag tag : from.getList("Releases", Tag.TAG_COMPOUND)) {
            final CompoundTag one = (CompoundTag) tag;
            releases.add(new KnotHub.Release(one.getString("Tag"), one.getString("Notes"), one.getString("By"),
                    one.getLong("At"), one.getString("Commit"), one.getBoolean("Mirrored")));
        }
        return new KnotHub.Repo(from.getString("Owner"), from.getString("Name"), shelf, from.getLong("Since"))
                .says(from.getString("About"), words(from, "Topics"))
                .lets(from.getBoolean("Open"), from.getBoolean("IssuesOn"), from.getBoolean("ForksOn"))
                .from(from.getString("ForkedFrom"))
                .holds(words(from, "Stars"), words(from, "Writers"), issues, asks, releases);
    }

    private static CompoundTag matter(final int number, final String title, final String author, final long at,
                                      final boolean open, final List<KnotHub.Word> said) {
        final CompoundTag out = new CompoundTag();
        out.putInt("N", number);
        out.putString("Title", title);
        out.putString("By", author);
        out.putLong("At", at);
        out.putBoolean("Open", open);
        final ListTag words = new ListTag();
        for (final KnotHub.Word word : said) {
            final CompoundTag one = new CompoundTag();
            one.putString("By", word.author());
            one.putLong("At", word.at());
            one.putString("Text", word.text());
            words.add(one);
        }
        out.put("Words", words);
        return out;
    }

    private static List<KnotHub.Word> said(final CompoundTag from) {
        return from.getList("Words", Tag.TAG_COMPOUND).stream().map(CompoundTag.class::cast)
                .map(one -> new KnotHub.Word(one.getString("By"), one.getLong("At"), one.getString("Text"))).toList();
    }

    private static ListTag words(final Collection<String> all) {
        final ListTag out = new ListTag();
        all.forEach(one -> out.add(StringTag.valueOf(one)));
        return out;
    }

    private static List<String> words(final CompoundTag from, final String name) {
        return from.getList(name, Tag.TAG_STRING).stream().map(Tag::getAsString).toList();
    }

    private static void loadBefore(final CompoundTag tag, final KnotRepository repository) {
        final ListTag list = tag.getList(BEFORE, Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            final CompoundTag entry = list.getCompound(i);
            final String file = entry.getString("File");
            if (file.isBlank()) {
                continue;
            }
            final ListTag revisions = entry.getList("Revisions", Tag.TAG_COMPOUND);
            final List<KnotRepository.Revision> kept = new ArrayList<>(revisions.size());
            for (int r = 0; r < revisions.size(); r++) {
                final CompoundTag one = revisions.getCompound(r);
                final int number = one.getInt("N");
                final String author = one.getString("By");
                if (number < 1 || author.isBlank()) {
                    continue;
                }
                final String body = LongText.get(one, "Body");
                // Before the mark was written an empty text was how a file taken out was kept, and still reads so.
                final boolean gone = body.isEmpty() && (!one.contains(GONE) || one.getBoolean(GONE));
                kept.add(new KnotRepository.Revision(number, author, one.getString("Msg"), one.getLong("At"), body,
                        gone));
            }
            repository.restore(file, kept);
        }
    }
}
