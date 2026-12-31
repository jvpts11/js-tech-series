/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.top500;

import com.mojang.authlib.GameProfile;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.advancement.JscEvents;
import dev.jstech.computers.blockentity.HbwInterfaceBlockEntity;
import dev.jstech.computers.slurry.ISlurryWork;
import dev.jstech.computers.slurry.JobKind;
import dev.jstech.computers.slurry.JobWork;
import dev.jstech.computers.slurry.Slurry;
import dev.jstech.computers.slurry.SlurryJob;
import dev.jstech.computers.slurry.SlurryTexts;
import dev.jstech.computers.supercomputer.Supercomputers;
import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.core.state.CoreState;
import dev.jstech.core.state.CoreStates;
import dev.jstech.core.state.ServerState;
import dev.jstech.core.util.ShortId;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.players.GameProfileCache;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * The server's TOP500: its supercomputers ranked by what they reached running LINPACK (Rmax), every network's that
 * ran it, and no other. A machine enters with an HPL job in Slurry's queue, which takes it whole; a later run replaces
 * its entry. A player's machine first on the list makes the advancement "Number One".
 */
public final class Top500 {

    /** How long LINPACK runs on a machine of any size: three minutes. */
    public static final double RUN_SECONDS = 180.0;
    private static final Codec<Entry> ENTRY = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf("system").forGetter(Entry::system),
            Codec.STRING.fieldOf("owner").forGetter(Entry::owner),
            Codec.STRING.fieldOf("network").forGetter(Entry::network),
            Codec.INT.fieldOf("nodes").forGetter(Entry::nodes),
            Codec.STRING.fieldOf("era").forGetter(Entry::era),
            Codec.DOUBLE.fieldOf("rmax").forGetter(Entry::rmax),
            Codec.INT.fieldOf("watts").forGetter(Entry::watts),
            Codec.LONG.fieldOf("measured_at").forGetter(Entry::measuredAt)
    ).apply(instance, Entry::new));
    private static final ServerState<Map<String, Entry>> LIST = CoreState.builder(
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "top500"),
            Codec.unboundedMap(Codec.STRING, ENTRY), Map.<String, Entry>of()).server();

    /** What an HPL job does when done: its machine enters the list, or its entry is measured again. */
    public static final ISlurryWork WORK = new ISlurryWork() {
        @Override
        public void finished(final ServerLevel level, final NetworkUuid network, final SlurryJob job) {
            for (final HbwInterfaceBlockEntity hub : Supercomputers.on(level, network)) {
                if (hub.nodeUuid().equals(job.supercomputer())) {
                    enter(level, network, hub, job);
                    return;
                }
            }
        }
    };

    private Top500() {
    }

    /** Registers the list, once, from the mod's constructor. */
    public static void listen() {
        CoreStates.register(LIST);
    }

    /**
     * Sends LINPACK to the supercomputer {@code hub} of {@code network}, to run on every node ready when it starts;
     * refused while none is, since there is nothing to measure.
     */
    public static Slurry.Submission run(final ServerLevel level, final NetworkUuid network,
                                        final HbwInterfaceBlockEntity hub, @Nullable final UUID owner) {
        final int nodes = Supercomputers.figures(level, hub).readyNodes();
        if (nodes <= 0) {
            return Slurry.Submission.refused(Slurry.Refusal.NOT_READY, SlurryTexts.NO_NODE_UP.text());
        }
        return Slurry.submit(level, network, hub, JobKind.HPL, "", nodes, JobWork.of(nodes, RUN_SECONDS), "",
                owner);
    }

    /** The list, first place first. */
    public static List<Entry> ranked(final MinecraftServer server) {
        final List<Entry> entries = new ArrayList<>(LIST.get(server).values());
        entries.sort(Comparator.comparingDouble(Entry::rmax).reversed().thenComparingLong(Entry::measuredAt));
        return List.copyOf(entries);
    }

    /* The machine {@code hub} entered with what the job measured; the advancement when it comes first. */
    private static void enter(final ServerLevel level, final NetworkUuid network, final HbwInterfaceBlockEntity hub,
                              final SlurryJob job) {
        final MinecraftServer server = level.getServer();
        final Supercomputers.Figures figures = Supercomputers.figures(level, hub);
        final GameProfileCache profiles = server.getProfileCache();
        final String owner = job.owner().flatMap(id -> profiles == null ? Optional.<GameProfile>empty()
                : profiles.get(id)).map(GameProfile::getName).orElse("");
        final Entry entry = new Entry(Supercomputers.name(level, hub), owner,
                NetworkNames.of(server, network).orElse(ShortId.of(network.value().toString())), job.nodes(),
                figures.era().map(era -> era.id()).orElse(""), Slurry.speed(figures, job), figures.watts(),
                level.getGameTime());
        final Map<String, Entry> next = new HashMap<>(LIST.get(server));
        next.put(hub.nodeUuid().value().toString(), entry);
        LIST.set(server, Map.copyOf(next));
        final List<Entry> ranked = ranked(server);
        if (!ranked.isEmpty() && ranked.getFirst().equals(entry)) {
            job.owner().ifPresent(player -> JscEvents.award(server, player, JscEvents.TOP500_FIRST, null));
        }
    }

    /**
     * A supercomputer on the list: its name, its owner's name, its network's, its nodes, the era id of its newest
     * processor, what it reached (operations a second), what it draws at full load, and when it was measured.
     */
    public record Entry(String system, String owner, String network, int nodes, String era, double rmax, int watts,
                        long measuredAt) {
    }
}
