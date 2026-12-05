/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql;

import dev.jstech.computers.program.iql.IqlLexer.Token;
import dev.jstech.computers.program.iql.IqlLexer.Type;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;

/**
 * A statement that sets one of J's Computers' blocks for other mods, or asks of them (computers/docs/design/
 * implementation.md, "Create"). Pure, so it is tested without the game; the Mainframe that runs it finds the blocks
 * among those its network's computers have and acts on them.
 *
 * <pre>
 * SET ROTATION 'North lift' DRIVE 64 2048
 * SET ROTATION 'North lift' READ
 * UPDATE create_trains SET held = yes WHERE train = 'Ore Express'
 * UPDATE create_trains SET at_platform = no WHERE train = 'Ore Express'
 * UPDATE create_schedule SET what = 'Smeltery' WHERE train = 'Ore Express' AND entry = 2
 * ORDER 64 'Copper Ingot' FROM CREATE
 * ORDER 64 'Copper Ingot' FROM CREATE VIA 'Depot uplink'
 * SET UPLINK 'Depot uplink' KEEP 64
 * SET UPLINK 'Depot uplink' ORDERS REFUSE
 * SET UPLINK 'Depot uplink' CRAFTS OFF
 * </pre>
 */
public sealed interface IqlDeviceStatement {

    /** The trains' table, which an UPDATE holds a train in or sends on. */
    String TRAINS = "create_trains";
    /** The schedules' table, which an UPDATE points a journey at another station in. */
    String SCHEDULE = "create_schedule";

    /** Whether {@code input} is one of these statements, which this reads rather than the action parser. */
    static boolean isDevice(final String input) {
        final List<Token> tokens = IqlLexer.lex(input == null ? "" : input);
        if (tokens.size() < 2) {
            return false;
        }
        return word(tokens.get(0), "SET") && (word(tokens.get(1), "ROTATION") || word(tokens.get(1), "UPLINK"))
                || word(tokens.get(0), "UPDATE") && (word(tokens.get(1), TRAINS) || word(tokens.get(1), SCHEDULE))
                || word(tokens.get(0), "ORDER");
    }

    /** Reads one of these statements. */
    static IqlDeviceStatement parse(final String input) {
        final List<Token> tokens = IqlLexer.lex(input == null ? "" : input);
        if (word(tokens.get(0), "ORDER")) {
            return Order.read(tokens);
        }
        if (word(tokens.get(1), "ROTATION")) {
            return SetRotation.read(tokens);
        }
        if (word(tokens.get(1), "UPLINK")) {
            return SetUplink.read(tokens);
        }
        if (word(tokens.get(1), TRAINS)) {
            return UpdateTrains.read(tokens);
        }
        return UpdateSchedule.read(tokens);
    }

    private static boolean word(final Token token, final String keyword) {
        return token.type() == Type.WORD && token.text().equalsIgnoreCase(keyword);
    }

    private static long number(final Token token, final boolean negative) {
        if (token.type() != Type.NUMBER) {
            throw IqlError.of(IqlError.NOT_A_NUMBER, token.text());
        }
        try {
            final long value = Long.parseLong(token.text());
            return negative ? -value : value;
        } catch (final NumberFormatException notWhole) {
            throw IqlError.of(IqlError.NOT_A_NUMBER, token.text());
        }
    }

    /* Yes or no, as IQL writes a flag: yes, no, true, false, on, off. */
    private static boolean flag(final Token token) {
        return switch (token.text().toLowerCase(Locale.ROOT)) {
            case "yes", "true", "on" -> true;
            case "no", "false", "off" -> false;
            default -> throw IqlError.of(IqlError.NOT_A_FLAG, token.text());
        };
    }

    /* The WHERE that may end an UPDATE from {@code at}: none when the statement ends there. */
    private static @Nullable IIqlCondition whereOf(final List<Token> tokens, final int at) {
        if (at == tokens.size()) {
            return null;
        }
        if (!word(tokens.get(at), "WHERE")) {
            throw IqlError.of(IqlError.UNEXPECTED_TOKEN, tokens.get(at).text());
        }
        final IqlConditionParser condition = new IqlConditionParser(tokens, at + 1);
        final IIqlCondition where = condition.parseCondition();
        if (condition.position() != tokens.size()) {
            throw IqlError.of(IqlError.UNEXPECTED_TOKEN, tokens.get(condition.position()).text());
        }
        return where;
    }

    private static void ends(final List<Token> tokens, final int used) {
        if (tokens.size() > used) {
            throw IqlError.of(IqlError.UNEXPECTED_TOKEN, tokens.get(used).text());
        }
    }

    /**
     * {@code SET ROTATION}: makes the Rotational Interface named {@code target} drive its shaft at {@code rpm} giving
     * {@code capacity} su, or read.
     *
     * @param capacity the stress capacity it gives, or -1 to keep the one it has
     */
    record SetRotation(String target, boolean drive, int rpm, long capacity) implements IqlDeviceStatement {

