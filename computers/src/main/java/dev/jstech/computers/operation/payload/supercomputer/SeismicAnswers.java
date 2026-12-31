/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.supercomputer;

import dev.jstech.computers.blockentity.HbwInterfaceBlockEntity;
import dev.jstech.computers.blockentity.PrinterBlockEntity;
import dev.jstech.computers.blockentity.SeismicStationBlockEntity;
import dev.jstech.computers.internet.Hostnames;
import dev.jstech.computers.internet.NetworkDns;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.printer.Printers;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.seismic.OreCells;
import dev.jstech.computers.seismic.SameOre;
import dev.jstech.computers.seismic.SeismicMapData;
import dev.jstech.computers.seismic.SeismicReach;
import dev.jstech.computers.seismic.SeismicSurvey;
import dev.jstech.computers.seismic.SeismicSurveys;
import dev.jstech.computers.seismic.SurveyView;
import dev.jstech.computers.slurry.Slurry;
import dev.jstech.computers.slurry.SlurryJob;
import dev.jstech.computers.supercomputer.Supercomputers;
import dev.jstech.computers.wan.FederationPath;
import dev.jstech.computers.wan.WanFederation;
import dev.jstech.computers.wan.WanRight;
import dev.jstech.core.map.MapMarkers;
import dev.jstech.core.map.Marker;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.common.Tags;
import org.jetbrains.annotations.Nullable;

/**
 * What the computer answers the Seismic Viewer (computers/docs/design/servers-and-racks.md): the survey stations its
 * network reaches, its own and those of federated networks by the call right, by the name each goes by, with their
 * last survey; a survey whole (its square, how far it is imaged, its ores' kinds and bodies, and the ore blocks of the
 * layers imaged so far); a slice of the ground as the survey found it, block by block; the ground's outside, its
 * surface and its four sides, for the volume while it is imaged; and its map, printed.
 *
 * <p>Each ask after the first names the survey by its number and, last, the network it is kept on, when that is not
 * the asker's own. Rows: stations
 * {@code station|address|survey|side|recordedAt|imagedThousandths|federated|network|x|y|z|surveying}; a survey
 * {@code id|station|x0|z0|side|top|recordedAt|imagedThousandths|job|machine|nodes|reached|x|y|z|strikes|imagingSeconds
 * |leftSeconds|file|sizeMb}, then {@code K|block} per kind and
 * {@code B|kind|x|y|z|lowY|highY|spanX|spanZ|blocks|sureThousandths} per body, its numbers the ore blocks packed by
 * {@link SurveyView#pack}; a slice {@code width|height|axis|at}, then {@code P|block} per block of its palette, its
 * numbers each cell's place in the palette, row by row, the top row first; the outside
 * {@code columns|step|layers|top|reached}, then its palette, its numbers each column's surface
 * ({@code height above the bottom << 16 | place}) row by row, then the north, south, west and east sides, each column
 * top down.
 */
public final class SeismicAnswers {

    public static final int STATIONS = 0;
    public static final int SURVEY = 1;
    public static final int SLICE = 2;
    public static final int MAP = 3;
    public static final int SHELL = 4;
    /** An ore body marked on the player's maps: its centre and its name. */
    public static final int MARK = 5;
    /** A slice across x at one z, its rows the heights from the top down. */
    public static final String SIDE = "Z";
    /** A slice across x and z at one height, its rows the z from north to south. */
    public static final String ABOVE = "Y";
    /** The most columns a side of the ground's outside has: a larger square is read every few blocks. */
    public static final int SHELL_COLUMNS = 64;
    private static final String CELL = "|";
    private static final int MOST_CELLS = 60_000;
    private static final int TICKS_PER_SECOND = 20;
    /* A survey file's size: each geophone's trace of each strike, four thousand samples of four bytes. */
    private static final long SAMPLES = 4000L;
    private static final long SAMPLE_BYTES = 4L;
    private static final String UNKNOWN = "";

    private SeismicAnswers() {
    }

    /** The rows and numbers answering {@code action}, or null for one this program does not ask. */
    @Nullable
    public static Answer answer(final ServerLevel level, @Nullable final NetworkUuid network, final IOsHost host,
                                final int action, final String arg, final ServerPlayer player) {
        if (network == null) {
            return new Answer(false, List.of(), List.of());
        }
        final String[] parts = arg.split("\\|", -1);
        final String user = player.getGameProfile().getName();
        return switch (action) {
            case MARK -> mark(level, player, parts);
            case STATIONS -> stations(level, network);
            case SURVEY -> survey(level, kept(level, network, parts, 1), number(parts, 0));
            case SLICE -> slice(level, kept(level, network, parts, 3), number(parts, 0),
                    parts.length > 1 ? parts[1] : SIDE, number(parts, 2));
            case MAP -> map(level, kept(level, network, parts, 3), host, number(parts, 0), number(parts, 1),
                    number(parts, 2), user);
            case SHELL -> shell(level, kept(level, network, parts, 1), number(parts, 0));
            default -> null;
        };
    }

