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
import dev.jstech.computers.os.KeptFields;
import dev.jstech.computers.writing.TextSearch;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Panel;
import dev.jstech.core.client.gui.component.TextField;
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
import java.util.function.Consumer;
import java.util.stream.Collectors;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * StellarOffice Writer, Sun's office suite on Solarix (computers/docs/design/programs.md): a page of paragraphs, each
 * with its style (Default, Heading, Subheading, List), its weight and its alignment, written on the computer's disk as
 * a .sdw. The style box, B, I, U and the four alignments change the paragraph the cursor is in; the arrows, Enter and
 * Backspace move and edit as a word processor's do.
 */
@PaletteHolder
@TextHolder
public final class StellarOfficeApp implements IMenuedApp, CodeFileReplies.IReader {

    private final IHostAddress host;
    private final FileDialog dialog;
    private final PrintDialog printDialog;
    private final ContextMenu context = new ContextMenu(120, 11);
    private final ProgramMenus menus = new ProgramMenus(this, "stellaroffice").add(FILE, this::fileLines)
            .add(EDIT, this::editLines).add(FORMAT, this::formatLines).help(HELP);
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
    /* What Undo goes back to and what Redo brings back, the nearest last. */
    private final Deque<Kept> undo = new ArrayDeque<>();
    private final Deque<Kept> redo = new ArrayDeque<>();
    private Run run = Run.NONE;
    /* Whether the whole document is chosen. */
    private boolean all;
    /* The strip that finds words, the words last found, and how many times they are in the document. */
    private final Panel findStrip = new Panel();
    private final TextField needle = findStrip.add(new TextField(64));
    private boolean finding;
    @Nullable
    private Found found;
    private String findCount = "";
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
    /* The strip that finds words: how tall it is, and how wide the field in it. */
    private static final int FIND_H = 15;
    private static final int FIND_W = 130;
    /* How many changes Undo goes back over. */
    private static final int UNDO_DEPTH = 60;
    /** The Writer's colours: the grey around the page, the page, its ink, the ruler, what is chosen. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "program/stellaroffice",
            new Colours(0xFF808080, 0xFFFFFFFF, 0xFF000000, 0xFFF4F4F0, 0xFF606060, 0xFFB4C8E8));

    private static final TextKey TITLE = TextKey.of("jsc.stellaroffice.title", "%s - StellarOffice 6.0 Writer");
    private static final TextKey FILE = TextKey.of("jsc.stellaroffice.file", "File");
    private static final TextKey EDIT = TextKey.of("jsc.stellaroffice.edit", "Edit");
    private static final TextKey FORMAT = TextKey.of("jsc.stellaroffice.format", "Format");
    private static final TextKey BOLD = TextKey.of("jsc.stellaroffice.bold", "Bold");
    private static final TextKey ITALIC = TextKey.of("jsc.stellaroffice.italic", "Italic");
    private static final TextKey UNDERLINE = TextKey.of("jsc.stellaroffice.underline", "Underline");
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
    private static final TextKey NOTHING_TO_UNDO = TextKey.of("jsc.stellaroffice.nothing_to_undo", "Nothing to undo.");
    private static final TextKey NOTHING_TO_REDO = TextKey.of("jsc.stellaroffice.nothing_to_redo", "Nothing to redo.");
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
        read(content);
        forgetSteps();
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
        renderToolbars(g, font, x, y + MENU_H, width);
        final int rulerY = y + MENU_H + TOOLBAR_H + FORMAT_H;
        g.fill(x + 1, rulerY, x + width - 1, rulerY + RULER_H, c.ruler());
        for (int tx = x + 30; tx < x + width - 30; tx += 4) {
            g.fill(tx, rulerY + (((tx - x) / 4) % 5 == 0 ? 2 : 4), tx + 1, rulerY + RULER_H - 1, c.rulerInk());
        }
        final int areaTop = rulerY + RULER_H;
        final int statusY = y + height - STATUS_H;
        final int areaBottom = finding ? statusY - FIND_H : statusY;
        g.fill(x + 1, areaTop, x + width - 1, areaBottom, c.around());
        final int pageX = x + 30;
        final int pageW = width - 60;
        g.fill(pageX, areaTop + 5, pageX + pageW, areaBottom, c.page());
        renderPage(g, font, c, pageX + PAGE_MARGIN, areaTop + 12, pageW - PAGE_MARGIN * 2, areaBottom - 2);
        skin.statusBar(g, x, statusY, width, STATUS_H);
        final String words = status.isEmpty() ? GameText.resolve(STATUS.with(GameText.resolve(current().style.label)))
                : status;
        Draw.text(g, font, Texts.clip(font, words, width - 8), x + 4, statusY + 2, skin.text());
        final UiContext ctx = new UiContext(skin, font, mouseX, mouseY, partialTick);
        if (finding) {
            renderFind(g, ctx, x, areaBottom, width);
        }
        menus.render(g, ctx, x, y, width, height);
        if (context.isOpen()) {
            context.render(g, ctx);
        }
    }

    @Override
    public ProgramMenus menus() {
        return menus;
    }

    @Override
    public boolean wantsEscape() {
        return context.isOpen() || menus.isOpen() || finding || all;
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        if (context.isOpen()) {
            context.mouseClicked(mouseX, mouseY, button);
            return;
        }
        if (menus.clicked(mouseX, mouseY, button)) {
            return;
        }
        if (finding) {
            if (findStrip.mouseClicked(mouseX, mouseY, button)) {
                return;
            }
            // A press on the page gives it the keyboard back.
            finding = mouseY < lastY + MENU_H + TOOLBAR_H + FORMAT_H;
        }
        final Font font = Minecraft.getInstance().font;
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
        if (menus.keyPressed(key, scanCode, modifiers)) {
            return true;
        }
        if (finding && findKey(key, scanCode, modifiers)) {
            return true;
        }
        status = "";
        return (modifiers & GLFW.GLFW_MOD_CONTROL) != 0 && commandKey(key) || writingKey(key);
    }

    @Override
    public boolean charTyped(final char c) {
        if (finding) {
            return findStrip.charTyped(c);
        }
        if (c < ' ' || c == FIELD) {
            return false;
        }
        if (all) {
            clearChosen();
            run = Run.TYPING;
        } else {
            step(Run.TYPING);
        }
        current().words.insert(col, c);
        col++;
        // A word at a time is what is taken back, not everything typed since the caret last moved.
        run = c == ' ' ? Run.NONE : Run.TYPING;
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

    @Override
    public boolean unsavedWork() {
        return dirty;
    }

    /** The document as it is written, saved or not, the file it is of, and where in it the caret is. */
    @Override
    public String saveState() {
        return new KeptFields().put("path", path).put("changed", dirty).put("row", row).put("column", col)
                .put("top", topParagraph).put("document", written()).write();
    }

