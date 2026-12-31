/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os.web;

import dev.jstech.computers.client.os.OffscreenDesktop;
import dev.jstech.computers.gui.layout.BrowserLayout;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.internet.HttpUrl;
import dev.jstech.computers.operation.payload.souk.SoukActions;
import dev.jstech.computers.operation.payload.souk.SoukPayload;
import dev.jstech.computers.souk.SoukPath;
import dev.jstech.computers.souk.SoukService;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.ScrollGrips;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * OpenSouk as a browser shows it (computers/docs/design/teracoin.md, "OpenSouk"): a server's answer marked as
 * OpenSouk's has the browser draw the site's own pages, the page at each address as the site keeps it; its buttons
 * and fields ask the site that answered, through the same way, and the session it gives is kept as the site's
 * cookie. Every address is a real one: back, forward and reload work as on any site.
 */
public final class SoukPage {

    private final IHostAddress host;
    private final BrowserEngine engine;
    private final Map<String, SoukField> fields = new HashMap<>();
    private final Map<String, Runnable> enters = new HashMap<>();
    private final List<Hit> hits = new ArrayList<>();
    private String urlHost = "";
    private boolean secure;
    private String target = "";
    @Nullable
    private SoukPayload.View view;
    @Nullable
    private SoukField focus;
    private int scroll;
    private int lastAction = SoukActions.VIEW;
    private long nextAsk;
    /* Where the header's hits start among the page's, and where its body starts on the screen. */
    private int headerHits;
    private int bodyTop;
    /* The admin's fee slider as drawn, and where the last click was along it. */
    private int feeX;
    private int feeW;
    private double clickX;
    /* What the page's forms have picked while it is shown. */
    int sellKind;
    @Nullable
    StorageKey pickedItem;
    String pickedFile = "";
    String picking = "";
    int way;
    String payWallet = "";
    String joinWallet = "";
    int disputeOrder = -1;
    boolean adding;

    /** The cookie a site's session is kept in. */
    static final String COOKIE = "opensouk";
    /* The pages of the browsers open now, each told what its site answers. */
    private static final Set<SoukPage> OPEN = Collections.newSetFromMap(new WeakHashMap<>());
    private static final long REFRESH_MS = 5000L;
    private static final int CARET_MS = 530;
    private static final int SCROLL_STEP = 22;
    private static final int NOTE_H = 12;
    private static final int BAR_W = 3;
    private static final int BAR_LEAST = 8;

    SoukPage(final IHostAddress host, final BrowserEngine engine) {
        this.host = host;
        this.engine = engine;
        OPEN.add(this);
    }

    /** What the site answers, for the pages showing it. */
    public static void accept(final SoukPayload.View payload) {
        for (final SoukPage page : List.copyOf(OPEN)) {
            if (page.host.equals(payload.host()) && page.urlHost.equalsIgnoreCase(payload.urlHost())) {
                page.take(payload);
            }
        }
    }

    /** The page's address after the site's name: its path and query. */
    public String target() {
        return target;
    }

    /** What the site answered last, or null before it answers. */
    @Nullable
    public SoukPayload.View view() {
        return view;
    }

    /** Presses the button or link of the page named {@code name}, as a click does: for the client tests. */
    public boolean press(final String name) {
        for (int i = hits.size() - 1; i >= 0; i--) {
            if (hits.get(i).name().equals(name)) {
                focus(fields.get(name));
                hits.get(i).action().run();
                return true;
            }
        }
        return false;
    }

    /** Puts {@code words} in the field named {@code name}, as typing them does: for the client tests. */
    public void type(final String name, final String words) {
        final SoukField field = fields.get(name);
        if (field != null) {
            field.set(words);
        }
    }

    /** The names of the buttons and links the page drew last, for the client tests. */
    public List<String> buttons() {
        return hits.stream().map(Hit::name).toList();
    }

    /** Sets the site's fee to {@code percent}, as a click at that place of the admin's slider does: for the tests. */
    public void setFee(final int percent) {
        ask(SoukActions.SET_FEE, List.of(Integer.toString(Math.max(0, Math.min(100, percent)) * 10)));
    }

    /** Whether an answer with {@code headers} is OpenSouk's, which a browser draws as the site's own pages. */
    static boolean handles(final List<String> headers) {
        for (final String header : headers) {
            final int colon = header.indexOf(':');
            if (colon > 0 && header.substring(0, colon).trim().equalsIgnoreCase(SoukService.HEADER)) {
                return true;
            }
        }
        return false;
    }

