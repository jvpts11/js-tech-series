/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.operation.OperationPlaces;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.program.OperationPalette;
import dev.jstech.computers.wan.FederatedOperation;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;

/**
 * The Operations tab of the Network Interactor: what the network is doing and what it has just done.
 *
 * <p>Two lists arrive from the machine and read as one. The ones under way come first and the ones already
 * finished after them, because a player opening this tab is almost always asking about something happening
 * now, and a log that buried it under yesterday's crafts would be answering a question nobody asked.
 *
 * <p>A row says four things at a glance: whether it is live, what kind of Operation it is, what it is on,
 * and where it has got to. Opening one shows how much of what it asked for has moved, and then either the
 * machines sharing the work or the places the items came from, depending on which of the two it has.
 *
 * <p>The short and long names of a status live here rather than with the status itself, because they are
 * what this tab shows and nothing else reads them. The colours say the same thing a second way: green for
 * finished, amber for still going, red for anything that ended badly.
 */
final class InteractorOps {

    /** What the network has finished lately, and what it is doing now. */
    private final List<OperationRecord> recent = new ArrayList<>();
    private final List<OperationRecord> active = new ArrayList<>();

    /** The Operation whose detail is showing, or null while none is; the list shifts as Operations finish. */
    private UUID selectedId;

    /** How many of a supercomputer's parallel craft slots are taken, and how many it has. */
    private int slotsUsed;
    private int slotsTotal;

    private final NetworkInteractorApp app;

    /** The least of a craft step's name worth showing: under it, two steps read the same. */
    private static final int STEP_NAME_W = 42;

    InteractorOps(final NetworkInteractorApp app) {
        this.app = app;
    }

    /** The short word a row ends with, which is where an Operation has got to. */
    static String statusShort(final byte status) {
        return GameText.resolve(switch (status) {
            case OperationRecord.STATUS_COMPLETED -> NetworkInteractorTexts.SHORT_DONE;
            case OperationRecord.STATUS_PARTIAL -> NetworkInteractorTexts.SHORT_PARTIAL;
            case OperationRecord.STATUS_FAILED -> NetworkInteractorTexts.SHORT_FAILED;
            case OperationRecord.STATUS_PROCESSING -> NetworkInteractorTexts.SHORT_RUNNING;
            case OperationRecord.STATUS_WAITING -> NetworkInteractorTexts.SHORT_WAITING;
            case OperationRecord.STATUS_RESOURCE_LOCKED -> NetworkInteractorTexts.SHORT_LOCKED;
            case OperationRecord.STATUS_PENDING -> NetworkInteractorTexts.SHORT_PENDING;
            default -> NetworkInteractorTexts.SHORT_DROPPED;
        });
    }

    /**
     * The word a row of the list ends with: where it has got to, or for a live order paused, that it is held. One
     * waiting to resume reads as waiting.
     */
    static String rowWord(final OperationRecord op, final boolean live) {
        return live && op.hold() == OperationRecord.HOLD_PAUSED
                ? GameText.resolve(NetworkInteractorTexts.SHORT_HELD) : statusShort(op.status());
    }

    /** The same thing written out, for the detail panel where there is room for it. */
    static String statusLong(final byte status) {
        return GameText.resolve(switch (status) {
            case OperationRecord.STATUS_COMPLETED -> NetworkInteractorTexts.COMPLETED;
            case OperationRecord.STATUS_PARTIAL -> NetworkInteractorTexts.COMPLETED_PARTIAL;
            case OperationRecord.STATUS_FAILED -> NetworkInteractorTexts.FAILED;
            case OperationRecord.STATUS_PROCESSING -> NetworkInteractorTexts.PROCESSING;
            case OperationRecord.STATUS_WAITING -> NetworkInteractorTexts.WAITING;
            case OperationRecord.STATUS_RESOURCE_LOCKED -> NetworkInteractorTexts.RESOURCE_LOCKED;
            case OperationRecord.STATUS_PENDING -> NetworkInteractorTexts.PENDING;
            default -> NetworkInteractorTexts.DISCARDED;
        });
    }

