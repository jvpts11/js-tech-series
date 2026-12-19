/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.gui.layout.IsmsDatabaseLayout;
import dev.jstech.computers.gui.layout.IsmsLayout;
import dev.jstech.computers.operation.payload.IsmsSchemaPayload;
import dev.jstech.core.client.gui.component.Button;
import dev.jstech.core.client.gui.component.Checkbox;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Dropdown;
import dev.jstech.core.client.gui.component.Popup;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.client.gui.component.UiComponent;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.Nullable;

/**
 * The studio's dialogs for a database (computers/docs/design/databases.md), as Midsoft's studio has them: New
 * Database, which writes the CREATE DATABASE it shows and runs it, and Database Properties, which shows a database's
 * state, its size, its files and what fills them.
 */
final class IsmsDatabaseDialogs {

    private final IsmsApp app;

    /* The size a new database's data file and its log start at, as its engine makes them. */
    private static final String DATA_SIZE = "64 MB";
    private static final String LOG_SIZE = "8 MB";
    private static final String GROWTH = "64 MB";
    private static final int MOST_NAME = 64;
    private static final long BYTES_PER_MB = 1024L * 1024L;

    IsmsDatabaseDialogs(final IsmsApp app) {
        this.app = app;
    }

    /** New Database: its name, the servers to keep it on, its log, the files it makes and its statement. */
    void newDatabase() {
        final IsmsSchemaPayload s = app.schema();
        if (s == null) {
            return;
        }
        final List<IsmsSchemaPayload.FileHome> servers = new ArrayList<>();
        int frame = 0;
        for (final IsmsSchemaPayload.FileHome home : s.homes()) {
            if (!home.mainframe()) {
                servers.add(home);
            }
        }
        final List<IsmsSchemaPayload.FileHome> logHomes = new ArrayList<>(s.homes());
        for (int i = 0; i < logHomes.size(); i++) {
            if (logHomes.get(i).mainframe()) {
                frame = i;
            }
        }
        final Set<Integer> chosen = new LinkedHashSet<>();
        final boolean[] dedicate = {true};
        final int[] log = {frame};
        final int w = Math.max(IsmsLayout.MIN_W, app.contentWidth() - IsmsDatabaseLayout.MARGIN * 2);
        final int files = Math.min(IsmsDatabaseLayout.MOST_FILES, Math.max(2, servers.size() + 1));
        final Popup popup = app.dialogs().dialog(IsmsTexts.NEW_DATABASE.text(), w,
                IsmsDatabaseLayout.newDatabaseH(servers.size(), files));
        final TextField name = popup.add(new TextField(MOST_NAME));
        popup.add(new Painted((g, x, y, cw, ch) -> pages(g, x, y, IsmsTexts.PAGE_GENERAL, IsmsTexts.PAGE_GENERAL,
                IsmsTexts.PAGE_OPTIONS, IsmsTexts.PAGE_FILES), true));
        final UiComponent nameLabel = popup.add(painted((g, x, y, cw, ch) -> label(g, IsmsTexts.DATABASE_NAME, x,
                y + 2)));
        final List<Checkbox> boxes = new ArrayList<>();
        for (int i = 0; i < Math.min(IsmsDatabaseLayout.MOST_SERVERS, servers.size()); i++) {
            final int at = i;
            boxes.add(popup.add(new Checkbox(() -> servers.get(at).host(), () -> chosen.contains(at), () -> {
                if (!chosen.remove(at)) {
                    chosen.add(at);
                }
            })));
        }
        final Checkbox dedicating = popup.add(new Checkbox(() -> GameText.resolve(IsmsTexts.DEDICATE),
                () -> dedicate[0], () -> dedicate[0] = !dedicate[0]));
        final List<Supplier<String>> logOptions = new ArrayList<>();
        logHomes.forEach(home -> logOptions.add(home::host));
        final Dropdown logPick = popup.add(new Dropdown(logOptions, () -> log[0], index -> log[0] = index,
                option -> option));
        final Supplier<String> statement = () -> statementOf(name.edit(), servers, chosen, dedicate[0],
                logHomes.isEmpty() ? null : logHomes.get(log[0]));
        final UiComponent body = popup.add(painted((g, x, y, cw, ch) -> {
            label(g, IsmsTexts.KEEP_DATA_ON, x, y);
            for (int i = 0; i < boxes.size(); i++) {
                final String usage = usageOf(s, servers.get(i).host());
                text(g, usage, x + IsmsDatabaseLayout.USAGE_X, y + IsmsDatabaseLayout.ROW_H * (i + 1),
                        colours().dim());
            }
        }));
        final UiComponent logLabel = popup.add(painted((g, x, y, cw, ch) -> label(g, IsmsTexts.KEEP_LOG_ON, x,
                y + 2)));
        final UiComponent table = popup.add(painted((g, x, y, cw, ch) -> fileTable(g, x, y, cw,
                newFiles(name.edit(), servers, chosen, dedicate[0], logHomes.isEmpty() ? null
                        : logHomes.get(log[0])))));
        final UiComponent note = popup.add(painted((g, x, y, cw, ch) -> wrapped(g, IsmsTexts.NEW_DATABASE_NOTE, x, y,
                cw, IsmsDatabaseLayout.NOTE_LINES)));
        final UiComponent script = popup.add(painted((g, x, y, cw, ch) -> scriptBox(g, x, y, cw, ch,
                statement.get())));
        final Button scriptButton = popup.add(new Button(GameText.resolve(IsmsTexts.SCRIPT), () -> {
            app.dialogs().close();
            app.openNew("", statement.get());
        }));
        final Button cancel = popup.add(new Button(GameText.resolve(IsmsTexts.CANCEL), app.dialogs()::close));
        final Button ok = popup.add(new Button(GameText.resolve(IsmsTexts.OK), () -> {
            if (name.edit().isBlank()) {
                return;
            }
            app.dialogs().close();
            app.runNew("", statement.get());
        }).setPrimary(true));
        popup.setLayouter(p -> {
            final int x = p.x() + IsmsDatabaseLayout.contentX();
            final int cw = IsmsDatabaseLayout.contentW(p.width());
            final int count = servers.size();
            name.setBounds(x + IsmsDatabaseLayout.LABEL_W, p.y() + IsmsDatabaseLayout.nameY(),
                    cw - IsmsDatabaseLayout.LABEL_W, IsmsLayout.FIELD_H);
            nameLabel.setBounds(x, p.y() + IsmsDatabaseLayout.nameY(), IsmsDatabaseLayout.LABEL_W,
                    IsmsLayout.FIELD_H);
            body.setBounds(x, p.y() + IsmsDatabaseLayout.serversY() - IsmsDatabaseLayout.ROW_H, cw,
                    IsmsDatabaseLayout.ROW_H * (boxes.size() + 1));
            for (int i = 0; i < boxes.size(); i++) {
                boxes.get(i).setBounds(x + 4, p.y() + IsmsDatabaseLayout.serversY() + i * IsmsDatabaseLayout.ROW_H,
                        IsmsDatabaseLayout.USAGE_X - 6, IsmsDatabaseLayout.ROW_H - 1);
            }
            dedicating.setBounds(x + 4, p.y() + IsmsDatabaseLayout.dedicateY(count), cw - 4,
                    IsmsDatabaseLayout.ROW_H - 1);
            logLabel.setBounds(x, p.y() + IsmsDatabaseLayout.logY(count), IsmsDatabaseLayout.LABEL_W,
                    IsmsLayout.FIELD_H);
            logPick.setBounds(x + IsmsDatabaseLayout.LABEL_W, p.y() + IsmsDatabaseLayout.logY(count),
                    Math.min(140, cw - IsmsDatabaseLayout.LABEL_W), IsmsLayout.FIELD_H);
            table.setBounds(x, p.y() + IsmsDatabaseLayout.filesY(count) - IsmsDatabaseLayout.ROW_H, cw,
                    (files + 2) * IsmsDatabaseLayout.ROW_H);
            note.setBounds(x, p.y() + IsmsDatabaseLayout.noteY(count, files), cw,
                    IsmsDatabaseLayout.NOTE_LINES * IsmsDatabaseLayout.ROW_H);
            script.setBounds(x, p.y() + IsmsDatabaseLayout.scriptY(count, files), cw,
                    IsmsDatabaseLayout.SCRIPT_LINES * IsmsDatabaseLayout.ROW_H + 2);
            placePages(p);
            final int buttonsY = p.bottom() - IsmsLayout.DIALOG_PAD - IsmsLayout.FIELD_H;
            final int bw = IsmsLayout.DIALOG_BUTTON_W;
            final int right = p.x() + p.width();
            scriptButton.setBounds(right - IsmsLayout.DIALOG_PAD * 3 - bw * 3, buttonsY, bw, IsmsLayout.FIELD_H);
            ok.setBounds(right - IsmsLayout.DIALOG_PAD * 2 - bw * 2, buttonsY, bw, IsmsLayout.FIELD_H);
            cancel.setBounds(right - IsmsLayout.DIALOG_PAD - bw, buttonsY, bw, IsmsLayout.FIELD_H);
        });
        app.dialogs().show(popup, ok);
        popup.focus(name);
    }

