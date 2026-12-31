/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.gui.layout.NetworkAddressingLayout;
import dev.jstech.computers.internet.Certificate;
import dev.jstech.computers.operation.payload.network.NetworkAddressingPayload;
import dev.jstech.core.client.gui.component.Button;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Label;
import dev.jstech.core.client.gui.component.Popup;
import dev.jstech.core.client.gui.component.RadioGroup;
import dev.jstech.core.client.gui.component.ScrollPanel;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.client.gui.component.UiComponent;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.Nullable;

/**
 * The Addressing tab's Certificates page (computers/docs/design/internet.md): the network's certificate authority, the
 * server it runs on and who trusts it, with its root certificate exported from here; or, while it runs none, the way to
 * set one up on a server. Under it the certificates it issued, each with the name it is for, the days it was issued
 * and runs out, and whether it is valid, expired or revoked; a certificate is issued, renewed and revoked there. Its
 * positions are read from {@link NetworkAddressingLayout}.
 */
final class NetworkCertificatesPage {

    private final NetworkAddressingView view;
    private final Button authorityButton;
    private final Button issueButton;
    private final Button renewButton;
    private final Button revokeButton;
    private final Popup issueDialog;
    private final TextField forField;
    private final TextField alsoField;
    private final RadioGroup validity;
    private final Button issueOk;
    private final Popup setupDialog;
    private final ComputerPicker picker;
    private final Button setupOk;
    private final List<Label> issueLabels = new ArrayList<>();
    private final Label setupLabel;
    private int selected = -1;
    private int chosenValidity = NO_LIMIT;
    private int chosenServer = -1;
    /* Whether a certificate was asked for whose answer has not come: the dialog stays up until it does. */
    private boolean issuing;
    /* Why the certificate asked for was refused, said in the dialog, with what was typed still in it. */
    private Text issueRefusal = Text.EMPTY;

    /* The lengths the dialog offers, in its order, and the one it starts on: no limit, as the mock shows it. */
    private static final List<Certificate.Validity> VALIDITIES = List.of(Certificate.Validity.DAYS_90,
            Certificate.Validity.DAYS_365, Certificate.Validity.NO_LIMIT);
    private static final int NO_LIMIT = 2;
    /* A refusal has the note's lines and the one under them, which the dialog has room for over its buttons. */
    private static final int REFUSAL_LINES = NetworkAddressingLayout.ISSUE_NOTE_LINES + 1;
    private static final TableCells.Columns COLUMNS = new TableCells.Columns(NetworkAddressingLayout::certColumnX,
            width -> NetworkAddressingLayout.certColumns(), NetworkAddressingLayout.PAD, 0);
    /* What the page calls each state. */
    private static final Map<String, TextKey> STATE_WORDS = Map.of(Certificate.State.VALID.id(),
            NetworkAddressingTexts.VALID, Certificate.State.EXPIRED.id(), NetworkAddressingTexts.EXPIRED,
            Certificate.State.REVOKED.id(), NetworkAddressingTexts.REVOKED);
    /* The authority's lines: its name, the server it runs on, who trusts it. */
    private static final List<TextKey> AUTHORITY_LABELS = List.of(NetworkAddressingTexts.AUTHORITY_NAME,
            NetworkAddressingTexts.RUNS_ON, NetworkAddressingTexts.TRUSTED_BY);

