/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.RequestFileContentPayload;
import dev.jstech.computers.operation.payload.SaveFilePayload;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * StellarOffice Writer, Sun's office suite on Solarix (computers/docs/design/programs.md): a page of paragraphs, each
 * with its style (Default, Heading, Subheading, List), its weight and its alignment, written on the computer's disk as
 * a .sdw. The style box, B, I, U and the four alignments change the paragraph the cursor is in; the arrows, Enter and
 * Backspace move and edit as a word processor's do.
 */
@PaletteHolder
@TextHolder
public final class StellarOfficeApp implements IDesktopApp, CodeFileReplies.IReader {

    private final IHostAddress host;
    private final FileDialog dialog;
    private final PrintDialog printDialog;
    private final ContextMenu context = new ContextMenu(120, 11);
    private final List<Paragraph> paragraphs = new ArrayList<>();
    private int row;
    private int col;
    /* The first paragraph the page shows, moved so the cursor's paragraph stays in sight. */
    private int topParagraph;
    private String path = "";
    private boolean dirty;
    /* The documents the machine is writing, the oldest first: its answer marks saved only what was really sent. */
    private final Deque<String> saving = new ArrayDeque<>();
    private String status = "";
    private int sizeAt = 1;
    private OsSkin skin = OsSkin.fallback();
    private final AppIcons icons = new AppIcons("stellaroffice");
    private int lastX;
    private int lastY;
    private int lastW;
    private int lastH;

