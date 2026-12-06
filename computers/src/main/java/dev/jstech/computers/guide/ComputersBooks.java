/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.guide;

import dev.jstech.computers.registry.ComputingContent;
import dev.jstech.core.content.ItemBuilder;
import dev.jstech.core.content.ItemEntry;
import dev.jstech.core.guide.CoreGuide;
import dev.jstech.core.guide.GuideStyle;
import dev.jstech.core.guide.GuideStyle.CoverPart;
import dev.jstech.core.guide.GuideStyle.PartKind;
import dev.jstech.core.guide.ManualItem;
import dev.jstech.core.guide.ModGuide;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * The books of the systems and the languages, beside the Guide to Operations: the Frames Resource Kit, the Linux Desk
 * Reference, Linux by Hand, the Daemon Handbook, Learning IQL and the Book of Sigma. Each is dressed as the manuals of
 * its systems' time were, bound, papered and covered its own way, and each is an item a player can hold. What they
 * say is written in Markdown, under {@code assets/jsc/jstech/manuals/}, one folder for each book and language; here
 * are the items and the look.
 */
public final class ComputersBooks {

    /** A closed book's board, in the screen's pixels: as tall as the open book, its spine at the left edge. */
    private static final int BOARD_WIDTH = 180;
    private static final int BOARD_HEIGHT = 218;
    private static final String WHITE = "#FFFFFFFF";
    private static final String GOLD = "#FFD8B35A";

    public static final ItemEntry<ManualItem> FRAMES_RESOURCE_KIT = book("frames_resource_kit",
            ComputersGuide.FRAMES_RESOURCE_KIT).named("Frames Resource Kit").register();
    public static final ItemEntry<ManualItem> LINUX_DESK_REFERENCE = book("linux_desk_reference",
            ComputersGuide.LINUX_DESK_REFERENCE).named("The Linux Desk Reference").register();
    public static final ItemEntry<ManualItem> LINUX_BY_HAND = book("linux_by_hand", ComputersGuide.LINUX_BY_HAND)
            .named("Linux by Hand").register();
    public static final ItemEntry<ManualItem> DAEMON_HANDBOOK = book("daemon_handbook",
            ComputersGuide.DAEMON_HANDBOOK).named("The Daemon Handbook").register();
    public static final ItemEntry<ManualItem> LEARNING_IQL = book("learning_iql", ComputersGuide.LEARNING_IQL)
            .named("Learning IQL").register();
    public static final ItemEntry<ManualItem> BOOK_OF_SIGMA = book("book_of_sigma", ComputersGuide.BOOK_OF_SIGMA)
            .named("The Book of Sigma").register();
    public static final ItemEntry<ManualItem> TECH_LARPER_MANUAL = book("tech_larper_manual",
            ComputersGuide.TECH_LARPER_MANUAL).named("The Tech Larper Manual").register();

    private ComputersBooks() {
    }

    /**
     * The book whose manual is {@code manual}, which the Large Scale Printer prints from a computer's help; empty for
     * a manual no book of the systems, the languages or mining is (computers/docs/design/manuals.md).
     */
    public static Optional<ItemEntry<ManualItem>> ofManual(final String manual) {
        for (final ItemEntry<ManualItem> book : List.of(FRAMES_RESOURCE_KIT, LINUX_DESK_REFERENCE, LINUX_BY_HAND,
                DAEMON_HANDBOOK, LEARNING_IQL, BOOK_OF_SIGMA, TECH_LARPER_MANUAL)) {
            if (book.get().manual().equals(manual)) {
                return Optional.of(book);
            }
        }
        return Optional.empty();
    }

    /** Declares the seven books' styles, the look a book's {@code manual.md} names. */
    static void declare(final ModGuide guide) {
        framesResourceKit(guide);
        linuxDeskReference(guide);
        linuxByHand(guide);
        daemonHandbook(guide);
        learningIql(guide);
        bookOfSigma(guide);
        techLarperManual(guide);
    }