    NetworkCertificatesPage(final NetworkAddressingView view, final ScrollPanel body) {
        this.view = view;
        authorityButton = body.add(new Button(this::authorityLabel, this::authorityAction));
        issueButton = body.add(new Button(GameText.resolve(NetworkAddressingTexts.ISSUE_MORE), this::openIssue));
        renewButton = body.add(new Button(GameText.resolve(NetworkAddressingTexts.RENEW),
                () -> onPicked("cert_renew")));
        revokeButton = body.add(new Button(GameText.resolve(NetworkAddressingTexts.REVOKE),
                () -> onPicked("cert_revoke")));
        issueDialog = new Popup(GameText.resolve(NetworkAddressingTexts.ISSUE_TITLE), NetworkAddressingLayout.ISSUE_W,
                NetworkAddressingLayout.ISSUE_H);
        for (final TextKey label : List.of(NetworkAddressingTexts.FOR_LABEL, NetworkAddressingTexts.ALSO_FOR,
                NetworkAddressingTexts.VALID_FOR)) {
            issueLabels.add(issueDialog.add(new Label(GameText.resolve(label))));
        }
        forField = issueDialog.add(new TextField(Certificate.MOST_NAME));
        alsoField = issueDialog.add(new TextField(Certificate.MOST_NAME)
                .setPlaceholder(GameText.resolve(NetworkAddressingTexts.ALSO_HINT)));
        final List<Supplier<String>> lengths = List.of(() -> GameText.resolve(NetworkAddressingTexts.DAYS_90),
                () -> GameText.resolve(NetworkAddressingTexts.DAYS_365),
                () -> GameText.resolve(NetworkAddressingTexts.NO_LIMIT));
        validity = issueDialog.add(new RadioGroup(lengths, () -> chosenValidity, chosen -> chosenValidity = chosen));
        issueOk = issueDialog.add(new Button(GameText.resolve(NetworkAddressingTexts.ISSUE), this::issue)
                .setPrimary(true));
        final Button issueCancel = issueDialog.add(new Button(GameText.resolve(NetworkAddressingTexts.CANCEL),
                issueDialog::close));
        issueDialog.setLayouter(p -> layoutIssue(p, issueCancel));
        setupDialog = new Popup(GameText.resolve(NetworkAddressingTexts.SETUP_TITLE), NetworkAddressingLayout.ISSUE_W,
                NetworkAddressingLayout.SETUP_H);
        setupLabel = setupDialog.add(new Label(GameText.resolve(NetworkAddressingTexts.RUNS_ON)));
        picker = setupDialog.add(new ComputerPicker(this::servers, () -> chosenServer,
                chosen -> chosenServer = chosen));
        setupOk = setupDialog.add(new Button(GameText.resolve(NetworkAddressingTexts.SET_UP_BUTTON), this::setUp)
                .setPrimary(true));
        final Button setupCancel = setupDialog.add(new Button(GameText.resolve(NetworkAddressingTexts.CANCEL),
                setupDialog::close));
        setupDialog.setLayouter(p -> layoutSetup(p, setupCancel));
    }

    /** How tall the page is with what the server last said. */
    int height(final NetworkAddressingPayload data) {
        return NetworkAddressingLayout.certsHeight(data.certificates().size());
    }

    /** Lets go of what was picked and of the dialogs, as the page is left. */
    void leave() {
        issuing = false;
        issueDialog.close();
        setupDialog.close();
    }

    /**
     * What the server answered to the last thing done on the tab: a certificate asked for was issued, and its dialog
     * goes, or was refused, and the dialog stays to say why with what was typed still in it.
     */
    void answered(final Text notice) {
        if (!issuing) {
            return;
        }
        issuing = false;
        if (notice.english().isEmpty()) {
            issueDialog.close();
        } else {
            issueRefusal = notice;
        }
    }

    /** The dialog open over the page, or null for none. */
    @Nullable
    Popup openDialog() {
        if (issueDialog.isOpen()) {
            return issueDialog;
        }
        return setupDialog.isOpen() ? setupDialog : null;
    }

