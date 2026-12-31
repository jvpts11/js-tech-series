/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.gui.layout.FloorServerLayout;
import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.hardware.FloorServer;
import dev.jstech.computers.hardware.PsuConditions;
import dev.jstech.computers.item.ServerItem;
import dev.jstech.computers.menu.FloorServerMenu;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.rack.RaidMode;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.jstechseries.theme.client.JsTechTheme;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * The Floor Server's window (computers/docs/design/computers.md), the rack's window cut to its one server: its front,
 * the server's picture and its drive bays laid as its model's trays with a lamp each, lit while the server runs; under
 * it the power switch and the button that opens the server's assembly; the server's card on the right, as the rack's
 * card of a selected server; the inventory below.
 */
public class FloorServerScreen extends AbstractComputerScreen<FloorServerMenu> {

    /* A bay's lamp: a two-pixel square at the tray's top right, lit green while its drive serves. */
    private static final int LAMP = 2;
    private static final int LAMP_DX = 13;

    public FloorServerScreen(final FloorServerMenu menu, final Inventory inventory, final Component title) {
        super(menu, inventory, title);
        this.imageWidth = FloorServerLayout.WIDTH;
        this.imageHeight = FloorServerLayout.HEIGHT;
        this.titleLabelX = OFF_SCREEN;
        this.inventoryLabelY = OFF_SCREEN;
    }

    @Override
    public void render(final GuiGraphics g, final int mouseX, final int mouseY, final float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        renderTooltip(g, mouseX, mouseY);
        if (menu.working() && hover(mouseX, mouseY, FloorServerLayout.ASSEMBLY_X,
                FloorServerLayout.buttonsY(model().trayRows()), FloorServerLayout.ASSEMBLY_W,
                FloorServerLayout.BUTTON_H)) {
            g.renderTooltip(font, GameText.component(FloorServerMenu.SWITCH_OFF_FIRST), mouseX, mouseY);
        }
        if (!menu.powerOn() && hover(mouseX, mouseY, FloorServerLayout.FRONT_X,
                FloorServerLayout.buttonsY(model().trayRows()), FloorServerLayout.POWER_W,
                FloorServerLayout.BUTTON_H)) {
            g.renderComponentTooltip(font, AbstractMachineAssemblyScreen.psuFailure(ServerItem.psu(menu.server())),
                    mouseX, mouseY);
        }
    }

    @Override
    public boolean mouseClicked(final double mouseX, final double mouseY, final int button) {
        final int y = FloorServerLayout.buttonsY(model().trayRows());
        if (hover((int) mouseX, (int) mouseY, FloorServerLayout.FRONT_X, y, FloorServerLayout.POWER_W,
                FloorServerLayout.BUTTON_H)) {
            press(FloorServerMenu.POWER);
            return true;
        }
        if (hover((int) mouseX, (int) mouseY, FloorServerLayout.ASSEMBLY_X, y, FloorServerLayout.ASSEMBLY_W,
                FloorServerLayout.BUTTON_H)) {
            press(FloorServerMenu.ASSEMBLY);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    /** The Floor Server's own era, so its window wears that decade's skin. */
    @Override
    @Nullable
    protected Era screenEra() {
        return model().era();
    }

    @Override
    protected void renderBg(final GuiGraphics g, final float partialTick, final int mouseX, final int mouseY) {
        final int x = leftPos;
        final int y = topPos;
        JsTechTheme.window(g, x, y, imageWidth, imageHeight);
        drawHeader(g, x, y);
        drawFront(g, x, y);
        drawButtons(g, x, y, mouseX, mouseY);
        drawCard(g, x, y);
        // The bays and the inventory, drawn from the menu's own slots, so a moved slot always draws its frame with it.
        for (final Slot slot : menu.slots) {
            if (slot.isActive()) {
                JsTechTheme.slot(g, x + slot.x, y + slot.y);
            }
        }
        drawLamps(g, x, y);
    }

    @Override
    protected void renderLabels(final GuiGraphics g, final int mouseX, final int mouseY) {
    }

    private FloorServer model() {
        return menu.model();
    }

    private void press(final int button) {
        final Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, button);
        }
    }

