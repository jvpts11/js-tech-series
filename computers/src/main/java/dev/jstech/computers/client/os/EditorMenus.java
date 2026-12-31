/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.writing.TextFace;
import dev.jstech.computers.writing.TextStyle;
import dev.jstech.computers.writing.TextTools;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;
import net.minecraft.ChatFormatting;
import org.jetbrains.annotations.Nullable;

/** The menus of the text editors, each editor's by its own order; every item does what it says to the page. */
final class EditorMenus {

    /** The colours letters may have, by name, after the page's own ink. */
    private static final List<TextKey> COLOUR_NAMES = List.of(EditorMenuTexts.BLACK, EditorMenuTexts.BLUE,
            EditorMenuTexts.GREEN, EditorMenuTexts.RED, EditorMenuTexts.ORANGE, EditorMenuTexts.PURPLE,
            EditorMenuTexts.GREY);

    private EditorMenus() {
    }

    /** Frames 95's Notepad: Edit has the wrapping of words, and Search is a menu of its own. */
    static List<MenuStrip.Menu> ninetyFive(final EditorApp app) {
        return List.of(menu(EditorMenuTexts.FILE, () -> notepadFile(app)),
                menu(EditorMenuTexts.EDIT, () -> {
                    final List<ContextMenu.Item> out = new ArrayList<>(edit(app));
                    out.add(item(EditorMenuTexts.SELECT_ALL, "", app.area().document()::selectAll));
                    out.add(item(EditorMenuTexts.TIME_DATE, "F5", app::writeTime));
                    out.add(ContextMenu.Item.separator());
                    out.add(wrap(app, EditorMenuTexts.WORD_WRAP));
                    return out;
                }),
                menu(EditorMenuTexts.SEARCH, () -> List.of(
                        item(EditorMenuTexts.FIND, "Ctrl+F", () -> app.find().show(EditorFind.Mode.FIND)),
                        item(EditorMenuTexts.FIND_NEXT, "F3", () -> app.find().go(false)))),
                help(app));
    }

    /** Notepad from Frames XP to 10: Replace and Go To in Edit, a Format and a View. */
    static List<MenuStrip.Menu> later(final EditorApp app) {
        return List.of(menu(EditorMenuTexts.FILE, () -> notepadFile(app)),
                menu(EditorMenuTexts.EDIT, () -> {
                    final List<ContextMenu.Item> out = new ArrayList<>(edit(app));
                    out.addAll(finding(app));
                    out.add(ContextMenu.Item.separator());
                    out.add(item(EditorMenuTexts.SELECT_ALL, "Ctrl+A", app.area().document()::selectAll));
                    out.add(item(EditorMenuTexts.TIME_DATE, "F5", app::writeTime));
                    return out;
                }),
                menu(EditorMenuTexts.FORMAT, () -> List.of(wrap(app, EditorMenuTexts.WORD_WRAP), font(app))),
                menu(EditorMenuTexts.VIEW, () -> List.of(
                        marked(EditorMenuTexts.STATUS_BAR, app.statusBar(), app::turnStatusBar))),
                help(app));
    }

    /** Notepad of Frames 11 and 12, with its tabs. */
    static List<MenuStrip.Menu> tabbed(final EditorApp app) {
        return List.of(menu(EditorMenuTexts.FILE, () -> List.of(
                        item(EditorMenuTexts.NEW_TAB, "Ctrl+N", app.pages()::openNew),
                        item(EditorMenuTexts.NEW_WINDOW, "", app::newWindow),
                        item(EditorMenuTexts.OPEN, "Ctrl+O", app::open),
                        item(EditorMenuTexts.SAVE, "Ctrl+S", app::save),
                        item(EditorMenuTexts.SAVE_AS, "Ctrl+Shift+S", app::saveAs),
                        item(EditorMenuTexts.SAVE_ALL, "", app.pages()::saveAll), ContextMenu.Item.separator(),
                        item(EditorMenuTexts.PRINT, "Ctrl+P", app::print), ContextMenu.Item.separator(),
                        item(EditorMenuTexts.CLOSE, "Ctrl+W", () -> app.pages().close(app.pages().active())),
                        item(EditorMenuTexts.EXIT, "", app::quit))),
                menu(EditorMenuTexts.EDIT, () -> {
                    final List<ContextMenu.Item> out = new ArrayList<>(edit(app));
                    out.addAll(finding(app));
                    out.add(ContextMenu.Item.separator());
                    out.add(item(EditorMenuTexts.SELECT_ALL, "Ctrl+A", app.area().document()::selectAll));
                    out.add(item(EditorMenuTexts.TIME_DATE, "F5", app::writeTime));
                    out.add(font(app));
                    return out;
                }),
                menu(EditorMenuTexts.VIEW, () -> sight(app)));
    }

