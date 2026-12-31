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
import dev.jstech.core.client.gui.component.Panel;
import dev.jstech.core.client.gui.component.Popup;
import dev.jstech.core.client.gui.component.ScrollPanel;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.client.gui.component.UiComponent;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.util.ShortId;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * What the Network Manager's Addressing page is working on (computers/docs/design/internet.md). Its first part, the
 * computers and their addresses, {@link NetAddressesPage} draws; the field an address is fixed or a hostname set in is
 * here. Its DNS part shows the network's zones, raises a conflict's banner, and adds and removes the domains the
 * network gives itself and the names set in them; the port forwarding and the certificates are parts of their own.
 *
 * <p>Every position on it is read from {@link NetworkAddressingLayout}, the same numbers its test checks.
 */
@PaletteHolder
final class NetworkAddressingView {

    private final IHostAddress host;
    /* Hands this page the window's keyboard, for a field opened by what the page draws rather than by a component. */
    private final Consumer<UiComponent> keyboard;
    private final Panel whole = new Panel();
    private final Panel foot = new Panel();
    private final ScrollPanel body = new ScrollPanel();
    private final Sheet sheet = new Sheet();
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
    /* Why the last thing done here was refused, kept until the next thing is done, through the page's refreshes. */
    private Text notice = Text.EMPTY;
    /* The part the last thing was done on, which is the one that says how it went. */
    private Part actedOn = Part.ADDRESSES;
    /* Whether that was a name added, whose two fields wait for the answer to say it was taken. */
    private boolean addedName;
    private Part part = Part.ADDRESSES;
    private int selectedRow = -1;
    /* The short id of a computer to be picked once they are known, empty for none, and whether to ask its name. */
    private String wanted = "";
    private boolean nameWanted;
    /* The zone picked on the DNS part: 0 the network's own <name>.com, then its own domains. */
    private int selectedZone;
    private int selectedName = -1;
    /* What the edit field along the foot is for: nothing, an address, or a hostname. */
    private Editing editing = Editing.NONE;
    private boolean addingDomain;
    private boolean every = true;
    private int type;
    private int pageW;
    private final Every refresh = new Every(REFRESH_MS);