    private static final int MENU_H = 11;
    private static final int TOOLBAR_H = 14;
    /* The standard bar's buttons, by their pictures, and a button's width and its picture's size. */
    private static final List<String> STANDARD_TOOLS = List.of("new", "open", "save", "print", "cut", "copy",
            "paste");
    private static final int TOOL_W = 13;
    private static final int TOOL_ICON = 12;
    private static final int FORMAT_H = 14;
    private static final int RULER_H = 7;
    private static final int STATUS_H = 11;
    private static final int PAGE_MARGIN = 14;
    private static final int[] SIZES = {10, 12, 14};
    private static final float[] SCALES = {0.85F, 1.0F, 1.15F};
    private static final String UNTITLED = "Untitled1.sdw";
    private static final String DOCUMENT_EXTENSION = ".sdw";
    private static final String KEY = "jsc:stellaroffice";
    /* A paragraph on the disk: its style, its weight flags and its alignment, then its words. */
    private static final char FIELD = '\u001F';
    /* The alignments in the order the format bar shows them. */
    private static final List<Align> ALIGNS = List.of(Align.values());
    /** The Writer's colours: the grey around the page, the page, its ink, the ruler. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "program/stellaroffice",
            new Colours(0xFF808080, 0xFFFFFFFF, 0xFF000000, 0xFFF4F4F0, 0xFF606060));

    private static final TextKey TITLE = TextKey.of("jsc.stellaroffice.title", "%s - StellarOffice 6.0 Writer");
    private static final TextKey FILE = TextKey.of("jsc.stellaroffice.file", "File");
    private static final TextKey EDIT = TextKey.of("jsc.stellaroffice.edit", "Edit");
    private static final TextKey VIEW = TextKey.of("jsc.stellaroffice.view", "View");
    private static final TextKey INSERT = TextKey.of("jsc.stellaroffice.insert", "Insert");
    private static final TextKey FORMAT = TextKey.of("jsc.stellaroffice.format", "Format");
    private static final TextKey TOOLS = TextKey.of("jsc.stellaroffice.tools", "Tools");
    private static final TextKey WINDOW = TextKey.of("jsc.stellaroffice.window", "Window");
    private static final TextKey HELP = TextKey.of("jsc.stellaroffice.help", "Help");
    private static final TextKey NEW = TextKey.of("jsc.stellaroffice.new", "New");
    private static final TextKey OPEN = TextKey.of("jsc.stellaroffice.open", "Open...");
    private static final TextKey SAVE = TextKey.of("jsc.stellaroffice.save", "Save");
    private static final TextKey SAVE_AS = TextKey.of("jsc.stellaroffice.save_as", "Save As...");
    private static final TextKey CLOSE = TextKey.of("jsc.stellaroffice.close", "Close");
    private static final TextKey PRINT = TextKey.of("jsc.stellaroffice.print", "Print...");
    private static final TextKey CUT = TextKey.of("jsc.stellaroffice.cut", "Cut Paragraph");
    private static final TextKey COPY = TextKey.of("jsc.stellaroffice.copy", "Copy Paragraph");
    private static final TextKey PASTE = TextKey.of("jsc.stellaroffice.paste", "Paste");
    private static final TextKey PROGRAM = TextKey.of("jsc.stellaroffice.program", "StellarOffice 6.0");
    private static final TextKey DISCARD_CHANGES = TextKey.of("jsc.stellaroffice.discard_changes",
            "This document has changes that are not saved. Go on and lose them?");
    private static final TextKey STYLE_DEFAULT = TextKey.of("jsc.stellaroffice.style.default", "Default");
    private static final TextKey STYLE_HEADING = TextKey.of("jsc.stellaroffice.style.heading", "Heading");
    private static final TextKey STYLE_SUBHEADING = TextKey.of("jsc.stellaroffice.style.subheading", "Subheading");
    private static final TextKey STYLE_LIST = TextKey.of("jsc.stellaroffice.style.list", "List");
    private static final TextKey STATUS = TextKey.of("jsc.stellaroffice.status",
            "Page 1 / 1   %s   100%%   INSRT   STD");
    private static final TextKey OPENED = TextKey.of("jsc.stellaroffice.opened", "Opened %s");
    private static final TextKey TOO_LONG = TextKey.of("jsc.stellaroffice.too_long",
            "The document is too long to save here.");
    private static final TextKey DOCUMENTS = TextKey.of("jsc.stellaroffice.documents", "StellarOffice documents");
    private static final TextKey FONT_NAME = TextKey.of("jsc.stellaroffice.font_name", "Thorndale");

    public StellarOfficeApp(final IHostAddress host) {
        this.host = host;
        this.dialog = new FileDialog(host, this);
        this.printDialog = new PrintDialog(host, this);
        paragraphs.add(new Paragraph());
    }

    @Override
    public String title() {
        return GameText.resolve(TITLE.with((dirty ? "*" : "") + name()));
    }

    @Override
    public int defaultWidth() {
        return 420;
    }

    @Override
    public int defaultHeight() {
        return 260;
    }

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
    }

    @Override
    public void openFile(final String file) {
        if (file == null || file.isEmpty()) {
            return;
        }
        // Opening replaces the whole document, so words not yet saved only go when the player says so.
        unlessUnsaved(() -> {
            CodeFileReplies.expectContent(this, file);
            PacketDistributor.sendToServer(new RequestFileContentPayload(host, file));
        });
    }

    @Override
    public void onContent(final String file, final String content, final boolean exists) {
        this.path = file;
        this.paragraphs.clear();
        for (final String line : content.split("\n", -1)) {
            paragraphs.add(Paragraph.parse(line));
        }
        if (paragraphs.isEmpty()) {
            paragraphs.add(new Paragraph());
        }
        row = paragraphs.size() - 1;
        col = paragraphs.get(row).words.length();
        dirty = false;
        status = GameText.resolve(OPENED.with(leaf(file)));
    }

    @Override
    public void onContentTooLarge(final String file) {
        status = GameText.resolve(TOO_LONG);
    }

    @Override
    public void onSaved(final boolean ok, final Text message) {
        status = GameText.resolve(message);
        final String sent = saving.pollFirst();
        if (!ok) {
            // Nothing of it is on the disk under the name it now goes by.
            dirty = true;
        } else if (written().equals(sent)) {
            // Words typed after the save was sent are not on the disk, so a document changed since stays unsaved.
            dirty = false;
        }
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mouseX, final int mouseY, final float partialTick) {
        lastX = x;
        lastY = y;
        lastW = width;
        lastH = height;
        final Colours c = PALETTE.get();
        g.fill(x, y, x + width, y + height, skin.windowBg());
        int mx = x + 4;
        for (final TextKey menu : menus()) {
            final String words = GameText.resolve(menu);
            Draw.text(g, font, words, mx, y + 2, skin.text());
            mx += font.width(words) + 9;
        }
        renderToolbars(g, font, x, y + MENU_H, width);
        final int rulerY = y + MENU_H + TOOLBAR_H + FORMAT_H;
        g.fill(x + 1, rulerY, x + width - 1, rulerY + RULER_H, c.ruler());
        for (int tx = x + 30; tx < x + width - 30; tx += 4) {
            g.fill(tx, rulerY + (((tx - x) / 4) % 5 == 0 ? 2 : 4), tx + 1, rulerY + RULER_H - 1, c.rulerInk());
        }
        final int areaTop = rulerY + RULER_H;
        final int areaBottom = y + height - STATUS_H;
        g.fill(x + 1, areaTop, x + width - 1, areaBottom, c.around());
        final int pageX = x + 30;
        final int pageW = width - 60;
        g.fill(pageX, areaTop + 5, pageX + pageW, areaBottom, c.page());
        renderPage(g, font, c, pageX + PAGE_MARGIN, areaTop + 12, pageW - PAGE_MARGIN * 2, areaBottom - 2);
        skin.statusBar(g, x, areaBottom, width, STATUS_H);
        final String words = status.isEmpty() ? GameText.resolve(STATUS.with(GameText.resolve(current().style.label)))
                : status;
        Draw.text(g, font, Texts.clip(font, words, width - 8), x + 4, areaBottom + 2, skin.text());
        if (context.isOpen()) {
            context.render(g, new UiContext(skin, font, mouseX, mouseY, partialTick));
        }
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        if (context.isOpen()) {
            context.mouseClicked(mouseX, mouseY, button);
            return;
        }
        final Font font = Minecraft.getInstance().font;
        if (mouseY < lastY + MENU_H) {
            int mx = lastX + 4;
            for (final TextKey menu : menus()) {
                final int w = font.width(GameText.resolve(menu));
                if (mouseX >= mx - 2 && mouseX < mx + w + 4) {
                    final List<ContextMenu.Item> items = menuItems(menu);
                    if (!items.isEmpty()) {
                        context.open(items, mx - 2, lastY + MENU_H, lastX, lastY, lastW, lastH);
                    }
                    return;
                }
                mx += w + 9;
            }
            return;
        }
        final int toolY = lastY + MENU_H;
        if (mouseY < toolY + TOOLBAR_H) {
            clickToolbar(mouseX);
        } else if (mouseY < toolY + TOOLBAR_H + FORMAT_H) {
            clickFormat(font, mouseX);
        }
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        if (context.isOpen()) {
            return context.keyPressed(key, scanCode, modifiers);
        }
        final boolean ctrl = (modifiers & GLFW.GLFW_MOD_CONTROL) != 0;
        final Paragraph p = current();
        if (ctrl && key == GLFW.GLFW_KEY_S) {
            save();
        } else if (ctrl && key == GLFW.GLFW_KEY_B) {
            p.bold = !p.bold;
            dirty = true;
        } else if (ctrl && key == GLFW.GLFW_KEY_I) {
            p.italic = !p.italic;
            dirty = true;
        } else if (ctrl && key == GLFW.GLFW_KEY_U) {
            p.underline = !p.underline;
            dirty = true;
        } else if (ctrl && key == GLFW.GLFW_KEY_P) {
            print();
        } else if (ctrl && key == GLFW.GLFW_KEY_X) {
            cut();
        } else if (ctrl && key == GLFW.GLFW_KEY_C) {
            copy();
        } else if (ctrl && key == GLFW.GLFW_KEY_V) {
            paste();
        } else if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
            breakParagraph();
        } else if (key == GLFW.GLFW_KEY_BACKSPACE) {
            backspace();
        } else if (key == GLFW.GLFW_KEY_DELETE) {
            delete();
        } else if (key == GLFW.GLFW_KEY_LEFT) {
            moveLeft();
        } else if (key == GLFW.GLFW_KEY_RIGHT) {
            moveRight();
        } else if (key == GLFW.GLFW_KEY_UP && row > 0) {
            row--;
            col = Math.min(col, current().words.length());
        } else if (key == GLFW.GLFW_KEY_DOWN && row < paragraphs.size() - 1) {
            row++;
            col = Math.min(col, current().words.length());
        } else if (key == GLFW.GLFW_KEY_HOME) {
            col = 0;
        } else if (key == GLFW.GLFW_KEY_END) {
            col = p.words.length();
        } else {
            return false;
        }
        status = "";
        return true;
    }

    @Override
    public boolean charTyped(final char c) {
        if (c < ' ' || c == FIELD) {
            return false;
        }
        current().words.insert(col, c);
        col++;
        dirty = true;
        status = "";
        return true;
    }

    @Override
    public boolean takesTyping() {
        return true;
    }

    @Override
    public void onClosed() {
        CodeFileReplies.forget(this);
    }

    private Paragraph current() {
        return paragraphs.get(Math.max(0, Math.min(row, paragraphs.size() - 1)));
    }

    /* What the document goes by: its file's name, or the one a new document has. */
    private String name() {
        return path.isEmpty() ? UNTITLED : leaf(path);
    }

