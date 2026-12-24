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
import net.neoforged.fml.ModList;

/**
 * The books of the systems and the languages, beside the Guide to Operations: the Frames Resource Kit, the Linux Desk
 * Reference, Linux by Hand, the Daemon Handbook, Secure by Default, the Wireless Handbook, the BorderLink
 * Administrator's Guide, Learning IQL, the Book of Sigma, the Tech Larper Manual, and the Programmer's Survival Guide
 * of a world without J's Industrial. Each is
 * dressed as the manuals of its systems' time were, bound, papered and covered its own way, and each is an item a
 * player can hold. What they say is written in Markdown, under {@code assets/jsc/jstech/manuals/}, one folder for
 * each book and language; here are the items and the look.
 */
public final class ComputersBooks {

    /** A closed book's board, in the screen's pixels: as tall as the open book, its spine at the left edge. */
    private static final int BOARD_WIDTH = 180;
    private static final int BOARD_HEIGHT = 218;
    /** A sticker on a cover, tall enough for two small lines. */
    private static final int STICKER_HEIGHT = 20;
    private static final String WHITE = "#FFFFFFFF";
    private static final String GOLD = "#FFD8B35A";
    /* J's Industrial's id: a survival world with it follows its chain and its manuals, not the survival guide. */
    private static final String INDUSTRIAL = "jsindustrial";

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
    public static final ItemEntry<ManualItem> SECURE_BY_DEFAULT = book("secure_by_default",
            ComputersGuide.SECURE_BY_DEFAULT).named("Secure by Default").register();
    public static final ItemEntry<ManualItem> WIRELESS_HANDBOOK = book("wireless_handbook",
            ComputersGuide.WIRELESS_HANDBOOK).named("The Wireless Handbook").register();
    public static final ItemEntry<ManualItem> BORDERLINK_GUIDE = book("borderlink_guide",
            ComputersGuide.BORDERLINK_GUIDE).named("BorderLink Administrator's Guide").register();
    public static final ItemEntry<ManualItem> EMBARRASSINGLY_PARALLEL = book("embarrassingly_parallel",
            ComputersGuide.EMBARRASSINGLY_PARALLEL).named("Embarrassingly Parallel").register();
    /** The AI's glossy paperback (computers/docs/design/ai.md). */
    public static final ItemEntry<ManualItem> TEACH_YOUR_GRAPHICS_CARD = book("teach_your_graphics_card",
            ComputersGuide.TEACH_YOUR_GRAPHICS_CARD).named("Teach Your Graphics Card to Hallucinate").register();
    /** Quince's owner's handbook, its computers and its systems. */
    public static final ItemEntry<ManualItem> PAYING_MORE_FOR_LESS = book("paying_more_for_less",
            ComputersGuide.PAYING_MORE_FOR_LESS).named("Paying More for Less").register();
    /** The handbook of the telephones, the apps players make for them and the augmented reality glasses. */
    public static final ItemEntry<ManualItem> DOOMSCROLLING_FOR_BEGINNERS = book("doomscrolling_for_beginners",
            ComputersGuide.DOOMSCROLLING_FOR_BEGINNERS).named("Doomscrolling for Beginners").register();
    /** The quantum computer's coffee-table book, as costly to keep cold as its subject. */
    public static final ItemEntry<ManualItem> SPOOKY_ACTION_AT_A_PREMIUM = book("spooky_action_at_a_premium",
            ComputersGuide.SPOOKY_ACTION_AT_A_PREMIUM).named("Spooky Action at a Premium").register();
    /** The book of virtual machines and containers, whose author's own machine is in every copy. */
    public static final ItemEntry<ManualItem> IT_WORKS_ON_MY_MACHINE = book("it_works_on_my_machine",
            ComputersGuide.IT_WORKS_ON_MY_MACHINE).named("It Works on My Machine").register();
    /** The book of building sites with Blazar, at the hour nobody should. */
    public static final ItemEntry<ManualItem> SHIP_IT_ON_FRIDAY = book("ship_it_on_friday",
            ComputersGuide.SHIP_IT_ON_FRIDAY).named("Ship It on Friday").register();
    /**
     * The Programmer's Survival Guide: how a survival world starts on J's Computers' own chain, given with the
     * Technical Reference on a player's first join; only where J's Industrial is not installed.
     */
    public static final Optional<ItemEntry<ManualItem>> PROGRAMMERS_SURVIVAL_GUIDE = survivalGuide();

    private ComputersBooks() {
    }