    @Override
    public void restoreState(final String state) {
        final KeptFields kept = KeptFields.read(state);
        if (!kept.has("path")) {
            return;
        }
        if (!kept.has("document")) {
            // Too long to be told whole: the file it came from says the rest.
            openFile(kept.get("path"));
            return;
        }
        read(kept.get("document"));
        this.path = kept.get("path");
        this.dirty = kept.on("changed");
        this.row = Math.max(0, Math.min(paragraphs.size() - 1, kept.number("row", 0)));
        this.col = Math.max(0, Math.min(current().words.length(), kept.number("column", 0)));
        this.topParagraph = Math.max(0, Math.min(paragraphs.size() - 1, kept.number("top", 0)));
    }

    /** Whoever writes here too keeps the caret in the paragraph it was in, wherever that is by now. */
    @Override
    public boolean followState(final String state) {
        final String before = written();
        final String[] had = before.split("\n", -1);
        final int mine = row;
        final int along = col;
        final int from = topParagraph;
        restoreState(state);
        if (!written().equals(before)) {
            // Somebody else wrote: taking back what was done here would take their words away with it.
            forgetSteps();
        }
        if (!OffscreenDesktop.drawingFace()) {
            final String[] now = written().split("\n", -1);
            final int moved = now.length - had.length;
            // What was put in or taken out above the caret moves it, and what is below it does not.
            final boolean above = mine < had.length && mine < now.length && !had[mine].equals(now[mine])
                    && mine + moved >= 0 && mine + moved < now.length && had[mine].equals(now[mine + moved]);
            this.row = Math.max(0, Math.min(paragraphs.size() - 1, above ? mine + moved : mine));
            this.col = Math.min(along, current().words.length());
            this.topParagraph = Math.max(0, Math.min(paragraphs.size() - 1, above ? from + moved : from));
        }
        return true;
    }