    /** Database Properties of {@code database}: its state, size, rows, memory, files and what fills them. */
    void properties(final IsmsSchemaPayload.Db database) {
        final IsmsSchemaPayload s = app.schema();
        if (s == null) {
            return;
        }
        final List<FileRow> files = existingFiles(s, database);
        final int w = Math.max(IsmsLayout.MIN_W, app.contentWidth() - IsmsDatabaseLayout.MARGIN * 2);
        final Popup popup = app.dialogs().dialog(IsmsTexts.DATABASE_PROPERTIES.with(database.name()), w,
                IsmsDatabaseLayout.propertiesH(files.size()));
        final long rows = database.tables().stream().filter(t -> !t.items()).mapToLong(t -> t.rows()).sum();
        final long kinds = database.tables().stream().filter(IsmsSchemaPayload.DbTable::items)
                .mapToLong(t -> t.rows()).sum();
        final UiComponent facts = popup.add(painted((g, x, y, cw, ch) -> {
            fact(g, x, y, IsmsTexts.STATUS, GameText.resolve(database.pending() ? IsmsTexts.RECOVERY_PENDING
                    : IsmsTexts.NORMAL), database.pending() ? colours().bad() : colours().good());
            fact(g, x, y + IsmsDatabaseLayout.ROW_H, IsmsTexts.SIZE, megabytes(database.sizeMb()), colours().text());
            fact(g, x, y + IsmsDatabaseLayout.ROW_H * 2, IsmsTexts.TABLES_COUNT,
                    Integer.toString(database.tables().size()), colours().text());
            fact(g, x, y + IsmsDatabaseLayout.ROW_H * 3, IsmsTexts.ROWS_FACT, GameText.resolve(
                    IsmsTexts.ROWS_FACT_VALUE.with(String.format(Locale.ROOT, "%,d", kinds),
                            String.format(Locale.ROOT, "%,d", rows))), colours().text());
            fact(g, x, y + IsmsDatabaseLayout.ROW_H * 4, IsmsTexts.KEPT_IN_MEMORY, GameText.resolve(
                    IsmsTexts.KEPT_IN_MEMORY_VALUE.with(String.format(Locale.ROOT, "%,d", rows + kinds))),
                    colours().text());
        }));
        final UiComponent table = popup.add(painted((g, x, y, cw, ch) -> fileTable(g, x, y, cw, files)));
        final UiComponent bar = popup.add(painted((g, x, y, cw, ch) -> fillBar(g, x, y, cw, database)));
        final UiComponent away = popup.add(painted((g, x, y, cw, ch) -> {
            if (database.pending()) {
                text(g, GameText.resolve(IsmsTexts.AWAY_LINE.with(database.away())), x, y, colours().bad());
                text(g, GameText.resolve(IsmsTexts.AWAY_NOTE.with(database.away())), x, y + IsmsDatabaseLayout.ROW_H,
                        colours().dim());
            }
        }));
        popup.add(new Painted((g, x, y, cw, ch) -> pages(g, x, y, IsmsTexts.PAGE_FILES, IsmsTexts.PAGE_GENERAL,
                IsmsTexts.PAGE_FILES, IsmsTexts.PAGE_OPTIONS, IsmsTexts.PAGE_MEMORY), true));
        final Button cancel = popup.add(new Button(GameText.resolve(IsmsTexts.CANCEL), app.dialogs()::close));
        final Button ok = popup.add(new Button(GameText.resolve(IsmsTexts.OK), app.dialogs()::close)
                .setPrimary(true));
        popup.setLayouter(p -> {
            final int x = p.x() + IsmsDatabaseLayout.contentX();
            final int cw = IsmsDatabaseLayout.contentW(p.width());
            facts.setBounds(x, p.y() + IsmsLayout.DIALOG_TITLE_H + IsmsLayout.DIALOG_PAD, cw,
                    5 * IsmsDatabaseLayout.ROW_H);
            table.setBounds(x, p.y() + IsmsDatabaseLayout.propertiesFilesY(), cw,
                    (Math.min(IsmsDatabaseLayout.MOST_FILES, files.size()) + 1) * IsmsDatabaseLayout.ROW_H);
            bar.setBounds(x, p.y() + IsmsDatabaseLayout.barY(files.size()) - IsmsDatabaseLayout.ROW_H, cw,
                    IsmsDatabaseLayout.ROW_H + IsmsDatabaseLayout.BAR_H + 3 + IsmsDatabaseLayout.ROW_H);
            away.setBounds(x, p.y() + IsmsDatabaseLayout.awayY(files.size()), cw, IsmsDatabaseLayout.ROW_H * 2);
            placePages(p);
            final int buttonsY = p.bottom() - IsmsLayout.DIALOG_PAD - IsmsLayout.FIELD_H;
            final int bw = IsmsLayout.DIALOG_BUTTON_W;
            final int right = p.x() + p.width();
            ok.setBounds(right - IsmsLayout.DIALOG_PAD * 2 - bw * 2, buttonsY, bw, IsmsLayout.FIELD_H);
            cancel.setBounds(right - IsmsLayout.DIALOG_PAD - bw, buttonsY, bw, IsmsLayout.FIELD_H);
        });
        app.dialogs().show(popup, ok);
    }

