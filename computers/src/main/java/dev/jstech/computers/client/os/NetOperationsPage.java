/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.operation.payload.NetworkPulsePayload;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.program.OperationPalette;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.text.Text;
import dev.jstech.core.time.GameCalendar;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * The network's Operations: the queues they run on with what each is at, and a list of those that run, wait, are done
 * today or failed, each with how far along it is and about how long it has left.
 */
final class NetOperationsPage implements INetPage {

    private final NetManagerModel model;
    private final INetManager manager;
    private final SearchBox search = new SearchBox("find_operation", NetManagerTexts.FIND_OPERATION);
    private Show show = Show.RUNNING;
    @Nullable
    private UUID picked;
    private int scroll;
    private int over;
    /* How many queues there are, the first in sight, and whether the pointer is over them. */
    private int lanes;
    private int firstLane;
    private boolean overLanes;

    private static final int LANE_H = 21;
    private static final int ROW_H = 22;
    private static final int FOOT_H = 18;
    /* The queues in sight at once: past these the list under them would have no room, and they scroll. */
    private static final int LANES_SHOWN = 4;
    private static final int TICKS_A_SECOND = 20;
    private static final int SECONDS_A_MINUTE = 60;
    /* An amount this large is a request for all there is, which no share is told of. */
    private static final long ALL = 1_000_000_000L;

    NetOperationsPage(final NetManagerModel model, final INetManager manager) {
        this.model = model;
        this.manager = manager;
    }

    @Override
    public SearchBox search() {
        return this.search;
    }

    @Override
    public void shares(final SharedFields fields, final String page) {
        fields.one(page + "show", () -> this.show, told -> this.show = told, Show.values())
                .coded(page + "picked", UUIDUtil.STRING_CODEC, () -> this.picked, told -> this.picked = told)
                .number(page + "scroll", () -> this.scroll, told -> this.scroll = Math.max(0, told));
    }

    @Override
    public boolean scrolled(final int notches) {
        if (this.overLanes && this.lanes > LANES_SHOWN) {
            this.firstLane = Math.max(0, Math.min(this.lanes - LANES_SHOWN, this.firstLane - notches));
            return true;
        }
        this.scroll = Math.max(0, Math.min(this.over, this.scroll - notches * ROW_H));
        return true;
    }

    @Override
    public void render(final PagePen pen, final int x, final int y, final int w, final int h) {
        int at = x + 8;
        for (final Show each : Show.values()) {
            at = pen.chip("operations." + each.id, at, y + 6, PagePen.say(each.title.apply(this.of(each).size())),
                    this.show == each, () -> {
                        this.show = each;
                        this.scroll = 0;
                    });
        }
        if (at + 60 < x + w) {
            this.search.render(pen, x + w - Math.min(86, x + w - at - 4), y + 6, Math.min(78, x + w - at - 12));
        }
        int top = y + 26;
        top = this.lanes(pen, x, top, w);
        this.list(pen, x, top + 4, w, y + h - FOOT_H - top - 4);
        this.foot(pen, x, y + h - FOOT_H, w);
    }

    /* The queues, the fastest first, each with the Operation on it. */
    private int lanes(final PagePen pen, final int x, final int y, final int w) {
        final String queues = PagePen.say(NetManagerTexts.QUEUES);
        final int after = x + 10 + pen.strong(queues, x + 10, y, pen.ink()) + 6;
        pen.small(pen.cut(PagePen.say(NetManagerTexts.QUEUES_ABOUT), x + w - 10 - after), after, y, pen.dim());
        final List<NetworkPulsePayload.Lane> lanes = this.model.pulse() == null ? List.of()
                : this.model.pulse().lanes();
        final int barX = x + 78;
        final int barW = w - 78 - 62;
        final int fits = Math.min(LANES_SHOWN, lanes.size());
        this.lanes = lanes.size();
        this.firstLane = Math.max(0, Math.min(this.firstLane, lanes.size() - fits));
        this.overLanes = pen.over(x, y + 12, w, fits * LANE_H);
        pen.scrolled(x + w - 4, y + 12, fits * LANE_H - 4, this.firstLane, lanes.size(), fits,
                to -> this.firstLane = to);
        int at = y + 12;
        for (int i = this.firstLane; i < this.firstLane + fits; i++) {
            final NetworkPulsePayload.Lane lane = lanes.get(i);
            pen.small(PagePen.say(lane.number() == 0 ? NetManagerTexts.CPU.text() : lane.number() < 0
                    ? NetManagerTexts.ONE_SUBFRAME.text() : NetManagerTexts.GPU.with(lane.number())), x + 10, at + 1,
                    pen.ink());
            pen.small(pen.cut(nameOf(lane.item()), 66), x + 10, at + 9, pen.dim());
            pen.fill(barX, at, barW, 17, pen.soft());
            pen.outline(barX, at, barW, 17, pen.line());
            final OperationRecord on = this.running(lane.operation());
            if (on == null) {
                pen.small(PagePen.say(NetManagerTexts.LANE_FREE), barX + 6, at + 5, pen.dim());
            } else {
                final int colour = OperationPalette.colorFor(on.type());
                final int wide = Math.max(3, (barW - 2) * NetManagerModel.percent(on) / 100);
                pen.fill(barX + 1, at + 1, wide, 15, PagePen.mix(colour, pen.page(), 0.55));
                pen.fill(barX + 1, at + 1, 2, 15, colour);
                pen.small(pen.cut(titleOf(on), barW - 12), barX + 6, at + 5, pen.ink());
                pen.spot("lane." + i, barX, at, barW, 17, () -> this.picked = on.id());
            }
            pen.smallTo(PagePen.say(NetManagerTexts.PER_TICK.with(NetOverviewPage.number(lane.speed()))), x + w - 10,
                    at + 5, pen.dim());
            at += LANE_H;
        }
        return at;
    }

