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
import dev.jstech.computers.seismic.SameOre;
import dev.jstech.computers.seismic.SeismicReach;
import dev.jstech.computers.seismic.SeismicSurvey;
import dev.jstech.computers.seismic.SeismicSurveys;
import dev.jstech.computers.supercomputer.Supercomputers;
import dev.jstech.core.blockentity.IFieldPart;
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
import java.util.Comparator;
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
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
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
    private final IntField side = fields().integer("Side", START_SIDE).save().toClient();
    /* The side it set itself, the largest the network's machines can image; PICKED once a player picks one. */
    private final IntField ownSide = fields().integer("OwnSide", START_SIDE).save();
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
    /* Whether what it holds is all its strikes found: a save from before that was kept has the strikes alone. */
    private boolean whole = true;

    /* The side it starts on, by its place among the sides. */
    private static final int START_SIDE = 1;
    /* No side of its own: a player picked the one it has. */
    private static final int PICKED = -1;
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
    /* Where what its survey found so far is saved, and what of it. */
    private static final String RECORDING_KEY = "Recording";
    private static final String KINDS = "Kinds";
    private static final String CELLS = "Cells";
    private static final String TOP = "Top";
    /* Keeps the ground a strike reads loaded while the strike waits for all of it, and lets go of it by itself. */
    private static final TicketType<ChunkPos> SURVEYED = TicketType.create("jsc_seismic_survey",
            Comparator.comparingLong(ChunkPos::toLong), 200);
    /* The stations loaded on the server, by their level. */
    private static final Map<ResourceKey<Level>, Set<BlockPos>> LOADED = new HashMap<>();

    public SeismicStationBlockEntity(final BlockPos pos, final BlockState state) {
        super(SeismicDevices.SEISMIC_STATION_BE.get(), pos, state);
        this.membership = NetworkMembers.keep(this);
        fields().part(RECORDING_KEY, IFieldPart.of((tag, registries) -> saveRecording(tag),
                (tag, registries) -> loadRecording(tag))).save();
    }

    public static void serverTick(final Level level, final BlockPos pos, final BlockState state,
                                  final SeismicStationBlockEntity station) {
        if (level instanceof ServerLevel server) {
            station.tick(server);
        }
    }

    /**
     * Forgets where the stations stood as the server stops, once, from the mod's constructor: the next world's
     * dimensions go by the same names, and its stations say where they are as they load.
     */
    public static void listen() {
        NeoForge.EVENT_BUS.addListener(ServerStoppedEvent.class, event -> forgetAll());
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
            ownSide.set(PICKED);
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
        if (!whole) {
            // What its first strikes found is gone: it strikes from the start, rather than leave their ground bare.
            clearRecording();
            strikes.set(0);
        }
        final int sideNow = side();
        final int columns = sideNow * sideNow;
        final int per = SeismicReach.columnsPerStrike(sideNow);
        final int x0 = worldPosition.getX() - sideNow / 2;
        final int z0 = worldPosition.getZ() - sideNow / 2;
        if (!groundThere(level, x0, z0, strikes.get() * per, sideNow)) {
            return;
        }
        final Map<String, Integer> kindIndex = new HashMap<>();
        for (int i = 0; i < kinds.size(); i++) {
            kindIndex.put(kinds.get(i), i);
        }
        final Map<Block, String> ores = new HashMap<>();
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
                    // One ore whatever rock it lies in: asked once a strike of each block, not of every ore block.
                    final String id = ores.computeIfAbsent(found.getBlock(), SameOre::idOf);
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

    /*
     * Whether the ground of the strike that starts at column {@code from} can be read now. A square reaches past what
     * the players near it keep loaded: the chunks of it that are away are asked for and the strike waits for them,
     * since ground read before it is there reads as holding no ore.
     */
    private static boolean groundThere(final ServerLevel level, final int x0, final int z0, final int from,
                                       final int sideNow) {
        final int last = Math.min(sideNow * sideNow, from + SeismicReach.columnsPerStrike(sideNow)) - 1;
        final int firstRow = from / sideNow;
        final int lastRow = last / sideNow;
        final int fromX = firstRow == lastRow ? x0 + from % sideNow : x0;
        final int toX = firstRow == lastRow ? x0 + last % sideNow : x0 + sideNow - 1;
        if (Loaded.area(level, fromX, z0 + firstRow, toX, z0 + lastRow)) {
            return true;
        }
        for (int x = fromX >> 4; x <= toX >> 4; x++) {
            for (int z = z0 + firstRow >> 4; z <= z0 + lastRow >> 4; z++) {
                final ChunkPos chunk = new ChunkPos(x, z);
                level.getChunkSource().addRegionTicket(SURVEYED, chunk, 0, chunk);
            }
        }
        return false;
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

    /* Sends the survey to the supercomputer it goes to; whether one took it. */
    private boolean sendToImage(final ServerLevel level, final NetworkUuid network, final SeismicSurvey written) {
        final HbwInterfaceBlockEntity chosen = chosen(level, network);
        final HbwInterfaceBlockEntity hub = chosen != null ? chosen
                : firstEnough(level, Supercomputers.on(level, network), written.side());
        // A chosen one too small for the survey takes nothing: the survey waits for it to grow.
        return hub != null && SeismicSurveys.image(level, network, written.id(), hub, null).queued();
    }

    /* The supercomputer chosen by name, or null with none chosen or none of that name on the network now. */
    @Nullable
    private HbwInterfaceBlockEntity chosen(final ServerLevel level, @Nullable final NetworkUuid network) {
        return machine.get().isEmpty() ? null : Supercomputers.named(level, network, machine.get()).orElse(null);
    }

    /* The first supercomputer of {@code hubs} enough for a survey of side {@code sideNow}, or null. */
    @Nullable
    private static HbwInterfaceBlockEntity firstEnough(final ServerLevel level,
                                                       final List<HbwInterfaceBlockEntity> hubs, final int sideNow) {
        for (final HbwInterfaceBlockEntity hub : hubs) {
            if (SeismicSurveys.enough(level, hub, sideNow)) {
                return hub;
            }
        }
        return null;
    }

    /*
     * Until a player picks a side, the largest one of the network's supercomputers can image, so a first survey is not
     * recorded for nothing; a side other than its own counts as picked.
     */
    private void followMachines(final ServerLevel level, final List<HbwInterfaceBlockEntity> hubs) {
        if (side.get() != ownSide.get() || stage.get() != IDLE || hubs.isEmpty()) {
            return;
        }
        for (int index = SeismicReach.SIDES.size() - 1; index >= 0; index--) {
            if (firstEnough(level, hubs, SeismicReach.SIDES.get(index)) != null) {
                side.set(index);
                ownSide.set(index);
                return;
            }
        }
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
        final List<HbwInterfaceBlockEntity> hubs = Supercomputers.on(level, network);
        followMachines(level, hubs);
        final List<HbwInterfaceBlockEntity> listed =
                new ArrayList<>(hubs.subList(0, Math.min(MOST_MACHINES, hubs.size())));
        // The few its window lists always hold the one its survey goes to.
        final HbwInterfaceBlockEntity chosen = chosen(level, network);
        final HbwInterfaceBlockEntity to = chosen != null ? chosen : firstEnough(level, hubs, side());
        if (to != null && !listed.contains(to)) {
            listed.set(listed.size() - 1, to);
        }
        for (final HbwInterfaceBlockEntity hub : listed) {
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
        whole = true;
    }

    /* What the survey under way has found so far, for it to go on from there after its chunk or the world was away. */
    private void saveRecording(final CompoundTag tag) {
        if (stage.get() != RECORDING || !whole) {
            return;
        }
        final CompoundTag recording = new CompoundTag();
        final ListTag names = new ListTag();
        kinds.forEach(kind -> names.add(StringTag.valueOf(kind)));
        recording.put(KINDS, names);
        recording.putLongArray(CELLS, cells);
        recording.putInt(TOP, top);
        tag.put(RECORDING_KEY, recording);
    }

    private void loadRecording(final CompoundTag tag) {
        clearRecording();
        whole = tag.contains(RECORDING_KEY);
        final CompoundTag recording = tag.getCompound(RECORDING_KEY);
        final ListTag names = recording.getList(KINDS, Tag.TAG_STRING);
        for (int i = 0; i < names.size(); i++) {
            kinds.add(names.getString(i));
        }
        for (final long cell : recording.getLongArray(CELLS)) {
            cells.add(cell);
        }
        top = whole ? recording.getInt(TOP) : Integer.MIN_VALUE;
    }

    private static synchronized void remember(final ResourceKey<Level> dimension, final BlockPos pos,
                                              final boolean on) {
        if (on) {
            LOADED.computeIfAbsent(dimension, d -> new HashSet<>()).add(pos.immutable());
        } else {
            LOADED.getOrDefault(dimension, new HashSet<>()).remove(pos);
        }
    }

    private static synchronized void forgetAll() {
        LOADED.clear();
    }
}
