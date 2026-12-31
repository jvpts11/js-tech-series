/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.core.jstechseries.theme.client.JsTechTheme;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.ItemDetailPayload;
import dev.jstech.computers.operation.payload.ItemDetailPayload.BusRef;
import dev.jstech.computers.operation.payload.NetworkItemEntry;
import dev.jstech.computers.operation.payload.NetworkItemEntry.StorageShare;
import dev.jstech.computers.operation.payload.RequestItemDetailPayload;
import dev.jstech.computers.operation.payload.RequestStorageInsightsPayload;
import dev.jstech.computers.operation.payload.StorageInsightsPayload;
import dev.jstech.computers.storage.DiskHealth;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.client.gui.component.Button;
import dev.jstech.core.client.gui.component.CellGrid;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Label;
import dev.jstech.core.client.gui.component.ListView;
import dev.jstech.core.client.gui.component.Panel;
import dev.jstech.core.client.gui.component.SearchField;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.FastColor;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.WeakHashMap;

import static dev.jstech.computers.client.os.StorageInsightsTexts.ALL_STOCKED;
import static dev.jstech.computers.client.os.StorageInsightsTexts.BACK;
import static dev.jstech.computers.client.os.StorageInsightsTexts.BUSES;
import static dev.jstech.computers.client.os.StorageInsightsTexts.BY_SERVER;
import static dev.jstech.computers.client.os.StorageInsightsTexts.LOADING_ITEM;
import static dev.jstech.computers.client.os.StorageInsightsTexts.LOW_STOCK;
import static dev.jstech.computers.client.os.StorageInsightsTexts.LOW_TILE;
import static dev.jstech.computers.client.os.StorageInsightsTexts.MILLIBUCKETS;
import static dev.jstech.computers.client.os.StorageInsightsTexts.NOTHING_ON_NETWORK;
import static dev.jstech.computers.client.os.StorageInsightsTexts.NOT_ON_A_BUS;
import static dev.jstech.computers.client.os.StorageInsightsTexts.NO_MATCH;
import static dev.jstech.computers.client.os.StorageInsightsTexts.READING;
import static dev.jstech.computers.client.os.StorageInsightsTexts.SEARCH_ITEM;
import static dev.jstech.computers.client.os.StorageInsightsTexts.STORED_IN;
import static dev.jstech.computers.client.os.StorageInsightsTexts.THRESHOLD;
import static dev.jstech.computers.client.os.StorageInsightsTexts.TOP_ITEMS;
import static dev.jstech.computers.client.os.StorageInsightsTexts.TOTAL;
import static dev.jstech.computers.client.os.StorageInsightsTexts.TOTAL_TILE;
import static dev.jstech.computers.client.os.StorageInsightsTexts.TYPES_TILE;
import static dev.jstech.computers.client.os.StorageInsightsTexts.USED_TO_MAKE;

/**
 * Storage Insights: a dashboard over the network's contents. It shows totals, the biggest types as a bar
 * chart (with a search through every type held, and pinned favourites first), the types running low against an
 * adjustable threshold, and how full each server is. Clicking a type opens a detail view: where it is stored,
 * what it makes, and which buses filter it. Data is computed server-side; the dashboard re-requests on a slow
 * cadence.
 */
@PaletteHolder
public final class StorageInsightsApp implements IDesktopApp {

