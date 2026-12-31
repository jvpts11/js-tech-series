/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.gui.layout.LunaStartLayout;
import dev.jstech.computers.os.PanelStyle;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.ScrollGrips;
import dev.jstech.core.client.gui.component.TypedText;
import dev.jstech.core.client.motion.FadeLayer;
import dev.jstech.core.motion.Motion;
import dev.jstech.core.motion.MotionKinds;
import dev.jstech.core.motion.MotionStyles;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;

/**
 * The launcher a desktop opens from its panel: the Start menu of each Frames edition, what {@link UnixShell} opens on
 * GNOME, KDE Plasma and Cinnamon, and the plain list a period desktop had. Each is drawn and hit-tested by the
 * family it belongs to; this holds what they share: whether it is open, the search typed into it, where it stands
 * and how big it is, and what choosing an entry does. The left button starts the program; the right one opens that
 * program's own menu, the one its icon on the wallpaper has, so a program listed anywhere answers it the same way.
 */
final class StartMenus {

    private final DesktopState desktop;
    /** The plain list a period desktop had. */
    private final PeriodLauncher period;
    /** Frames 95's menu of folders and XP's two columns. */
    private final ClassicStartMenu classic;
    private final LunaStartMenu luna;
    /** Frames 7's two columns in glass, and Frames 10's list and tiles. */
    private final AeroStartMenu aero;
    private final MetroStartMenu metro;
    /** Frames 11's pane over its button, and Frames 12's in the middle of the screen. */
    private final ElevenStart eleven;
    private final AutopilotStart twelve;
    private boolean open;
    /** What has been typed into the launcher's search box; while it is not empty it filters what is listed. */
    private TypedText search = new TypedText(SEARCH_MAX);
    /*
     * Which button chose an entry, and where the cursor was. Every launcher lays its entries out differently and each
     * already does that arithmetic, so rather than a second hit test that would have to match all of them, they say
     * which entry was hit and this decides what to do with it.
     */
    private boolean rightButton;
    private int clickX;
    private int clickY;
    /** How the launcher is coming up: sliding out of the panel or growing, as its system shows one. */
    private Motion motion = Motion.FINISHED;
    /** How far the wheel has turned a launcher's program list that is longer than it has room for, in rows. */
    private int scroll;

    /** The longest search the box takes. */
    private static final int SEARCH_MAX = 24;
    /** The longest thing asked in Frames 12's, where Autopilot is asked too. */
    private static final int ASK_MAX = 120;
    /* What of each launcher's height is not its program list: its margins, header and footer. */
    private static final int PERIOD_FRAME = 8;
    /** How far over the taskbar Frames 11's floats. */
    private static final int W11_FLOAT = 6;
    /** The everyday programs, by the path of their ids, in the order Kickoff's Favorites list them. */
    private static final List<String> EVERYDAY = List.of("fireferret", "files", "command_prompt", "editor", "network",
            "system_monitor", "soundfoundry", "network_manager", "settings");

    StartMenus(final DesktopState desktop) {
        this.desktop = desktop;
        this.period = new PeriodLauncher(desktop);
        this.classic = new ClassicStartMenu(desktop);
        this.luna = new LunaStartMenu(desktop);
        this.aero = new AeroStartMenu(desktop);
        this.metro = new MetroStartMenu(desktop);
        this.eleven = new ElevenStart(desktop);
        this.twelve = new AutopilotStart(desktop);
    }

    /** The pane of the later editions: Frames 11's, or Frames 12's where that is the system. */
    PaneStart<?> pane() {
        return twelve.active() ? twelve : eleven;
    }

    /** Turns the list of programs to a row, as near as it goes. */
    void turnTo(final int row) {
        scroll = Math.max(0, row);
    }

    /** Frames 10's Start, whose tiles the machine keeps. */
    MetroStartMenu metro() {
        return metro;
    }

    /** Frames 7's Start. */
    AeroStartMenu aero() {
        return aero;
    }

