/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui.layout;

import dev.jstech.computers.hardware.CaseBays;
import dev.jstech.computers.hardware.CaseCooling;
import dev.jstech.computers.hardware.FormFactor;
import dev.jstech.computers.hardware.HouseWorkstation;
import dev.jstech.computers.hardware.RigPower;
import dev.jstech.computers.hardware.TowerBoards;
import dev.jstech.core.gui.layout.GuiLayout;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import org.jetbrains.annotations.Nullable;

/**
 * Where everything stands on an assembly screen, which is drawn as the machine: on the left the case seen from its open
 * side, with the board on its tray and every part's seat where that part sits on a real board (the back panel with the
 * supply and the cards' brackets, the socket at the top, the memory beside it, the cards stacked under it, the bays and
 * the disk cage at the front); on the right the machine's front panel, its power button over its readouts; under them
 * the inventory, beside it the service switches and the lamps.
 *
 * <p>The three towers (Personal, Crafting and Cluster Management Computers) share one case, whose bays and supply stand
 * where their era's case has them. A tower that takes a workstation's two-socket board has a second row under the
 * first, for its second processor and four more modules, and its cards and a supply at the foot stand a row lower;
 * the row's seats show only while a two-socket board is in. The Mainframe and the rack server carry four sockets, eight
 * banks and six cards, which
 * no tower board does: their cards stand in two I/O cages of three risers. The server has no front, its drives being the
 * rack's, but a wall of fans. The Mining Computer has no case at all: its risers lie along the rail of its open frame,
 * and its cards are seated on them in the world, never here.
 *
 * <p>Pure: the screens draw from it and the menus seat their slots from it, so the two cannot disagree, and the tests
 * check it without the game.
 */
public final class AssemblyGeometry {

    /** Which case the screen draws. */
    public enum Kind {

        /** The three towers' case. */
        TOWER,

        /** The Mainframe's cabinet. */
        MAINFRAME,

        /** A rack server's chassis. */
        SERVER,

        /**
         * The Mining Computer's open frame (computers/docs/design/teracoin.md): its risers on the rail, the cards
         * standing on those the player seated in the world, and under them the mining board with the supply and the
         * disk at its ends.
         */
        RIG,

        /**
         * A notebook's underside with its bottom cover off (computers/docs/design/computers.md): what is soldered drawn
         * on its board with no seat, a seat for every part that swaps, its battery's seat in its bay along the front.
         */
        NOTEBOOK
    }

    /**
     * What a seat takes. The bridge's is a dotted outline across the cards it links, not a seat of its own. A
     * notebook's battery and a Formwork's expansion cards have seats of their own.
     */
    public enum SeatKind {
        BOARD, CPU, RAM, CARD, PSU, BAY, DISK, COOLER, FAN, RISER, BRIDGE, BATTERY, EXPANSION
    }

    /**
     * The two faces of a case that cools its machine (computers/docs/design/temperature.md): the board with its parts,
     * and the cooling, a cooler seat over every processor and the case's fan seats where its fans go.
     */
    public enum Face {
        BOARD, COOLING
    }

    /**
     * One seat: a part's slot where the part sits.
     *
     * @param kind  what it takes
     * @param index which of its kind it is, from 0: a fan seat's number as its case numbers them, rear, top, front
     * @param x     its left, window-relative
     * @param y     its top, window-relative
     */
    public record Seat(SeatKind kind, int index, int x, int y) {

        /** The face it is on: a cooler's or a fan's seat on the cooling face, every other on the board's. */
        public Face face() {
            return kind == SeatKind.COOLER || kind == SeatKind.FAN ? Face.COOLING : Face.BOARD;
        }
    }

    /** A box on the screen, window-relative. */
    public record Box(int x, int y, int w, int h) {

        /** Whether ({@code px}, {@code py}), window-relative, is inside it. */
        public boolean contains(final int px, final int py) {
            return px >= x && px < x + w && py >= y && py < y + h;
        }
    }

    /** What a part soldered to a notebook's board is. */
    public enum ChipKind {
        PROCESSOR, GRAPHICS, MEMORY, STORAGE
    }

    /** A part soldered to a notebook's board, drawn where it sits, with no seat: hovered, it says it came soldered. */
    public record Chip(ChipKind kind, Box box) {
    }

    /**
     * What a tower seats, as its board lays it: its processors, {@code perRow} a row; its memory, four a row beside
     * them; its expansion slots down the rear, {@code column} a column; its disks down the front; whether its cards
     * take a bridge; and whether a cooler goes over each processor, which a module under its own sink takes none of.
     */
    public record TowerSeats(int processors, int perRow, int memory, int cards, int column, int disks,
                             boolean bridge, boolean coolers) {

        /** The Workstation Computer's: two processors in two rows, eight modules, seven slots in two columns, four
         *  disks. */
        public static final TowerSeats WORKSTATION = new TowerSeats(2, 1, 2 * TOWER_RAM, WIDE_CARDS,
                WIDE_FIRST_COLUMN, WIDE_DISKS, true, true);

        /** A tower's: one processor and its four modules, a second row of both on a two-socket board. */
        public static TowerSeats tower(final boolean secondRow) {
            final int rows = secondRow ? 2 : 1;
            return new TowerSeats(rows, 1, rows * TOWER_RAM, TOWER_CARDS, TOWER_CARDS, TOWER_DISKS, true, true);
        }
    }

    private final Kind kind;
    private final int bays;
    private final boolean supplyAtTop;
    private final boolean secondRow;
    /** How the case cools: its fan seats, and whether it has a cooling face at all. */
    private final CaseCooling cooling;
    private final int readouts;
    private final boolean operations;
    private final int switches;
    private final int width;
    private final int height;
    private final int trayRight;
    private final int dimmX;
    private final int rightX;
    private final int frontX;
    private final int caseRight;
    /* A rack server's drive bays at its front, before its wall of fans; none on any other case. */
    private final int serverBays;
    private final int caseBottom;
    private final int inventoryY;
    /* The rig's risers, none on any other case. */
    private final int risers;
    private final List<Seat> seats;
    private final int bridgeDx;
    /* Whether a tower is the Workstation Computer's, wide as the Mainframe's cabinet. */
    private final boolean wide;
    /* What a tower seats. */
    private final TowerSeats towerSeats;
    /* The pictures its case and board are drawn with, case_<picture>_<age>; null for its kind's own. */
    @Nullable
    private final String picture;
    /* A notebook's underside; null on any other case. */
    @Nullable
    private final NotebookSeats notebook;

