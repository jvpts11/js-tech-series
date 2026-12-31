/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.diagram.plan.PlanShapes;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.client.gui.component.UiContext;
import dev.jstech.core.client.gui.tooltip.ItemTooltips;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.unify.Unification;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

/** Asks for a thing: any item or fluid of the game, looked for by its name, or, where it will do, only a word. */
final class ParadoxThingDialog extends ParadoxDialog {

    private final Predicate<String> offered;
    private final boolean words;
    private final Consumer<String> then;
    private String typed = "";
    private List<String> found;
    private int scroll;
    private int rows = 1;
    /* How many rows there are, and the one the arrows are on, which Enter takes. */
    private int count;
    private int on;
    private boolean begun;
    private static final int W = 260;
    /* The most of a row the name of a thing's mod takes. */
    private static final int MOD_W = 80;
    private static final int H = 210;
    private static final int ROW_H = 14;
    /* Every thing of the game, by its id and its name in small letters, read once a language and once a world. */
    private static List<Named> all = List.of();
    private static String language = "";
    private static @Nullable RecipeManager readIn;

    private record Named(String thing, String name) {
    }

    /** @param made whether only what some recipe makes is offered, for a step that makes it */
    ParadoxThingDialog(final ParadoxApp app, final TextKey what, final boolean made, final Consumer<String> then) {
        this(app, what, made, false, then);
    }

    /** @param words whether what was typed may be taken as it is, a thing the game does not know */
    ParadoxThingDialog(final ParadoxApp app, final TextKey what, final boolean made, final boolean words,
                       final Consumer<String> then) {
        this(app, what, thing -> !made || !ParadoxRecipes.of(thing).isEmpty(), words, then);
    }

    /** @param offered which things are offered at all */
    ParadoxThingDialog(final ParadoxApp app, final TextKey what, final Predicate<String> offered, final boolean words,
                       final Consumer<String> then) {
        super(app, PagePen.say(what), W, H);
        this.offered = offered;
        this.words = words;
        this.then = then;
        this.found = this.look("");
    }

    private static List<Named> everything() {
        final String now = Minecraft.getInstance().getLanguageManager().getSelected();
        final RecipeManager from = Minecraft.getInstance().level == null ? null
                : Minecraft.getInstance().level.getRecipeManager();
        if (!now.equals(language) || from != readIn) {
            language = now;
            readIn = from;
            final List<Named> out = new ArrayList<>();
            // Several mods' copies of one thing are that thing once: a network keeps them all as the one.
            final Set<StorageKey> listed = new HashSet<>();
            for (final Item item : BuiltInRegistries.ITEM) {
                if (item != Items.AIR && !Unification.isHidden(item)) {
                    final StorageKey key = StorageKey.of(item);
                    if (listed.add(key)) {
                        out.add(new Named(key.id(), key.displayName().getString().toLowerCase(Locale.ROOT)));
                    }
                }
            }
            for (final Fluid fluid : BuiltInRegistries.FLUID) {
                if (fluid != Fluids.EMPTY && fluid.isSource(fluid.defaultFluidState())) {
                    final StorageKey key = StorageKey.of(new FluidStack(fluid, 1));
                    out.add(new Named(key.id(), key.displayName().getString().toLowerCase(Locale.ROOT)));
                }
            }
            all = out;
        }
        return all;
    }

    /* What begins with the words comes before what only has them. */
    private List<String> look(final String words) {
        final String asked = words.strip().toLowerCase(Locale.ROOT);
        final List<String> begins = new ArrayList<>();
        final List<String> has = new ArrayList<>();
        for (final Named one : everything()) {
            if (one.name().contains(asked) && this.offered.test(one.thing())) {
                (one.name().startsWith(asked) ? begins : has).add(one.thing());
            }
        }
        begins.addAll(has);
        return begins;
    }

