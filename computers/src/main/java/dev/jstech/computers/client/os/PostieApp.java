/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.os.web.BrowserWindows;
import dev.jstech.computers.gui.layout.PostieLayout;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.internet.HttpReasons;
import dev.jstech.computers.internet.HttpRefusal;
import dev.jstech.computers.internet.HttpUrl;
import dev.jstech.computers.operation.payload.network.BrowsePayload;
import dev.jstech.computers.os.KeptFields;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.ScrollBar;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * Postie, the API explorer (computers/docs/design/internet.md): a request made by hand, its method, its address, its
 * headers, its body and its token, sent through the computer's own network as a browser's are, and the answer read
 * apart: its status, how long it took and how big it was, its body laid out, its headers and its cookies. Every
 * request sent is kept in the collection down the left, which a click sends again.
 */
@TextHolder
@PaletteHolder
public final class PostieApp implements IDesktopApp {

    private final IHostAddress host;
    private final int window;
    private final StringBuilder url = new StringBuilder();
    private final StringBuilder[] keys = new StringBuilder[PostieLayout.PANE_ROWS];
    private final StringBuilder[] values = new StringBuilder[PostieLayout.PANE_ROWS];
    private final StringBuilder body = new StringBuilder();
    private final StringBuilder token = new StringBuilder();
    private final List<Saved> collection = new ArrayList<>();
    /* The field whose whole text Ctrl+A selected, for what is typed or pasted next to take its place. */
    private final LineSelection selection = new LineSelection();
    private OsSkin skin = OsSkin.fallback();
    private int method;
    private int tab = HEADERS;
    private int answerTab;
    private int focus = URL;
    private int scroll;
    private boolean sending;
    @Nullable
    private BrowsePayload answer;
    private int lastX;
    private int lastY;
    private int lastW;
    private int lastH;

    static final TextKey COLLECTIONS = TextKey.of("jsc.postie.collections", "Collections");
    static final TextKey SEND = TextKey.of("jsc.postie.send", "Send");
    static final TextKey PARAMS = TextKey.of("jsc.postie.params", "Params");
    static final TextKey HEADERS_TAB = TextKey.of("jsc.postie.headers", "Headers (%s)");
    static final TextKey BODY = TextKey.of("jsc.postie.body", "Body");
    static final TextKey AUTH = TextKey.of("jsc.postie.auth", "Auth");
    static final TextKey COOKIES = TextKey.of("jsc.postie.cookies", "Cookies");
    static final TextKey RESPONSE = TextKey.of("jsc.postie.response", "Response");
    static final TextKey KEY = TextKey.of("jsc.postie.key", "Key");
    static final TextKey VALUE = TextKey.of("jsc.postie.value", "Value");
    static final TextKey TOKEN = TextKey.of("jsc.postie.token", "Bearer token");
    static final TextKey FIGURES = TextKey.of("jsc.postie.figures", "%s ms   %s B   from %s%s");
    static final TextKey OVER_HTTPS = TextKey.of("jsc.postie.over_https", " over HTTPS");
    static final TextKey SENDING = TextKey.of("jsc.postie.sending", "Sending...");
    static final TextKey NOTHING_YET = TextKey.of("jsc.postie.nothing_yet",
            "Type an address and press Send to see what the server answers.");
    static final TextKey NO_ANSWER = TextKey.of("jsc.postie.no_answer", "No answer: %s");
    static final TextKey NONE = TextKey.of("jsc.postie.none", "None.");

