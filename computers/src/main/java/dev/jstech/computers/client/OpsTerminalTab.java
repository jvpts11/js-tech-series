/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.gui.layout.ComputerTerminalLayout;
import dev.jstech.computers.menu.ComputerTerminalMenu;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.program.OperationPalette;
import dev.jstech.computers.wan.FederatedOperation;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.ScrollGrips;
import dev.jstech.core.text.GameText;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/** The Operations tab: a scrollable log of recent network operations with a provenance detail pane. */
final class OpsTerminalTab extends AbstractTerminalTab {

    /** The one number the drawing and the screen's hit test both read. */
    private static final int OPS_ROWS = ComputerTerminalLayout.OPS_ROWS;

    /** Where the detail of the selected operation starts, under the last row of the list. */
    private static final int DETAIL_Y = 32 + OPS_ROWS * 12 + 8;

    OpsTerminalTab(final ComputerTerminalScreen screen, final ComputerTerminalMenu menu) {
        super(screen, menu);
    }

    /** The live operations followed by the recent log, as the screen lists them for its clicks and its wheel. */
    private List<OperationRecord> ops() {
        return screen.listedOps();
    }

    /* The operation picked in the list, wherever it stands in it now; none when nothing is, or it has gone. */
    @Nullable
    private OperationRecord picked(final List<OperationRecord> ops) {
        for (final OperationRecord op : ops) {
            if (op.id().equals(screen.selectedOp)) {
                return op;
            }
        }
        return null;
    }

    @Override
    public void renderTabBg(final GuiGraphics g, final int x, final int y,
                            final int cx, final int cy, final int cw,
                            final int mouseX, final int mouseY, final float partialTick) {
        final List<OperationRecord> ops = ops();
        final int start = clampOpScroll(ops.size());
        for (int i = 0; i < OPS_ROWS && start + i < ops.size(); i++) {
            final int ry = cy + 32 + i * 12;
            final boolean sel = ops.get(start + i).id().equals(screen.selectedOp);
            g.fill(cx, ry, cx + cw, ry + 11, sel ? TAB_ON() : PANEL());
            if (sel) {
                g.fill(cx, ry, cx + 2, ry + 11, ACCENT());
            }
        }
        if (ops.size() > OPS_ROWS) {
            final int trackTop = cy + 32;
            final int trackH = OPS_ROWS * 12 - 1;
            final int maxOff = ops.size() - OPS_ROWS;
            final int thumbH = Math.max(8, trackH * OPS_ROWS / ops.size());
            final int thumbY = trackTop + (trackH - thumbH) * start / maxOff;
            g.fill(cx + cw - 2, trackTop, cx + cw, trackTop + trackH, LINE());
            g.fill(cx + cw - 2, thumbY, cx + cw, thumbY + thumbH, ACCENT());
            ScrollGrips.upright(g, cx + cw - 2, trackTop, 2, trackH, thumbY, thumbH, maxOff, screen::scrollOpsTo);
        }
        g.fill(cx, cy + DETAIL_Y, cx + cw, cy + DETAIL_Y + 50, PANEL());
        g.fill(cx, cy + DETAIL_Y, cx + cw, cy + DETAIL_Y + 1, LINE());
        final OperationRecord picked = picked(ops);
        if (picked != null) {
            drawDataIcon(g, picked.key(), -1L, cx + 5, cy + DETAIL_Y + 6);
        }
    }

