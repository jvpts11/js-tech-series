/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.core.text.CountText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/** What the windows Visual Paradox opens over its own say. */
@TextHolder
final class ParadoxDialogTexts {

    // picking a thing
    static final TextKey PICK_THING = TextKey.of("jsc.paradox.pick.thing", "Type to look for it");
    static final TextKey PICK_NONE = TextKey.of("jsc.paradox.pick.none", "Nothing is called that");
    static final TextKey PICK_WORD = TextKey.of("jsc.paradox.pick.word", "\"%s\", as only a word");

    // a free step
    static final TextKey FREE_TITLE = TextKey.of("jsc.paradox.free.title", "Free step");
    static final TextKey DONE_BY = TextKey.of("jsc.paradox.free.done_by", "Done by");
    static final TextKey A_PLAYER = TextKey.of("jsc.paradox.free.a_player", "A player");
    static final TextKey A_MACHINE = TextKey.of("jsc.paradox.free.a_machine", "A machine");
    static final TextKey SOMETHING_ELSE = TextKey.of("jsc.paradox.free.something_else", "Something else");
    static final TextKey GOES_IN = TextKey.of("jsc.paradox.free.goes_in", "What goes in");
    static final TextKey COMES_OUT = TextKey.of("jsc.paradox.free.comes_out", "What comes out");
    static final TextKey ANYTHING = TextKey.of("jsc.paradox.free.anything", "Item, fluid or anything");
    static final TextKey ONE_TAKES = TextKey.of("jsc.paradox.free.one_takes", "One takes");
    static final TextKey SECONDS = TextKey.of("jsc.paradox.free.seconds", "seconds");
    static final TextKey AT_A_TIME = TextKey.of("jsc.paradox.free.at_a_time", "At a time");
    static final TextKey WORKS_OUT = TextKey.of("jsc.paradox.free.works_out", "Works out");
    static final TextKey IN_HUNDRED = TextKey.of("jsc.paradox.free.in_hundred", "in 100");
    static final TextKey AT_MOST = TextKey.of("jsc.paradox.free.at_most", "At most %s a minute.");
    static final TextKey FOR_MORE = TextKey.of("jsc.paradox.free.for_more",
            "For more, let two players do it, or lower the goal.");
    static final TextKey FOR_MORE_MACHINES = TextKey.of("jsc.paradox.free.for_more_machines",
            "For more, set up another one beside it.");
    static final TextKey ADD_STEP = TextKey.of("jsc.paradox.free.add_step", "Add step");
    static final TextKey KEEP_STEP = TextKey.of("jsc.paradox.free.keep_step", "Keep");
    static final TextKey NEW_STEP = TextKey.of("jsc.paradox.free.new_step", "New step");

    // what is missing
    static final TextKey MISSING_TITLE = TextKey.of("jsc.paradox.missing.title", "Build what is missing");
    static final TextKey MANY_OF = TextKey.of("jsc.paradox.missing.many_of", "%s x %s");
    static final TextKey AND_MORE = TextKey.of("jsc.paradox.missing.and_more", "%s x %s, and more");
    static final CountText BLOCKS_OF = new CountText(
            TextKey.of("jsc.paradox.missing.blocks_of.one", "%s block, %s already in store"),
            TextKey.of("jsc.paradox.missing.blocks_of.many", "%s blocks, %s already in store"));
    static final TextKey BLOCKS = TextKey.of("jsc.paradox.missing.blocks", "Blocks");
    static final TextKey TO_CRAFT = TextKey.of("jsc.paradox.missing.to_craft", "to craft");
    static final TextKey TO_RAW = TextKey.of("jsc.paradox.missing.to_raw", "Down to raw");
    static final TextKey NEED = TextKey.of("jsc.paradox.missing.need", "need");
    static final TextKey HAVE = TextKey.of("jsc.paradox.missing.have", "have");
    static final TextKey SHORT = TextKey.of("jsc.paradox.missing.short", "%s %s short");
    static final TextKey SMELT_FIRST = TextKey.of("jsc.paradox.missing.smelt_first", "Smelt it from %s first");
    static final TextKey SMELT_ALL = TextKey.of("jsc.paradox.missing.smelt_all", "Smelt what is short first");
    static final TextKey SEND_HERE = TextKey.of("jsc.paradox.missing.send_here",
            "Send them to this computer when they are done");
    static final TextKey DRAW_THEM = TextKey.of("jsc.paradox.missing.draw_them",
            "Draw where they go in AutodeckCAD, for the projector");
    static final TextKey ABOUT = TextKey.of("jsc.paradox.missing.about", "About %s");
    static final TextKey MINUTES = TextKey.of("jsc.paradox.missing.minutes", "%s minutes");
    static final TextKey SECONDS_LONG = TextKey.of("jsc.paradox.missing.seconds", "%s seconds");
    static final TextKey CRAFT_ALL = TextKey.of("jsc.paradox.missing.craft_all", "Craft it all");
    static final TextKey ALL_THERE = TextKey.of("jsc.paradox.missing.all_there", "Nothing is missing");
    static final TextKey ALL_THERE_SAYS = TextKey.of("jsc.paradox.missing.all_there.says",
            "The network has every machine this plan needs.");
    static final TextKey ASKING = TextKey.of("jsc.paradox.missing.asking", "Asking the network...");
    static final TextKey DRAWN_IN = TextKey.of("jsc.paradox.missing.drawn_in", "Drawn in %s");
    static final TextKey UNMADE = TextKey.of("jsc.paradox.missing.unmade", "no recipe");