    /**
     * The book whose manual is {@code manual}, which the Large Scale Printer prints from a computer's help; empty for
     * a manual no book of the systems, the languages, mining or a survival world is
     * (computers/docs/design/manuals.md).
     */
    public static Optional<ItemEntry<ManualItem>> ofManual(final String manual) {
        final List<ItemEntry<ManualItem>> books = new ArrayList<>(List.of(FRAMES_RESOURCE_KIT, LINUX_DESK_REFERENCE,
                LINUX_BY_HAND, DAEMON_HANDBOOK, LEARNING_IQL, BOOK_OF_SIGMA, TECH_LARPER_MANUAL, SECURE_BY_DEFAULT,
                WIRELESS_HANDBOOK, BORDERLINK_GUIDE, EMBARRASSINGLY_PARALLEL, TEACH_YOUR_GRAPHICS_CARD,
                PAYING_MORE_FOR_LESS, DOOMSCROLLING_FOR_BEGINNERS, SPOOKY_ACTION_AT_A_PREMIUM, IT_WORKS_ON_MY_MACHINE,
                SHIP_IT_ON_FRIDAY));
        PROGRAMMERS_SURVIVAL_GUIDE.ifPresent(books::add);
        for (final ItemEntry<ManualItem> book : books) {
            if (book.get().manual().equals(manual)) {
                return Optional.of(book);
            }
        }
        return Optional.empty();
    }

    /**
     * Whether this game holds the manual: every one does but the Programmer's Survival Guide, which only a game
     * without J's Industrial does, its pages left out of a computer's help with its book.
     */
    public static boolean inThisGame(final String manual) {
        return !ComputersGuide.PROGRAMMERS_SURVIVAL_GUIDE.equals(manual) || PROGRAMMERS_SURVIVAL_GUIDE.isPresent();
    }

    /** Declares the books' styles, the look a book's {@code manual.md} names. */
    static void declare(final ModGuide guide) {
        framesResourceKit(guide);
        linuxDeskReference(guide);
        linuxByHand(guide);
        daemonHandbook(guide);
        learningIql(guide);
        bookOfSigma(guide);
        techLarperManual(guide);
        programmersSurvivalGuide(guide);
        secureByDefault(guide);
        wirelessHandbook(guide);
        borderLinkGuide(guide);
        embarrassinglyParallel(guide);
        teachYourGraphicsCard(guide);
        payingMoreForLess(guide);
        doomscrollingForBeginners(guide);
        spookyActionAtAPremium(guide);
        itWorksOnMyMachine(guide);
        shipItOnFriday(guide);
    }

    /*
     * The book of virtual machines and containers: on a navy board, a quay where a crane lowers one more container on
     * a ship, its side open on the very computer the program works on; the title in white and orange, what it covers,
     * and a yellow sticker with how far it was tested.
     */
    private static void itWorksOnMyMachine(final ModGuide guide) {
        final String orange = "#FFF08A24";
        final String pale = "#FFC5D9E6";
        final String ink = "#FF2A1E00";
        final List<CoverPart> parts = board("#FF0A2F4A", "#FF12496F", "#FF06202F");
        parts.add(CoverPart.image(6, 8, 160, 122, "jsc:gui/guide/harbour_mark"));
        parts.add(CoverPart.words(PartKind.BOLD, 8, 137, 166, 1, 1.5F, WHITE));
        parts.add(CoverPart.words(PartKind.BOLD, 8, 152, 166, 2, 1.5F, orange));
        parts.add(CoverPart.fill(8, 169, 156, 1, orange));
        parts.add(CoverPart.words(PartKind.SMALL, 8, 174, 160, 3, 1, pale));
        parts.add(CoverPart.words(PartKind.SMALL, 8, 182, 160, 4, 1, pale));
        sticker(parts, 92, 191, 74, "#FF04141F", "#FFF2C230", "#FFFBE68A");
        parts.add(CoverPart.words(PartKind.SMALL_BOLD, 97, 194, 76, 5, 1, ink));
        parts.add(CoverPart.words(PartKind.SMALL_BOLD, 97, 202, 76, 6, 1, ink));
        parts.add(CoverPart.words(PartKind.SMALL_BOLD, 8, 199, 84, 7, 1, "#FF8FB0C6"));
        guide.style("it_works_on_my_machine", style("jsc:guide/it_works_on_my_machine",
                thumbs(GuideStyle.Binding.GLUED, GuideStyle.Board.PLAIN, false), parts));
    }