    /** Takes the tiles of Frames 10's Start, as the machine keeps them. */
    void takeTiles(final List<String> encoded) {
        metro.takeTiles(encoded);
    }

    /** The cursor moved with the button down over an open launcher: Frames 10's tiles are dragged so. */
    boolean dragged(final double mx, final double my) {
        return open && desktop.panelStyle() == PanelStyle.FRAMES_10 && metro.dragged(mx, my);
    }

    /** The button came up over an open launcher: a tile pressed starts its program, a dragged one is placed. */
    boolean released(final double mx, final double my) {
        return open && desktop.panelStyle() == PanelStyle.FRAMES_10 && metro.released(mx, my);
    }

    /**
     * The wheel over an open launcher: Frames 10 scrolls its own list and Frames 7 its All Programs, and a launcher
     * whose programs are more than it has room for turns its list a row a notch.
     */
    boolean scrolled(final double mx, final double my, final double dy) {
        if (!open) {
            return false;
        }
        if (desktop.panelStyle() == PanelStyle.FRAMES_7) {
            return aero.scrolled(dy);
        }
        if (desktop.panelStyle() == PanelStyle.FRAMES_10 && !desktop.periodPanel() && !desktop.kde4()) {
            return metro.scrolled(mx, my, dy);
        }
        final int[] list = scrollingList();
        if (list == null || list[1] >= list[0]) {
            return false;
        }
        scroll = Math.max(0, Math.min(firstRow(list[0], list[1]) - (int) Math.signum(dy), list[0] - list[1]));
        return true;
    }

    /**
     * How many rows of {@code rowH} a launcher's program list of {@code count} shows, when its other parts take
     * {@code frame} of its height: every program while they fit above the panel, or as many as do.
     */
    int listRows(final int count, final int frame, final int rowH) {
        final int room = (desktop.view().height() - DesktopScreen.TASKBAR_H - frame) / rowH;
        return Math.min(count, Math.max(1, room));
    }

    /** The first row a program list of {@code count} rows shows, {@code shown} at a time: where the wheel left it. */
    int firstRow(final int count, final int shown) {
        return Math.max(0, Math.min(scroll, count - shown));
    }

    /** The rows the period launcher's list shows, as many as there is room for. */
    int periodRows() {
        return listRows(desktop.launcherList().size(), PERIOD_FRAME, PeriodLauncher.ROW_H);
    }

    /**
     * Draws the thumb of a program list that is longer than its launcher has room for, in a strip two wide at
     * {@code x} from {@code y}, {@code h} tall, where the rows it shows stand in the whole list.
     */
    void drawThumb(final GuiGraphics g, final int x, final int y, final int h, final int count, final int shown,
                   final int colour) {
        if (shown >= count) {
            return;
        }
        final int thumb = Math.max(6, h * shown / count);
        final int at = y + (h - thumb) * firstRow(count, shown) / (count - shown);
        g.fill(x, at, x + 2, at + thumb, colour);
        gripped(g, x, y, h, at, thumb, count, shown);
    }

    /** Has a launcher's own bar, two wide, take the list where it is dragged. */
    void gripped(final GuiGraphics g, final float x, final float y, final float h, final float thumbY,
                 final float thumb, final int count, final int shown) {
        ScrollGrips.upright(g, x, y, 2, h, thumbY, thumb, count - shown, to -> scroll = to);
    }

    boolean isOpen() {
        return open;
    }

    /** Whether the launcher is open and still on its way in. */
    boolean moving() {
        return open && !motion.done(DesktopMotion.now());
    }

    /** Opens the launcher, or closes it when it is open; it always opens with an empty search box. */
    void toggle() {
        // GNOME 2 has no launcher of this kind: its Applications menu opens its programs, the Java Desktop's Launch.
        if (desktop.clearlooks()) {
            desktop.transitionPanels().openApplications();
            return;
        }
        if (open) {
            close();
        } else {
            open = true;
            classic.reset();
            luna.reset();
            pane().reset();
            scroll = 0;
            search = new TypedText(twelve.active() ? ASK_MAX : SEARCH_MAX);
            metro.reset();
            desktop.kickoff4().reset();
            desktop.unixShell().menuOpened();
            motion = desktop.motion().start(MotionKinds.MENU_SHOW);
        }
    }

