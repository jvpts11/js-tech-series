/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.diagram.DataModel;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.IsmsSchemaPayload;
import dev.jstech.computers.os.KeptFields;
import dev.jstech.computers.program.iql.query.IqlDialect;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * The YourIQL Workbench (computers/docs/design/databases.md): a tab for the server, with its pages, its schemas, the
 * queries open and what each word means beside them, and a tab for each model drawn of a schema.
 */
public final class YourIqlWorkbenchApp implements IDesktopApp {

    private final DbSession session;
    private final DbFiles files;
    private final PageFields fields = new PageFields();
    private final YourIqlNavigator navigator = new YourIqlNavigator(this, this::opened, this::over);
    /** What is open in the server's tab: queries and its pages. */
    private final List<Object> pages = new ArrayList<>();
    private final List<YourIqlModelPage> models = new ArrayList<>();
    private final TaskHits hits = new TaskHits();
    private final ContextMenu menu = new ContextMenu(130, 11);
    private EditorFindBar find;
    private DbSheet searched;
    private OsSkin skin = OsSkin.fallback();
    /** The tab in front: {@link #HOME}, {@link #SERVER}, or a model by its place after them. */
    private int front = SERVER;
    private int page;
    private boolean help = true;
    private boolean output = true;
    private boolean started;
    private String hint = "";
    private int mouseX;
    private int mouseY;
    static final String MODEL = "mwb";
    private static final int HOME = 0;
    private static final int SERVER = 1;
    private static final int TOP_H = 17;
    private static final int MENUS_H = 14;
    private static final int TABS_H = 15;
    private static final int HELP_W = 92;
    private static final int LEAST_MIDDLE = 230;
    private static final String[] HOUSE = {"..X..", ".XXX.", "XXXXX", ".X.X.", ".X.X."};
    private static final Set<YourIqlWorkbenchApp> OPEN = Collections.newSetFromMap(new WeakHashMap<>());
    private static final List<Snippet> SNIPPETS = List.of(
            new Snippet(YourIqlTexts.LOW_STOCK, "QUERY item, qty FROM items\nWHERE qty < 64\nORDER BY qty;"),
            new Snippet(YourIqlTexts.RUNNING_CRAFTS, "QUERY id, item, state, moved, requested FROM master.crafting;"),
            new Snippet(YourIqlTexts.CRAFT_LACKS, "CREATE JOB keep_rails AS CRAFT 64 rail WHEN rail < 64;"));

    /** A piece of a script put in with one press. */
    private record Snippet(TextKey name, String text) {
    }

    public YourIqlWorkbenchApp(final IHostAddress host, final IHostAddress monitor) {
        this.session = new DbSession(host, monitor, IqlDialect.YOURIQL, this::grown);
        this.files = new DbFiles(host, this);
        this.newQuery("");
        OPEN.add(this);
    }

    // what its pages ask of it

    DbSession session() {
        return this.session;
    }

    DbFiles files() {
        return this.files;
    }

    PageFields fields() {
        return this.fields;
    }

    /** A field of the window's holding {@code value}; {@code kept} hears what was typed in it. */
    void field(final PagePen pen, final UiContext ctx, final String id, final String value, final int x, final int y,
               final int w, final Consumer<String> kept) {
        this.fields.draw(pen, ctx, id, value, x, y, w, kept);
    }

    boolean showsOutput() {
        return this.output;
    }

    /** Says a few words beside the pointer in this frame. */
    void hint(final String words) {
        this.hint = words;
    }

    void drop(final List<ContextMenu.Item> items, final int x, final int y) {
        PageMenus.drop(this.menu, items, x, y);
    }

    /** Whether a page of the server's is what its tab shows. */
    boolean shows(final YourIqlAdminPage.Kind kind) {
        return this.front == SERVER && this.pages.get(this.page) instanceof YourIqlAdminPage one && one.kind() == kind;
    }

    /** Opens a page of the server's, or comes back to it. */
    void open(final YourIqlAdminPage.Kind kind) {
        this.front = SERVER;
        for (int i = 0; i < this.pages.size(); i++) {
            if (this.pages.get(i) instanceof YourIqlAdminPage one && one.kind() == kind) {
                this.page = i;
                return;
            }
        }
        this.pages.add(new YourIqlAdminPage(this, kind));
        this.page = this.pages.size() - 1;
    }

    void run(final YourIqlQueryPage query, final boolean here) {
        if (here ? this.session.runHere(query.sheet()) : this.session.run(query.sheet())) {
            query.ran();
        }
    }

    /** Runs an UPDATE a cell was changed by; {@code went} is done once the server took it. */
    void change(final YourIqlQueryPage query, final String statement, final Runnable went) {
        final long sent = System.currentTimeMillis();
        this.session.aside(statement, reply -> {
            final Minecraft mc = Minecraft.getInstance();
            this.session.keep(new DbSheet.Done(statement, reply.ok(), GameText.resolve(reply.said()),
                    System.currentTimeMillis() - sent, mc.level == null ? 0L : mc.level.getDayTime()));
            if (reply.ok()) {
                went.run();
            } else {
                query.tell(GameText.resolve(reply.said()));
            }
        });
    }

