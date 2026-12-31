/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql;

import dev.jstech.computers.program.iql.IqlLexer.Token;
import dev.jstech.computers.program.iql.IqlLexer.Type;
import dev.jstech.computers.workshop.UpdateAction;
import dev.jstech.core.jstechseries.operation.OperationPriority;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Parses IQL text into an {@link IqlOperation} intent. Pure logic (no Minecraft), so it is unit-tested
 * directly.
 *
 * <p>Three statement shapes, dispatched on the verb:
 * <ul>
 *   <li><b>action</b>: {@code VERB [qty] item [FROM loc] [TO loc] [WHERE cond] [IF cond]
 *       [ORDER BY field [ASC|DESC]] [LIMIT n] [PRIORITY level]}
 *       (SELECT/INSERT/DELETE/MOVE/DROP/CRAFT/COUNT/LOCK/UNLOCK), with the five-flow validation (see
 *       {@link #validateFlow}). {@code qty} is optional; when omitted it is {@link IqlOperation#NONE}.
 *       {@code level} is one of LOW, MEDIUM_LOW, MEDIUM, MEDIUM_HIGH, HIGH (or NORMAL for MEDIUM).</li>
 *   <li><b>query</b>: {@code (QUERY|SHOW) object [WHERE cond] [ORDER BY ...] [LIMIT n]}: a read that
 *       names a schema object instead of an item, and has no FROM/TO/IF.</li>
 *   <li><b>maintenance</b>: {@code (ANALYZE|VACUUM|REINDEX) [object]}.</li>
 *   <li><b>update</b>: {@code UPDATE [qty] item [FROM server] SET action [args] [WITH item ['kind']] [WHERE cond]
 *       [ORDER BY ...] [LIMIT n] [PRIORITY level]}, where the action is SMELT, ENCHANT [OFFER n], REPAIR,
 *       COMBINE or NAME 'text', and only a REPAIR or a COMBINE takes WITH (a COMBINE must). The kind tells one of
 *       that item from another by its enchantments or its name.</li>
 *   <li><b>cancel</b>: {@code CANCEL id} or {@code CANCEL * [WHERE cond] [LIMIT n]}, over the Operations in
 *       flight and the columns of the operations table.</li>
 * </ul>
 *
 * <p>The item of an action or an update may be written as the game shows it, in quotes ({@code "Oak Planks"}),
 * which the executor turns into the kind it names.
 *
 * <p>A parse error surfaces as an {@link IqlError}, whose reason is read in the player's language.
 * Percentage quantities ({@code 50%}) are not modelled yet and are rejected with a clear message.
 */
public final class IqlParser {

    private final List<Token> tokens;
    /* Whether this reads the action of a composed Operation, whose network after FROM is its FETCH's to check. */
    private final boolean step;
    private int pos;
    /* AI Slop's full name, which a bare ai_slop is read as: the item is the Computers' own, not the game's. */
    private static final String SLOP = "jsc:ai_slop";
    /* The requests that take items, which alone say what to do with held ones and spend a hold. */
    private static final Set<IqlVerb> TAKES_ITEMS = EnumSet.of(IqlVerb.SELECT, IqlVerb.MOVE, IqlVerb.DELETE,
            IqlVerb.DROP, IqlVerb.CRAFT, IqlVerb.SEND, IqlVerb.RECEIVE, IqlVerb.UPDATE);

    private IqlParser(final List<Token> tokens) {
        this(tokens, false);
    }

    private IqlParser(final List<Token> tokens, final boolean step) {
        this.tokens = tokens;
        this.step = step;
    }

    /**
     * Reads the action of one step of a composed Operation: a request as {@link #parse} reads it, its network after
     * FROM left for the step's FETCH, which brings what is missing from there.
     *
     * @throws IqlError when it is not a request, with what was expected
     */
    public static IqlOperation parseStep(final String statement) {
        final List<Token> lexed = IqlLexer.lex(statement);
        if (lexed.isEmpty()) {
            throw IqlError.of(IqlError.EMPTY_STATEMENT);
        }
        final IqlParser parser = new IqlParser(lexed, true);
        return parser.parseStatement();
    }

    public static IqlOperation parse(final String input) {
        if (input == null || input.isBlank()) {
            throw IqlError.of(IqlError.EMPTY_STATEMENT);
        }
        return new IqlParser(IqlLexer.lex(input)).parseStatement();
    }

    /**
     * Parses without throwing: a clean {@link IqlParseResult} the surfaces render as a diagnostic. The
     * result's position is the token the cursor reached when it failed, so a GUI can point at it.
     */
    public static IqlParseResult tryParse(final String input) {
        if (input == null || input.isBlank()) {
            return IqlParseResult.error(IqlError.EMPTY_STATEMENT.text(), IqlParseResult.NO_POSITION);
        }
        // A bus's settings are their own statement: SET BUS 'name' setting.
        if (IqlBusStatement.isSetBus(input)) {
            try {
                return IqlParseResult.okBus(IqlBusStatement.parse(input));
            } catch (final IllegalArgumentException e) {
                return IqlParseResult.error(reason(e), IqlParseResult.NO_POSITION);
            }
        }
        // And a Crafting Interface's or a Crafting Input Router's: SET INTERFACE 'name' setting, and the like.
        if (IqlCraftingStatement.isCrafting(input)) {
            try {
                return IqlParseResult.okCrafting(IqlCraftingStatement.parse(input));
            } catch (final IllegalArgumentException e) {
                return IqlParseResult.error(reason(e), IqlParseResult.NO_POSITION);
            }
        }
        // So is a Redstone Interface's mode: SET REDSTONE 'name' IN, or OUT and a strength.
        if (IqlRedstoneStatement.isSetRedstone(input)) {
            try {
                return IqlParseResult.okRedstone(IqlRedstoneStatement.parse(input));
            } catch (final IllegalArgumentException e) {
                return IqlParseResult.error(reason(e), IqlParseResult.NO_POSITION);
            }
        }
        // And a request of another mod's kind of Operation: RUN mod:kind ON 'machine' WITH field = value.
        if (IqlRunStatement.isRun(input)) {
            try {
                return IqlParseResult.okRun(IqlRunStatement.parse(input));
            } catch (final IllegalArgumentException e) {
                return IqlParseResult.error(reason(e), IqlParseResult.NO_POSITION);
            }
        }
        // The AI's statements: SAMPLE, TRAIN, INFER, LOAD and UNLOAD, each with clauses of its own.
        if (IqlAiStatement.isAi(input)) {
            try {
                return IqlParseResult.okAi(IqlAiStatement.parse(input));
            } catch (final IllegalArgumentException e) {
                return IqlParseResult.error(reason(e), IqlParseResult.NO_POSITION);
            }
        }
        // The power of the racks' bays, a table's column rather than an item: UPDATE power SET on = no WHERE ...
        if (IqlPowerStatement.isPowerUpdate(input)) {
            try {
                return IqlParseResult.okPower(IqlPowerStatement.parse(input));
            } catch (final IllegalArgumentException e) {
                return IqlParseResult.error(reason(e), IqlParseResult.NO_POSITION);
            }
        }
        // The blocks for other mods: a Rotational Interface, the trains and schedules, an uplink, an order from Create.
        if (IqlDeviceStatement.isDevice(input)) {
            try {
                return IqlParseResult.okDevice(IqlDeviceStatement.parse(input));
            } catch (final IllegalArgumentException e) {
                return IqlParseResult.error(reason(e), IqlParseResult.NO_POSITION);
            }
        }
        // What this network keeps, sent to a network it is federated with: MOVE ALL TO NETWORK 'name'.
        if (IqlFederatedMove.isFederatedMove(input)) {
            try {
                return IqlParseResult.okFederated(IqlFederatedMove.parse(input));
            } catch (final IllegalArgumentException e) {
                return IqlParseResult.error(reason(e), IqlParseResult.NO_POSITION);
            }
        }
        // The speed a Create Rotation Speed Controller aims at: UPDATE create_kinetics SET target_speed = 64 WHERE ...
        if (IqlKineticsStatement.isKineticsUpdate(input)) {
            try {
                return IqlParseResult.okKinetics(IqlKineticsStatement.parse(input));
            } catch (final IllegalArgumentException e) {
                return IqlParseResult.error(reason(e), IqlParseResult.NO_POSITION);
            }
        }
        /*
         * Layer 2 first: CREATE/DROP/EXEC of a saved object. tryParse returns null (and we fall through)
         * for an ordinary action; it throws only when the text *is* a malformed definition.
         */
        try {
            final IqlDefinition definition = IqlDefinitionParser.tryParse(input);
            if (definition != null) {
                return IqlParseResult.okDefinition(definition);
            }
        } catch (final IllegalArgumentException e) {
            return IqlParseResult.error(reason(e), IqlParseResult.NO_POSITION);
        }
        // An Operation's life, the storage's upkeep, CHECK CRAFT and a composed Operation, each worded its own way.
        try {
            final IIqlRequest request = IIqlRequest.read(input);
            if (request != null) {
                return IqlParseResult.okRequest(request);
            }
        } catch (final IllegalArgumentException e) {
            return IqlParseResult.error(reason(e), IqlParseResult.NO_POSITION);
        }
        final IqlParser parser = new IqlParser(IqlLexer.lex(input));
        try {
            return IqlParseResult.ok(parser.parseStatement());
        } catch (final IllegalArgumentException e) {
            return IqlParseResult.error(reason(e), parser.errorPosition());
        }
    }

    /* Every refusal of the language's own is an IqlError; anything else that slipped through says what it said. */
    private static Text reason(final IllegalArgumentException refused) {
        return refused instanceof IqlError error ? error.text() : Text.literal(String.valueOf(refused.getMessage()));
    }

    /** The token the cursor reached, clamped to the last token, for error reporting. */
    private int errorPosition() {
        if (tokens.isEmpty()) {
            return IqlParseResult.NO_POSITION;
        }
        return Math.min(pos, tokens.size() - 1);
    }

    private IqlOperation parseStatement() {
        final Token verbToken = expect(Type.WORD, IqlError.A_VERB);
        final IqlVerb verb = IqlVerb.fromKeyword(verbToken.text())
                // The engines that explain read the word before a statement comes here: this one has none of it.
                .orElseThrow(() -> verbToken.text().equalsIgnoreCase("EXPLAIN") ? IqlError.of(IqlError.NO_EXPLAIN)
                        : IqlError.of(IqlError.UNKNOWN_VERB, verbToken.text()));
        return switch (verb) {
            case QUERY -> parseQuery(verb);
            case ANALYZE, VACUUM, REINDEX -> parseMaintenance(verb);
            case UPDATE -> parseUpdate(verb);
            case BACKUP -> parseBackup(verb);
            case CANCEL -> parseCancel(verb);
            default -> parseAction(verb);
        };
    }

    private IqlOperation parseAction(final IqlVerb verb) {
        final long quantity = parseQuantityOf(verb);
        // A CRAFT may name a pattern instead of an item: what that pattern makes, kinds an id cannot tell apart.
        String pattern = "";
        String item = "";
        if (verb == IqlVerb.CRAFT && peekKeyword("PATTERN")) {
            pos++;
            pattern = expect(Type.STRING, IqlError.A_PATTERN_NAME).text();
        } else if (verb == IqlVerb.SEND && (pos >= tokens.size() || peekKeyword("TO"))) {
            // SEND ALL TO NETWORK 'name' names no item: everything the network keeps goes.
            item = "";
        } else if (peekType(Type.STRING)) {
            // An item may be named as the game shows it, in quotes: SELECT 32 "Oak Planks".
            item = quotedItem();
        } else {
            item = expect(Type.WORD, IqlError.AN_ITEM).text();
        }
        final Clauses clauses = new Clauses();
        parseClauses(verb, clauses, true);
        if (clauses.fromInventory && verb != IqlVerb.INSERT) {
            throw IqlError.of(IqlError.INVENTORY_ONLY_INSERT);
        }
        if (clauses.toInventory) {
            // Only what this computer holds is handed over: the network's items come here by a SELECT first.
            if (verb != IqlVerb.MOVE) {
                throw IqlError.of(IqlError.INVENTORY_ONLY_MOVE);
            }
            if (!clauses.from.isEmpty()) {
                throw IqlError.of(IqlError.INVENTORY_FROM_THIS_COMPUTER);
            }
        } else if (!(verb == IqlVerb.DELETE && clauses.to.isEmpty() && isSlop(item))) {
            // AI Slop is junk: a DELETE with nowhere to send it clears it (computers/docs/design/ai.md).
            validateFlow(verb, clauses.from, clauses.to);
        }
        final IqlOptions options = clauses.options();
        validateOptions(verb, options);
        return new IqlOperation(verb, quantity, isSlop(item) ? SLOP : item, clauses.from, clauses.to, clauses.where,
                clauses.guard, clauses.orderBy, clauses.descending, clauses.limit, clauses.priority, null, pattern,
                clauses.fromInventory, clauses.toInventory, options);
    }

    /*
     * The SET comes straight after the item and its FROM, so what follows it reads as the action's own words; the
     * clauses every action takes come after those.
     */
    private IqlOperation parseUpdate(final IqlVerb verb) {
        final long quantity = parseQuantityOf(verb);
        final String item = peekType(Type.STRING) ? quotedItem() : expect(Type.WORD, IqlError.AN_ITEM).text();
        String from = "";
        if (peekKeyword("FROM")) {
            pos++;
            if (peekKeyword(IqlOperation.INVENTORY)) {
                throw IqlError.of(IqlError.INVENTORY_ONLY_INSERT);
            }
            from = expectLocation(IqlError.A_SOURCE);
        }
        if (!peekKeyword("SET")) {
            throw IqlError.of(IqlError.UPDATE_NEEDS_SET);
        }
        pos++;
        final IqlUpdate update = parseSet();
        final Clauses clauses = new Clauses();
        parseClauses(verb, clauses, true);
        if (clauses.fromInventory) {
            throw IqlError.of(IqlError.INVENTORY_ONLY_INSERT);
        }
        if (clauses.toInventory) {
            throw IqlError.of(IqlError.INVENTORY_ONLY_MOVE);
        }
        if (!clauses.to.isEmpty()) {
            throw IqlError.of(IqlError.NO_TO, verb.name());
        }
        if (!clauses.from.isEmpty()) {
            if (!from.isEmpty()) {
                throw IqlError.of(IqlError.UNEXPECTED_TOKEN, "FROM");
            }
            from = clauses.from;
        }
        final IqlOptions options = clauses.options();
        validateOptions(verb, options);
        return new IqlOperation(verb, quantity, item, from, "", clauses.where, clauses.guard, clauses.orderBy,
                clauses.descending, clauses.limit, clauses.priority, update, "", false, false, options);
    }

    /** What the card is to do: the action, what it needs said, and the second item when it takes one. */
    private IqlUpdate parseSet() {
        final Token word = expect(Type.WORD, IqlError.AN_ACTION);
        final UpdateAction action = UpdateAction.fromKeyword(word.text())
                .orElseThrow(() -> IqlError.of(IqlError.UNKNOWN_ACTION, word.text()));
        int offer = IqlUpdate.NO_OFFER;
        if (action == UpdateAction.ENCHANT && peekKeyword("OFFER")) {
            pos++;
            offer = parseOffer(expect(Type.NUMBER, IqlError.AN_OFFER).text());
        }
        String name = "";
        if (action == UpdateAction.NAME) {
            name = expect(Type.STRING, IqlError.A_NAME).text();
            if (name.isBlank()) {
                throw IqlError.of(IqlError.EXPECTED, IqlError.A_NAME);
            }
            if (name.length() > IqlUpdate.MAX_NAME) {
                throw IqlError.of(IqlError.NAME_TOO_LONG, IqlUpdate.MAX_NAME);
            }
        }
        String with = "";
        String withKind = "";
        if (peekKeyword("WITH")) {
            if (!action.takesSecond()) {
                throw IqlError.of(IqlError.NO_WITH, action.name());
            }
            pos++;
            with = expect(Type.WORD, IqlError.AN_ITEM).text();
            if (peekType(Type.STRING)) {
                // Which of that item: WITH enchanted_book 'Sharpness V'.
                withKind = tokens.get(pos++).text();
            }
        } else if (action == UpdateAction.COMBINE) {
            throw IqlError.of(IqlError.COMBINE_NEEDS_WITH);
        }
        return new IqlUpdate(action, offer, name, with, withKind);
    }

    private static int parseOffer(final String token) {
        try {
            final int offer = Integer.parseInt(token);
            if (offer >= 1 && offer <= IqlUpdate.OFFERS) {
                return offer;
            }
        } catch (final NumberFormatException e) {
            // Falls through to the refusal below, which says what an offer is.
        }
        throw IqlError.of(IqlError.OFFER_RANGE, token);
    }

    private IqlOperation parseQuery(final IqlVerb verb) {
        final String object = expect(Type.WORD, IqlError.AN_OBJECT).text();
        final Clauses clauses = new Clauses();
        parseClauses(verb, clauses, false);
        final IqlOptions options = clauses.options();
        validateOptions(verb, options);
        return new IqlOperation(verb, IqlOperation.NONE, object, "", "", clauses.where, null, clauses.orderBy,
                clauses.descending, clauses.limit, OperationPriority.DEFAULT, null, "", false, false, options);
    }

    private IqlOperation parseMaintenance(final IqlVerb verb) {
        String object = "";
        if (peekType(Type.WORD)) {
            object = tokens.get(pos++).text();
        }
        if (pos < tokens.size()) {
            throw unexpected(tokens.get(pos));
        }
        return new IqlOperation(verb, IqlOperation.NONE, object, "", "", null, null, "", false,
                IqlOperation.NO_LIMIT, OperationPriority.DEFAULT, null, "", false, false);
    }

    /* BACKUP and the name of the job, a word or written in quotes, and nothing after it. */
    private IqlOperation parseBackup(final IqlVerb verb) {
        if (!peekType(Type.WORD) && !peekType(Type.STRING)) {
            throw IqlError.of(IqlError.EXPECTED, IqlError.A_BACKUP_JOB);
        }
        final String job = tokens.get(pos++).text();
        if (pos < tokens.size()) {
            throw unexpected(tokens.get(pos));
        }
        return new IqlOperation(verb, IqlOperation.NONE, job, "", "", null, null, "", false,
                IqlOperation.NO_LIMIT, OperationPriority.DEFAULT, null, "", false, false);
    }

    /* An item named in quotes, as the game shows it; empty quotes name nothing. */
    private String quotedItem() {
        final String item = tokens.get(pos++).text().strip();
        if (item.isEmpty()) {
            throw IqlError.of(IqlError.EXPECTED, IqlError.AN_ITEM);
        }
        return item;
    }

    /*
     * CANCEL and the id of one Operation, as QUERY operations shows it (a word, a number when it is only digits, or in
     * quotes), or * for every Operation in flight that a WHERE keeps, at most LIMIT of them. One id is one Operation,
     * so a WHERE or a LIMIT after it is refused rather than passed over.
     */
    private IqlOperation parseCancel(final IqlVerb verb) {
        // CANCEL OPERATION 1234 says the same as CANCEL 1234, as PAUSE, RESUME and RETRY OPERATION are written.
        if (peekKeyword("OPERATION") && pos + 1 < tokens.size()) {
            pos++;
        }
        if (!peekType(Type.WORD) && !peekType(Type.NUMBER) && !peekType(Type.STRING)) {
            throw IqlError.of(IqlError.EXPECTED, IqlError.AN_OPERATION_ID);
        }
        final String id = tokens.get(pos++).text().strip();
        if (id.isEmpty()) {
            throw IqlError.of(IqlError.EXPECTED, IqlError.AN_OPERATION_ID);
        }
        final Clauses clauses = new Clauses();
        parseClauses(verb, clauses, false);
        validateOptions(verb, clauses.options());
        if (!IqlOperation.ANY_ITEM.equals(id) && (clauses.where != null || clauses.limit != IqlOperation.NO_LIMIT)) {
            throw IqlError.of(IqlError.UNEXPECTED_TOKEN, clauses.where != null ? "WHERE" : "LIMIT");
        }
        return new IqlOperation(verb, IqlOperation.NONE, id, "", "", clauses.where, null, "", false, clauses.limit,
                OperationPriority.DEFAULT, null, "", false, false);
    }

    /*
     * How many of its item {@code verb} is asked for. A request that moves or makes items is not asked for none: left
     * unset it means all of them or one, so a nought somebody typed would do what they never asked.
     */
    private long parseQuantityOf(final IqlVerb verb) {
        final String typed = peekType(Type.NUMBER) ? tokens.get(pos).text() : "";
        final long quantity = parseOptionalQuantity();
        if (!typed.isEmpty() && quantity == IqlOperation.NONE && (verb == IqlVerb.INSERT
                || TAKES_ITEMS.contains(verb))) {
            throw IqlError.of(IqlError.EXPECTED_GOT, IqlError.A_QUANTITY, typed);
        }
        return quantity;
    }

    /** Reads {@code qty} when the next token is a number or {@code ALL}; otherwise leaves it unset. */
    private long parseOptionalQuantity() {
        if (peekType(Type.NUMBER)) {
            return parseQuantity(tokens.get(pos++).text());
        }
        if (peekKeyword("ALL")) {
            pos++;
            return IqlOperation.ALL;
        }
        return IqlOperation.NONE;
    }

    private static long parseQuantity(final String token) {
        if (token.endsWith("%")) {
            throw IqlError.of(IqlError.PERCENTAGE, token);
        }
        final long value;
        try {
            value = Long.parseLong(token);
        } catch (final NumberFormatException e) {
            throw IqlError.of(IqlError.EXPECTED_GOT, IqlError.A_QUANTITY, token);
        }
        /* A typed number must never collide with the ALL sentinel or read as "everything" downstream. */
        if (value < 0L) {
            throw IqlError.of(IqlError.EXPECTED_GOT, IqlError.A_QUANTITY, token);
        }
        return value;
    }

    /** Mutable accumulator for the optional clauses that follow the item/object. */
    private static final class Clauses {
        private String from = "";
        private boolean fromInventory;
        private String to = "";
        private boolean toInventory;
        private IIqlCondition where;
        private IIqlCondition guard;
        private String orderBy = "";
        private boolean descending;
        private int limit = IqlOperation.NO_LIMIT;
        private OperationPriority priority = OperationPriority.DEFAULT;
        private String lockName = "";
        private long lockTicks;
        private boolean inMemory;
        private String memoryOn = "";
        private String forNetwork = "";
        private IqlPlace place = IqlPlace.NONE;
        private String placeBy = "";
        private String usingLock = "";
        private IqlOptions.Held held = IqlOptions.Held.WAIT;
        private long waitTicks;

        private IqlOptions options() {
            return new IqlOptions(lockName, lockTicks, inMemory, memoryOn, forNetwork, place, placeBy, usingLock,
                    held, waitTicks);
        }

        private void placeAfter(final String word, final IqlPlace given) {
            if (place.given()) {
                throw IqlError.of(IqlError.CLAUSE_TWICE, word);
            }
            place = given;
            placeBy = word;
        }
    }

    /** Reads {@code FROM/TO/WHERE/IF/ORDER BY/LIMIT/PRIORITY} in any order until the tokens run out. */
    private void parseClauses(final IqlVerb verb, final Clauses acc, final boolean allowFlowClauses) {
        // A clause said twice is refused: the second would quietly replace the first, an IF or a WHERE among them.
        final Set<String> said = new HashSet<>();
        while (pos < tokens.size()) {
            final Token token = tokens.get(pos);
            if (token.type() != Type.WORD) {
                throw unexpected(token);
            }
            final String keyword = token.text().toUpperCase(Locale.ROOT);
            final String clause = clauseOf(keyword);
            if (!said.add(clause)) {
                throw IqlError.of(IqlError.CLAUSE_TWICE, keyword);
            }
            switch (keyword) {
                case "FROM" -> {
                    requireFlowClause(allowFlowClauses, token);
                    pos++;
                    // The word INVENTORY, unquoted, is the player's own; a bus named so is written in quotes.
                    if (peekType(Type.WORD) && tokens.get(pos).text().equalsIgnoreCase(IqlOperation.INVENTORY)) {
                        pos++;
                        acc.fromInventory = true;
                    } else {
                        final IqlPlace place = parsePlace(reaches(verb, keyword));
                        if (place.given()) {
                            acc.placeAfter(keyword, place);
                        } else {
                            acc.from = expectLocation(IqlError.A_SOURCE);
                        }
                    }
                }
                case "TO" -> {
                    requireFlowClause(allowFlowClauses, token);
                    pos++;
                    if (peekType(Type.WORD) && tokens.get(pos).text().equalsIgnoreCase(IqlOperation.INVENTORY)) {
                        pos++;
                        acc.toInventory = true;
                    } else {
                        final IqlPlace place = parsePlace(reaches(verb, keyword));
                        if (place.given()) {
                            acc.placeAfter(keyword, place);
                        } else {
                            acc.to = expectLocation(IqlError.A_DESTINATION);
                        }
                    }
                }
                case "ON" -> {
                    // A network beyond this one, or the machine whose memory a LOCK IN MEMORY keeps its copy in.
                    pos++;
                    final IqlPlace place = parsePlace(true);
                    if (place.given()) {
                        acc.placeAfter(keyword, place);
                    } else {
                        acc.memoryOn = expectLocation(IqlError.A_MEMORY_MACHINE);
                    }
                }
                case "AS" -> {
                    pos++;
                    acc.lockName = expectLocation(IqlError.A_LOCK_NAME);
                }
                case "FOR" -> {
                    pos++;
                    if (peekKeyword("NETWORK")) {
                        pos++;
                        acc.forNetwork = expectLocation(IqlError.A_NETWORK_NAME);
                    } else {
                        acc.lockTicks = parseDuration();
                    }
                }
                case "IN" -> {
                    pos++;
                    expectKeyword("MEMORY");
                    acc.inMemory = true;
                }
                case "USING" -> {
                    pos++;
                    expectKeyword("LOCK");
                    acc.usingLock = expectLocation(IqlError.A_LOCK_NAME);
                }
                case "WAIT" -> {
                    pos++;
                    acc.waitTicks = Math.max(1L, parseDuration());
                }
                case "NOWAIT" -> {
                    pos++;
                    acc.held = IqlOptions.Held.NOWAIT;
                }
                case "SKIP" -> {
                    pos++;
                    expectKeyword("LOCKED");
                    acc.held = IqlOptions.Held.SKIP_LOCKED;
                }
                case "IF" -> {
                    requireFlowClause(allowFlowClauses, token);
                    pos++;
                    acc.guard = parseConditionAtCursor();
                }
                case "WHERE" -> {
                    pos++;
                    acc.where = parseConditionAtCursor();
                }
                case "ORDER" -> {
                    pos++;
                    expectKeyword("BY");
                    acc.orderBy = expect(Type.WORD, IqlError.A_SORT_FIELD).text();
                    acc.descending = parseSortDirection();
                }
                case "LIMIT" -> {
                    pos++;
                    acc.limit = parseLimit();
                }
                case "PRIORITY" -> {
                    // A read has nothing to schedule: the clause belongs to the actions that queue work.
                    requireFlowClause(allowFlowClauses, token);
                    pos++;
                    acc.priority = parsePriority();
                }
                default -> throw unexpected(token);
            }
        }
    }

    /*
     * Which clause a keyword opens, for the rule that none is said twice: a LOCK's FOR a time and its FOR NETWORK are
     * two, and WAIT, NOWAIT and SKIP LOCKED are one, each saying what to do with held items.
     */
    private String clauseOf(final String keyword) {
        return switch (keyword) {
            case "WAIT", "NOWAIT", "SKIP" -> "HELD";
            case "FOR" -> pos + 1 < tokens.size() && tokens.get(pos + 1).text().equalsIgnoreCase("NETWORK")
                    ? "FOR NETWORK" : "FOR";
            default -> keyword;
        };
    }

    /*
     * A network beyond this one after FROM, TO or ON: NETWORK and its name, ANY NETWORK, or AE2, RS or CREATE with VIA
     * and the joining block's name where more than one joins it; none when what follows is a server, a bus or a machine
     * of this network. For a request that reaches no network by the word before it ({@code reaches} false), those words
     * are names like any other, as they were to the statements saved before other networks could be named.
     */
    private IqlPlace parsePlace(final boolean reaches) {
        if (!reaches && peekType(Type.WORD) && !namesPlaceOutright()) {
            return IqlPlace.NONE;
        }
        if (peekKeyword("NETWORK")) {
            pos++;
            return new IqlPlace(IqlPlace.Kind.NETWORK, expectLocation(IqlError.A_NETWORK_NAME), "");
        }
        if (peekKeyword("ANY") && pos + 1 < tokens.size() && tokens.get(pos + 1).text().equalsIgnoreCase("NETWORK")) {
            pos += 2;
            return new IqlPlace(IqlPlace.Kind.ANY_NETWORK, "", "");
        }
        final IqlPlace.Kind foreign = peekType(Type.WORD) ? IqlPlace.Kind.foreignNamed(tokens.get(pos).text()) : null;
        if (foreign == null) {
            return IqlPlace.NONE;
        }
        pos++;
        String via = "";
        String address = "";
        // VIA and ADDRESS, each once, in either order.
        for (int clause = 0; clause < 2; clause++) {
            if (via.isEmpty() && peekKeyword("VIA")) {
                pos++;
                via = expectLocation(IqlError.A_BLOCK);
            } else if (address.isEmpty() && peekKeyword("ADDRESS")) {
                pos++;
                address = expectLocation(IqlError.AN_ADDRESS);
                if (foreign != IqlPlace.Kind.CREATE) {
                    throw IqlError.of(IqlError.ADDRESS_CREATE_ONLY);
                }
            }
        }
        return new IqlPlace(foreign, "", via, address);
    }

    /*
     * Whether {@code verb} reaches a network beyond this one by the word {@code by}: a SEND goes TO one, a RECEIVE
     * comes FROM one, and a step's FETCH brings FROM one what is missing. Any other moves things within its own.
     */
    private boolean reaches(final IqlVerb verb, final String by) {
        return by.equals("TO") ? verb == IqlVerb.SEND : verb == IqlVerb.RECEIVE || step;
    }

    /*
     * Whether the words here can be nothing but a network beyond this one, and no server's or bus's name: NETWORK with
     * one in quotes after it, ANY NETWORK, or AE2, RS or CREATE with the VIA or the ADDRESS only they take. A request
     * that reaches none is told so.
     */
    private boolean namesPlaceOutright() {
        if (pos + 1 >= tokens.size()) {
            return false;
        }
        final Token next = tokens.get(pos + 1);
        if (peekKeyword("NETWORK")) {
            return next.type() == Type.STRING;
        }
        final boolean word = next.type() == Type.WORD;
        if (peekKeyword("ANY")) {
            return word && next.text().equalsIgnoreCase("NETWORK");
        }
        return word && IqlPlace.Kind.foreignNamed(tokens.get(pos).text()) != null
                && (next.text().equalsIgnoreCase("VIA") || next.text().equalsIgnoreCase("ADDRESS"));
    }

    /* A time, as 30s, 10m or 2h, or a bare number of seconds. */
    private long parseDuration() {
        if (!peekType(Type.WORD) && !peekType(Type.NUMBER)) {
            throw IqlError.of(IqlError.EXPECTED, IqlError.A_DURATION);
        }
        return IqlDuration.toTicks(tokens.get(pos++).text());
    }

    /*
     * The words only some requests take: a LOCK's name, time and memory; what to do with held items and the hold to
     * spend, for a request that takes items; and the network beyond this one, after the word each verb takes it by.
     */
    private void validateOptions(final IqlVerb verb, final IqlOptions options) {
        if (verb != IqlVerb.LOCK && options.saysLockOnly()) {
            /*
             * The word named is the one that was written. A name straight after ON is most often a network written
             * without the word NETWORK, and was answered with a FOR nobody had typed.
             */
            if (!options.memoryOn().isEmpty() && !options.inMemory()) {
                throw IqlError.of(IqlError.ON_NEEDS_NETWORK, options.memoryOn());
            }
            throw IqlError.of(IqlError.LOCK_ONLY, options.inMemory() ? "IN MEMORY"
                    : !options.lockName().isEmpty() ? "AS" : !options.forNetwork().isEmpty() ? "FOR NETWORK" : "FOR");
        }
        if ((!options.memoryOn().isEmpty() || !options.forNetwork().isEmpty()) && !options.inMemory()) {
            throw IqlError.of(IqlError.MEMORY_ON_ONLY);
        }
        final boolean takes = TAKES_ITEMS.contains(verb);
        // A craft and a RECEIVE take nothing piecemeal: they wait for all, or fail at once, but skip nothing.
        final boolean skips = takes && verb != IqlVerb.CRAFT && verb != IqlVerb.RECEIVE;
        if (options.held() == IqlOptions.Held.SKIP_LOCKED && !skips) {
            throw IqlError.of(IqlError.HELD_ONLY, "SKIP LOCKED");
        }
        if (!takes && options.saysHeld()) {
            throw IqlError.of(IqlError.HELD_ONLY, options.held() == IqlOptions.Held.WAIT ? "WAIT"
                    : options.held() == IqlOptions.Held.NOWAIT ? "NOWAIT" : "SKIP LOCKED");
        }
        if (!takes && !options.usingLock().isEmpty()) {
            throw IqlError.of(IqlError.USING_ONLY);
        }
        final IqlPlace place = options.place();
        final String by = options.placeBy();
        // Create's packages carry an address only on their way out: a RECEIVE comes to the uplink's own.
        if (!place.address().isEmpty() && verb != IqlVerb.SEND) {
            throw IqlError.of(IqlError.ADDRESS_CREATE_ONLY);
        }
        if (step && "FROM".equals(by)) {
            return; // a step's network after FROM is where its FETCH brings what is missing from
        }
        switch (verb) {
            case SEND -> {
                if (!"TO".equals(by) || place.kind() == IqlPlace.Kind.ANY_NETWORK) {
                    throw IqlError.of(IqlError.SEND_NEEDS_PLACE);
                }
            }
            case RECEIVE -> {
                if (!"FROM".equals(by)) {
                    throw IqlError.of(IqlError.RECEIVE_NEEDS_PLACE);
                }
            }
            case QUERY, COUNT -> {
                if (place.given() && (!"ON".equals(by) || place.kind() == IqlPlace.Kind.ANY_NETWORK)) {
                    throw IqlError.of(IqlError.NO_PLACE_HERE, verb.name());
                }
            }
            case CRAFT, LOCK -> {
                if (place.foreign()) {
                    throw IqlError.of(IqlError.FOREIGN_NOT_HERE);
                }
                if (place.given() && !"ON".equals(by)) {
                    throw IqlError.of(IqlError.NO_PLACE_HERE, verb.name());
                }
            }
            default -> {
                if (place.given()) {
                    throw IqlError.of(IqlError.NO_PLACE_HERE, verb.name());
                }
            }
        }
    }

    private OperationPriority parsePriority() {
        final Token token = expect(Type.WORD, IqlError.A_LEVEL);
        return OperationPriority.fromKeyword(token.text())
                .orElseThrow(() -> IqlError.of(IqlError.UNKNOWN_PRIORITY, token.text()));
    }

    private boolean parseSortDirection() {
        if (peekKeyword("DESC")) {
            pos++;
            return true;
        }
        if (peekKeyword("ASC")) {
            pos++;
        }
        return false;
    }

    private int parseLimit() {
        final Token token = expect(Type.NUMBER, IqlError.A_ROW_COUNT);
        if (token.text().endsWith("%")) {
            throw IqlError.of(IqlError.LIMIT_PERCENTAGE, token.text());
        }
        final int limit;
        try {
            limit = Integer.parseInt(token.text());
        } catch (final NumberFormatException e) {
            throw IqlError.of(IqlError.EXPECTED_GOT, IqlError.A_ROW_COUNT, token.text());
        }
        // No cap at all is no LIMIT: a limit of none or fewer rows would read as none and return every row.
        if (limit < 1) {
            throw IqlError.of(IqlError.EXPECTED_GOT, IqlError.A_ROW_COUNT, token.text());
        }
        return limit;
    }

    /** Parses a condition from the shared cursor and advances past it. */
    private IIqlCondition parseConditionAtCursor() {
        final IqlConditionParser conditionParser = new IqlConditionParser(tokens, pos);
        final IIqlCondition condition = conditionParser.parseCondition();
        pos = conditionParser.position();
        return condition;
    }

    /* Whether {@code item} names AI Slop, by its id or by the name the game shows: a DELETE clears it with no TO. */
    private static boolean isSlop(final String item) {
        final String name = item == null ? "" : item.toLowerCase(Locale.ROOT);
        return name.equals("ai_slop") || name.equals("jsc:ai_slop") || name.equals("ai slop");
    }

    /** Enforces the five item flows: who needs a destination and who forbids one. */
    private static void validateFlow(final IqlVerb verb, final String from, final String to) {
        final boolean hasFrom = !from.isEmpty();
        final boolean hasTo = !to.isEmpty();
        switch (verb) {
            case DELETE -> {
                if (!hasTo) {
                    throw IqlError.of(IqlError.DELETE_NEEDS_TO);
                }
            }
            case MOVE -> {
                if (!hasFrom || !hasTo) {
                    throw IqlError.of(IqlError.MOVE_NEEDS_BOTH);
                }
            }
            case SELECT, INSERT, DROP -> {
                if (hasTo) {
                    throw IqlError.of(IqlError.NO_TO, verb.name());
                }
            }
            default -> {
                // QUERY/COUNT/CRAFT/LOCK/UNLOCK/maintenance carry no FROM/TO constraint at this layer.
            }
        }
    }

    private static void requireFlowClause(final boolean allowed, final Token token) {
        if (!allowed) {
            throw IqlError.of(IqlError.NOT_ON_READ, token.text());
        }
    }

    private Token expect(final Type type, final TextKey what) {
        if (pos >= tokens.size()) {
            throw IqlError.of(IqlError.EXPECTED, what);
        }
        final Token token = tokens.get(pos);
        if (token.type() != type) {
            throw IqlError.of(IqlError.EXPECTED_GOT, what, token.text());
        }
        pos++;
        return token;
    }

    /*
     * A place after FROM or TO is a server's or a bus's name: a plain word, or written in quotes when it holds a space,
     * as SET BUS and MOVE ... TO NETWORK take one. Quotes around nothing name no place.
     */
    private String expectLocation(final TextKey what) {
        if (peekType(Type.STRING)) {
            final String name = tokens.get(pos).text();
            if (name.isBlank()) {
                throw IqlError.of(IqlError.EXPECTED, what);
            }
            pos++;
            return name;
        }
        return expect(Type.WORD, what).text();
    }

    private void expectKeyword(final String keyword) {
        if (!peekKeyword(keyword)) {
            throw IqlError.of(IqlError.EXPECTED, keyword);
        }
        pos++;
    }

    private boolean peekKeyword(final String keyword) {
        return peekType(Type.WORD) && tokens.get(pos).text().equalsIgnoreCase(keyword);
    }

    private boolean peekType(final Type type) {
        return pos < tokens.size() && tokens.get(pos).type() == type;
    }

    private static IqlError unexpected(final Token token) {
        return IqlError.of(IqlError.UNEXPECTED_TOKEN, token.text());
    }
}