    /** Green for finished, amber for still going, red for anything that ended badly. */
    static int statusColor(final byte status) {
        final InteractorPalette.Colours c = InteractorPalette.get();
        return switch (status) {
            case OperationRecord.STATUS_COMPLETED -> c.online();
            case OperationRecord.STATUS_PARTIAL, OperationRecord.STATUS_PROCESSING, OperationRecord.STATUS_WAITING,
                 OperationRecord.STATUS_PENDING -> c.opPending();
            case OperationRecord.STATUS_FAILED, OperationRecord.STATUS_RESOURCE_LOCKED,
                 OperationRecord.STATUS_DISCARDED -> c.opFailed();
            default -> c.opOther();
        };
    }

    /** Where one machine's share of a distributed Operation has got to. */
    static String subStateLabel(final byte state) {
        return GameText.resolve(switch (state) {
            case 1 -> NetworkInteractorTexts.SUB_READING;
            case 2 -> NetworkInteractorTexts.SUB_STREAMING;
            case 3 -> NetworkInteractorTexts.SUB_DONE;
            case OperationRecord.SubRow.SUB_FAILED -> NetworkInteractorTexts.STEP_FAILED;
            default -> NetworkInteractorTexts.SUB_QUEUED;
        });
    }

    /** Every Operation the tab lists: the live ones first, then the recent log. */
    List<OperationRecord> all() {
        final List<OperationRecord> out = new ArrayList<>(active.size() + recent.size());
        out.addAll(active);
        out.addAll(recent);
        return out;
    }

    /** The log the machine has just sent. */
    void setRecent(final List<OperationRecord> ops) {
        recent.clear();
        recent.addAll(ops);
    }

    /** What the machine is doing now, with how much of a supercomputer's parallel capacity it is using. */
    void setActive(final List<OperationRecord> ops, final int used, final int total) {
        active.clear();
        active.addAll(ops);
        slotsUsed = used;
        slotsTotal = total;
    }

    /** The row whose detail is showing, or -1. */
    int selected() {
        if (selectedId == null) {
            return -1;
        }
        for (int i = 0; i < active.size(); i++) {
            if (active.get(i).id().equals(selectedId)) {
                return i;
            }
        }
        for (int i = 0; i < recent.size(); i++) {
            if (recent.get(i).id().equals(selectedId)) {
                return active.size() + i;
            }
        }
        // Not listed (yet): the active and recent lists arrive separately, so the id is kept for the next look.
        return -1;
    }

    /** Puts the detail away, which leaving the tab does. */
    void clearSelection() {
        selectedId = null;
    }

    /** How many Operations are live, which the network's own card reports. */
    int liveCount() {
        return active.size();
    }

    /** What the tab's caption says it is showing. */
    String caption() {
        return GameText.resolve(NetworkInteractorTexts.OPS_CAPTION.with(active.size(), recent.size()));
    }

    /** The strip above the list: a supercomputer's craft capacity, or a word when there is nothing to show. */
    void renderHeader(final GuiGraphics g, final Font font, final int listLeft, final int gridTop) {
        // Supercomputer parallel craft-slot capacity, amber once every slot is taken.
        if (slotsTotal > 0) {
            Texts.small(g, font,
                    GameText.resolve(NetworkInteractorTexts.SUPERCOMPUTER_SLOTS.with(slotsUsed, slotsTotal)),
                    listLeft + 2, gridTop - 9,
                    slotsUsed >= slotsTotal ? InteractorPalette.get().amber() : app.panelSkin().dim());
        }
        if (all().isEmpty()) {
            Texts.small(g, font, GameText.resolve(NetworkInteractorTexts.NO_OPERATIONS), listLeft + 2, gridTop + 4,
                    app.panelSkin().dim());
        }
    }