    // sending
    static final TextKey SEND_TO = TextKey.of("jsc.paradox.send.to", "Send to %s");
    static final TextKey SEND_TITLE = TextKey.of("jsc.paradox.send.title", "Send the plan");
    static final TextKey RECIPES = TextKey.of("jsc.paradox.send.recipes", "Recipes");
    static final TextKey INTO_MACHINES = TextKey.of("jsc.paradox.send.into_machines", "Into the machines");
    static final TextKey AS_FILES = TextKey.of("jsc.paradox.send.as_files", "As .craft files");
    static final TextKey SO_MANY = TextKey.of("jsc.paradox.send.so_many", "%s recipes, %s machines");
    static final TextKey RECIPE = TextKey.of("jsc.paradox.send.recipe", "Recipe");
    static final TextKey FOUND = TextKey.of("jsc.paradox.send.found", "Machines found");
    static final TextKey DRIVEN_BY = TextKey.of("jsc.paradox.send.driven_by", "Driven by");
    static final TextKey GOES_INTO = TextKey.of("jsc.paradox.send.goes_into", "goes into %s");
    static final TextKey SOME_FULL = TextKey.of("jsc.paradox.send.some_full", "%s take it, %s full");
    static final TextKey UNROUTED = TextKey.of("jsc.paradox.send.unrouted", "%s lack a router for an input");
    static final TextKey ALREADY = TextKey.of("jsc.paradox.send.already", "there already");
    static final TextKey NO_MACHINE = TextKey.of("jsc.paradox.send.no_machine", "no machine found");
    static final TextKey A_FILE = TextKey.of("jsc.paradox.send.a_file", "a file on this computer");
    static final TextKey NOT_FOR_NETWORK = TextKey.of("jsc.paradox.send.not_for_network", "only a player can");
    static final TextKey LOOK = TextKey.of("jsc.paradox.send.look", "Look");
    static final TextKey LOADS_NEW = TextKey.of("jsc.paradox.send.loads_new", "Load new machines as they appear");
    static final TextKey LOADS_NEW_SAYS = TextKey.of("jsc.paradox.send.loads_new.says",
            "put a Crafting Interface on a new machine and it joins by itself");
    static final TextKey JOBS = TextKey.of("jsc.paradox.send.jobs", "Jobs");
    static final TextKey TO_MAKE = TextKey.of("jsc.paradox.send.to_make", "%s to make");
    static final TextKey BELOW = TextKey.of("jsc.paradox.send.below", "below");
    static final TextKey UNTIL = TextKey.of("jsc.paradox.send.until", "until");
    static final TextKey MACHINES = TextKey.of("jsc.paradox.send.machines", "Machines");
    static final TextKey LACKING = TextKey.of("jsc.paradox.send.lacking", "%s x %s short");
    static final TextKey NONE_LACKING = TextKey.of("jsc.paradox.send.none_lacking", "all of them are there");
    static final TextKey START_NOW = TextKey.of("jsc.paradox.send.start_now", "Start with what I have");
    static final TextKey FOR_NOW = TextKey.of("jsc.paradox.send.for_now", "%s a minute for now: %s");
    static final TextKey WAIT_FOR = TextKey.of("jsc.paradox.send.wait_for", "Wait for the rest");
    static final TextKey WAIT_SAYS = TextKey.of("jsc.paradox.send.wait.says", "starts by itself when they are in");
    static final TextKey NOTHING_OUT = TextKey.of("jsc.paradox.send.nothing_out",
            "No recipe you already have is taken out.");

    // the drawing's name
    static final TextKey NAME_TITLE = TextKey.of("jsc.paradox.title.title", "Title");

    // new and read
    static final TextKey READ_TITLE = TextKey.of("jsc.paradox.read.title", "What is there");
    static final TextKey READ_SAYS = TextKey.of("jsc.paradox.read.says",
            "Pick what to read. It is drawn as it stands.");

    private ParadoxDialogTexts() {
    }
}
