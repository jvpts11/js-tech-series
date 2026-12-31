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
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.text.CountText;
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
@TextHolder
public final class SamApp implements IMenuedApp {

    private final IHostAddress host;
    private final Consumer<VmTablePayload> listener = this::onTable;
    private int chosen = -1;
    private long clickedAt;
    private int running;
    private Area told;
    private OsSkin skin = OsSkin.fallback();
    private final AppIcons icons = new AppIcons("sam");
    private final ProgramMenus menus = new ProgramMenus(this, "sam").file(FILE, List::of)
            .add(ACTIONS, () -> List.of(ProgramMenus.item(OPEN, this.chosen >= 0,
                    () -> open(AREA_ORDER.get(this.chosen))))).help(HELP);
    private int lastX;
    private int lastY;
    private int lastW;

    private static final int MENU_H = ProgramMenus.HEIGHT;
    private static final int HEAD_H = 11;
    private static final int STATUS_H = 11;
    /* Wide enough for the longest word of an area's name, "Communications", with a little round it. */
    private static final int CELL_W = 84;
    private static final int CELL_H = 54;
    private static final long DOUBLE_CLICK_MS = 400L;
    /* An area's picture, on the top of its cell. */
    private static final int AREA_ICON = 16;

    private static final TextKey TITLE = TextKey.of("jsc.sam.title", "System Administration Manager");
    private static final TextKey FILE = TextKey.of("jsc.sam.file", "File");
    private static final TextKey ACTIONS = TextKey.of("jsc.sam.actions", "Actions");
    private static final TextKey OPEN = TextKey.of("jsc.sam.open", "Open the area");
    private static final TextKey HELP = TextKey.of("jsc.sam.help", "Help");
    private static final TextKey AREAS = TextKey.of("jsc.sam.areas", "SAM Areas");
    private static final CountText STATUS = new CountText(
            TextKey.of("jsc.sam.status.one", "10 areas   Virtual Machines: 1 guest running"),
            TextKey.of("jsc.sam.status", "10 areas   Virtual Machines: %s guests running"));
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
    private static final TextKey NETWORKING_TOLD = TextKey.of("jsc.sam.networking_told",
            "The network this machine is on. At the prompt: ping asks another machine, netstat lists what listens.");
    private static final TextKey PROCESSES_TOLD = TextKey.of("jsc.sam.processes_told",
            "What runs now. At the prompt: ps -ef lists it, kill ends one by its number.");
    private static final TextKey VIRTUAL_TOLD = TextKey.of("jsc.sam.virtual_told",
            "The guests this machine runs. At the prompt: hpvmstatus lists them, hpvmstart starts one.");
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
        return DesktopWindow.windowWidthFor(5 * CELL_W + 12);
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
        Draw.text(g, font, GameText.resolve(STATUS.of(running)), x + 4, bottom + 2, skin.text());
        menus.render(g, new UiContext(skin, font, mouseX, mouseY, partialTick), x, y, width, height);
    }

    @Override
    public ProgramMenus menus() {
        return menus;
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        if (menus.clicked(mouseX, mouseY, button)) {
            return;
        }
        // A click puts away what the last area told and goes on to where it fell, so the next area opens in two.
        told = null;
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
    public void shares(final SharedFields fields) {
        fields.number("chosen", () -> this.chosen, told -> this.chosen = told)
                .one("area", () -> this.told, opened -> this.told = opened, Area.values());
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
        // An area whose program this machine does not have tells of itself, as one with no program does.
        if (area.program.isEmpty() || !ActiveDesktop.launches(JsComputers.MODID + ":" + area.program)) {
            told = area;
        } else {
            ActiveDesktop.openProgramById(area.program);
        }
    }

    private void drawArea(final GuiGraphics g, final Font font, final Area area, final int x, final int y,
                          final boolean picked) {
        icons.draw(g, area.icon.picture, skin.iconSet(), x + (CELL_W - AREA_ICON) / 2, y + 2, AREA_ICON);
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
        NETWORKING_AREA(NETWORKING, "network_manager", NETWORKING_TOLD, Icon.JACK),
        PERIPHERALS_AREA(PERIPHERALS, "", PERIPHERALS_TOLD, Icon.BOARD),
        PRINTERS_AREA(PRINTERS, "", PRINTERS_TOLD, Icon.PRINTER),
        PROCESSES_AREA(PROCESSES, "glanceplus", PROCESSES_TOLD, Icon.CHART),
        ROUTINE_AREA(ROUTINE, "", ROUTINE_TOLD, Icon.CLOCK),
        SOFTWARE_AREA(SOFTWARE, "", SOFTWARE_TOLD, Icon.PACKAGE),
        VIRTUAL_AREA(VIRTUAL, "integrity_vm_manager", VIRTUAL_TOLD, Icon.MONITOR);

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

    /* SAM's area icons, each by its picture (textures/gui/app/sam). */
    private enum Icon {
        PEOPLE("accounts"),
        DISK("disks"),
        CHIP("kernel"),
        JACK("networking"),
        BOARD("peripherals"),
        PRINTER("printers"),
        CHART("processes"),
        CLOCK("routine"),
        PACKAGE("software"),
        MONITOR("virtual");

        private final String picture;

        Icon(final String picture) {
            this.picture = picture;
        }
    }
}
