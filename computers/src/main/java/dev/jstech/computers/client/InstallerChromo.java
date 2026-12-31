/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.NotebookBlockEntity;
import dev.jstech.computers.client.os.SharedFields;
import dev.jstech.computers.gui.layout.ChromoPagesLayout;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.InstallerActionPayload;
import dev.jstech.computers.os.install.InstallPlan;
import dev.jstech.computers.os.install.InstallerFlow;
import dev.jstech.computers.os.install.InstallerPage;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.TypedText;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * ChromoOS Flex's installer (computers/docs/design/operating-systems.md): the system's mark and name in a pale band
 * down the left, and one page at its right that asks everything, whether to put it on this PC or try it first, on which
 * disk, and what the computer is called. A disk that already carries ChromoOS is offered to be recovered, its files
 * kept, before it is offered to be erased. Nothing is written until the question that says what goes is answered.
 */
@PaletteHolder
@TextHolder
final class InstallerChromo implements IOwnInstallerPage {

    private final Consumer<InstallerActionPayload> send;
    private final IHostAddress host;
    private final IHostAddress monitor;
    /* Where each clickable thing was drawn last, with what clicking it does. */
    private final List<Hit> hits = new ArrayList<>();
    private InstallerFlow flow;
    /* What the first page is set to do, and the disk it is set to do it on, by its place in the installer's list. */
    private Choice choice = Choice.INSTALL;
    private int diskIndex;
    /* The computer's name being typed. */
    private final TypedText typing = new TypedText(InstallerFlow.MOST_NAME_LETTERS);
    /* Whether the question before a disk is erased is up. */
    private boolean asking;

