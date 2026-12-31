/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.core.text.CountText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;

/** What Visual Paradox says of a drawing of automation. */
@TextHolder
final class ParadoxAutomationTexts {

    static final TextKey WHEN = TextKey.of("jsc.paradox.auto.when", "When");
    static final TextKey IF = TextKey.of("jsc.paradox.auto.if", "If");
    static final TextKey DO = TextKey.of("jsc.paradox.auto.do", "Do");
    static final TextKey TELL = TextKey.of("jsc.paradox.auto.tell", "Tell");
    static final TextKey TRY_IT = TextKey.of("jsc.paradox.auto.try_it", "Try it");
    static final TextKey HEADING = TextKey.of("jsc.paradox.auto.heading", "Heading");
    static final TextKey LINK_THEM = TextKey.of("jsc.paradox.auto.link_them", "What comes after");

    // what sets it going
    static final TextKey FALLS_BELOW = TextKey.of("jsc.paradox.auto.falls_below", "When it falls below");
    static final TextKey RISES_TO = TextKey.of("jsc.paradox.auto.rises_to", "When it rises to");
    static final TextKey IT_IS = TextKey.of("jsc.paradox.auto.it_is", "When it is");
    static final TextKey HAPPENS = TextKey.of("jsc.paradox.auto.happens", "When the world does");
    static final TextKey EVERY = TextKey.of("jsc.paradox.auto.every", "Every so often");
    static final TextKey EACH_DAY = TextKey.of("jsc.paradox.auto.each_day", "every day");
    static final TextKey COMING = TextKey.of("jsc.paradox.auto.coming", "is coming");
    static final TextKey UNDER_WAY = TextKey.of("jsc.paradox.auto.under_way", "is here");
    static final TextKey ENDED = TextKey.of("jsc.paradox.auto.ended", "has passed");
    static final TextKey EVENT_DOES = TextKey.of("jsc.paradox.auto.event_does", "%s %s");
    static final TextKey DAY_AT = TextKey.of("jsc.paradox.auto.day_at", "%s, %s");

    // a question
    static final TextKey OR_MORE = TextKey.of("jsc.paradox.auto.or_more", "%s or more?");
    static final TextKey LESS_THAN = TextKey.of("jsc.paradox.auto.less_than", "less than %s?");
    static final TextKey IS_IT = TextKey.of("jsc.paradox.auto.is_it", "Is it");
    static final TextKey THAT_DAY = TextKey.of("jsc.paradox.auto.that_day", "%s?");
    static final TextKey YES = TextKey.of("jsc.paradox.auto.yes", "yes");
    static final TextKey NO = TextKey.of("jsc.paradox.auto.no", "no");
    static final TextKey AT_LEAST = TextKey.of("jsc.paradox.auto.at_least", "There is that much, or more");
    static final TextKey FEWER = TextKey.of("jsc.paradox.auto.fewer", "There is less than that");
    static final TextKey ON_THAT_DAY = TextKey.of("jsc.paradox.auto.on_that_day", "It is that day");

    // what is done
    static final TextKey CRAFT = TextKey.of("jsc.paradox.auto.craft", "Craft");
    static final TextKey BRING = TextKey.of("jsc.paradox.auto.bring", "Bring from %s");
    static final TextKey BRING_KIND = TextKey.of("jsc.paradox.auto.bring_kind", "Bring from another network");
    static final TextKey BUS = TextKey.of("jsc.paradox.auto.bus", "Bus");
    static final TextKey BUS_KIND = TextKey.of("jsc.paradox.auto.bus_kind", "Switch a bus");
    static final TextKey REDSTONE = TextKey.of("jsc.paradox.auto.redstone", "Redstone");
    static final TextKey REDSTONE_KIND = TextKey.of("jsc.paradox.auto.redstone_kind", "Switch redstone");
    static final TextKey BACK_UP = TextKey.of("jsc.paradox.auto.back_up", "Back up");
    static final TextKey STATEMENT = TextKey.of("jsc.paradox.auto.statement", "IQL");
    static final TextKey STATEMENT_KIND = TextKey.of("jsc.paradox.auto.statement_kind", "Any statement of IQL");
    static final TextKey SWITCHED = TextKey.of("jsc.paradox.auto.switched", "'%s' %s");
    static final TextKey ON = TextKey.of("jsc.paradox.auto.on", "on");
    static final TextKey OFF = TextKey.of("jsc.paradox.auto.off", "off");
    static final TextKey PICK_IT = TextKey.of("jsc.paradox.auto.pick_it", "say what");

