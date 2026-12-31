/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.engine.nextgre.NextgreEngine;
import dev.jstech.computers.engine.nextgre.NextgrePlanView;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.machine.IqlTables;
import dev.jstech.computers.operation.payload.IsmsSchemaPayload;
import dev.jstech.computers.operation.payload.NextgreActionPayload;
import dev.jstech.computers.operation.payload.NextgreStudioPayload;
import dev.jstech.computers.os.KeptFields;
import dev.jstech.computers.program.iql.IqlTable;
import dev.jstech.computers.program.iql.query.IqlDialect;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * The Nextgre Planner Studio (computers/docs/design/databases.md), as the elephant's own administration tool is laid
 * out: the network's databases in a tree, and beside it the tabs of what is open, the dashboard, queries with their
 * rows, and the plans NextgreIQL made of them, drawn.
 */
public final class NextgreStudioApp implements IDesktopApp {

    private final DbSession session;
    private final DbFiles files;
    private final DbTree tree = new DbTree(node -> { }, this::opened, this::over);
    private final NextgreDashboard dashboard = new NextgreDashboard(this);
    private final List<Object> tabs = new ArrayList<>();
    private final List<Snippet> snippets = new ArrayList<>();
    private final TaskHits hits = new TaskHits();
    private final ContextMenu menu = new ContextMenu(130, 11);
    private final Every refresh = new Every(REFRESH_MS);
    private EditorFindBar find;
    private DbSheet searched;
    private OsSkin skin = OsSkin.fallback();
    private NextgreStudioPayload data;
    private List<String> roles = List.of();
    private int front;
    /** The statement asked to be planned and not answered for yet, or empty. */
    private String asked = "";
    private boolean asking;
    private boolean comparing;
    private boolean started;
    private Text said = Text.EMPTY;
    private boolean wrong;
    private int mouseX;
    private int mouseY;
    private int treeRight;

    /** The windows open now, each told what its network's planner answers. */
    private static final Set<NextgreStudioApp> OPEN = Collections.newSetFromMap(new WeakHashMap<>());
    private static final int MENUS_H = 14;
    private static final int TREE_W = 112;
    private static final int TABS_H = 16;
    private static final int STATUS_H = 14;
    private static final long REFRESH_MS = 3_000L;
    private static final long RUNNING_REFRESH_MS = 500L;
    /** Where the snippets a player added are kept: the path of each one's script, a line each. */
    private static final String SNIPPETS_FILE = "ProgramData/Nextgre/snippets.txt";
    private static final String TREE_NETWORK = "network";
    private static final String TREE_ENGINE = "engine";
    private static final String TREE_DATABASES = "databases";
    private static final String TREE_DATABASE = "db/";
    private static final List<Snippet> OWN = List.of(
            new Snippet(NextgreStudioTexts.CRAFT_AND_SEND, "CRAFT 64 rail TO this;"),
            new Snippet(NextgreStudioTexts.LOW_STOCK, "QUERY item, qty FROM items\nWHERE qty < 64\nORDER BY qty;"),
            new Snippet(NextgreStudioTexts.WHO_HOLDS, "QUERY server, item, qty FROM items\nWHERE item = 'iron_ingot';"),
            new Snippet(NextgreStudioTexts.BUSY, "QUERY id, item, state, moved, requested FROM master.crafting;"));

    /** A piece of a script put in with one press: one of the studio's own, or a script of the player's by its path. */
    record Snippet(String name, String text, String path) {

        Snippet(final TextKey name, final String text) {
            this(PagePen.say(name), text, "");
        }
    }

    public NextgreStudioApp(final IHostAddress host, final IHostAddress monitor) {
        this.session = new DbSession(host, monitor, IqlDialect.NEXTGRE, this::grown);
        this.files = new DbFiles(host, this);
        this.tabs.add(this.dashboard);
        this.newQuery("");
        OPEN.add(this);
    }

    /** What the network's NextgreIQL says, for the window that asked. */
    public static void accept(final NextgreStudioPayload payload) {
        List.copyOf(OPEN).stream().filter(app -> app.session.window() == payload.window())
                .forEach(app -> app.take(payload));
    }

    // what its pages ask of it

    DbSession session() {
        return this.session;
    }

    DbFiles files() {
        return this.files;
    }

    @Nullable
    NextgreStudioPayload data() {
        return this.data;
    }

    /** Who has a session on the engine, as its own table of them says. */
    List<String> roles() {
        return this.roles;
    }

    List<Snippet> snippets() {
        final List<Snippet> out = new ArrayList<>(OWN);
        out.addAll(this.snippets);
        return out;
    }

    void ask(final int action, final String arg) {
        this.asking = true;
        this.session.send(new NextgreActionPayload(this.session.host(), this.session.window(), action, arg));
    }

    void drop(final List<ContextMenu.Item> items, final int x, final int y) {
        PageMenus.drop(this.menu, items, x, y);
    }