    private void list(final PagePen pen, final int x, final int y, final int w, final int h) {
        final boolean wide = w >= 340;
        final int whoX = x + w * 40 / 100;
        final int whereX = x + w * 54 / 100;
        final int barX = x + w * (wide ? 67 : 56) / 100;
        final int barW = x + w - 60 - barX;
        pen.head(x, y, w);
        pen.small(PagePen.say(NetManagerTexts.OPERATION), x + 10, y + 2, pen.dim());
        pen.small(PagePen.say(NetManagerTexts.ASKED_BY), whoX, y + 2, pen.dim());
        if (wide) {
            pen.small(PagePen.say(NetManagerTexts.WHERE), whereX, y + 2, pen.dim());
        }
        pen.small(PagePen.say(NetManagerTexts.PROGRESS), barX, y + 2, pen.dim());
        final boolean over = this.show == Show.DONE || this.show == Show.FAILED;
        if (!over) {
            pen.smallTo(PagePen.say(NetManagerTexts.LEFT), x + w - 10, y + 2, pen.dim());
        }
        final int top = y + 11;
        final int room = h - 11;
        final List<OperationRecord> shown = this.of(this.show).stream()
                .filter(one -> this.search.finds(titleOf(one), NetManagerModel.asker(one), one.machine())).toList();
        this.over = Math.max(0, shown.size() * ROW_H + 4 - room);
        this.scroll = Math.min(this.scroll, this.over);
        if (shown.isEmpty()) {
            pen.small(PagePen.say(NetManagerTexts.NONE_OF_THESE), x + 10, top + 7, pen.dim());
            return;
        }
        Draw.pushScissor(pen.graphics(), x, top, x + w, top + room);
        try {
            for (int i = Math.max(0, this.scroll / ROW_H); i < shown.size(); i++) {
                final int at = top + 3 + i * ROW_H - this.scroll;
                if (at >= top + room) {
                    break;
                }
                final OperationRecord one = shown.get(i);
                final boolean picked = one.hasId() && one.id().equals(this.picked);
                if (picked || pen.over(x + 2, at - 2, w - 4, ROW_H - 1)) {
                    pen.fill(x + 2, at - 2, w - 4, ROW_H - 1, picked ? pen.skin().listSelect()
                            : pen.skin().listHover());
                }
                final int ink = pen.skin().listRowText(picked);
                final int dim = picked ? ink : pen.dim();
                DesktopItems.data(pen.graphics(), pen.font(), one.key(), x + 10, at, null);
                pen.strong(OperationPalette.labelFor(one.type()), x + 30, at, picked ? ink
                        : OperationPalette.colorFor(one.type()));
                pen.small(pen.cut(subjectOf(one), whoX - x - 36), x + 30, at + 9, ink);
                pen.small(pen.cut(NetManagerModel.asker(one), (wide ? whereX : barX) - whoX - 4), whoX, at + 4, dim);
                if (wide) {
                    pen.small(pen.cut(one.machine(), barX - whereX - 4), whereX, at + 4, dim);
                }
                if (over) {
                    pen.small(pen.cut(ProcessList.statusLabel(one.status()), barW + 10), barX, at + 4,
                            ProcessList.statusColour(one.status(), pen.skin()));
                    pen.smallTo(one.settledAt() == 0L ? "" : NetManagerModel.clock(one.settledDayTime()), x + w - 10,
                            at + 4, dim);
                } else {
                    pen.bar(barX, at + 5, barW, 6, NetManagerModel.percent(one),
                            OperationPalette.colorFor(one.type()));
                    pen.smallTo(PagePen.say(leftOf(one)), x + w - 10, at + 4, ink);
                }
                pen.fill(x + 10, at + ROW_H - 4, w - 20, 1, pen.line());
                pen.spot("operation." + i, x + 2, at - 2, w - 4, ROW_H - 1, () -> {
                    // The second press on the one picked opens it whole, as a double click does.
                    if (one.hasId() && one.id().equals(this.picked) || !one.hasId()) {
                        this.manager.detail(one);
                    }
                    this.picked = one.hasId() ? one.id() : null;
                });
            }
        } finally {
            Draw.popScissor(pen.graphics());
        }
        pen.scrolled(x + w - 4, top + 2, room - 4, this.scroll, shown.size() * ROW_H + 4, room,
                to -> this.scroll = to);
    }

