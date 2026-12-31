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
import dev.jstech.computers.operation.payload.desktop.NetInstallPayload;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Ignis-UX on PK-UX (computers/docs/design/operating-systems.md): the clients the install server names, each a
 * monitor with its name, how far it has got (waiting, booting, installing, done) and its install's progress, three to
 * a row, and the depot and how many install at once in the status bar.
 */
@PaletteHolder
@TextHolder
public final class IgnisUxApp implements IMenuedApp {

    private static final Set<IgnisUxApp> OPEN = new HashSet<>();

    private final IHostAddress host;
    private NetInstallPayload view;
    private long askedAt = Long.MIN_VALUE;
    private OsSkin skin = OsSkin.fallback();
    private final AppIcons icons = new AppIcons("ignis_ux");
    private final ProgramMenus menus = new ProgramMenus(this, "ignis_ux").file(FILE, List::of)
            .add(ACTIONS, () -> List.of(ProgramMenus.refresh(this::ask))).help(HELP);

    private static final int MENU_H = ProgramMenus.HEIGHT;
    private static final int STATUS_H = 11;
    private static final int CELL_W = 140;
    private static final int CELL_H = 52;
    private static final long ASK_EVERY_TICKS = 20L;
    /** Ignis-UX's colours: the monitors, the bar going, the bar done, the stage words. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "program/ignis_ux",
            new Colours(0xFF3C4450, 0xFF3A7ED8, 0xFF3C6E9A, 0xFF2E8A3A, 0xFFEEEAE0, 0xFF5A6A80));

    private static final TextKey TITLE = TextKey.of("jsc.ignis_ux.title", "Ignis-UX");
    private static final TextKey FILE = TextKey.of("jsc.ignis_ux.file", "File");
    private static final TextKey ACTIONS = TextKey.of("jsc.ignis_ux.actions", "Actions");
    private static final TextKey HELP = TextKey.of("jsc.ignis_ux.help", "Help");
    private static final TextKey INSTALLING_LINE = TextKey.of("jsc.ignis_ux.installing_line",
            "Clients installing %s");
    private static final TextKey NOT_SERVER = TextKey.of("jsc.ignis_ux.not_server",
            "This server is no install server yet: make_depots sets it up, add_new_client names a client.");
    private static final TextKey NO_CLIENTS = TextKey.of("jsc.ignis_ux.no_clients",
            "No client named yet: add_new_client <host> names one.");
    private static final TextKey STATUS = TextKey.of("jsc.ignis_ux.status",
            "Depot /var/opt/ignis/depots   %s at once: the network carries it");
    private static final TextKey WAITING = TextKey.of("jsc.ignis_ux.waiting", "Waiting");
    private static final TextKey BOOTING = TextKey.of("jsc.ignis_ux.booting", "Booting");
    private static final TextKey INSTALLING = TextKey.of("jsc.ignis_ux.installing", "Installing");
    private static final TextKey DONE = TextKey.of("jsc.ignis_ux.done", "Done");
    /* Each stage's word. */
    private static final Map<NetInstallPayload.Stage, TextKey> STAGES = new EnumMap<>(Map.of(
            NetInstallPayload.Stage.WAITING, WAITING, NetInstallPayload.Stage.BOOTING, BOOTING,
            NetInstallPayload.Stage.INSTALLING, INSTALLING, NetInstallPayload.Stage.DONE, DONE));

    public IgnisUxApp(final IHostAddress host) {
        this.host = host;
        OPEN.add(this);
        ask();
    }

    /** An install server's clients came back: each open window on that server takes them. */
    public static void accept(final NetInstallPayload payload) {
        for (final IgnisUxApp app : List.copyOf(OPEN)) {
            if (app.host.equals(payload.hostPos())) {
                app.view = payload;
            }
        }
    }

    @Override
    public String title() {
        return GameText.resolve(TITLE);
    }

    @Override
    public int defaultWidth() {
        return 440;
    }

    @Override
    public int defaultHeight() {
        return 250;
    }

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mouseX, final int mouseY, final float partialTick) {
        final Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && mc.level.getGameTime() - askedAt >= ASK_EVERY_TICKS) {
            ask();
        }
        g.fill(x, y, x + width, y + height, skin.windowBg());
        final Colours c = PALETTE.get();
        final boolean server = view != null && !view.system().isEmpty();
        Draw.text(g, font, server ? GameText.resolve(INSTALLING_LINE.with(view.system())) : "", x + 4, y + MENU_H + 2,
                skin.text());
        final int top = y + MENU_H + 13;
        final int bottom = y + height - STATUS_H;
        skin.field(g, x + 2, top, width - 4, bottom - top - 1, false);
        if (view != null && !server) {
            Draw.text(g, font, Texts.clip(font, GameText.resolve(NOT_SERVER), width - 16), x + 8, top + 6, skin.dim());
        } else if (view != null && view.clients().isEmpty()) {
            Draw.text(g, font, GameText.resolve(NO_CLIENTS), x + 8, top + 6, skin.dim());
        } else if (view != null) {
            final int columns = Math.max(1, (width - 12) / CELL_W);
            for (int i = 0; i < view.clients().size(); i++) {
                final int cx = x + 8 + (i % columns) * CELL_W;
                final int cy = top + 6 + (i / columns) * CELL_H;
                if (cy + CELL_H > bottom) {
                    break;
                }
                drawClient(g, font, c, view.clients().get(i), cx, cy);
            }
        }
        int installing = 0;
        if (view != null) {
            for (final NetInstallPayload.Client client : view.clients()) {
                installing += client.stage() == NetInstallPayload.Stage.INSTALLING ? 1 : 0;
            }
        }
        skin.statusBar(g, x, bottom, width, STATUS_H);
        Draw.text(g, font, GameText.resolve(STATUS.with(installing)), x + 4, bottom + 2, skin.text());
        menus.render(g, new UiContext(skin, font, mouseX, mouseY, partialTick), x, y, width, height);
    }

    @Override
    public ProgramMenus menus() {
        return menus;
    }

    @Override
    public void onClosed() {
        OPEN.remove(this);
    }

    private void ask() {
        final Minecraft mc = Minecraft.getInstance();
        askedAt = mc.level == null ? 0L : mc.level.getGameTime();
        PacketDistributor.sendToServer(NetInstallPayload.asking(host));
    }

    /* One client: a monitor, its name and stage, its progress bar and percent. */
    private void drawClient(final GuiGraphics g, final Font font, final Colours c,
                            final NetInstallPayload.Client client, final int x, final int y) {
        icons.draw(g, "client", skin.iconSet(), x + 5, y + 2, 16);
        Draw.text(g, font, client.name(), x + 32, y + 1, skin.text());
        final boolean done = client.stage() == NetInstallPayload.Stage.DONE;
        Draw.text(g, font, GameText.resolve(STAGES.get(client.stage())), x + 32, y + 11, done ? c.done() : c.stage());
        final int barW = CELL_W - 40;
        g.fill(x, y + 26, x + barW, y + 31, c.track());
        Draw.outline(g, x, y + 26, barW, 5, skin.edge());
        g.fill(x + 1, y + 27, x + 1 + (barW - 2) * client.percent() / 100, y + 30, done ? c.done() : c.bar());
        Draw.text(g, font, client.percent() + " %", x + barW + 4, y + 24, skin.text());
    }

    /** Ignis-UX's colours. */
    public record Colours(int monitor, int screen, int bar, int done, int track, int stage) {
    }
}
