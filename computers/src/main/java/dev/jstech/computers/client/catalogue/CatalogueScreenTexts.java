/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.catalogue;

import dev.jstech.core.text.CountText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/** What is printed in the software catalogue and on its order form. */
@TextHolder
final class CatalogueScreenTexts {

    static final TextKey SAYS_VINTAGE = TextKey.of("jsc.catalogue.says.vintage", "Software by mail since the floppy");
    static final TextKey SAYS_LEGACY = TextKey.of("jsc.catalogue.says.legacy", "The big software catalogue");
    static final TextKey SAYS_TRANSITION = TextKey.of("jsc.catalogue.says.transition", "More megabytes for your money");
    static final TextKey SAYS_STANDARD = TextKey.of("jsc.catalogue.says.standard", "On your desk by the evening");
    static final TextKey SAYS_ADVANCED = TextKey.of("jsc.catalogue.says.advanced", "All that still comes in a box");
    static final TextKey SAYS_EXA = TextKey.of("jsc.catalogue.says.exa", "From orbit to your door");

    static final TextKey NUMBER = TextKey.of("jsc.catalogue.number", "No. %s");
    static final TextKey PAGE_OF = TextKey.of("jsc.catalogue.page_of", "Page %s of %s");
    static final TextKey BACK = TextKey.of("jsc.catalogue.back", "< Back");
    static final TextKey NEXT = TextKey.of("jsc.catalogue.next", "Next >");
    static final TextKey NEW = TextKey.of("jsc.catalogue.new", "NEW!");
    static final TextKey SYSTEM = TextKey.of("jsc.catalogue.system",
            "A system to install on a computer of the %s or later.");
    static final TextKey COMES_ON = TextKey.of("jsc.catalogue.comes_on", "Comes on");
    static final TextKey COMES_ON_SEVERAL = TextKey.of("jsc.catalogue.comes_on_several", "Comes on %s x");
    static final TextKey ADD = TextKey.of("jsc.catalogue.add", "Add");
    static final TextKey ORDER_FORM = TextKey.of("jsc.catalogue.order_form", "ORDER FORM");
    static final TextKey SENT_TO = TextKey.of("jsc.catalogue.sent_to", "For %s");
    static final TextKey EMPTY = TextKey.of("jsc.catalogue.empty", "Nothing on it yet. Pick something and press Add.");
    static final TextKey COUNT = TextKey.of("jsc.catalogue.count", "%s x");
    static final TextKey PAY_WITH = TextKey.of("jsc.catalogue.pay_with", "Pay with");
    static final TextKey TOTAL = TextKey.of("jsc.catalogue.total", "Total");
    static final TextKey CARRY = TextKey.of("jsc.catalogue.carry", "You carry %s.");
    static final CountText LANDS = new CountText(
            TextKey.of("jsc.catalogue.lands.one", "Lands in %s minute."),
            TextKey.of("jsc.catalogue.lands.many", "Lands in %s minutes."));
    static final TextKey LANDS_NOW = TextKey.of("jsc.catalogue.lands_now", "Lands at once.");
    static final TextKey SEND = TextKey.of("jsc.catalogue.send", "Send");
    static final TextKey CLOSED = TextKey.of("jsc.catalogue.closed", "This world takes no orders.");
    static final TextKey FULL = TextKey.of("jsc.catalogue.full", "A parcel holds %s things.");

    private CatalogueScreenTexts() {
    }
}
