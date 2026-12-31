/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.client.light;

import com.mojang.logging.LogUtils;
import dev.jstech.core.client.moving.ClientMovingStructures;
import dev.jstech.core.light.LampBlockEntity;
import dev.jstech.core.light.LightColours;
import dev.jstech.core.light.LightCurve;
import dev.jstech.core.light.LightField;
import dev.jstech.core.light.LightFlood;
import dev.jstech.core.light.LightMath;
import dev.jstech.core.light.LightingSettings;
import dev.jstech.core.stepaside.StepAside;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.LongSet;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.ChunkEvent;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

/**
 * The light of everything that shines around the player, summed place by place ({@link LightField}): the blocks that
 * give light in their colours ({@link LightColours}), the lamps of the lighting kit and the places their spotlights
 * light, the dynamic light the player's game lays, and what shines a little and lights nothing the game counts. What
 * draws the world asks a place for its light and has it at once.
 *
 * <p>A section is looked at when it comes within reach and again when a block in it or beside it changes what light
 * does, a batch a tick, away from the main thread: there each source's light is spread through the blocks
 * ({@link LightFlood}). The main thread only hands the batch over, and lays what comes back into the field a little at
 * a time; the sections drawn otherwise by it are built again. A section where a block that gives light changed, or a
 * lamp turned on or off, is looked at on the main thread in the tick it changed, its other sources' light kept, so the
 * light's colour and glow show with the block, as the game's own light does. With the Core's light off, nothing of
 * this is done and nothing of it is kept.
 */
public final class ColouredLights {

    private static final Logger LOGGER = LogUtils.getLogger();
    /* The light of every source, summed; and each source's own as it was laid in it, to take away when it goes. */
    private static final LightField FIELD = new LightField();
    private static final Map<LightSource.Spot, Laid> LAID = new HashMap<>();
    /* A section's sources, swapped in whole; and the sections whose blocks have not changed since they were found. */
    private static final Map<Long, List<LightSource>> BY_SECTION = new HashMap<>();
    private static final LongSet SETTLED = new LongOpenHashSet();
    /* Daylight's colour below tinting blocks, by place; the places each section's gave; the sections holding any. */
    private static final Map<Long, Integer> SKY = new ConcurrentHashMap<>();
    private static final Map<Long, long[]> SKY_BY_SECTION = new HashMap<>();
    private static final Set<Long> SKY_SECTIONS = ConcurrentHashMap.newKeySet();
    /*
     * The sections to look at in this tick, out of their turn, as a block there that gives light or tints it changed;
     * those among them whose light may go another way now; and the stamp each was last looked at so, for a batch the
     * worker began before not to be taken for it.
     */
    private static final Set<Long> NOW = new LinkedHashSet<>();
    private static final Set<Long> NOW_ANEW = new HashSet<>();
    private static final Map<Long, Long> LOOKED_NOW = new HashMap<>();
    /* What the worker looked at and is not laid yet; and the sections to build again once it is. */
    private static final Deque<LightSources.Looked> WAITING = new ArrayDeque<>();
    private static final LongSet TOUCHED = new LongOpenHashSet();
    /* The most sections looked at out of their turn a tick; the rest wait for the next. */
    private static final int NOW_A_TICK = 16;
    /* The one thread the sections are looked at on, below the game's own, so it never holds a frame up. */
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(work -> {
        final Thread thread = new Thread(work, "jscore-coloured-light");
        thread.setDaemon(true);
        thread.setPriority(Thread.MIN_PRIORITY);
        return thread;
    });
    private static final int SECTIONS_A_TICK = 48;
    /* How many sections nothing is known to have changed in are looked at again a tick, in case something did. */
    private static final int AGAIN_A_TICK = 2;
    /* How long the main thread lays light a tick at most, in nanoseconds; and how often the sections near are listed. */
    private static final long LAYING_NANOS = 1_500_000L;
    private static final int LIST_EVERY = 20;
    private static final int SECTION = 16;
    private static final int AROUND = 27;
    private static final ThreadLocal<Near> LAST = new ThreadLocal<>();
    /* Changed whenever the light does, so a building thread's last answer is known stale. */
    private static final AtomicInteger VERSION = new AtomicInteger();
    /* The sky's light is told in quarters, so the world is built again only four times as day turns to night. */
    private static final float SKY_STEPS = 4.0F;
    private static final double NANOS_A_MILLI = 1_000_000.0;

