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
import dev.jstech.computers.operation.payload.printer.PrintPayload;
import dev.jstech.computers.operation.payload.printer.PrintersPayload;
import dev.jstech.computers.operation.payload.printer.RequestPrintersPayload;
import dev.jstech.computers.os.KeptFields;
import dev.jstech.computers.os.press.PressDocument;
import dev.jstech.computers.printer.LargeScalePrinters;
import dev.jstech.computers.printer.PrintedDocument;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.TextKeys;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.client.gui.component.TypedText;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.client.gui.logic.TextDocument;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextBounds;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * QuartzPress, the page layout program of Quince's PowerPC years (computers/docs/design/programs.md): a publication of
 * pages laid out from two masters, its boxes chosen with the tools and typed into with the content tool, the
 * Measurements palette showing the chosen box and its weight, the Layout palette its pages. Print sends it to a Large
 * Scale Printer as a bound book, as many copies as asked, or to a printer of pages as its words.
 */
@PaletteHolder
@TextHolder
public final class QuartzPressApp implements IMenuedApp, CodeFileReplies.IReader {

    private final IHostAddress host;
    private final FileDialog dialog;
    private final ProgramMenus menus = ProgramMenus.of(this, "quartzpress",
            List.of(FILE, EDIT, STYLE, ITEM, PAGE, VIEW), this::menuItems);
    private PressDocument doc = PressDocument.blank();
    /*
     * The publication as it was last on the disk, or as it began: one unlike it has work that is not saved. Null for
     * one found with changes on a machine left on, which nobody here knows the disk's own of.
     */
    @Nullable
    private PressDocument kept = doc;
    /* What the machine is writing, the oldest first, so its answer is held against what was really sent. */
    private final Deque<PressDocument> saving = new ArrayDeque<>();
    private int page;
    private Box chosen = Box.BODY;
    /* The words of a box as they are written, which box of which page they are, and its lines as last drawn. */
    private final TextDocument writing = new TextDocument();
    @Nullable
    private Box writtenIn;
    private int writtenOn;
    private final List<Drawn> drawn = new ArrayList<>();
    private int tool = 1;
    private boolean full;
    private String path = "";
    private String status = "";
    private boolean printing;
    private Tab tab = Tab.SETUP;
    private List<PrintersPayload.Row> printers = List.of();
    private boolean listed;
    private int printer;
    private final TypedText copies = new TypedText(2, Character::isDigit);
    private int paper;
    private int binding;
    private OsSkin skin = OsSkin.fallback();
    private final AppIcons icons = new AppIcons("quartzpress");
    private int lastX;
    private int lastY;
    private int lastW;
    private int lastH;

