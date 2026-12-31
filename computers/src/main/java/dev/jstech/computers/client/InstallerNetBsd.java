/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.os.SharedFields;
import dev.jstech.computers.gui.layout.CrashLayout;
import dev.jstech.computers.gui.layout.InstallerLayout;
import dev.jstech.computers.hardware.IsaSpec;
import dev.jstech.computers.hardware.Isas;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.InstallerActionPayload;
import dev.jstech.computers.os.KernelNames;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.install.InstallPlan;
import dev.jstech.computers.os.install.InstallerFlow;
import dev.jstech.computers.os.install.InstallerPage;
import dev.jstech.core.client.gui.component.TypedText;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextCodecs;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.lwjgl.glfw.GLFW;

/**
 * NetBSD's sysinst on the glass (computers/docs/design/operating-systems.md): the blue screen with its grey box, the
 * menu the arrows move through and Enter picks, the port this one medium found for the machine, then the disks, the
 * machine's name, the sets extracted one by one with their bar, and the way out.
 */
@PaletteHolder
@TextHolder
final class InstallerNetBsd implements IOwnInstallerPage {

    private final Consumer<InstallerActionPayload> send;
    private final IHostAddress host;
    private final IHostAddress monitor;
    /* The machine as its firmware last described it: its processor's instruction set, its name and its processor's. */
    private final Supplier<InstallerMachine> machine;
    private InstallerFlow flow;
    /* The row of the menu the arrows are on. */
    private int selected;
    /* On the disk page: the slot of a disk with a system on it, waiting for Yes before it is erased. */
    private int confirming = InstallerFlow.NO_DISK;
    private final TypedText typing = new TypedText(InstallerFlow.MOST_NAME_LETTERS);
    /* Why the row last picked did nothing: this medium has nothing behind it, or the disk takes no system. */
    private Text refused = Text.EMPTY;

    /** The blue ground, the box's grey, its ink, the bar of the chosen row and the blue it names the machine in. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "installer/netbsd",
            new Colours(0xFF0000A8, 0xFFFFFFFF, 0xFFC0C0C0, 0xFF000000, 0xFF000000, 0xFFFFFFFF, 0xFF0000A8,
                    0xFF808080));

    private static final TextKey INTRO = TextKey.of("jsc.install.netbsd.intro",
            "This medium carries a port for every machine the Flagstaff Foundation builds for: amd64, i386, mac68k,"
                    + " macppc, sparc, sparc64, evbarm and evbarm64.");
    private static final TextKey DETECTED = TextKey.of("jsc.install.netbsd.detected", "Detected: %s (%s, %s).");
    private static final TextKey MENU_INSTALL = TextKey.of("jsc.install.netbsd.menu_install",
            "a: Install NetBSD to hard disk");
    private static final TextKey MENU_UPGRADE = TextKey.of("jsc.install.netbsd.menu_upgrade",
            "b: Upgrade NetBSD on a hard disk");
    private static final TextKey MENU_SETS = TextKey.of("jsc.install.netbsd.menu_sets",
            "c: Re-install sets or install additional sets");
    private static final TextKey MENU_REBOOT = TextKey.of("jsc.install.netbsd.menu_reboot", "d: Reboot the computer");
    private static final TextKey MENU_UTILITY = TextKey.of("jsc.install.netbsd.menu_utility", "e: Utility menu");
    private static final TextKey MENU_CONFIG = TextKey.of("jsc.install.netbsd.menu_config", "f: Config menu");
    private static final TextKey MENU_EXIT = TextKey.of("jsc.install.netbsd.menu_exit", "x: Exit Install System");
    private static final TextKey HINT = TextKey.of("jsc.install.netbsd.hint", "Move with the arrows; Enter picks.");
    private static final TextKey ONLY_INSTALLS = TextKey.of("jsc.install.netbsd.only_installs",
            "This medium only installs: pick a to install, or x to leave.");
    private static final TextKey DISKS = TextKey.of("jsc.install.netbsd.disks",
            "On which disk do you want to install NetBSD?");
    private static final TextKey DISK_ROW = TextKey.of("jsc.install.netbsd.disk_row", "%s: %s (%s MB)%s");
    private static final TextKey DISK_HOLDS = TextKey.of("jsc.install.netbsd.disk_holds", ", holds %s");
    private static final TextKey NO_SPACE = TextKey.of("jsc.install.netbsd.no_space",
            "There is not enough room on %s: NetBSD takes %s MB.");
    private static final TextKey DESTROY = TextKey.of("jsc.install.netbsd.destroy",
            "This will destroy everything on %s, %s with it.");
    private static final TextKey SHALL_WE = TextKey.of("jsc.install.netbsd.shall_we", "Shall we continue?");
    private static final TextKey NO = TextKey.of("jsc.install.netbsd.no", "a: No");
    private static final TextKey YES = TextKey.of("jsc.install.netbsd.yes", "b: Yes");
    private static final TextKey HOSTNAME = TextKey.of("jsc.install.netbsd.hostname",
            "Enter the hostname of this machine:");
    private static final TextKey HOSTNAME_HINT = TextKey.of("jsc.install.netbsd.hostname_hint",
            "Type the name; Enter goes on.");
    private static final TextKey STATUS = TextKey.of("jsc.install.netbsd.status", "Status: Running");
    private static final TextKey COMMAND = TextKey.of("jsc.install.netbsd.command",
            "Command: progress -zf /install/%s tar --chroot -xpf -");
    private static final TextKey DONE_1 = TextKey.of("jsc.install.netbsd.done_1",
            "The installation of NetBSD-10.1 is now complete.");
    private static final TextKey DONE_2 = TextKey.of("jsc.install.netbsd.done_2",
            "The system should boot from the hard disk.");

    /** The box's place on the glass, as sysinst centres it. */
    private static final int BOX_MARGIN_X = 64;
    private static final int BOX_TOP = 48;
    private static final int BOX_PAD = 12;
    private static final int BAR_HEIGHT = 8;
    private static final int CARET_TICKS = 10;
    /* The rows of the main menu that do something, by their place in it. */
    private static final int INSTALL_ROW = 0;
    private static final int REBOOT_ROW = 3;
    private static final int EXIT_ROW = 6;

