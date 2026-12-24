/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.persistence;

import dev.jstech.core.log.CoreLogs;
import dev.jstech.core.util.Loaded;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

/**
 * The identities of the things one block entity holds, kept in the world's {@link IdentityLedger}: what comes in is
 * written down, what leaves is struck out, and a thing that turns out to be a copy of one elsewhere becomes a thing of
 * its own before anything reads it.
 *
 * <p>The block entity calls {@link #tick} at the start of its server tick, before it reads what it holds, tells it
 * when what it holds {@link #changed}, and passes on its unloading and its removal. The one written down is the one
 * that keeps its identity. When its block is loaded it is asked whether it still has it; when its chunk is not, it is
 * taken at the book's word, since a chunk is never loaded to ask, and a thing taken for a copy by mistake has lost
 * nothing.
 *
 * @param <B> the block entity
 */
@ApiStatus.Experimental
public final class HeldIdentities<B extends BlockEntity & IIdentityHolder> {

    private final B block;
    /* What the book has written down as held here, by this block. */
    private Set<Identity> written = Set.of();
    private boolean changed = true;
    private boolean unloading;
    private int wait;

    private static final Logger LOGGER = CoreLogs.SAVES.logger();
    /* How often it looks again with nothing told, for an identity given to a thing while it was in its place. */
    private static final int LOOK_EVERY = 100;
    private static final int SPREAD = 31;

    public HeldIdentities(final B block) {
        this.block = block;
    }

    /** What the block holds changed, or may have. */
    public void changed() {
        this.changed = true;
    }

    /** At the start of the block's server tick: settles what it holds when that changed, and now and then besides. */
    public void tick(final ServerLevel level) {
        if (this.changed || --this.wait <= 0) {
            settle(level);
        }
    }

    /** The block's chunk is unloading: what it holds stays written down, less what has left it since it last looked. */
    public void unloading() {
        if (this.changed && this.block.getLevel() instanceof ServerLevel level) {
            strikeOutGone(level, carriedNow());
        }
        this.unloading = true;
    }

    /** The block is gone: unless its chunk was unloading, nothing is held here any more. */
    public void removed() {
        if (!this.unloading && this.block.getLevel() instanceof ServerLevel level) {
            // Written down or not yet: what was in it goes with whoever takes it.
            final Set<Identity> leaving = carriedNow();
            leaving.addAll(this.written);
            this.written = leaving;
            strikeOutGone(level, Set.of());
            this.changed = true;
        }
        this.unloading = false;
    }

    private void settle(final ServerLevel level) {
        this.changed = false;
        // Spread out, so a base loaded all at once does not look all at once ever after.
        this.wait = LOOK_EVERY + (this.block.getBlockPos().hashCode() & SPREAD);
        // One that rides in a moving structure's own world is not where the book would say it is.
        if (Loaded.blockEntity(level, this.block.getBlockPos()) != this.block) {
            return;
        }
        final IdentityLedger ledger = IdentityLedger.get(level.getServer());
        final GlobalPos here = GlobalPos.of(level.dimension(), this.block.getBlockPos().immutable());
        final Map<Integer, IIdentified> things = this.block.identified();
        final Map<Identity, Integer> now = new HashMap<>();
        for (final Map.Entry<Integer, IIdentified> entry : things.entrySet()) {
            final int place = entry.getKey();
            final IIdentified thing = entry.getValue();
            if (thing.identities().stream().anyMatch(each -> isElsewhere(level, ledger, here, things, now, each,
                    place))) {
                final List<Identity> was = thing.identities();
                thing.becomeItsOwn();
                LOGGER.info("What stands in place {} of {} was a copy of another: {} is now {}", place, here, was,
                        thing.identities());
            }
            for (final Identity identity : thing.identities()) {
                now.put(identity, place);
                ledger.hold(identity, new IdentityLedger.Holder(here, place));
            }
        }
        strikeOutGone(level, now.keySet());
        this.written = Set.copyOf(now.keySet());
    }

    /* Whether the thing with {@code identity} is in another place, of this block or of another. */
    private static boolean isElsewhere(final ServerLevel level, final IdentityLedger ledger, final GlobalPos here,
                                       final Map<Integer, IIdentified> things, final Map<Identity, Integer> now,
                                       final Identity identity, final int place) {
        final Integer before = now.get(identity);
        if (before != null && before != place) {
            return true;
        }
        final IdentityLedger.Holder holder = ledger.holderOf(identity);
        if (holder == null) {
            return false;
        }
        if (holder.block().equals(here)) {
            return holder.place() != place && carries(things.get(holder.place()), identity);
        }
        final ServerLevel there = level.getServer().getLevel(holder.block().dimension());
        if (there == null) {
            return false;
        }
        return !Loaded.at(there, holder.block().pos())
                || Loaded.blockEntity(there, holder.block().pos()) instanceof IIdentityHolder other
                && carries(other.identified().get(holder.place()), identity);
    }

    private static boolean carries(final @Nullable IIdentified thing, final Identity identity) {
        return thing != null && thing.identities().contains(identity);
    }

    private Set<Identity> carriedNow() {
        final Set<Identity> now = new HashSet<>();
        this.block.identified().values().forEach(thing -> now.addAll(thing.identities()));
        return now;
    }

    /* Strikes out what was written down as held here and is not among {@code still}. */
    private void strikeOutGone(final ServerLevel level, final Set<Identity> still) {
        final GlobalPos here = GlobalPos.of(level.dimension(), this.block.getBlockPos().immutable());
        IdentityLedger ledger = null;
        for (final Identity identity : this.written) {
            if (!still.contains(identity)) {
                ledger = ledger == null ? IdentityLedger.get(level.getServer()) : ledger;
                ledger.letGo(identity, here);
            }
        }
        this.written = Set.copyOf(still);
    }
}
