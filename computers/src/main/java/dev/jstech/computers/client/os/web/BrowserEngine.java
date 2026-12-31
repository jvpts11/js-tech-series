/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os.web;

import dev.jstech.computers.internet.HttpRefusal;
import dev.jstech.computers.internet.HttpUrl;
import dev.jstech.computers.internet.MosaikPages;
import dev.jstech.computers.internet.SearchPages;
import dev.jstech.computers.internet.web.HtmlReader;
import dev.jstech.computers.internet.web.IPageMetrics;
import dev.jstech.computers.internet.web.PageLayout;
import dev.jstech.computers.internet.web.SiteWords;
import dev.jstech.computers.internet.web.WebBlock;
import dev.jstech.computers.internet.web.WebInline;
import dev.jstech.computers.internet.web.WebLook;
import dev.jstech.computers.internet.web.WebPage;
import dev.jstech.computers.operation.payload.network.BrowsePayload;
import dev.jstech.computers.vm.program.HttpRoutes;
import dev.jstech.core.client.gui.logic.TextEditState;
import dev.jstech.core.text.GameText;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.jetbrains.annotations.Nullable;

/**
 * What a browser does, apart from how it looks (computers/docs/design/internet.md): the address typed and asked for,
 * the page read and laid out, its links followed and its forms sent, back and forward through what was seen, and why
 * no page came. A computer's browsers and a portable's share it; each asks for its pages its own way.
 */
public final class BrowserEngine {

    private final IFetcher fetcher;
    private final boolean speaksHttps;
    private final WebLook knows;
    private final FormState form = new FormState();
    private final Deque<String> back = new ArrayDeque<>();
    private final Deque<String> forward = new ArrayDeque<>();
    private final Set<String> goneOnAnyway = new HashSet<>();
    /* The cookies each host set, by name, sent back with every request to it, as a site's session needs. */
    private final Map<String, Map<String, String>> cookies = new HashMap<>();
    /* The address bar's line, with its caret and what is selected of it. */
    private final TextEditState address = new TextEditState(BrowsePayload.MOST_URL);
    private boolean typingAddress = true;
    /* A lone word typed in the address and not known yet for a host's name or for something to look for. */
    private String lone = "";
    private String url = HOME;
    /*
     * Where the page on the glass came from, and the pages behind and ahead of it: what the browser goes back to when
     * the one asked for never comes, since the page's own links and forms go on from here and nowhere else.
     */
    private String shownUrl = HOME;
    private List<String> shownBack = List.of();
    private List<String> shownForward = List.of();
    private BrowserView.Phase phase = BrowserView.Phase.START;
    private HttpRefusal refusal = HttpRefusal.NONE;
    /* Whether the error page on the glass shows its details. */
    private boolean details;
    private BrowserView.Security security = BrowserView.Security.PLAIN;
    private WebPage page = WebPage.EMPTY;
    /* The headers the page shown came with, and the page as its server wrote it. */
    private List<String> headers = List.of();
    private String source = "";
    /* Whether the page on its way is to be shown as it is written. */
    private boolean asSource;
    /* The network's sites as they were last found, when they were asked for, and whether the answer is on its way. */
    private List<Site> sites = List.of();
    private long lookedAt;
    private boolean looking;
    @Nullable
    private PageLayout.Laid laid;
    private int laidWidth = -1;
    private int scroll;
    /* How far down the page on its way is to be shown, for a window found as it was left. */
    private int landing;

    /** The address of a browser's own start page. */
    public static final String HOME = "about:home";
    /** What the address of a page begins with that shows how another is written. */
    public static final String SOURCE = "view-source:";
    /** The front page of the search engine every network has. */
    public static final String SEARCH = "http://" + SearchPages.HOST + "/";
    /** The page that lists what the network's servers have, whichever browser asks for it. */
    private static final String SITES = "http://" + MosaikPages.HOST + "/whats-new.html";
    /* For how long the sites found are taken as still there. */
    private static final long LOOK_MS = 30_000L;
    private static final String GET = "GET";
    private static final String POST = "POST";
    private static final String FORM_SENT = "Content-Type: application/x-www-form-urlencoded";
    private static final String HTTPS = "https://";
    private static final String SET_COOKIE = "Set-Cookie";
    private static final String COOKIE = "Cookie: ";
    /* The refusals that are about the server's certificate. */
    private static final Set<HttpRefusal> CERTIFICATES = Set.of(HttpRefusal.CERT_EXPIRED, HttpRefusal.CERT_NAME,
            HttpRefusal.CERT_SELF_SIGNED, HttpRefusal.CERT_REVOKED, HttpRefusal.CERT_UNTRUSTED);

