/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.NetworkNodeInfo;
import dev.jstech.computers.operation.payload.NetworkPulsePayload;
import dev.jstech.computers.operation.payload.RequestNetworkManagerPayload;
import dev.jstech.computers.operation.payload.RequestNetworkPulsePayload;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.time.GameCalendar;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The network as Droidix shows it on a PC (computers/docs/design/operating-systems.md): every machine on a row, with
 * what it does and how busy it is, the ones that want a hand first; a press on one tells more of it, and one on the
 * network's name opens what the network keeps.
 */
@TextHolder
public final class DroidixNetworkApp implements IDesktopApp {

    private final IHostAddress host;
    private final NetManagerModel model;
    private final List<DroidixPen.Hit> hits = new ArrayList<>();
    private long pulseAt;
    private long networkAt;
    private int scroll;
    private int most;

    private static final long PULSE_MS = 1_000L;
    private static final long NETWORK_MS = 2_000L;
    private static final int ROW_H = 21;
    private static final int OPEN_H = 43;
    private static final int GAP = 3;
    private static final int TOP = 23;
    private static final int METER_W = 48;
    /* From what share of its processor a machine is told to be busy, and then to want a hand. */
    private static final int BUSY = 70;
    private static final int TOO_BUSY = 90;
    private static final TextKey OF_UP = TextKey.of("jsc.droidix.network.of_up", "%s of %s up");
    private static final TextKey LOOKING = TextKey.of("jsc.droidix.network.looking", "Asking the network..");
    private static final TextKey NONE = TextKey.of("jsc.droidix.network.none", "This PC is on no network.");
    private static final TextKey DOWN_SINCE = TextKey.of("jsc.droidix.network.down_since", "Down since Day %s");
    private static final TextKey DOWN = TextKey.of("jsc.droidix.network.down", "Down");
    private static final TextKey PERCENT = TextKey.of("jsc.droidix.network.percent", "%s%%");
    private static final TextKey MEMORY = TextKey.of("jsc.droidix.network.memory", "Memory %s%%");
    private static final TextKey TRAFFIC = TextKey.of("jsc.droidix.network.traffic", "%s items a tick");
    private static final TextKey UP_FOR = TextKey.of("jsc.droidix.network.up_for", "Up %s");

    DroidixNetworkApp(final IHostAddress host) {
        this.host = host;
        this.model = new NetManagerModel(host);
        NetworkManagerApp.feed(this.model);
    }

    @Override
    public String title() {
        return ProgramClient.nameOf("droidix_network");
    }

    @Override
    public int defaultWidth() {
        return 196;
    }

    @Override
    public int defaultHeight() {
        return 212;
    }

    @Override
    public int minWidth() {
        return 150;
    }

    @Override
    public int minHeight() {
        return 90;
    }

    @Override
    public boolean fillsWindow() {
        return true;
    }

    @Override
    public void shares(final SharedFields fields) {
        fields.number("scroll", () -> this.scroll, told -> this.scroll = Math.max(0, told));
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mouseX, final int mouseY, final float partialTick) {
        this.beat();
        this.hits.clear();
        final DroidixPen pen = new DroidixPen(g, font, this.hits, mouseX, mouseY);
        final DroidixInk.Colours c = pen.colours();
        if (this.model.network() == null || this.model.network().networkId().isEmpty()) {
            pen.textMid(DroidixPen.say(this.model.network() == null ? LOOKING : NONE), x + width / 2.0F,
                    y + height / 2.0F, c.dim(), DroidixPen.SMALL);
            return;
        }
        // What runs a system: an access point is no machine to look after, as the desk's own count has it.
        final List<NetManagerModel.Machine> machines = this.model.machines().stream()
                .filter(machine -> machine.node().kind() != NetworkNodeInfo.KIND_ACCESS_POINT).toList();
        final long down = machines.stream().filter(machine -> !machine.up()).count();
        final String up = DroidixPen.say(OF_UP.with(machines.size() - down, machines.size()));
        final float upW = pen.wide(up, DroidixPen.SMALL);
        pen.text(up, x + width - 9 - upW, y + 9, c.accent(), DroidixPen.SMALL);
        final float named = pen.text(pen.cut(this.model.networkName(), width - 28 - upW, DroidixPen.WORDS), x + 10,
                y + 8, c.ink(), DroidixPen.WORDS);
        if (pen.over(x + 8, y + 4, named + 4, 14)) {
            pen.rect(x + 10, y + 17, named, DroidixPen.THIN, c.accent());
        }
        pen.hit("items", x + 8, y + 4, named + 4, 14, () -> ActiveDesktop.openProgramById("network"));
        int at = y + TOP;
        int shown = 0;
        for (int i = this.scroll; i < machines.size(); i++) {
            final NetManagerModel.Machine machine = machines.get(i);
            final boolean open = machine.id().equals(this.model.picked());
            final int tall = open ? OPEN_H : ROW_H;
            if (at + tall > y + height - 2) {
                break;
            }
            this.machine(pen, machine, x + 7, at, width - 14, tall, open);
            at += tall + GAP;
            shown++;
        }
        this.most = Math.max(0, machines.size() - Math.max(1, shown));
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        for (int i = this.hits.size() - 1; i >= 0; i--) {
            final DroidixPen.Hit hit = this.hits.get(i);
            if (hit.holds(mouseX, mouseY)) {
                hit.pressed().run();
                return;
            }
        }
    }

