/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.client.os.netmap.NetworkMapCache;
import dev.jstech.computers.operation.payload.NetworkManagerPayload;
import dev.jstech.computers.operation.payload.NetworkMapPayload;
import dev.jstech.computers.operation.payload.NetworkNodeInfo;
import dev.jstech.computers.operation.payload.NetworkPulsePayload;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/** What the whole network adds up to, how much of it is in use and where it comes from; and how many of each kind. */
final class NetHardwarePage implements INetPage {

    private final NetManagerModel model;
    private int crafts;
    private int craftRoom;
    private int scroll;
    private int over;

    private static final int PAD = 10;
    private static final int ROW_H = 25;
    private static final int KIND_H = 37;
    private static final int NOTCH = 18;

    NetHardwarePage(final NetManagerModel model) {
        this.model = model;
    }

    /** How many crafts run on the network's Crafting Computers now, and how many could. */
    void crafts(final int running, final int room) {
        this.crafts = running;
        this.craftRoom = room;
    }

    @Override
    public void shares(final SharedFields fields, final String page) {
        fields.number(page + "scroll", () -> this.scroll, told -> this.scroll = Math.max(0, told));
    }

    @Override
    public boolean scrolled(final int notches) {
        this.scroll = Math.max(0, Math.min(this.over, this.scroll - notches * NOTCH));
        return this.over > 0;
    }

    @Override
    public void render(final PagePen pen, final int x, final int y, final int w, final int h) {
        final List<Total> totals = this.totals();
        final int whole = 36 + totals.size() * ROW_H + 21 + 2 * (KIND_H + 5) + 6;
        this.over = Math.max(0, whole - h);
        this.scroll = Math.min(this.scroll, this.over);
        int at = y - this.scroll;
        pen.title(PagePen.say(NetManagerTexts.WHAT_IT_CAN_DO), x + PAD, at + 8, pen.ink());
        pen.small(pen.cut(PagePen.say(NetManagerTexts.ADDED_UP), w - 2 * PAD), x + PAD, at + 20, pen.dim());
        at += 36;
        for (final Total total : totals) {
            final int nameW = pen.strong(PagePen.say(total.name()), x + PAD, at, pen.ink());
            pen.smallTo(total.value(), x + w - PAD, at, pen.ink());
            final int fromX = Math.max(x + PAD + nameW + 8, x + w / 3);
            pen.small(pen.cut(total.from(), x + w - PAD - pen.smallW(total.value()) - 8 - fromX), fromX, at, pen.dim());
            pen.bar(x + PAD, at + 9, w - 2 * PAD, 6, total.percent(), total.colour());
            at += ROW_H;
        }
        pen.fill(x, at, w, 1, pen.line());
        pen.strong(PagePen.say(NetManagerTexts.WHAT_THERE_IS), x + PAD, at + 6, pen.ink());
        at += 19;
        final int each = (w - 2 * PAD) / 5;
        final List<Kind> kinds = this.kinds();
        for (int i = 0; i < kinds.size(); i++) {
            final Kind kind = kinds.get(i);
            final int bx = x + PAD + i % 5 * each;
            final int by = at + i / 5 * (KIND_H + 5);
            pen.card(bx, by, each - 5, KIND_H);
            if (kind.first() == null && kind.kind() == Kind.FEDERATED) {
                MachinePictures.cloud(pen.graphics(), bx + 6, by + 5, pen.skin());
            } else {
                MachinePictures.draw(pen.graphics(), bx + 6, by + 5, kind.kind(), kind.first() == null
                        ? this.model.era() : kind.first().era(), pen.skin());
            }
            final String count = String.valueOf(kind.count());
            pen.headline(count, bx + each - 11 - pen.headlineW(count), by + 6, kind.count() == 0 ? pen.dim()
                    : pen.ink());
            pen.small(pen.cut(PagePen.say(kind.name()), each - 14), bx + 6, by + 26, pen.dim());
        }
        pen.scrolled(x + w - 4, y, h, this.scroll, whole, h, to -> this.scroll = to);
    }

