/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui.layout;

import dev.jstech.core.gui.layout.GuiLayout;

/**
 * Where everything of the Network Manager's Addressing tab stands (computers/docs/design/internet.md): the pages'
 * list on the left, and on the right the Addresses page (the network's own line, its computers, what can be done to
 * one) or the DNS page (its zones, a name conflict's banner, the names set in a domain). Pure numbers, which the view
 * draws by and its test checks.
 */
public final class NetworkAddressingLayout {

    public static final int PAD = 4;
    public static final int LINE_H = 10;
    public static final int ROW_H = 11;
    public static final int HEADING_H = 12;
    public static final int COLUMNS_H = 12;
    public static final int BUTTON_H = 12;
    public static final int FIELD_H = 12;
    /** The pages' list on the left, a row of it, and a line of a row whose name takes two. */
    public static final int SIDE_W = 66;
    public static final int SIDE_ROW_H = 18;
    public static final int SIDE_LINE_H = 7;
    /** Where a page starts, right of the list. */
    public static final int PAGE_X = SIDE_W + 6;
    /** The value column of the network's lines. */
    public static final int VALUE_X = 62;
    public static final int NETWORK_HEADING_Y = 0;
    /** The network's own lines: its domains, its public IPv4, its IPv6 prefix and its range inside. */
    public static final int NETWORK_LINES = 4;
    public static final int FIRST_LINE_Y = HEADING_H + 3;
    public static final int COMPUTERS_HEADING_Y = FIRST_LINE_Y + NETWORK_LINES * (LINE_H + 1) + 5;
    public static final int COLUMNS_Y = COMPUTERS_HEADING_Y + HEADING_H + 2;
    public static final int ROWS_Y = COLUMNS_Y + COLUMNS_H + 1;
    /** The hint under the Addresses page, at most this many lines. */
    public static final int HINT_LINES = 3;
    public static final int ZONES_HEADING_Y = 0;
    public static final int ZONE_ROWS_Y = HEADING_H + 2;
    /** The form that adds a domain: its field's row and the box under it. */
    public static final int DOMAIN_FORM_H = FIELD_H + 4 + LINE_H;
    /** The banner a name conflict raises: two lines. */
    public static final int BANNER_H = 2 * LINE_H + 4;
    /** The form that adds a name: its two fields and the type between them. */
    public static final int NAME_FORM_H = FIELD_H;
    /** The page width from which the computers' table has room for the IPv6 column. */
    public static final int WIDE_TABLE = 300;
    /** The gateway's lines on the Port forwarding page: its address in the federation, its IPv6, its networks. */
    public static final int GATEWAY_LINES = 3;
    public static final int RULES_HEADING_Y = FIRST_LINE_Y + GATEWAY_LINES * (LINE_H + 1) + 5;
    public static final int RULE_COLUMNS_Y = RULES_HEADING_Y + HEADING_H + 2;
    public static final int RULE_ROWS_Y = RULE_COLUMNS_Y + COLUMNS_H + 1;
    /** The form that puts a rule in place: three rows of fields, the last with the box and its buttons. */
    public static final int RULE_FORM_H = 3 * (FIELD_H + 4);
    /** The note under the Port forwarding page, at most this many lines. */
    public static final int NOTE_LINES = 4;
    /** The authority's lines on the Certificates page: its name, the server it runs on, who trusts it. */
    public static final int AUTHORITY_LINES = 3;
    /** Where the authority's values start: past "Trusted by", the longest of its labels. */
    public static final int AUTHORITY_VALUE_X = 76;
    /** Where the button under the authority stands: Export root certificate, or Set up. */
    public static final int AUTHORITY_BUTTON_Y = FIRST_LINE_Y + AUTHORITY_LINES * (LINE_H + 1) + 2;
    public static final int CERTS_HEADING_Y = AUTHORITY_BUTTON_Y + BUTTON_H + 6;
    public static final int CERT_COLUMNS_Y = CERTS_HEADING_Y + HEADING_H + 2;
    public static final int CERT_ROWS_Y = CERT_COLUMNS_Y + COLUMNS_H + 1;
    /** The lines of the note under the certificates. */
    public static final int CERT_NOTE_LINES = 3;
    /** The certificate dialogs: Issue a certificate, and Set up a certificate authority. */
    public static final int ISSUE_W = 240;
    public static final int ISSUE_H = 140;
    public static final int SETUP_H = 92;
    public static final int DIALOG_ROW = 16;
    public static final int DIALOG_LABEL_W = 56;
    public static final int DIALOG_BUTTON_W = 50;
    public static final int RADIO_H = 12;
    /** The lengths a certificate is issued for: 90 days, 365 days, no limit. */
    public static final int VALIDITIES = 3;
    public static final int ISSUE_NOTE_LINES = 2;
    /* Where each column of the computers' table starts, in thousandths: name, hostname, IPv4, IPv6, how. */
    private static final int[] COMPUTER_COLUMNS = {0, 300, 500, 680, 880};
    /* The same, narrower, with no IPv6 column: name, hostname, IPv4, how. */
    private static final int[] NARROW_COLUMNS = {0, 330, 620, 870};
    /* Where each column of a domain's names starts, in thousandths: name, type, points to. */
    private static final int[] NAME_COLUMNS = {0, 440, 570};
    /* Where each column of the forwarding rules starts, in thousandths: name, outside, protocol, inside, on. */
    private static final int[] RULE_COLUMNS = {0, 340, 470, 600, 920};
    /* Where the certificates' columns start, in thousandths, as the mock has them: for, issued, expires, state. */
    private static final int[] CERT_COLUMNS = {0, 437, 611, 796};