    /**
     * The page's, {@code jsc:installer/chromo}: the page and the band, the name on the band, the heading, the words and
     * the quieter words; the accent, the accent under the pointer and what is written on it, a choice taken, an edge,
     * the box of a choice not taken, a bar's track, the haze under the question, and the red of what is erased.
     */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "installer/chromo",
            new Colours(0xFFFFFFFF, 0xFFE8F0FE, 0xFF174EA6, 0xFF202124, 0xFF3C4043, 0xFF5F6368, 0xFF1A73E8,
                    0xFF1967D2, 0xFFFFFFFF, 0xFFE8F0FE, 0xFFDADCE0, 0xFF80868B, 0xFFE8EAED, 0x80202124,
                    0xFFC5221F));

    private static final TextKey TAGLINE = TextKey.of("jsc.installer.chromo.tagline",
            "A Chromobook out of the PC you already have.");
    private static final TextKey PUT_OR_TRY = TextKey.of("jsc.installer.chromo.put_or_try",
            "Put it on this PC, or try it from the stick first.");
    private static final TextKey PUT = TextKey.of("jsc.installer.chromo.put", "Put it on this PC.");
    private static final TextKey INSTALL = TextKey.of("jsc.installer.chromo.install", "Install %s Flex");
    /* What it says on a Chromobook, whose own system it is, and of a system that comes over the network. */
    private static final TextKey TAGLINE_OWN = TextKey.of("jsc.installer.chromo.tagline_own",
            "The system this Chromobook came with.");
    private static final TextKey PUT_OWN = TextKey.of("jsc.installer.chromo.put_own",
            "Put it back on this Chromobook.");
    private static final TextKey INSTALL_OWN = TextKey.of("jsc.installer.chromo.install_own", "Install %s");
    private static final TextKey COPY_OWN = TextKey.of("jsc.installer.chromo.copy_own", "Installing %s");
    private static final TextKey DONE_OWN = TextKey.of("jsc.installer.chromo.done_own", "%s is installed");
    private static final TextKey LEAVE_IT_NETWORK = TextKey.of("jsc.installer.chromo.leave_it_network",
            "This takes a few minutes. Leave the computer on its network until it is done.");
    private static final TextKey RESTART_NETWORK = TextKey.of("jsc.installer.chromo.restart_network",
            "Restart to start it. This computer is now called %s.");
    private static final TextKey ERASES = TextKey.of("jsc.installer.chromo.erases", "Erases Disk %s: %s, %s GB.");
    private static final TextKey ERASES_EMPTY = TextKey.of("jsc.installer.chromo.erases_empty",
            "Goes on Disk %s: empty, %s GB.");
    private static final TextKey ERASES_FILES = TextKey.of("jsc.installer.chromo.erases_files",
            "Erases Disk %s and all it holds, %s GB.");
    private static final TextKey NO_DISK = TextKey.of("jsc.installer.chromo.no_disk",
            "This PC has no disk to put it on.");
    private static final TextKey RECOVER = TextKey.of("jsc.installer.chromo.recover", "Recover %s");
    private static final TextKey RECOVER_LINE = TextKey.of("jsc.installer.chromo.recover_line",
            "Writes the system on Disk %s again. My files stay.");
    private static final TextKey TRY = TextKey.of("jsc.installer.chromo.try", "Try it first");
    private static final TextKey TRY_LINE = TextKey.of("jsc.installer.chromo.try_line",
            "Runs from the stick, changing nothing.");
    private static final TextKey NAME = TextKey.of("jsc.installer.chromo.name", "Name this computer");
    private static final TextKey OTHER_DISK = TextKey.of("jsc.installer.chromo.other_disk", "Another disk");
    private static final TextKey BACK = TextKey.of("jsc.installer.chromo.back", "Back");
    private static final TextKey NEXT = TextKey.of("jsc.installer.chromo.next", "Next");
    private static final TextKey ASK_TITLE = TextKey.of("jsc.installer.chromo.ask_title", "Erase Disk %s?");
    private static final TextKey ASK_WORDS = TextKey.of("jsc.installer.chromo.ask_words",
            "Everything on it goes, programs and files alike, and nothing brings it back.");
    private static final TextKey CANCEL = TextKey.of("jsc.installer.chromo.cancel", "Cancel");
    private static final TextKey ERASE = TextKey.of("jsc.installer.chromo.erase", "Erase");
    private static final TextKey LEAVE_IT = TextKey.of("jsc.installer.chromo.leave_it",
            "This takes a few minutes. Leave the stick in until it is done.");
    private static final TextKey RESTART_LINE = TextKey.of("jsc.installer.chromo.restart_line",
            "Take the stick out and restart to start it. This computer is now called %s.");
    private static final TextKey RESTART = TextKey.of("jsc.installer.chromo.restart", "Restart");
    private static final TextKey PERCENT = TextKey.of("jsc.installer.chromo.percent", "%s%%");

    private static final int MB_PER_GB = 1_024;
    private static final int CARET_TICKS = 10;

    InstallerChromo(final InstallerFlow flow, final IHostAddress host, final IHostAddress monitor,
                    final Consumer<InstallerActionPayload> send) {
        this.send = send;
        this.host = host;
        this.monitor = monitor;
        this.accept(flow, false);
    }

    @Override
    public void accept(final InstallerFlow given, final boolean samePage) {
        this.flow = given;
        this.diskIndex = Math.max(0, Math.min(this.diskIndex, given.disks().size() - 1));
        if (samePage) {
            return;
        }
        this.asking = false;
        this.typing.set(given.computerName());
        this.diskIndex = Math.max(0, given.disks().indexOf(given.target()));
        // A disk with the system on it already is most likely here to be put right, so that is what is offered first.
        for (int i = 0; i < given.disks().size(); i++) {
            if (this.carriesIt(given.disks().get(i))) {
                this.diskIndex = i;
                break;
            }
        }
        this.choice = this.choices().getFirst();
    }

    @Override
    public void paint(final GuiGraphics g, final Font font, final int x, final int y, final int ticksDone,
                      final int blink, final int mouseX, final int mouseY) {
        this.hits.clear();
        final Colours c = PALETTE.get();
        g.fill(x, y, x + ChromoPagesLayout.WIDTH, y + ChromoPagesLayout.HEIGHT, c.page());
        this.band(g, font, c, x, y);
        final int px = x + ChromoPagesLayout.PAGE_X;
        final String heading = GameText.resolve(!this.onAChromobook() || this.flow.page() == InstallerPage.SETTINGS
                ? this.flow.style().heading(this.flow.page(), this.flow.systemName())
                : (this.flow.page() == InstallerPage.COPY ? COPY_OWN : DONE_OWN).with(this.flow.systemName()));
        // A heading longer than the page is written smaller, to the page's width.
        final float scale = Math.min(ChromoPagesLayout.HEADING_SCALE,
                ChromoPagesLayout.PAGE_W / (float) Math.max(1, font.width(heading)));
        Draw.textScaled(g, font, heading, px, y + ChromoPagesLayout.HEADING_Y, c.heading(), scale);
        switch (this.flow.page()) {
            case SETTINGS -> this.start(g, font, c, px, y, blink, mouseX, mouseY);
            case COPY -> this.copy(g, font, c, px, y, ticksDone);
            default -> {
                TextWall.paragraph(g, font, GameText.resolve((this.flow.overNetwork() ? RESTART_NETWORK
                        : RESTART_LINE).with(this.flow.computerName())), px,
                        y + ChromoPagesLayout.LINE_Y, ChromoPagesLayout.PAGE_W, c.quiet());
                this.primary(g, font, c, px + ChromoPagesLayout.PAGE_W, y + ChromoPagesLayout.BUTTONS_Y, RESTART,
                        c.accent(), mouseX, mouseY, () -> this.act(InstallerActionPayload.ACTION_REBOOT, 0));
            }
        }
        if (this.asking) {
            // The question takes every click and Enter for itself while it is up: what lies under it waits.
            this.hits.clear();
            this.ask(g, font, c, x, y, mouseX, mouseY);
        }
    }

    @Override
    public boolean key(final int key, final int modifiers) {
        if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
            for (final Hit hit : List.copyOf(this.hits)) {
                if (hit.primary()) {
                    hit.action().run();
                    return true;
                }
            }
        }
        if (this.flow.page() != InstallerPage.SETTINGS || this.asking) {
            return false;
        }
        switch (key) {
            case GLFW.GLFW_KEY_UP -> this.moveChoice(-1);
            case GLFW.GLFW_KEY_DOWN -> this.moveChoice(1);
            case GLFW.GLFW_KEY_PAGE_UP -> this.moveDisk(-1);
            case GLFW.GLFW_KEY_PAGE_DOWN -> this.moveDisk(1);
            default -> this.typing.press(key, modifiers);
        }
        // The page has a name to type, so no key of it is ever the game's: the inventory's is a letter.
        return true;
    }

    @Override
    public boolean typed(final char letter) {
        return this.flow.page() == InstallerPage.SETTINGS && !this.asking && this.typing.type(letter);
    }

    @Override
    public void shares(final String page, final SharedFields fields) {
        fields.text(page + "name", this.typing::text, this.typing::follow)
                .one(page + "choice", () -> this.choice, to -> this.choice = to == null ? Choice.INSTALL : to,
                        Choice.values())
                .number(page + "disk", () -> this.diskIndex,
                        to -> this.diskIndex = Math.clamp(to, 0, Math.max(0, this.flow.disks().size() - 1)))
                .on(page + "asking", () -> this.asking, to -> this.asking = to);
    }

    @Override
    public boolean click(final double mouseX, final double mouseY) {
        // The last drawn is on top, so the link in a choice is asked before the choice it is in.
        for (int i = this.hits.size() - 1; i >= 0; i--) {
            final Hit hit = this.hits.get(i);
            if (hit.holds(mouseX, mouseY)) {
                hit.action().run();
                return true;
            }
        }
        return false;
    }

    /** Escape is the question's way back: nothing is erased. */
    @Override
    public boolean escape() {
        final boolean asked = this.asking;
        this.asking = false;
        return asked;
    }

    /* The band down the left: the mark, the system's name and what it is. */
    private void band(final GuiGraphics g, final Font font, final Colours c, final int x, final int y) {
        final int cx = x + ChromoPagesLayout.BAND_W / 2;
        g.fill(x, y, x + ChromoPagesLayout.BAND_W, y + ChromoPagesLayout.HEIGHT, c.band());
        ChromoMark.draw(g, cx - ChromoPagesLayout.BAND_MARK / 2.0F, y + ChromoPagesLayout.BAND_MARK_Y,
                ChromoPagesLayout.BAND_MARK);
        Draw.textCentered(g, font, this.onAChromobook() ? this.flow.systemName()
                : GameText.resolve(this.flow.style().title(this.flow.systemName())), cx,
                y + ChromoPagesLayout.BAND_NAME_Y, c.name());
        int ty = y + ChromoPagesLayout.BAND_LINE_Y;
        for (final String line : folded(font, GameText.resolve(this.onAChromobook() ? TAGLINE_OWN : TAGLINE),
                ChromoPagesLayout.BAND_TEXT_W)) {
            TextWall.centered(g, font, line, cx, ty, c.quiet());
            ty += TextWall.ROW;
        }
    }

    /* The first page: what to do, one choice under another, the computer's name, and the way on and out. */
    private void start(final GuiGraphics g, final Font font, final Colours c, final int px, final int y,
                       final int blink, final int mouseX, final int mouseY) {
        final List<Choice> choices = this.choices();
        TextWall.draw(g, font, GameText.resolve(this.onAChromobook() ? PUT_OWN
                : choices.contains(Choice.TRY) ? PUT_OR_TRY : PUT), px, y + ChromoPagesLayout.LINE_Y, c.quiet());
        int cy = y + ChromoPagesLayout.CHOICES_Y;
        for (final Choice one : choices) {
            this.choice(g, font, c, px, cy, one);
            cy += ChromoPagesLayout.CHOICE_STEP;
        }
        final int fy = y + ChromoPagesLayout.FIELD_Y;
        TextWall.draw(g, font, GameText.resolve(NAME), px, y + ChromoPagesLayout.NAME_Y, c.quiet());
        g.fill(px, fy, px + ChromoPagesLayout.FIELD_W, fy + ChromoPagesLayout.FIELD_H, c.page());
        Draw.outline(g, px, fy, ChromoPagesLayout.FIELD_W, ChromoPagesLayout.FIELD_H, c.accent());
        this.typing.draw(g, font, px + 4, fy + 4, ChromoPagesLayout.FIELD_W - 8, TextWall.SCALE, c.heading(),
                blink / CARET_TICKS % 2 == 0);
        final int by = y + ChromoPagesLayout.BUTTONS_Y;
        final String back = GameText.resolve(BACK);
        final Hit out = new Hit(px, by, TextWall.width(font, back) + 8, ChromoPagesLayout.BUTTON_H, false,
                () -> this.act(InstallerActionPayload.ACTION_QUIT, 0));
        TextWall.draw(g, font, back, px + 3, by + 5, out.holds(mouseX, mouseY) ? c.accent() : c.name());
        this.hits.add(out);
        this.primary(g, font, c, px + ChromoPagesLayout.PAGE_W, by, NEXT, c.accent(), mouseX, mouseY,
                this.ready() ? this::next : null);
    }

    /* One choice: a box with what it does and what comes of it, filled while it is the one taken. */
    private void choice(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                        final Choice one) {
        final boolean taken = one == this.choice;
        final int w = ChromoPagesLayout.PAGE_W;
        final int h = ChromoPagesLayout.CHOICE_H;
        g.fill(x, y, x + w, y + h, taken ? c.taken() : c.page());
        Draw.outline(g, x, y, w, h, taken ? c.accent() : c.edge());
        final int side = ChromoPagesLayout.RADIO;
        final int rx = x + ChromoPagesLayout.RADIO_X;
        final int ry = y + (h - side) / 2;
        Draw.outline(g, rx, ry, side, side, taken ? c.accent() : c.radio());
        if (taken) {
            g.fill(rx + 2, ry + 2, rx + side - 2, ry + side - 2, c.accent());
        }
        final int tx = x + ChromoPagesLayout.CHOICE_TEXT_X;
        final int room = w - ChromoPagesLayout.CHOICE_TEXT_X - 4;
        this.hits.add(new Hit(x, y, w, h, false, () -> this.choice = one));
        final boolean others = one != Choice.TRY && this.flow.disks().size() > 1;
        final String other = GameText.resolve(OTHER_DISK);
        final int otherW = others ? TextWall.width(font, other) + 4 : 0;
        TextWall.draw(g, font, TextWall.clip(font, this.nameOf(one), room - otherW), tx,
                y + ChromoPagesLayout.CHOICE_NAME_Y, c.heading());
        TextWall.draw(g, font, TextWall.clip(font, this.lineOf(one), room), tx, y + ChromoPagesLayout.CHOICE_LINE_Y,
                c.quiet());
        if (others) {
            final int ox = x + w - 4 - TextWall.width(font, other);
            TextWall.draw(g, font, other, ox, y + ChromoPagesLayout.CHOICE_NAME_Y, c.name());
            this.hits.add(new Hit(ox - 2, y + ChromoPagesLayout.CHOICE_NAME_Y - 2, otherW, TextWall.ROW + 3, false,
                    () -> {
                        this.choice = one;
                        this.moveDisk(1);
                    }));
        }
    }

    /* The copy: the step it is on, its bar, and how far it has got. */
    private void copy(final GuiGraphics g, final Font font, final Colours c, final int px, final int y,
                      final int ticksDone) {
        final int w = ChromoPagesLayout.PAGE_W;
        TextWall.paragraph(g, font, GameText.resolve(this.flow.overNetwork() ? LEAVE_IT_NETWORK : LEAVE_IT), px,
                y + ChromoPagesLayout.LINE_Y, w, c.quiet());
        final List<InstallerFlow.Step> steps = this.flow.steps();
        final String step = steps.isEmpty() ? "" : GameText.resolve(steps.get(this.flow.stepAt(ticksDone)).label());
        TextWall.draw(g, font, TextWall.clip(font, step, w), px, y + ChromoPagesLayout.STEP_Y, c.words());
        final int by = y + ChromoPagesLayout.BAR_Y;
        final int through = this.flow.permille(ticksDone);
        g.fill(px, by, px + w, by + ChromoPagesLayout.BAR_H, c.track());
        g.fill(px, by, px + w * through / 1_000, by + ChromoPagesLayout.BAR_H, c.accent());
        TextWall.draw(g, font, GameText.resolve(PERCENT.with(through / 10)), px, y + ChromoPagesLayout.PERCENT_Y,
                c.quiet());
    }

    /* The question before a disk that holds something is erased. */
    private void ask(final GuiGraphics g, final Font font, final Colours c, final int x, final int y,
                     final int mouseX, final int mouseY) {
        final InstallerFlow.Disk disk = this.disk();
        final int w = ChromoPagesLayout.ASK_W;
        final int h = ChromoPagesLayout.ASK_H;
        final int dx = x + (ChromoPagesLayout.WIDTH - w) / 2;
        final int dy = y + (ChromoPagesLayout.HEIGHT - h) / 2;
        g.fill(x, y, x + ChromoPagesLayout.WIDTH, y + ChromoPagesLayout.HEIGHT, c.haze());
        g.fill(dx, dy, dx + w, dy + h, c.page());
        final int pad = ChromoPagesLayout.ASK_PAD;
        Draw.text(g, font, GameText.resolve(ASK_TITLE.with(disk == null ? 0 : disk.slot())), dx + pad, dy + pad,
                c.heading());
        TextWall.paragraph(g, font, GameText.resolve(ASK_WORDS), dx + pad, dy + ChromoPagesLayout.ASK_WORDS_Y,
                w - 2 * pad, c.quiet());
        final int by = dy + ChromoPagesLayout.ASK_BUTTONS_Y;
        final String cancel = GameText.resolve(CANCEL);
        final Hit out = new Hit(dx + pad, by, TextWall.width(font, cancel) + 8, ChromoPagesLayout.BUTTON_H, false,
                () -> this.asking = false);
        TextWall.draw(g, font, cancel, dx + pad + 3, by + 5, out.holds(mouseX, mouseY) ? c.accent() : c.name());
        this.hits.add(out);
        this.primary(g, font, c, dx + w - pad, by, ERASE, c.danger(), mouseX, mouseY, this::write);
    }

    /* The page's own button, ending at {@code right}; with nothing to do yet it is drawn pale and takes no click. */
    private void primary(final GuiGraphics g, final Font font, final Colours c, final int right, final int y,
                         final TextKey label, final int ground, final int mouseX, final int mouseY,
                         @Nullable final Runnable action) {
        final String words = GameText.resolve(label);
        final int w = Math.max(ChromoPagesLayout.BUTTON_W, TextWall.width(font, words) + 14);
        final Hit hit = new Hit(right - w, y, w, ChromoPagesLayout.BUTTON_H, true, action == null ? () -> { } : action);
        final int face = action == null ? c.track() : ground == c.accent() && hit.holds(mouseX, mouseY)
                ? c.accentLit() : ground;
        g.fill(hit.x(), y, right, y + ChromoPagesLayout.BUTTON_H, face);
        TextWall.centered(g, font, words, hit.x() + w / 2, y + 5, action == null ? c.radio() : c.onAccent());
        if (action != null) {
            this.hits.add(hit);
        }
    }

    /* What the first page offers, in order: the system put right where the disk has it, installed, and tried. */
    private List<Choice> choices() {
        final List<Choice> out = new ArrayList<>();
        if (this.carriesIt(this.disk())) {
            out.add(Choice.RECOVER);
        }
        out.add(Choice.INSTALL);
        // Tried from the medium it is on, which a system that comes over the network has none of.
        if (this.flow.has(InstallerFlow.TRY_FIRST) && !this.flow.overNetwork()) {
            out.add(Choice.TRY);
        }
        return out;
    }

    /* Whether the machine is a Chromobook, which this system came on; it makes one of any other. */
    private boolean onAChromobook() {
        return ClientHosts.at(this.host) instanceof NotebookBlockEntity notebook
                && notebook.model().family().startsWith("chromo");
    }

    private String nameOf(final Choice one) {
        final Text name = switch (one) {
            case RECOVER -> RECOVER.with(this.flow.systemName());
            case INSTALL -> (this.onAChromobook() ? INSTALL_OWN : INSTALL).with(this.flow.systemName());
            case TRY -> TRY.text();
        };
        return GameText.resolve(name);
    }

    /* What comes of a choice: which disk goes, or why it cannot be taken. */
    private String lineOf(final Choice one) {
        if (one == Choice.TRY) {
            return GameText.resolve(TRY_LINE);
        }
        final InstallerFlow.Disk disk = this.disk();
        if (disk == null) {
            return GameText.resolve(NO_DISK);
        }
        if (one == Choice.RECOVER) {
            return GameText.resolve(RECOVER_LINE.with(disk.slot()));
        }
        final InstallPlan.Plan plan = InstallPlan.erasing(this.flow, disk);
        if (!plan.ok()) {
            return GameText.resolve(InstallPlan.reason(plan.problem(), this.flow.systemName()));
        }
        final int size = Math.max(1, disk.sizeMb() / MB_PER_GB);
        if (disk.hasSystem()) {
            return GameText.resolve(ERASES.with(disk.slot(), disk.holds(), size));
        }
        return GameText.resolve((disk.holdsNothing() ? ERASES_EMPTY : ERASES_FILES).with(disk.slot(), size));
    }

    /* Whether the page has what it needs to go on: a disk with room and a name, or nothing at all to try it. */
    private boolean ready() {
        if (this.choice == Choice.TRY) {
            return true;
        }
        final InstallerFlow.Disk disk = this.disk();
        return disk != null && !this.typing.text().isBlank()
                && (this.choice == Choice.RECOVER || InstallPlan.erasing(this.flow, disk).ok());
    }

    private void next() {
        final InstallerFlow.Disk disk = this.disk();
        if (this.choice == Choice.TRY) {
            this.act(InstallerActionPayload.ACTION_TRY_FIRST, 0);
        } else if (this.choice == Choice.INSTALL && disk != null && !disk.holdsNothing()) {
            this.asking = true;
        } else {
            this.write();
        }
    }

    /* The answers given to the machine, and the copy started: on the disk erased, or over the system already there. */
    private void write() {
        final InstallerFlow.Disk disk = this.disk();
        this.asking = false;
        if (disk == null) {
            return;
        }
        this.act(InstallerActionPayload.ACTION_SELECT_DISK, disk.slot());
        this.act(this.choice == Choice.RECOVER ? InstallerActionPayload.ACTION_CANCEL_ERASE
                : InstallerActionPayload.ACTION_ERASE, disk.slot());
        this.send.accept(InstallerActionPayload.named(this.host, this.monitor, this.typing.text()));
        this.act(InstallerActionPayload.ACTION_NEXT, 0);
    }

    private void moveChoice(final int by) {
        final List<Choice> choices = this.choices();
        this.choice = choices.get(Math.floorMod(choices.indexOf(this.choice) + by, choices.size()));
    }

    /* Another of the machine's disks; a choice the new one does not have gives way to the first it has. */
    private void moveDisk(final int by) {
        if (!this.flow.disks().isEmpty()) {
            this.diskIndex = Math.floorMod(this.diskIndex + by, this.flow.disks().size());
        }
        if (!this.choices().contains(this.choice)) {
            this.choice = this.choices().getFirst();
        }
    }

    /* The disk the page is set to, or null on a machine that has none. */
    @Nullable
    private InstallerFlow.Disk disk() {
        return this.flow.disks().isEmpty() ? null
                : this.flow.disks().get(Math.min(this.diskIndex, this.flow.disks().size() - 1));
    }

    private boolean carriesIt(@Nullable final InstallerFlow.Disk disk) {
        return disk != null && disk.holds().equals(this.flow.systemName());
    }

    private void act(final int action, final int value) {
        this.send.accept(InstallerActionPayload.of(this.host, this.monitor, action, value));
    }

    /* Words folded to {@code width} pixels at the size the page writes in. */
    private static List<String> folded(final Font font, final String text, final int width) {
        final List<String> out = new ArrayList<>();
        String line = "";
        for (final String word : text.split(" ")) {
            final String trial = line.isEmpty() ? word : line + " " + word;
            if (TextWall.width(font, trial) > width && !line.isEmpty()) {
                out.add(line);
                line = word;
            } else {
                line = trial;
            }
        }
        out.add(line);
        return out;
    }

    /** What the first page can be set to do. */
    private enum Choice {
        /** Write the system again over the one on the disk, whose files stay. */
        RECOVER,
        /** Erase the disk and put the system on it. */
        INSTALL,
        /** Run it from its medium. */
        TRY
    }

    /** Something drawn that a click lands on, and what it does; the primary one is what Enter presses. */
    private record Hit(int x, int y, int w, int h, boolean primary, Runnable action) {

        private boolean holds(final double mx, final double my) {
            return mx >= this.x && mx < this.x + this.w && my >= this.y && my < this.y + this.h;
        }
    }

    /** The page's colours, as the palette above names them. */
    private record Colours(int page, int band, int name, int heading, int words, int quiet, int accent, int accentLit,
                           int onAccent, int taken, int edge, int radio, int track, int haze, int danger) {
    }
}