    /** Closes the launcher and clears its search, so it opens fresh next time. */
    void close() {
        open = false;
        classic.reset();
        luna.reset();
        aero.reset();
        scroll = 0;
        search.clear();
    }

    /** What has been typed into the search box, empty when nothing has. */
    String searchText() {
        return search.text();
    }

    /** The search as it is typed, for a menu to draw in its box with the caret and what is selected. */
    TypedText search() {
        return search;
    }

    /** Empties the search box and puts the list back at its top, as another of the menu's lists comes up. */
    void searchAgain() {
        search.clear();
        scroll = 0;
    }

    /** The programs Kickoff's Favorites hold: the everyday ones, of those this machine has. */
    List<Launcher> everyday() {
        final List<Launcher> out = new ArrayList<>();
        for (final String id : EVERYDAY) {
            for (final Launcher l : desktop.launcherList()) {
                if (l.programId().getPath().equals(id)) {
                    out.add(l);
                    break;
                }
            }
        }
        return out;
    }

    /** How many rows {@code count} tiles take, {@code columns} to a row; one at least. */
    static int tileRows(final int count, final int columns) {
        return Math.max(1, (count + columns - 1) / columns);
    }

    /** The programs whose names hold what was typed, or all of them when nothing was. */
    List<Launcher> filtered() {
        final List<Launcher> all = desktop.launcherList();
        final String q = search.text().toLowerCase(Locale.ROOT).trim();
        if (q.isEmpty()) {
            return all;
        }
        final List<Launcher> out = new ArrayList<>();
        for (final Launcher l : all) {
            if (ProgramNames.holds(l, q)) {
                out.add(l);
            }
        }
        // The Task Manager is in no list of the menu, and the Frames' search finds it all the same.
        final Launcher taskManager = desktop.catalogue().taskManager();
        if (taskManager != null && ProgramNames.holds(taskManager, q)) {
            out.add(taskManager);
        }
        return out;
    }

    /** The launcher's width, which each edition decides. */
    int width() {
        if (desktop.periodPanel()) {
            return periodWidth(); // the period launcher is a narrow list, whatever its desktop does today
        }
        if (desktop.kde4()) {
            return Kickoff4Menu.W;
        }
        if (desktop.unixShell().active()) {
            return desktop.unixShell().menuAt()[2];
        }
        return switch (desktop.panelStyle()) {
            case FRAMES_95 -> classic.width();
            case FRAMES_XP -> LunaStartLayout.W;
            case FRAMES_7 -> AeroStartMenu.MENU_W;
            case FRAMES_10 -> MetroStartMenu.MENU_W;
            case FRAMES_11 -> pane().width();
            default -> periodWidth();
        };
    }

    /*
     * The period launcher is as wide as its longest name needs, as the ones it imitates were, never narrower than its
     * usual width: a fixed width let "Disk Defragmenter" run out past its edge.
     */
    private int periodWidth() {
        int longest = 0;
        for (final Launcher launcher : desktop.launcherList()) {
            longest = Math.max(longest, desktop.textFont().width(launcher.label()));
        }
        // The band, the gap before the icons, the icon and its gap, the name, and room for the thumb at the right.
        final int needed = 1 + PeriodLauncher.BAND_W + 4 + 20 + longest + 8;
        return Math.min(desktop.view().width() - 4, Math.max(PeriodLauncher.MENU_W, needed));
    }