    private NetworkAddressingLayout() {
    }

    /** Whether the computers' table shows the IPv6 column in a page {@code width} wide. */
    public static boolean showsIpv6(final int width) {
        return width >= WIDE_TABLE;
    }

    /** Where column {@code column} of the computers' table starts, in a page {@code width} wide. */
    public static int computerColumnX(final int width, final int column) {
        final int[] columns = showsIpv6(width) ? COMPUTER_COLUMNS : NARROW_COLUMNS;
        return PAD + (width - 2 * PAD) * columns[column] / 1000;
    }

    /** How many columns the computers' table has in a page {@code width} wide. */
    public static int computerColumns(final int width) {
        return (showsIpv6(width) ? COMPUTER_COLUMNS : NARROW_COLUMNS).length;
    }

    /** Where column {@code column} of a domain's names starts, in a page {@code width} wide. */
    public static int nameColumnX(final int width, final int column) {
        return PAD + (width - 2 * PAD) * NAME_COLUMNS[column] / 1000;
    }

    /** How many columns a domain's names have. */
    public static int nameColumns() {
        return NAME_COLUMNS.length;
    }

    /** Where the network's line {@code line} stands, 0 its domains. */
    public static int lineY(final int line) {
        return FIRST_LINE_Y + line * (LINE_H + 1);
    }

    /** Where the Addresses page's buttons stand, under {@code rows} computers. */
    public static int buttonsY(final int rows) {
        return ROWS_Y + Math.max(1, rows) * ROW_H + 6;
    }

    /** Where the line saying why something was refused stands, under the buttons. */
    public static int noticeY(final int rows) {
        return buttonsY(rows) + BUTTON_H + 4;
    }

    /** Where the Addresses page's hint starts. */
    public static int hintY(final int rows) {
        return noticeY(rows) + LINE_H + 2;
    }

    /** How tall the Addresses page is with {@code rows} computers. */
    public static int addressesHeight(final int rows) {
        return hintY(rows) + HINT_LINES * LINE_H + PAD;
    }

    /** Where the DNS page's zone buttons stand, under {@code zones} zones. */
    public static int zoneButtonsY(final int zones) {
        return ZONE_ROWS_Y + Math.max(1, zones) * ROW_H + 4;
    }

    /** Where the form adding a domain stands, under the zone buttons. */
    public static int domainFormY(final int zones) {
        return zoneButtonsY(zones) + BUTTON_H + 4;
    }

    /** Where a name conflict's banner stands: under the buttons, or under the form while a domain is being added. */
    public static int bannerY(final int zones, final boolean adding) {
        return domainFormY(zones) + (adding ? DOMAIN_FORM_H + 4 : 0) + 2;
    }

    /** Where the names of the domain picked start: their heading, under the banner when there is one. */
    public static int namesHeadingY(final int zones, final boolean adding, final boolean banner) {
        return bannerY(zones, adding) + (banner ? BANNER_H + 6 : 0);
    }

    /** Where a domain's names' columns stand. */
    public static int nameColumnsY(final int namesHeadingY) {
        return namesHeadingY + HEADING_H + 2;
    }

    /** Where a domain's names' rows start. */
    public static int nameRowsY(final int namesHeadingY) {
        return nameColumnsY(namesHeadingY) + COLUMNS_H + 1;
    }

