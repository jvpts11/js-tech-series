/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.os;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/** What the Network Interactor's request window says. */
@TextHolder
final class InteractorRequestTexts {

    static final TextKey SEVERAL = TextKey.of("jsc.interactor.request.several", "Request %s items");
    static final TextKey FREE = TextKey.of("jsc.interactor.request.free", "%s free");
    static final TextKey FREE_LOCKED = TextKey.of("jsc.interactor.request.free_locked", "%s free, %s locked");
    static final TextKey FREE_ON = TextKey.of("jsc.interactor.request.free_on", "%s free on %s");
    static final TextKey HERE = TextKey.of("jsc.interactor.request.here", "%s on this computer");
    static final TextKey TAKE = TextKey.of("jsc.interactor.request.take", "Take");
    static final TextKey CRAFT = TextKey.of("jsc.interactor.request.craft", "Craft");
    static final TextKey LOCK = TextKey.of("jsc.interactor.request.lock", "Lock");
    static final TextKey CRAFT_THERE = TextKey.of("jsc.interactor.request.craft_there", "Craft there");
    static final TextKey SEND = TextKey.of("jsc.interactor.request.send", "Send ours");
    static final TextKey TO_INVENTORY = TextKey.of("jsc.interactor.request.to_inventory", "To inventory");
    static final TextKey TO_NETWORK = TextKey.of("jsc.interactor.request.to_network", "To network");
    static final TextKey TAKE_N = TextKey.of("jsc.interactor.request.take_n", "Take %s");
    static final TextKey LOCK_N = TextKey.of("jsc.interactor.request.lock_n", "Lock %s");
    static final TextKey CRAFT_N = TextKey.of("jsc.interactor.request.craft_n", "Craft %s there");
    static final TextKey SEND_N = TextKey.of("jsc.interactor.request.send_n", "Send %s");
    static final TextKey PUT_N = TextKey.of("jsc.interactor.request.put_n", "Move %s");
    static final TextKey HALF = TextKey.of("jsc.interactor.request.half", "Half");
    static final TextKey MAX = TextKey.of("jsc.interactor.request.max", "Max");
    static final TextKey ONE_STACK = TextKey.of("jsc.interactor.request.one_stack", "= 1 stack");
    static final TextKey STACKS = TextKey.of("jsc.interactor.request.stacks", "= %s stacks");
    static final TextKey STACKS_AND = TextKey.of("jsc.interactor.request.stacks_and", "= %s x %s + %s");
    static final TextKey EACH = TextKey.of("jsc.interactor.request.each", "of each");
    static final TextKey PULL_FROM = TextKey.of("jsc.interactor.request.pull_from", "PULL FROM");
    static final TextKey FROM = TextKey.of("jsc.interactor.request.from", "FROM %s");
    static final TextKey BEST_WAY = TextKey.of("jsc.interactor.request.best_way", "The best way");
    static final TextKey THEY_CHOOSE = TextKey.of("jsc.interactor.request.they_choose", "They choose");
    static final TextKey ON_PORT = TextKey.of("jsc.interactor.request.on_port", "port %s");
    static final TextKey ANYWHERE = TextKey.of("jsc.interactor.request.anywhere", "From wherever each lies.");
    static final TextKey SEND_TO = TextKey.of("jsc.interactor.request.send_to", "SEND TO");
    static final TextKey INTO_MY_INVENTORY = TextKey.of("jsc.interactor.request.into_my_inventory",
            "And from there into my inventory");
    static final TextKey SHIFT_ENTER = TextKey.of("jsc.interactor.request.shift_enter", "Shift+Enter");
    static final TextKey PRIORITY = TextKey.of("jsc.interactor.request.priority", "PRIORITY");
    static final TextKey LOW = TextKey.of("jsc.interactor.request.low", "Low");
    static final TextKey MEDIUM = TextKey.of("jsc.interactor.request.medium", "Medium");
    static final TextKey HIGH = TextKey.of("jsc.interactor.request.high", "High");
    static final TextKey ARRIVES_ONE = TextKey.of("jsc.interactor.request.arrives_one", "Arrives in 1 second");
    static final TextKey ARRIVES = TextKey.of("jsc.interactor.request.arrives", "Arrives in %s seconds");
    static final TextKey SHORT = TextKey.of("jsc.interactor.request.short",
            "What is picked holds %s of the %s asked for");
    static final TextKey NO_PLACE = TextKey.of("jsc.interactor.request.no_place", "Pick a place to take it from");
    static final TextKey OVER = TextKey.of("jsc.interactor.request.over", "Over %s, %s of %s items a tick are in use");
    static final TextKey OVER_FREE = TextKey.of("jsc.interactor.request.over_free", "Over %s, up to %s items a tick");
    static final TextKey THROUGH = TextKey.of("jsc.interactor.request.through",
            "%s through %s, %s items a tick, arrives in %s s");
    static final TextKey THROUGH_ONLY = TextKey.of("jsc.interactor.request.through_only", "Asked over %s through %s");
    static final TextKey MAKES_NONE_FREE = TextKey.of("jsc.interactor.request.makes_none_free",
            "%s has none free now. It can make them with its own items, and they stay there.");
    static final TextKey THIS_NETWORK = TextKey.of("jsc.interactor.request.this_network", "This network");
    static final TextKey HOLDS_THEM = TextKey.of("jsc.interactor.request.holds_them",
            "Nothing else on the network takes them until you let go.");
    static final TextKey STAYS_THERE = TextKey.of("jsc.interactor.request.stays_there",
            "%s makes them with its own items, and they stay there.");
    static final TextKey GOES_OVER = TextKey.of("jsc.interactor.request.goes_over",
            "%s of ours are free. What %s has no room for comes back.");
    static final TextKey THEY_LET = TextKey.of("jsc.interactor.request.they_let", "WHAT THEY LET US DO");
    static final TextKey NOT_ALLOWED = TextKey.of("jsc.interactor.request.not_allowed",
            "%s does not let other networks do that. Ask its owner.");
    static final TextKey ALSO_IQL = TextKey.of("jsc.interactor.request.also_iql", "Also as IQL");
    static final TextKey COPIED = TextKey.of("jsc.interactor.request.copied", "Copied, to paste in any studio");
    static final TextKey COPIED_SHORT = TextKey.of("jsc.interactor.request.copied_short", "Copied");
    static final TextKey MORE = TextKey.of("jsc.interactor.request.more", "More");
    static final TextKey LET_GO = TextKey.of("jsc.interactor.request.let_go", "Let go of the %s locked");

    private InteractorRequestTexts() {
    }
}
