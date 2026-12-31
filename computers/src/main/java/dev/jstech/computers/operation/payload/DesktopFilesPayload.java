/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload;

import dev.jstech.computers.gui.CdeStyle;
import dev.jstech.computers.gui.DroidixStyle;
import dev.jstech.computers.gui.UnixStyle;
import dev.jstech.computers.os.DesktopEffects;
import dev.jstech.computers.os.install.InstallerFlow;
import dev.jstech.computers.os.work.GraphicsLoad;
import dev.jstech.computers.program.ComputerSettings;
import dev.jstech.computers.program.DesktopLayout;
import dev.jstech.computers.program.StartTiles;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextBounds;
import dev.jstech.core.text.TextCodecs;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.List;
import java.util.Map;

/**
 * Server to client: the listing of the desktop folder for the Frames desktop background. Each entry
 * is a {@link DiskFilesPayload.WireFile} (path, extension, weight, read-only and directory flags),
 * rendered as an icon on the desktop. Reuses the Files app's wire type so there is one file model.
 *
 * <p>{@code iconCells} carries every free-positioned desktop icon's pinned grid cell, so the client
 * places those icons exactly where the player dropped them; an icon with no entry flows into the next
 * free auto-layout cell. {@code pinned} names the programs pinned to the panel, by program id path, in
 * the order they sit there, and {@code startTiles} the tiles of Frames 10's Start, each {@code <program>:<size>} in
 * the player's order. {@code defaultApps} holds the program chosen with Always for each extension.
 * {@code look} is the desktop's own look as the machine keeps it, which only that desktop reads: CDE's palette and
 * backdrops, or Droidix's theme, light and widgets.
 * {@code trashFull} says whether anything is in the desktop's trash, which is the picture its icon wears.
 * {@code sourceBuilt} names, by program id path, the installed programs the machine built from source, whose
 * windows hold a little less memory, so the desktop weighs a window the way the machine does.
 * {@code versions} gives, by program id path, the version each installed package is at, which is what an editor
 * reads the version of the language from: the machine's compiler knows the language up to its own number.
 * {@code leftOut} names the parts its programs were set up without ({@link #part}), which those programs then lack.
 * {@code unfit} names the programs a Preinstaller wrote onto its disk that this machine cannot run, and why.
 * {@code loadMbPerSecond} is how fast the machine loads a program, its disk at its processor's pace, which is how long
 * the desktop shows a program's start under way.
 * {@code drawingCost} is what a whole second of its era's middle graphics card takes of the machine's own, in
 * thousandths, 0 for one with no graphics: under a thousand on a better card, and more on an older one.
 */
