/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.contraption.ContraptionRule;
import dev.jstech.computers.contraption.ContraptionShape;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.contraption.ContraptionActPayload;
import dev.jstech.computers.operation.payload.contraption.ContraptionHullPayload;
import dev.jstech.computers.operation.payload.contraption.ContraptionsPayload;
import dev.jstech.computers.operation.payload.contraption.ContraptionsPayload.Detail;
import dev.jstech.computers.operation.payload.contraption.ContraptionsPayload.Row;
import dev.jstech.computers.operation.payload.contraption.ContraptionsPayload.Thing;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * The Contraption Manager (computers/docs/design/programs.md): every moving thing the network reaches, a ship, a
 * train or a crane, with what is aboard that has a name, a panel to work it from, and what it does by itself.
 */
public final class ContraptionManagerApp implements IDesktopApp {

    private final IHostAddress host;
    private final IHostAddress monitor;
    private final DbFiles files;
    private final PageFields fields = new PageFields();
    private final TaskHits hits = new TaskHits();
    private final ContextMenu menu = new ContextMenu(110, 11);
    private final SearchBox search = new SearchBox("find", ContraptionTexts.FIND);
    private final ContraptionView view = new ContraptionView();
    private final ContraptionAboardPage aboard = new ContraptionAboardPage(this);
    private final ContraptionControlsPage controls = new ContraptionControlsPage(this);
    private final ContraptionRulesPage rules = new ContraptionRulesPage(this);
    private final Every ask = new Every(ASK_MS);
    private OsSkin skin = OsSkin.fallback();
    private List<Row> rows = List.of();
    @Nullable
    private Detail detail;
    private String shown = "";
    private Page page = Page.ABOARD;
    private int part;
    private int scroll;
    private boolean told;
    /** The contraption whose name is being typed, by its key, or empty. */
    private String renaming = "";
    private String hint = "";
    private int[] controlsTab = {0, 0, 0, 0};
    private int mouseX;
    private int mouseY;
    private int listRight;
    private boolean inView;

    private static final ProgramWindows<ContraptionManagerApp> WINDOWS = new ProgramWindows<>();
    private static final long ASK_MS = 1_000L;
    private static final int LIST_W = 112;
    private static final int HEAD_H = 24;
    private static final int ROW_H = 27;
    private static final int NOTE_H = 40;
    private static final String SCRIPT = "sgs";

    /** The pages of a contraption. */
    private enum Page {
        ABOARD(ContraptionTexts.ABOARD),
        CONTROLS(ContraptionTexts.CONTROLS),
        RULES(ContraptionTexts.RULES);

        private final TextKey title;

        Page(final TextKey title) {
            this.title = title;
        }
    }

    public ContraptionManagerApp(final IHostAddress host, final IHostAddress monitor) {
        this.host = host;
        this.monitor = monitor;
        this.files = new DbFiles(host, this);
    }

    /** What the network's Mainframe says of its contraptions. */
    public static void accept(final ContraptionsPayload payload) {
        WINDOWS.each(payload.host(), window -> window.take(payload));
    }

    /** The blocks of a contraption's part. */
    public static void acceptHull(final ContraptionHullPayload payload) {
        WINDOWS.each(payload.host(), window -> {
            if (payload.key().equals(window.shown) && payload.part() == window.part) {
                window.view.take(payload);
            }
        });
    }

    private void take(final ContraptionsPayload payload) {
        this.rows = payload.rows();
        this.told = true;
        this.detail = payload.detail().orElse(null);
        if (this.shown.isEmpty() && !this.rows.isEmpty()) {
            this.show(this.rows.getFirst().key());
        }
    }

    private void show(final String key) {
        this.shown = key;
        this.part = 0;
        this.detail = null;
        this.view.clear();
        this.send(ContraptionActPayload.ASK, "", 0, "", Optional.empty());
        this.askHull();
    }

    private void askHull() {
        this.send(ContraptionActPayload.HULL, "", this.part, "", Optional.empty());
    }

    private void send(final byte action, final String thing, final int number, final String words,
                      final Optional<ContraptionRule> rule) {
        WINDOWS.ask(this.host, this, new ContraptionActPayload(this.host, this.monitor, this.shown, action, thing,
                number, words, rule));
    }

    // what its pages ask of it

    PageFields fields() {
        return this.fields;
    }

    ContraptionView view() {
        return this.view;
    }

    ContraptionRulesPage rules() {
        return this.rules;
    }

    int part() {
        return this.part;
    }