    void find(final DbSheet sheet) {
        this.searched = sheet;
        this.find = new EditorFindBar(() -> this.searched.code.document(), () -> { });
        this.find.open(EditorFindBar.Mode.FIND);
    }

    /** Puts words after what a query has. */
    void write(final DbSheet sheet, final String words) {
        final String now = sheet.code.text();
        sheet.code.setText(now.isBlank() ? words : now.stripTrailing() + "\n\n" + words);
        sheet.dirty = true;
    }

    // queries

    YourIqlQueryPage newQuery(final String text) {
        final YourIqlQueryPage made = new YourIqlQueryPage(this, this.session.sheet((database, number) ->
                GameText.resolve(YourIqlTexts.QUERY_NUMBER.with(number)), text));
        this.pages.add(made);
        this.page = this.pages.size() - 1;
        this.front = SERVER;
        return made;
    }

    void openScript() {
        this.files.pick(this::scriptOpened);
    }

    private void scriptOpened(final String path, final String words) {
        final DbSheet sheet = this.newQuery(words).sheet();
        sheet.path = path;
        sheet.dirty = false;
    }

    /** Has a script chosen, opened in a query and run. */
    void importScript() {
        this.files.pick((path, words) -> {
            this.scriptOpened(path, words);
            this.run(this.query(), false);
        });
    }

    void save(final boolean as) {
        final YourIqlModelPage model = this.model();
        if (model == null) {
            if (this.query() != null) {
                this.files.save(this.query().sheet(), as);
            }
        } else if (as || model.path().isEmpty()) {
            this.files.saveAs(YourIqlTexts.SAVE_MODEL, YourIqlTexts.MODELS_KIND, MODEL, model.model().database() + "."
                    + MODEL, model.model().write(), model::path);
        } else {
            this.files.write(model.path(), model.model().write());
            model.path(model.path());
        }
    }

    // models

    private YourIqlModelPage openModel(final DataModel model, final String path) {
        final YourIqlModelPage made = new YourIqlModelPage(this, model, path);
        this.models.add(made);
        this.front = SERVER + this.models.size();
        return made;
    }

    private void newModel() {
        final String database = this.session.database();
        this.openModel(new DataModel(database.equals(DbSession.MASTER) ? "model" : database), "");
    }

    private void pickModel() {
        this.files.pick(YourIqlTexts.OPEN_MODEL, YourIqlTexts.MODELS_KIND, MODEL, this::modelOpened);
    }

    private void modelOpened(final String path, final String words) {
        final DataModel read = DataModel.read(words);
        if (read != null) {
            this.openModel(read, path);
        }
    }

    private void drawDatabase(final String name) {
        final IsmsSchemaPayload schema = this.session.schema();
        final DataModel made = schema == null ? null : YourIqlAdminPage.model(schema, name);
        if (made != null) {
            this.openModel(made, "");
        }
    }

    /**
     * Writes what would make the server hold what a model has and it lacks, as a script in the server's tab. Nothing
     * of it runs until whoever asked has read it and says so.
     */
    void forward(final YourIqlModelPage model) {
        final IsmsSchemaPayload schema = this.session.schema();
        if (schema == null) {
            model.tell(PagePen.say(YourIqlTexts.NOT_CONNECTED));
            return;
        }
        final List<String> statements = model.model().statements(YourIqlAdminPage.model(schema,
                model.model().database()));
        if (statements.isEmpty()) {
            model.tell(PagePen.say(YourIqlTexts.SAME));
            return;
        }
        this.newQuery("-- " + PagePen.say(YourIqlTexts.FORWARD_REVIEW.of(statements.size())) + "\n\n"
                + String.join("\n\n", statements) + "\n");
    }

    /** Has a model take the tables of its schema as the server has them. */
    void backward(final YourIqlModelPage model) {
        final IsmsSchemaPayload schema = this.session.schema();
        final DataModel there = schema == null ? null : YourIqlAdminPage.model(schema, model.model().database());
        if (there == null) {
            model.tell(schema == null ? PagePen.say(YourIqlTexts.NOT_CONNECTED)
                    : PagePen.say(YourIqlTexts.NOT_THERE.with(model.model().database())));
            return;
        }
        model.model().take(there);
        model.took();
    }

    @Nullable
    private YourIqlModelPage model() {
        return this.front > SERVER ? this.models.get(this.front - SERVER - 1) : null;
    }

    @Nullable
    private YourIqlQueryPage query() {
        return this.front == SERVER && this.pages.get(this.page) instanceof YourIqlQueryPage one ? one : null;
    }

    // closing

