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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Map;
import org.junit.jupiter.api.Test;

class IqlDeviceStatementTest {

    @Test
    void isDevice_takesTheStatementsOfTheBlocksForCreateAlone() {
        assertTrue(IqlDeviceStatement.isDevice("SET ROTATION 'North lift' READ"));
        assertTrue(IqlDeviceStatement.isDevice("set uplink 'Depot' keep 64"));
        assertTrue(IqlDeviceStatement.isDevice("UPDATE create_trains SET held = yes"));
        assertTrue(IqlDeviceStatement.isDevice("UPDATE create_schedule SET what = 'Smeltery'"));
        assertTrue(IqlDeviceStatement.isDevice("ORDER 64 'Copper Ingot' FROM CREATE"));
        assertFalse(IqlDeviceStatement.isDevice("SET REDSTONE 'Gate' IN"));
        assertFalse(IqlDeviceStatement.isDevice("UPDATE create_kinetics SET target_speed = 64"));
        assertFalse(IqlDeviceStatement.isDevice("QUERY create_trains"));
        assertFalse(IqlDeviceStatement.isDevice(null));
    }

    @Test
    void setRotation_readsDriveWithItsSpeedAndCapacity() {
        final IqlDeviceStatement.SetRotation drive = assertInstanceOf(IqlDeviceStatement.SetRotation.class,
                IqlDeviceStatement.parse("SET ROTATION 'North lift' DRIVE 64 2048"));
        assertEquals("North lift", drive.target());
        assertTrue(drive.drive());
        assertEquals(64, drive.rpm());
        assertEquals(2048L, drive.capacity());
    }

    @Test
    void setRotation_keepsTheCapacityWhenNoneIsGivenAndTurnsBackwards() {
        final IqlDeviceStatement.SetRotation drive = assertInstanceOf(IqlDeviceStatement.SetRotation.class,
                IqlDeviceStatement.parse("SET ROTATION 'North lift' DRIVE -32"));
        assertEquals(-32, drive.rpm());
        assertEquals(-1L, drive.capacity());
    }

    @Test
    void setRotation_readsRead() {
        final IqlDeviceStatement.SetRotation read = assertInstanceOf(IqlDeviceStatement.SetRotation.class,
                IqlDeviceStatement.parse("SET ROTATION 'North lift' READ"));
        assertFalse(read.drive());
    }

    @Test
    void setRotation_refusesASpeedPastWhatAShaftTurnsAtAndAMissingMode() {
        assertThrows(IqlError.class, () -> IqlDeviceStatement.parse("SET ROTATION 'North lift' DRIVE 257"));
        assertThrows(IqlError.class, () -> IqlDeviceStatement.parse("SET ROTATION 'North lift' DRIVE -300"));
        assertThrows(IqlError.class, () -> IqlDeviceStatement.parse("SET ROTATION 'North lift'"));
        assertThrows(IqlError.class, () -> IqlDeviceStatement.parse("SET ROTATION 'North lift' SPIN 64"));
        assertThrows(IqlError.class, () -> IqlDeviceStatement.parse("SET ROTATION 'North lift' DRIVE fast"));
        assertThrows(IqlError.class, () -> IqlDeviceStatement.parse("SET ROTATION 'North lift' READ now"));
    }

    @Test
    void updateTrains_holdsOrLetsGoOrSendsOnTheTrainsItsWhereKeeps() {
        final IqlDeviceStatement.UpdateTrains hold = assertInstanceOf(IqlDeviceStatement.UpdateTrains.class,
                IqlDeviceStatement.parse("UPDATE create_trains SET held = yes WHERE train = 'Ore Express'"));
        assertEquals(Boolean.TRUE, hold.held());
        assertNotNull(hold.where());
        assertTrue(hold.where().matches(Map.of("train", "Ore Express")::get));
        assertFalse(hold.where().matches(Map.of("train", "Coal Runner")::get));
        final IqlDeviceStatement.UpdateTrains release = assertInstanceOf(IqlDeviceStatement.UpdateTrains.class,
                IqlDeviceStatement.parse("UPDATE create_trains SET held = no"));
        assertEquals(Boolean.FALSE, release.held());
        assertNull(release.where());
        final IqlDeviceStatement.UpdateTrains send = assertInstanceOf(IqlDeviceStatement.UpdateTrains.class,
                IqlDeviceStatement.parse("UPDATE create_trains SET at_platform = no"));
        assertNull(send.held());
    }

    @Test
    void updateTrains_refusesAnythingButHoldingOrSending() {
        assertThrows(IqlError.class, () -> IqlDeviceStatement.parse("UPDATE create_trains SET held = maybe"));
        assertThrows(IqlError.class, () -> IqlDeviceStatement.parse("UPDATE create_trains SET destination = 'X'"));
        assertThrows(IqlError.class, () -> IqlDeviceStatement.parse("UPDATE create_trains"));
    }

