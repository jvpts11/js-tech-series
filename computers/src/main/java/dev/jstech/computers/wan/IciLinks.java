/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.wan;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.WanGatewayBlockEntity;
import dev.jstech.computers.hardware.WanCardSpec;
import dev.jstech.computers.internet.Addresses;
import dev.jstech.computers.internet.Domains;
import dev.jstech.computers.internet.Ipv4;
import dev.jstech.computers.internet.NetworkDns;
import dev.jstech.computers.internet.OwnDomain;
import dev.jstech.core.dimension.DimensionTags;
import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.core.state.CoreState;
import dev.jstech.core.state.ServerState;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;

/**
 * The links between dimensions (computers/docs/design/internet.md). A WAN Gateway's Interdimensional Communication
 * Interface dials another network's gateway by its address: its public IPv4, its domain or its network's name. The far
 * gateway must stand in another dimension, run BorderLink, and have an interdimensional port of its own free or dialled
 * at this network. Neither end may stand in a dimension marked against such links (J's Core's
 * {@code jscore:no_interdimensional_link} tag of dimension types). Both ends must be loaded: a far gateway whose chunk
 * is not loaded is a link down.
 *
 * <p>Where each network's interdimensional gateway stands is kept with the world, so a far gateway that is not loaded
 * is still known; who dialled whom is known only while the dialling gateway runs.
 */
@TextHolder
public final class IciLinks {

