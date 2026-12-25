/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.chain.machine;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.chain.BoardJigs;
import dev.jstech.computers.chain.BoardParts;
import dev.jstech.computers.chain.ChainChips;
import dev.jstech.computers.chain.ChainParts;
import dev.jstech.computers.chain.MouldedParts;
import dev.jstech.computers.hardware.FormFactor;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.Eras;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.machine.ProcessingInput;
import dev.jstech.core.machine.ProcessingMachineBlockEntity.Processing;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.stream.Collectors;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.Nullable;

/**
 * Cutting a mould at an Injection Moulder: the computer linked to the moulder's peripheral port cuts the mould its
 * lithography program picks on the Mould Blank in the moulder, in one step's time, while the moulder moulds nothing;
 * the mould then stands where its blank was, the tool a job lends the moulder to mould its body in. Any running
 * computer cuts any mould, a list a family: the sockets' bodies, the slots' and the connectors', the fans' frames,
 * the bezels with the covers, the cables' jackets, whose tool is the extrusion die each cable's jacket is pushed
 * through, and the board jigs, the fixtures boards are assembled on, which mould nothing. The Vintage's tools the
 * moulder cuts by itself, picked on its Pantograph tab, there being no era before the Vintage whose computer could cut
 * them (computers/docs/design/survival.md).
 */
@TextHolder
public final class MouldCutting {

    /** Why a mould is not cut: the moulder moulds a part. */
    public static final TextKey MOULDING = TextKey.of("jsc.lithography.refused.moulding",
            "The moulder is moulding: cut a mould when the part leaves");
    /** Why a mould is not cut: the moulder holds no Mould Blank. */
    public static final TextKey NO_BLANK = TextKey.of("jsc.lithography.refused.no_mould_blank",
            "Put a Mould Blank in the moulder to cut a mould on it");
    /** Why a mould is not cut: the moulder cuts one already. */
    public static final TextKey CUTTING = TextKey.of("jsc.lithography.refused.cutting",
            "The moulder is cutting a mould: wait for it to finish");
    /** Why a mould is not cut: there is no such mould. */
    public static final TextKey NOT_OFFERED = TextKey.of("jsc.lithography.refused.no_mould",
            "The moulder cuts no such mould");
    /** What a moulder is doing while it cuts. */
    public static final TextKey CUTTING_A_MOULD = TextKey.of("jsc.lithography.status.cutting", "Cutting a mould");
    /** What a moulder is doing while it moulds. */
    public static final TextKey MOULDING_A_PART = TextKey.of("jsc.lithography.status.moulding", "Moulding");
    private static final TextKey SOCKETS = TextKey.of("jsc.lithography.kind.sockets", "Sockets");
    private static final TextKey SLOTS = TextKey.of("jsc.lithography.kind.slots", "Slots");
    private static final TextKey CONNECTORS = TextKey.of("jsc.lithography.kind.connectors", "Connectors");
    private static final TextKey SOCKET_BODY = TextKey.of("jsc.lithography.mould.socket_body", "%s socket body");
    private static final TextKey BODY = TextKey.of("jsc.lithography.mould.body", "%s body");
    private static final TextKey FANS = TextKey.of("jsc.lithography.kind.fans", "Fans");
    private static final TextKey FAN_FRAME = TextKey.of("jsc.lithography.mould.fan_frame", "%s fan frame");
    private static final TextKey BEZELS = TextKey.of("jsc.lithography.kind.bezels", "Bezels");
    private static final TextKey BEZEL = TextKey.of("jsc.lithography.mould.bezel", "%s bezel");
    private static final TextKey PUMP_COVER = TextKey.of("jsc.lithography.mould.pump_cover", "%s pump cover");
    private static final TextKey ARM_COVER = TextKey.of("jsc.lithography.mould.arm_cover", "%s arm cover");
    private static final TextKey CABLES = TextKey.of("jsc.lithography.kind.cables", "Cables");
    private static final TextKey JACKET = TextKey.of("jsc.lithography.mould.jacket", "%s jacket");
    private static final TextKey JIGS = TextKey.of("jsc.lithography.kind.jigs", "Jigs");
    private static final TextKey FORM_JIG = TextKey.of("jsc.lithography.mould.form_jig", "%s board jig");
    private static final TextKey BOARD_JIG = TextKey.of("jsc.lithography.mould.board_jig", "%s jig");
    /** The process the computer runs the cutting as, and what it holds while it does. */
    static final String PROCESS = "mould";
    private static final int MEMORY_MB = 8;
    /* How long the process stays held after the moulder last asked, in ticks: a second. */
    private static final long HELD_TICKS = 20;
    private static final int TICKS_A_SECOND = 20;
    /* The moulds other mods brought, in the order they came: added to only while the game loads. */
    private static final List<Added> ADDED = new CopyOnWriteArrayList<>();

