/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.neural.LoadPlacesPayload;
import dev.jstech.computers.operation.payload.neural.LoadPlacesPayload.Place;
import dev.jstech.computers.operation.payload.neural.NeuralRequestPayload;
import dev.jstech.computers.operation.payload.neural.NeuralStatePayload;
import dev.jstech.core.client.gui.component.ContextMenu;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.text.Text;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

/**
 * The choice of where a model is loaded: every machine that serves models with its video memory as a bar, what is on it
 * already and what the model would take of it, whether it fits there, spills or does not, and how fast it would answer.
 * A language model is loaded for conversations as long as they grow, or only up to a length.
 */
final class NeuralLoadDialog {

    private final IHostAddress host;
    private final TaskHits hits = new TaskHits();
    private final PageFields fields = new PageFields();
    private final ContextMenu menu = new ContextMenu(MENU_W, 11);
    private final Every ask = new Every(1_000L);
    private List<NeuralStatePayload.ModelRow> models = List.of();
    private String model = "";
    private String machine = "";
    @Nullable
    private LoadPlacesPayload places;
    /* The longest a conversation may grow, in tokens; 0 for as long as it needs. */
    private long most;
    private int scroll;
    private int scrollMost;
    private boolean open;

    static final int WIDTH = 376;
    private static final int MENU_W = 120;
    static final int HEIGHT = 264;
    private static final int PAD = 10;
    private static final int ROW_H = 44;
    private static final int ROW_PITCH = 47;
    private static final int FIRST_ROW = 38;
    private static final int FOOT_H = 35;
    private static final int BAR_W = 214;
    private static final int BAR_H = 9;
    /* The length offered first when a conversation is to be held to one. */
    private static final long SUGGESTED = 200_000L;

    NeuralLoadDialog(final IHostAddress host) {
        this.host = host;
    }

    /** Opens on the model of id {@code chosen}, or the first there is, with {@code on} picked when it serves. */
    void open(final List<NeuralStatePayload.ModelRow> all, final String chosen, final String on) {
        this.models = all.stream().filter(NeuralStatePayload.ModelRow::made).toList();
        this.open = true;
        this.machine = on;
        this.pick(this.models.stream().map(NeuralStatePayload.ModelRow::id).filter(chosen::equals).findFirst()
                .orElse(this.models.isEmpty() ? "" : this.models.getFirst().id()));
    }

    boolean isOpen() {
        return this.open;
    }

    void close() {
        this.open = false;
        this.menu.close();
        this.fields.leave();
    }

    /** The machine picked now, and the machines it chose among: what a test reads. */
    String machine() {
        return this.machine;
    }

    @Nullable
    LoadPlacesPayload places() {
        return this.places;
    }

    /** What the computer answered about the model asked for. */
    void accept(final LoadPlacesPayload answer) {
        if (!this.open || !answer.model().equals(this.model)) {
            return;
        }
        this.places = answer;
        if (answer.machines().stream().noneMatch(place -> place.name().equals(this.machine))) {
            this.machine = answer.machines().stream().filter(place -> place.fits() && place.spills() == 0L).findFirst()
                    .or(() -> answer.machines().stream().filter(Place::fits).findFirst()).map(Place::name).orElse("");
        }
    }

    void draw(final GuiGraphics g, final Font font, final OsSkin skin, final NeuralManagerApp.Colours c, final int x,
              final int y, final int w, final int h, final int mouseX, final int mouseY) {
        if (this.ask.due() && !this.model.isEmpty()) {
            this.send(NeuralRequestPayload.PLACES, this.model);
        }
        this.hits.clear();
        this.fields.begin();
        final PagePen pen = new PagePen(g, font, skin, this.hits, mouseX, mouseY);
        final int wide = w;
        final int left = x;
        final int top = y;
        pen.fill(left, top, wide, h, skin.fieldBg());
        this.head(pen, left, top, wide);
        final int foot = top + h - FOOT_H;
        final LoadPlacesPayload now = this.places;
        if (this.models.isEmpty()) {
            pen.wrap(PagePen.say(NeuralManagerTexts.NO_MODELS), left + PAD, top + FIRST_ROW, wide - 2 * PAD, pen.dim());
        } else if (now == null) {
            pen.small(PagePen.say(NeuralManagerTexts.ASKING), left + PAD, top + FIRST_ROW, pen.dim());
        } else if (now.machines().isEmpty()) {
            pen.wrap(PagePen.say(NeuralManagerTexts.NO_MACHINES), left + PAD, top + FIRST_ROW, wide - 2 * PAD, pen.dim());
        } else {
            this.rows(pen, c, now, left + PAD, top + FIRST_ROW, wide - 2 * PAD, foot - top - FIRST_ROW - 2);
        }
        this.foot(pen, new UiContext(skin, font, mouseX, mouseY, 0F), c, now, left, foot, wide);
        this.menu.render(g, new UiContext(skin, font, mouseX, mouseY, 0F));
    }

