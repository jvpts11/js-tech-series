/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import dev.jstech.computers.program.iql.IIqlCondition.Comparison;
import dev.jstech.computers.program.iql.IIqlCondition.Op;
import dev.jstech.computers.workshop.UpdateAction;
import dev.jstech.core.jstechseries.operation.OperationPriority;
import java.util.List;
import org.junit.jupiter.api.Test;

class IqlParserTest {

    @Test
    void parse_priorityClause_setsTheLevel() {
        final IqlOperation op = IqlParser.parse("SELECT 64 cobblestone PRIORITY HIGH");
        assertEquals(OperationPriority.HIGH, op.priority());
        assertTrue(op.hasPriority());
    }

    @Test
    void parse_priorityDefaultsToMedium() {
        final IqlOperation op = IqlParser.parse("SELECT 64 cobblestone");
        assertEquals(OperationPriority.MEDIUM, op.priority());
        assertFalse(op.hasPriority());
    }

    @Test
    void parse_priorityAcceptsEveryLevelKeyword() {
        assertEquals(OperationPriority.LOW, IqlParser.parse("CRAFT 4 stick PRIORITY low").priority());
        assertEquals(OperationPriority.MEDIUM_LOW,
                IqlParser.parse("MOVE 10 iron_ingot FROM A TO B PRIORITY medium_low").priority());
        assertEquals(OperationPriority.MEDIUM, IqlParser.parse("INSERT 1 stone PRIORITY normal").priority());
        assertEquals(OperationPriority.MEDIUM_HIGH,
                IqlParser.parse("DELETE 1 stone TO Trash PRIORITY MEDIUM_HIGH").priority());
    }

    @Test
    void parse_priorityMixesWithTheOtherClauses() {
        final IqlOperation op = IqlParser.parse("DELETE 5 stone TO Trash WHERE qty > 3 PRIORITY LOW LIMIT 2");
        assertEquals(OperationPriority.LOW, op.priority());
        assertEquals("Trash", op.to());
        assertTrue(op.hasWhere());
        assertEquals(2, op.limit());
    }

