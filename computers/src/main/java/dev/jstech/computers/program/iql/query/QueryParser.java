/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql.query;

import dev.jstech.core.text.Text;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.jetbrains.annotations.Nullable;

/**
 * Reads a QUERY in full (computers/docs/design/databases.md), SQL's SELECT under IQL's verb: its columns with their
 * names, DISTINCT, the tables it reads and how they join (inner and left), WHERE, GROUP BY, HAVING, ORDER BY, the limit
 * its engine writes (LIMIT, TOP, FETCH FIRST), WITH, and subqueries in WHERE, in FROM and as values; expressions with
 * arithmetic, functions, CASE, comparisons, LIKE, IN, BETWEEN, IS NULL, EXISTS and parameters.
 *
 * <p>A QUERY of today's shape, {@code QUERY items WHERE ...}, is not this one's: {@link #isFull} tells them apart, so
 * every script of today reads as it did.
 *
 * <p>Pure: no part of the game.
 */
public final class QueryParser {

    private final List<QueryLexer.Token> tokens;
    private final IqlDialect dialect;
    private int at;
    /* How many brackets, calls, CASEs and queries are open where the reading is, and how many signs it has read. */
    private int nested;
    private int signs;

    /** How deep a statement may nest: past what anybody writes, and far short of what the server's stack holds. */
    static final int MOST_NESTED = 64;
    /* The most values a statement joins with arithmetic and ||: each is worked out inside the one after it. */
    private static final int MOST_SIGNS = 512;
    /* The most digits a number held as a whole one has: a longer one is read as a real number. */
    private static final int LONGEST_WHOLE = 18;

    /* The words a table's or a column's alias never is, as they begin the query's next part. */
    private static final Set<String> RESERVED = Set.of("FROM", "WHERE", "GROUP", "HAVING", "ORDER", "LIMIT", "FETCH",
            "JOIN", "INNER", "LEFT", "OUTER", "ON", "AS", "AND", "OR", "NOT", "UNION", "WITH", "QUERY", "BY", "TOP",
            "DISTINCT", "CASE", "WHEN", "THEN", "ELSE", "END", "IN", "IS", "LIKE", "BETWEEN", "EXISTS", "NULL", "ASC",
            "DESC", "ROWS", "ONLY", "FIRST");
    private static final Set<String> AGGREGATES = Set.of("COUNT", "SUM", "AVG", "MIN", "MAX");
    /* The call a FILE literal is read as, which the functions answer with the file's own size. */
    static final String FILE = "FILE";

    /* Package-wide so the row statements' parser reads expressions and queries with this one's grammar. */
    QueryParser(final String statement, final IqlDialect dialect) {
        this.tokens = QueryLexer.lex(statement);
        this.dialect = dialect;
    }

    /**
     * Whether {@code statement} is a QUERY in full rather than one of today's shape: it begins with WITH, or after
     * QUERY comes what is not a lone table name (a column list, a function, a sum) or a FROM follows.
     */
    public static boolean isFull(final String statement) {
        final List<QueryLexer.Token> words;
        try {
            words = QueryLexer.lex(statement);
        } catch (final QueryError unreadable) {
            return false;
        }
        if (words.isEmpty() || words.getFirst().is("WITH")) {
            return !words.isEmpty();
        }
        // QUERY, what follows it, and the end: anything shorter is no query of any shape.
        if (!words.getFirst().is("QUERY") || words.size() < 3) {
            return false;
        }
        int depth = 0;
        for (final QueryLexer.Token token : words) {
            if (token.sign("(")) {
                depth++;
            } else if (token.sign(")")) {
                depth--;
            } else if (depth == 0 && token.is("FROM")) {
                return true;
            }
        }
        final QueryLexer.Token second = words.get(1);
        // QUERY * with no FROM is today's shape, every item; with a FROM it was told apart above.
        if (second.sign("*")) {
            return false;
        }
        return second.kind() != QueryLexer.Kind.WORD || words.get(2).sign("(") || words.get(2).sign(",")
                || second.is("DISTINCT") || second.is("TOP");
    }

    /** {@code statement} read as a QUERY in {@code dialect}'s words; an error says what is wrong and where. */
    public static IqlSelect parse(final String statement, final IqlDialect dialect) {
        final QueryParser parser = new QueryParser(statement, dialect);
        final IqlSelect query = parser.query();
        parser.expect(QueryLexer.Kind.END, QueryTexts.END.text());
        return query;
    }