    /* Does {@code then}, which throws the document away, asking first when it has words that are not saved. */
    private void unlessUnsaved(final Runnable then) {
        if (!dirty) {
            then.run();
            return;
        }
        ActiveDesktop.ask(GameText.resolve(PROGRAM), GameText.resolve(DISCARD_CHANGES), then);
    }

    /* The document's words, a line to a paragraph, to the machine's printer by way of the system's Print window. */
    private void print() {
        final StringBuilder out = new StringBuilder();
        for (int i = 0; i < paragraphs.size(); i++) {
            final Paragraph p = paragraphs.get(i);
            out.append(i > 0 ? "\n" : "").append(p.style == Style.LIST ? "- " : "").append(p.words);
        }
        printDialog.show(PrintDialog.Document.text(name(), ActiveDesktop.windowName(KEY), out.toString()));
    }

    /* Cut and Copy take the paragraph the cursor is in, as nothing smaller can be picked out here. */
    private void cut() {
        copy();
        if (current().words.isEmpty()) {
            return;
        }
        current().words.setLength(0);
        col = 0;
        dirty = true;
    }

    private void copy() {
        // An empty paragraph has nothing to copy, and would only throw away what was copied before.
        if (!current().words.isEmpty()) {
            Minecraft.getInstance().keyboardHandler.setClipboard(current().words.toString());
        }
    }