    /** Between two seats, a slot and the gap after it. */
    public static final int PITCH = 20;
    /** The top row of seats. */
    public static final int TOP = 32;
    /** The back panel's seats: the supply. */
    public static final int REAR_X = 10;
    /** The board's own seat and the cards' column. */
    public static final int BOARD_X = 32;
    /** The first processor's seat. */
    public static final int CPU_X = 54;
    /** Where the tray, and the board on it, begins. */
    public static final int TRAY_LEFT = 30;
    /** The case's rectangle: its left and top. */
    public static final int CASE_LEFT = 8;
    public static final int CASE_TOP = 30;
    /** The rail of captions over the case, clear of the line under the header. */
    public static final int RAIL_Y = 24;
    /** The header strip: its left, top and the inset of its title. */
    public static final int HEADER_X = 6;
    public static final int HEADER_Y = 6;
    public static final int HEADER_H = 16;
    public static final int TITLE_X = 10;
    public static final int TITLE_Y = 10;
    /** The name well on the header, its top and bottom. */
    public static final int WELL_TOP = 7;
    public static final int WELL_BOTTOM = 21;
    /** The big machines' row of risers. */
    public static final int CAGE_Y = TOP + 2 * PITCH + 10;
    /** The risers of the two cages, three to a cage. */
    public static final int[] CAGE_X = {36, 56, 76, 110, 130, 150};
    /**
     * An AI Server's case pictures, and the seats of its GPU baseboard where a server's cages stand: two groups of
     * four, the link chips between them, as an HGX's (computers/docs/design/ai.md).
     */
    public static final String AI_SERVER = "ai_server";
    /* A Subframe's case pictures, whose back has a bay for a second supply. */
    private static final String SUBFRAME = "subframe";
    public static final int[] BASEBOARD_X = {42, 63, 138, 159};
    public static final int[] BASEBOARD_Y = {86, 109};
    /** The front panel's width, its power button's height and a readout's. */
    public static final int RIGHT_W = 72;
    public static final int POWER_Y = 26;
    public static final int POWER_H = 16;
    public static final int READOUT_H = 18;
    public static final int READOUT_PITCH = 20;
    /** The operations strip under the Mainframe's case. */
    public static final int OPERATIONS_H = 18;
    /** The service panel beside the inventory. */
    public static final int SERVICE_X = 176;
    public static final int SWITCH_H = 13;
    public static final int LAMPS_H = 20;
    /** The inventory's left. */
    public static final int INVENTORY_X = 8;
    /** Where a card's picture lies along its slot, from the seat: right of it, its bottom the slot's. */
    public static final int CARD_DX = 18;
    public static final int CARD_DY = -3;
    public static final int CARD_W = 52;
    public static final int CARD_H = 20;
    /** A card's bracket on the back panel. */
    public static final int BRACKET_X = 10;
    public static final int BRACKET_W = 18;
    public static final int BRACKET_H = 13;
    /**
     * Where a tower's bridge runs along its cards, from their seats' left, near their far end as the real ones clip on:
     * nearer on the Vintage's short PCI cards. Half a seat's width centres the bridge's seat on the bridge.
     */
    public static final int BRIDGE_DX = 100;
    public static final int VINTAGE_BRIDGE_DX = 88;
    public static final int BRIDGE_W = 5;
    private static final int SEAT_HALF = 8;
    /*
     * The Workstation Computer's tower: its seven slots in two columns, four and three, the second right of the first
     * one's cards; its bridge between the columns, on the first one's card ends; its four disks down the front.
     */
    private static final int WIDE_FIRST_COLUMN = 4;
    private static final int WIDE_CARDS = 7;
    private static final int WIDE_COLUMN_DX = 80;
    private static final int WIDE_BRIDGE_DX = 68;
    private static final int WIDE_DISKS = 4;
    private static final String WORKSTATION_PICTURE = "workstation";

    private static final int TOWER_W = 268;
    private static final int BIG_W = 292;
    private static final int TOWER_TRAY_RIGHT = 159;
    private static final int BIG_TRAY_RIGHT = 183;
    private static final int TOWER_DIMM_X = 78;
    private static final int BIG_DIMM_X = 100;
    private static final int TOWER_RIGHT_X = 188;
    private static final int BIG_RIGHT_X = 212;
    private static final int TOWER_RAM = 4;
    private static final int TOWER_CARDS = 4;
    private static final int TOWER_DISKS = 2;
    private static final int BIG_CPUS = 4;
    private static final int SUBFRAME_CPUS = 2;
    private static final int BIG_RAM = 8;
    private static final int BIG_CARDS = 6;
    private static final int MAINFRAME_DISKS = 4;
    /** The rack server's wall of fans, five high. */
    private static final int SERVER_FANS = 5;
    /* A server's drive bays stand five to a strip, as a rack's front has five to a rack unit; a strip's width. */
    private static final int RACK_BAYS_A_STRIP = 5;
    private static final int BAY_STRIP_W = 22;
    /** The tabs of the case's two faces under the lamps: their height and the gap between them. */
    private static final int TAB_H = 13;
    private static final int TAB_GAP = 2;
    /*
     * The rig's open frame: where it ends, its risers' seats, the row of the board's with the disk at its end, the
     * supplies' on the lowest deck, and the gap down to the inventory.
     */
    private static final int RIG_TRAY_RIGHT = 157;
    private static final Box RIG_FRAME = new Box(6, 26, 176, 128);
    private static final int RIG_CASE_BOTTOM = 154;
    private static final int RIG_RISER_Y = 57;
    private static final int RIG_ROW = 96;
    private static final int RIG_BOARD_X = 21;
    private static final int RIG_CPU_X = 48;
    private static final int RIG_DIMM_X = 79;
    private static final int RIG_DISK_X = 157;
    /* The supplies' places on the lowest deck: the first's seat, and from one place to the next. */
    private static final int RIG_PSU_X = 14;
    private static final int RIG_PSU_Y = 125;
    private static final int RIG_PSU_PITCH = 42;
    private static final int RIG_RAM = 2;
    private static final int RIG_INVENTORY_GAP = 10;
    /* The hint under the rig's readouts: its top, its lines and their pitch. */
    private static final int RIG_HINT_TOP = 129;
    private static final int RIG_HINT_LINES = 4;
    private static final int RIG_HINT_PITCH = 8;
    private static final int RIG_HINT_CHARS = 16;
    /*
     * A notebook's underside: where its case ends; the top row of its board, the SO-DIMMs, the M.2 sticks that fit
     * and the Wi-Fi card from where the processor (and a graphics chip of its own) leave room, each group a little
     * apart; the low row of the sticks that do not fit and the caddies, which stand from the right; a Formwork's bays
     * down its two sides; the battery in its bay along the front; where the board ends; the caption's length.
     */
    private static final int NOTEBOOK_CASE_BOTTOM = 150;
    private static final int NOTEBOOK_TOP_ROW = 44;
    private static final int NOTEBOOK_LOW_ROW = 84;
    private static final int NOTEBOOK_ROW_START = 84;
    private static final int NOTEBOOK_ROW_START_GRAPHICS = 100;
    private static final int NOTEBOOK_GROUP_GAP = 4;
    private static final int NOTEBOOK_CADDY_X = 146;
    private static final int NOTEBOOK_CADDY_PITCH = 26;
    private static final int[] NOTEBOOK_BAY_X = {16, 16, 158, 158};
    private static final int[] NOTEBOOK_BAY_Y = {84, 102, 84, 102};
    private static final int NOTEBOOK_BATTERY_X = 87;
    private static final int NOTEBOOK_BATTERY_Y = 126;
    private static final int NOTEBOOK_BOARD_RIGHT = 174;
    private static final int NOTEBOOK_CAPTION_CHARS = 36;
    private static final int SEAT = 16;
    /*
     * Where a notebook's soldered parts lie: the processor under its heat pipe, a graphics chip of its own beside it,
     * the memory's four chips in a row under them, the storage's two beneath those.
     */
    private static final Box NOTEBOOK_PROCESSOR = new Box(54, 44, 16, 16);
    private static final Box NOTEBOOK_GRAPHICS = new Box(78, 46, 12, 12);
    private static final Box NOTEBOOK_MEMORY = new Box(44, 70, 38, 5);
    private static final Box NOTEBOOK_STORAGE = new Box(44, 82, 22, 7);