    IqlSelect query() {
        deeper();
        final IqlSelect read = readQuery();
        nested--;
        return read;
    }

    /* Goes one level further in, refusing a statement that nests past the most; the caller comes back out. */
    private void deeper() {
        if (++nested > MOST_NESTED) {
            throw new QueryError(QueryTexts.TOO_NESTED.with(MOST_NESTED), peek().at());
        }
    }

    private IqlSelect readQuery() {
        final List<IqlSelect.Cte> with = new ArrayList<>();
        if (accept("WITH")) {
            do {
                final String name = name();
                word("AS");
                sign("(");
                with.add(new IqlSelect.Cte(name, query()));
                sign(")");
            } while (acceptSign(","));
        }
        final IqlSelect body = select();
        if (with.isEmpty()) {
            return body;
        }
        return new IqlSelect(with, body.distinct(), body.columns(), body.from(), body.where(), body.groupBy(),
                body.having(), body.orderBy(), body.limit());
    }

    private IqlSelect select() {
        word("QUERY");
        final boolean distinct = accept("DISTINCT");
        long limit = -1L;
        if (peek().is("TOP")) {
            if (!dialect.top()) {
                throw new QueryError(QueryTexts.TOP_NOT_HERE.text(), peek().at());
            }
            next();
            limit = number();
        }
        final List<IqlSelect.Item> columns = new ArrayList<>();
        do {
            columns.add(item());
        } while (acceptSign(","));
        final List<IqlSelect.Source> from = accept("FROM") ? sources() : List.of();
        final IqlExpr where = accept("WHERE") ? expr() : null;
        final List<IqlExpr> groupBy = new ArrayList<>();
        if (accept("GROUP")) {
            word("BY");
            do {
                groupBy.add(expr());
            } while (acceptSign(","));
        }
        final IqlExpr having = accept("HAVING") ? expr() : null;
        final List<IqlSelect.Order> orderBy = new ArrayList<>();
        if (accept("ORDER")) {
            word("BY");
            do {
                final IqlExpr by = expr();
                final boolean descending = accept("DESC");
                if (!descending) {
                    accept("ASC");
                }
                orderBy.add(new IqlSelect.Order(by, descending));
            } while (acceptSign(","));
        }
        if (accept("LIMIT")) {
            limit = number();
        } else if (peek().is("FETCH")) {
            if (!dialect.fetchFirst()) {
                throw new QueryError(QueryTexts.FETCH_NOT_HERE.text(), peek().at());
            }
            next();
            word("FIRST");
            limit = number();
            // Oracle closes it with ROWS ONLY; here the number says enough, and the words may be left out.
            if (accept("ROWS") || accept("ROW")) {
                word("ONLY");
            }
        }
        return new IqlSelect(List.of(), distinct, columns, from, where, groupBy, having, orderBy, limit);
    }

    private IqlSelect.Item item() {
        if (acceptSign("*")) {
            return new IqlSelect.Item(new IqlExpr.Star(null), null);
        }
        if (peek().kind() == QueryLexer.Kind.WORD && peekAt(1).sign(".") && peekAt(2).sign("*")) {
            final String table = next().text();
            next();
            next();
            return new IqlSelect.Item(new IqlExpr.Star(table), null);
        }
        final IqlExpr expr = expr();
        return new IqlSelect.Item(expr, alias());
    }

    private List<IqlSelect.Source> sources() {
        final List<IqlSelect.Source> out = new ArrayList<>();
        out.add(source(IqlSelect.JoinKind.FIRST));
        while (true) {
            if (acceptSign(",")) {
                out.add(source(IqlSelect.JoinKind.INNER));
            } else if (peek().is("JOIN") || peek().is("INNER")) {
                accept("INNER");
                word("JOIN");
                out.add(joined(IqlSelect.JoinKind.INNER));
            } else if (peek().is("LEFT")) {
                next();
                accept("OUTER");
                word("JOIN");
                out.add(joined(IqlSelect.JoinKind.LEFT));
            } else {
                return out;
            }
        }
    }