    /* Which field takes the typing: none, the address, a header's key or value, the body, the token. */
    private static final int NO_FOCUS = -1;
    private static final int URL = 0;
    private static final int KEY_FOCUS = 1;
    private static final int VALUE_FOCUS = KEY_FOCUS + PostieLayout.PANE_ROWS;
    private static final int BODY_FOCUS = VALUE_FOCUS + PostieLayout.PANE_ROWS;
    private static final int TOKEN_FOCUS = BODY_FOCUS + 1;
    /* The request's tabs and the answer's. */
    private static final int PARAMS_TAB = 0;
    private static final int HEADERS = 1;
    private static final int BODY_TAB = 2;
    private static final int AUTH_TAB = 3;
    private static final int ANSWER_BODY = 0;
    private static final int ANSWER_HEADERS = 1;
    private static final int ANSWER_COOKIES = 2;
    private static final String[] METHODS = {"GET", "POST", "PUT", "PATCH", "DELETE", "HEAD", "OPTIONS"};
    private static final int MOST_TEXT = 512;
    private static final int MS_A_TICK = 50;
    private static final int TAB_PAD = 10;
    /* Where a kept request's path starts in the collection, past its method, and the room left at the panel's edge. */
    private static final int PATH_X = 36;
    private static final int PATH_MARGIN = 8;
    /* The room either side of what the answer's box says before any answer came. */
    private static final int HINT_PAD = 4;
    private static final Palette<Colours> COLOURS = Palettes.declare(JsComputers.MODID, "program/postie",
            new Colours(0xFF2E9E44, 0xFFC27C0E, 0xFFD13438, 0xFF0078D4, 0xFF9A9A9A, 0xFFFAFAFA, 0xFFE5E5E5));

    public PostieApp(final IHostAddress host) {
        this.host = host;
        this.window = BrowserWindows.open(this::accept);
        for (int i = 0; i < PostieLayout.PANE_ROWS; i++) {
            keys[i] = new StringBuilder();
            values[i] = new StringBuilder();
        }
        keys[0].append("Accept");
        values[0].append("application/json");
    }

    @Override
    public String title() {
        return programName();
    }

