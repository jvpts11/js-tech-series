/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/** The words the portable devices are described with, in their tooltips and their systems. */
@TextHolder
public final class PortableTexts {

    public static final TextKey KIND_PDA = TextKey.of("jsc.portable.kind.pda", "PDA");
    public static final TextKey KIND_SMARTPHONE = TextKey.of("jsc.portable.kind.smartphone", "smartphone");
    public static final TextKey KIND_TABLET = TextKey.of("jsc.portable.kind.tablet", "tablet");
    /* The Lock button beside a held-up device's screen, by what the device is. */
    public static final TextKey LOCK_PDA = TextKey.of("jsc.portable.lock.pda", "Lock PDA");
    public static final TextKey LOCK_SMARTPHONE = TextKey.of("jsc.portable.lock.smartphone", "Lock phone");
    public static final TextKey LOCK_TABLET = TextKey.of("jsc.portable.lock.tablet", "Lock tablet");
    /* A docked device's lock screen: how full it is, charging. */
    public static final TextKey CHARGED = TextKey.of("jsc.portable.charged", "%s%% charged");
    public static final TextKey FRAMES_POCKET = TextKey.of("jsc.portable.system.frames_pocket", "Frames Pocket");
    public static final TextKey QOS = TextKey.of("jsc.portable.system.qos", "qOS");
    public static final TextKey DROIDIX = TextKey.of("jsc.portable.system.droidix", "Droidix");
    public static final TextKey FRAMES_MARKETPLACE = TextKey.of("jsc.portable.store.frames_pocket",
            "Frames Marketplace");
    public static final TextKey QUINCE_STORE = TextKey.of("jsc.portable.store.qos", "Quince Store");
    public static final TextKey DROIDIX_STORE = TextKey.of("jsc.portable.store.droidix", "Droidix Store");
    public static final TextKey MEGABYTES = TextKey.of("jsc.portable.megabytes", "%s MB");
    public static final TextKey GIGABYTES = TextKey.of("jsc.portable.gigabytes", "%s GB");
    public static final TextKey CLOCK_MHZ = TextKey.of("jsc.portable.clock_mhz", "%s MHz");
    public static final TextKey CLOCK_CORES = TextKey.of("jsc.portable.clock_cores", "%s x %s GHz");
    public static final TextKey APP_NETWORK = TextKey.of("jsc.portable.app.network", "Network");
    public static final TextKey APP_ALERTS = TextKey.of("jsc.portable.app.alerts", "Alerts");
    public static final TextKey APP_BROWSER = TextKey.of("jsc.portable.app.browser", "Browser");
    /** Each family's own browser, by its name. */
    public static final TextKey BROWSER_FRAMES_POCKET = TextKey.of("jsc.portable.app.browser.frames_pocket",
            "Expedition");
    public static final TextKey BROWSER_QOS = TextKey.of("jsc.portable.app.browser.qos", "Safaro");
    public static final TextKey BROWSER_DROIDIX = TextKey.of("jsc.portable.app.browser.droidix", "Chromo");
    public static final TextKey APP_CRYPTO_WALLET = TextKey.of("jsc.portable.app.crypto_wallet", "Crypto Wallet");
    public static final TextKey APP_MESSENGER = TextKey.of("jsc.portable.app.messenger", "Messenger");
    public static final TextKey APP_CAMERA = TextKey.of("jsc.portable.app.camera", "Camera");
    public static final TextKey APP_GALLERY = TextKey.of("jsc.portable.app.gallery", "Gallery");
    public static final TextKey APP_MAPS = TextKey.of("jsc.portable.app.maps", "Maps");
    public static final TextKey APP_PROSPECTING = TextKey.of("jsc.portable.app.prospecting", "Prospecting");
    public static final TextKey APP_NOTES = TextKey.of("jsc.portable.app.notes", "Notes");
    public static final TextKey APP_MUSIC = TextKey.of("jsc.portable.app.music", "Music");
    public static final TextKey APP_FILES = TextKey.of("jsc.portable.app.files", "Files");
    public static final TextKey APP_OF_A_PLAYER = TextKey.of("jsc.portable.app.player", "App");
    public static final TextKey MUSIC_FRAMES_POCKET = TextKey.of("jsc.portable.app.music.frames_pocket",
            "Media Player");
    public static final TextKey MUSIC_QOS = TextKey.of("jsc.portable.app.music.qos", "qTunes");
    public static final TextKey MUSIC_DROIDIX = TextKey.of("jsc.portable.app.music.droidix", "Soundfoundry");
    public static final TextKey APP_WIFI = TextKey.of("jsc.portable.app.wifi", "Wi-Fi");
    public static final TextKey APP_SETTINGS = TextKey.of("jsc.portable.app.settings", "Settings");
    public static final TextKey APP_CLOCK = TextKey.of("jsc.portable.app.clock", "Clock");
    public static final TextKey APP_CALCULATOR = TextKey.of("jsc.portable.app.calculator", "Calculator");
    public static final TextKey APP_WEATHER = TextKey.of("jsc.portable.app.weather", "Weather");
    public static final TextKey LABEL_WALLET = TextKey.of("jsc.portable.app.wallet_label", "Wallet");
    public static final TextKey LABEL_PROSPECT = TextKey.of("jsc.portable.app.prospect_label", "Prospect");
    /** Soundfoundry's, whose name no phone has room for under an icon. */
    public static final TextKey LABEL_FOUNDRY = TextKey.of("jsc.portable.app.foundry_label", "Foundry");
    /** What a portable is, in its tooltip: its era, its kind and its system. */
    public static final TextKey WHAT_IT_IS = TextKey.of("jsc.portable.tooltip.what", "%s · %s · %s");
    /** Its hardware, in its tooltip: its chip, its memory and its storage. */
    public static final TextKey HARDWARE = TextKey.of("jsc.portable.tooltip.hardware", "%s · %s memory · %s storage");
    /** Its hardware with a memory card beside its storage. */
    public static final TextKey HARDWARE_WITH_CARD = TextKey.of("jsc.portable.tooltip.hardware_card",
            "%s · %s memory · %s storage + %s card");
    /** Its processor, and the instructions it runs. */
    public static final TextKey CHIP = TextKey.of("jsc.portable.tooltip.chip", "%s (%s)");
    public static final TextKey BATTERY = TextKey.of("jsc.portable.tooltip.battery", "Battery %s%%");
    /** Its link, while an access point reaches it: the Wi-Fi it goes at and how fast. */
    public static final TextKey LINKED = TextKey.of("jsc.portable.tooltip.linked", "Wi-Fi %s · %s items per tick");
    /** On none, whether there is one in reach or not, which only its own screens tell. */
    public static final TextKey NO_WIFI = TextKey.of("jsc.portable.tooltip.no_wifi", "On no Wi-Fi");
    public static final TextKey SWITCHED_OFF = TextKey.of("jsc.portable.tooltip.switched_off",
            "Switched off: its battery is flat");
    /** The qPad Pro's chip, Quince's own, named in its settings before its cores. */
    public static final TextKey CHIP_Q1 = TextKey.of("jsc.portable.chip.q1", "Quince Q1");
    /** A chip with a name of its own: the name, then its cores. */
    public static final TextKey CHIP_NAMED = TextKey.of("jsc.portable.chip.named", "%s, %s");
    /** The network's store as a place to build from, reached through a portable the player carries. */
    public static final TextKey BUILD_SOURCE = TextKey.of("jsc.portable.build_source", "Network storage");

    private PortableTexts() {
    }
}
