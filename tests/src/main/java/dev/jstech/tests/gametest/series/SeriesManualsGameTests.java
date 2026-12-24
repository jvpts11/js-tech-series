/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.series;

import com.google.gson.JsonElement;
import com.mojang.authlib.GameProfile;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import dev.jstech.computers.guide.ComputersBooks;
import dev.jstech.computers.guide.ComputersGuide;
import dev.jstech.computers.registry.ComputingContent;
import dev.jstech.core.client.guide.GuideLibrary;
import dev.jstech.core.content.ItemEntry;
import dev.jstech.core.content.ModContent;
import dev.jstech.core.guide.CoreGuide;
import dev.jstech.core.guide.GuideBlock;
import dev.jstech.core.guide.GuideBook;
import dev.jstech.core.guide.GuideChapter;
import dev.jstech.core.guide.GuideCodecs;
import dev.jstech.core.guide.GuideContents;
import dev.jstech.core.guide.GuideEntry;
import dev.jstech.core.guide.GuideFacts;
import dev.jstech.core.guide.GuideGifts;
import dev.jstech.core.guide.GuideIds;
import dev.jstech.core.guide.GuideLayout;
import dev.jstech.core.guide.GuideLinks;
import dev.jstech.core.guide.GuideManual;
import dev.jstech.core.guide.GuidePiece;
import dev.jstech.core.guide.GuideProse;
import dev.jstech.core.guide.GuideSection;
import dev.jstech.core.guide.GuideStyle;
import dev.jstech.core.guide.GuideTexts;
import dev.jstech.core.guide.IGuideText;
import dev.jstech.core.guide.ManualItem;
import dev.jstech.core.guide.ModGuide;
import dev.jstech.core.guide.TextSize;
import dev.jstech.core.guide.markdown.CodecJsonBlocks;
import dev.jstech.core.guide.markdown.ManualFile;
import dev.jstech.core.guide.markdown.MarkdownManuals;
import dev.jstech.core.guide.markdown.ModManualFiles;
import dev.jstech.core.machine.ProcessingRecipe;
import dev.jstech.core.multiblock.Projectables;
import dev.jstech.core.registry.CoreItems;
import dev.jstech.core.text.TextFormat;
import dev.jstech.core.text.TextKey;
import dev.jstech.industrial.IndustrialModule;
import dev.jstech.industrial.JsIndustrial;
import dev.jstech.space.JsSpace;
import dev.jstech.space.SpaceContent;
import dev.jstech.space.guide.MissionHandbook;
import dev.jstech.tests.JsTests;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.UUID;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.locale.Language;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The series' own manuals as their mods declare them: the Technical Reference handed to a player once, as they first
 * join a world; every item of the series the page of some entry; every entry following the form of its chapter, the
 * five parts in their order or running text; every link in a sentence leading to a page that exists; and every entry,
 * the drawings' views and plans included, read back from its file the same.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class SeriesManualsGameTests {

    private static final String ARENA = "empty";
    /** Fewer entries than this, and a chapter of the series was lost on its way to the manuals. */
    private static final int FEWEST_ENTRIES = 50;
    /** The mods of the series whose every item a manual explains. */
    private static final List<String> SERIES = List.of("jscore", "jsc", "jsindustrial", "jsspace");
    /* The namespace the series' own chapter is written under, which the Core ships. */
    private static final String SERIES_OWN = "jstech";
    /* The folder the Core writes the Technical Reference's chapters in. */
    private static final String FOLDER = "technical_reference";
    /** The Computers' manuals, a folder of Markdown each. */
    private static final List<String> COMPUTERS_FOLDERS = List.of("jsc/guide_to_operations", "jsc/book_of_sigma",
            "jsc/frames_resource_kit", "jsc/linux_desk_reference", "jsc/linux_by_hand", "jsc/daemon_handbook",
            "jsc/secure_by_default", "jsc/wireless_handbook", "jsc/borderlink_guide", "jsc/learning_iql",
            "jsc/tech_larper_manual", "jsc/programmers_survival_guide", "jsc/embarrassingly_parallel",
            "jsc/teach_your_graphics_card", "jsc/paying_more_for_less", "jsc/doomscrolling_for_beginners",
            "jsc/spooky_action_at_a_premium", "jsc/it_works_on_my_machine", "jsc/ship_it_on_friday");
    private static final List<String> SPINE = List.of(GuideTexts.WHAT_IT_IS.key(), GuideTexts.WHAT_IT_IS_FOR.key(),
            GuideTexts.HOW_TO_GET_IT.key(), GuideTexts.HOW_TO_USE_IT.key(), GuideTexts.WHAT_CAN_GO_WRONG.key());
    /** The chapters written as a guide in running text rather than in the five parts. */
    private static final Set<String> PROSE = Set.of("jsc");
    /** How many faults a failure names. */
    private static final int FAULTS_NAMED = 12;
    /**
     * A page left this much of its room empty, in percent, before what moved on is a page wasted. Up to here a step, an
     * answer or a long sentence that does not fit stays in one piece after the table instead.
     */
    private static final int WASTED = 55;
    /**
     * The books whose running text is held to the series' rules: each joins as its entries are written to them, the
     * Guide to Operations once it is written anew.
     */
    private static final List<String> PROSE_RULED = List.of(ComputersGuide.GUIDE_TO_OPERATIONS,
            ComputersGuide.FRAMES_RESOURCE_KIT, ComputersGuide.LINUX_DESK_REFERENCE, ComputersGuide.LINUX_BY_HAND,
            ComputersGuide.DAEMON_HANDBOOK, ComputersGuide.SECURE_BY_DEFAULT, ComputersGuide.WIRELESS_HANDBOOK,
            ComputersGuide.BORDERLINK_GUIDE, ComputersGuide.LEARNING_IQL,
            ComputersGuide.BOOK_OF_SIGMA, ComputersGuide.TECH_LARPER_MANUAL, ComputersGuide.PROGRAMMERS_SURVIVAL_GUIDE,
            ComputersGuide.EMBARRASSINGLY_PARALLEL, ComputersGuide.TEACH_YOUR_GRAPHICS_CARD,
            ComputersGuide.PAYING_MORE_FOR_LESS, ComputersGuide.DOOMSCROLLING_FOR_BEGINNERS);
    /** An item drawn at its own size, before the scale it is drawn at. */
    private static final int ITEM = 16;
    /** The width of a cell of the code font, and the scales small, big and huge text are drawn at. */
    private static final int CODE_CELL = 5;
    private static final double SMALL_SCALE = 0.75;
    private static final double BIG_SCALE = 2.0;
    private static final double HUGE_SCALE = 4.0;

    private SeriesManualsGameTests() {
    }

    @GameTest(template = ARENA)
    public static void technicalReference_isHandedToAPlayerOnceAsTheyFirstJoin(final GameTestHelper helper) {
        final UUID id = UUID.randomUUID();
        final FakePlayer player = FakePlayerFactory.get(helper.getLevel(), new GameProfile(id, "manual-reader"));
        player.getInventory().clearContent();
        helper.assertFalse(GuideGifts.wasGiven(player, CoreGuide.TECHNICAL_REFERENCE),
                "a player new to the world has not been given the manual");
        GuideGifts.welcome(player);
        helper.assertTrue(count(player) == 1, "the first join hands them the Technical Reference");
        helper.assertTrue(player.getInventory().getItem(0).isEmpty(), "and leaves their hotbar as it was");
        helper.assertTrue(GuideGifts.wasGiven(player, CoreGuide.TECHNICAL_REFERENCE), "the world keeps that it did");
        player.getInventory().clearContent();
        GuideGifts.welcome(player);
        helper.assertTrue(count(player) == 0, "a player who put theirs away is not handed another");
        helper.succeed();
    }

    /*
     * Each book of the systems and the languages is an item that opens it, bound as a book rather than a binder (the
     * BorderLink Administrator's Guide alone on rings, as a network maker's binder was), its chapters marked on its
     * pages and its cover drawn from its parts: every line the cover prints is one of the manual's cover lines, and
     * every picture on it a texture the mod ships.
     */
    @GameTest(template = ARENA)
    public static void computersBooks_areBoundEachItsOwnWayWithItsCoverAndItsItem(final GameTestHelper helper) {
        final GuideLibrary library = library();
        final List<ItemEntry<ManualItem>> books = List.of(ComputersBooks.FRAMES_RESOURCE_KIT,
                ComputersBooks.LINUX_DESK_REFERENCE, ComputersBooks.LINUX_BY_HAND, ComputersBooks.DAEMON_HANDBOOK,
                ComputersBooks.SECURE_BY_DEFAULT, ComputersBooks.WIRELESS_HANDBOOK, ComputersBooks.BORDERLINK_GUIDE,
                ComputersBooks.LEARNING_IQL, ComputersBooks.BOOK_OF_SIGMA, ComputersBooks.TECH_LARPER_MANUAL,
                ComputersBooks.EMBARRASSINGLY_PARALLEL, ComputersBooks.TEACH_YOUR_GRAPHICS_CARD,
                ComputersBooks.PAYING_MORE_FOR_LESS, ComputersBooks.DOOMSCROLLING_FOR_BEGINNERS);
        final Set<String> looks = new HashSet<>();
        for (final ItemEntry<ManualItem> book : books) {
            final String id = book.get().manual();
            final GuideManual manual = library.manual(id).orElse(null);
            helper.assertTrue(manual != null, book.getId() + " opens a manual there is: " + id);
            final GuideStyle style = library.style(manual.style()).orElse(null);
            helper.assertTrue(style != null && style.cover().kind() == GuideStyle.CoverKind.BOOK
                    && !style.cover().parts().isEmpty(), id + " has a book's cover, drawn from its parts");
            final boolean binder = book == ComputersBooks.BORDERLINK_GUIDE;
            helper.assertTrue(style.rings() == binder && style.make().marks() != GuideStyle.Marks.TABS,
                    id + (binder ? " is a ring binder" : " is bound as a book") + ", its chapters marked on its pages");
            helper.assertTrue(!manual.chapters().isEmpty() && manual.chapters().stream()
                    .allMatch(chapter -> library.chapter(chapter).isPresent()), id + " names its declared chapters");
            for (final GuideStyle.CoverPart part : style.cover().parts()) {
                helper.assertTrue(part.words() <= manual.coverKeys().size(),
                        id + "'s cover prints line " + part.words() + " of " + manual.coverKeys().size());
                if (!part.image().isEmpty()) {
                    helper.assertTrue(ships(ResourceLocation.parse(part.image())),
                            id + "'s cover shows " + part.image() + ", a texture the mod does not ship");
                }
            }
            looks.add(manual.style());
        }
        helper.assertTrue(looks.size() == books.size(), "each book is dressed its own way: " + looks);
        helper.succeed();
    }

    /*
     * The Programmer's Survival Guide is bound as a book, its cover drawn from its parts, every line one of its cover
     * lines and every picture a texture the mod ships; and beside J's Industrial, as this game runs, it is not in the
     * game: no item, no gift on a first join, and no place among the books of a computer's help.
     */
    @GameTest(template = ARENA)
    public static void survivalGuide_isBoundAsABookAndLeftOutBesideIndustrial(final GameTestHelper helper) {
        final GuideLibrary library = library();
        final String id = ComputersGuide.PROGRAMMERS_SURVIVAL_GUIDE;
        final GuideManual manual = library.manual(id).orElse(null);
        helper.assertTrue(manual != null, "the survival guide is written");
        final GuideStyle style = library.style(manual.style()).orElse(null);
        helper.assertTrue(style != null && style.cover().kind() == GuideStyle.CoverKind.BOOK
                && !style.rings(), "the survival guide is bound as a book");
        helper.assertTrue(manual.chapters().stream().allMatch(chapter -> library.chapter(chapter).isPresent()),
                "the survival guide names its declared chapters");
        for (final GuideStyle.CoverPart part : style.cover().parts()) {
            helper.assertTrue(part.words() <= manual.coverKeys().size(),
                    "the cover prints line " + part.words() + " of " + manual.coverKeys().size());
            if (!part.image().isEmpty()) {
                helper.assertTrue(ships(ResourceLocation.parse(part.image())),
                        "the cover shows " + part.image() + ", a texture the mod does not ship");
            }
        }
        helper.assertTrue(ModList.get().isLoaded(JsIndustrial.MODID), "this game runs beside J's Industrial");
        helper.assertTrue(ComputersBooks.PROGRAMMERS_SURVIVAL_GUIDE.isEmpty() && !BuiltInRegistries.ITEM.containsKey(
                ResourceLocation.parse(id)), "beside J's Industrial the survival guide is no item");
        helper.assertFalse(ComputersBooks.inThisGame(id), "nor a book of a computer's help");
        helper.assertTrue(ComputersBooks.inThisGame(ComputersGuide.TECH_LARPER_MANUAL), "while the other books are");
        final FakePlayer player = FakePlayerFactory.get(helper.getLevel(),
                new GameProfile(UUID.randomUUID(), "survivor"));
        player.getInventory().clearContent();
        GuideGifts.welcome(player);
        helper.assertFalse(GuideGifts.wasGiven(player, id), "nor handed to a player on their first join");
        helper.succeed();
    }

    /*
     * J's Space's Mission Handbook is an item that opens it, a ring binder dressed as a crew's flight documents: its
     * pages numbered by section, a tab for each section lettered with its code in its colour, its cover drawn from its
     * parts, every line one of the handbook's cover lines and its emblem a texture the mod ships, and the handbook's
     * own page in it.
     */
    @GameTest(template = ARENA)
    public static void missionHandbook_isATabbedFlightDocumentWithItsCoverAndItsItem(final GameTestHelper helper) {
        final GuideLibrary library = library();
        helper.assertTrue(MissionHandbook.ITEM.get().manual().equals(MissionHandbook.MANUAL),
                "the handbook's item opens the handbook");
        final GuideManual manual = library.manual(MissionHandbook.MANUAL).orElse(null);
        helper.assertTrue(manual != null && manual.style().equals(MissionHandbook.STYLE),
                "the handbook is written, in its own style: " + manual);
        final GuideStyle style = library.style(manual.style()).orElse(null);
        helper.assertTrue(style != null && style.rings() && style.make().marks() == GuideStyle.Marks.SECTION_TABS
                && style.folios() == GuideStyle.Folios.SECTION_PAGE,
                "it is a ring binder tabbed by section, its pages numbered by section");
        helper.assertTrue(style.cover().kind() == GuideStyle.CoverKind.BOOK && !style.cover().parts().isEmpty(),
                "its cover is drawn from its parts");
        for (final GuideStyle.CoverPart part : style.cover().parts()) {
            helper.assertTrue(part.words() <= manual.coverKeys().size(),
                    "the cover prints line " + part.words() + " of " + manual.coverKeys().size());
            if (!part.image().isEmpty()) {
                helper.assertTrue(ships(ResourceLocation.parse(part.image())),
                        "the cover shows " + part.image() + ", a texture the mod does not ship");
            }
        }
        final GuideContents contents = library.contentsOf(manual);
        helper.assertTrue(contents.chapters().size() == 1
                && contents.chapters().get(0).chapter().id().equals(JsSpace.MODID),
                "it holds J's Space's chapter alone: " + contents.chapters());
        boolean ownPage = false;
        for (final GuideContents.Section section : contents.chapters().get(0).sections()) {
            helper.assertTrue(!section.section().code().isEmpty() && !section.section().tab().isEmpty(),
                    section.section().id() + " is lettered with its code, in its colour");
            for (final GuideEntry entry : section.entries()) {
                ownPage |= entry.items().contains(MissionHandbook.ITEM.getId().toString());
            }
        }
        helper.assertTrue(ownPage, "the handbook has a page of its own in it");
        helper.succeed();
    }

    /*
     * Every manual written in Markdown reads with nothing wrong in it, in English and in every language it is
     * translated into, and a language a folder is translated into has every one of its English files.
     */
    @GameTest(template = ARENA)
    public static void markdownManuals_readInEveryLanguageWithNothingWrong(final GameTestHelper helper) {
        final List<ManualFile> files = ModManualFiles.all();
        final Map<String, Map<String, Set<String>>> byFolder = new TreeMap<>();
        for (final ManualFile file : files) {
            byFolder.computeIfAbsent(file.namespace() + "/" + file.folder(), key -> new TreeMap<>())
                    .computeIfAbsent(file.language(), key -> new TreeSet<>()).add(file.path());
        }
        helper.assertTrue(byFolder.containsKey("jscore/" + FOLDER) && byFolder.containsKey("jstech/" + FOLDER)
                        && byFolder.keySet().containsAll(COMPUTERS_FOLDERS),
                "the Core's manual, the series' chapter and the Computers' books are written in Markdown: "
                        + byFolder.keySet());
        final List<String> wrong = new ArrayList<>();
        final Set<String> languages = new TreeSet<>();
        for (final Map.Entry<String, Map<String, Set<String>>> folder : byFolder.entrySet()) {
            final Set<String> english = folder.getValue().getOrDefault(ManualFile.ENGLISH, Set.of());
            for (final Map.Entry<String, Set<String>> language : folder.getValue().entrySet()) {
                languages.add(language.getKey());
                if (!language.getValue().equals(english)) {
                    final Set<String> missing = new TreeSet<>(english);
                    missing.removeAll(language.getValue());
                    final Set<String> extra = new TreeSet<>(language.getValue());
                    extra.removeAll(english);
                    wrong.add(folder.getKey() + " in " + language.getKey() + " lacks " + missing + " and has more "
                            + extra);
                }
            }
        }
        // A language's books are read all at once, every folder of them, so each is read once and not per folder.
        for (final String language : languages) {
            wrong.addAll(MarkdownManuals.gather(files, language, CodecJsonBlocks.INSTANCE).problems());
        }
        helper.assertTrue(wrong.isEmpty(), wrong.size() + " faults: "
                + String.join("; ", wrong.subList(0, Math.min(FAULTS_NAMED, wrong.size()))));
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void seriesManuals_explainEveryItemOfTheSeries(final GameTestHelper helper) {
        final Set<String> covered = new HashSet<>();
        for (final GuideEntry entry : seriesEntries()) {
            covered.addAll(entry.items());
        }
        final List<String> missing = new ArrayList<>();
        for (final ResourceLocation item : BuiltInRegistries.ITEM.keySet()) {
            if (SERIES.contains(item.getNamespace()) && !covered.contains(item.toString())) {
                missing.add(item.toString());
            }
        }
        helper.assertTrue(missing.isEmpty(), "every item of the series is the page of an entry; none for " + missing);
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void seriesEntries_followTheFormOfTheirChapter(final GameTestHelper helper) {
        final List<String> wrong = new ArrayList<>();
        for (final GuideEntry entry : seriesEntries()) {
            // J's Computers' chapter is a guide in running text; the others' entries follow the five parts.
            final boolean prose = PROSE.contains(GuideIds.namespace(entry.id()));
            final List<String> spine = entry.blocks().stream().filter(part -> part instanceof GuideBlock.Heading)
                    .map(part -> partOf(((GuideBlock.Heading) part).key())).filter(SPINE::contains).toList();
            final boolean written = entry.blocks().stream().anyMatch(part -> part instanceof GuideBlock.Paragraph);
            if (prose ? !spine.isEmpty() || !written : !spine.equals(SPINE)) {
                wrong.add(entry.id() + " " + spine);
            }
        }
        helper.assertTrue(wrong.isEmpty(), "every entry of a chapter in the five parts says what it is, what for, how"
                + " to get it, how to use it and what can go wrong, in that order, and every entry of a chapter in"
                + " running text has its paragraphs and none of those headings; not " + wrong);
        helper.succeed();
    }

    /*
     * Every link of every book leads to a page some book holds, from one book into another too: the links in its
     * sentences, and the entries its "See" lines name. The chapters of every mod count, so a link into another mod's
     * book is followed there.
     */
    @GameTest(template = ARENA)
    public static void seriesLinks_leadToPagesThatExist(final GameTestHelper helper) {
        final Set<String> pages = new HashSet<>();
        for (final ModGuide guide : allGuides()) {
            pages.add(guide.namespace());
            guide.declaredOtherChapters().forEach(chapter -> pages.add(chapter.id()));
            guide.declaredSections().forEach(section -> pages.add(section.id()));
            guide.declaredEntries().forEach(entry -> pages.add(entry.id()));
        }
        final MarkdownManuals.Gathered markdown = markdown();
        pages.addAll(markdown.chapters().keySet());
        pages.addAll(markdown.sections().keySet());
        pages.addAll(markdown.entries().keySet());
        final List<String> broken = new ArrayList<>();
        int links = 0;
        for (final GuideEntry entry : markdown.entries().values()) {
            final List<String> targets = new ArrayList<>();
            for (final String sentence : sentencesOf(entry)) {
                targets.addAll(GuideLinks.targets(sentence));
            }
            entry.blocks().stream().filter(block -> block instanceof GuideBlock.SeeAlso)
                    .forEach(block -> targets.addAll(((GuideBlock.SeeAlso) block).entries()));
            for (final String target : targets) {
                links++;
                if (!pages.contains(target)) {
                    broken.add(entry.id() + " -> " + target);
                }
            }
        }
        for (final ModGuide guide : allGuides()) {
            for (final Map.Entry<String, String> sentence : guide.translations().entrySet()) {
                for (final String target : GuideLinks.targets(sentence.getValue())) {
                    links++;
                    if (!pages.contains(target)) {
                        broken.add(sentence.getKey() + " -> " + target);
                    }
                }
            }
            for (final GuideEntry entry : guide.declaredEntries()) {
                for (final GuideBlock block : entry.blocks()) {
                    if (block instanceof GuideBlock.SeeAlso see) {
                        for (final String target : see.entries()) {
                            links++;
                            if (!pages.contains(target)) {
                                broken.add(entry.id() + " sees " + target);
                            }
                        }
                    }
                }
            }
        }
        helper.assertTrue(links > 0, "the series' sentences lead to other pages");
        helper.assertTrue(broken.isEmpty(), "every link leads to a page some book holds; not " + broken);
        helper.succeed();
    }

    /*
     * Every multiblock a page builds and every recipe it shows is one the game has: the multiblock's id names a shape
     * the Structure Projector lays, and the recipes' type holds a recipe, one making the item the page names when it
     * names one. A wrong id would draw an empty frame where the reader was told to look.
     */
    @GameTest(template = ARENA)
    public static void seriesPictures_buildMultiblocksAndShowRecipesTheGameHas(final GameTestHelper helper) {
        final List<String> wrong = new ArrayList<>();
        int shown = 0;
        for (final GuideEntry entry : seriesEntries()) {
            final List<GuideBlock> blocks = new ArrayList<>(entry.blocks());
            entry.blocks().stream().filter(block -> block instanceof GuideBlock.Modes)
                    .forEach(block -> blocks.addAll(((GuideBlock.Modes) block).ways()));
            for (final GuideBlock block : blocks) {
                if (block instanceof GuideBlock.Multiblock multiblock) {
                    shown++;
                    final ResourceLocation id = ResourceLocation.tryParse(multiblock.multiblock());
                    if (id == null || Projectables.preview(id, 0).isEmpty()) {
                        wrong.add(entry.id() + " builds " + multiblock.multiblock());
                    }
                } else if (block instanceof GuideBlock.Recipes recipes) {
                    shown++;
                    if (!holdsRecipe(helper.getLevel(), recipes.type(), recipes.output())) {
                        wrong.add(entry.id() + " shows " + recipes.type() + " making " + recipes.output());
                    }
                }
            }
        }
        helper.assertTrue(shown > 0, "the series' pages build multiblocks and show recipes");
        helper.assertTrue(wrong.isEmpty(), "each is one the game has; not " + wrong);
        helper.succeed();
    }

    /*
     * Every book of every mod, laid out as a player's game lays it (its words measured as the game's font measures
     * them, near enough): no table cuts a word, nothing is drawn under a page's foot, and no page is left empty between
     * two that are not.
     */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void everyBook_laysOutWithNoWordCutNothingUnderItsFootAndNoEmptyPage(final GameTestHelper helper) {
        final GuideLibrary library = library();
        final IGuideText text = new MeasuredText();
        final List<String> wrong = new ArrayList<>();
        int books = 0;
        for (final GuideManual manual : library.manuals()) {
            final GuideStyle style = library.style(manual.style()).orElse(null);
            if (style == null) {
                wrong.add(manual.id() + " names no style the game has: " + manual.style());
                continue;
            }
            books++;
            final GuideBook book = GuideLayout.lay(manual, style, library.contentsOf(manual), text);
            if (!book.cut().isEmpty()) {
                wrong.add(manual.id() + " cuts " + book.cut());
            }
            for (int index = 0; index < book.pages().size(); index++) {
                final GuideBook.Page page = book.pages().get(index);
                if (page.pieces().isEmpty() && index + 1 < book.pages().size()) {
                    wrong.add(manual.id() + " leaves page " + page.folio() + " empty");
                }
                for (final GuidePiece piece : page.pieces()) {
                    final int column = piece.x() >= GuideLayout.columnX(style, 1) && style.pages().columns() > 1
                            ? 1 : 0;
                    if (bottomOf(piece, style) > GuideLayout.bottom(style, column)) {
                        wrong.add(manual.id() + " draws under the foot of page " + page.folio() + ": " + piece);
                    }
                }
            }
        }
        helper.assertTrue(books > 1, "the books are laid out: " + books);
        helper.assertTrue(wrong.isEmpty(), wrong.size() + " faults: "
                + String.join("; ", wrong.subList(0, Math.min(FAULTS_NAMED, wrong.size()))));
        helper.succeed();
    }

    /*
     * Every book of every mod, laid out as a player's game lays it: no page is left mostly empty before a table or a
     * figure that moved on to the next page while the running text after it could have filled that room, as a printed
     * book floats its figures. What a sentence ending in a colon, or a heading, introduces goes on with
     * it, and a set of drawings keeps each view on its sheet.
     */
    @GameTest(template = ARENA, timeoutTicks = 600)
    public static void everyBook_fillsTheRoomAMovedTableLeavesWithTheTextAfterIt(final GameTestHelper helper) {
        final GuideLibrary library = library();
        final IGuideText text = new MeasuredText();
        final List<String> wrong = new ArrayList<>();
        for (final GuideManual manual : library.manuals()) {
            final GuideStyle style = library.style(manual.style()).orElse(null);
            if (style == null || style.folios() == GuideStyle.Folios.DRAWING) {
                continue;
            }
            final GuideBook book = GuideLayout.lay(manual, style, library.contentsOf(manual), text);
            final int columns = Math.max(1, style.pages().columns());
            final int tall = GuideLayout.bottom(style, 0) - GuideLayout.top(style);
            for (int index = 0; index + 1 < book.pages().size(); index++) {
                final List<GuidePiece> here = inReadingOrder(book.pages().get(index), style);
                final List<GuidePiece> next = inReadingOrder(book.pages().get(index + 1), style);
                if (here.isEmpty() || next.isEmpty() || !movesOnWhole(next.getFirst()) || goesOn(here, next)) {
                    continue;
                }
                final int empty = emptyAtFoot(here, style, tall);
                final GuidePiece.Text lastWords = here.reversed().stream()
                        .filter(piece -> piece instanceof GuidePiece.Text words && words.size() == TextSize.BODY)
                        .map(piece -> (GuidePiece.Text) piece).findFirst().orElse(null);
                if (100 * empty >= WASTED * tall * columns && runningTextComesAfter(next)
                        && (lastWords == null || !lastWords.text().strip().endsWith(":"))) {
                    wrong.add(manual.id() + " leaves page " + book.pages().get(index).folio() + " "
                            + 100 * empty / (tall * columns) + "% empty before " + named(next.getFirst())
                            + ", after '" + (lastWords == null ? "" : lastWords.text()) + "', then '"
                            + next.stream().filter(piece -> piece instanceof GuidePiece.Text words
                                    && words.size() == TextSize.BODY).map(SeriesManualsGameTests::named).findFirst()
                                    .orElse("") + "', the page before ending in " + named(here.getLast()));
                }
            }
        }
        helper.assertTrue(wrong.isEmpty(), wrong.size() + " pages wasted: "
                + String.join("; ", wrong.subList(0, Math.min(FAULTS_NAMED, wrong.size()))));
        helper.succeed();
    }

    /*
     * In every book of the series, each table is brought in by words of its own: none comes straight after another,
     * with nothing between them to tell the reader what the second one holds.
     */
    @GameTest(template = ARENA)
    public static void everyTable_isBroughtInByTheWordsBeforeIt(final GameTestHelper helper) {
        final List<String> wrong = new ArrayList<>();
        for (final GuideEntry entry : seriesEntries()) {
            final List<GuideBlock> blocks = entry.blocks();
            for (int at = 1; at < blocks.size(); at++) {
                if (blocks.get(at) instanceof GuideBlock.Table table
                        && blocks.get(at - 1) instanceof GuideBlock.Table) {
                    wrong.add(entry.id() + " (" + table.captionKey() + ")");
                }
            }
        }
        helper.assertTrue(wrong.isEmpty(), wrong.size() + " tables follow another with no words between them: "
                + String.join("; ", wrong.subList(0, Math.min(FAULTS_NAMED, wrong.size()))));
        helper.succeed();
    }

    /*
     * The books written to the series' rules of running text: every entry speaks to its reader, every number says what
     * it measures, and a word used before the entry explaining it leads there from its first use. A book is held to
     * them once its entries are written to them.
     */
    @GameTest(template = ARENA)
    public static void seriesProse_speaksToTheReaderMeasuresItsNumbersAndExplainsFirst(final GameTestHelper helper) {
        final GuideLibrary library = library();
        final IGuideText text = new MeasuredText();
        final List<String> wrong = new ArrayList<>();
        for (final String id : PROSE_RULED) {
            final GuideManual manual = library.manual(id).orElse(null);
            if (manual == null) {
                wrong.add("no book " + id);
                continue;
            }
            final GuideContents contents = library.contentsOf(manual);
            for (final GuideContents.Chapter chapter : contents.chapters()) {
                for (final GuideContents.Section section : chapter.sections()) {
                    for (final GuideEntry entry : section.entries()) {
                        final String words = GuideProse.wordsOf(entry, text);
                        if (!words.isBlank() && !GuideProse.speaksToTheReader(words)) {
                            wrong.add(entry.id() + " never speaks to its reader");
                        }
                        final List<String> bare = GuideProse.bareNumbers(words);
                        if (!bare.isEmpty()) {
                            wrong.add(entry.id() + " says " + bare + " without what they measure");
                        }
                    }
                }
            }
            for (final GuideProse.Early early : GuideProse.usedBeforeExplained(contents, text)) {
                wrong.add(early.usedIn() + " uses " + early.term() + " before " + early.explainedIn()
                        + " explains it");
            }
        }
        if (!wrong.isEmpty()) {
            JsTests.LOGGER.info("Prose faults: {}", String.join(" | ", wrong));
        }
        helper.assertTrue(wrong.isEmpty(), wrong.size() + " faults: "
                + String.join("; ", wrong.subList(0, Math.min(FAULTS_NAMED, wrong.size()))));
        helper.succeed();
    }

    /*
     * Every entry, manual and style of the series reads back the same from the file the game keeps it in, whether it
     * is declared in Java or written in Markdown.
     */
    @GameTest(template = ARENA)
    public static void seriesDeclarations_readBackFromTheirFilesTheSame(final GameTestHelper helper) {
        int entries = 0;
        for (final ModGuide guide : guides()) {
            for (final GuideEntry entry : guide.declaredEntries()) {
                helper.assertTrue(roundTrips(GuideCodecs.ENTRY, entry), entry.id() + " reads back the same");
                entries++;
            }
            guide.declaredManuals().forEach(manual -> helper.assertTrue(roundTrips(GuideCodecs.MANUAL, manual),
                    manual.id() + " reads back the same"));
            guide.declaredStyles().forEach((path, style) -> helper.assertTrue(roundTrips(GuideCodecs.STYLE, style),
                    guide.namespace() + ":" + path + " reads back the same"));
        }
        final MarkdownManuals.Gathered markdown = markdown();
        for (final GuideEntry entry : markdown.entries().values()) {
            if (SERIES.contains(GuideIds.namespace(entry.id()))) {
                helper.assertTrue(roundTrips(GuideCodecs.ENTRY, entry), entry.id() + " reads back the same");
                entries++;
            }
        }
        markdown.manuals().values().forEach(manual -> helper.assertTrue(roundTrips(GuideCodecs.MANUAL, manual),
                manual.id() + " reads back the same"));
        helper.assertTrue(entries > FEWEST_ENTRIES, "the series' chapters hold their entries; found " + entries);
        helper.succeed();
    }

    /** Whether the mod of a texture's namespace ships it, as {@code textures/<path>.png}. */
    private static boolean ships(final ResourceLocation texture) {
        final String file = "assets/" + texture.getNamespace() + "/textures/" + texture.getPath() + ".png";
        return Files.exists(ModList.get().getModFileById(texture.getNamespace()).getFile()
                .findResource(file.split("/")));
    }

    /** What every mod writes in the manuals, the test mod's among them. */
    private static List<ModGuide> allGuides() {
        final List<ModGuide> guides = new ArrayList<>();
        for (final ModContent content : ModContent.all()) {
            guides.addAll(content.declaredGuides());
        }
        return guides;
    }

    /** Every book every mod declares, gathered as the game gathers them from their files. */
    private static GuideLibrary library() {
        final Map<String, GuideChapter> chapters = new HashMap<>();
        final Map<String, GuideSection> sections = new HashMap<>();
        final Map<String, GuideEntry> entries = new HashMap<>();
        final Map<String, GuideManual> manuals = new HashMap<>();
        final Map<String, GuideStyle> styles = new HashMap<>();
        for (final ModGuide guide : allGuides()) {
            final GuideChapter main = guide.declaredChapter();
            if (main != null) {
                chapters.put(main.id(), main);
            }
            guide.declaredOtherChapters().forEach(chapter -> chapters.put(chapter.id(), chapter));
            guide.declaredSections().forEach(section -> sections.put(section.id(), section));
            guide.declaredEntries().forEach(entry -> entries.put(entry.id(), entry));
            guide.declaredManuals().forEach(manual -> manuals.put(manual.id(), manual));
            guide.declaredStyles().forEach((path, style) -> styles.put(guide.namespace() + ":" + path, style));
        }
        final MarkdownManuals.Gathered markdown = markdown();
        chapters.putAll(markdown.chapters());
        sections.putAll(markdown.sections());
        entries.putAll(markdown.entries());
        manuals.putAll(markdown.manuals());
        return new GuideLibrary(chapters, sections, entries, manuals, styles);
    }

    /* Every manual the mods write in Markdown, in English, read from their jars as the server has them. */
    private static MarkdownManuals.Gathered markdown() {
        return MarkdownManuals.gather(ModManualFiles.all(), ManualFile.ENGLISH, CodecJsonBlocks.INSTANCE);
    }

    /* Whether the game holds a recipe of that type, one making {@code output} when it is not empty. */
    private static boolean holdsRecipe(final ServerLevel level, final String type, final String output) {
        final ResourceLocation typeId = ResourceLocation.tryParse(type);
        final RecipeType<?> recipeType = typeId == null ? null : BuiltInRegistries.RECIPE_TYPE.get(typeId);
        if (recipeType == null) {
            return false;
        }
        for (final RecipeHolder<?> holder : level.getRecipeManager().getRecipes()) {
            if (holder.value().getType() != recipeType) {
                continue;
            }
            final List<ItemStack> made = holder.value() instanceof ProcessingRecipe processing
                    ? processing.outputs() : List.of(holder.value().getResultItem(level.registryAccess()));
            if (output.isEmpty() || made.stream()
                    .anyMatch(stack -> BuiltInRegistries.ITEM.getKey(stack.getItem()).toString().equals(output))) {
                return true;
            }
        }
        return false;
    }

    /* Every entry of the series' mods, declared in code or written in Markdown. */
    private static List<GuideEntry> seriesEntries() {
        final List<GuideEntry> entries = new ArrayList<>();
        for (final ModGuide guide : guides()) {
            entries.addAll(guide.declaredEntries());
        }
        for (final GuideEntry entry : markdown().entries().values()) {
            if (SERIES.contains(GuideIds.namespace(entry.id())) || SERIES_OWN.equals(GuideIds.namespace(entry.id()))) {
                entries.add(entry);
            }
        }
        return entries;
    }

    /*
     * The part of the five a heading is: its key where it is declared in code, and where it is written in Markdown the
     * key whose English it says; anything else for any other heading.
     */
    private static String partOf(final String heading) {
        for (final TextKey part : List.of(GuideTexts.WHAT_IT_IS, GuideTexts.WHAT_IT_IS_FOR, GuideTexts.HOW_TO_GET_IT,
                GuideTexts.HOW_TO_USE_IT, GuideTexts.WHAT_CAN_GO_WRONG)) {
            if (part.english().equals(heading)) {
                return part.key();
            }
        }
        return heading;
    }

    /* Every sentence an entry written in Markdown says, where a link may stand. */
    private static List<String> sentencesOf(final GuideEntry entry) {
        final List<String> said = new ArrayList<>();
        for (final GuideBlock block : entry.blocks()) {
            switch (block) {
                case GuideBlock.Paragraph paragraph -> said.add(paragraph.key());
                case GuideBlock.Steps steps -> said.addAll(steps.keys());
                case GuideBlock.Note note -> said.add(note.key());
                case GuideBlock.Warning warning -> said.add(warning.key());
                case GuideBlock.Define define -> said.add(define.definitionKey());
                case GuideBlock.Problems problems -> problems.problems().forEach(problem -> {
                    said.add(problem.problemKey());
                    said.add(problem.fixKey());
                });
                default -> {
                    // A block of no running text holds no link.
                }
            }
        }
        return said;
    }

    /** The pieces of a page's text area as a reader meets them: column by column, each from the top down. */
    private static List<GuidePiece> inReadingOrder(final GuideBook.Page page, final GuideStyle style) {
        final int top = GuideLayout.top(style);
        return page.pieces().stream().filter(piece -> piece.y() >= top)
                .sorted(Comparator.comparingInt((GuidePiece piece) -> columnOf(piece, style))
                        .thenComparingInt(GuidePiece::y).thenComparingInt(GuidePiece::x))
                .toList();
    }

    private static int columnOf(final GuidePiece piece, final GuideStyle style) {
        return style.pages().columns() > 1 && piece.x() >= GuideLayout.columnX(style, 1) ? 1 : 0;
    }

    /** The room left empty at the foot of a page: under the last column written in, and every column after it. */
    private static int emptyAtFoot(final List<GuidePiece> pieces, final GuideStyle style, final int tall) {
        final int last = columnOf(pieces.getLast(), style);
        final int lowest = pieces.stream().filter(piece -> columnOf(piece, style) == last)
                .mapToInt(piece -> bottomOf(piece, style)).max().orElseThrow();
        return GuideLayout.bottom(style, last) - lowest + (style.pages().columns() - 1 - last) * tall;
    }

    /*
     * Whether a page opens with the rest of a table that started on the page before, its number on both: that page
     * ended where three of its rows were left to go on, and nothing moved on whole.
     */
    private static boolean goesOn(final List<GuidePiece> before, final List<GuidePiece> page) {
        return page.getFirst() instanceof GuidePiece.Text number && before.stream().anyMatch(piece ->
                piece instanceof GuidePiece.Text words && words.size() == TextSize.SMALL_BOLD
                        && words.text().equals(number.text()));
    }

    /** What a piece is, as a failure names it: a table by its caption, anything else by its kind. */
    private static String named(final GuidePiece piece) {
        return piece instanceof GuidePiece.Text words ? words.text() : piece.getClass().getSimpleName();
    }

    /** Whether a piece opens what moves on to the next page whole: a table's caption, or a figure of any kind. */
    private static boolean movesOnWhole(final GuidePiece piece) {
        return switch (piece) {
            case GuidePiece.Text words -> words.size() == TextSize.SMALL_BOLD && words.text().startsWith("Table ");
            case GuidePiece.Scene scene -> true;
            case GuidePiece.Picture picture -> true;
            case GuidePiece.Custom custom -> true;
            case GuidePiece.Listing listing -> true;
            case GuidePiece.Session session -> true;
            case GuidePiece.Views views -> true;
            case GuidePiece.Plan plan -> true;
            case GuidePiece.Switch toggle -> true;
            case GuidePiece.Way way -> true;
            default -> false;
        };
    }

    /*
     * Whether running text, a line of a paragraph, a step or a fix, comes after what opens the page before any other
     * figure, table or heading: text that a line of would have fitted in the room the page before left.
     */
    private static boolean runningTextComesAfter(final List<GuidePiece> page) {
        final GuidePiece first = page.getFirst();
        for (int at = 1; at < page.size(); at++) {
            final GuidePiece piece = page.get(at);
            if (piece instanceof GuidePiece.Text words) {
                if (words.size() == TextSize.HEADING || words.size() == TextSize.SMALL_BOLD
                        && words.text().startsWith("Table ") && !piece.equals(first)) {
                    return false;
                }
                if (words.size() == TextSize.BODY && !inABox(words, page) && !inARow(page, at)) {
                    return true;
                }
            } else if (piece instanceof GuidePiece.Recipes || movesOnWhole(piece)) {
                return false;
            }
        }
        return false;
    }

    /* Whether the words at {@code at} are a table's cell: the rule under their row comes before anything else. */
    private static boolean inARow(final List<GuidePiece> page, final int at) {
        for (final GuidePiece piece : page.subList(at + 1, page.size())) {
            if (piece instanceof GuidePiece.Rule) {
                return true;
            }
            if (!(piece instanceof GuidePiece.Text words) || words.size() == TextSize.HEADING
                    || words.size() == TextSize.SMALL_BOLD) {
                return false;
            }
        }
        return false;
    }

    /** Whether a line stands in a box, as a warning's words do: a box moves on whole and may not fit a room. */
    private static boolean inABox(final GuidePiece.Text words, final List<GuidePiece> page) {
        return page.stream().anyMatch(piece -> piece instanceof GuidePiece.Box box && words.x() >= box.x()
                && words.x() < box.x() + box.width() && words.y() >= box.y() && words.y() < box.y() + box.height());
    }

    /** How far down the page a piece reaches. */
    private static int bottomOf(final GuidePiece piece, final GuideStyle style) {
        return switch (piece) {
            case GuidePiece.Text text -> text.y() + text.size().lineHeight();
            case GuidePiece.Leader leader -> leader.y() + leader.size().lineHeight();
            case GuidePiece.Rule rule -> rule.y() + 1;
            case GuidePiece.Dots dots -> dots.y() + 1;
            case GuidePiece.Key key -> key.y() + TextSize.BODY.lineHeight();
            case GuidePiece.Box box -> box.y() + box.height();
            case GuidePiece.Item item -> item.y() + ITEM * item.scale();
            case GuidePiece.Recipes rows -> rows.y() + rows.count() * GuideLayout.recipeRow(style);
            case GuidePiece.Custom custom -> custom.y() + custom.height();
            case GuidePiece.Listing listing -> listing.y() + listing.height();
            case GuidePiece.Session session -> session.y() + session.height();
            case GuidePiece.Plate plate -> plate.y() + GuideLayout.PLATE_HEIGHT;
            case GuidePiece.Picture picture -> picture.y() + picture.height();
            case GuidePiece.Views views -> views.y() + GuideLayout.VIEWS_HEIGHT;
            case GuidePiece.Plan plan -> plan.y() + GuideLayout.PLAN_HEIGHT;
            case GuidePiece.Scene scene -> scene.y() + scene.height();
            case GuidePiece.SceneKey key -> key.y() + key.height();
            case GuidePiece.Switch toggle -> toggle.y() + toggle.height();
            case GuidePiece.Way way -> bottomOf(way.piece(), style);
        };
    }

    /**
     * What the series writes in the manuals: the Core's and the series' own, the Computers', the Industrial's and the
     * Space's.
     */
    private static List<ModGuide> guides() {
        final List<ModGuide> guides = new ArrayList<>();
        for (final ModContent content : List.of(CoreItems.CONTENT, ComputingContent.CONTENT,
                IndustrialModule.CONTENT, SpaceContent.CONTENT)) {
            guides.addAll(content.declaredGuides());
        }
        return guides;
    }

    private static int count(final FakePlayer player) {
        int found = 0;
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            final ItemStack stack = player.getInventory().getItem(slot);
            if (stack.is(CoreGuide.MANUAL.get())) {
                found += stack.getCount();
            }
        }
        return found;
    }

    private static <T> boolean roundTrips(final Codec<T> codec, final T value) {
        final JsonElement written = codec.encodeStart(JsonOps.INSTANCE, value).getOrThrow();
        return value.equals(codec.parse(JsonOps.INSTANCE, written).getOrThrow());
    }

    /**
     * The manuals' words in the language the server has loaded, which is English, measured near enough as the game's
     * font measures them: each letter its own width, small text three quarters of that, big text twice, bold a pixel a
     * letter wider, and code a cell of five pixels a character.
     */
    private record MeasuredText() implements IGuideText {

        @Override
        public String text(final String key, final Object... args) {
            final String pattern = Language.getInstance().getOrDefault(key, key);
            if (args.length == 0) {
                return GuideFacts.fill(pattern, this);
            }
            final List<String> written = new ArrayList<>();
            for (final Object arg : args) {
                written.add(String.valueOf(arg));
            }
            return GuideFacts.fill(TextFormat.apply(pattern, written), this);
        }

        @Override
        public int width(final String text, final TextSize size) {
            if (size == TextSize.CODE) {
                return CODE_CELL * text.length();
            }
            int width = 0;
            for (int i = 0; i < text.length(); i++) {
                width += advance(text.charAt(i));
            }
            final boolean bold = size == TextSize.BOLD || size == TextSize.SMALL_BOLD || size == TextSize.HEADING;
            if (bold) {
                width += text.length();
            }
            return (int) Math.ceil(width * switch (size) {
                case SMALL, SMALL_BOLD -> SMALL_SCALE;
                case TITLE, LETTER -> BIG_SCALE;
                case CHAPTER -> HUGE_SCALE;
                default -> 1.0;
            });
        }

        @Override
        public int recipeCount(final String type, final String output) {
            return 0;
        }

        @Override
        public String amount(final long value, final String unit) {
            return unit.isEmpty() ? String.valueOf(value) : value + " " + unit;
        }

        /** How far the game's font moves on for a letter, its gap after it included. */
        private static int advance(final char letter) {
            return switch (letter) {
                case '!', ',', '.', ':', ';', '|', 'i' -> 2;
                case '\'', '`', 'l' -> 3;
                case ' ', 'I', 't', '[', ']' -> 4;
                case '"', '(', ')', '*', '<', '>', '{', '}', 'f', 'k' -> 5;
                case '@', '~' -> 7;
                default -> 6;
            };
        }
    }
}