    // the panel
    static final TextKey IT_BECOMES = TextKey.of("jsc.paradox.auto.it_becomes", "It becomes");
    static final TextKey WOULD_RUN = TextKey.of("jsc.paradox.auto.would_run", "would run now");
    static final TextKey WAITS = TextKey.of("jsc.paradox.auto.waits", "waits");
    static final CountText IN_DAYS = new CountText(TextKey.of("jsc.paradox.auto.in_days.one", "in %s day"),
            TextKey.of("jsc.paradox.auto.in_days.many", "in %s days"));
    static final TextKey AT_TIME = TextKey.of("jsc.paradox.auto.at_time", "at %s");
    static final CountText SEND_JOBS = new CountText(TextKey.of("jsc.paradox.auto.send_jobs.one", "Send %s job"),
            TextKey.of("jsc.paradox.auto.send_jobs.many", "Send %s jobs"));
    static final CountText JOBS = new CountText(TextKey.of("jsc.paradox.auto.jobs.one", "%s job"),
            TextKey.of("jsc.paradox.auto.jobs.many", "%s jobs"));
    static final TextKey THING = TextKey.of("jsc.paradox.auto.thing", "Of what");
    static final TextKey HOW_MUCH = TextKey.of("jsc.paradox.auto.how_much", "How much");
    static final TextKey TIME = TextKey.of("jsc.paradox.auto.time", "Time");
    static final TextKey DAY = TextKey.of("jsc.paradox.auto.day", "Day");
    static final TextKey EVENT = TextKey.of("jsc.paradox.auto.event", "What the world does");
    static final TextKey STAGE = TextKey.of("jsc.paradox.auto.stage", "And it");
    static final TextKey HOW_OFTEN = TextKey.of("jsc.paradox.auto.how_often", "How often (30s, 10m, 2h)");
    static final TextKey NETWORK = TextKey.of("jsc.paradox.auto.network", "The network's name");
    static final TextKey ITS_NAME = TextKey.of("jsc.paradox.auto.its_name", "Its name");
    static final TextKey SWITCH_IT = TextKey.of("jsc.paradox.auto.switch_it", "Switch it");
    static final TextKey ROOM = TextKey.of("jsc.paradox.auto.room", "Room, empty for everybody's");
    static final TextKey JOB_NAME = TextKey.of("jsc.paradox.auto.job_name", "The job's name");
    static final TextKey KIND = TextKey.of("jsc.paradox.auto.kind", "What kind");

    // how it stands
    static final TextKey TRIED = TextKey.of("jsc.paradox.auto.tried", "Tried with what the network holds now");
    static final TextKey READY = TextKey.of("jsc.paradox.auto.ready", "Ready to be sent");
    static final TextKey UNFINISHED = TextKey.of("jsc.paradox.auto.unfinished", "A shape does not say all it has to");
    static final TextKey LEADS_NOWHERE = TextKey.of("jsc.paradox.auto.leads_nowhere", "A shape leads nowhere");
    static final TextKey NEVER_REACHED = TextKey.of("jsc.paradox.auto.never_reached", "Nothing leads to a shape");
    static final TextKey ONE_OR_OTHER = TextKey.of("jsc.paradox.auto.one_or_other",
            "What the world does and a time passed cannot wait for a question");
    static final CountText SENT = new CountText(TextKey.of("jsc.paradox.auto.sent.one", "%s job made on the network"),
            TextKey.of("jsc.paradox.auto.sent.many", "%s jobs made on the network"));

    private static final TextKey MONDAY = TextKey.of("jsc.paradox.auto.monday", "Monday");
    private static final TextKey TUESDAY = TextKey.of("jsc.paradox.auto.tuesday", "Tuesday");
    private static final TextKey WEDNESDAY = TextKey.of("jsc.paradox.auto.wednesday", "Wednesday");
    private static final TextKey THURSDAY = TextKey.of("jsc.paradox.auto.thursday", "Thursday");
    private static final TextKey FRIDAY = TextKey.of("jsc.paradox.auto.friday", "Friday");
    private static final TextKey SATURDAY = TextKey.of("jsc.paradox.auto.saturday", "Saturday");
    private static final TextKey SUNDAY = TextKey.of("jsc.paradox.auto.sunday", "Sunday");
    /** The days of the week in the player's language, in the order the network counts them. */
    static final List<TextKey> DAYS = List.of(MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY, SUNDAY);

    private ParadoxAutomationTexts() {
    }
}
