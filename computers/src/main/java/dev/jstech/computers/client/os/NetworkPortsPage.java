/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.gui.layout.NetworkAddressingLayout;
import dev.jstech.computers.internet.Hostnames;
import dev.jstech.computers.internet.PortForwards;
import dev.jstech.computers.internet.PortProtocol;
import dev.jstech.computers.operation.payload.network.NetworkAddressingPayload;
import dev.jstech.core.client.gui.component.Button;
import dev.jstech.core.client.gui.component.Checkbox;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.ScrollPanel;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.client.gui.component.UiComponent;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.Nullable;

/**
 * The Addressing tab's Port forwarding page (computers/docs/design/internet.md): the network's gateway, its address in
 * the federation, its IPv6 prefix and the networks it reaches; then the rules that let the other networks reach one of
 * its computers over IPv4, each with the port outside, the protocol, the computer and its port inside, and whether it
 * is in force; a rule is added, edited and removed there. Its positions are read from {@link NetworkAddressingLayout}.
 */
final class NetworkPortsPage {

    private final NetworkAddressingView view;
    /* The scrolling tab its parts stand in, which gives one of them the keyboard. */
    private final ScrollPanel body;
    private final Button addRule;
    private final Button editRule;
    private final Button removeRule;
    private final TextField nameField;
    private final Button protocolButton;
    private final TextField outsideField;
    private final TextField insideField;
    private final TextField insidePortField;
    private final Checkbox onBox;
    private final Button ok;
    private final Button cancel;
    /* The rule picked: where it is in the list, and what the machine is told it by, which stays when the list moves. */
    private int selected = -1;
    private String selectedKey = "";
    /* The rule the form puts in place: NOT_EDITING, NEW, or the place of the one edited, and what that is told by. */
    private int editing = NOT_EDITING;
    private String editedKey = "";
    private PortProtocol protocol = PortProtocol.TCP;
    private boolean on = true;
    /* Whether the tab scrolls the form into sight at the next layout, as it has just opened. */
    private boolean reveal;
    /* The gateway's labels in the language they were last read in, and the widest of them. */
    private List<String> gatewayLabels = List.of();
    private int gatewayLabelsW;

    private static final int NOT_EDITING = -2;
    private static final int NEW = -1;
    private static final int MOST_PORT_DIGITS = 5;
    private static final TableCells.Columns COLUMNS = new TableCells.Columns(NetworkAddressingLayout::ruleColumnX,
            width -> NetworkAddressingLayout.ruleColumns(), NetworkAddressingLayout.PAD, 0);
    /** The gateway's lines: its address in the federation, its IPv6 prefix and the networks it reaches. */
    private static final List<TextKey> GATEWAY_LABELS = List.of(NetworkAddressingTexts.FEDERATION_ADDRESS,
            NetworkAddressingTexts.IPV6_GLOBAL, NetworkAddressingTexts.FEDERATED);

    NetworkPortsPage(final NetworkAddressingView view, final ScrollPanel body) {
        this.view = view;
        this.body = body;
        addRule = body.add(new Button(GameText.resolve(NetworkAddressingTexts.ADD_RULE), () -> startEditing(NEW)));
        editRule = body.add(new Button(GameText.resolve(NetworkAddressingTexts.EDIT_RULE),
                () -> startEditing(selected)));
        removeRule = body.add(new Button(GameText.resolve(NetworkAddressingTexts.REMOVE), this::remove));
        nameField = body.add(new TextField(PortForwards.MOST_NAME)
                .setPlaceholder(GameText.resolve(NetworkAddressingTexts.RULE_NAME)));
        protocolButton = body.add(new Button(() -> protocol.shown(), this::nextProtocol));
        outsideField = body.add(new TextField(MOST_PORT_DIGITS)
                .setPlaceholder(GameText.resolve(NetworkAddressingTexts.OUTSIDE_PORT)));
        insideField = body.add(new TextField(Hostnames.MOST)
                .setPlaceholder(GameText.resolve(NetworkAddressingTexts.INSIDE_HOST)));
        insidePortField = body.add(new TextField(MOST_PORT_DIGITS)
                .setPlaceholder(GameText.resolve(NetworkAddressingTexts.INSIDE_PORT)));
        onBox = body.add(new Checkbox(() -> GameText.resolve(NetworkAddressingTexts.RULE_ON), () -> on,
                () -> on = !on));
        ok = body.add(new Button(GameText.resolve(NetworkAddressingTexts.OK), this::finish).setPrimary(true));
        cancel = body.add(new Button(GameText.resolve(NetworkAddressingTexts.CANCEL), () -> editing = NOT_EDITING));
        // Enter in any of the form's fields does what its OK does.
        for (final TextField field : List.of(nameField, outsideField, insideField, insidePortField)) {
            field.setOnEnter(typed -> finish());
        }
    }

