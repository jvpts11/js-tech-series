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
import dev.jstech.computers.ai.WaferScale;
import dev.jstech.computers.gui.layout.NeuralManagerLayout;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.neural.ModelIcons;
import dev.jstech.computers.operation.payload.neural.LoadPlacesPayload;
import dev.jstech.computers.operation.payload.neural.NeuralRequestPayload;
import dev.jstech.computers.operation.payload.neural.NeuralStatePayload;
import dev.jstech.computers.plant.CoolingWater;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Dropdown;
import dev.jstech.core.client.gui.component.Panel;
import dev.jstech.core.client.gui.component.ScrollGrips;
import dev.jstech.core.client.gui.component.SearchField;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.client.gui.component.UiComponent;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.format.Unit;
import dev.jstech.core.format.UnitFormatter;
import dev.jstech.core.gui.ColorContrast;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.Supplier;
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
import org.lwjgl.glfw.GLFW;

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
    /* The command bar's own component: the search, which the panel hands the keyboard to. */
    private final Panel bar = new Panel();
    private final SearchField search = bar.add(new SearchField(32));
    /* What the open dialog is filled in with: a list for each of its choices, then a field for each thing typed. */
    private final Panel form = new Panel();
    private final List<Dropdown> lists = new ArrayList<>();
    private final List<TextField> fields = new ArrayList<>();
    /* What each of the dialog's lists offers now, by what the network calls it, and as it reads. */
    private final List<List<String>> offers = new ArrayList<>();
    private final List<List<String>> offersRead = new ArrayList<>();
    private final NeuralLoadDialog loading;
    private final DrawnDialog loadingBox;
    /* What was drawn of the pages of machines that a click answers to. */
    private final TaskHits hits = new TaskHits();
    private OsSkin skin = OsSkin.fallback();
    /* The machine whose page is open on Servers; {@link #ALL_SERVERS} for the list, empty while none was chosen. */
    private String server = "";
    @Nullable
    private NeuralStatePayload data;
    private int page;
    private int selected;
    /* How far the page shown is scrolled, and how far it goes, in pixels, as it was last drawn. */
    private int scroll;
    private int scrollMost;
    private Dialog dialog = Dialog.NONE;
    private int[] choices = new int[4];
    private int iconTab;
    private int iconChoice;
    private int tileChoice;
    /* The file of the model being made, while the terminal that writes its weights shows; and whether it is begun. */
    private String making = "";
    private boolean begun;
    /* The file name the dialog filled in by itself, which follows the item chosen until the player types another. */
    private String suggested = "";
    /* What came of the last action, kept in sight longer than the look that follows it, and when it came. */
    private Text said = Text.EMPTY;
    private boolean refused;
    private long saidAt;
    private long lastAsk;
    private int width = NeuralManagerLayout.DEFAULT_W;
    private int height = NeuralManagerLayout.DEFAULT_H;
    /* The height left to the page, over what came of the last action. */
    private int pageH = NeuralManagerLayout.DEFAULT_H;
    /* Where the window's content was last drawn, which a click is read against, and where the pointer was. */
    private int originX;
    private int originY;
    /* Where the dialog up was drawn last: left, top, width and height. */
    private int[] dialogAt = {0, 0, 0, 0};
    private final DrawnDialog dialogBox = new DrawnDialog(this::dialogTitle, () -> dialog != Dialog.NONE,
            this::drawDialog, this::close);
    private int pointerX;
    private int pointerY;

    /** The window's title in English, which is how a desktop is asked to open it. */
    public static final String TITLE = NeuralManagerTexts.TITLE.english();
    /** The pages of the rich face, in the sidebar's order. */
    public static final int OVERVIEW = 0;
    public static final int MODELS = 1;
    public static final int DATASETS = 2;
    public static final int TRAININGS = 3;
    public static final int SERVERS = 4;
    public static final int THIS_PC = 5;
    /* What stands for the list of every machine, which no machine is called. */
    private static final String ALL_SERVERS = "*";
    private static final long ASK_MILLIS = 1_000L;
    /* How long what came of an action stays in sight. */
    private static final long SAID_MILLIS = 10_000L;
    /* The files a new model and a new dataset are given until the player names another. */
    private static final String MODELS_FOLDER = "models/";
    private static final String NEW_MODEL_FILE = "new-model";
    private static final String MODEL_ENDING = ".mdl";
    private static final String DATASETS_FOLDER = "datasets/";
    private static final String DATASET_ENDING = ".ds";
    /* The longest number typed: every whole number the game counts has as many digits at most. */
    private static final int MOST_DIGITS = 18;
    /* How far a turn of the wheel moves a page, and how wide its bar is. */
    private static final int SCROLL_STEP = 22;
    private static final int SCROLL_W = 3;
    /* The room between two generations of a lineage, where the arrow stands. */
    private static final int LINEAGE_GAP = 8;
    private static final TextKey[] PAGES = {NeuralManagerTexts.OVERVIEW, NeuralManagerTexts.MODELS,
        NeuralManagerTexts.DATASETS, NeuralManagerTexts.TRAININGS, NeuralManagerTexts.SERVERS,
        NeuralManagerTexts.THIS_PC};
    /* The pages' icons, nine pixels square, and the commands', seven, as the approved pictures draw them. */
    private static final List<String[]> PAGE_ICONS = List.of(
            new String[] {"XXXXXXXXX", "X.......X", "X.XX.XX.X", "X.XX.XX.X", "X.......X", "X.XX.XX.X", "X.XX.XX.X",
                "X.......X", "XXXXXXXXX"},
            new String[] {"...XXX...", "..X...X..", ".X.X.X.X.", "X..X.X..X", "X.XXXXX.X", "X..X.X..X", ".X.X.X.X.",
                "..X...X..", "...XXX..."},
            new String[] {".XXXXXXX.", "X.......X", ".XXXXXXX.", "X.......X", ".XXXXXXX.", "X.......X", ".XXXXXXX.",
                "X.......X", ".XXXXXXX."},
            new String[] {"........X", ".......X.", "......X..", "..X..X...", ".X.XX....", "X........", "XXXXXXXXX",
                ".........", "........."},
            new String[] {"XXXXXXXXX", "X.X.....X", "XXXXXXXXX", "X.X.....X", "XXXXXXXXX", "X.X.....X", "XXXXXXXXX",
                ".........", "........."},
            new String[] {"..X.X.X..", ".XXXXXXX.", "XX.....XX", ".X..X..X.", "XX.XXX.XX", ".X..X..X.", "XX.....XX",
                ".XXXXXXX.", "..X.X.X.."});
    private static final List<String[]> COMMAND_ICONS = List.of(
            new String[] {"...#...", "...#...", "...#...", "#######", "...#...", "...#...", "...#..."},
            new String[] {"......#", ".....#.", "....#..", "...#...", "..#....", ".#.....", "#######"},
            new String[] {"#######", ".......", "#######", ".......", "#######", ".......", "#######"});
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
    /* A rack strip's gap between its parts. */
    private static final int STRIP_GAP = 14;
    private static final long MB_A_TB = 1_024L * 1_024L;
    private static final long BYTES_A_MB = 1_024L * 1_024L;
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
     * card's edge and its ground, the dark of the terminal that writes a model's weights and its green; the
     * ink on a chosen row and on a collapsed model's chip, the white a note or a chip
     * is washed toward, the ground of a free card, of an icon's cell and of a quiet chip, and the tile a model with
     * no readable tile is drawn on; then a graphics card seen from above, its memory and the lights of its work, what
     * the screens hold of it and a conversation that waits off it.
     */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "app/neural_manager",
            new Colours(0xFF8E5BC7, 0xFFE9E1F7, 0xFF2E7D32, 0xFFC62828, 0xFF9A6A00, 0xFFEDE6F7, 0xFFD5D5DC,
                    0xFFFFFFFF, 0xFF0E1116, 0xFF5FE07A, 0xFFFFFFFF, 0xFFFFFFFF, 0xFFF4F4F4, 0xFFF2F2F2,
                    0xFFF0F0F0, 0xFFECECEC, 0xFF2AA7E0, 0xFF2B2838, 0xFF3A3650, 0xFFE8E4F2, 0xFFCFC8E0, 0xFF5FE07A,
                    0xFFFFD24A, 0xFF7A86A4, 0xFFB8B4C6));
    /* Every Neural Manager open, each answered for its own computer: a second window never starves the first. */
    private static final Set<NeuralManagerApp> OPEN = Collections.newSetFromMap(new WeakHashMap<>());

    public NeuralManagerApp(final IHostAddress host, final IHostAddress monitorPos, final ResourceLocation desktop) {
        this.host = host;
        this.face = Face.of(desktop.getPath());
        this.loading = new NeuralLoadDialog(host);
        this.loadingBox = new DrawnDialog(this::title, this.loading::isOpen, (g, ctx, x, y, w, h) -> this.loading.draw(g,
                ctx.font(), skin, PALETTE.get(), x, y, w, h, ctx.mouseX(), ctx.mouseY()), this.loading::close);
        OPEN.add(this);
        askAsItOpens();
    }

    /** The state a computer sent, to every window open on it; one that names no computer is for them all. */
    public static void accept(final NeuralStatePayload payload) {
        for (final NeuralManagerApp app : List.copyOf(OPEN)) {
            if (app.host.equals(payload.hostPos()) || IHostAddress.NOWHERE.equals(payload.hostPos())) {
                app.take(payload);
            }
        }
    }

    /** Where a model may go, to the window that asked. */
    public static void accept(final LoadPlacesPayload payload) {
        for (final NeuralManagerApp app : List.copyOf(OPEN)) {
            if (app.host.equals(payload.host())) {
                app.loading.accept(payload);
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
        askAsItOpens();
    }

    /** The page and what is picked on it, and the dialog up with what is chosen and typed in it. */
    @Override
    public void shares(final SharedFields fields) {
        fields.text("server", () -> this.server, this::server)
                .number("page", () -> this.page, this::showPage)
                .number("selected", () -> this.selected, told -> this.selected = Math.max(0, told))
                .number("scroll", () -> this.scroll, told -> this.scroll = Math.max(0, told))
                .one("dialog", () -> this.dialog, told -> {
                    if (told == Dialog.NONE) {
                        this.close();
                    } else {
                        this.open(told);
                    }
                }, Dialog.values())
                .numbers("choices", () -> Arrays.stream(this.choices).boxed().toList(), this::chooseAll)
                .number("icon_tab", () -> this.iconTab, told -> this.iconTab = told)
                .number("icon", () -> this.iconChoice, told -> this.iconChoice = Math.max(0, told))
                .number("tile", () -> this.tileChoice, told -> this.tileChoice = Math.max(0, told))
                .text("making", () -> this.making, told -> this.making = told)
                .on("begun", () -> this.begun, told -> this.begun = told)
                .panel("bar", this.bar)
                .panel("form", this.form);
    }

    @Override
    public void onClosed() {
        OPEN.remove(this);
    }

    @Override
    public boolean modalActive() {
        return dialog != Dialog.NONE || loading.isOpen();
    }

    /* Escape closes the open dialog, or puts the search down, before it is the desktop's. */
    @Override
    public boolean wantsEscape() {
        return modalActive() || search.isFocused();
    }

    @Override
    public boolean takesTyping() {
        return IDesktopApp.typingIn(dialog != Dialog.NONE ? form : bar);
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int w,
                              final int h, final int mouseX, final int mouseY, final float partialTick) {
        width = w;
        height = h;
        originX = x;
        originY = y;
        pointerX = mouseX;
        pointerY = mouseY;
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
        hits.clear();
        renderSidebar(g, font, x, y, h);
        // What came of the last action stands under the page, on as many lines as it takes, and the page keeps clear.
        final List<String> note = saying() ? wrap(font, GameText.resolve(said), NeuralManagerLayout.contentW(w))
                : List.of();
        final int below = note.isEmpty() ? 0 : note.size() * NeuralManagerLayout.LINE_H + 2;
        final int room = h - below;
        switch (page) {
            case MODELS -> renderModels(g, font, x, y, w, room);
            case DATASETS -> renderDatasets(g, font, x, y, w, room, mouseX - x, mouseY - y);
            case TRAININGS -> renderTrainings(g, font, x, y, w, room, mouseX - x, mouseY - y);
            case SERVERS -> renderServers(g, font, x, y, w, room);
            case THIS_PC -> renderPc(g, font, x, y, w, room);
            default -> renderOverview(g, font, x, y, w, room);
        }
        pageH = room;
        if (hasCommandBar()) {
            renderCommandBar(g, font, ctx, x, y, w, mouseX - x, mouseY - y);
        }
        for (int i = 0; i < note.size(); i++) {
            Draw.text(g, font, note.get(i), x + NeuralManagerLayout.left(), y + room + i * NeuralManagerLayout.LINE_H,
                    refused ? PALETTE.get().red() : PALETTE.get().green());
        }
    }

    @Override
    public void renderModal(final GuiGraphics g, final Font font, final int x, final int y, final int w, final int h,
                            final int mouseX, final int mouseY) {
        final UiContext ctx = new UiContext(skin, font, mouseX, mouseY, 0F);
        if (loading.isOpen()) {
            loadingBox.show(g, ctx, Math.min(NeuralLoadDialog.WIDTH, w - 8), Math.min(NeuralLoadDialog.HEIGHT, h - 8),
                    x, y, w, h);
        } else if (dialog != Dialog.NONE && data != null) {
            final int[] box = NeuralManagerLayout.dialogBox(w, h);
            dialogBox.show(g, ctx, box[2], box[3] - NeuralManagerLayout.DIALOG_BAR, x, y, w, h);
        }
    }

    private String dialogTitle() {
        final NeuralStatePayload.ModelRow made = dialog == Dialog.CREATING ? modelAt(making) : null;
        return dialog == Dialog.CREATING
                ? GameText.resolve(NeuralManagerTexts.CREATING_TITLE.with(made == null ? value(0) : made.name()))
                : dialog == Dialog.NONE ? title() : GameText.resolve(dialog.title);
    }

    /* The dialog up, whose places are measured from the top of its window's bar. */
    private void drawDialog(final GuiGraphics g, final UiContext ctx, final int bx, final int y, final int width,
                            final int height) {
        final Font font = ctx.font();
        final int mouseX = ctx.mouseX();
        final int mouseY = ctx.mouseY();
        final int by = y - NeuralManagerLayout.DIALOG_BAR;
        final int[] box = {bx, by, width, height + NeuralManagerLayout.DIALOG_BAR};
        dialogAt = box;
        final NeuralStatePayload.ModelRow made = dialog == Dialog.CREATING ? modelAt(making) : null;
        if (dialog != Dialog.CREATING) {
            final String[] labels = dialog.labels();
            for (int i = 0; i < labels.length && i < lists.size() + fields.size(); i++) {
                final int fy = by + NeuralManagerLayout.dialogFieldY(i);
                Draw.text(g, font, labels[i], bx + NeuralManagerLayout.PAD, fy + 4, skin.text());
                final UiComponent row = i < lists.size() ? lists.get(i) : fields.get(i - lists.size());
                row.setBounds(bx + NeuralManagerLayout.PAD + NeuralManagerLayout.FIELD_LABEL_W, fy,
                        NeuralManagerLayout.dialogFieldW(box[2]), NeuralManagerLayout.FIELD_H);
            }
        }
        switch (dialog) {
            case GENERATE -> renderGenerateFoot(g, font, bx, by, box);
            case RENAME -> renderRenameFoot(g, font, bx, by, box, mouseX, mouseY);
            case CREATING -> renderCreating(g, font, bx, by, box, made);
            default -> renderFoot(g, font, bx, by, box);
        }
        final int[] foot = dialogButtons(font, box);
        final int okY = by + foot[4];
        skin.button(g, font, bx + foot[0], okY, foot[1], NeuralManagerLayout.BUTTON_H, GameText.resolve(okLabel()),
                inside(mouseX, mouseY, bx + foot[0], okY, foot[1], NeuralManagerLayout.BUTTON_H), false, ready());
        if (foot[3] > 0) {
            skin.button(g, font, bx + foot[2], okY, foot[3], NeuralManagerLayout.BUTTON_H,
                    GameText.resolve(NeuralManagerTexts.CANCEL),
                    inside(mouseX, mouseY, bx + foot[2], okY, foot[3], NeuralManagerLayout.BUTTON_H), false, false);
        }
        // Last, so a list dropped down lies over what stands under it.
        if (dialog != Dialog.CREATING) {
            form.render(g, ctx);
        }
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        if (data == null) {
            return;
        }
        final int mx = (int) mouseX - originX;
        final int my = (int) mouseY - originY;
        if (loading.isOpen()) {
            loading.mouseClicked(mouseX, mouseY, button);
            return;
        }
        if (dialog != Dialog.NONE) {
            clickDialog(mouseX, mouseY, button);
            return;
        }
        if (face == Face.CLASSIC) {
            clickClassic(mx, my);
            return;
        }
        // Wherever a click lands off the search, the search gives the keyboard up.
        final boolean taken = hasCommandBar() && bar.mouseClicked(mouseX, mouseY, button);
        if (taken) {
            return;
        }
        if (mx < NeuralManagerLayout.SIDEBAR_W) {
            final int row = NeuralManagerLayout.sidebarRowAt(my, pages());
            if (row >= 0) {
                showPage(row);
            }
            return;
        }
        if (hasCommandBar() && my >= NeuralManagerLayout.BAR_Y
                && my < NeuralManagerLayout.BAR_Y + NeuralManagerLayout.BAR_H) {
            final int[] commands = commandBar(Minecraft.getInstance().font);
            for (int i = 0; i < COMMANDS.length; i++) {
                if (inside(mx, my, commands[i], NeuralManagerLayout.BAR_Y, commands[i + 1] - commands[i] - BAR_GAP,
                        NeuralManagerLayout.BAR_H)) {
                    open(i == 0 ? Dialog.GENERATE : i == 1 ? Dialog.TRAIN : Dialog.SAMPLE);
                    return;
                }
            }
            return;
        }
        switch (page) {
            case MODELS -> clickModels(mx, my);
            case DATASETS -> clickDatasets(mx, my);
            case TRAININGS -> clickTrainings(mx, my);
            case SERVERS, THIS_PC -> hits.press(mouseX, mouseY, button);
            default -> { }
        }
    }

    @Override
    public boolean mouseScrolled(final double delta) {
        if (loading.isOpen()) {
            return loading.mouseScrolled(delta);
        }
        if (dialog != Dialog.NONE) {
            return form.mouseScrolled(pointerX, pointerY, delta);
        }
        if (face != Face.RICH || scrollMost <= 0) {
            return false;
        }
        scroll = Math.max(0, Math.min(scrollMost, scroll - (int) Math.signum(delta) * SCROLL_STEP));
        return true;
    }

    @Override
    public boolean charTyped(final char c) {
        return loading.isOpen() ? loading.charTyped(c) : dialog != Dialog.NONE ? form.charTyped(c) : bar.charTyped(c);
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        if (loading.isOpen()) {
            return loading.keyPressed(key, scanCode, modifiers);
        }
        if (dialog == Dialog.NONE) {
            return bar.keyPressed(key, scanCode, modifiers);
        }
        switch (key) {
            case GLFW.GLFW_KEY_ESCAPE -> {
                // An open list closes first, and only then the dialog it is in.
                if (!form.overlayOpen()) {
                    close();
                    return true;
                }
            }
            case GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER -> {
                if (!(form.focusedChild() instanceof Dropdown)) {
                    confirm();
                    return true;
                }
            }
            case GLFW.GLFW_KEY_TAB -> {
                nextField((modifiers & GLFW.GLFW_MOD_SHIFT) != 0);
                return true;
            }
            default -> {
                // Everything else is typed into what has the keyboard.
            }
        }
        return form.keyPressed(key, scanCode, modifiers);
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
        scroll = 0;
        scrollMost = 0;
        // The page it goes to may have no search to type in.
        bar.focus(null);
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

    /** Opens the dialog of the command bar's button {@code index}, or New Model past them, as a click does. */
    public void openDialog(final int index) {
        final Dialog[] opens = {Dialog.GENERATE, Dialog.TRAIN, Dialog.SAMPLE, Dialog.CREATE};
        open(opens[Math.max(0, Math.min(opens.length - 1, index))]);
    }

    /** What the open dialog's typed field {@code index} holds, as it is being typed. */
    public String typed(final int index) {
        return value(index);
    }

    /** The middle of the open dialog's typed field {@code index}, where a click lands in it, once it is drawn. */
    public int[] fieldPoint(final int index) {
        return fields.get(index).center();
    }

    /** What the open dialog's list {@code index} offers, as it reads. */
    public List<String> offered(final int index) {
        return List.copyOf(offersRead.get(index));
    }

    /* ---------------------------------------------------------------- the rich face ----------------------- */

    private void renderSidebar(final GuiGraphics g, final Font font, final int x, final int y, final int h) {
        final Colours c = PALETTE.get();
        final PagePen pen = new PagePen(g, font, skin, hits, pointerX, pointerY);
        final int wide = NeuralManagerLayout.SIDEBAR_W;
        pen.fill(x, y, wide, h, PagePen.mix(c.accent(), skin.fieldBg(), 0.9));
        pen.fill(x + wide - 1, y, 1, h, PagePen.mix(c.accent(), skin.fieldBg(), 0.75));
        for (int i = 0; i < pages(); i++) {
            final int ry = y + NeuralManagerLayout.SIDE_TOP + i * NeuralManagerLayout.SIDE_ROW_H;
            if (i == page) {
                pen.fill(x, ry, wide, NeuralManagerLayout.SIDE_ROW_H - 1, PagePen.mix(c.accent(), skin.fieldBg(),
                        0.74));
                pen.fill(x, ry, 2, NeuralManagerLayout.SIDE_ROW_H - 1, c.accent());
            } else if (pen.over(x, ry, wide, NeuralManagerLayout.SIDE_ROW_H - 1)) {
                pen.fill(x, ry, wide, NeuralManagerLayout.SIDE_ROW_H - 1, PagePen.mix(c.accent(), skin.fieldBg(),
                        0.85));
            }
            pen.glyph(PAGE_ICONS.get(i), x + 8, ry + 4, i == page ? c.accent() : pen.dim());
            pen.small(pen.cut(PagePen.say(PAGES[i]), wide - 26), x + 22, ry + 5, pen.ink());
        }
        pen.small(pen.cut(data.network(), wide - 16), x + 8, y + h - 14, pen.dim());
    }

    private void renderHeading(final GuiGraphics g, final Font font, final int x, final int y, final String title,
                               final String subtitle) {
        final int left = x + NeuralManagerLayout.left();
        final PagePen pen = new PagePen(g, font, skin, hits, pointerX, pointerY);
        pen.headline(title, left, y + NeuralManagerLayout.TITLE_Y, pen.ink());
        pen.small(pen.cut(subtitle, NeuralManagerLayout.contentW(width)), left, y + NeuralManagerLayout.SUBTITLE_Y,
                pen.dim());
    }

    /* Whether the page shows the command bar: Datasets, Servers and This PC have their own rows where it stands. */
    private boolean hasCommandBar() {
        return page != DATASETS && page != SERVERS && page != THIS_PC;
    }

    private void renderCommandBar(final GuiGraphics g, final Font font, final UiContext ctx, final int x, final int y,
                                  final int w, final int mx, final int my) {
        final Colours c = PALETTE.get();
        final int[] commands = commandBar(font);
        for (int i = 0; i < COMMANDS.length; i++) {
            final int bw = commands[i + 1] - commands[i] - BAR_GAP;
            skin.button(g, font, x + commands[i], y + NeuralManagerLayout.BAR_Y, bw, NeuralManagerLayout.BAR_H, "",
                    inside(mx, my, commands[i], NeuralManagerLayout.BAR_Y, bw, NeuralManagerLayout.BAR_H), false,
                    false);
            final int ty = y + NeuralManagerLayout.BAR_Y + (NeuralManagerLayout.BAR_H - ICON) / 2;
            icon(g, COMMAND_ICONS.get(i), x + commands[i] + BUTTON_PAD, ty, c.accent());
            Draw.text(g, font, GameText.resolve(COMMANDS[i]), x + commands[i] + BUTTON_PAD + ICON + ICON_GAP, ty,
                    skin.text());
        }
        // The search keeps its width while it fits beside the commands, and narrows in a narrow window.
        final int searchW = Math.min(NeuralManagerLayout.SEARCH_W, w - NeuralManagerLayout.PAD
                - commands[COMMANDS.length] - BAR_GAP);
        search.setPlaceholder(GameText.resolve(NeuralManagerTexts.SEARCH));
        search.setBounds(x + w - NeuralManagerLayout.PAD - searchW, y + NeuralManagerLayout.BAR_Y, searchW,
                NeuralManagerLayout.BAR_H);
        bar.render(g, ctx);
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
        // The figure stands beside its words where both fit, and on a line of its own under them where they do not.
        final String head = GameText.resolve(NeuralManagerTexts.TOKENS_HOUR);
        final String now = UnitFormatter.forCurrentLocale().compact(data.tokensNow());
        final int nowW = (int) (font.width(now) * 1.6F) + 1;
        final boolean beside = font.width(head) + nowW + 20 <= chart[2];
        Draw.text(g, font, Texts.clip(font, head, chart[2] - 12), x + chart[0] + 6, y + chart[1] + 5, skin.dim());
        Draw.textScaled(g, font, now, beside ? x + chart[0] + chart[2] - 6 - nowW : x + chart[0] + 6,
                y + chart[1] + (beside ? 4 : 16), c.accent(), 1.6F);
        final int plot = beside ? 20 : 32;
        areaChart(g, x + chart[0] + 6, y + chart[1] + plot, chart[2] - 12, chart[3] - plot - 6, data.tokensHour());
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
            for (final String line : wrap(font, GameText.resolve(NeuralManagerTexts.NOTHING_SYNTHETIC),
                    synthetic[2] - 12)) {
                Draw.text(g, font, line, x + synthetic[0] + 6, sy, skin.dim());
                sy += NeuralManagerLayout.LINE_H;
            }
        }
        final List<String> outside = data.outside() <= 0L ? List.of() : wrap(font, GameText.resolve(
                NeuralManagerTexts.OUTSIDE.with(UnitFormatter.forCurrentLocale().compact(data.outside()),
                        itemName(data.outsideItem()))), synthetic[2] - 12);
        final int outsideY = y + synthetic[1] + synthetic[3] - 2 - outside.size() * NeuralManagerLayout.LINE_H;
        for (final NeuralStatePayload.SyntheticRow row : data.synthetic()) {
            if (sy + 12 > outsideY) {
                break;
            }
            item(g, row.item(), x + synthetic[0] + 4, sy - 4);
            share(g, x + synthetic[0] + 24, sy + 1, barW - 20, row.shareBp());
            Draw.text(g, font, row.shareBp() / 100 + "%", x + synthetic[0] + 8 + barW, sy, shareColour(row.shareBp()));
            sy += 18;
        }
        for (int i = 0; i < outside.size(); i++) {
            Draw.text(g, font, outside.get(i), x + synthetic[0] + 6, outsideY + i * NeuralManagerLayout.LINE_H,
                    skin.dim());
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
            final int hot = row.clockPercent() < 100 ? c.amber() : c.green();
            final String celsius = row.celsius() < 0 ? "-" : row.celsius() + " C";
            final String tokens = UnitFormatter.forCurrentLocale().compact(row.tokensPerSecond());
            // The heat bar fills what the name, the temperature and the tokens leave between them.
            final String name = Texts.clip(font, row.name(), servers[2] - 30 - font.width(tokens)
                    - font.width(celsius));
            Draw.text(g, font, name, x + servers[0] + 6, ry, skin.text());
            final int barX = x + servers[0] + 6 + font.width(name) + 6;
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
        final int top = y + needs[1] + 11;
        if (data.needs().isEmpty()) {
            Draw.text(g, font, GameText.resolve(NeuralManagerTexts.NOTHING_NEEDS), x + needs[0], top, skin.dim());
            scrollMost = 0;
            return;
        }
        // Every one of them whole, on as many lines as it takes, the wheel moving them where they are too many.
        final int room = Math.max(NeuralManagerLayout.LINE_H, y + h - 2 - top);
        Draw.pushScissor(g, x + needs[0], top, x + needs[0] + needs[2], top + room);
        int ny = top - scroll;
        for (int i = 0; i < data.needs().size(); i++) {
            final List<String> lines = wrap(font, GameText.resolve(data.needs().get(i)), needs[2] - 14);
            g.fill(x + needs[0], ny, x + needs[0] + 3, ny + lines.size() * NeuralManagerLayout.LINE_H - 2,
                    i == 0 ? c.red() : c.amber());
            for (final String line : lines) {
                Draw.text(g, font, line, x + needs[0] + 7, ny, skin.text());
                ny += NeuralManagerLayout.LINE_H;
            }
            ny += 1;
        }
        Draw.popScissor(g);
        scrollBar(g, x + needs[0] + needs[2] - SCROLL_W, top, room, ny + scroll - top);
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
            scrollMost = 0;
            Draw.text(g, font, GameText.resolve(NeuralManagerTexts.NO_MODELS), x + list[0], y + list[1] + 4,
                    skin.dim());
            button(g, font, x + list[0], y + list[1] + 18, buttonW(font, NeuralManagerTexts.NEW_MODEL),
                    NeuralManagerTexts.NEW_MODEL);
            return;
        }
        selected = Math.max(0, Math.min(rows.size() - 1, selected));
        Draw.pushScissor(g, x + list[0], y + list[1], x + list[0] + list[2], y + list[1] + list[3]);
        for (int i = 0; i < rows.size(); i++) {
            final int ry = y + NeuralManagerLayout.modelRowY(i) - scroll;
            if (ry + NeuralManagerLayout.MODEL_ROW_H < y + list[1] || ry > y + list[1] + list[3]) {
                continue;
            }
            final NeuralStatePayload.ModelRow row = rows.get(i);
            card(g, x + list[0], ry, list[2], NeuralManagerLayout.MODEL_ROW_H);
            if (i == selected) {
                Draw.outline(g, x + list[0], ry, list[2], NeuralManagerLayout.MODEL_ROW_H, c.accent());
            }
            tile(g, row.icon(), row.tile(), x + list[0] + 6, ry + 6);
            final int tagW = tag(g, font, x + list[0] + list[2] - 8, ry + 6, row);
            Draw.text(g, font, Texts.clip(font, row.name(), list[2] - 52 - tagW), x + list[0] + 40, ry + 8,
                    skin.text());
            Draw.text(g, font, Texts.clip(font, placeLine(row), list[2] - 58), x + list[0] + 40, ry + 22,
                    skin.dim());
            if (!row.loadedOn().isEmpty()) {
                g.fill(x + list[0] + list[2] - 14, ry + 28, x + list[0] + list[2] - 8, ry + 34,
                        row.forecasts() ? c.amber() : c.green());
            }
        }
        Draw.popScissor(g);
        scrollBar(g, x + list[0] + list[2] - SCROLL_W, y + list[1], list[3], rows.size()
                * (NeuralManagerLayout.MODEL_ROW_H + 4) - 4);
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
        Draw.text(g, font, Texts.clip(font, row.on().isEmpty() ? row.file() : GameText.resolve(
                NeuralManagerTexts.FILE_ON.with(row.file(), row.on())), nameRoom), px + 62, py + 26, skin.dim());
        // What it is and where it is loaded take the panel's whole width under its tile, on the lines they need.
        final int within = p[2] - 16;
        final List<PanelButton> buttons = panelButtons(font, p, row);
        // The lineage, and the buttons under it, keep their room: what the model knows takes what is left between.
        final int foot = y + buttons.stream().mapToInt(PanelButton::y).min().orElse(p[1] + p[3]) - 6;
        final int lineage = row.speaks() ? 0 : NeuralManagerLayout.LINEAGE_H;
        int ly = lines(g, font, architectureLine(row) + ", " + UnitFormatter.forCurrentLocale().compact(row.bytes(),
                Unit.BYTES), px + 8, py + 60, within, skin.dim());
        if (!row.loadingOn().isEmpty()) {
            ly = lines(g, font, GameText.resolve(NeuralManagerTexts.LOADING.with(row.loadingOn(),
                    row.loadingPercent())), px + 8, ly, within, c.accent());
            g.fill(px + 8, ly, px + 8 + within, ly + 3, c.tint());
            g.fill(px + 8, ly, px + 8 + within * row.loadingPercent() / 100, ly + 3, c.accent());
            ly += 6;
        } else if (!row.loadedOn().isEmpty()) {
            ly = lines(g, font, GameText.resolve(NeuralManagerTexts.LOADED_ON.with(row.loadedOn())), px + 8, ly, within,
                    c.green());
        }
        ly += 3;
        if (row.collapsed()) {
            final List<String> note = wrap(font, GameText.resolve(NeuralManagerTexts.COLLAPSED_NOTE.with(
                    row.syntheticBp() / 100)), p[2] - 24);
            final int noteH = note.size() * NeuralManagerLayout.LINE_H + 4;
            g.fill(px + 8, ly, px + p[2] - 8, ly + noteH, mixed(c.red(), c.wash()));
            g.fill(px + 8, ly, px + 10, ly + noteH, c.red());
            for (int i = 0; i < note.size(); i++) {
                Draw.text(g, font, note.get(i), px + 14, ly + 3 + i * NeuralManagerLayout.LINE_H, c.red());
            }
            ly += noteH + 4;
        }
        Draw.text(g, font, GameText.resolve(NeuralManagerTexts.KNOWS), px + 8, ly, skin.dim());
        ly += 11;
        if (row.known().isEmpty()) {
            ly = lines(g, font, GameText.resolve(row.speaks() ? NeuralManagerTexts.TALKS
                    : NeuralManagerTexts.KNOWS_NOTHING), px + 8, ly, within, skin.dim()) + 2;
        }
        // Where there is no room for two of them a line each, they stand side by side, a picture and a share each.
        final boolean close = row.known().size() > 1 && ly + 26 > foot - lineage;
        if (close) {
            ly = knownInOneLine(g, font, row, px + 6, ly, p[2] - 12);
        }
        for (int i = 0; i < row.known().size() && !close; i++) {
            final NeuralStatePayload.KnownRow known = row.known().get(i);
            // One more is drawn only with room after it for the next, or for the line that counts the rest.
            if (i < row.known().size() - 1 && ly + 26 > foot - lineage) {
                Draw.text(g, font, GameText.resolve(NeuralManagerTexts.AND_MORE.with(row.known().size() - i)), px + 8,
                        ly, skin.dim());
                ly += 13;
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
        // A language model comes trained from nobody's datasets: it has no generations and no synthetic share.
        if (!row.speaks()) {
            lineage(g, font, row.lineage(), px + 8, Math.min(ly + 2, foot - lineage), within);
        }
        for (final PanelButton each : buttons) {
            button(g, font, x + each.x(), y + each.y(), each.w(), each.label());
        }
    }

    /* The generations a model came from, a box each with its synthetic share, the last ones where not all fit. */
    private void lineage(final GuiGraphics g, final Font font, final List<NeuralStatePayload.LineageRow> generations,
                         final int x, final int y, final int w) {
        final Colours c = PALETTE.get();
        Draw.text(g, font, GameText.resolve(NeuralManagerTexts.LINEAGE), x, y, skin.dim());
        int from = generations.size();
        int taken = 0;
        while (from > 0 && taken + lineageW(font, generations.get(from - 1)) <= w) {
            from--;
            taken += lineageW(font, generations.get(from)) + LINEAGE_GAP;
        }
        int lx = x;
        final int boxY = y + 11;
        for (int i = from; i < generations.size(); i++) {
            final NeuralStatePayload.LineageRow gen = generations.get(i);
            final int edge = gen.syntheticBp() >= 5_000 ? c.red() : gen.syntheticBp() > 0 ? c.amber() : c.green();
            final int boxW = lineageW(font, gen);
            Draw.outline(g, lx, boxY, boxW, 22, edge);
            Draw.text(g, font, generationName(gen.name()), lx + 3, boxY + 2, skin.text());
            Draw.textScaled(g, font, gen.syntheticBp() / 100 + "%", lx + 3, boxY + 12, edge, 0.75F);
            lx += boxW + LINEAGE_GAP;
            if (i < generations.size() - 1) {
                Draw.text(g, font, "\u2192", lx - LINEAGE_GAP, boxY + 7, skin.dim());
            }
        }
    }

    private static int lineageW(final Font font, final NeuralStatePayload.LineageRow generation) {
        return Math.max(24, font.width(generationName(generation.name())) + 6);
    }

    /*
     * The model panel's buttons, each as wide as its words, in as many rows as they take from the panel's foot up, in
     * the window's coordinates. A language model has no Fine-tune: it comes trained; one being loaded has no Load.
     */
    private static List<PanelButton> panelButtons(final Font font, final int[] p,
                                                  final NeuralStatePayload.ModelRow row) {
        final List<TextKey> labels = new ArrayList<>();
        labels.add(NeuralManagerTexts.RENAME);
        if (!row.loadedOn().isEmpty()) {
            labels.add(NeuralManagerTexts.UNLOAD);
        } else if (row.loadingOn().isEmpty() && row.made()) {
            labels.add(NeuralManagerTexts.LOAD);
        }
        if (!row.speaks() && row.made()) {
            labels.add(NeuralManagerTexts.FINE_TUNE);
        }
        labels.add(NeuralManagerTexts.DELETE);
        final List<int[]> placed = NeuralManagerLayout.rowsOf(labels.stream().mapToInt(label ->
                buttonW(font, label)).toArray(), p[2] - 16, BAR_GAP);
        final int rows = placed.getLast()[1] + 1;
        final int top = p[1] + p[3] - 8 - rows * NeuralManagerLayout.BUTTON_H - (rows - 1) * 4;
        final List<PanelButton> out = new ArrayList<>();
        for (int i = 0; i < labels.size(); i++) {
            out.add(new PanelButton(p[0] + 8 + placed.get(i)[0], top + placed.get(i)[1]
                    * (NeuralManagerLayout.BUTTON_H + 4), buttonW(font, labels.get(i)), labels.get(i)));
        }
        return out;
    }

    private void renderDatasets(final GuiGraphics g, final Font font, final int x, final int y, final int w,
                                final int h, final int mx, final int my) {
        final Colours c = PALETTE.get();
        renderHeading(g, font, x, y, GameText.resolve(NeuralManagerTexts.DATASETS),
                GameText.resolve(NeuralManagerTexts.DATASETS_SUB));
        final int left = x + NeuralManagerLayout.left();
        final int cw = NeuralManagerLayout.contentW(w);
        final int[] list = NeuralManagerLayout.datasetsList(w, h);
        if (data.datasets().isEmpty()) {
            Draw.text(g, font, GameText.resolve(NeuralManagerTexts.NO_DATASETS), left, y + list[1] + 4, skin.dim());
        }
        // Every row's bar and share start where the widest share leaves them, so none runs past its card.
        final int shareW = Math.max(font.width(GameText.resolve(NeuralManagerTexts.NON_SYNTHETIC)),
                font.width(GameText.resolve(NeuralManagerTexts.SYNTHETIC_SHARE.with(100))));
        final int barW = cw / 4;
        final int barX = left + cw - 14 - shareW - barW;
        Draw.pushScissor(g, left, y + list[1], left + cw, y + list[1] + list[3]);
        for (int i = 0; i < data.datasets().size(); i++) {
            final NeuralStatePayload.DatasetRow row = data.datasets().get(i);
            final int ry = y + NeuralManagerLayout.datasetRowY(i) - scroll;
            if (ry + NeuralManagerLayout.DATASET_ROW_H < y + list[1] || ry > y + list[1] + list[3]) {
                continue;
            }
            final int share = row.samples() <= 0L ? 0 : (int) (row.synthetic() * 10_000L / row.samples());
            card(g, left, ry, cw, NeuralManagerLayout.DATASET_ROW_H);
            if (share >= 5_000) {
                Draw.outline(g, left, ry, cw, NeuralManagerLayout.DATASET_ROW_H, c.red());
            }
            item(g, row.item(), left + 6, ry + 10);
            Draw.text(g, font, Texts.clip(font, row.file(), barX - left - 34), left + 28, ry + 7, skin.text());
            Draw.text(g, font, Texts.clip(font, datasetLine(row), barX - left - 34), left + 28, ry + 21, skin.dim());
            share(g, barX, ry + 15, barW, share);
            Draw.text(g, font, share == 0 ? GameText.resolve(NeuralManagerTexts.NON_SYNTHETIC)
                            : GameText.resolve(NeuralManagerTexts.SYNTHETIC_SHARE.with(share / 100)),
                    barX + barW + 6, ry + 14, shareColour(share));
        }
        Draw.popScissor(g);
        scrollBar(g, left + cw - SCROLL_W, y + list[1], list[3], data.datasets().size()
                * (NeuralManagerLayout.DATASET_ROW_H + 4) - 4);
        final int by = y + NeuralManagerLayout.datasetButtonsY(h);
        final int[] row = buttons(font, left, DATASET_BUTTONS);
        skin.button(g, font, row[0], by, buttonW(font, DATASET_BUTTONS[0]), NeuralManagerLayout.BUTTON_H,
                GameText.resolve(DATASET_BUTTONS[0]), inside(mx, my, row[0] - x, by - y,
                        buttonW(font, DATASET_BUTTONS[0]), NeuralManagerLayout.BUTTON_H), false, true);
        for (int i = 1; i < DATASET_BUTTONS.length; i++) {
            button(g, font, row[i], by, buttonW(font, DATASET_BUTTONS[i]), DATASET_BUTTONS[i]);
        }
        // The legend stands under the buttons, the page's whole width its own.
        final List<String> legend = wrap(font, GameText.resolve(NeuralManagerTexts.DATASETS_LEGEND), cw);
        for (int i = 0; i < legend.size(); i++) {
            Draw.text(g, font, legend.get(i), left, by + NeuralManagerLayout.BUTTON_H + 5
                    + i * NeuralManagerLayout.LINE_H, skin.dim());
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
        scrollMost = 0;
        if (data.trainings().isEmpty()) {
            Draw.text(g, font, GameText.resolve(NeuralManagerTexts.NO_TRAINING), left, top + 4, skin.dim());
            button(g, font, left, top + 20, buttonW(font, NeuralManagerTexts.NEW_TRAINING),
                    NeuralManagerTexts.NEW_TRAINING);
            renderTrained(g, font, left, top + 46, cw, y + h - 2);
            return;
        }
        selected = Math.max(0, Math.min(data.trainings().size() - 1, selected));
        final NeuralStatePayload.TrainingRow t = data.trainings().get(selected);
        card(g, left, top, cw, 30);
        item(g, t.item(), left + 6, top + 7);
        Draw.text(g, font, Texts.clip(font, GameText.resolve(NeuralManagerTexts.TRAINING_LINE.with(t.dataset(),
                t.model())), cw - 34), left + 28, top + 5, skin.text());
        Draw.text(g, font, Texts.clip(font, GameText.resolve(NeuralManagerTexts.TRAINING_WHERE.with(t.machine(),
                t.permille() / 10, t.waiting() ? GameText.resolve(NeuralManagerTexts.WAITS)
                        : GameText.resolve(NeuralManagerTexts.LEFT.with(duration(t.ticksLeft()))))), cw - 34),
                left + 28, top + 17, skin.dim());
        final int chartW = cw * 5 / 9;
        final int chartY = top + 38;
        final int chartH = NeuralManagerLayout.trainingChartH(h);
        card(g, left, chartY, chartW, chartH);
        Draw.text(g, font, Texts.clip(font, GameText.resolve(NeuralManagerTexts.ACCURACY_ON.with(itemName(
                t.item()))), chartW - 12), left + 6, chartY + 5, skin.text());
        accuracyChart(g, font, left + 30, chartY + 20, chartW - 40, chartH - 40, t);
        final int panelX = left + chartW + NeuralManagerLayout.CARD_GAP;
        final int panelW = cw - chartW - NeuralManagerLayout.CARD_GAP;
        card(g, panelX, chartY, panelW, chartH);
        Draw.text(g, font, GameText.resolve(NeuralManagerTexts.LEARNS_FROM), panelX + 6, chartY + 5, skin.text());
        Draw.text(g, font, Texts.clip(font, GameText.resolve(NeuralManagerTexts.DATASET_SAMPLES.with(t.dataset(),
                whole(t.samples()))), panelW - 12), panelX + 6, chartY + 17, skin.dim());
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
        final TextKey[] labels = trainingButtons(t);
        final int[] row = buttons(font, left, labels);
        for (int i = 0; i < labels.length; i++) {
            button(g, font, row[i], by, buttonW(font, labels[i]), labels[i]);
        }
        final int noteX = row[labels.length] + 12;
        Draw.text(g, font, Texts.clip(font, GameText.resolve(NeuralManagerTexts.STOP_NOTE), left + cw - noteX), noteX,
                by + 4, skin.dim());
        renderTrained(g, font, left, by + NeuralManagerLayout.BUTTON_H + 8, cw, y + h - 2);
    }

    private static TextKey[] trainingButtons(final NeuralStatePayload.TrainingRow training) {
        return new TextKey[] {NeuralManagerTexts.NEW_TRAINING, training.paused() ? NeuralManagerTexts.RESUME
                : NeuralManagerTexts.PAUSE, NeuralManagerTexts.STOP};
    }

    /* The last trainings that ended, as the Operations log has them, as many as there is room for down to an end. */
    private void renderTrained(final GuiGraphics g, final Font font, final int x, final int y, final int w,
                               final int end) {
        if (data.trained().isEmpty() || y + 2 * NeuralManagerLayout.LINE_H > end) {
            return;
        }
        final Colours c = PALETTE.get();
        Draw.text(g, font, GameText.resolve(NeuralManagerTexts.TRAINED), x, y, skin.text());
        int ry = y + NeuralManagerLayout.LINE_H + 1;
        for (final NeuralStatePayload.LogRow row : data.trained()) {
            if (ry + NeuralManagerLayout.LINE_H > end) {
                return;
            }
            final int resultW = font.width(row.result());
            Draw.text(g, font, Texts.clip(font, row.said(), w - resultW - 10), x, ry, skin.dim());
            Draw.text(g, font, row.result(), x + w - resultW, ry, row.tone() == 0 ? c.green()
                    : row.tone() == 3 ? c.red() : c.amber());
            ry += NeuralManagerLayout.LINE_H;
        }
    }

    private void renderServers(final GuiGraphics g, final Font font, final int x, final int y, final int w,
                               final int h) {
        final NeuralStatePayload.ServerRow one = shownServer();
        if (one != null) {
            NeuralServerPage.draw(new PagePen(g, font, skin, hits, pointerX, pointerY), PALETTE.get(), one,
                    () -> server(ALL_SERVERS), pageScroll(), x + NeuralManagerLayout.left(),
                    y + NeuralManagerLayout.TITLE_Y + 1, NeuralManagerLayout.contentW(w), h
                            - NeuralManagerLayout.TITLE_Y - 4);
            return;
        }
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
            scrollMost = 0;
            lines(g, font, GameText.resolve(NeuralManagerTexts.NO_MACHINES), left, y + NeuralManagerLayout.BAR_Y,
                    NeuralManagerLayout.contentW(w), skin.dim());
            return;
        }
        final int across = NeuralManagerLayout.cardsAcross(w);
        final List<String> legend = new ArrayList<>();
        final List<Integer> legendTiles = new ArrayList<>();
        // The machines rack by rack, each rack under its strip, and the machines in no AI Rack after them.
        final List<NeuralStatePayload.ServerRow> rows = new ArrayList<>(data.servers());
        rows.sort(Comparator.comparingInt(row -> row.rack() == 0 ? Integer.MAX_VALUE : row.rack()));
        // All of it, however many machines there are: what does not fit is a turn of the wheel away.
        final int[] list = NeuralManagerLayout.serversList(w, h);
        Draw.pushScissor(g, left, y + list[1], left + list[2], y + list[1] + list[3]);
        hits.cutTo(left, y + list[1], list[2], list[3]);
        final int from = y + list[1] - scroll;
        int ry = from;
        int rack = 0;
        for (final NeuralStatePayload.ServerRow row : rows) {
            if (row.rack() != rack && row.rack() > 0) {
                ry += rackStrip(g, font, left, ry, NeuralManagerLayout.contentW(w) - SCROLL_W - 2, row)
                        + NeuralManagerLayout.CARD_GAP;
            }
            rack = row.rack();
            final int lines = Math.max(1, (row.cards().size() + across - 1) / across);
            final int height = NeuralManagerLayout.serverH(lines);
            final boolean hot = row.clockPercent() < 100;
            // A machine opens on its own page, its cards seen from above.
            if (inside(pointerX, pointerY, left, ry, list[2] - SCROLL_W, height - 4)) {
                g.fill(left, ry, left + list[2] - SCROLL_W, ry + height - 4, skin.listHover());
            }
            hits.add("server." + row.name(), left, ry, list[2] - SCROLL_W, height - 4, () -> server(row.name()));
            Draw.text(g, font, Texts.clip(font, row.name(), NeuralManagerLayout.SERVER_NAME_W - 4), left + 2, ry + 4,
                    skin.text());
            Draw.text(g, font, row.celsius() < 0 ? "-" : row.celsius() + " C", left + 2, ry + 16,
                    hot ? c.amber() : skin.dim());
            Draw.text(g, font, GameText.resolve(NeuralManagerTexts.CLOCK.with(row.clockPercent())), left + 2, ry + 28,
                    hot ? c.amber() : skin.dim());
            for (int k = 0; k < row.cards().size(); k++) {
                final int cy = ry + k / across * (NeuralManagerLayout.CARD_H + 4);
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
                    DesktopItems.item(g, new ItemStack(iconItem(card.icon())), cx + 16, cy + 6);
                    if (!legend.contains(card.model())) {
                        legend.add(card.model());
                        legendTiles.add(tileColour(card.tile()));
                    }
                }
                Draw.textCentered(g, font, memory(card.vramMb()), cx + NeuralManagerLayout.CARD_W / 2, cy + 34,
                        free ? skin.text() : inkOn(tileColour(card.tile())));
            }
            ry += height;
        }
        hits.uncut();
        Draw.popScissor(g);
        scrollBar(g, left + list[2] - SCROLL_W, y + list[1], list[3], ry - from);
        int lx = left;
        for (int i = 0; i < legend.size(); i++) {
            final String name = Texts.clip(font, legend.get(i), left + list[2] - lx - 16);
            g.fill(lx, y + h - 14, lx + 12, y + h - 4, legendTiles.get(i));
            Draw.text(g, font, name, lx + 16, y + h - 13, skin.dim());
            lx += 24 + font.width(name);
            if (lx + 30 > left + list[2]) {
                break;
            }
        }
    }

    /* The machine whose page is open: the one chosen, or the only one there is; null for the list of them all. */
    @Nullable
    private NeuralStatePayload.ServerRow shownServer() {
        if (data == null || server.equals(ALL_SERVERS)) {
            return null;
        }
        return data.servers().stream().filter(row -> row.name().equals(server)).findFirst()
                .orElse(data.servers().size() == 1 ? data.servers().getFirst() : null);
    }

    private void server(final String name) {
        server = name;
        scroll = 0;
    }

    /* How far the list of the page drawn may be scrolled, as that page says. */
    private void reaches(final int most) {
        scrollMost = most;
        scroll = Math.max(0, Math.min(most, scroll));
    }

    /*
     * An AI Rack's strip over its machines: its number, its CDU's water, its Power Shelf, its Interconnect and its
     * CS-3s; how tall it stands.
     */
    private int rackStrip(final GuiGraphics g, final Font font, final int x, final int y, final int w,
                          final NeuralStatePayload.ServerRow row) {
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
        if (row.wafers() > 0) {
            // A CS-3 has no node of its own: it is the rack's, and lends its wafer to the AI Servers under it.
            parts.add(GameText.resolve(NeuralManagerTexts.WAFERS.with(row.wafers(),
                    memory(row.wafers() * WaferScale.WAFER_BYTES / BYTES_A_MB))));
        }
        // In a narrow window the strip takes as many lines as its parts need, so every one of them still reads.
        final List<int[]> placed = NeuralManagerLayout.rowsOf(parts.stream().mapToInt(font::width).toArray(), w - 16,
                STRIP_GAP);
        final int tall = NeuralManagerLayout.BAR_H + placed.getLast()[1] * NeuralManagerLayout.LINE_H;
        card(g, x, y, w, tall);
        for (int i = 0; i < parts.size(); i++) {
            Draw.text(g, font, parts.get(i), x + 8 + placed.get(i)[0], y + 5
                    + placed.get(i)[1] * NeuralManagerLayout.LINE_H, i == 0 ? skin.text() : skin.dim());
        }
        return tall;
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

    private void renderPc(final GuiGraphics g, final Font font, final int x, final int y, final int w,
                          final int h) {
        NeuralPcPage.draw(new PagePen(g, font, skin, hits, pointerX, pointerY), PALETTE.get(), data.pc(),
                (id, name) -> send(NeuralRequestPayload.UNLOAD, id, data.pc().name()),
                () -> loading.open(data.models(), notLoadedHere(), data.pc().name()), pageScroll(),
                x + NeuralManagerLayout.left(), y + NeuralManagerLayout.TITLE_Y + 1, NeuralManagerLayout.contentW(w),
                h - NeuralManagerLayout.TITLE_Y - 4);
    }

    /* The first model that is not on this computer yet, which is what its Load is most likely for. */
    private String notLoadedHere() {
        return data.models().stream().filter(NeuralStatePayload.ModelRow::made)
                .filter(model -> data.pc().machine().held().stream().noneMatch(row -> row.id().equals(model.id())))
                .map(NeuralStatePayload.ModelRow::id).findFirst().orElse("");
    }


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
            Draw.text(g, font, Texts.clip(font, row.name(), cols[1] - cols[0] - 4), x + cols[0] + 2, ry, ink);
            Draw.text(g, font, Texts.clip(font, row.architecture().toUpperCase(Locale.ROOT), cols[2] - cols[1] - 4),
                    x + cols[1] + 2, ry, ink);
            Draw.text(g, font, row.known().isEmpty() ? "-" : row.known().getFirst().bp() / 100 + "%", x + cols[2] + 2,
                    ry, ink);
            Draw.text(g, font, Texts.clip(font, GameText.resolve(!row.loadingOn().isEmpty()
                    ? NeuralManagerTexts.LOADING.with(row.loadingOn(), row.loadingPercent())
                    : row.loadedOn().isEmpty() ? NeuralManagerTexts.ON_DISK.text()
                    : NeuralManagerTexts.LOADED_ON.with(row.loadedOn())), list[0] + list[2] - cols[3] - 4),
                    x + cols[3] + 2, ry, ink);
        }
        if (!rows.isEmpty()) {
            final NeuralStatePayload.ModelRow row = rows.get(selected);
            final String knows = row.known().isEmpty() ? "-" : itemName(row.known().getFirst().item());
            Draw.text(g, font, Texts.clip(font, GameText.resolve(NeuralManagerTexts.CLASSIC_DETAIL.with(row.name(),
                    knows, UnitFormatter.forCurrentLocale().compact(row.bytes(), Unit.BYTES))), list[2] - 6),
                    x + list[0] + 3, y + list[1] + list[3] - 24, skin.text());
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
        if (saying()) {
            // What came of the last action takes the status line while it is news.
            Draw.text(g, font, Texts.clip(font, GameText.resolve(said), w - 6), x + 3, sy + 2, skin.text());
            return;
        }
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
                    case 3 -> openLoading();
                    default -> unloadSelected();
                }
            }
        }
    }

    /* ---------------------------------------------------------------- clicks on the rich pages ------------ */

    private void clickModels(final int mx, final int my) {
        final List<NeuralStatePayload.ModelRow> rows = shownModels();
        final int[] list = NeuralManagerLayout.modelsList(width, pageH);
        final Font font = Minecraft.getInstance().font;
        if (rows.isEmpty()) {
            if (inside(mx, my, list[0], list[1] + 18, buttonW(font, NeuralManagerTexts.NEW_MODEL),
                    NeuralManagerLayout.BUTTON_H)) {
                open(Dialog.CREATE);
            }
            return;
        }
        if (inside(mx, my, list[0], list[1], list[2], list[3])) {
            for (int i = 0; i < rows.size(); i++) {
                if (inside(mx, my + scroll, list[0], NeuralManagerLayout.modelRowY(i), list[2],
                        NeuralManagerLayout.MODEL_ROW_H)) {
                    selected = i;
                }
            }
            return;
        }
        final NeuralStatePayload.ModelRow row = rows.get(Math.min(selected, rows.size() - 1));
        final int[] p = NeuralManagerLayout.modelPanel(width, pageH);
        for (final PanelButton each : panelButtons(font, p, row)) {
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
                loading.open(data.models(), row.id(), "");
            } else {
                send(NeuralRequestPayload.UNLOAD, row.id(), row.loadedOn().split(", ")[0]);
            }
            return;
        }
    }

    private void clickDatasets(final int mx, final int my) {
        final int ry = NeuralManagerLayout.datasetButtonsY(pageH);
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
        final Font font = Minecraft.getInstance().font;
        if (data.trainings().isEmpty()) {
            if (inside(mx, my, left, top + 20, buttonW(font, NeuralManagerTexts.NEW_TRAINING),
                    NeuralManagerLayout.BUTTON_H)) {
                open(Dialog.TRAIN);
            }
            return;
        }
        final int by = top + 38 + NeuralManagerLayout.trainingChartH(pageH) + 8;
        final NeuralStatePayload.TrainingRow t = data.trainings().get(Math.min(selected,
                data.trainings().size() - 1));
        final TextKey[] labels = trainingButtons(t);
        final int pressed = pressed(mx, my, by, buttons(font, left, labels), labels, font);
        switch (pressed) {
            case 0 -> open(Dialog.TRAIN);
            case 1 -> send(NeuralRequestPayload.PAUSE, t.id());
            case 2 -> send(NeuralRequestPayload.STOP, t.id());
            default -> {
                if (inside(mx, my, left, top, NeuralManagerLayout.contentW(width), 30)) {
                    selected = (selected + 1) % data.trainings().size();
                }
            }
        }
    }

    /* Which of a row of buttons a click lands on, each starting where {@code starts} says, or -1 for none. */
    private static int pressed(final int mx, final int my, final int y, final int[] starts, final TextKey[] labels,
                               final Font font) {
        for (int i = 0; i < labels.length; i++) {
            if (inside(mx, my, starts[i], y, buttonW(font, labels[i]), NeuralManagerLayout.BUTTON_H)) {
                return i;
            }
        }
        return -1;
    }

    /* ---------------------------------------------------------------- dialogs ----------------------------- */

    /*
     * The state just sent in the old one's place. A dialog left open goes on about what it was opened for: each thing
     * chosen in it is found again in the new lists by its name, and one that is gone falls back to the first choice.
     */
    private void take(final NeuralStatePayload now) {
        if (!now.note().english().isEmpty()) {
            said = now.note();
            refused = now.refused();
            saidAt = Util.getMillis();
        }
        if (data == null || dialog == Dialog.NONE) {
            data = now;
            return;
        }
        final NeuralStatePayload.ModelRow model = selectedModel();
        final List<String> picked = new ArrayList<>();
        for (int i = 0; i < lists.size(); i++) {
            picked.add(picked(i));
        }
        data = now;
        if (dialog == Dialog.CREATING) {
            answered(now);
            return;
        }
        for (int i = 0; i < lists.size(); i++) {
            offer(i, picked.get(i));
        }
        if (model == null) {
            return;
        }
        final List<NeuralStatePayload.ModelRow> rows = face == Face.RICH ? shownModels() : now.models();
        final int at = rows.stream().map(NeuralStatePayload.ModelRow::id).toList().indexOf(model.id());
        if (at >= 0) {
            selected = at;
        } else if (dialog == Dialog.RENAME) {
            close();
        }
    }

    /*
     * What the computer said to a new model just asked for: begun, and the terminal shows its weights being written; or
     * refused, and the dialog it was asked in comes back as it was left, with why, for another try.
     */
    private void answered(final NeuralStatePayload now) {
        if (begun || now.note().english().isEmpty()) {
            return;
        }
        if (now.refused()) {
            dialog = Dialog.CREATE;
            // On the file's name, what most often has to change for the next try to be taken.
            form.focus(fields.getLast());
        } else {
            begun = true;
        }
    }

    private void open(final Dialog which) {
        close();
        final NeuralStatePayload.ModelRow model = selectedModel();
        dialog = which;
        for (int i = 0; i < which.choiceRows; i++) {
            final int row = i;
            offers.add(List.of());
            offersRead.add(List.of());
            lists.add(form.add(new Dropdown(List.of(), () -> choices[row], index -> choose(row, index),
                    word -> word)));
        }
        for (int i = 0; i < which.choiceRows; i++) {
            offer(i, opensOn(i, model));
        }
        switch (which) {
            case GENERATE -> digits("64");
            case TRAIN -> digits("10");
            case SAMPLE -> {
                digits("64");
                suggested = datasetFile();
                words(suggested);
            }
            case CREATE -> {
                words(GameText.resolve(NeuralManagerTexts.NEW_MODEL_NAME));
                digits("100000");
                digits("4096");
                words(newModelFile());
            }
            case RENAME -> words(model == null ? "" : model.name());
            default -> { }
        }
        if (!fields.isEmpty()) {
            form.focus(fields.getFirst());
            fields.getFirst().selectAll();
        }
    }

    /* Closes the open dialog, whatever was filled in let go. */
    private void close() {
        dialog = Dialog.NONE;
        form.clear();
        lists.clear();
        fields.clear();
        offers.clear();
        offersRead.clear();
        choices = new int[4];
        iconTab = 0;
        iconChoice = 0;
        tileChoice = 0;
        making = "";
        begun = false;
        suggested = "";
    }

    /* What the dialog's list {@code row} opens on: the model chosen on its page, where the dialog can use it. */
    private String opensOn(final int row, @Nullable final NeuralStatePayload.ModelRow model) {
        final boolean chosen = model != null && (face == Face.CLASSIC || page == MODELS);
        return switch (dialog) {
            case GENERATE -> row == 0 && chosen && !itemsOf(List.of(model)).isEmpty() ? model.id()
                    : row == 2 ? PRIORITIES[1] : "";
            case TRAIN -> row == 0 && chosen ? model.id() : "";
            case CREATE -> Architecture.MLP.serializedName();
            default -> "";
        };
    }

    /* What the dialog's list {@code row} offers, each by what the network calls it; empty stands for no choice. */
    private List<String> offeredIn(final int row) {
        final List<String> out = new ArrayList<>();
        switch (dialog) {
            case GENERATE -> {
                switch (row) {
                    case 0 -> {
                        out.add("");
                        data.models().stream().filter(model -> !itemsOf(List.of(model)).isEmpty())
                                .forEach(model -> out.add(model.id()));
                    }
                    case 1 -> {
                        out.add("");
                        out.addAll(data.stores());
                    }
                    case 2 -> out.addAll(List.of(PRIORITIES));
                    default -> {
                        final NeuralStatePayload.ModelRow model = modelOf(picked(0));
                        out.addAll(itemsOf(model == null ? data.models() : List.of(model)));
                    }
                }
            }
            case TRAIN -> {
                switch (row) {
                    case 0 -> data.models().stream().filter(model -> model.made() && !model.speaks())
                            .forEach(model -> out.add(model.id()));
                    case 1 -> {
                        out.add("");
                        out.addAll(data.machines());
                    }
                    default -> data.datasets().forEach(dataset -> out.add(dataset.path()));
                }
            }
            case SAMPLE -> {
                if (row == 0) {
                    out.add("");
                    out.addAll(data.stores());
                } else {
                    data.samples().forEach(sample -> out.add(sample.item()));
                }
            }
            case CREATE -> ARCHITECTURES.forEach(architecture -> out.add(architecture.serializedName()));
            default -> { }
        }
        return out;
    }

    /* How the dialog's list {@code row} reads what it offers as {@code id}. */
    private String read(final int row, final String id) {
        return switch (dialog) {
            case GENERATE -> switch (row) {
                case 0 -> id.isEmpty() ? GameText.resolve(NeuralManagerTexts.ANY_MODEL) : modelName(id);
                case 1 -> id.isEmpty() ? GameText.resolve(NeuralManagerTexts.THE_NETWORK) : id;
                case 2 -> id;
                default -> itemName(id);
            };
            case TRAIN -> switch (row) {
                case 0 -> modelName(id);
                case 1 -> id.isEmpty() ? GameText.resolve(NeuralManagerTexts.THE_FASTEST) : id;
                default -> data.datasets().stream().filter(dataset -> dataset.path().equals(id))
                        .map(NeuralStatePayload.DatasetRow::file).findFirst().orElse(id);
            };
            case SAMPLE -> row == 1 ? itemName(id) : id.isEmpty() ? GameText.resolve(NeuralManagerTexts.EVERY_SERVER)
                    : id;
            case CREATE -> id.toUpperCase(Locale.ROOT);
            default -> id;
        };
    }

    /* Fills the dialog's list {@code row} with what it offers now, {@code keep} chosen again while it is offered. */
    private void offer(final int row, final String keep) {
        final List<String> now = List.copyOf(offeredIn(row));
        final List<String> words = now.stream().map(id -> read(row, id)).toList();
        choices[row] = Math.max(0, now.indexOf(keep));
        if (now.equals(offers.get(row)) && words.equals(offersRead.get(row))) {
            return; // an open list stays open under the player's pointer
        }
        offers.set(row, now);
        offersRead.set(row, words);
        final List<Supplier<String>> options = new ArrayList<>();
        words.forEach(word -> options.add(() -> word));
        lists.get(row).setOptions(options);
    }

    private void choose(final int row, final int index) {
        // An arrow pressed on a list with nothing in it names the place before its first.
        choices[row] = Math.max(0, index);
        if (dialog == Dialog.GENERATE && row == 0) {
            offer(3, picked(3));
        } else if (dialog == Dialog.SAMPLE && row == 1) {
            // The file follows the item for as long as the player leaves its name alone.
            final TextField file = fields.get(1);
            final boolean own = file.edit().equals(suggested);
            suggested = datasetFile();
            if (own) {
                file.set(suggested);
            }
        }
    }

    /* The dialog's lists on what somebody else at the machine chose in them. */
    private void chooseAll(final List<Integer> told) {
        for (int i = 0; i < Math.min(told.size(), Math.min(choices.length, lists.size())); i++) {
            if (choices[i] != told.get(i)) {
                choose(i, told.get(i));
            }
        }
    }

    /* What the dialog's list {@code row} has chosen, by what the network calls it; empty for no choice, or nothing. */
    private String picked(final int row) {
        return row < offers.size() && choices[row] < offers.get(row).size() ? offers.get(row).get(choices[row]) : "";
    }

    /* The items {@code models} generate, those of the loaded ones first. */
    private static List<String> itemsOf(final List<NeuralStatePayload.ModelRow> models) {
        final Set<String> out = new LinkedHashSet<>();
        models.stream().filter(model -> !model.forecasts() && !model.speaks())
                .sorted(Comparator.comparing(model -> model.loadedOn().isEmpty()))
                .forEach(model -> model.known().stream().map(NeuralStatePayload.KnownRow::item)
                        .filter(item -> ModelIcons.itemOf(item) != Items.AIR).forEach(out::add));
        return List.copyOf(out);
    }

    @Nullable
    private NeuralStatePayload.ModelRow modelOf(final String id) {
        return data.models().stream().filter(model -> model.id().equals(id)).findFirst().orElse(null);
    }

    @Nullable
    private NeuralStatePayload.ModelRow modelAt(final String path) {
        return path.isEmpty() ? null : data.models().stream().filter(model -> model.path().equals(path)).findFirst()
                .orElse(null);
    }

    /* A model by its name, and by its file too where another goes by the same name, as its generations do. */
    private String modelName(final String id) {
        final NeuralStatePayload.ModelRow model = modelOf(id);
        if (model == null) {
            return id;
        }
        final boolean shared = data.models().stream().anyMatch(other -> !other.id().equals(id)
                && other.name().equals(model.name()));
        return shared ? model.name() + " (" + model.file() + ")" : model.name();
    }

    /* The dataset the item chosen is sampled into, named after it. */
    private String datasetFile() {
        final String id = picked(1);
        return DATASETS_FOLDER + (id.isEmpty() ? "samples" : id.substring(id.indexOf(':') + 1).replace('/', '_'))
                + DATASET_ENDING;
    }

    /* The file a new model is offered: one no model of the network has, so making it wipes none. */
    private String newModelFile() {
        final Set<String> taken = new HashSet<>();
        data.models().forEach(model -> taken.add(model.file()));
        String name = NEW_MODEL_FILE;
        for (int i = 2; taken.contains(name); i++) {
            name = NEW_MODEL_FILE + "-" + i;
        }
        return MODELS_FOLDER + name + MODEL_ENDING;
    }

    /* Whether the dialog has all its OK needs. */
    private boolean ready() {
        return switch (dialog) {
            case GENERATE -> !picked(3).isEmpty() && parse(value(0), 0L) > 0L;
            case TRAIN -> !picked(0).isEmpty() && !picked(2).isEmpty();
            case SAMPLE -> !picked(1).isEmpty() && parse(value(0), 0L) > 0L && !value(1).isEmpty();
            case CREATE -> !value(0).isEmpty() && parse(value(1), 0L) > 0L && parse(value(2), 0L) > 0L
                    && !value(3).isEmpty();
            case RENAME -> !value(0).isEmpty();
            default -> true;
        };
    }

    /* What keeps the dialog from being ready that typing in it will not mend, or empty for nothing. */
    private Text missing() {
        return switch (dialog) {
            case GENERATE -> picked(3).isEmpty() ? NeuralManagerTexts.KNOWS_NO_ITEM.text() : Text.EMPTY;
            case TRAIN -> picked(0).isEmpty() ? NeuralManagerTexts.NO_MODELS.text()
                    : picked(2).isEmpty() ? NeuralManagerTexts.NO_DATASETS.text() : Text.EMPTY;
            case SAMPLE -> picked(1).isEmpty() ? NeuralManagerTexts.NOTHING_TO_SAMPLE.text() : Text.EMPTY;
            default -> Text.EMPTY;
        };
    }

    private TextKey okLabel() {
        final NeuralStatePayload.ModelRow made = dialog == Dialog.CREATING ? modelAt(making) : null;
        return made != null && made.made() ? NeuralManagerTexts.CLOSE : dialog.ok;
    }

    /*
     * Where the dialog's buttons stand in its box, each as wide as its words: OK's x and width, Cancel's, 0 wide while
     * there is nothing left to cancel, and their y.
     */
    private int[] dialogButtons(final Font font, final int[] box) {
        final int cancelW = dialog == Dialog.CREATING ? 0 : Math.max(NeuralManagerLayout.DIALOG_BUTTON_W,
                buttonW(font, NeuralManagerTexts.CANCEL));
        final int okW = Math.max(NeuralManagerLayout.DIALOG_BUTTON_W, buttonW(font, okLabel()));
        final int cancelX = box[2] - NeuralManagerLayout.PAD - cancelW;
        return new int[] {cancelX - (cancelW == 0 ? 0 : BAR_GAP) - okW, okW, cancelX, cancelW,
            box[3] - NeuralManagerLayout.PAD - NeuralManagerLayout.BUTTON_H};
    }

    /* Moves the keyboard to the dialog's next field or list, or the one before, round and round, as Tab does. */
    private void nextField(final boolean back) {
        final List<UiComponent> all = form.children();
        if (all.isEmpty()) {
            return;
        }
        // A list left open would go on lying over the field the keyboard went to, and take the next click.
        form.closeOverlay();
        final int now = all.indexOf(form.focusedChild());
        form.focus(all.get(Math.floorMod(now < 0 ? (back ? -1 : 0) : now + (back ? -1 : 1), all.size())));
    }

    private void clickDialog(final double rawX, final double rawY, final int button) {
        if (dialog != Dialog.CREATING && form.overlayOpen()) {
            // A list dropped down lies over the buttons and takes the click, or closes on one outside it.
            form.mouseClicked(rawX, rawY, button);
            return;
        }
        final int[] box = dialogAt;
        final int bx = (int) rawX - box[0];
        final int by = (int) rawY - box[1];
        final int[] foot = dialogButtons(Minecraft.getInstance().font, box);
        if (inside(bx, by, foot[2], foot[4], foot[3], NeuralManagerLayout.BUTTON_H)) {
            close();
            return;
        }
        if (inside(bx, by, foot[0], foot[4], foot[1], NeuralManagerLayout.BUTTON_H)) {
            confirm();
            return;
        }
        if (dialog != Dialog.CREATING) {
            form.mouseClicked(rawX, rawY, button);
        }
        if (dialog == Dialog.RENAME) {
            clickRenameGrid(bx, by);
        }
    }

    /* What the dialog's OK asks of the computer; nothing until it has all it needs. */
    private void confirm() {
        if (!ready()) {
            return;
        }
        final NeuralStatePayload.ModelRow model = selectedModel();
        final NeuralStatePayload.ModelRow picked = modelOf(picked(0));
        switch (dialog) {
            case GENERATE -> send(NeuralRequestPayload.GENERATE, picked == null ? "" : picked.path(), picked(3),
                    value(0), picked(1), picked(2));
            case TRAIN -> send(NeuralRequestPayload.TRAIN, picked == null ? "" : picked.path(), picked(2), picked(1),
                    value(0));
            case SAMPLE -> send(NeuralRequestPayload.SAMPLE, picked(1), value(0), picked(0), value(1));
            case CREATE -> {
                making = value(3).toLowerCase(Locale.ROOT).endsWith(MODEL_ENDING) ? value(3)
                        : value(3) + MODEL_ENDING;
                send(NeuralRequestPayload.CREATE, value(0), ModelIcons.ITEM + "minecraft:diamond", TILES[0],
                        picked(0), value(1), value(2), making);
                // The dialog keeps what was filled in, for when the computer refuses it, and nothing typed at the
                // terminal goes on changing it out of sight.
                form.focus(null);
                dialog = Dialog.CREATING;
                begun = false;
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
            default -> { }
        }
        close();
    }

    /* Under a dialog's fields: what it still lacks, why the computer last refused it, or how much there is to read. */
    private void renderFoot(final GuiGraphics g, final Font font, final int bx, final int by, final int[] box) {
        final int y = by + NeuralManagerLayout.dialogFieldY(lists.size() + fields.size()) + 4;
        final int w = box[2] - 2 * NeuralManagerLayout.PAD;
        final Text lacks = missing();
        if (!lacks.english().isEmpty()) {
            lines(g, font, GameText.resolve(lacks), bx + NeuralManagerLayout.PAD, y, w, PALETTE.get().red());
        } else if (dialog == Dialog.CREATE && refused && saying()) {
            lines(g, font, GameText.resolve(said), bx + NeuralManagerLayout.PAD, y, w, PALETTE.get().red());
        } else if (dialog == Dialog.SAMPLE) {
            final long held = data.samples().stream().filter(sample -> sample.item().equals(picked(1)))
                    .mapToLong(NeuralStatePayload.SampleRow::held).findFirst().orElse(0L);
            lines(g, font, GameText.resolve(NeuralManagerTexts.HELD_AND_USED_UP.with(whole(held))),
                    bx + NeuralManagerLayout.PAD, y, w, skin.dim());
        }
    }

    private void renderGenerateFoot(final GuiGraphics g, final Font font, final int bx, final int by,
                                    final int[] box) {
        final String item = picked(3);
        if (item.isEmpty()) {
            renderFoot(g, font, bx, by, box);
            return;
        }
        final Colours c = PALETTE.get();
        final int y0 = by + NeuralManagerLayout.dialogFieldY(5) + 4;
        g.fill(bx + 10, y0, bx + box[2] - 10, y0 + 12, c.tint());
        Draw.text(g, font, GameText.resolve(NeuralManagerTexts.WHAT_IT_TAKES), bx + 14, y0 + 2, skin.text());
        final long amount = parse(value(0), 0L);
        // With no model chosen, the best of those that know the item is the one the network takes.
        final NeuralStatePayload.ModelRow model = modelOf(picked(0));
        final int accuracy = (model == null ? data.models() : List.of(model)).stream()
                .flatMap(each -> each.known().stream()).filter(known -> known.item().equals(item))
                .mapToInt(NeuralStatePayload.KnownRow::bp).max().orElse(0);
        // The network goes on until every one asked for came out right, and what it misses on the way is slop.
        final long misses = accuracy <= 0 ? 0L : (long) (amount * (10_000.0 - accuracy) / accuracy);
        final int valueX = bx + 14 + Math.max(font.width(GameText.resolve(NeuralManagerTexts.GOOD)),
                font.width(GameText.resolve(NeuralManagerTexts.MISSES))) + 10;
        final int valueW = bx + box[2] - 10 - valueX;
        Draw.text(g, font, GameText.resolve(NeuralManagerTexts.GOOD), bx + 14, y0 + 16, skin.dim());
        Draw.text(g, font, Texts.clip(font, GameText.resolve(NeuralManagerTexts.GOOD_LINE.with(whole(amount),
                itemName(item), accuracy / 100)), valueW), valueX, y0 + 16, c.green());
        Draw.text(g, font, GameText.resolve(NeuralManagerTexts.MISSES), bx + 14, y0 + 28, skin.dim());
        Draw.text(g, font, Texts.clip(font, GameText.resolve(NeuralManagerTexts.MISSES_LINE.with(whole(misses))),
                valueW), valueX, y0 + 28, c.amber());
        lines(g, font, GameText.resolve(NeuralManagerTexts.INTO_NOTE), bx + 14, y0 + 42, box[2] - 28, skin.dim());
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
                DesktopItems.item(g, new ItemStack(ICON_ITEMS[i]), cx + 4, cy + 4);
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
            DesktopItems.item(g, new ItemStack(ICON_ITEMS[iconChoice]), px + 10, gy + 22);
        }
        final int wordsW = box[2] / 2 - 22 - 40;
        Draw.text(g, font, Texts.clip(font, value(0), wordsW), px + 36, gy + 18, skin.text());
        Draw.text(g, font, Texts.clip(font, model.file(), wordsW), px + 36, gy + 29, skin.dim());
        Draw.text(g, font, Texts.clip(font, architectureLine(model), wordsW), px + 36, gy + 40, skin.dim());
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
    private void renderCreating(final GuiGraphics g, final Font font, final int bx, final int by, final int[] box,
                                @Nullable final NeuralStatePayload.ModelRow made) {
        final Colours c = PALETTE.get();
        final int tx = bx + 10;
        final int ty = by + 20;
        final int tw = box[2] - 20;
        final int th = box[3] - 116;
        g.fill(tx, ty, tx + tw, ty + th, c.terminal());
        if (made == null || !begun) {
            Draw.text(g, font, "> " + GameText.resolve(NeuralManagerTexts.ASKING), tx + 4, ty + 4, c.terminalInk());
            return;
        }
        Draw.text(g, font, Texts.clip(font, "> " + GameText.resolve(NeuralManagerTexts.CREATING_LINE.with(made.file(),
                made.architecture().toUpperCase(Locale.ROOT), UnitFormatter.forCurrentLocale().compact(
                        made.parameters()), UnitFormatter.forCurrentLocale().compact(made.bytes(), Unit.BYTES))),
                tw - 8), tx + 4, ty + 4, c.terminalInk());
        final int lines = Math.max(1, (th - 20) / 10);
        final int written = Math.max(1, made.writtenPermille() * lines / 1_000);
        for (int i = 0; i < written && i < lines; i++) {
            Draw.text(g, font, Texts.clip(font, weightsLine(made.id().hashCode() + i * 31), tw - 14), tx + 10,
                    ty + 16 + i * 10, c.terminalInk());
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

    /*
     * Asks as the window opens, for its network's disks to be looked over too. Only the window of the player at the
     * screen: one made for a monitor's face in the world is made again each time the face is, by everybody who sees
     * it, and shows what the network knows already.
     */
    private void askAsItOpens() {
        if (OffscreenDesktop.drawingFace()) {
            ask();
        } else {
            send(NeuralRequestPayload.LOOK, NeuralRequestPayload.OPENED);
        }
    }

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
        final String wanted = search.query();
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

    /** Opens the choice of where the model selected, or the first there is, is loaded. */
    public void openLoading() {
        final NeuralStatePayload.ModelRow model = selectedModel();
        loading.open(data.models(), model == null ? "" : model.id(), "");
    }

    /** The middle of what was drawn as {@code id} on the page, or on the choice of where a model is loaded. */
    public int @Nullable [] pointOf(final String id) {
        return loading.isOpen() ? loading.centre(id) : hits.centre(id);
    }

    /** How many machines the choice of where a model is loaded was told of; 0 before the answer. */
    public int placesTold() {
        final LoadPlacesPayload told = loading.places();
        return told == null ? 0 : told.machines().size();
    }

    private void unloadSelected() {
        final NeuralStatePayload.ModelRow model = selectedModel();
        if (model != null && !model.loadedOn().isEmpty()) {
            send(NeuralRequestPayload.UNLOAD, model.id(), model.loadedOn().split(", ")[0]);
        }
    }

    /* Adds a field to the open dialog that takes any words, holding {@code value}. */
    private void words(final String value) {
        fields.add(form.add(new TextField(NeuralRequestPayload.MOST_CHARS)).set(value));
    }

    /* Adds a field that takes a whole number, holding {@code value}: a letter typed in one would read as nothing. */
    private void digits(final String value) {
        fields.add(form.add(new TextField(MOST_DIGITS) {

            @Override
            protected boolean accepts(final char c) {
                return c >= '0' && c <= '9';
            }
        }).set(value));
    }

    /* What the dialog's field {@code index} holds, as it is being typed. */
    private String value(final int index) {
        return index < fields.size() ? fields.get(index).edit().strip() : "";
    }

    /* Whether what came of the last action is still news. */
    private boolean saying() {
        return !said.english().isEmpty() && Util.getMillis() - saidAt < SAID_MILLIS;
    }

    /* Where the page shown stands, for the ones drawn apart: they say how far they go, and their bar where to. */
    private NeuralServerPage.Scroll pageScroll() {
        return new NeuralServerPage.Scroll(scroll, this::reaches, to -> scroll = to);
    }

    /*
     * The page's scroll bar at its right edge, over {@code room} pixels of {@code whole}, which also says how far the
     * wheel moves it; nothing where all of it shows.
     */
    private void scrollBar(final GuiGraphics g, final int x, final int y, final int room, final int whole) {
        scrollMost = Math.max(0, whole - room);
        scroll = Math.max(0, Math.min(scrollMost, scroll));
        if (scrollMost == 0) {
            return;
        }
        final int thumb = Math.max(8, room * room / Math.max(1, whole));
        g.fill(x, y, x + SCROLL_W, y + room, skin.edge());
        final int at = y + (room - thumb) * scroll / scrollMost;
        skin.scrollThumb(g, x, at, SCROLL_W, thumb);
        ScrollGrips.upright(g, x, y, SCROLL_W, room, at, thumb, scrollMost, to -> scroll = to);
    }

    /* Draws {@code text} on as many lines as {@code w} pixels take it in; where the line after them stands. */
    private static int lines(final GuiGraphics g, final Font font, final String text, final int x, final int y,
                             final int w, final int ink) {
        int at = y;
        for (final String line : wrap(font, text, w)) {
            Draw.text(g, font, line, x, at, ink);
            at += NeuralManagerLayout.LINE_H;
        }
        return at;
    }

    private void button(final GuiGraphics g, final Font font, final int x, final int y, final int w,
                        final TextKey label) {
        final boolean over = dialog == Dialog.NONE
                && inside(pointerX, pointerY, x, y, w, NeuralManagerLayout.BUTTON_H);
        skin.button(g, font, x, y, w, NeuralManagerLayout.BUTTON_H, GameText.resolve(label), over, false, false);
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

    /* The chip that says how a model stands, ending at {@code right}; how wide it is. */
    private int tag(final GuiGraphics g, final Font font, final int right, final int y,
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
        } else if (!row.loadingOn().isEmpty()) {
            text = GameText.resolve(NeuralManagerTexts.LOADING_SHORT.with(row.loadingPercent()));
            ink = c.accent();
            ground = c.tint();
        } else if (row.speaks()) {
            // It comes trained, and knows no item because it makes none.
            text = GameText.resolve(NeuralManagerTexts.LANGUAGE_MODEL);
            ink = c.accent();
            ground = c.tint();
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
        return w;
    }

    private void tile(final GuiGraphics g, final String icon, final String tile, final int x, final int y) {
        g.fill(x, y, x + 28, y + 28, tileColour(tile));
        DesktopItems.item(g, new ItemStack(iconItem(icon)), x + 6, y + 6);
    }

    private void item(final GuiGraphics g, final String id, final int x, final int y) {
        final Item item = ModelIcons.itemOf(id);
        if (item != Items.AIR) {
            DesktopItems.item(g, new ItemStack(item), x, y);
        }
    }

    private void renderItemScaled(final GuiGraphics g, final Item item, final int x, final int y, final float scale) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0F);
        g.pose().scale(scale, scale, 1F);
        DesktopItems.item(g, new ItemStack(item), 0, 0);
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

    /* What a model knows on one line: each thing's picture with its share, and how many more at the end. */
    private int knownInOneLine(final GuiGraphics g, final Font font, final NeuralStatePayload.ModelRow row, final int x,
                               final int y, final int w) {
        int at = x;
        for (int i = 0; i < row.known().size(); i++) {
            final NeuralStatePayload.KnownRow known = row.known().get(i);
            final String share = known.bp() / 100 + "%";
            final String rest = i == row.known().size() - 1 ? "" : "+" + (row.known().size() - 1 - i);
            final int wide = 18 + font.width(share) + 4;
            if (i > 0 && at + wide + font.width(rest) > x + w) {
                Draw.text(g, font, "+" + (row.known().size() - i), at, y, skin.dim());
                break;
            }
            item(g, known.item(), at, y - 4);
            Draw.text(g, font, share, at + 18, y, row.collapsed() ? PALETTE.get().red() : skin.text());
            at += wide;
        }
        return y + 13;
    }

    /* The machine whose disk a model's file is on, after what it is: two copies of one are told apart by it. */
    private String placeLine(final NeuralStatePayload.ModelRow row) {
        return row.on().isEmpty() ? architectureLine(row)
                : GameText.resolve(NeuralManagerTexts.KIND_ON.with(architectureLine(row), row.on()));
    }

    private String architectureLine(final NeuralStatePayload.ModelRow row) {
        return row.architecture().toUpperCase(Locale.ROOT).replace("TRANSFORMER", "Transformer")
                .replace("DIFFUSION", "Diffusion") + " " + UnitFormatter.forCurrentLocale().compact(row.parameters());
    }

    /* A count in full, 1,024 rather than 1.02K: how many samples there are is what a model's accuracy goes by. */
    private static String whole(final long count) {
        return String.format(UnitFormatter.forCurrentLocale().locale(), "%,d", count);
    }

    private String datasetLine(final NeuralStatePayload.DatasetRow row) {
        final String count = whole(row.samples());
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

    /* An item as its players read it, whatever its id; a database's plans, which are no item, by their name. */
    private static String itemName(final String id) {
        return GameText.resolve(ModelIcons.nameOf(id));
    }

    /* The generation a model's file is: v3 for gold-v3, and v1 for the first, whose name says none. */
    private static String generationName(final String file) {
        final int dash = file.lastIndexOf("-v");
        final String number = dash < 0 ? "" : file.substring(dash + 2);
        return number.isEmpty() || !number.chars().allMatch(Character::isDigit) ? "v1" : "v" + number;
    }

    private static Item iconItem(final String icon) {
        if (icon.startsWith(ModelIcons.ITEM)) {
            final Item item = ModelIcons.itemOf(icon.substring(ModelIcons.ITEM.length()));
            return item == Items.AIR ? Items.PAPER : item;
        }
        return Items.PAPER;
    }

    /* The darker or the lighter of its two inks, whichever is read best on {@code ground}, a tile of any colour. */
    private static int inkOn(final int ground) {
        final Colours c = PALETTE.get();
        return ColorContrast.ratio(c.terminal(), ground) >= ColorContrast.ratio(c.chosenInk(), ground) ? c.terminal()
                : c.chosenInk();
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
        GENERATE(NeuralManagerTexts.GENERATE, NeuralManagerTexts.GENERATE, 4),
        TRAIN(NeuralManagerTexts.NEW_TRAINING, NeuralManagerTexts.TRAIN, 3),
        SAMPLE(NeuralManagerTexts.SAMPLE, NeuralManagerTexts.SAMPLE, 2),
        CREATE(NeuralManagerTexts.NEW_MODEL, NeuralManagerTexts.CREATE, 1),
        CREATING(NeuralManagerTexts.TITLE, NeuralManagerTexts.BACKGROUND, 0),
        RENAME(NeuralManagerTexts.NAME_AND_ICON, NeuralManagerTexts.SAVE, 0);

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
     * @param chosenInk   the ink on a chosen row and on a collapsed model's chip
     * @param wash        the white a note or a chip is mixed toward
     * @param freeCard    the ground a free card is mixed toward
     * @param iconCell    the ground an icon's cell is mixed toward
     * @param quietChip   the ground an untrained or forecasting model's chip is mixed toward
     * @param blankTile   the tile of a model whose own tile does not read
     * @param checkpoint  a checkpoint's mark on the accuracy curve
     * @param cardEdge    the edge of a graphics card seen from above, and the ground of its lights
     * @param cardBack    its back
     * @param cardRoom    its memory with nothing in it
     * @param cardLine    the quarters marked on it
     * @param lit         a light of its work
     * @param warm        a light of its work near all it can do
     * @param screens     what the monitors and windows hold of its memory
     * @param quiet       a conversation that waits off the card
     */
    public record Colours(int accent, int tint, int green, int red, int amber, int fill, int edge, int ground,
                          int terminal, int terminalInk, int chosenInk, int wash, int freeCard, int iconCell,
                          int quietChip, int blankTile, int checkpoint, int cardEdge, int cardBack, int cardRoom,
                          int cardLine, int lit, int warm, int screens, int quiet) {
    }
}
