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
import dev.jstech.computers.operation.payload.teracoin.WalletRequestPayload;
import dev.jstech.computers.operation.payload.teracoin.WalletStatePayload;
import dev.jstech.computers.teracoin.MinerConsole;
import dev.jstech.computers.teracoin.Trc;
import dev.jstech.computers.teracoin.Validator;
import dev.jstech.core.client.gui.component.Button;
import dev.jstech.core.client.gui.component.ColumnHeader;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.ListView;
import dev.jstech.core.client.gui.component.Panel;
import dev.jstech.core.client.gui.component.Popup;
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
import java.util.List;
import java.util.Locale;
import java.util.function.Supplier;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

import static dev.jstech.computers.client.os.TabbedWindowLook.FIELD_H;
import static dev.jstech.computers.client.os.TabbedWindowLook.HEADER_H;
import static dev.jstech.computers.client.os.TabbedWindowLook.LINE_H;
import static dev.jstech.computers.client.os.TabbedWindowLook.PAD;
import static dev.jstech.computers.client.os.TabbedWindowLook.ROW_H;

/**
 * The Crypto Wallet's Staking tab, on Ethera (computers/docs/design/teracoin.md, "Ethera"): the wallet's validators,
 * each with its key file, the machine whose client signs for it, its balance, how it stands and its uptime; the
 * slashing of one whose key ran on two machines; a new validator of 32 ETA, the network's staking pools to join or
 * leave, and a validator sent to the exit queue. The computer answers everything; this draws it and sends what the
 * player chose.
 */
@PaletteHolder
final class CryptoWalletStaking {

    private final IHostAddress host;
    private final Supplier<WalletStatePayload> state;
    private final Supplier<String> wallet;
    private final Runnable sent;
    private final ColumnHeader columns;
    private final ListView<WalletStatePayload.ValidatorRow> list;
    private final Button newValidator;
    private final Button joinPool;
    private final Button exitValidator;
    private final Popup poolPopup;
    private final ColumnHeader poolColumns;
    private final ListView<WalletStatePayload.PoolRow> poolList;
    private final TextField amount;
    private final Button stake;
    private final Button leave;
    private final Button close;
    private int noticeY;
    private int warningY;

    /** How a validator stands, and the notice of a slashed one. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "app/crypto_wallet_staking",
            new Colours(0xFF1E8E3E, 0xFFB06000, 0xFFC5221F, 0xFFFDE8E7, 0xFFF1B6B2));
    private static final StableIds<Validator.Status> STATUSES = StableIds.of(Validator.Status.class);
    /* The table's columns, from the left, in hundredths of its width. */
    private static final int[] PERCENTS = {7, 24, 55, 71, 89};
    private static final int[] POOL_PERCENTS = {35, 62, 75};
    private static final int VISIBLE_ROWS = 6;
    private static final int BUTTON_GAP = 8;
    private static final int POPUP_W = 380;
    private static final int POPUP_H = 190;
    /* A real hour in ticks, for what a validator earns an hour. */
    private static final long HOUR_TICKS = 72_000L;
    private static final long EPOCH_TICKS = 7_680L;

