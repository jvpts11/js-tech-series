/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.client.os.web.BrowserEngine;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.internet.HttpUrl;
import dev.jstech.computers.knot.KnotPath;
import dev.jstech.computers.knot.KnotService;
import dev.jstech.computers.messenger.MessengerBook;
import dev.jstech.computers.operation.payload.knot.KnotHubPayload;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.writing.TextFace;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Panel;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.stream.Collectors;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * KnotHub as a browser shows it (computers/docs/design/programs.md): a server's answer marked as a KnotHub's has the
 * browser draw the hub's own pages, the page at each address as the hub keeps it. Its buttons and fields ask the hub
 * that answered, by the same way; every address is a real one, so back, forward and reload work as on any site.
 */
public final class KnotHubPage {

    private final IHostAddress machine;
    private final BrowserEngine engine;
    private final Panel root = new Panel();
    private final TaskHits hits = new TaskHits();
    private final Map<String, TextField> fields = new HashMap<>();
    private final Map<String, Boolean> ticks = new HashMap<>();
    private final WritingArea words = new WritingArea();
    private final KnotHubPeople people = new KnotHubPeople(this);
    private final KnotHubCode code = new KnotHubCode(this);
    private final KnotHubMatters matters = new KnotHubMatters(this);
    private final KnotHubReleases releases = new KnotHubReleases(this);
    private String urlHost = "";
    private boolean secure;
    private int port;
    private String target = "";
    private KnotHubPayload.View view;
    /** What is open over the page: a menu, a box, a form; empty for nothing. */
    private String open = "";
    private int scroll;
    private int tall;
    private int room;
    private long nextAsk;
    private int bodyTop;

    /** The pages of the browsers open now, each told what its hub answers. */
    private static final Set<KnotHubPage> OPEN = Collections.newSetFromMap(new WeakHashMap<>());
    private static final long REFRESH_MS = 5_000L;
    private static final int SCROLL_STEP = 22;
    private static final int NOTE_H = 14;
    private static final int FIELD_H = 14;
    private static final String SEARCH = "search";
    private static final String NEW = "?new=1";

    public KnotHubPage(final IHostAddress machine, final BrowserEngine engine) {
        this.machine = machine;
        this.engine = engine;
        this.root.add(this.words);
        OPEN.add(this);
    }

    /** Whether an answer with {@code headers} is a KnotHub's, which a browser draws as the hub's own pages. */
    public static boolean handles(final List<String> headers) {
        return headers.stream().anyMatch(header -> header.indexOf(':') > 0
                && header.substring(0, header.indexOf(':')).trim().equalsIgnoreCase(KnotService.HEADER));
    }

    /** What a hub answers, for the pages showing it. */
    public static void accept(final KnotHubPayload.View payload) {
        for (final KnotHubPage page : List.copyOf(OPEN)) {
            if (page.machine.equals(payload.host()) && page.urlHost.equalsIgnoreCase(payload.urlHost())) {
                page.take(payload);
            }
        }
    }

    private void take(final KnotHubPayload.View answer) {
        final String was = this.target;
        // An answer to a page left since is of no use; one that leads somewhere takes the browser there.
        if (!answer.go().isEmpty()) {
            this.view = answer;
            this.open = "";
            this.go(answer.go());
            return;
        }
        if (answer.target().equals(was)) {
            final Text note = answer.note().isEmpty() && this.view != null ? this.view.note() : answer.note();
            this.view = new KnotHubPayload.View(answer.host(), answer.urlHost(), answer.target(), answer.hub(),
                    answer.me(), note, "", answer.found(), answer.page());
        }
    }

    // what the browser asks of it

    /** The page shows the address {@code url}: what it shows is asked for when it is another. */
    public void show(final String url) {
        final HttpUrl parsed = HttpUrl.parse(url).orElse(null);
        if (parsed == null || parsed.host().equalsIgnoreCase(this.urlHost) && parsed.target().equals(this.target)) {
            return;
        }
        final Text said = this.view != null && this.view.go().equals(parsed.target()) ? this.view.note() : Text.EMPTY;
        final KnotHubPayload.View before = parsed.host().equalsIgnoreCase(this.urlHost) ? this.view : null;
        this.urlHost = parsed.host();
        this.secure = parsed.secure();
        this.port = parsed.port();
        this.target = parsed.target();
        // Its bar stays while the next page is on its way, and so does what was just said.
        this.view = before == null ? null : new KnotHubPayload.View(before.host(), before.urlHost(), "", before.hub(),
                before.me(), said, "", true, KnotHubPayload.Page.EMPTY);
        this.fields.values().forEach(this.root::remove);
        this.fields.clear();
        this.ticks.clear();
        this.words.setPage("", null);
        // The + of the bar leads to one's own page with the form of a new repository on it.
        this.open = this.target.endsWith(NEW) ? "new" : "";
        this.scroll = 0;
        // Owed from now, so the screen asks as it draws where it was the monitor's face that came upon the address.
        this.nextAsk = 0L;
        this.ask(KnotHubPayload.Action.VIEW);
    }

