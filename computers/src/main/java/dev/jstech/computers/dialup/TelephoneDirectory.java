/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.dialup;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.hardware.ModemCardSpec;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.core.state.CoreState;
import dev.jstech.core.state.ServerState;
import dev.jstech.core.util.Loaded;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * The world's telephone directory (computers/docs/design/internet.md): the next number to give, and where each modem
 * that was given one was last put in, so a dialled number finds its computer. The telephone network is the world's: no
 * cable, any modem in the same dimension.
 */
public final class TelephoneDirectory {

    private static final Codec<Line> LINE = RecordCodecBuilder.create(i -> i.group(
            Codec.STRING.fieldOf("dimension").forGetter(Line::dimension),
            Codec.LONG.fieldOf("pos").forGetter(Line::pos)
    ).apply(i, Line::new));
    private static final Codec<Book> BOOK = RecordCodecBuilder.create(i -> i.group(
            Codec.INT.fieldOf("next").forGetter(Book::next),
            Codec.unboundedMap(Codec.STRING, LINE).fieldOf("lines").forGetter(Book::lines)
    ).apply(i, Book::new));
    /** The directory of the whole server. */
    public static final ServerState<Book> DIRECTORY = CoreState.builder(
                    ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "telephone_directory"), BOOK,
                    new Book(TelephoneNumbers.FIRST, Map.of()))
            .fileName("jsc_telephone")
            .server();

    private TelephoneDirectory() {
    }

    /**
     * Gives each modem card among {@code slots} with no number yet the next one, and writes down where every modem
     * among them is now: the computer at {@code pos}. A card copied with its number (a creative player's middle click)
     * while the other is in a computer is given one of its own, so a number rings at one computer alone. Called
     * whenever a computer's parts change, and as a computer first runs where it stands, since one moved whole by a
     * contraption or a moving structure changes no part of its own.
     *
     * @return whether a card was given a number, which the computer then has to save
     */
    public static boolean seat(final ServerLevel level, final BlockPos pos, final ItemStackHandler slots) {
        final Line here = new Line(level.dimension().location().toString(), pos.asLong());
        final Set<String> seated = new HashSet<>();
        boolean given = false;
        for (int slot = 0; slot < slots.getSlots(); slot++) {
            final ItemStack stack = slots.getStackInSlot(slot);
            if (!isModem(stack)) {
                continue;
            }
            String number = numberOf(stack);
            if (!TelephoneNumbers.valid(number) || seated.contains(TelephoneNumbers.digits(number))
                    || ringsElsewhere(level, here, number)) {
                number = handOut(level);
                stack.set(ComputingComponents.MODEM_NUMBER.get(), number);
                given = true;
            }
            final String key = TelephoneNumbers.digits(number);
            seated.add(key);
            if (!here.equals(DIRECTORY.get(level.getServer()).lines().get(key))) {
                DIRECTORY.update(level.getServer(), book -> book.withLine(key, here));
            }
        }
        return given;
    }

    /** Where the modem answering {@code number} was last put in, if any was given it. */
    public static Optional<Line> find(final ServerLevel level, final String number) {
        return Optional.ofNullable(DIRECTORY.get(level.getServer()).lines().get(TelephoneNumbers.digits(number)));
    }

    private static String handOut(final ServerLevel level) {
        final int n = DIRECTORY.get(level.getServer()).next();
        DIRECTORY.update(level.getServer(), book -> new Book(book.next() + 1, book.lines()));
        return TelephoneNumbers.format(n);
    }

    /*
     * Whether the directory has {@code number} at a computer other than the one at {@code here}, loaded now, which
     * still holds the modem of that number. A place that is not loaded is taken for one the modem was carried off
     * from, in its computer: a modem keeps its number wherever it goes.
     */
    private static boolean ringsElsewhere(final ServerLevel level, final Line here, final String number) {
        final Line line = DIRECTORY.get(level.getServer()).lines().get(TelephoneNumbers.digits(number));
        if (line == null || line.equals(here)) {
            return false;
        }
        final ResourceLocation dimension = ResourceLocation.tryParse(line.dimension());
        final ServerLevel there = dimension == null ? null
                : level.getServer().getLevel(ResourceKey.create(Registries.DIMENSION, dimension));
        return there != null && Loaded.blockEntity(there, line.blockPos()) instanceof AbstractComputerBlockEntity other
                && holds(other.getHardware(), number);
    }

    private static boolean holds(final ItemStackHandler slots, final String number) {
        for (int slot = 0; slot < slots.getSlots(); slot++) {
            final ItemStack stack = slots.getStackInSlot(slot);
            if (isModem(stack) && TelephoneNumbers.same(numberOf(stack), number)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isModem(final ItemStack stack) {
        return !stack.isEmpty() && HardwareRegistry.card(stack) instanceof ModemCardSpec;
    }

    private static String numberOf(final ItemStack stack) {
        return stack.getOrDefault(ComputingComponents.MODEM_NUMBER.get(), "");
    }

    /**
     * Where a modem was last put in.
     *
     * @param dimension the dimension of the computer it is in
     * @param pos       the computer's position, packed
     */
    public record Line(String dimension, long pos) {

        /** The computer's position. */
        public BlockPos blockPos() {
            return BlockPos.of(pos);
        }
    }

    /**
     * The directory as kept.
     *
     * @param next  the next number to give, counted from {@link TelephoneNumbers#FIRST}
     * @param lines where each number's modem was last put in, by the number's digits
     */
    public record Book(int next, Map<String, Line> lines) {

        public Book {
            lines = Map.copyOf(lines);
        }

        Book withLine(final String number, final Line line) {
            final Map<String, Line> out = new LinkedHashMap<>(lines);
            out.put(number, line);
            return new Book(next, out);
        }
    }
}