    private static final int MENU_H = 11;
    private static final int MEAS_H = 16;
    private static final int TOOLS_W = 16;
    private static final int TOOL_H = 13;
    private static final int TOOLS = 10;
    private static final int LAYOUT_W = 72;
    private static final int RULER = 6;
    private static final int SHEET_W = 300;
    private static final int SHEET_H = 186;
    private static final int MOST_COPIES = 99;
    private static final int COPIES_W = 22;
    /* What is selected on the page is washed in the guides' colour, about a third as strong. */
    private static final int RGB = 0xFFFFFF;
    private static final int SELECTED = 0x60 << 24;
    private static final String UNTITLED = "Untitled.qxd";
    /* The tools' pictures, in the palette's order. */
    private static final List<String> TOOL_PICTURES = List.of("item", "content", "rotate", "zoom", "text_box",
            "picture_box", "oval", "line", "linking", "bezier");
    private static final int TOOL_ICON = 11;
    private static final String[] PAPERS = {"A4, 80 g", "A4, 100 g", "Letter, 80 g"};
    /** The page layout's colours: the desk round the page, the page, its ink, the guides, the pictures' colours. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "program/quartzpress",
            new Colours(0xFFC0C0C0, 0xFFFFFFFF, 0xFF000000, 0xFF8090E0, 0xFFE0E0E0, 0xFF303A90, 0xFF909090,
                    0xFF90C0F0, 0xFF4E8A3C, 0xFF5EA040, 0xFFF0D050, 0xFF14183A, 0xFFE8E8D0, 0xFFE0C080, 0xFF3C7A2C));

    private static final TextKey FILE = TextKey.of("jsc.quartzpress.file", "File");
    private static final TextKey EDIT = TextKey.of("jsc.quartzpress.edit", "Edit");
    private static final TextKey STYLE = TextKey.of("jsc.quartzpress.style", "Style");
    private static final TextKey ITEM = TextKey.of("jsc.quartzpress.item", "Item");
    private static final TextKey PAGE = TextKey.of("jsc.quartzpress.page", "Page");
    private static final TextKey VIEW = TextKey.of("jsc.quartzpress.view", "View");
    private static final TextKey NEW = TextKey.of("jsc.quartzpress.new", "New");
    private static final TextKey OPEN = TextKey.of("jsc.quartzpress.open", "Open...");
    private static final TextKey SAVE = TextKey.of("jsc.quartzpress.save", "Save");
    private static final TextKey SAVE_AS = TextKey.of("jsc.quartzpress.save_as", "Save as...");
    private static final TextKey PRINT_MENU = TextKey.of("jsc.quartzpress.print_menu", "Print...");
    private static final TextKey CLOSE = TextKey.of("jsc.quartzpress.close", "Close");
    private static final TextKey CLEAR = TextKey.of("jsc.quartzpress.clear", "Clear");
    private static final TextKey BOLD = TextKey.of("jsc.quartzpress.bold", "Bold");
    private static final TextKey ITALIC = TextKey.of("jsc.quartzpress.italic", "Italic");
    private static final TextKey UNDERLINE = TextKey.of("jsc.quartzpress.underline", "Underline");
    private static final TextKey NEXT_PICTURE = TextKey.of("jsc.quartzpress.next_picture", "Get Picture");
    private static final TextKey INSERT_A = TextKey.of("jsc.quartzpress.insert_a", "Insert page from master A");
    private static final TextKey INSERT_B = TextKey.of("jsc.quartzpress.insert_b", "Insert page from master B");
    private static final TextKey DELETE_PAGE = TextKey.of("jsc.quartzpress.delete_page", "Delete page");
    private static final TextKey PREVIOUS = TextKey.of("jsc.quartzpress.previous", "Previous page");
    private static final TextKey NEXT = TextKey.of("jsc.quartzpress.next", "Next page");
    private static final TextKey ACTUAL = TextKey.of("jsc.quartzpress.actual", "Actual size");
    private static final TextKey FIT = TextKey.of("jsc.quartzpress.fit", "Fit in window");
    private static final TextKey LAYOUT = TextKey.of("jsc.quartzpress.layout", "Layout");
    private static final TextKey MASTERS = TextKey.of("jsc.quartzpress.masters", "Masters");
    private static final TextKey PAGE_OF = TextKey.of("jsc.quartzpress.page_of", "Page %s of %s");
    private static final TextKey ZOOM_PAGE = TextKey.of("jsc.quartzpress.zoom_page", "%s  Page %s");
    private static final TextKey FONT_NAME = TextKey.of("jsc.quartzpress.font_name", "Charter");
    private static final TextKey HEADLINE_HINT = TextKey.of("jsc.quartzpress.headline_hint", "Headline");
    private static final TextKey BODY_HINT = TextKey.of("jsc.quartzpress.body_hint",
            "Choose the content tool and type the story here.");
    private static final TextKey OPENED = TextKey.of("jsc.quartzpress.opened", "Opened %s");
    private static final TextKey TOO_LONG = TextKey.of("jsc.quartzpress.too_long",
            "The publication is too long to save here.");
    private static final TextKey TOO_LONG_TO_PRINT = TextKey.of("jsc.quartzpress.too_long_to_print",
            "The publication is too long to print. Take some pages out.");
    private static final TextKey DISCARD_CHANGES = TextKey.of("jsc.quartzpress.discard_changes",
            "This publication has changes that are not saved. Go on and lose them?");
    private static final TextKey DOCUMENTS = TextKey.of("jsc.quartzpress.documents", "QuartzPress documents");
    private static final TextKey PRINT = TextKey.of("jsc.quartzpress.print", "Print");
    private static final TextKey PRINT_STYLE = TextKey.of("jsc.quartzpress.print_style", "Print Style:");
    private static final TextKey DOCUMENT = TextKey.of("jsc.quartzpress.document", "Document");
    private static final TextKey COPIES = TextKey.of("jsc.quartzpress.copies", "Copies:");
    private static final TextKey PAGES = TextKey.of("jsc.quartzpress.pages", "Pages:");
    private static final TextKey ALL = TextKey.of("jsc.quartzpress.all", "All");
    private static final TextKey TAB_DOCUMENT = TextKey.of("jsc.quartzpress.tab.document", "Document");
    private static final TextKey TAB_SETUP = TextKey.of("jsc.quartzpress.tab.setup", "Setup");
    private static final TextKey TAB_OUTPUT = TextKey.of("jsc.quartzpress.tab.output", "Output");
    private static final TextKey TAB_OPTIONS = TextKey.of("jsc.quartzpress.tab.options", "Options");
    private static final TextKey TAB_PREVIEW = TextKey.of("jsc.quartzpress.tab.preview", "Preview");
    private static final TextKey PRINTER = TextKey.of("jsc.quartzpress.printer", "Printer:");
    private static final TextKey WHERE = TextKey.of("jsc.quartzpress.where", "Where:");
    private static final TextKey PAPER = TextKey.of("jsc.quartzpress.paper", "Paper:");
    private static final TextKey BINDING = TextKey.of("jsc.quartzpress.binding", "Binding:");
    private static final TextKey COVER = TextKey.of("jsc.quartzpress.cover", "Cover:");
    private static final TextKey COVER_VALUE = TextKey.of("jsc.quartzpress.cover_value", "250 g, gloss");
    private static final TextKey PERFECT = TextKey.of("jsc.quartzpress.binding.perfect", "Perfect bound");
    private static final TextKey SADDLE = TextKey.of("jsc.quartzpress.binding.saddle", "Saddle stitched");
    private static final TextKey SPIRAL = TextKey.of("jsc.quartzpress.binding.spiral", "Spiral bound");
    private static final TextKey LOOSE = TextKey.of("jsc.quartzpress.binding.loose", "Loose sheets");
    private static final TextKey LOOKING = TextKey.of("jsc.quartzpress.looking", "Looking for printers...");
    private static final TextKey NO_PRINTER = TextKey.of("jsc.quartzpress.no_printer",
            "No printer is connected to this computer.");
    private static final TextKey ON_PORT = TextKey.of("jsc.quartzpress.on_port", "On the %s");
    private static final TextKey BOOKS = TextKey.of("jsc.quartzpress.books", "%s pages x %s = %s books");
    private static final TextKey SHEETS = TextKey.of("jsc.quartzpress.sheets", "%s pages x %s = %s sheets");
    private static final TextKey PAGE_SETUP = TextKey.of("jsc.quartzpress.page_setup", "Page Setup...");
    private static final TextKey CANCEL = TextKey.of("jsc.quartzpress.cancel", "Cancel");
    private static final TextKey DOCUMENT_FACTS = TextKey.of("jsc.quartzpress.document_facts",
            "%s pages, facing pages, %s");
    private static final TextKey OUTPUT_FACTS = TextKey.of("jsc.quartzpress.output_facts",
            "Composite, 2400 dpi, 133 lines per inch");
    private static final TextKey OPTIONS_FACTS = TextKey.of("jsc.quartzpress.options_facts",
            "Full resolution pictures, crop marks off, bleed 3 mm");
    private static final TextKey SENT = TextKey.of("jsc.quartzpress.sent", "Sent %s to the printer.");
    private static final TextKey TITLE_PROGRAM = TextKey.of("jsc.quartzpress.program", "QuartzPress");
    /* The bindings a Large Scale Printer is asked for, in the order the box turns through them. */
    private static final List<TextKey> BINDINGS = List.of(PERFECT, SADDLE, SPIRAL, LOOSE);

    public QuartzPressApp(final IHostAddress host) {
        this.host = host;
        this.dialog = new FileDialog(host, this);
        this.copies.set("1");
    }

    public IHostAddress host() {
        return host;
    }

    /** The printers the machine answered with, for the print sheet: a Large Scale Printer first, as it binds books. */
    public void onPrinters(final List<PrintersPayload.Row> rows) {
        final List<PrintersPayload.Row> sorted = new ArrayList<>();
        rows.stream().filter(QuartzPressApp::books).forEach(sorted::add);
        rows.stream().filter(row -> !books(row)).forEach(sorted::add);
        this.printers = List.copyOf(sorted);
        this.printer = 0;
        this.listed = true;
    }

    @Override
    public String title() {
        return path.isEmpty() ? UNTITLED : leaf(path);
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
        // Opening replaces the whole publication, so work not yet saved only goes when the player says so.
        unlessUnsaved(() -> {
            CodeFileReplies.expectContent(this, file);
            PacketDistributor.sendToServer(new RequestFileContentPayload(host, file));
        });
    }

    @Override
    public void onContent(final String file, final String content, final boolean exists) {
        this.path = file;
        this.doc = PressDocument.read(content);
        this.kept = doc;
        this.page = 0;
        this.status = GameText.resolve(OPENED.with(leaf(file)));
    }

    @Override
    public void onContentTooLarge(final String file) {
        status = GameText.resolve(TOO_LONG);
    }