    private static List<Long> queue = List.of();
    private static long queuedAt;
    private static long queuedTick;
    private static int next;
    private static volatile List<LightSource> glowing = List.of();
    /* The dynamic light wanted now, and that laid. */
    private static List<LightSource> movingWanted = List.of();
    private static List<LightSource> moving = List.of();
    /* How the game draws light now, and what that was worked out from. */
    private static volatile LightCurve curve = new LightCurve(0, 0, false, 1);
    @Nullable
    private static Drawing drawing;
    @Nullable
    private static ClientLevel world;
    /* Whether the light is being looked after, and whether its colours are, not only its glow. */
    private static boolean working;
    private static volatile boolean colouring;
    @Nullable
    private static Future<Batch> pending;
    /* The stamp the pending batch was begun at; stamps count up as sections are looked at and batches begun. */
    private static long pendingStamp;
    private static long stamp;
    /* The lit lamps' own light last tick, by place, to tell when one turns on, off or to another light. */
    private static Map<Long, List<LightSource>> lampsBefore = Map.of();
    private static volatile double lastTickMillis;
    private static boolean warned;

    private ColouredLights() {
    }

    /** How long the main thread spent on coloured light in its last tick, in milliseconds; the worker spares it. */
    public static double lastTickMillis() {
        return lastTickMillis;
    }

    /** How many sources' light is spread now. */
    public static int spread() {
        return LAID.size();
    }

    /** Whether light of any source the Core knows falls at {@code pos} now. */
    public static boolean lights(final BlockPos pos) {
        return FIELD.sum(pos.getX(), pos.getY(), pos.getZ()) != 0;
    }

    /**
     * Looks at {@code sections} again now rather than at their turn: the blocks there changed hands with a moving
     * structure's, and their glow and coloured light go with them in the frame they do.
     */
    public static void lookAgain(final List<Long> sections) {
        final ClientLevel level = Minecraft.getInstance().level;
        if (level != null && working && level == world) {
            lookNow(level, sections, true);
        }
    }

    /**
     * Tells coloured light that the block at {@code pos} changed on the player's game, from {@code before} to
     * {@code after}. Where either gives light (not the light standing in the air), its section is looked at in this
     * tick; where light goes through the one otherwise than through the other, so may the light of every source near,
     * which is worked out again at its turn, or in this tick where the block tints it.
     */
    public static void blockChanged(final BlockPos pos, final BlockState before, final BlockState after) {
        if (before == after || !working) {
            return;
        }
        final long section = SectionPos.asLong(pos);
        if (LightColours.tints(before) || LightColours.tints(after)) {
            NOW.addAll(beside(section));
            NOW_ANEW.addAll(beside(section));
            return;
        }
        final boolean otherwise = dims(before) != dims(after);
        if (otherwise) {
            beside(section).forEach(SETTLED::remove);
        }
        if (LightSources.gives(before) || LightSources.gives(after)) {
            NOW.add(section);
            if (otherwise) {
                NOW_ANEW.add(section);
            }
        }
    }

    static void listen() {
        NeoForge.EVENT_BUS.addListener(ClientTickEvent.Post.class, event -> tick());
        NeoForge.EVENT_BUS.addListener(ClientPlayerNetworkEvent.LoggingOut.class, event -> stop());
        NeoForge.EVENT_BUS.addListener(ChunkEvent.Load.class, event -> {
            if (working && event.getLevel() == world) {
                // What was found in the chunks beside it was found with this one's blocks missing or others.
                final int x = event.getChunk().getPos().x;
                final int z = event.getChunk().getPos().z;
                SETTLED.removeIf(section -> Math.abs(SectionPos.x(section) - x) <= 1
                        && Math.abs(SectionPos.z(section) - z) <= 1);
            }
        });
    }

    /** Whether light is drawn in its colours now. */
    static boolean colouring() {
        return colouring;
    }

    /** How the game draws light now. */
    static LightCurve curve() {
        return curve;
    }

    /** A number that changes whenever the light anywhere, or how it is drawn, does. */
    static int version() {
        return VERSION.get();
    }

    /** The light of every source, summed place by place. */
    static LightField field() {
        return FIELD;
    }

    /**
     * The light in the section {@code section} and those beside it. Asked for each block as the world's mesh is built,
     * so each building thread keeps the last section's answer until the light changes.
     */
    static Near near(final long section) {
        final Near last = LAST.get();
        final int now = VERSION.get();
        if (last != null && last.section == section && last.version == now) {
            return last;
        }
        final Near near = new Near(section, now);
        LAST.set(near);
        return near;
    }