    /* What was copied goes in at the cursor, each line break in it breaking the paragraph as Enter does. */
    private void paste() {
        final String text = Minecraft.getInstance().keyboardHandler.getClipboard();
        if (text == null || text.isEmpty()) {
            return;
        }
        for (int i = 0; i < text.length(); i++) {
            final char c = text.charAt(i);
            if (c == '\n') {
                breakParagraph();
            } else if (c >= ' ' || c == '\t') {
                current().words.insert(col, c == '\t' ? ' ' : c);
                col++;
                dirty = true;
            }
        }
    }

    private void breakParagraph() {
        final Paragraph p = current();
        final Paragraph next = new Paragraph();
        next.words.append(p.words.substring(col));
        next.style = p.style == Style.LIST ? Style.LIST : Style.DEFAULT;
        p.words.setLength(col);
        paragraphs.add(row + 1, next);
        row++;
        col = 0;
        dirty = true;
    }

    /* The character after the cursor goes, or at a paragraph's end the break after it. */
    private void delete() {
        if (col < current().words.length()) {
            current().words.deleteCharAt(col);
        } else if (row < paragraphs.size() - 1) {
            current().words.append(paragraphs.remove(row + 1).words);
        } else {
            return;
        }
        dirty = true;
    }

    private void backspace() {
        if (col > 0) {
            current().words.deleteCharAt(col - 1);
            col--;
        } else if (row > 0) {
            final Paragraph gone = paragraphs.remove(row);
            row--;
            col = current().words.length();
            current().words.append(gone.words);
        }
        dirty = true;
    }

    private void moveLeft() {
        if (col > 0) {
            col--;
        } else if (row > 0) {
            row--;
            col = current().words.length();
        }
    }

    private void moveRight() {
        if (col < current().words.length()) {
            col++;
        } else if (row < paragraphs.size() - 1) {
            row++;
            col = 0;
        }
    }

    /*
     * The standard bar (new, open, save, print, cut, copy, paste) and the format bar (style, font, size, B I U, align).
     */
    private void renderToolbars(final GuiGraphics g, final Font font, final int x, final int y, final int width) {
        for (int i = 0; i < STANDARD_TOOLS.size(); i++) {
            toolButton(g, font, x + toolLeft(i), y + 1, STANDARD_TOOLS.get(i), false);
        }
        final int fy = y + TOOLBAR_H;
        combo(g, font, x + 4, fy + 1, 70, GameText.resolve(current().style.label));
        combo(g, font, x + 78, fy + 1, 66, GameText.resolve(FONT_NAME));
        combo(g, font, x + 148, fy + 1, 26, String.valueOf(SIZES[sizeAt]));
        final Paragraph p = current();
        int ax = x + 180;
        toolButton(g, font, ax, fy + 1, "bold", p.bold);
        toolButton(g, font, ax + 14, fy + 1, "italic", p.italic);
        toolButton(g, font, ax + 28, fy + 1, "underline", p.underline);
        ax += 48;
        for (final Align align : Align.values()) {
            toolButton(g, font, ax, fy + 1, align.picture, p.align == align);
            ax += 14;
        }
    }

