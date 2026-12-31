/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.contraption;

import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.client.os.ContraptionManagerApp;
import dev.jstech.computers.contraption.ContraptionBook;
import dev.jstech.computers.contraption.ContraptionRule;
import dev.jstech.computers.contraption.ContraptionShape;
import dev.jstech.computers.contraption.ContraptionSight;
import dev.jstech.computers.contraption.ContraptionWatch;
import dev.jstech.computers.contraption.IContraptionBody;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.operation.payload.network.NetworkLookup;
import dev.jstech.computers.operation.payload.terminal.TerminalHosts;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.core.moving.StructureReadings;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.time.GameCalendar;
import dev.jstech.core.uuid.NetworkUuid;
import it.unimi.dsi.fastutil.longs.Long2IntMap;
import it.unimi.dsi.fastutil.longs.Long2IntOpenHashMap;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.jetbrains.annotations.Nullable;

/** Tells the Contraption Manager how the network's contraptions are, and does on them what it asks. */
@TextHolder
public final class ContraptionPayloads {

    public static final TextKey FLYING = TextKey.of("jsc.contraption.state.flying", "flying, %s blocks away");
    public static final TextKey HOVERING = TextKey.of("jsc.contraption.state.hovering", "still, %s blocks away");
    public static final TextKey LANDED = TextKey.of("jsc.contraption.state.landed", "landed");
    public static final TextKey MOVING = TextKey.of("jsc.contraption.state.moving", "moving");
    public static final TextKey TURNING = TextKey.of("jsc.contraption.state.turning", "turning, %s RPM");
    public static final TextKey STOPPED = TextKey.of("jsc.contraption.state.stopped", "stopped");
    public static final TextKey LAST_SEEN = TextKey.of("jsc.contraption.state.last_seen", "last seen at %s");
    public static final TextKey LAST_SEEN_DAY = TextKey.of("jsc.contraption.state.last_seen_day", "last seen on day %s");
    public static final TextKey A_COMPUTER = TextKey.of("jsc.contraption.thing.computer", "Computer");
    public static final TextKey A_SIGNAL = TextKey.of("jsc.contraption.thing.signal", "Redstone Interface");
    public static final TextKey A_ROTATION = TextKey.of("jsc.contraption.thing.rotation", "Rotational Interface");
    public static final TextKey THE_HOLD = TextKey.of("jsc.contraption.thing.hold", "Hold");
    public static final TextKey STORES = TextKey.of("jsc.contraption.thing.stores", "%s containers");
    public static final TextKey ONE_STORE = TextKey.of("jsc.contraption.thing.one_store", "1 container");
    private static final double GOING = 0.05;
    private static final double OFF_THE_GROUND = 3.0;
    private static final int TENTHS = 10;
    private static final String BY = "Contraption Manager";

    private ContraptionPayloads() {
    }

