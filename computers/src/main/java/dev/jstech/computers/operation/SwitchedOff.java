/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation;

import dev.jstech.core.uuid.NodeUuid;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

/**
 * The machines of a network that were on it and have been switched off since. A machine leaves the network's roster as
 * it goes off, so without this it would be gone from every list; it is told of as down for as long as it stands where
 * it did. Kept while the world runs, by the Mainframe.
 */
public final class SwitchedOff {

    private final Map<NodeUuid, Seen> seen = new LinkedHashMap<>();
    private List<Seen> off = List.of();

    /**
     * Takes in the machines on the network now. One that was and no longer is stays among those off while
     * {@code there} says it stands where it did, switched off, and is forgotten after.
     */
    public void now(final List<Seen> here, final Predicate<Seen> there) {
        final Set<NodeUuid> on = new HashSet<>();
        for (final Seen one : here) {
            on.add(one.node());
            this.seen.put(one.node(), one);
        }
        this.seen.values().removeIf(one -> !on.contains(one.node()) && !there.test(one));
        this.off = this.seen.values().stream().filter(one -> !on.contains(one.node())).toList();
    }

    /** Those that are off, in the order they were first seen. */
    public List<Seen> all() {
        return this.off;
    }

    /**
     * A machine as it was when it was last on the network.
     *
     * @param node        its node
     * @param pos         where it stands
     * @param kind        what it is, one of the node list's kinds
     * @param hostname    what the network calls it
     * @param description the name a player gave it, empty for none
     * @param address     its address
     * @param era         its era's id
     */
    public record Seen(NodeUuid node, long pos, int kind, String hostname, String description, String address,
                       String era) {
    }
}