    InstallerNetBsd(final InstallerFlow flow, final IHostAddress host, final IHostAddress monitor,
                    final Consumer<InstallerActionPayload> send, final Supplier<InstallerMachine> machine) {
        this.send = send;
        this.host = host;
        this.monitor = monitor;
        this.machine = machine;
        this.accept(flow, false);
    }

    @Override
    public void accept(final InstallerFlow given, final boolean samePage) {
        this.flow = given;
        if (!samePage) {
            this.selected = 0;
            this.confirming = InstallerFlow.NO_DISK;
            this.refused = Text.EMPTY;
            this.typing.set(given.page() == InstallerPage.NAME ? given.computerName() : "");
        }
    }

    @Override
    public void paint(final GuiGraphics g, final Font font, final int x, final int y, final int ticksDone,
                      final int blink, final int mouseX, final int mouseY) {
        final Colours c = PALETTE.get();
        g.fill(x, y, x + InstallerLayout.WIDTH, y + InstallerLayout.HEIGHT, c.ground());
        final int left = x + CrashLayout.CONSOLE_MARGIN;
        TextWall.draw(g, font, "NetBSD/" + this.port() + " " + KernelNames.NETBSD_RELEASE, left,
                y + CrashLayout.CONSOLE_MARGIN, c.top());
        final int bx0 = x + BOX_MARGIN_X;
        final int bx1 = x + InstallerLayout.WIDTH - BOX_MARGIN_X;
        final int by0 = y + BOX_TOP;
        final int by1 = y + InstallerLayout.HEIGHT - BOX_TOP;
        g.fill(bx0 + 4, by0 + 4, bx1 + 4, by1 + 4, c.shadow());
        g.fill(bx0, by0, bx1, by1, c.box());
        frame(g, bx0 + 2, by0 + 2, bx1 - 2, by1 - 2, c.ink());
        final String title = GameText.resolve(this.flow.style().title(this.flow.systemName()));
        TextWall.draw(g, font, title, (bx0 + bx1) / 2 - TextWall.width(font, title) / 2, by0 + BOX_PAD, c.ink());
        final int tx = bx0 + BOX_PAD;
        int ty = by0 + BOX_PAD + TextWall.ROW * 2;
        switch (this.flow.page()) {
            case WELCOME -> {
                final int room = bx1 - BOX_PAD - tx;
                ty = TextWall.paragraph(g, font, GameText.resolve(INTRO.text()), tx, ty, room, c.ink());
                final InstallerMachine m = this.machine.get();
                ty = TextWall.paragraph(g, font, GameText.resolve(DETECTED.with(this.port(), m.name(), m.cpu())), tx,
                        ty + TextWall.ROW, room, c.named());
                this.menu(g, font, mainMenu(), tx, bx1 - BOX_PAD, ty + TextWall.ROW, c);
            }
            case DISK -> {
                if (this.confirming != InstallerFlow.NO_DISK) {
                    final InstallerFlow.Disk disk = this.diskAt(this.confirming);
                    // Folded at the box: a disk's label and the system on it are as long as their makers wrote them.
                    ty = TextWall.paragraph(g, font, GameText.resolve(DESTROY.with(disk == null ? "" : disk.label(),
                            disk == null ? "" : disk.holds())), tx, ty, bx1 - BOX_PAD - tx, c.ink());
                    TextWall.draw(g, font, GameText.resolve(SHALL_WE.text()), tx, ty + TextWall.ROW, c.ink());
                    this.menu(g, font, List.of(GameText.resolve(NO.text()), GameText.resolve(YES.text())), tx,
                            bx1 - BOX_PAD, ty + TextWall.ROW * 3, c);
                } else {
                    TextWall.draw(g, font, GameText.resolve(DISKS.text()), tx, ty, c.ink());
                    this.menu(g, font, this.diskRows(), tx, bx1 - BOX_PAD, ty + TextWall.ROW * 2, c);
                }
            }
            case NAME -> {
                TextWall.draw(g, font, GameText.resolve(HOSTNAME.text()), tx, ty, c.ink());
                g.fill(tx, ty + TextWall.ROW * 2 - 2, bx1 - BOX_PAD, ty + TextWall.ROW * 3, c.chosen());
                this.typing.draw(g, font, tx + 2, ty + TextWall.ROW * 2, bx1 - BOX_PAD - tx - 4, TextWall.SCALE,
                        c.chosenInk(), blink / CARET_TICKS % 2 == 0);
            }
            case COPY -> this.copy(g, font, tx, bx1 - BOX_PAD, ty, ticksDone, c);
            default -> {
                TextWall.draw(g, font, GameText.resolve(DONE_1.text()), tx, ty, c.ink());
                TextWall.draw(g, font, GameText.resolve(DONE_2.text()), tx, ty + TextWall.ROW, c.ink());
                this.menu(g, font, List.of(GameText.resolve(MENU_REBOOT.text())), tx, bx1 - BOX_PAD,
                        ty + TextWall.ROW * 3, c);
            }
        }
        final Text says = this.flow.page() == InstallerPage.NAME ? HOSTNAME_HINT.text()
                : this.refused.isEmpty() ? HINT.text() : this.refused;
        final String hint = GameText.resolve(says);
        TextWall.draw(g, font, hint, left, y + InstallerLayout.HEIGHT - CrashLayout.CONSOLE_MARGIN - TextWall.ROW,
                c.top());
    }