    /** The page shows the address {@code url}: what it shows asked for again when it is another. */
    void show(final String url) {
        final Optional<HttpUrl> parsed = HttpUrl.parse(url);
        if (parsed.isEmpty()) {
            return;
        }
        final String nextHost = parsed.get().host();
        final String nextTarget = parsed.get().target();
        if (nextHost.equalsIgnoreCase(urlHost) && nextTarget.equals(target)) {
            return;
        }
        if (!nextHost.equalsIgnoreCase(urlHost)) {
            view = null;
        }
        urlHost = nextHost;
        secure = url.toLowerCase(Locale.ROOT).startsWith("https://");
        target = nextTarget;
        fields.clear();
        focus = null;
        // What was looked for stays in the box over what was found.
        if (!path().query().isEmpty()) {
            field(SoukHeader.SEARCH, SoukHeader.MOST_SEARCHED, false).set(path().query());
        }
        scroll = 0;
        picking = "";
        disputeOrder = -1;
        adding = false;
        if (!path().page().equals(SoukPath.Page.LISTING) && !path().page().equals(SoukPath.Page.CHECKOUT)) {
            way = 0;
        }
        ask(SoukActions.VIEW, List.of());
    }

    /** The page goes, as its browser leaves it. */
    void close() {
        OPEN.remove(this);
    }

    /** The name the site was reached at. */
    String urlHost() {
        return urlHost;
    }

    /** The page the address shows. */
    SoukPath path() {
        return SoukPath.of(target);
    }

    /** The browser window's title for the page, in the player's language. */
    String title() {
        final SoukPath path = path();
        final TextKey page = switch (path.page()) {
            case HOME -> null;
            case ITEMS -> SoukTexts.ITEMS;
            case FILES -> SoukTexts.FILES;
            case OTHER -> SoukTexts.ANYTHING;
            case LISTING -> null;
            case CHECKOUT -> SoukTexts.CHECK_OUT;
            case SELL -> SoukTexts.TAB_SELL;
            case ORDERS -> SoukTexts.MY_ORDERS;
            case JOIN -> SoukTexts.TAB_JOIN;
            case SIGN_IN -> SoukTexts.SIGN_IN;
            case ADMIN -> SoukTexts.SITE_ADMIN;
            case MESSAGES -> SoukTexts.MESSAGES;
            case PROFILE -> SoukTexts.PROFILE;
            case WALLETS -> SoukTexts.WALLETS;
            case SELLING -> SoukTexts.SELLING;
            case SECURITY -> SoukTexts.SECURITY;
            case MISSING -> SoukTexts.TAB_NOT_FOUND;
        };
        if (path.page() == SoukPath.Page.LISTING) {
            final SoukPayload.Card card = card();
            return card == null ? GameText.resolve(SoukTexts.SITE) : GameText.resolve(SoukTexts.TAB.with(card.title()));
        }
        if (page == null) {
            return path.query().isEmpty() ? GameText.resolve(SoukTexts.SITE)
                    : GameText.resolve(SoukTexts.TAB.with(path.query()));
        }
        return GameText.resolve(SoukTexts.TAB.with(GameText.resolve(page)));
    }

    /** Draws the page into {@code page}, asking its site again every few seconds. */
    void draw(final GuiGraphics g, final Font font, final BrowserLayout.Box page) {
        if (Util.getMillis() >= nextAsk && focus == null) {
            ask(SoukActions.VIEW, List.of());
        }
        hits.clear();
        enters.clear();
        final SoukLook.Colours c = SoukLook.c();
        final int x = page.x();
        final int y = page.y();
        final int w = page.width();
        final int h = page.height();
        g.fill(x, y, x + w, y + h, c.ground());
        final int top = y + SoukLook.HEADER_H;
        bodyTop = top;
        Draw.pushScissor(g, x, top, x + w, y + h);
        final int tall = body(g, font, x, top - scroll, w);
        Draw.popScissor(g);
        final int room = h - SoukLook.HEADER_H - NOTE_H;
        scroll = Math.max(0, Math.min(scroll, tall - room));
        headerHits = hits.size();
        SoukHeader.draw(this, g, font, x, y, w);
        note(g, font, x, y + h - NOTE_H, w);
        if (tall > room) {
            final int thumb = Math.max(BAR_LEAST, room * room / tall);
            final int at = top + (room - thumb) * scroll / (tall - room);
            g.fill(x + w - BAR_W, top, x + w, top + room, c.track());
            g.fill(x + w - BAR_W, at, x + w, at + thumb, c.dim());
            ScrollGrips.upright(g, x + w - BAR_W, top, BAR_W, room, at, thumb, tall - room, to -> scroll = to);
        }
    }

