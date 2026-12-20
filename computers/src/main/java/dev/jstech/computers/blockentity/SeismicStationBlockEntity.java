/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import com.mojang.serialization.Codec;
import dev.jstech.computers.SeismicDevices;
import dev.jstech.computers.internet.Hostnames;
import dev.jstech.computers.internet.NetworkDns;
import dev.jstech.computers.seismic.OreCells;
import dev.jstech.computers.seismic.SeismicReach;
import dev.jstech.computers.seismic.SeismicSurvey;
import dev.jstech.computers.seismic.SeismicSurveys;
import dev.jstech.computers.slurry.Slurry;
import dev.jstech.computers.supercomputer.Supercomputers;
import dev.jstech.core.blockentity.IntField;
import dev.jstech.core.blockentity.SyncedBlockEntity;
import dev.jstech.core.blockentity.ValueField;
import dev.jstech.core.jstechseries.network.INetworkMember;
import dev.jstech.core.jstechseries.network.NetworkCategory;
import dev.jstech.core.jstechseries.network.NetworkMembers;
import dev.jstech.core.jstechseries.network.NetworkMembership;
import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.util.ShortId;
import dev.jstech.core.uuid.NetworkUuid;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.common.Tags;
import org.jetbrains.annotations.Nullable;

/**
 * A Seismic Survey Station at work (computers/docs/design/servers-and-racks.md): a machine of the network through its
 * data port, with a name on it as every computer has; it records a survey of the square its player chose, centred on
 * itself, strike after strike, each strike reading its share of the ground's columns from the highest ground down to
 * the bottom of the world, and writes the ore it found to a survey file on the network; then it sends the file to be
 * imaged by the supercomputer its window picked, if that one is enough for the square, and shows the picture coming in.
 */
public class SeismicStationBlockEntity extends SyncedBlockEntity implements INetworkMember {

    private final NetworkMembership membership;
    /* The name it is shown by, as a name tag or an anvil gave its item; its hostname is made from it. */
    private final ValueField<String> shown = fields().value("Shown", Codec.STRING, "").save().toClient();
    /* Which of the sides it surveys, by its place among SeismicReach.SIDES. */
    private final IntField side = fields().integer("Side", 1).save().toClient();
    /* The supercomputer it sends its surveys to, by the name it goes by; empty for the network's first enough. */
    private final ValueField<String> machine = fields().value("Machine", Codec.STRING, "").save().toClient();
    private final IntField stage = fields().integer("Stage", IDLE).save().toClient();
    private final IntField strikes = fields().integer("Strikes", 0).save().toClient();
    private final IntField survey = fields().integer("Survey", 0).save().toClient();
    /* What its window shows, worked out once a second on the server. */
    private final ValueField<String> hostname = fields().value("Hostname", Codec.STRING, "").toClient();
    private final ValueField<String> address = fields().value("Address", Codec.STRING, "").toClient();
    private final ValueField<String> networkName = fields().value("NetworkName", Codec.STRING, "").toClient();
    private final ValueField<String> machines = fields().value("Machines", Codec.STRING, "").toClient();
    private final ValueField<String> last = fields().value("Last", Codec.STRING, "").toClient();
    private final IntField imaged = fields().integer("Imaged", 0).toClient();
    private final IntField job = fields().integer("Job", 0).toClient();
    /* What the survey under way has found so far: its ores' kinds, their blocks, and the highest ground. */
    private final List<String> kinds = new ArrayList<>();
    private final List<Long> cells = new ArrayList<>();
    private int top = Integer.MIN_VALUE;

    /** Not surveying. */
    public static final int IDLE = 0;
    /** Recording: striking the ground, its geophones listening. */
    public static final int RECORDING = 1;
    /** Recorded, waiting for a supercomputer enough to image it. */
    public static final int WAITING = 2;
    /** Being imaged on the supercomputer. */
    public static final int IMAGING = 3;
    /** Imaged whole. */
    public static final int DONE = 4;
    /** The ticks between two strikes. */
    public static final int STRIKE_TICKS = 10;
    /* How the window's list of supercomputers is kept: rows by ';', each name|host|nodes|speed|verdict. */
    private static final String ROW = ";";
    private static final String CELL = "|";
    private static final int SECOND = 20;
    private static final int MOST_MACHINES = 3;
    /* The stations loaded on the server, by their level. */
    private static final Map<ResourceKey<Level>, Set<BlockPos>> LOADED = new HashMap<>();

    public SeismicStationBlockEntity(final BlockPos pos, final BlockState state) {
        super(SeismicDevices.SEISMIC_STATION_BE.get(), pos, state);
        this.membership = NetworkMembers.keep(this);
    }

    public static void serverTick(final Level level, final BlockPos pos, final BlockState state,
                                  final SeismicStationBlockEntity station) {
        if (level instanceof ServerLevel server) {
            station.tick(server);
        }
    }