    /** Draws the dialog open over the page in the window's rectangle. */
    void renderModal(final GuiGraphics g, final UiContext ctx, final int x, final int y, final int width,
                     final int height) {
        final Popup open = openDialog();
        if (open == null) {
            return;
        }
        open.renderIn(g, ctx, x, y, width, height);
        if (open == issueDialog) {
            // The note under the lengths: what a certificate with no limit means, or why the last one was refused.
            final int top = issueDialog.contentTop();
            final boolean refused = !issueRefusal.english().isEmpty();
            final List<String> note = TextWrap.lines(ctx.font(), refused ? GameText.resolve(issueRefusal)
                    : GameText.resolve(NetworkAddressingTexts.ISSUE_NOTE),
                    issueDialog.width() - 2 * NetworkAddressingLayout.PAD);
            final int most = refused ? REFUSAL_LINES : NetworkAddressingLayout.ISSUE_NOTE_LINES;
            for (int i = 0; i < note.size() && i < most; i++) {
                Draw.text(g, ctx.font(), note.get(i), issueDialog.x() + NetworkAddressingLayout.PAD,
                        NetworkAddressingLayout.issueNoteY(top) + i * NetworkAddressingLayout.LINE_H,
                        refused ? view.refusalColour() : ctx.skin().dim());
            }
        } else if (!picker.isOpen()) {
            final int top = setupDialog.contentTop();
            final List<String> note = TextWrap.lines(ctx.font(), GameText.resolve(
                    NetworkAddressingTexts.SETUP_NOTE), setupDialog.width() - 2 * NetworkAddressingLayout.PAD);
            for (int i = 0; i < note.size() && i < NetworkAddressingLayout.ISSUE_NOTE_LINES; i++) {
                Draw.text(g, ctx.font(), note.get(i), setupDialog.x() + NetworkAddressingLayout.PAD,
                        NetworkAddressingLayout.dialogRowY(top, 1) + 2 + i * NetworkAddressingLayout.LINE_H,
                        ctx.skin().dim());
            }
        }
    }

    /** Lays the page's buttons out, shown only while the page is. */
    void layout(final int px, final ScrollPanel body, final Font measure, final boolean shown,
                final NetworkAddressingPayload data) {
        if (selected >= data.certificates().size()) {
            selected = -1;
        }
        final int left = px + NetworkAddressingLayout.PAD;
        authorityButton.setBounds(left, body.contentY(NetworkAddressingLayout.AUTHORITY_BUTTON_Y),
                measure.width(authorityLabel()) + 14, NetworkAddressingLayout.BUTTON_H);
        authorityButton.setVisible(shown);
        final int buttonsY = body.contentY(NetworkAddressingLayout.certButtonsY(data.certificates().size()));
        int x = left;
        for (final Button button : List.of(issueButton, renewButton, revokeButton)) {
            final int w = NetworkAddressingView.fit(button, measure);
            button.setBounds(x, buttonsY, w, NetworkAddressingLayout.BUTTON_H);
            button.setVisible(shown);
            x += w + 4;
        }
        issueButton.setEnabled(data.authority().present());
        renewButton.setEnabled(selected >= 0);
        revokeButton.setEnabled(selected >= 0 && !Certificate.State.REVOKED.id()
                .equals(data.certificates().get(selected).state()));
        // A dialog stands in the middle of the tab, where the window's own dialogs stand.
        if (issueDialog.isOpen()) {
            issueDialog.placeIn(body.x(), body.y(), body.width(), body.height());
        }
        if (setupDialog.isOpen()) {
            setupDialog.placeIn(body.x(), body.y(), body.width(), body.height());
        }
    }

