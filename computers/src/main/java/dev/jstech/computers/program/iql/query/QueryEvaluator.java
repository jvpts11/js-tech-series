/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql.query;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import java.util.function.ToLongFunction;
import java.util.function.UnaryOperator;
import org.jetbrains.annotations.Nullable;

/**
 * Runs a QUERY read by {@link QueryParser} (computers/docs/design/databases.md): its named queries, its tables joined
 * row by row, the rows WHERE keeps, their groups and the sums of each, the groups HAVING keeps, the result's columns,
 * DISTINCT, its order and its limit. A subquery sees the row it is asked from, so it may name that row's columns.
 *
 * <p>Reads at most {@link #MOST_SCANNED} joined rows, or more where it is told a machine that works big queries takes
 * it, so a join of large tables is refused with what to do rather than held over the tick; answers at most the rows it
 * is given.
 *
 * <p>Pure: no part of the game.
 */
public final class QueryEvaluator {

    private final ITableSource source;
    private final Map<String, IqlValue> parameters;
    private final int mostRows;
    /* How many joined rows may be read where the query is taken further, asked only once it reads past MOST_SCANNED. */
    private final IntSupplier further;
    /* What further answered, or -1 before it was asked. */
    private int mostScanned = -1;
    /* What the whole run has worked out so far: every value, every row read, every subquery's again. */
    private long steps;
    /* The subqueries that ask nothing of the row they are in, with their answer: the same for every row. */
    private final Map<IqlSelect, QueryTable> settled = new IdentityHashMap<>();
    private int depth;
    @Nullable
    private QueryReads reads;

    /** The most joined rows a query reads on the machine that runs it alone. */
    public static final int MOST_SCANNED = 100_000;
    /**
     * The most a query works out for every joined row it may read: a join compares every pair of rows, few of which it
     * may keep, and a subquery may run again for each. Past it the query is refused rather than held over the tick.
     */
    public static final int STEPS_A_ROW = 20;
    /** The most rows a WITH or a subquery keeps, a bound against runaway work; how many to show is the outer one's. */
    public static final int INNER_MOST_ROWS = 10_000_000;
    /* How deep subqueries go inside one another. */
    private static final int MOST_DEPTH = 16;
    /* The columns a vector search adds after its own: each row's distance, and what made it alike. */
    private static final String DISTANCE_COLUMN = "distance";
    private static final String ALIKE_COLUMN = "alike in";

    /**
     * A query run over {@code source}'s tables, its parameters given by {@code parameters} (by name, without the @),
     * answering at most {@code mostRows} rows.
     */
    public QueryEvaluator(final ITableSource source, final Map<String, IqlValue> parameters, final int mostRows) {
        this(source, parameters, mostRows, () -> MOST_SCANNED);
    }

    /**
     * The same, reading past {@link #MOST_SCANNED} joined rows up to what {@code further} gives, as where a
     * supercomputer works the query; {@code further} is asked once, and only by a query that reads that far.
     */
    public QueryEvaluator(final ITableSource source, final Map<String, IqlValue> parameters, final int mostRows,
                          final IntSupplier further) {
        this.source = source;
        this.parameters = parameters;
        this.mostRows = mostRows;
        this.further = further;
    }

    /**
     * Has a query compare an item with a name written as text by the name the game shows it by too
     * ({@code WHERE item = 'Oak Planks'}), the game's names given by {@code names} from an item's id.
     */
    public static void showItemsBy(final UnaryOperator<String> names) {
        QueryFunctions.showItemsBy(names);
    }

    /**
     * Runs {@code work} with a FILE literal ({@code FILE '/home/steve/manual.pdf'}) weighing the file at its path on
     * the computer the statement was run on, as {@code sizes} gives a file's bytes (-1 for no file there).
     */
    public static <T> T readingFilesBy(final ToLongFunction<String> sizes, final Supplier<T> work) {
        return QueryFunctions.readingFilesBy(sizes, work);
    }

