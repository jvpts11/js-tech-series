/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.teracoin.StakingPanelRequestPayload;
import dev.jstech.computers.operation.payload.teracoin.StakingPanelStatePayload;
import dev.jstech.computers.teracoin.MinerConsole;
import dev.jstech.computers.teracoin.StakingPool;
import dev.jstech.computers.teracoin.TeracoinAddress;
import dev.jstech.computers.teracoin.Trc;
import dev.jstech.computers.teracoin.Validator;
import dev.jstech.core.client.gui.component.ColumnHeader;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.Dropdown;
import dev.jstech.core.client.gui.component.ListView;
import dev.jstech.core.client.gui.component.Panel;
import dev.jstech.core.client.gui.component.Slider;
import dev.jstech.core.client.gui.component.TabStrip;
import dev.jstech.core.client.gui.component.TextField;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.id.StableIds;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.Supplier;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import static dev.jstech.computers.client.os.TabbedWindowLook.FIELD_H;
import static dev.jstech.computers.client.os.TabbedWindowLook.HEADER_H;
import static dev.jstech.computers.client.os.TabbedWindowLook.PAD;
import static dev.jstech.computers.client.os.TabbedWindowLook.ROW_H;
import static dev.jstech.computers.client.os.TabbedWindowLook.STATUS_H;
import static dev.jstech.computers.client.os.TabbedWindowLook.TAB_H;

/**
 * The Staking Panel, Blockwright's program for Ethera's staking pools (computers/docs/design/teracoin.md, "Ethera"),
 * on any desktop, in its look: the pool at a glance, its stakers with their shares and what they earned, its
 * validators, and on the pool's own server its owner's settings: its name, its fee from 0 to 100% and where the fee
 * goes. At its foot, Ethera's epoch and slot and the yearly rate before the fee.
 */
@PaletteHolder
public final class StakingPanelApp implements IDesktopApp {

    private final IHostAddress host;
    private OsSkin skin = OsSkin.fallback();
    @Nullable
    private StakingPanelStatePayload state;
    private int tab;
    private int chosenPool;
    private int sentFee = -1;
    private long lastRequestMillis;
    private int lastMouseX;
    private int lastMouseY;