    @Override
    public ResourceLocation iconId() {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "postie");
    }

    @Override
    public int defaultWidth() {
        return 480;
    }

    @Override
    public int defaultHeight() {
        return 300;
    }

    @Override
    public int minWidth() {
        return PostieLayout.MIN_WIDTH;
    }

    @Override
    public int minHeight() {
        return PostieLayout.MIN_HEIGHT;
    }

    @Override
    public void applySkin(final OsSkin skin) {
        this.skin = skin;
    }

    @Override
    public void onClosed() {
        BrowserWindows.close(window);
    }

    @Override
    public boolean takesTyping() {
        return focus != NO_FOCUS;
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mx, final int my, final float partialTick) {
        lastX = x;
        lastY = y;
        lastW = width;
        lastH = height;
        final Colours c = COLOURS.get();
        g.fill(x, y, x + width, y + height, skin.windowBg());
        drawCollection(g, font, x, y, height, c);
        final int rx = x + PostieLayout.rightX();
        final int by = y + PostieLayout.BAR_Y;
        skin.button(g, font, rx, by, PostieLayout.METHOD_W, PostieLayout.BOX_H, METHODS[method], false, false,
                false);
        field(g, font, x + PostieLayout.urlX(), by, PostieLayout.urlW(width), url.toString(), focus == URL, "");
        skin.button(g, font, x + PostieLayout.sendX(width), by, PostieLayout.SEND_W, PostieLayout.BOX_H,
                GameText.resolve(SEND), false, sending, true);
        tabs(g, font, x, y + PostieLayout.TABS_Y, requestTabs(), tab);
        drawRequest(g, font, x, y, width);
        drawAnswer(g, font, x, y, width, height, c);
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mx, final double my, final int button) {
        final int px = (int) Math.floor(mx) - lastX;
        final int py = (int) Math.floor(my) - lastY;
        focus = NO_FOCUS;
        selection.clear();
        if (px < PostieLayout.rightX()) {
            // Rounded down, so a click on the caption over the rows is above the first of them and not on it.
            final int row = Math.floorDiv(py - PostieLayout.PAD - PostieLayout.ROW_H - 2, PostieLayout.ROW_H);
            if (row >= 0 && row < collection.size()) {
                final Saved saved = collection.get(row);
                method = saved.method();
                url.setLength(0);
                url.append(saved.url());
                send();
            }
            return;
        }
        if (in(py, PostieLayout.BAR_Y, PostieLayout.BOX_H)) {
            if (px < PostieLayout.urlX()) {
                method = (method + 1) % METHODS.length;
            } else if (px >= PostieLayout.sendX(lastW)) {
                send();
            } else {
                focus = URL;
            }
            return;
        }
        if (in(py, PostieLayout.TABS_Y, PostieLayout.TAB_H)) {
            tab = tabAt(px, requestTabs(), tab);
            return;
        }
        if (in(py, PostieLayout.RESPONSE_TABS_Y, PostieLayout.TAB_H)) {
            answerTab = tabAt(px, answerTabs(), answerTab);
            scroll = 0;
            return;
        }
        final int row = (py - PostieLayout.PANE_Y) / PostieLayout.PANE_ROW;
        if (py >= PostieLayout.PANE_Y && row < PostieLayout.PANE_ROWS) {
            switch (tab) {
                case HEADERS -> focus = (px < PostieLayout.valueX(lastW) ? KEY_FOCUS : VALUE_FOCUS) + row;
                case BODY_TAB -> focus = BODY_FOCUS;
                case AUTH_TAB -> focus = TOKEN_FOCUS;
                default -> {
                }
            }
        }
    }

    @Override
    public boolean mouseScrolled(final double delta) {
        scroll = Math.max(0, scroll - (int) Math.signum(delta) * 2);
        return true;
    }

    @Override
    public boolean charTyped(final char c) {
        final StringBuilder into = focused();
        if (into == null || c < ' ') {
            return into != null;
        }
        put(into, selection.typed(into, into.toString(), c, MOST_TEXT));
        return true;
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        final StringBuilder into = focused();
        if (into == null) {
            return false;
        }
        // Select all, copy, cut and paste, as every field takes them; the body keeps the lines of what is pasted.
        final String edited = selection.key(into, into.toString(), key, modifiers, MOST_TEXT, focus == BODY_FOCUS);
        if (edited != null) {
            put(into, edited);
            return true;
        }
        if (key == GLFW.GLFW_KEY_BACKSPACE) {
            if (!into.isEmpty()) {
                into.setLength(into.length() - 1);
            }
            return true;
        }
        if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
            // The body takes its lines; anywhere else Enter sends.
            if (focus == BODY_FOCUS) {
                body.append('\n');
            } else {
                send();
            }
            return true;
        }
        if (key == GLFW.GLFW_KEY_ESCAPE) {
            focus = NO_FOCUS;
            return true;
        }
        return false;
    }

    /** The request as it is written, sent or not, and the ones kept beside it; an answer is the server's to give. */
    @Override
    public String saveState() {
        final KeptFields out = new KeptFields().put("url", url.toString()).put("method", method).put("tab", tab)
                .put("token", token.toString());
        for (int i = 0; i < PostieLayout.PANE_ROWS; i++) {
            if (!keys[i].isEmpty() || !values[i].isEmpty()) {
                out.put("key." + i, keys[i].toString()).put("value." + i, values[i].toString());
            }
        }
        for (int i = 0; i < collection.size(); i++) {
            out.put("kept." + i, collection.get(i).method() + " " + collection.get(i).url());
        }
        return out.put("body", body.toString()).write();
    }

    @Override
    public void restoreState(final String state) {
        final KeptFields told = KeptFields.read(state);
        if (!told.has("url")) {
            return;
        }
        put(url, told.get("url"));
        put(token, told.get("token"));
        put(body, told.get("body"));
        this.method = Math.max(0, Math.min(METHODS.length - 1, told.number("method", 0)));
        this.tab = Math.max(0, told.number("tab", tab));
        for (int i = 0; i < PostieLayout.PANE_ROWS; i++) {
            put(keys[i], told.get("key." + i));
            put(values[i], told.get("value." + i));
        }
        collection.clear();
        for (int i = 0; told.has("kept." + i); i++) {
            final String[] one = told.get("kept." + i).split(" ", 2);
            if (one.length == 2 && one[0].length() == 1 && Character.digit(one[0].charAt(0), 10) < METHODS.length) {
                collection.add(new Saved(Math.max(0, Character.digit(one[0].charAt(0), 10)), one[1]));
            }
        }
    }

    @Override
    public boolean followState(final String state) {
        restoreState(state);
        return true;
    }

    /** What the server answered the request this window sent. */
    public void accept(final BrowsePayload payload) {
        answer = payload;
        sending = false;
        scroll = 0;
    }

    /** What the window last heard, for the tests: null before any answer came. */
    @Nullable
    public BrowsePayload answer() {
        return answer;
    }

    /** Sets the request as typed, for the tests: its method, its address and its body. */
    public void request(final String asked, final String address, final String content) {
        for (int i = 0; i < METHODS.length; i++) {
            if (METHODS[i].equalsIgnoreCase(asked)) {
                method = i;
            }
        }
        url.setLength(0);
        url.append(address);
        body.setLength(0);
        body.append(content);
    }

    /** Sends the request as it stands, as Send does. */
    public void send() {
        final String target = url.toString().strip();
        if (target.isEmpty() || sending) {
            return;
        }
        final String address = target.contains("://") ? target : "http://" + target;
        final List<String> headers = new ArrayList<>();
        for (int i = 0; i < PostieLayout.PANE_ROWS; i++) {
            if (!keys[i].isEmpty()) {
                headers.add(keys[i] + ": " + values[i]);
            }
        }
        if (!token.isEmpty()) {
            headers.add("Authorization: Bearer " + token);
        }
        if (!body.isEmpty() && headers.stream().noneMatch(h -> h.toLowerCase(Locale.ROOT)
                .startsWith("content-type:"))) {
            headers.add("Content-Type: application/json");
        }
        sending = true;
        answer = null;
        final Saved saved = new Saved(method, address);
        collection.remove(saved);
        collection.addFirst(saved);
        PacketDistributor.sendToServer(new BrowsePayload.Fetch(host, window, METHODS[method], address,
                body.toString(), headers, true));
    }

    /* A request kept in the collection: its method and its address. */
    private record Saved(int method, String url) {
    }

    /* The window's colours: the methods' and the answers' greens, ambers and reds, the accent, the line numbers. */
    private record Colours(int good, int warn, int bad, int accent, int number, int code, int rule) {
    }

    // drawing

    private void drawCollection(final GuiGraphics g, final Font font, final int x, final int y, final int height,
                                final Colours c) {
        final int lx = x + PostieLayout.PAD;
        final int ly = y + PostieLayout.PAD;
        g.fill(lx, ly, lx + PostieLayout.LIST_W, y + height - PostieLayout.PAD, skin.panelBg());
        Draw.text(g, font, GameText.resolve(COLLECTIONS), lx + 4, ly + 3, skin.dim());
        for (int i = 0; i < collection.size(); i++) {
            final int ry = ly + PostieLayout.ROW_H + 2 + i * PostieLayout.ROW_H;
            if (ry + PostieLayout.ROW_H > y + height - PostieLayout.PAD) {
                break;
            }
            final Saved saved = collection.get(i);
            final String verb = METHODS[saved.method()];
            Draw.text(g, font, verb.length() > 4 ? verb.substring(0, 3) : verb, lx + 4, ry + 2,
                    methodColour(saved.method(), c));
            final String path = HttpUrl.parse(saved.url()).map(HttpUrl::target).orElse(saved.url());
            // Cut short of the panel's edge, and shown to be cut.
            Draw.text(g, font, Texts.clip(font, path, PostieLayout.LIST_W - PATH_X - PATH_MARGIN), lx + PATH_X,
                    ry + 2, skin.text());
        }
    }

    private void drawRequest(final GuiGraphics g, final Font font, final int x, final int y, final int width) {
        final int rx = x + PostieLayout.rightX();
        final int keyW = PostieLayout.keyW(width);
        final int vx = x + PostieLayout.valueX(width);
        final int vw = width - PostieLayout.valueX(width) - PostieLayout.PAD;
        for (int row = 0; row < PostieLayout.PANE_ROWS; row++) {
            final int ry = y + PostieLayout.PANE_Y + row * PostieLayout.PANE_ROW;
            switch (tab) {
                case HEADERS -> {
                    field(g, font, rx, ry, keyW, keys[row].toString(), focus == KEY_FOCUS + row,
                            GameText.resolve(KEY));
                    field(g, font, vx, ry, vw, values[row].toString(), focus == VALUE_FOCUS + row,
                            GameText.resolve(VALUE));
                }
                case PARAMS_TAB -> {
                    final List<String[]> params = params();
                    if (row < params.size()) {
                        field(g, font, rx, ry, keyW, params.get(row)[0], false, "");
                        field(g, font, vx, ry, vw, params.get(row)[1], false, "");
                    } else if (row == 0) {
                        Draw.text(g, font, GameText.resolve(NONE), rx, ry + 2, skin.dim());
                    }
                }
                case BODY_TAB -> {
                    final String[] lines = body.toString().split("\n", -1);
                    if (row == 0) {
                        skin.field(g, rx, ry, width - PostieLayout.rightX() - PostieLayout.PAD,
                                PostieLayout.PANE_ROWS * PostieLayout.PANE_ROW - 2, focus == BODY_FOCUS);
                    }
                    if (row < lines.length) {
                        final String shown = font.plainSubstrByWidth(lines[row],
                                width - PostieLayout.rightX() - 12);
                        selection.wash(g, font, body, shown, rx + 3, ry + 2, skin.text());
                        Draw.text(g, font, shown, rx + 3, ry + 2, skin.text());
                    }
                }
                case AUTH_TAB -> {
                    if (row == 0) {
                        field(g, font, rx, ry, width - PostieLayout.rightX() - PostieLayout.PAD, token.toString(),
                                focus == TOKEN_FOCUS, GameText.resolve(TOKEN));
                    }
                }
                default -> {
                }
            }
        }
    }

    private void drawAnswer(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                            final int height, final Colours c) {
        final int rx = x + PostieLayout.rightX();
        final int sy = y + PostieLayout.STATUS_Y;
        g.fill(rx, sy - 3, x + width - PostieLayout.PAD, sy - 2, c.rule());
        final int afterLabel = rx + font.width(GameText.resolve(RESPONSE)) + 8;
        Draw.text(g, font, GameText.resolve(RESPONSE), rx, sy, skin.text());
        final BrowsePayload got = answer;
        if (got == null) {
            if (sending) {
                Draw.text(g, font, GameText.resolve(SENDING), afterLabel, sy, skin.dim());
            }
        } else if (!HttpRefusal.NONE.serializedName().equals(got.refusal())) {
            Draw.text(g, font, GameText.resolve(NO_ANSWER.with(got.error().isEmpty() ? got.refusal() : got.error())),
                    afterLabel, sy, c.bad());
        } else {
            final String status = got.status() + " " + HttpReasons.of(got.status());
            Draw.text(g, font, status, afterLabel, sy, got.status() < 300 ? c.good() : got.status() < 400
                    ? c.warn() : c.bad());
            final String from = HttpUrl.parse(got.url()).map(HttpUrl::host).orElse("");
            Draw.text(g, font, GameText.resolve(FIGURES.with(got.took() * MS_A_TICK, got.body().length(), from,
                    got.secure() ? GameText.resolve(OVER_HTTPS) : "")), afterLabel + font.width(status) + 10, sy,
                    skin.dim());
        }
        tabs(g, font, x, y + PostieLayout.RESPONSE_TABS_Y, answerTabs(), answerTab);
        final int top = y + PostieLayout.RESPONSE_Y;
        final int bottom = y + height - PostieLayout.PAD;
        g.fill(rx, top, x + width - PostieLayout.PAD, bottom, c.code());
        Draw.outline(g, rx, top, width - PostieLayout.rightX() - PostieLayout.PAD, bottom - top, c.rule());
        if (got == null) {
            if (!sending) {
                /*
                 * What to do first is said where the answer will be, on as many lines as it takes: beside the heading
                 * there is no room for the whole of it.
                 */
                int hintY = top + 3;
                for (final FormattedCharSequence line : font.split(GameText.component(NOTHING_YET),
                        width - PostieLayout.rightX() - PostieLayout.PAD - 2 * HINT_PAD)) {
                    Draw.text(g, font, line, rx + HINT_PAD, hintY, skin.dim());
                    hintY += PostieLayout.LINE_H;
                }
            }
            return;
        }
        final List<String> lines = switch (answerTab) {
            case ANSWER_HEADERS -> got.headers();
            case ANSWER_COOKIES -> cookies(got);
            default -> List.of(pretty(got.body()).split("\n", -1));
        };
        final int fit = Math.max(1, (bottom - top - 3) / PostieLayout.LINE_H);
        scroll = Math.max(0, Math.min(scroll, lines.size() - fit));
        ScrollBar.beside(g, skin, x + width - PostieLayout.PAD, top, bottom - top, scroll, fit, lines.size(),
                to -> scroll = to);
        Draw.pushScissor(g, rx, top, x + width - PostieLayout.PAD, bottom);
        for (int i = scroll; i < lines.size(); i++) {
            final int ly = top + 3 + (i - scroll) * PostieLayout.LINE_H;
            if (ly > bottom) {
                break;
            }
            Draw.text(g, font, String.valueOf(i + 1), rx + 3, ly, c.number());
            Draw.text(g, font, font.plainSubstrByWidth(lines.get(i), width - PostieLayout.rightX() - 30), rx + 22,
                    ly, skin.text());
        }
        Draw.popScissor(g);
    }

    private void field(final GuiGraphics g, final Font font, final int x, final int y, final int w, final String text,
                       final boolean focused, final String placeholder) {
        skin.field(g, x, y, w, PostieLayout.BOX_H, focused);
        final boolean empty = text.isEmpty();
        String shown = empty ? placeholder : text;
        while (!shown.isEmpty() && font.width(shown) > w - 6) {
            shown = shown.substring(1);
        }
        final StringBuilder typing = focused();
        if (focused && typing != null && !empty) {
            // Only the field with the typing can be selected, and that is the one drawn as focused.
            selection.wash(g, font, typing, shown, x + 3, y + 2, skin.text());
        }
        Draw.text(g, font, shown, x + 3, y + 2, empty ? skin.dim() : skin.text());
        if (focused) {
            final int at = x + 3 + (empty ? 0 : font.width(shown));
            g.fill(at, y + 2, at + 1, y + PostieLayout.BOX_H - 2, skin.text());
        }
    }

    private void tabs(final GuiGraphics g, final Font font, final int x, final int y, final String[] labels,
                      final int active) {
        int tx = x + PostieLayout.rightX();
        for (int i = 0; i < labels.length; i++) {
            final int tw = font.width(labels[i]) + TAB_PAD;
            skin.tab(g, font, tx, y, tw, PostieLayout.TAB_H, labels[i], i == active);
            tx += tw + 2;
        }
    }

    // reading

    private String[] requestTabs() {
        int headers = 0;
        for (final StringBuilder key : keys) {
            headers += key.isEmpty() ? 0 : 1;
        }
        return new String[] {GameText.resolve(PARAMS), GameText.resolve(HEADERS_TAB.with(headers)),
            GameText.resolve(BODY), GameText.resolve(AUTH)};
    }

    private String[] answerTabs() {
        final int headers = answer == null ? 0 : answer.headers().size();
        return new String[] {GameText.resolve(BODY), GameText.resolve(HEADERS_TAB.with(headers)),
            GameText.resolve(COOKIES)};
    }

    /* The tab under {@code px}, or the one chosen when none is. */
    private int tabAt(final int px, final String[] labels, final int current) {
        final Font font = Minecraft.getInstance().font;
        int tx = PostieLayout.rightX();
        for (int i = 0; i < labels.length; i++) {
            final int tw = font.width(labels[i]) + TAB_PAD;
            if (px >= tx && px < tx + tw) {
                return i;
            }
            tx += tw + 2;
        }
        return current;
    }

    private static void put(final StringBuilder into, final String text) {
        into.setLength(0);
        into.append(text);
    }

    @Nullable
    private StringBuilder focused() {
        if (focus == URL) {
            return url;
        }
        if (focus >= KEY_FOCUS && focus < VALUE_FOCUS) {
            return keys[focus - KEY_FOCUS];
        }
        if (focus >= VALUE_FOCUS && focus < BODY_FOCUS) {
            return values[focus - VALUE_FOCUS];
        }
        return focus == BODY_FOCUS ? body : focus == TOKEN_FOCUS ? token : null;
    }

    /* The address's query, a name and a value a row, as the Params tab lists them. */
    private List<String[]> params() {
        final String typed = url.toString();
        final int question = typed.indexOf('?');
        final List<String[]> out = new ArrayList<>();
        if (question < 0) {
            return out;
        }
        for (final String pair : typed.substring(question + 1).split("&")) {
            if (!pair.isEmpty()) {
                final int equals = pair.indexOf('=');
                out.add(equals < 0 ? new String[] {pair, ""}
                        : new String[] {pair.substring(0, equals), pair.substring(equals + 1)});
            }
        }
        return out;
    }

    private int methodColour(final int index, final Colours c) {
        return switch (METHODS[index]) {
            case "GET" -> c.good();
            case "POST", "PUT", "PATCH" -> c.warn();
            case "DELETE" -> c.bad();
            default -> c.accent();
        };
    }

    private String programName() {
        final ProgramSpec spec = OsRegistry.getProgram(iconId());
        return spec == null ? iconId().getPath() : spec.displayName();
    }

    private static boolean in(final int py, final int top, final int height) {
        return py >= top && py < top + height;
    }

    private static List<String> cookies(final BrowsePayload got) {
        final List<String> out = new ArrayList<>();
        for (final String header : got.headers()) {
            if (header.toLowerCase(Locale.ROOT).startsWith("set-cookie:")) {
                out.add(header.substring(header.indexOf(':') + 1).trim());
            }
        }
        return out;
    }

    /* A body of JSON written out a member a line, indented, as Postie lays one out; any other body as it is. */
    static String pretty(final String raw) {
        final String text = raw.strip();
        if (!(text.startsWith("{") || text.startsWith("[")) || text.contains("\n")) {
            return raw;
        }
        final StringBuilder out = new StringBuilder();
        int depth = 0;
        boolean quoted = false;
        for (int i = 0; i < text.length(); i++) {
            final char ch = text.charAt(i);
            if (quoted) {
                out.append(ch);
                if (ch == '\\' && i + 1 < text.length()) {
                    out.append(text.charAt(++i));
                } else if (ch == '"') {
                    quoted = false;
                }
                continue;
            }
            switch (ch) {
                case '"' -> {
                    quoted = true;
                    out.append(ch);
                }
                case '{', '[' -> out.append(ch).append('\n').append("  ".repeat(++depth));
                case '}', ']' -> out.append('\n').append("  ".repeat(Math.max(0, --depth))).append(ch);
                case ',' -> out.append(ch).append('\n').append("  ".repeat(depth));
                case ':' -> out.append(": ");
                default -> {
                    if (!Character.isWhitespace(ch)) {
                        out.append(ch);
                    }
                }
            }
        }
        return out.toString();
    }
}
