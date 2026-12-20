/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.seismic;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * A Seismic Viewer view as its file keeps it ({@code .svw}, computers/docs/design/servers-and-racks.md): the survey it
 * looks at (its station, number and network), the tab, the camera or the slice, the depth and the ores shown. A text
 * of {@code key=value} lines, so it opens on any computer that reaches the survey. Pure.
 *
 * @param network the network the survey is kept on, or "" for the viewer's own
 * @param tab     the tab it shows: 0 the volume, 1 the slices, 2 the ores, 3 the survey
 * @param camera  the volume's camera as the 3D view writes it, or ""
 * @param depth   the height the slices cut at
 * @param sideAt  the z the side slice cuts through
 * @param hidden  the ore kinds not shown, by block id
 */
public record SeismicViewFile(String station, int survey, String network, int tab, String camera, int depth,
                              int sideAt, List<String> hidden, String what) {

    /** The extension a view file is saved with. */
    public static final String EXTENSION = "svw";
    private static final String HEADER = "# Seismic Viewer view";
    private static final String ASSIGN = "=";
    private static final String LIST = ",";

    public SeismicViewFile {
        Objects.requireNonNull(station, "station");
        Objects.requireNonNull(network, "network");
        Objects.requireNonNull(camera, "camera");
        Objects.requireNonNull(what, "what");
        hidden = List.copyOf(hidden);
    }

    /** The view written as its file's text. */
    public String write() {
        final StringBuilder out = new StringBuilder(HEADER).append('\n');
        line(out, "station", station);
        line(out, "survey", Integer.toString(survey));
        line(out, "network", network);
        line(out, "tab", Integer.toString(tab));
        line(out, "camera", camera);
        line(out, "depth", Integer.toString(depth));
        line(out, "side", Integer.toString(sideAt));
        line(out, "hidden", String.join(LIST, hidden));
        line(out, "what", what);
        return out.toString();
    }

    /** The view a file's text keeps, or empty for a text that is not one. */
    public static Optional<SeismicViewFile> read(final String text) {
        final Map<String, String> values = new LinkedHashMap<>();
        for (final String raw : text.split("\n", -1)) {
            final String line = raw.strip();
            final int at = line.indexOf(ASSIGN);
            if (line.startsWith("#") || at <= 0) {
                continue;
            }
            values.put(line.substring(0, at).strip(), line.substring(at + 1).strip());
        }
        if (!values.containsKey("survey") || !values.containsKey("station")) {
            return Optional.empty();
        }
        final List<String> hidden = new ArrayList<>();
        for (final String kind : values.getOrDefault("hidden", "").split(LIST, -1)) {
            if (!kind.isBlank()) {
                hidden.add(kind.strip());
            }
        }
        return Optional.of(new SeismicViewFile(values.get("station"), number(values.get("survey")),
                values.getOrDefault("network", ""), Math.max(0, Math.min(3, number(values.get("tab")))),
                values.getOrDefault("camera", ""), number(values.get("depth")), number(values.get("side")), hidden,
                values.getOrDefault("what", "")));
    }

    private static void line(final StringBuilder out, final String key, final String value) {
        out.append(key).append(ASSIGN).append(value.replace('\n', ' ')).append('\n');
    }

    private static int number(final String word) {
        try {
            return word == null ? 0 : Integer.parseInt(word.strip());
        } catch (final NumberFormatException e) {
            return 0;
        }
    }
}
