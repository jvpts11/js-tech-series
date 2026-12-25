/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.engine.INetworkEngine;
import dev.jstech.computers.engine.NearData;
import dev.jstech.computers.engine.NetworkEngines;
import dev.jstech.computers.engine.QueryPlan;
import dev.jstech.computers.engine.prophet.ProphetModes;
import dev.jstech.computers.gui.layout.ProphetDeveloperLayout;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.IqlResultPayload;
import dev.jstech.computers.operation.payload.IsmsSchemaPayload;
import dev.jstech.computers.operation.payload.RequestIsmsSchemaPayload;
import dev.jstech.computers.operation.payload.RunIqlPayload;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.program.iql.IqlScript;
import dev.jstech.core.client.gui.component.Button;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.MenuBar;
import dev.jstech.core.client.gui.component.Panel;
import dev.jstech.core.client.gui.component.TextArea;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.guide.TextTable;
import dev.jstech.core.id.IStableName;
import dev.jstech.core.id.StableNames;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * Prophet IQL Developer, the Prophet Database's studio (computers/docs/design/databases.md): the Connections tree at
 * the left, the network with its engine's version, its pluggable catalogues, its views, states and PL/IQL, its Data
 * Guard and its reports; at the right the page picked. The catalogues' page lists each with its team, how it is open
 * and what is its own, and plugs, unplugs, opens and closes them; the worksheet runs statements and explains a query's
 * plan with where each step ran; the Data Guard page draws the primary, its standby and how far behind it is, with
 * switchover, failover and validation.
 *
 * <p>It speaks to the engine only by statements, as any program does, through the same path a studio's query tab
 * takes: what it draws is what the engine answered.
 */
public final class ProphetDeveloperApp implements IDesktopApp {

    private final IHostAddress host;
    private final IHostAddress monitor;
    private final int window;
    private final Panel root = new Panel();
    private final MenuBar menuBar = new MenuBar(96, MenuBar.HEIGHT);
    private final TextArea editor = new TextArea();
    private final List<Button> catalogueButtons = new ArrayList<>();
    private final List<Button> worksheetButtons = new ArrayList<>();
    private final List<Button> guardButtons = new ArrayList<>();
    private final List<Button> vectorButtons = new ArrayList<>();
    private final List<Hit> hits = new ArrayList<>();
    private OsSkin skin = OsSkin.fallback();
    private Page page = Page.CATALOGUES;
    @Nullable
    private IsmsSchemaPayload schema;
    private Answer catalogues = Answer.NONE;
    private Answer states = Answer.NONE;
    private Answer guard = Answer.NONE;
    private Answer list = Answer.NONE;
    private Answer results = Answer.NONE;
    /* The vector indexes of the database in use, the one shown, and whether the worksheet's last query searched. */
    private Answer vectors = Answer.NONE;
    private String vectorShown = "";
    private boolean searched;
    private String selected = "";
    private Text status = Text.EMPTY;
    private int asking;
    private boolean askedOnce;
    private final Every refresh = new Every(REFRESH_MS);
    private int scroll;
    private int seq;
    private int width = ProphetDeveloperLayout.DEFAULT_W;
    private int height = ProphetDeveloperLayout.DEFAULT_H;

    /** The program's id, whose window the desktop keeps with the machine. */
    public static final String KEY = Programs.PROPHET_DEVELOPER.toString();
    private static final StableNames<Page> PAGES = StableNames.of(Page.class);

    /* What each statement asked is for, as its answer's tab number says. */
    private static final int ASK_CATALOGUES = 1;
    private static final int ASK_STATES = 2;
    private static final int ASK_GUARD = 3;
    private static final int ASK_LIST = 4;
    private static final int ASK_WORKSHEET = 5;
    private static final int ASK_ACTION = 6;
    private static final int ASK_VECTORS = 7;
    private static final String SHOW_VECTORS = "SHOW VECTOR INDEXES";
    private static final String VECTOR_DISTANCE = "VECTOR_DISTANCE";
    /* SHOW VECTOR INDEXES's columns, by their places: the facts the page shows, then the status bar's bare ones. */
    private static final int[] VECTOR_FACT_CELLS = {1, 2, 3, 4, 5, 6, 7};
    private static final int VECTOR_BUILT = 8;
    private static final int VECTOR_COUNT = 9;
    private static final int VECTOR_EMBEDDER = 10;
    private static final int VECTOR_MACHINE = 11;
    private static final String CREATE_VECTOR = "CREATE VECTOR INDEX %s ON %s (item)";
    private static final String USING_MODEL = "  USING MODEL '%s';";
    private static final long REFRESH_MS = 1_500L;
    private static final float SMALL = 0.75f;
    private static final String EXPLAIN_PLAN = "EXPLAIN PLAN FOR ";
    private static final String PLUG_TEMPLATE = "CREATE PLUGGABLE DATABASE new_catalogue USING 'catalogue.pdb'";
    /* SHOW PDBS's column that says how each catalogue is open. */
    private static final int MODE_AT = 2;
    /* A plan's columns as the engine answers them: the last says where each step ran. */
    private static final int PLAN_COLUMNS = 4;
    /* The room between a column's widest cell and the next column, and the rows a table's columns are measured by. */
    private static final int COLUMN_GAP = 8;
    private static final int MEASURED_ROWS = 64;
    private static final int PLAN_WHERE_AT = 3;
    private static final String PLAN_WHERE_NAME = NearData.RAN_ON;

    /** Every studio window open on this client, which answers are routed among by window number. */
    private static final List<ProphetDeveloperApp> OPEN = new ArrayList<>();

