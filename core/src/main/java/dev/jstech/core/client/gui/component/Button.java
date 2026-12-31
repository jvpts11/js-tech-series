/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.gui.component;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.util.Optional;
import java.util.function.Supplier;

/**
 * A push button. It fires on the press, as every control of the desktops does, and stays drawn pressed until
 * the button is released so the press reads; a disabled button is drawn faded and takes nothing.
 */
public final class Button extends UiComponent {

    private Supplier<String> label;
    private Runnable onPress;
    private boolean primary;
    private boolean pressed;
    private float labelScale = 1f;
    /* Room kept clear at the right end, for a mark drawn there (a drop-down's caret); the label centres in the rest. */
    private int labelInsetRight;
    private boolean focusable;
    /* What draws the whole button in place of the skin, for one that looks like no other button; null for the skin. */
    private IFace face;

    private static final String CUT = "..";

    /**
     * Draws a button's whole face, its picture and its words, in place of the skin's, for a button that looks like no
     * other: a toolbar's flat one with a picture beside its name, say. The button still takes the clicks.
     */
    @FunctionalInterface
    public interface IFace {

        void draw(GuiGraphics g, UiContext ctx, int x, int y, int width, int height, boolean lit, boolean pressed,
                  boolean enabled);
    }

    public Button(final String label, final Runnable onPress) {
        this(() -> label, onPress);
    }

    public Button(final Supplier<String> label, final Runnable onPress) {
        this.label = label;
        this.onPress = onPress;
    }

    public Button setLabel(final String value) {
        label = () -> value;
        return this;
    }

    public Button setLabel(final Supplier<String> value) {
        label = value;
        return this;
    }

    public String label() {
        return label.get();
    }

    public Button setOnPress(final Runnable action) {
        onPress = action;
        return this;
    }

    /** Whether this is the default action of its panel, drawn as such. */
    public Button setPrimary(final boolean value) {
        primary = value;
        return this;
    }

    /* Whether it is the default action of its panel, which Enter in a popup presses. */
    boolean primary() {
        return primary;
    }

    /** Draws the label smaller than the font, for a dense row of buttons; {@code 1} is the font's own size. */
    public Button setLabelScale(final float scale) {
        labelScale = scale;
        return this;
    }

    /**
     * Keeps {@code pixels} at the button's right end clear of the label, for a mark drawn there, such as the caret of a
     * button that opens a list: the label centres in what is left, so the two never meet.
     */
    public Button setLabelInsetRight(final int pixels) {
        labelInsetRight = Math.max(0, pixels);
        return this;
    }

    /** Has {@code value} draw the button in place of the skin; null gives it back to the skin. */
    public Button setFace(final IFace value) {
        face = value;
        return this;
    }

    @Override
    public void render(final GuiGraphics g, final UiContext ctx) {
        final boolean lit = hovered(ctx) || isFocused();
        // A press that opens a dialog has its release go to the dialog, and never back here.
        pressed &= Minecraft.getInstance().mouseHandler.isLeftPressed();
        if (face != null) {
            face.draw(g, ctx, x(), y(), width(), height(), lit, pressed, enabled());
            return;
        }
        // A label longer than the face ends in "..", never running over the buttons beside it.
        final String text = fitted(ctx, label.get());
        if (labelScale == 1f && labelInsetRight == 0) {
            ctx.skin().button(g, ctx.font(), x(), y(), width(), height(), text, lit, pressed, primary, enabled());
        } else {
            // The skin draws the face; the label is centred on what the inset leaves of it, by hand.
            ctx.skin().button(g, ctx.font(), x(), y(), width(), height(), "", lit, pressed, primary, enabled());
            final int tw = Math.round(ctx.skin().textWidth(ctx.font(), text) * labelScale);
            final int th = Math.round(7 * labelScale);
            ctx.skin().drawText(g, ctx.font(), text, x() + (width() - labelInsetRight - tw) / 2,
                    y() + (height() - th) / 2 + (pressed ? 1 : 0),
                    enabled() ? ctx.skin().buttonText(primary) : ctx.skin().dim(), labelScale);
        }
    }

    @Override
    public boolean mouseClicked(final double mx, final double my, final int button) {
        if (button != 0) {
            return false;
        }
        pressed = true;
        onPress.run();
        return true;
    }

    @Override
    public boolean mouseReleased(final double mx, final double my, final int button) {
        pressed = false;
        return true;
    }

    /** Whether the keyboard reaches the button, which Enter or Space then press; off unless asked for. */
    public Button setFocusable(final boolean value) {
        focusable = value;
        return this;
    }

    @Override
    public boolean focusable() {
        return focusable;
    }

    /** Presses the button, as a click or a key does, when it can be pressed. */
    public void press() {
        if (enabled() && visible()) {
            onPress.run();
        }
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER || key == GLFW.GLFW_KEY_SPACE) {
            press();
            return true;
        }
        return false;
    }

    @Override
    public Component narration() {
        return Narration.button(spoken() != null ? spoken() : Component.literal(label.get()));
    }

    @Override
    public Optional<Component> pressLabel() {
        return Optional.of(spoken() != null ? spoken() : Component.literal(label.get()));
    }

    @Override
    public Component narrationUsage() {
        return Narration.PRESS;
    }

    /*
     * As much of {@code text} as the face holds at the label's scale, ending in ".." when it was cut: only a label
     * wider than the whole face, which would run over the buttons beside it, is cut; one that fills it edge to edge
     * stays whole.
     */
    private String fitted(final UiContext ctx, final String text) {
        final int room = Math.round((width() - labelInsetRight) / labelScale);
        if (ctx.skin().textWidth(ctx.font(), text) <= room) {
            return text;
        }
        String out = text;
        while (!out.isEmpty() && ctx.skin().textWidth(ctx.font(), out + CUT) > room) {
            out = out.substring(0, out.length() - 1);
        }
        return out.stripTrailing() + CUT;
    }
}
