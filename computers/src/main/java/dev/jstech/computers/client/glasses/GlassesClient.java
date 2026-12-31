/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.glasses;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.WearableItems;
import dev.jstech.computers.block.DataWires;
import dev.jstech.computers.glasses.ArGlassesItem;
import dev.jstech.computers.glasses.GlassesActionPayload;
import dev.jstech.computers.glasses.GlassesMark;
import dev.jstech.computers.glasses.GlassesViewPayload;
import dev.jstech.computers.glasses.GlassesViewPayload.CableNote;
import dev.jstech.computers.glasses.GlassesViewPayload.Card;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.core.cable.CableBlockEntity;
import dev.jstech.core.cable.Wire;
import dev.jstech.core.client.draw.WorldBuffers;
import dev.jstech.core.client.gui.component.Draw;
import dev.jstech.core.client.input.KeyActionsClient;
import dev.jstech.core.format.Unit;
import dev.jstech.core.format.UnitFormatter;
import dev.jstech.core.jstechseries.network.DataLink;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.Util;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * What a pair of augmented reality glasses draws over the world for its wearer alone
 * (computers/docs/design/peripherals.md): how they are linked and how full they are; a card beside each machine before
 * them, the one looked at whole and the others dimmer; the way to the machine chosen in the Network Manager; the event
 * log's newest warning; and, at a key, the cables lit by kind, each named as it is looked at.
 */
@PaletteHolder
public final class GlassesClient {