    /*
     * The book of sites: on a purple board, a wall calendar on a Friday at one minute to five, the red button pushed,
     * the rack at the end of its wire on fire, and what the site says by then; the title in white and yellow, what it
     * covers, and a yellow sticker with what is not included.
     */
    private static void shipItOnFriday(final ModGuide guide) {
        final String yellow = "#FFFFD24A";
        final String lilac = "#FFD9CCF5";
        final String night = "#FF1D1730";
        final String dim = "#FF6D6585";
        final String ink = "#FF2A1E00";
        final List<CoverPart> parts = board("#FF4A2696", "#FF6F45C8", "#FF2B1460");
        for (int y = 6; y < 210; y += 6) {
            parts.add(CoverPart.fill(4, y, 166, 1, "#FF502B9F"));
        }
        parts.add(CoverPart.image(14, 8, 152, 132, "jsc:gui/guide/friday_mark"));
        parts.add(CoverPart.words(PartKind.CENTRED, 14, 18, 92, 4, 1.5F, WHITE));
        parts.add(CoverPart.words(PartKind.CENTRED, 14, 41, 92, 5, 2, night));
        parts.add(CoverPart.words(PartKind.SMALL, 24, 68, 80, 6, 1, dim));
        parts.add(CoverPart.words(PartKind.SMALL, 24, 76, 80, 7, 1, dim));
        parts.add(CoverPart.words(PartKind.CENTRED, 122, 43, 36, 8, 0.75F, WHITE));
        parts.add(CoverPart.words(PartKind.BOLD, 20, 111, 76, 9, 1.5F, "#FFD8322C"));
        parts.add(CoverPart.words(PartKind.SMALL, 20, 126, 76, 10, 1, dim));
        parts.add(CoverPart.words(PartKind.BOLD, 14, 147, 160, 1, 1.5F, WHITE));
        parts.add(CoverPart.words(PartKind.BOLD, 14, 162, 160, 2, 1.5F, yellow));
        parts.add(CoverPart.fill(14, 178, 150, 1, yellow));
        parts.add(CoverPart.words(PartKind.SMALL, 14, 183, 160, 3, 1, lilac));
        sticker(parts, 94, 192, 76, "#FF2B1460", yellow, "#FFFFF0B8");
        parts.add(CoverPart.words(PartKind.SMALL_BOLD, 98, 195, 76, 11, 1, ink));
        parts.add(CoverPart.words(PartKind.SMALL_BOLD, 98, 203, 76, 12, 1, ink));
        parts.add(CoverPart.words(PartKind.SMALL_BOLD, 14, 199, 80, 13, 1, "#FFAC95E0"));
        guide.style("ship_it_on_friday", style("jsc:guide/ship_it_on_friday",
                thumbs(GuideStyle.Binding.GLUED, GuideStyle.Board.PLAIN, false), parts));
    }

    /** A sticker of two lines stuck on a cover, with the shadow it throws on the board. */
    private static void sticker(final List<CoverPart> parts, final int x, final int y, final int width,
                                final String shadow, final String fill, final String light) {
        parts.add(CoverPart.fill(x + 2, y + 2, width, STICKER_HEIGHT, shadow));
        parts.add(CoverPart.fill(x, y, width, STICKER_HEIGHT, fill));
        parts.add(CoverPart.fill(x, y, width, 2, light));
    }

    /*
     * The quantum computer's coffee-table book, which is the machine's own glass case at night: the gold chandelier,
     * its plates one under another down to the copper can glowing violet at its foot, a price sticker over the glass
     * with what is not included, the title in white and gold, what it covers, and the maker's stripes.
     */
    private static void spookyActionAtAPremium(final ModGuide guide) {
        final List<CoverPart> parts = board("#FF0C0E16", "#FF2A2E40", "#FF05060A");
        parts.add(CoverPart.fill(24, 10, 140, 118, "#FF11131F"));
        parts.add(CoverPart.frame(24, 10, 140, 118, "#FF3A4058"));
        parts.add(CoverPart.fill(28, 14, 1, 108, "#FF252A3E"));
        parts.add(CoverPart.fill(32, 14, 1, 80, "#FF1C2030"));
        parts.add(CoverPart.image(40, 15, 100, 112, "jsc:gui/guide/quantum_chandelier"));
        parts.add(CoverPart.fill(116, 92, 60, 25, "#FF0A0B0F"));
        parts.add(CoverPart.fill(114, 90, 60, 25, "#FFF2C230"));
        parts.add(CoverPart.fill(114, 90, 60, 2, "#FFFBE68A"));
        parts.add(CoverPart.words(PartKind.SMALL_BOLD, 118, 95, 62, 5, 1, "#FF2A1E00"));
        parts.add(CoverPart.words(PartKind.SMALL_BOLD, 118, 104, 62, 6, 1, "#FF2A1E00"));
        parts.add(CoverPart.words(PartKind.BOLD, 24, 136, 150, 1, 1.5F, WHITE));
        parts.add(CoverPart.words(PartKind.BOLD, 24, 152, 150, 2, 1.5F, "#FFE0B04A"));
        parts.add(CoverPart.fill(24, 169, 140, 1, "#FF7444D6"));
        parts.add(CoverPart.words(PartKind.SMALL, 24, 174, 150, 3, 1, "#FFB9BFD2"));
        parts.add(CoverPart.words(PartKind.SMALL, 24, 182, 150, 4, 1, "#FFB9BFD2"));
        // The maker's eight stripes across the foot of the board, its name let into them.
        for (int stripe = 0; stripe < 4; stripe++) {
            parts.add(CoverPart.fill(24, 196 + stripe * 4, 140, 2, "#FF2F6BFF"));
        }
        parts.add(CoverPart.fill(72, 194, 44, 18, "#FF0C0E16"));
        parts.add(CoverPart.words(PartKind.BOLD, 85, 199, 44, 7, 1, WHITE));
        guide.style("spooky_action_at_a_premium", style("jsc:guide/spooky_action_at_a_premium",
                thumbs(GuideStyle.Binding.GLUED, GuideStyle.Board.PLAIN, false), parts));
    }