    private void closePage(final int index) {
        if (!(this.pages.get(index) instanceof YourIqlQueryPage query)) {
            this.dropPage(index);
            return;
        }
        this.unlessChanged(query.sheet().dirty && !query.sheet().code.text().isBlank(), query.sheet().title(),
                () -> this.dropPage(this.pages.indexOf(query)));
    }

    private void unlessChanged(final boolean changed, final String name, final Runnable close) {
        final DesktopState desktop = DesktopScreen.current();
        if (changed && desktop != null) {
            desktop.notices().ask(this.title(), GameText.resolve(YourIqlTexts.CLOSE_ASKS.with(name)), close);
        } else {
            close.run();
        }
    }

    private void dropPage(final int index) {
        if (index < 0) {
            return;
        }
        if (this.pages.remove(index) instanceof YourIqlQueryPage query) {
            this.session.drop(query.sheet());
        }
        if (this.pages.isEmpty()) {
            this.newQuery("");
        }
        this.page = Math.max(0, Math.min(this.page > index ? this.page - 1 : this.page, this.pages.size() - 1));
    }

    private void closeModel(final YourIqlModelPage model) {
        this.unlessChanged(model.dirty(), model.title(), () -> {
            final int at = this.models.indexOf(model) + SERVER + 1;
            this.models.remove(model);
            this.front = this.front >= at ? Math.max(SERVER, this.front - 1) : this.front;
        });
    }

    // the server's schemas

    private void grown() {
        if (this.session.schema() != null) {
            this.navigator.grow(this.session.schema());
        }
    }

    private void opened(final DbTree.Node node) {
        switch (node.kind()) {
            case TABLE, VIEW -> {
                if (!node.value().isEmpty()) {
                    this.run(this.newQuery("QUERY * FROM " + node.value() + ";"), false);
                }
            }
            case DATABASE -> this.run(this.newQuery("USE " + node.value() + ";\n"), false);
            case PROCEDURE -> this.script(node);
            default -> {
            }
        }
    }

