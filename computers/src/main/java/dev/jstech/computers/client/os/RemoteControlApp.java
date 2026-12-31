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
import dev.jstech.computers.operation.payload.RemoteControlPayload;
import dev.jstech.computers.operation.payload.RemoteHostsPayload;
import dev.jstech.core.client.gui.component.Button;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Label;
import dev.jstech.core.client.gui.component.ListView;
import dev.jstech.core.client.gui.component.Panel;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Remote Control: the graphical route to the network's other machines. It lists what is reachable, the
 * rack servers above all, which have no screen of their own, and takes over the one you pick, putting its
 * session (POST, firmware, terminal or full desktop) on this monitor. The shell route is {@code ssh}; this
 * is the same reach for players who would rather point and click.
 */
@PaletteHolder
public final class RemoteControlApp implements IDesktopApp {

    private static final int ROW_H = 22;
    private static final long REFRESH_MS = 1_000L;
    /** This app's own colours: a reachable host up or down. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "app/remote_control",
            new Colours(0xFF3FA34D, 0xFFC04A3E));

    private final IHostAddress host;
    private final IHostAddress monitorPos;
    private OsSkin skin = OsSkin.fallback();
    private List<RemoteHostsPayload.Entry> hosts = List.of();
    private int selected = -1;
    private final Every refresh = new Every(REFRESH_MS);
    private int lastMouseX;
    private int lastMouseY;

    private static final ProgramWindows<RemoteControlApp> WINDOWS = new ProgramWindows<>();

    private final Panel root = new Panel();
    private final Label header;
    private final ListView<RemoteHostsPayload.Entry> hostList;
    private final Label emptyLabel;
    private final Button connect;

    public RemoteControlApp(final IHostAddress host, final IHostAddress monitorPos) {
        this.host = host;
        this.monitorPos = monitorPos;
        header = root.add(new Label(GameText.resolve(RemoteControlTexts.MACHINES), Label.Tone.DIM));
        hostList = root.add(new ListView<RemoteHostsPayload.Entry>(() -> hosts, ROW_H, this::renderHostRow)
                .setOnClick((index, button, mx, my) -> {
                    if (index >= 0) {
                        selected = index;
                    }
                }));
        emptyLabel = root.add(new Label(GameText.resolve(RemoteControlTexts.NONE_REACHABLE), Label.Tone.DIM));
        connect = root.add(new Button(() -> GameText.resolve(canConnect() ? RemoteControlTexts.TAKE_OVER
                : RemoteControlTexts.SELECT), this::takeOver));
        request();
    }

    /** Receives the reachable-host list the server sent for the windows of that computer. */
    public static void accept(final RemoteHostsPayload payload) {
        WINDOWS.each(payload.from(), window -> {
            // The machine picked stays picked wherever it stands in the new list; gone from it, none is.
            final RemoteHostsPayload.Entry picked = window.selected >= 0 && window.selected < window.hosts.size()
                    ? window.hosts.get(window.selected) : null;
            window.hosts = payload.hosts();
            window.selected = picked == null ? -1 : window.hostPositions().indexOf(picked.pos());
        });
    }

    private void request() {
        WINDOWS.ask(host, this, new RemoteControlPayload(host, monitorPos, 0L, RemoteControlPayload.ACTION_LIST));
    }

    private boolean canConnect() {
        return selected >= 0 && selected < hosts.size() && hosts.get(selected).running();
    }

    private void takeOver() {
        if (canConnect()) {
            PacketDistributor.sendToServer(new RemoteControlPayload(host, monitorPos, hosts.get(selected).pos(),
                    RemoteControlPayload.ACTION_CONNECT));
        }
    }

    @Override
    public String title() {
        return GameText.resolve(RemoteControlTexts.TITLE);
    }

    @Override
    public int defaultWidth() {
        return 260;
    }

