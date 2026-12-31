/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import static dev.jstech.computers.client.FirmwareScreenTexts.HTTP_BACK;
import static dev.jstech.computers.client.FirmwareScreenTexts.HTTP_COMMUNITY;
import static dev.jstech.computers.client.FirmwareScreenTexts.HTTP_INSTALL;
import static dev.jstech.computers.client.FirmwareScreenTexts.HTTP_MORE;
import static dev.jstech.computers.client.FirmwareScreenTexts.HTTP_SCROLL;
import static dev.jstech.computers.client.FirmwareScreenTexts.HTTP_STARTED;
import static dev.jstech.computers.client.FirmwareScreenTexts.HTTP_TITLE;
import static dev.jstech.computers.client.FirmwareScreenTexts.HTTP_WHERE;
import static dev.jstech.computers.client.FirmwareScreenTexts.LOCAL_DISK;
import static dev.jstech.computers.client.FirmwareScreenTexts.NET_INSTALLER;
import static dev.jstech.computers.client.FirmwareScreenTexts.ONLY_RUNS;
import static dev.jstech.computers.client.FirmwareScreenTexts.PXE_ADDRESSES;
import static dev.jstech.computers.client.FirmwareScreenTexts.PXE_AGENT;
import static dev.jstech.computers.client.FirmwareScreenTexts.PXE_BACK;
import static dev.jstech.computers.client.FirmwareScreenTexts.PXE_CARD;
import static dev.jstech.computers.client.FirmwareScreenTexts.PXE_CHOOSE;
import static dev.jstech.computers.client.FirmwareScreenTexts.PXE_COMMUNITY;
import static dev.jstech.computers.client.FirmwareScreenTexts.PXE_ENTER;
import static dev.jstech.computers.client.FirmwareScreenTexts.PXE_MIRROR;
import static dev.jstech.computers.client.FirmwareScreenTexts.PXE_TITLE;
import static dev.jstech.computers.client.FirmwareScreenTexts.of;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.firmware.ISetupFace;
import dev.jstech.computers.gui.layout.FirmwareLayout;
import dev.jstech.computers.gui.layout.NetBootLayout;
import dev.jstech.computers.operation.payload.firmware.NetBootPayloads;
import dev.jstech.computers.operation.payload.firmware.NetworkBoot;
import dev.jstech.computers.os.Branding;
import dev.jstech.computers.os.boot.NetworkAddresses;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * The Mirror's menu, once the firmware has asked the network (computers/docs/design/operating-systems.md): on the
 * Legacy's and the Transition's boards the card's PXE agent takes the screen, its addresses at the top and the menu in
 * a BIOS's blue; on the graphic firmwares from the Standard on the list is in the firmware's own colours, with INSTALL
 * and BACK.
 *
 * <p>The menu lists every system the Mirror serves this machine and, last, booting from the local disk. It draws and
 * picks; what a choice does is the setup's, which sends it.
 */
@PaletteHolder
final class NetBootMenu {

    /* The colours of the firmware whose HTTP Boot this is, or null for the network card's agent. */
    @Nullable
    private final ISetupFace.NetColours colours;
    private final List<int[]> rowHits = new ArrayList<>();
    private NetBootPayloads.Menu menu;
    private int selected;
    private int top;
    @Nullable
    private int[] installHit;
    @Nullable
    private int[] backHit;

    /** The PXE agent's own screen: black, with its lines in a light grey. */
    private static final Palette<Agent> AGENT = Palettes.declare(JsComputers.MODID, "firmware/pxe",
            new Agent(0xFF000000, 0xFFC8C8C8));

    /** The agent's menu, in the blue of the boards of its years. */
    private static final Palette<Blue> BLUE = Palettes.declare(JsComputers.MODID, "firmware/pxe_menu",
            new Blue(0xFF0000A4, 0xFFC8D0FF, 0xFFFFFFFF, 0xFFFFF36A, 0xFF6FE0FF, 0xFFD9D9D9));

