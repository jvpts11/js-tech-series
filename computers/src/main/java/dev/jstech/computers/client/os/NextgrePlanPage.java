/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.engine.NearData;
import dev.jstech.computers.engine.QueryPlan;
import dev.jstech.computers.engine.nextgre.NextgreEngine;
import dev.jstech.computers.engine.nextgre.NextgrePlanView;
import dev.jstech.computers.engine.nextgre.NextgrePlanView.Alternative;
import dev.jstech.computers.engine.nextgre.NextgrePlanView.Node;
import dev.jstech.computers.engine.nextgre.NextgrePlanView.Work;
import dev.jstech.computers.gui.layout.PlanBoxes;
import dev.jstech.computers.operation.payload.NextgreActionPayload;
import dev.jstech.computers.operation.payload.NextgreStudioPayload;
import dev.jstech.computers.program.iql.IqlTable;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.IntToLongFunction;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * A plan in the Nextgre Planner Studio: drawn as boxes with what goes from each to the next as thick as there is of
 * it, the box picked in full beside it with the plans weighed, its steps as a list, another plan laid beside it, and
 * the planner's rules, statistics and earlier plans.
 */
final class NextgrePlanPage {

    private final NextgreStudioApp app;
    private NextgrePlanView plan;
    /** The rows of an explained QUERY, a step each, in place of a craft's plan; none for a craft. */
    private IqlTable table;
    private final DbGrid grid = new DbGrid();
    private Shown shown = Shown.DRAWING;
    private int picked = -1;
    private int weighed = -1;
    /** The plan laid beside this one: one of those kept, or, with {@code weighed}, one of those weighed here. */
    private NextgrePlanView other;
    private int across;
    private int down;
    private int scroll;
    private boolean dragging;
    private double dragX;
    private double dragY;
    private int[] board = {0, 0, 0, 0};
    private static final int TABS_H = 17;
    private static final int SIDE_W = 112;
    private static final int LEAST_BOARD = 180;
    private static final int PAD = 6;
    private static final int NOTE_H = 21;
    private static final int DOTS = 12;
    private static final int ROW_H = 13;
    private static final double TICKS = 20.0;
    /** How much longer than planned a step takes before it is said. */
    private static final double LATE = 1.2;

    /** What of the plan is shown. */
    enum Shown {
        DRAWING(NextgreStudioTexts.DRAWING),
        STEPS(NextgreStudioTexts.STEPS),
        TWO_PLANS(NextgreStudioTexts.TWO_PLANS),
        RULES(NextgreStudioTexts.RULES_TAB),
        STATISTICS(NextgreStudioTexts.STATISTICS_TAB),
        HISTORY(NextgreStudioTexts.HISTORY_TAB);

        private final TextKey title;

        Shown(final TextKey title) {
            this.title = title;
        }

        String id() {
            return "plan." + this.name().toLowerCase(Locale.ROOT);
        }
    }

    NextgrePlanPage(final NextgreStudioApp app, @Nullable final NextgrePlanView plan, final IqlTable table) {
        this.app = app;
        this.plan = plan;
        this.table = table;
    }

    @Nullable
    NextgrePlanView plan() {
        return this.plan;
    }

    IqlTable table() {
        return this.table;
    }

    /** The plan as it stands now, or another in its place. */
    void show(@Nullable final NextgrePlanView now, final IqlTable rows) {
        if (this.plan == null || now == null || this.plan.id() != now.id()) {
            this.picked = -1;
            this.weighed = -1;
            this.other = null;
            this.across = 0;
            this.down = 0;
        }
        this.plan = now;
        this.table = rows;
    }

    /** Lays {@code kept} beside this one. */
    void compare(final NextgrePlanView kept) {
        this.other = kept;
        this.weighed = -1;
        this.shown = Shown.TWO_PLANS;
    }

    void turn(final Shown to) {
        this.shown = to;
        this.scroll = 0;
    }

    /** What it was asked to plan, without the words that ask. */
    String statement() {
        return this.plan == null ? "" : bare(this.plan.statement());
    }

    static String bare(final String statement) {
        return statement.strip().replaceFirst("(?i)^EXPLAIN\\s+(ANALYZE\\s+)?", "").replaceAll(";\\s*$", "");
    }

    /** What its tab says: what it makes, or the statement's first word. */
    String title() {
        if (this.plan != null && !this.plan.nodes().isEmpty() && !this.plan.nodes().getFirst().work().item().isEmpty()) {
            final Work made = this.plan.nodes().getFirst().work();
            return PagePen.say(NextgreStudioTexts.PLAN_OF.with(made.count() + " " + name(made.item())));
        }
        return PagePen.say(NextgreStudioTexts.PLAN_OF.with(this.plan == null ? "QUERY"
                : this.statement().split("\\s+")[0]));
    }

    void draw(final PagePen pen, final DbLook.Colours c, final int x, final int y, final int w, final int h) {
        pen.fill(x, y, w, h, c.page());
        int at = x + 3;
        for (final Shown one : Shown.values()) {
            final String title = PagePen.say(one.title);
            final int wide = pen.smallW(title) + 6;
            pen.small(title, at + 3, y + 6, one == this.shown ? c.ink() : c.dim());
            if (one == this.shown) {
                pen.fill(at, y + TABS_H - 2, wide, 2, c.accent());
            }
            pen.spot(one.id(), at, y, wide, TABS_H, () -> this.turn(one));
            at += wide + 5;
        }
        pen.smallTo(pen.cut(this.statement(), x + w - at - 16), x + w - 8, y + 6, c.dim());
        pen.fill(x, y + TABS_H, w, 1, c.line());
        final int top = y + TABS_H + 1;
        final int room = y + h - top;
        switch (this.shown) {
            case DRAWING -> this.drawing(pen, c, x, top, w, room);
            case STEPS -> this.steps(pen, c, x, top, w, room);
            case TWO_PLANS -> this.two(pen, c, x, top, w, room);
            case RULES -> this.rules(pen, c, x, top, w, room);
            case STATISTICS -> this.statistics(pen, c, x, top, w, room);
            case HISTORY -> this.history(pen, c, x, top, w, room);
        }
    }

