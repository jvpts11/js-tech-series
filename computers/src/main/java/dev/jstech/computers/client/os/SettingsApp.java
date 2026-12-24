/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.audio.SoundOutput;
import dev.jstech.computers.hardware.DiskSpec;
import dev.jstech.computers.hardware.ExperienceIndex;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.internet.AddressPlan;
import dev.jstech.computers.operation.payload.RequestFirmwarePayload;
import dev.jstech.computers.operation.payload.RequestSettingsPayload;
import dev.jstech.computers.operation.payload.RequestThisPcPayload;
import dev.jstech.computers.operation.payload.ThisPcPayload;
import dev.jstech.computers.operation.payload.SetSettingPayload;
import dev.jstech.computers.operation.payload.SettingsSnapshotPayload;
import dev.jstech.computers.operation.payload.TestSoundPayload;
import dev.jstech.computers.operation.payload.UninstallProgramPayload;
import dev.jstech.computers.operation.payload.desktop.MachineAddressPayload;
import dev.jstech.computers.operation.payload.network.RemotePayload;
import dev.jstech.computers.operation.payload.program.UpdatePayloads;
import dev.jstech.computers.gui.ChromoAge;
import dev.jstech.computers.gui.EffectsPages;
import dev.jstech.computers.gui.layout.SettingsLayout;
import dev.jstech.computers.gui.layout.SettingsProgramsLayout;
import dev.jstech.computers.os.Branding;
import dev.jstech.computers.os.DesktopEffects;
import dev.jstech.computers.os.PanelStyle;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.proc.ProcessDef;
import dev.jstech.computers.program.Accents;
import dev.jstech.computers.program.ComputerSettings;
import dev.jstech.computers.program.ThemePreset;
import dev.jstech.computers.remote.RemoteAccess;
import dev.jstech.core.client.gui.component.Button;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Label;
import dev.jstech.core.client.gui.component.ListView;
import dev.jstech.core.client.gui.component.Panel;
import dev.jstech.core.client.gui.component.ProgressBar;
import dev.jstech.core.client.gui.component.RadioGroup;
import dev.jstech.core.client.gui.component.ScrollPanel;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.client.gui.component.UiComponent;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.BooleanSupplier;

/**
 * The Settings desktop app: one per-computer control panel, drawn through the running OS skin so its
 * form changes with the OS (a basic bevel on Frames 95, the richest layout on Frames 11). A left nav
 * lists the pages, and the right pane edits or shows each one.
 *
 * <p>All editable knobs round-trip through the server: opening the app requests a
 * {@link SettingsSnapshotPayload}, and every change sends a {@link SetSettingPayload} and rebuilds the
 * page from the refreshed snapshot the server replies with.
 */
public final class SettingsApp implements IDesktopApp {

    private static final List<TextKey> NAV = List.of(SettingsTexts.PERSONALIZE, SettingsTexts.SYSTEM,
            SettingsTexts.NETWORK, SettingsTexts.ADDRESS, SettingsTexts.STORAGE, SettingsTexts.DISPLAY,
            SettingsTexts.PROGRAMS, SettingsTexts.SOUND, SettingsTexts.USERS);
    /* The accounts a system runs its own work as, as its process list names them. */
    private static final String FRAMES_SYSTEM = "SYSTEM";
    private static final String UNIX_ROOT = "root";
    /** The most sessions from other computers the Users page lists. */
    private static final int SESSION_ROWS = 4;
    /* The Frames that came with Remote Desktop: XP and every one after it. */
    private static final Set<PanelStyle> REMOTE_DESKTOP_STYLES = EnumSet.of(PanelStyle.FRAMES_XP,
            PanelStyle.FRAMES_7, PanelStyle.FRAMES_10, PanelStyle.FRAMES_11);
    /** The most speakers the Sound page lists by name; past that it says how many more there are. */
    private static final int SPEAKER_ROWS = 2;
    private static final int NAV_W = 78;
    /** How far a Frames 11 card reaches past the facts it holds. */
    private static final int CARD_PAD = 2;
    private static final int NAV_ROW_H = 15;
    private static final int BTN_H = 13;
    private static final int NAME_MAX = 24;
    /** The rows the five scores of Frames 7's rating take in their two columns, and the step between them. */
    private static final int SCORE_ROWS = 3;
    private static final int SCORE_PITCH = 8;

    /** The page that is none of the list's: the home Frames 7 and 10 open on, every page one click from it. */
    private static final int PAGE_HOME = -1;
    /** The sizes the desktop can be drawn at, the biggest first, as percentages of its own size. */
    private static final List<Integer> SCALES = List.of(100, 90, 80, 75, 66, 50);

    /** The pages, by the index the navigation lists them at, for a menu that opens one directly. */
    public static final int PAGE_PERSONALIZE = 0;
    public static final int PAGE_SYSTEM = 1;
    public static final int PAGE_NETWORK = 2;
    /** The computer's addresses, under its network (computers/docs/design/internet.md). */
    public static final int PAGE_ADDRESS = 3;
    public static final int PAGE_STORAGE = 4;
    public static final int PAGE_DISPLAY = 5;
    public static final int PAGE_PROGRAMS = 6;
    public static final int PAGE_SOUND = 7;
    public static final int PAGE_USERS = 8;
    /** The system's effects page, which the list does not show: it is reached from its own page. */
    public static final int PAGE_EFFECTS = 9;
    /** ChromoOS's own page about itself, with its Powerwash, the last of its list and of no other system's. */
    public static final int PAGE_ABOUT_CHROMO = 10;
    /* The pages the list shows, by the constants above; ChromoOS lists its About page after them. */
    private static final List<Integer> NAV_PAGES = List.of(PAGE_PERSONALIZE, PAGE_SYSTEM, PAGE_NETWORK, PAGE_ADDRESS,
            PAGE_STORAGE, PAGE_DISPLAY, PAGE_PROGRAMS, PAGE_SOUND, PAGE_USERS);
    private static final List<Integer> CHROMO_NAV_PAGES = List.of(PAGE_PERSONALIZE, PAGE_SYSTEM, PAGE_NETWORK,
            PAGE_ADDRESS, PAGE_STORAGE, PAGE_DISPLAY, PAGE_PROGRAMS, PAGE_SOUND, PAGE_USERS, PAGE_ABOUT_CHROMO);

    private final IHostAddress host;
    private OsSkin skin = OsSkin.fallback();
    /* When the window last asked from a monitor's face in the world. */
    private long faceAskedAt;
    @Nullable
    private SettingsSnapshotPayload data;
    /* Showing a manual's example machine, which is asked nothing. */
    private boolean example;
    /** What the Mirror has newer for the machine, by the id of each package, which the Programs page marks. */
    private Map<String, UpdatePayloads.Update> updates = Map.of();
    /** The machine's parts and build, which the System page lists under its device specifications. */
    private ThisPcPayload.WireMachine machine = ThisPcPayload.WireMachine.EMPTY;
    /** The cards Frames 11 sets the System page's groups on, each {x, y, w, h}; none on the other systems. */
    private final List<int[]> cards = new ArrayList<>();
    private int page;
    private int snapshots;
    private int lastMouseX;
    private int lastMouseY;

    /* Every Settings window open, each answered for its own computer: a second window never starves the first. */
    private static final Set<SettingsApp> OPEN = Collections.newSetFromMap(new WeakHashMap<>());

    /** The monitor this desktop runs on (the firmware restart reopens setup there); null when unknown. */
    @Nullable
    private IHostAddress monitorPos;

    // components
    private final Panel root = new Panel();
    /** The list of pages, each row the page constant it opens. */
    private final ListView<Integer> nav;
    private final Panel pagePanel = new Panel();
    /** The Personalize page's own content, taller than its window once enough wallpapers are offered. */
    private final ScrollPanel personalizeScroll = new ScrollPanel();
    /** The Programs page's rows, more than the window holds on a computer with many programs. */
    private final ScrollPanel programsScroll = new ScrollPanel();
    private final Label loadingLabel;
    /** What the page was last built for; a change in any part rebuilds it. */
    private String builtFor = "";
    @Nullable
    private TextField nameField;
    @Nullable
    private Font lastFont;

    /** The Network page's sharing controls, kept so the client tests can find them after a rebuild. */
    private static final int SHARE_ROWS = 4;
    private static final int SHARE_ROW_H = 12;
    private static final int SHARE_PATH_MAX = 96;
    /** The longest address the Address page's field takes: a dotted IPv4 one with room to spare. */
    private static final int ADDRESS_MAX = 24;
    /** How far the Address page's boxes stand in from its edge, as the mock's rows do under their caption. */
    private static final int ADDRESS_INDENT = 2;
    /** The step between lines of the small font when a text is broken over several. */
    private static final int SMALL_LINE_H = 8;
    /** A game hour in ticks, for the lease's renewal line: a day is 24000 ticks. */
    private static final long TICKS_PER_HOUR = 1000L;
    private static final float SMALL = 0.75f;
    private final List<Button> shareRowRead = new ArrayList<>();
    private final List<Button> shareRowWrite = new ArrayList<>();
    private final List<Button> shareRowRemove = new ArrayList<>();
    @Nullable
    private TextField shareField;
    /** Whether the share field had the keyboard when the page was last taken down to be rebuilt. */
    private boolean shareTyping;
    /* The computer's addresses for the Address page, as the server last said, and whether this visit asked yet. */
    @Nullable
    private MachineAddressPayload address;
    private boolean addressAsked;
    /* Who may use the computer from another and who does now, for the Users page, and whether this visit asked yet. */
    @Nullable
    private RemotePayload.Access access;
    private boolean accessAsked;
    /* The Address page's four boxes (address, prefix, gateway, DNS server), and whether a fixed address is chosen. */
    private final List<TextField> addressFields = new ArrayList<>();
    private boolean addressFixed;
    /*
     * Which of the boxes had the keyboard when the page was last taken down to be rebuilt (-1 none), and where its
     * caret stood or whether all of it was selected: a page rebuilt between a select-all and the typing kept neither.
     */
    private int addressFocus = -1;
    private int addressCaret;
    private boolean addressAllSelected;
    @Nullable
    private RadioGroup addressSource;
    @Nullable
    private Button addressApply;
    /** Rename this computer, which the System page's Rename this PC opens; and whether to open it once ready. */
    private final RenameComputerDialog renamer;
    private boolean renameWhenReady;
    @Nullable
    private Button renameButton;
    @Nullable
    private Button shareReadOnly;
    @Nullable
    private Button shareForWriting;
    @Nullable
    private Button remoteAllowedButton;
    @Nullable
    private Button remoteRefusedButton;
    private boolean remoteAllowed = true;
    /** The Sound page's Test button, kept so the client tests can find it after a rebuild. */
    @Nullable
    private Button testButton;
    /** The Personalize page's dark-mode button, kept so a client test can prove scrolling brings it into view. */
    @Nullable
    private Button appearanceDarkButton;
    /** The system's own page for its visual effects, reached from the page that system kept them on. */
    private final EffectsPage effectsPage = new EffectsPage(this::set, this::leaveEffects);
    /** ChromoOS's page about itself. */
    private final ChromoAboutPage aboutChromo;
    /** The button that opens it, on that page, kept so a client test can find it after a rebuild. */
    @Nullable
    private Button effectsEntry;
    /** Whether the window has chosen its first page yet, and whether whoever opened it asked for one. */
    private boolean homeDecided;
    private boolean explicitPage;
    /** The way back to the home page, above the list, on the systems that open on one. */
    private final Button homeButton;
    /** The home's entries as last built, so a client test can find them: a page index and where it is. */
    private final List<HomeEntry> homeEntries = new ArrayList<>();

