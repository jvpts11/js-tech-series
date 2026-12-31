/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.neural;

import dev.jstech.computers.os.IOsHost;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;

/**
 * The models a machine has loaded, as its task manager shows them: each with the video memory its weights take, the
 * part each conversation takes of it as it grows, what of it all sits in system memory, and how hard the machine is
 * working at answering.
 *
 * @param name        what the model is called
 * @param weightsKb   its weights in video memory
 * @param talks       the conversations it holds the thread of
 * @param windowKb    the window one of the network's own models keeps ready, in video memory
 * @param memoryKb    what is in system memory, its conversations that wait there included
 * @param loadPercent how much of what the machine can answer it is answering now
 */
public record ServedModel(String name, long weightsKb, List<Talk> talks, long windowKb, long memoryKb,
                          int loadPercent) {

    private static final long KB = 1_024L;

    public ServedModel {
        talks = List.copyOf(talks);
    }

    /** One conversation with a model: what it is called, whose it is, the video memory it takes, how long it is. */
    public record Talk(String title, String holder, long kb, long tokens) {
    }

    /** Everything loaded on {@code machine}, nothing for one with no network or no model. */
    public static List<ServedModel> on(final IOsHost machine) {
        final NodeUuid node = machine.nodeUuid();
        if (node == null || !(machine.block().getLevel() instanceof ServerLevel level) || !machine.isRunning()) {
            return List.of();
        }
        final NeuralState state = NeuralState.of(level.getServer());
        final List<NeuralState.Loaded> loaded = state.loaded(node);
        if (loaded.isEmpty()) {
            return List.of();
        }
        final Set<UUID> answering = TokenLeases.answeringOn(node);
        final List<ModelTalks.Talk> held = state.talks().on(node);
        final int load = MachineWork.percentOf(node, level.getServer().overworld().getGameTime());
        // The work is the machine's: the model being talked to shows it, or the first when it makes items.
        final UUID busy = held.stream().filter(talk -> answering.contains(talk.id())).map(ModelTalks.Talk::model)
                .findFirst().orElse(loaded.getFirst().model().id());
        final List<ServedModel> out = new ArrayList<>();
        for (final NeuralState.Loaded each : loaded) {
            final long weights = Math.min(each.offload().vramBytes(), each.model().bytes());
            long memory = each.offload().memoryBytes();
            final List<Talk> talks = new ArrayList<>();
            for (final ModelTalks.Talk talk : held) {
                if (talk.model().equals(each.model().id())) {
                    memory += talk.offload().memoryBytes();
                    talks.add(new Talk(talk.title(), talk.holder(), talk.offload().vramBytes() / KB, talk.tokens()));
                }
            }
            out.add(new ServedModel(each.model().name(), weights / KB, talks,
                    (each.offload().vramBytes() - weights) / KB, memory / KB,
                    each.model().id().equals(busy) ? load : 0));
        }
        return out;
    }
}