    /** The launcher's height, which what it lists decides. */
    int height() {
        if (desktop.unixShell().active()) {
            return desktop.unixShell().menuAt()[3];
        }
        if (desktop.periodPanel()) {
            /*
             * A period launcher is a small program list, not a Plasma menu and not a full-screen overview: it is
             * sized by its own contents, like the classic launcher it is.
             */
            return Math.max(4, periodRows()) * PeriodLauncher.ROW_H + PERIOD_FRAME;
        }
        if (desktop.kde4()) {
            return Kickoff4Menu.H;
        }
        // A list launcher grows with its programs up to the top of the desktop, and its list scrolls past that.
        return switch (desktop.panelStyle()) {
            case FRAMES_7 -> aero.height();
            case FRAMES_10 -> metro.height();
            case FRAMES_95 -> classic.height();
            case FRAMES_XP -> luna.height();
            case FRAMES_11 -> pane().height();
            default -> Math.max(4, periodRows()) * PeriodLauncher.ROW_H + PERIOD_FRAME;
        };
    }

    /** The launcher's left edge: at the corner, except Frames 11's, which opens over its Start button, clamped. */
    int left() {
        final DesktopViewport view = desktop.view();
        if (desktop.panelStyle() == PanelStyle.FRAMES_11 && twelve.active()) {
            return Math.max(0, (view.width() - twelve.width()) / 2);
        }
        if (desktop.panelStyle() == PanelStyle.FRAMES_11) {
            final int w = width();
            final int startCenter = desktop.taskbar().modernStartLeft(view.width()) + DesktopScreen.WIN11_SLOT / 2;
            return Math.max(4, Math.min(view.width() - w - 4, startCenter - w / 2));
        }
        if (desktop.unixShell().active()) {
            return desktop.unixShell().menuAt()[0];
        }
        // XP's, Frames 7's and 10's menus stand flush in the corner, over their Start buttons.
        if (desktop.panelStyle() == PanelStyle.FRAMES_XP || desktop.panelStyle() == PanelStyle.FRAMES_7
                || desktop.panelStyle() == PanelStyle.FRAMES_10) {
            return 0;
        }
        return 4;
    }

    /** The launcher's top edge over a panel whose top is {@code tbY}: flush with it, but floating on Frames 11. */
    int top(final int tbY) {
        if (desktop.panelStyle() == PanelStyle.FRAMES_11) {
            return Math.max(2, tbY - height() - W11_FLOAT); // it floats above the taskbar, but never off the top
        }
        if (desktop.unixShell().active()) {
            return desktop.unixShell().menuAt()[1];
        }
        return tbY - height();
    }

    /** Frames XP's Start menu. */
    LunaStartMenu luna() {
        return luna;
    }

    /** Whether the folders of a Frames' programs stand open beside its menu: XP's All Programs, or 95's Programs. */
    boolean programsOpen() {
        return open && (luna.allOpen() || classic.programsOpen());
    }

    /** Chooses the program at {@code index} in the launcher list. */
    void choose(final int index) {
        final List<Launcher> all = desktop.launcherList();
        if (index >= 0 && index < all.size()) {
            choose(all.get(index));
        }
    }

    /** Chooses a program: the left button starts it, the right one opens its own menu where the click was. */
    void choose(final Launcher launcher) {
        if (rightButton) {
            close();
            // The menu is the icon's, so it is found among the icons; the same launcher stands in both lists.
            desktop.deskMenu().openFor(desktop.deskIcons().indexOf(launcher), clickX, clickY);
            return;
        }
        desktop.opener().run(launcher);
    }

    /**
     * Draws the open launcher over a panel whose top is {@code tbY}. Each edition has its own layout, not just its
     * own palette, and a period desktop had a plain vertical list, not a modern Plasma menu and certainly not the
     * GNOME overview, which belongs to a shell released a decade later.
     */
    void render(final GuiGraphics g, final int tbY) {
        if (!open) {
            return;
        }
        final double now = DesktopMotion.now();
        if (motion.done(now)) {
            renderLauncher(g, tbY);
            return;
        }
        /*
         * Coming up, it slides out from behind the panel, so it is cut off at the panel's edge and seems to rise out
         * of it; or it grows where it stands. Either way it is the whole launcher, drawn moved.
         */
        final DesktopViewport view = desktop.view();
        final boolean onTop = view.panelOnTop();
        if (onTop) {
            Draw.pushScissor(g, 0, view.workAreaTop(), view.width(), view.height());
        } else {
            Draw.pushScissor(g, 0, 0, view.width(), tbY);
        }
        g.pose().pushPose();
        if (motion.is(MotionStyles.SLIDE)) {
            final float away = (float) (motion.offset(now) * height());
            g.pose().translate(0, onTop ? -away : away, 0);
        } else {
            DesktopMotion.pose(g, motion, now, left(), top(tbY), width(), height(), 0, 0, 0, 0);
        }
        // A launcher that fades in (Frames XP's, or one that slides and fades) is laid down as one picture.
        if (motion.fades()) {
            FadeLayer.draw(g, (float) motion.opacity(now), () -> renderLauncher(g, tbY));
        } else {
            renderLauncher(g, tbY);
        }
        g.pose().popPose();
        Draw.popScissor(g);
    }

