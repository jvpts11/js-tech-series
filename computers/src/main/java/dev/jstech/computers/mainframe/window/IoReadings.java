/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mainframe.window;

import dev.jstech.computers.blockentity.AbstractModularCabinetBlockEntity;
import dev.jstech.computers.hardware.BayDriveSpec;
import dev.jstech.computers.mainframe.IoModuleBlockEntity;
import dev.jstech.computers.mainframe.window.ModuleReadings.Fact;
import dev.jstech.computers.mainframe.window.ModuleReadings.Tone;
import dev.jstech.computers.os.media.MediaItem;
import dev.jstech.computers.os.media.MediaKind;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** The I/O Module's. Its one figure is the slot with a system to start from, or -1 for none. */
public final class IoReadings {

    private IoReadings() {
    }

    static ModuleReadings of(final IoModuleBlockEntity module,
                             @Nullable final AbstractModularCabinetBlockEntity mainframe) {
        int sticks = 0;
        for (int port = 0; port < module.ports(); port++) {
            sticks += module.held(IoModuleBlockEntity.BAYS + port).isEmpty() ? 0 : 1;
        }
        final int starts = startsFrom(module);
        final boolean installs = mainframe != null && mainframe.installing() != null;
        final boolean works = module.works(0) || module.works(1);
        final boolean wired = module.jumper() != null;
        final List<Fact> facts = List.of(bay(module, 0, ModuleWindowTexts.BAY_ONE),
                bay(module, 1, ModuleWindowTexts.BAY_TWO),
                module.ports() == 0 ? Fact.of(ModuleWindowTexts.USB, ModuleWindowTexts.NONE, Tone.DIM)
                        : Fact.of(ModuleWindowTexts.USB, ModuleWindowTexts.OF.with(sticks, module.ports())),
                Fact.of(ModuleWindowTexts.CONSOLE, wired ? ModuleWindowTexts.CONSOLE_WIRED
                        : ModuleWindowTexts.CONSOLE_NOT, wired ? Tone.GREEN : Tone.DIM),
                Fact.of(ModuleWindowTexts.INSTALLING, installs ? ModuleWindowTexts.SOMETHING
                        : ModuleWindowTexts.NOTHING, installs ? Tone.AMBER : Tone.PLAIN));
        final TextKey title = works || installs ? ModuleWindowTexts.WORKS : starts >= 0 ? ModuleWindowTexts.READY
                : ModuleWindowTexts.NOTHING_IN;
        final TextKey note = works || installs ? ModuleWindowTexts.WORKS_NOTE : starts >= 0
                ? ModuleWindowTexts.READY_NOTE : ModuleWindowTexts.NOTHING_IN_NOTE;
        return new ModuleReadings(ModuleReader.state(mainframe), ModuleReader.tone(mainframe), facts, title.text(),
                note.text(), works || installs ? Tone.AMBER : starts >= 0 ? Tone.ACCENT : Tone.DIM,
                List.of(installs ? -1 : starts), List.of());
    }

    /** The first slot holding a medium that installs a system, or -1. */
    public static int startsFrom(final IoModuleBlockEntity module) {
        for (int slot = 0; slot < IoModuleBlockEntity.BAYS + module.ports(); slot++) {
            if (holdsSystem(module.held(slot))) {
                return slot;
            }
        }
        return -1;
    }

    /** Whether a medium installs a system: a blank one says it would, and names none. */
    public static boolean holdsSystem(final ItemStack medium) {
        return MediaItem.kind(medium) == MediaKind.OS_INSTALL && MediaItem.payload(medium) != null;
    }

    private static Fact bay(final IoModuleBlockEntity module, final int bay, final TextKey name) {
        final BayDriveSpec.Kind kind = module.kind(bay);
        if (kind == null) {
            return Fact.of(name, ModuleWindowTexts.BLANK_BAY, Tone.DIM);
        }
        final ItemStack held = module.held(bay);
        if (kind.reads() != null && module.tray(bay).isOpen()) {
            return Fact.of(name, ModuleWindowTexts.TRAY_OPEN, Tone.ACCENT);
        }
        return held.isEmpty() ? Fact.of(name, ModuleWindowTexts.EMPTY, Tone.PLAIN)
                : Fact.of(name, (Text) GameText.of(held.getHoverName()), Tone.PLAIN);
    }
}
