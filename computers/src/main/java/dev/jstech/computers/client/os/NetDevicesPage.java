/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.client.glasses.GlassesClient;
import dev.jstech.computers.operation.payload.NetworkNodeInfo;
import dev.jstech.computers.operation.payload.NetworkPulsePayload;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.time.GameCalendar;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * The network's machines in groups by kind, each with its picture, its address and how hard it works; and beside them
 * all that is known of the one picked, its last hour and what can be done with it.
 */
final class NetDevicesPage implements INetPage {

    private final NetManagerModel model;
    private final INetManager manager;
    private final SearchBox search = new SearchBox("find_machine", NetManagerTexts.FIND_MACHINE);
    private final Set<Group> shut = new HashSet<>();
    private Show show = Show.ALL;
    private int scroll;
    private int over;
    private boolean overList;

    private static final int PANEL_W = 134;
    private static final int ROW_H = 18;
    private static final int GROUP_H = 11;
    private static final int HEAD_Y = 24;
    private static final int LOAD_W = 28;
    /* Under this width the panel of the one picked is left out, for the list to keep its columns. */
    private static final int WITH_PANEL = 330;
    private static final String[] OPEN = {"X...X", ".X.X.", "..X.."};
    private static final String[] SHUT = {"X..", ".X.", "..X", ".X.", "X.."};

    NetDevicesPage(final NetManagerModel model, final INetManager manager) {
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
                .words(page + "shut", () -> this.shut.stream().map(Group::name).sorted().toList(), told -> {
                    this.shut.clear();
                    for (final Group each : Group.values()) {
                        if (told.contains(each.name())) {
                            this.shut.add(each);
                        }
                    }
                })
                .number(page + "scroll", () -> this.scroll, told -> this.scroll = Math.max(0, told));
    }

    @Override
    public boolean scrolled(final int notches) {
        if (this.overList) {
            this.scroll = Math.max(0, Math.min(this.over, this.scroll - notches * ROW_H));
        }
        return this.overList;
    }

    @Override
    public void render(final PagePen pen, final int x, final int y, final int w, final int h) {
        final boolean panel = w >= WITH_PANEL;
        final int listW = panel ? w - PANEL_W : w;
        final int all = this.model.machines().size();
        final int down = this.model.down();
        final int searchW = Math.min(82, w / 4);
        this.search.render(pen, x + 8, y + 6, searchW);
        int at = x + 14 + searchW;
        at = pen.chip("devices.all", at, y + 6, PagePen.say(NetManagerTexts.ALL_COUNT.with(all)),
                this.show == Show.ALL, () -> this.show(Show.ALL));
        at = pen.chip("devices.up", at, y + 6, PagePen.say(NetManagerTexts.UP_COUNT.with(all - down)),
                this.show == Show.UP, () -> this.show(Show.UP));
        at = pen.chip("devices.down", at, y + 6, PagePen.say(NetManagerTexts.DOWN_COUNT.with(down)),
                this.show == Show.DOWN, () -> this.show(Show.DOWN));
        final String grouped = PagePen.say(NetManagerTexts.GROUPED);
        if (at + pen.smallW(grouped) + 8 < x + w) {
            pen.smallTo(grouped, x + w - 10, y + 9, pen.dim());
        }
        this.list(pen, x, y + HEAD_Y, listW, h - HEAD_Y);
        if (panel) {
            this.panel(pen, x + w - PANEL_W, y + HEAD_Y, h - HEAD_Y);
        }
    }

    private void show(final Show which) {
        this.show = which;
        this.scroll = 0;
    }