    /** One row: a live mark, the kind of Operation, what it is on, and where it has got to. */
    void renderRow(final GuiGraphics g, final UiContext ctx, final OperationRecord op, final int index,
                   final int x, final int y, final int w, final int h, final boolean hovered,
                   final boolean picked) {
        final boolean live = index < active.size();
        final InteractorPalette.Colours c = InteractorPalette.get();
        if (op.id().equals(selectedId)) {
            g.fill(x, y, x + w, y + h, c.rowChosen());
        } else if (hovered) {
            g.fill(x, y, x + w, y + h, c.rowHover());
        }
        g.fill(x + 1, y + 4, x + 4, y + 7, live ? c.live() : c.idle());
        final Font font = ctx.font();
        final String type = OperationPalette.labelFor(op.type());
        Draw.text(g, font, type, x + 7, y + 2, OperationPalette.colorFor(op.type()));
        final int nameX = x + 8 + font.width(type) + 3;
        final String st = rowWord(op, live);
        final int stW = font.width(st);
        // A crossing says where it goes; any other Operation where it took and put its items, by database and table.
        final String whereName = FederatedOperation.KIND.equals(op.kind()) ? op.machine()
                : OperationPlaces.of(op.statement(), GameText.resolve(NetworkInteractorTexts.OPS_THIS_COMPUTER));
        final String name = op.name().getString();
        /*
         * Both whole when the row has the room. Where it has not, the name takes what it needs up to two thirds, for
         * it is what a player looks for, and the place takes the rest; either cut is said whole under the cursor.
         */
        final int room = Math.max(0, x + w - stW - 6 - nameX);
        final int nameNeeds = font.width(name);
        final int whereNeeds = whereName.isEmpty() ? 0 : font.width(whereName) + 6;
        final int nameW = whereNeeds == 0 ? room
                : nameNeeds + whereNeeds <= room ? nameNeeds : Math.min(nameNeeds, room * 2 / 3);
        app.cut().draw(g, font, name, nameX, y + 2, nameW, ctx.skin().text());
        final int whereRoom = Math.min(whereNeeds, room - nameW) - 6;
        if (whereNeeds > 0 && whereRoom >= font.width("W..")) {
            app.cut().draw(g, font, whereName, x + w - stW - whereRoom - 6, y + 2, whereRoom, ctx.skin().dim());
        }
        Draw.text(g, font, st, x + w - stW - 2, y + 2, statusColor(op.status()));
    }

    /** Clicking a row opens its detail, and clicking the open one closes it again. */
    void clicked(final int index, final int button, final double mx, final double my) {
        final List<OperationRecord> all = all();
        final UUID clicked = index < 0 || index >= all.size() ? null : all.get(index).id();
        selectedId = clicked == null || clicked.equals(selectedId) ? null : clicked;
    }