    void run(final NextgreQueryPage page) {
        if (this.session.run(page.sheet())) {
            page.ran();
        }
    }

    /** Has the statement at the caret planned, and run too when {@code analyze}; the plan opens in a tab of its own. */
    void explain(final DbSheet sheet, final boolean analyze) {
        final String statement = NextgrePlanPage.bare(sheet.here());
        if (statement.isEmpty()) {
            return;
        }
        this.asked = statement;
        this.said = Text.EMPTY;
        this.ask(analyze ? NextgreActionPayload.EXPLAIN_ANALYZE : NextgreActionPayload.EXPLAIN, statement);
    }

    void openPlan(final int id) {
        this.comparing = false;
        this.asked = " ";
        this.ask(NextgreActionPayload.OPEN, Integer.toString(id));
    }

    void compareWith(final int id) {
        this.comparing = true;
        this.ask(NextgreActionPayload.OPEN, Integer.toString(id));
    }

    void find(final DbSheet sheet) {
        this.searched = sheet;
        this.find = new EditorFindBar(() -> this.searched.code.document(), () -> { });
        this.find.open(EditorFindBar.Mode.FIND);
    }

    /** Puts a snippet at the caret of a query: its own words, or what is in its script. */
    void insert(final DbSheet sheet, final Snippet snippet) {
        if (snippet.path().isEmpty()) {
            write(sheet, snippet.text());
        } else {
            this.files.read(snippet.path(), (words, there) -> {
                if (there) {
                    write(sheet, words);
                }
            });
        }
    }

    private static void write(final DbSheet sheet, final String words) {
        final String now = sheet.code.text();
        sheet.code.setText(now.isBlank() ? words : now.stripTrailing() + "\n\n" + words);
        sheet.dirty = true;
    }

    void newSnippet() {
        this.files.pick((path, words) -> {
            this.snippets.removeIf(one -> one.path().equals(path));
            this.snippets.add(new Snippet(leaf(path), words, path));
            this.files.write(SNIPPETS_FILE, String.join("\n", this.snippets.stream().map(Snippet::path).toList())
                    + "\n");
        });
    }

    private static String leaf(final String path) {
        final String name = path.substring(Math.max(path.lastIndexOf('/'), path.lastIndexOf('\\')) + 1);
        return name.contains(".") ? name.substring(0, name.lastIndexOf('.')) : name;
    }

    // tabs

    DbSheet newQuery(final String text) {
        final DbSheet sheet = this.session.sheet((database, number) -> GameText.resolve(
                NextgreStudioTexts.QUERY_OF.with(database, number)), text);
        this.tabs.add(new NextgreQueryPage(this, sheet));
        this.front = this.tabs.size() - 1;
        return sheet;
    }

    void openScript() {
        this.files.pick((path, words) -> {
            final DbSheet sheet = this.newQuery(words);
            sheet.path = path;
            sheet.dirty = false;
        });
    }

    private void close(final int index) {
        if (!(this.tabs.get(index) instanceof NextgreQueryPage query)) {
            if (this.tabs.get(index) instanceof NextgrePlanPage) {
                this.drop(index);
            }
            return;
        }
        final DesktopState desktop = DesktopScreen.current();
        if (query.sheet().dirty && !query.sheet().code.text().isBlank() && desktop != null) {
            desktop.notices().ask(this.title(), GameText.resolve(NextgreStudioTexts.CLOSE_ASKS.with(
                    query.sheet().title())), () -> this.drop(this.tabs.indexOf(query)));
        } else {
            this.drop(index);
        }
    }

    private void drop(final int index) {
        if (index < 0) {
            return;
        }
        if (this.tabs.get(index) instanceof NextgreQueryPage query) {
            this.session.drop(query.sheet());
        }
        this.tabs.remove(index);
        this.front = Math.max(0, Math.min(this.front > index ? this.front - 1 : this.front, this.tabs.size() - 1));
    }

    @Nullable
    private NextgreQueryPage query() {
        return this.tabs.get(this.front) instanceof NextgreQueryPage page ? page : null;
    }

    @Nullable
    private NextgrePlanPage planPage() {
        return this.tabs.get(this.front) instanceof NextgrePlanPage page ? page : null;
    }

    private String title(final Object tab) {
        return tab instanceof NextgreQueryPage page ? page.sheet().title()
                : tab instanceof NextgrePlanPage plan ? plan.title() : PagePen.say(NextgreStudioTexts.DASHBOARD);
    }

    // answers