    @Override
    public boolean mouseScrolled(final double delta) {
        this.scroll = Math.max(0, Math.min(Math.max(this.most, 0), this.scroll - (int) Math.signum(delta)));
        return true;
    }

    /** The middle of what is drawn that goes by {@code id}, or null when it is not shown. */
    int[] point(final String id) {
        return DroidixPen.point(this.hits, id);
    }

    private void machine(final DroidixPen pen, final NetManagerModel.Machine machine, final int x, final int y,
                         final int w, final int h, final boolean open) {
        final DroidixInk.Colours c = pen.colours();
        final NetworkPulsePayload.Row row = machine.row();
        final int cpu = row == null ? -1 : row.cpu();
        final boolean up = machine.up();
        final int tone = !up || cpu > TOO_BUSY ? c.bad() : cpu > BUSY ? c.warn() : c.accent();
        pen.rect(x, y, w, h, c.card());
        pen.hover(x, y, w, h);
        final float room = w - 20 - METER_W;
        pen.text(pen.cut(machine.name(), room, DroidixPen.WORDS), x + 5, y + 3, c.ink(), DroidixPen.WORDS);
        final Text what = up ? row == null || row.runs().isEmpty() ? machine.kindName().text()
                : Text.literal(row.runs())
                : row == null || row.downSince() == NetworkPulsePayload.NEVER ? DOWN.text()
                : DOWN_SINCE.with(GameCalendar.day(row.downSince()));
        pen.text(pen.cut(DroidixPen.say(what), up ? room : w - 12, DroidixPen.SMALL), x + 5, y + 13, up ? c.dim()
                : c.bad(), DroidixPen.SMALL);
        if (up && cpu >= 0) {
            pen.meter(x + w - 7 - METER_W, y + 6, METER_W, cpu / 100.0, 3, tone);
            pen.textTo(DroidixPen.say(PERCENT.with(cpu)), x + w - 7, y + 13, c.dim(), DroidixPen.SMALL);
        }
        if (open && row != null) {
            final List<Text> facts = new ArrayList<>();
            if (!row.address().isEmpty()) {
                facts.add(Text.literal(row.address()));
            }
            if (row.memory() >= 0) {
                facts.add(MEMORY.with(row.memory()));
            }
            facts.add(TRAFFIC.with(row.traffic()));
            final String upFor = NetManagerModel.upFor(machine.node().upTicks());
            if (up && !upFor.isEmpty()) {
                facts.add(UP_FOR.with(upFor));
            }
            for (int i = 0; i < Math.min(4, facts.size()); i++) {
                pen.text(pen.cut(DroidixPen.say(facts.get(i)), w / 2.0F - 8, DroidixPen.SMALL),
                        x + 5 + i % 2 * (w - 6) / 2.0F, y + 24 + i / 2 * 9, c.dim(), DroidixPen.SMALL);
            }
        }
        pen.hit("machine." + machine.name(), x, y, w, h, () -> this.model.pick(open ? "" : machine.id()));
    }

    /* As often as each is due, what the network is and how its machines are. */
    private void beat() {
        final long now = Util.getMillis();
        NetworkManagerApp.feed(this.model);
        if (now - this.networkAt >= NETWORK_MS) {
            this.networkAt = now;
            PacketDistributor.sendToServer(new RequestNetworkManagerPayload(this.host));
        }
        if (now - this.pulseAt >= PULSE_MS) {
            this.pulseAt = now;
            PacketDistributor.sendToServer(new RequestNetworkPulsePayload(this.host, ""));
        }
    }
}