    /*
     * The AI's glossy hype paperback: a night-violet board; above, the diamond it was asked for melting from the bottom
     * into AI Slop's smears; a graphics card whose three fans glow; the title in white and magenta, what it covers, a
     * magenta band with the roast, and the maker.
     */
    private static void teachYourGraphicsCard(final ModGuide guide) {
        final String magenta = "#FFE0369A";
        final String lilac = "#FFC6B4E0";
        final String[] slop = {"#FFC9A3B3", "#FF39D6C4", "#FFF0B23A", "#FFD83A3A", "#FF5FD16A", "#FF8E5CC4"};
        final List<CoverPart> parts = board("#FF170C24", "#FF2E1A48", "#FF0B0612");
        final String[] diamond = {"...##...", "..####..", ".######.", "########", ".######.", "..####..", "...##..."};
        for (int row = 0; row < diamond.length; row++) {
            for (int col = 0; col < diamond[row].length(); col++) {
                if (diamond[row].charAt(col) == '#') {
                    parts.add(CoverPart.fill(84 + col * 4, 16 + row * 4, 4, 4,
                            (row + col) % 5 == 0 ? "#FFBFF7F3" : "#FF4FE0E0"));
                }
            }
        }
        for (int col = 0; col < 8; col++) {
            final int drip = 3 + (col * 7) % 5;
            for (int d = 0; d < drip; d++) {
                parts.add(CoverPart.fill(84 + col * 4, 44 + d * 3, 4, 3, slop[(col + d) % slop.length]));
            }
        }
        parts.add(CoverPart.fill(34, 60, 132, 30, "#FF2B2B33"));
        parts.add(CoverPart.fill(34, 60, 132, 2, "#FF4A4A56"));
        parts.add(CoverPart.fill(34, 88, 132, 2, "#FF16161C"));
        for (int fan = 0; fan < 3; fan++) {
            final int x = 44 + fan * 40;
            parts.add(CoverPart.fill(x, 65, 28, 20, "#FF16161C"));
            parts.add(CoverPart.fill(x + 2, 67, 24, 16, "#FF256C67"));
            parts.add(CoverPart.fill(x + 11, 72, 6, 6, "#FF39D6C4"));
        }
        parts.add(CoverPart.fill(166, 56, 4, 38, "#FF9AA0AA"));
        parts.add(CoverPart.fill(42, 90, 90, 4, "#FFC9A23A"));
        parts.add(CoverPart.words(PartKind.BOLD, 30, 104, 150, 1, 1.5F, WHITE));
        parts.add(CoverPart.words(PartKind.BOLD, 30, 120, 150, 2, 1.5F, WHITE));
        parts.add(CoverPart.words(PartKind.BOLD, 30, 136, 150, 3, 1.5F, magenta));
        parts.add(CoverPart.words(PartKind.SMALL, 30, 152, 150, 4, 1, lilac));
        parts.add(CoverPart.fill(20, 164, 168, 24, magenta));
        parts.add(CoverPart.fill(20, 164, 168, 2, "#FFF07AC0"));
        parts.add(CoverPart.words(PartKind.SMALL_BOLD, 30, 170, 150, 5, 1, WHITE));
        parts.add(CoverPart.words(PartKind.SMALL_BOLD, 30, 178, 150, 6, 1, WHITE));
        parts.add(CoverPart.words(PartKind.SMALL_BOLD, 30, 198, 150, 7, 1, lilac));
        guide.style("teach_your_graphics_card", style("jsc:guide/teach_your_graphics_card",
                thumbs(GuideStyle.Binding.GLUED, GuideStyle.Board.PLAIN, false), parts));
    }

    /*
     * Quince's owner's handbook, in the minimal luxury it laughs at: a white board almost bare, one small quince in the
     * middle, a thin grey title and a rule, and a red price sticker in the corner that costs more than the book.
     */
    private static void payingMoreForLess(final ModGuide guide) {
        final String grey = "#FF8A8A8E";
        final String ink = "#FF3A3A3E";
        final List<CoverPart> parts = board("#FFF7F7F5", WHITE, "#FFD6D6D2");
        final String[] fruit = {"....###....", "...#####...", "...#####...", "..#######..", ".#########.",
            "###########", "###########", "###########", ".#########.", "..#######.."};
        for (int row = 0; row < fruit.length; row++) {
            for (int col = 0; col < fruit[row].length(); col++) {
                if (fruit[row].charAt(col) == '#') {
                    final String colour = row < 5 && col < 5 ? "#FFF4DD7C"
                            : row > 7 || col > 8 ? "#FFB8962A" : "#FFE7C64A";
                    parts.add(CoverPart.fill(81 + col * 4, 40 + (row + 2) * 4, 4, 4, colour));
                }
            }
        }
        parts.add(CoverPart.fill(101, 40, 4, 8, "#FF6B4A2A"));
        parts.add(CoverPart.fill(105, 40, 12, 4, "#FF5D9A4A"));
        parts.add(CoverPart.fill(109, 36, 8, 4, "#FF5D9A4A"));
        parts.add(CoverPart.words(PartKind.WORDS, 52, 104, 140, 1, 1.5F, ink));
        parts.add(CoverPart.words(PartKind.WORDS, 66, 120, 120, 2, 1.5F, ink));
        parts.add(CoverPart.fill(74, 138, 60, 1, "#FFB4B4B8"));
        parts.add(CoverPart.words(PartKind.SMALL, 46, 146, 140, 3, 1, grey));
        parts.add(CoverPart.fill(132, 12, 46, 20, "#FFD83A3A"));
        parts.add(CoverPart.fill(132, 12, 46, 2, "#FFF07070"));
        parts.add(CoverPart.words(PartKind.SMALL_BOLD, 136, 15, 40, 4, 1, WHITE));
        parts.add(CoverPart.words(PartKind.SMALL_BOLD, 136, 23, 40, 5, 1, WHITE));
        parts.add(CoverPart.words(PartKind.SMALL, 52, 182, 140, 6, 1, grey));
        parts.add(CoverPart.words(PartKind.SMALL_BOLD, 30, 198, 150, 7, 1, "#FFB4B4B8"));
        guide.style("paying_more_for_less", style("jsc:guide/paying_more_for_less",
                thumbs(GuideStyle.Binding.GLUED, GuideStyle.Board.PLAIN, false), parts));
    }