    private void list(final PagePen pen, final int x, final int y, final int w, final int h) {
        final int upX = x + w - 9;
        final int memoryX = upX - 66;
        final int cpuX = memoryX - 34;
        final int addressX = cpuX - 54;
        pen.head(x, y, w);
        pen.small(PagePen.say(NetManagerTexts.MACHINE), x + 8, y + 2, pen.dim());
        pen.small(PagePen.say(NetManagerTexts.ADDRESS), addressX, y + 2, pen.dim());
        pen.small(PagePen.say(NetManagerTexts.CPU), cpuX, y + 2, pen.dim());
        pen.small(PagePen.say(NetManagerTexts.MEMORY), memoryX, y + 2, pen.dim());
        pen.smallTo(PagePen.say(NetManagerTexts.UP), upX, y + 2, pen.dim());
        final int top = y + 11;
        final int room = h - 11;
        this.overList = pen.over(x, top, w, room);
        Draw.pushScissor(pen.graphics(), x, top, x + w, top + room);
        int at = top + 2 - this.scroll;
        boolean any = false;
        try {
            for (final Group group : Group.values()) {
                final List<NetManagerModel.Machine> machines = this.in(group);
                if (machines.isEmpty()) {
                    continue;
                }
                any = true;
                final boolean closed = this.shut.contains(group) && this.search.empty();
                pen.glyph(closed ? SHUT : OPEN, x + 8, at + (closed ? 2 : 3), pen.dim());
                final int nameEnd = x + 17 + pen.strong(PagePen.say(group.title), x + 17, at + 1, pen.accent());
                pen.fill(nameEnd + 5, at + 4, Math.max(0, x + w - 12 - nameEnd - 5), 1, pen.line());
                if (visible(at, top, room)) {
                    pen.spot("group." + group.id, x, at, w - 6, GROUP_H, () -> {
                        if (!this.shut.remove(group)) {
                            this.shut.add(group);
                        }
                    });
                }
                at += GROUP_H;
                if (closed) {
                    at += 3;
                    continue;
                }
                for (final NetManagerModel.Machine machine : machines) {
                    if (visible(at, top, room)) {
                        this.row(pen, x, at, w, machine, addressX, cpuX, memoryX, upX);
                    }
                    at += ROW_H;
                }
                at += 3;
            }
            if (!any) {
                pen.small(PagePen.say(NetManagerTexts.NONE_FOUND), x + 8, top + 6, pen.dim());
            }
        } finally {
            Draw.popScissor(pen.graphics());
        }
        final int whole = at + this.scroll - top;
        this.over = Math.max(0, whole - room);
        this.scroll = Math.min(this.scroll, this.over);
        pen.scrolled(x + w - 4, top + 2, room - 4, this.scroll, whole, room, to -> this.scroll = to);
    }

    private static boolean visible(final int at, final int top, final int room) {
        return at + ROW_H > top && at < top + room;
    }

    private void row(final PagePen pen, final int x, final int at, final int w,
                     final NetManagerModel.Machine machine, final int addressX, final int cpuX, final int memoryX,
                     final int upX) {
        final NetManagerPalette.Colours c = NetManagerPalette.get();
        final boolean picked = machine.id().equals(this.model.picked());
        if (picked || pen.over(x + 2, at - 1, w - 7, ROW_H)) {
            pen.fill(x + 2, at - 1, w - 7, ROW_H, picked ? pen.skin().listSelect() : pen.skin().listHover());
        }
        final boolean up = machine.up();
        final int ink = up ? pen.skin().listRowText(picked) : pen.dim();
        final int dim = picked ? pen.skin().listRowText(true) : pen.dim();
        MachinePictures.draw(pen.graphics(), x + 9, at, machine.node().kind(), machine.era(), pen.skin());
        pen.fill(x + 22, at + 12, 4, 4, picked ? pen.skin().listSelect() : pen.page());
        pen.fill(x + 23, at + 13, 3, 3, up ? c.good() : c.bad());
        pen.small(pen.cut(machine.name(), addressX - x - 34), x + 31, at + 1, ink);
        final String under = !machine.hostname().isEmpty() && !machine.hostname().equalsIgnoreCase(machine.name())
                ? machine.hostname() : NetworkLinkWords.of(machine.node().link());
        pen.small(pen.cut(under, addressX - x - 34), x + 31, at + 9, dim);
        pen.small(machine.address(), addressX, at + 5, ink);
        if (!up) {
            final long since = machine.row() == null ? NetworkPulsePayload.NEVER : machine.row().downSince();
            pen.small(PagePen.say(since == NetworkPulsePayload.NEVER ? NetManagerTexts.DOWN.text()
                    : NetManagerTexts.DOWN_SINCE.with(GameCalendar.day(since))), cpuX, at + 5, c.bad());
        } else if (machine.cpu() < 0) {
            pen.small(pen.cut(NetworkLinkWords.of(machine.node().link()), upX - cpuX - 24), cpuX, at + 5, dim);
        } else {
            pen.load(cpuX, at + 6, LOAD_W, machine.cpu());
            pen.load(memoryX, at + 6, LOAD_W, machine.memory());
        }
        pen.smallTo(NetManagerModel.upFor(up ? machine.node().upTicks() : 0L), upX, at + 5, dim);
        pen.spot("machine." + machine.id(), x + 2, at - 1, w - 7, ROW_H, () -> this.model.pick(machine.id()));
    }

