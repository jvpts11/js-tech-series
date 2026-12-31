/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.autodeck.AdkCommands;
import dev.jstech.computers.autodeck.AdkDrawing;
import dev.jstech.computers.autodeck.AdkTexts;
import dev.jstech.computers.autodeck.IAdkCommand;
import dev.jstech.computers.client.term.TermPainter;
import dev.jstech.computers.operation.payload.AutodeckReplyPayload;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.client.gui.viewport.Viewport3D;
import dev.jstech.core.gui.viewport.Orbit3D;
import dev.jstech.core.gui.viewport.ViewState;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.WeakHashMap;
import javax.annotation.Nullable;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.lwjgl.glfw.GLFW;

/**
 * AutodeckCAD on the Vintage's MC-DOS: the whole screen in the phosphor's green, the drawing in wireframe with its
 * hidden lines removed, the screen menu down the right, and the command line along the foot, where everything is
 * typed (FILL 4,5,4 4,5,8) as it was on a drafting program of the time. The arrows turn the view and Page Up and Page
 * Down bring it closer; a click on the screen menu runs its item. The drawing is the file the program was opened on.
 */
public final class AutodeckKeys implements TtyEditor.IKeys {

    private final StringBuilder input = new StringBuilder();
    private @Nullable AutodeckSession session;
    private @Nullable Viewport3D view;
    private int lit = 3;
    private int menuColumn = Integer.MAX_VALUE;
    private boolean warned;
    /* Whether the drawing is on its way to the disk and the machine has not said how it went. */
    private boolean writing;

    private static final Set<AutodeckKeys> OPEN = Collections.newSetFromMap(new WeakHashMap<>());
    /* How far one press of an arrow turns the view, in pixels of a drag, and how far a page brings it closer. */
    private static final double TURN = 30.0;
    private static final double PAGE_ZOOM = 1.0;
    private static final int MENU_CHARS = 13;
    private static final int COMMAND_LINES = 3;

    /** Hands an answer from the computer to the DOS screen that asked. */
    public static void accept(final AutodeckReplyPayload reply) {
        for (final AutodeckKeys keys : OPEN) {
            if (keys.session != null && keys.session.window() == reply.window()) {
                keys.session.accept(reply);
                return;
            }
        }
    }

    /** The drawing session of a DOS screen open now, for a look at what a command did; nothing when none is. */
    public static Optional<AutodeckSession> openSession() {
        for (final AutodeckKeys keys : OPEN) {
            if (keys.session != null) {
                return Optional.of(keys.session);
            }
        }
        return Optional.empty();
    }

    @Override
    public void opened(final TtyEditor editor, final boolean existed) {
        final AutodeckSession fresh = new AutodeckSession(editor.machine(), editor.name());
        this.session = fresh;
        this.view = new Viewport3D(fresh.scene(), Viewport3D.DRAFTING).look(AutodeckPalette.vintageLook())
                .showsHover(false);
        if (existed && !editor.text().isBlank() && fresh.open(editor.path(), editor.text())) {
            final Optional<ViewState> left = ViewState.read(fresh.drawing().view());
            left.ifPresent(state -> this.view.camera().restore(state.camera()));
        }
        AutodeckSession.inventoryBlocks().keySet().stream().findFirst().ifPresent(fresh::use);
        OPEN.add(this);
    }

    @Override
    public void closed(final TtyEditor editor) {
        OPEN.remove(this);
        if (this.view != null) {
            this.view.dispose();
        }
    }