    /* What a key does with Control held, whatever is written; whether it does anything. */
    private boolean commandKey(final int key) {
        switch (key) {
            case GLFW.GLFW_KEY_N -> unlessUnsaved(this::newDocument);
            case GLFW.GLFW_KEY_O -> chooseOpen();
            case GLFW.GLFW_KEY_S -> save();
            case GLFW.GLFW_KEY_P -> print();
            case GLFW.GLFW_KEY_B -> turn(BOLD);
            case GLFW.GLFW_KEY_I -> turn(ITALIC);
            case GLFW.GLFW_KEY_U -> turn(UNDERLINE);
            case GLFW.GLFW_KEY_X -> cut();
            case GLFW.GLFW_KEY_C -> copy();
            case GLFW.GLFW_KEY_V -> paste();
            case GLFW.GLFW_KEY_A -> chooseAll();
            case GLFW.GLFW_KEY_F -> openFind();
            case GLFW.GLFW_KEY_Z -> undo();
            case GLFW.GLFW_KEY_Y -> redo();
            default -> {
                return false;
            }
        }
        return true;
    }

    /* The keys that write and move the caret; whether the key is one of them. */
    private boolean writingKey(final int key) {
        switch (key) {
            case GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER -> {
                if (!clearChosen()) {
                    step(Run.NONE);
                }
                breakParagraph();
            }
            case GLFW.GLFW_KEY_BACKSPACE -> {
                if (!clearChosen()) {
                    step(Run.DELETING);
                    backspace();
                }
            }
            case GLFW.GLFW_KEY_DELETE -> {
                if (!clearChosen()) {
                    step(Run.DELETING);
                    delete();
                }
            }
            case GLFW.GLFW_KEY_LEFT -> {
                letGo();
                moveLeft();
            }
            case GLFW.GLFW_KEY_RIGHT -> {
                letGo();
                moveRight();
            }
            case GLFW.GLFW_KEY_UP -> moveTo(row - 1, col);
            case GLFW.GLFW_KEY_DOWN -> moveTo(row + 1, col);
            case GLFW.GLFW_KEY_HOME -> moveTo(row, 0);
            case GLFW.GLFW_KEY_END -> moveTo(row, Integer.MAX_VALUE);
            case GLFW.GLFW_KEY_ESCAPE -> {
                if (!all) {
                    return false;
                }
                letGo();
            }
            default -> {
                return false;
            }
        }
        return true;
    }

    /* Puts the caret in a paragraph, or as near as the document goes. */
    private void moveTo(final int paragraph, final int along) {
        letGo();
        if (paragraph >= 0 && paragraph < paragraphs.size()) {
            row = paragraph;
            col = Math.min(along, current().words.length());
        }
    }

    private void chooseAll() {
        letGo();
        all = true;
    }

    /* Nothing is chosen any more, and what is typed next is taken back apart from what was typed before. */
    private void letGo() {
        all = false;
        found = null;
        run = Run.NONE;
    }

    /* Takes the whole document away when it is chosen, for what is typed in its place; whether it was. */
    private boolean clearChosen() {
        if (!all) {
            return false;
        }
        step(Run.NONE);
        paragraphs.clear();
        paragraphs.add(new Paragraph());
        row = 0;
        col = 0;
        return true;
    }

    /*
     * Keeps the document as it is ahead of a change, for Undo. Letters typed, or deleted, one after another are one
     * change; anything else is one of its own.
     */
    private void step(final Run kind) {
        final boolean goesOn = kind != Run.NONE && kind == run;
        letGo();
        run = kind;
        dirty = true;
        if (!goesOn) {
            remember(undo);
            redo.clear();
        }
    }

    private void undo() {
        goBack(undo, redo, NOTHING_TO_UNDO);
    }

    private void redo() {
        goBack(redo, undo, NOTHING_TO_REDO);
    }

    private void remember(final Deque<Kept> steps) {
        steps.addLast(new Kept(written(), row, col));
        while (steps.size() > UNDO_DEPTH) {
            steps.removeFirst();
        }
    }

    private void goBack(final Deque<Kept> from, final Deque<Kept> other, final TextKey nothing) {
        final Kept last = from.pollLast();
        if (last == null) {
            status = GameText.resolve(nothing);
            return;
        }
        remember(other);
        letGo();
        read(last.document());
        row = Math.min(last.row(), paragraphs.size() - 1);
        col = Math.min(last.col(), current().words.length());
        dirty = true;
    }

    /* The document in place of the one shown, a line to a paragraph. */
    private void read(final String document) {
        paragraphs.clear();
        for (final String line : document.split("\n", -1)) {
            paragraphs.add(Paragraph.parse(line));
        }
    }