    /** Draws the page at {@code x}, {@code y}, {@code w} wide. */
    void render(final GuiGraphics g, final Font f, final int x, final int y, final int w,
                final NetworkAddressingPayload data, final OsSkin skin, final int validColour, final int badColour) {
        renderAuthority(g, f, x, y, w, data.authority(), skin);
        view.band(g, f, x, y + NetworkAddressingLayout.CERTS_HEADING_Y, w,
                GameText.resolve(NetworkAddressingTexts.CERTS_HEADING));
        final int columnsY = y + NetworkAddressingLayout.CERT_COLUMNS_Y;
        g.fill(x, columnsY, x + w, columnsY + NetworkAddressingLayout.COLUMNS_H, skin.panelBg());
        final TextKey[] headings = {NetworkAddressingTexts.FOR_COLUMN, NetworkAddressingTexts.ISSUED,
            NetworkAddressingTexts.EXPIRES, NetworkAddressingTexts.STATE};
        for (int c = 0; c < headings.length; c++) {
            cell(g, f, x, w, c, columnsY + 2, GameText.resolve(headings[c]), skin.dim());
        }
        final List<NetworkAddressingPayload.Cert> certs = data.certificates();
        if (certs.isEmpty()) {
            Draw.text(g, f, Texts.clip(f, GameText.resolve(NetworkAddressingTexts.NO_CERTS),
                    w - 2 * NetworkAddressingLayout.PAD), x + NetworkAddressingLayout.PAD,
                    y + NetworkAddressingLayout.CERT_ROWS_Y + 2, skin.dim());
        }
        for (int i = 0; i < certs.size(); i++) {
            final NetworkAddressingPayload.Cert cert = certs.get(i);
            final int rowY = y + NetworkAddressingLayout.CERT_ROWS_Y + i * NetworkAddressingLayout.ROW_H;
            if (i == selected) {
                g.fill(x, rowY, x + w, rowY + NetworkAddressingLayout.ROW_H, skin.listSelect());
            }
            final boolean valid = Certificate.State.VALID.id().equals(cert.state());
            final boolean expired = Certificate.State.EXPIRED.id().equals(cert.state());
            // On the picked row its state is read in the row's own colour: red or green is lost on the selection.
            final int ink = skin.listRowText(i == selected);
            cell(g, f, x, w, 0, rowY + 2, cert.forName(), ink);
            cell(g, f, x, w, 1, rowY + 2, GameText.resolve(NetworkAddressingTexts.DAY.with(cert.issued())), ink);
            cell(g, f, x, w, 2, rowY + 2, cert.expires() < 0 ? GameText.resolve(NetworkAddressingTexts.NEVER)
                    : GameText.resolve(NetworkAddressingTexts.DAY.with(cert.expires())), ink);
            cell(g, f, x, w, 3, rowY + 2, GameText.resolve(STATE_WORDS.getOrDefault(cert.state(),
                    NetworkAddressingTexts.VALID)), i == selected ? ink : valid ? validColour : expired ? badColour
                    : skin.dim());
        }
        view.noticeLine(g, f, x, y + NetworkAddressingLayout.certsNoticeY(certs.size()), w, skin.text());
        view.note(g, f, x, y + NetworkAddressingLayout.certsNoteY(certs.size()), w, NetworkAddressingTexts.CERTS_NOTE,
                NetworkAddressingLayout.CERT_NOTE_LINES);
    }

    /** A click on the page at {@code localY} down it: picks the certificate it falls on; false for none. */
    boolean click(final int localY, final NetworkAddressingPayload data) {
        final int offset = localY - NetworkAddressingLayout.CERT_ROWS_Y;
        if (offset < 0 || offset / NetworkAddressingLayout.ROW_H >= data.certificates().size()) {
            return false;
        }
        selected = offset / NetworkAddressingLayout.ROW_H;
        return true;
    }

    // what the client tests read and click

    /** The buttons, fields and choices a test clicks and types into, by what each is for. */
    @Nullable
    UiComponent part(final String name) {
        return switch (name) {
            case "authority" -> authorityButton;
            case "issue" -> issueButton;
            case "renew" -> renewButton;
            case "revoke" -> revokeButton;
            case "for" -> forField;
            case "also" -> alsoField;
            case "validity" -> validity;
            case "issueOk" -> issueOk;
            case "picker" -> picker;
            case "setUp" -> setupOk;
            default -> null;
        };
    }

    /** The centre of the row {@code name} in the server picker, while it is open; null otherwise. */
    @Nullable
    int[] pickerRow(final String name) {
        return picker.rowCenter(name);
    }

    /** The names the Set up dialog's list offers, in its order. */
    List<String> serverNames() {
        return servers().stream().map(ComputerPicker.Choice::name).toList();
    }

