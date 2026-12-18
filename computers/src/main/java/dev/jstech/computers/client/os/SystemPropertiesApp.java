/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.RequestFirmwarePayload;
import dev.jstech.computers.operation.payload.RequestThisPcPayload;
import dev.jstech.computers.operation.payload.SetSettingPayload;
import dev.jstech.computers.operation.payload.ThisPcPayload;
import dev.jstech.computers.operation.payload.network.RemotePayload;
import dev.jstech.core.client.gui.component.Button;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Panel;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * The Frames' System Properties, where those systems kept the machine's facts: General with the system, who it is
 * registered to and the computer's parts, and the other tabs of the time, each doing what it did there with what this
 * machine has. Frames XP carries its seven tabs in two rows, Frames 95 its four in one, and the later Frames the four
 * their dialog kept: Computer Name, Hardware, Advanced and Remote, where remote connections are allowed
 * (computers/docs/design/programs.md).
 */
@TextHolder
public final class SystemPropertiesApp implements IDesktopApp {

    private final IHostAddress host;
    @Nullable
    private final IHostAddress monitorPos;
    private final Look look;
    private final Panel root = new Panel();
    private final Panel page = new Panel();
    private final List<TabSpan> tabSpans = new ArrayList<>();
    private final RemoteTabPage remote;
    private OsSkin skin = OsSkin.fallback();
    private ThisPcPayload.WireMachine machine = ThisPcPayload.WireMachine.EMPTY;
    private Tab tab;
    /* What the page was last built for, so it is built again only when the tab or the machine changed. */
    private String builtFor = "";
    private boolean closing;

    static final TextKey TITLE = TextKey.of("jsc.system_properties.title", "System Properties");
    static final TextKey SYSTEM = TextKey.of("jsc.system_properties.system", "System:");
    static final TextKey REGISTERED = TextKey.of("jsc.system_properties.registered", "Registered to:");
    static final TextKey COMPUTER = TextKey.of("jsc.system_properties.computer", "Computer:");
    static final TextKey BUILD = TextKey.of("jsc.system_properties.build", "Build:");
    static final TextKey BOARD = TextKey.of("jsc.system_properties.board", "Board: %s");
    static final TextKey POWER = TextKey.of("jsc.system_properties.power", "Power: %s");
    static final TextKey PERIPHERALS = TextKey.of("jsc.system_properties.peripherals", "Peripherals: %s");
    static final TextKey RAM = TextKey.of("jsc.system_properties.ram", "%s MB of RAM");
    static final TextKey NAME_LABEL = TextKey.of("jsc.system_properties.name_label", "Full computer name:");
    static final TextKey NAME_HINT = TextKey.of("jsc.system_properties.name_hint",
            "The name the network and the other machines know this computer by.");
    static final TextKey HARDWARE_HINT = TextKey.of("jsc.system_properties.hardware_hint",
            "The parts installed in this computer:");
    static final TextKey PROFILE = TextKey.of("jsc.system_properties.profile", "Original Configuration (Current)");
    static final TextKey PROFILE_HINT = TextKey.of("jsc.system_properties.profile_hint",
            "This computer starts with the parts it has; a change of part is a change of profile.");
    static final TextKey PERFORMANCE = TextKey.of("jsc.system_properties.performance",
            "Visual effects and the screen are set in Settings.");
    static final TextKey OPEN_DISPLAY = TextKey.of("jsc.system_properties.open_display", "Settings...");
    static final TextKey STARTUP = TextKey.of("jsc.system_properties.startup",
            "Startup and Recovery: restart into the firmware setup.");
    static final TextKey RESTART = TextKey.of("jsc.system_properties.restart", "Restart...");
    static final TextKey RESTORE = TextKey.of("jsc.system_properties.restore",
            "System images and backups are kept on the Backup Console's tapes.");
    static final TextKey OPEN_BACKUPS = TextKey.of("jsc.system_properties.open_backups", "Backup Console...");
    static final TextKey UPDATES = TextKey.of("jsc.system_properties.updates",
            "What the Mirror has newer for this computer is listed with its programs.");
    static final TextKey OPEN_UPDATES = TextKey.of("jsc.system_properties.open_updates", "Programs...");
    static final TextKey NONE = TextKey.of("jsc.system_properties.none", "none");
    static final TextKey TAB_RESTORE = TextKey.of("jsc.system_properties.tab.restore", "System Restore");
    static final TextKey TAB_UPDATES = TextKey.of("jsc.system_properties.tab.updates", "Automatic Updates");
    static final TextKey TAB_REMOTE = TextKey.of("jsc.system_properties.tab.remote", "Remote");
    static final TextKey TAB_GENERAL = TextKey.of("jsc.system_properties.tab.general", "General");
    static final TextKey TAB_NAME = TextKey.of("jsc.system_properties.tab.name", "Computer Name");
    static final TextKey TAB_HARDWARE = TextKey.of("jsc.system_properties.tab.hardware", "Hardware");
    static final TextKey TAB_ADVANCED = TextKey.of("jsc.system_properties.tab.advanced", "Advanced");
    static final TextKey TAB_DEVICES = TextKey.of("jsc.system_properties.tab.devices", "Device Manager");
    static final TextKey TAB_PROFILES = TextKey.of("jsc.system_properties.tab.profiles", "Hardware Profiles");
    static final TextKey TAB_PERFORMANCE = TextKey.of("jsc.system_properties.tab.performance", "Performance");

