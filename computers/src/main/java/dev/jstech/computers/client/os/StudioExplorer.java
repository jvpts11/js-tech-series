/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import static dev.jstech.computers.client.os.VirtualStudioLoader.join;
import static dev.jstech.computers.client.os.VirtualStudioLoader.shortName;

import dev.jstech.computers.client.os.StudioTree.Fold;
import dev.jstech.computers.client.os.StudioTree.Kind;
import dev.jstech.computers.client.os.StudioTree.Row;
import dev.jstech.computers.operation.payload.DiskFilesPayload;
import dev.jstech.computers.os.edit.project.ProjectFile;
import dev.jstech.computers.portable.app.AppFacts;
import dev.jstech.core.client.gui.component.Button;
import dev.jstech.core.client.gui.component.ListView;
import dev.jstech.core.client.gui.component.Panel;
import dev.jstech.core.client.gui.component.SearchField;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

/**
 * Virtual Studio's Solution Explorer, a tool window of its own at the studio's side: framed apart from the code, its
 * name on a bar with what shuts every branch and what puts it away, a field that searches it, and the solution's tree
 * under them, each level marked by a line down its branch.
 */
final class StudioExplorer {

    private final CodeWorkspace workspace;
    private final VirtualStudioLoader loader;
    private final Supplier<StudioSkin> look;
    private final Supplier<String> icons;
    private final Supplier<StudioBuildProgress> progress;
    private final Function<ProjectFile, String> language;
    private final Consumer<String> properties;
    private final IRowMenu menu;
    private final Panel root;
    private final ListView<Row> rows;
    private final SearchField search;
    private final Button shutAll;
    private final Button away;
    /* The projects shut, the dependencies open, and the folders turned from how they start. */
    private final Set<String> collapsed = new LinkedHashSet<>();
    private final Set<String> dependenciesOpen = new LinkedHashSet<>();
    private final Set<String> turned = new LinkedHashSet<>();
    private boolean shown = true;

    private static final int ROW_H = 12;
    private static final int STEP = 8;
    private static final float ICON = 0.67F;
    private static final float SMALL = ShellPen.SMALL;
    /* From a row's edge to the arrow of its first level, and the room of an arrow before what it opens. */
    private static final int LEFT = 7;
    private static final int ARROW = 5;
    /** The room at a row's end for how the build stands on it. */
    private static final int MARK_W = 14;
    private static final int SEARCH_MAX = 40;
    private static final int SEARCH_H = 11;
    private static final int PAD = 2;
    /* The least height the search is worth its room in. */
    private static final int LEAST_SEARCHED = 84;
    private static final String[] SHUT = {"X..", ".X.", "..X", ".X.", "X.."};
    private static final String[] OPEN = {"X...X", ".X.X.", "..X.."};
    private static final String[] SHUT_ALL = {"XXXXX..", "X...X..", "X.X.XXX", "X...X.X", "XXXXX.X", "..X...X",
        "..XXXXX"};
    private static final String[] CROSS = {"X...X", ".X.X.", "..X..", ".X.X.", "X...X"};

    /**
     * An explorer whose parts are {@code root}'s.
     *
     * @param icons      the icon set of the system's look
     * @param language   what a project's dependencies call its language and version
     * @param properties shows a project's properties
     * @param menu       opens a row's menu
     */
    StudioExplorer(final Panel root, final CodeWorkspace workspace, final VirtualStudioLoader loader,
                   final Supplier<StudioSkin> look, final Supplier<String> icons,
                   final Supplier<StudioBuildProgress> progress, final Function<ProjectFile, String> language,
                   final Consumer<String> properties, final IRowMenu menu) {
        this.root = root;
        this.workspace = workspace;
        this.loader = loader;
        this.look = look;
        this.icons = icons;
        this.progress = progress;
        this.language = language;
        this.properties = properties;
        this.menu = menu;
        this.rows = root.add(new ListView<>(this::tree, ROW_H, this::drawRow)).setOnClick(this::onRow);
        this.search = root.add(new SearchField(SEARCH_MAX));
        this.search.setPlaceholder(GameText.resolve(VirtualStudioTexts.SEARCH_EXPLORER));
        this.shutAll = root.add(key(SHUT_ALL, VirtualStudioTexts.COLLAPSE_ALL, this::shutEverything));
        this.away = root.add(key(CROSS, StudioTexts.CLOSE, () -> show(false)));
    }

