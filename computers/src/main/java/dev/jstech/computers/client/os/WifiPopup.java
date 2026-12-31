/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.gui.layout.WifiPopupLayout;
import dev.jstech.computers.gui.layout.WifiPopupLayout.Dialog;
import dev.jstech.computers.gui.layout.WifiPopupLayout.Geometry;
import dev.jstech.computers.gui.layout.WifiPopupLayout.Look;
import dev.jstech.computers.gui.layout.WifiPopupLayout.Part;
import dev.jstech.computers.gui.layout.WifiPopupLayout.Rect;
import dev.jstech.computers.gui.layout.WifiPopupLayout.Row;
import dev.jstech.computers.operation.payload.network.ComputerWifiPayload;
import dev.jstech.computers.os.PanelStyle;
import dev.jstech.computers.wireless.NetworkWifi;
import dev.jstech.computers.wireless.WifiInReach;
import dev.jstech.core.client.gui.component.TypedText;
import dev.jstech.core.client.gui.component.UiContext;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * A computer's Wi-Fi picker (computers/docs/design/wireless.md), in the form its system gave it: Frames' list over the
 * tray, GNOME's and KDE's applets and menus, Quince's AirPort, opened from the network icon (or Quince OS 9's Apple
 * menu). It lists the networks the computer's Wi-Fi card has in reach, opens the one picked, asks its password where
 * that system asked it (in the network's row or in a dialog of its own), joins it, and switches the radio. The
 * computer joins only a network picked here or by a command, and from then on by itself whenever it is in reach.
 */
final class WifiPopup {

    private final DesktopState desktop;
    private boolean open;
    private Stage stage = Stage.LIST;
    private List<WifiInReach> networks = List.of();
    /* The network opened in the list, or asked a password for, by its id; empty for none. */
    private String picked = "";
    private final TypedText password = new TypedText(NetworkWifi.MOST_PASSWORD);
    private final TypedText confirm = new TypedText(NetworkWifi.MOST_PASSWORD);
    /* Whether XP's second key field has the typing rather than the first. */
    private boolean onConfirm;
    private boolean visible;
    private boolean remember = true;
    /* Quince OS 9's Choose network pop-up, dropped. */
    private boolean choosing;
    private final TypedText search = new TypedText(NetworkWifi.MOST_PASSWORD);
    private boolean searching;
    /* A join was sent, its answer not back yet. */
    private boolean waiting;
    /* The picker shows an example for a manual's picture: it asks the machine nothing, and drops from its icon. */
    private boolean example;
    private boolean wrong;
    private boolean keysDiffer;
    private long askedAt;
    /* Where it opened from, for a menu that drops from its icon. */
    private int anchorX;
    private int originX;
    private int originY;
    private int dialogX;
    private int dialogY;
    @Nullable
    private Geometry geometry;
    @Nullable
    private Dialog dialog;

    /* How often an open picker asks again what is in reach. */
    private static final long ASK_EVERY_MILLIS = 2000L;
    private static final int MARGIN = 4;

    WifiPopup(final DesktopState desktop) {
        this.desktop = desktop;
    }

    /** The form this desktop's picker takes, or null on one whose system had no Wi-Fi of its own. */
    @Nullable
    Look look() {
        final OsSkin.Form form = desktop.prefs().skin().form();
        // KDE 2 and GNOME 1 had no Wi-Fi of their own; a card there is left unused, as on their real machines.
        if (form == OsSkin.Form.KDE2 || form == OsSkin.Form.GNOME1) {
            return null;
        }
        if (form == OsSkin.Form.CLEARLOOKS) {
            return Look.GNOME2;
        }
        if (form == OsSkin.Form.OXYGEN) {
            return Look.KDE4;
        }
        final PanelStyle style = desktop.panelStyle();
        return switch (style) {
            case FRAMES_XP -> Look.XP;
            case FRAMES_7 -> Look.SEVEN;
            case FRAMES_10 -> Look.TEN;
            case FRAMES_11 -> Look.ELEVEN;
            case KDE -> Look.PLASMA;
            case GNOME, DROIDIX, CHROMO -> Look.GNOME3;
            case CINNAMON -> Look.CINNAMON;
            case QUINCE_CLASSIC -> desktop.quinceShell().look() == QuinceLook.PLATINUM ? Look.AIRPORT_CLASSIC : null;
            case QUINCE_X -> desktop.quinceShell().look().quinceOs() ? Look.QUINCEOS : Look.MENU_EXTRA;
            // Frames 95, CDE and a player's desktop had none.
            case FRAMES_95, CDE, OPEN_LOOK, CTWM, PLAYER -> null;
        };
    }

    /** Whether the machine has a picker at all: a Wi-Fi card, and a system that had Wi-Fi of its own. */
    boolean offered() {
        return look() != null && desktop.hasWifiCard();
    }

    boolean isOpen() {
        return open;
    }

    /** The network icon was clicked: the picker comes up from {@code iconX}, or goes if it was up. */
    void toggle(final int iconX) {
        if (open) {
            close();
            return;
        }
        if (!offered()) {
            return;
        }
        desktop.closeMenus();
        desktop.volume().close();
        this.anchorX = iconX;
        this.open = true;
        this.stage = look() == Look.GNOME3 ? Stage.MENU : Stage.LIST;
        this.picked = "";
        this.choosing = false;
        this.searching = false;
        this.search.clear();
        clearTyping();
        requestState();
    }

    /**
     * Opens the picker on {@code networks} as a manual pictures it: at {@code stage}, with the network {@code picked}
     * opened in it and {@code typed} in its password. It asks the machine nothing, and a menu drops from its icon
     * wherever the desktop draws it.
     */
    void showExample(final List<WifiInReach> networks, final String picked, final Stage stage, final String typed) {
        this.open = true;
        this.example = true;
        this.networks = List.copyOf(networks);
        this.picked = picked;
        clearTyping();
        this.password.set(typed);
        // Only GNOME 3 opens on a system menu first.
        this.stage = stage == Stage.MENU && look() != Look.GNOME3 ? Stage.LIST : stage;
    }

    void close() {
        open = false;
        stage = Stage.LIST;
        waiting = false;
        clearTyping();
    }

    /** Asks the machine what its Wi-Fi card has in reach. */
    void requestState() {
        askedAt = System.currentTimeMillis();
        PacketDistributor.sendToServer(new ComputerWifiPayload.Request(desktop.host()));
    }

    /** Takes what the machine has in reach, and how the last join went. */
    void accept(final ComputerWifiPayload payload) {
        this.networks = List.copyOf(payload.networks());
        if (!waiting) {
            return;
        }
        waiting = false;
        if (!payload.refused().isEmpty() && payload.refused().equals(picked)) {
            wrong = true;
            password.clear();
            confirm.clear();
            onConfirm = false;
            stage = Stage.KEY;
            return;
        }
        clearTyping();
        stage = Stage.LIST;
        final Look look = look();
        if (look != null && look.menu()) {
            close();
        }
    }

    /** The networks the list shows: the strongest first, Plasma's narrowed to its search. */
    List<WifiInReach> shown() {
        final String find = search.text().toLowerCase(Locale.ROOT);
        final List<WifiInReach> out = new ArrayList<>();
        for (final WifiInReach network : networks) {
            if (find.isEmpty() || network.name().toLowerCase(Locale.ROOT).contains(find)) {
                out.add(network);
            }
            if (out.size() == WifiPopupLayout.MOST_SHOWN) {
                break;
            }
        }
        return out;
    }

    /**
     * Draws the picker over everything but the cursor: the list at the icon it came from (or in the middle of the
     * screen, for the forms that open a window), and over it the dialog a password is asked in.
     */
    void render(final GuiGraphics g, final UiContext ctx, final int sw, final int sh, final int tbY,
                final boolean topBar) {
        final Look look = look();
        if (!open || look == null) {
            return;
        }
        if (example) {
            anchorX = iconX(look, sw);
        } else if (!waiting && System.currentTimeMillis() - askedAt > ASK_EVERY_MILLIS) {
            requestState();
        }
        final Font font = ctx.font();
        final WifiView view = view(look);
        final boolean keyInline = stage == Stage.KEY && look.inlineKey();
        final Geometry geo = stage == Stage.MENU ? WifiPopupLayout.systemMenu()
                : WifiPopupLayout.list(look, view.networks().size(), view.opened(), keyInline);
        geometry = geo;
        place(look, geo, sw, sh, tbY, topBar);
        if (look == Look.GNOME3 && stage != Stage.MENU) {
            WifiLinuxArt.dim(g, sw, sh);
        }
        final int mx = ctx.mouseX();
        final int my = ctx.mouseY();
        // A menu, Cinnamon's applet and GNOME 3's list go when their password dialog comes, as theirs did.
        final boolean listGoes = stage == Stage.KEY && (look.menu() || look == Look.CINNAMON || look == Look.GNOME3);
        if (!listGoes) {
            g.pose().pushPose();
            g.pose().translate(originX, originY, 0);
            paintList(g, font, view, geo, mx - originX, my - originY);
            g.pose().popPose();
        }
        if (stage == Stage.KEY && !look.inlineKey()) {
            final Dialog d = WifiPopupLayout.dialog(look);
            dialog = d;
            dialogX = (sw - d.width()) / 2;
            dialogY = Math.max(2, (sh - d.height()) / 2);
            g.pose().pushPose();
            g.pose().translate(dialogX, dialogY, 0);
            paintDialog(g, font, view, d, mx - dialogX, my - dialogY);
            g.pose().popPose();
        } else {
            dialog = null;
        }
    }

    /**
     * A click while the picker is up. Like a menu, it goes no further: on the picker it works what it lands on; off it,
     * a list is put away, while a dialog asking a password keeps the screen until it is answered.
     */
    void mouseClicked(final double mx, final double my, final int button) {
        final Look look = look();
        if (look == null || button != 0) {
            return;
        }
        if (stage == Stage.KEY && dialog != null) {
            clickDialog(look, dialog, mx - dialogX, my - dialogY);
            return;
        }
        final Geometry geo = geometry;
        final double x = mx - originX;
        final double y = my - originY;
        if (geo == null) {
            return;
        }
        if (look == Look.AIRPORT_CLASSIC && choosing) {
            choosing = false;
            final List<Rect> rows = WifiPopupLayout.chooserRows(geo, shown().size());
            for (int i = 0; i < rows.size(); i++) {
                if (rows.get(i).contains(x, y)) {
                    choose(shown().get(i));
                    return;
                }
            }
            return;
        }
        if (x < 0 || y < 0 || x >= geo.width() || y >= geo.height()) {
            if (look != Look.GNOME3 || stage == Stage.MENU) {
                close();
            }
            return;
        }
        if (stage == Stage.MENU) {
            clickMenu(geo, x, y);
            return;
        }
        clickList(look, geo, x, y);
    }

    /** A key while the picker is up; returns whether it took it. */
    boolean keyPressed(final int key, final int modifiers) {
        final Look look = look();
        if (look == null) {
            return false;
        }
        switch (key) {
            case GLFW.GLFW_KEY_ESCAPE -> {
                if (stage == Stage.KEY) {
                    cancelKey(look);
                } else {
                    close();
                }
                return true;
            }
            case GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER -> {
                if (stage == Stage.KEY) {
                    submit(look);
                } else if (!picked.isEmpty()) {
                    pickedNetwork().ifPresent(this::choose);
                }
                return true;
            }
            case GLFW.GLFW_KEY_TAB -> {
                if (stage == Stage.KEY && look == Look.XP) {
                    onConfirm = !onConfirm;
                }
                return true;
            }
            default -> {
                final TypedText into = typingInto();
                if (into != null) {
                    // A password that is not shown never goes to the clipboard.
                    if (into == search || visible) {
                        into.press(key, modifiers);
                    } else {
                        into.pressHidden(key, modifiers);
                    }
                }
                return key == GLFW.GLFW_KEY_BACKSPACE || into != null;
            }
        }
    }

    /** A character typed while the picker is up; returns whether it took it. */
    boolean typed(final char c) {
        final TypedText into = typingInto();
        if (into == null) {
            return false;
        }
        if (into.type(c)) {
            wrong = false;
            keysDiffer = false;
        }
        return true;
    }

    /**
     * The desktop-local centre of a part of the open picker, for the client tests: {@code row} or {@code connect} of
     * network {@code index}, a list's {@code radio} or {@code settings}, a password's {@code field} and {@code ok};
     * null when the picker has no such part up.
     */
    @Nullable
    int[] pointOf(final String part, final int index) {
        final Geometry geo = geometry;
        if (!open || geo == null) {
            return null;
        }
        if (dialog != null && stage == Stage.KEY) {
            final Rect r = switch (part) {
                case "field" -> dialog.field();
                case "ok" -> dialog.ok();
                default -> Rect.NONE;
            };
            return centre(r, dialogX, dialogY);
        }
        if ("row".equals(part) || "connect".equals(part) || "field".equals(part) || "ok".equals(part)) {
            if (look() == Look.AIRPORT_CLASSIC && "row".equals(part)) {
                final List<Rect> rows = WifiPopupLayout.chooserRows(geo, shown().size());
                return choosing && index < rows.size() ? centre(rows.get(index), originX, originY)
                        : centre(geo.part(Part.CHOOSER), originX, originY);
            }
            if (index >= geo.rows().size()) {
                return null;
            }
            final Row row = geo.rows().get(index);
            final Rect r = switch (part) {
                case "connect" -> row.connect().present() ? row.connect() : geo.part(Part.CONNECT);
                case "field" -> row.field();
                case "ok" -> row.next().present() ? row.next() : row.connect();
                default -> row.bounds();
            };
            return centre(r, originX, originY);
        }
        final Rect r = switch (part) {
            case "radio" -> geo.part(Part.RADIO);
            case "settings" -> geo.part(Part.SETTINGS);
            case "select" -> geo.part(Part.SELECT);
            default -> Rect.NONE;
        };
        return centre(r, originX, originY);
    }

    /** Where the picker stands now, its stage, for the client tests. */
    Stage stage() {
        return stage;
    }

    /** Whether the machine refused the password last given, which the picker is asking again. */
    boolean refused() {
        return wrong;
    }

    private void clickMenu(final Geometry geo, final double x, final double y) {
        if (geo.part(Part.SELECT).contains(x, y)) {
            stage = Stage.LIST;
            picked = "";
        } else if (geo.part(Part.RADIO).contains(x, y)) {
            setRadio(!desktop.wifiRadio());
        } else if (geo.part(Part.SETTINGS).contains(x, y)) {
            openSettings();
        }
    }

    private void clickList(final Look look, final Geometry geo, final double x, final double y) {
        final List<WifiInReach> list = shown();
        for (int i = 0; i < geo.rows().size() && i < list.size(); i++) {
            final Row row = geo.rows().get(i);
            if (!row.bounds().contains(x, y)) {
                continue;
            }
            final WifiInReach network = list.get(i);
            // While the row asks its network's password, its Connect sends it, as Plasma's does.
            if (row.connect().contains(x, y) && stage == Stage.KEY && network.network().equals(picked)) {
                submit(look);
            } else if (row.connect().contains(x, y)) {
                choose(network);
            } else if (row.auto().contains(x, y)) {
                remember = !remember;
            } else if (row.next().contains(x, y)) {
                submit(look);
            } else if (row.cancel().contains(x, y)) {
                cancelKey(look);
            } else if (row.eye().contains(x, y)) {
                visible = !visible;
            } else if (!row.field().contains(x, y)) {
                rowClicked(look, network);
            }
            return;
        }
        for (final Part part : Part.values()) {
            if (geo.part(part).contains(x, y)) {
                partClicked(part);
                return;
            }
        }
    }

    /* A network's row clicked: a menu joins it at once; a list opens it, as each system's did. */
    private void rowClicked(final Look look, final WifiInReach network) {
        if (look.menu() || look == Look.CINNAMON) {
            choose(network);
            return;
        }
        if (!network.network().equals(picked)) {
            clearTyping();
            stage = Stage.LIST;
        }
        picked = network.network();
    }

    private void partClicked(final Part part) {
        switch (part) {
            case RADIO, TILE_WIFI -> setRadio(!desktop.wifiRadio());
            // Airplane mode switches every radio off, the Wi-Fi first among them.
            case TILE_AIRPLANE -> setRadio(!desktop.wifiRadio());
            case SETTINGS, SETTINGS_ALSO -> openSettings();
            case REFRESH -> requestState();
            case CONNECT -> pickedNetwork().ifPresent(this::choose);
            case CLOSE -> close();
            case SEARCH -> searching = true;
            case CHOOSER -> choosing = !choosing;
            // A hidden network, a network of its own, a VPN, a hotspot: a computer's card here only joins.
            case SET_UP, HIDDEN, CREATE, VPN, TILE_HOTSPOT, WIFI_ROW, SELECT -> {
            }
        }
    }

    /* Joins {@code network}: at once when it is open or known, after its password otherwise. */
    private void choose(final WifiInReach network) {
        picked = network.network();
        if (network.connected()) {
            if (look() != null && look().menu()) {
                close();
            }
            return;
        }
        if (!network.secured() || network.known()) {
            join(network.network(), "");
            return;
        }
        clearTyping();
        stage = Stage.KEY;
    }

    private void submit(final Look look) {
        if (picked.isEmpty()) {
            return;
        }
        if (look == Look.XP && !password.text().equals(confirm.text())) {
            keysDiffer = true;
            confirm.clear();
            onConfirm = true;
            return;
        }
        join(picked, password.text());
    }

    private void join(final String network, final String key) {
        waiting = true;
        wrong = false;
        PacketDistributor.sendToServer(new ComputerWifiPayload.Join(desktop.host(), network, key, remember));
    }

    private void cancelKey(final Look look) {
        clearTyping();
        if (look.menu()) {
            close();
        } else {
            stage = Stage.LIST;
        }
    }

    private void clickDialog(final Look look, final Dialog d, final double x, final double y) {
        if (d.field().contains(x, y)) {
            onConfirm = false;
        } else if (d.confirm().contains(x, y)) {
            onConfirm = true;
        } else if (d.show().contains(x, y)) {
            visible = !visible;
        } else if (d.remember().contains(x, y)) {
            remember = !remember;
        } else if (d.ok().contains(x, y)) {
            submit(look);
        } else if (d.cancel().contains(x, y)) {
            cancelKey(look);
        }
    }

    private void setRadio(final boolean on) {
        PacketDistributor.sendToServer(new ComputerWifiPayload.Radio(desktop.host(), on));
    }

    private void openSettings() {
        close();
        desktop.opener().openSettingsPage(SettingsApp.PAGE_NETWORK);
    }

    private void clearTyping() {
        password.clear();
        confirm.clear();
        onConfirm = false;
        wrong = false;
        keysDiffer = false;
        // A password is hidden until its box says otherwise: Frames 7's "Hide characters" starts ticked.
        visible = false;
        remember = true;
    }

    @Nullable
    private TypedText typingInto() {
        if (stage == Stage.KEY) {
            return onConfirm ? confirm : password;
        }
        return searching ? search : null;
    }

    private Optional<WifiInReach> pickedNetwork() {
        return networks.stream().filter(n -> n.network().equals(picked)).findFirst();
    }

    /* Where the icon a menu drops from stands on a desktop {@code sw} wide, as a click on it finds it. */
    private int iconX(final Look look, final int sw) {
        return switch (look) {
            case GNOME2 -> desktop.javaDesktop() ? desktop.tray().networkX(sw, false)
                    : desktop.transitionPanels().gnome2NetworkX(sw);
            case MENU_EXTRA, QUINCEOS -> QuinceBars.fanX(desktop.textFont(), 0, sw, QuinceBars.clock());
            default -> 0;
        };
    }

    /* Puts the list where its system put it: at the icon it came from, or in the middle of the screen. */
    private void place(final Look look, final Geometry geo, final int sw, final int sh, final int tbY,
                       final boolean topBar) {
        if (look.centred() && stage != Stage.MENU) {
            originX = (sw - geo.width()) / 2;
            originY = Math.max(2, (sh - geo.height()) / 2);
            return;
        }
        final int under = desktop.quince() ? QuinceBars.BAR_H : DesktopScreen.TASKBAR_H + 1;
        if (look == Look.GNOME2 || look.menu()) {
            originX = Math.max(2, Math.min(anchorX - 6, sw - geo.width() - 2));
            // The Java Desktop's one panel is along the foot, so its menu opens upwards.
            originY = desktop.javaDesktop() ? Math.max(2, tbY - 1 - geo.height()) : under;
            return;
        }
        originX = Math.max(2, sw - MARGIN - geo.width());
        originY = topBar ? under + 2 : Math.max(2, tbY - MARGIN - geo.height());
    }

    private WifiView view(final Look look) {
        final List<WifiInReach> list = shown();
        int opened = -1;
        WifiInReach asked = null;
        WifiInReach on = null;
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).network().equals(picked)) {
                opened = i;
            }
        }
        for (final WifiInReach network : networks) {
            if (network.network().equals(picked)) {
                asked = network;
            }
            if (network.connected()) {
                on = network;
            }
        }
        return new WifiView(look, stage, list, opened, password, confirm, onConfirm, visible, remember,
                desktop.wifiRadio(), wrong, keysDiffer, choosing, search, searching, asked, on,
                desktop.prefs().skin(), desktop.quince() ? desktop.quinceShell().look() : QuinceLook.PULP);
    }

    private void paintList(final GuiGraphics g, final Font font, final WifiView v, final Geometry geo, final int mx,
                           final int my) {
        switch (v.look()) {
            case XP, SEVEN, TEN, ELEVEN -> WifiFramesArt.list(g, font, v, geo, mx, my);
            case AIRPORT_CLASSIC, MENU_EXTRA, QUINCEOS -> WifiQuinceArt.list(g, font, v, geo, mx, my);
            default -> WifiLinuxArt.list(g, font, v, geo, mx, my);
        }
    }

    private void paintDialog(final GuiGraphics g, final Font font, final WifiView v, final Dialog d, final int mx,
                             final int my) {
        switch (v.look()) {
            case XP, SEVEN -> WifiFramesArt.dialog(g, font, v, d, mx, my);
            case AIRPORT_CLASSIC, MENU_EXTRA, QUINCEOS -> WifiQuinceArt.dialog(g, font, v, d, mx, my);
            default -> WifiLinuxArt.dialog(g, font, v, d, mx, my);
        }
    }

    @Nullable
    private static int[] centre(final Rect r, final int ox, final int oy) {
        return r.present() ? new int[] {ox + r.x() + r.w() / 2, oy + r.y() + r.h() / 2} : null;
    }

    /** Where a picker stands: GNOME 3's system menu, the list of networks, or a password being asked. */
    enum Stage {
        MENU,
        LIST,
        KEY
    }
}