    /** The stations loaded in {@code level}, which the Seismic Viewer lists by the names they go by. */
    public static synchronized List<SeismicStationBlockEntity> loaded(final ServerLevel level) {
        final List<SeismicStationBlockEntity> out = new ArrayList<>();
        for (final BlockPos pos : LOADED.getOrDefault(level.dimension(), Set.of())) {
            if (Loaded.blockEntity(level, pos) instanceof SeismicStationBlockEntity station) {
                out.add(station);
            }
        }
        return out;
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level instanceof ServerLevel server) {
            remember(server.dimension(), worldPosition, true);
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (level instanceof ServerLevel server) {
            remember(server.dimension(), worldPosition, false);
        }
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();
        if (level instanceof ServerLevel server) {
            remember(server.dimension(), worldPosition, false);
        }
    }

    @Override
    public NetworkCategory category() {
        return NetworkCategory.B;
    }

    /** The network it is on, or null. */
    @Nullable
    public NetworkUuid network() {
        return membership.network().orElse(null);
    }

    /** Whether it is recording now: its mass striking and its beacon turning. */
    public boolean surveying() {
        return stage.get() == RECORDING;
    }

    public int side() {
        return SeismicReach.SIDES.get(Math.max(0, Math.min(SeismicReach.SIDES.size() - 1, side.get())));
    }

    public int sideIndex() {
        return side.get();
    }

    public int stage() {
        return stage.get();
    }

    public int strikes() {
        return strikes.get();
    }

    public String shown() {
        return shown.get();
    }

    /** The name it goes by on the network, and its surveys with it. */
    public String name() {
        return displayName();
    }

    public String hostname() {
        return hostname.get();
    }

    public String address() {
        return address.get();
    }

    public String networkName() {
        return networkName.get();
    }

    public String machine() {
        return machine.get();
    }

    /** The supercomputers its window lists: name, host, nodes, speed and whether it is enough, row by row. */
    public List<String[]> machines() {
        final List<String[]> rows = new ArrayList<>();
        for (final String row : machines.get().split(ROW)) {
            if (!row.isEmpty()) {
                rows.add(row.split("\\" + CELL, -1));
            }
        }
        return rows;
    }

    /** The last survey it wrote, as its window says it: the day and the square; empty for none. */
    public String lastSurvey() {
        return last.get();
    }

    /** How much of its survey is imaged, in thousandths. */
    public int imaged() {
        return imaged.get();
    }

    public int job() {
        return job.get();
    }

    /** Chooses the side it surveys, by its place among the sides; not while it records. */
    public void chooseSide(final int index) {
        if (stage.get() != RECORDING && index >= 0 && index < SeismicReach.SIDES.size()) {
            side.set(index);
        }
    }

    /** Chooses the supercomputer it sends its surveys to, by the name it goes by. */
    public void chooseMachine(final String name) {
        machine.set(name);
    }

    /** Starts recording a survey, or stops the one under way (what it found so far is let go). */
    public void startOrStop(final ServerLevel level) {
        if (stage.get() == RECORDING) {
            stage.set(IDLE);
            clearRecording();
            return;
        }
        if (network() == null) {
            return;
        }
        clearRecording();
        strikes.set(0);
        stage.set(RECORDING);
    }

    /* Its name from the item's, when the item had one. */
    @Override
    protected void applyImplicitComponents(final DataComponentInput input) {
        super.applyImplicitComponents(input);
        final Component named = input.get(DataComponents.CUSTOM_NAME);
        if (named != null) {
            shown.set(named.getString());
        }
    }

    private void tick(final ServerLevel level) {
        final long now = level.getGameTime();
        if (stage.get() == RECORDING && now % STRIKE_TICKS == 0) {
            strike(level);
        }
        if (now % SECOND == 0) {
            shownNow(level);
        }
    }

    /* One strike: the next share of the square's columns read, top down, their ores noted; the last writes the file. */
    private void strike(final ServerLevel level) {
        final int sideNow = side();
        final int columns = sideNow * sideNow;
        final int per = SeismicReach.columnsPerStrike(sideNow);
        final int x0 = worldPosition.getX() - sideNow / 2;
        final int z0 = worldPosition.getZ() - sideNow / 2;
        final Map<String, Integer> kindIndex = new HashMap<>();
        for (int i = 0; i < kinds.size(); i++) {
            kindIndex.put(kinds.get(i), i);
        }
        final BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        final int from = strikes.get() * per;
        for (int column = from; column < Math.min(columns, from + per); column++) {
            final int dx = column % sideNow;
            final int dz = column / sideNow;
            final int surface = level.getHeight(Heightmap.Types.WORLD_SURFACE, x0 + dx, z0 + dz);
            top = Math.max(top, surface);
            for (int y = surface; y >= OreCells.BOTTOM; y--) {
                at.set(x0 + dx, y, z0 + dz);
                final BlockState found = level.getBlockState(at);
                if (found.is(Tags.Blocks.ORES)) {
                    final String id = BuiltInRegistries.BLOCK.getKey(found.getBlock()).toString();
                    final Integer kind = kindIndex.computeIfAbsent(id, key -> {
                        kinds.add(key);
                        return kinds.size() - 1;
                    });
                    if (kind < 256) {
                        cells.add(OreCells.pack(dx, dz, y, kind));
                    }
                }
            }
        }
        strikes.set(strikes.get() + 1);
        if (strikes.get() >= SeismicReach.STRIKES || from + per >= columns) {
            finish(level, x0, z0, sideNow);
        }
    }

