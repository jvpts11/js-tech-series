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

/** What the Seismic Viewer says. */
@TextHolder
final class SeismicViewerTexts {

    static final TextKey TITLE = TextKey.of("jsc.seismic_viewer.title", "Seismic Viewer");
    static final TextKey TITLE_OF = TextKey.of("jsc.seismic_viewer.title_of", "Seismic Viewer: %s");
    static final TextKey VOLUME = TextKey.of("jsc.seismic_viewer.tab.volume", "Volume");
    static final TextKey SLICES = TextKey.of("jsc.seismic_viewer.tab.slices", "Slices");
    static final TextKey ORES = TextKey.of("jsc.seismic_viewer.tab.ores", "Ores");
    static final TextKey SURVEY = TextKey.of("jsc.seismic_viewer.tab.survey", "Survey");
    static final TextKey SAVE_VIEW = TextKey.of("jsc.seismic_viewer.save_view", "Save view...");
    static final TextKey OPEN_VIEW = TextKey.of("jsc.seismic_viewer.open_view", "Open view...");
    static final TextKey EXPORT_MAP = TextKey.of("jsc.seismic_viewer.export_map", "Export map...");
    static final TextKey VIEWS = TextKey.of("jsc.seismic_viewer.views", "Seismic Viewer views");
    // Opening a station
    static final TextKey OPEN_TITLE = TextKey.of("jsc.seismic_viewer.open_title", "Open a survey station");
    static final TextKey STATION = TextKey.of("jsc.seismic_viewer.station", "Station");
    static final TextKey ADDRESS = TextKey.of("jsc.seismic_viewer.address", "Address");
    static final TextKey SURVEY_COLUMN = TextKey.of("jsc.seismic_viewer.survey_column", "Survey");
    static final TextKey SURVEY_DONE = TextKey.of("jsc.seismic_viewer.survey_done", "%s x %s, day %s");
    static final TextKey SURVEY_IMAGING = TextKey.of("jsc.seismic_viewer.survey_imaging", "%s x %s, imaging");
    static final TextKey SURVEY_RECORDING = TextKey.of("jsc.seismic_viewer.survey_recording", "recording now");
    static final TextKey SURVEY_BY_CALL = TextKey.of("jsc.seismic_viewer.survey_by_call", "%s x %s, by call");
    static final TextKey NONE_YET = TextKey.of("jsc.seismic_viewer.none_yet", "none yet");
    static final TextKey OPEN_NOTE = TextKey.of("jsc.seismic_viewer.open_note",
            "By the name each station was given; its address beside it.");
    static final TextKey NO_STATIONS = TextKey.of("jsc.seismic_viewer.no_stations",
            "No survey station on the network yet.");
    static final TextKey OPEN = TextKey.of("jsc.seismic_viewer.open", "Open");
    static final TextKey CANCEL = TextKey.of("jsc.seismic_viewer.cancel", "Cancel");
    static final TextKey PICK = TextKey.of("jsc.seismic_viewer.pick", "Pick a survey station to open");
    static final TextKey NO_SURVEY = TextKey.of("jsc.seismic_viewer.no_survey",
            "%s has no survey yet: start one in its window.");
    static final TextKey STILL_RECORDING = TextKey.of("jsc.seismic_viewer.still_recording",
            "%s is recording its first survey: open it once it is recorded.");
    static final TextKey OPEN_STATION = TextKey.of("jsc.seismic_viewer.open_station", "Open station...");
    static final TextKey ASKING = TextKey.of("jsc.seismic_viewer.asking", "Asking for the survey of %s");
    // Volume
    static final TextKey FOUND = TextKey.of("jsc.seismic_viewer.found", "Found");
    static final TextKey ABOUT = TextKey.of("jsc.seismic_viewer.about", "~%s");
    static final TextKey DEEPEST = TextKey.of("jsc.seismic_viewer.deepest", "%s at y %s to %s,");
    static final TextKey UNDER_HALF = TextKey.of("jsc.seismic_viewer.under_half", "under the %s half.");
    static final TextKey NORTH_HALF = TextKey.of("jsc.seismic_viewer.north", "north");
    static final TextKey SOUTH_HALF = TextKey.of("jsc.seismic_viewer.south", "south");
    static final TextKey EAST_HALF = TextKey.of("jsc.seismic_viewer.east", "east");
    static final TextKey WEST_HALF = TextKey.of("jsc.seismic_viewer.west", "west");
    static final TextKey FINER = TextKey.of("jsc.seismic_viewer.finer", "Finer grid: more nodes.");
    static final TextKey NOTHING_FOUND = TextKey.of("jsc.seismic_viewer.nothing_found", "No ore in what is imaged.");
    static final TextKey EDGE_X = TextKey.of("jsc.seismic_viewer.edge_x", "x %s");
    static final TextKey EDGE_Y = TextKey.of("jsc.seismic_viewer.edge_y", "y %s");
    static final TextKey EDGE_Z = TextKey.of("jsc.seismic_viewer.edge_z", "z %s");
    static final TextKey NORTH = TextKey.of("jsc.seismic_viewer.compass", "N");
    static final TextKey IMAGING = TextKey.of("jsc.seismic_viewer.imaging", "Imaging");
    static final TextKey TOP_DOWN = TextKey.of("jsc.seismic_viewer.top_down", "top down, a layer at a time");
    static final TextKey PERCENT = TextKey.of("jsc.seismic_viewer.percent", "%s%%");
    static final TextKey LAYER = TextKey.of("jsc.seismic_viewer.layer", "layer y %s");
    static final TextKey OF_LAYERS = TextKey.of("jsc.seismic_viewer.of_layers", "of %s, to y %s");
    static final TextKey NODES_BUSY = TextKey.of("jsc.seismic_viewer.nodes_busy", "%s nodes busy");
    static final TextKey HATCHED = TextKey.of("jsc.seismic_viewer.hatched", "the hatched ground is not known yet");
    static final TextKey IMAGING_STATUS = TextKey.of("jsc.seismic_viewer.imaging_status",
            "Imaging on %s, job %s: layer y %s, %s%%");
    static final TextKey LEFT = TextKey.of("jsc.seismic_viewer.left", "about %s left");
    static final TextKey WAITING = TextKey.of("jsc.seismic_viewer.waiting",
            "Recorded; waiting for a supercomputer enough to image it");
    static final TextKey FILE_STATUS = TextKey.of("jsc.seismic_viewer.file_status", "%s: %s x %s blocks, down to y %s");
    static final TextKey IMAGED_ON = TextKey.of("jsc.seismic_viewer.imaged_on", "Imaged on %s by job %s");
    // Slices
    static final TextKey SIDE_CAPTION = TextKey.of("jsc.seismic_viewer.side_caption", "Side, through z %s");
    static final TextKey ABOVE_CAPTION = TextKey.of("jsc.seismic_viewer.above_caption", "From above, at y %s");
    static final TextKey YELLOW_LINE = TextKey.of("jsc.seismic_viewer.yellow_line", "the yellow line: the side's cut");
    static final TextKey DEPTH = TextKey.of("jsc.seismic_viewer.depth", "Depth");
    static final TextKey SHOW = TextKey.of("jsc.seismic_viewer.show", "Show");
    static final TextKey SLICES_STATUS = TextKey.of("jsc.seismic_viewer.slices_status",
            "x %s to %s, z %s to %s, y %s to %s");
    static final TextKey UNDER_CURSOR = TextKey.of("jsc.seismic_viewer.under_cursor", "x %s  y %s  z %s: %s");
    static final TextKey ORE_SURE = TextKey.of("jsc.seismic_viewer.ore_sure", "%s, sure %s%%");
    static final TextKey AS_FOUND = TextKey.of("jsc.seismic_viewer.as_found", "The world as the survey found it");
    static final TextKey VIEW_FILE = TextKey.of("jsc.seismic_viewer.view_file", "View: %s");
    static final TextKey NOT_KNOWN = TextKey.of("jsc.seismic_viewer.not_known", "not known yet");
    // Ores
    static final TextKey ORE_BODIES = TextKey.of("jsc.seismic_viewer.ore_bodies", "Ore bodies");
    static final TextKey ORE = TextKey.of("jsc.seismic_viewer.ore", "Ore");
    static final TextKey CENTRE = TextKey.of("jsc.seismic_viewer.centre", "Centre (x, y, z)");
    static final TextKey DEPTH_COLUMN = TextKey.of("jsc.seismic_viewer.depth_column", "Depth");
    static final TextKey SPANS = TextKey.of("jsc.seismic_viewer.spans", "Spans");
    static final TextKey BLOCKS = TextKey.of("jsc.seismic_viewer.blocks", "Blocks");
    static final TextKey SURE = TextKey.of("jsc.seismic_viewer.sure", "Sure");
    static final TextKey DEPTH_RANGE = TextKey.of("jsc.seismic_viewer.depth_range", "y %s to %s");
    static final TextKey SPAN = TextKey.of("jsc.seismic_viewer.span", "%s x %s");
    static final TextKey ESTIMATE = TextKey.of("jsc.seismic_viewer.estimate",
            "Blocks are an estimate from the echoes; a finer grid (more nodes) makes it surer.");
    static final TextKey SHOW_IN_VOLUME = TextKey.of("jsc.seismic_viewer.show_in_volume", "Show in the volume");
    static final TextKey MARK_ON_MAP = TextKey.of("jsc.seismic_viewer.mark_on_map", "Mark on the map");
    static final TextKey COPY = TextKey.of("jsc.seismic_viewer.copy", "Copy coordinates");
    static final TextKey BODIES_FOUND = TextKey.of("jsc.seismic_viewer.bodies_found", "%s ore bodies found under %s");
    static final TextKey WORLD_COORDINATES = TextKey.of("jsc.seismic_viewer.world_coordinates",
            "Coordinates are the world's");
    static final TextKey COPIED = TextKey.of("jsc.seismic_viewer.copied", "Copied: %s");
    static final TextKey MARKED = TextKey.of("jsc.seismic_viewer.marked", "Marked on your maps: %s");
    // Survey
    static final TextKey THE_SURVEY = TextKey.of("jsc.seismic_viewer.the_survey", "The survey");
    static final TextKey FACT_STATION = TextKey.of("jsc.seismic_viewer.fact.station", "Station");
    static final TextKey FACT_AREA = TextKey.of("jsc.seismic_viewer.fact.area", "Area");
    static final TextKey FACT_DEPTH = TextKey.of("jsc.seismic_viewer.fact.depth", "Depth");
    static final TextKey FACT_RECORDED = TextKey.of("jsc.seismic_viewer.fact.recorded", "Recorded");
    static final TextKey FACT_GRID = TextKey.of("jsc.seismic_viewer.fact.grid", "Grid");
    static final TextKey FACT_IMAGED = TextKey.of("jsc.seismic_viewer.fact.imaged", "Imaged");
    static final TextKey STATION_AT = TextKey.of("jsc.seismic_viewer.station_at", "%s at %s, %s, %s");
    static final TextKey AREA = TextKey.of("jsc.seismic_viewer.area", "x %s to %s, z %s to %s: %s x %s blocks");
    static final TextKey DEPTH_FROM = TextKey.of("jsc.seismic_viewer.depth_from", "from y %s down to y %s");
    static final TextKey RECORDED = TextKey.of("jsc.seismic_viewer.recorded", "day %s, %s, %s strikes");
    static final TextKey GRID = TextKey.of("jsc.seismic_viewer.grid", "every block (fine), from %s nodes");
    static final TextKey IMAGED_FACT = TextKey.of("jsc.seismic_viewer.imaged_fact", "job %s on %s, %s");
    static final TextKey NOT_IMAGED = TextKey.of("jsc.seismic_viewer.not_imaged", "not yet");
    static final TextKey SAVED_VIEWS = TextKey.of("jsc.seismic_viewer.saved_views", "Saved views");
    static final TextKey VIEW_FILE_COLUMN = TextKey.of("jsc.seismic_viewer.view_file_column", "View file");
    static final TextKey WHAT_IT_SHOWS = TextKey.of("jsc.seismic_viewer.what_it_shows", "What it shows");
    static final TextKey SAVED = TextKey.of("jsc.seismic_viewer.saved", "Saved");
    static final TextKey DAY = TextKey.of("jsc.seismic_viewer.day", "day %s");
    static final TextKey NO_VIEWS = TextKey.of("jsc.seismic_viewer.no_views", "No view saved yet.");
    static final TextKey VIEW_NOTE = TextKey.of("jsc.seismic_viewer.view_note",
            "A view (.svw) keeps the survey it looks at, the camera or the slice, the depth and the ores shown;");
    static final TextKey VIEW_NOTE_2 = TextKey.of("jsc.seismic_viewer.view_note_2",
            "open it on any computer that reaches the survey file. Export map draws the view on a map item.");
    static final TextKey FILE_KEPT = TextKey.of("jsc.seismic_viewer.file_kept", "%s, %s MB, kept by the network");
    static final TextKey SHOWS_SLICE = TextKey.of("jsc.seismic_viewer.shows_slice", "slice y %s, %s");
    static final TextKey SHOWS_VOLUME = TextKey.of("jsc.seismic_viewer.shows_volume", "volume, %s");
    static final TextKey SHOWS_ORES = TextKey.of("jsc.seismic_viewer.shows_ores", "the ore bodies, %s");
    static final TextKey SHOWS_SURVEY = TextKey.of("jsc.seismic_viewer.shows_survey", "the survey's facts");
    static final TextKey EVERY_ORE = TextKey.of("jsc.seismic_viewer.every_ore", "every ore");
    static final TextKey ONLY = TextKey.of("jsc.seismic_viewer.only", "%s only");
    static final TextKey EXPORTED = TextKey.of("jsc.seismic_viewer.exported", "Map sent to the printer: %s");
    static final TextKey NO_PRINTER = TextKey.of("jsc.seismic_viewer.no_printer",
            "The map was not printed");
    static final TextKey VIEW_SAVED = TextKey.of("jsc.seismic_viewer.view_saved", "View saved: %s");
    static final TextKey VIEW_UNREAD = TextKey.of("jsc.seismic_viewer.view_unread", "Not a Seismic Viewer view");
    // Ore names, for the ores the game has; any other is called by its block's name.
    static final TextKey IRON = TextKey.of("jsc.seismic_viewer.ore.iron", "Iron");
    static final TextKey GOLD = TextKey.of("jsc.seismic_viewer.ore.gold", "Gold");
    static final TextKey COPPER = TextKey.of("jsc.seismic_viewer.ore.copper", "Copper");
    static final TextKey COAL = TextKey.of("jsc.seismic_viewer.ore.coal", "Coal");
    static final TextKey REDSTONE = TextKey.of("jsc.seismic_viewer.ore.redstone", "Redstone");
    static final TextKey DIAMOND = TextKey.of("jsc.seismic_viewer.ore.diamond", "Diamond");
    static final TextKey EMERALD = TextKey.of("jsc.seismic_viewer.ore.emerald", "Emerald");
    static final TextKey LAPIS = TextKey.of("jsc.seismic_viewer.ore.lapis", "Lapis");
    static final TextKey QUARTZ = TextKey.of("jsc.seismic_viewer.ore.quartz", "Quartz");
    static final TextKey DEBRIS = TextKey.of("jsc.seismic_viewer.ore.debris", "Ancient debris");

    private SeismicViewerTexts() {
    }
}
