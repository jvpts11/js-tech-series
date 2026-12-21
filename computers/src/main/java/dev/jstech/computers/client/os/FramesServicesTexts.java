/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/** The words of Frames' Services window. */
@TextHolder
final class FramesServicesTexts {

    static final TextKey TITLE = TextKey.of("jsc.services.title", "Services");
    static final TextKey LOCAL = TextKey.of("jsc.services.local", "Services (Local)");
    static final TextKey NAME = TextKey.of("jsc.services.name", "NAME");
    static final TextKey STATUS = TextKey.of("jsc.services.status", "STATUS");
    static final TextKey STARTUP = TextKey.of("jsc.services.startup", "STARTUP");
    static final TextKey RUNNING = TextKey.of("jsc.services.running", "Running");
    static final TextKey STARTING = TextKey.of("jsc.services.starting", "Starting");
    static final TextKey STOPPED = TextKey.of("jsc.services.stopped", "Stopped");
    static final TextKey AUTOMATIC = TextKey.of("jsc.services.automatic", "Automatic");
    static final TextKey MANUAL = TextKey.of("jsc.services.manual", "Manual");
    static final TextKey DISABLED = TextKey.of("jsc.services.disabled", "Disabled");
    static final TextKey START = TextKey.of("jsc.services.start", "Start");
    static final TextKey STOP = TextKey.of("jsc.services.stop", "Stop");
    static final TextKey RESTART = TextKey.of("jsc.services.restart", "Restart");
    static final TextKey PROPERTIES = TextKey.of("jsc.services.properties", "Properties");
    static final TextKey REFRESH = TextKey.of("jsc.services.refresh", "Refresh");
    static final TextKey HELP = TextKey.of("jsc.services.help", "Help");
    static final TextKey NONE = TextKey.of("jsc.services.none", "There are no services.");
    static final TextKey PROPERTIES_TITLE = TextKey.of("jsc.services.properties_title", "%s Properties (Local)");
    static final TextKey SERVICE_NAME = TextKey.of("jsc.services.service_name", "Service name:");
    static final TextKey DISPLAY_NAME = TextKey.of("jsc.services.display_name", "Display name:");
    static final TextKey DESCRIPTION = TextKey.of("jsc.services.description", "Description:");
    static final TextKey PATH = TextKey.of("jsc.services.path", "Path:");
    static final TextKey STARTUP_TYPE = TextKey.of("jsc.services.startup_type", "Startup type:");
    static final TextKey SERVICE_STATUS = TextKey.of("jsc.services.service_status", "Service status:");
    static final TextKey RECOVERY = TextKey.of("jsc.services.recovery", "Restart the service when it fails");
    static final TextKey SYSTEM_PATH = TextKey.of("jsc.services.system_path", "Part of the system");
    static final TextKey OK = TextKey.of("jsc.services.ok", "OK");
    static final TextKey CANCEL = TextKey.of("jsc.services.cancel", "Cancel");
    // The Predictive Cache's forecast model (computers/docs/design/ai.md).
    static final TextKey FORECAST_MODEL = TextKey.of("jsc.services.forecast_model", "Forecast model:");
    static final TextKey NO_FORECAST = TextKey.of("jsc.services.no_forecast", "none");
    static final TextKey STAGES = TextKey.of("jsc.services.stages", "Stages:");
    static final TextKey HITS = TextKey.of("jsc.services.hits", "Hits:");
    static final TextKey READS = TextKey.of("jsc.services.reads", "Reads:");
    static final TextKey STAGES_VALUE = TextKey.of("jsc.services.stages_value",
            "the next 30 min of reads, as forecast");
    static final TextKey HITS_MODEL = TextKey.of("jsc.services.hits_model", "81% of reads (64% without a model)");
    static final TextKey HITS_NONE = TextKey.of("jsc.services.hits_none", "64% of reads");
    static final TextKey READS_MODEL = TextKey.of("jsc.services.reads_model", "20% sooner (15% without a model)");
    static final TextKey READS_NONE = TextKey.of("jsc.services.reads_none", "15% sooner");

    private FramesServicesTexts() {
    }
}
