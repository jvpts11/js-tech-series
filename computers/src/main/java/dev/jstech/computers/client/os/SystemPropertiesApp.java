/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.gui.SettingsOutline;
import dev.jstech.computers.gui.SettingsSubject;
import dev.jstech.computers.hardware.ExperienceIndex;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.SettingsSnapshotPayload;
import dev.jstech.computers.operation.payload.ThisPcPayload;
import dev.jstech.core.id.IStableName;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * The Frames' System Properties, where those systems kept the machine's facts: General with the system, who it is
 * registered to and the computer's parts beside a picture of one, and the other tabs of the time, each doing what it
 * did there with what this machine has. Frames 95 and XP open it from their Control Panel's System; the later Frames
 * keep the dialog for the computer's name, its hardware, its start and its remote connections
 * (computers/docs/design/programs.md).
 */
@TextHolder
public final class SystemPropertiesApp extends SettingsWindow {

    private final Look look;
    private final RemoteTabPage remote;
    private Tab tab;
    private boolean closing;

    static final TextKey TITLE = TextKey.of("jsc.system_properties.title", "System Properties");
    static final TextKey SYSTEM = TextKey.of("jsc.system_properties.system", "System:");
    static final TextKey REGISTERED = TextKey.of("jsc.system_properties.registered", "Registered to:");
    static final TextKey COMPUTER = TextKey.of("jsc.system_properties.computer", "Computer:");
    static final TextKey CLOCK_AND_RAM = TextKey.of("jsc.system_properties.clock_and_ram", "%s MHz, %s MB of RAM");
    static final TextKey GRAPHICS = TextKey.of("jsc.system_properties.graphics", "Graphics with %s MB");
    static final TextKey RATED_PROCESSOR = TextKey.of("jsc.system_properties.rated.processor",
            "Rating %s, set by the processor");
    static final TextKey RATED_MEMORY = TextKey.of("jsc.system_properties.rated.memory",
            "Rating %s, set by the memory");
    static final TextKey RATED_DISK = TextKey.of("jsc.system_properties.rated.disk", "Rating %s, set by the disk");
    static final TextKey RATED_GRAPHICS = TextKey.of("jsc.system_properties.rated.graphics",
            "Rating %s, set by the graphics");
    static final TextKey RATED_GAMING = TextKey.of("jsc.system_properties.rated.gaming",
            "Rating %s, set by its graphics for games");
    static final TextKey BOARD = TextKey.of("jsc.system_properties.board", "Board");
    static final TextKey PROCESSOR = TextKey.of("jsc.system_properties.processor", "Processor");
    static final TextKey MEMORY = TextKey.of("jsc.system_properties.memory", "Memory");
    static final TextKey GRAPHICS_ROW = TextKey.of("jsc.system_properties.graphics_row", "Graphics");
    static final TextKey POWER = TextKey.of("jsc.system_properties.power", "Power");
    static final TextKey PERIPHERALS = TextKey.of("jsc.system_properties.peripherals", "Peripherals");
    static final TextKey BUILD = TextKey.of("jsc.system_properties.build", "Build");
    static final TextKey NAME_LABEL = TextKey.of("jsc.system_properties.name_label", "Computer name:");
    static final TextKey FULL_NAME = TextKey.of("jsc.system_properties.full_name", "Full computer name");
    static final TextKey NAME_HINT = TextKey.of("jsc.system_properties.name_hint",
            "The name the network and the other machines know this computer by.");
    static final TextKey HARDWARE_HINT = TextKey.of("jsc.system_properties.hardware_hint",
            "The parts installed in this computer:");
    static final TextKey OPEN_DEVICES = TextKey.of("jsc.system_properties.open_devices", "Device Manager...");
    static final TextKey PROFILE = TextKey.of("jsc.system_properties.profile", "Original Configuration (Current)");
    static final TextKey PROFILE_HINT = TextKey.of("jsc.system_properties.profile_hint",
            "This computer starts with the parts it has; a change of part is a change of profile.");
    static final TextKey PERFORMANCE = TextKey.of("jsc.system_properties.performance",
            "Visual effects and the screen are set in Settings.");
    static final TextKey OPEN_DISPLAY = TextKey.of("jsc.system_properties.open_display", "Settings...");
    static final TextKey STARTUP_HEAD = TextKey.of("jsc.system_properties.startup_head", "Startup and Recovery");
    static final TextKey STARTUP = TextKey.of("jsc.system_properties.startup",
            "The computer starts again into its firmware's setup.");
    static final TextKey RESTART = TextKey.of("jsc.system_properties.restart", "Restart...");
    static final TextKey RESTORE_HEAD = TextKey.of("jsc.system_properties.restore_head", "System images");
    static final TextKey RESTORE = TextKey.of("jsc.system_properties.restore",
            "Images and backups are kept on the Backup Console's tapes.");
    static final TextKey OPEN_BACKUPS = TextKey.of("jsc.system_properties.open_backups", "Backup Console...");
    static final TextKey TAB_REMOTE = TextKey.of("jsc.system_properties.tab.remote", "Remote");
    static final TextKey TAB_GENERAL = TextKey.of("jsc.system_properties.tab.general", "General");
    static final TextKey TAB_NAME = TextKey.of("jsc.system_properties.tab.name", "Computer Name");
    static final TextKey TAB_HARDWARE = TextKey.of("jsc.system_properties.tab.hardware", "Hardware");
    static final TextKey TAB_ADVANCED = TextKey.of("jsc.system_properties.tab.advanced", "Advanced");
    static final TextKey TAB_DEVICES = TextKey.of("jsc.system_properties.tab.devices", "Device Manager");
    static final TextKey TAB_PROFILES = TextKey.of("jsc.system_properties.tab.profiles", "Hardware Profiles");
    static final TextKey TAB_PERFORMANCE = TextKey.of("jsc.system_properties.tab.performance", "Performance");

