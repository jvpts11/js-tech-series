/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.gui.layout;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class IsmsDatabaseLayoutTest {

    @Test
    void newDatabase_isCleanAtItsWorst() {
        final int most = IsmsDatabaseLayout.MOST_SERVERS;
        final int files = IsmsDatabaseLayout.MOST_FILES;
        assertTrue(IsmsDatabaseLayout.newDatabase(IsmsLayout.MIN_W, most, files).isClean(),
                () -> IsmsDatabaseLayout.newDatabase(IsmsLayout.MIN_W, most, files).overlaps().toString());
        assertTrue(IsmsDatabaseLayout.newDatabase(IsmsLayout.MIN_W, 1, 2).isClean(),
                () -> IsmsDatabaseLayout.newDatabase(IsmsLayout.MIN_W, 1, 2).overlaps().toString());
        assertTrue(IsmsDatabaseLayout.newDatabase(560, most + 6, files).isClean());
    }

    @Test
    void properties_isCleanAtItsWorst() {
        final int files = IsmsDatabaseLayout.MOST_FILES;
        assertTrue(IsmsDatabaseLayout.properties(IsmsLayout.MIN_W, files).isClean(),
                () -> IsmsDatabaseLayout.properties(IsmsLayout.MIN_W, files).overlaps().toString());
        assertTrue(IsmsDatabaseLayout.properties(IsmsLayout.MIN_W, 1).isClean());
        assertTrue(IsmsDatabaseLayout.properties(560, files + 3).isClean());
    }

    @Test
    void newDatabase_growsWithItsServersUpToItsMost() {
        assertTrue(IsmsDatabaseLayout.newDatabaseH(2, 2) > IsmsDatabaseLayout.newDatabaseH(1, 2));
        assertTrue(IsmsDatabaseLayout.newDatabaseH(IsmsDatabaseLayout.MOST_SERVERS + 5, 2)
                == IsmsDatabaseLayout.newDatabaseH(IsmsDatabaseLayout.MOST_SERVERS, 2));
    }
}