    /** A site of the network: what its front page calls itself, and its address. */
    public record Site(String name, String url) {

        /** The machine's name in its address: {@code shop} of {@code http://shop/}. */
        public String host() {
            return HttpUrl.parse(url).map(HttpUrl::host).orElse("");
        }
    }

    /** A browser of today asking through {@code fetcher}: one that knows all of a page's look. */
    public BrowserEngine(final IFetcher fetcher, final boolean speaksHttps) {
        this(fetcher, speaksHttps, WebLook.STYLES);
    }

    /**
     * A browser asking through {@code fetcher}; one that does not {@code speaksHttps} refuses HTTPS by itself, and of
     * a page's look it knows {@code knows}.
     */
    public BrowserEngine(final IFetcher fetcher, final boolean speaksHttps, final WebLook knows) {
        this.fetcher = fetcher;
        this.speaksHttps = speaksHttps;
        this.knows = knows;
    }

    public String url() {
        return url;
    }

    public BrowserView.Phase phase() {
        return phase;
    }

    public HttpRefusal refusal() {
        return refusal;
    }

    /**
     * What the address bar says of what is on the glass: a page's own security, that of a server whose certificate is
     * no good on the page that says so, and nothing while neither is there, whatever the page before was.
     */
    public BrowserView.Security security() {
        return switch (phase) {
            case PAGE -> security;
            case REFUSED -> CERTIFICATES.contains(refusal) ? BrowserView.Security.NOT_SECURE
                    : BrowserView.Security.PLAIN;
            default -> BrowserView.Security.PLAIN;
        };
    }

    public WebPage page() {
        return page;
    }

    /** Whether the page shown has a look of its own, which reaches the edges of its view. */
    public boolean dressed() {
        return page.look() != null;
    }

    public FormState form() {
        return form;
    }

    public boolean typingAddress() {
        return typingAddress;
    }

    /** Whether the address has the typing with the whole of it selected. */
    public boolean addressSelected() {
        return typingAddress && !address.edit().isEmpty() && address.selectedText().length() == address.edit().length();
    }

    /** The address bar's line, for whoever hands it the keys and draws it. */
    public TextEditState address() {
        return address;
    }

    /** The page shown as its server wrote it, empty while none is. */
    public String source() {
        return phase == BrowserView.Phase.PAGE ? source : "";
    }

    /** The addresses gone back from the page shown, the last one first. */
    public List<String> behind() {
        return List.copyOf(back);
    }

    public int scroll() {
        return scroll;
    }

    public boolean canGoBack() {
        return !back.isEmpty();
    }

    public boolean canGoForward() {
        return !forward.isEmpty();
    }

    /** The host of the page shown or asked for. */
    public String host() {
        return hostOf(url);
    }

    /** The headers the page shown came with. */
    public List<String> headers() {
        return headers;
    }

    /** The cookie {@code name} the site at {@code host} keeps in this browser, or empty. */
    public String cookie(final String host, final String name) {
        return cookies.getOrDefault(host, Map.of()).getOrDefault(name, "");
    }

    /** Keeps {@code value} as the cookie {@code name} of the site at {@code host}, or forgets it for an empty one. */
    public void setCookie(final String host, final String name, final String value) {
        if (value.isEmpty()) {
            cookies.getOrDefault(host, new LinkedHashMap<>()).remove(name);
            return;
        }
        cookies.computeIfAbsent(host, kept -> new LinkedHashMap<>()).put(name, value);
    }

