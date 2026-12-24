/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.sigma.LanguageLevel;
import dev.jstech.computers.sigma.SigmaSemantics;
import dev.jstech.computers.sigma.SourceFile;
import dev.jstech.computers.sigma.edit.SigmaCompletions;
import dev.jstech.computers.sigma.edit.CompletionContext;
import dev.jstech.computers.sigma.sem.BuiltIns;
import dev.jstech.computers.sigma.sem.SemanticModel;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.client.gui.logic.TextDocument;
import dev.jstech.computers.api.language.IProgrammingLanguage;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;

/**
 * The list an editor offers after a name and a dot, and what happens when one is taken.
 *
 * <p>Σ# is the language that can answer this: the checker knows every type it brings and every type
 * the program declares, with the members of each, and the variables it met on its way through the
 * bodies. A language a pack registers gets its source coloured and its complaints listed all the same,
 * and simply offers nothing here, which is honest about what the registry promises and what it does not.
 *
 * <p>The list itself is the toolkit's menu, so it looks like every other menu on the system and is
 * driven the same way: the arrows walk it, Enter or Tab takes what is on, Escape leaves.
 */
@PaletteHolder
public final class CodeCompletions {

    /** Wide enough for a whole signature, which is the point of showing one. */
    private static final int WIDTH = 168;
    private static final int ROW_H = 10;
    private static final int MAX_ITEMS = 8;
    /** The outline behind the cost strip under the completions list, {@code jsc:editor/completions}. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "editor/completions",
            new Colours(0xFF000000));

    private final ContextMenu menu = new ContextMenu(WIDTH, ROW_H);
    private final BuiltIns builtIns = new BuiltIns();
    /** Whether the strip under the list says what the call on it will cost the program. */
    private boolean showCosts;
    /** What each offered call is, kept beside the list so the strip can price the one being looked at. */
    private final List<SigmaCompletions.Item> offered = new ArrayList<>();
    /** The names on the list, in its order, for a test asking what an editor offered. */
    private final List<String> labels = new ArrayList<>();

    /** The names the list up offers, top to bottom; empty when no list is up. */
    public List<String> labels() {
        return this.menu.isOpen() ? List.copyOf(this.labels) : List.of();
    }

    /**
     * Says what each call costs, under the list.
     *
     * <p>Only one editor does this, and it is what that editor is for: a player deciding whether a line
     * belongs in something that runs every tick wants the price before they write it, not after the
     * program has eaten its budget.
     */
    public CodeCompletions withCosts(final boolean value) {
        this.showCosts = value;
        return this;
    }

    /** Whether a list is being offered. */
    public boolean isOpen() {
        return this.menu.isOpen();
    }

    /** Takes the list away. */
    public void close() {
        this.menu.close();
    }

    /**
     * Offers what could follow what the player has written, or nothing when that is not a question with
     * an answer. The list opens beside the caret and inside {@code bounds}, given as x, y, width, height.
     *
     * @param others the other sources of the program the file at {@code path} belongs to, as the editor
     *               sees them, so what they declare is offered like what the file itself declares
     */
    public void offer(final CodeArea area, final String path,
                      final List<IProgrammingLanguage.SourceText> others, final int[] bounds) {
        offer(area, path, others, bounds, 0);
    }

    /**
     * The same, for a file whose project holds it to {@code projectVersion} of its language, 0 for none: only what
     * that version has is offered, and never more than the machine's compiler knows.
     */
    public void offer(final CodeArea area, final String path, final List<IProgrammingLanguage.SourceText> others,
                      final int[] bounds, final int projectVersion) {
        close();
        final LanguageLevel level = LanguageLevel.ofSource(path);
        if (level == null) {
            return;
        }
        final int version = InstalledCompilers.held(level, projectVersion);
        final TextDocument doc = area.document();
        final CompletionContext.Where where =
                CompletionContext.at(doc.line(doc.cursorLine()), doc.cursorCol());
        final int[] caret = area.caretPixel();
        if (where == null || caret == null) {
            return;
        }
        // Read the same way for both languages, then cut down to what the one this file is written in has.
        final List<SigmaCompletions.Item> found =
                SigmaCompletions.within(level, version, find(path, doc, others, where));
        if (found.isEmpty()) {
            return;
        }
        final List<ContextMenu.Item> entries = new ArrayList<>(Math.min(found.size(), MAX_ITEMS));
        this.offered.clear();
        this.labels.clear();
        for (final SigmaCompletions.Item item : found.subList(0, Math.min(found.size(), MAX_ITEMS))) {
            entries.add(new ContextMenu.Item(GameText.resolve(item.shown()), true,
                    () -> take(doc, where, item.label())));
            this.offered.add(item);
            this.labels.add(item.label());
        }
        this.menu.open(entries, caret[0], caret[1] + CodeArea.lineHeight(),
                bounds[0], bounds[1], bounds[2], bounds[3]);
    }