    /* All that is known of the one picked. */
    private void panel(final PagePen pen, final int x, final int y, final int h) {
        final NetManagerPalette.Colours c = NetManagerPalette.get();
        pen.fill(x, y, PANEL_W, h, pen.soft());
        pen.fill(x, y, 1, h, pen.line());
        final NetManagerModel.Machine machine = this.model.machine(this.model.picked());
        if (machine == null) {
            pen.wrap(PagePen.say(NetManagerTexts.PICK_ONE), x + 8, y + 8, PANEL_W - 16, pen.dim());
            return;
        }
        MachinePictures.large(pen.graphics(), x + 8, y + 7, machine.node().kind(), machine.era(), pen.skin(), 2.0F);
        final String title = machine.hostname().isEmpty() ? machine.name() : machine.hostname();
        pen.strong(pen.cut(title, PANEL_W - 54), x + 46, y + 10, pen.ink());
        pen.small(pen.cut(PagePen.say(machine.kindName()), PANEL_W - 50), x + 46, y + 20, pen.dim());
        pen.fill(x + 46, y + 31, 4, 4, machine.up() ? c.good() : c.bad());
        final String upFor = NetManagerModel.upFor(machine.node().upTicks());
        pen.small(PagePen.say(!machine.up() ? NetManagerTexts.DOWN.text() : upFor.isEmpty() ? NetManagerTexts.UP.text()
                : NetManagerTexts.UP_FOR.with(upFor)), x + 53, y + 30, pen.ink());
        int at = y + 46;
        for (final Fact fact : this.facts(machine)) {
            pen.small(PagePen.say(fact.name()), x + 8, at, pen.dim());
            final int room = PANEL_W - 19 - pen.smallW(PagePen.say(fact.name()));
            pen.smallTo(pen.cut(fact.value(), room), x + PANEL_W - 7, at, pen.ink());
            at += 10;
        }
        final String about = NetworkLinkWords.about(machine.node());
        if (!about.isEmpty()) {
            at = pen.wrap(about, x + 8, at, PANEL_W - 15, machine.node().link().up() ? pen.dim() : c.bad());
        }
        at += 3;
        final int buttons = this.links(pen, x, y + h - 32, machine.id());
        final NetworkPulsePayload.Hour hour = this.model.pulse() == null
                || !this.model.pulse().picked().id().equals(machine.id()) ? NetworkPulsePayload.Hour.NONE
                : this.model.pulse().picked();
        if (machine.cpu() >= 0) {
            at = this.graph(pen, x, at, buttons, NetManagerTexts.CPU,
                    PagePen.say(NetManagerTexts.PERCENT.with(machine.cpu())), hour.cpu(), 100);
            at = this.graph(pen, x, at, buttons, NetManagerTexts.MEMORY,
                    PagePen.say(NetManagerTexts.PERCENT.with(machine.memory())), hour.memory(), 100);
            this.graph(pen, x, at, buttons, NetManagerTexts.TRAFFIC, PagePen.say(NetManagerTexts.PER_TICK.with(
                    machine.row() == null ? 0 : machine.row().traffic())), hour.traffic(),
                    Math.max(1, Arrays.stream(hour.traffic()).max().orElse(1)));
        }
        this.actions(pen, x, y + h - 32, machine);
    }

    /*
     * Over the buttons: the machine drawn part by part on a holographic monitor in place of the Map, and the way to it
     * through the augmented reality glasses of whoever has a pair on them. Gives where what is above them ends.
     */
    private int links(final PagePen pen, final int x, final int foot, final String id) {
        final boolean shown = id.equals(this.manager.partsShown());
        int at = foot - 11;
        this.link(pen, "part_by_part", x, at, shown ? NetManagerTexts.BACK_TO_MAP : NetManagerTexts.PART_BY_PART,
                () -> {
                    if (shown) {
                        // The Map stands on the hologram while its page is open, so it is opened too.
                        this.manager.showParts(null);
                        this.manager.go(NetPage.MAP);
                    } else {
                        this.manager.showParts(id);
                    }
                });
        if (GlassesClient.carried()) {
            at -= 10;
            this.link(pen, "lead_glasses", x, at, NetManagerTexts.LEAD_GLASSES, () -> GlassesClient.leadTo(id));
        }
        return at - 2;
    }

    private void link(final PagePen pen, final String id, final int x, final int y, final TextKey words,
                      final Runnable pressed) {
        final String said = pen.cut(PagePen.say(words), PANEL_W - 15);
        final int wide = pen.smallW(said);
        pen.small(said, x + 8, y, pen.accent());
        if (pen.over(x + 8, y - 1, wide, 9)) {
            pen.fill(x + 8, y + 7, wide, 1, pen.accent());
        }
        pen.spot(id, x + 8, y - 1, wide, 9, pressed);
    }

