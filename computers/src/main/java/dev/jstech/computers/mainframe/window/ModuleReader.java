/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mainframe.window;

import dev.jstech.computers.blockentity.AbstractModularCabinetBlockEntity;
import dev.jstech.computers.blockentity.PowerModuleBlockEntity;
import dev.jstech.computers.mainframe.IMainframeModule;
import dev.jstech.computers.mainframe.IoModuleBlockEntity;
import dev.jstech.computers.mainframe.MainframeModuleChain;
import dev.jstech.computers.mainframe.MainframeModuleKind;
import dev.jstech.computers.mainframe.MainframeModuleStructure;
import dev.jstech.computers.mainframe.MainframeSide;
import dev.jstech.computers.mainframe.PartsModuleBlockEntity;
import dev.jstech.computers.mainframe.TapeModuleBlockEntity;
import dev.jstech.computers.mainframe.window.ModuleReadings.Fact;
import dev.jstech.computers.mainframe.window.ModuleReadings.Tone;
import dev.jstech.computers.plant.CoolingModuleBlockEntity;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.core.text.Text;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * Reads a module for its window, on the server: a few times a second for as long as the window is open, whatever its
 * menu asks in between, since some of it is counted off every disk or tape the module holds.
 */
public final class ModuleReader {

    private final ServerLevel level;
    private final IMainframeModule module;
    /* What the player's hand holds over the window, which a module says it does not take. */
    private final Supplier<ItemStack> carried;
    private ModuleReadings last = ModuleReadings.NONE;
    private ModuleRow row = ModuleRow.NOWHERE;
    private ItemStack over = ItemStack.EMPTY;
    private long nextAt;
    /* What a press just came to, said in the note's place for a few seconds. */
    @Nullable
    private Text said;
    private long saidUntil;

    private static final int EVERY = 5;
    private static final int SAID_TICKS = 80;
    private static final double WATTS_A_KILOWATT = 1_000.0;

    public ModuleReader(final ServerLevel level, final IMainframeModule module, final Supplier<ItemStack> carried) {
        this.level = level;
        this.module = module;
        this.carried = carried;
    }

    /** How a module in its row stands: in it, or in it with its Mainframe off. */
    static Text state(@Nullable final AbstractModularCabinetBlockEntity mainframe) {
        return (mainframe == null || mainframe.isRunning() ? ModuleWindowTexts.IN_THE_ROW
                : ModuleWindowTexts.MAINFRAME_OFF).text();
    }

    static Tone tone(@Nullable final AbstractModularCabinetBlockEntity mainframe) {
        return mainframe == null || mainframe.isRunning() ? Tone.GREEN : Tone.DIM;
    }

    /** Watts as they are said: whole ones, or kilowatts with a figure after the point past a thousand. */
    static Text watts(final double watts) {
        return watts < WATTS_A_KILOWATT ? ModuleWindowTexts.WATTS.with(Math.round(watts))
                : ModuleWindowTexts.KILOWATTS.with(kilowatts(watts));
    }

    static String kilowatts(final double watts) {
        return String.format(Locale.ROOT, "%.1f", watts / WATTS_A_KILOWATT);
    }

    /** What the window shows now. */
    public ModuleReadings read() {
        this.refresh();
        return this.last;
    }

    /** The rows it stands at now. */
    public ModuleRow row() {
        this.refresh();
        return this.row;
    }

    /** Says {@code what}, why a press did nothing, in the note's place for a few seconds. */
    public void say(final Text what) {
        this.said = what;
        this.saidUntil = this.level.getGameTime() + SAID_TICKS;
        this.nextAt = 0L;
    }

    /** Has it read again at once, a press having changed something of it. */
    public void changed() {
        this.nextAt = 0L;
    }

    private void refresh() {
        final long now = this.level.getGameTime();
        final ItemStack held = this.carried.get();
        if (now >= this.nextAt || !ItemStack.isSameItem(held, this.over)) {
            this.nextAt = now + EVERY;
            this.over = held.copy();
            this.row = ModuleRow.of(this.level, this.module);
            this.last = this.worked(now);
        }
    }