    /* Every window open, each told the machine's facts for its own computer. */
    private static final Set<SystemPropertiesApp> OPEN = Collections.newSetFromMap(new WeakHashMap<>());
    private static final int TAB_H = 12;
    private static final int PAD = 6;
    private static final int LINE = 10;
    private static final int NAME_MAX = 24;
    private static final int BUTTON_H = 12;
    /* The tab the next window opens on, when something asked for one; null for the system's own first. */
    @Nullable
    private static Tab next;

    /**
     * @param look which Frames' dialog the window is: Frames 95's four tabs, Frames XP's seven in two rows, or the
     *             later Frames' four
     */
    public SystemPropertiesApp(final IHostAddress host, @Nullable final IHostAddress monitorPos, final Look look) {
        this.host = host;
        this.monitorPos = monitorPos;
        this.look = look;
        this.remote = new RemoteTabPage(host, () -> closing = true);
        final Tab asked = next;
        next = null;
        this.tab = asked != null && (tabsOf(true).contains(asked) || tabsOf(false).contains(asked)) ? asked
                : look == Look.MODERN ? Tab.NAME : Tab.GENERAL;
        root.add(page);
        OPEN.add(this);
        PacketDistributor.sendToServer(new RequestThisPcPayload(host));
        remote.ask();
    }

    /** Which Frames' System Properties a window is. */
    public enum Look {
        /** Frames 95's: General, Device Manager, Hardware Profiles and Performance. */
        NINETY_FIVE,
        /** Frames XP's seven, in two rows. */
        XP,
        /** The later Frames': Computer Name, Hardware, Advanced and Remote. */
        MODERN
    }

    /** Opens System Properties on its Remote tab, as the Settings' Remote Desktop link does. */
    public static void openOnRemote() {
        next = Tab.REMOTE;
        DesktopScreen.requestOpen("jsc:system_properties");
    }

    /** How a computer lets others reach its screen, for the Remote tab of every window open on it. */
    public static void acceptRemote(final RemotePayload.Access payload) {
        for (final SystemPropertiesApp open : List.copyOf(OPEN)) {
            open.remote.accept(payload);
        }
    }

    /** The tab in front, for the client tests. */
    public String tabShown() {
        return tab.name();
    }

