/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli.interac;

import dev.jstech.computers.program.cli.CliText;
import dev.jstech.computers.program.cli.CliTexts;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * What the full-screen view shows, read off the machine.
 *
 * <p>The machine says what is on the screen and the terminal only lays it out, which is how the view at a monitor,
 * in a window on a desktop, and over a session opened on another machine is one and the same view. It is also what
 * keeps the network out of the terminal: nothing of it is held there between one key and the next.
 *
 * <p>Its words are handed over still to be put in a language, so the terminal shows them in its player's; what a
 * search looks through is the machine's own, English.
 */
@TextHolder
public final class InteracView {

    /** What marks an action as one to carry out rather than one still being typed. */
    public static final String NOW = "!";

    private static final TextKey NO_NETWORK = TextKey.of("jsc.cli.interac.view.no_network", "no network");
    private static final TextKey HELD = TextKey.of("jsc.cli.interac.view.held", "%s held");
    private static final TextKey SERVERS_SHORT = TextKey.of("jsc.cli.interac.view.servers_short", "%s srv");
    private static final TextKey OPS_ONE_SHORT = TextKey.of("jsc.cli.interac.view.ops_one_short", "%s op");
    private static final TextKey OPS_MANY_SHORT = TextKey.of("jsc.cli.interac.view.ops_many_short", "%s ops");
    private static final TextKey SERVERS_WIDE = TextKey.of("jsc.cli.interac.view.servers_wide", "%s servers");
    private static final TextKey IN_FLIGHT = TextKey.of("jsc.cli.interac.view.in_flight", "%s in flight");
    private static final TextKey MAINFRAME_UP = TextKey.of("jsc.cli.interac.view.mainframe_up", "Mainframe up");
    private static final TextKey NO_MAINFRAME = TextKey.of("jsc.cli.interac.view.no_mainframe", "no Mainframe");
    private static final TextKey PERCENT_FULL = TextKey.of("jsc.cli.interac.view.percent_full", "%s%% full");
    private static final TextKey LOCK_DETAIL = TextKey.of("jsc.cli.interac.view.lock_detail", "%s · %s · %s");
    private static final TextKey LOCK_FOREVER = TextKey.of("jsc.cli.interac.view.lock_forever", "until unlocked");
    private static final TextKey STARRED = TextKey.of("jsc.cli.interac.view.starred", "starred");
    private static final TextKey NOTHING_HERE = TextKey.of("jsc.cli.interac.view.nothing_here", "nothing here");
    private static final TextKey HOLDING = TextKey.of("jsc.cli.interac.view.holding", "holding");
    private static final TextKey FILLED = TextKey.of("jsc.cli.interac.view.filled", "filled");
    private static final TextKey HELD_BY = TextKey.of("jsc.cli.interac.view.held_by", "Held by");
    private static final TextKey ASK_GET =
            TextKey.of("jsc.cli.interac.view.ask_get", "Into your hands, how many %s? %s_");
    private static final TextKey ASK_LOCAL =
            TextKey.of("jsc.cli.interac.view.ask_local", "Into this computer, how many %s? %s_");
    private static final TextKey ASK_CRAFT = TextKey.of("jsc.cli.interac.view.ask_craft", "Make how many %s? %s_");
    private static final TextKey ASK_LOCK = TextKey.of("jsc.cli.interac.view.ask_lock", "Hold back how many %s? %s_");
    private static final TextKey NOTHING_TO_ACT_ON =
            TextKey.of("jsc.cli.interac.view.nothing_to_act_on", "there is nothing here to do that to");
    private static final TextKey NOT_CALLED =
            TextKey.of("jsc.cli.interac.view.not_called", "nothing here is called %s");
    private static final TextKey ONLY_OPERATIONS =
            TextKey.of("jsc.cli.interac.view.only_operations", "only an operation can be called off");
    private static final TextKey NOTHING_IN_FLIGHT =
            TextKey.of("jsc.cli.interac.view.nothing_in_flight", "nothing is in flight");

    /** How many rows a tab gathers before it stops, which is far more than a glass holds. */
    private static final int MOST_ROWS = 256;

    private InteracView() {
    }

