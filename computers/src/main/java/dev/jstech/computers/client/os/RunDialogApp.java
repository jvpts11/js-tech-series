/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.gui.layout.RunDialogLayout;
import dev.jstech.core.client.gui.component.Button;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Panel;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * The Frames' Run box: a name typed in it opens what it names. A program opens in its window by any name it has, a
 * file or a folder written from its drive's letter opens as a double click opens it, and any other line goes to the
 * Command Prompt, which knows the rest of the words and says so of one it does not.
 */
@TextHolder
final class RunDialogApp implements IDesktopApp {

    private final Panel root = new Panel();
    private final TextField name;
    private final Button ok;
    private final Button cancel;
    private OsSkin skin = OsSkin.fallback();
    private boolean focused;

    static final String KEY = "jsc:run";

    private static final int LONGEST = 200;
    private static final ResourceLocation ICON = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
            "command_prompt");
    private static final TextKey TITLE = TextKey.of("jsc.run_dialog.title", "Run");
    private static final TextKey WORDS = TextKey.of("jsc.run_dialog.words",
            "Type the name of a program, a folder or a file, and Frames will open it for you.");
    private static final TextKey OPEN = TextKey.of("jsc.run_dialog.open", "Open:");
    private static final TextKey OK = TextKey.of("jsc.run_dialog.ok", "OK");
    private static final TextKey CANCEL = TextKey.of("jsc.run_dialog.cancel", "Cancel");
    /* What was typed last, which the box opens with again, as the real one does. */
    private static String last = "";

    RunDialogApp() {
        this.name = this.root.add(new TextField(LONGEST).setOnEnter(typed -> run()));
        this.ok = this.root.add(new Button(GameText.resolve(OK), this::run).setPrimary(true));
        this.cancel = this.root.add(new Button(GameText.resolve(CANCEL), () -> ActiveDesktop.closeDialog(this)));
        this.name.set(last);
    }

    @Override
    public String title() {
        return GameText.resolve(TITLE);
    }

    @Override
    public ResourceLocation iconId() {
        return ICON;
    }

    @Override
    public int defaultWidth() {
        return DesktopWindow.windowWidthFor(RunDialogLayout.W);
    }

    @Override
    public int defaultHeight() {
        return DesktopWindow.windowHeightFor(RunDialogLayout.H);
    }

    @Override
    public int minWidth() {
        return defaultWidth();
    }

    @Override
    public int minHeight() {
        return defaultHeight();
    }

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
    }

    @Override
    public void shares(final SharedFields fields) {
        fields.panel("page", this.root);
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mouseX, final int mouseY, final float partialTick) {
        this.skin.panel(g, x, y, width, height);
        ProgramIcons.draw(g, x + RunDialogLayout.PAD, y + RunDialogLayout.PAD, RunDialogLayout.ICON,
                RunDialogLayout.ICON, ICON, "");
        final List<String> words = CutWords.lines(font, GameText.resolve(WORDS),
                width - RunDialogLayout.WORDS_X - RunDialogLayout.PAD);
        for (int i = 0; i < Math.min(words.size(), RunDialogLayout.WORDS_LINES); i++) {
            Draw.text(g, font, words.get(i), x + RunDialogLayout.WORDS_X,
                    y + RunDialogLayout.WORDS_Y + i * RunDialogLayout.WORDS_LINE, this.skin.text());
        }
        final String label = GameText.resolve(OPEN);
        Draw.text(g, font, label, x + RunDialogLayout.PAD, y + RunDialogLayout.FIELD_Y + 3, this.skin.text());
        final int fieldX = RunDialogLayout.fieldX(font.width(label));
        this.name.setBounds(x + fieldX, y + RunDialogLayout.FIELD_Y, width - fieldX - RunDialogLayout.PAD,
                RunDialogLayout.FIELD_H);
        final int buttonY = y + height - RunDialogLayout.BUTTON_H - RunDialogLayout.PAD;
        final int cancelX = x + width - RunDialogLayout.BUTTON_W - RunDialogLayout.PAD;
        this.cancel.setBounds(cancelX, buttonY, RunDialogLayout.BUTTON_W, RunDialogLayout.BUTTON_H);
        this.ok.setBounds(cancelX - RunDialogLayout.BUTTON_W - 4, buttonY, RunDialogLayout.BUTTON_W,
                RunDialogLayout.BUTTON_H);
        this.ok.setEnabled(!this.name.edit().isBlank());
        if (!this.focused) {
            // The box opens ready to be typed in, with what was run last picked out to be typed over.
            this.focused = true;
            this.root.focus(this.name);
            this.name.selectAll();
        }
        this.root.render(g, new UiContext(this.skin, font, mouseX, mouseY, partialTick));
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        this.root.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean charTyped(final char c) {
        return this.root.charTyped(c);
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        return this.root.keyPressed(key, scanCode, modifiers);
    }

    @Override
    public boolean takesTyping() {
        return IDesktopApp.typingIn(this.root);
    }

    private void run() {
        final String typed = this.name.edit().strip();
        if (typed.isEmpty()) {
            return;
        }
        last = typed;
        ActiveDesktop.closeDialog(this);
        if (!DesktopScreen.openNamed(typed).isEmpty()) {
            return;
        }
        final boolean path = typed.length() > 1 && typed.charAt(1) == ':' && Character.isLetter(typed.charAt(0));
        if (path) {
            // A name with an ending is a file's; one without is a folder's, as nearly every one here is.
            final int slash = Math.max(typed.lastIndexOf('\\'), typed.lastIndexOf('/'));
            DesktopRequests.open(new OpenRequest.Written(typed, typed.indexOf('.', slash + 1) < 0));
            return;
        }
        ActiveDesktop.requestTypeAtTerminal(List.of(typed));
    }
}
