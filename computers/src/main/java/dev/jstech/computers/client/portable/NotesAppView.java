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
        // An open note with changes is kept as it is written, so the device and Continuity hold its words.
        final MobileAppState.NoteDraft draft = state.draftIfChanged();
        if (draft != null && draft.number() >= 0) {
            state.saved(draft.number());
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
        final MobileAppState.NoteDraft draft = state.takeUnsaved();
        if (draft != null) {
            PacketDistributor.sendToServer(draft.empty()
                    ? PortableActionPayload.numbered(device, Action.NOTE_DELETE, "", draft.number())
                    : PortableActionPayload.texted(device, Action.NOTE_SAVE, draft.title(), draft.text(),
                            draft.number()));
            PacketDistributor.sendToServer(PortableActionPayload.numbered(device, Action.NOTE_OPEN, "", -1L));
            state.askSoon();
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
        for (final PortableNotesPayload.Note note : notes) {
            if (y + kit.rowPitch() > listEnd) {
                break;
            }
            y = kit.row(c, y, null, note.title(), MobileTexts.say(NotesMusicTexts.DAY.with(note.day())), Tone.DIM,
                    MobileTap.run(() -> open(page, note)), false);
        }
        final MobileTap fresh = MobileTap.run(() -> page.state().newNote());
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
        float y = top + 4;
        int picked = -1;
        float pickedY = y;
        for (int n = 0; n < lines.length; n++) {
            final List<String> wrapped = lines[n].isEmpty() ? List.of("") : c.wrap(lines[n], w - 2 * SIDE,
                    MobileCanvas.SMALL);
            final float h = wrapped.size() * LINE_H;
            if (y + h > page.bottom() - 10) {
                break;
            }
            final boolean on = state.noteLine() == n || state.noteLine() == MobileAppState.ALL_LINES;
            if (on) {
                c.rect(SIDE - 1, y - 1, w - 2 * SIDE + 2, h, BUBBLE.get().picked());
                picked = n;
                pickedY = y + h;
            }
            for (int k = 0; k < wrapped.size(); k++) {
                c.text(wrapped.get(k), SIDE, y + k * LINE_H, kit.ink(Tone.TEXT), MobileCanvas.SMALL, Align.LEFT,
                        n == 0);
            }
            final int line = n;
            c.press(0, y - 1, w, h, MobileTap.run(() -> state.pickLine(state.noteLine() == line ? -1 : line)));
            y += h;
        }
        if (state.typing() == MobileAppState.Field.NOTE && (Util.getMillis() / CARET_MS) % 2 == 0) {
            final String last = lines[lines.length - 1];
            final List<String> wrapped = last.isEmpty() ? List.of("") : c.wrap(last, w - 2 * SIDE,
                    MobileCanvas.SMALL);
            final float cx = SIDE + c.width(wrapped.getLast(), MobileCanvas.SMALL) + 1;
            c.rect(cx, y - LINE_H, 1, LINE_H - 1, kit.ink(Tone.ACCENT));
        }
        if (picked >= 0 || state.noteLine() == MobileAppState.ALL_LINES) {
            bubble(page, view, Math.min(pickedY + 6, page.bottom() - 30));
        } else {
            kit.note(c, page.bottom() - 9, MobileTexts.say(NotesMusicTexts.TAP_A_LINE), Tone.DIM);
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
        float wide = bubbleWidth(c, entries);
        // A narrow screen leaves the last words off, Select all first, so the bubble never runs past its edge.
        while (wide > c.width() - 4 && entries.size() > 2) {
            entries.removeLast();
            wide = bubbleWidth(c, entries);
        }
        final float x = Math.max(2, (c.width() - wide) / 2);
        final int ground = dark ? BUBBLE.get().ground() : kit.ink(Tone.SURFACE);
        final int ink = dark ? BUBBLE.get().ink() : kit.ink(Tone.TEXT);
        c.rounded(x, y, wide, 14, 5, ground, dark ? null : kit.ink(Tone.LINE));
        float at = x + 5;
        for (final IAppKit.Entry entry : entries) {
            final float ew = c.width(entry.label(), MobileCanvas.SMALL);
            c.text(entry.label(), at, y + 3, ink, MobileCanvas.SMALL, Align.LEFT, false);
            c.press(at - 4, y, ew + 8, 14, entry.tap());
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

    /** qOS's dark bubble, its words, and the tint over a line picked. */
    private record Bubble(int ground, int ink, int picked) {
    }
}