    private MouldCutting() {
    }

    /**
     * Has the moulders cut {@code tool} too, while the game loads: what the register event does for the mould of
     * another mod's part.
     *
     * @param tool   the mould, the die or the jig
     * @param part   what is shaped in it, or null for a jig, which shapes nothing
     * @param family the program's list it stands on
     * @param era    the era of the part, whose Vintage ones the moulder cuts by itself
     * @param name   what the program calls it
     * @throws IllegalStateException once the game has loaded
     */
    public static void add(final ItemLike tool, @Nullable final ItemLike part, final Kind family, final Era era,
                           final Text name) {
        if (Eras.settled()) {
            throw new IllegalStateException("the mould " + name + " is added after the game has loaded");
        }
        ADDED.add(new Added(Objects.requireNonNull(tool, "tool"), part, Objects.requireNonNull(family, "family"),
                Objects.requireNonNull(era, "era"), Objects.requireNonNull(name, "name")));
    }

    /**
     * Every mould a moulder cuts, in the order of the program's lists: a family a list, the oldest part first, and
     * the other mods' after this one's. The same on the server and on a player's game, being what the mods registered.
     */
    public static List<Offer> offers() {
        final List<BoardParts.Component> components = new ArrayList<>(BoardParts.all());
        components.sort(Comparator.<BoardParts.Component, Kind>comparing(Kind::of)
                .thenComparingInt(component -> ChainParts.ERAS.indexOf(component.era()))
                .thenComparingInt(BoardParts.Component::pins));
        final List<Offer> out = new ArrayList<>();
        for (final BoardParts.Component component : components) {
            final Text part = GameText.of(component.item().get().getDescription());
            out.add(new Offer(Kind.of(component), component.era(), component.mould().get(),
                    (component.kind() == BoardParts.Kind.SOCKET ? SOCKET_BODY : BODY).with(part)));
        }
        for (final MouldedParts.Part part : MouldedParts.all()) {
            out.add(new Offer(Kind.of(part.family()), part.era(), part.tool().get(), name(part)));
        }
        for (final BoardJigs.Jig jig : BoardJigs.all()) {
            out.add(new Offer(Kind.JIGS, jig.era(), jig.item().get(), name(jig)));
        }
        for (final Added added : ADDED) {
            out.add(new Offer(added.family(), added.era(), added.tool().asItem(), added.name()));
        }
        return List.copyOf(out);
    }

    /**
     * The tools a moulder cuts by itself from its Pantograph tab, with no computer, as a pantograph copies a master:
     * the Vintage's. A list a family, in the program's order; a family with none of them left out.
     */
    public static List<List<Offer>> byHand() {
        final List<Offer> all = offers();
        final List<List<Offer>> out = new ArrayList<>();
        for (final Kind kind : Kind.values()) {
            final List<Offer> family = all.stream().filter(offer -> offer.kind() == kind && offer.byHand()).toList();
            if (!family.isEmpty()) {
                out.add(family);
            }
        }
        return List.copyOf(out);
    }

    /**
     * The tool {@code part} is shaped in: the mould of a body, a fan frame or a bezel, or the die a cable's jacket is
     * extruded through; none for an item the moulder does not make.
     */
    public static Optional<Item> toolOf(final Item part) {
        return Optional.ofNullable(Tools.BY_PART.get(part));
    }