    /* A toolbar button with its picture on it, pressed in while {@code on}. */
    private void toolButton(final GuiGraphics g, final Font font, final int x, final int y, final String tool,
                            final boolean on) {
        skin.button(g, font, x, y, TOOL_W, TOOL_ICON, "", false, on, false);
        icons.draw(g, tool, skin.iconSet(), x + (TOOL_W - TOOL_ICON) / 2, y, TOOL_ICON);
    }

    private void combo(final GuiGraphics g, final Font font, final int x, final int y, final int w,
                       final String value) {
        skin.field(g, x, y, w, 12, false);
        Draw.text(g, font, Texts.clip(font, value, w - 12), x + 3, y + 2, skin.text());
        skin.button(g, font, x + w - 9, y + 1, 8, 10, "v", false, false, false);
    }

    private void clickToolbar(final double mouseX) {
        for (int i = 0; i < STANDARD_TOOLS.size(); i++) {
            final int left = lastX + toolLeft(i);
            if (mouseX >= left && mouseX < left + TOOL_W) {
                useTool(STANDARD_TOOLS.get(i));
                return;
            }
        }
    }

    /* Where button {@code index} of the standard bar starts, from the window's left: a gap stands after Print. */
    private static int toolLeft(final int index) {
        return 4 + index * 14 + (index > STANDARD_TOOLS.indexOf("print") ? 5 : 0);
    }

    private void useTool(final String tool) {
        switch (tool) {
            case "new" -> unlessUnsaved(this::newDocument);
            case "open" -> chooseOpen();
            case "save" -> save();
            case "print" -> print();
            case "cut" -> cut();
            case "copy" -> copy();
            case "paste" -> paste();
            default -> {
                // The bar has no other button.
            }
        }
    }

    private void clickFormat(final Font font, final double mouseX) {
        final double rx = mouseX - lastX;
        final Paragraph p = current();
        if (rx >= 4 && rx < 74) {
            final List<ContextMenu.Item> styles = new ArrayList<>();
            for (final Style style : Style.values()) {
                styles.add(new ContextMenu.Item(GameText.resolve(style.label), true, () -> {
                    current().style = style;
                    dirty = true;
                }));
            }
            context.open(styles, lastX + 4, lastY + MENU_H + TOOLBAR_H + FORMAT_H, lastX, lastY, lastW, lastH);
        } else if (rx >= 148 && rx < 174) {
            sizeAt = (sizeAt + 1) % SIZES.length;
        } else if (rx >= 180 && rx < 222) {
            final int which = (int) ((rx - 180) / 14);
            if (which == 0) {
                p.bold = !p.bold;
            } else if (which == 1) {
                p.italic = !p.italic;
            } else {
                p.underline = !p.underline;
            }
            dirty = true;
        } else if (rx >= 228 && rx < 228 + 14 * ALIGNS.size()) {
            p.align = ALIGNS.get((int) ((rx - 228) / 14));
            dirty = true;
        }
    }