    /**
     * @param kind        which case
     * @param bays        its 5.25-inch bays (the towers only)
     * @param supplyAtTop whether its supply sits at the top of the back panel, as in the old towers
     * @param secondRow   whether a tower seats a second processor and four more modules under the first row
     * @param cooling     how its case cools: a cooling face, with a cooler over every processor and its fan seats, for
     *                    any but {@link CaseCooling#NONE}
     * @param readouts    how many readouts its front panel shows, on the face that shows the most
     */
    public AssemblyGeometry(final Kind kind, final int bays, final boolean supplyAtTop, final boolean secondRow,
                            final CaseCooling cooling, final int readouts) {
        this(kind, bays, supplyAtTop, secondRow, cooling, readouts, kind == Kind.MAINFRAME, 0, BRIDGE_DX, false);
    }

    /*
     * As the public one, with or without the operations strip under the case, which only a Mainframe's cabinet has,
     * with the risers of a rig, with a tower's bridge {@code bridgeDx} along its cards, and {@code wide} for the
     * Workstation Computer's tower.
     */
    private AssemblyGeometry(final Kind kind, final int bays, final boolean supplyAtTop, final boolean secondRow,
                             final CaseCooling cooling, final int readouts, final boolean operations,
                             final int risers, final int bridgeDx, final boolean wide) {
        this(kind, bays, supplyAtTop, secondRow, cooling, readouts, operations, risers, bridgeDx, wide,
                wide ? TowerSeats.WORKSTATION : TowerSeats.tower(secondRow), wide ? WORKSTATION_PICTURE : null, null);
    }

    /*
     * As the one above, a tower seating {@code towerSeats}, its case and board drawn with {@code picture}'s, or a
     * notebook's underside showing {@code notebook}.
     */
    private AssemblyGeometry(final Kind kind, final int bays, final boolean supplyAtTop, final boolean secondRow,
                             final CaseCooling cooling, final int readouts, final boolean operations,
                             final int risers, final int bridgeDx, final boolean wide, final TowerSeats towerSeats,
                             @Nullable final String picture, @Nullable final NotebookSeats notebook) {
        this(kind, bays, supplyAtTop, secondRow, cooling, readouts, operations, risers, bridgeDx, wide, towerSeats,
                picture, notebook, 0);
    }

    /* As the one above, a rack server with {@code serverBays} drive bays at its front, before its wall of fans. */
    private AssemblyGeometry(final Kind kind, final int bays, final boolean supplyAtTop, final boolean secondRow,
                             final CaseCooling cooling, final int readouts, final boolean operations,
                             final int risers, final int bridgeDx, final boolean wide, final TowerSeats towerSeats,
                             @Nullable final String picture, @Nullable final NotebookSeats notebook,
                             final int serverBays) {
        this.kind = kind;
        this.serverBays = kind == Kind.SERVER ? Math.max(0, serverBays) : 0;
        this.towerSeats = towerSeats;
        this.picture = picture;
        this.notebook = kind == Kind.NOTEBOOK ? Objects.requireNonNull(notebook, "a notebook's seats") : null;
        this.bridgeDx = bridgeDx;
        this.wide = kind == Kind.TOWER && wide;
        this.bays = kind == Kind.TOWER ? bays : 0;
        this.supplyAtTop = kind == Kind.TOWER && supplyAtTop;
        this.secondRow = kind == Kind.TOWER && secondRow;
        // A server is cooled by its rack and a rig stands open in the air: neither has a cooling face; nor has a
        // notebook, whose fan is built in.
        this.cooling = kind == Kind.SERVER || kind == Kind.RIG || kind == Kind.NOTEBOOK ? CaseCooling.NONE : cooling;
        this.readouts = readouts;
        this.operations = kind == Kind.MAINFRAME && operations;
        this.risers = kind == Kind.RIG ? risers : 0;
        // A server has no switches of its own: it is switched on and off in its rack.
        this.switches = kind == Kind.SERVER ? 0 : 2;
        final boolean tower = kind == Kind.TOWER;
        // A wide tower takes the Mainframe's widths, keeping a tower's seats down its back and its front.
        final boolean narrow = (tower || kind == Kind.RIG || kind == Kind.NOTEBOOK) && !this.wide;
        // A server's bays stand in strips of five at its front, each strip widening the case and the screen.
        final int strips = bayStrips();
        this.width = (narrow ? TOWER_W : BIG_W) + strips * BAY_STRIP_W;
        this.trayRight = kind == Kind.RIG ? RIG_TRAY_RIGHT : narrow ? TOWER_TRAY_RIGHT : BIG_TRAY_RIGHT;
        this.dimmX = kind == Kind.RIG ? RIG_DIMM_X : narrow ? TOWER_DIMM_X : BIG_DIMM_X;
        this.rightX = (narrow ? TOWER_RIGHT_X : BIG_RIGHT_X) + strips * BAY_STRIP_W;
        this.frontX = trayRight + 2;
        this.caseRight = frontX + 21 + strips * BAY_STRIP_W;
        final List<Seat> board = seatMap();
        int bottom = 0;
        for (final Seat seat : board) {
            bottom = Math.max(bottom, seat.y() + (seat.kind() == SeatKind.CARD && !tower ? 22 : 18));
        }
        if (kind == Kind.SERVER) {
            bottom = Math.max(bottom, TOP + (SERVER_FANS - 1) * PITCH + 18);
        }
        this.caseBottom = kind == Kind.RIG ? RIG_CASE_BOTTOM : kind == Kind.NOTEBOOK ? NOTEBOOK_CASE_BOTTOM
                : bottom + 8;
        board.addAll(coolingSeats(board));
        this.seats = Collections.unmodifiableList(board);
        final int rightBottom = POWER_Y + POWER_H + 4 + readouts * READOUT_PITCH;
        this.inventoryY = kind == Kind.RIG ? caseBottom + RIG_INVENTORY_GAP
                : Math.max(caseBottom + (operations ? OPERATIONS_H + 2 : 0) + 6, rightBottom + 6);
        this.height = inventoryY + 84;
    }

