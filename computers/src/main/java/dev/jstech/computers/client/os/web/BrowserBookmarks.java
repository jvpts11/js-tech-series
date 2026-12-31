/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os.web;

import dev.jstech.computers.client.os.ActiveDesktop;
import dev.jstech.computers.client.os.CodeFileReplies;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.RequestFileContentPayload;
import dev.jstech.computers.operation.payload.SaveFilePayload;
import java.util.ArrayList;
import java.util.List;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The bookmarks of one browser on one computer (computers/docs/design/internet.md), kept in a file of that computer in
 * the player's own folder, a line for each: read when the browser opens, written when one is added or removed, so
 * whoever sits at the computer next finds them.
 */
final class BrowserBookmarks implements CodeFileReplies.IReader {

    private final IHostAddress host;
    private final String path;
    private final List<Bookmark> kept = new ArrayList<>();

    /** The most a browser keeps. */
    private static final int MOST = 200;
    private static final char MARK = '\t';

    BrowserBookmarks(final IHostAddress host, final BrowserKind kind) {
        this.host = host;
        final String home = ActiveDesktop.homeOf(host);
        this.path = home + (home.contains("\\") ? "\\" : "/") + kind.program() + "_bookmarks.txt";
    }

    /** A page kept: what it is called and where it is. */
    record Bookmark(String title, String url) {
    }

    /** Asks the computer for the ones kept there. */
    void ask() {
        CodeFileReplies.expectContent(this, path);
        PacketDistributor.sendToServer(new RequestFileContentPayload(host, path));
    }

    /** The browser closed: what it asked for is no longer waited for. */
    void close() {
        CodeFileReplies.forget(this);
    }

    List<Bookmark> all() {
        return List.copyOf(kept);
    }

    boolean has(final String url) {
        return kept.stream().anyMatch(one -> one.url().equals(url));
    }

    /** Keeps the page at {@code url}, called {@code title}, or lets go of it when it is kept already. */
    void turn(final String title, final String url) {
        if (!kept.removeIf(one -> one.url().equals(url)) && kept.size() < MOST) {
            kept.add(new Bookmark(title.isBlank() ? url : title.replace(MARK, ' ').replace('\n', ' '), url));
        }
        final StringBuilder out = new StringBuilder();
        kept.forEach(one -> out.append(one.title()).append(MARK).append(one.url()).append('\n'));
        if (out.length() <= SaveFilePayload.MAX_CONTENT) {
            CodeFileReplies.expectSavedUnheard();
            PacketDistributor.sendToServer(new SaveFilePayload(host, path, out.toString()));
        }
    }

    @Override
    public void onContent(final String asked, final String content, final boolean exists) {
        kept.clear();
        for (final String line : exists ? content.split("\n") : new String[0]) {
            final int mark = line.indexOf(MARK);
            if (mark > 0 && mark < line.length() - 1 && kept.size() < MOST) {
                kept.add(new Bookmark(line.substring(0, mark), line.substring(mark + 1).strip()));
            }
        }
    }
}