    /* The one picked in words, with what can be done with it. */
    private void foot(final PagePen pen, final int x, final int y, final int w) {
        pen.fill(x, y, w, FOOT_H, pen.soft());
        pen.fill(x, y, w, 1, pen.line());
        final OperationRecord one = this.pickedOne();
        if (one == null) {
            return;
        }
        int right = x + w - 8;
        final boolean live = this.running(String.valueOf(one.id())) != null;
        if (live) {
            final String cancel = PagePen.say(NetManagerTexts.CANCEL);
            right -= pen.smallW(cancel) + 12;
            pen.button("cancel_operation", right, y + 3, 0, cancel, false, () -> this.manager.cancel(one));
            right -= 4;
        }
        final String see = PagePen.say(NetManagerTexts.SEE_THE_PLAN);
        right -= pen.smallW(see) + 12;
        pen.button("see_operation", right, y + 3, 0, see, false, () -> this.manager.detail(one));
        final long left = Math.max(0L, one.requested() - one.moved());
        pen.small(pen.cut(one.requested() >= ALL ? titleOf(one) : PagePen.say(NetManagerTexts.DONE_AND_TO_GO.with(
                titleOf(one), NetOverviewPage.number(one.moved()), NetOverviewPage.number(left))), right - x - 16),
                x + 10, y + 6, pen.ink());
    }

    @Nullable
    private OperationRecord pickedOne() {
        if (this.picked == null) {
            return null;
        }
        final List<OperationRecord> all = new ArrayList<>(this.model.running());
        all.addAll(this.model.logged());
        for (final OperationRecord one : all) {
            if (this.picked.equals(one.id())) {
                return one;
            }
        }
        return null;
    }

    @Nullable
    private OperationRecord running(final String id) {
        for (final OperationRecord one : this.model.running()) {
            if (String.valueOf(one.id()).equals(id)) {
                return one;
            }
        }
        return null;
    }

    private List<OperationRecord> of(final Show which) {
        // Counted back in the world's own ticks: the clock may have been set since, and the day come round again.
        final long dawn = NetManagerModel.gameTime() - Math.floorMod(NetManagerModel.dayTime(), GameCalendar.DAY_TICKS);
        return switch (which) {
            case RUNNING -> this.model.running().stream().filter(one -> !waits(one)).toList();
            case WAITING -> this.model.running().stream().filter(NetOperationsPage::waits).toList();
            case DONE -> this.model.logged().stream().filter(one -> one.completed() && one.settledAt() >= dawn)
                    .toList();
            case FAILED -> this.model.logged().stream().filter(one -> !one.completed()).toList();
        };
    }

    private static boolean waits(final OperationRecord one) {
        return one.status() == OperationRecord.STATUS_PENDING || one.status() == OperationRecord.STATUS_WAITING
                || one.status() == OperationRecord.STATUS_RESOURCE_LOCKED;
    }

    static String titleOf(final OperationRecord one) {
        return OperationPalette.labelFor(one.type()) + " " + subjectOf(one);
    }

    private static String subjectOf(final OperationRecord one) {
        return one.requested() >= ALL || one.requested() <= 0L ? one.name().getString()
                : NetOverviewPage.number(one.requested()) + " " + one.name().getString();
    }

    /* About how long it has left at the pace it has kept; waiting for one that does not move. */
    private static Text leftOf(final OperationRecord one) {
        if (waits(one)) {
            return NetManagerTexts.IS_WAITING.text();
        }
        if (one.moved() <= 0L || one.ranTicks() <= 0L || one.requested() >= ALL) {
            return Text.literal("..");
        }
        final long seconds = Math.max(1L, Math.max(0L, one.requested() - one.moved()) * one.ranTicks()
                / one.moved() / TICKS_A_SECOND);
        return seconds >= SECONDS_A_MINUTE * 2 ? NetManagerTexts.MINUTES_LEFT.with(seconds / SECONDS_A_MINUTE)
                : NetManagerTexts.SECONDS_LEFT.with(seconds);
    }

    private static String nameOf(final String item) {
        final ResourceLocation id = item.isEmpty() ? null : ResourceLocation.tryParse(item);
        return id == null ? "" : BuiltInRegistries.ITEM.get(id).getDescription().getString();
    }

    private enum Show {

        RUNNING("running", NetManagerTexts.RUNNING_COUNT::with),
        WAITING("waiting", NetManagerTexts.WAITING_COUNT::with),
        DONE("done", NetManagerTexts.DONE_COUNT::with),
        FAILED("failed", NetManagerTexts.FAILED_COUNT::with);

        private final String id;
        private final ICounted title;

        Show(final String id, final ICounted title) {
            this.id = id;
            this.title = title;
        }
    }

    /* A choice's words with how many it holds. */
    private interface ICounted {
        Text apply(Object count);
    }
}