    /** The HUD layer the glasses draw in, under the game's chat. */
    public static final ResourceLocation LAYER = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "ar_glasses");

    /** The glasses' colours, as the approved pictures drew them. */
    private static final Palette<Colours> COLOURS = Palettes.declare(JsComputers.MODID, "glasses/hud",
            new Colours(0xFF78EBFF, 0xBE04121C, 0xFFFFFFFF, 0xFF9AA4AD, 0xFFC8D8E0, 0xFFFFC850, 0x46FFC850,
                    0xFFE8F8FF, 0xFFFF7A6A));
    private static final CableSight CABLES = new CableSight();
    private static final ScreenPoints POINTS = new ScreenPoints();
    /* What the server last told, and when, on the machine's clock; it is stale a second later. */
    @Nullable
    private static GlassesViewPayload view;
    private static long toldAt;
    private static long movesAt;

    private static final long STALE = 1_000L;
    private static final float TEXT = 0.75F;
    private static final int LINE = 8;
    private static final int PAD = 4;
    private static final int EDGE = 5;
    private static final int TICK = 5;
    /* How dim the cards of the machines not looked at are, and how far a card stands from its machine. */
    private static final int DIM = 0x8C;
    private static final int BESIDE = 26;
    private static final int GAP = 3;
    private static final int LEFT_CARD_X = 7;
    private static final int MARK = 4;
    /* An item of the network is four megabytes. */
    private static final long ITEM_BYTES = 4L << 20;
    private static final int KILO = 1_000;
    /* A mark nearer than this is reached: nothing leads there any more. */
    private static final double REACHED = 3.0;

    private GlassesClient() {
    }

    /** Hands the buses what the glasses draw and their keys, once, from the mod's client. */
    public static void listen(final IEventBus modBus) {
        modBus.addListener(RegisterGuiLayersEvent.class, event -> event.registerBelow(VanillaGuiLayers.CROSSHAIR,
                LAYER, GlassesClient::hud));
        NeoForge.EVENT_BUS.addListener(RenderLevelStageEvent.class, GlassesClient::world);
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, event -> {
            view = null;
            CABLES.out();
        });
        KeyActionsClient.onPress(WearableItems.GLASSES_CABLES, () -> {
            if (worn() != null) {
                CABLES.toggle();
            }
        });
        KeyActionsClient.onPress(WearableItems.GLASSES_DESKTOP, () -> {
            if (worn() != null) {
                PacketDistributor.sendToServer(new GlassesActionPayload(GlassesActionPayload.Action.DESKTOP, ""));
            }
        });
    }

    /** What the glasses are told came. */
    public static void take(final GlassesViewPayload told) {
        // The same moves told again go on sliding from where they are; new ones start at their bus.
        if (view == null || !view.moves().equals(told.moves())) {
            movesAt = Util.getMillis();
        }
        view = told;
        toldAt = Util.getMillis();
    }

    /** What the glasses show now, or null while they show nothing: not worn, flat, or told nothing lately. */
    @Nullable
    public static GlassesViewPayload shown() {
        return view != null && Util.getMillis() - toldAt < STALE && worn() != null ? view : null;
    }

    /** Whether the player has a pair of glasses on them, worn or carried, to be led somewhere by. */
    public static boolean carried() {
        final Minecraft minecraft = Minecraft.getInstance();
        return minecraft.player != null && (ArGlassesItem.worn(minecraft.player).isPresent()
                || minecraft.player.getInventory().items.stream()
                .anyMatch(stack -> stack.getItem() instanceof ArGlassesItem));
    }

    /** Has the glasses lead to the machine {@code node}, as the network's lists name it. */
    public static void leadTo(final String node) {
        PacketDistributor.sendToServer(new GlassesActionPayload(GlassesActionPayload.Action.MARK, node));
    }

    /** Lights the cables, or puts them out, as the key does; whether they are lit now. */
    public static boolean toggleCables() {
        return CABLES.toggle();
    }

    @Nullable
    private static ItemStack worn() {
        final Minecraft minecraft = Minecraft.getInstance();
        return minecraft.player == null ? null : ArGlassesItem.worn(minecraft.player)
                .filter(stack -> ArGlassesItem.battery(stack) > 0).orElse(null);
    }

    private static void world(final RenderLevelStageEvent event) {
        final Minecraft minecraft = Minecraft.getInstance();
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_WEATHER || minecraft.level == null) {
            return;
        }
        final GlassesViewPayload now = shown();
        if (now == null) {
            return;
        }
        POINTS.drawn(event.getCamera(), event.getModelViewMatrix());
        final Vec3 eye = event.getCamera().getPosition();
        CABLES.draw(minecraft.level, eye, event.getPoseStack());
        CableSight.moves(now.moves(), Util.getMillis() - movesAt, minecraft.level, eye, event.getPoseStack(),
                WorldBuffers.atOnce());
    }

    private static void hud(final GuiGraphics g, final DeltaTracker delta) {
        final Minecraft minecraft = Minecraft.getInstance();
        final GlassesViewPayload now = shown();
        final ItemStack glasses = worn();
        if (now == null || glasses == null || minecraft.options.hideGui || minecraft.level == null
                || minecraft.player == null) {
            return;
        }
        final Colours c = COLOURS.get();
        final Font font = minecraft.font;
        // How they are linked, and how full they are, in the top left corner.
        final String status = GameText.resolve(now.via().isEmpty()
                ? GlassesTexts.UNLINKED.with(now.percent()) : GlassesTexts.LINKED.with(now.via(), now.percent()));
        final int statusW = Math.round(font.width(status) * TEXT) + PAD * 2;
        frame(g, EDGE, EDGE, statusW, LINE + PAD, c.line(), c.ground(), false);
        write(g, font, status, EDGE + PAD, EDGE + 3, c.line());
        final GlassesMark mark = glasses.get(ComputingComponents.GLASSES_MARK.get());
        if (mark != null && mark.at().dimension().equals(minecraft.level.dimension())) {
            mark(g, font, c, mark, minecraft.player.getEyePosition());
        }
        // The one looked at is drawn first and keeps its place; the others make way.
        final List<int[]> taken = new ArrayList<>();
        now.cards().forEach(card -> machine(g, font, c, card, taken));
        cables(g, font, c, now.cables(), minecraft);
        now.notice().ifPresent(notice -> notice(g, font, c, notice));
    }

    /* A machine's card beside it, a line to it from the card, whole for the one looked at and dimmer for the rest. */
    private static void machine(final GuiGraphics g, final Font font, final Colours c, final Card card,
                                final List<int[]> taken) {
        final double[] at = POINTS.of(Vec3.atCenterOf(card.at()));
        if (at == null || at[0] < 0 || at[1] < 0 || at[0] > g.guiWidth() || at[1] > g.guiHeight()) {
            return;
        }
        final List<Line> lines = new ArrayList<>();
        lines.add(new Line(GameText.resolve(card.name()), c.name()));
        lines.add(new Line(GameText.resolve(card.does()), card.busy() ? c.line() : c.idle()));
        lines.add(new Line(numbers(card), c.numbers()));
        // On the side of its machine with more room, clear of the cards drawn before it.
        final int w = width(font, lines);
        final int h = height(lines);
        final boolean right = at[0] < g.guiWidth() / 2.0;
        final int x = (int) Math.clamp(right ? at[0] + BESIDE : at[0] - BESIDE - w, 2, g.guiWidth() - w - 2);
        int y = (int) Math.clamp(at[1] - h - GAP, EDGE + LINE + PAD + GAP, g.guiHeight() - h - 40);
        for (final int[] other : taken) {
            if (x < other[0] + other[2] && x + w > other[0] && y < other[1] + other[3] && y + h > other[1]) {
                y = other[1] + other[3] + GAP;
            }
        }
        taken.add(new int[] {x, y, w, h});
        card(g, font, c, lines, x, y, new int[] {(int) at[0], (int) at[1]}, card.aimed() ? 0xFF : DIM, c.line());
    }

    /* The cables of the block looked at, each by its line and the network it carries, down the left side. */
    private static void cables(final GuiGraphics g, final Font font, final Colours c, final List<CableNote> notes,
                               final Minecraft minecraft) {
        if (!(minecraft.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK
                || !(minecraft.level.getBlockEntity(hit.getBlockPos()) instanceof CableBlockEntity cable)) {
            return;
        }
        final double[] at = POINTS.of(hit.getLocation());
        int y = g.guiHeight() / 2;
        for (final Wire wire : cable.wires()) {
            final ResourceLocation id = BuiltInRegistries.ITEM.getKey(wire.type().item());
            final DataLink link = DataWires.linkOf(wire);
            final int colour = CableSight.colourOf(wire);
            final List<Line> lines = new ArrayList<>();
            lines.add(new Line(link == null ? wire.type().stack().getHoverName().getString()
                    : GameText.resolve(GlassesTexts.nameOf(link.line())), colour));
            for (final CableNote note : notes) {
                if (note.cable().equals(id) && !note.network().isEmpty()) {
                    lines.add(new Line(GameText.resolve(GlassesTexts.ON_NETWORK.with(note.network())), c.numbers()));
                }
            }
            card(g, font, c, lines, LEFT_CARD_X, y, at == null ? null : new int[] {(int) at[0], (int) at[1]}, 0xFF,
                    c.line());
            y += height(lines) + GAP;
        }
    }

    /* The way to the machine marked: a diamond over it with its name and how far it is, held to the view's edge. */
    private static void mark(final GuiGraphics g, final Font font, final Colours c, final GlassesMark mark,
                             final Vec3 eye) {
        final BlockPos pos = mark.at().pos();
        final Vec3 at = Vec3.atCenterOf(pos).add(0.0, 0.75, 0.0);
        final double away = at.distanceTo(eye);
        final double[] on = POINTS.of(at);
        if (away < REACHED) {
            return;
        }
        final Minecraft minecraft = Minecraft.getInstance();
        final double[] shown;
        if (on == null) {
            // Behind the wearer: at the foot of the view, on the side it is turned to.
            final Vec3 to = at.subtract(eye);
            final Vec3 look = minecraft.player.getLookAngle();
            final double side = look.x * to.z - look.z * to.x;
            shown = new double[] {side > 0 ? g.guiWidth() - 12 : 12, g.guiHeight() / 2.0};
        } else {
            shown = new double[] {Math.clamp(on[0], 12, g.guiWidth() - 12), Math.clamp(on[1], 24,
                    g.guiHeight() - 50)};
        }
        final int x = (int) shown[0];
        final int y = (int) shown[1];
        for (int row = -MARK; row <= MARK; row++) {
            final int half = MARK - Math.abs(row);
            g.fill(x - half, y + row, x + half + 1, y + row + 1, c.warnGround());
            g.fill(x - half, y + row, x - half + 1, y + row + 1, c.warn());
            g.fill(x + half, y + row, x + half + 1, y + row + 1, c.warn());
        }
        final String label = GameText.resolve(GlassesTexts.AWAY.with(mark.name(), Math.round(away)));
        final int w = Math.round(font.width(label) * TEXT);
        write(g, font, label, Math.clamp(x - w / 2, 2, g.guiWidth() - w - 2), y - MARK - LINE - 1, c.warn());
    }

    /* What the event log warns of, in the top right corner. */
    private static void notice(final GuiGraphics g, final Font font, final Colours c,
                               final GlassesViewPayload.Notice notice) {
        final int tint = notice.error() ? c.error() : c.warn();
        final String text = GameText.resolve(notice.text());
        final int most = g.guiWidth() / 2 - 20;
        final List<String> lines = new ArrayList<>();
        String rest = text;
        while (!rest.isEmpty() && lines.size() < 3) {
            final String line = font.plainSubstrByWidth(rest, Math.round(most / TEXT));
            final int cut = line.length() < rest.length() && line.lastIndexOf(' ') > 0 ? line.lastIndexOf(' ')
                    : line.length();
            lines.add(rest.substring(0, cut).strip());
            rest = rest.substring(cut).strip();
        }
        int w = font.width(GameText.resolve(GlassesTexts.EVENT_LOG));
        for (final String line : lines) {
            w = Math.max(w, font.width(line));
        }
        final int wide = Math.round(w * TEXT) + PAD * 2;
        final int x = g.guiWidth() - EDGE - wide;
        frame(g, x, EDGE, wide, LINE * (lines.size() + 1) + PAD, tint, c.ground(), false);
        write(g, font, GameText.resolve(GlassesTexts.EVENT_LOG), x + PAD, EDGE + 3, tint);
        for (int n = 0; n < lines.size(); n++) {
            write(g, font, lines.get(n), x + PAD, EDGE + 3 + LINE * (n + 1), c.notice());
        }
    }

    private static void card(final GuiGraphics g, final Font font, final Colours c, final List<Line> lines,
                             final int x, final int y, @Nullable final int[] anchor, final int alpha,
                             final int edge) {
        final int w = width(font, lines);
        final int h = height(lines);
        if (anchor != null) {
            final int from = anchor[0] < x ? x : x + w;
            line(g, anchor[0], anchor[1], from, y + h / 2, faded(edge, alpha));
            g.renderOutline(anchor[0] - 1, anchor[1] - 1, 3, 3, faded(edge, alpha));
        }
        frame(g, x, y, w, h, faded(edge, alpha), faded(c.ground(), alpha), true);
        for (int n = 0; n < lines.size(); n++) {
            write(g, font, lines.get(n).text(), x + PAD, y + 3 + n * LINE, faded(lines.get(n).colour(), alpha));
        }
    }

    private static void frame(final GuiGraphics g, final int x, final int y, final int w, final int h,
                              final int edge, final int ground, final boolean ticked) {
        g.fill(x, y, x + w, y + h, ground);
        g.renderOutline(x, y, w, h, edge);
        if (ticked) {
            g.fill(x, y - 1, x + TICK, y, edge);
        }
    }

    /* A thin line between two points, a pixel at a time along its longer way. */
    private static void line(final GuiGraphics g, final int x0, final int y0, final int x1, final int y1,
                             final int colour) {
        final int steps = Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0));
        for (int n = 0; n <= steps; n++) {
            final int x = steps == 0 ? x0 : x0 + Math.round((float) (x1 - x0) * n / steps);
            final int y = steps == 0 ? y0 : y0 + Math.round((float) (y1 - y0) * n / steps);
            g.fill(x, y, x + 1, y + 1, colour);
        }
    }

    private static String numbers(final Card card) {
        final List<String> said = new ArrayList<>();
        if (card.celsius() != Card.UNKNOWN) {
            said.add(GameText.resolve(GlassesTexts.CELSIUS.with(card.celsius())));
        }
        if (card.watts() > 0) {
            said.add(GameText.resolve(card.watts() < KILO ? GlassesTexts.WATTS.with(card.watts())
                    : GlassesTexts.KILOWATTS.with(String.format(Locale.ROOT, "%.1f", (double) card.watts() / KILO))));
        }
        if (card.capacity() > 0) {
            said.add(GameText.resolve(GlassesTexts.STORED.with(bytes(card.used()), bytes(card.capacity()))));
        }
        return String.join("   ", said);
    }

    private static Text bytes(final long items) {
        return Text.literal(UnitFormatter.forCurrentLocale().compact(items * ITEM_BYTES, Unit.BYTES));
    }

    private static int width(final Font font, final List<Line> lines) {
        int w = 0;
        for (final Line line : lines) {
            w = Math.max(w, font.width(line.text()));
        }
        return Math.round(w * TEXT) + PAD * 2;
    }

    private static int height(final List<Line> lines) {
        return lines.size() * LINE + PAD;
    }

    private static void write(final GuiGraphics g, final Font font, final String text, final int x, final int y,
                              final int colour) {
        Draw.textScaled(g, font, text, x, y, colour, TEXT);
    }

    private static int faded(final int colour, final int alpha) {
        return (colour >>> 24) * alpha / 0xFF << 24 | colour & 0xFFFFFF;
    }

    /* A line of a card. */
    private record Line(String text, int colour) {
    }

    /**
     * The glasses' colours.
     *
     * @param line       their own cyan: the edges, the link, what is being done
     * @param ground     behind what they write
     * @param name       a machine's name
     * @param idle       a machine doing nothing
     * @param numbers    its figures, and a cable's network
     * @param warn       the mark, and what the event log warns of
     * @param warnGround inside the mark
     * @param notice     what the event log says
     * @param error      an error of the event log's
     */
    private record Colours(int line, int ground, int name, int idle, int numbers, int warn, int warnGround,
                           int notice, int error) {
    }
}