    /**
     * A tower's geometry for its era's case, cooling as {@code cooling} says: its bays, its supply at the top of the
     * back panel in the towers up to the Transition's, at the foot in the newer ones, and the second row of a tower
     * that takes {@code boards} when one of them is a workstation's ({@link TowerBoards#secondRow}).
     */
    public static AssemblyGeometry tower(final Era era, final Set<FormFactor> boards, final CaseCooling cooling,
                                         final int readouts) {
        return new AssemblyGeometry(Kind.TOWER, CaseBays.of(era), era.isAtMost(HardwareEra.TRANSITION),
                TowerBoards.secondRow(boards), cooling, readouts, false, 0,
                era.isAtMost(HardwareEra.VINTAGE) ? VINTAGE_BRIDGE_DX : BRIDGE_DX, false);
    }

    /**
     * One of Sun's workstations, in the Workstation Computer's width with its own case and board pictures: its board's
     * seats, the processors in rows (the SPARKstation 20's four modules two by two), the memory four a row, the slots
     * down the rear, the disks down the front under the bays its front shows, its supply at the top of the back. Its
     * cards take no bridge, and its processors no cooler: a module cools under its own sink, a soldered chip as its
     * board was built.
     */
    public static AssemblyGeometry house(final HouseWorkstation machine, final CaseCooling cooling,
                                         final int readouts) {
        final TowerSeats seats = new TowerSeats(machine.processors(), machine.perRow(), machine.memory(),
                machine.cards(), machine.cards(), machine.disks(), false, false);
        return new AssemblyGeometry(Kind.TOWER, machine.bays().size(), true, machine.processorRows() > 1, cooling,
                readouts, false, 0, WIDE_BRIDGE_DX, true, seats, machine.model(), null);
    }

    /**
     * A notebook's underside, in a tower's width: its seats as {@code seats} has them, no cooling face, since its fan
     * is built in, and two switches, auto start and its lid.
     */
    public static AssemblyGeometry notebook(final NotebookSeats seats, final int readouts) {
        return new AssemblyGeometry(Kind.NOTEBOOK, 0, false, false, CaseCooling.NONE, readouts, false, 0, BRIDGE_DX,
                false, TowerSeats.tower(false), null, seats);
    }

    /** A notebook's underside, or null on any other case. */
    @Nullable
    public NotebookSeats notebook() {
        return notebook;
    }

    /**
     * What is soldered to a notebook's board, where it lies: its processor always, a graphics chip of its own, its
     * memory and its storage when they are soldered; none on any other case.
     */
    public List<Chip> notebookChips() {
        if (notebook == null) {
            return List.of();
        }
        final List<Chip> out = new ArrayList<>();
        out.add(new Chip(ChipKind.PROCESSOR, NOTEBOOK_PROCESSOR));
        if (notebook.discreteGraphics()) {
            out.add(new Chip(ChipKind.GRAPHICS, NOTEBOOK_GRAPHICS));
        }
        if (notebook.solderedMemory()) {
            out.add(new Chip(ChipKind.MEMORY, NOTEBOOK_MEMORY));
        }
        if (notebook.solderedStorage()) {
            out.add(new Chip(ChipKind.STORAGE, NOTEBOOK_STORAGE));
        }
        return out;
    }

    /**
     * The Workstation Computer's tower for its era: the towers' back panel and front, its bays and its supply where
     * the era's towers have them, in the Mainframe's width; the two processors in two rows, each with its four
     * modules; seven slots in two columns, four and three; four disks down the front.
     */
    public static AssemblyGeometry workstation(final Era era, final CaseCooling cooling, final int readouts) {
        return new AssemblyGeometry(Kind.TOWER, CaseBays.workstation(era), era.isAtMost(HardwareEra.TRANSITION), true,
                cooling, readouts, false, 0, WIDE_BRIDGE_DX, true);
    }

    /** The Mainframe's geometry: its cabinet cools as {@link CaseCooling#MAINFRAME}, a cooler over each socket. */
    public static AssemblyGeometry mainframe(final int readouts) {
        return new AssemblyGeometry(Kind.MAINFRAME, 0, false, false, CaseCooling.MAINFRAME, readouts);
    }

    /**
     * A maker's own Mainframe: the Mainframe's geometry, its case and board drawn with {@code picture}'s, its cabinet's
     * own (computers/docs/design/computers.md).
     */
    public static AssemblyGeometry mainframe(final int readouts, final String picture) {
        return new AssemblyGeometry(Kind.MAINFRAME, 0, false, false, CaseCooling.MAINFRAME, readouts, true, 0,
                BRIDGE_DX, false, TowerSeats.tower(false), picture, null);
    }

    /**
     * A Subframe's geometry (computers/docs/design/computers.md): the Mainframe's, drawn with its own pictures, its two
     * sockets in one row and a bay for its second supply over the first's.
     */
    public static AssemblyGeometry subframe(final int readouts) {
        return new AssemblyGeometry(Kind.MAINFRAME, 0, false, false, CaseCooling.MAINFRAME, readouts, true, 0,
                BRIDGE_DX, false, TowerSeats.tower(false), SUBFRAME, null);
    }

    /**
     * The WAN Gateway Computer's geometry: the Mainframe's cabinet, the same board in it and the same cooling, with no
     * operations strip, since a gateway runs no Operations of its own.
     */
    public static AssemblyGeometry wanGateway(final int readouts) {
        return new AssemblyGeometry(Kind.MAINFRAME, 0, false, false, CaseCooling.MAINFRAME, readouts, false, 0,
                BRIDGE_DX, false);
    }

    /** A rack server's geometry: its rack cools it, so it has no cooling face. */
    public static AssemblyGeometry server(final int readouts) {
        return server(readouts, 0);
    }

    /**
     * A rack server's geometry with {@code bays} drive bays at its front, before its wall of fans, five to a strip: the
     * drives it carries in its item, which go into the bays of the rack or tank it is mounted in.
     */
    public static AssemblyGeometry server(final int readouts, final int bays) {
        return new AssemblyGeometry(Kind.SERVER, 0, false, false, CaseCooling.NONE, readouts, false, 0, BRIDGE_DX,
                false, TowerSeats.tower(false), null, null, bays);
    }

