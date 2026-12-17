/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.desktop.VmCommandPayload;
import dev.jstech.computers.operation.payload.desktop.VmTablePayload;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * SAM, PK-UX's System Administration Manager (computers/docs/design/operating-systems.md): its ten areas as icons; a
 * double click opens the area's own program where it has one (Process Management is GlancePlus, Virtual Machines the
 * Integrity VM Manager, Networking the Network Manager) and otherwise tells what the area does and the command that
 * does it at the prompt. The status bar counts the areas and the guests running.
 */
@PaletteHolder
@TextHolder
public final class SamApp implements IDesktopApp {

    private final IHostAddress host;
    private final Consumer<VmTablePayload> listener = this::onTable;
    private int chosen = -1;
    private long clickedAt;
    private int running;
    private Area told;
    private OsSkin skin = OsSkin.fallback();
    private int lastX;
    private int lastY;
    private int lastW;

    private static final int MENU_H = 11;
    private static final int HEAD_H = 11;
    private static final int STATUS_H = 11;
    private static final int CELL_W = 78;
    private static final int CELL_H = 54;
    private static final long DOUBLE_CLICK_MS = 400L;
    /** SAM's icon colours: skin, shirts, metal, board, screen, ink. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "program/sam",
            new Colours(0xFFD8A878, 0xFF3C6EB0, 0xFF4E9A4A, 0xFF9A9AA6, 0xFF3E7A4A, 0xFF3A7ED8, 0xFF3A3A44,
                    0xFFE0A030));

    private static final TextKey TITLE = TextKey.of("jsc.sam.title", "System Administration Manager");
    private static final TextKey FILE = TextKey.of("jsc.sam.file", "File");
    private static final TextKey VIEW = TextKey.of("jsc.sam.view", "View");
    private static final TextKey OPTIONS = TextKey.of("jsc.sam.options", "Options");
    private static final TextKey ACTIONS = TextKey.of("jsc.sam.actions", "Actions");
    private static final TextKey HELP = TextKey.of("jsc.sam.help", "Help");
    private static final TextKey AREAS = TextKey.of("jsc.sam.areas", "SAM Areas");
    private static final TextKey STATUS = TextKey.of("jsc.sam.status",
            "10 areas   Virtual Machines: %s guests running");
    private static final TextKey ACCOUNTS = TextKey.of("jsc.sam.accounts", "Accounts for Users and Groups");
    private static final TextKey DISKS = TextKey.of("jsc.sam.disks", "Disks and File Systems");
    private static final TextKey KERNEL = TextKey.of("jsc.sam.kernel", "Kernel Configuration");
    private static final TextKey NETWORKING = TextKey.of("jsc.sam.networking", "Networking and Communications");
    private static final TextKey PERIPHERALS = TextKey.of("jsc.sam.peripherals", "Peripheral Devices");
    private static final TextKey PRINTERS = TextKey.of("jsc.sam.printers", "Printers and Plotters");
    private static final TextKey PROCESSES = TextKey.of("jsc.sam.processes", "Process Management");
    private static final TextKey ROUTINE = TextKey.of("jsc.sam.routine", "Routine Tasks");
    private static final TextKey SOFTWARE = TextKey.of("jsc.sam.software", "Software Management");
    private static final TextKey VIRTUAL = TextKey.of("jsc.sam.virtual", "Virtual Machines");
    private static final TextKey ACCOUNTS_TOLD = TextKey.of("jsc.sam.accounts_told",
            "The machine's one account is root, which every program runs as here. At the prompt: whoami, id.");
    private static final TextKey DISKS_TOLD = TextKey.of("jsc.sam.disks_told",
            "The disks, their partitions and file systems. At the prompt: bdf for their use, ioscan -fnC disk.");
    private static final TextKey KERNEL_TOLD = TextKey.of("jsc.sam.kernel_told",
            "The kernel's tunables. At the prompt: kctune lists them; uname -a says which kernel runs.");
    private static final TextKey PERIPHERALS_TOLD = TextKey.of("jsc.sam.peripherals_told",
            "The devices cabled to this machine. At the prompt: ioscan lists them.");
    private static final TextKey PRINTERS_TOLD = TextKey.of("jsc.sam.printers_told",
            "The printers cabled to this machine. At the prompt: lpstat -t says how each stands.");
    private static final TextKey ROUTINE_TOLD = TextKey.of("jsc.sam.routine_told",
            "What runs at set times. At the prompt: crontab -l lists it, crontab -e changes it.");
    private static final TextKey SOFTWARE_TOLD = TextKey.of("jsc.sam.software_told",
            "What is installed and what can be. At the prompt: swlist lists it, swinstall installs from a depot.");
    /* The areas in the order the window lays them out: made after the words they tell. */
    private static final List<Area> AREA_ORDER = List.of(Area.values());

    public SamApp(final IHostAddress host) {
        this.host = host;
        VmTables.listen(listener);
        PacketDistributor.sendToServer(VmCommandPayload.read(host));
    }

    @Override
    public String title() {
        return GameText.resolve(TITLE);
    }

