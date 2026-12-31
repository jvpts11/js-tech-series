/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.engine.prophet;

import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.internet.HostIndex;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.os.install.PartSetup;
import dev.jstech.computers.os.parts.ProgramParts;
import dev.jstech.computers.program.IqlEngine;
import dev.jstech.computers.program.iql.IIqlView;
import dev.jstech.core.text.Text;
import java.util.List;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;

/**
 * Everything one of the Prophet Database's own statements is run with: the engine, the Mainframe it runs on and its
 * level, what it keeps there, its version, who is acting, and how they read.
 */
record ProphetContext(ProphetEngine engine, MainframeBlockEntity core, ServerLevel level, ProphetMind mind,
                      String version, String actor, IIqlView caller, int rowLimit) {

    ProphetEstate estate() {
        return mind.estate();
    }

    /** Whether this version of the engine has {@code feature}, and its setup put it in. */
    boolean has(final ProphetFeature feature) {
        return feature.in(version) && PartSetup.has(core, ProgramParts.PROPHET_DATABASE, partOf(feature));
    }

    /** The refusal of a statement asking for {@code feature} on a version that lacks it, or set up without it. */
    IqlEngine.Outcome notEnabled(final ProphetFeature feature) {
        return fail(feature.in(version) ? PartSetup.leftOut(ProgramParts.PROPHET_DATABASE, partOf(feature))
                : ProphetDbTexts.NOT_ENABLED.with(feature.productName(), feature.since(), version));
    }

    /** Writes what the engine keeps into the Mainframe's save. */
    void save() {
        engine.save(core, mind);
    }

    /** Runs {@code statement} as the engine runs one typed: its own words, its states, or the language's core. */
    IqlEngine.Outcome run(final String statement) {
        return engine.query(core, caller, statement, rowLimit);
    }

    /** The Mainframe as a host of the network, whose own disk keeps the engine's files. */
    Optional<NetworkHosts.Host> mainframeHost() {
        if (core.networkUuid() == null) {
            return Optional.empty();
        }
        for (final NetworkHosts.Host host : HostIndex.hostsOf(level, core.networkUuid())) {
            if (host.guest() == null && host.block() == core) {
                return Optional.of(host);
            }
        }
        return Optional.empty();
    }

    static IqlEngine.Outcome ok(final Text said) {
        return new IqlEngine.Outcome(true, said, List.of());
    }

    static IqlEngine.Outcome fail(final Text said) {
        return new IqlEngine.Outcome(false, said, List.of());
    }

    /* The part of the program a feature comes in; empty for one the engine itself has. */
    private static String partOf(final ProphetFeature feature) {
        return switch (feature) {
            case DATA_GUARD -> ProgramParts.DATA_GUARD;
            case RMAN -> ProgramParts.RMAN;
            case ADVANCED_QUEUING -> ProgramParts.QUEUING;
            default -> "";
        };
    }
}
