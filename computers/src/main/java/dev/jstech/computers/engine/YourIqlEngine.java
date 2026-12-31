/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.engine;

import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.os.install.PartSetup;
import dev.jstech.computers.os.parts.ProgramParts;
import dev.jstech.computers.program.IqlEngine;
import dev.jstech.computers.program.iql.IIqlView;
import dev.jstech.core.text.Text;

/**
 * Prophet YourIQL, the light and popular engine (computers/docs/design/databases.md): the network's language as it is
 * written, fast and light on memory, gaining its features version by version as the real one did. Views and
 * procedures came with 5.0; a Mainframe running 3.23 keeps none.
 */
public final class YourIqlEngine implements INetworkEngine {

    /** The version views and procedures came in. */
    public static final String SAVED_OBJECTS_SINCE = "5.0";

    @Override
    public EngineDef def() {
        return NetworkEngines.PROPHET_YOURIQL;
    }

    @Override
    public IqlEngine.Outcome query(final MainframeBlockEntity core, final IIqlView caller, final String statement,
                                   final int rowLimit) {
        final String version = core.installedEngines().getOrDefault(def().program(), "");
        final boolean saved = !version.isEmpty() && EngineVersions.atLeast(version, SAVED_OBJECTS_SINCE);
        final boolean there = PartSetup.has(core, ProgramParts.YOURIQL, ProgramParts.VIEWS);
        return new IqlEngine(core, caller, rowLimit, saved && there).withoutObjects(saved && !there
                ? PartSetup.leftOut(ProgramParts.YOURIQL, ProgramParts.VIEWS) : Text.EMPTY).run(statement);
    }
}
