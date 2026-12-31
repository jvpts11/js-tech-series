/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.HostMemory;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.program.StorePayloads;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.ProgramSpec;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.Util;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/** What the Droidix Store last said it serves each PC, asked for again while its window or a search looks at it. */
public final class DroidixStore {

    private final IHostAddress host;
    @Nullable
    private StorePayloads.Listing listing;
    private long askedAt;

    private static final long EVERY_MS = 10_000L;
    private static final Map<IHostAddress, DroidixStore> KNOWN = HostMemory.ofAll();

    private DroidixStore(final IHostAddress host) {
        this.host = host;
    }

    /** The Store as the PC at {@code host} sees it. */
    static DroidixStore at(final IHostAddress host) {
        return KNOWN.computeIfAbsent(host, DroidixStore::new);
    }

    /** The Mirror said what it serves a machine; only a PC whose Store was looked at keeps it. */
    public static void accept(final StorePayloads.Listing payload) {
        final DroidixStore store = KNOWN.get(payload.host());
        if (store != null) {
            store.listing = payload;
        }
    }

    /** The program a row gets, by the name it is got by. */
    static ResourceLocation idOf(final String command) {
        for (final ProgramSpec spec : OsRegistry.programs()) {
            if (spec.commandName().equals(command)) {
                return spec.id();
            }
        }
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "generic");
    }

    /** What it serves, or null before it answered. */
    @Nullable
    StorePayloads.Listing listing() {
        final long now = Util.getMillis();
        if (this.askedAt == 0 || now - this.askedAt >= EVERY_MS) {
            this.askedAt = now;
            PacketDistributor.sendToServer(new StorePayloads.Ask(this.host));
        }
        return this.listing;
    }

    /** What it serves that is not here yet, by name. */
    List<StorePayloads.Row> served() {
        final StorePayloads.Listing now = this.listing();
        return now == null ? List.of() : now.rows().stream().sorted(Comparator.comparing(
                (StorePayloads.Row row) -> row.name().toLowerCase(Locale.ROOT))).toList();
    }

    /** What it serves that goes the best by {@code words} and is not on the PC; null for nothing. */
    @Nullable
    StorePayloads.Row bestFor(final String words) {
        final String wanted = words.strip().toLowerCase(Locale.ROOT);
        return this.served().stream().filter(row -> !row.installed()
                        && row.name().toLowerCase(Locale.ROOT).contains(wanted))
                .min(Comparator.comparing((StorePayloads.Row row) ->
                        !row.name().toLowerCase(Locale.ROOT).startsWith(wanted))).orElse(null);
    }
}
