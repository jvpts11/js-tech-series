/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.gui.layout.CascadeLayout;
import dev.jstech.computers.program.Programs;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * Frames 95's Start menu: the grey raised panel with the edition's name up its side, and down it Programs, Documents,
 * Settings, Find, Help and Run over the rule above Shut Down. The first four open their folders beside it, each beside
 * the last, and Programs holds everything the computer can start in the folders a setup put it in.
 */
@PaletteHolder
final class ClassicStartMenu {

    private final DesktopState desktop;
    private final StartCascade cascade;
    /** The row whose folder stands open, or -1. */
    private int openedBy = -1;

    static final int BAND_W = 22;
    private static final int ROW_H = 19;
    private static final int PAD = 4;
    private static final int RULE_H = 6;
    private static final int LEAST_W = 120;
    private static final int ICON = 16;
    /* The places that lie on the desktop, and among the programs here: this menu has no column of its own for them. */
    private static final List<ResourceLocation> ELSEWHERE = List.of(Programs.SETTINGS, id("help_viewer"),
            id("printers"));

    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "launcher/frames_95",
            new Colours(0xFF000000, 0xFFFFFFFF, 0xFF808080, 0xFFFFFFFF, 0xFFFFFFFF, 0xFFC03030, 0xFFFFFFFF));

    ClassicStartMenu(final DesktopState desktop) {
        this.desktop = desktop;
        this.cascade = new StartCascade(desktop, new Look(desktop));
    }

    int width() {
        int longest = this.desktop.textFont().width(GameText.resolve(ClassicStartTexts.SHUT_DOWN));
        for (final Entry entry : this.entries()) {
            longest = Math.max(longest, this.desktop.textFont().width(entry.label()));
        }
        return Math.max(LEAST_W, BAND_W + 4 + ICON + 8 + longest + 18);
    }

    int height() {
        return (this.entries().size() + 1) * ROW_H + RULE_H + 2 * PAD;
    }

    /** Shuts whatever stands open beside the menu, as the menu opens and closes. */
    void reset() {
        this.cascade.close();
        this.openedBy = -1;
    }

    /** Whether Programs stands open beside the menu. */
    boolean programsOpen() {
        return this.cascade.isOpen() && this.openedBy == 0;
    }

    void render(final GuiGraphics g, final int tbY) {
        final Colours c = PALETTE.get();
        final DesktopTheme theme = this.desktop.themeColours();
        final int x = this.desktop.start().left();
        final int w = this.width();
        final int y = tbY - this.height();
        g.fill(x - 1, y - 1, x + w + 1, tbY + 1, c.border());
        g.fill(x, y, x + w, tbY, theme.menuBg());
        g.fill(x, y, x + w, y + 1, c.light());
        g.fill(x, y, x + 1, tbY, c.light());
        g.fill(x + 1, tbY - 1, x + w, tbY, c.shade());
        g.fill(x + w - 1, y + 1, x + w, tbY, c.shade());
        g.fill(x + 2, y + 2, x + 2 + BAND_W, tbY - 2, theme.titleActive());
        final PoseStack pose = g.pose();
        pose.pushPose();
        // The letters lie on their side in the middle of the band.
        pose.translate(x + 2 + (BAND_W - this.desktop.textFont().lineHeight) / 2, tbY - 7, 0);
        pose.mulPose(Axis.ZP.rotationDegrees(-90));
        Draw.text(g, this.desktop.textFont(), this.desktop.deskName(), 0, 0, c.bandInk());
        pose.popPose();
        final List<Entry> entries = this.entries();
        for (int i = 0; i < entries.size(); i++) {
            final Entry entry = entries.get(i);
            final int top = y + PAD + i * ROW_H;
            final boolean lit = this.lit(g, x, top, w) || this.cascade.isOpen() && this.openedBy == i;
            if (lit) {
                g.fill(x + BAND_W + 3, top, x + w - 2, top + ROW_H, theme.titleActive());
            }
            entry.icon().draw(g, x + BAND_W + 6, top + 1, ICON);
            Draw.text(g, this.desktop.textFont(), entry.label(), x + BAND_W + 28, top + 6,
                    lit ? c.litInk() : theme.menuText());
            if (entry.under() != null) {
                for (int j = 0; j < 4; j++) {
                    g.fill(x + w - 11 + j, top + 6 + j, x + w - 10 + j, top + 13 - j,
                            lit ? c.litInk() : theme.menuText());
                }
            }
        }
        final int rule = y + PAD + entries.size() * ROW_H + 2;
        g.fill(x + BAND_W + 4, rule, x + w - 4, rule + 1, c.shade());
        g.fill(x + BAND_W + 4, rule + 1, x + w - 4, rule + 2, c.light());
        final int shut = this.shutDownTop(tbY);
        final boolean lit = this.lit(g, x, shut, w);
        if (lit) {
            g.fill(x + BAND_W + 3, shut, x + w - 2, shut + ROW_H, theme.titleActive());
        }
        g.fill(x + BAND_W + 9, shut + 5, x + BAND_W + 19, shut + 15, c.powerMark());
        g.fill(x + BAND_W + 13, shut + 3, x + BAND_W + 15, shut + 9, c.powerStem());
        Draw.text(g, this.desktop.textFont(), GameText.resolve(ClassicStartTexts.SHUT_DOWN), x + BAND_W + 28,
                shut + 6, lit ? c.litInk() : theme.menuText());
        this.cascade.render(g);
    }

    boolean click(final int mx, final int my, final int tbY) {
        if (this.cascade.click(mx, my)) {
            return true;
        }
        final int x = this.desktop.start().left();
        final int y = tbY - this.height();
        if (mx < x || mx >= x + this.width() || my < y || my >= tbY) {
            return false;
        }
        if (my >= this.shutDownTop(tbY)) {
            this.desktop.start().close();
            this.desktop.power().open();
            return true;
        }
        final int row = (my - y - PAD) / ROW_H;
        final List<Entry> entries = this.entries();
        if (my < y + PAD || row >= entries.size()) {
            return true;
        }
        if (entries.get(row).under() == null) {
            entries.get(row).run().run();
            this.desktop.start().close();
        } else if (this.cascade.isOpen() && this.openedBy == row) {
            this.reset();
        } else {
            this.open(row, tbY);
        }
        return true;
    }

    /** The middle of the entry that starts {@code target}, with the folders on the way to it opened. */
    int[] reveal(final Launcher target, final int tbY) {
        final List<Entry> entries = this.entries();
        final int y = tbY - this.height();
        for (int i = 0; i < entries.size(); i++) {
            if (target.equals(entries.get(i).launcher())) {
                return new int[] {this.desktop.start().left() + this.width() / 2, y + PAD + i * ROW_H + ROW_H / 2};
            }
        }
        for (int i = 0; i < entries.size(); i++) {
            final List<StartNode> under = entries.get(i).under();
            if (under != null && under.stream().anyMatch(node -> node.holds(target))) {
                if (!this.cascade.isOpen() || this.openedBy != i) {
                    this.open(i, tbY);
                }
                final int[] at = this.cascade.reveal(target);
                if (at != null) {
                    return at;
                }
            }
        }
        return new int[] {this.desktop.start().left() + this.width() / 2, y + PAD + ROW_H / 2};
    }

    private void open(final int row, final int tbY) {
        this.openedBy = row;
        final int top = tbY - this.height() + PAD + row * ROW_H;
        this.cascade.open(this.entries().get(row).under(), (rules, rowW) -> CascadeLayout.beside(
                new CascadeLayout.Panel(this.desktop.start().left(), tbY - this.height(), this.width(), this.height(),
                        List.of()), rules, rowW, top, this.desktop.view().width(), tbY));
    }

    /* The entries over the rule, of those this computer has something for. */
    private List<Entry> entries() {
        final List<Entry> out = new ArrayList<>();
        final List<StartNode> programs = StartNode.programs(this.desktop, ELSEWHERE);
        out.add(new Entry(GameText.resolve(ClassicStartTexts.PROGRAMS), StartNode.file(this.desktop,
                FileIcons.Kind.PROGRAM), null, null, programs.isEmpty() ? List.of(StartNode.empty()) : programs));
        out.add(new Entry(GameText.resolve(ClassicStartTexts.DOCUMENTS),
                StartNode.file(this.desktop, FileIcons.Kind.FOLDER), null, null, StartNode.recent(this.desktop)));
        final List<StartNode> settings = new ArrayList<>();
        for (final ResourceLocation each : List.of(Programs.SETTINGS, id("printers"))) {
            final Launcher launcher = this.desktop.catalogue().byProgram(each);
            if (launcher != null) {
                settings.add(StartNode.of(this.desktop, launcher));
            }
        }
        if (!settings.isEmpty()) {
            out.add(new Entry(GameText.resolve(ClassicStartTexts.SETTINGS),
                    StartNode.program(this.desktop, Programs.SETTINGS), null, null, settings));
        }
        if (this.desktop.catalogue().byProgram(Programs.FILES) != null) {
            out.add(new Entry(GameText.resolve(ClassicStartTexts.FIND),
                    StartNode.program(this.desktop, id("storage_insights")), null, null,
                    List.of(StartNode.doing(GameText.resolve(ClassicStartTexts.FILES_OR_FOLDERS),
                            StartNode.program(this.desktop, Programs.FILES),
                            () -> this.desktop.opener().openSearch()))));
        }
        final Launcher help = this.desktop.catalogue().byProgram(id("help_viewer"));
        if (help != null) {
            out.add(new Entry(GameText.resolve(ClassicStartTexts.HELP),
                    StartNode.program(this.desktop, id("help_viewer")), help,
                    () -> this.desktop.start().choose(help), null));
        }
        out.add(new Entry(GameText.resolve(LunaStartTexts.RUN),
                StartNode.program(this.desktop, Programs.COMMAND_PROMPT), null,
                () -> this.desktop.opener().openOnce(RunDialogApp.KEY, RunDialogApp::new), null));
        return out;
    }

    private boolean lit(final GuiGraphics g, final int x, final int top, final int w) {
        return this.desktop.hoverIn(x + BAND_W + 3, top, w - BAND_W - 5, ROW_H);
    }

    private int shutDownTop(final int tbY) {
        return tbY - PAD - ROW_H;
    }

    private static ResourceLocation id(final String path) {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, path);
    }

    /**
     * A row of the menu.
     *
     * @param launcher the program it is, when it is one
     * @param run      what choosing it does, or null for one that opens a folder beside it
     * @param under    that folder, or null
     */
    private record Entry(String label, StartNode.IPicture icon, @Nullable Launcher launcher, @Nullable Runnable run,
                         @Nullable List<StartNode> under) {
    }

    /** The folders' panels, raised and grey as the menu is. */
    private record Look(DesktopState desktop) implements IStartCascadeLook {

        @Override
        public float scale() {
            return 1.0F;
        }

        @Override
        public void panel(final GuiGraphics g, final CascadeLayout.Panel panel) {
            final Colours c = PALETTE.get();
            final int right = panel.x() + panel.w();
            final int foot = panel.y() + panel.h();
            g.fill(panel.x() - 1, panel.y() - 1, right + 1, foot + 1, c.border());
            g.fill(panel.x(), panel.y(), right, foot, this.desktop.themeColours().menuBg());
            g.fill(panel.x(), panel.y(), right, panel.y() + 1, c.light());
            g.fill(panel.x(), panel.y(), panel.x() + 1, foot, c.light());
            g.fill(panel.x() + 1, foot - 1, right, foot, c.shade());
            g.fill(right - 1, panel.y() + 1, right, foot, c.shade());
        }

        @Override
        public void row(final GuiGraphics g, final int[] cell, final boolean lit, final boolean fresh) {
            // This edition marks nothing as new: that came with the next one.
            if (lit) {
                g.fill(cell[0] + 1, cell[1], cell[0] + cell[2] - 1, cell[1] + cell[3],
                        this.desktop.themeColours().titleActive());
            }
        }

        @Override
        public void rule(final GuiGraphics g, final int[] cell) {
            g.fill(cell[0] + 2, cell[1] + 1, cell[0] + cell[2] - 2, cell[1] + 2, PALETTE.get().shade());
            g.fill(cell[0] + 2, cell[1] + 2, cell[0] + cell[2] - 2, cell[1] + 3, PALETTE.get().light());
        }

        @Override
        public int ink(final boolean lit) {
            return lit ? PALETTE.get().litInk() : this.desktop.themeColours().menuText();
        }
    }

    /**
     * The colours the menu adds to its theme's: its border, its lit and shaded edges, the edition's name on the band,
     * the words of an entry under the cursor, and the power mark beside Shut Down with its stem.
     */
    private record Colours(int border, int light, int shade, int bandInk, int litInk, int powerMark, int powerStem) {
    }
}