    @Override
    public void onSaved(final boolean ok, final Text message) {
        status = GameText.resolve(message);
        final PressDocument sent = saving.pollFirst();
        // What was typed after the save was sent is not on the disk, so a publication changed since is still unsaved.
        if (ok && doc.equals(sent)) {
            kept = doc;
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
        renderTools(g, font, c, x + 2, y + MENU_H + 2);
        renderDocument(g, font, c, x + TOOLS_W + 4, y + MENU_H + 2, width - TOOLS_W - LAYOUT_W - 8,
                height - MENU_H - MEAS_H - 4);
        renderLayout(g, font, c, x + width - LAYOUT_W - 2, y + MENU_H + 2, LAYOUT_W, height - MENU_H - MEAS_H - 4);
        renderMeasurements(g, font, c, x, y + height - MEAS_H, width);
        menus.render(g, new UiContext(skin, font, mouseX, mouseY, partialTick), x, y, width, height);
        if (printing) {
            renderSheet(g, font, c, x + (width - SHEET_W) / 2, y + (height - SHEET_H) / 2);
        }
    }

    @Override
    public ProgramMenus menus() {
        return menus;
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        if (printing) {
            clickSheet(mouseX - lastX - (lastW - SHEET_W) / 2.0, mouseY - lastY - (lastH - SHEET_H) / 2.0);
            return;
        }
        if (menus.clicked(mouseX, mouseY, button)) {
            return;
        }
        final Font font = Minecraft.getInstance().font;
        if (mouseX < lastX + TOOLS_W + 2) {
            final int index = (int) ((mouseY - lastY - MENU_H - 4) / TOOL_H);
            if (index >= 0 && index < TOOLS) {
                tool = index;
                if (index == 3) {
                    full = !full;
                }
            }
            return;
        }
        if (mouseX >= lastX + lastW - LAYOUT_W - 2) {
            clickLayout(mouseX, mouseY);
            return;
        }
        if (mouseY >= lastY + lastH - MEAS_H) {
            clickMeasurements(mouseX);
            return;
        }
        for (final Box box : Box.values()) {
            final int[] r = rect(box);
            if (r != null && mouseX >= r[0] && mouseX < r[0] + r[2] && mouseY >= r[1] && mouseY < r[1] + r[3]) {
                if (box == chosen && typing()) {
                    placeCaret(font, mouseX, mouseY);
                }
                chosen = box;
                if (box == Box.PICTURE && tool == 5) {
                    doc = doc.withPage(page, doc.pages().get(page).withNextPicture());
                }
                return;
            }
        }
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        if (menus.keyPressed(key, scanCode, modifiers)) {
            return true;
        }
        if (printing) {
            if (key == GLFW.GLFW_KEY_ESCAPE) {
                closeSheet();
            } else if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
                print();
            } else {
                copies.press(key, modifiers);
            }
            return true;
        }
        final boolean ctrl = (modifiers & GLFW.GLFW_MOD_CONTROL) != 0;
        if (ctrl && key == GLFW.GLFW_KEY_S) {
            save();
            return true;
        }
        if (ctrl && key == GLFW.GLFW_KEY_P) {
            openSheet();
            return true;
        }
        if (key == GLFW.GLFW_KEY_PAGE_DOWN) {
            page = Math.min(doc.pages().size() - 1, page + 1);
            return true;
        }
        if (key == GLFW.GLFW_KEY_PAGE_UP) {
            page = Math.max(0, page - 1);
            return true;
        }
        if (!typing()) {
            return false;
        }
        if (key == GLFW.GLFW_KEY_ESCAPE) {
            return false;
        }
        // Only the body has more lines than one.
        if (chosen == Box.BODY || key != GLFW.GLFW_KEY_ENTER && key != GLFW.GLFW_KEY_KP_ENTER) {
            TextKeys.pressed(writing(), key, modifiers, this::written);
        }
        return true;
    }

    @Override
    public boolean charTyped(final char ch) {
        if (ch < ' ') {
            return false;
        }
        if (printing) {
            copies.type(ch);
            return true;
        }
        if (!typing()) {
            return false;
        }
        TextKeys.typed(writing(), ch, this::written);
        return true;
    }

    @Override
    public boolean takesTyping() {
        return printing || typing();
    }

    @Override
    public boolean wantsEscape() {
        return printing || menus.isOpen();
    }

    @Override
    public void onClosed() {
        CodeFileReplies.forget(this);
        PrintReplies.forget(this);
    }

    @Override
    public boolean unsavedWork() {
        return !doc.equals(kept);
    }

    /** The publication as it is laid out, saved or not, the file it is of, and the page in front. */
    @Override
    public String saveState() {
        return new KeptFields().put("path", path).put("changed", !doc.equals(kept)).put("page", page)
                .put("publication", doc.write()).write();
    }

    @Override
    public void restoreState(final String state) {
        final KeptFields told = KeptFields.read(state);
        if (!told.has("path")) {
            return;
        }
        if (!told.has("publication")) {
            // Too long to be told whole: the file it came from says the rest.
            openFile(told.get("path"));
            return;
        }
        this.path = told.get("path");
        this.doc = PressDocument.read(told.get("publication"));
        // One with changes is of nothing the disk has, so it is kept as different from whatever that is.
        this.kept = told.on("changed") ? null : doc;
        this.page = Math.max(0, Math.min(doc.pages().size() - 1, told.number("page", 0)));
    }

    @Override
    public boolean followState(final String state) {
        restoreState(state);
        return true;
    }

    /* Typing goes into the chosen text box while the content tool or the text box tool is in hand. */
    private boolean typing() {
        return (tool == 1 || tool == 4) && chosen.text;
    }

    private String textOf(final Box box) {
        return box.read.apply(doc, page);
    }

    private void setText(final Box box, final String value) {
        doc = box.write.apply(doc, page, value);
    }

    /* The words of the chosen box as they are being written, with the caret and what is selected in them. */
    private TextDocument writing() {
        final String now = textOf(chosen);
        if (writtenIn != chosen || writtenOn != page) {
            writtenIn = chosen;
            writtenOn = page;
            writing.setText(now);
            writing.setCursor(Integer.MAX_VALUE, Integer.MAX_VALUE);
        } else {
            writing.follow(now);
        }
        return writing;
    }

    private void written() {
        // What is pasted in a box of one line comes as one.
        setText(chosen, chosen == Box.BODY ? writing.text() : writing.text().replace('\n', ' '));
        status = "";
    }

    private int offsetOf(final int line, final int column) {
        int at = column;
        for (int i = 0; i < line; i++) {
            at += writing.line(i).length() + 1;
        }
        return at;
    }

    /* Puts the caret where a click landed on the words of the chosen box. */
    private void placeCaret(final Font font, final double mouseX, final double mouseY) {
        for (final Drawn line : drawn) {
            if (mouseY < line.y() || mouseY >= line.y() + line.height() || mouseX < line.x()
                    || mouseX >= line.x() + line.width()) {
                continue;
            }
            int column = 0;
            while (column < line.text().length() && line.x() + line.across(font, column + 1) <= mouseX + 1) {
                column++;
            }
            int left = line.start() + column;
            int row = 0;
            final TextDocument words = writing();
            while (row < words.lineCount() - 1 && left > words.line(row).length()) {
                left -= words.line(row).length() + 1;
                row++;
            }
            words.setCursor(row, left);
            return;
        }
    }