    /* The recording over: the survey written to the network's files and sent to be imaged when a machine is enough. */
    private void finish(final ServerLevel level, final int x0, final int z0, final int sideNow) {
        final NetworkUuid network = network();
        if (network == null) {
            stage.set(IDLE);
            clearRecording();
            return;
        }
        final SeismicSurvey written = SeismicSurveys.write(level, network, new SeismicSurvey(0, displayName(), x0, z0,
                sideNow, Math.max(top, worldPosition.getY()), level.getDayTime(), kinds, cells, 0.0, 0, "",
                0));
        survey.set(written.id());
        clearRecording();
        stage.set(sendToImage(level, network, written) ? IMAGING : WAITING);
    }

    /* Sends the survey to the chosen supercomputer, or the network's first enough; whether one took it. */
    private boolean sendToImage(final ServerLevel level, final NetworkUuid network, final SeismicSurvey written) {
        for (final HbwInterfaceBlockEntity hub : Supercomputers.on(level, network)) {
            final String name = Supercomputers.name(level, hub);
            if ((machine.get().isEmpty() || machine.get().equalsIgnoreCase(name))
                    && SeismicSurveys.enough(level, hub, written.side())) {
                final Slurry.Submission sent = SeismicSurveys.image(level, network, written.id(), hub, null);
                return sent.queued();
            }
        }
        return false;
    }

    /* What its window shows, worked out on the server: its names, the machines, its survey's imaging. */
    private void shownNow(final ServerLevel level) {
        final NetworkUuid network = network();
        final String host = Hostnames.normalize(displayName());
        hostname.set(host);
        address.set(network == null ? "" : host + "." + NetworkDns.zone(level.getServer(), network));
        networkName.set(network == null ? "" : NetworkNames.of(level.getServer(), network)
                .orElse(ShortId.of(network.value().toString())));
        final List<String> rows = new ArrayList<>();
        for (final HbwInterfaceBlockEntity hub : Supercomputers.on(level, network)) {
            if (rows.size() >= MOST_MACHINES) {
                break;
            }
            final Supercomputers.Figures figures = Supercomputers.figures(level, hub);
            rows.add(String.join(CELL, Supercomputers.name(level, hub), Long.toString(hub.getBlockPos().asLong()),
                    Integer.toString(figures.readyNodes()), Double.toString(figures.rmax()),
                    SeismicSurveys.enough(level, hub, side()) ? "1" : "0"));
        }
        machines.set(String.join(ROW, rows));
        final Optional<SeismicSurvey> written = network == null || survey.get() == 0 ? Optional.empty()
                : SeismicSurveys.get(level, network, survey.get());
        written.ifPresent(kept -> {
            last.set(kept.dayNumber() + " " + kept.side());
            imaged.set((int) Math.round(kept.imaged() * 1000));
            job.set(kept.job());
            if (stage.get() == IMAGING && kept.imaged() >= 1.0) {
                stage.set(DONE);
            }
        });
        if (stage.get() == WAITING && written.isPresent() && network != null
                && sendToImage(level, network, written.get())) {
            stage.set(IMAGING);
        }
    }

    /* The name it goes by: the one it was given, or "station" and its short id. */
    private String displayName() {
        return shown.get().isBlank() ? "station-" + ShortId.of(UUID.nameUUIDFromBytes(
                Long.toString(worldPosition.asLong()).getBytes(StandardCharsets.UTF_8)).toString())
                : shown.get();
    }

    private void clearRecording() {
        kinds.clear();
        cells.clear();
        top = Integer.MIN_VALUE;
    }

    private static synchronized void remember(final ResourceKey<Level> dimension, final BlockPos pos,
                                              final boolean on) {
        if (on) {
            LOADED.computeIfAbsent(dimension, d -> new HashSet<>()).add(pos.immutable());
        } else {
            LOADED.getOrDefault(dimension, new HashSet<>()).remove(pos);
        }
    }
}
