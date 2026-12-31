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
import dev.jstech.core.text.CountText;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * A guest's console in a window of the host's desktop (computers/docs/design/virtual-machines.md): what the guest's
 * monitor would show. An Integrity VM guest stops at its EFI Boot Manager, where the arrows choose and Enter boots;
 * a KVM guest goes through its BIOS on its own; both end at the guest's login, past which the console is the guest's
 * own shell, with its files, its programs and its editors. The Power menu starts and stops it, and Ctrl-B gives the
 * keyboard back, as the real console's escape does.
 */
@PaletteHolder
@TextHolder
public final class VmConsoleApp implements IMenuedApp {

    private final IHostAddress host;
    private final String guest;
    private final ProgramMenus menus = new ProgramMenus(this, "vm_console").file(CONSOLE, List::of)
            .add(POWER, this::powerLines).help(HELP);
    private final Consumer<VmTablePayload> listener = this::onTable;
    /* The account typed so far at the guest's login. */
    private final StringBuilder account = new StringBuilder();
    private VmTablePayload table;
    /* The guest's shell, once somebody is logged in; null before. */
    @Nullable
    private ShellView shell;
    private boolean wasRunning;
    /* How long the guest had been up when the table last said, which starts over when the guest does. */
    private long wasUp;
    /* Where the guest's start stands: at the boot menu, booting since a tick, at its login or past it. */
    private Stage stage = Stage.MENU;
    private int option;
    private long bootedAt;
    /* When the table was last asked for; it was asked as the console opened. */
    private long askedAt;
    private OsSkin skin = OsSkin.fallback();
    private int lastY;
    private double pointerX;
    private double pointerY;

