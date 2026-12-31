/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.api.client;

import dev.jstech.core.client.guide.ClientGuideText;
import dev.jstech.core.client.guide.GuideLibrary;
import dev.jstech.core.client.guide.GuideRecipes;
import dev.jstech.core.guide.GuideContents;
import dev.jstech.core.guide.GuideEntry;
import dev.jstech.core.guide.GuideManual;
import dev.jstech.core.guide.GuidePlain;
import dev.jstech.core.guide.IGuideText;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import org.jetbrains.annotations.ApiStatus;

/**
 * The manuals this player's game holds, every mod's of the series and every addon's, for a program that looks something
 * up in them: their pages found by words, and read as plain text in the player's language.
 */
@ApiStatus.Experimental
public final class ManualPages {

    private static final int EXACT = 1_000;
    private static final int IN_TITLE = 500;
    private static final int ALL_IN_TITLE = 300;
    private static final int MOST_COUNTED = 100;
    private static final int LINE = 160;

    private ManualPages() {
    }

    /**
     * A page of a manual.
     *
     * @param id     its entry's id, which {@link #text} takes
     * @param title  its title
     * @param manual the title of the manual it is in
     * @param line   the line of it that speaks of what was looked for, or its first; empty when it has no words
     */
    public record Page(String id, String title, String manual, String line) {
    }

    /** One page, and how well it answers what was looked for. */
    private record Found(Page page, int score) {
    }

    /**
     * The pages that hold every word of {@code words}, no more than {@code most}, the likeliest first: one of that very
     * title before all the rest.
     */
    public static List<Page> find(final String words, final int most) {
        final String wanted = words.strip().toLowerCase(Locale.ROOT);
        if (wanted.isEmpty()) {
            return List.of();
        }
        final List<Found> out = new ArrayList<>();
        for (final GuideManual manual : GuideLibrary.loaded().manuals()) {
            final IGuideText text = text(manual);
            final String called = GuidePlain.sentence(manual.titleKey(), text);
            for (final GuideContents.Chapter chapter : GuideLibrary.loaded().contentsOf(manual).chapters()) {
                chapter.sections().stream().flatMap(section -> section.entries().stream())
                        .forEach(entry -> found(entry, called, text, wanted).ifPresent(out::add));
            }
        }
        return out.stream().sorted(Comparator.comparingInt(Found::score).reversed()).map(Found::page)
                .limit(Math.max(0, most)).toList();
    }

    /** The whole of that page as plain text, or empty when there is none of that id. */
    public static Optional<String> text(final String id) {
        final GuideLibrary library = GuideLibrary.loaded();
        return library.entry(id).flatMap(entry -> library.manualFor(id)
                .map(manual -> GuidePlain.of(entry, text(manual))));
    }

    private static Optional<Found> found(final GuideEntry entry, final String manual, final IGuideText text,
                                         final String wanted) {
        final String title = GuidePlain.sentence(entry.titleKey(), text);
        final String low = title.toLowerCase(Locale.ROOT);
        final String whole = GuidePlain.of(entry, text);
        final String all = whole.toLowerCase(Locale.ROOT);
        final List<String> each = List.of(wanted.split("\\s+"));
        if (!each.stream().allMatch(all::contains)) {
            return Optional.empty();
        }
        final int score = low.equals(wanted) ? EXACT : low.contains(wanted) ? IN_TITLE
                : each.stream().allMatch(low::contains) ? ALL_IN_TITLE : 0;
        return Optional.of(new Found(new Page(entry.id(), title, manual, line(whole, wanted, each)),
                score + Math.min(MOST_COUNTED, times(all, wanted) * 3 + times(all, each.getFirst()))));
    }

    /* The line under the title that holds all of it, or else its first word. */
    private static String line(final String whole, final String wanted, final List<String> each) {
        final List<String> lines = whole.lines().skip(1).filter(line -> !line.isBlank()).toList();
        return lines.stream().filter(line -> line.toLowerCase(Locale.ROOT).contains(wanted)).findFirst()
                .or(() -> lines.stream().filter(line -> line.toLowerCase(Locale.ROOT).contains(each.getFirst()))
                        .findFirst()).or(() -> lines.stream().findFirst())
                .map(line -> line.length() <= LINE ? line : line.substring(0, LINE) + "...").orElse("");
    }

    private static int times(final String in, final String what) {
        int count = 0;
        for (int at = in.indexOf(what); at >= 0; at = in.indexOf(what, at + what.length())) {
            count++;
        }
        return count;
    }

    private static IGuideText text(final GuideManual manual) {
        return new ClientGuideText(Minecraft.getInstance().font, GuideLibrary.loaded().style(manual.style())
                .orElse(null), new GuideRecipes());
    }
}