        static SetRotation read(final List<Token> tokens) {
            if (tokens.size() < 4) {
                throw IqlError.of(IqlError.ROTATION_NEEDS_MODE);
            }
            final String name = tokens.get(2).text();
            if (word(tokens.get(3), "READ")) {
                ends(tokens, 4);
                return new SetRotation(name, false, 0, -1);
            }
            if (!word(tokens.get(3), "DRIVE") || tokens.size() < 5) {
                throw IqlError.of(IqlError.ROTATION_NEEDS_MODE);
            }
            int at = 4;
            final boolean minus = tokens.get(at).text().equals("-");
            if (minus) {
                at++;
            }
            if (at >= tokens.size()) {
                throw IqlError.of(IqlError.ROTATION_NEEDS_MODE);
            }
            final long rpm = number(tokens.get(at), minus);
            if (Math.abs(rpm) > 256) {
                throw IqlError.of(IqlError.NOT_A_SPEED, tokens.get(at).text());
            }
            at++;
            long capacity = -1;
            if (at < tokens.size()) {
                capacity = number(tokens.get(at), false);
                at++;
            }
            ends(tokens, at);
            return new SetRotation(name, true, (int) rpm, capacity);
        }
    }

    /**
     * {@code UPDATE create_trains}: holds the trains its WHERE keeps at their platform or lets them go, or sends them
     * on from it.
     *
     * @param held whether to hold them; null when it sends them on
     */
    record UpdateTrains(@Nullable Boolean held, @Nullable IIqlCondition where) implements IqlDeviceStatement {

        /** Whether it sends the trains on: {@code SET at_platform = no}. */
        public boolean sends() {
            return held == null;
        }

        static UpdateTrains read(final List<Token> tokens) {
            if (tokens.size() < 6 || !word(tokens.get(2), "SET") || !tokens.get(4).text().equals("=")) {
                throw IqlError.of(IqlError.TRAINS_NEEDS_SET);
            }
            final boolean value = flag(tokens.get(5));
            if (word(tokens.get(3), "held")) {
                return new UpdateTrains(value, whereOf(tokens, 6));
            }
            if (word(tokens.get(3), "at_platform") && !value) {
                return new UpdateTrains(null, whereOf(tokens, 6));
            }
            throw IqlError.of(IqlError.TRAINS_NEEDS_SET);
        }
    }

    /** {@code UPDATE create_schedule}: points the journeys its WHERE keeps at the station {@code station}. */
    record UpdateSchedule(String station, @Nullable IIqlCondition where) implements IqlDeviceStatement {

        static UpdateSchedule read(final List<Token> tokens) {
            if (tokens.size() < 6 || !word(tokens.get(2), "SET") || !word(tokens.get(3), "what")
                    || !tokens.get(4).text().equals("=") || tokens.get(5).type() != Type.STRING) {
                throw IqlError.of(IqlError.SCHEDULE_NEEDS_WHAT);
            }
            return new UpdateSchedule(tokens.get(5).text(), whereOf(tokens, 6));
        }
    }

    /**
     * {@code ORDER}: orders {@code amount} of the item {@code item}, by its name or its id, from Create's logistics
     * network through a Logistics Uplink of the network, the one named {@code via} or the first.
     */
    record Order(long amount, String item, @Nullable String via) implements IqlDeviceStatement {

        static Order read(final List<Token> tokens) {
            if (tokens.size() < 5 || !word(tokens.get(3), "FROM") || !word(tokens.get(4), "CREATE")) {
                throw IqlError.of(IqlError.ORDER_NEEDS_FROM);
            }
            final long amount = number(tokens.get(1), false);
            if (amount <= 0) {
                throw IqlError.of(IqlError.NOT_A_NUMBER, tokens.get(1).text());
            }
            final String item = tokens.get(2).text();
            if (tokens.size() == 5) {
                return new Order(amount, item, null);
            }
            if (tokens.size() != 7 || !word(tokens.get(5), "VIA")) {
                throw IqlError.of(IqlError.UNEXPECTED_TOKEN, tokens.get(5).text());
            }
            return new Order(amount, item, tokens.get(6).text());
        }
    }

    /**
     * {@code SET UPLINK}: sets one of the Logistics Uplink {@code target}'s settings: how many of each item it keeps
     * from Create ({@code KEEP}), whether it takes Create's orders ({@code ORDERS}), or whether the network's crafts
     * may order from Create through it ({@code CRAFTS}).
     */
    record SetUplink(String target, Setting setting, long value) implements IqlDeviceStatement {

        /** The settings an uplink has. */
        public enum Setting { KEEP, ORDERS, CRAFTS }

        static SetUplink read(final List<Token> tokens) {
            if (tokens.size() != 5) {
                throw IqlError.of(IqlError.UPLINK_NEEDS_SETTING);
            }
            final String name = tokens.get(2).text();
            final Token value = tokens.get(4);
            return switch (tokens.get(3).text().toUpperCase(Locale.ROOT)) {
                case "KEEP" -> new SetUplink(name, Setting.KEEP, number(value, false));
                case "ORDERS" -> {
                    if (word(value, "TAKE")) {
                        yield new SetUplink(name, Setting.ORDERS, 1);
                    }
                    if (word(value, "REFUSE")) {
                        yield new SetUplink(name, Setting.ORDERS, 0);
                    }
                    throw IqlError.of(IqlError.UPLINK_NEEDS_SETTING);
                }
                case "CRAFTS" -> new SetUplink(name, Setting.CRAFTS, flag(value) ? 1 : 0);
                default -> throw IqlError.of(IqlError.UPLINK_NEEDS_SETTING);
            };
        }
    }
}
