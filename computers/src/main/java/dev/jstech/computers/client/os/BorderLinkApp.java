/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.WanGatewayBlockEntity;
import dev.jstech.computers.gui.layout.BorderLinkLayout;
import dev.jstech.computers.hardware.WanCardSpec;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.wan.BorderLinkLinkPayload;
import dev.jstech.computers.operation.payload.wan.BorderLinkRequestPayload;
import dev.jstech.computers.operation.payload.wan.BorderLinkStatePayload;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.wan.BorderLink;
import dev.jstech.computers.wan.IciLinks;
import dev.jstech.computers.wan.PortSettings;
import dev.jstech.computers.wan.WanMode;
import dev.jstech.computers.wan.WanRight;
import dev.jstech.core.client.gui.component.Button;
import dev.jstech.core.client.gui.component.Checkbox;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Panel;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.jstechseries.network.DataLine;
import dev.jstech.core.jstechseries.network.DataLink;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.UnaryOperator;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * Nouvell BorderLink's window on the Frames desktops of a WAN Gateway Computer (computers/docs/design/network.md):
 * the gateway's four ports with the line in each, the gateway at its far end, whether the line extends this network or
 * federates two, and whether it is up; under them the port picked, what the network at its far end may do here,
 * whether the port relays for other networks, and whether it is on.
 *
 * <p>The switches are changed here and reach the gateway on Apply or OK, as a properties window's do; Cancel leaves
 * them as the gateway has them. The window asks the gateway how its lines stand every second.
 */
@PaletteHolder
public final class BorderLinkApp implements IDesktopApp {

    private final IHostAddress host;
    private final boolean statusBar;
    private final Panel root = new Panel();
    /* The rights' switches, in the order the window lays them out: two to a row. */
    private final List<Checkbox> rights = new ArrayList<>();
    private final Checkbox relay;
    private final Checkbox on;
    private final Button[] buttons = new Button[3];
    /* An interdimensional port's address field and its Link or Unlink button. */
    private final TextField linkField;
    private final Button linkButton;
    /* The port and address the field last showed, so it follows a newly picked port and not the player's typing. */
    private int linkShownFor = -1;
    private String linkShown = "";
    /* The address dialled from here that no answer has come of yet, its port, when, and what the port said before. */
    private String dialled = "";
    private int diallingOn;
    private long dialledAt;
    private Text saidBefore = Text.EMPTY;
    /* The switches changed here and not yet applied, by port; -1 for a port left as the gateway has it. */
    private final int[] pending = new int[PORTS];
    /*
     * The switches applied here that the gateway has not yet shown back, by port; -1 for none. They stay what the
     * window shows until an answer carries them: an answer asked for before Apply and come after it carried the old
     * switches, and the window fell back to them, so the next box ticked was worked out from what was no longer so.
     */
    private final int[] applied = new int[PORTS];
    private long appliedAt;
    @Nullable
    private BorderLinkStatePayload state;
    private int selected = 1;
    private long askedAt;
    private boolean closing;
    /* Showing a manual's example, which asks no gateway anything. */
    private boolean example;
    /* Where the content stood when last drawn, which a click on the list of ports is read against. */
    private int left;
    private int top;
    /* The content's right edge as last drawn, which a line of text is cut short at. */
    private int right;
    /* How much more room than the least it had when last drawn: the list takes the width, the foot goes down. */
    private int wider;
    private int taller;
    private OsSkin skin = OsSkin.fallback();