    @Override
    public boolean paints(final TtyEditor editor, final GuiGraphics g, final Font font, final int x, final int y,
                          final int width, final int height) {
        final AutodeckSession now = this.session;
        final Viewport3D drawing = this.view;
        if (now == null || drawing == null) {
            return false;
        }
        hearRefusal(editor, now);
        final AutodeckPalette.Colours c = AutodeckPalette.VINTAGE.get();
        final int row = TermPainter.ROW;
        g.fill(x, y, x + width, y + height, c.window());
        final int menuW = MENU_CHARS * font.width("M") + 6;
        final int menuX = x + width - menuW;
        this.menuColumn = TermPainter.columnAt(menuX - x, 1.0f);
        final int footY = y + height - COMMAND_LINES * row - 2;
        // The status line along the top, the menu's rule down its left, the command lines' rule along the foot.
        final AdkDrawing adk = now.drawing();
        // The layer counted from one, as LAYER counts it, and how many stand above it that the view leaves out.
        final int above = adk.hideAbove() ? Math.max(0, adk.layers() - adk.layer() - 1) : 0;
        Draw.text(g, font, GameText.resolve(AutodeckTexts.DOS_STATUS.with(adk.layer() + 1))
                + (above > 0 ? GameText.resolve(AutodeckTexts.DOS_HIDDEN.with(above)) : ""), x + 4, y + 2, c.text());
        g.fill(x + 2, y + row + 1, menuX - 4, y + row + 2, c.edge());
        g.fill(menuX - 3, y + 2, menuX - 2, footY - 2, c.edge());
        g.fill(x + 2, footY - 2, x + width - 2, footY - 1, c.edge());
        drawing.layers(now.layers());
        now.scene();
        drawing.setBounds(x + 2, y + row + 3, menuX - x - 6, footY - y - row - 6);
        drawing.render(g, new UiContext(OsSkin.fallback(), font, -1, -1, 0.0F));
        final List<TextKey> menu = AutodeckTexts.DOS_MENU;
        for (int i = 0; i < menu.size(); i++) {
            final int my = y + 2 + rowOf(i) * row;
            if (i == this.lit) {
                g.fill(menuX, my - 1, x + width - 3, my + row - 1, c.accent());
            }
            Draw.text(g, font, GameText.resolve(menu.get(i)), menuX + 2, my, i == this.lit ? c.window() : c.text());
        }
        final List<String> said = now.said();
        final int from = Math.max(0, said.size() - (COMMAND_LINES - 1));
        int ly = footY;
        for (int i = from; i < said.size(); i++) {
            Draw.text(g, font, font.plainSubstrByWidth(said.get(i), width - 8), x + 4, ly, c.text());
            ly += row;
        }
        final String asking = now.asking();
        final String prompt = (asking.isEmpty() ? GameText.resolve(AdkTexts.COMMAND) : asking) + " " + this.input + "_";
        Draw.text(g, font, font.plainSubstrByWidth(prompt, width - 8), x + 4, y + height - row, c.text());
        return true;
    }

    @Override
    public String status(final TtyEditor editor) {
        return this.session == null ? "" : this.session.drawing().name();
    }

    @Override
    public boolean typed(final TtyEditor editor, final char c) {
        if (c >= ' ' && this.input.length() < AutodeckSession.SAID_LINES * 4) {
            this.input.append(c);
        }
        return true;
    }