    /* What is selected in the chosen box, and the caret, over the lines it was just drawn in. */
    private void marks(final GuiGraphics g, final Font font, final Colours c) {
        final TextDocument words = writing();
        final int caret = offsetOf(words.cursorLine(), words.cursorCol());
        final int from = words.hasSelection() ? offsetOf(words.selectionStart().line(), words.selectionStart().col())
                : 0;
        final int to = words.hasSelection() ? offsetOf(words.selectionEnd().line(), words.selectionEnd().col()) : 0;
        Drawn at = null;
        for (final Drawn line : drawn) {
            final int first = Math.max(0, from - line.start());
            final int last = Math.min(line.text().length(), to - line.start());
            if (last > first) {
                g.fill(line.x() + line.across(font, first), line.y(), line.x() + line.across(font, last),
                        line.y() + line.height(), c.guide() & RGB | SELECTED);
            }
            at = line.start() <= caret ? line : at;
        }
        if (at != null && TypedText.blinks()) {
            final int x = at.x() + at.across(font, Math.min(at.text().length(), caret - at.start()));
            g.fill(x, at.y(), x + 1, at.y() + at.height(), c.ink());
        }
    }

    /* The tools, one above another: item, content, rotate, zoom, text box, picture box, oval, line, linking, bezier. */
    private void renderTools(final GuiGraphics g, final Font font, final Colours c, final int x, final int y) {
        skin.panel(g, x, y, TOOLS_W, TOOLS * TOOL_H + 6);
        for (int i = 0; i < TOOLS; i++) {
            final int ty = y + 3 + i * TOOL_H;
            // The tool in hand is pressed in, its picture on the page's colour inside a frame.
            if (i == tool) {
                g.fill(x + 1, ty, x + TOOLS_W - 1, ty + TOOL_H - 1, c.page());
                Draw.outline(g, x + 1, ty, TOOLS_W - 2, TOOL_H - 1, c.select());
            }
            icons.draw(g, TOOL_PICTURES.get(i), skin.iconSet(), x + (TOOLS_W - TOOL_ICON) / 2, ty + 1, TOOL_ICON);
        }
    }

    /* The document window: the rulers, the grey of the desk and the page on it, scaled to the zoom. */
    private void renderDocument(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                                final int w, final int h) {
        g.fill(x, y, x + w, y + h, c.desk());
        g.fill(x, y, x + w, y + RULER, c.page());
        g.fill(x, y, x + RULER, y + h, c.page());
        for (int tx = x + RULER; tx < x + w; tx += 4) {
            g.fill(tx, y + ((tx - x) / 4 % 4 == 0 ? 1 : 3), tx + 1, y + RULER, c.ink());
        }
        for (int ty = y + RULER; ty < y + h; ty += 4) {
            g.fill(x + ((ty - y) / 4 % 4 == 0 ? 1 : 3), ty, x + RULER, ty + 1, c.ink());
        }
        final int[] p = pageRect(x, y, w, h);
        g.fill(p[0] + 3, p[1] + 3, p[0] + p[2] + 3, p[1] + p[3] + 3, c.shade());
        g.fill(p[0], p[1], p[0] + p[2], p[1] + p[3], c.page());
        Draw.outline(g, p[0], p[1], p[2], p[3], c.ink());
        Draw.outline(g, p[0] + 4, p[1] + 4, p[2] - 8, p[3] - 8, c.guide());
        renderPage(g, font, c);
        final String zoom = GameText.resolve(ZOOM_PAGE.with(full ? "100%" : "75%", page + 1));
        g.fill(x + RULER, y + h - 10, x + RULER + font.width(zoom) + 6, y + h, c.panel());
        Draw.text(g, font, zoom, x + RULER + 3, y + h - 9, c.ink());
        if (!status.isEmpty()) {
            Draw.text(g, font, Texts.clip(font, status, w - font.width(zoom) - 20), x + RULER + font.width(zoom) + 12,
                    y + h - 9, c.ink());
        }
    }

    /* The boxes of the page as its master lays them out, the chosen one with its handles. */
    private void renderPage(final GuiGraphics g, final Font font, final Colours c) {
        final PressDocument.Page p = doc.pages().get(page);
        drawn.clear();
        final int[] mast = rect(Box.MASTHEAD);
        if (mast != null) {
            scaled(g, font, doc.masthead(), mast[0], mast[1], 2F, doc.styled(PressDocument.MASTHEAD, 'b'),
                    doc.styled(PressDocument.MASTHEAD, 'u'), c.ink(), mast[2]);
            this.drawnIn(Box.MASTHEAD, new Drawn(doc.masthead(), 0, mast[0], mast[1], mast[2], 18, 2F, false));
            final int[] sub = rect(Box.SUBTITLE);
            this.drawnIn(Box.SUBTITLE, new Drawn(doc.subtitle(), 0, sub[0], sub[1], sub[2], 7, 0.7F, true));
            scaled(g, font, spaced(doc.subtitle()), sub[0], sub[1], 0.7F, doc.styled(PressDocument.SUBTITLE, 'b'),
                    doc.styled(PressDocument.SUBTITLE, 'u'), c.ink(), sub[2]);
            g.fill(sub[0], sub[1] + sub[3], sub[0] + sub[2], sub[1] + sub[3] + 1, c.ink());
        }
        final int[] pic = rect(Box.PICTURE);
        if (pic != null) {
            renderPicture(g, c, p.picture(), pic[0], pic[1], pic[2], pic[3]);
        }
        final int[] head = rect(Box.HEADLINE);
        final String headline = p.headline().isEmpty() ? GameText.resolve(HEADLINE_HINT) : p.headline();
        scaled(g, font, headline, head[0], head[1] + 1, 1F, doc.styled(PressDocument.HEADLINE, 'b'),
                doc.styled(PressDocument.HEADLINE, 'u'), p.headline().isEmpty() ? c.shade() : c.ink(), head[2]);
        this.drawnIn(Box.HEADLINE, new Drawn(p.headline(), 0, head[0], head[1] + 1, head[2], 9, 1F, false));
        final int[] body = rect(Box.BODY);
        final String text = p.body().isEmpty() ? GameText.resolve(BODY_HINT) : p.body();
        final float scale = full ? 0.65F : 0.5F;
        final int columns = p.master() == PressDocument.Master.A ? 2 : 1;
        final int gutter = 4;
        final int colW = (body[2] - gutter * (columns - 1)) / columns;
        final List<String> lines = new ArrayList<>();
        // Where each line starts in the body, which the caret and what is selected are told by.
        final List<Integer> starts = new ArrayList<>();
        int start = 0;
        for (final String para : text.split("\n", -1)) {
            for (final String line : wrap(font, para, (int) (colW / scale))) {
                lines.add(line);
                starts.add(start);
                start += line.length();
            }
            start++;
        }
        final int lineH = Math.max(1, (int) (10 * scale));
        final int perColumn = Math.max(1, body[3] / lineH);
        for (int i = 0; i < lines.size() && i < perColumn * columns; i++) {
            final int col = i / perColumn;
            final int lx = body[0] + col * (colW + gutter);
            final int ly = body[1] + (i % perColumn) * lineH;
            scaled(g, font, lines.get(i), lx, ly, scale, doc.styled(PressDocument.BODY, 'b'),
                    doc.styled(PressDocument.BODY, 'u'), p.body().isEmpty() ? c.shade() : c.ink(), colW);
            this.drawnIn(Box.BODY, new Drawn(p.body().isEmpty() ? "" : lines.get(i), starts.get(i), lx, ly, colW, lineH,
                    scale, false));
        }
        if (typing() && !printing) {
            marks(g, font, c);
        }
        final int[] r = rect(chosen);
        if (r != null) {
            Draw.outline(g, r[0] - 1, r[1] - 1, r[2] + 2, r[3] + 2, c.guide());
            for (final int[] at : new int[][] {{r[0], r[1]}, {r[0] + r[2], r[1]}, {r[0], r[1] + r[3]},
                    {r[0] + r[2], r[1] + r[3]}, {r[0] + r[2] / 2, r[1]}, {r[0] + r[2] / 2, r[1] + r[3]}}) {
                g.fill(at[0] - 1, at[1] - 1, at[0] + 2, at[1] + 2, c.ink());
            }
        }
    }

