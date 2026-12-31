/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.contraption;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.jstech.computers.JsComputers;
import dev.jstech.core.state.CoreState;
import dev.jstech.core.state.ServerState;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.UnaryOperator;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;

/** What each network keeps of its contraptions: the names given them, their panels, their rules and where they went. */
public final class ContraptionBook {

    private static final Codec<ContraptionRule.Act> ACT = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf("thing").forGetter(ContraptionRule.Act::thing),
            Codec.INT.fieldOf("value").forGetter(ContraptionRule.Act::value)
    ).apply(instance, ContraptionRule.Act::new));
    private static final Codec<ContraptionRule> RULE = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf("when").forGetter(ContraptionRule::subject),
            Codec.STRING.xmap(ContraptionRule.Is::named, ContraptionRule.Is::serializedName).fieldOf("test")
                    .forGetter(ContraptionRule::test),
            Codec.INT.fieldOf("value").forGetter(ContraptionRule::value),
            ACT.listOf().fieldOf("do").forGetter(ContraptionRule::acts),
            Codec.BOOL.optionalFieldOf("on", true).forGetter(ContraptionRule::on)
    ).apply(instance, ContraptionRule::new));
    private static final Codec<Entry> ENTRY = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.optionalFieldOf("name", "").forGetter(Entry::name),
            Codec.STRING.optionalFieldOf("known", "").forGetter(Entry::known),
            Codec.STRING.optionalFieldOf("shape", "").forGetter(Entry::shape),
            Codec.LONG.optionalFieldOf("seen", 0L).forGetter(Entry::seen),
            Codec.STRING.listOf().optionalFieldOf("panel", List.of()).forGetter(Entry::panel),
            RULE.listOf().optionalFieldOf("rules", List.of()).forGetter(Entry::rules)
    ).apply(instance, Entry::new));
    private static final Codec<Map<NetworkUuid, Map<String, Entry>>> CODEC = Codec.unboundedMap(
            UUIDUtil.STRING_CODEC.xmap(NetworkUuid::new, NetworkUuid::value),
            Codec.unboundedMap(Codec.STRING, ENTRY));
    /** The contraptions of every network, each by the key that outlives its being taken apart and made again. */
    public static final ServerState<Map<NetworkUuid, Map<String, Entry>>> STATE = CoreState.builder(
                    ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "contraptions"), CODEC,
                    Map.<NetworkUuid, Map<String, Entry>>of())
            .fileName("jsc_contraptions")
            .server();
    /** The most contraptions a network remembers; past them the ones longest away are forgotten. */
    private static final int MOST = 128;
    /** The most things a panel holds. */
    public static final int MOST_ON_PANEL = 12;

    /**
     * One contraption as it is remembered.
     *
     * @param name  the name a player gave it, or empty
     * @param known what it was called and what it was when last seen
     * @param seen  the world's time it was last in reach
     * @param panel the things on its panel, by their ids
     */
    public record Entry(String name, String known, String shape, long seen, List<String> panel,
                        List<ContraptionRule> rules) {

        public static final Entry NEW = new Entry("", "", "", 0L, List.of(), List.of());

        public Entry {
            panel = List.copyOf(panel.subList(0, Math.min(MOST_ON_PANEL, panel.size())));
            rules = List.copyOf(rules.subList(0, Math.min(ContraptionRule.MOST, rules.size())));
        }

        /** What it is called: by its player, else as it was last known. */
        public String shown() {
            return this.name.isEmpty() ? this.known : this.name;
        }

        public Entry named(final String now) {
            return new Entry(now, this.known, this.shape, this.seen, this.panel, this.rules);
        }

        public Entry seen(final String knownAs, final String shapeNow, final long at) {
            return new Entry(this.name, knownAs, shapeNow, at, this.panel, this.rules);
        }

        public Entry panel(final List<String> now) {
            return new Entry(this.name, this.known, this.shape, this.seen, now, this.rules);
        }

        public Entry rules(final List<ContraptionRule> now) {
            return new Entry(this.name, this.known, this.shape, this.seen, this.panel, now);
        }

        /** With something aboard gone by another id. */
        public Entry renamed(final String was, final String now) {
            return new Entry(this.name, this.known, this.shape, this.seen, this.panel.stream().map(one ->
                    one.equals(was) ? now : one).toList(), this.rules.stream().map(rule -> rule.renamed(was, now))
                    .toList());
        }
    }

    private ContraptionBook() {
    }

    public static Map<String, Entry> of(final MinecraftServer server, final NetworkUuid network) {
        return STATE.get(server).getOrDefault(network, Map.of());
    }

    public static Optional<Entry> of(final MinecraftServer server, final NetworkUuid network, final String key) {
        return Optional.ofNullable(of(server, network).get(key));
    }

    /** Changes what is kept of a contraption, beginning it when it was never kept. */
    public static void change(final MinecraftServer server, final NetworkUuid network, final String key,
                              final UnaryOperator<Entry> how) {
        final Map<NetworkUuid, Map<String, Entry>> all = new LinkedHashMap<>(STATE.get(server));
        final Map<String, Entry> mine = new LinkedHashMap<>(all.getOrDefault(network, Map.of()));
        final Entry was = mine.getOrDefault(key, Entry.NEW);
        final Entry now = how.apply(was);
        if (now.equals(was) && mine.containsKey(key)) {
            return;
        }
        mine.put(key, now);
        if (mine.size() > MOST) {
            final List<Map.Entry<String, Entry>> oldest = new ArrayList<>(mine.entrySet());
            oldest.sort(Map.Entry.comparingByValue((one, other) -> Long.compare(one.seen(), other.seen())));
            mine.remove(oldest.getFirst().getKey());
        }
        all.put(network, mine);
        STATE.set(server, all);
    }

    /** Forgets one that will not come back. */
    public static void forget(final MinecraftServer server, final NetworkUuid network, final String key) {
        final Map<NetworkUuid, Map<String, Entry>> all = new LinkedHashMap<>(STATE.get(server));
        final Map<String, Entry> mine = new LinkedHashMap<>(all.getOrDefault(network, Map.of()));
        if (mine.remove(key) != null) {
            all.put(network, mine);
            STATE.set(server, all);
        }
    }
}
