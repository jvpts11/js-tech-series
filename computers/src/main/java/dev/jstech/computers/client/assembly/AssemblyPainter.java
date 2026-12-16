/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.assembly;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.math.Axis;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.gui.layout.AssemblyGeometry;
import dev.jstech.computers.gui.layout.AssemblyGeometry.Box;
import dev.jstech.computers.gui.layout.AssemblyGeometry.Seat;
import dev.jstech.computers.gui.layout.AssemblyGeometry.SeatKind;
import dev.jstech.computers.hardware.ClusterInterfaceCardSpec;
import dev.jstech.computers.hardware.CraftingCardSpec;
import dev.jstech.computers.hardware.ExpansionSlotGroup;
import dev.jstech.computers.hardware.GpuBridgeSpec;
import dev.jstech.computers.hardware.GpuLink;
import dev.jstech.computers.hardware.GpuSpec;
import dev.jstech.computers.hardware.IExpansionCardSpec;
import dev.jstech.computers.hardware.PsuCondition;
import dev.jstech.computers.hardware.PsuSpec;
import dev.jstech.computers.hardware.PsuWear;
import dev.jstech.computers.hardware.SlotWidth;
import dev.jstech.computers.hardware.SoundCardSpec;
import dev.jstech.computers.item.GpuBridgeItem;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.core.jstechseries.theme.client.JsTechTheme;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * Draws an assembly screen as the machine: the open case from its own pictures (the case, and the board over its tray
 * once one is in), each card lying along its slot as its 3D model shows it with its bracket on the back panel, every
 * seat with the shape of the part it takes when it is empty, and the front panel's and the service panel's pieces (the
 * power button, the readouts, the switches, the lamps). The pictures are drawn by the art scripts from the same code
 * the approved screens were drawn with, one set per era.
 */
@PaletteHolder
public final class AssemblyPainter {

    /* Whether each card has a picture, asked of the resources once per card. */
    private static final Map<ResourceLocation, Boolean> HAS_PICTURE = new HashMap<>();
    /** The light a lit lamp's glass catches in its corner. */
    private static final Palette<LampLight> LAMP_LIGHT = Palettes.declare(JsComputers.MODID, "screen/assembly_lamp",
            new LampLight(0xFFFFFFFF));
    /** The power supply's wear bar, as the game draws an item's durability: its track, then what is left of it. */
    private static final Palette<WearBar> WEAR_BAR = Palettes.declare(JsComputers.MODID, "screen/psu_wear",
            new WearBar(0xFF000000, 0xFF3EE04A, 0xFFE0D22A, 0xFFFF8A1A, 0xFFFF3A2A, 0x78280000));
    /** A water cooler's radiator on the cooling face. */
    private static final Palette<Radiator> RADIATOR = Palettes.declare(JsComputers.MODID, "screen/assembly_radiator",
            new Radiator(0xFF2A2C31, 0xFF5F6164, 0xFF111214, 0xFF4A4D55, 0xFFD6D9DD, 0xFFA1A3A6, 0xFF9AA0A8,
                    0xFFF3F3F3, 0xFF111214));
    /**
     * A tower board's PCI Express slots: the laminate of each era's board, as its texture has it, the connector's
     * plastic, the wired contacts' gold and the light the latch catches.
     */
    private static final Palette<SlotLook> SLOT_LOOK = Palettes.declare(JsComputers.MODID, "screen/assembly_slot",
            new SlotLook(0xFF1D3A6A, 0xFF1A1C1F, 0xFF16171A, 0xFF111111, 0xFF111111, 0xFF3A3D44, 0xFFD6B25C,
                    0xFFCDD6E2, 0xFF000000));
    /* The silkscreen letters a slot's width is printed in, 3 by 5 pixels read row by row. */
    private static final Map<Character, String> SILK_LETTERS = Map.of(
            'X', "101101010101101", '1', "010110010010111", '4', "101101111001001", '6', "111100111101111",
            '8', "111101111101111");
    /* Where a slot's connector starts past its seat's left, its top below the seat's, and the long one's length. */
    private static final int SLOT_START = 20;
    private static final int SLOT_TOP = 7;
    private static final int SLOT_LONG = 16;
    private static final float PCB_SHADE = 0.35f;
    private static final float LATCH_LIGHT = 0.25f;
    /** The bridges across linked cards: each link's colour, the dotted outline of an empty one, and its shading. */
    private static final Palette<BridgeLook> BRIDGE_LOOK = Palettes.declare(JsComputers.MODID,
            "screen/assembly_bridge", new BridgeLook(0xFFC4C4C8, 0xFF76B900, 0xFFC8402F, 0xFF76B900, 0xFF7D8A9C,
                    0xFF000000, 0xFFFFFFFF));
    /* Where a tower's bridge starts below the first card's seat and how far below the last card's it reaches, and how
     * its frame and its clips are shaded. */
    private static final int BRIDGE_INSET = 4;
    private static final int BRIDGE_REACH = 12;
    private static final float CLIP_SHADE = 0.45f;
    private static final float CLIP_LIGHT = 0.35f;
    /* A Mainframe's bridge over its risers: from a card's left, past the next one's right, seven above the cage. */
    private static final int CAGE_BRIDGE_INSET = 4;
    private static final int CAGE_BRIDGE_REACH = 13;
    private static final int CAGE_BRIDGE_RISE = 7;
    private static final int CAGE_BRIDGE_H = 4;
    private static final int CAGE_LEG_X = 7;
    private static final int CAGE_LEG_W = 3;
    private static final float CAGE_LEG_SHADE = 0.25f;
    private static final float QUARTER_TURN = 90f;
    private static final int RADIATOR_SEATS = 2;
    private static final int RADIATOR_RING = 6;
    private static final int RADIATOR_RING_DOTS = 20;
    private static final int RADIATOR_BLADE = 5;
    private static final int RADIATOR_BLADES = 7;
    private static final double BLADE_PHASE = 0.3;
    private static final double BLADE_SWEEP = 0.12;
    private static final int FAN_RING_DOTS = 14;
    private static final int COOLING_GHOST_ALPHA = 120;
    private static final int WEAR_BAR_X = 2;
    private static final int WEAR_BAR_Y = 13;
    private static final int WEAR_BAR_W = 13;
    private static final float HALF_WORN = 0.5f;