    /** Daylight's colour at {@code pos}, below tinting blocks; white where it has none. */
    static int skyTint(final BlockPos pos) {
        final Integer colour = SKY.get(pos.asLong());
        return colour == null ? LightMath.WHITE : colour;
    }

    /** The blocks that glow, for their halos. */
    static List<LightSource> glowing() {
        return glowing;
    }

    /** Sets the dynamic light the player's game lays, as sources; it is drawn once it is spread. */
    static void dynamic(final List<LightSource> sources) {
        movingWanted = working ? List.copyOf(sources) : List.of();
    }

    private static void tick() {
        final long started = System.nanoTime();
        final Minecraft minecraft = Minecraft.getInstance();
        final ClientLevel level = minecraft.level;
        final LocalPlayer player = minecraft.player;
        if (level == null || player == null || !LightingSettings.enabled() || StepAside.COLOURED_LIGHT.steps()) {
            if (working) {
                stop();
            }
            lastTickMillis = 0;
            return;
        }
        if (level != world || LightingSettings.coloured() != colouring || !working) {
            // The world whose light was looked after is gone, or its colours were turned on or off.
            stop();
            begin(level);
        }
        curveOf(minecraft, level);
        lampsChanged(level);
        if (!NOW.isEmpty()) {
            nowChanged(level);
        }
        if (pending == null || pending.isDone()) {
            if (pending != null) {
                take(level, pending, pendingStamp);
                pending = null;
            }
            layWaiting(started);
            if (WAITING.isEmpty()) {
                flush();
                send(level, player);
            }
        } else {
            layWaiting(started);
        }
        lastTickMillis = (System.nanoTime() - started) / NANOS_A_MILLI;
    }

    private static void begin(final ClientLevel level) {
        world = level;
        working = true;
        colouring = LightingSettings.coloured();
        drawing = null;
    }

    /* Hands the worker the next sections to look at, those not looked at since they changed first. */
    private static void send(final ClientLevel level, final LocalPlayer player) {
        final long at = SectionPos.asLong(player.blockPosition());
        final long now = level.getGameTime();
        if (queue.isEmpty() || at != queuedAt || now - queuedTick >= LIST_EVERY || now < queuedTick) {
            queuedAt = at;
            queuedTick = now;
            final List<Long> around = around(player.blockPosition());
            // A moving structure's blocks are out in the yard: its sections are looked at while it is near.
            around.addAll(ClientMovingStructures.yardSectionsNear(player.position(), LightingSettings.reach()));
            queue = around;
            forgetBut(new LongOpenHashSet(around));
        }
        final List<Long> batch = new ArrayList<>(SECTIONS_A_TICK);
        for (int i = 0; i < queue.size() && batch.size() < SECTIONS_A_TICK; i++) {
            final long section = queue.get(i);
            if (!SETTLED.contains(section)) {
                batch.add(section);
            }
        }
        for (int i = 0; i < AGAIN_A_TICK && !queue.isEmpty(); i++) {
            next = (next + 1) % queue.size();
            final long section = queue.get(next);
            if (!batch.contains(section)) {
                batch.add(section);
            }
        }
        batch.forEach(section -> SETTLED.add(section.longValue()));
        final Map<Long, List<LightSource>> lamps = lampsBefore;
        final List<LightSource> wanted = movingWanted;
        final List<LightSource> unlaid = wanted.stream().filter(source -> !LAID.containsKey(source.spot())).toList();
        final boolean spread = colouring;
        pending = WORKER.submit(() -> new Batch(level, LightSources.look(level, batch, lamps, Map.of(), spread),
                wanted, spread ? LightSources.floods(level, unlaid) : Map.of()));
        pendingStamp = ++stamp;
    }

    /* Looks on the main thread at the sections a block that gives light changed in. */
    private static void nowChanged(final ClientLevel level) {
        final List<Long> kept = new ArrayList<>();
        final List<Long> anew = new ArrayList<>();
        final Iterator<Long> it = NOW.iterator();
        while (it.hasNext() && kept.size() + anew.size() < NOW_A_TICK) {
            final Long section = it.next();
            it.remove();
            (NOW_ANEW.remove(section) ? anew : kept).add(section);
        }
        if (!kept.isEmpty()) {
            lookNow(level, kept, false);
        }
        if (!anew.isEmpty()) {
            lookNow(level, anew, true);
        }
    }

