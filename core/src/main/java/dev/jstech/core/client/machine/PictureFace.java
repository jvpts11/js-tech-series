/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.machine;

import com.mojang.blaze3d.platform.InputConstants;
import dev.jstech.core.client.recipeview.RecipeViewers;
import dev.jstech.core.machine.FacePicture;
import dev.jstech.core.machine.MachineBlockEntity;
import dev.jstech.core.machine.MachineMenu;
import dev.jstech.core.machine.MachineScreenLayout;
import dev.jstech.core.machine.MachineScreenTexts;
import dev.jstech.core.machine.MachineStatus;
import dev.jstech.core.machine.WorkChannels;
import dev.jstech.core.model.WorkStages.Stage;
import dev.jstech.core.text.GameText;
import java.lang.ref.WeakReference;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.ApiStatus;

/**
 * A machine's face as a picture of its own (see {@link FacePicture} and {@link FaceArt}): the machine drawn by its
 * mod, standing still at rest, and as it works beginning, going round and ending as its model does, with the very
 * items it works going through it; and over it what the game draws live where the picture says: the plates and the
 * lamps, the panel meter, the LCD, the switch with its words, the glasses of its tanks with what they hold, the lamps
 * that climb with the work, and the words written on it, each as its mod says it (translated, or read from the
 * machine). The menu places its slots in the picture's ports. A click on the switch turns the machine on or off, on
 * the LCD turns it to its page of statistics, as on the standard face.
 */
@ApiStatus.Experimental
public final class PictureFace implements IMachineFace {

    private final FaceArt art;
    private final FacePicture picture;
    private final BiFunction<MachineBlockEntity, String, String> say;
    private final Function<MachineBlockEntity, FaceWork> work;
    private final List<Ghost> ghosts;
    /* What it shares with the standard face: the slots' locks drawn over the items. */
    private final StandardFace standard = new StandardFace();
    /*
     * The menu the range and the page below belong to, one menu a screen opened: a mod may hand the same face to every
     * machine of a kind, and what was seen on one is nothing to the next.
     */
    private WeakReference<MachineMenu> shownFor = new WeakReference<>(null);
    private long peak;
    private boolean statistics;

    private static final double MILLIS_A_SECOND = 1000.0;
    private static final double MILLIS_A_TICK = 50.0;
    /*
     * A still's clock in ticks starts over each in-game day: read off the wall clock, its ticks are far too many for a
     * float to keep moving by one, and the drops in its glasses would stand still.
     */
    private static final long TICKS_A_DAY = 24_000L;
    /* How much of the slot's own colour lies over what an empty slot hints it takes. */
    private static final int HINT_VEIL = 0xA0;
    private static final int GHOST_DEPTH = 200;
    /* How the word that asks for a byproduct's chance begins. */
    private static final String CHANCE = "{chance_";

    /**
     * @param art     its mod's drawing of the machine
     * @param picture where on it what the game draws stands
     * @param say     what a word of the picture says on the machine: its translation, or a reading of the machine
     * @param work    what its drawing shows of the machine's work now
     */
    public PictureFace(final FaceArt art, final FacePicture picture,
                       final BiFunction<MachineBlockEntity, String, String> say,
                       final Function<MachineBlockEntity, FaceWork> work) {
        this(art, picture, say, work, List.of());
    }

    /**
     * @param art     its mod's drawing of the machine
     * @param picture where on it what the game draws stands
     * @param say     what a word of the picture says on the machine: its translation, or a reading of the machine
     * @param work    what its drawing shows of the machine's work now
     * @param ghosts  the slots that hint, while empty, what they take
     */
    public PictureFace(final FaceArt art, final FacePicture picture,
                       final BiFunction<MachineBlockEntity, String, String> say,
                       final Function<MachineBlockEntity, FaceWork> work, final List<Ghost> ghosts) {
        this.art = Objects.requireNonNull(art, "art");
        this.picture = Objects.requireNonNull(picture, "picture");
        this.say = Objects.requireNonNull(say, "say");
        this.work = Objects.requireNonNull(work, "work");
        this.ghosts = List.copyOf(ghosts);
    }

