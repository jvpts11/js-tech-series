/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.block.QuinceComputerBlock;
import dev.jstech.computers.chain.ChainChips;
import dev.jstech.computers.client.assembly.AssemblyPainter;
import dev.jstech.computers.gui.layout.AssemblyGeometry;
import dev.jstech.computers.gui.layout.AssemblyGeometry.Seat;
import dev.jstech.computers.gui.layout.AssemblyGeometry.SeatKind;
import dev.jstech.computers.gui.layout.HouseWorkstationLayout;
import dev.jstech.computers.gui.layout.PersonalComputerLayout;
import dev.jstech.computers.gui.layout.WorkstationComputerLayout;
import dev.jstech.computers.hardware.HouseWorkstation;
import dev.jstech.computers.hardware.MotherboardSpec;
import dev.jstech.computers.menu.PersonalComputerMenu;
import dev.jstech.core.jstechseries.theme.client.JsTechTheme;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * The Personal Computer's assembly screen: its era's tower case, and on its front panel what it moves a tick, its RAM
 * buffer and whether it is on a network, with how many servers that network has.
 */
public class PersonalComputerScreen extends AbstractTowerAssemblyScreen<PersonalComputerMenu> {

    public PersonalComputerScreen(final PersonalComputerMenu menu, final Inventory inventory,
                                  final Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected AssemblyGeometry makeGeometry() {
        final HouseWorkstation house = menu.house();
        if (house != null) {
            return HouseWorkstationLayout.geometry(house);
        }
        return menu.workstation() ? WorkstationComputerLayout.geometry(caseEra(), menu.cooling())
                : PersonalComputerLayout.geometry(caseEra(), menu.cooling(), menu.secondRow());
    }

    @Override
    protected String machineTitle() {
        final HouseWorkstation house = menu.house();
        if (house != null) {
            return GameText.resolve(switch (house.title()) {
                case "SPARKSTATION" -> AssemblyTexts.TITLE_SPARKSTATION;
                case "ULTRA" -> AssemblyTexts.TITLE_ULTRA;
                case "BLADE" -> AssemblyTexts.TITLE_BLADE;
                case "ZX" -> AssemblyTexts.TITLE_ZX;
                default -> AssemblyTexts.TITLE_WORKSTATION;
            });
        }
        return GameText.resolve(menu.workstation() ? AssemblyTexts.TITLE_WORKSTATION
                : quince() ? AssemblyTexts.TITLE_RUSSET : AssemblyTexts.TITLE_PC);
    }

    /** A pizza box's cover is its lid, which comes off from the top. */
    @Override
    protected TextKey coverName() {
        final HouseWorkstation house = menu.house();
        return house != null && house.pizza() ? AssemblyTexts.LID : super.coverName();
    }

    @Override
    protected boolean takesOneBoard() {
        return menu.house() != null;
    }

    @Override
    protected TextKey nameHint() {
        return quince() || menu.workstation() ? AssemblyTexts.NAME_THIS_COMPUTER : AssemblyTexts.NAME_THIS_PC;
    }

    /**
     * A board with its processor soldered on, as a SPARKstation's, shows the chip in the processor's seat under a
     * padlock: it comes with the board, and the seat takes none.
     */
    @Override
    protected void drawOnCase(final GuiGraphics g, final int x, final int y) {
        final MotherboardSpec board = seatedBoard();
        if (board == null || board.soldered() == null) {
            return;
        }
        final ItemStack chip = ChainChips.soldered(board.era()).map(die -> new ItemStack(die.chip().get()))
                .orElse(ItemStack.EMPTY);
        for (final Seat seat : geometry().seats(SeatKind.CPU)) {
            g.renderItem(chip, x + seat.x(), y + seat.y());
            AssemblyPainter.drawLock(g, x, y, seat, JsTechTheme.amber());
        }
    }

    /* Whether the machine is one of Quince's own, which are Russets and never PCs. */
    private boolean quince() {
        final Level level = Minecraft.getInstance().level;
        return level != null && level.getBlockState(menu.computerPos()).getBlock() instanceof QuinceComputerBlock;
    }

    @Override
    protected List<Readout> readouts() {
        final int servers = menu.networkServerCount();
        final List<Component> network = menu.isOnNetwork()
                ? List.of(GameText.component((servers == 1 ? AssemblyTexts.ONE_SERVER : AssemblyTexts.SERVERS)
                        .with(servers)))
                : List.of();
        return List.of(capacity(List.of()),
                new Readout(GameText.resolve(AssemblyTexts.RAM_BUFFER),
                        JsTechTheme.fmt(menu.ramBuffer()) + " " + GameText.resolve(AssemblyTexts.ITEMS),
                        JsTechTheme.text()),
                network(network), draw(), temp());
    }
}
