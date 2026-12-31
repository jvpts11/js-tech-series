/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.autodeck.AdkDrawing;
import dev.jstech.computers.autodeck.AdkFile;
import dev.jstech.computers.operation.payload.paradox.ParadoxBuildPayload;
import dev.jstech.computers.operation.payload.paradox.ParadoxBuildPayload.Need;
import dev.jstech.computers.operation.payload.paradox.ParadoxMissingPayload;
import dev.jstech.computers.operation.payload.paradox.ParadoxMissingPayload.Raw;
import dev.jstech.computers.operation.payload.paradox.ParadoxMissingPayload.Smelt;
import dev.jstech.computers.operation.payload.paradox.ParadoxMissingPayload.Thing;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.text.GameText;
import java.util.List;
import java.util.Map;
import org.jetbrains.annotations.Nullable;

/**
 * What a drawing lacks, block by block and down to what nothing on the network makes, with the order to have it all
 * made, brought here and drawn for the projector.
 */
final class ParadoxMissingDialog extends ParadoxDialog {

    private final String drawing;
    private final List<Need> needs;
    /** The machines it is for, by their item, for the head and the drawing of where they go. */
    private final Map<String, Integer> machines;
    @Nullable
    private ParadoxMissingPayload told;
    private boolean smelt;
    private boolean bring = true;
    private boolean draw;
    private boolean sent;
    private long askedAt;
    private int scroll;
    private static final int W = 372;
    private static final int H = 252;
    private static final int LIST_W = 172;
    private static final int ROW_H = 17;
    private static final int RAW_H = 20;
    private static final int ROWS = 8;
    private static final int RAWS = 5;
    private static final long ASK_MS = 5_000L;

    ParadoxMissingDialog(final ParadoxApp app, final String drawing, final Map<String, Integer> blocks,
                         final Map<String, Integer> machines) {
        super(app, PagePen.say(ParadoxDialogTexts.MISSING_TITLE), W, H);
        this.drawing = drawing;
        this.needs = blocks.entrySet().stream().map(one -> new Need(one.getKey(), one.getValue())).toList();
        this.machines = Map.copyOf(machines);
        this.look(false);
    }

    private void look(final boolean really) {
        this.askedAt = System.currentTimeMillis();
        if (!this.needs.isEmpty()) {
            this.app().session().send(new ParadoxBuildPayload(this.app().session().host(), this.needs, this.smelt,
                    really, this.bring));
        }
        this.sent |= really;
    }

    void told(final ParadoxMissingPayload now) {
        this.told = now;
        if (now.done() && this.sent) {
            this.sent = false;
            this.app().tell(GameText.resolve(now.said()));
            this.close();
        }
    }

    @Override
    void ask(final ParadoxPen pen, final UiContext ctx, final int x, final int y, final int w, final int h) {
        final PagePen page = pen.page();
        if (this.needs.isEmpty()) {
            pen.bold(PagePen.say(ParadoxDialogTexts.ALL_THERE), x + EDGE, y + 10, page.ink(), ShellPen.WORDS);
            pen.text(PagePen.say(ParadoxDialogTexts.ALL_THERE_SAYS), x + EDGE, y + 24, page.dim(), ShellPen.SMALL);
            return;
        }
        if (System.currentTimeMillis() - this.askedAt > ASK_MS && !this.sent) {
            this.look(false);
        }
        final Map.Entry<String, Integer> first = this.machines.entrySet().stream()
                .max(Map.Entry.comparingByValue()).orElse(Map.entry(this.needs.getFirst().item(),
                        this.needs.getFirst().count()));
        pen.item(ParadoxThings.stack(first.getKey()), x + EDGE, y + 7, 16);
        pen.bold(pen.cutBold(PagePen.say((this.machines.size() > 1 ? ParadoxDialogTexts.AND_MORE
                : ParadoxDialogTexts.MANY_OF).with(first.getValue(), this.app().machineName(first.getKey()))), w - 50,
                ShellPen.WORDS), x + 32, y + 7, page.ink(), ShellPen.WORDS);
        final int all = this.needs.stream().mapToInt(Need::count).sum();
        final int have = this.told == null ? 0 : this.told.things().stream().mapToInt(Thing::have).sum();
        pen.text(PagePen.say(ParadoxDialogTexts.BLOCKS_OF.of(all, all, have)), x + 32, y + 19, page.dim(),
                ShellPen.SMALL);
        this.blocks(pen, x + EDGE, y + 34);
        final int rightX = x + EDGE + LIST_W + 12;
        this.raws(pen, rightX, y + 34, x + w - EDGE - rightX);
        pen.tick("bring", x + EDGE, y + 184, PagePen.say(ParadoxDialogTexts.SEND_HERE), this.bring, w - 20,
                () -> this.bring = !this.bring);
        if (!this.machines.isEmpty()) {
            pen.tick("draw", x + EDGE, y + 198, PagePen.say(ParadoxDialogTexts.DRAW_THEM), this.draw, w - 20,
                    () -> this.draw = !this.draw);
        }
    }