    // drawn

    private void drawing(final PagePen pen, final DbLook.Colours c, final int x, final int y, final int w,
                         final int h) {
        if (this.plan == null || this.plan.nodes().isEmpty()) {
            this.read(pen, c, x, y, w, h);
            return;
        }
        final int side = w - SIDE_W >= LEAST_BOARD ? SIDE_W : 0;
        final int bw = w - side;
        final List<Node> nodes = this.plan.nodes();
        final List<String> remarks = this.remarks();
        final int foot = remarks.isEmpty() ? 0 : NOTE_H + 6;
        this.dots(pen, c, x, y, bw, h);
        this.tree(pen, c, x, y, bw, h - foot, nodes.stream().map(Node::parent).toList(),
                i -> nodes.get(i).work().count(), (i, bx, by) -> this.box(pen, c, nodes.get(i), i, bx, by));
        if (foot > 0) {
            final int ny = y + h - NOTE_H - 3;
            pen.fill(x + PAD, ny, bw - 2 * PAD, NOTE_H, c.note());
            pen.outline(x + PAD, ny, bw - 2 * PAD, NOTE_H, c.noteLine());
            for (int i = 0; i < remarks.size(); i++) {
                DbGrid.Tiny.draw(pen, pen.cut(remarks.get(i), Math.round((bw - 22) * 1.25F)), x + PAD + 5,
                        ny + (remarks.size() == 1 ? 8 : 4 + i * 8), c.noteInk());
            }
        }
        if (side > 0) {
            this.beside(pen, c, x + bw, y, side, h);
        }
    }

    /* What draws one box of a tree where it stands. */
    private interface IBox {
        void draw(int index, int x, int y);
    }

    private void dots(final PagePen pen, final DbLook.Colours c, final int x, final int y, final int w, final int h) {
        pen.fill(x, y, w, h, c.side());
        for (int i = x + DOTS / 2 - Math.floorMod(this.across, DOTS); i < x + w; i += DOTS) {
            for (int j = y + DOTS / 2 - Math.floorMod(this.down, DOTS); j < y + h; j += DOTS) {
                if (i >= x && j >= y) {
                    pen.fill(i, j, 1, 1, c.line());
                }
            }
        }
    }

    /* The boxes of a tree with what goes between them; one smaller than its room stands in its middle. */
    private void tree(final PagePen pen, final DbLook.Colours c, final int x, final int y, final int w, final int h,
                      final List<Integer> parents, final IntToLongFunction counts, final IBox each) {
        final List<PlanBoxes.Box> boxes = PlanBoxes.of(parents);
        final int[] size = PlanBoxes.size(boxes);
        this.board = new int[] {x, y, w, h};
        // A larger one is dragged.
        this.across = clamp(this.across, size[0] + 2 * PAD - w);
        this.down = clamp(this.down, size[1] + 2 * PAD - h);
        final int left = x + PAD + Math.max(0, (w - 2 * PAD - size[0]) / 2) - this.across;
        final int top = y + PAD - this.down;
        Draw.pushScissor(pen.graphics(), x, y, x + w, y + h);
        for (int i = 0; i < parents.size(); i++) {
            if (parents.get(i) >= 0) {
                this.link(pen, c, parents, i, counts.applyAsLong(i), boxes, left, top);
            }
        }
        for (int i = 0; i < parents.size(); i++) {
            each.draw(i, left + boxes.get(i).x(), top + boxes.get(i).y());
        }
        Draw.popScissor(pen.graphics());
    }

    /*
     * The plan of a query, whose steps come as a table: each over the one it takes its rows from, the tables it scans
     * side by side at the foot. Anything else that came as a table is shown as one.
     */
    private void read(final PagePen pen, final DbLook.Colours c, final int x, final int y, final int w, final int h) {
        final List<List<String>> steps = this.table.rows().stream()
                .map(row -> row.stream().map(GameText::resolve).toList()).toList();
        if (this.table.isNone() || steps.isEmpty() || !this.table.columns().equals(NearData.PLAN_COLUMNS)) {
            this.rows(pen, c, x, y, w, h);
            return;
        }
        final List<Integer> parents = new ArrayList<>();
        int over = -1;
        for (int i = 0; i < steps.size(); i++) {
            parents.add(over);
            over = steps.get(i).getFirst().startsWith(QueryPlan.SCAN) ? over : i;
        }
        this.dots(pen, c, x, y, w, h);
        this.tree(pen, c, x, y, w, h, parents, i -> count(steps.get(i).get(2)),
                (i, bx, by) -> this.stepBox(pen, c, steps.get(i), bx, by));
    }