    private static final String KEY = "jsc:system_properties";
    private static final ResourceLocation ICON = ResourceLocation.parse("jsc:this_pc");
    private static final int NAME_MOST = 24;
    /** Where General's words begin, past its picture, and how far a line is in under its heading. */
    private static final int WORDS_X = 95;
    private static final int STEP = 12;
    private static final int LINE = 10;
    private static final int PICTURE = 64;
    /** The tab the next window opens on, when something asked for one; null for the system's own first. */
    @Nullable
    private static Tab next;

    /**
     * @param desktopId the desktop it is opened on
     * @param look      which Frames' dialog the window is
     */
    SystemPropertiesApp(final IHostAddress host, @Nullable final IHostAddress monitor,
                        final ResourceLocation desktopId, final Look look) {
        super(host, monitor, desktopId);
        this.look = look;
        this.remote = new RemoteTabPage(this.machine());
        final Tab asked = next;
        next = null;
        this.tab = asked != null && look.tabs().contains(asked) ? asked : look.tabs().getFirst();
        this.machine().holdChanges();
    }

    /** Opens System Properties on its Remote tab, as the Settings' Remote Desktop link does. */
    public static void openOnRemote() {
        next = Tab.REMOTE;
        DesktopScreen.requestOpen(KEY);
    }

    @Override
    public void shares(final SharedFields fields) {
        super.shares(fields);
        fields.text("tab", this::tabShown, this::showExample);
    }

    /** The tab in front, by its name. */
    public String tabShown() {
        return this.tab.serializedName();
    }

    /** For a picture, the tab it is turned to, by its name. */
    @Override
    public void showExample(final String shown) {
        for (final Tab one : this.look.tabs()) {
            if (one.serializedName().equals(shown)) {
                this.tab = one;
            }
        }
    }

    @Override
    public String title() {
        return PagePen.say(TITLE);
    }

    @Override
    public ResourceLocation iconId() {
        return ICON;
    }

    @Override
    public int defaultWidth() {
        return 266;
    }

    @Override
    public int defaultHeight() {
        return 228;
    }

    @Override
    public int minWidth() {
        return 240;
    }

    @Override
    public int minHeight() {
        return 160;
    }

    @Override
    public boolean wantsToClose() {
        return this.closing;
    }

    /** A dialog of the classic years on every Frames, whatever its Settings look like. */
    @Override
    SettingsLook look() {
        return SettingsLook.of(SettingsOutline.FRAMES_XP);
    }

    @Override
    void draw(final PagePen pen, final int x, final int y, final int w, final int h) {
        final List<Tab> tabs = this.look.tabs();
        final int top = SheetFrame.tabs(pen, x, y, w, h - SheetFrame.FOOT_H,
                tabs.stream().map(one -> new SheetFrame.Tab(one.serializedName(), PagePen.say(one.label))).toList(),
                tabs.indexOf(this.tab), to -> this.tab = tabs.get(to));
        final int tall = y + h - SheetFrame.FOOT_H - top;
        this.page(pen, x + 10, top + 6, w - 18, tall - 10, this.tab.serializedName(), page -> this.fill(page, w));
        SheetFrame.keys(pen, x, y + h, w, () -> this.closing = this.write(), () -> this.closing = true,
                this.machine().pending() || this.remote.edited() ? this::write : null);
    }