    /**
     * @param colours the graphic firmware's colours, whose HTTP Boot lists the systems; null where the network card's
     *                own PXE agent does, on the boards before them
     * @param menu    what the Mirror answered
     */
    NetBootMenu(@Nullable final ISetupFace.NetColours colours, final NetBootPayloads.Menu menu) {
        this.colours = colours;
        this.menu = menu;
    }

    /** Whether the network card's own agent paints the menu, over the whole glass. */
    boolean agent() {
        return this.colours == null;
    }

    /** A fresh answer for the same menu, keeping the row the player is on. */
    void update(final NetBootPayloads.Menu answer) {
        this.menu = answer;
        // A shorter answer than the last would leave the list scrolled past its end, showing nothing.
        final int listed = agent() ? offers().size() : rows();
        this.top = Math.max(0, Math.min(this.top, listed - 1));
        move(0);
    }

    /** Moves the choice up or down by {@code step}, within the list. */
    void move(final int step) {
        this.selected = Math.max(0, Math.min(rows() - 1, this.selected + step));
        final int visible = agent() ? NetBootLayout.ROWS : NetBootLayout.HTTP_ROWS;
        final int listed = agent() ? offers().size() : rows();
        if (this.selected < listed) {
            this.top = Math.max(0, Math.min(this.top, this.selected));
            this.top = Math.max(this.top, this.selected - visible + 1);
        }
    }

    /** The row chosen. */
    int chosen() {
        return this.selected;
    }

    /** Whether the choice is booting from the local disk rather than one of the Mirror's systems. */
    boolean onLocalDisk() {
        return this.selected >= offers().size();
    }

    /** The system chosen, as the Mirror names it. */
    String chosenSystem() {
        return onLocalDisk() ? "" : offers().get(this.selected).id();
    }

    /** The row under the pointer, or -1; the first click picks it, a second one on the same row chooses it. */
    int rowAt(final double mouseX, final double mouseY) {
        for (final int[] hit : this.rowHits) {
            if (in(hit, mouseX, mouseY)) {
                return hit[4];
            }
        }
        return -1;
    }

    /** Puts the choice on that row; answers whether it was already there. */
    boolean pick(final int row) {
        final boolean again = row == this.selected;
        this.selected = row;
        return again;
    }

    boolean overInstall(final double mouseX, final double mouseY) {
        return in(this.installHit, mouseX, mouseY);
    }

    boolean overBack(final double mouseX, final double mouseY) {
        return in(this.backHit, mouseX, mouseY);
    }

    /** The PXE agent's whole screen, on the monitor's glass at {@code (x, y)}. */
    void renderAgent(final GuiGraphics g, final Font font, final int x, final int y) {
        this.rowHits.clear();
        final Blue bios = BLUE.get();
        g.fill(x, y, x + FirmwareLayout.WIDTH, y + FirmwareLayout.HEIGHT, AGENT.get().ground());
        final String mainframe = NetworkAddresses.mainframeOf(this.menu.address());
        final String[] lines = {
                of(PXE_AGENT.with(Branding.HARDWARE_HOUSE)),
                of(PXE_CARD.with(this.menu.card())),
                of(PXE_ADDRESSES.with(this.menu.address(), NetworkAddresses.MASK, mainframe)),
                of(PXE_MIRROR.with(this.menu.mirror(), mainframe))};
        for (int i = 0; i < lines.length; i++) {
            small(g, font, lines[i], x + NetBootLayout.AGENT_X,
                    y + NetBootLayout.AGENT_Y + i * NetBootLayout.AGENT_STEP, AGENT.get().text());
        }
        final int bx = x + NetBootLayout.BOX_X;
        final int by = y + NetBootLayout.BOX_Y;
        g.fill(bx, by, bx + NetBootLayout.BOX_W, by + NetBootLayout.BOX_H, bios.ground());
        Draw.outline(g, bx, by, NetBootLayout.BOX_W, NetBootLayout.BOX_H, bios.border());
        Draw.outline(g, bx + 2, by + 2, NetBootLayout.BOX_W - 4, NetBootLayout.BOX_H - 4, bios.border());
        // The title sits across the top border, on the box's own blue.
        final String title = " " + of(PXE_TITLE.with(this.menu.mirror())) + " ";
        final int tx = bx + (NetBootLayout.BOX_W - font.width(title)) / 2;
        g.fill(tx, by - 1, tx + font.width(title), by + 3, bios.ground());
        Draw.text(g, font, title, tx, by - NetBootLayout.TITLE_RISE, bios.text());
        final int rowX = x + NetBootLayout.ROW_X;
        final List<NetworkBoot.Offer> offers = offers();
        for (int i = this.top; i < offers.size() && i < this.top + NetBootLayout.ROWS; i++) {
            final NetworkBoot.Offer offer = offers.get(i);
            final int ry = y + NetBootLayout.ROWS_TOP + (i - this.top) * NetBootLayout.ROW_PITCH;
            agentRow(g, font, i, rowX, ry, of(NET_INSTALLER.with(offer.name())),
                    offer.community() ? of(PXE_COMMUNITY.with(offer.house())) : offer.house());
        }
        g.fill(rowX, y + NetBootLayout.RULE_Y, rowX + NetBootLayout.ROW_W, y + NetBootLayout.RULE_Y + 1,
                bios.border());
        agentRow(g, font, offers.size(), rowX, y + NetBootLayout.LOCAL_Y, of(LOCAL_DISK), "");
        final int textX = rowX + NetBootLayout.TEXT_INSET;
        small(g, font, of(ONLY_RUNS), textX, y + NetBootLayout.NOTE_Y, bios.text());
        small(g, font, of(PXE_ENTER) + "   " + of(PXE_CHOOSE) + "   " + of(PXE_BACK), textX,
                y + NetBootLayout.KEYS_Y, bios.amber());
    }