    /** What the gear of Frames 11's Notepad holds, and its View. */
    static List<ContextMenu.Item> sight(final EditorApp app) {
        return List.of(ContextMenu.Item.submenu(PagePen.say(EditorMenuTexts.ZOOM), zoom(app)),
                marked(EditorMenuTexts.STATUS_BAR, app.statusBar(), app::turnStatusBar),
                wrap(app, EditorMenuTexts.WORD_WRAP));
    }

    /** What GNOME's editor keeps under its three lines. */
    static List<ContextMenu.Item> gnome(final EditorApp app) {
        final List<ContextMenu.Item> out = new ArrayList<>(List.of(
                item(EditorMenuTexts.NEW_WINDOW, "", app::newWindow), item(EditorMenuTexts.SAVE, "Ctrl+S", app::save),
                item(EditorMenuTexts.SAVE_AS, "Ctrl+Shift+S", app::saveAs),
                item(EditorMenuTexts.PRINT, "Ctrl+P", app::print), ContextMenu.Item.separator()));
        out.addAll(finding(app));
        out.add(ContextMenu.Item.separator());
        out.add(marked(EditorMenuTexts.LINE_NUMBERS, app.numbers(), app::turnNumbers));
        out.add(marked(EditorMenuTexts.HERE_LIT, app.hereLit(), app::turnHereLit));
        out.add(wrap(app, EditorMenuTexts.WORD_WRAP));
        out.add(ContextMenu.Item.submenu(PagePen.say(EditorMenuTexts.ZOOM), zoom(app)));
        out.add(item(EditorMenuTexts.STATISTICS, "", app::count));
        return out;
    }

    /** The files opened last, as GNOME's Open drops them, and the way to any other. */
    static List<ContextMenu.Item> recent(final EditorApp app) {
        final List<ContextMenu.Item> out = new ArrayList<>();
        final DesktopState desktop = DesktopScreen.current();
        if (desktop != null) {
            for (final String path : StartHabits.at(desktop.host()).recent()) {
                if (out.size() < EditorPages.MOST && EditorPages.reads(path)) {
                    out.add(new ContextMenu.Item(path.substring(Math.max(path.lastIndexOf('/'),
                            path.lastIndexOf('\\')) + 1), true, () -> app.openFile(path)));
                }
            }
        }
        if (out.isEmpty()) {
            out.add(new ContextMenu.Item(PagePen.say(EditorMenuTexts.NO_RECENT), false, () -> { }));
        }
        out.add(ContextMenu.Item.separator());
        out.add(item(EditorMenuTexts.BROWSE, "Ctrl+O", app::open));
        return out;
    }