    @Override
    public void draw(final MachineView v) {
        startOver(v);
        final MachineBlockEntity machine = v.machine();
        final FaceWork now = this.work.apply(machine);
        this.art.draw(v.g(), v.x(0), v.y(0), now);
        lamps(v.g(), v.x(0), v.y(0), this.picture, now.done());
        MachineChrome.plates(v, plateName(v), plateRoom(this.picture));
        MachineChrome.lampsOnDark(v);
        meter(v);
        final FacePicture.Box lcd = this.picture.lcd();
        StandardFace.lcd(v, this.statistics, lcd.x(), lcd.y(), lcd.w(), lcd.h());
        toggle(v.g(), v.font(), v.x(0), v.y(0), this.picture, machine.control().on());
        for (final FacePicture.Feed feed : this.picture.feeds()) {
            StandardFace.feed(v, feed.x(), feed.y(), feed.w(), tankOf(machine, feed), feed.name().orElse(""));
        }
        words(v.g(), v.font(), v.x(0), v.y(0), this.picture, written -> this.say.apply(machine, written));
        for (final Ghost ghost : this.ghosts) {
            hint(v, ghost);
        }
    }

    /**
     * A face as a still of its machine at work, for a page with no machine behind it (a recipe viewer's): its loop
     * going round by the clock with what {@code still} says goes through it, its top left at ({@code x}, {@code y}) on
     * the screen, and over it what {@code still} says its plates, LCD, meter and glasses show; its switch on and its
     * RUN lamp lit.
     *
     * @param say what a word of the picture says: its translation
     */
    public static void drawStill(final GuiGraphics g, final Font font, final int x, final int y, final FaceArt art,
                                 final FacePicture picture, final Still still, final UnaryOperator<String> say) {
        final long now = System.currentTimeMillis();
        final double round = art.layers().stages().working();
        final double time = now / MILLIS_A_SECOND % round;
        art.draw(g, x, y, FaceWork.of(Stage.WORKING, time, time / round, still.channels()));
        lamps(g, x, y, picture, time / round);
        MachineChrome.plates(g, font, x, y, still.name(), plateRoom(picture), still.rating());
        MachineChrome.lamps(g, font, x, y, MachineStatus.Lamp.RUN, true);
        picture.meter().ifPresent(meter -> MachineArt.panelMeter(g, font, x + meter.x(), y + meter.y(), meter.w(),
                meter.h(), still.meter(), StandardFace.MARKS, true));
        final FacePicture.Box lcd = picture.lcd();
        MachineArt.lcd(g, font, x + lcd.x(), y + lcd.y(), lcd.w(), lcd.h(), still.lcd(), true, true);
        toggle(g, font, x, y, picture, true);
        final float tick = (float) ((long) (now / MILLIS_A_TICK) % TICKS_A_DAY);
        for (int i = 0; i < picture.feeds().size(); i++) {
            final FacePicture.Feed feed = picture.feeds().get(i);
            final Optional<Fill> fill = i < still.fills().size() ? still.fills().get(i) : Optional.empty();
            MachineArt.feed(g, font, x + feed.x(), y + feed.y(), feed.w(), fill.map(Fill::share).orElse(0.0),
                    fill.map(Fill::colour).orElse(0), fill.map(Fill::symbol).orElse(feed.name().orElse("")),
                    fill.isPresent(), tick, true);
        }
        words(g, font, x, y, picture, say);
    }

    /**
     * What a tab of its machine's own keeps of this face, over the bare steel: the plates, the lamps, the panel meter,
     * the switch, and the LCD with {@code lines} in it, each where the picture has them.
     */
    @ApiStatus.Internal
    public void drawPanel(final MachineView v, final List<String> lines) {
        startOver(v);
        final MachineBlockEntity machine = v.machine();
        MachineChrome.plates(v, plateName(v), plateRoom(this.picture));
        MachineChrome.lampsOnDark(v);
        meter(v);
        final FacePicture.Box lcd = this.picture.lcd();
        MachineArt.lcd(v.g(), v.font(), v.x(lcd.x()), v.y(lcd.y()), lcd.w(), lcd.h(), lines,
                machine.control().on(), true);
        toggle(v.g(), v.font(), v.x(0), v.y(0), this.picture, machine.control().on());
    }