    /** Draws the launcher of this desktop's family where it rests. */
    private void renderLauncher(final GuiGraphics g, final int tbY) {
        if (desktop.periodPanel()) {
            period.render(g, tbY);
            return;
        }
        if (desktop.kde4()) {
            desktop.kickoff4().render(g, tbY);
            return;
        }
        if (desktop.unixShell().active()) {
            desktop.unixShell().renderMenu(g);
            return;
        }
        switch (desktop.panelStyle()) {
            case FRAMES_95 -> classic.render(g, tbY);
            case FRAMES_XP -> luna.render(g);
            case FRAMES_7 -> aero.render(g, tbY);
            case FRAMES_10 -> metro.render(g, tbY);
            case FRAMES_11 -> pane().render(g, tbY);
            default -> period.render(g, tbY);
        }
    }

    /**
     * A click at a desktop-local point while the launcher is open. Returns whether it landed on the launcher, which
     * acted on it or absorbed it; a click anywhere else closes the launcher and goes on to whatever is under it.
     */
    boolean click(final double mouseX, final double mouseY, final int button, final int tbY) {
        if (!open) {
            return false;
        }
        rightButton = button == 1;
        clickX = (int) mouseX;
        clickY = (int) mouseY;
        final boolean handled = hit(clickX, clickY, tbY);
        rightButton = false;
        if (!handled) {
            close();
        }
        return handled;
    }

    /** A character typed while the launcher is open: its search box takes it, when it has one and there is room. */
    boolean type(final char c) {
        if (open && searchable() && search.type(c)) {
            scroll = 0;
            return true;
        }
        return false;
    }

    /**
     * A key while the launcher is open. Escape closes it; a launcher with a search box takes the keys a field answers
     * to and Enter to start the first result, and swallows every other key, so a window behind it cannot eat the
     * letters and the inventory key cannot close the desktop. The characters themselves arrive separately, as typed.
     */
    boolean keyPressed(final int key, final int modifiers) {
        if (!open) {
            return false;
        }
        if (key == 256) {
            close();
            return true;
        }
        if (!searchable()) {
            return false;
        }
        final String before = search.text();
        if (search.press(key, modifiers)) {
            scroll = before.equals(search.text()) ? scroll : 0;
        } else if ((key == 257 || key == 335) && !search.isEmpty()) {
            // The first of what its list shows, which one that orders what it finds puts first.
            final List<Launcher> hits = desktop.unixShell().active() ? desktop.unixShell().menuListed() : filtered();
            if (!hits.isEmpty()) {
                desktop.opener().run(hits.get(0));
                close();
            } else if (twelve.active()) {
                twelve.ask();
            }
        }
        return true;
    }

    /**
     * The desktop-local x of the middle of the launcher's entry {@code index}, where a test clicks it. Frames XP lays
     * its entries in two columns, so there the column depends on the entry.
     */
    int itemX(final int index) {
        final List<Launcher> all = desktop.launcherList();
        final int[] later = laterPoint(index);
        if (later != null) {
            return later[0];
        }
        return left() + PeriodLauncher.BAND_W + 30;
    }