    /*
     * The telephones' and the glasses' handbook, which is the telephone itself at a quarter to four in the morning: its
     * glass with the hour and one per cent of battery left, a post of its feed with a creeper in it, the title come in
     * over it as a notification, and a pair of glasses over the next post, reading what is behind them.
     */
    private static void doomscrollingForBeginners(final ModGuide guide) {
        final String post = "#FF1A2030";
        final String grey = "#FF8A93A8";
        final String line = "#FF3B4560";
        final String red = "#FFFF4B4B";
        final String cyan = "#FF78EBFF";
        final List<CoverPart> parts = board("#FF1B1E27", "#FF3A3F4E", "#FF0A0B0F");
        parts.add(CoverPart.fill(20, 10, 150, 198, "#FF0C0F17"));
        parts.add(CoverPart.words(PartKind.SMALL_BOLD, 27, 14, 60, 6, 1, WHITE));
        parts.add(CoverPart.words(PartKind.SMALL_BOLD, 137, 14, 12, 7, 1, red));
        parts.add(CoverPart.frame(150, 14, 13, 7, grey));
        parts.add(CoverPart.fill(151, 15, 1, 5, red));
        parts.add(CoverPart.fill(163, 16, 1, 3, grey));
        parts.add(CoverPart.fill(26, 26, 138, 62, post));
        parts.add(CoverPart.fill(30, 30, 8, 8, cyan));
        parts.add(CoverPart.fill(42, 31, 46, 2, grey));
        parts.add(CoverPart.fill(42, 35, 28, 2, line));
        parts.add(CoverPart.fill(30, 42, 130, 24, "#FF78B7F0"));
        parts.add(CoverPart.fill(30, 66, 130, 10, "#FF5A9A3E"));
        parts.add(CoverPart.fill(38, 46, 8, 8, "#FFFFF2A8"));
        final String[] creeper = {"ggGgGggg", "gGggggGg", "gkkggkkg", "GkkggkkG", "gggkkggg", "gGkkkkGg", "ggkkkkgg",
            "Ggkggkgg"};
        for (int row = 0; row < creeper.length; row++) {
            for (int col = 0; col < creeper[row].length(); col++) {
                parts.add(CoverPart.fill(83 + col * 4, 43 + row * 4, 4, 4, switch (creeper[row].charAt(col)) {
                    case 'k' -> "#FF10160F";
                    case 'G' -> "#FF4AA038";
                    default -> "#FF5FBF4A";
                }));
            }
        }
        // It is liked: a heart, row by row, and the two buttons beside it nobody presses.
        parts.add(CoverPart.fill(31, 80, 2, 1, red));
        parts.add(CoverPart.fill(35, 80, 2, 1, red));
        parts.add(CoverPart.fill(30, 81, 8, 2, red));
        parts.add(CoverPart.fill(31, 83, 6, 1, red));
        parts.add(CoverPart.fill(32, 84, 4, 1, red));
        parts.add(CoverPart.fill(33, 85, 2, 1, red));
        parts.add(CoverPart.fill(46, 80, 8, 5, line));
        parts.add(CoverPart.fill(60, 80, 8, 5, line));
        parts.add(CoverPart.fill(26, 152, 138, 56, post));
        for (int lens = 0; lens < 2; lens++) {
            final int x = 46 + lens * 54;
            parts.add(CoverPart.fill(x, 154, 44, 20, cyan));
            parts.add(CoverPart.fill(x + 2, 156, 40, 16, "#FF1D5A68"));
            parts.add(CoverPart.fill(x + 6, 159, 18, 2, cyan));
            parts.add(CoverPart.fill(x + 6, 163, 26, 2, "#FF4FB4C8"));
            parts.add(CoverPart.fill(x + 6, 167, 12, 2, "#FF4FB4C8"));
        }
        parts.add(CoverPart.fill(90, 158, 10, 3, cyan));
        parts.add(CoverPart.fill(38, 156, 8, 3, cyan));
        parts.add(CoverPart.fill(144, 156, 8, 3, cyan));
        parts.add(CoverPart.fill(18, 94, 154, 52, "#FF0A0B0F"));
        parts.add(CoverPart.fill(16, 92, 154, 52, "#FFF4F6FA"));
        parts.add(CoverPart.fill(16, 92, 4, 52, "#FF2F6BFF"));
        parts.add(CoverPart.words(PartKind.BOLD, 27, 97, 140, 1, 1.5F, "#FF141822"));
        parts.add(CoverPart.words(PartKind.BOLD, 27, 113, 140, 2, 1.5F, "#FF2F6BFF"));
        parts.add(CoverPart.words(PartKind.SMALL, 27, 131, 140, 3, 1, "#FF4A5264"));
        parts.add(CoverPart.words(PartKind.SMALL_BOLD, 32, 180, 130, 4, 1, WHITE));
        parts.add(CoverPart.words(PartKind.SMALL, 32, 188, 130, 5, 1, "#FFAAB3C8"));
        parts.add(CoverPart.words(PartKind.SMALL_BOLD, 32, 199, 130, 8, 1, grey));
        guide.style("doomscrolling_for_beginners", style("jsc:guide/doomscrolling_for_beginners",
                thumbs(GuideStyle.Binding.GLUED, GuideStyle.Board.PLAIN, false), parts));
    }