    /*
     * Looks at {@code sections} on the main thread now; the worker's batch begun before is not taken for them. The
     * light of the sources that stay is worked out again only where {@code anew} says it may go another way.
     */
    private static void lookNow(final ClientLevel level, final List<Long> sections, final boolean anew) {
        final Map<LightSource.Spot, LightFlood> known = new HashMap<>();
        if (!anew) {
            for (final long section : sections) {
                for (final LightSource source : sourcesOf(section)) {
                    final Laid laid = LAID.get(source.spot());
                    if (laid != null) {
                        known.put(source.spot(), laid.flood());
                    }
                }
            }
        }
        final long now = ++stamp;
        for (final LightSources.Looked looked : LightSources.look(level, sections, LightSources.lamps(level), known,
                colouring)) {
            LOOKED_NOW.put(looked.section(), now);
            SETTLED.add(looked.section());
            lay(looked);
        }
        flush();
    }

    /* The lamps turned on, off or to another light since the last tick: their sections are looked at now. */
    private static void lampsChanged(final ClientLevel level) {
        final Map<Long, List<LightSource>> now = LightSources.lamps(level);
        if (now.equals(lampsBefore)) {
            return;
        }
        final Set<Long> sections = new HashSet<>(now.keySet());
        sections.addAll(lampsBefore.keySet());
        for (final Long section : sections) {
            if (!Objects.equals(now.get(section), lampsBefore.get(section))) {
                NOW.add(section);
            }
        }
        lampsBefore = now;
    }

    /* Takes a batch back from the worker, if it was for this world, but for the sections looked at since it began. */
    private static void take(final ClientLevel level, final Future<Batch> done, final long begun) {
        try {
            final Batch batch = done.get();
            if (batch.level() == level) {
                for (final LightSources.Looked looked : batch.sections()) {
                    if (LOOKED_NOW.getOrDefault(looked.section(), Long.MIN_VALUE) < begun) {
                        WAITING.add(looked);
                    }
                }
                layMoving(batch.moving(), batch.movingFloods());
            }
            // A later batch is begun after every look so far: none of them can be newer than it.
            LOOKED_NOW.values().removeIf(at -> at < begun);
        } catch (final ExecutionException failed) {
            if (!warned) {
                warned = true;
                LOGGER.warn("Coloured light could not be worked out for a batch of sections", failed.getCause());
            }
        } catch (final InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        }
    }

    /* Lays what the worker found, for as long as a tick may take of it; what is left waits for the next. */
    private static void layWaiting(final long started) {
        while (!WAITING.isEmpty() && System.nanoTime() - started < LAYING_NANOS) {
            lay(WAITING.poll());
        }
    }

    /* Lays the light of a section's sources in the field: what went is taken away and what came is added. */
    private static void lay(final LightSources.Looked looked) {
        final List<LightSource> before = sourcesOf(looked.section());
        final List<LightSource> now = looked.sources();
        if (now.isEmpty()) {
            BY_SECTION.remove(looked.section());
        } else {
            BY_SECTION.put(looked.section(), now);
        }
        if (!before.equals(now)) {
            listGlowing();
        }
        final Map<LightSource.Spot, LightSource> wanted = new HashMap<>();
        now.forEach(source -> wanted.putIfAbsent(source.spot(), source));
        for (final LightSource gone : before) {
            final Laid laid = LAID.get(gone.spot());
            final LightSource stays = wanted.get(gone.spot());
            if (laid != null && (stays == null || stays.strength() != laid.strength()
                    || !laid.flood().equals(looked.floods().get(gone.spot())))) {
                lift(gone.spot());
            }
        }
        wanted.forEach((spot, source) -> add(source, looked.floods().get(spot)));
        shade(looked.section(), looked.shades());
    }

    /* Swaps the dynamic light laid for {@code now}, those of it not laid yet spread in {@code floods}. */
    private static void layMoving(final List<LightSource> now, final Map<LightSource.Spot, LightFlood> floods) {
        if (moving.equals(now)) {
            return;
        }
        final Set<LightSource.Spot> stay = new HashSet<>();
        now.forEach(source -> stay.add(source.spot()));
        for (final LightSource gone : moving) {
            if (!stay.contains(gone.spot())) {
                lift(gone.spot());
            }
        }
        now.forEach(source -> add(source, floods.get(source.spot())));
        moving = now;
    }

    /* Adds a source's light to the field, unless it is there or gives none. */
    private static void add(final LightSource source, @Nullable final LightFlood flood) {
        if (flood == null || source.strength() <= 0 || LAID.containsKey(source.spot())) {
            return;
        }
        LAID.put(source.spot(), new Laid(flood, source.strength()));
        FIELD.add(flood, source.strength(), source.kind() != LightSource.Kind.FAINT, TOUCHED::add);
    }