    private void take(final NextgreStudioPayload answer) {
        this.asking = false;
        this.data = answer;
        if (!answer.message().isEmpty() || !answer.ok()) {
            this.said = answer.message();
            this.wrong = !answer.ok();
        }
        final NextgrePlanView plan = answer.plan().orElse(null);
        if (plan != null && this.comparing) {
            this.comparing = false;
            final NextgrePlanPage page = this.planPage();
            if (page != null) {
                page.compare(plan);
            }
            return;
        }
        if (plan == null && answer.table().isNone()) {
            return;
        }
        // A plan already open is looked at again as it stands now; one just asked for opens in a tab of its own.
        final NextgrePlanPage known = plan == null ? null : this.tabs.stream().filter(NextgrePlanPage.class::isInstance)
                .map(NextgrePlanPage.class::cast).filter(one -> one.plan() != null && one.plan().id() == plan.id())
                .findFirst().orElse(null);
        if (known != null) {
            known.show(plan, answer.table());
            if (!this.asked.isEmpty()) {
                this.front = this.tabs.indexOf(known);
            }
        } else if (!this.asked.isEmpty()) {
            this.tabs.add(new NextgrePlanPage(this, plan, answer.table()));
            this.front = this.tabs.size() - 1;
        }
        this.asked = "";
        this.grown();
    }

    private void refresh() {
        final NextgrePlanPage page = this.planPage();
        this.session.send(new NextgreActionPayload(this.session.host(), this.session.window(),
                NextgreActionPayload.REFRESH, page == null || page.plan() == null ? "" : Integer.toString(
                page.plan().id())));
    }

    private void start() {
        this.started = true;
        // A session of its own on the engine, in the database its status bar says, whatever another program chose.
        this.session.aside("USE " + this.session.database(), reply -> this.askRoles());
        this.session.askSchema();
        this.refresh();
        this.files.read(SNIPPETS_FILE, (words, there) -> {
            if (there) {
                words.lines().map(String::strip).filter(line -> !line.isEmpty())
                        .forEach(path -> this.snippets.add(new Snippet(leaf(path), "", path)));
            }
        });
    }

    private void askRoles() {
        this.session.aside("QUERY who FROM master.sessions", reply -> {
            this.roles = reply.answer().rows().stream().filter(row -> !row.isEmpty()).map(List::getFirst).distinct()
                    .sorted().toList();
            this.grown();
        });
    }

    // the tree

    /* Makes the tree again of what is known of the network now. */
    private void grown() {
        final IsmsSchemaPayload schema = this.session.schema();
        final DbTree.Node network = new DbTree.Node(TREE_NETWORK, DbTree.Kind.NETWORK, schema == null ? ""
                : GameText.resolve(schema.network()), "");
        final DbTree.Node engine = network.with(new DbTree.Node(TREE_ENGINE, DbTree.Kind.ENGINE, this.engineName(),
                ""));
        if (schema != null) {
            final List<IsmsSchemaPayload.Db> databases = schema.databases();
            final boolean own = databases.stream().anyMatch(one -> one.name().equalsIgnoreCase(DbSession.MASTER));
            final DbTree.Node all = engine.with(new DbTree.Node(TREE_DATABASES, DbTree.Kind.FOLDER, PagePen.say(
                    NextgreStudioTexts.DATABASES.with(databases.size() + (own ? 0 : 1))), ""));
            this.database(all, schema, DbSession.MASTER, databases.stream().filter(one -> one.name().equalsIgnoreCase(
                    DbSession.MASTER)).findFirst().map(IsmsSchemaPayload.Db::tables).orElse(List.of()));
            databases.stream().filter(one -> !one.name().equalsIgnoreCase(DbSession.MASTER))
                    .forEach(one -> this.database(all, schema, one.name(), one.tables()));
            final DbTree.Node jobs = engine.with(new DbTree.Node("jobs", DbTree.Kind.JOB, PagePen.say(
                    NextgreStudioTexts.JOBS.with(schema.jobs().size())), ""));
            schema.jobs().forEach(one -> jobs.with(new DbTree.Node("job/" + one.name(), DbTree.Kind.JOB, one.name(),
                    one.name())));
            final DbTree.Node people = engine.with(new DbTree.Node("roles", DbTree.Kind.ROLE, PagePen.say(
                    NextgreStudioTexts.ROLES.with(this.roles.size())), ""));
            this.roles.forEach(one -> people.with(new DbTree.Node("role/" + one, DbTree.Kind.ROLE, one, one)));
            engine.with(new DbTree.Node("index", DbTree.Kind.INDEX, PagePen.say(NextgreStudioTexts.INDEX), ""));
            final List<Text> kept = this.data == null ? List.of() : this.data.backups();
            final DbTree.Node backups = engine.with(new DbTree.Node("backups", DbTree.Kind.FOLDER, PagePen.say(
                    NextgreStudioTexts.BACKUPS.with(kept.size())), ""));
            for (int i = 0; i < kept.size(); i++) {
                backups.with(new DbTree.Node("backup/" + i, DbTree.Kind.SERVER, GameText.resolve(kept.get(i)), ""));
            }
        }
        this.tree.show(network);
        if (this.tree.find(node -> node.key().equals(TREE_DATABASES)) != null && this.tree.picked() == null) {
            this.tree.open(TREE_NETWORK);
            this.tree.open(TREE_ENGINE);
            this.tree.open(TREE_DATABASES);
        }
    }

