/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.network.NetworkWirelessPayload;
import dev.jstech.computers.operation.payload.network.NetworkWirelessPayload.Device;
import dev.jstech.computers.operation.payload.network.NetworkWirelessPayload.Point;
import dev.jstech.computers.operation.payload.NetworkNodeInfo;
import dev.jstech.computers.wireless.NetworkWifi;
import dev.jstech.core.client.gui.component.Panel;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.client.gui.component.UiComponent;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.EraCodecs;
import java.util.List;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * The network's Wi-Fi: each Access Point with how many are on it, the name and the password every one of them carries,
 * who is on it now with their signal and battery, and how far it reaches seen from above. What is typed stays until it
 * is saved, whatever the server says meanwhile.
 */
final class NetWirelessPage implements INetPage {

    private final IHostAddress host;
    private final Panel fields = new Panel();
    private final TextField name;
    private final TextField password;
    private final Every refresh = new Every(REFRESH_MS);
    @Nullable
    private NetworkWirelessPayload data;
    private boolean showing;
    private boolean asks;
    /* Whether the player changed the Wi-Fi since it was last saved; until then the server's values are not taken. */
    private boolean changed;
    /* The Access Point picked, by its name; empty for the first. */
    private String picked = "";
    private int scroll;
    private int over;
    private int[] savePoint = {0, 0};

    private static final long REFRESH_MS = 2_000L;
    private static final int CARD_H = 60;
    private static final int GAP = 6;
    private static final int SETTINGS_H = 126;
    private static final int DEVICE_H = 30;
    private static final int LEAST_REACH_H = 70;
    private static final int CELL = 4;
    private static final int NOTCH = 18;
    /* The shares of a reach at which a bar of the signal is lost. */
    private static final int BARS = 4;
    private static final int LOW_BATTERY = 20;
    /* As many on one Access Point fill its bar: nothing slows down there, it only shows which carries the most. */
    private static final int CROWD = 10;

    NetWirelessPage(final IHostAddress host) {
        this.host = host;
        this.name = this.fields.add(new TextField(NetworkWifi.MOST_NAME).setOnEdit(() -> this.changed = true));
        this.password = this.fields.add(new TextField(NetworkWifi.MOST_PASSWORD).setMasked(() -> !this.showing)
                .setOnEdit(() -> this.changed = true));
    }

    /** Its two fields, which the window adds to its own components. */
    UiComponent component() {
        return this.fields;
    }

    /** Takes what the server says of the Wi-Fi, if it is about this window's Mainframe. */
    void accept(final NetworkWirelessPayload payload) {
        if (!payload.hostPos().equals(this.host)) {
            return;
        }
        this.data = payload;
        if (!this.changed) {
            this.name.sync(payload.name());
            this.password.sync(payload.password());
            this.asks = payload.asks();
        }
    }

    void request() {
        PacketDistributor.sendToServer(new NetworkWirelessPayload.Request(this.host));
    }

    boolean hasState() {
        return this.data != null;
    }

    /** The middle of the name's field, of the password's, or of Save, by {@code what}; for tests. */
    int[] point(final String what) {
        return switch (what) {
            case "password" -> this.password.center();
            case "apply" -> this.savePoint;
            default -> this.name.center();
        };
    }

    /** Hides its fields while another page shows, which a field left in sight would take the keyboard for. */
    void shown(final boolean shown) {
        this.fields.setVisible(shown && this.data != null);
    }

    /** Its two fields are among the window's own components, the password only while its letters show. */
    @Override
    public void shares(final SharedFields fields, final String page) {
        fields.text(page + "point", () -> this.picked, told -> this.picked = told)
                .on(page + "asks", () -> this.asks, told -> this.asks = told)
                .on(page + "changed", () -> this.changed, told -> this.changed = told)
                .number(page + "scroll", () -> this.scroll, told -> this.scroll = Math.max(0, told));
    }

    @Override
    public boolean scrolled(final int notches) {
        this.scroll = Math.max(0, Math.min(this.over, this.scroll - notches * NOTCH));
        return this.over > 0;
    }