    /** Whether the form that puts a rule in place shows. */
    boolean editing() {
        return editing != NOT_EDITING;
    }

    /** Lets go of what was picked and of the form, as the page is left. */
    void leave() {
        editing = NOT_EDITING;
    }

    /** How tall the page is with what the server last said. */
    int height(final NetworkAddressingPayload data) {
        return NetworkAddressingLayout.portsHeight(data.rules().size(), editing());
    }

    /** Lays the page's buttons and form out, shown only while the page is. */
    void layout(final int px, final int pageW, final ScrollPanel body, final Font measure, final boolean shown,
                final NetworkAddressingPayload data) {
        pick(selected < 0 ? -1 : placeOfPicked(data.rules()), data.rules());
        final int rules = data.rules().size();
        if (reveal && shown && editing()) {
            // A form that opens below what the tab shows is scrolled up into sight, with its buttons.
            final int bottom = NetworkAddressingLayout.ruleFormY(rules) + NetworkAddressingLayout.RULE_FORM_H
                    + NetworkAddressingLayout.LINE_H;
            body.setScroll(Math.max(body.scroll(), bottom - body.height()));
            reveal = false;
        }
        final int buttonsY = body.contentY(NetworkAddressingLayout.ruleButtonsY(rules));
        int x = px + NetworkAddressingLayout.PAD;
        for (final Button button : List.of(addRule, editRule, removeRule)) {
            final int w = NetworkAddressingView.fit(button, measure);
            button.setBounds(x, buttonsY, w, NetworkAddressingLayout.BUTTON_H);
            button.setVisible(shown);
            x += w + 4;
        }
        editRule.setEnabled(selected >= 0 && !editing());
        removeRule.setEnabled(selected >= 0 && !editing());
        addRule.setEnabled(!editing());
        final int formY = body.contentY(NetworkAddressingLayout.ruleFormY(rules));
        final int step = NetworkAddressingLayout.FIELD_H + 4;
        final int left = px + NetworkAddressingLayout.PAD;
        final int width = pageW - 2 * NetworkAddressingLayout.PAD;
        final int protocolW = measure.width(PortProtocol.UDP.shown()) + 14;
        nameField.setBounds(left, formY, width - protocolW - 4, NetworkAddressingLayout.FIELD_H);
        protocolButton.setBounds(left + width - protocolW, formY, protocolW, NetworkAddressingLayout.BUTTON_H);
        final int quarter = (width - 8) / 4;
        outsideField.setBounds(left, formY + step, quarter, NetworkAddressingLayout.FIELD_H);
        insideField.setBounds(left + quarter + 4, formY + step, 2 * quarter, NetworkAddressingLayout.FIELD_H);
        insidePortField.setBounds(left + 3 * quarter + 8, formY + step, width - 3 * quarter - 8,
                NetworkAddressingLayout.FIELD_H);
        final int okW = NetworkAddressingView.fit(ok, measure);
        final int cancelW = NetworkAddressingView.fit(cancel, measure);
        ok.setBounds(left + width - okW - cancelW - 4, formY + 2 * step, okW, NetworkAddressingLayout.BUTTON_H);
        cancel.setBounds(left + width - cancelW, formY + 2 * step, cancelW, NetworkAddressingLayout.BUTTON_H);
        onBox.setBounds(left, formY + 2 * step, width - okW - cancelW - 12, NetworkAddressingLayout.LINE_H);
        for (final UiComponent part : List.of(nameField, protocolButton, outsideField, insideField, insidePortField,
                onBox, ok, cancel)) {
            part.setVisible(shown && editing());
        }
    }