    /** Whether {@code item} is a mould, a die or a jig the moulder cuts. */
    public static boolean isTool(final Item item) {
        return Tools.ALL.contains(item);
    }

    /** The mould {@code mould} as the lithography program names it; none for an item that is no mould. */
    public static Optional<Offer> offerOf(final Item mould) {
        return offers().stream().filter(offer -> offer.mould() == mould).findFirst();
    }

    /**
     * Has {@code moulder} cut {@code mould} on the Mould Blank it holds; why it does not, when it does not: no such
     * mould, a part it moulds, a mould it is cutting already, or no blank.
     */
    public static Optional<TextKey> cut(final MoulderBlockEntity moulder, final Item mould) {
        if (offerOf(mould).isEmpty()) {
            return Optional.of(NOT_OFFERED);
        }
        if (moulder.moulding()) {
            return Optional.of(MOULDING);
        }
        if (moulder.cuts() != null && moulder.getProgress() > 0) {
            return Optional.of(CUTTING);
        }
        if (blankIn(moulder.inputs()) < 0) {
            return Optional.of(NO_BLANK);
        }
        moulder.cut(mould);
        return Optional.empty();
    }

    /** What the program calls the list of {@code kind}. */
    public static Text title(final Kind kind) {
        return switch (kind) {
            case SOCKETS -> SOCKETS.text();
            case SLOTS -> SLOTS.text();
            case CONNECTORS -> CONNECTORS.text();
            case FANS -> FANS.text();
            case BEZELS -> BEZELS.text();
            case CABLES -> CABLES.text();
            case JIGS -> JIGS.text();
        };
    }

    /** What {@code computer} holds now for the moulder at {@code moulder}'s place while it cuts, in megabytes. */
    public static int heldMb(final AbstractComputerBlockEntity computer, final MoulderBlockEntity moulder,
                             final long now) {
        return computer.hostedMb(PROCESS, moulder.getBlockPos().asLong(), now);
    }

    /**
     * The cutting of {@code mould} on the blank among {@code input}'s items, in one of the moulder's steps, while its
     * computer runs and holds the process; none without a blank, a mould asked for or a running computer.
     */
    static Optional<Cutting> work(final ServerLevel level, final MoulderBlockEntity moulder,
                                  final ProcessingInput input, @Nullable final Item mould) {
        final Optional<Offer> offer = mould == null ? Optional.empty() : offerOf(mould);
        if (offer.isEmpty()) {
            return Optional.empty();
        }
        final int blank = blankIn(input.items());
        // A Vintage tool the moulder cuts by itself; a later one only while a computer runs and holds the work.
        if (offer.get().byHand()) {
            return blank < 0 ? Optional.empty() : Optional.of(new Cutting(blank, mould, Processing.single(blank,
                    new ItemStack(mould), moulder.machine().seconds() * TICKS_A_SECOND)));
        }
        final Optional<AbstractComputerBlockEntity> computer = LithoLink.computer(level, moulder);
        if (blank < 0 || computer.isEmpty() || !computer.get().isRunning()) {
            return Optional.empty();
        }
        final long self = moulder.getBlockPos().asLong();
        final long now = level.getGameTime();
        final int held = computer.get().hostedMb(PROCESS, self, now);
        if (MEMORY_MB > held && !computer.get().ramLedger().fits(MEMORY_MB - held)) {
            return Optional.empty();
        }
        computer.get().host(PROCESS, self, MEMORY_MB, now + HELD_TICKS);
        return Optional.of(new Cutting(blank, mould, Processing.single(blank, new ItemStack(mould),
                moulder.machine().seconds() * TICKS_A_SECOND)));
    }