    /**
     * What could be offered at {@code where}, read from the whole program around the file.
     *
     * <p>The file is checked as it stands, with the others beside it, the tolerant way: the line being
     * typed is broken by definition, and the answer still has to know what the types around it are and
     * which variables the caret can see. What is reached into is then read one name at a time from
     * that: a variable, a field of the type around the caret, {@code this}, or a type on its static side,
     * so {@code Network.} offers what the network can do and {@code counter.} what a counter can.
     */
    private List<SigmaCompletions.Item> find(final String path, final TextDocument doc,
                                              final List<IProgrammingLanguage.SourceText> others,
                                              final CompletionContext.Where where) {
        final List<SourceFile> sources = new ArrayList<>(others.size() + 1);
        sources.add(new SourceFile(path, doc.text()));
        for (final IProgrammingLanguage.SourceText other : others) {
            if (!other.name().equals(path)) {
                sources.add(new SourceFile(other.name(), other.text()));
            }
        }
        SemanticModel model = null;
        SigmaCompletions.Scope scope = SigmaCompletions.Scope.NONE;
        try {
            final SigmaSemantics.Result result = SigmaSemantics.checkTolerant(sources);
            model = result.model();
            scope = SigmaCompletions.scopeAt(model, result.unit(path), sources.getFirst(), doc.cursorLine() + 1);
        } catch (final RuntimeException e) {
            /*
             * A half-written file can put the checker somewhere it was never meant to be. The list then
             * knows only the language's types, which is what it knew before; a popup taking the screen
             * down with it would be the worse outcome by far.
             */
            JsComputers.LOGGER.debug("Completions could not read {}", path, e);
        }
        if (where.onUsing()) {
            return SigmaCompletions.namespaces(this.builtIns, model, where.receiver(), where.prefix());
        }
        if (!where.intoMember()) {
            return SigmaCompletions.names(this.builtIns, model, scope, where.prefix());
        }
        final SigmaCompletions.Target target =
                SigmaCompletions.resolve(this.builtIns, model, scope, where.chain());
        return target == null ? List.of() : SigmaCompletions.members(target, where.prefix());
    }

    /** Puts the chosen name in, in place of however much of it had been typed. */
    private static void take(final TextDocument doc, final CompletionContext.Where where, final String label) {
        for (int i = 0; i < where.prefix().length(); i++) {
            doc.backspace();
        }
        for (int i = 0; i < label.length(); i++) {
            doc.insert(label.charAt(i));
        }
    }

    /** Draws the list, which belongs over everything else the editor drew. */
    public void render(final GuiGraphics g, final UiContext ctx) {
        this.menu.render(g, ctx);
        if (this.showCosts && this.menu.isOpen()) {
            drawCost(g, ctx);
        }
    }

    /**
     * The strip under the list: what the call the keyboard is on will cost the program.
     *
     * <p>Every call of the library and the machine is priced, the free ones too, because "free" is the
     * useful thing to know about the calls that are free on purpose.
     */
    private void drawCost(final GuiGraphics g, final UiContext ctx) {
        final int at = this.menu.selected();
        if (at < 0 || at >= this.offered.size()) {
            return;
        }
        final Text cost = SigmaCompletions.costOf(this.offered.get(at));
        if (cost == null) {
            return;
        }
        final String text = GameText.resolve(cost);
        final int y = this.menu.bottom();
        g.fill(this.menu.x() - 1, y, this.menu.right() + 1, y + ROW_H + 1, PALETTE.get().outline());
        g.fill(this.menu.x(), y, this.menu.right(), y + ROW_H, ctx.skin().fieldBg());
        Draw.text(g, ctx.font(), ctx.font().plainSubstrByWidth(text, this.menu.width() - 6),
                this.menu.x() + 3, y + 1, ctx.skin().dim());
    }

    /** Gives the keys to the list while it is up; false when it wants none of them. */
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        return this.menu.isOpen() && this.menu.keyPressed(key, scanCode, modifiers);
    }

    /** Gives a click to the list while it is up. */
    public boolean mouseClicked(final double mx, final double my, final int button) {
        return this.menu.isOpen() && this.menu.mouseClicked(mx, my, button);
    }

    /** The outline drawn behind the cost strip. */
    private record Colours(int outline) {
    }
}