    /**
     * The CREATE DATABASE the dialog's choices say: ON the chosen servers when they are given to it alone, LOG ON
     * where its log goes.
     */
    static String statementOf(final String name, final List<IsmsSchemaPayload.FileHome> servers,
                              final Set<Integer> chosen, final boolean dedicate,
                              @Nullable final IsmsSchemaPayload.FileHome log) {
        final StringBuilder out = new StringBuilder("CREATE DATABASE ").append(name.isBlank() ? "?" : name.strip());
        if (dedicate && !chosen.isEmpty()) {
            final List<String> on = new ArrayList<>();
            for (final int at : chosen) {
                on.add(shortName(servers.get(at).host()));
            }
            out.append("\n  ON ").append(String.join(", ", on));
        }
        if (log != null) {
            out.append("\n  LOG ON ").append(shortName(log.host()));
        }
        return out.append(';').toString();
    }

    /* The files New Database will make: a data file on each server it is kept on, then its log. */
    private static List<FileRow> newFiles(final String name, final List<IsmsSchemaPayload.FileHome> servers,
                                          final Set<Integer> chosen, final boolean dedicate,
                                          @Nullable final IsmsSchemaPayload.FileHome log) {
        final String db = name.isBlank() ? "?" : name.strip().toLowerCase(Locale.ROOT);
        final List<IsmsSchemaPayload.FileHome> on = new ArrayList<>();
        if (dedicate && !chosen.isEmpty()) {
            chosen.forEach(at -> on.add(servers.get(at)));
        } else {
            on.addAll(servers);
        }
        final List<FileRow> out = new ArrayList<>();
        for (int i = 0; i < on.size() && out.size() < IsmsDatabaseLayout.MOST_FILES - 1; i++) {
            final String logical = i == 0 ? db : db + "_" + (i + 1);
            out.add(new FileRow(logical, GameText.resolve(IsmsTexts.ROWS_DATA), shortName(on.get(i).host()),
                    DATA_SIZE, path(on.get(i).folder(), i == 0 ? db + ".mdf" : logical + ".ndf")));
        }
        if (log != null) {
            out.add(new FileRow(db + "_log", GameText.resolve(IsmsTexts.LOG_FILE), shortName(log.host()), LOG_SIZE,
                    path(log.folder(), db + "_log.ldf")));
        }
        return out;
    }