    /**
     * An AI Server's geometry: a rack server's, drawn with its own pictures, its eight cards seated on its GPU
     * baseboard where a server's two cages stand, and its {@code bays} front bays, the last its media slot.
     */
    public static AssemblyGeometry aiServer(final int readouts, final int bays) {
        return new AssemblyGeometry(Kind.SERVER, 0, false, false, CaseCooling.NONE, readouts, false, 0, BRIDGE_DX,
                false, TowerSeats.tower(false), AI_SERVER, null, bays);
    }

    /** Whether its cards sit on an AI Server's GPU baseboard rather than on risers. */
    public boolean baseboard() {
        return AI_SERVER.equals(picture);
    }

    /**
     * A Mining Computer's geometry: its open frame with {@code risers} risers on the rail (four, six or eight, as its
     * era's), no cooling face, since it stands open in the air, and two switches, auto start and mine at start.
     */
    public static AssemblyGeometry rig(final int risers, final int readouts) {
        return new AssemblyGeometry(Kind.RIG, 0, false, false, CaseCooling.NONE, readouts, false, risers, BRIDGE_DX,
                false);
    }

    /** The rig's risers: none on any other case. */
    public int risers() {
        return risers;
    }

    /** The rig's frame, with its three decks: the cards on their risers, the board, and the supplies. */
    public Box rigFrame() {
        return RIG_FRAME;
    }

    /** The place of the rig's supply {@code index} on the lowest deck, from its colour's stripe to its watts. */
    public Box rigSupply(final int index) {
        return new Box(RIG_PSU_X - 3 + index * RIG_PSU_PITCH, RIG_PSU_Y - 3, RIG_PSU_PITCH - 2, 29);
    }

    /** The left of the seat of riser {@code index}: the risers at even steps about the frame's middle. */
    public int riserX(final int index) {
        final double pitch = risers > 6 ? 20.6 : risers > 4 ? 27.0 : 34.0;
        return (int) (RIG_FRAME.x() + RIG_FRAME.w() / 2.0 - (risers - 1) * pitch / 2.0 - 9 + index * pitch) + 1;
    }

    /** Where line {@code line} of the hint under the rig's readouts goes, from 0: its left is the readouts'. */
    public int hintY(final int line) {
        return RIG_HINT_TOP + line * RIG_HINT_PITCH;
    }

    /** How many lines the hint under the rig's readouts has room for. */
    public int hintLines() {
        return RIG_HINT_LINES;
    }

    /** Whether the case has a cooling face, and the tabs to turn to it. */
    public boolean cooled() {
        return !cooling.equals(CaseCooling.NONE);
    }

    /** How the case cools. */
    public CaseCooling cooling() {
        return cooling;
    }

    public Kind kind() {
        return kind;
    }

    /** Where a tower's bridge runs along its cards, from their seats' left. */
    public int bridgeDx() {
        return bridgeDx;
    }

    /** Whether this is the Workstation Computer's wide tower, whose case has pictures of its own. */
    public boolean wide() {
        return wide;
    }

    /**
     * The pictures its case and board are drawn with, {@code case_<picture>_<age>}: the Workstation Computer's, or one
     * of Sun's workstations by its model; null for its kind's own.
     */
    @Nullable
    public String picture() {
        return picture;
    }

    /** The screen's width and height. */
    public int width() {
        return width;
    }

    public int height() {
        return height;
    }

    /** The case's 5.25-inch bays. */
    public int bays() {
        return bays;
    }

    /** Whether the case seats a second row, for a two-socket workstation board. */
    public boolean secondRow() {
        return secondRow;
    }

    /**
     * Whether {@code seat} is one of the second row's, which shows only while a board with two rows of sockets is in:
     * the processors past the first row, their modules, and the coolers over them. A board that seats two processors
     * side by side has both in its first row.
     */
    public boolean inSecondRow(final Seat seat) {
        return secondRow && ((seat.kind() == SeatKind.CPU || seat.kind() == SeatKind.COOLER)
                && seat.index() >= towerSeats.perRow()
                || seat.kind() == SeatKind.RAM && seat.index() >= TOWER_RAM);
    }

    /** Every seat, in the order the machine's slots run: the board's face's first, then the cooling face's. */
    public List<Seat> seats() {
        return seats;
    }

    /** The seats of one face, in order. */
    public List<Seat> seats(final Face face) {
        final List<Seat> out = new ArrayList<>();
        for (final Seat seat : seats) {
            if (seat.face() == face) {
                out.add(seat);
            }
        }
        return out;
    }

    /**
     * The seat of {@code face} under a point, window-relative, on a machine with no board in it, or null. Every seat
     * is drawn then, dimmed, where its part will go, but those of a second row, which wait for a board that has one,
     * and the bridge's, which is drawn across the cards it links.
     */
    @Nullable
    public Seat seatBeforeABoard(final Face face, final int px, final int py) {
        for (final Seat seat : seats) {
            if (seat.face() == face && seat.kind() != SeatKind.BRIDGE && !inSecondRow(seat)
                    && new Box(seat.x(), seat.y(), SEAT, SEAT).contains(px, py)) {
                return seat;
            }
        }
        return null;
    }

    /** Where the case's fan seat {@code seat} stands: at the rear, on the top or at the front. */
    public CaseCooling.Side fanSide(final int seat) {
        return cooling.side(seat);
    }

    /** The tab that turns the screen to {@code face}, under the lamps; only a case that cools has them. */
    public Box tab(final Face face) {
        final Box lamps = lamps();
        final int half = (lamps.w() - TAB_GAP) / 2;
        return new Box(lamps.x() + (face == Face.BOARD ? 0 : half + TAB_GAP), lamps.y() + LAMPS_H + 5, half, TAB_H);
    }

    /** Where the cooling face's caption of its top fan seats goes: over the first of them; none for a case without. */
    public int topCaptionX() {
        for (final Seat seat : seats(SeatKind.FAN)) {
            if (cooling.side(seat.index()) == CaseCooling.Side.TOP) {
                return seat.x();
            }
        }
        return -1;
    }

    /** The seats of one kind, in order. */
    public List<Seat> seats(final SeatKind of) {
        final List<Seat> out = new ArrayList<>();
        for (final Seat seat : seats) {
            if (seat.kind() == of) {
                out.add(seat);
            }
        }
        return out;
    }

    /** The one seat of that kind (the board's or the supply's). */
    public Seat seat(final SeatKind of) {
        return seats(of).getFirst();
    }

    /** The case's rectangle, which its pictures cover. */
    public Box caseBox() {
        return new Box(CASE_LEFT, CASE_TOP, caseRight - CASE_LEFT, caseBottom - CASE_TOP);
    }

    /** Where the tray ends and the front strip begins. */
    public int trayRight() {
        return trayRight;
    }

    /** The front strip's seats' left. */
    public int frontX() {
        return frontX;
    }