    /** Where the name buttons stand, under {@code names} names (and the line for every computer's own). */
    public static int nameButtonsY(final int namesHeadingY, final int names) {
        return nameRowsY(namesHeadingY) + Math.max(1, names) * ROW_H + 4;
    }

    /** Where the form adding a name stands, under the name buttons. */
    public static int nameFormY(final int namesHeadingY, final int names) {
        return nameButtonsY(namesHeadingY, names) + BUTTON_H + 4;
    }

    /** How tall the DNS page is. */
    public static int dnsHeight(final int namesHeadingY, final int names) {
        return nameFormY(namesHeadingY, names) + NAME_FORM_H + 4 + LINE_H + PAD;
    }

    /** Where column {@code column} of the forwarding rules starts, in a page {@code width} wide. */
    public static int ruleColumnX(final int width, final int column) {
        return PAD + (width - 2 * PAD) * RULE_COLUMNS[column] / 1000;
    }

    /** How many columns the forwarding rules have. */
    public static int ruleColumns() {
        return RULE_COLUMNS.length;
    }

    /** Where the Port forwarding page's buttons stand, under {@code rules} rules. */
    public static int ruleButtonsY(final int rules) {
        return RULE_ROWS_Y + Math.max(1, rules) * ROW_H + 6;
    }

    /** Where the form putting a rule in place stands, under the buttons. */
    public static int ruleFormY(final int rules) {
        return ruleButtonsY(rules) + BUTTON_H + 4;
    }

    /** Where the line saying why a rule was refused stands: under the buttons, or under the form while it shows. */
    public static int portsNoticeY(final int rules, final boolean editing) {
        return ruleFormY(rules) + (editing ? RULE_FORM_H + 2 : 0);
    }

    /** Where the Port forwarding page's note starts. */
    public static int portsNoteY(final int rules, final boolean editing) {
        return portsNoticeY(rules, editing) + LINE_H + 2;
    }

    /** How tall the Port forwarding page is with {@code rules} rules. */
    public static int portsHeight(final int rules, final boolean editing) {
        return portsNoteY(rules, editing) + NOTE_LINES * LINE_H + PAD;
    }

    /** The Port forwarding page laid out in a page {@code width} wide with {@code rules} rules; for its test. */
    public static GuiLayout ports(final int width, final int rules, final boolean editing) {
        final GuiLayout layout = new GuiLayout(width, portsHeight(rules, editing));
        layout.box("gatewayHeading", 0, NETWORK_HEADING_Y, width, HEADING_H);
        for (int i = 0; i < GATEWAY_LINES; i++) {
            layout.textBox("gatewayLine" + i, PAD, lineY(i), width - 2 * PAD, LINE_H);
        }
        layout.box("rulesHeading", 0, RULES_HEADING_Y, width, HEADING_H);
        layout.box("ruleColumns", 0, RULE_COLUMNS_Y, width, COLUMNS_H);
        for (int i = 0; i < Math.max(1, rules); i++) {
            layout.box("rule" + i, 0, RULE_ROWS_Y + i * ROW_H, width, ROW_H);
        }
        layout.box("ruleButtons", PAD, ruleButtonsY(rules), width - 2 * PAD, BUTTON_H);
        if (editing) {
            for (int i = 0; i < 3; i++) {
                layout.box("ruleForm" + i, PAD, ruleFormY(rules) + i * (FIELD_H + 4), width - 2 * PAD, FIELD_H);
            }
        }
        layout.textBox("notice", PAD, portsNoticeY(rules, editing), width - 2 * PAD, LINE_H);
        for (int i = 0; i < NOTE_LINES; i++) {
            layout.textBox("note" + i, PAD, portsNoteY(rules, editing) + i * LINE_H, width - 2 * PAD, LINE_H);
        }
        return layout;
    }

    /** Where column {@code column} of the Certificates page's table starts, in a page {@code width} wide. */
    public static int certColumnX(final int width, final int column) {
        return PAD + (width - 2 * PAD) * CERT_COLUMNS[column] / 1000;
    }

    /** How many columns the certificates' table has: for, issued, expires, state. */
    public static int certColumns() {
        return CERT_COLUMNS.length;
    }

    /** Where the Certificates page's buttons stand, under {@code certs} certificates. */
    public static int certButtonsY(final int certs) {
        return CERT_ROWS_Y + Math.max(1, certs) * ROW_H + 6;
    }