    /** The centre of length {@code index} of the Issue dialog's choices. */
    int[] validityPoint(final int index) {
        return new int[] {validity.x() + 8, validity.y() + index * NetworkAddressingLayout.RADIO_H
                + NetworkAddressingLayout.RADIO_H / 2};
    }

    // what is done

    private String authorityLabel() {
        final NetworkAddressingPayload data = view.data();
        return GameText.resolve(data != null && data.authority().present() ? NetworkAddressingTexts.EXPORT
                : NetworkAddressingTexts.SET_UP);
    }

    private void authorityAction() {
        final NetworkAddressingPayload data = view.data();
        if (data == null) {
            return;
        }
        if (data.authority().present()) {
            view.act("ca_export");
            return;
        }
        chosenServer = -1;
        setupDialog.open();
    }

    private void openIssue() {
        forField.set("");
        alsoField.set("");
        chosenValidity = NO_LIMIT;
        issuing = false;
        issueRefusal = Text.EMPTY;
        issueDialog.open();
        issueDialog.focus(forField);
    }

    /*
     * Asks for the certificate and leaves the dialog up until the server says whether it was issued: closed at once, a
     * refusal lost everything typed and was said in one cut line under the window.
     */
    private void issue() {
        if (issuing) {
            return;
        }
        issuing = true;
        issueRefusal = Text.EMPTY;
        view.act("cert_issue", forField.edit().strip(), alsoField.edit().strip(),
                String.valueOf(VALIDITIES.get(chosenValidity).days()));
    }

    private void setUp() {
        final NetworkAddressingPayload data = view.data();
        if (data != null && chosenServer >= 0 && chosenServer < data.rows().size()) {
            view.act("ca_setup", data.rows().get(chosenServer).node());
        }
        setupDialog.close();
    }

    private void onPicked(final String verb) {
        final NetworkAddressingPayload data = view.data();
        if (data != null && selected >= 0 && selected < data.certificates().size()) {
            view.act(verb, String.valueOf(data.certificates().get(selected).serial()));
        }
    }

    /* The network's computers as the picker lists them, each by its name with its full name and address under it. */
    private List<ComputerPicker.Choice> servers() {
        final NetworkAddressingPayload data = view.data();
        final List<ComputerPicker.Choice> out = new ArrayList<>();
        if (data == null) {
            return out;
        }
        final String zone = data.domains().isEmpty() ? "" : "." + data.domains().getFirst();
        for (final NetworkAddressingPayload.Row row : data.rows()) {
            final String name = row.name().isEmpty() ? row.hostname() : row.name();
            out.add(new ComputerPicker.Choice(name, row.hostname() + zone, row.ipv4()));
        }
        return out;
    }

    private void layoutIssue(final Popup p, final Button cancel) {
        final int top = p.contentTop();
        final int pad = NetworkAddressingLayout.PAD;
        final int labelX = p.x() + pad;
        final int fieldX = labelX + NetworkAddressingLayout.DIALOG_LABEL_W;
        final int fieldW = p.x() + p.width() - pad - fieldX;
        for (int row = 0; row < issueLabels.size(); row++) {
            issueLabels.get(row).setBounds(labelX, NetworkAddressingLayout.dialogRowY(top, row) + 2,
                    NetworkAddressingLayout.DIALOG_LABEL_W - pad, NetworkAddressingLayout.LINE_H);
        }
        forField.setBounds(fieldX, NetworkAddressingLayout.dialogRowY(top, 0), fieldW,
                NetworkAddressingLayout.FIELD_H);
        alsoField.setBounds(fieldX, NetworkAddressingLayout.dialogRowY(top, 1), fieldW,
                NetworkAddressingLayout.FIELD_H);
        validity.setBounds(fieldX, NetworkAddressingLayout.dialogRowY(top, 2), fieldW,
                NetworkAddressingLayout.VALIDITIES * NetworkAddressingLayout.RADIO_H);
        final int buttonsY = p.y() + p.height() - pad - NetworkAddressingLayout.BUTTON_H;
        cancel.setBounds(p.x() + p.width() - pad - NetworkAddressingLayout.DIALOG_BUTTON_W, buttonsY,
                NetworkAddressingLayout.DIALOG_BUTTON_W, NetworkAddressingLayout.BUTTON_H);
        issueOk.setBounds(cancel.x() - pad - NetworkAddressingLayout.DIALOG_BUTTON_W, buttonsY,
                NetworkAddressingLayout.DIALOG_BUTTON_W, NetworkAddressingLayout.BUTTON_H);
    }