    /** Where the memory's caption goes on the rail. */
    public int dimmX() {
        return dimmX;
    }

    /** A rack server's drive bays at its front; none on any other case. */
    public int serverBays() {
        return serverBays;
    }

    /** The part of the case its picture covers: the whole case but a server's strips of drive bays. */
    public Box pictureBox() {
        final Box whole = caseBox();
        return new Box(whole.x(), whole.y(), whole.w() - bayStrips() * BAY_STRIP_W, whole.h());
    }

    /** A server's strips of drive bays at the case's front edge, drawn on their own; null on a case without. */
    public @Nullable Box bayStripsBox() {
        final Box picture = pictureBox();
        return bayStrips() == 0 ? null
                : new Box(picture.x() + picture.w(), picture.y(), bayStrips() * BAY_STRIP_W, picture.h());
    }

    /** Where a rack server's first strip of drive bays stands: past its wall of fans. */
    public int serverDrivesX() {
        return frontX + BAY_STRIP_W;
    }

    /** Whether the case has a front with drives: every machine but the rack server and the open rig. */
    public boolean hasFront() {
        return kind != Kind.SERVER && kind != Kind.RIG && kind != Kind.NOTEBOOK;
    }

    /** Where the board's bus is printed: between the first two slots of a tower, over the cages otherwise. */
    public int busX() {
        return kind == Kind.TOWER ? BOARD_X + 20 : baseboard() ? BASEBOARD_X[0] - 5 : CAGE_X[0];
    }

    public int busY() {
        return kind == Kind.TOWER ? seats(SeatKind.CARD).get(1).y() + 17 : CAGE_Y - 8;
    }

    /** Where the disk cage's caption goes, under the bays: only on a tower that has bays. */
    public int diskCaptionY() {
        return TOP + bays * PITCH + 2;
    }

    /** The header strip. */
    public Box header() {
        return new Box(HEADER_X, HEADER_Y, width - 2 * HEADER_X, HEADER_H);
    }

    /** Where the name well ends, short of the front panel's column. */
    public int wellRight() {
        return rightX - 6;
    }

    /** The front panel's column. */
    public int rightX() {
        return rightX;
    }

    /** The power button. */
    public Box power() {
        return new Box(rightX, POWER_Y, RIGHT_W, POWER_H);
    }

    /** The readouts under the power button. */
    public Box readout(final int index) {
        return new Box(rightX, POWER_Y + POWER_H + 4 + index * READOUT_PITCH, RIGHT_W, READOUT_H);
    }

    public int readouts() {
        return readouts;
    }

    /** The Mainframe's operations strip under its case, or null on a machine that has none. */
    public Box operations() {
        return operations ? new Box(CASE_LEFT, caseBottom + 2, caseRight - CASE_LEFT, OPERATIONS_H) : null;
    }

    /** The inventory's top. */
    public int inventoryY() {
        return inventoryY;
    }

    /** How many service switches the machine has: auto start, and the side panel or the failover; none on a server. */
    public int switches() {
        return switches;
    }

    /** A service switch beside the inventory. */
    public Box serviceSwitch(final int index) {
        return new Box(SERVICE_X, inventoryY - 1 + index * 16, width - SERVICE_X - 8, SWITCH_H);
    }

    /** The lamps' panel under the switches, or in their place on a machine with none. */
    public Box lamps() {
        final int top = switches == 0 ? inventoryY - 1 : inventoryY - 1 + switches * 16 + 3;
        return new Box(SERVICE_X, top, width - SERVICE_X - 8, LAMPS_H);
    }

    /** Whether a card's seat shares its row of the back panel with the supply, which hides that row's bracket. */
    public boolean bracketHidden(final Seat card) {
        final Seat supply = seat(SeatKind.PSU);
        return supply.y() <= card.y() && card.y() < supply.y() + 18;
    }

    /**
     * The layout the menu seats its slots from and the tests check: every seat a slot under its menu key ({@code mobo},
     * {@code psu}, {@code cpu} or {@code cpu_<i>}, {@code ram_<i>}, {@code <cardKey>_<i>}, {@code bay_<i>},
     * {@code disk_<i>}), the front panel and the service panel as boxes, the inventory, and the captions.
     *
     * @param cardKey what the cards' slots are called: {@code gpu} or {@code pcie}
     */
    public GuiLayout layout(final String cardKey) {
        final GuiLayout l = new GuiLayout(width, height);
        final int cpus = seats(SeatKind.CPU).size();
        for (final Seat seat : seats(Face.BOARD)) {
            final String key = switch (seat.kind()) {
                case BOARD -> "mobo";
                case PSU -> seat.index() == 0 ? "psu" : "psu_" + seat.index();
                case CPU -> cpus == 1 ? "cpu" : "cpu_" + seat.index();
                case RAM -> "ram_" + seat.index();
                case CARD -> cardKey + "_" + seat.index();
                case BAY -> "bay_" + seat.index();
                case DISK -> "disk_" + seat.index();
                case RISER -> "riser_" + seat.index();
                case BRIDGE -> "bridge";
                case BATTERY -> "battery";
                case EXPANSION -> "expansion_" + seat.index();
                case COOLER, FAN -> throw new IllegalStateException("a cooling seat on the board's face");
            };
            l.slot(key, seat.x(), seat.y());
        }
        panels(l);
        if (kind == Kind.RIG) {
            rigCaptions(l);
            return l;
        }
        if (kind == Kind.NOTEBOOK) {
            // What is soldered lies on the board where no seat may stand.
            for (final Chip chip : notebookChips()) {
                l.box("chip_" + chip.kind().name(), chip.box().x(), chip.box().y(), chip.box().w(), chip.box().h());
            }
            l.text("undersideCaption", CASE_LEFT, RAIL_Y, NOTEBOOK_CAPTION_CHARS, 0.75f);
            return l;
        }
        l.text("rearCaption", REAR_X, RAIL_Y, 4, 0.75f);
        l.text("cpuCaption", CPU_X, RAIL_Y, 3, 0.75f);
        l.text("dimmCaption", dimmX, RAIL_Y, 4, 0.75f);
        if (hasFront()) {
            l.text("frontCaption", frontX - 2, RAIL_Y, 5, 0.75f);
        }
        return l;
    }

    /** Where the rig's one caption goes, the disk's, over its seat: the others say what they are by their shape. */
    public int[] rigDiskCaption() {
        return new int[] {RIG_DISK_X, RIG_ROW - 9};
    }

    /* The rig's caption, its supplies' watts and the lines of its hint, as text the tests check stays inside. */
    private void rigCaptions(final GuiLayout l) {
        l.text("diskCaption", rigDiskCaption()[0], rigDiskCaption()[1], 4, 0.75f);
        for (final Seat seat : seats(SeatKind.PSU)) {
            l.text("watts_" + seat.index(), seat.x() + SEAT + 2, seat.y() + 1, 4, 0.75f);
        }
        for (int line = 0; line < RIG_HINT_LINES; line++) {
            l.text("hint_" + line, rightX, hintY(line), RIG_HINT_CHARS, 0.75f);
        }
    }