    /**
     * Runs {@code work} with VECTOR_DISTANCE and its fellows reading items' vectors from {@code search}: the vector
     * indexes of the database the statement runs in, through their models (computers/docs/design/ai.md).
     */
    public static <T> T searchingBy(final IVectorSearch search, final Supplier<T> work) {
        return QueryFunctions.searchingBy(search, work);
    }

    /** What {@code query} answers. */
    public QueryTable run(final IqlSelect query) {
        return select(query, Map.of(), null);
    }

    /** What {@code query} answers, with what it read on the way noted in {@code into}, as an EXPLAIN shows it. */
    public QueryTable run(final IqlSelect query, final QueryReads into) {
        this.reads = into;
        try {
            final QueryTable answer = select(query, Map.of(), null);
            into.answered(answer.rows().size());
            return answer;
        } finally {
            this.reads = null;
        }
    }

    /** What {@code expr} works out to with no table: a value an INSERT writes. */
    public IqlValue value(final IqlExpr expr) {
        final Frame none = new Frame(List.of(), List.of());
        return eval(expr, new Scope(none, new IqlValue[0], null, null, Map.of()));
    }

    /**
     * Each row of {@code table}, as {@code alias} names it, that {@code where} keeps (every row when null): its place
     * in the table, and {@code values} worked out of it, as an UPDATE's and a DELETE's rows are found.
     */
    public List<Matched> rowsWhere(final QueryTable table, final String alias, @Nullable final IqlExpr where,
                                   final List<IqlExpr> values) {
        final List<Col> columns = new ArrayList<>();
        for (final String column : table.columns()) {
            columns.add(new Col(alias, column));
        }
        final Frame frame = new Frame(columns, List.of());
        final List<Matched> out = new ArrayList<>();
        for (int r = 0; r < table.rows().size(); r++) {
            final Scope scope = new Scope(frame, table.rows().get(r).toArray(new IqlValue[0]), null, null, Map.of());
            if (where == null || eval(where, scope).truth()) {
                final List<IqlValue> worked = new ArrayList<>(values.size());
                for (final IqlExpr value : values) {
                    worked.add(eval(value, scope));
                }
                out.add(new Matched(r, worked));
            }
        }
        return out;
    }

    /**
     * A row a condition kept.
     *
     * @param row    its place in its table
     * @param values what was worked out of it
     */
    public record Matched(int row, List<IqlValue> values) {
    }

    private QueryTable select(final IqlSelect query, final Map<String, QueryTable> outerCtes,
                              @Nullable final Scope outer) {
        if (++depth > MOST_DEPTH) {
            depth = 0;
            throw new QueryError(QueryTexts.TOO_DEEP.with(MOST_DEPTH));
        }
        try {
            final Map<String, QueryTable> ctes = new HashMap<>(outerCtes);
            for (final IqlSelect.Cte cte : query.with()) {
                ctes.put(cte.name().toLowerCase(Locale.ROOT), select(cte.query(), ctes, outer));
            }
            final Frame frame = from(query.from(), ctes, outer);
            final List<Scope> units = units(query, frame, ctes, outer);
            // A vector search shows what it ordered by: each row's distance, and what made it alike.
            final IqlExpr.Call vector = depth == 1 ? vectorOrder(query) : null;
            final List<String> names = new ArrayList<>(names(query.columns(), frame));
            if (vector != null) {
                names.add(DISTANCE_COLUMN);
                names.add(ALIKE_COLUMN);
            }
            final List<Projected> projected = new ArrayList<>(units.size());
            for (final Scope unit : units) {
                final List<IqlValue> values = new ArrayList<>(project(query.columns(), unit));
                if (vector != null) {
                    values.add(eval(vector, unit));
                    values.add(eval(new IqlExpr.Call(QueryFunctions.VECTOR_ALIKE, vector.arguments()), unit));
                }
                projected.add(new Projected(values, sortKeys(query.orderBy(), names, values, unit)));
            }
            final List<Projected> kept = query.distinct() ? distinct(projected) : projected;
            if (!query.orderBy().isEmpty()) {
                kept.sort(order(query.orderBy()));
                if (outermost()) {
                    reads.sorted(kept.size());
                }
            }
            /*
             * How many rows to show is the outermost query's to cut: a WITH or a subquery keeps every row its own
             * LIMIT allows, up to a bound against runaway work, or a sum over it would come out short.
             */
            final long most = depth == 1 ? mostRows : INNER_MOST_ROWS;
            final long limit = query.limit() < 0 ? most : Math.min(query.limit(), most);
            final List<List<IqlValue>> rows = new ArrayList<>();
            for (int i = 0; i < kept.size() && i < limit; i++) {
                rows.add(kept.get(i).values());
            }
            return new QueryTable(names, QueryTable.typesOf(names.size(), rows), rows);
        } finally {
            depth = Math.max(0, depth - 1);
        }
    }