    private void drawHeader(final GuiGraphics g, final int x, final int y) {
        JsTechTheme.headerBar(g, x + FloorServerLayout.HEADER_X, y + FloorServerLayout.HEADER_Y,
                FloorServerLayout.HEADER_W);
        JsTechTheme.text(g, font, title.getString().toUpperCase(Locale.ROOT), x + FloorServerLayout.TITLE_X,
                y + FloorServerLayout.TITLE_Y, JsTechTheme.accent());
        final boolean linked = menu.networkLinked();
        final String pill = GameText.resolve(linked ? ServerRackTexts.NETWORK_LINKED : FloorServerTexts.OFFLINE);
        JsTechTheme.textRight(g, font, pill, x + FloorServerLayout.HEADER_X + FloorServerLayout.HEADER_W - 4,
                y + FloorServerLayout.TITLE_Y, linked ? JsTechTheme.accent() : JsTechTheme.dim());
    }

    /* Its front: its case's face, the server's picture at its left, its bays over it (drawn by their slots). */
    private void drawFront(final GuiGraphics g, final int x, final int y) {
        final int fx = x + FloorServerLayout.FRONT_X;
        final int fy = y + FloorServerLayout.FRONT_Y;
        final int fh = FloorServerLayout.frontHeight(model().trayRows());
        JsTechTheme.panel(g, fx, fy, FloorServerLayout.FRONT_W, fh);
        final int iconY = fy + (fh - 16) / 2;
        JsTechTheme.slot(g, x + FloorServerLayout.ICON_X, iconY);
        g.renderItem(new ItemStack(menu.blockItem()), x + FloorServerLayout.ICON_X, iconY);
    }

    private void drawButtons(final GuiGraphics g, final int x, final int y, final int mouseX, final int mouseY) {
        final int by = FloorServerLayout.buttonsY(model().trayRows());
        final boolean on = menu.powerOn();
        JsTechTheme.button(g, x + FloorServerLayout.FRONT_X, y + by, FloorServerLayout.POWER_W,
                FloorServerLayout.BUTTON_H, hover(mouseX, mouseY, FloorServerLayout.FRONT_X, by,
                        FloorServerLayout.POWER_W, FloorServerLayout.BUTTON_H));
        g.fill(x + FloorServerLayout.FRONT_X + 4, y + by + 5, x + FloorServerLayout.FRONT_X + 8, y + by + 9,
                on ? JsTechTheme.green() : JsTechTheme.amber());
        JsTechTheme.text(g, font, GameText.resolve(ServerRackTexts.POWER), x + FloorServerLayout.FRONT_X + 12,
                y + by + 3, JsTechTheme.text());
        JsTechTheme.button(g, x + FloorServerLayout.ASSEMBLY_X, y + by, FloorServerLayout.ASSEMBLY_W,
                FloorServerLayout.BUTTON_H, hover(mouseX, mouseY, FloorServerLayout.ASSEMBLY_X, by,
                        FloorServerLayout.ASSEMBLY_W, FloorServerLayout.BUTTON_H));
        JsTechTheme.text(g, font, GameText.resolve(FloorServerTexts.ASSEMBLY), x + FloorServerLayout.ASSEMBLY_X + 6,
                y + by + 3, menu.working() ? JsTechTheme.dim() : JsTechTheme.accent());
        JsTechTheme.textS(g, font, GameText.resolve(FloorServerTexts.DRIVES.with(menu.drives(), model().drives())),
                x + FloorServerLayout.COUNT_X, y + by + 4, JsTechTheme.dim());
    }

    /* Each bay's lamp, lit while the server runs with a drive in it. */
    private void drawLamps(final GuiGraphics g, final int x, final int y) {
        final boolean on = menu.powerOn();
        for (int i = 0; i < model().drives(); i++) {
            final Slot bay = menu.slots.get(1 + i);
            final boolean lit = on && bay.hasItem();
            final int lx = x + bay.x + LAMP_DX;
            final int ly = y + bay.y + 1;
            g.fill(lx, ly, lx + LAMP, ly + LAMP, lit ? JsTechTheme.green() : JsTechTheme.line());
        }
    }