    /* How often the page is asked for again while it shows, for computers that came, went or changed. */
    private static final long REFRESH_MS = 2000L;
    /* The room a button keeps around its words. */
    private static final int BUTTON_ROOM = 14;
    private static final List<DnsRecord.Type> TYPES = List.of(DnsRecord.Type.values());
    /* The names' table of a domain. */
    private static final TableCells.Columns NAME_COLUMNS = new TableCells.Columns(NetworkAddressingLayout::nameColumnX,
            width -> NetworkAddressingLayout.nameColumns(), NetworkAddressingLayout.PAD, 0);
    /**
     * A duplicated hostname and the notice of a refusal; a conflict's banner; a forwarding rule in force:
     * app/network_addressing.
     */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "app/network_addressing",
            new Colours(0xFFC42B1C, 0x33C42B1C, 0xFF2E8B3E));

    NetworkAddressingView(final IHostAddress host, final Consumer<UiComponent> keyboard) {
        this.host = host;
        this.keyboard = keyboard;
        this.whole.add(this.body);
        this.whole.add(this.foot);
        this.body.add(this.sheet);
        // Enter in a form's field does what its OK does.
        this.edit = this.foot.add(new TextField(Hostnames.MOST).setOnEnter(typed -> this.finishEdit()));
        this.editOk = this.foot.add(new Button(GameText.resolve(NetworkAddressingTexts.OK), this::finishEdit)
                .setPrimary(true));
        this.editCancel = this.foot.add(new Button(GameText.resolve(NetworkAddressingTexts.CANCEL),
                () -> this.editing = Editing.NONE));
        this.addDomain = this.body.add(new Button(GameText.resolve(NetworkAddressingTexts.ADD_DOMAIN),
                this::startDomain));
        this.removeDomain = this.body.add(new Button(GameText.resolve(NetworkAddressingTexts.REMOVE),
                this::removeDomain));
        this.domainField = this.body.add(new TextField(OwnDomain.MOST).setOnEnter(typed -> this.addDomain()));
        this.everyBox = this.body.add(new Checkbox(() -> GameText.resolve(NetworkAddressingTexts.EVERY),
                () -> this.every, () -> this.every = !this.every));
        this.domainOk = this.body.add(new Button(GameText.resolve(NetworkAddressingTexts.OK), this::addDomain)
                .setPrimary(true));
        this.domainCancel = this.body.add(new Button(GameText.resolve(NetworkAddressingTexts.CANCEL),
                () -> this.addingDomain = false));
        this.addName = this.body.add(new Button(GameText.resolve(NetworkAddressingTexts.ADD_NAME), this::addName));
        this.removeName = this.body.add(new Button(GameText.resolve(NetworkAddressingTexts.REMOVE),
                this::removeName));
        this.nameField = this.body.add(new TextField(Hostnames.MOST));
        this.typeButton = this.body.add(new Button(() -> TYPES.get(this.type).id(),
                () -> this.type = (this.type + 1) % TYPES.size()));
        this.targetField = this.body.add(new TextField(OwnDomain.MOST).setOnEnter(typed -> this.addName()));
        this.ports = new NetworkPortsPage(this, this.body);
        this.certificates = new NetworkCertificatesPage(this, this.body);
    }

    /** The page's fields, buttons and scrolling parts, which the window adds to its own components. */
    UiComponent component() {
        return this.whole;
    }

    /** Takes what the server says the page shows, if it is about this window's Mainframe. */
    void accept(final NetworkAddressingPayload payload) {
        if (!payload.hostPos().equals(this.host)) {
            return;
        }
        final NetworkAddressingPayload.Row before = this.pickedRow();
        this.data = payload;
        this.duplicateName = payload.rows().stream().filter(NetworkAddressingPayload.Row::duplicate)
                .map(NetworkAddressingPayload.Row::hostname).findFirst().orElse("");
        /*
         * Only the answer to what was done says whether it was refused. A look at the page asked for a moment before
         * comes first and says nothing of it: taken for the answer, it said a name refused had been taken.
         */
        if (payload.answer()) {
            final Text said = payload.notice();
            // Left meanwhile, the part it was done on is not there to say it, and no other says it in its place.
            this.notice = this.part == this.actedOn ? said : Text.EMPTY;
            this.certificates.answered(said);
            if (this.addedName) {
                this.addedName = false;
                if (said.english().isEmpty()) {
                    /*
                     * Set whatever has the keyboard: a field being typed in keeps its text from the server's, so the
                     * one clicked last stayed full while the other emptied.
                     */
                    this.nameField.set("");
                    this.targetField.set("");
                }
            }
        }
        // The computer picked stays picked, wherever it is on the list by now.
        this.selectedRow = before == null ? -1 : this.rowOf(before.node());
        if (this.selectedZone > payload.own().size()) {
            this.selectedZone = 0;
        }
        this.pickWanted();
    }

    /** Asks the server what the page shows. */
    void request() {
        PacketDistributor.sendToServer(new NetworkAddressingPayload.Request(this.host));
    }

    /** Whether the server has answered yet. */
    boolean hasState() {
        return this.data != null;
    }

    /** The part shown. */
    Part part() {
        return this.part;
    }

    /** The part shown and the row picked in it, each named after {@code page}. */
    void shares(final SharedFields fields, final String page) {
        fields.one(page + "part", () -> this.part, this::show, Part.values())
                .number(page + "row", () -> this.selectedRow, told -> this.selectedRow = told);
    }

    /** Shows that part, letting go of the forms of the others. */
    void show(final Part shown) {
        if (this.part != shown) {
            // What a part said of the last thing done on it is that part's, and is not carried to the next.
            this.notice = Text.EMPTY;
        }
        this.part = shown;
        this.editing = Editing.NONE;
        this.addingDomain = false;
        this.body.setScroll(0);
        this.ports.leave();
        this.certificates.leave();
    }

    /** The Port forwarding part, for tests to read and click. */
    NetworkPortsPage ports() {
        return this.ports;
    }

    /** The Certificates part, for tests to read and click. */
    NetworkCertificatesPage certificates() {
        return this.certificates;
    }

    /** The dialog open over the page, which takes the window's clicks and keys; null for none. */
    @Nullable
    Popup openDialog() {
        return this.part == Part.CERTIFICATES ? this.certificates.openDialog() : null;
    }

    /** Draws the dialog open over the page, in the window's rectangle. */
    void renderModal(final GuiGraphics g, final UiContext ctx, final int x, final int y, final int width,
                     final int height) {
        if (this.part == Part.CERTIFICATES) {
            this.certificates.renderModal(g, ctx, x, y, width, height);
        }
    }

    /**
     * What is said of the network on the Certificates part, its id and the server its authority runs on; empty on
     * every other.
     */
    String headerLine(final String networkId) {
        if (this.part != Part.CERTIFICATES || this.data == null) {
            return "";
        }
        return GameText.resolve(this.data.authority().present()
                ? NetworkAddressingTexts.CA_LINE.with(networkId, this.data.authority().host())
                : NetworkAddressingTexts.NO_CA_LINE.with(networkId));
    }

    /** The centre of the Port forwarding part's rule {@code index}, from the last frame drawn; for tests. */
    int[] rulePoint(final int index) {
        return new int[] {this.sheet.x() + this.pageW / 2, this.sheet.y() + NetworkAddressingLayout.RULE_ROWS_Y
                + index * NetworkAddressingLayout.ROW_H + NetworkAddressingLayout.ROW_H / 2};
    }

    /** The centre of the Certificates part's certificate {@code index}, from the last frame drawn; for tests. */
    int[] certificatePoint(final int index) {
        return new int[] {this.sheet.x() + this.pageW / 2, this.sheet.y() + NetworkAddressingLayout.CERT_ROWS_Y
                + index * NetworkAddressingLayout.ROW_H + NetworkAddressingLayout.ROW_H / 2};
    }

    /** What the server last said the page shows, or null before it has. */
    @Nullable
    NetworkAddressingPayload data() {
        return this.data;
    }

    /** How many computers the page lists, as the server last said; for tests. */
    int rows() {
        return this.data == null ? 0 : this.data.rows().size();
    }

    // the computers

    /** Which computer of the list is picked, -1 for none. */
    int picked() {
        return this.selectedRow;
    }

    void pickRow(final int index) {
        this.selectedRow = index;
        this.editing = Editing.NONE;
    }

    /** Picks the computer of that short id, now or as soon as the computers are known. */
    void pick(final String id) {
        this.show(Part.ADDRESSES);
        this.wanted = id;
        this.nameWanted = false;
        this.pickWanted();
    }

    /** The computer picked, or null for none. */
    @Nullable
    NetworkAddressingPayload.Row pickedRow() {
        return this.data == null || this.selectedRow < 0 || this.selectedRow >= this.data.rows().size() ? null
                : this.data.rows().get(this.selectedRow);
    }

    /** Whether an address or a hostname is being typed along the foot. */
    boolean editing() {
        return this.editing != Editing.NONE;
    }

    /** Opens the field the picked computer's address is fixed in. */
    void editAddress() {
        this.startEdit(Editing.ADDRESS);
    }

    /** Opens the field the picked computer's hostname is set in, once the computers are known. */
    void editName() {
        if (this.pickedRow() == null) {
            this.nameWanted = true;
        } else {
            this.startEdit(Editing.HOSTNAME);
        }
    }

    /** Lets the picked computer's address go back to a lease. */
    void release() {
        final NetworkAddressingPayload.Row row = this.pickedRow();
        if (row != null) {
            this.act("release", row.node());
        }
    }

    /** Goes to where a name is given in a domain, pointing at the picked computer; to a domain's form with none yet. */
    void nameIt() {
        final NetworkAddressingPayload.Row row = this.pickedRow();
        if (row == null || this.data == null) {
            return;
        }
        this.show(Part.DNS);
        this.targetField.set(row.hostname());
        if (this.data.own().isEmpty()) {
            this.startDomain();
            return;
        }
        this.selectedZone = Math.max(1, this.selectedZone);
        this.takeKeyboard(this.body, this.nameField);
    }

    /** Lays the page out in the rectangle the window gives it, and keeps it fresh while it shows. */
    void layout(final int x, final int y, final int width, final int height, final boolean shown, final OsSkin osSkin,
                final Font measure) {
        this.skin = osSkin;
        final boolean ready = shown && this.data != null;
        this.whole.setVisible(ready);
        this.body.setVisible(ready && this.part != Part.ADDRESSES);
        this.foot.setVisible(ready && this.part == Part.ADDRESSES && this.editing());
        if (!shown) {
            return;
        }
        this.keepFresh();
        if (this.data == null) {
            return;
        }
        this.whole.setBounds(x, y, width, height);
        this.pageW = width - 16;
        final int px = x + 8;
        final int footY = y + height - NetAddressesPage.FOOT_H;
        this.foot.setBounds(x, footY, width, NetAddressesPage.FOOT_H);
        this.placeRow(this.edit, this.editOk, this.editCancel, px, footY + 3, measure, this.editing());
        final int top = y + NetAddressesPage.UNDER_CHIPS;
        final int room = height - NetAddressesPage.UNDER_CHIPS - 2;
        this.body.setBounds(px, top, width - 10, room);
        final int contentH = switch (this.part) {
            case DNS -> this.dnsHeight();
            case PORTS -> this.ports.height(this.data);
            case CERTIFICATES -> this.certificates.height(this.data);
            case ADDRESSES -> 0;
        };
        this.body.setContentHeight(Math.max(contentH, room));
        this.sheet.setBounds(px, this.body.contentY(0), this.pageW, Math.max(contentH, room));
        this.layoutDns(px, measure);
        this.ports.layout(px, this.pageW, this.body, measure, this.part == Part.PORTS, this.data);
        this.certificates.layout(px, this.body, measure, this.part == Part.CERTIFICATES, this.data);
    }

    /** How wide {@code button} is drawn: its words and the room around them. */
    static int fit(final Button button, final Font measure) {
        return measure.width(button.label()) + BUTTON_ROOM;
    }

    /** Asks the server to do {@code verb} with {@code args} on the network. */
    void act(final String verb, final String... args) {
        this.actedOn = this.part;
        PacketDistributor.sendToServer(new NetworkAddressingPayload.Act(this.host, verb, List.of(args)));
    }

    /** Why the last thing done on the page was refused, empty when it was not. */
    Text notice() {
        return this.notice;
    }

    /** The colour a refusal is written in, for the parts that say one in a dialog of their own. */
    int refusalColour() {
        return PALETTE.get().conflict();
    }

    /** Why the last thing done was refused, on the line at {@code y}; nothing when it was not. */
    void noticeLine(final GuiGraphics g, final Font f, final int x, final int y, final int w, final int colour) {
        if (!this.notice.english().isEmpty()) {
            Draw.text(g, f, Texts.clip(f, GameText.resolve(this.notice), w - 2 * NetworkAddressingLayout.PAD),
                    x + NetworkAddressingLayout.PAD, y, colour);
        }
    }

    /** {@code text} wrapped to the page from {@code y} down, at most {@code most} lines, as a part's note. */
    void note(final GuiGraphics g, final Font f, final int x, final int y, final int w, final TextKey text,
              final int most) {
        final List<String> lines = TextWrap.lines(f, GameText.resolve(text), w - 2 * NetworkAddressingLayout.PAD);
        for (int i = 0; i < lines.size() && i < most; i++) {
            Draw.text(g, f, lines.get(i), x + NetworkAddressingLayout.PAD, y + i * NetworkAddressingLayout.LINE_H,
                    this.skin.dim());
        }
    }

    /** A label and its value on a part's lines, the value starting {@code valueX} along and cut to what is left. */
    void pair(final GuiGraphics g, final Font f, final int x, final int y, final int w, final TextKey label,
              final String value, final int valueX) {
        Draw.text(g, f, Texts.clip(f, GameText.resolve(label), valueX - 6), x + NetworkAddressingLayout.PAD, y,
                this.skin.dim());
        Draw.text(g, f, Texts.clip(f, value, w - valueX - 2 * NetworkAddressingLayout.PAD), x + valueX, y,
                this.skin.text());
    }

    /** A section's heading on its band, as the desktop marks a group. */
    void band(final GuiGraphics g, final Font f, final int x, final int y, final int w, final String text) {
        g.fill(x, y, x + w, y + NetworkAddressingLayout.HEADING_H, this.skin.listHover());
        Draw.text(g, f, Texts.clip(f, text, w - 2 * NetworkAddressingLayout.PAD), x + NetworkAddressingLayout.PAD,
                y + 2, this.skin.text());
    }

    /*
     * Asks again now and then while the page shows, but not while something is being typed or a dialog is up, which an
     * answer would overwrite, nor for the picture on the monitor's face.
     */
    private void keepFresh() {
        if (!OffscreenDesktop.drawingFace() && this.editing == Editing.NONE && !this.addingDomain
                && !this.ports.editing() && this.certificates.openDialog() == null && this.refresh.due()) {
            this.request();
        }
    }

    private void layoutDns(final int px, final Font measure) {
        final boolean shown = this.part == Part.DNS;
        final int zones = 1 + this.data.own().size();
        final int zoneButtonsY = this.body.contentY(NetworkAddressingLayout.zoneButtonsY(zones));
        place(this.addDomain, px + NetworkAddressingLayout.PAD, zoneButtonsY, measure, shown && !this.addingDomain);
        place(this.removeDomain, this.addDomain.x() + this.addDomain.width() + 4, zoneButtonsY, measure,
                shown && !this.addingDomain);
        this.removeDomain.setEnabled(this.selectedZone > 0);
        final int formY = this.body.contentY(NetworkAddressingLayout.domainFormY(zones));
        this.placeRow(this.domainField, this.domainOk, this.domainCancel, px, formY, measure,
                shown && this.addingDomain);
        this.everyBox.setBounds(px + NetworkAddressingLayout.PAD, formY + NetworkAddressingLayout.FIELD_H + 4,
                this.pageW - 2 * NetworkAddressingLayout.PAD, NetworkAddressingLayout.LINE_H);
        this.everyBox.setVisible(shown && this.addingDomain);
        final NetworkAddressingPayload.Domain domain = this.pickedDomain();
        final int headingY = this.namesHeadingY();
        final int names = domain == null ? 0 : namesShown(domain);
        final int nameButtonsY = this.body.contentY(NetworkAddressingLayout.nameButtonsY(headingY, names));
        place(this.removeName, px + NetworkAddressingLayout.PAD, nameButtonsY, measure, shown && domain != null);
        this.removeName.setEnabled(domain != null && this.selectedName >= 0
                && this.selectedName < domain.names().size());
        final int nameFormY = this.body.contentY(NetworkAddressingLayout.nameFormY(headingY, names));
        final int third = (this.pageW - 2 * NetworkAddressingLayout.PAD) / 3;
        this.nameField.setBounds(px + NetworkAddressingLayout.PAD, nameFormY, third - 4,
                NetworkAddressingLayout.FIELD_H);
        final int typeW = measure.width(DnsRecord.Type.CNAME.id()) + BUTTON_ROOM;
        this.typeButton.setBounds(px + NetworkAddressingLayout.PAD + third, nameFormY, typeW,
                NetworkAddressingLayout.BUTTON_H);
        final int addW = fit(this.addName, measure);
        final int targetX = px + NetworkAddressingLayout.PAD + third + typeW + 4;
        this.targetField.setBounds(targetX, nameFormY, px + this.pageW - NetworkAddressingLayout.PAD - addW - 4
                - targetX, NetworkAddressingLayout.FIELD_H);
        this.addName.setBounds(px + this.pageW - NetworkAddressingLayout.PAD - addW, nameFormY, addW,
                NetworkAddressingLayout.BUTTON_H);
        for (final UiComponent piece : List.of(this.nameField, this.typeButton, this.targetField, this.addName)) {
            piece.setVisible(shown && domain != null);
        }
    }

    private static void place(final Button button, final int x, final int y, final Font measure,
                              final boolean visible) {
        button.setBounds(x, y, fit(button, measure), NetworkAddressingLayout.BUTTON_H);
        button.setVisible(visible);
    }

    /* A form's row across the page: {@code field} filling it, then {@code ok} and {@code cancel} at its end. */
    private void placeRow(final TextField field, final Button ok, final Button cancel, final int px, final int y,
                          final Font measure, final boolean visible) {
        final int okW = fit(ok, measure);
        final int cancelW = fit(cancel, measure);
        final int fieldRight = px + this.pageW - NetworkAddressingLayout.PAD - okW - cancelW - 8;
        field.setBounds(px + NetworkAddressingLayout.PAD, y, fieldRight - px - NetworkAddressingLayout.PAD,
                NetworkAddressingLayout.FIELD_H);
        ok.setBounds(fieldRight + 4, y, okW, NetworkAddressingLayout.BUTTON_H);
        cancel.setBounds(fieldRight + 8 + okW, y, cancelW, NetworkAddressingLayout.BUTTON_H);
        field.setVisible(visible);
        ok.setVisible(visible);
        cancel.setVisible(visible);
    }

    // what is done

    private void startEdit(final Editing what) {
        final NetworkAddressingPayload.Row row = this.pickedRow();
        if (row == null) {
            return;
        }
        this.editing = what;
        /*
         * The field opens with the keyboard in it and what it holds selected, so the new address or name is typed
         * straight over the old one: without the keyboard the typing went nowhere and OK kept what was there.
         */
        this.edit.set(what == Editing.ADDRESS ? row.ipv4() : row.hostname());
        this.takeKeyboard(this.foot, this.edit);
        this.edit.selectAll();
    }

    /* Hands the window's keyboard to that field, through the panels it is in. */
    private void takeKeyboard(final Panel in, final TextField field) {
        this.keyboard.accept(this.whole);
        this.whole.focus(in);
        in.focus(field);
    }

    private void pickWanted() {
        if (this.data == null || this.wanted.isEmpty()) {
            return;
        }
        for (int i = 0; i < this.data.rows().size(); i++) {
            if (ShortId.of(this.data.rows().get(i).node()).equals(this.wanted)) {
                this.selectedRow = i;
            }
        }
        this.wanted = "";
        if (this.nameWanted) {
            this.nameWanted = false;
            this.startEdit(Editing.HOSTNAME);
        }
    }

    private int rowOf(final String node) {
        for (int i = 0; i < this.data.rows().size(); i++) {
            if (this.data.rows().get(i).node().equals(node)) {
                return i;
            }
        }
        return -1;
    }

    /* Opens the form a domain is added with, the keyboard in its field. */
    private void startDomain() {
        this.addingDomain = true;
        this.takeKeyboard(this.body, this.domainField);
    }

    private void finishEdit() {
        final NetworkAddressingPayload.Row row = this.pickedRow();
        if (row != null && this.editing != Editing.NONE) {
            this.act(this.editing == Editing.ADDRESS ? "fix" : "rename", row.node(), this.edit.edit().strip());
        }
        this.editing = Editing.NONE;
    }

    private void addDomain() {
        if (!this.addingDomain) {
            return;
        }
        this.act("add_domain", this.domainField.edit().strip(), this.every ? "1" : "0");
        this.domainField.set("");
        this.addingDomain = false;
    }

    private void removeDomain() {
        final NetworkAddressingPayload.Domain domain = this.pickedDomain();
        if (domain != null) {
            this.act("remove_domain", domain.name());
            this.selectedZone = 0;
        }
    }

    private void addName() {
        final NetworkAddressingPayload.Domain domain = this.pickedDomain();
        if (domain != null && !this.nameField.edit().isBlank() && !this.targetField.edit().isBlank()) {
            this.act("set_name", domain.name(), this.nameField.edit().strip(), TYPES.get(this.type).id(),
                    this.targetField.edit().strip());
            // Both fields are emptied once the server took the name, and neither when it refused it.
            this.addedName = true;
        }
    }

    private void removeName() {
        final NetworkAddressingPayload.Domain domain = this.pickedDomain();
        if (domain != null && this.selectedName >= 0 && this.selectedName < domain.names().size()) {
            this.act("remove_name", domain.name(), domain.names().get(this.selectedName).name());
            this.selectedName = -1;
        }
    }

    @Nullable
    private NetworkAddressingPayload.Domain pickedDomain() {
        return this.data == null || this.selectedZone < 1 || this.selectedZone > this.data.own().size() ? null
                : this.data.own().get(this.selectedZone - 1);
    }

    private static int namesShown(final NetworkAddressingPayload.Domain domain) {
        return domain.names().size() + (domain.everyComputer() ? 1 : 0);
    }

    private boolean anyDuplicate() {
        return !this.duplicateName.isEmpty();
    }

    private int namesHeadingY() {
        return NetworkAddressingLayout.namesHeadingY(1 + this.data.own().size(), this.addingDomain,
                this.anyDuplicate());
    }

    private int dnsHeight() {
        final NetworkAddressingPayload.Domain domain = this.pickedDomain();
        return NetworkAddressingLayout.dnsHeight(this.namesHeadingY(), domain == null ? 0 : namesShown(domain));
    }

    // drawing the parts that scroll

    private void render(final GuiGraphics g, final Font f, final int x, final int y) {
        final Colours c = PALETTE.get();
        switch (this.part) {
            case DNS -> this.renderDns(g, f, x, y, this.pageW);
            case PORTS -> this.ports.render(g, f, x, y, this.pageW, this.data, this.skin, c.on(), c.conflict());
            case CERTIFICATES -> this.certificates.render(g, f, x, y, this.pageW, this.data, this.skin, c.on(),
                    c.conflict());
            case ADDRESSES -> {
            }
        }
    }

    private void renderDns(final GuiGraphics g, final Font f, final int x, final int y, final int w) {
        this.band(g, f, x, y + NetworkAddressingLayout.ZONES_HEADING_Y, w,
                GameText.resolve(NetworkAddressingTexts.ZONES));
        final int zones = 1 + this.data.own().size();
        for (int i = 0; i < zones; i++) {
            this.renderZone(g, f, x, y + NetworkAddressingLayout.ZONE_ROWS_Y + i * NetworkAddressingLayout.ROW_H, w,
                    i);
        }
        if (this.anyDuplicate()) {
            final int bannerY = y + NetworkAddressingLayout.bannerY(zones, this.addingDomain);
            g.fill(x, bannerY, x + w, bannerY + NetworkAddressingLayout.BANNER_H, PALETTE.get().banner());
            Draw.text(g, f, Texts.clip(f, GameText.resolve(NetworkAddressingTexts.DUPLICATE.with(this.duplicateName)),
                    w - 2 * NetworkAddressingLayout.PAD), x + NetworkAddressingLayout.PAD, bannerY + 3,
                    PALETTE.get().conflict());
        }
        final int headingY = y + this.namesHeadingY();
        final NetworkAddressingPayload.Domain domain = this.pickedDomain();
        if (domain == null) {
            this.note(g, f, x, headingY, w, NetworkAddressingTexts.PICK_DOMAIN, 2);
            this.noticeLine(g, f, x, headingY + 2 * NetworkAddressingLayout.LINE_H + 4, w, PALETTE.get().conflict());
            return;
        }
        this.band(g, f, x, headingY, w, GameText.resolve(NetworkAddressingTexts.NAMES_IN.with(domain.name())));
        this.renderNames(g, f, x, y, w, domain);
        this.noticeLine(g, f, x, y + NetworkAddressingLayout.nameFormY(this.namesHeadingY(), namesShown(domain))
                + NetworkAddressingLayout.NAME_FORM_H + 4, w, PALETTE.get().conflict());
    }

    /* The zone at {@code index}: the network's own <name>.com, or a domain it gave itself, and what is said of it. */
    private void renderZone(final GuiGraphics g, final Font f, final int x, final int rowY, final int w,
                            final int index) {
        if (index == this.selectedZone) {
            g.fill(x, rowY, x + w, rowY + NetworkAddressingLayout.ROW_H, this.skin.listSelect());
        }
        final String zone = index > 0 ? this.data.own().get(index - 1).name()
                : this.data.domains().isEmpty() ? "" : this.data.domains().getFirst();
        final TextKey what = index == 0 ? NetworkAddressingTexts.AUTOMATIC
                : this.data.own().get(index - 1).everyComputer() ? NetworkAddressingTexts.OWN_EVERY
                : NetworkAddressingTexts.OWN;
        final int ink = this.skin.listRowText(index == this.selectedZone);
        Draw.text(g, f, Texts.clip(f, zone, w / 2 - 8), x + NetworkAddressingLayout.PAD, rowY + 2, ink);
        final String conflict = index == 0 ? "" : this.data.own().get(index - 1).conflict();
        final String said = GameText.resolve(conflict.isEmpty() ? what.text()
                : NetworkAddressingTexts.DOMAIN_CONFLICT.with(conflict));
        Draw.text(g, f, Texts.clip(f, said, w / 2 - 8), x + w / 2, rowY + 2, !conflict.isEmpty()
                ? PALETTE.get().conflict() : index == this.selectedZone ? ink : this.skin.dim());
    }

    private void renderNames(final GuiGraphics g, final Font f, final int x, final int y, final int w,
                             final NetworkAddressingPayload.Domain domain) {
        final int columnsY = y + NetworkAddressingLayout.nameColumnsY(this.namesHeadingY());
        g.fill(x, columnsY, x + w, columnsY + NetworkAddressingLayout.COLUMNS_H, this.skin.panelBg());
        final String[] headings = {GameText.resolve(NetworkAddressingTexts.NAME),
            GameText.resolve(NetworkAddressingTexts.TYPE), GameText.resolve(NetworkAddressingTexts.POINTS_TO)};
        for (int c = 0; c < headings.length; c++) {
            nameCell(g, f, x, w, c, columnsY + 2, headings[c], this.skin.dim());
        }
        final int rowsY = y + NetworkAddressingLayout.nameRowsY(this.namesHeadingY());
        for (int i = 0; i < domain.names().size(); i++) {
            final NetworkAddressingPayload.Name name = domain.names().get(i);
            final int rowY = rowsY + i * NetworkAddressingLayout.ROW_H;
            final boolean picked = i == this.selectedName;
            if (picked) {
                g.fill(x, rowY, x + w, rowY + NetworkAddressingLayout.ROW_H, this.skin.listSelect());
            }
            // On the picked row every word is read in the text's colour: the dim one is lost on the selection.
            final int ink = this.skin.listRowText(picked);
            final String full = "@".equals(name.name()) ? domain.name() : name.name() + "." + domain.name();
            nameCell(g, f, x, w, 0, rowY + 2, full, ink);
            nameCell(g, f, x, w, 1, rowY + 2, name.type(), picked ? ink : this.skin.dim());
            nameCell(g, f, x, w, 2, rowY + 2, name.leads() ? name.target()
                    : GameText.resolve(NetworkAddressingTexts.NO_ANSWER.with(name.target())),
                    name.leads() ? ink : PALETTE.get().conflict());
        }
        if (domain.everyComputer()) {
            final int rowY = rowsY + domain.names().size() * NetworkAddressingLayout.ROW_H;
            nameCell(g, f, x, w, 0, rowY + 2, GameText.resolve(NetworkAddressingTexts.EACH_NAME), this.skin.accent());
            nameCell(g, f, x, w, 1, rowY + 2, GameText.resolve(NetworkAddressingTexts.AUTO), this.skin.dim());
            nameCell(g, f, x, w, 2, rowY + 2, GameText.resolve(NetworkAddressingTexts.ITS_ADDRESS), this.skin.dim());
        }
    }

    private static void nameCell(final GuiGraphics g, final Font f, final int x, final int w, final int column,
                                 final int y, final String text, final int colour) {
        TableCells.draw(g, f, NAME_COLUMNS, x, w, column, y, text, colour);
    }

    /* A click on what scrolls: a rule, a certificate, a zone or a name. */
    private boolean click(final double my) {
        if (this.data == null) {
            return false;
        }
        final int localY = (int) Math.floor(my) - this.sheet.y();
        return switch (this.part) {
            case ADDRESSES -> false;
            case PORTS -> this.ports.click(localY, this.data);
            case CERTIFICATES -> this.certificates.click(localY, this.data);
            case DNS -> this.clickDns(localY);
        };
    }

    private boolean clickDns(final int localY) {
        if (pick(localY - NetworkAddressingLayout.ZONE_ROWS_Y, 1 + this.data.own().size(), zone -> {
            this.selectedZone = zone;
            this.selectedName = -1;
        })) {
            return true;
        }
        final NetworkAddressingPayload.Domain domain = this.pickedDomain();
        return domain != null && pick(localY - NetworkAddressingLayout.nameRowsY(this.namesHeadingY()),
                domain.names().size(), name -> this.selectedName = name);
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

    /** The parts of the page, in the order they are chosen from. */
    enum Part {

        ADDRESSES("addresses", NetworkAddressingTexts.ADDRESSES),
        DNS("dns", NetworkAddressingTexts.DNS),
        PORTS("ports", NetworkAddressingTexts.PORTS),
        CERTIFICATES("certificates", NetworkAddressingTexts.CERTIFICATES);

        private final String id;
        private final TextKey title;

        Part(final String id, final TextKey title) {
            this.id = id;
            this.title = title;
        }

        String id() {
            return this.id;
        }

        TextKey title() {
            return this.title;
        }
    }

    /* What the field along the foot takes. */
    private enum Editing {
        NONE,
        ADDRESS,
        HOSTNAME
    }

    /** What scrolls, drawn in one pass under its fields and buttons, and its rows clicked. */
    private final class Sheet extends UiComponent {
        @Override
        public void render(final GuiGraphics g, final UiContext ctx) {
            if (NetworkAddressingView.this.data != null) {
                NetworkAddressingView.this.render(g, ctx.font(), this.x(), this.y());
            }
        }

        @Override
        public boolean mouseClicked(final double mx, final double my, final int button) {
            return button == 0 && NetworkAddressingView.this.click(my);
        }
    }

    /** The page's colours: a duplicated hostname and a refusal's notice, a conflict's banner, a rule in force. */
    private record Colours(int conflict, int banner, int on) {
    }
}