    private void database(final DbTree.Node under, final IsmsSchemaPayload schema, final String name,
                          final List<IsmsSchemaPayload.DbTable> tables) {
        final boolean master = name.equals(DbSession.MASTER);
        final String key = TREE_DATABASE + name;
        final DbTree.Node out = under.with(new DbTree.Node(key, DbTree.Kind.DATABASE, name, name));
        for (final IsmsSchemaPayload.DbTable table : tables) {
            final DbTree.Node node = out.with(new DbTree.Node(key + "/t/" + table.name(), DbTree.Kind.TABLE,
                    table.name(), name + "." + table.name()));
            for (int i = 0; i < table.columns().size(); i++) {
                final boolean keyed = i < table.flags().size()
                        && table.flags().get(i).contains(IsmsSchemaPayload.DbTable.KEY);
                node.with(new DbTree.Node(node.key() + "/" + table.columns().get(i), keyed ? DbTree.Kind.KEY
                        : DbTree.Kind.COLUMN, table.columns().get(i), table.columns().get(i)));
            }
        }
        if (master) {
            final DbTree.Node system = out.with(new DbTree.Node(key + "/system", DbTree.Kind.FOLDER, PagePen.say(
                    NextgreStudioTexts.SYSTEM_TABLES.with(IqlTables.TABLES.size())), ""));
            for (final String table : IqlTables.TABLES) {
                final DbTree.Node node = system.with(new DbTree.Node(key + "/s/" + table, DbTree.Kind.TABLE, table,
                        table));
                final List<String> columns = IqlTables.columnsOf(table);
                (columns == null ? List.<String>of() : columns).forEach(column -> node.with(new DbTree.Node(node.key()
                        + "/" + column, DbTree.Kind.COLUMN, column, column)));
            }
        }
        saved(out, key + "/views", DbTree.Kind.VIEW, NextgreStudioTexts.VIEWS, schema.views(), name);
        saved(out, key + "/procedures", DbTree.Kind.PROCEDURE, NextgreStudioTexts.PROCEDURES, schema.procedures(),
                name);
        if (master) {
            final List<NextgreEngine.RuleRow> added = this.data == null ? List.of() : this.data.rules().stream()
                    .filter(one -> one.kind() == NextgreEngine.RuleRow.ADDED_RULE
                            || one.kind() == NextgreEngine.RuleRow.ADDED_HINT).toList();
            final DbTree.Node extensions = out.with(new DbTree.Node(key + "/extensions", DbTree.Kind.EXTENSION,
                    PagePen.say(NextgreStudioTexts.EXTENSIONS.with(added.size())), ""));
            added.forEach(one -> extensions.with(new DbTree.Node("extension/" + one.id(), DbTree.Kind.EXTENSION,
                    GameText.resolve(one.name()), "")));
        }
    }

    /* The saved objects of a database: those named with it, and, in master, those named with none. */
    private static void saved(final DbTree.Node under, final String key, final DbTree.Kind kind, final TextKey head,
                              final List<IsmsSchemaPayload.Saved> all, final String database) {
        final List<IsmsSchemaPayload.Saved> here = all.stream().filter(one -> one.name().contains(".")
                ? one.name().toLowerCase(Locale.ROOT).startsWith(database.toLowerCase(Locale.ROOT) + ".")
                : database.equals(DbSession.MASTER)).toList();
        final DbTree.Node out = under.with(new DbTree.Node(key, kind, PagePen.say(head.with(here.size())), ""));
        here.forEach(one -> out.with(new DbTree.Node(key + "/" + one.name(), kind,
                one.name().substring(one.name().indexOf('.') + 1), one.name())));
    }

    private void opened(final DbTree.Node node) {
        switch (node.kind()) {
            case TABLE, VIEW -> {
                if (!node.value().isEmpty()) {
                    this.newQuery("QUERY * FROM " + node.value() + ";");
                    final NextgreQueryPage page = this.query();
                    if (page != null) {
                        this.run(page);
                    }
                }
            }
            case PROCEDURE, JOB -> this.script(node, false);
            case DATABASE -> this.use(node.value());
            default -> {
            }
        }
    }

    private void use(final String database) {
        final DbSheet sheet = this.newQuery("USE " + database + ";\n");
        final NextgreQueryPage page = this.query();
        if (page != null && this.session.run(sheet)) {
            page.ran();
        }
    }