    @Test
    void updateSchedule_pointsAJourneyAtAStation() {
        final IqlDeviceStatement.UpdateSchedule point = assertInstanceOf(IqlDeviceStatement.UpdateSchedule.class,
                IqlDeviceStatement.parse(
                        "UPDATE create_schedule SET what = 'Smeltery' WHERE train = 'Ore Express' AND entry = 2"));
        assertEquals("Smeltery", point.station());
        assertNotNull(point.where());
        assertTrue(point.where().matches(Map.of("train", "Ore Express", "entry", "2")::get));
        assertFalse(point.where().matches(Map.of("train", "Ore Express", "entry", "3")::get));
        assertThrows(IqlError.class, () -> IqlDeviceStatement.parse("UPDATE create_schedule SET kind = 'wait'"));
    }

    @Test
    void order_readsTheAmountTheItemAndTheUplink() {
        final IqlDeviceStatement.Order any = assertInstanceOf(IqlDeviceStatement.Order.class,
                IqlDeviceStatement.parse("ORDER 64 'Copper Ingot' FROM CREATE"));
        assertEquals(64L, any.amount());
        assertEquals("Copper Ingot", any.item());
        assertNull(any.via());
        final IqlDeviceStatement.Order via = assertInstanceOf(IqlDeviceStatement.Order.class,
                IqlDeviceStatement.parse("ORDER 16 'minecraft:copper_ingot' FROM CREATE VIA 'Depot uplink'"));
        assertEquals("Depot uplink", via.via());
    }

    @Test
    void order_refusesOneNotFromCreate() {
        assertThrows(IqlError.class, () -> IqlDeviceStatement.parse("ORDER 64 'Copper Ingot'"));
        assertThrows(IqlError.class, () -> IqlDeviceStatement.parse("ORDER 64 'Copper Ingot' FROM AE2"));
        assertThrows(IqlError.class, () -> IqlDeviceStatement.parse("ORDER many 'Copper Ingot' FROM CREATE"));
        assertThrows(IqlError.class,
                () -> IqlDeviceStatement.parse("ORDER 64 'Copper Ingot' FROM CREATE TO 'Depot uplink'"));
    }

    @Test
    void setUplink_readsEachSetting() {
        final IqlDeviceStatement.SetUplink keep = assertInstanceOf(IqlDeviceStatement.SetUplink.class,
                IqlDeviceStatement.parse("SET UPLINK 'Depot uplink' KEEP 64"));
        assertEquals("Depot uplink", keep.target());
        assertEquals(IqlDeviceStatement.SetUplink.Setting.KEEP, keep.setting());
        assertEquals(64L, keep.value());
        final IqlDeviceStatement.SetUplink refuse = assertInstanceOf(IqlDeviceStatement.SetUplink.class,
                IqlDeviceStatement.parse("SET UPLINK 'Depot uplink' ORDERS REFUSE"));
        assertEquals(IqlDeviceStatement.SetUplink.Setting.ORDERS, refuse.setting());
        assertEquals(0L, refuse.value());
        final IqlDeviceStatement.SetUplink crafts = assertInstanceOf(IqlDeviceStatement.SetUplink.class,
                IqlDeviceStatement.parse("SET UPLINK 'Depot uplink' CRAFTS OFF"));
        assertEquals(IqlDeviceStatement.SetUplink.Setting.CRAFTS, crafts.setting());
        assertEquals(0L, crafts.value());
    }

    @Test
    void setUplink_refusesASettingItHasNot() {
        assertThrows(IqlError.class, () -> IqlDeviceStatement.parse("SET UPLINK 'Depot uplink'"));
        assertThrows(IqlError.class, () -> IqlDeviceStatement.parse("SET UPLINK 'Depot uplink' COLOUR red"));
        assertThrows(IqlError.class, () -> IqlDeviceStatement.parse("SET UPLINK 'Depot uplink' ORDERS MAYBE"));
        assertThrows(IqlError.class, () -> IqlDeviceStatement.parse("SET UPLINK 'Depot uplink' KEEP lots"));
    }

    @Test
    void tryParse_givesTheDeviceStatementNotAnItemAction() {
        final IqlParseResult parsed = IqlParser.tryParse("ORDER 64 'Copper Ingot' FROM CREATE");
        assertTrue(parsed.ok() && parsed.isDevice());
        assertNull(parsed.operation());
        assertFalse(IqlParser.tryParse("SET ROTATION 'North lift' DRIVE 999").ok());
    }
}