    /** The page goes, as its browser leaves it. */
    public void close() {
        OPEN.remove(this);
    }

    /** The browser window's title for the page. */
    public String title() {
        final KnotPath path = this.path();
        return switch (path.page()) {
            case HOME, MISSING -> GameText.resolve(KnotHubTexts.SITE);
            case WAITING -> GameText.resolve(KnotHubTexts.WAITING);
            case PERSON -> path.owner();
            default -> path.owner() + "/" + path.repo();
        };
    }

    public boolean takesTyping() {
        return IDesktopApp.typingIn(this.root);
    }

    // for the tests

    /** What the hub answered last, or null before it answers. */
    @Nullable
    public KnotHubPayload.View view() {
        return this.view;
    }

    /** Presses what is called {@code id} on the page, as a click does; whether it was there. */
    public boolean press(final String id) {
        final int[] at = this.hits.centre(id);
        return at != null && this.hits.press(at[0], at[1], 0);
    }

    /** Puts {@code typed} in the field called {@code id}, as typing it does. */
    public void type(final String id, final String typed) {
        final TextField field = this.fields.get(id);
        if (field != null) {
            field.set(typed);
        }
    }

    /** Puts {@code typed} in the page's box for long words, as typing it does. */
    public void write(final String typed) {
        this.words.setPage(typed, null);
    }

    // what its pages ask of it

    KnotPath path() {
        return KnotPath.of(this.target);
    }

    KnotHubPayload.Page page() {
        return this.view == null ? KnotHubPayload.Page.EMPTY : this.view.page();
    }

    String me() {
        return this.view == null ? "" : this.view.me();
    }

    void ask(final KnotHubPayload.Action action, final String... with) {
        // A monitor's face never asks, and is not to count as having asked: the screen still owes it.
        if (OffscreenDesktop.drawingFace()) {
            return;
        }
        this.nextAsk = Util.getMillis() + REFRESH_MS;
        PacketDistributor.sendToServer(new KnotHubPayload.Ask(this.machine, this.urlHost, this.port, this.target,
                action, List.of(with)));
    }

    /** Goes to the page at {@code path} of the hub. */
    void go(final String path) {
        final int usual = this.secure ? HttpUrl.HTTPS_PORT : HttpUrl.HTTP_PORT;
        this.engine.go((this.secure ? "https://" : "http://") + this.urlHost
                + (this.port == usual ? "" : ":" + this.port) + path);
    }

    /** A path of a repository's, its parts written as an address writes them. */
    static String to(final String... parts) {
        return "/" + Arrays.stream(parts).flatMap(part -> Arrays.stream(part.split("/")))
                .filter(part -> !part.isEmpty())
                .map(part -> URLEncoder.encode(part, StandardCharsets.UTF_8).replace("+", "%20"))
                .collect(Collectors.joining("/"));
    }

    /** Whether {@code what} is open over the page. */
    boolean opened(final String what) {
        return this.open.equals(what);
    }

    /** Opens {@code what} over the page, or closes it when it is open. */
    void toggle(final String what) {
        this.open = this.open.equals(what) ? "" : what;
    }

    boolean ticked(final String id, final boolean first) {
        return this.ticks.getOrDefault(id, first);
    }

    void tick(final String id, final boolean on) {
        this.ticks.put(id, on);
    }

    /** What is in the field {@code id}, or nothing before it was drawn. */
    String typed(final String id) {
        final TextField field = this.fields.get(id);
        return field == null ? "" : field.edit().strip();
    }

    String written() {
        return this.words.text().strip();
    }

    void forget() {
        this.fields.values().forEach(field -> field.set(""));
        this.words.setPage("", null);
    }

    /** A field to type a line in, holding {@code first} until something is typed. */
    TextField field(final PagePen pen, final UiContext ctx, final String id, @Nullable final TextKey hint,
                    final String first, final int x, final int y, final int w, final int most) {
        final TextField field = this.fields.computeIfAbsent(id, made -> {
            final TextField one = new TextField(most).set(first);
            this.root.add(one);
            return hint == null ? one : one.setPlaceholder(GameText.resolve(hint));
        });
        field.setVisible(true);
        field.setBounds(x, y, w, FIELD_H);
        field.render(pen.graphics(), ctx);
        return field;
    }

