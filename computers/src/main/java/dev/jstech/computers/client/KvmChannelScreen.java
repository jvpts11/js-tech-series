/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.jstech.computers.client.monitor.PowerStrip;
import dev.jstech.computers.gui.layout.KvmChannelLayout;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.menu.MonitorSessionMenu;
import dev.jstech.computers.operation.payload.KvmPowerPayload;
import dev.jstech.computers.operation.payload.KvmSelectPayload;
import dev.jstech.computers.operation.payload.OpenKvmPayload;
import dev.jstech.core.jstechseries.theme.client.JsTechTheme;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.text.GameText;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * The KVM Switch's channel bar: one monitor, several machines. A rack holding two or more computers
 * needs the switch to say which of them the screen means, so this is what the monitor shows first:
 * pick a channel (click it, or press its number key) and the machine's own session opens on top. Each row ends in its
 * machine's power button, which is the one on its faceplate in the rack.
 */
public final class KvmChannelScreen extends AbstractComputerScreen<MonitorSessionMenu> {

    /** The bar the rack last sent, kept until the session that shows it is built. */
    @Nullable
    private static OpenKvmPayload pending;

    private final IHostAddress rackPos;
    private final IHostAddress monitorPos;
    private final int activeChannel;
    private List<OpenKvmPayload.Channel> channels;
    /* The row the arrows stand on, which Enter takes: the machine shown now when the bar opens. */
    private int picked;
    private int ticks;

    /** How often the bar asks how its machines stand, in ticks: one may be started from somewhere else. */
    private static final int ASKED_EVERY = 20;
    /** How wide and tall the power sign is. */
    private static final int SIGN = 9;

    public KvmChannelScreen(final MonitorSessionMenu menu, final Inventory inventory, final Component title) {
        super(menu, inventory, title);
        this.imageWidth = KvmChannelLayout.WIDTH;
        this.titleLabelX = OFF_SCREEN;
        this.inventoryLabelY = OFF_SCREEN;
        this.rackPos = menu.hostAddress();
        this.monitorPos = menu.screenAddress();
        this.activeChannel = pending == null ? -1 : pending.activeChannel();
        this.channels = pending == null ? List.of() : pending.channels();
        this.imageHeight = this.listHeight();
        for (int i = 0; i < this.channels.size(); i++) {
            if (this.channels.get(i).slot() == this.activeChannel) {
                this.picked = i;
            }
        }
    }

    /**
     * The bar the rack is showing: said before the session that shows it is opened, and again to the one that is up,
     * with how its machines stand by now.
     */
    public static void expect(final OpenKvmPayload payload) {
        pending = payload;
        if (Minecraft.getInstance().screen instanceof KvmChannelScreen shown && shown.rackPos.equals(payload.rackPos())
                && shown.channels.size() == payload.channels().size()) {
            shown.channels = payload.channels();
        }
    }

    /** Whether the machine the switch shows now is off, which the monitor's power button then switches on. */
    public boolean shownIsOff() {
        for (final OpenKvmPayload.Channel channel : channels) {
            if (channel.slot() == activeChannel) {
                return !channel.running();
            }
        }
        return false;
    }

    /** The rack's own generation, so the switch wears the monitor that rack would really have. */
    @Override
    @Nullable
    protected Era screenEra() {
        return this.getMenu().hardwareEra();
    }

    /* How tall the switch's list of channels stands, for the channels it has. */
    private int listHeight() {
        return KvmChannelLayout.height(channels.size());
    }

    private int left() {
        return this.leftPos;
    }

    private int top() {
        return this.topPos;
    }

    private void select(final int index) {
        if (index < 0 || index >= channels.size()) {
            return;
        }
        PacketDistributor.sendToServer(new KvmSelectPayload(rackPos, monitorPos,
                channels.get(index).slot()));
        /*
         * The rack puts the chosen machine's screen up, and this one goes when that one arrives. Closing
         * here as well sent a close right behind the choice, which the server took for the screen it had
         * just opened: the player then sat at a machine the server did not know they were looking at.
         */
    }

    /* The row whose power button the pointer is on, or -1. */
    private int powerUnder(final int mouseX, final int mouseY) {
        for (int i = 0; i < channels.size(); i++) {
            if (hover(mouseX, mouseY, KvmChannelLayout.POWER_X, KvmChannelLayout.rowY(i) + KvmChannelLayout.POWER_DY,
                    KvmChannelLayout.POWER, KvmChannelLayout.POWER)) {
                return i;
            }
        }
        return -1;
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        if (++ticks % ASKED_EVERY == 0) {
            PacketDistributor.sendToServer(new KvmPowerPayload(rackPos, monitorPos, KvmPowerPayload.ONLY_ASKS));
        }
    }

