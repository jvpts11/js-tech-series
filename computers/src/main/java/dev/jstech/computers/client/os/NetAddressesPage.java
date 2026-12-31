/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.operation.payload.NetworkNodeInfo;
import dev.jstech.computers.operation.payload.network.NetworkAddressingPayload;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.util.ShortId;
import java.util.ArrayList;
import java.util.List;

/**
 * The Addressing page of the Network Manager (computers/docs/design/internet.md): the choice of its four parts along the
 * top and, on the first, the network's domain, its range inside, its address outside and its IPv6 prefix, and every
 * computer by its name, its hostname, its address, how it has it and the names that lead to it, a hostname two of them
 * hold in red. What can be done to the one picked stands along the foot. The other three are drawn by
 * {@link NetworkAddressingView}, under the choice.
 */
final class NetAddressesPage implements INetPage {

    private final NetManagerModel model;
    private final NetworkAddressingView view;
    private int scroll;
    private int over;
    private boolean overList;

    /** Where a part starts under the choice of them, and how tall the foot is. */
    static final int UNDER_CHIPS = 24;
    static final int FOOT_H = 18;
    private static final int CARD_H = 36;
    private static final int ROW_H = 18;
    /* From this width on, the names that lead to a computer have a column. */
    private static final int WITH_NAMES = 330;

    NetAddressesPage(final NetManagerModel model, final NetworkAddressingView view) {
        this.model = model;
        this.view = view;
    }

    @Override
    public void shares(final SharedFields fields, final String page) {
        fields.number(page + "scroll", () -> this.scroll, told -> this.scroll = Math.max(0, told));
        this.view.shares(fields, page);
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
        int at = x + 8;
        for (final NetworkAddressingView.Part part : NetworkAddressingView.Part.values()) {
            at = pen.chip("addressing." + part.id(), at, y + 6, PagePen.say(part.title()), this.view.part() == part,
                    () -> this.view.show(part));
        }
        this.overList = false;
        final NetworkAddressingPayload data = this.view.data();
        if (data == null) {
            pen.small(PagePen.say(NetworkManagerTexts.LOADING), x + 8, y + UNDER_CHIPS + 4, pen.dim());
            return;
        }
        if (this.view.part() == NetworkAddressingView.Part.ADDRESSES) {
            this.cards(pen, data, x + 8, y + UNDER_CHIPS, w - 16);
            final int listY = y + UNDER_CHIPS + CARD_H + 7;
            this.list(pen, data, x, listY, w, y + h - FOOT_H - listY);
            this.foot(pen, x, y + h - FOOT_H, w);
        }
    }

    /* The network's domain, its range inside, its address outside and its IPv6 prefix, a card each. */
    private void cards(final PagePen pen, final NetworkAddressingPayload data, final int x, final int y,
                       final int w) {
        final List<String> domains = data.domains();
        final boolean own = domains.size() > 1;
        final List<Card> cards = List.of(
                new Card(NetManagerTexts.DOMAIN, domains.isEmpty() ? "" : own ? domains.get(1) : domains.getFirst(),
                        own ? PagePen.say(NetManagerTexts.AND_DOMAIN.with(domains.getFirst())) : ""),
                new Card(NetManagerTexts.INSIDE, data.inside(),
                        PagePen.say(NetManagerTexts.ADDRESSES_TAKEN.of(data.rows().size()))),
                new Card(NetManagerTexts.OUTSIDE, data.publicIpv4().isEmpty() ? PagePen.say(NetManagerTexts.NO_ADDRESS)
                        : data.publicIpv4(), PagePen.say(data.publicIpv4().isEmpty() ? NetManagerTexts.NO_GATEWAY.text()
                        : data.gateways() > 1 ? NetManagerTexts.THROUGH_MANY.with(data.gateways())
                        : NetManagerTexts.THROUGH_ONE.with(data.gateway()))),
                new Card(NetManagerTexts.IPV6, data.prefix(), PagePen.say(NetManagerTexts.IPV6_ON)));
        final int each = (w - 15) / cards.size();
        for (int i = 0; i < cards.size(); i++) {
            final Card card = cards.get(i);
            final int left = x + i * (each + 5);
            pen.card(left, y, each, CARD_H);
            pen.small(PagePen.say(card.name()), left + 5, y + 5, pen.dim());
            pen.strong(pen.cut(card.value(), (each - 10) * 85 / 100), left + 5, y + 15, pen.ink());
            pen.small(pen.cut(card.about(), each - 10), left + 5, y + 25, pen.dim());
        }
    }

    private void list(final PagePen pen, final NetworkAddressingPayload data, final int x, final int y, final int w,
                      final int h) {
        final boolean names = w >= WITH_NAMES;
        final int[] columns = names
                ? new int[] {x + 10, x + w * 29 / 100, x + w * 50 / 100, x + w * 67 / 100, x + w * 82 / 100}
                : new int[] {x + 10, x + w * 36 / 100, x + w * 62 / 100, x + w * 85 / 100, x + w};
        pen.head(x, y, w);
        final List<TextKey> heads = List.of(NetManagerTexts.COMPUTER, NetManagerTexts.HOSTNAME,
                NetManagerTexts.ADDRESS, NetManagerTexts.HOW, NetManagerTexts.ANSWERS_TO);
        for (int i = 0; i < (names ? heads.size() : heads.size() - 1); i++) {
            pen.small(pen.cut(PagePen.say(heads.get(i)), (i + 1 < columns.length ? columns[i + 1] : x + w) - columns[i]
                    - 4), columns[i], y + 2, pen.dim());
        }
        final int top = y + 11;
        final int room = h - 11;
        final List<NetworkAddressingPayload.Row> rows = data.rows();
        final int whole = rows.size() * ROW_H + 2;
        this.over = Math.max(0, whole - room);
        this.scroll = Math.min(this.scroll, this.over);
        this.overList = pen.over(x, top, w, room);
        Draw.pushScissor(pen.graphics(), x, top, x + w, top + room);
        try {
            for (int i = this.scroll / ROW_H; i < rows.size(); i++) {
                final int at = top + 2 + i * ROW_H - this.scroll;
                if (at >= top + room) {
                    break;
                }
                this.row(pen, data, rows.get(i), i, x, at, w, columns, names);
            }
        } finally {
            Draw.popScissor(pen.graphics());
        }
        pen.scrolled(x + w - 4, top + 2, room - 4, this.scroll, whole, room, to -> this.scroll = to);
    }