    /*
     * A glossy black paperback of the kind sold at airports: Blockwright's gold block, the title in gold, a green chart
     * that only goes up across the foot, a yellow sticker promising pictures, and the press at the bottom.
     */
    private static void techLarperManual(final ModGuide guide) {
        final String gold = "#FFD8A23A";
        final String green = "#FF39D67A";
        final List<CoverPart> parts = board("#FF121216", "#FF2A2A33", "#FF060608");
        parts.add(CoverPart.fill(0, 0, 4, BOARD_HEIGHT, GuideStyle.SPINE));
        parts.add(CoverPart.image(66, 18, 48, "jsc:gui/teracoin/blockwright"));
        parts.add(CoverPart.words(PartKind.CENTRED, 14, 78, 152, 1, 1.5F, gold));
        parts.add(CoverPart.words(PartKind.CENTRED, 14, 96, 152, 2, 2, "#FFF5C451"));
        parts.add(CoverPart.fill(40, 118, 100, 1, gold));
        parts.add(CoverPart.words(PartKind.CENTRED_SMALL, 14, 124, 152, 3, 1, "#FFE8E4D8"));
        // The chart that only goes up, a step at a time, its last step the highest.
        final int[] steps = {176, 170, 172, 164, 166, 156, 150, 142};
        for (int i = 0; i < steps.length; i++) {
            parts.add(CoverPart.fill(20 + i * 18, steps[i], 18, 3, green));
        }
        // The sticker in the corner, and what it promises.
        parts.add(CoverPart.fill(128, 10, 44, 22, "#FFFFD84A"));
        parts.add(CoverPart.words(PartKind.CENTRED_SMALL, 128, 18, 44, 4, 1, "#FF121216"));
        parts.add(CoverPart.words(PartKind.CENTRED_SMALL, 14, 196, 152, 5, 1, gold));
        guide.style("tech_larper_manual", style("jsc:guide/tech_larper_manual", thumbs(GuideStyle.Binding.GLUED,
                GuideStyle.Board.PLAIN, false), parts));
    }

    /** A book's item, which opens that manual, among the programs of J's Computers' own tab beside the Guide. */
    private static ItemBuilder<ManualItem> book(final String path, final String manual) {
        return ComputingContent.CONTENT.item(path, properties -> ManualItem.of(properties, manual))
                .tab(ComputingContent.shelf(ComputingContent.Shelf.PROGRAMS, null));
    }

    private static void framesResourceKit(final ModGuide guide) {
        final List<CoverPart> parts = board("#FFF4F4EF", WHITE, "#FFC9C9C0");
        parts.add(CoverPart.fill(0, 0, 12, BOARD_HEIGHT, GuideStyle.COVER));
        parts.add(CoverPart.fill(11, 0, 1, BOARD_HEIGHT, GuideStyle.SPINE));
        final String[] marks = {"frames_95", "frames_xp", "frames_7", "frames_10", "frames_11"};
        for (int i = 0; i < marks.length; i++) {
            parts.add(CoverPart.image(26 + i * 30, 26, 20, "jsc:gui/splash/" + marks[i] + "_mark"));
        }
        parts.add(CoverPart.fill(22, 52, 150, 1, GuideStyle.RULE));
        parts.add(CoverPart.words(PartKind.BOLD, 22, 64, 154, 1, 2.5F, GuideStyle.HEADING));
        parts.add(CoverPart.words(PartKind.BOLD, 22, 92, 154, 2, 1.5F, GuideStyle.INK));
        parts.add(CoverPart.fill(22, 112, 150, 1, GuideStyle.RULE));
        parts.add(CoverPart.words(PartKind.SMALL, 22, 118, 154, 3, 1, GuideStyle.FAINT));
        parts.add(CoverPart.words(PartKind.SMALL, 22, 126, 154, 4, 1, GuideStyle.FAINT));
        // The band of a technical book of the 1990s, low across the cover.
        parts.add(CoverPart.fill(12, 160, 168, 26, GuideStyle.COVER));
        parts.add(CoverPart.fill(12, 160, 168, 2, GuideStyle.BAND));
        parts.add(CoverPart.words(PartKind.SMALL, 22, 168, 154, 5, 1, WHITE));
        parts.add(CoverPart.words(PartKind.SMALL, 22, 176, 154, 6, 1, WHITE));
        parts.add(CoverPart.image(22, 196, 9, "jsc:gui/emblem/frames_xp"));
        parts.add(CoverPart.words(PartKind.SMALL_BOLD, 34, 197, 142, 7, 1, GuideStyle.INK));
        guide.style("frames_resource_kit", style("jsc:guide/frames_resource_kit", thumbs(GuideStyle.Binding.GLUED,
                GuideStyle.Board.PLAIN, false), parts));
    }