    private static final int HOME_ROW_H = 28;
    /** How wide one column of Frames 7's categories must be for "Appearance and Personalization" beside its icon. */
    private static final int HOME_COLUMN_W = 204;
    private static final int TILE_H = 56;
    private static final int HOME_COLUMNS = 4;
    private static final int GLYPH = 16;
    /** The look the white glyphs of Frames 10 are drawn from, tinted in the accent on its home. */
    private static final String TILE_LOOK = "frames_10_tile";

    /**
     * One way into a page from the home: on Frames 7 a category, its icon, its title linking to one page and its
     * line to another (often the same); on Frames 10 a page's glyph in the accent, its name and what it holds.
     */
    private final class HomeEntry extends UiComponent {

        private final ResourceLocation icon;
        private final TextKey title;
        private final TextKey line;
        private final int titlePage;
        private final int linePage;

        HomeEntry(final ResourceLocation icon, final TextKey title, final TextKey line, final int titlePage,
                  final int linePage) {
            this.icon = icon;
            this.title = title;
            this.line = line;
            this.titlePage = titlePage;
            this.linePage = linePage;
        }

        int titlePage() {
            return this.titlePage;
        }

        @Override
        public void render(final GuiGraphics g, final UiContext ctx) {
            final OsSkin s = SettingsApp.this.skin;
            final boolean over = ctx.mouseX() >= x() && ctx.mouseX() < right() && ctx.mouseY() >= y()
                    && ctx.mouseY() < bottom();
            if (s.form() == OsSkin.Form.METRO) {
                if (over) {
                    g.fill(x(), y(), right(), bottom(), s.listHover());
                }
                final int accent = s.accent();
                g.setColor((accent >> 16 & 0xFF) / 255.0F, (accent >> 8 & 0xFF) / 255.0F, (accent & 0xFF) / 255.0F,
                        1.0F);
                if (titlePage == PAGE_SOUND) {
                    PanelTray.speaker(g, x() + (width() - 9) / 2, y() + 6, 0xFF << 24 | 0xFFFFFF, false);
                } else {
                    ProgramIcons.draw(g, x() + (width() - GLYPH) / 2, y() + 3, GLYPH, GLYPH, icon, TILE_LOOK);
                }
                g.setColor(1.0F, 1.0F, 1.0F, 1.0F);
                final String name = GameText.resolve(title);
                if (ctx.font().width(name) <= width() - 2) {
                    Draw.text(g, ctx.font(), name, x() + (width() - ctx.font().width(name)) / 2, y() + 22, s.text());
                } else {
                    // A page's name longer than its cell takes the smaller letters rather than losing its end.
                    final int smallW = (int) (ctx.font().width(name) * SMALL);
                    g.pose().pushPose();
                    g.pose().translate(x() + Math.max(1, (width() - smallW) / 2), y() + 23, 0);
                    g.pose().scale(SMALL, SMALL, 1.0F);
                    Draw.text(g, ctx.font(), ctx.font().plainSubstrByWidth(name, (int) ((width() - 2) / SMALL)), 0,
                            0, s.text());
                    g.pose().popPose();
                }
                int ly = y() + 32;
                for (final FormattedCharSequence part : ctx.font().split(Component.literal(GameText.resolve(line)),
                        (int) ((width() - 2) / SMALL))) {
                    if (ly > bottom() - 5) {
                        break;
                    }
                    g.pose().pushPose();
                    g.pose().translate(x() + 1, ly, 0);
                    g.pose().scale(SMALL, SMALL, 1.0F);
                    Draw.text(g, ctx.font(), part, 0, 0, s.dim());
                    g.pose().popPose();
                    ly += 7;
                }
                return;
            }
            ProgramIcons.draw(g, x(), y() + 2, GLYPH, GLYPH, icon, s.iconSet());
            final String name = GameText.resolve(title);
            final int titleW = Math.min(width() - 22, ctx.font().width(name));
            Draw.text(g, ctx.font(), ctx.font().plainSubstrByWidth(name, width() - 22), x() + 20, y() + 2,
                    s.accent());
            if (over && ctx.mouseY() < y() + 11) {
                g.fill(x() + 20, y() + 10, x() + 20 + titleW, y() + 11, s.accent());
            }
            Draw.text(g, ctx.font(), ctx.font().plainSubstrByWidth(GameText.resolve(line), width() - 22), x() + 20,
                    y() + 12, linePage == titlePage ? s.dim() : s.accent());
        }

        @Override
        public boolean mouseClicked(final double mx, final double my, final int button) {
            if (button != 0) {
                return false;
            }
            // On Frames 7 the line under a category is a link of its own; Frames 10's entry is one thing.
            final int target = SettingsApp.this.skin.form() == OsSkin.Form.AERO && my >= y() + 11 ? linePage
                    : titlePage;
            if (target == PAGE_EFFECTS) {
                openEffects();
            } else {
                page = target;
            }
            return true;
        }
    }

    /** A wallpaper style or an accent colour as a small square that a click chooses. */
    private final class Swatch extends UiComponent {

        @Nullable
        private final String style;
        private final int color;
        private final BooleanSupplier on;
        private final Runnable onClick;

        Swatch(@Nullable final String style, final int color, final BooleanSupplier on, final Runnable onClick) {
            this.style = style;
            this.color = color;
            this.on = on;
            this.onClick = onClick;
        }

        @Override
        public void render(final GuiGraphics g, final UiContext ctx) {
            if (style != null) {
                WallpaperShelf.swatch(g, x(), y(), width(), height(), style);
                if (on.getAsBoolean()) {
                    Draw.outline(g, x() - 1, y() - 1, width() + 2, height() + 2, ctx.skin().accent());
                } else {
                    Draw.outline(g, x(), y(), width(), height(), ctx.skin().edge());
                }
                return;
            }
            g.fill(x(), y(), right(), bottom(), color);
            final int grow = on.getAsBoolean() ? 1 : 0;
            Draw.outline(g, x() - grow, y() - grow, width() + grow * 2, height() + grow * 2,
                    on.getAsBoolean() ? ctx.skin().text() : ctx.skin().edge());
        }

        @Override
        public boolean mouseClicked(final double mx, final double my, final int button) {
            if (button != 0) {
                return false;
            }
            onClick.run();
            return true;
        }
    }

    /** The band behind a program the Mirror has newer, in the skin's own colour for a lit row. */
    private static final class UpdateBand extends UiComponent {

        @Override
        public void render(final GuiGraphics g, final UiContext ctx) {
            g.fill(x(), y(), right(), bottom(), ctx.skin().listHover());
        }
    }

    /** The desktop form: knows its monitor, so "Restart to firmware" can reopen the setup on it. */
    public SettingsApp(final IHostAddress host, @Nullable final IHostAddress monitorPos) {
        this(host);
        this.monitorPos = monitorPos;
    }

    public SettingsApp(final IHostAddress host) {
        this.host = host;
        nav = root.add(new ListView<Integer>(this::navPages, NAV_ROW_H, this::renderNavRow)
                .setOnClick(this::navClicked));
        homeButton = root.add(new Button(GameText.resolve(SettingsTexts.HOME), () -> page = PAGE_HOME));
        homeButton.setVisible(false);
        loadingLabel = root.add(new Label(GameText.resolve(SettingsTexts.LOADING), Label.Tone.DIM));
        root.add(pagePanel);
        renamer = new RenameComputerDialog(host, () -> {
            ask();
            addressAsked = false;
            snapshots++;
        });
        aboutChromo = new ChromoAboutPage(host, () -> snapshots++);
        OPEN.add(this);
        ask();
    }

    /**
     * Opens Rename this computer as soon as the window knows both names, as the duplicate-name notice's Rename... asks
     * of a Frames, which keeps its Rename this PC on the System page.
     */
    public SettingsApp renameWhenReady() {
        renameWhenReady = true;
        return this;
    }

    @Override
    public void onRestored() {
        OPEN.add(this);
        ask();
    }

    @Override
    public void showMachine(final SettingsSnapshotPayload snapshot) {
        this.example = true;
        // Out of the windows the machine's answers reach: the live desktop's looks are never touched by an example.
        OPEN.remove(this);
        this.data = snapshot;
        this.snapshots++;
    }

    /** Routes the machine's parts to every Settings window open on that computer, for the System page. */
    public static void acceptMachine(final ThisPcPayload payload) {
        for (final SettingsApp open : List.copyOf(OPEN)) {
            if (open.host.equals(payload.host()) && !open.machine.equals(payload.machine())) {
                open.machine = payload.machine();
                open.snapshots++;
            }
        }
    }

    @Override
    public void onClosed() {
        OPEN.remove(this);
    }

    /**
     * Routes what the Mirror has newer to the open Settings window, whose Programs page marks each. Only a listing
     * that changes something rebuilds the page, so one the desktop asked for leaves a field being typed in alone.
     */
    public static void acceptUpdates(final UpdatePayloads.Listing payload) {
        final Map<String, UpdatePayloads.Update> byId = new HashMap<>();
        for (final UpdatePayloads.Update update : payload.rows()) {
            byId.put(update.program(), update);
        }
        for (final SettingsApp open : List.copyOf(OPEN)) {
            if (open.host.equals(payload.host()) && !byId.equals(open.updates)) {
                open.updates = Map.copyOf(byId);
                open.snapshots++;
            }
        }
    }

    /** Routes a computer's addresses to every Settings window open on it, for the Address page. */
    public static void acceptAddress(final MachineAddressPayload payload) {
        for (final SettingsApp open : List.copyOf(OPEN)) {
            if (open.host.equals(payload.hostPos()) && !payload.equals(open.address)) {
                open.address = payload;
                open.renamer.takenNow(payload.zone(), payload.taken());
                // A refused address leaves the choice as the player made it, so the address can be typed again.
                if (payload.notice().isEmpty()) {
                    open.addressFixed = payload.fixed();
                }
                open.snapshots++;
            }
        }
    }

    /** Routes how a computer lets others use its screen to every Settings window open on it, for the Users page. */
    public static void acceptAccess(final RemotePayload.Access payload) {
        for (final SettingsApp open : List.copyOf(OPEN)) {
            if (open.host.equals(payload.host()) && !payload.equals(open.access)) {
                open.access = payload;
                open.snapshots++;
            }
        }
    }

    /** Routes a settings snapshot reply to every Settings window open on that computer. */
    public static void accept(final SettingsSnapshotPayload payload) {
        boolean shown = false;
        for (final SettingsApp open : List.copyOf(OPEN)) {
            if (open.host.equals(payload.hostPos())) {
                open.data = payload;
                open.snapshots++;
                shown = true;
            }
        }
        if (shown) {
            // Reflect accent, brightness, clock, wallpaper, taskbar layout and dark mode on the live desktop now.
            ActiveDesktop.applyLivePrefs(payload.accent(), payload.brightness(), payload.clock12h(),
                    payload.wallpaper(), payload.taskbarCentered(), payload.darkMode(), payload.guiScale());
            ActiveDesktop.applyLiveEffects(payload.effects());
        }
    }

    @Override
    public String title() {
        return ProgramClient.nameOf("settings");
    }

    @Override
    public int defaultWidth() {
        return 262;
    }

    @Override
    public int defaultHeight() {
        return 224;
    }

    @Override
    public int minWidth() {
        return 236;
    }

