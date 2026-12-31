/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.api.language.IProgrammingLanguage;
import dev.jstech.computers.diagram.Drawing;
import dev.jstech.computers.diagram.Drawing.Shape;
import dev.jstech.computers.diagram.classes.ClassDrawing;
import dev.jstech.computers.diagram.classes.ClassDrawing.Tie;
import dev.jstech.computers.diagram.classes.SourceOutline;
import dev.jstech.computers.operation.payload.FolderContentPayload;
import dev.jstech.computers.operation.payload.RequestFolderContentPayload;
import dev.jstech.computers.os.edit.CodeRuns;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** A drawing of a program's classes, read from its sources and written back, what is in the methods left alone. */
final class ParadoxClassesPage extends ParadoxPage implements CodeFileReplies.IReader {

    /** Each source of the project as it stands on the disk, by its path. */
    private final Map<String, String> files = new LinkedHashMap<>();
    private boolean read;
    private boolean code = true;
    private static final int EDGE = 6;
    private static final int ROW_H = 11;
    private static final String FOLDER = "folder";
    private static final String ABSTRACT = "abstract";
    private static final String INTERFACE = "interface";
    private static final String ENUM = "enum";
    private static final String IS_ONE = "is";
    private static final String HAS_ONE = "has";
    private static final String HAS_MANY = "many";
    private static final String[] TRIANGLE = {"...X...", "..XoX..", ".XoooX.", "XXXXXXX"};
    private static final String[] DIAMOND = {"..X..", ".XXX.", "XXXXX", ".XXX.", "..X.."};
    private static final String[] MINUS = {".....", ".....", "XXXXX"};
    private static final String[] HASH = {".X.X.", "XXXXX", ".X.X.", "XXXXX", ".X.X."};

    ParadoxClassesPage(final ParadoxApp app, final Drawing drawing, final String path) {
        super(app, drawing, path);
        this.measure();
        if (!this.folder().isEmpty()) {
            // A drawing of a project with nothing drawn yet is of all of it.
            this.read = drawing.of(ClassDrawing.TYPE).isEmpty();
            this.survey();
        }
    }

    // the project

    private String folder() {
        return this.drawing().choice(FOLDER, "");
    }

    /** Has the project's folder picked, and its types drawn. */
    void read() {
        this.app().files().pickFolder(ParadoxClassTexts.PICK_FOLDER, picked -> {
            this.drawing().choose(FOLDER, picked);
            if (this.drawing().title().isBlank()) {
                this.drawing().title(picked.substring(picked.lastIndexOf('/') + 1));
            }
            this.read = true;
            this.survey();
        });
    }

    private void survey() {
        if (!OffscreenDesktop.drawingFace()) {
            CodeFileReplies.expectFolder(this, this.folder());
            this.app().session().send(new RequestFolderContentPayload(this.app().session().host(), this.folder(),
                    ClassDrawing.SOURCE));
        }
    }

    @Override
    void example(final String part) {
        this.files.putAll(ParadoxExamples.files());
        this.drawing().choose(FOLDER, "progs/Greenhouse");
        this.changed();
    }

    @Override
    public void onFolder(final FolderContentPayload folder) {
        this.files.clear();
        folder.files().forEach(file -> this.files.put(file.path(), file.text()));
        if (!this.read) {
            return;
        }
        this.read = false;
        if (this.files.isEmpty()) {
            this.app().tell(PagePen.say(ParadoxClassTexts.NONE_THERE));
            return;
        }
        this.change(() -> {
            final boolean first = this.drawing().of(ClassDrawing.TYPE).isEmpty();
            final Set<Integer> known = new HashSet<>(this.drawing().of(ClassDrawing.TYPE).stream()
                    .map(Shape::id).toList());
            ClassDrawing.read(this.drawing(), this.files);
            this.measure();
            if (first) {
                this.lay();
            } else {
                this.drawing().of(ClassDrawing.TYPE).stream().filter(one -> !known.contains(one.id())).forEach(one -> {
                    final int[] at = this.drawing().free(one.w(), one.h(), 360);
                    one.move(at[0], at[1]);
                });
            }
        });
    }