    /** Ticks Allow on the Remote tab and OKs, once the computer answered; whether it could, for the client tests. */
    public boolean allowRemoteAndConfirm() {
        if (!remote.answered()) {
            return false;
        }
        remote.allowAndConfirm();
        return true;
    }

    /** The tabs, by the row they sit on: Frames XP's back row first; Frames 95 has only the front one. */
    enum Tab {
        RESTORE(TAB_RESTORE, true),
        UPDATES(TAB_UPDATES, true),
        REMOTE(TAB_REMOTE, true),
        GENERAL(TAB_GENERAL, false),
        NAME(TAB_NAME, false),
        HARDWARE(TAB_HARDWARE, false),
        ADVANCED(TAB_ADVANCED, false),
        DEVICES(TAB_DEVICES, false),
        PROFILES(TAB_PROFILES, false),
        PERFORMANCE(TAB_PERFORMANCE, false);

        private final TextKey label;
        private final boolean back;

        Tab(final TextKey label, final boolean back) {
            this.label = label;
            this.back = back;
        }
    }

    /* Where a tab was drawn, for a click. */
    private record TabSpan(Tab tab, int x, int y, int w) {
    }

    /** Hands the machine's facts to every window open on that computer. */
    public static void accept(final ThisPcPayload payload) {
        for (final SystemPropertiesApp open : List.copyOf(OPEN)) {
            if (open.host.equals(payload.host())) {
                open.machine = payload.machine();
            }
        }
    }

    @Override
    public String title() {
        return GameText.resolve(TITLE);
    }

    @Override
    public int defaultWidth() {
        return 250;
    }

