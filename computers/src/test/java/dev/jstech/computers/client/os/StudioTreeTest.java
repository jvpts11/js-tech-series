/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.client.os.StudioTree.Fold;
import dev.jstech.computers.client.os.StudioTree.Kind;
import dev.jstech.computers.client.os.StudioTree.Row;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import org.junit.jupiter.api.Test;

/** The rows of Virtual Studio's Solution Explorer: files in their folders, branches shut, and what a search leaves. */
class StudioTreeTest {

    private static final Predicate<String> ALL_OPEN = folder -> true;

    @Test
    void files_standInTheirFoldersFoldersFirstEachByName() {
        final StudioTree tree = tree("");
        tree.files(1, "Plant", files("Zinc.sgs", "src/pumps/Pump.sgs", "app.sgs", "src/Main.sgs"),
                path -> "C:/Plant/" + path, ALL_OPEN);
        assertEquals(List.of("0 Plant", "1 src", "2 pumps", "3 Pump.sgs", "2 Main.sgs", "1 app.sgs", "1 Zinc.sgs"),
                shown(tree));
    }

    @Test
    void files_keepThePathOnTheDiskOfFoldersAndFiles() {
        final StudioTree tree = tree("");
        tree.files(1, "Plant", files("src/pumps/Pump.sgs"), path -> "C:/Plant/" + path, ALL_OPEN);
        assertEquals(List.of("C:/Plant/src", "C:/Plant/src/pumps", "C:/Plant/src/pumps/Pump.sgs"),
                tree.rows().stream().skip(1).map(Row::path).toList());
        assertEquals(List.of(Kind.FOLDER, Kind.FOLDER, Kind.SOURCE),
                tree.rows().stream().skip(1).map(Row::kind).toList());
    }

    @Test
    void files_ofAShutFolderAreNotListed() {
        final StudioTree tree = tree("");
        tree.files(1, "Plant", files("bin/Debug/Plant.exe", "src/Main.sgs"), path -> path,
                folder -> !folder.equals("bin"));
        assertEquals(List.of("0 Plant", "1 bin", "1 src", "2 Main.sgs"), shown(tree));
        assertEquals(Fold.SHUT, tree.rows().get(1).fold());
        assertEquals(Fold.OPEN, tree.rows().get(2).fold());
        assertEquals(Fold.NONE, tree.rows().get(3).fold());
    }

    @Test
    void branch_answersWhetherWhatHangsFromItIsAdded() {
        assertFalse(tree("").branch(1, "Dependencies", Kind.DEPENDENCIES, "Plant", "", false, false));
        assertTrue(tree("").branch(1, "Dependencies", Kind.DEPENDENCIES, "Plant", "", true, false));
        assertTrue(tree("sigma").branch(1, "Dependencies", Kind.DEPENDENCIES, "Plant", "", false, false),
                "a search looks into a shut branch");
    }

    @Test
    void rows_leaveWhatIsFoundWithWhatItHangsFrom() {
        final StudioTree tree = tree("  PUMP ");
        tree.files(1, "Plant", files("bin/Plant.exe", "src/pumps/Rotor.sgs", "src/old/Pump.sgs", "Main.sgs"),
                path -> path, folder -> false);
        assertEquals(List.of("0 Plant", "1 src", "2 old", "3 Pump.sgs", "2 pumps"), shown(tree));
    }

    @Test
    void rows_areNoneWhenNothingIsFound() {
        final StudioTree tree = tree("nothing");
        tree.files(1, "Plant", files("Main.sgs"), path -> path, ALL_OPEN);
        assertTrue(tree.rows().isEmpty());
    }

    private static StudioTree tree(final String query) {
        final StudioTree tree = new StudioTree(query);
        tree.branch(0, "Plant", Kind.SOLUTION, "", "", true, false);
        return tree;
    }

    private static Map<String, Kind> files(final String... names) {
        final Map<String, Kind> files = new LinkedHashMap<>();
        for (final String name : names) {
            files.put(name, Kind.SOURCE);
        }
        return files;
    }

    private static List<String> shown(final StudioTree tree) {
        return tree.rows().stream().map(row -> row.depth() + " " + row.label()).toList();
    }
}