    /**
     * The cooling face's layout, which the menu seats the cooling slots from and the tests check: a cooler seat over
     * every processor ({@code cooler_<i>}), the case's fan seats ({@code fan_<i>}, rear, top, front), the panels, the
     * inventory and the captions. A case that does not cool has none of it.
     */
    public GuiLayout coolingLayout() {
        final GuiLayout l = new GuiLayout(width, height);
        for (final Seat seat : seats(Face.COOLING)) {
            l.slot((seat.kind() == SeatKind.COOLER ? "cooler_" : "fan_") + seat.index(), seat.x(), seat.y());
        }
        panels(l);
        if (cooling.rearFans() > 0) {
            l.text("rearCaption", REAR_X, RAIL_Y, 4, 0.75f);
        }
        l.text("coolerCaption", CPU_X, RAIL_Y, 7, 0.75f);
        if (topCaptionX() >= 0) {
            l.text("topCaption", topCaptionX(), RAIL_Y, 3, 0.75f);
        }
        if (cooling.frontFans() > 0) {
            l.text("frontCaption", frontX - 2, RAIL_Y, 5, 0.75f);
        }
        return l;
    }

    /* The front panel, the operations strip, the service panel, the tabs and the inventory, on either face. */
    private void panels(final GuiLayout l) {
        final Box power = power();
        l.box("power", power.x(), power.y(), power.w(), power.h());
        for (int i = 0; i < readouts; i++) {
            final Box r = readout(i);
            l.box("readout_" + i, r.x(), r.y(), r.w(), r.h());
        }
        final Box ops = operations();
        if (ops != null) {
            l.box("operations", ops.x(), ops.y(), ops.w(), ops.h());
        }
        for (int i = 0; i < switches; i++) {
            final Box s = serviceSwitch(i);
            l.box("switch_" + i, s.x(), s.y(), s.w(), s.h());
        }
        final Box lamps = lamps();
        l.box("lamps", lamps.x(), lamps.y(), lamps.w(), lamps.h());
        if (cooled()) {
            for (final Face face : Face.values()) {
                final Box tab = tab(face);
                l.box("tab_" + face.name(), tab.x(), tab.y(), tab.w(), tab.h());
            }
        }
        l.playerInventory(INVENTORY_X, inventoryY);
    }

    /*
     * The cooling face's seats (computers/docs/design/temperature.md): a cooler over every processor, where the
     * processor sits, and the case's fan seats where its fans go: the rear's at the top of the back panel, under the
     * supply in the old towers; the top's over the memory; the front's down the front,
     * the last level with the lowest seat of the board's face.
     */
    private List<Seat> coolingSeats(final List<Seat> board) {
        final List<Seat> out = new ArrayList<>();
        if (!cooled()) {
            return out;
        }
        for (final Seat cpu : board) {
            if (cpu.kind() == SeatKind.CPU && (kind != Kind.TOWER || towerSeats.coolers())) {
                out.add(new Seat(SeatKind.COOLER, cpu.index(), cpu.x(), cpu.y()));
            }
        }
        int seat = 0;
        for (int i = 0; i < cooling.rearFans(); i++) {
            out.add(new Seat(SeatKind.FAN, seat++, REAR_X, TOP + (supplyAtTop ? PITCH : 0) + i * PITCH));
        }
        for (int i = 0; i < cooling.topFans(); i++) {
            final int x = cooling.topFans() == 1 ? dimmX + PITCH + PITCH / 2 : dimmX + (i + 1) * PITCH;
            out.add(new Seat(SeatKind.FAN, seat++, x, TOP));
        }
        final int lowest = caseBottom - 8 - 18;
        for (int i = 0; i < cooling.frontFans(); i++) {
            out.add(new Seat(SeatKind.FAN, seat++, frontX, lowest - (cooling.frontFans() - 1 - i) * PITCH));
        }
        return out;
    }

    /*
     * The rig's seats, deck by deck as the machine has them: the risers across the top, centred in the frame; the
     * mining board's row under them, the board, the processor and the two memory slots, the disk at its right end; and
     * the four supplies on the lowest.
     */
    private List<Seat> rigSeats() {
        final List<Seat> out = new ArrayList<>();
        out.add(new Seat(SeatKind.BOARD, 0, RIG_BOARD_X, RIG_ROW));
        out.add(new Seat(SeatKind.CPU, 0, RIG_CPU_X, RIG_ROW));
        for (int i = 0; i < RIG_RAM; i++) {
            out.add(new Seat(SeatKind.RAM, i, RIG_DIMM_X + i * PITCH, RIG_ROW));
        }
        for (int i = 0; i < RigPower.PLACES; i++) {
            out.add(new Seat(SeatKind.PSU, i, RIG_PSU_X + i * RIG_PSU_PITCH, RIG_PSU_Y));
        }
        out.add(new Seat(SeatKind.DISK, 0, RIG_DISK_X, RIG_ROW));
        for (int i = 0; i < risers; i++) {
            out.add(new Seat(SeatKind.RISER, i, riserX(i), RIG_RISER_Y));
        }
        return out;
    }

    /*
     * A notebook's seats (computers/docs/design/computers.md): along the top of its board the SO-DIMMs, then the M.2
     * sticks when they and the Wi-Fi card fit, then the Wi-Fi card, each group a little apart and the row starting past
     * the processor and a graphics chip of its own; under them the sticks that did not fit, and the caddies from the
     * right; a Formwork's bays down its two sides; the battery in its bay along the front.
     */
    private List<Seat> notebookSeats() {
        final NotebookSeats s = Objects.requireNonNull(notebook, "a notebook's seats");
        final List<Seat> out = new ArrayList<>();
        final int start = s.discreteGraphics() ? NOTEBOOK_ROW_START_GRAPHICS : NOTEBOOK_ROW_START;
        final boolean sticksOnTop = rowEnd(start, s.memory(), s.sticks(), s.wifi()) <= NOTEBOOK_BOARD_RIGHT;
        int x = start;
        for (int i = 0; i < s.memory(); i++) {
            out.add(new Seat(SeatKind.RAM, i, x, NOTEBOOK_TOP_ROW));
            x += PITCH;
        }
        int stickX = sticksOnTop ? x + (s.memory() > 0 ? NOTEBOOK_GROUP_GAP : 0) : NOTEBOOK_ROW_START_GRAPHICS;
        int caddyX = NOTEBOOK_CADDY_X;
        for (int d = 0; d < s.drives().size(); d++) {
            if (s.drives().get(d) == NotebookSeats.Drive.M2) {
                out.add(new Seat(SeatKind.DISK, d, stickX, sticksOnTop ? NOTEBOOK_TOP_ROW : NOTEBOOK_LOW_ROW));
                stickX += PITCH;
            } else {
                out.add(new Seat(SeatKind.DISK, d, caddyX, NOTEBOOK_LOW_ROW));
                caddyX -= NOTEBOOK_CADDY_PITCH;
            }
        }
        if (sticksOnTop && s.sticks() > 0) {
            x = stickX;
        }
        if (s.wifi()) {
            out.add(new Seat(SeatKind.CARD, 0, x + (x > start ? NOTEBOOK_GROUP_GAP : 0), NOTEBOOK_TOP_ROW));
        }
        for (int i = 0; i < s.bays(); i++) {
            out.add(new Seat(SeatKind.EXPANSION, i, NOTEBOOK_BAY_X[i], NOTEBOOK_BAY_Y[i]));
        }
        if (s.battery()) {
            out.add(new Seat(SeatKind.BATTERY, 0, NOTEBOOK_BATTERY_X, NOTEBOOK_BATTERY_Y));
        }
        return out;
    }