    @Override
    public int defaultWidth() {
        return 420;
    }

    @Override
    public int defaultHeight() {
        return 230;
    }

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mouseX, final int mouseY, final float partialTick) {
        lastX = x;
        lastY = y;
        lastW = width;
        g.fill(x, y, x + width, y + height, skin.windowBg());
        int mx = x + 4;
        for (final TextKey menu : List.of(FILE, VIEW, OPTIONS, ACTIONS, HELP)) {
            final String words = GameText.resolve(menu);
            Draw.text(g, font, words, mx, y + 2, skin.text());
            mx += font.width(words) + 10;
        }
        Draw.text(g, font, GameText.resolve(AREAS), x + 4, y + MENU_H + 2, skin.text());
        final int top = y + MENU_H + HEAD_H + 2;
        final int bottom = y + height - STATUS_H;
        skin.field(g, x + 2, top, width - 4, bottom - top - 1, false);
        final int columns = Math.max(1, (width - 8) / CELL_W);
        for (int i = 0; i < AREA_ORDER.size(); i++) {
            final int cx = x + 6 + (i % columns) * CELL_W;
            final int cy = top + 6 + (i / columns) * CELL_H;
            drawArea(g, font, AREA_ORDER.get(i), cx, cy, i == chosen);
        }
        if (told != null) {
            final int ty = bottom - 32;
            skin.panel(g, x + 8, ty, width - 16, 28);
            int ly = ty + 3;
            for (final FormattedCharSequence line : font.split(GameText.component(told.told.text()), width - 26)) {
                Draw.text(g, font, line, x + 12, ly, skin.text());
                ly += 9;
            }
        }
        skin.statusBar(g, x, bottom, width, STATUS_H);
        Draw.text(g, font, GameText.resolve(STATUS.with(running)), x + 4, bottom + 2, skin.text());
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        if (told != null) {
            told = null;
            return;
        }
        final int top = lastY + MENU_H + HEAD_H + 2;
        final int columns = Math.max(1, (lastW - 8) / CELL_W);
        // Floored, so a click left of or above the first icon is no icon, never the first.
        final int col = (int) Math.floor((mouseX - lastX - 6) / CELL_W);
        final int row = (int) Math.floor((mouseY - top - 6) / CELL_H);
        final int index = col >= 0 && col < columns && row >= 0 ? row * columns + col : -1;
        final int was = chosen;
        chosen = index >= 0 && index < AREA_ORDER.size() ? index : -1;
        final long now = Util.getMillis();
        if (chosen >= 0 && chosen == was && now - clickedAt < DOUBLE_CLICK_MS) {
            open(AREA_ORDER.get(chosen));
        }
        clickedAt = now;
    }

    @Override
    public void onClosed() {
        VmTables.forget(listener);
    }

    private void onTable(final VmTablePayload payload) {
        if (!payload.hostPos().equals(host) || VmTablePayload.ZONES.equals(payload.hypervisor())) {
            return;
        }
        int count = 0;
        for (final VmTablePayload.Row row : payload.rows()) {
            count += row.running() ? 1 : 0;
        }
        running = count;
    }

    private void open(final Area area) {
        if (area.program.isEmpty()) {
            told = area;
        } else {
            ActiveDesktop.openProgramById(area.program);
        }
    }

    private void drawArea(final GuiGraphics g, final Font font, final Area area, final int x, final int y,
                          final boolean picked) {
        final Colours c = PALETTE.get();
        final int ix = x + CELL_W / 2 - 10;
        area.icon.draw(g, c, ix, y);
        int ly = y + 24;
        for (final FormattedCharSequence line : font.split(GameText.component(area.name.text()), CELL_W - 6)) {
            final int lw = font.width(line);
            if (picked) {
                g.fill(x + (CELL_W - lw) / 2 - 1, ly - 1, x + (CELL_W + lw) / 2 + 1, ly + 8, skin.listSelect());
            }
            Draw.text(g, font, line, x + (CELL_W - lw) / 2, ly, skin.listRowText(picked));
            ly += 9;
        }
    }

    /* SAM's areas: each its name, the program it opens or nothing, what it tells, and its icon. */
    private enum Area {
        ACCOUNTS_AREA(ACCOUNTS, "", ACCOUNTS_TOLD, Icon.PEOPLE),
        DISKS_AREA(DISKS, "", DISKS_TOLD, Icon.DISK),
        KERNEL_AREA(KERNEL, "", KERNEL_TOLD, Icon.CHIP),
        NETWORKING_AREA(NETWORKING, "network_manager", ACCOUNTS_TOLD, Icon.JACK),
        PERIPHERALS_AREA(PERIPHERALS, "", PERIPHERALS_TOLD, Icon.BOARD),
        PRINTERS_AREA(PRINTERS, "", PRINTERS_TOLD, Icon.PRINTER),
        PROCESSES_AREA(PROCESSES, "glanceplus", ACCOUNTS_TOLD, Icon.CHART),
        ROUTINE_AREA(ROUTINE, "", ROUTINE_TOLD, Icon.CLOCK),
        SOFTWARE_AREA(SOFTWARE, "", SOFTWARE_TOLD, Icon.PACKAGE),
        VIRTUAL_AREA(VIRTUAL, "integrity_vm_manager", ACCOUNTS_TOLD, Icon.MONITOR);

        private final TextKey name;
        private final String program;
        private final TextKey told;
        private final Icon icon;

        Area(final TextKey name, final String program, final TextKey told, final Icon icon) {
            this.name = name;
            this.program = program;
            this.told = told;
            this.icon = icon;
        }
    }

    /* SAM's icons, each a small drawing in the palette's colours. */
    private enum Icon {
        PEOPLE {
            @Override void draw(final GuiGraphics g, final Colours c, final int x, final int y) {
                g.fill(x + 3, y + 2, x + 8, y + 7, c.skinTone());
                g.fill(x + 1, y + 8, x + 10, y + 18, c.shirt());
                g.fill(x + 12, y + 4, x + 17, y + 9, c.skinTone());
                g.fill(x + 10, y + 10, x + 19, y + 18, c.shirtTwo());
            }
        },
        DISK {
            @Override void draw(final GuiGraphics g, final Colours c, final int x, final int y) {
                g.fill(x + 2, y + 1, x + 18, y + 19, c.metal());
                g.fill(x + 6, y + 5, x + 14, y + 13, c.ink());
                g.fill(x + 9, y + 8, x + 11, y + 10, c.metal());
            }
        },
        CHIP {
            @Override void draw(final GuiGraphics g, final Colours c, final int x, final int y) {
                g.fill(x + 3, y + 3, x + 17, y + 17, c.amber());
                g.fill(x + 5, y + 5, x + 15, y + 15, c.metal());
                g.fill(x + 8, y + 8, x + 12, y + 12, c.ink());
            }
        },
        JACK {
            @Override void draw(final GuiGraphics g, final Colours c, final int x, final int y) {
                g.fill(x + 2, y + 2, x + 18, y + 18, c.metal());
                g.fill(x + 5, y + 5, x + 15, y + 15, c.ink());
                g.fill(x + 7, y + 6, x + 13, y + 8, c.amber());
            }
        },
        BOARD {
            @Override void draw(final GuiGraphics g, final Colours c, final int x, final int y) {
                g.fill(x + 1, y + 2, x + 19, y + 18, c.board());
                g.fill(x + 3, y + 4, x + 9, y + 8, c.metal());
                g.fill(x + 12, y + 4, x + 16, y + 6, c.amber());
                g.fill(x + 3, y + 11, x + 17, y + 12, c.ink());
                g.fill(x + 3, y + 14, x + 17, y + 15, c.ink());
            }
        },
        PRINTER {
            @Override void draw(final GuiGraphics g, final Colours c, final int x, final int y) {
                g.fill(x + 2, y + 6, x + 18, y + 16, c.ink());
                g.fill(x + 5, y + 2, x + 15, y + 6, c.metal());
                g.fill(x + 6, y + 11, x + 14, y + 12, c.metal());
            }
        },
        CHART {
            @Override void draw(final GuiGraphics g, final Colours c, final int x, final int y) {
                g.fill(x + 1, y + 1, x + 19, y + 19, c.ink());
                g.fill(x + 3, y + 3, x + 17, y + 17, c.metal());
                g.fill(x + 5, y + 11, x + 7, y + 16, c.shirt());
                g.fill(x + 9, y + 8, x + 11, y + 16, c.shirt());
                g.fill(x + 13, y + 5, x + 15, y + 16, c.shirt());
            }
        },
        CLOCK {
            @Override void draw(final GuiGraphics g, final Colours c, final int x, final int y) {
                g.fill(x + 3, y + 1, x + 17, y + 19, c.ink());
                g.fill(x + 4, y + 2, x + 16, y + 18, c.metal());
                g.fill(x + 9, y + 5, x + 11, y + 11, c.ink());
                g.fill(x + 10, y + 9, x + 14, y + 11, c.ink());
            }
        },
        PACKAGE {
            @Override void draw(final GuiGraphics g, final Colours c, final int x, final int y) {
                g.fill(x + 2, y + 5, x + 18, y + 19, c.shirt());
                g.fill(x + 6, y + 2, x + 14, y + 5, c.metal());
                g.fill(x + 6, y + 10, x + 14, y + 13, c.metal());
            }
        },
        MONITOR {
            @Override void draw(final GuiGraphics g, final Colours c, final int x, final int y) {
                g.fill(x + 1, y + 2, x + 19, y + 14, c.ink());
                g.fill(x + 3, y + 4, x + 17, y + 12, c.screen());
                g.fill(x + 8, y + 14, x + 12, y + 17, c.ink());
                g.fill(x + 5, y + 17, x + 15, y + 18, c.ink());
            }
        };

        abstract void draw(GuiGraphics g, Colours c, int x, int y);
    }

    /** SAM's icon colours. */
    public record Colours(int skinTone, int shirt, int shirtTwo, int metal, int board, int screen, int ink,
                          int amber) {
    }
}