    /*
     * Each station the network reaches by its name, its last survey's number, side, time and imaging; the stations
     * loaded in the world first, then those known only by their surveys.
     */
    private static Answer stations(final ServerLevel level, final NetworkUuid network) {
        final List<String> rows = new ArrayList<>();
        final List<NetworkUuid> networks = new ArrayList<>();
        networks.add(network);
        for (final FederationPath path : WanFederation.of(level).reachable(network, level.getGameTime())) {
            if (path.allows(WanRight.CALL) && !networks.contains(path.target())) {
                networks.add(path.target());
            }
        }
        final List<SeismicStationBlockEntity> loaded = SeismicStationBlockEntity.loaded(level);
        for (final NetworkUuid net : networks) {
            final Map<String, SeismicSurvey> last = new LinkedHashMap<>();
            for (final SeismicSurvey survey : SeismicSurveys.on(level, net)) {
                last.put(survey.station(), survey);
            }
            final String zone = NetworkDns.zone(level.getServer(), net);
            final boolean federated = !net.equals(network);
            for (final SeismicStationBlockEntity station : loaded) {
                if (net.equals(station.network())) {
                    final BlockPos at = station.getBlockPos();
                    rows.add(station(station.name(), station.address(), last.remove(station.name()), federated, net,
                            at, station.surveying()));
                }
            }
            for (final SeismicSurvey survey : last.values()) {
                rows.add(station(survey.station(), Hostnames.normalize(survey.station()) + "." + zone, survey,
                        federated, net, null, false));
            }
        }
        return new Answer(true, rows, List.of());
    }

    private static String station(final String name, final String address, @Nullable final SeismicSurvey survey,
                                  final boolean federated, final NetworkUuid net, @Nullable final BlockPos at,
                                  final boolean surveying) {
        return String.join(CELL, clean(name), clean(address), survey == null ? "0" : Integer.toString(survey.id()),
                survey == null ? "0" : Integer.toString(survey.side()), survey == null ? "0"
                        : Long.toString(survey.day()), survey == null ? "0"
                        : Integer.toString((int) Math.round(survey.imaged() * 1000)), federated ? "1" : "0",
                net.value().toString(), at == null ? "" : Integer.toString(at.getX()),
                at == null ? "" : Integer.toString(at.getY()), at == null ? "" : Integer.toString(at.getZ()),
                surveying ? "1" : "0");
    }

    /* A survey whole: its square, its imaging, its ores' kinds and bodies, and the blocks of the layers imaged. */
    private static Answer survey(final ServerLevel level, final NetworkUuid network, final int id) {
        final Optional<SeismicSurvey> kept = SeismicSurveys.get(level, network, id);
        if (kept.isEmpty()) {
            return new Answer(false, List.of(), List.of());
        }
        final SeismicSurvey s = kept.get();
        final BlockPos at = stationAt(level, network, s.station());
        final long[] times = times(level, network, s);
        final long sizeMb = SeismicReach.GEOPHONES * (long) SeismicReach.STRIKES * SAMPLES * SAMPLE_BYTES / 1_000_000L;
        final List<String> rows = new ArrayList<>();
        rows.add(String.join(CELL, Integer.toString(s.id()), clean(s.station()), Integer.toString(s.x0()),
                Integer.toString(s.z0()), Integer.toString(s.side()), Integer.toString(s.top()), Long.toString(s.day()),
                Integer.toString((int) Math.round(s.imaged() * 1000)), Integer.toString(s.job()), clean(s.machine()),
                Integer.toString(s.nodes()), Integer.toString(s.reached()),
                at == null ? "" : Integer.toString(at.getX()), at == null ? "" : Integer.toString(at.getY()),
                at == null ? "" : Integer.toString(at.getZ()), Integer.toString(SeismicReach.STRIKES),
                Long.toString(times[0]), Long.toString(times[1]), clean(s.fileName()), Long.toString(sizeMb)));
        for (final String kind : s.kinds()) {
            rows.add("K" + CELL + kind);
        }
        final List<Long> known = new ArrayList<>();
        for (final long cell : s.cells()) {
            if (OreCells.y(cell) >= s.reached()) {
                known.add(cell);
            }
        }
        for (final OreCells.Body body : OreCells.bodies(known)) {
            // A body is kept by its place in the square; what is shown, copied and marked is its place in the world.
            rows.add(String.join(CELL, "B", Integer.toString(body.kind()), Integer.toString(s.x0() + body.x()),
                    Integer.toString(body.y()), Integer.toString(s.z0() + body.z()), Integer.toString(body.lowY()),
                    Integer.toString(body.highY()), Integer.toString(body.spanX()), Integer.toString(body.spanZ()),
                    Integer.toString(body.blocks()), Integer.toString(SeismicReach.sureThousandths(body.blocks(),
                            s.nodes(), s.side()))));
        }
        final List<Integer> numbers = new ArrayList<>(Math.min(known.size(), MOST_CELLS));
        for (final long cell : known.subList(0, Math.min(known.size(), MOST_CELLS))) {
            SurveyView.pack(cell, numbers);
        }
        return new Answer(true, rows, numbers);
    }