    /** The longest account name a login takes. */
    private static final int MOST_ACCOUNT = 32;
    private static final int MENU_H = 11;
    private static final int STATUS_H = 11;
    private static final int LINE_H = 9;
    private static final long BOOT_TICKS = 60L;
    private static final long CURSOR_TICKS = 10L;
    private static final long ASK_EVERY_TICKS = 40L;
    private static final String KEY = "jsc:vm_console";
    private static final String INTEGRITY = "Integrity VM";
    /** The console's colours: the guest's screen, its text, the chosen option's bar. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "program/vm_console",
            new Colours(0xFF000000, 0xFFD0D0D0, 0xFFC0C0C0, 0xFF000000));

    private static final TextKey TITLE = TextKey.of("jsc.vm_console.title", "%s: console (%s on %s)");
    private static final TextKey CONSOLE = TextKey.of("jsc.vm_console.console", "Console");
    private static final TextKey POWER = TextKey.of("jsc.vm_console.power", "Power");
    private static final TextKey HELP = TextKey.of("jsc.vm_console.help", "Help");
    private static final TextKey START = TextKey.of("jsc.vm_console.start", "Start");
    private static final TextKey STOP = TextKey.of("jsc.vm_console.stop", "Stop");
    private static final CountText STATUS = new CountText(
            TextKey.of("jsc.vm_console.status.one", "Guest %s: %s VCPU, %s   %s   Ctrl-B gives the keyboard back"),
            TextKey.of("jsc.vm_console.status.many", "Guest %s: %s VCPUs, %s   %s   Ctrl-B gives the keyboard back"));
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
        if (shell != null) {
            shell.setSkin(osSkin);
        }
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mouseX, final int mouseY, final float partialTick) {
        lastY = y;
        pointerX = mouseX;
        pointerY = mouseY;
        final long now = gameTime();
        if (stage == Stage.BOOTING && now - bootedAt >= BOOT_TICKS) {
            stage = Stage.LOGIN;
        }
        // Once a timer runs out, not on every frame of the tick it lands on, nor never when that tick is skipped.
        if (now - askedAt >= ASK_EVERY_TICKS) {
            askedAt = now;
            PacketDistributor.sendToServer(VmCommandPayload.read(host));
        }
        g.fill(x, y, x + width, y + height, skin.windowBg());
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
        } else if (shell != null) {
            shell.setBounds(x + 2, top, width - 4, bottom - top);
            shell.render(g, new UiContext(skin, font, mouseX, mouseY, partialTick));
        } else {
            for (final String line : bootLines(row)) {
                Draw.text(g, font, line, tx, ty, c.ink());
                ty += LINE_H;
            }
        }
        skin.statusBar(g, x, y + height - STATUS_H, width, STATUS_H);
        if (row != null) {
            Draw.text(g, font, Texts.clip(font, GameText.resolve(STATUS.of(row.vcpus(), guest, row.vcpus(),
                    memory(row.memoryMb()), GameText.resolve(row.running() ? RUNNING : STOPPED))), width - 8),
                    x + 4, y + height - STATUS_H + 2, skin.text());
        }
        menus.render(g, new UiContext(skin, font, mouseX, mouseY, partialTick), x, y, width, height);
    }

    @Override
    public ProgramMenus menus() {
        return menus;
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        if (!menus.clicked(mouseX, mouseY, button) && shell != null && mouseY >= lastY + MENU_H) {
            shell.mouseClicked(mouseX, mouseY, button);
        }
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        if (menus.keyPressed(key, scanCode, modifiers)) {
            return true;
        }
        if (key == GLFW.GLFW_KEY_B && (modifiers & GLFW.GLFW_MOD_CONTROL) != 0) {
            ActiveDesktop.requestClose(KEY);
            return true;
        }
        if (shell != null) {
            return shell.keyPressed(key, scanCode, modifiers);
        }
        final VmTablePayload.Row row = row();
        if (row == null || !row.running() || key == GLFW.GLFW_KEY_ESCAPE) {
            return false;
        }
        final boolean enter = key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER;
        switch (stage) {
            case MENU -> {
                if (key == GLFW.GLFW_KEY_UP) {
                    option = Math.max(0, option - 1);
                } else if (key == GLFW.GLFW_KEY_DOWN) {
                    option = Math.min(2, option + 1);
                } else if (enter) {
                    stage = option == 1 ? Stage.EFI : Stage.BOOTING;
                    bootedAt = gameTime();
                }
            }
            case EFI -> {
                // The firmware's own shell runs nothing here, and gives the menu back.
                stage = enter ? Stage.MENU : stage;
            }
            case LOGIN -> {
                if (enter) {
                    login();
                } else if (key == GLFW.GLFW_KEY_BACKSPACE && !account.isEmpty()) {
                    account.setLength(account.length() - 1);
                }
            }
            default -> {
            }
        }
        return true;
    }

    @Override
    public boolean charTyped(final char c) {
        if (shell != null) {
            return shell.charTyped(c);
        }
        final VmTablePayload.Row row = row();
        if (stage != Stage.LOGIN || row == null || !row.running()) {
            return false;
        }
        if (c > ' ' && c != '\u007F' && account.length() < MOST_ACCOUNT) {
            account.append(c);
        }
        return true;
    }

    @Override
    public boolean keyReleased(final int key, final int scanCode, final int modifiers) {
        return shell != null && shell.keyReleased(key, scanCode, modifiers);
    }

    @Override
    public void mouseDragged(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        if (shell != null) {
            shell.mouseDragged(mouseX, mouseY, button);
        }
    }

    @Override
    public void mouseReleased(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        if (shell != null) {
            shell.mouseReleased(mouseX, mouseY, button);
        }
    }

    @Override
    public boolean mouseScrolled(final double delta) {
        return shell != null && shell.mouseScrolled(pointerX, pointerY, delta);
    }

    /** An editor that has the guest's terminal uses Escape for its own modes, as at any other terminal. */
    @Override
    public boolean wantsEscape() {
        return menus.isOpen() || shell != null && (shell.editing() || shell.completing());
    }

    /** Everything the guest's shell has printed so far, empty before somebody is logged in. */
    public String shellText() {
        return shell == null ? "" : shell.scrollbackText();
    }

    @Override
    public boolean takesTyping() {
        return true;
    }