    private static void lift(final LightSource.Spot spot) {
        final Laid laid = LAID.remove(spot);
        if (laid != null) {
            FIELD.remove(laid.flood(), laid.strength(), spot.kind() != LightSource.Kind.FAINT, TOUCHED::add);
        }
    }

    /* Has the sections drawn otherwise now built again. */
    private static void flush() {
        if (TOUCHED.isEmpty()) {
            return;
        }
        VERSION.incrementAndGet();
        final LongIterator it = TOUCHED.iterator();
        while (it.hasNext()) {
            rebuild(it.nextLong());
        }
        TOUCHED.clear();
    }

    private static List<LightSource> sourcesOf(final long section) {
        return BY_SECTION.getOrDefault(section, List.of());
    }

    private static void listGlowing() {
        final List<LightSource> out = new ArrayList<>();
        BY_SECTION.values().forEach(sources -> {
            for (final LightSource source : sources) {
                if (source.glow() > 0) {
                    out.add(source);
                }
            }
        });
        glowing = List.copyOf(out);
    }

    /* How the game draws light now; where that changed, everything lit is built again. */
    private static void curveOf(final Minecraft minecraft, final ClientLevel level) {
        final Drawing now = new Drawing(minecraft.options.gamma().get(), level.dimensionType().ambientLight(),
                level.effects().forceBrightLightmap(), Math.round(level.getSkyDarken(1.0F) * SKY_STEPS) / SKY_STEPS);
        if (now.equals(drawing)) {
            return;
        }
        drawing = now;
        curve = new LightCurve(now.gamma(), now.ambient(), now.bright(), now.daylight());
        FIELD.each(section -> beside(section).forEach(TOUCHED::add));
        SKY_SECTIONS.forEach(section -> beside(section).forEach(TOUCHED::add));
        VERSION.incrementAndGet();
        flush();
    }

    /* Swaps in daylight's colours below a section's tinting blocks. */
    private static void shade(final long section, final Map<Long, Integer> shades) {
        final long[] before = SKY_BY_SECTION.getOrDefault(section, new long[0]);
        final long[] now = shades.keySet().stream().mapToLong(Long::longValue).sorted().toArray();
        boolean same = Arrays.equals(before, now);
        for (int i = 0; same && i < now.length; i++) {
            same = Objects.equals(SKY.get(now[i]), shades.get(now[i]));
        }
        if (same) {
            return;
        }
        final Set<Long> touched = new HashSet<>();
        for (final long cell : before) {
            SKY.remove(cell);
            touched.add(SectionPos.asLong(BlockPos.of(cell)));
        }
        SKY.putAll(shades);
        for (final long cell : now) {
            touched.add(SectionPos.asLong(BlockPos.of(cell)));
        }
        if (now.length == 0) {
            SKY_BY_SECTION.remove(section);
        } else {
            SKY_BY_SECTION.put(section, now);
        }
        SKY_SECTIONS.clear();
        for (final long cell : SKY.keySet()) {
            SKY_SECTIONS.add(SectionPos.asLong(BlockPos.of(cell)));
        }
        touched.forEach(each -> beside(each).forEach(TOUCHED::add));
    }

    /* Lets go of the sections out of reach, their sources' light and daylight's colours under them. */
    private static void forgetBut(final LongSet kept) {
        final List<Long> gone = new ArrayList<>();
        for (final Long section : BY_SECTION.keySet()) {
            if (!kept.contains(section.longValue())) {
                gone.add(section);
            }
        }
        for (final Long section : gone) {
            BY_SECTION.remove(section).forEach(source -> lift(source.spot()));
        }
        for (final Long section : List.copyOf(SKY_BY_SECTION.keySet())) {
            if (!kept.contains(section.longValue())) {
                shade(section, Map.of());
            }
        }
        SETTLED.retainAll(kept);
        if (!gone.isEmpty()) {
            listGlowing();
        }
        flush();
    }

