/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import dev.jstech.computers.audio.ComputingSounds;
import dev.jstech.core.audio.AudioDevice;
import dev.jstech.core.audio.LoopRequest;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * The music of a game played on the machine: Kubiki's tune, out of a sound card in its chip voices or, on a machine
 * with no card, beeped by the speaker in the case, one note at a time, as the games of those machines did.
 *
 * <p>The game asks for it while a game runs and keeps asking every few seconds; the machine stops it when the game
 * says so, when the asking stops, or when it goes off. A game left on a monitor nobody looks at falls silent by itself,
 * and so does one whose player has walked away. The system's volume sets the card's loudness, and a muted system plays
 * nothing through it; the speaker in the case answers to no volume setting, as it never did.
 */
final class GameMusic {

    private final AbstractComputerBlockEntity machine;
    private Kind kind = Kind.NONE;
    private float volume;
    /* The game time the music stops unless the game asks for it again before then. */
    private long until;

    /** How long one asking keeps the music on: twice as long as the game waits between two. */
    static final int KEEP_TICKS = 80;
    private static final String NBT_KIND = "GameMusic";
    private static final String NBT_VOLUME = "GameMusicVolume";

    GameMusic(final AbstractComputerBlockEntity machine) {
        this.machine = machine;
    }

    /** What plays the music: nothing, the sound card, or the speaker in the case, each by a word of its own. */
    enum Kind {
        NONE("none"), CARD("card"), CASE("case");

        private final String word;

        Kind(final String word) {
            this.word = word;
        }

        /* The kind a word names, nothing for a word that names none. */
        static Kind named(final String word) {
            return switch (word) {
                case "card" -> CARD;
                case "case" -> CASE;
                default -> NONE;
            };
        }
    }

    /** The game asks for its music, or for it to stop. */
    void ask(final ServerLevel level, final boolean on) {
        Kind wanted = Kind.NONE;
        float loudness = 0.0F;
        if (on && machine.isRunning()) {
            final AudioDevice device = machine.audioHost().audioDevice();
            if (device.samples()) {
                loudness = machine.audioHost().audioVolume();
                wanted = loudness > 0.0F && device.audible() ? Kind.CARD : Kind.NONE;
            } else {
                loudness = 1.0F;
                wanted = Kind.CASE;
            }
        }
        until = level.getGameTime() + KEEP_TICKS;
        set(wanted, loudness);
    }

    /** Stops the music once the asking has stopped, or the machine has. */
    void tick(final ServerLevel level) {
        if (kind != Kind.NONE && (level.getGameTime() > until || !machine.isRunning())) {
            set(Kind.NONE, 0.0F);
        }
    }

    /** The tune the client keeps running for as long as the server says it plays. */
    List<LoopRequest> loops() {
        return switch (kind) {
            case NONE -> List.of();
            case CARD -> List.of(new LoopRequest(ComputingSounds.PROGRAM_KUBIKI_CARD, volume, 1.0F, null));
            case CASE -> List.of(LoopRequest.of(ComputingSounds.PROGRAM_KUBIKI_CASE));
        };
    }

    void saveForClient(final CompoundTag tag) {
        tag.putString(NBT_KIND, kind.word);
        tag.putFloat(NBT_VOLUME, volume);
    }

    void loadFromClient(@Nullable final CompoundTag tag) {
        kind = Kind.named(tag == null ? "" : tag.getString(NBT_KIND));
        volume = tag == null ? 0.0F : tag.getFloat(NBT_VOLUME);
    }

    private void set(final Kind to, final float loudness) {
        if (kind == to && volume == loudness) {
            return;
        }
        kind = to;
        volume = loudness;
        machine.fields().syncToClients();
    }
}