    /*
     * The supercomputer centres' paperback: a navy board, the big machine's forty-eight nodes as a grid of lit squares
     * (one at work in amber, one down), a cyan rule, the title in white, what it covers, and a cyan band low across it
     * with the roast; under it the maker beside Slurry's mark.
     */
    private static void embarrassinglyParallel(final ModGuide guide) {
        final String navy = "#FF10233F";
        final String deep = "#FF08142A";
        final List<CoverPart> parts = board(navy, "#FF22406A", deep);
        for (int row = 0; row < 6; row++) {
            for (int col = 0; col < 8; col++) {
                final int x = 30 + col * 18;
                final int y = 18 + row * 11;
                final boolean working = row == 2 && col == 5;
                final boolean down = row == 4 && col == 1;
                final String lit = working ? "#FFF0B23A" : down ? "#FF2A3A52" : "#FF4AD06A";
                final String glow = working ? "#FF75633D" : down ? "#FF1C2D48" : "#FF2A7152";
                parts.add(CoverPart.fill(x, y, 14, 7, "#FF0A1A30"));
                parts.add(CoverPart.fill(x + 1, y + 1, 12, 5, glow));
                parts.add(CoverPart.fill(x + 2, y + 2, 3, 3, lit));
            }
        }
        parts.add(CoverPart.fill(30, 90, 140, 1, "#FF29859A"));
        parts.add(CoverPart.words(PartKind.BOLD, 30, 98, 150, 1, 1.5F, WHITE));
        parts.add(CoverPart.words(PartKind.BOLD, 30, 116, 150, 2, 2, WHITE));
        parts.add(CoverPart.words(PartKind.SMALL, 30, 140, 150, 3, 1, "#FFB9CDE4"));
        parts.add(CoverPart.words(PartKind.SMALL, 30, 148, 150, 4, 1, "#FFB9CDE4"));
        parts.add(CoverPart.fill(20, 162, 168, 26, "#FF39C6D6"));
        parts.add(CoverPart.fill(20, 162, 168, 2, "#FF8CE6EE"));
        parts.add(CoverPart.words(PartKind.SMALL_BOLD, 30, 168, 150, 5, 1, deep));
        parts.add(CoverPart.words(PartKind.SMALL_BOLD, 30, 176, 150, 6, 1, deep));
        parts.add(CoverPart.image(30, 194, 12, "jsc:gui/program/slurry/gnome"));
        parts.add(CoverPart.words(PartKind.SMALL_BOLD, 46, 197, 130, 7, 1, WHITE));
        guide.style("embarrassingly_parallel", style("jsc:guide/embarrassingly_parallel",
                thumbs(GuideStyle.Binding.GLUED, GuideStyle.Board.PLAIN, false), parts));
    }

