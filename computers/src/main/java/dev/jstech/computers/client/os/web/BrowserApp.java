/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os.web;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.os.ActiveDesktop;
import dev.jstech.computers.client.os.CodeFileReplies;
import dev.jstech.computers.client.os.DesktopWindow;
import dev.jstech.computers.client.os.FileDialog;
import dev.jstech.computers.client.os.IDesktopApp;
import dev.jstech.computers.client.os.KnotHubPage;
import dev.jstech.computers.client.os.MenuStrip;
import dev.jstech.computers.client.os.OsSkin;
import dev.jstech.computers.client.os.PrintDialog;
import dev.jstech.computers.client.os.TitleBand;
import dev.jstech.computers.gui.layout.BrowserLayout;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.internet.web.PageLayout;
import dev.jstech.computers.internet.web.PageWords;
import dev.jstech.computers.internet.web.WebInline;
import dev.jstech.computers.operation.payload.SaveFilePayload;
import dev.jstech.computers.operation.payload.network.BrowsePayload;
import dev.jstech.computers.operation.payload.network.BrowsePicturePayload;
import dev.jstech.computers.os.KeptFields;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.PointerShape;
import dev.jstech.core.client.gui.component.ScrollGrips;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.client.gui.component.TypedText;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.client.gui.logic.TextEditState;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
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
 * Its window is the desktop's, like any other program's; the browsers of the later desktops keep their tabs on its
 * title bar.
 */
public final class BrowserApp implements IDesktopApp {

    private final BrowserKind kind;
    private final IHostAddress machine;
    private final List<BrowserTab> tabs = new ArrayList<>();
    private final BrowserBookmarks bookmarks;
    private final FileDialog files;
    private final PrintDialog printer;
    /* The menu that is down, of the bar, of the dots or of the page. */
    private final ContextMenu list = new ContextMenu(MENU_W, MENU_ROW);
    /* What is typed in the search box beside the address, for the browser that has one. */
    private final TypedText search = new TypedText(BrowsePayload.MOST_URL);
    private boolean searching;
    private int current;
    private IBrowserChrome chrome;
    @Nullable
    private OsSkin skin;
    private String iconSet = "";
    private boolean autopilot;
    private List<PageButton> pageButtons = List.of();
    /* The room on the window's title bar, from the content's corner, as it was last drawn. */
    private BrowserLayout.Title title;
    private int lastX;
    private int lastY;
    private int lastW;
    private int lastH;
    private int mouseX;
    private int mouseY;

    /** The most tabs a window holds. */
    private static final int MOST_TABS = 16;
    private static final int SCROLL_STEP = 22;
    /* A page's scroll bar: how wide it is, how far in from the edge the window is resized by, and its least thumb. */
    private static final int BAR_W = 5;
    private static final int BAR_IN = 2;
    private static final int LEAST_THUMB = 12;
    private static final int MENU_W = 90;
    private static final int MENU_ROW = 11;
    /* The bar of a page on its way: its height, how long it takes over half of what is left, and its words' band. */
    private static final int WAIT_BAR_H = 2;
    private static final int WAIT_HALF_MS = 900;
    private static final int WAIT_SAID_H = 12;
    private static final int LEFT = 0;
    private static final int RIGHT = 1;
    private static final int MIDDLE = 2;

    public BrowserApp(final IHostAddress host, final BrowserKind kind) {
        this.kind = kind;
        this.machine = host;
        this.chrome = BrowserChromes.of(kind.look(""));
        this.title = BrowserLayout.Title.across(chrome.look(), 0);
        this.tabs.add(new BrowserTab(host, kind));
        this.bookmarks = new BrowserBookmarks(host, kind);
        this.files = new FileDialog(host, this);
        this.printer = new PrintDialog(host, this);
        this.bookmarks.ask();
    }

