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
import dev.jstech.computers.os.fs.ColourPicture;
import dev.jstech.computers.sigma.SigmaCompiler;
import dev.jstech.computers.sigma.SourceFile;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Test;

class ReadySiteTest {

    @Test
    void files_ofEverySiteBuildWithAndWithoutTheSampleContent() {
        final StringBuilder wrong = new StringBuilder();
        for (final ReadySite site : ReadySite.values()) {
            for (final boolean sample : new boolean[] {true, false}) {
                // As Setup writes it on a Frames server, whose paths have the back slash a text escapes.
                final BlazarBuild.Built built = BlazarBuild.assemble(sources(site.files(sample,
                        "C:\\Sites\\" + site.pack() + "\\kept")));
                assertTrue(built.complaints().isEmpty(), site + ": " + built.complaints());
                final List<SourceFile> files = new ArrayList<>();
                built.files().forEach(one -> files.add(new SourceFile(one.name(), one.text())));
                final SigmaCompiler.Result compiled = SigmaCompiler.compile(files);
                if (!compiled.ok()) {
                    wrong.append(site).append(" (sample ").append(sample).append("):\n")
                            .append(String.join("\n", compiled.lines())).append('\n');
                }
            }
        }
        assertTrue(wrong.isEmpty(), wrong.toString());
    }

    @Test
    void files_ofASiteItsVisitorsWriteInSayWhereTheirWordsAreKept() {
        final Map<String, String> wiki = ReadySite.WIKI.files(true, "/srv/blockwiki/kept");
        assertTrue(wiki.containsKey("Store.sgs"), "how it keeps them is there to read: " + wiki.keySet());
        assertTrue(wiki.get("Site.sgs").contains("Wiki.Fill(true, \"/srv/blockwiki/kept\");"), wiki.get("Site.sgs"));

        final Map<String, String> shop = ReadySite.SUPPLY.files(true, "/srv/overworld-supply/kept");
        assertTrue(!shop.containsKey("Store.sgs") && shop.get("Site.sgs").contains("Supply.Fill(true);"),
                "a site nobody writes in keeps nothing: " + shop.get("Site.sgs"));
    }

    @Test
    void files_ofEverySiteAskOnlyForWhatTheSiteServes() {
        final Pattern asked = Pattern.compile("(?:src|background|href)=\"/?([\\w.]+\\.(?:pix|css))\""
                + "|url\\(/?([\\w.]+\\.pix)\\)");
        for (final ReadySite site : ReadySite.values()) {
            final Map<String, String> files = site.files(true);
            final Set<String> wanted = new TreeSet<>();
            files.forEach((name, text) -> {
                final Matcher found = asked.matcher(name.endsWith(".pix") ? "" : text);
                while (found.find()) {
                    wanted.add(found.group(1) == null ? found.group(2) : found.group(1));
                }
            });
            assertTrue(files.keySet().containsAll(wanted), site + " asks for " + wanted + " and has " + files.keySet());
            files.forEach((name, text) -> assertTrue(!name.endsWith(".pix") || ColourPicture.decode(text) != null,
                    site + ": " + name + " is no picture"));
        }
    }

    @Test
    void files_ofTheOldestSitesNeedNoStyle() {
        for (final ReadySite site : List.of(ReadySite.HOMEPAGE, ReadySite.PORTAL, ReadySite.BOARD)) {
            site.files(true).forEach((name, text) -> assertTrue(!name.endsWith(".css") && !text.contains(" style=")
                    && !text.contains("<style"), site + " was made before there were styles: " + name));
        }
    }

    @Test
    void program_followsThePackagesName() {
        assertEquals("mirror_front_page", ReadySite.MIRROR_PAGE.program());
        assertEquals("overworld-portal", ReadySite.PORTAL.pack());
    }

    private static List<SourceText> sources(final Map<String, String> files) {
        final List<SourceText> out = new ArrayList<>();
        files.forEach((name, text) -> out.add(new SourceText(name, text)));
        return out;
    }
}