    /* Remembers a line of the chosen box as it is drawn, for the caret and the clicks. */
    private void drawnIn(final Box box, final Drawn line) {
        if (box == chosen) {
            drawn.add(line);
        }
    }

    /* A picture box's picture: an empty box crossed through, a day over the plains, a night, or a desert. */
    private static void renderPicture(final GuiGraphics g, final Colours c, final int picture, final int x,
                                      final int y, final int w, final int h) {
        if (picture == 0) {
            // An empty picture box is crossed corner to corner, as the program draws one with nothing in it.
            Draw.outline(g, x, y, w, h, c.ink());
            for (int i = 0; i < w; i++) {
                final int down = i * (h - 1) / Math.max(1, w - 1);
                g.fill(x + i, y + down, x + i + 1, y + down + 1, c.ink());
                g.fill(x + i, y + h - 1 - down, x + i + 1, y + h - down, c.ink());
            }
            return;
        }
        final int horizon = y + h * 3 / 5;
        final int sky = picture == 2 ? c.night() : c.sky();
        g.fill(x, y, x + w, horizon, sky);
        g.fill(x, horizon, x + w, y + h, picture == 3 ? c.sand() : c.grass());
        if (picture == 3) {
            for (int cx = x + w / 6; cx < x + w; cx += w / 3) {
                g.fill(cx, horizon - h / 4, cx + 3, horizon + 2, c.cactus());
                g.fill(cx - 3, horizon - h / 6, cx, horizon - h / 6 + 2, c.cactus());
            }
        } else {
            final int hillW = Math.max(4, w / 7);
            for (int i = 0; i < 7; i++) {
                final int top = horizon - (h / 6) - (i * 7 % 5) * h / 30;
                g.fill(x + 2 + i * hillW, top, x + 2 + i * hillW + hillW - 2, horizon, c.hill());
            }
        }
        final int sunX = x + w * 2 / 3;
        g.fill(sunX, y + h / 8, sunX + h / 6, y + h / 8 + h / 6, picture == 2 ? c.moon() : c.sun());
    }

    /* The Layout palette: the masters, then the pages, the first alone and the rest in spreads. */
    private void renderLayout(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                              final int w, final int h) {
        skin.panel(g, x, y, w, h);
        final String title = GameText.resolve(LAYOUT);
        Draw.text(g, font, title, x + (w - font.width(title)) / 2, y + 2, skin.text());
        g.fill(x + 2, y + 12, x + w - 2, y + 30, c.panel());
        pageIcon(g, font, c, x + 4, y + 14, PressDocument.Master.A.letter(), false);
        pageIcon(g, font, c, x + 16, y + 14, PressDocument.Master.B.letter(), false);
        Draw.text(g, font, Texts.clip(font, GameText.resolve(MASTERS), w - 32), x + 29, y + 17, c.ink());
        final int top = y + 34;
        final int rows = Math.max(1, (h - 50) / 22);
        final int first = firstRow(rows);
        for (int i = 0; i < doc.pages().size(); i++) {
            final int row = (i + 1) / 2 - first;
            if (row < 0 || row >= rows) {
                continue;
            }
            final int px = i == 0 ? x + w / 2 + 1 : x + w / 2 + (i % 2 == 1 ? -13 : 1);
            final int py = top + row * 22;
            pageIcon(g, font, c, px, py, doc.pages().get(i).master().letter(), i == page);
            final String n = String.valueOf(i + 1);
            Draw.text(g, font, n, px + 6 - font.width(n) / 2, py + 13, c.ink());
        }
        Draw.text(g, font, Texts.clip(font, GameText.resolve(PAGE_OF.with(page + 1, doc.pages().size())), w - 6),
                x + 3, y + h - 10, skin.text());
    }

    private static void pageIcon(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                                 final String letter, final boolean on) {
        g.fill(x, y, x + 11, y + 13, on ? c.select() : c.page());
        Draw.outline(g, x, y, 11, 13, c.ink());
        Draw.text(g, font, letter, x + 3, y + 3, on ? c.page() : c.ink());
    }

    private void clickLayout(final double mouseX, final double mouseY) {
        final int x = lastX + lastW - LAYOUT_W - 2;
        final int y = lastY + MENU_H + 2;
        if (mouseY >= y + 14 && mouseY < y + 27) {
            if (mouseX >= x + 4 && mouseX < x + 15) {
                doc = doc.withPage(page, doc.pages().get(page).withMaster(PressDocument.Master.A));
            } else if (mouseX >= x + 16 && mouseX < x + 27) {
                doc = doc.withPage(page, doc.pages().get(page).withMaster(PressDocument.Master.B));
            }
            return;
        }
        final int h = lastH - MENU_H - MEAS_H - 4;
        final int rows = Math.max(1, (h - 50) / 22);
        final int first = firstRow(rows);
        for (int i = 0; i < doc.pages().size(); i++) {
            final int row = (i + 1) / 2 - first;
            final int px = i == 0 ? x + LAYOUT_W / 2 + 1 : x + LAYOUT_W / 2 + (i % 2 == 1 ? -13 : 1);
            final int py = y + 34 + row * 22;
            if (row >= 0 && row < rows && mouseX >= px && mouseX < px + 11 && mouseY >= py && mouseY < py + 13) {
                page = i;
                return;
            }
        }
    }

    /* The first row of spreads the palette shows, so the page open is always among them. */
    private int firstRow(final int rows) {
        final int row = (page + 1) / 2;
        return Math.max(0, row - rows + 1);
    }

    /* The Measurements palette: the chosen box's place and size in picas, its font and size, and its weight. */
    private void renderMeasurements(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                                    final int width) {
        skin.panel(g, x, y, width, MEAS_H);
        final int[] r = rect(chosen);
        final int[] p = pageRect(lastX + TOOLS_W + 4, lastY + MENU_H + 2, lastW - TOOLS_W - LAYOUT_W - 8,
                lastH - MENU_H - MEAS_H - 4);
        int fx = x + 4;
        final String[] labels = {"X:", "Y:", "W:", "H:"};
        final int[] values = r == null ? new int[4] : new int[] {r[0] - p[0], r[1] - p[1], r[2], r[3]};
        for (int i = 0; i < 4; i++) {
            Draw.text(g, font, labels[i], fx, y + 4, skin.text());
            fx += font.width(labels[i]) + 2;
            skin.field(g, fx, y + 2, 30, 12, false);
            Draw.text(g, font, picas(values[i]), fx + 2, y + 4, skin.text());
            fx += 34;
        }
        if (!chosen.text) {
            return;
        }
        skin.field(g, fx, y + 2, 46, 12, false);
        Draw.text(g, font, Texts.clip(font, GameText.resolve(FONT_NAME), 42), fx + 2, y + 4, skin.text());
        fx += 50;
        skin.field(g, fx, y + 2, 30, 12, false);
        Draw.text(g, font, chosen.points + " pt", fx + 2, y + 4, skin.text());
        fx += 34;
        for (final char flag : new char[] {'b', 'i', 'u'}) {
            skin.button(g, font, fx, y + 2, 12, 12, String.valueOf(Character.toUpperCase(flag)), false,
                    doc.styled(chosen.styleId, flag), false);
            fx += 13;
        }
    }