    /* The page: each paragraph wrapped to the page's width in its style, the cursor in its place. */
    private void renderPage(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                            final int w, final int bottom) {
        int ty = y;
        final float base = SCALES[sizeAt];
        final boolean blink = Minecraft.getInstance().level == null
                || Minecraft.getInstance().level.getGameTime() / 10 % 2 == 0;
        // The page shows from the paragraph it is scrolled to, and the cursor's paragraph is never above it.
        topParagraph = Math.min(topParagraph, row);
        boolean cursorShown = false;
        for (int i = topParagraph; i < paragraphs.size() && ty < bottom - 8; i++) {
            final Paragraph p = paragraphs.get(i);
            final float scale = base * p.style.scale;
            final String prefix = p.style == Style.LIST ? "- " : "";
            final List<String> lines = wrap(font, prefix + p.words, (int) (w / scale));
            // Where the cursor stands in the paragraph as drawn, its list dash counted.
            final int cursorAt = col + prefix.length();
            int consumed = 0;
            for (int l = 0; l < lines.size(); l++) {
                // A line that would cross the page's foot is not drawn over the status bar.
                if (ty + (int) (10 * scale) > bottom) {
                    break;
                }
                final String line = lines.get(l);
                final int lineW = (int) (font.width(line) * scale);
                final int lx = p.align.place(x, w, lineW);
                g.pose().pushPose();
                g.pose().translate(lx, ty, 0);
                g.pose().scale(scale, scale, 1F);
                Draw.text(g, font, line, 0, 0, c.ink());
                if (p.bold || p.style == Style.HEADING) {
                    Draw.text(g, font, line, 1, 0, c.ink());
                }
                if (p.underline || p.style == Style.SUBHEADING) {
                    g.fill(0, 9, font.width(line), 10, c.ink());
                }
                g.pose().popPose();
                // The cursor stands in the line that holds its place; at a break, at the start of the next line.
                final boolean last = l == lines.size() - 1;
                if (i == row && cursorAt >= consumed
                        && (cursorAt < consumed + line.length() || last && cursorAt == consumed + line.length())) {
                    cursorShown = true;
                    if (blink) {
                        final String before = line.substring(0, cursorAt - consumed);
                        final int cx = lx + (int) (font.width(before) * scale);
                        g.fill(cx, ty - 1, cx + 1, ty + (int) (9 * scale), c.ink());
                    }
                }
                consumed += line.length();
                ty += (int) (10 * scale);
            }
            ty += p.style == Style.HEADING ? 4 : 2;
        }
        // The cursor below the page's foot: the page scrolls on a paragraph a frame until it shows.
        if (!cursorShown && row > topParagraph) {
            topParagraph++;
        }
    }

    private void newDocument() {
        paragraphs.clear();
        paragraphs.add(new Paragraph());
        row = 0;
        col = 0;
        path = "";
        dirty = false;
        status = "";
    }

    private void chooseOpen() {
        dialog.openFile(OPEN.text(), "", List.of(FileDialog.Filter.of(DOCUMENTS, "sdw", "txt")), this::openFile);
    }

    private void chooseSaveAs() {
        dialog.saveAs(SAVE_AS.text(), "", path.isEmpty() ? UNTITLED : leaf(path),
                List.of(FileDialog.Filter.of(DOCUMENTS, "sdw")), chosen -> {
                    if (chosen != null && !chosen.isEmpty()) {
                        path = isDocument(chosen) ? chosen : chosen + DOCUMENT_EXTENSION;
                        save();
                    }
                });
    }

    private void save() {
        // A plain text opened here is saved as a document only where the player says: never over the text itself.
        if (path.isEmpty() || !isDocument(path)) {
            chooseSaveAs();
            return;
        }
        final String out = written();
        if (out.length() > SaveFilePayload.MAX_CONTENT) {
            status = GameText.resolve(TOO_LONG);
            return;
        }
        saving.addLast(out);
        CodeFileReplies.expectSaved(this);
        PacketDistributor.sendToServer(new SaveFilePayload(host, path, out));
        FilesApps.diskChanged();
    }

    /* The document as its file holds it, a line to a paragraph. */
    private String written() {
        final StringBuilder out = new StringBuilder();
        for (int i = 0; i < paragraphs.size(); i++) {
            if (i > 0) {
                out.append('\n');
            }
            out.append(paragraphs.get(i).serialised());
        }
        return out.toString();
    }

    private List<TextKey> menus() {
        return List.of(FILE, EDIT, VIEW, INSERT, FORMAT, TOOLS, WINDOW, HELP);
    }

    private List<ContextMenu.Item> menuItems(final TextKey menu) {
        if (menu == FORMAT) {
            final List<ContextMenu.Item> styles = new ArrayList<>();
            for (final Style style : Style.values()) {
                styles.add(new ContextMenu.Item(GameText.resolve(style.label), true, () -> {
                    current().style = style;
                    dirty = true;
                }));
            }
            return styles;
        }
        if (menu == EDIT) {
            final boolean words = !current().words.isEmpty();
            return List.of(new ContextMenu.Item(GameText.resolve(CUT), words, this::cut),
                    new ContextMenu.Item(GameText.resolve(COPY), words, this::copy),
                    new ContextMenu.Item(GameText.resolve(PASTE), true, this::paste));
        }
        if (menu != FILE) {
            // The Writer has nothing under its other menus, and each showing the file commands said otherwise.
            return List.of();
        }
        return List.of(new ContextMenu.Item(GameText.resolve(NEW), true, () -> unlessUnsaved(this::newDocument)),
                new ContextMenu.Item(GameText.resolve(OPEN), true, this::chooseOpen),
                new ContextMenu.Item(GameText.resolve(SAVE), true, this::save),
                new ContextMenu.Item(GameText.resolve(SAVE_AS), true, this::chooseSaveAs),
                ContextMenu.Item.separator(),
                new ContextMenu.Item(GameText.resolve(PRINT), true, this::print),
                ContextMenu.Item.separator(),
                new ContextMenu.Item(GameText.resolve(CLOSE), true,
                        () -> unlessUnsaved(() -> ActiveDesktop.closeWindowFor(this))));
    }