    private static final int PORTS = 4;
    private static final long ASK_MS = 1_000L;
    /* How long an address dialled is waited for before what the gateway says is taken as its answer. */
    private static final long DIAL_MILLIS = 2_500L;
    /* How long switches applied wait for the gateway to show them back before its own word is taken again. */
    private static final long APPLIED_HOLD_MS = 3_000L;
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "app/borderlink",
            new Colours(0xFF10A010, 0xFFC42B1C));

    /*
     * The gateways' last answers, by gateway: the window at the screen and the same window on a monitor's face read
     * them alike, so a face shows the ports as soon as any answer has come, and keeps them between two.
     */
    private static final Map<IHostAddress, BorderLinkStatePayload> ANSWERS = new LinkedHashMap<>(16, 0.75F, true) {
        @Override
        protected boolean removeEldestEntry(final Map.Entry<IHostAddress, BorderLinkStatePayload> eldest) {
            return size() > KEPT_ANSWERS;
        }
    };
    /* How many gateways' answers are kept: more than a player ever has in sight. */
    private static final int KEPT_ANSWERS = 64;
    /* The Moon, which the examples dial and J's Space marks against links between dimensions. */
    private static final ResourceKey<Level> MOON = ResourceKey.create(Registries.DIMENSION,
            ResourceLocation.fromNamespaceAndPath("jsspace", "moon"));

    public BorderLinkApp(final IHostAddress host, final ResourceLocation desktopId) {
        this.host = host;
        this.statusBar = desktopId != null && "frames_7".equals(desktopId.getPath());
        Arrays.fill(this.pending, -1);
        Arrays.fill(this.applied, -1);
        for (final WanRight right : WanRight.values()) {
            this.rights.add(this.root.add(new Checkbox(
                    () -> GameText.resolve(BorderLinkTexts.rightLabel(right)), () -> settings().allows(right),
                    () -> edit(s -> s.with(right, !s.allows(right))))).setBoxSize(BorderLinkLayout.CHECK_BOX));
        }
        this.relay = this.root.add(new Checkbox(() -> GameText.resolve(BorderLinkTexts.RELAY),
                () -> settings().relay(), () -> edit(s -> s.withRelay(!s.relay()))))
                .setBoxSize(BorderLinkLayout.CHECK_BOX);
        this.on = this.root.add(new Checkbox(() -> GameText.resolve(BorderLinkTexts.PORT_ON),
                () -> settings().on(), () -> edit(s -> s.withOn(!s.on())))).setBoxSize(BorderLinkLayout.CHECK_BOX);
        this.buttons[0] = this.root.add(new Button(GameText.resolve(BorderLinkTexts.OK), () -> {
            apply();
            this.closing = true;
        }));
        this.buttons[1] = this.root.add(new Button(GameText.resolve(BorderLinkTexts.CANCEL),
                () -> this.closing = true));
        this.buttons[2] = this.root.add(new Button(GameText.resolve(BorderLinkTexts.APPLY), this::apply));
        this.linkField = this.root.add(new TextField(WanGatewayBlockEntity.MOST_ICI_TARGET));
        this.linkButton = this.root.add(new Button(() -> GameText.resolve(linked() ? BorderLinkTexts.UNLINK
                : BorderLinkTexts.LINK), this::link));
        // The window asks as it is first drawn, at its screen or on a face, so one made for a face asks from there.
    }

    /** Keeps the gateway's answer for every window showing it, at its screen or on a monitor's face. */
    public static void accept(final BorderLinkStatePayload payload) {
        ANSWERS.put(payload.hostPos(), payload);
    }

    /** Forgets every gateway's answer, as a world is left. */
    public static void forget() {
        ANSWERS.clear();
    }

    /**
     * {@code ports}: a Standard gateway of a network called Workshop with a line on each of three ports, a federation
     * up whose far network may take, send and fill its orders here, an extension up, a federation down, and a port
     * with no card, as a manual pictures it.
     */
    @Override
    public void showExample(final String example) {
        if (example.startsWith("ici_")) {
            iciExample(example);
            return;
        }
        if (!"ports".equals(example)) {
            return;
        }
        final PortSettings fills = PortSettings.NEW.with(WanRight.TAKE, true).with(WanRight.SEND, true)
                .with(WanRight.FILL, true);
        this.example = true;
        this.state = new BorderLinkStatePayload(this.host, "workshop-gw", "Workshop",
                BorderLink.version(HardwareEra.STANDARD), List.of(
                examplePort(WanGatewayBlockEntity.LINE_UP, WanMode.FEDERATION, HardwareEra.STANDARD, "harbour-gw",
                        "7c1e", "Harbour", fills),
                examplePort(WanGatewayBlockEntity.LINE_UP, WanMode.EXTENSION, HardwareEra.TRANSITION, "mill-gw", "",
                        "", PortSettings.NEW),
                examplePort(WanGatewayBlockEntity.LINE_DOWN, WanMode.FEDERATION, HardwareEra.LEGACY, "quarry-gw",
                        "b40d", "Quarry", PortSettings.NEW),
                new BorderLinkStatePayload.Port((byte) WanGatewayBlockEntity.LINE_NONE, (byte) WanMode.NONE.id(),
                        "", "", "", "", PortSettings.NEW.bits())), List.of());
    }

    @Override
    public String title() {
        final String name = ProgramClient.nameOf(Programs.BORDERLINK);
        final BorderLinkStatePayload shown = shown();
        return shown == null ? name : name + " " + shown.version();
    }

    /* The window's own size is the layout's with the frame round it, or OK, Cancel and Apply fall under its edge. */
    @Override
    public int defaultWidth() {
        return DesktopWindow.windowWidthFor(BorderLinkLayout.W);
    }

    @Override
    public int defaultHeight() {
        return DesktopWindow.windowHeightFor(BorderLinkLayout.height(this.statusBar, interdimensional()));
    }

    @Override
    public int minWidth() {
        return DesktopWindow.windowWidthFor(BorderLinkLayout.W);
    }

    /* A gateway with an interdimensional port has a taller window, for that port's own rows. */
    @Override
    public int minHeight() {
        return DesktopWindow.windowHeightFor(BorderLinkLayout.height(this.statusBar, interdimensional()));
    }

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
    }

    @Override
    public void shares(final SharedFields fields) {
        // Whose link stands in the field goes along, or the port picked would put its own over what is being typed.
        fields.number("port", () -> this.selected, told -> this.selected = Math.clamp(told, 0, PORTS))
                .number("link_of", () -> this.linkShownFor, told -> this.linkShownFor = told)
                .text("link", () -> this.linkShown, told -> this.linkShown = told)
                .panel("page", this.root);
    }

    @Override
    public boolean wantsToClose() {
        return this.closing;
    }

    @Override
    public void onRestored() {
        if (!OffscreenDesktop.drawingFace()) {
            ask();
        }
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mouseX, final int mouseY, final float partialTick) {
        this.left = x;
        this.top = y;
        this.right = x + width - 4;
        this.wider = Math.max(0, width - BorderLinkLayout.W);
        this.taller = Math.max(0, height - BorderLinkLayout.height(this.statusBar, interdimensional()));
        // A face in the world asks too, less often and from near enough; a manual's example asks nothing.
        if (!this.example && FaceReach.due(this.host, this.askedAt, Util.getMillis(), ASK_MS)) {
            ask();
        }
        this.state = shown();
        settleApplied();
        g.fill(x, y, x + width, y + height, this.skin.windowBg());
        final BorderLinkStatePayload shown = this.state;
        final boolean known = shown != null && shown.ports().size() == PORTS;
        for (final Checkbox box : this.rights) {
            box.setVisible(false);
        }
        this.relay.setVisible(false);
        this.on.setVisible(false);
        this.linkField.setVisible(false);
        this.linkButton.setVisible(false);
        if (!known) {
            text(g, font, BorderLinkTexts.ASKING.text(), x + BorderLinkLayout.HEADER_X, y + BorderLinkLayout.HEADER_Y,
                    this.skin.dim());
        } else {
            // The gateway and the network it stands on; the window's title names BorderLink and its version.
            text(g, font, shown.networkName().isEmpty() ? BorderLinkTexts.HEADER.with(shown.name(), PORTS,
                    ProgramClient.nameOf(Programs.BORDERLINK), shown.version())
                    : BorderLinkTexts.HEADER_ON.with(shown.name(), shown.networkName(), PORTS),
                    x + BorderLinkLayout.HEADER_X, y + BorderLinkLayout.HEADER_Y, this.skin.dim());
            ports(g, font, x + BorderLinkLayout.LIST_X, y + BorderLinkLayout.LIST_Y, shown, mouseX, mouseY);
            detail(g, font, x, y, shown.ports().get(this.selected - 1));
            footer(g, font, x, y, width, shown);
        }
        final int foot = BorderLinkLayout.shift(interdimensional()) + this.taller;
        for (int i = 0; i < this.buttons.length; i++) {
            this.buttons[i].setBounds(x + BorderLinkLayout.BUTTON_X[i] + this.wider,
                    y + BorderLinkLayout.BUTTONS_Y + foot, BorderLinkLayout.BUTTON_W, BorderLinkLayout.BUTTON_H);
        }
        this.buttons[2].setEnabled(dirty());
        this.root.render(g, new UiContext(this.skin, font, mouseX, mouseY, partialTick));
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        if (this.root.mouseClicked(mouseX, mouseY, button)) {
            return;
        }
        // A click on a row of the list picks that port.
        final double rowsTop = this.top + BorderLinkLayout.LIST_Y + BorderLinkLayout.LIST_HEAD + 1;
        final int row = (int) Math.floor((mouseY - rowsTop) / BorderLinkLayout.ROW);
        final boolean across = mouseX >= this.left + BorderLinkLayout.LIST_X
                && mouseX < this.left + BorderLinkLayout.LIST_X + BorderLinkLayout.LIST_W + this.wider;
        if (across && mouseY >= rowsTop && row >= 0 && row < PORTS) {
            this.selected = row + 1;
        }
    }

    @Override
    public void mouseReleased(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        this.root.mouseReleased(mouseX, mouseY, button);
    }

    /* An interdimensional port's address is typed in its field. */
    @Override
    public boolean takesTyping() {
        return this.linkField.visible() && IDesktopApp.typingIn(this.root);
    }

    @Override
    public boolean charTyped(final char c) {
        return this.linkField.visible() && this.root.charTyped(c);
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        return this.linkField.visible() && this.root.keyPressed(key, scanCode, modifiers);
    }

    // what the client tests read and click

    /** Picks port {@code port}, as a click on its row does. */
    public void pickPort(final int port) {
        this.selected = Math.max(1, Math.min(PORTS, port));
    }

    /** The centre of the address field of the picked interdimensional port, or null while it is hidden. */
    @Nullable
    public int[] linkFieldPoint() {
        return this.linkField.visible() ? this.linkField.center() : null;
    }

    /** The centre of its Link or Unlink button, or null while it is hidden. */
    @Nullable
    public int[] linkButtonPoint() {
        return this.linkButton.visible() ? this.linkButton.center() : null;
    }

    /** The state of port {@code port} as the gateway last said it, or -1 before it has. */
    public int portState(final int port) {
        final BorderLinkStatePayload shown = shown();
        return shown == null || shown.ports().size() != PORTS ? -1 : shown.ports().get(port - 1).state();
    }

    /* The list of ports: a heading row, then each port with its line, far end, mode and state. */
    private void ports(final GuiGraphics g, final Font font, final int x, final int y,
                       final BorderLinkStatePayload shown, final int mouseX, final int mouseY) {
        final int w = BorderLinkLayout.LIST_W + this.wider;
        this.skin.field(g, x, y, w, BorderLinkLayout.LIST_H, false);
        g.fill(x + 1, y + 1, x + w - 1, y + BorderLinkLayout.LIST_HEAD, this.skin.panelBg());
        g.fill(x + 1, y + BorderLinkLayout.LIST_HEAD, x + w - 1, y + BorderLinkLayout.LIST_HEAD + 1,
                this.skin.edge());
        final TextKey[] headings = {BorderLinkTexts.COLUMN_PORT, BorderLinkTexts.COLUMN_LINE,
                BorderLinkTexts.COLUMN_FAR, BorderLinkTexts.COLUMN_MODE, BorderLinkTexts.COLUMN_STATE};
        for (int c = 0; c < headings.length; c++) {
            text(g, font, headings[c].text(), x + BorderLinkLayout.column(c, this.wider), y + 2, this.skin.dim());
        }
        final Colours colours = PALETTE.get();
        for (int i = 0; i < PORTS; i++) {
            final BorderLinkStatePayload.Port port = shown.ports().get(i);
            final int ry = y + BorderLinkLayout.LIST_HEAD + 1 + i * BorderLinkLayout.ROW;
            final boolean picked = i + 1 == this.selected;
            final boolean hovered = mouseX >= x && mouseX < x + w && mouseY >= ry
                    && mouseY < ry + BorderLinkLayout.ROW;
            this.skin.listRow(g, x + 1, ry, w - 2, BorderLinkLayout.ROW, hovered, picked);
            final int ink = this.skin.listRowText(picked);
            final int ty = ry + 2;
            text(g, font, Text.literal(String.valueOf(i + 1)), x + BorderLinkLayout.column(0, this.wider), ty, ink);
            if (!port.hasCard()) {
                text(g, font, BorderLinkTexts.NO_CARD.text(), x + BorderLinkLayout.column(1, this.wider), ty,
                        picked ? ink : this.skin.dim());
                continue;
            }
            cell(g, font, BorderLinkTexts.lineName(port), x, 1, ty, ink);
            cell(g, font, BorderLinkTexts.farEnd(port), x, 2, ty, ink);
            cell(g, font, BorderLinkTexts.modeName(port), x, 3, ty, ink);
            // On Frames 95 the picked row is navy, which neither green nor red reads on: its state takes the row's ink.
            final int stateInk = picked && this.skin.form() == OsSkin.Form.BEVEL ? ink
                    : port.up() ? colours.up() : colours.down();
            final TextKey stateWord = port.up() ? BorderLinkTexts.UP
                    : port.state() == WanGatewayBlockEntity.LINE_NO_LINK ? BorderLinkTexts.NO_LINK
                    : BorderLinkTexts.DOWN;
            // The last column runs to the list's edge, further than the window's text otherwise goes.
            final int stateX = BorderLinkLayout.column(4, this.wider);
            Draw.text(g, font, Texts.clip(font, GameText.resolve(stateWord), w - stateX - 2), x + stateX, ty,
                    stateInk);
        }
    }

    /* The port picked: its far end and line, then its switches, which vanish for a port with no card. */
    private void detail(final GuiGraphics g, final Font font, final int x, final int y,
                        final BorderLinkStatePayload.Port port) {
        final int tx = x + BorderLinkLayout.LIST_X;
        final int ink = this.skin.text();
        if (!port.hasCard()) {
            text(g, font, BorderLinkTexts.PORT_NO_CARD.with(this.selected), tx, y + BorderLinkLayout.DETAIL_Y, ink);
            text(g, font, BorderLinkTexts.PUT_A_CARD.text(), tx, y + BorderLinkLayout.INFO_Y, this.skin.dim());
            return;
        }
        final String farEnd = BorderLinkTexts.farEnd(port);
        final int shift = BorderLinkLayout.shift(port.interdimensional());
        if (port.interdimensional()) {
            ici(g, font, x, y, port);
        } else {
            federatedHead(g, font, tx, y, port);
        }
        text(g, font, BorderLinkTexts.WHAT_MAY.with(farEnd.isEmpty() ? BorderLinkTexts.THE_FAR_SIDE.text()
                : Text.literal(farEnd)), tx, y + BorderLinkLayout.RIGHTS_Y + shift, ink);
        placeSwitches(x, y + shift);
    }

    /* A port on a line: the network at its far end and the gateway there, then the line, its speed and where. */
    private void federatedHead(final GuiGraphics g, final Font font, final int tx, final int y,
                               final BorderLinkStatePayload.Port port) {
        final Text head = BorderLinkTexts.federated(port) && !port.far().isEmpty()
                ? BorderLinkTexts.PORT_FAR_VIA.with(this.selected, port.farNetwork(), port.far())
                : !port.far().isEmpty() ? BorderLinkTexts.PORT_FAR.with(this.selected, port.far())
                : BorderLinkTexts.PORT_NOTHING.with(this.selected);
        text(g, font, head, tx, y + BorderLinkLayout.DETAIL_Y, this.skin.text());
        text(g, font, BorderLinkTexts.INFO.with(BorderLinkTexts.lineName(port), port.speed(),
                BorderLinkTexts.where(port)), tx, y + BorderLinkLayout.INFO_Y, this.skin.dim());
    }

    /* The picked port's switches, its rights in two columns and then Relay and On, from {@code y} down. */
    private void placeSwitches(final int x, final int y) {
        for (int i = 0; i < this.rights.size(); i++) {
            this.rights.get(i).setBounds(x + BorderLinkLayout.checkX(i % 2, this.wider),
                    y + BorderLinkLayout.CHECK_Y[i / 2], BorderLinkLayout.CHECK_W, BorderLinkLayout.CHECK_H);
            this.rights.get(i).setVisible(true);
        }
        this.relay.setBounds(x + BorderLinkLayout.checkX(0, this.wider), y + BorderLinkLayout.SWITCHES_Y,
                BorderLinkLayout.RELAY_W, BorderLinkLayout.CHECK_H);
        this.relay.setVisible(true);
        this.on.setBounds(x + BorderLinkLayout.checkX(1, this.wider), y + BorderLinkLayout.SWITCHES_Y,
                BorderLinkLayout.ON_W, BorderLinkLayout.CHECK_H);
        this.on.setVisible(true);
    }

    /*
     * An interdimensional port: its name, Link to with the address it dials and Link or Unlink, then what the link does
     * or why it does not, in the down colour while it is not up.
     */
    private void ici(final GuiGraphics g, final Font font, final int x, final int y,
                     final BorderLinkStatePayload.Port port) {
        final int tx = x + BorderLinkLayout.LIST_X;
        text(g, font, BorderLinkTexts.PORT_ICI.with(this.selected), tx, y + BorderLinkLayout.DETAIL_Y,
                this.skin.text());
        text(g, font, BorderLinkTexts.LINK_TO.text(), tx, y + BorderLinkLayout.LINK_Y + 2, this.skin.text());
        // The field follows a newly picked port, or a changed address, never the player's own typing.
        if (this.linkShownFor != this.selected || !this.linkShown.equals(port.ici().target())) {
            this.linkField.sync(port.ici().target());
            this.linkShownFor = this.selected;
            this.linkShown = port.ici().target();
        }
        final int fieldW = BorderLinkLayout.LINK_FIELD_W + this.wider / 2;
        this.linkField.setBounds(tx + BorderLinkLayout.LINK_LABEL_W, y + BorderLinkLayout.LINK_Y, fieldW,
                BorderLinkLayout.LINK_FIELD_H);
        this.linkField.setVisible(true);
        this.linkButton.setBounds(tx + BorderLinkLayout.LINK_LABEL_W + fieldW + 6,
                y + BorderLinkLayout.LINK_Y - 1, BorderLinkLayout.LINK_BUTTON_W, BorderLinkLayout.BUTTON_H);
        this.linkButton.setVisible(true);
        if (dialling(port)) {
            text(g, font, BorderLinkTexts.DIALLING.with(this.dialled), tx, y + BorderLinkLayout.ICI_FIRST_Y,
                    this.skin.dim());
            return;
        }
        final int firstInk = port.up() ? this.skin.text() : PALETTE.get().down();
        final List<FormattedCharSequence> first = font.split(GameText.component(port.ici().first()),
                Math.max(1, this.right - tx));
        // A reason longer than the window goes on along the second line, when that one has nothing of its own to say.
        if (first.size() > 1 && port.ici().second().isEmpty()) {
            Draw.text(g, font, first.get(0), tx, y + BorderLinkLayout.ICI_FIRST_Y, firstInk);
            Draw.text(g, font, first.get(1), tx, y + BorderLinkLayout.ICI_SECOND_Y, firstInk);
            return;
        }
        text(g, font, port.ici().first(), tx, y + BorderLinkLayout.ICI_FIRST_Y, firstInk);
        text(g, font, port.ici().second(), tx, y + BorderLinkLayout.ICI_SECOND_Y, this.skin.dim());
    }

    /*
     * Whether the picked port is still being dialled: what the gateway last said is of the address before, until it
     * says another thing or the wait for it is over.
     */
    private boolean dialling(final BorderLinkStatePayload.Port port) {
        if (this.dialled.isEmpty() || this.diallingOn != this.selected) {
            return false;
        }
        if (Util.getMillis() - this.dialledAt > DIAL_MILLIS || !port.ici().first().equals(this.saidBefore)
                && port.ici().target().equals(this.dialled)) {
            this.dialled = "";
            return false;
        }
        return true;
    }

    /* Whether the picked port is an interdimensional one that dials and is up: its button then unlinks. */
    private boolean linked() {
        final BorderLinkStatePayload shown = this.state;
        if (shown == null || shown.ports().size() != PORTS) {
            return false;
        }
        final BorderLinkStatePayload.Port port = shown.ports().get(this.selected - 1);
        return port.interdimensional() && port.up() && !port.ici().target().isEmpty();
    }

    /* Link dials what the field says; Unlink dials nothing, leaving the port to answer. */
    private void link() {
        final String target = linked() ? "" : this.linkField.edit().strip();
        final BorderLinkStatePayload shown = this.state;
        this.dialled = target;
        this.diallingOn = this.selected;
        this.dialledAt = Util.getMillis();
        this.saidBefore = shown == null || shown.ports().size() != PORTS ? Text.EMPTY
                : shown.ports().get(this.selected - 1).ici().first();
        PacketDistributor.sendToServer(new BorderLinkLinkPayload(this.host, this.selected, target));
        this.askedAt = Util.getMillis();
    }

    /* Whether the gateway has an interdimensional port, which makes its window taller. */
    private boolean interdimensional() {
        final BorderLinkStatePayload shown = shown();
        if (shown == null) {
            return false;
        }
        for (final BorderLinkStatePayload.Port port : shown.ports()) {
            if (port.interdimensional()) {
                return true;
            }
        }
        return false;
    }

    /* How many of the ports with a card have their line up: beside the buttons, or in Frames 7's status bar. */
    private void footer(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                        final BorderLinkStatePayload shown) {
        final Text count = BorderLinkTexts.LINES_UP.with(shown.linesUp(), shown.cards());
        final int foot = BorderLinkLayout.shift(interdimensional()) + this.taller;
        if (this.statusBar) {
            this.skin.statusBar(g, x, y + BorderLinkLayout.H + foot, width, BorderLinkLayout.STATUS_H);
            text(g, font, count, x + 4, y + BorderLinkLayout.H + foot + 2, this.skin.text());
        } else {
            text(g, font, count, x + BorderLinkLayout.FOOTER_X, y + BorderLinkLayout.FOOTER_Y + foot,
                    this.skin.dim());
        }
    }

    /* A cell of the list, cut to its column. */
    private void cell(final GuiGraphics g, final Font font, final String words, final int x, final int column,
                      final int y, final int ink) {
        final int from = BorderLinkLayout.column(column, this.wider);
        final int width = BorderLinkLayout.column(column + 1, this.wider) - from - 5;
        final String fits = font.width(words) <= width ? words
                : font.plainSubstrByWidth(words, Math.max(0, width - 6)) + "..";
        Draw.text(g, font, fits, x + from, y, ink);
    }

    /* The switches of the port picked: as changed here, or else as the gateway has them. */
    private PortSettings settings() {
        final int changed = this.pending[this.selected - 1];
        if (changed >= 0) {
            return PortSettings.of(changed);
        }
        final int sent = this.applied[this.selected - 1];
        if (sent >= 0) {
            return PortSettings.of(sent);
        }
        final BorderLinkStatePayload shown = this.state;
        return shown == null || shown.ports().size() != PORTS ? PortSettings.NEW
                : shown.ports().get(this.selected - 1).settings();
    }

    /* Changes a switch of the port picked; a port changed back to the gateway's own is no longer pending. */
    private void edit(final UnaryOperator<PortSettings> change) {
        final int bits = change.apply(settings()).bits();
        final int sent = this.applied[this.selected - 1];
        final BorderLinkStatePayload shown = this.state;
        // What the gateway has: what was applied to it a moment ago, once that is on its way, else what it last said.
        final boolean asGateway = sent >= 0 ? sent == bits : shown != null && shown.ports().size() == PORTS
                && shown.ports().get(this.selected - 1).bits() == bits;
        this.pending[this.selected - 1] = asGateway ? -1 : bits;
    }

    /* Sends every port's changed switches to the gateway, which answers with how its lines stand. */
    private void apply() {
        for (int port = 1; port <= PORTS; port++) {
            if (this.pending[port - 1] >= 0) {
                PacketDistributor.sendToServer(new BorderLinkRequestPayload(this.host, port, this.pending[port - 1]));
                this.applied[port - 1] = this.pending[port - 1];
                this.pending[port - 1] = -1;
            }
        }
        this.askedAt = Util.getMillis();
        this.appliedAt = this.askedAt;
    }

    /*
     * Lets go of the switches applied once the gateway shows them back, or once it has had long enough to: a gateway
     * that refused them is believed after that, rather than the window going on showing what was never kept.
     */
    private void settleApplied() {
        final BorderLinkStatePayload shown = this.state;
        final boolean known = shown != null && shown.ports().size() == PORTS;
        final boolean late = Util.getMillis() - this.appliedAt > APPLIED_HOLD_MS;
        for (int i = 0; i < PORTS; i++) {
            if (this.applied[i] >= 0 && (late || (known && shown.ports().get(i).bits() == this.applied[i]))) {
                this.applied[i] = -1;
            }
        }
    }

    private boolean dirty() {
        for (final int bits : this.pending) {
            if (bits >= 0) {
                return true;
            }
        }
        return false;
    }

    private void ask() {
        this.askedAt = Util.getMillis();
        PacketDistributor.sendToServer(BorderLinkRequestPayload.ask(this.host));
    }

    /* What the window shows: the manual's example, or the gateway's last answer. */
    @Nullable
    private BorderLinkStatePayload shown() {
        return this.example ? this.state : ANSWERS.get(this.host);
    }

    /*
     * {@code ici_up}, {@code ici_down}, {@code ici_refused}: Iron Works' gateway with two federations and an
     * extension up, and on port 4 an Interdimensional Communication Interface linked to Nether Works in the Nether,
     * down while the far gateway's chunk is not loaded, or refused a dial to the Moon, which is marked against links.
     */
    private void iciExample(final String example) {
        final PortSettings ici = PortSettings.NEW.with(WanRight.TAKE, true).with(WanRight.SEND, true)
                .with(WanRight.FILL, true).with(WanRight.CALL, true);
        // The names players gave the example's networks, which read the same in every language.
        final String nether = Text.literal("Nether Works").english();
        final String own = Text.literal("Iron Works").english();
        final String lighthouse = Text.literal("Lighthouse Base").english();
        final String quince = Text.literal("Quince Labs").english();
        final String mesa = Text.literal("Mesa Outpost").english();
        final BorderLinkStatePayload.Port fourth = switch (example) {
            case "ici_down" -> new BorderLinkStatePayload.Port((byte) WanGatewayBlockEntity.LINE_DOWN,
                    (byte) WanMode.FEDERATION.id(), "", nether, "", "", ici.bits(),
                    new BorderLinkStatePayload.Ici(true, "nether-works.com",
                            IciLinks.notLoaded("WAN-91a7e2").get(0), IciLinks.notLoaded("WAN-91a7e2").get(1)));
            case "ici_refused" -> new BorderLinkStatePayload.Port((byte) WanGatewayBlockEntity.LINE_NO_LINK,
                    (byte) WanMode.FEDERATION.id(), "", "", "", "", ici.bits(),
                    new BorderLinkStatePayload.Ici(true, "moonbase.com", IciLinks.barred(MOON).get(0),
                            IciLinks.barred(MOON).get(1)));
            default -> new BorderLinkStatePayload.Port((byte) WanGatewayBlockEntity.LINE_UP,
                    (byte) WanMode.FEDERATION.id(), "", "WAN-91a7e2", "91a7", nether, ici.bits(),
                    new BorderLinkStatePayload.Ici(true, "nether-works.com",
                            IciLinks.linkedTo("WAN-91a7e2", "203.0.113.57", Level.NETHER),
                            IciLinks.figures(WanCardSpec.INTERDIMENSIONAL_ITEMS_PER_TICK)));
        };
        this.example = true;
        this.selected = PORTS;
        this.state = new BorderLinkStatePayload(this.host, "WAN-4f5c30", own,
                BorderLink.version(HardwareEra.EXA), List.of(
                examplePort(WanGatewayBlockEntity.LINE_UP, WanMode.FEDERATION, HardwareEra.STANDARD, "lighthouse-gw",
                        "5e1b", lighthouse, PortSettings.NEW),
                examplePort(WanGatewayBlockEntity.LINE_UP, WanMode.FEDERATION, HardwareEra.STANDARD, "quince-gw",
                        "c3d4", quince, PortSettings.NEW),
                examplePort(WanGatewayBlockEntity.LINE_UP, WanMode.EXTENSION, HardwareEra.TRANSITION,
                        mesa, "", "", PortSettings.NEW), fourth), List.of());
    }

    /* A port of the example gateway: its line's state and what it does, its era's line, and the far end. */
    private static BorderLinkStatePayload.Port examplePort(final int state, final WanMode mode, final Era era,
                                                           final String far, final String network,
                                                           final String networkName, final PortSettings settings) {
        return new BorderLinkStatePayload.Port((byte) state, (byte) mode.id(),
                new DataLink(DataLine.LONG_DISTANCE, era).serializedName(), far, network, networkName,
                settings.bits());
    }

    /* A line of the window, cut short at its right edge: networks with long names make long lines. */
    private void text(final GuiGraphics g, final Font font, final Text words, final int x, final int y,
                      final int colour) {
        Draw.text(g, font, Texts.clip(font, GameText.resolve(words), Math.max(0, this.right - x)), x, y, colour);
    }

    /** BorderLink's colours, {@code jsc:app/borderlink}: a line that is up, and one that is down. */
    private record Colours(int up, int down) {
    }
}
