/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.paradox;

import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.client.os.ParadoxAnswers;
import dev.jstech.computers.crafting.BenchRecipes;
import dev.jstech.computers.crafting.CraftingPattern;
import dev.jstech.computers.crafting.MachineTimes;
import dev.jstech.computers.crafting.NetworkCraftOperation;
import dev.jstech.computers.crafting.NetworkRecipe;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.operation.payload.PatternStudioPayloads;
import dev.jstech.computers.operation.payload.network.NetworkLookup;
import dev.jstech.computers.operation.payload.network.NetworkMapPayloads;
import dev.jstech.computers.operation.payload.network.NetworkPayloads;
import dev.jstech.computers.operation.payload.network.NetworkPulsePayloads;
import dev.jstech.computers.operation.payload.NetworkMapPayload;
import dev.jstech.computers.operation.payload.terminal.TerminalHosts;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.paradox.NetworkCables;
import dev.jstech.computers.paradox.NetworkRacks;
import dev.jstech.computers.paradox.PlanBuild;
import dev.jstech.computers.paradox.PlanFloor;
import dev.jstech.computers.paradox.PlanLoaders;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.computers.wan.FederatedSupply;
import dev.jstech.core.text.CountText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.jetbrains.annotations.Nullable;

/**
 * What Visual Paradox asks of the network the computer it is open on belongs to: what a plan goes by, the plan sent
 * into its machines, what a drawing lacks made, and the network itself read to be drawn.
 */
@TextHolder
public final class ParadoxPayloads {

    private static final TextKey NO_NETWORK = TextKey.of("jsc.paradox.sent.no_network",
            "This computer is on no network with a running Mainframe");
    private static final TextKey BOTH = TextKey.of("jsc.paradox.sent.both", "%s, %s");
    private static final CountText LOADED = new CountText(TextKey.of("jsc.paradox.sent.loaded.one",
            "%s machine took a recipe"), TextKey.of("jsc.paradox.sent.loaded", "%s machines took a recipe"));
    private static final CountText MADE = new CountText(TextKey.of("jsc.paradox.sent.made.one", "%s job made"),
            TextKey.of("jsc.paradox.sent.made", "%s jobs made"));
    private static final TextKey WAITS = TextKey.of("jsc.paradox.sent.waits",
            "%s; the jobs start once every machine is in");
    private static final CountText FILES = new CountText(TextKey.of("jsc.paradox.sent.files.one",
            "%s .craft file written"), TextKey.of("jsc.paradox.sent.files", "%s .craft files written"));
    private static final TextKey NO_FILES = TextKey.of("jsc.paradox.sent.no_files",
            "This computer's disk took none of the files");
    /* How long after it came in a machine is still told of. */
    private static final int LATELY = 1_200;

    private ParadoxPayloads() {
    }