    private void fill(final SettingsPage page, final int w) {
        final SettingsSnapshotPayload data = this.machine().data();
        if (data == null) {
            page.note(PagePen.say(SettingsTexts.LOADING));
            return;
        }
        switch (this.tab) {
            case GENERAL -> this.general(page, data);
            case NAME -> this.name(page);
            case HARDWARE, DEVICES -> this.hardware(page, data);
            case PROFILES -> {
                page.say(PagePen.say(PROFILE));
                page.note(PagePen.say(PROFILE_HINT));
            }
            case PERFORMANCE -> performance(page);
            case ADVANCED -> this.advanced(page);
            case REMOTE -> this.remote.draw(page);
        }
    }

    /** What the system is, who it is registered to and what the computer has, beside its picture. */
    private void general(final SettingsPage page, final SettingsSnapshotPayload d) {
        final PagePen pen = page.pen();
        final ThisPcPayload.WireMachine m = this.machine().machine();
        final int x = page.left() + WORDS_X;
        final int from = page.take(0) + 4;
        SettingsFace.icon(pen, SettingsSubject.SYSTEM.icon(), page.left() + 10, from + 12, PICTURE);
        // A server has its year in its name already, so it tells its edition in the year's place.
        final String edition = ActiveDesktop.serverEdition();
        int at = block(pen, x, from, page.wide() - WORDS_X, SYSTEM, List.of(
                d.osLabel().isEmpty() ? PagePen.say(ThisPcTexts.NO_SYSTEM) : d.osLabel(),
                !edition.isEmpty() ? edition : m.osYear() > 0 ? String.valueOf(m.osYear()) : ""));
        at = block(pen, x, at, page.wide() - WORDS_X, REGISTERED, List.of(SettingsContents.player(),
                d.computerName()));
        at = block(pen, x, at, page.wide() - WORDS_X, COMPUTER, List.of(
                PagePen.say(m.cpuLabel().isEmpty() ? d.cpuLabel() : m.processors()),
                PagePen.say(CLOCK_AND_RAM.with(SettingsContents.grouped(d.cpuMhz()),
                        SettingsContents.grouped(d.ramMb()))),
                !m.gpuLabel().isEmpty() ? PagePen.say(m.gpuLabel())
                        : d.vramMb() > 0 ? PagePen.say(GRAPHICS.with(SettingsContents.grouped(d.vramMb()))) : ""));
        page.take(at - from + 6);
        final int foot = page.take(28);
        pen.fill(page.left() + 2, foot, page.wide() - 4, 1, pen.line());
        final String rating = PagePen.say(rated(d.experience()).with(ExperienceIndex.shown(d.experience().base())));
        pen.small(rating, page.left() + 8, foot + 6, pen.ink());
        if (this.monitor() != null) {
            final String restart = PagePen.say(SettingsTexts.RESTART_TO_FIRMWARE);
            final int wide = pen.smallW(restart);
            // Beside the rating, or under it in a window too narrow for both.
            final boolean beside = pen.smallW(rating) + wide + 24 <= page.wide();
            final int rx = beside ? page.left() + page.wide() - 8 - wide : page.left() + 8;
            final int ry = foot + (beside ? 6 : 17);
            pen.small(restart, rx, ry, pen.accent());
            pen.spot("firmware", rx - 2, ry - 3, wide + 4, 12, this.machine()::restartToFirmware);
        }
    }

    private void name(final SettingsPage page) {
        page.say(PagePen.say(NAME_HINT));
        page.space(6);
        page.field("name", PagePen.say(NAME_LABEL), this.machine().computerName(), PagePen.say(SettingsTexts.UNNAMED),
                NAME_MOST, true, typed -> this.machine().set(MachineSettings.NAME, typed));
        this.machine().askAddress();
        if (this.machine().address() != null && !this.machine().address().fqdn().isEmpty()) {
            page.fact(PagePen.say(FULL_NAME), this.machine().address().fqdn());
        }
        page.space(4);
        page.buttons(List.of(new SettingsPage.Key("rename", PagePen.say(SettingsTexts.RENAME_PC),
                this.contents()::rename)));
    }

