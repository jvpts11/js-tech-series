/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.portable;

import dev.jstech.computers.client.portable.StoreShelf.Item;
import dev.jstech.computers.portable.store.StoreNeed;
import dev.jstech.computers.portable.store.StoreTexts;
import dev.jstech.core.text.CountText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;

/** What the mobile systems' stores say round their apps: their tabs, their buttons, their headings and their asks. */
@TextHolder
final class StoreWords {

    static final TextKey FEATURED = TextKey.of("jsc.mobile.store.featured", "Featured");
    static final TextKey CATEGORIES = TextKey.of("jsc.mobile.store.categories", "Categories");
    static final TextKey TOP = TextKey.of("jsc.mobile.store.top", "Top");
    static final TextKey SEARCH = TextKey.of("jsc.mobile.store.search", "Search");
    static final TextKey UPDATES = TextKey.of("jsc.mobile.store.updates", "Updates");
    static final TextKey TODAY = TextKey.of("jsc.mobile.store.today", "Today");
    static final TextKey GAMES = TextKey.of("jsc.mobile.store.games", "Games");
    static final TextKey APPS = TextKey.of("jsc.mobile.store.apps", "Apps");
    static final TextKey MINE = TextKey.of("jsc.mobile.store.mine", "Mine");
    static final TextKey HOME = TextKey.of("jsc.mobile.store.home", "Home");
    static final TextKey CHARTS = TextKey.of("jsc.mobile.store.charts", "Charts");
    static final TextKey PLAYERS = TextKey.of("jsc.mobile.store.players", "Players");
    static final TextKey FOR_YOU = TextKey.of("jsc.mobile.store.for_you", "For you");
    static final TextKey INFO = TextKey.of("jsc.mobile.store.info", "Info");

    static final TextKey GET = TextKey.of("jsc.mobile.store.get", "GET");
    static final TextKey INSTALL_CAPS = TextKey.of("jsc.mobile.store.install_caps", "INSTALL");
    static final TextKey INSTALL = TextKey.of("jsc.mobile.store.install", "Install");
    static final TextKey UPDATE = TextKey.of("jsc.mobile.store.update", "Update");
    static final TextKey UPDATE_CAPS = TextKey.of("jsc.mobile.store.update_caps", "UPDATE");
    static final TextKey UPDATE_ALL = TextKey.of("jsc.mobile.store.update_all", "Update All");
    static final TextKey OPEN = TextKey.of("jsc.mobile.store.open", "Open");
    static final TextKey OPEN_CAPS = TextKey.of("jsc.mobile.store.open_caps", "OPEN");
    static final TextKey UNINSTALL = TextKey.of("jsc.mobile.store.uninstall", "Uninstall");
    static final TextKey CANCEL = TextKey.of("jsc.mobile.store.cancel", "Cancel");
    static final TextKey CANCEL_CAPS = TextKey.of("jsc.mobile.store.cancel_caps", "CANCEL");
    static final TextKey ACCEPT_CAPS = TextKey.of("jsc.mobile.store.accept_caps", "ACCEPT");
    static final TextKey MORE_CAPS = TextKey.of("jsc.mobile.store.more_caps", "MORE");
    static final TextKey BACK = TextKey.of("jsc.mobile.store.back", "Back");
    static final TextKey HIDE = TextKey.of("jsc.mobile.store.hide", "Hide");
    static final TextKey FREE_CAPS = TextKey.of("jsc.mobile.store.free_caps", "FREE");
    static final TextKey FREE = TextKey.of("jsc.mobile.store.free", "Free");
    static final TextKey INSTALLED = TextKey.of("jsc.mobile.store.installed", "Installed");
    static final TextKey NEWER = TextKey.of("jsc.mobile.store.newer", "Newer device");
    static final TextKey LOADING = TextKey.of("jsc.mobile.store.loading", "Loading..");
    static final TextKey WAITING = TextKey.of("jsc.mobile.store.waiting", "Waiting..");

    static final TextKey SIZE = TextKey.of("jsc.mobile.store.size", "Size");
    static final TextKey FROM = TextKey.of("jsc.mobile.store.from", "From");
    static final TextKey NEEDS = TextKey.of("jsc.mobile.store.needs", "Needs");
    static final TextKey VERSION = TextKey.of("jsc.mobile.store.version", "Version");
    static final TextKey PHONES = TextKey.of("jsc.mobile.store.phones", "Phones");
    static final TextKey VERSION_OF = TextKey.of("jsc.mobile.store.version_of", "Version %s");
    static final TextKey MIRROR = TextKey.of("jsc.mobile.store.mirror", "Mirror");
    static final TextKey MEGABYTES = TextKey.of("jsc.mobile.store.megabytes", "%s MB");
    static final TextKey KILOBYTES = TextKey.of("jsc.mobile.store.kilobytes", "%s KB");
    static final TextKey GIGABYTES = TextKey.of("jsc.mobile.store.gigabytes", "%s GB");
    static final TextKey KIND_AND_SIZE = TextKey.of("jsc.mobile.store.kind_and_size", "%s, %s");
    static final TextKey OLD_TO_NEW = TextKey.of("jsc.mobile.store.old_to_new", "%s to %s, %s");
    static final TextKey SO_FAR = TextKey.of("jsc.mobile.store.so_far", "%s of %s");
    static final TextKey PERCENT = TextKey.of("jsc.mobile.store.percent", "%s%%");
    static final TextKey PERCENT_OF = TextKey.of("jsc.mobile.store.percent_of", "%s%% of %s");
    static final TextKey DAY = TextKey.of("jsc.mobile.store.day", "DAY %s");

