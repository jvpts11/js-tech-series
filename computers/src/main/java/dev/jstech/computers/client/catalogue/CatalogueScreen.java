/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.catalogue;

import dev.jstech.computers.catalogue.Catalogue;
import dev.jstech.computers.catalogue.CatalogueOrder;
import dev.jstech.computers.catalogue.CatalogueOrderPayload;
import dev.jstech.computers.catalogue.CatalogueSettings;
import dev.jstech.computers.catalogue.CatalogueTexts;
import dev.jstech.computers.catalogue.Payment;
import dev.jstech.computers.gui.layout.CatalogueLayout;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.ScrollBar;
import dev.jstech.core.client.gui.component.Texts;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

/**
 * The software catalogue, open (computers/docs/design/survival.md): what a number sells on its left page, what is
 * picked and the order form on its right, the other numbers as tabs. What is paid with is chosen on the form, and every
 * price of the number is written in it.
 */
public final class CatalogueScreen extends Screen {

    private final List<Era> numbers = Catalogue.numbers();
    /* What is on the order form, by what was added first. */
    private final Map<Catalogue.Listing, Integer> order = new LinkedHashMap<>();
    private List<Catalogue.Listing> sold = List.of();
    private Catalogue.Listing picked;
    private Payment pays = Payment.EMERALD;
    private int number;
    private int page;
    private int scroll;
    private int left;
    private int top;

    private static final float TITLE = 1.4F;
    private static final float SMALL = 0.75F;
    private static final float TINY = 0.65F;
    private static final int LINE = 8;
    /* How many shades the pages darken by towards the fold between them. */
    private static final int FOLD = 9;
    private static final int LEAVES = 4;
    private static final float PIECE = 0.75F;
    private static final int ITEM = 16;
    private static final int STAR = 9;

    public CatalogueScreen() {
        super(GameText.component(CatalogueTexts.TITLE));
        turnTo(0);
    }

    /** Turns to the number at {@code index} among those there are. */
    public void turnTo(final int index) {
        number = numbers.isEmpty() ? 0 : Math.clamp(index, 0, numbers.size() - 1);
        sold = numbers.isEmpty() ? List.of() : Catalogue.of(numbers.get(number));
        page = 0;
        picked = sold.isEmpty() ? null : sold.getFirst();
    }

    /** What is on the order form now. */
    public List<CatalogueOrder.Line> lines() {
        return order.entrySet().stream().map(line -> new CatalogueOrder.Line(line.getKey().id(),
                line.getKey().system(), line.getValue())).toList();
    }

    /** Which number is open, counted from the first. */
    public int number() {
        return number;
    }

    /** What the order is to be paid with. */
    public Payment pays() {
        return pays;
    }

    @Override
    protected void init() {
        left = (width - CatalogueLayout.WIDTH - CatalogueLayout.TAB_W - CatalogueLayout.TAB_OUT) / 2;
        top = (height - CatalogueLayout.HEIGHT) / 2;
    }

    @Override
    public void render(final GuiGraphics g, final int mouseX, final int mouseY, final float partialTick) {
        super.render(g, mouseX, mouseY, partialTick);
        if (picked == null) {
            return;
        }
        final CatalogueLook look = look();
        final CatalogueLook.Colours c = look.colours();
        g.pose().pushPose();
        g.pose().translate(left, top, 0.0F);
        tabs(g);
        leaves(g, c);
        leftPage(g, look, c, mouseX - left, mouseY - top);
        rightPage(g, look, c, mouseX - left, mouseY - top);
        g.pose().popPose();
        // Its bar is drawn where it stands on the screen, which is where the pointer takes hold of it.
        ScrollBar.beside(g, c.shade(), c.accent(), left + CatalogueLayout.RIGHT_X + CatalogueLayout.RIGHT_W - 1,
                top + CatalogueLayout.lineY(0), CatalogueLayout.LINES * CatalogueLayout.LINE_H, scroll,
                CatalogueLayout.LINES, order.size(), this::scrollTo);
    }

