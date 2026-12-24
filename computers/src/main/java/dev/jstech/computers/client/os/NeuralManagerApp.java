/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.ai.Architecture;
import dev.jstech.computers.gui.layout.NeuralManagerLayout;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.neural.ModelIcons;
import dev.jstech.computers.operation.payload.neural.NeuralRequestPayload;
import dev.jstech.computers.operation.payload.neural.NeuralStatePayload;
import dev.jstech.computers.plant.CoolingWater;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.format.Unit;
import dev.jstech.core.format.UnitFormatter;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * The Neural Manager (computers/docs/design/ai.md), the AI management program of every era, as the approved pictures
 * draw it. On the Standard's desktops and newer it has a sidebar of pages (Overview, Models, Datasets, Trainings,
 * Servers, and This PC on a computer that runs models itself) under a command bar; on the Legacy's and the
 * Transition's it is a tree, a list, the training below and a row of buttons. Every model shows the name and the icon
 * the player gave it, what it knows, its synthetic share and its lineage; Servers paints each card by the model in it.
 */
@PaletteHolder
public final class NeuralManagerApp implements IDesktopApp {

    private final IHostAddress host;
    private final Face face;
    private final TextField search = new TextField(32);
    private final List<TextField> fields = new ArrayList<>();
    private OsSkin skin = OsSkin.fallback();
    @Nullable
    private NeuralStatePayload data;
    private int page;
    private int selected;
    private Dialog dialog = Dialog.NONE;
    private int[] choices = new int[4];
    private int iconTab;
    private int iconChoice;
    private int tileChoice;
    private long lastAsk;
    private int width = NeuralManagerLayout.DEFAULT_W;
    private int height = NeuralManagerLayout.DEFAULT_H;
    /* Where the window's content was last drawn, which a click is read against. */
    private int originX;
    private int originY;

