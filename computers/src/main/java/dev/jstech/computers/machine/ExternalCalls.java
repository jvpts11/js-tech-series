/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.integration.IForeignGrid;
import dev.jstech.computers.integration.ae2.Ae2Computers;
import dev.jstech.computers.integration.computercraft.ComputerCraftIntegration;
import dev.jstech.computers.integration.create.CreateComputers;
import dev.jstech.computers.integration.refined.RefinedComputers;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.vm.program.Halt;
import dev.jstech.computers.vm.program.Values;
import dev.jstech.computers.vm.system.MemberId;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.function.Function;

/**
 * The calls a program makes into the other mods of the {@code External} namespaces (computers/docs/SIGMA.md,
 * "Namespaces"): whether each mod is installed ({@code Create.Present}), and Applied Energistics 2's ME system and
 * Refined Storage's network as the machine's network reaches them through a Network Bridge
 * ({@code MeNetwork.Nearest().Count("iron_ingot")}). The other network is found again at each call, and a call into a
 * mod that is not installed, or a network no bridge reaches, stops the program, saying why.
 */
@TextHolder
final class ExternalCalls {

    private static final String STRING = "string";
    private static final String INT = "int";
    private static final String ITEM = "Item";
    private static final String AMOUNT = "Amount";
    private static final Mod AE2 = new Mod("MeNetwork", "MeStack", "CraftJob", IForeignGrid.AE2,
            "Applied Energistics 2", Ae2Computers::on);
    private static final Mod REFINED = new Mod("RsNetwork", "RsStack", "RsCraftJob", IForeignGrid.REFINED,
            "Refined Storage", RefinedComputers::on);

    static final TextKey NOT_INSTALLED = TextKey.of("jsc.service.external.not_installed",
            "%s is not installed in this world");
    static final TextKey NO_GRID = TextKey.of("jsc.service.external.no_grid",
            "no Network Bridge joins this machine's network to %s");
    static final TextKey NO_ITEM = TextKey.of("jsc.service.external.no_item",
            "'%s' names no item, fluid or chemical");
    static final TextKey JOB_FORGOTTEN = TextKey.of("jsc.service.external.job_forgotten",
            "this machine no longer follows that craft");

    private ExternalCalls() {
    }

    static void bind(final Map<MemberId, MachineCalls.Binding<?>> bindings) {
        present(bindings, "Create", CreateComputers::on);
        present(bindings, "ComputerCraft", ComputerCraftIntegration::isLoaded);
        grid(bindings, AE2);
        grid(bindings, REFINED);
        MachineCalls.bind(bindings, MachineServices::devices, AE2.type(), "CraftingCpus",
                (devices, call, target, arguments, line) -> {
                    final Values.ListValue all = new Values.ListValue();
                    for (final IForeignGrid.Cpu cpu : reached(devices, AE2, line).cpus()) {
                        final Values.Obj made = new Values.Obj("MeCpu");
                        made.set("Name", cpu.name());
                        made.set("Busy", cpu.busy());
                        made.set("Bytes", cpu.bytes());
                        all.items().add(made);
                    }
                    return all;
                });
    }

    /** Stops a program that reaches into a mod not installed, saying which. */
    static void installed(final boolean on, final String mod, final int line) {
        if (!on) {
            throw new Halt(Halt.Reason.REFUSED, line, NOT_INSTALLED.with(mod));
        }
    }

    private static void present(final Map<MemberId, MachineCalls.Binding<?>> bindings, final String owner,
                                final BooleanSupplier on) {
        // Asked of any machine: a server in a rack reaches no device of its own and still knows what is installed.
        MachineCalls.bind(bindings, Function.identity(), owner, "Present",
                (services, call, target, arguments, line) -> on.getAsBoolean());
    }

