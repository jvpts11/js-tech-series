/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.autodeck;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/** What AutodeckCAD's command line asks and answers, in every era's face. */
@TextHolder
public final class AdkTexts {

    public static final TextKey COMMAND = TextKey.of("jsc.autodeck.command", "Command:");
    public static final TextKey FIRST_CORNER = TextKey.of("jsc.autodeck.ask.first_corner",
            "First corner or [Hollow/Layer]");
    public static final TextKey OPPOSITE_CORNER = TextKey.of("jsc.autodeck.ask.opposite_corner", "Opposite corner");
    public static final TextKey POINT = TextKey.of("jsc.autodeck.ask.point", "Point");
    public static final TextKey WALL_START = TextKey.of("jsc.autodeck.ask.wall_start", "Start of the wall");
    public static final TextKey WALL_END = TextKey.of("jsc.autodeck.ask.wall_end", "End of the wall");
    public static final TextKey ERASE_FIRST = TextKey.of("jsc.autodeck.ask.erase_first",
            "First corner, or Enter for the picked blocks");
    public static final TextKey SELECT_FIRST = TextKey.of("jsc.autodeck.ask.select_first",
            "First corner or [All/None]");
    public static final TextKey BASE_POINT = TextKey.of("jsc.autodeck.ask.base_point", "Base point");
    public static final TextKey SECOND_POINT = TextKey.of("jsc.autodeck.ask.second_point", "Second point");
    public static final TextKey BLOCKS = TextKey.of("jsc.autodeck.said.blocks", "%s blocks");
    public static final TextKey UNKNOWN = TextKey.of("jsc.autodeck.said.unknown",
            "Unknown command: %s. Type HELP for the commands");
    public static final TextKey ASK_ROTATE = TextKey.of("jsc.autodeck.said.ask_rotate",
            "By how much? ROTATE 90, ROTATE 180 or ROTATE 270");
    public static final TextKey ASK_MIRROR = TextKey.of("jsc.autodeck.said.ask_mirror",
            "Across which way? MIRROR X or MIRROR Z");
    public static final TextKey ASK_LAYER = TextKey.of("jsc.autodeck.said.ask_layer",
            "Which layer? It is on %s now, of up to %s: LAYER and its number");
    public static final TextKey ASK_USE = TextKey.of("jsc.autodeck.said.ask_use",
            "Which block? USE and its name, as in USE oak planks");
    public static final TextKey HELP = TextKey.of("jsc.autodeck.said.help",
            "BLOCK, FILL, WALL, ERASE, SELECT, MOVE, COPY, MIRROR X|Z, ROTATE 90|180|270, LAYER n, USE block, UNDO,"
                    + " BOM, REQUEST, PROJECT, SAVE, EXPORT, ZOOM");
    public static final TextKey PICKED = TextKey.of("jsc.autodeck.said.picked", "%s blocks picked");
    public static final TextKey NOTHING_PICKED = TextKey.of("jsc.autodeck.said.nothing_picked",
            "Nothing is picked: SELECT blocks first, or shift-click them");
    public static final TextKey UNDONE = TextKey.of("jsc.autodeck.said.undone", "Undone");
    public static final TextKey NOTHING_TO_UNDO = TextKey.of("jsc.autodeck.said.nothing_to_undo", "Nothing to undo");
    public static final TextKey LAYER_NOW = TextKey.of("jsc.autodeck.said.layer", "Layer %s of %s");
    public static final TextKey USING = TextKey.of("jsc.autodeck.said.using", "Drawing with %s");
    public static final TextKey NO_BLOCK = TextKey.of("jsc.autodeck.said.no_block",
            "No block to draw with: pick one from your inventory");
    public static final TextKey NO_SUCH_BLOCK = TextKey.of("jsc.autodeck.said.no_such_block",
            "There is no block %s");
    public static final TextKey CANCELLED = TextKey.of("jsc.autodeck.said.cancelled", "*Cancel*");
    public static final TextKey BOM_LINE = TextKey.of("jsc.autodeck.said.bom", "%s");
    public static final TextKey SHORT_LINE = TextKey.of("jsc.autodeck.said.short",
            "Short in storage: %s. Request? <Y>");
    public static final TextKey NOTHING_SHORT = TextKey.of("jsc.autodeck.said.nothing_short",
            "Everything is in storage");
    public static final TextKey QUEUED = TextKey.of("jsc.autodeck.said.queued", "Operation %s queued");
    public static final TextKey SAVED = TextKey.of("jsc.autodeck.said.saved", "Saved %s");
    public static final TextKey TOO_LARGE = TextKey.of("jsc.autodeck.said.too_large",
            "The drawing is too large for one file");
    public static final TextKey FULL = TextKey.of("jsc.autodeck.said.full",
            "The drawing holds as many blocks as it can");
    public static final TextKey NO_NETWORK = TextKey.of("jsc.autodeck.said.no_network",
            "This computer is on no network: there is no stock to compare with");
    public static final TextKey NOTHING_REQUESTED = TextKey.of("jsc.autodeck.said.nothing_requested",
            "The network can neither craft nor fetch what is short");
    public static final TextKey NO_PROJECTOR = TextKey.of("jsc.autodeck.said.no_projector",
            "No Structure Projector is on this computer's peripheral cable");
    public static final TextKey PROJECTORS = TextKey.of("jsc.autodeck.said.projectors", "%s projector on the cable");
    public static final TextKey SENT = TextKey.of("jsc.autodeck.said.sent",
            "Sent: the projector shows %s until another drawing is sent or it is switched off");
    public static final TextKey UNREADABLE = TextKey.of("jsc.autodeck.said.unreadable",
            "The drawing could not be read");
    public static final TextKey ASSIST_OFF = TextKey.of("jsc.autodeck.said.assist_off",
            "Assist runs on Frames 12 with a neural processor of %s TOPS or more; this one has %s");
    public static final TextKey DRAFTED = TextKey.of("jsc.autodeck.said.drafted", "Three drafts");
    public static final TextKey PRINTING = TextKey.of("jsc.autodeck.said.printing",
            "The network's printer prints the schematic %s");
    public static final TextKey NO_CREATE = TextKey.of("jsc.autodeck.said.no_create",
            "Create schematics are made with Create installed");

    private AdkTexts() {
    }
}
