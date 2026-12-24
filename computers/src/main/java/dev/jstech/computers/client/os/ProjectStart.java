/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.os.edit.project.ProjectTemplate;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * The source files a new project starts with.
 *
 * <p>The wizard asks the machine whether each is there already and then writes each, so both go by this one list: a
 * file written but never asked about would put a template's first lines over a program the player wrote.
 */
final class ProjectStart {

    private ProjectStart() {
    }

    /** What the files hold, by their paths inside the project's folder: the first source, then the rest. */
    static Map<String, String> sources(final ProjectTemplate.Offer template, final String project) {
        final Map<String, String> files = new LinkedHashMap<>();
        final String first = template.firstSource(project);
        if (!first.isEmpty()) {
            files.put(first, template.source(project));
        }
        // A system written in Σ starts with every one of its parts, a site or an app with its entry.
        files.putAll(template.moreFiles(project));
        return files;
    }
}
