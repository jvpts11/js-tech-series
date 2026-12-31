/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.client.assembly.RigFrame;
import dev.jstech.computers.gui.layout.AssemblyGeometry;
import dev.jstech.computers.gui.layout.MiningComputerLayout;
import dev.jstech.computers.hardware.RigPower;
import dev.jstech.computers.menu.AbstractAssemblyComputerMenu;
import dev.jstech.computers.menu.MiningComputerMenu;
import dev.jstech.computers.teracoin.TeracoinHashrate;
import dev.jstech.core.jstechseries.theme.client.JsTechTheme;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.Nullable;

/**
 * The Mining Computer's assembly screen (computers/docs/design/teracoin.md): its open frame with its three decks as
 * the machine has them, the cards the player seated in the world standing on their risers, the board under them and
 * the four places for supplies at the foot, each supply in its own colour down to the cards it feeds; on its front
 * panel what it hashes, what it draws, how many supplies it has and how many cards it carries, over the hint that its
 * cards are seated in the world, or over which supply gives nothing; its switches auto start and mine at start.
 */
public class MiningComputerScreen extends AbstractTowerAssemblyScreen<MiningComputerMenu> {

    public MiningComputerScreen(final MiningComputerMenu menu, final Inventory inventory, final Component title) {
        super(menu, inventory, title);
    }

    @Override
    protected Era caseEra() {
        return menu.rig().rigEra();
    }

    @Override
    protected AssemblyGeometry makeGeometry() {
        return MiningComputerLayout.geometry(caseEra());
    }

    @Override
    protected String machineTitle() {
        return GameText.resolve(AssemblyTexts.TITLE_RIG);
    }

    @Override
    protected TextKey nameHint() {
        return AssemblyTexts.NAME_THIS_RIG;
    }

    @Override
    protected String stateWord() {
        final int silent = menu.isRunning() ? menu.silentSupply() : -1;
        if (silent >= 0) {
            return GameText.resolve(AssemblyTexts.SUPPLY.with(silent + 1));
        }
        return menu.mining() ? GameText.resolve(AssemblyTexts.MINING) : super.stateWord();
    }

    @Override
    protected int stateColour() {
        if (menu.isRunning() && menu.silentSupply() >= 0) {
            return JsTechTheme.red();
        }
        return menu.mining() ? JsTechTheme.green() : super.stateColour();
    }

    @Override
    protected List<Readout> readouts() {
        int risers = 0;
        for (int i = 0; i < menu.riserCount(); i++) {
            risers += menu.hasRiser(i) ? 1 : 0;
        }
        final boolean lacking = menu.silentSupply() >= 0;
        final int told = lacking ? JsTechTheme.red() : JsTechTheme.text();
        return List.of(
                new Readout(GameText.resolve(AssemblyTexts.HASHRATE), TeracoinHashrate.format(menu.hashrate()),
                        menu.isRunning() ? JsTechTheme.accent() : JsTechTheme.text()),
                draw(),
                new Readout(GameText.resolve(AssemblyTexts.SUPPLIES), GameText.resolve(
                        AssemblyTexts.SUPPLIES_OF.with(menu.suppliesGiving(), RigPower.PLACES)), told, supplyLines()),
                new Readout(GameText.resolve(AssemblyTexts.CARDS),
                        GameText.resolve(AssemblyTexts.CARDS_ON_RISERS.with(menu.cardsFed(), risers)), told,
                        List.of(GameText.component(AssemblyTexts.SEAT_IN_WORLD))));
    }

    @Override
    protected List<ServiceSwitch> serviceSwitches() {
        return List.of(
                new ServiceSwitch(GameText.resolve(AssemblyTexts.AUTO_START), menu.isAutoStart(),
                        AbstractAssemblyComputerMenu.BUTTON_AUTOSTART),
                new ServiceSwitch(GameText.resolve(AssemblyTexts.MINE_AT_START), menu.mineAtStart(),
                        MiningComputerMenu.BUTTON_MINE_AT_START));
    }

    /* The frame of the rig's era, its decks and the cables between them, under the seats. */
    @Override
    protected void drawMachine(final GuiGraphics g, final AssemblyGeometry geo, final int x, final int y,
                               final Era era, final boolean boardIn) {
        RigFrame.draw(g, x, y, geo, era, shown(boardIn));
    }

    /*
     * The cards standing on their risers, each riser's lamp in the colour of the supply that feeds its card, and each
     * supply's watts; then the hint, wrapped to the front panel's width under the readouts.
     */
    @Override
    protected void drawOnCase(final GuiGraphics g, final int x, final int y) {
        final AssemblyGeometry geo = geometry();
        RigFrame.drawOver(g, font, x, y, geo, shown(menu.hasBoard()));
        final int silent = menu.silentSupply();
        final Text hint = silent < 0 ? AssemblyTexts.SEAT_IN_WORLD.text()
                : AssemblyTexts.SUPPLY_SILENT.with(silent + 1);
        final List<FormattedText> lines = font.getSplitter().splitLines(GameText.resolve(hint),
                (int) (AssemblyGeometry.RIGHT_W / JsTechTheme.small()), Style.EMPTY);
        for (int i = 0; i < lines.size() && i < geo.hintLines(); i++) {
            JsTechTheme.textS(g, font, lines.get(i).getString(), x + geo.rightX(), y + geo.hintY(i),
                    silent < 0 ? JsTechTheme.dim() : JsTechTheme.red());
        }
    }

    /* Each supply by its place: what it gives of what it can, or that it gives nothing. */
    private List<Component> supplyLines() {
        final RigPower power = menu.power();
        final List<Component> out = new ArrayList<>();
        for (int place = 0; place < RigPower.PLACES; place++) {
            if (!menu.hasSupply(place)) {
                continue;
            }
            final boolean gives = power.works(place);
            final int load = power.loads().get(place);
            final int top = power.tops().get(place);
            final Text said = gives ? AssemblyTexts.SUPPLY_GIVES.with(place + 1, load, top)
                    : top == 0 ? AssemblyTexts.SUPPLY_DEAD.with(place + 1)
                    : AssemblyTexts.SUPPLY_SHORT.with(place + 1, load, top);
            out.add(GameText.component(said).withColor(gives ? JsTechTheme.text() : JsTechTheme.red()));
        }
        out.add(GameText.component(AssemblyTexts.SUPPLIES_SHARE).withColor(JsTechTheme.dim()));
        return out;
    }

    /* What stands on the rig now, as this side of the open menu knows it. */
    private RigFrame.Shown shown(final boolean board) {
        final List<Boolean> risers = new ArrayList<>();
        final List<@Nullable ResourceLocation> cards = new ArrayList<>();
        for (int k = 0; k < menu.riserCount(); k++) {
            risers.add(menu.hasRiser(k));
            cards.add(menu.cardOn(k));
        }
        final List<Boolean> supplies = new ArrayList<>();
        for (int place = 0; place < RigPower.PLACES; place++) {
            supplies.add(menu.hasSupply(place));
        }
        return new RigFrame.Shown(risers, cards, supplies, menu.power(), menu.isRunning(), board);
    }
}
