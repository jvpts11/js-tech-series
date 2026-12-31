/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.top500.Top500;
import dev.jstech.computers.vm.program.Values;
import dev.jstech.computers.vm.system.MemberId;
import dev.jstech.core.jstechseries.tier.Eras;
import dev.jstech.core.text.GameText;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Binds the supercomputers' calls a program makes (computers/docs/design/servers-and-racks.md): the server's TOP500
 * list, as its site shows it, and today's weather in words, as a portal's weather line says it.
 */
final class SupercomputerCalls {

    private SupercomputerCalls() {
    }

    static void bind(final Map<MemberId, MachineCalls.Binding<?>> bindings) {
        supercomputers(bindings, "Top500", (service, call, target, arguments, line) -> {
            final Values.ListValue all = new Values.ListValue();
            final List<Top500.Entry> ranked = service.top500();
            for (int i = 0; i < ranked.size(); i++) {
                all.items().add(entry(i + 1, ranked.get(i)));
            }
            return all;
        });
        supercomputers(bindings, "WeatherToday", (service, call, target, arguments, line) -> service.weatherToday());
    }

    private static void supercomputers(final Map<MemberId, MachineCalls.Binding<?>> bindings, final String name,
                                       final MachineCalls.IServiceFunction<SupercomputerService> function,
                                       final String... parameters) {
        MachineCalls.bind(bindings, MachineServices::supercomputers, "Supercomputers", name, function, parameters);
    }

    /* A line of the list as a program holds it: its rank, the system and whose it is, its size and its speed. */
    private static Values.Obj entry(final int rank, final Top500.Entry entry) {
        final Values.Obj made = new Values.Obj("Top500Entry");
        made.set("Rank", rank);
        made.set("System", entry.system());
        made.set("Owner", entry.owner());
        made.set("Network", entry.network());
        made.set("Nodes", entry.nodes());
        // Its name, as a page prints it; an era whose add-on is gone keeps the id it was measured with.
        made.set("Era", Eras.byId(entry.era()).map(era -> GameText.resolve(era.name())).orElse(entry.era()));
        made.set("Rmax", String.format(Locale.ROOT, "%.2f PF", entry.rmax() / 1e15));
        made.set("Power", String.format(Locale.ROOT, "%d kW", Math.round(entry.watts() / 1000.0)));
        return made;
    }
}
