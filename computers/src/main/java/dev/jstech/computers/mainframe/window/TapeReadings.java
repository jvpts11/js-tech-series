/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mainframe.window;

import dev.jstech.computers.backup.TapeContents;
import dev.jstech.computers.backup.TapeDrive;
import dev.jstech.computers.backup.TapeFormat;
import dev.jstech.computers.backup.TapeWork;
import dev.jstech.computers.item.TapeItem;
import dev.jstech.computers.mainframe.TapeModuleBlockEntity;
import dev.jstech.computers.mainframe.window.ModuleReadings.Fact;
import dev.jstech.computers.mainframe.window.ModuleReadings.Tone;
import dev.jstech.computers.os.disk.DiskSizes;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.world.item.ItemStack;

/**
 * The Tape Library Module's. Its figures are the slot of the tape in the drive or -1, how far the drive is in its work
 * in thousandths, the seconds it has left, and then how full the tape on each shelf is in hundredths, -1 where there is
 * none; its words are the drive's format, what it does, the job it does it for, and then what each tape holds.
 */
public final class TapeReadings {

    /** Where each figure and word is. */
    public static final int IN_DRIVE = 0;
    public static final int DONE = 1;
    public static final int SECONDS = 2;
    public static final int FIRST_TAPE = 3;
    public static final int FORMAT = 0;
    public static final int DOES = 1;
    public static final int JOB = 2;

    private static final int TICKS_A_SECOND = 20;
    private static final int HUNDRED = 100;
    /* What the drive says it does, by its state. */
    private static final Map<TapeDrive.State, TextKey> DOING = Map.of(TapeDrive.State.IDLE, ModuleWindowTexts.IDLE,
            TapeDrive.State.WINDING, ModuleWindowTexts.WINDING, TapeDrive.State.READING, ModuleWindowTexts.READING,
            TapeDrive.State.WRITING, ModuleWindowTexts.WRITING);

    private TapeReadings() {
    }

    static ModuleReadings of(final TapeModuleBlockEntity module) {
        final TapeFormat format = TapeFormat.of(module.style().era());
        final TapeDrive drive = module.tapeDrive(0);
        final boolean busy = drive.busy();
        final List<TapeWork> queue = module.tapeQueue(0);
        final List<Integer> figures = new ArrayList<>(List.of(busy ? drive.tape() : -1, drive.permille(),
                (int) (drive.ticksLeft() / TICKS_A_SECOND)));
        final List<Text> words = new ArrayList<>(List.of(Text.literal(format.label()),
                DOING.get(drive.state()).text(), Text.literal(queue.isEmpty() ? "" : queue.getFirst().job())));
        int tapes = 0;
        long room = 0L;
        for (int slot = 0; slot < module.tapes().getSlots(); slot++) {
            final ItemStack tape = module.tapes().getStackInSlot(slot);
            if (tape.isEmpty()) {
                figures.add(-1);
                words.add(ModuleWindowTexts.FREE.text());
                continue;
            }
            final TapeContents contents = TapeItem.contents(tape);
            tapes++;
            room += Math.max(0L, format.capacityItems() - contents.used());
            figures.add((int) Math.min(HUNDRED, contents.used() * HUNDRED / Math.max(1L, format.capacityItems())));
            words.add(contents.spots().isEmpty() ? contents.label().isEmpty() ? ModuleWindowTexts.BLANK.text()
                    : Text.literal(contents.label()) : Text.literal(contents.spots().getLast().job()));
        }
        final List<Fact> facts = List.of(
                Fact.of(ModuleWindowTexts.TAPES, ModuleWindowTexts.TAPES_IN.with(tapes, module.tapes().getSlots(),
                        DiskSizes.said(tapes * format.capacityMb()))),
                Fact.of(ModuleWindowTexts.NEXT, queue.size() < 2 ? ModuleWindowTexts.NOTHING.text()
                        : ModuleWindowTexts.NEXT_JOB.with(queue.get(1).job(), queue.size() - 1),
                        queue.size() < 2 ? Tone.DIM : Tone.ACCENT));
        final Text title = busy ? ModuleWindowTexts.DRIVE_HAS.with(named(drive.tape())) : tapes == 0
                ? ModuleWindowTexts.NO_TAPE.text()
                : ModuleWindowTexts.ROOM_LEFT.with(String.format(Locale.ROOT, "%,d", room));
        final Text note = busy ? ModuleWindowTexts.DRIVE_HAS_NOTE.text()
                : ModuleWindowTexts.NO_TAPE_NOTE.with(format.label());
        return new ModuleReadings((busy ? ModuleWindowTexts.WORKING : ModuleWindowTexts.IN_THE_ROW).text(),
                busy ? Tone.AMBER : Tone.GREEN, facts, title, note, Tone.DIM, figures, words);
    }

    /** What the tape on that shelf goes by: T04 for the fourth. */
    public static String named(final int slot) {
        return String.format(Locale.ROOT, "T%02d", slot + 1);
    }
}
