/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.RequestFileContentPayload;
import dev.jstech.computers.program.iql.IqlScript;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.neoforged.neoforge.network.PacketDistributor;

/** The files a database program opens and writes on its computer: scripts, results and the snippets it offers. */
@TextHolder
final class DbFiles implements CodeFileReplies.IReader {

    private final IHostAddress host;
    private final FileDialog dialog;
    /** Who waits for the words of each file asked for, by its path. */
    private final Map<String, BiConsumer<String, Boolean>> waiting = new HashMap<>();
    private static final TextKey OPEN = TextKey.of("jsc.db.files.open", "Open a script");
    private static final TextKey SAVE = TextKey.of("jsc.db.files.save", "Save the script as");
    private static final TextKey RESULTS = TextKey.of("jsc.db.files.results", "Save the rows as");
    private static final TextKey SCRIPTS = TextKey.of("jsc.db.files.scripts", "IQL scripts");
    private static final TextKey TABLES = TextKey.of("jsc.db.files.tables", "Comma separated values");
    private static final String CSV = "csv";

    DbFiles(final IHostAddress host, final IDesktopApp window) {
        this.host = host;
        this.dialog = new FileDialog(host, window);
    }

    /** Reads a file; {@code then} hears its words and whether it is there at all. */
    void read(final String path, final BiConsumer<String, Boolean> then) {
        if (OffscreenDesktop.drawingFace()) {
            return;
        }
        this.waiting.put(path, then);
        CodeFileReplies.expectContent(this, path);
        PacketDistributor.sendToServer(new RequestFileContentPayload(this.host, path));
    }

    @Override
    public void onContent(final String path, final String content, final boolean exists) {
        final BiConsumer<String, Boolean> then = this.waiting.remove(path);
        if (then != null) {
            then.accept(content, exists);
        }
    }

    void write(final String path, final String content) {
        FileSaves.sendUnheard(this.host, path, content);
        FilesApps.diskChanged();
    }

    /** Has a script chosen and read; {@code then} hears its path and its words. */
    void pick(final BiConsumer<String, String> then) {
        this.dialog.openFile(OPEN.text(), CodeWorkspace.HOME, List.of(FileDialog.Filter.of(SCRIPTS,
                DbSheet.EXTENSION), FileDialog.Filter.ALL), path -> this.read(path, (words, there) -> {
                    if (there) {
                        then.accept(path, words);
                    }
                }));
    }

    /** Writes a sheet in its file, or in one chosen now when it has none or {@code as} asks for another. */
    void save(final DbSheet sheet, final boolean as) {
        if (!as && !sheet.path.isEmpty()) {
            this.write(sheet.path, sheet.code.text());
            sheet.dirty = false;
            return;
        }
        this.dialog.saveAs(SAVE.text(), CodeWorkspace.HOME, sheet.suggested(), List.of(FileDialog.Filter.of(SCRIPTS,
                DbSheet.EXTENSION)), path -> {
                    sheet.path = ending(path, DbSheet.EXTENSION);
                    this.write(sheet.path, sheet.code.text());
                    sheet.dirty = false;
                });
    }

    /** Has a folder chosen; {@code then} hears its path. */
    void pickFolder(final TextKey title, final Consumer<String> then) {
        this.dialog.openFolder(title.text(), CodeWorkspace.HOME, then);
    }

    /** Has a file of one kind chosen and read; {@code then} hears its path and its words. */
    void pick(final TextKey title, final TextKey kind, final String ending, final BiConsumer<String, String> then) {
        this.dialog.openFile(title.text(), CodeWorkspace.HOME, List.of(FileDialog.Filter.of(kind, ending),
                FileDialog.Filter.ALL), path -> this.read(path, (words, there) -> {
                    if (there) {
                        then.accept(path, words);
                    }
                }));
    }

    /** Writes words in a file chosen now; {@code then} hears its path. */
    void saveAs(final TextKey title, final TextKey kind, final String ending, final String suggested,
                final String words, final Consumer<String> then) {
        this.dialog.saveAs(title.text(), CodeWorkspace.HOME, suggested, List.of(FileDialog.Filter.of(kind, ending)),
                path -> {
                    this.write(ending(path, ending), words);
                    then.accept(ending(path, ending));
                });
    }

    /** Writes what a query read as a table any program opens. */
    void export(final DbSheet.Answer answer, final String name) {
        this.dialog.saveAs(RESULTS.text(), CodeWorkspace.HOME, name + "." + CSV, List.of(FileDialog.Filter.of(TABLES,
                CSV)), path -> this.write(ending(path, CSV), IqlScript.csv(answer.columns(), answer.rows())));
    }

    void close() {
        this.dialog.release();
        CodeFileReplies.forget(this);
    }

    private static String ending(final String path, final String ending) {
        return path.substring(path.lastIndexOf('/') + 1).indexOf('.') < 0 ? path + "." + ending : path;
    }
}
