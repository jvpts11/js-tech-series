/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.operation.payload.MachinePowerPayload;
import dev.jstech.computers.os.PanelStyle;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.Nullable;

/**
 * The quick-link menu a right click on Start opens on Frames 10 and 11: the tools a machine's owner reaches for, in
 * groups, the shell twice (the second elevated), and Shut down or sign out last with its own small menu beside it.
 * Every entry opens what it names on this machine, under the name this desktop gives it.
 */
@PaletteHolder
@TextHolder
final class WinXMenu {

    private final DesktopState desktop;
    private boolean open;
    /* Whether the power entry's own menu stands beside it. */
    private boolean powerOpen;
    /* The menu's left edge and its top, desktop-local. */
    private int x;
    private int y;
    private int w;

    private static final int ROW = 12;
    private static final int RULE = 5;
    private static final int PAD = 7;
    private static final int POWER_W = 64;
    /* The shell both shell entries open, and whose launcher names them. */
    private static final String SHELL_PROGRAM = "command_prompt";

    /** Frames 10's colours, a dark plate on any wallpaper, as the approved picture draws it. */
    private static final Palette<Colours> FRAMES_10 = Palettes.declare(JsComputers.MODID, "panel/winx_frames_10",
            new Colours(0xFF2B2B2B, 0xFFFFFFFF, 0xFFA0A0A0, 0xFF414141, 0xFF3D3D3D, 0xFF4A4A4A));
    /** Frames 11's, a shade bluer. */
    private static final Palette<Colours> FRAMES_11 = Palettes.declare(JsComputers.MODID, "panel/winx_frames_11",
            new Colours(0xFF2C2C2E, 0xFFF3F3F3, 0xFF9C9CA4, 0xFF3D3D42, 0xFF47474D, 0xFF47474D));

    private static final TextKey APPS_AND_FEATURES = TextKey.of("jsc.desktop.winx.apps_and_features",
            "Apps and Features");
    private static final TextKey INSTALLED_APPS = TextKey.of("jsc.desktop.winx.installed_apps", "Installed apps");
    private static final TextKey POWER_OPTIONS = TextKey.of("jsc.desktop.winx.power_options", "Power Options");
    private static final TextKey SYSTEM = TextKey.of("jsc.desktop.winx.system", "System");
    private static final TextKey DEVICE_MANAGER = TextKey.of("jsc.desktop.winx.device_manager", "Device Manager");
    private static final TextKey NETWORK_CONNECTIONS = TextKey.of("jsc.desktop.winx.network_connections",
            "Network Connections");
    private static final TextKey DISK_MANAGEMENT = TextKey.of("jsc.desktop.winx.disk_management", "Disk Management");
    private static final TextKey ADMIN = TextKey.of("jsc.desktop.winx.admin", "%s (Admin)");
    private static final TextKey SETTINGS = TextKey.of("jsc.desktop.winx.settings", "Settings");
    private static final TextKey FILE_EXPLORER = TextKey.of("jsc.desktop.winx.file_explorer", "File Explorer");
    private static final TextKey SEARCH = TextKey.of("jsc.desktop.winx.search", "Search");
    private static final TextKey RUN = TextKey.of("jsc.desktop.winx.run", "Run");
    private static final TextKey SHUT_DOWN_OR_SIGN_OUT = TextKey.of("jsc.desktop.winx.shut_down_or_sign_out",
            "Shut down or sign out");
    private static final TextKey DESKTOP = TextKey.of("jsc.desktop.winx.desktop", "Desktop");
    private static final TextKey SIGN_OUT = TextKey.of("jsc.desktop.winx.sign_out", "Sign out");

    /* The two editions' menus, top to bottom; they differ in the first entry's name and the shell's. */
    private static final List<Entry> ROWS_10 = List.of(Entry.APPS_10, Entry.POWER_OPTIONS, Entry.SYSTEM,
            Entry.DEVICE_MANAGER, Entry.NETWORK_CONNECTIONS, Entry.DISK_MANAGEMENT, Entry.RULE, Entry.SHELL,
            Entry.SHELL_ADMIN, Entry.RULE, Entry.TASK_MANAGER, Entry.SETTINGS, Entry.FILE_EXPLORER, Entry.SEARCH,
            Entry.RUN, Entry.RULE, Entry.POWER, Entry.DESKTOP);
    private static final List<Entry> ROWS_11 = List.of(Entry.APPS_11, Entry.POWER_OPTIONS, Entry.SYSTEM,
            Entry.DEVICE_MANAGER, Entry.NETWORK_CONNECTIONS, Entry.DISK_MANAGEMENT, Entry.RULE, Entry.SHELL,
            Entry.SHELL_ADMIN, Entry.RULE, Entry.TASK_MANAGER, Entry.SETTINGS, Entry.FILE_EXPLORER, Entry.SEARCH,
            Entry.RUN, Entry.RULE, Entry.POWER, Entry.DESKTOP);
    /* The power entry's own menu: what the machine does, each straight to the machine. */
    private static final List<PowerEntry> POWER_ROWS = List.of(
            new PowerEntry(SIGN_OUT, MachinePowerPayload.ACTION_LOG_OFF),
            new PowerEntry(DesktopTexts.SHUT_DOWN, MachinePowerPayload.ACTION_SHUTDOWN),
            new PowerEntry(DesktopTexts.RESTART, MachinePowerPayload.ACTION_RESTART));