    /** The box to write more than a line in; a page has one. */
    void words(final PagePen pen, final UiContext ctx, final TextKey hint, final int x, final int y, final int w,
               final int h) {
        final KnotHubLook.Colours c = KnotHubLook.c();
        this.words.setVisible(true);
        this.words.setLetters(TextFace.SANS, Texts.SMALL, PagePen.LINE_H);
        this.words.setLook(new WritingArea.Look(c.page(), c.ink(), c.dim(), 0, PagePen.mix(c.page(), c.link(), 0.35), 0,
                0, c.page(), 4, 3, WritingArea.Bars.THIN, false, line -> 0));
        this.words.setBounds(x + 1, y + 1, w - 2, h - 2);
        this.words.render(pen.graphics(), ctx);
        final boolean typing = this.root.focusedChild() == this.words;
        if (this.words.text().isEmpty() && !typing) {
            pen.small(GameText.resolve(hint), x + 5, y + 5, c.dim());
        }
        pen.outline(x, y, w, h, typing ? c.link() : c.line());
    }

    /** Somebody's own face, {@code side} pixels a side, which leads to their page. */
    void face(final PagePen pen, final String who, final int x, final int y, final int side) {
        MessengerPictures.face(pen.graphics(), (room, what) -> { }, MessengerBook.SKIN + who, x, y, side);
        pen.spot("face." + who + "." + x + "." + y, x, y, side, side, () -> this.go(to(who)));
    }

    // drawing

    /** Draws the page into the browser's, asking its hub again every few seconds. */
    public void draw(final GuiGraphics g, final Font font, final int x, final int y, final int w, final int h,
                     final int mouseX, final int mouseY) {
        if (Util.getMillis() >= this.nextAsk && !this.takesTyping()) {
            this.ask(KnotHubPayload.Action.VIEW);
        }
        this.hits.clear();
        this.root.children().forEach(one -> one.setVisible(false));
        final KnotHubLook.Colours c = KnotHubLook.c();
        final PagePen pen = new PagePen(g, font, OsSkin.FRAMES_11, this.hits, mouseX, mouseY);
        final UiContext ctx = new UiContext(OsSkin.FRAMES_11, font, mouseX, mouseY, 0F);
        pen.fill(x, y, w, h, c.page());
        this.bodyTop = y + KnotHubLook.BAR_H;
        this.room = h - KnotHubLook.BAR_H;
        Draw.pushScissor(g, x, this.bodyTop, x + w, y + h);
        this.hits.cutTo(x, this.bodyTop, w, this.room);
        this.tall = this.view == null ? 0 : this.body(pen, ctx, x, this.bodyTop - this.scroll, w);
        this.hits.uncut();
        Draw.popScissor(g);
        this.scroll = Math.max(0, Math.min(this.scroll, this.tall - this.room));
        pen.scrolled(x + w - 4, this.bodyTop + 1, this.room - 2, this.scroll, this.tall, this.room,
                to -> this.scroll = to);
        this.note(pen, x, y + h, w);
        this.bar(pen, ctx, x, y, w);
    }

    private int body(final PagePen pen, final UiContext ctx, final int x, final int y, final int w) {
        if (!this.view.found()) {
            pen.headline(GameText.resolve(KnotHubTexts.GONE), x + 24, y + 30, KnotHubLook.c().ink());
            return pen.wrap(GameText.resolve(KnotHubTexts.GONE_LINE), x + 24, y + 50, w - 48,
                    KnotHubLook.c().dim()) - y;
        }
        // Until the page's own words come the bar is there, and that they are on their way.
        if (this.view.target().isEmpty()) {
            pen.small(GameText.resolve(KnotHubTexts.FETCHING), x + 24, y + 24, KnotHubLook.c().dim());
            return 40;
        }
        final KnotPath path = this.path();
        return 8 + switch (path.page()) {
            case HOME, WAITING, PERSON -> this.people.draw(pen, ctx, path, x, y, w);
            case CODE, FILE, COMMITS, COMMIT -> this.code.draw(pen, ctx, path, x, y, w);
            case ISSUES, ISSUE, MERGES, MERGE -> this.matters.draw(pen, ctx, path, x, y, w);
            case RELEASES, SETTINGS -> this.releases.draw(pen, ctx, path, x, y, w);
            case MISSING -> 0;
        } - y;
    }

