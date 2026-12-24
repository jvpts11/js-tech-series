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
import dev.jstech.computers.program.cli.CliLine;
import dev.jstech.core.text.Text;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * What a terminal editor asks of the machine it is running on, carried there and back.
 *
 * <p>A machine has two terminals, the prompt that is the whole glass and the window on a desktop, and an
 * editor running in either asks for the same two things in the same way: a file written, and a file read.
 * Only what happens when the editor is done differs, since each terminal has its own prompt to bring back.
 */
public final class TtyEditorWire implements TtyEditor.IHost {

    private final Supplier<IHostAddress> machine;
    private final Consumer<List<CliLine>> done;

    /**
     * @param machine where the machine is, asked for each time because a screen learns it after it is built
     * @param done    what giving the terminal back means to the terminal this editor took, told the lines it leaves
     */
    public TtyEditorWire(final Supplier<IHostAddress> machine, final Consumer<List<CliLine>> done) {
        this.machine = machine;
        this.done = done;
    }

    @Override
    public boolean save(final String path, final String text, final TtyEditor.ISaved then) {
        if (!FileSaves.send(this.machine.get(), path, text)) {
            return false;
        }
        CodeFileReplies.expectSaved(new CodeFileReplies.IReader() {
            @Override
            public void onSaved(final boolean ok, final Text message) {
                then.saved(ok, message);
            }
        });
        FilesApps.diskChanged();
        return true;
    }

    @Override
    public void read(final String path, final TtyEditor.IFound then) {
        CodeFileReplies.expectContent(new CodeFileReplies.IReader() {
            @Override
            public void onContent(final String found, final String content, final boolean exists) {
                then.found(content, exists);
            }
        }, path);
        PacketDistributor.sendToServer(new RequestFileContentPayload(this.machine.get(), path));
    }

    @Override
    public void quit(final List<CliLine> leaving) {
        this.done.accept(leaving);
    }

    @Override
    public IHostAddress machine() {
        return this.machine.get();
    }
}