    /** Draws the page at {@code x}, {@code y}, {@code w} wide. */
    void render(final GuiGraphics g, final Font f, final int x, final int y, final int w,
                final NetworkAddressingPayload data, final OsSkin skin, final int onColour, final int noticeColour) {
        renderGateway(g, f, x, y, w, data, skin);
        view.band(g, f, x, y + NetworkAddressingLayout.RULES_HEADING_Y, w,
                GameText.resolve(NetworkAddressingTexts.RULES_HEADING));
        final int columnsY = y + NetworkAddressingLayout.RULE_COLUMNS_Y;
        g.fill(x, columnsY, x + w, columnsY + NetworkAddressingLayout.COLUMNS_H, skin.panelBg());
        final String[] headings = {GameText.resolve(NetworkAddressingTexts.NAME),
            GameText.resolve(NetworkAddressingTexts.OUTSIDE), GameText.resolve(NetworkAddressingTexts.PROTOCOL),
            GameText.resolve(NetworkAddressingTexts.INSIDE_COLUMN), GameText.resolve(NetworkAddressingTexts.ON)};
        for (int c = 0; c < headings.length; c++) {
            cell(g, f, x, w, c, columnsY + 2, headings[c], skin.dim());
        }
        final List<NetworkAddressingPayload.Rule> rules = data.rules();
        if (rules.isEmpty()) {
            Draw.text(g, f, Texts.clip(f, GameText.resolve(NetworkAddressingTexts.NO_RULES),
                    w - 2 * NetworkAddressingLayout.PAD), x + NetworkAddressingLayout.PAD,
                    y + NetworkAddressingLayout.RULE_ROWS_Y + 2, skin.dim());
        }
        for (int i = 0; i < rules.size(); i++) {
            final NetworkAddressingPayload.Rule rule = rules.get(i);
            final int rowY = y + NetworkAddressingLayout.RULE_ROWS_Y + i * NetworkAddressingLayout.ROW_H;
            if (i == selected) {
                g.fill(x, rowY, x + w, rowY + NetworkAddressingLayout.ROW_H, skin.listSelect());
            }
            // A rule may be for a computer that is only off, so it is kept; that nothing is there now is said.
            final boolean nobody = rule.insideIpv4().isEmpty();
            final String inside = nobody
                    ? GameText.resolve(NetworkAddressingTexts.NOBODY_THERE.with(rule.inside(), rule.insidePort()))
                    : rule.inside() + " " + rule.insideIpv4() + ":" + rule.insidePort();
            // On the picked row all is read in the row's own colour: red or green is lost on the selection.
            final boolean picked = i == selected;
            final int ink = skin.listRowText(picked);
            cell(g, f, x, w, 0, rowY + 2, rule.name(), ink);
            cell(g, f, x, w, 1, rowY + 2, String.valueOf(rule.outside()), ink);
            cell(g, f, x, w, 2, rowY + 2, rule.protocol(), ink);
            cell(g, f, x, w, 3, rowY + 2, inside, nobody && !picked ? noticeColour : ink);
            cell(g, f, x, w, 4, rowY + 2, GameText.resolve(rule.on() ? NetworkAddressingTexts.YES
                    : NetworkAddressingTexts.NO), picked ? ink : !rule.on() ? skin.dim() : nobody ? noticeColour
                    : onColour);
        }
        view.noticeLine(g, f, x, y + NetworkAddressingLayout.portsNoticeY(rules.size(), editing()), w, noticeColour);
        view.note(g, f, x, y + NetworkAddressingLayout.portsNoteY(rules.size(), editing()), w,
                NetworkAddressingTexts.PORTS_NOTE, NetworkAddressingLayout.NOTE_LINES);
    }

    /** A click on the page at {@code localY} down it: picks the rule it falls on; false when it falls on none. */
    boolean click(final int localY, final NetworkAddressingPayload data) {
        final int offset = localY - NetworkAddressingLayout.RULE_ROWS_Y;
        if (offset < 0 || offset / NetworkAddressingLayout.ROW_H >= data.rules().size()) {
            return false;
        }
        pick(offset / NetworkAddressingLayout.ROW_H, data.rules());
        return true;
    }

    // what the client tests read and click

    /** The rule picked, or -1 for none. */
    int selected() {
        return selected;
    }

    /** The buttons and fields a test clicks and types into, by what each is for. */
    @Nullable
    UiComponent part(final String name) {
        return switch (name) {
            case "add" -> addRule;
            case "edit" -> editRule;
            case "remove" -> removeRule;
            case "name" -> nameField;
            case "protocol" -> protocolButton;
            case "outside" -> outsideField;
            case "inside" -> insideField;
            case "insidePort" -> insidePortField;
            case "on" -> onBox;
            case "ok" -> ok;
            case "cancel" -> cancel;
            default -> null;
        };
    }