    /**
     * The HTTP Boot list over a graphic firmware's glass at {@code (x, y)}, in that firmware's own colours: its title,
     * the rows, the line that says where the list came from, and INSTALL and BACK.
     */
    void renderHttp(final GuiGraphics g, final Font font, final int x, final int y, final double mouseX,
                    final double mouseY) {
        this.rowHits.clear();
        final ISetupFace.NetColours c = this.colours;
        g.fill(x, y, x + FirmwareLayout.WIDTH, y + FirmwareLayout.HEIGHT, c.ground());
        final int px = x + FirmwareLayout.NETWORK.x();
        final int py = y + FirmwareLayout.NETWORK.y();
        final int w = FirmwareLayout.NETWORK.w();
        Draw.text(g, font, of(HTTP_TITLE.with(this.menu.mirror())), px + NetBootLayout.HTTP_TEXT_X,
                y + NetBootLayout.HTTP_TITLE_Y, c.text());
        g.fill(px, py, px + w, py + 1, c.accent());
        final int count = rows();
        for (int slot = 0; slot < NetBootLayout.HTTP_ROWS && this.top + slot < count; slot++) {
            final int row = this.top + slot;
            final int ry = py + NetBootLayout.HTTP_ROWS_TOP + slot * NetBootLayout.HTTP_ROW_PITCH;
            final boolean sel = row == this.selected;
            this.rowHits.add(new int[]{px, ry, w, NetBootLayout.HTTP_ROW_H, row});
            g.fill(px, ry, px + w, ry + NetBootLayout.HTTP_ROW_H, sel ? c.chosen() : c.row());
            if (sel) {
                g.fill(px, ry, px + 2, ry + NetBootLayout.HTTP_ROW_H, c.accent());
            }
            final boolean local = row >= offers().size();
            final NetworkBoot.Offer offer = local ? null : offers().get(row);
            Draw.text(g, font, local ? of(LOCAL_DISK) : offer.name(), px + NetBootLayout.HTTP_TEXT_X,
                    ry + NetBootLayout.HTTP_TEXT_DY, c.text());
            final String where = local ? "" : of(offer.community() ? HTTP_COMMUNITY.with(offer.house())
                    : HTTP_WHERE.with(offer.house(), offer.image()));
            small(g, font, where, px + w - smallWidth(font, where) - NetBootLayout.HTTP_TEXT_X,
                    ry + NetBootLayout.HTTP_TEXT_DY + 1, c.dim());
        }
        final int hidden = count - this.top - NetBootLayout.HTTP_ROWS;
        if (hidden > 0) {
            final int ry = py + NetBootLayout.HTTP_ROWS_TOP + NetBootLayout.HTTP_ROWS * NetBootLayout.HTTP_ROW_PITCH;
            Draw.text(g, font, of(HTTP_MORE.with(hidden)), px + NetBootLayout.HTTP_TEXT_X,
                    ry + NetBootLayout.HTTP_TEXT_DY, c.dim());
            final String scroll = of(HTTP_SCROLL);
            small(g, font, scroll, px + w - smallWidth(font, scroll) - NetBootLayout.HTTP_TEXT_X,
                    ry + NetBootLayout.HTTP_TEXT_DY + 1, c.dim());
        }
        final int by = py + NetBootLayout.HTTP_BUTTONS_Y;
        small(g, font, of(HTTP_STARTED.with(this.menu.mirror())), px + NetBootLayout.HTTP_TEXT_X,
                by - NetBootLayout.HTTP_NOTE_ABOVE, c.dim());
        this.installHit = new int[]{px, by, NetBootLayout.HTTP_BUTTON_W, NetBootLayout.HTTP_BUTTON_H};
        button(g, font, this.installHit, of(HTTP_INSTALL), c.accent(), c.onAccent());
        this.backHit = new int[]{px + NetBootLayout.HTTP_BACK_X, by, NetBootLayout.HTTP_BUTTON_W,
                NetBootLayout.HTTP_BUTTON_H};
        button(g, font, this.backHit, of(HTTP_BACK), in(this.backHit, mouseX, mouseY) ? c.chosen() : c.row(),
                c.text());
    }

