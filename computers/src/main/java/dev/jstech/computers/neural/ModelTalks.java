/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.neural;

import dev.jstech.computers.ai.CardRoom;
import dev.jstech.computers.ai.ModelFile;
import dev.jstech.computers.ai.Offload;
import dev.jstech.core.text.TextBounds;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

/**
 * The conversations each machine's models hold the thread of (computers/docs/design/ai.md): each takes room beside the
 * weights by how long it has grown, on the cards or waiting in system memory. What was said is kept by whoever talks;
 * this is only what the model has read of it, so letting one go loses nothing but the time to read it again.
 */
public final class ModelTalks {

    private final Map<NodeUuid, List<Talk>> talks = new HashMap<>();
    private final Runnable changed;

    private static final int NAME = 64;

    ModelTalks(final Runnable changed) {
        this.changed = changed;
    }

    /** The conversations held on {@code machine}, the first begun first. */
    public List<Talk> on(final NodeUuid machine) {
        return Collections.unmodifiableList(talks.getOrDefault(machine, List.of()));
    }

    /** The conversation {@code id} on {@code machine}, if it holds it. */
    public Optional<Talk> find(final NodeUuid machine, final UUID id) {
        return talks.getOrDefault(machine, List.of()).stream().filter(each -> each.id().equals(id)).findFirst();
    }

    /** Holds {@code talk} on {@code machine}, in the place it had there; it leaves any other machine it was on. */
    void put(final NodeUuid machine, final Talk talk) {
        talks.forEach((other, held) -> {
            if (!other.equals(machine)) {
                held.removeIf(each -> each.id().equals(talk.id()));
            }
        });
        final List<Talk> here = talks.computeIfAbsent(machine, any -> new ArrayList<>());
        for (int i = 0; i < here.size(); i++) {
            if (here.get(i).id().equals(talk.id())) {
                here.set(i, talk);
                changed.run();
                return;
            }
        }
        here.add(talk);
        changed.run();
    }

    /** Lets go of the conversation {@code id} wherever it is held: it was cleared, or thrown away. */
    void forget(final UUID id) {
        boolean any = false;
        for (final List<Talk> held : talks.values()) {
            any |= held.removeIf(each -> each.id().equals(id));
        }
        if (any) {
            changed.run();
        }
    }

    /**
     * Lets go of the conversations nobody went on with since {@code then}, but for the ones {@code answering} says are
     * being answered on their machine: whoever held them may be gone, and nobody else would ever clear them.
     */
    void forgetIdle(final long then, final Function<NodeUuid, Set<UUID>> answering) {
        boolean any = false;
        for (final Map.Entry<NodeUuid, List<Talk>> held : talks.entrySet()) {
            if (held.getValue().stream().noneMatch(each -> each.spokenAt() < then)) {
                continue;
            }
            final Set<UUID> now = answering.apply(held.getKey());
            any |= held.getValue().removeIf(each -> each.spokenAt() < then && !now.contains(each.id()));
        }
        if (any) {
            changed.run();
        }
    }

    /** Lets go of every conversation with {@code model} on {@code machine}: the model left, and what it read with it. */
    void forgetModel(final NodeUuid machine, final UUID model) {
        final List<Talk> here = talks.get(machine);
        if (here != null && here.removeIf(each -> each.model().equals(model))) {
            changed.run();
        }
    }

    /** Lets go of everything {@code machine} held. */
    void forgetAll(final NodeUuid machine) {
        if (talks.remove(machine) != null) {
            changed.run();
        }
    }

    /** Puts each conversation of {@code machine} where {@code seats} says, letting go of the ones with no room. */
    void seat(final NodeUuid machine, final List<CardRoom.Seat> seats) {
        final List<Talk> here = talks.get(machine);
        if (here == null) {
            return;
        }
        for (int i = here.size() - 1; i >= 0; i--) {
            final CardRoom.Seat seat = seats.get(i);
            if (seat.place() == CardRoom.Place.LET_GO) {
                here.remove(i);
                changed.run();
            } else if (!here.get(i).offload().equals(seat.offload())) {
                here.set(i, here.get(i).at(seat.offload()));
                changed.run();
            }
        }
    }

    ListTag save() {
        final ListTag out = new ListTag();
        talks.forEach((machine, held) -> held.forEach(talk -> {
            final CompoundTag one = new CompoundTag();
            one.putUUID("Machine", machine.value());
            one.putUUID("Id", talk.id());
            one.putUUID("Model", talk.model());
            one.putString("Title", talk.title());
            one.putString("Holder", talk.holder());
            one.putLong("Tokens", talk.tokens());
            one.putLong("SpokenAt", talk.spokenAt());
            one.putLong("Vram", talk.offload().vramBytes());
            one.putLong("Memory", talk.offload().memoryBytes());
            out.add(one);
        }));
        return out;
    }

    void load(final ListTag saved) {
        for (final Tag element : saved) {
            final CompoundTag one = (CompoundTag) element;
            if (one.hasUUID("Machine") && one.hasUUID("Id") && one.hasUUID("Model")) {
                talks.computeIfAbsent(new NodeUuid(one.getUUID("Machine")), any -> new ArrayList<>()).add(new Talk(
                        one.getUUID("Id"), one.getUUID("Model"), one.getString("Title"), one.getString("Holder"),
                        one.getLong("Tokens"), one.getLong("SpokenAt"), new Offload(Math.max(0L, one.getLong("Vram")),
                        Math.max(0L, one.getLong("Memory")))));
            }
        }
    }

    /**
     * One conversation a model holds the thread of.
     *
     * @param id       which conversation it is
     * @param model    the loaded model it is with
     * @param title    what it is called, as its own program lists it
     * @param holder   whose it is
     * @param tokens   how long it is, everything in it counted
     * @param spokenAt when it was last answered, in the world's ticks
     * @param offload  where what it takes sits
     */
    public record Talk(UUID id, UUID model, String title, String holder, long tokens, long spokenAt,
                       Offload offload) {

        public Talk {
            title = TextBounds.clip(title, NAME);
            holder = TextBounds.clip(holder, NAME);
            tokens = Math.max(0L, tokens);
        }

        /** What it takes with {@code file}, the model it is with: so much for each of its tokens. */
        public long bytes(final ModelFile file) {
            return file.architecture().windowBytes(tokens, file.parameters());
        }

        /** Whether it waits in system memory for its turn on the cards. */
        public boolean waits() {
            return offload.vramBytes() == 0L && offload.memoryBytes() > 0L;
        }

        Talk at(final Offload place) {
            return new Talk(id, model, title, holder, tokens, spokenAt, place);
        }

        Talk grown(final long to, final long now) {
            return new Talk(id, model, title, holder, to, now, offload);
        }
    }
}