    /**
     * What is on the screen for that state: carries out what was asked of it, gathers the rows of the tab that is
     * up, and says what the picked row is.
     *
     * <p>How big the glass is is part of the state, because the glass asking for it is what says so and the machine
     * answering has none of its own; the rows that are not on that glass are counted and stay here.
     */
    public static InteracScreen.Data screen(final ICliComputer computer, final InteracState state) {
        final Text message = act(computer, state);
        final List<InteracScreen.Row> rows = rowsOf(computer, state);
        final int picked = Math.min(state.selected(), Math.max(0, rows.size() - 1));
        final int first = Math.min(rows.size(), InteracScreen.firstShown(state.picking(picked)));
        final int last = Math.min(rows.size(), first + InteracScreen.bodyRows(state));
        return new InteracScreen.Data(glance(computer, state), rows.subList(first, last), first, rows.size(), picked,
                aside(computer, state, rows, picked), message, asking(state, rows, picked));
    }

    /**
     * The network at a glance, for the bar along the top: what the status page of the window says.
     *
     * <p>Said in fewer words on a glass with no room for them all, and the one word that never goes is the
     * one about the Mainframe being away: everything else is a number a player can read off the list.
     */
    private static List<Text> glance(final ICliComputer computer, final InteracState state) {
        final ICliComputer.NetSummary net = computer.network();
        if (!net.linked()) {
            return List.of(NO_NETWORK.text());
        }
        final int ops = computer.activeOps().size();
        final Text held = HELD.with(CliText.group(computer.networkUse().stored()));
        if (!InteracScreen.showsPanel(state.columns())) {
            final List<Text> few = new ArrayList<>(List.of(SERVERS_SHORT.with(net.servers()), held,
                    (ops == 1 ? OPS_ONE_SHORT : OPS_MANY_SHORT).with(ops)));
            if (!net.mainframePresent()) {
                few.add(NO_MAINFRAME.text());
            }
            return few;
        }
        return List.of(SERVERS_WIDE.with(net.servers()), held, IN_FLIGHT.with(ops),
                (net.mainframePresent() ? MAINFRAME_UP : NO_MAINFRAME).text());
    }

    /** The rows of the tab that is up, narrowed by what is being searched for. */
    private static List<InteracScreen.Row> rowsOf(final ICliComputer computer, final InteracState state) {
        return switch (state.tab()) {
            case InteracState.TAB_SERVERS -> servers(computer, state.search());
            case InteracState.TAB_LOCKED -> locks(computer, state.search());
            case InteracState.TAB_OPS -> operations(computer, state.search());
            case InteracState.TAB_STARRED -> favourites(computer, state.search());
            default -> items(InteracRows.search(computer, state.search(), "count", MOST_ROWS), "");
        };
    }

    private static List<InteracScreen.Row> items(final List<ICliComputer.StoredItem> stock,
                                                 final String search) {
        final List<InteracScreen.Row> rows = new ArrayList<>();
        for (final ICliComputer.StoredItem row : InteracRows.filtered(stock, search, "count")) {
            rows.add(new InteracScreen.Row(row.name(), CliText.group(row.quantity()), row.detail(), row.id()));
        }
        return rows;
    }

    /* A row for each lock taken by hand: what and how much, and beside it its name, who took it and its time left. */
    private static List<InteracScreen.Row> locks(final ICliComputer computer, final String search) {
        final List<InteracScreen.Row> rows = new ArrayList<>();
        for (final ICliComputer.LockRow lock : computer.lockRows()) {
            if (!matches(lock.item().english(), search) && !matches(lock.name(), search)) {
                continue;
            }
            rows.add(new InteracScreen.Row(lock.item(), CliText.group(lock.quantity()), LOCK_DETAIL.with(
                    lock.name().isEmpty() ? "-" : lock.name(), lock.owner().isEmpty() ? "-" : lock.owner(),
                    lock.left().isEmpty() ? LOCK_FOREVER : lock.left()), lock.id()));
        }
        return rows;
    }

    private static List<InteracScreen.Row> servers(final ICliComputer computer, final String search) {
        final List<InteracScreen.Row> rows = new ArrayList<>();
        for (final ICliComputer.ServerUse use : computer.servers()) {
            if (!matches(use.name(), search)) {
                continue;
            }
            final long room = Math.max(1L, use.capacity());
            rows.add(new InteracScreen.Row(use.name(), CliText.group(use.stored()),
                    PERCENT_FULL.with(Math.round(100.0 * use.stored() / room))));
        }
        return rows;
    }

