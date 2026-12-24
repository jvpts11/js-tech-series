/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os.web;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.os.DesktopWindow;
import dev.jstech.computers.client.os.IDesktopApp;
import dev.jstech.computers.client.os.OsSkin;
import dev.jstech.computers.gui.layout.BrowserLayout;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.internet.web.PageLayout;
import dev.jstech.computers.operation.payload.network.BrowsePayload;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.core.text.GameText;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * A browser of the eras (computers/docs/design/internet.md), one engine under each browser's chrome: the address typed
 * and asked for through the computer it runs on, the page read and laid out at the window's width, its links followed
 * and its forms sent, back and forward through what was seen, and its own page drawn for why none came: a name nobody
 * answers to, a server that refuses or never answers, a certificate it cannot trust, which the player may go on past.
 */
public final class BrowserApp implements IDesktopApp {

    private final BrowserKind kind;
    /* The number the page asked for last was asked under; each has one of its own. */
    private int window;
    private final BrowserEngine engine;
    private final IHostAddress machine;
    private IBrowserChrome chrome;
    /* The page of a server's management controller, while the window shows one. */
    @Nullable
    private ControllerPage controller;
    /* OpenSouk's pages, while the window shows a site that answers as OpenSouk. */
    @Nullable
    private SoukPage souk;
    private String iconSet = "";
    private List<PageButton> pageButtons = List.of();
    private boolean focused = true;
    private int pressedControl;
    private int lastX;
    private int lastY;
    private int lastW;
    private int lastH;
    private int mouseX;
    private int mouseY;

    private static final int SCROLL_STEP = 22;
    private static final int CARET_MS = 530;
    /* Where the page's words start inside its box. */
    private static final int PAGE_LEFT = 6;
    private static final int PAGE_TOP = 5;
    private static final int PAGE_SIDES = 14;

    public BrowserApp(final IHostAddress host, final BrowserKind kind) {
        this.kind = kind;
        this.machine = host;
        this.chrome = BrowserChromes.of(kind.look(""));
        this.window = BrowserWindows.open(this::accept);
        this.engine = new BrowserEngine((method, url, body, headers, verify) -> {
            // A site slow to answer must not come in over the page asked for after it, so its number is let go.
            window = BrowserWindows.renew(window);
            PacketDistributor.sendToServer(new BrowsePayload.Fetch(host, window, method, url, body, headers, verify));
        }, kind.speaksHttps());
    }

    @Override
    public String title() {
        final String name = programName();
        final String pageTitle = pageTitle();
        return pageTitle.isEmpty() || engine.phase() != BrowserView.Phase.PAGE ? name
                : GameText.resolve(BrowserTexts.WINDOW_TITLE.with(pageTitle, name));
    }

