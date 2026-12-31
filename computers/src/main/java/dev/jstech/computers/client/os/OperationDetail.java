/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.CancelOperationPayload;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.operation.payload.SetOperationPriorityPayload;
import dev.jstech.computers.program.OperationPalette;
import dev.jstech.core.client.gui.component.Button;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Label;
import dev.jstech.core.client.gui.component.ListView;
import dev.jstech.core.client.gui.component.Popup;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.jstechseries.operation.OperationPriority;
import dev.jstech.core.jstechseries.theme.client.JsTechTheme;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * An Operation told whole, in a dialog over the Network Manager: how much of it is done, its stages or where its items
 * came from, how long it waited and ran, and why it failed. One in flight can be given another level, or stopped.
 */
final class OperationDetail {

    private final IHostAddress host;
    private final IHostAddress monitor;
    private final Supplier<List<OperationRecord>> running;
    private final Popup popup;
    private final Label type;
    private final Label name;
    private final Label amount;
    private final Label section;
    private final Label timing;
    private final ListView<DetailRow> list;
    private final Button close;
    private final Label levelLabel;
    private final Button lower;
    private final Label level;
    private final Button raise;
    private final Button cancel;
    private OsSkin skin = OsSkin.fallback();
    @Nullable
    private Font font;
    @Nullable
    private OperationRecord shown;
    private List<DetailRow> rows = List.of();

    private static final int WIDTH = 240;
    private static final int HEIGHT = 150;
    /* An amount this large is a request for all there is. */
    private static final long ALL = 1_000_000_000L;
    private static final long LONG_IN_TICKS = 1_200L;
    private static final int TICKS_A_SECOND = 20;

    OperationDetail(final IHostAddress host, final IHostAddress monitor,
                    final Supplier<List<OperationRecord>> running, final int dim) {
        this.host = host;
        this.monitor = monitor;
        this.running = running;
        this.popup = new Popup("", WIDTH, HEIGHT).setDim(dim).setLayouter(this::layout);
        this.type = this.popup.add(new Label(() -> this.shown == null ? "" : OperationPalette.labelFor(
                this.shown.type())).setColor(() -> this.shown == null ? 0 : OperationPalette.colorFor(
                this.shown.type())));
        this.name = this.popup.add(new Label(() -> this.shown == null ? "" : this.shown.name().getString()));
        this.amount = this.popup.add(new Label(this::amountText).setColor(() -> this.shown == null ? 0
                : ProcessList.statusColour(this.shown.status(), this.skin)));
        this.section = this.popup.add(new Label(this::sectionText, Label.Tone.DIM).setColor(() -> this.shown != null
                && this.shown.cause().isPresent() ? NetManagerPalette.get().bad() : 0));
        this.timing = this.popup.add(new Label(this::timingText, Label.Tone.DIM).setAlign(Label.Align.RIGHT));
        this.list = this.popup.add(new ListView<DetailRow>(() -> this.rows, 10, this::renderRow));
        this.close = this.popup.add(new Button(GameText.resolve(NetworkManagerTexts.CLOSE), this.popup::close));
        // One in flight can be given another level; one that is over only shows the level it ran at.
        this.levelLabel = this.popup.add(new Label(GameText.resolve(NetworkManagerTexts.PRIORITY), Label.Tone.DIM));
        this.lower = this.popup.add(new Button("<", () -> this.step(-1)));
        this.level = this.popup.add(new Label(() -> this.shown == null ? ""
                : GameText.resolve(this.shown.priority().text())).setAlign(Label.Align.CENTER));
        this.raise = this.popup.add(new Button(">", () -> this.step(1)));
        this.cancel = this.popup.add(new Button(GameText.resolve(NetworkManagerTexts.CANCEL), this::stop));
    }

    Popup popup() {
        return this.popup;
    }

    boolean isOpen() {
        return this.popup.isOpen();
    }

    int[] cancelPoint() {
        return this.cancel.center();
    }

    void open(final OperationRecord operation, final int x, final int y, final int w, final int h) {
        this.show(operation);
        this.list.setScroll(0);
        this.popup.open();
        this.popup.placeIn(x, y, w, h);
    }