    /** Kate's nine. */
    static List<MenuStrip.Menu> kate(final EditorApp app) {
        return List.of(menu(EditorMenuTexts.FILE, () -> file(app, EditorMenuTexts.QUIT)),
                menu(EditorMenuTexts.EDIT, () -> {
                    final List<ContextMenu.Item> out = new ArrayList<>(edit(app));
                    out.add(item(EditorMenuTexts.SELECT_ALL, "Ctrl+A", app.area().document()::selectAll));
                    out.add(ContextMenu.Item.separator());
                    out.addAll(finding(app));
                    return out;
                }),
                menu(EditorMenuTexts.SELECTION, () -> {
                    final boolean any = app.area().document().hasSelection();
                    return List.of(item(EditorMenuTexts.SELECT_ALL, "Ctrl+A", app.area().document()::selectAll),
                            able(EditorMenuTexts.DESELECT, any, app.area().document()::clearSelection),
                            ContextMenu.Item.separator(),
                            able(EditorMenuTexts.UPPER, any, () -> app.onLines(one -> one.toUpperCase(Locale.ROOT))),
                            able(EditorMenuTexts.LOWER, any, () -> app.onLines(one -> one.toLowerCase(Locale.ROOT))),
                            able(EditorMenuTexts.CAPITALIZE, any, () -> app.onLines(TextTools::capitalized)));
                }),
                menu(EditorMenuTexts.VIEW, () -> List.of(
                        marked(EditorMenuTexts.SIDE_PANEL, app.sidePanel(), app::turnSidePanel),
                        marked(EditorMenuTexts.SMALL_MAP, app.smallMap(), app::turnSmallMap),
                        marked(EditorMenuTexts.LINE_NUMBERS, app.numbers(), app::turnNumbers),
                        wrap(app, EditorMenuTexts.WORD_WRAP), ContextMenu.Item.separator(),
                        item(EditorMenuTexts.ZOOM_IN, "Ctrl++", () -> app.turnZoom(1)),
                        item(EditorMenuTexts.ZOOM_OUT, "Ctrl+-", () -> app.turnZoom(-1)),
                        item(EditorMenuTexts.ZOOM_RESET, "Ctrl+0", () -> app.turnZoom(0)))),
                menu(EditorMenuTexts.GO, () -> {
                    final int last = app.area().document().lineCount() - 1;
                    final int many = app.pages().all().size();
                    final int at = app.pages().active();
                    return List.of(item(EditorMenuTexts.GO_TO_LINE, "Ctrl+G",
                                    () -> app.find().show(EditorFind.Mode.LINE)),
                            item(EditorMenuTexts.BEGINNING, "", () -> app.goTo(0)),
                            item(EditorMenuTexts.END, "", () -> app.goTo(last)), ContextMenu.Item.separator(),
                            item(EditorMenuTexts.BOOKMARK, "Ctrl+B", app::bookmark), ContextMenu.Item.separator(),
                            able(EditorMenuTexts.PREVIOUS_DOCUMENT, many > 1,
                                    () -> app.pages().switchTo((at + many - 1) % many)),
                            able(EditorMenuTexts.NEXT_DOCUMENT, many > 1,
                                    () -> app.pages().switchTo((at + 1) % many)));
                }),
                menu(EditorMenuTexts.TOOLS, () -> tools(app)),
                menu(EditorMenuTexts.SESSIONS, () -> List.of(
                        item(EditorMenuTexts.NEW_SESSION, "", app.pages()::closeSaved),
                        item(EditorMenuTexts.SAVE_ALL, "", app.pages()::saveAll))),
                menu(EditorMenuTexts.SETTINGS, () -> List.of(
                        marked(EditorMenuTexts.TOOLBAR, app.toolbar(), app::turnToolbar),
                        marked(EditorMenuTexts.STATUS_BAR, app.statusBar(), app::turnStatusBar),
                        marked(EditorMenuTexts.HERE_LIT, app.hereLit(), app::turnHereLit))),
                help(app));
    }

    /** Xed's, and those of GNOME's editor while it had a bar of them. */
    static List<MenuStrip.Menu> xed(final EditorApp app) {
        return List.of(menu(EditorMenuTexts.FILE, () -> file(app, EditorMenuTexts.QUIT)),
                menu(EditorMenuTexts.EDIT, () -> {
                    final List<ContextMenu.Item> out = new ArrayList<>(edit(app));
                    out.add(item(EditorMenuTexts.SELECT_ALL, "Ctrl+A", app.area().document()::selectAll));
                    out.add(item(EditorMenuTexts.TIME_DATE, "F5", app::writeTime));
                    return out;
                }),
                menu(EditorMenuTexts.VIEW, () -> List.of(
                        marked(EditorMenuTexts.TOOLBAR, app.toolbar(), app::turnToolbar),
                        marked(EditorMenuTexts.STATUS_BAR, app.statusBar(), app::turnStatusBar),
                        marked(EditorMenuTexts.LINE_NUMBERS, app.numbers(), app::turnNumbers),
                        marked(EditorMenuTexts.HERE_LIT, app.hereLit(), app::turnHereLit),
                        wrap(app, EditorMenuTexts.WORD_WRAP),
                        ContextMenu.Item.submenu(PagePen.say(EditorMenuTexts.ZOOM), zoom(app)))),
                menu(EditorMenuTexts.SEARCH, () -> finding(app)),
                menu(EditorMenuTexts.TOOLS, () -> tools(app)),
                menu(EditorMenuTexts.DOCUMENTS, () -> documents(app)), help(app));
    }