    private List<Fact> facts(final NetManagerModel.Machine machine) {
        final List<Fact> facts = new ArrayList<>();
        if (!machine.address().isEmpty()) {
            facts.add(new Fact(NetManagerTexts.ADDRESS, machine.address()));
        }
        if (!machine.node().osLabel().isEmpty()) {
            facts.add(new Fact(NetManagerTexts.SYSTEM, machine.node().osLabel()));
        }
        if (machine.row() != null && !machine.row().runs().isEmpty()) {
            facts.add(new Fact(NetManagerTexts.RUNS, machine.row().runs()));
        }
        if (machine.row() != null && machine.row().place() > 0) {
            facts.add(new Fact(NetManagerTexts.RACK, PagePen.say(NetManagerTexts.RACK_PLACE.with(
                    machine.row().place()))));
        }
        final String link = NetworkLinkWords.of(machine.node().link());
        if (!link.isEmpty()) {
            facts.add(new Fact(NetManagerTexts.LINK, link));
        }
        return facts;
    }

    /* A name, its value now and its last hour in a box; gives where the next goes, or the same when none fits. */
    private int graph(final PagePen pen, final int x, final int at, final int foot, final TextKey name,
                      final String value, final int[] history, final int top) {
        if (at + 28 > foot) {
            return at;
        }
        pen.small(PagePen.say(name), x + 8, at, pen.dim());
        pen.smallTo(value, x + PANEL_W - 7, at, pen.ink());
        pen.card(x + 8, at + 9, PANEL_W - 15, 17);
        pen.area(x + 9, at + 10, PANEL_W - 17, 15, history, top, pen.accent());
        return at + 30;
    }

    private void actions(final PagePen pen, final int x, final int y, final NetManagerModel.Machine machine) {
        final int half = (PANEL_W - 18) / 2;
        final String id = machine.id();
        final int kind = machine.node().kind();
        final boolean computer = machine.cpu() >= 0;
        if (computer && machine.up() && kind != NetworkNodeInfo.KIND_MAINFRAME) {
            pen.button("connect", x + 7, y, half, PagePen.say(NetManagerTexts.CONNECT), true,
                    () -> this.manager.connect(id));
        } else {
            pen.buttonOff(x + 7, y, half, PagePen.say(NetManagerTexts.CONNECT));
        }
        pen.button("on_the_map", x + 11 + half, y, half, PagePen.say(NetManagerTexts.ON_THE_MAP), false,
                () -> this.manager.onTheMap(id));
        if (computer) {
            pen.button("rename_machine", x + 7, y + 16, half, PagePen.say(NetManagerTexts.RENAME), false,
                    () -> this.manager.renameMachine(id));
            pen.button("fix_ip", x + 11 + half, y + 16, half, PagePen.say(NetManagerTexts.FIX_IP), false,
                    () -> this.manager.address(id));
        }
    }

    /* The machines of that group the search and the choice of up or down leave. */
    private List<NetManagerModel.Machine> in(final Group group) {
        final List<NetManagerModel.Machine> out = new ArrayList<>();
        for (final NetManagerModel.Machine machine : this.model.machines()) {
            if (Group.of(machine.node().kind()) == group && (this.show == Show.ALL
                    || machine.up() == (this.show == Show.UP))
                    && this.search.finds(machine.name(), machine.hostname(), machine.address())) {
                out.add(machine);
            }
        }
        return out;
    }

    private enum Show {
        ALL, UP, DOWN
    }

    private record Fact(TextKey name, String value) {
    }

    /** The groups the machines stand in, on this page and on the Map. */
    enum Group {

        FRAMES("frames", NetManagerTexts.KIND_FRAMES),
        SERVERS("servers", NetManagerTexts.KIND_SERVERS),
        CRAFTING("crafting", NetManagerTexts.KIND_CRAFTING),
        COMPUTERS("computers", NetManagerTexts.KIND_COMPUTERS),
        WIRELESS("wireless", NetManagerTexts.KIND_WIRELESS),
        OUTSIDE("outside", NetManagerTexts.KIND_OUTSIDE);

        private final String id;
        private final TextKey title;

        Group(final String id, final TextKey title) {
            this.id = id;
            this.title = title;
        }

        TextKey title() {
            return this.title;
        }

        static Group of(final int kind) {
            return switch (kind) {
                case NetworkNodeInfo.KIND_MAINFRAME, NetworkNodeInfo.KIND_SUBFRAME -> FRAMES;
                case NetworkNodeInfo.KIND_SERVER -> SERVERS;
                case NetworkNodeInfo.KIND_CRAFTING, NetworkNodeInfo.KIND_CLUSTER_MANAGEMENT,
                        NetworkNodeInfo.KIND_SUPERCOMPUTER, NetworkNodeInfo.KIND_SUPERCOMPUTER_NODE -> CRAFTING;
                case NetworkNodeInfo.KIND_ACCESS_POINT, NetworkNodeInfo.KIND_PDA, NetworkNodeInfo.KIND_SMARTPHONE,
                        NetworkNodeInfo.KIND_TABLET -> WIRELESS;
                case NetworkNodeInfo.KIND_WAN_GATEWAY -> OUTSIDE;
                default -> COMPUTERS;
            };
        }
    }
}