    @Override
    public boolean key(final int key, final int modifiers) {
        final InstallerPage page = this.flow.page();
        if (page == InstallerPage.NAME) {
            return this.nameKey(key, modifiers);
        }
        if (page == InstallerPage.COPY) {
            return true;
        }
        final int rows = this.rows();
        this.refused = Text.EMPTY;
        if (key == GLFW.GLFW_KEY_UP && rows > 0) {
            this.selected = (this.selected + rows - 1) % rows;
            return true;
        }
        if (key == GLFW.GLFW_KEY_DOWN && rows > 0) {
            this.selected = (this.selected + 1) % rows;
            return true;
        }
        if (key != GLFW.GLFW_KEY_ENTER && key != GLFW.GLFW_KEY_KP_ENTER) {
            return true;
        }
        switch (page) {
            case WELCOME -> this.pickMain();
            case DISK -> this.pickDisk();
            default -> this.act(InstallerActionPayload.ACTION_REBOOT, 0);
        }
        return true;
    }

    @Override
    public boolean typed(final char letter) {
        if (this.flow.page() == InstallerPage.NAME) {
            this.typing.type(letter);
        }
        return true;
    }

    @Override
    public void shares(final String page, final SharedFields fields) {
        fields.text(page + "name", this.typing::text, this.typing::follow)
                .number(page + "row", () -> this.selected, to -> this.selected = Math.max(0, to))
                .number(page + "confirming", () -> this.confirming, to -> this.confirming = to)
                .coded(page + "refused", TextCodecs.CODEC, () -> this.refused,
                        to -> this.refused = to == null ? Text.EMPTY : to);
    }

