/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.firmware;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.jstech.computers.client.os.SharedFields;
import dev.jstech.computers.operation.payload.FirmwareActionPayload;
import dev.jstech.computers.operation.payload.FirmwareStatePayload;
import dev.jstech.computers.operation.payload.firmware.FirmwareListingPayload;
import dev.jstech.computers.rack.RaidMode;
import dev.jstech.core.client.gui.component.TypedText;
import dev.jstech.core.gui.TextScreen;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * A firmware that is a prompt: a head the machine is read out in, what was typed and what came back, and the line being
 * typed, the oldest lines going off the top. What a word does is each firmware's; the devices, the array and the
 * erasing work the same way in all of them.
 */
abstract class AbstractPromptFace extends AbstractTextFace {

    private final List<List<Piece>> said = new ArrayList<>();
    private final List<String> before = new ArrayList<>();
    private final TypedText typing = new TypedText(LONGEST);
    /* How far back the arrows have gone through what was typed before. */
    private int back;
    /* Whether the last start's failure was told, and until when one read is still the old one. */
    private boolean toldFailure;
    private long quietUntil;
    /* The disk whose erasing was asked for once. */
    @Nullable
    private FirmwareStatePayload.Entry erasing;

    private static final int LONGEST = 74;
    private static final int MOST_SAID = 200;
    /* How long after a start was asked for the machine is given to leave where it stands, in milliseconds. */
    private static final long STARTING_MS = 800L;
    private static final Codec<List<List<Piece>>> SAID = RecordCodecBuilder.<Piece>create(piece -> piece.group(
            Codec.INT.fieldOf("at").forGetter(Piece::column), Codec.STRING.fieldOf("text").forGetter(Piece::text),
            Codec.INT.fieldOf("ink").forGetter(Piece::ink)).apply(piece, Piece::new)).listOf().listOf();

    /** What stands before the line being typed. */
    abstract String prompt();

    /** The lines the firmware reads its machine out in, over everything that was typed. */
    abstract List<List<Piece>> head(Setup setup);

    /** How many rows at the top hold still, painted by {@link #fixed}; the prompt has those under them. */
    int fixedRows() {
        return 0;
    }

    /** Paints the rows that hold still. */
    void fixed(final TextScreen screen, final Setup setup) {
    }

    /** Does what a line says. */
    abstract void run(String line, Setup setup);

    /** Says that the machine's last start came to nothing. */
    abstract void failed(Setup setup);

    /** The colour it writes in, that of what the player typed, and that of what matters less. */
    abstract int ink();

    abstract int typedInk();

    abstract int dimInk();

    @Override
    TextScreen screen(final Setup setup) {
        final TextScreen screen = new TextScreen(COLUMNS, ROWS, ink(), ground());
        fixed(screen, setup);
        final List<List<Piece>> all = new ArrayList<>(head(setup));
        all.addAll(said);
        all.add(List.of(new Piece(0, prompt(), ink())));
        final int room = ROWS - fixedRows();
        final int first = Math.max(0, all.size() - room);
        for (int i = first; i < all.size(); i++) {
            for (final Piece piece : all.get(i)) {
                screen.put(piece.column(), fixedRows() + i - first, piece.text(), piece.ink());
            }
        }
        typing.put(screen, prompt().length(), fixedRows() + all.size() - 1 - first, COLUMNS - prompt().length(),
                typedInk(), blink());
        return screen;
    }

    /** How many of the head's lines have gone off the top. */
    final int gone(final Setup setup) {
        return Math.max(0, head(setup).size() + said.size() + 1 - (ROWS - fixedRows()));
    }

    @Override
    public boolean typed(final char letter, final Setup setup) {
        if (letter < 127) {
            typing.type(letter);
        }
        return true;
    }

    /** What was said and typed at it is everybody's at the machine, the line being typed with the rest. */
    @Override
    public void shares(final SharedFields fields) {
        fields.text("typing", typing::text, typing::follow)
                .words("before", () -> before, to -> {
                    before.clear();
                    before.addAll(to);
                    back = 0;
                })
                .coded("said", SAID, () -> said, to -> {
                    said.clear();
                    said.addAll(to);
                });
    }

