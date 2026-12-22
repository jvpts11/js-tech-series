/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.mirror;

import static org.junit.jupiter.api.Assertions.assertEquals;

import dev.jstech.computers.os.PackageManagerKind;
import dev.jstech.computers.os.Platform;
import java.util.List;
import org.junit.jupiter.api.Test;

class SourcesListsTest {

    @Test
    void read_findsEachSourceInEverySystemsOwnForm() {
        final List<SourcesLists.Source> sources = SourcesLists.read("""
                # the network's mirror first
                deb http://mirror.oresnetwork.com/debian bookworm main
                Server = http://mirror.lighthouse.fed/arch/$repo/os/$arch
                mirror: { url: "pkg+http://board/freebsd/${ABI}/quarterly", enabled: yes }
                midsoft http://mirror.oresnetwork.com/midsoft
                http://plain
                """);
        assertEquals(5, sources.size());
        assertEquals(new SourcesLists.Source("mirror.oresnetwork.com", "debian"), sources.get(0));
        assertEquals(new SourcesLists.Source("mirror.lighthouse.fed", "arch"), sources.get(1));
        assertEquals(new SourcesLists.Source("board", "freebsd"), sources.get(2));
        assertEquals(new SourcesLists.Source("mirror.oresnetwork.com", "midsoft"), sources.get(3));
        assertEquals(new SourcesLists.Source("plain", ""), sources.get(4));
    }

    @Test
    void lineOf_writesWhatReadFindsAgain() {
        final SourcesLists.Source source = new SourcesLists.Source("mirror", "ppa");
        for (final PackageManagerKind manager : PackageManagerKind.values()) {
            final String line = SourcesLists.lineOf(manager, Platform.LINUX, "steve", source);
            assertEquals(List.of(source), SourcesLists.read(line), "the line apt, pacman or pkg write: " + line);
        }
        assertEquals(List.of(source), SourcesLists.read(SourcesLists.lineOf(PackageManagerKind.NONE,
                Platform.FRAMES, "steve", source)));
    }

    @Test
    void fileOf_namesEachManagersFile() {
        assertEquals("/etc/apt/sources.list", SourcesLists.fileOf(PackageManagerKind.APT, Platform.LINUX));
        assertEquals("/etc/pacman.d/mirrorlist", SourcesLists.fileOf(PackageManagerKind.PACMAN, Platform.LINUX));
        assertEquals("/etc/portage/make.conf", SourcesLists.fileOf(PackageManagerKind.EMERGE, Platform.LINUX));
        assertEquals(SourcesLists.PCKMGR, SourcesLists.fileOf(PackageManagerKind.NONE, Platform.FRAMES));
    }

    /* Portage keeps its mirror among its build options, whose other lines are no sources. */
    @Test
    void read_ofMakeConf_findsTheMirrorAmongTheBuildOptions() {
        assertEquals(List.of(new SourcesLists.Source("mirror.lighthouse.fed", "gentoo")), SourcesLists.read("""
                # Please consult /usr/share/portage/config/make.conf.example
                COMMON_FLAGS="-O2 -pipe"
                MAKEOPTS="-j8"
                GENTOO_MIRRORS="http://mirror.lighthouse.fed/gentoo"
                """));
    }
}