public record DesktopFilesPayload(List<DiskFilesPayload.WireFile> files, String wallpaper, String look,
                                  String computerName, List<String> programs, List<String> sourceBuilt,
                                  List<WireIconCell> iconCells, Prefs prefs,
                                  List<WireCommunity> community, List<String> pinned, List<String> startTiles,
                                  Map<String, String> defaultApps, boolean trashFull, Map<String, String> versions,
                                  float loadMbPerSecond, List<WirePartition> partitions, List<String> missingRoles,
                                  List<String> missingPrograms, List<String> leftOut, List<WireUnfit> unfit,
                                  int drawingCost)
        implements CustomPacketPayload {

    /** How many of the system's roles, and of the programs whose file is gone, a listing names at most. */
    public static final int MAX_MISSING = 32;

    /**
     * A listing of a system nothing of which was deleted: {@code missingRoles} names what the system goes without
     * for files of its own a player deleted (shell, network and the rest), {@code missingPrograms} the programs,
     * by id, whose executable is gone.
     */
    public DesktopFilesPayload(final List<DiskFilesPayload.WireFile> files, final String wallpaper,
                               final String look, final String computerName, final List<String> programs,
                               final List<String> sourceBuilt, final List<WireIconCell> iconCells, final Prefs prefs,
                               final List<WireCommunity> community, final List<String> pinned,
                               final List<String> startTiles, final Map<String, String> defaultApps,
                               final boolean trashFull, final Map<String, String> versions,
                               final float loadMbPerSecond, final List<WirePartition> partitions) {
        this(files, wallpaper, look, computerName, programs, sourceBuilt, iconCells, prefs, community, pinned,
                startTiles, defaultApps, trashFull, versions, loadMbPerSecond, partitions, List.of(), List.of());
    }

    /** A listing of a machine whose programs were all set up whole. */
    public DesktopFilesPayload(final List<DiskFilesPayload.WireFile> files, final String wallpaper,
                               final String look, final String computerName, final List<String> programs,
                               final List<String> sourceBuilt, final List<WireIconCell> iconCells, final Prefs prefs,
                               final List<WireCommunity> community, final List<String> pinned,
                               final List<String> startTiles, final Map<String, String> defaultApps,
                               final boolean trashFull, final Map<String, String> versions,
                               final float loadMbPerSecond, final List<WirePartition> partitions,
                               final List<String> missingRoles, final List<String> missingPrograms) {
        this(files, wallpaper, look, computerName, programs, sourceBuilt, iconCells, prefs, community, pinned,
                startTiles, defaultApps, trashFull, versions, loadMbPerSecond, partitions, missingRoles,
                missingPrograms, List.of(), List.of());
    }

    /** A listing of a machine whose graphics card is just what its era's programs are made for. */
    public DesktopFilesPayload(final List<DiskFilesPayload.WireFile> files, final String wallpaper,
                               final String look, final String computerName, final List<String> programs,
                               final List<String> sourceBuilt, final List<WireIconCell> iconCells, final Prefs prefs,
                               final List<WireCommunity> community, final List<String> pinned,
                               final List<String> startTiles, final Map<String, String> defaultApps,
                               final boolean trashFull, final Map<String, String> versions,
                               final float loadMbPerSecond, final List<WirePartition> partitions,
                               final List<String> missingRoles, final List<String> missingPrograms,
                               final List<String> leftOut, final List<WireUnfit> unfit) {
        this(files, wallpaper, look, computerName, programs, sourceBuilt, iconCells, prefs, community, pinned,
                startTiles, defaultApps, trashFull, versions, loadMbPerSecond, partitions, missingRoles,
                missingPrograms, leftOut, unfit, GraphicsLoad.WHOLE);
    }

    /**
     * A program this machine cannot run.
     *
     * @param program its id path
     * @param why     what the machine lacks, in its setup's words
     */
    public record WireUnfit(String program, Text why) {

        public static final StreamCodec<RegistryFriendlyByteBuf, WireUnfit> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.stringUtf8(PayloadCodecs.MOST_PROGRAM_ID), WireUnfit::program,
                TextCodecs.STREAM_CODEC, WireUnfit::why, WireUnfit::new);
    }

    /**
     * The memory block a classic Quince system was told to open a program in, by its Get Info.
     *
     * @param program     the program's id path
     * @param minimumMb   the least it opens in
     * @param preferredMb what it opens in when that much is free
     */
    public record WirePartition(String program, int minimumMb, int preferredMb) {

        public static final StreamCodec<RegistryFriendlyByteBuf, WirePartition> STREAM_CODEC =
                StreamCodec.composite(
                        ByteBufCodecs.stringUtf8(PayloadCodecs.MOST_PROGRAM_ID), WirePartition::program,
                        ByteBufCodecs.VAR_INT, WirePartition::minimumMb,
                        ByteBufCodecs.VAR_INT, WirePartition::preferredMb,
                        WirePartition::new);
    }

    /** The longest any desktop's own look is written. */
    public static final int MOST_LOOK = Math.max(CdeStyle.MOST_LETTERS,
            Math.max(DroidixStyle.MOST_LETTERS, UnixStyle.MOST_LETTERS));
    public static final int MAX_FILES = 256;
    public static final int MAX_ICON_CELLS = DesktopLayout.MOST_ICON_CELLS;
    public static final int MAX_PINNED = ComputerSettings.MAX_PINNED;
    public static final int MAX_TILES = StartTiles.MAX;
    public static final int MAX_DEFAULT_APPS = ComputerSettings.MAX_DEFAULT_APPS;

    /** How many player-written programs one desktop shows; the same cap the Mirror's shelf has. */
    public static final int MAX_COMMUNITY = 64;

    /* A tile as it is sent: its program's id, then a colon and the letter of its size. */
    private static final int MOST_TILE_LETTERS = PayloadCodecs.MOST_PROGRAM_ID + 2;
    /* The longest name of one of the system's roles, and of a program whose file is gone. */
    private static final int MOST_MISSING_LETTERS = 64;
    /* The longest name of a part a program went without: the program's id, a slash and the part's. */
    private static final int MOST_PART_LETTERS = 96;
    private static final StreamCodec<ByteBuf, List<String>> LEFT_OUT =
            ByteBufCodecs.stringUtf8(MOST_PART_LETTERS).apply(ByteBufCodecs.list());
    /*
     * As many as the machine has, with no most: the server says it of the programs the mods brought, and a mod may
     * bring any number. The caps there were, sixteen, then 128, then 256, were each outgrown.
     */
    private static final StreamCodec<ByteBuf, List<String>> PROGRAM_IDS =
            ByteBufCodecs.stringUtf8(PayloadCodecs.MOST_PROGRAM_ID).apply(ByteBufCodecs.list());
    private static final StreamCodec<ByteBuf, List<String>> PINNED_IDS =
            ByteBufCodecs.stringUtf8(PayloadCodecs.MOST_PROGRAM_ID).apply(ByteBufCodecs.list(MAX_PINNED));
    private static final StreamCodec<ByteBuf, List<String>> TILES =
            ByteBufCodecs.stringUtf8(MOST_TILE_LETTERS).apply(ByteBufCodecs.list(MAX_TILES));
    private static final StreamCodec<ByteBuf, List<String>> MISSING =
            ByteBufCodecs.stringUtf8(MOST_MISSING_LETTERS).apply(ByteBufCodecs.list(MAX_MISSING));

    /**
     * A program the player installed from the Mirror, as the desktop needs it.
     *
     * <p>Only what it takes to put an icon on the desktop and start the thing: what it is called, which
     * icon it asked for, and the listing to run. Everything else about it stays on the server.
     */
    public record WireCommunity(String name, String icon, String entry) {
    }

    /**
     * The desktop-relevant per-computer settings the chrome applies: accent override, brightness, clock,
     * whether the taskbar app strip is centered (a Frames 11 look) or left-aligned, dark mode, the scale, and the
     * system's visual effects.
     */
    public record Prefs(int accent, int brightness, boolean clock12h, boolean taskbarCentered, boolean darkMode,
                        int scale, DesktopEffects effects) {

        public static final StreamCodec<RegistryFriendlyByteBuf, Prefs> STREAM_CODEC = StreamCodec.of(
                (buf, p) -> {
                    buf.writeInt(p.accent);
                    buf.writeVarInt(p.brightness);
                    buf.writeBoolean(p.clock12h);
                    buf.writeBoolean(p.taskbarCentered);
                    buf.writeBoolean(p.darkMode);
                    buf.writeVarInt(p.scale);
                    DesktopEffects.STREAM_CODEC.encode(buf, p.effects);
                },
                buf -> new Prefs(buf.readInt(), buf.readVarInt(), buf.readBoolean(), buf.readBoolean(),
                        buf.readBoolean(), buf.readVarInt(), DesktopEffects.STREAM_CODEC.decode(buf)));
    }

    /** One pinned desktop icon: its stable id ({@code app:<label>} / {@code file:<name>}) and packed grid cell. */
    public record WireIconCell(String key, int cell) {

        public static final StreamCodec<RegistryFriendlyByteBuf, WireIconCell> STREAM_CODEC =
                StreamCodec.composite(
                        ByteBufCodecs.stringUtf8(80), WireIconCell::key,
                        ByteBufCodecs.INT, WireIconCell::cell,
                        WireIconCell::new);
    }

    public static final CustomPacketPayload.Type<DesktopFilesPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "desktop_files"));

    /*
     * Written out by hand: composite takes six pairs and this carries fourteen things. The alternative was
     * to bundle two of them into a record nobody else wants, which would have cost a reader more than
     * these two short methods do.
     */
    public static final StreamCodec<RegistryFriendlyByteBuf, DesktopFilesPayload> STREAM_CODEC =
            StreamCodec.of(DesktopFilesPayload::encode, DesktopFilesPayload::decode);

    private static void encode(final RegistryFriendlyByteBuf buf, final DesktopFilesPayload payload) {
        // Cut to what the packet carries rather than refused: this packet is what puts a desktop in front of somebody.
        DiskFilesPayload.WireFile.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_FILES))
                .encode(buf, payload.files.size() > MAX_FILES ? payload.files.subList(0, MAX_FILES) : payload.files);
        // A picture of the player's own hangs by its whole path, the longest a disk holds, with its prefix.
        buf.writeUtf(TextBounds.clip(payload.wallpaper, PayloadCodecs.MOST_PATH), PayloadCodecs.MOST_PATH);
        buf.writeUtf(TextBounds.clip(payload.look, MOST_LOOK), MOST_LOOK);
        /*
         * A name as long as a name may be. Written at that length, and cut to it rather than refused: this
         * packet is what puts a desktop in front of somebody, and a name a letter too long used to throw here
         * and leave them with no desktop at all.
         */
        buf.writeUtf(TextBounds.clip(payload.computerName, InstallerFlow.MOST_NAME_LETTERS),
                InstallerFlow.MOST_NAME_LETTERS);
        PROGRAM_IDS.encode(buf, payload.programs);
        PROGRAM_IDS.encode(buf, payload.sourceBuilt);
        WireIconCell.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_ICON_CELLS)).encode(buf, payload.iconCells);
        Prefs.STREAM_CODEC.encode(buf, payload.prefs);
        buf.writeVarInt(Math.min(payload.community.size(), MAX_COMMUNITY));
        for (int i = 0; i < payload.community.size() && i < MAX_COMMUNITY; i++) {
            final WireCommunity one = payload.community.get(i);
            // Cut, never refused: a cap on writeUtf drops the connection, and these names are the player's.
            buf.writeUtf(TextBounds.clip(one.name(), 32), 32);
            buf.writeUtf(TextBounds.clip(one.icon(), 16), 16);
            buf.writeUtf(TextBounds.clip(one.entry(), 128), 128);
        }
        PINNED_IDS.encode(buf, payload.pinned);
        TILES.encode(buf, payload.startTiles);
        buf.writeVarInt(Math.min(payload.defaultApps.size(), MAX_DEFAULT_APPS));
        int written = 0;
        for (final Map.Entry<String, String> one : payload.defaultApps.entrySet()) {
            if (written++ == MAX_DEFAULT_APPS) {
                break;
            }
            buf.writeUtf(TextBounds.clip(one.getKey(), 32), 32);
            buf.writeUtf(TextBounds.clip(one.getValue(), 64), 64);
        }
        buf.writeBoolean(payload.trashFull);
        buf.writeVarInt(payload.versions.size());
        for (final Map.Entry<String, String> one : payload.versions.entrySet()) {
            buf.writeUtf(TextBounds.clip(one.getKey(), PayloadCodecs.MOST_PROGRAM_ID), PayloadCodecs.MOST_PROGRAM_ID);
            buf.writeUtf(TextBounds.clip(one.getValue(), 16), 16);
        }
        buf.writeFloat(payload.loadMbPerSecond);
        WirePartition.STREAM_CODEC.apply(ByteBufCodecs.list()).encode(buf, payload.partitions);
        MISSING.encode(buf, payload.missingRoles);
        MISSING.encode(buf, payload.missingPrograms);
        LEFT_OUT.encode(buf, payload.leftOut);
        WireUnfit.STREAM_CODEC.apply(ByteBufCodecs.list()).encode(buf, payload.unfit);
        buf.writeVarInt(payload.drawingCost);
    }

    private static DesktopFilesPayload decode(final RegistryFriendlyByteBuf buf) {
        final List<DiskFilesPayload.WireFile> files =
                DiskFilesPayload.WireFile.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_FILES)).decode(buf);
        final String wallpaper = buf.readUtf(PayloadCodecs.MOST_PATH);
        final String look = buf.readUtf(MOST_LOOK);
        final String computerName = buf.readUtf(InstallerFlow.MOST_NAME_LETTERS);
        final List<String> programs = PROGRAM_IDS.decode(buf);
        final List<String> sourceBuilt = PROGRAM_IDS.decode(buf);
        final List<WireIconCell> cells =
                WireIconCell.STREAM_CODEC.apply(ByteBufCodecs.list(MAX_ICON_CELLS)).decode(buf);
        final Prefs prefs = Prefs.STREAM_CODEC.decode(buf);
        final int count = Math.min(buf.readVarInt(), MAX_COMMUNITY);
        final List<WireCommunity> community = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            community.add(new WireCommunity(buf.readUtf(32), buf.readUtf(16), buf.readUtf(128)));
        }
        final List<String> pinned = PINNED_IDS.decode(buf);
        final List<String> startTiles = TILES.decode(buf);
        final int apps = Math.min(buf.readVarInt(), MAX_DEFAULT_APPS);
        final Map<String, String> defaultApps = new LinkedHashMap<>();
        for (int i = 0; i < apps; i++) {
            defaultApps.put(buf.readUtf(32), buf.readUtf(64));
        }
        final boolean trashFull = buf.readBoolean();
        final int versionCount = buf.readVarInt();
        final Map<String, String> versions = new LinkedHashMap<>();
        for (int i = 0; i < versionCount; i++) {
            versions.put(buf.readUtf(PayloadCodecs.MOST_PROGRAM_ID), buf.readUtf(16));
        }
        final float loadMbPerSecond = buf.readFloat();
        final List<WirePartition> partitions =
                WirePartition.STREAM_CODEC.apply(ByteBufCodecs.list()).decode(buf);
        final List<String> missingRoles = MISSING.decode(buf);
        final List<String> missingPrograms = MISSING.decode(buf);
        final List<String> leftOut = LEFT_OUT.decode(buf);
        final List<WireUnfit> unfit = WireUnfit.STREAM_CODEC.apply(ByteBufCodecs.list()).decode(buf);
        return new DesktopFilesPayload(files, wallpaper, look, computerName, programs, sourceBuilt, cells, prefs,
                community, pinned, startTiles, defaultApps, trashFull, versions, loadMbPerSecond, partitions,
                missingRoles, missingPrograms, leftOut, unfit, buf.readVarInt());
    }

    /*
     * Copied on the way in, so what the desktop is handed cannot change under it after it arrives, and held to what
     * the listing carries, which past its cap would throw as it is written. A pin or a tile is any word a player
     * typed at a prompt, and this listing also draws the lit monitors in sight: one word too long would drop every
     * player who came near.
     */
    public DesktopFilesPayload {
        files = List.copyOf(files);
        programs = PayloadCodecs.fitting(programs, PayloadCodecs.MOST_PROGRAM_ID);
        sourceBuilt = PayloadCodecs.fitting(sourceBuilt, PayloadCodecs.MOST_PROGRAM_ID);
        iconCells = PayloadCodecs.first(iconCells, MAX_ICON_CELLS);
        community = List.copyOf(community);
        pinned = PayloadCodecs.fitting(pinned, PayloadCodecs.MOST_PROGRAM_ID, MAX_PINNED);
        startTiles = PayloadCodecs.fitting(startTiles, MOST_TILE_LETTERS, MAX_TILES);
        defaultApps = Map.copyOf(defaultApps);
        versions = Map.copyOf(versions);
        partitions = partitions.stream().filter(one -> one.program().length() <= PayloadCodecs.MOST_PROGRAM_ID)
                .toList();
        missingRoles = PayloadCodecs.fitting(missingRoles, MOST_MISSING_LETTERS, MAX_MISSING);
        missingPrograms = PayloadCodecs.fitting(missingPrograms, MOST_MISSING_LETTERS, MAX_MISSING);
        leftOut = PayloadCodecs.fitting(leftOut, MOST_PART_LETTERS);
        unfit = unfit.stream().filter(one -> one.program().length() <= PayloadCodecs.MOST_PROGRAM_ID).toList();
    }

    /** A part an installed program was set up without, as {@code leftOut} names it. */
    public static String part(final String program, final String part) {
        return program + "/" + part;
    }

    @Override
    public CustomPacketPayload.Type<DesktopFilesPayload> type() {
        return TYPE;
    }
}
