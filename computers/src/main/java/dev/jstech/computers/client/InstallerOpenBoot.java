/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.gui.layout.CrashLayout;
import dev.jstech.computers.gui.layout.InstallerLayout;
import dev.jstech.computers.os.install.InstallerFlow;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;

/**
 * A JumpStart client's own console while a JumpStart server installs it (computers/docs/design/operating-systems.md):
 * the firmware's white screen with the maker's mark, the machine's banner, the {@code ok} prompt booting from the
 * network, the client finding its rules and profile on the server, and the install counting its packages under a
 * bar. Nobody answers anything: it takes no keys.
 */
@TextHolder
@PaletteHolder
final class InstallerOpenBoot implements IOwnInstallerPage {

    private final Supplier<InstallerMachine> machine;
    private InstallerFlow flow;

    static final TextKey BANNER = TextKey.of("jsc.installer.openboot.banner", "%s (%s), No Keyboard");
    static final TextKey MEMORY = TextKey.of("jsc.installer.openboot.memory",
            "OpenBoot 3.31, %s MB memory installed, Serial #%s.");
    static final TextKey ETHERNET = TextKey.of("jsc.installer.openboot.ethernet",
            "Ethernet address 8:0:20:%s, Host ID: 80%s.");
    static final TextKey PROMPT = TextKey.of("jsc.installer.openboot.prompt", "ok boot net - install");
    static final TextKey REBOOTING = TextKey.of("jsc.installer.openboot.rebooting",
            "Rebooting with command: boot net - install");
    static final TextKey DEVICE = TextKey.of("jsc.installer.openboot.device",
            "Boot device: %s  File and args: - install");
    static final TextKey KERNEL = TextKey.of("jsc.installer.openboot.kernel", "%s Version Generic %s-bit");
    static final TextKey CONFIGURING = TextKey.of("jsc.installer.openboot.configuring", "Configuring devices...");
    static final TextKey BOOTPARAMS = TextKey.of("jsc.installer.openboot.bootparams",
            "Using RPC Bootparams for network configuration information.");
    static final TextKey SEARCHING = TextKey.of("jsc.installer.openboot.searching",
            "Searching for JumpStart directory...");
    static final TextKey RULES = TextKey.of("jsc.installer.openboot.rules",
            "Using rules.ok from the install server's /export/config.");
    static final TextKey PROFILE = TextKey.of("jsc.installer.openboot.profile", "Using the profile for %s.");
    static final TextKey PREINSTALL = TextKey.of("jsc.installer.openboot.preinstall",
            "Executing JumpStart preinstall phase...");
    static final TextKey INSTALLING = TextKey.of("jsc.installer.openboot.installing",
            "Installing %s on %s:  %s %%  (%s of %s packages)");
    static final TextKey DONE = TextKey.of("jsc.installer.openboot.done",
            "Install complete. The system boots from its disk.");