    private void script(final DbTree.Node node) {
        final IsmsSchemaPayload schema = this.session.schema();
        if (schema == null || node.value().isEmpty()) {
            return;
        }
        switch (node.kind()) {
            case TABLE -> this.newQuery(DbScripts.create(schema, node.value()));
            case VIEW -> schema.views().stream().filter(one -> one.name().equals(node.value())).findFirst()
                    .ifPresent(one -> this.newQuery("CREATE VIEW " + one.name() + " AS " + one.body() + ";"));
            case PROCEDURE -> schema.procedures().stream().filter(one -> one.name().equals(node.value())).findFirst()
                    .ifPresent(one -> this.newQuery("CREATE PROCEDURE " + one.name() + (one.params().isEmpty() ? ""
                            : " (" + one.params() + ")") + " AS " + one.body() + ";"));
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
        return List.of(new MenuStrip.Menu(YourIqlTexts.FILE, this::fileItems, () -> true),
                new MenuStrip.Menu(YourIqlTexts.EDIT, this::editItems, () -> true),
                new MenuStrip.Menu(YourIqlTexts.VIEW, this::viewItems, () -> true),
                new MenuStrip.Menu(YourIqlTexts.QUERY, this::queryItems, () -> true),
                new MenuStrip.Menu(YourIqlTexts.DATABASE, () -> this.objectItems(this.navigator.tree().picked()),
                        () -> true),
                new MenuStrip.Menu(YourIqlTexts.SERVER, () -> List.of(this.page(YourIqlAdminPage.Kind.STATUS),
                        this.page(YourIqlAdminPage.Kind.USERS), this.page(YourIqlAdminPage.Kind.VARIABLES),
                        ContextMenu.Item.separator(), this.page(YourIqlAdminPage.Kind.EXPORT),
                        this.page(YourIqlAdminPage.Kind.IMPORT)), () -> true),
                new MenuStrip.Menu(YourIqlTexts.TOOLS, () -> List.of(this.page(YourIqlAdminPage.Kind.DASHBOARD),
                        this.page(YourIqlAdminPage.Kind.SLOW)), () -> true),
                new MenuStrip.Menu(YourIqlTexts.HELP, () -> List.of(item(YourIqlTexts.MANUAL, "", true, () -> {
                    final DesktopState desktop = DesktopScreen.current();
                    if (desktop != null) {
                        desktop.opener().startProgram("help_viewer");
                    }
                })), () -> true));
    }

    private ContextMenu.Item page(final YourIqlAdminPage.Kind kind) {
        return item(kind.title(), "", true, () -> this.open(kind));
    }

    private List<ContextMenu.Item> fileItems() {
        final boolean kept = this.query() != null || this.model() != null;
        return List.of(item(YourIqlTexts.NEW_QUERY, "Ctrl+T", true, () -> this.newQuery("")),
                item(YourIqlTexts.NEW_MODEL, "Ctrl+N", true, this::newModel),
                ContextMenu.Item.separator(),
                item(YourIqlTexts.OPEN_SCRIPT, "Ctrl+O", true, this::openScript),
                item(YourIqlTexts.OPEN_MODEL, "", true, this::pickModel),
                item(YourIqlTexts.SAVE, "Ctrl+S", kept, () -> this.save(false)),
                item(YourIqlTexts.SAVE_AS, "", kept, () -> this.save(true)),
                ContextMenu.Item.separator(),
                item(YourIqlTexts.CLOSE, "Ctrl+W", this.front != HOME, this::closeFront));
    }

    private void closeFront() {
        if (this.model() != null) {
            this.closeModel(this.model());
        } else if (this.front == SERVER) {
            this.closePage(this.page);
        }
    }

    private List<ContextMenu.Item> editItems() {
        final YourIqlQueryPage query = this.query();
        return List.of(item(YourIqlTexts.UNDO, "Ctrl+Z", query != null, () -> query.sheet().code.undo()),
                item(YourIqlTexts.REDO, "Ctrl+Y", query != null, () -> query.sheet().code.redo()),
                ContextMenu.Item.separator(),
                item(YourIqlTexts.FIND, "Ctrl+F", query != null, () -> this.find(query.sheet())));
    }

    private List<ContextMenu.Item> viewItems() {
        return List.of(ContextMenu.Item.ticked(PagePen.say(YourIqlTexts.SHOW_HELP), "", this.help, true,
                () -> this.help = !this.help), ContextMenu.Item.ticked(PagePen.say(YourIqlTexts.SHOW_OUTPUT), "",
                this.output, true, () -> this.output = !this.output));
    }

    private List<ContextMenu.Item> queryItems() {
        final YourIqlQueryPage query = this.query();
        final boolean idle = query != null && query.sheet().run == null;
        return List.of(item(YourIqlTexts.RUN, "F5", idle, () -> this.run(query, false)),
                item(YourIqlTexts.RUN_THIS, "Ctrl+Enter", idle, () -> this.run(query, true)),
                item(YourIqlTexts.STOP, "", query != null && !idle, () -> this.session.stop(query.sheet())));
    }

    private List<ContextMenu.Item> objectItems(@Nullable final DbTree.Node node) {
        final boolean rows = node != null && !node.value().isEmpty()
                && (node.kind() == DbTree.Kind.TABLE || node.kind() == DbTree.Kind.VIEW);
        final boolean made = node != null && node.value().contains(".") && node.kind() != DbTree.Kind.COLUMN
                && node.kind() != DbTree.Kind.KEY;
        final boolean database = node != null && node.kind() == DbTree.Kind.DATABASE;
        final List<ContextMenu.Item> drawn = new ArrayList<>();
        if (this.session.schema() != null) {
            this.session.schema().databases().forEach(one -> drawn.add(new ContextMenu.Item(one.name(), true,
                    () -> this.drawDatabase(one.name()))));
        }
        return List.of(item(YourIqlTexts.ROWS_OF_IT, "", rows, () -> this.opened(node)),
                item(YourIqlTexts.USE_IT, "", database, () -> this.opened(node)),
                item(YourIqlTexts.WRITE_IT, "", made, () -> this.script(node)),
                item(YourIqlTexts.DROP_IT, "", made, () -> this.newQuery("DROP " + node.kind().name() + " "
                        + node.value() + ";")),
                ContextMenu.Item.separator(),
                database ? item(YourIqlTexts.DRAW_IT, "", true, () -> this.drawDatabase(node.value()))
                        : new ContextMenu.Item(PagePen.say(YourIqlTexts.REVERSE), "", !drawn.isEmpty(), () -> { },
                        drawn),
                item(YourIqlTexts.REFRESH, "", true, this.session::askSchema));
    }

    private static ContextMenu.Item item(final TextKey name, final String keys, final boolean enabled,
                                         final Runnable does) {
        return new ContextMenu.Item(PagePen.say(name), keys, enabled, does, List.of());
    }

    // the window

    @Override
    public String title() {
        return GameText.resolve(YourIqlTexts.TITLE);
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
        return 360;
    }

    @Override
    public int minHeight() {
        return 230;
    }

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
    }