    /** What the address shows: what is being typed, or the page's URL; nothing on the start page. */
    public String shownAddress() {
        return typingAddress || !address.edit().isEmpty() ? address.edit() : HOME.equals(url) ? "" : url;
    }

    /** Whether a key typed goes somewhere: the address, or a field of the page. */
    public boolean takesTyping() {
        return typingAddress || form.typing() != null;
    }

    /** The page laid out {@code width} wide, measured by {@code metrics}; laid again only when the width changes. */
    public PageLayout.Laid laid(final int width, final IPageMetrics metrics) {
        if (laid == null || laidWidth != width) {
            laid = PageLayout.lay(page, width, metrics);
            laidWidth = width;
        }
        return laid;
    }

    /** Lays the page out again on the next draw: what measures it changed, as a new look does. */
    public void relay() {
        laid = null;
    }

    /** Scrolls the page by {@code by} pixels, never past its ends in a view {@code tall} high; false off a page. */
    public boolean scrollBy(final int by, final int tall) {
        if (phase != BrowserView.Phase.PAGE || laid == null) {
            return false;
        }
        scrollTo(scroll + by, tall);
        return true;
    }

    /** Shows the page {@code at} pixels down, never past its ends in a view {@code tall} high. */
    public void scrollTo(final int at, final int tall) {
        scroll = Math.max(0, Math.min(mostScroll(tall), at));
    }

    /** How far down the page goes in a view {@code tall} high. */
    public int mostScroll(final int tall) {
        return laid == null ? 0 : Math.max(0, laid.height() + (dressed() ? 0 : 10) - tall);
    }

    /** The address takes the typing. */
    public void typeAddress() {
        typingAddress = true;
        address.setCaret(address.edit().length());
        form.type(null);
    }

    /**
     * A click into the address bar, as every browser takes one: the first selects the whole address, so a new one
     * typed takes its place, and a click into a bar already selected lets the selection go, to type on after it.
     */
    public void clickAddress() {
        final boolean select = !addressSelected();
        typeAddress();
        if (select) {
            address.selectAll();
        }
    }

    /** Selects the whole address, as Ctrl+A does; false when the address has not the typing. */
    public boolean selectAddress() {
        if (!typingAddress) {
            return false;
        }
        address.selectAll();
        return true;
    }

    /** The address takes the typing, emptied, as Ctrl+L and a phone's tap on it do. */
    public void retypeAddress() {
        typeAddress();
        address.sync("");
    }

    /** A character typed into the address or the page's field; false when neither has the typing. */
    public boolean typed(final char c) {
        if (typingAddress) {
            if (c >= ' ') {
                address.type(c);
            }
            return true;
        }
        if (form.typing() != null) {
            form.typed(c);
            return true;
        }
        return false;
    }

    /** The last character of what is being typed taken away; false when nothing has the typing. */
    public boolean erased() {
        if (typingAddress) {
            address.backspace();
            return true;
        }
        if (form.typing() != null) {
            form.erase();
            return true;
        }
        return false;
    }

    /**
     * Enter: goes to the address typed, or looks for the words typed there, begins a new line in a field of several, or
     * sends the form whose field has the typing; false when none of them does.
     */
    public boolean entered() {
        if (typingAddress) {
            goOrSearch(address.edit());
            return true;
        }
        if (form.newLine()) {
            return true;
        }
        if (form.typing() != null) {
            submit(form.typing().form(), null);
            return true;
        }
        return false;
    }

    /** Escape: lets the typing go, the address back to the page's; false when nothing had it. */
    public boolean escaped() {
        if (!takesTyping()) {
            return false;
        }
        typingAddress = false;
        form.type(null);
        address.sync(HOME.equals(url) ? "" : url);
        return true;
    }

    /**
     * The network's sites that answer now, for the browser's own pages to offer: asked for again, in the background,
     * when it was {@link #LOOK_MS} or longer ago, by the clock {@code now}.
     */
    public List<Site> sites(final long now) {
        if (phase != BrowserView.Phase.LOADING && (lookedAt == 0L || now - lookedAt >= LOOK_MS)) {
            lookedAt = now;
            looking = true;
            fetcher.fetch(GET, SITES, "", List.of(), false);
        }
        return sites;
    }