    @Override
    public boolean click(final double mouseX, final double mouseY) {
        return false;
    }

    /*
     * The main menu: the install goes on; the reboot and the way out leave it with nothing written, the machine back
     * at its firmware; the rest say that this medium only installs.
     */
    private void pickMain() {
        switch (this.selected) {
            case INSTALL_ROW -> this.act(InstallerActionPayload.ACTION_NEXT, 0);
            case REBOOT_ROW, EXIT_ROW -> this.act(InstallerActionPayload.ACTION_QUIT, 0);
            default -> this.refused = ONLY_INSTALLS.text();
        }
    }

    /* A disk chosen: one with a system on it asks first, as sysinst does; Yes erases it and goes on. */
    private void pickDisk() {
        if (this.confirming != InstallerFlow.NO_DISK) {
            if (this.selected == 1) {
                this.act(InstallerActionPayload.ACTION_ERASE, this.confirming);
                this.act(InstallerActionPayload.ACTION_NEXT, 0);
            }
            this.confirming = InstallerFlow.NO_DISK;
            this.selected = 0;
            return;
        }
        final List<InstallerFlow.Disk> disks = this.flow.disks();
        // The row after the last disk leaves the install, nothing written.
        if (this.selected >= disks.size()) {
            this.act(InstallerActionPayload.ACTION_QUIT, 0);
            return;
        }
        final InstallerFlow.Disk disk = disks.get(this.selected);
        final InstallPlan.Plan plan = InstallPlan.erasing(this.flow, disk);
        if (!plan.ok()) {
            this.refused = plan.problem() == InstallPlan.Problem.NO_ROOM
                    ? NO_SPACE.with(disk.label(), this.flow.footprintMb())
                    : InstallPlan.reason(plan.problem(), this.flow.systemName());
            return;
        }
        this.act(InstallerActionPayload.ACTION_SELECT_DISK, disk.slot());
        if (!disk.holds().isEmpty()) {
            this.confirming = disk.slot();
            this.selected = 0;
        } else {
            this.act(InstallerActionPayload.ACTION_NEXT, 0);
        }
    }

    private boolean nameKey(final int key, final int modifiers) {
        if (!this.typing.press(key, modifiers) && (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER)
                && !this.typing.text().isBlank()) {
            this.send.accept(InstallerActionPayload.named(this.host, this.monitor, this.typing.text().trim()));
            this.act(InstallerActionPayload.ACTION_NEXT, 0);
        }
        return true;
    }

    private void act(final int action, final int value) {
        this.send.accept(InstallerActionPayload.of(this.host, this.monitor, action, value));
    }