    /** On a tab of its machine's own, a click on the switch, which turns the machine on or off. */
    @ApiStatus.Internal
    public boolean panelClicked(final MachineView v, final double x, final double y, final int button) {
        if (button == InputConstants.MOUSE_BUTTON_LEFT && onSwitch(x, y)) {
            v.press().accept(MachineMenu.SWITCH);
            return true;
        }
        return false;
    }

    /** On a tab of its machine's own, what the meter and the switch say under the mouse. */
    @ApiStatus.Internal
    public List<Component> panelTooltip(final MachineView v, final double x, final double y) {
        final MachineBlockEntity machine = v.machine();
        if (onMeter(x, y)) {
            return List.of(GameText.component(MachineScreenTexts.TIP_METER.with(machine.power().energy().rate(
                    machine.drawn()), machine.power().energy().rate(MachineScreenLayout.meterMark(this.peak)))));
        }
        if (onSwitch(x, y)) {
            return List.of(GameText.component(MachineScreenTexts.TIP_SWITCH.with(
                    (machine.control().on() ? MachineScreenTexts.ON : MachineScreenTexts.OFF).text())));
        }
        return List.of();
    }

    @Override
    public void drawOver(final MachineView v) {
        this.standard.drawOver(v);
    }

    /* Its plates are drawn over its picture, the name it gives them as wide as its LCD leaves room. */
    @Override
    public boolean drawsPlates() {
        return true;
    }

    @Override
    public boolean clicked(final MachineView v, final double x, final double y, final int button) {
        if (button != InputConstants.MOUSE_BUTTON_LEFT) {
            return false;
        }
        if (onSwitch(x, y)) {
            v.press().accept(MachineMenu.SWITCH);
            return true;
        }
        if (onLcd(x, y)) {
            this.statistics = !this.statistics;
            return true;
        }
        if (onArt(x, y)) {
            return RecipeViewers.showRecipesMadeIn(new ItemStack(v.machine().getBlockState().getBlock()));
        }
        return false;
    }

    @Override
    public List<Component> tooltip(final MachineView v, final double x, final double y) {
        final MachineBlockEntity machine = v.machine();
        if (onLcd(x, y)) {
            return this.statistics ? StandardFace.statisticsTooltip(v.menu().history(), machine)
                    : StandardFace.readingsTooltip(machine);
        }
        final List<Component> panel = panelTooltip(v, x, y);
        if (!panel.isEmpty()) {
            return panel;
        }
        for (final FacePicture.Feed feed : this.picture.feeds()) {
            if (MachineScreenLayout.on(x, y, feed.x(), feed.y(), feed.w(), FacePicture.Feed.HEIGHT)) {
                return StandardFace.glassTooltip(machine, fluidsOf(feed), feed.tank());
            }
        }
        if (RecipeViewers.any() && onArt(x, y)) {
            return List.of(GameText.component(MachineScreenTexts.TIP_RECIPES));
        }
        return List.of();
    }

    /**
     * The word by which a face asks its mod for the chance of the work's byproduct {@code index}, written over that
     * byproduct's slot; nothing said, nothing written.
     */
    public static String chance(final int index) {
        return CHANCE + index + "}";
    }

    /** Which byproduct's chance {@code word} asks for, or none for any other word. */
    public static OptionalInt chanceAsked(final String word) {
        return word.startsWith(CHANCE) ? OptionalInt.of(Integer.parseInt(word.substring(CHANCE.length(),
                word.length() - 1))) : OptionalInt.empty();
    }

    /** What the empty slot {@code slot} of the machine takes, when this face hints it. */
    @Override
    public Optional<Component> hint(final int slot) {
        return this.ghosts.stream().filter(ghost -> ghost.slot() == slot).map(Ghost::name).findFirst();
    }

    /* On a screen opened since the last one drawn, the meter's range and the LCD's page are a new face's. */
    private void startOver(final MachineView v) {
        if (this.shownFor.get() != v.menu()) {
            this.shownFor = new WeakReference<>(v.menu());
            this.peak = 0L;
            this.statistics = false;
        }
    }