    @Override
    public String title() {
        final String pageTitle = tab().title();
        return pageTitle.isEmpty() ? programName()
                : GameText.resolve(BrowserTexts.WINDOW_TITLE.with(pageTitle, programName()));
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
    public boolean fillsWindow() {
        return true;
    }

    @Override
    public int titleRoom() {
        return chrome.look().titleRoom();
    }

    @Override
    public void applySkin(final OsSkin desktop) {
        this.skin = desktop;
        final String set = desktop.iconSet();
        final boolean helped = ActiveDesktop.hasAutopilot();
        if (!set.equals(iconSet) || helped != autopilot) {
            iconSet = set;
            autopilot = helped;
            // Autopilot's button is only where Autopilot is.
            final BrowserLayout.Look look = kind.look(set);
            chrome = BrowserChromes.of(look == BrowserLayout.Look.LEDGE_AUTOPILOT && !helped
                    ? BrowserLayout.Look.LEDGE : look);
            tabs.forEach(tab -> tab.engine().relay());
        }
    }

    @Override
    public void onClosed() {
        tabs.forEach(BrowserTab::close);
        bookmarks.close();
        files.close();
        printer.close();
    }

    /** The pages its tabs are on and how far down each is read; what is written in a form there is left out. */
    @Override
    public String saveState() {
        final KeptFields kept = new KeptFields().put("tabs", tabs.size()).put("tab", current);
        for (int i = 0; i < tabs.size(); i++) {
            kept.put(named("address", i), tabs.get(i).engine().shownAt())
                    .put(named("down", i), tabs.get(i).engine().scroll());
        }
        return kept.write();
    }

    @Override
    public void restoreState(final String state) {
        final KeptFields kept = KeptFields.read(state);
        if (!kept.has("address")) {
            return;
        }
        final int open = tabbed() ? Math.max(1, Math.min(MOST_TABS, kept.number("tabs", 1))) : 1;
        while (tabs.size() > open) {
            tabs.removeLast().close();
        }
        while (tabs.size() < open) {
            tabs.add(new BrowserTab(machine, kind));
        }
        for (int i = 0; i < open; i++) {
            final String at = kept.get(named("address", i));
            final BrowserEngine engine = tabs.get(i).engine();
            if (!at.isEmpty() && !(BrowserEngine.HOME.equals(at) && BrowserEngine.HOME.equals(engine.shownAt()))) {
                engine.comeBack(at, kept.number(named("down", i), 0));
            }
        }
        current = Math.max(0, Math.min(open - 1, kept.number("tab", 0)));
    }

    @Override
    public boolean followState(final String state) {
        restoreState(state);
        return true;
    }

    /** OpenSouk's page the window shows, or null while it shows none, for the client tests. */
    @Nullable
    public SoukPage soukPage() {
        return tab().souk();
    }

    /** The KnotHub's page the window shows, or null while it shows none, for the client tests. */
    @Nullable
    public KnotHubPage knotHubPage() {
        return tab().hub();
    }

    /** The server controller's page the window shows, or null while it shows none, for the client tests. */
    @Nullable
    public ControllerPage controllerPage() {
        return tab().controller();
    }

    @Override
    public boolean takesTyping() {
        return searching || tab().takesTyping();
    }

    /** Its menus, where the desktop keeps every program's at the top of the screen. */
    @Override
    public List<MenuStrip.Menu> barMenus() {
        return chrome.menus().stream().map(menu -> new MenuStrip.Menu(menu.words(), () -> BrowserMenus.of(this, menu)))
                .toList();
    }

    /** The tabs, or the toolbar of the browser that keeps it there, on the window's title bar. */
    @Override
    public void drawTitle(final GuiGraphics g, final Font font, final TitleBand band, final int mx, final int my) {
        lastX = band.contentX();
        lastY = band.contentY();
        lastW = band.width() - 2 * (band.contentX() - band.x());
        mouseX = mx;
        mouseY = my;
        title = new BrowserLayout.Title(band.from() - lastX, band.end() - lastX, lastY - band.y());
        final BrowserLayout.Parts parts = parts(font);
        chrome.drawTitle(g, font, lastX, lastY, parts, view(parts.page().moved(lastX, lastY)));
    }

    /** Whether a press there is on a tab, a button or the address, rather than on the bar itself. */
    @Override
    public boolean onTitleBar(final double mx, final double my) {
        return parts().onTitle((int) Math.floor(mx) - lastX, (int) Math.floor(my) - lastY);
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
        final BrowserTab tab = tab();
        tab.send();
        tab.settle();
        final BrowserLayout.Parts parts = parts(font);
        final BrowserLayout.Box box = parts.page().moved(x, y);
        final BrowserView view = view(box);
        // Only what this frame draws can be clicked: the buttons of an error page go with it.
        pageButtons = List.of();
        switch (tab.engine().phase()) {
            case PAGE -> {
                if (tab.controller() != null) {
                    tab.controller().draw(g, font, box);
                } else if (tab.souk() != null) {
                    tab.souk().draw(g, font, box);
                } else if (tab.hub() != null) {
                    tab.hub().draw(g, font, box.x(), box.y(), box.width(), box.height(), mx, my);
                } else {
                    drawPage(g, font, box);
                }
            }
            case REFUSED -> pageButtons = chrome.drawRefusal(g, font, box, view);
            case START -> pageButtons = chrome.drawStart(g, font, box, view);
            case LOADING -> drawWait(g, font, box, parts.status() == null);
        }
        chrome.drawChrome(g, font, x, y, parts, view);
        shapePointer(parts, box);
    }

    @Override
    public boolean modalActive() {
        return list.isOpen();
    }

    @Override
    public void renderModal(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                            final int height, final int mx, final int my) {
        if (skin != null) {
            list.render(g, new UiContext(skin, font, mx, my, 0F));
        }
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mx, final double my, final int button) {
        if (list.isOpen()) {
            list.mouseClicked(mx, my, button);
            return;
        }
        final int px = (int) Math.floor(mx) - lastX;
        final int py = (int) Math.floor(my) - lastY;
        final BrowserLayout.Parts parts = parts();
        searching = false;
        if (pressedTabs(parts, px, py, button)) {
            return;
        }
        if (parts.address().contains(px, py)) {
            engine().clickAddress();
            return;
        }
        if (button == LEFT && pressedBars(parts, px, py)) {
            return;
        }
        if (parts.page().contains(px, py)) {
            pressedPage(mx, my, button, parts);
        }
    }

    @Override
    public void mouseDragged(final DesktopWindow window, final double mx, final double my, final int button) {
        if (tab().hub() != null) {
            tab().hub().drag(mx, my, button);
        }
    }

    @Override
    public void mouseReleased(final DesktopWindow window, final double mx, final double my, final int button) {
        if (tab().hub() != null) {
            tab().hub().release(mx, my, button);
        }
    }

    @Override
    public boolean mouseScrolled(final double delta) {
        if (list.isOpen()) {
            return list.mouseScrolled(mouseX, mouseY, delta);
        }
        if (tab().souk() != null) {
            return tab().souk().scrolled(delta);
        }
        if (tab().hub() != null) {
            return tab().hub().scrolled(delta);
        }
        return engine().scrollBy(-(int) Math.round(delta * SCROLL_STEP), parts().page().height());
    }

    @Override
    public boolean charTyped(final char c) {
        if (searching) {
            return search.type(c);
        }
        if (!engine().typingAddress()) {
            if (tab().souk() != null && tab().souk().takesTyping()) {
                return tab().souk().typed(c);
            }
            if (tab().hub() != null && tab().hub().takesTyping()) {
                return tab().hub().charTyped(c);
            }
        }
        return engine().typed(c);
    }

    @Override
    public boolean wantsEscape() {
        return list.isOpen();
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        if (list.isOpen()) {
            return list.keyPressed(key, scanCode, modifiers);
        }
        if (shortcut(key, modifiers)) {
            return true;
        }
        final boolean enter = key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER;
        if (searching) {
            if (enter) {
                searching = false;
                engine().search(search.text());
                return true;
            }
            if (key == GLFW.GLFW_KEY_ESCAPE) {
                searching = false;
                return true;
            }
            return search.press(key, modifiers);
        }
        if (!engine().typingAddress()) {
            if (tab().souk() != null && tab().souk().takesTyping()) {
                return tab().souk().keyPressed(key, modifiers);
            }
            if (tab().hub() != null && tab().hub().takesTyping()) {
                return tab().hub().keyPressed(key, scanCode, modifiers);
            }
        }
        if (enter) {
            engine().entered();
            return true;
        }
        if (key == GLFW.GLFW_KEY_ESCAPE) {
            if (engine().phase() == BrowserView.Phase.LOADING) {
                engine().stop();
                return true;
            }
            return engine().escaped();
        }
        final TextEditState line = typedLine();
        if (line == null) {
            return false;
        }
        final TypedText typed = new TypedText(line);
        return hidden() ? typed.pressHidden(key, modifiers) : typed.press(key, modifiers);
    }

    /** A page came for the tab in front, as one the server sent does, for the client tests. */
    public void accept(final BrowsePayload payload) {
        tab().accept(payload);
    }

    /** A picture came for the page of the tab in front, for the client tests. */
    public void accept(final BrowsePicturePayload payload) {
        tab().accept(payload);
    }

    /** The pictures of the page shown, for the client tests. */
    public PagePictures pictures() {
        return tab().pictures();
    }

    /** What the tab in front shows and where it is, as its engine keeps it. */
    public BrowserEngine engine() {
        return tab().engine();
    }

    /** How many tabs are open, and which is in front, for the client tests. */
    public int[] tabsOpen() {
        return new int[] {tabs.size(), current};
    }

    // what its menus and its buttons do

    boolean tabbed() {
        return chrome.look().tabbed();
    }

    /** Whether a page is shown, and not the start page, one on its way or one that did not come. */
    boolean onPage() {
        return engine().phase() == BrowserView.Phase.PAGE;
    }

    BrowserBookmarks bookmarks() {
        return bookmarks;
    }

    String programName() {
        final ProgramSpec spec = spec();
        return spec == null ? kind.program() : spec.displayName();
    }

    /** The line being typed in, the search box's, the address's or a field's of the page; null while none is. */
    @Nullable
    TextEditState typedLine() {
        return engine().typingAddress() ? engine().address() : engine().form().line();
    }

    /** Opens another tab, on {@code url} or on the start page, and brings it to the front. */
    void newTab(final String url) {
        if (!tabbed()) {
            newWindow(url);
            return;
        }
        if (tabs.size() >= MOST_TABS) {
            return;
        }
        tabs.add(current + 1, new BrowserTab(machine, kind));
        current++;
        if (!url.isEmpty()) {
            engine().go(url);
        }
    }

    /** Opens another window of the same browser, on {@code url} or on the start page. */
    void newWindow(final String url) {
        final BrowserApp other = new BrowserApp(machine, kind);
        if (!url.isEmpty()) {
            other.engine().go(url);
        }
        ActiveDesktop.openApp(JsComputers.MODID + ":" + kind.program(), other);
    }

    /** Closes the tab in front, and the window with its last one. */
    void closeTab() {
        closeTab(current);
    }

    void closeWindow() {
        ActiveDesktop.closeWindowFor(this);
    }

    /** Asks where to keep the page and writes it there as its server wrote it. */
    void savePage() {
        final String written = engine().source();
        if (!onPage() || written.isEmpty()) {
            return;
        }
        if (written.length() > SaveFilePayload.MAX_CONTENT) {
            ActiveDesktop.tell(programName(), GameText.resolve(BrowserMenuTexts.TOO_LONG.with(written.length(),
                    SaveFilePayload.MAX_CONTENT)));
            return;
        }
        files.saveAs(BrowserMenuTexts.SAVE_TITLE.text(), ActiveDesktop.homeOf(machine), fileName(),
                List.of(FileDialog.Filter.of(BrowserMenuTexts.HTML, "html"), FileDialog.Filter.ALL), target -> {
                    if (target != null && !target.isEmpty()) {
                        CodeFileReplies.expectSavedUnheard();
                        PacketDistributor.sendToServer(new SaveFilePayload(machine, target, written));
                    }
                });
    }

    /** What the page says, to a printer, by way of the system's Print window. */
    void printPage() {
        if (onPage()) {
            printer.show(PrintDialog.Document.text(tab().title().isEmpty() ? engine().url() : tab().title(),
                    programName(), PageWords.of(engine().page())));
        }
    }

    /** Shows how the page is written, in a tab or a window of its own. */
    void showSource() {
        if (onPage() && !engine().url().startsWith(BrowserEngine.SOURCE)) {
            newTab(BrowserEngine.SOURCE + engine().url());
        }
    }

    /** Keeps the page among the bookmarks, or takes it out when it is one of them. */
    void bookmark() {
        if (onPage()) {
            bookmarks.turn(tab().title(), engine().url());
        }
    }

    /** Says how safe the page shown is. */
    void security() {
        final TextKey words = !onPage() ? BrowserMenuTexts.NO_PAGE : switch (engine().security()) {
            case SECURE -> BrowserMenuTexts.SECURE;
            case NOT_SECURE -> BrowserMenuTexts.UNTRUSTED;
            case PLAIN -> BrowserMenuTexts.PLAIN;
        };
        ActiveDesktop.tell(programName(), GameText.resolve(words.with(engine().host())));
    }

    void help() {
        ActiveDesktop.openProgramById("help_viewer");
    }

    void about() {
        final ProgramSpec spec = spec();
        ActiveDesktop.tell(GameText.resolve(BrowserMenuTexts.ABOUT.with(programName())),
                spec == null ? programName() : GameText.resolve(TextKey.of(spec.descriptionKey(),
                        spec.description())));
    }

    void copy(final String words) {
        Minecraft.getInstance().keyboardHandler.setClipboard(words);
    }

    void copySelected() {
        typed(GLFW.GLFW_KEY_C);
    }

    void cut() {
        typed(GLFW.GLFW_KEY_X);
    }

    void paste() {
        typed(GLFW.GLFW_KEY_V);
    }

    private BrowserTab tab() {
        return tabs.get(current);
    }

    /* Presses Ctrl and that key in the line being typed in, as Edit's entries do. */
    private void typed(final int key) {
        final TextEditState line = typedLine();
        if (line != null) {
            new TypedText(line).press(key, GLFW.GLFW_MOD_CONTROL);
        }
    }

    private boolean hidden() {
        final WebInline.Field field = engine().form().typing();
        return !engine().typingAddress() && field != null && field.kind() == WebInline.Field.Kind.PASSWORD;
    }

    private void closeTab(final int at) {
        if (tabs.size() == 1) {
            closeWindow();
            return;
        }
        tabs.remove(at).close();
        if (current > at || current >= tabs.size()) {
            current--;
        }
    }

    /* The keys every browser answers to whatever has the typing. */
    private boolean shortcut(final int key, final int modifiers) {
        final boolean held = (modifiers & GLFW.GLFW_MOD_CONTROL) != 0;
        if ((modifiers & GLFW.GLFW_MOD_ALT) != 0) {
            switch (key) {
                case GLFW.GLFW_KEY_LEFT -> engine().back();
                case GLFW.GLFW_KEY_RIGHT -> engine().forward();
                case GLFW.GLFW_KEY_HOME -> engine().go(BrowserEngine.HOME);
                default -> {
                    return false;
                }
            }
            return true;
        }
        if (!held) {
            switch (key) {
                case GLFW.GLFW_KEY_F1 -> help();
                case GLFW.GLFW_KEY_F5 -> reload();
                default -> {
                    return false;
                }
            }
            return true;
        }
        switch (key) {
            case GLFW.GLFW_KEY_T -> newTab("");
            case GLFW.GLFW_KEY_N -> newWindow("");
            case GLFW.GLFW_KEY_W -> closeTab();
            case GLFW.GLFW_KEY_TAB -> current = Math.floorMod(current
                    + ((modifiers & GLFW.GLFW_MOD_SHIFT) != 0 ? -1 : 1), tabs.size());
            case GLFW.GLFW_KEY_L -> {
                searching = false;
                engine().typeAddress();
                engine().selectAddress();
            }
            case GLFW.GLFW_KEY_R -> reload();
            case GLFW.GLFW_KEY_S -> savePage();
            case GLFW.GLFW_KEY_P -> printPage();
            case GLFW.GLFW_KEY_U -> showSource();
            case GLFW.GLFW_KEY_D -> bookmark();
            default -> {
                return false;
            }
        }
        return true;
    }

    private void reload() {
        if (engine().phase() != BrowserView.Phase.START) {
            engine().reload();
        }
    }

    /* A press on the tabs: one brought to the front, or closed by its cross or the middle button, or another opened. */
    private boolean pressedTabs(final BrowserLayout.Parts parts, final int px, final int py, final int button) {
        if (parts.another() != null && parts.another().contains(px, py)) {
            if (button == LEFT) {
                newTab("");
            }
            return true;
        }
        final int at = parts.tabAt(px, py);
        if (at < 0 || at >= tabs.size()) {
            return false;
        }
        if (button == MIDDLE || button == LEFT && parts.tabs().get(at).cross().contains(px, py)) {
            closeTab(at);
        } else if (button == LEFT) {
            current = at;
        }
        return true;
    }

    private boolean pressedBars(final BrowserLayout.Parts parts, final int px, final int py) {
        final Font font = Minecraft.getInstance().font;
        if (parts.menu() != null && parts.menu().contains(px, py)) {
            for (int i = 0; i < chrome.menus().size(); i++) {
                final BrowserLayout.Box box = ChromeKit.menuBox(font, chrome.menus(), i);
                if (box.contains(px, py)) {
                    drop(BrowserMenus.of(this, chrome.menus().get(i)), lastX + box.x(), lastY + box.height());
                }
            }
            return true;
        }
        final BrowserLayout.Button pressed = parts.buttonAt(px, py);
        if (pressed == null) {
            return false;
        }
        final BrowserLayout.Box box = parts.buttons().get(pressed);
        switch (pressed) {
            case BACK -> engine().back();
            case FORWARD -> engine().forward();
            case RELOAD -> reload();
            case STOP -> engine().stop();
            case HOME -> engine().go(BrowserEngine.HOME);
            case GO -> engine().goOrSearch(engine().address().edit());
            case SEARCH -> {
                // Beside the address of the browser that has it there it is a box; on the others, a button.
                if (chrome.look() == BrowserLayout.Look.FIREFERRET_CLASSIC) {
                    engine().escaped();
                    searching = true;
                } else {
                    engine().search("");
                }
            }
            case MENU -> drop(BrowserMenus.dots(this), lastX + box.x(), lastY + box.y() + box.height());
            case AUTOPILOT -> ActiveDesktop.toggleAutopilot();
            case OPEN -> engine().retypeAddress();
            case SAVE -> savePage();
            case CLONE -> newWindow(onPage() ? engine().url() : "");
            case CLOSE -> closeWindow();
            case PRINT -> printPage();
            case SECURITY -> security();
            case BOOKMARK -> bookmark();
        }
        return true;
    }

    private void pressedPage(final double mx, final double my, final int button, final BrowserLayout.Parts parts) {
        final BrowserTab tab = tab();
        final BrowserEngine engine = tab.engine();
        if (tab.hub() != null) {
            engine.pressed(null);
            tab.hub().click(mx, my, button);
            return;
        }
        final int x = (int) Math.floor(mx);
        final int y = (int) Math.floor(my);
        if (engine.phase() == BrowserView.Phase.LOADING) {
            // A page on its way has nothing to click, whatever the one before it left on the glass.
            return;
        }
        final boolean plain = tab.souk() == null && tab.controller() == null
                && engine.phase() == BrowserView.Phase.PAGE;
        final String link = plain ? engine.linkOf(pieceAt(parts.page().moved(lastX, lastY), x, y)) : null;
        if (button == RIGHT) {
            drop(BrowserMenus.onPage(this, link), x, y);
            return;
        }
        if (button == MIDDLE) {
            if (link != null) {
                newTab(link);
            }
            return;
        }
        if (engine.phase() != BrowserView.Phase.PAGE) {
            for (final PageButton one : pageButtons) {
                if (one.box().contains(x, y)) {
                    engine.pageButton(one);
                    return;
                }
            }
            engine.escaped();
            return;
        }
        if (tab.controller() != null && tab.controller().click(x, y)) {
            return;
        }
        if (tab.souk() != null) {
            engine.pressed(null);
            tab.souk().click(x, y);
            return;
        }
        engine.pressed(pieceAt(parts.page().moved(lastX, lastY), x, y));
    }

    private void drop(final List<ContextMenu.Item> items, final int x, final int y) {
        ActiveDesktop.dropMenu(list, items, x, y);
    }

    private void drawPage(final GuiGraphics g, final Font font, final BrowserLayout.Box box) {
        final BrowserEngine engine = engine();
        final PageRenderer renderer = new PageRenderer(font, chrome.style(), tab().pictures());
        g.fill(box.x(), box.y(), box.x() + box.width(), box.y() + box.height(), chrome.style().ground());
        final BrowserLayout.Box sheet = sheet(box);
        renderer.draw(g, laid(sheet, renderer), sheet, engine.dressed(), engine.scroll(), engine.form(),
                TypedText.blinks());
        drawBar(g, box);
    }

    /* The page's scroll bar down the right edge, when there is more of the page than the window shows. */
    private void drawBar(final GuiGraphics g, final BrowserLayout.Box box) {
        final BrowserEngine engine = engine();
        final int most = engine.mostScroll(box.height());
        if (most <= 0 || skin == null) {
            return;
        }
        final int x = box.x() + box.width() - BAR_W - BAR_IN;
        final int tall = box.height() - 2;
        final int thumb = Math.max(LEAST_THUMB, tall * box.height() / (box.height() + most));
        final int top = box.y() + 1 + (tall - thumb) * Math.min(engine.scroll(), most) / most;
        skin.scrollThumb(g, x, top, BAR_W, thumb);
        ScrollGrips.upright(g, x, box.y() + 1, BAR_W, tall, top, thumb, most,
                at -> engine.scrollTo(at, box.height()));
    }

    /* What of the page's place the page itself is laid in: all but the scroll bar's strip. */
    private static BrowserLayout.Box sheet(final BrowserLayout.Box box) {
        return new BrowserLayout.Box(box.x(), box.y(), Math.max(1, box.width() - BAR_W - BAR_IN), box.height());
    }

    /* The page laid out in {@code box}: to its edges when it has a look of its own, else with some room round it. */
    private PageLayout.Laid laid(final BrowserLayout.Box box, final PageRenderer renderer) {
        return engine().laid(box.width() - (engine().dressed() ? 0 : PageRenderer.SIDES), renderer);
    }

    private BrowserView view(final BrowserLayout.Box box) {
        final BrowserEngine engine = engine();
        final BrowserView.Phase phase = engine.phase();
        // An address with no host to be found in it is named whole by the page that says it was not found.
        final String asked = phase == BrowserView.Phase.REFUSED && engine.host().isEmpty() ? engine.url()
                : engine.host();
        return new BrowserView(engine.shownAddress(), new TypedText(engine.address()),
                engine.typingAddress() && !searching, tab().title(), phase, engine.refusal(), engine.details(), asked,
                engine.security(), engine.canGoBack(), engine.canGoForward(),
                onPage() && bookmarks.has(engine.url()), status(box), search, searching,
                tabs.stream().map(BrowserApp::called).toList(), current, mouseX - lastX, mouseY - lastY,
                phase == BrowserView.Phase.START ? engine.sites(System.currentTimeMillis()) : List.of());
    }

    /* What a tab is called: its page's title, the host of a page with none or on its way, or a new tab. */
    private static String called(final BrowserTab tab) {
        final String page = tab.title();
        return !page.isEmpty() ? page : tab.engine().host().isEmpty() ? GameText.resolve(BrowserTexts.NEW_TAB)
                : tab.engine().host();
    }

    /*
     * The page's place while the one asked for is on its way. A browser with a status line says there what it waits
     * for; the newer ones have none, so they run a thin bar along the top of the page and say it in its corner. The bar
     * slows down as it nears the end and never gets there by itself: how long a page takes is not known beforehand.
     */
    private void drawWait(final GuiGraphics g, final Font font, final BrowserLayout.Box box, final boolean bar) {
        final PageStyle style = chrome.style();
        g.fill(box.x(), box.y(), box.x() + box.width(), box.y() + box.height(), style.ground());
        if (!bar) {
            return;
        }
        final double done = 1.0 - Math.pow(0.5, (double) (Util.getMillis() - tab().waitingSince()) / WAIT_HALF_MS);
        g.fill(box.x(), box.y(), box.x() + (int) (box.width() * done), box.y() + WAIT_BAR_H, style.link());
        final String said = status(box);
        final int bottom = box.y() + box.height();
        final int right = box.x() + Math.min(box.width(), font.width(said) + 8);
        g.fill(box.x(), bottom - WAIT_SAID_H, right, bottom, style.header());
        g.fill(box.x(), bottom - WAIT_SAID_H, right, bottom - WAIT_SAID_H + 1, style.rule());
        Draw.text(g, font, Texts.clip(font, said, box.width() - 8), box.x() + 4, bottom - WAIT_SAID_H + 3, style.dim());
    }

    /* The status line: the link under the cursor, what is asked for, or done. */
    private String status(final BrowserLayout.Box box) {
        if (engine().phase() == BrowserView.Phase.LOADING) {
            return GameText.resolve(BrowserTexts.CONNECTING.with(engine().host()));
        }
        final String link = linkUnder(box);
        return link != null ? link : GameText.resolve(BrowserTexts.DONE);
    }

    @Nullable
    private String linkUnder(final BrowserLayout.Box box) {
        return engine().phase() == BrowserView.Phase.PAGE && tab().souk() == null && tab().hub() == null
                && tab().controller() == null && box.contains(mouseX, mouseY)
                ? engine().linkOf(pieceAt(box, mouseX, mouseY)) : null;
    }

    /* The pointer over the window: a hand on a link or a button of the browser's own page, a bar in the address. */
    private void shapePointer(final BrowserLayout.Parts parts, final BrowserLayout.Box box) {
        if (parts.address().contains(mouseX - lastX, mouseY - lastY)) {
            PointerShape.ask(PointerShape.TEXT);
        } else if (linkUnder(box) != null
                || pageButtons.stream().anyMatch(one -> one.box().contains(mouseX, mouseY))) {
            PointerShape.ask(PointerShape.LINK);
        }
    }

    /* The part of the laid-out page at {@code (mx, my)} on the screen, the page drawn in {@code box}; null for none. */
    @Nullable
    private PageLayout.Piece pieceAt(final BrowserLayout.Box box, final int mx, final int my) {
        final PageRenderer renderer = new PageRenderer(Minecraft.getInstance().font, chrome.style(),
                tab().pictures());
        final boolean dressed = engine().dressed();
        return laid(sheet(box), renderer).at(mx - box.x() - (dressed ? 0 : PageRenderer.LEFT),
                my - box.y() - (dressed ? 0 : PageRenderer.TOP) + engine().scroll());
    }

    /* A name for the page's file: its title in letters a file may have, or the host's. */
    private String fileName() {
        final String plain = (tab().title().isEmpty() ? engine().host() : tab().title())
                .replaceAll("[^\\p{L}\\p{N} ._-]", "").strip();
        return (plain.isEmpty() ? "page" : plain.substring(0, Math.min(40, plain.length()))) + ".html";
    }

    private BrowserLayout.Parts parts() {
        return parts(Minecraft.getInstance().font);
    }

    private BrowserLayout.Parts parts(final Font font) {
        return BrowserLayout.of(chrome.look(), lastW, lastH, words -> font.width(BrowserTexts.label(words)), title,
                tabs.size());
    }

    @Nullable
    private ProgramSpec spec() {
        return OsRegistry.getProgram(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, kind.program()));
    }

    /* The name a tab's field is kept under: the first's as it always was, the others' with their number. */
    private static String named(final String field, final int at) {
        return at == 0 ? field : field + at;
    }
}