    /** The words and the open branches it is shared by, as every window of the machine. */
    void shares(final SharedFields fields) {
        fields.on("explorer", () -> this.shown, this::show)
                .words("collapsed", () -> this.collapsed, told -> replace(this.collapsed, told))
                .words("dependencies", () -> this.dependenciesOpen, told -> replace(this.dependenciesOpen, told))
                .words("folders", () -> this.turned, told -> replace(this.turned, told));
    }

    /** Whether the player has it out; the debugger and the emulator take its place all the same. */
    boolean shown() {
        return this.shown;
    }

    void show(final boolean out) {
        this.shown = out;
        if (!out && this.search.isFocused()) {
            this.root.focus(null);
        }
    }

    /** Whether it stands there now: its parts are drawn and pressed, or are not. */
    void setVisible(final boolean visible) {
        this.rows.setVisible(visible);
        this.search.setVisible(visible);
        this.shutAll.setVisible(visible);
        this.away.setVisible(visible);
    }

    /** Whether what is typed goes to its search. */
    boolean typing() {
        return this.search.visible() && this.search.isFocused();
    }

    /** Draws its frame and lays its parts out in the room given it. */
    void lay(final GuiGraphics g, final Font font, final int x, final int y, final int width, final int height) {
        final StudioSkin skin = this.look.get();
        final int keys = 2 * StudioSkin.TOOL_HEAD;
        skin.tool(g, font, x, y, width, height, GameText.resolve(VirtualStudioTexts.SOLUTION_EXPLORER), keys);
        this.away.setBounds(x + width - StudioSkin.TOOL_HEAD, y + 1, StudioSkin.TOOL_HEAD - 1,
                StudioSkin.TOOL_HEAD - 2);
        this.shutAll.setBounds(x + width - keys, y + 1, StudioSkin.TOOL_HEAD - 1, StudioSkin.TOOL_HEAD - 2);
        final boolean searched = height >= LEAST_SEARCHED;
        this.search.setVisible(searched);
        this.search.setBounds(x + PAD, y + StudioSkin.TOOL_HEAD + PAD, width - 2 * PAD, SEARCH_H);
        final int top = y + StudioSkin.TOOL_HEAD + (searched ? SEARCH_H + 2 * PAD : 1);
        this.rows.setBounds(x + 1, top, width - 2, y + height - 1 - top);
    }

    /** What to say of what is under the mouse, or nothing. */
    @Nullable
    TextKey tooltip(final double mx, final double my) {
        if (!this.away.visible()) {
            return null;
        }
        return this.away.contains(mx, my) ? StudioTexts.CLOSE
                : this.shutAll.contains(mx, my) ? VirtualStudioTexts.COLLAPSE_ALL : null;
    }

    /** Turns the tree as the wheel does. */
    boolean scroll(final double delta) {
        return this.rows.mouseScrolled(this.rows.x(), this.rows.y(), delta);
    }

    /** The tree's rows, top to bottom. */
    List<Row> tree() {
        final StudioTree tree = new StudioTree(this.search.query());
        if (this.loader.solution() == null) {
            folder(tree);
        } else {
            solution(tree);
        }
        return tree.rows();
    }

    /** The middle of row {@code index}, window-relative. */
    int[] rowCenter(final int index) {
        return this.rows.rowCenter(index);
    }

    /** The middle of its search, of what shuts every branch and of what puts it away, window-relative. */
    int[][] partCenters() {
        return new int[][] {this.search.center(), this.shutAll.center(), this.away.center()};
    }

    /* A plain folder: what is in it, as the disk has it. */
    private void folder(final StudioTree tree) {
        final String name = shortName(this.loader.dir());
        tree.branch(0, name.isEmpty() ? "C:\\" : name, Kind.SOLUTION, "", this.loader.dir(), true, false);
        for (final CodeWorkspace.TreeRow row : this.workspace.tree()) {
            final DiskFilesPayload.WireFile file = row.file();
            if (file.directory()) {
                tree.branch(row.depth() + 1, shortName(file.path()), Kind.ON_DISK, "", file.path(),
                        this.workspace.isExpanded(file.path()), false);
            } else {
                tree.leaf(row.depth() + 1, shortName(file.path()), Kind.ON_DISK, "", file.path());
            }
        }
    }

