/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.chain.machine.MaskWriting;
import dev.jstech.computers.chain.machine.MouldCutting;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.lithography.FilmPrinting;
import dev.jstech.computers.lithography.LithographyLook;
import dev.jstech.computers.lithography.ModelCasting;
import dev.jstech.computers.operation.payload.lithography.LithographyModelsPayload;
import dev.jstech.computers.operation.payload.lithography.LithographyPayloads;
import dev.jstech.computers.operation.payload.lithography.LithographyRequestPayload;
import dev.jstech.computers.operation.payload.lithography.LithographyStatePayload;
import dev.jstech.core.client.gui.component.Button;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.ListView;
import dev.jstech.core.client.gui.component.MenuBar;
import dev.jstech.core.client.gui.component.Panel;
import dev.jstech.core.client.gui.component.TabStrip;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.format.UnitFormatter;
import dev.jstech.core.guide.TextTable;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/**
 * The lithography program's window on the desktop systems (computers/docs/design/survival.md, "Masks"): the station
 * linked to its computer on the left, with what it is doing, its liquids and gases, what its computer holds for it and
 * what stands in its mask slot; on the right the masks it writes for this computer, a tab a kind of chip, and Write
 * Mask, which has it write the one picked on the Mask Blank in its slot; the writing's progress in the status bar. A
 * station's last tab is Models: the network's model files, and Write mask set, which writes a trained model's weights
 * as a Tallas die's masks on an Exa station (computers/docs/design/ai.md).
 */
@PaletteHolder
public final class LithographyApp implements IDesktopApp {

    private final IHostAddress host;
    private final Panel root = new Panel();
    private final MenuBar menuBar = new MenuBar(MENU_ITEM_W, MenuBar.HEIGHT + 2);
    private final TabStrip tabs;
    private final ListView<LithographyLook.Pick> list;
    private final Button write;
    private OsSkin skin = OsSkin.fallback();
    private @Nullable LithographyStatePayload state;
    private int station;
    private int tab;
    private @Nullable ResourceLocation picked;
    private long lastRequestMillis;
    /* The Models tab: the network's model files, and whether the station looked at casts a Tallas die's masks. */
    private List<LithographyModelsPayload.Row> models = List.of();
    private boolean casts;

    private static final int MENU_ITEM_W = 92;
    /* The window and where things stand in it, as the approved mock lays them out. */
    private static final int WIDTH = 490;
    private static final int HEIGHT = 250;
    private static final int PAD = 7;
    private static final int GROUP_W = 184;
    private static final int GROUP_TOP = 24;
    private static final int ROW_TOP = 11;
    private static final int ROW_PITCH = 16;
    private static final int LABEL_X = 8;
    private static final int VALUE_X = 79;
    private static final int MASKS_X = 200;
    private static final int TAB_H = 13;
    private static final int LIST_INSET = 7;
    private static final int LIST_TOP = 8;
    private static final int ROW_H = 14;
    private static final int BUTTON_W = 72;
    private static final int BUTTON_H = 15;
    private static final int BUTTON_FOOT = 21;
    private static final int STATUS_H = 16;
    private static final int BAR_W = 146;
    private static final long REFRESH_MILLIS = 1000L;
    private static final double PERMILLE = 1000.0;
    /* The Models tab's list name, and the room its note and its die's line take under the list. */
    private static final String MODELS = "models";
    private static final int NOTES_H = 46;
    private static final int NOTE_PITCH = 10;
    /* Where a model's parameters and whether a die takes it stand in its row, as shares of the row. */
    private static final double PARAMS_AT = 0.56;
    private static final double STATE_AT = 0.72;
    /** The colours of a model a die takes and of one it does not. */
    private static final Palette<Fit> FIT = Palettes.declare(JsComputers.MODID, "app/lithography_models",
            new Fit(0xFF1E7A1E, 0xFFA01E1E));

    private static final ProgramWindows<LithographyApp> WINDOWS = new ProgramWindows<>();

