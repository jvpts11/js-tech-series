/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

/**
 * A computer's {@link Firewall} as its system keeps it on its disk, as the rules files of a real one are. A system
 * saved before firewalls reads as {@link Firewall#OPEN}; a word it does not know leaves the rule out.
 */
public final class FirewallTags {

    private static final String KEY = "Firewall";
    private static final String ON = "On";
    private static final String INBOUND = "In";
    private static final String OUTBOUND = "Out";
    private static final String RULES = "Rules";
    private static final String NAME = "Name";
    private static final String DIRECTION = "Way";
    private static final String PROTOCOL = "Proto";
    private static final String PORT = "Port";
    private static final String ACTION = "Action";
    private static final String PROFILE = "Profile";
    private static final String RULE_ON = "On";
    private static final String ANY = "any";

    private FirewallTags() {
    }

    /** Writes {@code firewall} into {@code tag}; one as a system comes writes nothing. */
    public static void save(final Firewall firewall, final CompoundTag tag) {
        if (firewall.equals(Firewall.OPEN)) {
            return;
        }
        final CompoundTag held = new CompoundTag();
        held.putBoolean(ON, firewall.on());
        held.putString(INBOUND, firewall.inbound().id());
        held.putString(OUTBOUND, firewall.outbound().id());
        final ListTag rules = new ListTag();
        for (final Firewall.Rule rule : firewall.rules()) {
            final CompoundTag one = new CompoundTag();
            one.putString(NAME, rule.name());
            one.putString(DIRECTION, rule.direction().id());
            one.putString(PROTOCOL, rule.protocol() == null ? ANY : rule.protocol().id());
            one.putInt(PORT, rule.port());
            one.putString(ACTION, rule.action().id());
            one.putString(PROFILE, rule.profile().id());
            one.putBoolean(RULE_ON, rule.on());
            rules.add(one);
        }
        held.put(RULES, rules);
        tag.put(KEY, held);
    }

    /** The firewall written in {@code tag}, or the one a system comes with when none is. */
    public static Firewall load(final CompoundTag tag) {
        if (!tag.contains(KEY)) {
            return Firewall.OPEN;
        }
        final CompoundTag held = tag.getCompound(KEY);
        final List<Firewall.Rule> rules = new ArrayList<>();
        for (final Tag entry : held.getList(RULES, Tag.TAG_COMPOUND)) {
            final CompoundTag one = (CompoundTag) entry;
            final String protocol = one.getString(PROTOCOL);
            final Firewall.Direction direction = Firewall.Direction.byId(one.getString(DIRECTION)).orElse(null);
            final Firewall.Action action = Firewall.Action.byId(one.getString(ACTION)).orElse(null);
            final Firewall.Profile profile = Firewall.Profile.byId(one.getString(PROFILE)).orElse(null);
            if (direction == null || action == null || profile == null) {
                continue;
            }
            rules.add(new Firewall.Rule(Firewall.name(one.getString(NAME)), direction,
                    ANY.equals(protocol) ? null : PortProtocol.byId(protocol).orElse(null),
                    Math.max(0, Math.min(PortForward.LAST_PORT, one.getInt(PORT))), action, profile,
                    one.getBoolean(RULE_ON)));
        }
        return new Firewall(held.getBoolean(ON), Firewall.Action.byId(held.getString(INBOUND))
                .orElse(Firewall.Action.ALLOW), Firewall.Action.byId(held.getString(OUTBOUND))
                .orElse(Firewall.Action.ALLOW), rules);
    }
}
