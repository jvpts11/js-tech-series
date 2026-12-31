/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.benchmark.BenchBoard;
import dev.jstech.computers.benchmark.BenchJob;
import dev.jstech.computers.benchmark.BenchRun;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.benchmark.BenchActPayload;
import dev.jstech.computers.operation.payload.benchmark.BenchStatePayload;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.Nullable;

/**
 * Nerdbench 6, Gibbon Labs' benchmark: what the machine's processors and graphics are worth beside the same machine at
 * its own settings and beside the server's others, and a stress test that says which core gives first.
 */
public final class NerdbenchApp implements IDesktopApp, BenchWindows.IBenchView {

    private final IHostAddress host;
    private final TaskHits hits = new TaskHits();
    private final ContextMenu menu = new ContextMenu(110, 11);
    private final NerdResultsPage results = new NerdResultsPage(this);
    private final NerdRunPage running = new NerdRunPage(this);
    private final NerdStressPage stress = new NerdStressPage(this);
    private final NerdListsPage lists = new NerdListsPage(this);
    private final Every ask = new Every(ASK_MS);
    private OsSkin skin = OsSkin.fallback();
    @Nullable
    private BenchStatePayload state;
    private Page page = Page.RESULTS;
    /** The run shown, by its number on the machine, or 0 for the last. */
    private int shown;
    private int measure = 1;
    private int right;
    private int mouseX;
    private int mouseY;

    private static final long ASK_MS = 500L;
    private static final int SIDE_W = 96;
    private static final TextKey[] MEASURES = {BenchTexts.ONE_CORE, BenchTexts.EVERY_CORE, BenchTexts.GRAPHICS};

    /** Its pages. */
    private enum Page {
        RESULTS(BenchTexts.RESULTS),
        RUN(BenchTexts.RUN),
        STRESS(BenchTexts.STRESS),
        MINE(BenchTexts.MINE),
        LIST(BenchTexts.LIST);

        private final TextKey title;

        Page(final TextKey title) {
            this.title = title;
        }

        private String id() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    public NerdbenchApp(final IHostAddress host) {
        this.host = host;
    }

    @Override
    public byte program() {
        return BenchActPayload.NERDBENCH;
    }

    @Override
    public void take(final BenchStatePayload now) {
        final boolean was = this.state != null && this.state.job().at(BenchJob.RUN);
        final int last = this.state == null || this.state.runs().isEmpty() ? 0 : this.state.runs().getFirst().id();
        this.state = now;
        // A run that ended is shown, when it was being followed.
        if (was && !now.job().at(BenchJob.RUN) && this.page == Page.RUN && !now.runs().isEmpty()
                && now.runs().getFirst().id() != last) {
            this.shown = 0;
            this.page = Page.RESULTS;
        }
    }

    // what its pages ask of it

    BenchStatePayload state() {
        return this.state;
    }

    /** The run shown: the one picked, or the last. */
    @Nullable
    BenchRun shownRun() {
        if (this.state == null || this.state.runs().isEmpty()) {
            return null;
        }
        return this.state.runs().stream().filter(one -> one.id() == this.shown).findFirst().orElse(
                this.state.runs().getFirst());
    }

    static Text nameOf(final BenchRun run) {
        return run.number() > 0 ? BenchTexts.OVERCLOCK.with(run.number()) : BenchTexts.OWN_SETTINGS.text();
    }

    int right() {
        return this.right;
    }

    /** The server's places, by the score they are shown by. */
    List<BenchBoard.Place> places() {
        return this.state == null ? List.of() : this.state.board().stream().sorted(Comparator.comparingInt(
                this::measured).reversed()).toList();
    }

    int measured(final BenchBoard.Place place) {
        return this.measure == 0 ? place.one() : this.measure == 1 ? place.every() : place.graphics();
    }

    TextKey measure() {
        return MEASURES[this.measure];
    }

    int measureIndex() {
        return this.measure;
    }

    void measureBy(final int which) {
        this.measure = which;
    }

    void nextMeasure() {
        this.measure = (this.measure + 1) % MEASURES.length;
    }

    void run() {
        this.page = Page.RUN;
        this.send(BenchActPayload.RUN, 0);
    }

    void stress(final int minutes) {
        this.send(BenchActPayload.STRESS, minutes);
    }

    void stop() {
        this.send(BenchActPayload.STOP, 0);
    }

    void send(final int run) {
        this.send(BenchActPayload.SEND, run);
    }

    void forget(final int run) {
        this.send(BenchActPayload.FORGET, run);
    }

    void show(final int run) {
        this.shown = run;
        this.page = Page.RESULTS;
    }

    void drop(final List<ContextMenu.Item> items, final int x, final int y) {
        PageMenus.drop(this.menu, items, x, y);
    }

    private void send(final byte action, final int number) {
        BenchWindows.ask(this.host, this, action, number);
    }

    /** A button in the program's orange. */
    void accentButton(final PagePen pen, final String id, final String words, final int x, final int y, final int w,
                      final Runnable pressed) {
        final NerdLook.Colours c = NerdLook.PALETTE.get();
        pen.fill(x, y, w, 16, pen.over(x, y, w, 16) ? PagePen.mix(c.accent(), c.ink(), 0.12) : c.accent());
        pen.smallMid(pen.cut(words, w - 6), x + w / 2, y + 5, c.onAccent());
        pen.spot(id, x, y, w, 16, pressed);
    }

    /** One that only has an edge. */
    void plainButton(final PagePen pen, final String id, final String words, final int x, final int y, final int w,
                     final Runnable pressed) {
        final NerdLook.Colours c = NerdLook.PALETTE.get();
        pen.fill(x, y, w, 16, pen.over(x, y, w, 16) ? c.soft() : c.page());
        pen.outline(x, y, w, 16, c.line());
        pen.smallMid(pen.cut(words, w - 6), x + w / 2, y + 5, c.ink());
        pen.spot(id, x, y, w, 16, pressed);
    }

