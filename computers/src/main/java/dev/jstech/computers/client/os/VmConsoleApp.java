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
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * A guest's console in a window of the host's desktop (computers/docs/design/virtual-machines.md): what the guest's
 * monitor would show. An Integrity VM guest stops at its EFI Boot Manager, where the arrows choose and Enter boots;
 * a KVM guest goes through its BIOS on its own; both end at the guest's login. The Power menu starts and stops it,
 * and Ctrl-B gives the keyboard back, as the real console's escape does.
 */
@PaletteHolder
@TextHolder
public final class VmConsoleApp implements IDesktopApp {

    private final IHostAddress host;
    private final String guest;
    private final ContextMenu context = new ContextMenu(100, 11);
    private final Consumer<VmTablePayload> listener = this::onTable;
    private VmTablePayload table;
    private boolean wasRunning;
    /* Where the guest's start stands: at the boot menu, booting since a tick, or at its login. */
    private Stage stage = Stage.MENU;
    private int option;
    private long bootedAt;
    /* When the table was last asked for; it was asked as the console opened. */
    private long askedAt;
    private OsSkin skin = OsSkin.fallback();
    private int lastX;
    private int lastY;
    private int lastW;
    private int lastH;

    private static final int MENU_H = 11;
    private static final int STATUS_H = 11;
    private static final int LINE_H = 9;
    private static final long BOOT_TICKS = 60L;
    private static final long ASK_EVERY_TICKS = 40L;
    private static final String KEY = "jsc:vm_console";
    private static final String INTEGRITY = "Integrity VM";
    /** The console's colours: the guest's screen, its text, the chosen option's bar. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "program/vm_console",
            new Colours(0xFF000000, 0xFFD0D0D0, 0xFFC0C0C0, 0xFF000000));

    private static final TextKey TITLE = TextKey.of("jsc.vm_console.title", "%s: console (%s on %s)");
    private static final TextKey CONSOLE = TextKey.of("jsc.vm_console.console", "Console");
    private static final TextKey POWER = TextKey.of("jsc.vm_console.power", "Power");
    private static final TextKey VIEW = TextKey.of("jsc.vm_console.view", "View");
    private static final TextKey HELP = TextKey.of("jsc.vm_console.help", "Help");
    private static final TextKey START = TextKey.of("jsc.vm_console.start", "Start");
    private static final TextKey STOP = TextKey.of("jsc.vm_console.stop", "Stop");
    private static final TextKey CLOSE = TextKey.of("jsc.vm_console.close", "Close");
    private static final TextKey STATUS = TextKey.of("jsc.vm_console.status",
            "Guest %s: %s VCPUs, %s   %s   Ctrl-B gives the keyboard back");
    private static final TextKey RUNNING = TextKey.of("jsc.vm_console.running", "Running");
    private static final TextKey STOPPED = TextKey.of("jsc.vm_console.stopped", "Off");
    private static final TextKey OFF_LINE = TextKey.of("jsc.vm_console.off_line",
            "%s is off. Power, Start starts it.");
    private static final TextKey GONE_LINE = TextKey.of("jsc.vm_console.gone_line",
            "This server holds no virtual machine named %s.");
    private static final TextKey LOGIN = TextKey.of("jsc.vm_console.login", "%s console login: ");
    private static final TextKey CHOOSE = TextKey.of("jsc.vm_console.choose", "Please select a boot option");
    private static final TextKey KEYS = TextKey.of("jsc.vm_console.keys",
            "Use ^ and v to change option(s). Use Enter to select an option");
    private static final TextKey PRIMARY = TextKey.of("jsc.vm_console.primary", "%s Primary Boot: 0/0/1/0.0x0.0x0");
    private static final TextKey EFI_SHELL = TextKey.of("jsc.vm_console.efi_shell", "EFI Shell [Built-in]");
    private static final TextKey MAINTENANCE = TextKey.of("jsc.vm_console.maintenance",
            "Boot option maintenance menu");
    private static final TextKey BOOTING = TextKey.of("jsc.vm_console.booting", "Booting %s...");
    private static final TextKey SEABIOS = TextKey.of("jsc.vm_console.seabios", "SeaBIOS (version 1.16.3)");
    private static final TextKey HARD_DISK = TextKey.of("jsc.vm_console.hard_disk", "Booting from Hard Disk...");

    public VmConsoleApp(final IHostAddress host) {
        this.host = host;
        this.guest = ProgramArguments.take("vm_console", "");
        VmTables.listen(listener);
        PacketDistributor.sendToServer(VmCommandPayload.read(host));
        this.askedAt = gameTime();
    }

    @Override
    public String title() {
        return GameText.resolve(TITLE.with(guest, table == null ? INTEGRITY : table.hypervisor(),
                table == null ? "" : table.host()));
    }

    @Override
    public int defaultWidth() {
        return 380;
    }

    @Override
    public int defaultHeight() {
        return 220;
    }

    @Override
    public int minWidth() {
        return SMALL_W;
    }

    @Override
    public int minHeight() {
        return SMALL_H;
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
        lastH = height;
        final long now = gameTime();
        // Once a timer runs out, not on every frame of the tick it lands on, nor never when that tick is skipped.
        if (now - askedAt >= ASK_EVERY_TICKS) {
            askedAt = now;
            PacketDistributor.sendToServer(VmCommandPayload.read(host));
        }
        g.fill(x, y, x + width, y + height, skin.windowBg());
        int mx = x + 4;
        for (final TextKey menu : List.of(CONSOLE, POWER, VIEW, HELP)) {
            final String words = GameText.resolve(menu);
            Draw.text(g, font, words, mx, y + 2, skin.text());
            mx += font.width(words) + 10;
        }
        final Colours c = PALETTE.get();
        final int top = y + MENU_H + 1;
        final int bottom = y + height - STATUS_H - 1;
        g.fill(x + 2, top, x + width - 2, bottom, c.screen());
        final VmTablePayload.Row row = row();
        final int tx = x + 8;
        int ty = top + 6;
        if (row == null) {
            final String said = GameText.resolve(table == null ? CHOOSE.text() : GONE_LINE.with(guest));
            Draw.text(g, font, said, tx, ty, c.ink());
        } else if (!row.running()) {
            Draw.text(g, font, GameText.resolve(OFF_LINE.with(guest)), tx, ty, c.ink());
        } else if (stage == Stage.MENU && integrity()) {
            renderBootMenu(g, font, c, tx, ty, row);
        } else {
            for (final String line : bootLines(row, now)) {
                Draw.text(g, font, line, tx, ty, c.ink());
                ty += LINE_H;
            }
        }
        skin.statusBar(g, x, y + height - STATUS_H, width, STATUS_H);
        if (row != null) {
            Draw.text(g, font, Texts.clip(font, GameText.resolve(STATUS.with(guest, row.vcpus(),
                    memory(row.memoryMb()), GameText.resolve(row.running() ? RUNNING : STOPPED))), width - 8),
                    x + 4, y + height - STATUS_H + 2, skin.text());
        }
        if (context.isOpen()) {
            context.render(g, new UiContext(skin, font, mouseX, mouseY, partialTick));
        }
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        if (context.isOpen()) {
            context.mouseClicked(mouseX, mouseY, button);
            return;
        }
        if (mouseY >= lastY + MENU_H) {
            return;
        }
        final Font font = Minecraft.getInstance().font;
        int mx = lastX + 4;
        for (final TextKey menu : List.of(CONSOLE, POWER, VIEW, HELP)) {
            final int w = font.width(GameText.resolve(menu));
            if (mouseX >= mx - 2 && mouseX < mx + w + 4) {
                context.open(menuItems(menu), mx - 2, lastY + MENU_H, lastX, lastY, lastW, lastH);
                return;
            }
            mx += w + 10;
        }
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        if (context.isOpen()) {
            return context.keyPressed(key, scanCode, modifiers);
        }
        if (key == GLFW.GLFW_KEY_B && (modifiers & GLFW.GLFW_MOD_CONTROL) != 0) {
            ActiveDesktop.requestClose(KEY);
            return true;
        }
        if (stage != Stage.MENU || !integrity()) {
            return false;
        }
        if (key == GLFW.GLFW_KEY_UP) {
            option = Math.max(0, option - 1);
        } else if (key == GLFW.GLFW_KEY_DOWN) {
            option = Math.min(2, option + 1);
        } else if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
            stage = option == 1 ? Stage.SHELL : Stage.BOOTING;
            bootedAt = gameTime();
        }
        return true;
    }

    @Override
    public boolean takesTyping() {
        return true;
    }

    @Override
    public void onClosed() {
        VmTables.forget(listener);
    }

    private void onTable(final VmTablePayload payload) {
        if (!payload.hostPos().equals(host) || VmTablePayload.ZONES.equals(payload.hypervisor())) {
            return;
        }
        this.table = payload;
        final VmTablePayload.Row row = row();
        final boolean running = row != null && row.running();
        // A guest that has just started begins at its firmware: Integrity VM's menu, a KVM guest's BIOS.
        if (running && !wasRunning) {
            stage = integrity() ? Stage.MENU : Stage.BOOTING;
            option = 0;
            bootedAt = gameTime();
        }
        wasRunning = running;
    }

    private VmTablePayload.Row row() {
        if (table == null) {
            return null;
        }
        for (final VmTablePayload.Row row : table.rows()) {
            if (row.name().equals(guest)) {
                return row;
            }
        }
        return null;
    }

    private boolean integrity() {
        return table == null || INTEGRITY.equals(table.hypervisor());
    }

    /* Integrity VM's EFI Boot Manager, the chosen option on a light bar. */
    private void renderBootMenu(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                                final VmTablePayload.Row row) {
        Draw.text(g, font, "EFI Boot Manager ver 1.10 [14.62]  VM Firmware ver 4.2", x, y, c.ink());
        Draw.text(g, font, GameText.resolve(CHOOSE), x, y + LINE_H * 2, c.ink());
        final List<String> options = List.of(GameText.resolve(PRIMARY.with(familyOf(row))),
                GameText.resolve(EFI_SHELL), GameText.resolve(MAINTENANCE));
        for (int i = 0; i < options.size(); i++) {
            final int oy = y + LINE_H * (4 + i);
            if (i == option) {
                g.fill(x + 22, oy - 1, x + 26 + font.width(options.get(i)), oy + 8, c.bar());
            }
            Draw.text(g, font, options.get(i), x + 24, oy, i == option ? c.barInk() : c.ink());
        }
        Draw.text(g, font, GameText.resolve(KEYS), x, y + LINE_H * 8, c.ink());
    }

