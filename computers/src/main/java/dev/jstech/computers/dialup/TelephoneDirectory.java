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
import dev.jstech.computers.hardware.ModemCardSpec;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.core.state.CoreState;
import dev.jstech.core.state.ServerState;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.BlockPos;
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
     * among them is now: the computer at {@code pos}. Called whenever a computer's parts change.
     */
    public static void seat(final ServerLevel level, final BlockPos pos, final ItemStackHandler slots) {
        for (int slot = 0; slot < slots.getSlots(); slot++) {
            final ItemStack stack = slots.getStackInSlot(slot);
            if (stack.isEmpty() || !(HardwareRegistry.card(stack) instanceof ModemCardSpec)) {
                continue;
            }
            String number = stack.getOrDefault(ComputingComponents.MODEM_NUMBER.get(), "");
            if (!TelephoneNumbers.valid(number)) {
                number = handOut(level);
                stack.set(ComputingComponents.MODEM_NUMBER.get(), number);
            }
            final Line here = new Line(level.dimension().location().toString(), pos.asLong());
            final String key = TelephoneNumbers.digits(number);
            if (!here.equals(DIRECTORY.get(level.getServer()).lines().get(key))) {
                DIRECTORY.update(level.getServer(), book -> book.withLine(key, here));
            }
        }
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