    /* The panel meter, its range engraved where the picture writes it, or under it; none for a face without one. */
    private void meter(final MachineView v) {
        this.picture.meter().ifPresent(meter -> {
            final int labelX = meter.label().map(FacePicture.Place::x).orElse(meter.x() + meter.w() / 2);
            final int labelY = meter.label().map(FacePicture.Place::y).orElse(meter.y() + meter.h() + 8);
            this.peak = StandardFace.meter(v, this.peak, meter.x(), meter.y(), meter.w(), meter.h(), labelX, labelY);
        });
    }

    /* While its slot is empty, what {@code ghost} hints goes there, faint under a veil of the slot's own colour. */
    private void hint(final MachineView v, final Ghost ghost) {
        for (final Slot slot : v.menu().faceSlots()) {
            if (ghost.shown().isEmpty() || slot.getContainerSlot() != ghost.slot() || slot.hasItem()) {
                continue;
            }
            for (final FacePicture.Port port : this.picture.ports()) {
                if (port.slot() == ghost.slot()) {
                    final int x = v.x(port.x()) + 1;
                    final int y = v.y(port.y()) + 1;
                    final int veil = MachineArt.alpha(MachineArt.PALETTE.get().slot(), HINT_VEIL);
                    v.g().renderFakeItem(ghost.shown(), x, y);
                    v.g().pose().pushPose();
                    v.g().pose().translate(0, 0, GHOST_DEPTH);
                    MachineArt.fill(v.g(), x, y, x + MachineScreenLayout.SLOT - 2, y + MachineScreenLayout.SLOT - 2,
                            veil);
                    v.g().pose().popPose();
                }
            }
        }
    }

    /* How wide its name plate may grow: a long name's as far as the bezel of its LCD. */
    private static int plateRoom(final FacePicture picture) {
        return picture.lcd().x() - MachineScreenLayout.PLATE_X;
    }

    /* The name on its plates: the one its picture writes on them, else the screen's title. */
    private String plateName(final MachineView v) {
        final MachineBlockEntity machine = v.machine();
        final Screen open = Minecraft.getInstance().screen;
        return this.picture.plate().map(plate -> this.say.apply(machine, plate)).orElseGet(() ->
                MachineWords.upper(GameText.of(open != null ? open.getTitle()
                        : machine.getBlockState().getBlock().getName())));
    }

    private static void lamps(final GuiGraphics g, final int x, final int y, final FacePicture picture,
                              final double done) {
        for (final FacePicture.Lamps row : picture.lamps()) {
            MachineArt.lampRow(g, x + row.x(), y + row.y(), row.w(), row.h(), row.pitch(), row.count(), done);
        }
    }

    /* The switch, {@code on} or off, and its words on and off where the picture writes them, light on its inset. */
    private static void toggle(final GuiGraphics g, final Font font, final int x, final int y,
                               final FacePicture picture, final boolean on) {
        final FacePicture.Toggle toggle = picture.toggle();
        final int ink = MachineArt.PALETTE.get().insetInk();
        MachineArt.rocker(g, x + toggle.x(), y + toggle.y(), on);
        toggle.on().ifPresent(at -> MachineArt.text(g, font, GameText.resolve(MachineScreenTexts.ON), x + at.x(),
                y + at.y(), ink));
        toggle.off().ifPresent(at -> MachineArt.text(g, font, GameText.resolve(MachineScreenTexts.OFF), x + at.x(),
                y + at.y(), ink));
    }

    /* The words written on the face and the chances over its byproducts, each as {@code say} says it. */
    private static void words(final GuiGraphics g, final Font font, final int x, final int y,
                              final FacePicture picture, final UnaryOperator<String> say) {
        for (final FacePicture.Word word : picture.words()) {
            MachineArt.text(g, font, say.apply(word.text()), x + word.x(), y + word.y(), word.argb());
        }
        for (int i = 0; i < picture.chances().size(); i++) {
            final FacePicture.Place over = picture.chances().get(i);
            MachineArt.textCentred(g, font, say.apply(chance(i)), x + over.x() + MachineScreenLayout.SLOT / 2,
                    y + over.y(), MachineArt.PALETTE.get().insetInk());
        }
    }

