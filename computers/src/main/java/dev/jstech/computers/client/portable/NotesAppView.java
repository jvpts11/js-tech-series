/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.portable.IAppKit.Tone;
import dev.jstech.computers.client.portable.MobileCanvas.Align;
import dev.jstech.computers.operation.payload.portable.PortableActionPayload;
import dev.jstech.computers.operation.payload.portable.PortableActionPayload.Action;
import dev.jstech.computers.operation.payload.portable.PortableGalleryPayload;
import dev.jstech.computers.operation.payload.portable.PortableNotesPayload;
import dev.jstech.computers.portable.MobileApp;
import dev.jstech.computers.portable.MobileFamily;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * The notes app of every portable (computers/docs/design/wireless.md): the notes as a list, each with its day; a note
 * open, typed into, a line tapped to pick it and its bubble (Frames Pocket's Menu) to cut, copy, paste or share it. A
 * qPhone's copy goes to the computer's clipboard too, as Continuity's shared clipboard does.
 */
@PaletteHolder
final class NotesAppView implements IMobileAppView {

    private static final int ASK_EVERY = 40;
    private static final int CARET_MS = 530;
    private static final float LINE_H = 9;
    private static final float SIDE = 5;
    private static final float BUBBLE_ROW = 14;
    /* The rows kept at an open note's foot, for the tip or what the last thing done came to. */
    private static final int FOOT_ROWS = 2;
    /* qOS's dark bubble and its words, and the tint of a line picked, over any family's page. */
    private static final Palette<Bubble> BUBBLE = Palettes.declare(JsComputers.MODID, "mobile/notes",
            new Bubble(0xFF2B2B2E, 0xFFFFFFFF, 0x503E91FF));

    @Override
    public int askEvery() {
        return ASK_EVERY;
    }

    @Override
    @Nullable
    public PortableActionPayload ask(final UUID device, final MobileAppState state) {
        /*
         * An open note with changes is kept as it is written, a new one from its first words, so the device and
         * Continuity hold them.
         */
        final MobileAppState.NoteDraft draft = state.draftIfChanged();
        if (draft != null) {
            state.noteSent();
            return PortableActionPayload.texted(device, Action.NOTE_SAVE, draft.title(), draft.text(),
                    draft.number());
        }
        return PortableActionPayload.of(device, Action.NOTES);
    }

    @Override
    public void paint(final AppPage page) {
        final PortableNotesPayload view = PortableApps.notes(page.device());
        if (page.state().noteOpen()) {
            note(page, view);
        } else {
            list(page, view);
        }
    }

    /**
     * Sends a note closed with changes to the device, one emptied to be deleted, and says it is closed; once a tick,
     * from the system.
     */
    static void flush(final UUID device, final MobileAppState state) {
        final PortableNotesPayload.Fresh fresh = PortableApps.freshNote(device);
        if (fresh != null) {
            state.numbered(fresh.asked(), fresh.number());
        }
        final MobileAppState.NoteDraft draft = state.takeUnsaved();
        if (draft != null) {
            PacketDistributor.sendToServer(draft.empty()
                    ? PortableActionPayload.numbered(device, Action.NOTE_DELETE, "", draft.number())
                    : PortableActionPayload.texted(device, Action.NOTE_SAVE, draft.title(), draft.text(),
                            draft.number()));
            state.askSoon();
        }
        // A save opens its note on the device, so what was closed is said to be closed after it, never before.
        if (!state.noteOpen() && (state.takeNoteLeft() || draft != null)) {
            PacketDistributor.sendToServer(PortableActionPayload.numbered(device, Action.NOTE_OPEN, "", -1L));
        }
    }

    /* The notes, the newest changed first, each opened by a tap; a new one from the foot. */
    private static void list(final AppPage page, @Nullable final PortableNotesPayload view) {
        final MobileCanvas c = page.c();
        final IAppKit kit = page.kit();
        final List<PortableNotesPayload.Note> notes = view == null ? List.of() : view.notes();
        float y = kit.bar(c, MobileApp.NOTES, page.top(), MobileParts.name(MobileApp.NOTES), count(notes.size()),
                false);
        if (notes.isEmpty()) {
            kit.note(c, y + 20, MobileTexts.say(NotesMusicTexts.NO_NOTES), Tone.DIM);
        }
        final boolean pocket = kit.picksBeforeOpening();
        final float listEnd = pocket ? page.bottom() : page.bottom() - 22;
        final int rows = Math.max(1, (int) ((listEnd - y) / kit.rowPitch()));
        final int from = page.firstRow(notes.size(), rows);
        for (int n = from; n < notes.size() && n < from + rows; n++) {
            final PortableNotesPayload.Note note = notes.get(n);
            y = kit.row(c, y, null, note.title(), MobileTexts.say(NotesMusicTexts.DAY.with(note.day())), Tone.DIM,
                    MobileTap.run(() -> open(page, note)), false);
        }
        final MobileTap fresh = MobileTap.run(() -> {
            page.session().scrolling().top();
            page.state().newNote();
        });
        if (pocket) {
            page.keys(new IAppKit.Entry(MobileTexts.say(NotesMusicTexts.NEW), fresh), List.of(), -1);
        } else {
            kit.button(c, SIDE, page.bottom() - 18, c.width() - 2 * SIDE, MobileTexts.say(NotesMusicTexts.NEW_NOTE),
                    true, fresh);
        }
        if (view != null && !view.note().isEmpty()) {
            kit.note(c, listEnd - 10, MobileTexts.say(view.note()), Tone.ACCENT);
        }
    }

    /* The note open: its lines, the one picked highlighted with its bubble, or the computers to share it to. */
    private static void note(final AppPage page, @Nullable final PortableNotesPayload view) {
        final MobileCanvas c = page.c();
        final IAppKit kit = page.kit();
        final MobileAppState state = page.state();
        final float w = c.width();
        final String[] lines = state.noteText().split("\n", -1);
        final String title = lines[0].isBlank() ? MobileTexts.say(NotesMusicTexts.NEW_NOTE) : lines[0];
        final float top = kit.bar(c, MobileApp.NOTES, page.top(), title, MobileTexts.say(NotesMusicTexts.DONE), true);
        // The bar's word at its end closes the note, as Done does.
        c.press(w - 40, page.top(), 40, top - page.top(), MobileTap.run(state::closeNote));
        if (state.sharing()) {
            share(page, view, top);
            return;
        }
        // The note as rows of the glass, each of the line it is part of: a long line takes as many as it wraps to.
        final List<Row> rows = new ArrayList<>();
        for (int n = 0; n < lines.length; n++) {
            for (final String part : lines[n].isEmpty() ? List.of("")
                    : c.wrap(lines[n], w - 2 * SIDE, MobileCanvas.SMALL)) {
                rows.add(new Row(n, part));
            }
        }
        float y = top + 4;
        final int fit = Math.max(1, (int) ((page.bottom() - FOOT_ROWS * LINE_H - y) / LINE_H));
        final int scrolled = page.firstRow(rows.size(), fit);
        // What is being written is at its end, which is brought into sight as it is written.
        final int from = state.takeNoteTyped() ? page.toLastRow(rows.size(), fit) : scrolled;
        int picked = -1;
        float pickedY = y;
        for (int n = from; n < rows.size() && n < from + fit; n++) {
            final Row row = rows.get(n);
            final int line = row.line();
            if (state.noteLine() == line || state.noteLine() == MobileAppState.ALL_LINES) {
                c.rect(SIDE - 1, y - 1, w - 2 * SIDE + 2, LINE_H, BUBBLE.get().picked());
                picked = line;
                pickedY = y + LINE_H;
            }
            c.text(row.words(), SIDE, y, kit.ink(Tone.TEXT), MobileCanvas.SMALL, Align.LEFT, line == 0);
            c.press(0, y - 1, w, LINE_H, MobileTap.run(() -> state.pickLine(state.noteLine() == line ? -1 : line)));
            y += LINE_H;
        }
        if (state.typing() == MobileAppState.Field.NOTE && from + fit >= rows.size()
                && (Util.getMillis() / CARET_MS) % 2 == 0) {
            final float cx = SIDE + c.width(rows.getLast().words(), MobileCanvas.SMALL) + 1;
            c.rect(cx, y - LINE_H, 1, LINE_H - 1, kit.ink(Tone.ACCENT));
        }
        if (picked >= 0 || state.noteLine() == MobileAppState.ALL_LINES) {
            bubble(page, view, Math.min(pickedY + 6, page.bottom() - 30));
        } else {
            // What the last thing done came to, a note shared among them, before the tip.
            final boolean said = view != null && !view.note().isEmpty();
            final List<String> foot = c.wrap(MobileTexts.say(said ? view.note() : NotesMusicTexts.TAP_A_LINE.text()),
                    w - 2 * SIDE, MobileCanvas.SMALL);
            final float footY = page.bottom() - foot.size() * LINE_H;
            c.rect(0, footY - 2, w, page.bottom() - footY + 2, kit.ink(Tone.SURFACE));
            for (int n = 0; n < foot.size(); n++) {
                kit.note(c, footY + n * LINE_H, foot.get(n), said ? Tone.ACCENT : Tone.DIM);
            }
        }
    }

    /*
     * What the picked line can be: cut, copied, pasted over, shared or all of the note picked; a dark bubble under it
     * on qOS, a white bar on Droidix, the Menu on Frames Pocket.
     */
    private static void bubble(final AppPage page, @Nullable final PortableNotesPayload view, final float y) {
        final MobileCanvas c = page.c();
        final IAppKit kit = page.kit();
        final List<IAppKit.Entry> entries = entries(page, view);
        if (kit.picksBeforeOpening()) {
            page.keys(new IAppKit.Entry(MobileTexts.say(NotesMusicTexts.DONE),
                    MobileTap.run(page.state()::closeNote)), entries, 1);
            return;
        }
        final boolean dark = family(page) == MobileFamily.QOS;
        // On a narrow screen the words that do not fit the first row go on a second, so none is ever out of reach.
        final List<IAppKit.Entry> second = new ArrayList<>();
        while (bubbleWidth(c, entries) > c.width() - 4 && entries.size() > 1) {
            second.addFirst(entries.removeLast());
        }
        final float wide = Math.max(bubbleWidth(c, entries), second.isEmpty() ? 0 : bubbleWidth(c, second));
        final float x = Math.max(2, (c.width() - wide) / 2);
        final float tall = second.isEmpty() ? BUBBLE_ROW : 2 * BUBBLE_ROW;
        final float top = Math.min(y, page.bottom() - tall - 2);
        final int ground = dark ? BUBBLE.get().ground() : kit.ink(Tone.SURFACE);
        final int ink = dark ? BUBBLE.get().ink() : kit.ink(Tone.TEXT);
        c.rounded(x, top, wide, tall, 5, ground, dark ? null : kit.ink(Tone.LINE));
        bubbleRow(c, entries, x + 5, top, ink);
        bubbleRow(c, second, x + 5, top + BUBBLE_ROW, ink);
    }

    /* A row of the bubble's words from {@code x}, each touched to do what it says. */
    private static void bubbleRow(final MobileCanvas c, final List<IAppKit.Entry> entries, final float x,
                                  final float y, final int ink) {
        float at = x;
        for (final IAppKit.Entry entry : entries) {
            final float ew = c.width(entry.label(), MobileCanvas.SMALL);
            c.text(entry.label(), at, y + 3, ink, MobileCanvas.SMALL, Align.LEFT, false);
            c.press(at - 4, y, ew + 8, BUBBLE_ROW, entry.tap());
            at += ew + 8;
        }
    }

    /* How wide the bubble is with {@code entries}: each word and the room around it. */
    private static float bubbleWidth(final MobileCanvas c, final List<IAppKit.Entry> entries) {
        float wide = 6;
        for (final IAppKit.Entry entry : entries) {
            wide += c.width(entry.label(), MobileCanvas.SMALL) + 8;
        }
        return wide;
    }

    /* The bubble's words and what each does. */
    private static List<IAppKit.Entry> entries(final AppPage page, @Nullable final PortableNotesPayload view) {
        final MobileAppState state = page.state();
        final List<IAppKit.Entry> out = new ArrayList<>();
        out.add(new IAppKit.Entry(MobileTexts.say(NotesMusicTexts.CUT), MobileTap.run(() -> {
            copy(page, state.pickedText());
            state.cutPicked();
        })));
        out.add(new IAppKit.Entry(MobileTexts.say(NotesMusicTexts.COPY), MobileTap.run(() -> {
            copy(page, state.pickedText());
            state.pickLine(-1);
        })));
        if (view != null && !view.clipboard().isEmpty()) {
            out.add(new IAppKit.Entry(MobileTexts.say(NotesMusicTexts.PASTE),
                    MobileTap.run(() -> state.paste(view.clipboard()))));
        }
        if (state.noteNumber() >= 0) {
            out.add(new IAppKit.Entry(MobileTexts.say(NotesMusicTexts.SHARE), MobileTap.run(() -> state.share(true))));
        }
        out.add(new IAppKit.Entry(MobileTexts.say(NotesMusicTexts.SELECT_ALL),
                MobileTap.run(() -> state.pickLine(MobileAppState.ALL_LINES))));
        return out;
    }

    /* The computers of the device's network a saved note is shared to, as a text file in their documents. */
    private static void share(final AppPage page, @Nullable final PortableNotesPayload view, final float top) {
        final MobileCanvas c = page.c();
        final IAppKit kit = page.kit();
        float y = kit.section(c, top + 2, MobileTexts.say(NotesMusicTexts.SHARE_TO));
        final List<PortableGalleryPayload.Target> targets = view == null ? List.of() : view.targets();
        if (targets.isEmpty()) {
            kit.note(c, y + 4, MobileTexts.say(AppTexts.NO_COMPUTERS), Tone.DIM);
        }
        final int number = page.state().noteNumber();
        for (final PortableGalleryPayload.Target target : targets) {
            if (y + kit.rowPitch() > page.bottom() - 10) {
                break;
            }
            y = kit.row(c, y, null, target.name(), "", Tone.DIM, MobileTap.run(() -> {
                page.send(PortableActionPayload.numbered(page.device(), Action.NOTE_SHARE, target.node(), number));
                page.state().share(false);
            }), false);
        }
        if (view != null && !view.note().isEmpty()) {
            kit.note(c, page.bottom() - 9, MobileTexts.say(view.note()), Tone.ACCENT);
        }
    }

    /*
     * Copies {@code text} to the device's clipboard; a qPhone's copy is the computer's too, as Continuity's shared
     * clipboard has it (computers/docs/design/wireless.md).
     */
    private static void copy(final AppPage page, final String text) {
        if (text.isEmpty()) {
            return;
        }
        page.send(PortableActionPayload.texted(page.device(), Action.COPY, "", text, 0L));
        if (family(page) == MobileFamily.QOS) {
            Minecraft.getInstance().keyboardHandler.setClipboard(text);
            PhoneClipboard.copied(text, MobileParts.deviceName(page.frame().model()));
        }
    }

    /* Opens a note, which the device is told is open: Continuity hands that one to a computer. */
    private static void open(final AppPage page, final PortableNotesPayload.Note note) {
        page.session().scrolling().top();
        page.state().openNote(note.number(), note.title(), note.text());
        page.send(PortableActionPayload.numbered(page.device(), Action.NOTE_OPEN, "", note.number()));
    }

    private static MobileFamily family(final AppPage page) {
        return page.frame().model().system().family();
    }

    private static String count(final int notes) {
        return notes == 1 ? MobileTexts.say(NotesMusicTexts.ONE_NOTE)
                : MobileTexts.say(NotesMusicTexts.NOTES.with(notes));
    }

    /* A row of the glass an open note is written on: the line of the note it is part of, and its words. */
    private record Row(int line, String words) {
    }

    /** qOS's dark bubble, its words, and the tint over a line picked. */
    private record Bubble(int ground, int ink, int picked) {
    }
}