    private void solution(final StudioTree tree) {
        tree.branch(0, GameText.resolve(VirtualStudioTexts.SOLUTION_NODE.with(this.loader.solution().name(),
                this.loader.projects().size())), Kind.SOLUTION, "", this.loader.dir(), true, false);
        for (final ProjectFile project : this.loader.projects().values()) {
            final String name = project.name();
            final String dir = this.loader.projectDir(name);
            if (!tree.branch(1, name, Kind.PROJECT, name, dir, !this.collapsed.contains(name),
                    name.equals(this.loader.startupName()))) {
                continue;
            }
            if (tree.branch(2, GameText.resolve(VirtualStudioTexts.DEPENDENCIES), Kind.DEPENDENCIES, name, "",
                    this.dependenciesOpen.contains(name), false)) {
                tree.leaf(3, this.language.apply(project), Kind.DEPENDENCY, name, "");
                project.references().forEach(reference -> tree.leaf(3, reference, Kind.DEPENDENCY, name, ""));
            }
            tree.leaf(2, GameText.resolve(VirtualStudioTexts.PROPERTIES), Kind.PROPERTIES, name, "");
            tree.files(2, name, filesOf(project, dir), path -> join(dir, path), this::open);
        }
    }

    /* A project's files, by their path from its folder: its sources, what an app says it is, and what it built. */
    private Map<String, Kind> filesOf(final ProjectFile project, final String dir) {
        final Map<String, Kind> files = new LinkedHashMap<>();
        project.sources().forEach(source -> files.put(source, Kind.SOURCE));
        if (project.kind() == ProjectFile.Kind.PHONE_APP) {
            files.put(AppFacts.FILE, Kind.ON_DISK);
        }
        final int own = join(dir, "").length();
        for (final DiskFilesPayload.WireFile built : this.workspace.filesUnder(join(dir,
                VirtualStudioLoader.BUILT_DIR))) {
            files.put(built.path().substring(own), Kind.OUTPUT);
        }
        return files;
    }

    /* Whether a project's folder stands open: one of sources does from the start, that of what was built does not. */
    private boolean open(final String folder) {
        return shortName(folder).equals(VirtualStudioLoader.BUILT_DIR) == this.turned.contains(folder);
    }

    private void onRow(final int index, final int button, final double mx, final double my) {
        final List<Row> all = tree();
        if (index < 0 || index >= all.size()) {
            return;
        }
        final Row row = all.get(index);
        if (button == 1) {
            this.menu.open(row, mx, my);
            return;
        }
        switch (row.kind()) {
            case PROJECT -> turn(this.collapsed, row.project());
            case DEPENDENCIES -> turn(this.dependenciesOpen, row.project());
            case FOLDER -> turn(this.turned, row.path());
            case PROPERTIES -> this.properties.accept(row.project());
            case SOURCE, OUTPUT -> this.workspace.open(row.path());
            case ON_DISK -> {
                if (row.fold() == Fold.NONE) {
                    this.workspace.open(row.path());
                } else {
                    this.workspace.toggleFolder(row.path());
                }
            }
            default -> {
                // The solution stays open, and a dependency is only named.
            }
        }
    }

    /* Shuts every branch but the solution's own. */
    private void shutEverything() {
        this.dependenciesOpen.clear();
        for (final Row row : tree()) {
            if (row.fold() != Fold.OPEN) {
                continue;
            }
            if (row.kind() == Kind.PROJECT) {
                this.collapsed.add(row.project());
            } else if (row.kind() == Kind.FOLDER) {
                turn(this.turned, row.path());
            } else if (row.kind() == Kind.ON_DISK) {
                this.workspace.toggleFolder(row.path());
            }
        }
    }

