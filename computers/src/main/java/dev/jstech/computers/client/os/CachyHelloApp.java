/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.TextWall;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.RequestWelcomePayload;
import dev.jstech.computers.operation.payload.WelcomePayload;
import dev.jstech.computers.operation.payload.WelcomeStartupPayload;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * CachyOS Hello, which CachyOS opens on its first start (computers/docs/design/operating-systems.md), as the approved
 * picture draws it: the mark and the welcome in CachyOS's teal, what the system runs, its six doors in two columns,
 * whether it comes up at every start, and where its packages come from.
 */
@PaletteHolder
@TextHolder
public final class CachyHelloApp implements IDesktopApp {

    private final IHostAddress host;
    /* Where each door was drawn last, {x, y, w, h}, with the program it opens. */
    private final List<Door> doors = new ArrayList<>();
    /* Whether the machine brings Hello up at every start: as a new system does, until the machine says otherwise. */
    private boolean showAtStart = true;
    private int[] startBox;

    /** Hello's colours, as the approved picture draws them. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "program/cachyos_hello",
            new Colours(0xFF1F2A2E, 0xFF00CCAA, 0xFF9FB8B2, 0xFF28383B, 0xFF3D5357, 0xFFE3F2EF));
    private static final ResourceLocation MARK =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "textures/gui/splash/cachyos_mark.png");
    private static final int MARK_TEX = 192;

    private static final TextKey TITLE = TextKey.of("jsc.program.cachyos_hello.title", "CachyOS Hello");
    private static final TextKey WELCOME = TextKey.of("jsc.program.cachyos_hello.welcome", "Welcome to CachyOS");
    private static final TextKey RUNS = TextKey.of("jsc.program.cachyos_hello.runs",
            "linux-cachyos 6.18  -  Plasma 6");
    private static final TextKey UPDATE = TextKey.of("jsc.program.cachyos_hello.update", "Update the system");
    private static final TextKey INSTALL = TextKey.of("jsc.program.cachyos_hello.install", "Install programs");
    private static final TextKey KERNELS = TextKey.of("jsc.program.cachyos_hello.kernels", "Kernel Manager");
    private static final TextKey CLEANER = TextKey.of("jsc.program.cachyos_hello.cleaner", "Package Cleaner");
    private static final TextKey GAMING = TextKey.of("jsc.program.cachyos_hello.gaming", "Gaming packages");
    private static final TextKey WIKI = TextKey.of("jsc.program.cachyos_hello.wiki", "Read the wiki");
    private static final TextKey AT_START = TextKey.of("jsc.program.cachyos_hello.at_start", "Show this at start");
    private static final TextKey PACKAGES = TextKey.of("jsc.program.cachyos_hello.packages",
            "pacman keeps the system; paru brings the Arch User Repository.");
    /*
     * Each door and what it opens on this machine: the terminal pacman and paru are typed in, the monitor that shows
     * the kernel at work, the disks the cleaner frees, and the help the wiki is read in.
     */
    private static final List<DoorSpec> DOORS = List.of(new DoorSpec(UPDATE, "command_prompt"),
            new DoorSpec(INSTALL, "command_prompt"), new DoorSpec(KERNELS, "system_monitor"),
            new DoorSpec(CLEANER, "disks"), new DoorSpec(GAMING, "command_prompt"), new DoorSpec(WIKI, "help_viewer"));
    private static final int PAD = 10;
    private static final int DOOR_H = 15;
    private static final List<CachyHelloApp> OPEN = new ArrayList<>();

    public CachyHelloApp(final IHostAddress host) {
        this.host = host;
        OPEN.add(this);
        PacketDistributor.sendToServer(new RequestWelcomePayload(host));
    }

    /** Hands a machine's answer to the windows open on it: whether its welcome comes up at the next start. */
    public static void accept(final WelcomePayload payload) {
        for (final CachyHelloApp app : List.copyOf(OPEN)) {
            if (app.host.equals(payload.hostPos())) {
                app.showAtStart = payload.showAtStartup();
            }
        }
    }

