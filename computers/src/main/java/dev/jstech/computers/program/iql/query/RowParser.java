/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql.query;

import dev.jstech.computers.program.iql.IqlDeviceStatement;
import dev.jstech.computers.program.iql.IqlKineticsStatement;
import dev.jstech.computers.program.iql.IqlPowerStatement;
import dev.jstech.computers.workshop.UpdateAction;
import dev.jstech.core.text.Text;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.jetbrains.annotations.Nullable;

/**
 * Reads the statements on databases, tables and rows (computers/docs/design/databases.md), each with the same grammar
 * of names, values and queries a QUERY has. {@link #isRow} tells them from the item verbs and the saved objects'
 * statements by their shape, so neither is ever read as the other.
 *
 * <p>Pure: no part of the game.
 */
public final class RowParser {

    private final QueryParser in;

    /* The system tables a statement of their own writes, which UPDATE ... SET reaches as it always has. */
    private static final Set<String> SPECIAL_UPDATES = Set.of(IqlPowerStatement.TABLE, IqlKineticsStatement.TABLE,
            IqlDeviceStatement.TRAINS, IqlDeviceStatement.SCHEDULE);
    /* The first words of a statement on a trigger. */
    private static final Pattern TRIGGER_HEAD = Pattern.compile("(?i)\\s*(CREATE|DROP)\\s+TRIGGER\\b");
    /* CREATE TRIGGER name AFTER|FOR INSERT|UPDATE|DELETE ON table AS body. */
    private static final Pattern CREATE_TRIGGER = Pattern.compile(
            "(?is)\\s*CREATE\\s+TRIGGER\\s+([A-Za-z_][\\w.]*)\\s+(?:AFTER|FOR)\\s+(INSERT|UPDATE|DELETE)\\s+ON\\s+"
                    + "([A-Za-z_][\\w.]*)\\s+AS\\s+(.+?)\\s*;?\\s*");
    /* DROP TRIGGER name. */
    private static final Pattern DROP_TRIGGER =
            Pattern.compile("(?i)\\s*DROP\\s+TRIGGER\\s+([A-Za-z_][\\w.]*)\\s*;?\\s*");

    private RowParser(final String statement, final IqlDialect dialect) {
        this.in = new QueryParser(statement, dialect);
    }

    /**
     * Whether {@code statement} is one of these: CREATE, ALTER, DROP or TRUNCATE of a DATABASE or a TABLE, CREATE
     * INDEX, USE, INSERT INTO, UPDATE ... SET column = value, DELETE FROM, BEGIN, COMMIT or ROLLBACK. An UPDATE of an
     * item, which sets what a card does to it ({@code UPDATE iron_sword SET REPAIR}), is the item verbs'.
     */
    public static boolean isRow(final String statement) {
        // A trigger's body is any statement at all, so a trigger is told by its first words before anything is read.
        if (TRIGGER_HEAD.matcher(statement).lookingAt()) {
            return true;
        }
        final List<QueryLexer.Token> words;
        try {
            words = QueryLexer.lex(statement);
        } catch (final QueryError unreadable) {
            return false;
        }
        if (words.size() < 2) {
            return false;
        }
        final QueryLexer.Token first = words.get(0);
        final QueryLexer.Token second = words.get(1);
        if (first.is("BEGIN") || first.is("COMMIT") || first.is("ROLLBACK")) {
            return words.size() <= 4;
        }
        if (first.is("CREATE")) {
            return second.is("DATABASE") || second.is("TABLE") || second.is("INDEX") || second.is("VECTOR");
        }
        if (first.is("ALTER") || first.is("DROP")) {
            return second.is("DATABASE") || second.is("TABLE") || second.is("INDEX");
        }
        if (first.is("TRUNCATE")) {
            return second.is("DATABASE") || second.is("TABLE");
        }
        if (first.is("USE")) {
            return second.kind() == QueryLexer.Kind.WORD && words.size() == 3;
        }
        if (first.is("INSERT")) {
            return second.is("INTO");
        }
        if (first.is("DELETE")) {
            return second.is("FROM");
        }
        if (first.is("UPDATE") && second.kind() == QueryLexer.Kind.WORD
                && !SPECIAL_UPDATES.contains(second.text().toLowerCase(Locale.ROOT))) {
            for (int i = 2; i < words.size(); i++) {
                if (words.get(i).is("SET")) {
                    // An item is set to what a card does to it, a word with nothing given to it; a column to a value.
                    return !setsAnAction(words, i + 1);
                }
                if (words.get(i).is("WITH")) {
                    return false;
                }
            }
        }
        return false;
    }