    /** Where the line saying what was done, or why not, stands under the buttons. */
    public static int certsNoticeY(final int certs) {
        return certButtonsY(certs) + BUTTON_H + 4;
    }

    /** Where the Certificates page's note starts. */
    public static int certsNoteY(final int certs) {
        return certsNoticeY(certs) + LINE_H + 2;
    }

    /** How tall the Certificates page is with {@code certs} certificates. */
    public static int certsHeight(final int certs) {
        return certsNoteY(certs) + CERT_NOTE_LINES * LINE_H + PAD;
    }

    /** The Certificates page laid out in a page {@code width} wide with {@code certs} certificates; for its test. */
    public static GuiLayout certificates(final int width, final int certs) {
        final GuiLayout layout = new GuiLayout(width, certsHeight(certs));
        layout.box("authorityHeading", 0, NETWORK_HEADING_Y, width, HEADING_H);
        for (int i = 0; i < AUTHORITY_LINES; i++) {
            layout.textBox("authorityLine" + i, PAD, lineY(i), width - 2 * PAD, LINE_H);
        }
        layout.box("authorityButton", PAD, AUTHORITY_BUTTON_Y, width - 2 * PAD, BUTTON_H);
        layout.box("certsHeading", 0, CERTS_HEADING_Y, width, HEADING_H);
        layout.box("certColumns", 0, CERT_COLUMNS_Y, width, COLUMNS_H);
        for (int i = 0; i < Math.max(1, certs); i++) {
            layout.box("cert" + i, 0, CERT_ROWS_Y + i * ROW_H, width, ROW_H);
        }
        layout.box("certButtons", PAD, certButtonsY(certs), width - 2 * PAD, BUTTON_H);
        layout.textBox("notice", PAD, certsNoticeY(certs), width - 2 * PAD, LINE_H);
        for (int i = 0; i < CERT_NOTE_LINES; i++) {
            layout.textBox("note" + i, PAD, certsNoteY(certs) + i * LINE_H, width - 2 * PAD, LINE_H);
        }
        return layout;
    }

    /** Where row {@code row} of a certificate dialog stands, under its title bar at {@code top}. */
    public static int dialogRowY(final int top, final int row) {
        return top + PAD + row * DIALOG_ROW;
    }

    /** The Issue a certificate dialog laid out alone: two names, three lengths, its note and buttons; for its test. */
    public static GuiLayout issueDialog() {
        final GuiLayout layout = new GuiLayout(ISSUE_W, ISSUE_H);
        final int top = HEADING_H;
        final int fieldX = PAD + DIALOG_LABEL_W;
        final int fieldW = ISSUE_W - fieldX - PAD;
        layout.textBox("forLabel", PAD, dialogRowY(top, 0) + 2, DIALOG_LABEL_W - PAD, LINE_H);
        layout.box("for", fieldX, dialogRowY(top, 0), fieldW, FIELD_H);
        layout.textBox("alsoLabel", PAD, dialogRowY(top, 1) + 2, DIALOG_LABEL_W - PAD, LINE_H);
        layout.box("also", fieldX, dialogRowY(top, 1), fieldW, FIELD_H);
        layout.textBox("validLabel", PAD, dialogRowY(top, 2) + 2, DIALOG_LABEL_W - PAD, LINE_H);
        layout.box("valid", fieldX, dialogRowY(top, 2), fieldW, VALIDITIES * RADIO_H);
        for (int i = 0; i < ISSUE_NOTE_LINES; i++) {
            layout.textBox("note" + i, PAD, issueNoteY(top) + i * LINE_H, ISSUE_W - 2 * PAD, LINE_H);
        }
        layout.box("issue", ISSUE_W - 2 * PAD - 2 * DIALOG_BUTTON_W, ISSUE_H - PAD - BUTTON_H, DIALOG_BUTTON_W,
                BUTTON_H);
        layout.box("cancel", ISSUE_W - PAD - DIALOG_BUTTON_W, ISSUE_H - PAD - BUTTON_H, DIALOG_BUTTON_W, BUTTON_H);
        return layout;
    }

    /** Where the Issue dialog's note starts, under the three lengths. */
    public static int issueNoteY(final int top) {
        return dialogRowY(top, 2) + VALIDITIES * RADIO_H + 4;
    }