    private void clickMeasurements(final double mouseX) {
        if (!chosen.text) {
            return;
        }
        final Font font = Minecraft.getInstance().font;
        int fx = lastX + 4;
        for (final String label : new String[] {"X:", "Y:", "W:", "H:"}) {
            fx += font.width(label) + 2 + 34;
        }
        fx += 50 + 34;
        final int which = (int) ((mouseX - fx) / 13);
        if (mouseX >= fx && which >= 0 && which < 3) {
            doc = doc.toggled(chosen.styleId, "biu".charAt(which));
        }
    }

    /* The print sheet: style, copies and pages over the tabs, Setup's printer, paper, binding and cover by default. */
    private void renderSheet(final GuiGraphics g, final Font font, final Colours c, final int x, final int y) {
        skin.panel(g, x, y, SHEET_W, SHEET_H);
        final String title = GameText.resolve(PRINT);
        Draw.text(g, font, title, x + (SHEET_W - font.width(title)) / 2, y + 3, skin.text());
        Draw.text(g, font, GameText.resolve(PRINT_STYLE), x + 8, y + 18, skin.text());
        combo(g, font, x + 70, y + 16, 90, GameText.resolve(DOCUMENT));
        Draw.text(g, font, GameText.resolve(COPIES), x + 8, y + 34, skin.text());
        skin.field(g, x + 50, y + 32, 26, 12, true);
        copies.draw(g, font, x + 53, y + 34, COPIES_W, skin.text(), TypedText.blinks());
        Draw.text(g, font, GameText.resolve(PAGES), x + 100, y + 34, skin.text());
        combo(g, font, x + 136, y + 32, 50, GameText.resolve(ALL));
        int tx = x + 8;
        for (final Tab one : Tab.values()) {
            final String label = GameText.resolve(one.label);
            final int tw = font.width(label) + 8;
            skin.tab(g, font, tx, y + 50, tw, 12, label, one == tab);
            tx += tw + 1;
        }
        final int px = x + 8;
        final int py = y + 66;
        g.fill(px, py, px + SHEET_W - 16, py + 92, skin.panelBg());
        Draw.outline(g, px, py, SHEET_W - 16, 92, skin.edge());
        if (tab == Tab.SETUP) {
            renderSetup(g, font, c, px, py);
        } else if (tab == Tab.PREVIEW) {
            renderBookPreview(g, font, c, px + (SHEET_W - 16 - 110) / 2, py + 4);
        } else {
            Draw.text(g, font, Texts.clip(font, GameText.resolve(tab.facts.with(doc.pages().size(), PAPERS[paper])),
                    SHEET_W - 28), px + 6, py + 8, skin.text());
        }
        skin.button(g, font, x + 8, y + SHEET_H - 20, 70, 14, GameText.resolve(PAGE_SETUP), false, false, false);
        skin.button(g, font, x + SHEET_W - 128, y + SHEET_H - 20, 56, 14, GameText.resolve(CANCEL), false, false,
                false);
        skin.button(g, font, x + SHEET_W - 66, y + SHEET_H - 20, 58, 14, GameText.resolve(PRINT), false, false,
                !printers.isEmpty());
    }

    private void renderSetup(final GuiGraphics g, final Font font, final Colours c, final int x, final int y) {
        final PrintersPayload.Row row = currentPrinter();
        Draw.text(g, font, GameText.resolve(PRINTER), x + 6, y + 6, skin.text());
        combo(g, font, x + 52, y + 4, 110, row == null ? GameText.resolve(listed ? NO_PRINTER : LOOKING)
                : GameText.resolve(PrintDialog.name(row)));
        Draw.text(g, font, GameText.resolve(WHERE), x + 6, y + 22, skin.text());
        final String port = row == null ? "" : row.port().isEmpty() ? GameText.resolve(LargeScalePrinters.PORT)
                : row.port();
        Draw.text(g, font, Texts.clip(font, row == null ? "" : GameText.resolve(ON_PORT.with(port)), 112), x + 52,
                y + 22, skin.text());
        Draw.text(g, font, GameText.resolve(PAPER), x + 6, y + 38, skin.text());
        combo(g, font, x + 52, y + 36, 110, PAPERS[paper]);
        Draw.text(g, font, GameText.resolve(BINDING), x + 6, y + 54, skin.text());
        combo(g, font, x + 52, y + 52, 110, GameText.resolve(bindingLabel()));
        Draw.text(g, font, GameText.resolve(COVER), x + 6, y + 70, skin.text());
        Draw.text(g, font, GameText.resolve(COVER_VALUE), x + 52, y + 70, skin.text());
        renderBookPreview(g, font, c, x + 170, y + 4);
    }

    /* The finished book beside the settings, and what the print comes to. */
    private void renderBookPreview(final GuiGraphics g, final Font font, final Colours c, final int x, final int y) {
        g.fill(x, y, x + 106, y + 84, c.page());
        Draw.outline(g, x, y, 106, 84, c.ink());
        for (int i = 3; i >= 0; i--) {
            g.fill(x + 34 + i * 2, y + 6 - i, x + 72 + i * 2, y + 52 - i, c.page());
            Draw.outline(g, x + 34 + i * 2, y + 6 - i, 38, 46, c.shade());
        }
        g.fill(x + 34, y + 6, x + 36, y + 52, c.select());
        Draw.text(g, font, Texts.clip(font, doc.masthead(), 34), x + 37, y + 8, c.ink());
        renderPicture(g, c, doc.pages().getFirst().picture() == 0 ? 1 : doc.pages().getFirst().picture(), x + 37,
                y + 20, 32, 24);
        final int count = Math.max(1, number(copies.text()));
        final String total = GameText.resolve(books(currentPrinter())
                ? BOOKS.with(doc.pages().size(), count, count) : SHEETS.with(doc.pages().size(), count,
                doc.pages().size() * count));
        Draw.text(g, font, Texts.clip(font, total, 100), x + 53 - Math.min(100, font.width(total)) / 2, y + 60,
                c.ink());
    }