    /* The sets, each done, under way with its bar, or waiting, and the command extracting the one under way. */
    private void copy(final GuiGraphics g, final Font font, final int x0, final int x1, final int top,
                      final int ticksDone, final Colours c) {
        final List<InstallerFlow.Step> steps = this.flow.steps();
        final int at = this.flow.stepAt(ticksDone);
        TextWall.draw(g, font, GameText.resolve(STATUS.text()), x0, top, c.ink());
        int ty = top + TextWall.ROW;
        if (at >= 0 && at < steps.size()) {
            // The command names the set under way, and is folded at the box where the set's name makes it long.
            ty = TextWall.paragraph(g, font, GameText.resolve(COMMAND.with(GameText.resolve(steps.get(at).label()))),
                    x0, ty, x1 - x0, c.ink());
        } else {
            ty += TextWall.ROW;
        }
        ty += TextWall.ROW;
        for (int i = 0; i < steps.size(); i++) {
            final String name = GameText.resolve(steps.get(i).label());
            final String state = i < at ? "done" : i == at ? this.flow.stepPermille(ticksDone) / 10 + "%" : "";
            TextWall.draw(g, font, name, x0, ty, c.ink());
            TextWall.draw(g, font, state, x1 - TextWall.width(font, state), ty, c.ink());
            ty += TextWall.ROW;
        }
        final int barTop = ty + TextWall.ROW;
        frame(g, x0, barTop, x1, barTop + BAR_HEIGHT, c.ink());
        final int filled = (int) ((x1 - x0 - 2) * (long) this.flow.permille(ticksDone) / 1000L);
        g.fill(x0 + 1, barTop + 1, x0 + 1 + filled, barTop + BAR_HEIGHT - 1, c.named());
    }

    /* A menu, its chosen row on the black bar sysinst marks it with. */
    private void menu(final GuiGraphics g, final Font font, final List<String> rows, final int x0, final int x1,
                      final int top, final Colours c) {
        for (int i = 0; i < rows.size(); i++) {
            final int ty = top + i * TextWall.ROW;
            final boolean chosen = i == this.selected;
            if (chosen) {
                g.fill(x0 - 2, ty - 2, x1, ty + TextWall.ROW - 2, c.chosen());
            }
            TextWall.draw(g, font, rows.get(i), x0, ty, chosen ? c.chosenInk() : c.ink());
        }
    }

    /* How many rows the page's menu has, which the arrows wrap around. */
    private int rows() {
        return switch (this.flow.page()) {
            case WELCOME -> mainMenu().size();
            case DISK -> this.confirming != InstallerFlow.NO_DISK ? 2 : this.flow.disks().size() + 1;
            default -> 1;
        };
    }

    private List<String> diskRows() {
        final List<String> out = new ArrayList<>();
        final List<InstallerFlow.Disk> disks = this.flow.disks();
        for (int i = 0; i < disks.size(); i++) {
            final InstallerFlow.Disk disk = disks.get(i);
            final String holds = disk.holds().isEmpty() ? "" : GameText.resolve(DISK_HOLDS.with(disk.holds()));
            out.add(GameText.resolve(DISK_ROW.with(String.valueOf((char) ('a' + i)), disk.label(),
                    String.valueOf(disk.sizeMb()), holds)));
        }
        out.add(GameText.resolve(MENU_EXIT.text()));
        return out;
    }

    private InstallerFlow.Disk diskAt(final int slot) {
        for (final InstallerFlow.Disk disk : this.flow.disks()) {
            if (disk.slot() == slot) {
                return disk;
            }
        }
        return null;
    }

    /* The port this medium found for the machine, NetBSD's name for its instruction set. */
    private String port() {
        final InstallerMachine m = this.machine.get();
        final String isa = Isas.find(m.isaName()).map(IsaSpec::id)
                .orElse(m.bits() >= 64 ? Isas.X86_64.id() : Isas.X86.id());
        return KernelNames.architecture(Platform.NETBSD, m.bits(), isa);
    }

    private static List<String> mainMenu() {
        return List.of(GameText.resolve(MENU_INSTALL.text()), GameText.resolve(MENU_UPGRADE.text()),
                GameText.resolve(MENU_SETS.text()), GameText.resolve(MENU_REBOOT.text()),
                GameText.resolve(MENU_UTILITY.text()), GameText.resolve(MENU_CONFIG.text()),
                GameText.resolve(MENU_EXIT.text()));
    }

    private static void frame(final GuiGraphics g, final int x0, final int y0, final int x1, final int y1,
                              final int colour) {
        g.fill(x0, y0, x1, y0 + 1, colour);
        g.fill(x0, y1 - 1, x1, y1, colour);
        g.fill(x0, y0, x0 + 1, y1, colour);
        g.fill(x1 - 1, y0, x1, y1, colour);
    }

    /** sysinst's colours, as the palette above names them. */
    private record Colours(int ground, int top, int box, int ink, int chosen, int chosenInk, int named, int shadow) {
    }
}