    /*
     * The VECTOR_DISTANCE a query is first ordered by and does not show itself, as the Prophet Database's vector search
     * writes it ({@code ORDER BY VECTOR_DISTANCE(item, 'diamond_pickaxe')}); none for any other query.
     */
    @Nullable
    private static IqlExpr.Call vectorOrder(final IqlSelect query) {
        if (query.orderBy().isEmpty() || !(query.orderBy().getFirst().expr() instanceof IqlExpr.Call call)
                || !QueryFunctions.VECTOR_DISTANCE.equals(call.function())) {
            return null;
        }
        for (final IqlSelect.Item item : query.columns()) {
            if (item.expr().equals(call)) {
                return null;
            }
        }
        return call;
    }

    /* The rows WHERE keeps, as scopes: each row, or each group of them HAVING keeps when the query sums. */
    private List<Scope> units(final IqlSelect query, final Frame frame, final Map<String, QueryTable> ctes,
                              @Nullable final Scope outer) {
        final List<IqlValue[]> rows = new ArrayList<>();
        for (final IqlValue[] row : frame.rows()) {
            if (query.where() == null || eval(query.where(), new Scope(frame, row, null, outer, ctes)).truth()) {
                rows.add(row);
            }
        }
        final boolean grouped = !query.groupBy().isEmpty() || sums(query);
        if (outermost() && query.where() != null) {
            reads.filtered(rows.size());
        }
        final List<Scope> units = new ArrayList<>();
        if (!grouped) {
            for (final IqlValue[] row : rows) {
                units.add(new Scope(frame, row, null, outer, ctes));
            }
            return units;
        }
        final Map<List<Key>, List<IqlValue[]>> groups = new LinkedHashMap<>();
        for (final IqlValue[] row : rows) {
            final Scope scope = new Scope(frame, row, null, outer, ctes);
            final List<Key> key = new ArrayList<>();
            for (final IqlExpr by : query.groupBy()) {
                key.add(new Key(eval(by, scope)));
            }
            groups.computeIfAbsent(key, k -> new ArrayList<>()).add(row);
        }
        // A query that sums with no GROUP BY sums every row, even none, into one group.
        if (groups.isEmpty() && query.groupBy().isEmpty()) {
            groups.put(List.of(), List.of());
        }
        if (outermost()) {
            reads.grouped(groups.size());
        }
        for (final List<IqlValue[]> group : groups.values()) {
            final IqlValue[] first = group.isEmpty() ? frame.empty() : group.getFirst();
            final Scope scope = new Scope(frame, first, group, outer, ctes);
            if (query.having() == null || eval(query.having(), scope).truth()) {
                units.add(scope);
            }
        }
        return units;
    }

    /* The tables read, joined: the first, each next one's rows matched to every row so far. */
    private Frame from(final List<IqlSelect.Source> sources, final Map<String, QueryTable> ctes,
                       @Nullable final Scope outer) {
        if (sources.isEmpty()) {
            final List<IqlValue[]> one = new ArrayList<>();
            one.add(new IqlValue[0]);
            return new Frame(List.of(), one);
        }
        Frame frame = load(sources.getFirst(), ctes, outer);
        for (int i = 1; i < sources.size(); i++) {
            frame = join(frame, sources.get(i), ctes, outer);
        }
        if (sources.size() > 1 && outermost()) {
            reads.joined(frame.rows().size());
        }
        return frame;
    }

