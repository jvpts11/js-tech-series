/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.benchmark.BenchJob;
import dev.jstech.computers.benchmark.BenchSetting;
import dev.jstech.computers.benchmark.MarcRun;
import dev.jstech.computers.benchmark.MarcScores;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.benchmark.BenchActPayload;
import dev.jstech.computers.operation.payload.benchmark.BenchStatePayload;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.Nullable;

/**
 * 3DMarc 2001, Futuremarc's benchmark of graphics cards: four games drawn as fast as the machine's card draws them, how
 * fast it fills and how much it draws, and a score to compare. Demo goes round the games without measuring anything.
 */
@TextHolder
public final class ThreeDMarcApp implements IDesktopApp, BenchWindows.IBenchView {

    private final IHostAddress host;
    private final TaskHits hits = new TaskHits();
    private final ContextMenu menu = new ContextMenu(130, 11);
    private final MarcScene scene = new MarcScene();
    private final Every ask = new Every(ASK_MS);
    private OsSkin skin = OsSkin.fallback();
    @Nullable
    private BenchStatePayload state;
    /** The run shown, by its number on the machine, or 0 for the last. */
    private int shown;
    private boolean demo;
    private boolean results;
    private boolean atItsFrames = true;
    private long began = Util.getMillis();
    private int showing = 1;

    private static final long ASK_MS = 400L;
    private static final long DEMO_MS = 8_000L;
    private static final int PAD = 12;
    private static final int VIEW_TOP = 36;
    private static final int BUTTON_W = 78;
    private static final int BUTTON_H = 17;
    private static final int GAMES = MarcScores.GAMES;
    private static final double TENTHS = 10.0;

    private static final TextKey TITLE = TextKey.of("jsc.threedmarc.title", "3DMarc 2001");
    private static final TextKey NAME = TextKey.of("jsc.threedmarc.name", "3DMarc");
    private static final TextKey YEAR = TextKey.of("jsc.threedmarc.year", "2001");
    private static final TextKey MAKER = TextKey.of("jsc.threedmarc.maker", "Futuremarc");
    private static final TextKey MINE = TextKey.of("jsc.threedmarc.game.mine", "Game 1, Mine cart");
    private static final TextKey AIRSHIP = TextKey.of("jsc.threedmarc.game.airship", "Game 2, Airship");
    private static final TextKey VILLAGE = TextKey.of("jsc.threedmarc.game.village", "Game 3, Village");
    private static final TextKey SEA = TextKey.of("jsc.threedmarc.game.sea", "Game 4, Sea");
    private static final TextKey FILL_RATE = TextKey.of("jsc.threedmarc.fill_rate", "Fill rate");
    private static final TextKey TRIANGLES = TextKey.of("jsc.threedmarc.triangles", "Triangles");
    private static final TextKey[] TESTS = {MINE, AIRSHIP, VILLAGE, SEA, FILL_RATE, TRIANGLES};
    private static final TextKey HIGH_DETAIL = TextKey.of("jsc.threedmarc.high_detail", "%s, high detail");
    private static final TextKey FRAMES = TextKey.of("jsc.threedmarc.frames", "%s frames a second");
    private static final TextKey MILLIONS = TextKey.of("jsc.threedmarc.millions", "%s M");
    private static final TextKey SCORE = TextKey.of("jsc.threedmarc.score", "Your 3DMarc score");
    private static final TextKey NO_SCORE = TextKey.of("jsc.threedmarc.no_score", "Press Benchmark");
    private static final TextKey MEASURING = TextKey.of("jsc.threedmarc.measuring", "Measuring");
    private static final TextKey CARD = TextKey.of("jsc.threedmarc.card", "Card");
    private static final TextKey PROCESSOR = TextKey.of("jsc.threedmarc.processor", "Processor");
    private static final TextKey BEST = TextKey.of("jsc.threedmarc.best", "Best here");
    private static final TextKey AT = TextKey.of("jsc.threedmarc.at", "%s, %s MHz");
    private static final TextKey CARDS = TextKey.of("jsc.threedmarc.cards", "%s of %s");
    private static final TextKey BEST_IS = TextKey.of("jsc.threedmarc.best_is", "%s, %s, with %s");
    private static final TextKey BEST_COLD = TextKey.of("jsc.threedmarc.best_cold",
            "%s, %s, with %s and a nitrogen pot");
    private static final TextKey NOBODY = TextKey.of("jsc.threedmarc.nobody", "nobody sent a score yet");
    private static final TextKey NO_CARD = TextKey.of("jsc.threedmarc.no_card",
            "No graphics here: 3DMarc has nothing to draw with.");
    private static final TextKey FELL = TextKey.of("jsc.threedmarc.fell", "The system fell in the middle of it.");
    private static final TextKey BENCHMARK = TextKey.of("jsc.threedmarc.benchmark", "Benchmark");
    private static final TextKey STOP = TextKey.of("jsc.threedmarc.stop", "Stop");
    private static final TextKey DEMO = TextKey.of("jsc.threedmarc.demo", "Demo");
    private static final TextKey OPTIONS = TextKey.of("jsc.threedmarc.options", "Options");
    private static final TextKey MY_RESULTS = TextKey.of("jsc.threedmarc.my_results", "My results");
    private static final TextKey CARD_FRAMES = TextKey.of("jsc.threedmarc.option.card_frames",
            "Only the frames the card draws");
    private static final TextKey SMOOTH = TextKey.of("jsc.threedmarc.option.smooth", "Every frame of the screen");
    private static final TextKey SEND = TextKey.of("jsc.threedmarc.send", "Send");
    private static final TextKey FORGET = TextKey.of("jsc.threedmarc.forget", "Forget");
    private static final TextKey NO_RESULTS = TextKey.of("jsc.threedmarc.no_results",
            "This computer was never measured.");

