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
import dev.jstech.computers.internet.web.HtmlReader;
import dev.jstech.computers.internet.web.IPageMetrics;
import dev.jstech.computers.internet.web.PageLayout;
import dev.jstech.computers.internet.web.WebBlock;
import dev.jstech.computers.internet.web.WebInline;
import dev.jstech.computers.internet.web.WebPage;
import dev.jstech.computers.operation.payload.network.BrowsePayload;
import dev.jstech.computers.vm.program.HttpRoutes;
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
    private final FormState form = new FormState();
    private final Deque<String> back = new ArrayDeque<>();
    private final Deque<String> forward = new ArrayDeque<>();
    private final Set<String> goneOnAnyway = new HashSet<>();
    /* The cookies each host set, by name, sent back with every request to it, as a site's session needs. */
    private final Map<String, Map<String, String>> cookies = new HashMap<>();
    private final StringBuilder address = new StringBuilder();
    private boolean typingAddress = true;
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
    /* The headers the page shown came with. */
    private List<String> headers = List.of();
    @Nullable
    private PageLayout.Laid laid;
    private int laidWidth = -1;
    private int scroll;

    /** The address of a browser's own start page. */
    public static final String HOME = "about:home";
    private static final String GET = "GET";
    private static final String POST = "POST";
    private static final String FORM_SENT = "Content-Type: application/x-www-form-urlencoded";
    private static final String HTTPS = "https://";
    private static final String SET_COOKIE = "Set-Cookie";
    private static final String COOKIE = "Cookie: ";

    /** A browser asking through {@code fetcher}; one that does not {@code speaksHttps} refuses HTTPS by itself. */
    public BrowserEngine(final IFetcher fetcher, final boolean speaksHttps) {
        this.fetcher = fetcher;
        this.speaksHttps = speaksHttps;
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

    public BrowserView.Security security() {
        return security;
    }

    public WebPage page() {
        return page;
    }

    public FormState form() {
        return form;
    }

    public boolean typingAddress() {
        return typingAddress;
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
        return typingAddress || !address.isEmpty() ? address.toString() : HOME.equals(url) ? "" : url;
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
        final int most = Math.max(0, laid.height() + 10 - tall);
        scroll = Math.max(0, Math.min(most, scroll + by));
        return true;
    }

    /** The address takes the typing. */
    public void typeAddress() {
        typingAddress = true;
        form.type(null);
    }

    /** The address takes the typing, emptied, as Ctrl+L and a phone's tap on it do. */
    public void retypeAddress() {
        typeAddress();
        address.setLength(0);
    }

    /** A character typed into the address or the page's field; false when neither has the typing. */
    public boolean typed(final char c) {
        if (typingAddress) {
            if (c >= ' ' && address.length() < BrowsePayload.MOST_URL) {
                address.append(c);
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
            if (!address.isEmpty()) {
                address.setLength(address.length() - 1);
            }
            return true;
        }
        if (form.typing() != null) {
            form.erase();
            return true;
        }
        return false;
    }

    /** Enter: goes to the address typed, or sends the form whose field has the typing; false when neither does. */
    public boolean entered() {
        if (typingAddress) {
            go(address.toString());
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
        address.setLength(0);
        address.append(HOME.equals(url) ? "" : url);
        return true;
    }

    /** A page came for this browser: shown, or the browser's own page for why none came. */
    public void accept(final BrowsePayload payload) {
        if (phase != BrowserView.Phase.LOADING) {
            return;
        }
        url = payload.url();
        address.setLength(0);
        address.append(url);
        typingAddress = false;
        keepCookies(payload.headers());
        refusal = HttpRefusal.byId(payload.refusal());
        if (refusal != HttpRefusal.NONE) {
            phase = BrowserView.Phase.REFUSED;
            return;
        }
        headers = List.copyOf(payload.headers());
        page = readable(payload);
        form.reset();
        laid = null;
        scroll = 0;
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
        if (piece.inline() instanceof WebInline.Span span && span.link()) {
            follow(span.href());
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
        if (piece != null && piece.inline() instanceof WebInline.Span span && span.link()) {
            return HttpUrl.parse(url).flatMap(here -> here.resolve(span.href())).map(HttpUrl::text)
                    .orElse(span.href());
        }
        return null;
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
            case SEARCH -> go(address.toString());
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

    /** Goes to what was typed: a URL as it is, a name or an address taken as HTTP, the start page for nothing. */
    public void go(final String typed) {
        final String plain = typed.strip();
        final String target = plain.isEmpty() || HOME.equals(plain) ? HOME
                : plain.contains("://") ? plain : "http://" + plain;
        keepPlace();
        if (!target.equals(url)) {
            back.push(url);
            forward.clear();
        }
        open(target);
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
        address.setLength(0);
        address.append(HOME.equals(url) ? "" : url);
    }

    private void open(final String target) {
        typingAddress = false;
        form.type(null);
        address.setLength(0);
        if (HOME.equals(target)) {
            url = HOME;
            phase = BrowserView.Phase.START;
            page = WebPage.EMPTY;
            typingAddress = true;
            return;
        }
        address.append(target);
        fetch(GET, target, "", List.of());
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
    private static WebPage readable(final BrowsePayload payload) {
        final String type = HttpRoutes.headerValue(payload.headers(), "Content-Type").toLowerCase(Locale.ROOT);
        final String body = payload.body();
        if (type.contains("html") || type.isEmpty() && body.stripLeading().startsWith("<")) {
            return HtmlReader.read(body);
        }
        return new WebPage("", List.of(new WebBlock.Preformatted(List.of(body.split("\n", -1)))), List.of());
    }

    private static String hostOf(final String target) {
        return HttpUrl.parse(target).map(HttpUrl::host).orElse("");
    }
}