    private Frame join(final Frame left, final IqlSelect.Source next, final Map<String, QueryTable> ctes,
                       @Nullable final Scope outer) {
        final Frame right = load(next, ctes, outer);
        final List<Col> columns = new ArrayList<>(left.columns());
        columns.addAll(right.columns());
        final Frame shape = new Frame(columns, List.of());
        final List<IqlValue[]> rows = new ArrayList<>();
        for (final IqlValue[] l : left.rows()) {
            boolean matched = false;
            for (final IqlValue[] r : right.rows()) {
                final IqlValue[] row = concat(l, r);
                if (next.on() == null || eval(next.on(), new Scope(shape, row, null, outer, ctes)).truth()) {
                    rows.add(row);
                    matched = true;
                    scanned(rows.size());
                }
            }
            if (!matched && next.join() == IqlSelect.JoinKind.LEFT) {
                rows.add(concat(l, right.empty()));
                scanned(rows.size());
            }
        }
        return new Frame(columns, rows);
    }

    /* Whether what is read now belongs to the query itself, not a subquery nor a WITH, and is being noted. */
    private boolean outermost() {
        return reads != null && depth == 1;
    }

    private void scanned(final int rows) {
        if (rows > MOST_SCANNED && rows > mostScanned()) {
            throw new QueryError(QueryTexts.TOO_MANY_ROWS.with(mostScanned));
        }
    }

    /* Counts that much more worked out, over the whole run, and refuses a query that would go on past its share. */
    private void worked(final long more) {
        steps += more;
        if (steps > (long) MOST_SCANNED * STEPS_A_ROW && steps > (long) mostScanned() * STEPS_A_ROW) {
            throw new QueryError(QueryTexts.TOO_MUCH_WORK.with((long) mostScanned * STEPS_A_ROW));
        }
    }

    /* How many joined rows the query may read, asked where it is taken further only once it reads that far. */
    private int mostScanned() {
        if (mostScanned < 0) {
            mostScanned = Math.max(MOST_SCANNED, further.getAsInt());
        }
        return mostScanned;
    }

    /*
     * What a subquery answers for the row {@code scope} is on. One that never asked that row, nor any around it, for a
     * column answers the same for every row, so it is run once: only in the outermost query, whose named queries are
     * worked out once, since a deeper one's may themselves be of the row outside.
     */
    private QueryTable subquery(final IqlSelect query, final Scope scope) {
        final QueryTable known = settled.get(query);
        if (known != null) {
            return known;
        }
        final boolean[] asked = new boolean[1];
        final QueryTable answer = select(query, scope.ctes(), scope.watched(asked));
        if (!asked[0] && depth <= 1) {
            settled.put(query, answer);
        }
        return answer;
    }

    private Frame load(final IqlSelect.Source from, final Map<String, QueryTable> ctes, @Nullable final Scope outer) {
        final QueryTable table;
        if (from.subquery() != null) {
            table = select(from.subquery(), ctes, outer);
        } else {
            final QueryTable named = from.database() == null && from.table() != null
                    ? ctes.get(from.table().toLowerCase(Locale.ROOT)) : null;
            table = named != null ? named : source.table(from.database(), from.table());
            if (table == null) {
                throw new QueryError(QueryTexts.NO_SUCH_TABLE.with(from.database() == null ? from.table()
                        : from.database() + "." + from.table()));
            }
            if (reads != null && named == null) {
                reads.scan(from.database(), from.table(), table.rows().size());
            }
        }
        final List<Col> columns = new ArrayList<>();
        for (final String column : table.columns()) {
            columns.add(new Col(from.alias(), column));
        }
        final List<IqlValue[]> rows = new ArrayList<>(table.rows().size());
        for (final List<IqlValue> row : table.rows()) {
            rows.add(row.toArray(new IqlValue[0]));
        }
        scanned(rows.size());
        worked(rows.size());
        return new Frame(columns, rows);
    }