    static final TextKey DETAILS = TextKey.of("jsc.mobile.store.details", "Details");
    static final TextKey ABOUT = TextKey.of("jsc.mobile.store.about", "About");
    static final TextKey MORE = TextKey.of("jsc.mobile.store.more", "More");
    static final TextKey PREVIEW = TextKey.of("jsc.mobile.store.preview", "Preview");
    static final TextKey ABOUT_THIS_APP = TextKey.of("jsc.mobile.store.about_this_app", "About this app");
    static final TextKey WHATS_NEW = TextKey.of("jsc.mobile.store.whats_new", "What's new");
    static final TextKey ITS_MAKER = TextKey.of("jsc.mobile.store.its_maker", "From its maker");
    static final TextKey SAYS = TextKey.of("jsc.mobile.store.says", "%s: \"%s\"");
    static final TextKey BY = TextKey.of("jsc.mobile.store.by", "by %s");
    static final TextKey FROM_THE_MIRROR = TextKey.of("jsc.mobile.store.from_the_mirror", "From the Mirror");
    static final TextKey MADE_HERE = TextKey.of("jsc.mobile.store.made_here", "Made on this network");
    static final TextKey NOT_CHECKED = TextKey.of("jsc.mobile.store.not_checked",
            "Not checked by a store: it runs with only what you allow it.");
    static final TextKey FIRST_VERSION = TextKey.of("jsc.mobile.store.first_version", "The first version.");
    static final CountText ON_PHONES = new CountText(TextKey.of("jsc.mobile.store.on_phones.one", "On %s phone"),
            TextKey.of("jsc.mobile.store.on_phones.many", "On %s phones"));

    static final TextKey APP_OF_THE_DAY = TextKey.of("jsc.mobile.store.app_of_the_day", "APP OF THE DAY");
    static final TextKey FOR_YOUR_NETWORK = TextKey.of("jsc.mobile.store.for_your_network", "For your network");
    static final TextKey MADE_BY_PLAYERS = TextKey.of("jsc.mobile.store.made_by_players", "Made by players");
    static final TextKey NEW_FROM_PLAYERS = TextKey.of("jsc.mobile.store.new_from_players", "New from players");
    static final TextKey NEW_ON_MIRROR = TextKey.of("jsc.mobile.store.new_on_mirror", "New on the Mirror");
    static final TextKey AVAILABLE = TextKey.of("jsc.mobile.store.available", "Available");
    static final TextKey ONGOING = TextKey.of("jsc.mobile.store.ongoing", "Ongoing");
    static final TextKey SEARCH_THE_STORE = TextKey.of("jsc.mobile.store.search_the_store", "Search the store");
    static final TextKey SEARCH_APPS = TextKey.of("jsc.mobile.store.search_apps", "Search apps");
    static final TextKey SEARCH_THE_MIRROR = TextKey.of("jsc.mobile.store.search_the_mirror", "Search the Mirror");
    static final CountText FOUND = new CountText(TextKey.of("jsc.mobile.store.found.one", "%s app"),
            TextKey.of("jsc.mobile.store.found.many", "%s apps"));
    static final CountText PROGRAMS = new CountText(TextKey.of("jsc.mobile.store.programs.one", "%s, %s program"),
            TextKey.of("jsc.mobile.store.programs.many", "%s, %s programs"));
    static final TextKey MARKETPLACE = TextKey.of("jsc.mobile.store.marketplace", "marketplace");

    static final TextKey POOL_PAYS = TextKey.of("jsc.mobile.store.suits.pool", "Your pool pays here");
    static final TextKey HAS_SONGS = TextKey.of("jsc.mobile.store.suits.songs", "Your server has songs");
    static final TextKey THEY_TALK = TextKey.of("jsc.mobile.store.suits.talk", "Your network talks here");