    /**
     * The tab of the wallet of the computer at {@code host}.
     *
     * @param root   the wallet's panel, which the tab's controls join
     * @param state  the computer's last answer, or null before the first
     * @param wallet the path of the wallet shown
     * @param sent   told when a request went to the computer
     */
    CryptoWalletStaking(final Panel root, final IHostAddress host, final Supplier<WalletStatePayload> state,
                        final Supplier<String> wallet, final Runnable sent) {
        this.host = host;
        this.state = state;
        this.wallet = wallet;
        this.sent = sent;
        columns = root.add(TabbedWindowLook.header(words(CryptoWalletEtheraTexts.COLUMN_NUMBER,
                CryptoWalletEtheraTexts.COLUMN_KEY, CryptoWalletEtheraTexts.COLUMN_RUNS_ON,
                CryptoWalletEtheraTexts.COLUMN_BALANCE, CryptoWalletEtheraTexts.COLUMN_STATUS,
                CryptoWalletEtheraTexts.COLUMN_UPTIME)));
        list = root.add(new ListView<>(this::validators, ROW_H, this::renderRow)
                .setOnClick((index, button, mx, my) -> pickValidator(index)));
        newValidator = root.add(new Button(GameText.resolve(CryptoWalletEtheraTexts.NEW_VALIDATOR), this::deposit)
                .setPrimary(true));
        joinPool = root.add(new Button(GameText.resolve(CryptoWalletEtheraTexts.JOIN_POOL), this::openPools));
        exitValidator = root.add(new Button(GameText.resolve(CryptoWalletEtheraTexts.EXIT_VALIDATOR),
                this::exitChosen));
        poolPopup = new Popup(GameText.resolve(CryptoWalletEtheraTexts.POOLS_TITLE), POPUP_W, POPUP_H)
                .setLayouter(this::layoutPopup);
        poolColumns = poolPopup.add(TabbedWindowLook.header(words(CryptoWalletEtheraTexts.COLUMN_POOL,
                CryptoWalletEtheraTexts.COLUMN_SERVER, CryptoWalletEtheraTexts.COLUMN_FEE,
                CryptoWalletEtheraTexts.COLUMN_YOURS)));
        poolList = poolPopup.add(new ListView<>(this::pools, ROW_H, this::renderPool)
                .setOnClick((index, button, mx, my) -> pickPool(index)));
        amount = poolPopup.add(new TextField(24));
        stake = poolPopup.add(new Button(GameText.resolve(CryptoWalletEtheraTexts.STAKE), this::stakeInPool)
                .setPrimary(true));
        leave = poolPopup.add(new Button(GameText.resolve(CryptoWalletEtheraTexts.LEAVE), this::leavePool));
        close = poolPopup.add(new Button(GameText.resolve(CryptoWalletEtheraTexts.CLOSE), poolPopup::close));
    }

    /** The staking pools' dialog. */
    Popup poolPopup() {
        return poolPopup;
    }

    /** Lays the tab's controls out over the page from {@code top} to {@code bottom}, shown when {@code visible}. */
    void layout(final Font font, final int x, final int top, final int width, final int bottom,
                final boolean visible) {
        final int px = x + PAD;
        final int pw = width - 2 * PAD;
        columns.setVisible(visible);
        list.setVisible(visible);
        newValidator.setVisible(visible);
        joinPool.setVisible(visible);
        exitValidator.setVisible(visible);
        if (!visible) {
            return;
        }
        final int tableTop = top + 44;
        columns.setBounds(px, tableTop, pw, HEADER_H);
        columns.setColumnX(TabbedWindowLook.columns(px, pw, PERCENTS));
        final int rows = Math.max(1, Math.min(VISIBLE_ROWS, validators().size()));
        list.setBounds(px, tableTop + HEADER_H, pw, rows * ROW_H);
        int y = tableTop + HEADER_H + rows * ROW_H + 8;
        noticeY = y;
        final String notice = notice();
        if (!notice.isEmpty()) {
            y += TabbedWindowLook.lines(font, notice, pw - 10).size() * LINE_H + 12;
        }
        warningY = y;
        y += LINE_H + 10;
        final int newW = font.width(GameText.resolve(CryptoWalletEtheraTexts.NEW_VALIDATOR)) + 16;
        final int joinW = font.width(GameText.resolve(CryptoWalletEtheraTexts.JOIN_POOL)) + 16;
        final int exitW = font.width(GameText.resolve(CryptoWalletEtheraTexts.EXIT_VALIDATOR)) + 16;
        final int buttonsY = Math.min(y, bottom - FIELD_H - 24);
        newValidator.setBounds(px, buttonsY, newW, FIELD_H);
        joinPool.setBounds(px + newW + BUTTON_GAP, buttonsY, joinW, FIELD_H);
        exitValidator.setBounds(joinPool.x() + joinW + BUTTON_GAP, buttonsY, exitW, FIELD_H);
    }