    @Override
    public void onClosed() {
        OPEN.remove(this);
    }

    @Override
    public void onRestored() {
        if (!OPEN.contains(this)) {
            OPEN.add(this);
        }
        PacketDistributor.sendToServer(new RequestWelcomePayload(this.host));
    }

    @Override
    public String title() {
        return GameText.resolve(TITLE.text());
    }

    @Override
    public int defaultWidth() {
        return 250;
    }

    @Override
    public int defaultHeight() {
        return 170;
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mouseX, final int mouseY, final float partialTick) {
        this.doors.clear();
        final Colours c = PALETTE.get();
        g.fill(x, y, x + width, y + height, c.ground());
        Draw.blended(() -> g.blit(MARK, x + PAD, y + PAD, 24, 24, 0.0F, 0.0F, MARK_TEX, MARK_TEX, MARK_TEX,
                MARK_TEX));
        Draw.textScaled(g, font, GameText.resolve(WELCOME.text()), x + PAD + 32, y + PAD + 2, c.accent(), 1.0F);
        TextWall.draw(g, font, GameText.resolve(RUNS.text()), x + PAD + 32, y + PAD + 15, c.dim());
        final int doorW = (width - 3 * PAD) / 2;
        for (int i = 0; i < DOORS.size(); i++) {
            final DoorSpec spec = DOORS.get(i);
            final int dx = x + PAD + (i % 2) * (doorW + PAD);
            final int dy = y + PAD + 36 + (i / 2) * (DOOR_H + 5);
            final boolean lit = mouseX >= dx && mouseX < dx + doorW && mouseY >= dy && mouseY < dy + DOOR_H;
            g.fill(dx, dy, dx + doorW, dy + DOOR_H, lit ? c.edge() : c.door());
            Draw.outline(g, dx, dy, doorW, DOOR_H, c.edge());
            TextWall.draw(g, font, GameText.resolve(spec.label().text()), dx + 6, dy + 5, c.ink());
            this.doors.add(new Door(spec.program(), new int[]{dx, dy, doorW, DOOR_H}));
        }
        final int by = y + height - 28;
        g.fill(x + PAD, by, x + PAD + 7, by + 7, this.showAtStart ? c.accent() : c.door());
        Draw.outline(g, x + PAD, by, 7, 7, c.edge());
        TextWall.draw(g, font, GameText.resolve(AT_START.text()), x + PAD + 11, by, c.ink());
        this.startBox = new int[]{x + PAD, by - 1, 90, 9};
        TextWall.draw(g, font, TextWall.clip(font, GameText.resolve(PACKAGES.text()), width - 2 * PAD), x + PAD,
                y + height - 14, c.dim());
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY,
                             final int button) {
        if (hit(this.startBox, mouseX, mouseY)) {
            this.showAtStart = !this.showAtStart;
            PacketDistributor.sendToServer(new WelcomeStartupPayload(this.host, this.showAtStart));
            return;
        }
        for (final Door door : this.doors) {
            if (hit(door.box(), mouseX, mouseY)) {
                ActiveDesktop.openProgramById(door.program());
                return;
            }
        }
    }

    private static boolean hit(final int[] box, final double mx, final double my) {
        return box != null && mx >= box[0] && mx < box[0] + box[2] && my >= box[1] && my < box[1] + box[3];
    }

    /** A door of Hello: its words and the program it opens, by the path of its id. */
    private record DoorSpec(TextKey label, String program) {
    }

    /** A door as it was drawn, {x, y, w, h}, with the program it opens. */
    private record Door(String program, int[] box) {
    }

    /** Hello's colours, as the palette above names them. */
    private record Colours(int ground, int accent, int dim, int door, int edge, int ink) {
    }
}
