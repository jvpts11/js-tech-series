/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.hardware.MemorySize;
import dev.jstech.computers.operation.payload.desktop.SetupOfferPayload;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.ProgramKind;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.install.PartSetup;
import dev.jstech.computers.os.parts.ProgramPart;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.ProgressBar;
import dev.jstech.core.client.gui.component.ScrollGrips;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;

/**
 * The Installation Wizard Frames knew from XP on: a welcome with a banner at its side and what the program needs of the
 * machine, checked before anything is asked; the tree of features, each turned on or off by its icon, with what is lost
 * without it beside; the copy, feature by feature; and the last page. It wears whichever Frames it is on.
 */
@PaletteHolder
final class WizardSetupFace extends SetupFace {

    private int scroll;
    private final ProgressBar bar = new ProgressBar(() -> this.wizard().permille() / 10);

    private static final int W = 360;
    private static final int H = 236;
    private static final int HEAD_H = 32;
    private static final int FOOT_H = 31;
    private static final int BANNER_W = 113;
    private static final int BUTTON_W = 59;
    private static final int BUTTON_H = 15;
    private static final int ROW_H = 13;
    private static final int LIST_W = 187;
    private static final int STEP = 15;
    private static final int PITCH = 9;
    private static final float TITLE = 1.33F;
    private static final int MARK = 48;

    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "app/setup_wizard",
            new Colours(0xFFFFFFFF, 0xFF000000, 0xFF3A3A3A, 0xFF0A3C9C, 0xFF7AB4F4, 0x2FFFFFFF, 0x48FFFFFF, 0xFFD8E8FC,
                    0xFF2FA62F, 0xFFD02A10, 0xFFFFFFFF, 0xFFACA899, 0xFF7F9DB9, 0xFFB0B0B0, 0xFFD8D8D8, 0xFF505050,
                    0xFF316AC5, 0xFFFFFFFF, 0xFF0046D5, 0xFFD0D0BF));

    WizardSetupFace(final SetupWizard wizard, final IWindow window) {
        super(wizard, window);
    }

    @Override
    int width() {
        return W;
    }

    @Override
    int height() {
        return H;
    }

    @Override
    void scrolled(final int rows) {
        this.scroll = Math.max(0, this.scroll + rows);
    }

    @Override
    void draw(final GuiGraphics g, final int x, final int y, final int w, final int h) {
        final Colours c = PALETTE.get();
        switch (this.wizard().page()) {
            case WELCOME -> this.drawWelcome(g, x, y, w, h, c);
            case PARTS -> this.drawParts(g, x, y, w, h, c);
            case COPYING -> this.drawCopying(g, x, y, w, h, c);
            default -> this.drawEnd(g, x, y, w, h, c);
        }
    }

    private void drawWelcome(final GuiGraphics g, final int x, final int y, final int w, final int h,
                             final Colours c) {
        g.fill(x, y, x + w, y + h - FOOT_H, c.paper());
        this.drawBanner(g, x, y, BANNER_W, h - FOOT_H, c);
        final SetupOfferPayload offer = this.wizard().offer();
        final boolean refused = !offer.refusal().isEmpty();
        final int tx = x + BANNER_W + 13;
        final int room = x + w - 10 - tx;
        int ry = this.title(g, GameText.resolve(SetupWizardTexts.WIZARD_WELCOME.with(offer.name())), tx, y + 12, room, c);
        ry = this.paragraph(g, GameText.resolve((refused ? SetupWizardTexts.WIZARD_CANNOT : offer.installed()
                ? SetupWizardTexts.WIZARD_CHANGES : SetupWizardTexts.WIZARD_INSTALLS).with(offer.name())), tx, ry + 6,
                room, c.ink(), PITCH) + 6;
        for (final SetupOfferPayload.Check check : offer.checks()) {
            g.fill(tx, ry, tx + 9, ry + 9, check.ok() ? c.yes() : c.no());
            if (check.ok()) {
                tick(g, tx + 2, ry + 2, c.markInk());
            } else {
                cross(g, tx + 2, ry + 2, c.markInk());
            }
            this.small(g, GameText.resolve(check.label()), tx + 14, ry + 1, c.ink());
            this.small(g, this.cut(GameText.resolve(check.value()), room - 62), tx + 62, ry + 1, c.lesser());
            ry += 13;
        }
        if (refused) {
            this.paragraph(g, GameText.resolve(offer.refusal()), tx, ry + 3, room, c.no(), PITCH);
        }
        this.small(g, this.words(refused ? SetupWizardTexts.CLICK_CANCEL : SetupWizardTexts.CLICK_NEXT), tx,
                y + h - FOOT_H - 13, c.ink());
        this.foot(g, x, y, w, h, c);
        this.step(g, x, y, w, h, 2, "back", SetupWizardTexts.BACK, false, false, () -> { });
        this.step(g, x, y, w, h, 1, "next", SetupWizardTexts.NEXT, !refused, true,
                () -> this.wizard().turnTo(SetupWizard.Page.PARTS));
        this.step(g, x, y, w, h, 0, "cancel", SetupTexts.CANCEL, true, false, () -> this.window().cancel());
    }

    private void drawParts(final GuiGraphics g, final int x, final int y, final int w, final int h, final Colours c) {
        final int ink = this.skin().text();
        this.head(g, x, y, w, this.words(SetupWizardTexts.CUSTOM_SETUP), this.words(SetupWizardTexts.SELECT_FEATURES),
                c);
        this.small(g, this.words(SetupWizardTexts.CLICK_AN_ICON), x + 11, y + 39, ink);
        final int top = y + 50;
        final int foot = y + h - 69;
        this.drawTree(g, x + 11, top, LIST_W, foot - top, c);
        this.drawAbout(g, x + 11 + LIST_W + 9, top, x + w - 11, foot, c);
        final int line = y + h - 61;
        this.small(g, this.words(SetupWizardTexts.INSTALL_TO), x + 11, line, ink);
        final int fx = x + 58;
        this.small(g, this.cut(this.wizard().folder() + "\\", x + w - 78 - fx), fx, line, ink);
        this.button(g, "browse", x + w - 70, line - 4, BUTTON_W, BUTTON_H, SetupWizardTexts.CHANGE,
                !this.wizard().offer().installed(), false, () -> this.window().browse());
        final long left = this.wizard().leftMb();
        this.small(g, GameText.resolve((left < 0 ? SetupWizardTexts.SPACE_SHORT : SetupWizardTexts.SPACE_LINE).with(
                MemorySize.ofMegabytes(this.wizard().addedMb()), MemorySize.ofMegabytes(Math.abs(left)))), x + 11,
                y + h - 45, left < 0 ? c.no() : ink);
        this.foot(g, x, y, w, h, c);
        this.step(g, x, y, w, h, 2, "back", SetupWizardTexts.BACK, true, false,
                () -> this.wizard().turnTo(SetupWizard.Page.WELCOME));
        this.step(g, x, y, w, h, 1, "next", SetupWizardTexts.NEXT, this.wizard().ready(), true,
                () -> this.wizard().begin());
        this.step(g, x, y, w, h, 0, "cancel", SetupTexts.CANCEL, true, false, () -> this.window().cancel());
    }

    /* The features as a tree, each with the icon that turns it on and off. */
    private void drawTree(final GuiGraphics g, final int x, final int y, final int w, final int h, final Colours c) {
        this.skin().field(g, x, y, w, h, false);
        final List<ProgramPart> parts = this.wizard().parts();
        final int rows = (h - 6) / ROW_H;
        this.scroll = Math.max(0, Math.min(this.scroll, parts.size() - rows));
        final boolean more = parts.size() > rows;
        final int right = x + w - (more ? 11 : 3);
        for (int i = 0; i < Math.min(rows, parts.size()); i++) {
            final ProgramPart part = parts.get(i + this.scroll);
            final int ry = y + 3 + i * ROW_H;
            final int px = x + 5 + (part.parent().isEmpty() ? 0 : STEP);
            if (parts.stream().anyMatch(each -> each.parent().equals(part.id()))) {
                Draw.outline(g, px, ry + 3, 7, 7, c.frame());
                g.fill(px + 2, ry + 6, px + 5, ry + 7, c.ink());
            } else {
                g.fill(px + 3, ry, px + 4, ry + 6, c.branch());
                g.fill(px + 3, ry + 6, px + 9, ry + 7, c.branch());
            }
            final int bx = px + 10;
            final boolean free = this.wizard().free(part);
            this.skin().button(g, this.font(), bx, ry + 1, 19, 11, "", free && this.over(bx, ry + 1, 19, 11), false,
                    false);
            if (this.wizard().has(part)) {
                g.fill(bx + 3, ry + 4, bx + 10, ry + 9, c.disk());
                Draw.outline(g, bx + 3, ry + 4, 7, 5, c.diskRim());
                g.fill(bx + 7, ry + 7, bx + 9, ry + 8, c.yes());
            } else {
                cross(g, bx + 4, ry + 4, c.no());
            }
            if (free) {
                g.fill(bx + 13, ry + 6, bx + 16, ry + 7, this.skin().text());
                g.fill(bx + 14, ry + 7, bx + 15, ry + 8, this.skin().text());
            }
            final String name = this.cut(this.words(part.name()), right - bx - 26);
            final boolean lit = part.equals(this.wizard().lit());
            if (lit) {
                g.fill(bx + 21, ry + 1, bx + 26 + this.smallW(name), ry + 12, c.picked());
            }
            this.small(g, name, bx + 23, ry + 3, lit ? c.pickedInk() : this.wizard().refusalOf(part).isEmpty()
                    ? this.skin().text() : this.skin().dim());
            this.hits().add("line:" + part.id(), bx + 20, ry, right - bx - 20, ROW_H, () -> this.wizard().light(part));
            this.hits().add("part:" + part.id(), bx, ry + 1, 19, 11, () -> this.wizard().toggle(part));
        }
        if (more) {
            final int bar = h - 2;
            final int thumb = Math.max(12, bar * rows / parts.size());
            final int at = (bar - thumb) * this.scroll / (parts.size() - rows);
            this.skin().button(g, this.font(), x + w - 10, y + 1 + at, 9, thumb, "", false, false, false);
            this.hits().add("bar:up", x + w - 10, y + 1, 9, at, () -> this.scrolled(-1));
            this.hits().add("bar:down", x + w - 10, y + 1 + at + thumb, 9, bar - at - thumb, () -> this.scrolled(1));
            ScrollGrips.upright(g, x + w - 10, y + 1, 9, bar, y + 1 + at, thumb, parts.size() - rows,
                    to -> this.scroll = to);
        }
    }

    private void drawAbout(final GuiGraphics g, final int x, final int y, final int right, final int foot,
                           final Colours c) {
        Draw.outline(g, x, y + 3, right - x, foot - y - 3, c.group());
        final String title = this.words(SetupWizardTexts.FEATURE_DESCRIPTION);
        g.fill(x + 5, y, x + 9 + this.smallW(title), y + 7, this.skin().windowBg());
        this.small(g, title, x + 7, y, c.groupInk());
        final ProgramPart lit = this.wizard().lit();
        if (lit == null) {
            return;
        }
        final StringBuilder said = new StringBuilder(this.words(lit.about()));
        final int kb = PartSetup.sizeKb(lit);
        if (kb > 0) {
            said.append("\n\n").append(GameText.resolve(SetupWizardTexts.FEATURE_NEEDS.with(
                    MemorySize.ofMegabytes(kb / 1_024.0))));
        }
        if (lit.required()) {
            said.append("\n\n").append(this.words(SetupWizardTexts.FEATURE_REQUIRED));
        } else if (!this.wizard().refusalOf(lit).isEmpty()) {
            said.append("\n\n").append(GameText.resolve(SetupWizardTexts.FEATURE_CANNOT.with(
                    this.wizard().refusalOf(lit))));
        }
        this.paragraph(g, said.toString(), x + 7, y + 12, right - x - 12, this.skin().text(), PITCH);
    }

    private void drawCopying(final GuiGraphics g, final int x, final int y, final int w, final int h,
                             final Colours c) {
        final String name = this.wizard().offer().name();
        final int ink = this.skin().text();
        this.head(g, x, y, w, GameText.resolve(SetupWizardTexts.INSTALLING.with(name)),
                this.words(SetupWizardTexts.BEING_INSTALLED), c);
        this.picture(g, ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "setup"), x + 15, y + 44, 24);
        final int tx = x + 46;
        this.small(g, GameText.resolve(SetupWizardTexts.PLEASE_WAIT.with(name)), tx, y + 47, ink);
        this.small(g, GameText.resolve(SetupWizardTexts.MAY_TAKE.with(CopyWords.seconds(this.wizard()))), tx, y + 56,
                ink);
        final List<ProgramPart> parts = this.wizard().copied();
        final int now = this.wizard().pace().part();
        final int shown = 5;
        final int from = Math.max(0, Math.min(now - 2, parts.size() - shown));
        for (int i = 0; i < Math.min(shown, parts.size()); i++) {
            final int at = from + i;
            final int ry = y + 77 + i * 12;
            if (at < now) {
                tick(g, tx + 3, ry + 1, c.yes());
            } else if (at == now) {
                for (int step = 0; step < 3; step++) {
                    g.fill(tx + 4 + step, ry + step, tx + 5 + step, ry + 5 - step, c.groupInk());
                }
            }
            this.small(g, this.words(parts.get(at).name()), tx + 14, ry, at <= now ? ink : this.skin().dim());
        }
        final int by = y + 145;
        this.small(g, this.words(SetupWizardTexts.STATUS), tx, by, ink);
        this.small(g, this.cut(CopyWords.now(this.wizard()), w - 116), tx + 31, by, ink);
        this.bar.setBounds(tx, by + 9, w - 46 - 25, 12);
        this.bar.render(g, new UiContext(this.skin(), this.font(), -1, -1, 0F));
        this.small(g, CopyWords.amount(this.wizard()), tx, by + 26, this.skin().dim());
        this.foot(g, x, y, w, h, c);
        this.step(g, x, y, w, h, 2, "back", SetupWizardTexts.BACK, false, false, () -> { });
        this.step(g, x, y, w, h, 1, "next", SetupWizardTexts.NEXT, false, false, () -> { });
        this.step(g, x, y, w, h, 0, "cancel", SetupTexts.CANCEL, true, true, () -> this.window().cancel());
    }

    private void drawEnd(final GuiGraphics g, final int x, final int y, final int w, final int h, final Colours c) {
        g.fill(x, y, x + w, y + h - FOOT_H, c.paper());
        this.drawBanner(g, x, y, BANNER_W, h - FOOT_H, c);
        final int tx = x + BANNER_W + 13;
        final int room = x + w - 10 - tx;
        final boolean done = this.wizard().page() == SetupWizard.Page.DONE;
        final int ry = this.title(g, done ? GameText.resolve(SetupWizardTexts.COMPLETED.with(
                this.wizard().offer().name())) : this.words(SetupWizardTexts.STOPPED), tx, y + 12, room, c);
        this.paragraph(g, CopyWords.end(this.wizard()), tx, ry + 6, room, c.ink(), PITCH);
        this.small(g, this.words(SetupWizardTexts.CLICK_FINISH), tx, y + h - FOOT_H - 13, c.ink());
        this.foot(g, x, y, w, h, c);
        this.step(g, x, y, w, h, 0, "finish", SetupWizardTexts.FINISH, true, true, () -> this.window().close());
    }

    /* The title of the first page and of the last, over as many lines as it takes; answers where it ends. */
    private int title(final GuiGraphics g, final String words, final int x, final int y, final int room,
                      final Colours c) {
        int ry = y;
        for (final FormattedText line : this.font().getSplitter().splitLines(words, (int) (room / TITLE),
                Style.EMPTY)) {
            Draw.textScaled(g, this.font(), line.getString().strip(), x, ry, c.ink(), TITLE);
            ry += 13;
        }
        return ry;
    }

    private void head(final GuiGraphics g, final int x, final int y, final int w, final String title,
                      final String words, final Colours c) {
        g.fill(x, y, x + w, y + HEAD_H, c.paper());
        Draw.text(g, this.font(), title, x + 11, y + 6, c.ink());
        Draw.text(g, this.font(), title, x + 12, y + 6, c.ink());
        this.small(g, words, x + 19, y + 18, c.ink());
        this.picture(g, ResourceLocation.parse(this.wizard().offer().programId()), x + w - 29, y + 4, 24);
        g.fill(x, y + HEAD_H, x + w, y + HEAD_H + 1, c.rule());
        g.fill(x, y + HEAD_H + 1, x + w, y + HEAD_H + 2, c.paper());
    }

    private void foot(final GuiGraphics g, final int x, final int y, final int w, final int h, final Colours c) {
        g.fill(x, y + h - FOOT_H, x + w, y + h - FOOT_H + 1, c.rule());
        g.fill(x, y + h - FOOT_H + 1, x + w, y + h - FOOT_H + 2, c.paper());
    }

    /* A button of the foot, counted from the right: Cancel, then Next, then Back beside it. */
    private void step(final GuiGraphics g, final int x, final int y, final int w, final int h, final int place,
                      final String id, final TextKey word, final boolean enabled, final boolean primary,
                      final Runnable run) {
        final int bx = x + w - 9 - BUTTON_W - (place == 0 ? 0 : place * (BUTTON_W + 1) + 7);
        this.button(g, id, bx, y + h - 23, BUTTON_W, BUTTON_H, word, enabled, primary, run);
    }

    private void drawBanner(final GuiGraphics g, final int x, final int y, final int w, final int h,
                            final Colours c) {
        g.fillGradient(x, y, x + w, y + h, c.bannerTop(), c.bannerFoot());
        for (int at = 13; at < h; at += 35) {
            g.fill(x, y + at, x + w, y + at + 1, c.bannerLine());
        }
        for (int at = 12; at < w; at += 17) {
            g.fill(x + at, y, x + at + 1, y + h, c.bannerLine());
        }
        final ResourceLocation id = ResourceLocation.parse(this.wizard().offer().programId());
        this.picture(g, id, x + (w - MARK) / 2, y + 28, MARK);
        final ProgramSpec spec = OsRegistry.getProgram(id);
        if (spec == null || spec.kind() != ProgramKind.NETWORK_ENGINE) {
            return;
        }
        // An engine's tables, standing on one another.
        for (int i = 0; i < 4; i++) {
            final int tw = 56 - i * 7;
            final int tx = x + (w - tw) / 2;
            final int ty = y + h - 19 - i * 15;
            g.fill(tx, ty, tx + tw, ty + 12, c.table());
            Draw.outline(g, tx, ty, tw, 12, c.tableRim());
            for (int column = 1; column < 4; column++) {
                g.fill(tx + tw * column / 4, ty, tx + tw * column / 4 + 1, ty + 12, c.tableRim());
            }
        }
    }

    private static void cross(final GuiGraphics g, final int x, final int y, final int colour) {
        for (int i = 0; i < 5; i++) {
            g.fill(x + i, y + i, x + i + 1, y + i + 1, colour);
            g.fill(x + 4 - i, y + i, x + 5 - i, y + i + 1, colour);
        }
    }

    /**
     * Its colours: the paper of its pages, the words and the lesser ones on it, the banner from top to foot, its lines,
     * the tables on it and their rims, what is there and what is not with the mark on both, the rule, a frame of the
     * tree and its branches, a feature's disk and its rim, the feature picked and its words, and the box beside the
     * tree, its title and its rim.
     */
    private record Colours(int paper, int ink, int lesser, int bannerTop, int bannerFoot, int bannerLine, int table,
                           int tableRim, int yes, int no, int markInk, int rule, int frame, int branch, int disk,
                           int diskRim, int picked, int pickedInk, int groupInk, int group) {
    }
}
