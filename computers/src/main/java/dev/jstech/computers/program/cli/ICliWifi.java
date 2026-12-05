/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.wireless.WifiJoin;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * A computer's Wi-Fi card as its commands see it (computers/docs/design/wireless.md): what is in reach, joining a
 * network by its name, the radio, and the networks it remembers. Every member answers as a machine with no card does
 * until a computer says otherwise.
 */
public interface ICliWifi {

    /**
     * One Wi-Fi network in reach, as the commands list it.
     *
     * @param name      what it is called
     * @param secured   whether it asks for a password
     * @param signal    how strong its signal is here, in whole percent
     * @param known     whether the machine remembers it
     * @param connected whether the machine is on it now
     * @param bssid     its access point's hardware address
     * @param channel   the channel it is on
     */
    record Wifi(String name, boolean secured, int signal, boolean known, boolean connected, String bssid,
                int channel) {
    }

    /** Whether the machine has a Wi-Fi card. */
    default boolean wifiCard() {
        return false;
    }

    /** The Wi-Fi the card speaks, as iwconfig names it ("802.11g"); empty without a card. */
    default String wifiStandard() {
        return "";
    }

    /** Every Wi-Fi network in reach, the strongest first; none without a card or with the radio off. */
    default List<Wifi> wifiInReach() {
        return List.of();
    }

    /**
     * Joins the network called {@code name}, the strongest of that name in reach, with {@code password} (empty for an
     * open one or one remembered), remembering it so the machine joins it by itself from then on.
     */
    default WifiJoin joinWifi(final String name, final String password) {
        return WifiJoin.OUT_OF_REACH;
    }

    /** Joins the network called {@code name} with the WPA key {@code psk} a configuration holds for it. */
    default WifiJoin joinWifiByKey(final String name, final String psk) {
        return WifiJoin.OUT_OF_REACH;
    }

    /** Whether the card's radio is on. */
    default boolean wifiRadio() {
        return false;
    }

    /** Switches the card's radio on or off. */
    default void setWifiRadio(final boolean on) {
    }

    /** The network the machine is on now, or null. */
    @Nullable
    default Wifi wifiOn() {
        return null;
    }

    /** The names of the networks the machine remembers, the one picked last first. */
    default List<String> wifiRemembered() {
        return List.of();
    }
}
