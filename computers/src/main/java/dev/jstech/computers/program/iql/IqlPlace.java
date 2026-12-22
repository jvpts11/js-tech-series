/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql;

import java.util.Locale;
import java.util.Objects;

/**
 * A network a request reaches beyond its own (computers/docs/design/operations.md, "Between networks"): one it is
 * federated with, by name ({@code NETWORK 'Base B'}), the first federated one that holds what is asked
 * ({@code ANY NETWORK}), or another mod's network joined to this one ({@code AE2}, {@code RS}, {@code CREATE}), through
 * the block called {@code via} where more than one joins it. A SEND to Create packs for the address after
 * {@code ADDRESS}, as Create's packages carry one. Pure: no part of the game.
 *
 * @param kind    which kind of network
 * @param name    the federated network's name, for {@link Kind#NETWORK}; empty otherwise
 * @param via     the joining block's name, empty for whichever joins it
 * @param address the address Create's packages are packed for, for {@link Kind#CREATE}; empty for none
 */
public record IqlPlace(Kind kind, String name, String via, String address) {

    /** No place beyond the network itself. */
    public static final IqlPlace NONE = new IqlPlace(Kind.NONE, "", "");

    public IqlPlace {
        Objects.requireNonNull(kind, "kind must not be null");
        name = name == null ? "" : name;
        via = via == null ? "" : via;
        address = address == null ? "" : address;
    }

    /** A place with no address for packages. */
    public IqlPlace(final Kind kind, final String name, final String via) {
        this(kind, name, via, "");
    }

    /** Whether it names a place beyond the network itself. */
    public boolean given() {
        return kind != Kind.NONE;
    }

    /** Whether it is one of the networks this one is federated with, named or the first that holds it. */
    public boolean federated() {
        return kind == Kind.NETWORK || kind == Kind.ANY_NETWORK;
    }

    /** Whether it is another mod's network. */
    public boolean foreign() {
        return kind == Kind.AE2 || kind == Kind.RS || kind == Kind.CREATE;
    }

    /** The kind of network a place may be. */
    public enum Kind {
        /** None given. */
        NONE,
        /** A federated network, by its name. */
        NETWORK,
        /** The first federated network that holds what is asked, in the order of the ports. */
        ANY_NETWORK,
        /** Applied Energistics 2's network. */
        AE2,
        /** Refined Storage's network. */
        RS,
        /** Create's logistics. */
        CREATE;

        /** The other mod's kind a word names ({@code AE2}, {@code RS}, {@code CREATE}), or null for none. */
        public static Kind foreignNamed(final String word) {
            return switch (word.toUpperCase(Locale.ROOT)) {
                case "AE2" -> AE2;
                case "RS" -> RS;
                case "CREATE" -> CREATE;
                default -> null;
            };
        }
    }
}