    /** Registers the payloads this class handles. */
    public static void register(final PayloadRegistrar registrar) {
        ComputerAccess.accept(registrar, ContraptionActPayload.TYPE, ContraptionActPayload.STREAM_CODEC,
                ComputerAccess.machineOrFaceWhen(ContraptionActPayload::host, asked -> asked.action()
                        == ContraptionActPayload.ASK || asked.action() == ContraptionActPayload.HULL),
                ContraptionPayloads::handle);
        registrar.playToClient(ContraptionsPayload.TYPE, ContraptionsPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> ContraptionManagerApp.accept(payload)));
        registrar.playToClient(ContraptionHullPayload.TYPE, ContraptionHullPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> ContraptionManagerApp.acceptHull(payload)));
    }

    private static void handle(final ContraptionActPayload asked, final ServerPlayer player,
                               final ServerLevel level) {
        final IComputerTerminalHost at = TerminalHosts.shown(level, asked.host());
        final MainframeBlockEntity mainframe = at == null || at.networkUuid() == null ? null
                : NetworkLookup.resolveMainframe(level, at.networkUuid());
        final NetworkUuid network = mainframe == null ? null : mainframe.networkUuid();
        if (network == null) {
            PacketDistributor.sendToPlayer(player, new ContraptionsPayload(asked.host(), List.of(), Optional.empty()));
            return;
        }
        final List<ContraptionSight.Seen> all = ContraptionSight.of(level, network);
        final ContraptionSight.Seen one = all.stream().filter(seen -> seen.key().equals(asked.key())).findFirst()
                .orElse(null);
        if (asked.action() == ContraptionActPayload.HULL) {
            if (one != null && asked.number() >= 0 && asked.number() < one.parts().size()) {
                PacketDistributor.sendToPlayer(player, hull(asked.host(), one, asked.number()));
            }
            return;
        }
        act(level, network, asked, one);
        PacketDistributor.sendToPlayer(player, of(level, network, mainframe.contraptions(), asked.host(), Vec3
                .atCenterOf(mainframe.getBlockPos()), asked.key()));
    }

    /** Does on a contraption what was asked; {@code one} is null for one out of reach, which can only be named. */
    public static void act(final ServerLevel level, final NetworkUuid network, final ContraptionActPayload asked,
                           @Nullable final ContraptionSight.Seen one) {
        final ContraptionSight.Thing thing = one == null ? null : one.thing(asked.thing());
        switch (asked.action()) {
            case ContraptionActPayload.SET -> {
                if (thing != null) {
                    ContraptionSight.set(thing, asked.number(), BY);
                }
            }
            case ContraptionActPayload.STOP_ALL -> {
                if (one != null) {
                    one.things().forEach(each -> ContraptionSight.set(each, 0, BY));
                }
            }
            case ContraptionActPayload.NAME -> ContraptionBook.change(level.getServer(), network, asked.key(),
                    entry -> entry.named(asked.words().strip()));
            case ContraptionActPayload.NAME_THING -> {
                if (thing != null && ContraptionSight.rename(thing, asked.words())) {
                    final String now = thing.kind() + asked.words().strip().toLowerCase(Locale.ROOT);
                    ContraptionBook.change(level.getServer(), network, asked.key(), entry -> entry.renamed(thing.id(),
                            now));
                }
            }
            case ContraptionActPayload.PANEL -> ContraptionBook.change(level.getServer(), network, asked.key(),
                    entry -> {
                        final List<String> panel = new ArrayList<>(entry.panel());
                        final int at = panel.indexOf(asked.thing());
                        if (at < 0) {
                            panel.add(asked.thing());
                        } else if (asked.words().isEmpty()) {
                            panel.remove(at);
                        } else {
                            panel.set(at, asked.words());
                        }
                        return entry.panel(panel);
                    });
            case ContraptionActPayload.RULE -> asked.rule().ifPresent(rule -> ContraptionBook.change(level.getServer(),
                    network, asked.key(), entry -> {
                        final List<ContraptionRule> rules = new ArrayList<>(entry.rules());
                        if (asked.number() >= 0 && asked.number() < rules.size()) {
                            rules.set(asked.number(), rule);
                        } else {
                            rules.add(rule);
                        }
                        return entry.rules(rules);
                    }));
            case ContraptionActPayload.DROP_RULE -> ContraptionBook.change(level.getServer(), network, asked.key(),
                    entry -> {
                        final List<ContraptionRule> rules = new ArrayList<>(entry.rules());
                        if (asked.number() >= 0 && asked.number() < rules.size()) {
                            rules.remove(asked.number());
                        }
                        return entry.rules(rules);
                    });
            case ContraptionActPayload.FORGET -> {
                if (one == null) {
                    ContraptionBook.forget(level.getServer(), network, asked.key());
                }
            }
            default -> {
            }
        }
    }

    /** What the program shows: every contraption, and all of {@code key}. */
    public static ContraptionsPayload of(final ServerLevel level, final NetworkUuid network,
                                         final ContraptionWatch watch, final IHostAddress host, final Vec3 from,
                                         final String key) {
        final Map<String, ContraptionBook.Entry> kept = ContraptionBook.of(level.getServer(), network);
        final List<ContraptionsPayload.Row> rows = new ArrayList<>();
        ContraptionsPayload.Detail detail = null;
        final List<ContraptionSight.Seen> reached = ContraptionSight.of(level, network);
        for (final ContraptionSight.Seen seen : reached) {
            final ContraptionBook.Entry entry = kept.getOrDefault(seen.key(), ContraptionBook.Entry.NEW);
            rows.add(row(level, seen, entry, from));
            if (seen.key().equals(key)) {
                detail = detail(seen, entry, watch);
            }
        }
        kept.forEach((other, entry) -> {
            if (reached.stream().noneMatch(seen -> seen.key().equals(other))) {
                rows.add(new ContraptionsPayload.Row(other, entry.shown(), entry.shape(), lastSeen(level, entry.seen()),
                        ContraptionsPayload.Row.STILL, false));
            }
        });
        return new ContraptionsPayload(host, rows, Optional.ofNullable(detail));
    }

    private static Text lastSeen(final ServerLevel level, final long at) {
        return GameCalendar.day(at) == GameCalendar.day(level.getDayTime()) ? LAST_SEEN.with(String.format(Locale.ROOT,
                "%02d:%02d", GameCalendar.hourOf(at), GameCalendar.minuteOf(at)))
                : LAST_SEEN_DAY.with(GameCalendar.day(at));
    }

    private static ContraptionsPayload.Row row(final ServerLevel level, final ContraptionSight.Seen seen,
                                               final ContraptionBook.Entry entry, final Vec3 from) {
        final IContraptionBody body = seen.body();
        final boolean turning = body.turning() > GOING;
        final boolean going = turning || body.speed().length() > GOING;
        final int away = (int) Math.round(body.at().distanceTo(from));
        final Text state;
        if (!body.doing().isEmpty()) {
            state = body.doing();
        } else if (turning) {
            state = TURNING.with(String.format(Locale.ROOT, "%.1f", body.turning()));
        } else if (body.shape() == ContraptionShape.SHIP) {
            final boolean up = StructureReadings.below(level, body.at()) > OFF_THE_GROUND;
            state = going ? FLYING.with(away) : up ? HOVERING.with(away) : LANDED.text();
        } else {
            state = (going ? MOVING : STOPPED).text();
        }
        return new ContraptionsPayload.Row(seen.key(), entry.name().isEmpty() ? ContraptionWatch.nameOf(seen)
                : entry.name(), body.shape().serializedName(), state, going ? ContraptionsPayload.Row.GOING
                : ContraptionsPayload.Row.STILL, true);
    }

    private static ContraptionsPayload.Detail detail(final ContraptionSight.Seen seen,
                                                     final ContraptionBook.Entry entry, final ContraptionWatch watch) {
        final IContraptionBody body = seen.body();
        final ContraptionWatch.Stowed stowed = watch.stowed(seen);
        final ContraptionWatch.Kinetics kinetics = ContraptionWatch.kinetics(seen);
        final List<ContraptionsPayload.Thing> things = new ArrayList<>();
        for (final ContraptionSight.Thing thing : seen.things()) {
            final TextKey what = switch (thing.kind()) {
                case ContraptionSight.SIGNAL -> A_SIGNAL;
                case ContraptionSight.ROTATION -> A_ROTATION;
                default -> A_COMPUTER;
            };
            things.add(new ContraptionsPayload.Thing(thing.id(), thing.name(), what.text(), thing.value(),
                    thing.part(), (float) thing.local().x, (float) thing.local().y, (float) thing.local().z));
        }
        if (stowed.cargo().stores() > 0) {
            final Vec3 place = stowed.cargo().place();
            things.add(new ContraptionsPayload.Thing(ContraptionSight.HOLD, "", stowed.cargo().stores() == 1
                    ? ONE_STORE.text() : STORES.with(stowed.cargo().stores()), (int) Math.min(Integer.MAX_VALUE,
                    stowed.cargo().items()), 0, (float) place.x, (float) place.y, (float) place.z));
        }
        return new ContraptionsPayload.Detail(seen.key(), (int) Math.round(body.at().y), (int) Math.round(
                body.speed().length() * TENTHS), (int) Math.round(body.speed().y * TENTHS), (int) Math.round(
                body.turning() * TENTHS), (int) Math.round(body.heading()), stowed.cargo().stores(),
                stowed.cargo().items(), stowed.cargo().room(), kinetics.stress(), kinetics.capacity(), stowed.blocks(),
                things, entry.panel(), entry.rules(), watch.heights(seen.key()));
    }

    /** The blocks of one part that can be seen from outside it. */
    public static ContraptionHullPayload hull(final IHostAddress host, final ContraptionSight.Seen seen,
                                              final int part) {
        final Long2IntOpenHashMap all = new Long2IntOpenHashMap();
        all.defaultReturnValue(-1);
        final List<BlockState> kinds = new ArrayList<>();
        final Map<BlockState, Integer> known = new HashMap<>();
        seen.parts().get(part).hull((x, y, z, state) -> all.put(BlockPos.asLong(x, y, z), known.computeIfAbsent(state,
                made -> {
                    kinds.add(made);
                    return kinds.size() - 1;
                }).intValue()));
        final List<Integer> out = new ArrayList<>();
        final List<ContraptionHullPayload.Held> held = new ArrayList<>();
        final BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();
        for (final Long2IntMap.Entry one : all.long2IntEntrySet()) {
            at.set(one.getLongKey());
            if (out.size() < ContraptionHullPayload.MOST * 4 && !shutIn(all, kinds, at)) {
                if (held.size() < ContraptionHullPayload.MOST_HELD && kinds.get(one.getIntValue()).hasBlockEntity()) {
                    final CompoundTag data = seen.parts().get(part).shown(at.getX(), at.getY(), at.getZ());
                    // A block that says more of itself than a view of the whole hull has room for is drawn empty.
                    if (!data.isEmpty() && data.sizeInBytes() <= ContraptionHullPayload.MOST_BYTES) {
                        held.add(new ContraptionHullPayload.Held(out.size() / 4, data));
                    }
                }
                out.add(at.getX());
                out.add(at.getY());
                out.add(at.getZ());
                out.add(one.getIntValue());
            }
        }
        return new ContraptionHullPayload(host, seen.key(), part, kinds, out.stream().mapToInt(Integer::intValue)
                .toArray(), held);
    }

    private static boolean shutIn(final Long2IntOpenHashMap all, final List<BlockState> kinds, final BlockPos at) {
        for (final Direction way : Direction.values()) {
            final int beside = all.get(BlockPos.asLong(at.getX() + way.getStepX(), at.getY() + way.getStepY(),
                    at.getZ() + way.getStepZ()));
            if (beside < 0 || !kinds.get(beside).isSolidRender(EmptyBlockGetter.INSTANCE, BlockPos.ZERO)) {
                return false;
            }
        }
        return true;
    }
}