    private void row(final PagePen pen, final NetworkAddressingPayload data, final NetworkAddressingPayload.Row row,
                     final int index, final int x, final int at, final int w, final int[] columns,
                     final boolean names) {
        final boolean picked = this.view.picked() == index;
        if (picked || pen.over(x + 2, at - 1, w - 7, ROW_H)) {
            pen.fill(x + 2, at - 1, w - 7, ROW_H, picked ? pen.skin().listSelect() : pen.skin().listHover());
        }
        final int ink = pen.skin().listRowText(picked);
        final int dim = picked ? ink : pen.dim();
        final int bad = NetManagerPalette.get().bad();
        final NetManagerModel.Machine machine = this.model.machine(ShortId.of(row.node()));
        MachinePictures.draw(pen.graphics(), columns[0], at, machine == null ? NetworkNodeInfo.KIND_PC
                : machine.node().kind(), machine == null ? this.model.era() : machine.era(), pen.skin());
        pen.small(pen.cut(row.name().isEmpty() ? row.hostname() : row.name(), columns[1] - columns[0] - 25),
                columns[0] + 21, at + 5, ink);
        final String twice = PagePen.say(NetManagerTexts.TWICE);
        final int hostRoom = columns[2] - columns[1] - 4;
        if (row.duplicate()) {
            final String host = pen.cut(row.hostname(), hostRoom - pen.smallW(twice) - 5);
            pen.small(host, columns[1], at + 5, bad);
            pen.small(twice, columns[1] + pen.smallW(host) + 5, at + 5, bad);
        } else {
            pen.small(pen.cut(row.hostname(), hostRoom), columns[1], at + 5, ink);
        }
        pen.small(row.ipv4(), columns[2], at + 5, ink);
        pen.small(pen.cut(PagePen.say(row.fixed() ? NetManagerTexts.FIXED : NetManagerTexts.GIVEN),
                (names ? columns[4] : x + w - 6) - columns[3]), columns[3], at + 5, dim);
        if (names) {
            pen.small(pen.cut(leadingTo(data, row), x + w - 10 - columns[4]), columns[4], at + 5, dim);
        }
        pen.fill(x + 10, at + ROW_H - 1, w - 20, 1, pen.line());
        pen.spot("address." + index, x + 2, at - 1, w - 7, ROW_H, () -> this.view.pickRow(index));
    }

    /* The computer picked with what can be done to it, or why the last thing done was refused. */
    private void foot(final PagePen pen, final int x, final int y, final int w) {
        pen.fill(x, y, w, FOOT_H, pen.soft());
        pen.fill(x, y, w, 1, pen.line());
        if (this.view.editing()) {
            return;
        }
        final NetworkAddressingPayload.Row row = this.view.pickedRow();
        final String[] labels = {PagePen.say(NetManagerTexts.ADD_A_NAME), PagePen.say(NetManagerTexts.RENAME),
            PagePen.say(NetworkAddressingTexts.RELEASE), PagePen.say(NetworkAddressingTexts.FIX)};
        final String[] ids = {"address.add_name", "address.rename", "address.release", "address.fix"};
        final List<Runnable> does = List.of(this.view::nameIt, this.view::editName, this.view::release,
                this.view::editAddress);
        final boolean[] can = {row != null, row != null, row != null && row.fixed(), row != null};
        int right = x + w - 8;
        for (int i = 0; i < labels.length; i++) {
            final int wide = pen.smallW(labels[i]) + 12;
            right -= wide;
            if (can[i]) {
                pen.button(ids[i], right, y + 3, wide, labels[i], false, does.get(i));
            } else {
                pen.buttonOff(right, y + 3, wide, labels[i]);
            }
            right -= 4;
        }
        final String refused = GameText.resolve(this.view.notice());
        final int room = right - x - 12;
        if (!refused.isEmpty()) {
            pen.small(pen.cut(refused, room), x + 10, y + 6, NetManagerPalette.get().bad());
        } else if (row != null) {
            pen.strong(pen.cut(row.hostname(), room * 85 / 100), x + 10, y + 6, pen.ink());
        }
    }

    /* The names of the network's own domains that lead to that computer, but for its own under each of them. */
    private static String leadingTo(final NetworkAddressingPayload data, final NetworkAddressingPayload.Row row) {
        final List<String> out = new ArrayList<>();
        for (final NetworkAddressingPayload.Domain domain : data.own()) {
            for (final NetworkAddressingPayload.Name name : domain.names()) {
                final String target = name.target();
                if (target.equals(row.ipv4()) || target.equals(row.ipv6()) || target.equals(row.hostname())
                        || target.startsWith(row.hostname() + ".")) {
                    out.add("@".equals(name.name()) ? domain.name() : name.name());
                }
            }
        }
        return String.join(", ", out);
    }

    private record Card(TextKey name, String value, String about) {
    }
}