    /* Where the firmware finds its network: on the PCI bus of the 64-bit machines, on the SBus of those before. */
    private static final String PCI_NETWORK = "/pci@1f,4000/network@1,1";
    private static final String SBUS_NETWORK = "/iommu/sbus/ledma@f,400010/le@f,c00000";
    private static final int WIDE = 64;
    /* The mark at the top left, an eight-pointed sun, a cell to a character. */
    private static final String[] MARK = {"#..#..#", ".#.#.#.", "..###..", "#######", "..###..", ".#.#.#.",
        "#..#..#"};
    private static final int MARK_CELL = 2;
    private static final int TEXT_X = 22;
    /* A boot line comes every few ticks, as the firmware and the kernel print them. */
    private static final int TICKS_A_LINE = 4;
    private static final int BAR_W = 200;
    private static final int BAR_H = 6;
    private static final int MB_A_PACKAGE = 6;
    private static final int FEWEST_PACKAGES = 40;
    private static final int SERIALS = 100_000_000;
    private static final int HEX_DIGITS = 0xFFFFFF;
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "installer/openboot",
            new Colours(0xFFFFFFFF, 0xFF000000, 0xFFE8A020, 0xFF5A3D8A));

    InstallerOpenBoot(final InstallerFlow flow, final Supplier<InstallerMachine> machine) {
        this.flow = flow;
        this.machine = machine;
    }

    @Override
    public void accept(final InstallerFlow given, final boolean samePage) {
        this.flow = given;
    }

    @Override
    public void paint(final GuiGraphics g, final Font font, final int x, final int y, final int ticksDone,
                      final int blink, final int mouseX, final int mouseY) {
        final Colours c = PALETTE.get();
        g.fill(x, y, x + InstallerLayout.WIDTH, y + InstallerLayout.HEIGHT, c.ground());
        final int markX = x + CrashLayout.CONSOLE_MARGIN;
        final int markY = y + CrashLayout.CONSOLE_MARGIN;
        for (int row = 0; row < MARK.length; row++) {
            for (int col = 0; col < MARK[row].length(); col++) {
                if (MARK[row].charAt(col) == '#') {
                    g.fill(markX + col * MARK_CELL, markY + row * MARK_CELL, markX + (col + 1) * MARK_CELL,
                            markY + (row + 1) * MARK_CELL, c.mark());
                }
            }
        }
        final int left = x + TEXT_X;
        int top = y + CrashLayout.CONSOLE_MARGIN;
        for (final String line : lines(ticksDone)) {
            TextWall.draw(g, font, line, left, top, c.ink());
            top += TextWall.ROW;
        }
        if (ticksDone >= bootTicks()) {
            final int permille = flow.permille(ticksDone);
            g.fill(left, top, left + BAR_W, top + BAR_H, c.ink());
            g.fill(left + 1, top + 1, left + BAR_W - 1, top + BAR_H - 1, c.ground());
            g.fill(left + 1, top + 1, left + 1 + (BAR_W - 2) * permille / 1000, top + BAR_H - 1, c.bar());
        }
    }

    @Override
    public boolean key(final int key, final int modifiers) {
        return false;
    }

    @Override
    public boolean typed(final char letter) {
        return false;
    }

    @Override
    public boolean click(final double mouseX, final double mouseY) {
        return false;
    }

    /* What the console shows by now: the banner, the boot lines one after another, then the install's count. */
    private List<String> lines(final int ticksDone) {
        final InstallerMachine m = machine.get();
        final int seed = flow.computerName().toLowerCase(Locale.ROOT).hashCode();
        final String hex = String.format(Locale.ROOT, "%06x", seed & HEX_DIGITS);
        final List<String> out = new ArrayList<>();
        out.add(GameText.resolve(BANNER.with(m.name(), m.cpu())));
        out.add(GameText.resolve(MEMORY.with(m.memoryMb(), Math.floorMod(seed, SERIALS))));
        out.add(GameText.resolve(ETHERNET.with(hex.substring(0, 2) + ":" + hex.substring(2, 4) + ":"
                + hex.substring(4), hex)));
        out.add("");
        final List<String> boot = List.of(GameText.resolve(PROMPT), GameText.resolve(REBOOTING),
                GameText.resolve(DEVICE.with(m.bits() >= WIDE ? PCI_NETWORK : SBUS_NETWORK)),
                GameText.resolve(KERNEL.with(flow.systemName(), m.bits())),
                GameText.resolve(CONFIGURING), GameText.resolve(BOOTPARAMS), GameText.resolve(SEARCHING),
                GameText.resolve(RULES), GameText.resolve(PROFILE.with(flow.computerName())),
                GameText.resolve(PREINSTALL));
        final int shown = Math.min(boot.size(), ticksDone / TICKS_A_LINE + 1);
        out.addAll(boot.subList(0, shown));
        if (ticksDone >= bootTicks()) {
            out.add("");
            final int permille = flow.permille(ticksDone);
            if (permille >= 1000) {
                out.add(GameText.resolve(DONE));
            } else {
                final int total = Math.max(FEWEST_PACKAGES, flow.footprintMb() / MB_A_PACKAGE);
                out.add(GameText.resolve(INSTALLING.with(flow.systemName(), flow.computerName(), permille / 10,
                        total * permille / 1000, total)));
            }
        }
        return out;
    }

    /* How long the firmware and the kernel take to print their lines before the count starts. */
    private static int bootTicks() {
        return 10 * TICKS_A_LINE;
    }

    /** The console's colours: its white ground, its ink, the maker's mark and the install's bar. */
    private record Colours(int ground, int ink, int mark, int bar) {
    }
}