    private static void linuxDeskReference(final ModGuide guide) {
        final List<CoverPart> parts = board("#FF2B2F36", "#FF55595E", "#FF16181C");
        // The wire coil down the spine, each loop through a hole in the board.
        parts.add(CoverPart.grain(PartKind.WIRE, -3, 0, 8, BOARD_HEIGHT, "#FF9AA0AA"));
        parts.add(CoverPart.grain(PartKind.HOLES, 6, 0, 2, BOARD_HEIGHT, "#FF121418"));
        bevel(parts, 28, 30, 132, 70, "#FF101317", "#FF3D434D", "#FF000000");
        parts.add(CoverPart.words(PartKind.CODE, 42, 46, 110, 1, 4, "#FF5FE07A"));
        parts.add(CoverPart.words(PartKind.BOLD, 28, 116, 148, 2, 1.5F, WHITE));
        parts.add(CoverPart.words(PartKind.BOLD, 28, 134, 148, 3, 1.5F, WHITE));
        parts.add(CoverPart.fill(28, 156, 132, 1, "#FF5A616B"));
        parts.add(CoverPart.words(PartKind.SMALL, 28, 162, 148, 4, 1, "#FFCDD6E2"));
        parts.add(CoverPart.words(PartKind.SMALL, 28, 196, 148, 5, 1, "#FF8A929C"));
        guide.style("linux_desk_reference", style("jsc:guide/linux_desk_reference", thumbs(GuideStyle.Binding.WIRE,
                GuideStyle.Board.PLAIN, false), parts));
    }

    private static void linuxByHand(final ModGuide guide) {
        final List<CoverPart> parts = board("#FFB48A5A", "#FFC9A272", "#FF7D5A34");
        parts.add(CoverPart.grain(PartKind.KRAFT, 1, 1, BOARD_WIDTH - 2, BOARD_HEIGHT - 2, "#FFB48A5A"));
        parts.add(CoverPart.grain(PartKind.WIRE, -5, 0, 10, BOARD_HEIGHT, "#FF2A2A2A"));
        // The label pasted on the kraft, its lines left for the owner to fill in.
        bevel(parts, 32, 40, 124, 84, "#FFFBF8EE", WHITE, "#FFCFC7B2");
        parts.add(CoverPart.fill(32, 40, 124, 6, "#FFC94A4A"));
        parts.add(CoverPart.words(PartKind.BOLD, 40, 54, 112, 1, 1.5F, GuideStyle.INK));
        parts.add(CoverPart.words(PartKind.BOLD, 40, 70, 112, 2, 1.5F, GuideStyle.INK));
        parts.add(CoverPart.words(PartKind.SMALL, 40, 90, 112, 3, 1, GuideStyle.FAINT));
        parts.add(CoverPart.words(PartKind.SMALL, 40, 99, 112, 4, 1, GuideStyle.FAINT));
        parts.add(CoverPart.fill(40, 106, 108, 1, "#FFB8C6D8"));
        parts.add(CoverPart.words(PartKind.SMALL, 40, 109, 112, 5, 1, GuideStyle.FAINT));
        parts.add(CoverPart.fill(40, 116, 108, 1, "#FFB8C6D8"));
        parts.add(CoverPart.stamp(79, 146, 92, 20, 6, -5, "#FFB3261E"));
        // A lab notebook: squared paper, and a paper flag of another colour stuck on for each chapter.
        final GuideStyle.Make make = new GuideStyle.Make(GuideStyle.Binding.WIRE, GuideStyle.Board.KRAFT,
                GuideStyle.Paper.GRAPH, GuideStyle.Marks.FLAGS,
                List.of("#FFF6E27A", "#FFF2A6C0", "#FF9FDCAE", "#FF9CC8F0", "#FFF6C27A"), false);
        guide.style("linux_by_hand", style("jsc:guide/linux_by_hand", make, parts));
    }