    /** Shows the part something picked is on, another car of a train perhaps. */
    void part(final int which) {
        if (which != this.part) {
            this.part = which;
            this.view.clear();
            this.askHull();
        }
    }

    void act(final byte action, final String thing, final int number, final String words) {
        this.send(action, thing, number, words, Optional.empty());
    }

    /** Sets something aboard, shown so at once while the answer comes. */
    void set(final String thing, final int value) {
        this.act(ContraptionActPayload.SET, thing, value, "");
        if (this.detail != null) {
            final Detail was = this.detail;
            this.detail = new Detail(was.key(), was.height(), was.speed(), was.climb(), was.turn(), was.heading(),
                    was.stores(),
                    was.items(), was.room(), was.stress(), was.capacity(), was.blocks(), was.things().stream().map(one ->
                    one.id().equals(thing) ? new Thing(one.id(), one.name(), one.detail(), value, one.part(), one.x(),
                            one.y(), one.z()) : one).toList(), was.panel(), was.rules(), was.heights());
        }
    }

    void rule(final int index, final ContraptionRule rule) {
        this.send(ContraptionActPayload.RULE, "", index, "", Optional.of(rule));
    }

    void dropRule(final int index) {
        this.act(ContraptionActPayload.DROP_RULE, "", index, "");
    }

    void toRules() {
        this.page = Page.RULES;
    }

    void togglePanel(final Detail of, final String thing) {
        final String kept = of.panel().stream().filter(one -> PanelItem.of(one).id().equals(thing)).findFirst()
                .orElse(thing);
        this.act(ContraptionActPayload.PANEL, kept, 0, "");
    }

    void hint(final String words) {
        this.hint = words;
    }

    void drop(final List<ContextMenu.Item> items, final int x, final int y) {
        PageMenus.drop(this.menu, items, x, y);
    }

    /** Whether the one shown is a ship, whose height is for its burners to say. */
    boolean flies() {
        final Row row = this.row();
        return row != null && ContraptionShape.named(row.shape()) == ContraptionShape.SHIP;
    }

    String shownName() {
        final Row row = this.row();
        return row == null ? "" : row.name();
    }

    void saveScript(final String words) {
        this.files.saveAs(ContraptionTexts.AS_SIGMA, ContraptionTexts.SCRIPTS, SCRIPT, "Rules." + SCRIPT, words,
                path -> { });
    }

    /** Back, Stop and Ahead for a shaft, each {@code w} wide: the way it turns, at the speed it has or a slow one. */
    void speeds(final PagePen pen, final Thing thing, final int x, final int y, final int w) {
        final TextKey[] words = {ContraptionTexts.BACK, ContraptionTexts.STOP, ContraptionTexts.AHEAD};
        for (int i = 0; i < words.length; i++) {
            final int way = i - 1;
            final boolean on = Integer.signum(thing.value()) == way;
            final int at = x + i * (w + 2);
            pen.fill(at, y, w, 16, on ? pen.accent() : pen.over(at, y, w, 16) ? pen.soft() : pen.page());
            pen.outline(at, y, w, 16, on ? pen.accent() : pen.line());
            pen.smallMid(pen.cut(PagePen.say(words[i]), w - 2), at + w / 2, y + 5, on ? pen.skin().buttonText(true)
                    : pen.ink());
            final int fast = thing.value() == 0 ? 32 : Math.abs(thing.value());
            pen.spot("turn." + i + "." + thing.id(), at, y, w, 16, () -> this.set(thing.id(), way * fast));
        }
    }

    @Nullable
    private Row row() {
        return this.rows.stream().filter(one -> one.key().equals(this.shown)).findFirst().orElse(null);
    }

    // the window

    @Override
    public String title() {
        return GameText.resolve(ContraptionTexts.TITLE);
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
        return 330;
    }