    /* The files a database keeps now, as Database Properties lists them. */
    private static List<FileRow> existingFiles(final IsmsSchemaPayload s, final IsmsSchemaPayload.Db database) {
        final List<IsmsSchemaPayload.FileHome> on = new ArrayList<>();
        IsmsSchemaPayload.FileHome log = null;
        for (final IsmsSchemaPayload.FileHome home : s.homes()) {
            if (home.mainframe()) {
                log = home;
            } else if (database.shared() || database.servers().contains(home.host())) {
                on.add(home);
            }
        }
        final Set<Integer> all = new LinkedHashSet<>();
        for (int i = 0; i < on.size(); i++) {
            all.add(i);
        }
        final List<FileRow> files = newFiles(database.name(), on, all, true, log);
        final List<FileRow> sized = new ArrayList<>();
        final long perData = on.isEmpty() ? database.sizeMb() : Math.max(1L, database.sizeMb() / on.size());
        for (final FileRow file : files) {
            sized.add(file.type().equals(GameText.resolve(IsmsTexts.LOG_FILE)) ? file
                    : file.withSize(megabytes(perData)));
        }
        return sized;
    }

    private static String path(final String folder, final String file) {
        return folder + (folder.contains("\\") ? "\\" : "/") + file;
    }

    /* A computer's name before its domain: srv-3 of srv-3.ores.com. */
    private static String shortName(final String host) {
        final int dot = host.indexOf('.');
        return dot < 0 ? host : host.substring(0, dot);
    }