    private void blocks(final ParadoxPen pen, final int x, final int y) {
        final PagePen page = pen.page();
        pen.section(x, y, LIST_W, PagePen.say(ParadoxDialogTexts.BLOCKS), PagePen.say(ParadoxDialogTexts.TO_CRAFT));
        this.scroll = Math.max(0, Math.min(this.scroll, this.needs.size() - ROWS));
        for (int i = 0; i < Math.min(ROWS, this.needs.size()); i++) {
            final Need need = this.needs.get(i + this.scroll);
            final Thing thing = this.told == null ? null : this.told.things().stream()
                    .filter(one -> one.item().equals(need.item())).findFirst().orElse(null);
            final int at = y + 9 + i * ROW_H;
            pen.rect(x, at, LIST_W, 15.4F, page.page());
            pen.frame(x, at, LIST_W, 15.4F, page.line(), ShellPen.THIN);
            pen.item(ParadoxThings.stack(need.item()), x + 3, at + 2.2F, ParadoxPen.PICTURE);
            final boolean unmade = thing != null && !thing.made();
            final int craft = thing == null ? need.count() : thing.need() - thing.have();
            final String right = unmade ? PagePen.say(ParadoxDialogTexts.UNMADE) + "  " + craft
                    : Integer.toString(craft);
            pen.text(pen.cut(ParadoxThings.itemName(need.item()), LIST_W - 28 - pen.wide(right, ShellPen.SMALL),
                    ShellPen.SMALL), x + 18, at + 4.6F, page.ink(), ShellPen.SMALL);
            pen.textTo(right, x + LIST_W - 5, at + 4.6F, unmade ? pen.colours().warn() : craft == 0
                    ? pen.colours().good() : page.ink(), ShellPen.SMALL);
        }
        page.scrolled(x + LIST_W + 2, y + 9, ROWS * ROW_H - 2, this.scroll, this.needs.size(), ROWS,
                to -> this.scroll = to);
    }

