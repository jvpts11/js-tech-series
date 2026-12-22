/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.glasses;

import dev.jstech.computers.block.DataWires;
import dev.jstech.computers.block.part.AbstractBusPart;
import dev.jstech.computers.block.part.ExportBusPart;
import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.AbstractServerHostBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.bus.BusActivity;
import dev.jstech.computers.eventlog.EventLevel;
import dev.jstech.computers.eventlog.NetworkEvent;
import dev.jstech.computers.eventlog.NetworkEventLog;
import dev.jstech.computers.glasses.GlassesViewPayload.BusMove;
import dev.jstech.computers.glasses.GlassesViewPayload.CableNote;
import dev.jstech.computers.glasses.GlassesViewPayload.Card;
import dev.jstech.computers.glasses.GlassesViewPayload.Notice;
import dev.jstech.computers.hardware.ThermalState;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.operation.OperationTypeId;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.core.cable.CableBlockEntity;
import dev.jstech.core.cable.Wire;
import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.util.ShortId;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * What a wearer of augmented reality glasses sees of their network (computers/docs/design/peripherals.md): the machines
 * before them, each with the Operation it runs, its heat, its power and what it holds; the networks of the cables they
 * look at; the event log's newest warning; and what the buses near move.
 */
@TextHolder
final class GlassesSight {

    static final TextKey IDLE = TextKey.of("jsc.glasses.idle", "Idle");
    static final TextKey OFF = TextKey.of("jsc.glasses.off", "Off");
    static final TextKey WORKING = TextKey.of("jsc.glasses.working", "Working, %s%%");
    /* An Operation's verb, what it is about and how far along it is. */
    static final TextKey RUNS = TextKey.of("jsc.glasses.runs", "%s %s: running %s%%");
    static final TextKey RUNS_ALONE = TextKey.of("jsc.glasses.runs_alone", "%s: running %s%%");
    /* The machine an event is about, and what happened. */
    static final TextKey EVENT = TextKey.of("jsc.glasses.event", "%s: %s");

    /* How far the glasses see machines, in blocks, how far off the middle of the view, and how close is looked at. */
    private static final double REACH = 24.0;
    private static final double IN_VIEW = 0.55;
    private static final double AIMED = 2.4;
    /* How near a hit of a look has to be to a machine for it to be in plain sight: the parts of one spread out. */
    private static final double IN_SIGHT = 2.5;
    /* A machine whose load is less says it is idle. */
    private static final int WORKING_FROM = 5;
    /* How long an event is fresh, and a bus's move, in ticks. */
    private static final long FRESH = 200L;
    private static final long JUST_MOVED = 20L;
    private static final int BUS_CHUNKS = 1;

    private GlassesSight() {
    }

    /** The machines of {@code network} before {@code player}, the one looked at first. */
    static List<Card> cards(final ServerPlayer player, final ServerLevel level, final NetworkUuid network) {
        final Vec3 eye = player.getEyePosition();
        final Vec3 look = player.getLookAngle();
        final HitResult hit = player.pick(REACH, 1.0F, false);
        final Vec3 at = hit.getType() == HitResult.Type.BLOCK ? hit.getLocation() : null;
        final Map<BlockPos, List<NetworkHosts.Host>> machines = new LinkedHashMap<>();
        for (final NetworkHosts.Host host : HostIndex.hostsOf(level, network)) {
            if (host.present() && host.guest() == null && host.block().getLevel() == level) {
                machines.computeIfAbsent(host.block().getBlockPos(), any -> new ArrayList<>()).add(host);
            }
        }
        final List<Seen> seen = new ArrayList<>();
        machines.forEach((pos, hosts) -> {
            final Vec3 to = Vec3.atCenterOf(pos).subtract(eye);
            final double far = to.length();
            final double along = far < 1.0E-3 ? 1.0 : to.normalize().dot(look);
            if (far <= REACH && along >= IN_VIEW) {
                seen.add(new Seen(pos, hosts, far, at == null ? Double.MAX_VALUE
                        : at.distanceTo(Vec3.atCenterOf(pos))));
            }
        });
        // The one looked at, then the nearest few, each in plain sight.
        seen.sort(Comparator.<Seen>comparingInt(one -> one.fromLook() <= AIMED ? 0 : 1)
                .thenComparingDouble(one -> one.fromLook() <= AIMED ? one.fromLook() : one.far()));
        final List<OperationRecord> operations = operations(level, network);
        final NetworkStorage storage = NetworkStorage.of(level, network);
        final List<Card> cards = new ArrayList<>();
        for (final Seen one : seen) {
            final boolean aimed = cards.isEmpty() && one.fromLook() <= AIMED;
            if (cards.size() < GlassesViewPayload.MOST_CARDS && (aimed || inSight(level, player, eye, one.pos()))) {
                cards.add(card(one, aimed, operations, storage));
            }
        }
        return cards;
    }

