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
import dev.jstech.computers.os.disk.DiskCommand;
import dev.jstech.computers.os.disk.DiskReport;
import java.util.function.Consumer;
import net.minecraft.Util;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * What a disk tool's window knows of the machine's disks (computers/docs/design/storage-devices.md): the report it last
 * read, asked for as a screen asks for a file and asked again every few seconds, and why the last change it asked for
 * was refused. Disk Management, the KDE Partition Manager and GNOME Disks each keep one.
 */
final class DiskToolClient implements CodeFileReplies.IReader {

    private final IHostAddress host;
    private DiskReport report = DiskReport.NONE;
    @Nullable
    private DiskReport.Refusal refusal;
    private long askedAt;
    private boolean answered;
    /* The change somebody waits to hear of, and who; null while nobody does. */
    private String changing = "";
    @Nullable
    private Consumer<DiskReport.Refusal> changed;
    /* Who waits for the disks as they are now, or null. */
    @Nullable
    private Consumer<DiskReport> reading;

    /* How often the window asks again, in milliseconds. */
    private static final long ASK_EVERY_MS = 2_000L;

    DiskToolClient(final IHostAddress host) {
        this.host = host;
        this.ask(DiskCommand.look());
    }

    @Override
    public void onContent(final String path, final String content, final boolean exists) {
        if (!DiskCommand.names(path)) {
            return;
        }
        this.report = DiskReport.read(content);
        this.answered = true;
        // A change refused says so until the next change; the reading it is asked for again keeps no refusal.
        if (!path.equals(DiskCommand.look()) || this.report.refusal() != null) {
            this.refusal = this.report.refusal();
        }
        final Consumer<DiskReport.Refusal> told = this.changed;
        if (told != null && path.equals(this.changing)) {
            this.changed = null;
            told.accept(this.report.refusal());
        }
        final Consumer<DiskReport> reader = this.reading;
        if (reader != null && path.equals(DiskCommand.look())) {
            this.reading = null;
            reader.accept(this.report);
        }
    }

    /** The disks as the machine last said. */
    DiskReport report() {
        return this.report;
    }

    /** Whether the machine has answered at all yet. */
    boolean answered() {
        return this.answered;
    }

    /** Why the last change asked for was refused, or null. */
    @Nullable
    DiskReport.Refusal refusal() {
        return this.refusal;
    }

    /** Forgets the last refusal, as a dialog closed over it does. */
    void clearRefusal() {
        this.refusal = null;
    }

    /** Asks again when it has been a while, as the window is drawn. */
    void keepUp() {
        if (Util.getMillis() - this.askedAt >= ASK_EVERY_MS) {
            this.ask(DiskCommand.look());
        }
    }

    /** Asks the machine for its disks again now, as a menu that shows them opens. */
    void refresh() {
        this.ask(DiskCommand.look());
    }

    /** Asks the machine for a change, its disks coming back after it. */
    void change(final String path) {
        this.refusal = null;
        this.ask(path);
    }

    /**
     * The same, {@code whenAnswered} told how it went once the machine has said: why it was refused, or null when it
     * was done. One change is waited for at a time.
     */
    void change(final String path, final Consumer<DiskReport.Refusal> whenAnswered) {
        this.changing = path;
        this.changed = whenAnswered;
        this.change(path);
    }

    /** Asks for the disks as they are now and hands them to {@code then}, before a change that destroys something. */
    void readNow(final Consumer<DiskReport> then) {
        this.refusal = null;
        this.reading = then;
        this.ask(DiskCommand.look());
    }

    /** Refuses a change here, before it is asked of the machine, for {@code why}. */
    void refuse(final DiskReport.Refusal why) {
        this.refusal = why;
    }

    /** Stops listening, as the window closes. */
    void close() {
        CodeFileReplies.forget(this);
    }

    private void ask(final String path) {
        this.askedAt = Util.getMillis();
        // A file is read by who is at the screen, not by who sees the window on a monitor in the world.
        if (OffscreenDesktop.drawingFace()) {
            return;
        }
        CodeFileReplies.expectContent(this, path);
        PacketDistributor.sendToServer(new RequestFileContentPayload(this.host, path));
    }
}
