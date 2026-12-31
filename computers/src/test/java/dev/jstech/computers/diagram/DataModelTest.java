/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.diagram;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.diagram.DataModel.Column;
import dev.jstech.computers.diagram.DataModel.Table;
import dev.jstech.computers.program.iql.query.IqlType;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DataModelTest {

    private DataModel quarry;

    @BeforeEach
    void setUp() {
        this.quarry = new DataModel("quarry");
        this.quarry.add(new Table("orders", 146, 16, 1)).with(new Column("id", IqlType.INT).keyed(true),
                new Column("who", IqlType.TEXT).needed(true).from("people(who)"),
                new Column("state", IqlType.TEXT).needed(true).or("'still open'"));
        this.quarry.add(new Table("people", 12, 16, 0)).with(new Column("who", IqlType.TEXT).keyed(true),
                new Column("since", IqlType.INT));
        this.quarry.table("people").rows().add("'mira', 121");
    }

    @Test
    void read_takesBackWhatWasWritten() {
        final DataModel back = DataModel.read(this.quarry.write());
        assertNotNull(back);
        assertEquals(this.quarry.write(), back.write());
        assertEquals("'still open'", back.table("orders").column("state").fallback());
        assertEquals("people(who)", back.table("orders").column("who").references());
        assertEquals(146, back.table("orders").x());
    }

    @Test
    void read_isNullForAnyOtherFile() {
        assertNull(DataModel.read("QUERY * FROM items;"));
        assertNull(DataModel.read(""));
    }

    @Test
    void statements_makeWhatIsReferencedFirst() {
        final List<String> all = this.quarry.statements(null);
        assertEquals("CREATE DATABASE quarry;", all.getFirst());
        assertTrue(all.get(1).startsWith("CREATE TABLE quarry.people"), all.toString());
        assertEquals("INSERT INTO quarry.people VALUES ('mira', 121);", all.get(2));
        assertTrue(all.get(3).contains("who TEXT NOT NULL REFERENCES people(who)"), all.get(3));
        assertTrue(all.get(3).contains("state TEXT NOT NULL DEFAULT 'still open'"), all.get(3));
    }

    @Test
    void statements_addOnlyWhatTheServerLacks() {
        final DataModel there = new DataModel("quarry");
        there.add(new Table("people", 0, 0, 0)).with(new Column("who", IqlType.TEXT).keyed(true));
        there.add(new Table("orders", 0, 0, 0)).with(this.quarry.table("orders").columns().toArray(Column[]::new));
        assertEquals(List.of("ALTER TABLE quarry.people ADD since INT;"), this.quarry.statements(there));
    }

    @Test
    void statements_sayAKeyOfTwoColumnsOnce() {
        final DataModel model = new DataModel("shop");
        model.add(new Table("stock", 0, 0, 0)).with(new Column("shelf", IqlType.INT).keyed(true),
                new Column("item", IqlType.ITEM).keyed(true));
        final String made = model.statements(new DataModel("shop")).getFirst();
        assertTrue(made.contains("PRIMARY KEY (shelf, item)"), made);
        assertTrue(made.contains("shelf INT NOT NULL,"), made);
    }

    @Test
    void rename_isFollowedByWhatReferencesIt() {
        final Table people = this.quarry.table("people");
        this.quarry.rename(people, "crew");
        this.quarry.rename(people, 0, "name");
        assertEquals("crew(name)", this.quarry.table("orders").column("who").references());
    }

    @Test
    void remove_leavesNoReferenceToWhatIsGone() {
        this.quarry.remove(this.quarry.table("people"));
        assertEquals("", this.quarry.table("orders").column("who").references());
    }

    @Test
    void take_keepsWhereTablesStoodAndAddsTheRest() {
        final DataModel there = new DataModel("quarry");
        there.add(new Table("orders", 0, 0, 0)).with(new Column("id", IqlType.INT).keyed(true));
        there.add(new Table("plan", 0, 0, 0)).with(new Column("item", IqlType.ITEM).keyed(true));
        this.quarry.take(there);
        assertEquals(146, this.quarry.table("orders").x());
        assertEquals(1, this.quarry.table("orders").columns().size());
        assertNotNull(this.quarry.table("plan"));
    }
}
