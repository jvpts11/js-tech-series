/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.guide;

import dev.jstech.computers.os.edit.CodeRuns;
import dev.jstech.computers.program.iql.IqlColouring;
import dev.jstech.computers.registry.ComputingContent;
import dev.jstech.core.content.ItemEntry;
import dev.jstech.core.guide.CoreGuide;
import dev.jstech.core.guide.GuideCode;
import dev.jstech.core.guide.GuideGifts;
import dev.jstech.core.guide.GuideHighlighters;
import dev.jstech.core.guide.GuideStyle;
import dev.jstech.core.guide.ManualItem;
import dev.jstech.core.guide.ModGuide;

/**
 * J's Computers in the manuals: its chapter, shown both in the series' Technical Reference and in the mod's own Guide
 * to Operations, the beige binder of the computer manuals of the early 1980s, and the books of the systems and the
 * languages beside it. Every word of them is written in Markdown, under {@code assets/jsc/jstech/manuals/}, a folder
 * for each manual and language (core/docs/MANUALS.md); what is declared here is what only code can give: the items a
 * player holds, the books' looks, the tables read from the mod's things, the families of items the entries are the
 * pages of, and the colours of the languages' listings.
 */
public final class ComputersGuide {

    /** The mod's own manual, and the style it is drawn in. */
    public static final String GUIDE_TO_OPERATIONS = "jsc:guide_to_operations";
    /** The books of the systems and the languages, beside the Guide, each the first a system's help opens. */
    public static final String FRAMES_RESOURCE_KIT = "jsc:frames_resource_kit";
    public static final String LINUX_DESK_REFERENCE = "jsc:linux_desk_reference";
    public static final String LINUX_BY_HAND = "jsc:linux_by_hand";
    public static final String DAEMON_HANDBOOK = "jsc:daemon_handbook";
    public static final String LEARNING_IQL = "jsc:learning_iql";
    public static final String BOOK_OF_SIGMA = "jsc:book_of_sigma";
    /** The book of mining Teracoin: the miner, the rigs, the ASICs and the pools, step by step, with scenes. */
    public static final String TECH_LARPER_MANUAL = "jsc:tech_larper_manual";
    /** The field guide of a survival world: the energy, the ores, the chain and the first computer, in order. */
    public static final String PROGRAMMERS_SURVIVAL_GUIDE = "jsc:programmers_survival_guide";
    /** OpenBSD's own book, from its installer's questions to its debugger, which an OpenBSD machine's help opens. */
    public static final String SECURE_BY_DEFAULT = "jsc:secure_by_default";
    /** The Wi-Fi booklet: access points, cards, the network's Wi-Fi, and joining it from every system and portable. */
    public static final String WIRELESS_HANDBOOK = "jsc:wireless_handbook";
    /** The binder of WAN Gateway Computers and BorderLink: lines, ports and rights, and federated networks at work. */
    public static final String BORDERLINK_GUIDE = "jsc:borderlink_guide";
    public static final String EMBARRASSINGLY_PARALLEL = "jsc:embarrassingly_parallel";
    /** The AI's paperback: the machines, the Neural Manager, datasets, the statements and what models are good for. */
    public static final String TEACH_YOUR_GRAPHICS_CARD = "jsc:teach_your_graphics_card";
    /** Quince's owner's handbook: its computers, what may be opened, its systems, its portables, its servers. */
    public static final String PAYING_MORE_FOR_LESS = "jsc:paying_more_for_less";
    /** The telephones' and the glasses' handbook: picking one, its settings, its camera, its apps, making one. */
    public static final String DOOMSCROLLING_FOR_BEGINNERS = "jsc:doomscrolling_for_beginners";
    /** The quantum computer's book: building one, its cold, what a network asks of it, Quizkit, and the wallets. */
    public static final String SPOOKY_ACTION_AT_A_PREMIUM = "jsc:spooky_action_at_a_premium";
    /** The book of machines inside machines: the hypervisors, zones, Harborer's containers and Helmsman's clusters. */
    public static final String IT_WORKS_ON_MY_MACHINE = "jsc:it_works_on_my_machine";
    /** The book of sites: a first page in Blazar, pages that answer, the server, the padlock and what breaks. */
    public static final String SHIP_IT_ON_FRIDAY = "jsc:ship_it_on_friday";
    public static final String OPERATIONS_STYLE = "jsc:operations";
    /** What a listing of the network's query language names its language, as its files' extension does. */
    public static final String IQL = "iql";

    public static final ItemEntry<ManualItem> MANUAL = ComputingContent.CONTENT.item("guide_to_operations",
            properties -> ManualItem.of(properties, GUIDE_TO_OPERATIONS)).named("Guide to Operations")
            .tab(ComputingContent.shelf(ComputingContent.Shelf.PROGRAMS, null)).register();

    private ComputersGuide() {
    }

    /** Declares what the manuals read from the mod's code, before anything reads them. */
    public static void declare() {
        // The tables the pages read from the things themselves: the cables, the machines, the servers and their cards.
        CableFacts.declare();
        MachineFacts.declare();
        RackFacts.declare();
        SigmaReferenceFacts.declare();
        // The families of parts and blocks the manuals' entries are the pages of, asked for as the manuals are read.
        ComputersFamilies.register();
        // A listing in one of the machines' languages is coloured as the game's editors colour it.
        LanguageHighlighting.declare();
        final ModGuide guide = ComputingContent.CONTENT.guide();
        // Held over an item, the manual key lights blue blocks one after another, as Frames XP did while it loaded.
        guide.style("operations", CoreGuide.binder("jsc:guide/operations", true)
                .withHoldBar(GuideStyle.HoldBar.BLOCKS));
        ComputersBooks.declare(guide);
        // A new player is handed the survival guide with the Technical Reference, where the guide exists.
        ComputersBooks.PROGRAMMERS_SURVIVAL_GUIDE.ifPresent(book -> GuideGifts.giveOnFirstJoin(
                PROGRAMMERS_SURVIVAL_GUIDE, book));
        // Sigma and Sigma# colour themselves as languages the game compiles; the network's queries are coloured here.
        GuideHighlighters.register(IQL, lines -> GuideCode.runs(lines, IqlColouring.spans(lines).stream()
                .map(span -> new GuideCode.Span(span.line(), span.column(), span.length(), inkOf(span.ink())))
                .toList()));
    }

    /** What the manuals colour a kind of the editors' code as: the same kinds, by their own names. */
    private static GuideCode.Ink inkOf(final CodeRuns.Ink ink) {
        return switch (ink) {
            case PLAIN -> GuideCode.Ink.PLAIN;
            case KEYWORD -> GuideCode.Ink.KEYWORD;
            case NAME -> GuideCode.Ink.NAME;
            case TEXT -> GuideCode.Ink.TEXT;
            case NUMBER -> GuideCode.Ink.NUMBER;
            case COMMENT -> GuideCode.Ink.COMMENT;
            case SYMBOL -> GuideCode.Ink.SYMBOL;
        };
    }
}
