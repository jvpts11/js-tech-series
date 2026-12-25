/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.gui.layout.NetworkAddressingLayout;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.internet.DnsRecord;
import dev.jstech.computers.internet.Hostnames;
import dev.jstech.computers.internet.OwnDomain;
import dev.jstech.computers.operation.payload.network.NetworkAddressingPayload;
import dev.jstech.core.client.gui.component.Button;
import dev.jstech.core.client.gui.component.Checkbox;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Popup;
import dev.jstech.core.client.gui.component.ScrollPanel;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.guide.TextTable;
import dev.jstech.core.client.gui.component.UiComponent;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * The Network Manager's Addressing tab (computers/docs/design/internet.md). Its Addresses page shows the network's own
 * domains, public address, IPv6 prefix and range, and every computer by the name a player gave it, its hostname, its
 * addresses and how it got them, with a duplicated hostname in red; a computer's address is fixed or let go back to a
 * lease, and its hostname set, there. Its DNS page shows the network's zones, raises a conflict's banner, and adds and
 * removes the domains the network gives itself and the names set in them.
 *
 * <p>Every position on it is read from {@link NetworkAddressingLayout}, the same numbers its test checks.
 */
@PaletteHolder
final class NetworkAddressingView {

    private final IHostAddress host;
    private final ScrollPanel body = new ScrollPanel();
    private final Sheet sheet = new Sheet();
    private final Button fix;
    private final Button release;
    private final Button rename;
    private final TextField edit;
    private final Button editOk;
    private final Button editCancel;
    private final Button addDomain;
    private final Button removeDomain;
    private final TextField domainField;
    private final Checkbox everyBox;
    private final Button domainOk;
    private final Button domainCancel;
    private final Button addName;
    private final Button removeName;
    private final TextField nameField;
    private final Button typeButton;
    private final TextField targetField;
    private final NetworkPortsPage ports;
    private final NetworkCertificatesPage certificates;
    private OsSkin skin = OsSkin.fallback();
    @Nullable
    private NetworkAddressingPayload data;
    /* The first hostname two computers hold, found when the data comes rather than on every frame; empty for none. */
    private String duplicateName = "";
    /* Why the last thing done here was refused, kept until the next thing is done, through the tab's refreshes. */
    private Text notice = Text.EMPTY;
    /* Whether something was done here whose answer has not come back yet. */
    private boolean acted;
    /* The page shown: PAGE_ADDRESSES, PAGE_DNS or PAGE_PORTS. */
    private int page;
    private int selectedRow = -1;
    /* The zone picked on the DNS page: 0 the network's own <name>.com, then its own domains. */
    private int selectedZone;
    private int selectedName = -1;
    /* What the edit field on the Addresses page is for: nothing, an address, or a hostname. */
    private Editing editing = Editing.NONE;
    private boolean addingDomain;
    private boolean every = true;
    private int type;
    private int pageW;
    private final Every refresh = new Every(REFRESH_MS);