    @Override
    public int defaultHeight() {
        return 168;
    }

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
    }

    @Override
    public void shares(final SharedFields fields) {
        fields.number("host", () -> this.selected, told -> this.selected = told).panel("page", this.root);
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y,
                              final int width, final int height, final int mouseX, final int mouseY,
                              final float partialTick) {
        if (!OffscreenDesktop.drawingFace() && refresh.due()) {
            request();
        }
        lastMouseX = mouseX;
        lastMouseY = mouseY;
        final UiContext ctx = new UiContext(skin, font, mouseX, mouseY, partialTick);
        header.setBounds(x + 4, y + 4, width - 8, 8);
        final int listY = y + 16;
        final int listH = height - 16 - 24;
        skin.panel(g, x + 2, listY, width - 4, listH);
        hostList.setVisible(!hosts.isEmpty());
        hostList.setBounds(x + 4, listY + 2, width - 10, Math.max(ROW_H, listH - 4));
        emptyLabel.setVisible(hosts.isEmpty());
        emptyLabel.setBounds(x + 8, listY + 8, width - 16, 8);
        connect.setBounds(x + width - 90, y + height - 20, 86, 16);
        connect.setEnabled(canConnect());
        connect.setPrimary(canConnect());
        root.render(g, ctx);
    }

    private void renderHostRow(final GuiGraphics g, final UiContext ctx, final RemoteHostsPayload.Entry entry, final int index,
                               final int x, final int y, final int w, final int h, final boolean hovered, final boolean selectedRow) {
        final Font font = ctx.font();
        final boolean sel = index == selected;
        if (sel || hovered) {
            g.fill(x, y, x + w, y + h, ctx.skin().listHover());
        }
        final String state = GameText.resolve(entry.running() ? RemoteControlTexts.UP : RemoteControlTexts.OFF);
        final int room = w - 12 - font.width(state);
        // By the name a player gave it first, its full name and address smaller under it, as every picker shows one.
        Draw.text(g, font, Texts.trim(font, shownName(entry), room), x + 4, y + 2, ctx.skin().listRowText(sel));
        Texts.small(g, font, Texts.trim(font, shownDetail(entry), Texts.smallFits(room)), x + 4, y + 12,
                ctx.skin().dim());
        final Colours c = PALETTE.get();
        Draw.text(g, font, state, x + w - 4 - font.width(state), y + 7, entry.running() ? c.up() : c.down());
    }

    /* The name a player gave the machine, or its hostname when it has none. */
    private static String shownName(final RemoteHostsPayload.Entry entry) {
        return entry.description().isBlank() ? entry.hostname() : entry.description();
    }

    /* Its full name (its hostname when the network knows no zone), its address and what it is and runs. */
    private static String shownDetail(final RemoteHostsPayload.Entry entry) {
        final String kind = GameText.resolve(entry.os().isEmpty() ? entry.type()
                : RemoteControlTexts.KIND_AND_SYSTEM.with(entry.type(), entry.os()));
        final String names = entry.fqdn().isEmpty() ? entry.hostname() : entry.fqdn();
        return entry.address().isEmpty() ? names + "   " + kind : names + "   " + entry.address() + "   " + kind;
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        root.mouseClicked(mouseX, mouseY, button);
    }

    /** Where each machine the list shows stands, top to bottom, for a test to read. */
    public List<Long> hostPositions() {
        final List<Long> out = new ArrayList<>();
        for (final RemoteHostsPayload.Entry entry : hosts) {
            out.add(entry.pos());
        }
        return out;
    }

    /** The desktop point on the row of the machine standing at {@code pos}, or null when the list has none. */
    @Nullable
    public int[] rowPoint(final long pos) {
        final int index = hostPositions().indexOf(pos);
        return index < 0 ? null : hostList.rowCenter(index);
    }

    /** The two lines the row of the machine standing at {@code pos} shows, or an empty list when it has none. */
    public List<String> rowLines(final long pos) {
        for (final RemoteHostsPayload.Entry entry : hosts) {
            if (entry.pos() == pos) {
                return List.of(shownName(entry), shownDetail(entry));
            }
        }
        return List.of();
    }

    /** The desktop point in the middle of the Take over button, from the last frame drawn. */
    public int[] takeOverPoint() {
        return connect.center();
    }

    @Override
    public void mouseReleased(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        root.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(final double delta) {
        return root.mouseScrolled(lastMouseX, lastMouseY, delta);
    }

    /** This app's own colours: a reachable host's state. */
    private record Colours(int up, int down) {
    }
}
