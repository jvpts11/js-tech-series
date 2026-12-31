/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.contraption;

import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * A contraption's rules written as a Sigma script, for a computer aboard to do them on its own, or for a player to go
 * on from where the rules stop.
 */
public final class ContraptionSigma {

    private static final String INDENT = "        ";
    private static final String QUOTE = "\"";

    private ContraptionSigma() {
    }

    /**
     * The script.
     *
     * @param name  what the contraption is called
     * @param names each thing's name as its interface answers to it, by the id the rules have it under
     */
    public static String write(final String name, final List<ContraptionRule> rules, final Map<String, String> names) {
        final List<ContraptionRule> done = rules.stream().filter(ContraptionRule::on).toList();
        final StringBuilder out = new StringBuilder("using System.*;\nusing System.IO.*;\nusing System.Execution.*;\n");
        if (done.stream().anyMatch(ContraptionSigma::turns)) {
            out.append("using External.Create.*;\n");
        }
        out.append("\nnamespace Contraptions;\n\n// What ").append(name.replaceAll("[\\r\\n]", " "))
                .append(" does by itself. Run it on a computer aboard.\nclass Rules : IScript\n{\n    int ticks = 0;\n");
        for (int i = 0; i < done.size(); i++) {
            out.append("    bool held").append(i + 1).append(" = false;\n");
        }
        out.append("\n    public void OnInit() { }\n\n    public void OnTick()\n    {\n        ticks++;\n")
                .append("        if (ticks % 20 != 0) { return; }\n");
        for (int i = 0; i < done.size(); i++) {
            final ContraptionRule rule = done.get(i);
            final int n = i + 1;
            out.append(INDENT).append("bool now").append(n).append(" = ").append(reading(rule, names)).append(";\n")
                    .append(INDENT).append("if (now").append(n).append(" && !held").append(n).append(")\n")
                    .append(INDENT).append("{\n");
            for (final ContraptionRule.Act act : rule.acts()) {
                out.append(INDENT).append("    ").append(turns(act.thing()) ? "Turn(" : "Give(")
                        .append(quoted(names.getOrDefault(act.thing(), bare(act.thing())))).append(", ")
                        .append(act.value()).append(");\n");
            }
            out.append(INDENT).append("}\n").append(INDENT).append("held").append(n).append(" = now").append(n)
                    .append(";\n");
        }
        out.append("    }\n\n    public void OnDestroy() { }\n\n    int Level(string name)\n    {\n")
                .append("        Redstone one = Redstone.Named(name);\n        return one == null ? 0 : one.Level();\n")
                .append("    }\n\n    void Give(string name, int strength)\n    {\n")
                .append("        Redstone one = Redstone.Named(name);\n")
                .append("        if (one != null) { one.Out(strength); }\n    }\n");
        if (done.stream().anyMatch(ContraptionSigma::turns)) {
            out.append("\n    double Speed(string name)\n    {\n        Rotation one = Rotation.Named(name);\n")
                    .append("        return one == null ? 0 : one.Speed;\n    }\n")
                    .append("\n    double Stress(string name)\n    {\n        Rotation one = Rotation.Named(name);\n")
                    .append("        if (one == null || one.Capacity == 0) { return 0; }\n")
                    .append("        return one.Stress * 100 / one.Capacity;\n    }\n")
                    .append("\n    void Turn(string name, int speed)\n    {\n")
                    .append("        Rotation one = Rotation.Named(name);\n")
                    .append("        if (one != null) { one.Drive(speed, one.Capacity); }\n    }\n");
        }
        return out.append("}\n").toString();
    }

    private static boolean turns(final ContraptionRule rule) {
        return rule.subject().equals(ContraptionRule.STRESS) || turns(rule.subject())
                || rule.acts().stream().anyMatch(act -> turns(act.thing()));
    }

    private static boolean turns(final String thing) {
        return thing.startsWith("rotation/");
    }

    private static String bare(final String thing) {
        return thing.substring(thing.indexOf('/') + 1);
    }

    private static String quoted(final String words) {
        return QUOTE + words.replace("\\", "\\\\").replace(QUOTE, "\\" + QUOTE) + QUOTE;
    }

    private static String reading(final ContraptionRule rule, final Map<String, String> names) {
        final String sign = switch (rule.test()) {
            case UNDER -> " < ";
            case OVER -> " > ";
            case EXACTLY -> " == ";
        };
        return switch (rule.subject()) {
            case ContraptionRule.HEIGHT -> "Navigation.Altitude" + sign + rule.value();
            case ContraptionRule.SPEED -> "Navigation.Speed" + sign + rule.value();
            case ContraptionRule.STRESS -> names.keySet().stream().filter(ContraptionSigma::turns).sorted().findFirst()
                    .map(one -> "Stress(" + quoted(names.get(one)) + ")" + sign + rule.value()).orElse("false");
            // How much it carries only the network counts: the rule is there, and never holds.
            case ContraptionRule.LOAD -> "false /* " + rule.subject().toLowerCase(Locale.ROOT) + sign + rule.value()
                    + " */";
            default -> (turns(rule.subject()) ? "Speed(" : "Level(") + quoted(names.getOrDefault(rule.subject(),
                    bare(rule.subject()))) + ")" + sign + rule.value();
        };
    }
}
