/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.operation.payload.NetworkPulsePayload.Service;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.text.Text;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * Every service of every machine of the network as a card: what it is, where it runs, at which port and whether it is
 * up, with the way to stop it or start it again. The engine that plans the network's work leads to its own page.
 */
final class NetServicesPage implements INetPage {

    private final NetManagerModel model;
    private final INetManager manager;
    private final Runnable engine;
    private final BooleanSupplier planning;
    private final SearchBox search = new SearchBox("find_service", NetManagerTexts.FIND_SERVICE);
    /* Where each service stands, by the machine and the program, given out as they are first seen. */
    private final Map<String, Integer> places = new HashMap<>();
    private int scroll;
    private int over;

    private static final int CARD_H = 50;
    private static final int GAP = 5;
    private static final int TOP = 25;

    /**
     * @param engine   opens the page of the engine that plans the network's work
     * @param planning whether the Mainframe has such an engine
     */
    NetServicesPage(final NetManagerModel model, final INetManager manager, final Runnable engine,
                    final BooleanSupplier planning) {
        this.model = model;
        this.manager = manager;
        this.engine = engine;
        this.planning = planning;
    }

    @Override
    public SearchBox search() {
        return this.search;
    }

    @Override
    public void shares(final SharedFields fields, final String page) {
        fields.number(page + "scroll", () -> this.scroll, told -> this.scroll = Math.max(0, told));
    }

    @Override
    public boolean scrolled(final int notches) {
        this.scroll = Math.max(0, Math.min(this.over, this.scroll - notches * (CARD_H + GAP) / 2));
        return true;
    }

    @Override
    public void render(final PagePen pen, final int x, final int y, final int w, final int h) {
        final List<Service> all = this.model.pulse() == null ? List.of() : this.kept(this.model.pulse().services());
        this.search.render(pen, x + 8, y + 6, Math.min(100, w / 3));
        int right = x + w - 8;
        if (this.planning.getAsBoolean()) {
            final String manage = PagePen.say(NetManagerTexts.MANAGE);
            right -= pen.smallW(manage) + 12;
            pen.button("engine", right, y + 6, 0, manage, false, this.engine);
            right -= 6;
        }
        final long machines = all.stream().map(Service::node).distinct().count();
        final String count = all.isEmpty() ? "" : PagePen.say(NetManagerTexts.SERVICE_COUNT.of(all.size(), all.size(),
                machines));
        if (right - pen.smallW(count) > x + 16 + Math.min(100, w / 3)) {
            pen.smallTo(count, right, y + 9, pen.dim());
        }
        final List<Service> shown = all.stream().filter(one -> this.search.finds(one.name(), one.machine())).toList();
        final int top = y + TOP;
        final int room = h - TOP;
        if (shown.isEmpty()) {
            pen.wrap(PagePen.say(NetManagerTexts.NO_SERVICES), x + 8, top + 4, w - 16, pen.dim());
            return;
        }
        final int each = (w - 22) / 2;
        final int whole = (shown.size() + 1) / 2 * (CARD_H + GAP) + 3;
        this.over = Math.max(0, whole - room);
        this.scroll = Math.min(this.scroll, this.over);
        Draw.pushScissor(pen.graphics(), x, top, x + w, top + room);
        try {
            for (int i = 0; i < shown.size(); i++) {
                final int cy = top + i / 2 * (CARD_H + GAP) - this.scroll;
                if (cy + CARD_H > top && cy < top + room) {
                    this.card(pen, x + 8 + i % 2 * (each + 6), cy, each, shown.get(i), i);
                }
            }
        } finally {
            Draw.popScissor(pen.graphics());
        }
        pen.scrolled(x + w - 4, top, room - 2, this.scroll, whole, room, to -> this.scroll = to);
    }

    /*
     * The services in the places they were first seen at, the new ones after them: a card that moved as one started
     * would put another under the pointer, and the next press would start that one.
     */
    private List<Service> kept(final List<Service> told) {
        told.forEach(one -> this.places.putIfAbsent(placeOf(one), this.places.size()));
        return told.stream().sorted(Comparator.comparingInt(one -> this.places.get(placeOf(one)))).toList();
    }

    private static String placeOf(final Service one) {
        return one.node() + "/" + one.program();
    }

    private void card(final PagePen pen, final int x, final int y, final int w, final Service one, final int index) {
        final NetManagerPalette.Colours c = NetManagerPalette.get();
        final int tone = one.running() ? c.good() : pen.dim();
        pen.card(x, y, w, CARD_H);
        pen.fill(x, y, 2, CARD_H, tone);
        pen.graphics().pose().pushPose();
        pen.graphics().pose().translate(x + 9, y + 7, 0);
        pen.graphics().pose().scale(1.5F, 1.5F, 1.0F);
        ProgramIcons.draw(pen.graphics(), 0, 0, ProgramIcons.SIZE, ProgramIcons.SIZE, programOf(one),
                pen.skin().iconSet());
        pen.graphics().pose().popPose();
        pen.strong(pen.cut(one.name(), (w - 46) * 85 / 100), x + 39, y + 7, pen.ink());
        final Text where = one.port() > 0 ? NetManagerTexts.ON_MACHINE_PORT.with(one.machine(), one.port())
                : NetManagerTexts.ON_MACHINE.with(one.machine());
        pen.small(pen.cut(PagePen.say(where), w - 44), x + 39, y + 17, pen.dim());
        pen.small(PagePen.say(one.running() ? NetManagerTexts.SERVICE_ON : NetManagerTexts.SERVICE_STOPPED), x + 39,
                y + 33, tone);
        pen.button("service." + index, x + w - 45, y + 30, 39, PagePen.say(one.running() ? NetManagerTexts.STOP
                : NetManagerTexts.START), !one.running(),
                () -> this.manager.service(one.node(), one.program(), !one.running()));
    }

    @Nullable
    private static ResourceLocation programOf(final Service one) {
        return ResourceLocation.tryParse(one.program());
    }
}