    private void layoutSetup(final Popup p, final Button cancel) {
        final int top = p.contentTop();
        final int pad = NetworkAddressingLayout.PAD;
        final int labelX = p.x() + pad;
        setupLabel.setBounds(labelX, NetworkAddressingLayout.dialogRowY(top, 0) + 2,
                NetworkAddressingLayout.DIALOG_LABEL_W - pad, NetworkAddressingLayout.LINE_H);
        picker.setBounds(labelX + NetworkAddressingLayout.DIALOG_LABEL_W, NetworkAddressingLayout.dialogRowY(top, 0),
                p.width() - 2 * pad - NetworkAddressingLayout.DIALOG_LABEL_W, NetworkAddressingLayout.BUTTON_H);
        final int buttonsY = p.y() + p.height() - pad - NetworkAddressingLayout.BUTTON_H;
        cancel.setBounds(p.x() + p.width() - pad - NetworkAddressingLayout.DIALOG_BUTTON_W, buttonsY,
                NetworkAddressingLayout.DIALOG_BUTTON_W, NetworkAddressingLayout.BUTTON_H);
        setupOk.setBounds(cancel.x() - pad - NetworkAddressingLayout.DIALOG_BUTTON_W, buttonsY,
                NetworkAddressingLayout.DIALOG_BUTTON_W, NetworkAddressingLayout.BUTTON_H);
        setupOk.setEnabled(chosenServer >= 0);
    }

    /* The network's certificate authority: its name, where it runs and that it is trusted, or how to set one up. */
    private void renderAuthority(final GuiGraphics g, final Font f, final int x, final int y, final int w,
                                 final NetworkAddressingPayload.Authority authority, final OsSkin skin) {
        view.band(g, f, x, y + NetworkAddressingLayout.NETWORK_HEADING_Y, w,
                GameText.resolve(NetworkAddressingTexts.AUTHORITY_HEADING));
        if (authority.present()) {
            final List<String> values = List.of(authority.name(), authority.runsOn(),
                    GameText.resolve(NetworkAddressingTexts.TRUSTED_VALUE));
            for (int i = 0; i < AUTHORITY_LABELS.size(); i++) {
                view.pair(g, f, x, y + NetworkAddressingLayout.lineY(i), w, AUTHORITY_LABELS.get(i), values.get(i),
                        NetworkAddressingLayout.AUTHORITY_VALUE_X);
            }
            return;
        }
        Draw.text(g, f, Texts.clip(f, GameText.resolve(NetworkAddressingTexts.NO_AUTHORITY),
                w - 2 * NetworkAddressingLayout.PAD), x + NetworkAddressingLayout.PAD,
                y + NetworkAddressingLayout.lineY(0), skin.text());
        final List<String> how = TextWrap.lines(f, GameText.resolve(NetworkAddressingTexts.NO_AUTHORITY_HOW),
                w - 2 * NetworkAddressingLayout.PAD);
        for (int i = 0; i < how.size() && i < NetworkAddressingLayout.AUTHORITY_LINES - 1; i++) {
            Draw.text(g, f, how.get(i), x + NetworkAddressingLayout.PAD, y + NetworkAddressingLayout.lineY(i + 1),
                    skin.dim());
        }
    }

    private static void cell(final GuiGraphics g, final Font f, final int x, final int w, final int column,
                             final int y, final String text, final int colour) {
        TableCells.draw(g, f, COLUMNS, x, w, column, y, text, colour);
    }
}