    /** Says the system fell in the middle of the last test; gives where what is under it goes. */
    int fell(final PagePen pen, final int x, final int y, final int w) {
        final NerdLook.Colours c = NerdLook.PALETTE.get();
        final List<String> lines = pen.lines(PagePen.say(BenchTexts.FELL), w - 16);
        final int tall = lines.size() * PagePen.LINE_H + 7;
        pen.fill(x, y, w, tall, c.badGround());
        pen.fill(x, y, 2, tall, c.bad());
        for (int i = 0; i < lines.size(); i++) {
            pen.small(lines.get(i), x + 8, y + 4 + i * PagePen.LINE_H, c.bad());
        }
        return y + tall;
    }

    // the window

    @Override
    public String title() {
        return GameText.resolve(BenchTexts.NERDBENCH);
    }

    @Override
    public int defaultWidth() {
        return 490;
    }

    @Override
    public int defaultHeight() {
        return 286;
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
    public void onClosed() {
        BenchWindows.closed(this.host, this);
    }

    @Override
    public void shares(final SharedFields fields) {
        fields.one("page", () -> this.page, told -> this.page = told, Page.values())
                .number("run", () -> this.shown, told -> this.shown = Math.max(0, told))
                .number("measure", () -> this.measure, told -> this.measure = Math.floorMod(told, MEASURES.length));
        this.lists.shares(fields);
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mx, final int my, final float partialTick) {
        this.mouseX = mx;
        this.mouseY = my;
        this.right = x + width;
        this.hits.clear();
        if (!OffscreenDesktop.drawingFace() && (this.state == null || this.ask.due())) {
            this.send(BenchActPayload.LOOK, 0);
        }
        final NerdLook.Colours c = NerdLook.PALETTE.get();
        final PagePen pen = new PagePen(g, font, this.skin, this.hits, mx, my);
        pen.fill(x, y, width, height, c.page());
        this.side(pen, c, x, y, height);
        final BenchStatePayload now = this.state;
        if (now == null) {
            return;
        }
        final int left = x + SIDE_W;
        final int wide = width - SIDE_W;
        switch (this.page) {
            case RESULTS -> this.results.draw(pen, now, left, y, wide, height);
            case RUN -> this.running.draw(pen, now, left, y, wide, height);
            case STRESS -> this.stress.draw(pen, now, left, y, wide, height);
            case MINE -> this.lists.runs(pen, now, left, y, wide, height);
            case LIST -> this.lists.places(pen, left, y, wide, height);
        }
    }

    /* Its name, its pages, and the machine it is on. */
    private void side(final PagePen pen, final NerdLook.Colours c, final int x, final int y, final int h) {
        pen.fill(x, y, SIDE_W, h, c.side());
        pen.title(PagePen.say(BenchTexts.NERD), x + 9, y + 10, c.sideInk());
        DbGrid.Tiny.draw(pen, PagePen.say(BenchTexts.MAKER), x + 9, y + 22, c.sideDim());
        int at = y + 40;
        for (final Page one : Page.values()) {
            final boolean on = one == this.page;
            if (on || pen.over(x, at, SIDE_W, 18)) {
                pen.fill(x, at, SIDE_W, 18, on ? c.picked() : PagePen.mix(c.side(), c.picked(), 0.5));
            }
            if (on) {
                pen.fill(x, at, 3, 18, c.accent());
            }
            pen.small(pen.cut(PagePen.say(one.title), SIDE_W - 16), x + 11, at + 6, on ? c.sideInk() : c.sideWord());
            pen.spot("page." + one.id(), x, at, SIDE_W, 18, () -> this.page = one);
            at += 20;
        }
        if (this.state != null && h >= 190) {
            final BenchStatePayload.Machine machine = this.state.machine();
            pen.small(pen.cut(machine.name(), SIDE_W - 14), x + 9, y + h - 36, c.sideInk());
            DbGrid.Tiny.draw(pen, part(pen, machine.setting().processor()), x + 9, y + h - 26, c.sideDim());
            DbGrid.Tiny.draw(pen, part(pen, machine.setting().card()), x + 9, y + h - 17, c.sideDim());
        }
    }

    /* A part's name in the side's room: without its maker where the whole of it does not fit. */
    private static String part(final PagePen pen, final Text name) {
        final String whole = GameText.resolve(name);
        final int model = whole.indexOf(' ') + 1;
        final String shown = DbGrid.Tiny.width(pen, whole) <= SIDE_W - 12 ? whole : whole.substring(model);
        return pen.cut(shown, (int) ((SIDE_W - 12) * 1.25));
    }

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
        this.hits.press(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(final double delta) {
        if (this.menu.isOpen()) {
            return this.menu.mouseScrolled(this.mouseX, this.mouseY, delta);
        }
        if (this.page == Page.MINE || this.page == Page.LIST) {
            this.lists.scrolled(this.page == Page.MINE, delta);
            return true;
        }
        return false;
    }

    @Override
    public boolean wantsEscape() {
        return this.menu.isOpen();
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        return this.menu.isOpen() && this.menu.keyPressed(key, scanCode, modifiers);
    }

    // for its tests

    /** Where the piece drawn under {@code id} is, in the window's coordinates. */
    public int[] at(final String id) {
        final int[] at = this.hits.centre(id);
        return at == null ? new int[] {0, 0} : at;
    }

    /** What the machine last said, or null before it did. */
    @Nullable
    public BenchStatePayload said() {
        return this.state;
    }

    public String openPage() {
        return this.page.id();
    }
}
