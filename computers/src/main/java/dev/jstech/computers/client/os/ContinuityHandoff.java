/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.portable.ContinuityPayload;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.HashMap;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

/**
 * What the qPhone in the player's pocket hands a quinceOS computer by Continuity (computers/docs/design/wireless.md):
 * the note left open on it, offered in the Dock beside the Trash until it is taken up in TextPad, and a word in the
 * corner when its song moved to the computer's qTunes.
 */
@TextHolder
public final class ContinuityHandoff {

    static final TextKey CONTINUITY = TextKey.of("jsc.continuity.title", "Continuity");
    static final TextKey PICKED_UP = TextKey.of("jsc.continuity.picked_up", "TextPad picked up %s");
    static final TextKey QTUNES = TextKey.of("jsc.continuity.qtunes", "qTunes");
    static final TextKey MOVED = TextKey.of("jsc.continuity.moved", "%s, moved here from %s");
    /** The editor's window, which TextPad is on Quince's systems. */
    private static final String EDITOR = "jsc:editor";
    private static final String TEXT = ".txt";

    /* The note each computer is offered, by the computer. */
    private static final Map<IHostAddress, ContinuityPayload> OFFERED = new HashMap<>();
    /* The song move each computer has yet to say, said once its desktop is drawn. */
    private static final Map<IHostAddress, String> MOVES = new HashMap<>();

    private ContinuityHandoff() {
    }

    /** What the phone hands the computer came: its note offered, its song's move said. */
    public static void accept(final ContinuityPayload payload) {
        if (payload.noteTitle().isEmpty()) {
            OFFERED.remove(payload.host());
        } else {
            OFFERED.put(payload.host(), payload);
        }
        if (!payload.song().isEmpty()) {
            MOVES.put(payload.host(), GameText.resolve(MOVED.with(payload.song(), payload.phone())));
        }
    }

    /** Says a song's move in the corner of {@code desktop}, once, when one is waiting to be said there. */
    static void sayMove(final DesktopState desktop) {
        final String said = MOVES.remove(desktop.host());
        if (said != null) {
            desktop.notices().showBalloon(GameText.resolve(QTUNES), said);
        }
    }

    /** The note offered to the computer at {@code host}, or null for none; the Dock reads it, and so do tests. */
    @Nullable
    public static ContinuityPayload offered(final IHostAddress host) {
        return OFFERED.get(host);
    }

    /**
     * Takes the note offered up in TextPad on {@code desktop}: a new page of it, in the editor open or a new one. An
     * editor with no room for another page comes forward saying so, and the note stays offered until it has some.
     */
    static void pickUp(final DesktopState desktop) {
        final ContinuityPayload note = OFFERED.get(desktop.host());
        if (note == null) {
            return;
        }
        final String name = note.noteTitle() + TEXT;
        // The phone shows a note under its title, which is its first line: the page has it whole, as the phone does.
        final String text = note.noteText().isEmpty() ? note.noteTitle() : note.noteTitle() + "\n" + note.noteText();
        final DesktopWindow open = desktop.windowFor(EDITOR);
        if (open != null && open.app() instanceof EditorApp editor) {
            desktop.wm().focus(open);
            if (!editor.pickUp(name, text, note.phone())) {
                return;
            }
        } else {
            desktop.opener().openOnce(EDITOR, () -> {
                final EditorApp editor = new EditorApp(desktop.host(), desktop.desktopId());
                editor.pickUp(name, text, note.phone());
                return editor;
            });
        }
        OFFERED.remove(desktop.host());
        desktop.notices().showBalloon(GameText.resolve(CONTINUITY), GameText.resolve(PICKED_UP.with(name)));
    }

    /** Lets everything go, as the player leaves the world. */
    public static void clear() {
        OFFERED.clear();
        MOVES.clear();
    }
}
