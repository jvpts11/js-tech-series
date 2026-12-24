/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.rack;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Who borrows what from a rack's CXL pools (computers/docs/design/servers-and-racks.md): the Memory Pool's modules and
 * the Accelerator Pool's cards, lent over the CXL Switch to the servers of the same rack, and nothing without the
 * switch. Each server's pinned reserve is lent first, rack row by rack row; then each server short of memory borrows
 * modules until its memory, its own and the pooled, holds what it uses with room to spare, and each server whose work
 * asks for graphics borrows the cards it asks for. What a server no longer needs goes back; what it still needs it
 * keeps, so a loan does not jump from module to module, nor from server to server, while the demand holds: only a
 * pinned reserve takes it. Pure: no game types.
 */
public final class CxlLending {

    /** The share of its memory a server fills before it borrows more: past it, it is short. */
    public static final double SHORT_AT = 0.9;

    private CxlLending() {
    }

    /**
     * A server of the rack that may borrow.
     *
     * @param slot         its rack row, which orders the servers and names its loans
     * @param ownMb        its own memory, in megabytes
     * @param usedMb       what its memory ledger spends, in megabytes
     * @param wantsCards   how many graphics cards its work asks for beyond its own
     * @param reserveMb    the memory the player pinned for it, lent whatever its demand
     * @param reserveCards the cards the player pinned for it
     */
    public record Borrower(int slot, long ownMb, long usedMb, int wantsCards, long reserveMb, int reserveCards) {
    }

    /**
     * What is lent: for each borrowing server's row, the pool modules it holds and the pool cards it holds, by their
     * places in their pools.
     */
    public record Loans(Map<Integer, List<Integer>> modules, Map<Integer, List<Integer>> cards) {

        /** Nothing lent. */
        public static final Loans NONE = new Loans(Map.of(), Map.of());

        public Loans {
            modules = Map.copyOf(modules);
            cards = Map.copyOf(cards);
        }

        /** The pool modules the server at {@code slot} holds. */
        public List<Integer> modulesOf(final int slot) {
            return modules.getOrDefault(slot, List.of());
        }

        /** The pool cards the server at {@code slot} holds. */
        public List<Integer> cardsOf(final int slot) {
            return cards.getOrDefault(slot, List.of());
        }

        /** The row of the server holding module {@code module}, or -1 while it is in the pool. */
        public int borrowerOfModule(final int module) {
            return holderOf(modules, module);
        }

        /** The row of the server holding card {@code card}, or -1 while it is in the pool. */
        public int borrowerOfCard(final int card) {
            return holderOf(cards, card);
        }

        private static int holderOf(final Map<Integer, List<Integer>> held, final int place) {
            for (final Map.Entry<Integer, List<Integer>> entry : held.entrySet()) {
                if (entry.getValue().contains(place)) {
                    return entry.getKey();
                }
            }
            return -1;
        }
    }

    /**
     * The loans now, among {@code servers} in row order, of the pool's modules of {@code moduleMb} megabytes each (an
     * empty place 0) and of its {@code cards} cards, keeping {@code before}'s where they are still needed.
     */
    public static Loans lend(final boolean switchPresent, final List<Borrower> servers, final long[] moduleMb,
                             final int cards, final Loans before) {
        if (!switchPresent || servers.isEmpty()) {
            return Loans.NONE;
        }
        final Set<Integer> freeModules = new LinkedHashSet<>();
        for (int m = 0; m < moduleMb.length; m++) {
            if (moduleMb[m] > 0) {
                freeModules.add(m);
            }
        }
        final Set<Integer> freeCards = new LinkedHashSet<>();
        for (int c = 0; c < cards; c++) {
            freeCards.add(c);
        }
        final Map<Integer, List<Integer>> modules = new HashMap<>();
        final Map<Integer, List<Integer>> lentCards = new HashMap<>();
        /*
         * The pinned reserves first, then the demand beyond them. In each, every server keeps what it still needs of
         * what it held before any takes more, so a server higher up the rack never takes what a lower one runs on.
         */
        for (final boolean reservesOnly : new boolean[] {true, false}) {
            for (final boolean keeping : new boolean[] {true, false}) {
                for (final Borrower server : servers) {
                    final long memory = reservesOnly ? server.reserveMb()
                            : Math.max(server.reserveMb(), memoryNeed(server));
                    final int wanted = reservesOnly ? server.reserveCards()
                            : Math.max(server.reserveCards(), server.wantsCards());
                    takeModules(modules.computeIfAbsent(server.slot(), s -> new ArrayList<>()), keeping
                            ? before.modulesOf(server.slot()) : unheldFirst(freeModules, before.modules()),
                            freeModules, moduleMb, memory);
                    takeCards(lentCards.computeIfAbsent(server.slot(), s -> new ArrayList<>()), keeping
                            ? before.cardsOf(server.slot()) : unheldFirst(freeCards, before.cards()),
                            freeCards, wanted);
                }
            }
        }
        modules.values().removeIf(List::isEmpty);
        lentCards.values().removeIf(List::isEmpty);
        return new Loans(modules, lentCards);
    }

    /** The pooled memory a server needs: what makes its own and the pooled hold what it uses, short at 90%. */
    public static long memoryNeed(final Borrower server) {
        if (server.usedMb() <= server.ownMb() * SHORT_AT) {
            return 0L;
        }
        return Math.max(0L, (long) Math.ceil(server.usedMb() / SHORT_AT) - server.ownMb());
    }

    /*
     * What is free, in pool order, what a server held {@code before} last: a new reserve takes what nobody was running
     * on while there is any.
     */
    private static List<Integer> unheldFirst(final Set<Integer> free, final Map<Integer, List<Integer>> before) {
        final Set<Integer> held = new HashSet<>();
        before.values().forEach(held::addAll);
        final List<Integer> out = new ArrayList<>(free);
        out.sort(Comparator.comparing(held::contains));
        return out;
    }

    /* Modules into {@code held} until they sum {@code memory}, those of {@code from} that are free, in its order. */
    private static void takeModules(final List<Integer> held, final List<Integer> from, final Set<Integer> free,
                                    final long[] moduleMb, final long memory) {
        long sum = 0L;
        for (final int m : held) {
            sum += moduleMb[m];
        }
        for (final int m : from) {
            if (sum >= memory) {
                return;
            }
            if (free.remove(m)) {
                held.add(m);
                sum += moduleMb[m];
            }
        }
    }

    /* Cards into {@code held} until it holds {@code wanted}, those of {@code from} that are free, in its order. */
    private static void takeCards(final List<Integer> held, final List<Integer> from, final Set<Integer> free,
                                  final int wanted) {
        for (final int c : from) {
            if (held.size() >= wanted) {
                return;
            }
            if (free.remove(c)) {
                held.add(c);
            }
        }
    }
}
