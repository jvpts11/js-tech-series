/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.contraption;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Which of a contraption's rules hold already, so each acts once as it comes to and not again while it goes on. */
public final class RuleMemory {

    private final Set<ContraptionRule> holding = new HashSet<>();

    /** What the rules that begin to hold with these readings set, in the rules' order. */
    public List<ContraptionRule.Act> due(final List<ContraptionRule> rules, final Map<String, Integer> readings) {
        final List<ContraptionRule.Act> out = new ArrayList<>();
        final Set<ContraptionRule> now = new HashSet<>();
        for (final ContraptionRule rule : rules) {
            if (rule.on() && rule.holds(readings)) {
                now.add(rule);
                if (!this.holding.contains(rule)) {
                    out.addAll(rule.acts());
                }
            }
        }
        this.holding.clear();
        this.holding.addAll(now);
        return out;
    }
}
