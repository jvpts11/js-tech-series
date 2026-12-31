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
 * Where the IQL Server Management Studio's database dialogs put their parts: New Database (its name, the servers to
 * keep its data on, its log, its files and the statement it makes) and Database Properties (its state, its size, its
 * files and what fills them). Both take the studio's window less a margin, the pages on the left.
 *
 * <p>Pure: no part of the game.
 */
public final class IsmsDatabaseLayout {

    /** The room left round a dialog inside the studio's window. */
    public static final int MARGIN = 8;
    /** The column of pages on a dialog's left. */
    public static final int PAGES_W = 76;
    /** A line of text, and a row of a table or of servers. */
    public static final int ROW_H = 10;
    /** The label before a field: "Database name:", "Keep its log on:". */
    public static final int LABEL_W = 86;
    /** The most servers New Database lists; more say how many more. */
    public static final int MOST_SERVERS = 4;
    /** The rows of the files table New Database and Database Properties show at most. */
    public static final int MOST_FILES = 4;
    /** The lines of the statement New Database makes. */
    public static final int SCRIPT_LINES = 3;
    /** The lines of the note under the files. */
    public static final int NOTE_LINES = 2;
    /** The width of a column of usage beside a server's box: what it holds now. */
    public static final int USAGE_X = 112;
    /* The files table's columns, in thousandths of it: logical name, type, server, size, growth, path. */
    private static final int[] FILE_COLUMNS = {0, 170, 325, 470, 580, 740};
    /** Database Properties: the label of a fact and where its value starts. */
    public static final int FACT_W = 84;
    /** Database Properties: the bar of what fills the files. */
    public static final int BAR_H = 6;

    public static final String NAME_FIELD = "name";
    public static final String SERVERS = "servers";
    public static final String DEDICATE = "dedicate";
    public static final String LOG_PICK = "log";
    public static final String FILES = "files";
    public static final String NOTE = "note";
    public static final String SCRIPT = "script";
    public static final String SCRIPT_BUTTON = "script_button";
    public static final String OK = "ok";
    public static final String CANCEL = "cancel";
    public static final String FACTS = "facts";
    public static final String BAR = "bar";
    public static final String AWAY = "away";

    private IsmsDatabaseLayout() {
    }

    /** Where column {@code column} of a files table {@code w} wide starts; its right edge for one past the last. */
    public static int fileColumn(final int column, final int w) {
        return column >= FILE_COLUMNS.length ? w : w * FILE_COLUMNS[column] / 1000;
    }

    /** The left edge of a dialog's content, past its pages. */
    public static int contentX() {
        return PAGES_W + IsmsLayout.DIALOG_PAD;
    }

    /** The width of a dialog's content in a dialog {@code w} wide. */
    public static int contentW(final int w) {
        return w - contentX() - IsmsLayout.DIALOG_PAD;
    }

    /** Where New Database's name field sits. */
    public static int nameY() {
        return IsmsLayout.DIALOG_TITLE_H + IsmsLayout.DIALOG_PAD;
    }

    /** Where New Database's first server row sits, under "Keep its data on:". */
    public static int serversY() {
        return nameY() + IsmsLayout.FIELD_H + 4 + ROW_H;
    }

    /** Where the box to dedicate the servers sits, under {@code servers} rows of them. */
    public static int dedicateY(final int servers) {
        return serversY() + Math.min(MOST_SERVERS, Math.max(1, servers)) * ROW_H + 2;
    }

    /** Where the log's picker sits. */
    public static int logY(final int servers) {
        return dedicateY(servers) + ROW_H + 3;
    }

    /** Where the files table's heading sits, under its "Database files:" label. */
    public static int filesY(final int servers) {
        return logY(servers) + IsmsLayout.FIELD_H + 3 + ROW_H;
    }

    /** Where the note under the files table sits, for {@code files} rows. */
    public static int noteY(final int servers, final int files) {
        return filesY(servers) + (Math.min(MOST_FILES, files) + 1) * ROW_H + 2;
    }

    /** Where the statement's box sits. */
    public static int scriptY(final int servers, final int files) {
        return noteY(servers, files) + NOTE_LINES * ROW_H + 2;
    }