    private void stepBox(final PagePen pen, final DbLook.Colours c, final List<String> step, final int x,
                         final int y) {
        final int w = PlanBoxes.WIDTH;
        final int h = PlanBoxes.HEIGHT;
        final boolean scan = step.getFirst().startsWith(QueryPlan.SCAN);
        pen.fill(x + 1, y + 2, w, h, PagePen.mix(c.side(), c.ink(), 0.12));
        pen.fill(x, y, w, h, c.page());
        pen.outline(x, y, w, h, c.line());
        pen.fill(x, y, 3, h, scan ? c.pull() : c.good());
        pen.small(pen.cut(step.getFirst(), w - 11), x + 7, y + 5, c.ink());
        DbGrid.Tiny.draw(pen, pen.cut(step.get(1), Math.round((w - 11) * 1.25F)), x + 7, y + 15, c.dim());
        DbGrid.Tiny.draw(pen, PagePen.say(NextgreStudioTexts.ROWS_OUT.of(count(step.get(2)), step.get(2))), x + 7,
                y + 23, c.ink());
        DbGrid.Tiny.draw(pen, pen.cut(step.get(3), Math.round((w - 11) * 1.25F)), x + 7, y + 31, c.dim());
    }

    /* How many rows a cell says, whatever stands between its digits. */
    private static long count(final String cell) {
        final String digits = cell.replaceAll("[^0-9]", "");
        return digits.isEmpty() || digits.length() > 18 ? 0L : Long.parseLong(digits);
    }

    private static int clamp(final int at, final int most) {
        return Math.max(0, Math.min(at, Math.max(0, most)));
    }

    /* What goes up from a box to the one over it, as thick as there is of it, with its head at the upper box's foot. */
    private void link(final PagePen pen, final DbLook.Colours c, final List<Integer> parents, final int at,
                      final long count, final List<PlanBoxes.Box> boxes, final int left, final int top) {
        final int parent = parents.get(at);
        final List<Integer> beside = new ArrayList<>();
        for (int i = 0; i < parents.size(); i++) {
            if (parents.get(i) == parent) {
                beside.add(i);
            }
        }
        final PlanBoxes.Box from = boxes.get(at);
        final PlanBoxes.Box to = boxes.get(parent);
        final int x0 = left + from.x() + PlanBoxes.WIDTH / 2;
        final int y0 = top + from.y();
        final int x1 = left + to.x() + PlanBoxes.WIDTH * (beside.indexOf(at) + 1) / (beside.size() + 1);
        final int y1 = top + to.y() + PlanBoxes.HEIGHT;
        final int thick = count >= 64 ? 5 : count >= 16 ? 4 : count >= 8 ? 3 : count >= 2 ? 2 : 1;
        final int mid = (y0 + y1) / 2;
        pen.fill(x0 - thick / 2, mid, thick, y0 - mid, c.link());
        pen.fill(Math.min(x0, x1) - thick / 2, mid - thick / 2, Math.abs(x1 - x0) + thick, thick, c.link());
        pen.fill(x1 - thick / 2, y1 + 3, thick, Math.max(0, mid - y1 - 3), c.link());
        for (int i = 0; i < 4; i++) {
            pen.fill(x1 - i, y1 + i, 1 + 2 * i, 1, c.link());
        }
    }

    private void box(final PagePen pen, final DbLook.Colours c, final Node node, final int index, final int x,
                     final int y) {
        final int w = PlanBoxes.WIDTH;
        final int h = PlanBoxes.HEIGHT;
        final boolean chosen = index == this.pickedOr();
        final int colour = this.colour(c, node);
        pen.fill(x + 1, y + 2, w, h, PagePen.mix(c.side(), c.ink(), 0.12));
        pen.fill(x, y, w, h, c.page());
        pen.outline(x, y, w, h, chosen ? colour : c.line());
        pen.fill(x, y, 3, h, colour);
        final Work work = node.work();
        final ItemStack stack = DbGrid.itemOf(work.item());
        int left = x + 7;
        if (!stack.isEmpty()) {
            DesktopItems.item(pen.graphics(), stack, x + 6, y + 5);
            left = x + 26;
        }
        final String title = work.item().isEmpty() ? GameText.resolve(node.title())
                : PagePen.say(NextgreStudioTexts.COUNT.with(name(work.item()), work.count()));
        pen.small(fit(pen, work.item().isEmpty() ? title : name(work.item()), work.item().isEmpty() ? ""
                : " x" + work.count(), x + w - left - 4), left, y + 5, c.ink());
        DbGrid.Tiny.draw(pen, pen.cut(this.under(node), Math.round((x + w - left - 4) * 1.25F)), left, y + 15, c.dim());
        pen.spot("node." + index, x, y, w, h, () -> this.picked = index);
        if (node.kind() == NextgrePlanView.NOTE) {
            return;
        }
        final long planned = own(node);
        if (planned >= 0) {
            DbGrid.Tiny.draw(pen, PagePen.say(NextgreStudioTexts.EST_ONLY.with(seconds(planned))), x + 6, y + 25,
                    c.dim());
        }
        final long took = took(node);
        if (took >= 0) {
            final String said = node.finished() || work.took() >= 0 && this.plan.state() != NextgrePlanView.RUNNING
                    ? seconds(took) : PagePen.say(NextgreStudioTexts.SO_FAR.with(seconds(took)));
            DbGrid.Tiny.draw(pen, said, x + w - 5 - DbGrid.Tiny.width(pen, said), y + 25, colour);
        }
        // How much of the whole craft it was, or is reckoned to be.
        final long whole = Math.max(1L, this.plan.nodes().stream().mapToLong(one -> Math.max(0L, took(one) >= 0
                ? took(one) : own(one))).max().orElse(1L));
        pen.fill(x + 6, y + 33, w - 12, 2, c.line());
        pen.fill(x + 6, y + 33, (int) Math.max(1L, (w - 12) * Math.max(0L, took >= 0 ? took : planned) / whole), 2,
                colour);
    }

    private static String fit(final PagePen pen, final String name, final String count, final int room) {
        return pen.cut(name, room - pen.smallW(count)) + count;
    }