    public ThreeDMarcApp(final IHostAddress host) {
        this.host = host;
    }

    @Override
    public byte program() {
        return BenchActPayload.THREEDMARC;
    }

    @Override
    public void take(final BenchStatePayload now) {
        final boolean was = this.measuring();
        this.state = now;
        if (this.measuring() && !was) {
            this.began = Util.getMillis();
        } else if (was && !this.measuring()) {
            this.shown = 0;
        }
    }

    private boolean measuring() {
        return this.state != null && this.state.job().at(BenchJob.MARC);
    }

    @Nullable
    private MarcRun run() {
        if (this.state == null || this.state.marcs().isEmpty()) {
            return null;
        }
        return this.state.marcs().stream().filter(one -> one.id() == this.shown).findFirst().orElse(
                this.state.marcs().getFirst());
    }

    private void send(final byte action, final int number) {
        BenchWindows.ask(this.host, this, action, number);
    }

    // the window

    @Override
    public String title() {
        return GameText.resolve(TITLE);
    }

    @Override
    public int defaultWidth() {
        return 460;
    }

    @Override
    public int defaultHeight() {
        return 272;
    }

    @Override
    public int minWidth() {
        return 400;
    }

    @Override
    public int minHeight() {
        return 250;
    }

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
    }

    @Override
    public void shares(final SharedFields fields) {
        fields.number("score", () -> this.shown, told -> this.shown = told)
                .number("game", () -> this.showing, told -> this.showing = told)
                .on("demo", () -> this.demo, told -> this.demo = told)
                .on("results", () -> this.results, told -> this.results = told);
    }

    @Override
    public void onClosed() {
        this.scene.dispose();
        BenchWindows.closed(this.host, this);
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mx, final int my, final float partialTick) {
        this.hits.clear();
        if (!OffscreenDesktop.drawingFace() && (this.state == null || this.ask.due())) {
            this.send(BenchActPayload.LOOK, 0);
        }
        final MarcLook.Colours c = MarcLook.PALETTE.get();
        final PagePen pen = new PagePen(g, font, this.skin, this.hits, mx, my);
        pen.fill(x, y, width, height, c.ground());
        g.fillGradient(x, y, x + width, y + 30, c.head(), c.ground());
        final int name = this.bold(pen, PagePen.say(NAME), x + PAD, y + 8, c.ink());
        pen.figure(PagePen.say(YEAR), x + PAD + name + 6, y + 8, 2.0F, c.figure());
        pen.smallTo(PagePen.say(MAKER), x + width - PAD, y + 13, c.word());
        final int foot = y + height - BUTTON_H - 9;
        final int facts = foot - 52;
        final int tall = facts - 8 - y - VIEW_TOP;
        final int wide = (width - 3 * PAD) * 3 / 5;
        this.picture(pen, c, new UiContext(this.skin, font, mx, my, partialTick), x + PAD, y + VIEW_TOP, wide, tall);
        this.scores(pen, c, x + wide + 2 * PAD, y + VIEW_TOP, width - wide - 3 * PAD, tall);
        this.facts(pen, c, x + PAD, facts, width - 2 * PAD);
        this.buttons(pen, c, x + PAD, foot);
    }

    /* Bold at twice the font's size, as its name is written. */
    private int bold(final PagePen pen, final String words, final int x, final int y, final int colour) {
        final int wide = pen.figure(words, x, y, 2.0F, colour);
        pen.figure(words, x + 1, y, 2.0F, colour);
        return wide + 1;
    }

    private void picture(final PagePen pen, final MarcLook.Colours c, final UiContext ctx, final int x, final int y,
                         final int w, final int h) {
        final long now = Util.getMillis() - this.began;
        final MarcScores scores = this.run() == null ? null : this.run().scores();
        final BenchJob job = this.state == null ? BenchJob.NONE : this.state.job();
        final boolean drawing = this.measuring();
        final int game = drawing ? Math.min(GAMES - 1, job.step()) : this.demo ? (int) (now / DEMO_MS % GAMES)
                : this.showing;
        final double frames = drawing && job.step() < job.made().size() && job.step() < GAMES
                ? job.made().get(job.step()) / TENTHS : scores == null ? 0.0 : scores.games().get(game) / TENTHS;
        if (this.state != null && !this.state.machine().draws()) {
            pen.fill(x, y, w, h, c.panel());
            pen.wrap(PagePen.say(NO_CARD), x + 10, y + 20, w - 20, c.name());
        } else if (this.results) {
            this.table(pen, c, x, y, w, h);
        } else {
            this.scene.show(game);
            this.scene.draw(pen.graphics(), ctx, x, y, w, h, now, this.atItsFrames ? frames : 0.0);
            pen.fill(x, y, w, 11, c.shade());
            pen.small(pen.cut(PagePen.say(drawing && job.step() >= GAMES ? TESTS[job.step()].text() : HIGH_DETAIL.with(
                    TESTS[game])), w - 110), x + 5, y + 3, c.ink());
            if (frames > 0.0 && !(drawing && job.step() >= GAMES)) {
                pen.smallTo(PagePen.say(FRAMES.with(String.format(Locale.ROOT, "%.1f", frames))), x + w - 4, y + 3,
                        c.frames());
            }
            if (drawing) {
                pen.fill(x, y + h - 2, w * job.percent() / 100, 2, c.figure());
            }
        }
        pen.outline(x, y, w, h, c.edge());
    }

    /* The runs this computer keeps, in the picture's place. */
    private void table(final PagePen pen, final MarcLook.Colours c, final int x, final int y, final int w,
                       final int h) {
        pen.fill(x, y, w, h, c.panel());
        final List<MarcRun> runs = this.state == null ? List.of() : this.state.marcs();
        if (runs.isEmpty()) {
            pen.wrap(PagePen.say(NO_RESULTS), x + 8, y + 10, w - 16, c.name());
        }
        for (int i = 0; i < runs.size() && 6 + (i + 1) * 13 < h; i++) {
            final MarcRun one = runs.get(i);
            final int at = y + 5 + i * 13;
            pen.fill(x + 4, at, w - 8, 12, one == this.run() ? c.top() : i % 2 == 0 ? c.row() : c.panel());
            pen.small(pen.cut(BenchTexts.when(one.at(), this.state.machine().now()), 92), x + 8, at + 2, c.name());
            pen.smallTo(BenchTexts.number(one.scores().score()), x + 148, at + 2, c.figure());
            pen.spot("result." + one.id(), x + 4, at, 150, 12, () -> {
                this.shown = one.id();
                this.results = false;
            });
            this.word(pen, c, "send." + one.id(), SEND, x + w - 66, at, () -> this.send(BenchActPayload.SEND, one.id()));
            this.word(pen, c, "forget." + one.id(), FORGET, x + w - 10, at, () -> this.send(BenchActPayload.FORGET,
                    one.id()));
        }
    }

    private void word(final PagePen pen, final MarcLook.Colours c, final String id, final TextKey key, final int right,
                      final int y, final Runnable pressed) {
        final String said = PagePen.say(key);
        final int wide = pen.smallW(said);
        pen.small(said, right - wide, y + 2, pen.over(right - wide - 2, y, wide + 4, 12) ? c.ink() : c.word());
        pen.spot(id, right - wide - 2, y, wide + 4, 12, pressed);
    }

    private void scores(final PagePen pen, final MarcLook.Colours c, final int x, final int y, final int w,
                        final int h) {
        final MarcRun run = this.run();
        final boolean drawing = this.measuring();
        pen.fill(x, y, w, 54, c.panel());
        pen.outline(x, y, w, 54, c.edge());
        pen.smallMid(PagePen.say(SCORE), x + w / 2, y + 7, c.word());
        if (drawing || run == null) {
            pen.smallMid(PagePen.say(drawing ? MEASURING : this.state != null && this.state.fell() ? FELL : NO_SCORE),
                    x + w / 2, y + 28, c.name());
        } else {
            final String score = BenchTexts.number(run.scores().score());
            final float times = pen.font().width(score) * 3.33F > w - 12 ? 2.0F : 3.33F;
            pen.figure(score, x + (w - Math.round(pen.font().width(score) * times)) / 2, y + 19, times, c.ink());
        }
        final List<Integer> values = drawing ? this.state.job().made() : run == null ? List.of() : values(run.scores());
        final double pitch = Math.min(14.6, (h - 60) / (double) TESTS.length);
        for (int i = 0; i < TESTS.length; i++) {
            final int at = y + 60 + (int) Math.round(i * pitch);
            pen.fill(x, at, w, (int) pitch - 1, i % 2 == 0 ? c.row() : c.panel());
            final int middle = at + ((int) pitch - 8) / 2;
            pen.small(pen.cut(PagePen.say(TESTS[i]), w - 50), x + 6, middle, c.name());
            if (i < values.size() && !(drawing && i == this.state.job().step())) {
                pen.smallTo(PagePen.say(value(i, values.get(i))), x + w - 6, middle, c.figure());
            }
            if (i < GAMES && !drawing) {
                final int game = i;
                pen.spot("game." + i, x, at, w, (int) pitch, () -> {
                    this.showing = game;
                    this.demo = false;
                    this.results = false;
                });
            }
        }
    }

    private static List<Integer> values(final MarcScores scores) {
        final List<Integer> out = new ArrayList<>(scores.games());
        out.add(scores.fill());
        out.add(scores.triangles());
        return out;
    }

    private static Text value(final int test, final int value) {
        return test < GAMES ? Text.literal(String.format(Locale.ROOT, "%.1f", value / TENTHS)) : test == GAMES
                ? Text.literal(BenchTexts.number(value)) : MILLIONS.with(String.format(Locale.ROOT, "%,.1f", value
                / TENTHS));
    }

    private void facts(final PagePen pen, final MarcLook.Colours c, final int x, final int y, final int w) {
        pen.fill(x, y, w, 44, c.panel());
        pen.outline(x, y, w, 44, c.edge());
        if (this.state == null) {
            return;
        }
        final BenchSetting set = this.state.machine().setting();
        this.fact(pen, c, CARD, set.cards() > 1 ? CARDS.with(set.cards(), set.card()) : set.card(), x, y + 7, w);
        this.fact(pen, c, PROCESSOR, AT.with(set.processor(), BenchTexts.number(set.mhz())), x, y + 19, w);
        final Text best = this.state.board().isEmpty() ? NOBODY.text() : of(this.state.board().getFirst().player(),
                this.state.board().getFirst().every(), this.state.board().getFirst().setting());
        this.fact(pen, c, BEST, best, x, y + 31, w);
    }

    private static Text of(final String player, final int score, final BenchSetting set) {
        return ("nitrogen".equals(set.cooling()) ? BEST_COLD : BEST_IS).with(player, BenchTexts.number(score),
                set.card());
    }

    private void fact(final PagePen pen, final MarcLook.Colours c, final TextKey name, final Text value, final int x,
                      final int y, final int w) {
        pen.small(PagePen.say(name), x + 8, y, c.word());
        pen.small(pen.cut(PagePen.say(value), w - 68), x + 60, y, c.ink());
    }

    private void buttons(final PagePen pen, final MarcLook.Colours c, final int x, final int y) {
        final boolean drawing = this.measuring();
        this.button(pen, c, "benchmark", drawing ? STOP : BENCHMARK, true, x, y, () -> {
            this.demo = false;
            this.results = false;
            this.began = Util.getMillis();
            this.send(drawing ? BenchActPayload.STOP : BenchActPayload.RUN, 0);
        });
        this.button(pen, c, "demo", DEMO, false, x + BUTTON_W + 6, y, () -> {
            this.demo = !this.demo;
            this.results = false;
            this.began = Util.getMillis();
        });
        this.button(pen, c, "options", OPTIONS, false, x + 2 * (BUTTON_W + 6), y, () -> PageMenus.drop(this.menu,
                List.of(ContextMenu.Item.ticked(PagePen.say(CARD_FRAMES), "", this.atItsFrames, true, () ->
                                this.atItsFrames = true),
                        ContextMenu.Item.ticked(PagePen.say(SMOOTH), "", !this.atItsFrames, true, () ->
                                this.atItsFrames = false)), pen.pointerX(), pen.pointerY()));
        this.button(pen, c, "results", MY_RESULTS, false, x + 3 * (BUTTON_W + 6), y, () -> this.results = !this.results);
    }

    private void button(final PagePen pen, final MarcLook.Colours c, final String id, final TextKey words,
                        final boolean main, final int x, final int y, final Runnable pressed) {
        final boolean over = pen.over(x, y, BUTTON_W, BUTTON_H);
        pen.graphics().fillGradient(x, y, x + BUTTON_W, y + BUTTON_H, main ? c.figure() : over ? c.topEdge() : c.top(),
                main ? c.goFoot() : c.foot());
        pen.outline(x, y, BUTTON_W, BUTTON_H, main ? c.goEdge() : c.topEdge());
        pen.smallMid(pen.cut(PagePen.say(words), BUTTON_W - 4), x + BUTTON_W / 2, y + 5, main ? c.goInk() : c.ink());
        pen.spot(id, x, y, BUTTON_W, BUTTON_H, pressed);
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
}