    private static final long REFRESH_MS = 1_000L;
    /**
     * The window's own colours, {@code jsc:app/storage_insights}: what is critically low, a pinned entry, the wash
     * behind a low entry's row, and the swatches that stand for a fluid and for a chemical.
     */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "app/storage_insights",
            new Colours(0xFFD1495B, 0xFFE0A020, 0x18D1495B, 0xFF3A78C8, 0xFF9A6BC9));
    private static final int TOP_ROW_H = 15;
    private static final int LOW_ROW_H = 13;
    /* The room under the servers for what corruption did to one: three lines. */
    private static final int CORRUPTION_H = 32;
    private static final int SERVER_ROW_H = 11;
    private static final int DETAIL_ROW_H = 10;
    private static final int USE_CELL = 16;
    private static final int PIN_W = 8;
    private static final int SEARCH_MAX = 32;
    /* The first row: the gap between two figures, and the least the search keeps. */
    private static final int TILE_GAP = 8;
    private static final int LEAST_SEARCH_W = 60;
    /* A row of the chart: its name, the least of the name and of the bar, and the amount with its unit. */
    private static final int NAME_W = 96;
    private static final int LEAST_NAME_W = 52;
    private static final int LEAST_BAR_W = 40;
    private static final int QTY_W = 50;

    private final IHostAddress host;
    private final IHostAddress monitorPos;
    private OsSkin skin = OsSkin.fallback();
    /* Where what corruption did to a server is written, under the list of servers, as last laid out. */
    private int corruptionX;
    private int corruptionY;
    @Nullable
    private StorageInsightsPayload data;
    private int threshold = 64;
    private final Set<String> pinned = new LinkedHashSet<>();
    /* Whether the last ask was for every type held, which a search and a favourite need. */
    private boolean askedForAll;
    private long askedAt;
    /* The chart's rows as last worked out, and what they were worked out from: read several times a frame. */
    private List<NetworkItemEntry> rows = List.of();
    @Nullable
    private StorageInsightsPayload rowsOf;
    private String rowsQuery = "";
    private boolean detailMode;
    @Nullable
    private ItemDetailPayload detail;
    /* The item this window last asked the detail of, which its answer is matched to. */
    @Nullable
    private ItemStack asked;
    private int lastMouseX;
    private int lastMouseY;

    /* Every Storage Insights window open: each takes the answers, so a second window never starves the first. */
    private static final Set<StorageInsightsApp> OPEN = Collections.newSetFromMap(new WeakHashMap<>());

    // components
    private final Panel root = new Panel();
    private final Label loadingLabel;
    private final SearchField search;
    private final Label typesTile;
    private final Label totalTile;
    private final Label lowTile;
    private final Label topHeader;
    private final ListView<NetworkItemEntry> topList;
    private final Label topEmpty;
    private final Label lowHeader;
    private final ListView<NetworkItemEntry> lowList;
    private final Label lowEmpty;
    private final Label thresholdLabel;
    private final Button thresholdMinus;
    private final Label thresholdValue;
    private final Button thresholdPlus;
    private final Label serverHeader;
    private final ListView<StorageShare> serverList;

    private final Button back;
    private final Label detailLoading;
    private final Label detailName;
    private final Label detailTotal;
    private final Label storedHeader;
    private final ListView<StorageShare> storedList;
    private final Label storedEmpty;
    private final Label usesHeader;
    private final CellGrid usesGrid;
    private final Label usesEmpty;
    private final Label busesHeader;
    private final ListView<BusRef> busList;
    private final Label busesEmpty;

    public StorageInsightsApp(final IHostAddress host, final IHostAddress monitorPos) {
        this.host = host;
        this.monitorPos = monitorPos;

        loadingLabel = root.add(new Label(GameText.resolve(READING), Label.Tone.DIM));
        search = root.add(new SearchField(SEARCH_MAX));
        search.setPlaceholder(GameText.resolve(SEARCH_ITEM));
        typesTile = root.add(new Label(() -> GameText.resolve(TYPES_TILE.with(data == null ? 0 : data.typeCount())),
                Label.Tone.DIM));
        totalTile = root.add(new Label(() -> GameText.resolve(TOTAL_TILE.with(
                JsTechTheme.fmt(data == null ? 0 : data.totalItems()))), Label.Tone.DIM));
        lowTile = root.add(new Label(() -> GameText.resolve(LOW_TILE.with(lowBelowThreshold().size())), Label.Tone.DIM)
                .setColor(() -> lowBelowThreshold().isEmpty() ? 0 : PALETTE.get().critical()));
        topHeader = root.add(new Label(GameText.resolve(TOP_ITEMS), Label.Tone.DIM));
        topList = root.add(new ListView<NetworkItemEntry>(this::displayItems, TOP_ROW_H, this::renderTopRow).setOnClick(this::topClicked));
        /*
         * Shown only once the network answered, so with nothing searched for it is the network that holds nothing, and
         * a search has no match only once every type held was looked through.
         */
        topEmpty = root.add(new Label(() -> GameText.resolve(search.query().isEmpty() ? NOTHING_ON_NETWORK
                : data != null && data.everything() ? NO_MATCH : READING), Label.Tone.DIM));
        lowHeader = root.add(new Label(GameText.resolve(LOW_STOCK), Label.Tone.DIM));
        lowList = root.add(new ListView<NetworkItemEntry>(this::lowBelowThreshold, LOW_ROW_H, this::renderLowRow).setOnClick(this::lowClicked));
        lowEmpty = root.add(new Label(GameText.resolve(ALL_STOCKED), Label.Tone.DIM));
        thresholdLabel = root.add(new Label(GameText.resolve(THRESHOLD), Label.Tone.DIM));
        thresholdMinus = root.add(new Button("-", () -> threshold = Math.max(1, threshold - 16)));
        thresholdValue = root.add(new Label(() -> String.valueOf(threshold)).setAlign(Label.Align.CENTER));
        thresholdPlus = root.add(new Button("+", () -> threshold = Math.min(4096, threshold + 16)));
        serverHeader = root.add(new Label(GameText.resolve(BY_SERVER), Label.Tone.DIM));
        serverList = root.add(new ListView<StorageShare>(() -> data == null ? List.of() : data.servers(), SERVER_ROW_H, this::renderServerRow));

        back = root.add(new Button(GameText.resolve(BACK), () -> {
            detailMode = false;
            detail = null;
        }));
        detailLoading = root.add(new Label(GameText.resolve(LOADING_ITEM), Label.Tone.DIM));
        detailName = root.add(new Label(() -> detail == null ? "" : detail.item().getHoverName().getString()));
        detailTotal = root.add(new Label(() -> detail == null ? ""
                : GameText.resolve(TOTAL.with(JsTechTheme.fmt(detail.total()))), Label.Tone.DIM)
                .setAlign(Label.Align.RIGHT));
        storedHeader = root.add(new Label(GameText.resolve(STORED_IN), Label.Tone.DIM));
        storedList = root.add(new ListView<StorageShare>(() -> detail == null ? List.of() : detail.storedIn(), DETAIL_ROW_H, this::renderStoredRow));
        storedEmpty = root.add(new Label("-", Label.Tone.DIM));
        usesHeader = root.add(new Label(GameText.resolve(USED_TO_MAKE), Label.Tone.DIM));
        usesGrid = root.add(new CellGrid(1, 1, 1, USE_CELL)
                .setWells(false)
                .setInset(2)
                .setRenderer((g, ctx, index, cx, cy, w, h, hovered) -> {
                    if (detail != null && index < detail.usedToMake().size()) {
                        itemIcon(g, detail.usedToMake().get(index), cx, cy, w);
                    }
                })
                .setOnClick((index, button, shift) -> {
                    if (detail != null && index < detail.usedToMake().size()) {
                        openDetail(detail.usedToMake().get(index).copy());
                    }
                }));
        usesEmpty = root.add(new Label(GameText.resolve(NOTHING_ON_NETWORK), Label.Tone.DIM));
        busesHeader = root.add(new Label(GameText.resolve(BUSES), Label.Tone.DIM));
        busList = root.add(new ListView<BusRef>(() -> detail == null ? List.of() : detail.buses(), DETAIL_ROW_H, this::renderBusRow));
        busesEmpty = root.add(new Label(GameText.resolve(NOT_ON_A_BUS), Label.Tone.DIM));

        OPEN.add(this);
        request();
    }

    /** Routes the network's answer to every window of the computer that asked. */
    public static void accept(final StorageInsightsPayload payload) {
        for (final StorageInsightsApp open : List.copyOf(OPEN)) {
            // The biggest few, asked for by another window, are no answer to one that is searching through them all.
            if (open.host.equals(payload.host()) && (payload.everything() || !open.needsAll() || open.data == null
                    || !open.data.everything())) {
                open.data = payload;
            }
        }
    }

    /** Routes an item's detail to the windows that asked about that item. */
    public static void acceptDetail(final ItemDetailPayload payload) {
        for (final StorageInsightsApp open : List.copyOf(OPEN)) {
            if (open.asked != null && ItemStack.isSameItem(open.asked, payload.item())) {
                open.detail = payload;
            }
        }
    }

    /** What the dashboard is showing: the network's totals, its biggest and smallest stocks and its servers. */
    @Nullable
    public StorageInsightsPayload shown() {
        return data;
    }

    private void request() {
        askedForAll = needsAll();
        askedAt = Util.getMillis();
        PacketDistributor.sendToServer(new RequestStorageInsightsPayload(host, monitorPos, askedForAll));
    }

    /* Whether the window looks past the biggest types: for what is searched for, or for a favourite. */
    private boolean needsAll() {
        return !search.query().isEmpty() || !pinned.isEmpty();
    }

    @Override
    public void onRestored() {
        OPEN.add(this);
        request();
    }

    /** What counts as low, the favourites, and the item whose page is open. */
    @Override
    public void shares(final SharedFields fields) {
        fields.number("low", () -> this.threshold, told -> this.threshold = Math.clamp(told, 1, 4096))
                .words("pinned", () -> this.pinned, told -> {
                    this.pinned.clear();
                    this.pinned.addAll(told);
                })
                .coded("item", ItemStack.CODEC, () -> this.detailMode ? this.asked : null, told -> {
                    if (told == null) {
                        this.detailMode = false;
                    } else {
                        this.openDetail(told);
                    }
                })
                .panel("page", this.root);
    }

    @Override
    public void onClosed() {
        OPEN.remove(this);
    }

    @Override
    public String title() {
        return GameText.resolve(StorageInsightsTexts.TITLE);
    }

    @Override
    public int defaultWidth() {
        return 360;
    }

    @Override
    public int defaultHeight() {
        return 208;
    }

    @Override
    public int minWidth() {
        return 270;
    }

    @Override
    public int minHeight() {
        return 170;
    }

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
        OPEN.add(this);
    }

    // rendering

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y,
                              final int width, final int height, final int mouseX, final int mouseY,
                              final float partialTick) {
        lastMouseX = mouseX;
        lastMouseY = mouseY;
        // A search just begun does not wait for the next turn: what it looks through has yet to come.
        if (!detailMode && (Util.getMillis() - askedAt >= REFRESH_MS || needsAll() && !askedForAll)
                && FaceReach.due(host, askedAt, Util.getMillis(), 0L)) {
            request();
        }
        final UiContext ctx = new UiContext(skin, font, mouseX, mouseY, partialTick);
        g.fill(x, y, x + width, y + height, skin.windowBg());
        final int px = x + 6;
        final int py = y + 6;
        final int pw = width - 12;
        final int ph = height - 12;
        if (detailMode) {
            layoutDetail(px, py, pw, ph);
        } else {
            layoutDashboard(px, py, pw, ph);
        }
        root.render(g, ctx);
        if (!detailMode && anyHurt()) {
            renderCorruption(g, ctx.font(), corruptionX, corruptionY);
        }
        if (detailMode && detail != null) {
            // The item's own icon beside its name, and the rule under the header.
            itemIcon(g, detail.item(), px + 40, py - 1, 16);
            g.fill(px, py + 15, px + pw, py + 16, skin.edge());
        }
    }

    private void setDashboardVisible(final boolean on) {
        for (final var c : List.of(search, typesTile, totalTile, lowTile, topHeader, topList, topEmpty, lowHeader, lowList,
                lowEmpty, thresholdLabel, thresholdMinus, thresholdValue, thresholdPlus, serverHeader, serverList)) {
            c.setVisible(on);
        }
    }

    private void setDetailVisible(final boolean on) {
        for (final var c : List.of(back, detailLoading, detailName, detailTotal, storedHeader, storedList, storedEmpty, usesHeader,
                usesGrid, usesEmpty, busesHeader, busList, busesEmpty)) {
            c.setVisible(on);
        }
    }

    private void layoutDashboard(final int x, final int y, final int w, final int h) {
        setDetailVisible(false);
        final boolean ready = data != null;
        loadingLabel.setVisible(!ready);
        loadingLabel.setBounds(x, y + 2, w, 8);
        setDashboardVisible(ready);
        if (!ready) {
            return;
        }
        // The first row: each figure as wide as its words, from the right, and the search in what is left of it.
        final Font font = Minecraft.getInstance().font;
        int right = x + w;
        for (final Label tile : List.of(lowTile, totalTile, typesTile)) {
            final int tileW = font.width(tile.text());
            right -= tileW;
            tile.setBounds(right, y + 3, tileW, 8);
            right -= TILE_GAP;
        }
        search.setBounds(x, y, Math.max(LEAST_SEARCH_W, right - x), 13);

        final int colTop = y + 18;
        final int colH = h - 18;
        final int leftW = (int) (w * 0.56);
        topHeader.setBounds(x, colTop, leftW - 6, 8);
        topList.setBounds(x, colTop + 12, leftW - 6, Math.max(TOP_ROW_H, colH - 12));
        final boolean noTop = displayItems().isEmpty();
        topList.setVisible(!noTop);
        topEmpty.setVisible(noTop);
        topEmpty.setBounds(x + 2, colTop + 14, leftW - 8, 8);

        final int rx = x + leftW;
        final int rw = w - leftW;
        lowHeader.setBounds(rx, colTop, rw, 8);
        final boolean noLow = lowBelowThreshold().isEmpty();
        lowList.setVisible(!noLow);
        lowList.setBounds(rx, colTop + 12, rw, Math.max(LOW_ROW_H, colH / 2 - 12));
        lowEmpty.setVisible(noLow);
        lowEmpty.setBounds(rx, colTop + 13, rw, 8);

        final int thY = colTop + colH / 2 + 2;
        thresholdLabel.setBounds(rx, thY + 2, rw - 48, 8);
        thresholdMinus.setBounds(rx + rw - 46, thY, 12, 11);
        thresholdValue.setBounds(rx + rw - 34, thY + 2, 20, 8);
        thresholdPlus.setBounds(rx + rw - 14, thY, 12, 11);

        final int svY = thY + 16;
        serverHeader.setBounds(rx, svY, rw, 8);
        // A server corruption hurt leaves room under the list for what it did, in three lines.
        final int listH = Math.max(SERVER_ROW_H, colTop + colH - (svY + 12) - (anyHurt() ? CORRUPTION_H : 0));
        serverList.setBounds(rx, svY + 12, rw, listH);
        corruptionX = rx;
        corruptionY = svY + 14 + listH;
    }

    /* Whether corruption hurt any server the dashboard lists. */
    private boolean anyHurt() {
        if (data == null) {
            return false;
        }
        for (int i = 0; i < data.servers().size(); i++) {
            if (!data.healthOf(i).sound()) {
                return true;
            }
        }
        return false;
    }

    private void layoutDetail(final int x, final int y, final int w, final int h) {
        setDashboardVisible(false);
        loadingLabel.setVisible(false);
        setDetailVisible(true);
        back.setBounds(x, y, 34, 12);
        final boolean ready = detail != null;
        detailLoading.setVisible(!ready);
        detailLoading.setBounds(x + 42, y + 3, w - 42, 8);
        for (final var c : List.of(detailName, detailTotal, storedHeader, storedList, storedEmpty, usesHeader, usesGrid, usesEmpty,
                busesHeader, busList, busesEmpty)) {
            c.setVisible(ready);
        }
        if (!ready) {
            return;
        }
        detailName.setBounds(x + 58, y + 3, w - 130, 8);
        detailTotal.setBounds(x + w - 72, y + 3, 72, 8);

        // Three sections down the panel.
        final int top = y + 19;
        final int third = (y + h - top) / 3;
        storedHeader.setBounds(x, top, w, 8);
        final boolean noStored = detail.storedIn().isEmpty();
        storedList.setVisible(!noStored);
        storedList.setBounds(x + 2, top + 11, w - 4, Math.max(DETAIL_ROW_H, third - 11));
        storedEmpty.setVisible(noStored);
        storedEmpty.setBounds(x + 2, top + 11, w - 4, 8);

        final int usesTop = top + third;
        usesHeader.setBounds(x, usesTop, w, 8);
        final boolean noUses = detail.usedToMake().isEmpty();
        usesGrid.setVisible(!noUses);
        final int cols = Math.max(1, (w - 2) / USE_CELL);
        usesGrid.setColumns(cols).setVisibleRows(1).setTotalRows(1).setCellCount(Math.min(cols, detail.usedToMake().size()))
                .place(x + 2, usesTop + 11);
        usesEmpty.setVisible(noUses);
        usesEmpty.setBounds(x + 2, usesTop + 11, w - 4, 8);

        final int busesTop = top + third * 2;
        busesHeader.setBounds(x, busesTop, w, 8);
        final boolean noBuses = detail.buses().isEmpty();
        busList.setVisible(!noBuses);
        busList.setBounds(x + 2, busesTop + 11, w - 4, Math.max(DETAIL_ROW_H, y + h - (busesTop + 11)));
        busesEmpty.setVisible(noBuses);
        busesEmpty.setBounds(x + 2, busesTop + 11, w - 4, 8);
    }

    private void renderTopRow(final GuiGraphics g, final UiContext ctx, final NetworkItemEntry e, final int index, final int x,
                              final int y, final int w, final int h, final boolean hovered, final boolean selected) {
        final Font font = ctx.font();
        if (hovered) {
            // What a click takes: only an item has a detail to open, so of anything else it is the pin alone.
            g.fill(x, y, e.key().isItem() ? x + w : x + PIN_W, y + h - 1, ctx.skin().listHover());
        }
        final long max = data == null || data.topItems().isEmpty() ? 1 : Math.max(1, data.topItems().get(0).total());
        final boolean pin = pinned.contains(e.key().toString());
        Draw.text(g, font, pin ? "*" : "-", x, y + 2, pin ? PALETTE.get().pinned() : ctx.skin().dim());
        itemIcon(g, e.key(), x + 8, y, 12);
        // The name gives way to the bar in a narrow window, and the bar never runs under the amount.
        final int nameW = Math.max(LEAST_NAME_W, Math.min(NAME_W, w - QTY_W - LEAST_BAR_W));
        Draw.text(g, font, Texts.clip(font, e.key().displayName().getString(), nameW - 24), x + 22, y + 2,
                ctx.skin().text());
        final int barX = x + nameW;
        final int barW = Math.max(10, w - nameW - QTY_W - 4);
        g.fill(barX, y + 4, barX + barW, y + 10, ctx.skin().fieldBg());
        g.fill(barX, y + 4, barX + (int) (barW * Math.min(1.0, (double) e.total() / max)), y + 10, ctx.skin().accent());
        final String q = amount(e.key(), e.total());
        Draw.text(g, font, q, x + w - font.width(q), y + 2, ctx.skin().dim());
    }

    /* How much of {@code key} there is: an item by the count, a fluid or a chemical in millibuckets, saying so. */
    private static String amount(final StorageKey key, final long held) {
        final String count = JsTechTheme.fmt(held);
        return key.isItem() ? count : GameText.resolve(MILLIBUCKETS.with(count));
    }

    private void topClicked(final int index, final int button, final double mx, final double my) {
        final List<NetworkItemEntry> shown = displayItems();
        if (button != 0 || index < 0 || index >= shown.size()) {
            return;
        }
        final NetworkItemEntry e = shown.get(index);
        if (mx < topList.x() + PIN_W) {
            togglePin(e.key().toString());
        } else {
            openDetail(e.key().stack(1));
        }
    }

    private void renderLowRow(final GuiGraphics g, final UiContext ctx, final NetworkItemEntry e, final int index, final int x,
                              final int y, final int w, final int h, final boolean hovered, final boolean selected) {
        final Font font = ctx.font();
        g.fill(x, y, x + w, y + h - 1, PALETTE.get().lowRow());
        itemIcon(g, e.key(), x + 1, y, 11);
        Draw.text(g, font, Texts.clip(font, e.key().displayName().getString(), w - 56), x + 15, y + 2, ctx.skin().text());
        final String s = e.total() + "/" + threshold;
        Draw.text(g, font, s, x + w - font.width(s), y + 2, PALETTE.get().critical());
    }

    private void lowClicked(final int index, final int button, final double mx, final double my) {
        final List<NetworkItemEntry> low = lowBelowThreshold();
        if (button == 0 && index >= 0 && index < low.size()) {
            openDetail(low.get(index).key().stack(1));
        }
    }

    private void renderServerRow(final GuiGraphics g, final UiContext ctx, final StorageShare s, final int index, final int x,
                                 final int y, final int w, final int h, final boolean hovered, final boolean selected) {
        final Font font = ctx.font();
        long smax = 1;
        if (data != null) {
            for (final StorageShare share : data.servers()) {
                smax = Math.max(smax, share.qty());
            }
        }
        Draw.text(g, font, Texts.clip(font, GameText.resolve(s.label()), 44), x, y, ctx.skin().dim());
        final int bx = x + 46;
        final int bw = Math.max(8, w - 46 - 30);
        g.fill(bx, y, bx + bw, y + 6, ctx.skin().fieldBg());
        final int filled = (int) (bw * Math.min(1.0, (double) s.qty() / smax));
        g.fill(bx, y, bx + filled, y + 6, ctx.skin().accent());
        // What of a server's storage corruption hurt is red at the end of its bar, waiting for the Defrag.
        final DiskHealth health = data == null ? DiskHealth.SOUND : data.healthOf(index);
        final int red = filled * health.damage() / 1000;
        if (red > 0) {
            g.fill(bx + filled - red, y, bx + filled, y + 6, PALETTE.get().critical());
        }
        final String q = JsTechTheme.fmt(s.qty());
        Draw.text(g, font, q, x + w - font.width(q), y - 1, ctx.skin().dim());
    }

    /*
     * Under the servers, what corruption did to the first one it hurt: the share corrupted in red, that it waits for
     * the Defrag, and the share bad sectors took.
     */
    private void renderCorruption(final GuiGraphics g, final Font font, final int x, final int y) {
        if (data == null) {
            return;
        }
        final int red = PALETTE.get().critical();
        for (int i = 0; i < data.servers().size(); i++) {
            final DiskHealth health = data.healthOf(i);
            if (health.sound()) {
                continue;
            }
            if (health.dead()) {
                Draw.text(g, font, GameText.resolve(StorageInsightsTexts.SERVER_FAILED), x, y, red);
                return;
            }
            Draw.text(g, font, GameText.resolve(StorageInsightsTexts.CORRUPTED.with((health.damage() + 5) / 10)), x,
                    y, red);
            Draw.text(g, font, GameText.resolve(StorageInsightsTexts.WAITING), x, y + 10, skin.dim());
            if (health.badSectors() > 0) {
                Draw.text(g, font, GameText.resolve(StorageInsightsTexts.BAD_SECTORS.with(
                        (health.badSectors() + 5) / 10)), x, y + 20, skin.dim());
            }
            return;
        }
    }

    private void renderStoredRow(final GuiGraphics g, final UiContext ctx, final StorageShare s, final int index, final int x,
                                 final int y, final int w, final int h, final boolean hovered, final boolean selected) {
        final String line = GameText.resolve(s.label()) + "  " + JsTechTheme.fmt(s.qty());
        Draw.text(g, ctx.font(), Texts.clip(ctx.font(), line, w - 4), x, y, ctx.skin().text());
    }

    private void renderBusRow(final GuiGraphics g, final UiContext ctx, final BusRef b, final int index, final int x,
                              final int y, final int w, final int h, final boolean hovered, final boolean selected) {
        final Font font = ctx.font();
        Draw.text(g, font, Texts.clip(font, b.name(), w - 60), x, y, ctx.skin().text());
        final String kind = GameText.resolve(b.kind());
        Draw.text(g, font, kind, x + w - font.width(kind), y, ctx.skin().accent());
    }

    // state

    private void openDetail(final ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        detailMode = true;
        detail = null;
        asked = stack.copy();
        root.focus(null);
        PacketDistributor.sendToServer(new RequestItemDetailPayload(host, monitorPos, stack));
    }

    private void togglePin(final String key) {
        if (!pinned.remove(key)) {
            pinned.add(key);
        }
        rowsOf = null;
    }

    /**
     * The chart's rows, pinned favourites first: the biggest types and the favourites whatever their size, or, with
     * something searched for, every type held whose name has it. Worked out again only when one of those changed.
     */
    private List<NetworkItemEntry> displayItems() {
        if (data == null) {
            return List.of();
        }
        final String q = search.query();
        if (rowsOf == data && rowsQuery.equals(q)) {
            return rows;
        }
        final List<NetworkItemEntry> favourites = new ArrayList<>();
        final List<NetworkItemEntry> others = new ArrayList<>();
        for (int i = 0; i < data.topItems().size(); i++) {
            final NetworkItemEntry e = data.topItems().get(i);
            final boolean favourite = pinned.contains(e.key().toString());
            if (q.isEmpty() ? favourite || i < StorageInsightsPayload.MAX_TOP
                    : e.key().displayName().getString().toLowerCase(Locale.ROOT).contains(q)) {
                (favourite ? favourites : others).add(e);
            }
        }
        favourites.addAll(others);
        rows = List.copyOf(favourites);
        rowsOf = data;
        rowsQuery = q;
        return rows;
    }

    private List<NetworkItemEntry> lowBelowThreshold() {
        if (data == null) {
            return List.of();
        }
        final List<NetworkItemEntry> out = new ArrayList<>();
        for (final NetworkItemEntry e : data.lowItems()) {
            if (e.total() < threshold) {
                out.add(e);
            }
        }
        return out;
    }

    private void itemIcon(final GuiGraphics g, final StorageKey key, final int x, final int y, final int size) {
        if (key.isItem()) {
            itemIcon(g, key.stack(1), x, y, size);
        } else {
            // A material of J's Core in its own colour; a liquid and a chemical in theirs.
            final int c = key.isFluid() ? PALETTE.get().fluid() : key.material()
                    .map(material -> FastColor.ARGB32.opaque(material.colour())).orElse(PALETTE.get().chemical());
            g.fill(x + 1, y + 1, x + size - 1, y + size - 1, c);
            Draw.outline(g, x + 1, y + 1, size - 2, size - 2, skin.edge());
        }
    }

    private void itemIcon(final GuiGraphics g, final ItemStack stack, final int x, final int y, final int size) {
        if (stack.isEmpty()) {
            g.fill(x + 1, y + 1, x + size - 1, y + size - 1, skin.fieldBg());
            return;
        }
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        final float s = size / 16.0f;
        g.pose().scale(s, s, 1);
        DesktopItems.item(g, stack, 0, 0);
        g.pose().popPose();
    }

    // input

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        root.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void mouseReleased(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        root.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(final double delta) {
        return root.mouseScrolled(lastMouseX, lastMouseY, delta);
    }

    @Override
    public boolean takesTyping() {
        return IDesktopApp.typingIn(root);
    }

    @Override
    public boolean charTyped(final char c) {
        return root.charTyped(c);
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        return root.keyPressed(key, scanCode, modifiers);
    }

    /** The window's colours, as the palette above names them. */
    private record Colours(int critical, int pinned, int lowRow, int fluid, int chemical) {
    }
}