    private int pickedOr() {
        if (this.picked >= 0 && this.picked < this.plan.nodes().size()) {
            return this.picked;
        }
        final int late = this.latest();
        return late >= 0 ? late : 0;
    }

    /* The step that ran furthest over its time, or -1 while none did by enough to say. */
    private int latest() {
        int out = -1;
        double most = LATE;
        for (int i = 0; i < this.plan.nodes().size(); i++) {
            final Work work = this.plan.nodes().get(i).work();
            if (work.took() >= 0 && work.own() > 0) {
                final double over = (double) (work.took() + Math.max(0L, work.waited())) / work.own();
                if (over > most) {
                    most = over;
                    out = i;
                }
            }
        }
        return out;
    }

    private int colour(final DbLook.Colours c, final Node node) {
        final Work work = node.work();
        if (node.kind() == NextgrePlanView.MISSING || work.took() >= 0 && work.own() > 0
                && work.took() + Math.max(0L, work.waited()) > work.own() * LATE) {
            return c.bad();
        }
        return switch (node.kind()) {
            case NextgrePlanView.PULL, NextgrePlanView.SEEK -> c.pull();
            case NextgrePlanView.MACHINE -> c.warn();
            case NextgrePlanView.NOTE -> c.noteLine();
            default -> c.good();
        };
    }

    private String under(final Node node) {
        final long runs = node.work().runs();
        return switch (node.kind()) {
            case NextgrePlanView.MACHINE -> PagePen.say(runs == 1 ? NextgreStudioTexts.MACHINE_RUN.text()
                    : NextgreStudioTexts.MACHINE_RUNS.with(runs));
            case NextgrePlanView.ROOT, NextgrePlanView.BENCH -> runs == 0 ? GameText.resolve(node.detail())
                    : PagePen.say(runs == 1 ? NextgreStudioTexts.CRAFT_RUN.text() : NextgreStudioTexts.CRAFT_RUNS.with(
                    runs));
            default -> GameText.resolve(node.detail());
        };
    }

    private static long own(final Node node) {
        return node.work().own() >= 0 ? node.work().own() : node.estimate();
    }

    private static long took(final Node node) {
        return node.work().took() >= 0 ? node.work().took() : node.actual();
    }

    static String name(final String item) {
        final ItemStack stack = DbGrid.itemOf(item);
        return stack.isEmpty() ? item : stack.getHoverName().getString();
    }

    static String seconds(final long ticks) {
        return PagePen.say(NextgreStudioTexts.SECONDS.with(String.format(Locale.ROOT, "%.1f", ticks / TICKS)));
    }

    /* What the plan taught, once it ran: the step that went furthest over, and what would have helped. */
    private List<String> remarks() {
        final List<String> out = new ArrayList<>();
        final int late = this.plan.state() == NextgrePlanView.DONE ? this.latest() : -1;
        if (this.plan.state() == NextgrePlanView.DONE && late < 0) {
            out.add(PagePen.say(NextgreStudioTexts.AS_PLANNED));
        } else if (late >= 0) {
            final Node node = this.plan.nodes().get(late);
            final Work work = node.work();
            final long waited = Math.max(0L, work.waited());
            final long more = Math.round(100.0 * (work.took() + waited - work.own()) / work.own());
            out.add(PagePen.say(waited > 0 ? NextgreStudioTexts.LONGER.with(name(work.item()), more, seconds(waited))
                    : NextgreStudioTexts.LONGER_ONLY.with(name(work.item()), more)));
            if (node.kind() == NextgrePlanView.MACHINE && this.plan.executionTicks() > 0 && work.runs() > 1) {
                out.add(PagePen.say(NextgreStudioTexts.SECOND_MACHINE.with(seconds(Math.max(1L,
                        this.plan.executionTicks() - waited - work.took() / 2)))));
            }
        }
        return out;
    }

    /* The box picked, in full, and the plans that were weighed. */
    private void beside(final PagePen pen, final DbLook.Colours c, final int x, final int y, final int w,
                        final int h) {
        pen.fill(x, y, w, h, c.page());
        pen.fill(x, y, 1, h, c.line());
        final Node node = this.plan.nodes().get(this.pickedOr());
        final Work work = node.work();
        final ItemStack stack = DbGrid.itemOf(work.item());
        int left = x + 7;
        if (!stack.isEmpty()) {
            DesktopItems.item(pen.graphics(), stack, x + 7, y + 7);
            left = x + 27;
        }
        pen.small(work.item().isEmpty() ? pen.cut(GameText.resolve(node.title()), x + w - left - 4)
                : fit(pen, name(work.item()), " x" + work.count(), x + w - left - 4), left, y + 8, c.ink());
        DbGrid.Tiny.draw(pen, PagePen.say(kind(node)), left, y + 17, c.dim());
        int at = y + 32;
        for (final String[] fact : this.facts(node)) {
            pen.small(fact[0], x + 7, at, c.dim());
            pen.smallTo(pen.cut(fact[1], w - 18 - pen.smallW(fact[0])), x + w - 6, at,
                    fact.length > 2 ? c.bad() : c.ink());
            at += 11;
        }
        at = Math.max(at + 4, y + 104);
        pen.fill(x + 7, at, w - 10, 1, c.line());
        pen.small(PagePen.say(NextgreStudioTexts.PLANS_WEIGHED), x + 7, at + 6, c.ink());
        at += 17;
        final int buttons = y + h - 18;
        Alternative next = null;
        for (final Alternative one : this.plan.alternatives()) {
            if (at + 23 > buttons) {
                break;
            }
            final boolean lit = this.weighed < 0 ? one.chosen() : one.number() == this.weighed;
            pen.fill(x + 5, at, w - 10, 22, lit ? c.pick() : pen.over(x + 5, at, w - 10, 22) ? c.strip() : c.side());
            pen.small(pen.cut(alternative(one), w - 18), x + 10, at + 4, lit ? c.onPick() : c.ink());
            DbGrid.Tiny.draw(pen, pen.cut(GameText.resolve(one.setAside().isEmpty() ? one.description()
                    : one.setAside()), Math.round((w - 20) * 1.25F)), x + 10, at + 13, c.dim());
            pen.spot("weighed." + one.number(), x + 5, at, w - 10, 22, () -> this.weighed = one.number());
            if (next == null && !one.chosen() || one.number() == this.weighed && !one.chosen()) {
                next = one;
            }
            at += 24;
        }
        if (next != null) {
            final Alternative with = next;
            final String words = PagePen.say(NextgreStudioTexts.COMPARE_WITH.with(with.number()));
            pen.fill(x + 5, buttons, w - 10, 15, pen.over(x + 5, buttons, w - 10, 15) ? c.pick() : c.side());
            pen.outline(x + 5, buttons, w - 10, 15, c.line());
            pen.smallMid(words, x + w / 2, buttons + 5, c.ink());
            pen.spot("compare", x + 5, buttons, w - 10, 15, () -> {
                this.weighed = with.number();
                this.other = null;
                this.turn(Shown.TWO_PLANS);
            });
        }
    }

