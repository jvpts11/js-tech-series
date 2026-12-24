/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.api.machine.IComputer;
import dev.jstech.computers.api.machine.IProgramWork;
import dev.jstech.computers.api.web.IProgramSite;
import dev.jstech.computers.api.web.WebAnswer;
import dev.jstech.computers.api.web.WebQuestion;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.RamLedger;
import dev.jstech.computers.vm.program.HttpDelivery;
import dev.jstech.core.util.DeclarationError;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * What the programs of other mods do on the server (computers/docs/design/api.md): the work each does on the computers
 * it is installed on, and the site it keeps there. This mod's own programs do theirs in classes of their own.
 */
public final class BroughtWork {

    private static final Map<ResourceLocation, IProgramWork> WORK = new LinkedHashMap<>();
    private static final Map<ResourceLocation, IProgramSite> SITES = new LinkedHashMap<>();

    static {
        BuiltInSites.register(BroughtWork::answer);
    }

    private BroughtWork() {
    }

    /** Says what the program under that id does on the computers that have it. */
    public static void work(final ResourceLocation program, final IProgramWork work) {
        declare(WORK, program, work, "work");
    }

    /** Says what site the program under that id keeps on the computers that have it. */
    public static void site(final ResourceLocation program, final IProgramSite site) {
        declare(SITES, program, site, "site");
    }

    /** One tick of every work whose program is on that machine, while its system is up. */
    public static void tick(final IOsHost host) {
        if (WORK.isEmpty() || !host.isRunning()) {
            return;
        }
        final IComputer computer = OpenComputer.of(host).orElse(null);
        if (computer == null || !computer.ready()) {
            return;
        }
        WORK.forEach((program, work) -> {
            if (works(host, computer, program)) {
                host.asItself(() -> {
                    work.tick(computer);
                    return null;
                });
            }
        });
    }

    /** Puts what each work on that machine holds of its memory into its ledger. */
    public static void weigh(final IOsHost host, final RamLedger ledger) {
        if (WORK.isEmpty()) {
            return;
        }
        OpenComputer.of(host).ifPresent(computer -> WORK.forEach((program, work) -> {
            final int held = works(host, computer, program) ? work.memoryMb(computer) : 0;
            if (held > 0) {
                ledger.add(OsRegistry.getProgram(program).displayName(), held, RamLedger.Kind.PROCESS,
                        program.toString());
            }
        }));
    }

    /* Installed there, and not ended for its memory or by a signal in this run of the machine. */
    private static boolean works(final IOsHost host, final IComputer computer, final ResourceLocation program) {
        return !host.serviceEnded(program) && computer.hasProgram(program);
    }

    @Nullable
    private static HttpDelivery answer(final ServerLevel level, final NetworkHosts.Host host, final int port,
                                       final String method, final String target, final List<String> headers,
                                       final String body) {
        final IComputer computer = SITES.isEmpty() || host.guest() != null ? null
                : host.machineHost().flatMap(OpenComputer::of).orElse(null);
        if (computer == null || !computer.ready()) {
            return null;
        }
        final WebQuestion question = new WebQuestion(method, target, headers, body, port);
        for (final Map.Entry<ResourceLocation, IProgramSite> each : SITES.entrySet()) {
            final Optional<WebAnswer> answered = computer.hasProgram(each.getKey())
                    ? each.getValue().answer(computer, question) : Optional.empty();
            if (answered.isPresent()) {
                return new HttpDelivery(answered.get().status(), answered.get().headers(), answered.get().body());
            }
        }
        return null;
    }

    private static <T> void declare(final Map<ResourceLocation, T> into, final ResourceLocation program, final T what,
                                    final String name) {
        if (OsRegistry.isFrozen()) {
            throw DeclarationError.of(program.getNamespace(), "the " + name + " of " + program,
                    "is declared after the game has loaded", "declare it from the register event");
        }
        if (into.putIfAbsent(program, what) != null) {
            throw DeclarationError.of(program.getNamespace(), "the " + name + " of " + program, "is declared twice",
                    "declare it once, under its program's id");
        }
    }
}
