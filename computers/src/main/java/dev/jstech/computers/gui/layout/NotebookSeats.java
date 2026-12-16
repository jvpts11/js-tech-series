/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui.layout;

import dev.jstech.computers.notebook.NotebookModel;
import dev.jstech.computers.notebook.NotebookParts;
import dev.jstech.computers.notebook.NotebookStorage;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * What a notebook's underside shows with its bottom cover off, as its assembly screen draws it
 * (computers/docs/design/computers.md): a seat for every part of it that swaps (its SO-DIMMs, its drives, its Wi-Fi
 * card, a Formwork's expansion bays, its battery), and what is soldered to its board and has no seat (a graphics chip
 * of its own, its memory, its storage), drawn on the board where it sits.
 *
 * <p>Pure: the screen draws from it and the menu seats its slots from it, and the tests check it without the game.
 *
 * @param memory           its SO-DIMM seats
 * @param wifi             whether its Wi-Fi is a card in a seat
 * @param drives           its drive seats in the order its machine counts them, each an M.2 stick or a 2.5-inch caddy
 * @param bays             a Formwork's expansion bays, none on any other
 * @param battery          whether it has a battery's seat: none for one that runs on the mains alone
 * @param discreteGraphics whether its graphics are a chip of their own beside the processor
 * @param solderedMemory   whether its memory is soldered round the processor
 * @param solderedStorage  whether its storage is soldered to the board
 * @param notebook         the notebook's id, whose colours its shell is painted in
 */
public record NotebookSeats(int memory, boolean wifi, List<Drive> drives, int bays, boolean battery,
                            boolean discreteGraphics, boolean solderedMemory, boolean solderedStorage,
                            String notebook) {

    /** A drive's seat: an M.2 stick lying on the board, or a 2.5-inch drive in its caddy. */
    public enum Drive {
        M2, CADDY
    }

    public NotebookSeats {
        Objects.requireNonNull(drives, "drives");
        Objects.requireNonNull(notebook, "notebook");
        drives = List.copyOf(drives);
        if (memory < 0 || bays < 0) {
            throw new IllegalArgumentException("a notebook has no fewer than no seats");
        }
    }

    /** The seats of {@code model}'s underside. */
    public static NotebookSeats of(final NotebookModel model) {
        final List<Drive> drives = model.storage().stream().filter(s -> s.kind().swaps())
                .flatMap(s -> Collections.nCopies(s.count(), drive(s.kind())).stream()).toList();
        return new NotebookSeats(model.memory().seats(), NotebookParts.wifiCard(model), drives,
                NotebookParts.expansionBays(model), !model.mainsOnly(), model.graphics().discrete(),
                model.memory().soldered(), model.storage().stream()
                .anyMatch(s -> s.kind() == NotebookStorage.Kind.SOLDERED), model.id());
    }

    /** How many of its drive seats are M.2 sticks. */
    public int sticks() {
        return (int) drives.stream().filter(d -> d == Drive.M2).count();
    }

    /* The seat a drive of {@code kind} sits in: an NVMe drive on an M.2 stick, a disk or a SATA SSD in a caddy. */
    private static Drive drive(final NotebookStorage.Kind kind) {
        return kind == NotebookStorage.Kind.M2 ? Drive.M2 : Drive.CADDY;
    }
}
