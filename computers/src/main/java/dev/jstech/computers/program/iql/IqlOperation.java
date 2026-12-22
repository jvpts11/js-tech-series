/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql;

import dev.jstech.core.jstechseries.operation.OperationPriority;

import java.util.Objects;

/**
 * A parsed IQL statement, the structured intent the server executes as a network Operation. Pure logic,
 * no Minecraft: the item stays a raw name string (resolved to a real item only when executed), so the
 * parser is unit-tested in plain Java. Optional parts use empty strings / {@code null} / sentinels rather
 * than {@code Optional} fields to keep the record flat; the accessors below say what is present.
 *
 * <p>{@code item} doubles as the schema object for read verbs ({@code QUERY items}). {@code where} is the
 * {@code WHERE} filter (which items are touched); {@code guard} is the {@code IF} guard (whether the
 * action runs at all). {@code orderBy} names a sort field with {@code orderByDescending} for its
 * direction, and {@code limit} caps the rows ({@link #NO_LIMIT} when uncapped). {@code priority} is the
 * scheduling level an action asks for ({@code PRIORITY HIGH}); the default when the clause is absent.
 * {@code update} is what an UPDATE's {@code SET} asks the card to do, and null for every other verb.
 * {@code pattern} is the name of the pattern a {@code CRAFT ... PATTERN 'name'} asks for the result of, when an item's
 * id alone cannot say which of its kinds is meant (an empty server and one built and given its firmware share one);
 * empty for every other statement, and {@code item} is empty with it.
 *
 * <p>{@code fromInventory} is an INSERT's {@code FROM INVENTORY}: it takes from what the player typing it carries, not
 * from a bus or a server, and {@code from} is empty with it. {@code toInventory} is a MOVE's {@code TO INVENTORY}: it
 * hands that player what this computer holds in its own storage, and {@code from} and {@code to} are empty with it.
 * Nothing goes from the network straight to a player: a SELECT brings it to the computer first.
 */
public record IqlOperation(IqlVerb verb,
                           long quantity,
                           String item,
                           String from,
                           String to,
                           IIqlCondition where,
                           IIqlCondition guard,
                           String orderBy,
                           boolean orderByDescending,
                           int limit,
                           OperationPriority priority,
                           IqlUpdate update,
                           String pattern,
                           boolean fromInventory,
                           boolean toInventory,
                           IqlOptions options) {

    /** Quantity sentinel for {@code ALL}. */
    public static final long ALL = -1L;

    /** Quantity sentinel for "not specified" (e.g. a bare {@code SELECT cobblestone} or a read). */
    public static final long NONE = 0L;

    /** Limit sentinel for "no cap". */
    public static final int NO_LIMIT = 0;

    /** Item wildcard for "any item", matching every item type (e.g. {@code MOVE * FROM A TO B}). */
    public static final String ANY_ITEM = "*";

    /** The word after FROM or TO that names the inventory of the player typing, written without quotes. */
    public static final String INVENTORY = "INVENTORY";

    /** Whether {@link #item} is the {@code *} wildcard (every item type) rather than a concrete item. */
    public boolean isAnyItem() {
        return ANY_ITEM.equals(item);
    }

    public IqlOperation {
        Objects.requireNonNull(verb, "verb must not be null");
        if (item == null) {
            item = "";
        }
        if (from == null) {
            from = "";
        }
        if (to == null) {
            to = "";
        }
        if (orderBy == null) {
            orderBy = "";
        }
        if (priority == null) {
            priority = OperationPriority.DEFAULT;
        }
        if (pattern == null) {
            pattern = "";
        }
        if (options == null) {
            options = IqlOptions.NONE;
        }
    }

    /** The same, saying nothing beyond what every request says ({@link IqlOptions#NONE}). */
    public IqlOperation(final IqlVerb verb, final long quantity, final String item, final String from, final String to,
                        final IIqlCondition where, final IIqlCondition guard, final String orderBy,
                        final boolean orderByDescending, final int limit, final OperationPriority priority,
                        final IqlUpdate update, final String pattern, final boolean fromInventory,
                        final boolean toInventory) {
        this(verb, quantity, item, from, to, where, guard, orderBy, orderByDescending, limit, priority, update,
                pattern, fromInventory, toInventory, IqlOptions.NONE);
    }

    /** A bare action: a verb, a quantity ({@link #ALL}/{@link #NONE} or a count), and an item. */
    public static IqlOperation action(final IqlVerb verb, final long quantity, final String item) {
        return new IqlOperation(verb, quantity, item, "", "", null, null, "", false, NO_LIMIT,
                OperationPriority.DEFAULT, null, "", false, false);
    }

    /** Whether it takes from, or hands to, the player typing it: only a prompt has one. */
    public boolean playersOwn() {
        return fromInventory || toInventory;
    }

    /** The same statement about {@code other}: what an item named as the game shows it becomes once found. */
    public IqlOperation withItem(final String other) {
        return new IqlOperation(verb, quantity, other, from, to, where, guard, orderBy, orderByDescending, limit,
                priority, update, pattern, fromInventory, toInventory, options);
    }

    /** The same statement taking from {@code other}: a server's name, or none for the whole network. */
    public IqlOperation withFrom(final String other) {
        return new IqlOperation(verb, quantity, item, other, to, where, guard, orderBy, orderByDescending, limit,
                priority, update, pattern, fromInventory, toInventory, options);
    }

    /** The same statement for {@code other} of its item. */
    public IqlOperation withQuantity(final long other) {
        return new IqlOperation(verb, other, item, from, to, where, guard, orderBy, orderByDescending, limit,
                priority, update, pattern, fromInventory, toInventory, options);
    }

    /** The same statement saying {@code other} beyond what every request says. */
    public IqlOperation withOptions(final IqlOptions other) {
        return new IqlOperation(verb, quantity, item, from, to, where, guard, orderBy, orderByDescending, limit,
                priority, update, pattern, fromInventory, toInventory, other);
    }

    /** The same statement as {@code other} verb, saying all else as it was: a step of a composed Operation. */
    public IqlOperation withVerb(final IqlVerb other) {
        return new IqlOperation(other, quantity, item, from, to, where, guard, orderBy, orderByDescending, limit,
                priority, update, pattern, fromInventory, toInventory, options);
    }

    /** Whether it asks for what a pattern of the network makes, by the pattern's name, rather than for an item. */
    public boolean byPattern() {
        return !pattern.isEmpty();
    }

    /** Whether this is an UPDATE, with what its {@code SET} asks for. */
    public boolean hasUpdate() {
        return update != null;
    }

    /** Whether the statement asked for a level other than the default. */
    public boolean hasPriority() {
        return priority != OperationPriority.DEFAULT;
    }

    public boolean hasFrom() {
        return !from.isEmpty();
    }

    public boolean hasTo() {
        return !to.isEmpty();
    }

    public boolean hasWhere() {
        return where != null;
    }

    public boolean hasGuard() {
        return guard != null;
    }

    public boolean hasOrderBy() {
        return !orderBy.isEmpty();
    }

    public boolean hasLimit() {
        return limit != NO_LIMIT;
    }
}