    /* What a server holds now: the database given it alone, else master and the databases sharing its disks. */
    private static String usageOf(final IsmsSchemaPayload s, final String host) {
        final List<String> out = new ArrayList<>();
        for (final IsmsSchemaPayload.Db database : s.databases()) {
            if (database.servers().contains(host)) {
                return database.name();
            }
            if (database.shared() && !"master".equalsIgnoreCase(database.name())) {
                out.add(database.name());
            }
        }
        out.addFirst("master");
        return String.join(", ", out);
    }

    private static String megabytes(final long mb) {
        return mb >= 1024L ? String.format(Locale.ROOT, "%.1f GB", mb / 1024.0) : mb + " MB";
    }

    private void fileTable(final GuiGraphics g, final int x, final int y, final int w, final List<FileRow> files) {
        final IsmsLook.Colours c = colours();
        label(g, IsmsTexts.DATABASE_FILES, x, y);
        final int top = y + IsmsDatabaseLayout.ROW_H;
        final int rows = Math.min(IsmsDatabaseLayout.MOST_FILES, files.size());
        g.fill(x, top, x + w, top + (rows + 1) * IsmsDatabaseLayout.ROW_H, c.panel());
        Draw.outline(g, x, top, w, (rows + 1) * IsmsDatabaseLayout.ROW_H, c.edge());
        g.fill(x + 1, top + 1, x + w - 1, top + IsmsDatabaseLayout.ROW_H, c.head());
        final List<TextKey> heads = List.of(IsmsTexts.COL_LOGICAL, IsmsTexts.COL_FILE_TYPE, IsmsTexts.COL_SERVER,
                IsmsTexts.COL_SIZE, IsmsTexts.COL_GROWTH, IsmsTexts.COL_PATH);
        for (int col = 0; col < heads.size(); col++) {
            cell(g, GameText.resolve(heads.get(col)), x, top + 1, w, col, c.headText());
        }
        for (int r = 0; r < rows; r++) {
            final FileRow file = files.get(r);
            final int ry = top + (r + 1) * IsmsDatabaseLayout.ROW_H + 1;
            final List<String> cells = List.of(file.logical(), file.type(), file.server(), file.size(),
                    GameText.resolve(IsmsTexts.BY_GROWTH.with(GROWTH)), file.path());
            for (int col = 0; col < cells.size(); col++) {
                cell(g, cells.get(col), x, ry, w, col, c.text());
            }
        }
    }

