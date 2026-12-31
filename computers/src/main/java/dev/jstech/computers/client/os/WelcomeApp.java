/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.gui.layout.WelcomeLayout;
import dev.jstech.computers.hardware.DiskSpec;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.RequestWelcomePayload;
import dev.jstech.computers.operation.payload.WelcomePayload;
import dev.jstech.computers.operation.payload.WelcomeStartupPayload;
import dev.jstech.computers.os.boot.WelcomeFacts;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.guide.TextTable;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.ArrayList;
import java.util.List;

/**
 * What a system says the first time it comes up: what this computer is, and where to go from here.
 *
 * <p>It asks nothing. The installer already asked the only questions a machine has to be asked, so the welcome
 * is an account of the machine and a handful of doors: every line is read off the computer it is running on, and
 * every button opens a program that is really on it, under the name this desktop gives it.
 *
 * <p>Three editions, three shapes, each the way it was done: a tip that changes with a column of doors beside
 * it, a pane of doors with the machine written out next to them, and four cards. The skin gives them their
 * colours; the shape is what tells them apart.
 */
public final class WelcomeApp implements IDesktopApp {

    /** What the machine calls this window when it asks for it, and what closes it again. */
    public static final String KEY = WelcomeFacts.WINDOW_KEY;

    /** How wide the column of doors down the side of the oldest shape is. */
    private static final int DOOR_COLUMN = 84;

    /** The height of a button, and of a row of facts. */
    private static final int ROW = 13;

    private static final int PAD = 8;

    /** Frames 10's band in the accent across the top, and one of its rows: a tile of the program beside its line. */
    private static final int BAND_H = 28;
    private static final int TILE_ROW_H = 17;
    /** A line of the small words a card says of this computer: three of them stand under its name. */
    private static final int SMALL_LINE_H = 8;
    /** The look the white glyphs of Frames 10's tiles are drawn from. */
    private static final String TILE_LOOK = "frames_10_tile";