    boolean mouseClicked(final double mx, final double my, final int button) {
        if (this.menu.isOpen()) {
            this.menu.mouseClicked(mx, my, button);
            return true;
        }
        if (!this.fields.press(mx, my, button)) {
            this.hits.press(mx, my, button);
        }
        return true;
    }

    boolean mouseScrolled(final double delta) {
        this.scroll = Math.clamp(this.scroll - (int) Math.signum(delta) * ROW_PITCH / 2, 0, this.scrollMost);
        return true;
    }

    boolean charTyped(final char typed) {
        return this.fields.charTyped(typed);
    }

    boolean keyPressed(final int key, final int scanCode, final int modifiers) {
        if (key == GLFW.GLFW_KEY_ESCAPE) {
            if (this.menu.isOpen()) {
                this.menu.close();
            } else {
                this.close();
            }
            return true;
        }
        if (this.fields.keyPressed(key, scanCode, modifiers)) {
            return true;
        }
        if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
            this.confirm();
            return true;
        }
        return key != GLFW.GLFW_KEY_F11 && key != GLFW.GLFW_KEY_F2;
    }

    /** The middle of what was drawn as {@code id}, for a test to click. */
    int @Nullable [] centre(final String id) {
        return this.hits.centre(id);
    }

    /* The model's name, which opens the list of the others, and what it weighs. */
    private void head(final PagePen pen, final int x, final int y, final int w) {
        final NeuralStatePayload.ModelRow row = this.row();
        final String title = pen.cut(PagePen.say(NeuralManagerTexts.LOAD_ONE.with(row == null ? "" : row.name())),
                w * 4 / 9);
        pen.headline(title, x + PAD, y + 9, pen.ink());
        final int end = x + PAD + pen.headlineW(title);
        if (this.models.size() > 1) {
            pen.glyph(NeuralLook.DOWN, end + 5, y + 13, pen.dim());
            pen.spot("load.model", x + PAD, y + 5, end - x + 6, 18, () -> PageMenus.drop(this.menu, this.models.stream()
                    .map(one -> new ContextMenu.Item(one.name(), true, () -> this.pick(one.id()))).toList(), x + PAD,
                    y + 23));
        }
        if (row == null) {
            return;
        }
        final LoadPlacesPayload now = this.places;
        final long weights = now != null ? now.weights() : row.bytes();
        pen.small(pen.cut(PagePen.say(now != null && now.perToken() > 0L ? NeuralManagerTexts.WEIGHTS_AND_TOKENS.with(
                NeuralLook.size(weights), NeuralLook.size(now.perToken()))
                : NeuralManagerTexts.ONLY_WEIGHTS.with(NeuralLook.size(weights))), w - 2 * PAD), x + PAD, y + 25, pen.dim());
    }

    private void rows(final PagePen pen, final NeuralManagerApp.Colours c, final LoadPlacesPayload now, final int x,
                      final int y, final int w, final int h) {
        final int whole = now.machines().size() * ROW_PITCH - ROW_PITCH + ROW_H;
        this.scrollMost = Math.max(0, whole - h);
        this.scroll = Math.min(this.scroll, this.scrollMost);
        Draw.pushScissor(pen.graphics(), x, y, x + w, y + h);
        this.hits.cutTo(x, y, w, h);
        for (int i = 0; i < now.machines().size(); i++) {
            this.place(pen, c, now, now.machines().get(i), x, y + i * ROW_PITCH - this.scroll, w - (this.scrollMost > 0
                    ? 5 : 0));
        }
        this.hits.uncut();
        Draw.popScissor(pen.graphics());
        if (this.scrollMost > 0) {
            pen.scrolled(x + w - 3, y, h, this.scroll, whole, h, to -> this.scroll = to);
        }
    }

    /* One machine: what it is, its memory with what is there and what would come, what that means, and how fast. */
    private void place(final PagePen pen, final NeuralManagerApp.Colours c, final LoadPlacesPayload now,
                       final Place place, final int x, final int y, final int w) {
        final boolean on = place.name().equals(this.machine);
        pen.fill(x, y, w, ROW_H, on ? PagePen.mix(c.accent(), pen.page(), 0.93)
                : PagePen.mix(c.accent(), pen.page(), 0.97));
        pen.outline(x, y, w, ROW_H, on ? c.accent() : pen.line());
        pen.outline(x + 6, y + 6, 7, 7, on ? c.accent() : pen.dim());
        if (on) {
            pen.fill(x + 8, y + 8, 3, 3, c.accent());
        }
        final int after = pen.strong(place.name(), x + 19, y + 6, place.fits() ? pen.ink() : pen.dim());
        final String rate = place.fits() ? NeuralLook.count(place.tokens()) : "";
        pen.small(pen.cut(PagePen.say(place.what().isEmpty() ? NeuralManagerTexts.NO_CARDS.text() : place.what()),
                w - after - 40 - pen.smallW(rate)), x + 28 + after, y + 6, pen.dim());
        final String words = PagePen.say(NeuralManagerTexts.TOKENS_A_SECOND).toLowerCase(Locale.ROOT);
        final int bar = Math.min(BAR_W, w - 19 - 58 - pen.smallW(words));
        this.bar(pen, c, place, x + 19, y + 17, bar);
        pen.small(NeuralLook.size(place.vram() > 0L ? place.vram() : place.memory()), x + 25 + bar, y + 18,
                place.fits() ? pen.ink() : pen.dim());
        final Text says = this.says(now, place);
        pen.small(pen.cut(PagePen.say(says), w - 26), x + 19, y + 31, !place.fits() ? c.red()
                : place.spills() > 0L && place.vram() > 0L ? c.amber() : c.green());
        if (place.fits()) {
            pen.smallTo(rate, x + w - 6, y + 6, pen.ink());
            pen.smallTo(words, x + w - 6, y + 18, pen.dim());
            pen.spot("load.on." + place.name(), x, y, w, ROW_H, () -> this.machine = place.name());
        }
    }

    private void bar(final PagePen pen, final NeuralManagerApp.Colours c, final Place place, final int x, final int y,
                     final int w) {
        final boolean cards = place.vram() > 0L;
        final double room = Math.max(1.0, cards ? place.vram() : place.memory());
        pen.fill(x, y, w, BAR_H, c.cardRoom());
        double at = 0.0;
        for (final LoadPlacesPayload.Part part : place.held()) {
            final int from = (int) Math.round(at / room * w);
            at += part.bytes();
            pen.fill(x + from, y, Math.max(1, (int) Math.round(Math.min(at, room) / room * w) - from), BAR_H,
                    part.tile().isEmpty() ? c.screens() : NeuralLook.strong(part.tile(), c.accent()));
        }
        if (!place.fits()) {
            return;
        }
        final NeuralStatePayload.ModelRow row = this.row();
        final int colour = NeuralLook.strong(row == null ? "" : row.tile(), c.accent());
        final int from = (int) Math.round(Math.min(at, room) / room * w);
        final int end = (int) Math.round(Math.min(room, at + (cards ? place.coming() : place.spills())) / room * w);
        pen.fill(x + from, y, Math.max(1, end - from), BAR_H, colour);
        // Striped where some of it would not be on the cards at all.
        for (int k = 0; cards && place.spills() > 0L && end - 2 - k * 6 >= from; k++) {
            pen.fill(x + end - 2 - k * 6, y, 2, BAR_H, PagePen.mix(colour, c.ground(), 0.35));
        }
    }

    private Text says(final LoadPlacesPayload now, final Place place) {
        if (!place.fits()) {
            return NeuralManagerTexts.TOO_LARGE.text();
        }
        if (place.here()) {
            return NeuralManagerTexts.THERE_ALREADY.text();
        }
        if (place.vram() <= 0L) {
            return NeuralManagerTexts.RUNS_IN_MEMORY.text();
        }
        if (place.spills() > 0L) {
            return NeuralManagerTexts.WOULD_SPILL.with(NeuralLook.size(place.spills()));
        }
        final long longest = this.most > 0L ? Math.min(this.most, now.window()) : now.window();
        return now.perToken() <= 0L ? NeuralManagerTexts.FITS.text() : place.room() >= now.window() && this.most <= 0L
                ? NeuralManagerTexts.FITS_WHOLE.with(NeuralLook.count(now.window()))
                : place.room() >= longest * 2L && this.most > 0L ? NeuralManagerTexts.FITS_MANY.with(
                NeuralLook.count(place.room() / longest), NeuralLook.count(longest))
                : NeuralManagerTexts.FITS_SHARED.with(NeuralLook.count(place.room()));
    }

    private void foot(final PagePen pen, final UiContext ctx, final NeuralManagerApp.Colours c,
                      @Nullable final LoadPlacesPayload now, final int x, final int y, final int w) {
        if (now != null && now.perToken() > 0L) {
            final String words = PagePen.say(NeuralManagerTexts.FOR_TALKS);
            pen.small(words, x + PAD, y + 3, pen.ink());
            int at = x + PAD + pen.smallW(words) + 8;
            final String needed = PagePen.say(NeuralManagerTexts.AS_NEEDED);
            final int wide = pen.smallW(needed) + 16;
            pen.fill(at, y, wide, PagePen.BUTTON_H, pen.page());
            pen.outline(at, y, wide, PagePen.BUTTON_H, this.most <= 0L ? c.accent() : pen.line());
            pen.small(needed, at + 4, y + 3, this.most <= 0L ? pen.ink() : pen.dim());
            pen.spot("load.needed", at, y, wide, PagePen.BUTTON_H, () -> this.most = 0L);
            at += wide + 8;
            final String or = PagePen.say(NeuralManagerTexts.OR_AT_MOST);
            pen.small(or, at, y + 3, pen.dim());
            at += pen.smallW(or) + 8;
            this.fields.draw(pen, ctx, "most", this.most > 0L ? NeuralLook.count(this.most) : "", at, y, 60,
                    this::held);
            if (this.most <= 0L && !this.fields.typing()) {
                pen.small(NeuralLook.count(Math.min(SUGGESTED, now.window())), at + 4, y + 3, pen.dim());
            }
        }
        if (now != null) {
            pen.small(pen.cut(PagePen.say(NeuralManagerTexts.READ_IN.with(NeuralLook.lasts(now.readTicks()),
                    now.drive())), w - 2 * PAD - 112), x + PAD, y + 21, pen.dim());
        }
        pen.button("load.cancel", x + w - 108, y + 16, 44, PagePen.say(NeuralManagerTexts.CANCEL), false, this::close);
        final String ok = PagePen.say(NeuralManagerTexts.LOAD);
        if (this.ready()) {
            pen.button("load.ok", x + w - 58, y + 16, 48, ok, true, this::confirm);
        } else {
            pen.buttonOff(x + w - 58, y + 16, 48, ok);
        }
    }

    /* The most tokens typed: a number, its thousands apart or not; nothing for as many as it needs. */
    private void held(final String typed) {
        final String digits = typed.replaceAll("[^0-9]", "");
        this.most = digits.isEmpty() || digits.length() > 12 ? 0L : Long.parseLong(digits);
    }

    private boolean ready() {
        return this.places != null && this.places.machines().stream()
                .anyMatch(place -> place.fits() && place.name().equals(this.machine));
    }

    private void confirm() {
        this.fields.leave();
        if (this.ready()) {
            this.send(NeuralRequestPayload.LOAD, this.model, this.machine, Long.toString(this.most));
            this.close();
        }
    }

    private void pick(final String id) {
        this.model = id;
        this.places = null;
        this.scroll = 0;
        if (!id.isEmpty()) {
            this.send(NeuralRequestPayload.PLACES, id);
        }
    }

    @Nullable
    private NeuralStatePayload.ModelRow row() {
        return this.models.stream().filter(each -> each.id().equals(this.model)).findFirst().orElse(null);
    }

    private void send(final int action, final String... args) {
        PacketDistributor.sendToServer(new NeuralRequestPayload(this.host, action, new ArrayList<>(List.of(args))));
    }
}