    @Override
    public ResourceLocation iconId() {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, kind.program());
    }

    @Override
    public int defaultWidth() {
        return chrome.defaultWidth();
    }

    @Override
    public int defaultHeight() {
        return chrome.defaultHeight();
    }

    @Override
    public int minWidth() {
        return 260;
    }

    @Override
    public int minHeight() {
        return 160;
    }

    @Override
    public boolean drawsOwnFrame() {
        return chrome.look().ownFrame();
    }

    @Override
    public boolean ownFrameFills() {
        return true;
    }

    @Override
    public int frameControlAt(final int x, final int y) {
        final BrowserLayout.Button button = parts().buttonAt(x, y);
        if (button == null) {
            return DesktopWindow.BUTTON_NONE;
        }
        return switch (button) {
            case MINIMIZE -> DesktopWindow.BUTTON_MINIMIZE;
            case MAXIMIZE -> DesktopWindow.BUTTON_MAXIMIZE;
            case CLOSE -> DesktopWindow.BUTTON_CLOSE;
            default -> DesktopWindow.BUTTON_NONE;
        };
    }

    @Override
    public boolean frameDragAt(final int x, final int y) {
        final BrowserLayout.Parts parts = parts();
        return parts.title() != null && parts.title().contains(x, y) && parts.buttonAt(x, y) == null;
    }

    @Override
    public void frameState(final boolean isFocused, final int pressed) {
        this.focused = isFocused;
        this.pressedControl = pressed;
    }

    @Override
    public void applySkin(final OsSkin skin) {
        final String set = skin.iconSet();
        if (!set.equals(iconSet)) {
            iconSet = set;
            chrome = BrowserChromes.of(kind.look(set));
            engine.relay();
        }
    }

    @Override
    public void onClosed() {
        BrowserWindows.close(window);
        if (controller != null) {
            controller.close();
            controller = null;
        }
        if (souk != null) {
            souk.close();
            souk = null;
        }
    }

    /** OpenSouk's page the window shows, or null while it shows none, for the client tests. */
    @Nullable
    public SoukPage soukPage() {
        return soukShown() ? souk : null;
    }

    /** The server controller's page the window shows, or null while it shows none, for the client tests. */
    @Nullable
    public ControllerPage controllerPage() {
        return controller;
    }

    @Override
    public boolean takesTyping() {
        return engine.takesTyping() || soukShown() && souk.takesTyping();
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mx, final int my, final float partialTick) {
        lastX = x;
        lastY = y;
        lastW = width;
        lastH = height;
        mouseX = mx;
        mouseY = my;
        final BrowserLayout.Parts parts = parts(font);
        final BrowserLayout.Box box = parts.page().moved(x, y);
        final BrowserView view = view(box);
        // Only what this frame draws can be clicked: the buttons of an error page go with it.
        pageButtons = List.of();
        switch (engine.phase()) {
            case PAGE -> {
                final ControllerPage shown = controllerFor(engine.host());
                final SoukPage market = soukFor();
                if (shown != null) {
                    shown.draw(g, font, box);
                } else if (market != null) {
                    market.draw(g, font, box);
                } else {
                    drawPage(g, font, box);
                }
            }
            case REFUSED -> pageButtons = chrome.drawRefusal(g, font, box, view);
            case START -> pageButtons = chrome.drawStart(g, font, box, view);
            case LOADING -> g.fill(box.x(), box.y(), box.x() + box.width(), box.y() + box.height(),
                    chrome.style().ground());
        }
        chrome.drawChrome(g, font, x, y, parts, view);
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mx, final double my, final int button) {
        final int px = (int) Math.floor(mx) - lastX;
        final int py = (int) Math.floor(my) - lastY;
        final BrowserLayout.Parts parts = parts();
        if (parts.address().contains(px, py)) {
            engine.typeAddress();
            return;
        }
        final BrowserLayout.Button pressed = parts.buttonAt(px, py);
        if (pressed != null) {
            press(pressed);
            return;
        }
        if (parts.page().contains(px, py)) {
            clickPage((int) Math.floor(mx), (int) Math.floor(my), parts);
        }
    }

    @Override
    public boolean mouseScrolled(final double delta) {
        if (soukShown()) {
            return souk.scrolled(delta);
        }
        return engine.scrollBy(-(int) Math.round(delta * SCROLL_STEP), parts().page().height());
    }

    @Override
    public boolean charTyped(final char c) {
        if (soukShown() && !engine.typingAddress() && souk.takesTyping()) {
            return souk.typed(c);
        }
        return engine.typed(c);
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        if (soukShown() && !engine.typingAddress() && souk.takesTyping()) {
            return souk.keyPressed(key);
        }
        if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
            engine.entered();
            return true;
        }
        if (key == GLFW.GLFW_KEY_BACKSPACE) {
            return engine.erased();
        }
        if (key == GLFW.GLFW_KEY_ESCAPE) {
            return engine.escaped();
        }
        if (key == GLFW.GLFW_KEY_L && (modifiers & GLFW.GLFW_MOD_CONTROL) != 0) {
            engine.retypeAddress();
            return true;
        }
        return false;
    }

    /** A page came for this window: shown, or the browser's own page for why none came. */
    public void accept(final BrowsePayload payload) {
        engine.accept(payload);
    }

    /** What the browser shows and where it is, as its engine keeps it. */
    public BrowserEngine engine() {
        return engine;
    }

    private void press(final BrowserLayout.Button button) {
        switch (button) {
            case BACK -> engine.back();
            case FORWARD -> engine.forward();
            case RELOAD -> engine.reload();
            case STOP -> engine.stop();
            case HOME -> engine.go(BrowserEngine.HOME);
            case GO -> engine.entered();
            default -> {
            }
        }
    }

    private void clickPage(final int mx, final int my, final BrowserLayout.Parts parts) {
        if (engine.phase() == BrowserView.Phase.LOADING) {
            // A page on its way has nothing to click, whatever the one before it left on the glass.
            return;
        }
        if (engine.phase() != BrowserView.Phase.PAGE) {
            for (final PageButton button : pageButtons) {
                if (button.box().contains(mx, my)) {
                    engine.pageButton(button);
                    return;
                }
            }
            return;
        }
        if (controller != null && controller.click(mx, my)) {
            return;
        }
        if (soukShown()) {
            engine.pressed(null);
            souk.click(mx, my);
            return;
        }
        engine.pressed(pieceAt(parts.page().moved(lastX, lastY), mx, my));
    }

    /*
     * OpenSouk's pages for the page shown, made when the window first shows a site answering as OpenSouk, gone when
     * it shows another; null for a page that is not OpenSouk's.
     */
    @Nullable
    private SoukPage soukFor() {
        if (!SoukPage.handles(engine.headers())) {
            if (souk != null) {
                souk.close();
                souk = null;
            }
            return null;
        }
        if (souk == null) {
            souk = new SoukPage(machine, engine);
        }
        souk.show(engine.url());
        return souk;
    }

    /* Whether the window shows OpenSouk's pages now. */
    private boolean soukShown() {
        return souk != null && engine.phase() == BrowserView.Phase.PAGE && SoukPage.handles(engine.headers());
    }

    /* The title of the page shown: OpenSouk's own in the player's language, else the page's. */
    private String pageTitle() {
        return soukShown() ? souk.title() : engine.page().title();
    }

    /*
     * The page of the server controller at {@code urlHost}, made when the window first shows it, gone when it shows
     * another site; null for a page that is not a controller's.
     */
    @Nullable
    private ControllerPage controllerFor(final String urlHost) {
        if (!ControllerPage.handles(urlHost)) {
            if (controller != null) {
                controller.close();
                controller = null;
            }
            return null;
        }
        if (controller == null || !controller.name().equalsIgnoreCase(urlHost)) {
            if (controller != null) {
                controller.close();
            }
            controller = new ControllerPage(machine, urlHost);
        }
        return controller;
    }

    private void drawPage(final GuiGraphics g, final Font font, final BrowserLayout.Box box) {
        final PageRenderer renderer = new PageRenderer(font, chrome.style());
        final PageLayout.Laid laid = engine.laid(box.width() - PAGE_SIDES, renderer);
        renderer.draw(g, laid, box, engine.scroll(), engine.form(), Util.getMillis() / CARET_MS % 2 == 0);
    }

    private BrowserView view(final BrowserLayout.Box box) {
        final BrowserView.Phase phase = engine.phase();
        return new BrowserView(engine.shownAddress(), engine.typingAddress(),
                phase == BrowserView.Phase.PAGE ? pageTitle() : "", phase, engine.refusal(), engine.details(),
                engine.host(), engine.security(), engine.canGoBack(), engine.canGoForward(), status(box), focused,
                pressedControl, mouseX, mouseY);
    }

    /* The status line: the link under the cursor, what is asked for, or done. */
    private String status(final BrowserLayout.Box box) {
        if (engine.phase() == BrowserView.Phase.LOADING) {
            return GameText.resolve(BrowserTexts.CONNECTING.with(engine.host()));
        }
        if (engine.phase() == BrowserView.Phase.PAGE && box.contains(mouseX, mouseY)) {
            final String link = engine.linkOf(pieceAt(box, mouseX, mouseY));
            if (link != null) {
                return link;
            }
        }
        return GameText.resolve(BrowserTexts.DONE);
    }

    /* The part of the laid-out page at {@code (mx, my)} on the screen, the page drawn in {@code box}; null for none. */
    @Nullable
    private PageLayout.Piece pieceAt(final BrowserLayout.Box box, final int mx, final int my) {
        final PageRenderer renderer = new PageRenderer(Minecraft.getInstance().font, chrome.style());
        return engine.laid(box.width() - PAGE_SIDES, renderer).at(mx - box.x() - PAGE_LEFT,
                my - box.y() - PAGE_TOP + engine.scroll());
    }

    private BrowserLayout.Parts parts() {
        return BrowserLayout.of(chrome.look(), lastW, lastH, BrowserApp::measured);
    }

    private BrowserLayout.Parts parts(final Font font) {
        return BrowserLayout.of(chrome.look(), lastW, lastH, words -> font.width(BrowserTexts.label(words)));
    }

    private String programName() {
        final ProgramSpec spec = OsRegistry.getProgram(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
                kind.program()));
        return spec == null ? kind.program() : spec.displayName();
    }

    /* A label's width outside a frame, for a click: in the game's type, as the frame measured it when it drew. */
    private static int measured(final String words) {
        return Minecraft.getInstance().font.width(BrowserTexts.label(words));
    }
}
