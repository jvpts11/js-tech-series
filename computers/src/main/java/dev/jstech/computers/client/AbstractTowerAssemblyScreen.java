/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.blockentity.ChunkAnchor;
import dev.jstech.computers.blockentity.PartRefusals;
import dev.jstech.computers.gui.layout.AssemblyGeometry;
import dev.jstech.computers.hardware.ThermalState;
import dev.jstech.computers.menu.AbstractAssemblyComputerMenu;
import dev.jstech.computers.operation.payload.RenamePcPayload;
import dev.jstech.core.jstechseries.theme.client.JsTechTheme;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * The assembly screen of a tower, the case the Personal, Crafting and Cluster Management Computers share: their name in
 * the header, their state, the power button, the auto start and side panel switches and the three lamps are the same,
 * and each tower says what its readouts show.
 */
public abstract class AbstractTowerAssemblyScreen<M extends AbstractAssemblyComputerMenu>
        extends AbstractMachineAssemblyScreen<M> {

    protected AbstractTowerAssemblyScreen(final M menu, final Inventory playerInventory, final Component title) {
        super(menu, playerInventory, title);
    }

    @Override
    protected Era caseEra() {
        final Era era = menu.hardwareEra();
        return era == null ? HardwareEra.STANDARD : era;
    }

    @Override
    protected NameField nameField() {
        return new NameField(GameText.component(nameHint()), menu.customName(),
                RenamePcPayload.MAX_LEN, s -> PacketDistributor.sendToServer(new RenamePcPayload(menu.computerPos(), s)));
    }

    @Override
    protected String stateWord() {
        if (menu.buildValid() && menu.firmwareMissing()) {
            return GameText.resolve(AssemblyTexts.NO_FIRMWARE);
        }
        if (menu.buildValid() && menu.isRunning() && menu.thermal().throttled()) {
            return GameText.resolve(AssemblyTexts.THROTTLED);
        }
        return GameText.resolve(!menu.buildValid() ? AssemblyTexts.OFFLINE
                : menu.isRunning() ? AssemblyTexts.ONLINE : AssemblyTexts.READY);
    }

    @Override
    protected int stateColour() {
        if (menu.buildValid() && (menu.firmwareMissing() || menu.isRunning() && menu.thermal().throttled())) {
            return JsTechTheme.amber();
        }
        return !menu.buildValid() ? JsTechTheme.red() : menu.isRunning() ? JsTechTheme.green() : JsTechTheme.amber();
    }

    /* A board with no firmware brings nothing up, so there is nothing to read. */
    @Override
    protected boolean readingsBlank() {
        return menu.firmwareMissing();
    }

    @Override
    protected AssemblyGeometry.Face face() {
        return menu.face();
    }

    @Override
    protected void showFace(final AssemblyGeometry.Face face) {
        menu.showFace(face);
    }

    @Override
    protected int faceButton(final AssemblyGeometry.Face face) {
        return face == AssemblyGeometry.Face.BOARD ? AbstractAssemblyComputerMenu.BUTTON_FACE_BOARD
                : AbstractAssemblyComputerMenu.BUTTON_FACE_COOLING;
    }

    @Override
    protected boolean coolingSlot(final Slot slot) {
        return menu.coolingSlot(slot);
    }

    @Override
    protected ThermalState thermal() {
        return menu.thermal();
    }

    /** The TEMP readout every tower shows last on its board's face. */
    protected Readout temp() {
        return tempReadout(menu.thermal());
    }

    @Override
    protected List<ServiceSwitch> serviceSwitches() {
        return List.of(
                new ServiceSwitch(GameText.resolve(AssemblyTexts.AUTO_START), menu.isAutoStart(),
                        AbstractAssemblyComputerMenu.BUTTON_AUTOSTART),
                new ServiceSwitch(GameText.resolve(coverName()), menu.isSidePanelOff(),
                        AbstractAssemblyComputerMenu.BUTTON_SIDE_PANEL));
    }

    /** What the cover that comes off is called on its switch: a tower's side panel, a pizza box's lid. */
    protected TextKey coverName() {
        return AssemblyTexts.SIDE_PANEL;
    }

    @Override
    protected boolean[] lampsLit() {
        return new boolean[] {menu.poweredUp(), menu.diskBusy(), menu.isOnNetwork()};
    }

    @Override
    protected boolean boardIn() {
        return menu.hasBoard();
    }

    @Override
    protected int powerButton() {
        return hasShiftDown() ? AbstractAssemblyComputerMenu.BUTTON_POWER_CHOICES
                : AbstractAssemblyComputerMenu.BUTTON_POWER;
    }

    /*
     * AUTO START keeps a running machine on, so its switch has nothing to do then; a machine that is off, shut down
     * from its own system, is switched on by it all the same.
     */
    @Override
    protected boolean powerActive() {
        return !menu.isAutoStart() || !menu.isRunning();
    }

    @Override
    protected int powerLamp() {
        return menu.poweredUp() ? JsTechTheme.green() : JsTechTheme.red();
    }

    @Override
    protected List<Component> refusal(final Slot slot, final ItemStack carried) {
        return menu.refusal(slot, carried);
    }

    @Override
    protected boolean refusedBoard(final Slot slot) {
        return menu.refusedBoardIn(slot);
    }

    @Override
    protected List<Component> powerTooltip() {
        final List<Component> failure = psuFailure(menu.psu());
        if (!failure.isEmpty()) {
            return failure;
        }
        final List<Component> hot = tooHot(menu.thermal());
        if (!hot.isEmpty() && !menu.isRunning()) {
            return hot;
        }
        if (!menu.buildValid() && menu.seatsRefusedBoard()) {
            return List.of(GameText.component(AssemblyTexts.NOT_A_COMPUTER),
                    GameText.component(PartRefusals.BOARD_NOT_TAKEN).withStyle(ChatFormatting.GOLD));
        }
        if (!menu.buildValid()) {
            return List.of(GameText.component(AssemblyTexts.NOT_A_COMPUTER),
                    GameText.component(AssemblyTexts.NEEDS_PARTS).withStyle(ChatFormatting.GOLD),
                    GameText.component(AssemblyTexts.THEN_SWITCH_ON).withStyle(ChatFormatting.GRAY));
        }
        if (menu.isAutoStart() && menu.isRunning()) {
            return List.of(GameText.component(AssemblyTexts.AUTO_KEEPS_ON).withStyle(ChatFormatting.GRAY));
        }
        return List.of();
    }

    /** The capacity readout every tower shows first: what it moves a tick, lit while it runs. */
    protected Readout capacity(final List<Component> tooltip) {
        return new Readout(GameText.resolve(AssemblyTexts.CAPACITY),
                JsTechTheme.fmt(menu.capacity()) + " " + GameText.resolve(AssemblyTexts.ITEMS_PER_TICK),
                menu.isRunning() ? JsTechTheme.accent() : JsTechTheme.text(), tooltip);
    }

    /**
     * The network readout: linked, lit, or a dash. With two graphics cards or more the GRAPHICS row stands in its
     * place, their lanes or their link.
     */
    protected Readout network(final List<Component> tooltip) {
        final Readout graphics = graphicsReadout();
        if (graphics != null) {
            return graphics;
        }
        final NetworkTrouble trouble = menu.isOnNetwork() || minecraft == null || minecraft.level == null ? null
                : NetworkTrouble.of(minecraft.level, List.of(menu.computerPos()));
        if (trouble != null) {
            return new Readout(GameText.resolve(AssemblyTexts.NETWORK), trouble.word().getString(), JsTechTheme.dim(),
                    List.of(trouble.why()));
        }
        return new Readout(GameText.resolve(AssemblyTexts.NETWORK),
                menu.isOnNetwork() ? GameText.resolve(AssemblyTexts.LINKED) : "--",
                menu.isOnNetwork() ? JsTechTheme.accent() : JsTechTheme.dim(), tooltip);
    }

    /* Its Network Anchor Card refused chunks: the owner's quota, full, in amber. */
    @Override
    @Nullable
    protected Readout notice() {
        final int limit = menu.anchorShortLimit();
        return limit <= 0 ? null : new Readout(GameText.resolve(ChunkAnchor.PANEL),
                GameText.resolve(ChunkAnchor.PANEL_QUOTA.with(menu.anchorShortUsed(), limit)), JsTechTheme.amber());
    }

    /** The DRAW readout: what the parts take against the supply, and what that takes from the line. */
    protected Readout draw() {
        return drawReadout(menu.powerShown(), menu.psu());
    }

    /** What its empty name field says. */
    protected abstract TextKey nameHint();
}
