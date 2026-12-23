/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.neural;

import dev.jstech.computers.ai.TokensPerTick;
import dev.jstech.computers.ai.WaferScale;
import dev.jstech.computers.blockentity.RackUnitHost;
import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.hardware.CpuSpec;
import dev.jstech.computers.hardware.DiskSpec;
import dev.jstech.computers.hardware.ExpansionCardKind;
import dev.jstech.computers.hardware.IExpansionCardSpec;
import dev.jstech.computers.hardware.NpuCardSpec;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.item.RackUnitItem;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.core.uuid.NodeUuid;
import org.jetbrains.annotations.Nullable;

/**
 * What a machine brings to AI work, read off its hardware when it is asked (computers/docs/design/ai.md): its
 * processors' capacity, its cards' AI power (each card's power times its slot's cut times its chip's matrix factor;
 * no cut on an AI Server's baseboard), its neural processors' TOPS, its thermal cut, its video memory and its system
 * memory. TRAIN uses the graphics and compute cards; INFER every accelerator, neural processors included.
 *
 * @param node              the machine's node on its network
 * @param running           whether it is on and running
 * @param framework         whether an AI framework is installed: whether it trains and generates
 * @param serves            whether it loads and serves models
 * @param aiServer          whether it is an AI Server, whose baseboard pools its cards
 * @param processorCapacity what its processors do, in items a tick
 * @param trainCards        its graphics and compute cards' AI power
 * @param npuTops           its neural processors' TOPS: the processors' own and the cards'
 * @param thermalMilli      what its heat leaves of its speed, in thousandths
 * @param vramBytes         its video memory, pooled with a rack's when a GPU Interconnect Switch joins it
 * @param memoryBytes       its system memory
 * @param disk              its fastest disk, which writes a model's weights
 * @param waferTokens       its share of its rack's Cerebrum CS-3s each tick, while a model fits on their wafers
 * @param waferBytes        the memory on those wafers
 */