    private IqlSelect.Source joined(final IqlSelect.JoinKind kind) {
        final IqlSelect.Source table = source(kind);
        word("ON");
        return new IqlSelect.Source(table.database(), table.table(), table.subquery(), table.alias(), kind, expr());
    }

    private IqlSelect.Source source(final IqlSelect.JoinKind kind) {
        if (acceptSign("(")) {
            final IqlSelect subquery = query();
            sign(")");
            final String alias = alias();
            return new IqlSelect.Source(null, null, subquery, alias == null ? "subquery" : alias, kind, null);
        }
        final String first = name();
        String database = null;
        String table = first;
        if (acceptSign(".")) {
            database = first;
            table = name();
        }
        final String alias = alias();
        return new IqlSelect.Source(database, table, null, alias == null ? table : alias, kind, null);
    }

    /* An alias after a column or a table, with or without AS; null for none. */
    @Nullable
    private String alias() {
        if (accept("AS")) {
            return name();
        }
        final QueryLexer.Token token = peek();
        if (token.kind() == QueryLexer.Kind.WORD && !RESERVED.contains(token.upper())) {
            return next().text();
        }
        if (token.kind() == QueryLexer.Kind.TEXT) {
            return next().text();
        }
        return null;
    }

    IqlExpr expr() {
        deeper();
        final List<IqlExpr> parts = new ArrayList<>();
        do {
            parts.add(and());
        } while (accept("OR"));
        nested--;
        return joined("OR", parts);
    }

    private IqlExpr and() {
        final List<IqlExpr> parts = new ArrayList<>();
        do {
            parts.add(not());
        } while (accept("AND"));
        return joined("AND", parts);
    }

    /*
     * The conditions of one AND or OR joined two halves at a time, in their order: which way they are paired changes
     * nothing they come to, and a program may well join thousands, too many to stand each inside the next.
     */
    private static IqlExpr joined(final String word, final List<IqlExpr> parts) {
        if (parts.size() == 1) {
            return parts.getFirst();
        }
        final int half = parts.size() / 2;
        return new IqlExpr.Binary(word, joined(word, parts.subList(0, half)),
                joined(word, parts.subList(half, parts.size())));
    }

    private IqlExpr not() {
        boolean turned = false;
        boolean any = false;
        while (accept("NOT")) {
            turned = !turned;
            any = true;
        }
        final IqlExpr read = predicate();
        if (!any) {
            return read;
        }
        // Two of them cancel out, but what they are on is still read as a truth.
        final IqlExpr once = new IqlExpr.Unary("NOT", read);
        return turned ? once : new IqlExpr.Unary("NOT", once);
    }

    private IqlExpr predicate() {
        final IqlExpr left = additive();
        final QueryLexer.Token token = peek();
        if (token.kind() == QueryLexer.Kind.SIGN && Set.of("=", "<>", "!=", "<", ">", "<=", ">=")
                .contains(token.text())) {
            next();
            return new IqlExpr.Binary(token.text().equals("!=") ? "<>" : token.text(), left, additive());
        }
        if (accept("IS")) {
            final boolean negated = accept("NOT");
            word("NULL");
            return new IqlExpr.IsNull(left, negated);
        }
        if (peek().is("NOT") && peekAt(1).is("NULL")) {
            // The NOT NULL of a column's definition, after the value it starts with.
            return left;
        }
        final boolean negated = accept("NOT");
        if (accept("LIKE")) {
            final IqlExpr like = new IqlExpr.Binary("LIKE", left, additive());
            return negated ? new IqlExpr.Unary("NOT", like) : like;
        }
        if (accept("BETWEEN")) {
            final IqlExpr low = additive();
            word("AND");
            return new IqlExpr.Between(left, low, additive(), negated);
        }
        if (accept("IN")) {
            sign("(");
            if (peek().is("QUERY") || peek().is("WITH")) {
                final IqlSelect subquery = query();
                sign(")");
                return new IqlExpr.In(left, List.of(), subquery, negated);
            }
            final List<IqlExpr> list = new ArrayList<>();
            do {
                list.add(expr());
            } while (acceptSign(","));
            sign(")");
            return new IqlExpr.In(left, list, null, negated);
        }
        if (negated) {
            throw expected(Text.literal("LIKE, IN or BETWEEN"));
        }
        return left;
    }