    private void raws(final ParadoxPen pen, final int x, final int y, final int w) {
        final PagePen page = pen.page();
        final ParadoxPalette.Colours c = pen.colours();
        pen.section(x, y, w - 58, PagePen.say(ParadoxDialogTexts.TO_RAW), null);
        pen.textTo(PagePen.say(ParadoxDialogTexts.NEED), x + w - 40, y, page.dim(), ShellPen.TINY);
        pen.textTo(PagePen.say(ParadoxDialogTexts.HAVE), x + w, y, page.dim(), ShellPen.TINY);
        if (this.told == null) {
            pen.text(PagePen.say(ParadoxDialogTexts.ASKING), x, y + 12, page.dim(), ShellPen.SMALL);
            return;
        }
        // What is short is what matters, so it comes first.
        final List<Raw> raws = this.told.raw().stream().sorted((one, other) -> Double.compare(
                (double) one.have() / Math.max(1, one.need()), (double) other.have() / Math.max(1, other.need())))
                .toList();
        for (int i = 0; i < Math.min(RAWS, raws.size()); i++) {
            final Raw raw = raws.get(i);
            final int at = y + 9 + i * RAW_H;
            final boolean lacks = raw.have() < raw.need();
            pen.thing(raw.thing(), x, at + 2);
            pen.text(pen.cut(ParadoxThings.name(raw.thing()), w - 86, ShellPen.SMALL), x + 15, at + 1.6F, page.ink(),
                    ShellPen.SMALL);
            pen.textTo(ParadoxThings.amount(raw.thing(), raw.need()), x + w - 40, at + 1.6F, page.ink(),
                    ShellPen.SMALL);
            pen.textTo(ParadoxThings.amount(raw.thing(), raw.have()), x + w, at + 1.6F, lacks ? c.bad() : page.dim(),
                    ShellPen.SMALL);
            pen.rect(x + 15, at + 11.4F, w - 15, 3, c.track());
            pen.rect(x + 15, at + 11.4F, (float) ((w - 15) * Math.min(1.0, raw.have()
                    / (double) Math.max(1, raw.need()))), 3, lacks ? c.bad() : c.good());
        }
        final Raw worst = raws.stream().filter(one -> one.have() < one.need()).findFirst().orElse(null);
        final Smelt smelts = this.told.smelts().stream().findFirst().orElse(null);
        if (worst == null && smelts == null) {
            return;
        }
        final int at = y + 113;
        pen.rect(x, at, w, 32, c.badSoft());
        pen.rect(x, at, ShellPen.EDGE, 32, c.bad());
        if (worst != null) {
            pen.text(pen.cut(PagePen.say(ParadoxDialogTexts.SHORT.with(ParadoxThings.amount(worst.thing(),
                    worst.need() - worst.have()), ParadoxThings.name(worst.thing()))), w - 12, ShellPen.SMALL), x + 6,
                    at + 5, c.bad(), ShellPen.SMALL);
        }
        if (smelts != null) {
            pen.tick("smelt", x + 6, at + 18, PagePen.say(this.told.smelts().size() > 1
                    ? ParadoxDialogTexts.SMELT_ALL.text() : ParadoxDialogTexts.SMELT_FIRST.with(
                            ParadoxThings.name(smelts.from()))), this.smelt, w - 10, () -> {
                        this.smelt = !this.smelt;
                        this.look(false);
                    });
        }
    }

    @Override
    void scrolled(final int mx, final int my, final double delta) {
        this.scroll -= (int) Math.signum(delta) * 2;
    }

    private void go() {
        if (this.draw) {
            final AdkDrawing made = ParadoxStructures.drawn(this.drawing, this.machines);
            final String path = CodeWorkspace.HOME + "/" + this.drawing.replaceAll("[^A-Za-z0-9 _-]", "").strip() + "."
                    + AdkFile.EXTENSION;
            this.app().files().write(path, AdkFile.write(made));
            this.app().tell(PagePen.say(ParadoxDialogTexts.DRAWN_IN.with(path)));
        }
        this.look(true);
    }

    private String listed() {
        final StringBuilder out = new StringBuilder();
        for (final Need need : this.needs) {
            out.append(need.count()).append(" x ").append(ParadoxThings.itemName(need.item())).append('\n');
        }
        if (this.told != null && !this.told.raw().isEmpty()) {
            out.append('\n').append(PagePen.say(ParadoxDialogTexts.TO_RAW)).append('\n');
            this.told.raw().forEach(raw -> out.append(ParadoxThings.amount(raw.thing(), raw.need())).append(" x ")
                    .append(ParadoxThings.name(raw.thing())).append('\n'));
        }
        return out.toString();
    }

    @Override
    void foot(final ParadoxPen pen, final int x, final int y, final int w) {
        if (this.needs.isEmpty()) {
            this.footButton(pen, "ok", x + w - 8, y, PagePen.say(ParadoxTexts.OK), true, this::close);
            return;
        }
        final int ticks = this.told == null ? 0 : this.told.ticks();
        if (ticks > 0) {
            pen.text(PagePen.say(ParadoxDialogTexts.ABOUT.with(ticks < 1_200
                    ? ParadoxDialogTexts.SECONDS_LONG.with(Math.max(1, ticks / 20))
                    : ParadoxDialogTexts.MINUTES.with(ParadoxSendDialog.minutes(ticks)))), x + EDGE, y + 8,
                    pen.page().dim(), ShellPen.SMALL);
        }
        final int left = this.footButton(pen, "craft", x + w - 8, y, PagePen.say(ParadoxDialogTexts.CRAFT_ALL), true,
                this::go);
        this.footButton(pen, "print", left, y, PagePen.say(ParadoxTexts.PRINT), false, () ->
                this.app().print(this.title(), this.listed()));
    }
}