    /** The picked Operation's detail: amounts, status, and either its machines or where its items came from. */
    void renderDetails(final GuiGraphics g, final Font font, final int dx, final int dy, final int dw,
                       final int dh) {
        final List<OperationRecord> all = all();
        final int px = dx + 5;
        final int selected = selected();
        if (selected < 0) {
            app.renderNetworkCardIn(g, font, dx, dy, dw, dh);
            return;
        }
        final OperationRecord op = all.get(selected);
        int py = app.panelHeaderIn(g, font, dx, dy, dw, op.key(), op.name().getString(),
                OperationPalette.labelFor(op.type()), OperationPalette.colorFor(op.type()), false);
        Texts.small(g, font, GameText.resolve(NetworkInteractorTexts.MOVED.with(
                NetworkInteractorApp.formatCount(op.moved()), NetworkInteractorApp.formatCount(op.requested()))),
                px, py, app.panelSkin().text());
        py += 10;
        final boolean live = selected < active.size();
        final TextKey held = !live ? null : op.hold() == OperationRecord.HOLD_PAUSED ? NetworkInteractorTexts.PAUSED
                : op.hold() == OperationRecord.HOLD_RESUMING ? NetworkInteractorTexts.RESUMING : null;
        Texts.small(g, font, held == null ? statusLong(op.status()) : GameText.resolve(held), px, py,
                statusColor(op.status()));
        py += 12;
        if (held != null) {
            // What being held means for it: what goes on and what does not, and what it does next.
            final String note = GameText.resolve(held == NetworkInteractorTexts.PAUSED
                    ? pausedNote(op.type()).text()
                    : NetworkInteractorTexts.RESUMING_NOTE.with(op.subs().size()));
            py -= 2;
            for (final FormattedText line : font.getSplitter().splitLines(note, Texts.smallFits(dw - 10),
                    Style.EMPTY)) {
                Texts.small(g, font, line.getString(), px, py, app.panelSkin().dim());
                py += 9;
            }
            py += 3;
        }
        if (live) {
            // Pause (or Resume) and Cancel, between where it has got to and its steps.
            py += app.placeOpButtons(px, py, dw, op);
        }
        final String statement = op.statement();
        if (!statement.isEmpty()) {
            // The exact statement that made it, typed or built, with Copy query and Open in the studio.
            py = app.sectionRuleIn(g, font, px, py, dw, GameText.resolve(NetworkInteractorTexts.QUERY));
            for (final FormattedText line : font.getSplitter().splitLines(statement, Texts.smallFits(dw - 10),
                    Style.EMPTY)) {
                Texts.small(g, font, line.getString(), px, py, InteractorPalette.get().link());
                py += 9;
            }
            py += 2;
            py += app.placeQueryButtons(px, py, dw, statement);
            // One that did not go through whole may run again, as RETRY OPERATION runs it.
            if (!live && OperationPalette.retriable(op.status())) {
                py += app.placeRetryButton(px, py, dw, op);
            }
        }
        if (!FederatedOperation.KIND.equals(op.kind()) && op.failureText().isPresent()) {
            // Why it ended as it did, in the status's colour, under it: a craft names its step and its machine.
            for (final FormattedText line : font.getSplitter().splitLines(op.failureText().get().getString(),
                    Texts.smallFits(dw - 10), Style.EMPTY)) {
                Texts.small(g, font, line.getString(), px, py, statusColor(op.status()));
                py += 9;
            }
            py += 3;
        }
        if (FederatedOperation.KIND.equals(op.kind())) {
            // Where a crossing has got to: on the line, waiting for the far side, or what became of it.
            py = app.sectionRuleIn(g, font, px, py, dw, GameText.resolve(NetworkInteractorTexts.CROSSING_TO
                    .with(op.machine())));
            final String note = op.failureText().map(Component::getString).orElse("");
            for (final FormattedText line : font.getSplitter().splitLines(note, Texts.smallFits(dw - 10),
                    Style.EMPTY)) {
                Texts.small(g, font, line.getString(), px, py, app.panelSkin().text());
                py += 9;
            }
            return;
        }
        if (!op.subs().isEmpty() && op.type() == OperationRecord.TYPE_CRAFT) {
            py = app.sectionRuleIn(g, font, px, py, dw, GameText.resolve(NetworkInteractorTexts.SUBOPERATIONS));
            renderCraftSteps(g, font, op.subs(), px, py, dw, dy + dh);
            return;
        }
        if (!op.subs().isEmpty()) {
            py = app.sectionRuleIn(g, font, px, py, dw, GameText.resolve(NetworkInteractorTexts.SUBOPERATIONS));
            for (final var sub : op.subs()) {
                if (py > dy + dh - 9) {
                    break;
                }
                final String line = GameText.resolve(NetworkInteractorTexts.SUB_LINE.with(OperationPalette.rowText(sub),
                        sub.moved(), sub.planned(), subStateLabel(sub.state())));
                Texts.small(g, font, Texts.trim(font, line, Texts.smallFits(dw - 10)), px, py,
                        app.panelSkin().text());
                py += 9;
            }
            return;
        }
        if (!op.moves().isEmpty()) {
            py = app.sectionRuleIn(g, font, px, py, dw, GameText.resolve(NetworkInteractorTexts.SOURCES));
            for (final var mv : op.moves()) {
                if (py > dy + dh - 9) {
                    break;
                }
                Texts.small(g, font, Texts.trim(font, mv.from() + " " + mv.qty() + " -> " + mv.to(),
                        Texts.smallFits(dw - 10)), px, py, app.panelSkin().text());
                py += 9;
            }
        }
    }

    /* What being paused means for an Operation of {@code type}: a craft has steps and machines, and the others none. */
    private static TextKey pausedNote(final byte type) {
        return switch (type) {
            case OperationRecord.TYPE_CRAFT -> NetworkInteractorTexts.PAUSED_NOTE;
            case OperationRecord.TYPE_SCRUB -> NetworkInteractorTexts.PAUSED_SCRUB;
            case OperationRecord.TYPE_LOCK -> NetworkInteractorTexts.PAUSED_LOCK;
            case OperationRecord.TYPE_TRAIN -> NetworkInteractorTexts.PAUSED_TRAIN;
            case OperationRecord.TYPE_COMPOSED -> NetworkInteractorTexts.PAUSED_COMPOSED;
            default -> NetworkInteractorTexts.PAUSED_MOVE;
        };
    }