    private static void grid(final Map<MemberId, MachineCalls.Binding<?>> bindings, final Mod mod) {
        present(bindings, mod.type(), mod.on());
        MachineCalls.bind(bindings, MachineServices::devices, mod.type(), "Nearest",
                (devices, call, target, arguments, line) -> {
                    installed(mod.on().getAsBoolean(), mod.name(), line);
                    return devices.grid(mod.id()) == null ? null : new Values.Obj(mod.type());
                });
        MachineCalls.bind(bindings, MachineServices::devices, mod.type(), "Count",
                (devices, call, target, arguments, line) -> reached(devices, mod, line).held()
                        .getOrDefault(key(arguments, line), 0L), STRING);
        MachineCalls.bind(bindings, MachineServices::devices, mod.type(), "Items",
                (devices, call, target, arguments, line) -> {
                    final Values.ListValue all = new Values.ListValue();
                    for (final Map.Entry<StorageKey, Long> held : reached(devices, mod, line).held().entrySet()) {
                        final Values.Obj made = new Values.Obj(mod.stack());
                        made.set(ITEM, held.getKey().registryId().toString());
                        made.set(AMOUNT, held.getValue());
                        all.items().add(made);
                    }
                    return all;
                });
        MachineCalls.bind(bindings, MachineServices::devices, mod.type(), "Craft",
                (devices, call, target, arguments, line) -> {
                    final IForeignGrid grid = reached(devices, mod, line);
                    final StorageKey key = key(arguments, line);
                    final long amount = number(arguments, 1);
                    final IForeignGrid.Job job = grid.craft(key, amount);
                    if (job == null) {
                        return null;
                    }
                    final Values.Obj made = new Values.Obj(mod.job());
                    made.set("Id", devices.remember(job));
                    made.set(ITEM, key.registryId().toString());
                    made.set(AMOUNT, amount);
                    return made;
                }, STRING, INT);
        MachineCalls.bind(bindings, MachineServices::devices, mod.type(), "Insert",
                (devices, call, target, arguments, line) -> (int) reached(devices, mod, line)
                        .give(key(arguments, line), number(arguments, 1)), STRING, INT);
        MachineCalls.bind(bindings, MachineServices::devices, mod.type(), "Extract",
                (devices, call, target, arguments, line) -> (int) reached(devices, mod, line)
                        .take(key(arguments, line), number(arguments, 1)), STRING, INT);
        MachineCalls.bind(bindings, MachineServices::devices, mod.type(), "Energy",
                (devices, call, target, arguments, line) -> reached(devices, mod, line).energy());
        MachineCalls.bind(bindings, MachineServices::devices, mod.job(), "Done",
                (devices, call, target, arguments, line) -> job(devices, target, line).done());
        MachineCalls.bind(bindings, MachineServices::devices, mod.job(), "Brought",
                (devices, call, target, arguments, line) -> job(devices, target, line).brought());
        MachineCalls.bind(bindings, MachineServices::devices, mod.job(), "Failure",
                (devices, call, target, arguments, line) -> job(devices, target, line).failure());
    }

    private static IForeignGrid reached(final DeviceService devices, final Mod mod, final int line) {
        installed(mod.on().getAsBoolean(), mod.name(), line);
        final IForeignGrid grid = devices.grid(mod.id());
        if (grid == null) {
            throw new Halt(Halt.Reason.NO_OBJECT, line, NO_GRID.with(mod.name()));
        }
        return grid;
    }

    private static IForeignGrid.Job job(final DeviceService devices, final Object target, final int line) {
        final IForeignGrid.Job job = target instanceof Values.Obj held && held.get("Id") instanceof Number id
                ? devices.job(id.longValue()) : null;
        if (job == null) {
            throw new Halt(Halt.Reason.NO_OBJECT, line, JOB_FORGOTTEN.text());
        }
        return job;
    }

    private static StorageKey key(final Object[] arguments, final int line) {
        final String named = arguments.length == 0 ? "" : String.valueOf(arguments[0]);
        final StorageKey key = StorageKey.byName(named);
        if (key == null) {
            throw new Halt(Halt.Reason.OUT_OF_RANGE, line, NO_ITEM.with(named));
        }
        return key;
    }

    private static long number(final Object[] arguments, final int at) {
        return arguments.length > at && arguments[at] instanceof Number value ? Math.max(0L, value.longValue()) : 0L;
    }

    /** One other mod's storage network as programs see it: its types, its id among the bridges, its name. */
    private record Mod(String type, String stack, String job, String id, String name, BooleanSupplier on) {
    }
}