    @Override
    public void render(final PagePen pen, final int x, final int y, final int w, final int h) {
        if (!OffscreenDesktop.drawingFace() && this.refresh.due()) {
            this.request();
        }
        if (this.data == null) {
            pen.small(PagePen.say(NetworkManagerTexts.LOADING), x + 8, y + 8, pen.dim());
            return;
        }
        final List<Point> points = this.data.points();
        final int left = Math.min(176, (w - 24) * 45 / 100);
        final int cards = points.size() * (CARD_H + GAP);
        final int whole = 8 + Math.max(CARD_H, cards) + SETTINGS_H + 8;
        this.over = Math.max(0, whole - h);
        this.scroll = Math.min(this.scroll, this.over);
        int at = y + 8 - this.scroll;
        if (points.isEmpty()) {
            pen.wrap(PagePen.say(NetworkWirelessTexts.NO_POINTS), x + 8, at, left, pen.dim());
            at += CARD_H;
        }
        for (final Point point : points) {
            this.point(pen, x + 8, at, left, point, points.size() > 1 && point == this.pickedPoint());
            at += CARD_H + GAP;
        }
        this.settings(pen, x + 8, at, left);
        final int rx = x + 16 + left;
        this.devices(pen, rx, y, w - 24 - left, h);
        pen.scrolled(x + 2, y + 2, h - 4, this.scroll, whole, h, to -> this.scroll = to);
    }

    private void point(final PagePen pen, final int x, final int y, final int w, final Point point,
                       final boolean on) {
        final NetManagerPalette.Colours c = NetManagerPalette.get();
        pen.card(x, y, w, CARD_H);
        if (on) {
            pen.outline(x, y, w, CARD_H, pen.accent());
        }
        final Era era = EraCodecs.orNone(point.era());
        MachinePictures.large(pen.graphics(), x + 5, y + 6, NetworkNodeInfo.KIND_ACCESS_POINT,
                era == null ? "" : era.id(), pen.skin(), 1.5F);
        pen.strong(pen.cut(point.name(), w - 80), x + 34, y + 7, pen.ink());
        pen.small(PagePen.say(NetManagerTexts.AT_PLACE.with(point.pos().getX(), point.pos().getY(),
                point.pos().getZ())), x + 34, y + 17, pen.dim());
        pen.smallTo(PagePen.say(point.on() ? NetManagerTexts.UP : NetManagerTexts.DOWN), x + w - 6, y + 7,
                point.on() ? c.good() : c.bad());
        final String who = PagePen.say(NetManagerTexts.DEVICES_AND_REACH.of(point.devices(), point.devices(),
                point.reach()));
        pen.smallTo(who, x + w - 6, y + 34, pen.dim());
        pen.small(pen.cut(this.data == null ? "" : this.data.name(), w - 16 - pen.smallW(who)), x + 5, y + 34,
                pen.ink());
        pen.bar(x + 5, y + 46, w - 11, 6, Math.min(100, point.devices() * 100 / CROWD), c.air());
        pen.spot("point." + point.name(), x, y, w, CARD_H, () -> this.picked = point.name());
    }

