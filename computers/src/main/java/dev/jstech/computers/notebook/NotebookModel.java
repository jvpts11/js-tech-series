/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.notebook;

import dev.jstech.computers.portable.MobileGraphics;
import dev.jstech.computers.portable.MobileProcessor;
import dev.jstech.core.gui.Tube;
import dev.jstech.core.jstechseries.tier.Era;
import java.util.List;
import java.util.Objects;

/**
 * One of the notebooks (computers/docs/design/new-parts.md), each after a real one: its house and family, its year
 * and era, the mobile processor and graphics soldered in it, its memory and storage as they come, its screen, its
 * battery and the life the catalogue reckons for it at its usual draw, its weight, whether it is touched and whether
 * every part of it swaps, as Formwork's do. The numbers are the catalogue's estimates, weighed in play.
 *
 * <p>Pure: no part of the game.
 *
 * @param id            its name in the game's ids, the item's and the model's
 * @param name          the name it is shown by
 * @param house         the house that made it, by its id
 * @param family        the family its look comes from
 * @param batteryWh     its battery's watt-hours; none for one that runs on the mains alone
 * @param lifeHours     how long a full battery lasts at its usual draw
 * @param averageWatts  what it draws, on average, in use
 * @param modular       whether every part of it swaps, as Formwork's notebooks do
 * @param shape         its size as its model draws it
 * @param screen        what its glass shows of the colours: a colour screen, or the green CRT and the mono LCDs of the
 *                      first ones
 * @param look          its colours, which its screen held up is framed in
 */
public record NotebookModel(String id, String name, String house, String family, int year, Era era,
                            MobileProcessor processor, MobileGraphics graphics, NotebookMemory memory,
                            List<NotebookStorage> storage, double screenInches, double batteryWh, double lifeHours,
                            double averageWatts, double weightKg, boolean touch, boolean modular,
                            NotebookShape shape, Tube screen, NotebookLook look) {

    public NotebookModel {
        Objects.requireNonNull(shape, "shape");
        Objects.requireNonNull(screen, "screen");
        Objects.requireNonNull(look, "look");
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(house, "house");
        Objects.requireNonNull(family, "family");
        Objects.requireNonNull(era, "era");
        Objects.requireNonNull(processor, "processor");
        Objects.requireNonNull(graphics, "graphics");
        Objects.requireNonNull(memory, "memory");
        storage = List.copyOf(storage);
        if (storage.isEmpty()) {
            throw new IllegalArgumentException(name + ": a notebook stores on something");
        }
        if (screenInches <= 0.0 || weightKg <= 0.0 || batteryWh < 0.0 || lifeHours < 0.0 || averageWatts < 0.0) {
            throw new IllegalArgumentException(name + ": its screen, weight, battery and draw are not negative");
        }
        if ((batteryWh == 0.0) != (lifeHours == 0.0)) {
            throw new IllegalArgumentException(name + ": a battery lasts some time, and only a battery does");
        }
    }

    /** Whether it has no battery and runs only plugged in, as the first transportables did. */
    public boolean mainsOnly() {
        return batteryWh == 0.0;
    }

    /** Whether its memory sits in seats a player opens. */
    public boolean memorySwaps() {
        return !memory.soldered();
    }

    /** Whether any of its storage sits in a seat a player opens. */
    public boolean storageSwaps() {
        return storage.stream().anyMatch(s -> s.kind().swaps());
    }

    /** How many disk seats it has: the drives of every kind that swaps. */
    public int diskSeats() {
        return storage.stream().filter(s -> s.kind().swaps()).mapToInt(NotebookStorage::count).sum();
    }
}