    private void cell(final GuiGraphics g, final String value, final int x, final int y, final int w, final int col,
                      final int colour) {
        final int[] columns = IsmsDatabaseLayout.FILE_COLUMNS;
        final int left = x + 2 + columns[col];
        final int right = col + 1 < columns.length ? x + columns[col + 1] : x + w - 2;
        text(g, Texts.clip(app.font(), value, Math.max(0, right - left - 2)), left, y, colour);
    }

    /* What fills a database's files: its items, its kept files and its rows, as a bar and its legend. */
    private void fillBar(final GuiGraphics g, final int x, final int y, final int w,
                         final IsmsSchemaPayload.Db database) {
        final IsmsLook.Colours c = colours();
        label(g, IsmsTexts.WHAT_FILLS, x, y);
        final int top = y + IsmsDatabaseLayout.ROW_H;
        final long kinds = database.tables().stream().filter(IsmsSchemaPayload.DbTable::items)
                .mapToLong(t -> t.rows()).sum();
        final long rows = database.tables().stream().filter(t -> !t.items()).mapToLong(t -> t.rows()).sum();
        final long total = Math.max(1L, kinds + rows);
        final int itemsW = (int) (w * kinds / total);
        g.fill(x, top, x + w, top + IsmsDatabaseLayout.BAR_H, c.panel());
        g.fill(x, top, x + itemsW, top + IsmsDatabaseLayout.BAR_H, c.accent());
        g.fill(x + itemsW, top, x + w, top + IsmsDatabaseLayout.BAR_H, c.select());
        Draw.outline(g, x, top, w, IsmsDatabaseLayout.BAR_H, c.edge());
        final int legendY = top + IsmsDatabaseLayout.BAR_H + 3;
        g.fill(x, legendY + 2, x + 5, legendY + 7, c.accent());
        text(g, GameText.resolve(IsmsTexts.FILL_ITEMS.with(String.format(Locale.ROOT, "%,d", kinds))), x + 8,
                legendY, c.text());
        g.fill(x + w / 2, legendY + 2, x + w / 2 + 5, legendY + 7, c.select());
        text(g, GameText.resolve(IsmsTexts.FILL_ROWS.with(String.format(Locale.ROOT, "%,d", rows))), x + w / 2 + 8,
                legendY, c.text());
    }

    /* The statement the dialog makes, its words coloured as the editor colours them. */
    private void scriptBox(final GuiGraphics g, final int x, final int y, final int w, final int h,
                           final String statement) {
        final IsmsLook.Colours c = colours();
        g.fill(x, y, x + w, y + h, c.panel());
        Draw.outline(g, x, y, w, h, c.edge());
        final String[] lines = statement.split("\n");
        for (int i = 0; i < Math.min(IsmsDatabaseLayout.SCRIPT_LINES, lines.length); i++) {
            int tx = x + 4;
            final int ty = y + 2 + i * IsmsDatabaseLayout.ROW_H;
            for (final String word : lines[i].split("(?<= )")) {
                final String bare = word.strip().replace(";", "").replace(",", "");
                final boolean keyword = List.of("CREATE", "DATABASE", "ON", "LOG").contains(bare);
                tx += text(g, word, tx, ty, keyword ? c.accent() : c.text());
            }
        }
    }