    /* Where the top row of a notebook's board ends with its SO-DIMMs, its sticks and its Wi-Fi card all on it. */
    private static int rowEnd(final int start, final int memory, final int sticks, final boolean wifi) {
        int x = start + memory * PITCH;
        if (sticks > 0) {
            x += (memory > 0 ? NOTEBOOK_GROUP_GAP : 0) + sticks * PITCH;
        }
        if (wifi) {
            x += (x > start ? NOTEBOOK_GROUP_GAP : 0) + PITCH;
        }
        return x - PITCH + SEAT;
    }

    /* How many strips of five a server's drive bays take. */
    private int bayStrips() {
        return (serverBays + RACK_BAYS_A_STRIP - 1) / RACK_BAYS_A_STRIP;
    }

    private List<Seat> seatMap() {
        if (kind == Kind.RIG) {
            return rigSeats();
        }
        if (kind == Kind.NOTEBOOK) {
            return notebookSeats();
        }
        final List<Seat> out = new ArrayList<>();
        out.add(new Seat(SeatKind.BOARD, 0, BOARD_X, TOP));
        if (kind == Kind.TOWER) {
            // The processors in rows, perRow a row, the memory in rows of four beside them; a second row moves the
            // cards and a supply at the foot down by one.
            final TowerSeats s = towerSeats;
            final int rows = (s.processors() + s.perRow() - 1) / s.perRow();
            final int ramRows = (s.memory() + TOWER_RAM - 1) / TOWER_RAM;
            for (int row = 0; row < Math.max(rows, ramRows); row++) {
                for (int i = row * s.perRow(); i < Math.min(s.processors(), (row + 1) * s.perRow()); i++) {
                    out.add(new Seat(SeatKind.CPU, i, CPU_X + (i % s.perRow()) * PITCH, TOP + row * PITCH));
                }
                for (int i = row * TOWER_RAM; i < Math.min(s.memory(), (row + 1) * TOWER_RAM); i++) {
                    out.add(new Seat(SeatKind.RAM, i, dimmX + (i % TOWER_RAM) * PITCH, TOP + row * PITCH));
                }
            }
            final int cardsTop = TOP + (rows - 1) * PITCH;
            final int column = s.column();
            for (int k = 0; k < s.cards(); k++) {
                // A wide tower's slots past the first column's four stand down a second column.
                out.add(new Seat(SeatKind.CARD, k, BOARD_X + (k / column) * WIDE_COLUMN_DX,
                        cardsTop + (k % column + 1) * PITCH + 4));
            }
            if (s.bridge()) {
                // The bridge along the cards it links, near their far end, as the real ones clip on: its slot centred
                // on it over the second card's row, which a bridge across the first and the third or the second and
                // the third crosses alike.
                out.add(new Seat(SeatKind.BRIDGE, 0, BOARD_X + bridgeDx + BRIDGE_W / 2 - SEAT_HALF,
                        cardsTop + 2 * PITCH + 4));
            }
            final int lastCard = cardsTop + column * PITCH + 4;
            out.add(new Seat(SeatKind.PSU, 0, REAR_X, supplyAtTop ? TOP : lastCard));
            for (int i = 0; i < bays; i++) {
                out.add(new Seat(SeatKind.BAY, i, frontX, TOP + i * PITCH));
            }
            final int disksTop = TOP + bays * PITCH + (bays > 0 ? 10 : 0);
            for (int i = 0; i < s.disks(); i++) {
                out.add(new Seat(SeatKind.DISK, i, frontX, disksTop + i * PITCH));
            }
        } else {
            // A Subframe's board is a server's, whose two sockets stand in one row.
            for (int i = 0; i < (SUBFRAME.equals(picture) ? SUBFRAME_CPUS : BIG_CPUS); i++) {
                out.add(new Seat(SeatKind.CPU, i, CPU_X + (i % 2) * PITCH, TOP + (i / 2) * PITCH));
            }
            for (int i = 0; i < BIG_RAM; i++) {
                out.add(new Seat(SeatKind.RAM, i, dimmX + (i % 4) * PITCH, TOP + (i / 4) * PITCH));
            }
            if (baseboard()) {
                for (int k = 0; k < BASEBOARD_X.length * BASEBOARD_Y.length; k++) {
                    out.add(new Seat(SeatKind.CARD, k, BASEBOARD_X[k % BASEBOARD_X.length],
                            BASEBOARD_Y[k / BASEBOARD_X.length]));
                }
            } else {
                for (int k = 0; k < BIG_CARDS; k++) {
                    out.add(new Seat(SeatKind.CARD, k, CAGE_X[k], CAGE_Y));
                }
            }
            out.add(new Seat(SeatKind.PSU, 0, REAR_X, CAGE_Y));
            if (SUBFRAME.equals(picture)) {
                out.add(new Seat(SeatKind.PSU, 1, REAR_X, CAGE_Y - PITCH));
            }
            if (kind == Kind.MAINFRAME) {
                // The bridge over the risers' tops, across the cards it links: its slot over the first riser's top.
                out.add(new Seat(SeatKind.BRIDGE, 0, CAGE_X[0], CAGE_Y - PITCH + 2));
                for (int i = 0; i < MAINFRAME_DISKS; i++) {
                    out.add(new Seat(SeatKind.DISK, i, frontX, TOP + i * PITCH));
                }
            }
            // A server's drives at its front, before its fans, as a real one has them: five down each strip.
            for (int i = 0; i < serverBays; i++) {
                out.add(new Seat(SeatKind.DISK, i, serverDrivesX() + (i / RACK_BAYS_A_STRIP) * BAY_STRIP_W,
                        TOP + (i % RACK_BAYS_A_STRIP) * PITCH));
            }
        }
        return out;
    }
}