    private List<IqlValue> project(final List<IqlSelect.Item> items, final Scope unit) {
        final List<IqlValue> values = new ArrayList<>();
        for (final IqlSelect.Item item : items) {
            if (item.expr() instanceof IqlExpr.Star star) {
                for (int c = 0; c < unit.frame().columns().size(); c++) {
                    if (star.table() == null || unit.frame().columns().get(c).table()
                            .equalsIgnoreCase(star.table())) {
                        values.add(unit.row()[c]);
                    }
                }
            } else {
                values.add(eval(item.expr(), unit));
            }
        }
        return values;
    }

    private static List<String> names(final List<IqlSelect.Item> items, final Frame frame) {
        final List<String> names = new ArrayList<>();
        for (final IqlSelect.Item item : items) {
            if (item.expr() instanceof IqlExpr.Star star) {
                for (final Col col : frame.columns()) {
                    if (star.table() == null || col.table().equalsIgnoreCase(star.table())) {
                        names.add(col.name());
                    }
                }
            } else {
                names.add(item.alias() != null ? item.alias() : nameOf(item.expr()));
            }
        }
        return names;
    }

    private static String nameOf(final IqlExpr expr) {
        return switch (expr) {
            case IqlExpr.Column column -> column.name();
            case IqlExpr.Aggregate sum -> sum.function().toLowerCase(Locale.ROOT);
            case IqlExpr.Call call -> call.function().toLowerCase(Locale.ROOT);
            default -> "expr";
        };
    }

    /* What each ORDER BY sorts this row by: a result column by its name or its place, or anything of the row. */
    private List<IqlValue> sortKeys(final List<IqlSelect.Order> orders, final List<String> names,
                                    final List<IqlValue> values, final Scope unit) {
        final List<IqlValue> keys = new ArrayList<>(orders.size());
        for (final IqlSelect.Order order : orders) {
            final IqlExpr by = order.expr();
            if (by instanceof IqlExpr.Literal literal && literal.value() instanceof IqlValue.Int place
                    && place.value() >= 1 && place.value() <= values.size()) {
                keys.add(values.get((int) place.value() - 1));
                continue;
            }
            if (by instanceof IqlExpr.Column column && column.table() == null) {
                final int at = indexOf(names, column.name());
                if (at >= 0 && unit.frame().find(null, column.name()) < 0) {
                    keys.add(values.get(at));
                    continue;
                }
            }
            keys.add(eval(by, unit));
        }
        return keys;
    }

    private static int indexOf(final List<String> names, final String name) {
        for (int i = 0; i < names.size(); i++) {
            if (names.get(i).equalsIgnoreCase(name)) {
                return i;
            }
        }
        return -1;
    }

    private static Comparator<Projected> order(final List<IqlSelect.Order> orders) {
        return (a, b) -> {
            for (int i = 0; i < orders.size(); i++) {
                final int c = IqlValue.sorted(a.keys().get(i), b.keys().get(i));
                if (c != 0) {
                    return orders.get(i).descending() ? -c : c;
                }
            }
            return 0;
        };
    }

    private static List<Projected> distinct(final List<Projected> rows) {
        final Set<List<Key>> seen = new LinkedHashSet<>();
        final List<Projected> out = new ArrayList<>();
        for (final Projected row : rows) {
            final List<Key> key = new ArrayList<>();
            for (final IqlValue value : row.values()) {
                key.add(new Key(value));
            }
            if (seen.add(key)) {
                out.add(row);
            }
        }
        return out;
    }

    private static boolean sums(final IqlSelect query) {
        for (final IqlSelect.Item item : query.columns()) {
            if (aggregates(item.expr())) {
                return true;
            }
        }
        return query.having() != null && aggregates(query.having());
    }