    /* Writes in a new query what makes something again, or what drops it. */
    private void script(final DbTree.Node node, final boolean drop) {
        final IsmsSchemaPayload schema = this.session.schema();
        if (schema == null || node.value().isEmpty()) {
            return;
        }
        final String word = node.kind().name();
        if (drop) {
            this.newQuery("DROP " + word + " " + node.value() + ";");
            return;
        }
        switch (node.kind()) {
            case TABLE -> this.newQuery(DbScripts.create(schema, node.value()));
            case VIEW -> schema.views().stream().filter(one -> one.name().equals(node.value())).findFirst()
                    .ifPresent(one -> this.newQuery("CREATE VIEW " + one.name() + " AS " + one.body() + ";"));
            case PROCEDURE -> schema.procedures().stream().filter(one -> one.name().equals(node.value())).findFirst()
                    .ifPresent(one -> this.newQuery("CREATE PROCEDURE " + one.name() + (one.params().isEmpty() ? ""
                            : " (" + one.params() + ")") + " AS " + one.body() + ";"));
            case JOB -> schema.jobs().stream().filter(one -> one.name().equals(node.value())).findFirst()
                    .ifPresent(one -> this.newQuery("CREATE JOB " + one.name() + " AS " + one.body() + " "
                            + one.trigger() + ";"));
            default -> {
            }
        }
    }

    private void over(final DbTree.Node node) {
        this.drop(this.objectItems(node), this.mouseX, this.mouseY);
    }

    // its menus

    @Override
    public List<MenuStrip.Menu> barMenus() {
        return List.of(new MenuStrip.Menu(NextgreStudioTexts.FILE, this::fileItems, () -> true),
                new MenuStrip.Menu(NextgreStudioTexts.OBJECT, () -> this.objectItems(this.tree.picked()), () -> true),
                new MenuStrip.Menu(NextgreStudioTexts.TOOLS, this::toolItems, () -> true),
                new MenuStrip.Menu(NextgreStudioTexts.HELP, () -> List.of(item(NextgreStudioTexts.MANUAL, "", true,
                        () -> {
                            final DesktopState desktop = DesktopScreen.current();
                            if (desktop != null) {
                                desktop.opener().startProgram("help_viewer");
                            }
                        })), () -> true));
    }

    private List<ContextMenu.Item> fileItems() {
        final NextgreQueryPage page = this.query();
        return List.of(item(NextgreStudioTexts.NEW_QUERY, "Ctrl+N", true, () -> this.newQuery("")),
                item(NextgreStudioTexts.OPEN, "Ctrl+O", true, this::openScript),
                item(NextgreStudioTexts.SAVE, "Ctrl+S", page != null, () -> this.files.save(page.sheet(), false)),
                item(NextgreStudioTexts.SAVE_AS, "", page != null, () -> this.files.save(page.sheet(), true)),
                item(NextgreStudioTexts.SAVE_ROWS, "", page != null && page.sheet().answer() != null,
                        () -> this.files.export(page.sheet().answer(), "rows")),
                ContextMenu.Item.separator(),
                item(NextgreStudioTexts.CLOSE, "Ctrl+W", this.front > 0, () -> this.close(this.front)));
    }

    private List<ContextMenu.Item> objectItems(@Nullable final DbTree.Node node) {
        final boolean table = node != null && (node.kind() == DbTree.Kind.TABLE || node.kind() == DbTree.Kind.VIEW)
                && !node.value().isEmpty();
        final boolean made = node != null && !node.value().isEmpty() && switch (node.kind()) {
            case TABLE -> node.value().contains(".");
            case VIEW, PROCEDURE, JOB -> true;
            default -> false;
        };
        return List.of(item(NextgreStudioTexts.VIEW_ROWS, "", table, () -> this.opened(node)),
                item(NextgreStudioTexts.USE_IT, "", node != null && node.kind() == DbTree.Kind.DATABASE,
                        () -> this.use(node.value())),
                ContextMenu.Item.separator(),
                item(NextgreStudioTexts.WRITE_CREATE, "", made, () -> this.script(node, false)),
                item(NextgreStudioTexts.WRITE_DROP, "", made, () -> this.script(node, true)),
                ContextMenu.Item.separator(),
                item(NextgreStudioTexts.REFRESH, "", true, () -> {
                    this.session.askSchema();
                    this.askRoles();
                }));
    }

    private List<ContextMenu.Item> toolItems() {
        final NextgreQueryPage page = this.query();
        return List.of(item(NextgreStudioTexts.SHOW_DASHBOARD, "", true, () -> this.front = 0),
                ContextMenu.Item.separator(),
                item(NextgreStudioTexts.EXPLAIN, "F7", page != null, () -> this.explain(page.sheet(), false)),
                item(NextgreStudioTexts.EXPLAIN_ANALYZE, "Shift+F7", page != null,
                        () -> this.explain(page.sheet(), true)),
                item(NextgreStudioTexts.GATHER, "", true, () -> this.ask(NextgreActionPayload.ANALYZE, "")));
    }

    private static ContextMenu.Item item(final TextKey name, final String keys, final boolean enabled,
                                         final Runnable does) {
        return new ContextMenu.Item(PagePen.say(name), keys, enabled, does, List.of());
    }

    // the window

    @Override
    public String title() {
        return GameText.resolve(NextgreStudioTexts.TITLE);
    }

    @Override
    public int defaultWidth() {
        return 495;
    }

    @Override
    public int defaultHeight() {
        return 292;
    }

