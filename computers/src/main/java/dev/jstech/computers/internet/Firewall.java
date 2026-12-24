/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet;

import dev.jstech.core.id.IStableName;
import dev.jstech.core.id.StableNames;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Optional;

/**
 * A computer's firewall (computers/docs/design/internet.md): simple allow and block by port, since IPv6 addresses are
 * global and a computer's own firewall is what decides who reaches it. Each system writes it its own way (the Frames
 * Firewall, nftables, pf), and all of them keep it as this: the rules, read top to bottom, the first that matches a
 * packet deciding it, and for each way a policy for what no rule matches.
 *
 * @param on        whether the firewall is on; off, it lets everything through
 * @param inbound   what happens to a packet coming in that no rule matches
 * @param outbound  what happens to a packet going out that no rule matches
 * @param rules     the rules, the first that matches deciding
 */
public record Firewall(boolean on, Action inbound, Action outbound, List<Rule> rules) {

    /** The most rules one firewall holds. */
    public static final int MOST_RULES = 64;
    /** The longest name a rule is given. */
    public static final int MOST_NAME = 40;
    /** A firewall as a system comes: on, letting everything through, with no rules yet. */
    public static final Firewall OPEN = new Firewall(true, Action.ALLOW, Action.ALLOW, List.of());

    public Firewall {
        Objects.requireNonNull(inbound, "inbound");
        Objects.requireNonNull(outbound, "outbound");
        rules = List.copyOf(rules.size() > MOST_RULES ? rules.subList(0, MOST_RULES) : rules);
    }

    /** Which way a packet goes. */
    public enum Direction implements IStableName {
        IN("in"),
        OUT("out");

        private final String id;

        private static final StableNames<Direction> NAMES = StableNames.of(Direction.class);

        Direction(final String id) {
            this.id = id;
        }

        /** The word it is saved and typed by. */
        public String id() {
            return id;
        }

        @Override
        public String serializedName() {
            return id;
        }

        /** The way {@code typed} names, in any letters. */
        public static Optional<Direction> byId(final String typed) {
            return Optional.ofNullable(NAMES.find(lower(typed)));
        }
    }

    /** What a rule or a policy does with a packet. */
    public enum Action implements IStableName {
        ALLOW("allow"),
        BLOCK("block");

        private final String id;

        private static final StableNames<Action> NAMES = StableNames.of(Action.class);

        Action(final String id) {
            this.id = id;
        }

        /** The word it is saved and typed by. */
        public String id() {
            return id;
        }

        @Override
        public String serializedName() {
            return id;
        }

        /** The action {@code typed} names, in any letters. */
        public static Optional<Action> byId(final String typed) {
            return Optional.ofNullable(NAMES.find(lower(typed)));
        }
    }

    /**
     * Whom a rule is for, as the Frames Firewall calls it: everyone, the computers of this network (private), or those
     * of the networks it is federated with (public).
     */
    public enum Profile implements IStableName {
        ALL("all"),
        PRIVATE("private"),
        PUBLIC("public");

        private final String id;

        private static final StableNames<Profile> NAMES = StableNames.of(Profile.class);

        Profile(final String id) {
            this.id = id;
        }

        /** The word it is saved and typed by. */
        public String id() {
            return id;
        }

        @Override
        public String serializedName() {
            return id;
        }

        /** Whether a rule for this profile is for a packet from this network ({@code own}) or another. */
        public boolean covers(final boolean own) {
            return this == ALL || (this == PRIVATE) == own;
        }

        /** The profile {@code typed} names, in any letters. */
        public static Optional<Profile> byId(final String typed) {
            return Optional.ofNullable(NAMES.find(lower(typed)));
        }
    }

    /**
     * A rule of the firewall.
     *
     * @param name      what the player calls it ("Shop site (HTTP)")
     * @param direction the way the packets it is for go
     * @param protocol  their protocol, or null for both
     * @param port      their port at this computer: where they arrive, or where they go out to; 0 for every port
     * @param action    what it does with them
     * @param profile   whom it is for
     * @param on        whether it is in force
     */
    public record Rule(String name, Direction direction, PortProtocol protocol, int port, Action action,
                       Profile profile, boolean on) {

        public Rule {
            Objects.requireNonNull(name, "name");
            Objects.requireNonNull(direction, "direction");
            Objects.requireNonNull(action, "action");
            Objects.requireNonNull(profile, "profile");
        }

        /** Whether it is for a packet going {@code way}, by {@code by} to {@code to}, from this network or not. */
        public boolean matches(final Direction way, final PortProtocol by, final int to, final boolean own) {
            return on && direction == way && (protocol == null || protocol == by) && (port == 0 || port == to)
                    && profile.covers(own);
        }

        /** The same rule turned on or off. */
        public Rule turned(final boolean now) {
            return new Rule(name, direction, protocol, port, action, profile, now);
        }
    }