    /* Whether {@code expr} sums a group anywhere in it, a subquery's own sums aside. */
    private static boolean aggregates(final IqlExpr expr) {
        return switch (expr) {
            case IqlExpr.Aggregate sum -> true;
            case IqlExpr.Unary unary -> aggregates(unary.operand());
            case IqlExpr.Binary binary -> aggregates(binary.left()) || aggregates(binary.right());
            case IqlExpr.Call call -> call.arguments().stream().anyMatch(QueryEvaluator::aggregates);
            case IqlExpr.Case c -> c.branches().stream().anyMatch(w -> aggregates(w.when()) || aggregates(w.then()))
                    || c.otherwise() != null && aggregates(c.otherwise())
                    || c.operand() != null && aggregates(c.operand());
            case IqlExpr.Between between -> aggregates(between.value()) || aggregates(between.low())
                    || aggregates(between.high());
            case IqlExpr.IsNull isNull -> aggregates(isNull.value());
            case IqlExpr.In in -> aggregates(in.value()) || in.list().stream().anyMatch(QueryEvaluator::aggregates);
            default -> false;
        };
    }

    private IqlValue eval(final IqlExpr expr, final Scope scope) {
        worked(1L);
        return switch (expr) {
            case IqlExpr.Literal literal -> literal.value();
            case IqlExpr.Parameter parameter -> {
                final IqlValue given = parameters.get(parameter.name().toLowerCase(Locale.ROOT));
                if (given == null) {
                    throw new QueryError(QueryTexts.NO_PARAMETER.with(parameter.name()));
                }
                yield given;
            }
            case IqlExpr.Column column -> scope.resolve(column);
            case IqlExpr.Star star -> throw new QueryError(QueryTexts.EXPECTED.with(QueryTexts.AN_EXPRESSION.text(),
                    "*"));
            case IqlExpr.Unary unary -> unary(unary, scope);
            case IqlExpr.Binary binary -> binary(binary, scope);
            case IqlExpr.Call call -> {
                final List<IqlValue> args = new ArrayList<>();
                for (final IqlExpr arg : call.arguments()) {
                    args.add(eval(arg, scope));
                }
                yield QueryFunctions.call(call.function(), args);
            }
            case IqlExpr.Aggregate sum -> aggregate(sum, scope);
            case IqlExpr.Case c -> caseOf(c, scope);
            case IqlExpr.In in -> in(in, scope);
            case IqlExpr.Exists exists -> IqlValue.of(!subquery(exists.subquery(), scope).rows()
                    .isEmpty() != exists.negated());
            case IqlExpr.Scalar scalar -> {
                final QueryTable answer = subquery(scalar.subquery(), scope);
                if (answer.rows().size() > 1) {
                    throw new QueryError(QueryTexts.SCALAR_ROWS.text());
                }
                yield answer.rows().isEmpty() || answer.rows().getFirst().isEmpty() ? IqlValue.NULL
                        : answer.rows().getFirst().getFirst();
            }
            case IqlExpr.Between between -> {
                final IqlValue value = eval(between.value(), scope);
                final IqlValue low = eval(between.low(), scope);
                final IqlValue high = eval(between.high(), scope);
                if (value.isNull() || low.isNull() || high.isNull()) {
                    yield IqlValue.NULL;
                }
                yield IqlValue.of((value.compareTo(low) >= 0 && value.compareTo(high) <= 0) != between.negated());
            }
            case IqlExpr.IsNull isNull -> IqlValue.of(eval(isNull.value(), scope).isNull() != isNull.negated());
        };
    }

    private IqlValue unary(final IqlExpr.Unary unary, final Scope scope) {
        final IqlValue value = eval(unary.operand(), scope);
        if (value.isNull()) {
            return IqlValue.NULL;
        }
        return switch (unary.op()) {
            case "NOT" -> IqlValue.of(!value.truth());
            case "-" -> value.type() == IqlType.INT ? IqlValue.of(-(long) value.number())
                    : IqlValue.of(-value.number());
            default -> value;
        };
    }

