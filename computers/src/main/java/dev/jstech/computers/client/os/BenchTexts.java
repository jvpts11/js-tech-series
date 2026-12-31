/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.computers.benchmark.BenchSetting;
import dev.jstech.computers.benchmark.BenchTest;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.time.GameCalendar;
import java.util.Locale;

/** What the benchmarks say, and how each writes a clock, a time of day and a number. */
@TextHolder
final class BenchTexts {

    static final TextKey NERDBENCH = TextKey.of("jsc.nerdbench.title", "Nerdbench 6");
    static final TextKey NERD = TextKey.of("jsc.nerdbench.name", "Nerdbench");
    static final TextKey MAKER = TextKey.of("jsc.nerdbench.maker", "Gibbon Labs");
    static final TextKey RESULTS = TextKey.of("jsc.nerdbench.page.results", "Results");
    static final TextKey RUN = TextKey.of("jsc.nerdbench.page.run", "Run a test");
    static final TextKey STRESS = TextKey.of("jsc.nerdbench.page.stress", "Stress test");
    static final TextKey MINE = TextKey.of("jsc.nerdbench.page.mine", "My runs");
    static final TextKey LIST = TextKey.of("jsc.nerdbench.page.list", "Server list");
    static final TextKey OVERCLOCK = TextKey.of("jsc.nerdbench.run.overclock", "Overclock %s");
    static final TextKey OWN_SETTINGS = TextKey.of("jsc.nerdbench.run.own", "Its own settings");
    static final TextKey NAMED_AT = TextKey.of("jsc.nerdbench.run.named_at", "%s, %s");
    static final TextKey TODAY = TextKey.of("jsc.nerdbench.when.today", "today at %s");
    static final TextKey YESTERDAY = TextKey.of("jsc.nerdbench.when.yesterday", "yesterday at %s");
    static final TextKey DAYS_AGO = TextKey.of("jsc.nerdbench.when.days_ago", "%s days ago");
    static final TextKey SET_AT = TextKey.of("jsc.nerdbench.set_at", "%s at %s V, %s, %s C");
    static final TextKey SET_AT_BARE = TextKey.of("jsc.nerdbench.set_at_bare", "%s at %s V, %s C");
    static final TextKey GHZ = TextKey.of("jsc.nerdbench.ghz", "%s GHz");
    static final TextKey MHZ = TextKey.of("jsc.nerdbench.mhz", "%s MHz");
    static final TextKey WATER = TextKey.of("jsc.nerdbench.cooling.water", "water");
    static final TextKey TOWER = TextKey.of("jsc.nerdbench.cooling.tower", "a tower cooler");
    static final TextKey STOCK = TextKey.of("jsc.nerdbench.cooling.stock", "its own cooler");
    static final TextKey NITROGEN = TextKey.of("jsc.nerdbench.cooling.nitrogen", "liquid nitrogen");
    static final TextKey RUN_AGAIN = TextKey.of("jsc.nerdbench.run_again", "Run it again");
    static final TextKey RUN_IT = TextKey.of("jsc.nerdbench.run_it", "Run it");
    static final TextKey STOP = TextKey.of("jsc.nerdbench.stop", "Stop");
    static final TextKey ONE_CORE = TextKey.of("jsc.nerdbench.one_core", "One core");
    static final TextKey EVERY_CORE = TextKey.of("jsc.nerdbench.every_core", "Every core");
    static final TextKey GRAPHICS = TextKey.of("jsc.nerdbench.graphics", "Graphics");
    static final TextKey OVER_ITS_OWN = TextKey.of("jsc.nerdbench.over_its_own", "over its own");
    static final TextKey AT_ITS_OWN = TextKey.of("jsc.nerdbench.at_its_own", "at its own settings");
    static final TextKey NO_GRAPHICS = TextKey.of("jsc.nerdbench.no_graphics", "it has none");
    static final TextKey MORE = TextKey.of("jsc.nerdbench.more", "+%s%%");
    static final TextKey LESS = TextKey.of("jsc.nerdbench.less", "-%s%%");
    static final TextKey EVERY_TEST = TextKey.of("jsc.nerdbench.every_test",
            "Every test, against the same machine at its own settings");
    static final TextKey NOW = TextKey.of("jsc.nerdbench.now", "now");
    static final TextKey OWN_KEY = TextKey.of("jsc.nerdbench.own_key", "its own settings");
    static final TextKey COMPRESS = TextKey.of("jsc.nerdbench.test.compress", "File compression");
    static final TextKey SORT = TextKey.of("jsc.nerdbench.test.sort", "Sort a chest");
    static final TextKey PLAN = TextKey.of("jsc.nerdbench.test.plan", "Plan a craft");
    static final TextKey COMPILE = TextKey.of("jsc.nerdbench.test.compile", "Compile Sigma");
    static final TextKey MAP = TextKey.of("jsc.nerdbench.test.map", "Draw a map");
    static final TextKey ENCRYPT = TextKey.of("jsc.nerdbench.test.encrypt", "Encrypt");
    static final TextKey PHYSICS = TextKey.of("jsc.nerdbench.test.physics", "Physics");
    static final TextKey MEMORY = TextKey.of("jsc.nerdbench.test.memory", "Memory");
    static final TextKey DISK = TextKey.of("jsc.nerdbench.test.disk", "Disk");
    static final TextKey ON_THIS_SERVER = TextKey.of("jsc.nerdbench.on_this_server", "On this server");
    static final TextKey SHOWN_BY = TextKey.of("jsc.nerdbench.shown_by", "%s. Change");
    static final TextKey NOBODY = TextKey.of("jsc.nerdbench.nobody", "Nobody sent theirs yet.");
    static final TextKey SEND = TextKey.of("jsc.nerdbench.send", "Send mine to the list");
    static final TextKey SENT = TextKey.of("jsc.nerdbench.sent", "It is on the list");
    static final TextKey HELD = TextKey.of("jsc.nerdbench.foot.held",
            "Held for the whole run, and never slowed for heat.");
    static final TextKey MORE_IN_IT = TextKey.of("jsc.nerdbench.foot.more_in_it",
            "There may be more in it: %s C and %s W are left. A stress test tells for sure.");
    static final TextKey NOTHING_LEFT = TextKey.of("jsc.nerdbench.foot.nothing_left",
            "Nothing is left in its cooling: a faster clock wants a better cooler first.");
    static final TextKey OPEN_CLOCK = TextKey.of("jsc.nerdbench.foot.open_clock",
            "Its clock is open: the firmware sets it, and %s C and %s W are left.");
    static final TextKey SHUT_CLOCK = TextKey.of("jsc.nerdbench.foot.shut_clock",
            "Its processor's clock is locked: the bus alone gives it a few hundredths.");
    static final TextKey NO_CLOCK = TextKey.of("jsc.nerdbench.foot.no_clock",
            "This machine's firmware does not set its clock.");
    static final TextKey SLOWED = TextKey.of("jsc.nerdbench.foot.slowed", "Heat slowed it in %s of its %s tests.");
    static final TextKey SLOWED_WHY = TextKey.of("jsc.nerdbench.foot.slowed_why",
            "It got to %s C. A better cooler, more case fans or a lower clock would score more.");
    static final TextKey FELL = TextKey.of("jsc.nerdbench.fell",
            "The system fell in the middle of the last test. These settings do not hold.");
    static final TextKey NOTHING_YET = TextKey.of("jsc.nerdbench.nothing_yet", "Nothing was measured yet");
    static final TextKey NOTHING_YET_WHY = TextKey.of("jsc.nerdbench.nothing_yet_why",
            "A run times nine jobs on one core and on all of them, then the graphics, and keeps what they made.");
    static final TextKey ABOUT_RUN = TextKey.of("jsc.nerdbench.about_run",
            "About half a minute with everything at work. It goes on with this window closed.");
    static final TextKey RUNNING = TextKey.of("jsc.nerdbench.running", "%s of %s: %s");
    static final TextKey BUSY = TextKey.of("jsc.nerdbench.busy", "Another test is at work.");
    static final TextKey WAITS = TextKey.of("jsc.nerdbench.waits", "waits");
    static final TextKey AT_WORK = TextKey.of("jsc.nerdbench.at_work", "at work");
    static final TextKey DONE = TextKey.of("jsc.nerdbench.done", "done");
    static final TextKey MACHINE_NOW = TextKey.of("jsc.nerdbench.machine_now", "The machine now");
    static final TextKey MINUTES_OF = TextKey.of("jsc.nerdbench.stress.minutes_of", "%s of %s minutes");
    static final TextKey LASTED = TextKey.of("jsc.nerdbench.stress.lasted", "It went on for %s of %s minutes");
    static final TextKey HOW_LONG = TextKey.of("jsc.nerdbench.stress.how_long",
            "Every core at its hardest, to see whether these settings hold and what gives first.");
    static final TextKey HALF_HOUR = TextKey.of("jsc.nerdbench.stress.half_hour", "30 minutes");
    static final TextKey TWO_HOURS = TextKey.of("jsc.nerdbench.stress.two_hours", "2 hours");
    static final TextKey A_NIGHT = TextKey.of("jsc.nerdbench.stress.a_night", "8 hours");
    static final TextKey CLOCK = TextKey.of("jsc.nerdbench.stress.clock", "Clock");
    static final TextKey TEMPERATURE = TextKey.of("jsc.nerdbench.stress.temperature", "Temperature");
    static final TextKey POWER = TextKey.of("jsc.nerdbench.stress.power", "Power");
    static final TextKey NEVER_UNDER = TextKey.of("jsc.nerdbench.stress.never_under", "never under %s");
    static final TextKey THE_LIMIT = TextKey.of("jsc.nerdbench.stress.the_limit", "%s is the limit");
    static final TextKey SUPPLY_GIVES = TextKey.of("jsc.nerdbench.stress.supply_gives", "the supply gives %s");
    static final TextKey CORES = TextKey.of("jsc.nerdbench.stress.cores", "Cores");
    static final TextKey HAPPENED = TextKey.of("jsc.nerdbench.stress.happened", "What happened");
    static final TextKey STARTED = TextKey.of("jsc.nerdbench.stress.started", "Started, all %s cores");
    static final TextKey WRONG = TextKey.of("jsc.nerdbench.stress.wrong", "Core %s got one sum wrong");
    static final TextKey TRIED_AGAIN = TextKey.of("jsc.nerdbench.stress.tried_again", "It was tried again, and held");
    static final TextKey HEAT_SLOWS = TextKey.of("jsc.nerdbench.stress.heat_slows", "Heat slows it to %s");
    static final TextKey ENDED = TextKey.of("jsc.nerdbench.stress.ended", "Done, after %s minutes");
    static final TextKey SYSTEM_FELL = TextKey.of("jsc.nerdbench.stress.system_fell", "The system fell");
    static final TextKey STOPPED = TextKey.of("jsc.nerdbench.stress.stopped", "Stopped by hand");
    static final TextKey NO_FAULT_FOR = TextKey.of("jsc.nerdbench.stress.no_fault_for", "No fault for %s minutes");
    static final TextKey WEAKEST = TextKey.of("jsc.nerdbench.stress.weakest",
            "Core %s is the weakest. %s mV more, or %s%% less clock, would settle it.");
    static final TextKey DOES_NOT_HOLD = TextKey.of("jsc.nerdbench.stress.does_not_hold",
            "It does not hold these settings. %s mV more, or %s%% less clock, would.");
    static final TextKey HELD_BACK = TextKey.of("jsc.nerdbench.stress.held_back",
            "Heat held it back to %s. It wants more cooling, or a lower clock.");
    static final TextKey HOLDS = TextKey.of("jsc.nerdbench.stress.holds", "It holds: no core got a sum wrong.");
    static final TextKey HOLDS_MORE = TextKey.of("jsc.nerdbench.stress.holds_more",
            "It holds, and %s%% more clock would hold too.");
    static final TextKey SO_FAR = TextKey.of("jsc.nerdbench.stress.so_far", "No core got a sum wrong so far.");
    static final TextKey NONE_YET = TextKey.of("jsc.nerdbench.stress.none_yet",
            "No stress test was run since the world opened.");
    static final TextKey RUN_COLUMN = TextKey.of("jsc.nerdbench.column.run", "Run");
    static final TextKey WHEN_COLUMN = TextKey.of("jsc.nerdbench.column.when", "When");
    static final TextKey CLOCK_COLUMN = TextKey.of("jsc.nerdbench.column.clock", "Clock");
    static final TextKey PLAYER_COLUMN = TextKey.of("jsc.nerdbench.column.player", "Player");
    static final TextKey MACHINE_COLUMN = TextKey.of("jsc.nerdbench.column.machine", "Machine");
    static final TextKey MINE_NOTE = TextKey.of("jsc.nerdbench.mine_note",
            "This computer keeps its last %s runs. Press one to see it whole.");
    static final TextKey LIST_NOTE = TextKey.of("jsc.nerdbench.list_note",
            "Only who sent theirs is here. Press a column to go by it.");
    static final TextKey OPEN = TextKey.of("jsc.nerdbench.menu.open", "Show it");
    static final TextKey SEND_THIS = TextKey.of("jsc.nerdbench.menu.send", "Send it to the list");
    static final TextKey FORGET = TextKey.of("jsc.nerdbench.menu.forget", "Forget it");
    private static final int GIGA = 1_000;
    private static final double MILLI = 1_000.0;
    private static final int OWN_MILLIVOLTS = 1_250;