    /** Draws the tab's words over the page from {@code top}. */
    void render(final GuiGraphics g, final Font font, final OsSkin skin, final int x, final int top,
                final int width) {
        final int px = x + PAD;
        final int pw = width - 2 * PAD;
        TabbedWindowLook.heading(g, font, GameText.resolve(CryptoWalletEtheraTexts.VALIDATORS), px, top + 9,
                skin.text());
        Draw.text(g, font, Texts.clip(font, GameText.resolve(CryptoWalletEtheraTexts.EACH_HOLDS), pw), px, top + 29,
                skin.dim());
        if (validators().isEmpty()) {
            Draw.text(g, font, Texts.clip(font, GameText.resolve(CryptoWalletEtheraTexts.NO_VALIDATORS),
                    list.width() - 10), list.x() + 5, list.y() + 3, skin.dim());
        }
        final String notice = notice();
        if (!notice.isEmpty()) {
            final int h = TabbedWindowLook.lines(font, notice, pw - 10).size() * LINE_H + 7;
            final Colours c = PALETTE.get();
            g.fill(px, noticeY, px + pw, noticeY + h, c.noticeFill());
            Draw.outline(g, px, noticeY, pw, h, c.noticeEdge());
            TabbedWindowLook.paragraph(g, font, notice, px + 5, noticeY + 4, pw - 10, LINE_H, c.red());
        }
        Draw.text(g, font, Texts.clip(font, GameText.resolve(CryptoWalletEtheraTexts.NEVER_TWO), pw), px, warningY,
                skin.dim());
        TabbedWindowLook.paragraph(g, font, GameText.resolve(CryptoWalletEtheraTexts.UNDER_32), px,
                newValidator.y() + FIELD_H + 9, pw, LINE_H, skin.dim());
    }

    /** Draws the pools' dialog's words over it. */
    void renderPopupWords(final GuiGraphics g, final Font font, final OsSkin skin) {
        final int left = poolPopup.x() + 8;
        if (pools().isEmpty()) {
            TabbedWindowLook.paragraph(g, font, GameText.resolve(CryptoWalletEtheraTexts.NO_POOLS), poolList.x() + 5,
                    poolList.y() + 3, poolList.width() - 10, LINE_H, skin.dim());
        }
        Draw.text(g, font, GameText.resolve(CryptoWalletEtheraTexts.STAKE_AMOUNT), left + 1, amount.y() + 4,
                skin.text());
        Draw.text(g, font, GameText.resolve(CryptoWalletEtheraTexts.ETA), amount.right() + 5, amount.y() + 4,
                skin.text());
    }

    /** The line the status bar shows on this tab: when rewards come, and how many validators the chain has. */
    String[] statusWords() {
        final WalletStatePayload payload = state.get();
        final int onChain = payload == null ? 0 : payload.staking().onChain();
        return new String[]{GameText.resolve(CryptoWalletEtheraTexts.EVERY_EPOCH),
                GameText.resolve(CryptoWalletEtheraTexts.ON_CHAIN.with(TabbedWindowLook.grouped(onChain)))};
    }

    /** What the wallet's validators earn together an hour, in units, signing every epoch. */
    long earnedAnHour() {
        long total = 0L;
        for (final WalletStatePayload.ValidatorRow row : validators()) {
            if (status(row) == Validator.Status.ACTIVE) {
                total += row.epochReward();
            }
        }
        return total * HOUR_TICKS / EPOCH_TICKS;
    }

    // what the client tests press

    /** Presses New validator. */
    void pressNewValidator() {
        deposit();
    }

    /** Stakes {@code eta} in the network's first pool, as the dialog does. */
    void stakeInFirstPool(final String eta) {
        openPools();
        if (!pools().isEmpty()) {
            poolList.setSelected(0);
        }
        amount.set(eta);
        stakeInPool();
    }

    /** Opens the pools' dialog. */
    void openPools() {
        poolPopup.open();
    }