    /*
     * The machine's tank a glass shows, the one holding its liquid for a glass of a liquid; -1 for one of a liquid no
     * tank holds or has room for, which stands empty.
     */
    private static int tankOf(final MachineBlockEntity machine, final FacePicture.Feed feed) {
        return feed.fluid().isPresent() ? StandardFace.tankFor(machine, fluidsOf(feed), feed.tank()) : feed.tank();
    }

    /* The liquids a glass of a liquid shows; none for a glass of whatever its tank holds. */
    private static Set<ResourceLocation> fluidsOf(final FacePicture.Feed feed) {
        return feed.fluid().map(ids -> Arrays.stream(ids.split("\\|")).map(ResourceLocation::parse)
                .collect(Collectors.toSet())).orElse(Set.of());
    }

    /**
     * What a still of a face shows, with no machine behind it.
     *
     * @param name     what its name plate writes
     * @param rating   what its class plate writes
     * @param lcd      its LCD's lines
     * @param meter    how far up its scale its meter's needle stands, from 0 to 1
     * @param fills    what each of its glasses holds, in the order the picture lists them; none, an empty glass
     * @param channels what goes through the machine
     */
    public record Still(String name, String rating, List<String> lcd, double meter, List<Optional<Fill>> fills,
                        WorkChannels channels) {

        public Still {
            lcd = List.copyOf(lcd);
            fills = List.copyOf(fills);
            Objects.requireNonNull(channels, "channels");
        }
    }

    /**
     * What a still's glass holds.
     *
     * @param colour its colour, opaque ARGB
     * @param share  how full the glass is, from 0 to 1
     * @param symbol what is written over the glass, its formula or its symbol
     */
    public record Fill(int colour, double share, String symbol) {
    }

    /**
     * What an empty slot of the face hints it is for: an item faint in it, and its name told the mouse over it.
     *
     * @param slot  the machine's slot
     * @param shown the item; empty for a name alone
     * @param name  what it is called
     */
    public record Ghost(int slot, ItemStack shown, Component name) {

        public Ghost {
            shown = shown.copy();
            Objects.requireNonNull(name, "name");
        }
    }

    private boolean onMeter(final double x, final double y) {
        return this.picture.meter().filter(meter -> MachineScreenLayout.on(x, y, meter.x() - 4, meter.y() - 4,
                meter.w() + 8, meter.h() + 8)).isPresent();
    }

    /* Whether ({@code x}, {@code y}) is on its switch. */
    private boolean onSwitch(final double x, final double y) {
        final FacePicture.Toggle toggle = this.picture.toggle();
        return MachineScreenLayout.on(x, y, toggle.x(), toggle.y(), MachineScreenLayout.SWITCH_WIDTH,
                MachineScreenLayout.SWITCH_HEIGHT);
    }

    /* Whether ({@code x}, {@code y}) is on its LCD or the LCD's bezel. */
    private boolean onLcd(final double x, final double y) {
        final FacePicture.Box lcd = this.picture.lcd();
        return MachineScreenLayout.on(x, y, lcd.x() - 3, lcd.y() - 3, lcd.w() + 6, lcd.h() + 6);
    }

    /*
     * Over the machine at work, which opens its recipes as a furnace's arrow does: between its rows of lamps, and
     * never on a port, whose slot takes the click, nor on a glass of a tank.
     */
    private boolean onArt(final double x, final double y) {
        if (this.picture.lamps().size() < 2) {
            return false;
        }
        for (final FacePicture.Port port : this.picture.ports()) {
            if (MachineScreenLayout.on(x, y, port.x(), port.y(), MachineScreenLayout.SLOT, MachineScreenLayout.SLOT)) {
                return false;
            }
        }
        for (final FacePicture.Feed feed : this.picture.feeds()) {
            if (MachineScreenLayout.on(x, y, feed.x(), feed.y(), feed.w(), FacePicture.Feed.HEIGHT)) {
                return false;
            }
        }
        final FacePicture.Lamps first = this.picture.lamps().getFirst();
        final FacePicture.Lamps last = this.picture.lamps().getLast();
        final int left = Math.min(first.x(), last.x());
        final int right = Math.max(first.x(), last.x()) + first.w();
        return MachineScreenLayout.on(x, y, left, first.y(), right - left, first.count() * first.pitch());
    }
}