    /** {@code statement} read as one of these, in {@code dialect}'s words; an error says what is wrong and where. */
    public static RowStatement parse(final String statement, final IqlDialect dialect) {
        if (TRIGGER_HEAD.matcher(statement).lookingAt()) {
            return trigger(statement);
        }
        final RowParser parser = new RowParser(statement, dialect);
        final RowStatement read = parser.statement();
        parser.in.expect(QueryLexer.Kind.END, QueryTexts.END.text());
        return read;
    }

    /* Whether the word at {@code at}, after a SET, is a card's action rather than a column given a value. */
    private static boolean setsAnAction(final List<QueryLexer.Token> words, final int at) {
        return at + 1 < words.size() && UpdateAction.fromKeyword(words.get(at).text()).isPresent()
                && !words.get(at + 1).sign("=");
    }

    private RowStatement statement() {
        final QueryLexer.Token first = in.next();
        return switch (first.upper()) {
            case "BEGIN" -> {
                in.accept("TRANSACTION");
                in.accept("TRAN");
                yield new RowStatement.Transaction(RowStatement.Transaction.Kind.BEGIN);
            }
            case "COMMIT" -> {
                in.accept("TRANSACTION");
                yield new RowStatement.Transaction(RowStatement.Transaction.Kind.COMMIT);
            }
            case "ROLLBACK" -> {
                in.accept("TRANSACTION");
                yield new RowStatement.Transaction(RowStatement.Transaction.Kind.ROLLBACK);
            }
            case "CREATE" -> create();
            case "ALTER" -> alter();
            case "DROP" -> drop();
            case "TRUNCATE" -> truncate();
            case "USE" -> new RowStatement.Use(in.name());
            case "INSERT" -> insert();
            case "UPDATE" -> update();
            case "DELETE" -> delete();
            default -> throw in.expected(Text.literal("CREATE, ALTER, DROP, TRUNCATE, USE, INSERT, UPDATE or DELETE"));
        };
    }

    private RowStatement create() {
        if (in.accept("DATABASE")) {
            final String name = in.name();
            final List<String> on = new ArrayList<>();
            String logOn = null;
            if (in.accept("ON")) {
                do {
                    on.add(in.hostName());
                } while (in.acceptSign(","));
            }
            if (in.accept("LOG")) {
                in.word("ON");
                logOn = in.hostName();
            }
            return new RowStatement.CreateDatabase(name, on, logOn);
        }
        // The Prophet Database's vector index: CREATE VECTOR INDEX items_vec ON items (item) USING MODEL 'items-embed'.
        final boolean vector = in.accept("VECTOR");
        if (vector || in.accept("INDEX")) {
            if (vector) {
                in.word("INDEX");
            }
            final String name = in.name();
            in.word("ON");
            final RowStatement.TableName table = tableName();
            final List<String> columns = names();
            String model = "";
            if (vector) {
                in.word("USING");
                in.word("MODEL");
                model = in.name();
            }
            return new RowStatement.CreateIndex(name, table, columns, model);
        }
        in.word("TABLE");
        final RowStatement.TableName name = tableName();
        if (in.accept("AS")) {
            in.word("ITEMS");
            final List<RowStatement.ColumnSpec> extra = new ArrayList<>();
            if (in.acceptSign("(")) {
                do {
                    extra.add(column());
                } while (in.acceptSign(","));
                in.sign(")");
            }
            return new RowStatement.CreateTable(name, true, extra, List.of());
        }
        in.sign("(");
        final List<RowStatement.ColumnSpec> columns = new ArrayList<>();
        final List<String> primaryKey = new ArrayList<>();
        do {
            if (in.peek().is("PRIMARY")) {
                in.next();
                in.word("KEY");
                primaryKey.addAll(names());
            } else {
                final RowStatement.ColumnSpec column = column();
                columns.add(column);
                if (column.primaryKey()) {
                    primaryKey.add(column.name());
                }
            }
        } while (in.acceptSign(","));
        in.sign(")");
        return new RowStatement.CreateTable(name, false, columns, primaryKey);
    }

