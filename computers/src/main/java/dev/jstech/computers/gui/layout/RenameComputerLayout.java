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
 * Where everything of the Rename this computer dialog stands (computers/docs/design/internet.md): the name people see
 * with its rule under it, the hostname the network knows with its rule and whether it is free, the full name it will
 * resolve as, and the two buttons at the foot. Pure numbers, relative to the dialog's content, which the dialog draws
 * by and its test checks.
 */
public final class RenameComputerLayout {

    /** The dialog's size, title bar included, as its popup is asked for. */
    public static final int W = 260;
    public static final int H = 156;
    public static final int PAD = 8;
    public static final int LINE_H = 9;
    public static final int FIELD_H = 13;
    public static final int BUTTON_W = 60;
    public static final int BUTTON_H = 13;
    /** The two fields' captions, fields and rules, from the top of the content. */
    public static final int NAME_CAPTION_Y = 4;
    public static final int NAME_FIELD_Y = NAME_CAPTION_Y + LINE_H + 1;
    public static final int NAME_RULE_Y = NAME_FIELD_Y + FIELD_H + 2;
    public static final int HOST_CAPTION_Y = NAME_RULE_Y + LINE_H + 4;
    public static final int HOST_FIELD_Y = HOST_CAPTION_Y + LINE_H + 1;
    public static final int HOST_RULE_Y = HOST_FIELD_Y + FIELD_H + 2;
    /** Whether the hostname typed is free, under its rule. */
    public static final int STATUS_Y = HOST_RULE_Y + LINE_H;
    /** The full name it will resolve as, and on Frames the line about the DNS under it. */
    public static final int FULL_NAME_Y = STATUS_Y + LINE_H + 4;
    public static final int DNS_NOTE_Y = FULL_NAME_Y + LINE_H;
    /** The title bar a popup draws above its content. */
    public static final int TITLE_H = 14;

    private RenameComputerLayout() {
    }

    /** The content's height: the dialog less its title bar. */
    public static int contentH() {
        return H - TITLE_H;
    }

    /** Where the buttons stand, from the top of the content. */
    public static int buttonsY() {
        return contentH() - BUTTON_H - PAD;
    }

    /** The dialog's content laid out, for its test. */
    public static GuiLayout layout() {
        final int w = W - 2;
        final GuiLayout layout = new GuiLayout(w, contentH());
        layout.textBox("nameCaption", PAD, NAME_CAPTION_Y, w - 2 * PAD, LINE_H);
        layout.box("nameField", PAD, NAME_FIELD_Y, w - 2 * PAD, FIELD_H);
        layout.textBox("nameRule", PAD, NAME_RULE_Y, w - 2 * PAD, LINE_H);
        layout.textBox("hostCaption", PAD, HOST_CAPTION_Y, w - 2 * PAD, LINE_H);
        layout.box("hostField", PAD, HOST_FIELD_Y, w - 2 * PAD, FIELD_H);
        layout.textBox("hostRule", PAD, HOST_RULE_Y, w - 2 * PAD, LINE_H);
        layout.textBox("status", PAD, STATUS_Y, w - 2 * PAD, LINE_H);
        layout.textBox("fullName", PAD, FULL_NAME_Y, w - 2 * PAD, LINE_H);
        layout.textBox("dnsNote", PAD, DNS_NOTE_Y, w - 2 * PAD, LINE_H);
        layout.box("ok", w - PAD - 2 * BUTTON_W - 4, buttonsY(), BUTTON_W, BUTTON_H);
        layout.box("cancel", w - PAD - BUTTON_W, buttonsY(), BUTTON_W, BUTTON_H);
        return layout;
    }
}