    /* What the guest shows on its way up and once it is up: its firmware's lines, then its login. */
    private List<String> bootLines(final VmTablePayload.Row row, final long now) {
        if (stage == Stage.SHELL) {
            return List.of("EFI Shell version 1.10 [14.62]", "Device mapping table", "  fs0  : Acpi(HWP0002,PNP0A03,0)",
                    "", "Shell> ");
        }
        final boolean up = now - bootedAt >= BOOT_TICKS;
        if (integrity()) {
            return up ? List.of(GameText.resolve(BOOTING.with(row.system())), "",
                    GameText.resolve(LOGIN.with(guest)))
                    : List.of(GameText.resolve(BOOTING.with(row.system())));
        }
        return up ? List.of(GameText.resolve(SEABIOS), GameText.resolve(HARD_DISK), "",
                row.system() + " " + guest + " tty1", "", guest + " login: ")
                : List.of(GameText.resolve(SEABIOS), GameText.resolve(HARD_DISK));
    }

    private List<ContextMenu.Item> menuItems(final TextKey menu) {
        final VmTablePayload.Row row = row();
        if (menu == POWER) {
            return List.of(new ContextMenu.Item(GameText.resolve(START), row != null && !row.running(),
                    () -> power("start", row)), new ContextMenu.Item(GameText.resolve(STOP),
                    row != null && row.running(), () -> power("stop", row)));
        }
        return List.of(new ContextMenu.Item(GameText.resolve(CLOSE), true, () -> ActiveDesktop.requestClose(KEY)));
    }

    private void power(final String verb, final VmTablePayload.Row row) {
        PacketDistributor.sendToServer(new VmCommandPayload(host, verb, guest, "", row.vcpus(), row.memoryMb()));
    }

    private static long gameTime() {
        final Minecraft mc = Minecraft.getInstance();
        return mc.level == null ? 0L : mc.level.getGameTime();
    }

    /* The family word the boot entry names: the system's first word, as "PK-UX" of "PK-UX 11i v2". */
    private static String familyOf(final VmTablePayload.Row row) {
        final int space = row.system().indexOf(' ');
        return space < 0 ? row.system() : row.system().substring(0, space);
    }

    private static String memory(final int mb) {
        return mb % 1_024 == 0 ? mb / 1_024 + " GB" : mb + " MB";
    }

    /* Where a guest's start stands on its console. */
    private enum Stage {
        MENU, BOOTING, SHELL
    }

    /** The console's colours. */
    public record Colours(int screen, int ink, int bar, int barInk) {
    }
}