    private void clickSheet(final double rx, final double ry) {
        if (ry >= SHEET_H - 20 && ry < SHEET_H - 6) {
            if (rx >= 8 && rx < 78) {
                // The page's setup, its paper and its binding, is the Setup tab.
                tab = Tab.SETUP;
            } else if (rx >= SHEET_W - 128 && rx < SHEET_W - 72) {
                closeSheet();
            } else if (rx >= SHEET_W - 66 && rx < SHEET_W - 8) {
                print();
            }
            return;
        }
        if (ry >= 50 && ry < 62) {
            final Font font = Minecraft.getInstance().font;
            int tx = 8;
            for (final Tab one : Tab.values()) {
                final int tw = font.width(GameText.resolve(one.label)) + 8;
                if (rx >= tx && rx < tx + tw) {
                    tab = one;
                }
                tx += tw + 1;
            }
            return;
        }
        if (tab != Tab.SETUP || rx < 60 || rx >= 170) {
            return;
        }
        if (ry >= 70 && ry < 82 && !printers.isEmpty()) {
            printer = (printer + 1) % printers.size();
        } else if (ry >= 102 && ry < 114) {
            paper = (paper + 1) % PAPERS.length;
        } else if (ry >= 118 && ry < 130) {
            binding = (binding + 1) % BINDINGS.size();
        }
    }

    private TextKey bindingLabel() {
        return BINDINGS.get(binding % BINDINGS.size());
    }

    private void openSheet() {
        printing = true;
        listed = false;
        printers = List.of();
        tab = Tab.SETUP;
        PrintReplies.expectPrinters(this);
        PacketDistributor.sendToServer(new RequestPrintersPayload(host));
    }

    private void closeSheet() {
        printing = false;
        PrintReplies.forget(this);
    }

    /*
     * Prints it: to a Large Scale Printer as the book it makes, one book a copy, signed by whoever prints it; to a
     * printer of pages as its words. One longer than a print carries is not sent at all: cut to fit, it came out of
     * the printer without its last pages and with nobody told. Its name is cut before its extension goes on, since one
     * longer than the message takes drops the player from the game, and a disk allows names as long as that.
     */
    private void print() {
        final PrintersPayload.Row row = currentPrinter();
        if (row == null) {
            return;
        }
        final int count = Math.max(1, Math.min(MOST_COPIES, number(copies.text())));
        final String name = stem(path.isEmpty() ? UNTITLED : leaf(path));
        final String author = Minecraft.getInstance().player == null ? ""
                : Minecraft.getInstance().player.getGameProfile().getName();
        final boolean book = books(row);
        final String text = book ? doc.toBook(author).write() : doc.plainText();
        if (text.length() > PrintPayload.MAX_TEXT) {
            status = GameText.resolve(TOO_LONG_TO_PRINT);
            closeSheet();
            return;
        }
        final String extension = book ? ".book" : ".qxd";
        PacketDistributor.sendToServer(new PrintPayload(host, row.pos(),
                TextBounds.clip(name, PrintedDocument.MAX_NAME - extension.length()) + extension,
                TextBounds.clip(GameText.resolve(TITLE_PROGRAM), PrintedDocument.MAX_NAME), text, "", "", count,
                false, 0, 0));
        status = GameText.resolve(SENT.with(name));
        closeSheet();
    }

    @Nullable
    private PrintersPayload.Row currentPrinter() {
        return printers.isEmpty() ? null : printers.get(Math.min(printer, printers.size() - 1));
    }

    private static boolean books(final PrintersPayload.Row row) {
        return row != null && LargeScalePrinters.MODEL.equals(row.model());
    }

    private void combo(final GuiGraphics g, final Font font, final int x, final int y, final int w,
                       final String value) {
        skin.field(g, x, y, w, 12, false);
        Draw.text(g, font, Texts.clip(font, value, w - 12), x + 3, y + 2, skin.text());
        skin.button(g, font, x + w - 9, y + 1, 8, 10, "v", false, false, false);
    }

    /* The page on the desk: as wide as the window leaves, a little taller than wide at actual size. */
    private static int[] pageRect(final int x, final int y, final int w, final int h) {
        final int left = x + RULER + 10;
        final int top = y + RULER + 6;
        return new int[] {left, top, w - RULER - 22, h - RULER - 18};
    }

    /* Where a box stands on the page open, or null where the page's master has none. */
    private int[] rect(final Box box) {
        final int[] p = pageRect(lastX + TOOLS_W + 4, lastY + MENU_H + 2, lastW - TOOLS_W - LAYOUT_W - 8,
                lastH - MENU_H - MEAS_H - 4);
        final int x = p[0] + 6;
        final int w = p[2] - 12;
        final boolean first = page == 0;
        final boolean pictured = doc.pages().get(page).master() == PressDocument.Master.A;
        int y = p[1] + 6;
        if (box == Box.MASTHEAD) {
            return first ? new int[] {x, y, w, 18} : null;
        }
        if (first) {
            y += 18;
        }
        if (box == Box.SUBTITLE) {
            return first ? new int[] {x, y, w, 8} : null;
        }
        if (first) {
            y += 11;
        }
        final int pictureH = Math.max(12, p[3] / 3);
        if (box == Box.PICTURE) {
            return pictured ? new int[] {x, y, w, pictureH} : null;
        }
        if (pictured) {
            y += pictureH + 3;
        }
        if (box == Box.HEADLINE) {
            return new int[] {x, y, w, 10};
        }
        y += 12;
        return new int[] {x, y, w, Math.max(8, p[1] + p[3] - 6 - y)};
    }

    private List<ContextMenu.Item> menuItems(final TextKey menu) {
        if (menu == EDIT) {
            return List.of(new ContextMenu.Item(GameText.resolve(CLEAR), chosen.text, () -> setText(chosen, "")));
        }
        if (menu == STYLE) {
            return List.of(new ContextMenu.Item(GameText.resolve(BOLD), chosen.text,
                            () -> doc = doc.toggled(chosen.styleId, 'b')),
                    new ContextMenu.Item(GameText.resolve(ITALIC), chosen.text,
                            () -> doc = doc.toggled(chosen.styleId, 'i')),
                    new ContextMenu.Item(GameText.resolve(UNDERLINE), chosen.text,
                            () -> doc = doc.toggled(chosen.styleId, 'u')));
        }
        if (menu == ITEM) {
            return List.of(new ContextMenu.Item(GameText.resolve(NEXT_PICTURE), rect(Box.PICTURE) != null,
                    () -> doc = doc.withPage(page, doc.pages().get(page).withNextPicture())));
        }
        if (menu == PAGE) {
            return List.of(new ContextMenu.Item(GameText.resolve(INSERT_A), true, () -> insert(PressDocument.Master.A)),
                    new ContextMenu.Item(GameText.resolve(INSERT_B), true, () -> insert(PressDocument.Master.B)),
                    new ContextMenu.Item(GameText.resolve(DELETE_PAGE), doc.pages().size() > 1, () -> {
                        doc = doc.withoutPage(page);
                        page = Math.min(page, doc.pages().size() - 1);
                    }),
                    ContextMenu.Item.separator(),
                    new ContextMenu.Item(GameText.resolve(PREVIOUS), page > 0, () -> page--),
                    new ContextMenu.Item(GameText.resolve(NEXT), page < doc.pages().size() - 1, () -> page++));
        }
        if (menu == VIEW) {
            return List.of(new ContextMenu.Item(GameText.resolve(FIT), true, () -> full = false),
                    new ContextMenu.Item(GameText.resolve(ACTUAL), true, () -> full = true));
        }
        return List.of(new ContextMenu.Item(GameText.resolve(NEW), true, () -> unlessUnsaved(this::newDocument)),
                new ContextMenu.Item(GameText.resolve(OPEN), true, this::chooseOpen),
                new ContextMenu.Item(GameText.resolve(SAVE), true, this::save),
                new ContextMenu.Item(GameText.resolve(SAVE_AS), true, this::chooseSaveAs),
                ContextMenu.Item.separator(),
                new ContextMenu.Item(GameText.resolve(PRINT_MENU), true, this::openSheet),
                ContextMenu.Item.separator(),
                new ContextMenu.Item(GameText.resolve(CLOSE), true,
                        () -> unlessUnsaved(() -> ActiveDesktop.closeWindowFor(this))));
    }