    private static void daemonHandbook(final ModGuide guide) {
        final List<CoverPart> parts = board("#FF7A1818", "#FF954646", "#FF4A0C0C");
        parts.add(CoverPart.grain(PartKind.CLOTH, 1, 0, BOARD_WIDTH - 2, BOARD_HEIGHT, GuideStyle.COVER));
        parts.add(CoverPart.frame(14, 14, 152, 190, GOLD));
        parts.add(CoverPart.frame(17, 17, 146, 184, "#FFA96639"));
        parts.add(CoverPart.image(72, 38, 36, "jsc:gui/splash/freebsd_orb"));
        parts.add(CoverPart.words(PartKind.CENTRED, 20, 90, 140, 1, 1.5F, GOLD));
        parts.add(CoverPart.words(PartKind.CENTRED, 20, 108, 140, 2, 1.5F, GOLD));
        parts.add(CoverPart.fill(48, 128, 84, 1, GOLD));
        parts.add(CoverPart.words(PartKind.CENTRED_SMALL, 20, 134, 140, 3, 1, "#FFF0D48A"));
        parts.add(CoverPart.words(PartKind.CENTRED_SMALL, 20, 184, 140, 4, 1, GOLD));
        // The ribbon's tail, out of the bottom edge.
        parts.add(CoverPart.fill(142, BOARD_HEIGHT - 6, 5, 6, GuideStyle.RIBBON));
        guide.style("daemon_handbook", style("jsc:guide/daemon_handbook", thumbs(GuideStyle.Binding.SEWN,
                GuideStyle.Board.CLOTH, true), parts));
    }

    private static void learningIql(final ModGuide guide) {
        final List<CoverPart> parts = board(WHITE, WHITE, "#FFCFC8DA");
        parts.add(CoverPart.fill(0, 0, BOARD_WIDTH, 140, GuideStyle.COVER));
        // A result set, one of its rows picked.
        final int[] lefts = {20, 80, 116};
        final int[] widths = {60, 36, 36};
        for (int row = 0; row < 6; row++) {
            for (int column = 0; column < lefts.length; column++) {
                parts.add(CoverPart.frame(lefts[column], 16 + row * 12, widths[column], 13, "#FF82719C"));
                if (row == 3) {
                    parts.add(CoverPart.fill(lefts[column] + 1, 17 + row * 12, widths[column] - 2, 11,
                            "#FFF0B23A"));
                }
            }
        }
        parts.add(CoverPart.words(PartKind.BOLD, 20, 96, 156, 1, 1.5F, WHITE));
        parts.add(CoverPart.words(PartKind.BOLD, 20, 114, 156, 2, 2, WHITE));
        parts.add(CoverPart.words(PartKind.SMALL, 20, 148, 156, 3, 1, GuideStyle.INK));
        parts.add(CoverPart.words(PartKind.SMALL, 20, 156, 156, 4, 1, GuideStyle.INK));
        final String[] engines = {"iqlengine", "nextgreiql", "youriql"};
        for (int i = 0; i < engines.length; i++) {
            parts.add(CoverPart.image(20, 168 + i * 14, 12, "jsc:gui/program/" + engines[i] + "/frames_xp"));
            parts.add(CoverPart.words(PartKind.SMALL, 36, 171 + i * 14, 140, 5 + i, 1, GuideStyle.FAINT));
        }
        guide.style("learning_iql", style("jsc:guide/learning_iql", thumbs(GuideStyle.Binding.GLUED,
                GuideStyle.Board.PLAIN, false), parts));
    }

