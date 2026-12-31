/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.crafting.PatternWorkbench;
import dev.jstech.computers.diagram.Drawing;
import dev.jstech.computers.diagram.DrawingCode;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.paradox.ParadoxFactsPayload;
import dev.jstech.computers.operation.payload.paradox.ParadoxMissingPayload;
import dev.jstech.computers.operation.payload.paradox.ParadoxNetworkPayload;
import dev.jstech.computers.operation.payload.paradox.ParadoxSentPayload;
import dev.jstech.computers.os.KeptFields;
import dev.jstech.computers.program.iql.query.IqlDialect;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * Visual Paradox, the program of diagrams (computers/docs/design/programs.md): plans of production, tables, networks,
 * server rooms, automation and the classes of a program, each drawn on a canvas in a tab of its own, compared with
 * what there is and sent to where it works. This is its window: the first page, the menus, the tools, the tabs, and the
 * files the drawings are kept in.
 */
public final class ParadoxApp implements IDesktopApp {

    private final DbSession session;
    private final DbFiles files;
    private final PrintDialog printer;
    private final PageFields fields = new PageFields();
    private final TaskHits hits = new TaskHits();
    private final ContextMenu menu = new ContextMenu(130, 11);
    private final List<ParadoxPage> pages = new ArrayList<>();
    private final List<ParadoxDialog> dialogs = new ArrayList<>();
    private final ParadoxHome home = new ParadoxHome(this);
    private final ParadoxRecent recent;
    private OsSkin skin = OsSkin.fallback();
    /** The drawing in front, or -1 for the first page. */
    private int front = -1;
    private boolean side = true;
    private String told = "";
    private long toldAt;
    private boolean refused;
    private String hint = "";
    private int mouseX;
    private int mouseY;
    private long pressedAt;
    private int pressedX;
    private int pressedY;
    private boolean started;
    /** In how many frames a picture of the drawing is taken, once the menu it was asked from is gone; 0 for none. */
    private int pictureIn;
    private static final int FRAMES_FIRST = 3;
    static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "visual_paradox");
    private static final int MENUS_H = 12;
    private static final int TOOLS_H = 18;
    private static final int TABS_H = 13;
    private static final int FOOT_H = 12;
    private static final int LEAST_CANVAS = 200;
    private static final long TOLD_MS = 6_000L;
    private static final long TWICE_MS = 400L;
    private static final String KIND = Drawing.ENDING.substring(1);
    /* The tools of every drawing, which come first: New, Save and Undo. */
    private static final int OF_EVERY_DRAWING = 3;
    private static final Set<ParadoxApp> OPEN = Collections.newSetFromMap(new WeakHashMap<>());
    /** A drawing another program made, for the next window drawn. */
    @Nullable
    private static Drawing handed;

    public ParadoxApp(final IHostAddress host, final IHostAddress monitor) {
        this.session = new DbSession(host, monitor, IqlDialect.MIDSOFT, () -> { });
        this.files = new DbFiles(host, this);
        this.printer = new PrintDialog(host, this);
        this.recent = new ParadoxRecent(this.files);
        OPEN.add(this);
    }

    // what its pages ask of it

    DbSession session() {
        return this.session;
    }

    DbFiles files() {
        return this.files;
    }

    PageFields fields() {
        return this.fields;
    }

    ParadoxRecent recent() {
        return this.recent;
    }

    /** A field of the window's holding {@code value}; {@code kept} hears what was typed in it. */
    void field(final ParadoxPen pen, final UiContext ctx, final String id, final String value, final int x, final int y,
               final int w, final Consumer<String> kept) {
        this.fields.draw(pen.page(), ctx, id, value, x, y, w, kept);
    }

    void drop(final List<ContextMenu.Item> items, final int x, final int y) {
        PageMenus.drop(this.menu, items, x, y);
    }

    /** Drops a menu under what goes by that name in the window. */
    void dropAt(final String id, final List<ContextMenu.Item> items) {
        final int[] at = this.hits.box(id);
        if (at != null) {
            this.drop(items, at[0], at[1] + at[3]);
        }
    }

    /** A box that drops a list; what it holds is what is chosen now. */
    void dropDown(final ParadoxPen pen, final String id, final String value, final int x, final int y, final int w,
                  final List<ContextMenu.Item> items) {
        dropBox(pen, this.menu, id, value, x, y, w, items);
    }

    static void dropBox(final ParadoxPen pen, final ContextMenu list, final String id, final String value, final int x,
                        final int y, final int w, final List<ContextMenu.Item> items) {
        final PagePen page = pen.page();
        pen.rect(x, y, w, 13, page.over(x, y, w, 13) ? page.skin().listHover() : page.page());
        pen.frame(x, y, w, 13, page.line(), ShellPen.THIN);
        pen.text(pen.cut(value, w - 16, ShellPen.SMALL), x + 4, y + 3.4F, page.ink(), ShellPen.SMALL);
        pen.glyph(ParadoxSigns.DOWN, x + w - 9, y + 5, page.dim());
        final int[] under = page.inWindow(x, y + 13);
        pen.spot(id, x, y, w, 13, () -> PageMenus.drop(list, items, under[0], under[1]));
    }

    /** Says a few words beside the pointer in this frame. */
    void hint(final String words) {
        this.hint = words;
    }

    /** Says something at the foot of the window for a while. */
    void tell(final String words) {
        this.told = words;
        this.toldAt = System.currentTimeMillis();
        this.refused = false;
    }

    /** Says there, for a while and as the trouble it is, why something asked for was not done. */
    void refuse(final Text why) {
        this.tell(GameText.resolve(why));
        this.refused = true;
    }

    /** How wide small words come out. */
    float wide(final String words) {
        return Minecraft.getInstance().font.width(words) * ShellPen.SMALL;
    }

    void show(final ParadoxDialog dialog) {
        this.dialogs.add(dialog);
        ActiveDesktop.openDialogFor(this, dialog);
    }

    void closed(final ParadoxDialog dialog) {
        this.dialogs.remove(dialog);
    }

    /** What a machine is called: as the plan in front calls it, or its item's name. */
    String machineName(final String machine) {
        return this.page() instanceof ParadoxPlanPage plan ? plan.machineName(machine)
                : ParadoxThings.itemName(machine);
    }

    void print(final String title, final String text) {
        this.printer.show(PrintDialog.Document.text(title, this.title(), text));
    }

    // drawings

    @Nullable
    ParadoxPage page() {
        return this.front >= 0 && this.front < this.pages.size() ? this.pages.get(this.front) : null;
    }

    /** Opens a drawing in a tab of its own. */
    ParadoxPage show(final Drawing drawing, final String path) {
        final ParadoxPage made = switch (drawing.kind()) {
            case PLAN -> new ParadoxPlanPage(this, drawing, path);
            case TABLES -> new ParadoxTablesPage(this, drawing, path);
            case NETWORK -> new ParadoxNetworkPage(this, drawing, path);
            case HALL -> new ParadoxHallPage(this, drawing, path);
            case AUTOMATION -> new ParadoxAutomationPage(this, drawing, path);
            case CLASSES -> new ParadoxClassesPage(this, drawing, path);
        };
        this.pages.add(made);
        this.front = this.pages.size() - 1;
        this.fields.leave();
        return made;
    }

    ParadoxPage begin(final Drawing.Kind kind) {
        return this.show(new Drawing(kind, ""), "");
    }

    /** Opens the drawing a file holds, or comes back to it. */
    void open(final String path) {
        for (int i = 0; i < this.pages.size(); i++) {
            if (this.pages.get(i).path().equals(path)) {
                this.front = i;
                return;
            }
        }
        this.readDrawing(path, read -> {
            if (read == null) {
                this.tell(PagePen.say(ParadoxTexts.NOT_ONE));
            } else {
                this.show(read, path);
                this.recent.opened(path, read);
            }
        });
    }

    /** Reads the drawing a file holds; {@code then} hears of it, or of null for a file that holds none. */
    void readDrawing(final String path, final Consumer<Drawing> then) {
        final ParadoxPage here = this.pages.stream().filter(one -> one.path().equals(path)).findFirst().orElse(null);
        if (here != null) {
            then.accept(here.drawing());
            return;
        }
        this.files.read(path, (words, there) -> then.accept(there ? Drawing.read(words) : null));
    }

    /** Has a drawing's file chosen and read. */
    void pickDrawing(final BiConsumer<String, Drawing> then) {
        this.files.pick(ParadoxTexts.OPEN_TITLE, ParadoxTexts.KIND, KIND, (path, words) -> {
            final Drawing read = Drawing.read(words);
            if (read == null) {
                this.tell(PagePen.say(ParadoxTexts.NOT_ONE));
            } else {
                then.accept(path, read);
            }
        });
    }

    void openPicked() {
        this.pickDrawing((path, read) -> {
            this.show(read, path);
            this.recent.opened(path, read);
        });
    }

    void save(final boolean as) {
        final ParadoxPage page = this.page();
        if (page == null) {
            return;
        }
        this.fields.leave();
        if (!as && !page.path().isEmpty()) {
            this.files.write(page.path(), page.drawing().write());
            page.saved(page.path());
            this.recent.opened(page.path(), page.drawing());
            this.tell(PagePen.say(ParadoxTexts.SAVED.with(page.path())));
            return;
        }
        this.files.saveAs(ParadoxTexts.SAVE_TITLE, ParadoxTexts.KIND, KIND, plain(page.title()) + Drawing.ENDING,
                page.drawing().write(), path -> {
                    page.saved(path);
                    this.recent.opened(path, page.drawing());
                });
    }

    /** A drawing's title as a file is called. */
    static String plain(final String title) {
        final String out = title.replaceAll("[\\\\/:*?\"<>|]", "").strip();
        return out.isEmpty() ? "diagram" : out;
    }

    private void copyCode() {
        final ParadoxPage page = this.page();
        if (page != null) {
            Minecraft.getInstance().keyboardHandler.setClipboard(DrawingCode.of(page.drawing()));
            this.tell(PagePen.say(ParadoxTexts.CODE_COPIED));
        }
    }

    private void close(final int which) {
        final ParadoxPage page = this.pages.get(which);
        final DesktopState desktop = DesktopScreen.current();
        final Runnable gone = () -> {
            this.pages.remove(page);
            this.front = this.pages.isEmpty() ? -1 : Math.min(this.front, this.pages.size() - 1);
        };
        if (page.dirty() && !page.drawing().shapes().isEmpty() && desktop != null) {
            desktop.notices().ask(this.title(), GameText.resolve(ParadoxTexts.CLOSE_ASKS.with(page.title())), gone);
        } else {
            gone.run();
        }
    }

    // its menus

    static ContextMenu.Item item(final TextKey name, final String keys, final boolean enabled, final Runnable does) {
        return new ContextMenu.Item(PagePen.say(name), keys, enabled, does, List.of());
    }

    @Override
    public List<MenuStrip.Menu> barMenus() {
        return List.of(new MenuStrip.Menu(ParadoxTexts.FILE, this::fileItems, () -> true),
                new MenuStrip.Menu(ParadoxTexts.EDIT, this::editItems, () -> true),
                new MenuStrip.Menu(ParadoxTexts.VIEW, this::viewItems, () -> true),
                new MenuStrip.Menu(ParadoxTexts.DIAGRAM, this::diagramItems, () -> true),
                new MenuStrip.Menu(ParadoxTexts.PLAN, () -> this.page() == null ? List.of(this.nothing())
                        : orNothing(this.page().planItems()), () -> true),
                new MenuStrip.Menu(ParadoxTexts.SERVER, () -> this.page() == null ? this.home.readItems()
                        : orNothing(this.page().serverItems()), () -> true),
                new MenuStrip.Menu(ParadoxTexts.HELP, () -> List.of(item(ParadoxTexts.MANUAL, "F1", true,
                        ParadoxApp::manual)), () -> true));
    }

    private ContextMenu.Item nothing() {
        return item(ParadoxTexts.NEW_DIAGRAM, "Ctrl+N", true, () -> this.front = -1);
    }

    private List<ContextMenu.Item> orNothing(final List<ContextMenu.Item> items) {
        return items.isEmpty() ? List.of(this.nothing()) : items;
    }

    private static void manual() {
        final DesktopState desktop = DesktopScreen.current();
        if (desktop != null) {
            desktop.opener().startProgram("help_viewer");
        }
    }

    private List<ContextMenu.Item> fileItems() {
        final boolean open = this.page() != null;
        return List.of(item(ParadoxTexts.NEW_DIAGRAM, "Ctrl+N", true, () -> this.front = -1),
                item(ParadoxTexts.OPEN, "Ctrl+O", true, this::openPicked),
                item(ParadoxTexts.FROM_CODE, "", true, () -> this.show(new ParadoxCodeDialog(this))),
                item(ParadoxTexts.SAVE, "Ctrl+S", open, () -> this.save(false)),
                item(ParadoxTexts.SAVE_AS, "", open, () -> this.save(true)),
                ContextMenu.Item.separator(),
                new ContextMenu.Item(PagePen.say(ParadoxTexts.EXPORT), "", open, () -> { }, this.exportItems()),
                item(ParadoxTexts.PRINT, "Ctrl+P", open, () -> this.print(this.page().title(), this.page().listed())),
                ContextMenu.Item.separator(),
                item(ParadoxTexts.CLOSE, "Ctrl+W", open, () -> this.close(this.front)),
                item(ParadoxTexts.EXIT, "", true, () -> ActiveDesktop.closeWindowFor(this)));
    }

    private List<ContextMenu.Item> exportItems() {
        final ParadoxPage page = this.page();
        if (page == null) {
            return List.of();
        }
        final List<ContextMenu.Item> out = new ArrayList<>(List.of(
                item(ParadoxTexts.PICTURE, ".png", true, () -> {
                    page.pick(null);
                    page.fit();
                    this.pictureIn = FRAMES_FIRST;
                }),
                item(ParadoxTexts.WHOLE, Drawing.ENDING, true, () -> this.save(true)),
                item(ParadoxTexts.A_CODE, PagePen.say(ParadoxTexts.COPIED), true, this::copyCode),
                ContextMenu.Item.separator(),
                item(ParadoxTexts.LIST, PagePen.say(ParadoxTexts.PRINTER), true, () ->
                        this.print(page.title(), page.listed()))));
        out.addAll(page.exports());
        return out;
    }

    private List<ContextMenu.Item> editItems() {
        final ParadoxPage page = this.page();
        final boolean open = page != null;
        final boolean picked = open && page.picked() != null;
        return List.of(item(ParadoxTexts.UNDO, "Ctrl+Z", open && page.canUndo(), () -> page.undo()),
                item(ParadoxTexts.REDO, "Ctrl+Y", open && page.canRedo(), () -> page.redo()),
                ContextMenu.Item.separator(),
                item(ParadoxTexts.DUPLICATE, "Ctrl+D", picked, () -> page.duplicate()),
                item(ParadoxTexts.DELETE, "Del", picked, () -> page.delete()),
                item(ParadoxTexts.SELECT_NEXT, "Tab", open, () -> page.pickNext()));
    }

    private List<ContextMenu.Item> viewItems() {
        final ParadoxPage page = this.page();
        final boolean open = page != null;
        return List.of(item(ParadoxTexts.LARGER, "Ctrl++", open, () -> page.zoom(page.zoom() * 1.25)),
                item(ParadoxTexts.SMALLER, "Ctrl+-", open, () -> page.zoom(page.zoom() / 1.25)),
                item(ParadoxTexts.ACTUAL, "Ctrl+0", open, () -> page.zoom(1.0)),
                item(ParadoxTexts.ALL_OF_IT, "", open, () -> page.fit()),
                ContextMenu.Item.separator(),
                ContextMenu.Item.ticked(PagePen.say(ParadoxTexts.SIDE), "", this.side, true,
                        () -> this.side = !this.side));
    }

    private List<ContextMenu.Item> diagramItems() {
        final ParadoxPage page = this.page();
        final boolean open = page != null;
        return List.of(item(ParadoxTexts.TITLE, "", open, () -> this.show(new ParadoxTitleDialog(page))),
                item(ParadoxTexts.ARRANGE, "", open, () -> page.arranged()),
                item(ParadoxTexts.NOTE, "", open, () -> page.addNote()));
    }

    // the window

    @Override
    public String title() {
        return ProgramClient.nameOf(ID);
    }

    @Override
    public ResourceLocation iconId() {
        return ID;
    }

    @Override
    public int defaultWidth() {
        return 504;
    }

    @Override
    public int defaultHeight() {
        return 300;
    }

    @Override
    public int minWidth() {
        return 330;
    }

    @Override
    public int minHeight() {
        return 200;
    }

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
    }

    @Override
    public void openFile(final String path) {
        this.open(path);
    }

    @Override
    public boolean unsavedWork() {
        return this.pages.stream().anyMatch(one -> one.dirty() && !one.drawing().shapes().isEmpty());
    }

    @Override
    public void onClosed() {
        OPEN.remove(this);
        this.session.close();
        this.files.close();
    }

    @Override
    public void onRestored() {
        OPEN.add(this);
        this.session.open();
        this.started = false;
    }

    @Override
    public String saveState() {
        final KeptFields kept = new KeptFields().put("front", this.front).put("pages", this.pages.size())
                .put("side", this.side);
        for (int i = 0; i < this.pages.size(); i++) {
            final ParadoxPage page = this.pages.get(i);
            kept.put("path" + i, page.path()).put("drawing" + i, page.drawing().write());
        }
        return kept.write();
    }

    @Override
    public void restoreState(final String saved) {
        final KeptFields kept = KeptFields.read(saved);
        if (!kept.has("pages")) {
            return;
        }
        this.pages.clear();
        for (int i = 0; i < kept.number("pages", 0); i++) {
            final Drawing read = Drawing.read(kept.get("drawing" + i));
            if (read != null) {
                this.show(read, kept.get("path" + i));
            }
        }
        this.showKept(kept);
    }

    /** Follows the drawings as somebody else works on them: each page keeps where it is looked at from here. */
    @Override
    public boolean followState(final String state) {
        final KeptFields kept = KeptFields.read(state);
        if (kept.number("pages", 0) != this.pages.size()) {
            this.restoreState(state);
            return true;
        }
        for (int i = 0; i < this.pages.size(); i++) {
            final ParadoxPage page = this.pages.get(i);
            final String words = kept.get("drawing" + i);
            // One too large to be told of stays as it is here.
            if (kept.has("drawing" + i) && !words.equals(page.drawing().write())) {
                final Drawing theirs = Drawing.read(words);
                if (theirs == null || !theirs.kind().equals(page.drawing().kind())) {
                    this.restoreState(state);
                    return true;
                }
                page.follow(theirs, kept.get("path" + i));
            }
        }
        this.showKept(kept);
        return true;
    }

    private void showKept(final KeptFields kept) {
        this.side = kept.on("side");
        this.front = Math.max(-1, Math.min(kept.number("front", -1), this.pages.size() - 1));
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mx, final int my, final float partialTick) {
        this.mouseX = mx;
        this.mouseY = my;
        this.hits.clear();
        this.fields.begin();
        this.hint = "";
        if (!this.started && !OffscreenDesktop.drawingFace()) {
            this.started = true;
            this.session.askSchema();
            this.recent.read();
        }
        if (handed != null && !OffscreenDesktop.drawingFace()) {
            final Drawing now = handed;
            handed = null;
            this.show(now, "").arranged();
        }
        final PagePen page = new PagePen(g, font, this.skin, this.hits, mx, my);
        final UiContext ctx = new UiContext(this.skin, font, mx, my, partialTick);
        final ParadoxPage shown = this.page();
        if (shown == null) {
            this.home.draw(new ParadoxPen(page), x, y, width, height);
            return;
        }
        if (!OffscreenDesktop.drawingFace()) {
            shown.looked();
        }
        page.fill(x, y, width, height, page.soft());
        PageMenus.draw(page, this.menu, x + 3, y, width - 3, MENUS_H, this.barMenus(), false);
        final ParadoxPen pen = new ParadoxPen(page);
        this.tools(pen, shown, x, y + MENUS_H, width);
        this.tabs(pen, x, y + MENUS_H + TOOLS_H, width);
        final int top = y + MENUS_H + TOOLS_H + TABS_H;
        final int tall = height - MENUS_H - TOOLS_H - TABS_H - FOOT_H;
        final int beside = this.side && width - shown.sideWidth() >= LEAST_CANVAS ? shown.sideWidth() : 0;
        shown.canvas(page, x, top, width - beside, tall);
        if (beside > 0) {
            page.fill(x + width - beside, top, beside, tall, page.soft());
            pen.rect(x + width - beside, top, ShellPen.THIN, tall, page.line());
            shown.side(pen, ctx, x + width - beside, top, beside, tall);
        }
        this.foot(pen, shown, x, y + height - FOOT_H, width);
        this.hinted(page, x, width);
        if (!this.dialogs.isEmpty()) {
            pen.rect(x, y, width, height, pen.colours().veil());
        }
        if (this.pictureIn > 0) {
            this.pictureIn--;
            if (this.pictureIn == 0) {
                ParadoxPicture.take(this, shown);
            }
        }
    }

    private void tools(final ParadoxPen pen, final ParadoxPage shown, final int x, final int y, final int w) {
        final PagePen page = pen.page();
        page.fill(x, y, w, TOOLS_H, page.soft());
        pen.rect(x, y + TOOLS_H - ShellPen.THIN, w, ShellPen.THIN, page.line());
        final List<ParadoxPage.Tool> all = new ArrayList<>(List.of(
                new ParadoxPage.Tool("new", ParadoxSigns.NEW, ParadoxTexts.NEW, false, false, () -> this.front = -1),
                new ParadoxPage.Tool("save", ParadoxSigns.SAVE, ParadoxTexts.SAVE, false, false,
                        () -> this.save(false)),
                new ParadoxPage.Tool("undo", ParadoxSigns.UNDO, ParadoxTexts.UNDO, false, false, shown::undo),
                ParadoxPage.Tool.APART));
        all.addAll(shown.tools());
        // In a narrow window the tools keep their signs and lose their names, which the pointer then tells: those of
        // every drawing first, and all of them where that is not enough.
        final boolean every = this.toolsWide(pen, all, 0) <= w;
        final boolean own = every || this.toolsWide(pen, all, OF_EVERY_DRAWING) <= w;
        float at = x + 4;
        int place = 0;
        for (final ParadoxPage.Tool one : all) {
            if (one.sign() == null) {
                pen.rect(at + 1, y + 3, ShellPen.THIN, 12, page.line());
                at += 5;
                continue;
            }
            final boolean named = place++ < OF_EVERY_DRAWING ? every : own;
            final String name = PagePen.say(one.name());
            final int sign = one.sign()[0].length();
            final float wide = sign + 10 + (named ? pen.wide(name, ShellPen.SMALL) : 0);
            final boolean over = page.over(Math.round(at), y + 2, Math.round(wide), 14);
            if (one.on() || over) {
                pen.rect(at, y + 2, wide, 13.6F, one.on() ? PagePen.mix(page.page(), page.accent(), 0.2)
                        : page.skin().listHover());
            }
            if (one.on()) {
                pen.frame(at, y + 2, wide, 13.6F, page.accent(), ShellPen.THIN);
            }
            pen.glyph(one.sign(), at + (named ? 3 : 5), y + 8.8F - one.sign().length / 2.0F, one.touches()
                    ? pen.colours().act() : page.accent());
            if (named) {
                pen.text(name, at + 6 + sign, y + 5.6F, page.ink(), ShellPen.SMALL);
            } else if (over) {
                this.hint = name;
            }
            pen.spot("tool." + one.id(), at, y, wide, TOOLS_H, one.pressed());
            at += wide + 2;
        }
    }

    /* How wide the tools are, the first so many of them without their names. */
    private float toolsWide(final ParadoxPen pen, final List<ParadoxPage.Tool> all, final int unnamed) {
        float out = 4;
        int place = 0;
        for (final ParadoxPage.Tool one : all) {
            out += one.sign() == null ? 5 : one.sign()[0].length() + 12 + (place++ < unnamed ? 0
                    : pen.wide(PagePen.say(one.name()), ShellPen.SMALL));
        }
        return out;
    }

    private void tabs(final ParadoxPen pen, final int x, final int y, final int w) {
        final PagePen page = pen.page();
        final ParadoxPalette.Colours c = pen.colours();
        page.fill(x, y, w, TABS_H, PagePen.mix(page.soft(), c.ink(), 0.06));
        final float most = Math.max(40, (w - 8.0F) / this.pages.size() - 2);
        float at = x + 4;
        for (int i = 0; i < this.pages.size(); i++) {
            final ParadoxPage one = this.pages.get(i);
            final boolean on = i == this.front;
            final String name = pen.cut((one.dirty() ? "*" : "") + one.title(), most - 28, ShellPen.SMALL);
            final float wide = pen.wide(name, ShellPen.SMALL) + 28;
            pen.rect(at, y + 1.4F, wide, TABS_H - 1.4F, on ? c.canvas() : PagePen.mix(page.soft(), c.ink(), 0.03));
            pen.rect(at, y + 1.4F, wide, 1.4F, on ? c.tab() : PagePen.mix(page.soft(), c.ink(), 0.12));
            pen.glyph(one.sign(), at + 4, y + 7.4F - one.sign().length / 2.0F, on ? c.tab() : page.dim());
            pen.text(name, at + 14, y + 4.4F, on ? c.ink() : page.dim(), ShellPen.SMALL);
            final int which = i;
            pen.spot("tab." + i, at, y, wide, TABS_H, () -> {
                this.fields.leave();
                this.front = which;
            });
            if (on || page.over(Math.round(at), y, Math.round(wide), TABS_H)) {
                pen.glyph(ParadoxSigns.CLOSE, at + wide - 8, y + 6, page.over(Math.round(at + wide - 11), y, 11,
                        TABS_H) ? c.bad() : c.dim());
                pen.spot("close." + i, at + wide - 11, y, 11, TABS_H, () -> this.close(which));
            }
            at += wide + 2;
        }
    }

    private void foot(final ParadoxPen pen, final ParadoxPage shown, final int x, final int y, final int w) {
        final PagePen page = pen.page();
        page.fill(x, y, w, FOOT_H, page.soft());
        pen.rect(x, y, w, ShellPen.THIN, page.line());
        final boolean telling = !this.told.isEmpty() && System.currentTimeMillis() - this.toldAt < TOLD_MS;
        final String words = telling ? this.told : shown.linking().isEmpty() ? shown.says()
                : PagePen.say(shown.linkFrom() < 0 ? ParadoxTexts.PICK_FIRST : ParadoxTexts.PICK_SECOND);
        final boolean trouble = telling ? this.refused : shown.troubled();
        pen.glyph(trouble ? ParadoxSigns.TROUBLE : ParadoxSigns.TICK, x + 5, y + 3.4F, trouble
                ? pen.colours().bad() : pen.colours().good());
        final String right = shown.unit() + "     " + Math.round(shown.zoom() * 100) + "%";
        pen.text(pen.cut(words, w - 26 - pen.wide(right, ShellPen.SMALL), ShellPen.SMALL), x + 14, y + 3, page.ink(),
                ShellPen.SMALL);
        pen.textTo(right, x + w - 6, y + 3, page.dim(), ShellPen.SMALL);
    }

    private void hinted(final PagePen page, final int x, final int w) {
        if (this.hint.isEmpty() || this.menu.isOpen()) {
            return;
        }
        final int wide = page.smallW(this.hint) + 8;
        final int left = Math.max(x + 2, Math.min(this.mouseX + 10, x + w - wide - 2));
        page.graphics().pose().pushPose();
        page.graphics().pose().translate(0F, 0F, 200F);
        page.fill(left, this.mouseY + 12, wide, 13, page.page());
        page.outline(left, this.mouseY + 12, wide, 13, page.line());
        page.small(this.hint, left + 4, this.mouseY + 15, page.ink());
        page.graphics().pose().popPose();
    }

    // hands

    @Override
    public boolean modalActive() {
        return this.menu.isOpen();
    }

    @Override
    public void renderModal(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                            final int height, final int mx, final int my) {
        this.menu.render(g, new UiContext(this.skin, font, mx, my, 0F));
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mx, final double my, final int button) {
        if (this.menu.isOpen()) {
            this.menu.mouseClicked(mx, my, button);
            return;
        }
        if (this.fields.press(mx, my, button)) {
            return;
        }
        final long now = System.currentTimeMillis();
        final boolean twice = now - this.pressedAt < TWICE_MS && Math.abs(mx - this.pressedX) < 3
                && Math.abs(my - this.pressedY) < 3;
        this.pressedAt = twice ? 0L : now;
        this.pressedX = (int) mx;
        this.pressedY = (int) my;
        if (this.hits.press(mx, my, button)) {
            return;
        }
        if (this.page() != null) {
            this.page().press(mx, my, button, twice);
        }
    }

    @Override
    public void mouseDragged(final DesktopWindow window, final double mx, final double my, final int button) {
        if (this.page() != null) {
            this.page().drag(mx, my);
        }
    }

    @Override
    public void mouseReleased(final DesktopWindow window, final double mx, final double my, final int button) {
        if (this.page() != null) {
            this.page().release();
        }
    }

    @Override
    public boolean mouseScrolled(final double delta) {
        if (this.menu.isOpen()) {
            return this.menu.mouseScrolled(this.mouseX, this.mouseY, delta);
        }
        if (this.page() == null) {
            this.home.scrolled(delta);
        } else {
            this.page().scrolled(this.mouseX, this.mouseY, delta, Screen.hasControlDown(), Screen.hasShiftDown());
        }
        return true;
    }

    @Override
    public boolean takesTyping() {
        return this.fields.typing();
    }

    @Override
    public boolean charTyped(final char c) {
        return this.fields.charTyped(c);
    }

    @Override
    public boolean wantsEscape() {
        return this.menu.isOpen() || this.fields.typing() || this.page() != null && !this.page().linking().isEmpty();
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        if (this.menu.isOpen()) {
            return this.menu.keyPressed(key, scanCode, modifiers);
        }
        if (this.fields.typing()) {
            this.fields.keyPressed(key, scanCode, modifiers);
            if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER || key == GLFW.GLFW_KEY_ESCAPE) {
                this.fields.leave();
            }
            return true;
        }
        if ((modifiers & GLFW.GLFW_MOD_CONTROL) != 0) {
            return this.shortcut(key);
        }
        final ParadoxPage page = this.page();
        switch (key) {
            case GLFW.GLFW_KEY_F1 -> manual();
            case GLFW.GLFW_KEY_DELETE, GLFW.GLFW_KEY_BACKSPACE -> {
                if (page != null) {
                    page.delete();
                }
            }
            case GLFW.GLFW_KEY_TAB -> {
                if (page != null) {
                    page.pickNext();
                }
            }
            case GLFW.GLFW_KEY_ESCAPE -> {
                if (page != null) {
                    page.link("");
                }
            }
            default -> {
                return false;
            }
        }
        return true;
    }

    private boolean shortcut(final int key) {
        final ParadoxPage page = this.page();
        switch (key) {
            case GLFW.GLFW_KEY_N -> this.front = -1;
            case GLFW.GLFW_KEY_O -> this.openPicked();
            case GLFW.GLFW_KEY_S -> this.save(false);
            default -> {
                if (page == null) {
                    return false;
                }
                switch (key) {
                    case GLFW.GLFW_KEY_W -> this.close(this.front);
                    case GLFW.GLFW_KEY_P -> this.print(page.title(), page.listed());
                    case GLFW.GLFW_KEY_Z -> page.undo();
                    case GLFW.GLFW_KEY_Y -> page.redo();
                    case GLFW.GLFW_KEY_D -> page.duplicate();
                    case GLFW.GLFW_KEY_EQUAL, GLFW.GLFW_KEY_KP_ADD -> page.zoom(page.zoom() * 1.25);
                    case GLFW.GLFW_KEY_MINUS, GLFW.GLFW_KEY_KP_SUBTRACT -> page.zoom(page.zoom() / 1.25);
                    case GLFW.GLFW_KEY_0, GLFW.GLFW_KEY_KP_0 -> page.zoom(1.0);
                    default -> {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    /**
     * For a picture: {@code start} is the first page with a few drawings opened before; a drawing's name (bookshop,
     * railway, shop, night, greenhouse, network, hall) or its code opens it; {@code pick.3} picks a shape, and anything
     * else is for the page in front, as {@code live}, {@code ways}, {@code try} and {@code cut}. Several at once with
     * commas between.
     */
    @Override
    public void showExample(final String shown) {
        for (final String one : shown.split(",")) {
            final Drawing drawing = one.startsWith(DrawingCode.HEAD) ? DrawingCode.read(one)
                    : ParadoxExamples.drawing(one);
            if (one.equals("start")) {
                this.recent.example();
            } else if (drawing != null) {
                this.show(drawing, "");
            } else if (this.page() != null && one.startsWith("pick.")) {
                this.pickShape(Integer.parseInt(one.substring(one.indexOf('.') + 1)));
            } else if (one.startsWith("tab.")) {
                this.front = Integer.parseInt(one.substring(one.indexOf('.') + 1));
            } else if (this.page() != null) {
                this.page().example(one);
            }
        }
    }

    // what the server answers

    private static List<ParadoxApp> at(final IHostAddress host) {
        return List.copyOf(OPEN).stream().filter(one -> one.session.host().equals(host)).toList();
    }

    static void facts(final ParadoxFactsPayload payload) {
        at(payload.host()).stream().map(ParadoxApp::page).forEach(page -> {
            if (page instanceof ParadoxPlanPage plan) {
                plan.told(payload);
            } else if (page instanceof ParadoxAutomationPage automation) {
                automation.told(payload);
            }
        });
    }

    static void network(final ParadoxNetworkPayload payload) {
        final Set<ParadoxPage> told = new HashSet<>();
        at(payload.host()).forEach(app -> app.pages.stream().filter(told::add).forEach(page -> {
            if (page instanceof ParadoxNetworkPage network) {
                network.told(payload);
            } else if (page instanceof ParadoxHallPage hall) {
                hall.told(payload);
            }
        }));
    }

    static void sent(final ParadoxSentPayload payload) {
        at(payload.host()).forEach(app -> List.copyOf(app.dialogs).forEach(dialog -> {
            if (dialog instanceof ParadoxSendDialog send) {
                send.told(payload);
            }
        }));
    }

    static void missing(final ParadoxMissingPayload payload) {
        at(payload.host()).forEach(app -> List.copyOf(app.dialogs).forEach(dialog -> {
            if (dialog instanceof ParadoxMissingDialog missing) {
                missing.told(payload);
            }
        }));
    }

    // what other programs and a recipe viewer hand over

    /** Whether the computer of the open desktop has it, for a program that would hand it something. */
    static boolean installed() {
        return ActiveDesktop.installedProgramIds().contains(ID.getPath());
    }

    /** Opens a drawing another program made, in the window there is or in one opened for it. */
    static void hand(final Drawing drawing) {
        handed = drawing;
        DesktopScreen.requestOpen(ID.toString());
    }

    /** The window in front of that desktop with a plan open, which a recipe viewer's button adds a step to, or null. */
    @Nullable
    public static ParadoxApp planning(final DesktopScreen desktop) {
        return List.copyOf(OPEN).stream().filter(one -> desktop.isFront(one)
                && one.page() instanceof ParadoxPlanPage).findFirst().orElse(null);
    }

    /**
     * Adds a recipe a viewer shows to the plan in front, as a step.
     *
     * @param recipe  its id, or empty for one with none
     * @param takes   what goes in, as the viewer shows it
     * @param gives   what comes out
     * @param chances how often each of those comes, in a hundred
     */
    public void addRecipe(final String recipe, final List<PatternWorkbench.DataCell> takes,
                          final List<PatternWorkbench.DataCell> gives, final List<Integer> chances) {
        if (this.page() instanceof ParadoxPlanPage plan && !gives.isEmpty()) {
            final ParadoxRecipes.Way known = ParadoxRecipes.byId(recipe);
            plan.add(known != null ? known : ParadoxRecipes.shown(recipe, takes, gives, chances));
        }
    }

    // for the tests

    /** The window opened last, or null. */
    @Nullable
    public static ParadoxApp latest() {
        return List.copyOf(OPEN).stream().max((one, other) -> Integer.compare(one.session.window(),
                other.session.window())).orElse(null);
    }

    /** Where something is on the desktop, by its name in the window or in the one it opened over itself. */
    public int[] at(final String id) {
        final int[] at = this.hits.centre(id);
        return at != null ? at : this.dialogs.isEmpty() ? new int[] {0, 0} : this.dialogs.getLast().at(id);
    }

    /** Opens the drawing those words are, as opening its file does. */
    public void openWords(final String words) {
        final Drawing read = Drawing.read(words);
        if (read != null) {
            this.show(read, "");
        }
    }

    /** The drawing in front, as its file has it; empty on the first page. */
    public String words() {
        return this.page() == null ? "" : this.page().drawing().write();
    }

    /** What the foot of the window says. */
    public String says() {
        return this.page() == null ? "" : this.page().says();
    }

    /** Picks a shape of the drawing in front, by its number. */
    public void pickShape(final int id) {
        if (this.page() != null) {
            this.page().pick(this.page().drawing().shape(id));
        }
    }
}