    private static TextKey kind(final Node node) {
        return switch (node.kind()) {
            case NextgrePlanView.MACHINE -> NextgreStudioTexts.KIND_PROCESS;
            case NextgrePlanView.PULL -> NextgreStudioTexts.KIND_PULL;
            case NextgrePlanView.MISSING -> NextgreStudioTexts.KIND_MISSING;
            case NextgrePlanView.SEEK -> NextgreStudioTexts.KIND_SEEK;
            case NextgrePlanView.NOTE -> NextgreStudioTexts.KIND_NOTE;
            default -> NextgreStudioTexts.KIND_CRAFT;
        };
    }

    static String alternative(final Alternative one) {
        return PagePen.say(!one.setAside().isEmpty() ? NextgreStudioTexts.ALTERNATIVE_ASIDE.with(one.number())
                : (one.chosen() ? NextgreStudioTexts.ALTERNATIVE_CHOSEN : NextgreStudioTexts.ALTERNATIVE).with(
                one.number(), one.cost()));
    }

    /* What is known of a box: each fact's name and its value, a third entry marking one that is out of line. */
    private List<String[]> facts(final Node node) {
        final Work work = node.work();
        final List<String[]> out = new ArrayList<>();
        out.add(new String[] {PagePen.say(NextgreStudioTexts.WHERE), switch (node.kind()) {
            case NextgrePlanView.MACHINE -> PagePen.say(NextgreStudioTexts.AT_A_MACHINE);
            case NextgrePlanView.ROOT, NextgrePlanView.BENCH -> PagePen.say(NextgreStudioTexts.AT_A_BENCH);
            default -> GameText.resolve(node.detail());
        }});
        if (work.runs() > 0) {
            out.add(new String[] {PagePen.say(NextgreStudioTexts.RUNS), Long.toString(work.runs())});
        }
        if (own(node) >= 0) {
            out.add(new String[] {PagePen.say(NextgreStudioTexts.ESTIMATED), seconds(own(node))});
        }
        if (took(node) >= 0) {
            final boolean late = work.took() >= 0 && work.own() > 0 && work.took() > work.own() * LATE;
            final String name = PagePen.say(NextgreStudioTexts.TOOK);
            out.add(late ? new String[] {name, seconds(took(node)), ""} : new String[] {name, seconds(took(node))});
        }
        if (work.waited() > 0) {
            out.add(new String[] {PagePen.say(NextgreStudioTexts.WAITED), seconds(work.waited())});
        }
        if (node.estimate() > own(node)) {
            out.add(new String[] {PagePen.say(NextgreStudioTexts.WITH_UNDER), seconds(node.estimate())});
        }
        if (work.samples() > 0) {
            out.add(new String[] {PagePen.say(NextgreStudioTexts.LEARNED), PagePen.say(
                    NextgreStudioTexts.LEARNED_RUNS.with(work.samples()))});
        }
        for (final String hint : node.hints()) {
            out.add(new String[] {PagePen.say(NextgreStudioTexts.HINT), hint.equals(NextgrePlanView.LEARNED)
                    ? PagePen.say(NextgreStudioTexts.LEARNED_BY) : hint});
        }
        return out;
    }

    // listed

    private void rows(final PagePen pen, final DbLook.Colours c, final int x, final int y, final int w, final int h) {
        if (this.table.isNone()) {
            pen.wrap(this.plan != null && !this.plan.outcome().isEmpty() ? GameText.resolve(this.plan.outcome())
                    : PagePen.say(NextgreStudioTexts.NO_PLAN), x + 12, y + 12, w - 24, c.dim());
            return;
        }
        final DbSheet.Answer answer = new DbSheet.Answer(this.table.columns(), this.table.rows().stream()
                .map(row -> row.stream().map(GameText::resolve).toList()).toList(), 0L);
        this.grid.draw(pen, c, new DbGrid.Face(15, 21, true, true, true), answer, DbGrid.found(answer, ""), x, y, w, h);
    }