    public ProphetDeveloperApp(final IHostAddress host, final IHostAddress monitor) {
        this.host = host;
        this.monitor = monitor;
        this.window = IsmsApp.nextWindowNumber();
        menuBar.add(GameText.resolve(ProphetDeveloperTexts.FILE), () -> List.of(
                        item(ProphetDeveloperTexts.PAGE_WORKSHEET, () -> open(Page.WORKSHEET))))
                .add(GameText.resolve(ProphetDeveloperTexts.EDIT), () -> List.of(
                        item(ProphetDeveloperTexts.RUN, this::runWorksheet)))
                .add(GameText.resolve(ProphetDeveloperTexts.VIEW), () -> List.of(
                        item(ProphetDeveloperTexts.PAGE_CATALOGUES, () -> open(Page.CATALOGUES)),
                        item(ProphetDeveloperTexts.DATA_GUARD, () -> open(Page.GUARD))))
                .add(GameText.resolve(ProphetDeveloperTexts.NAVIGATE), () -> List.of(
                        item(ProphetDeveloperTexts.PAGE_VIEWS, () -> open(Page.VIEWS)),
                        item(ProphetDeveloperTexts.PAGE_STATES, () -> open(Page.STATES)),
                        item(ProphetDeveloperTexts.PAGE_PLIQL, () -> open(Page.PLIQL))))
                .add(GameText.resolve(ProphetDeveloperTexts.RUN_MENU), () -> List.of(
                        item(ProphetDeveloperTexts.RUN, this::runWorksheet),
                        item(ProphetDeveloperTexts.EXPLAIN, this::explainWorksheet)))
                .add(GameText.resolve(ProphetDeveloperTexts.TOOLS), () -> List.of(
                        item(ProphetDeveloperTexts.VALIDATE, () -> act("VALIDATE STANDBY"))))
                .add(GameText.resolve(ProphetDeveloperTexts.WINDOW), () -> List.of(
                        item(ProphetDeveloperTexts.PAGE_WORKSHEET, () -> open(Page.WORKSHEET))))
                .add(GameText.resolve(ProphetDeveloperTexts.HELP), () -> List.of(
                        item(ProphetDeveloperTexts.REPORTS, () -> open(Page.REPORTS))));
        root.add(editor);
        catalogueButtons.add(root.add(new Button(GameText.resolve(ProphetDeveloperTexts.PLUG_IN), this::plugIn)));
        catalogueButtons.add(root.add(new Button(GameText.resolve(ProphetDeveloperTexts.UNPLUG), this::unplug)));
        catalogueButtons.add(root.add(new Button(GameText.resolve(ProphetDeveloperTexts.OPEN),
                () -> alterSelected("OPEN"))));
        catalogueButtons.add(root.add(new Button(GameText.resolve(ProphetDeveloperTexts.CLOSE),
                () -> alterSelected("CLOSE"))));
        worksheetButtons.add(root.add(new Button(GameText.resolve(ProphetDeveloperTexts.RUN), this::runWorksheet)));
        worksheetButtons.add(root.add(new Button(GameText.resolve(ProphetDeveloperTexts.EXPLAIN),
                this::explainWorksheet).setPrimary(true)));
        guardButtons.add(root.add(new Button(GameText.resolve(ProphetDeveloperTexts.SWITCHOVER),
                () -> act("SWITCHOVER")).setPrimary(true)));
        guardButtons.add(root.add(new Button(GameText.resolve(ProphetDeveloperTexts.FAILOVER),
                () -> act("FAILOVER"))));
        guardButtons.add(root.add(new Button(GameText.resolve(ProphetDeveloperTexts.VALIDATE),
                () -> act("VALIDATE STANDBY"))));
        vectorButtons.add(root.add(new Button(GameText.resolve(ProphetDeveloperTexts.REBUILD),
                () -> alterVector("ALTER INDEX %s REBUILD")).setPrimary(true)));
        vectorButtons.add(root.add(new Button(GameText.resolve(ProphetDeveloperTexts.DROP),
                () -> alterVector("DROP INDEX %s"))));
        OPEN.add(this);
    }

    /** An answer to a statement, for the window that asked. */
    public static void accept(final IqlResultPayload payload) {
        for (final ProphetDeveloperApp app : List.copyOf(OPEN)) {
            if (app.window == payload.window()) {
                app.take(payload);
            }
        }
    }

    /** The network as the window that asked it sees it: its name, its engine, its views and procedures. */
    public static void acceptSchema(final IsmsSchemaPayload payload) {
        for (final ProphetDeveloperApp app : List.copyOf(OPEN)) {
            if (app.window == payload.window()) {
                app.schema = payload;
            }
        }
    }

    /** The studio window opened last, for a test to drive. */
    @Nullable
    public static ProphetDeveloperApp latest() {
        return OPEN.isEmpty() ? null : OPEN.get(OPEN.size() - 1);
    }

    @Override
    public String title() {
        return GameText.resolve(ProphetDeveloperTexts.TITLE.with(connection()));
    }

    @Override
    public int defaultWidth() {
        return ProphetDeveloperLayout.DEFAULT_W;
    }

    @Override
    public int defaultHeight() {
        return ProphetDeveloperLayout.DEFAULT_H;
    }

    @Override
    public int minWidth() {
        return ProphetDeveloperLayout.MIN_W;
    }