    WinXMenu(final DesktopState desktop) {
        this.desktop = desktop;
    }

    boolean isOpen() {
        return open;
    }

    /** Raises the menu with its left edge at {@code atX} and its foot on the taskbar's top, {@code panelY}. */
    void open(final int atX, final int panelY) {
        desktop.start().close();
        open = true;
        powerOpen = false;
        int longest = 0;
        for (final Entry row : rows()) {
            longest = Math.max(longest, desktop.textFont().width(label(row)));
        }
        w = longest + 2 * PAD + 12;
        x = Math.max(0, Math.min(desktop.view().width() - w - POWER_W, atX));
        y = Math.max(0, panelY - height());
    }

    void close() {
        open = false;
        powerOpen = false;
    }

    /** Draws the menu, lighting the entry under the pointer, and the power entry's menu when it is up. */
    void render(final GuiGraphics g, final int hoverX, final int hoverY) {
        if (!open) {
            return;
        }
        final Colours c = colours();
        final List<Entry> rows = rows();
        final int h = height();
        g.fill(x + 3, y + 3, x + w + 3, y + h + 3, DesktopShellPalette.get().powerShade());
        g.fill(x, y, x + w, y + h, c.back());
        Draw.outline(g, x, y, w, h, c.edge());
        int ry = y + 2;
        for (final Entry row : rows) {
            if (row == Entry.RULE) {
                g.fill(x + PAD, ry + RULE / 2, x + w - PAD, ry + RULE / 2 + 1, c.rule());
                ry += RULE;
                continue;
            }
            final boolean lit = hoverX >= x && hoverX < x + w && hoverY >= ry && hoverY < ry + ROW;
            if (lit || row == Entry.POWER && powerOpen) {
                g.fill(x + 1, ry, x + w - 1, ry + ROW, c.hover());
            }
            Draw.text(g, desktop.textFont(), label(row), x + PAD, ry + 2, c.ink());
            if (row == Entry.POWER) {
                arrow(g, x + w - PAD - 3, ry + 3, c.ink());
                if (lit) {
                    powerOpen = true;
                }
                if (powerOpen) {
                    renderPower(g, c, ry, hoverX, hoverY);
                }
            }
            ry += ROW;
        }
    }

    /**
     * The next click while the menu is up: an entry runs, the power entry opens its own menu, anywhere else the menu
     * only closes. Returns whether the menu was up to take it.
     */
    boolean click(final double mouseX, final double mouseY) {
        if (!open) {
            return false;
        }
        final PowerEntry power = powerAt(mouseX, mouseY);
        if (power != null) {
            close();
            desktop.cyclePower(power.action());
            return true;
        }
        final Entry row = rowAt(mouseX, mouseY);
        if (row == Entry.POWER) {
            powerOpen = !powerOpen;
            return true;
        }
        close();
        if (row != null && row.action != null) {
            row.action.accept(desktop);
        }
        return true;
    }

    private List<Entry> rows() {
        return desktop.panelStyle() == PanelStyle.FRAMES_10 ? ROWS_10 : ROWS_11;
    }

    private Colours colours() {
        return desktop.panelStyle() == PanelStyle.FRAMES_10 ? FRAMES_10.get() : FRAMES_11.get();
    }

    /** What an entry reads; the shell's two carry the name this desktop gives its shell. */
    private String label(final Entry row) {
        if (row == Entry.SHELL || row == Entry.SHELL_ADMIN) {
            final String shell = shellName();
            return row == Entry.SHELL ? shell : GameText.resolve(ADMIN.with(shell));
        }
        return row.label == null ? "" : GameText.resolve(row.label);
    }

    private String shellName() {
        for (final Launcher l : desktop.launcherList()) {
            if (l.programId() != null && l.programId().getPath().equals(SHELL_PROGRAM)) {
                return l.label();
            }
        }
        return SHELL_PROGRAM;
    }

    private int height() {
        int h = 4;
        for (final Entry row : rows()) {
            h += row == Entry.RULE ? RULE : ROW;
        }
        return h;
    }

    @Nullable
    private Entry rowAt(final double mx, final double my) {
        if (mx < x || mx >= x + w) {
            return null;
        }
        int ry = y + 2;
        for (final Entry row : rows()) {
            final int rh = row == Entry.RULE ? RULE : ROW;
            if (my >= ry && my < ry + rh) {
                return row == Entry.RULE ? null : row;
            }
            ry += rh;
        }
        return null;
    }

