/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.firmware;

import dev.jstech.computers.operation.payload.FirmwareStatePayload;
import java.util.ArrayList;
import java.util.List;

/** What a machine starts from, in the order it goes through them: the disk put first, the others, the drives' media. */
final class BootOrder {

    private BootOrder() {
    }

    /**
     * The machine's boot devices in order, the network last when it boots from it, and after them all what it does not
     * start: a disk with no system on it takes no place in the order, the first one least of all.
     */
    static List<FirmwareStatePayload.Entry> of(final FirmwareStatePayload state) {
        final List<FirmwareStatePayload.Entry> all = new ArrayList<>();
        state.entries().stream().filter(e -> isFirst(state, e)).forEach(all::add);
        state.entries().stream().filter(e -> !isFirst(state, e)).forEach(all::add);
        if (state.network() != null) {
            all.add(state.network());
        }
        final List<FirmwareStatePayload.Entry> out = new ArrayList<>();
        all.stream().filter(FirmwareStatePayload.Entry::bootable).forEach(out::add);
        all.stream().filter(e -> !e.bootable()).forEach(out::add);
        return List.copyOf(out);
    }

    /** Where that device is among {@code rows}, by what it is rather than by what it holds now; -1 for gone. */
    static int indexOf(final List<FirmwareStatePayload.Entry> rows, final FirmwareStatePayload.Entry entry) {
        for (int i = 0; i < rows.size(); i++) {
            final FirmwareStatePayload.Entry e = rows.get(i);
            if (e.kind() == entry.kind() && e.ref() == entry.ref() && e.bay() == entry.bay()
                    && e.partition() == entry.partition()) {
                return i;
            }
        }
        return -1;
    }

    private static boolean isFirst(final FirmwareStatePayload state, final FirmwareStatePayload.Entry e) {
        return e.kind() == FirmwareStatePayload.KIND_DISK && e.ref() == state.bootSlot();
    }
}