    private BenchTexts() {
    }

    static TextKey test(final BenchTest test) {
        return switch (test) {
            case COMPRESS -> COMPRESS;
            case SORT -> SORT;
            case PLAN -> PLAN;
            case COMPILE -> COMPILE;
            case MAP -> MAP;
            case ENCRYPT -> ENCRYPT;
            case PHYSICS -> PHYSICS;
            case MEMORY -> MEMORY;
            case DISK -> DISK;
        };
    }

    /** A clock as it is sold: 5.7 GHz, or 550 MHz under one. */
    static String clock(final int mhz) {
        return mhz < GIGA ? PagePen.say(MHZ.with(mhz)) : PagePen.say(GHZ.with(giga(mhz)));
    }

    static String giga(final int mhz) {
        final String two = String.format(Locale.ROOT, "%.2f", mhz / MILLI);
        return two.endsWith("0") ? two.substring(0, two.length() - 1) : two;
    }

    static String volts(final BenchSetting setting) {
        return String.format(Locale.ROOT, "%.3f", (OWN_MILLIVOLTS + setting.millivolts()) / MILLI);
    }

    /** What its processors ran at, what cooled them and how hot they got. */
    static String setting(final BenchSetting setting) {
        final TextKey cooling = switch (setting.cooling()) {
            case "water" -> WATER;
            case "tower" -> TOWER;
            case "stock" -> STOCK;
            case "nitrogen" -> NITROGEN;
            default -> null;
        };
        return cooling == null ? PagePen.say(SET_AT_BARE.with(clock(setting.mhz()), volts(setting), setting.celsius()))
                : PagePen.say(SET_AT.with(clock(setting.mhz()), volts(setting), cooling, setting.celsius()));
    }

    /** How long ago a time of the world's was, as it is said. */
    static String when(final long at, final long now) {
        final long days = GameCalendar.day(now) - GameCalendar.day(at);
        final Text said = days <= 0 ? TODAY.with(hour(at)) : days == 1 ? YESTERDAY.with(hour(at))
                : DAYS_AGO.with(days);
        return PagePen.say(said);
    }

    static String hour(final long at) {
        return String.format(Locale.ROOT, "%02d:%02d", GameCalendar.hourOf(at), GameCalendar.minuteOf(at));
    }

    static String number(final long value) {
        return String.format(Locale.ROOT, "%,d", value);
    }
}