    /** A click on the page at a point of the screen; whether the page took it. */
    boolean click(final double mouseX, final double mouseY) {
        clickX = mouseX;
        for (int i = hits.size() - 1; i >= 0; i--) {
            final Hit hit = hits.get(i);
            // What the body draws under the header is hidden there.
            if (i < headerHits && mouseY < bodyTop) {
                continue;
            }
            if (mouseX >= hit.x() && mouseX < hit.x() + hit.w() && mouseY >= hit.y() && mouseY < hit.y() + hit.h()) {
                final SoukField field = fields.get(hit.name());
                focus(field);
                hit.action().run();
                return true;
            }
        }
        focus(null);
        picking = "";
        return true;
    }

    /** Whether a key typed goes to a field of the page. */
    boolean takesTyping() {
        return focus != null;
    }

    boolean typed(final char c) {
        return focus != null && focus.typed(c);
    }

    boolean keyPressed(final int key, final int modifiers) {
        if (focus == null) {
            return false;
        }
        if (focus.pressed(key, modifiers)) {
            return true;
        }
        if (key == GLFW.GLFW_KEY_ESCAPE) {
            focus(null);
            return true;
        }
        if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
            for (final Map.Entry<String, SoukField> entry : fields.entrySet()) {
                if (entry.getValue() == focus && enters.containsKey(entry.getKey())) {
                    enters.get(entry.getKey()).run();
                    return true;
                }
            }
        }
        return true;
    }

    boolean scrolled(final double delta) {
        scroll = Math.max(0, scroll - (int) Math.round(delta * SCROLL_STEP));
        return true;
    }

    /** The admin's fee slider as drawn: where it starts and how wide it is. */
    void feeTrack(final int x, final int w) {
        feeX = x;
        feeW = w;
    }

    /** A click on the admin's fee slider: the fee set to the whole percent at that place. */
    void feeAtClick() {
        if (feeW > 0) {
            setFee((int) Math.round(Math.max(0d, Math.min(1d, (clickX - feeX) / feeW)) * 100));
        }
    }

    /** Goes to the page at {@code path} of the site. */
    void go(final String path) {
        engine.go((secure ? "https://" : "http://") + urlHost + path);
    }

    /** Asks the site to do {@code action} with {@code args}, the page's view coming back after. */
    void ask(final int action, final List<String> args) {
        ask(action, args, Optional.empty());
    }

    void ask(final int action, final List<String> args, final Optional<StorageKey> item) {
        // A site answers only the player at the browser, so a page drawn on a monitor's face in the world asks nothing.
        if (urlHost.isEmpty() || OffscreenDesktop.drawingFace()) {
            return;
        }
        lastAction = action;
        nextAsk = Util.getMillis() + REFRESH_MS;
        PacketDistributor.sendToServer(new SoukPayload.Ask(host, urlHost, secure, target, action, args,
                engine.cookie(urlHost, COOKIE), item));
    }

    /** The field named {@code name}, made the first time, holding at most {@code most} letters. */
    SoukField field(final String name, final int most, final boolean masked) {
        return fields.computeIfAbsent(name, key -> new SoukField(most, masked));
    }

    /** What Enter in the field named {@code name} does. */
    void onEnter(final String name, final Runnable action) {
        enters.put(name, action);
    }

    /** A place on the page that answers a click: a button, a link, a field. */
    void hit(final String name, final int x, final int y, final int w, final int h, final Runnable action) {
        hits.add(new Hit(name, x, y, w, h, action));
    }

    /** Whether the caret blinks on now. */
    boolean caret() {
        return Util.getMillis() / CARET_MS % 2 == 0;
    }

    /** The listing the page shows, its first card, or null. */
    @Nullable
    SoukPayload.Card card() {
        return view == null || view.cards().isEmpty() ? null : view.cards().getFirst();
    }

    /** Whether an account is signed in. */
    boolean signedIn() {
        return view != null && !view.account().isEmpty();
    }

    /** The search typed in the header, gone to. */
    void search(final String words) {
        go(words.isBlank() ? "/" : "/?q=" + URLEncoder.encode(words.trim(), StandardCharsets.UTF_8));
    }

    private void focus(@Nullable final SoukField field) {
        if (focus != null) {
            focus.focus(false);
        }
        focus = field;
        if (field != null) {
            field.focus(true);
        }
    }

    /* The site's answer: kept, its session kept as the cookie, and the page it leads to gone to. */
    private void take(final SoukPayload.View payload) {
        if (!payload.target().equals(target)) {
            return;
        }
        view = payload;
        engine.setCookie(urlHost, COOKIE, payload.token());
        final int note = payload.note();
        if (lastAction == SoukActions.JOIN && note == SoukActions.NOTE_JOINED
                || lastAction == SoukActions.SIGN_IN && !payload.account().isEmpty()
                || lastAction == SoukActions.SIGN_OUT) {
            lastAction = SoukActions.VIEW;
            go("/");
        } else if (note == SoukActions.NOTE_LISTED) {
            lastAction = SoukActions.VIEW;
            go("/listing/" + payload.noteText());
        } else if (note == SoukActions.NOTE_MESSAGE_SENT || note == SoukActions.NOTE_PASSWORD_SET
                || note == SoukActions.NOTE_DISPUTED) {
            fields.values().forEach(field -> field.set(""));
            disputeOrder = -1;
        }
    }

    /* The page's body under the header; the height it takes. */
    private int body(final GuiGraphics g, final Font font, final int x, final int y, final int w) {
        final SoukLook.Colours c = SoukLook.c();
        if (view == null) {
            Draw.text(g, font, GameText.resolve(SoukTexts.LOADING), x + SoukLook.MARGIN, y + 8, c.dim());
            return 20;
        }
        if (view.note() == SoukActions.NOTE_SITE_DOWN) {
            Draw.text(g, font, GameText.resolve(SoukTexts.SITE_DOWN), x + SoukLook.MARGIN, y + 8, c.ink());
            return 20;
        }
        return switch (path().page()) {
            case HOME, ITEMS, FILES, OTHER -> SoukBrowseView.home(this, g, font, x, y, w);
            case LISTING -> SoukBrowseView.listing(this, g, font, x, y, w);
            case CHECKOUT -> SoukBrowseView.checkout(this, g, font, x, y, w);
            case SELL -> SoukSellView.sell(this, g, font, x, y, w);
            case JOIN -> SoukAccountView.join(this, g, font, x, y, w);
            case SIGN_IN -> SoukAccountView.signIn(this, g, font, x, y, w);
            case PROFILE, WALLETS, SELLING, SECURITY -> SoukAccountView.account(this, g, font, x, y, w);
            case MESSAGES -> SoukAccountView.messages(this, g, font, x, y, w);
            case ORDERS -> SoukOrdersView.orders(this, g, font, x, y, w);
            case ADMIN -> SoukOrdersView.admin(this, g, font, x, y, w);
            case MISSING -> {
                Draw.text(g, font, GameText.resolve(SoukTexts.NOT_FOUND), x + SoukLook.MARGIN, y + 8, c.ink());
                yield 20;
            }
        };
    }

    /* What came of the last thing done, on a strip at the foot of the page. */
    private void note(final GuiGraphics g, final Font font, final int x, final int y, final int w) {
        if (view == null) {
            return;
        }
        final TextKey key = SoukNotes.of(view.note());
        if (key == null) {
            return;
        }
        final SoukLook.Colours c = SoukLook.c();
        g.fill(x, y, x + w, y + NOTE_H, c.picked());
        g.fill(x, y, x + w, y + 1, c.noteEdge());
        final String text = SoukNotes.text(key, view.noteText());
        Draw.textScaled(g, font, text, x + SoukLook.MARGIN, y + 3, SoukNotes.good(view.note()) ? c.green() : c.amber(),
                SoukLook.SMALL * 1.2f);
    }

    /** A place on the page that answers a click: its name, its box on the screen, and what it does. */
    private record Hit(String name, int x, int y, int w, int h, Runnable action) {
    }
}
