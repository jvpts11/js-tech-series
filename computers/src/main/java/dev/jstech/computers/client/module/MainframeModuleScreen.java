/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.module;

import dev.jstech.computers.client.AbstractComputerScreen;
import dev.jstech.computers.client.assembly.AssemblyPainter;
import dev.jstech.computers.client.theme.MonitorFrameStyle;
import dev.jstech.computers.gui.layout.AssemblyGeometry.Box;
import dev.jstech.computers.gui.layout.ModuleWindowLayout;
import dev.jstech.computers.hardware.BayDriveSpec;
import dev.jstech.computers.mainframe.IoModuleBlockEntity;
import dev.jstech.computers.mainframe.MainframeModuleKind;
import dev.jstech.computers.mainframe.MainframeModuleStructure;
import dev.jstech.computers.mainframe.MainframeSide;
import dev.jstech.computers.mainframe.PartsModuleBlockEntity;
import dev.jstech.computers.mainframe.window.ModuleReadings;
import dev.jstech.computers.mainframe.window.ModuleReadings.Fact;
import dev.jstech.computers.mainframe.window.ModuleRow;
import dev.jstech.computers.mainframe.window.ModuleWindowTexts;
import dev.jstech.computers.menu.MainframeModuleMenu;
import dev.jstech.core.jstechseries.theme.client.JsTechTheme;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.IntSupplier;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.Nullable;

/**
 * The window of a Mainframe's module (computers/docs/design/computers.md), in its era's skin: the module as it is
 * inside, with its parts to put in and take out; what it does, at the right; the Mainframe's rows under both, each of
 * the others a press away; and at the foot the player's things beside what the module has to say.
 */
public final class MainframeModuleScreen extends AbstractComputerScreen<MainframeModuleMenu> {

    private final MainframeModuleKind kind;

    /* Each kind's short name on the row. */
    private static final Map<MainframeModuleKind, TextKey> ROW_NAMES = Map.of(
            MainframeModuleKind.IO, ModuleWindowTexts.ROW_IO,
            MainframeModuleKind.CONSOLE, ModuleWindowTexts.ROW_CONSOLE,
            MainframeModuleKind.STORAGE, ModuleWindowTexts.ROW_STORAGE,
            MainframeModuleKind.CARD_EXPANSION, ModuleWindowTexts.ROW_CARDS,
            MainframeModuleKind.POWER, ModuleWindowTexts.ROW_POWER,
            MainframeModuleKind.TAPE_LIBRARY, ModuleWindowTexts.ROW_TAPE,
            MainframeModuleKind.COOLING, ModuleWindowTexts.ROW_COOLING,
            MainframeModuleKind.MEMORY_EXPANSION, ModuleWindowTexts.ROW_MEMORY,
            MainframeModuleKind.BROUGHT, ModuleWindowTexts.ROW_OTHER);
    /* Each meaning's colour, read from the skin bound for the frame. */
    private static final Map<ModuleReadings.Tone, IntSupplier> INKS = Map.of(
            ModuleReadings.Tone.PLAIN, JsTechTheme::text, ModuleReadings.Tone.DIM, JsTechTheme::dim,
            ModuleReadings.Tone.ACCENT, JsTechTheme::accent, ModuleReadings.Tone.GREEN, JsTechTheme::green,
            ModuleReadings.Tone.AMBER, JsTechTheme::amber, ModuleReadings.Tone.RED, JsTechTheme::red);
    private static final int TITLE_X = 10;
    private static final int TITLE_Y = 10;
    private static final int NOTE_LINE = 9;
    private static final int TIP_WIDTH = 200;

    public MainframeModuleScreen(final MainframeModuleMenu menu, final Inventory inventory, final Component title) {
        super(menu, inventory, title);
        this.kind = menu.module().kind();
        this.imageWidth = ModuleWindowLayout.WIDTH;
        this.imageHeight = ModuleWindowLayout.height(this.kind);
        this.titleLabelX = OFF_SCREEN;
        this.inventoryLabelY = OFF_SCREEN;
    }