    private String namespace() {
        return this.files.values().stream().map(text -> SourceOutline.of(text).namespace())
                .filter(one -> !one.isEmpty()).findFirst().orElse(ParadoxApp.plain(this.title())
                        .replaceAll("[^A-Za-z0-9_]", ""));
    }

    private Map<String, String> toWrite() {
        return ClassDrawing.write(this.drawing(), this.files, this.folder().isEmpty() ? "" : this.folder() + "/",
                this.namespace());
    }

    private void write() {
        if (this.folder().isEmpty()) {
            this.app().files().pickFolder(ParadoxClassTexts.PICK_FOLDER, picked -> {
                this.drawing().choose(FOLDER, picked);
                this.write();
            });
            return;
        }
        final Map<String, String> all = this.toWrite();
        all.forEach(this.app().files()::write);
        this.files.putAll(all);
        this.change(() -> ClassDrawing.read(this.drawing(), this.files));
        this.app().tell(PagePen.say(ParadoxClassTexts.WRITTEN.of(all.size())));
    }

    // drawing it

    @Override
    void changed() {
        this.measure();
    }

    private void measure() {
        for (final Shape type : this.drawing().of(ClassDrawing.TYPE)) {
            float wide = this.app().wide(type.says(ClassDrawing.NAME)) * 1.25F + 14;
            int rows = 0;
            int lists = 0;
            for (final String list : listsOf(type)) {
                for (final String one : type.list(list)) {
                    wide = Math.max(wide, this.app().wide(ClassDrawing.bare(one)) + 19);
                    rows++;
                }
                lists += type.list(list).isEmpty() ? 0 : 1;
            }
            type.size(Math.max(74, Math.min(150, Math.round(wide))),
                    headOf(type) + 6 + rows * ROW_H + (lists > 1 ? 5 : 0));
        }
    }

    private static List<String> listsOf(final Shape type) {
        return type.says(ClassDrawing.KIND).equals(ENUM) ? List.of(ClassDrawing.CONSTANTS)
                : List.of(ClassDrawing.FIELDS, ClassDrawing.METHODS);
    }

    private static String over(final Shape type) {
        final String kind = type.says(ClassDrawing.KIND);
        return ClassDrawing.has(type, ABSTRACT) ? ABSTRACT : kind.equals("class") ? "" : kind;
    }

    private static int headOf(final Shape type) {
        return over(type).isEmpty() ? 14 : 23;
    }

    private static int colourOf(final Shape type) {
        final ParadoxPalette.Kinds k = ParadoxPalette.kinds();
        return type.says(ClassDrawing.KIND).equals(INTERFACE) ? k.ifaceInk() : type.says(ClassDrawing.KIND)
                .equals(ENUM) ? k.data() : k.classes();
    }

    @Override
    void shapes(final ParadoxPen pen) {
        final ParadoxPalette.Colours c = pen.colours();
        for (final Tie tie : ClassDrawing.ties(this.drawing())) {
            final Shape from = this.drawing().shape(tie.from());
            final Shape to = this.drawing().shape(tie.to());
            if (from != null && to != null) {
                this.tie(pen, tie.kind(), from, to);
            }
        }
        for (final Shape shape : this.drawing().shapes()) {
            if (shape.type().equals(ClassDrawing.TYPE)) {
                this.type(pen, shape);
            } else {
                pen.note(shape);
                if (this.isPicked(shape)) {
                    pen.picked(shape.x(), shape.y(), shape.w(), shape.h());
                }
            }
        }
        if (this.drawing().shapes().isEmpty()) {
            pen.text(PagePen.say(ParadoxTexts.NOTHING_HERE), 8, 30, c.dim(), ShellPen.SMALL);
        }
    }