    private static List<InteracScreen.Row> operations(final ICliComputer computer, final String search) {
        final List<InteracScreen.Row> rows = new ArrayList<>();
        for (final ICliComputer.ActiveOp op : operationsMatching(computer, search)) {
            rows.add(new InteracScreen.Row(op.type().toLowerCase(Locale.ROOT) + " " + op.item(),
                    CliText.group(op.progress()) + "/" + CliText.group(op.total()),
                    Text.literal(op.status().toLowerCase(Locale.ROOT))));
        }
        return rows;
    }

    /**
     * What this computer has starred, with how much of each the network holds now.
     *
     * <p>A star is kept as the kind of thing and its identifier, which is not what a player calls it, so each
     * one is asked after by name here: a starred row reads like any other row of the list.
     */
    private static List<InteracScreen.Row> favourites(final ICliComputer computer, final String search) {
        final List<InteracScreen.Row> rows = new ArrayList<>();
        for (final String starred : computer.favourites()) {
            final String id = starred.contains("|") ? starred.substring(starred.indexOf('|') + 1) : starred;
            final List<ICliComputer.ItemMatch> found = computer.matching(id);
            final String name = found.isEmpty() ? id : found.get(0).name();
            if (!matches(name + " " + id, search)) {
                continue;
            }
            rows.add(new InteracScreen.Row(Text.literal(name),
                    found.isEmpty() ? "-" : CliText.group(found.get(0).quantity()), STARRED.text(),
                    found.isEmpty() ? "" : found.get(0).id()));
        }
        return rows;
    }

    /**
     * The panel beside the list: what the picked row is, where it is held and what makes it.
     *
     * <p>The first line is the name, since the list has its own headings and this panel stands beside them.
     * A tab whose rows are not things the network holds says what its row is instead of asking after an item
     * that does not exist.
     */
    private static List<InteracScreen.Line> aside(final ICliComputer computer, final InteracState state,
                                                  final List<InteracScreen.Row> rows, final int picked) {
        if (!InteracScreen.showsPanel(state.columns())) {
            /* No panel is drawn on a glass this narrow, so nothing is asked of the network to fill one. */
            return List.of();
        }
        if (rows.isEmpty()) {
            return List.of(new InteracScreen.Line(NOTHING_HERE.text()));
        }
        final InteracScreen.Row row = rows.get(picked);
        if (state.tab() == InteracState.TAB_SERVERS) {
            return List.of(new InteracScreen.Line(row.name()), new InteracScreen.Line(Text.EMPTY),
                    new InteracScreen.Line(HOLDING.text(), Text.literal(row.count()), false),
                    new InteracScreen.Line(FILLED.text(), row.detail(), false));
        }
        // An operation's row opens with what it does, and what it does that to is what the panel is about.
        final String said = row.name().english();
        final Text named = state.tab() == InteracState.TAB_OPS
                ? Text.literal(said.substring(said.indexOf(' ') + 1)) : row.name();
        final String id = idOf(computer, row, named.english());
        if (id.isEmpty()) {
            return List.of(new InteracScreen.Line(named), new InteracScreen.Line(Text.EMPTY),
                    new InteracScreen.Line(row.detail()));
        }
        return detail(computer.itemDetail(id), named);
    }

    /** One item written out for the panel: what it is, who holds it, what makes it and what it goes into. */
    private static List<InteracScreen.Line> detail(final ICliComputer.ItemDetail detail, final Text named) {
        final List<InteracScreen.Line> out = new ArrayList<>();
        out.add(new InteracScreen.Line(named));
        out.add(new InteracScreen.Line(Text.literal(detail.id())));
        out.add(new InteracScreen.Line(Text.EMPTY));
        out.add(new InteracScreen.Line(HELD_BY.text(), Text.literal(CliText.group(detail.stored())), false));
        for (final ICliComputer.Holding holding : detail.where()) {
            out.add(new InteracScreen.Line(Text.literal(holding.server()),
                    Text.literal(CliText.group(holding.quantity())), true));
        }
        added(out, InteracCommand.MADE_FROM, detail.madeBy());
        added(out, InteracCommand.USED_IN, detail.usedIn());
        return out;
    }

    /** One of a detail's lists under its heading, and nothing at all when it is empty. */
    private static void added(final List<InteracScreen.Line> out, final TextKey heading, final List<Text> lines) {
        if (lines.isEmpty()) {
            return;
        }
        out.add(new InteracScreen.Line(Text.EMPTY));
        out.add(new InteracScreen.Line(heading.text()));
        for (int i = 0; i < lines.size() && i < 3; i++) {
            out.add(new InteracScreen.Line(lines.get(i), Text.EMPTY, true));
        }
    }