    /** The computer {@code player} looks at, or none. */
    static Optional<NetworkHosts.Host> looked(final ServerPlayer player, final ServerLevel level,
                                              final NetworkUuid network) {
        final HitResult hit = player.pick(REACH, 1.0F, false);
        if (hit.getType() != HitResult.Type.BLOCK) {
            return Optional.empty();
        }
        return HostIndex.hostsOf(level, network).stream()
                .filter(host -> host.present() && host.guest() == null && host.block().getLevel() == level
                        && Vec3.atCenterOf(host.block().getBlockPos()).distanceTo(hit.getLocation()) <= AIMED)
                .min(Comparator.comparingDouble(host -> Vec3.atCenterOf(host.block().getBlockPos())
                        .distanceTo(hit.getLocation())));
    }

    /** The networks of the cables of the block {@code player} looks at. */
    static List<CableNote> cables(final ServerPlayer player, final ServerLevel level) {
        final HitResult hit = player.pick(REACH, 1.0F, false);
        if (!(hit instanceof BlockHitResult block) || hit.getType() != HitResult.Type.BLOCK
                || !(level.getBlockEntity(block.getBlockPos()) instanceof CableBlockEntity cable)) {
            return List.of();
        }
        final List<CableNote> out = new ArrayList<>();
        for (final Wire wire : cable.wires()) {
            final ResourceLocation id = BuiltInRegistries.ITEM.getKey(wire.type().item());
            if (out.size() < GlassesViewPayload.MOST_CABLES) {
                out.add(new CableNote(id, DataWires.linkOf(wire) == null ? "" : cable.network(wire.type())
                        .map(network -> named(level, network)).orElse("")));
            }
        }
        return out;
    }

    /** What {@code network}'s event log warned of lately, or none. */
    static Optional<Notice> notice(final ServerLevel level, final NetworkUuid network) {
        final long now = level.getGameTime();
        final List<NetworkEvent> newest = NetworkEventLog.of(level).newest(network, now,
                event -> event.level() != EventLevel.INFO, 1);
        if (newest.isEmpty() || now - newest.getFirst().time() > FRESH) {
            return Optional.empty();
        }
        final NetworkEvent event = newest.getFirst();
        return Optional.of(new Notice(event.machineName().isEmpty() ? event.message()
                : EVENT.with(event.machineName(), event.message()), event.level() == EventLevel.ERROR));
    }

    /** What the buses round {@code player} moved in the last second. */
    static List<BusMove> moves(final ServerPlayer player, final ServerLevel level) {
        final List<BusMove> out = new ArrayList<>();
        final ChunkPos middle = player.chunkPosition();
        for (int x = -BUS_CHUNKS; x <= BUS_CHUNKS; x++) {
            for (int z = -BUS_CHUNKS; z <= BUS_CHUNKS; z++) {
                final LevelChunk chunk = level.getChunkSource().getChunkNow(middle.x + x, middle.z + z);
                if (chunk != null) {
                    chunk.getBlockEntities().values().forEach(entity -> moved(entity, level.getGameTime(), player,
                            out));
                }
            }
        }
        return out;
    }

    private static void moved(final BlockEntity entity, final long now, final ServerPlayer player,
                              final List<BusMove> out) {
        if (!(entity instanceof CableBlockEntity cable) || !cable.hasAnyPart()
                || entity.getBlockPos().distSqr(player.blockPosition()) > REACH * REACH) {
            return;
        }
        for (final Direction face : Direction.values()) {
            if (out.size() < GlassesViewPayload.MOST_MOVES && cable.getPart(face) instanceof AbstractBusPart bus
                    && bus.activity().lastMovedAt() != BusActivity.NEVER
                    && now - bus.activity().lastMovedAt() < JUST_MOVED) {
                for (final BusActivity.Entry entry : bus.activity().entries()) {
                    final ResourceLocation item = entry.reason() == BusActivity.MOVED
                            ? ResourceLocation.tryParse(entry.what()) : null;
                    if (item != null) {
                        out.add(new BusMove(entity.getBlockPos(), face, item, !(bus instanceof ExportBusPart)));
                        break;
                    }
                }
            }
        }
    }

