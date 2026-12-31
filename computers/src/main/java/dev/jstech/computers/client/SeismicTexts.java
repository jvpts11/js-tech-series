/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/** What a Seismic Survey Station's window says. */
@TextHolder
final class SeismicTexts {

    static final TextKey TITLE = TextKey.of("jsc.seismic.station.title", "SEISMIC SURVEY STATION");
    static final TextKey THIS_STATION = TextKey.of("jsc.seismic.station.this", "THIS STATION");
    static final TextKey NAME = TextKey.of("jsc.seismic.station.name", "Name");
    static final TextKey SHOWN_AS = TextKey.of("jsc.seismic.station.shown_as", "Shown as");
    static final TextKey ADDRESS = TextKey.of("jsc.seismic.station.address", "Address");
    static final TextKey AT = TextKey.of("jsc.seismic.station.at", "At");
    static final TextKey REACH = TextKey.of("jsc.seismic.station.reach", "REACH");
    static final TextKey SIDE = TextKey.of("jsc.seismic.station.side", "%s x %s");
    static final TextKey NEEDS = TextKey.of("jsc.seismic.station.needs", "needs %s nodes");
    static final TextKey NEEDS_EXA = TextKey.of("jsc.seismic.station.needs_exa", "needs an Exa one");
    static final TextKey TO_BOTTOM = TextKey.of("jsc.seismic.station.to_bottom", "to y -64");
    static final TextKey IMAGED_ON = TextKey.of("jsc.seismic.station.imaged_on", "IMAGED ON");
    static final TextKey NO_MACHINE = TextKey.of("jsc.seismic.station.no_machine", "No supercomputer on the network");
    static final TextKey MACHINE_ROW = TextKey.of("jsc.seismic.station.machine_row", "%s, %s nodes, %s");
    static final TextKey ENOUGH = TextKey.of("jsc.seismic.station.enough", "enough");
    static final TextKey TOO_SMALL = TextKey.of("jsc.seismic.station.too_small", "too small");
    static final TextKey SURVEY = TextKey.of("jsc.seismic.station.survey", "SURVEY");
    static final TextKey IDLE = TextKey.of("jsc.seismic.station.idle", "Ready to survey %s x %s");
    static final TextKey NONE_ENOUGH = TextKey.of("jsc.seismic.station.none_enough",
            "Nothing here can image %s x %s: START only records it");
    static final TextKey RECORDING = TextKey.of("jsc.seismic.station.recording", "Recording %s of %s strikes");
    static final TextKey WAITING = TextKey.of("jsc.seismic.station.waiting",
            "Recorded; waiting for a supercomputer enough");
    static final TextKey IMAGING = TextKey.of("jsc.seismic.station.imaging", "Imaging: job %s, %s%%");
    static final TextKey DONE = TextKey.of("jsc.seismic.station.done", "Imaged whole: open it in the Seismic Viewer");
    static final TextKey START = TextKey.of("jsc.seismic.station.start", "START");
    static final TextKey STOP = TextKey.of("jsc.seismic.station.stop", "STOP");
    static final TextKey NO_NETWORK = TextKey.of("jsc.seismic.station.no_network", "No network: lay a data cable");
    static final TextKey NETWORK = TextKey.of("jsc.seismic.station.network", "NETWORK");
    static final TextKey BY_PORT = TextKey.of("jsc.seismic.station.by_port", "%s, by its data port");
    static final TextKey LAST_SURVEY = TextKey.of("jsc.seismic.station.last_survey", "LAST SURVEY");
    static final TextKey LAST_ROW = TextKey.of("jsc.seismic.station.last_row", "day %s, %s x %s");
    static final TextKey NONE_YET = TextKey.of("jsc.seismic.station.none_yet", "none yet");
    static final TextKey GEOPHONES = TextKey.of("jsc.seismic.station.geophones", "GEOPHONES");
    static final TextKey ON_LINE = TextKey.of("jsc.seismic.station.on_line", "%s on the line");

    private SeismicTexts() {
    }
}