    @Override
    public boolean key(final TtyEditor editor, final int key, final int modifiers) {
        final AutodeckSession now = this.session;
        final Viewport3D drawing = this.view;
        if (now == null || drawing == null) {
            return false;
        }
        switch (key) {
            case GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER -> {
                final String line = this.input.toString();
                this.input.setLength(0);
                this.submit(editor, line);
            }
            case GLFW.GLFW_KEY_BACKSPACE -> {
                if (!this.input.isEmpty()) {
                    this.input.setLength(this.input.length() - 1);
                }
            }
            case GLFW.GLFW_KEY_ESCAPE -> this.escape(editor, now);
            case GLFW.GLFW_KEY_LEFT -> drawing.camera().orbit(-TURN, 0);
            case GLFW.GLFW_KEY_RIGHT -> drawing.camera().orbit(TURN, 0);
            case GLFW.GLFW_KEY_UP -> drawing.camera().orbit(0, TURN);
            case GLFW.GLFW_KEY_DOWN -> drawing.camera().orbit(0, -TURN);
            case GLFW.GLFW_KEY_PAGE_UP -> drawing.camera().zoom(PAGE_ZOOM);
            case GLFW.GLFW_KEY_PAGE_DOWN -> drawing.camera().zoom(-PAGE_ZOOM);
            default -> {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean clicked(final TtyEditor editor, final int row, final int column) {
        final int item = itemAt(row);
        if (column >= this.menuColumn && item >= 0) {
            this.menu(editor, item);
        }
        return true;
    }

    /* The screen row a menu item stands on: SAVE: stands a row apart from the rest, as on the drafting programs. */
    private static int rowOf(final int item) {
        return item == AutodeckTexts.DOS_MENU.size() - 1 ? item + 1 : item;
    }

    /* The menu item on a screen row, or -1 for the blank row before SAVE: or a row past the menu. */
    private static int itemAt(final int row) {
        final int last = AutodeckTexts.DOS_MENU.size() - 1;
        if (row >= 0 && row < last) {
            return row;
        }
        return row == last + 1 ? last : -1;
    }

    /* A line entered at the command line. */
    private void submit(final TtyEditor editor, final String line) {
        final AutodeckSession now = this.session;
        final Viewport3D drawing = this.view;
        if (now == null || drawing == null) {
            return;
        }
        if (!now.asking().isEmpty()) {
            now.typed(line);
            return;
        }
        switch (AdkCommands.parse(line, now.drawing().layer())) {
            case IAdkCommand.Save s -> this.save(editor, s.name());
            case IAdkCommand.Fit f -> drawing.fit();
            case IAdkCommand.Project p -> this.project();
            default -> now.typed(line);
        }
    }

    /* The screen menu's item {@code row}, as a click on it runs it. */
    private void menu(final TtyEditor editor, final int row) {
        final AutodeckSession now = this.session;
        final Viewport3D drawing = this.view;
        if (now == null || drawing == null) {
            return;
        }
        this.lit = row;
        final AdkDrawing adk = now.drawing();
        switch (row) {
            case 2 -> {
                final List<String> blocks = List.copyOf(AutodeckSession.inventoryBlocks().keySet());
                if (!blocks.isEmpty()) {
                    final int at = blocks.indexOf(now.block());
                    now.use(blocks.get((at + 1) % blocks.size()));
                }
            }
            case 3, 11 -> now.typed("BOM");
            case 4 -> drawing.fit();
            case 5 -> now.typed("FILL");
            // Edit picks the blocks first, and moves them once some are.
            case 6 -> now.typed(now.picked().isEmpty() ? "SELECT" : "MOVE");
            case 7 -> {
                final int[] box = adk.bounds();
                now.say(AutodeckTexts.DOS_INQUIRY.with(adk.count(), box[3] - box[0] + 1, box[4] - box[1] + 1,
                        box[5] - box[2] + 1));
            }
            case 8 -> now.layer(adk.layer() + 1 >= AdkDrawing.SIDE ? 0 : adk.layer() + 1);
            case 9 -> this.project();
            case 10 -> now.ghostBelow(!adk.ghostBelow());
            case 12 -> drawing.camera().preset(Orbit3D.Preset.ISOMETRIC);
            case 13 -> now.typed("HELP");
            case 14 -> this.save(editor);
            default -> {
                // The title and its rule run nothing.
            }
        }
    }

    /* The drawing written into the file the program was opened on. */
    private void save(final TtyEditor editor) {
        this.save(editor, "");
    }

    /* Saves the drawing to its file, or, given a name, to one of that name, which it goes on to be. */
    private void save(final TtyEditor editor, final String name) {
        final AutodeckSession now = this.session;
        if (now == null || this.view == null) {
            return;
        }
        final int sent = now.revision();
        editor.document().setText(now.fileText(this.view.state().write()));
        // Only once the machine says the drawing is on the disk is there nothing to lose by leaving.
        this.writing = true;
        final Runnable written = () -> {
            this.writing = false;
            this.warned = false;
            now.saved(editor.path(), sent);
        };
        if (name.isEmpty()) {
            editor.save(null, written);
        } else {
            editor.saveAs(AutodeckApp.named(name), null, written);
        }
    }

    /*
     * Says on this screen's own command lines why the drawing was not written, too big for a file or refused by the
     * machine: the editor under it says so on a line this screen does not draw.
     */
    private void hearRefusal(final TtyEditor editor, final AutodeckSession now) {
        if (!this.writing || editor.message().equals(GameText.resolve(EditorTexts.SAVING))) {
            return;
        }
        this.writing = false;
        now.say(Text.literal(editor.message()));
    }

    /* The drawing sent to the first projector on the cable, layer by layer, only what is missing. */
    private void project() {
        final AutodeckSession now = this.session;
        if (now == null || this.view == null) {
            return;
        }
        final String left = this.view.state().write();
        now.askProjectors(asked -> {
            if (asked.projectors().isEmpty()) {
                asked.say(AdkTexts.NO_PROJECTOR.text());
                return;
            }
            asked.sendTo(asked.projectors().getFirst()[0], 0, false, true, true, left);
        });
    }

    /* Esc: a command waiting stops; else the program leaves, once warned when the drawing has changes. */
    private void escape(final TtyEditor editor, final AutodeckSession now) {
        if (!now.asking().isEmpty() || !this.input.isEmpty()) {
            this.input.setLength(0);
            now.cancel();
            return;
        }
        if (now.dirty() && !this.warned) {
            this.warned = true;
            now.say(AutodeckTexts.DOS_UNSAVED.text());
            return;
        }
        editor.quit();
    }
}