    /* A column as a table names it: its name, its type, and what it holds to. */
    private RowStatement.ColumnSpec column() {
        final String name = in.name();
        final QueryLexer.Token typed = in.peek();
        final IqlType type = IqlType.named(typed.text()).orElseThrow(() -> in.expected(Text.literal(
                "INT, REAL, TEXT, BOOL, TIME, ITEM or FILEPOINTER")));
        in.next();
        boolean primary = false;
        boolean notNull = false;
        boolean unique = false;
        IqlValue fallback = null;
        RowStatement.TableName references = null;
        String referenced = null;
        while (true) {
            if (in.accept("PRIMARY")) {
                in.word("KEY");
                primary = true;
                notNull = true;
            } else if (in.accept("NOT")) {
                in.word("NULL");
                notNull = true;
            } else if (in.accept("UNIQUE")) {
                unique = true;
            } else if (in.accept("DEFAULT")) {
                fallback = constant();
            } else if (in.accept("REFERENCES")) {
                references = tableName();
                referenced = referenced();
            } else {
                return new RowStatement.ColumnSpec(name, type, primary, notNull, unique, fallback, references,
                        referenced);
            }
        }
    }

    /* A value written in a definition: a number, a text, a truth or NULL. */
    private IqlValue constant() {
        final IqlExpr value = in.expr();
        if (value instanceof IqlExpr.Literal literal) {
            return literal.value();
        }
        if (value instanceof IqlExpr.Unary unary && "-".equals(unary.op())
                && unary.operand() instanceof IqlExpr.Literal literal) {
            return QueryFunctions.arithmetic("-", IqlValue.of(0L), literal.value());
        }
        throw in.expected(QueryTexts.A_NUMBER.text());
    }

    private RowStatement alter() {
        if (in.accept("INDEX")) {
            final String name = in.name();
            in.word("REBUILD");
            return new RowStatement.RebuildIndex(name);
        }
        if (in.accept("DATABASE")) {
            final String name = in.name();
            in.word("ADD");
            in.word("FILE");
            in.word("ON");
            return new RowStatement.AlterDatabase(name, in.hostName());
        }
        in.word("TABLE");
        final RowStatement.TableName name = tableName();
        if (in.accept("ADD")) {
            if (in.accept("CONSTRAINT")) {
                // A rule's name is read and not kept: a column has one reference, found by the column.
                in.name();
                in.word("FOREIGN");
                return reference(name);
            }
            if (in.accept("FOREIGN")) {
                return reference(name);
            }
            in.accept("COLUMN");
            return new RowStatement.AlterTable(name, column(), null);
        }
        in.word("DROP");
        in.accept("COLUMN");
        return new RowStatement.AlterTable(name, null, in.name());
    }

    /* The rest of ADD FOREIGN KEY: the column, and the one it takes its values from. */
    private RowStatement reference(final RowStatement.TableName of) {
        in.word("KEY");
        in.sign("(");
        final String column = in.name();
        in.sign(")");
        in.word("REFERENCES");
        final RowStatement.TableName to = tableName();
        return new RowStatement.AddReference(of, column, to, referenced());
    }

