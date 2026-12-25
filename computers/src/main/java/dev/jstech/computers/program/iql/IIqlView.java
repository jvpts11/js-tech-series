/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql;

import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.core.text.Text;
import dev.jstech.core.uuid.NodeUuid;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * The whole of a machine that the IQL Engine needs: one way to read, one way to act.
 *
 * <p>A statement either asks what the network holds or asks it to do something, so those are the two things the
 * engine is handed. It is given this rather than a computer because an engine that declares a computer declares
 * far more than it uses, and whoever reads it cannot tell what it touches.
 */
public interface IIqlView {

    /**
     * The rows a {@code QUERY <object>} brings back.
     *
     * @param object the name of what is being asked about
     * @param where  the condition a row has to meet, or null for every row
     * @param server a server name to scope the read to, or {@code ""} for the whole network
     * @param limit  the largest number of rows to hand back
     */
    List<ICliComputer.StoredItem> queryObject(String object, IIqlCondition where, String server, int limit);

    /**
     * The same read with every column of the table, sorted by {@code orderBy} when there is one: what a studio's
     * grid shows. {@link IqlTable#NONE} where the machine keeps no tables.
     */
    default IqlTable queryTable(final String object, final IIqlCondition where, final String server, final int limit,
                                final String orderBy, final boolean descending) {
        return IqlTable.NONE;
    }

    /**
     * Why a {@code QUERY} of {@code object} has nothing to answer, such as no table by that name; null when it has, or
     * where the machine cannot tell.
     */
    @Nullable
    default Text tableProblem(final String object) {
        return null;
    }

    /** Carries out a statement that changes something, and says how it went. */
    ICliComputer.OpResult execute(IqlOperation operation);

    /**
     * Carries out a request about the network's Operations or the upkeep of its storage (an Operation's life, MIGRATE,
     * SCRUB, RESTORE, EXPORT, CHECK CRAFT, a composed Operation), and says how it went; refused where nothing takes it.
     */
    default ICliComputer.OpResult request(final IIqlRequest request) {
        return ICliComputer.OpResult.fail(IqlError.REQUEST_NOT_HERE.text());
    }

    /**
     * Makes one of this machine's own Redstone Interfaces read or emit, marked with {@code by}, and says how it went.
     * An interface is the machine's, not the network's, so the machine that runs the statement is the one asked.
     */
    ICliComputer.OpResult setRedstone(IqlRedstoneStatement statement, String by);

    /**
     * What the file at {@code path} on this machine weighs, in bytes, as a FILE literal stores it; -1 where it holds
     * none, as a job, which runs on no computer, holds none.
     */
    default long fileSize(final String path) {
        return -1L;
    }

    /**
     * The machine running the statement, on its network, whose own disks a path with no host in it is on (a SAMPLE's
     * dataset, a TRAIN's); null for a job, which runs on no computer, and paths are then the Mainframe's.
     */
    @Nullable
    default NodeUuid node() {
        return null;
    }

    /**
     * The name the log knows whoever runs the statement by, the computer's and how it asked, "lab (IQL)"; empty where
     * no computer runs it.
     */
    default String origin() {
        return "";
    }
}
