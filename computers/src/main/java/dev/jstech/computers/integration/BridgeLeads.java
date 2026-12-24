/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.integration;

import dev.jstech.core.uuid.NetworkUuid;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

/**
 * Which bridge speaks for one of our networks to one network of another mod's, when several join the same two: the
 * first to say so, for as long as it goes on saying it every tick, and the next once it stops. Two that both lent the
 * same storage had everything in it counted twice, and a job made twice.
 *
 * <p>Asked on the server's thread alone. Neither the other mod's network nor the bridge is kept alive by it, since both
 * reach their level.
 */
public final class BridgeLeads {

    /* How long a bridge leads without saying so again, in ticks. */
    private static final long STANDS_FOR = 1L;
    private static final List<Lead> LEADS = new ArrayList<>();

    private BridgeLeads() {
    }

    /**
     * Whether {@code bridge} speaks at {@code now} for our {@code network} to the other mod's network {@code grid},
     * said by every bridge at work each tick. The other mod's network and the bridge are told apart as the objects
     * they are.
     */
    public static boolean leads(final NetworkUuid network, final Object grid, final Object bridge, final long now) {
        // A lead said later than now is of another world, whose clock ran ahead of this one's.
        LEADS.removeIf(lead -> lead.grid().get() == null || lead.bridge().get() == null
                || now - lead.said() > STANDS_FOR || lead.said() > now);
        for (int i = 0; i < LEADS.size(); i++) {
            final Lead lead = LEADS.get(i);
            if (lead.network().equals(network) && lead.grid().get() == grid) {
                if (lead.bridge().get() != bridge) {
                    return false;
                }
                LEADS.set(i, new Lead(network, lead.grid(), lead.bridge(), now));
                return true;
            }
        }
        LEADS.add(new Lead(network, new WeakReference<>(grid), new WeakReference<>(bridge), now));
        return true;
    }

    /** The bridge that speaks for one of our networks to one of another mod's, and when it last said so. */
    private record Lead(NetworkUuid network, WeakReference<Object> grid, WeakReference<Object> bridge, long said) {
    }
}
