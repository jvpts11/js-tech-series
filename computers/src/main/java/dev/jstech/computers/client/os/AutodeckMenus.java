/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.gui.viewport.Orbit3D;
import dev.jstech.core.text.TextKey;
import java.util.List;

/**
 * The menus of 2002's AutodeckCAD (computers/docs/design/programs.md): everything its toolbars, its panels and its
 * command line do, by name.
 */
final class AutodeckMenus {

    private final AutodeckApp app;
    private final AutodeckSession session;

    private AutodeckMenus(final AutodeckApp app) {
        this.app = app;
        this.session = app.session();
    }

    /** The menus of {@code app}. */
    static ProgramMenus of(final AutodeckApp app) {
        final AutodeckMenus lines = new AutodeckMenus(app);
        return new ProgramMenus(app, "autodeck").file(AutodeckTexts.MENU_FILE, lines::file)
                .add(AutodeckTexts.MENU_EDIT, lines::edit).add(AutodeckTexts.MENU_VIEW, lines::view)
                .add(AutodeckTexts.MENU_DRAW, lines::draw).add(AutodeckTexts.MENU_MODIFY, lines::modify)
                .add(AutodeckTexts.MENU_PROJECT, lines::project).help(AutodeckTexts.MENU_HELP);
    }

    private List<ContextMenu.Item> file() {
        return List.of(item(AutodeckTexts.OPEN, this.app::chooseOpen), item(AutodeckTexts.SAVE, this.app::save),
                item(AutodeckTexts.EXPORT, this.app::openExport));
    }

    private List<ContextMenu.Item> edit() {
        return List.of(typed(AutodeckTexts.UNDO, "UNDO"), ContextMenu.Item.separator(),
                typed(AutodeckTexts.COPY, "COPY"), typed(AutodeckTexts.ERASE, "ERASE PICKED"));
    }

    private List<ContextMenu.Item> view() {
        return List.of(item(AutodeckTexts.FIT, () -> this.app.view().fit()),
                look(AutodeckTexts.TOP, Orbit3D.Preset.TOP), look(AutodeckTexts.FRONT, Orbit3D.Preset.FRONT),
                look(AutodeckTexts.ISOMETRIC, Orbit3D.Preset.ISOMETRIC), ContextMenu.Item.separator(),
                item(AutodeckTexts.STRAIGHT_ON, this.app::toggleOrtho),
                item(AutodeckTexts.HIDE_ABOVE, () -> this.session.hideAbove(!this.session.drawing().hideAbove())),
                item(AutodeckTexts.GHOST_BELOW,
                        () -> this.session.ghostBelow(!this.session.drawing().ghostBelow())));
    }

    private List<ContextMenu.Item> draw() {
        return List.of(tool(AutodeckTexts.BLOCK, AutodeckSession.Tool.BLOCK),
                tool(AutodeckTexts.FILL, AutodeckSession.Tool.FILL),
                tool(AutodeckTexts.WALL, AutodeckSession.Tool.WALL));
    }

    private List<ContextMenu.Item> modify() {
        return List.of(typed(AutodeckTexts.MOVE, "MOVE"), typed(AutodeckTexts.COPY, "COPY"),
                typed(AutodeckTexts.MIRROR, "MIRROR X"), typed(AutodeckTexts.ROTATE, "ROTATE 90"),
                typed(AutodeckTexts.ERASE, "ERASE PICKED"));
    }

    private List<ContextMenu.Item> project() {
        return List.of(item(AutodeckTexts.SEND, this.app::openSend),
                item(AutodeckTexts.REQUEST, this.session::requestShort));
    }

    /* A line that does what a command typed at the command line does, asking there for what it needs. */
    private ContextMenu.Item typed(final TextKey words, final String command) {
        return item(words, () -> this.session.typed(command));
    }

    private ContextMenu.Item tool(final TextKey words, final AutodeckSession.Tool tool) {
        return ProgramMenus.item(words, this.session.tool() != tool, () -> this.session.tool(tool));
    }

    private ContextMenu.Item look(final TextKey words, final Orbit3D.Preset from) {
        return item(words, () -> this.app.view().camera().preset(from));
    }

    private static ContextMenu.Item item(final TextKey words, final Runnable action) {
        return ProgramMenus.item(words, true, action);
    }
}
