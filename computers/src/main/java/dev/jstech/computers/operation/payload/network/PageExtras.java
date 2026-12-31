/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.network;

import dev.jstech.computers.internet.HttpUrl;
import dev.jstech.computers.internet.web.HtmlReader;
import dev.jstech.computers.internet.web.WebInline;
import dev.jstech.computers.internet.web.WebLook;
import dev.jstech.computers.machine.HttpAnswer;
import dev.jstech.computers.machine.IHttpRequester;
import dev.jstech.computers.os.fs.ColourPicture;
import dev.jstech.computers.vm.program.HttpRoutes;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * What a page asks for besides itself (computers/docs/design/internet.md): its style sheets, which come first so the
 * page is never seen without them, and then its pictures, one by one as they come. A browser asks only for what it
 * knows: one of the first ones fetches no sheet, and what only reads a page fetches nothing.
 */
final class PageExtras {

    private final IHttpRequester http;
    private final BrowsePayload.Fetch fetch;
    private final BrowsePayloads.IWindow to;

    /** The most pictures fetched for one page. */
    static final int MOST_PICTURES = 32;
    private static final String GET = "GET";
    private static final String HTML = "html";

    PageExtras(final IHttpRequester http, final BrowsePayload.Fetch fetch, final BrowsePayloads.IWindow to) {
        this.http = http;
        this.fetch = fetch;
        this.to = to;
    }

    /** Hands {@code page} over once its sheets are in, and its pictures after it. */
    void complete(final BrowsePayload page) {
        final String type = HttpRoutes.headerValue(page.headers(), "Content-Type").toLowerCase(Locale.ROOT);
        final boolean html = type.contains(HTML) || type.isEmpty() && page.body().stripLeading().startsWith("<");
        if (fetch.look() == WebLook.NONE || page.status() == 0 || !html) {
            to.page(page);
            return;
        }
        final List<String> sheets = fetch.look() == WebLook.STYLES ? HtmlReader.sheets(page.body()) : List.of();
        sheet(page, sheets, 0, new StringBuilder());
    }

    /* Fetches the sheet numbered {@code at} and then the next, so each counts over the ones before it. */
    private void sheet(final BrowsePayload page, final List<String> sheets, final int at, final StringBuilder got) {
        if (at >= sheets.size() || got.length() >= BrowsePayload.MOST_SHEETS) {
            final BrowsePayload whole = new BrowsePayload(page.hostPos(), page.window(), page.url(), page.status(),
                    page.headers(), page.body(), page.refusal(), page.error(), page.secure(), page.took(),
                    got.toString());
            to.page(whole);
            pictures(whole);
            return;
        }
        final Optional<HttpUrl> address = from(page, sheets.get(at));
        if (address.isEmpty()) {
            sheet(page, sheets, at + 1, got);
            return;
        }
        http.requestFor(answer -> {
            if (came(answer)) {
                got.append(answer.body()).append('\n');
            }
            sheet(page, sheets, at + 1, got);
        }, GET, address.get().text(), "", List.of(), fetch.verify());
    }

    private void pictures(final BrowsePayload page) {
        int asked = 0;
        for (final String src : HtmlReader.read(page.body(), page.sheets(), fetch.look()).pictures()) {
            final Optional<HttpUrl> address = WebInline.Picture.ofTheGame(src) ? Optional.empty() : from(page, src);
            if (address.isEmpty() || src.length() > BrowsePicturePayload.MOST_SRC || asked >= MOST_PICTURES) {
                continue;
            }
            asked++;
            http.requestFor(answer -> to.picture(new BrowsePicturePayload(fetch.window(), src,
                    came(answer) && ColourPicture.is(answer.body()) ? answer.body() : "")),
                    GET, address.get().text(), "", List.of(), fetch.verify());
        }
    }

    private static Optional<HttpUrl> from(final BrowsePayload page, final String address) {
        return HttpUrl.parse(page.url()).flatMap(here -> here.resolve(address));
    }

    private static boolean came(final HttpAnswer answer) {
        return answer.answered() && answer.status() == 200;
    }
}
