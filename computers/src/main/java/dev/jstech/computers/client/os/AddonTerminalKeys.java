/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.api.client.ITerminal;
import dev.jstech.computers.api.client.TerminalProgram;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.program.cli.CliLine;
import dev.jstech.core.gui.TextScreen;
import java.nio.file.Path;
import java.util.List;

/** Another mod's terminal program (computers/docs/design/api.md), run as this mod's own that draw their screens. */
public final class AddonTerminalKeys implements TtyEditor.IKeys {

    private final TerminalProgram program;
    private String argument = "";
    private String line = "";
    private boolean over;

    public AddonTerminalKeys(final TerminalProgram program) {
        this.program = program;
    }

    @Override
    public String status(final TtyEditor editor) {
        return "";
    }

    @Override
    public void openedBy(final String typed) {
        line = typed;
    }

    /** It opens on no file, so there is nothing to say about one. */
    @Override
    public void opened(final TtyEditor editor, final boolean existed) {
        argument = TerminalArguments.take(editor.machine(), editor.path());
        program.opened(new Glass(this, editor));
    }

    @Override
    public boolean key(final TtyEditor editor, final int key, final int modifiers) {
        return program.keyPressed(new Glass(this, editor), key, modifiers);
    }

    @Override
    public boolean typed(final TtyEditor editor, final char c) {
        return program.charTyped(new Glass(this, editor), c);
    }

    @Override
    public boolean clicked(final TtyEditor editor, final int row, final int column) {
        return program.clicked(new Glass(this, editor), column, row);
    }

    @Override
    public boolean wheeled(final TtyEditor editor, final double delta) {
        return program.scrolled(new Glass(this, editor), delta);
    }

    @Override
    public void filesDropped(final TtyEditor editor, final List<Path> files) {
        program.filesDropped(new Glass(this, editor), files);
    }

    @Override
    public TextScreen screen(final TtyEditor editor, final int columns, final int rows) {
        return program.draw(new Glass(this, editor), columns, rows);
    }

    @Override
    public void closed(final TtyEditor editor) {
        end();
    }

    /* Told once, whether it closed itself or was closed on. */
    private void end() {
        if (!over) {
            over = true;
            program.closed();
        }
    }

    /* The terminal as the program sees it, over the one that has the glass at that moment. */
    private record Glass(AddonTerminalKeys keys, TtyEditor editor) implements ITerminal {

        @Override
        public IHostAddress computer() {
            return editor.machine();
        }

        @Override
        public String argument() {
            return keys.argument;
        }

        @Override
        public String typedLine() {
            return keys.line;
        }

        @Override
        public int columns() {
            return editor.columns();
        }

        @Override
        public int rows() {
            return editor.rows();
        }

        @Override
        public void close() {
            close(List.of());
        }

        @Override
        public void close(final List<CliLine> leaving) {
            keys.end();
            editor.quit(leaving);
        }
    }
}
