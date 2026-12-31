/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.FolderContentPayload;
import dev.jstech.computers.operation.payload.RequestFileContentPayload;
import dev.jstech.computers.operation.payload.RequestFolderContentPayload;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Reads the files of a solution off its computer, whatever folders they are in and whatever they are written in: a
 * site keeps its pages in one folder and its Sigma# in another. Each folder is asked for whole, one kind of file at a
 * time, and a file its answer left out, a long one or one of too many, is asked for on its own, so nothing a build
 * needs is missing without the build knowing.
 */
final class VirtualStudioSources {

    /* As much of a name's end as a request for a folder says its files end with. */
    private static final int MOST_SUFFIX = 16;

    /**
     * Everything of one kind in a folder, for files nothing names.
     *
     * @param dir    the folder, from the disk's root
     * @param suffix what the files' names end with
     */
    record Folder(String dir, String suffix) {
    }

    /**
     * What came of reading.
     *
     * @param texts   each file read, by its path
     * @param missing the files the computer does not have
     * @param tooLong the files longer than one answer carries
     */
    record Read(Map<String, String> texts, List<String> missing, List<String> tooLong) {
    }

    /* One reading: what is still to be asked for, one thing at a time, and what has come. */
    private static final class Round implements CodeFileReplies.IReader {

        private final IHostAddress host;
        private final Set<String> wanted;
        private final Set<Folder> whole;
        private final Deque<Folder> folders;
        private final Consumer<Read> done;
        private final Map<String, String> texts = new LinkedHashMap<>();
        private final List<String> missing = new ArrayList<>();
        private final List<String> tooLong = new ArrayList<>();
        private Deque<String> alone;

        private Round(final IHostAddress host, final Collection<String> files, final List<Folder> whole,
                      final Consumer<Read> done) {
            this.host = host;
            this.wanted = new LinkedHashSet<>(files);
            this.whole = new LinkedHashSet<>(whole);
            this.done = done;
            final Set<Folder> all = new LinkedHashSet<>();
            for (final String file : this.wanted) {
                all.add(new Folder(folderOf(file), suffixOf(file)));
            }
            all.addAll(this.whole);
            this.folders = new ArrayDeque<>(all);
        }

        private void next() {
            final Folder folder = this.folders.poll();
            if (folder != null) {
                CodeFileReplies.expectFolder(this, folder.dir());
                PacketDistributor.sendToServer(
                        new RequestFolderContentPayload(this.host, folder.dir(), folder.suffix()));
                return;
            }
            if (this.alone == null) {
                this.alone = new ArrayDeque<>();
                for (final String file : this.wanted) {
                    if (!this.texts.containsKey(file)) {
                        this.alone.add(file);
                    }
                }
            }
            final String file = this.alone.poll();
            if (file != null) {
                CodeFileReplies.expectContent(this, file);
                PacketDistributor.sendToServer(new RequestFileContentPayload(this.host, file));
                return;
            }
            this.done.accept(new Read(this.texts, this.missing, this.tooLong));
        }

        @Override
        public void onFolder(final FolderContentPayload folder) {
            for (final FolderContentPayload.WireFile file : folder.files()) {
                if (this.wanted.contains(file.path()) || this.whole.stream().anyMatch(asked ->
                        asked.dir().equals(folder.dir()) && file.path().endsWith(asked.suffix()))) {
                    this.texts.put(file.path(), file.text());
                }
            }
            this.next();
        }

        @Override
        public void onContent(final String path, final String content, final boolean exists) {
            if (exists) {
                this.texts.put(path, content);
            } else {
                this.missing.add(path);
            }
            this.next();
        }

        @Override
        public void onContentTooLarge(final String path) {
            this.tooLong.add(path);
            this.next();
        }
    }

    private VirtualStudioSources() {
    }

    /** Reads {@code files} and all in {@code whole} off the computer at {@code host}, then tells {@code done}. */
    static void read(final IHostAddress host, final Collection<String> files, final List<Folder> whole,
                     final Consumer<Read> done) {
        new Round(host, files, whole, done).next();
    }

    private static String folderOf(final String file) {
        final int slash = file.lastIndexOf('/');
        return slash < 0 ? "" : file.substring(0, slash);
    }

    /* The file's extension with its dot, or its name for one with none; as much of its end as a request holds. */
    private static String suffixOf(final String file) {
        final String name = file.substring(file.lastIndexOf('/') + 1);
        final int dot = name.lastIndexOf('.');
        final String suffix = dot < 0 ? name : name.substring(dot);
        return suffix.substring(Math.max(0, suffix.length() - MOST_SUFFIX));
    }
}