    private void startEditing(final int which) {
        final NetworkAddressingPayload data = view.data();
        if (data == null || which != NEW && (which < 0 || which >= data.rules().size())) {
            return;
        }
        editing = which;
        reveal = true;
        // The form opens with the keyboard in its first field.
        body.focus(nameField);
        if (which == NEW) {
            nameField.set("");
            outsideField.set("");
            insideField.set("");
            insidePortField.set("");
            protocol = PortProtocol.TCP;
            on = true;
            return;
        }
        final NetworkAddressingPayload.Rule rule = data.rules().get(which);
        editedKey = rule.key();
        nameField.set(rule.name());
        outsideField.set(String.valueOf(rule.outside()));
        insideField.set(rule.inside());
        insidePortField.set(String.valueOf(rule.insidePort()));
        protocol = PortProtocol.byId(rule.protocol()).orElse(PortProtocol.TCP);
        on = rule.on();
    }

    private void finish() {
        if (editing == NOT_EDITING) {
            return;
        }
        // A rule's own port inside is the one outside, when nothing is typed for it.
        final String insidePort = insidePortField.edit().isBlank() ? outsideField.edit() : insidePortField.edit();
        view.act("put_rule", editing == NEW ? NetworkAddressingPayload.NEW_RULE : editedKey, nameField.edit().strip(),
                outsideField.edit().strip(), protocol.id(), insideField.edit().strip(), insidePort.strip(),
                on ? "1" : "0");
        editing = NOT_EDITING;
    }

    private void remove() {
        if (selected >= 0) {
            view.act("remove_rule", selectedKey);
            pick(-1, List.of());
        }
    }

    /* Picks the rule at {@code index} of {@code rules}, or none, remembered by what tells it from the others. */
    private void pick(final int index, final List<NetworkAddressingPayload.Rule> rules) {
        selected = index;
        selectedKey = index < 0 ? "" : rules.get(index).key();
    }

    /* Where the rule picked is in {@code rules} now: somebody else may have put one in or taken one out above it. */
    private int placeOfPicked(final List<NetworkAddressingPayload.Rule> rules) {
        for (int i = 0; i < rules.size(); i++) {
            if (rules.get(i).key().equals(selectedKey)) {
                return i;
            }
        }
        return -1;
    }

    private void nextProtocol() {
        protocol = protocol.other();
    }

    /* The network's gateway: its public address, its IPv6 prefix and the networks it is federated with. */
    private void renderGateway(final GuiGraphics g, final Font f, final int x, final int y, final int w,
                               final NetworkAddressingPayload data, final OsSkin skin) {
        view.band(g, f, x, y + NetworkAddressingLayout.NETWORK_HEADING_Y, w, data.gateway().isEmpty()
                ? GameText.resolve(NetworkAddressingTexts.NO_GATEWAY)
                : GameText.resolve(NetworkAddressingTexts.THE_GATEWAY.with(data.gateway())));
        final String none = GameText.resolve(NetworkAddressingTexts.NONE_YET);
        // The gateway's labels are longer than the network's: their values start past the longest, up to half way.
        final int valueX = Math.min(w / 2, NetworkAddressingLayout.PAD + gatewayLabelsWidth(f) + 8);
        final List<String> values = List.of(data.publicIpv4().isEmpty() ? none : data.publicIpv4(), data.prefix(),
                data.federated().isEmpty() ? none : String.join(", ", data.federated()));
        for (int i = 0; i < GATEWAY_LABELS.size(); i++) {
            final int lineY = y + NetworkAddressingLayout.lineY(i);
            Draw.text(g, f, Texts.clip(f, gatewayLabels.get(i), valueX - NetworkAddressingLayout.PAD - 4),
                    x + NetworkAddressingLayout.PAD, lineY, skin.dim());
            Draw.text(g, f, Texts.clip(f, values.get(i), w - valueX - NetworkAddressingLayout.PAD), x + valueX, lineY,
                    skin.text());
        }
    }

    /* The widest of the gateway's labels, measured again only when their words change, as with the language. */
    private int gatewayLabelsWidth(final Font f) {
        final String first = GameText.resolve(GATEWAY_LABELS.getFirst());
        if (gatewayLabels.isEmpty() || !gatewayLabels.getFirst().equals(first)) {
            gatewayLabels = GATEWAY_LABELS.stream().map(label -> GameText.resolve(label)).toList();
            gatewayLabelsW = gatewayLabels.stream().mapToInt(f::width).max().orElse(0);
        }
        return gatewayLabelsW;
    }

    private static void cell(final GuiGraphics g, final Font f, final int x, final int w, final int column,
                             final int y, final String text, final int colour) {
        TableCells.draw(g, f, COLUMNS, x, w, column, y, text, colour);
    }
}