    /* The sites a page that lists them links to, by what each calls itself. */
    private static List<Site> sitesOf(final String html) {
        final List<Site> out = new ArrayList<>();
        for (final WebInline inline : HtmlReader.read(SiteWords.read(html, GameText.LOADED)).inlines()) {
            if (inline instanceof WebInline.Span span && span.href().startsWith("http://") && !span.text().isBlank()) {
                out.add(new Site(span.text().strip(), span.href()));
            }
        }
        return List.copyOf(out);
    }

    /** A page came for this browser: shown, or the browser's own page for why none came. */
    public void accept(final BrowsePayload payload) {
        if (looking && SITES.equals(payload.url())) {
            looking = false;
            sites = HttpRefusal.byId(payload.refusal()) == HttpRefusal.NONE ? sitesOf(payload.body()) : List.of();
            return;
        }
        if (phase != BrowserView.Phase.LOADING) {
            return;
        }
        final String word = lone;
        lone = "";
        if (!word.isEmpty() && HttpRefusal.byId(payload.refusal()) == HttpRefusal.NO_HOST) {
            // No machine goes by the word, so it was something to look for.
            url = searchFor(word);
            address.sync(url);
            fetch(GET, url, "", List.of());
            return;
        }
        url = payload.url();
        address.sync(url);
        typingAddress = false;
        keepCookies(payload.headers());
        refusal = HttpRefusal.byId(payload.refusal());
        if (refusal != HttpRefusal.NONE) {
            phase = BrowserView.Phase.REFUSED;
            return;
        }
        headers = List.copyOf(payload.headers());
        source = payload.body();
        page = asSource ? plain(source) : readable(payload);
        if (asSource) {
            // Its address says so, and what is on the glass is a page's writing and no site's own view of it.
            url = SOURCE + url;
            address.sync(url);
            headers = List.of();
            asSource = false;
        }
        form.reset();
        laid = null;
        scroll = landing;
        landing = 0;
        phase = BrowserView.Phase.PAGE;
        security = !url.toLowerCase(Locale.ROOT).startsWith(HTTPS) ? BrowserView.Security.PLAIN
                : payload.secure() ? BrowserView.Security.SECURE : BrowserView.Security.NOT_SECURE;
    }

    /** What a press on the laid-out {@code piece} of the page does: a link followed, a field filled or sent. */
    public void pressed(@Nullable final PageLayout.Piece piece) {
        typingAddress = false;
        form.type(null);
        if (piece == null) {
            return;
        }
        if (piece.inline() != null && !piece.inline().href().isEmpty()) {
            follow(piece.inline().href());
        } else if (piece.inline() instanceof WebInline.Field field) {
            if (field.kind() == WebInline.Field.Kind.SUBMIT) {
                submit(field.form(), field);
            } else {
                form.clicked(field);
            }
        }
    }

    /** Where the link of {@code piece} goes, in full; null when it is no link. */
    @Nullable
    public String linkOf(@Nullable final PageLayout.Piece piece) {
        if (piece == null || piece.inline() == null || piece.inline().href().isEmpty()) {
            return null;
        }
        final String href = piece.inline().href();
        return HttpUrl.parse(url).flatMap(here -> here.resolve(href)).map(HttpUrl::text).orElse(href);
    }

    /** What a button of the browser's own page does. */
    public void pageButton(final PageButton button) {
        switch (button.action()) {
            case TRY_AGAIN -> reload();
            case PROCEED -> proceed();
            case GO_BACK -> {
                // The error page's own button: once another page is on its way, a second press goes back no further.
                if (phase == BrowserView.Phase.REFUSED) {
                    back();
                }
            }
            case OPEN -> go(button.url());
            case DISMISS -> stay();
            case DETAILS -> details = !details;
            case TYPE -> typeAddress();
            case SEARCH -> goOrSearch(address.edit());
        }
    }

    /** Whether the player asked the browser's own error page for the details of what went wrong. */
    public boolean details() {
        return details;
    }