    /** The window's title in English, which is how a desktop is asked to open it. */
    public static final String TITLE = NeuralManagerTexts.TITLE.english();
    /** The pages of the rich face, in the sidebar's order. */
    public static final int OVERVIEW = 0;
    public static final int MODELS = 1;
    public static final int DATASETS = 2;
    public static final int TRAININGS = 3;
    public static final int SERVERS = 4;
    public static final int THIS_PC = 5;
    private static final long ASK_MILLIS = 1_000L;
    private static final TextKey[] PAGES = {NeuralManagerTexts.OVERVIEW, NeuralManagerTexts.MODELS,
        NeuralManagerTexts.DATASETS, NeuralManagerTexts.TRAININGS, NeuralManagerTexts.SERVERS,
        NeuralManagerTexts.THIS_PC};
    /* The pages' icons and the commands', seven pixels square, as the approved picture draws them. */
    private static final String[] ICON_OVERVIEW = {"#######", "#..#..#", "#..#..#", "#######", "#..#..#",
        "#..#..#", "#######"};
    private static final String[] ICON_MODELS = {"..###..", ".#.#.#.", "#..#..#", "#######", "#..#..#",
        ".#.#.#.", "..###.."};
    private static final String[] ICON_DATASETS = {"#######", ".......", "#######", ".......", "#######",
        ".......", "#######"};
    private static final String[] ICON_TRAININGS = {"......#", ".....#.", "....#..", "...#...", "..#....",
        ".#.....", "#######"};
    private static final String[] ICON_SERVERS = {"#######", "#.....#", "#######", "#.....#", "#######",
        "#.....#", "#######"};
    private static final String[] ICON_PC = {"#######", "#.....#", "#.....#", "#######", "...#...", "..###..",
        "......."};
    private static final String[] ICON_PLUS = {"...#...", "...#...", "...#...", "#######", "...#...", "...#...",
        "...#..."};
    private static final List<String[]> PAGE_ICONS = List.of(ICON_OVERVIEW, ICON_MODELS, ICON_DATASETS,
            ICON_TRAININGS, ICON_SERVERS, ICON_PC);
    private static final List<String[]> COMMAND_ICONS = List.of(ICON_PLUS, ICON_TRAININGS, ICON_DATASETS);
    /* The commands of the bar over the pages, in its order, and the Datasets page's buttons. */
    private static final TextKey[] COMMANDS = {NeuralManagerTexts.GENERATE, NeuralManagerTexts.TRAIN,
        NeuralManagerTexts.SAMPLE};
    private static final TextKey[] DATASET_BUTTONS = {NeuralManagerTexts.SAMPLE_BUTTON, NeuralManagerTexts.NEW_MODEL,
        NeuralManagerTexts.TRAIN_BUTTON};
    /* The room either side of a button's words, and the gap between two buttons. */
    private static final int BUTTON_PAD = 8;
    private static final int BAR_GAP = 6;
    /* An icon's size and its gap to the words after it. */
    private static final int ICON = 7;
    private static final int ICON_GAP = 4;
    /* The scale a model's name is drawn at in its panel. */
    private static final float NAME_SCALE = 1.4F;
    /* The most checkpoint marks the accuracy curve shows; a long training's are spread to fit. */
    private static final long MOST_MARKS = 24L;
    /* A rack strip's gap between its parts, the least it closes to, and the smallest its words are drawn. */
    private static final int STRIP_GAP = 16;
    private static final int STRIP_LEAST_GAP = 8;
    private static final float STRIP_LEAST_SCALE = 0.75F;
    private static final long MB_A_TB = 1_024L * 1_024L;
    private static final String[] PRIORITIES = {"LOW", "MEDIUM", "HIGH"};
    private static final String[] TILES = {"#d6f2f2", "#f6efcf", "#e8e0f6", "#fbe2e0", "#e2f1e2", "#ececec"};
    private static final Item[] ICON_ITEMS = {Items.DIAMOND, Items.EMERALD, Items.GOLD_INGOT, Items.IRON_INGOT,
        Items.NETHERITE_INGOT, Items.REDSTONE, Items.LAPIS_LAZULI, Items.COPPER_INGOT, Items.QUARTZ, Items.COAL,
        Items.AMETHYST_SHARD, Items.ENDER_PEARL};
    private static final String[] SYMBOLS = {"brain", "gear", "eye", "star", "bolt", "wave"};
    private static final List<Architecture> ARCHITECTURES = Architecture.all();
    /* The alpha byte that makes a tile's red-green-blue an opaque colour. */
    private static final int OPAQUE = 0xFF << 24;
    /**
     * The Neural Manager's colours, {@code jsc:app/neural_manager}: its accent and the accent's tint, green for what
     * is non-synthetic, red for what is synthetic or collapsed, amber for what wants watching, the chart's fill, a
     * card's edge and its ground, the dark of the terminal that writes a model's weights and its green; the veil over
     * the window behind a dialog, the ink on a chosen row and on a collapsed model's chip, the white a note or a chip
     * is washed toward, the ground of a free card, of an icon's cell and of a quiet chip, and the tile a model with
     * no readable tile is drawn on.
     */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "app/neural_manager",
            new Colours(0xFF8E5BC7, 0xFFE9E1F7, 0xFF2E7D32, 0xFFC62828, 0xFF9A6A00, 0xFFEDE6F7, 0xFFD5D5DC,
                    0xFFFFFFFF, 0xFF0E1116, 0xFF5FE07A, 0x40000000, 0xFFFFFFFF, 0xFFFFFFFF, 0xFFF4F4F4, 0xFFF2F2F2,
                    0xFFF0F0F0, 0xFFECECEC, 0xFF2AA7E0));
    /* Every Neural Manager open, each answered for its own computer: a second window never starves the first. */
    private static final Set<NeuralManagerApp> OPEN = Collections.newSetFromMap(new WeakHashMap<>());

    public NeuralManagerApp(final IHostAddress host, final IHostAddress monitorPos, final ResourceLocation desktop) {
        this.host = host;
        this.face = Face.of(desktop.getPath());
        OPEN.add(this);
        ask();
    }

    /** The state a computer sent, to every window open on it; one that names no computer is for them all. */
    public static void accept(final NeuralStatePayload payload) {
        for (final NeuralManagerApp app : List.copyOf(OPEN)) {
            if (app.host.equals(payload.hostPos()) || IHostAddress.NOWHERE.equals(payload.hostPos())) {
                app.take(payload);
            }
        }
    }

    @Override
    public String title() {
        return GameText.resolve(NeuralManagerTexts.TITLE);
    }

    @Override
    public int defaultWidth() {
        return face == Face.RICH ? NeuralManagerLayout.DEFAULT_W : NeuralManagerLayout.CLASSIC_W;
    }

    @Override
    public int defaultHeight() {
        return face == Face.RICH ? NeuralManagerLayout.DEFAULT_H : NeuralManagerLayout.CLASSIC_H;
    }

    @Override
    public int minWidth() {
        return face == Face.RICH ? NeuralManagerLayout.MIN_W : NeuralManagerLayout.CLASSIC_MIN_W;
    }

    @Override
    public int minHeight() {
        return face == Face.RICH ? NeuralManagerLayout.MIN_H : NeuralManagerLayout.CLASSIC_MIN_H;
    }

    @Override
    public void applySkin(final OsSkin skin) {
        this.skin = skin;
    }

    @Override
    public void onRestored() {
        OPEN.add(this);
        ask();
    }

    @Override
    public void onClosed() {
        OPEN.remove(this);
    }

    @Override
    public boolean modalActive() {
        return dialog != Dialog.NONE;
    }

    @Override
    public boolean takesTyping() {
        return search.isFocused() || fields.stream().anyMatch(TextField::isFocused);
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int w,
                              final int h, final int mouseX, final int mouseY, final float partialTick) {
        width = w;
        height = h;
        originX = x;
        originY = y;
        if (Util.getMillis() - lastAsk > ASK_MILLIS) {
            ask();
        }
        g.fill(x, y, x + w, y + h, skin.windowBg());
        if (data == null) {
            Draw.text(g, font, GameText.resolve(NeuralManagerTexts.ASKING), x + NeuralManagerLayout.PAD,
                    y + NeuralManagerLayout.PAD, skin.dim());
            return;
        }
        final UiContext ctx = new UiContext(skin, font, mouseX, mouseY, partialTick);
        if (face == Face.CLASSIC) {
            renderClassic(g, font, x, y, w, h, mouseX - x, mouseY - y);
            return;
        }
        renderSidebar(g, font, x, y, h, mouseX - x, mouseY - y);
        switch (page) {
            case MODELS -> renderModels(g, font, x, y, w, h);
            case DATASETS -> renderDatasets(g, font, x, y, w, h, mouseX - x, mouseY - y);
            case TRAININGS -> renderTrainings(g, font, x, y, w, h, mouseX - x, mouseY - y);
            case SERVERS -> renderServers(g, font, x, y, w, h);
            case THIS_PC -> renderPc(g, font, x, y, w, h, mouseX - x, mouseY - y);
            default -> renderOverview(g, font, x, y, w, h);
        }
        if (hasCommandBar()) {
            renderCommandBar(g, font, ctx, x, y, w, mouseX - x, mouseY - y);
        }
        if (!data.note().english().isEmpty()) {
            Draw.text(g, font, GameText.resolve(data.note()), x + NeuralManagerLayout.left(), y + h - 11,
                    PALETTE.get().amber());
        }
    }

    @Override
    public void renderModal(final GuiGraphics g, final Font font, final int x, final int y, final int w, final int h,
                            final int mouseX, final int mouseY) {
        if (dialog == Dialog.NONE || data == null) {
            return;
        }
        final UiContext ctx = new UiContext(skin, font, mouseX, mouseY, 0F);
        final int[] box = NeuralManagerLayout.dialogBox(w, h);
        final int bx = x + box[0];
        final int by = y + box[1];
        g.fill(x, y, x + w, y + h, PALETTE.get().veil());
        g.fill(bx - 2, by - 2, bx + box[2] + 2, by + box[3] + 2, skin.accent());
        g.fill(bx, by, bx + box[2], by + box[3], skin.windowBg());
        Draw.text(g, font, GameText.resolve(dialog.title), bx + 6, by + 5, skin.text());
        Draw.text(g, font, "x", bx + box[2] - 10, by + 5, skin.dim());
        final String[] labels = dialog.labels();
        for (int i = 0; i < labels.length; i++) {
            final int fy = by + NeuralManagerLayout.dialogFieldY(i);
            Draw.text(g, font, labels[i], bx + NeuralManagerLayout.PAD, fy + 4, skin.text());
            final int fx = bx + NeuralManagerLayout.PAD + NeuralManagerLayout.FIELD_LABEL_W;
            final int fw = NeuralManagerLayout.dialogFieldW(box[2]);
            if (i < dialog.choiceRows) {
                skin.field(g, fx, fy, fw, NeuralManagerLayout.FIELD_H, false);
                Draw.text(g, font, choiceText(i), fx + 4, fy + 4, skin.text());
                caret(g, fx + fw - 10, fy + 6, skin.dim());
            } else if (i - dialog.choiceRows < fields.size()) {
                final TextField field = fields.get(i - dialog.choiceRows);
                field.setBounds(fx, fy, fw, NeuralManagerLayout.FIELD_H);
                field.render(g, ctx);
            }
        }
        switch (dialog) {
            case GENERATE -> renderGenerateFoot(g, font, bx, by, box);
            case RENAME -> renderRenameFoot(g, font, bx, by, box, mouseX, mouseY);
            case CREATING -> renderCreating(g, font, bx, by, box);
            default -> { }
        }
        final int okX = bx + box[2] - NeuralManagerLayout.PAD - 2 * 84 - 6;
        final int okY = by + box[3] - NeuralManagerLayout.PAD - NeuralManagerLayout.BUTTON_H;
        skin.button(g, font, okX, okY, 84, NeuralManagerLayout.BUTTON_H, GameText.resolve(dialog.ok),
                inside(mouseX, mouseY, okX, okY, 84, NeuralManagerLayout.BUTTON_H), false, true);
        final int cancelX = okX + 90;
        skin.button(g, font, cancelX, okY, 84, NeuralManagerLayout.BUTTON_H,
                GameText.resolve(NeuralManagerTexts.CANCEL),
                inside(mouseX, mouseY, cancelX, okY, 84, NeuralManagerLayout.BUTTON_H), false, false);
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        if (data == null) {
            return;
        }
        final int mx = (int) mouseX - originX;
        final int my = (int) mouseY - originY;
        if (dialog != Dialog.NONE) {
            clickDialog(mx, my, mouseX, mouseY, button);
            return;
        }
        if (face == Face.CLASSIC) {
            clickClassic(mx, my);
            return;
        }
        if (mx < NeuralManagerLayout.SIDEBAR_W) {
            final int row = NeuralManagerLayout.sidebarRowAt(my, pages());
            if (row >= 0) {
                page = row;
                selected = 0;
            }
            return;
        }
        if (hasCommandBar() && my >= NeuralManagerLayout.BAR_Y
                && my < NeuralManagerLayout.BAR_Y + NeuralManagerLayout.BAR_H) {
            final int[] bar = commandBar(Minecraft.getInstance().font);
            for (int i = 0; i < COMMANDS.length; i++) {
                if (inside(mx, my, bar[i], NeuralManagerLayout.BAR_Y, bar[i + 1] - bar[i] - BAR_GAP,
                        NeuralManagerLayout.BAR_H)) {
                    open(i == 0 ? Dialog.GENERATE : i == 1 ? Dialog.TRAIN : Dialog.SAMPLE);
                    return;
                }
            }
            search.mouseClicked(mouseX, mouseY, button);
            return;
        }
        switch (page) {
            case MODELS -> clickModels(mx, my);
            case DATASETS -> clickDatasets(mx, my);
            case TRAININGS -> clickTrainings(mx, my);
            case THIS_PC -> clickPc(mx, my);
            default -> { }
        }
    }

    @Override
    public boolean charTyped(final char c) {
        for (final TextField field : fields) {
            if (field.isFocused()) {
                return field.charTyped(c);
            }
        }
        return search.isFocused() && search.charTyped(c);
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        for (final TextField field : fields) {
            if (field.isFocused()) {
                return field.keyPressed(key, scanCode, modifiers);
            }
        }
        return search.isFocused() && search.keyPressed(key, scanCode, modifiers);
    }

    /** Whether the computer has answered: a test reads this before it looks at the window. */
    public boolean hasState() {
        return data != null;
    }

    /** The page shown. */
    public int page() {
        return page;
    }

    /** Shows the page {@code index}, as a click on the sidebar does. */
    public void showPage(final int index) {
        page = Math.max(0, Math.min(pages() - 1, index));
        selected = 0;
    }

    /** The names the models list shows, for a test. */
    public List<String> modelNames() {
        return data == null ? List.of() : data.models().stream().map(NeuralStatePayload.ModelRow::name).toList();
    }

    /** Which face it draws: the rich one or the classic one. */
    public boolean rich() {
        return face == Face.RICH;
    }

    /** What the network last told the window, for a test: null until it has answered. */
    @Nullable
    public NeuralStatePayload state() {
        return data;
    }

    /* ---------------------------------------------------------------- the rich face ----------------------- */

    private void renderSidebar(final GuiGraphics g, final Font font, final int x, final int y, final int h,
                               final int mx, final int my) {
        final Colours c = PALETTE.get();
        g.fill(x, y, x + NeuralManagerLayout.SIDEBAR_W, y + h, mixed(skin.panelBg(), c.tint()));
        for (int i = 0; i < pages(); i++) {
            final int ry = y + NeuralManagerLayout.SIDE_TOP + i * NeuralManagerLayout.SIDE_ROW_H;
            if (i == page) {
                g.fill(x, ry, x + NeuralManagerLayout.SIDEBAR_W, ry + NeuralManagerLayout.SIDE_ROW_H - 4, c.tint());
                g.fill(x, ry, x + 3, ry + NeuralManagerLayout.SIDE_ROW_H - 4, c.accent());
            }
            icon(g, PAGE_ICONS.get(i), x + 14, ry + 7, i == page ? c.accent() : skin.dim());
            Draw.text(g, font, GameText.resolve(PAGES[i]), x + 28, ry + 7, skin.text());
        }
        Draw.text(g, font, data.network(), x + 14, y + h - 18, skin.dim());
    }

    private void renderHeading(final GuiGraphics g, final Font font, final int x, final int y, final String title,
                               final String subtitle) {
        final int left = x + NeuralManagerLayout.left();
        Draw.textScaled(g, font, title, left, y + NeuralManagerLayout.TITLE_Y, skin.text(), 1.6F);
        Draw.text(g, font, subtitle, left, y + NeuralManagerLayout.SUBTITLE_Y, skin.dim());
    }

    /* Whether the page shows the command bar: Datasets, Servers and This PC have their own rows where it stands. */
    private boolean hasCommandBar() {
        return page != DATASETS && page != SERVERS && page != THIS_PC;
    }

    private void renderCommandBar(final GuiGraphics g, final Font font, final UiContext ctx, final int x, final int y,
                                  final int w, final int mx, final int my) {
        final Colours c = PALETTE.get();
        final int[] bar = commandBar(font);
        for (int i = 0; i < COMMANDS.length; i++) {
            final int bw = bar[i + 1] - bar[i] - BAR_GAP;
            skin.button(g, font, x + bar[i], y + NeuralManagerLayout.BAR_Y, bw, NeuralManagerLayout.BAR_H, "",
                    inside(mx, my, bar[i], NeuralManagerLayout.BAR_Y, bw, NeuralManagerLayout.BAR_H), false, false);
            final int ty = y + NeuralManagerLayout.BAR_Y + (NeuralManagerLayout.BAR_H - ICON) / 2;
            icon(g, COMMAND_ICONS.get(i), x + bar[i] + BUTTON_PAD, ty, c.accent());
            Draw.text(g, font, GameText.resolve(COMMANDS[i]), x + bar[i] + BUTTON_PAD + ICON + ICON_GAP, ty,
                    skin.text());
        }
        // The search keeps its width while it fits beside the commands, and narrows in a narrow window.
        final int searchW = Math.min(NeuralManagerLayout.SEARCH_W, w - NeuralManagerLayout.PAD - bar[COMMANDS.length]
                - BAR_GAP);
        search.setPlaceholder(GameText.resolve(NeuralManagerTexts.SEARCH));
        search.setBounds(x + w - NeuralManagerLayout.PAD - searchW, y + NeuralManagerLayout.BAR_Y, searchW,
                NeuralManagerLayout.BAR_H);
        search.render(g, ctx);
    }

    /*
     * Where each command button starts, each as wide as its icon and words up to the layout's widest, and where the
     * last ends after a gap; the layout keeps the search clear of the widest.
     */
    private static int[] commandBar(final Font font) {
        final int[] out = new int[COMMANDS.length + 1];
        int at = NeuralManagerLayout.left();
        for (int i = 0; i < COMMANDS.length; i++) {
            out[i] = at;
            at += Math.min(NeuralManagerLayout.BAR_BUTTON_W, BUTTON_PAD + ICON + ICON_GAP
                    + font.width(GameText.resolve(COMMANDS[i])) + BUTTON_PAD) + BAR_GAP;
        }
        out[COMMANDS.length] = at;
        return out;
    }

    /* Where each of {@code labels}' buttons starts from {@code x}, each as wide as its words, and the end after. */
    private static int[] buttons(final Font font, final int x, final TextKey... labels) {
        final int[] out = new int[labels.length + 1];
        int at = x;
        for (int i = 0; i < labels.length; i++) {
            out[i] = at;
            at += buttonW(font, labels[i]) + BAR_GAP;
        }
        out[labels.length] = at - BAR_GAP;
        return out;
    }

    private static int buttonW(final Font font, final TextKey label) {
        return font.width(GameText.resolve(label)) + 2 * BUTTON_PAD;
    }

    /* A seven-pixel icon drawn from its rows, a # a lit pixel. */
    private static void icon(final GuiGraphics g, final String[] rows, final int x, final int y, final int colour) {
        for (int row = 0; row < rows.length; row++) {
            for (int col = 0; col < rows[row].length(); col++) {
                if (rows[row].charAt(col) == '#') {
                    g.fill(x + col, y + row, x + col + 1, y + row + 1, colour);
                }
            }
        }
    }

    private void renderOverview(final GuiGraphics g, final Font font, final int x, final int y, final int w,
                                final int h) {
        final Colours c = PALETTE.get();
        renderHeading(g, font, x, y, GameText.resolve(NeuralManagerTexts.OVERVIEW),
                GameText.resolve(NeuralManagerTexts.OVERVIEW_SUB));
        final int[] chart = NeuralManagerLayout.overviewChart(w, h);
        card(g, x + chart[0], y + chart[1], chart[2], chart[3]);
        Draw.text(g, font, GameText.resolve(NeuralManagerTexts.TOKENS_HOUR), x + chart[0] + 6, y + chart[1] + 5,
                skin.dim());
        final String now = UnitFormatter.forCurrentLocale().compact(data.tokensNow());
        Draw.textScaled(g, font, now, x + chart[0] + chart[2] - 6 - (int) (font.width(now) * 1.6F),
                y + chart[1] + 4, c.accent(), 1.6F);
        areaChart(g, x + chart[0] + 6, y + chart[1] + 20, chart[2] - 12, chart[3] - 26, data.tokensHour());
        final int[] models = NeuralManagerLayout.overviewModels(w, h);
        card(g, x + models[0], y + models[1], models[2], models[3]);
        final long loaded = data.models().stream().filter(m -> !m.loadedOn().isEmpty()).count();
        bigCard(g, font, x + models[0], y + models[1], GameText.resolve(NeuralManagerTexts.MODELS),
                GameText.resolve(NeuralManagerTexts.OF_LOADED.with(loaded, data.models().size())),
                GameText.resolve(NeuralManagerTexts.LOADED));
        final int[] trainings = NeuralManagerLayout.overviewTrainings(w, h);
        card(g, x + trainings[0], y + trainings[1], trainings[2], trainings[3]);
        if (data.trainings().isEmpty()) {
            bigCard(g, font, x + trainings[0], y + trainings[1], GameText.resolve(NeuralManagerTexts.TRAININGS), "0",
                    GameText.resolve(NeuralManagerTexts.NONE_RUNNING));
        } else {
            final NeuralStatePayload.TrainingRow first = data.trainings().getFirst();
            bigCard(g, font, x + trainings[0], y + trainings[1], GameText.resolve(NeuralManagerTexts.TRAININGS),
                    GameText.resolve(NeuralManagerTexts.AT_PERCENT.with(data.trainings().size(),
                            first.permille() / 10)),
                    GameText.resolve(NeuralManagerTexts.LEFT.with(duration(first.ticksLeft()))));
        }
        final int[] synthetic = NeuralManagerLayout.overviewSynthetic(w, h);
        card(g, x + synthetic[0], y + synthetic[1], synthetic[2], synthetic[3]);
        Draw.text(g, font, GameText.resolve(NeuralManagerTexts.SYNTHETIC_IN_STORAGE), x + synthetic[0] + 6,
                y + synthetic[1] + 5, skin.text());
        int sy = y + synthetic[1] + 18;
        final int barW = synthetic[2] - 70;
        if (data.synthetic().isEmpty()) {
            Draw.text(g, font, GameText.resolve(NeuralManagerTexts.NOTHING_SYNTHETIC), x + synthetic[0] + 6, sy,
                    skin.dim());
        }
        for (final NeuralStatePayload.SyntheticRow row : data.synthetic()) {
            if (sy > y + synthetic[1] + synthetic[3] - 30) {
                break;
            }
            item(g, row.item(), x + synthetic[0] + 4, sy - 4);
            share(g, x + synthetic[0] + 24, sy + 1, barW - 20, row.shareBp());
            Draw.text(g, font, row.shareBp() / 100 + "%", x + synthetic[0] + 8 + barW, sy, shareColour(row.shareBp()));
            sy += 18;
        }
        if (data.outside() > 0L) {
            Draw.text(g, font, GameText.resolve(NeuralManagerTexts.OUTSIDE.with(
                            UnitFormatter.forCurrentLocale().compact(data.outside()), shortItem(data.outsideItem()))),
                    x + synthetic[0] + 6, y + synthetic[1] + synthetic[3] - 12, skin.dim());
        }
        final int[] servers = NeuralManagerLayout.overviewServers(w, h);
        card(g, x + servers[0], y + servers[1], servers[2], servers[3]);
        Draw.text(g, font, GameText.resolve(NeuralManagerTexts.AI_SERVERS), x + servers[0] + 6, y + servers[1] + 5,
                skin.text());
        int ry = y + servers[1] + 20;
        for (final NeuralStatePayload.ServerRow row : data.servers()) {
            if (ry > y + servers[1] + servers[3] - 12) {
                break;
            }
            Draw.text(g, font, row.name(), x + servers[0] + 6, ry, skin.text());
            final int hot = row.clockPercent() < 100 ? c.amber() : c.green();
            final String celsius = row.celsius() < 0 ? "-" : row.celsius() + " C";
            final String tokens = UnitFormatter.forCurrentLocale().compact(row.tokensPerSecond());
            // The heat bar fills what the name, the temperature and the tokens leave between them.
            final int barX = x + servers[0] + 6 + font.width(row.name()) + 6;
            final int bar = x + servers[0] + servers[2] - 6 - font.width(tokens) - 6 - font.width(celsius) - 6 - barX;
            if (bar > 0) {
                g.fill(barX, ry + 1, barX + bar, ry + 6, c.tint());
                g.fill(barX, ry + 1, barX + bar * Math.max(0, Math.min(100, row.celsius())) / 100, ry + 6, hot);
            }
            Draw.text(g, font, celsius, barX + Math.max(0, bar) + 6, ry,
                    row.clockPercent() < 100 ? c.amber() : skin.dim());
            Draw.text(g, font, tokens, x + servers[0] + servers[2] - 6 - font.width(tokens), ry, skin.dim());
            if (row.clockPercent() < 100) {
                Draw.text(g, font, GameText.resolve(NeuralManagerTexts.CLOCK.with(row.clockPercent())),
                        barX, ry + 9, c.amber());
                ry += 9;
            }
            ry += 14;
        }
        final int[] needs = NeuralManagerLayout.overviewNeeds(w, h);
        Draw.text(g, font, GameText.resolve(NeuralManagerTexts.NEEDS_LOOK), x + needs[0], y + needs[1], skin.text());
        int ny = y + needs[1] + 11;
        if (data.needs().isEmpty()) {
            Draw.text(g, font, GameText.resolve(NeuralManagerTexts.NOTHING_NEEDS), x + needs[0], ny, skin.dim());
        }
        for (int i = 0; i < data.needs().size() && ny < y + h - 12; i++) {
            g.fill(x + needs[0], ny, x + needs[0] + 3, ny + 8, i == 0 ? c.red() : c.amber());
            Draw.text(g, font, font.plainSubstrByWidth(GameText.resolve(data.needs().get(i)), needs[2] - 8),
                    x + needs[0] + 7, ny, skin.text());
            ny += 11;
        }
    }

    private void renderModels(final GuiGraphics g, final Font font, final int x, final int y, final int w,
                              final int h) {
        final Colours c = PALETTE.get();
        final long loaded = data.models().stream().filter(m -> !m.loadedOn().isEmpty()).count();
        renderHeading(g, font, x, y, GameText.resolve(NeuralManagerTexts.MODELS),
                GameText.resolve(NeuralManagerTexts.MODELS_SUB.with(data.models().size(), loaded)));
        final List<NeuralStatePayload.ModelRow> rows = shownModels();
        final int[] list = NeuralManagerLayout.modelsList(w, h);
        if (rows.isEmpty()) {
            Draw.text(g, font, GameText.resolve(NeuralManagerTexts.NO_MODELS), x + list[0], y + list[1] + 4,
                    skin.dim());
            button(g, font, x + list[0], y + list[1] + 18, 110, NeuralManagerTexts.NEW_MODEL);
            return;
        }
        selected = Math.max(0, Math.min(rows.size() - 1, selected));
        for (int i = 0; i < rows.size(); i++) {
            final int ry = y + NeuralManagerLayout.modelRowY(i);
            if (ry + NeuralManagerLayout.MODEL_ROW_H > y + h - 14) {
                break;
            }
            final NeuralStatePayload.ModelRow row = rows.get(i);
            card(g, x + list[0], ry, list[2], NeuralManagerLayout.MODEL_ROW_H);
            if (i == selected) {
                Draw.outline(g, x + list[0], ry, list[2], NeuralManagerLayout.MODEL_ROW_H, c.accent());
            }
            tile(g, row.icon(), row.tile(), x + list[0] + 6, ry + 6);
            Draw.text(g, font, row.name(), x + list[0] + 40, ry + 8, skin.text());
            Draw.text(g, font, architectureLine(row), x + list[0] + 40, ry + 22, skin.dim());
            tag(g, font, x + list[0] + list[2] - 6, ry + 6, row);
            if (!row.loadedOn().isEmpty()) {
                g.fill(x + list[0] + list[2] - 12, ry + 28, x + list[0] + list[2] - 6, ry + 34,
                        row.forecasts() ? c.amber() : c.green());
            }
        }
        modelPanel(g, font, x, y, w, h, rows.get(selected));
    }

    private void modelPanel(final GuiGraphics g, final Font font, final int x, final int y, final int w, final int h,
                            final NeuralStatePayload.ModelRow row) {
        final Colours c = PALETTE.get();
        final int[] p = NeuralManagerLayout.modelPanel(w, h);
        final int px = x + p[0];
        final int py = y + p[1];
        card(g, px, py, p[2], p[3]);
        g.fill(px + 8, py + 8, px + 56, py + 56, tileColour(row.tile()));
        renderItemScaled(g, iconItem(row.icon()), px + 16, py + 16, 2F);
        // The name, large, kept inside the panel: drawn at the text's own size when large does not fit, and clipped
        // at its edge only when even that runs past it.
        final int nameRoom = p[2] - 70;
        final float nameScale = font.width(row.name()) * NAME_SCALE <= nameRoom ? NAME_SCALE : 1F;
        Draw.textScaled(g, font, Texts.clip(font, row.name(), (int) (nameRoom / nameScale)), px + 62, py + 10,
                skin.text(), nameScale);
        Draw.text(g, font, row.file(), px + 62, py + 26, skin.dim());
        Draw.text(g, font, architectureLine(row) + ", " + UnitFormatter.forCurrentLocale().compact(row.bytes(),
                Unit.BYTES), px + 62, py + 37, skin.dim());
        int ly = py + 62;
        if (row.collapsed()) {
            g.fill(px + 8, ly, px + p[2] - 8, ly + 22, mixed(c.red(), c.wash()));
            g.fill(px + 8, ly, px + 10, ly + 22, c.red());
            final List<String> lines = wrap(font, GameText.resolve(NeuralManagerTexts.COLLAPSED_NOTE.with(
                    row.syntheticBp() / 100)), p[2] - 24);
            for (int i = 0; i < Math.min(2, lines.size()); i++) {
                Draw.text(g, font, lines.get(i), px + 14, ly + 3 + i * 10, c.red());
            }
            ly += 28;
        }
        Draw.text(g, font, GameText.resolve(NeuralManagerTexts.KNOWS), px + 8, ly, skin.dim());
        ly += 11;
        if (row.known().isEmpty()) {
            Draw.text(g, font, GameText.resolve(row.speaks() ? NeuralManagerTexts.TALKS
                    : NeuralManagerTexts.KNOWS_NOTHING), px + 8, ly, skin.dim());
            ly += 12;
        }
        for (final NeuralStatePayload.KnownRow known : row.known()) {
            if (ly > py + p[3] - 70) {
                break;
            }
            item(g, known.item(), px + 6, ly - 4);
            final int bar = p[2] - 70;
            g.fill(px + 26, ly + 1, px + 26 + bar, ly + 6, c.tint());
            g.fill(px + 26, ly + 1, px + 26 + bar * known.bp() / 10_000, ly + 6, row.collapsed() ? c.red()
                    : c.accent());
            Draw.text(g, font, known.bp() / 100 + "%", px + 30 + bar, ly, row.collapsed() ? c.red() : skin.text());
            ly += 13;
        }
        Draw.text(g, font, GameText.resolve(NeuralManagerTexts.LINEAGE), px + 8, ly + 2, skin.dim());
        int lx = px + 8;
        final int boxY = ly + 13;
        for (int i = 0; i < row.lineage().size(); i++) {
            final NeuralStatePayload.LineageRow gen = row.lineage().get(i);
            final int edge = gen.syntheticBp() >= 5_000 ? c.red() : gen.syntheticBp() > 0 ? c.amber() : c.green();
            final String name = shortGeneration(gen.name());
            Draw.outline(g, lx, boxY, 34, 22, edge);
            Draw.text(g, font, name, lx + 3, boxY + 2, skin.text());
            Draw.textScaled(g, font, gen.syntheticBp() / 100 + "%", lx + 3, boxY + 12, edge, 0.75F);
            lx += 40;
            if (i < row.lineage().size() - 1) {
                Draw.text(g, font, "\u2192", lx - 6, boxY + 7, skin.dim());
            }
        }
        for (final PanelButton each : panelButtons(font, p, row)) {
            button(g, font, x + each.x(), y + each.y(), each.w(), each.label());
        }
    }

    /*
     * The model panel's buttons, each as wide as its words: Fine-tune and Delete along its foot, then Load or Unload,
     * which goes up beside Name and icon when the foot has no room for it; in the panel's own coordinates' window. A
     * language model has no Fine-tune: it comes trained.
     */
    private static List<PanelButton> panelButtons(final Font font, final int[] p,
                                                  final NeuralStatePayload.ModelRow row) {
        final int foot = p[1] + p[3] - NeuralManagerLayout.BUTTON_H - 8;
        final int above = foot - NeuralManagerLayout.BUTTON_H - 4;
        final TextKey load = row.loadedOn().isEmpty() ? NeuralManagerTexts.LOAD : NeuralManagerTexts.UNLOAD;
        if (row.speaks()) {
            final int[] foots = buttons(font, p[0] + 8, NeuralManagerTexts.DELETE, load);
            return List.of(new PanelButton(foots[0], foot, buttonW(font, NeuralManagerTexts.DELETE),
                    NeuralManagerTexts.DELETE), new PanelButton(foots[1], foot, buttonW(font, load), load),
                    new PanelButton(p[0] + 8, above, buttonW(font, NeuralManagerTexts.RENAME),
                            NeuralManagerTexts.RENAME));
        }
        final int[] bottom = buttons(font, p[0] + 8, NeuralManagerTexts.FINE_TUNE, NeuralManagerTexts.DELETE, load);
        final boolean fits = bottom[3] <= p[0] + p[2] - 8;
        final List<PanelButton> out = new ArrayList<>();
        out.add(new PanelButton(bottom[0], foot, buttonW(font, NeuralManagerTexts.FINE_TUNE),
                NeuralManagerTexts.FINE_TUNE));
        out.add(new PanelButton(bottom[1], foot, buttonW(font, NeuralManagerTexts.DELETE), NeuralManagerTexts.DELETE));
        final int[] top = buttons(font, p[0] + 8, NeuralManagerTexts.RENAME, load);
        out.add(new PanelButton(top[0], above, buttonW(font, NeuralManagerTexts.RENAME), NeuralManagerTexts.RENAME));
        out.add(fits ? new PanelButton(bottom[2], foot, buttonW(font, load), load)
                : new PanelButton(top[1], above, buttonW(font, load), load));
        return out;
    }

    private void renderDatasets(final GuiGraphics g, final Font font, final int x, final int y, final int w,
                                final int h, final int mx, final int my) {
        final Colours c = PALETTE.get();
        renderHeading(g, font, x, y, GameText.resolve(NeuralManagerTexts.DATASETS),
                GameText.resolve(NeuralManagerTexts.DATASETS_SUB));
        final int left = x + NeuralManagerLayout.left();
        final int cw = NeuralManagerLayout.contentW(w);
        int ry = y + NeuralManagerLayout.datasetRowY(0);
        if (data.datasets().isEmpty()) {
            Draw.text(g, font, GameText.resolve(NeuralManagerTexts.NO_DATASETS), left, ry + 4, skin.dim());
            ry += 20;
        }
        for (final NeuralStatePayload.DatasetRow row : data.datasets()) {
            if (ry + NeuralManagerLayout.DATASET_ROW_H > y + h - 70) {
                break;
            }
            final int share = row.samples() <= 0L ? 0 : (int) (row.synthetic() * 10_000L / row.samples());
            card(g, left, ry, cw, NeuralManagerLayout.DATASET_ROW_H);
            if (share >= 5_000) {
                Draw.outline(g, left, ry, cw, NeuralManagerLayout.DATASET_ROW_H, c.red());
            }
            item(g, row.item(), left + 6, ry + 10);
            Draw.text(g, font, row.file(), left + 28, ry + 7, skin.text());
            Draw.text(g, font, datasetLine(row), left + 28, ry + 21, skin.dim());
            final int barX = left + cw / 2 + 40;
            final int barW = cw / 4;
            share(g, barX, ry + 15, barW, share);
            Draw.text(g, font, share == 0 ? GameText.resolve(NeuralManagerTexts.NON_SYNTHETIC)
                            : GameText.resolve(NeuralManagerTexts.SYNTHETIC_SHARE.with(share / 100)),
                    barX + barW + 8, ry + 14, shareColour(share));
            ry += NeuralManagerLayout.DATASET_ROW_H + 4;
        }
        ry += 4;
        final int[] row = buttons(font, left, DATASET_BUTTONS);
        skin.button(g, font, row[0], ry, buttonW(font, DATASET_BUTTONS[0]), NeuralManagerLayout.BUTTON_H,
                GameText.resolve(DATASET_BUTTONS[0]), inside(mx, my, row[0] - x, ry - y,
                        buttonW(font, DATASET_BUTTONS[0]), NeuralManagerLayout.BUTTON_H), false, true);
        for (int i = 1; i < DATASET_BUTTONS.length; i++) {
            button(g, font, row[i], ry, buttonW(font, DATASET_BUTTONS[i]), DATASET_BUTTONS[i]);
        }
        // The legend stands right of the buttons, never over them.
        final int legendX = Math.max(left + cw / 2 + 20, row[DATASET_BUTTONS.length] + 16);
        final List<String> legend = wrap(font, GameText.resolve(NeuralManagerTexts.DATASETS_LEGEND),
                Math.max(40, left + cw - legendX));
        for (int i = 0; i < legend.size(); i++) {
            Draw.text(g, font, legend.get(i), legendX, ry + i * 10, skin.dim());
        }
    }

    private void renderTrainings(final GuiGraphics g, final Font font, final int x, final int y, final int w,
                                 final int h, final int mx, final int my) {
        final Colours c = PALETTE.get();
        final long machines = data.servers().stream().filter(NeuralStatePayload.ServerRow::running).count();
        renderHeading(g, font, x, y, GameText.resolve(NeuralManagerTexts.TRAININGS),
                GameText.resolve(data.framework().isEmpty()
                        ? NeuralManagerTexts.TRAININGS_SUB_BARE.with(machines, data.trainings().size())
                        : NeuralManagerTexts.TRAININGS_SUB.with(data.framework(), machines, data.trainings().size())));
        final int left = x + NeuralManagerLayout.left();
        final int cw = NeuralManagerLayout.contentW(w);
        final int top = y + NeuralManagerLayout.CONTENT_Y;
        if (data.trainings().isEmpty()) {
            Draw.text(g, font, GameText.resolve(NeuralManagerTexts.NO_TRAINING), left, top + 4, skin.dim());
            button(g, font, left, top + 20, 96, NeuralManagerTexts.NEW_TRAINING);
            return;
        }
        selected = Math.max(0, Math.min(data.trainings().size() - 1, selected));
        final NeuralStatePayload.TrainingRow t = data.trainings().get(selected);
        card(g, left, top, cw, 30);
        item(g, t.item(), left + 6, top + 7);
        Draw.text(g, font, GameText.resolve(NeuralManagerTexts.TRAINING_LINE.with(t.dataset(), t.model())),
                left + 28, top + 5, skin.text());
        Draw.text(g, font, GameText.resolve(NeuralManagerTexts.TRAINING_WHERE.with(t.machine(), t.permille() / 10,
                t.waiting() ? GameText.resolve(NeuralManagerTexts.WAITS)
                        : GameText.resolve(NeuralManagerTexts.LEFT.with(duration(t.ticksLeft()))))), left + 28,
                top + 17, skin.dim());
        final int chartW = cw * 5 / 9;
        final int chartY = top + 38;
        final int chartH = Math.min(150, h - (chartY - y) - 40);
        card(g, left, chartY, chartW, chartH);
        Draw.text(g, font, GameText.resolve(NeuralManagerTexts.ACCURACY_ON.with(shortItem(t.item()))), left + 6,
                chartY + 5, skin.text());
        accuracyChart(g, font, left + 30, chartY + 20, chartW - 40, chartH - 40, t);
        final int panelX = left + chartW + NeuralManagerLayout.CARD_GAP;
        final int panelW = cw - chartW - NeuralManagerLayout.CARD_GAP;
        card(g, panelX, chartY, panelW, chartH);
        Draw.text(g, font, GameText.resolve(NeuralManagerTexts.LEARNS_FROM), panelX + 6, chartY + 5, skin.text());
        Draw.text(g, font, GameText.resolve(NeuralManagerTexts.DATASET_SAMPLES.with(t.dataset(),
                UnitFormatter.forCurrentLocale().compact(t.samples()))), panelX + 6, chartY + 17, skin.dim());
        final int share = t.samples() <= 0L ? 0 : (int) (t.synthetic() * 10_000L / t.samples());
        share(g, panelX + 6, chartY + 30, panelW - 12, share);
        Draw.text(g, font, GameText.resolve(NeuralManagerTexts.NON_SYNTHETIC_SHARE.with(100 - share / 100)),
                panelX + 6, chartY + 40, c.green());
        Draw.text(g, font, GameText.resolve(NeuralManagerTexts.SYNTHETIC_SHARE.with(share / 100)), panelX + 6,
                chartY + 50, c.amber());
        Draw.text(g, font, GameText.resolve(NeuralManagerTexts.VALIDATION), panelX + 6, chartY + 64, skin.text());
        int vy = chartY + 77;
        for (final NeuralStatePayload.KnownRow known : t.validation()) {
            if (vy > chartY + chartH - 10) {
                break;
            }
            item(g, known.item(), panelX + 4, vy - 4);
            final int bar = panelW - 64;
            g.fill(panelX + 24, vy + 1, panelX + 24 + bar, vy + 6, c.tint());
            g.fill(panelX + 24, vy + 1, panelX + 24 + bar * known.bp() / 10_000, vy + 6, c.accent());
            Draw.text(g, font, known.bp() / 100 + "%", panelX + 28 + bar, vy, skin.text());
            vy += 13;
        }
        final int by = chartY + chartH + 8;
        button(g, font, left, by, 96, NeuralManagerTexts.NEW_TRAINING);
        button(g, font, left + 102, by, 60, t.paused() ? NeuralManagerTexts.RESUME : NeuralManagerTexts.PAUSE);
        button(g, font, left + 168, by, 50, NeuralManagerTexts.STOP);
        Draw.text(g, font, GameText.resolve(NeuralManagerTexts.STOP_NOTE), left + 240, by + 4, skin.dim());
    }

    private void renderServers(final GuiGraphics g, final Font font, final int x, final int y, final int w,
                               final int h) {
        final Colours c = PALETTE.get();
        int cards = 0;
        long vramMb = 0L;
        // The cards' own memory added up: a machine's figure also holds what an Interconnect Switch pools into it.
        for (final NeuralStatePayload.ServerRow row : data.servers()) {
            cards += row.cards().size();
            for (final NeuralStatePayload.CardRow card : row.cards()) {
                vramMb += card.vramMb();
            }
        }
        renderHeading(g, font, x, y, GameText.resolve(NeuralManagerTexts.SERVERS),
                GameText.resolve(NeuralManagerTexts.SERVERS_SUB.with(data.servers().size(), cards,
                        memory(vramMb))));
        final int left = x + NeuralManagerLayout.left();
        if (data.servers().isEmpty()) {
            Draw.text(g, font, GameText.resolve(NeuralManagerTexts.NO_MACHINES), left, y + NeuralManagerLayout.BAR_Y,
                    skin.dim());
            return;
        }
        final int across = NeuralManagerLayout.cardsAcross(w);
        final List<String> legend = new ArrayList<>();
        final List<Integer> legendTiles = new ArrayList<>();
        // The machines rack by rack, each rack under its strip, and the machines in no AI Rack after them.
        final List<NeuralStatePayload.ServerRow> rows = new ArrayList<>(data.servers());
        rows.sort(Comparator.comparingInt(row -> row.rack() == 0 ? Integer.MAX_VALUE : row.rack()));
        int ry = y + NeuralManagerLayout.BAR_Y;
        int rack = 0;
        for (final NeuralStatePayload.ServerRow row : rows) {
            if (row.rack() != rack && row.rack() > 0) {
                if (ry + NeuralManagerLayout.BAR_H > y + h - 24) {
                    break;
                }
                rackStrip(g, font, left, ry, NeuralManagerLayout.contentW(w), row);
                ry += NeuralManagerLayout.BAR_H + NeuralManagerLayout.CARD_GAP;
            } else if (ry == y + NeuralManagerLayout.BAR_Y) {
                ry = y + NeuralManagerLayout.CONTENT_Y;
            }
            rack = row.rack();
            final int lines = Math.max(1, (row.cards().size() + across - 1) / across);
            final int height = NeuralManagerLayout.serverH(lines);
            if (ry + Math.min(height, NeuralManagerLayout.CARD_H) > y + h - 24) {
                break;
            }
            final boolean hot = row.clockPercent() < 100;
            Draw.text(g, font, row.name(), left, ry + 4, skin.text());
            Draw.text(g, font, row.celsius() < 0 ? "-" : row.celsius() + " C", left, ry + 16,
                    hot ? c.amber() : skin.dim());
            Draw.text(g, font, GameText.resolve(NeuralManagerTexts.CLOCK.with(row.clockPercent())), left, ry + 28,
                    hot ? c.amber() : skin.dim());
            for (int k = 0; k < row.cards().size(); k++) {
                final int cy = ry + k / across * (NeuralManagerLayout.CARD_H + 4);
                if (cy + NeuralManagerLayout.CARD_H > y + h - 24) {
                    break;
                }
                final NeuralStatePayload.CardRow card = row.cards().get(k);
                final int cx = x + NeuralManagerLayout.cardX(k % across);
                final boolean free = card.model().isEmpty();
                g.fill(cx, cy, cx + NeuralManagerLayout.CARD_W, cy + NeuralManagerLayout.CARD_H,
                        free ? mixed(skin.panelBg(), c.freeCard()) : tileColour(card.tile()));
                Draw.outline(g, cx, cy, NeuralManagerLayout.CARD_W, NeuralManagerLayout.CARD_H, hot ? c.amber()
                        : c.edge());
                if (free) {
                    Draw.textCentered(g, font, GameText.resolve(NeuralManagerTexts.FREE),
                            cx + NeuralManagerLayout.CARD_W / 2, cy + 20, skin.dim());
                } else {
                    item(g, card.icon(), cx + 16, cy + 6);
                    if (!legend.contains(card.model())) {
                        legend.add(card.model());
                        legendTiles.add(tileColour(card.tile()));
                    }
                }
                Draw.textCentered(g, font, memory(card.vramMb()), cx + NeuralManagerLayout.CARD_W / 2, cy + 34,
                        skin.text());
            }
            ry += height;
        }
        int lx = left;
        for (int i = 0; i < legend.size(); i++) {
            g.fill(lx, y + h - 20, lx + 12, y + h - 10, legendTiles.get(i));
            Draw.text(g, font, legend.get(i), lx + 16, y + h - 19, skin.dim());
            lx += 24 + font.width(legend.get(i));
        }
    }

    /* An AI Rack's strip over its machines: its number, its CDU's water, its Power Shelf and its Interconnect. */
    private void rackStrip(final GuiGraphics g, final Font font, final int x, final int y, final int w,
                           final NeuralStatePayload.ServerRow row) {
        card(g, x, y, w, NeuralManagerLayout.BAR_H);
        final List<String> parts = new ArrayList<>();
        parts.add(GameText.resolve(NeuralManagerTexts.RACK.with(row.rack())));
        if (row.cooled() < 0) {
            parts.add(GameText.resolve(NeuralManagerTexts.NO_CDU));
        } else if (row.cooled() == 0) {
            parts.add(GameText.resolve(NeuralManagerTexts.CDU_IDLE));
        } else {
            // The water goes in as the plant's cold water and leaves as its hot water.
            parts.add(GameText.resolve(NeuralManagerTexts.CDU_WATER.with(celsius(CoolingWater.COLD.get()),
                    celsius(CoolingWater.HOT.get()))));
        }
        parts.add(GameText.resolve(row.shelf() > 0 ? NeuralManagerTexts.SHELF.with(row.shelf(), row.shelf())
                : NeuralManagerTexts.NO_SHELF.text()));
        parts.add(GameText.resolve(row.joined() > 0 ? NeuralManagerTexts.JOINED.with(row.joined())
                : NeuralManagerTexts.NO_SWITCH.text()));
        // In a narrow window the gaps close up first, then the words are drawn smaller, so every part still reads.
        int words = 0;
        for (final String part : parts) {
            words += font.width(part);
        }
        final int room = w - 16;
        final int gap = Math.max(STRIP_LEAST_GAP, Math.min(STRIP_GAP, (room - words) / (parts.size() - 1)));
        final float scale = Math.max(STRIP_LEAST_SCALE, Math.min(1F,
                (room - gap * (parts.size() - 1)) / (float) Math.max(1, words)));
        float px = x + 8;
        for (int i = 0; i < parts.size(); i++) {
            Draw.textScaled(g, font, parts.get(i), (int) px, y + 5, i == 0 ? skin.text() : skin.dim(), scale);
            px += font.width(parts.get(i)) * scale + gap;
        }
    }

    private static int celsius(final Fluid fluid) {
        return fluid.getFluidType().getTemperature() - 273;
    }

    /* Memory as a card's box and the page's heading read it: whole gigabytes, and terabytes past a thousand. */
    private static String memory(final long mb) {
        if (mb >= MB_A_TB) {
            return GameText.resolve(NeuralManagerTexts.TERABYTES.with(UnitFormatter.forCurrentLocale()
                    .decimal(mb / (double) MB_A_TB)));
        }
        return GameText.resolve(mb >= 1_024L ? NeuralManagerTexts.GIGABYTES.with(mb / 1_024L)
                : NeuralManagerTexts.MEGABYTES.with(mb));
    }

    /* What a model running on the computer runs on, as its row says it. */
    private static Text runsOn(final NeuralStatePayload.RunRow run) {
        final String memory = UnitFormatter.forCurrentLocale().compact(run.bytes(), Unit.BYTES);
        return switch (run.on()) {
            case NeuralStatePayload.RunRow.ON_HX1 -> NeuralManagerTexts.ON_HX1.text();
            case NeuralStatePayload.RunRow.ON_VRAM -> NeuralManagerTexts.ON_VRAM.with(memory);
            default -> NeuralManagerTexts.ON_NPU.with(memory);
        };
    }

    private void renderPc(final GuiGraphics g, final Font font, final int x, final int y, final int w, final int h,
                          final int mx, final int my) {
        final Colours c = PALETTE.get();
        final NeuralStatePayload.PcRow pc = data.pc();
        renderHeading(g, font, x, y, GameText.resolve(NeuralManagerTexts.THIS_PC),
                GameText.resolve(NeuralManagerTexts.THIS_PC_SUB));
        final int left = x + NeuralManagerLayout.left();
        final int cw = NeuralManagerLayout.contentW(w);
        final int top = y + NeuralManagerLayout.BAR_Y;
        final int third = (cw - 2 * NeuralManagerLayout.CARD_GAP) / 3;
        final String[][] cards = {
            {GameText.resolve(NeuralManagerTexts.NEURAL_PROCESSOR),
                GameText.resolve(NeuralManagerTexts.TOPS.with(pc.npuTops())),
                GameText.resolve(pc.npuCards() > 0 ? NeuralManagerTexts.IN_PROCESSOR_AND_CARDS.with(pc.npuCards())
                        : NeuralManagerTexts.IN_PROCESSOR.text())},
            {GameText.resolve(NeuralManagerTexts.HX1), pc.hx1().isEmpty() ? "-" : pc.hx1(),
                GameText.resolve(pc.hx1().isEmpty() ? NeuralManagerTexts.NO_HX1 : NeuralManagerTexts.CAST_IN)},
            {GameText.resolve(NeuralManagerTexts.SYSTEM_MEMORY),
                GameText.resolve(NeuralManagerTexts.OF_LOADED.with(pc.memoryUsedMb() / 1024 + " GB",
                        pc.memoryTotalMb() / 1024 + " GB")), GameText.resolve(NeuralManagerTexts.HOLDS_MODELS)}};
        for (int i = 0; i < 3; i++) {
            final int cx = left + i * (third + NeuralManagerLayout.CARD_GAP);
            card(g, cx, top, third, 40);
            Draw.text(g, font, cards[i][0], cx + 6, top + 4, skin.dim());
            Draw.text(g, font, cards[i][1], cx + 6, top + 15, skin.text());
            Draw.text(g, font, cards[i][2], cx + 6, top + 27, skin.dim());
        }
        final int runY = top + 48;
        card(g, left, runY, cw, 70);
        Draw.text(g, font, GameText.resolve(NeuralManagerTexts.RUNNING_HERE), left + 6, runY + 4, skin.text());
        Draw.text(g, font, GameText.resolve(NeuralManagerTexts.MODEL), left + 24, runY + 15, skin.dim());
        Draw.text(g, font, GameText.resolve(NeuralManagerTexts.ON), left + cw / 3, runY + 15, skin.dim());
        final String tokensHead = GameText.resolve(NeuralManagerTexts.TOKENS_SECOND);
        Draw.text(g, font, tokensHead, left + cw - 6 - font.width(tokensHead), runY + 15, skin.dim());
        int ry = runY + 27;
        for (final NeuralStatePayload.RunRow run : pc.running()) {
            if (ry > runY + 60) {
                break;
            }
            item(g, run.icon().startsWith(ModelIcons.ITEM) ? run.icon().substring(ModelIcons.ITEM.length())
                    : "minecraft:paper", left + 4, ry - 4);
            Draw.text(g, font, run.model(), left + 24, ry, skin.text());
            Draw.text(g, font, GameText.resolve(runsOn(run)), left + cw / 3, ry, skin.text());
            final String tokens = UnitFormatter.forCurrentLocale().compact(run.tokensPerSecond());
            Draw.text(g, font, tokens, left + cw - 6 - font.width(tokens), ry, c.green());
            ry += 11;
        }
        final int chartY = runY + 78;
        final int chartH = Math.max(40, Math.min(90, h - (chartY - y) - 40));
        card(g, left, chartY, cw / 2 - 4, chartH);
        Draw.text(g, font, GameText.resolve(NeuralManagerTexts.PC_TOKENS), left + 6, chartY + 4, skin.dim());
        areaChart(g, left + 6, chartY + 16, cw / 2 - 16, chartH - 22, pc.tokensHour().isEmpty() ? data.tokensHour()
                : pc.tokensHour());
        card(g, left + cw / 2 + 4, chartY, cw / 2 - 4, chartH);
        Draw.text(g, font, GameText.resolve(NeuralManagerTexts.HOW_IT_RUNS), left + cw / 2 + 10, chartY + 4,
                skin.text());
        final List<String> note = wrap(font, GameText.resolve(NeuralManagerTexts.HOW_IT_RUNS_NOTE), cw / 2 - 20);
        for (int i = 0; i < note.size() && chartY + 16 + i * 10 < chartY + chartH - 8; i++) {
            Draw.text(g, font, note.get(i), left + cw / 2 + 10, chartY + 16 + i * 10, skin.dim());
        }
        final int by = chartY + chartH + 8;
        button(g, font, left, by, 90, NeuralManagerTexts.LOAD_A_MODEL);
        button(g, font, left + 96, by, 96, NeuralManagerTexts.GENERATE_HERE);
        button(g, font, left + 198, by, 130, NeuralManagerTexts.CAST_AT_LITHOGRAPHY);
    }

    /* ---------------------------------------------------------------- the classic face -------------------- */

    private void renderClassic(final GuiGraphics g, final Font font, final int x, final int y, final int w,
                               final int h, final int mx, final int my) {
        Draw.text(g, font, GameText.resolve(NeuralManagerTexts.MENU), x + 4, y + 2, skin.text());
        final int[] tree = NeuralManagerLayout.classicTree(w, h);
        g.fill(x + tree[0], y + tree[1], x + tree[0] + tree[2], y + tree[1] + tree[3], skin.fieldBg());
        skin.panel(g, x + tree[0], y + tree[1], tree[2], tree[3]);
        Draw.text(g, font, data.network(), x + tree[0] + 3, y + tree[1] + 3, skin.text());
        final TextKey[] nodes = {NeuralManagerTexts.MODELS, NeuralManagerTexts.DATASETS, NeuralManagerTexts.TRAININGS,
            NeuralManagerTexts.SERVERS};
        for (int i = 0; i < nodes.length; i++) {
            final int ny = y + tree[1] + 15 + i * NeuralManagerLayout.CLASSIC_ROW_H;
            if (page == i + 1) {
                g.fill(x + tree[0] + 8, ny - 1, x + tree[0] + tree[2] - 2, ny + 8, skin.listSelect());
            }
            Draw.text(g, font, GameText.resolve(nodes[i]), x + tree[0] + 10, ny, skin.text());
        }
        final int[] list = NeuralManagerLayout.classicList(w, h);
        g.fill(x + list[0], y + list[1], x + list[0] + list[2], y + list[1] + list[3], skin.fieldBg());
        skin.panel(g, x + list[0], y + list[1], list[2], list[3]);
        final int[] cols = {list[0] + 2, list[0] + list[2] * 35 / 100, list[0] + list[2] * 50 / 100,
            list[0] + list[2] * 65 / 100};
        final TextKey[] heads = {NeuralManagerTexts.NAME, NeuralManagerTexts.KIND, NeuralManagerTexts.KNOWS,
            NeuralManagerTexts.WHERE};
        for (int i = 0; i < heads.length; i++) {
            Draw.text(g, font, GameText.resolve(heads[i]), x + cols[i] + 2, y + list[1] + 2, skin.text());
        }
        final List<NeuralStatePayload.ModelRow> rows = data.models();
        selected = rows.isEmpty() ? 0 : Math.max(0, Math.min(rows.size() - 1, selected));
        for (int i = 0; i < rows.size(); i++) {
            final int ry = y + list[1] + 14 + i * NeuralManagerLayout.CLASSIC_ROW_H;
            if (ry > y + list[1] + list[3] - 34) {
                break;
            }
            final NeuralStatePayload.ModelRow row = rows.get(i);
            final boolean chosen = i == selected;
            if (chosen) {
                g.fill(x + list[0] + 1, ry - 1, x + list[0] + list[2] - 1, ry + 9, skin.listSelect());
            }
            final int ink = chosen ? PALETTE.get().chosenInk() : skin.text();
            Draw.text(g, font, row.name(), x + cols[0] + 2, ry, ink);
            Draw.text(g, font, row.architecture().toUpperCase(Locale.ROOT), x + cols[1] + 2, ry, ink);
            Draw.text(g, font, row.known().isEmpty() ? "-" : row.known().getFirst().bp() / 100 + "%", x + cols[2] + 2,
                    ry, ink);
            Draw.text(g, font, row.loadedOn().isEmpty() ? GameText.resolve(NeuralManagerTexts.ON_DISK)
                    : GameText.resolve(NeuralManagerTexts.LOADED_ON.with(row.loadedOn())), x + cols[3] + 2, ry, ink);
        }
        if (!rows.isEmpty()) {
            final NeuralStatePayload.ModelRow row = rows.get(selected);
            final String knows = row.known().isEmpty() ? "-" : shortItem(row.known().getFirst().item());
            Draw.text(g, font, GameText.resolve(NeuralManagerTexts.CLASSIC_DETAIL.with(row.name(), knows,
                    UnitFormatter.forCurrentLocale().compact(row.bytes(), Unit.BYTES))), x + list[0] + 3,
                    y + list[1] + list[3] - 24, skin.text());
            Draw.text(g, font, GameText.resolve(NeuralManagerTexts.CLASSIC_TRAINED_ON.with(
                    row.lineage().isEmpty() ? 0 : row.lineage().size(), row.syntheticBp() == 0
                            ? GameText.resolve(NeuralManagerTexts.NON_SYNTHETIC)
                            : GameText.resolve(NeuralManagerTexts.SYNTHETIC_SHARE.with(row.syntheticBp() / 100)))),
                    x + list[0] + 3, y + list[1] + list[3] - 13, skin.text());
        }
        final int[] t = NeuralManagerLayout.classicTraining(w, h);
        Draw.text(g, font, GameText.resolve(NeuralManagerTexts.TRAINING), x + t[0] + 4, y + t[1], skin.text());
        g.fill(x + t[0] + 50, y + t[1] + 4, x + t[0] + t[2], y + t[1] + 5, skin.edge());
        if (!data.trainings().isEmpty()) {
            final NeuralStatePayload.TrainingRow tr = data.trainings().getFirst();
            Draw.text(g, font, tr.model() + " / " + tr.dataset(), x + t[0] + 4, y + t[1] + 12, skin.text());
            g.fill(x + t[0] + 4, y + t[1] + 23, x + t[0] + t[2] - 4, y + t[1] + 33, skin.fieldBg());
            skin.panel(g, x + t[0] + 4, y + t[1] + 23, t[2] - 8, 10);
            final int filled = (t[2] - 10) * tr.permille() / 1_000;
            for (int bx = 0; bx + 5 <= filled; bx += 6) {
                g.fill(x + t[0] + 6 + bx, y + t[1] + 25, x + t[0] + 10 + bx, y + t[1] + 31, skin.accent());
            }
            Draw.text(g, font, GameText.resolve(NeuralManagerTexts.CLASSIC_PROGRESS.with(tr.permille() / 10,
                    duration(tr.ticksLeft()), duration(tr.checkpointEvery()))), x + t[0] + 4, y + t[1] + 37,
                    skin.text());
        } else {
            Draw.text(g, font, GameText.resolve(NeuralManagerTexts.NO_TRAINING), x + t[0] + 4, y + t[1] + 12,
                    skin.dim());
        }
        final TextKey[] buttons = {NeuralManagerTexts.GENERATE, NeuralManagerTexts.TRAIN, NeuralManagerTexts.SAMPLE,
            NeuralManagerTexts.LOAD, NeuralManagerTexts.UNLOAD};
        for (int i = 0; i < buttons.length; i++) {
            final int[] b = NeuralManagerLayout.classicButton(i, h);
            skin.button(g, font, x + b[0], y + b[1], b[2], b[3], GameText.resolve(buttons[i])
                            + (i < 3 ? "..." : ""), inside(mx, my, b[0], b[1], b[2], b[3]), false, false);
        }
        final int sy = y + h - NeuralManagerLayout.CLASSIC_STATUS_H;
        skin.panel(g, x, sy, w, NeuralManagerLayout.CLASSIC_STATUS_H);
        Draw.text(g, font, GameText.resolve(NeuralManagerTexts.CLASSIC_STATUS.with(data.models().size(),
                data.trainings().size())), x + 3, sy + 2, skin.text());
        if (!data.framework().isEmpty()) {
            final String framework = GameText.resolve(NeuralManagerTexts.FRAMEWORK_STATUS.with(data.framework()));
            Draw.text(g, font, framework, x + w - 4 - font.width(framework), sy + 2, skin.text());
        }
    }

    private void clickClassic(final int mx, final int my) {
        final int[] tree = NeuralManagerLayout.classicTree(width, height);
        if (inside(mx, my, tree[0], tree[1], tree[2], tree[3])) {
            final int row = (my - tree[1] - 15) / NeuralManagerLayout.CLASSIC_ROW_H;
            if (row >= 0 && row < 4) {
                page = row + 1;
            }
            return;
        }
        final int[] list = NeuralManagerLayout.classicList(width, height);
        if (inside(mx, my, list[0], list[1] + 14, list[2], list[3] - 48)) {
            selected = (my - list[1] - 14) / NeuralManagerLayout.CLASSIC_ROW_H;
            return;
        }
        for (int i = 0; i < 5; i++) {
            final int[] b = NeuralManagerLayout.classicButton(i, height);
            if (inside(mx, my, b[0], b[1], b[2], b[3])) {
                switch (i) {
                    case 0 -> open(Dialog.GENERATE);
                    case 1 -> open(Dialog.TRAIN);
                    case 2 -> open(Dialog.SAMPLE);
                    case 3 -> open(Dialog.LOAD);
                    default -> unloadSelected();
                }
            }
        }
    }

    /* ---------------------------------------------------------------- clicks on the rich pages ------------ */

    private void clickModels(final int mx, final int my) {
        final List<NeuralStatePayload.ModelRow> rows = shownModels();
        final int[] list = NeuralManagerLayout.modelsList(width, height);
        if (rows.isEmpty()) {
            if (inside(mx, my, list[0], list[1] + 18, 110, NeuralManagerLayout.BUTTON_H)) {
                open(Dialog.CREATE);
            }
            return;
        }
        if (mx >= list[0] && mx < list[0] + list[2]) {
            for (int i = 0; i < rows.size(); i++) {
                if (my >= NeuralManagerLayout.modelRowY(i)
                        && my < NeuralManagerLayout.modelRowY(i) + NeuralManagerLayout.MODEL_ROW_H) {
                    selected = i;
                }
            }
            return;
        }
        final NeuralStatePayload.ModelRow row = rows.get(Math.min(selected, rows.size() - 1));
        final int[] p = NeuralManagerLayout.modelPanel(width, height);
        for (final PanelButton each : panelButtons(Minecraft.getInstance().font, p, row)) {
            if (!inside(mx, my, each.x(), each.y(), each.w(), NeuralManagerLayout.BUTTON_H)) {
                continue;
            }
            if (each.label() == NeuralManagerTexts.FINE_TUNE) {
                send(NeuralRequestPayload.FINE_TUNE, row.id());
            } else if (each.label() == NeuralManagerTexts.DELETE) {
                send(NeuralRequestPayload.DELETE, row.id());
            } else if (each.label() == NeuralManagerTexts.RENAME) {
                open(Dialog.RENAME);
            } else if (row.loadedOn().isEmpty()) {
                open(Dialog.LOAD);
            } else {
                send(NeuralRequestPayload.UNLOAD, row.id(), row.loadedOn().split(", ")[0]);
            }
            return;
        }
    }

    private void clickDatasets(final int mx, final int my) {
        int ry = NeuralManagerLayout.datasetRowY(0);
        final int rows = data.datasets().isEmpty() ? 0 : data.datasets().size();
        ry += data.datasets().isEmpty() ? 20 : 0;
        for (int i = 0; i < rows; i++) {
            if (ry + NeuralManagerLayout.DATASET_ROW_H > height - 70) {
                break;
            }
            ry += NeuralManagerLayout.DATASET_ROW_H + 4;
        }
        ry += 4;
        final Font font = Minecraft.getInstance().font;
        final int[] row = buttons(font, NeuralManagerLayout.left(), DATASET_BUTTONS);
        final Dialog[] opens = {Dialog.SAMPLE, Dialog.CREATE, Dialog.TRAIN};
        for (int i = 0; i < DATASET_BUTTONS.length; i++) {
            if (inside(mx, my, row[i], ry, buttonW(font, DATASET_BUTTONS[i]), NeuralManagerLayout.BUTTON_H)) {
                open(opens[i]);
                return;
            }
        }
    }

    private void clickTrainings(final int mx, final int my) {
        final int left = NeuralManagerLayout.left();
        final int top = NeuralManagerLayout.CONTENT_Y;
        if (data.trainings().isEmpty()) {
            if (inside(mx, my, left, top + 20, 96, NeuralManagerLayout.BUTTON_H)) {
                open(Dialog.TRAIN);
            }
            return;
        }
        final int chartH = Math.min(150, height - (top + 38) - 40);
        final int by = top + 38 + chartH + 8;
        final NeuralStatePayload.TrainingRow t = data.trainings().get(Math.min(selected,
                data.trainings().size() - 1));
        if (inside(mx, my, left, by, 96, NeuralManagerLayout.BUTTON_H)) {
            open(Dialog.TRAIN);
        } else if (inside(mx, my, left + 102, by, 60, NeuralManagerLayout.BUTTON_H)) {
            send(NeuralRequestPayload.PAUSE, t.id());
        } else if (inside(mx, my, left + 168, by, 50, NeuralManagerLayout.BUTTON_H)) {
            send(NeuralRequestPayload.STOP, t.id());
        } else if (inside(mx, my, left, top, NeuralManagerLayout.contentW(width), 30)) {
            selected = (selected + 1) % data.trainings().size();
        }
    }

    private void clickPc(final int mx, final int my) {
        final int top = NeuralManagerLayout.BAR_Y;
        final int chartY = top + 48 + 78;
        final int chartH = Math.max(40, Math.min(90, height - chartY - 40));
        final int by = chartY + chartH + 8;
        final int left = NeuralManagerLayout.left();
        if (inside(mx, my, left, by, 90, NeuralManagerLayout.BUTTON_H)) {
            open(Dialog.LOAD);
        } else if (inside(mx, my, left + 96, by, 96, NeuralManagerLayout.BUTTON_H)) {
            open(Dialog.GENERATE);
        }
    }

    /* ---------------------------------------------------------------- dialogs ----------------------------- */

    /*
     * The state just sent in the old one's place. A dialog left open goes on about what it was opened for: each thing
     * chosen in it is found again in the new lists by its name, and one that is gone falls back to the first choice.
     */
    private void take(final NeuralStatePayload now) {
        final NeuralStatePayload before = data;
        if (before == null || dialog == Dialog.NONE) {
            data = now;
            return;
        }
        final NeuralStatePayload.ModelRow model = selectedModel();
        data = now;
        final List<String> models = ids(before);
        switch (dialog) {
            case GENERATE -> {
                choices[0] = again(models, ids(now), choices[0], 1);
                choices[1] = again(before.stores(), now.stores(), choices[1], 1);
            }
            case TRAIN -> {
                choices[0] = again(models, ids(now), choices[0], 0);
                choices[1] = again(before.machines(), now.machines(), choices[1], 1);
            }
            case SAMPLE -> choices[0] = again(before.stores(), now.stores(), choices[0], 1);
            case LOAD -> choices[1] = again(before.machines(), now.machines(), choices[1], 0);
            default -> { }
        }
        if (model == null) {
            return;
        }
        final List<NeuralStatePayload.ModelRow> rows = face == Face.RICH ? shownModels() : now.models();
        final int at = rows.stream().map(NeuralStatePayload.ModelRow::id).toList().indexOf(model.id());
        if (at >= 0) {
            selected = at;
        } else if (dialog == Dialog.RENAME || dialog == Dialog.LOAD) {
            // The model it was about is gone, and it is never to be done to the one now in its place.
            dialog = Dialog.NONE;
            fields.clear();
        }
    }

    private static List<String> ids(final NeuralStatePayload state) {
        return state.models().stream().map(NeuralStatePayload.ModelRow::id).toList();
    }

    /* Where what {@code choice} named is in the list now, {@code own} choices of the dialog standing before it. */
    private static int again(final List<String> before, final List<String> now, final int choice, final int own) {
        final int at = choice - own;
        return at < 0 || at >= before.size() ? 0 : Math.max(0, now.indexOf(before.get(at)) + own);
    }

    private void open(final Dialog which) {
        dialog = which;
        choices = new int[4];
        fields.clear();
        iconTab = 0;
        iconChoice = 0;
        tileChoice = 0;
        final NeuralStatePayload.ModelRow model = selectedModel();
        switch (which) {
            case GENERATE -> {
                choices[0] = model == null ? 0 : data.models().indexOf(model) + 1;
                fields.add(field(model == null || model.known().isEmpty() ? "minecraft:diamond"
                        : model.known().getFirst().item()));
                fields.add(field("64"));
            }
            case TRAIN -> {
                choices[0] = model == null ? 0 : Math.max(0, data.models().indexOf(model));
                fields.add(field(data.datasets().isEmpty() ? "" : data.datasets().getFirst().path()));
                fields.add(field("10"));
            }
            case SAMPLE -> {
                fields.add(field("minecraft:diamond"));
                fields.add(field("64"));
                fields.add(field("datasets/diamond.ds"));
            }
            case CREATE -> {
                choices[0] = ARCHITECTURES.indexOf(Architecture.MLP);
                fields.add(field(GameText.resolve(NeuralManagerTexts.NEW_MODEL_NAME)));
                fields.add(field("100000"));
                fields.add(field("4096"));
                fields.add(field("models/new-model.mdl"));
            }
            case RENAME -> fields.add(field(model == null ? "" : model.name()));
            default -> { }
        }
    }

    private void clickDialog(final int mx, final int my, final double rawX, final double rawY, final int button) {
        final int[] box = NeuralManagerLayout.dialogBox(width, height);
        final int bx = mx - box[0];
        final int by = my - box[1];
        final int okX = box[2] - NeuralManagerLayout.PAD - 2 * 84 - 6;
        final int okY = box[3] - NeuralManagerLayout.PAD - NeuralManagerLayout.BUTTON_H;
        if (inside(bx, by, okX + 90, okY, 84, NeuralManagerLayout.BUTTON_H)
                || inside(bx, by, box[2] - 14, 2, 12, 12)) {
            dialog = Dialog.NONE;
            fields.clear();
            return;
        }
        if (inside(bx, by, okX, okY, 84, NeuralManagerLayout.BUTTON_H)) {
            confirm();
            return;
        }
        final int fx = NeuralManagerLayout.PAD + NeuralManagerLayout.FIELD_LABEL_W;
        final int fw = NeuralManagerLayout.dialogFieldW(box[2]);
        for (int i = 0; i < dialog.choiceRows; i++) {
            if (inside(bx, by, fx, NeuralManagerLayout.dialogFieldY(i), fw, NeuralManagerLayout.FIELD_H)) {
                choices[i] = (choices[i] + 1) % Math.max(1, choiceCount(i));
                return;
            }
        }
        for (final TextField field : fields) {
            field.mouseClicked(rawX, rawY, button);
        }
        if (dialog == Dialog.RENAME) {
            clickRenameGrid(bx, by);
        }
    }

    /* What the dialog's OK asks of the computer. */
    private void confirm() {
        final NeuralStatePayload.ModelRow model = selectedModel();
        switch (dialog) {
            case GENERATE -> send(NeuralRequestPayload.GENERATE, choices[0] == 0 ? ""
                            : data.models().get(choices[0] - 1).path(), value(0), value(1),
                    choices[1] == 0 ? "" : data.stores().get(choices[1] - 1), PRIORITIES[choices[2]]);
            case TRAIN -> send(NeuralRequestPayload.TRAIN, data.models().isEmpty() ? ""
                            : data.models().get(Math.min(choices[0], data.models().size() - 1)).path(), value(0),
                    choices[1] == 0 ? "" : data.machines().get(choices[1] - 1), value(1));
            case SAMPLE -> send(NeuralRequestPayload.SAMPLE, value(0), value(1),
                    choices[0] == 0 ? "" : data.stores().get(choices[0] - 1), value(2));
            case CREATE -> {
                send(NeuralRequestPayload.CREATE, value(0), ModelIcons.ITEM + "minecraft:diamond", TILES[0],
                        ARCHITECTURES.get(choices[0]).serializedName(), value(1), value(2), value(3));
                dialog = Dialog.CREATING;
                return;
            }
            case RENAME -> {
                if (model != null) {
                    final String icon = iconTab == 0
                            ? ModelIcons.ITEM + BuiltInRegistries.ITEM.getKey(ICON_ITEMS[iconChoice])
                            : ModelIcons.SYMBOL + SYMBOLS[iconChoice % SYMBOLS.length];
                    send(NeuralRequestPayload.RENAME, model.id(), value(0), icon, TILES[tileChoice]);
                }
            }
            case LOAD -> {
                if (model != null && !data.machines().isEmpty()) {
                    send(NeuralRequestPayload.LOAD, model.id(), data.machines().get(Math.min(choices[1],
                            data.machines().size() - 1)));
                }
            }
            default -> { }
        }
        dialog = Dialog.NONE;
        fields.clear();
    }

    private void renderGenerateFoot(final GuiGraphics g, final Font font, final int bx, final int by,
                                    final int[] box) {
        final Colours c = PALETTE.get();
        final int y0 = by + NeuralManagerLayout.dialogFieldY(5) + 4;
        g.fill(bx + 10, y0, bx + box[2] - 10, y0 + 12, c.tint());
        Draw.text(g, font, GameText.resolve(NeuralManagerTexts.WHAT_IT_TAKES), bx + 14, y0 + 2, skin.text());
        final long amount = parse(value(1), 64L);
        final NeuralStatePayload.ModelRow model = choices[0] == 0 ? selectedModel()
                : data.models().get(choices[0] - 1);
        final int accuracy = model == null ? 0 : model.known().stream().filter(k -> k.item().equals(value(0)))
                .mapToInt(NeuralStatePayload.KnownRow::bp).findFirst().orElse(0);
        final long good = amount * accuracy / 10_000L;
        Draw.text(g, font, GameText.resolve(NeuralManagerTexts.GOOD), bx + 14, y0 + 16, skin.dim());
        Draw.text(g, font, GameText.resolve(NeuralManagerTexts.GOOD_LINE.with(
                UnitFormatter.forCurrentLocale().compact(good), shortItem(value(0)), accuracy / 100)),
                bx + 100, y0 + 16, c.green());
        Draw.text(g, font, GameText.resolve(NeuralManagerTexts.MISSES), bx + 14, y0 + 28, skin.dim());
        Draw.text(g, font, GameText.resolve(NeuralManagerTexts.MISSES_LINE.with(
                UnitFormatter.forCurrentLocale().compact(amount - good))), bx + 100, y0 + 28, c.amber());
        Draw.text(g, font, GameText.resolve(NeuralManagerTexts.INTO_NOTE), bx + 14, y0 + 44, skin.dim());
    }

    private void renderRenameFoot(final GuiGraphics g, final Font font, final int bx, final int by, final int[] box,
                                  final int mouseX, final int mouseY) {
        final Colours c = PALETTE.get();
        final NeuralStatePayload.ModelRow model = selectedModel();
        if (model == null) {
            return;
        }
        Draw.text(g, font, GameText.resolve(NeuralManagerTexts.KEEPS_NAME.with(model.file())),
                bx + NeuralManagerLayout.PAD + NeuralManagerLayout.FIELD_LABEL_W, by + 52, skin.dim());
        final int gy = by + 66;
        Draw.text(g, font, GameText.resolve(NeuralManagerTexts.ITEMS), bx + 12, gy, iconTab == 0 ? skin.text()
                : skin.dim());
        Draw.text(g, font, GameText.resolve(NeuralManagerTexts.SYMBOLS), bx + 60, gy, iconTab == 1 ? skin.text()
                : skin.dim());
        for (int i = 0; i < (iconTab == 0 ? ICON_ITEMS.length : SYMBOLS.length); i++) {
            final int cx = bx + 12 + (i % 6) * 26;
            final int cy = gy + 12 + (i / 6) * 26;
            g.fill(cx, cy, cx + 24, cy + 24, mixed(skin.panelBg(), c.iconCell()));
            if (i == iconChoice) {
                Draw.outline(g, cx, cy, 24, 24, c.accent());
            }
            if (iconTab == 0) {
                g.renderItem(new ItemStack(ICON_ITEMS[i]), cx + 4, cy + 4);
            } else {
                Draw.textCentered(g, font, SYMBOLS[i].substring(0, 1).toUpperCase(Locale.ROOT), cx + 12, cy + 8,
                        c.accent());
            }
        }
        Draw.text(g, font, GameText.resolve(NeuralManagerTexts.ANY_ITEM), bx + 12, gy + 66, skin.dim());
        Draw.text(g, font, GameText.resolve(NeuralManagerTexts.TILE), bx + 12, gy + 82, skin.text());
        for (int i = 0; i < TILES.length; i++) {
            final int tx = bx + 40 + i * 18;
            g.fill(tx, gy + 80, tx + 14, gy + 92, tileColour(TILES[i]));
            if (i == tileChoice) {
                Draw.outline(g, tx - 1, gy + 79, 16, 14, c.accent());
            }
        }
        final int px = bx + box[2] / 2 + 10;
        Draw.text(g, font, GameText.resolve(NeuralManagerTexts.PREVIEW), px, gy, skin.dim());
        card(g, px, gy + 12, box[2] / 2 - 22, 52);
        g.fill(px + 6, gy + 18, px + 30, gy + 42, tileColour(TILES[tileChoice]));
        if (iconTab == 0) {
            g.renderItem(new ItemStack(ICON_ITEMS[iconChoice]), px + 10, gy + 22);
        }
        Draw.text(g, font, value(0), px + 36, gy + 18, skin.text());
        Draw.text(g, font, model.file(), px + 36, gy + 29, skin.dim());
        Draw.text(g, font, architectureLine(model), px + 36, gy + 40, skin.dim());
    }

    private void clickRenameGrid(final int bx, final int by) {
        final int gy = 66;
        if (inside(bx, by, 12, gy, 40, 10)) {
            iconTab = 0;
            iconChoice = 0;
            return;
        }
        if (inside(bx, by, 60, gy, 50, 10)) {
            iconTab = 1;
            iconChoice = 0;
            return;
        }
        final int count = iconTab == 0 ? ICON_ITEMS.length : SYMBOLS.length;
        for (int i = 0; i < count; i++) {
            if (inside(bx, by, 12 + (i % 6) * 26, gy + 12 + (i / 6) * 26, 24, 24)) {
                iconChoice = i;
                return;
            }
        }
        for (int i = 0; i < TILES.length; i++) {
            if (inside(bx, by, 40 + i * 18, gy + 80, 14, 12)) {
                tileChoice = i;
                return;
            }
        }
    }

    /* The terminal that writes a new model's weights, while its creation runs. */
    private void renderCreating(final GuiGraphics g, final Font font, final int bx, final int by, final int[] box) {
        final Colours c = PALETTE.get();
        final NeuralStatePayload.ModelRow made = data.models().stream().filter(m -> !m.made())
                .reduce((first, second) -> second).orElse(null);
        final int tx = bx + 10;
        final int ty = by + 20;
        final int tw = box[2] - 20;
        final int th = box[3] - 110;
        g.fill(tx, ty, tx + tw, ty + th, c.terminal());
        if (made == null) {
            Draw.text(g, font, "> " + GameText.resolve(NeuralManagerTexts.ASKING), tx + 4, ty + 4, c.terminalInk());
            return;
        }
        Draw.text(g, font, "> " + GameText.resolve(NeuralManagerTexts.CREATING_LINE.with(made.file(),
                made.architecture().toUpperCase(Locale.ROOT), UnitFormatter.forCurrentLocale().compact(
                        made.parameters()), UnitFormatter.forCurrentLocale().compact(made.bytes(), Unit.BYTES))),
                tx + 4, ty + 4, skin.dim());
        final int lines = Math.max(1, (th - 20) / 10);
        final int written = Math.max(1, made.writtenPermille() * lines / 1_000);
        for (int i = 0; i < written && i < lines; i++) {
            Draw.text(g, font, weightsLine(made.id().hashCode() + i * 31), tx + 10, ty + 16 + i * 10,
                    c.terminalInk());
        }
        final int barY = ty + th + 8;
        g.fill(tx, barY, tx + tw, barY + 8, c.tint());
        g.fill(tx, barY, tx + tw * made.writtenPermille() / 1_000, barY + 8, c.accent());
        Draw.text(g, font, GameText.resolve(NeuralManagerTexts.WRITTEN.with(
                UnitFormatter.forCurrentLocale().compact(made.bytes() * made.writtenPermille() / 1_000, Unit.BYTES),
                UnitFormatter.forCurrentLocale().compact(made.bytes(), Unit.BYTES), made.writtenPermille() / 10)),
                tx, barY + 12, skin.text());
        final List<String> note = wrap(font, GameText.resolve(NeuralManagerTexts.CREATING_NOTE), tw);
        for (int i = 0; i < Math.min(3, note.size()); i++) {
            Draw.text(g, font, note.get(i), tx, barY + 26 + i * 10, skin.dim());
        }
    }

    /* ---------------------------------------------------------------- helpers ----------------------------- */

    private void ask() {
        lastAsk = Util.getMillis();
        PacketDistributor.sendToServer(new NeuralRequestPayload(host, NeuralRequestPayload.LOOK, List.of()));
    }

    private void send(final int action, final String... args) {
        lastAsk = Util.getMillis();
        PacketDistributor.sendToServer(new NeuralRequestPayload(host, action, List.of(args)));
    }

    private int pages() {
        return data != null && data.pc().present() ? PAGES.length : PAGES.length - 1;
    }

    private List<NeuralStatePayload.ModelRow> shownModels() {
        final String wanted = search.value().strip().toLowerCase(Locale.ROOT);
        if (wanted.isEmpty()) {
            return data.models();
        }
        return data.models().stream().filter(m -> m.name().toLowerCase(Locale.ROOT).contains(wanted)
                || m.file().toLowerCase(Locale.ROOT).contains(wanted)).toList();
    }

    @Nullable
    private NeuralStatePayload.ModelRow selectedModel() {
        if (data == null || data.models().isEmpty()) {
            return null;
        }
        final List<NeuralStatePayload.ModelRow> rows = face == Face.RICH ? shownModels() : data.models();
        return rows.isEmpty() ? null : rows.get(Math.max(0, Math.min(rows.size() - 1, selected)));
    }

    private void unloadSelected() {
        final NeuralStatePayload.ModelRow model = selectedModel();
        if (model != null && !model.loadedOn().isEmpty()) {
            send(NeuralRequestPayload.UNLOAD, model.id(), model.loadedOn().split(", ")[0]);
        }
    }

    private String choiceText(final int row) {
        return switch (dialog) {
            case GENERATE -> switch (row) {
                case 0 -> choices[0] == 0 ? GameText.resolve(NeuralManagerTexts.ANY_MODEL)
                        : data.models().get(choices[0] - 1).name();
                case 1 -> choices[1] == 0 ? GameText.resolve(NeuralManagerTexts.THE_NETWORK)
                        : data.stores().get(choices[1] - 1);
                default -> PRIORITIES[choices[2]];
            };
            case TRAIN -> row == 0 ? (data.models().isEmpty() ? "-"
                    : data.models().get(Math.min(choices[0], data.models().size() - 1)).name())
                    : choices[1] == 0 ? GameText.resolve(NeuralManagerTexts.THE_FASTEST)
                    : data.machines().get(choices[1] - 1);
            case SAMPLE -> choices[0] == 0 ? GameText.resolve(NeuralManagerTexts.EVERY_SERVER)
                    : data.stores().get(choices[0] - 1);
            case CREATE -> ARCHITECTURES.get(choices[0]).serializedName().toUpperCase(Locale.ROOT);
            case LOAD -> row == 0 ? (selectedModel() == null ? "-" : selectedModel().name())
                    : data.machines().isEmpty() ? "-" : data.machines().get(Math.min(choices[1],
                            data.machines().size() - 1));
            default -> "";
        };
    }

    private int choiceCount(final int row) {
        return switch (dialog) {
            case GENERATE -> row == 0 ? data.models().size() + 1 : row == 1 ? data.stores().size() + 1
                    : PRIORITIES.length;
            case TRAIN -> row == 0 ? data.models().size() : data.machines().size() + 1;
            case SAMPLE -> data.stores().size() + 1;
            case CREATE -> ARCHITECTURES.size();
            case LOAD -> row == 0 ? 1 : data.machines().size();
            default -> 1;
        };
    }

    private TextField field(final String value) {
        final TextField field = new TextField(NeuralRequestPayload.MOST_CHARS);
        field.set(value);
        return field;
    }

    private String value(final int index) {
        return index < fields.size() ? fields.get(index).value().strip() : "";
    }

    private void button(final GuiGraphics g, final Font font, final int x, final int y, final int w,
                        final TextKey label) {
        skin.button(g, font, x, y, w, NeuralManagerLayout.BUTTON_H, GameText.resolve(label), false, false, false);
    }

    private void card(final GuiGraphics g, final int x, final int y, final int w, final int h) {
        final Colours c = PALETTE.get();
        g.fill(x, y, x + w, y + h, skin.isDark() ? skin.panelBg() : c.ground());
        Draw.outline(g, x, y, w, h, skin.isDark() ? skin.edge() : c.edge());
    }

    private void bigCard(final GuiGraphics g, final Font font, final int x, final int y, final String head,
                         final String big, final String foot) {
        // Tight enough that the foot clears the card's edge in the smallest window the layout allows.
        Draw.text(g, font, head, x + 6, y + 4, skin.dim());
        Draw.textScaled(g, font, big, x + 6, y + 14, skin.text(), 1.4F);
        Draw.text(g, font, foot, x + 6, y + 27, skin.dim());
    }

    private void tag(final GuiGraphics g, final Font font, final int right, final int y,
                     final NeuralStatePayload.ModelRow row) {
        final Colours c = PALETTE.get();
        final String text;
        final int ink;
        final int ground;
        if (!row.made()) {
            text = GameText.resolve(NeuralManagerTexts.CREATING.with(row.writtenPermille() / 10));
            ink = c.accent();
            ground = c.tint();
        } else if (row.collapsed()) {
            text = GameText.resolve(NeuralManagerTexts.COLLAPSED);
            ink = c.chosenInk();
            ground = c.red();
        } else if (row.known().isEmpty()) {
            text = GameText.resolve(NeuralManagerTexts.NOT_TRAINED);
            ink = skin.dim();
            ground = mixed(skin.panelBg(), c.quietChip());
        } else if (row.forecasts()) {
            text = GameText.resolve(NeuralManagerTexts.FORECAST);
            ink = skin.dim();
            ground = mixed(skin.panelBg(), c.quietChip());
        } else if (row.syntheticBp() > 0) {
            text = GameText.resolve(NeuralManagerTexts.SYNTH.with(row.syntheticBp() / 100));
            ink = c.amber();
            ground = mixed(c.wash(), c.amber());
        } else {
            text = GameText.resolve(NeuralManagerTexts.NON_SYNTHETIC);
            ink = c.green();
            ground = mixed(c.wash(), c.green());
        }
        final int w = font.width(text) + 8;
        g.fill(right - w, y, right, y + 11, ground);
        Draw.text(g, font, text, right - w + 4, y + 2, ink);
    }

    private void tile(final GuiGraphics g, final String icon, final String tile, final int x, final int y) {
        g.fill(x, y, x + 28, y + 28, tileColour(tile));
        g.renderItem(new ItemStack(iconItem(icon)), x + 6, y + 6);
    }

    private void item(final GuiGraphics g, final String id, final int x, final int y) {
        final Item item = ModelIcons.itemOf(id);
        if (item != Items.AIR) {
            g.renderItem(new ItemStack(item), x, y);
        }
    }

    private void renderItemScaled(final GuiGraphics g, final Item item, final int x, final int y, final float scale) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0F);
        g.pose().scale(scale, scale, 1F);
        g.renderItem(new ItemStack(item), 0, 0);
        g.pose().popPose();
    }

    private void share(final GuiGraphics g, final int x, final int y, final int w, final int syntheticBp) {
        final Colours c = PALETTE.get();
        final int red = (int) ((long) w * Math.max(0, Math.min(10_000, syntheticBp)) / 10_000L);
        g.fill(x, y, x + w - red, y + 6, c.green());
        g.fill(x + w - red, y, x + w, y + 6, c.red());
    }

    private int shareColour(final int syntheticBp) {
        final Colours c = PALETTE.get();
        return syntheticBp >= 5_000 ? c.red() : syntheticBp > 0 ? c.amber() : c.green();
    }

    private void areaChart(final GuiGraphics g, final int x, final int y, final int w, final int h,
                           final List<Long> minutes) {
        final Colours c = PALETTE.get();
        if (minutes.isEmpty() || w <= 0 || h <= 0) {
            return;
        }
        long most = 1L;
        for (final long minute : minutes) {
            most = Math.max(most, minute);
        }
        for (int px = 0; px < w; px++) {
            final int at = Math.min(minutes.size() - 1, px * minutes.size() / Math.max(1, w));
            final int top = h - (int) (minutes.get(at) * (h - 2) / most);
            g.fill(x + px, y + top, x + px + 1, y + h, c.fill());
            g.fill(x + px, y + top, x + px + 1, y + top + 1, c.accent());
        }
    }

    private void accuracyChart(final GuiGraphics g, final Font font, final int x, final int y, final int w,
                               final int h, final NeuralStatePayload.TrainingRow t) {
        final Colours c = PALETTE.get();
        final int reaches = Math.max(1, t.reachesBp());
        final int floor = Math.max(0, reaches - 3_600);
        Draw.text(g, font, reaches / 100 + "%", x - 26, y - 3, skin.dim());
        Draw.text(g, font, floor / 100 + "%", x - 26, y + h - 4, skin.dim());
        g.fill(x, y + h, x + w, y + h + 1, c.edge());
        final int nowX = x + w * 7 / 10;
        for (int px = 0; px <= w * 7 / 10; px++) {
            final double done = px / (double) Math.max(1, w * 7 / 10) * t.permille() / 1_000.0;
            final double curve = 1.0 - (1.0 - done) * (1.0 - done);
            final int py = y + h - (int) (curve * h);
            g.fill(x + px, py, x + px + 1, py + 1, c.accent());
        }
        // A square on the curve at each checkpoint written so far, the training's whole length worked out from what
        // is done and what is left.
        final long total = t.permille() >= 1_000 ? 0L : t.ticksLeft() * 1_000L / (1_000 - Math.max(0, t.permille()));
        if (total > 0L && t.checkpointEvery() > 0L && t.permille() > 0) {
            final long done = total * t.permille() / 1_000L;
            final long step = Math.max(t.checkpointEvery(), done / MOST_MARKS + 1);
            for (long at = step; at <= done; at += step) {
                final int px = (int) (at * (w * 7L / 10) / done);
                final double part = at / (double) total;
                final int py = y + h - (int) ((1.0 - (1.0 - part) * (1.0 - part)) * h);
                g.fill(x + px - 1, py - 1, x + px + 2, py + 2, c.checkpoint());
            }
        }
        g.fill(nowX, y, nowX + 1, y + h, c.edge());
        Draw.text(g, font, GameText.resolve(NeuralManagerTexts.NOW), nowX + 3, y + h - 10, skin.dim());
        // What it reaches stands inside the chart: right of the now line when it fits there, left of it otherwise.
        final String reached = GameText.resolve(NeuralManagerTexts.REACHES.with(reaches / 100));
        final int reachedW = font.width(reached);
        final int reachedX = x + w - reachedW - 2 >= nowX + 3 ? x + w - reachedW - 2 : nowX - reachedW - 3;
        Draw.text(g, font, reached, reachedX, y + 2, c.amber());
        g.fill(x - 25, y + h + 8, x - 21, y + h + 12, c.checkpoint());
        Draw.text(g, font, GameText.resolve(NeuralManagerTexts.CHECKPOINT_EVERY.with(duration(t.checkpointEvery()))),
                x - 17, y + h + 6, skin.dim());
    }

    private String architectureLine(final NeuralStatePayload.ModelRow row) {
        return row.architecture().toUpperCase(Locale.ROOT).replace("TRANSFORMER", "Transformer")
                .replace("DIFFUSION", "Diffusion") + " " + UnitFormatter.forCurrentLocale().compact(row.parameters());
    }

    private String datasetLine(final NeuralStatePayload.DatasetRow row) {
        final String count = UnitFormatter.forCurrentLocale().compact(row.samples());
        return switch (row.kind()) {
            case 1 -> GameText.resolve(NeuralManagerTexts.DAYS_OF.with(count));
            case 2 -> GameText.resolve(NeuralManagerTexts.PLANS_OF.with(count));
            default -> GameText.resolve(NeuralManagerTexts.SAMPLES_FROM.with(count, row.source().isEmpty()
                    ? GameText.resolve(NeuralManagerTexts.ALL_SERVERS) : row.source()));
        };
    }

    private static String duration(final long ticks) {
        if (ticks < 0L) {
            return "-";
        }
        final long seconds = Math.max(1L, ticks / 20L);
        if (seconds < 60L) {
            return seconds + " s";
        }
        final long minutes = seconds / 60L;
        return minutes < 60L ? minutes + " min" : minutes / 60L + " h " + minutes % 60L + " min";
    }

    private static String shortItem(final String id) {
        final int colon = id.indexOf(':');
        return (colon < 0 ? id : id.substring(colon + 1)).replace('_', ' ');
    }

    private static String shortGeneration(final String file) {
        final int dash = file.lastIndexOf("-v");
        return dash >= 0 ? file.substring(dash + 1) : file.length() > 4 ? file.substring(0, 4) : file;
    }

    private static Item iconItem(final String icon) {
        if (icon.startsWith(ModelIcons.ITEM)) {
            final Item item = ModelIcons.itemOf(icon.substring(ModelIcons.ITEM.length()));
            return item == Items.AIR ? Items.PAPER : item;
        }
        return Items.PAPER;
    }

    private static int tileColour(final String tile) {
        try {
            return OPAQUE | Integer.parseInt(tile.startsWith("#") ? tile.substring(1) : tile, 16);
        } catch (final NumberFormatException notAColour) {
            return PALETTE.get().blankTile();
        }
    }

    private static int mixed(final int a, final int b) {
        final int r = (((a >> 16) & 0xFF) * 3 + ((b >> 16) & 0xFF)) / 4;
        final int gr = (((a >> 8) & 0xFF) * 3 + ((b >> 8) & 0xFF)) / 4;
        final int bl = ((a & 0xFF) * 3 + (b & 0xFF)) / 4;
        return OPAQUE | (r << 16) | (gr << 8) | bl;
    }

    /* A small downward triangle at the right of a choice field, three rows of pixels narrowing to a point. */
    private static void caret(final GuiGraphics g, final int x, final int y, final int colour) {
        for (int row = 0; row < 3; row++) {
            g.fill(x + row, y + row, x + 5 - row, y + row + 1, colour);
        }
    }

    private static boolean inside(final int mx, final int my, final int x, final int y, final int w, final int h) {
        return mx >= x && my >= y && mx < x + w && my < y + h;
    }

    private static String weightsLine(final int seed) {
        final StringBuilder out = new StringBuilder();
        int s = seed;
        for (int i = 0; i < 5; i++) {
            s = s * 1_103_515_245 + 12_345;
            final int value = Math.floorMod(s >> 8, 600) - 300;
            out.append(value < 0 ? "-" : "+").append(String.format(Locale.ROOT, "0.%04d ", Math.abs(value)));
        }
        return out.toString().strip();
    }

    private static List<String> wrap(final Font font, final String text, final int width) {
        final List<String> lines = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (final String word : text.split(" ")) {
            final String tried = line.isEmpty() ? word : line + " " + word;
            if (font.width(tried) > width && !line.isEmpty()) {
                lines.add(line.toString());
                line = new StringBuilder(word);
            } else {
                line = new StringBuilder(tried);
            }
        }
        if (!line.isEmpty()) {
            lines.add(line.toString());
        }
        return lines;
    }

    private static long parse(final String words, final long otherwise) {
        try {
            return Math.max(0L, Long.parseLong(words.replace(",", "")));
        } catch (final NumberFormatException unreadable) {
            return otherwise;
        }
    }

    /** One button of the model panel: where it stands in the window, how wide, and its words. */
    private record PanelButton(int x, int y, int w, TextKey label) {
    }

    /** Which face the program draws, by the desktop it runs on. */
    private enum Face {
        RICH, CLASSIC;

        static Face of(final String desktop) {
            return switch (desktop) {
                case "frames_95", "frames_xp", "frames_7", "gnome_legacy", "kde_plasma_legacy", "cde", "openwindows",
                     "ctwm", "quince_os_9", "quince_system" -> CLASSIC;
                default -> RICH;
            };
        }
    }

    /** The dialogs, each with its title, its OK, and how many of its rows choose rather than take typing. */
    private enum Dialog {
        NONE(NeuralManagerTexts.TITLE, NeuralManagerTexts.SAVE, 0),
        GENERATE(NeuralManagerTexts.GENERATE, NeuralManagerTexts.GENERATE, 3),
        TRAIN(NeuralManagerTexts.NEW_TRAINING, NeuralManagerTexts.TRAIN, 2),
        SAMPLE(NeuralManagerTexts.SAMPLE, NeuralManagerTexts.SAMPLE, 1),
        CREATE(NeuralManagerTexts.NEW_MODEL, NeuralManagerTexts.CREATE, 1),
        CREATING(NeuralManagerTexts.TITLE, NeuralManagerTexts.BACKGROUND, 0),
        RENAME(NeuralManagerTexts.NAME_AND_ICON, NeuralManagerTexts.SAVE, 0),
        LOAD(NeuralManagerTexts.LOAD, NeuralManagerTexts.LOAD, 2);

        private final TextKey title;
        private final TextKey ok;
        private final int choiceRows;

        Dialog(final TextKey title, final TextKey ok, final int choiceRows) {
            this.title = title;
            this.ok = ok;
            this.choiceRows = choiceRows;
        }

        /* The rows' labels: its choices first, then its typed fields. */
        String[] labels() {
            final TextKey[] keys = switch (this) {
                case GENERATE -> new TextKey[] {NeuralManagerTexts.MODEL, NeuralManagerTexts.INTO,
                    NeuralManagerTexts.PRIORITY, NeuralManagerTexts.ITEM, NeuralManagerTexts.HOW_MANY};
                case TRAIN -> new TextKey[] {NeuralManagerTexts.MODEL, NeuralManagerTexts.MACHINE,
                    NeuralManagerTexts.DATASET, NeuralManagerTexts.CHECKPOINT_MINUTES};
                case SAMPLE -> new TextKey[] {NeuralManagerTexts.FROM, NeuralManagerTexts.ITEM,
                    NeuralManagerTexts.HOW_MANY, NeuralManagerTexts.FILE};
                case CREATE -> new TextKey[] {NeuralManagerTexts.ARCHITECTURE, NeuralManagerTexts.NAME,
                    NeuralManagerTexts.PARAMETERS, NeuralManagerTexts.WINDOW, NeuralManagerTexts.FILE};
                case RENAME -> new TextKey[] {NeuralManagerTexts.NAME};
                case LOAD -> new TextKey[] {NeuralManagerTexts.MODEL, NeuralManagerTexts.MACHINE};
                default -> new TextKey[0];
            };
            final String[] out = new String[keys.length];
            for (int i = 0; i < keys.length; i++) {
                out[i] = GameText.resolve(keys[i]);
            }
            return out;
        }
    }

    /**
     * The window's own colours.
     *
     * @param accent      the program's purple
     * @param tint        its light tint, the selected page's ground
     * @param green       what is non-synthetic, and a cool machine
     * @param red         what is synthetic or collapsed
     * @param amber       what wants watching
     * @param fill        the charts' fill
     * @param edge        a card's edge
     * @param ground      a card's ground
     * @param terminal    the ground of the terminal that writes the weights
     * @param terminalInk its green
     * @param veil        the shade over the window behind a dialog
     * @param chosenInk   the ink on a chosen row and on a collapsed model's chip
     * @param wash        the white a note or a chip is mixed toward
     * @param freeCard    the ground a free card is mixed toward
     * @param iconCell    the ground an icon's cell is mixed toward
     * @param quietChip   the ground an untrained or forecasting model's chip is mixed toward
     * @param blankTile   the tile of a model whose own tile does not read
     */
    public record Colours(int accent, int tint, int green, int red, int amber, int fill, int edge, int ground,
                          int terminal, int terminalInk, int veil, int chosenInk, int wash, int freeCard, int iconCell,
                          int quietChip, int blankTile, int checkpoint) {
    }
}