    private void type(final ParadoxPen pen, final Shape type) {
        final ParadoxPalette.Colours c = pen.colours();
        final float x = type.x();
        final float y = type.y();
        final float w = type.w();
        final int colour = colourOf(type);
        final int head = headOf(type);
        final boolean picked = this.isPicked(type);
        pen.box(x, y, w, type.h(), c.paper());
        pen.rect(x, y, w, head, PagePen.mix(colour, c.paper(), 0.86));
        if (!over(type).isEmpty()) {
            pen.textMid(over(type), x + w / 2, y + 3, colour, ShellPen.TINY);
        }
        pen.boldMid(pen.cutBold(type.says(ClassDrawing.NAME), w - 6, ShellPen.SMALL), x + w / 2, y + head - 11,
                c.ink(), ShellPen.SMALL);
        pen.rect(x, y + head, w, ShellPen.THIN, colour);
        float at = y + head + 4;
        boolean before = false;
        for (final String list : listsOf(type)) {
            final List<String> all = type.list(list);
            if (before && !all.isEmpty()) {
                pen.rect(x, at, w, ShellPen.THIN, PagePen.mix(colour, c.paper(), 0.5));
                at += 5;
            }
            for (final String one : all) {
                if (list.equals(ClassDrawing.CONSTANTS)) {
                    pen.glyph(ParadoxSigns.SPOT, x + 5, at + 2, colour);
                } else {
                    final char sign = ClassDrawing.sign(type, one);
                    pen.glyph(sign == '+' ? ParadoxSigns.PLUS : sign == '#' ? HASH : MINUS, x + 4, at + 1,
                            sign == '+' ? c.good() : sign == '#' ? c.warn() : c.bad());
                }
                pen.text(pen.cut(ClassDrawing.bare(one), w - 17, ShellPen.SMALL), x + 13, at, c.ink(),
                        ShellPen.SMALL);
                at += ROW_H;
            }
            before |= !all.isEmpty();
        }
        pen.frame(x, y, w, type.h(), picked ? c.picked() : colour, picked ? ShellPen.EDGE : ShellPen.THIN);
    }

    private void tie(final ParadoxPen pen, final Tie.Kind kind, final Shape from, final Shape to) {
        final int colour = pen.colours().flow();
        if (kind == Tie.Kind.HAS || kind == Tie.Kind.HAS_MANY) {
            final float[] way = ParadoxTablesPage.between(from, to);
            pen.path(way, colour, 1, 0, 0);
            pen.glyphMid(DIAMOND, way[0] + Math.signum(way[2] - way[0]) * 2.5F,
                    way[1] + Math.signum(way[3] - way[1]) * 2.5F, colour);
            if (kind == Tie.Kind.HAS_MANY) {
                final int last = way.length - 2;
                pen.text("0..*", way[last] + (way[last] < way[last - 2] ? 4 : -16), way[last + 1]
                        + (way[last + 1] == way[last - 1] ? -8 : way[last + 1] < way[last - 1] ? 6 : -10),
                        pen.colours().dim(), ShellPen.TINY);
            }
            return;
        }
        final float on = kind == Tie.Kind.DOES ? 3 : 0;
        final float gap = kind == Tie.Kind.DOES ? 2 : 0;
        final float middle = from.x() + from.w() / 2.0F;
        final float into = to.x() + to.w() / 2.0F;
        final float foot = to.y() + to.h();
        if (from.y() >= foot + 6) {
            final float elbow = foot + (from.y() - foot) / 2;
            pen.path(new float[] {middle, from.y(), middle, elbow, into, elbow, into, foot + 5}, colour, 1, on, gap);
            pen.texels(TRIANGLE, into - 4.67F, foot + 1, 1.33F, letter -> letter == 'X' ? colour : letter == 'o'
                    ? pen.colours().paper() : 0);
            return;
        }
        pen.path(ParadoxTablesPage.between(from, to), colour, 1, on, gap);
    }

    // the panel

    @Override
    int sideWidth() {
        return 158;
    }

    @Override
    void side(final ParadoxPen pen, final UiContext ctx, final int x, final int y, final int w, final int h) {
        final Shape picked = this.picked();
        final int left = x + EDGE;
        final int wide = w - 2 * EDGE;
        if (picked != null && picked.type().equals(ClassDrawing.NOTE)) {
            this.noteSide(pen, ctx, picked, left, y, wide);
        } else if (picked != null) {
            this.typeSide(pen, ctx, picked, left, y, wide, h);
        } else {
            this.projectSide(pen, left, y, wide, h);
        }
    }

