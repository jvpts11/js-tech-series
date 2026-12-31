/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;

/** The words on AutodeckCAD's window, in every era's face. */
@TextHolder
final class AutodeckTexts {

    static final TextKey TITLE = TextKey.of("jsc.autodeck.ui.title", "AutodeckCAD");
    static final TextKey TITLE_2002 = TextKey.of("jsc.autodeck.ui.title_2002", "AutodeckCAD 2002");
    static final TextKey TITLE_2010 = TextKey.of("jsc.autodeck.ui.title_2010", "AutodeckCAD 2010");
    static final TextKey UNTITLED = TextKey.of("jsc.autodeck.ui.untitled", "Drawing1");
    static final TextKey HOME = TextKey.of("jsc.autodeck.ui.tab.home", "Home");
    static final TextKey INSERT = TextKey.of("jsc.autodeck.ui.tab.insert", "Insert");
    static final TextKey VIEW = TextKey.of("jsc.autodeck.ui.tab.view", "View");
    static final TextKey OUTPUT = TextKey.of("jsc.autodeck.ui.tab.output", "Output");
    static final TextKey PROJECT = TextKey.of("jsc.autodeck.ui.tab.project", "Project");
    static final TextKey DRAW = TextKey.of("jsc.autodeck.ui.group.draw", "Draw");
    static final TextKey MODIFY = TextKey.of("jsc.autodeck.ui.group.modify", "Modify");
    static final TextKey LAYERS = TextKey.of("jsc.autodeck.ui.group.layers", "Layers");
    static final TextKey PALETTE = TextKey.of("jsc.autodeck.ui.group.palette", "Palette");
    static final TextKey PROJECTOR = TextKey.of("jsc.autodeck.ui.group.projector", "Projector");
    static final TextKey BLOCK = TextKey.of("jsc.autodeck.ui.tool.block", "Block");
    static final TextKey FILL = TextKey.of("jsc.autodeck.ui.tool.fill", "Fill");
    static final TextKey WALL = TextKey.of("jsc.autodeck.ui.tool.wall", "Wall");
    static final TextKey MOVE = TextKey.of("jsc.autodeck.ui.tool.move", "Move");
    static final TextKey COPY = TextKey.of("jsc.autodeck.ui.tool.copy", "Copy");
    static final TextKey MIRROR = TextKey.of("jsc.autodeck.ui.tool.mirror", "Mirror");
    static final TextKey ROTATE = TextKey.of("jsc.autodeck.ui.tool.rotate", "Rotate");
    static final TextKey ERASE = TextKey.of("jsc.autodeck.ui.tool.erase", "Erase");
    static final TextKey LAYER_OF = TextKey.of("jsc.autodeck.ui.layer_of", "Layer %s of %s");
    static final TextKey HIDE_ABOVE = TextKey.of("jsc.autodeck.ui.hide_above", "Hide above");
    static final TextKey GHOST_BELOW = TextKey.of("jsc.autodeck.ui.ghost_below", "Ghost below");
    static final TextKey DRAWING_WITH = TextKey.of("jsc.autodeck.ui.drawing_with", "Drawing with");
    static final TextKey NO_BLOCK_YET = TextKey.of("jsc.autodeck.ui.no_block_yet", "pick a block");
    static final TextKey SEND = TextKey.of("jsc.autodeck.ui.send_to_projector", "Send to projector");
    static final TextKey ON_CABLE = TextKey.of("jsc.autodeck.ui.on_cable", "%s on the cable");
    static final TextKey BLOCKS = TextKey.of("jsc.autodeck.ui.blocks", "BLOCKS");
    static final TextKey YOUR_INVENTORY = TextKey.of("jsc.autodeck.ui.your_inventory", "your inventory");
    static final TextKey CLICK_COPY = TextKey.of("jsc.autodeck.ui.click_copy", "A click draws a copy: none spent");
    static final TextKey PROPERTIES = TextKey.of("jsc.autodeck.ui.properties", "PROPERTIES");
    static final TextKey SELECTION = TextKey.of("jsc.autodeck.ui.selection", "Selection");
    static final TextKey SELECTION_OF = TextKey.of("jsc.autodeck.ui.selection_of", "%s blocks");
    static final TextKey BLOCK_LABEL = TextKey.of("jsc.autodeck.ui.block", "Block");
    static final TextKey LAYER = TextKey.of("jsc.autodeck.ui.layer", "Layer");
    static final TextKey LAYER_VALUE = TextKey.of("jsc.autodeck.ui.layer_value", "%s of %s");
    static final TextKey SIZE = TextKey.of("jsc.autodeck.ui.size", "Size");
    static final TextKey SIZE_VALUE = TextKey.of("jsc.autodeck.ui.size_value", "%s x %s x %s");
    static final TextKey COUNT = TextKey.of("jsc.autodeck.ui.count", "Blocks");
    static final TextKey BOM = TextKey.of("jsc.autodeck.ui.bom", "BILL OF MATERIALS");
    static final TextKey BOM_CASE = TextKey.of("jsc.autodeck.ui.bom_case", "Bill of materials");
    static final TextKey AGAINST = TextKey.of("jsc.autodeck.ui.against", "against the network's stock");
    static final TextKey NEED = TextKey.of("jsc.autodeck.ui.need", "Need");
    static final TextKey STOCK = TextKey.of("jsc.autodeck.ui.stock", "Stock");
    static final TextKey SHORT = TextKey.of("jsc.autodeck.ui.short", "Short: %s %s");
    static final TextKey ALL_IN = TextKey.of("jsc.autodeck.ui.all_in", "All in stock");
    static final TextKey REQUEST = TextKey.of("jsc.autodeck.ui.request", "Request what is short");
    static final TextKey OPERATION_NOTE = TextKey.of("jsc.autodeck.ui.operation_note",
            "An Operation crafts or fetches it into storage");
    static final TextKey TYPE_COMMAND = TextKey.of("jsc.autodeck.ui.type_command", "Type a command");
    static final TextKey TELL_ASSIST = TextKey.of("jsc.autodeck.ui.tell_assist", "Type a command, or tell Assist");
    static final TextKey MODEL = TextKey.of("jsc.autodeck.ui.model", "Model");
    static final TextKey LAYOUT = TextKey.of("jsc.autodeck.ui.layout", "Layout1");
    static final TextKey GRID = TextKey.of("jsc.autodeck.ui.grid", "GRID");
    static final TextKey SNAP = TextKey.of("jsc.autodeck.ui.snap", "SNAP");
    static final TextKey ORTHO = TextKey.of("jsc.autodeck.ui.ortho", "ORTHO");
    static final TextKey POLAR = TextKey.of("jsc.autodeck.ui.polar", "POLAR");
    static final TextKey OSNAP = TextKey.of("jsc.autodeck.ui.osnap", "OSNAP");
    static final TextKey LWT = TextKey.of("jsc.autodeck.ui.lwt", "LWT");
    static final TextKey MODEL_CAPS = TextKey.of("jsc.autodeck.ui.model_caps", "MODEL");
    static final TextKey XYZ = TextKey.of("jsc.autodeck.ui.xyz", "X %s   Y %s   Z %s");
    static final TextKey TOOL_PALETTES = TextKey.of("jsc.autodeck.ui.tool_palettes", "Tool Palettes - Blocks");
    static final TextKey LAYER_CAPS = TextKey.of("jsc.autodeck.ui.layer_caps", "LAYER %s");
    static final TextKey EXA_LAYER = TextKey.of("jsc.autodeck.ui.exa_layer", "LAYER %s / %s");
    static final TextKey EXA_SIZE = TextKey.of("jsc.autodeck.ui.exa_size", "%s blocks   %s x %s x %s");
    static final TextKey OF_STOCK = TextKey.of("jsc.autodeck.ui.of_stock", "%s of %s");
    static final TextKey ASSIST = TextKey.of("jsc.autodeck.ui.assist", "ASSIST");
    static final TextKey ASSIST_HINT = TextKey.of("jsc.autodeck.ui.assist_hint",
            "Tell Assist what to draft, then press Enter");
    static final TextKey ASSIST_LEFT_OUT = TextKey.of("jsc.autodeck.ui.assist_left_out",
            "Not installed: run the setup again to add it");
    static final TextKey THREE_DRAFTS = TextKey.of("jsc.autodeck.ui.three_drafts", "Three drafts:");
    static final TextKey IN_STOCK = TextKey.of("jsc.autodeck.ui.in_stock", "all in stock");
    static final TextKey DRAFT_SHORT = TextKey.of("jsc.autodeck.ui.draft_short", "%s short");
    static final TextKey USE_DRAFT = TextKey.of("jsc.autodeck.ui.use_draft", "Use this draft");
    static final TextKey DRAFT_OVER = TextKey.of("jsc.autodeck.ui.draft_over",
            "The drawing has changes that are not saved. Put the draft in its place? UNDO brings the drawing back.");
    static final TextKey OPEN_OVER = TextKey.of("jsc.autodeck.ui.open_over",
            "The drawing has changes that are not saved. Open another in its place and lose them?");
    static final TextKey THEN_SEND = TextKey.of("jsc.autodeck.ui.then_send", "Then: Send to projector");
    static final TextKey SEND_TITLE = TextKey.of("jsc.autodeck.ui.send.title", "Send to projector");
    static final TextKey ON_THIS_CABLE = TextKey.of("jsc.autodeck.ui.send.on_cable",
            "On this computer's peripheral cable:");
    static final TextKey STRUCTURE_PROJECTOR = TextKey.of("jsc.autodeck.ui.send.projector", "Structure Projector");
    static final TextKey WHERE = TextKey.of("jsc.autodeck.ui.send.where", "%s blocks %s, %s %s");
    static final TextKey WHERE_ONE = TextKey.of("jsc.autodeck.ui.send.where_one", "1 block %s, %s %s");
    static final TextKey HERE = TextKey.of("jsc.autodeck.ui.send.here", "beside this computer");
    static final TextKey NORTH = TextKey.of("jsc.autodeck.ui.send.north", "north");
    static final TextKey SOUTH = TextKey.of("jsc.autodeck.ui.send.south", "south");
    static final TextKey EAST = TextKey.of("jsc.autodeck.ui.send.east", "east");
    static final TextKey WEST = TextKey.of("jsc.autodeck.ui.send.west", "west");
    static final TextKey TURN = TextKey.of("jsc.autodeck.ui.send.turn", "Turn");
    static final TextKey MIRROR_LABEL = TextKey.of("jsc.autodeck.ui.send.mirror", "Mirror");
    static final TextKey MIRRORED = TextKey.of("jsc.autodeck.ui.send.mirrored", "Mirrored");
    static final TextKey SHOW = TextKey.of("jsc.autodeck.ui.send.show", "Show");
    static final TextKey EVERY_LAYER = TextKey.of("jsc.autodeck.ui.send.every_layer", "Every layer");
    static final TextKey LAYER_BY_LAYER = TextKey.of("jsc.autodeck.ui.send.layer_by_layer", "Layer by layer");
    static final TextKey ONLY_MISSING = TextKey.of("jsc.autodeck.ui.send.only_missing", "Only what is missing");
    static final TextKey SEND_NOTE = TextKey.of("jsc.autodeck.ui.send.note",
            "The projector shows it until another drawing is sent or it is switched off.");
    static final TextKey SEND_BUTTON = TextKey.of("jsc.autodeck.ui.send.send", "Send");
    static final TextKey CANCEL = TextKey.of("jsc.autodeck.ui.send.cancel", "Cancel");
    static final TextKey NONE_ON_CABLE = TextKey.of("jsc.autodeck.ui.send.none",
            "No Structure Projector is on this computer's peripheral cable.");
    static final TextKey PLOT = TextKey.of("jsc.autodeck.ui.export.plot", "Plot");
    static final TextKey EXPORT = TextKey.of("jsc.autodeck.ui.export.export", "Export");
    static final TextKey BOM_TO_TEXT = TextKey.of("jsc.autodeck.ui.export.bom_text",
            "Bill of materials to a text file");
    static final TextKey EXPORT_ADK = TextKey.of("jsc.autodeck.ui.export.adk", "Drawing (.adk)");
    static final TextKey EXPORT_ADK_NOTE = TextKey.of("jsc.autodeck.ui.export.adk_note", "For another AutodeckCAD");
    static final TextKey EXPORT_PRINTED = TextKey.of("jsc.autodeck.ui.export.printed", "Create Schematic, printed");
    static final TextKey EXPORT_PRINTED_NOTE = TextKey.of("jsc.autodeck.ui.export.printed_note",
            "On paper, by the network's printer");
    static final TextKey EXPORT_SAVED = TextKey.of("jsc.autodeck.ui.export.saved", "Create Schematic, saved");
    static final TextKey EXPORT_SAVED_NOTE = TextKey.of("jsc.autodeck.ui.export.saved_note",
            "Into your game's schematics folder");
    static final TextKey CREATE_ONLY = TextKey.of("jsc.autodeck.ui.export.create_only",
            "The Create formats show with Create");
    static final TextKey SCHEMATIC_SAVED = TextKey.of("jsc.autodeck.ui.export.schematic_saved",
            "Saved %s in your schematics folder");
    static final TextKey SCHEMATIC_FAILED = TextKey.of("jsc.autodeck.ui.export.schematic_failed",
            "The schematic could not be saved");
    static final TextKey BOM_FILE = TextKey.of("jsc.autodeck.ui.export.bom_file", "Bill of materials: %s");
    static final TextKey DRAWINGS = TextKey.of("jsc.autodeck.ui.files", "Drawings");
    static final TextKey OPEN = TextKey.of("jsc.autodeck.ui.open", "Open...");
    static final TextKey SAVE = TextKey.of("jsc.autodeck.ui.save", "Save");
    static final TextKey FIT = TextKey.of("jsc.autodeck.ui.view.fit", "Fit");
    static final TextKey FRONT = TextKey.of("jsc.autodeck.ui.view.front", "Front");
    static final TextKey TOP = TextKey.of("jsc.autodeck.ui.view.top", "Top");
    static final TextKey ISOMETRIC = TextKey.of("jsc.autodeck.ui.view.isometric", "Isometric");
    static final TextKey STRAIGHT_ON = TextKey.of("jsc.autodeck.ui.view.straight_on", "Straight on");
    static final TextKey VIEWS = TextKey.of("jsc.autodeck.ui.group.views", "Views");
    static final TextKey FILE = TextKey.of("jsc.autodeck.ui.group.file", "File");
    static final TextKey DOS_AUTODECK = TextKey.of("jsc.autodeck.dos.autodeck", "AUTODECK");
    static final TextKey DOS_RULE = TextKey.of("jsc.autodeck.dos.rule", "- - - -");
    static final TextKey DOS_BLOCKS = TextKey.of("jsc.autodeck.dos.blocks", "BLOCKS");
    static final TextKey DOS_BOM = TextKey.of("jsc.autodeck.dos.bom", "BOM");
    static final TextKey DOS_DISPLAY = TextKey.of("jsc.autodeck.dos.display", "DISPLAY");
    static final TextKey DOS_DRAW = TextKey.of("jsc.autodeck.dos.draw", "DRAW");
    static final TextKey DOS_EDIT = TextKey.of("jsc.autodeck.dos.edit", "EDIT");
    static final TextKey DOS_INQUIRY_ITEM = TextKey.of("jsc.autodeck.dos.inquiry", "INQUIRY");
    static final TextKey DOS_LAYER = TextKey.of("jsc.autodeck.dos.layer", "LAYER...");
    static final TextKey DOS_PROJECT = TextKey.of("jsc.autodeck.dos.project", "PROJECT");
    static final TextKey DOS_SETTINGS = TextKey.of("jsc.autodeck.dos.settings", "SETTINGS");
    static final TextKey DOS_PLOT = TextKey.of("jsc.autodeck.dos.plot", "PLOT");
    static final TextKey DOS_UCS = TextKey.of("jsc.autodeck.dos.ucs", "UCS:");
    static final TextKey DOS_UTILITY = TextKey.of("jsc.autodeck.dos.utility", "UTILITY");
    static final TextKey DOS_SAVE = TextKey.of("jsc.autodeck.dos.save", "SAVE:");
    /** The DOS screen's side menu, top to bottom, as the Vintage's drafting programs had it. */
    static final List<TextKey> DOS_MENU = List.of(DOS_AUTODECK, DOS_RULE, DOS_BLOCKS, DOS_BOM, DOS_DISPLAY, DOS_DRAW,
            DOS_EDIT, DOS_INQUIRY_ITEM, DOS_LAYER, DOS_PROJECT, DOS_SETTINGS, DOS_PLOT, DOS_UCS, DOS_UTILITY, DOS_SAVE);
    static final TextKey DOS_STATUS = TextKey.of("jsc.autodeck.dos.status", "Layer %s   Snap   Ortho");
    /* The layers drawn above the one worked on, which the view leaves out. */
    static final TextKey DOS_HIDDEN = TextKey.of("jsc.autodeck.dos.hidden", "   Hidden above: %s");
    static final TextKey DOS_INQUIRY = TextKey.of("jsc.autodeck.dos.inquiry_said", "%s blocks, %s x %s x %s");
    static final TextKey DOS_UNSAVED = TextKey.of("jsc.autodeck.dos.unsaved",
            "The drawing has changes: SAVE them, or press Esc again to leave");
    static final TextKey MENU_FILE = TextKey.of("jsc.autodeck.ui.menu.file", "File");
    static final TextKey MENU_EDIT = TextKey.of("jsc.autodeck.ui.menu.edit", "Edit");
    static final TextKey MENU_VIEW = TextKey.of("jsc.autodeck.ui.menu.view", "View");
    static final TextKey MENU_DRAW = TextKey.of("jsc.autodeck.ui.menu.draw", "Draw");
    static final TextKey MENU_MODIFY = TextKey.of("jsc.autodeck.ui.menu.modify", "Modify");
    static final TextKey MENU_PROJECT = TextKey.of("jsc.autodeck.ui.menu.project", "Project");
    static final TextKey MENU_HELP = TextKey.of("jsc.autodeck.ui.menu.help", "Help");
    static final TextKey UNDO = TextKey.of("jsc.autodeck.ui.undo", "Undo");

    private AutodeckTexts() {
    }
}