    /** CDE's: Format fills paragraphs, Options has how one types and what is seen, and Help stands at the right. */
    static List<MenuStrip.Menu> cde(final EditorApp app) {
        return List.of(menu(EditorMenuTexts.FILE, () -> file(app, EditorMenuTexts.CLOSE)),
                menu(EditorMenuTexts.EDIT, () -> {
                    final boolean any = app.area().document().hasSelection();
                    return List.of(item(EditorMenuTexts.UNDO, "Ctrl+Z", app.area()::undo),
                            ContextMenu.Item.separator(), able(EditorMenuTexts.CUT, any, app.area()::cut),
                            able(EditorMenuTexts.COPY, any, app.area()::copy),
                            item(EditorMenuTexts.PASTE, "Ctrl+V", app.area()::paste),
                            able(EditorMenuTexts.CLEAR, any, app::delete), ContextMenu.Item.separator(),
                            item(EditorMenuTexts.SELECT_ALL, "Ctrl+A", app.area().document()::selectAll),
                            item(EditorMenuTexts.FIND_CHANGE, "Ctrl+F",
                                    () -> app.find().show(EditorFind.Mode.REPLACE)));
                }),
                menu(EditorMenuTexts.FORMAT, () -> List.of(
                        item(EditorMenuTexts.PARAGRAPH, "", () -> app.fillParagraphs(false)),
                        item(EditorMenuTexts.ALL, "", () -> app.fillParagraphs(true)))),
                menu(EditorMenuTexts.OPTIONS, () -> List.of(
                        marked(EditorMenuTexts.OVERSTRIKE, app.area().overstrike(),
                                () -> app.area().setOverstrike(!app.area().overstrike())),
                        wrap(app, EditorMenuTexts.WRAP_TO_FIT),
                        marked(EditorMenuTexts.STATUS_LINE, app.statusBar(), app::turnStatusBar), font(app))),
                help(app));
    }

    /** SimpleText's, at the top of the screen: the letters' face, their size and how they are drawn. */
    static List<MenuStrip.Menu> simpleText(final EditorApp app) {
        return List.of(menu(EditorMenuTexts.FILE, () -> notepadFile(app)),
                menu(EditorMenuTexts.EDIT, () -> {
                    final List<ContextMenu.Item> out = new ArrayList<>(edit(app));
                    out.add(item(EditorMenuTexts.SELECT_ALL, "Ctrl+A", app.area().document()::selectAll));
                    out.add(ContextMenu.Item.separator());
                    out.addAll(finding(app));
                    return out;
                }),
                menu(EditorMenuTexts.FONT, () -> faces(app, true)), menu(EditorMenuTexts.SIZE, () -> sizes(app)),
                menu(EditorMenuTexts.STYLE, () -> styles(app)),
                menu(EditorMenuTexts.SOUND, () -> List.of(
                        item(EditorMenuTexts.SPEAK_ALL, "", () -> app.speak(true)),
                        item(EditorMenuTexts.STOP_SPEAKING, "", () -> app.speak(false)))),
                help(app));
    }