    /* The words of a paragraph in lines no wider than {@code width}, broken at spaces. */
    private static List<String> wrap(final Font font, final String text, final int width) {
        final List<String> lines = new ArrayList<>();
        if (text.isEmpty()) {
            lines.add("");
            return lines;
        }
        int start = 0;
        while (start < text.length()) {
            int end = start;
            int lastSpace = -1;
            while (end < text.length() && font.width(text.substring(start, end + 1)) <= width) {
                if (text.charAt(end) == ' ') {
                    lastSpace = end;
                }
                end++;
            }
            if (end < text.length() && lastSpace > start) {
                end = lastSpace + 1;
            }
            if (end == start) {
                end = start + 1;
            }
            lines.add(text.substring(start, end));
            start = end;
        }
        return lines;
    }

    private static String leaf(final String file) {
        final int slash = Math.max(file.lastIndexOf('/'), file.lastIndexOf('\\'));
        return slash < 0 ? file : file.substring(slash + 1);
    }

    private static boolean isDocument(final String file) {
        return file.toLowerCase(Locale.ROOT).endsWith(DOCUMENT_EXTENSION);
    }

    /* A paragraph's style: its name in the box and how big it draws. */
    private enum Style {
        DEFAULT("default", STYLE_DEFAULT, 1.0F), HEADING("heading", STYLE_HEADING, 1.3F),
        SUBHEADING("subheading", STYLE_SUBHEADING, 1.0F), LIST("list", STYLE_LIST, 1.0F);

        /* What a .sdw keeps the style as. */
        private final String id;
        private final TextKey label;
        private final float scale;

        Style(final String id, final TextKey label, final float scale) {
            this.id = id;
            this.label = label;
            this.scale = scale;
        }
    }

    /* Where a paragraph's lines stand on the page. */
    private enum Align {
        LEFT("left", "align_left"), CENTRE("centre", "align_center"), RIGHT("right", "align_right"),
        JUSTIFY("justify", "align_justify");

        /* What a .sdw keeps the alignment as, and its button's picture. */
        private final String id;
        private final String picture;

        Align(final String id, final String picture) {
            this.id = id;
            this.picture = picture;
        }

        int place(final int x, final int w, final int lineW) {
            return this == CENTRE ? x + (w - lineW) / 2 : this == RIGHT ? x + w - lineW : x;
        }
    }

    /* One paragraph: its style, weight, alignment and words. */
    private static final class Paragraph {
        private final StringBuilder words = new StringBuilder();
        private Style style = Style.DEFAULT;
        private Align align = Align.LEFT;
        private boolean bold;
        private boolean italic;
        private boolean underline;

        /* A line of a .sdw: style, flags and alignment before the words; a plain line is a Default paragraph. */
        static Paragraph parse(final String line) {
            final Paragraph p = new Paragraph();
            final String[] parts = line.split(String.valueOf(FIELD), 4);
            if (parts.length < 4) {
                p.words.append(line);
                return p;
            }
            for (final Style s : Style.values()) {
                if (s.id.equals(parts[0])) {
                    p.style = s;
                }
            }
            p.bold = parts[1].contains("b");
            p.italic = parts[1].contains("i");
            p.underline = parts[1].contains("u");
            for (final Align a : Align.values()) {
                if (a.id.equals(parts[2])) {
                    p.align = a;
                }
            }
            p.words.append(parts[3]);
            return p;
        }

        String serialised() {
            return style.id + FIELD + (bold ? "b" : "") + (italic ? "i" : "") + (underline ? "u" : "") + FIELD
                    + align.id + FIELD + words;
        }
    }

    /** The Writer's colours. */
    public record Colours(int around, int page, int ink, int ruler, int rulerInk) {
    }
}
