/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.gui.layout.PcElsewhereLayout;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.network.RemotePayload;
import dev.jstech.computers.remote.RemoteProtocol;
import dev.jstech.core.client.gui.component.Button;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * PC Elsewhere, the remote control of the Frames 95 days (computers/docs/design/programs.md): be a remote and call a
 * host, over the network or over the telephone line this computer's modem is on, its screen in sixteen colours beside
 * the list, grey and slow over the telephone. A host is a computer with PC Elsewhere on it, waiting for calls.
 */
@TextHolder
@PaletteHolder
public final class PcElsewhereApp extends RemoteViewerApp {

    private final TextField added = new TextField(RemotePayload.MOST_TEXT);
    private final Button add;
    private int selected;
    private Extra extra = Extra.NONE;
    private int left;
    private int top;

    static final TextKey TITLE = TextKey.of("jsc.pc_elsewhere.title", "PC Elsewhere - Remote Control");
    static final TextKey HEADING = TextKey.of("jsc.pc_elsewhere.heading", "Be a remote: call a host");
    static final TextKey CALL = TextKey.of("jsc.pc_elsewhere.call", "Call");
    static final TextKey ADD_HOST = TextKey.of("jsc.pc_elsewhere.add_host", "Add host...");
    static final TextKey PROPERTIES = TextKey.of("jsc.pc_elsewhere.properties", "Properties");
    static final TextKey ADD = TextKey.of("jsc.pc_elsewhere.add", "Call");
    static final TextKey HOST_NAME = TextKey.of("jsc.pc_elsewhere.host_name", "Host's name or number:");
    static final TextKey LAN = TextKey.of("jsc.pc_elsewhere.lan", "LAN · %s");
    static final TextKey WAN = TextKey.of("jsc.pc_elsewhere.wan", "WAN · %s");
    static final TextKey MODEM = TextKey.of("jsc.pc_elsewhere.modem", "Modem · %s");
    static final TextKey SIXTEEN = TextKey.of("jsc.pc_elsewhere.sixteen", "%s: 16 colours, %s");
    static final TextKey GREY = TextKey.of("jsc.pc_elsewhere.grey", "%s: grey, %s");
    static final TextKey NO_CALL = TextKey.of("jsc.pc_elsewhere.no_call", "No host called.");
    static final TextKey HOW_LAN = TextKey.of("jsc.pc_elsewhere.how_lan", "LAN");
    static final TextKey HOW_WAN = TextKey.of("jsc.pc_elsewhere.how_wan", "WAN");
    static final TextKey HOW_MODEM = TextKey.of("jsc.pc_elsewhere.how_modem", "Modem");
    static final TextKey DETAILS = TextKey.of("jsc.pc_elsewhere.details", "%s  ·  %s");
    static final TextKey HINT = TextKey.of("jsc.pc_elsewhere.hint",
            "Over the telephone line the picture is grey and slow; the host must be waiting for calls.");