    /* The server's card: its name, then its state, its boot disk, its system, its network and its array. */
    private void drawCard(final GuiGraphics g, final int x, final int y) {
        final int cx = x + FloorServerLayout.CARD_X;
        final int cy = y + FloorServerLayout.CARD_Y;
        final int w = FloorServerLayout.CARD_W;
        JsTechTheme.panel(g, cx, cy, w, FloorServerLayout.CARD_H);
        JsTechTheme.textS(g, font, GameText.resolve(FloorServerTexts.SERVER), cx + 3, cy + 3, JsTechTheme.dim());
        JsTechTheme.text(g, font, Texts.clip(font, serverName(), w - 6), cx + 3, cy + 10, JsTechTheme.text());
        g.fill(cx + 3, cy + 21, cx + w - 3, cy + 22, JsTechTheme.line());
        final List<CardLine> lines = cardLines();
        for (int i = 0; i < lines.size(); i++) {
            final CardLine line = lines.get(i);
            final int ly = y + FloorServerLayout.cardLineY(i);
            JsTechTheme.textS(g, font, GameText.resolve(line.label()), cx + 3, ly, JsTechTheme.dim());
            if (font.width(line.value()) <= w - 6) {
                JsTechTheme.textRight(g, font, line.value(), cx + w - 3, ly + 7, line.colour());
            } else {
                final String small = JsTechTheme.widthS(font, line.value()) <= w - 6 ? line.value()
                        : Texts.clip(font, line.value(), (int) ((w - 6) / JsTechTheme.small()));
                JsTechTheme.textSRight(g, font, small, cx + w - 3, ly + 8, line.colour());
            }
        }
    }

    private List<CardLine> cardLines() {
        final int disk = menu.bootDisk();
        final OsDef system = menu.system();
        final boolean linked = menu.networkLinked();
        final RaidMode raid = menu.raidMode();
        return List.of(stateLine(),
                new CardLine(ServerRackTexts.CARD_BOOT, disk < 0 ? "--" : GameText.resolve(ServerRackTexts.BOOT_DISK
                        .with(disk)), disk < 0 ? JsTechTheme.dim() : JsTechTheme.text()),
                new CardLine(ServerRackTexts.CARD_SYSTEM, system == null ? GameText.resolve(ServerRackTexts.NONE)
                        : system.displayName(), system == null ? JsTechTheme.dim() : JsTechTheme.text()),
                new CardLine(ServerRackTexts.CARD_NETWORK, linked ? GameText.resolve(ServerRackTexts.NETWORK_LINKED)
                        : "--", linked ? JsTechTheme.accent() : JsTechTheme.dim()),
                // The level goes by its name, which reads the same in every language.
                new CardLine(ServerRackTexts.CARD_RAID, raid == RaidMode.NONE ? GameText.resolve(ServerRackTexts.NONE)
                        : raid.name(), raid == RaidMode.NONE ? JsTechTheme.dim() : JsTechTheme.text()));
    }

    /* Its state as its lamp shows it: unbuilt, switched off, on the network, or up alone. */
    private CardLine stateLine() {
        final ComputerBuild build = ServerItem.build(menu.server());
        if (build == null || !build.isPowered()) {
            return new CardLine(ServerRackTexts.CARD_STATE, GameText.resolve(ServerRackTexts.INCOMPLETE),
                    JsTechTheme.red());
        }
        if (!menu.powerOn() && PsuConditions.failed(ServerItem.psu(menu.server()))) {
            return new CardLine(ServerRackTexts.CARD_STATE, GameText.resolve(ServerRackTexts.PSU_FAILED),
                    JsTechTheme.red());
        }
        if (!menu.powerOn()) {
            return new CardLine(ServerRackTexts.CARD_STATE, GameText.resolve(ServerRackTexts.OFF), JsTechTheme.dim());
        }
        final boolean linked = menu.networkLinked();
        return new CardLine(ServerRackTexts.CARD_STATE,
                GameText.resolve(linked ? ServerRackTexts.ONLINE : ServerRackTexts.READY),
                linked ? JsTechTheme.green() : JsTechTheme.amber());
    }

    /* The name the player gave the server, else the Floor Server's. */
    private String serverName() {
        final String custom = ServerItem.customName(menu.server());
        return custom.isEmpty() ? title.getString() : custom;
    }

    /** One line of the card: its label over its value. */
    private record CardLine(TextKey label, String value, int colour) {
    }
}