    /** The Set up a certificate authority dialog laid out alone: the server it runs on, a note, buttons. */
    public static GuiLayout setupDialog() {
        final GuiLayout layout = new GuiLayout(ISSUE_W, SETUP_H);
        final int top = HEADING_H;
        layout.textBox("runsOnLabel", PAD, dialogRowY(top, 0) + 2, DIALOG_LABEL_W - PAD, LINE_H);
        layout.box("runsOn", PAD + DIALOG_LABEL_W, dialogRowY(top, 0), ISSUE_W - 2 * PAD - DIALOG_LABEL_W,
                BUTTON_H);
        for (int i = 0; i < ISSUE_NOTE_LINES; i++) {
            layout.textBox("note" + i, PAD, dialogRowY(top, 1) + 2 + i * LINE_H, ISSUE_W - 2 * PAD, LINE_H);
        }
        layout.box("setUp", ISSUE_W - 2 * PAD - 2 * DIALOG_BUTTON_W, SETUP_H - PAD - BUTTON_H, DIALOG_BUTTON_W,
                BUTTON_H);
        layout.box("cancel", ISSUE_W - PAD - DIALOG_BUTTON_W, SETUP_H - PAD - BUTTON_H, DIALOG_BUTTON_W, BUTTON_H);
        return layout;
    }

    /** The Addresses page laid out in a page {@code width} wide with {@code rows} computers; for its test. */
    public static GuiLayout addresses(final int width, final int rows, final int[] buttonWs) {
        final GuiLayout layout = new GuiLayout(width, addressesHeight(rows));
        layout.box("networkHeading", 0, NETWORK_HEADING_Y, width, HEADING_H);
        for (int i = 0; i < NETWORK_LINES; i++) {
            layout.textBox("line" + i, PAD, lineY(i), width - 2 * PAD, LINE_H);
        }
        layout.box("computersHeading", 0, COMPUTERS_HEADING_Y, width, HEADING_H);
        layout.box("columns", 0, COLUMNS_Y, width, COLUMNS_H);
        for (int i = 0; i < Math.max(1, rows); i++) {
            layout.box("row" + i, 0, ROWS_Y + i * ROW_H, width, ROW_H);
        }
        int right = width - PAD;
        for (int i = buttonWs.length - 1; i >= 0; i--) {
            right -= buttonWs[i];
            layout.box("button" + i, right, buttonsY(rows), buttonWs[i], BUTTON_H);
            right -= 4;
        }
        layout.textBox("notice", PAD, noticeY(rows), width - 2 * PAD, LINE_H);
        for (int i = 0; i < HINT_LINES; i++) {
            layout.textBox("hint" + i, PAD, hintY(rows) + i * LINE_H, width - 2 * PAD, LINE_H);
        }
        return layout;
    }

    /** The DNS page laid out in a page {@code width} wide; for its test. */
    public static GuiLayout dns(final int width, final int zones, final boolean adding, final boolean banner,
                                final int names) {
        final int headingY = namesHeadingY(zones, adding, banner);
        final GuiLayout layout = new GuiLayout(width, dnsHeight(headingY, names));
        layout.box("zonesHeading", 0, ZONES_HEADING_Y, width, HEADING_H);
        for (int i = 0; i < Math.max(1, zones); i++) {
            layout.box("zone" + i, 0, ZONE_ROWS_Y + i * ROW_H, width, ROW_H);
        }
        layout.box("zoneButtons", PAD, zoneButtonsY(zones), width - 2 * PAD, BUTTON_H);
        if (adding) {
            layout.box("domainForm", PAD, domainFormY(zones), width - 2 * PAD, DOMAIN_FORM_H);
        }
        if (banner) {
            layout.box("banner", 0, bannerY(zones, adding), width, BANNER_H);
        }
        layout.box("namesHeading", 0, headingY, width, HEADING_H);
        layout.box("nameColumns", 0, nameColumnsY(headingY), width, COLUMNS_H);
        for (int i = 0; i < Math.max(1, names); i++) {
            layout.box("name" + i, 0, nameRowsY(headingY) + i * ROW_H, width, ROW_H);
        }
        layout.box("nameButtons", PAD, nameButtonsY(headingY, names), width - 2 * PAD, BUTTON_H);
        layout.box("nameForm", PAD, nameFormY(headingY, names), width - 2 * PAD, NAME_FORM_H);
        layout.textBox("notice", PAD, nameFormY(headingY, names) + NAME_FORM_H + 4, width - 2 * PAD, LINE_H);
        return layout;
    }
}