    /*
     * A slice of the survey's square as the ground lies now, block by block: across x at the z {@code at} ({@link
     * #SIDE}, from the survey's top to the bottom of the world) or across x and z at the height {@code at}.
     */
    private static Answer slice(final ServerLevel level, final NetworkUuid network, final int id, final String axis,
                                final int at) {
        final Optional<SeismicSurvey> kept = SeismicSurveys.get(level, network, id);
        if (kept.isEmpty()) {
            return new Answer(false, List.of(), List.of());
        }
        final SeismicSurvey s = kept.get();
        final boolean above = ABOVE.equals(axis);
        final int width = s.side();
        final int height = above ? s.side() : s.layers();
        final Palette palette = new Palette();
        final List<Integer> numbers = new ArrayList<>(width * height);
        final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int row = 0; row < height; row++) {
            for (int col = 0; col < width; col++) {
                if (above) {
                    pos.set(s.x0() + col, at, s.z0() + row);
                } else {
                    pos.set(s.x0() + col, s.top() - row, s.z0() + Math.max(0, Math.min(s.side() - 1, at - s.z0())));
                }
                numbers.add(palette.of(blockAt(level, s, pos)));
            }
        }
        final List<String> rows = new ArrayList<>();
        rows.add(String.join(CELL, Integer.toString(width), Integer.toString(height), above ? ABOVE : SIDE,
                Integer.toString(at)));
        rows.addAll(palette.rows());
        return new Answer(true, rows, numbers);
    }

    /*
     * The ground's outside as the survey found it: each column's surface block and height, then its four sides top
     * down; a square wider than {@link #SHELL_COLUMNS} read every few blocks.
     */
    private static Answer shell(final ServerLevel level, final NetworkUuid network, final int id) {
        final Optional<SeismicSurvey> kept = SeismicSurveys.get(level, network, id);
        if (kept.isEmpty()) {
            return new Answer(false, List.of(), List.of());
        }
        final SeismicSurvey s = kept.get();
        final int step = Math.max(1, (s.side() + SHELL_COLUMNS - 1) / SHELL_COLUMNS);
        final int columns = (s.side() + step - 1) / step;
        final Palette palette = new Palette();
        final List<Integer> numbers = new ArrayList<>(columns * columns + 4 * columns * s.layers());
        final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int j = 0; j < columns; j++) {
            for (int i = 0; i < columns; i++) {
                final int x = s.x0() + i * step;
                final int z = s.z0() + j * step;
                final int surface = level.isLoaded(pos.set(x, s.top(), z))
                        ? Math.min(s.top(), level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z) - 1) : s.top();
                pos.set(x, surface, z);
                numbers.add((surface - OreCells.BOTTOM) << 16 | palette.of(blockAt(level, s, pos)));
            }
        }
        final int last = s.side() - 1;
        for (int side = 0; side < 4; side++) {
            for (int c = 0; c < columns; c++) {
                final int along = Math.min(last, c * step);
                final int x = side < 2 ? s.x0() + along : s.x0() + (side == 2 ? 0 : last);
                final int z = side < 2 ? s.z0() + (side == 0 ? 0 : last) : s.z0() + along;
                for (int y = s.top(); y >= OreCells.BOTTOM; y--) {
                    numbers.add(palette.of(blockAt(level, s, pos.set(x, y, z))));
                }
            }
        }
        final List<String> rows = new ArrayList<>();
        rows.add(String.join(CELL, Integer.toString(columns), Integer.toString(step), Integer.toString(s.layers()),
                Integer.toString(s.top()), Integer.toString(s.reached())));
        rows.addAll(palette.rows());
        return new Answer(true, rows, numbers);
    }

    /*
     * The survey's map between two heights, printed by the printer joined to the asking computer; what the printer
     * said, as text in JSON, whether it took it or not.
     */
    private static Answer map(final ServerLevel level, final NetworkUuid network, final IOsHost host, final int id,
                              final int low, final int high, final String user) {
        final Optional<SeismicSurvey> kept = SeismicSurveys.get(level, network, id);
        if (kept.isEmpty()) {
            return new Answer(false, List.of(), List.of());
        }
        final SeismicMapData map = SeismicMapData.of(kept.get(), Math.min(low, high), Math.max(low, high));
        final PrinterBlockEntity printer = Printers.defaultOf(level, host);
        final ProgramSpec spec = Programs.get(Programs.SEISMIC_VIEWER);
        final Printers.Result printed = Printers.printSeismic(level, printer, map.title(), Printers.machineName(host),
                spec == null ? map.title() : spec.displayName(), map.encode(), user);
        return new Answer(printed.job() != null, List.of(AnswerText.cell(printed.message())), List.of());
    }

    /* An ore body's centre marked on the asker's maps, among the places found, by its name. */
    private static Answer mark(final ServerLevel level, final ServerPlayer player, final String[] parts) {
        final BlockPos at = new BlockPos(number(parts, 0), number(parts, 1), number(parts, 2));
        final String name = parts.length > 3 ? parts[3] : "";
        MapMarkers.show(player, Marker.point("seismic_" + at.toShortString().replace(", ", "_"),
                MapMarkers.FOUND.id(), level.dimension(), at, Component.literal(name)));
        return new Answer(true, List.of(name), List.of());
    }

    /*
     * The network a survey is kept on: the one named last in the ask when the asker reaches it by the call right,
     * else the asker's own.
     */
    private static NetworkUuid kept(final ServerLevel level, final NetworkUuid own, final String[] parts,
                                    final int at) {
        if (at >= parts.length || parts[at].isBlank()) {
            return own;
        }
        final NetworkUuid asked;
        try {
            asked = new NetworkUuid(UUID.fromString(parts[at].trim()));
        } catch (final IllegalArgumentException e) {
            return own;
        }
        for (final FederationPath path : WanFederation.of(level).reachable(own, level.getGameTime())) {
            if (path.target().equals(asked) && path.allows(WanRight.CALL)) {
                return asked;
            }
        }
        return own;
    }

    /* Where the station that recorded a survey stands, when it is loaded. */
    @Nullable
    private static BlockPos stationAt(final ServerLevel level, final NetworkUuid network, final String name) {
        for (final SeismicStationBlockEntity station : SeismicStationBlockEntity.loaded(level)) {
            if (network.equals(station.network()) && station.name().equals(name)) {
                return station.getBlockPos();
            }
        }
        return null;
    }

    /* How long its imaging has taken so far, and about how long is left, in seconds; -1 for what is not known. */
    private static long[] times(final ServerLevel level, final NetworkUuid network, final SeismicSurvey s) {
        final Optional<SlurryJob> job = s.job() == 0 ? Optional.empty() : Slurry.job(level, network, s.job());
        if (job.isEmpty() || job.get().started() <= 0L) {
            return new long[] {-1L, -1L};
        }
        final SlurryJob j = job.get();
        final long until = j.state().over() && j.ended() > 0L ? j.ended() : level.getGameTime();
        long left = -1L;
        if (!j.state().over()) {
            for (final HbwInterfaceBlockEntity hub : Supercomputers.on(level, network)) {
                if (hub.nodeUuid().equals(j.supercomputer())) {
                    final double speed = Slurry.speed(Supercomputers.figures(level, hub), j);
                    left = speed <= 0.0 ? -1L : Math.round((j.work() - j.done()) / speed);
                }
            }
        }
        return new long[] {Math.max(0L, until - j.started()) / TICKS_PER_SECOND, left};
    }

    /* The block at {@code pos} as the survey knows it: "" below the layer imaged or where the world is not loaded. */
    private static String blockAt(final ServerLevel level, final SeismicSurvey s, final BlockPos pos) {
        if (pos.getY() < s.reached() || !level.isLoaded(pos)) {
            return UNKNOWN;
        }
        final BlockState state = level.getBlockState(pos);
        final String id = BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
        // An ore goes by the kind the survey counted it as, so the window knows the block of a slice for that ore.
        return !state.is(Tags.Blocks.ORES) || s.kinds().contains(id) ? id : SameOre.idOf(state.getBlock());
    }

    private static String clean(final String word) {
        return word.replace(CELL, "/");
    }

    private static int number(final String[] parts, final int at) {
        try {
            return at < parts.length ? Integer.parseInt(parts[at].trim()) : 0;
        } catch (final NumberFormatException e) {
            return 0;
        }
    }

    /** An answer: whether it was done, its rows and its numbers. */
    public record Answer(boolean ok, List<String> rows, List<Integer> numbers) {
    }

    /* The blocks of a slice or the outside, each by its place in the order first met. */
    private static final class Palette {

        private final Map<String, Integer> places = new HashMap<>();
        private final List<String> rows = new ArrayList<>();

        int of(final String block) {
            return places.computeIfAbsent(block, key -> {
                rows.add("P" + CELL + key);
                return places.size();
            });
        }

        List<String> rows() {
            return rows;
        }
    }
}