    private IqlValue binary(final IqlExpr.Binary binary, final Scope scope) {
        switch (binary.op()) {
            case "AND" -> {
                final IqlValue left = eval(binary.left(), scope);
                if (!left.isNull() && !left.truth()) {
                    return IqlValue.FALSE;
                }
                final IqlValue right = eval(binary.right(), scope);
                return left.isNull() || right.isNull() ? (right.isNull() || right.truth() ? IqlValue.NULL
                        : IqlValue.FALSE) : IqlValue.of(right.truth());
            }
            case "OR" -> {
                final IqlValue left = eval(binary.left(), scope);
                if (left.truth()) {
                    return IqlValue.TRUE;
                }
                final IqlValue right = eval(binary.right(), scope);
                return right.truth() ? IqlValue.TRUE : left.isNull() || right.isNull() ? IqlValue.NULL
                        : IqlValue.FALSE;
            }
            case "LIKE" -> {
                final IqlValue left = eval(binary.left(), scope);
                final IqlValue right = eval(binary.right(), scope);
                return left.isNull() || right.isNull() ? IqlValue.NULL
                        : IqlValue.of(QueryFunctions.likeValue(left, right.shown()));
            }
            case "=", "<>", "<", ">", "<=", ">=" -> {
                return QueryFunctions.compare(binary.op(), eval(binary.left(), scope), eval(binary.right(), scope));
            }
            default -> {
                return QueryFunctions.arithmetic(binary.op(), eval(binary.left(), scope),
                        eval(binary.right(), scope));
            }
        }
    }

    private IqlValue aggregate(final IqlExpr.Aggregate sum, final Scope scope) {
        if (scope.group() == null) {
            throw new QueryError(QueryTexts.AGGREGATE_HERE.with(sum.function()));
        }
        if (sum.argument() == null) {
            return IqlValue.of((long) scope.group().size());
        }
        final List<IqlValue> values = new ArrayList<>();
        final Set<Key> seen = new LinkedHashSet<>();
        for (final IqlValue[] row : scope.group()) {
            final IqlValue value = eval(sum.argument(), new Scope(scope.frame(), row, null, scope.outer(),
                    scope.ctes()));
            if (!value.isNull() && (!sum.distinct() || seen.add(new Key(value)))) {
                values.add(value);
            }
        }
        return switch (sum.function()) {
            case "COUNT" -> IqlValue.of((long) values.size());
            case "SUM" -> values.isEmpty() ? IqlValue.NULL : total(values);
            case "AVG" -> values.isEmpty() ? IqlValue.NULL
                    : IqlValue.of(values.stream().mapToDouble(IqlValue::number).sum() / values.size());
            case "MIN" -> values.stream().min(IqlValue::sorted).orElse(IqlValue.NULL);
            case "MAX" -> values.stream().max(IqlValue::sorted).orElse(IqlValue.NULL);
            default -> IqlValue.NULL;
        };
    }

    private static IqlValue total(final List<IqlValue> values) {
        if (values.stream().allMatch(value -> value.type() == IqlType.INT)) {
            long whole = 0L;
            for (final IqlValue value : values) {
                whole += (long) value.number();
            }
            return IqlValue.of(whole);
        }
        return IqlValue.of(values.stream().mapToDouble(IqlValue::number).sum());
    }

    private IqlValue caseOf(final IqlExpr.Case c, final Scope scope) {
        final IqlValue operand = c.operand() == null ? null : eval(c.operand(), scope);
        for (final IqlExpr.When branch : c.branches()) {
            final IqlValue when = eval(branch.when(), scope);
            if (operand == null ? when.truth() : operand.same(when)) {
                return eval(branch.then(), scope);
            }
        }
        return c.otherwise() == null ? IqlValue.NULL : eval(c.otherwise(), scope);
    }