    @Override
    public int minWidth() {
        return 380;
    }

    @Override
    public int minHeight() {
        return 220;
    }

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
    }

    @Override
    public void openFile(final String path) {
        this.files.read(path, (words, there) -> {
            if (there) {
                final DbSheet sheet = this.newQuery(words);
                sheet.path = path;
                sheet.dirty = false;
            }
        });
    }

    @Override
    public void onClosed() {
        OPEN.remove(this);
        this.session.close();
        this.files.close();
    }

    @Override
    public void onRestored() {
        OPEN.add(this);
        this.session.open();
        this.started = false;
    }

    @Override
    public String saveState() {
        final KeptFields kept = new KeptFields().put("front", this.front);
        int n = 0;
        for (final DbSheet sheet : this.session.sheets()) {
            sheet.keep(kept, n++);
        }
        return kept.put("sheets", n).write();
    }

    /** Follows the queries as somebody else writes them; what each brought is there for whoever ran it. */
    @Override
    public boolean followState(final String state) {
        final KeptFields kept = KeptFields.read(state);
        final List<DbSheet> sheets = List.copyOf(this.session.sheets());
        if (kept.number("sheets", 0) != sheets.size()) {
            this.restoreState(state);
            return true;
        }
        for (int i = 0; i < sheets.size(); i++) {
            sheets.get(i).follow(kept, i);
        }
        this.front = Math.max(0, Math.min(kept.number("front", 1), this.tabs.size() - 1));
        return true;
    }

    @Override
    public void restoreState(final String saved) {
        final KeptFields kept = KeptFields.read(saved);
        final int sheets = kept.number("sheets", 0);
        if (sheets == 0) {
            return;
        }
        while (this.tabs.size() > 1) {
            this.drop(this.tabs.size() - 1);
        }
        for (int i = 0; i < sheets; i++) {
            this.newQuery(kept.get("text" + i)).follow(kept, i);
        }
        this.front = Math.max(0, Math.min(kept.number("front", 1), this.tabs.size() - 1));
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mx, final int my, final float partialTick) {
        this.mouseX = mx;
        this.mouseY = my;
        this.hits.clear();
        final NextgrePlanPage plan = this.planPage();
        final boolean running = plan != null && plan.plan() != null
                && plan.plan().state() == NextgrePlanView.RUNNING;
        if (!OffscreenDesktop.drawingFace()) {
            if (!this.started) {
                this.start();
            } else if (this.refresh.due(running ? RUNNING_REFRESH_MS : REFRESH_MS)) {
                this.refresh();
            }
        }
        this.session.sheets().forEach(one -> one.code.setVisible(false));
        final DbLook.Colours c = DbLook.NEXTGRE.get();
        final PagePen pen = new PagePen(g, font, this.skin, this.hits, mx, my);
        final UiContext ctx = new UiContext(this.skin, font, mx, my, partialTick);
        pen.fill(x, y, width, height, pen.page());
        PageMenus.draw(pen, this.menu, x + 4, y, width - 4, MENUS_H, this.barMenus(), false);
        final int top = y + MENUS_H;
        final int tall = height - MENUS_H;
        pen.fill(x, top, width, 1, c.line());
        this.treeRight = x + TREE_W;
        pen.fill(x, top + 1, TREE_W, tall - 1, c.side());
        this.tree.draw(pen, c, "", x, top + 2, TREE_W, tall - 3);
        pen.fill(x + TREE_W, top, 1, tall, c.line());
        final int left = x + TREE_W + 1;
        final int wide = width - TREE_W - 1;
        this.tabs(pen, c, left, top + 1, wide);
        final int body = top + 1 + TABS_H;
        final int bodyH = y + height - STATUS_H - body;
        final Object tab = this.tabs.get(this.front);
        if (tab instanceof NextgreQueryPage query) {
            query.draw(pen, ctx, c, left, body, wide, bodyH);
        } else if (tab instanceof NextgrePlanPage page) {
            page.draw(pen, c, left, body, wide, bodyH);
        } else {
            this.dashboard.draw(pen, c, left, body, wide, bodyH);
        }
        if (this.find != null && this.find.isOpen() && this.query() != null) {
            final int at = body + 90;
            pen.fill(left, at, wide, EditorFindBar.HEIGHT, c.strip());
            pen.outline(left, at, wide, EditorFindBar.HEIGHT, c.line());
            this.find.render(g, ctx, font, left, at, wide);
        }
        this.status(pen, c, left, y + height - STATUS_H, wide);
    }

    private void tabs(final PagePen pen, final DbLook.Colours c, final int x, final int y, final int w) {
        pen.fill(x, y, w, TABS_H, c.strip());
        final int most = Math.max(48, Math.min(120, (w - 6) / Math.max(1, this.tabs.size())));
        int at = x + 3;
        for (int i = 0; i < this.tabs.size(); i++) {
            final Object tab = this.tabs.get(i);
            final String title = pen.cut(this.title(tab), most - 28);
            final int wide = pen.smallW(title) + 28;
            final boolean on = i == this.front;
            if (on) {
                pen.fill(at, y, wide, TABS_H, c.page());
                pen.fill(at, y, wide, 1, c.accent());
            }
            final String[] sign = tab instanceof NextgreQueryPage ? NextgreQueryPage.PLAY
                    : tab instanceof NextgrePlanPage ? NextgreQueryPage.BOLT : DbTree.sign(DbTree.Kind.TABLE);
            pen.glyph(sign, at + 9 - sign[0].length() / 2, y + 8 - sign.length / 2, c.accent());
            pen.small(title, at + 16, y + 5, on ? c.ink() : c.dim());
            final int index = i;
            pen.spot("tab." + i, at, y, wide, TABS_H, () -> {
                this.front = index;
                this.refresh();
            });
            if (i > 0) {
                pen.glyph(KnotPaint.CLOSE, at + wide - 9, y + 6, pen.over(at + wide - 12, y, 12, TABS_H) ? c.bad()
                        : c.faint());
                pen.spot("close." + i, at + wide - 12, y, 12, TABS_H, () -> this.close(index));
            }
            at += wide + 1;
        }
    }

    private void status(final PagePen pen, final DbLook.Colours c, final int x, final int y, final int w) {
        pen.fill(x, y, w, STATUS_H, this.wrong && !this.said.isEmpty() ? c.bad() : c.accent());
        final String right = this.rightWords();
        pen.smallTo(right, x + w - 7, y + 5, c.onAccent());
        pen.small(pen.cut(this.leftWords(), w - 24 - pen.smallW(right)), x + 7, y + 5, c.onAccent());
    }

    private String engineName() {
        return this.data == null ? ProgramClient.nameOf("nextgre_iql") : GameText.resolve(this.data.engine());
    }

    private String leftWords() {
        final NextgrePlanPage page = this.planPage();
        if (!this.said.isEmpty() && (this.wrong || page == null)) {
            return GameText.resolve(this.said);
        }
        if (page != null && page.plan() != null) {
            final NextgrePlanView plan = page.plan();
            final String planning = PagePen.say(NextgreStudioTexts.PLANNING.with(String.format(Locale.ROOT, "%.1f",
                    plan.planningMicros() / 1000.0)));
            return plan.state() == NextgrePlanView.RUNNING ? planning + "   " + PagePen.say(
                    NextgreStudioTexts.EXECUTING) : plan.executionTicks() < 0 ? planning : planning + "   "
                    + PagePen.say(NextgreStudioTexts.EXECUTION.with(NextgrePlanPage.seconds(plan.executionTicks())));
        }
        final IsmsSchemaPayload schema = this.session.schema();
        return schema == null || this.data == null || this.data.engine().isEmpty()
                ? PagePen.say(NextgreStudioTexts.NOT_CONNECTED) : PagePen.say(NextgreStudioTexts.CONNECTED.with(
                this.session.database(), GameText.resolve(schema.network()), this.engineName()));
    }

    private String rightWords() {
        if (this.asking) {
            return PagePen.say(NextgreStudioTexts.ASKING);
        }
        final NextgreQueryPage query = this.query();
        if (query != null) {
            final DbSheet sheet = query.sheet();
            if (sheet.run != null) {
                return PagePen.say(NextgreStudioTexts.RUNS_NOW.with(sheet.run.next + 1, sheet.run.statements.size()));
            }
            final DbSheet.Answer answer = sheet.answer();
            return answer == null ? "" : PagePen.say(answer.rows().size() == 1
                    ? NextgreStudioTexts.ROW_IN.with(answer.millis())
                    : NextgreStudioTexts.ROWS_IN.with(answer.rows().size(), answer.millis()));
        }
        final NextgrePlanPage page = this.planPage();
        return page != null && page.plan() != null && page.plan().nodes().stream().anyMatch(node -> node.hints()
                .contains(NextgrePlanView.LEARNED)) ? PagePen.say(NextgreStudioTexts.LEARNED_BY) : "";
    }

    // hands

    @Override
    public boolean modalActive() {
        return this.menu.isOpen();
    }

    @Override
    public void renderModal(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                            final int height, final int mx, final int my) {
        this.menu.render(g, new UiContext(this.skin, font, mx, my, 0F));
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mx, final double my, final int button) {
        if (this.menu.isOpen()) {
            this.menu.mouseClicked(mx, my, button);
            return;
        }
        if (this.find != null && this.find.isOpen() && this.find.mouseClicked(mx, my, button)) {
            return;
        }
        final NextgreQueryPage query = this.query();
        if (query != null && query.sheet().code.contains(mx, my)) {
            query.sheet().code.setActive(true);
            query.sheet().code.mouseClicked(mx, my, button);
            return;
        }
        if (!this.hits.press(mx, my, button) && this.planPage() != null) {
            this.planPage().press(mx, my);
        }
    }

    @Override
    public void mouseDragged(final DesktopWindow window, final double mx, final double my, final int button) {
        if (this.query() != null) {
            this.query().sheet().code.mouseDragged(mx, my, button);
        } else if (this.planPage() != null) {
            this.planPage().drag(mx, my);
        }
    }

    @Override
    public void mouseReleased(final DesktopWindow window, final double mx, final double my, final int button) {
        if (this.query() != null) {
            this.query().sheet().code.mouseReleased(mx, my, button);
        } else if (this.planPage() != null) {
            this.planPage().release();
        }
    }

    @Override
    public boolean mouseScrolled(final double delta) {
        if (this.menu.isOpen()) {
            return this.menu.mouseScrolled(this.mouseX, this.mouseY, delta);
        }
        if (this.mouseX < this.treeRight) {
            this.tree.scroll(delta);
        } else if (this.query() != null) {
            this.query().scrolled(this.mouseX, this.mouseY, delta, Screen.hasShiftDown());
        } else if (this.planPage() != null) {
            this.planPage().scrolled(delta, Screen.hasShiftDown());
        }
        return true;
    }

    @Override
    public boolean takesTyping() {
        return this.query() != null;
    }

    @Override
    public boolean charTyped(final char c) {
        if (this.find != null && this.find.isOpen() && this.find.hasFocus()) {
            return this.find.charTyped(c);
        }
        return this.query() != null && this.query().sheet().code.charTyped(c);
    }

    @Override
    public boolean wantsEscape() {
        return this.menu.isOpen() || this.find != null && this.find.isOpen();
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        if (this.menu.isOpen()) {
            return this.menu.keyPressed(key, scanCode, modifiers);
        }
        if (this.find != null && this.find.isOpen()) {
            if (key == GLFW.GLFW_KEY_ESCAPE) {
                this.find.close();
                return true;
            }
            if (this.find.hasFocus()) {
                return this.find.keyPressed(key, scanCode, modifiers);
            }
        }
        final NextgreQueryPage query = this.query();
        if ((modifiers & GLFW.GLFW_MOD_CONTROL) != 0 && this.shortcut(key, query)) {
            return true;
        }
        if (query == null) {
            return false;
        }
        if (key == GLFW.GLFW_KEY_F5) {
            this.run(query);
            return true;
        }
        if (key == GLFW.GLFW_KEY_F7) {
            this.explain(query.sheet(), (modifiers & GLFW.GLFW_MOD_SHIFT) != 0);
            return true;
        }
        return query.sheet().code.keyPressed(key, scanCode, modifiers);
    }

    private boolean shortcut(final int key, @Nullable final NextgreQueryPage query) {
        switch (key) {
            case GLFW.GLFW_KEY_N -> this.newQuery("");
            case GLFW.GLFW_KEY_O -> this.openScript();
            case GLFW.GLFW_KEY_W -> this.close(this.front);
            case GLFW.GLFW_KEY_S -> {
                if (query == null) {
                    return false;
                }
                this.files.save(query.sheet(), false);
            }
            case GLFW.GLFW_KEY_F -> {
                if (query == null) {
                    return false;
                }
                this.find(query.sheet());
            }
            default -> {
                return false;
            }
        }
        return true;
    }

    // for the tests

    /** The studio window opened last. */
    @Nullable
    public static NextgreStudioApp latest() {
        return List.copyOf(OPEN).stream().max((one, other) -> Integer.compare(one.session.window(),
                other.session.window())).orElse(null);
    }

    /** Where something is on the desktop, by its name in the window. */
    public int[] at(final String id) {
        final int[] at = this.hits.centre(id);
        return at == null ? new int[] {0, 0} : at;
    }

    /** Writes {@code statement} in the query in front, or in a new one, as typing it does. */
    public void typeStatement(final String statement) {
        final NextgreQueryPage page = this.query();
        if (page == null) {
            this.newQuery(statement);
        } else {
            page.sheet().code.setText(statement);
        }
    }

    /** Opens the branch {@code key} of the tree and chooses it. */
    public void branch(final String key) {
        this.tree.open(key);
        this.tree.pick(key);
    }

    public boolean asking() {
        return this.asking;
    }

    /** The plan of the tab in front, or null while it is no plan's. */
    @Nullable
    public NextgrePlanView plan() {
        return this.planPage() == null ? null : this.planPage().plan();
    }

    /** The rows of the tab in front: what a query read last, or an explained QUERY's steps. */
    public List<List<String>> rows() {
        final NextgreQueryPage query = this.query();
        if (query != null) {
            return query.sheet().answer() == null ? List.of() : query.sheet().answer().rows();
        }
        final IqlTable table = this.planPage() == null ? IqlTable.NONE : this.planPage().table();
        return table.rows().stream().map(row -> row.stream().map(GameText::resolve).toList()).toList();
    }

    /** What the network's planner said last, or null before it says anything. */
    @Nullable
    public NextgreStudioPayload known() {
        return this.data;
    }
}
