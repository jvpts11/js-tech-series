/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.guide;

import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import org.jetbrains.annotations.ApiStatus;

/**
 * An entry of a manual as nothing but words, in the reader's language: for whoever reads it with no page to draw it
 * on, as a program that looks something up. Its headings, lists, tables and code keep their shape in the marks a plain
 * text has for them; its pictures leave the words under them.
 */
@ApiStatus.Experimental
public final class GuidePlain {

    private static final String FENCE = "```";
    /* What stands for a page's number, which no sentence holds. */
    private static final String NOWHERE = "\u0000";

    private GuidePlain() {
    }

    /** The whole entry, its title first. */
    public static String of(final GuideEntry entry, final IGuideText text) {
        final StringBuilder out = new StringBuilder("# ").append(sentence(entry.titleKey(), text)).append('\n');
        entry.blocks().forEach(block -> add(block, text, out));
        return out.toString().strip();
    }

    /** One sentence of a manual by its key, its links written as their words. */
    public static String sentence(final String key, final IGuideText text) {
        return key.isEmpty() ? "" : plain(text.text(key));
    }

    private static void add(final GuideBlock block, final IGuideText text, final StringBuilder out) {
        switch (block) {
            case GuideBlock.Paragraph paragraph -> part(out, sentence(paragraph.key(), text));
            case GuideBlock.Heading heading -> part(out, "## " + sentence(heading.key(), text));
            case GuideBlock.Note note -> part(out, sentence(note.key(), text));
            case GuideBlock.Warning warning -> part(out, said(GuideTexts.WARNING_LINE, text)
                    .formatted(sentence(warning.key(), text)));
            case GuideBlock.Caution caution -> part(out, said(GuideTexts.CAUTION_LINE, text)
                    .formatted(sentence(caution.key(), text)));
            case GuideBlock.Define define -> part(out, sentence(define.termKey(), text) + ": "
                    + sentence(define.definitionKey(), text));
            case GuideBlock.Steps steps -> part(out, numbered(steps.keys().stream().map(key -> sentence(key, text))
                    .toList(), 1));
            case GuideBlock.Checklist list -> part(out, list.lines().stream().map(line -> "- "
                    + joined(sentence(line.itemKey(), text), sentence(line.stateKey(), text)))
                    .collect(Collectors.joining("\n")));
            case GuideBlock.Card card -> part(out, sentence(card.titleKey(), text) + "\n" + numbered(card.steps()
                    .stream().map(step -> joined(sentence(step.nameKey(), text), sentence(step.textKey(), text)))
                    .toList(), card.first()));
            case GuideBlock.Problems problems -> part(out, problems.problems().stream().map(problem -> "- "
                    + joined(sentence(problem.problemKey(), text), sentence(problem.fixKey(), text)))
                    .collect(Collectors.joining("\n")));
            case GuideBlock.Table table -> part(out, table(table, text));
            case GuideBlock.Listing listing -> part(out, FENCE + listing.name() + "\n"
                    + String.join("\n", listing.lines()) + "\n" + FENCE);
            case GuideBlock.Session session -> part(out, FENCE + "\n" + session.lines().stream()
                    .map(line -> line.prompt() + line.text()).collect(Collectors.joining("\n")) + "\n" + FENCE);
            case GuideBlock.Command command -> text.command(command.source())
                    .ifPresent(page -> part(out, command(page, text)));
            case GuideBlock.Plan plan -> part(out, joined(sentence(plan.captionKey(), text), plan.parts().stream()
                    .map(each -> text.itemName(each.item())).distinct().collect(Collectors.joining(", "))));
            case GuideBlock.Modes modes -> {
                for (int at = 0; at < modes.ways().size(); at++) {
                    part(out, sentence(modes.labelKeys().get(at), text) + ":");
                    add(modes.ways().get(at), text, out);
                }
            }
            case GuideBlock.SeeAlso also -> part(out, said(GuideTexts.SEE_ALSO, text) + " "
                    + also.entries().stream().map(text::titleOf).filter(each -> !each.isEmpty())
                    .map(GuidePlain::plain).collect(Collectors.joining(", ")));
            case GuideBlock.Recipes recipes when !recipes.output().isEmpty() ->
                    part(out, said(GuideTexts.RECIPE_OF, text).formatted(text.itemName(recipes.output())));
            case GuideBlock.Figure figure -> part(out, sentence(figure.captionKey(), text));
            case GuideBlock.Picture picture -> part(out, sentence(picture.captionKey(), text));
            case GuideBlock.Multiblock multiblock -> part(out, sentence(multiblock.captionKey(), text));
            case GuideBlock.Structure structure -> part(out, sentence(structure.captionKey(), text));
            default -> {
                // Something to look at, with nothing written under it.
            }
        }
    }

    private static String table(final GuideBlock.Table table, final IGuideText text) {
        final List<String> lines = new ArrayList<>();
        lines.add(sentence(table.captionKey(), text));
        lines.add(row(table.headKeys().stream().map(key -> sentence(key, text)).toList()));
        table.rows().forEach(row -> lines.add(row(row.cells().stream().map(cell -> plain(text.valueText(cell)))
                .toList())));
        return lines.stream().filter(line -> !line.isBlank()).collect(Collectors.joining("\n"));
    }

    private static String row(final List<String> cells) {
        return cells.stream().allMatch(String::isBlank) ? "" : "| " + String.join(" | ", cells) + " |";
    }

    private static String command(final GuideCommand page, final IGuideText text) {
        final List<String> lines = new ArrayList<>();
        lines.add(joined(page.name() + " " + text.said(page.usage()), text.said(page.summary())));
        page.description().forEach(each -> lines.add(text.said(each)));
        page.options().forEach(each -> lines.add("  " + each.flag() + "  " + text.said(each.what())));
        page.examples().forEach(each -> lines.add("  Example: " + each.line() + "  " + text.said(each.what())));
        return lines.stream().map(String::stripTrailing).filter(line -> !line.isBlank())
                .collect(Collectors.joining("\n"));
    }

    private static String numbered(final List<String> lines, final int first) {
        final StringBuilder out = new StringBuilder();
        for (int at = 0; at < lines.size(); at++) {
            out.append(at == 0 ? "" : "\n").append(first + at).append(". ").append(lines.get(at));
        }
        return out.toString();
    }

    private static String said(final TextKey key, final IGuideText text) {
        return text.said(key.text());
    }

    private static String joined(final String name, final String words) {
        return name.isBlank() || words.isBlank() ? name.strip() + words : name.strip() + ": " + words;
    }

    private static String plain(final String sentence) {
        // Where a link leads is a number on a page; with no page, only its words are left.
        final String words = GuideLinks.plain(sentence, target -> NOWHERE, target -> null);
        return words.replace(" (" + NOWHERE + ")", "").replace("(" + NOWHERE + ")", "").strip();
    }

    private static void part(final StringBuilder out, final String words) {
        if (!words.isBlank()) {
            out.append('\n').append(words.strip()).append('\n');
        }
    }
}