    private static final TextKey[] BUTTONS = {CALL, ADD_HOST, PROPERTIES};
    private static final ResourceLocation PROGRAM = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
            "pc_elsewhere");
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "program/pc_elsewhere",
            new Colours(0xFFFFFFFF, 0xFF000080, 0xFFFFFFFF, 0xFFC0C0FF, 0xFF000000, 0xFF404040, 0xFF008080,
                    0xFF808080));

    public PcElsewhereApp(final IHostAddress host) {
        super(host);
        root.add(added.setOnCommit(this::connectTo));
        this.add = root.add(new Button(() -> GameText.resolve(ADD), () -> connectTo(added.edit())));
        PacketDistributor.sendToServer(new RemotePayload.TargetsAsk(host));
    }

    /** Calls the host in the list's {@code row}, for the client tests. */
    public void call(final int row) {
        selected = row;
        callSelected();
    }

    @Override
    public String title() {
        return GameText.resolve(TITLE);
    }

    @Override
    public ResourceLocation iconId() {
        return PROGRAM;
    }

    @Override
    public int defaultWidth() {
        return DesktopWindow.windowWidthFor(PcElsewhereLayout.WIDTH);
    }

    @Override
    public int defaultHeight() {
        return DesktopWindow.windowHeightFor(PcElsewhereLayout.HEIGHT);
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int w,
                              final int h, final int mouseX, final int mouseY, final float partialTick) {
        this.left = x;
        this.top = y;
        takeRefusal();
        final Colours c = PALETTE.get();
        skin.panel(g, x, y, w, h);
        Draw.text(g, font, GameText.resolve(HEADING), x + PcElsewhereLayout.PAD, y + PcElsewhereLayout.HEAD_Y,
                skin.text());
        drawList(g, font, c, x + PcElsewhereLayout.PAD, y + PcElsewhereLayout.LIST_Y);
        for (int n = 0; n < BUTTONS.length; n++) {
            final int bx = x + PcElsewhereLayout.buttonX(n);
            final int by = y + PcElsewhereLayout.BUTTON_Y;
            final boolean over = mouseX >= bx && mouseX < bx + PcElsewhereLayout.BUTTON_W && mouseY >= by
                    && mouseY < by + PcElsewhereLayout.BUTTON_H;
            skin.button(g, font, bx, by, PcElsewhereLayout.BUTTON_W, PcElsewhereLayout.BUTTON_H,
                    Texts.clip(font, GameText.resolve(BUTTONS[n]), PcElsewhereLayout.BUTTON_W - 4), over, false,
                    n == 0);
        }
        final int paneX = x + PcElsewhereLayout.PANE_X;
        final int paneY = y + PcElsewhereLayout.LIST_Y;
        final int paneW = PcElsewhereLayout.paneW(w);
        Draw.outline(g, paneX - 1, paneY - 1, paneW + 2, PcElsewhereLayout.LIST_H + 2, c.frame());
        final RemoteView view = view();
        paintSession(g, paneX, paneY, paneW, PcElsewhereLayout.LIST_H, mouseX, mouseY, partialTick);
        Draw.text(g, font, Texts.clip(font, caption(view), paneW), paneX, y + PcElsewhereLayout.CAPTION_Y,
                skin.text());
        drawExtra(g, font, x, y, w);
        final List<FormattedCharSequence> hint = font.split(GameText.component(HINT), w - 2 * PcElsewhereLayout.PAD);
        for (int line = 0; line < hint.size() && line < PcElsewhereLayout.HINT_LINES; line++) {
            Draw.text(g, font, hint.get(line), x + PcElsewhereLayout.PAD,
                    y + PcElsewhereLayout.HINT_Y + line * PcElsewhereLayout.LINE, c.dimInk());
        }
        root.render(g, new UiContext(skin, font, mouseX, mouseY, partialTick));
    }

    @Override
    protected RemoteProtocol protocol() {
        return RemoteProtocol.PC_ELSEWHERE;
    }

    @Override
    protected void chromeClicked(final double mouseX, final double mouseY, final int button) {
        final int listX = left + PcElsewhereLayout.PAD;
        final int listY = top + PcElsewhereLayout.LIST_Y;
        if (mouseX >= listX && mouseX < listX + PcElsewhereLayout.LIST_W && mouseY >= listY + 1
                && mouseY < listY + PcElsewhereLayout.LIST_H) {
            final int row = (int) ((mouseY - listY - 1) / PcElsewhereLayout.ROW);
            if (row < RemoteBar.targetsOf(host).size()) {
                selected = row;
            }
            return;
        }
        final int by = top + PcElsewhereLayout.BUTTON_Y;
        if (mouseY < by || mouseY >= by + PcElsewhereLayout.BUTTON_H) {
            return;
        }
        for (int n = 0; n < BUTTONS.length; n++) {
            final int bx = left + PcElsewhereLayout.buttonX(n);
            if (mouseX >= bx && mouseX < bx + PcElsewhereLayout.BUTTON_W) {
                switch (n) {
                    case 0 -> callSelected();
                    case 1 -> extra = extra == Extra.ADD ? Extra.NONE : Extra.ADD;
                    default -> extra = extra == Extra.DETAILS ? Extra.NONE : Extra.DETAILS;
                }
                return;
            }
        }
    }

    /* Calls the host chosen in the list. */
    private void callSelected() {
        final RemotePayload.Target target = target();
        if (target != null) {
            connectTo(target.fullName());
        }
    }

    @Nullable
    private RemotePayload.Target target() {
        final List<RemotePayload.Target> targets = RemoteBar.targetsOf(host);
        return selected >= 0 && selected < targets.size() ? targets.get(selected) : null;
    }

    /* The hosts, a row each: the picture, the name, and how it is reached. */
    private void drawList(final GuiGraphics g, final Font font, final Colours c, final int x, final int y) {
        g.fill(x, y, x + PcElsewhereLayout.LIST_W, y + PcElsewhereLayout.LIST_H, c.list());
        Draw.outline(g, x, y, PcElsewhereLayout.LIST_W, PcElsewhereLayout.LIST_H, c.frame());
        final List<RemotePayload.Target> targets = RemoteBar.targetsOf(host);
        for (int i = 0; i < targets.size() && i < PcElsewhereLayout.rows(); i++) {
            final RemotePayload.Target target = targets.get(i);
            final int ry = y + 1 + i * PcElsewhereLayout.ROW;
            final boolean picked = i == selected;
            if (picked) {
                g.fill(x + 1, ry, x + PcElsewhereLayout.LIST_W - 1, ry + PcElsewhereLayout.ROW, c.pick());
            }
            g.fill(x + 3, ry + 3, x + 3 + PcElsewhereLayout.ICON, ry + 3 + PcElsewhereLayout.ICON, c.icon());
            final int tx = x + 6 + PcElsewhereLayout.ICON;
            final int room = PcElsewhereLayout.LIST_W - (tx - x) - 3;
            Draw.text(g, font, Texts.clip(font, target.name(), room), tx, ry, picked ? c.pickInk() : c.ink());
            Draw.text(g, font, Texts.clip(font, how(target), room), tx, ry + 8, picked ? c.pickDim() : c.dimInk());
        }
    }

    /* Under the buttons: the host to add, or the chosen host's properties, and why the last call did not start. */
    private void drawExtra(final GuiGraphics g, final Font font, final int x, final int y, final int w) {
        final boolean adding = extra == Extra.ADD;
        added.setVisible(adding);
        add.setVisible(adding);
        final int ey = y + PcElsewhereLayout.EXTRA_Y;
        if (adding) {
            final String label = GameText.resolve(HOST_NAME);
            final int labelW = font.width(label) + 4;
            Draw.text(g, font, label, x + PcElsewhereLayout.PAD, ey + 2, skin.text());
            added.setBounds(x + PcElsewhereLayout.PAD + labelW, ey,
                    w - 2 * PcElsewhereLayout.PAD - labelW - PcElsewhereLayout.ADD_W - 4, PcElsewhereLayout.FIELD_H);
            add.setBounds(x + w - PcElsewhereLayout.PAD - PcElsewhereLayout.ADD_W, ey, PcElsewhereLayout.ADD_W,
                    PcElsewhereLayout.FIELD_H);
        } else if (extra == Extra.DETAILS && target() != null) {
            final RemotePayload.Target target = target();
            final String where = target.address().isEmpty() ? how(target) : target.address();
            Draw.text(g, font, Texts.clip(font, GameText.resolve(DETAILS.with(target.fullName(), where)),
                    w - 2 * PcElsewhereLayout.PAD), x + PcElsewhereLayout.PAD, ey + 2, skin.text());
        }
        if (refusal.isEmpty()) {
            return;
        }
        final int first = y + PcElsewhereLayout.refusalY(extra != Extra.NONE);
        final List<FormattedCharSequence> why = font.split(Component.literal(refusal), w - 2 * PcElsewhereLayout.PAD);
        for (int line = 0; line < why.size() && line < PcElsewhereLayout.REFUSAL_LINES; line++) {
            Draw.text(g, font, why.get(line), x + PcElsewhereLayout.PAD, first + line * PcElsewhereLayout.LINE,
                    skin.text());
        }
    }

    /* How a host is reached: its full name on the network, or the number its network answers at. */
    private static String how(final RemotePayload.Target target) {
        if (!target.number().isEmpty()) {
            return GameText.resolve(MODEM.with(target.number()));
        }
        return GameText.resolve((target.federated() ? WAN : LAN).with(target.fullName()));
    }

    /* The caption under the host's screen: its name, its colours and its line. */
    private String caption(@Nullable final RemoteView view) {
        if (view == null) {
            return GameText.resolve(NO_CALL);
        }
        final RemotePayload.Started session = view.session();
        final TextKey how = switch (session.line()) {
            case FIBRE, ETHERNET -> HOW_LAN;
            case WAN -> HOW_WAN;
            case TELEPHONE -> HOW_MODEM;
        };
        final String name = session.given().isBlank() ? session.name() : session.given();
        return GameText.resolve((session.line().grey() ? GREY : SIXTEEN).with(name, GameText.resolve(how)));
    }

    /** The line under the buttons: nothing, the host to add, or the chosen host's properties. */
    private enum Extra {
        NONE,
        ADD,
        DETAILS
    }

    /**
     * Frames 95's colours: the list's ground, the chosen row and its two inks, the ink and the dim ink, a host's
     * picture, and the sunken frames.
     */
    private record Colours(int list, int pick, int pickInk, int pickDim, int ink, int dimInk, int icon, int frame) {
    }
}