    /** Registers the payloads this class handles. */
    public static void register(final PayloadRegistrar registrar) {
        ComputerAccess.accept(registrar, RequestParadoxFactsPayload.TYPE, RequestParadoxFactsPayload.STREAM_CODEC,
                ComputerAccess.machineOrFace(RequestParadoxFactsPayload::host), ParadoxPayloads::facts);
        ComputerAccess.accept(registrar, RequestParadoxNetworkPayload.TYPE, RequestParadoxNetworkPayload.STREAM_CODEC,
                ComputerAccess.machineOrFace(RequestParadoxNetworkPayload::host), ParadoxPayloads::network);
        ComputerAccess.accept(registrar, ParadoxSendPayload.TYPE, ParadoxSendPayload.STREAM_CODEC,
                ComputerAccess.machineOrFace(ParadoxSendPayload::host), ParadoxPayloads::send);
        ComputerAccess.accept(registrar, ParadoxBuildPayload.TYPE, ParadoxBuildPayload.STREAM_CODEC,
                ComputerAccess.machineOrFace(ParadoxBuildPayload::host), ParadoxPayloads::build);
        registrar.playToClient(ParadoxFactsPayload.TYPE, ParadoxFactsPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> ParadoxAnswers.facts(payload)));
        registrar.playToClient(ParadoxNetworkPayload.TYPE, ParadoxNetworkPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> ParadoxAnswers.network(payload)));
        registrar.playToClient(ParadoxSentPayload.TYPE, ParadoxSentPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> ParadoxAnswers.sent(payload)));
        registrar.playToClient(ParadoxMissingPayload.TYPE, ParadoxMissingPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> ParadoxAnswers.missing(payload)));
    }

    @Nullable
    private static MainframeBlockEntity mainframeOf(final ServerLevel level, final IHostAddress host) {
        final IComputerTerminalHost at = TerminalHosts.shown(level, host);
        return at == null || at.networkUuid() == null ? null : NetworkLookup.resolveMainframe(level, at.networkUuid());
    }

    private static void facts(final RequestParadoxFactsPayload payload, final ServerPlayer player,
                              final ServerLevel level) {
        PacketDistributor.sendToPlayer(player, told(level, payload));
    }

    /** What the network the computer is on has of what a drawing asked for. */
    public static ParadoxFactsPayload told(final ServerLevel level, final RequestParadoxFactsPayload payload) {
        final MainframeBlockEntity mainframe = mainframeOf(level, payload.host());
        if (mainframe == null || mainframe.networkUuid() == null) {
            return new ParadoxFactsPayload(payload.host(), "", Map.of(), Map.of(), Map.of(), List.of(),
                    ParadoxFactsPayload.Arrival.NONE, false);
        }
        final NetworkUuid network = mainframe.networkUuid();
        final Map<StorageKey, Long> all = mainframe.networkIndex().snapshot();
        final Map<String, Long> stock = new HashMap<>();
        for (final String thing : payload.things()) {
            final StorageKey key = StorageKey.byId(thing);
            stock.put(thing, key == null ? 0L : all.getOrDefault(key, 0L));
        }
        final Map<String, ParadoxFactsPayload.Runs> recipes = new HashMap<>();
        for (final String recipe : payload.recipes()) {
            final MachineTimes.Told times = MachineTimes.of(level.getServer(), network, recipe, level.getGameTime());
            final List<Float> spans = new ArrayList<>();
            for (final float span : times.spans()) {
                spans.add(span);
            }
            recipes.put(recipe, new ParadoxFactsPayload.Runs(times.runs(), (float) (times.ticks() / 20.0), spans));
        }
        final List<ParadoxFactsPayload.Offer> offers = new ArrayList<>();
        for (final FederatedSupply.Source source : FederatedSupply.offer(mainframe).sources()) {
            for (final String thing : payload.things()) {
                final StorageKey key = StorageKey.byId(thing);
                final long there = key == null ? 0L : source.stock().getOrDefault(key, 0L);
                if (there > 0L) {
                    offers.add(new ParadoxFactsPayload.Offer(thing, source.name(), there));
                }
            }
        }
        final PlanLoaders.Arrival last = PlanLoaders.lastIn(level.getServer(), network, payload.plan());
        return new ParadoxFactsPayload(payload.host(), NetworkLookup.networkLabel(level, network),
                PlanFloor.of(level, network).counts(), stock, recipes, offers,
                last == null || level.getGameTime() - last.at() > LATELY ? ParadoxFactsPayload.Arrival.NONE
                        : new ParadoxFactsPayload.Arrival(last.machine(), last.count(), last.needed()),
                PlanLoaders.kept(level.getServer(), network, payload.plan()) != null);
    }

    private static void network(final RequestParadoxNetworkPayload payload, final ServerPlayer player,
                                final ServerLevel level) {
        final MainframeBlockEntity mainframe = mainframeOf(level, payload.host());
        if (mainframe != null && mainframe.networkUuid() != null) {
            PacketDistributor.sendToPlayer(player, read(level, payload.host(), mainframe));
        }
    }

    /** The network {@code mainframe} runs, as a drawing takes it. */
    public static ParadoxNetworkPayload read(final ServerLevel level, final IHostAddress host,
                                             final MainframeBlockEntity mainframe) {
        final NetworkMapPayload map = NetworkMapPayloads.build(level, mainframe);
        return new ParadoxNetworkPayload(host, NetworkPayloads.collectNetworkManager(level, mainframe), map,
                NetworkPulsePayloads.build(level, mainframe, ""),
                NetworkCables.of(level, mainframe.networkUuid(), map.nodes()),
                new ParadoxNetworkPayload.Room(NetworkRacks.of(level, mainframe.networkUuid()),
                        (int) mainframe.liveOperations().stream().filter(NetworkCraftOperation.class::isInstance)
                                .count()));
    }

    private static void send(final ParadoxSendPayload payload, final ServerPlayer player, final ServerLevel level) {
        PacketDistributor.sendToPlayer(player, sent(level, payload));
    }

    /** Sends a plan into the machines of the network, or only tells what that would come to. */
    public static ParadoxSentPayload sent(final ServerLevel level, final ParadoxSendPayload payload) {
        final MainframeBlockEntity mainframe = mainframeOf(level, payload.host());
        if (mainframe == null || mainframe.networkUuid() == null) {
            return new ParadoxSentPayload(payload.host(), "", false, NO_NETWORK.text(), List.of());
        }
        final NetworkUuid network = mainframe.networkUuid();
        final PlanFloor floor = PlanFloor.of(level, network);
        final boolean really = payload.how().really();
        final List<ParadoxSentPayload.Row> rows = new ArrayList<>();
        final Map<String, Integer> counts = floor.counts();
        boolean allIn = true;
        int took = 0;
        for (final ParadoxSendPayload.Recipe one : payload.recipes()) {
            // A bench's recipe is taken only as the game itself makes it, whatever a player's game says it gives.
            final CraftingPattern bench = one.recipe().bench().map(told -> BenchRecipes.real(level, told)).orElse(null);
            final PlanFloor.Outcome out = one.recipe().bench().isPresent()
                    && (bench == null || bench.result().isEmpty()) ? new PlanFloor.Outcome(0, 0, 0, 0, 0, "")
                    : floor.put(one.machines(), bench == null ? one.recipe() : NetworkRecipe.ofBench(bench),
                            really && !payload.how().files());
            took += out.takes();
            allIn &= one.machines().stream().mapToInt(item -> counts.getOrDefault(item, 0)).sum() >= one.needed();
            rows.add(new ParadoxSentPayload.Row(out.found(), out.takes(), out.there(), out.full(), out.unrouted(),
                    out.drivenBy()));
        }
        Text said = Text.EMPTY;
        if (really) {
            said = done(level, payload, mainframe, took, allIn);
        }
        return new ParadoxSentPayload(payload.host(), NetworkLookup.networkLabel(level, network), really, said, rows);
    }

    private static Text done(final ServerLevel level, final ParadoxSendPayload payload,
                             final MainframeBlockEntity mainframe, final int took, final boolean allIn) {
        final boolean waits = payload.how().waits() && !allIn && !payload.jobs().isEmpty();
        PlanLoaders.keep(level.getServer(), mainframe.networkUuid(), new PlanLoaders.Plan(payload.plan(),
                payload.recipes().stream().map(one -> new PlanLoaders.Loaded(one.machines(), one.recipe(),
                        one.needed())).toList(), payload.how().loadsNew() && !payload.how().files(),
                waits ? payload.jobs() : List.of()));
        int made = 0;
        if (!waits) {
            for (final String job : payload.jobs()) {
                made += PlanLoaders.make(mainframe, job) ? 1 : 0;
            }
        }
        if (payload.how().files()) {
            int written = 0;
            for (final ParadoxSendPayload.Recipe one : payload.recipes()) {
                written += TerminalHosts.shown(level, payload.host()) instanceof IOsHost computer
                        && PatternStudioPayloads.writeCraft(level, computer, one.recipe()) ? 1 : 0;
            }
            return written == 0 ? NO_FILES.text() : BOTH.with(FILES.of(written), MADE.of(made));
        }
        return waits ? WAITS.with(LOADED.of(took)) : BOTH.with(LOADED.of(took), MADE.of(made));
    }

    private static void build(final ParadoxBuildPayload payload, final ServerPlayer player, final ServerLevel level) {
        final IComputerTerminalHost host = TerminalHosts.shown(level, payload.host());
        if (host != null) {
            PacketDistributor.sendToPlayer(player, PlanBuild.answer(level, host, mainframeOf(level, payload.host()),
                    payload));
        }
    }
}