    /** Keeps an open detail of an Operation in flight as the last answer told it. */
    void refresh() {
        if (this.shown == null || !this.shown.hasId() || !this.popup.isOpen()) {
            return;
        }
        for (final OperationRecord operation : this.running.get()) {
            if (operation.id().equals(this.shown.id())) {
                this.show(operation);
                return;
            }
        }
    }

    void render(final GuiGraphics g, final UiContext ctx, final OsSkin osSkin, final int x, final int y, final int w,
                final int h) {
        this.skin = osSkin;
        this.font = ctx.font();
        this.popup.renderIn(g, ctx, x, y, w, h);
        // The rule between the head and the stages.
        g.fill(this.popup.x() + 6, this.popup.y() + 30, this.popup.right() - 6, this.popup.y() + 31, osSkin.edge());
    }

    /* Points the dialog at {@code operation} and tells its rows anew, its place and scroll left alone. */
    private void show(final OperationRecord operation) {
        this.shown = operation;
        final List<DetailRow> told = new ArrayList<>();
        if (operation.ofAnotherMod()) {
            // Another mod's work tells the machine it went to and what was asked of it, in place of where items went.
            told.add(new DetailRow(operation.machine(), "", this.skin.text()));
            told.add(new DetailRow(operation.asked().isEmpty() ? GameText.resolve(NetworkManagerTexts.NOTHING_ASKED)
                    : operation.asked(), "", this.skin.dim()));
        } else if (!operation.subs().isEmpty()) {
            for (final OperationRecord.SubRow sub : operation.subs()) {
                told.add(new DetailRow(OperationPalette.rowText(sub), sub.moved() + "/" + sub.planned(),
                        this.stateColour(sub.state())));
            }
        } else {
            for (final OperationRecord.MoveRow move : operation.moves()) {
                told.add(new DetailRow(move.from() + " -> " + move.to(), JsTechTheme.fmt(move.qty()),
                        this.skin.dim()));
            }
        }
        this.rows = told;
    }

    private boolean live() {
        if (this.shown == null || !this.shown.hasId()) {
            return false;
        }
        for (final OperationRecord operation : this.running.get()) {
            if (operation.id().equals(this.shown.id())) {
                return true;
            }
        }
        return false;
    }

    private void step(final int direction) {
        if (!this.live()) {
            return;
        }
        final OperationPriority next = direction > 0 ? this.shown.priority().raise() : this.shown.priority().lower();
        if (next == this.shown.priority()) {
            return;
        }
        // The new level is shown at once; the next answer confirms it, or puts it back if the Operation is over.
        this.shown = this.shown.withPriority(next);
        PacketDistributor.sendToServer(new SetOperationPriorityPayload(this.host, this.monitor, this.shown.id(),
                next));
    }

    /* Stops the Operation shown; the next answer lists it in the log as discarded. */
    private void stop() {
        if (this.live()) {
            PacketDistributor.sendToServer(new CancelOperationPayload(this.host, this.monitor, this.shown.id()));
            this.popup.close();
        }
    }

    private String amountText() {
        if (this.shown == null) {
            return "";
        }
        final String status = ProcessList.statusLabel(this.shown.status());
        if (this.shown.ofAnotherMod()) {
            return status;
        }
        final Text requested = this.shown.requested() >= ALL ? NetworkManagerTexts.ALL.text()
                : Text.literal(JsTechTheme.fmt(this.shown.requested()));
        return GameText.resolve(NetworkManagerTexts.AMOUNT.with(JsTechTheme.fmt(this.shown.moved()), requested,
                status));
    }

    /* How long it waited and ran; blank before its first tick. */
    private String timingText() {
        if (this.shown == null || this.shown.waitedTicks() + this.shown.ranTicks() == 0) {
            return "";
        }
        return GameText.resolve(NetworkManagerTexts.TIMING.with(ticksLabel(this.shown.waitedTicks()),
                ticksLabel(this.shown.ranTicks())));
    }