    /**
     * Goes on past a certificate it cannot trust: the host asked for again, unchecked, for as long as it is open. Only
     * the host whose certificate was just refused: with no such refusal on the glass there is nothing to go on past.
     */
    public void proceed() {
        if (phase != BrowserView.Phase.REFUSED || !refusal.certificate()) {
            return;
        }
        goneOnAnyway.add(hostOf(url));
        fetch(GET, url, "", List.of());
    }

    /**
     * Goes to what was typed in the address, or looks for it: words with spaces between them are looked for, and a word
     * alone is a machine's name until none answers to it, when it is looked for too.
     */
    public void goOrSearch(final String typed) {
        final String plain = typed.strip();
        if (plain.indexOf(' ') > 0 && !plain.contains("://")) {
            search(plain);
            return;
        }
        go(plain);
        if (phase == BrowserView.Phase.LOADING && plain.matches("[\\p{L}\\p{N}_-]+")) {
            lone = plain;
        }
    }

    /** Looks for {@code words} with the network's search engine; its front page for none. */
    public void search(final String words) {
        go(words.isBlank() ? SEARCH : searchFor(words.strip()));
    }

    /** Goes to what was typed: a URL as it is, a name or an address taken as HTTP, the start page for nothing. */
    public void go(final String typed) {
        final String plain = typed.strip();
        final String target = plain.isEmpty() || HOME.equals(plain) ? HOME
                : plain.contains("://") || plain.startsWith(SOURCE) ? plain : "http://" + plain;
        keepPlace();
        if (!target.equals(url)) {
            back.push(url);
            forward.clear();
        }
        open(target);
    }

    /** The page on the glass, by its address, or the start page's while none has come. */
    public String shownAt() {
        return phase == BrowserView.Phase.PAGE ? url : shownUrl;
    }

    /** Asks for the page a window left open was on, and once it comes shows it as far down as it was read. */
    public void comeBack(final String target, final int down) {
        if (target.equals(shownAt()) && phase == BrowserView.Phase.PAGE) {
            scroll = Math.max(0, down);
            return;
        }
        open(target);
        landing = Math.max(0, down);
    }

    /** Back to the page seen before; false when there is none. */
    public boolean back() {
        return travel(back, forward);
    }

    /** Forward to the page gone back from; false when there is none. */
    public boolean forward() {
        return travel(forward, back);
    }

    /** Asks for the page again. */
    public void reload() {
        keepPlace();
        open(url);
    }

    /** Stops waiting for the page asked for, keeping what was shown. */
    public void stop() {
        if (phase == BrowserView.Phase.LOADING) {
            stay();
        }
    }

    /** Asks the server for a page; the browser's host decides how it goes there. */
    @FunctionalInterface
    public interface IFetcher {

        /** Asks for {@code url} by {@code method}, checking its certificate unless {@code verify} is false. */
        void fetch(String method, String url, String body, List<String> headers, boolean verify);
    }

    private void follow(final String href) {
        final Optional<HttpUrl> at = HttpUrl.parse(url).flatMap(here -> here.resolve(href));
        go(at.map(HttpUrl::text).orElse(href));
    }

    private boolean travel(final Deque<String> from, final Deque<String> to) {
        if (from.isEmpty()) {
            return false;
        }
        keepPlace();
        to.push(url);
        open(from.pop());
        return true;
    }

    /* Keeps where the page on the glass is before another is asked for; with none come since, the place kept stands. */
    private void keepPlace() {
        if (phase == BrowserView.Phase.PAGE || phase == BrowserView.Phase.START) {
            shownUrl = url;
            shownBack = List.copyOf(back);
            shownForward = List.copyOf(forward);
        }
    }

    /*
     * The page asked for is not coming and the one on the glass stays, with its own address over it: left at the
     * address that failed, its links went on from there, and its forms were sent to that host.
     */
    private void stay() {
        phase = page == WebPage.EMPTY ? BrowserView.Phase.START : BrowserView.Phase.PAGE;
        url = shownUrl;
        back.clear();
        back.addAll(shownBack);
        forward.clear();
        forward.addAll(shownForward);
        address.sync(HOME.equals(url) ? "" : url);
    }