    private void projectSide(final ParadoxPen pen, final int x, final int y, final int w, final int h) {
        final PagePen page = pen.page();
        pen.bold(PagePen.say(ParadoxClassTexts.THIS_PROGRAM), x, y + 6, page.ink(), ShellPen.WORDS);
        pen.section(x, y + 22, w, PagePen.say(ParadoxClassTexts.FOLDER), null);
        pen.text(pen.cut(this.folder().isEmpty() ? PagePen.say(ParadoxClassTexts.NO_FOLDER) : this.folder(), w,
                ShellPen.SMALL), x, y + 31, page.ink(), ShellPen.SMALL);
        final Map<String, String> all = this.toWrite();
        int at = y + 48;
        if (!all.isEmpty()) {
            pen.section(x, at, w, PagePen.say(ParadoxClassTexts.NOT_WRITTEN.of(all.size())), null);
            at += 9;
            for (final String path : all.keySet()) {
                if (at + 10 > y + h - 40) {
                    break;
                }
                pen.glyph(ParadoxSigns.CLASS, x, at + 1, pen.colours().warn());
                pen.text(pen.cut(path.substring(path.lastIndexOf('/') + 1), w - 12, ShellPen.SMALL), x + 10, at,
                        page.ink(), ShellPen.SMALL);
                at += 11;
            }
        }
        page.button("read.project", x, y + h - 37, w, PagePen.say(ParadoxClassTexts.READ_PROJECT), false, this::read);
        page.button("write.project", x, y + h - 20, w, PagePen.say(ParadoxClassTexts.WRITE_PROJECT), true,
                this::write);
    }

    private void typeSide(final ParadoxPen pen, final UiContext ctx, final Shape type, final int x, final int y,
                          final int w, final int h) {
        final PagePen page = pen.page();
        final String path = type.says(ClassDrawing.FILE);
        final String file = path.isEmpty() ? type.says(ClassDrawing.NAME) + ClassDrawing.SOURCE
                : path.substring(path.lastIndexOf('/') + 1);
        pen.glyph(ParadoxSigns.CLASS, x, y + 7, colourOf(type));
        pen.bold(pen.cutBold(file, w - 74, ShellPen.SMALL), x + 10, y + 6, page.ink(), ShellPen.SMALL);
        int right = x + w - page.smallW(PagePen.say(ParadoxClassTexts.CODE)) - 8;
        page.chip("see.code", right, y + 2, PagePen.say(ParadoxClassTexts.CODE), this.code, () -> this.code = true);
        right -= page.smallW(PagePen.say(ParadoxClassTexts.MEMBERS)) + 13;
        page.chip("see.members", right, y + 2, PagePen.say(ParadoxClassTexts.MEMBERS), !this.code,
                () -> this.code = false);
        if (this.code) {
            this.source(pen, type, path, x, y + 18, w, h - 50);
        } else {
            this.members(pen, ctx, type, x, y + 20, w, h - 44);
        }
        page.button("open.studio", x, y + h - 19, w, PagePen.say(ParadoxClassTexts.OPEN_STUDIO), false, () -> {
            if (path.isEmpty()) {
                this.write();
            } else {
                ActiveDesktop.requestOpenFileWith("virtual_studio", path);
            }
        });
    }