    /*
     * A craft's steps, one a line from {@code py} down to {@code bottom}: its number and its recipe's name on the
     * left, its runs and where it has got to on the right, done in green, failed in red, running in amber. Numbered as
     * a failure counts them, what comes from federated networks first. Only whole lines are drawn; when they do not
     * all fit, the last says how many more there are, and the step that failed is kept in sight.
     */
    private void renderCraftSteps(final GuiGraphics g, final Font font, final List<OperationRecord.SubRow> steps,
                                  final int px, final int top, final int dw, final int bottom) {
        final InteractorPalette.Colours c = InteractorPalette.get();
        final int numberW = Texts.smallWidth(font, "00 ");
        final int fit = Math.max(0, (bottom - top - 2) / 9);
        int from = 0;
        int shown = Math.min(steps.size(), fit);
        if (steps.size() > fit && fit > 1) {
            shown = fit - 1;
            final int failed = failedStep(steps);
            if (failed >= shown) {
                from = failed - shown + 1;
            }
        }
        int py = top;
        for (int i = from; i < from + shown; i++) {
            final OperationRecord.SubRow step = steps.get(i);
            final String kind = step.type() == 0 ? "" : OperationPalette.labelFor(step.type());
            final int nameX = px + numberW + (kind.isEmpty() ? 0 : Texts.smallWidth(font, kind + " "));
            final String runs = NetworkInteractorApp.formatCount(step.moved()) + "/"
                    + NetworkInteractorApp.formatCount(step.planned());
            final String whole = GameText.resolve(NetworkInteractorTexts.STEP_STATE.with(
                    NetworkInteractorApp.formatCount(step.moved()), NetworkInteractorApp.formatCount(step.planned()),
                    GameText.resolve(stepWord(step.state()))));
            /*
             * In a narrow pane the runs alone, whose colour says how the step stands: the word beside them would leave
             * the recipe's name a letter or two, and two steps could not be told apart.
             */
            final int nameRoom = px + dw - 14 - nameX;
            final String state = nameRoom - Texts.smallWidth(font, whole)
                    >= Math.min(STEP_NAME_W, Texts.smallWidth(font, step.server())) ? whole : runs;
            final int stateW = Texts.smallWidth(font, state);
            // A paused step is dim, as one that waits its turn.
            final int colour = switch (step.state()) {
                case OperationRecord.SubRow.SUB_COMPLETED -> c.online();
                case OperationRecord.SubRow.SUB_FAILED -> c.opFailed();
                case OperationRecord.SubRow.SUB_STREAMING -> c.opPending();
                default -> app.panelSkin().dim();
            };
            Texts.small(g, font, String.valueOf(i + 1), px, py, app.panelSkin().dim());
            // Its kind in its colour before its name, as the Operations list shows an Operation's.
            if (!kind.isEmpty()) {
                Texts.small(g, font, kind, px + numberW, py, OperationPalette.colorFor(step.type()));
            }
            Texts.small(g, font, Texts.trim(font, step.server(), Texts.smallFits(nameRoom - stateW)),
                    nameX, py, step.state() == OperationRecord.SubRow.SUB_FAILED ? c.opFailed()
                            : app.panelSkin().text());
            Texts.small(g, font, state, px + dw - 10 - stateW, py, colour);
            py += 9;
        }
        // Only where a row was kept for it: a pane with room for one line shows that step and nothing under it.
        if (shown < steps.size() && shown > 0 && shown < fit) {
            Texts.small(g, font, GameText.resolve(NetworkInteractorTexts.MORE.with(steps.size() - shown)), px, py,
                    app.panelSkin().dim());
        }
    }

    /* The first step that failed, or -1 when none has. */
    private static int failedStep(final List<OperationRecord.SubRow> steps) {
        for (int i = 0; i < steps.size(); i++) {
            if (steps.get(i).state() == OperationRecord.SubRow.SUB_FAILED) {
                return i;
            }
        }
        return -1;
    }

    /*
     * A craft step's word for where it has got to. A craft logged before its steps were told apart marked the ones
     * not reached as reading: they wait.
     */
    private static TextKey stepWord(final byte state) {
        return switch (state) {
            case OperationRecord.SubRow.SUB_COMPLETED -> NetworkInteractorTexts.SUB_DONE;
            case OperationRecord.SubRow.SUB_FAILED -> NetworkInteractorTexts.STEP_FAILED;
            case OperationRecord.SubRow.SUB_STREAMING -> NetworkInteractorTexts.STEP_RUNNING;
            case OperationRecord.SubRow.SUB_PAUSED -> NetworkInteractorTexts.STEP_PAUSED;
            default -> NetworkInteractorTexts.STEP_WAITING;
        };
    }
}