    /*
     * A network maker's ring binder of the nineties in its red vinyl: the grain, the darker spine and its three rivets,
     * and the label pasted on the cover with the maker across its head, the title, two networks joined by a line with
     * the gateway between them, and what it covers; under the label, what the binder teaches and the maker's name.
     */
    private static void borderLinkGuide(final ModGuide guide) {
        final String red = "#FF6E0D11";
        final String dim = "#FF6D6767";
        final List<CoverPart> parts = board("#FFA8161C", "#FFC8343A", red);
        for (int x = 2; x < BOARD_WIDTH; x += 3) {
            parts.add(CoverPart.fill(x, 1, 1, BOARD_HEIGHT - 2, "#FF9E151A"));
        }
        parts.add(CoverPart.fill(0, 0, 14, BOARD_HEIGHT, red));
        parts.add(CoverPart.fill(13, 0, 1, BOARD_HEIGHT, "#FF4D090C"));
        for (final int rivet : new int[] {26, BOARD_HEIGHT / 2, BOARD_HEIGHT - 30}) {
            bevel(parts, 4, rivet, 6, 6, "#FFD8D8D8", WHITE, "#FF8A8A8A");
        }
        bevel(parts, 26, 28, 142, 118, "#FFFBFBF8", WHITE, "#FFCFCAC4");
        parts.add(CoverPart.fill(26, 28, 142, 12, red));
        parts.add(CoverPart.words(PartKind.CENTRED, 26, 31, 142, 1, 0.75F, WHITE));
        parts.add(CoverPart.words(PartKind.BOLD, 36, 47, 130, 2, 1.75F, "#FF1C1C1C"));
        parts.add(CoverPart.words(PartKind.BOLD, 36, 66, 130, 3, 1, "#FF1C1C1C"));
        parts.add(CoverPart.fill(36, 78, 122, 1, "#FFD6C6C6"));
        parts.add(CoverPart.image(40, 88, 100, 22, "jsc:gui/guide/federation_mark"));
        parts.add(CoverPart.words(PartKind.SMALL, 36, 116, 130, 4, 1, dim));
        parts.add(CoverPart.words(PartKind.SMALL, 36, 124, 130, 5, 1, dim));
        parts.add(CoverPart.words(PartKind.SMALL, 36, 134, 130, 6, 1, dim));
        parts.add(CoverPart.words(PartKind.SMALL, 28, 168, 150, 7, 1, WHITE));
        parts.add(CoverPart.words(PartKind.SMALL, 28, 176, 150, 8, 1, WHITE));
        parts.add(CoverPart.image(28, 194, 12, "jsc:gui/program/borderlink/frames_xp"));
        parts.add(CoverPart.words(PartKind.SMALL_BOLD, 44, 197, 136, 9, 1, WHITE));
        guide.style("borderlink_guide", style("jsc:guide/borderlink_guide", thumbs(GuideStyle.Binding.RINGS,
                GuideStyle.Board.PLAIN, false), parts));
    }

    /*
     * The setup booklet that came with the hardware: a teal top with fine lines across it, the access point on its
     * plate with its three waves and the title in white over it, and on the white below what it covers, the four
     * standards each with its era, and the maker beside a Wi-Fi card.
     */
    private static void wirelessHandbook(final ModGuide guide) {
        final String teal = "#FF0E6F7A";
        final String deep = "#FF08484F";
        final String ink = "#FF1A2326";
        final List<CoverPart> parts = board("#FFFBFCFC", WHITE, "#FFC9D3D5");
        parts.add(CoverPart.fill(0, 0, BOARD_WIDTH, 128, teal));
        parts.add(CoverPart.fill(0, 127, BOARD_WIDTH, 1, deep));
        for (int y = 4; y < 124; y += 4) {
            parts.add(CoverPart.fill(0, y, BOARD_WIDTH, 1, "#FF18757F"));
        }
        parts.add(CoverPart.image(45, 14, 101, 56, "jsc:gui/guide/wireless_mark"));
        parts.add(CoverPart.words(PartKind.CENTRED, 0, 78, BOARD_WIDTH, 1, 1.5F, WHITE));
        parts.add(CoverPart.words(PartKind.CENTRED, 0, 96, BOARD_WIDTH, 2, 2, WHITE));
        parts.add(CoverPart.words(PartKind.SMALL, 18, 136, 144, 3, 1, ink));
        parts.add(CoverPart.words(PartKind.SMALL, 18, 144, 144, 4, 1, ink));
        parts.add(CoverPart.fill(18, 155, 144, 1, "#FFB5D0D4"));
        // The four standards, two to a row, each on its tile with a teal edge: its name, and its era under it.
        for (int standard = 0; standard < 4; standard++) {
            final int x = 18 + standard % 2 * 74;
            final int y = 159 + standard / 2 * 18;
            parts.add(CoverPart.fill(x, y, 70, 16, "#FFDDEBEC"));
            parts.add(CoverPart.fill(x, y, 2, 16, teal));
            parts.add(CoverPart.words(PartKind.SMALL_BOLD, x + 5, y + 1, 64, 5 + 2 * standard, 1, deep));
            parts.add(CoverPart.words(PartKind.SMALL, x + 5, y + 8, 64, 6 + 2 * standard, 1, "#FF62737A"));
        }
        parts.add(CoverPart.image(18, 199, 12, "jsc:item/wifi_card_standard"));
        parts.add(CoverPart.words(PartKind.SMALL_BOLD, 34, 202, 140, 13, 1, ink));
        guide.style("wireless_handbook", style("jsc:guide/wireless_handbook", thumbs(GuideStyle.Binding.GLUED,
                GuideStyle.Board.PLAIN, false), parts));
    }