    /**
     * Whether a packet going {@code way} by {@code protocol} on {@code port}, from or to this network ({@code own}) or
     * another, gets through: the first rule that matches decides it, else the policy for its way does.
     */
    public boolean allows(final Direction way, final PortProtocol protocol, final int port, final boolean own) {
        if (!on) {
            return true;
        }
        for (final Rule rule : rules) {
            if (rule.matches(way, protocol, port, own)) {
                return rule.action() == Action.ALLOW;
            }
        }
        return (way == Direction.IN ? inbound : outbound) == Action.ALLOW;
    }

    /** Whether {@code more} rules still fit in it; whoever adds one asks first, to say so when it does not. */
    public boolean hasRoomFor(final int more) {
        return rules.size() + more <= MOST_RULES;
    }

    /**
     * This firewall with {@code rule} put in place of the one at {@code index}, or after the rest when it is -1; the
     * same as it was when it has no room for one more.
     */
    public Firewall with(final int index, final Rule rule) {
        final List<Rule> out = new ArrayList<>(rules);
        if (index >= 0 && index < out.size()) {
            out.set(index, rule);
        } else if (out.size() < MOST_RULES) {
            out.add(rule);
        }
        return new Firewall(on, inbound, outbound, out);
    }

    /** This firewall with {@code rule} put first, as a rule inserted at the top of a chain is. */
    public Firewall withFirst(final Rule rule) {
        final List<Rule> out = new ArrayList<>();
        out.add(rule);
        out.addAll(rules);
        return new Firewall(on, inbound, outbound, out.size() > MOST_RULES ? out.subList(0, MOST_RULES) : out);
    }

    /** This firewall without the rule at {@code index}. */
    public Firewall without(final int index) {
        if (index < 0 || index >= rules.size()) {
            return this;
        }
        final List<Rule> out = new ArrayList<>(rules);
        out.remove(index);
        return new Firewall(on, inbound, outbound, out);
    }

    /** This firewall with no rule for the way {@code way}, its policy for it kept. */
    public Firewall flushed(final Direction way) {
        final List<Rule> out = new ArrayList<>();
        for (final Rule rule : rules) {
            if (rule.direction() != way) {
                out.add(rule);
            }
        }
        return new Firewall(on, inbound, outbound, out);
    }

    /** This firewall with its policy for {@code way} set to {@code policy}. */
    public Firewall withPolicy(final Direction way, final Action policy) {
        return way == Direction.IN ? new Firewall(on, policy, outbound, rules)
                : new Firewall(on, inbound, policy, rules);
    }

    /** This firewall turned on or off, its rules kept. */
    public Firewall turned(final boolean now) {
        return new Firewall(now, inbound, outbound, rules);
    }

    /** The rules for the way {@code way}, in their order. */
    public List<Rule> rules(final Direction way) {
        final List<Rule> out = new ArrayList<>();
        for (final Rule rule : rules) {
            if (rule.direction() == way) {
                out.add(rule);
            }
        }
        return out;
    }

    /** A rule's name as the firewall keeps it: no spaces round it, at most {@link #MOST_NAME} characters. */
    public static String name(final String typed) {
        final String plain = typed.strip();
        return plain.length() > MOST_NAME ? plain.substring(0, MOST_NAME) : plain;
    }

    /** A protocol word as the rules write it: tcp, udp, or any for both. */
    public static String protocolWord(final PortProtocol protocol) {
        return protocol == null ? "any" : protocol.id().toLowerCase(Locale.ROOT);
    }

    /* A word typed in any letters, as the names are kept. */
    private static String lower(final String typed) {
        return typed == null ? null : typed.toLowerCase(Locale.ROOT);
    }
}