    static final TextKey NEEDS_ACCESS = TextKey.of("jsc.mobile.store.needs_access", "needs access to");
    static final TextKey NO_ROOM = TextKey.of("jsc.mobile.store.no_room", "Not enough room");
    static final TextKey NO_ROOM_SAYS = TextKey.of("jsc.mobile.store.no_room_says",
            "%s needs %s, and this device has %s left.");
    static final TextKey FREE_UP = TextKey.of("jsc.mobile.store.free_up", "Free up %s");
    static final TextKey NOT_NOW = TextKey.of("jsc.mobile.store.not_now", "Not now");
    static final TextKey ITEMS_KEPT = TextKey.of("jsc.mobile.store.items_kept", "Items kept");
    static final TextKey PICTURES = TextKey.of("jsc.mobile.store.pictures", "Pictures");
    static final TextKey SONGS = TextKey.of("jsc.mobile.store.songs", "Songs");
    static final TextKey INSTALL_NAMED = TextKey.of("jsc.mobile.store.install_named", "Install %s");
    static final TextKey CHOOSE_WHERE = TextKey.of("jsc.mobile.store.choose_where", "Choose where it goes:");
    static final TextKey DEVICE = TextKey.of("jsc.mobile.store.device", "Device");
    static final TextKey STORAGE_CARD = TextKey.of("jsc.mobile.store.storage_card", "Storage Card");
    static final TextKey LEFT = TextKey.of("jsc.mobile.store.left", "%s free");
    static final TextKey COPYING = TextKey.of("jsc.mobile.store.copying", "Copying, %s%%");

    static final TextKey NONE = TextKey.of("jsc.mobile.store.none", "No player has published an app here yet");
    static final TextKey NO_GAMES = TextKey.of("jsc.mobile.store.no_games", "No player has published a game here yet");
    static final TextKey UP_TO_DATE = TextKey.of("jsc.mobile.store.up_to_date", "All apps are up to date");
    static final TextKey NOT_FOUND = TextKey.of("jsc.mobile.store.not_found", "Nothing by that name");
    static final TextKey GOT_A_FILE = TextKey.of("jsc.mobile.store.got_a_file",
            "Got an .apk file? Open it in Files (Developer options on).");

    private static final int KILOBYTE = 1_024;

    private StoreWords() {
    }

    static String say(final TextKey key) {
        return MobileTexts.say(key);
    }

    static String say(final Text text) {
        return MobileTexts.say(text);
    }

    /** {@code kilobytes} as a store writes a size: in kilobytes below a megabyte, in megabytes from one up. */
    static String size(final long kilobytes) {
        return kilobytes < KILOBYTE ? say(KILOBYTES.with(kilobytes)) : megabytes(kilobytes / KILOBYTE);
    }

    /** {@code megabytes} as a store writes a room: in megabytes below a gigabyte, in gigabytes from one up. */
    static String megabytes(final long megabytes) {
        if (megabytes < KILOBYTE) {
            return say(MEGABYTES.with(megabytes));
        }
        final long tenths = megabytes * 10L / KILOBYTE;
        return say(GIGABYTES.with(tenths % 10L == 0L ? Long.toString(tenths / 10L)
                : tenths / 10L + "." + tenths % 10L));
    }

    /** What {@code item} needs, in a word: the first it needs, or that it needs nothing. */
    static String needs(final Item item) {
        return item.needs().isEmpty() ? say(StoreTexts.NEEDS_NOTHING) : say(item.needs().getFirst().word());
    }

    /** Everything {@code item} needs, one after another. */
    static String allNeeds(final List<StoreNeed> needs) {
        return needs.isEmpty() ? say(StoreTexts.NEEDS_NOTHING)
                : String.join(", ", needs.stream().map(need -> say(need.word())).toList());
    }

    /** What is said under {@code item}'s name where the network's own suggestions are: why, or its kind. */
    static String why(final Item item) {
        return say(suits(item, item.kind().word()));
    }

    /** What is said under the kind of {@code item} on its own page: why it suits the network, or where it is from. */
    static String from(final Item item) {
        return say(suits(item, FROM_THE_MIRROR));
    }

    private static TextKey suits(final Item item, final TextKey otherwise) {
        if (!item.suits() || item.app() == null) {
            return otherwise;
        }
        return switch (item.app()) {
            case CRYPTO_WALLET -> POOL_PAYS;
            case SOUNDFOUNDRY -> HAS_SONGS;
            case MESSENGER -> THEY_TALK;
            default -> otherwise;
        };
    }

    /** What stands where the list would, when it has nothing: which list it is says why. */
    static String nothing(final StoreState at, final boolean mirror) {
        if (!mirror) {
            return say(MobileTexts.MIRROR_OUT_OF_REACH);
        }
        return say(switch (at.search().isEmpty() ? at.tab() : StoreState.Tab.SEARCH) {
            case GAMES -> NO_GAMES;
            case UPDATES -> UP_TO_DATE;
            case SEARCH -> NOT_FOUND;
            default -> NONE;
        });
    }
}