    /** The question standing at the foot, when one is. */
    private static Text asking(final InteracState state, final List<InteracScreen.Row> rows, final int picked) {
        if (state.action().isEmpty() || state.action().endsWith(NOW) || rows.isEmpty()) {
            return Text.EMPTY;
        }
        final Text name = rows.get(picked).name();
        return switch (state.action()) {
            case "get" -> ASK_GET.with(name, state.amount());
            case "local" -> ASK_LOCAL.with(name, state.amount());
            case "craft" -> ASK_CRAFT.with(name, state.amount());
            case "lock" -> ASK_LOCK.with(name, state.amount());
            default -> Text.EMPTY;
        };
    }

    /**
     * Carries out what the state says was asked for, and says what came of it.
     *
     * <p>Only an action marked as one to carry out is acted on: while a number is still being typed the
     * question stands at the foot and nothing has happened to the network yet.
     */
    private static Text act(final ICliComputer computer, final InteracState state) {
        if (!state.action().endsWith(NOW)) {
            return Text.EMPTY;
        }
        final String what = state.action().substring(0, state.action().length() - 1);
        if ("put".equals(what)) {
            return computer.storeFromHand(Math.max(0L, state.amount())).message();
        }
        final List<InteracScreen.Row> rows = rowsOf(computer, state);
        if (rows.isEmpty()) {
            return NOTHING_TO_ACT_ON.text();
        }
        if ("stop".equals(what)) {
            return stop(computer, state, rows.size());
        }
        final InteracScreen.Row row = rows.get(Math.min(state.selected(), rows.size() - 1));
        final String id = idOf(computer, row, row.name().english());
        if (id.isEmpty()) {
            return CliTexts.SAID_BY.with("interac", NOT_CALLED.with(row.name()));
        }
        final long many = Math.max(1L, state.amount());
        return switch (what) {
            case "get" -> computer.takeToHand(id, many).message();
            case "local" -> computer.select(id, many).message();
            case "craft" -> computer.craft(id, many).message();
            case "lock" -> computer.lock(id, many).message();
            case "unlock" -> computer.unlock(id).message();
            case "fav" -> computer.setConfig(
                    computer.favourites().contains("item|" + id) ? "unfavourite" : "favourite",
                    "item|" + id).message();
            default -> Text.EMPTY;
        };
    }

    /**
     * Calls off the operation the picked row stands for.
     *
     * <p>An operation is known by its number rather than by what it is moving, and two of them can be moving
     * the same thing, so the row is counted out of the same narrowed list the screen drew rather than looked
     * up by name.
     */
    private static Text stop(final ICliComputer computer, final InteracState state, final int rowCount) {
        if (state.tab() != InteracState.TAB_OPS) {
            return ONLY_OPERATIONS.text();
        }
        final List<ICliComputer.ActiveOp> kept = operationsMatching(computer, state.search());
        final int picked = Math.min(state.selected(), Math.min(rowCount, kept.size()) - 1);
        if (picked < 0) {
            return NOTHING_IN_FLIGHT.text();
        }
        return computer.cancelOperation(kept.get(picked).id()).message();
    }

    /**
     * The registry id of what a row is: the one it carries, or else the first thing answering to its name,
     * or empty when nothing does. A row of the network's own listing always carries one, so two things sharing
     * a name are never mistaken for each other.
     */
    private static String idOf(final ICliComputer computer, final InteracScreen.Row row, final String named) {
        if (!row.id().isEmpty()) {
            return row.id();
        }
        final List<ICliComputer.ItemMatch> found = computer.matching(named);
        return found.isEmpty() ? "" : found.get(0).id();
    }

    private static boolean matches(final String text, final String search) {
        return InteracRows.matches(text, search);
    }

    /** The operations in flight that the search keeps, in the order the screen draws them. */
    private static List<ICliComputer.ActiveOp> operationsMatching(final ICliComputer computer,
                                                                  final String search) {
        final List<ICliComputer.ActiveOp> kept = new ArrayList<>();
        for (final ICliComputer.ActiveOp op : computer.activeOps()) {
            if (matches(op.item() + " " + op.type(), search)) {
                kept.add(op);
            }
        }
        return kept;
    }
}