    private static final ResourceLocation GHOSTS = tex("ghosts");
    private static final int GHOST = 16;
    private static final int GHOST_ALPHA = 110;
    private static final int DIMMED_GHOST_ALPHA = 55;
    private static final int BRACKET_GPU = 0;
    private static final int BRACKET_AUDIO = 1;
    private static final int BRACKET_CRAFTING = 2;
    private static final int BRACKET_CLUSTER = 3;
    private static final int BRACKET_PLAIN = 4;
    private static final int BRACKETS = 5;
    private static final int LAMP = 4;
    /* A lamp row's lamps: where the first starts from the row's right edge, and one lamp and its number to the next. */
    private static final int ROW_LAMPS_W = 52;
    private static final int ROW_LAMP_PITCH = 12;

    private AssemblyPainter() {
    }

    /** The case, from its picture: bare, with the tray's standoffs showing, or with the board over its tray. */
    public static void drawCase(final GuiGraphics g, final int left, final int top, final AssemblyGeometry geometry,
                                final Era era, final boolean boardIn) {
        // A notebook's underside is drawn as its own: its shell's colour, its soldered parts, its bays.
        if (geometry.kind() == AssemblyGeometry.Kind.NOTEBOOK) {
            NotebookUnderside.draw(g, left, top, geometry);
            return;
        }
        // A server's strips of drive bays are drawn as its front's sheet metal, past the picture, never stretching it.
        final Box strips = geometry.bayStripsBox();
        if (strips != null) {
            final int sx = left + strips.x();
            final int sy = top + strips.y();
            g.fill(sx - 1, sy, sx + strips.w(), sy + strips.h(), mix(JsTechTheme.panel(), JsTechTheme.screen(), 0.3f));
            frame(g, sx - 1, sy, sx + strips.w(), sy + strips.h(), JsTechTheme.line());
        }
        final Box box = geometry.pictureBox();
        // The Workstation Computer's wide tower and each of Sun's workstations have pictures of their own; the other
        // towers share theirs.
        final String kind = geometry.picture() != null ? geometry.picture()
                : geometry.kind().name().toLowerCase(Locale.ROOT);
        // The pictures are the five eras with parts'; a later era is drawn as the one it wears. A maker's own case has
        // pictures for its own era alone, the Exa Mainframe's in the Exa's skin.
        final boolean own = geometry.picture() != null && !geometry.wide();
        final String age = (own ? era : HardwareEra.withParts(era)).path();
        final String name = "case_" + caseName(kind) + "_" + age + (boardIn ? "" : "_bare");
        blit(g, tex(name), left + box.x(), top + box.y(), box.w(), box.h());
        if (boardIn) {
            blit(g, tex("board_" + caseName(kind) + "_" + age), left + box.x(), top + box.y(), box.w(), box.h());
        }
    }

