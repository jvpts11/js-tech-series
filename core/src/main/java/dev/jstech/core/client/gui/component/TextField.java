/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.gui.component;

import dev.jstech.core.client.gui.logic.TextEditState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * A single-line text field. It shows the committed value until it is clicked; then it shows what is being
 * typed with a caret, and the value is committed when the keyboard leaves it (a click elsewhere, Enter or
 * Tab), which is when {@link #setOnCommit the commit callback} fires; {@link #setOnEnter another} fires on Enter
 * alone. Escape drops the edits. While the field has the keyboard it takes every key, so nothing behind it reacts to
 * typing.
 */
public class TextField extends UiComponent {

    private final TextEditState state;
    private Supplier<String> placeholder = () -> "";
    private Supplier<String> suffix = () -> "";
    @Nullable
    private Consumer<String> onCommit;
    @Nullable
    private Consumer<String> onEnter;
    @Nullable
    private Runnable onEdit;
    @Nullable
    private Runnable onEscape;
    @Nullable
    private Runnable onBlur;
    private boolean revertOnEscape = true;
    private BooleanSupplier masked = () -> false;
    /* The room before the words, and how large they are written. */
    private int lead;
    private float scale = 1.0F;

    /* What a masked field shows for each character of its text. */
    private static final char MASK = '•';

    public TextField(final int maxLength) {
        state = new TextEditState(maxLength);
    }

    /** Adopts the server's value, unless the player is typing in the field right now. */
    public TextField sync(final String value) {
        if (!isFocused()) {
            state.sync(value);
        }
        return this;
    }

    /** Puts a value in the field whatever its state, as the start of an edit does. */
    public TextField set(final String value) {
        state.sync(value);
        return this;
    }

    /** The committed value. */
    public String value() {
        return state.value();
    }

    /** The text as it is being edited. */
    public String edit() {
        return state.edit();
    }

    public boolean dirty() {
        return state.dirty();
    }

    /** Text shown in the field while it is empty, with the keyboard in it or not. */
    public TextField setPlaceholder(final String value) {
        placeholder = () -> value;
        return this;
    }

    /**
     * Fires with the new value when the keyboard leaves the field and the text changed: a click elsewhere too, on any
     * button of the window, so what it does is keep the value. A text that starts something takes
     * {@link #setOnEnter} instead.
     */
    public TextField setOnCommit(final Consumer<String> action) {
        onCommit = action;
        return this;
    }

    /**
     * Fires with the text when Enter is pressed in the field, changed or not, and never because the keyboard went
     * elsewhere: for a text that starts something, a dialog's name or an address to connect to, which a click on
     * Cancel must not start.
     */
    @ApiStatus.Experimental
    public TextField setOnEnter(final Consumer<String> action) {
        onEnter = action;
        return this;
    }

    /* Whether Enter in the field starts something of the field's own, so a popup's default button is left alone. */
    boolean startsOnEnter() {
        return onEnter != null;
    }

    /** Fires on every keystroke, for a field that filters something as it is typed. */
    public TextField setOnEdit(final Runnable action) {
        onEdit = action;
        return this;
    }

    /** Whether Escape drops the edits before giving the keyboard up; a filter keeps them. */
    public TextField setRevertOnEscape(final boolean value) {
        revertOnEscape = value;
        return this;
    }

    /** Text shown after the caret that is not edited: the extension of a file being renamed. */
    public TextField setSuffix(final Supplier<String> value) {
        suffix = value;
        return this;
    }

    /** Fires when Escape is pressed in the field, before the keyboard leaves it. */
    public TextField setOnEscape(final Runnable action) {
        onEscape = action;
        return this;
    }

    /** Fires whenever the keyboard leaves the field, after any commit. */
    public TextField setOnBlur(final Runnable action) {
        onBlur = action;
        return this;
    }

    /**
     * Shows a dot for each character while {@code when} holds, as a password field does: the text is neither shown,
     * read aloud nor copied, and a Show box beside the field can lift the mask.
     */
    public TextField setMasked(final BooleanSupplier when) {
        masked = when;
        return this;
    }

    /**
     * Writes the words at {@code size} of the font's own, {@code before} further in than they begin: the room of a
     * picture that whoever has the field draws there, such as a lens.
     */
    @ApiStatus.Experimental
    public TextField setWords(final int before, final float size) {
        lead = before;
        scale = size;
        return this;
    }

    /** Whether a character may be typed; a file name refuses path separators. */
    protected boolean accepts(final char c) {
        return c >= 32 && c != 127;
    }

    @Override
    public boolean focusable() {
        return true;
    }

    @Override
    public boolean takesTyping() {
        return true;
    }

    @Override
    public Component narration() {
        final String hint = placeholder.get();
        return Narration.field(spoken() != null ? spoken() : hint.isEmpty() ? null : Component.literal(hint),
                Component.literal(shown(edit())));
    }

    @Override
    public void render(final GuiGraphics g, final UiContext ctx) {
        final boolean focused = isFocused();
        if (hovered(ctx)) {
            PointerShape.ask(PointerShape.TEXT);
        }
        // Recorded unfocused too, so the click that gives the field the keyboard can place the caret.
        this.font = ctx.font();
        if (!focused) {
            this.offset = 0;
        }
        ctx.skin().field(g, x(), y(), width(), height(), focused);
        if (this.scale == 1.0F) {
            words(g, ctx, x() + 3 + this.lead, y() + (height() - 7) / 2, width() - 6 - this.lead, focused);
            return;
        }
        g.pose().pushPose();
        g.pose().translate(x() + 3 + this.lead, y() + (height() - 7 * this.scale) / 2, 0.0F);
        g.pose().scale(this.scale, this.scale, 1.0F);
        words(g, ctx, 0, 0, (int) ((width() - 6 - this.lead) / this.scale), focused);
        g.pose().popPose();
    }

    /* The text from {@code left}, in {@code room} of it: what is typed with its caret, or what the field is for. */
    private void words(final GuiGraphics g, final UiContext ctx, final int left, final int textY, final int room,
                       final boolean focused) {
        final String shown = shown(focused ? state.edit() : state.value());
        final int ground = ctx.skin().fieldBg();
        if (focused) {
            /*
             * The caret has to stay in view: when the text is wider than the field, what is shown is
             * the stretch that ends at the caret, or the whole text when it fits.
             */
            final String tail = suffix.get();
            final int avail = room - 2 - ctx.font().width(tail);
            final int caret = state.caret();
            int offset = 0;
            while (offset < caret && ctx.font().width(shown.substring(offset, caret)) > avail) {
                offset++;
            }
            this.offset = offset;
            final String visible = Texts.clip(ctx.font(), shown.substring(offset), avail);
            if (state.hasSelection()) {
                // The selection sits under the text, over the stretch of it that is in view.
                final int from = Math.max(offset, state.selectionStart());
                final int to = Math.min(offset + visible.length(), state.selectionEnd());
                if (to > from) {
                    final int sx = left + ctx.font().width(shown.substring(offset, from));
                    final int ex = left + ctx.font().width(shown.substring(offset, to));
                    g.fill(sx, textY - 1, ex, textY + 8, ComponentPalette.get().selection());
                }
            }
            if (shown.isEmpty()) {
                /*
                 * What the field is for is still said until something is typed: a box opens with the keyboard already
                 * in its field, and nobody would read there what goes in it.
                 */
                Draw.text(g, ctx.font(), Texts.clip(ctx.font(), placeholder.get(), avail), left, textY,
                        ctx.skin().dim(), ground);
            } else {
                Draw.text(g, ctx.font(), visible, left, textY, ctx.skin().fieldText(), ground);
            }
            final int caretX = left + ctx.font().width(shown.substring(offset, caret));
            g.fill(caretX, textY - 1, caretX + 1, textY + 8, ctx.skin().fieldText());
            if (!tail.isEmpty()) {
                Draw.text(g, ctx.font(), tail, left + ctx.font().width(visible) + 1, textY, ctx.skin().dim(), ground);
            }
            return;
        }
        if (shown.isEmpty()) {
            Draw.text(g, ctx.font(), Texts.clip(ctx.font(), placeholder.get(), room), left, textY, ctx.skin().dim(),
                    ground);
        } else {
            Draw.text(g, ctx.font(), Texts.clip(ctx.font(), shown, room), left, textY, ctx.skin().fieldText(),
                    ground);
        }
    }

    /* The text as the field shows it: a dot for each character while it is masked, the same length as the text. */
    private String shown(final String text) {
        return masked.getAsBoolean() ? String.valueOf(MASK).repeat(text.length()) : text;
    }

    /** Puts the caret at {@code index}: before the extension of a file name, say. */
    public TextField setCaret(final int index) {
        state.setCaret(index);
        return this;
    }

    /** Where the caret is: how many characters of the edit sit before it. */
    public int caret() {
        return state.caret();
    }

    /** Selects the whole text, as an address bar does when it is clicked into: Ctrl+C then copies it whole. */
    public TextField selectAll() {
        state.selectAll();
        return this;
    }

    /**
     * Selects the first {@code length} characters, the caret after them: the name of a file without its extension, as
     * a save dialog has it, so what is typed next takes its place.
     */
    @ApiStatus.Experimental
    public TextField selectFirst(final int length) {
        state.setCaret(0);
        state.moveTo(length, true);
        return this;
    }

    /** The selected text, or empty when nothing is selected. */
    public String selectedText() {
        return state.selectedText();
    }

    /** The font the field was last drawn with, which is what a click is measured against. */
    @Nullable
    private Font font;
    /** How many characters had scrolled out of view on the left when the field was last drawn. */
    private int offset;

    /**
     * A click puts the caret where it landed, and with Shift held it selects up to there; a drag that
     * follows selects as it goes, the way any field on any desktop does.
     */
    @Override
    public boolean mouseClicked(final double mx, final double my, final int button) {
        if (button == 0 && this.font != null) {
            state.moveTo(indexAt(mx), Screen.hasShiftDown());
        }
        return true;
    }

    @Override
    public boolean mouseDragged(final double mx, final double my, final int button) {
        if (button == 0 && this.font != null && isFocused()) {
            state.moveTo(indexAt(mx), true);
        }
        return true;
    }

    /** The place in the edit a horizontal position on the field means: between the two nearest characters. */
    private int indexAt(final double mx) {
        final String shown = shown(state.edit());
        final int left = x() + 3 + this.lead;
        for (int i = this.offset; i < shown.length(); i++) {
            final int before = this.font.width(shown.substring(this.offset, i));
            final int after = this.font.width(shown.substring(this.offset, i + 1));
            if (mx < left + (before + after) / 2.0 * this.scale) {
                return i;
            }
        }
        return shown.length();
    }

    @Override
    public boolean charTyped(final char c) {
        if (!isFocused()) {
            return false;
        }
        if (accepts(c)) {
            state.type(c);
            edited();
        }
        return true;
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        if (!isFocused()) {
            return false;
        }
        final boolean shift = (modifiers & GLFW.GLFW_MOD_SHIFT) != 0;
        if ((modifiers & GLFW.GLFW_MOD_CONTROL) != 0) {
            /*
             * The clipboard keys every field on every desktop answers to. Copying and cutting take the
             * selection, or the whole text when nothing is selected, which is what a path in an
             * address bar or a name in a rename box is used for.
             */
            // A masked field keeps its text off the clipboard, as a password field does.
            final boolean copies = !masked.getAsBoolean();
            switch (key) {
                case GLFW.GLFW_KEY_C -> {
                    if (copies) {
                        Minecraft.getInstance().keyboardHandler.setClipboard(
                                state.hasSelection() ? state.selectedText() : state.edit());
                    }
                }
                case GLFW.GLFW_KEY_X -> {
                    if (!copies) {
                        return true;
                    }
                    Minecraft.getInstance().keyboardHandler.setClipboard(
                            state.hasSelection() ? state.selectedText() : state.edit());
                    if (!state.hasSelection()) {
                        // The whole text goes as an edit, which Enter or leaving the field then commits.
                        state.selectAll();
                    }
                    state.deleteSelection();
                    edited();
                }
                case GLFW.GLFW_KEY_V -> {
                    final String pasted = Minecraft.getInstance().keyboardHandler.getClipboard();
                    for (final char c : pasted.replace("\r", "").replace('\n', ' ').toCharArray()) {
                        if (accepts(c)) {
                            state.type(c);
                        }
                    }
                    edited();
                }
                case GLFW.GLFW_KEY_A -> state.selectAll();
                case GLFW.GLFW_KEY_LEFT -> state.wordLeft(shift);
                case GLFW.GLFW_KEY_RIGHT -> state.wordRight(shift);
                default -> { }
            }
            return true;
        }
        switch (key) {
            case GLFW.GLFW_KEY_BACKSPACE -> {
                state.backspace();
                edited();
            }
            case GLFW.GLFW_KEY_DELETE -> {
                state.delete();
                edited();
            }
            case GLFW.GLFW_KEY_LEFT -> state.left(shift);
            case GLFW.GLFW_KEY_RIGHT -> state.right(shift);
            case GLFW.GLFW_KEY_HOME -> state.home(shift);
            case GLFW.GLFW_KEY_END -> state.end(shift);
            case GLFW.GLFW_KEY_TAB -> blur();
            case GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER -> {
                blur();
                if (onEnter != null) {
                    onEnter.accept(state.value());
                }
            }
            case GLFW.GLFW_KEY_ESCAPE -> {
                if (revertOnEscape) {
                    state.revert();
                    edited();
                }
                if (onEscape != null) {
                    onEscape.run();
                }
                blur();
            }
            default -> {
                // A focused field eats every other key so nothing behind it reacts to typing.
            }
        }
        return true;
    }

    @Override
    protected void onBlur() {
        if (state.dirty()) {
            state.commit();
            if (onCommit != null) {
                onCommit.accept(state.value());
            }
        }
        if (onBlur != null) {
            onBlur.run();
        }
    }

    @Override
    @Nullable
    @ApiStatus.Experimental
    public String shownState() {
        // What is typed unseen is for nobody else to see either.
        return masked.getAsBoolean() ? null : state.edit();
    }

    @Override
    @ApiStatus.Experimental
    public void showState(final String told) {
        state.follow(told);
        edited();
    }

    private void edited() {
        if (onEdit != null) {
            onEdit.run();
        }
    }
}