    /* The column a reference names in brackets after its table, or null for that table's key. */
    @Nullable
    private String referenced() {
        if (!in.peek().sign("(")) {
            return null;
        }
        in.sign("(");
        final String column = in.name();
        in.sign(")");
        return column;
    }

    private RowStatement drop() {
        if (in.accept("INDEX")) {
            return new RowStatement.DropIndex(in.name());
        }
        if (in.accept("DATABASE")) {
            final String name = in.name();
            return new RowStatement.DropDatabase(name, withItems());
        }
        in.word("TABLE");
        return new RowStatement.DropTable(tableName());
    }

    private RowStatement truncate() {
        if (in.accept("DATABASE")) {
            final String name = in.name();
            return new RowStatement.TruncateDatabase(name, withItems());
        }
        in.word("TABLE");
        return new RowStatement.TruncateTable(tableName());
    }

    private boolean withItems() {
        if (in.accept("WITH")) {
            in.word("ITEMS");
            return true;
        }
        return false;
    }

    private RowStatement insert() {
        in.word("INTO");
        final RowStatement.TableName table = tableName();
        final List<String> columns = in.peek().sign("(") ? names() : List.of();
        if (in.peek().is("QUERY") || in.peek().is("WITH")) {
            return new RowStatement.Insert(table, columns, List.of(), in.query());
        }
        in.word("VALUES");
        final List<List<IqlExpr>> rows = new ArrayList<>();
        do {
            in.sign("(");
            final List<IqlExpr> row = new ArrayList<>();
            do {
                row.add(in.expr());
            } while (in.acceptSign(","));
            in.sign(")");
            rows.add(row);
        } while (in.acceptSign(","));
        return new RowStatement.Insert(table, columns, rows, null);
    }

    private RowStatement update() {
        final RowStatement.TableName table = tableName();
        in.word("SET");
        final List<RowStatement.Assignment> set = new ArrayList<>();
        do {
            final String column = in.name();
            in.sign("=");
            set.add(new RowStatement.Assignment(column, in.expr()));
        } while (in.acceptSign(","));
        return new RowStatement.Update(table, set, where());
    }

    private RowStatement delete() {
        in.word("FROM");
        final RowStatement.TableName table = tableName();
        return new RowStatement.Delete(table, where());
    }

    @Nullable
    private IqlExpr where() {
        return in.accept("WHERE") ? in.expr() : null;
    }

    private RowStatement.TableName tableName() {
        final String first = in.name();
        if (in.acceptSign(".")) {
            return new RowStatement.TableName(first, in.name());
        }
        return new RowStatement.TableName(null, first);
    }

    /* A statement on a trigger, read by its words: its body is any statement, kept as written. */
    private static RowStatement trigger(final String statement) {
        final Matcher create = CREATE_TRIGGER.matcher(statement);
        if (create.matches()) {
            return new RowStatement.CreateTrigger(create.group(1),
                    RowStatement.TriggerEvent.valueOfWord(create.group(2)), dotted(create.group(3)),
                    create.group(4));
        }
        final Matcher drop = DROP_TRIGGER.matcher(statement);
        if (drop.matches()) {
            return new RowStatement.DropTrigger(dotted(drop.group(1)));
        }
        throw new QueryError(statement.strip().toUpperCase(Locale.ROOT).startsWith("DROP")
                ? QueryTexts.DROP_TRIGGER_SHAPE.text() : QueryTexts.TRIGGER_SHAPE.text());
    }

    /* {@code shop.ores} as its database and its table; a name with no dot, in the database in use. */
    private static RowStatement.TableName dotted(final String name) {
        final int dot = name.indexOf('.');
        return dot < 0 ? new RowStatement.TableName(null, name)
                : new RowStatement.TableName(name.substring(0, dot), name.substring(dot + 1));
    }

    /* A parenthesised list of names: (a, b, c). */
    private List<String> names() {
        in.sign("(");
        final List<String> names = new ArrayList<>();
        do {
            names.add(in.name());
        } while (in.acceptSign(","));
        in.sign(")");
        return names;
    }
}