    /* One row of the agent's menu: the system, and who made it at the right; the chosen one on the bar. */
    private void agentRow(final GuiGraphics g, final Font font, final int row, final int x, final int y,
                          final String name, final String house) {
        final Blue bios = BLUE.get();
        final boolean sel = row == this.selected;
        this.rowHits.add(new int[]{x, y - 2, NetBootLayout.ROW_W, NetBootLayout.ROW_PITCH, row});
        if (sel) {
            g.fill(x, y - 2, x + NetBootLayout.ROW_W, y - 2 + NetBootLayout.ROW_PITCH, bios.selection());
        }
        small(g, font, name, x + NetBootLayout.TEXT_INSET, y, sel ? bios.ground() : bios.text());
        small(g, font, house, x + NetBootLayout.ROW_W - NetBootLayout.TEXT_INSET - smallWidth(font, house), y,
                sel ? bios.ground() : bios.value());
    }

    private static void button(final GuiGraphics g, final Font font, final int[] hit, final String label,
                               final int fill, final int text) {
        g.fill(hit[0], hit[1], hit[0] + hit[2], hit[1] + hit[3], fill);
        Draw.textCentered(g, font, label, hit[0] + hit[2] / 2, hit[1] + NetBootLayout.HTTP_LABEL_DY, text);
    }

    private static void small(final GuiGraphics g, final Font font, final String text, final int x, final int y,
                              final int color) {
        Draw.textScaled(g, font, text, x, y, color, NetBootLayout.SMALL);
    }

    private static int smallWidth(final Font font, final String text) {
        return Math.round(font.width(text) * NetBootLayout.SMALL);
    }

    private static boolean in(@Nullable final int[] r, final double mx, final double my) {
        return r != null && mx >= r[0] && mx < r[0] + r[2] && my >= r[1] && my < r[1] + r[3];
    }

    /* The Mirror's systems, then booting from the local disk. */
    private int rows() {
        return offers().size() + 1;
    }

    private List<NetworkBoot.Offer> offers() {
        return this.menu.offers();
    }

    /** The agent's screen: its ground, and its lines of addresses. */
    private record Agent(int ground, int text) {
    }

    /** The agent's menu: its ground, its lines, a system, the keys, who made a system, and the chosen row's bar. */
    private record Blue(int ground, int border, int text, int amber, int value, int selection) {
    }
}