    /** TextPad's: what is on its bar is not said again here. */
    static List<MenuStrip.Menu> textPad(final EditorApp app) {
        return List.of(menu(EditorMenuTexts.FILE, () -> List.of(
                        item(EditorMenuTexts.NEW, "Ctrl+N", app::newWindow),
                        item(EditorMenuTexts.OPEN, "Ctrl+O", app::open),
                        ContextMenu.Item.separator(), item(EditorMenuTexts.CLOSE, "Ctrl+W", app::quit),
                        item(EditorMenuTexts.SAVE, "Ctrl+S", app::save),
                        item(EditorMenuTexts.SAVE_AS, "Ctrl+Shift+S", app::saveAs), ContextMenu.Item.separator(),
                        item(EditorMenuTexts.PRINT, "Ctrl+P", app::print))),
                menu(EditorMenuTexts.EDIT, () -> {
                    final List<ContextMenu.Item> out = new ArrayList<>(edit(app));
                    out.add(item(EditorMenuTexts.SELECT_ALL, "Ctrl+A", app.area().document()::selectAll));
                    out.add(ContextMenu.Item.separator());
                    out.addAll(finding(app));
                    return out;
                }),
                menu(EditorMenuTexts.FORMAT, () -> styles(app)),
                menu(EditorMenuTexts.VIEW, () -> List.of(
                        marked(EditorMenuTexts.TOOLBAR, app.toolbar(), app::turnToolbar),
                        marked(EditorMenuTexts.RULER, app.ruler(), app::turnRuler),
                        ContextMenu.Item.submenu(PagePen.say(EditorMenuTexts.ZOOM), zoom(app)))),
                menu(EditorMenuTexts.WINDOW, () -> List.of(item(EditorMenuTexts.MINIMIZE, "", app::minimize),
                        item(EditorMenuTexts.FILL, "", app::fillDesktop))), help(app));
    }

    /** What the other button of the mouse drops on the page. */
    static List<ContextMenu.Item> onPage(final EditorApp app) {
        final List<ContextMenu.Item> out = new ArrayList<>(edit(app));
        out.add(item(EditorMenuTexts.SELECT_ALL, "Ctrl+A", app.area().document()::selectAll));
        return out;
    }

    /** The faces letters may have, that of the caret marked; for a page of plain text, of the whole of it. */
    static List<ContextMenu.Item> faces(final EditorApp app, final boolean classic) {
        final TextFace now = app.area().styleNow().face();
        final List<ContextMenu.Item> out = new ArrayList<>();
        for (final TextFace face : TextFace.values()) {
            out.add(ContextMenu.Item.ticked(classic ? face.classicName() : face.laterName(), "", face == now, true,
                    () -> app.style(one -> one.withFace(face))));
        }
        return out;
    }

    static List<ContextMenu.Item> sizes(final EditorApp app) {
        final int now = app.area().styleNow().size();
        return TextStyle.SIZES.stream().map(size -> ContextMenu.Item.ticked(
                PagePen.say(EditorMenuTexts.POINTS.with(size)), "", size == now, true,
                () -> app.style(one -> one.withSize(size)))).toList();
    }

    /** Bold and the rest, and the colours. */
    static List<ContextMenu.Item> styles(final EditorApp app) {
        final TextStyle now = app.area().styleNow();
        return List.of(marked(EditorMenuTexts.PLAIN_TEXT, now.equals(now.withoutMarks()),
                        () -> app.style(TextStyle::withoutMarks)),
                turned(app, EditorMenuTexts.BOLD, ChatFormatting.BOLD, "Ctrl+B", TextStyle::bold,
                        one -> one.withBold(!one.bold())),
                turned(app, EditorMenuTexts.ITALIC, ChatFormatting.ITALIC, "Ctrl+I", TextStyle::italic,
                        one -> one.withItalic(!one.italic())),
                turned(app, EditorMenuTexts.UNDERLINE, ChatFormatting.UNDERLINE, "Ctrl+U", TextStyle::underline,
                        one -> one.withUnderline(!one.underline())),
                turned(app, EditorMenuTexts.OUTLINE, null, "", TextStyle::outline,
                        one -> one.withOutline(!one.outline())),
                turned(app, EditorMenuTexts.SHADOW, null, "", TextStyle::shadow,
                        one -> one.withShadow(!one.shadow())),
                ContextMenu.Item.separator(),
                ContextMenu.Item.submenu(PagePen.say(EditorMenuTexts.COLOUR), colours(app)));
    }