    private List<Total> totals() {
        final NetManagerPalette.Colours c = NetManagerPalette.get();
        final NetworkPulsePayload.Overview now = this.model.overview();
        final NetworkManagerPayload network = this.model.network();
        final List<Total> out = new ArrayList<>();
        final int working = now.orchestration().length == 0 ? 0 : now.orchestration()[now.orchestration().length - 1];
        final int queues = network == null ? 0 : network.hardware().queues();
        out.add(new Total(NetManagerTexts.ORCHESTRATION, PagePen.say(NetManagerTexts.USED_PER_TICK.with(
                NetOverviewPage.number(now.capacity() * working / 100L), NetOverviewPage.number(now.capacity()))),
                working, PagePen.say(NetManagerTexts.WITH_QUEUES.of(queues, nameOf(NetworkNodeInfo.KIND_MAINFRAME),
                        queues)),
                c.orchestration()));
        // A supercomputer shares its slots out among the crafts; with none, a Crafting Computer works one at a time.
        final int atOnce = this.craftRoom > 0 ? this.craftRoom : (int) this.model.machines().stream().filter(one ->
                one.up() && one.node().kind() == NetworkNodeInfo.KIND_CRAFTING).count();
        final int busy = this.craftRoom > 0 ? this.crafts : (int) Math.min(atOnce, this.model.running().stream()
                .filter(one -> one.type() == OperationRecord.TYPE_CRAFT).count());
        out.add(new Total(NetManagerTexts.CRAFTING, PagePen.say(NetManagerTexts.CRAFTS_AT_ONCE.with(busy, atOnce)),
                share(busy, atOnce),
                PagePen.say(NetManagerTexts.FROM_MACHINES.of(this.count(NetworkNodeInfo.KIND_CRAFTING,
                        NetworkNodeInfo.KIND_SUPERCOMPUTER))), c.crafts()));
        out.add(new Total(NetManagerTexts.STORAGE, PagePen.say(NetManagerTexts.USED_ITEMS.with(
                NetOverviewPage.number(now.storageUsed()), NetOverviewPage.number(now.storageTotal()))),
                share(now.storageUsed(), now.storageTotal()),
                PagePen.say(NetManagerTexts.IN_DISKS.of(this.count(NetworkNodeInfo.KIND_SERVER))), c.files()));
        if (network != null) {
            long used = 0L;
            long room = 0L;
            for (final NetworkManagerPayload.IndexFrame frame : network.index()) {
                used += frame.used();
                room += frame.capacity();
            }
            if (room > 0L) {
                out.add(new Total(NetManagerTexts.INDEX_MEMORY, PagePen.say(NetManagerTexts.USED_OF.with(
                        NetManagerModel.bytes(used), NetManagerModel.bytes(room))), share(used, room),
                        PagePen.say(NetManagerTexts.FROM_MACHINES.of(network.index().size())), c.memory()));
            }
            final int fibre = network.hardware().opticalUp() + network.hardware().opticalDown();
            if (fibre > 0) {
                out.add(new Total(NetManagerTexts.OPTICAL, PagePen.say(NetManagerTexts.OPTICAL_UP.with(
                        network.hardware().opticalUp(), fibre)), share(network.hardware().opticalUp(), fibre),
                        network.hardware().slowestNode().isEmpty() ? "" : PagePen.say(
                                NetManagerTexts.SLOWEST_LINK.with(network.hardware().slowestNode())), c.fibre()));
            }
        }
        final int drawn = now.watts().length == 0 ? 0 : now.watts()[now.watts().length - 1];
        int most = 1;
        for (final int watts : now.watts()) {
            most = Math.max(most, watts);
        }
        out.add(new Total(NetManagerTexts.POWER, NetManagerModel.watts(drawn), share(drawn, most),
                PagePen.say(NetManagerTexts.FROM_MACHINES.of(this.model.machines().size() - this.model.down())),
                c.power()));
        return out;
    }

    private List<Kind> kinds() {
        final List<Kind> out = new ArrayList<>();
        out.add(this.kind(NetManagerTexts.MANY_MAINFRAME, NetworkNodeInfo.KIND_MAINFRAME));
        out.add(this.kind(NetManagerTexts.MANY_SUBFRAMES, NetworkNodeInfo.KIND_SUBFRAME));
        out.add(this.kind(NetManagerTexts.MANY_SERVERS, NetworkNodeInfo.KIND_SERVER));
        out.add(this.kind(NetManagerTexts.MANY_SUPERCOMPUTERS, NetworkNodeInfo.KIND_SUPERCOMPUTER));
        out.add(this.kind(NetManagerTexts.MANY_CRAFTING, NetworkNodeInfo.KIND_CRAFTING,
                NetworkNodeInfo.KIND_CLUSTER_MANAGEMENT));
        out.add(this.kind(NetManagerTexts.MANY_COMPUTERS, NetworkNodeInfo.KIND_PC));
        out.add(this.kind(NetManagerTexts.MANY_ACCESS_POINTS, NetworkNodeInfo.KIND_ACCESS_POINT));
        out.add(this.kind(NetManagerTexts.MANY_PORTABLES, NetworkNodeInfo.KIND_SMARTPHONE, NetworkNodeInfo.KIND_TABLET,
                NetworkNodeInfo.KIND_PDA));
        out.add(this.kind(NetManagerTexts.MANY_GATEWAYS, NetworkNodeInfo.KIND_WAN_GATEWAY));
        final NetworkMapPayload map = NetworkMapCache.of(this.model.host());
        out.add(new Kind(NetManagerTexts.MANY_FEDERATED, Kind.FEDERATED, map == null ? 0 : map.peers().size(), null));
        return out;
    }

    private Kind kind(final TextKey name, final int... kinds) {
        NetManagerModel.Machine first = null;
        for (final NetManagerModel.Machine machine : this.model.machines()) {
            for (final int kind : kinds) {
                if (first == null && machine.node().kind() == kind) {
                    first = machine;
                }
            }
        }
        return new Kind(name, first == null ? kinds[0] : first.node().kind(), this.count(kinds), first);
    }

    private int count(final int... kinds) {
        int count = 0;
        for (final NetManagerModel.Machine machine : this.model.machines()) {
            for (final int kind : kinds) {
                count += machine.node().kind() == kind ? 1 : 0;
            }
        }
        return count;
    }

    private String nameOf(final int kind) {
        for (final NetManagerModel.Machine machine : this.model.machines()) {
            if (machine.node().kind() == kind) {
                return machine.name();
            }
        }
        return "";
    }

    private static int share(final long used, final long of) {
        return of <= 0L ? 0 : (int) Math.min(100L, used * 100L / of);
    }

    private record Total(TextKey name, String value, int percent, String from, int colour) {
    }

    private record Kind(TextKey name, int kind, int count, @Nullable NetManagerModel.Machine first) {

        /** Not a machine at all: a network past a gateway. */
        static final int FEDERATED = -1;
    }
}