    @Override
    public int minHeight() {
        return 210;
    }

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
    }

    @Override
    public void onClosed() {
        this.view.dispose();
        this.files.close();
    }

    /** The contraption shown, the page of it, and what is picked on each page. */
    @Override
    public void shares(final SharedFields fields) {
        fields.text("shown", () -> this.shown, told -> {
            if (!told.isEmpty()) {
                this.show(told);
            }
        })
                .number("part", () -> this.part, this::part)
                .one("page", () -> this.page, told -> this.page = told, Page.values())
                .text("search", this.search::words, this.search::show)
                .number("scroll", () -> this.scroll, told -> this.scroll = Math.max(0, told));
        this.aboard.shares(fields);
        this.controls.shares(fields);
        this.rules.shares(fields);
        this.fields.shares(fields, "typed");
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mx, final int my, final float partialTick) {
        this.mouseX = mx;
        this.mouseY = my;
        this.hits.clear();
        this.fields.begin();
        this.hint = "";
        this.view.view().setVisible(false);
        if (!OffscreenDesktop.drawingFace() && (!this.told || this.ask.due())) {
            this.send(ContraptionActPayload.ASK, "", 0, "", Optional.empty());
            if (!this.shown.isEmpty() && !this.view.shows(this.shown, this.part)) {
                this.askHull();
            }
        }
        final PagePen pen = new PagePen(g, font, this.skin, this.hits, mx, my);
        final UiContext ctx = new UiContext(this.skin, font, mx, my, partialTick);
        pen.fill(x, y, width, height, pen.page());
        final int list = width >= 380 ? LIST_W : 84;
        this.listRight = x + list;
        this.list(pen, ctx, x, y, list, height);
        final int left = x + list + 1;
        final int wide = width - list - 1;
        this.head(pen, left, y, wide);
        final int top = y + HEAD_H + 1;
        final int tall = height - HEAD_H - 1;
        final Row row = this.row();
        if (this.detail == null || row == null || !this.detail.key().equals(this.shown)) {
            if (this.told && (row == null || !row.reached())) {
                pen.wrap(PagePen.say(row == null ? ContraptionTexts.NONE.text() : ContraptionTexts.GONE.with(
                        row.name())), left + 14, top + 16, wide - 28, pen.dim());
            }
            return;
        }
        switch (this.page) {
            case ABOARD -> this.aboard.draw(pen, ctx, this.detail, left, top, wide, tall);
            case CONTROLS -> this.controls.draw(pen, this.detail, left, top, wide, tall);
            case RULES -> this.rules.draw(pen, ctx, this.detail, left, top, wide, tall);
        }
        this.carried(pen);
    }

    /* The contraptions at the left, those in reach first, and what one needs to be there. */
    private void list(final PagePen pen, final UiContext ctx, final int x, final int y, final int w, final int h) {
        pen.fill(x, y, w, h, pen.soft());
        pen.fill(x + w, y, 1, h, pen.line());
        this.search.render(pen, x + 6, y + 6, w - 12);
        final List<Row> here = this.rows.stream().filter(one -> one.reached() && this.search.finds(one.name()))
                .toList();
        final List<Row> gone = this.rows.stream().filter(one -> !one.reached() && this.search.finds(one.name()))
                .toList();
        final int foot = y + h - NOTE_H;
        int at = y + 25 - this.scroll * ROW_H;
        if (at >= y + 20) {
            DbGrid.Tiny.draw(pen, PagePen.say(ContraptionTexts.IN_REACH), x + 8, at, pen.dim());
        }
        at += 9;
        for (final Row one : here) {
            this.row(pen, ctx, one, x, at, w, y + 20, foot);
            at += ROW_H;
        }
        if (!gone.isEmpty()) {
            at += 6;
            if (at >= y + 20 && at < foot - 8) {
                DbGrid.Tiny.draw(pen, PagePen.say(ContraptionTexts.OUT_OF_REACH), x + 8, at, pen.dim());
            }
            at += 9;
            for (final Row one : gone) {
                this.row(pen, ctx, one, x, at, w, y + 20, foot);
                at += ROW_H;
            }
        }
        this.scroll = Math.max(0, Math.min(this.scroll, this.scroll + (at - foot + ROW_H - 1) / ROW_H));
        pen.fill(x + 6, foot, w - 12, 1, pen.line());
        int line = foot + 7;
        for (final String part : pen.lines(PagePen.say(ContraptionTexts.NEEDS), Math.round((w - 14) * 1.25F))) {
            DbGrid.Tiny.draw(pen, part, x + 8, line, pen.dim());
            line += 8;
        }
    }

    private void row(final PagePen pen, final UiContext ctx, final Row one, final int x, final int y, final int w,
                     final int top, final int foot) {
        if (y < top || y + ROW_H > foot) {
            return;
        }
        final ContraptionLook.Colours c = ContraptionLook.PALETTE.get();
        final boolean on = one.key().equals(this.shown);
        if (on || pen.over(x + 3, y, w - 6, 25)) {
            pen.fill(x + 3, y, w - 6, 25, PagePen.mix(pen.soft(), pen.accent(), on ? 0.14 : 0.06));
        }
        if (on) {
            pen.fill(x + 3, y + 6, 2, 13, pen.accent());
        }
        if (one.reached()) {
            final String[] sign = ContraptionLook.sign(one.shape());
            pen.glyph(sign, x + 16 - sign[0].length() / 2, y + 12 - sign.length / 2, on ? pen.accent() : pen.dim());
        }
        if (this.renaming.equals(one.key())) {
            this.fields.draw(pen, ctx, "contraption.name", one.name(), x + 24, y + 1, w - 30, typed -> {
                this.renaming = "";
                this.shown = one.key();
                this.act(ContraptionActPayload.NAME, "", 0, typed);
            });
        } else {
            pen.small(pen.cut(one.name(), w - 34), x + 28, y + 5, one.reached() ? pen.ink() : pen.dim());
        }
        if (one.reached()) {
            pen.fill(x + 28, y + 16, 3, 3, one.mood() == Row.GOING ? c.going() : one.mood() == Row.WAITING
                    ? c.waiting() : c.still());
        }
        DbGrid.Tiny.draw(pen, pen.cut(GameText.resolve(one.state()), Math.round((w - 40) * 1.25F)), x + (one.reached()
                ? 34 : 28), y + 15, pen.dim());
        pen.spot("row." + one.key(), x + 3, y, w - 6, 25, () -> this.show(one.key()), () -> this.drop(this.rowItems(
                one), pen.pointerX(), pen.pointerY()));
    }

    private List<ContextMenu.Item> rowItems(final Row one) {
        final List<ContextMenu.Item> out = new ArrayList<>();
        out.add(new ContextMenu.Item(PagePen.say(ContraptionTexts.RENAME), true, () -> {
            this.renaming = one.key();
            this.fields.enter("contraption.name");
        }));
        if (!one.reached()) {
            out.add(new ContextMenu.Item(PagePen.say(ContraptionTexts.FORGET), true, () -> {
                this.shown = one.key();
                this.act(ContraptionActPayload.FORGET, "", 0, "");
                this.shown = "";
            }));
        }
        return out;
    }

    private void head(final PagePen pen, final int x, final int y, final int w) {
        final ContraptionLook.Colours c = ContraptionLook.PALETTE.get();
        final Row row = this.row();
        pen.fill(x, y + HEAD_H, w, 1, pen.line());
        if (row == null) {
            return;
        }
        final String stop = PagePen.say(ContraptionTexts.STOP_ALL);
        final int stopW = Math.max(54, pen.smallW(stop) + 14);
        int tabs = 0;
        for (final Page one : Page.values()) {
            tabs += pen.smallW(PagePen.say(one.title)) + 14;
        }
        int at = x + w - stopW - 16 - tabs;
        // The name is as large as there is room for before the pages' own names.
        pen.graphics().pose().pushPose();
        final String name = pen.font().plainSubstrByWidth(row.name(), Math.max(10, Math.round((at - x - 16) / 1.33F)));
        pen.graphics().pose().translate(x + 9F, y + 7F, 0F);
        pen.graphics().pose().scale(1.33F, 1.33F, 1F);
        pen.title(name, 0, 0, pen.ink());
        pen.graphics().pose().popPose();
        for (final Page one : Page.values()) {
            final String title = PagePen.say(one.title);
            final int wide = pen.smallW(title);
            pen.small(title, at, y + 9, one == this.page ? pen.accent() : pen.dim());
            if (one == this.page) {
                pen.fill(at - 3, y + 19, wide + 6, 1, pen.accent());
            }
            if (one == Page.CONTROLS) {
                this.controlsTab = new int[] {at - 5, y, wide + 10, HEAD_H};
            }
            pen.spot("page." + one.name().toLowerCase(Locale.ROOT), at - 5, y + 2, wide + 10, HEAD_H - 4,
                    () -> this.page = one);
            at += wide + 14;
        }
        final int sx = x + w - stopW - 8;
        if (row.reached()) {
            pen.fill(sx, y + 5, stopW, 14, pen.over(sx, y + 5, stopW, 14) ? PagePen.mix(c.stopGround(), c.stop(), 0.15)
                    : c.stopGround());
            pen.outline(sx, y + 5, stopW, 14, c.stopEdge());
            pen.smallMid(stop, sx + stopW / 2, y + 9, c.stop());
            pen.spot("stop.all", sx, y + 5, stopW, 14, () -> this.act(ContraptionActPayload.STOP_ALL, "", 0, ""));
        }
    }

    /* A thing dragged out of Aboard follows the pointer; what a glance over something says, as well. */
    private void carried(final PagePen pen) {
        final String dragged = this.aboard.dragged(this.mouseX, this.mouseY);
        final String words = dragged.isEmpty() ? this.hint : this.detail == null ? "" : this.detail.things().stream()
                .filter(one -> one.id().equals(dragged)).findFirst().map(ContraptionAboardPage::nameOf).orElse("");
        if (words.isEmpty()) {
            return;
        }
        pen.graphics().pose().pushPose();
        pen.graphics().pose().translate(0F, 0F, 300F);
        final int wide = pen.smallW(words) + 10;
        pen.fill(this.mouseX + 8, this.mouseY + 4, wide, 13, pen.page());
        pen.outline(this.mouseX + 8, this.mouseY + 4, wide, 13, dragged.isEmpty() ? pen.line() : pen.accent());
        pen.small(words, this.mouseX + 13, this.mouseY + 8, pen.ink());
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
        this.search.leave();
        if (this.fields.press(mx, my, button)) {
            return;
        }
        this.inView = false;
        if (!this.hits.press(mx, my, button) && this.page == Page.ABOARD && this.view.view().visible()
                && this.view.view().contains(mx, my)) {
            this.inView = true;
            this.view.view().mouseClicked(mx, my, button);
        }
    }

    @Override
    public void mouseDragged(final DesktopWindow window, final double mx, final double my, final int button) {
        if (this.inView) {
            this.view.view().mouseDragged(mx, my, button);
        }
        this.controls.drag(my);
    }

    @Override
    public void mouseReleased(final DesktopWindow window, final double mx, final double my, final int button) {
        if (this.inView) {
            this.view.view().mouseReleased(mx, my, button);
            this.inView = false;
        }
        final String dragged = this.aboard.dragged(mx, my);
        if (!dragged.isEmpty() && this.detail != null && mx >= this.controlsTab[0]
                && mx < this.controlsTab[0] + this.controlsTab[2] && my >= this.controlsTab[1]
                && my < this.controlsTab[1] + this.controlsTab[3]
                && this.detail.panel().stream().noneMatch(one -> PanelItem.of(one).id().equals(dragged))) {
            this.togglePanel(this.detail, dragged);
            this.page = Page.CONTROLS;
        }
        this.aboard.letGo();
        this.controls.release();
    }

    @Override
    public boolean mouseScrolled(final double delta) {
        if (this.menu.isOpen()) {
            return this.menu.mouseScrolled(this.mouseX, this.mouseY, delta);
        }
        if (this.mouseX < this.listRight) {
            this.scroll = Math.max(0, this.scroll - (int) Math.signum(delta));
            return true;
        }
        if (this.page == Page.ABOARD && this.view.view().visible() && this.view.view().contains(this.mouseX,
                this.mouseY)) {
            return this.view.view().mouseScrolled(this.mouseX, this.mouseY, delta);
        }
        switch (this.page) {
            case ABOARD -> this.aboard.scrolled(delta);
            case CONTROLS -> this.controls.scrolled(delta);
            case RULES -> this.rules.scrolled(delta);
        }
        return true;
    }

    @Override
    public boolean takesTyping() {
        return this.search.typing() || this.fields.typing();
    }

    @Override
    public boolean charTyped(final char c) {
        return this.fields.charTyped(c) || this.search.charTyped(c);
    }

    @Override
    public boolean wantsEscape() {
        return this.menu.isOpen() || this.search.typing() || this.fields.typing();
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        if (this.menu.isOpen()) {
            return this.menu.keyPressed(key, scanCode, modifiers);
        }
        if (this.fields.typing()) {
            this.fields.keyPressed(key, scanCode, modifiers);
            if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER || key == GLFW.GLFW_KEY_ESCAPE) {
                this.fields.leave();
                this.renaming = "";
            }
            return true;
        }
        return this.search.keyPressed(key, modifiers);
    }

    // for the tests

    /** Where something is on the desktop, by its name in the window. */
    public int[] at(final String id) {
        final int[] at = this.hits.centre(id);
        return at == null ? new int[] {0, 0} : at;
    }

    public List<Row> rows() {
        return this.rows;
    }

    /** All there is of the one shown, or null before it is told. */
    @Nullable
    public Detail shownDetail() {
        return this.detail;
    }

    /** Whether its blocks came and are drawn. */
    public boolean drawn() {
        return this.view.filled();
    }

    /** Opens a page by its name: {@code aboard}, {@code controls} or {@code rules}. */
    public void openPage(final String name) {
        for (final Page one : Page.values()) {
            if (one.name().equalsIgnoreCase(name)) {
                this.page = one;
            }
        }
    }
}