    @Test
    void parse_priorityRejectsAnUnknownLevel() {
        final IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> IqlParser.parse("SELECT 1 stone PRIORITY urgent"));
        assertTrue(error.getMessage().contains("unknown priority level"));
    }

    @Test
    void parse_priorityNeedsALevel() {
        assertThrows(IllegalArgumentException.class, () -> IqlParser.parse("SELECT 1 stone PRIORITY"));
    }

    @Test
    void parse_priorityIsNotValidOnARead() {
        assertThrows(IllegalArgumentException.class, () -> IqlParser.parse("QUERY items PRIORITY HIGH"));
    }

    @Test
    void action_carriesTheDefaultPriority() {
        assertEquals(OperationPriority.MEDIUM, IqlOperation.action(IqlVerb.SELECT, 1L, "stone").priority());
    }

    @Test
    void parse_simpleSelect() {
        final IqlOperation op = IqlParser.parse("SELECT 1000 cobblestone");
        assertEquals(IqlVerb.SELECT, op.verb());
        assertEquals(1000L, op.quantity());
        assertEquals("cobblestone", op.item());
    }

    @Test
    void parse_allQuantity() {
        final IqlOperation op = IqlParser.parse("SELECT ALL diamond");
        assertEquals(IqlOperation.ALL, op.quantity());
        assertEquals("diamond", op.item());
    }

    @Test
    void parse_quantityIsOptional() {
        final IqlOperation op = IqlParser.parse("SELECT cobblestone");
        assertEquals(IqlOperation.NONE, op.quantity());
        assertEquals("cobblestone", op.item());
    }

    @Test
    void parse_verbIsCaseInsensitive() {
        assertEquals(IqlVerb.INSERT, IqlParser.parse("insert 64 iron").verb());
    }

    @Test
    void parse_emptyStatementThrows() {
        assertThrows(IllegalArgumentException.class, () -> IqlParser.parse(""));
        assertThrows(IllegalArgumentException.class, () -> IqlParser.parse("   "));
    }

    @Test
    void parse_unknownVerbThrows() {
        final IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> IqlParser.parse("frobnicate 1 stone"));
        assertTrue(e.getMessage().contains("unknown verb"));
    }

    @Test
    void parse_percentageQuantityIsRejectedForNow() {
        final IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> IqlParser.parse("SELECT 50% diamond"));
        assertTrue(e.getMessage().contains("percentage"));
    }

    @Test
    void parse_moveCarriesFromAndTo() {
        final IqlOperation op = IqlParser.parse("MOVE 500 redstone FROM ServerA TO ServerB");
        assertEquals(IqlVerb.MOVE, op.verb());
        assertEquals("ServerA", op.from());
        assertEquals("ServerB", op.to());
    }

    @Test
    void parse_deleteExportsToDestination() {
        assertEquals("Furnace", IqlParser.parse("DELETE 64 iron TO Furnace").to());
    }

    @Test
    void parse_quotedNamesAfterFromAndToKeepTheirSpaces() {
        assertEquals("exporter one", IqlParser.parse("DELETE 64 minecraft:diorite TO 'exporter one'").to());
        assertEquals("extern_1", IqlParser.parse("DELETE 64 diorite TO \"extern_1\"").to());
        final IqlOperation move = IqlParser.parse("MOVE 8 iron_ingot FROM 'Ore Store' TO 'Smelter Line'");
        assertEquals("Ore Store", move.from());
        assertEquals("Smelter Line", move.to());
        assertEquals("Cobble Farm", IqlParser.parse("INSERT 64 cobblestone FROM 'Cobble Farm'").from());
        assertEquals("Raw Store", IqlParser.parse("UPDATE 8 raw_gold FROM 'Raw Store' SET SMELT").from());
        assertEquals("Raw Store", IqlParser.parse("UPDATE 8 raw_gold SET SMELT FROM 'Raw Store'").from());
    }

    @Test
    void parse_insertFromInventoryTakesWhatThePlayerCarries() {
        final IqlOperation named = IqlParser.parse("INSERT 32 \"Piston\" FROM INVENTORY");
        assertTrue(named.fromInventory());
        assertEquals("Piston", named.item());
        assertEquals(32L, named.quantity());
        assertEquals("", named.from());
        final IqlOperation all = IqlParser.parse("insert * from inventory where item like 'ore'");
        assertTrue(all.fromInventory() && all.isAnyItem() && all.hasWhere());
        // A bus named so is written in quotes, and is a bus.
        final IqlOperation bus = IqlParser.parse("INSERT 8 dirt FROM 'inventory'");
        assertEquals("inventory", bus.from());
        assertFalse(bus.fromInventory());
    }

    @Test
    void parse_onlyInsertTakesFromInventory() {
        assertThrows(IllegalArgumentException.class, () -> IqlParser.parse("SELECT 3 dirt FROM INVENTORY"));
        assertThrows(IllegalArgumentException.class, () -> IqlParser.parse("MOVE * FROM INVENTORY TO 'Store'"));
        assertThrows(IllegalArgumentException.class, () -> IqlParser.parse("UPDATE 1 sword FROM INVENTORY SET REPAIR"));
    }

    @Test
    void parse_moveToInventoryHandsWhatThisComputerHolds() {
        final IqlOperation named = IqlParser.parse("MOVE 32 \"Oak Planks\" TO INVENTORY");
        assertTrue(named.toInventory());
        assertEquals("Oak Planks", named.item());
        assertEquals(32L, named.quantity());
        assertEquals("", named.from());
        assertEquals("", named.to());
        final IqlOperation all = IqlParser.parse("move * to inventory where qty > 10");
        assertTrue(all.toInventory() && all.isAnyItem() && all.hasWhere());
        final IqlOperation bus = IqlParser.parse("MOVE 8 dirt FROM ServerA TO 'inventory'");
        assertEquals("inventory", bus.to());
        assertFalse(bus.toInventory());
    }

    @Test
    void parse_onlyMoveFromThisComputerHandsToInventory() {
        // Nothing goes from the network straight to the player: a SELECT brings it to the computer first.
        assertThrows(IllegalArgumentException.class, () -> IqlParser.parse("MOVE 8 dirt FROM ServerA TO INVENTORY"));
        assertThrows(IllegalArgumentException.class, () -> IqlParser.parse("DELETE 32 oak_planks TO INVENTORY"));
        assertThrows(IllegalArgumentException.class, () -> IqlParser.parse("UPDATE 1 sword SET REPAIR TO INVENTORY"));
    }

    @Test
    void parse_everyVerbTakesTheNameTheGameShows() {
        assertEquals("Oak Planks", IqlParser.parse("SELECT 32 \"Oak Planks\"").item());
        assertEquals("Piston", IqlParser.parse("CRAFT 8 'Piston'").item());
        assertEquals("Oak Log", IqlParser.parse("DELETE 4 \"Oak Log\" TO Chest").item());
        assertEquals("Iron Ingot", IqlParser.parse("LOCK 5 \"Iron Ingot\"").item());
        assertEquals("Iron Sword", IqlParser.parse("UPDATE 1 \"Iron Sword\" SET REPAIR").item());
        // A pattern's name still comes after PATTERN, and empty quotes name nothing.
        assertEquals("Logs to planks", IqlParser.parse("CRAFT 4 PATTERN 'Logs to planks'").pattern());
        assertThrows(IllegalArgumentException.class, () -> IqlParser.parse("SELECT 3 \"  \""));
    }

    @Test
    void parse_cancelTakesAnIdOrEveryOperationAWhereKeeps() {
        final IqlOperation one = IqlParser.parse("CANCEL 3f2a9c1b");
        assertEquals(IqlVerb.CANCEL, one.verb());
        assertEquals("3f2a9c1b", one.item());
        assertEquals("12345678", IqlParser.parse("cancel 12345678").item());
        final IqlOperation some = IqlParser.parse("CANCEL * WHERE state = waiting AND item = piston LIMIT 2");
        assertTrue(some.isAnyItem() && some.hasWhere());
        assertEquals(2, some.limit());
        assertThrows(IllegalArgumentException.class, () -> IqlParser.parse("CANCEL"));
        assertThrows(IllegalArgumentException.class, () -> IqlParser.parse("CANCEL * TO Chest"));
        assertThrows(IllegalArgumentException.class, () -> IqlParser.parse("CANCEL ' '"));
        // One id is one Operation: a WHERE or a LIMIT is the wildcard's.
        assertThrows(IllegalArgumentException.class, () -> IqlParser.parse("CANCEL 3f2a9c1b WHERE item = piston"));
        assertThrows(IllegalArgumentException.class, () -> IqlParser.parse("CANCEL 3f2a9c1b LIMIT 1"));
    }

    @Test
    void parse_emptyQuotesNameNoPlace() {
        assertThrows(IllegalArgumentException.class, () -> IqlParser.parse("DELETE 64 diorite TO ''"));
        assertThrows(IllegalArgumentException.class, () -> IqlParser.parse("INSERT 64 diorite FROM '  '"));
    }

    @Test
    void parse_insertImportsFromExternalSource() {
        final IqlOperation op = IqlParser.parse("INSERT 64 cobblestone FROM CobblestoneFarm");
        assertEquals("CobblestoneFarm", op.from());
        assertTrue(op.hasFrom());
    }

    @Test
    void parse_fiveFlowViolationsThrow() {
        // DELETE (export) needs a TO; MOVE (internal) needs both ends; SELECT pulls here, so no TO.
        assertThrows(IllegalArgumentException.class, () -> IqlParser.parse("DELETE 64 iron"));
        assertThrows(IllegalArgumentException.class, () -> IqlParser.parse("MOVE 500 redstone FROM ServerA"));
        assertThrows(IllegalArgumentException.class, () -> IqlParser.parse("SELECT 1000 cobblestone TO ServerA"));
    }

    @Test
    void parse_whereFilterAttachesToTheItems() {
        final IqlOperation op = IqlParser.parse("MOVE diamond_pickaxe FROM A TO B WHERE enchant = mending");
        assertTrue(op.hasWhere());
        final Comparison where = assertInstanceOf(Comparison.class, op.where());
        assertEquals("enchant", where.field());
        assertEquals(Op.EQ, where.op());
        assertEquals("mending", where.value());
    }

    @Test
    void parse_ifGuardIsSeparateFromWhere() {
        // The five-flow example: import cobblestone from a farm only while stock is empty.
        final IqlOperation op = IqlParser.parse("INSERT cobblestone FROM CobblestoneFarm IF qty(cobblestone) < 1");
        assertEquals("CobblestoneFarm", op.from());
        assertTrue(op.hasGuard());
        assertFalse(op.hasWhere());
        final Comparison guard = assertInstanceOf(Comparison.class, op.guard());
        assertEquals("qty(cobblestone)", guard.field());
        assertEquals(Op.LT, guard.op());
    }

    @Test
    void parse_orderByAndLimit() {
        final IqlOperation op = IqlParser.parse("QUERY items ORDER BY qty DESC LIMIT 10");
        assertEquals("qty", op.orderBy());
        assertTrue(op.orderByDescending());
        assertEquals(10, op.limit());
        assertTrue(op.hasLimit());
    }

    @Test
    void parse_orderByDefaultsToAscending() {
        final IqlOperation op = IqlParser.parse("QUERY items ORDER BY qty");
        assertEquals("qty", op.orderBy());
        assertFalse(op.orderByDescending());
    }

    @Test
    void parse_queryNamesAnObject() {
        final IqlOperation op = IqlParser.parse("QUERY servers");
        assertEquals(IqlVerb.QUERY, op.verb());
        assertEquals("servers", op.item());
        assertEquals(IqlOperation.NONE, op.quantity());
    }

    @Test
    void parse_showIsAnAliasOfQuery() {
        final IqlOperation op = IqlParser.parse("SHOW items WHERE name contains \"rare\"");
        assertEquals(IqlVerb.QUERY, op.verb());
        assertEquals("items", op.item());
        assertTrue(op.hasWhere());
    }

    @Test
    void parse_readRejectsFlowClauses() {
        assertThrows(IllegalArgumentException.class, () -> IqlParser.parse("QUERY items FROM ServerA"));
        assertThrows(IllegalArgumentException.class, () -> IqlParser.parse("QUERY items TO ServerA"));
        assertThrows(IllegalArgumentException.class, () -> IqlParser.parse("QUERY items IF qty(x) < 1"));
    }

    @Test
    void parse_maintenanceTakesOptionalObject() {
        assertEquals(IqlVerb.ANALYZE, IqlParser.parse("ANALYZE").verb());
        assertEquals("items", IqlParser.parse("VACUUM items").item());
        assertEquals(IqlVerb.REINDEX, IqlParser.parse("REINDEX").verb());
    }

    @Test
    void parse_lockReservesAnItem() {
        final IqlOperation op = IqlParser.parse("LOCK 64 iron_ingot FROM ServerA");
        assertEquals(IqlVerb.LOCK, op.verb());
        assertEquals(64L, op.quantity());
        assertEquals("ServerA", op.from());
    }

    @Test
    void parse_dropDestroysWithoutDestination() {
        final IqlOperation op = IqlParser.parse("DROP 64 dirt");
        assertEquals(IqlVerb.DROP, op.verb());
        assertFalse(op.hasTo());
    }

    @Test
    void parse_trailingGarbageThrows() {
        assertThrows(IllegalArgumentException.class, () -> IqlParser.parse("SELECT 64 iron nonsense"));
    }

    @Test
    void tryParse_succeedsWithoutThrowing() {
        final IqlParseResult result = IqlParser.tryParse("SELECT 1000 cobblestone");
        assertTrue(result.ok());
        assertEquals(IqlVerb.SELECT, result.operation().verb());
    }

    @Test
    void tryParse_reportsErrorMessageInsteadOfThrowing() {
        final IqlParseResult result = IqlParser.tryParse("DELETE 64 iron");
        assertFalse(result.ok());
        assertTrue(result.error().english().contains("TO"));
    }

    @Test
    void tryParse_pointsAtTheOffendingToken() {
        // tokens: [SELECT, 64, iron, nonsense] -> the stray word is index 3.
        final IqlParseResult result = IqlParser.tryParse("SELECT 64 iron nonsense");
        assertFalse(result.ok());
        assertEquals(3, result.position());
    }

    @Test
    void tryParse_emptyStatementHasNoPosition() {
        final IqlParseResult result = IqlParser.tryParse("   ");
        assertFalse(result.ok());
        assertEquals(IqlParseResult.NO_POSITION, result.position());
    }

    @Test
    void parse_anyItemWildcard_isAnItem() {
        // '*' is the "any item" wildcard, parsed as the item (quantity stays unspecified).
        final IqlOperation op = IqlParser.parse("SELECT * FROM ServerA");
        assertEquals(IqlVerb.SELECT, op.verb());
        assertEquals(IqlOperation.ANY_ITEM, op.item());
        assertTrue(op.isAnyItem());
        assertEquals("ServerA", op.from());
    }

    @Test
    void parse_updateSmelt_readsTheQuantityTheItemAndTheAction() {
        final IqlOperation op = IqlParser.parse("UPDATE 64 raw_iron SET SMELT");
        assertEquals(IqlVerb.UPDATE, op.verb());
        assertEquals(64L, op.quantity());
        assertEquals("raw_iron", op.item());
        assertTrue(op.hasUpdate());
        assertEquals(UpdateAction.SMELT, op.update().action());
        assertFalse(op.update().hasWith());
    }

    @Test
    void parse_updateEnchant_readsTheOffer() {
        final IqlOperation op = IqlParser.parse("update diamond_sword set enchant offer 3");
        assertEquals(UpdateAction.ENCHANT, op.update().action());
        assertEquals(3, op.update().offer());
        assertTrue(op.update().hasOffer());
        assertEquals(IqlOperation.NONE, op.quantity());
    }

    @Test
    void parse_updateEnchantWithoutOffer_namesNoOffer() {
        final IqlOperation op = IqlParser.parse("UPDATE diamond_sword SET ENCHANT");
        assertEquals(IqlUpdate.NO_OFFER, op.update().offer());
        assertFalse(op.update().hasOffer());
    }

    @Test
    void parse_updateOfferOutOfRange_isRefused() {
        final IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> IqlParser.parse("UPDATE diamond_sword SET ENCHANT OFFER 4"));
        assertTrue(error.getMessage().contains("an offer is 1, 2 or 3"));
    }

    @Test
    void parse_updateRepair_keepsTheWhereThatPicksTheVariant() {
        final IqlOperation op = IqlParser.parse("UPDATE diamond_pickaxe SET REPAIR WHERE damaged = true");
        assertEquals(UpdateAction.REPAIR, op.update().action());
        assertTrue(op.hasWhere());
        assertFalse(op.update().hasWith());
    }

    @Test
    void parse_updateRepairWith_readsTheMaterial() {
        final IqlOperation op = IqlParser.parse("UPDATE diamond_pickaxe SET REPAIR WITH diamond PRIORITY HIGH");
        assertEquals("diamond", op.update().with());
        assertEquals(OperationPriority.HIGH, op.priority());
    }

    @Test
    void parse_updateCombine_needsWith() {
        assertEquals("enchanted_book",
                IqlParser.parse("UPDATE iron_sword SET COMBINE WITH enchanted_book").update().with());
        final IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> IqlParser.parse("UPDATE iron_sword SET COMBINE"));
        assertTrue(error.getMessage().contains("COMBINE needs WITH"));
    }

    @Test
    void parse_updateWithOnAnActionThatTakesNone_isRefused() {
        final IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> IqlParser.parse("UPDATE raw_iron SET SMELT WITH coal"));
        assertTrue(error.getMessage().contains("SMELT takes no WITH"));
    }

    @Test
    void parse_updateName_readsTheQuotedName() {
        final IqlOperation op = IqlParser.parse("UPDATE diamond_sword SET NAME 'Old Faithful'");
        assertEquals(UpdateAction.NAME, op.update().action());
        assertEquals("Old Faithful", op.update().name());
    }

    @Test
    void parse_updateNameTooLong_isRefused() {
        final String name = "x".repeat(IqlUpdate.MAX_NAME + 1);
        final IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> IqlParser.parse("UPDATE diamond_sword SET NAME '" + name + "'"));
        assertTrue(error.getMessage().contains("at most 50 characters"));
    }

    @Test
    void parse_updateFrom_isReadBeforeOrAfterTheSet() {
        assertEquals("StorageA", IqlParser.parse("UPDATE 8 raw_gold FROM StorageA SET SMELT").from());
        assertEquals("StorageA", IqlParser.parse("UPDATE 8 raw_gold SET SMELT FROM StorageA").from());
        assertThrows(IllegalArgumentException.class,
                () -> IqlParser.parse("UPDATE 8 raw_gold FROM A SET SMELT FROM B"));
    }

    @Test
    void parse_updateWithoutSet_isRefused() {
        final IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> IqlParser.parse("UPDATE 64 raw_iron WHERE qty > 1"));
        assertTrue(error.getMessage().contains("UPDATE needs SET"));
    }

    @Test
    void parse_updateUnknownAction_isRefused() {
        final IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> IqlParser.parse("UPDATE oak_log SET CRAFT"));
        assertTrue(error.getMessage().contains("unknown action: CRAFT"));
    }

    @Test
    void parse_updateTo_isRefused() {
        assertThrows(IllegalArgumentException.class, () -> IqlParser.parse("UPDATE raw_iron SET SMELT TO B"));
    }

    @Test
    void parse_moveAllItemsBetweenServers() {
        // "bring everything from A to B": MOVE * FROM A TO B.
        final IqlOperation op = IqlParser.parse("MOVE * FROM ServerA TO ServerB");
        assertEquals(IqlVerb.MOVE, op.verb());
        assertTrue(op.isAnyItem());
        assertEquals("ServerA", op.from());
        assertEquals("ServerB", op.to());
    }

    @Test
    void parse_refusesANegativeQuantityInsteadOfReadingItAsAll() {
        assertThrows(IllegalArgumentException.class, () -> IqlParser.parse("DELETE -1 cobblestone"));
        assertThrows(IllegalArgumentException.class, () -> IqlParser.parse("DELETE -5 cobblestone"));
    }

    @Test
    void parse_refusesToMoveNoneOfAnItemInsteadOfReadingItAsAll() {
        for (final String statement : List.of("SELECT 0 stone", "INSERT 0 stone", "DELETE 0 stone TO Trash",
                "CRAFT 0 torch", "SEND 0 stone TO NETWORK 'Base B'", "RECEIVE 0 stone FROM NETWORK 'Base B'")) {
            assertThrows(IllegalArgumentException.class, () -> IqlParser.parse(statement), statement);
        }
        assertEquals(IqlOperation.NONE, IqlParser.parse("LOCK 0 stone").quantity());
    }

    @Test
    void parse_refusesAClauseSaidTwice() {
        assertThrows(IllegalArgumentException.class,
                () -> IqlParser.parse("SELECT 5 stone WHERE qty > 3 WHERE qty > 100"));
        assertThrows(IllegalArgumentException.class,
                () -> IqlParser.parse("DELETE 5 stone TO Trash IF qty > 9 IF qty > 0"));
        assertThrows(IllegalArgumentException.class, () -> IqlParser.parse("SELECT 5 stone LIMIT 2 LIMIT 3"));
    }

    @Test
    void parse_refusesALimitOfNoRows() {
        assertThrows(IllegalArgumentException.class, () -> IqlParser.parse("QUERY items LIMIT 0"));
        assertEquals(1, IqlParser.parse("QUERY items LIMIT 1").limit());
    }

    @Test
    void parse_craftByPattern_namesThePatternAndNoItem() {
        final IqlOperation op = IqlParser.parse("CRAFT 2 PATTERN 'rk_firmware_server' PRIORITY HIGH");
        assertEquals(IqlVerb.CRAFT, op.verb());
        assertEquals(2L, op.quantity());
        assertTrue(op.byPattern());
        assertEquals("rk_firmware_server", op.pattern());
        assertEquals("", op.item());
        assertEquals(OperationPriority.HIGH, op.priority());
    }

    @Test
    void parse_craftOfAnItem_namesNoPattern() {
        final IqlOperation op = IqlParser.parse("CRAFT 4 stick");
        assertFalse(op.byPattern());
        assertEquals("stick", op.item());
    }

    @Test
    void parse_craftByPattern_wantsTheNameInQuotes() {
        final IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> IqlParser.parse("CRAFT 2 PATTERN rk_firmware_server"));
        assertTrue(error.getMessage().contains("PATTERN"), error.getMessage());
    }

    @Test
    void parse_patternIsOnlyACraftsWord_elsewhereItIsAnItem() {
        final IqlOperation op = IqlParser.parse("SELECT 1 pattern");
        assertFalse(op.byPattern());
        assertEquals("pattern", op.item());
    }

    @Test
    void parse_lockReadsItsNameTimeAndMemory() {
        final IqlOptions options = IqlParser.parse("LOCK 256 iron_ingot IN MEMORY ON 'srv-02' AS 'export' FOR 30m "
                + "FOR NETWORK 'Base A'").options();
        assertEquals("export", options.lockName());
        assertEquals(36_000L, options.lockTicks());
        assertTrue(options.inMemory());
        assertEquals("srv-02", options.memoryOn());
        assertEquals("Base A", options.forNetwork());
    }

    @Test
    void parse_lockWordsAreRefusedOnOtherVerbs() {
        assertThrows(IllegalArgumentException.class, () -> IqlParser.parse("SELECT 64 iron_ingot AS 'x'"));
        assertThrows(IllegalArgumentException.class, () -> IqlParser.parse("CRAFT 4 stick IN MEMORY"));
        assertThrows(IllegalArgumentException.class, () -> IqlParser.parse("LOCK 4 stick FOR NETWORK 'B'"));
    }

    @Test
    void parse_heldItemsAndUsingLockAreRead() {
        assertEquals(IqlOptions.Held.NOWAIT, IqlParser.parse("CRAFT 16 piston NOWAIT").options().held());
        assertEquals(IqlOptions.Held.SKIP_LOCKED,
                IqlParser.parse("SELECT 64 iron_ingot SKIP LOCKED").options().held());
        assertEquals(6000L, IqlParser.parse("SELECT 64 iron_ingot WAIT 5m").options().waitTicks());
        assertEquals("rocket", IqlParser.parse("CRAFT 1 rocket USING LOCK 'rocket'").options().usingLock());
    }

    @Test
    void parse_skipLockedIsRefusedOnWhatTakesAllOrNothing() {
        assertThrows(IllegalArgumentException.class, () -> IqlParser.parse("CRAFT 4 stick SKIP LOCKED"));
        assertThrows(IllegalArgumentException.class,
                () -> IqlParser.parse("RECEIVE 4 stick FROM NETWORK 'B' SKIP LOCKED"));
    }

    @Test
    void parse_sendAndReceiveReadTheirPlaces() {
        final IqlOperation send = IqlParser.parse("SEND 64 iron_ingot TO NETWORK 'Base B'");
        assertEquals(IqlVerb.SEND, send.verb());
        assertEquals(IqlPlace.Kind.NETWORK, send.options().place().kind());
        assertEquals("Base B", send.options().place().name());
        final IqlOperation any = IqlParser.parse("RECEIVE 64 coal FROM ANY NETWORK");
        assertEquals(IqlPlace.Kind.ANY_NETWORK, any.options().place().kind());
        assertThrows(IllegalArgumentException.class, () -> IqlParser.parse("SEND 64 coal"));
        assertThrows(IllegalArgumentException.class, () -> IqlParser.parse("RECEIVE 64 coal"));
    }

    @Test
    void parse_sendToCreateReadsTheUplinkAndTheAddressInEitherOrder() {
        final IqlPlace place = IqlParser.parse("SEND 64 iron_ingot TO CREATE ADDRESS 'Smeltery' VIA 'Depot uplink'")
                .options().place();
        assertEquals(IqlPlace.Kind.CREATE, place.kind());
        assertEquals("Depot uplink", place.via());
        assertEquals("Smeltery", place.address());
    }

    @Test
    void parse_addressIsRefusedOffASendToCreate() {
        assertThrows(IllegalArgumentException.class, () -> IqlParser.parse("SEND 64 coal TO RS ADDRESS 'x'"));
        assertThrows(IllegalArgumentException.class,
                () -> IqlParser.parse("RECEIVE 64 coal FROM CREATE ADDRESS 'x'"));
    }

    @Test
    void parse_craftAndQueryOnAFederatedNetwork() {
        assertEquals("Base B", IqlParser.parse("CRAFT 64 torch ON NETWORK 'Base B'").options().place().name());
        assertEquals(IqlPlace.Kind.AE2, IqlParser.parse("QUERY items ON AE2").options().place().kind());
    }

    @Test
    void tryParse_readsTheRequestsWordedTheirOwnWay() {
        assertInstanceOf(IqlLifecycle.class, IqlParser.tryParse("PAUSE OPERATION 3f2a").request());
        assertInstanceOf(IqlMigrate.class, IqlParser.tryParse("MIGRATE HOT 50 TO TIER nvme").request());
        assertInstanceOf(IqlScrub.class, IqlParser.tryParse("SCRUB").request());
        assertInstanceOf(IqlRestore.class, IqlParser.tryParse("RESTORE BACKUP 'nightly'").request());
        assertInstanceOf(IqlExport.class, IqlParser.tryParse("EXPORT LOG OPERATIONS TO 'ops.txt'").request());
        assertInstanceOf(IqlCheckCraft.class, IqlParser.tryParse("CHECK CRAFT 64 torch").request());
        assertInstanceOf(IqlComposed.class, IqlParser.tryParse("LOCK FETCH CRAFT 64 torch").request());
    }

    @Test
    void tryParse_aPlainLockIsAnOperationNotAComposedOne() {
        final IqlParseResult parsed = IqlParser.tryParse("LOCK 64 iron_ingot AS 'rocket'");
        assertTrue(parsed.ok());
        assertFalse(parsed.isRequest());
        assertEquals(IqlVerb.LOCK, parsed.operation().verb());
    }

    @Test
    void parse_anItemByTheNameShownTakesSingleOrDoubleQuotes() {
        assertEquals("Oak Planks", IqlParser.parse("SELECT 32 'Oak Planks'").item());
        assertEquals("Oak Planks", IqlParser.parse("COUNT 'Oak Planks'").item());
        assertEquals("Oak Planks", IqlParser.parse("SELECT 32 \"Oak Planks\"").item());
        assertEquals("jsc:ai_slop", IqlParser.parse("DELETE 3 'AI Slop'").item());
    }

    @Test
    void parse_deleteOfAiSlopNeedsNoDestinationAndReadsTheBareNameAsTheComputersOwn() {
        final IqlOperation op = IqlParser.parse("DELETE 3 ai_slop");
        assertEquals("jsc:ai_slop", op.item());
        assertEquals("jsc:ai_slop", IqlParser.parse("DELETE 3 jsc:ai_slop").item());
        assertThrows(IllegalArgumentException.class, () -> IqlParser.parse("DELETE 3 cobblestone"));
    }
}
