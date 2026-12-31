/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.gui.layout.WifiPopupLayout.Look;
import dev.jstech.computers.wireless.WifiInReach;
import dev.jstech.core.client.gui.component.TypedText;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * What a Wi-Fi picker shows this frame (computers/docs/design/wireless.md), handed to whichever family draws it.
 *
 * @param look      its form
 * @param stage     the system menu, the list, or a password being asked
 * @param networks  the networks listed, the strongest first
 * @param opened    the row of the network opened, or -1
 * @param password  the password typed
 * @param confirm   the password typed again (XP)
 * @param onConfirm whether the second field has the typing
 * @param visible   whether the password is shown rather than marked
 * @param remember  whether the network is to be joined by itself next time
 * @param radio     whether the Wi-Fi radio is on
 * @param wrong     whether the last password was not the network's
 * @param keysDiffer whether XP's two keys were not the same
 * @param choosing  whether Quince OS 9's pop-up is dropped
 * @param search    Plasma's search
 * @param searching whether the search has the typing
 * @param asked     the network the password is asked for, or null
 * @param on        the network the computer is on, or null
 * @param skin      the desktop's look
 * @param quince    Quince's look, for its systems
 */
record WifiView(Look look, WifiPopup.Stage stage, List<WifiInReach> networks, int opened, TypedText password,
                TypedText confirm, boolean onConfirm, boolean visible, boolean remember, boolean radio, boolean wrong,
                boolean keysDiffer, boolean choosing, TypedText search, boolean searching, @Nullable WifiInReach asked,
                @Nullable WifiInReach on, OsSkin skin, QuinceLook quince) {

    /** The name of the network the password is asked for, empty for none. */
    String askedName() {
        return asked == null ? "" : asked.name();
    }
}
