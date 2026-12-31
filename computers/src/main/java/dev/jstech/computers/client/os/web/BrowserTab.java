/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os.web;

import dev.jstech.computers.client.os.FaceReach;
import dev.jstech.computers.client.os.KnotHubPage;
import dev.jstech.computers.client.os.OffscreenDesktop;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.network.BrowsePayload;
import dev.jstech.computers.operation.payload.network.BrowsePayloads;
import dev.jstech.computers.operation.payload.network.BrowsePicturePayload;
import net.minecraft.Util;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * One tab of a browser, or the whole of one that has none (computers/docs/design/internet.md): the engine that goes
 * where it is told, the pictures of the page it is on, and the pages of the sites that are drawn as programs and not
 * read as pages, a server's controller, OpenSouk and a KnotHub.
 */
final class BrowserTab {

    /* The number the page asked for last was asked under; each has one of its own. */
    private int window;
    private final BrowserEngine engine;
    private final PagePictures pictures = new PagePictures();
    private final IHostAddress machine;
    @Nullable
    private ControllerPage controller;
    @Nullable
    private SoukPage souk;
    @Nullable
    private KnotHubPage knotHub;
    /* When the page on its way was asked for. */
    private long waitingSince;
    /* The page wanted and not asked for yet, or null. */
    @Nullable
    private BrowsePayload.Fetch unsent;

    BrowserTab(final IHostAddress host, final BrowserKind kind) {
        this.machine = host;
        this.window = BrowserWindows.open(new BrowsePayloads.IWindow() {
            @Override
            public void page(final BrowsePayload page) {
                accept(page);
            }

            @Override
            public void picture(final BrowsePicturePayload picture) {
                accept(picture);
            }
        });
        this.engine = new BrowserEngine((method, url, body, headers, verify) -> {
            // A site slow to answer must not come in over the page asked for after it, so its number is let go.
            window = BrowserWindows.renew(window);
            waitingSince = Util.getMillis();
            unsent = new BrowsePayload.Fetch(host, window, method, url, body, headers, verify, kind.knows());
            send();
        }, kind.speaksHttps(), kind.knows());
    }

    /**
     * Asks for the page that was not asked for yet: a tab drawn on a monitor's face in the world asks once its player
     * comes near enough for the machine to answer.
     */
    void send() {
        if (unsent != null && (!OffscreenDesktop.drawingFace() || FaceReach.near(machine))) {
            PacketDistributor.sendToServer(unsent);
            unsent = null;
        }
    }

    BrowserEngine engine() {
        return engine;
    }

    PagePictures pictures() {
        return pictures;
    }

    long waitingSince() {
        return waitingSince;
    }

    /** A page came for it: shown, or the browser's own page for why none came. */
    void accept(final BrowsePayload payload) {
        pictures.forget();
        engine.accept(payload);
    }

    /** A picture of the page came for it, which may move what stands round it. */
    void accept(final BrowsePicturePayload payload) {
        if (pictures.accept(payload)) {
            engine.relay();
        }
    }

    /** It closed: nothing more comes for it. */
    void close() {
        BrowserWindows.close(window);
        pictures.forget();
        if (controller != null) {
            controller.close();
            controller = null;
        }
        if (souk != null) {
            souk.close();
            souk = null;
        }
        if (knotHub != null) {
            knotHub.close();
            knotHub = null;
        }
    }

    /** The title of the page shown, a site's own in the player's language, else the page's; empty while none is. */
    String title() {
        return engine.phase() != BrowserView.Phase.PAGE ? "" : souk() != null ? souk.title()
                : hub() != null ? knotHub.title() : engine.page().title();
    }

    /** Whether a key typed goes somewhere in it. */
    boolean takesTyping() {
        return engine.takesTyping() || souk() != null && souk.takesTyping() || hub() != null && knotHub.takesTyping();
    }

    /** OpenSouk's pages while they are what is shown, else null. */
    @Nullable
    SoukPage souk() {
        return souk != null && engine.phase() == BrowserView.Phase.PAGE && SoukPage.handles(engine.headers()) ? souk
                : null;
    }

    /** A KnotHub's pages while they are what is shown, else null. */
    @Nullable
    KnotHubPage hub() {
        return knotHub != null && engine.phase() == BrowserView.Phase.PAGE && KnotHubPage.handles(engine.headers())
                ? knotHub : null;
    }

    /** The page of a server's controller while it is what is shown, else null. */
    @Nullable
    ControllerPage controller() {
        return controller;
    }

    /**
     * Makes the pages of the site shown, when it is one drawn as a program, and lets go of those of a site no longer
     * shown; called before each drawing of the page.
     */
    void settle() {
        settleController(engine.host());
        if (!SoukPage.handles(engine.headers())) {
            if (souk != null) {
                souk.close();
                souk = null;
            }
        } else {
            if (souk == null) {
                souk = new SoukPage(machine, engine);
            }
            souk.show(engine.url());
        }
        if (!KnotHubPage.handles(engine.headers())) {
            if (knotHub != null) {
                knotHub.close();
                knotHub = null;
            }
        } else {
            if (knotHub == null) {
                knotHub = new KnotHubPage(machine, engine);
            }
            knotHub.show(engine.url());
        }
    }

    private void settleController(final String urlHost) {
        if (!ControllerPage.handles(urlHost)) {
            if (controller != null) {
                controller.close();
                controller = null;
            }
            return;
        }
        if (controller == null || !controller.name().equalsIgnoreCase(urlHost)) {
            if (controller != null) {
                controller.close();
            }
            controller = new ControllerPage(machine, urlHost);
        }
    }
}