    /** How tall New Database is: everything above, then its buttons. */
    public static int newDatabaseH(final int servers, final int files) {
        // The statement's box and its border, then the buttons: at its worst it stays within a screen's 256 rows.
        return scriptY(servers, files) + SCRIPT_LINES * ROW_H + 2 + IsmsLayout.DIALOG_PAD + IsmsLayout.FIELD_H
                + IsmsLayout.DIALOG_PAD;
    }

    /** New Database at its worst: the most servers and files, {@code w} wide. */
    public static GuiLayout newDatabase(final int w, final int servers, final int files) {
        final int h = newDatabaseH(servers, files);
        final int x = contentX();
        final int cw = contentW(w);
        final int buttonsY = h - IsmsLayout.DIALOG_PAD - IsmsLayout.FIELD_H;
        final int bw = IsmsLayout.DIALOG_BUTTON_W;
        return new GuiLayout(w, h)
                .box(NAME_FIELD, x + LABEL_W, nameY(), cw - LABEL_W, IsmsLayout.FIELD_H)
                .box(SERVERS, x, serversY(), cw, Math.min(MOST_SERVERS, servers) * ROW_H)
                .box(DEDICATE, x, dedicateY(servers), cw, ROW_H)
                .box(LOG_PICK, x + LABEL_W, logY(servers), cw - LABEL_W, IsmsLayout.FIELD_H)
                .box(FILES, x, filesY(servers), cw, (Math.min(MOST_FILES, files) + 1) * ROW_H)
                .box(NOTE, x, noteY(servers, files), cw, NOTE_LINES * ROW_H)
                .box(SCRIPT, x, scriptY(servers, files), cw, SCRIPT_LINES * ROW_H + 2)
                .box(SCRIPT_BUTTON, w - IsmsLayout.DIALOG_PAD * 3 - bw * 3, buttonsY, bw, IsmsLayout.FIELD_H)
                .box(OK, w - IsmsLayout.DIALOG_PAD * 2 - bw * 2, buttonsY, bw, IsmsLayout.FIELD_H)
                .box(CANCEL, w - IsmsLayout.DIALOG_PAD - bw, buttonsY, bw, IsmsLayout.FIELD_H);
    }

    /** How tall Database Properties is, for {@code files} rows of files. */
    public static int propertiesH(final int files) {
        return awayY(files) + ROW_H * 2 + IsmsLayout.DIALOG_PAD + IsmsLayout.FIELD_H + IsmsLayout.DIALOG_PAD;
    }

    /** Where Database Properties' files table sits, under its five facts and its own "Database files:" label. */
    public static int propertiesFilesY() {
        return IsmsLayout.DIALOG_TITLE_H + IsmsLayout.DIALOG_PAD + 5 * ROW_H + 4 + ROW_H;
    }

    /** Where the bar of what fills the files sits, under its label. */
    public static int barY(final int files) {
        return propertiesFilesY() + (Math.min(MOST_FILES, files) + 1) * ROW_H + 3 + ROW_H;
    }

    /** Where the line of a database Recovery Pending sits, under the bar and its legend. */
    public static int awayY(final int files) {
        return barY(files) + BAR_H + 3 + ROW_H + 3;
    }

    /** Database Properties at its worst, {@code w} wide. */
    public static GuiLayout properties(final int w, final int files) {
        final int h = propertiesH(files);
        final int x = contentX();
        final int cw = contentW(w);
        final int buttonsY = h - IsmsLayout.DIALOG_PAD - IsmsLayout.FIELD_H;
        final int bw = IsmsLayout.DIALOG_BUTTON_W;
        return new GuiLayout(w, h)
                .box(FACTS, x, IsmsLayout.DIALOG_TITLE_H + IsmsLayout.DIALOG_PAD, cw, 5 * ROW_H)
                .box(FILES, x, propertiesFilesY(), cw, (Math.min(MOST_FILES, files) + 1) * ROW_H)
                .box(BAR, x, barY(files), cw, BAR_H)
                .box(AWAY, x, awayY(files), cw, ROW_H * 2)
                .box(OK, w - IsmsLayout.DIALOG_PAD * 2 - bw * 2, buttonsY, bw, IsmsLayout.FIELD_H)
                .box(CANCEL, w - IsmsLayout.DIALOG_PAD - bw, buttonsY, bw, IsmsLayout.FIELD_H);
    }
}