    private void drawRow(final GuiGraphics g, final UiContext ctx, final Row row, final int index, final int x,
                         final int y, final int width, final int height, final boolean hovered,
                         final boolean selected) {
        final StudioSkin skin = this.look.get();
        skin.listRow(g, x, y, width, height, hovered, selected);
        final ShellPen pen = new ShellPen(g, ctx.font(), null, -1, -1);
        // A line down each branch it hangs from, under that branch's arrow.
        for (int level = 0; level < row.depth(); level++) {
            pen.rect(x + LEFT + level * STEP - 0.5F, y, 1, height, skin.colours().guide());
        }
        final float arrow = x + LEFT + row.depth() * STEP;
        final float middle = y + height / 2.0F;
        if (row.fold() != Fold.NONE) {
            pen.glyphMid(row.fold() == Fold.OPEN ? OPEN : SHUT, arrow, middle, skin.text());
        }
        final float icon = arrow + ARROW;
        final float iconW = FileIcons.SIZE * ICON;
        g.pose().pushPose();
        g.pose().translate(icon, middle - iconW / 2.0F, 0.0F);
        g.pose().scale(ICON, ICON, 1.0F);
        FileIcons.draw(g, 0, 0, iconOf(row), this.icons.get());
        g.pose().popPose();
        // While a build goes on, what the compiler has been through is ticked and what it is on is marked.
        final StudioBuildProgress.Mark mark = switch (row.kind()) {
            case PROJECT -> this.progress.get().of(row.project());
            case SOURCE -> this.progress.get().of(row.path());
            default -> StudioBuildProgress.Mark.NONE;
        };
        final float words = icon + iconW + 3;
        final float room = x + width - (mark == StudioBuildProgress.Mark.NONE ? PAD : MARK_W) - words;
        final boolean quiet = row.kind() == Kind.DEPENDENCY || row.kind() == Kind.OUTPUT;
        final int ink = quiet && !selected ? skin.dim() : skin.listRowText(selected);
        final float line = middle - 4 * SMALL;
        if (row.strong()) {
            pen.bold(pen.cutBold(row.label(), room, SMALL), words, line, ink, SMALL);
        } else {
            pen.text(pen.cut(row.label(), room, SMALL), words, line, ink, SMALL);
        }
        StudioBuildProgress.drawMark(g, ctx.font(), mark, x + width - MARK_W / 2.0F, middle);
    }

    /* The icon beside a row: what the system's explorer gives the same file, and a few of the tree's own. */
    private static FileIcons.Kind iconOf(final Row row) {
        return switch (row.kind()) {
            case SOLUTION -> FileIcons.Kind.BUNDLE;
            case PROJECT -> FileIcons.Kind.PROGRAM;
            case DEPENDENCIES, FOLDER -> FileIcons.Kind.FOLDER;
            case DEPENDENCY -> FileIcons.Kind.BIN;
            case PROPERTIES -> FileIcons.Kind.CFG;
            case SOURCE, OUTPUT -> FileIcons.kindOfPath(row.path(), false);
            case ON_DISK -> FileIcons.kindOfPath(row.path(), row.fold() != Fold.NONE);
        };
    }

    /* A key of the bar with its name: a drawing, lit under the mouse. */
    private Button key(final String[] drawing, final TextKey says, final Runnable does) {
        final Button key = new Button("", does).setFocusable(false).setFace((g, ctx, x, y, width, height, lit,
                pressed, enabled) -> {
            final StudioSkin skin = this.look.get();
            if (lit) {
                g.fill(x, y, x + width, y + height, skin.colours().picked());
            }
            new ShellPen(g, ctx.font(), null, -1, -1).glyphMid(drawing, x + width / 2.0F, y + height / 2.0F,
                    skin.text());
        });
        key.setSpoken(Component.literal(GameText.resolve(says)));
        return key;
    }

    private static void turn(final Set<String> set, final String one) {
        if (!set.remove(one)) {
            set.add(one);
        }
    }

    private static void replace(final Set<String> set, final Iterable<String> told) {
        set.clear();
        told.forEach(set::add);
    }

    /** Opens the menu of a row where the mouse is. */
    @FunctionalInterface
    interface IRowMenu {

        void open(Row row, double mx, double my);
    }
}