    private void steps(final PagePen pen, final DbLook.Colours c, final int x, final int y, final int w, final int h) {
        if (this.plan == null || this.plan.nodes().isEmpty()) {
            this.rows(pen, c, x, y, w, h);
            return;
        }
        final int[] columns = {x + 8, x + w - 210, x + w - 104, x + w - 54, x + w - 8};
        this.heads(pen, c, x, y, w, columns, NextgreStudioTexts.STEP, NextgreStudioTexts.WHERE,
                NextgreStudioTexts.ESTIMATED, NextgreStudioTexts.TOOK);
        final List<Node> nodes = this.plan.nodes();
        final int seen = Math.max(1, (h - ROW_H) / ROW_H);
        this.scroll = Math.max(0, Math.min(this.scroll, nodes.size() - seen));
        for (int i = this.scroll; i < nodes.size() && i - this.scroll < seen; i++) {
            final Node node = nodes.get(i);
            final int at = y + ROW_H + (i - this.scroll) * ROW_H;
            final int index = i;
            this.stripe(pen, c, i, x, at, w, i == this.pickedOr());
            final int inside = columns[0] + depth(nodes, i) * 10;
            pen.fill(inside, at + 4, 4, 4, this.colour(c, node));
            pen.small(pen.cut(node.work().item().isEmpty() ? GameText.resolve(node.title())
                    : PagePen.say(NextgreStudioTexts.COUNT.with(name(node.work().item()), node.work().count())),
                    columns[1] - inside - 12), inside + 8, at + 3, c.ink());
            pen.small(pen.cut(this.under(node), columns[2] - columns[1] - 40), columns[1], at + 3, c.dim());
            pen.smallTo(own(node) < 0 ? "-" : seconds(own(node)), columns[3] - 6, at + 3, c.ink());
            pen.smallTo(took(node) < 0 ? "-" : seconds(took(node)), columns[4], at + 3, this.colour(c, node) == c.bad()
                    ? c.bad() : c.ink());
            pen.spot("step." + i, x, at, w, ROW_H, () -> this.picked = index);
        }
        pen.scrolled(x + w - 4, y + ROW_H, h - ROW_H, this.scroll, nodes.size(), seen, to -> this.scroll = to);
    }

    private static int depth(final List<Node> nodes, final int at) {
        int out = 0;
        for (int i = nodes.get(at).parent(); i >= 0 && out < nodes.size(); i = nodes.get(i).parent()) {
            out++;
        }
        return out;
    }

    /* The heads of a list, the first two from the left of their columns and the others against their right. */
    private void heads(final PagePen pen, final DbLook.Colours c, final int x, final int y, final int w,
                       final int[] columns, final TextKey... names) {
        pen.fill(x, y, w, ROW_H, c.strip());
        for (int i = 0; i < names.length; i++) {
            if (i < 2) {
                pen.small(PagePen.say(names[i]), columns[i], y + 3, c.dim());
            } else {
                pen.smallTo(PagePen.say(names[i]), i + 1 < columns.length ? columns[i + 1] - (i == 2 ? 6 : 0)
                        : columns[i], y + 3, c.dim());
            }
        }
    }

    private void stripe(final PagePen pen, final DbLook.Colours c, final int index, final int x, final int y,
                        final int w, final boolean chosen) {
        if (chosen || pen.over(x, y, w, ROW_H)) {
            pen.fill(x, y, w, ROW_H, chosen ? c.pick() : c.strip());
        } else if (index % 2 == 1) {
            pen.fill(x, y, w, ROW_H, c.side());
        }
    }

    // two plans

    private void two(final PagePen pen, final DbLook.Colours c, final int x, final int y, final int w, final int h) {
        if (this.plan == null) {
            this.rows(pen, c, x, y, w, h);
            return;
        }
        final int half = w / 2;
        final Alternative against = this.other != null ? null : this.plan.alternatives().stream().filter(one ->
                this.weighed >= 0 ? one.number() == this.weighed : !one.chosen()).findFirst().orElse(null);
        final Alternative chosen = this.plan.chosen();
        final long mine = this.plan.executionTicks() >= 0 && this.other != null ? this.plan.executionTicks()
                : chosen == null ? -1L : chosen.cost();
        final Alternative theirs = this.other == null ? against : this.other.chosen();
        final long other = this.other != null && this.other.executionTicks() >= 0 ? this.other.executionTicks()
                : theirs == null ? -1L : theirs.cost();
        this.half(pen, c, this.plan, chosen, mine, other, false, x, y, half, h);
        pen.fill(x + half, y, 1, h, c.line());
        this.half(pen, c, this.other, theirs, other, mine, true, x + half + 1, y, w - half - 1, h);
    }