    @Override
    void ask(final ParadoxPen pen, final UiContext ctx, final int x, final int y, final int w, final int h) {
        final String now = this.fields().drawLive(pen.page(), ctx, "thing", PagePen.say(ParadoxDialogTexts.PICK_THING),
                x + EDGE, y + 8, w - 2 * EDGE);
        if (!this.begun) {
            this.begun = true;
            this.fields().enter("thing");
        }
        if (!now.equals(this.typed)) {
            this.typed = now;
            this.scroll = 0;
            this.on = 0;
            this.found = this.look(now);
        }
        final int top = y + 25;
        this.rows = (h - 29) / ROW_H;
        final boolean word = this.words && !this.typed.isBlank();
        final int count = this.found.size() + (word ? 1 : 0);
        this.count = count;
        this.scroll = Math.max(0, Math.min(this.scroll, count - this.rows));
        pen.frame(x + EDGE, top - 1, w - 2 * EDGE, this.rows * ROW_H + 2, pen.page().line(), ShellPen.THIN);
        for (int i = 0; i < this.rows && i + this.scroll < count; i++) {
            final int which = i + this.scroll;
            final int at = top + i * ROW_H;
            final boolean over = pen.over(x + EDGE, at, w - 2 * EDGE - 4, ROW_H);
            if (over || which == this.on) {
                pen.page().fill(x + EDGE + 1, at, w - 2 * EDGE - 2, ROW_H, which == this.on
                        ? pen.page().skin().listSelect() : pen.page().skin().listHover());
            }
            if (which == this.found.size()) {
                pen.text(PagePen.say(ParadoxDialogTexts.PICK_WORD.with(this.typed.strip())), x + EDGE + 17, at + 4,
                        pen.page().ink(), ShellPen.SMALL);
                pen.spot("word", x + EDGE, at, w - 2 * EDGE, ROW_H, () -> this.take(PlanShapes.WORD
                        + this.typed.strip()));
                continue;
            }
            final String thing = this.found.get(which);
            pen.thing(thing, x + EDGE + 3, at + 1.6F);
            // Two mods may each have a Steel Ingot: the mod's name tells them apart.
            final String mod = pen.cut(ItemTooltips.modName(ParadoxThings.mod(thing)), MOD_W, ShellPen.SMALL);
            pen.text(pen.cut(ParadoxThings.name(thing), w - 2 * EDGE - 34 - pen.wide(mod, ShellPen.SMALL),
                    ShellPen.SMALL), x + EDGE + 17, at + 4, pen.page().ink(), ShellPen.SMALL);
            pen.textTo(mod, x + w - EDGE - 8, at + 4, pen.page().dim(), ShellPen.SMALL);
            pen.spot("thing." + which, x + EDGE, at, w - 2 * EDGE, ROW_H, () -> this.take(thing));
        }
        if (count == 0) {
            pen.text(PagePen.say(ParadoxDialogTexts.PICK_NONE), x + EDGE + 6, top + 6, pen.page().dim(),
                    ShellPen.SMALL);
        }
        pen.page().scrolled(x + w - EDGE - 4, top, this.rows * ROW_H, this.scroll, count, this.rows,
                to -> this.scroll = to);
    }

    private void take(final String thing) {
        this.close();
        this.then.accept(thing);
    }

    @Override
    boolean stepped(final int by) {
        this.on = Math.max(0, Math.min(this.on + by, this.count - 1));
        this.scroll = Math.max(this.on - this.rows + 1, Math.min(this.scroll, this.on));
        return true;
    }

    @Override
    void entered() {
        if (this.on < this.found.size()) {
            this.take(this.found.get(this.on));
        } else if (this.words && !this.typed.isBlank()) {
            this.take(PlanShapes.WORD + this.typed.strip());
        }
    }

    @Override
    void scrolled(final int mx, final int my, final double delta) {
        this.scroll -= (int) Math.signum(delta) * 3;
    }

    @Override
    void foot(final ParadoxPen pen, final int x, final int y, final int w) {
        this.footButton(pen, "cancel", x + w - 8, y, PagePen.say(ParadoxTexts.CANCEL), false, this::close);
    }
}
