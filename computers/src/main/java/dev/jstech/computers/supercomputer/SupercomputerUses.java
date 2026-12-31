/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.supercomputer;

import dev.jstech.computers.blockentity.SeismicStationBlockEntity;
import dev.jstech.computers.cluster.ClusterBook;
import dev.jstech.computers.cluster.GroupInstalls;
import dev.jstech.computers.neural.SupercomputerTraining;
import dev.jstech.computers.seismic.SeismicSurveys;
import dev.jstech.computers.slurry.JobKind;
import dev.jstech.computers.slurry.Slurry;
import dev.jstech.computers.top500.Top500;
import dev.jstech.computers.weather.NetworkForecasts;

/**
 * What a supercomputer is used for, each use a kind of job in Slurry's queue: the world's weather worked out ahead,
 * LINPACK for the server's TOP500, a seismic survey imaged, a big IQL query split across the nodes. Declared once,
 * from the mod's constructor, with what each kind's state needs kept.
 */
public final class SupercomputerUses {

    private SupercomputerUses() {
    }

    public static void declare() {
        NetworkForecasts.listen();
        Slurry.work(JobKind.WEATHER, NetworkForecasts.WORK);
        Top500.listen();
        Slurry.work(JobKind.HPL, Top500.WORK);
        Slurry.work(JobKind.IQL, ParallelQueries.WORK);
        SeismicSurveys.listen();
        SeismicStationBlockEntity.listen();
        Slurry.work(JobKind.SEISMIC, SeismicSurveys.WORK);
        // A model trained across the nodes (computers/docs/design/ai.md).
        Slurry.work(JobKind.TRAIN, SupercomputerTraining.WORK);
        // The Cluster Manager's groups, servers' admin passwords and alerts, and its installs on a group.
        ClusterBook.listen();
        GroupInstalls.listen();
    }
}
