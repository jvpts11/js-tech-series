/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.firmware;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/**
 * What the firmware says about the machine it starts, kept apart from the handlers that open its screens: the
 * language generator loads every class that declares sentences, on a server as well, where screens do not exist.
 */
@TextHolder
final class FirmwareTexts {

    static final TextKey NO_SYSTEM = TextKey.of("jsc.firmware.no_system", "no system");
    static final TextKey EMPTY_DRIVE = TextKey.of("jsc.firmware.empty_drive", "empty");
    static final TextKey INSTALLER = TextKey.of("jsc.firmware.installer", "%s installer");
    static final TextKey LIVE = TextKey.of("jsc.firmware.live", "%s (live)");
    /** A system's second disc, which starts at a prompt to install from by hand. */
    static final TextKey LIVE_MINIMAL =
            TextKey.of("jsc.firmware.live_minimal", "%s live (minimal, installed by hand)");
    static final TextKey ERA_OR_NEWER = TextKey.of("jsc.firmware.era_or_newer", "%s era or later");
    static final TextKey UNKNOWN_SYSTEM = TextKey.of("jsc.firmware.unknown_system",
            "The system on the medium is not known to this machine.");
    static final TextKey NEEDS_ERA = TextKey.of("jsc.firmware.needs_era",
            "%s needs %s era hardware or newer; this machine is %s era.");
    /* The instruction sets a system is built for, by name: the short reason beside it in a list. */
    static final TextKey FOR_PROCESSORS = TextKey.of("jsc.firmware.for_processors", "for %s processors");
    static final TextKey NOT_ITS_PROCESSOR = TextKey.of("jsc.firmware.not_its_processor",
            "%s is built for %s processors; this machine's processor is %s.");
    /* A Quince chip set to start only Quince's systems, or only the newest of them. */
    static final TextKey SECURITY_REFUSES = TextKey.of("jsc.firmware.security_refuses", "Not allowed by Startup Security");
    static final TextKey NOT_ALLOWED = TextKey.of("jsc.firmware.not_allowed",
            "This machine's Startup Security does not let it start %s. Its recovery can allow it.");
    static final TextKey BY_HAND = TextKey.of("jsc.firmware.by_hand",
            "%s is put on the disk by hand from its own shell: boot the medium instead.");
    static final TextKey NO_DISK = TextKey.of("jsc.firmware.no_disk", "No disk is installed to put %s on.");
    static final TextKey NO_ROOM = TextKey.of("jsc.firmware.no_room",
            "The target disk has no room for %s (%s MB needed).");
    static final TextKey NO_MEDIUM = TextKey.of("jsc.firmware.no_medium",
            "No installation medium is in a drive linked to this machine.");
    /* The network boot's entry: the BIOS's card boots through PXE, the UEFI over HTTP. */
    static final TextKey NETWORK_PXE = TextKey.of("jsc.firmware.network_pxe", "Network (PXE)");
    static final TextKey HTTP_BOOT = TextKey.of("jsc.firmware.http_boot", "HTTP Boot");
    /* Where the entry boots from: the network, or the Mirror that answers on it. */
    static final TextKey NETWORK = TextKey.of("jsc.firmware.network", "Network");
    static final TextKey MIRROR_ON = TextKey.of("jsc.firmware.mirror_on", "the Mirror on %s");
    /* What a Vintage Sun's network boot finds: the JumpStart server that names it, or none. */
    static final TextKey JUMPSTART_ON = TextKey.of("jsc.firmware.jumpstart_on", "JumpStart on %s");
    /* What quinceOS's recovery says when it cannot do what was asked of it. */
    static final TextKey RECOVERY_NO_MIRROR = TextKey.of("jsc.firmware.recovery_no_mirror",
            "quinceOS comes from a Mirror on the network, and none answers.");
    static final TextKey RECOVERY_NOT_SERVED = TextKey.of("jsc.firmware.recovery_not_served",
            "The Mirror has no quinceOS for this computer.");
    static final TextKey RECOVERY_NO_DISK = TextKey.of("jsc.firmware.recovery_no_disk",
            "No disk here holds a system to check.");
    static final TextKey NO_JUMPSTART = TextKey.of("jsc.firmware.no_jumpstart", "no JumpStart server");

    private FirmwareTexts() {
    }
}