    /** A card lying along its slot, as its 3D model shows it, when the card has a picture; nothing otherwise. */
    public static void drawCard(final GuiGraphics g, final int left, final int top, final Seat seat,
                                final ItemStack card) {
        final ResourceLocation id = BuiltInRegistries.ITEM.getKey(card.getItem());
        final ResourceLocation picture = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
                "textures/gui/assembly/card/" + id.getPath() + ".png");
        if (!JsComputers.MODID.equals(id.getNamespace()) || !hasPicture(picture)) {
            return;
        }
        blit(g, picture, left + seat.x() + AssemblyGeometry.CARD_DX, top + seat.y() + AssemblyGeometry.CARD_DY,
                AssemblyGeometry.CARD_W, AssemblyGeometry.CARD_H);
    }

    /**
     * A card standing on a rig's riser, its picture turned upright and scaled to {@code height}, its middle at
     * {@code middle} and its foot on {@code foot}, when the card has a picture; nothing otherwise.
     */
    public static void drawStandingCard(final GuiGraphics g, final double middle, final double foot,
                                        final double height, final ResourceLocation card) {
        final ResourceLocation picture = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
                "textures/gui/assembly/card/" + card.getPath() + ".png");
        if (!JsComputers.MODID.equals(card.getNamespace()) || !hasPicture(picture)) {
            return;
        }
        final float scale = (float) (height / AssemblyGeometry.CARD_W);
        g.pose().pushPose();
        g.pose().translate(middle - AssemblyGeometry.CARD_H * scale / 2.0, foot, 0);
        g.pose().scale(scale, scale, 1f);
        // A quarter turn back: the card's length, which lies along a tower's slot, stands up from the rail.
        g.pose().mulPose(Axis.ZP.rotationDegrees(-QUARTER_TURN));
        blit(g, picture, 0, 0, AssemblyGeometry.CARD_W, AssemblyGeometry.CARD_H);
        g.pose().popPose();
    }

    /** The bracket a card shows on the back panel, by what the card is: its connectors in the era's case metal. */
    public static void drawBracket(final GuiGraphics g, final int left, final int top, final Seat seat,
                                   final ItemStack card, final Era era) {
        final int index = bracketOf(card);
        g.blit(tex("brackets_" + HardwareEra.withParts(era).path()), left + AssemblyGeometry.BRACKET_X,
                top + seat.y() + 2, index * AssemblyGeometry.BRACKET_W, 0, AssemblyGeometry.BRACKET_W,
                AssemblyGeometry.BRACKET_H, AssemblyGeometry.BRACKET_W * BRACKETS, AssemblyGeometry.BRACKET_H);
    }

    /**
     * A small padlock on a seat's corner, in {@code colour}: what comes with the board and never comes out, as a
     * processor soldered on it.
     */
    public static void drawLock(final GuiGraphics g, final int left, final int top, final Seat seat, final int colour) {
        final int x = left + seat.x();
        final int y = top + seat.y();
        g.fill(x + 12, y + 7, x + 15, y + 8, colour);
        g.fill(x + 12, y + 8, x + 13, y + 10, colour);
        g.fill(x + 14, y + 8, x + 15, y + 10, colour);
        g.fill(x + 11, y + 10, x + 16, y + 15, colour);
        g.fill(x + 13, y + 12, x + 14, y + 13, JsTechTheme.screen());
    }

    /**
     * A seat's frame, dimmed when the board offers no part for it, and the shape of the part it takes when it holds
     * none.
     */
    public static void drawSeat(final GuiGraphics g, final int left, final int top, final Seat seat,
                                final boolean active, final boolean empty) {
        final int x = left + seat.x();
        final int y = top + seat.y();
        JsTechTheme.slot(g, x, y);
        if (!active) {
            g.fill(x - 1, y - 1, x + 17, y + 17, withAlpha(JsTechTheme.screen(), 128));
        }
        if (empty && seat.kind() == SeatKind.COOLER) {
            drawCoolerGhost(g, x, y, withAlpha(JsTechTheme.dim(), COOLING_GHOST_ALPHA));
        } else if (empty && seat.kind() == SeatKind.FAN) {
            drawFanGhost(g, x, y, withAlpha(JsTechTheme.dim(), COOLING_GHOST_ALPHA));
        } else if (empty) {
            drawGhost(g, x, y, seat.kind(), JsTechTheme.dim(), active ? GHOST_ALPHA : DIMMED_GHOST_ALPHA);
        }
    }

    /**
     * A water cooler's radiator over a pair of fan seats, the first at ({@code x}, {@code y}): its fins, its end tanks,
     * its two fans' rings over the fins, along the top when {@code horizontal} and down the front otherwise; then its
     * two hoses to the pump over the processor at ({@code pumpX}, {@code pumpY}). The Standard's are black, the
     * Advanced's white, as their coolers are.
     */
    public static void drawRadiator(final GuiGraphics g, final int x, final int y, final boolean horizontal,
                                    final Era era, final int pumpX, final int pumpY) {
        final Radiator colours = RADIATOR.get();
        final boolean dark = HardwareEra.partsIndex(era) <= HardwareEra.partsIndex(HardwareEra.STANDARD);
        final int fin = dark ? colours.finDark() : colours.finLight();
        final int line = dark ? colours.lineDark() : colours.lineLight();
        final int tank = dark ? colours.tankDark() : colours.tankLight();
        final int blade = dark ? colours.bladeDark() : colours.bladeLight();
        final int length = AssemblyGeometry.PITCH * RADIATOR_SEATS - 2;
        final int w = horizontal ? length : GHOST;
        final int h = horizontal ? GHOST : length;
        frame(g, x - 1, y - 1, x + w + 1, y + h + 1, JsTechTheme.slotEdge());
        g.fill(x, y, x + w, y + h, fin);
        if (horizontal) {
            for (int xx = x + 3; xx < x + w - 3; xx += 2) {
                g.fill(xx, y + 1, xx + 1, y + h - 1, line);
            }
            g.fill(x, y, x + 3, y + h, tank);
            g.fill(x + w - 3, y, x + w, y + h, tank);
        } else {
            for (int yy = y + 3; yy < y + h - 3; yy += 2) {
                g.fill(x + 1, yy, x + w - 1, yy + 1, line);
            }
            g.fill(x, y, x + w, y + 3, tank);
            g.fill(x, y + h - 3, x + w, y + h, tank);
        }
        for (int i = 0; i < RADIATOR_SEATS; i++) {
            final int cx = horizontal ? x + 3 + (w - 6) * (2 * i + 1) / (2 * RADIATOR_SEATS) : x + w / 2;
            final int cy = horizontal ? y + h / 2 : y + 3 + (h - 6) * (2 * i + 1) / (2 * RADIATOR_SEATS);
            ring(g, cx, cy, RADIATOR_RING, mix(blade, colours.hose(), 0.2f), RADIATOR_RING_DOTS);
            blades(g, cx, cy, RADIATOR_BLADE, blade);
            g.fill(cx - 1, cy - 1, cx + 2, cy + 2, mix(blade, colours.hose(), 0.4f));
        }
        // The two hoses from the pump, along the top of the case to the radiator's near tank.
        final int px = pumpX + 6;
        final int py = pumpY - 1;
        for (int k = 0; k < 2; k++) {
            final int hy = py - 2 - k * 2;
            g.fill(Math.min(px + k * 5, x + 1), hy, Math.max(px + k * 5, x + 1) + 1, hy + 1, colours.hose());
            g.fill(px + k * 5, hy, px + k * 5 + 1, py + 1, colours.hose());
        }
    }

    /**
     * A tower board's PCI Express slot at a card seat as the board really has it (computers/docs/design/hardware.md):
     * the board texture's long connector taken away and one of the slot's physical length laid in its place, with its
     * key notch, the latch at the end of an x16, gold along the part of it that is wired when that is less than the
     * whole, and the slot's electrical width printed under its start in the board's silkscreen {@code ink}, where a
     * card in it covers it.
     */
    public static void drawSlot(final GuiGraphics g, final int left, final int top, final Seat seat,
                                final ExpansionSlotGroup group, final Era era, final int ink) {
        final SlotLook look = SLOT_LOOK.get();
        final int pcb = look.pcb(era);
        final int connector = look.connector(era);
        final int pcbDark = mix(pcb, look.shade(), PCB_SHADE);
        final int start = left + seat.x() + SLOT_START;
        final int y = top + seat.y();
        g.fill(start - 1, y + SLOT_TOP - 2, start + SLOT_LONG + 4, y + SLOT_TOP + 5, pcb);
        final int length = slotLength(group.width());
        g.fill(start, y + SLOT_TOP, start + length, y + SLOT_TOP + 3, connector);
        g.fill(start + 2, y + SLOT_TOP, start + 3, y + SLOT_TOP + 3, pcbDark);
        if (group.width() == SlotWidth.X16) {
            g.fill(start + length, y + SLOT_TOP - 1, start + length + 2, y + SLOT_TOP + 4,
                    mix(connector, look.latchLight(), LATCH_LIGHT));
        }
        if (group.wired() != group.width()) {
            final int wired = Math.min(length, Math.max(2, Math.round(
                    (float) length * slotLength(group.wired()) / SLOT_LONG)));
            g.fill(start + 3, y + SLOT_TOP + 1, start + wired + 1, y + SLOT_TOP + 2, look.pins());
        }
        g.fill(start, y + SLOT_TOP + 3, start + length + 1, y + SLOT_TOP + 4, pcbDark);
        silkscreen(g, group.wired().label(), start, y + SLOT_TOP + 5, ink);
    }

    /**
     * A bridge across the cards at the card seats {@code firstCard} and {@code lastCard}, near their far end, as the
     * real ones clip on (computers/docs/design/hardware.md), or over a Mainframe's risers: a dotted outline while none
     * is in, the bridge in its link's colour with a clip on each card it links once one is.
     */
    public static void drawBridge(final GuiGraphics g, final int left, final int top, final AssemblyGeometry geo,
                                  final ItemStack bridge, final int firstCard, final int lastCard) {
        final List<Seat> cards = geo.seats(SeatKind.CARD);
        if (firstCard < 0 || lastCard <= firstCard || lastCard >= cards.size()) {
            return;
        }
        final Seat first = cards.get(firstCard);
        final Seat last = cards.get(lastCard);
        if (geo.kind() == AssemblyGeometry.Kind.MAINFRAME) {
            drawCageBridge(g, left, top, first, last, bridge);
            return;
        }
        final int bx = left + first.x() + geo.bridgeDx();
        final int y0 = top + first.y() + BRIDGE_INSET;
        final int y1 = top + last.y() + BRIDGE_REACH;
        final BridgeLook look = BRIDGE_LOOK.get();
        final GpuBridgeSpec spec = GpuBridgeItem.of(bridge);
        final int w = AssemblyGeometry.BRIDGE_W;
        if (spec == null) {
            for (int yy = y0; yy < y1; yy += 2) {
                g.fill(bx, yy, bx + 1, yy + 1, look.outline());
                g.fill(bx + w - 1, yy, bx + w, yy + 1, look.outline());
            }
            for (int xx = bx; xx < bx + w; xx += 2) {
                g.fill(xx, y0, xx + 1, y0 + 1, look.outline());
                g.fill(xx, y1 - 1, xx + 1, y1, look.outline());
            }
            return;
        }
        final int colour = look.of(spec.link());
        g.fill(bx, y0, bx + w, y1, colour);
        frame(g, bx, y0, bx + w, y1, mix(colour, look.shade(), CLIP_SHADE));
        for (final Seat card : List.of(first, last)) {
            g.fill(bx - 1, top + card.y() + SLOT_TOP, bx + w + 1, top + card.y() + SLOT_TOP + 3,
                    mix(colour, look.light(), CLIP_LIGHT));
        }
    }

    /*
     * A Mainframe's bridge, across its risers' tops where the cage's cards stand side by side: a bar from the first
     * linked card to the second, a leg down onto each, or the dotted outline of where it goes.
     */
    private static void drawCageBridge(final GuiGraphics g, final int left, final int top, final Seat first,
                                       final Seat second, final ItemStack bridge) {
        final int x0 = left + first.x() + CAGE_BRIDGE_INSET;
        final int x1 = left + second.x() + CAGE_BRIDGE_REACH;
        final int y0 = top + AssemblyGeometry.CAGE_Y - CAGE_BRIDGE_RISE;
        final int y1 = y0 + CAGE_BRIDGE_H;
        final BridgeLook look = BRIDGE_LOOK.get();
        final GpuBridgeSpec spec = GpuBridgeItem.of(bridge);
        if (spec == null) {
            for (int xx = x0; xx < x1; xx += 2) {
                g.fill(xx, y0, xx + 1, y0 + 1, look.outline());
                g.fill(xx, y1 - 1, xx + 1, y1, look.outline());
            }
            for (int yy = y0; yy < y1; yy += 2) {
                g.fill(x0, yy, x0 + 1, yy + 1, look.outline());
                g.fill(x1 - 1, yy, x1, yy + 1, look.outline());
            }
            return;
        }
        final int colour = look.of(spec.link());
        g.fill(x0, y0, x1, y1, colour);
        frame(g, x0, y0, x1, y1, mix(colour, look.shade(), CLIP_SHADE));
        for (final Seat card : List.of(first, second)) {
            g.fill(left + card.x() + CAGE_LEG_X, y1, left + card.x() + CAGE_LEG_X + CAGE_LEG_W,
                    top + AssemblyGeometry.CAGE_Y, mix(colour, look.shade(), CAGE_LEG_SHADE));
        }
    }

    /* How long a slot of {@code width} is drawn, in board pixels: an x16 the whole long connector. */
    private static int slotLength(final SlotWidth width) {
        return switch (width) {
            case X1 -> 5;
            case X4 -> 8;
            case X8 -> 11;
            case X16 -> SLOT_LONG;
        };
    }

    /* Prints {@code text} in the board's 3 by 5 silkscreen letters, a pixel apart, from ({@code x}, {@code y}). */
    private static void silkscreen(final GuiGraphics g, final String text, final int x, final int y, final int ink) {
        int at = x;
        for (final char ch : text.toUpperCase(Locale.ROOT).toCharArray()) {
            final String bits = SILK_LETTERS.getOrDefault(ch, "");
            for (int i = 0; i < bits.length(); i++) {
                if (bits.charAt(i) == '1') {
                    g.fill(at + i % 3, y + i / 3, at + i % 3 + 1, y + i / 3 + 1, ink);
                }
            }
            at += 4;
        }
    }

    /** The edge round the power supply's seat: amber once it is degraded, red once it has failed. */
    public static void drawPsuEdge(final GuiGraphics g, final int left, final int top, final Seat seat,
                                   final PsuSpec spec, final PsuCondition condition) {
        if (condition.failed(spec) || condition.degraded(spec)) {
            final int x = left + seat.x();
            final int y = top + seat.y();
            frame(g, x - 1, y - 1, x + 17, y + 17, condition.failed(spec) ? JsTechTheme.red() : JsTechTheme.amber());
        }
    }

    /**
     * The power supply's wear under its icon at ({@code x}, {@code y}), drawn over the item as the game draws its
     * durability: a failed supply darkened, and a redundant one's bar split into its units.
     */
    public static void drawPsuWear(final GuiGraphics g, final int x, final int y, final PsuSpec spec,
                                   final PsuCondition condition) {
        final WearBar colours = WEAR_BAR.get();
        if (condition.failed(spec)) {
            g.fill(x, y, x + 16, y + 16, colours.failedShade());
        }
        g.fill(x + WEAR_BAR_X, y + WEAR_BAR_Y, x + WEAR_BAR_X + WEAR_BAR_W, y + WEAR_BAR_Y + 2, colours.track());
        final int units = spec.units();
        final int unitW = (WEAR_BAR_W - (units - 1)) / units;
        for (int unit = 0; unit < units; unit++) {
            final float wear = condition.wearOf(unit);
            final int ux = x + WEAR_BAR_X + unit * (unitW + 1);
            // A failed unit of a redundant supply shows red; a supply of one unit that failed shows only its track.
            final int left = wear >= 1f ? (units > 1 ? unitW : 0) : Math.round(unitW * (1f - wear));
            g.fill(ux, y + WEAR_BAR_Y, ux + left, y + WEAR_BAR_Y + 1, wearColour(colours, wear));
        }
    }

    /** The shape of the part a seat of that kind takes, in that colour at that alpha, for a seat holding none. */
    public static void drawGhost(final GuiGraphics g, final int x, final int y, final SeatKind kind, final int colour,
                                 final int alpha) {
        RenderSystem.enableBlend();
        g.setColor(((colour >> 16) & 255) / 255f, ((colour >> 8) & 255) / 255f, (colour & 255) / 255f, alpha / 255f);
        g.blit(GHOSTS, x, y, ghostOf(kind) * GHOST, 0, GHOST, GHOST, GHOST * 8, GHOST);
        g.setColor(1f, 1f, 1f, 1f);
        RenderSystem.disableBlend();
    }

    /** The power button: its face, its lamp, and its word beside the lamp. */
    public static void drawPower(final GuiGraphics g, final Font font, final int left, final int top, final Box box,
                                 final String word, final boolean hovered, final boolean active, final int lamp) {
        final int x = left + box.x();
        final int y = top + box.y();
        JsTechTheme.button(g, x, y, box.w(), box.h(), hovered && active);
        drawLamp(g, x + 5, y + 6, lamp, true);
        JsTechTheme.text(g, font, word, x + 14, y + 4, active ? JsTechTheme.text() : JsTechTheme.dim());
    }

    /** One instrument of the front panel: its label small over its value, set right; a long value in small type. */
    public static void drawReadout(final GuiGraphics g, final Font font, final int left, final int top,
                                   final Box box, final String label, final String value, final int colour) {
        final int x = left + box.x();
        final int y = top + box.y();
        JsTechTheme.panel(g, x, y, box.w(), box.h());
        JsTechTheme.textS(g, font, label, x + 3, y + 2, JsTechTheme.dim());
        if (font.width(value) <= box.w() - 6) {
            JsTechTheme.textRight(g, font, value, x + box.w() - 3, y + 9, colour);
        } else {
            JsTechTheme.textSRight(g, font, value, x + box.w() - 3, y + 10, colour);
        }
    }

    /**
     * A notice under the readouts: a readout whose label has a lamp before it in the notice's colour, so a line that
     * warns reads apart from the readings above it.
     */
    public static void drawNotice(final GuiGraphics g, final Font font, final int left, final int top,
                                  final Box box, final String label, final String value, final int colour) {
        final int x = left + box.x();
        final int y = top + box.y();
        JsTechTheme.panel(g, x, y, box.w(), box.h());
        g.fill(x + 3, y + 3, x + 5, y + 5, colour);
        JsTechTheme.textS(g, font, label, x + 7, y + 2, JsTechTheme.dim());
        if (font.width(value) <= box.w() - 6) {
            JsTechTheme.textRight(g, font, value, x + box.w() - 3, y + 9, colour);
        } else {
            JsTechTheme.textSRight(g, font, value, x + box.w() - 3, y + 10, colour);
        }
    }

    /**
     * A small gauge beside a readout's label, in what is left of its top row: its track, filled to {@code fraction} in
     * {@code colour}, and a mark at each of {@code marks}.
     */
    public static void drawGauge(final GuiGraphics g, final Font font, final int left, final int top, final Box box,
                                 final String label, final double fraction, final int colour, final double... marks) {
        final int x0 = left + box.x() + 3 + JsTechTheme.widthS(font, label) + 4;
        final int x1 = left + box.x() + box.w() - 3;
        final int y = top + box.y();
        if (x1 - x0 < 4) {
            return;
        }
        g.fill(x0, y + 3, x1, y + 6, JsTechTheme.track());
        frame(g, x0, y + 3, x1, y + 6, JsTechTheme.line());
        final int filled = x0 + 1 + (int) Math.round((x1 - x0 - 2) * Math.clamp(fraction, 0.0, 1.0));
        if (filled > x0 + 1) {
            g.fill(x0 + 1, y + 4, filled, y + 5, colour);
        }
        for (final double mark : marks) {
            final int mx = x0 + 1 + (int) Math.round((x1 - x0 - 2) * mark);
            g.fill(mx, y + 2, mx + 1, y + 7, JsTechTheme.dim());
        }
    }

    /** A rocker of the service panel: its caption left, its knob thrown right when it is on. */
    public static void drawSwitch(final GuiGraphics g, final Font font, final int left, final int top, final Box box,
                                  final String caption, final boolean on) {
        final int x = left + box.x();
        final int y = top + box.y();
        JsTechTheme.panel(g, x, y, box.w(), box.h());
        JsTechTheme.textS(g, font, caption, x + 3, y + 3, JsTechTheme.dim());
        final int kx = x + box.w() - 15;
        g.fill(kx, y + 2, kx + 12, y + 11, JsTechTheme.track());
        frame(g, kx, y + 2, kx + 12, y + 11, JsTechTheme.line());
        final int knob = on ? kx + 6 : kx + 1;
        g.fill(knob, y + 3, knob + 5, y + 10, on ? JsTechTheme.accent() : JsTechTheme.dim());
    }

    /** A row of the service panel with lamps in place of a rocker: its caption, then a numbered lamp for each. */
    public static void drawLampRow(final GuiGraphics g, final Font font, final int left, final int top, final Box box,
                                   final String caption, final int[] colours, final boolean[] lit) {
        final int x = left + box.x();
        final int y = top + box.y();
        JsTechTheme.panel(g, x, y, box.w(), box.h());
        JsTechTheme.textS(g, font, caption, x + 3, y + 3, JsTechTheme.dim());
        for (int i = 0; i < colours.length; i++) {
            final int lx = x + box.w() - ROW_LAMPS_W + i * ROW_LAMP_PITCH;
            drawLamp(g, lx, y + 4, colours[i], lit[i]);
            JsTechTheme.textS(g, font, String.valueOf(i + 1), lx + LAMP + 1, y + 3, JsTechTheme.dim());
        }
    }

    /** The lamps' panel: a lamp over each caption, lit or dark. */
    public static void drawLamps(final GuiGraphics g, final Font font, final int left, final int top, final Box box,
                                 final String[] captions, final boolean[] lit, final int[] colours) {
        final int x = left + box.x();
        final int y = top + box.y();
        JsTechTheme.panel(g, x, y, box.w(), box.h());
        final int third = box.w() / captions.length;
        for (int i = 0; i < captions.length; i++) {
            final int cx = x + i * third + third / 2;
            drawLamp(g, cx - 2, y + 4, colours[i], lit[i]);
            JsTechTheme.textSCenter(g, font, captions[i], cx, y + 11, JsTechTheme.dim());
        }
    }

    /** A lamp, lit or dark, its highlight in its top left corner when lit. */
    public static void drawLamp(final GuiGraphics g, final int x, final int y, final int colour, final boolean lit) {
        g.fill(x, y, x + LAMP, y + LAMP, lit ? colour : mix(colour, JsTechTheme.screen(), 0.75f));
        if (lit) {
            g.fill(x + 1, y + 1, x + 2, y + 2, mix(colour, LAMP_LIGHT.get().glint(), 0.5f));
        }
    }

    /** A one-pixel frame round [x0, x1) by [y0, y1). */
    public static void frame(final GuiGraphics g, final int x0, final int y0, final int x1, final int y1,
                             final int colour) {
        g.fill(x0, y0, x1, y0 + 1, colour);
        g.fill(x0, y1 - 1, x1, y1, colour);
        g.fill(x0, y0, x0 + 1, y1, colour);
        g.fill(x1 - 1, y0, x1, y1, colour);
    }

    /** Two colours mixed: {@code t} of the way from {@code a} to {@code b}, opaque. */
    public static int mix(final int a, final int b, final float t) {
        final int r = Math.round(((a >> 16) & 255) + (((b >> 16) & 255) - ((a >> 16) & 255)) * t);
        final int gr = Math.round(((a >> 8) & 255) + (((b >> 8) & 255) - ((a >> 8) & 255)) * t);
        final int bl = Math.round((a & 255) + ((b & 255) - (a & 255)) * t);
        return (255 << 24) | (r << 16) | (gr << 8) | bl;
    }

    /** A colour with another alpha. */
    public static int withAlpha(final int colour, final int alpha) {
        return (colour & 0xFFFFFF) | (alpha << 24);
    }

    /* An empty fan seat's shape: the fan's square frame, its ring, its hub. */
    private static void drawFanGhost(final GuiGraphics g, final int x, final int y, final int colour) {
        frame(g, x + 1, y + 1, x + 15, y + 15, colour);
        ring(g, x + 7.5, y + 7.5, 4.6, colour, FAN_RING_DOTS);
        g.fill(x + 8, y + 8, x + 9, y + 9, colour);
    }

    /* An empty cooler seat's shape: a heatsink seen from above, its frame and its fins. */
    private static void drawCoolerGhost(final GuiGraphics g, final int x, final int y, final int colour) {
        frame(g, x + 2, y + 3, x + 14, y + 13, colour);
        for (int xx = 4; xx < 13; xx += 2) {
            g.fill(x + xx, y + 5, x + xx + 1, y + 11, colour);
        }
    }

    /* A ring of {@code dots} pixels round ({@code cx}, {@code cy}). */
    private static void ring(final GuiGraphics g, final double cx, final double cy, final double radius,
                             final int colour, final int dots) {
        for (int i = 0; i < dots; i++) {
            final double t = 2 * Math.PI * i / dots;
            final int px = (int) Math.round(cx + radius * Math.cos(t));
            final int py = (int) Math.round(cy + radius * Math.sin(t));
            g.fill(px, py, px + 1, py + 1, colour);
        }
    }

    /* A fan's seven blades: short swept strokes from the hub out. */
    private static void blades(final GuiGraphics g, final int cx, final int cy, final int radius, final int colour) {
        for (int i = 0; i < RADIATOR_BLADES; i++) {
            final double t = 2 * Math.PI * i / RADIATOR_BLADES + BLADE_PHASE;
            for (int k = 2; k <= radius; k++) {
                final double sweep = t + BLADE_SWEEP * k;
                final int px = (int) Math.round(cx + k * Math.cos(sweep));
                final int py = (int) Math.round(cy + k * Math.sin(sweep));
                g.fill(px, py, px + 1, py + 1, colour);
            }
        }
    }

    /* What is left of a unit: green past half, yellow to the warning, then orange; red once it has failed. */
    private static int wearColour(final WearBar colours, final float wear) {
        if (wear >= 1f) {
            return colours.failed();
        }
        if (wear >= PsuWear.DEGRADED) {
            return colours.degraded();
        }
        return wear >= HALF_WORN ? colours.half() : colours.good();
    }

    /* The cases' pictures are named by the case the towers share, the Mainframe's and the server's. */
    private static String caseName(final String kind) {
        return "tower".equals(kind) ? "small" : kind;
    }

    private static int bracketOf(final ItemStack card) {
        final IExpansionCardSpec spec = HardwareRegistry.card(card);
        if (spec instanceof GpuSpec) {
            return BRACKET_GPU;
        }
        if (spec instanceof SoundCardSpec) {
            return BRACKET_AUDIO;
        }
        if (spec instanceof CraftingCardSpec) {
            return BRACKET_CRAFTING;
        }
        if (spec instanceof ClusterInterfaceCardSpec) {
            return BRACKET_CLUSTER;
        }
        return BRACKET_PLAIN;
    }

    private static int ghostOf(final SeatKind kind) {
        return switch (kind) {
            case BOARD -> 0;
            case CPU -> 1;
            case RAM -> 2;
            // A riser and a Formwork's expansion card are small cards of their own, drawn in a card's shape; a
            // notebook's battery in a supply's.
            case CARD, RISER, EXPANSION -> 3;
            case PSU, BATTERY -> 4;
            case DISK -> 5;
            case BAY -> 6;
            // The cooling seats' and the bridge's shapes are drawn rather than read off the sheet: the sheet's blank
            // one stands in.
            case COOLER, FAN, BRIDGE -> 7;
        };
    }

    private static void blit(final GuiGraphics g, final ResourceLocation texture, final int x, final int y,
                             final int w, final int h) {
        RenderSystem.enableBlend();
        g.blit(texture, x, y, 0, 0, w, h, w, h);
        RenderSystem.disableBlend();
    }

    private static boolean hasPicture(final ResourceLocation picture) {
        return HAS_PICTURE.computeIfAbsent(picture,
                p -> Minecraft.getInstance().getResourceManager().getResource(p).isPresent());
    }

    private static ResourceLocation tex(final String name) {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "textures/gui/assembly/" + name + ".png");
    }

    /** The light in a lit lamp's corner. */
    private record LampLight(int glint) {
    }

    /** A bridge's colour by its link, the outline of an empty one, and what its frame and clips are shaded toward. */
    private record BridgeLook(int sli, int slx, int crossWire, int evLink, int outline, int shade, int light) {

        int of(final GpuLink link) {
            return switch (link) {
                case SLI, NONE -> sli;
                case SLX -> slx;
                case CROSSWIRE, CROSSWIRE_XDMA -> crossWire;
                case EVLINK -> evLink;
            };
        }
    }

    /**
     * A tower board's PCI Express slots, for the Transition's, the Standard's and the Advanced's boards, and the shade
     * the laminate darkens toward in a slot's notch and foot.
     */
    private record SlotLook(int pcbTransition, int pcbStandard, int pcbAdvanced, int connectorTransition,
                            int connectorStandard, int connectorAdvanced, int pins, int latchLight, int shade) {

        int pcb(final Era era) {
            return HardwareEra.pick(era, pcbTransition, pcbTransition, pcbTransition, pcbStandard, pcbAdvanced);
        }

        int connector(final Era era) {
            return HardwareEra.pick(era, connectorTransition, connectorTransition, connectorTransition,
                    connectorStandard, connectorAdvanced);
        }
    }

    private record WearBar(int track, int good, int half, int degraded, int failed, int failedShade) {
    }

    /** A water cooler's radiator: the Standard's black and the Advanced's white fins, tanks and fans, and its hoses. */
    private record Radiator(int finDark, int lineDark, int tankDark, int bladeDark, int finLight, int lineLight,
                            int tankLight, int bladeLight, int hose) {
    }
}
