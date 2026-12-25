/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.computers.host.IHostAddress;
import dev.jstech.core.uuid.NodeUuid;
import java.util.AbstractMap;
import java.util.AbstractSet;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import org.jetbrains.annotations.Nullable;

/**
 * What this game keeps for the machines it has met while it runs, asked for by a machine's address and kept by the
 * machine that stands there ({@link MachineAt}): the servers of a rack share the rack's address, and each finds its own
 * here once the rack's screen is turned to it, and finds it again when it is turned back.
 *
 * <p>Everything kept is let go as the player leaves the world.
 *
 * @param <V> what is kept for a machine
 */
public final class HostMemory<V> extends AbstractMap<IHostAddress, V> {

    private final LinkedHashMap<Key, V> kept;
    private final Consumer<V> letGo;

    /* Every memory there is, made as its class loads and kept as long: what leaving a world empties. */
    private static final List<HostMemory<?>> ALL = new ArrayList<>();

    private HostMemory(final int most, final Consumer<V> letGo) {
        this.letGo = letGo;
        // The order it was last asked in matters only to one that lets the oldest go.
        this.kept = new LinkedHashMap<>(16, 0.75F, most < Integer.MAX_VALUE) {
            @Override
            protected boolean removeEldestEntry(final Map.Entry<Key, V> eldest) {
                if (size() <= most) {
                    return false;
                }
                letGo.accept(eldest.getValue());
                return true;
            }
        };
    }

    /** A memory of every machine met. */
    public static <V> Map<IHostAddress, V> ofAll() {
        return ofLatest(Integer.MAX_VALUE, gone -> {
        });
    }

    /** A memory of the {@code most} machines last asked for, each one before them handed to {@code letGo}. */
    public static <V> Map<IHostAddress, V> ofLatest(final int most, final Consumer<V> letGo) {
        final HostMemory<V> memory = new HostMemory<>(most, letGo);
        ALL.add(memory);
        return memory;
    }

    /** Lets go of everything kept in every memory. */
    static void forgetAll() {
        for (final HostMemory<?> memory : List.copyOf(ALL)) {
            memory.forget();
        }
    }

    @Override
    public @Nullable V get(final Object host) {
        return host instanceof IHostAddress at ? this.kept.get(Key.of(at)) : null;
    }

    @Override
    public boolean containsKey(final Object host) {
        return host instanceof IHostAddress at && this.kept.containsKey(Key.of(at));
    }

    @Override
    public @Nullable V put(final IHostAddress host, final V value) {
        return this.kept.put(Key.of(host), value);
    }

    @Override
    public @Nullable V remove(final Object host) {
        return host instanceof IHostAddress at ? this.kept.remove(Key.of(at)) : null;
    }

    @Override
    public void clear() {
        this.kept.clear();
    }

    @Override
    public int size() {
        return this.kept.size();
    }

    /** What is kept of every machine, each by its address: the servers of a rack each stand here under the rack's. */
    @Override
    public Set<Entry<IHostAddress, V>> entrySet() {
        return new AbstractSet<>() {
            @Override
            public Iterator<Entry<IHostAddress, V>> iterator() {
                final Iterator<Entry<Key, V>> all = HostMemory.this.kept.entrySet().iterator();
                return new Iterator<>() {
                    @Override
                    public boolean hasNext() {
                        return all.hasNext();
                    }

                    @Override
                    public Entry<IHostAddress, V> next() {
                        final Entry<Key, V> one = all.next();
                        return new SimpleImmutableEntry<>(one.getKey().host(), one.getValue());
                    }

                    @Override
                    public void remove() {
                        all.remove();
                    }
                };
            }

            @Override
            public int size() {
                return HostMemory.this.kept.size();
            }
        };
    }

    private void forget() {
        final List<V> gone = new ArrayList<>(this.kept.values());
        this.kept.clear();
        gone.forEach(this.letGo);
    }

    /** An address and the machine that stood there, none before the server has said which does. */
    private record Key(IHostAddress host, @Nullable NodeUuid machine) {

        private Key {
            Objects.requireNonNull(host, "host");
        }

        static Key of(final IHostAddress host) {
            return new Key(host, MachineAt.of(host));
        }
    }
}
