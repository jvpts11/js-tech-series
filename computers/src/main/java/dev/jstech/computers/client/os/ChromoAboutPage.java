/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.client.ChromoMark;
import dev.jstech.computers.client.TextWall;
import dev.jstech.computers.gui.layout.ChromoAboutLayout;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.desktop.PowerwashPayload;
import dev.jstech.computers.os.WindowKeys;
import dev.jstech.computers.program.Programs;
import dev.jstech.core.client.gui.component.Button;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Panel;
import dev.jstech.core.client.gui.component.UiComponent;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * The About page of ChromoOS's Settings (computers/docs/design/operating-systems.md): the system and its version, that
 * Verified Boot watches over it, the way to its Linux development environment, and Powerwash, which asks in the
 * page itself before it takes everything of the owner's off the disk.
 *
 * <p>Its colours are {@code jsc:app/chromo_about}, and {@code jsc:app/chromo_about_dark} on dark windows.
 */
@PaletteHolder
@TextHolder
final class ChromoAboutPage {

    private final IHostAddress host;
    /* Has the window build the page again, as it does when the machine says something new. */
    private final Runnable rebuild;
    private boolean asking;
    private @Nullable Button reset;
    private @Nullable Button agree;

    /** The page's name in the window's list, which has less room than its heading. */
    static final TextKey NAV = TextKey.of("jsc.settings.chromo.nav", "About");

    private static final TextKey HEADING = TextKey.of("jsc.settings.chromo.heading", "About ChromoOS");
    private static final TextKey NAME = TextKey.of("jsc.settings.chromo.name", "Doodle ChromoOS");
    private static final TextKey VERSION = TextKey.of("jsc.settings.chromo.version", "Version %s, for this computer");
    private static final TextKey GOOD = TextKey.of("jsc.settings.chromo.good", "The system is as Doodle made it");
    private static final TextKey CHECKED = TextKey.of("jsc.settings.chromo.checked",
            "Verified Boot checked it at the last start.");
    private static final TextKey VERIFIED = TextKey.of("jsc.settings.chromo.verified", "Verified Boot");
    private static final TextKey VERIFIED_LINE = TextKey.of("jsc.settings.chromo.verified_line",
            "Puts a damaged system right at the next start.");
    private static final TextKey ON = TextKey.of("jsc.settings.chromo.on", "On");
    private static final TextKey LINUX = TextKey.of("jsc.settings.chromo.linux", "Linux development environment");
    private static final TextKey LINUX_LINE = TextKey.of("jsc.settings.chromo.linux_line",
            "A Terminal with apt, for programs from the Mirror.");
    private static final TextKey OPEN = TextKey.of("jsc.settings.chromo.open", "Open");
    private static final TextKey POWERWASH = TextKey.of("jsc.settings.chromo.powerwash", "Powerwash");
    private static final TextKey POWERWASH_LINE = TextKey.of("jsc.settings.chromo.powerwash_line",
            "Takes everything off and starts it as new.");
    private static final TextKey RESET = TextKey.of("jsc.settings.chromo.reset", "Reset");
    private static final TextKey ASK = TextKey.of("jsc.settings.chromo.ask", "Powerwash this computer?");
    private static final TextKey ASK_WORDS = TextKey.of("jsc.settings.chromo.ask_words", "Every file, program and"
            + " setting on its disk goes, and it starts over as new. The items stored on the disk stay.");
    private static final TextKey CANCEL = TextKey.of("jsc.settings.chromo.cancel", "Cancel");

    /* The version it says it is, the one of its house's browser in its year. */
    private static final String AT = "120.0";
    private static final float SMALL = TextWall.SCALE;
    private static final Palette<Colours> LIGHT = Palettes.declare(JsComputers.MODID, "app/chromo_about",
            new Colours(0xFFE6F4EA, 0xFF137333, 0xFF3C4043));
    private static final Palette<Colours> DARK = Palettes.declare(JsComputers.MODID, "app/chromo_about_dark",
            new Colours(0xFF12351F, 0xFF81C995, 0xFFDFE6F2));

    ChromoAboutPage(final IHostAddress host, final Runnable rebuild) {
        this.host = host;
        this.rebuild = rebuild;
    }

    /** Lets go of the question, as leaving the page does. */
    void leave() {
        this.asking = false;
    }