    /* The first of {@code items} that is a Mould Blank, by its place; -1 for none. */
    static int blankIn(final List<ItemStack> items) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).is(ChainChips.MOULD_BLANK.get())) {
                return i;
            }
        }
        return -1;
    }

    /* What the program calls {@code part}'s mould: "Vintage fan frame", "Server Case bezel". */
    private static Text name(final MouldedParts.Part part) {
        final Text product = GameText.of(part.productItem().getDescription());
        return switch (part.piece()) {
            case FAN_FRAME -> FAN_FRAME.with(part.era().name());
            case BEZEL -> BEZEL.with(product);
            case PUMP_COVER -> PUMP_COVER.with(product);
            case ARM_COVER -> ARM_COVER.with(product);
            case JACKET -> JACKET.with(product);
        };
    }

    /*
     * What the program calls {@code jig}: a form factor's by its name, the same in every language, "ATX board jig";
     * a Quince logic board's by the board, "Quince Logic Board (Russet 128K) jig".
     */
    private static Text name(final BoardJigs.Jig jig) {
        final FormFactor formFactor = FormFactor.byId(jig.boards());
        return formFactor != null ? FORM_JIG.with(Text.literal(formFactor.label()))
                : BOARD_JIG.with(GameText.of(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath(
                        JsComputers.MODID, "quince_board_" + jig.boards())).getDescription()));
    }

    /** A family of moulds, a list of the program. */
    public enum Kind {
        SOCKETS,
        SLOTS,
        CONNECTORS,
        FANS,
        BEZELS,
        CABLES,
        JIGS;

        /** Its name as the program's picks carry it. */
        public String serializedName() {
            return name().toLowerCase(Locale.ROOT);
        }

        /** The family of {@code name}, or none for a name of no family of moulds. */
        public static Optional<Kind> named(final String name) {
            for (final Kind kind : values()) {
                if (kind.serializedName().equals(name)) {
                    return Optional.of(kind);
                }
            }
            return Optional.empty();
        }

        /* The family a component's mould is listed in. */
        static Kind of(final BoardParts.Component component) {
            return switch (component.kind()) {
                case SOCKET -> SOCKETS;
                case MEMORY_SLOT, EXPANSION_SLOT -> SLOTS;
                case STORAGE, POWER -> CONNECTORS;
            };
        }

        /* The family a moulded part's mould is listed in. */
        static Kind of(final MouldedParts.Family family) {
            return switch (family) {
                case FANS -> FANS;
                case BEZELS -> BEZELS;
                case CABLES -> CABLES;
            };
        }
    }

    /**
     * A mould the program offers: its family, the era of the part it shapes, its item and what the program calls it,
     * "LGA 1700 socket body".
     *
     * @param kind  its family
     * @param era   the era of the part it shapes
     * @param mould its item
     * @param name  what the program calls it
     */
    public record Offer(Kind kind, Era era, Item mould, Text name) {

        /** Whether the moulder cuts it by itself, with no computer: a Vintage tool. */
        public boolean byHand() {
            return era == HardwareEra.VINTAGE;
        }
    }

    /* A mould of another mod's, by its item once the items are registered. */
    private record Added(ItemLike tool, @Nullable ItemLike part, Kind family, Era era, Text name) {
    }

    /* A mould being cut: the slot its blank stands in, the mould, and the work. */
    record Cutting(int slot, Item mould, Processing work) {
    }

    /* Each moulded part's tool, by the part, gathered the first time one is asked for, after the items registered. */
    private static final class Tools {

        static final Map<Item, Item> BY_PART = byPart();
        static final Set<Item> ALL = offers().stream().map(Offer::mould).collect(Collectors.toUnmodifiableSet());

        private static Map<Item, Item> byPart() {
            final Map<Item, Item> out = new HashMap<>();
            for (final BoardParts.Component component : BoardParts.all()) {
                out.put(component.body().get(), component.mould().get());
            }
            for (final MouldedParts.Part part : MouldedParts.all()) {
                out.put(part.item().get(), part.tool().get());
            }
            for (final Added added : ADDED) {
                if (added.part() != null) {
                    out.put(added.part().asItem(), added.tool().asItem());
                }
            }
            return Map.copyOf(out);
        }
    }
}