    @Override
    public int minHeight() {
        return 160;
    }

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
    }

    /* Asks for the settings, what the Mirror has newer, and the machine's parts the System page lists. */
    private void ask() {
        PacketDistributor.sendToServer(new RequestSettingsPayload(host));
        PacketDistributor.sendToServer(new UpdatePayloads.Ask(host));
        PacketDistributor.sendToServer(new RequestThisPcPayload(host));
    }

    private void set(final String key, final String value) {
        PacketDistributor.sendToServer(new SetSettingPayload(host, key, value));
    }

    /* The pages the list shows: the same on every system, and ChromoOS's own page only on it. */
    private List<Integer> navPages() {
        return onChromo() ? CHROMO_NAV_PAGES : NAV_PAGES;
    }

    /* Whether the desktop the window is on is ChromoOS's. */
    private static boolean onChromo() {
        final DesktopState desktop = DesktopScreen.current();
        return desktop != null && desktop.panelStyle() == PanelStyle.CHROMO;
    }

    /* Whether the desktop is one that is dark by its machine's age, with no light face to choose. */
    private static boolean darkAlready() {
        final DesktopState desktop = DesktopScreen.current();
        return desktop != null && desktop.panelStyle() == PanelStyle.CHROMO
                && ChromoAge.of(desktop.prefs().era()).dark();
    }

    private void navClicked(final int index, final int button, final double mx, final double my) {
        final List<Integer> pages = navPages();
        if (button == 0 && index >= 0 && index < pages.size()) {
            page = pages.get(index);
        }
    }

    private void renderNavRow(final GuiGraphics g, final UiContext ctx, final Integer item, final int index,
                              final int x, final int y, final int w, final int h, final boolean hovered,
                              final boolean selected) {
        // The effects page is no page of the list: the one it is reached from stays lit while it is open.
        final EffectsPages.Page effects = page == PAGE_EFFECTS ? effectsDef() : null;
        final boolean sel = page == item || effects != null && effects.parent() == item;
        ctx.skin().listRow(g, x, y, w, h, hovered, sel);
        final boolean about = item == PAGE_ABOUT_CHROMO;
        final int tc = sel ? ctx.skin().listRowText(true) : ctx.skin().text();
        final TextKey name = about ? ChromoAboutPage.NAV : NAV.get(item);
        Draw.text(g, ctx.font(), ctx.font().plainSubstrByWidth(GameText.resolve(name), w - 7), x + 5, y + 4, tc);
    }

    // rendering

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y,
                              final int width, final int height, final int mouseX, final int mouseY,
                              final float partialTick) {
        lastFont = font;
        lastMouseX = mouseX;
        lastMouseY = mouseY;
        // On a face in the world the window asks its machine now and then, from near enough, for what it shows.
        if (!example && OffscreenDesktop.drawingFace()
                && FaceReach.due(host, faceAskedAt, System.currentTimeMillis(), 0L)) {
            faceAskedAt = System.currentTimeMillis();
            ask();
        }
        final UiContext ctx = new UiContext(skin, font, mouseX, mouseY, partialTick);
        g.fill(x, y, x + width, y + height, skin.windowBg());
        // Frames 7 and 10 open on their home unless whoever opened the window asked for a page.
        if (!homeDecided) {
            homeDecided = true;
            if (hasHome() && !explicitPage) {
                page = PAGE_HOME;
            }
        }
        if (!hasHome() && page == PAGE_HOME) {
            page = PAGE_PERSONALIZE;
        }
        final boolean home = page == PAGE_HOME;
        nav.setVisible(!home);
        homeButton.setVisible(hasHome() && !home);
        homeButton.setBounds(x + 3, y + 3, NAV_W, 12);
        nav.setBounds(x + 3, hasHome() ? y + 18 : y + 4, NAV_W, navPages().size() * NAV_ROW_H);
        if (!home) {
            g.fill(x + NAV_W + 5, y + 3, x + NAV_W + 6, y + height - 3, skin.edge());
        }

        final int px = home ? x + 6 : x + NAV_W + 11;
        final int py = y + 6;
        final int pw = home ? width - 12 : width - NAV_W - 15;
        final int ph = height - 12;
        loadingLabel.setVisible(data == null);
        loadingLabel.setBounds(px, y + 8, pw, 8);
        pagePanel.setBounds(px, py, pw, ph);
        ensurePage(px, py, pw, ph, font);
        // Frames 11 sets each group of the System page's facts on a card of its own.
        for (final int[] card : cards) {
            g.fill(card[0], card[1], card[0] + card[2], card[1] + card[3], skin.fieldBg());
            Draw.outline(g, card[0], card[1], card[2], card[3], skin.edge());
        }
        root.render(g, ctx);
    }

    /** Rebuilds the page's components when the page, the snapshot, the skin or the space changed. */
    private void ensurePage(final int px, final int py, final int pw, final int ph, final Font font) {
        /*
         * The scroll offset is part of the key: the Personalize page's rows are placed once, at build time,
         * through personalizeScroll.contentY(...), and a plain scroll (which only moves the thumb, not the
         * children) would leave them exactly where they were. Rebuilding on every scroll re-places them at
         * their new position instead.
         */
        final String key = page + "|" + snapshots + "|" + skin.form() + "|" + (monitorPos != null) + "|"
                + px + "," + py + "," + pw + "," + ph + "|" + personalizeScroll.scroll() + "|"
                + programsScroll.scroll() + "|" + effectsPage.scrolled();
        if (key.equals(builtFor)) {
            return;
        }
        if (nameField != null && nameField.isFocused() && key.startsWith(builtFor.substring(0, Math.min(builtFor.length(), 1)))) {
            // A name being typed survives a resize; the snapshot that follows its commit rebuilds the page.
            if (!builtFor.isEmpty() && builtFor.split("\\|")[1].equals(String.valueOf(snapshots))
                    && page == PAGE_SYSTEM) {
                return;
            }
        }
        builtFor = key;
        // Read before the page lets go of its fields, which takes the keyboard from the one being typed into.
        shareTyping = shareField != null && shareField.isFocused();
        addressFocus = -1;
        for (int i = 0; i < addressFields.size(); i++) {
            final TextField box = addressFields.get(i);
            if (box.isFocused()) {
                addressFocus = i;
                addressCaret = box.caret();
                addressAllSelected = !box.edit().isEmpty() && box.selectedText().equals(box.edit());
            }
        }
        pagePanel.clear();
        cards.clear();
        nameField = null;
        effectsEntry = null;
        if (page == PAGE_ABOUT_CHROMO && !onChromo()) {
            page = PAGE_PERSONALIZE; // the page about ChromoOS is no other system's
        }
        if (page != PAGE_ABOUT_CHROMO) {
            aboutChromo.leave();
        }
        if (page != PAGE_NETWORK) {
            shareField = null; // leaving the Network page lets go of what was typed there
        }
        if (page != PAGE_ADDRESS) {
            addressFields.clear(); // leaving the Address page lets go of what was typed there
        }
        // The Address page, the Network page's share names and the System page's names ask once on each visit.
        if (page != PAGE_ADDRESS && page != PAGE_NETWORK && page != PAGE_SYSTEM) {
            addressAsked = false;
        } else if (!addressAsked) {
            addressAsked = true;
            PacketDistributor.sendToServer(new MachineAddressPayload.Request(host));
        }
        // So does the Users page, of a real machine at its own screen: an example's and a face's are only looked at.
        if (page != PAGE_USERS) {
            accessAsked = false;
        } else if (!accessAsked && !example && !OffscreenDesktop.drawingFace()) {
            accessAsked = true;
            PacketDistributor.sendToServer(new RemotePayload.AccessAsk(host));
        }
        if (data == null) {
            return;
        }
        homeEntries.clear();
        switch (page) {
            case PAGE_HOME -> home(px, py, pw, font);
            case PAGE_PERSONALIZE -> personalize(px, py, pw, ph, font);
            case PAGE_SYSTEM -> system(px, py, pw, font);
            case PAGE_NETWORK -> network(px, py, pw, font);
            case PAGE_ADDRESS -> address(px, py, pw, ph, font);
            case PAGE_STORAGE -> storage(px, py, pw, font);
            case PAGE_DISPLAY -> display(px, py, pw, font);
            case PAGE_PROGRAMS -> programs(px, py, pw, ph, font);
            case PAGE_SOUND -> sound(px, py, pw, font);
            case PAGE_EFFECTS -> effects(px, py, pw, ph, font);
            case PAGE_ABOUT_CHROMO -> aboutChromo.build(pagePanel, px, py, pw);
            default -> users(px, py, pw, font);
        }
    }

    /** The system's effects page, built from its definition; back to the first page for a system that has none. */
    private void effects(final int x, final int y, final int w, final int h, final Font font) {
        final EffectsPages.Page def = effectsDef();
        if (def == null) {
            page = PAGE_PERSONALIZE;
            return;
        }
        effectsPage.build(pagePanel, def, x, y, w, h, font, data.effects());
    }

    /** The effects page of the desktop this window is on, or null for a system with nothing to switch. */
    @Nullable
    private static EffectsPages.Page effectsDef() {
        final DesktopState desktop = DesktopScreen.current();
        return desktop == null ? null : EffectsPages.of(desktop.panelStyle(), desktop.periodPanel());
    }

    /**
     * The button that opens the system's effects page, at the right of the heading of the page that system kept them
     * on, under the name it gave the place; nothing on any other page, nor on a system with nothing to switch.
     */
    private void effectsEntry(final Panel target, final int pageIndex, final int x, final int y, final int w,
                              final Font font) {
        final EffectsPages.Page def = effectsDef();
        if (def == null || def.parent() != pageIndex) {
            return;
        }
        final String label = GameText.resolve(def.entry());
        final int bw = Math.round(font.width(label) * SMALL) + 10;
        effectsEntry = target.add(new Button(label, this::openEffects).setLabelScale(SMALL));
        effectsEntry.setBounds(x + w - bw, y - 2, bw, 11);
    }

    /* The effects page, holding what the machine has now: its Cancel goes back to that, and to nothing else. */
    private void openEffects() {
        effectsPage.open(data == null ? DesktopEffects.ALL_ON : data.effects());
        page = PAGE_EFFECTS;
    }

    /** Leaves the effects page for the page it was reached from. */
    private void leaveEffects() {
        final EffectsPages.Page def = effectsDef();
        page = def == null ? PAGE_PERSONALIZE : def.parent();
    }

    private Label heading(final TextKey title, final int x, final int y, final int w) {
        return heading(pagePanel, title, x, y, w);
    }

    /* A heading whose words are filled in, such as the specifications named after the system's house. */
    private void heading(final Text title, final int x, final int y, final int w) {
        pagePanel.add(new Label(GameText.resolve(title))).setBounds(x, y, w, 8);
    }

    private Label heading(final Panel target, final TextKey title, final int x, final int y, final int w) {
        final Label label = target.add(new Label(GameText.resolve(title)));
        label.setBounds(x, y, w, 8);
        return label;
    }

    private Label caption(final Text text, final int x, final int y, final int w) {
        return caption(pagePanel, text, x, y, w);
    }

    private Label caption(final Panel target, final Text text, final int x, final int y, final int w) {
        final Label label = target.add(new Label(GameText.resolve(text), Label.Tone.DIM));
        label.setBounds(x, y, w, 8);
        return label;
    }

    private Label caption(final TextKey text, final int x, final int y, final int w) {
        return caption(text.text(), x, y, w);
    }

    private Label caption(final Panel target, final TextKey text, final int x, final int y, final int w) {
        return caption(target, text.text(), x, y, w);
    }

    /**
     * The Personalize page: the wallpaper grid, then the accent/theme/clock/taskbar/appearance rows below it, all
     * placed from {@link SettingsLayout}'s own offsets so the page's geometry is the one that class's own test
     * proves clean at the worst case. The content scrolls, since a growing table of wallpapers can outgrow even
     * the tallest window this app is ever given: a fixed panel would silently clip whatever ran past its bottom.
     */
    private void personalize(final int x, final int top, final int w, final int h, final Font font) {
        final SettingsSnapshotPayload d = data;
        appearanceDarkButton = null;
        // The desktop's own wallpaper first, then every style a player may hang instead.
        final List<String> styles = new ArrayList<>();
        styles.add("");
        for (final IWallpaper offered : WallpaperShelf.offered()) {
            styles.add(offered.id());
        }
        final boolean richSkin = skin.form() != OsSkin.Form.BEVEL;
        // The centred taskbar is Frames 11's alone; its dark theme Frames 10 had first. ChromoOS's shelf is always
        // centred, and on the Exa it is dark whatever was chosen.
        final boolean taskbarRow = skin.form() == OsSkin.Form.FLAT && !onChromo();
        final boolean appearanceRow = skin.hasDarkTheme() && !darkAlready();
        final SettingsLayout.Offsets o = SettingsLayout.of(w, styles.size(), richSkin, taskbarRow, appearanceRow);

        personalizeScroll.clear();
        pagePanel.add(personalizeScroll);
        personalizeScroll.setStep(SettingsLayout.SWATCH_H).setContentHeight(o.contentHeight());
        personalizeScroll.setBounds(x, top, w, h);

        heading(personalizeScroll, SettingsTexts.PERSONALIZE, x, personalizeScroll.contentY(0), w);
        effectsEntry(personalizeScroll, PAGE_PERSONALIZE, x, personalizeScroll.contentY(0),
                w - SettingsLayout.SCROLL_THUMB_SPACE, font);
        caption(personalizeScroll, SettingsTexts.WALLPAPER, x, personalizeScroll.contentY(o.wallpaperCaptionY()), w);
        for (int i = 0; i < styles.size(); i++) {
            final String style = styles.get(i);
            final int sx = x + SettingsLayout.swatchX(i, o.gridColumns());
            final int sy = personalizeScroll.contentY(SettingsLayout.swatchY(o.gridY(), i, o.gridColumns()));
            final Swatch swatch =
                    new Swatch(style, 0, () -> style.equals(d.wallpaper()), () -> set("wallpaper", style));
            personalizeScroll.add(swatch).setBounds(sx, sy, SettingsLayout.SWATCH_W, SettingsLayout.SWATCH_H);
        }

        // Accent and theme only on the richer skins (scales with the OS).
        if (richSkin) {
            caption(personalizeScroll, SettingsTexts.ACCENT, x, personalizeScroll.contentY(o.accentCaptionY()), w);
            // Each swatch offers the colour it shows, which is the one a resource pack gives it.
            final List<Integer> accents = Accents.PALETTE.get().all();
            final int accentY = personalizeScroll.contentY(o.accentY());
            for (int i = 0; i < accents.size(); i++) {
                final int argb = accents.get(i);
                personalizeScroll.add(new Swatch(null, argb, () -> (d.accent() & 0xFFFFFF) == (argb & 0xFFFFFF),
                        () -> set("accent", String.format(Locale.ROOT, "%06X", argb & 0xFFFFFF))))
                        .setBounds(x + i * 18, accentY, 14, 14);
            }
            caption(personalizeScroll, SettingsTexts.THEME, x, personalizeScroll.contentY(o.themeCaptionY()), w);
            int tx = x;
            final int themeY = personalizeScroll.contentY(o.themeY());
            final ThemePreset current = ThemePreset.byId(d.themePreset());
            for (final ThemePreset preset : ThemePreset.values()) {
                final String theme = preset.id();
                final int bw = font.width(theme) + 12;
                personalizeScroll.add(new Button(theme, () -> set("theme", theme)).setPrimary(preset == current))
                        .setBounds(tx, themeY, bw, BTN_H);
                tx += bw + 4;
            }
        }
        caption(personalizeScroll, SettingsTexts.CLOCK, x, personalizeScroll.contentY(o.clockCaptionY()), w);
        toggleButtons(personalizeScroll, x, personalizeScroll.contentY(o.clockY()), font, SettingsTexts.HOUR_24,
                SettingsTexts.HOUR_12, !d.clock12h(), () -> set("clock", "24h"), () -> set("clock", "12h"));

        // Taskbar alignment is a Frames 11 concept, and dark mode came with Frames 10.
        if (taskbarRow) {
            caption(personalizeScroll, SettingsTexts.TASKBAR, x, personalizeScroll.contentY(o.taskbarCaptionY()), w);
            toggleButtons(personalizeScroll, x, personalizeScroll.contentY(o.taskbarY()), font, SettingsTexts.CENTER,
                    SettingsTexts.LEFT, d.taskbarCentered(), () -> set("taskbar", "center"),
                    () -> set("taskbar", "left"));
        }
        if (appearanceRow) {
            caption(personalizeScroll, SettingsTexts.APPEARANCE, x,
                    personalizeScroll.contentY(o.appearanceCaptionY()), w);
            appearanceDarkButton = toggleButtons(personalizeScroll, x, personalizeScroll.contentY(o.appearanceY()),
                    font, SettingsTexts.LIGHT, SettingsTexts.DARK, !d.darkMode(), () -> set("darkmode", "off"),
                    () -> set("darkmode", "on"));
        }
    }

    private void system(final int x, final int top, final int w, final Font font) {
        final SettingsSnapshotPayload d = data;
        int y = top;
        heading(SettingsTexts.SYSTEM, x, y, w);
        effectsEntry(pagePanel, EffectsPages.FROM_SYSTEM, x, y, w, font);
        y += 13;
        caption(SettingsTexts.COMPUTER_NAME, x, y, w);
        y += 10;
        final TextField field = pagePanel.add(new TextField(NAME_MAX)
                .setPlaceholder(GameText.resolve(SettingsTexts.UNNAMED))
                .setOnCommit(name -> set("name", name)));
        field.sync(d.computerName());
        field.setBounds(x, y, Math.min(w, 130), 13);
        nameField = field;
        y += 16;
        // The name the network knows it by, and the rename of both names, as Frames 10's About has its Rename this PC.
        final MachineAddressPayload a = address;
        if (a != null && !a.fqdn().isEmpty()) {
            pagePanel.add(new Label(GameText.resolve(SettingsTexts.FULL_DEVICE_NAME.with(a.fqdn())), Label.Tone.DIM)
                    .setScale(SMALL)).setBounds(x, y, w, 8);
            y += 10;
        }
        final String rename = GameText.resolve(skin.frames() ? SettingsTexts.RENAME_PC : ThisPcTexts.RENAME_TITLE);
        renameButton = pagePanel.add(new Button(rename, this::startRename).setLabelScale(SMALL));
        renameButton.setBounds(x, y, Math.round(font.width(rename) * SMALL) + 12, BTN_H);
        y += BTN_H + 6;
        if (renameWhenReady && a != null) {
            renameWhenReady = false;
            startRename();
        }

        // The machine's facts, under the headings Frames 10's System page gives them.
        final ThisPcPayload.WireMachine m = machine;
        final Text none = ThisPcTexts.NONE.text();
        final boolean carded = skin.form() == OsSkin.Form.FLAT;
        // Frames 7's Control Panel names the groups its own way: System, and the system's edition.
        final boolean seven = skin.form() == OsSkin.Form.AERO;
        final int deviceTop = y;
        heading(seven ? SettingsTexts.SYSTEM : SettingsTexts.DEVICE_SPECS, x, y, w);
        y += 12;
        y = specRow(x, y, w, SettingsTexts.DEVICE_NAME,
                d.computerName().isEmpty() ? SettingsTexts.UNNAMED.text() : Text.literal(d.computerName()));
        y = specRow(x, y, w, SettingsTexts.BOARD, m.boardLabel().isEmpty() ? none : m.boardLabel());
        y = specRow(x, y, w, SettingsTexts.PROCESSOR, SettingsTexts.PROCESSOR_VALUE.with(d.cpuLabel(), d.cpuMhz()));
        if (!d.cpuArch().isEmpty()) {
            y = specRow(x, y, w, SettingsTexts.SYSTEM_TYPE, ThisPcTexts.OS_TYPE_VALUE.with(
                    (m.about().bits64() ? ThisPcTexts.BITS_64 : ThisPcTexts.BITS_32).text(), d.cpuArch()));
        }
        y = specRow(x, y, w, SettingsTexts.INSTALLED_MEMORY,
                d.ramMb() > 0 ? SettingsTexts.MEGABYTES.with(group(d.ramMb())) : none);
        y = specRow(x, y, w, SettingsTexts.GRAPHICS, m.gpuCount() > 0
                ? ThisPcTexts.GRAPHICS_VALUE.with(m.gpuCount(), m.vramMb())
                : d.vramMb() > 0 ? SettingsTexts.VRAM.with(d.vramMb()) : none);
        y = specRow(x, y, w, SettingsTexts.POWER_SUPPLY, m.psuLabel().isEmpty() ? none : m.psuLabel());
        y = specRow(x, y, w, SettingsTexts.PERIPHERALS,
                m.peripherals().isEmpty() ? ThisPcTexts.NONE_LINKED.text() : m.peripherals());
        if (carded) {
            cards.add(new int[] {x - CARD_PAD, deviceTop - CARD_PAD, w + CARD_PAD * 2, y - deviceTop + CARD_PAD});
        }
        y += 6;
        final int systemTop = y;
        final String house = d.osLabel().isEmpty() ? "" : Branding.houseOf(d.osLabel()).name();
        final String named = house.isEmpty() ? GameText.resolve(SettingsTexts.SYSTEM) : house;
        heading(seven ? SettingsTexts.EDITION_HEADING.with(named) : SettingsTexts.SYSTEM_SPECS.with(named), x, y, w);
        y += 12;
        y = specRow(x, y, w, SettingsTexts.EDITION,
                d.osLabel().isEmpty() ? ThisPcTexts.NO_SYSTEM.text() : Text.literal(d.osLabel()));
        y = specRow(x, y, w, SettingsTexts.PLATFORM, Text.literal(d.platform()));
        y = specRow(x, y, w, SettingsTexts.BUILD,
                (m.buildValid() ? ThisPcTexts.COMES_UP : ThisPcTexts.NOT_VALID).text());
        if (carded) {
            cards.add(new int[] {x - CARD_PAD, systemTop - CARD_PAD, w + CARD_PAD * 2, y - systemTop + CARD_PAD});
            y += CARD_PAD;
        }
        if (skin.form() == OsSkin.Form.AERO) {
            y = experience(x, y, w, d.experience());
        }
        // Restart into the firmware setup (the boot manager): the way to reach it once an OS is installed.
        final IHostAddress monitor = monitorPos;
        if (monitor != null) {
            y += 4;
            final String label = GameText.resolve(SettingsTexts.RESTART_TO_FIRMWARE);
            pagePanel.add(new Button(label, () -> PacketDistributor.sendToServer(new RequestFirmwarePayload(host, monitor))))
                    .setBounds(x, y, font.width(label) + 12, BTN_H);
        }
    }

    /**
     * The Address page, as every system's own network settings show it (computers/docs/design/internet.md): the name
     * the computer is known by, its IPv4 address from the Mainframe or fixed by hand, with the gateway and DNS server
     * beside it, then its IPv6 address, which the computer makes itself.
     */
    private void address(final int x, final int top, final int w, final int ph, final Font font) {
        int y = top;
        addressSource = null;
        addressApply = null;
        heading(SettingsTexts.ADDRESS, x, y, w);
        y += 13;
        final MachineAddressPayload a = address;
        if (a == null) {
            caption(SettingsTexts.LOADING, x, y, w);
            return;
        }
        if (a.ipv4().isEmpty()) {
            caption(SettingsTexts.NO_ADDRESS, x, y, w);
            return;
        }
        caption(SettingsTexts.KNOWN_AS, x, y, w);
        y += 10;
        // The full name in the accent, as a link reads; in the small font when the page is too narrow for it.
        final Label fqdn = pagePanel.add(new Label(a.fqdn(), Label.Tone.ACCENT));
        if (font.width(a.fqdn()) > w) {
            fqdn.setScale(SMALL);
        }
        fqdn.setBounds(x, y, w, 8);
        y += 12;
        caption(SettingsTexts.IPV4, x, y, w);
        y += 10;
        if (!a.reserved()) {
            final RadioGroup source = pagePanel.add(new RadioGroup(List.of(
                    () -> GameText.resolve(SettingsTexts.FROM_MAINFRAME),
                    () -> GameText.resolve(SettingsTexts.FIXED_ADDRESS)),
                    () -> addressFixed ? 1 : 0, this::chooseAddressSource));
            source.setBounds(x, y, w, source.neededHeight());
            addressSource = source;
            y += source.neededHeight() + 2;
        }
        y = addressBoxes(a, x, y, w, font);
        // The state of the address, or why the one asked for was refused, which takes its place until the next try.
        final String state = !a.notice().isEmpty() ? GameText.resolve(a.notice())
                : GameText.resolve(a.reserved() ? SettingsTexts.RESERVED_LINE.text()
                : a.fixed() ? SettingsTexts.FIXED_LINE.with(a.ipv4()) : renewal(a.renewsInTicks()));
        y += smallLines(font, state, a.notice().isEmpty() ? Label.Tone.DIM : Label.Tone.ACCENT, x, y, w)
                * SMALL_LINE_H + 3;
        final int ipv6Top = y;
        y = addressIpv6(a, x, y, w, font);
        if (a.reserved()) {
            return;
        }
        /*
         * Apply at the page's foot, at the right, as the system's own dialogs have it; in a window too short for that,
         * beside the IPv6 heading, whose line is free at the right, so it is never cut off.
         */
        final String apply = GameText.resolve(SettingsTexts.APPLY);
        final int applyW = font.width(apply) + 12;
        final int foot = top + ph - BTN_H - 2;
        addressApply = pagePanel.add(new Button(apply, this::applyAddress));
        addressApply.setBounds(x + w - applyW, foot >= y + 2 ? foot : ipv6Top - 2, applyW, BTN_H);
    }

    /*
     * The Address page's four boxes, address, prefix, gateway and DNS server: the computer's own while its address is
     * leased, greyed, and the player's while a fixed one is typed. Each name sits beside its box, or above it when the
     * page is too narrow for both. Returns where the page goes on below them.
     */
    private int addressBoxes(final MachineAddressPayload a, final int x, final int top, final int w,
                             final Font font) {
        final List<TextKey> names = List.of(SettingsTexts.IP_ADDRESS, SettingsTexts.PREFIX, SettingsTexts.GATEWAY,
                SettingsTexts.DNS_SERVER);
        final List<String> own = List.of(a.ipv4(), "/" + AddressPlan.PREFIX_LENGTH + "  "
                + AddressPlan.mask(AddressPlan.PREFIX_LENGTH), a.gateway(), a.dns());
        int widest = 0;
        for (final TextKey name : names) {
            widest = Math.max(widest, font.width(GameText.resolve(name)));
        }
        final int labelW = widest + 6;
        final int boxW = w - ADDRESS_INDENT - labelW;
        final boolean beside = boxW >= font.width(own.get(1)) + 8;
        // What was typed survives the rebuild a fresh answer brings, as the share field's does.
        final List<String> shown = new ArrayList<>();
        for (int i = 0; i < names.size(); i++) {
            shown.add(addressFixed && i < addressFields.size() ? addressFields.get(i).edit() : own.get(i));
        }
        addressFields.clear();
        int y = top;
        for (int i = 0; i < names.size(); i++) {
            final TextField box = pagePanel.add(new TextField(ADDRESS_MAX));
            if (beside) {
                caption(names.get(i), x + ADDRESS_INDENT, y + 3, labelW);
                box.setBounds(x + ADDRESS_INDENT + labelW, y, boxW, 13);
            } else {
                caption(names.get(i), x + ADDRESS_INDENT, y, w - ADDRESS_INDENT);
                y += 10;
                box.setBounds(x + ADDRESS_INDENT, y, w - ADDRESS_INDENT, 13);
            }
            box.set(shown.get(i));
            box.setEnabled(addressFixed && !a.reserved());
            if (i == addressFocus && box.focusable()) {
                root.focus(pagePanel);
                pagePanel.focus(box);
                if (addressAllSelected) {
                    box.selectAll();
                } else {
                    box.setCaret(Math.min(addressCaret, shown.get(i).length()));
                }
            }
            addressFields.add(box);
            y += 15;
        }
        return y + 1;
    }

    /* The lease's line: when the Mainframe renews it, at half its length, as a DHCP client renews. */
    private static Text renewal(final long ticks) {
        final long hours = ticks / TICKS_PER_HOUR;
        if (hours >= 48) {
            return SettingsTexts.RENEWS_DAYS.with(hours / 24);
        }
        if (hours >= 24) {
            return SettingsTexts.RENEWS_DAY.text();
        }
        return hours >= 2 ? SettingsTexts.RENEWS_HOURS.with(hours) : SettingsTexts.RENEWS_SOON.text();
    }

    /* The Address page's Apply: the lease again, or the fixed address with what was typed beside it. */
    private void applyAddress() {
        final List<String> typed = new ArrayList<>();
        for (final TextField box : addressFields) {
            typed.add(box.edit());
        }
        while (typed.size() < 4) {
            typed.add("");
        }
        PacketDistributor.sendToServer(new MachineAddressPayload.Set(host, addressFixed, typed.get(0), typed.get(1),
                typed.get(2), typed.get(3)));
    }

    /* Text the page cannot hold on one line, broken into as many small-font lines as it takes; how many it took. */
    private int smallLines(final Font font, final String text, final Label.Tone tone, final int x, final int y,
                           final int w) {
        final List<FormattedText> lines = font.getSplitter().splitLines(text, Math.round(w / SMALL), Style.EMPTY);
        for (int i = 0; i < lines.size(); i++) {
            pagePanel.add(new Label(lines.get(i).getString(), tone).setScale(SMALL))
                    .setBounds(x, y + i * SMALL_LINE_H, w, 8);
        }
        return lines.size();
    }

    /*
     * The Address page's IPv6 part: the address the computer made itself and how it is reached, or that its system
     * has none. Returns where the page goes on below it.
     */
    private int addressIpv6(final MachineAddressPayload a, final int x, final int top, final int w,
                            final Font font) {
        int y = top;
        caption(SettingsTexts.IPV6, x, y, w);
        y += 10;
        if (a.ipv6().isEmpty()) {
            return y + smallLines(font, GameText.resolve(SettingsTexts.NO_IPV6), Label.Tone.DIM, x, y, w)
                    * SMALL_LINE_H;
        }
        pagePanel.add(new Label(a.ipv6())).setBounds(x, y, w, 8);
        y += 10;
        return y + smallLines(font, GameText.resolve(SettingsTexts.IPV6_SELF), Label.Tone.DIM, x, y, w)
                * SMALL_LINE_H;
    }

    /* Rename this computer on its two names: the name people see and the hostname the network knows. */
    private void startRename() {
        final MachineAddressPayload a = address;
        renamer.open(skin.frames(), data == null ? "" : data.computerName(), a == null ? "" : a.hostname(),
                a == null ? "" : a.zone(), a == null ? List.of() : a.taken());
    }

    /*
     * The Address page's choice between the Mainframe's lease and a fixed address: the page is drawn again, the boxes
     * the player's to type in for a fixed one, the computer's own, greyed, for the lease.
     */
    private void chooseAddressSource(final int index) {
        addressFixed = index == 1;
        snapshots++;
    }

    private void network(final int x, final int top, final int w, final Font font) {
        final SettingsSnapshotPayload d = data;
        int y = top;
        heading(SettingsTexts.NETWORK, x, y, w);
        y += 13;
        caption(SettingsTexts.PUBLIC_SHARE, x, y, w);
        y += 11;
        final int permille = d.netshare();
        stepper(x, y, font, GameText.resolve(SettingsTexts.SHARE_AMOUNT.with(
                        String.format(Locale.ROOT, "%.1f", permille / 10.0), permille)),
                () -> set("netshare", Integer.toString(Math.max(0, permille - 50))),
                () -> set("netshare", Integer.toString(Math.min(1000, permille + 50))));
        y += 20;
        pagePanel.add(new ProgressBar(() -> permille / 10)).setBounds(x, y, Math.min(w, 150), 6);
        y += 16;
        caption(SettingsTexts.LINK, x, y, w);
        y += 12;

        /*
         * The folders this computer shares, as the prompt's "config share" lists them: one row each with its
         * mode, a read / write pair to change it and Remove; then a field and two buttons to share another.
         * The page has room for a few rows; past that the prompt is the place to see them all.
         */
        caption(SettingsTexts.SHARED_FOLDERS, x, y, w);
        y += 10;
        shareRowRead.clear();
        shareRowWrite.clear();
        shareRowRemove.clear();
        final List<SettingsSnapshotPayload.ShareRow> shares = d.shares();
        final int shown = Math.min(shares.size(), SHARE_ROWS);
        for (int i = 0; i < shown; i++) {
            final SettingsSnapshotPayload.ShareRow share = shares.get(i);
            /*
             * The page is narrow: the path takes what the three buttons leave, and the mode is the button
             * that is lit (read or write), not a word of its own.
             */
            pagePanel.add(new Label(share.path(), share.writable() ? Label.Tone.ACCENT : Label.Tone.TEXT).setScale(SMALL))
                    .setBounds(x, y + 2, w - 100, 8);
            shareRowRead.add(pagePanel.add(new Button(GameText.resolve(SettingsTexts.READ),
                    () -> set("share", share.path() + " read")).setPrimary(!share.writable()).setLabelScale(SMALL)));
            shareRowRead.get(i).setBounds(x + w - 96, y, 24, SHARE_ROW_H - 1);
            shareRowWrite.add(pagePanel.add(new Button(GameText.resolve(SettingsTexts.WRITE),
                    () -> set("share", share.path() + " write")).setPrimary(share.writable()).setLabelScale(SMALL)));
            shareRowWrite.get(i).setBounds(x + w - 70, y, 28, SHARE_ROW_H - 1);
            shareRowRemove.add(pagePanel.add(new Button(GameText.resolve(SettingsTexts.REMOVE),
                    () -> set("unshare", share.name())).setLabelScale(SMALL)));
            shareRowRemove.get(i).setBounds(x + w - 40, y, 40, SHARE_ROW_H - 1);
            y += SHARE_ROW_H;
        }
        if (shares.size() > shown) {
            caption(SettingsTexts.MORE_SHARES.with(shares.size() - shown), x, y + 2, w);
            y += 10;
        }
        y += 3;
        /*
         * A folder being typed survives the rebuild a fresh snapshot brings: another of this machine's windows can ask
         * for one at any moment, and a page rebuilt under the player's fingers dropped what they had typed.
         */
        final String typed = shareField == null ? "" : shareField.edit();
        final boolean typing = shareTyping;
        final TextField field = pagePanel.add(new TextField(SHARE_PATH_MAX)
                .setPlaceholder(GameText.resolve(SettingsTexts.SHARE_HINT)));
        field.setBounds(x, y, w, 13);
        if (!typed.isEmpty()) {
            field.set(typed);
        }
        if (typing) {
            root.focus(pagePanel);
            pagePanel.focus(field);
        }
        shareField = field;
        y += 17;
        final String readOnly = GameText.resolve(SettingsTexts.SHARE_READ_ONLY);
        final String forWriting = GameText.resolve(SettingsTexts.SHARE_FOR_WRITING);
        final int readW = Math.round(font.width(readOnly) * SMALL) + 10;
        final int writeW = Math.round(font.width(forWriting) * SMALL) + 10;
        shareReadOnly = pagePanel.add(new Button(readOnly, () -> shareTyped("read")).setLabelScale(SMALL));
        shareReadOnly.setBounds(x, y, readW, BTN_H);
        shareForWriting = pagePanel.add(new Button(forWriting, () -> shareTyped("write")).setLabelScale(SMALL));
        shareForWriting.setBounds(x + readW + 4, y, writeW, BTN_H);
        y += BTN_H + 4;
        // Shares are reached by the computer's hostname, which the Address answer carries as its full name's head.
        final String host = address != null && !address.fqdn().isEmpty() ? address.fqdn().split("\\.", 2)[0]
                : d.computerName().isEmpty() ? "computer" : d.computerName().toLowerCase(Locale.ROOT).replace(' ', '-');
        pagePanel.add(new Label(GameText.resolve(SettingsTexts.REACHED_AS.with(host)), Label.Tone.DIM)
                .setScale(SMALL)).setBounds(x, y, w, 8);
        y += 8;
        pagePanel.add(new Label(GameText.resolve(SettingsTexts.CC_REACHES_AS.with(host)), Label.Tone.DIM)
                .setScale(SMALL)).setBounds(x, y, w, 8);
        y += 13;

        caption(SettingsTexts.REMOTE_PROGRAMS, x, y, w);
        y += 10;
        remoteAllowed = d.remoteAllowed();
        final String allowed = GameText.resolve(SettingsTexts.ALLOWED);
        final String refused = GameText.resolve(SettingsTexts.REFUSED);
        final int allowedW = font.width(allowed) + 12;
        remoteAllowedButton = pagePanel.add(new Button(allowed, () -> set("remote", "on"))
                .setPrimary(d.remoteAllowed()));
        remoteAllowedButton.setBounds(x, y, allowedW, BTN_H);
        remoteRefusedButton = pagePanel.add(new Button(refused, () -> set("remote", "off"))
                .setPrimary(!d.remoteAllowed()));
        final int refusedW = font.width(refused) + 12;
        remoteRefusedButton.setBounds(x + allowedW + 4, y, refusedW, BTN_H);
        // On the Frames that have Remote Desktop, the link to System Properties' Remote tab, as their Settings keep.
        final DesktopState desktop = DesktopScreen.current();
        if (desktop != null && REMOTE_DESKTOP_STYLES.contains(desktop.panelStyle())) {
            final String remoteDesktop = GameText.resolve(SettingsTexts.REMOTE_DESKTOP);
            pagePanel.add(new Button(remoteDesktop, SystemPropertiesApp::openOnRemote)).setBounds(
                    x + allowedW + refusedW + 8, y, font.width(remoteDesktop) + 12, BTN_H);
        }
    }

    // what the client tests read and click

    public int page() {
        return page;
    }

    /** How many updates the Mirror has for this computer's programs, as the Programs page marks them. */
    public int updatesShown() {
        return updates.size();
    }

    /** Where the list's row of the page {@code index}, one of the page constants, is; zeros when it lists none. */
    public int[] navCenter(final int index) {
        final int row = navPages().indexOf(index);
        return row < 0 ? new int[] {0, 0} : nav.rowCenter(row);
    }

    /** The shares the Network page shows, each as its path and mode. */
    public List<String> sharesShown() {
        final List<String> out = new ArrayList<>();
        if (data != null) {
            for (final SettingsSnapshotPayload.ShareRow share : data.shares()) {
                out.add(share.path() + " " + (share.writable() ? "write" : "read"));
            }
        }
        return out;
    }

    public boolean remoteAllowedShown() {
        return remoteAllowed;
    }

    public int[] shareFieldCenter() {
        return shareField == null ? new int[] {0, 0} : shareField.center();
    }

    /** The computer's addresses as the Address page last heard them; null before the answer. */
    @Nullable
    public MachineAddressPayload addressShown() {
        return address;
    }

    /** Whether the Users page heard who may use the screen from another computer. */
    public boolean accessKnown() {
        return access != null;
    }

    /** Where the Address page's choice {@code index} is: 0 the Mainframe's lease, 1 a fixed address. */
    public int[] addressChoiceCenter(final int index) {
        final RadioGroup source = addressSource;
        if (page != PAGE_ADDRESS || source == null) {
            return new int[] {0, 0};
        }
        return new int[] {source.x() + RadioGroup.BUTTON / 2, source.y() + index * RadioGroup.ROW + RadioGroup.ROW / 2};
    }

    /** Where the Address page's box {@code index} is: 0 the address, 1 the prefix, 2 the gateway, 3 the DNS server. */
    public int[] addressFieldCenter(final int index) {
        return page != PAGE_ADDRESS || index >= addressFields.size() ? new int[] {0, 0}
                : addressFields.get(index).center();
    }

    /** Where the System page's Rename this PC is, or zeros off that page. */
    public int[] renameButtonCenter() {
        return page != PAGE_SYSTEM || renameButton == null ? new int[] {0, 0} : renameButton.center();
    }

    /** Whether Rename this computer is up. */
    public boolean renaming() {
        return renamer.isOpen();
    }

    public int[] renameHostFieldCenter() {
        return renamer.hostFieldCenter();
    }

    public int[] renameOkCenter() {
        return renamer.okCenter();
    }

    public int[] addressApplyCenter() {
        return page != PAGE_ADDRESS || addressApply == null ? new int[] {0, 0} : addressApply.center();
    }

    public int[] shareReadOnlyCenter() {
        return shareReadOnly == null ? new int[] {0, 0} : shareReadOnly.center();
    }

    public int[] shareForWritingCenter() {
        return shareForWriting == null ? new int[] {0, 0} : shareForWriting.center();
    }

    public int[] shareRowReadCenter(final int row) {
        return row < shareRowRead.size() ? shareRowRead.get(row).center() : new int[] {0, 0};
    }

    public int[] shareRowRemoveCenter(final int row) {
        return row < shareRowRemove.size() ? shareRowRemove.get(row).center() : new int[] {0, 0};
    }

    public int[] remoteRefusedCenter() {
        return remoteRefusedButton == null ? new int[] {0, 0} : remoteRefusedButton.center();
    }

    public int[] remoteAllowedCenter() {
        return remoteAllowedButton == null ? new int[] {0, 0} : remoteAllowedButton.center();
    }

    public int[] testSoundCenter() {
        return testButton == null ? new int[] {0, 0} : testButton.center();
    }

    /** A point inside the Personalize page's own scrolling content, for a client test to aim the wheel at. */
    public int[] personalizeScrollCenter() {
        return personalizeScroll.center();
    }

    /** The flat skin's dark-mode button on the Personalize page, or the origin before it is ever built. */
    public int[] appearanceDarkCenter() {
        return appearanceDarkButton == null ? new int[] {0, 0} : appearanceDarkButton.center();
    }

    /** Whether the dark-mode button lies whole inside the Personalize page's visible area, not clipped by it. */
    public boolean appearanceDarkFullyShown() {
        return appearanceDarkButton != null && appearanceDarkButton.y() >= personalizeScroll.y()
                && appearanceDarkButton.bottom() <= personalizeScroll.bottom();
    }

    /** The button that opens the system's effects page, or the origin while the page showing it is not up. */
    public int[] effectsEntryCenter() {
        return effectsEntry == null ? new int[] {0, 0} : effectsEntry.center();
    }

    /** Where Powerwash's Reset is on ChromoOS's About page, or the origin while it is not shown. */
    public int[] powerwashCenter() {
        return aboutChromo.resetCenter();
    }

    /** Where the button that agrees to Powerwash is, or the origin while nothing is asked. */
    public int[] powerwashAgreeCenter() {
        return aboutChromo.agreeCenter();
    }

    /** Whether the system's effects page is the one up. */
    public boolean effectsOpen() {
        return page == PAGE_EFFECTS;
    }

    /** The control of the effects page's row {@code row}, or the origin when that row has none. */
    public int[] effectsControlCenter(final int row) {
        final UiComponent control = effectsPage.control(row);
        return control == null ? new int[] {0, 0} : control.center();
    }

    /** Where the control of the effects page's row {@code row} stands, as x, y, width and height; zeros for none. */
    public int[] effectsControlBox(final int row) {
        final UiComponent control = effectsPage.control(row);
        return control == null ? new int[] {0, 0, 0, 0}
                : new int[] {control.x(), control.y(), control.width(), control.height()};
    }

    /** The effects page's dialog button {@code index} along its foot, or the origin. */
    public int[] effectsFooterCenter(final int index) {
        final Button button = effectsPage.footerButton(index);
        return button == null ? new int[] {0, 0} : button.center();
    }

    /** The effects page's way back, or the origin on a page whose dialog buttons lead back instead. */
    public int[] effectsBackCenter() {
        final Button button = effectsPage.backButton();
        return button == null ? new int[] {0, 0} : button.center();
    }

    /** The visual effects the window was last told the machine has, or null before the first snapshot. */
    @Nullable
    public DesktopEffects effectsShown() {
        return data == null ? null : data.effects();
    }

    /** The sound the Sound page was last built from, or null before the first snapshot. */
    @Nullable
    public SettingsSnapshotPayload.Sound soundShown() {
        return data == null ? null : data.sound();
    }

    /** Shares the folder typed in the field, {@code mode} being {@code read} or {@code write}; nothing typed, nothing sent. */
    private void shareTyped(final String mode) {
        final String path = shareField == null ? "" : shareField.edit().strip();
        if (!path.isEmpty()) {
            set("share", path + " " + mode);
            shareField.set("");
        }
    }

    private void storage(final int x, final int top, final int w, final Font font) {
        final SettingsSnapshotPayload d = data;
        int y = top;
        heading(SettingsTexts.STORAGE, x, y, w);
        y += 13;
        for (final SettingsSnapshotPayload.DiskUse disk : d.disks()) {
            final String cap = DiskSpec.sizeLabel(disk.capMb());
            pagePanel.add(new Label(GameText.resolve(disk.system() ? SettingsTexts.SYSTEM_DISK.with(disk.label())
                    : disk.label()))).setBounds(x, y, w - font.width(cap) - 4, 8);
            pagePanel.add(new Label(cap, Label.Tone.DIM).setAlign(Label.Align.RIGHT)).setBounds(x, y, w, 8);
            y += 10;
            final int percent = disk.capMb() > 0 ? (int) Math.min(100, 100 * disk.usedMb() / disk.capMb()) : 0;
            pagePanel.add(new ProgressBar(() -> percent)).setBounds(x, y, Math.min(w, 150), 5);
            y += 11;
        }
        if (d.disks().isEmpty()) {
            caption(SettingsTexts.NO_DISKS, x, y, w);
        }
    }

    private void display(final int x, final int top, final int w, final Font font) {
        final SettingsSnapshotPayload d = data;
        int y = top;
        heading(SettingsTexts.DISPLAY, x, y, w);
        effectsEntry(pagePanel, EffectsPages.FROM_DISPLAY, x, y, w, font);
        y += 13;
        caption(SettingsTexts.BRIGHTNESS, x, y, w);
        y += 10;
        final int b = d.brightness();
        stepper(x, y, font, GameText.resolve(SettingsTexts.PERCENT.with(b)),
                () -> set("brightness", Integer.toString(Math.max(0, b - 10))),
                () -> set("brightness", Integer.toString(Math.min(100, b + 10))));
        y += 20;
        /*
         * How big everything on the glass is drawn. Smaller fits more of a program on the screen at
         * the cost of smaller text, which is a choice for the player and the monitor they sit at.
         */
        caption(SettingsTexts.SCALE, x, y, w);
        y += 10;
        final DesktopState shown = DesktopScreen.current();
        final int fallback = shown == null ? ComputerSettings.DEFAULT_SCALE : shown.view().defaultScale();
        final int scale = d.guiScale() <= 0 ? fallback : d.guiScale();
        // The sizes next to it by value, so a size set elsewhere that the list does not hold steps the right way.
        int smaller = SCALES.getLast();
        int larger = SCALES.getFirst();
        for (final int size : SCALES) {
            if (size < scale && size > smaller) {
                smaller = size;
            }
            if (size > scale && size < larger) {
                larger = size;
            }
        }
        final int down = smaller;
        final int up = larger;
        stepper(x, y, font, GameText.resolve(SettingsTexts.PERCENT.with(scale)),
                () -> set("guiscale", Integer.toString(down)),
                () -> set("guiscale", Integer.toString(up)));
        y += 20;
        caption(SettingsTexts.MONITOR, x, y, w);
    }

    /** Opens on {@code index}'s page instead of the first one. */
    public SettingsApp showPage(final int index) {
        if (index >= 0 && index < NAV.size() || index == PAGE_ABOUT_CHROMO) {
            page = index;
            explicitPage = true;
        }
        return this;
    }

    /** Whether this window is on its home, the categories Frames 7 and 10 open on. */
    public boolean onHome() {
        return page == PAGE_HOME;
    }

    /** The home's entry that opens page {@code index}, its centre, or the origin when the home lists none. */
    public int[] homeEntryCenter(final int index) {
        for (final HomeEntry entry : homeEntries) {
            if (entry.titlePage() == index) {
                return new int[] {entry.x() + Math.min(entry.width() / 2, 30), entry.y() + 5};
            }
        }
        return new int[] {0, 0};
    }

    /** Whether the system this window draws for opens its settings on a home: Frames 7 and 10. */
    private boolean hasHome() {
        return skin.form() == OsSkin.Form.AERO || skin.form() == OsSkin.Form.METRO;
    }

    /**
     * The home. Frames 7's Control Panel by category: the heading, and the categories two by two, each its link and
     * its line, the system's own grouping of the machine's eight pages. Frames 10's: its title, and the eight pages
     * themselves in a grid of four by two.
     */
    private void home(final int x, final int top, final int w, final Font font) {
        if (skin.form() == OsSkin.Form.AERO) {
            pagePanel.add(new Label(GameText.resolve(SettingsTexts.ADJUST_SETTINGS))).setBounds(x, top, w, 9);
            final List<HomeEntry> entries = List.of(
                    link("jsc:settings", SettingsTexts.SYSTEM_AND_SECURITY, SettingsTexts.SYSTEM_LINE, PAGE_SYSTEM,
                            PAGE_STORAGE),
                    link("jsc:welcome", SettingsTexts.USER_ACCOUNTS, SettingsTexts.USERS_LINE, PAGE_USERS,
                            PAGE_USERS),
                    link("jsc:network", SettingsTexts.NETWORK_AND_INTERNET, SettingsTexts.NETWORK_LINE, PAGE_NETWORK,
                            PAGE_NETWORK),
                    link("jsc:paint", SettingsTexts.APPEARANCE_AND_PERSONALIZATION, SettingsTexts.APPEARANCE_LINE,
                            PAGE_PERSONALIZE, PAGE_PERSONALIZE),
                    link("jsc:system_monitor", SettingsTexts.HARDWARE_AND_SOUND, SettingsTexts.HARDWARE_LINE,
                            PAGE_SOUND, PAGE_DISPLAY),
                    link("jsc:setup", SettingsTexts.PROGRAMS, SettingsTexts.PROGRAMS_LINE, PAGE_PROGRAMS,
                            PAGE_PROGRAMS),
                    link("jsc:remote_control", SettingsTexts.EASE_OF_ACCESS, SettingsTexts.EASE_LINE, PAGE_EFFECTS,
                            PAGE_EFFECTS));
            // Two columns as Frames 7 lays them out when the window is wide enough for the longest category.
            final int columns = w >= 2 * HOME_COLUMN_W + 6 ? 2 : 1;
            final int colW = (w - (columns - 1) * 6) / columns;
            final int rowH = columns == 2 ? HOME_ROW_H : HOME_ROW_H - 6;
            for (int i = 0; i < entries.size(); i++) {
                final HomeEntry entry = entries.get(i);
                pagePanel.add(entry).setBounds(x + (i % columns) * (colW + 6), top + 14 + (i / columns) * rowH,
                        colW, rowH - 2);
                homeEntries.add(entry);
            }
            return;
        }
        pagePanel.add(new Label(GameText.resolve(SettingsTexts.FRAMES_SETTINGS)).setAlign(Label.Align.CENTER))
                .setBounds(x, top + 2, w, 9);
        final List<HomeEntry> entries = List.of(
                link("jsc:this_pc", SettingsTexts.SYSTEM, SettingsTexts.SYSTEM_ABOUT, PAGE_SYSTEM, PAGE_SYSTEM),
                link("jsc:remote_control", SettingsTexts.DISPLAY, SettingsTexts.DISPLAY_ABOUT, PAGE_DISPLAY,
                        PAGE_DISPLAY),
                link("jsc:generic", SettingsTexts.SOUND, SettingsTexts.SOUND_ABOUT, PAGE_SOUND, PAGE_SOUND),
                link("jsc:network", SettingsTexts.NETWORK, SettingsTexts.NETWORK_ABOUT, PAGE_NETWORK, PAGE_NETWORK),
                link("jsc:paint", SettingsTexts.PERSONALIZE, SettingsTexts.PERSONALIZE_ABOUT, PAGE_PERSONALIZE,
                        PAGE_PERSONALIZE),
                link("jsc:disks", SettingsTexts.STORAGE, SettingsTexts.STORAGE_ABOUT, PAGE_STORAGE, PAGE_STORAGE),
                link("jsc:setup", SettingsTexts.PROGRAMS, SettingsTexts.PROGRAMS_ABOUT, PAGE_PROGRAMS, PAGE_PROGRAMS),
                link("jsc:messenger", SettingsTexts.USERS, SettingsTexts.USERS_ABOUT, PAGE_USERS, PAGE_USERS));
        final int cellW = w / HOME_COLUMNS;
        for (int i = 0; i < entries.size(); i++) {
            final HomeEntry entry = entries.get(i);
            pagePanel.add(entry).setBounds(x + (i % HOME_COLUMNS) * cellW, top + 18 + (i / HOME_COLUMNS) * TILE_H,
                    cellW - 2, TILE_H - 4);
            homeEntries.add(entry);
        }
    }

    /** One way into a page from the home, its icon by program id. */
    private HomeEntry link(final String icon, final TextKey title, final TextKey line, final int titlePage,
                           final int linePage) {
        return new HomeEntry(ResourceLocation.parse(icon), title, line, titlePage, linePage);
    }

    /*
     * The programs installed, each with its Uninstall, and those the Mirror has newer marked as every package manager
     * marks them (computers/docs/design/programs.md): an Update button that installs the new version as the manager's
     * upgrade does, a line under the name saying which, and at the top how many updates there are. The Unix desktops
     * light such a row in their own colour; Frames lists its rows plain.
     */
    private void programs(final int x, final int top, final int w, final int h, final Font font) {
        final SettingsSnapshotPayload d = data;
        int updated = 0;
        for (final String id : d.installed()) {
            updated += updates.containsKey(id) ? 1 : 0;
        }
        // The rows scroll when there are more programs than the window holds.
        programsScroll.clear();
        pagePanel.add(programsScroll);
        programsScroll.setStep(SettingsProgramsLayout.ROW_H)
                .setContentHeight(SettingsProgramsLayout.contentHeight(d.installed().size(), updated));
        // Its edges stand a little off its words: on a desktop drawn smaller they would cut the letters' strokes.
        programsScroll.setBounds(x - 2, top, w + 2, h);
        final Label heading = heading(programsScroll, SettingsTexts.PROGRAMS, x,
                programsScroll.contentY(SettingsProgramsLayout.NAME_Y), w);
        if (!updates.isEmpty()) {
            final TextKey counted = updates.size() == 1 ? SettingsTexts.UPDATES_ONE : SettingsTexts.UPDATES_MANY;
            final String count = GameText.resolve(counted.with(updates.size()));
            final int countX = SettingsProgramsLayout.countX(w, font.width(heading.text()),
                    Math.round(font.width(count) * SettingsProgramsLayout.SMALL));
            programsScroll.add(new Label(count, Label.Tone.ACCENT).setAlign(Label.Align.RIGHT)
                            .setScale(SettingsProgramsLayout.SMALL))
                    .setBounds(x + countX, programsScroll.contentY(SettingsProgramsLayout.NAME_Y), w - countX,
                            SettingsProgramsLayout.LINE_H);
        }
        int y = programsScroll.contentY(SettingsProgramsLayout.HEADING_H);
        if (d.installed().isEmpty()) {
            caption(programsScroll, SettingsTexts.NO_PROGRAMS, x, y, w);
            return;
        }
        final String uninstall = GameText.resolve(SettingsTexts.UNINSTALL);
        final String update = GameText.resolve(SettingsTexts.UPDATE);
        final int uninstallW = SettingsProgramsLayout.buttonWidth(font.width(uninstall));
        final int updateW = SettingsProgramsLayout.buttonWidth(font.width(update));
        final DesktopState desktop = DesktopScreen.current();
        final boolean bands = desktop != null && desktop.panelStyle().unixLike();
        for (final String id : d.installed()) {
            final ResourceLocation rl = ResourceLocation.tryParse(id);
            final ProgramSpec spec = rl == null ? null : OsRegistry.getProgram(rl);
            final String name = spec != null ? spec.displayName() : (id.contains(":") ? id.substring(id.indexOf(':') + 1) : id);
            final UpdatePayloads.Update waiting = updates.get(id);
            final int rowH = SettingsProgramsLayout.rowHeight(waiting != null);
            if (waiting != null && bands) {
                final int pad = SettingsProgramsLayout.BAND_PAD;
                programsScroll.add(new UpdateBand()).setBounds(x - pad, y - pad, w + 2 * pad, rowH);
            }
            programsScroll.add(new Label("- " + name)).setBounds(x, y + SettingsProgramsLayout.NAME_Y,
                    SettingsProgramsLayout.nameRoom(w, uninstallW, updateW, waiting != null),
                    SettingsProgramsLayout.LINE_H);
            // Per-row uninstall: the desktop counterpart of the shell's package removal.
            programsScroll.add(new Button(uninstall, () -> {
                PacketDistributor.sendToServer(new UninstallProgramPayload(host, id));
                // The uninstall lands before these refreshes are processed (same connection, in order).
                PacketDistributor.sendToServer(new RequestSettingsPayload(host));
                PacketDistributor.sendToServer(new UpdatePayloads.Ask(host));
                ActiveDesktop.refreshActive();
            }).setLabelScale(0.85f)).setBounds(x + w - uninstallW, y + SettingsProgramsLayout.BUTTON_Y, uninstallW,
                    SettingsProgramsLayout.BUTTON_H);
            if (waiting != null) {
                programsScroll.add(new Button(update, () -> {
                    // The Mirror answers with what is left to update, and the desktop then reads the new versions.
                    PacketDistributor.sendToServer(new UpdatePayloads.Apply(host, List.of(id)));
                    ActiveDesktop.refreshActive();
                }).setPrimary(true).setLabelScale(0.85f))
                        .setBounds(x + SettingsProgramsLayout.updateX(w, uninstallW, updateW),
                                y + SettingsProgramsLayout.BUTTON_Y, updateW, SettingsProgramsLayout.BUTTON_H);
                final String installed = waiting.installed().isEmpty() ? "-" : waiting.installed();
                programsScroll.add(new Label(GameText.resolve(SettingsTexts.UPDATE_AVAILABLE.with(waiting.available(),
                                installed)), Label.Tone.ACCENT).setScale(SettingsProgramsLayout.SMALL))
                        .setBounds(x + SettingsProgramsLayout.BADGE_X, y + SettingsProgramsLayout.BADGE_Y,
                                w - SettingsProgramsLayout.BADGE_X, SettingsProgramsLayout.LINE_H);
            }
            y += rowH;
        }
    }

    /*
     * The system's sound: its volume and whether it is muted, where it goes, what plays it and the speakers it has,
     * and a button that plays the system's own sound through all of that, for the player to hear the change.
     */
    private void sound(final int x, final int top, final int w, final Font font) {
        final SettingsSnapshotPayload.Sound s = data.sound();
        int y = top;
        heading(SettingsTexts.SOUND, x, y, w);
        y += 13;
        caption(SettingsTexts.VOLUME, x, y, w);
        y += 10;
        final int v = s.volume();
        stepper(x, y, font, GameText.resolve(SettingsTexts.PERCENT.with(v)),
                () -> set("volume", Integer.toString(Math.max(0, v - 10))),
                () -> set("volume", Integer.toString(Math.min(100, v + 10))));
        y += 17;
        pagePanel.add(new ProgressBar(() -> v)).setBounds(x, y, Math.min(w, 150), 5);
        y += 10;
        caption(SettingsTexts.MUTE, x, y, w);
        y += 10;
        toggleButtons(x, y, font, SettingsTexts.ON, SettingsTexts.OFF, s.muted(),
                () -> set("mute", "on"), () -> set("mute", "off"));
        y += 18;
        caption(SettingsTexts.OUTPUT, x, y, w);
        y += 10;
        final SoundOutput chosen = SoundOutput.byId(s.output());
        int bx = x;
        for (final SoundOutput output : SoundOutput.values()) {
            final String label = GameText.resolve(switch (output) {
                case MONITOR -> SettingsTexts.OUTPUT_MONITOR;
                case SPEAKERS -> SettingsTexts.OUTPUT_SPEAKERS;
                case BOTH -> SettingsTexts.OUTPUT_BOTH;
            });
            final int bw = font.width(label) + 12;
            pagePanel.add(new Button(label, () -> set("output", output.id())).setPrimary(output == chosen))
                    .setBounds(bx, y, bw, BTN_H);
            bx += bw + 4;
        }
        y += 18;
        caption(SettingsTexts.SOUND_HARDWARE, x, y, w);
        y += 10;
        pagePanel.add(new Label(s.hardware().isEmpty() ? GameText.resolve(SettingsTexts.NO_SOUND_HARDWARE)
                : GameText.resolve(s.hardware()))).setBounds(x, y, w, 8);
        y += 12;
        caption(SettingsTexts.SPEAKERS, x, y, w);
        y += 10;
        if (s.speakers().isEmpty()) {
            pagePanel.add(new Label(GameText.resolve(SettingsTexts.NO_SPEAKERS), Label.Tone.DIM)).setBounds(x, y, w, 8);
            y += 10;
        }
        for (int i = 0; i < s.speakers().size() && i < SPEAKER_ROWS; i++) {
            final SettingsSnapshotPayload.SpeakerRow speaker = s.speakers().get(i);
            final String name = speaker.name().isEmpty() ? GameText.resolve(SettingsTexts.UNNAMED_SPEAKER)
                    : speaker.name();
            final String side = GameText.resolve(switch (speaker.side()) {
                case LEFT -> SettingsTexts.SIDE_LEFT;
                case RIGHT -> SettingsTexts.SIDE_RIGHT;
                case BOTH -> SettingsTexts.SIDE_BOTH;
            });
            pagePanel.add(new Label(name)).setBounds(x, y, w - font.width(side) - 6, 8);
            pagePanel.add(new Label(side, Label.Tone.DIM).setAlign(Label.Align.RIGHT)).setBounds(x, y, w, 8);
            y += 10;
        }
        if (s.speakers().size() > SPEAKER_ROWS) {
            caption(SettingsTexts.MORE_SPEAKERS.with(s.speakers().size() - SPEAKER_ROWS), x, y, w);
            y += 10;
        }
        y += 3;
        final String test = GameText.resolve(SettingsTexts.TEST);
        testButton = pagePanel.add(new Button(test, () -> PacketDistributor.sendToServer(new TestSoundPayload(host))));
        testButton.setEnabled(s.plays());
        testButton.setBounds(x, y, font.width(test) + 16, BTN_H);
    }

    /**
     * The Users page (computers/docs/design/operating-systems.md): who is at the screen and the accounts the system
     * has, then who may use the screen from another computer, as the computer's Remote settings say, and who does now.
     */
    private void users(final int x, final int top, final int w, final Font font) {
        int y = top;
        heading(SettingsTexts.USERS, x, y, w);
        y += 13;
        final String player = Minecraft.getInstance().player == null ? ""
                : Minecraft.getInstance().player.getGameProfile().getName();
        y = specRow(x, y, w, SettingsTexts.SIGNED_IN, Text.literal(player));
        y = specRow(x, y, w, SettingsTexts.ACCOUNT, Text.literal(ProcessDef.PLAYER));
        // The Quince systems of the classic years had one user and no account above them.
        if (!skin.quince()) {
            y = specRow(x, y, w, SettingsTexts.SYSTEM_ACCOUNT, Text.literal(skin.frames() ? FRAMES_SYSTEM
                    : UNIX_ROOT));
        }
        y += 4;
        caption(SettingsTexts.FROM_OTHERS, x, y, w);
        y += 10;
        final RemotePayload.Access a = access;
        if (a == null) {
            caption(SettingsTexts.LOADING, x, y, w);
            return;
        }
        y += smallLines(font, GameText.resolve(!a.allow() ? SettingsTexts.NOBODY_ELSE.text()
                : a.users().isEmpty() ? SettingsTexts.ANYONE_ELSE.text()
                : SettingsTexts.ONLY_THESE.with(String.join(", ", a.users()))), Label.Tone.TEXT, x, y, w)
                * SMALL_LINE_H;
        if (a.allow() && a.vnc()) {
            y += smallLines(font, GameText.resolve(SettingsTexts.VNC_TOO), Label.Tone.TEXT, x, y, w) * SMALL_LINE_H;
        }
        y += 6;
        caption(SettingsTexts.USING_NOW, x, y, w);
        y += 10;
        if (a.sessions().isEmpty()) {
            y += smallLines(font, GameText.resolve(SettingsTexts.NOBODY_NOW), Label.Tone.DIM, x, y, w) * SMALL_LINE_H;
        }
        for (int i = 0; i < a.sessions().size() && i < SESSION_ROWS; i++) {
            final RemotePayload.SessionLine on = a.sessions().get(i);
            y += smallLines(font, GameText.resolve(SettingsTexts.USING_FROM.with(on.who(), on.from())),
                    Label.Tone.TEXT, x, y, w) * SMALL_LINE_H;
        }
        y += 6;
        whereSet(x, y, w, font);
    }

    /* Where who may use the screen is set: System Properties' Remote tab where the Frames has one, else its file. */
    private void whereSet(final int x, final int y, final int w, final Font font) {
        final DesktopState desktop = DesktopScreen.current();
        if (desktop != null && REMOTE_DESKTOP_STYLES.contains(desktop.panelStyle())) {
            final String remoteDesktop = GameText.resolve(SettingsTexts.REMOTE_DESKTOP);
            pagePanel.add(new Button(remoteDesktop, SystemPropertiesApp::openOnRemote)).setBounds(x, y,
                    font.width(remoteDesktop) + 12, BTN_H);
        } else {
            smallLines(font, GameText.resolve(SettingsTexts.SET_IN.with(skin.frames() ? RemoteAccess.FRAMES_FILE
                    : RemoteAccess.UNIX_FILE)), Label.Tone.DIM, x, y, w);
        }
    }

    // small controls

    /**
     * Frames 7's rating of the machine: its base score, and under it the five scores it is the lowest of, in two
     * columns of small text.
     */
    private int experience(final int x, final int top, final int w, final ExperienceIndex index) {
        final int y = specRow(x, top, w, SettingsTexts.RATING, Text.literal(ExperienceIndex.shown(index.base())));
        final TextKey[] names = {SettingsTexts.PROCESSOR_SCORE, SettingsTexts.MEMORY_SCORE, SettingsTexts.DISK_SCORE,
                SettingsTexts.GRAPHICS_SCORE, SettingsTexts.GAMING_SCORE};
        final int[] scores = {index.processor(), index.memory(), index.disk(), index.graphics(), index.gaming()};
        final int column = w / 2;
        for (int i = 0; i < names.length; i++) {
            pagePanel.add(new Label(GameText.resolve(names[i].with(ExperienceIndex.shown(scores[i]))), Label.Tone.DIM)
                    .setScale(Texts.SMALL)).setBounds(x + i / SCORE_ROWS * column, y + i % SCORE_ROWS * SCORE_PITCH,
                    column - 4, SCORE_PITCH - 1);
        }
        return y + SCORE_ROWS * SCORE_PITCH + 3;
    }

    private int specRow(final int x, final int y, final int w, final TextKey label, final Text value) {
        pagePanel.add(new Label(GameText.resolve(label), Label.Tone.DIM)).setBounds(x, y, w / 2, 8);
        pagePanel.add(new Label(GameText.resolve(value)).setAlign(Label.Align.RIGHT)).setBounds(x + w / 2, y,
                w - w / 2, 8);
        return y + 11;
    }

    /** Two buttons of which one is lit: the setting's two states. */
    private void toggleButtons(final int x, final int y, final Font font, final TextKey aKey, final TextKey bKey,
                               final boolean aOn, final Runnable onA, final Runnable onB) {
        toggleButtons(pagePanel, x, y, font, aKey, bKey, aOn, onA, onB);
    }

    /** @return the second button, for the rare caller a client test needs to find afterwards */
    private Button toggleButtons(final Panel target, final int x, final int y, final Font font, final TextKey aKey,
                                 final TextKey bKey, final boolean aOn, final Runnable onA, final Runnable onB) {
        final String a = GameText.resolve(aKey);
        final String b = GameText.resolve(bKey);
        final int aw = font.width(a) + 12;
        final int bw = font.width(b) + 12;
        target.add(new Button(a, onA).setPrimary(aOn)).setBounds(x, y, aw, BTN_H);
        final Button bButton = target.add(new Button(b, onB).setPrimary(!aOn));
        bButton.setBounds(x + aw + 4, y, bw, BTN_H);
        return bButton;
    }

    /** A value between a minus and a plus button. */
    private void stepper(final int x, final int y, final Font font, final String value, final Runnable dec, final Runnable inc) {
        pagePanel.add(new Button("-", dec)).setBounds(x, y, 15, BTN_H);
        final int valueW = Math.max(38, font.width(value) + 6);
        pagePanel.add(new Label(value)).setBounds(x + 21, y + 3, valueW, 8);
        pagePanel.add(new Button("+", inc)).setBounds(x + 21 + valueW, y, 15, BTN_H);
    }

    private static String group(final long n) {
        return String.format(Locale.ROOT, "%,d", n);
    }

    // input

    @Override
    public boolean modalActive() {
        return renamer.isOpen();
    }

    @Override
    public void renderModal(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                            final int height, final int mouseX, final int mouseY) {
        renamer.popup().renderIn(g, new UiContext(skin, font, mouseX, mouseY, 0f), x, y, width, height);
        renamer.renderWords(g, font, skin.text(), skin.dim());
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        if (renamer.isOpen()) {
            renamer.popup().mouseClicked(mouseX, mouseY, button);
            return;
        }
        root.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void mouseDragged(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        if (renamer.isOpen()) {
            renamer.popup().mouseDragged(mouseX, mouseY, button);
            return;
        }
        root.mouseDragged(mouseX, mouseY, button);
    }

    @Override
    public void mouseReleased(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        if (renamer.isOpen()) {
            renamer.popup().mouseReleased(mouseX, mouseY, button);
            return;
        }
        root.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(final double delta) {
        if (renamer.isOpen()) {
            return true;
        }
        // Only the Personalize page ever nests a panel that scrolls; every other page ignores the wheel.
        return root.mouseScrolled(lastMouseX, lastMouseY, delta);
    }

    @Override
    public boolean takesTyping() {
        return IDesktopApp.typingIn(renamer.isOpen() ? renamer.popup() : root);
    }

    @Override
    public boolean charTyped(final char c) {
        return renamer.isOpen() ? renamer.popup().charTyped(c) : root.charTyped(c);
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        return renamer.isOpen() ? renamer.popup().keyPressed(key, scanCode, modifiers)
                : root.keyPressed(key, scanCode, modifiers);
    }
}