    /* The Wi-Fi every Access Point carries: its name, its password, whether that is asked for, and Save. */
    private void settings(final PagePen pen, final int x, final int y, final int w) {
        pen.card(x, y, w, SETTINGS_H);
        pen.strong(PagePen.say(NetworkWirelessTexts.WIFI_HEADING), x + 6, y + 5, pen.ink());
        this.fields.setBounds(x, y, w, SETTINGS_H);
        pen.small(PagePen.say(NetworkWirelessTexts.NAME), x + 6, y + 17, pen.dim());
        this.name.setBounds(x + 6, y + 26, w - 12, PagePen.BUTTON_H);
        pen.small(PagePen.say(NetworkWirelessTexts.PASSWORD), x + 6, y + 43, pen.dim());
        final String show = PagePen.say(NetworkWirelessTexts.SHOW);
        pen.smallTo(show, x + w - 6, y + 43, this.showing ? pen.accent() : pen.dim());
        pen.spot("show_password", x + w - 8 - pen.smallW(show), y + 41, pen.smallW(show) + 4, 11,
                () -> this.showing = !this.showing);
        this.password.setBounds(x + 6, y + 52, w - 12, PagePen.BUTTON_H);
        final int toggleY = y + 72;
        pen.fill(x + 6, toggleY, 18, 9, this.asks ? pen.accent() : pen.line());
        pen.fill(x + (this.asks ? 16 : 7), toggleY + 1, 7, 7, pen.page());
        pen.small(pen.cut(PagePen.say(NetworkWirelessTexts.ASK), w - 36), x + 29, toggleY + 1, pen.ink());
        pen.spot("asks", x + 4, toggleY - 2, w - 8, 13, () -> {
            this.asks = !this.asks;
            this.changed = true;
        });
        final boolean needs = this.asks && this.password.edit().isEmpty();
        pen.wrap(PagePen.say(needs ? NetworkWirelessTexts.NEEDS_PASSWORD : NetworkWirelessTexts.OPEN_NOTE), x + 6,
                y + 85, w - 12, pen.dim());
        final String save = PagePen.say(NetManagerTexts.SAVE);
        final int saveW = Math.max(40, pen.smallW(save) + 12);
        final int saveY = y + SETTINGS_H - PagePen.BUTTON_H - 5;
        this.savePoint = new int[] {x + 6 + saveW / 2, saveY + PagePen.BUTTON_H / 2};
        if (this.changed && !needs) {
            pen.button("save_wifi", x + 6, saveY, saveW, save, true, this::save);
            pen.button("undo_wifi", x + 10 + saveW, saveY, 0, PagePen.say(NetManagerTexts.PUT_BACK), false,
                    this::putBack);
        } else {
            pen.buttonOff(x + 6, saveY, saveW, save);
        }
    }

    /* Who is on it now, each with the Access Point it is on and how far off, its signal, its speed and battery. */
    private void devices(final PagePen pen, final int x, final int y, final int w, final int h) {
        final NetManagerPalette.Colours c = NetManagerPalette.get();
        pen.strong(PagePen.say(NetManagerTexts.ON_IT_NOW), x, y + 10, pen.ink());
        pen.fill(x, y + 21, w, 1, pen.line());
        final List<Device> devices = this.data == null ? List.of() : this.data.devices();
        final int room = Math.max(DEVICE_H, h - 30 - LEAST_REACH_H - 20);
        final int shown = Math.min(devices.size(), room / DEVICE_H);
        if (devices.isEmpty()) {
            pen.small(PagePen.say(NetManagerTexts.NOBODY_ON_IT), x, y + 28, pen.dim());
        }
        for (int i = 0; i < shown; i++) {
            final Device device = devices.get(i);
            final int at = y + 26 + i * DEVICE_H;
            MachinePictures.draw(pen.graphics(), x + 2, at + 2, device.kind(), device.era(), pen.skin());
            pen.small(pen.cut(device.name(), w - 110), x + 23, at + 1, pen.ink());
            pen.small(pen.cut(PagePen.say(NetManagerTexts.POINT_AND_BLOCKS.with(device.point(), device.blocks())),
                    w - 110), x + 23, at + 10, pen.dim());
            final int bars = this.bars(device);
            for (int b = 0; b < BARS; b++) {
                pen.fill(x + w - 82 + b * 4, at + 12 - (b + 1) * 2, 3, (b + 1) * 2, b < bars ? pen.accent()
                        : pen.line());
            }
            pen.smallTo(PagePen.say(NetManagerTexts.PER_TICK.with(device.speed())), x + w - 26, at + 5, pen.dim());
            if (device.battery() >= 0) {
                pen.outline(x + w - 22, at + 5, 17, 8, pen.dim());
                pen.fill(x + w - 5, at + 7, 1, 4, pen.dim());
                pen.fill(x + w - 20, at + 7, Math.max(1, 13 * device.battery() / 100), 4,
                        device.battery() > LOW_BATTERY ? c.good() : c.bad());
            }
            pen.fill(x, at + 25, w, 1, pen.line());
        }
        final int at = y + 30 + Math.max(1, shown) * DEVICE_H;
        if (at + 40 < y + h) {
            pen.strong(PagePen.say(NetManagerTexts.WHERE_IT_REACHES), x, at, pen.ink());
            this.reach(pen, x, at + 12, w, y + h - 8 - at - 12);
        }
    }