public record AiMachine(NodeUuid node, boolean running, boolean framework, boolean serves, boolean aiServer,
                        long processorCapacity, long trainCards, long npuTops, int thermalMilli, long vramBytes,
                        long memoryBytes, StorageTier disk, long waferTokens, long waferBytes) {

    private static final long MB = 1L << 20;

    /** What {@code host} brings to AI work now, or null when it has no node or no working build. */
    @Nullable
    public static AiMachine of(@Nullable final IOsHost host) {
        if (host == null || host.nodeUuid() == null) {
            return null;
        }
        final ComputerBuild build = host.currentBuild();
        if (build == null) {
            return null;
        }
        final boolean aiServer = host instanceof RackUnitHost unit && unit.rack().aiServerAt(unit.row());
        final boolean cards = AiSoftware.usesCards(host);
        long trainCards = 0L;
        if (cards) {
            for (final ComputerBuild.Graphics graphics : build.graphics()) {
                final int cut = aiServer ? 1_000 : (int) Math.round(graphics.cut() * 1_000.0);
                final long power = Math.round(graphics.card().power() * graphics.cards() * graphics.gain());
                trainCards = saturated(trainCards, TokensPerTick.cardAiPower(power, cut,
                        graphics.card().matrixFactor()));
            }
        }
        final boolean framework = AiSoftware.hasFramework(host);
        long tops = 0L;
        if (framework) {
            for (final CpuSpec cpu : build.cpus()) {
                tops = saturated(tops, cpu.npuTops());
            }
            for (final IExpansionCardSpec card : build.cardsOfKind(ExpansionCardKind.NPU)) {
                // A Tallas HX1 serves only the model cast into it: it is no neural processor for the rest.
                if (card instanceof NpuCardSpec npu && !Hx1Cards.isHx1(npu)) {
                    tops = saturated(tops, npu.tops());
                }
            }
        }
        long vram = (long) host.totalVramMb() * MB;
        if (host instanceof RackUnitHost unit && aiServer && unit.rack().holdsUnit(RackUnitItem.Kind.GPU_SWITCH)) {
            vram = rackVram(unit);
        }
        final long memory = host.ramBuffer() * StorageTier.MB_PER_ITEM * MB;
        StorageTier disk = StorageTier.HDD;
        for (final DiskSpec spec : build.disks()) {
            if (spec.tier().compareTo(disk) > 0) {
                disk = spec.tier();
            }
        }
        final int thermal = (int) Math.max(0L, Math.min(1_000L, Math.round(host.heatClock() * 1_000.0)));
        // An AI Server drives its rack's CS-3s with the rack's other running AI Servers, each taking an even share.
        long waferTokens = 0L;
        long waferBytes = 0L;
        if (host instanceof RackUnitHost unit && aiServer) {
            final int wafers = unit.rack().unitsHeld(RackUnitItem.Kind.CEREBRUM_CS3);
            waferTokens = WaferScale.shareOf(wafers, unit.rack().holdsUnit(RackUnitItem.Kind.RACK_CDU),
                    unit.rack().runningAiServers());
            waferBytes = wafers * WaferScale.WAFER_BYTES;
        }
        return new AiMachine(host.nodeUuid(), host.isRunning(), framework, AiSoftware.serves(host), aiServer,
                build.totalCapacity(), trainCards, tops, thermal, vram, memory, disk, waferTokens, waferBytes);
    }

    /** The tokens it trains with each tick, a model fitting on any wafer it drives: its processors, cards and wafer. */
    public long trainTokens() {
        return trainTokens(0L);
    }

    /** The tokens it trains a model of {@code modelBytes} with each tick, weights streamed past a wafer's memory. */
    public long trainTokens(final long modelBytes) {
        return framework ? saturated(TokensPerTick.train(processorCapacity, trainCards, thermalMilli),
                wafer(modelBytes)) : 0L;
    }

    /** The tokens it generates with each tick, a model fitting on any wafer it drives: every accelerator. */
    public long inferTokens() {
        return inferTokens(0L);
    }

    /** The tokens it generates for a model of {@code modelBytes} each tick: every accelerator, any wafer included. */
    public long inferTokens(final long modelBytes) {
        return framework || serves ? saturated(TokensPerTick.infer(processorCapacity, trainCards, npuTops,
                thermalMilli), wafer(modelBytes)) : 0L;
    }

    /**
     * The tokens a model of {@code modelBytes} loaded here gets each tick, {@code memoryBp} of it, in basis points, in
     * system memory: its cards and processors work that part ten times slower, while a neural processor, which works
     * out of system memory by its nature, loses nothing.
     */
    public long tokensFor(final long modelBytes, final int memoryBp) {
        final long whole = inferTokens(modelBytes);
        final long npu = framework || serves ? Math.min(whole, TokensPerTick.infer(0L, 0L, npuTops, thermalMilli))
                : 0L;
        return saturated(TokensPerTick.forModel(whole - npu, memoryBp), npu);
    }

    /** Whether it drives a CS-3's wafer, which then works and heats its rack. */
    public boolean drivesWafer() {
        return waferTokens > 0L;
    }

    /* The wafer's tokens for a model of {@code modelBytes}, under the same heat as the rest. */
    private long wafer(final long modelBytes) {
        return WaferScale.forModel(waferTokens, waferBytes, modelBytes) * thermalMilli / 1_000L;
    }

    /* The video memory of every AI Server of a rack a GPU Interconnect Switch joins, added up. */
    private static long rackVram(final RackUnitHost unit) {
        long sum = 0L;
        for (final int row : unit.rack().computerSlots()) {
            if (unit.rack().aiServerAt(row)) {
                sum = saturated(sum, (long) new RackUnitHost(unit.rack(), row).totalVramMb() * MB);
            }
        }
        return sum;
    }

    private static long saturated(final long a, final long b) {
        return a > Long.MAX_VALUE - b ? Long.MAX_VALUE : a + b;
    }
}