    @Override
    void pressed(final int key, final Setup setup) {
        if (key == GLFW.GLFW_KEY_UP) {
            recall(1);
        } else if (key == GLFW.GLFW_KEY_DOWN) {
            recall(-1);
        } else if (!typing.press(key, setup.held()) && enter(key)) {
            final String line = typing.text().trim();
            typing.clear();
            back = 0;
            sayTyped(line);
            if (!line.isEmpty()) {
                before.add(line);
                run(line, setup);
            }
        }
    }

    @Override
    public void told(final Setup setup) {
        if (!setup.house().failed()) {
            toldFailure = false;
        } else if (!toldFailure && System.currentTimeMillis() >= quietUntil) {
            toldFailure = true;
            failed(setup);
        }
    }

    @Override
    public void listed(final List<FirmwareListingPayload.Line> files, final Setup setup) {
    }

    // What the words share.

    final void say(final Text line) {
        say(GameText.resolve(line));
    }

    final void say(final String line) {
        sayAt(new Piece(0, line, ink()));
    }

    final void sayDim(final String line) {
        sayAt(new Piece(0, line, dimInk()));
    }

    /** Writes a line of pieces, each at its own column. */
    final void sayAt(final Piece... pieces) {
        said.add(List.of(pieces));
        if (said.size() > MOST_SAID) {
            said.removeFirst();
        }
    }

    /** Writes the prompt with what was typed after it, as Return leaves it. */
    void sayTyped(final String line) {
        sayAt(new Piece(0, prompt(), ink()), new Piece(prompt().length(), line, typedInk()));
    }

    /** Starts the machine from a device, or says why it does not. */
    final boolean start(final Setup setup, final FirmwareStatePayload.Entry e, final String called) {
        final String why = setup.refusal(e);
        if (!why.isEmpty()) {
            say(HouseTexts.NOT_STARTABLE.with(called, why));
            return false;
        }
        starting();
        setup.startNow(e, false);
        return true;
    }

    /** Goes on to what the machine starts by itself. */
    final void goOn(final Setup setup) {
        starting();
        setup.act(FirmwareActionPayload.ACTION_GO_ON, 0L);
    }

    /** Erases a disk, once it has been asked for twice in a row. */
    final void erase(final Setup setup, final FirmwareStatePayload.Entry disk, final String called) {
        if (erasing == null || erasing.ref() != disk.ref()) {
            erasing = disk;
            say(HouseTexts.FORMAT_AGAIN.with(called));
            return;
        }
        erasing = null;
        setup.act(FirmwareActionPayload.ACTION_FORMAT, disk.ref());
        say(HouseTexts.FORMATTED.with(called));
    }

    /** Forgets that a disk was to be erased: something else was asked for in between. */
    final void keepDisks() {
        erasing = null;
    }

    /** Reads out the storage controller's array, or sets it to the mode {@code named} names. */
    final void array(final Setup setup, final String named) {
        final FirmwareStatePayload state = setup.state();
        if (state == null || !state.raid().present()) {
            say(HouseTexts.NO_ARRAY.text());
            return;
        }
        if (named.isEmpty()) {
            say(HouseTexts.ARRAY_IS.with(setup.currentRaid().serializedName(), state.raid().drives()));
            return;
        }
        RaidMode wanted = null;
        for (final RaidMode mode : RaidMode.values()) {
            if (mode.serializedName().equals(named.toLowerCase(Locale.ROOT))) {
                wanted = mode;
            }
        }
        if (wanted == null) {
            say(HouseTexts.NO_SUCH_DEVICE.with(named));
        } else if (!setup.usable(wanted)) {
            say(HouseTexts.ARRAY_NEEDS.with(wanted.serializedName(), wanted.minDrives(), state.raid().drives()));
        } else if (setup.array(wanted)) {
            say(HouseTexts.ARRAY_SET.with(wanted.serializedName()));
        } else if (setup.raidArmed()) {
            say(HouseTexts.ARRAY_AGAIN.text());
        } else {
            say(HouseTexts.ARRAY_IS.with(wanted.serializedName(), state.raid().drives()));
        }
    }

    /* A start was asked for: what the machine says of its last one is not news until it has had time to try. */
    private void starting() {
        toldFailure = false;
        quietUntil = System.currentTimeMillis() + STARTING_MS;
    }

    private void recall(final int way) {
        final int to = Math.clamp(back + way, 0, before.size());
        if (to == back) {
            return;
        }
        back = to;
        typing.set(back > 0 ? before.get(before.size() - back) : "");
    }

    /** Some words of a line: the column they start at and their colour. */
    record Piece(int column, String text, int ink) {
    }
}