    /* The power entry's menu stands to the right of its row, its top level with the row. */
    private void renderPower(final GuiGraphics g, final Colours c, final int rowY, final int hoverX,
                             final int hoverY) {
        final int px = x + w - 1;
        final int h = POWER_ROWS.size() * ROW + 4;
        final int py = Math.min(rowY, y + height() - h);
        g.fill(px, py, px + POWER_W, py + h, c.back());
        Draw.outline(g, px, py, POWER_W, h, c.edge());
        for (int i = 0; i < POWER_ROWS.size(); i++) {
            final int ry = py + 2 + i * ROW;
            if (hoverX >= px && hoverX < px + POWER_W && hoverY >= ry && hoverY < ry + ROW) {
                g.fill(px + 1, ry, px + POWER_W - 1, ry + ROW, c.hover());
            }
            Draw.text(g, desktop.textFont(), GameText.resolve(POWER_ROWS.get(i).label()), px + PAD, ry + 2,
                    c.ink());
        }
    }

    @Nullable
    private PowerEntry powerAt(final double mx, final double my) {
        if (!powerOpen) {
            return null;
        }
        final int px = x + w - 1;
        final int h = POWER_ROWS.size() * ROW + 4;
        int rowY = y + 2;
        for (final Entry row : rows()) {
            if (row == Entry.POWER) {
                break;
            }
            rowY += row == Entry.RULE ? RULE : ROW;
        }
        final int py = Math.min(rowY, y + height() - h);
        if (mx < px || mx >= px + POWER_W || my < py + 2) {
            return null;
        }
        final int i = (int) ((my - py - 2) / ROW);
        return i >= 0 && i < POWER_ROWS.size() ? POWER_ROWS.get(i) : null;
    }

    /* The small arrow that says an entry has a menu of its own. */
    private static void arrow(final GuiGraphics g, final int ax, final int ay, final int colour) {
        for (int i = 0; i < 3; i++) {
            g.fill(ax + i, ay + i, ax + i + 1, ay + 5 - i, colour);
        }
    }

    /** The menu's entries, each with what it reads and what it opens on this machine. */
    private enum Entry {
        APPS_10(APPS_AND_FEATURES, d -> d.opener().startProgram("settings")),
        APPS_11(INSTALLED_APPS, d -> d.opener().startProgram("settings")),
        POWER_OPTIONS(WinXMenu.POWER_OPTIONS, d -> d.opener().startProgram("settings")),
        SYSTEM(WinXMenu.SYSTEM, d -> d.opener().startProgram("settings")),
        DEVICE_MANAGER(WinXMenu.DEVICE_MANAGER, d -> d.opener().startProgram("device_manager")),
        // A Frames sets its connection on Settings' Address page, so that is what its Network Connections opens.
        NETWORK_CONNECTIONS(WinXMenu.NETWORK_CONNECTIONS, d -> d.opener().openSettingsPage(SettingsApp.PAGE_ADDRESS)),
        DISK_MANAGEMENT(WinXMenu.DISK_MANAGEMENT, d -> d.opener().startProgram("disk_management")),
        SHELL(null, d -> d.opener().startProgram(SHELL_PROGRAM)),
        SHELL_ADMIN(null, d -> d.opener().startProgram(SHELL_PROGRAM)),
        TASK_MANAGER(DesktopTexts.TASK_MANAGER, d -> d.opener().openTaskManager()),
        SETTINGS(WinXMenu.SETTINGS, d -> d.opener().startProgram("settings")),
        FILE_EXPLORER(WinXMenu.FILE_EXPLORER, d -> d.opener().startProgram("files")),
        SEARCH(WinXMenu.SEARCH, d -> d.start().toggle()),
        // There is no Run box on these desktops yet: the prompt runs the same names (diskmgmt.msc, taskmgr).
        RUN(WinXMenu.RUN, d -> d.opener().startProgram(SHELL_PROGRAM)),
        POWER(SHUT_DOWN_OR_SIGN_OUT, null),
        DESKTOP(WinXMenu.DESKTOP, d -> d.wm().showDesktop()),
        RULE(null, null);

        @Nullable
        private final TextKey label;
        @Nullable
        private final Consumer<DesktopState> action;

        Entry(@Nullable final TextKey label, @Nullable final Consumer<DesktopState> action) {
            this.label = label;
            this.action = action;
        }
    }

    /** An entry of the power menu: what it reads and what it asks of the machine. */
    private record PowerEntry(TextKey label, int action) {
    }

    /** The menu's colours, as the palette names them. */
    private record Colours(int back, int ink, int dim, int hover, int edge, int rule) {
    }
}
