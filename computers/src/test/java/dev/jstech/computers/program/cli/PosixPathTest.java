/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.os.ShellFamily;
import dev.jstech.computers.os.UnixTree;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PosixPathTest {

    private static final TextKey NOT_THERE = TextKey.of("jsc.test.not_there", "%s: gone");

    @Test
    void toDos_rootAbsolute_mapsToSystemDriveRoot() {
        assertEquals("C:\\", PosixPath.toDos("/"));
    }

    @Test
    void toDos_absolutePath_mapsToSystemDrive() {
        assertEquals("C:\\etc\\os-release", PosixPath.toDos("/etc/os-release"));
    }

    @Test
    void toDos_tilde_expandsToHome() {
        assertEquals("C:\\home\\player", PosixPath.toDos("~"));
        assertEquals("C:\\home\\player\\docs", PosixPath.toDos("~/docs"));
    }

    @Test
    void toDos_mediaMount_mapsToDriveLetter() {
        assertEquals("D:\\", PosixPath.toDos("/media/d"));
        assertEquals("E:\\recipes\\iron.craft", PosixPath.toDos("/media/e/recipes/iron.craft"));
    }

    @Test
    void toDos_mediaWithoutLetter_staysOnSystemDrive() {
        assertEquals("C:\\media\\usb", PosixPath.toDos("/media/usb"));
    }

    @Test
    void toDos_relative_passesThrough() {
        assertEquals("docs/../notes", PosixPath.toDos("docs/../notes"));
        assertEquals("", PosixPath.toDos("   "));
    }

    @Test
    void render_systemDrive_isRootedTree() {
        assertEquals("/", PosixPath.render(DosPath.Location.root('C')));
        assertEquals("/home/player/docs", PosixPath.render(new DosPath.Location('C', List.of("home", "player", "docs"))));
    }

    @Test
    void render_otherDrive_isMediaMount() {
        assertEquals("/media/d", PosixPath.render(DosPath.Location.root('D')));
        assertEquals("/media/e/x", PosixPath.render(new DosPath.Location('E', List.of("x"))));
    }

    @Test
    void renderForPrompt_home_abbreviatesToTilde() {
        assertEquals("~", PosixPath.renderForPrompt(PosixPath.home()));
        assertEquals("~/docs", PosixPath.renderForPrompt(PosixPath.home().child("docs")));
        assertEquals("/etc", PosixPath.renderForPrompt(new DosPath.Location('C', List.of("etc"))));
    }

    @Test
    void roundTrip_resolveThroughDosPath_landsOnExpectedLocation() {
        final DosPath.Location cwd = PosixPath.home();
        final DosPath.Location resolved = DosPath.resolve(cwd, PosixPath.toDos("../shared"));
        assertEquals("/home/shared", PosixPath.render(resolved));
        final DosPath.Location media = DosPath.resolve(cwd, PosixPath.toDos("/media/d/backup"));
        assertEquals("/media/d/backup", PosixPath.render(media));
    }

    @Test
    void toDos_onSystemV_expandsTheTildeToTheHomeUnderUsr() {
        assertEquals("C:\\usr\\player", PosixPath.toDos(UnixTree.SYSTEM_V, "~"));
        assertEquals("C:\\usr\\player\\notes.txt", PosixPath.toDos(UnixTree.SYSTEM_V, "~/notes.txt"));
    }

    @Test
    void toDos_onSystemV_mountsTheOtherDrivesUnderMnt() {
        assertEquals("D:\\backup", PosixPath.toDos(UnixTree.SYSTEM_V, "/mnt/d/backup"));
        assertEquals("C:\\media\\d", PosixPath.toDos(UnixTree.SYSTEM_V, "/media/d"));
    }

    @Test
    void render_onSystemV_namesAnotherDriveByItsMountUnderMnt() {
        assertEquals("/mnt/d", PosixPath.render(UnixTree.SYSTEM_V, DosPath.Location.root('D')));
        assertEquals("/mnt/e/x", PosixPath.render(UnixTree.SYSTEM_V, new DosPath.Location('E', List.of("x"))));
    }

    @Test
    void renderForPrompt_onSystemV_abbreviatesItsOwnHomeAndNotTheCommonOne() {
        assertEquals("~", PosixPath.renderForPrompt(UnixTree.SYSTEM_V, PosixPath.home(UnixTree.SYSTEM_V)));
        assertEquals("~/docs", PosixPath.renderForPrompt(UnixTree.SYSTEM_V,
                PosixPath.home(UnixTree.SYSTEM_V).child("docs")));
        assertEquals("/home/player", PosixPath.renderForPrompt(UnixTree.SYSTEM_V, PosixPath.home()));
    }

    @Test
    void typed_isTheMachinesOwnPathOnAUnixAndWhatWasTypedElsewhere() {
        assertEquals("C:\\home\\player\\a.txt", PosixPath.typed(new Machine(ShellFamily.POSIX), "~/a.txt"));
        assertEquals("D:\\a.txt", PosixPath.typed(new Machine(ShellFamily.POSIX), "/media/d/a.txt"));
        assertEquals("/media/d/a.txt", PosixPath.typed(new Machine(ShellFamily.DOS), "/media/d/a.txt"));
    }

    @Test
    void said_namesAPathOfTheLineAsItWasTyped() {
        final Machine unix = new Machine(ShellFamily.POSIX);
        final Text refused = NOT_THERE.with("C:\\home\\player\\a.txt");

        assertEquals("~/a.txt: gone", PosixPath.said(unix, refused, "~/b.txt", "~/a.txt").english());
        assertEquals("/home/player/a.txt: gone", PosixPath.said(unix, refused, "~/b.txt").english(),
                "a path nobody typed is written as a Unix writes one");
        assertEquals("/media/d/a.txt: gone", PosixPath.said(unix, NOT_THERE.with("D:\\a.txt"), "~/b.txt").english());
        assertEquals("C:\\home\\player\\a.txt: gone",
                PosixPath.said(new Machine(ShellFamily.DOS), refused, "b.txt").english());
        assertEquals("plain words", PosixPath.said(unix, Text.literal("plain words"), "~/a.txt").english());
    }

    /** A machine with nothing but the family its shell is of. */
    private record Machine(ShellFamily shellFamily) implements ICliComputer {
    }
}