    private void half(final PagePen pen, final DbLook.Colours c, @Nullable final NextgrePlanView kept,
                      @Nullable final Alternative way, final long time, final long against, final boolean picks,
                      final int x, final int y, final int w, final int h) {
        pen.fill(x, y, w, 16, c.strip());
        final String title = kept != null ? PagePen.say(NextgreStudioTexts.PICK_PLAN.with(kept.id(),
                bare(kept.statement()))) : way == null ? "" : alternative(way);
        pen.small(pen.cut(title, w - (picks ? 24 : 12)), x + 8, y + 5, c.ink());
        if (picks) {
            pen.glyph(KnotPaint.OPENS, x + w - 12, y + 7, c.dim());
            final int[] from = pen.inWindow(x, y + 16);
            pen.spot("other", x, y, w, 16, () -> this.app.drop(this.others(), from[0], from[1]));
        }
        if (time >= 0) {
            pen.title(PagePen.say(NextgreStudioTexts.ALL_IN.with(seconds(time))), x + 8, y + 22, c.ink());
            if (against >= 0) {
                final boolean sooner = time < against;
                pen.small(time == against ? PagePen.say(NextgreStudioTexts.SAME_TIME) : sooner
                        ? PagePen.say(NextgreStudioTexts.SOONER.with(seconds(against - time))) : "", x + 8, y + 34,
                        c.good());
            }
        }
        int at = y + 48;
        if (way != null) {
            at = pen.wrap(GameText.resolve(way.description()), x + 8, at, w - 16, c.ink()) + 3;
            if (!way.setAside().isEmpty()) {
                at = pen.wrap(GameText.resolve(way.setAside()), x + 8, at, w - 16, c.bad()) + 3;
            }
            for (final Text note : way.notes()) {
                at = pen.wrap(GameText.resolve(note), x + 8, at, w - 16, c.dim()) + 2;
            }
        }
        if (kept == null) {
            return;
        }
        at += 4;
        for (int i = 0; i < kept.nodes().size() && at + ROW_H < y + h; i++) {
            final Node node = kept.nodes().get(i);
            this.stripe(pen, c, i, x, at, w, false);
            final int inside = x + 8 + Math.min(5, depth(kept.nodes(), i)) * 8;
            final String when = took(node) >= 0 ? seconds(took(node)) : own(node) >= 0 ? PagePen.say(
                    NextgreStudioTexts.EST_ONLY.with(seconds(own(node)))) : "";
            pen.small(pen.cut(node.work().item().isEmpty() ? GameText.resolve(node.title())
                    : PagePen.say(NextgreStudioTexts.COUNT.with(name(node.work().item()), node.work().count())),
                    x + w - inside - 14 - pen.smallW(when)), inside, at + 3, c.ink());
            pen.smallTo(when, x + w - 8, at + 3, c.dim());
            at += ROW_H;
        }
    }

    private List<ContextMenu.Item> others() {
        final List<ContextMenu.Item> out = new ArrayList<>();
        for (final Alternative one : this.plan.alternatives()) {
            if (!one.chosen()) {
                out.add(new ContextMenu.Item(PagePen.say(NextgreStudioTexts.PICK_WEIGHED.with(alternative(one))), true,
                        () -> {
                            this.other = null;
                            this.weighed = one.number();
                        }));
            }
        }
        final NextgreStudioPayload data = this.app.data();
        if (data != null) {
            data.history().stream().filter(row -> row.id() != this.plan.id()).limit(12).forEach(row -> out.add(
                    new ContextMenu.Item(PagePen.say(NextgreStudioTexts.PICK_PLAN.with(row.id(),
                            clip(bare(row.statement())))), true, () -> this.app.compareWith(row.id()))));
        }
        return out;
    }

    private static String clip(final String statement) {
        return statement.length() <= 34 ? statement : statement.substring(0, 34) + "..";
    }

    // the planner's own

    private void rules(final PagePen pen, final DbLook.Colours c, final int x, final int y, final int w, final int h) {
        final NextgreStudioPayload data = this.app.data();
        if (data == null) {
            return;
        }
        final List<Object> lines = new ArrayList<>();
        byte before = -1;
        for (final NextgreEngine.RuleRow rule : data.rules()) {
            if (rule.kind() != before) {
                before = rule.kind();
                lines.add(heading(rule.kind()));
            }
            lines.add(rule);
        }
        final int tall = 24;
        final int seen = Math.max(1, h / tall);
        this.scroll = Math.max(0, Math.min(this.scroll, lines.size() - seen));
        int at = y;
        for (int i = this.scroll; i < lines.size() && at < y + h; i++) {
            if (lines.get(i) instanceof TextKey head) {
                pen.strong(PagePen.say(head), x + 8, at + 12, c.accent());
            } else if (lines.get(i) instanceof NextgreEngine.RuleRow rule) {
                this.rule(pen, c, rule, x, at, w, tall);
            }
            at += tall;
        }
        pen.scrolled(x + w - 4, y + 1, h - 2, this.scroll, lines.size(), seen, to -> this.scroll = to);
    }

    private void rule(final PagePen pen, final DbLook.Colours c, final NextgreEngine.RuleRow rule, final int x,
                      final int y, final int w, final int h) {
        final boolean switches = rule.kind() == NextgreEngine.RuleRow.OWN_RULE
                || rule.kind() == NextgreEngine.RuleRow.ADDED_RULE;
        if (switches && pen.over(x, y, w, h)) {
            pen.fill(x, y, w, h, c.side());
        }
        int left = x + 8;
        if (switches) {
            pen.fill(left, y + 5, 9, 9, rule.on() ? c.accent() : c.page());
            pen.outline(left, y + 5, 9, 9, rule.on() ? c.accent() : c.dim());
            if (rule.on()) {
                pen.glyph(KnotHubLook.TICK, left + 1, y + 7, c.onAccent());
            }
            left += 15;
            pen.spot("rule." + rule.id(), x, y, w, h, () -> this.app.ask(NextgreActionPayload.TOGGLE_RULE, rule.id()));
        }
        pen.small(pen.cut(GameText.resolve(rule.name()), w - left + x - 8), left, y + 4, c.ink());
        DbGrid.Tiny.draw(pen, pen.cut(GameText.resolve(rule.tells()), Math.round((w - left + x - 8) * 1.25F)), left,
                y + 14, c.dim());
    }

    private static TextKey heading(final byte kind) {
        return switch (kind) {
            case NextgreEngine.RuleRow.OWN_RULE -> NextgreStudioTexts.OWN_RULES;
            case NextgreEngine.RuleRow.ADDED_RULE -> NextgreStudioTexts.ADDED_RULES;
            case NextgreEngine.RuleRow.OWN_HINT -> NextgreStudioTexts.OWN_HINTS;
            default -> NextgreStudioTexts.ADDED_HINTS;
        };
    }