    private void deposit() {
        request(WalletRequestPayload.DEPOSIT, "", 0L, 0);
    }

    private void exitChosen() {
        final List<WalletStatePayload.ValidatorRow> rows = validators();
        final int chosen = list.selected();
        if (chosen >= 0 && chosen < rows.size()) {
            request(WalletRequestPayload.EXIT, "", 0L, rows.get(chosen).index());
        }
    }

    private void stakeInPool() {
        final WalletStatePayload.PoolRow pool = chosenPool();
        final long units = Trc.parse(amount.edit());
        if (pool != null && units > 0L) {
            request(WalletRequestPayload.JOIN_POOL, pool.id(), units, 0);
        }
    }

    private void leavePool() {
        final WalletStatePayload.PoolRow pool = chosenPool();
        if (pool != null) {
            request(WalletRequestPayload.LEAVE_POOL, pool.id(), 0L, 0);
        }
    }

    private void request(final int action, final String text, final long units, final int count) {
        PacketDistributor.sendToServer(new WalletRequestPayload(host, action, wallet.get(), text, "", units, 0L, count,
                1));
        sent.run();
    }

    @Nullable
    private WalletStatePayload.PoolRow chosenPool() {
        final List<WalletStatePayload.PoolRow> all = pools();
        final int chosen = poolList.selected();
        return chosen >= 0 && chosen < all.size() ? all.get(chosen) : null;
    }

    private void pickValidator(final int index) {
        if (index >= 0 && index < validators().size()) {
            list.setSelected(index);
        }
    }

    private void pickPool(final int index) {
        if (index >= 0 && index < pools().size()) {
            poolList.setSelected(index);
        }
    }

    private void layoutPopup(final Popup p) {
        final int left = p.x() + 8;
        final int top = p.contentTop() + 7;
        final int w = p.width() - 16;
        poolColumns.setBounds(left, top, w, HEADER_H);
        poolColumns.setColumnX(TabbedWindowLook.columns(left, w, POOL_PERCENTS));
        poolList.setBounds(left, top + HEADER_H, w, 5 * ROW_H);
        amount.setBounds(left + 40, top + HEADER_H + 5 * ROW_H + 10, 110, FIELD_H);
        close.setBounds(p.right() - 68, p.bottom() - FIELD_H - 8, 60, FIELD_H);
        leave.setBounds(close.x() - 68, p.bottom() - FIELD_H - 8, 60, FIELD_H);
        stake.setBounds(leave.x() - 68, p.bottom() - FIELD_H - 8, 60, FIELD_H);
    }

    private void renderRow(final GuiGraphics g, final UiContext ctx, final WalletStatePayload.ValidatorRow row,
                           final int index, final int x, final int y, final int w, final int h,
                           final boolean hovered, final boolean selected) {
        ctx.skin().listRow(g, x, y, w, h, hovered, selected);
        final int[] at = TabbedWindowLook.columns(x, w, PERCENTS);
        final String runsOn = row.runsOn().isEmpty() ? GameText.resolve(CryptoWalletEtheraTexts.NOT_SIGNED)
                : row.runsAt().isEmpty() ? row.runsOn()
                : GameText.resolve(CryptoWalletEtheraTexts.RUNS_ON.with(row.runsOn(), row.runsAt()));
        TabbedWindowLook.cells(g, ctx, x, y, w, at, String.valueOf(row.number()), "validator_" + row.number()
                + ".key", runsOn, GameText.resolve(CryptoWalletEtheraTexts.AMOUNT_ETA.with(Trc.format(row.balance(),
                4))));
        final Validator.Status status = status(row);
        final int colour = switch (status) {
            case ACTIVE -> PALETTE.get().green();
            case PENDING, EXITING, EXITED -> PALETTE.get().amber();
            case SLASHED -> PALETTE.get().red();
            case WITHDRAWN -> ctx.skin().dim();
        };
        Draw.text(g, ctx.font(), Texts.clip(ctx.font(), statusWords(row, status), at[5] - at[4] - 4), at[4], y + 3,
                colour);
        final String uptime = status == Validator.Status.PENDING ? "-"
                : String.format(Locale.ROOT, "%.1f%%", row.uptimePermille() / 10.0);
        Draw.text(g, ctx.font(), uptime, at[5], y + 3, ctx.skin().text());
    }