    /* The strip that finds words, along the page's foot. */

    private void openFind() {
        letGo();
        finding = true;
        findCount = "";
        findStrip.focus(needle);
        needle.selectAll();
    }

    /* A key while the strip is up: Enter goes to the next one, with Shift the one before, and Escape puts it away. */
    private boolean findKey(final int key, final int scanCode, final int modifiers) {
        if (key == GLFW.GLFW_KEY_ESCAPE) {
            finding = false;
            return true;
        }
        if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
            find((modifiers & GLFW.GLFW_MOD_SHIFT) != 0);
            return true;
        }
        // Only what Control does to the document reaches it from here, so nothing typed in the strip changes the page.
        return findStrip.keyPressed(key, scanCode, modifiers) || (modifiers & GLFW.GLFW_MOD_CONTROL) == 0;
    }

    private void find(final boolean back) {
        final String words = needle.edit();
        final StringBuilder text = new StringBuilder();
        int caret = 0;
        for (int i = 0; i < paragraphs.size(); i++) {
            if (i == row) {
                caret = text.length() + col;
            }
            text.append(paragraphs.get(i).words).append('\n');
        }
        final String whole = text.toString();
        final int at = back ? TextSearch.previous(whole, words, caret - words.length(), false)
                : TextSearch.next(whole, words, caret, false);
        letGo();
        if (at == TextSearch.NOWHERE) {
            findCount = words.isEmpty() ? "" : GameText.resolve(EditorTexts.NONE_FOUND);
            return;
        }
        final int total = TextSearch.count(whole, words, false);
        findCount = GameText.resolve((total == 1 ? EditorTexts.ONE_MATCH : EditorTexts.MATCHES).with(total));
        row = (int) whole.substring(0, at).chars().filter(c -> c == '\n').count();
        final int from = at - (whole.lastIndexOf('\n', at - 1) + 1);
        col = from + words.length();
        found = new Found(row, from, col);
    }

    private void renderFind(final GuiGraphics g, final UiContext ctx, final int x, final int y, final int width) {
        final Font font = ctx.font();
        final String caption = GameText.resolve(EditorMenuTexts.FIND_LABEL);
        g.fill(x, y, x + width, y + FIND_H, skin.windowBg());
        Draw.text(g, font, caption, x + 4, y + 4, skin.text());
        final int left = x + 4 + font.width(caption) + 4;
        needle.setBounds(left, y + 2, Math.min(FIND_W, x + width - 4 - left), FIND_H - 3);
        findStrip.render(g, ctx);
        final int after = left + needle.width() + 6;
        Draw.text(g, font, Texts.clip(font, findCount, x + width - 4 - after), after, y + 4, skin.dim());
    }

    /* The letters of a paragraph that are chosen, from and to; null when none are. */
    @Nullable
    private int[] marked(final int paragraph) {
        if (all) {
            return new int[] {0, paragraphs.get(paragraph).words.length()};
        }
        return found != null && found.row() == paragraph ? new int[] {found.from(), found.to()} : null;
    }

    /* What a style, a weight or an alignment is given to: every paragraph when all is chosen, or the caret's. */
    private List<Paragraph> chosen() {
        return all ? List.copyOf(paragraphs) : List.of(current());
    }

    /* Changes how the chosen paragraphs look, which stay chosen for the next change. */
    private void dress(final Consumer<Paragraph> how) {
        final boolean whole = all;
        final List<Paragraph> which = chosen();
        step(Run.NONE);
        which.forEach(how);
        all = whole;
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

    /* Cut and Copy take the whole document when it is chosen, and otherwise the paragraph the cursor is in. */
    private void cut() {
        copy();
        if (clearChosen() || current().words.isEmpty()) {
            return;
        }
        step(Run.NONE);
        current().words.setLength(0);
        col = 0;
    }

    private void copy() {
        final String words = chosen().stream().map(p -> p.words).collect(Collectors.joining("\n"));
        // An empty paragraph has nothing to copy, and would only throw away what was copied before.
        if (!words.isEmpty()) {
            Minecraft.getInstance().keyboardHandler.setClipboard(words);
        }
    }

    /* What was copied goes in at the cursor, each line break in it breaking the paragraph as Enter does. */
    private void paste() {
        final String text = Minecraft.getInstance().keyboardHandler.getClipboard();
        if (text == null || text.isEmpty()) {
            return;
        }
        if (!clearChosen()) {
            step(Run.NONE);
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
        // Bold, italic, underline and the alignment go on into the next paragraph, until they are let go.
        next.bold = p.bold;
        next.italic = p.italic;
        next.underline = p.underline;
        next.align = p.align;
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
        if (rx >= 4 && rx < 74) {
            context.open(styleLines(), lastX + 4, lastY + MENU_H + TOOLBAR_H + FORMAT_H, lastX, lastY, lastW, lastH);
        } else if (rx >= 148 && rx < 174) {
            sizeAt = (sizeAt + 1) % SIZES.length;
        } else if (rx >= 180 && rx < 222) {
            final int which = (int) ((rx - 180) / 14);
            turn(which == 0 ? BOLD : which == 1 ? ITALIC : UNDERLINE);
        } else if (rx >= 228 && rx < 228 + 14 * ALIGNS.size()) {
            final Align align = ALIGNS.get((int) ((rx - 228) / 14));
            dress(p -> p.align = align);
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
            final int[] mark = marked(i);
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
                if (mark != null) {
                    final int markFrom = Math.clamp(mark[0] + prefix.length() - consumed, 0, line.length());
                    final int markTo = Math.clamp(mark[1] + prefix.length() - consumed, 0, line.length());
                    g.fill(font.width(line.substring(0, markFrom)), -1, font.width(line.substring(0, markTo)), 9,
                            c.chosen());
                }
                final Component words = p.italic ? Component.literal(line).withStyle(ChatFormatting.ITALIC)
                        : Component.literal(line);
                Draw.text(g, font, words, 0, 0, c.ink());
                if (p.bold || p.style == Style.HEADING) {
                    Draw.text(g, font, words, 1, 0, c.ink());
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
        forgetSteps();
    }

    /* Another document has come: nothing done to the one before it is to be taken back. */
    private void forgetSteps() {
        letGo();
        undo.clear();
        redo.clear();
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

    /* Turns the bold, the italic or the underline of the paragraph the cursor is in. */
    private void turn(final TextKey what) {
        final Paragraph first = current();
        final boolean on = !(what == BOLD ? first.bold : what == ITALIC ? first.italic : first.underline);
        dress(p -> {
            if (what == BOLD) {
                p.bold = on;
            } else if (what == ITALIC) {
                p.italic = on;
            } else {
                p.underline = on;
            }
        });
    }

    private List<ContextMenu.Item> styleLines() {
        final List<ContextMenu.Item> out = new ArrayList<>();
        for (final Style style : Style.values()) {
            out.add(new ContextMenu.Item(GameText.resolve(style.label), true, () -> dress(p -> p.style = style)));
        }
        return out;
    }

    private List<ContextMenu.Item> formatLines() {
        final List<ContextMenu.Item> out = styleLines();
        out.add(ContextMenu.Item.separator());
        for (final TextKey what : List.of(BOLD, ITALIC, UNDERLINE)) {
            out.add(ProgramMenus.item(what, true, () -> turn(what)));
        }
        return out;
    }

    private List<ContextMenu.Item> editLines() {
        final boolean words = all || !current().words.isEmpty();
        return List.of(ProgramMenus.item(EditorMenuTexts.UNDO, !undo.isEmpty(), this::undo),
                ProgramMenus.item(EditorMenuTexts.REDO, !redo.isEmpty(), this::redo),
                ContextMenu.Item.separator(),
                ProgramMenus.item(CUT, words, this::cut),
                ProgramMenus.item(COPY, words, this::copy),
                ProgramMenus.item(PASTE, true, this::paste),
                ProgramMenus.item(EditorMenuTexts.SELECT_ALL, true, this::chooseAll),
                ContextMenu.Item.separator(),
                ProgramMenus.item(EditorMenuTexts.FIND, true, this::openFind));
    }

    private List<ContextMenu.Item> fileLines() {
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

    /* What the last change was, for letters typed or deleted one after another to be taken back together. */
    private enum Run {
        NONE,
        TYPING,
        DELETING
    }

    /* The document as it was before a change, and where the caret stood in it. */
    private record Kept(String document, int row, int col) {
    }

    /* Words found: the paragraph they are in, and the letters of it they are from and to. */
    private record Found(int row, int from, int to) {
    }

    /** The Writer's colours. */
    public record Colours(int around, int page, int ink, int ruler, int rulerInk, int chosen) {
    }
}