    /* The sections within the reach of light, nearest first. */
    private static List<Long> around(final BlockPos at) {
        final int reach = Math.max(1, LightingSettings.reach() / SECTION);
        final int x = SectionPos.blockToSectionCoord(at.getX());
        final int y = SectionPos.blockToSectionCoord(at.getY());
        final int z = SectionPos.blockToSectionCoord(at.getZ());
        final List<long[]> sections = new ArrayList<>();
        for (int dx = -reach; dx <= reach; dx++) {
            for (int dy = -reach; dy <= reach; dy++) {
                for (int dz = -reach; dz <= reach; dz++) {
                    sections.add(new long[] {SectionPos.asLong(x + dx, y + dy, z + dz), (long) dx * dx + dy * dy
                            + dz * dz});
                }
            }
        }
        sections.sort((a, b) -> Long.compare(a[1], b[1]));
        final List<Long> out = new ArrayList<>(sections.size());
        sections.forEach(section -> out.add(section[0]));
        return out;
    }

    /* How much a block dims light, as told by itself, wherever it stands. */
    private static int dims(final BlockState state) {
        return state.isAir() ? 0 : state.getLightBlock(EmptyBlockGetter.INSTANCE, BlockPos.ZERO);
    }

    /* A section and the 26 beside it. */
    private static List<Long> beside(final long section) {
        final List<Long> out = new ArrayList<>(AROUND);
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                for (int dz = -1; dz <= 1; dz++) {
                    out.add(SectionPos.asLong(SectionPos.x(section) + dx, SectionPos.y(section) + dy,
                            SectionPos.z(section) + dz));
                }
            }
        }
        return out;
    }

    private static void rebuild(final long section) {
        Minecraft.getInstance().levelRenderer.setSectionDirty(SectionPos.x(section), SectionPos.y(section),
                SectionPos.z(section));
    }

    /* Lets all of it go, and has what was drawn in it built again as the game draws it. */
    private static void stop() {
        FIELD.each(section -> beside(section).forEach(TOUCHED::add));
        SKY_SECTIONS.forEach(section -> beside(section).forEach(TOUCHED::add));
        working = false;
        colouring = false;
        BY_SECTION.clear();
        LAID.clear();
        FIELD.clear();
        SETTLED.clear();
        SKY.clear();
        SKY_BY_SECTION.clear();
        SKY_SECTIONS.clear();
        WAITING.clear();
        NOW.clear();
        NOW_ANEW.clear();
        LOOKED_NOW.clear();
        queue = List.of();
        glowing = List.of();
        moving = List.of();
        movingWanted = List.of();
        lampsBefore = Map.of();
        pending = null;
        LightSources.clear();
        if (Minecraft.getInstance().level == world) {
            flush();
        } else {
            TOUCHED.clear();
        }
        VERSION.incrementAndGet();
        world = null;
    }

    /** The light in a section and the 26 beside it, as a building thread reads it. */
    static final class Near {

        private final long section;
        private final int version;
        private final LightField.Volume[] volumes = new LightField.Volume[AROUND];
        private final boolean lit;
        private final boolean shaded;

        private Near(final long section, final int version) {
            this.section = section;
            this.version = version;
            boolean lit = false;
            boolean shaded = false;
            final List<Long> beside = beside(section);
            for (int i = 0; i < AROUND; i++) {
                this.volumes[i] = FIELD.volume(beside.get(i));
                lit |= this.volumes[i] != null;
                shaded |= !SKY_SECTIONS.isEmpty() && SKY_SECTIONS.contains(beside.get(i));
            }
            this.lit = lit;
            this.shaded = shaded;
        }

        /** Whether any light falls in the sections. */
        boolean lit() {
            return this.lit;
        }

        /** Whether daylight comes through glass anywhere in them. */
        boolean shaded() {
            return this.shaded;
        }

        /** The volume of the sections the block at {@code x, y, z} is in; none where no light falls in it. */
        LightField.@Nullable Volume volume(final int x, final int y, final int z) {
            return this.volumes[((SectionPos.blockToSectionCoord(x) - SectionPos.x(this.section) + 1) * 3
                    + SectionPos.blockToSectionCoord(y) - SectionPos.y(this.section) + 1) * 3
                    + SectionPos.blockToSectionCoord(z) - SectionPos.z(this.section) + 1];
        }
    }

    /* A source's light as it was laid in the field, and how strong. */
    private record Laid(LightFlood flood, double strength) {
    }

    /* What the way the game draws light is worked out from. */
    private record Drawing(double gamma, double ambient, boolean bright, double daylight) {
    }

    /* What the worker looked at: the world it was for, each section's, and the dynamic light with what is new of it. */
    private record Batch(ClientLevel level, List<LightSources.Looked> sections, List<LightSource> moving,
                         Map<LightSource.Spot, LightFlood> movingFloods) {
    }
}