    private void statistics(final PagePen pen, final DbLook.Colours c, final int x, final int y, final int w,
                            final int h) {
        final NextgreStudioPayload data = this.app.data();
        final int[] columns = {x + 8, x + w * 2 / 3};
        this.heads(pen, c, x, y, w, columns, NextgreStudioTexts.STATISTIC, NextgreStudioTexts.VALUE);
        final String gather = PagePen.say(NextgreStudioTexts.GATHER);
        final int bw = pen.smallW(gather) + 14;
        final int foot = y + h - 20;
        pen.fill(x + 8, foot, bw, 14, pen.over(x + 8, foot, bw, 14) ? c.pick() : c.side());
        pen.outline(x + 8, foot, bw, 14, c.line());
        pen.smallMid(gather, x + 8 + bw / 2, foot + 4, c.ink());
        pen.spot("gather", x + 8, foot, bw, 14, () -> this.app.ask(NextgreActionPayload.ANALYZE, ""));
        if (data == null) {
            return;
        }
        final int seen = Math.max(1, (foot - y - ROW_H - 4) / ROW_H);
        this.scroll = Math.max(0, Math.min(this.scroll, data.statistics().size() - seen));
        for (int i = this.scroll; i < data.statistics().size() && i - this.scroll < seen; i++) {
            final int at = y + ROW_H + (i - this.scroll) * ROW_H;
            this.stripe(pen, c, i, x, at, w, false);
            pen.small(pen.cut(GameText.resolve(data.statistics().get(i).name()), columns[1] - columns[0] - 8), columns[0],
                    at + 3, c.ink());
            pen.small(pen.cut(GameText.resolve(data.statistics().get(i).value()), x + w - columns[1] - 8), columns[1],
                    at + 3, c.ink());
        }
        pen.scrolled(x + w - 4, y + ROW_H, foot - y - ROW_H - 4, this.scroll, data.statistics().size(), seen,
                to -> this.scroll = to);
    }

    private void history(final PagePen pen, final DbLook.Colours c, final int x, final int y, final int w,
                         final int h) {
        final NextgreStudioPayload data = this.app.data();
        final int[] columns = {x + 8, x + 40, x + w - 110, x + w - 62, x + w - 8};
        this.heads(pen, c, x, y, w, columns, NextgreStudioTexts.PLAN_NUMBER, NextgreStudioTexts.STATEMENT,
                NextgreStudioTexts.COST, NextgreStudioTexts.TOOK);
        if (data == null || data.history().isEmpty()) {
            pen.wrap(PagePen.say(NextgreStudioTexts.NO_HISTORY), x + 12, y + ROW_H + 8, w - 24, c.dim());
            return;
        }
        final int seen = Math.max(1, (h - ROW_H) / ROW_H);
        this.scroll = Math.max(0, Math.min(this.scroll, data.history().size() - seen));
        for (int i = this.scroll; i < data.history().size() && i - this.scroll < seen; i++) {
            final NextgreStudioPayload.HistoryRow row = data.history().get(i);
            final int at = y + ROW_H + (i - this.scroll) * ROW_H;
            this.stripe(pen, c, i, x, at, w, this.plan != null && row.id() == this.plan.id());
            pen.small(Integer.toString(row.id()), columns[0], at + 3, c.dim());
            pen.small(pen.cut(bare(row.statement()), columns[2] - columns[1] - 30), columns[1], at + 3, c.ink());
            pen.smallTo(row.cost() < 0 ? "-" : seconds(row.cost()), columns[3] - 6, at + 3, c.ink());
            pen.smallTo(row.executionTicks() >= 0 ? seconds(row.executionTicks()) : PagePen.say(state(row.state())),
                    columns[4], at + 3, row.state() == NextgrePlanView.FAILED ? c.bad() : c.ink());
            pen.spot("kept." + row.id(), x, at, w, ROW_H, () -> this.app.openPlan(row.id()));
        }
        pen.scrolled(x + w - 4, y + ROW_H, h - ROW_H, this.scroll, data.history().size(), seen,
                to -> this.scroll = to);
    }

    static TextKey state(final byte state) {
        return switch (state) {
            case NextgrePlanView.RUNNING -> NextgreStudioTexts.RUNNING;
            case NextgrePlanView.DONE -> NextgreStudioTexts.DONE;
            case NextgrePlanView.FAILED -> NextgreStudioTexts.SHORT;
            default -> NextgreStudioTexts.PLANNED;
        };
    }

    // hands

    void press(final double mx, final double my) {
        this.dragging = this.shown == Shown.DRAWING && mx >= this.board[0] && mx < this.board[0] + this.board[2]
                && my >= this.board[1] && my < this.board[1] + this.board[3];
        this.dragX = mx;
        this.dragY = my;
    }

    void drag(final double mx, final double my) {
        if (this.dragging) {
            this.across -= (int) Math.round(mx - this.dragX);
            this.down -= (int) Math.round(my - this.dragY);
            this.dragX = mx;
            this.dragY = my;
        }
    }

    void release() {
        this.dragging = false;
    }

    void scrolled(final double delta, final boolean sideways) {
        if (this.shown == Shown.DRAWING && this.table.isNone()) {
            if (sideways) {
                this.across -= (int) Math.round(delta * 24);
            } else {
                this.down -= (int) Math.round(delta * 24);
            }
        } else if (this.plan == null) {
            this.grid.scroll(delta, sideways);
        } else {
            this.scroll -= (int) Math.signum(delta) * 2;
        }
    }
}