    /* The land round the Access Points from above, darker the stronger the Wi-Fi is there. */
    private void reach(final PagePen pen, final int x, final int y, final int w, final int h) {
        final List<Point> points = this.data == null ? List.of() : this.data.points();
        if (points.isEmpty()) {
            return;
        }
        int west = Integer.MAX_VALUE;
        int east = Integer.MIN_VALUE;
        int north = Integer.MAX_VALUE;
        int south = Integer.MIN_VALUE;
        for (final Point point : points) {
            west = Math.min(west, point.pos().getX() - point.reach());
            east = Math.max(east, point.pos().getX() + point.reach());
            north = Math.min(north, point.pos().getZ() - point.reach());
            south = Math.max(south, point.pos().getZ() + point.reach());
        }
        final int columns = w / CELL;
        final int rows = h / CELL;
        final double each = Math.max((east - west + 1.0) / columns, (south - north + 1.0) / rows);
        final double midX = (west + east) / 2.0;
        final double midZ = (north + south) / 2.0;
        final int colour = NetManagerPalette.get().wireless();
        for (int a = 0; a < columns; a++) {
            for (int b = 0; b < rows; b++) {
                final double bx = midX + (a + 0.5 - columns / 2.0) * each;
                final double bz = midZ + (b + 0.5 - rows / 2.0) * each;
                double best = 0.0;
                for (final Point point : points) {
                    if (point.on()) {
                        best = Math.max(best, 1.0 - Math.hypot(bx - point.pos().getX(), bz - point.pos().getZ())
                                / point.reach());
                    }
                }
                pen.fill(x + a * CELL, y + b * CELL, CELL - 1, CELL - 1, best <= 0.0 ? pen.soft()
                        : PagePen.mix(pen.page(), colour, 0.2 + 0.8 * best));
            }
        }
        for (final Point point : points) {
            final int px = x + (int) ((point.pos().getX() - midX) / each * CELL + columns * CELL / 2.0);
            final int pz = y + (int) ((point.pos().getZ() - midZ) / each * CELL + rows * CELL / 2.0);
            final Era era = EraCodecs.orNone(point.era());
            pen.fill(px - 6, pz - 6, 12, 12, pen.page());
            pen.outline(px - 6, pz - 6, 12, 12, colour);
            MachinePictures.large(pen.graphics(), px - 5, pz - 5, NetworkNodeInfo.KIND_ACCESS_POINT,
                    era == null ? "" : era.id(), pen.skin(), 0.67F);
        }
    }

    /* How many of the four bars a device has: by how far out in its Access Point's reach it is. */
    private int bars(final Device device) {
        if (this.data != null) {
            for (final Point point : this.data.points()) {
                if (point.name().equals(device.point())) {
                    return Math.max(1, BARS - device.blocks() * BARS / Math.max(1, point.reach()));
                }
            }
        }
        return 1;
    }

    @Nullable
    private Point pickedPoint() {
        if (this.data == null || this.data.points().isEmpty()) {
            return null;
        }
        for (final Point point : this.data.points()) {
            if (point.name().equals(this.picked)) {
                return point;
            }
        }
        return this.data.points().getFirst();
    }

    private void save() {
        PacketDistributor.sendToServer(new NetworkWirelessPayload.Set(this.host, this.name.edit().strip(),
                this.password.edit(), this.asks));
        this.changed = false;
    }

    private void putBack() {
        this.changed = false;
        if (this.data != null) {
            this.accept(this.data);
        }
    }
}