    /* Whether nothing stands between the wearer's eyes and the machine at {@code pos} but the machine itself. */
    private static boolean inSight(final ServerLevel level, final ServerPlayer player, final Vec3 eye,
                                   final BlockPos pos) {
        final Vec3 middle = Vec3.atCenterOf(pos);
        final BlockHitResult hit = level.clip(new ClipContext(eye, middle, ClipContext.Block.VISUAL,
                ClipContext.Fluid.NONE, player));
        return hit.getType() == HitResult.Type.MISS || hit.getLocation().distanceTo(middle) <= IN_SIGHT;
    }

    private static Card card(final Seen seen, final boolean aimed, final List<OperationRecord> operations,
                             final NetworkStorage storage) {
        final BlockEntity block = seen.hosts().getFirst().block();
        long used = 0L;
        long capacity = 0L;
        boolean running = false;
        for (final NetworkHosts.Host host : seen.hosts()) {
            used += storage.usedOf(host.node());
            capacity += storage.capacityOf(host.node());
            running |= host.running();
        }
        final ThermalState heat = switch (block) {
            case AbstractComputerBlockEntity computer -> computer.thermal();
            case AbstractServerHostBlockEntity cabinet -> cabinet.thermal();
            default -> null;
        };
        final double watts = switch (block) {
            case AbstractComputerBlockEntity computer -> computer.drawnWatts();
            case AbstractServerHostBlockEntity cabinet -> cabinet.drawnWatts();
            default -> 0.0;
        };
        final Text operation = running ? operationOn(seen.hosts(), block, operations) : null;
        final int load = seen.hosts().stream().mapToInt(GlassesSight::loadOf).max().orElse(0);
        final Text does = !running ? OFF.text() : operation != null ? operation
                : load >= WORKING_FROM ? WORKING.with(load) : IDLE.text();
        return new Card(seen.pos(), nameOf(seen.hosts(), block), does, operation != null, aimed,
                heat == null || !heat.known() ? Card.UNKNOWN : heat.celsius(), (int) Math.round(watts), used, capacity);
    }

    /* A computer by the name its owner gave it, or its hostname; a cabinet of several by what it is. */
    private static Text nameOf(final List<NetworkHosts.Host> hosts, final BlockEntity block) {
        final NetworkHosts.Host first = hosts.getFirst();
        if (hosts.size() > 1) {
            return GameText.of(block.getBlockState().getBlock().getName());
        }
        return Text.literal(first.description().isBlank() ? first.hostname() : first.description());
    }

    /* The Operation running on a machine: a share of one on it, or for a Mainframe the oldest it runs. */
    @Nullable
    private static Text operationOn(final List<NetworkHosts.Host> hosts, final BlockEntity block,
                                    final List<OperationRecord> operations) {
        for (final OperationRecord operation : operations) {
            final boolean here = block instanceof MainframeBlockEntity || operation.subs().stream().anyMatch(sub ->
                    hosts.stream().anyMatch(host -> sub.server().equalsIgnoreCase(host.hostname())
                            || !host.description().isBlank() && sub.server().equalsIgnoreCase(host.description())));
            if (here) {
                final String verb = OperationTypeId.of(operation.type()).map(OperationTypeId::verb).orElse("");
                final int percent = operation.requested() <= 0 ? 0
                        : (int) Math.clamp(operation.moved() * 100L / operation.requested(), 0L, 100L);
                return operation.key() == null ? RUNS_ALONE.with(verb, percent)
                        : RUNS.with(verb, GameText.of(operation.key().displayName()), percent);
            }
        }
        return null;
    }

    private static int loadOf(final NetworkHosts.Host host) {
        if (host.slot() >= 0 && host.block() instanceof AbstractServerHostBlockEntity cabinet) {
            return cabinet.loadPercent(host.slot());
        }
        return host.machine().map(AbstractComputerBlockEntity::loadPercent).orElse(0);
    }

    private static List<OperationRecord> operations(final ServerLevel level, final NetworkUuid network) {
        final MainframeBlockEntity mainframe = DataWires.mainframeOf(level, network);
        return mainframe == null ? List.of() : mainframe.activeOperationRecords();
    }

    private static String named(final ServerLevel level, final NetworkUuid network) {
        return NetworkNames.of(level.getServer(), network).orElse(ShortId.of(network.asString()));
    }

    /* A machine before the wearer: where, its computers, how far, and how far from where they look. */
    private record Seen(BlockPos pos, List<NetworkHosts.Host> hosts, double far, double fromLook) {
    }
}
