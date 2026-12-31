/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mainframe.window;

import dev.jstech.computers.blockentity.AbstractModularCabinetBlockEntity;
import dev.jstech.computers.hardware.GpuSpec;
import dev.jstech.computers.hardware.IExpansionCardSpec;
import dev.jstech.computers.mainframe.PartsModuleBlockEntity;
import dev.jstech.computers.mainframe.window.ModuleReadings.Fact;
import dev.jstech.computers.mainframe.window.ModuleReadings.Tone;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.core.text.Text;
import java.util.ArrayList;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/** The Card Expansion Module's: its figures are the lanes of the card in each slot, 0 where there is none. */
final class CardReadings {

    private CardReadings() {
    }

    static ModuleReadings of(final PartsModuleBlockEntity module,
                             @Nullable final AbstractModularCabinetBlockEntity mainframe) {
        int cards = 0;
        int graphics = 0;
        int watts = 0;
        final List<Integer> lanes = new ArrayList<>();
        for (int slot = 0; slot < module.places(); slot++) {
            final IExpansionCardSpec card = HardwareRegistry.card(module.part(slot));
            lanes.add(card == null ? 0 : card.width().lanes());
            if (card != null) {
                cards++;
                watts += card.tdpWatts();
                graphics += card instanceof GpuSpec ? 1 : 0;
            }
        }
        final boolean cover = module.coverOn();
        final List<Fact> facts = List.of(
                Fact.of(ModuleWindowTexts.IN_IT, ModuleWindowTexts.OF.with(cards, module.places())),
                Fact.of(ModuleWindowTexts.GRAPHICS, Text.literal(String.valueOf(graphics))),
                Fact.of(ModuleWindowTexts.QUEUES, ModuleWindowTexts.MORE.with(graphics),
                        graphics > 0 ? Tone.ACCENT : Tone.DIM),
                Fact.of(ModuleWindowTexts.DRAWS, ModuleReader.watts(watts)),
                Fact.of(ModuleWindowTexts.COVER, cover ? ModuleWindowTexts.COVER_ON : ModuleWindowTexts.COVER_OFF,
                        cover ? Tone.GREEN : Tone.AMBER));
        final Text title = (cover ? ModuleWindowTexts.COVERED : cards == 0 ? ModuleWindowTexts.NO_CARD
                : ModuleWindowTexts.CARDS).text();
        return new ModuleReadings(ModuleReader.state(mainframe), ModuleReader.tone(mainframe), facts, title,
                (cover ? ModuleWindowTexts.COVERED_NOTE : ModuleWindowTexts.CARDS_NOTE).text(), Tone.DIM, lanes,
                List.of());
    }
}