    /** The program on the computer at {@code host}. */
    public LithographyApp(final IHostAddress host) {
        this.host = host;
        this.menuBar.add(GameText.resolve(LithographyTexts.MENU_FILE), this::fileMenu)
                .add(GameText.resolve(LithographyTexts.MENU_STATION), this::stationMenu)
                .add(GameText.resolve(LithographyTexts.MENU_HELP), this::helpMenu);
        this.tabs = root.add(new TabStrip(this::tabLabels).fitToLabels(PAD * 2).setOnSelect(index -> {
            tab = index;
            picked = null;
            lookOver();
        }));
        this.list = root.add(new ListView<>(this::shownPicks, ROW_H, this::renderPick)
                .setOnClick((index, button, mx, my) -> pick(index)));
        // Write Mask for a station, Cut Mould for an Injection Moulder, as the machine shown is; on Models, its set.
        this.write = root.add(new Button(() -> modelsShown() ? GameText.resolve(LithographyTexts.WRITE_MASK_SET)
                : GameText.resolve(LithoWords.button(state == null ? LithographyLook.NONE : state.look())),
                this::writeMask));
        request(LithographyRequestPayload.LOOK, null);
    }

    /** Routes the computer's answer to the window that asked: the machine in it is the one it shows. */
    public static void accept(final LithographyStatePayload payload) {
        final LithographyApp window = WINDOWS.asker(payload.hostPos());
        if (window != null) {
            window.state = payload;
            window.station = payload.look().shown();
        }
    }

    /** Hands the Models tab's list to the windows of that computer. */
    public static void acceptModels(final LithographyModelsPayload payload) {
        WINDOWS.each(payload.hostPos(), window -> {
            window.models = payload.models();
            window.casts = payload.casts();
        });
    }

    @Override
    public void onRestored() {
        request(LithographyRequestPayload.LOOK, null);
    }

    @Override
    public void shares(final SharedFields fields) {
        fields.number("station", () -> this.station, told -> this.station = told)
                .component("tab", this.tabs)
                .text("mask", () -> this.picked == null ? "" : this.picked.toString(),
                        told -> this.picked = told.isEmpty() ? null : ResourceLocation.tryParse(told))
                .panel("page", this.root);
    }

