/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.machine.IqlTables;
import dev.jstech.computers.operation.payload.IsmsSchemaPayload;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

/** What stands at the left of the YourIQL Workbench: the server's pages, and its schemas under a filter. */
final class YourIqlNavigator {

    private final YourIqlWorkbenchApp app;
    private final DbTree tree;
    static final int WIDTH = 112;
    private static final int LINE = 13;
    private static final int TREE_TOP = 153;
    private static final String TREE_DATABASE = "db/";
    private static final String[] DIAL = {".XXX.", "X.X.X", "XXX.X", ".XXX."};

    YourIqlNavigator(final YourIqlWorkbenchApp app, final Consumer<DbTree.Node> opened,
                     final Consumer<DbTree.Node> right) {
        this.app = app;
        this.tree = new DbTree(node -> { }, opened, right);
    }

    DbTree tree() {
        return this.tree;
    }

    void draw(final PagePen pen, final UiContext ctx, final DbLook.Colours c, final int x, final int y, final int h) {
        pen.fill(x, y, WIDTH, h, c.side());
        DbGrid.Tiny.draw(pen, PagePen.say(YourIqlTexts.MANAGEMENT), x + 6, y + 6, c.dim());
        int at = y + 14;
        at = this.page(pen, c, YourIqlAdminPage.Kind.STATUS, NextgreQueryPage.BOLT, c.accent(), x, at);
        at = this.page(pen, c, YourIqlAdminPage.Kind.USERS, DbTree.sign(DbTree.Kind.ROLE), c.accent(), x, at);
        at = this.page(pen, c, YourIqlAdminPage.Kind.VARIABLES, DbTree.sign(DbTree.Kind.PROCEDURE), c.accent(), x, at);
        at = this.page(pen, c, YourIqlAdminPage.Kind.EXPORT, NextgreQueryPage.DISK, c.accent(), x, at);
        this.page(pen, c, YourIqlAdminPage.Kind.IMPORT, KnotHubLook.FOLDER, c.accent(), x, at);
        DbGrid.Tiny.draw(pen, PagePen.say(YourIqlTexts.PERFORMANCE), x + 6, y + 84, c.dim());
        at = this.page(pen, c, YourIqlAdminPage.Kind.DASHBOARD, DIAL, c.folder(), x, y + 92);
        this.page(pen, c, YourIqlAdminPage.Kind.SLOW, DbTree.sign(DbTree.Kind.TABLE), c.folder(), x, at);
        pen.fill(x, y + 121, WIDTH, 1, c.line());
        DbGrid.Tiny.draw(pen, PagePen.say(YourIqlTexts.SCHEMAS), x + 6, y + 127, c.dim());
        final String sought = this.app.fields().drawLive(pen, ctx, "schemas.filter", PagePen.say(
                YourIqlTexts.FILTER_OBJECTS), x + 5, y + 136, WIDTH - 10);
        this.tree.draw(pen, c, sought, x, y + TREE_TOP, WIDTH, h - TREE_TOP);
        pen.fill(x + WIDTH - 1, y, 1, h, c.line());
    }

    private int page(final PagePen pen, final DbLook.Colours c, final YourIqlAdminPage.Kind kind, final String[] sign,
                     final int colour, final int x, final int y) {
        final boolean on = this.app.shows(kind);
        if (on || pen.over(x, y, WIDTH - 1, LINE)) {
            pen.fill(x, y, WIDTH - 1, LINE, on ? c.pick() : PagePen.mix(c.side(), c.pick(), 0.4));
        }
        pen.glyph(sign, x + 11 - sign[0].length() / 2, y + 6 - sign.length / 2, colour);
        final String title = PagePen.say(kind.title());
        if (pen.smallW(title) <= WIDTH - 24) {
            pen.small(title, x + 20, y + 3, on ? c.onPick() : c.ink());
        } else {
            DbGrid.Tiny.draw(pen, title, x + 20, y + 4, on ? c.onPick() : c.ink());
        }
        pen.spot("page." + kind.name().toLowerCase(Locale.ROOT), x, y, WIDTH - 1, LINE, () -> this.app.open(kind));
        return y + LINE;
    }

    /** Makes the tree again of the server's schemas, the network's own last. */
    void grow(final IsmsSchemaPayload schema) {
        final DbTree.Node root = new DbTree.Node("", DbTree.Kind.NETWORK, "", "");
        schema.databases().stream().filter(one -> !one.name().equalsIgnoreCase(DbSession.MASTER))
                .forEach(one -> database(root, schema, one.name(), one.tables()));
        database(root, schema, DbSession.MASTER, schema.databases().stream().filter(one -> one.name()
                .equalsIgnoreCase(DbSession.MASTER)).findFirst().map(IsmsSchemaPayload.Db::tables).orElse(List.of()));
        this.tree.showUnder(root);
        if (this.tree.picked() == null) {
            final String first = root.children().getFirst().key();
            this.tree.open(first);
            this.tree.open(first + "/tables");
        }
    }

    private static void database(final DbTree.Node root, final IsmsSchemaPayload schema, final String name,
                                 final List<IsmsSchemaPayload.DbTable> tables) {
        final String key = TREE_DATABASE + name;
        final DbTree.Node out = root.with(new DbTree.Node(key, DbTree.Kind.DATABASE, name, name));
        final DbTree.Node all = out.with(new DbTree.Node(key + "/tables", DbTree.Kind.INDEX, PagePen.say(
                YourIqlTexts.TABLES), ""));
        for (final IsmsSchemaPayload.DbTable table : tables) {
            final DbTree.Node node = all.with(new DbTree.Node(key + "/t/" + table.name(), DbTree.Kind.TABLE,
                    table.name(), name + "." + table.name()));
            for (int i = 0; i < table.columns().size(); i++) {
                node.with(new DbTree.Node(node.key() + "/" + table.columns().get(i), table.is(i,
                        IsmsSchemaPayload.DbTable.KEY) ? DbTree.Kind.KEY : DbTree.Kind.COLUMN,
                        table.columns().get(i), table.columns().get(i)));
            }
        }
        if (name.equals(DbSession.MASTER)) {
            for (final String table : IqlTables.TABLES) {
                final DbTree.Node node = all.with(new DbTree.Node(key + "/s/" + table, DbTree.Kind.TABLE, table,
                        table));
                final List<String> columns = IqlTables.columnsOf(table);
                (columns == null ? List.<String>of() : columns).forEach(column -> node.with(new DbTree.Node(node.key()
                        + "/" + column, DbTree.Kind.COLUMN, column, column)));
            }
        }
        saved(out, key + "/views", DbTree.Kind.VIEW, YourIqlTexts.VIEWS, schema.views(), name);
        saved(out, key + "/procedures", DbTree.Kind.PROCEDURE, YourIqlTexts.PROCEDURES, schema.procedures(), name);
    }

    /* The saved objects of a schema: those named with it, and, in the network's own, those named with none. */
    private static void saved(final DbTree.Node under, final String key, final DbTree.Kind kind, final TextKey head,
                              final List<IsmsSchemaPayload.Saved> all, final String database) {
        final DbTree.Node out = under.with(new DbTree.Node(key, kind, PagePen.say(head), ""));
        all.stream().filter(one -> one.name().contains(".")
                ? one.name().toLowerCase(Locale.ROOT).startsWith(database.toLowerCase(Locale.ROOT) + ".")
                : database.equals(DbSession.MASTER)).forEach(one -> out.with(new DbTree.Node(key + "/" + one.name(),
                kind, one.name().substring(one.name().indexOf('.') + 1), one.name())));
    }
}
