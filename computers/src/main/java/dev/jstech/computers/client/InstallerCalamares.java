/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.monitor.MonitorPainter;
import dev.jstech.computers.client.os.OffscreenDesktop;
import dev.jstech.computers.client.os.SharedFields;
import dev.jstech.computers.client.os.WallpaperStyle;
import dev.jstech.computers.gui.layout.InstallerLayout;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.internet.Hostnames;
import dev.jstech.computers.operation.payload.InstallerActionPayload;
import dev.jstech.computers.os.DesktopEnvironmentDef;
import dev.jstech.computers.os.FileSystemType;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.boot.BootManager;
import dev.jstech.computers.os.disk.DiskLayout;
import dev.jstech.computers.os.disk.PartitionEntry;
import dev.jstech.computers.os.disk.PartitionRole;
import dev.jstech.computers.os.install.DiskSpot;
import dev.jstech.computers.os.install.InstallPlan;
import dev.jstech.computers.os.install.InstallerFlow;
import dev.jstech.computers.os.install.InstallerPage;
import dev.jstech.computers.os.install.InstallerStyle;
import dev.jstech.computers.os.nix.NixMachine;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.TypedText;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * Calamares, the installer NixOS and CachyOS share (computers/docs/design/operating-systems.md): a window on the live
 * desktop its medium started, the steps down its left side in the system's own colours under its mark, the page of
 * the step on the right. Nothing is written until Install on the summary: NixOS's summary is the configuration.nix the
 * machine will be built from, and CachyOS's welcome names the packages for the processor's level of the x86-64 line.
 */
@PaletteHolder
@TextHolder
final class InstallerCalamares implements IOwnInstallerPage {

    private final Consumer<InstallerActionPayload> send;
    private final IHostAddress host;
    private final IHostAddress monitor;
    private final Supplier<InstallerMachine> machine;
    /* Where each clickable thing was drawn last, with what clicking it does. */
    private final List<Hit> hits = new ArrayList<>();
    private InstallerFlow flow;
    private Brand brand;
    /* On the partitions page: whether the choice is beside another system rather than a whole disk. */
    private boolean alongside;
    /* The first disk another system is kept on with room found for this one, by its place in the list, or -1. */
    private int beside = -1;
    /* The disk the whole-disk choice takes, by its place in the installer's list. */
    private int eraseIndex;
    /* The disk's two bars, now and after, and what they were read for: read again only when one of those changes. */
    private Bar barNow = Bar.EMPTY;
    private Bar barAfter = Bar.EMPTY;
    @Nullable
    private InstallerFlow barFlow;
    private int barSlot = InstallerFlow.NO_DISK;
    private boolean barAlongside;
    /* The computer's name being typed on the users page. */
    private final TypedText typing = new TypedText(InstallerFlow.MOST_NAME_LETTERS);
    /* The box on the last page: restart into the new system, or go on with the live one. */
    private boolean restart = true;