    /** The bar over every page: the hub, what to look for, its network, a new repository, what waits, and oneself. */
    private void bar(final PagePen pen, final UiContext ctx, final int x, final int y, final int w) {
        final KnotHubLook.Colours c = KnotHubLook.c();
        pen.fill(x, y, w, KnotHubLook.BAR_H, c.bar());
        ProgramIcons.draw(pen.graphics(), x + 8, y + 2, 16, 16, Programs.KNOT_HUB, "frames_11");
        pen.strong(GameText.resolve(KnotHubTexts.SITE), x + 29, y + 7, c.page());
        pen.spot("home", x + 4, y, 74, KnotHubLook.BAR_H, () -> this.go("/"));
        final int wide = Math.max(60, Math.min(150, w - 240));
        this.search(pen, ctx, x + 82, y + 4, wide);
        if (this.view != null) {
            final String hub = this.view.hub();
            pen.smallTo(pen.cut(hub, Math.max(20, w - wide - 150)), x + w - 56, y + 7, c.barDim());
            this.sign(pen, "new", KnotHubLook.PLUS, x + w - 48, y, () -> {
                if (this.path().page() != KnotPath.Page.PERSON || !this.path().owner().equalsIgnoreCase(this.me())) {
                    this.go(to(this.me()) + NEW);
                } else {
                    this.toggle("new");
                }
            });
            this.sign(pen, "waiting", KnotHubLook.BELL, x + w - 35, y, () -> this.go(KnotPath.WAITING));
            this.face(pen, this.me(), x + w - 18, y + 5, 11);
        }
    }

    private void sign(final PagePen pen, final String id, final String[] rows, final int x, final int y,
                      final Runnable pressed) {
        if (pen.over(x, y, 13, KnotHubLook.BAR_H)) {
            pen.fill(x, y + 3, 13, 14, KnotHubLook.c().barField());
        }
        pen.glyph(rows, x + 4, y + 8, KnotHubLook.c().page());
        pen.spot(id, x, y, 13, KnotHubLook.BAR_H, pressed);
    }

    private void search(final PagePen pen, final UiContext ctx, final int x, final int y, final int w) {
        final KnotHubLook.Colours c = KnotHubLook.c();
        final TextField field = this.fields.computeIfAbsent(SEARCH, made -> {
            final TextField one = new TextField(60).set(this.path().words())
                    .setOnEnter(typed -> this.go("/?q=" + URLEncoder.encode(typed.strip(), StandardCharsets.UTF_8)));
            this.root.add(one);
            return one;
        });
        // The dark bar's own field: the toolkit's keeps the keys and the caret, and this draws it.
        field.setVisible(true);
        field.setBounds(x, y, w, 12);
        pen.fill(x, y, w, 12, c.barField());
        final String typed = field.edit();
        final boolean typing = this.root.focusedChild() == field;
        final boolean empty = typed.isEmpty() && !typing;
        pen.small(pen.cut(empty ? GameText.resolve(KnotHubTexts.SEARCH) : typed, w - 10), x + 6, y + 3,
                empty ? c.barDim() : c.page());
        if (typing && Util.getMillis() / 500 % 2 == 0) {
            final String before = typed.substring(0, Math.min(field.caret(), typed.length()));
            pen.fill(x + 6 + pen.smallW(pen.cut(before, w - 10)), y + 2, 1, 8, c.page());
        }
    }

    /** What came of what was asked, over the foot of the page. */
    private void note(final PagePen pen, final int x, final int foot, final int w) {
        final String said = this.view == null ? "" : GameText.resolve(this.view.note());
        if (!said.isEmpty()) {
            final KnotHubLook.Colours c = KnotHubLook.c();
            pen.fill(x, foot - NOTE_H, w, NOTE_H, c.greenGround());
            pen.fill(x, foot - NOTE_H - 1, w, 1, c.line());
            pen.small(pen.cut(said, w - 16), x + 8, foot - NOTE_H + 4, c.ink());
        }
    }

    // hands

    public void click(final double mx, final double my, final int button) {
        final TextField typed = this.fields.values().stream().filter(one -> one.visible() && one.contains(mx, my)
                && (my >= this.bodyTop || one == this.fields.get(SEARCH))).findFirst().orElse(null);
        if (typed != null || this.words.visible() && my >= this.bodyTop && this.words.contains(mx, my)) {
            this.root.mouseClicked(mx, my, button);
            return;
        }
        this.root.focus(null);
        if (!this.hits.press(mx, my, button)) {
            this.open = "";
        }
    }

    public void drag(final double mx, final double my, final int button) {
        this.root.mouseDragged(mx, my, button);
    }

    public void release(final double mx, final double my, final int button) {
        this.root.mouseReleased(mx, my, button);
    }

    public boolean scrolled(final double delta) {
        this.scroll = Math.max(0, Math.min(this.scroll - (int) Math.round(delta * SCROLL_STEP),
                Math.max(0, this.tall - this.room)));
        return true;
    }

    public boolean charTyped(final char c) {
        return this.root.charTyped(c);
    }

    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        return this.root.keyPressed(key, scanCode, modifiers);
    }
}
