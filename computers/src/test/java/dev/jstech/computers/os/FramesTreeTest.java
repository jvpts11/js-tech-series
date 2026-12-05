/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.os.fs.SystemLayout;
import java.util.List;
import org.junit.jupiter.api.Test;

class FramesTreeTest {

    private static final List<FramesTree> TREES = List.of(FramesTree.NINETY_FIVE, FramesTree.XP, FramesTree.MODERN);

    @Test
    void ofRank_givesEachEditionItsTree() {
        assertSame(FramesTree.NINETY_FIVE, FramesTree.ofRank(1));
        assertSame(FramesTree.XP, FramesTree.ofRank(2));
        assertSame(FramesTree.MODERN, FramesTree.ofRank(3));
        assertSame(FramesTree.MODERN, FramesTree.ofRank(5));
    }

    @Test
    void of_givesTheModernTreeWithNoSystem() {
        assertSame(FramesTree.MODERN, FramesTree.of(null));
    }

    @Test
    void ninetyFive_keepsMyDocumentsAndTheStartUpFilesAtTheRoot() {
        final FramesTree tree = FramesTree.NINETY_FIVE;
        assertEquals("My Documents", tree.documents());
        assertEquals("Frames/Desktop", tree.desktop());
        assertTrue(tree.rootFiles().containsKey("autoexec.bat"));
        assertTrue(tree.rootFiles().containsKey("config.sys"));
        assertTrue(tree.directories().stream().noneMatch(dir -> dir.startsWith("Users")));
    }

    @Test
    void xp_keepsEachPersonUnderDocumentsAndSettings() {
        final FramesTree tree = FramesTree.XP;
        assertEquals("Documents and Settings/player/My Documents", tree.documents());
        assertEquals("Documents and Settings/All Users/Documents", tree.shared());
        assertTrue(tree.rootFiles().isEmpty());
    }

    @Test
    void modern_isTheTreeTheConstantsName() {
        final FramesTree tree = FramesTree.MODERN;
        assertEquals(SystemLayout.DESKTOP_DIR, tree.desktop());
        assertEquals(SystemLayout.DOCUMENTS_DIR, tree.documents());
        assertEquals(SystemLayout.DOWNLOADS_DIR, tree.downloads());
        assertEquals(SystemLayout.MUSIC_DIR, tree.music());
        assertEquals(SystemLayout.PICTURES_DIR, tree.pictures());
        assertEquals(SystemLayout.VIDEOS_DIR, tree.videos());
        assertEquals(SystemLayout.SCANS_DIR, tree.scans());
        assertEquals(SystemLayout.WALLETS_DIR, tree.wallets());
    }

    @Test
    void hasOlderProgramFiles_onlyOnSixtyFourBitEditions() {
        assertFalse(FramesTree.NINETY_FIVE.hasOlderProgramFiles());
        assertFalse(FramesTree.XP.hasOlderProgramFiles());
        assertTrue(FramesTree.MODERN.hasOlderProgramFiles());
    }

    @Test
    void directories_listEveryParentBeforeItsChildren() {
        for (final FramesTree tree : TREES) {
            final List<String> dirs = tree.directories();
            for (int i = 0; i < dirs.size(); i++) {
                final String dir = dirs.get(i);
                final int slash = dir.lastIndexOf('/');
                if (slash > 0) {
                    assertTrue(dirs.subList(0, i).contains(dir.substring(0, slash)), dir + " comes after its parent");
                }
            }
        }
    }

    @Test
    void everyPersonFolder_isLaidDownOnInstall() {
        for (final FramesTree tree : TREES) {
            for (final String folder : List.of(tree.desktop(), tree.documents(), tree.downloads(), tree.music(),
                    tree.pictures(), tree.videos(), tree.shared())) {
                assertTrue(tree.directories().contains(folder), folder + " is made when the system is installed");
            }
        }
    }
}