    private void renderPool(final GuiGraphics g, final UiContext ctx, final WalletStatePayload.PoolRow pool,
                            final int index, final int x, final int y, final int w, final int h,
                            final boolean hovered, final boolean selected) {
        ctx.skin().listRow(g, x, y, w, h, hovered, selected);
        final String name = pool.leaving() ? GameText.resolve(CryptoWalletEtheraTexts.LEAVING.with(pool.name()))
                : pool.name();
        TabbedWindowLook.cells(g, ctx, x, y, w, TabbedWindowLook.columns(x, w, POOL_PERCENTS), name, pool.server(),
                MinerConsole.percent(pool.feePermille()), GameText.resolve(CryptoWalletEtheraTexts.AMOUNT_ETA.with(
                        Trc.format(pool.mine(), 4))));
    }

    private String statusWords(final WalletStatePayload.ValidatorRow row, final Validator.Status status) {
        return GameText.resolve(switch (status) {
            case PENDING -> CryptoWalletEtheraTexts.STATUS_PENDING.with(row.ahead());
            case ACTIVE -> CryptoWalletEtheraTexts.STATUS_ACTIVE.text();
            case EXITING -> CryptoWalletEtheraTexts.STATUS_EXITING.text();
            case EXITED -> CryptoWalletEtheraTexts.STATUS_EXITED.with(duration(row.leavesInTicks()));
            case SLASHED -> CryptoWalletEtheraTexts.STATUS_SLASHED.text();
            case WITHDRAWN -> CryptoWalletEtheraTexts.STATUS_WITHDRAWN.text();
        });
    }

    /* The slashing of the wallet's first slashed validator still on its way out, or empty. */
    private String notice() {
        for (final WalletStatePayload.ValidatorRow row : validators()) {
            if (status(row) == Validator.Status.SLASHED) {
                final String[] by = row.slashedBy().trim().split(" ");
                return GameText.resolve(CryptoWalletEtheraTexts.SLASHED_NOTICE.with(row.number(),
                        TabbedWindowLook.grouped(row.slashedSlot()), by.length > 0 ? by[0] : "",
                        by.length > 1 ? by[1] : "", duration(row.leavesInTicks())));
            }
        }
        return "";
    }

    private List<WalletStatePayload.ValidatorRow> validators() {
        final WalletStatePayload payload = state.get();
        return payload == null ? List.of() : payload.staking().validators();
    }

    private List<WalletStatePayload.PoolRow> pools() {
        final WalletStatePayload payload = state.get();
        return payload == null ? List.of() : payload.staking().pools();
    }

    private static Validator.Status status(final WalletStatePayload.ValidatorRow row) {
        return STATUSES.byId(row.status(), Validator.Status.PENDING);
    }

    /* A wait in world days when long, else in minutes: 36 days, 20 minutes. */
    private static String duration(final long ticks) {
        if (ticks >= 24_000L) {
            // Up, as the days left are counted: a wait begun this morning still has its 36 days.
            return GameText.resolve(CryptoWalletEtheraTexts.DAYS.with((ticks + 23_999L) / 24_000L));
        }
        return GameText.resolve(CryptoWalletEtheraTexts.MINUTES.with(Math.max(1L, ticks / 1_200L)));
    }

    private static List<String> words(final TextKey... keys) {
        final List<String> out = new ArrayList<>();
        for (final TextKey key : keys) {
            out.add(GameText.resolve(key));
        }
        return out;
    }

    /** The colours of how a validator stands, and of the slashing's notice. */
    private record Colours(int green, int amber, int red, int noticeFill, int noticeEdge) {
    }
}