    @Override
    public int minHeight() {
        return ProphetDeveloperLayout.MIN_H;
    }

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
    }

    @Override
    public void onClosed() {
        OPEN.remove(this);
    }

    @Override
    public void onRestored() {
        if (!OPEN.contains(this)) {
            OPEN.add(this);
        }
        refresh();
    }

    /* The page in front, then the worksheet as it was left. */
    @Override
    public String saveState() {
        return page.serializedName() + "\n" + editor.text();
    }

    @Override
    public void restoreState(final String state) {
        final int end = state == null ? -1 : state.indexOf('\n');
        if (end >= 0) {
            final Page left = PAGES.find(state.substring(0, end));
            page = left == null ? Page.CATALOGUES : left;
            editor.setText(state.substring(end + 1));
        }
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int w,
                              final int h, final int mouseX, final int mouseY, final float partialTick) {
        width = w;
        height = h;
        if (!askedOnce) {
            askedOnce = true;
            refresh();
            // A window the machine kept comes back on the page it was left at, whose rows have yet to be asked for.
            open(page);
        }
        if (!OffscreenDesktop.drawingFace() && refresh.due()) {
            refresh();
        }
        final UiContext ctx = new UiContext(skin, font, mouseX, mouseY, partialTick);
        final ProphetDeveloperPalette.Colours c = ProphetDeveloperPalette.colours();
        hits.clear();
        g.fill(x, y, x + w, y + h, skin.windowBg());
        drawTree(g, font, c, x, y + ProphetDeveloperLayout.MENU_H, h);
        final int px = x + ProphetDeveloperLayout.pageX();
        final int pw = ProphetDeveloperLayout.pageW(w);
        g.fill(px - 1, y + ProphetDeveloperLayout.MENU_H, x + w, y + ProphetDeveloperLayout.statusY(h), c.card());
        drawTitle(g, font, c, px, y + ProphetDeveloperLayout.MENU_H + 1);
        placeButtons(x, y, w, h);
        switch (page) {
            case CATALOGUES -> drawCatalogues(g, font, c, x, y, pw);
            case WORKSHEET -> drawWorksheet(g, font, c, x, y, pw, h);
            case GUARD -> drawGuard(g, font, c, x, y, w);
            case VECTOR -> drawVector(g, font, c, px, y, pw);
            default -> drawTable(g, font, c, px, y + ProphetDeveloperLayout.pageY(), pw,
                    ProphetDeveloperLayout.pageH(h), list, false);
        }
        root.render(g, ctx);
        drawStatus(g, font, c, x, y + ProphetDeveloperLayout.statusY(h), w);
        g.fill(x, y, x + w, y + MenuBar.HEIGHT, skin.windowBg());
        menuBar.setBounds(x, y, w, MenuBar.HEIGHT);
        menuBar.setWindow(x, y, w, h);
        menuBar.render(g, ctx);
    }

    @Override
    public void mouseClicked(final DesktopWindow win, final double mx, final double my, final int button) {
        if (menuBar.mouseClicked(mx, my, button) || root.mouseClicked(mx, my, button)) {
            return;
        }
        for (final Hit hit : hits) {
            if (mx >= hit.x() && mx < hit.x() + hit.w() && my >= hit.y() && my < hit.y() + hit.h()) {
                hit.action().run();
                return;
            }
        }
    }

    @Override
    public boolean mouseScrolled(final double delta) {
        scroll = Math.max(0, scroll + (delta > 0 ? -1 : 1));
        return true;
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        return menuBar.keyPressed(key, scanCode, modifiers) || root.keyPressed(key, scanCode, modifiers);
    }

    @Override
    public boolean takesTyping() {
        return page == Page.WORKSHEET && IDesktopApp.typingIn(root);
    }

    @Override
    public boolean charTyped(final char c) {
        return page == Page.WORKSHEET && root.charTyped(c);
    }

    /** Brings {@code to} to the front, asking the engine for what it lists. */
    public void open(final Page to) {
        page = to;
        scroll = 0;
        switch (to) {
            case VIEWS -> askList("QUERY * FROM views");
            case STATES -> askList("SHOW STATES");
            case PLIQL -> askList("QUERY * FROM procedures");
            case REPORTS -> askList("SHOW FEATURES");
            case GUARD -> ask(ASK_GUARD, "SHOW DATA GUARD");
            case CATALOGUES -> ask(ASK_CATALOGUES, "SHOW PDBS");
            case VECTOR -> ask(ASK_VECTORS, SHOW_VECTORS);
            case WORKSHEET -> {
            }
        }
    }

    /** Shows the vector index {@code name}, as a click on its row of the tree does. */
    public void showVector(final String name) {
        vectorShown = name;
        open(Page.VECTOR);
    }

    /** Each vector index as the engine answered it, its cells joined. */
    public List<String> vectorLines() {
        return lines(vectors);
    }

    /** Writes {@code text} in the worksheet, as typing it does. */
    public void typeWorksheet(final String text) {
        editor.setText(text);
    }

    /** Runs the worksheet's statements in order. */
    public void runWorksheet() {
        page = Page.WORKSHEET;
        searched = false;
        for (final IqlScript.Statement statement : statements()) {
            // A vector search's status bar names its index, its items and its model.
            searched |= statement.text().toUpperCase(Locale.ROOT).contains(VECTOR_DISTANCE);
            ask(ASK_WORKSHEET, statement.text());
        }
        if (searched) {
            ask(ASK_VECTORS, SHOW_VECTORS);
        }
    }

    /** Explains the plan of the worksheet's first statement, with where each step ran. */
    public void explainWorksheet() {
        page = Page.WORKSHEET;
        final List<IqlScript.Statement> statements = statements();
        if (!statements.isEmpty()) {
            ask(ASK_WORKSHEET, EXPLAIN_PLAN + statements.getFirst().text());
        }
    }

    /** The worksheet's statements as Run sends them: a block or a procedure whole, one a line where so written. */
    public List<IqlScript.Statement> statements() {
        final INetworkEngine prophet = NetworkEngines.get(NetworkEngines.PROPHET_DATABASE.program());
        return IqlScript.split(editor.text(), line -> prophet != null && prophet.unreadable(line) == null);
    }

    /** Picks the catalogue {@code name}, as a click on its row does. */
    public void select(final String name) {
        selected = name;
    }

    /** The page in front. */
    public Page page() {
        return page;
    }

    /** Whether something asked is not answered yet. */
    public boolean asking() {
        return asking > 0;
    }

    /** Each catalogue as its row reads: its name, its team, how it is open, and its views, states and procedures. */
    public List<String> catalogueLines() {
        return lines(catalogues);
    }

    /** Each row of the worksheet's last answer, its cells joined. */
    public List<String> resultLines() {
        return lines(results);
    }

    /** Each row of Data Guard as the engine answered it. */
    public List<String> guardLines() {
        return lines(guard);
    }

    /** What the worksheet's last answer said. */
    public String resultSaid() {
        return GameText.resolve(results.said());
    }

    /** What the status bar says. */
    public String statusText() {
        return GameText.resolve(statusLine());
    }

    private void take(final IqlResultPayload payload) {
        asking = Math.max(0, asking - 1);
        final Answer answer = new Answer(payload.ok(), payload.message(), payload.columns(), payload.rows());
        switch (payload.tab()) {
            case ASK_CATALOGUES -> {
                catalogues = answer;
                if (selected.isEmpty() && !answer.rows().isEmpty()) {
                    selected = cell(answer.rows().getFirst(), 0);
                }
            }
            case ASK_STATES -> states = answer;
            case ASK_GUARD -> guard = answer;
            case ASK_LIST -> list = answer;
            case ASK_VECTORS -> {
                vectors = answer;
                if (vectorRow() == null && !answer.rows().isEmpty()) {
                    vectorShown = cell(answer.rows().getFirst(), 0);
                }
            }
            case ASK_WORKSHEET -> {
                results = answer;
                status = payload.message();
            }
            default -> {
                status = payload.message();
                refresh();
            }
        }
    }

    private void refresh() {
        send(new RequestIsmsSchemaPayload(host, window));
        ask(ASK_CATALOGUES, "SHOW PDBS");
        ask(ASK_STATES, "SHOW STATES");
        ask(ASK_GUARD, "SHOW DATA GUARD");
        ask(ASK_VECTORS, SHOW_VECTORS);
    }

    /* Rebuild or Drop on the vector index shown: {@code statement} with its name. */
    private void alterVector(final String statement) {
        if (!vectorShown.isEmpty()) {
            act(String.format(Locale.ROOT, statement, vectorShown));
        }
    }

    /* The row of the vector index shown, or none. */
    @Nullable
    private List<Text> vectorRow() {
        for (final List<Text> row : vectors.rows()) {
            if (cell(row, 0).equals(vectorShown)) {
                return row;
            }
        }
        return null;
    }

    private void askList(final String statement) {
        list = Answer.NONE;
        ask(ASK_LIST, statement);
    }

    /* A statement whose answer is a change: the pages are asked again once it is answered. */
    private void act(final String statement) {
        ask(ASK_ACTION, statement);
    }

    private void ask(final int what, final String statement) {
        asking++;
        send(new RunIqlPayload(host, monitor, window, what, ++seq, statement));
    }

    private void send(final CustomPacketPayload payload) {
        PacketDistributor.sendToServer(payload);
    }

    /* Plug in writes the statement that plugs a catalogue in, for the player to name its file and run. */
    private void plugIn() {
        editor.setText(PLUG_TEMPLATE);
        page = Page.WORKSHEET;
    }

    /* Unplug writes the two statements that close the catalogue picked and unplug it into its file. */
    private void unplug() {
        if (selected.isEmpty()) {
            return;
        }
        editor.setText("ALTER PLUGGABLE DATABASE " + selected + " CLOSE;\nALTER PLUGGABLE DATABASE " + selected
                + " UNPLUG INTO '" + selected.toLowerCase(Locale.ROOT) + ".pdb'");
        page = Page.WORKSHEET;
    }

    private void alterSelected(final String how) {
        if (!selected.isEmpty()) {
            act("ALTER PLUGGABLE DATABASE " + selected + " " + how);
        }
    }

    private String connection() {
        return schema == null ? "" : GameText.resolve(schema.network()).toUpperCase(Locale.ROOT);
    }

    /* The running engine's version: the network's description names it last, after the engine's name. */
    private String version() {
        final String running = schema == null ? "" : schema.engine().running();
        return running.substring(running.lastIndexOf(' ') + 1);
    }

    private Text statusLine() {
        if (asking > 0 && page != Page.WORKSHEET) {
            return ProphetDeveloperTexts.ASKING.text();
        }
        final List<Text> vector = vectorRow();
        return switch (page) {
            case GUARD -> ProphetDeveloperTexts.STATUS_GUARD.with(guard.said(), Text.EMPTY);
            case WORKSHEET -> searched && vector != null ? searchStatus(vector) : status;
            case VECTOR -> vector == null ? ProphetDeveloperTexts.NO_VECTOR_INDEX.text()
                    : ProphetDeveloperTexts.STATUS_VECTOR.with(vectorShown, cell(vector, VECTOR_BUILT),
                            cell(vector, VECTOR_COUNT));
            default -> ProphetDeveloperTexts.STATUS.with(connection(), version(), catalogues.rows().size(),
                    openCatalogues());
        };
    }

    /* A vector search's status bar: its index, its items, its model and where that is loaded, or that it waits. */
    private Text searchStatus(final List<Text> vector) {
        final String machine = cell(vector, VECTOR_MACHINE);
        return machine.isEmpty() ? ProphetDeveloperTexts.STATUS_SEARCH_WAITS.with(vectorShown,
                cell(vector, VECTOR_COUNT), cell(vector, VECTOR_EMBEDDER))
                : ProphetDeveloperTexts.STATUS_SEARCH.with(vectorShown, cell(vector, VECTOR_COUNT),
                        cell(vector, VECTOR_EMBEDDER), machine);
    }

    private int openCatalogues() {
        int open = 0;
        for (final List<Text> row : catalogues.rows()) {
            final Text mode = said(row, MODE_AT);
            if (ProphetModes.readWrite(mode) || ProphetModes.readOnly(mode)) {
                open++;
            }
        }
        return open;
    }

    private void placeButtons(final int x, final int y, final int w, final int h) {
        final int px = x + ProphetDeveloperLayout.pageX();
        final boolean onCatalogues = page == Page.CATALOGUES;
        final int[] cx = ProphetDeveloperLayout.buttons(px, ProphetDeveloperLayout.CATALOGUE_BUTTONS);
        final int cy = y + ProphetDeveloperLayout.catalogueButtonsY(catalogues.rows().size());
        for (int i = 0; i < catalogueButtons.size(); i++) {
            catalogueButtons.get(i).setVisible(onCatalogues).setBounds(cx[i], cy,
                    ProphetDeveloperLayout.CATALOGUE_BUTTONS[i], ProphetDeveloperLayout.BUTTON_H);
        }
        final boolean onWorksheet = page == Page.WORKSHEET;
        editor.setVisible(onWorksheet).setBounds(px + 10, y + ProphetDeveloperLayout.pageY(),
                ProphetDeveloperLayout.pageW(w) - 10, ProphetDeveloperLayout.EDITOR_H);
        final int[] wx = ProphetDeveloperLayout.buttons(px, ProphetDeveloperLayout.WORKSHEET_BUTTONS);
        for (int i = 0; i < worksheetButtons.size(); i++) {
            worksheetButtons.get(i).setVisible(onWorksheet).setBounds(wx[i],
                    y + ProphetDeveloperLayout.worksheetButtonsY(), ProphetDeveloperLayout.WORKSHEET_BUTTONS[i],
                    ProphetDeveloperLayout.BUTTON_H);
        }
        final boolean onGuard = page == Page.GUARD;
        final int[] gx = ProphetDeveloperLayout.buttons(px, ProphetDeveloperLayout.GUARD_BUTTONS);
        for (int i = 0; i < guardButtons.size(); i++) {
            guardButtons.get(i).setVisible(onGuard).setBounds(gx[i], y + ProphetDeveloperLayout.guardButtonsY(),
                    ProphetDeveloperLayout.GUARD_BUTTONS[i], ProphetDeveloperLayout.BUTTON_H);
        }
        final boolean onVector = page == Page.VECTOR && vectorRow() != null;
        final int[] vx = ProphetDeveloperLayout.buttons(px, ProphetDeveloperLayout.VECTOR_BUTTONS);
        for (int i = 0; i < vectorButtons.size(); i++) {
            vectorButtons.get(i).setVisible(onVector).setBounds(vx[i], y + ProphetDeveloperLayout.vectorButtonsY(),
                    ProphetDeveloperLayout.VECTOR_BUTTONS[i], ProphetDeveloperLayout.BUTTON_H);
        }
    }

    // Drawing.

    private void drawTree(final GuiGraphics g, final Font font, final ProphetDeveloperPalette.Colours c,
                          final int x, final int y, final int h) {
        final int bottom = y - ProphetDeveloperLayout.MENU_H + ProphetDeveloperLayout.statusY(h);
        g.fill(x, y, x + ProphetDeveloperLayout.TREE_W, bottom, skin.fieldBg());
        Draw.outline(g, x, y, ProphetDeveloperLayout.TREE_W, bottom - y, skin.edge());
        int row = y + 2;
        row = treeRow(g, font, x, row, 0, GameText.resolve(ProphetDeveloperTexts.CONNECTIONS), false, skin.text(),
                null);
        row = treeRow(g, font, x, row, 1, "v " + connection(), false, skin.text(), null);
        row = treeRow(g, font, x, row, 2, GameText.resolve(ProphetDeveloperTexts.DATABASE.with(version())), false,
                skin.dim(), null);
        row = treeRow(g, font, x, row, 2, "v " + GameText.resolve(ProphetDeveloperTexts.CATALOGUES),
                page == Page.CATALOGUES, skin.text(), () -> open(Page.CATALOGUES));
        for (final List<Text> catalogue : catalogues.rows()) {
            final String name = cell(catalogue, 0);
            row = treeRow(g, font, x, row, 3, name, page == Page.CATALOGUES && name.equals(selected), skin.text(),
                    () -> {
                        selected = name;
                        open(Page.CATALOGUES);
                    });
        }
        final int views = schema == null ? 0 : schema.views().size();
        final int procedures = schema == null ? 0 : schema.procedures().size();
        row = treeRow(g, font, x, row, 2, "> " + GameText.resolve(ProphetDeveloperTexts.VIEWS.with(views)),
                page == Page.VIEWS, skin.text(), () -> open(Page.VIEWS));
        // The AI Vector Search's indexes, each its own row under them.
        row = treeRow(g, font, x, row, 2, (vectors.rows().isEmpty() ? "> " : "v ")
                + GameText.resolve(ProphetDeveloperTexts.VECTOR_INDEXES), page == Page.VECTOR && vectorRow() == null,
                skin.text(), () -> open(Page.VECTOR));
        for (final List<Text> vector : vectors.rows()) {
            final String name = cell(vector, 0);
            row = treeRow(g, font, x, row, 3, name.toUpperCase(Locale.ROOT), page == Page.VECTOR
                    && name.equals(vectorShown), skin.text(), () -> showVector(name));
        }
        row = treeRow(g, font, x, row, 2, "> " + GameText.resolve(ProphetDeveloperTexts.STATES.with(
                states.rows().size())), page == Page.STATES, skin.text(), () -> open(Page.STATES));
        row = treeRow(g, font, x, row, 2, "> " + GameText.resolve(ProphetDeveloperTexts.PLIQL.with(procedures)),
                page == Page.PLIQL, skin.text(), () -> open(Page.PLIQL));
        row = treeRow(g, font, x, row, 2, "> " + GameText.resolve(ProphetDeveloperTexts.DATA_GUARD),
                page == Page.GUARD, skin.text(), () -> open(Page.GUARD));
        treeRow(g, font, x, row, 2, "> " + GameText.resolve(ProphetDeveloperTexts.REPORTS), page == Page.REPORTS,
                skin.text(), () -> open(Page.REPORTS));
    }

    /* One row of the tree, {@code depth} in; lit when its page is in front. The row under it. */
    private int treeRow(final GuiGraphics g, final Font font, final int x, final int y, final int depth,
                        final String label, final boolean lit, final int ink, @Nullable final Runnable action) {
        final int w = ProphetDeveloperLayout.TREE_W - 2;
        final int ground = lit ? skin.listSelect() : skin.fieldBg();
        if (lit) {
            g.fill(x + 1, y - 1, x + 1 + w, y + ProphetDeveloperLayout.TREE_ROW_H - 1, ground);
        }
        final int tx = x + 3 + depth * ProphetDeveloperLayout.INDENT;
        Draw.text(g, font, Texts.clip(font, label, x + w - tx), tx, y, ink, ground);
        if (action != null) {
            hits.add(new Hit(x + 1, y - 1, w, ProphetDeveloperLayout.TREE_ROW_H, action));
        }
        return y + ProphetDeveloperLayout.TREE_ROW_H;
    }

    private void drawTitle(final GuiGraphics g, final Font font, final ProphetDeveloperPalette.Colours c,
                           final int x, final int y) {
        final String title = GameText.resolve(page.title());
        final int w = font.width(title) + 6;
        Draw.outline(g, x, y, w, ProphetDeveloperLayout.TITLE_H, c.status());
        Draw.text(g, font, title, x + 3, y + 2, c.statement(), c.card());
    }

    private void drawCatalogues(final GuiGraphics g, final Font font, final ProphetDeveloperPalette.Colours c,
                                final int x, final int y, final int pw) {
        final int px = x + ProphetDeveloperLayout.pageX();
        paragraph(g, font, GameText.resolve(ProphetDeveloperTexts.CATALOGUES_INTRO), px,
                y + ProphetDeveloperLayout.pageY(), pw, c.text(), c.card());
        final int ty = y + ProphetDeveloperLayout.cataloguesTableY();
        final int rows = catalogues.rows().size();
        final int th = ProphetDeveloperLayout.cataloguesTableH(rows);
        final List<TextKey> names = List.of(ProphetDeveloperTexts.COL_CATALOGUE, ProphetDeveloperTexts.COL_TEAM,
                ProphetDeveloperTexts.COL_OPEN, ProphetDeveloperTexts.COL_VIEWS, ProphetDeveloperTexts.COL_STATES,
                ProphetDeveloperTexts.COL_PROCS);
        final int[] xs = ProphetDeveloperLayout.fitted(px + 2, pw - 4, widest(font, names.stream()
                .map(GameText::resolve).toList(), catalogues.rows()));
        header(g, font, c, px, ty, pw, xs, names);
        Draw.outline(g, px, ty, pw, th, c.edge());
        int ry = ty + ProphetDeveloperLayout.COLUMNS_H + 1;
        if (rows == 0) {
            Draw.text(g, font, Texts.clip(font, GameText.resolve(ProphetDeveloperTexts.NO_CATALOGUES), pw - 6),
                    px + 3, ry, c.dim(), c.card());
        }
        for (final List<Text> row : catalogues.rows()) {
            final String name = cell(row, 0);
            final boolean lit = name.equals(selected);
            final int ground = lit ? c.selected() : c.card();
            if (lit) {
                g.fill(px + 1, ry - 1, px + pw - 1, ry + ProphetDeveloperLayout.ROW_H - 1, ground);
            }
            for (int i = 0; i < xs.length && i < row.size(); i++) {
                final String said = cell(row, i);
                final int ink = i == MODE_AT ? modeInk(c, row.get(i)) : c.text();
                final int room = (i + 1 < xs.length ? xs[i + 1] : px + pw) - xs[i] - 3;
                Draw.text(g, font, Texts.clip(font, said, room), xs[i], ry, ink, ground);
            }
            hits.add(new Hit(px + 1, ry - 1, pw - 2, ProphetDeveloperLayout.ROW_H, () -> selected = name));
            ry += ProphetDeveloperLayout.ROW_H;
        }
        final int noteY = y + ProphetDeveloperLayout.catalogueButtonsY(rows) + ProphetDeveloperLayout.BUTTON_H + 4;
        paragraph(g, font, GameText.resolve(ProphetDeveloperTexts.CATALOGUES_NOTE), px, noteY, pw, c.text(),
                c.card());
    }

    private void drawWorksheet(final GuiGraphics g, final Font font, final ProphetDeveloperPalette.Colours c,
                               final int x, final int y, final int pw, final int h) {
        final int px = x + ProphetDeveloperLayout.pageX();
        final int ey = y + ProphetDeveloperLayout.pageY();
        g.fill(px, ey, px + pw, ey + ProphetDeveloperLayout.EDITOR_H, skin.fieldBg());
        Draw.outline(g, px, ey, pw, ProphetDeveloperLayout.EDITOR_H, c.edge());
        final int lines = Math.max(1, editor.document().lineCount());
        for (int i = 0; i < lines && i < editor.visibleLines(); i++) {
            Draw.text(g, font, Integer.toString(editor.firstVisibleLine() + i + 1), px + 2,
                    editor.textTop() + i * editor.lineHeight(), c.statement(), skin.fieldBg());
        }
        final int ry = y + ProphetDeveloperLayout.resultsY();
        final int rh = ProphetDeveloperLayout.resultsH(h);
        drawTable(g, font, c, px, ry, pw, rh, results, isPlan(results));
        paragraph(g, font, GameText.resolve(results.said()), px, ry + rh + 2, pw, results.ok() ? c.text()
                : c.onServer(), c.card());
    }

    /*
     * A vector index's page: its facts a line each (its table and column, its model and where it is loaded, what it
     * reads, its items, what it weighs), Rebuild and Drop, then the statement that makes such an index and what the
     * search is.
     */
    private void drawVector(final GuiGraphics g, final Font font, final ProphetDeveloperPalette.Colours c,
                            final int px, final int y, final int pw) {
        final List<Text> vector = vectorRow();
        if (vector == null) {
            paragraph(g, font, GameText.resolve(ProphetDeveloperTexts.NO_VECTOR_INDEX), px,
                    y + ProphetDeveloperLayout.pageY(), pw, c.text(), c.card());
            return;
        }
        final TextKey[] labels = {ProphetDeveloperTexts.FACT_TABLE, ProphetDeveloperTexts.FACT_COLUMN,
            ProphetDeveloperTexts.FACT_MODEL, ProphetDeveloperTexts.FACT_LOADED, ProphetDeveloperTexts.FACT_READS,
            ProphetDeveloperTexts.FACT_ITEMS, ProphetDeveloperTexts.FACT_SIZE};
        int ly = y + ProphetDeveloperLayout.pageY();
        final int valueX = px + ProphetDeveloperLayout.VECTOR_LABEL_W;
        for (int i = 0; i < labels.length; i++) {
            Draw.text(g, font, GameText.resolve(labels[i]), px, ly, c.dim(), c.card());
            Draw.text(g, font, Texts.clip(font, cell(vector, VECTOR_FACT_CELLS[i]), px + pw - valueX), valueX, ly,
                    c.text(), c.card());
            ly += ProphetDeveloperLayout.LINE_H;
        }
        int ny = y + ProphetDeveloperLayout.vectorNotesY();
        // The statement is the query language's own words, the same in every language of the game.
        final String statement = String.format(Locale.ROOT, CREATE_VECTOR, vectorShown.toLowerCase(Locale.ROOT),
                cell(vector, 1));
        final String using = String.format(Locale.ROOT, USING_MODEL, cell(vector, VECTOR_EMBEDDER));
        Draw.text(g, font, Texts.clip(font, statement, pw), px, ny, c.statement(), c.card());
        ny += ProphetDeveloperLayout.LINE_H;
        Draw.text(g, font, Texts.clip(font, using, pw), px, ny, c.statement(), c.card());
        ny += ProphetDeveloperLayout.LINE_H;
        Draw.text(g, font, Texts.clip(font, GameText.resolve(ProphetDeveloperTexts.VECTOR_NOTE_1), pw), px, ny,
                c.text(), c.card());
        ny += ProphetDeveloperLayout.LINE_H;
        Draw.text(g, font, Texts.clip(font, GameText.resolve(ProphetDeveloperTexts.VECTOR_NOTE_2), pw), px, ny,
                c.text(), c.card());
    }

    private void drawGuard(final GuiGraphics g, final Font font, final ProphetDeveloperPalette.Colours c,
                           final int x, final int y, final int w) {
        final int px = x + ProphetDeveloperLayout.pageX();
        final int by = y + ProphetDeveloperLayout.pageY() + ProphetDeveloperLayout.PAD;
        final int bw = ProphetDeveloperLayout.boxW(w);
        final List<Text> primary = guard.rows().isEmpty() ? List.of() : guard.rows().getFirst();
        final List<Text> standby = guard.rows().size() > 1 ? guard.rows().get(1) : List.of();
        box(g, font, c, px, by, bw, ProphetDeveloperTexts.PRIMARY, c.open(),
                GameText.resolve(ProphetDeveloperTexts.MAINFRAME.with(cell(primary, 1))), connection());
        final int sx = x + ProphetDeveloperLayout.standbyX(w);
        box(g, font, c, sx, by, bw, ProphetDeveloperTexts.STANDBY, c.statement(), standby.isEmpty()
                        ? GameText.resolve(ProphetDeveloperTexts.NO_STANDBY)
                        : GameText.resolve(ProphetDeveloperTexts.MAINFRAME.with(cell(standby, 1))),
                standby.isEmpty() ? "" : GameText.resolve(ProphetDeveloperTexts.AS_STANDBY.with(connection())));
        final int ay = by + ProphetDeveloperLayout.BOX_H / 2;
        g.fill(px + bw + 2, ay, sx - 2, ay + 1, c.statement());
        Draw.text(g, font, GameText.resolve(ProphetDeveloperTexts.SYNC), px + bw + 6, ay - 10, c.statement(),
                c.card());
        final int fy = y + ProphetDeveloperLayout.factsY();
        final String primaryName = cell(primary, 1);
        // The labels keep their room, the longest names the Mainframe; what they are of is clipped before them.
        int labels = font.width(GameText.resolve(ProphetDeveloperTexts.IF_GOES.with(primaryName)));
        for (final TextKey label : List.of(ProphetDeveloperTexts.TRANSPORT_LAG, ProphetDeveloperTexts.APPLY_LAG,
                ProphetDeveloperTexts.PROTECTION, ProphetDeveloperTexts.LAST_SWITCHOVER)) {
            labels = Math.max(labels, font.width(GameText.resolve(label)));
        }
        final int valueX = px + Math.min(labels + COLUMN_GAP, ProphetDeveloperLayout.pageW(w) / 2);
        fact(g, font, c, px, valueX, fy, ProphetDeveloperTexts.TRANSPORT_LAG.text(),
                standby.isEmpty() ? "" : GameText.resolve(ProphetDeveloperTexts.SECONDS.with(0)), c.open());
        fact(g, font, c, px, valueX, fy + ProphetDeveloperLayout.ROW_H, ProphetDeveloperTexts.APPLY_LAG.text(),
                cell(standby, 3), c.open());
        fact(g, font, c, px, valueX, fy + 2 * ProphetDeveloperLayout.ROW_H, ProphetDeveloperTexts.PROTECTION.text(),
                GameText.resolve(ProphetDeveloperTexts.MAX_AVAILABILITY), c.text());
        fact(g, font, c, px, valueX, fy + 3 * ProphetDeveloperLayout.ROW_H,
                ProphetDeveloperTexts.LAST_SWITCHOVER.text(), cell(primary, 4), c.text());
        fact(g, font, c, px, valueX, fy + 4 * ProphetDeveloperLayout.ROW_H,
                ProphetDeveloperTexts.IF_GOES.with(primaryName), standby.isEmpty()
                        ? GameText.resolve(ProphetDeveloperTexts.NOBODY_TAKES_OVER)
                        : GameText.resolve(ProphetDeveloperTexts.TAKES_OVER.with(cell(standby, 1))), c.text());
    }

    private void box(final GuiGraphics g, final Font font, final ProphetDeveloperPalette.Colours c, final int x,
                     final int y, final int w, final TextKey role, final int roleInk, final String first,
                     final String second) {
        Draw.outline(g, x, y, w, ProphetDeveloperLayout.BOX_H, c.statement());
        Draw.text(g, font, GameText.resolve(role), x + 4, y + 3, roleInk, c.card());
        Draw.text(g, font, Texts.clip(font, first, w - 8), x + 4, y + 14, c.text(), c.card());
        Draw.text(g, font, Texts.clip(font, second, w - 8), x + 4, y + 24, c.dim(), c.card());
    }

    private void fact(final GuiGraphics g, final Font font, final ProphetDeveloperPalette.Colours c, final int x,
                      final int valueX, final int y, final Text label, final String value, final int ink) {
        Draw.text(g, font, Texts.clip(font, GameText.resolve(label), valueX - x - 3), x, y, c.dim(), c.card());
        Draw.text(g, font, Texts.clip(font, value, x + ProphetDeveloperLayout.pageW(width) - valueX), valueX, y, ink,
                c.card());
    }

    /*
     * A table of what the engine answered, its column names upper case; a plan's last column coloured by where each
     * step ran.
     */
    private void drawTable(final GuiGraphics g, final Font font, final ProphetDeveloperPalette.Colours c,
                           final int x, final int y, final int w, final int h, final Answer answer,
                           final boolean plan) {
        if (answer.columns().isEmpty()) {
            if (!answer.rows().isEmpty() || answer == list) {
                Draw.text(g, font, GameText.resolve(ProphetDeveloperTexts.NO_ROWS), x + 2, y + 2, c.dim(), c.card());
            }
            return;
        }
        final int[] xs = plan ? ProphetDeveloperLayout.columns(x + 2, w - 4, ProphetDeveloperLayout.PLAN_COLUMNS)
                : ProphetDeveloperLayout.fitted(x + 2, w - 4, widest(font, answer.columns().stream()
                        .map(name -> name.toUpperCase(Locale.ROOT)).toList(), answer.rows()));
        g.fill(x, y, x + w, y + ProphetDeveloperLayout.COLUMNS_H, c.header());
        for (int i = 0; i < xs.length && i < answer.columns().size(); i++) {
            final int room = (i + 1 < xs.length ? xs[i + 1] : x + w) - xs[i] - 3;
            Draw.text(g, font, Texts.clip(font, answer.columns().get(i).toUpperCase(Locale.ROOT), room), xs[i],
                    y + 1, c.dim(), c.header());
        }
        Draw.outline(g, x, y, w, h, c.edge());
        final int fit = ProphetDeveloperLayout.rowsFitting(h, ProphetDeveloperLayout.ROW_H);
        scroll = Math.max(0, Math.min(scroll, Math.max(0, answer.rows().size() - fit)));
        int ry = y + ProphetDeveloperLayout.COLUMNS_H + 1;
        for (int r = scroll; r < answer.rows().size() && r - scroll < fit; r++) {
            final List<Text> row = answer.rows().get(r);
            for (int i = 0; i < xs.length && i < row.size(); i++) {
                final String said = cell(row, i);
                final int ink = plan && i == PLAN_WHERE_AT ? whereInk(c, row.get(i)) : c.text();
                final int room = (i + 1 < xs.length ? xs[i + 1] : x + w) - xs[i] - 3;
                Draw.text(g, font, Texts.clip(font, said, room), xs[i], ry, ink, c.card());
            }
            ry += ProphetDeveloperLayout.ROW_H;
        }
    }

    private void header(final GuiGraphics g, final Font font, final ProphetDeveloperPalette.Colours c, final int x,
                        final int y, final int w, final int[] xs, final List<TextKey> names) {
        g.fill(x, y, x + w, y + ProphetDeveloperLayout.COLUMNS_H, c.header());
        for (int i = 0; i < xs.length && i < names.size(); i++) {
            final int room = (i + 1 < xs.length ? xs[i + 1] : x + w) - xs[i] - 3;
            Draw.text(g, font, Texts.clip(font, GameText.resolve(names.get(i)), room), xs[i], y + 1, c.dim(),
                    c.header());
        }
    }

    private void paragraph(final GuiGraphics g, final Font font, final String text, final int x, final int y,
                           final int w, final int ink, final int ground) {
        int line = y;
        for (final String part : TextTable.wrap(text, w, font::width)) {
            Draw.text(g, font, part, x, line, ink, ground);
            line += ProphetDeveloperLayout.LINE_H;
        }
    }

    private void drawStatus(final GuiGraphics g, final Font font, final ProphetDeveloperPalette.Colours c,
                            final int x, final int y, final int w) {
        g.fill(x, y, x + w, y + ProphetDeveloperLayout.STATUS_H, c.status());
        Draw.text(g, font, Texts.clip(font, GameText.resolve(statusLine()), (int) ((w - 6) / SMALL)), x + 3, y + 3,
                c.statusText(), c.status(), SMALL);
    }

    private static int modeInk(final ProphetDeveloperPalette.Colours c, final Text mode) {
        return ProphetModes.readWrite(mode) ? c.open() : ProphetModes.readOnly(mode) ? c.readOnly() : c.dim();
    }

    /* A plan's last cell, coloured by where the step ran: its words are the engine's, in the reader's language. */
    private static int whereInk(final ProphetDeveloperPalette.Colours c, final Text said) {
        final QueryPlan.Where where = QueryPlan.Where.of(said);
        return where == QueryPlan.Where.DRIVE ? c.onDrive()
                : where == QueryPlan.Where.MEMORY || where == QueryPlan.Where.PIM ? c.inMemory() : c.onServer();
    }

    private static boolean isPlan(final Answer answer) {
        return answer.columns().size() == PLAN_COLUMNS
                && answer.columns().get(PLAN_WHERE_AT).equalsIgnoreCase(PLAN_WHERE_NAME);
    }

    /* The widest thing in each column of a table, its name or a cell, with the gap before the next. */
    private static int[] widest(final Font font, final List<String> names, final List<List<Text>> rows) {
        final int[] wants = new int[names.size()];
        for (int i = 0; i < wants.length; i++) {
            wants[i] = font.width(names.get(i)) + COLUMN_GAP;
            for (int r = 0; r < Math.min(rows.size(), MEASURED_ROWS); r++) {
                wants[i] = Math.max(wants[i], font.width(cell(rows.get(r), i)) + COLUMN_GAP);
            }
        }
        return wants;
    }

    private static List<String> lines(final Answer answer) {
        final List<String> out = new ArrayList<>();
        for (final List<Text> row : answer.rows()) {
            final List<String> cells = new ArrayList<>();
            for (final Text cell : row) {
                cells.add(GameText.resolve(cell));
            }
            out.add(String.join(" | ", cells));
        }
        return out;
    }

    private static String cell(final List<Text> row, final int at) {
        return GameText.resolve(said(row, at));
    }

    /* A cell as the engine answered it, before the player's language reads it. */
    private static Text said(final List<Text> row, final int at) {
        return at < row.size() ? row.get(at) : Text.EMPTY;
    }

    private static ContextMenu.Item item(final TextKey label, final Runnable action) {
        return new ContextMenu.Item(GameText.resolve(label), true, action);
    }

    /** A page of the studio, with its title. */
    public enum Page implements IStableName {
        CATALOGUES("catalogues", ProphetDeveloperTexts.PAGE_CATALOGUES),
        WORKSHEET("worksheet", ProphetDeveloperTexts.PAGE_WORKSHEET),
        GUARD("guard", ProphetDeveloperTexts.DATA_GUARD),
        VIEWS("views", ProphetDeveloperTexts.PAGE_VIEWS),
        STATES("states", ProphetDeveloperTexts.PAGE_STATES),
        PLIQL("pliql", ProphetDeveloperTexts.PAGE_PLIQL),
        REPORTS("reports", ProphetDeveloperTexts.PAGE_REPORTS),
        VECTOR("vector", ProphetDeveloperTexts.PAGE_VECTOR);

        private final String name;
        private final TextKey title;

        Page(final String name, final TextKey title) {
            this.name = name;
            this.title = title;
        }

        /** The page's name in the state the machine keeps of the window. */
        @Override
        public String serializedName() {
            return name;
        }

        /** The page's title, as its tab writes it. */
        public TextKey title() {
            return title;
        }
    }

    /** What the engine answered a statement: whether it went, what it said, and its table. */
    private record Answer(boolean ok, Text said, List<String> columns, List<List<Text>> rows) {

        static final Answer NONE = new Answer(true, Text.EMPTY, List.of(), List.of());
    }

    /** A place that does something when clicked. */
    private record Hit(int x, int y, int w, int h, Runnable action) {
    }
}