    /** The welcome's own picture: the lamp of the tips on the older editions, the star on the newest. */
    private static final ResourceLocation ICON = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "welcome");

    /** The windows waiting on an answer, so a machine's reply reaches the window that asked it. */
    private static final List<WelcomeApp> OPEN = new ArrayList<>();

    private final IHostAddress host;
    private final List<Door> doors = new ArrayList<>();

    private OsSkin skin = OsSkin.fallback();
    private WelcomePayload facts;
    private int tip;
    private int[] closeButton;
    private int[] nextTipButton;
    private int[] startupBox;

    public WelcomeApp(final IHostAddress host) {
        this.host = host;
        OPEN.add(this);
        PacketDistributor.sendToServer(new RequestWelcomePayload(host));
    }

    /** Hands a machine's answer to the windows waiting on it. */
    public static void accept(final WelcomePayload payload) {
        for (final WelcomeApp app : OPEN) {
            if (app.host.equals(payload.hostPos())) {
                app.facts = payload;
            }
        }
    }

    /** Whether the machine has answered, so the window shows what it says rather than that it is getting ready. */
    public boolean ready() {
        return this.facts != null;
    }

    @Override
    public String title() {
        if (this.skin.flatForm()) {
            return GameText.resolve(WelcomeTexts.TITLE_GET_STARTED);
        }
        // Frames 7 called its first window Getting Started, its list of what to do first with the machine.
        if (this.skin.form() == OsSkin.Form.AERO) {
            return GameText.resolve(WelcomeTexts.TITLE_GETTING_STARTED);
        }
        return this.facts == null || this.facts.systemName().isEmpty()
                ? GameText.resolve(WelcomeTexts.TITLE)
                : GameText.resolve(WelcomeTexts.WELCOME_TO.with(this.facts.systemName()));
    }

    @Override
    public ResourceLocation iconId() {
        return this.skin.twelve() ? ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "this_pc") : ICON;
    }

    /* The newest shape's cards hold a program's whole name and three lines under it, in a longer language too. */
    @Override
    public int defaultWidth() {
        return this.room().width();
    }

    @Override
    public int defaultHeight() {
        return this.room().height();
    }

    @Override
    public int minWidth() {
        return 200;
    }

    @Override
    public int minHeight() {
        return 110;
    }

    @Override
    public void applySkin(final OsSkin applied) {
        this.skin = applied;
    }

    @Override
    public void shares(final SharedFields fields) {
        fields.number("tip", () -> this.tip, told -> this.tip = Math.max(0, told));
    }

    @Override
    public void onClosed() {
        OPEN.remove(this);
    }

    @Override
    public void onRestored() {
        // Kept with the machine's layout without being closed, it may be listed already.
        if (!OPEN.contains(this)) {
            OPEN.add(this);
        }
        PacketDistributor.sendToServer(new RequestWelcomePayload(this.host));
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mouseX, final int mouseY, final float partialTick) {
        this.doors.clear();
        this.closeButton = null;
        this.nextTipButton = null;
        this.startupBox = null;
        if (this.skin.twelve()) {
            this.renderTwelve(new AutopilotPen(g, font, this.skin.isDark(), null, mouseX, mouseY), x, y, width, height);
            return;
        }
        g.fill(x, y, x + width, y + height, this.skin.windowBg());
        if (this.facts == null) {
            Draw.text(g, font, GameText.resolve(WelcomeTexts.GETTING_READY), x + PAD, y + PAD, this.skin.dim());
            return;
        }
        switch (this.skin.form()) {
            case LUNA, AERO -> this.renderPaned(g, font, x, y, width, height);
            case METRO -> this.renderTiles(g, font, x, y, width);
            case FLAT -> this.renderCards(g, font, x, y, width, height);
            default -> this.renderTips(g, font, x, y, width, height);
        }
        this.renderFooter(g, font, x, y, width, height);
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY,
                             final int button) {
        if (this.facts == null || button != 0) {
            return;
        }
        if (hit(this.startupBox, mouseX, mouseY)) {
            this.setShowAtStartup(!this.facts.showAtStartup());
            return;
        }
        if (hit(this.nextTipButton, mouseX, mouseY) && !this.facts.tips().isEmpty()) {
            this.tip = (this.tip + 1) % this.facts.tips().size();
            return;
        }
        for (final Door door : this.doors) {
            if (hit(door.box(), mouseX, mouseY)) {
                ActiveDesktop.openProgramById(door.program());
                return;
            }
        }
        if (hit(this.closeButton, mouseX, mouseY)) {
            ActiveDesktop.requestClose(KEY);
        }
    }

    /** How big this edition's window opens. */
    private WelcomeLayout room() {
        final OsSkin.Form form = this.skin.form();
        return this.skin.twelve() ? WelcomeLayout.TWELVE : this.skin.flatForm() ? WelcomeLayout.WIDE
                : form == OsSkin.Form.LUNA || form == OsSkin.Form.AERO ? WelcomeLayout.PANED : WelcomeLayout.SMALL;
    }

    /**
     * Frames 12's shape: the greeting, two by two the programs with their pictures and what is true of this computer
     * in a line, and along the foot whether it comes up again and the way out.
     */
    private void renderTwelve(final AutopilotPen pen, final int x, final int y, final int w, final int h) {
        if (this.facts == null) {
            pen.text(GameText.resolve(WelcomeTexts.GETTING_READY), x + PAD, y + PAD, pen.dim(), ShellPen.SMALL);
            return;
        }
        pen.bold(pen.cutBold(GameText.resolve(WelcomeTexts.IS_READY.with(this.facts.machineName())), w - 18,
                ShellPen.WORDS), x + 9, y + 8, pen.ink(), ShellPen.WORDS);
        final String[][] cards = {
            {"this_pc", GameText.resolve(WelcomeTexts.HARDWARE_SHORT.with(this.facts.cpuName(),
                    DiskSpec.sizeLabel(this.facts.memoryMb())))},
            {"command_prompt", GameText.resolve(this.facts.mirrorAnswers()
                    ? WelcomeTexts.MIRROR_SHORT.with(this.facts.mirrorHost()) : WelcomeTexts.NO_MIRROR_SHORT.text())},
            {"network", GameText.resolve(this.facts.networked() ? Text.literal(this.facts.networkHost())
                    : WelcomeTexts.NOT_CABLED.text())},
            {"files", GameText.resolve(WelcomeTexts.FOLDERS_SHORT.with(this.facts.systemSlot()))}};
        final int cardW = (w - 22) / 2;
        // As tall as the window leaves them, so what is true of the computer has its second line.
        final int cardH = Math.max(25, Math.min(34, (h - 22 - 20) / 2 - 3));
        final Font font = Minecraft.getInstance().font;
        for (int i = 0; i < cards.length; i++) {
            final int cx = x + 9 + i % 2 * (cardW + 4);
            final int cy = y + 22 + i / 2 * (cardH + 3);
            pen.card(cx, cy, cardW, cardH, pen.over(cx, cy, cardW, cardH));
            pen.icon(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, cards[i][0]), this.skin.iconSet(), cx + 5,
                    cy + (cardH - 16) / 2.0F, 16);
            pen.bold(pen.cutBold(label(cards[i][0]), cardW - 30, ShellPen.SMALL), cx + 25, cy + 5, pen.ink(),
                    ShellPen.SMALL);
            final List<String> told = TextTable.wrap(cards[i][1], Math.round((cardW - 30) / ShellPen.SMALL),
                    font::width);
            final int lines = Math.min(told.size(), cardH < 33 ? 1 : 2);
            for (int line = 0; line < lines; line++) {
                final boolean more = line == lines - 1 && told.size() > lines;
                pen.text(more ? pen.cut(told.get(line) + " " + told.get(line + 1), cardW - 30, ShellPen.SMALL)
                        : told.get(line), cx + 25, cy + 14.67F + line * 8, pen.dim(), ShellPen.SMALL);
            }
            this.doors.add(new Door(cards[i][0], new int[]{cx, cy, cardW, cardH}));
        }
        final int by = y + h - 16;
        pen.rect(x + 9, by, 8, 8, pen.colours().card());
        pen.frame(x + 9, by, 8, 8, pen.link(), ShellPen.THIN);
        if (this.facts.showAtStartup()) {
            pen.rect(x + 11, by + 2, 4, 4, pen.link());
        }
        final String again = GameText.resolve(WelcomeTexts.SHOW_AT_STARTUP);
        pen.text(again, x + 21, by + 1.67F, pen.ink(), ShellPen.SMALL);
        this.startupBox = new int[]{x + 9, by, 14 + (int) pen.wide(again, ShellPen.SMALL), 9};
        this.closeButton = new int[]{x + w - 50, by - 3, 42, ROW};
        pen.button("close", GameText.resolve(WelcomeTexts.CLOSE), x + w - 50, by - 3, 42, ROW, true, () -> { });
    }

    /** The one thing a welcome remembers, told to the machine that keeps it. */
    private void setShowAtStartup(final boolean show) {
        this.facts = new WelcomePayload(this.facts.hostPos(), this.facts.machineName(), this.facts.cpuName(),
                this.facts.memoryMb(), this.facts.systemName(), this.facts.systemSlot(), this.facts.systemDisk(),
                this.facts.others(), this.facts.networkHost(), this.facts.mirrorHost(), show, this.facts.tips());
        PacketDistributor.sendToServer(new WelcomeStartupPayload(this.host, show));
    }

    /** The oldest shape: a greeting, a tip that changes, and a column of doors beside it. */
    private void renderTips(final GuiGraphics g, final Font font, final int x, final int y, final int w,
                            final int h) {
        final int right = x + w - PAD - DOOR_COLUMN;
        Draw.text(g, font, clip(font, GameText.resolve(WelcomeTexts.WELCOME_TO.with(this.facts.systemName())),
                right - x - PAD * 2), x + PAD, y + PAD, this.skin.text());

        final int boxY = y + PAD + 14;
        final int boxW = right - x - PAD * 2;
        final int boxH = h - PAD * 2 - 14 - ROW;
        this.skin.field(g, x + PAD, boxY, boxW, boxH, false);
        Draw.text(g, font, GameText.resolve(WelcomeTexts.DID_YOU_KNOW), x + PAD + 4, boxY + 4, this.skin.text());
        int ty = boxY + 16;
        if (!this.facts.tips().isEmpty()) {
            final String said = GameText.resolve(this.facts.tips().get(this.tip % this.facts.tips().size()));
            for (final FormattedCharSequence line : font.split(Component.literal(said), boxW - 8)) {
                if (ty > boxY + boxH - 10) {
                    break;
                }
                Draw.text(g, font, line, x + PAD + 4, ty, this.skin.dim());
                ty += 10;
            }
        }

        int by = y + PAD;
        by = this.door(g, font, right, by, DOOR_COLUMN, "this_pc");
        by = this.door(g, font, right, by, DOOR_COLUMN, "files");
        by = this.door(g, font, right, by, DOOR_COLUMN, "command_prompt");
        this.nextTipButton = this.button(g, font, right, by + 3, DOOR_COLUMN, GameText.resolve(WelcomeTexts.NEXT_TIP));
    }

    /** The middle shape: a pane of doors, and the machine itself written out beside them. */
    private void renderPaned(final GuiGraphics g, final Font font, final int x, final int y, final int w,
                             final int h) {
        final int paneW = 100;
        this.skin.panel(g, x, y, paneW, h - ROW - 4);
        Draw.text(g, font, clip(font, GameText.resolve(WelcomeTexts.GET_GOING), paneW - 10), x + 5, y + 5,
                this.skin.accent());
        int by = y + 18;
        by = this.door(g, font, x + 4, by, paneW - 8, "this_pc");
        by = this.door(g, font, x + 4, by, paneW - 8, "files");
        by = this.door(g, font, x + 4, by, paneW - 8, "command_prompt");
        this.door(g, font, x + 4, by, paneW - 8, "settings");

        final int fx = x + paneW + PAD;
        Draw.text(g, font, clip(font, GameText.resolve(WelcomeTexts.IS_READY.with(this.facts.machineName())),
                x + w - fx - PAD), fx, y + PAD, this.skin.accent());
        this.machineFacts(g, font, fx, y + PAD + 16, x + w - fx - PAD);
    }

    /** The newest shape: one card per door, each saying what is true of this computer. */
    private void renderCards(final GuiGraphics g, final Font font, final int x, final int y, final int w,
                             final int h) {
        Draw.text(g, font, clip(font, GameText.resolve(WelcomeTexts.IS_READY.with(this.facts.machineName())),
                w - PAD * 2), x + PAD, y + PAD, this.skin.text());
        Texts.small(g, font, clip(font, GameText.resolve(WelcomeTexts.WHAT_IT_HAS), Texts.smallFits(w - PAD * 2)),
                x + PAD, y + PAD + 12, this.skin.dim());
        final int cardW = (w - PAD * 2 - 4) / 2;
        final int cardH = Math.max(24, (h - PAD * 2 - 30 - ROW) / 2);
        final int top = y + PAD + 26;
        this.card(g, font, x + PAD, top, cardW, cardH, "this_pc", this.hardwareLine());
        this.card(g, font, x + PAD + cardW + 4, top, cardW, cardH, "command_prompt", this.softwareLine());
        this.card(g, font, x + PAD, top + cardH + 4, cardW, cardH, "network", this.networkLine());
        this.card(g, font, x + PAD + cardW + 4, top + cardH + 4, cardW, cardH, "files",
                GameText.resolve(WelcomeTexts.FOLDERS_ON_DISK.with(this.facts.systemSlot())));
    }

    /**
     * Frames 10's shape: its band in the accent with the greeting in white, and under it the doors as rows, each the
     * program's tile (its white glyph on the accent) beside its name and what is true of this computer.
     */
    private void renderTiles(final GuiGraphics g, final Font font, final int x, final int y, final int w) {
        final int white = 0xFF << 24 | 0xFFFFFF;
        g.fill(x, y, x + w, y + BAND_H, this.skin.accent());
        Draw.text(g, font, clip(font, GameText.resolve(WelcomeTexts.IS_READY.with(this.facts.machineName())),
                w - PAD * 2), x + PAD, y + 5, white);
        Texts.small(g, font, clip(font, GameText.resolve(WelcomeTexts.WHAT_IT_HAS), Texts.smallFits(w - PAD * 2)),
                x + PAD, y + 17, white);
        int ry = y + BAND_H + 4;
        ry = this.tileRow(g, font, x + PAD, ry, w - PAD * 2, "this_pc", this.hardwareLine());
        ry = this.tileRow(g, font, x + PAD, ry, w - PAD * 2, "command_prompt", this.softwareLine());
        ry = this.tileRow(g, font, x + PAD, ry, w - PAD * 2, "network", this.networkLine());
        this.tileRow(g, font, x + PAD, ry, w - PAD * 2, "files",
                GameText.resolve(WelcomeTexts.FOLDERS_ON_DISK.with(this.facts.systemSlot())));
    }

    private int tileRow(final GuiGraphics g, final Font font, final int x, final int y, final int w,
                        final String program, final String body) {
        final int side = ProgramIcons.SIZE;
        g.fill(x, y + 1, x + side, y + 1 + side, this.skin.accent());
        ProgramIcons.draw(g, x, y + 1, side, side,
                ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, program), TILE_LOOK);
        Draw.text(g, font, clip(font, label(program), w - side - 4), x + side + 4, y, this.skin.text());
        Texts.small(g, font, clip(font, body, Texts.smallFits(w - side - 4)), x + side + 4, y + 9, this.skin.dim());
        this.doors.add(new Door(program, new int[]{x, y, w, TILE_ROW_H}));
        return y + TILE_ROW_H;
    }

    /** The machine written out as a list of facts, which is the middle shape's way of saying it. */
    private void machineFacts(final GuiGraphics g, final Font font, final int x, final int y, final int w) {
        int ty = y;
        ty = this.fact(g, font, x, ty, w, GameText.resolve(WelcomeTexts.COMPUTER_NAME), this.facts.machineName());
        ty = this.fact(g, font, x, ty, w, GameText.resolve(WelcomeTexts.PROCESSOR),
                GameText.resolve(this.facts.cpuName()));
        ty = this.fact(g, font, x, ty, w, GameText.resolve(WelcomeTexts.MEMORY),
                GameText.resolve(WelcomeTexts.MEGABYTES.with(this.facts.memoryMb())));
        ty = this.fact(g, font, x, ty, w, this.facts.systemName(),
                GameText.resolve(WelcomeTexts.ON_DISK.with(this.facts.systemSlot(), this.facts.systemDisk())));
        if (!this.facts.others().isEmpty()) {
            final WelcomeFacts.Other other = this.facts.others().getFirst();
            ty = this.fact(g, font, x, ty, w, GameText.resolve(WelcomeTexts.ALSO_INSTALLED),
                    GameText.resolve(WelcomeTexts.OTHER_SYSTEM.with(other.system(), other.slot())));
        }
        this.fact(g, font, x, ty, w, GameText.resolve(WelcomeTexts.NETWORK), this.networkLine());
    }

    private int fact(final GuiGraphics g, final Font font, final int x, final int y, final int w,
                     final String key, final String value) {
        final int keyW = Math.min(92, w / 2);
        Draw.text(g, font, clip(font, key, keyW - 4), x, y, this.skin.dim());
        // A value longer than its room is said in the small letters, over two lines, before any of it is cut.
        if (font.width(value) <= w - keyW) {
            Draw.text(g, font, value, x + keyW, y, this.skin.text());
            return y + 11;
        }
        final List<FormattedText> lines = font.getSplitter().splitLines(value, Texts.smallFits(w - keyW), Style.EMPTY);
        Texts.small(g, font, lines.getFirst().getString(), x + keyW, y + 1, this.skin.text());
        if (lines.size() == 1) {
            return y + 11;
        }
        final String rest = value.substring(Math.min(value.length(), lines.getFirst().getString().length())).strip();
        Texts.small(g, font, clip(font, rest, Texts.smallFits(w - keyW)), x + keyW, y + 1 + SMALL_LINE_H,
                this.skin.text());
        return y + 11 + SMALL_LINE_H;
    }

    private void card(final GuiGraphics g, final Font font, final int x, final int y, final int w, final int h,
                      final String program, final String body) {
        this.skin.panel(g, x, y, w, h);
        Draw.text(g, font, clip(font, label(program), w - 8), x + 4, y + 3, this.skin.text());
        int ty = y + 13;
        for (final FormattedText line : font.getSplitter().splitLines(body, Texts.smallFits(w - 8), Style.EMPTY)) {
            if (ty + SMALL_LINE_H > y + h) {
                break;
            }
            Texts.small(g, font, line.getString(), x + 4, ty, this.skin.dim());
            ty += SMALL_LINE_H;
        }
        this.doors.add(new Door(program, new int[]{x, y, w, h}));
    }

    /** The checkbox and the way out, which every shape puts along the bottom. */
    private void renderFooter(final GuiGraphics g, final Font font, final int x, final int y, final int w,
                              final int h) {
        final int by = y + h - ROW;
        this.startupBox = new int[]{x + PAD, by, 9, 9};
        this.skin.field(g, x + PAD, by, 9, 9, false);
        if (this.facts.showAtStartup()) {
            Draw.text(g, font, "x", x + PAD + 2, by, this.skin.accent());
        }
        Draw.text(g, font, GameText.resolve(WelcomeTexts.SHOW_AT_STARTUP), x + PAD + 13, by, this.skin.dim());
        this.closeButton = this.button(g, font, x + w - PAD - 46, by - 3, 46, GameText.resolve(WelcomeTexts.CLOSE));
    }

    /** A door to one of this machine's programs, under the name this desktop gives it. */
    private int door(final GuiGraphics g, final Font font, final int x, final int y, final int w,
                     final String program) {
        this.doors.add(new Door(program, this.button(g, font, x, y, w, label(program))));
        return y + ROW + 2;
    }

    private int[] button(final GuiGraphics g, final Font font, final int x, final int y, final int w,
                         final String label) {
        this.skin.button(g, font, x, y, w, ROW, clip(font, label, w - 6), false, false, false);
        return new int[]{x, y, w, ROW};
    }

    /** What this computer is made of, in one line, for the card that opens This PC. */
    private String hardwareLine() {
        return GameText.resolve(WelcomeTexts.HARDWARE.with(this.facts.cpuName(), this.facts.memoryMb(),
                this.facts.systemName(), this.facts.systemSlot()));
    }

    /** Where software comes from on this machine, which is not the same answer on every machine. */
    private String softwareLine() {
        return GameText.resolve(this.facts.mirrorAnswers()
                ? WelcomeTexts.MIRROR_ANSWERS.with(this.facts.mirrorHost()) : WelcomeTexts.NO_MIRROR.text());
    }

    /** What this computer is connected to, said plainly, including when the answer is nothing. */
    private String networkLine() {
        if (!this.facts.networked()) {
            return GameText.resolve(WelcomeTexts.NOT_CABLED);
        }
        return GameText.resolve((this.facts.mirrorAnswers() ? WelcomeTexts.CABLED_WITH_MIRROR : WelcomeTexts.CABLED)
                .with(this.facts.networkHost()));
    }

    /** The name this desktop gives that program, falling back to the id when it has none. */
    private static String label(final String program) {
        final String named = ActiveDesktop.programLabel(program);
        return named.isEmpty() ? program : named;
    }

    /** A label cut to the room it has, so a long name never runs out of its button. */
    private static String clip(final Font font, final String text, final int room) {
        if (font.width(text) <= room) {
            return text;
        }
        String cut = text;
        while (cut.length() > 1 && font.width(cut + "...") > room) {
            cut = cut.substring(0, cut.length() - 1);
        }
        return cut + "...";
    }

    private static boolean hit(final int[] rect, final double mouseX, final double mouseY) {
        return rect != null && mouseX >= rect[0] && mouseX < rect[0] + rect[2]
                && mouseY >= rect[1] && mouseY < rect[1] + rect[3];
    }

    /**
     * A way out of the welcome into a program that is really on this machine.
     *
     * @param program the program's id path, as the desktop knows it
     * @param box     where its door was drawn on the last frame
     */
    private record Door(String program, int[] box) {
    }
}
