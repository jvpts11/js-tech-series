/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import java.util.ArrayList;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * wpa_supplicant's configuration as a Unix machine keeps it in {@code /etc/wpa_supplicant.conf}
 * (computers/docs/design/wireless.md): a {@code network={ ... }} block for each Wi-Fi network, its {@code ssid}, its
 * key as {@code psk} (64 hexadecimal digits, or the passphrase itself in quotes) or {@code key_mgmt=NONE} for an open
 * one. wpa_passphrase writes the blocks; wpa_supplicant, or FreeBSD's netif, reads them back to join.
 */
public final class WpaConf {

    /** The file both systems keep it in. */
    public static final String PATH = "/etc/wpa_supplicant.conf";

    private WpaConf() {
    }

    /**
     * One network the file names.
     *
     * @param ssid       its name
     * @param psk        its key as 64 hexadecimal digits, or null
     * @param passphrase its passphrase written in quotes, or null
     * @param open       whether it says the network asks for no key
     */
    public record Network(String ssid, @Nullable String psk, @Nullable String passphrase, boolean open) {
    }

    /** The block wpa_passphrase prints for {@code ssid}: its passphrase as a comment, and its key. */
    public static List<String> block(final String ssid, final String passphrase, final String psk) {
        return List.of("network={", "\tssid=\"" + ssid + "\"", "\t#psk=\"" + passphrase + "\"", "\tpsk=" + psk,
                "}");
    }

    /** Every network {@code text} names, in the order it names them; a block with no ssid is passed over. */
    public static List<Network> read(final String text) {
        final List<Network> out = new ArrayList<>();
        String ssid = null;
        String psk = null;
        String passphrase = null;
        boolean open = false;
        boolean inBlock = false;
        for (final String raw : text.split("\n")) {
            final String line = raw.strip();
            if (line.startsWith("#") || line.isEmpty()) {
                continue;
            }
            if (line.startsWith("network={")) {
                inBlock = true;
                ssid = null;
                psk = null;
                passphrase = null;
                open = false;
            } else if (line.equals("}") && inBlock) {
                inBlock = false;
                if (ssid != null) {
                    out.add(new Network(ssid, psk, passphrase, open));
                }
            } else if (inBlock && line.startsWith("ssid=")) {
                ssid = unquoted(line.substring("ssid=".length()));
            } else if (inBlock && line.startsWith("psk=")) {
                final String value = line.substring("psk=".length());
                if (value.startsWith("\"")) {
                    passphrase = unquoted(value);
                } else {
                    psk = value;
                }
            } else if (inBlock && line.equals("key_mgmt=NONE")) {
                open = true;
            }
        }
        return List.copyOf(out);
    }

    private static String unquoted(final String value) {
        return value.length() >= 2 && value.startsWith("\"") && value.endsWith("\"")
                ? value.substring(1, value.length() - 1) : value;
    }
}
