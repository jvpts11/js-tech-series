/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.client.os.web.BrowserEngine;
import dev.jstech.computers.client.os.web.BrowserWindows;
import dev.jstech.computers.client.os.web.PagePictures;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.internet.web.WebLook;
import dev.jstech.computers.operation.payload.network.BrowsePayload;
import dev.jstech.computers.operation.payload.network.BrowsePayloads;
import dev.jstech.computers.operation.payload.network.BrowsePicturePayload;
import dev.jstech.computers.operation.payload.portable.PortableBrowsePayload;
import java.util.List;
import java.util.UUID;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * A portable's browser as its player's game keeps it (computers/docs/design/internet.md): the browsers' one engine,
 * asking for its pages through the network the device joined, and the page's scroll in the view it was last drawn in.
 * Its number among the browsers is taken the first time it asks, so a device never opened in a browser holds none.
 */
public final class MobileBrowser implements IMobileTyping, BrowsePayloads.IWindow {

    private final UUID device;
    private final BrowserEngine engine;
    private final PagePictures pictures = new PagePictures();
    private int window;
    private int tall;

    /* How far a turn of the wheel scrolls a page, in pixels. */
    private static final int SCROLL_STEP = 14;

    MobileBrowser(final UUID device) {
        this.device = device;
        this.engine = new BrowserEngine(this::fetch, true);
    }

    public BrowserEngine engine() {
        return engine;
    }

    /** The pictures of the page it shows. */
    PagePictures pictures() {
        return pictures;
    }

    @Override
    public boolean type(final char letter) {
        return engine.typed(letter);
    }

    @Override
    public boolean erase() {
        return engine.erased();
    }

    @Override
    public boolean enter() {
        return engine.entered();
    }

    @Override
    public boolean back() {
        return engine.back();
    }

    /** The view the page was last drawn in is {@code height} high, which its scroll stops at the foot of. */
    void shownIn(final int height) {
        tall = height;
    }

    /** Scrolls the page a turn of the wheel down, with {@code down}, or up. */
    void scroll(final boolean down) {
        engine.scrollBy(down ? SCROLL_STEP : -SCROLL_STEP, tall);
    }

    private void fetch(final String method, final String url, final String body, final List<String> headers,
                       final boolean verify) {
        // Each page is asked for under a number of its own, so a slow one cannot come in over the one after it.
        window = window == 0 ? BrowserWindows.open(this) : BrowserWindows.renew(window);
        PacketDistributor.sendToServer(new PortableBrowsePayload(device, new BrowsePayload.Fetch(IHostAddress.NOWHERE,
                window, method, url, body, headers, verify, WebLook.STYLES)));
    }

    @Override
    public void page(final BrowsePayload page) {
        pictures.forget();
        engine.accept(page);
    }

    @Override
    public void picture(final BrowsePicturePayload picture) {
        if (pictures.accept(picture)) {
            engine.relay();
        }
    }
}
