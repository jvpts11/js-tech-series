/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.sigma.blazar;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.api.language.IProgrammingLanguage.SourceText;
import dev.jstech.computers.sigma.SigmaCompiler;
import dev.jstech.computers.sigma.SourceFile;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class ReadySiteTest {

    @Test
    void files_ofEverySiteBuildWithAndWithoutTheSampleContent() {
        for (final ReadySite site : ReadySite.values()) {
            for (final boolean sample : new boolean[] {true, false}) {
                final BlazarBuild.Built built = BlazarBuild.assemble(sources(site.files(sample)));
                assertTrue(built.complaints().isEmpty(), site + ": " + built.complaints());
                final List<SourceFile> files = new ArrayList<>();
                built.files().forEach(one -> files.add(new SourceFile(one.name(), one.text())));
                final SigmaCompiler.Result compiled = SigmaCompiler.compile(files);
                assertTrue(compiled.ok(), site + " (sample " + sample + "):\n" + String.join("\n", compiled.lines()));
            }
        }
    }

    @Test
    void program_followsThePackagesName() {
        assertEquals("ores_mirror_page", ReadySite.MIRROR_PAGE.program());
        assertEquals("ores-portal", ReadySite.PORTAL.pack());
    }

    private static List<SourceText> sources(final Map<String, String> files) {
        final List<SourceText> out = new ArrayList<>();
        files.forEach((name, text) -> out.add(new SourceText(name, text)));
        return out;
    }
}
