/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.internet;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.jstech.computers.JsComputers;
import dev.jstech.core.state.CoreState;
import dev.jstech.core.state.ServerState;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;

/**
 * Every network's port forwarding, kept with the world for the whole server (computers/docs/design/internet.md).
 * Inside, a network's IPv4 addresses are its own and its gateway translates them on the way out, so a computer is only
 * reached over IPv4 from another network through a rule here; IPv6 addresses are global and need none.
 */
@TextHolder
public final class PortForwards {

    /** The most rules one network's gateway holds. */
    public static final int MOST_RULES = 32;
    /** The longest name a rule is given. */
    public static final int MOST_NAME = 32;

    private static final TextKey BAD_NAME = TextKey.of("jsc.ports.bad_name",
            "a rule's name is 1 to %s characters");
    private static final TextKey BAD_PORT = TextKey.of("jsc.ports.bad_port", "%s is not a port: 1 to 65535");
    private static final TextKey BAD_INSIDE = TextKey.of("jsc.ports.bad_inside",
            "%s is not a hostname: letters, digits and hyphens");
    private static final TextKey TAKEN = TextKey.of("jsc.ports.taken",
            "the rule \"%s\" already takes %s %s from outside");
    private static final TextKey TOO_MANY = TextKey.of("jsc.ports.too_many", "a gateway holds at most %s rules");
    private static final Codec<PortProtocol> PROTOCOL = Codec.STRING.comapFlatMap(
            id -> PortProtocol.byId(id).map(DataResult::success)
                    .orElseGet(() -> DataResult.error(() -> "no protocol " + id)), PortProtocol::id);
    private static final Codec<PortForward> RULE = RecordCodecBuilder.create(i -> i.group(
            Codec.STRING.fieldOf("name").forGetter(PortForward::name),
            Codec.INT.fieldOf("outside").forGetter(PortForward::outside),
            PROTOCOL.fieldOf("protocol").forGetter(PortForward::protocol),
            Codec.STRING.fieldOf("inside").forGetter(PortForward::inside),
            Codec.INT.fieldOf("inside_port").forGetter(PortForward::insidePort),
            Codec.BOOL.fieldOf("on").forGetter(PortForward::on)
    ).apply(i, PortForward::new));
    /** Every network's rules. */
    public static final ServerState<Map<NetworkUuid, List<PortForward>>> RULES = CoreState.builder(
                    ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "port_forwards"),
                    Codec.unboundedMap(UUIDUtil.STRING_CODEC.xmap(NetworkUuid::new, NetworkUuid::value),
                            RULE.listOf()), Map.<NetworkUuid, List<PortForward>>of())
            .fileName("jsc_port_forwards")
            .server();

    private PortForwards() {
    }

    /** {@code network}'s rules, in the order they were made. */
    public static List<PortForward> of(final MinecraftServer server, final NetworkUuid network) {
        return RULES.get(server).getOrDefault(network, List.of());
    }

    /** The rule in force that takes {@code outside} for {@code protocol} on {@code network}, if there is one. */
    public static Optional<PortForward> find(final MinecraftServer server, final NetworkUuid network,
                                             final int outside, final PortProtocol protocol) {
        for (final PortForward rule : of(server, network)) {
            if (rule.on() && rule.outside() == outside && rule.protocol() == protocol) {
                return Optional.of(rule);
            }
        }
        return Optional.empty();
    }

    /**
     * Where among {@code network}'s rules the one that takes {@code outside} for {@code protocol} is, in force or not;
     * -1 when none does. No two rules share both, so they tell a rule from the rest however the list has changed.
     */
    public static int placeOf(final MinecraftServer server, final NetworkUuid network, final int outside,
                              final PortProtocol protocol) {
        final List<PortForward> held = of(server, network);
        for (int i = 0; i < held.size(); i++) {
            if (held.get(i).outside() == outside && held.get(i).protocol() == protocol) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Puts {@code rule} in {@code network}'s gateway, in place of the one at {@code index} or after the rest when it is
     * -1; the reason it was refused, if it was.
     */
    public static Optional<Text> put(final MinecraftServer server, final NetworkUuid network, final int index,
                                     final PortForward rule) {
        final List<PortForward> held = new ArrayList<>(of(server, network));
        final String name = rule.name().strip();
        if (name.isEmpty() || name.length() > MOST_NAME) {
            return Optional.of(BAD_NAME.with(MOST_NAME));
        }
        if (!PortForward.valid(rule.outside())) {
            return Optional.of(BAD_PORT.with(rule.outside()));
        }
        if (!PortForward.valid(rule.insidePort())) {
            return Optional.of(BAD_PORT.with(rule.insidePort()));
        }
        final String inside = rule.inside().strip().toLowerCase(Locale.ROOT);
        if (!Hostnames.valid(inside)) {
            return Optional.of(BAD_INSIDE.with(rule.inside()));
        }
        for (int i = 0; i < held.size(); i++) {
            final PortForward other = held.get(i);
            if (i != index && other.outside() == rule.outside() && other.protocol() == rule.protocol()) {
                return Optional.of(TAKEN.with(other.name(), rule.protocol().shown(), rule.outside()));
            }
        }
        final PortForward clean = new PortForward(name, rule.outside(), rule.protocol(), inside, rule.insidePort(),
                rule.on());
        if (index >= 0 && index < held.size()) {
            held.set(index, clean);
        } else if (held.size() >= MOST_RULES) {
            return Optional.of(TOO_MANY.with(MOST_RULES));
        } else {
            held.add(clean);
        }
        store(server, network, held);
        return Optional.empty();
    }

    /** Takes the rule at {@code index} out of {@code network}'s gateway. */
    public static void remove(final MinecraftServer server, final NetworkUuid network, final int index) {
        final List<PortForward> held = new ArrayList<>(of(server, network));
        if (index >= 0 && index < held.size()) {
            held.remove(index);
            store(server, network, held);
        }
    }

    /** Lets every rule {@code network} held go: what a network that is gone leaves. */
    public static void forget(final MinecraftServer server, final NetworkUuid network) {
        if (RULES.get(server).containsKey(network)) {
            RULES.update(server, all -> {
                final Map<NetworkUuid, List<PortForward>> out = new LinkedHashMap<>(all);
                out.remove(network);
                return Map.copyOf(out);
            });
        }
    }

    private static void store(final MinecraftServer server, final NetworkUuid network,
                              final List<PortForward> rules) {
        RULES.update(server, all -> {
            final Map<NetworkUuid, List<PortForward>> out = new LinkedHashMap<>(all);
            out.put(network, List.copyOf(rules));
            return Map.copyOf(out);
        });
    }
}