    /** The plain panel: a module's window is a machine's own, not a monitor's. */
    @Override
    public MonitorFrameStyle.Geometry frameBounds() {
        return new MonitorFrameStyle.Geometry(leftPos, topPos, imageWidth, imageHeight, topPos + imageHeight);
    }

    @Override
    public boolean mouseClicked(final double mouseX, final double mouseY, final int button) {
        final int pressed = button == 0 ? this.buttonAt(mouseX, mouseY) : 0;
        if (pressed != 0 && minecraft != null && minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, pressed);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    /** Its module's era, the house styles' as the era they stand in. */
    @Override
    protected Era screenEra() {
        return menu.module().style().era();
    }

    @Override
    protected void renderBg(final GuiGraphics g, final float partialTick, final int mouseX, final int mouseY) {
        final int x = leftPos;
        final int y = topPos;
        final ModuleReadings read = menu.readings();
        JsTechTheme.window(g, x, y, imageWidth, imageHeight);
        this.header(g, read, x, y);
        final double ticks = (minecraft != null && minecraft.level != null
                ? minecraft.level.getGameTime() % 1_000_000L : 0L) + partialTick;
        ModulePictures.draw(ModuleCanvas.of(g, font, x + ModuleWindowLayout.ART_X, y + ModuleWindowLayout.ART_Y, menu,
                ticks));
        this.facts(g, read, x, y);
        this.row(g, x, y, mouseX, mouseY);
        this.playersThings(g, x, y);
        this.note(g, read, x, y);
        for (final Press press : this.presses()) {
            this.button(g, press, x, y, mouseX, mouseY);
        }
    }

    @Override
    protected void renderLabels(final GuiGraphics g, final int mouseX, final int mouseY) {
        // Drawn once the parts are: the shade over a module docked on nothing, or over cards under their cover.
        final boolean covered = menu.module() instanceof PartsModuleBlockEntity parts && parts.coverOn();
        if (menu.row().loose() && !menu.readings().facts().isEmpty() || covered) {
            final int shade = ModuleInk.shared().loose();
            g.fill(RenderType.guiOverlay(), ModuleWindowLayout.ART_X + 2, ModuleWindowLayout.ART_Y + 2,
                    ModuleWindowLayout.ART_X + ModuleWindowLayout.ART_W - 2,
                    ModuleWindowLayout.ART_Y + ModuleWindowLayout.artH(this.kind) - 2, shade);
        }
    }

    /* A place of the row says which module stands there, and the Mainframe that it opens. */
    @Override
    protected void renderTooltip(final GuiGraphics g, final int mouseX, final int mouseY) {
        final TextKey tip = this.tipAt(mouseX, mouseY);
        if (tip != null && menu.getCarried().isEmpty()) {
            g.renderTooltip(font, font.split(GameText.component(tip), TIP_WIDTH), mouseX, mouseY);
            return;
        }
        super.renderTooltip(g, mouseX, mouseY);
    }

    private void header(final GuiGraphics g, final ModuleReadings read, final int x, final int y) {
        JsTechTheme.headerBar(g, x + ModuleWindowLayout.HEADER_X, y + ModuleWindowLayout.HEADER_Y,
                ModuleWindowLayout.HEADER_W);
        JsTechTheme.text(g, font, GameText.resolve(ModuleWindowTexts.TITLE.with(this.kind.label().text()))
                .toUpperCase(Locale.ROOT), x + TITLE_X, y + TITLE_Y, JsTechTheme.accent());
        final String state = GameText.resolve(read.state());
        if (!state.isEmpty()) {
            final int left = x + imageWidth - TITLE_X - font.width(state);
            final int ink = ink(read.tone());
            JsTechTheme.text(g, font, state, left, y + TITLE_Y, ink);
            AssemblyPainter.drawLamp(g, left - 7, y + TITLE_Y + 2, ink, true);
        }
    }

    private void facts(final GuiGraphics g, final ModuleReadings read, final int x, final int y) {
        final boolean tape = this.kind == MainframeModuleKind.TAPE_LIBRARY;
        final int top = ModuleWindowLayout.ART_Y + (tape ? ModuleWindowLayout.TAPE_FACTS_Y : 0);
        final int most = tape ? ModuleWindowLayout.TAPE_FACTS : ModuleWindowLayout.FACTS;
        for (int i = 0; i < Math.min(most, read.facts().size()); i++) {
            final Fact fact = read.facts().get(i);
            AssemblyPainter.drawReadout(g, font, x, y, new Box(ModuleWindowLayout.FACT_X,
                    top + i * ModuleWindowLayout.FACT_PITCH, ModuleWindowLayout.FACT_W, ModuleWindowLayout.FACT_H),
                    GameText.resolve(fact.name()), GameText.resolve(fact.value()), ink(fact.tone()));
        }
    }

    /* The Mainframe in the middle, and the four each side of it takes; one past them, when this is it. */
    private void row(final GuiGraphics g, final int x, final int y, final int mouseX, final int mouseY) {
        final int top = y + ModuleWindowLayout.rowY(this.kind);
        JsTechTheme.panel(g, x + ModuleWindowLayout.ROW_X, top, ModuleWindowLayout.ROW_W, ModuleWindowLayout.ROW_H);
        final ModuleRow row = menu.row();
        final Box mainframe = this.mainframeBox();
        final int left = x + mainframe.x();
        final boolean at = row.atAMainframe();
        final boolean over = at && this.over(mouseX, mouseY, mainframe);
        g.fill(left, y + mainframe.y(), left + mainframe.w(), y + mainframe.y() + mainframe.h(),
                at ? over ? JsTechTheme.hover() : JsTechTheme.tabOn() : JsTechTheme.screen());
        AssemblyPainter.frame(g, left, y + mainframe.y(), left + mainframe.w(), y + mainframe.y() + mainframe.h(),
                at ? JsTechTheme.accent() : this.faint());
        JsTechTheme.textCenter(g, font, GameText.resolve(ModuleWindowTexts.ROW_MAINFRAME), left + mainframe.w() / 2,
                y + mainframe.y() + 4, at ? JsTechTheme.accent() : JsTechTheme.dim());
        for (final MainframeSide side : MainframeSide.values()) {
            for (int place = 1; place <= MainframeModuleStructure.MOST_A_SIDE + 1; place++) {
                this.place(g, row, side, place, x, y, mouseX, mouseY);
            }
        }
    }

    private void place(final GuiGraphics g, final ModuleRow row, final MainframeSide side, final int place,
                       final int x, final int y, final int mouseX, final int mouseY) {
        final boolean here = row.isHere(side, place);
        if (place > MainframeModuleStructure.MOST_A_SIDE && !here) {
            return;
        }
        final MainframeModuleKind there = here ? this.kind : row.kindAt(side, place);
        final Box box = this.placeBox(side, place);
        final int left = x + box.x();
        final int top = y + box.y();
        if (there == null) {
            AssemblyPainter.frame(g, left, top, left + box.w(), top + box.h(), this.faint());
            return;
        }
        final int line = here ? row.loose() ? JsTechTheme.amber() : JsTechTheme.accent() : JsTechTheme.line();
        g.fill(left, top, left + box.w(), top + box.h(), !here && this.over(mouseX, mouseY, box) ? JsTechTheme.hover()
                : AssemblyPainter.mix(line, JsTechTheme.screen(), 0.72f));
        AssemblyPainter.frame(g, left, top, left + box.w(), top + box.h(), line);
        JsTechTheme.textSCenter(g, font, GameText.resolve(ROW_NAMES.get(there)), left + box.w() / 2, top + 6,
                here ? line : JsTechTheme.dim());
    }

    private void playersThings(final GuiGraphics g, final int x, final int y) {
        final int top = y + ModuleWindowLayout.inventoryY(this.kind) - 1;
        for (int line = 0; line < 4; line++) {
            for (int col = 0; col < 9; col++) {
                JsTechTheme.slot(g, x + ModuleWindowLayout.INVENTORY_X - 1 + col * 18,
                        top + (line == 3 ? 58 : line * 18));
            }
        }
    }

    private void note(final GuiGraphics g, final ModuleReadings read, final int x, final int y) {
        final int left = x + ModuleWindowLayout.NOTE_X;
        final int top = y + ModuleWindowLayout.noteY(this.kind);
        JsTechTheme.panel(g, left, top, ModuleWindowLayout.NOTE_W, ModuleWindowLayout.NOTE_H);
        final String title = GameText.resolve(read.title());
        final int room = ModuleWindowLayout.NOTE_BUTTON_W;
        if (font.width(title) <= room) {
            JsTechTheme.text(g, font, title, left + 5, top + 5, ink(read.noted()));
        } else {
            JsTechTheme.textS(g, font, title, left + 5, top + 6, ink(read.noted()));
        }
        int line = top + 19;
        for (final FormattedText words : font.getSplitter().splitLines(GameText.resolve(read.note()),
                (int) (room / JsTechTheme.small()), Style.EMPTY)) {
            JsTechTheme.textS(g, font, words.getString(), left + 5, line, JsTechTheme.text());
            line += NOTE_LINE;
        }
    }

    private void button(final GuiGraphics g, final Press press, final int x, final int y, final int mouseX,
                        final int mouseY) {
        final Box box = press.box();
        JsTechTheme.button(g, x + box.x(), y + box.y(), box.w(), box.h(),
                press.open() && this.over(mouseX, mouseY, box));
        JsTechTheme.textSCenter(g, font, GameText.resolve(press.words()), x + box.x() + box.w() / 2, y + box.y() + 4,
                press.open() ? press.first() ? JsTechTheme.accent() : JsTechTheme.text() : JsTechTheme.dim());
    }

    /* The buttons with words the window has now: the cover's, the first tray's and the start's, or the controls'. */
    private List<Press> presses() {
        final List<Press> out = new ArrayList<>();
        final Box foot = new Box(ModuleWindowLayout.NOTE_X + 5, ModuleWindowLayout.noteY(this.kind)
                + ModuleWindowLayout.NOTE_H - ModuleWindowLayout.BUTTON_H - 5, ModuleWindowLayout.NOTE_BUTTON_W,
                ModuleWindowLayout.BUTTON_H);
        if (this.kind == MainframeModuleKind.COOLING) {
            out.add(new Press(MainframeModuleMenu.BUTTON_CONTROLS, foot, ModuleWindowTexts.CONTROLS, true, false));
        }
        if (menu.module() instanceof PartsModuleBlockEntity parts && this.kind == MainframeModuleKind.CARD_EXPANSION) {
            out.add(new Press(MainframeModuleMenu.BUTTON_COVER, foot, parts.coverOn() ? ModuleWindowTexts.TAKE_COVER_OFF
                    : ModuleWindowTexts.PUT_COVER_ON, true, true));
        }
        if (menu.module() instanceof IoModuleBlockEntity front) {
            final int y = ModuleWindowLayout.ART_Y + ModuleWindowLayout.TRAY_BUTTON_Y;
            final int x = ModuleWindowLayout.ART_X + ModuleWindowLayout.TRAY_BUTTON_X;
            final BayDriveSpec.Kind drive = front.kind(0);
            if (drive != null && drive.reads() != null) {
                out.add(new Press(MainframeModuleMenu.BUTTON_TRAY, new Box(x, y, ModuleWindowLayout.TRAY_BUTTON_W,
                        ModuleWindowLayout.BUTTON_H), front.tray(0).isOpen() ? ModuleWindowTexts.CLOSE_TRAY
                        : ModuleWindowTexts.OPEN_TRAY, !front.reading(0), true));
            }
            final ModuleReadings read = menu.readings();
            out.add(new Press(MainframeModuleMenu.BUTTON_BOOT, new Box(x + ModuleWindowLayout.TRAY_BUTTON_PITCH, y,
                    ModuleWindowLayout.TRAY_BUTTON_W, ModuleWindowLayout.BUTTON_H), ModuleWindowTexts.BOOT_FROM_IT,
                    !read.figures().isEmpty() && read.figure(0) >= 0 && !menu.row().loose(), false));
        }
        return out;
    }

    /* The menu's button under the mouse, or 0 for none. */
    private int buttonAt(final double mouseX, final double mouseY) {
        for (final Press press : this.presses()) {
            if (press.open() && this.over(mouseX, mouseY, press.box())) {
                return press.id();
            }
        }
        if (menu.module() instanceof IoModuleBlockEntity front) {
            for (int bay = 0; bay < IoModuleBlockEntity.BAYS; bay++) {
                final Box eject = IoPicture.eject(bay);
                if (front.kind(bay) != null && front.kind(bay).reads() != null && this.over(mouseX, mouseY,
                        new Box(ModuleWindowLayout.ART_X + eject.x(), ModuleWindowLayout.ART_Y + eject.y(), eject.w(),
                                eject.h()))) {
                    return MainframeModuleMenu.BUTTON_TRAY + bay;
                }
            }
        }
        if (menu.row().atAMainframe() && this.over(mouseX, mouseY, this.mainframeBox())) {
            return MainframeModuleMenu.BUTTON_MAINFRAME;
        }
        for (final MainframeSide side : MainframeSide.values()) {
            for (int place = 1; place <= MainframeModuleStructure.MOST_A_SIDE; place++) {
                if (menu.row().kindAt(side, place) != null && !menu.row().isHere(side, place)
                        && this.over(mouseX, mouseY, this.placeBox(side, place))) {
                    return (side == MainframeSide.LEFT ? MainframeModuleMenu.BUTTON_LEFT
                            : MainframeModuleMenu.BUTTON_RIGHT) + place;
                }
            }
        }
        return 0;
    }

    @Nullable
    private TextKey tipAt(final int mouseX, final int mouseY) {
        for (final MainframeSide side : MainframeSide.values()) {
            for (int place = 1; place <= MainframeModuleStructure.MOST_A_SIDE; place++) {
                final MainframeModuleKind there = menu.row().kindAt(side, place);
                if (there != null && this.over(mouseX, mouseY, this.placeBox(side, place))) {
                    return there.label();
                }
            }
        }
        return menu.row().atAMainframe() && this.over(mouseX, mouseY, this.mainframeBox())
                ? ModuleWindowTexts.OPEN_MAINFRAME : null;
    }

    private Box mainframeBox() {
        return new Box(ModuleWindowLayout.ROW_X + (ModuleWindowLayout.ROW_W - ModuleWindowLayout.MAINFRAME_W) / 2,
                ModuleWindowLayout.rowY(this.kind) + 4, ModuleWindowLayout.MAINFRAME_W, ModuleWindowLayout.PLACE_H);
    }

    private Box placeBox(final MainframeSide side, final int place) {
        return new Box(ModuleWindowLayout.placeX(side == MainframeSide.LEFT, place),
                ModuleWindowLayout.rowY(this.kind) + 4, ModuleWindowLayout.PLACE_W, ModuleWindowLayout.PLACE_H);
    }

    private int faint() {
        return AssemblyPainter.mix(JsTechTheme.line(), JsTechTheme.screen(), 0.6f);
    }

    private boolean over(final double mouseX, final double mouseY, final Box box) {
        return hover((int) Math.floor(mouseX), (int) Math.floor(mouseY), box.x(), box.y(), box.w(), box.h());
    }

    private static int ink(final ModuleReadings.Tone tone) {
        return INKS.get(tone).getAsInt();
    }

    /* A button with words on it: the menu's id for it, where it is, whether it answers now, and whether it leads. */
    private record Press(int id, Box box, TextKey words, boolean open, boolean first) {
    }
}