    @Override
    public int defaultHeight() {
        return 236;
    }

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
    }

    @Override
    public void onClosed() {
        OPEN.remove(this);
    }

    @Override
    public void onRestored() {
        OPEN.add(this);
        PacketDistributor.sendToServer(new RequestThisPcPayload(host));
        remote.ask();
    }

    /** The Remote tab's OK and Cancel close the window, as the dialog's do. */
    @Override
    public boolean wantsToClose() {
        return closing;
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mouseX, final int mouseY, final float partialTick) {
        g.fill(x, y, x + width, y + height, skin.windowBg());
        tabSpans.clear();
        int ty = y + PAD;
        if (look == Look.XP) {
            drawTabRow(g, font, x + PAD + 6, ty, true);
            ty += TAB_H;
        }
        drawTabRow(g, font, x + PAD, ty, false);
        ty += TAB_H;
        final int px = x + PAD;
        final int pw = width - PAD * 2;
        final int ph = y + height - PAD - ty;
        g.fill(px, ty, px + pw, ty + ph, skin.panelBg());
        Draw.outline(g, px, ty, pw, ph, skin.edge());
        page.setBounds(px, ty, pw, ph);
        final String key = tab + "|" + machine.hashCode() + "|" + px + "," + ty + "," + pw + "," + ph;
        if (!key.equals(builtFor)) {
            builtFor = key;
            build(font, px + PAD, ty + PAD, pw - PAD * 2, ph - PAD * 2);
        }
        drawFacts(g, font, px + PAD, ty + PAD, pw - PAD * 2);
        root.render(g, new UiContext(skin, font, mouseX, mouseY, partialTick));
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        for (final TabSpan span : tabSpans) {
            if (mouseX >= span.x() && mouseX < span.x() + span.w() && mouseY >= span.y()
                    && mouseY < span.y() + TAB_H) {
                tab = span.tab();
                return;
            }
        }
        if (!root.mouseClicked(mouseX, mouseY, button) && tab == Tab.REMOTE) {
            remote.click(mouseX, mouseY);
        }
    }

    @Override
    public boolean charTyped(final char c) {
        return root.charTyped(c);
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        return root.keyPressed(key, scanCode, modifiers);
    }

    @Override
    public boolean takesTyping() {
        return IDesktopApp.typingIn(root);
    }

    /* One row of tabs: the open one joined to the page, the rest a step behind it. */
    private void drawTabRow(final GuiGraphics g, final Font font, final int x, final int y, final boolean back) {
        int tx = x;
        for (final Tab t : tabsOf(back)) {
            final String label = GameText.resolve(t.label);
            final int w = font.width(label) + 10;
            final boolean open = t == tab;
            g.fill(tx, y + (open ? 0 : 1), tx + w, y + TAB_H, open ? skin.panelBg() : skin.windowBg());
            Draw.outline(g, tx, y + (open ? 0 : 1), w, TAB_H - (open ? 0 : 1), skin.edge());
            if (open) {
                g.fill(tx + 1, y + TAB_H - 1, tx + w - 1, y + TAB_H, skin.panelBg());
            }
            Draw.text(g, font, label, tx + 5, y + 2, skin.text());
            tabSpans.add(new TabSpan(t, tx, y, w));
            tx += w;
        }
    }

    /* The tabs on a row: Frames XP's back three and front four, Frames 95's four, or the later Frames' four. */
    private List<Tab> tabsOf(final boolean back) {
        if (look == Look.MODERN) {
            return back ? List.of() : List.of(Tab.NAME, Tab.HARDWARE, Tab.ADVANCED, Tab.REMOTE);
        }
        if (look == Look.NINETY_FIVE) {
            return back ? List.of() : List.of(Tab.GENERAL, Tab.DEVICES, Tab.PROFILES, Tab.PERFORMANCE);
        }
        final List<Tab> out = new ArrayList<>();
        for (final Tab t : List.of(Tab.RESTORE, Tab.UPDATES, Tab.REMOTE, Tab.GENERAL, Tab.NAME, Tab.HARDWARE,
                Tab.ADVANCED)) {
            if (t.back == back) {
                out.add(t);
            }
        }
        return out;
    }

    /* The page's fields and buttons, for the tabs that have some. */
    private void build(final Font font, final int x, final int y, final int w, final int h) {
        page.clear();
        switch (tab) {
            case NAME -> {
                final TextField field = page.add(new TextField(NAME_MAX)
                        .setOnCommit(name -> PacketDistributor.sendToServer(new SetSettingPayload(host, "name",
                                name))));
                field.sync(machine.name());
                field.setBounds(x, y + LINE * 4, Math.min(w, 130), 13);
            }
            case ADVANCED, PERFORMANCE -> {
                button(font, OPEN_DISPLAY, x, y + LINE * 2,
                        () -> ActiveDesktop.openSettingsPage(SettingsApp.PAGE_DISPLAY));
                final IHostAddress monitor = monitorPos;
                if (monitor != null && tab == Tab.ADVANCED) {
                    button(font, RESTART, x, y + LINE * 6,
                            () -> PacketDistributor.sendToServer(new RequestFirmwarePayload(host, monitor)));
                }
            }
            case RESTORE -> button(font, OPEN_BACKUPS, x, y + LINE * 3,
                    () -> DesktopScreen.requestOpen("jsc:backup_console"));
            case UPDATES -> button(font, OPEN_UPDATES, x, y + LINE * 3,
                    () -> ActiveDesktop.openSettingsPage(SettingsApp.PAGE_PROGRAMS));
            case REMOTE -> remote.build(page, x, y, w, h);
            default -> {
            }
        }
    }

    private void button(final Font font, final TextKey label, final int x, final int y, final Runnable action) {
        final String words = GameText.resolve(label);
        page.add(new Button(words, action)).setBounds(x, y, font.width(words) + 12, BUTTON_H);
    }

    /* The words on the page: General's facts, the parts on Hardware, and what each other tab is for. */
    private void drawFacts(final GuiGraphics g, final Font font, final int x, final int y, final int w) {
        int ty = y;
        switch (tab) {
            case GENERAL -> {
                ty = block(g, font, x, ty, w, SYSTEM, List.of(machine.osLabel().isEmpty()
                        ? GameText.resolve(ThisPcTexts.NO_SYSTEM) : machine.osLabel(),
                        machine.osYear() > 0 ? String.valueOf(machine.osYear()) : ""), skin.text());
                ty = block(g, font, x, ty, w, REGISTERED, List.of(name()), skin.text());
                ty = block(g, font, x, ty, w, COMPUTER, List.of(
                        orNone(machine.cpuLabel()),
                        GameText.resolve(RAM.with(machine.ramMb())),
                        GameText.resolve(BOARD.with(orNone(machine.boardLabel()))),
                        GameText.resolve(POWER.with(orNone(machine.psuLabel()))),
                        GameText.resolve(PERIPHERALS.with(machine.peripherals().isEmpty()
                                ? GameText.resolve(ThisPcTexts.NONE_LINKED)
                                : GameText.resolve(machine.peripherals())))),
                        skin.text());
                block(g, font, x, ty, w, BUILD, List.of(GameText.resolve(machine.buildValid() ? ThisPcTexts.COMES_UP
                        : ThisPcTexts.NOT_VALID)), skin.accent());
            }
            case NAME -> {
                Draw.text(g, font, Texts.clip(font, GameText.resolve(NAME_HINT), w), x, ty, skin.text());
                Draw.text(g, font, GameText.resolve(NAME_LABEL), x, ty + LINE * 3, skin.dim());
            }
            case HARDWARE, DEVICES -> {
                Draw.text(g, font, GameText.resolve(HARDWARE_HINT), x, ty, skin.dim());
                ty += LINE + 2;
                for (final String part : List.of(orNone(machine.boardLabel()), orNone(machine.cpuLabel()),
                        GameText.resolve(RAM.with(machine.ramMb())),
                        GameText.resolve(ThisPcTexts.GRAPHICS_VALUE.with(machine.gpuCount(), machine.vramMb())),
                        orNone(machine.psuLabel()))) {
                    Draw.text(g, font, Texts.clip(font, "- " + part, w), x, ty, skin.text());
                    ty += LINE;
                }
            }
            case PROFILES -> {
                Draw.text(g, font, Texts.clip(font, GameText.resolve(PROFILE), w), x, ty, skin.text());
                Draw.text(g, font, Texts.clip(font, GameText.resolve(PROFILE_HINT), w), x, ty + LINE * 2,
                        skin.dim());
            }
            case ADVANCED, PERFORMANCE -> {
                Draw.text(g, font, Texts.clip(font, GameText.resolve(PERFORMANCE), w), x, ty, skin.text());
                if (tab == Tab.ADVANCED && monitorPos != null) {
                    Draw.text(g, font, Texts.clip(font, GameText.resolve(STARTUP), w), x, ty + LINE * 4,
                            skin.text());
                }
            }
            case RESTORE -> Draw.text(g, font, Texts.clip(font, GameText.resolve(RESTORE), w), x, ty, skin.text());
            case UPDATES -> Draw.text(g, font, Texts.clip(font, GameText.resolve(UPDATES), w), x, ty, skin.text());
            case REMOTE -> remote.draw(g, font, skin, x, ty, w);
        }
    }

    /* A heading and its lines a step in under it; gives where the next one starts. */
    private int block(final GuiGraphics g, final Font font, final int x, final int y, final int w,
                      final TextKey heading, final List<String> lines, final int ink) {
        Draw.text(g, font, GameText.resolve(heading), x, y, skin.text());
        int ty = y + LINE;
        for (final String line : lines) {
            if (!line.isEmpty()) {
                Draw.text(g, font, Texts.clip(font, line, w - 8), x + 8, ty, ink);
                ty += LINE;
            }
        }
        return ty + 3;
    }

    private String name() {
        return machine.name().isEmpty() ? GameText.resolve(machine.kind()) : machine.name();
    }

    private String orNone(final Text value) {
        return value.isEmpty() ? GameText.resolve(NONE) : GameText.resolve(value);
    }
}