    /** Where the guest stands, who is at its login, and the terminal of the guest's this is a view of. */
    @Override
    public void shares(final SharedFields fields) {
        fields.text("account", this.account::toString, told -> {
            this.account.setLength(0);
            this.account.append(told);
        })
                .one("stage", () -> this.stage, told -> {
                    if (told == Stage.IN) {
                        this.login();
                    } else {
                        this.logout();
                        this.stage = told;
                    }
                }, Stage.values())
                .number("option", () -> this.option, told -> this.option = told)
                .text("shell", () -> this.shell == null ? "" : this.shell.shownState(), told -> {
                    if (this.shell != null) {
                        this.shell.showState(told);
                    }
                });
    }

    @Override
    public void onClosed() {
        VmTables.forget(listener);
        logout();
    }

    private void onTable(final VmTablePayload payload) {
        if (!payload.hostPos().equals(host) || VmTablePayload.ZONES.equals(payload.hypervisor())) {
            return;
        }
        final boolean first = this.table == null;
        this.table = payload;
        final VmTablePayload.Row row = row();
        final boolean running = row != null && row.running();
        final long up = running ? row.upTicks() : 0L;
        if (!running) {
            logout();
        } else if (first && up >= BOOT_TICKS) {
            // Up since before the console was opened: it stands at its login, and does not start over to be looked at.
            stage = Stage.LOGIN;
        } else if (!wasRunning || up < wasUp) {
            // One that has just started, or started over, begins at its firmware: Integrity VM's menu, a KVM's BIOS.
            logout();
            stage = integrity() ? Stage.MENU : Stage.BOOTING;
            option = 0;
            bootedAt = gameTime();
        }
        wasRunning = running;
        wasUp = up;
    }

    /* Somebody is at the guest's login: its shell takes the console, whoever they say they are. */
    private void login() {
        if (account.isEmpty()) {
            return;
        }
        shell = ShellView.ofGuest(host, guest, true).setGround(PALETTE.get().screen());
        shell.setSkin(skin);
        stage = Stage.IN;
    }

    /* The guest's shell lets go of the console, with whatever was typed at the login before it. */
    private void logout() {
        account.setLength(0);
        if (shell != null) {
            shell.release();
            shell = null;
        }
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
    private List<String> bootLines(final VmTablePayload.Row row) {
        if (stage == Stage.EFI) {
            return List.of("EFI Shell version 1.10 [14.62]", "Device mapping table", "  fs0  : Acpi(HWP0002,PNP0A03,0)",
                    "", "Shell> ");
        }
        final boolean up = stage == Stage.LOGIN;
        // A cursor stands where the account is typed, blinking as a console's does.
        final String typed = account + (gameTime() / CURSOR_TICKS % 2 == 0 ? "_" : "");
        if (integrity()) {
            return up ? List.of(GameText.resolve(BOOTING.with(row.system())), "",
                    GameText.resolve(LOGIN.with(guest)) + typed)
                    : List.of(GameText.resolve(BOOTING.with(row.system())));
        }
        return up ? List.of(GameText.resolve(SEABIOS), GameText.resolve(HARD_DISK), "",
                row.system() + " " + guest + " tty1", "", guest + " login: " + typed)
                : List.of(GameText.resolve(SEABIOS), GameText.resolve(HARD_DISK));
    }

    private List<ContextMenu.Item> powerLines() {
        final VmTablePayload.Row row = row();
        return List.of(ProgramMenus.item(START, row != null && !row.running(), () -> power("start", row)),
                ProgramMenus.item(STOP, row != null && row.running(), () -> power("stop", row)));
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
        /** At Integrity VM's EFI Boot Manager. */
        MENU,
        /** At that firmware's own shell. */
        EFI,
        BOOTING,
        LOGIN,
        /** Somebody is logged in, and the console is the guest's shell. */
        IN
    }

    /** The console's colours. */
    public record Colours(int screen, int ink, int bar, int barInk) {
    }
}