    private void hardware(final SettingsPage page, final SettingsSnapshotPayload d) {
        final ThisPcPayload.WireMachine m = this.machine().machine();
        final String none = PagePen.say(ThisPcTexts.NONE);
        page.head(PagePen.say(HARDWARE_HINT));
        page.fact(PagePen.say(BOARD), m.boardLabel().isEmpty() ? none : PagePen.say(m.boardLabel()));
        page.fact(PagePen.say(PROCESSOR), PagePen.say(m.cpuLabel().isEmpty() ? d.cpuLabel() : m.processors()));
        page.fact(PagePen.say(MEMORY), PagePen.say(SettingsTexts.MEGABYTES.with(
                SettingsContents.grouped(d.ramMb()))));
        page.fact(PagePen.say(GRAPHICS_ROW), m.gpuLabel().isEmpty() ? none : PagePen.say(m.gpuLabel()));
        page.fact(PagePen.say(POWER), m.psuLabel().isEmpty() ? none : PagePen.say(m.psuLabel()));
        page.fact(PagePen.say(PERIPHERALS), m.peripherals().isEmpty() ? PagePen.say(ThisPcTexts.NONE_LINKED)
                : PagePen.say(m.peripherals()));
        page.fact(PagePen.say(BUILD), PagePen.say(m.buildValid() ? ThisPcTexts.COMES_UP : ThisPcTexts.NOT_VALID));
        page.space(4);
        page.buttons(List.of(new SettingsPage.Key("devices", PagePen.say(OPEN_DEVICES),
                () -> DesktopScreen.requestOpen("jsc:device_manager"))));
    }

    private void advanced(final SettingsPage page) {
        page.head(PagePen.say(TAB_PERFORMANCE));
        performance(page);
        if (this.monitor() != null) {
            page.head(PagePen.say(STARTUP_HEAD));
            page.note(PagePen.say(STARTUP));
            page.buttons(List.of(new SettingsPage.Key("firmware", PagePen.say(RESTART),
                    this.machine()::restartToFirmware)));
        }
        page.head(PagePen.say(RESTORE_HEAD));
        page.note(PagePen.say(RESTORE));
        page.buttons(List.of(new SettingsPage.Key("backups", PagePen.say(OPEN_BACKUPS),
                () -> DesktopScreen.requestOpen("jsc:backup_console"))));
    }

    /** Writes what was changed, the tab's and the others'; whether nothing was in the way of it. */
    private boolean write() {
        this.machine().apply();
        return !this.remote.edited() || this.remote.write();
    }

    private static void performance(final SettingsPage page) {
        page.note(PagePen.say(PERFORMANCE));
        page.buttons(List.of(new SettingsPage.Key("display", PagePen.say(OPEN_DISPLAY),
                () -> ActiveDesktop.openSettingsPage(SettingsSubject.EFFECTS))));
    }

    /** What the rating is the lowest of. */
    private static TextKey rated(final ExperienceIndex index) {
        final int base = index.base();
        if (index.processor() == base) {
            return RATED_PROCESSOR;
        }
        if (index.memory() == base) {
            return RATED_MEMORY;
        }
        if (index.disk() == base) {
            return RATED_DISK;
        }
        return index.graphics() == base ? RATED_GRAPHICS : RATED_GAMING;
    }

    /** A heading and its lines a step in under it; gives where the next one starts. */
    private static int block(final PagePen pen, final int x, final int y, final int w, final TextKey heading,
                             final List<String> lines) {
        pen.small(PagePen.say(heading), x, y, pen.ink());
        int at = y + LINE;
        for (final String line : lines) {
            if (!line.isEmpty()) {
                for (final String one : pen.lines(line, w - STEP)) {
                    pen.small(one, x + STEP, at, pen.ink());
                    at += LINE;
                }
            }
        }
        return at + 8;
    }

    /** Which Frames' System Properties a window is, and its tabs. */
    enum Look {
        /** Frames 95's: General, Device Manager, Hardware Profiles and Performance. */
        NINETY_FIVE(Tab.GENERAL, Tab.DEVICES, Tab.PROFILES, Tab.PERFORMANCE),
        XP(Tab.GENERAL, Tab.NAME, Tab.HARDWARE, Tab.REMOTE),
        /** The later Frames'. */
        MODERN(Tab.NAME, Tab.HARDWARE, Tab.ADVANCED, Tab.REMOTE);

        private final List<Tab> tabs;

        Look(final Tab... tabs) {
            this.tabs = List.of(tabs);
        }

        List<Tab> tabs() {
            return this.tabs;
        }
    }

    enum Tab implements IStableName {
        GENERAL("general", TAB_GENERAL),
        NAME("name", TAB_NAME),
        HARDWARE("hardware", TAB_HARDWARE),
        ADVANCED("advanced", TAB_ADVANCED),
        REMOTE("remote", TAB_REMOTE),
        DEVICES("devices", TAB_DEVICES),
        PROFILES("profiles", TAB_PROFILES),
        PERFORMANCE("performance", TAB_PERFORMANCE);

        private final String name;
        private final TextKey label;

        Tab(final String name, final TextKey label) {
            this.name = name;
            this.label = label;
        }

        @Override
        public String serializedName() {
            return this.name;
        }
    }
}