    private static void bookOfSigma(final ModGuide guide) {
        final List<CoverPart> parts = board("#FFFBFBF8", WHITE, "#FFD3D3CC");
        parts.add(CoverPart.words(PartKind.SMALL_BOLD, 20, 22, 156, 1, 1, GuideStyle.FAINT));
        parts.add(CoverPart.image(20, 40, 46, 58, "jsc:gui/guide/sigma"));
        parts.add(CoverPart.words(PartKind.BOLD, 76, 82, 100, 2, 2, GuideStyle.INK));
        parts.add(CoverPart.fill(20, 112, 140, 1, GuideStyle.RULE));
        parts.add(CoverPart.words(PartKind.SMALL, 20, 118, 156, 3, 1, GuideStyle.FAINT));
        parts.add(CoverPart.words(PartKind.SMALL, 20, 126, 156, 4, 1, GuideStyle.FAINT));
        parts.add(CoverPart.words(PartKind.SMALL, 20, 170, 156, 5, 1, GuideStyle.FAINT));
        parts.add(CoverPart.image(20, 186, 12, "jsc:gui/program/sgsc/frames_xp"));
        parts.add(CoverPart.words(PartKind.SMALL_BOLD, 36, 189, 140, 6, 1, GuideStyle.INK));
        guide.style("book_of_sigma", style("jsc:guide/book_of_sigma", thumbs(GuideStyle.Binding.GLUED,
                GuideStyle.Board.PLAIN, false), parts));
    }

    /** A book's style: its pages laid out as a binder's, and the bar the Guide to Operations fills while it opens. */
    private static GuideStyle style(final String palette, final GuideStyle.Make make, final List<CoverPart> parts) {
        // Held over an item, the manual key lights blue blocks one after another, as Frames XP did while it loaded.
        return CoreGuide.book(palette, make, parts).withHoldBar(GuideStyle.HoldBar.BLOCKS);
    }

    /** How a book with a printed thumb index is made, its blocks in its heading's colour and its band's by turns. */
    private static GuideStyle.Make thumbs(final GuideStyle.Binding binding, final GuideStyle.Board board,
                                          final boolean ribbon) {
        return new GuideStyle.Make(binding, board, GuideStyle.Paper.PLAIN, GuideStyle.Marks.THUMB,
                List.of(GuideStyle.HEADING, GuideStyle.BAND), ribbon);
    }

    /** The closed book's board: its colour, lit along its top and left edges and shaded along the others. */
    private static List<CoverPart> board(final String fill, final String light, final String dark) {
        final List<CoverPart> parts = new ArrayList<>();
        bevel(parts, 0, 0, BOARD_WIDTH, BOARD_HEIGHT, fill, light, dark);
        return parts;
    }

    /** A raised plate: a rectangle of a colour, lit along its top and left edges and shaded along the others. */
    private static void bevel(final List<CoverPart> parts, final int x, final int y, final int width,
                              final int height, final String fill, final String light, final String dark) {
        parts.add(CoverPart.fill(x, y, width, height, fill));
        parts.add(CoverPart.fill(x, y, width, 1, light));
        parts.add(CoverPart.fill(x, y, 1, height, light));
        parts.add(CoverPart.fill(x, y + height - 1, width, 1, dark));
        parts.add(CoverPart.fill(x + width - 1, y, 1, height, dark));
    }
}