    /*
     * A paperback as yellow as the release's CD: the black spine wrapped round and a black band over the top with the
     * release, the game's own pufferfish on a black badge, the title in black, what it covers under a black rule, and
     * the project at the foot.
     */
    private static void secureByDefault(final ModGuide guide) {
        final String black = "#FF1B1A17";
        final List<CoverPart> parts = board("#FFF2C21B", "#FFF8D95C", "#FFB8900E");
        parts.add(CoverPart.fill(0, 0, 11, BOARD_HEIGHT, black));
        parts.add(CoverPart.fill(10, 0, 1, BOARD_HEIGHT, "#FF3A372F"));
        parts.add(CoverPart.fill(11, 0, 169, 30, black));
        parts.add(CoverPart.fill(11, 30, 169, 1, "#FFB8900E"));
        parts.add(CoverPart.words(PartKind.CENTRED, 11, 11, 169, 1, 1, "#FFF2C21B"));
        parts.add(CoverPart.image(59, 40, 73, "jsc:gui/guide/openbsd_badge"));
        parts.add(CoverPart.image(71, 52, 48, "minecraft:item/pufferfish"));
        parts.add(CoverPart.words(PartKind.CENTRED, 11, 124, 169, 2, 2, black));
        parts.add(CoverPart.words(PartKind.CENTRED, 11, 144, 169, 3, 2, black));
        parts.add(CoverPart.fill(45, 166, 100, 1, black));
        parts.add(CoverPart.words(PartKind.CENTRED_SMALL, 11, 172, 169, 4, 1, "#FF3B3729"));
        parts.add(CoverPart.words(PartKind.CENTRED_SMALL, 11, 180, 169, 5, 1, "#FF3B3729"));
        parts.add(CoverPart.words(PartKind.CENTRED_SMALL, 11, 202, 169, 6, 1, black));
        guide.style("secure_by_default", style("jsc:guide/secure_by_default", thumbs(GuideStyle.Binding.GLUED,
                GuideStyle.Board.PLAIN, false), parts));
    }

    /*
     * A pocket field guide: an olive drab cover, a safety-orange band across its top with the series' line, the pickaxe
     * crossed over a chip, the title in white, what it takes the player to under an orange rule, and the press.
     */
    private static void programmersSurvivalGuide(final ModGuide guide) {
        final String orange = "#FFE2731F";
        final List<CoverPart> parts = board("#FF4F5B33", "#FF6B7A46", "#FF2F3720");
        // The rubberised field cover's faint grain.
        parts.add(CoverPart.image(0, 0, BOARD_WIDTH, BOARD_HEIGHT, "jsc:gui/guide/survival_grain"));
        parts.add(CoverPart.fill(0, 18, BOARD_WIDTH, 16, orange));
        parts.add(CoverPart.fill(0, 18, BOARD_WIDTH, 1, "#FFF39A4C"));
        parts.add(CoverPart.fill(0, 33, BOARD_WIDTH, 1, "#FF9E5016"));
        parts.add(CoverPart.words(PartKind.CENTRED_SMALL, 10, 23, 160, 1, 1, WHITE));
        parts.add(CoverPart.image(50, 44, 80, "jsc:gui/guide/survival_emblem"));
        parts.add(CoverPart.words(PartKind.CENTRED, 10, 132, 160, 2, 1.5F, WHITE));
        parts.add(CoverPart.words(PartKind.CENTRED, 10, 150, 160, 3, 1.5F, WHITE));
        parts.add(CoverPart.fill(40, 170, 100, 1, orange));
        parts.add(CoverPart.words(PartKind.CENTRED_SMALL, 10, 176, 160, 4, 1, "#FFDFE3CF"));
        parts.add(CoverPart.words(PartKind.CENTRED_SMALL, 10, 184, 160, 5, 1, "#FFDFE3CF"));
        parts.add(CoverPart.words(PartKind.CENTRED_SMALL, 10, 202, 160, 6, 1, "#FFF39A4C"));
        guide.style("programmers_survival_guide", style("jsc:guide/programmers_survival_guide",
                thumbs(GuideStyle.Binding.GLUED, GuideStyle.Board.PLAIN, false), parts));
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

    /*
     * The survival guide's item, in a game without J's Industrial only. It is shown among the programs beside the other
     * books, but named in none of their tags: a tag naming an item that is not there would not load at all.
     */
    private static Optional<ItemEntry<ManualItem>> survivalGuide() {
        if (ModList.get().isLoaded(INDUSTRIAL)) {
            return Optional.empty();
        }
        final ItemEntry<ManualItem> book = ComputingContent.CONTENT.item("programmers_survival_guide",
                properties -> ManualItem.of(properties, ComputersGuide.PROGRAMMERS_SURVIVAL_GUIDE))
                .named("Programmer's Survival Guide").register();
        ComputingContent.shelf(ComputingContent.Shelf.PROGRAMS, null).alsoShowing(output -> output.accept(book.get()));
        return Optional.of(book);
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
