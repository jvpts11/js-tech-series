/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.benchmark;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** A run of 3DMarc 2001 a machine keeps, which it is among its own and the world's time of day it ended, in ticks. */
public record MarcRun(int id, long at, BenchSetting setting, MarcScores scores) {

    public static final Codec<MarcRun> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.fieldOf("id").forGetter(MarcRun::id),
            Codec.LONG.fieldOf("at").forGetter(MarcRun::at),
            BenchSetting.CODEC.fieldOf("setting").forGetter(MarcRun::setting),
            Codec.INT.listOf().fieldOf("games").forGetter(run -> run.scores().games()),
            Codec.INT.fieldOf("fill").forGetter(run -> run.scores().fill()),
            Codec.INT.fieldOf("triangles").forGetter(run -> run.scores().triangles()),
            Codec.INT.fieldOf("score").forGetter(run -> run.scores().score())
    ).apply(instance, (id, at, setting, games, fill, triangles, score) -> new MarcRun(id, at, setting,
            new MarcScores(games, fill, triangles, score))));
}