    /* How often the tab is asked for again while it shows, for computers that came, went or changed. */
    private static final long REFRESH_MS = 2000L;
    /* The room a button keeps around its words. */
    private static final int BUTTON_ROOM = 14;
    private static final int PAGE_ADDRESSES = 0;
    private static final int PAGE_DNS = 1;
    private static final int PAGE_PORTS = 2;
    private static final int PAGE_CERTIFICATES = 3;
    /** The pages of the list on the left, in the order they are listed. */
    private static final List<TextKey> PAGES = List.of(NetworkAddressingTexts.ADDRESSES, NetworkAddressingTexts.DNS,
            NetworkAddressingTexts.PORTS, NetworkAddressingTexts.CERTIFICATES);
    private static final List<DnsRecord.Type> TYPES = List.of(DnsRecord.Type.values());
    /* The computers' table and the names' table of a domain. */
    private static final TableCells.Columns COMPUTER_COLUMNS = new TableCells.Columns(
            NetworkAddressingLayout::computerColumnX, NetworkAddressingLayout::computerColumns,
            NetworkAddressingLayout.PAD, 0);
    private static final TableCells.Columns NAME_COLUMNS = new TableCells.Columns(NetworkAddressingLayout::nameColumnX,
            width -> NetworkAddressingLayout.nameColumns(), NetworkAddressingLayout.PAD, 0);
    /**
     * A duplicated hostname and the notice of a refusal; a conflict's banner; a forwarding rule in force:
     * app/network_addressing.
     */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "app/network_addressing",
            new Colours(0xFFC42B1C, 0x33C42B1C, 0xFF2E8B3E));

    NetworkAddressingView(final IHostAddress host) {
        this.host = host;
        body.add(sheet);
        fix = body.add(new Button(GameText.resolve(NetworkAddressingTexts.FIX), () -> startEdit(Editing.ADDRESS)));
        release = body.add(new Button(GameText.resolve(NetworkAddressingTexts.RELEASE), this::release));
        rename = body.add(new Button(GameText.resolve(NetworkAddressingTexts.RENAME),
                () -> startEdit(Editing.HOSTNAME)));
        edit = body.add(new TextField(Hostnames.MOST));
        editOk = body.add(new Button(GameText.resolve(NetworkAddressingTexts.OK), this::finishEdit).setPrimary(true));
        editCancel = body.add(new Button(GameText.resolve(NetworkAddressingTexts.CANCEL),
                () -> editing = Editing.NONE));
        addDomain = body.add(new Button(GameText.resolve(NetworkAddressingTexts.ADD_DOMAIN),
                () -> addingDomain = true));
        removeDomain = body.add(new Button(GameText.resolve(NetworkAddressingTexts.REMOVE), this::removeDomain));
        domainField = body.add(new TextField(OwnDomain.MOST));
        everyBox = body.add(new Checkbox(() -> GameText.resolve(NetworkAddressingTexts.EVERY), () -> every,
                () -> every = !every));
        domainOk = body.add(new Button(GameText.resolve(NetworkAddressingTexts.OK), this::addDomain)
                .setPrimary(true));
        domainCancel = body.add(new Button(GameText.resolve(NetworkAddressingTexts.CANCEL),
                () -> addingDomain = false));
        addName = body.add(new Button(GameText.resolve(NetworkAddressingTexts.ADD_NAME), this::addName));
        removeName = body.add(new Button(GameText.resolve(NetworkAddressingTexts.REMOVE), this::removeName));
        nameField = body.add(new TextField(Hostnames.MOST));
        typeButton = body.add(new Button(() -> TYPES.get(type).id(), () -> type = (type + 1) % TYPES.size()));
        targetField = body.add(new TextField(OwnDomain.MOST));
        ports = new NetworkPortsPage(this, body);
        certificates = new NetworkCertificatesPage(this, body);
    }

    /* What the Addresses page's edit field takes. */
    private enum Editing {
        NONE,
        ADDRESS,
        HOSTNAME
    }

    /** The scrolling tab, which the window adds to its own components. */
    UiComponent component() {
        return body;
    }

    /** Takes what the server says the tab shows, if it is about this window's Mainframe. */
    void accept(final NetworkAddressingPayload payload) {
        if (!payload.hostPos().equals(host)) {
            return;
        }
        data = payload;
        duplicateName = payload.rows().stream().filter(NetworkAddressingPayload.Row::duplicate)
                .map(NetworkAddressingPayload.Row::hostname).findFirst().orElse("");
        // The answer to what was done says whether it was refused; a refresh of the tab says nothing of it.
        if (acted || !payload.notice().english().isEmpty()) {
            notice = payload.notice();
            acted = false;
        }
        if (selectedRow >= payload.rows().size()) {
            selectedRow = -1;
        }
        if (selectedZone > payload.own().size()) {
            selectedZone = 0;
        }
    }

    /** Asks the server what the tab shows. */
    void request() {
        PacketDistributor.sendToServer(new NetworkAddressingPayload.Request(host));
    }

    /** Whether the server has answered yet. */
    boolean hasState() {
        return data != null;
    }

    /** Shows the DNS page, or the Addresses page; for tests. */
    void page(final boolean dns) {
        show(dns ? PAGE_DNS : PAGE_ADDRESSES);
    }

    /** Shows the Port forwarding page; for tests. */
    void showPorts() {
        show(PAGE_PORTS);
    }

    /** The Port forwarding page, for tests to read and click. */
    NetworkPortsPage ports() {
        return ports;
    }

    /** Shows the Certificates page; for tests. */
    void showCertificates() {
        show(PAGE_CERTIFICATES);
    }

    /** The Certificates page, for tests to read and click. */
    NetworkCertificatesPage certificates() {
        return certificates;
    }

    /** The dialog open over the tab, which takes the window's clicks and keys; null for none. */
    @Nullable
    Popup openDialog() {
        return page == PAGE_CERTIFICATES ? certificates.openDialog() : null;
    }

    /** Draws the dialog open over the tab, in the window's rectangle. */
    void renderModal(final GuiGraphics g, final UiContext ctx, final int x, final int y, final int width,
                     final int height) {
        if (page == PAGE_CERTIFICATES) {
            certificates.renderModal(g, ctx, x, y, width, height);
        }
    }

    /**
     * What the window's line says after the network's name on the Certificates page, its id and the server its
     * authority runs on; empty on every other page, which keep the line's count of nodes.
     */
    String headerLine(final String networkId) {
        if (page != PAGE_CERTIFICATES || data == null) {
            return "";
        }
        return GameText.resolve(data.authority().present()
                ? NetworkAddressingTexts.CA_LINE.with(networkId, data.authority().host())
                : NetworkAddressingTexts.NO_CA_LINE.with(networkId));
    }

    /** The centre of the Port forwarding page's rule {@code index}, from the last frame drawn; for tests. */
    int[] rulePoint(final int index) {
        return new int[] {sheet.x() + NetworkAddressingLayout.PAGE_X + pageW / 2,
                sheet.y() + NetworkAddressingLayout.RULE_ROWS_Y + index * NetworkAddressingLayout.ROW_H
                        + NetworkAddressingLayout.ROW_H / 2};
    }

    /** The centre of the Certificates page's certificate {@code index}, from the last frame drawn; for tests. */
    int[] certificatePoint(final int index) {
        return new int[] {sheet.x() + NetworkAddressingLayout.PAGE_X + pageW / 2,
                sheet.y() + NetworkAddressingLayout.CERT_ROWS_Y + index * NetworkAddressingLayout.ROW_H
                        + NetworkAddressingLayout.ROW_H / 2};
    }

    /** What the server last said the tab shows, or null before it has. */
    @Nullable
    NetworkAddressingPayload data() {
        return data;
    }

    /** How many computers the tab lists, as the server last said; for tests. */
    int rows() {
        return data == null ? 0 : data.rows().size();
    }

    /** Lays the tab out in the rectangle the window gives it, and keeps it fresh while it shows. */
    void layout(final int x, final int y, final int width, final int height, final boolean shown, final OsSkin osSkin,
                final Font measure) {
        skin = osSkin;
        body.setVisible(shown && data != null);
        if (!shown) {
            return;
        }
        keepFresh();
        if (data == null) {
            return;
        }
        body.setBounds(x, y, width, height);
        final int contentW = width - NetworkAddressingLayout.PAD - 1;
        pageW = contentW - NetworkAddressingLayout.PAGE_X;
        final int px = x + NetworkAddressingLayout.PAGE_X;
        final int contentH = page == PAGE_DNS ? dnsHeight() : page == PAGE_PORTS ? ports.height(data)
                : page == PAGE_CERTIFICATES ? certificates.height(data)
                : NetworkAddressingLayout.addressesHeight(data.rows().size());
        body.setContentHeight(Math.max(contentH, height));
        sheet.setBounds(x, body.contentY(0), contentW, Math.max(contentH, height));
        layoutAddresses(px, measure);
        layoutDns(px, measure);
        ports.layout(px, pageW, body, measure, page == PAGE_PORTS, data);
        certificates.layout(px, body, measure, page == PAGE_CERTIFICATES, data);
    }

    /*
     * Asks again now and then while the tab shows, but not while something is being typed or a dialog is up, which an
     * answer would overwrite, nor for the picture on the monitor's face.
     */
    private void keepFresh() {
        if (!OffscreenDesktop.drawingFace() && editing == Editing.NONE && !addingDomain && !ports.editing()
                && certificates.openDialog() == null && refresh.due()) {
            request();
        }
    }

    /* Shows the page {@code shown}, letting go of the forms of the others. */
    private void show(final int shown) {
        page = shown;
        editing = Editing.NONE;
        addingDomain = false;
        ports.leave();
        certificates.leave();
    }

    private void layoutAddresses(final int px, final Font measure) {
        final boolean shown = page == PAGE_ADDRESSES;
        final int buttonsY = body.contentY(NetworkAddressingLayout.buttonsY(data.rows().size()));
        final NetworkAddressingPayload.Row picked = pickedRow();
        final boolean editingNow = editing != Editing.NONE;
        int right = px + pageW - NetworkAddressingLayout.PAD;
        for (final Button button : List.of(rename, release, fix)) {
            final int w = fit(button, measure);
            right -= w;
            button.setBounds(right, buttonsY, w, NetworkAddressingLayout.BUTTON_H);
            button.setVisible(shown && !editingNow);
            button.setEnabled(picked != null);
            right -= 4;
        }
        release.setEnabled(picked != null && picked.fixed());
        placeRow(edit, editOk, editCancel, px, buttonsY, measure, shown && editingNow);
    }

    private void layoutDns(final int px, final Font measure) {
        final boolean shown = page == PAGE_DNS;
        final int zones = 1 + data.own().size();
        final int zoneButtonsY = body.contentY(NetworkAddressingLayout.zoneButtonsY(zones));
        place(addDomain, px + NetworkAddressingLayout.PAD, zoneButtonsY, measure, shown && !addingDomain);
        place(removeDomain, addDomain.x() + addDomain.width() + 4, zoneButtonsY, measure,
                shown && !addingDomain);
        removeDomain.setEnabled(selectedZone > 0);
        final int formY = body.contentY(NetworkAddressingLayout.domainFormY(zones));
        placeRow(domainField, domainOk, domainCancel, px, formY, measure, shown && addingDomain);
        everyBox.setBounds(px + NetworkAddressingLayout.PAD, formY + NetworkAddressingLayout.FIELD_H + 4,
                pageW - 2 * NetworkAddressingLayout.PAD, NetworkAddressingLayout.LINE_H);
        everyBox.setVisible(shown && addingDomain);
        final NetworkAddressingPayload.Domain domain = pickedDomain();
        final int headingY = namesHeadingY();
        final int names = domain == null ? 0 : namesShown(domain);
        final int nameButtonsY = body.contentY(NetworkAddressingLayout.nameButtonsY(headingY, names));
        place(removeName, px + NetworkAddressingLayout.PAD, nameButtonsY, measure, shown && domain != null);
        removeName.setEnabled(domain != null && selectedName >= 0 && selectedName < domain.names().size());
        final int nameFormY = body.contentY(NetworkAddressingLayout.nameFormY(headingY, names));
        final int third = (pageW - 2 * NetworkAddressingLayout.PAD) / 3;
        nameField.setBounds(px + NetworkAddressingLayout.PAD, nameFormY, third - 4, NetworkAddressingLayout.FIELD_H);
        final int typeW = measure.width(DnsRecord.Type.CNAME.id()) + BUTTON_ROOM;
        typeButton.setBounds(px + NetworkAddressingLayout.PAD + third, nameFormY, typeW,
                NetworkAddressingLayout.BUTTON_H);
        final int addW = fit(addName, measure);
        final int targetX = px + NetworkAddressingLayout.PAD + third + typeW + 4;
        targetField.setBounds(targetX, nameFormY, px + pageW - NetworkAddressingLayout.PAD - addW - 4 - targetX,
                NetworkAddressingLayout.FIELD_H);
        addName.setBounds(px + pageW - NetworkAddressingLayout.PAD - addW, nameFormY, addW,
                NetworkAddressingLayout.BUTTON_H);
        for (final UiComponent part : List.of(nameField, typeButton, targetField, addName)) {
            part.setVisible(shown && domain != null);
        }
    }

    private void place(final Button button, final int x, final int y, final Font measure, final boolean visible) {
        button.setBounds(x, y, fit(button, measure), NetworkAddressingLayout.BUTTON_H);
        button.setVisible(visible);
    }

    /* A form's row across the page: {@code field} filling it, then {@code ok} and {@code cancel} at its end. */
    private void placeRow(final TextField field, final Button ok, final Button cancel, final int px, final int y,
                          final Font measure, final boolean visible) {
        final int okW = fit(ok, measure);
        final int cancelW = fit(cancel, measure);
        final int fieldRight = px + pageW - NetworkAddressingLayout.PAD - okW - cancelW - 8;
        field.setBounds(px + NetworkAddressingLayout.PAD, y, fieldRight - px - NetworkAddressingLayout.PAD,
                NetworkAddressingLayout.FIELD_H);
        ok.setBounds(fieldRight + 4, y, okW, NetworkAddressingLayout.BUTTON_H);
        cancel.setBounds(fieldRight + 8 + okW, y, cancelW, NetworkAddressingLayout.BUTTON_H);
        field.setVisible(visible);
        ok.setVisible(visible);
        cancel.setVisible(visible);
    }

    /** How wide {@code button} is drawn: its words and the room around them. */
    static int fit(final Button button, final Font measure) {
        return measure.width(button.label()) + BUTTON_ROOM;
    }

    // what is done

    private void startEdit(final Editing what) {
        final NetworkAddressingPayload.Row row = pickedRow();
        if (row == null) {
            return;
        }
        editing = what;
        edit.sync(what == Editing.ADDRESS ? row.ipv4() : row.hostname());
    }

    private void finishEdit() {
        final NetworkAddressingPayload.Row row = pickedRow();
        if (row != null) {
            act(editing == Editing.ADDRESS ? "fix" : "rename", row.node(), edit.edit().strip());
        }
        editing = Editing.NONE;
    }

    private void release() {
        final NetworkAddressingPayload.Row row = pickedRow();
        if (row != null) {
            act("release", row.node());
        }
    }

    /* The computer picked on the Addresses page, or null for none. */
    @Nullable
    private NetworkAddressingPayload.Row pickedRow() {
        return data == null || selectedRow < 0 || selectedRow >= data.rows().size() ? null
                : data.rows().get(selectedRow);
    }

    private void addDomain() {
        act("add_domain", domainField.edit().strip(), every ? "1" : "0");
        domainField.sync("");
        addingDomain = false;
    }

    private void removeDomain() {
        final NetworkAddressingPayload.Domain domain = pickedDomain();
        if (domain != null) {
            act("remove_domain", domain.name());
            selectedZone = 0;
        }
    }

    private void addName() {
        final NetworkAddressingPayload.Domain domain = pickedDomain();
        if (domain != null && !nameField.edit().isBlank() && !targetField.edit().isBlank()) {
            act("set_name", domain.name(), nameField.edit().strip(), TYPES.get(type).id(), targetField.edit().strip());
            nameField.sync("");
            targetField.sync("");
        }
    }

    private void removeName() {
        final NetworkAddressingPayload.Domain domain = pickedDomain();
        if (domain != null && selectedName >= 0 && selectedName < domain.names().size()) {
            act("remove_name", domain.name(), domain.names().get(selectedName).name());
            selectedName = -1;
        }
    }

    /** Asks the server to do {@code verb} with {@code args} on the network. */
    void act(final String verb, final String... args) {
        acted = true;
        PacketDistributor.sendToServer(new NetworkAddressingPayload.Act(host, verb, List.of(args)));
    }

    /** Why the last thing done on the tab was refused, empty when it was not. */
    Text notice() {
        return notice;
    }

    @Nullable
    private NetworkAddressingPayload.Domain pickedDomain() {
        return data == null || selectedZone < 1 || selectedZone > data.own().size() ? null
                : data.own().get(selectedZone - 1);
    }

    private static int namesShown(final NetworkAddressingPayload.Domain domain) {
        return domain.names().size() + (domain.everyComputer() ? 1 : 0);
    }

    private boolean anyDuplicate() {
        return !duplicateName.isEmpty();
    }

    private int namesHeadingY() {
        return NetworkAddressingLayout.namesHeadingY(1 + data.own().size(), addingDomain, anyDuplicate());
    }

    private int dnsHeight() {
        final NetworkAddressingPayload.Domain domain = pickedDomain();
        return NetworkAddressingLayout.dnsHeight(namesHeadingY(), domain == null ? 0 : namesShown(domain));
    }

    // drawing the tab

    private void render(final GuiGraphics g, final Font f, final int x, final int y, final int w) {
        g.fill(x, y, x + NetworkAddressingLayout.SIDE_W, y + sheet.height(), skin.panelBg());
        for (int i = 0; i < PAGES.size(); i++) {
            final int rowY = y + NetworkAddressingLayout.PAD + i * NetworkAddressingLayout.SIDE_ROW_H;
            if (page == i) {
                g.fill(x, rowY - 2, x + NetworkAddressingLayout.SIDE_W, rowY + NetworkAddressingLayout.SIDE_ROW_H - 2,
                        skin.listSelect());
            }
            // In small letters, a long name on two lines, so none is cut.
            final List<String> name = TextTable.wrap(GameText.resolve(PAGES.get(i)),
                    Texts.smallFits(NetworkAddressingLayout.SIDE_W - 6), f::width);
            final int lines = Math.min(name.size(), 2);
            for (int line = 0; line < lines; line++) {
                Texts.small(g, f, name.get(line), x + 4, rowY + (NetworkAddressingLayout.SIDE_ROW_H
                        - lines * NetworkAddressingLayout.SIDE_LINE_H) / 2 - 1 + line
                        * NetworkAddressingLayout.SIDE_LINE_H, skin.text());
            }
        }
        final int px = x + NetworkAddressingLayout.PAGE_X;
        if (page == PAGE_DNS) {
            renderDns(g, f, px, y, pageW);
        } else if (page == PAGE_PORTS) {
            ports.render(g, f, px, y, pageW, data, skin, PALETTE.get().on(), PALETTE.get().conflict());
        } else if (page == PAGE_CERTIFICATES) {
            certificates.render(g, f, px, y, pageW, data, skin, PALETTE.get().on(), PALETTE.get().conflict());
        } else {
            renderAddresses(g, f, px, y, pageW);
        }
    }

    private void renderAddresses(final GuiGraphics g, final Font f, final int x, final int y, final int w) {
        band(g, f, x, y + NetworkAddressingLayout.NETWORK_HEADING_Y, w,
                GameText.resolve(NetworkAddressingTexts.THIS_NETWORK));
        final String outside = data.publicIpv4().isEmpty() ? GameText.resolve(NetworkAddressingTexts.PUBLIC_NONE)
                : data.gateways() > 1 ? GameText.resolve(NetworkAddressingTexts.GATEWAYS.with(data.publicIpv4(),
                        data.gateways())) : data.publicIpv4();
        pair(g, f, x, y + NetworkAddressingLayout.lineY(0), w, NetworkAddressingTexts.DOMAINS,
                String.join(", ", data.domains()));
        pair(g, f, x, y + NetworkAddressingLayout.lineY(1), w, NetworkAddressingTexts.PUBLIC, outside);
        pair(g, f, x, y + NetworkAddressingLayout.lineY(2), w, NetworkAddressingTexts.IPV6, data.prefix());
        pair(g, f, x, y + NetworkAddressingLayout.lineY(3), w, NetworkAddressingTexts.INSIDE, data.inside());
        final int rows = data.rows().size();
        band(g, f, x, y + NetworkAddressingLayout.COMPUTERS_HEADING_Y, w, rows < data.computers()
                ? GameText.resolve(NetworkAddressingTexts.COMPUTERS_FIRST.with(rows, data.computers()))
                : GameText.resolve(NetworkAddressingTexts.COMPUTERS));
        renderComputers(g, f, x, y, w);
        renderNotice(g, f, x, y + NetworkAddressingLayout.noticeY(rows), w);
        note(g, f, x, y + NetworkAddressingLayout.hintY(rows), w, NetworkAddressingTexts.HINT,
                NetworkAddressingLayout.HINT_LINES);
    }

    /* The computers' table: its headings, the IPv6 column only where it has room, then a row a computer. */
    private void renderComputers(final GuiGraphics g, final Font f, final int x, final int y, final int w) {
        final int columnsY = y + NetworkAddressingLayout.COLUMNS_Y;
        g.fill(x, columnsY, x + w, columnsY + NetworkAddressingLayout.COLUMNS_H, skin.panelBg());
        final boolean wide = NetworkAddressingLayout.showsIpv6(w);
        final List<String> headings = new ArrayList<>(List.of(GameText.resolve(NetworkAddressingTexts.NAME),
                GameText.resolve(NetworkAddressingTexts.HOSTNAME), GameText.resolve(NetworkAddressingTexts.IPV4)));
        if (wide) {
            headings.add(GameText.resolve(NetworkAddressingTexts.IPV6_COLUMN));
        }
        headings.add(GameText.resolve(NetworkAddressingTexts.HOW));
        for (int c = 0; c < headings.size(); c++) {
            computerCell(g, f, x, w, c, columnsY + 2, headings.get(c), skin.dim());
        }
        for (int i = 0; i < data.rows().size(); i++) {
            final int rowY = y + NetworkAddressingLayout.ROWS_Y + i * NetworkAddressingLayout.ROW_H;
            // Only the rows in sight are drawn: a large network's list is many times taller than the window.
            if (rowY < body.bottom() && rowY + NetworkAddressingLayout.ROW_H > body.y()) {
                renderComputer(g, f, x, w, i, rowY, wide);
            }
        }
    }

    /* The computer of row {@code index}: its name, hostname, addresses and how it has its address. */
    private void renderComputer(final GuiGraphics g, final Font f, final int x, final int w, final int index,
                                final int rowY, final boolean wide) {
        final NetworkAddressingPayload.Row row = data.rows().get(index);
        final boolean picked = index == selectedRow;
        if (picked) {
            g.fill(x, rowY, x + w, rowY + NetworkAddressingLayout.ROW_H, skin.listSelect());
        }
        // On the picked row every word is read in the text's colour: the dim one is lost on the selection.
        final int dim = picked ? skin.text() : skin.dim();
        final int textY = rowY + 2;
        computerCell(g, f, x, w, 0, textY, row.name().isEmpty() ? row.hostname() : row.name(), skin.text());
        computerCell(g, f, x, w, 1, textY, row.hostname(), row.duplicate() ? PALETTE.get().conflict() : dim);
        computerCell(g, f, x, w, 2, textY, row.ipv4(), skin.text());
        if (wide) {
            computerCell(g, f, x, w, 3, textY, shortIpv6(row.ipv6()), skin.text());
        }
        computerCell(g, f, x, w, wide ? 4 : 3, textY, GameText.resolve(row.fixed() ? NetworkAddressingTexts.FIXED
                : NetworkAddressingTexts.DHCP), dim);
    }

    private void renderDns(final GuiGraphics g, final Font f, final int x, final int y, final int w) {
        band(g, f, x, y + NetworkAddressingLayout.ZONES_HEADING_Y, w, GameText.resolve(NetworkAddressingTexts.ZONES));
        final int zones = 1 + data.own().size();
        for (int i = 0; i < zones; i++) {
            final int rowY = y + NetworkAddressingLayout.ZONE_ROWS_Y + i * NetworkAddressingLayout.ROW_H;
            if (i == selectedZone) {
                g.fill(x, rowY, x + w, rowY + NetworkAddressingLayout.ROW_H, skin.listSelect());
            }
            final String zone = i > 0 ? data.own().get(i - 1).name()
                    : data.domains().isEmpty() ? "" : data.domains().getFirst();
            final TextKey what = i == 0 ? NetworkAddressingTexts.AUTOMATIC : data.own().get(i - 1).everyComputer()
                    ? NetworkAddressingTexts.OWN_EVERY : NetworkAddressingTexts.OWN;
            Draw.text(g, f, Texts.clip(f, zone, w / 2 - 8), x + NetworkAddressingLayout.PAD, rowY + 2, skin.text());
            final String conflict = i == 0 ? "" : data.own().get(i - 1).conflict();
            final String said = GameText.resolve(conflict.isEmpty() ? what.text()
                    : NetworkAddressingTexts.DOMAIN_CONFLICT.with(conflict));
            Draw.text(g, f, Texts.clip(f, said, w / 2 - 8), x + w / 2, rowY + 2, !conflict.isEmpty()
                    ? PALETTE.get().conflict() : i == selectedZone ? skin.text() : skin.dim());
        }
        if (anyDuplicate()) {
            final int bannerY = y + NetworkAddressingLayout.bannerY(zones, addingDomain);
            g.fill(x, bannerY, x + w, bannerY + NetworkAddressingLayout.BANNER_H, PALETTE.get().banner());
            Draw.text(g, f, Texts.clip(f, GameText.resolve(NetworkAddressingTexts.DUPLICATE.with(duplicateName)),
                    w - 2 * NetworkAddressingLayout.PAD), x + NetworkAddressingLayout.PAD, bannerY + 3,
                    PALETTE.get().conflict());
        }
        final int headingY = y + namesHeadingY();
        final NetworkAddressingPayload.Domain domain = pickedDomain();
        if (domain == null) {
            note(g, f, x, headingY, w, NetworkAddressingTexts.PICK_DOMAIN, 2);
            renderNotice(g, f, x, headingY + 2 * NetworkAddressingLayout.LINE_H + 4, w);
            return;
        }
        band(g, f, x, headingY, w, GameText.resolve(NetworkAddressingTexts.NAMES_IN.with(domain.name())));
        final int columnsY = y + NetworkAddressingLayout.nameColumnsY(namesHeadingY());
        g.fill(x, columnsY, x + w, columnsY + NetworkAddressingLayout.COLUMNS_H, skin.panelBg());
        final String[] headings = {GameText.resolve(NetworkAddressingTexts.NAME),
            GameText.resolve(NetworkAddressingTexts.TYPE), GameText.resolve(NetworkAddressingTexts.POINTS_TO)};
        for (int c = 0; c < headings.length; c++) {
            nameCell(g, f, x, w, c, columnsY + 2, headings[c], skin.dim());
        }
        final int rowsY = y + NetworkAddressingLayout.nameRowsY(namesHeadingY());
        for (int i = 0; i < domain.names().size(); i++) {
            final NetworkAddressingPayload.Name name = domain.names().get(i);
            final int rowY = rowsY + i * NetworkAddressingLayout.ROW_H;
            if (i == selectedName) {
                g.fill(x, rowY, x + w, rowY + NetworkAddressingLayout.ROW_H, skin.listSelect());
            }
            final String full = name.name().equals("@") ? domain.name() : name.name() + "." + domain.name();
            nameCell(g, f, x, w, 0, rowY + 2, full, skin.text());
            nameCell(g, f, x, w, 1, rowY + 2, name.type(), i == selectedName ? skin.text() : skin.dim());
            nameCell(g, f, x, w, 2, rowY + 2, name.target(), skin.text());
        }
        if (domain.everyComputer()) {
            final int rowY = rowsY + domain.names().size() * NetworkAddressingLayout.ROW_H;
            nameCell(g, f, x, w, 0, rowY + 2, GameText.resolve(NetworkAddressingTexts.EACH_NAME), skin.accent());
            nameCell(g, f, x, w, 1, rowY + 2, GameText.resolve(NetworkAddressingTexts.AUTO), skin.dim());
            nameCell(g, f, x, w, 2, rowY + 2, GameText.resolve(NetworkAddressingTexts.ITS_ADDRESS), skin.dim());
        }
        renderNotice(g, f, x, y + NetworkAddressingLayout.nameFormY(namesHeadingY(), namesShown(domain))
                + NetworkAddressingLayout.NAME_FORM_H + 4, w);
    }

    private void renderNotice(final GuiGraphics g, final Font f, final int x, final int y, final int w) {
        noticeLine(g, f, x, y, w, PALETTE.get().conflict());
    }

    /** Why the last thing done on the tab was refused, on the line at {@code y}; nothing when it was not. */
    void noticeLine(final GuiGraphics g, final Font f, final int x, final int y, final int w, final int colour) {
        if (!notice.english().isEmpty()) {
            Draw.text(g, f, Texts.clip(f, GameText.resolve(notice), w - 2 * NetworkAddressingLayout.PAD),
                    x + NetworkAddressingLayout.PAD, y, colour);
        }
    }

    /** {@code text} wrapped to the page from {@code y} down, at most {@code most} lines, as a page's note. */
    void note(final GuiGraphics g, final Font f, final int x, final int y, final int w, final TextKey text,
              final int most) {
        final List<String> lines = TextWrap.lines(f, GameText.resolve(text), w - 2 * NetworkAddressingLayout.PAD);
        for (int i = 0; i < lines.size() && i < most; i++) {
            Draw.text(g, f, lines.get(i), x + NetworkAddressingLayout.PAD, y + i * NetworkAddressingLayout.LINE_H,
                    skin.dim());
        }
    }

    /** A label and its value on the network's lines, the value clipped to what is left of {@code w}. */
    void pair(final GuiGraphics g, final Font f, final int x, final int y, final int w, final TextKey label,
              final String value) {
        pair(g, f, x, y, w, label, value, NetworkAddressingLayout.VALUE_X);
    }

    /** The same, with the value starting {@code valueX} along, for a page whose labels are longer. */
    void pair(final GuiGraphics g, final Font f, final int x, final int y, final int w, final TextKey label,
              final String value, final int valueX) {
        Draw.text(g, f, Texts.clip(f, GameText.resolve(label), valueX - 6), x + NetworkAddressingLayout.PAD, y,
                skin.dim());
        Draw.text(g, f, Texts.clip(f, value, w - valueX - 2 * NetworkAddressingLayout.PAD), x + valueX, y,
                skin.text());
    }

    /** A section's heading on its band, as the desktop marks a group. */
    void band(final GuiGraphics g, final Font f, final int x, final int y, final int w, final String text) {
        g.fill(x, y, x + w, y + NetworkAddressingLayout.HEADING_H, skin.listHover());
        Draw.text(g, f, Texts.clip(f, text, w - 2 * NetworkAddressingLayout.PAD), x + NetworkAddressingLayout.PAD,
                y + 2, skin.text());
    }

    private static void computerCell(final GuiGraphics g, final Font f, final int x, final int w, final int column,
                                     final int y, final String text, final int colour) {
        TableCells.draw(g, f, COMPUTER_COLUMNS, x, w, column, y, text, colour);
    }

    private static void nameCell(final GuiGraphics g, final Font f, final int x, final int w, final int column,
                                 final int y, final String text, final int colour) {
        TableCells.draw(g, f, NAME_COLUMNS, x, w, column, y, text, colour);
    }

    /* An IPv6 address by its last groups, as the table has room for: 2001:db8:68:24::31 is ...68:24::31. */
    private static String shortIpv6(final String ipv6) {
        final String[] parts = ipv6.split(":");
        return parts.length > 4 ? "..." + ipv6.substring(ipv6.indexOf(parts[2] + ":" + parts[3])) : ipv6;
    }

    /* A click on the sheet: a page of the list, a computer, a zone or a name. */
    private boolean click(final double mx, final double my) {
        if (data == null) {
            return false;
        }
        final int localX = (int) Math.floor(mx) - sheet.x();
        final int localY = (int) Math.floor(my) - sheet.y();
        if (localX < NetworkAddressingLayout.SIDE_W) {
            // From the top of the first row's highlight: the padding above it picks nothing, as integer division
            // would round a click there up to the first page.
            final int offset = localY - NetworkAddressingLayout.PAD + 2;
            if (offset >= 0 && offset / NetworkAddressingLayout.SIDE_ROW_H < PAGES.size()) {
                show(offset / NetworkAddressingLayout.SIDE_ROW_H);
                return true;
            }
            return false;
        }
        if (page == PAGE_PORTS) {
            return ports.click(localY, data);
        }
        if (page == PAGE_CERTIFICATES) {
            return certificates.click(localY, data);
        }
        if (page == PAGE_ADDRESSES) {
            return pick(localY - NetworkAddressingLayout.ROWS_Y, data.rows().size(), row -> selectedRow = row);
        }
        final int zones = 1 + data.own().size();
        if (pick(localY - NetworkAddressingLayout.ZONE_ROWS_Y, zones, zone -> {
            selectedZone = zone;
            selectedName = -1;
        })) {
            return true;
        }
        final NetworkAddressingPayload.Domain domain = pickedDomain();
        return domain != null && pick(localY - NetworkAddressingLayout.nameRowsY(namesHeadingY()),
                domain.names().size(), name -> selectedName = name);
    }

    /* Picks the row {@code offset} falls on, of {@code count}; false when it falls on none. */
    private static boolean pick(final int offset, final int count, final IntConsumer picked) {
        if (offset < 0) {
            return false;
        }
        final int row = offset / NetworkAddressingLayout.ROW_H;
        if (row >= count) {
            return false;
        }
        picked.accept(row);
        return true;
    }

    /** The tab's content, drawn in one pass under its fields and buttons, and its rows and pages clicked. */
    private final class Sheet extends UiComponent {
        @Override
        public void render(final GuiGraphics g, final UiContext ctx) {
            if (data != null) {
                NetworkAddressingView.this.render(g, ctx.font(), x(), y(), width());
            }
        }

        @Override
        public boolean mouseClicked(final double mx, final double my, final int button) {
            return button == 0 && click(mx, my);
        }
    }

    /** The tab's colours: a duplicated hostname and a refusal's notice, a conflict's banner, a rule in force. */
    private record Colours(int conflict, int banner, int on) {
    }
}