    private static final TextKey NOT_SET = TextKey.of("jsc.ici.not_set",
            "Not linked: type the address or the name of a gateway's network in another dimension.");
    private static final TextKey NOBODY = TextKey.of("jsc.ici.nobody", "Nothing answers to %s.");
    private static final TextKey OWN = TextKey.of("jsc.ici.own", "%s is this network.");
    private static final TextKey NO_INTERFACE = TextKey.of("jsc.ici.no_interface",
            "%s has no Interdimensional Communication Interface.");
    private static final TextKey SAME = TextKey.of("jsc.ici.same",
            "%s is in this dimension: a long-distance line reaches it.");
    private static final TextKey BARRED = TextKey.of("jsc.ici.barred", "No interdimensional link reaches %s.");
    private static final TextKey MARKED = TextKey.of("jsc.ici.marked", "%s is marked against them.");
    private static final TextKey BARRED_HERE = TextKey.of("jsc.ici.barred_here",
            "No interdimensional link leaves %s.");
    private static final TextKey NOT_LOADED = TextKey.of("jsc.ici.not_loaded", "Link down: %s's chunk is not loaded.");
    private static final TextKey BACK = TextKey.of("jsc.ici.back", "Back when it loads (an Anchor Card keeps it).");
    private static final TextKey SILENT = TextKey.of("jsc.ici.silent",
            "Link down: %s does not answer: its interdimensional port is off, taken, or BorderLink is not running.");
    private static final TextKey LINKED = TextKey.of("jsc.ici.linked", "Linked to %s, %s, in %s");
    private static final TextKey LINKED_BY = TextKey.of("jsc.ici.linked_by", "Dialled by %s, %s, in %s");
    private static final TextKey FIGURES = TextKey.of("jsc.ici.figures", "%s it/t  ·  %s ticks an Operation  ·  %s kW");
    /** How long, in ticks, a call across a link between dimensions waits (an estimate). */
    public static final int LAG_TICKS = 20;
    /** What a link draws while it is up, at each end, in joules a tick: 1.6 kW. */
    public static final long JOULES_PER_TICK = 80L;
    private static final String KILOWATTS = "1.6";
    private static final String COM = ".com";
    private static final Codec<Place> PLACE = RecordCodecBuilder.create(i -> i.group(
            Codec.STRING.fieldOf("dimension").forGetter(Place::dimension),
            Codec.LONG.fieldOf("pos").forGetter(Place::pos),
            Codec.STRING.fieldOf("name").forGetter(Place::name)
    ).apply(i, Place::new));
    /** Where each network's interdimensional gateway last stood. */
    public static final ServerState<Map<NetworkUuid, Place>> PLACES = CoreState.builder(
                    ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "ici_places"),
                    Codec.unboundedMap(UUIDUtil.STRING_CODEC.xmap(NetworkUuid::new, NetworkUuid::value), PLACE),
                    Map.<NetworkUuid, Place>of())
            .fileName("jsc_ici_places")
            .server();
    /* Who dialled each far port this tick or the one before, per server. */
    private static final Map<MinecraftServer, Map<FarKey, Dial>> DIALS = new WeakHashMap<>();
    /* How long a dial stands without being said again. */
    private static final long STANDS_FOR = 2L;

    private IciLinks() {
    }

    /** Writes down where {@code gateway}, with an interdimensional port, stands now. */
    public static void stand(final ServerLevel level, final WanGatewayBlockEntity gateway) {
        final NetworkUuid network = gateway.networkUuid();
        if (network == null) {
            return;
        }
        final Place here = new Place(level.dimension().location().toString(), gateway.getBlockPos().asLong(),
                gateway.displayName());
        if (!here.equals(PLACES.get(level.getServer()).get(network))) {
            PLACES.update(level.getServer(), all -> {
                final Map<NetworkUuid, Place> out = new LinkedHashMap<>(all);
                out.put(network, here);
                return Map.copyOf(out);
            });
        }
    }

    /** What port {@code port} of {@code gateway}, dialling {@code target}, reaches this tick. */
    public static Outcome resolve(final ServerLevel level, final WanGatewayBlockEntity gateway, final int port,
                                  final String target) {
        final MinecraftServer server = level.getServer();
        if (target.isBlank()) {
            return Outcome.refused(NOT_SET.text(), Text.EMPTY);
        }
        if (DimensionTags.barsInterdimensionalLinks(level)) {
            return Outcome.refused(BARRED_HERE.with(DimensionNames.of(level.dimension())), Text.EMPTY);
        }
        final Optional<NetworkUuid> found = networkOf(server, target);
        if (found.isEmpty()) {
            return Outcome.refused(NOBODY.with(target), Text.EMPTY);
        }
        if (found.get().equals(gateway.networkUuid())) {
            return Outcome.refused(OWN.with(target), Text.EMPTY);
        }
        final Place place = PLACES.get(server).get(found.get());
        final ServerLevel farLevel = place == null ? null : server.getLevel(ResourceKey.create(Registries.DIMENSION,
                ResourceLocation.parse(place.dimension())));
        if (place == null || farLevel == null) {
            return Outcome.refused(NO_INTERFACE.with(target), Text.EMPTY);
        }
        if (DimensionTags.barsInterdimensionalLinks(farLevel)) {
            final Text there = DimensionNames.of(farLevel.dimension());
            return Outcome.refused(BARRED.with(there), MARKED.with(capital(there)));
        }
        if (farLevel == level) {
            return Outcome.refused(SAME.with(place.name()), Text.EMPTY);
        }
        if (!(Loaded.blockEntity(farLevel, place.blockPos()) instanceof WanGatewayBlockEntity far)
                || !found.get().equals(far.networkUuid())) {
            return Outcome.down(NOT_LOADED.with(place.name()), BACK.text());
        }
        final int farPort = answeringPort(far, gateway.networkUuid());
        if (farPort < 0) {
            return Outcome.down(SILENT.with(far.displayName()), Text.EMPTY);
        }
        final String address = Addresses.publicOf(server, found.get()).map(Ipv4::toString).orElse("");
        return Outcome.linked(far, farLevel, farPort, LINKED.with(far.displayName(), address,
                DimensionNames.of(farLevel.dimension())), figures(gateway));
    }

    /** Says that {@code gateway}'s port {@code port} dialled {@code far}'s port {@code farPort} this tick. */
    public static void dialled(final ServerLevel level, final WanGatewayBlockEntity gateway, final int port,
                               final ServerLevel farLevel, final WanGatewayBlockEntity far, final int farPort) {
        final String address = gateway.networkUuid() == null ? "" : Addresses.publicOf(level.getServer(),
                gateway.networkUuid()).map(Ipv4::toString).orElse("");
        DIALS.computeIfAbsent(level.getServer(), ignored -> new HashMap<>()).put(
                new FarKey(farLevel.dimension(), far.getBlockPos().asLong(), farPort),
                new Dial(gateway.networkUuid(), gateway.displayName(), address, level.dimension(), port,
                        level.getGameTime()));
    }

    /** Who dialled port {@code port} of {@code gateway} lately, if anyone still does. */
    public static Optional<Dial> dialOf(final ServerLevel level, final WanGatewayBlockEntity gateway, final int port) {
        final Map<FarKey, Dial> dials = DIALS.get(level.getServer());
        if (dials == null) {
            return Optional.empty();
        }
        final FarKey key = new FarKey(level.dimension(), gateway.getBlockPos().asLong(), port);
        final Dial dial = dials.get(key);
        if (dial == null) {
            return Optional.empty();
        }
        if (level.getGameTime() - dial.tick() > STANDS_FOR) {
            // Nobody dials it any more: what was written down of the last dial goes.
            dials.remove(key);
            return Optional.empty();
        }
        return Optional.of(dial);
    }

    /** The lines BorderLink shows of a port {@code dial} dialled. */
    public static Text dialledLine(final Dial dial) {
        return LINKED_BY.with(dial.gateway(), dial.address(), DimensionNames.of(dial.dimension()));
    }

    /** What a link carries, waits and draws, as BorderLink's second line says it. */
    public static Text figures(final WanGatewayBlockEntity gateway) {
        return figures(Math.min(gateway.capacity(), WanCardSpec.INTERDIMENSIONAL_ITEMS_PER_TICK));
    }

    /** The same, for a link carrying {@code itemsPerTick}. */
    public static Text figures(final long itemsPerTick) {
        return FIGURES.with(itemsPerTick, LAG_TICKS, KILOWATTS);
    }

    /** BorderLink's first line of a link up to the gateway {@code gateway} at {@code address} in {@code where}. */
    public static Text linkedTo(final String gateway, final String address, final ResourceKey<Level> where) {
        return LINKED.with(gateway, address, DimensionNames.of(where));
    }

    /** BorderLink's two lines of a link down because the far gateway {@code gateway} is not loaded. */
    public static List<Text> notLoaded(final String gateway) {
        return List.of(NOT_LOADED.with(gateway), BACK.text());
    }

    /** BorderLink's two lines of a dial refused because {@code there} is marked against links between dimensions. */
    public static List<Text> barred(final ResourceKey<Level> there) {
        final Text named = DimensionNames.of(there);
        return List.of(BARRED.with(named), MARKED.with(capital(named)));
    }

    /*
     * The network {@code target} names: a public IPv4, a domain, a network's name with or without .com, or the domain a
     * network nobody named answers to, net- and six characters of its identity, as its DNS gives it.
     */
    private static Optional<NetworkUuid> networkOf(final MinecraftServer server, final String target) {
        final String typed = target.strip().toLowerCase(Locale.ROOT);
        final Optional<Ipv4> address = Ipv4.parse(typed);
        if (address.isPresent()) {
            return byPublicAddress(server, address.get());
        }
        return byOwnDomain(server, typed).or(() -> byName(server, typed)).or(() -> byZone(server, typed));
    }

    /* The network whose public IPv4 is {@code address}. */
    private static Optional<NetworkUuid> byPublicAddress(final MinecraftServer server, final Ipv4 address) {
        for (final NetworkUuid network : Addresses.BOOKS.get(server).networks().keySet()) {
            if (Addresses.publicOf(server, network).filter(address::equals).isPresent()) {
                return Optional.of(network);
            }
        }
        return Optional.empty();
    }

    /* The network that added the domain {@code typed} of its own. */
    private static Optional<NetworkUuid> byOwnDomain(final MinecraftServer server, final String typed) {
        for (final Map.Entry<NetworkUuid, List<OwnDomain>> entry : Domains.DOMAINS.get(server).entrySet()) {
            if (entry.getValue().stream().anyMatch(domain -> domain.name().equalsIgnoreCase(typed))) {
                return Optional.of(entry.getKey());
            }
        }
        return Optional.empty();
    }

    /* The network called {@code typed}, with or without the .com its name gives it. */
    private static Optional<NetworkUuid> byName(final MinecraftServer server, final String typed) {
        return NetworkNames.holder(server, typed.endsWith(COM) ? typed.substring(0, typed.length() - COM.length())
                : typed);
    }

    /* A network nobody named, by the domain its DNS gives it; only one with an interface somewhere can answer. */
    private static Optional<NetworkUuid> byZone(final MinecraftServer server, final String typed) {
        for (final NetworkUuid placed : PLACES.get(server).keySet()) {
            if (NetworkDns.zone(server, placed).equals(typed)) {
                return Optional.of(placed);
            }
        }
        return Optional.empty();
    }

    /* The far gateway's interdimensional port that answers {@code caller}: on, free or dialling it; -1 for none. */
    private static int answeringPort(final WanGatewayBlockEntity far, final NetworkUuid caller) {
        if (!BorderLink.running(far)) {
            return -1;
        }
        final List<WanCardSpec> cards = far.wanCards();
        for (int port = 1; port <= cards.size(); port++) {
            if (!cards.get(port - 1).interdimensional() || !far.portSettings(port).on()) {
                continue;
            }
            final String dials = far.iciTarget(port);
            final MinecraftServer server = far.getLevel() == null ? null : far.getLevel().getServer();
            if (dials.isEmpty() || server != null && networkOf(server, dials).map(caller::equals).orElse(false)) {
                return port;
            }
        }
        return -1;
    }

    private static Text capital(final Text text) {
        final String english = text.english();
        return english.isEmpty() ? text : Text.literal(english.substring(0, 1).toUpperCase(Locale.ROOT)
                + english.substring(1));
    }

    /**
     * Where a network's interdimensional gateway stands.
     *
     * @param dimension its dimension
     * @param pos       its position, packed
     * @param name      what it is called, for when it is not loaded
     */
    public record Place(String dimension, long pos, String name) {

        /** Its position. */
        public BlockPos blockPos() {
            return BlockPos.of(pos);
        }
    }

    /**
     * A far port dialled.
     *
     * @param network   the dialling network
     * @param gateway   the dialling gateway's name
     * @param address   the dialling network's public address
     * @param dimension where the dialling gateway stands
     * @param port      its port
     * @param tick      the game tick it last dialled at
     */
    public record Dial(NetworkUuid network, String gateway, String address, ResourceKey<Level> dimension, int port,
                       long tick) {
    }

    /* A far port, by its gateway's dimension and position. */
    private record FarKey(ResourceKey<Level> dimension, long pos, int port) {
    }

    /**
     * What a dial reaches this tick: the far gateway and its port when linked, or why not, and whether that is a link
     * down (its far end silent) or no link at all.
     *
     * @param far       the far gateway, when linked
     * @param farLevel  its dimension, when linked
     * @param farPort   its port, when linked
     * @param down      whether a link stands but its far end does not answer now
     * @param first     BorderLink's first line about the port
     * @param second    its second line
     */
    public record Outcome(WanGatewayBlockEntity far, ServerLevel farLevel, int farPort, boolean down, Text first,
                          Text second) {

        static Outcome refused(final Text first, final Text second) {
            return new Outcome(null, null, -1, false, first, second);
        }

        static Outcome down(final Text first, final Text second) {
            return new Outcome(null, null, -1, true, first, second);
        }

        static Outcome linked(final WanGatewayBlockEntity far, final ServerLevel farLevel, final int farPort,
                              final Text first, final Text second) {
            return new Outcome(far, farLevel, farPort, false, first, second);
        }

        /** Whether the dial reaches a far gateway that answers. */
        public boolean linked() {
            return far != null;
        }
    }
}
