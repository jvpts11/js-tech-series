/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.clienttest.core;

import dev.jstech.core.client.gui.component.Button;
import dev.jstech.core.client.gui.component.Panel;
import dev.jstech.core.client.gui.component.Popup;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.tests.clienttest.ClientTest;
import dev.jstech.tests.clienttest.ClientTestContext;
import org.lwjgl.glfw.GLFW;

/**
 * The keyboard in a box with a field to fill: the field has it as the box opens, so what is typed goes into it with
 * no click first; Enter does what the box's one highlighted button does; and a button that opens a field in its own
 * panel leaves the keyboard where it put it.
 */
public final class DialogKeyboardClientTests {

    private static final int WIDTH = 200;
    private static final int HEIGHT = 100;
    private static final int MOST = 16;

    private DialogKeyboardClientTests() {
    }

    @ClientTest(timeoutTicks = 200)
    public static void popup_opensWithItsFieldTypedIntoAndEnterPressesItsButton(final ClientTestContext ctx) {
        ctx.then(0, () -> {
            final int[] pressed = new int[1];
            final Popup popup = new Popup("Name it", WIDTH, HEIGHT);
            final TextField field = popup.add(new TextField(MOST));
            popup.add(new Button("OK", () -> pressed[0]++).setPrimary(true));
            popup.add(new Button("Cancel", popup::close));
            popup.open();
            popup.placeIn(0, 0, WIDTH * 2, HEIGHT * 2);
            ctx.assertTrue(popup.focusedChild() == field, "the box opens with the keyboard in its field");
            popup.charTyped('a');
            popup.charTyped('b');
            ctx.assertEquals("ab", field.edit(), "what is typed as it opens goes into the field");
            popup.keyPressed(GLFW.GLFW_KEY_ENTER, 0, 0);
            ctx.assertEquals("ab", field.value(), "Enter keeps what was typed");
            ctx.assertTrue(pressed[0] == 1, "and presses the box's highlighted button once; pressed " + pressed[0]);
            ctx.assertTrue(popup.focusedChild() == field, "a box left up keeps the keyboard in its field");
            popup.charTyped('c');
            ctx.assertEquals("abc", field.edit(), "so what was turned down is typed on from there");
        });
    }

    @ClientTest(timeoutTicks = 200)
    public static void popup_closedByItsButtonTakesNothingMore(final ClientTestContext ctx) {
        ctx.then(0, () -> {
            final Popup popup = new Popup("Name it", WIDTH, HEIGHT);
            popup.add(new TextField(MOST));
            popup.add(new Button("OK", popup::close).setPrimary(true));
            popup.open();
            popup.placeIn(0, 0, WIDTH * 2, HEIGHT * 2);
            popup.keyPressed(GLFW.GLFW_KEY_ENTER, 0, 0);
            ctx.assertTrue(!popup.isOpen() && popup.focusedChild() == null,
                    "Enter closed the box by its button, and no part of it keeps the keyboard");
        });
    }

    @ClientTest(timeoutTicks = 200)
    public static void popup_leavesEnterToAFieldThatStartsSomethingItself(final ClientTestContext ctx) {
        ctx.then(0, () -> {
            final int[] pressed = new int[1];
            final int[] entered = new int[1];
            final Popup popup = new Popup("Name it", WIDTH, HEIGHT);
            popup.add(new TextField(MOST).setOnEnter(typed -> entered[0]++));
            popup.add(new Button("OK", () -> pressed[0]++).setPrimary(true));
            popup.open();
            popup.placeIn(0, 0, WIDTH * 2, HEIGHT * 2);
            popup.keyPressed(GLFW.GLFW_KEY_ENTER, 0, 0);
            ctx.assertTrue(entered[0] == 1 && pressed[0] == 0, "the field's own Enter is what happens, and once: "
                    + entered[0] + " and the button " + pressed[0]);
        });
    }

    @ClientTest(timeoutTicks = 200)
    public static void panel_keepsTheKeyboardWhereAButtonPutIt(final ClientTestContext ctx) {
        ctx.then(0, () -> {
            final Panel panel = new Panel();
            panel.setBounds(0, 0, WIDTH, HEIGHT);
            final TextField field = panel.add(new TextField(MOST));
            field.setBounds(10, 40, 100, 12);
            final Button opens = panel.add(new Button("Add...", () -> panel.focus(field)));
            opens.setBounds(10, 10, 60, 12);
            final Button other = panel.add(new Button("Other", () -> {
            }));
            other.setBounds(80, 10, 60, 12);
            panel.mouseClicked(20, 15, 0);
            ctx.assertTrue(panel.focusedChild() == field, "the field a button opened has the keyboard after it");
            panel.charTyped('x');
            ctx.assertEquals("x", field.edit(), "and takes what is typed next");
            panel.mouseClicked(90, 15, 0);
            ctx.assertTrue(panel.focusedChild() == null, "a button that hands it to nothing takes it away");
        });
    }
}