    private IqlExpr additive() {
        IqlExpr left = multiplicative();
        while (peek().sign("+") || peek().sign("-") || peek().sign("||")) {
            final String op = signRead();
            left = new IqlExpr.Binary(op, left, multiplicative());
        }
        return left;
    }

    /* The sign the reading is at, counted against the most a statement has. */
    private String signRead() {
        if (++signs > MOST_SIGNS) {
            throw new QueryError(QueryTexts.TOO_MANY_SIGNS.with(MOST_SIGNS), peek().at());
        }
        return next().text();
    }

    private IqlExpr multiplicative() {
        IqlExpr left = unary();
        while (peek().sign("*") || peek().sign("/") || peek().sign("%")) {
            final String op = signRead();
            left = new IqlExpr.Binary(op, left, unary());
        }
        return left;
    }

    private IqlExpr unary() {
        final List<String> before = new ArrayList<>();
        while (peek().sign("-") || peek().sign("+")) {
            before.add(signRead());
        }
        IqlExpr read = primary();
        for (final String op : before.reversed()) {
            read = new IqlExpr.Unary(op, read);
        }
        return read;
    }

    private IqlExpr primary() {
        final QueryLexer.Token token = peek();
        switch (token.kind()) {
            case NUMBER -> {
                next();
                return new IqlExpr.Literal(numberIn(token));
            }
            case TEXT -> {
                next();
                return new IqlExpr.Literal(IqlValue.text(token.text()));
            }
            case PARAMETER -> {
                next();
                return new IqlExpr.Parameter(token.text());
            }
            case SIGN -> {
                if (token.sign("(")) {
                    next();
                    if (peek().is("QUERY") || peek().is("WITH")) {
                        final IqlSelect subquery = query();
                        sign(")");
                        return new IqlExpr.Scalar(subquery);
                    }
                    final IqlExpr inner = expr();
                    sign(")");
                    return inner;
                }
                throw expected(QueryTexts.AN_EXPRESSION.text());
            }
            case WORD -> {
                return word(token);
            }
            default -> throw expected(QueryTexts.AN_EXPRESSION.text());
        }
    }

    /* The number a token is: a whole one too long to be held as one is a real one, as SQL reads it. */
    private static IqlValue numberIn(final QueryLexer.Token token) {
        try {
            if (!token.text().contains(".") && token.text().length() <= LONGEST_WHOLE) {
                return IqlValue.of(Long.parseLong(token.text()));
            }
            return IqlValue.of(Double.parseDouble(token.text()));
        } catch (final NumberFormatException tooBig) {
            throw new QueryError(QueryTexts.NUMBER_TOO_BIG.with(token.text()), token.at());
        }
    }

    /* What a word begins: a truth, NULL, EXISTS, CASE, a sum, a function, or a column. */
    private IqlExpr word(final QueryLexer.Token token) {
        final String upper = token.upper();
        switch (upper) {
            case "TRUE", "FALSE" -> {
                next();
                return new IqlExpr.Literal(IqlValue.of("TRUE".equals(upper)));
            }
            case "NULL" -> {
                next();
                return new IqlExpr.Literal(IqlValue.NULL);
            }
            case "EXISTS" -> {
                next();
                sign("(");
                final IqlSelect subquery = query();
                sign(")");
                return new IqlExpr.Exists(subquery, false);
            }
            case "CASE" -> {
                next();
                return caseExpr();
            }
            case "FILE" -> {
                // FILE '/home/steve/manual.pdf': a whole file, as FILESTREAM stores one; anything else is a column.
                if (peekAt(1).kind() == QueryLexer.Kind.TEXT) {
                    next();
                    return new IqlExpr.Call(FILE, List.of(new IqlExpr.Literal(IqlValue.text(next().text()))));
                }
                next();
                return new IqlExpr.Column(null, token.text());
            }
            default -> {
                // A word glued to a parenthesis is a call: a sum or a function.
                if (peekAt(1).sign("(")) {
                    next();
                    next();
                    return AGGREGATES.contains(upper) ? aggregate(upper) : call(upper);
                }
                next();
                if (acceptSign(".")) {
                    return new IqlExpr.Column(token.text(), name());
                }
                return new IqlExpr.Column(null, token.text());
            }
        }
    }