    static List<ContextMenu.Item> colours(final EditorApp app) {
        final int now = app.area().styleNow().colour();
        final List<Integer> all = EditorFace.letterColours();
        final List<ContextMenu.Item> out = new ArrayList<>();
        for (int i = 0; i < COLOUR_NAMES.size(); i++) {
            final int colour = i == 0 ? TextStyle.INK : all.get(i - 1);
            out.add(marked(COLOUR_NAMES.get(i), colour == now, () -> app.style(one -> one.withColour(colour))));
        }
        return out;
    }

    // the pieces

    private static List<ContextMenu.Item> notepadFile(final EditorApp app) {
        final List<ContextMenu.Item> out = new ArrayList<>(List.of(
                item(EditorMenuTexts.NEW, "Ctrl+N", app.pages()::openNew),
                item(EditorMenuTexts.OPEN, "Ctrl+O", app::open), item(EditorMenuTexts.SAVE, "Ctrl+S", app::save),
                item(EditorMenuTexts.SAVE_AS, "", app::saveAs), ContextMenu.Item.separator(),
                item(EditorMenuTexts.PRINT, "Ctrl+P", app::print), ContextMenu.Item.separator()));
        // Pages left open by an editor that had several, which this one shows one at a time.
        if (app.pages().all().size() > 1) {
            out.addAll(documents(app));
            out.add(ContextMenu.Item.separator());
        }
        out.add(item(EditorMenuTexts.EXIT, "", app::quit));
        return out;
    }

    private static List<ContextMenu.Item> file(final EditorApp app, final TextKey last) {
        return List.of(item(EditorMenuTexts.NEW, "Ctrl+N", app.pages()::openNew),
                item(EditorMenuTexts.OPEN, "Ctrl+O", app::open), ContextMenu.Item.separator(),
                item(EditorMenuTexts.SAVE, "Ctrl+S", app::save),
                item(EditorMenuTexts.SAVE_AS, "Ctrl+Shift+S", app::saveAs),
                item(EditorMenuTexts.SAVE_ALL, "", app.pages()::saveAll), ContextMenu.Item.separator(),
                item(EditorMenuTexts.PRINT, "Ctrl+P", app::print), ContextMenu.Item.separator(),
                item(EditorMenuTexts.CLOSE_SAVED, "", app.pages()::closeSaved),
                item(last, "", app::quit));
    }

    private static List<ContextMenu.Item> edit(final EditorApp app) {
        final boolean any = app.area().document().hasSelection();
        return List.of(item(EditorMenuTexts.UNDO, "Ctrl+Z", app.area()::undo),
                item(EditorMenuTexts.REDO, "Ctrl+Y", app.area()::redo), ContextMenu.Item.separator(),
                able(EditorMenuTexts.CUT, any, app.area()::cut), able(EditorMenuTexts.COPY, any, app.area()::copy),
                item(EditorMenuTexts.PASTE, "Ctrl+V", app.area()::paste),
                able(EditorMenuTexts.DELETE, any, app::delete), ContextMenu.Item.separator());
    }

    private static List<ContextMenu.Item> finding(final EditorApp app) {
        return List.of(item(EditorMenuTexts.FIND, "Ctrl+F", () -> app.find().show(EditorFind.Mode.FIND)),
                item(EditorMenuTexts.FIND_NEXT, "F3", () -> app.find().go(false)),
                item(EditorMenuTexts.FIND_PREVIOUS, "Shift+F3", () -> app.find().go(true)),
                item(EditorMenuTexts.REPLACE, "Ctrl+H", () -> app.find().show(EditorFind.Mode.REPLACE)),
                item(EditorMenuTexts.GO_TO, "Ctrl+G", () -> app.find().show(EditorFind.Mode.LINE)));
    }