    /* The type's source as it would be written, what is between a method's braces on a ground of its own. */
    private void source(final ParadoxPen pen, final Shape type, final String path, final int x, final int y,
                        final int w, final int h) {
        final PagePen page = pen.page();
        final String text = ClassDrawing.written(type, this.files.getOrDefault(path, ""), this.namespace());
        final List<String> lines = text.lines().toList();
        final Set<Integer> yours = ClassDrawing.written(text);
        final float step = 11.2F;
        final int rows = (int) ((h - 8) / step);
        final int first = this.sideScroll(lines.size() * 11, rows * 11) / 11;
        pen.rect(x, y, w, h, page.page());
        for (int i = first; i < Math.min(lines.size(), first + rows); i++) {
            if (yours.contains(i)) {
                pen.rect(x + ShellPen.THIN, y + 3.4F + (i - first) * step, w - 2 * ShellPen.THIN, step,
                        ParadoxPalette.kinds().yours());
            }
        }
        pen.frame(x, y, w, h, page.line(), ShellPen.THIN);
        ParadoxCode.draw(pen, lines, spans(text), first, rows, x + 5, y + 5, w - 8, step);
        page.scrolled(x + w - 4, y + 1, h - 2, first, lines.size(), rows, to -> this.sideScrollTo(to * 11));
        pen.rect(x, y + h + 5, 5, 5, PagePen.mix(ParadoxPalette.kinds().yours(), pen.colours().good(), 0.2));
        pen.text(pen.cut(PagePen.say(ParadoxClassTexts.STAYS), w - 10, ShellPen.SMALL), x + 9, y + h + 4, page.dim(),
                ShellPen.SMALL);
    }

    private static List<CodeRuns.Span> spans(final String text) {
        final IProgrammingLanguage language = CodeWorkspace.languageOf("x" + ClassDrawing.SOURCE);
        final List<CodeRuns.Span> out = new ArrayList<>();
        if (language != null) {
            for (final IProgrammingLanguage.Token token : language.tokenize(text)) {
                out.add(new CodeRuns.Span(token.line(), token.column(), token.length(), switch (token.kind()) {
                    case KEYWORD -> CodeRuns.Ink.KEYWORD;
                    case NAME -> CodeRuns.Ink.NAME;
                    case TEXT -> CodeRuns.Ink.TEXT;
                    case NUMBER -> CodeRuns.Ink.NUMBER;
                    case COMMENT -> CodeRuns.Ink.COMMENT;
                    case SYMBOL -> CodeRuns.Ink.SYMBOL;
                }));
            }
        }
        return out;
    }

    /* The type's name, what it is, what it stands on, and each member in a line of its own to be changed. */
    private void members(final ParadoxPen pen, final UiContext ctx, final Shape type, final int x, final int y,
                         final int w, final int h) {
        this.app().field(pen, ctx, "type.name", type.says(ClassDrawing.NAME), x, y, w - 62, words -> this.change(() ->
                type.say(ClassDrawing.NAME, words.strip())));
        this.app().dropDown(pen, "type.kind", over(type).isEmpty() ? "class" : over(type), x + w - 58, y - 0, 58,
                List.of("class", ABSTRACT, INTERFACE, ENUM, "struct", "record").stream().map(one ->
                        new ContextMenu.Item(one, true, () -> this.change(() -> kind(type, one)))).toList());
        final boolean names = type.says(ClassDrawing.KIND).equals(ENUM);
        int at = y + 17;
        if (!names) {
            pen.section(x, at, w, PagePen.say(ParadoxClassTexts.STANDS_ON), null);
            this.app().field(pen, ctx, "type.bases", String.join(", ", type.list(ClassDrawing.BASES)), x, at + 8, w,
                    words -> this.change(() -> type.list(ClassDrawing.BASES, List.of(words.split(",")).stream()
                            .map(String::strip).filter(one -> !one.isEmpty()).toList())));
            at += 25;
        }
        final Map<String, TextKey> lists = new LinkedHashMap<>();
        if (names) {
            lists.put(ClassDrawing.CONSTANTS, ParadoxClassTexts.CONSTANTS);
        } else {
            lists.put(ClassDrawing.FIELDS, ParadoxClassTexts.FIELDS);
            lists.put(ClassDrawing.METHODS, ParadoxClassTexts.METHODS);
        }
        final int whole = lists.keySet().stream().mapToInt(list -> 9 + type.list(list).size() * 14).sum();
        int from = at - this.sideScroll(whole, y + h - 18 - at);
        final int top = at;
        for (final Map.Entry<String, TextKey> list : lists.entrySet()) {
            if (from >= top) {
                pen.section(x, from, w, PagePen.say(list.getValue()), null);
            }
            from += 9;
            final List<String> all = type.list(list.getKey());
            for (int i = 0; i < all.size(); i++) {
                final int place = i;
                if (from >= top && from + 12 <= y + h - 18) {
                    this.app().field(pen, ctx, list.getKey() + "." + i, all.get(i), x, from, w - 12, words ->
                            this.change(() -> ClassDrawing.change(type, list.getKey(), place, words.strip()
                                    .replaceAll(";$", ""))));
                    pen.glyph(ParadoxSigns.CLOSE, x + w - 8, from + 5, pen.over(x + w - 11, from, 11, 12)
                            ? pen.colours().bad() : pen.page().dim());
                    pen.spot(list.getKey() + ".off." + i, x + w - 11, from, 11, 12, () -> this.change(() ->
                            ClassDrawing.remove(type, list.getKey(), place)));
                }
                from += 14;
            }
        }
        final int low = y + h - 15;
        if (names) {
            pen.page().button("add.name", x, low, w, PagePen.say(ParadoxClassTexts.ADD_NAME), false, () ->
                    this.member(type, ClassDrawing.CONSTANTS, "Other"));
            return;
        }
        final boolean iface = type.says(ClassDrawing.KIND).equals(INTERFACE);
        final int half = (w - 4) / 2;
        if (!iface) {
            pen.page().button("add.field", x, low, half, PagePen.say(ParadoxClassTexts.ADD_FIELD), false, () ->
                    this.member(type, ClassDrawing.FIELDS, "private int count"));
        }
        pen.page().button("add.method", iface ? x : x + half + 4, low, iface ? w : half,
                PagePen.say(ParadoxClassTexts.ADD_METHOD), false, () -> this.member(type, ClassDrawing.METHODS,
                        iface ? "void Run()" : "public void Run()"));
    }