    @Override
    public boolean mouseClicked(final double mouseX, final double mouseY, final int button) {
        final int x = (int) mouseX - left;
        final int y = (int) mouseY - top;
        if (picked == null || button != GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            return super.mouseClicked(mouseX, mouseY, button);
        }
        for (int i = 0; i < numbers.size(); i++) {
            if (in(x, y, CatalogueLayout.WIDTH, CatalogueLayout.tabY(i), CatalogueLayout.TAB_W,
                    CatalogueLayout.TAB_H)) {
                turnTo(i);
                return leaf();
            }
        }
        final List<Catalogue.Listing> here = onPage();
        for (int i = 0; i < here.size(); i++) {
            if (in(x, y, CatalogueLayout.cellX(i), CatalogueLayout.cellY(i), CatalogueLayout.CELL_W,
                    CatalogueLayout.CELL_H)) {
                // A thing pressed again is a thing wanted: it goes on the form.
                if (here.get(i).equals(picked)) {
                    add();
                }
                picked = here.get(i);
                return press();
            }
        }
        return onTurns(x, y) || onForm(x, y) || super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(final double mouseX, final double mouseY, final double across, final double up) {
        final int x = (int) mouseX - left;
        if (x < CatalogueLayout.PAGE) {
            return up > 0 ? page(page - 1) : page(page + 1);
        }
        scrollTo(scroll - (int) Math.signum(up));
        return true;
    }

    @Override
    public boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        switch (key) {
            case GLFW.GLFW_KEY_RIGHT, GLFW.GLFW_KEY_PAGE_DOWN -> {
                return page(page + 1);
            }
            case GLFW.GLFW_KEY_LEFT, GLFW.GLFW_KEY_PAGE_UP -> {
                return page(page - 1);
            }
            case GLFW.GLFW_KEY_TAB -> {
                turnTo((number + (hasShiftDown() ? numbers.size() - 1 : 1)) % Math.max(1, numbers.size()));
                return leaf();
            }
            default -> {
                if (minecraft != null && minecraft.options.keyInventory.matches(key, scanCode)) {
                    onClose();
                    return true;
                }
                return super.keyPressed(key, scanCode, modifiers);
            }
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    /* The numbers down the right edge, the open one farther out. */
    private void tabs(final GuiGraphics g) {
        final int words = CatalogueLook.TABS.get().words();
        for (int i = 0; i < numbers.size(); i++) {
            final int y = CatalogueLayout.tabY(i);
            final int colour = CatalogueLook.tab(HardwareEra.seriesLevel(numbers.get(i)));
            final int w = CatalogueLayout.TAB_W + (i == number ? CatalogueLayout.TAB_OUT : 0);
            final int x = CatalogueLayout.WIDTH;
            g.fill(x, y, x + w, y + CatalogueLayout.TAB_H, colour);
            shade(g, x, y + CatalogueLayout.TAB_H - 1, w, 1, 0.35F);
            shade(g, x + w - 1, y, 1, CatalogueLayout.TAB_H, 0.35F);
            final String name = GameText.resolve(numbers.get(i).text());
            Texts.scaled(g, font, Texts.clip(font, name, (int) ((w - 12) / 0.85F)), x + 8, y + 5, 0.85F, words);
        }
    }

    /* The two open pages, the leaves under them, and the fold they fall into. */
    private void leaves(final GuiGraphics g, final CatalogueLook.Colours c) {
        for (int i = LEAVES; i > 0; i--) {
            g.fill(-i, i, CatalogueLayout.WIDTH + i, CatalogueLayout.HEIGHT + i, c.edge());
            shade(g, -i, i, CatalogueLayout.WIDTH + 2 * i, CatalogueLayout.HEIGHT, 0.1F * i);
        }
        g.fill(0, 0, CatalogueLayout.WIDTH, CatalogueLayout.HEIGHT, c.paper());
    }

    private void fold(final GuiGraphics g) {
        for (int i = 0; i < FOLD; i++) {
            final float dark = 0.18F * (1.0F - i / (float) FOLD);
            shade(g, CatalogueLayout.PAGE - 1 - i, 0, 1, CatalogueLayout.HEIGHT, dark);
            shade(g, CatalogueLayout.PAGE + i, 0, 1, CatalogueLayout.HEIGHT, dark * 0.75F);
        }
    }

    private void leftPage(final GuiGraphics g, final CatalogueLook look, final CatalogueLook.Colours c, final int mx,
                          final int my) {
        g.fill(0, 0, CatalogueLayout.PAGE, CatalogueLayout.BAND_H, c.band());
        final String house = GameText.resolve(CatalogueTexts.HOUSE);
        bold(g, look.shouts() ? house.toUpperCase(Locale.ROOT) : house, CatalogueLayout.MARGIN, 5, TITLE, c.onBand());
        right(g, GameText.resolve(CatalogueScreenTexts.NUMBER.with(number + 1)),
                CatalogueLayout.PAGE - CatalogueLayout.MARGIN, 9, SMALL, c.onBand());
        Texts.scaled(g, font, GameText.resolve(look.says()), CatalogueLayout.MARGIN, CatalogueLayout.UNDER_Y, SMALL,
                c.faint());
        g.fill(CatalogueLayout.MARGIN, CatalogueLayout.RULE_Y, CatalogueLayout.PAGE - CatalogueLayout.MARGIN,
                CatalogueLayout.RULE_Y + 1, c.rule());
        final List<Catalogue.Listing> here = onPage();
        for (int i = 0; i < here.size(); i++) {
            cell(g, look, c, here.get(i), CatalogueLayout.cellX(i), CatalogueLayout.cellY(i), mx, my);
        }
        if (look.star() && here.size() > 3) {
            star(g, c, CatalogueLayout.cellX(3) + CatalogueLayout.CELL_W - 8, CatalogueLayout.cellY(3) + 28);
        }
        final int pages = CatalogueLayout.pages(sold.size());
        final int foot = CatalogueLayout.FOOT_Y;
        if (page > 0) {
            Texts.scaled(g, font, GameText.resolve(CatalogueScreenTexts.BACK), CatalogueLayout.MARGIN, foot, SMALL,
                    c.accent());
        }
        final String of = GameText.resolve(CatalogueScreenTexts.PAGE_OF.with(page + 1, pages));
        Texts.scaled(g, font, of, (CatalogueLayout.PAGE - Math.round(font.width(of) * SMALL)) / 2, foot, SMALL,
                c.faint());
        if (page < pages - 1) {
            right(g, GameText.resolve(CatalogueScreenTexts.NEXT), CatalogueLayout.PAGE - CatalogueLayout.MARGIN, foot,
                    SMALL, c.accent());
        }
        fold(g);
    }

    private void cell(final GuiGraphics g, final CatalogueLook look, final CatalogueLook.Colours c,
                      final Catalogue.Listing one, final int x, final int y, final int mx, final int my) {
        final boolean over = in(mx, my, x, y, CatalogueLayout.CELL_W, CatalogueLayout.CELL_H);
        if (one.equals(picked) || over) {
            g.fill(x, y, x + CatalogueLayout.CELL_W, y + CatalogueLayout.CELL_H, c.shade());
        }
        if (one.equals(picked)) {
            Draw.outline(g, x, y, CatalogueLayout.CELL_W, CatalogueLayout.CELL_H, c.accent());
        }
        CatalogueBox.draw(g, font, one, look.styles(), x + CatalogueLayout.BOX_X, y + CatalogueLayout.BOX_Y,
                CatalogueLayout.BOX_W, CatalogueLayout.BOX_H);
        final int wx = x + CatalogueLayout.WORDS_X;
        final int fits = (int) (CatalogueLayout.WORDS_W / SMALL);
        final List<FormattedCharSequence> name = font.split(Component.literal(CatalogueBox.name(one)), fits);
        for (int i = 0; i < Math.min(2, name.size()); i++) {
            words(g, name.get(i), wx, y + 4 + i * LINE, SMALL, c.ink());
        }
        if (name.size() == 1) {
            final String house = CatalogueBox.house(one);
            final float scale = Math.min(TINY, CatalogueLayout.WORDS_W / (float) Math.max(1, font.width(house)));
            Texts.scaled(g, font, house, wx, y + 4 + LINE, scale, c.faint());
        }
        coin(g, wx - 1, y + CatalogueLayout.PRICE_Y);
        Draw.text(g, font, count(pays.worth(one.emeralds())), wx + 14, y + CatalogueLayout.PRICE_Y + 3, c.ink());
    }

    private void rightPage(final GuiGraphics g, final CatalogueLook look, final CatalogueLook.Colours c, final int mx,
                           final int my) {
        final int x = CatalogueLayout.RIGHT_X;
        CatalogueBox.draw(g, font, picked, look.styles(), x, CatalogueLayout.LARGE_Y, CatalogueLayout.LARGE_W,
                CatalogueLayout.LARGE_H);
        int y = CatalogueLayout.LARGE_Y;
        for (final FormattedCharSequence line : font.split(Component.literal(CatalogueBox.name(picked)),
                CatalogueLayout.ABOUT_W)) {
            words(g, line, CatalogueLayout.ABOUT_X, y, 1.0F, c.ink());
            y += 10;
        }
        Texts.scaled(g, font, CatalogueBox.house(picked), CatalogueLayout.ABOUT_X, y, SMALL, c.faint());
        y += 10;
        final String about = picked.system()
                ? GameText.resolve(CatalogueScreenTexts.SYSTEM.with(picked.era().text()))
                : CatalogueBox.about(picked);
        for (final FormattedCharSequence line : font.split(Component.literal(about),
                (int) (CatalogueLayout.ABOUT_W / SMALL))) {
            if (y + LINE > CatalogueLayout.COMES_Y - 2) {
                break;
            }
            words(g, line, CatalogueLayout.ABOUT_X, y, SMALL, c.ink());
            y += LINE;
        }
        comesOn(g, c);
        button(g, c, CatalogueScreenTexts.ADD.text(), CatalogueLayout.ADD_X, CatalogueLayout.COMES_Y,
                CatalogueLayout.ADD_W, CatalogueLayout.ADD_H, room() > 0, mx, my);
        form(g, c, mx, my);
    }

    /* What the thing picked comes on: its disk, and how many of them. */
    private void comesOn(final GuiGraphics g, final CatalogueLook.Colours c) {
        final List<ItemStack> disks = picked.disks();
        if (disks.isEmpty()) {
            return;
        }
        final ItemStack medium = new ItemStack(disks.getFirst().getItem());
        g.renderItem(medium, CatalogueLayout.RIGHT_X, CatalogueLayout.COMES_Y - 1);
        final int x = CatalogueLayout.RIGHT_X + 19;
        Texts.scaled(g, font, GameText.resolve(disks.size() == 1 ? CatalogueScreenTexts.COMES_ON.text()
                : CatalogueScreenTexts.COMES_ON_SEVERAL.with(disks.size())), x, CatalogueLayout.COMES_Y, SMALL,
                c.faint());
        Texts.scaled(g, font, Texts.clip(font, medium.getHoverName().getString(),
                (int) (CatalogueLayout.COMES_W / SMALL)), x, CatalogueLayout.COMES_Y + LINE, SMALL, c.ink());
    }

    private void form(final GuiGraphics g, final CatalogueLook.Colours c, final int mx, final int my) {
        final int x = CatalogueLayout.RIGHT_X;
        final int w = CatalogueLayout.RIGHT_W;
        final int y = CatalogueLayout.FORM_Y;
        g.fill(x, y, x + w, y + CatalogueLayout.FORM_HEAD, c.shade());
        Draw.outline(g, x, y, w, CatalogueLayout.FORM_H, c.rule());
        bold(g, GameText.resolve(CatalogueScreenTexts.ORDER_FORM), CatalogueLayout.COUNT_X, y + 3, SMALL, c.ink());
        final LocalPlayer player = minecraft == null ? null : minecraft.player;
        if (player != null) {
            right(g, GameText.resolve(CatalogueScreenTexts.SENT_TO.with(player.getGameProfile().getName())),
                    x + w - 5, y + 4, TINY, c.faint());
        }
        lines(g, c, mx, my);
        payments(g, c, mx, my);
        final int total = CatalogueOrderPayload.cost(lines(), pays);
        bold(g, GameText.resolve(CatalogueScreenTexts.TOTAL), CatalogueLayout.COUNT_X, CatalogueLayout.TOTAL_Y, 1.0F,
                c.ink());
        right(g, count(total), CatalogueLayout.COIN_X - 2, CatalogueLayout.TOTAL_Y, 1.0F, c.ink());
        coin(g, CatalogueLayout.COIN_X, CatalogueLayout.TOTAL_Y - 3);
        notes(g, c, player, total);
        button(g, c, CatalogueScreenTexts.SEND.text(), CatalogueLayout.SEND_X, CatalogueLayout.SEND_Y,
                CatalogueLayout.SEND_W, CatalogueLayout.SEND_H, maySend(), mx, my);
    }

    private void lines(final GuiGraphics g, final CatalogueLook.Colours c, final int mx, final int my) {
        if (order.isEmpty()) {
            int y = CatalogueLayout.lineY(0);
            for (final FormattedCharSequence line : font.split(GameText.component(CatalogueScreenTexts.EMPTY),
                    (int) ((CatalogueLayout.RIGHT_W - 10) / SMALL))) {
                words(g, line, CatalogueLayout.COUNT_X, y, SMALL, c.faint());
                y += LINE;
            }
            return;
        }
        final List<Map.Entry<Catalogue.Listing, Integer>> all = new ArrayList<>(order.entrySet());
        for (int i = 0; i < CatalogueLayout.LINES && scroll + i < all.size(); i++) {
            final Map.Entry<Catalogue.Listing, Integer> line = all.get(scroll + i);
            final int y = CatalogueLayout.lineY(i);
            final String cost = count((long) line.getValue() * pays.worth(line.getKey().emeralds()));
            final int costs = CatalogueLayout.COIN_X - 2 - Math.round(font.width(cost) * SMALL);
            Texts.scaled(g, font, GameText.resolve(CatalogueScreenTexts.COUNT.with(line.getValue())),
                    CatalogueLayout.COUNT_X, y + 1, SMALL, c.ink());
            Texts.scaled(g, font, Texts.clip(font, CatalogueBox.name(line.getKey()),
                    (int) ((costs - CatalogueLayout.NAME_X - 3) / SMALL)), CatalogueLayout.NAME_X, y + 1, SMALL,
                    c.ink());
            Texts.scaled(g, font, cost, costs, y + 1, SMALL, c.ink());
            coin(g, CatalogueLayout.COIN_X, y - 2);
            final boolean over = in(mx, my, CatalogueLayout.REMOVE_X, y, CatalogueLayout.REMOVE,
                    CatalogueLayout.REMOVE);
            Draw.text(g, font, "x", CatalogueLayout.REMOVE_X + 2, y, over ? c.ink() : c.accent());
            g.fill(CatalogueLayout.COUNT_X, y + LINE + 1, CatalogueLayout.REMOVE_X + CatalogueLayout.REMOVE,
                    y + LINE + 2, c.rule());
        }
    }

    private void payments(final GuiGraphics g, final CatalogueLook.Colours c, final int mx, final int my) {
        Texts.scaled(g, font, GameText.resolve(CatalogueScreenTexts.PAY_WITH), CatalogueLayout.COUNT_X,
                CatalogueLayout.PAY_Y + 5, SMALL, c.ink());
        for (int i = 0; i < Payment.ALL.size(); i++) {
            final Payment one = Payment.ALL.get(i);
            final int x = CatalogueLayout.payX(i);
            final int y = CatalogueLayout.PAY_Y;
            final boolean on = one == pays || in(mx, my, x, y, CatalogueLayout.PAY, CatalogueLayout.PAY);
            g.fill(x, y, x + CatalogueLayout.PAY, y + CatalogueLayout.PAY, one == pays ? c.paper() : c.shade());
            Draw.outline(g, x, y, CatalogueLayout.PAY, CatalogueLayout.PAY, on ? c.accent() : c.rule());
            item(g, one, x + 1, y + 1, 0.94F);
        }
    }

    /* How much the player carries of it, and when an order lands, or why none can be sent. */
    private void notes(final GuiGraphics g, final CatalogueLook.Colours c, final LocalPlayer player, final int total) {
        final int carried = player == null ? 0 : pays.carried(player.getInventory());
        final int y = CatalogueLayout.TOTAL_Y + 12;
        note(g, GameText.resolve(CatalogueScreenTexts.CARRY.with(count(carried))), y,
                carried < total && !free() ? c.accent() : c.faint());
        final int minutes = CatalogueSettings.minutes();
        final Text when = !CatalogueSettings.orders() ? CatalogueScreenTexts.CLOSED.text()
                : room() <= 0 ? CatalogueScreenTexts.FULL.with(CatalogueOrder.MOST)
                : minutes == 0 ? CatalogueScreenTexts.LANDS_NOW.text() : CatalogueScreenTexts.LANDS.of(minutes);
        note(g, GameText.resolve(when), y + LINE + 1, c.faint());
    }

    private void note(final GuiGraphics g, final String text, final int y, final int colour) {
        final float scale = Math.min(SMALL, CatalogueLayout.NOTE_W / (float) font.width(text));
        Texts.scaled(g, font, text, CatalogueLayout.COUNT_X, y, Math.max(0.5F, scale), colour);
    }

    private void button(final GuiGraphics g, final CatalogueLook.Colours c, final Text says, final int x, final int y,
                        final int w, final int h, final boolean on, final int mx, final int my) {
        g.fill(x, y, x + w, y + h, on ? c.accent() : c.rule());
        shade(g, x, y + h - 1, w, 1, 0.35F);
        shade(g, x + w - 1, y, 1, h, 0.35F);
        if (on && in(mx, my, x, y, w, h)) {
            shade(g, x, y, w, h, 0.15F);
        }
        final String words = GameText.resolve(says);
        final float scale = Math.min(1.0F, (w - 6) / (float) font.width(words));
        Texts.scaled(g, font, words, x + Math.round((w - font.width(words) * scale) / 2.0F),
                y + Math.round((h - 8 * scale) / 2.0F), scale, on ? c.onAccent() : c.faint());
    }

    /* The star a number sticks on what it wants sold. */
    private void star(final GuiGraphics g, final CatalogueLook.Colours c, final int cx, final int cy) {
        final int paint = CatalogueLook.BOXES.get().amber();
        for (int size = STAR; size >= STAR - 1; size--) {
            final int colour = size == STAR ? c.accent() : paint;
            for (int dy = -size; dy <= size; dy++) {
                final int square = Math.abs(dy) <= size * 7 / 10 ? size * 7 / 10 : -1;
                final int wide = Math.max(size - Math.abs(dy), square);
                g.fill(cx - wide, cy + dy, cx + wide + 1, cy + dy + 1, colour);
            }
        }
        final String says = GameText.resolve(CatalogueScreenTexts.NEW);
        final float scale = Math.min(TINY, 15.0F / font.width(says));
        Texts.scaled(g, font, says, cx - Math.round(font.width(says) * scale / 2.0F), cy - 2, scale, c.accent());
    }

    private boolean onTurns(final int x, final int y) {
        if (in(x, y, CatalogueLayout.MARGIN, CatalogueLayout.FOOT_Y - 1, CatalogueLayout.TURN_W,
                CatalogueLayout.TURN_H)) {
            return page(page - 1);
        }
        return in(x, y, CatalogueLayout.PAGE - CatalogueLayout.MARGIN - CatalogueLayout.TURN_W,
                CatalogueLayout.FOOT_Y - 1, CatalogueLayout.TURN_W, CatalogueLayout.TURN_H) && page(page + 1);
    }

    private boolean onForm(final int x, final int y) {
        if (in(x, y, CatalogueLayout.ADD_X, CatalogueLayout.COMES_Y, CatalogueLayout.ADD_W, CatalogueLayout.ADD_H)) {
            add();
            return press();
        }
        final List<Catalogue.Listing> all = List.copyOf(order.keySet());
        for (int i = 0; i < CatalogueLayout.LINES && scroll + i < all.size(); i++) {
            if (in(x, y, CatalogueLayout.REMOVE_X, CatalogueLayout.lineY(i), CatalogueLayout.REMOVE,
                    CatalogueLayout.REMOVE)) {
                // One fewer each time, the line going with its last.
                order.computeIfPresent(all.get(scroll + i), (one, count) -> count > 1 ? count - 1 : null);
                scrollTo(scroll);
                return press();
            }
        }
        for (int i = 0; i < Payment.ALL.size(); i++) {
            if (in(x, y, CatalogueLayout.payX(i), CatalogueLayout.PAY_Y, CatalogueLayout.PAY, CatalogueLayout.PAY)) {
                pays = Payment.ALL.get(i);
                return press();
            }
        }
        if (in(x, y, CatalogueLayout.SEND_X, CatalogueLayout.SEND_Y, CatalogueLayout.SEND_W, CatalogueLayout.SEND_H)
                && maySend()) {
            PacketDistributor.sendToServer(new CatalogueOrderPayload(lines(), pays.id()));
            press();
            onClose();
            return true;
        }
        return false;
    }

    private void add() {
        if (room() > 0) {
            order.merge(picked, 1, Integer::sum);
            scrollTo(order.size());
        }
    }

    private boolean page(final int to) {
        final int at = Math.clamp(to, 0, CatalogueLayout.pages(sold.size()) - 1);
        if (at == page) {
            return true;
        }
        page = at;
        return leaf();
    }

    private void scrollTo(final int to) {
        scroll = Math.clamp(to, 0, Math.max(0, order.size() - CatalogueLayout.LINES));
    }

    /* How many more things the parcel holds. */
    private int room() {
        return CatalogueOrder.MOST - CatalogueOrder.things(lines());
    }

    private boolean maySend() {
        final LocalPlayer player = minecraft == null ? null : minecraft.player;
        return !order.isEmpty() && player != null && CatalogueSettings.orders()
                && (free() || pays.carried(player.getInventory()) >= CatalogueOrderPayload.cost(lines(), pays));
    }

    private boolean free() {
        return minecraft != null && minecraft.player != null && minecraft.player.hasInfiniteMaterials();
    }

    private List<Catalogue.Listing> onPage() {
        final int from = page * CatalogueLayout.ON_A_PAGE;
        return sold.subList(from, Math.min(sold.size(), from + CatalogueLayout.ON_A_PAGE));
    }

    private CatalogueLook look() {
        return CatalogueLook.of(numbers.get(number));
    }

    private boolean leaf() {
        play(SoundEvents.BOOK_PAGE_TURN, 1.0F);
        return true;
    }

    private boolean press() {
        play(SoundEvents.UI_BUTTON_CLICK.value(), 1.0F);
        return true;
    }

    private void play(final SoundEvent sound, final float pitch) {
        if (minecraft != null) {
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(sound, pitch));
        }
    }

    /* What is paid with, drawn small beside a price. */
    private void coin(final GuiGraphics g, final int x, final int y) {
        item(g, pays, x, y, PIECE);
    }

    private static void item(final GuiGraphics g, final Payment one, final int x, final int y, final float scale) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0.0F);
        g.pose().scale(scale, scale, 1.0F);
        g.renderItem(new ItemStack(one.shown()), 0, 0);
        g.pose().popPose();
    }

    private void words(final GuiGraphics g, final FormattedCharSequence line, final int x, final int y,
                       final float scale, final int colour) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0.0F);
        g.pose().scale(scale, scale, 1.0F);
        Draw.text(g, font, line, 0, 0, colour);
        g.pose().popPose();
    }

    /* Words struck twice, a pixel apart, as a printer's heavy type. */
    private void bold(final GuiGraphics g, final String text, final int x, final int y, final float scale,
                      final int colour) {
        words(g, Component.literal(text).withStyle(ChatFormatting.BOLD).getVisualOrderText(), x, y, scale, colour);
    }

    private void right(final GuiGraphics g, final String text, final int x, final int y, final float scale,
                       final int colour) {
        Texts.scaled(g, font, text, x - Math.round(font.width(text) * scale), y, scale, colour);
    }

    /* Darkens a part of what is drawn by {@code by} of the way to black. */
    private static void shade(final GuiGraphics g, final int x, final int y, final int w, final int h, final float by) {
        g.fill(x, y, x + w, y + h, Math.round(Math.clamp(by, 0.0F, 1.0F) * 255.0F) << 24);
    }

    private static String count(final long many) {
        return String.format(Locale.ROOT, "%,d", many);
    }

    private static boolean in(final int px, final int py, final int x, final int y, final int w, final int h) {
        return px >= x && px < x + w && py >= y && py < y + h;
    }
}