    /** Fills {@code page} with it, from {@code (x, y)} and {@code w} wide. */
    void build(final Panel page, final int x, final int y, final int w) {
        this.reset = null;
        this.agree = null;
        page.add(new Words(this.asking)).setBounds(x, y, w, ChromoAboutLayout.H);
        final int rows = y + ChromoAboutLayout.ROWS_Y;
        if (this.asking) {
            page.add(new Button(GameText.resolve(CANCEL), () -> this.ask(false)).setLabelScale(SMALL))
                    .setBounds(x, rows + ChromoAboutLayout.ANSWERS_Y, ChromoAboutLayout.ANSWER_W,
                            ChromoAboutLayout.BUTTON_H);
            this.agree = page.add(new Button(GameText.resolve(POWERWASH), this::powerwash).setLabelScale(SMALL)
                    .setPrimary(true));
            this.agree.setBounds(x + w - ChromoAboutLayout.ANSWER_W, rows + ChromoAboutLayout.ANSWERS_Y,
                    ChromoAboutLayout.ANSWER_W, ChromoAboutLayout.BUTTON_H);
            return;
        }
        final int bx = x + w - ChromoAboutLayout.BUTTON_W;
        page.add(new Button(GameText.resolve(OPEN),
                () -> ActiveDesktop.openOrFocus(WindowKeys.of(Programs.COMMAND_PROMPT))).setLabelScale(SMALL))
                .setBounds(bx, rows + ChromoAboutLayout.ROW_H + ChromoAboutLayout.WORDS_Y,
                        ChromoAboutLayout.BUTTON_W, ChromoAboutLayout.BUTTON_H);
        this.reset = page.add(new Button(GameText.resolve(RESET), () -> this.ask(true)).setLabelScale(SMALL));
        this.reset.setBounds(bx, rows + 2 * ChromoAboutLayout.ROW_H + ChromoAboutLayout.WORDS_Y,
                ChromoAboutLayout.BUTTON_W, ChromoAboutLayout.BUTTON_H);
    }

    // what the client tests click

    int[] resetCenter() {
        return this.reset == null ? new int[] {0, 0} : this.reset.center();
    }

    int[] agreeCenter() {
        return this.agree == null ? new int[] {0, 0} : this.agree.center();
    }

    private void ask(final boolean whether) {
        this.asking = whether;
        this.rebuild.run();
    }

    private void powerwash() {
        this.ask(false);
        PacketDistributor.sendToServer(new PowerwashPayload(this.host));
    }

    /** Everything of the page that is not a button. */
    private static final class Words extends UiComponent {

        private final boolean question;

        Words(final boolean question) {
            this.question = question;
        }

        @Override
        public void render(final GuiGraphics g, final UiContext ctx) {
            final Font font = ctx.font();
            final int text = ctx.skin().text();
            final int dim = ctx.skin().dim();
            final Colours c = ((text & 0xFF) > 0x80 ? DARK : LIGHT).get();
            Draw.text(g, font, font.plainSubstrByWidth(GameText.resolve(HEADING), this.width()), this.x(), this.y(),
                    text);
            ChromoMark.draw(g, this.x(), this.y() + ChromoAboutLayout.MARK_Y, ChromoMark.CELLS);
            final int nameX = this.x() + ChromoAboutLayout.NAME_X;
            final int nameW = this.width() - ChromoAboutLayout.NAME_X;
            Draw.text(g, font, font.plainSubstrByWidth(GameText.resolve(NAME), nameW), nameX,
                    this.y() + ChromoAboutLayout.MARK_Y, text);
            TextWall.draw(g, font, TextWall.clip(font, GameText.resolve(VERSION.with(AT)), nameW), nameX,
                    this.y() + ChromoAboutLayout.VERSION_Y, dim);
            final int cardY = this.y() + ChromoAboutLayout.CARD_Y;
            final int inside = this.x() + ChromoAboutLayout.CARD_PAD;
            final int room = this.width() - 2 * ChromoAboutLayout.CARD_PAD;
            g.fill(this.x(), cardY, this.right(), cardY + ChromoAboutLayout.CARD_H, c.card());
            TextWall.draw(g, font, TextWall.clip(font, GameText.resolve(GOOD), room), inside, cardY + 3, c.good());
            TextWall.paragraph(g, font, GameText.resolve(CHECKED), inside, cardY + ChromoAboutLayout.CARD_WORDS_Y,
                    room, c.words());
            if (this.question) {
                final int askY = this.y() + ChromoAboutLayout.ROWS_Y;
                Draw.text(g, font, font.plainSubstrByWidth(GameText.resolve(ASK), this.width()), this.x(), askY,
                        text);
                TextWall.paragraph(g, font, GameText.resolve(ASK_WORDS), this.x(),
                        askY + ChromoAboutLayout.ASK_WORDS_Y, this.width(), dim);
                return;
            }
            this.row(g, ctx, 0, VERIFIED, VERIFIED_LINE);
            this.row(g, ctx, 1, LINUX, LINUX_LINE);
            this.row(g, ctx, 2, POWERWASH, POWERWASH_LINE);
            // Verified Boot has no switch: it is always on, and the page only says so.
            TextWall.centered(g, font, GameText.resolve(ON), this.right() - ChromoAboutLayout.BUTTON_W / 2,
                    this.y() + ChromoAboutLayout.ROWS_Y + ChromoAboutLayout.WORDS_Y + 3, c.good());
        }

        private void row(final GuiGraphics g, final UiContext ctx, final int index, final TextKey name,
                         final TextKey line) {
            final int top = this.y() + ChromoAboutLayout.ROWS_Y + index * ChromoAboutLayout.ROW_H;
            TextWall.draw(g, ctx.font(), TextWall.clip(ctx.font(), GameText.resolve(name), this.width()), this.x(),
                    top, ctx.skin().text());
            TextWall.paragraph(g, ctx.font(), GameText.resolve(line), this.x(), top + ChromoAboutLayout.WORDS_Y,
                    this.width() - ChromoAboutLayout.BUTTON_W - 6, ctx.skin().dim());
        }
    }

    /** The card that says how the system is, what is written on it first, and its words. */
    private record Colours(int card, int good, int words) {
    }
}