    private IqlValue in(final IqlExpr.In in, final Scope scope) {
        final IqlValue value = eval(in.value(), scope);
        if (value.isNull()) {
            return IqlValue.NULL;
        }
        final List<IqlValue> candidates = new ArrayList<>();
        if (in.subquery() != null) {
            for (final List<IqlValue> row : subquery(in.subquery(), scope).rows()) {
                candidates.add(row.isEmpty() ? IqlValue.NULL : row.getFirst());
            }
            worked(candidates.size());
        } else {
            for (final IqlExpr each : in.list()) {
                candidates.add(eval(each, scope));
            }
        }
        for (final IqlValue candidate : candidates) {
            if (value.same(candidate)) {
                return IqlValue.of(!in.negated());
            }
        }
        return IqlValue.of(in.negated());
    }

    private static IqlValue[] concat(final IqlValue[] left, final IqlValue[] right) {
        final IqlValue[] row = Arrays.copyOf(left, left.length + right.length);
        System.arraycopy(right, 0, row, left.length, right.length);
        return row;
    }

    /* A column of the rows read: the name its table goes by in the query, and its own. */
    private record Col(String table, String name) {
    }

    /* The rows read so far and their columns. */
    private record Frame(List<Col> columns, List<IqlValue[]> rows) {

        /* The place of the column {@code name} of {@code table} (any when null); -1 for none, -2 for several. */
        int find(@Nullable final String table, final String name) {
            int found = -1;
            for (int i = 0; i < columns.size(); i++) {
                final Col col = columns.get(i);
                if (col.name().equalsIgnoreCase(name) && (table == null || col.table().equalsIgnoreCase(table))) {
                    if (found >= 0) {
                        return -2;
                    }
                    found = i;
                }
            }
            return found;
        }

        /* A row of none for every column, as a left join's unmatched side. */
        IqlValue[] empty() {
            final IqlValue[] row = new IqlValue[columns.size()];
            Arrays.fill(row, IqlValue.NULL);
            return row;
        }
    }

    /*
     * Where an expression is worked out: the rows' columns, this row, its group when summing, and the outer row. A
     * scope a subquery runs in is also told whether it was asked for anything, by itself or by one outside it.
     */
    private record Scope(Frame frame, IqlValue[] row, @Nullable List<IqlValue[]> group, @Nullable Scope outer,
                         Map<String, QueryTable> ctes, boolean @Nullable [] asked) {

        Scope(final Frame frame, final IqlValue[] row, @Nullable final List<IqlValue[]> group,
              @Nullable final Scope outer, final Map<String, QueryTable> ctes) {
            this(frame, row, group, outer, ctes, null);
        }

        /* This scope, noting in {@code asked} that something was asked of it. */
        Scope watched(final boolean[] asked) {
            return new Scope(frame, row, group, outer, ctes, asked);
        }

        IqlValue resolve(final IqlExpr.Column column) {
            if (asked != null) {
                asked[0] = true;
            }
            final int at = frame.find(column.table(), column.name());
            if (at == -2) {
                throw new QueryError(QueryTexts.AMBIGUOUS_COLUMN.with(column.name(), column.name()));
            }
            if (at >= 0) {
                return at < row.length ? row[at] : IqlValue.NULL;
            }
            if (outer != null) {
                return outer.resolve(column);
            }
            throw new QueryError(QueryTexts.NO_SUCH_COLUMN.with(column.table() == null ? column.name()
                    : column.table() + "." + column.name()));
        }
    }

    /* A result row before its order: its values, and what it sorts by. */
    private record Projected(List<IqlValue> values, List<IqlValue> keys) {
    }

    /* A value as groups and DISTINCT tell values apart: the same number or the same text, whatever its case. */
    private record Key(IqlValue value) {

        @Override
        public boolean equals(final Object other) {
            return other instanceof Key key && (value.isNull() ? key.value().isNull()
                    : value.same(key.value()) && value.type() == key.value().type());
        }

        @Override
        public int hashCode() {
            return value.isNull() ? 0 : value.shown().toLowerCase(Locale.ROOT).hashCode();
        }
    }
}