    private static void kind(final Shape type, final String kind) {
        final List<String> modifiers = new ArrayList<>(List.of(type.says(ClassDrawing.MODIFIERS).split(" ")));
        modifiers.removeIf(one -> one.isEmpty() || one.equals(ABSTRACT));
        if (kind.equals(ABSTRACT)) {
            modifiers.add(ABSTRACT);
        }
        type.say(ClassDrawing.MODIFIERS, String.join(" ", modifiers))
                .say(ClassDrawing.KIND, kind.equals(ABSTRACT) ? "class" : kind);
    }

    private void member(final Shape type, final String list, final String head) {
        this.change(() -> ClassDrawing.add(type, list, head));
        this.app().fields().enter(list + "." + (type.list(list).size() - 1));
    }

    // what its tools do

    @Override
    String[] sign() {
        return ParadoxSigns.CLASS;
    }

    @Override
    List<Tool> tools() {
        return List.of(
                new Tool("class", ParadoxSigns.CLASS, ParadoxClassTexts.CLASS, false, false, () ->
                        this.add("class", "NewClass")),
                new Tool("iface", ParadoxSigns.INTERFACE, ParadoxClassTexts.INTERFACE, false, false, () ->
                        this.add(INTERFACE, "INew")),
                new Tool("enum", ParadoxSigns.ENUM, ParadoxClassTexts.ENUM, false, false, () ->
                        this.add(ENUM, "NewNames")),
                new Tool("link", ParadoxSigns.LINK, ParadoxTexts.LINK, false, !this.linking().isEmpty(), () ->
                        this.app().dropAt("tool.link", List.of(
                                ParadoxApp.item(ParadoxClassTexts.IS_ONE, "", true, () -> this.link(IS_ONE)),
                                ParadoxApp.item(ParadoxClassTexts.HAS_ONE, "", true, () -> this.link(HAS_ONE)),
                                ParadoxApp.item(ParadoxClassTexts.HAS_MANY, "", true, () ->
                                        this.link(HAS_MANY))))),
                Tool.APART,
                new Tool("read", ParadoxSigns.READ, ParadoxClassTexts.READ_PROJECT, false, false, this::read),
                new Tool("write", ParadoxSigns.SEND, ParadoxClassTexts.WRITE_PROJECT, true, false, this::write));
    }

