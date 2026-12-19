/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.engine.prophet;

import dev.jstech.computers.engine.EngineVersions;

/**
 * What the Prophet Database can do, each from the version it came in, as Oracle's own came
 * (computers/docs/design/databases.md): a Mainframe whose version is older answers that it cannot.
 */
public enum ProphetFeature {
    /** Its procedural language, for procedures. */
    PL_IQL("PL/IQL", "7"),
    /** The catalogue split by mod, a query reading only the parts it names. */
    PARTITIONING("Partitioning", "8"),
    /** Views whose rows are kept and refreshed on a schedule. */
    MATERIALIZED_VIEWS("Materialized Views", "8i"),
    /** Backups that know the engine: a database written out whole and read back. */
    RMAN("RMAN", "8i"),
    /** Message queues between programs. */
    ADVANCED_QUEUING("Advanced Queuing", "8i"),
    /** Subframes acting as full peers: the index parts they hold are read with no hop. */
    RAC("RAC", "9i"),
    /** A standby Mainframe kept up to date, which takes over with everything the engine knows. */
    DATA_GUARD("Data Guard", "9i"),
    /** Reading the stock as it was at a past moment, from the Operations log. */
    FLASHBACK_QUERY("Flashback Query", "9i"),
    /** A query's filtering run on the computational drives, its in-memory steps in PIM memory. */
    SMART_SCAN("Smart Scan", "11g"),
    /** The catalogue copied to another network of the federation, read there without crossing the WAN. */
    GOLDENGATE("GoldenGate", "11g"),
    /** Pluggable catalogues, each with its own views, states, procedures and team. */
    MULTITENANT("Multitenant", "12c"),
    /** A hot set of items held in memory, whose reads skip the disk's wait. */
    IN_MEMORY("In-Memory", "12c"),
    /** Its look interval and batch tuned by itself. */
    AUTONOMOUS("Autonomous", "18c"),
    /** Tables whose rows nobody can alter, each chained to the one before and to Teracoin's chain. */
    BLOCKCHAIN_TABLES("Blockchain Tables", "21c");

    private final String productName;
    private final String since;

    ProphetFeature(final String productName, final String since) {
        this.productName = productName;
        this.since = since;
    }

    /** The feature's name, as Prophet sells it. */
    public String productName() {
        return productName;
    }

    /** The version it came in. */
    public String since() {
        return since;
    }

    /** Whether an engine of {@code version} has it; an engine of no version has nothing. */
    public boolean in(final String version) {
        return !version.isEmpty() && EngineVersions.atLeast(version, since);
    }
}
