/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;

/** The colours of what Visual Paradox draws, the same on every system: the window round them is the system's. */
@PaletteHolder
final class ParadoxPalette {

    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "app/visual_paradox",
            new Colours(0xFFFBFCFD, 0xFFC4CDD8, 0xFFFFFFFF, 0xFF1A1C20, 0xFF5A6472, 0x22000000, 0x38203038, 0xFFC4CDD8,
                    0xFF2F6FB0, 0xFF8A5AB0, 0xFF4A7A5A, 0xFFC8682A, 0xFF5A4A9A, 0xFFF0EEF8, 0xFFFDF0E4, 0xFF8A4A1A,
                    0xFF6A7A90, 0xFFB06A20, 0xFF9AA4B2, 0xFF2F9E4F, 0xFFD08A1A, 0xFFD0402C, 0xFFE8F6EC, 0xFFFBE9E6,
                    0xFFFFF4E8, 0xFF8AB8E0, 0xFFD0E4F8, 0xFFDFE5EC, 0xFFF1F4F8, 0xFF2A8AE8, 0xFFE0682A, 0xFFC8402C,
                    0xFFD0A01A, 0xFFFFF4C4, 0xFFD8C46A, 0xFF5A4A1A));
    private static final Palette<Kinds> KINDS = Palettes.declare(JsComputers.MODID, "app/visual_paradox_kinds",
            new Kinds(0xFFC8682A, 0xFF1A8A8A, 0xFFB0483A, 0xFF4A7A3A, 0xFF5A6472, 0xFF8A6A1A, 0xFF2F6FB0, 0xFF8A5AB0,
                    0xFF4A7A5A, 0xFFEEF2F8, 0xFF8A9AB0, 0xFF5A6A80, 0xFFF4F8FC, 0xFFB0C4D8, 0xFF5A7A9A, 0xFFE8ECE4,
                    0xFFDCEAF0, 0xFF1A7A8A, 0xFFA8B8A0, 0xFFE0F2E4, 0xFF2A5AB8, 0xFF1A8A7A, 0xFFA0502A, 0xFFEAF4E8));
    private static final Palette<Cabinet> CABINET = Palettes.declare(JsComputers.MODID, "app/visual_paradox_rack",
            new Cabinet(0xFF2A2F38, 0xFF14181E, 0xFFE8F4EC, 0xFFD4E8DA, 0xFF4A5668, 0xFF3A6A86, 0xFF5A4A78, 0xFF6A5A3A,
                    0xFFFFFFFF, 0xFFC8D2DE, 0xFF5AFF8A, 0xFF1A5A34, 0xFF3A7A54, 0xFF5A7A9A));
    private static final Palette<Wires> WIRES = Palettes.declare(JsComputers.MODID, "app/visual_paradox_wires",
            new Wires(0xFFD08A1A, 0xFF2A7AD0, 0xFF6A7A90, 0xFF7A5AB0, 0xFF1A8A8A, 0xFFA0602A, 0xFFFDEEEC,
                    0xFFEAF6EE));

    private ParadoxPalette() {
    }

    static Wires wires() {
        return WIRES.get();
    }

    static Colours get() {
        return PALETTE.get();
    }

    static Kinds kinds() {
        return KINDS.get();
    }

    static Cabinet cabinet() {
        return CABINET.get();
    }

    /**
     * @param canvas    the ground a drawing is on
     * @param dot       the dots on it
     * @param paper     the ground of a shape
     * @param ink       words on a shape
     * @param dim       quiet words on it
     * @param shade     what a shape throws on the canvas
     * @param veil      what the window is under while something is asked
     * @param rule      a thin line on the canvas
     * @param step      a machine's step
     * @param free      a free step
     * @param store     a store
     * @param goal      a goal
     * @param plan      a plan used as a step
     * @param planSoft  its foot
     * @param goalSoft  the foot of a goal read from a table
     * @param goalInk   the words on that
     * @param flow      a line things go along
     * @param liquid    one a liquid goes along
     * @param quiet     one nothing goes along
     * @param good      what goes well
     * @param warn      what wants a look
     * @param bad       what holds the rest back
     * @param goodSoft  the ground of words on the first
     * @param badSoft   and on the last
     * @param told      the ground of what is told of a goal
     * @param idle      the bar of a machine that is not busy
     * @param area      the ground under a graph
     * @param track     a bar's empty part
     * @param foot      a step's foot
     * @param picked    round what is picked
     * @param tab       the tab in front
     * @param act       the tools that touch the network
     * @param bolt      the sign of energy
     * @param note      a note's paper
     * @param noteLine  its edge
     * @param noteInk   its words
     */
    record Colours(int canvas, int dot, int paper, int ink, int dim, int shade, int veil, int rule, int step, int free,
                   int store, int goal, int plan, int planSoft, int goalSoft, int goalInk, int flow, int liquid,
                   int quiet, int good, int warn, int bad, int goodSoft, int badSoft, int told, int idle, int area,
                   int track, int foot, int picked, int tab, int act, int bolt, int note, int noteLine, int noteInk) {
    }

    /**
     * The colours of the other kinds of drawing.
     *
     * @param data      a drawing of tables
     * @param network   of a network
     * @param when      of automation, and what sets it going
     * @param classes   of classes
     * @param there     what is read from what there is
     * @param tell      what is told in the Messenger
     * @param blue      the heads of tables, one after the other
     * @param violet    the same
     * @param green     the same
     * @param box       a group of machines
     * @param boxLine   its edge
     * @param boxInk    its name
     * @param area      a part of a drawing of tables
     * @param areaLine  its edge
     * @param areaInk   its name
     * @param head      a class' head
     * @param iface     an interface's
     * @param ifaceInk  its edge and what it is called
     * @param rule      the line between a class' parts
     * @param added     a row the server has not
     * @param word      a word of a language
     * @param type      a type's name
     * @param number    a number
     * @param yours     the ground of what the player wrote
     */
    record Kinds(int data, int network, int when, int classes, int there, int tell, int blue, int violet, int green,
                 int box, int boxLine, int boxInk, int area, int areaLine, int areaInk, int head, int iface,
                 int ifaceInk, int rule, int added, int word, int type, int number, int yours) {
    }

    /**
     * The cables of a network, as its drawing shows them.
     *
     * @param fibre    light in glass
     * @param backbone the copper that joins the large machines
     * @param access   what the small computers hang from
     * @param hpc      a supercomputer's
     * @param far      the long distance's, from network to network
     * @param crafting a crafting computer's own
     * @param fallen   the ground of a box that is off
     * @param help     the ground of what would help
     */
    record Wires(int fibre, int backbone, int access, int hpc, int far, int crafting, int fallen, int help) {
    }

    /**
     * A rack's.
     *
     * @param body    its frame
     * @param hole    an empty row, and its edge
     * @param planned the frame of one that is only drawn
     * @param gap     an empty row of it
     * @param server  a server
     * @param cooling a unit that cools
     * @param network one that joins it to the network
     * @param power   one that keeps it on
     * @param ink     a unit's name
     * @param watts   what it draws
     * @param lamp    its lamp
     * @param leaf    the name of one that is only drawn
     * @param leafDim what that would draw
     * @param rows    the bar of the rows taken
     */
    record Cabinet(int body, int hole, int planned, int gap, int server, int cooling, int network, int power, int ink,
                   int watts, int lamp, int leaf, int leafDim, int rows) {
    }
}