    private void pages(final GuiGraphics g, final int x, final int y, final TextKey chosen, final TextKey... pages) {
        final IsmsLook.Colours c = colours();
        text(g, GameText.resolve(IsmsTexts.SELECT_PAGE), x + 2, y + 2, c.dim());
        for (int i = 0; i < pages.length; i++) {
            final int py = y + 2 + (i + 1) * IsmsDatabaseLayout.ROW_H;
            if (pages[i] == chosen) {
                g.fill(x + 1, py - 1, x + IsmsDatabaseLayout.PAGES_W - 2, py + IsmsDatabaseLayout.ROW_H - 1,
                        c.select());
            }
            g.fill(x + 3, py + 2, x + 6, py + 5, c.accent());
            text(g, GameText.resolve(pages[i]), x + 9, py, c.text());
        }
    }

    /* The column of pages: the last painted part added before the buttons, set along the dialog's left. */
    private static void placePages(final Popup p) {
        for (final UiComponent child : p.children()) {
            if (child instanceof Painted painted && painted.isPages()) {
                painted.setBounds(p.x() + 1, p.y() + IsmsLayout.DIALOG_TITLE_H, IsmsDatabaseLayout.PAGES_W,
                        p.height() - IsmsLayout.DIALOG_TITLE_H - 1);
            }
        }
    }

    private void fact(final GuiGraphics g, final int x, final int y, final TextKey name, final String value,
                      final int colour) {
        text(g, GameText.resolve(name), x, y, colours().dim());
        text(g, value, x + IsmsDatabaseLayout.FACT_W, y, colour);
    }

    private void label(final GuiGraphics g, final TextKey label, final int x, final int y) {
        text(g, GameText.resolve(label), x, y, colours().text());
    }

    private void wrapped(final GuiGraphics g, final TextKey message, final int x, final int y, final int w,
                         final int most) {
        final List<String> lines = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (final String word : GameText.resolve(message).split(" ")) {
            final String candidate = line.isEmpty() ? word : line + " " + word;
            if (app.font().width(candidate) > w && !line.isEmpty()) {
                lines.add(line.toString());
                line = new StringBuilder(word);
            } else {
                line = new StringBuilder(candidate);
            }
        }
        lines.add(line.toString());
        for (int i = 0; i < Math.min(most, lines.size()); i++) {
            text(g, lines.get(i), x, y + i * IsmsDatabaseLayout.ROW_H, colours().dim());
        }
    }

    /* Draws {@code value} at {@code x, y}; how wide it was. */
    private int text(final GuiGraphics g, final String value, final int x, final int y, final int colour) {
        final Font font = app.font();
        Draw.text(g, font, value, x, y, colour, colours().panel());
        return font.width(value);
    }

    private IsmsLook.Colours colours() {
        return app.look().colours();
    }

    private Painted painted(final Painter painter) {
        return new Painted(painter, false);
    }

    /* Something a dialog draws itself, in the bounds it is given. */
    @FunctionalInterface
    private interface Painter {
        void paint(GuiGraphics g, int x, int y, int w, int h);
    }

    private static final class Painted extends UiComponent {

        private final Painter painter;
        private final boolean pages;

        Painted(final Painter painter, final boolean pages) {
            this.painter = painter;
            this.pages = pages;
        }

        boolean isPages() {
            return pages;
        }

        @Override
        public void render(final GuiGraphics g, final UiContext ctx) {
            painter.paint(g, x(), y(), width(), height());
        }
    }

    /* A file of a database, as the files table lists it. */
    private record FileRow(String logical, String type, String server, String size, String path) {

        FileRow withSize(final String other) {
            return new FileRow(logical, type, server, other, path);
        }
    }
}