    @Override
    public boolean mouseClicked(final double mouseX, final double mouseY, final int button) {
        final int power = powerUnder((int) mouseX, (int) mouseY);
        if (power >= 0) {
            PacketDistributor.sendToServer(new KvmPowerPayload(rackPos, monitorPos, channels.get(power).slot()));
            return true;
        }
        for (int i = 0; i < channels.size(); i++) {
            if (hover((int) mouseX, (int) mouseY, KvmChannelLayout.PAD, KvmChannelLayout.rowY(i),
                    KvmChannelLayout.WIDTH - 2 * KvmChannelLayout.PAD, KvmChannelLayout.ROW_BOX_H)) {
                select(i);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(final int keyCode, final int scanCode, final int modifiers) {
        // The channel keys of a real switch: 1..8 pick a machine straight off the bar.
        if (keyCode >= InputConstants.KEY_1 && keyCode <= InputConstants.KEY_8) {
            select(keyCode - InputConstants.KEY_1);
            return true;
        }
        // The arrows go along the bar and Enter takes the machine they stand on.
        if ((keyCode == InputConstants.KEY_UP || keyCode == InputConstants.KEY_DOWN) && !channels.isEmpty()) {
            picked = Math.floorMod(picked + (keyCode == InputConstants.KEY_DOWN ? 1 : -1), channels.size());
            return true;
        }
        if (keyCode == InputConstants.KEY_RETURN || keyCode == InputConstants.KEY_NUMPADENTER) {
            select(picked);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    protected void renderBg(final GuiGraphics g, final float partialTick, final int mouseX, final int mouseY) {
        final int x = left();
        final int y = top();
        JsTechTheme.window(g, x, y, KvmChannelLayout.WIDTH, listHeight());
        JsTechTheme.headerBar(g, x + KvmChannelLayout.HEADER_X, y + KvmChannelLayout.HEADER_Y,
                KvmChannelLayout.HEADER_W);
        JsTechTheme.text(g, font, GameText.resolve(MonitorScreenTexts.KVM_TITLE), x + KvmChannelLayout.TITLE_X,
                y + KvmChannelLayout.TITLE_Y, JsTechTheme.text());
        final String count = GameText.resolve(MonitorScreenTexts.KVM_MACHINES.with(channels.size()));
        JsTechTheme.text(g, font, count, x + KvmChannelLayout.WIDTH - KvmChannelLayout.MARGIN - font.width(count),
                y + KvmChannelLayout.TITLE_Y, JsTechTheme.dim());

        for (int i = 0; i < channels.size(); i++) {
            final OpenKvmPayload.Channel channel = channels.get(i);
            final int rowY = y + KvmChannelLayout.rowY(i);
            final boolean hovered = hover(mouseX, mouseY, KvmChannelLayout.PAD, KvmChannelLayout.rowY(i),
                    KvmChannelLayout.WIDTH - 2 * KvmChannelLayout.PAD, KvmChannelLayout.ROW_BOX_H);
            final boolean active = channel.slot() == activeChannel;
            JsTechTheme.panel(g, x + KvmChannelLayout.PAD, rowY,
                    KvmChannelLayout.WIDTH - KvmChannelLayout.PAD * 2, KvmChannelLayout.ROW_BOX_H);
            if (i == picked) {
                g.renderOutline(x + KvmChannelLayout.PAD, rowY, KvmChannelLayout.WIDTH - KvmChannelLayout.PAD * 2,
                        KvmChannelLayout.ROW_BOX_H, JsTechTheme.accent());
            }
            if (hovered || active) {
                g.fill(x + KvmChannelLayout.PAD, rowY, x + KvmChannelLayout.PAD + KvmChannelLayout.MARK_W,
                        rowY + KvmChannelLayout.ROW_BOX_H, active ? JsTechTheme.accent() : JsTechTheme.dim());
            }
            JsTechTheme.text(g, font, GameText.resolve(MonitorScreenTexts.KVM_KEY.with(i + 1)),
                    x + KvmChannelLayout.ROW_KEY_X, rowY + KvmChannelLayout.ROW_TEXT_DY,
                    active ? JsTechTheme.accent() : JsTechTheme.dim());
            JsTechTheme.text(g, font, GameText.resolve(channel.name()), x + KvmChannelLayout.ROW_NAME_X,
                    rowY + KvmChannelLayout.ROW_TEXT_DY, JsTechTheme.text());
            final String state = GameText.resolve(
                    channel.running() ? MonitorScreenTexts.KVM_ONLINE : MonitorScreenTexts.KVM_OFF);
            JsTechTheme.text(g, font, state,
                    x + KvmChannelLayout.WIDTH - KvmChannelLayout.ROW_STATE_MARGIN - font.width(state),
                    rowY + KvmChannelLayout.ROW_TEXT_DY, channel.running() ? JsTechTheme.green() : JsTechTheme.red());
            drawPower(g, x + KvmChannelLayout.POWER_X, rowY + KvmChannelLayout.POWER_DY, channel.running(),
                    powerUnder(mouseX, mouseY) == i);
        }
    }

    /* A machine's own power button, its sign in the colour of what a press comes to: green starts it, red ends it. */
    private static void drawPower(final GuiGraphics g, final int x, final int y, final boolean running,
                                  final boolean lit) {
        g.renderOutline(x, y, KvmChannelLayout.POWER, KvmChannelLayout.POWER,
                lit ? JsTechTheme.accent() : JsTechTheme.dim());
        PowerStrip.powerSign(g, x + (KvmChannelLayout.POWER - SIGN) / 2, y + (KvmChannelLayout.POWER - SIGN) / 2,
                running ? JsTechTheme.red() : JsTechTheme.green());
    }

    @Override
    protected void renderTooltip(final GuiGraphics g, final int mouseX, final int mouseY) {
        super.renderTooltip(g, mouseX, mouseY);
        final int power = powerUnder(mouseX, mouseY);
        if (power >= 0) {
            g.renderTooltip(font, GameText.component(channels.get(power).running() ? MonitorScreenTexts.KVM_TURN_OFF
                    : MonitorScreenTexts.KVM_TURN_ON), mouseX, mouseY);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
