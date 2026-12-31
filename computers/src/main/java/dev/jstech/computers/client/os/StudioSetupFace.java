/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.api.JsComputersApi;
import dev.jstech.computers.api.language.IProgrammingLanguage;
import dev.jstech.computers.hardware.MemorySize;
import dev.jstech.computers.os.install.PartSetup;
import dev.jstech.computers.os.install.SetupRunner;
import dev.jstech.computers.os.parts.ProgramPart;
import dev.jstech.computers.os.parts.ProgramParts;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * Virtual Studio's own installer on Frames 10 and later: a card for each kind of work, what they bring listed down the
 * side, the parts one by one, the languages the studio knows and the folder it goes in.
 */
@PaletteHolder
final class StudioSetupFace extends SetupFace {

    private int tab;

    private static final int W = 437;
    private static final int H = 297;
    /* What the window's bar takes of that height. */
    private static final int BAR = 20;
    private static final int TOP = 39;
    private static final int FOOT_H = 35;
    private static final int SIDE_W = 131;
    private static final int CARD_H = 51;
    private static final int GROUP_H = 67;
    private static final int PAD = 11;
    private static final int PITCH = 9;
    private static final List<TextKey> TABS = List.of(SetupWizardTexts.WORKLOADS, SetupWizardTexts.INDIVIDUAL_PARTS,
            SetupWizardTexts.LANGUAGES, SetupWizardTexts.LOCATION);
    private static final List<Group> GROUPS = List.of(
            new Group(SetupWizardTexts.GROUP_COMPUTERS, List.of(ProgramParts.SIGMA, ProgramParts.JOBS)),
            new Group(SetupWizardTexts.GROUP_WEB, List.of(ProgramParts.BLAZAR, ProgramParts.HTTP)),
            new Group(SetupWizardTexts.GROUP_PHONES, List.of(ProgramParts.PHONES, ProgramParts.GAMES)));
    private static final Map<String, String> ICONS = Map.of(ProgramParts.SIGMA, "sigma", ProgramParts.JOBS,
            "command_prompt", ProgramParts.BLAZAR, "mirror_server", ProgramParts.HTTP, "network", ProgramParts.PHONES,
            "messenger", ProgramParts.GAMES, "kubiki");

    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "app/setup_studio",
            new Colours(0xFFFFFFFF, 0xFFB9C3D2, 0xFF1A1A1A, 0xFF5A6270, 0xFF8A93A3, 0xFF6B3FA0, 0xFFC9B4E4, 0xFFE3E8F0,
                    0xFFF6F7FA, 0xFFD5DBE5, 0xFFFFFFFF, 0xFFC02A2A, 0xFF252526, 0xFF3F3F46, 0xFFF1F1F1, 0xFFB8B8C0,
                    0xFF2D2D30));

    StudioSetupFace(final SetupWizard wizard, final IWindow window) {
        super(wizard, window);
        // It has no welcome: it opens on what to put in.
        wizard.turnTo(SetupWizard.Page.PARTS);
    }

    /** One heading of the first page and the parts whose cards stand under it. */
    private record Group(TextKey title, List<String> parts) {
    }

    @Override
    int width() {
        return Math.min(W, this.window().room()[0] - DesktopWindow.windowWidthFor(0));
    }

    @Override
    int height() {
        return Math.min(H - BAR, this.window().room()[1] - DesktopWindow.windowHeightFor(0));
    }

    @Override
    String title() {
        return GameText.resolve(SetupWizardTexts.INSTALLING_STUDIO.with(this.wizard().offer().name()));
    }

    @Override
    void draw(final GuiGraphics g, final int x, final int contentY, final int w, final int contentH) {
        final Colours c = PALETTE.get().on(this.skin().isDark());
        g.fill(x, contentY, x + w, contentY + contentH, c.paper());
        // Its pages are measured from the top of the window's bar, which is the system's.
        final int y = contentY - BAR;
        final int h = contentH + BAR;
        final boolean choosing = this.wizard().page() == SetupWizard.Page.PARTS
                || this.wizard().page() == SetupWizard.Page.WELCOME;
        if (!choosing) {
            this.drawCopy(g, x, y, w, h, c);
            return;
        }
        this.drawTabs(g, x, y, w, c);
        final int side = x + w - SIDE_W;
        final int foot = y + h - FOOT_H;
        g.fill(side, y + TOP, x + w - 1, foot, c.side());
        g.fill(side, y + TOP, side + 1, foot, c.rule());
        switch (this.tab) {
            case 0 -> this.drawWorkloads(g, x, y, side, c);
            case 1 -> this.drawParts(g, x, y, side, foot, c);
            case 2 -> this.drawLanguages(g, x, y, side, foot, c);
            default -> this.drawLocation(g, x, y, side, c);
        }
        this.drawSide(g, side, y, x + w - 6, foot, c);
        this.drawFoot(g, x, foot, w, c);
    }

    private void drawTabs(final GuiGraphics g, final int x, final int y, final int w, final Colours c) {
        int tx = x + PAD;
        for (int i = 0; i < TABS.size(); i++) {
            final String name = this.words(TABS.get(i));
            final int tw = this.font().width(name);
            Draw.text(g, this.font(), name, tx, y + 27, i == this.tab ? c.ink() : c.dim());
            if (i == this.tab) {
                g.fill(tx, y + 37, tx + tw, y + 39, c.accent());
            }
            final int index = i;
            this.hits().add("tab:" + i, tx - 4, y + 23, tw + 8, 16, () -> this.tab = index);
            tx += tw + 17;
        }
        g.fill(x + 1, y + TOP - 1, x + w - 1, y + TOP, c.rule());
    }

    private void drawWorkloads(final GuiGraphics g, final int x, final int y, final int side, final Colours c) {
        final int cw = (side - x - 2 * PAD - 7) / 2;
        int gy = y + 45;
        for (final Group group : GROUPS) {
            Draw.text(g, this.font(), this.words(group.title()), x + PAD, gy, c.ink());
            for (int i = 0; i < group.parts().size(); i++) {
                final ProgramPart part = ProgramParts.part(this.wizard().offer().programId(), group.parts().get(i));
                if (part != null) {
                    this.drawCard(g, part, x + PAD + i * (cw + 7), gy + 10, cw, c);
                }
            }
            gy += GROUP_H;
        }
    }

    private void drawCard(final GuiGraphics g, final ProgramPart part, final int x, final int y, final int w,
                          final Colours c) {
        final boolean on = this.wizard().has(part);
        g.fill(x, y, x + w, y + CARD_H, c.paper());
        Draw.outline(g, x, y, w, CARD_H, on ? c.accent() : this.over(x, y, w, CARD_H) ? c.dim() : c.card());
        if (on) {
            Draw.outline(g, x + 1, y + 1, w - 2, CARD_H - 2, c.accentSoft());
        }
        ProgramIcons.draw(g, x + 7, y + 7, 16, 16, ResourceLocation.fromNamespaceAndPath(JsComputers.MODID,
                ICONS.get(part.id())), this.skin().iconSet());
        this.small(g, this.cut(this.words(part.name()), w - 46), x + 28, y + 7, c.ink());
        this.paragraph(g, this.words(part.about()), x + 28, y + 18, w - 34, c.dim(), 8);
        this.small(g, MemorySize.ofMegabytes(PartSetup.sizeKb(part) / 1_024.0), x + 28, y + 38, c.faint());
        this.box(g, x + w - 15, y + 6, on, c);
        this.hits().add("part:" + part.id(), x, y, w, CARD_H, () -> this.wizard().toggle(part));
    }

    /* Every part on a line of its own, the one it cannot go without among them. */
    private void drawParts(final GuiGraphics g, final int x, final int y, final int side, final int foot,
                           final Colours c) {
        int ry = y + 46;
        for (final ProgramPart part : this.wizard().parts()) {
            if (ry + 22 > foot) {
                return;
            }
            final boolean on = this.wizard().has(part);
            this.box(g, x + PAD, ry, on, c);
            this.small(g, this.words(part.name()), x + PAD + 14, ry + 1, this.wizard().free(part) ? c.ink() : c.dim());
            this.smallTo(g, MemorySize.ofMegabytes(PartSetup.sizeKb(part) / 1_024.0), side - PAD, ry + 1, c.faint());
            this.small(g, this.cut(this.words(part.about()), side - x - 2 * PAD - 14), x + PAD + 14, ry + 10, c.dim());
            this.hits().add("part:" + part.id(), x + PAD, ry - 2, side - x - 2 * PAD, 21,
                    () -> this.wizard().toggle(part));
            ry += 25;
        }
    }

    private void drawLanguages(final GuiGraphics g, final int x, final int y, final int side, final int foot,
                               final Colours c) {
        int ry = this.paragraph(g, this.words(SetupWizardTexts.EVERY_LANGUAGE), x + PAD, y + 46, side - x - 2 * PAD,
                c.ink(), PITCH) + 5;
        for (final IProgrammingLanguage language : JsComputersApi.languages().all()) {
            if (ry + 12 > foot) {
                return;
            }
            tick(g, x + PAD + 2, ry + 2, c.accent());
            this.small(g, language.displayName(), x + PAD + 14, ry + 1, c.ink());
            this.small(g, "*." + String.join(", *.", language.sourceExtensions()), x + PAD + 90, ry + 1, c.dim());
            ry += 13;
        }
    }

    private void drawLocation(final GuiGraphics g, final int x, final int y, final int side, final Colours c) {
        this.small(g, this.words(SetupWizardTexts.WHERE_IT_GOES), x + PAD, y + 47, c.ink());
        g.fill(x + PAD, y + 59, side - PAD - 66, y + 74, c.paper());
        Draw.outline(g, x + PAD, y + 59, side - x - 2 * PAD - 66, 15, c.card());
        this.small(g, this.cut(this.wizard().folder(), side - x - 2 * PAD - 76), x + PAD + 5, y + 64, c.ink());
        final boolean free = !this.wizard().offer().installed();
        this.flat(g, "browse", side - PAD - 60, y + 59, 60, 15, SetupWizardTexts.CHANGE, c.side(), c.card(),
                free ? c.ink() : c.faint(), free ? () -> this.window().browse() : () -> { });
        final long left = this.wizard().leftMb();
        this.small(g, GameText.resolve((left < 0 ? SetupWizardTexts.SPACE_SHORT : SetupWizardTexts.SPACE_LINE).with(
                MemorySize.ofMegabytes(this.wizard().addedMb()), MemorySize.ofMegabytes(Math.abs(left)))), x + PAD,
                y + 83, left < 0 ? c.no() : c.dim());
    }

    /* What the parts ticked bring, each with what is in it. */
    private void drawSide(final GuiGraphics g, final int x, final int y, final int right, final int foot,
                          final Colours c) {
        Draw.text(g, this.font(), this.words(SetupWizardTexts.WHAT_IT_INSTALLS), x + 9, y + 47, c.ink());
        final int last = foot - 27;
        int ry = y + 60;
        for (final ProgramPart part : this.wizard().parts()) {
            final List<TextKey> items = SetupWizardTexts.ITEMS.getOrDefault(part.id(), List.of());
            if (!this.wizard().has(part) || ry + PITCH > last) {
                continue;
            }
            this.small(g, this.cut(this.words(part.name()), right - x - 9), x + 9, ry, c.ink());
            ry += PITCH;
            for (final TextKey item : items) {
                if (ry + PITCH > last) {
                    break;
                }
                tick(g, x + 15, ry + 1, c.accent());
                this.small(g, this.cut(this.words(item), right - x - 24), x + 24, ry, c.dim());
                ry += PITCH - 1;
            }
            ry += 3;
        }
        this.paragraph(g, this.words(SetupWizardTexts.ADD_LATER), x + 9, foot - 26, right - x - 9, c.dim(), 8);
    }

    private void drawFoot(final GuiGraphics g, final int x, final int y, final int w, final Colours c) {
        g.fill(x + 1, y, x + w - 1, y + 1, c.rule());
        final boolean ready = this.wizard().ready();
        final String why = GameText.resolve(this.wizard().offer().refusal());
        this.small(g, this.cut(why.isEmpty() ? GameText.resolve(SetupWizardTexts.LOCATION_LINE.with(
                this.wizard().folder())) : why, w - 100), x + PAD, y + 9, why.isEmpty() ? c.dim() : c.no());
        final Text source = this.wizard().offer().source();
        this.small(g, this.cut(GameText.resolve(SetupWizardTexts.NEEDS_LINE.with(
                MemorySize.ofMegabytes(this.wizard().addedMb()), MemorySize.ofMegabytes(this.wizard().offer().freeMb()),
                CopyWords.seconds(this.wizard()), SetupRunner.isMirror(source) ? source
                        : SetupWizardTexts.THIS_MEDIUM.with(source))), w - 100), x + PAD, y + 20,
                this.wizard().leftMb() < 0 ? c.no() : c.dim());
        this.flat(g, "install", x + w - 75, y + 9, 64, 16, this.wizard().offer().installed() ? SetupWizardTexts.MODIFY
                : SetupWizardTexts.INSTALL, ready ? c.accent() : c.rule(), ready ? c.accent() : c.rule(),
                ready ? c.onAccent() : c.faint(), ready ? () -> this.wizard().begin() : () -> { });
    }

    /* The copy under way and what it ended on, over the whole window. */
    private void drawCopy(final GuiGraphics g, final int x, final int y, final int w, final int h, final Colours c) {
        final int cx = x + w / 2;
        this.picture(g, ResourceLocation.parse(this.wizard().offer().programId()), cx - 24, y + 58, 48);
        final SetupWizard.Page page = this.wizard().page();
        if (page == SetupWizard.Page.COPYING) {
            this.middle(g, CopyWords.now(this.wizard()), cx, y + 122, c.ink(), 1.0F);
            final int bw = 260;
            g.fill(cx - bw / 2, y + 140, cx + bw / 2, y + 144, c.rule());
            g.fill(cx - bw / 2, y + 140, cx - bw / 2 + bw * this.wizard().permille() / 1_000, y + 144, c.accent());
            this.middle(g, GameText.resolve(SetupWizardTexts.BAR_LINE.with(this.wizard().permille() / 10,
                    CopyWords.amount(this.wizard()))), cx, y + 152, c.dim(), SMALL);
            this.flat(g, "cancel", cx - 32, y + h - 50, 64, 16, SetupTexts.CANCEL, c.side(), c.card(), c.ink(),
                    () -> this.window().cancel());
            return;
        }
        final boolean done = page == SetupWizard.Page.DONE;
        this.middle(g, done ? GameText.resolve(SetupWizardTexts.COMPLETED.with(this.wizard().offer().name()))
                : this.words(SetupWizardTexts.STOPPED), cx, y + 118, c.ink(), 1.33F);
        this.paragraph(g, CopyWords.end(this.wizard()), cx - 130, y + 140, 260, c.dim(), PITCH);
        if (done) {
            this.flat(g, "launch", cx - 70, y + h - 50, 64, 16, SetupWizardTexts.LAUNCH, c.accent(), c.accent(),
                    c.onAccent(), () -> this.window().launch());
        }
        this.flat(g, "finish", done ? cx + 6 : cx - 32, y + h - 50, 64, 16, SetupTexts.CLOSE, c.side(), c.card(),
                c.ink(), () -> this.window().close());
    }

    private void box(final GuiGraphics g, final int x, final int y, final boolean on, final Colours c) {
        g.fill(x, y, x + 9, y + 9, on ? c.accent() : c.paper());
        Draw.outline(g, x, y, 9, 9, on ? c.accent() : c.faint());
        if (on) {
            tick(g, x + 2, y + 2, c.onAccent());
        }
    }

    private void flat(final GuiGraphics g, final String id, final int x, final int y, final int w, final int h,
                      final TextKey word, final int ground, final int rim, final int ink, final Runnable run) {
        g.fill(x, y, x + w, y + h, ground);
        Draw.outline(g, x, y, w, h, rim);
        final String said = StartCascade.cut(this.font(), this.words(word), w - 4, 1.0F);
        Draw.text(g, this.font(), said, x + (w - this.font().width(said)) / 2, y + (h - 7) / 2, ink);
        this.hits().add(id, x, y, w, h, run);
    }

    /**
     * Its colours: the paper and the rim of what stands on it, the words, the lesser ones and the least, the studio's
     * purple and its softer one, the rules, the side, a card's rim, the words on the purple, a refusal; then, in the
     * dark, the paper, the rim, the words, the lesser ones and the side.
     */
    private record Colours(int paper, int rim, int ink, int dim, int faint, int accent, int accentSoft, int rule,
                           int side, int card, int onAccent, int no, int paperDark, int rimDark, int inkDark,
                           int dimDark, int sideDark) {

        /** These, or the ones a dark desktop has in their place. */
        Colours on(final boolean dark) {
            return dark ? new Colours(this.paperDark, this.rimDark, this.inkDark, this.dimDark, this.dimDark,
                    this.accent, this.accent, this.rimDark, this.sideDark, this.rimDark, this.onAccent, this.no,
                    this.paperDark, this.rimDark, this.inkDark, this.dimDark, this.sideDark) : this;
        }
    }
}