    @Override
    public void renderTabLabels(final GuiGraphics g, final int cx, final int cy, final int cw) {
        Draw.text(g, font(), GameText.resolve(TerminalUpkeepTexts.OPERATIONS), cx, cy + 20, DIM());
        final List<OperationRecord> ops = ops();
        final int live = menu.activeOps().size();
        final String n = GameText.resolve(live > 0 ? TerminalUpkeepTexts.LIVE_OF.with(live, ops.size())
                : (ops.size() == 1 ? TerminalTexts.ONE_OP : TerminalTexts.OPS).with(ops.size()));
        Draw.text(g, font(), n, cx + cw - font().width(n), cy + 20, DIM());
        if (ops.isEmpty()) {
            Draw.text(g, font(), GameText.resolve(TerminalUpkeepTexts.NO_OPERATIONS), cx, cy + 40, DIM());
            return;
        }
        final int start = clampOpScroll(ops.size());
        for (int i = 0; i < OPS_ROWS && start + i < ops.size(); i++) {
            opListRow(g, cx, cy + 34 + i * 12, cw, ops.get(start + i));
        }
        final OperationRecord op = picked(ops);
        if (op != null) {
            Draw.text(g, font(), op.name().getString(), cx + 24, cy + DETAIL_Y + 6, TEXT());
            /*
             * Show "all" for an uncapped request, so a Long.MAX demand never renders as an absurd,
             * overflowing "9223372036854.8M" total.
             */
            final String reqLabel = op.requested() >= 1_000_000_000L
                    ? GameText.resolve(TerminalUpkeepTexts.ALL) : fmt(op.requested());
            final String sub = GameText.resolve(
                    TerminalUpkeepTexts.MOVED_OF.with(fmt(op.moved()), reqLabel, statusLabel(op.status())));
            Draw.text(g, font(), sub, cx + 24, cy + DETAIL_Y + 16, statusColor(op.status()));
            /*
             * A craft carries its stages as sub-operations; show those (what it is made of, how far each is)
             * rather than provenance rows, which is what makes a multi-stage craft legible here. One that crosses to
             * a federated network says instead where it has got to.
             */
            if (FederatedOperation.KIND.equals(op.kind())) {
                Draw.text(g, font(), op.machine(), cx + 6, cy + DETAIL_Y + 28, ACCENT2());
                Draw.text(g, font(), font().plainSubstrByWidth(op.failureText().map(Component::getString).orElse(""),
                        cw - 12), cx + 6, cy + DETAIL_Y + 38, DIM());
            } else if (!op.subs().isEmpty()) {
                subRows(g, cx, cy + DETAIL_Y + 28, op.subs());
            } else {
                final List<OperationRecord.MoveRow> mv = op.moves();
                if (!mv.isEmpty()) {
                    moveRow(g, cx, cy + DETAIL_Y + 28, mv.get(0));
                    if (mv.size() == 2) {
                        moveRow(g, cx, cy + DETAIL_Y + 38, mv.get(1));
                    } else if (mv.size() > 2) {
                        Draw.text(g, font(), GameText.resolve(TerminalUpkeepTexts.MORE_SOURCES.with(mv.size() - 1)),
                                cx + 6, cy + DETAIL_Y + 38, DIM());
                    }
                }
            }
        }
    }

    /** Up to two sub-operation rows ("stage  moved/planned") plus a "+N more" line, in the detail box. */
    private void subRows(final GuiGraphics g, final int cx, final int ry, final List<OperationRecord.SubRow> subs) {
        final int show = Math.min(2, subs.size());
        for (int i = 0; i < show; i++) {
            final OperationRecord.SubRow s = subs.get(i);
            final String name = font().plainSubstrByWidth(OperationPalette.rowText(s), 90);
            final String prog = s.moved() + "/" + s.planned();
            Draw.text(g, font(), name, cx + 6, ry + i * 10, TEXT());
            Draw.text(g, font(), prog, cx + 100, ry + i * 10, subStateColor(s.state()));
        }
        if (subs.size() > show) {
            Draw.text(g, font(), GameText.resolve(TerminalUpkeepTexts.MORE_STAGES.with(subs.size() - show)),
                    cx + 6, ry + show * 10, DIM());
        }
    }

    private int subStateColor(final byte state) {
        return switch (state) {
            case OperationRecord.SubRow.SUB_COMPLETED -> statusColor(OperationRecord.STATUS_COMPLETED);
            case OperationRecord.SubRow.SUB_STREAMING -> statusColor(OperationRecord.STATUS_PROCESSING);
            case OperationRecord.SubRow.SUB_READING -> statusColor(OperationRecord.STATUS_WAITING);
            case OperationRecord.SubRow.SUB_FAILED -> statusColor(OperationRecord.STATUS_FAILED);
            default -> DIM();
        };
    }

    private void opListRow(final GuiGraphics g, final int cx, final int ry, final int cw,
                           final OperationRecord op) {
        final byte type = op.type();
        Draw.text(g, font(), opTypeLabel(type), cx + 4, ry, opTypeColor(type));
        final String q = fmt(op.moved());
        // One that crosses to a federated network says where, beside how much has come.
        final String where = FederatedOperation.KIND.equals(op.kind()) ? op.machine() : "";
        final int whereW = where.isEmpty() ? 0 : font().width(where) + 6;
        final int nameW = Math.max(0, cw - 44 - font().width(q) - whereW - 8);
        final String name = font().plainSubstrByWidth(op.name().getString(), nameW);
        Draw.text(g, font(), name, cx + 44, ry, TEXT());
        if (!where.isEmpty()) {
            Draw.text(g, font(), where, cx + cw - font().width(q) - whereW - 4, ry, DIM());
        }
        Draw.text(g, font(), q, cx + cw - font().width(q) - 4, ry, statusColor(op.status()));
    }
}