    /** NixOS's: its dark blue side, the light blue of its mark for the chosen step and the buttons. */
    private static final Palette<Colours> NIXOS_PALETTE = Palettes.declare(JsComputers.MODID,
            "installer/calamares/nixos", new Colours(0xFF24324D, 0xFF5277C3, 0xFFFFFFFF, 0xFFE9E9E9, 0xFFFFFFFF,
                    0xFF1B1B1F, 0xFF4C4C4C, 0xFF9A9A9A, 0xFFF0F0F0, 0xFF1E2430, 0xFFC8D3E6, 0xFFA3D98A, 0xFFE8B07A,
                    0xFFEEF2FA, 0x46000000));
    /** CachyOS's: its dark teal side and the green of its mark. */
    private static final Palette<Colours> CACHYOS_PALETTE = Palettes.declare(JsComputers.MODID,
            "installer/calamares/cachyos", new Colours(0xFF1B2A2F, 0xFF00A98F, 0xFFFFFFFF, 0xFFE9E9E9, 0xFFFFFFFF,
                    0xFF1B1B1F, 0xFF4C4C4C, 0xFF9A9A9A, 0xFFF0F0F0, 0xFF1F2A2E, 0xFFE3F2EF, 0xFF7AE0C8, 0xFF00CCAA,
                    0xFFEEFAF7, 0x46000000));
    private static final ResourceLocation NIXOS_MARK =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "textures/gui/splash/nixos_mark.png");
    private static final ResourceLocation CACHYOS_MARK =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "textures/gui/splash/cachyos_mark.png");
    private static final int MARK_TEX = 192;

    /* The window on the glass, its title bar, the side with the steps and the page beside it. */
    private static final int WIN_X = 40;
    private static final int WIN_Y = 18;
    private static final int WIN_W = 304;
    private static final int WIN_H = 214;
    private static final int TITLE_H = 12;
    private static final int SIDE_W = 72;
    private static final int MARK_SIZE = 26;
    private static final int PAD = 8;
    private static final int BUTTON_H = 11;
    /* A disk's bar, and from one bar to the next with the line that names its pieces between them. */
    private static final int BAR_H = 11;
    private static final int BAR_STEP = 24;
    private static final int CARET_TICKS = 10;
    private static final int FIELD_STEP = 16;
    private static final long MB_PER_GB = 1_024L;
    /* What each system's welcome asks of the machine's memory, which its installer checks and only warns about. */
    private static final int NIXOS_MEMORY_MB = 2_048;
    private static final int CACHYOS_MEMORY_MB = 4_096;
    /* The release whose state the configuration says it was first installed at. */
    private static final String NIXOS_STATE_VERSION = "25.11";

    private static final TextKey STEP_WELCOME = TextKey.of("jsc.installer.calamares.step_welcome", "Welcome");
    private static final TextKey STEP_LOCATION = TextKey.of("jsc.installer.calamares.step_location", "Location");
    private static final TextKey STEP_KEYBOARD = TextKey.of("jsc.installer.calamares.step_keyboard", "Keyboard");
    private static final TextKey STEP_USERS = TextKey.of("jsc.installer.calamares.step_users", "Users");
    private static final TextKey STEP_DESKTOP = TextKey.of("jsc.installer.calamares.step_desktop", "Desktop");
    private static final TextKey STEP_UNFREE = TextKey.of("jsc.installer.calamares.step_unfree", "Unfree software");
    private static final TextKey STEP_PARTITIONS = TextKey.of("jsc.installer.calamares.step_partitions",
            "Partitions");
    private static final TextKey STEP_BOOTLOADER = TextKey.of("jsc.installer.calamares.step_bootloader",
            "Bootloader");
    private static final TextKey STEP_PACKAGES = TextKey.of("jsc.installer.calamares.step_packages", "Packages");
    private static final TextKey STEP_SUMMARY = TextKey.of("jsc.installer.calamares.step_summary", "Summary");
    private static final TextKey STEP_INSTALL = TextKey.of("jsc.installer.calamares.step_install", "Install");
    private static final TextKey STEP_FINISH = TextKey.of("jsc.installer.calamares.step_finish", "Finish");
    private static final TextKey NIXOS_TAGLINE = TextKey.of("jsc.installer.calamares.nixos_tagline",
            "The whole machine declared in one file, and built from it.");
    private static final TextKey CACHYOS_TAGLINE = TextKey.of("jsc.installer.calamares.cachyos_tagline",
            "Arch Linux, built for speed. KDE Plasma by default.");
    private static final TextKey CHECK_MEMORY = TextKey.of("jsc.installer.calamares.check_memory",
            "at least %s of memory");
    private static final TextKey CHECK_DISK = TextKey.of("jsc.installer.calamares.check_disk", "at least %s of disk");
    private static final TextKey CHECK_MIRROR = TextKey.of("jsc.installer.calamares.check_mirror",
            "a Mirror Server on the network");
    private static final TextKey CHECK_LEVEL = TextKey.of("jsc.installer.calamares.check_level",
            "the processor runs %s");
    private static final TextKey CHECK_NO_LEVEL = TextKey.of("jsc.installer.calamares.check_no_level",
            "the processor is not on the x86-64 line");
    private static final TextKey PACKAGES_TITLE = TextKey.of("jsc.installer.calamares.packages_title",
            "Packages for this processor");
    private static final TextKey PACKAGES_TEXT = TextKey.of("jsc.installer.calamares.packages_text",
            "%s runs %s: CachyOS installs the packages it builds for that level, the fastest this machine can run.");
    private static final TextKey PACKAGES_NOTE = TextKey.of("jsc.installer.calamares.packages_note",
            "An older processor gets the v3 packages or plain x86-64; a v4 system moved to an old one refuses to"
                    + " start.");
    private static final TextKey KERNEL = TextKey.of("jsc.installer.calamares.kernel", "Kernel");
    private static final TextKey KERNEL_CACHYOS = TextKey.of("jsc.installer.calamares.kernel_cachyos",
            "linux-cachyos (the BORE scheduler)");
    private static final TextKey NAME_YOURS = TextKey.of("jsc.installer.calamares.name_yours", "What is your name?");
    private static final TextKey NAME_LOGIN = TextKey.of("jsc.installer.calamares.name_login",
            "What name do you want to use to log in?");
    private static final TextKey NAME_COMPUTER = TextKey.of("jsc.installer.calamares.name_computer",
            "What is the name of this computer?");
    private static final TextKey NAME_NOTE = TextKey.of("jsc.installer.calamares.name_note",
            "The name it uses when it talks to other computers.");
    private static final TextKey DESKTOP_PICK = TextKey.of("jsc.installer.calamares.desktop_pick",
            "Pick the desktop that goes on with the system:");
    private static final TextKey DESKTOP_NONE = TextKey.of("jsc.installer.calamares.desktop_none",
            "Only what the system comes with");
    private static final TextKey DESKTOP_NO_MIRROR = TextKey.of("jsc.installer.calamares.desktop_no_mirror",
            "No Mirror answers on the network, so the system goes on with only what it comes with.");
    private static final TextKey DISK_SELECT = TextKey.of("jsc.installer.calamares.disk_select",
            "Select storage device: < %s >");
    private static final TextKey ERASE = TextKey.of("jsc.installer.calamares.erase", "Erase disk");
    private static final TextKey ERASE_SUB = TextKey.of("jsc.installer.calamares.erase_sub",
            "Deletes everything on the disk and puts %s on all of it.");
    private static final TextKey ALONGSIDE = TextKey.of("jsc.installer.calamares.alongside", "Install alongside");
    private static final TextKey ALONGSIDE_SUB = TextKey.of("jsc.installer.calamares.alongside_sub",
            "Keeps %s as it is and puts %s in the room the disk has left.");
    private static final TextKey DESKTOP_OWN = TextKey.of("jsc.installer.calamares.desktop_own",
            "%s, which the system comes with");
    private static final TextKey FREE = TextKey.of("jsc.installer.calamares.free", "free");
    private static final TextKey CURRENT = TextKey.of("jsc.installer.calamares.current", "Current:");
    private static final TextKey AFTER = TextKey.of("jsc.installer.calamares.after", "After:");
    private static final TextKey SUMMARY_NIXOS = TextKey.of("jsc.installer.calamares.summary_nixos",
            "Nothing changes until Install. The machine will be built from this file, /etc/nixos/configuration.nix;"
                    + " change it later and rebuild, and the old machine stays at boot as a generation.");
    private static final TextKey SUMMARY_CACHYOS = TextKey.of("jsc.installer.calamares.summary_cachyos",
            "Nothing changes until Install. This is what is done to the machine:");
    private static final TextKey SUM_PARTITIONS = TextKey.of("jsc.installer.calamares.sum_partitions",
            "Partitions");
    private static final TextKey SUM_ERASE = TextKey.of("jsc.installer.calamares.sum_erase", "Erase %s");
    private static final TextKey SUM_BESIDE = TextKey.of("jsc.installer.calamares.sum_beside", "Beside %s on %s");
    private static final TextKey SUM_BOOTLOADER = TextKey.of("jsc.installer.calamares.sum_bootloader",
            "Bootloader");
    private static final TextKey SUM_DESKTOP = TextKey.of("jsc.installer.calamares.sum_desktop", "Desktop");
    /* No desktop was picked from a Mirror: the system goes on with the one of its own medium, if it carries one. */
    private static final TextKey SUM_OWN_DESKTOP = TextKey.of("jsc.installer.calamares.sum_own_desktop",
            "What it comes with");
    private static final TextKey SUM_PACKAGES = TextKey.of("jsc.installer.calamares.sum_packages", "Packages");
    private static final TextKey SUM_USER = TextKey.of("jsc.installer.calamares.sum_user", "User");
    private static final TextKey SUM_COMPUTER = TextKey.of("jsc.installer.calamares.sum_computer", "Computer");
    private static final TextKey SLIDE_NIXOS = TextKey.of("jsc.installer.calamares.slide_nixos",
            "Every change to the machine makes a generation, and every generation stays at boot: a change that went"
                    + " wrong is one restart away from undone.");
    private static final TextKey SLIDE_CACHYOS = TextKey.of("jsc.installer.calamares.slide_cachyos",
            "Packages built for this processor, a kernel tuned for the desktop, and CachyOS Hello on first start to"
                    + " keep it all up to date.");
    private static final TextKey DONE_TITLE = TextKey.of("jsc.installer.calamares.done_title", "All done.");
    private static final TextKey DONE_TEXT = TextKey.of("jsc.installer.calamares.done_text",
            "%s has been set up on your computer. You may now restart into your new system, or continue using the"
                    + " live environment.");
    private static final TextKey RESTART_NOW = TextKey.of("jsc.installer.calamares.restart_now", "Restart now");
    private static final TextKey BACK = TextKey.of("jsc.installer.calamares.back", "Back");
    private static final TextKey NEXT = TextKey.of("jsc.installer.calamares.next", "Next");
    private static final TextKey CANCEL = TextKey.of("jsc.installer.calamares.cancel", "Cancel");
    private static final TextKey INSTALL = TextKey.of("jsc.installer.calamares.install", "Install");
    private static final TextKey DONE = TextKey.of("jsc.installer.calamares.done", "Done");

    InstallerCalamares(final InstallerFlow flow, final IHostAddress host, final IHostAddress monitor,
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
        this.brand = Brand.of(given.style());
        // Asked of the plan once for each state of the disks, not at every frame.
        this.beside = besideIn(given);
        if (samePage) {
            this.alongside = this.alongside && this.beside >= 0;
            return;
        }
        this.typing.set(given.computerName());
        this.alongside = this.beside >= 0;
        this.eraseIndex = Math.max(0, given.disks().indexOf(given.target()));
    }

    @Override
    public void paint(final GuiGraphics g, final Font font, final int x, final int y, final int ticksDone,
                      final int blink, final int mouseX, final int mouseY) {
        this.hits.clear();
        final Colours c = this.brand.palette().get();
        this.desktop(g, x, y);
        final int wx = x + WIN_X;
        final int wy = y + WIN_Y;
        g.fill(wx + 3, wy + 3, wx + WIN_W + 3, wy + WIN_H + 3, c.shadow());
        g.fill(wx, wy, wx + WIN_W, wy + WIN_H, c.edge());
        g.fill(wx + 1, wy + 1, wx + WIN_W - 1, wy + WIN_H - 1, c.window());
        g.fill(wx + 1, wy + 1, wx + WIN_W - 1, wy + TITLE_H, c.bar());
        TextWall.draw(g, font, GameText.resolve(this.flow.style().title(this.flow.systemName())), wx + 5, wy + 3,
                c.ink());
        TextWall.draw(g, font, "x", wx + WIN_W - 9, wy + 3, c.ink());
        this.side(g, font, c, wx + 1, wy + TITLE_H, WIN_H - TITLE_H - 1);
        final int px = wx + SIDE_W + PAD;
        final int py = wy + TITLE_H + 6;
        final int pw = WIN_W - SIDE_W - 2 * PAD;
        final int ph = WIN_H - TITLE_H - 12;
        switch (this.flow.page()) {
            case WELCOME -> this.welcome(g, font, c, px, py, pw, ph);
            case NAME -> this.users(g, font, c, px, py, pw, ph, blink);
            case DESKTOP -> this.desktopChoice(g, font, c, px, py, pw, ph);
            case DISK -> this.partitions(g, font, c, px, py, pw, ph);
            case SETTINGS -> this.summary(g, font, c, px, py, pw, ph);
            case COPY -> this.install(g, font, c, px, py, pw, ph, ticksDone);
            default -> this.finish(g, font, c, px, py, pw, ph);
        }
    }

    @Override
    public boolean key(final int key, final int modifiers) {
        if (this.flow.page() == InstallerPage.NAME && this.typing.press(key, modifiers)) {
            return true;
        }
        if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
            for (final Hit hit : List.copyOf(this.hits)) {
                if (hit.primary()) {
                    hit.action().run();
                    return true;
                }
            }
        }
        return this.flow.page() == InstallerPage.NAME;
    }

    @Override
    public boolean typed(final char letter) {
        return this.flow.page() == InstallerPage.NAME && this.typing.type(letter);
    }

    @Override
    public void shares(final String page, final SharedFields fields) {
        fields.text(page + "name", this.typing::text, this.typing::follow)
                .on(page + "alongside", () -> this.alongside, to -> this.alongside = to && this.beside >= 0)
                .number(page + "disk", () -> this.eraseIndex, to -> this.eraseIndex = Math.max(0, to))
                .on(page + "restart", () -> this.restart, to -> this.restart = to);
    }

    @Override
    public boolean click(final double mouseX, final double mouseY) {
        for (final Hit hit : List.copyOf(this.hits)) {
            if (mouseX >= hit.x() && mouseX < hit.x() + hit.w() && mouseY >= hit.y() && mouseY < hit.y() + hit.h()) {
                hit.action().run();
                return true;
            }
        }
        return false;
    }

    /* The live desktop behind the window: as the monitor's face last drew it, or the desktop's wallpaper. */
    private void desktop(final GuiGraphics g, final int x, final int y) {
        final OffscreenDesktop desktop = MonitorPainter.liveDesktopOf(this.monitor, this.flow.systemId());
        final Minecraft mc = Minecraft.getInstance();
        if (desktop != null && mc.screen != null) {
            desktop.paint(g, mc.screen.width, mc.screen.height, Integer.MIN_VALUE / 2, Integer.MIN_VALUE / 2, 0.0F);
            return;
        }
        g.pose().pushPose();
        g.pose().translate(x, y, 0.0F);
        this.brand.wallpaper().paint(g, InstallerLayout.WIDTH, InstallerLayout.HEIGHT, false);
        g.pose().popPose();
    }

    /* The side: the system's mark, then its steps, the one the page is on lit in the system's colour. */
    private void side(final GuiGraphics g, final Font font, final Colours c, final int x, final int y, final int h) {
        g.fill(x, y, x + SIDE_W - 1, y + h, c.side());
        final ResourceLocation mark = this.brand.mark();
        final int mx = x + (SIDE_W - MARK_SIZE) / 2;
        Draw.blended(() -> g.blit(mark, mx, y + 6, MARK_SIZE, MARK_SIZE, 0.0F, 0.0F, MARK_TEX, MARK_TEX, MARK_TEX,
                MARK_TEX));
        final List<Step> steps = this.brand.steps();
        final int current = this.currentStep();
        int sy = y + MARK_SIZE + 12;
        for (int i = 0; i < steps.size(); i++) {
            if (i == current) {
                g.fill(x, sy - 2, x + SIDE_W - 1, sy + TextWall.ROW, c.accent());
            }
            TextWall.draw(g, font, TextWall.clip(font, GameText.resolve(steps.get(i).label().text()), SIDE_W - 9),
                    x + 6, sy, c.sideText());
            sy += TextWall.ROW + 3;
        }
    }

    /* The welcome: who the system is, what it asks of the machine, and on CachyOS the packages for its processor. */
    private void welcome(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                         final int w, final int h) {
        Draw.textScaled(g, font, this.heading(), x, y, c.ink(), 1.0F);
        int ty = TextWall.paragraph(g, font, GameText.resolve(this.brand.tagline().text()), x, y + 12, w, c.dim())
                + 4;
        final InstallerMachine m = this.machine.get();
        ty = this.check(g, font, c, x, ty, m.memoryMb() >= this.brand.memoryMb(),
                GameText.resolve(CHECK_MEMORY.with(gigabytes(this.brand.memoryMb()))));
        ty = this.check(g, font, c, x, ty, this.anyDiskHolds(),
                GameText.resolve(CHECK_DISK.with(gigabytes(this.flow.footprintMb()))));
        ty = this.check(g, font, c, x, ty, this.flow.mirrorAnswers(), GameText.resolve(CHECK_MIRROR.text()));
        if (this.brand == Brand.CACHYOS) {
            final boolean onLine = !m.level().isEmpty();
            ty = this.check(g, font, c, x, ty, onLine, GameText.resolve(onLine ? CHECK_LEVEL.with(m.level())
                    : CHECK_NO_LEVEL.text()));
            ty += 4;
            final int boxTop = ty;
            TextWall.draw(g, font, GameText.resolve(PACKAGES_TITLE.text()), x + 5, ty + 4, c.accent());
            int by = TextWall.paragraph(g, font, GameText.resolve(PACKAGES_TEXT.with(m.cpu(), m.level())), x + 5,
                    ty + 15, w - 10, c.ink());
            by = TextWall.paragraph(g, font, GameText.resolve(PACKAGES_NOTE.text()), x + 5, by + 2, w - 10, c.dim());
            Draw.outline(g, x, boxTop, w, by + 3 - boxTop, c.accent());
            ty = by + 9;
            TextWall.draw(g, font, GameText.resolve(KERNEL.text()), x, ty, c.dim());
            TextWall.draw(g, font, GameText.resolve(KERNEL_CACHYOS.text()), x + 40, ty, c.ink());
        }
        this.buttons(g, font, c, x + w, y + h - BUTTON_H,
                new Button(CANCEL, false, this.flow.quittable() ? () -> this.act(InstallerActionPayload.ACTION_QUIT,
                        0) : null),
                new Button(NEXT, true, this::next));
    }

    /* Who you are: the player's name and login, which the machine already knows, and the computer's, typed. */
    private void users(final GuiGraphics g, final Font font, final Colours c, final int x, final int y, final int w,
                       final int h, final int blink) {
        Draw.textScaled(g, font, this.heading(), x, y, c.ink(), 1.0F);
        int ty = y + 16;
        final String player = Minecraft.getInstance().getUser().getName();
        ty = this.field(g, font, c, x, ty, w, NAME_YOURS, player);
        ty = this.field(g, font, c, x, ty, w, NAME_LOGIN, player.toLowerCase(Locale.ROOT));
        final int fieldY = this.fieldAt(g, font, c, x, ty, w, NAME_COMPUTER, true);
        this.typing.draw(g, font, x + 3, fieldY + 3, w - 6, TextWall.SCALE, c.ink(), blink / CARET_TICKS % 2 == 0);
        ty = fieldY + FIELD_STEP;
        TextWall.paragraph(g, font, GameText.resolve(NAME_NOTE.text()), x, ty - 2, w, c.dim());
        this.buttons(g, font, c, x + w, y + h - BUTTON_H, new Button(BACK, false, this::back),
                new Button(NEXT, true, this::named));
    }

    /* The desktop that goes on with the system, from those the network's Mirror serves. */
    private void desktopChoice(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                               final int w, final int h) {
        Draw.textScaled(g, font, this.heading(), x, y, c.ink(), 1.0F);
        final List<InstallerFlow.Desktop> desktops = this.flow.desktops();
        if (desktops.isEmpty()) {
            TextWall.paragraph(g, font, GameText.resolve(DESKTOP_NO_MIRROR.text()), x, y + 16, w, c.dim());
        } else {
            TextWall.draw(g, font, GameText.resolve(DESKTOP_PICK.text()), x, y + 16, c.ink());
            int ty = y + 30;
            // The desktop its medium lays down is named: "only what it comes with" hid that one was chosen already.
            final String own = this.ownDesktop();
            ty = this.radio(g, font, c, x, ty, w, this.flow.desktopIndex() < 0, GameText.resolve(own.isEmpty()
                    ? DESKTOP_NONE.text() : DESKTOP_OWN.with(own)), "",
                    () -> this.act(InstallerActionPayload.ACTION_DESKTOP, -1));
            for (int i = 0; i < desktops.size(); i++) {
                final int index = i;
                final InstallerFlow.Desktop desktop = desktops.get(i);
                ty = this.radio(g, font, c, x, ty, w, this.flow.desktopIndex() == i, desktop.name(),
                        gigabytes(desktop.sizeMb()), () -> this.act(InstallerActionPayload.ACTION_DESKTOP, index));
            }
        }
        this.buttons(g, font, c, x + w, y + h - BUTTON_H, new Button(BACK, false, this::back),
                new Button(NEXT, true, this::next));
    }

    /* The partitions: the whole disk, or beside the system already on one, with the disk now and after. */
    private void partitions(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                            final int w, final int h) {
        Draw.textScaled(g, font, this.heading(), x, y, c.ink(), 1.0F);
        final InstallerFlow.Disk disk = this.choiceDisk();
        int ty = y + 16;
        if (disk != null) {
            final String select = GameText.resolve(DISK_SELECT.with(disk.label() + " (" + gigabytes(disk.sizeMb())
                    + ")"));
            TextWall.draw(g, font, TextWall.clip(font, select, w), x, ty, c.ink());
            if (!this.alongside && this.flow.disks().size() > 1) {
                this.hits.add(new Hit(x, ty - 1, w, TextWall.ROW + 2, false,
                        () -> this.eraseIndex = (this.eraseIndex + 1) % this.flow.disks().size()));
            }
            ty += TextWall.ROW + 6;
        }
        final int beside = this.besideIndex();
        final InstallerFlow.Disk held = this.diskWithSystem();
        if (beside >= 0) {
            final String other = this.flow.disks().get(beside).holds();
            ty = this.radio(g, font, c, x, ty, w, this.alongside, GameText.resolve(ALONGSIDE.text()),
                    GameText.resolve(ALONGSIDE_SUB.with(other, this.flow.systemName())), () -> this.alongside = true);
        } else if (held != null) {
            // Another system is there and cannot be kept: the choice is shown switched off, with the plan's reason.
            final InstallPlan.Problem problem = InstallPlan.keeping(this.flow, held).problem();
            ty = this.refused(g, font, c, x, ty, w, GameText.resolve(ALONGSIDE.text()), problem == null ? ""
                    : GameText.resolve(InstallPlan.reason(problem, this.flow.systemName())));
        }
        ty = this.radio(g, font, c, x, ty, w, !this.alongside, GameText.resolve(ERASE.text()),
                GameText.resolve(ERASE_SUB.with(this.flow.systemName())), () -> this.alongside = false);
        if (disk != null) {
            ty += 4;
            TextWall.draw(g, font, GameText.resolve(CURRENT.text()), x, ty + 2, c.dim());
            this.readBars(disk, c);
            this.bar(g, font, c, x + 34, ty, w - 34, this.barNow);
            ty += BAR_STEP;
            TextWall.draw(g, font, GameText.resolve(AFTER.text()), x, ty + 2, c.dim());
            this.bar(g, font, c, x + 34, ty, w - 34, this.barAfter);
        }
        this.buttons(g, font, c, x + w, y + h - BUTTON_H, new Button(BACK, false, this::back),
                new Button(NEXT, true, this::choosePartitions));
    }

    /* The summary: NixOS's configuration.nix, or CachyOS's list of what is done, and the Install that does it. */
    private void summary(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                         final int w, final int h) {
        Draw.textScaled(g, font, this.heading(), x, y, c.ink(), 1.0F);
        final String player = Minecraft.getInstance().getUser().getName().toLowerCase(Locale.ROOT);
        if (this.brand == Brand.NIXOS) {
            final int ty = TextWall.paragraph(g, font, GameText.resolve(SUMMARY_NIXOS.text()), x, y + 14, w, c.dim())
                    + 3;
            g.fill(x, ty, x + w, y + h - BUTTON_H - 4, c.code());
            this.configuration(g, font, c, x + 5, ty + 4, NixMachine.ACCOUNT);
        } else {
            int ty = TextWall.paragraph(g, font, GameText.resolve(SUMMARY_CACHYOS.text()), x, y + 14, w, c.dim())
                    + 4;
            final InstallerFlow.Disk disk = this.choiceDisk();
            final String label = disk == null ? "" : disk.label();
            final InstallerFlow.Disk besideDisk = this.besideIndex() < 0 ? null
                    : this.flow.disks().get(this.besideIndex());
            ty = this.row(g, font, c, x, ty, SUM_PARTITIONS, this.alongside && besideDisk != null
                    ? GameText.resolve(SUM_BESIDE.with(besideDisk.holds(), besideDisk.label()))
                    : GameText.resolve(SUM_ERASE.with(label)));
            // The manager the machine really starts through afterwards: beside another Linux, the one they share.
            ty = this.row(g, font, c, x, ty, SUM_BOOTLOADER, this.bootloader());
            final String own = this.ownDesktop();
            ty = this.row(g, font, c, x, ty, SUM_DESKTOP, !this.desktopName().isEmpty() ? this.desktopName()
                    : own.isEmpty() ? GameText.resolve(SUM_OWN_DESKTOP) : own);
            ty = this.row(g, font, c, x, ty, SUM_PACKAGES, this.machine.get().level());
            ty = this.row(g, font, c, x, ty, SUM_USER, player);
            this.row(g, font, c, x, ty, SUM_COMPUTER, this.flow.computerName());
        }
        this.buttons(g, font, c, x + w, y + h - BUTTON_H, new Button(BACK, false, this::back),
                new Button(INSTALL, true, this::next));
    }

    /* The copy: the system's own slide, and under it the step and the bar. */
    private void install(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                         final int w, final int h, final int ticksDone) {
        final int slideH = h - 30;
        g.fill(x, y, x + w, y + slideH, c.slide());
        final ResourceLocation mark = this.brand.mark();
        Draw.blended(() -> g.blit(mark, x + w / 2 - 20, y + 10, 40, 40, 0.0F, 0.0F, MARK_TEX, MARK_TEX, MARK_TEX,
                MARK_TEX));
        TextWall.centered(g, font, this.flow.systemName(), x + w / 2, y + 56, c.accent());
        TextWall.paragraph(g, font, GameText.resolve(this.brand.slide().text()), x + 10, y + 70, w - 20, c.ink());
        final List<InstallerFlow.Step> steps = this.flow.steps();
        final String label = steps.isEmpty() ? "" : GameText.resolve(steps.get(this.flow.stepAt(ticksDone)).label());
        final int by = y + slideH + 6;
        TextWall.draw(g, font, label, x, by, c.ink());
        g.fill(x, by + 10, x + w, by + 15, c.face());
        g.fill(x, by + 10, x + w * this.flow.permille(ticksDone) / 1000, by + 15, c.accent());
    }

    /* The end: restart into the system, or go on with the live one. */
    private void finish(final GuiGraphics g, final Font font, final Colours c, final int x, final int y, final int w,
                        final int h) {
        Draw.textScaled(g, font, GameText.resolve(DONE_TITLE.text()), x, y, c.ink(), 1.0F);
        final int ty = TextWall.paragraph(g, font, GameText.resolve(DONE_TEXT.with(this.flow.systemName())), x,
                y + 16, w, c.ink()) + 6;
        Draw.outline(g, x, ty, 7, 7, this.restart ? c.accent() : c.dim());
        if (this.restart) {
            g.fill(x + 2, ty + 2, x + 5, ty + 5, c.accent());
        }
        TextWall.draw(g, font, GameText.resolve(RESTART_NOW.text()), x + 11, ty, c.ink());
        this.hits.add(new Hit(x, ty - 1, w, TextWall.ROW + 2, false, () -> this.restart = !this.restart));
        this.buttons(g, font, c, x + w, y + h - BUTTON_H, new Button(DONE, true,
                () -> this.act(this.restart ? InstallerActionPayload.ACTION_REBOOT
                        : InstallerActionPayload.ACTION_CONTINUE_TESTING, 0)));
    }

    /* The configuration NixOS will build the machine from, coloured as the summary shows it. */
    private void configuration(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                               final String player) {
        final String desktop = this.desktopName().isEmpty() ? "gnome" : this.desktopName().toLowerCase(Locale.ROOT)
                .replace(' ', '-');
        final List<Code> lines = List.of(
                new Code("{ config, pkgs, ... }:", "", ""),
                new Code("{", "", ""),
                new Code("  networking.hostName = ", "\"" + Hostnames.normalize(this.flow.computerName()) + "\"", ";"),
                new Code("  services.desktopManager." + desktop + ".enable = ", "true", ";"),
                new Code("  users.users." + player + " = { isNormalUser = ", "true", "; };"),
                new Code("  environment.systemPackages = with pkgs; [ vim ];", "", ""),
                new Code("  boot.loader.systemd-boot.enable = ", "true", ";"),
                new Code("  system.stateVersion = ", "\"" + NIXOS_STATE_VERSION + "\"", ";"),
                new Code("}", "", ""));
        int ty = y;
        for (final Code line : lines) {
            TextWall.draw(g, font, line.text(), x, ty, c.codeText());
            int lx = x + TextWall.width(font, line.text());
            final int valueColour = line.value().startsWith("\"") ? c.codeString() : c.codeValue();
            TextWall.draw(g, font, line.value(), lx, ty, valueColour);
            lx += TextWall.width(font, line.value());
            TextWall.draw(g, font, line.end(), lx, ty, c.codeText());
            ty += TextWall.ROW;
        }
    }

    /* A requirement and whether the machine meets it: a tick, or a dim cross for one it only warns about. */
    private int check(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                      final boolean met, final String text) {
        TextWall.draw(g, font, met ? "+" : "x", x, y, met ? c.accent() : c.dim());
        TextWall.draw(g, font, text, x + 9, y, met ? c.ink() : c.dim());
        return y + TextWall.ROW + 2;
    }

    /* A label over its field; answers the row under it. */
    private int field(final GuiGraphics g, final Font font, final Colours c, final int x, final int y, final int w,
                      final TextKey label, final String value) {
        final int fy = this.fieldAt(g, font, c, x, y, w, label, false);
        TextWall.draw(g, font, value, x + 3, fy + 3, c.dim());
        return fy + FIELD_STEP;
    }

    /* A label and the box under it, empty; answers the box's top. */
    private int fieldAt(final GuiGraphics g, final Font font, final Colours c, final int x, final int y, final int w,
                        final TextKey label, final boolean editable) {
        TextWall.draw(g, font, GameText.resolve(label.text()), x, y, c.ink());
        final int fy = y + TextWall.ROW + 1;
        g.fill(x, fy, x + w, fy + 11, editable ? c.accent() : c.edge());
        g.fill(x + 1, fy + 1, x + w - 1, fy + 10, editable ? c.window() : c.face());
        return fy;
    }

    /* A radio choice with its line beside or under it; answers the next free row. */
    private int radio(final GuiGraphics g, final Font font, final Colours c, final int x, final int y, final int w,
                      final boolean on, final String head, final String sub, final Runnable choose) {
        Draw.outline(g, x, y, 7, 7, on ? c.accent() : c.dim());
        if (on) {
            g.fill(x + 2, y + 2, x + 5, y + 5, c.accent());
        }
        TextWall.draw(g, font, head, x + 11, y, c.ink());
        final int next = sub.isEmpty() ? y + TextWall.ROW + 3
                : TextWall.paragraph(g, font, sub, x + 11, y + TextWall.ROW + 1, w - 11, c.dim()) + 4;
        this.hits.add(new Hit(x, y - 1, w, next - y, false, choose));
        return next;
    }

    /* A row of the summary: its name in the dim ink, what it does beside it. */
    private int row(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                    final TextKey name, final String value) {
        TextWall.draw(g, font, GameText.resolve(name.text()), x, y, c.dim());
        TextWall.draw(g, font, value, x + 52, y, c.ink());
        return y + TextWall.ROW + 3;
    }

    /* A choice the installer cannot offer: drawn switched off, nothing to click, with why under it. */
    private int refused(final GuiGraphics g, final Font font, final Colours c, final int x, final int y, final int w,
                        final String head, final String why) {
        Draw.outline(g, x, y, 7, 7, c.edge());
        TextWall.draw(g, font, head, x + 11, y, c.edge());
        return why.isEmpty() ? y + TextWall.ROW + 3
                : TextWall.paragraph(g, font, why, x + 11, y + TextWall.ROW + 1, w - 11, c.dim()) + 4;
    }

    /*
     * The disk as a bar, each partition and free stretch a piece of it as wide as its share of the disk, and under
     * it what each piece is and how big: the systems are told from one another, and from the room that is free.
     */
    private void bar(final GuiGraphics g, final Font font, final Colours c, final int x, final int y, final int w,
                     final Bar bar) {
        g.fill(x, y, x + w, y + BAR_H, c.edge());
        final int inner = w - 2;
        for (final Segment piece : bar.pieces()) {
            final int from = (int) (inner * piece.startMb() / bar.sizeMb());
            final int end = (int) (inner * (piece.startMb() + piece.sizeMb()) / bar.sizeMb());
            // A pixel of the edge is left between two pieces, so two partitions never read as one.
            final int to = Math.max(from + 1, Math.min(inner, end) - 1);
            g.fill(x + 1 + from, y + 1, x + 1 + to, y + BAR_H - 1, piece.colour());
        }
        TextWall.draw(g, font, TextWall.clip(font, bar.legend(), w), x, y + BAR_H + 2, c.dim());
    }

    /* Reads the two bars of {@code disk} again when the installer, the disk or the choice changed since they were. */
    private void readBars(final InstallerFlow.Disk disk, final Colours c) {
        if (this.barFlow == this.flow && this.barSlot == disk.slot() && this.barAlongside == this.alongside) {
            return;
        }
        this.barFlow = this.flow;
        this.barSlot = disk.slot();
        this.barAlongside = this.alongside;
        this.barNow = barOf(this.segments(disk, null, c));
        final InstallPlan.Plan plan = this.alongside ? InstallPlan.keeping(this.flow, disk)
                : InstallPlan.erasing(this.flow, disk);
        this.barAfter = barOf(this.segments(disk, plan.ok() ? plan : null, c));
    }

    /* A bar of those pieces: how much disk they cover, and the line under it that names each with its size. */
    private static Bar barOf(final List<Segment> pieces) {
        long size = 1L;
        final StringBuilder legend = new StringBuilder();
        for (final Segment piece : pieces) {
            size = Math.max(size, piece.startMb() + piece.sizeMb());
            if (legend.length() > 0) {
                legend.append(", ");
            }
            legend.append(piece.name()).append(' ').append(gigabytes(piece.sizeMb()));
        }
        return new Bar(List.copyOf(pieces), size, legend.toString());
    }

    /*
     * The pieces of {@code disk}: as it stands, or as {@code plan} leaves it, where the system's own partition is in
     * the system's colour and what was made with it (the EFI partition, the swap) is named for what it is.
     */
    private List<Segment> segments(final InstallerFlow.Disk disk, @Nullable final InstallPlan.Plan plan,
                                   final Colours c) {
        final List<Segment> pieces = new ArrayList<>();
        final String free = GameText.resolve(FREE.text());
        if (plan == null || plan.layout() == null) {
            for (final DiskSpot spot : disk.spots()) {
                pieces.add(spot.isFree() ? new Segment(spot.startMb(), spot.sizeMb(), free, c.face())
                        : new Segment(spot.startMb(), spot.sizeMb(), nameOf(spot.holds(), spot.fileSystem(),
                                spot.role()), spot.hasSystem() ? c.dim() : c.side()));
            }
            return pieces;
        }
        for (final PartitionEntry partition : plan.layout().partitions()) {
            if (partition.number() == plan.systemPartition()) {
                pieces.add(new Segment(partition.startMb(), partition.sizeMb(), this.flow.systemName(), c.accent()));
                continue;
            }
            // A partition the plan made holds nothing of what stood at its number before.
            final DiskSpot was = plan.wholeDisk() || plan.made().contains(partition.number()) ? null
                    : spotNumbered(disk, partition.number());
            final String holds = was == null ? "" : was.holds();
            pieces.add(new Segment(partition.startMb(), partition.sizeMb(),
                    nameOf(holds, partition.fs(), partition.role()), holds.isEmpty() ? c.side() : c.dim()));
        }
        for (final DiskLayout.FreeSpace gap : plan.layout().free()) {
            pieces.add(new Segment(gap.startMb(), gap.sizeMb(), free, c.face()));
        }
        pieces.sort(Comparator.comparingLong(Segment::startMb));
        return pieces;
    }

    /* The partition of {@code disk} with that number, or null when it has none. */
    @Nullable
    private static DiskSpot spotNumbered(final InstallerFlow.Disk disk, final int number) {
        for (final DiskSpot spot : disk.spots()) {
            if (!spot.isFree() && spot.number() == number) {
                return spot;
            }
        }
        return null;
    }

    /* What a partition is called under its bar: the system on it, else what it is for, else its file system. */
    private static String nameOf(final String holds, @Nullable final FileSystemType fs, final PartitionRole role) {
        if (!holds.isEmpty()) {
            return holds;
        }
        if (role == PartitionRole.EFI) {
            return "EFI";
        }
        return fs == null ? "-" : fs.displayName();
    }

    /* Buttons laid right to left from {@code right}: a null action is drawn greyed and does nothing. */
    private void buttons(final GuiGraphics g, final Font font, final Colours c, final int right, final int y,
                         final Button... buttons) {
        int x = right;
        for (int i = buttons.length - 1; i >= 0; i--) {
            final Button button = buttons[i];
            final String label = GameText.resolve(button.label().text());
            final int w = TextWall.width(font, label) + 14;
            x -= w;
            if (button.primary()) {
                g.fill(x, y, x + w, y + BUTTON_H, c.accent());
                TextWall.centered(g, font, label, x + w / 2, y + 2, c.window());
            } else {
                g.fill(x, y, x + w, y + BUTTON_H, c.edge());
                g.fill(x + 1, y + 1, x + w - 1, y + BUTTON_H - 1, c.face());
                TextWall.centered(g, font, label, x + w / 2, y + 2, button.action() == null ? c.edge() : c.ink());
            }
            if (button.action() != null) {
                this.hits.add(new Hit(x, y, w, BUTTON_H, button.primary(), button.action()));
            }
            x -= 4;
        }
    }

    /* The step of the side the page is on: its own, or the last for a page the side does not name. */
    private int currentStep() {
        final List<Step> steps = this.brand.steps();
        for (int i = 0; i < steps.size(); i++) {
            if (steps.get(i).page() == this.flow.page()) {
                return i;
            }
        }
        return steps.size() - 1;
    }

    /* Next on the partitions page: the disk chosen, erased or kept beside, before anything is written. */
    private void choosePartitions() {
        final InstallerFlow.Disk disk = this.choiceDisk();
        if (disk == null) {
            return;
        }
        this.act(InstallerActionPayload.ACTION_SELECT_DISK, disk.slot());
        if (this.alongside) {
            this.act(InstallerActionPayload.ACTION_CANCEL_ERASE, 0);
        } else if (disk.hasSystem() || disk.freeMb() < disk.sizeMb()) {
            this.act(InstallerActionPayload.ACTION_ERASE, disk.slot());
        }
        this.next();
    }

    private void named() {
        if (this.typing.text().isBlank()) {
            return;
        }
        this.send.accept(InstallerActionPayload.named(this.host, this.monitor, this.typing.text().trim()));
        this.next();
    }

    private void next() {
        this.act(InstallerActionPayload.ACTION_NEXT, 0);
    }

    private void back() {
        this.act(InstallerActionPayload.ACTION_BACK, 0);
    }

    private void act(final int action, final int value) {
        this.send.accept(InstallerActionPayload.of(this.host, this.monitor, action, value));
    }

    /* The desktop chosen to go on with the system, or empty for only what it comes with. */
    private String desktopName() {
        final InstallerFlow.Desktop desktop = this.flow.desktop();
        return desktop == null ? "" : desktop.name();
    }

    /* Whether any disk is big enough for the system at all. */
    private boolean anyDiskHolds() {
        for (final InstallerFlow.Disk disk : this.flow.disks()) {
            if (disk.sizeMb() >= this.flow.footprintMb()) {
                return true;
            }
        }
        return false;
    }

    /* The disk the partitions choice is about: the one beside another system, or the one taken whole. */
    @Nullable
    private InstallerFlow.Disk choiceDisk() {
        if (this.alongside) {
            final int beside = this.besideIndex();
            if (beside >= 0) {
                return this.flow.disks().get(beside);
            }
        }
        return this.flow.disks().isEmpty() ? null
                : this.flow.disks().get(Math.min(this.eraseIndex, this.flow.disks().size() - 1));
    }

    /* The first disk that holds another system with room beside it for this one, or -1 when none does. */
    private int besideIndex() {
        return this.beside;
    }

    /*
     * The first disk of {@code flow} that holds another system and where the installer finds room for this one with
     * nothing erased, or -1. It is the installer's own plan that is asked: megabytes free inside the other system's
     * partition are no room for a system, and offering them left a Next that did nothing.
     */
    private static int besideIn(final InstallerFlow flow) {
        for (int i = 0; i < flow.disks().size(); i++) {
            final InstallerFlow.Disk disk = flow.disks().get(i);
            if (disk.hasSystem() && InstallPlan.keeping(flow, disk).ok()) {
                return i;
            }
        }
        return -1;
    }

    /* The first disk that holds another system, with room beside it or not; null when no disk holds one. */
    @Nullable
    private InstallerFlow.Disk diskWithSystem() {
        for (final InstallerFlow.Disk disk : this.flow.disks()) {
            if (disk.hasSystem()) {
                return disk;
            }
        }
        return null;
    }

    /* The desktop the system's own medium lays down with it, by its name, or empty when it brings none. */
    private String ownDesktop() {
        final ResourceLocation id = ResourceLocation.tryParse(this.flow.systemId());
        final OsDef system = id == null ? null : OsRegistry.getOs(id);
        if (system == null) {
            return "";
        }
        for (final ResourceLocation shipped : system.packages()) {
            final DesktopEnvironmentDef desktop = OsRegistry.getDesktop(shipped);
            if (desktop != null) {
                return desktop.displayName();
            }
        }
        return "";
    }

    /* The boot manager the system brings, by the name it goes by: what the machine will really start through. */
    private String bootloader() {
        final ResourceLocation id = ResourceLocation.tryParse(this.flow.systemId());
        final OsDef system = id == null ? null : OsRegistry.getOs(id);
        return system == null ? "" : BootManager.of(system).shortName();
    }

    private String heading() {
        return GameText.resolve(this.flow.style().heading(this.flow.page(), this.flow.systemName()));
    }

    /*
     * A size as a disk is sold: a terabyte and up in terabytes, a whole number of them written whole, and what is less
     * than a tenth of a gigabyte in megabytes, for a small desktop not to read as nothing.
     */
    private static String gigabytes(final long mb) {
        if (mb > 0 && mb < MB_PER_GB / 10) {
            return mb + " MB";
        }
        final double gb = mb / (double) MB_PER_GB;
        if (gb < MB_PER_GB) {
            return String.format(Locale.ROOT, "%.1f GB", gb);
        }
        final double tb = gb / MB_PER_GB;
        return tb == Math.rint(tb) ? (long) tb + " TB" : String.format(Locale.ROOT, "%.1f TB", tb);
    }

    /**
     * Each system's setup of Calamares: its colours, its mark, the desktop its medium starts, what its welcome says
     * and asks of the machine, and its steps down the side in its own order, each with the page it stands for (the
     * steps it passes by itself, the location and the keyboard among them, stand for none).
     */
    private enum Brand {
        NIXOS(InstallerStyle.CALAMARES_NIXOS, NIXOS_PALETTE, NIXOS_MARK, WallpaperStyle.ADWAITA, NIXOS_TAGLINE,
                SLIDE_NIXOS, NIXOS_MEMORY_MB, List.of(new Step(STEP_WELCOME, InstallerPage.WELCOME),
                new Step(STEP_LOCATION, null), new Step(STEP_KEYBOARD, null), new Step(STEP_USERS, InstallerPage.NAME),
                new Step(STEP_DESKTOP, InstallerPage.DESKTOP), new Step(STEP_UNFREE, null),
                new Step(STEP_PARTITIONS, InstallerPage.DISK), new Step(STEP_SUMMARY, InstallerPage.SETTINGS),
                new Step(STEP_INSTALL, InstallerPage.COPY), new Step(STEP_FINISH, InstallerPage.DONE))),
        CACHYOS(InstallerStyle.CALAMARES_CACHYOS, CACHYOS_PALETTE, CACHYOS_MARK, WallpaperStyle.BREEZE,
                CACHYOS_TAGLINE, SLIDE_CACHYOS, CACHYOS_MEMORY_MB,
                List.of(new Step(STEP_WELCOME, InstallerPage.WELCOME),
                new Step(STEP_LOCATION, null), new Step(STEP_KEYBOARD, null),
                new Step(STEP_PARTITIONS, InstallerPage.DISK), new Step(STEP_BOOTLOADER, null),
                new Step(STEP_DESKTOP, InstallerPage.DESKTOP), new Step(STEP_PACKAGES, null),
                new Step(STEP_USERS, InstallerPage.NAME), new Step(STEP_SUMMARY, InstallerPage.SETTINGS),
                new Step(STEP_INSTALL, InstallerPage.COPY)));

        private final InstallerStyle style;
        private final Palette<Colours> palette;
        private final ResourceLocation mark;
        private final WallpaperStyle wallpaper;
        private final TextKey tagline;
        private final TextKey slide;
        private final int memoryMb;
        private final List<Step> steps;

        Brand(final InstallerStyle style, final Palette<Colours> palette, final ResourceLocation mark,
              final WallpaperStyle wallpaper, final TextKey tagline, final TextKey slide, final int memoryMb,
              final List<Step> steps) {
            this.style = style;
            this.palette = palette;
            this.mark = mark;
            this.wallpaper = wallpaper;
            this.tagline = tagline;
            this.slide = slide;
            this.memoryMb = memoryMb;
            this.steps = steps;
        }

        Palette<Colours> palette() {
            return this.palette;
        }

        ResourceLocation mark() {
            return this.mark;
        }

        WallpaperStyle wallpaper() {
            return this.wallpaper;
        }

        TextKey tagline() {
            return this.tagline;
        }

        TextKey slide() {
            return this.slide;
        }

        int memoryMb() {
            return this.memoryMb;
        }

        List<Step> steps() {
            return this.steps;
        }

        /* The setup of that installer style; NixOS's for any other, which never reaches this page. */
        static Brand of(final InstallerStyle style) {
            for (final Brand brand : values()) {
                if (brand.style == style) {
                    return brand;
                }
            }
            return NIXOS;
        }
    }

    /** A step down the side and the page it stands for, or none for one the installer passes by itself. */
    private record Step(TextKey label, @Nullable InstallerPage page) {
    }

    /** A line of the configuration: its text, the value in it coloured as one, and what follows the value. */
    private record Code(String text, String value, String end) {
    }

    /** Something drawn that a click lands on, and what it does; the primary one is what Enter presses. */
    private record Hit(int x, int y, int w, int h, boolean primary, Runnable action) {
    }

    /** A piece of a disk's bar: where it starts, how big it is, what it is called and the colour it is drawn in. */
    private record Segment(long startMb, long sizeMb, String name, int colour) {
    }

    /** A disk's bar: its pieces in the order they lie, the megabytes they cover, and the line that names them. */
    private record Bar(List<Segment> pieces, long sizeMb, String legend) {

        static final Bar EMPTY = new Bar(List.of(), 1L, "");
    }

    /** A button: its word, whether it is the page's own, and what it does; a null action greys it out. */
    private record Button(TextKey label, boolean primary, @Nullable Runnable action) {
    }

    /** The window's colours, as each system's palette names them. */
    private record Colours(int side, int accent, int sideText, int bar, int window, int ink, int dim, int edge,
                           int face, int code, int codeText, int codeString, int codeValue, int slide, int shadow) {
    }
}