    private ModuleReadings worked(final long now) {
        final MainframeModuleChain.Standing at = MainframeModuleChain.standingOf(this.level, this.module);
        final AbstractModularCabinetBlockEntity mainframe = at == null || at.loose() ? null : at.mainframe();
        final ModuleReadings own = switch (this.module) {
            case PartsModuleBlockEntity parts -> this.parts(parts, mainframe, now);
            case PowerModuleBlockEntity power -> PowerReadings.of(power, mainframe);
            case TapeModuleBlockEntity tape -> TapeReadings.of(tape);
            case CoolingModuleBlockEntity cooling -> CoolingReadings.of(cooling, mainframe);
            case IoModuleBlockEntity io -> IoReadings.of(io, mainframe);
            default -> ModuleReadings.NONE;
        };
        // A Power Module keeps its battery and a Cooling Module its water wherever they stand, but serve nothing loose.
        final ModuleReadings read = mainframe == null ? this.loose(own, at) : own;
        final Text not = this.refused();
        if (not != null) {
            return read.noting(ModuleWindowTexts.REFUSED.text(), not, Tone.RED);
        }
        return this.said != null && now < this.saidUntil
                ? read.noting(ModuleWindowTexts.NOT_NOW.text(), this.said, Tone.AMBER) : read;
    }

    private ModuleReadings parts(final PartsModuleBlockEntity parts,
                                 @Nullable final AbstractModularCabinetBlockEntity mainframe, final long now) {
        return switch (parts.kind()) {
            case CARD_EXPANSION -> CardReadings.of(parts, mainframe);
            case MEMORY_EXPANSION -> MemoryReadings.of(parts, mainframe);
            default -> StorageReadings.of(parts, mainframe, now);
        };
    }

    /* Why the part in the hand does not go in, while it is over the window; null for one that does, or no part. */
    @Nullable
    private Text refused() {
        final ItemStack held = this.over;
        final boolean part = HardwareRegistry.disk(held) != null || HardwareRegistry.card(held) != null
                || HardwareRegistry.ram(held) != null;
        return part && this.module instanceof PartsModuleBlockEntity parts && !parts.coverOn() && !parts.takes(held)
                ? parts.whyNot(held).text() : null;
    }

    /* A module docked on nothing: its picture as it is, and the facts of where it stands. */
    private ModuleReadings loose(final ModuleReadings own, @Nullable final MainframeModuleChain.Standing at) {
        final int most = MainframeModuleStructure.MOST_A_SIDE;
        final List<Fact> facts = new ArrayList<>();
        if (!own.facts().isEmpty()) {
            facts.add(own.facts().getFirst());
        }
        facts.add(Fact.of(ModuleWindowTexts.SEEN_BY, ModuleWindowTexts.NOTHING, Tone.AMBER));
        // A Tape Library has room for these two alone: its drive stands where the others have the rest.
        final boolean room = this.module.kind() != MainframeModuleKind.TAPE_LIBRARY;
        final Text title;
        final Text note;
        if (at == null) {
            title = ModuleWindowTexts.AT_NOTHING.text();
            note = ModuleWindowTexts.AT_NOTHING_NOTE.with(this.module.style().label());
        } else {
            final MainframeSide other = at.side().opposite();
            final int there = MainframeModuleChain.row(this.level, at.mainframe(), other).size();
            title = ModuleWindowTexts.SIDE_IS_FULL.text();
            note = there < most ? ModuleWindowTexts.SIDE_IS_FULL_NOTE.with(most, most - there)
                    : ModuleWindowTexts.BOTH_FULL_NOTE.with(most);
            if (room) {
                facts.add(Fact.of(ModuleWindowTexts.THIS_SIDE, ModuleWindowTexts.OF.with(most, most), Tone.AMBER));
                facts.add(Fact.of(ModuleWindowTexts.OTHER_SIDE, ModuleWindowTexts.OF.with(there, most),
                        there < most ? Tone.GREEN : Tone.AMBER));
            }
        }
        if (room && this.module.kind().places() > 0) {
            facts.add(Fact.of(ModuleWindowTexts.SAFE, ModuleWindowTexts.SAFE_AS_THEY_ARE, Tone.GREEN));
        }
        return new ModuleReadings(ModuleWindowTexts.LOOSE.text(), Tone.AMBER, facts, title, note, Tone.AMBER,
                own.figures(), own.words());
    }

    /** Whether a module of that kind has a window of its own; the others are worked by hand alone. */
    public static boolean hasWindow(final MainframeModuleKind kind) {
        return kind != MainframeModuleKind.CONSOLE && kind != MainframeModuleKind.BROUGHT;
    }
}