    private final Panel root = new Panel();
    private final TabStrip tabs;
    private final Dropdown poolChoice;
    private final ColumnHeader stakerColumns;
    private final ListView<StakingPanelStatePayload.Staker> stakerList;
    private final ColumnHeader validatorColumns;
    private final ListView<StakingPanelStatePayload.Row> validatorList;
    private final TextField nameField;
    private final Slider feeSlider;
    private final TextField feeField;

    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "app/staking_panel",
            new Colours(0xFF5A4FC4, 0xFF1E8E3E, 0xFFB06000, 0xFFC5221F));
    private static final StableIds<Validator.Status> STATUSES = StableIds.of(Validator.Status.class);
    private static final TextKey[] TABS = {StakingPanelTexts.POOL, StakingPanelTexts.STAKERS,
            StakingPanelTexts.VALIDATORS, StakingPanelTexts.SETTINGS};
    private static final int POOL = 0;
    private static final int STAKERS = 1;
    private static final int VALIDATORS = 2;
    private static final int SETTINGS = 3;
    private static final int[] STAKER_PERCENTS = {41, 60, 76};
    private static final int[] VALIDATOR_PERCENTS = {10, 28, 48, 66, 80};
    /* The Pool tab's four figures as tiles, its stakers' table under them. */
    private static final int TILE_TOP = 20;
    private static final int TILE_H = 31;
    private static final int TILE_GAP = 5;
    private static final int TILES = 4;
    private static final int POOL_TABLE_TOP = 62;
    /* The Settings tab: its fields after their labels, the fee's slider and its scale. */
    private static final int LABEL_W = 72;
    private static final int SLIDER_W = 200;
    private static final int SLIDER_H = 11;
    private static final int FEE_PERCENT_PERMILLE = 10;
    private static final int FEE_MARKS = 4;
    private static final long REFRESH_MILLIS = 2000L;

    /* Every panel open, each answered for its own computer: a second window never starves the first. */
    private static final Set<StakingPanelApp> OPEN = Collections.newSetFromMap(new WeakHashMap<>());

    /** The panel of the computer at {@code host}. */
    public StakingPanelApp(final IHostAddress host) {
        this.host = host;
        tabs = root.add(new TabStrip(this::tabLabels).fitToLabels(16).setOnSelect(index -> tab = index));
        poolChoice = root.add(new Dropdown(poolNames(), () -> chosenPool, index -> {
            chosenPool = index;
            request(StakingPanelRequestPayload.LOOK, "", 0L);
        }, words -> words));
        stakerColumns = root.add(TabbedWindowLook.header(words(StakingPanelTexts.COLUMN_STAKER,
                StakingPanelTexts.COLUMN_STAKED, StakingPanelTexts.COLUMN_SHARE, StakingPanelTexts.COLUMN_EARNED)));
        stakerList = root.add(new ListView<>(this::stakers, ROW_H, this::renderStaker));
        validatorColumns = root.add(TabbedWindowLook.header(words(StakingPanelTexts.COLUMN_NUMBER,
                StakingPanelTexts.COLUMN_INDEX, StakingPanelTexts.COLUMN_BALANCE, StakingPanelTexts.COLUMN_STATUS,
                StakingPanelTexts.COLUMN_UPTIME, StakingPanelTexts.COLUMN_LAST)));
        validatorList = root.add(new ListView<>(this::validators, ROW_H, this::renderValidator));
        nameField = root.add(new TextField(StakingPool.NAME_MOST)
                .setOnCommit(name -> request(StakingPanelRequestPayload.RENAME, name, 0L)));
        feeSlider = root.add(new Slider(() -> state == null ? 0.0 : state.pool().feePermille()
                / (double) StakingPool.MOST_FEE, this::feeMoved, fraction -> "", 0));
        feeField = root.add(new TextField(TeracoinAddress.LENGTH)
                .setOnCommit(address -> request(StakingPanelRequestPayload.SET_FEE_ADDRESS, address, 0L)));
        OPEN.add(this);
        request(StakingPanelRequestPayload.LOOK, "", 0L);
    }

    /** Routes the network's answer to every panel open on that computer. */
    public static void accept(final StakingPanelStatePayload payload) {
        for (final StakingPanelApp panel : List.copyOf(OPEN)) {
            if (panel.host.equals(payload.hostPos())) {
                panel.take(payload);
            }
        }
    }

    @Override
    public void onRestored() {
        OPEN.add(this);
        request(StakingPanelRequestPayload.LOOK, "", 0L);
    }

    @Override
    public void shares(final SharedFields fields) {
        fields.number("tab", () -> this.tab, told -> this.tab = told)
                .number("pool", () -> this.chosenPool, told -> this.chosenPool = told)
                .panel("page", this.root);
    }

    @Override
    public void onClosed() {
        OPEN.remove(this);
    }

    @Override
    public void applySkin(final OsSkin osSkin) {
        this.skin = osSkin;
    }

    @Override
    public String title() {
        return GameText.resolve(StakingPanelTexts.TITLE);
    }

    @Override
    public int defaultWidth() {
        return 493;
    }

    @Override
    public int defaultHeight() {
        return 313;
    }

    @Override
    public int minWidth() {
        return 400;
    }

    @Override
    public int minHeight() {
        return 280;
    }

    @Override
    public boolean waiting() {
        return state == null;
    }

    @Override
    public void renderContent(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                              final int height, final int mouseX, final int mouseY, final float partialTick) {
        lastMouseX = mouseX;
        lastMouseY = mouseY;
        if (FaceReach.due(host, lastRequestMillis, Util.getMillis(), REFRESH_MILLIS)) {
            request(StakingPanelRequestPayload.LOOK, "", 0L);
        }
        g.fill(x, y, x + width, y + height, skin.windowBg());
        final boolean any = state != null && state.pool().any();
        layout(x, y, width, height, any);
        if (!any) {
            final String none = GameText.resolve(StakingPanelTexts.NO_POOL);
            final int noneW = Math.round(font.width(none) * TabbedWindowLook.HEADING);
            TabbedWindowLook.heading(g, font, none, x + (width - noneW) / 2, y + height / 2 - 18, skin.text());
            final String hint = Texts.clip(font, GameText.resolve(StakingPanelTexts.NO_POOL_HINT), width - 2 * PAD);
            Draw.text(g, font, hint, x + (width - font.width(hint)) / 2, y + height / 2, skin.dim());
        } else {
            TabbedWindowLook.tabRow(g, skin, x, y, width);
            switch (tab) {
                case POOL -> renderPool(g, font, x, y, width, height);
                case STAKERS -> {
                    if (stakers().isEmpty()) {
                        Draw.text(g, font, Texts.clip(font, GameText.resolve(StakingPanelTexts.NO_STAKERS),
                                width - 2 * PAD - 10), stakerList.x() + 5, stakerList.y() + 3, skin.dim());
                    }
                }
                case VALIDATORS -> {
                    if (validators().isEmpty()) {
                        Draw.text(g, font, GameText.resolve(StakingPanelTexts.NO_VALIDATORS),
                                validatorList.x() + 5, validatorList.y() + 3, skin.dim());
                    }
                }
                case SETTINGS -> renderSettings(g, font, x, y, width, height);
                default -> {
                }
            }
            Draw.text(g, font, Texts.clip(font, GameText.resolve(StakingPanelTexts.EVERY_32), width - 2 * PAD),
                    x + PAD + 1, y + height - STATUS_H - 13, skin.dim());
        }
        root.render(g, new UiContext(skin, font, mouseX, mouseY, partialTick));
        if (state != null) {
            TabbedWindowLook.statusBar(g, font, skin, x, y + height - STATUS_H, width,
                    GameText.resolve(StakingPanelTexts.LINE.with(TabbedWindowLook.grouped(state.epoch()),
                            state.slot(), TabbedWindowLook.grouped(state.onChain()))),
                    GameText.resolve(StakingPanelTexts.A_YEAR.with(String.format(Locale.ROOT, "%.1f%%",
                            state.rateBasis() / 100.0))));
        } else {
            skin.statusBar(g, x, y + height - STATUS_H, width, STATUS_H);
        }
    }

    @Override
    public void mouseClicked(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        if (button == 0) {
            root.mouseClicked(mouseX, mouseY, button);
        }
    }

    @Override
    public void mouseDragged(final DesktopWindow window, final double mouseX, final double mouseY, final int button) {
        root.mouseDragged(mouseX, mouseY, button);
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
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        return root.keyPressed(key, scanCode, modifiers);
    }

    @Override
    public boolean takesTyping() {
        return IDesktopApp.typingIn(root);
    }

    @Override
    public boolean charTyped(final char c) {
        return root.charTyped(c);
    }

    // what the client tests read and click

    /** Whether the network has answered. */
    public boolean hasState() {
        return state != null;
    }

    /** The pool looked at, or {@link StakingPanelStatePayload.Pool#NONE}. */
    public StakingPanelStatePayload.Pool pool() {
        return state == null ? StakingPanelStatePayload.Pool.NONE : state.pool();
    }

    /** Shows the tab {@code index}. */
    public void showTab(final int index) {
        tab = index;
        tabs.setSelected(index);
    }

    /** Names the pool, as its Settings tab does on its own server. */
    public void rename(final String name) {
        request(StakingPanelRequestPayload.RENAME, name, 0L);
    }

    /** Sets the fee, in thousandths, and where it goes, as its Settings tab does on its own server. */
    public void setFee(final int permille, final String address) {
        request(StakingPanelRequestPayload.SET_FEE, "", permille);
        request(StakingPanelRequestPayload.SET_FEE_ADDRESS, address, 0L);
    }

    /*
     * The network's answer, when it is about the pool this panel shows: a second panel of the same computer may be on
     * another, and each keeps its own. A pool gone from the list leaves the one the network chose in its place.
     */
    private void take(final StakingPanelStatePayload answer) {
        if (answer.chosen() != chosenPool && chosenPool < answer.pools().size()) {
            return;
        }
        state = answer;
        chosenPool = answer.chosen();
        if (!nameField.isFocused()) {
            nameField.set(answer.pool().name());
        }
        if (!feeField.isFocused()) {
            feeField.set(answer.pool().feeAddress());
        }
        if (!answer.pool().yours() && tab == SETTINGS) {
            tab = POOL;
        }
    }

    private void request(final int action, final String text, final long value) {
        lastRequestMillis = Util.getMillis();
        PacketDistributor.sendToServer(new StakingPanelRequestPayload(host, action, chosenPool, text, value));
    }

    private void feeMoved(final double fraction) {
        final int fee = (int) Math.round(fraction * StakingPool.MOST_FEE / FEE_PERCENT_PERMILLE)
                * FEE_PERCENT_PERMILLE;
        if (fee != sentFee) {
            sentFee = fee;
            request(StakingPanelRequestPayload.SET_FEE, "", fee);
        }
    }

    private List<String> tabLabels() {
        final List<String> out = new ArrayList<>();
        final int shown = state != null && state.pool().yours() ? TABS.length : TABS.length - 1;
        for (int i = 0; i < shown; i++) {
            out.add(GameText.resolve(TABS[i]));
        }
        return out;
    }

    private List<Supplier<String>> poolNames() {
        final List<Supplier<String>> out = new ArrayList<>();
        for (int i = 0; i < StakingPanelStatePayload.MOST_POOLS; i++) {
            final int index = i;
            out.add(() -> state == null || index >= state.pools().size() ? "" : state.pools().get(index));
        }
        return out;
    }

    private List<StakingPanelStatePayload.Staker> stakers() {
        return state == null ? List.of() : state.pool().stakers();
    }

    private List<StakingPanelStatePayload.Row> validators() {
        return state == null ? List.of() : state.pool().validators();
    }

    private void layout(final int x, final int y, final int width, final int height, final boolean any) {
        final int px = x + PAD;
        final int pw = width - 2 * PAD;
        final int bottom = y + height - STATUS_H - 16;
        final int top = y + TAB_H;
        TabbedWindowLook.placeTabs(tabs, x, y, width);
        tabs.setVisible(any);
        tabs.setSelected(tab);
        poolChoice.setVisible(any && state.pools().size() > 1);
        poolChoice.setBounds(x + width - 108, y + 1, 100, TAB_H - 2);
        final boolean pool = any && tab == POOL;
        final boolean all = any && tab == STAKERS;
        final boolean validatorsTab = any && tab == VALIDATORS;
        final boolean settings = any && tab == SETTINGS;
        // The stakers' table: under the tiles on the Pool tab, the whole tab on Stakers, under the fields on Settings.
        final int stakerTop = pool ? top + POOL_TABLE_TOP : settings ? top + 150 : top + 8;
        stakerColumns.setVisible(pool || all || settings);
        stakerList.setVisible(pool || all || settings);
        stakerColumns.setBounds(px, stakerTop, pw, HEADER_H);
        stakerColumns.setColumnX(TabbedWindowLook.columns(px, pw, STAKER_PERCENTS));
        stakerList.setBounds(px, stakerTop + HEADER_H, pw, Math.max(ROW_H, bottom - 4 - (stakerTop + HEADER_H)));
        validatorColumns.setVisible(validatorsTab);
        validatorList.setVisible(validatorsTab);
        validatorColumns.setBounds(px, top + 8, pw, HEADER_H);
        validatorColumns.setColumnX(TabbedWindowLook.columns(px, pw, VALIDATOR_PERCENTS));
        validatorList.setBounds(px, top + 8 + HEADER_H, pw, Math.max(ROW_H, bottom - 4 - (top + 8 + HEADER_H)));
        nameField.setVisible(settings);
        feeSlider.setVisible(settings);
        feeField.setVisible(settings);
        final int fieldX = px + LABEL_W;
        nameField.setBounds(fieldX, top + 25, x + width - PAD - fieldX, FIELD_H);
        feeSlider.setBounds(fieldX, top + 48, SLIDER_W, SLIDER_H);
        feeField.setBounds(fieldX, top + 80, x + width - PAD - fieldX, FIELD_H);
    }

    private void renderPool(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                            final int height) {
        final StakingPanelStatePayload.Pool pool = state.pool();
        final int px = x + PAD;
        final int pw = width - 2 * PAD;
        final int top = y + TAB_H;
        Draw.text(g, font, Texts.clip(font, GameText.resolve(StakingPanelTexts.HEADER.with(pool.name(),
                pool.server(), pool.serverAddress(), MinerConsole.percent(pool.feePermille()))), pw), px, top + 7,
                skin.dim());
        final String[] labels = {GameText.resolve(StakingPanelTexts.STAKED),
                GameText.resolve(StakingPanelTexts.VALIDATORS_TILE), GameText.resolve(StakingPanelTexts.POOLED),
                GameText.resolve(StakingPanelTexts.FEES)};
        final String[] values = {Trc.format(pool.staked(), 2),
                GameText.resolve(StakingPanelTexts.OF_KEYS.with(pool.active(), pool.validators().size())),
                Trc.format(pool.pooled(), 2), Trc.format(pool.feesEarned(), 4)};
        final int tileW = (pw - (TILES - 1) * TILE_GAP) / TILES;
        final int tileY = top + TILE_TOP;
        for (int i = 0; i < TILES; i++) {
            final int tx = px + i * (tileW + TILE_GAP);
            g.fill(tx, tileY, tx + tileW, tileY + TILE_H, skin.panelBg());
            Draw.outline(g, tx, tileY, tileW, TILE_H, skin.edge());
            Draw.text(g, font, Texts.clip(font, labels[i], tileW - 10), tx + 5, tileY + 4, skin.dim());
            final String value = Texts.clip(font, values[i], (int) ((tileW - 10) / TabbedWindowLook.HEADING));
            TabbedWindowLook.heading(g, font, value, tx + 5, tileY + 15, i == 1 ? skin.text() : colours().violet());
        }
        if (stakers().isEmpty()) {
            Draw.text(g, font, Texts.clip(font, GameText.resolve(StakingPanelTexts.NO_STAKERS), pw - 10),
                    stakerList.x() + 5, stakerList.y() + 3, skin.dim());
        }
    }

    private void renderSettings(final GuiGraphics g, final Font font, final int x, final int y, final int width,
                                final int height) {
        final StakingPanelStatePayload.Pool pool = state.pool();
        final int px = x + PAD + 1;
        Draw.text(g, font, Texts.clip(font, GameText.resolve(StakingPanelTexts.YOURS.with(pool.name(),
                pool.hostname())), width - 2 * PAD), px, y + TAB_H + 9, skin.dim());
        Draw.text(g, font, GameText.resolve(StakingPanelTexts.NAME), px, nameField.y() + 4, skin.text());
        Draw.text(g, font, GameText.resolve(StakingPanelTexts.FEE), px, feeSlider.y() + 2, skin.text());
        TabbedWindowLook.heading(g, font, MinerConsole.percent(pool.feePermille()), feeSlider.right() + 13,
                feeSlider.y(), skin.text());
        // Its scale, from nothing to the whole reward, a mark and a figure every quarter.
        for (int i = 0; i <= FEE_MARKS; i++) {
            final String label = GameText.resolve(StakingPanelTexts.PERCENT.with(i * 100 / FEE_MARKS));
            final int lx = feeSlider.x() + 4 + (feeSlider.width() - 8) * i / FEE_MARKS;
            g.fill(lx, feeSlider.bottom() - 2, lx + 1, feeSlider.bottom() + 1, skin.dim());
            Draw.text(g, font, label, lx - font.width(label) / 2, feeSlider.bottom() + 2, skin.dim());
        }
        Draw.text(g, font, GameText.resolve(StakingPanelTexts.FEE_TO), px, feeField.y() + 4, skin.text());
        Draw.text(g, font, GameText.resolve(StakingPanelTexts.RUN_ON), px, feeField.y() + 26, skin.text());
        Draw.text(g, font, Texts.clip(font, GameText.resolve(StakingPanelTexts.RUN_ON_VALUE.with(pool.server(),
                pool.serverAddress(), pool.active(), pool.validators().size())), width - 2 * PAD - LABEL_W - 20),
                px + LABEL_W + 20, feeField.y() + 26, skin.text());
        TabbedWindowLook.heading(g, font, GameText.resolve(StakingPanelTexts.POOLED_HEADING), px,
                stakerColumns.y() - 16, skin.text());
    }

    private void renderStaker(final GuiGraphics g, final UiContext ctx, final StakingPanelStatePayload.Staker staker,
                              final int index, final int x, final int y, final int w, final int h,
                              final boolean hovered, final boolean selected) {
        ctx.skin().listRow(g, x, y, w, h, hovered, selected);
        String who = TeracoinAddress.shortForm(staker.address());
        if (!staker.player().isEmpty()) {
            who = GameText.resolve(StakingPanelTexts.WHO.with(who, staker.player()));
        }
        if (staker.leaving()) {
            who = GameText.resolve(StakingPanelTexts.LEAVING.with(who));
        }
        TabbedWindowLook.cells(g, ctx, x, y, w, TabbedWindowLook.columns(x, w, STAKER_PERCENTS), who,
                GameText.resolve(StakingPanelTexts.AMOUNT.with(Trc.format(staker.staked(), 4))),
                String.format(Locale.ROOT, "%.1f%%", staker.sharePermille() / 10.0),
                GameText.resolve(StakingPanelTexts.AMOUNT.with(Trc.format(staker.earned(), 4))));
    }

    private void renderValidator(final GuiGraphics g, final UiContext ctx, final StakingPanelStatePayload.Row row,
                                 final int index, final int x, final int y, final int w, final int h,
                                 final boolean hovered, final boolean selected) {
        ctx.skin().listRow(g, x, y, w, h, hovered, selected);
        final int[] at = TabbedWindowLook.columns(x, w, VALIDATOR_PERCENTS);
        final Validator.Status status = STATUSES.byId(row.status(), Validator.Status.PENDING);
        TabbedWindowLook.cells(g, ctx, x, y, w, at, String.valueOf(row.number()),
                TabbedWindowLook.grouped(row.index()), GameText.resolve(StakingPanelTexts.AMOUNT.with(
                        Trc.format(row.balance(), 4))));
        final TextKey words = switch (status) {
            case ACTIVE -> StakingPanelTexts.ACTIVE;
            case PENDING -> StakingPanelTexts.PENDING;
            case EXITING, EXITED -> StakingPanelTexts.EXITING;
            case SLASHED -> StakingPanelTexts.SLASHED;
            case WITHDRAWN -> StakingPanelTexts.WITHDRAWN;
        };
        final int colour = switch (status) {
            case ACTIVE -> colours().active();
            case SLASHED -> colours().slashed();
            case WITHDRAWN -> ctx.skin().dim();
            default -> colours().waiting();
        };
        Draw.text(g, ctx.font(), GameText.resolve(words), at[3], y + 3, colour);
        Draw.text(g, ctx.font(), status == Validator.Status.PENDING ? "-"
                : String.format(Locale.ROOT, "%.1f%%", row.uptimePermille() / 10.0), at[4], y + 3, ctx.skin().text());
        Draw.text(g, ctx.font(), Trc.signed(row.lastReward(), 6), at[5], y + 3, ctx.skin().text());
    }

    private static List<String> words(final TextKey... keys) {
        final List<String> out = new ArrayList<>();
        for (final TextKey key : keys) {
            out.add(GameText.resolve(key));
        }
        return out;
    }

    private static Colours colours() {
        return PALETTE.get();
    }

    /** The panel's own colours: Ethera's violet for its amounts, and a validator's status as green, amber or red. */
    private record Colours(int violet, int active, int waiting, int slashed) {
    }
}
