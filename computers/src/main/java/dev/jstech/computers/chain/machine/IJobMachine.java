/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.chain.machine;

import com.google.gson.JsonObject;
import dev.jstech.core.model.JobClock;
import java.util.List;
import net.minecraft.world.item.ItemStack;

/**
 * A chain machine whose work is one job from end to end, a computer put together or written: what it works on, how
 * long the job is and how far it has come, as its players see them.
 */
public interface IJobMachine {

    /** What it works on, as it will come out; empty while it works on nothing. */
    ItemStack subject();

    /** How long the job takes, in ticks; 0 with none. */
    int ticks();

    /** How much of the job is done, from 0 to 1. */
    float done();

    /** Which of its services the job is, as its model names their animations; empty for its first. */
    default String service() {
        return "";
    }

    /** Whether the job reads a system or programs off a disc. */
    default boolean writesSystem() {
        return true;
    }

    /** The parts its work is in, each where {@code rig} has it in the working animation; none for a work of one. */
    default List<JobClock.Part> parts(final JsonObject rig) {
        return List.of();
    }
}