    /*
     * Why it failed comes first where there is a reason, because that is the one thing somebody who opened a
     * failed Operation came to find out. The headings below it are for a row that has parts to list.
     */
    private String sectionText() {
        if (this.shown == null) {
            return "";
        }
        final Optional<Component> why = this.shown.failureText();
        if (why.isPresent()) {
            return why.get().getString();
        }
        return GameText.resolve(this.shown.ofAnotherMod() ? NetworkManagerTexts.MACHINE_AND_ASKED
                : !this.shown.subs().isEmpty() ? NetworkManagerTexts.STAGES
                : !this.shown.moves().isEmpty() ? NetworkManagerTexts.SOURCES
                : NetworkManagerTexts.NO_SUB_OPERATIONS);
    }

    private static String ticksLabel(final long ticks) {
        return GameText.resolve(ticks >= LONG_IN_TICKS ? NetworkManagerTexts.SECONDS.with(ticks / TICKS_A_SECOND)
                : NetworkManagerTexts.TICKS.with(ticks));
    }

    private int stateColour(final byte state) {
        final NetManagerPalette.Colours c = NetManagerPalette.get();
        return switch (state) {
            case OperationRecord.SubRow.SUB_COMPLETED, OperationRecord.SubRow.SUB_STREAMING -> c.good();
            case OperationRecord.SubRow.SUB_READING -> c.warn();
            case OperationRecord.SubRow.SUB_FAILED -> c.bad();
            default -> this.skin.dim();
        };
    }

    private int widthOf(final String words, final int otherwise) {
        return this.font == null ? otherwise : this.font.width(words);
    }

    private void layout(final Popup p) {
        final int typeW = this.widthOf(this.type.text(), 30);
        this.type.setBounds(p.x() + 6, p.y() + 6, typeW, 8);
        this.name.setBounds(p.x() + 10 + typeW, p.y() + 6, p.width() - 16 - typeW, 8);
        // The level sits at the right end of the amount's row: a label, then < value > for one in flight.
        final boolean live = this.live();
        final int right = p.right() - 6;
        final int levelW = live ? 58 : 34;
        final int labelW = this.widthOf(this.levelLabel.text(), 36) + 4;
        this.amount.setBounds(p.x() + 6, p.y() + 18, p.width() - 16 - levelW - labelW, 8);
        this.levelLabel.setBounds(right - levelW - labelW, p.y() + 18, labelW, 8);
        this.lower.setBounds(right - levelW, p.y() + 16, 12, 11);
        this.level.setBounds(right - (live ? 46 : 34), p.y() + 18, 34, 8);
        this.raise.setBounds(right - 12, p.y() + 16, 12, 11);
        this.lower.setVisible(live);
        this.raise.setVisible(live);
        this.section.setBounds(p.x() + 6, p.y() + 34, p.width() / 2, 8);
        this.timing.setBounds(p.x() + p.width() / 2, p.y() + 34, p.width() / 2 - 6, 8);
        this.list.setBounds(p.x() + 8, p.y() + 45, p.width() - 14, Math.max(10, p.height() - 69));
        final int closeW = this.widthOf(this.close.label(), 30) + 12;
        this.close.setBounds(p.right() - closeW - 4, p.bottom() - 15, closeW, 13);
        this.cancel.setBounds(p.x() + 6, p.bottom() - 15, this.widthOf(this.cancel.label(), 36) + 12, 13);
        this.cancel.setVisible(live);
    }

    private void renderRow(final GuiGraphics g, final UiContext ctx, final DetailRow row, final int index, final int x,
                           final int y, final int w, final int h, final boolean hovered, final boolean selected) {
        final int rightW = ctx.font().width(row.right());
        Draw.text(g, ctx.font(), Texts.clip(ctx.font(), row.left(), w - rightW - 6), x, y, ctx.skin().text());
        Draw.text(g, ctx.font(), row.right(), x + w - rightW, y, row.colour());
    }

    /* One line: what the stage or the source was, and how much went through it. */
    private record DetailRow(String left, String right, int colour) {
    }
}