    private void open(final String target) {
        landing = 0;
        lone = "";
        typingAddress = false;
        form.type(null);
        address.sync(HOME.equals(target) ? "" : target);
        if (HOME.equals(target)) {
            url = HOME;
            phase = BrowserView.Phase.START;
            page = WebPage.EMPTY;
            typingAddress = true;
            return;
        }
        asSource = target.startsWith(SOURCE);
        fetch(GET, asSource ? target.substring(SOURCE.length()) : target, "", List.of());
    }

    /* Sends the form {@code index} as it says, with {@code pressed} the button that sent it. */
    private void submit(final int index, @Nullable final WebInline.Field pressed) {
        final WebPage.Form sent = page.form(index);
        if (sent == null) {
            return;
        }
        final String fields = form.encoded(page, index, pressed);
        final String to = HttpUrl.parse(url).flatMap(here -> here.resolve(sent.action())).map(HttpUrl::text)
                .orElse(url);
        keepPlace();
        back.push(url);
        forward.clear();
        if (sent.post()) {
            fetch(POST, to, fields, List.of(FORM_SENT));
        } else {
            final String path = to.contains("?") ? to.substring(0, to.indexOf('?')) : to;
            fetch(GET, path + "?" + fields, "", List.of());
        }
    }

    private void fetch(final String method, final String target, final String body, final List<String> headers) {
        url = target;
        details = false;
        if (!speaksHttps && target.toLowerCase(Locale.ROOT).startsWith(HTTPS)) {
            // a browser older than HTTPS says it knows no such protocol, and asks nothing
            phase = BrowserView.Phase.REFUSED;
            refusal = HttpRefusal.BAD_URL;
            return;
        }
        phase = BrowserView.Phase.LOADING;
        refusal = HttpRefusal.NONE;
        final Map<String, String> kept = cookies.getOrDefault(hostOf(target), Map.of());
        final List<String> sent = new ArrayList<>(headers);
        if (!kept.isEmpty()) {
            final StringBuilder line = new StringBuilder(COOKIE);
            kept.forEach((name, value) -> line.append(line.length() > COOKIE.length() ? "; " : "").append(name)
                    .append('=').append(value));
            sent.add(line.toString());
        }
        fetcher.fetch(method, target, body, sent, !goneOnAnyway.contains(hostOf(target)));
    }

    /* The cookies a page's answer sets, kept for its host: each Set-Cookie's name and value, its rest unread. */
    private void keepCookies(final List<String> headers) {
        for (final String header : headers) {
            final int colon = header.indexOf(':');
            if (colon < 0 || !header.substring(0, colon).trim().equalsIgnoreCase(SET_COOKIE)) {
                continue;
            }
            final String pair = header.substring(colon + 1).split(";", 2)[0].trim();
            final int equals = pair.indexOf('=');
            if (equals > 0) {
                cookies.computeIfAbsent(hostOf(url), host -> new LinkedHashMap<>())
                        .put(pair.substring(0, equals).trim(), pair.substring(equals + 1).trim());
            }
        }
    }

    /* A page as the browser reads it: HTML laid out, anything else shown as the text it is. */
    private WebPage readable(final BrowsePayload payload) {
        final String type = HttpRoutes.headerValue(payload.headers(), "Content-Type").toLowerCase(Locale.ROOT);
        final String body = payload.body();
        if (type.contains("html") || type.isEmpty() && body.stripLeading().startsWith("<")) {
            return HtmlReader.read(SiteWords.read(body, GameText.LOADED), payload.sheets(), knows);
        }
        return plain(body);
    }

    private static WebPage plain(final String text) {
        return new WebPage("", List.of(new WebBlock.Preformatted(List.of(text.split("\n", -1)))), List.of(), null);
    }

    private static String searchFor(final String words) {
        return SEARCH + "search?q=" + URLEncoder.encode(words, StandardCharsets.UTF_8);
    }

    private static String hostOf(final String target) {
        return HttpUrl.parse(target).map(HttpUrl::host).orElse("");
    }
}