    /* Does {@code then}, which throws the publication away, asking first when it has work that is not saved. */
    private void unlessUnsaved(final Runnable then) {
        if (doc.equals(kept)) {
            then.run();
            return;
        }
        ActiveDesktop.ask(GameText.resolve(TITLE_PROGRAM), GameText.resolve(DISCARD_CHANGES), then);
    }

    private void insert(final PressDocument.Master master) {
        final int before = doc.pages().size();
        doc = doc.withPageAfter(page, master);
        if (doc.pages().size() > before) {
            page++;
        }
    }

    private void newDocument() {
        doc = PressDocument.blank();
        kept = doc;
        page = 0;
        path = "";
        status = "";
    }

    private void chooseOpen() {
        dialog.openFile(OPEN.text(), "", List.of(FileDialog.Filter.of(DOCUMENTS, "qxd")), this::openFile);
    }

    private void chooseSaveAs() {
        dialog.saveAs(SAVE_AS.text(), "", path.isEmpty() ? UNTITLED : leaf(path),
                List.of(FileDialog.Filter.of(DOCUMENTS, "qxd")), picked -> {
                    if (picked != null && !picked.isEmpty()) {
                        path = picked;
                        save();
                    }
                });
    }

    private void save() {
        if (path.isEmpty()) {
            chooseSaveAs();
            return;
        }
        final String out = doc.write();
        if (out.length() > SaveFilePayload.MAX_CONTENT) {
            status = GameText.resolve(TOO_LONG);
            return;
        }
        saving.addLast(doc);
        CodeFileReplies.expectSaved(this);
        PacketDistributor.sendToServer(new SaveFilePayload(host, path, out));
        FilesApps.diskChanged();
    }

    /* Words drawn at {@code scale}, heavier and underlined as asked, cut to {@code width}. */
    private static void scaled(final GuiGraphics g, final Font font, final String text, final int x, final int y,
                               final float scale, final boolean bold, final boolean underline, final int colour,
                               final int width) {
        final String shown = Texts.clip(font, text, (int) (width / scale));
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(scale, scale, 1F);
        Draw.text(g, font, shown, 0, 0, colour);
        if (bold) {
            Draw.text(g, font, shown, 1, 0, colour);
        }
        if (underline) {
            g.fill(0, 9, font.width(shown), 10, colour);
        }
        g.pose().popPose();
    }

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

    private static String spaced(final String text) {
        final StringBuilder out = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            out.append(text.charAt(i));
            if (i < text.length() - 1 && text.charAt(i) != ' ') {
                out.append(' ');
            }
        }
        return out.toString();
    }

    /* A length on the page in picas and points, as the Measurements palette writes it: a pixel to a point. */
    private static String picas(final int pixels) {
        final int points = Math.max(0, pixels);
        return points / 12 + "p" + (points % 12 == 0 ? "" : String.valueOf(points % 12));
    }

    private static int number(final String text) {
        try {
            return Integer.parseInt(text.strip());
        } catch (final NumberFormatException e) {
            return 0;
        }
    }

    private static String leaf(final String file) {
        final int slash = Math.max(file.lastIndexOf('/'), file.lastIndexOf('\\'));
        return slash < 0 ? file : file.substring(slash + 1);
    }

    private static String stem(final String name) {
        final int dot = name.lastIndexOf('.');
        return dot > 0 ? name.substring(0, dot) : name;
    }

    /**
     * A line of the chosen box as it was drawn: its words and where they start in the box's text, its place on the
     * screen and its size against the font's, and whether its letters stand apart.
     */
    private record Drawn(String text, int start, int x, int y, int width, int height, float scale, boolean apart) {

        /* How far across the screen its first {@code letters} go. */
        private int across(final Font font, final int letters) {
            final String words = this.text.substring(0, Math.min(this.text.length(), letters));
            return Math.min(this.width, Math.round(font.width(this.apart ? spaced(words) : words) * this.scale));
        }
    }

    /* The boxes of a page: whether each takes words, its style's id, and the size its type is set in. */
    private enum Box {
        MASTHEAD(true, PressDocument.MASTHEAD, 36, (d, p) -> d.masthead(), (d, p, v) -> d.withMasthead(v)),
        SUBTITLE(true, PressDocument.SUBTITLE, 12, (d, p) -> d.subtitle(), (d, p, v) -> d.withSubtitle(v)),
        PICTURE(false, "", 0, (d, p) -> "", (d, p, v) -> d),
        HEADLINE(true, PressDocument.HEADLINE, 14, (d, p) -> d.pages().get(p).headline(),
                (d, p, v) -> d.withPage(p, d.pages().get(p).withHeadline(v))),
        BODY(true, PressDocument.BODY, 10, (d, p) -> d.pages().get(p).body(),
                (d, p, v) -> d.withPage(p, d.pages().get(p).withBody(v)));

        private final boolean text;
        private final String styleId;
        private final int points;
        private final BiFunction<PressDocument, Integer, String> read;
        private final IWrite write;

        Box(final boolean text, final String styleId, final int points,
            final BiFunction<PressDocument, Integer, String> read, final IWrite write) {
            this.text = text;
            this.styleId = styleId;
            this.points = points;
            this.read = read;
            this.write = write;
        }
    }

    /* How a box's words are written into page {@code page} of a publication. */
    @FunctionalInterface
    private interface IWrite {
        PressDocument apply(PressDocument doc, int page, String value);
    }

    /* The print sheet's tabs. */
    private enum Tab {
        DOCUMENT(TAB_DOCUMENT, DOCUMENT_FACTS), SETUP(TAB_SETUP, DOCUMENT_FACTS), OUTPUT(TAB_OUTPUT, OUTPUT_FACTS),
        OPTIONS(TAB_OPTIONS, OPTIONS_FACTS), PREVIEW(TAB_PREVIEW, DOCUMENT_FACTS);

        private final TextKey label;
        /* What a tab of facts says: the publication's pages and paper, or the output and options it prints with. */
        private final TextKey facts;

        Tab(final TextKey label, final TextKey facts) {
            this.label = label;
            this.facts = facts;
        }
    }

    /** QuartzPress's colours. */
    public record Colours(int desk, int page, int ink, int guide, int panel, int select, int shade, int sky,
                          int hill, int grass, int sun, int night, int moon, int sand, int cactus) {
    }
}