    private void add(final String kind, final String base) {
        this.change(() -> {
            String name = base;
            for (int n = 2; this.named(name); n++) {
                name = base + n;
            }
            final Shape made = this.draw(ClassDrawing.TYPE, 92, 40).say(ClassDrawing.KIND, kind)
                    .say(ClassDrawing.NAME, name);
            if (kind.equals(ENUM)) {
                ClassDrawing.add(made, ClassDrawing.CONSTANTS, "One");
            }
        });
        this.code = false;
        this.app().fields().enter("type.name");
    }

    private boolean named(final String name) {
        return this.drawing().of(ClassDrawing.TYPE).stream().anyMatch(one -> one.says(ClassDrawing.NAME).equals(name));
    }

    @Override
    void linked(final String kind, final Shape from, final Shape to) {
        if (from.type().equals(ClassDrawing.TYPE) && to.type().equals(ClassDrawing.TYPE)) {
            this.change(() -> ClassDrawing.tie(from, to, kind.equals(IS_ONE) ? Tie.Kind.EXTENDS
                    : kind.equals(HAS_ONE) ? Tie.Kind.HAS : Tie.Kind.HAS_MANY));
        }
    }

    @Override
    void opened(final Shape shape) {
        this.code = !this.code;
    }

    @Override
    void arranged() {
        this.change(this::lay);
    }

    /* What nothing stands on another for on top, and under each type what stands on it. */
    private void lay() {
        final Map<Integer, Integer> deep = new HashMap<>();
        final List<Tie> ties = ClassDrawing.ties(this.drawing()).stream().filter(one -> one.kind() == Tie.Kind.EXTENDS
                || one.kind() == Tie.Kind.DOES).toList();
        final List<Shape> all = this.drawing().of(ClassDrawing.TYPE);
        all.forEach(one -> deep.put(one.id(), 0));
        for (int round = 0; round < all.size(); round++) {
            for (final Tie tie : ties) {
                if (deep.get(tie.from()) <= deep.get(tie.to()) && deep.get(tie.to()) < all.size()) {
                    deep.put(tie.from(), deep.get(tie.to()) + 1);
                }
            }
        }
        int y = 14;
        final int most = deep.values().stream().mapToInt(Integer::intValue).max().orElse(0);
        for (int level = 0; level <= most; level++) {
            final int now = level;
            final List<Shape> row = all.stream().filter(one -> deep.get(one.id()) == now).toList();
            int x = 14;
            int tall = 0;
            for (final Shape one : row) {
                if (x > 14 && x + one.w() > 340) {
                    x = 14;
                    y += tall + 16;
                    tall = 0;
                }
                one.move(x, y);
                x += one.w() + 24;
                tall = Math.max(tall, one.h());
            }
            y += tall + 26;
        }
    }

    @Override
    String says() {
        if (this.files.isEmpty()) {
            return PagePen.say(ParadoxClassTexts.NO_PROJECT);
        }
        final int left = this.toWrite().size();
        return left == 0 ? PagePen.say(ParadoxClassTexts.SAME) : PagePen.say(ParadoxClassTexts.NOT_WRITTEN.of(left));
    }

    @Override
    boolean troubled() {
        return false;
    }

    @Override
    String unit() {
        return this.files.isEmpty() ? "" : PagePen.say(ParadoxClassTexts.FILES.of(this.files.size()));
    }

    @Override
    List<ContextMenu.Item> planItems() {
        return List.of(ParadoxApp.item(ParadoxTexts.NOTE, "", true, this::addNote));
    }

    @Override
    List<ContextMenu.Item> serverItems() {
        return List.of(ParadoxApp.item(ParadoxClassTexts.READ_PROJECT, "", true, this::read),
                ParadoxApp.item(ParadoxClassTexts.WRITE_PROJECT, "", true, this::write));
    }

    @Override
    String listed() {
        final StringBuilder out = new StringBuilder();
        for (final Shape type : this.drawing().of(ClassDrawing.TYPE)) {
            out.append(over(type).isEmpty() ? "class" : over(type)).append(' ').append(type.says(ClassDrawing.NAME))
                    .append('\n');
            listsOf(type).forEach(list -> type.list(list).forEach(one -> out.append("  ").append(one).append('\n')));
            out.append('\n');
        }
        return out.toString();
    }
}