    /** The desktop-local y of the middle of the launcher's entry {@code index}, where a test clicks it. */
    int itemY(final int index) {
        final int tbY = desktop.view().height() - DesktopScreen.TASKBAR_H;
        final List<Launcher> all = desktop.launcherList();
        final int[] later = laterPoint(index);
        if (later != null) {
            return later[1];
        }
        return tbY - height() + 4 + index * PeriodLauncher.ROW_H + PeriodLauncher.ROW_H / 2;
    }

    /** Whether what is typed is searched for: the later Frames' Starts, Kickoff, Mint's menu and GNOME's overview. */
    private boolean searchable() {
        // A period launcher is a plain list with no search box, even on the desktops whose modern shell has one.
        final PanelStyle style = desktop.panelStyle();
        return style == PanelStyle.FRAMES_11 || style == PanelStyle.FRAMES_7 || style == PanelStyle.FRAMES_10
                || style == PanelStyle.CINNAMON || desktop.kde4()
                || style == PanelStyle.KDE && !desktop.periodPanel()
                || (style == PanelStyle.GNOME && !desktop.periodPanel() && !desktop.clearlooks());
    }

    /**
     * Where each Frames' menu lists entry {@code index}: on 95 and XP its entry, with the folders on the way to it
     * opened; the row of its column on 7; on 10 its row in the list, or its tile when the list has scrolled it away.
     * Null on the other menus, or for no such entry.
     */
    private int[] laterPoint(final int index) {
        final List<Launcher> all = desktop.launcherList();
        if (index < 0 || index >= all.size()) {
            return null;
        }
        final int tbY = desktop.view().height() - DesktopScreen.TASKBAR_H;
        if (desktop.kde4()) {
            return desktop.kickoff4().rowPoint(all.get(index).label(), tbY);
        }
        if (desktop.unixShell().active()) {
            return desktop.unixShell().point("app." + all.get(index).programId());
        }
        return switch (desktop.panelStyle()) {
            case FRAMES_95 -> desktop.periodPanel() ? null : classic.reveal(all.get(index), tbY);
            case FRAMES_XP -> luna.reveal(all.get(index));
            case FRAMES_7 -> aero.pointOf(all.get(index), tbY);
            case FRAMES_11 -> pane().reveal(all.get(index), tbY);
            case FRAMES_10 -> {
                final int[] row = metro.listPoint(all.get(index));
                yield row != null ? row : metro.tilePoint(all.get(index).programId().getPath());
            }
            default -> null;
        };
    }

    /*
     * The program list of a launcher that scrolls it when it is longer than there is room for, as {its rows, the rows
     * shown}; null for a launcher that lays its programs out another way.
     */
    private int[] scrollingList() {
        final int count = desktop.launcherList().size();
        if (desktop.periodPanel()) {
            return new int[] {count, periodRows()};
        }
        if (desktop.kde4()) {
            return desktop.kickoff4().listed();
        }
        if (desktop.unixShell().active()) {
            return desktop.unixShell().menuRows();
        }
        return switch (desktop.panelStyle()) {
            case FRAMES_11 -> pane().rows();
            case FRAMES_95, FRAMES_XP, FRAMES_7, FRAMES_10 -> null;
            default -> new int[] {count, periodRows()};
        };
    }

    /** Hands a click to the launcher of this desktop's family, which knows where its entries are. */
    private boolean hit(final int mx, final int my, final int tbY) {
        if (desktop.periodPanel()) {
            return period.click(mx, my, tbY);
        }
        if (desktop.kde4()) {
            return desktop.kickoff4().click(mx, my, tbY);
        }
        if (desktop.unixShell().active()) {
            return desktop.unixShell().pressMenu(mx, my, rightButton);
        }
        return switch (desktop.panelStyle()) {
            case FRAMES_95 -> classic.click(mx, my, tbY);
            case FRAMES_XP -> luna.click(mx, my);
            case FRAMES_7 -> aero.click(mx, my, tbY);
            case FRAMES_10 -> metro.click(mx, my, rightButton ? 1 : 0, tbY);
            case FRAMES_11 -> pane().click(mx, my);
            default -> period.click(mx, my, tbY);
        };
    }
}