    @Override
    public void openFile(final String path) {
        this.files.read(path, (words, there) -> {
            if (!there) {
                return;
            }
            if (path.toLowerCase(Locale.ROOT).endsWith("." + MODEL)) {
                this.modelOpened(path, words);
            } else {
                this.scriptOpened(path, words);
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
        final KeptFields kept = new KeptFields().put("front", this.front).put("page", this.page);
        int n = 0;
        for (final DbSheet sheet : this.session.sheets()) {
            sheet.keep(kept, n++);
        }
        kept.put("sheets", n);
        for (int i = 0; i < this.models.size(); i++) {
            kept.put("model" + i, this.models.get(i).model().write()).put("mwb" + i, this.models.get(i).path());
        }
        return kept.put("models", this.models.size()).write();
    }

    @Override
    public void restoreState(final String saved) {
        final KeptFields kept = KeptFields.read(saved);
        final int sheets = kept.number("sheets", 0);
        if (sheets == 0) {
            return;
        }
        this.session.sheets().forEach(this.session::drop);
        this.pages.clear();
        for (int i = 0; i < sheets; i++) {
            this.newQuery(kept.get("text" + i)).sheet().follow(kept, i);
        }
        for (int i = 0; i < kept.number("models", 0); i++) {
            this.modelOpened(kept.get("mwb" + i), kept.get("model" + i));
        }
        this.showKept(kept);
    }

    /** Follows the queries and the models as somebody else writes them; what each brought is for whoever ran it. */
    @Override
    public boolean followState(final String state) {
        final KeptFields kept = KeptFields.read(state);
        final List<DbSheet> sheets = List.copyOf(this.session.sheets());
        if (kept.number("sheets", 0) != sheets.size() || kept.number("models", 0) != this.models.size()) {
            this.models.clear();
            this.restoreState(state);
            return true;
        }
        for (int i = 0; i < sheets.size(); i++) {
            sheets.get(i).follow(kept, i);
        }
        for (int i = 0; i < this.models.size(); i++) {
            this.models.get(i).follow(kept.get("mwb" + i), kept.get("model" + i));
        }
        this.showKept(kept);
        return true;
    }

    private void showKept(final KeptFields kept) {
        this.page = Math.max(0, Math.min(kept.number("page", 0), this.pages.size() - 1));
        this.front = Math.max(HOME, Math.min(kept.number("front", SERVER), SERVER + this.models.size()));
    }

    private void start() {
        this.started = true;
        // A session of its own on the engine, in the schema its window says, whatever another program chose.
        this.session.aside("USE " + this.session.database(), reply -> { });
        this.session.askSchema();
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mx, final int my, final float partialTick) {
        this.mouseX = mx;
        this.mouseY = my;
        this.hits.clear();
        this.fields.begin();
        this.hint = "";
        if (!this.started && !OffscreenDesktop.drawingFace()) {
            this.start();
        }
        this.session.sheets().forEach(one -> one.code.setVisible(false));
        final DbLook.Colours c = DbLook.YOURIQL.get();
        final PagePen pen = new PagePen(g, font, this.skin, this.hits, mx, my);
        final UiContext ctx = new UiContext(this.skin, font, mx, my, partialTick);
        pen.fill(x, y, width, height, c.page());
        this.tops(pen, c, x, y, width);
        PageMenus.draw(pen, this.menu, x + 4, y + TOP_H, width - 4, MENUS_H, this.barMenus(), false);
        final int top = y + TOP_H + MENUS_H;
        pen.fill(x, top, width, 1, c.line());
        if (this.front == HOME) {
            this.home(pen, c, x, top + 1, width);
        } else if (this.model() != null) {
            this.model().draw(pen, ctx, c, x, top + 1, width, y + height - top - 1);
        } else {
            this.server(pen, ctx, c, x, top + 1, width, y + height - top - 1);
        }
        this.hinted(pen, c, x, width);
    }

    /* The tabs over everything: the house, the server and each model. */
    private void tops(final PagePen pen, final DbLook.Colours c, final int x, final int y, final int w) {
        pen.fill(x, y, w, TOP_H, PagePen.mix(c.side(), c.line(), 0.35));
        pen.glyph(HOUSE, x + 9, y + 6, this.front == HOME ? c.accent() : c.ink());
        pen.spot("top.home", x + 2, y, 18, TOP_H, () -> this.front = HOME);
        final IsmsSchemaPayload schema = this.session.schema();
        final int wide = Math.max(40, Math.min(82, (w - 24) / (1 + this.models.size()) - 2));
        this.top(pen, c, SERVER, schema == null ? this.title() : GameText.resolve(schema.network()),
                DbTree.sign(DbTree.Kind.DATABASE), c.accent(), x + 22, y, wide, null);
        for (int i = 0; i < this.models.size(); i++) {
            final YourIqlModelPage model = this.models.get(i);
            this.top(pen, c, SERVER + 1 + i, model.title(), DbTree.sign(DbTree.Kind.TABLE), c.folder(),
                    x + 22 + (i + 1) * (wide + 2), y, wide, () -> this.closeModel(model));
        }
    }

    private void top(final PagePen pen, final DbLook.Colours c, final int which, final String title, final String[] sign,
                     final int colour, final int x, final int y, final int w, @Nullable final Runnable close) {
        pen.fill(x, y + 3, w, TOP_H - 3, which == this.front ? c.page() : PagePen.mix(c.side(), c.line(), 0.8));
        pen.glyph(sign, x + 9 - sign[0].length() / 2, y + 10 - sign.length / 2, colour);
        pen.small(pen.cut(title, w - (close == null ? 22 : 30)), x + 17, y + 7, c.ink());
        pen.spot("top." + which, x, y + 3, w, TOP_H - 3, () -> this.front = which);
        if (close != null) {
            pen.glyph(KnotPaint.CLOSE, x + w - 10, y + 8, pen.over(x + w - 13, y + 3, 12, TOP_H - 3) ? c.bad()
                    : c.dim());
            pen.spot("top.close." + which, x + w - 13, y + 3, 12, TOP_H - 3, close);
        }
    }

    private void home(final PagePen pen, final DbLook.Colours c, final int x, final int y, final int w) {
        final IsmsSchemaPayload schema = this.session.schema();
        pen.headline(this.title(), x + 14, y + 12, c.accent());
        pen.strong(PagePen.say(YourIqlTexts.CONNECTIONS), x + 14, y + 36, c.ink());
        final boolean there = schema != null && YourIqlAdminPage.connected(schema);
        pen.fill(x + 14, y + 48, 190, 30, pen.over(x + 14, y + 48, 190, 30) ? c.pick() : c.strip());
        pen.fill(x + 14, y + 48, 2, 30, there ? c.good() : c.bad());
        pen.small(pen.cut(schema == null ? "" : GameText.resolve(schema.network()), 170), x + 22, y + 53, c.ink());
        pen.small(pen.cut(there ? schema.engine().running() : PagePen.say(
                YourIqlTexts.NOT_CONNECTED), 176), x + 22, y + 65, c.dim());
        pen.spot("home.server", x + 14, y + 48, 190, 30, () -> this.front = SERVER);
        pen.strong(PagePen.say(YourIqlTexts.MODELS), x + 14, y + 90, c.ink());
        YourIqlModelPage.button(pen, c, "home.new", PagePen.say(YourIqlTexts.NEW_MODEL), true, x + 14, y + 102, 90,
                this::newModel);
        YourIqlModelPage.button(pen, c, "home.open", PagePen.say(YourIqlTexts.OPEN_MODEL), false, x + 110, y + 102, 94,
                this::pickModel);
        int at = y + 124;
        for (int i = 0; i < this.models.size(); i++) {
            final YourIqlModelPage model = this.models.get(i);
            final int which = SERVER + 1 + i;
            if (pen.over(x + 14, at, 190, 13)) {
                pen.fill(x + 14, at, 190, 13, c.strip());
            }
            pen.glyph(DbTree.sign(DbTree.Kind.TABLE), x + 18, at + 4, c.folder());
            pen.small(pen.cut(model.title(), 110), x + 30, at + 4, c.ink());
            pen.smallTo(PagePen.say(YourIqlTexts.MODEL_TABLES.with(model.model().tables().size())), x + 200, at + 4,
                    c.dim());
            pen.spot("home.model." + i, x + 14, at, 190, 13, () -> this.front = which);
            at += 13;
        }
        if (this.models.isEmpty()) {
            pen.wrap(PagePen.say(YourIqlTexts.NO_MODELS), x + 14, at, Math.min(280, w - 28), c.dim());
        }
    }

    private void server(final PagePen pen, final UiContext ctx, final DbLook.Colours c, final int x, final int y,
                        final int w, final int h) {
        this.navigator.draw(pen, ctx, c, x, y, h);
        final YourIqlQueryPage query = this.query();
        final int left = x + YourIqlNavigator.WIDTH;
        final int beside = this.help && query != null && w - YourIqlNavigator.WIDTH - HELP_W >= LEAST_MIDDLE ? HELP_W
                : 0;
        final int wide = w - YourIqlNavigator.WIDTH - beside;
        this.tabs(pen, c, left, y, wide);
        if (query != null) {
            query.draw(pen, ctx, c, left, y + TABS_H, wide, h - TABS_H);
            if (this.find != null && this.find.isOpen()) {
                final int at = y + TABS_H + YourIqlQueryPage.BAR_H + 1;
                pen.fill(left, at, wide, EditorFindBar.HEIGHT, c.strip());
                pen.outline(left, at, wide, EditorFindBar.HEIGHT, c.line());
                this.find.render(pen.graphics(), ctx, pen.font(), left, at, wide);
            }
        } else if (this.pages.get(this.page) instanceof YourIqlAdminPage admin) {
            admin.draw(pen, c, left, y + TABS_H, wide, h - TABS_H);
        }
        if (beside > 0) {
            this.beside(pen, c, query.sheet(), left + wide, y, h);
        }
    }

    private void tabs(final PagePen pen, final DbLook.Colours c, final int x, final int y, final int w) {
        pen.fill(x, y, w, TABS_H, c.strip());
        final int most = Math.max(40, Math.min(110, (w - 20) / this.pages.size()));
        int at = x + 3;
        for (int i = 0; i < this.pages.size(); i++) {
            final String title = pen.cut(this.pages.get(i) instanceof YourIqlQueryPage query ? query.sheet().title()
                    : ((YourIqlAdminPage) this.pages.get(i)).title(), most - 22);
            final int wide = pen.smallW(title) + 22;
            final boolean on = i == this.page;
            if (on) {
                pen.fill(at, y + 2, wide, TABS_H - 2, c.page());
            }
            pen.small(title, at + 6, y + 5, on ? c.ink() : c.dim());
            final int index = i;
            pen.spot("tab." + i, at, y, wide, TABS_H, () -> this.page = index);
            if (on || pen.over(at, y, wide, TABS_H)) {
                pen.glyph(KnotPaint.CLOSE, at + wide - 10, y + 6, pen.over(at + wide - 12, y, 12, TABS_H) ? c.bad()
                        : c.dim());
                pen.spot("close." + i, at + wide - 12, y, 12, TABS_H, () -> this.closePage(index));
            }
            at += wide + 1;
        }
        pen.glyph(new String[] {"..X..", "..X..", "XXXXX", "..X..", "..X.."}, at + 5, y + 5, c.dim());
        pen.spot("tab.new", at + 1, y, 13, TABS_H, () -> this.newQuery(""));
    }

    /* What the word at the caret means, and the pieces ready to be put in. */
    private void beside(final PagePen pen, final DbLook.Colours c, final DbSheet sheet, final int x, final int y,
                        final int h) {
        pen.fill(x, y, HELP_W, h, PagePen.mix(c.page(), c.side(), 0.25));
        pen.fill(x, y, 1, h, c.line());
        DbGrid.Tiny.draw(pen, PagePen.say(YourIqlTexts.CONTEXT_HELP), x + 7, y + 6, c.dim());
        final YourIqlHelp.Entry entry = YourIqlHelp.of(sheet.code.document().line(
                sheet.code.document().cursorLine()), sheet.code.document().cursorCol(), sheet.here());
        int at = y + 18;
        if (entry == null) {
            at = pen.wrap(PagePen.say(YourIqlTexts.HELP_NONE), x + 7, at, HELP_W - 12, c.dim());
        } else {
            pen.title(entry.word(), x + 7, at, c.accent());
            at = pen.wrap(PagePen.say(entry.does()), x + 7, at + 14, HELP_W - 12, c.ink()) + 6;
            DbGrid.Tiny.draw(pen, PagePen.say(YourIqlTexts.SYNTAX), x + 7, at, c.dim());
            at += 10;
            for (final String line : entry.syntax()) {
                pen.small(pen.cut(line, HELP_W - 12), x + 7, at, DbLook.YOURIQL_INK.get().keyword());
                at += 11;
            }
        }
        at += 5;
        pen.fill(x + 7, at, HELP_W - 14, 1, c.line());
        DbGrid.Tiny.draw(pen, PagePen.say(YourIqlTexts.SNIPPETS), x + 7, at + 6, c.dim());
        at += 15;
        for (final Snippet one : SNIPPETS) {
            if (at + 12 > y + h) {
                break;
            }
            if (pen.over(x + 1, at, HELP_W - 1, 12)) {
                pen.fill(x + 1, at, HELP_W - 1, 12, c.pick());
            }
            pen.small(pen.cut(PagePen.say(one.name()), HELP_W - 12), x + 7, at + 3, c.ink());
            pen.spot("snippet." + SNIPPETS.indexOf(one), x + 1, at, HELP_W - 1, 12,
                    () -> this.write(sheet, one.text()));
            at += 12;
        }
    }

    private void hinted(final PagePen pen, final DbLook.Colours c, final int x, final int w) {
        if (this.hint.isEmpty() || this.menu.isOpen()) {
            return;
        }
        final String words = pen.cut(this.hint, Math.min(240, w - 16));
        final int wide = pen.smallW(words) + 8;
        final int left = Math.max(x + 2, Math.min(this.mouseX + 10, x + w - wide - 2));
        pen.graphics().pose().pushPose();
        pen.graphics().pose().translate(0F, 0F, 200F);
        pen.fill(left, this.mouseY + 10, wide, 13, c.note());
        pen.outline(left, this.mouseY + 10, wide, 13, c.noteLine());
        pen.small(words, left + 4, this.mouseY + 13, c.noteInk());
        pen.graphics().pose().popPose();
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
        if (this.find != null && this.find.isOpen() && this.query() != null && this.find.mouseClicked(mx, my,
                button)) {
            return;
        }
        final YourIqlQueryPage query = this.query();
        if (this.fields.press(mx, my, button)) {
            if (query != null) {
                query.sheet().code.setActive(false);
            }
            return;
        }
        if (query != null) {
            query.sheet().code.setActive(true);
            if (query.sheet().code.contains(mx, my)) {
                query.sheet().code.mouseClicked(mx, my, button);
                return;
            }
        } else if (this.model() != null) {
            this.model().press(mx, my);
        }
        this.hits.press(mx, my, button);
    }

    @Override
    public void mouseDragged(final DesktopWindow window, final double mx, final double my, final int button) {
        if (this.query() != null) {
            this.query().sheet().code.mouseDragged(mx, my, button);
        } else if (this.model() != null) {
            this.model().drag(mx, my);
        }
    }

    @Override
    public void mouseReleased(final DesktopWindow window, final double mx, final double my, final int button) {
        if (this.query() != null) {
            this.query().sheet().code.mouseReleased(mx, my, button);
        } else if (this.model() != null) {
            this.model().release();
        }
    }

    @Override
    public boolean mouseScrolled(final double delta) {
        if (this.menu.isOpen()) {
            return this.menu.mouseScrolled(this.mouseX, this.mouseY, delta);
        }
        final int[] schemas = this.hits.box("top.home");
        if (this.model() != null) {
            this.model().scrolled(this.mouseY, delta, Screen.hasShiftDown());
        } else if (this.front == SERVER && schemas != null && this.mouseX < schemas[0] + YourIqlNavigator.WIDTH) {
            this.navigator.tree().scroll(delta);
        } else if (this.query() != null) {
            this.query().scrolled(this.mouseX, this.mouseY, delta, Screen.hasShiftDown());
        } else if (this.front == SERVER && this.pages.get(this.page) instanceof YourIqlAdminPage admin) {
            admin.scrolled(delta, Screen.hasShiftDown());
        }
        return true;
    }

    @Override
    public boolean takesTyping() {
        return this.query() != null || this.fields.typing();
    }

    @Override
    public boolean charTyped(final char c) {
        if (this.find != null && this.find.isOpen() && this.find.hasFocus()) {
            return this.find.charTyped(c);
        }
        return this.fields.charTyped(c) || this.query() != null && this.query().sheet().code.charTyped(c);
    }

    @Override
    public boolean wantsEscape() {
        return this.menu.isOpen() || this.fields.typing() || this.find != null && this.find.isOpen();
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
        if (this.fields.typing()) {
            final boolean done = key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER
                    || key == GLFW.GLFW_KEY_ESCAPE;
            this.fields.keyPressed(key, scanCode, modifiers);
            if (done) {
                this.fields.leave();
            }
            return true;
        }
        final YourIqlQueryPage query = this.query();
        if ((modifiers & GLFW.GLFW_MOD_CONTROL) != 0 && this.shortcut(key, query)) {
            return true;
        }
        if (query == null) {
            return false;
        }
        if (key == GLFW.GLFW_KEY_F5) {
            this.run(query, false);
            return true;
        }
        return query.sheet().code.keyPressed(key, scanCode, modifiers);
    }

    private boolean shortcut(final int key, @Nullable final YourIqlQueryPage query) {
        switch (key) {
            case GLFW.GLFW_KEY_T -> this.newQuery("");
            case GLFW.GLFW_KEY_N -> this.newModel();
            case GLFW.GLFW_KEY_O -> this.openScript();
            case GLFW.GLFW_KEY_W -> this.closeFront();
            case GLFW.GLFW_KEY_S -> this.save(false);
            case GLFW.GLFW_KEY_ENTER -> {
                if (query == null) {
                    return false;
                }
                this.run(query, true);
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

    /** The window opened last. */
    @Nullable
    public static YourIqlWorkbenchApp latest() {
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
        final YourIqlQueryPage query = this.query();
        if (query == null) {
            this.newQuery(statement);
        } else {
            query.sheet().code.setText(statement);
        }
    }

    /** The rows the query in front read last. */
    public List<List<String>> rows() {
        return this.query() == null || this.query().sheet().answer() == null ? List.of()
                : this.query().sheet().answer().rows();
    }

    /** Whether nothing asked of the server is still to be answered. */
    public boolean idle() {
        return this.session.schema() != null && this.session.sheets().stream().allMatch(one -> one.run == null);
    }

    /** What went wrong last, or empty when the last statement went. */
    public String lastWrong() {
        return this.session.log().isEmpty() || this.session.log().getFirst().ok() ? ""
                : this.session.log().getFirst().why();
    }

    /** Where a place of the drawing in front is on the desktop. */
    public int[] onDrawing(final int x, final int y) {
        return this.model() == null ? new int[] {0, 0} : this.model().onDesktop(x, y);
    }

    /** The model in front, or null while it is something else. */
    @Nullable
    public DataModel shownModel() {
        return this.model() == null ? null : this.model().model();
    }

    /** Draws a schema of the server as a model, as the Database menu does. */
    public void draw(final String database) {
        this.drawDatabase(database);
    }

    /** Opens the branch {@code key} of the schemas and chooses it. */
    public void branch(final String key) {
        this.navigator.tree().open(key);
        this.navigator.tree().pick(key);
    }
}