    private IqlExpr aggregate(final String function) {
        final boolean distinct = accept("DISTINCT");
        if (acceptSign("*")) {
            sign(")");
            return new IqlExpr.Aggregate(function, null, false);
        }
        final IqlExpr argument = expr();
        sign(")");
        return new IqlExpr.Aggregate(function, argument, distinct);
    }

    private IqlExpr call(final String function) {
        final List<IqlExpr> arguments = new ArrayList<>();
        if (!acceptSign(")")) {
            do {
                arguments.add(expr());
            } while (acceptSign(","));
            sign(")");
        }
        return new IqlExpr.Call(function, arguments);
    }

    private IqlExpr caseExpr() {
        final IqlExpr operand = peek().is("WHEN") ? null : expr();
        final List<IqlExpr.When> branches = new ArrayList<>();
        while (accept("WHEN")) {
            final IqlExpr when = expr();
            word("THEN");
            branches.add(new IqlExpr.When(when, expr()));
        }
        final IqlExpr otherwise = accept("ELSE") ? expr() : null;
        word("END");
        return new IqlExpr.Case(operand, branches, otherwise);
    }

    String name() {
        final QueryLexer.Token token = peek();
        if (token.kind() != QueryLexer.Kind.WORD && token.kind() != QueryLexer.Kind.TEXT) {
            throw expected(QueryTexts.A_NAME.text());
        }
        return next().text();
    }

    /**
     * A server's name as a statement writes it, hyphens and all ({@code srv-1}, {@code pc-3ee932}): the pieces the
     * lexer split it into, glued again where nothing stood between them.
     */
    String hostName() {
        final QueryLexer.Token first = peek();
        final StringBuilder name = new StringBuilder(name());
        if (first.kind() != QueryLexer.Kind.WORD) {
            return name.toString();
        }
        int end = first.at() + first.text().length();
        while (peek().at() == end) {
            final QueryLexer.Token piece = peek();
            final QueryLexer.Token last;
            if (piece.kind() == QueryLexer.Kind.WORD || piece.kind() == QueryLexer.Kind.NUMBER) {
                last = next();
                name.append(last.text());
            } else if (piece.sign("-") && peekAt(1).at() == end + 1
                    && (peekAt(1).kind() == QueryLexer.Kind.WORD || peekAt(1).kind() == QueryLexer.Kind.NUMBER)) {
                next();
                last = next();
                name.append('-').append(last.text());
            } else {
                break;
            }
            end = last.at() + last.text().length();
        }
        return name.toString();
    }

    long number() {
        final QueryLexer.Token token = peek();
        if (token.kind() != QueryLexer.Kind.NUMBER || token.text().contains(".")) {
            throw expected(QueryTexts.A_NUMBER.text());
        }
        next();
        if (numberIn(token) instanceof IqlValue.Int whole) {
            return whole.value();
        }
        throw new QueryError(QueryTexts.NUMBER_TOO_BIG.with(token.text()), token.at());
    }

    QueryLexer.Token peek() {
        return tokens.get(at);
    }

    QueryLexer.Token peekAt(final int ahead) {
        return tokens.get(Math.min(tokens.size() - 1, at + ahead));
    }

    QueryLexer.Token next() {
        final QueryLexer.Token token = tokens.get(at);
        if (token.kind() != QueryLexer.Kind.END) {
            at++;
        }
        return token;
    }

    boolean accept(final String word) {
        if (peek().is(word)) {
            next();
            return true;
        }
        return false;
    }

    boolean acceptSign(final String sign) {
        if (peek().sign(sign)) {
            next();
            return true;
        }
        return false;
    }

    void word(final String word) {
        if (!accept(word)) {
            throw expected(Text.literal(word));
        }
    }

    void sign(final String sign) {
        if (!acceptSign(sign)) {
            throw expected(Text.literal(sign));
        }
    }

    void expect(final QueryLexer.Kind kind, final Text what) {
        if (peek().kind() != kind) {
            throw expected(what);
        }
    }

    QueryError expected(final Text what) {
        final QueryLexer.Token token = peek();
        final Text found = token.kind() == QueryLexer.Kind.END ? QueryTexts.END.text() : Text.literal(token.text());
        return new QueryError(QueryTexts.EXPECTED.with(what, found), token.at());
    }
}