    @Override
    public void onClosed() {
        WINDOWS.closed(host, this);
    }

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
    }

    @Override
    public String title() {
        return GameText.resolve(LithographyTexts.TITLE);
    }

    @Override
    public int defaultWidth() {
        return WIDTH;
    }

    @Override
    public int defaultHeight() {
        return HEIGHT;
    }

    @Override
    public int minWidth() {
        return WIDTH;
    }

    @Override
    public int minHeight() {
        return HEIGHT;
    }

    @Override
    public boolean waiting() {
        return state == null;
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mouseX, final int mouseY, final float partialTick) {
        if (FaceReach.due(host, lastRequestMillis, Util.getMillis(), REFRESH_MILLIS)) {
            request(LithographyRequestPayload.LOOK, null);
        }
        g.fill(x, y, x + width, y + height, skin.windowBg());
        final UiContext ui = new UiContext(skin, font, mouseX, mouseY, partialTick);
        final LithographyLook look = state == null ? LithographyLook.NONE : state.look();
        final boolean any = look.stations() > 0;
        tabs.setVisible(any);
        list.setVisible(any);
        write.setVisible(any);
        if (any) {
            renderStation(g, font, look, x, y, height);
            final int paneBottom = y + height - STATUS_H - PAD - 4;
            skin.panel(g, x + MASKS_X, y + GROUP_TOP + TAB_H, width - MASKS_X - PAD, paneBottom - (y + GROUP_TOP
                    + TAB_H));
            layoutMasks(look, x, y, width, paneBottom);
            if (modelsShown()) {
                renderModelNotes(g, font, x + MASKS_X + LIST_INSET, paneBottom - BUTTON_FOOT - 6 - NOTES_H,
                        width - MASKS_X - PAD - LIST_INSET * 2);
            } else {
                Draw.text(g, font, GameText.resolve(LithoWords.neverUsedUp(look, shownKind())),
                        x + MASKS_X + LIST_INSET, paneBottom - BUTTON_FOOT + 4, skin.dim());
            }
        } else if (state != null) {
            final String none = GameText.resolve(LithographyTexts.NO_STATION);
            Draw.text(g, font, none, x + (width - font.width(none)) / 2, y + height / 2 - ROW_PITCH, skin.text());
            final String hint = Texts.clip(font, GameText.resolve(LithographyTexts.NO_STATION_HINT), width - PAD * 2);
            Draw.text(g, font, hint, x + (width - font.width(hint)) / 2, y + height / 2, skin.dim());
        }
        root.render(g, ui);
        renderStatus(g, font, look, x, y + height - STATUS_H, width);
        menuBar.setBounds(x, y, width, MenuBar.HEIGHT + 2);
        menuBar.setWindow(x, y, width, height);
        menuBar.render(g, ui);
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        if (menuBar.isOpen() || menuBar.titleAt(mouseX, mouseY) >= 0) {
            menuBar.mouseClicked(mouseX, mouseY, button);
            return;
        }
        if (button == 0) {
            root.mouseClicked(mouseX, mouseY, button);
        }
    }

    @Override
    public void mouseReleased(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        root.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        return menuBar.isOpen() ? menuBar.keyPressed(key, scanCode, modifiers) : root.keyPressed(key, scanCode,
                modifiers);
    }

    // what the client tests read and click

    /** What the window shows, or nothing until the computer has answered. */
    public @Nullable LithographyLook look() {
        return state == null ? null : state.look();
    }

    /** What came of what it asked last: a refusal and why, or nothing. */
    public String said() {
        return state == null ? "" : GameText.resolve(state.said());
    }

    /** Shows the list of {@code kind}, its first mask picked. */
    public void showKind(final MaskWriting.Kind kind) {
        showList(kind.serializedName());
    }

    /** Shows the moulder's list of {@code kind}, its first mould picked. */
    public void showKind(final MouldCutting.Kind kind) {
        showList(kind.serializedName());
    }

    /** Shows the printer's list of {@code kind}, its first film picked. */
    public void showKind(final FilmPrinting.Kind kind) {
        showList(kind.serializedName());
    }

    /** Picks the mask the program calls {@code name} in the list shown, if it is there. */
    public void pickNamed(final String name) {
        final List<LithographyLook.Pick> shown = shownPicks();
        for (int i = 0; i < shown.size(); i++) {
            if (GameText.resolve(shown.get(i).name()).equals(name)) {
                pick(i);
            }
        }
    }

    /** Presses Write Mask, or on the Models tab Write mask set. */
    public void writeMask() {
        final LithographyLook.Pick pick = currentPick();
        if (pick != null) {
            request(modelsShown() ? LithographyRequestPayload.CAST : LithographyRequestPayload.WRITE, pick.mask());
        }
    }

    /** The model files the Models tab lists. */
    public List<LithographyModelsPayload.Row> models() {
        return models;
    }

    /** Shows the Models tab, its first model picked. */
    public void showModels() {
        showList(MODELS);
    }

    /* Shows the list named {@code kind}, its first pick picked, when the window has one. */
    private void showList(final String kind) {
        final int at = kinds().indexOf(kind);
        if (at >= 0) {
            tab = at;
            tabs.setSelected(at);
            picked = null;
            lookOver();
        }
    }

    /* As the Models tab opens, its network's disks are looked over: a model copied there by hand is on no list yet. */
    private void lookOver() {
        // Only for the player at its screen: a monitor's face in the world shows what the network knows already.
        if (modelsShown() && !OffscreenDesktop.drawingFace()) {
            request(LithographyRequestPayload.LOOK_OVER, null);
        }
    }

    private void request(final int action, @Nullable final ResourceLocation mask) {
        lastRequestMillis = Util.getMillis();
        WINDOWS.ask(host, this, new LithographyRequestPayload(host, action, station,
                mask == null ? ResourceLocation.withDefaultNamespace("air") : mask));
    }

    /* The station's rows down the left, in its group: what it is, what it does, what it holds. */
    private void renderStation(final GuiGraphics g, final Font font, final LithographyLook look, final int x,
                               final int y, final int height) {
        final int gx = x + PAD;
        final int gy = y + GROUP_TOP;
        skin.panel(g, gx, gy, GROUP_W, height - STATUS_H - PAD - 4 - GROUP_TOP);
        final String group = GameText.resolve(LithographyTexts.GROUP_STATION);
        g.fill(gx + 6, gy - 4, gx + 10 + font.width(group), gy + 5, skin.windowBg());
        Draw.text(g, font, group, gx + 8, gy - 4, skin.accent());
        final List<String[]> rows = new ArrayList<>();
        rows.add(row(LithographyTexts.ROW_STATION, look.station()));
        rows.add(new String[] {GameText.resolve(LithographyTexts.ROW_LINKED),
            GameText.resolve(LithoWords.linked(look))});
        rows.add(row(LithographyTexts.ROW_STATUS, look.status()));
        rows.add(row(LithoWords.wafer(look), look.wafer()));
        if (look.exposing()) {
            rows.add(new String[] {GameText.resolve(LithoWords.work(look)), String.format(Locale.ROOT,
                "%d%%  %s", look.workPermille() / 10, GameText.resolve(LithographyTexts.SECONDS.with(
                look.workSeconds())))});
        }
        for (final LithographyLook.Supply supply : look.supplies()) {
            rows.add(new String[] {GameText.resolve(supply.name()), GameText.resolve(LithographyTexts.MILLIBUCKETS
                .with(String.format(Locale.ROOT, "%,d", supply.amount())))});
        }
        // A printer runs no process on its computer and has no tool slot: its tray is its row.
        if (!look.printer()) {
            rows.add(new String[] {GameText.resolve(LithoWords.process(look)), GameText.resolve(look.lithoMb() > 0
                ? LithographyTexts.HELD.with(look.lithoMb()) : LithographyTexts.NOT_RUNNING.text())});
            rows.add(row(LithoWords.slot(look), look.slot()));
        }
        for (int i = 0; i < rows.size(); i++) {
            final int ry = gy + ROW_TOP + i * ROW_PITCH;
            Draw.text(g, font, Texts.clip(font, rows.get(i)[0], VALUE_X - LABEL_X - 2), gx + LABEL_X, ry,
                    skin.dim());
            Draw.text(g, font, Texts.clip(font, rows.get(i)[1], GROUP_W - VALUE_X - 4), gx + VALUE_X, ry,
                    skin.text());
        }
    }

    /*
     * The masks on the right: the kinds as tabs over their pane, the list of the one shown in it, Write Mask at its
     * foot; {@code bottom} is the pane's.
     */
    private void layoutMasks(final LithographyLook look, final int x, final int y, final int width, final int bottom) {
        final int mx = x + MASKS_X;
        final int mw = width - MASKS_X - PAD;
        final int top = y + GROUP_TOP;
        if (tab >= kinds().size()) {
            tab = 0;
        }
        tabs.setSelected(tab);
        tabs.setBounds(mx, top, mw, TAB_H);
        final int listTop = top + TAB_H + LIST_TOP;
        final int notes = modelsShown() ? NOTES_H : 0;
        list.setBounds(mx + LIST_INSET, listTop, mw - LIST_INSET * 2, bottom - BUTTON_FOOT - 6 - notes - listTop);
        final List<LithographyLook.Pick> shown = shownPicks();
        if (currentPick() == null && !shown.isEmpty()) {
            picked = shown.getFirst().mask();
        }
        list.setSelected(indexOfPicked(shown));
        write.setBounds(mx + mw - LIST_INSET - BUTTON_W, bottom - BUTTON_FOOT, BUTTON_W, BUTTON_H);
        // A model is cast only on an Exa station, and only one a die takes.
        final LithographyModelsPayload.Row model = pickedModel();
        write.setEnabled(!look.writes() && (!modelsShown() || casts && model != null
                && model.state() == LithographyModelsPayload.Row.FITS));
    }

    /* Under the Models tab's list: what casting does, and the picked model's die and its mask set. */
    private void renderModelNotes(final GuiGraphics g, final Font font, final int x, final int y, final int w) {
        int line = y;
        if (models.isEmpty()) {
            for (final String part : TextTable.wrap(GameText.resolve(LithographyTexts.NO_MODELS), w, font::width)) {
                Draw.text(g, font, part, x, line, skin.dim());
                line += NOTE_PITCH;
            }
            return;
        }
        for (final String part : TextTable.wrap(GameText.resolve(LithographyTexts.CAST_NOTE), w, font::width)) {
            Draw.text(g, font, part, x, line, skin.dim());
            line += NOTE_PITCH;
        }
        final LithographyModelsPayload.Row model = pickedModel();
        if (model != null) {
            Draw.text(g, font, Texts.clip(font, GameText.resolve(LithographyTexts.DIE_LINE.with(model.dieMm2(),
                    model.layers())), w), x, line + 2, skin.text());
        }
    }

    /* The model picked on the Models tab, or none. */
    private LithographyModelsPayload.@Nullable Row pickedModel() {
        if (!modelsShown()) {
            return null;
        }
        final int at = indexOfPicked(shownPicks());
        return at < 0 || at >= models.size() ? null : models.get(at);
    }

    /* Whether the Models tab is the one shown. */
    private boolean modelsShown() {
        return MODELS.equals(shownKind());
    }

    /* The status bar: what was refused, the writing and how far it is, or what Write Mask would do. */
    private void renderStatus(final GuiGraphics g, final Font font, final LithographyLook look, final int x,
                              final int y, final int width) {
        skin.statusBar(g, x, y, width, STATUS_H);
        final String said = said();
        final String line;
        if (!said.isEmpty()) {
            line = said;
        } else if (look.stations() == 0) {
            line = "";
        } else if (modelsShown() && !look.writes()) {
            line = GameText.resolve(casts ? LithographyTexts.CAST_HINT : ModelCasting.NEEDS_EXA);
        } else if (look.writes()) {
            line = GameText.resolve(LithoWords.making(look).with(look.writing()));
            skin.progress(g, x + width - BAR_W - PAD, y + 2, BAR_W, STATUS_H - 4,
                    look.writingPermille() / PERMILLE);
        } else if (look.blank()) {
            final LithographyLook.Pick pick = currentPick();
            line = pick == null ? "" : GameText.resolve(LithoWords.blankHint(look).with(pick.name()));
        } else if (look.masked()) {
            line = GameText.resolve(LithoWords.toolHint(look).with(look.slot()));
        } else {
            line = GameText.resolve(LithoWords.emptyHint(look));
        }
        final int room = width - PAD * 2 - (look.writes() ? BAR_W + PAD : 0);
        Draw.text(g, font, Texts.clip(font, line, room), x + PAD, y + 4, skin.text());
    }

    private void renderPick(final GuiGraphics g, final UiContext ctx, final LithographyLook.Pick pick,
                            final int index, final int x, final int y, final int w, final int h,
                            final boolean hovered, final boolean selected) {
        ctx.skin().listRow(g, x, y, w, h, hovered, selected);
        if (MODELS.equals(pick.kind()) && index < models.size()) {
            // A model's row: its file, its parameters, and whether a Tallas die takes it.
            final LithographyModelsPayload.Row model = models.get(index);
            final int paramsX = x + (int) (w * PARAMS_AT);
            final int stateX = x + (int) (w * STATE_AT);
            Draw.text(g, ctx.font(), Texts.clip(ctx.font(), model.name(), paramsX - x - 8), x + 4, y + 2,
                    skin.listRowText(selected));
            Draw.text(g, ctx.font(), UnitFormatter.forCurrentLocale().compact(model.parameters()), paramsX, y + 2,
                    skin.listRowText(selected));
            final boolean fits = model.state() == LithographyModelsPayload.Row.FITS;
            final TextKey said = fits ? LithographyTexts.FITS : model.state() == LithographyModelsPayload.Row.TOO_BIG
                    ? LithographyTexts.TOO_BIG : LithographyTexts.UNTRAINED;
            Draw.text(g, ctx.font(), Texts.clip(ctx.font(), GameText.resolve(said), x + w - stateX - 4), stateX,
                    y + 2, selected ? skin.listRowText(true) : fits ? FIT.get().fits() : FIT.get().refused());
            return;
        }
        Draw.text(g, ctx.font(), Texts.clip(ctx.font(), GameText.resolve(pick.name()), w - 8), x + 4, y + 2,
                skin.listRowText(selected));
    }

    private void pick(final int index) {
        final List<LithographyLook.Pick> shown = shownPicks();
        if (index >= 0 && index < shown.size()) {
            picked = shown.get(index).mask();
        }
    }

    private @Nullable LithographyLook.Pick currentPick() {
        final List<LithographyLook.Pick> shown = shownPicks();
        final int at = indexOfPicked(shown);
        return at < 0 ? null : shown.get(at);
    }

    private int indexOfPicked(final List<LithographyLook.Pick> shown) {
        for (int i = 0; i < shown.size(); i++) {
            if (shown.get(i).mask().equals(picked)) {
                return i;
            }
        }
        return -1;
    }

    /* The masks of the kind shown; on the Models tab, the models, each asked for by its place. */
    private List<LithographyLook.Pick> shownPicks() {
        final List<String> kinds = kinds();
        if (state == null || kinds.isEmpty()) {
            return List.of();
        }
        final String kind = kinds.get(Math.min(tab, kinds.size() - 1));
        if (MODELS.equals(kind)) {
            final List<LithographyLook.Pick> out = new ArrayList<>();
            for (int i = 0; i < models.size(); i++) {
                out.add(new LithographyLook.Pick(MODELS, LithographyPayloads.modelId(i),
                        Text.literal(models.get(i).name())));
            }
            return out;
        }
        return state.look().picks().stream().filter(pick -> pick.kind().equals(kind)).toList();
    }

    /* The kind whose list is shown, or none before the computer has answered. */
    private String shownKind() {
        final List<String> kinds = kinds();
        return kinds.isEmpty() ? "" : kinds.get(Math.min(tab, kinds.size() - 1));
    }

    /*
     * The kinds the station writes masks of, in the order of the program's lists, as the picks come; a station's last
     * tab is Models, the model files a Tallas die's masks are written from.
     */
    private List<String> kinds() {
        if (state == null) {
            return List.of();
        }
        final List<String> out = new ArrayList<>(state.look().picks().stream().map(LithographyLook.Pick::kind)
                .distinct().toList());
        if (state.look().machine() == LithographyLook.MachineKind.STATION && state.look().stations() > 0) {
            out.add(MODELS);
        }
        return out;
    }

    private List<String> tabLabels() {
        final List<String> out = new ArrayList<>();
        for (final String kind : kinds()) {
            out.add(GameText.resolve(MODELS.equals(kind) ? LithographyTexts.MODELS_TAB.text() : LithoWords.kind(kind)));
        }
        return out;
    }

    private List<ContextMenu.Item> fileMenu() {
        return List.of(new ContextMenu.Item(GameText.resolve(LithographyTexts.EXIT), true,
                () -> ActiveDesktop.closeWindowFor(this)));
    }

    private List<ContextMenu.Item> stationMenu() {
        final int stations = state == null ? 0 : state.look().stations();
        final List<ContextMenu.Item> out = new ArrayList<>();
        for (int i = 0; i < stations; i++) {
            final int which = i;
            out.add(new ContextMenu.Item(GameText.resolve(LithographyTexts.STATION_N.with(i + 1)), true, () -> {
                station = which;
                picked = null;
                request(LithographyRequestPayload.LOOK, null);
            }));
        }
        return out;
    }

    private List<ContextMenu.Item> helpMenu() {
        return List.of(new ContextMenu.Item(GameText.resolve(LithographyTexts.ABOUT), false, () -> { }));
    }

    private static String[] row(final TextKey label, final Text value) {
        return new String[] {GameText.resolve(label), GameText.resolve(value)};
    }

    /* The Models tab's colours: a model a die takes, and one it does not. */
    private record Fit(int fits, int refused) {
    }
}