    private static List<ContextMenu.Item> tools(final EditorApp app) {
        return List.of(item(EditorMenuTexts.UPPER, "", () -> app.onLines(one -> one.toUpperCase(Locale.ROOT))),
                item(EditorMenuTexts.LOWER, "", () -> app.onLines(one -> one.toLowerCase(Locale.ROOT))),
                item(EditorMenuTexts.CAPITALIZE, "", () -> app.onLines(TextTools::capitalized)),
                ContextMenu.Item.separator(), item(EditorMenuTexts.JOIN, "", () -> app.onLines(TextTools::joined)),
                item(EditorMenuTexts.SORT, "", () -> app.onLines(TextTools::sorted)),
                item(EditorMenuTexts.TRIM, "", () -> app.onLines(TextTools::trimmed)), ContextMenu.Item.separator(),
                item(EditorMenuTexts.STATISTICS, "", app::count));
    }

    private static List<ContextMenu.Item> documents(final EditorApp app) {
        final List<EditorPages.Page> pages = app.pages().all();
        final List<ContextMenu.Item> out = new ArrayList<>();
        for (int i = 0; i < pages.size(); i++) {
            final int at = i;
            out.add(ContextMenu.Item.ticked(pages.get(i).name(), "", i == app.pages().active(), true,
                    () -> app.pages().switchTo(at)));
        }
        return out;
    }

    private static List<ContextMenu.Item> zoom(final EditorApp app) {
        return List.of(item(EditorMenuTexts.ZOOM_IN, "Ctrl++", () -> app.turnZoom(1)),
                item(EditorMenuTexts.ZOOM_OUT, "Ctrl+-", () -> app.turnZoom(-1)),
                item(EditorMenuTexts.ZOOM_RESET, "Ctrl+0", () -> app.turnZoom(0)));
    }

    /** The face and the size every letter of a page of plain text is shown in, which the file keeps nothing of. */
    private static ContextMenu.Item font(final EditorApp app) {
        final List<ContextMenu.Item> out = new ArrayList<>();
        for (final TextFace face : TextFace.values()) {
            out.add(ContextMenu.Item.ticked(face.laterName(), "", face == app.shownIn(), true,
                    () -> app.showIn(face)));
        }
        out.add(ContextMenu.Item.separator());
        for (final int percent : List.of(80, 100, 120, 150, 200)) {
            out.add(ContextMenu.Item.ticked(PagePen.say(EditorMenuTexts.PERCENT.with(percent)), "",
                    percent == app.zoom(), true, () -> app.zoomTo(percent)));
        }
        return ContextMenu.Item.submenu(PagePen.say(EditorMenuTexts.FONT_ITEM), out);
    }

    private static ContextMenu.Item wrap(final EditorApp app, final TextKey name) {
        return marked(name, app.area().wraps(), () -> app.area().setWraps(!app.area().wraps()));
    }

    private static MenuStrip.Menu help(final EditorApp app) {
        return menu(EditorMenuTexts.HELP, () -> List.of(
                item(EditorMenuTexts.HELP_TOPICS, "", () -> DesktopScreen.requestOpen("jsc:help_viewer")),
                ContextMenu.Item.separator(), new ContextMenu.Item(PagePen.say(EditorMenuTexts.ABOUT.with(
                        ActiveDesktop.windowName(EditorApp.PROGRAM))), true, app::about)));
    }

    /** One of the styles, its name written in {@code as}, as the menu of styles has always shown them. */
    private static ContextMenu.Item turned(final EditorApp app, final TextKey name, @Nullable final ChatFormatting as,
                                           final String keys, final Predicate<TextStyle> on,
                                           final UnaryOperator<TextStyle> change) {
        return ContextMenu.Item.ticked((as == null ? "" : as) + PagePen.say(name), keys,
                on.test(app.area().styleNow()), true, () -> app.style(change));
    }

    private static MenuStrip.Menu menu(final TextKey title, final Supplier<List<ContextMenu.Item>> items) {
        return new MenuStrip.Menu(title, items);
    }

    private static ContextMenu.Item item(final TextKey name, final String keys, final Runnable does) {
        return new ContextMenu.Item(PagePen.say(name), keys, true, does, List.of());
    }

    private static ContextMenu.Item able(final TextKey name, final boolean can, final Runnable does) {
        return new ContextMenu.Item(PagePen.say(name), can, does);
    }

    private static ContextMenu.Item marked(final TextKey name, final boolean on, final Runnable does) {
        return ContextMenu.Item.ticked(PagePen.say(name), "", on, true, does);
    }
}
