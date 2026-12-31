/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.database.DatabaseStore;
import dev.jstech.computers.mirror.MirrorAdmin;
import dev.jstech.computers.mirror.MirrorIndex;
import dev.jstech.computers.mirror.MirrorServers;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OpenBsdServices;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.ProgramKind;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.service.ServiceReport;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.computers.program.Programs;
import dev.jstech.core.text.CountText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;

/**
 * The roles of a Frames server, as its Manage Your Server lists them (computers/docs/design/operating-systems.md): what
 * the machine really does for others, read off it when it is asked. An engine of the network's makes it a database
 * server, a Mirror Server a mirror, a folder it shares a file server, and each program put in as a service is one too.
 */
@TextHolder
public final class ServerRoles {

    private static final TextKey DATABASE = TextKey.of("jsc.server.role.database", "Database Server");
    private static final TextKey MIRROR = TextKey.of("jsc.server.role.mirror", "Mirror Server");
    private static final TextKey FILES = TextKey.of("jsc.server.role.files", "File Server");
    private static final TextKey WEB = TextKey.of("jsc.server.role.web", "Web Server");
    private static final TextKey APPLICATION = TextKey.of("jsc.server.role.application", "Application Server");
    private static final TextKey MESSENGER = TextKey.of("jsc.server.role.messenger", "Messenger Server");
    private static final TextKey SOURCE = TextKey.of("jsc.server.role.source", "Source Code Server");
    private static final TextKey SHOP = TextKey.of("jsc.server.role.shop", "Shop Server");
    private static final TextKey MEDIA = TextKey.of("jsc.server.role.media", "Streaming Media Server");
    private static final TextKey MINING = TextKey.of("jsc.server.role.mining", "Mining Pool Server");
    private static final TextKey STAKING = TextKey.of("jsc.server.role.staking", "Staking Pool Server");
    private static final TextKey MODELS = TextKey.of("jsc.server.role.models", "Model Server");
    private static final TextKey BACKUP = TextKey.of("jsc.server.role.backup", "Backup Server");
    private static final TextKey AUTOMATION = TextKey.of("jsc.server.role.automation", "Automation Server");

    private static final CountText ENGINE = new CountText(
            TextKey.of("jsc.server.role.engine_one", "%s, one database"),
            TextKey.of("jsc.server.role.engine_many", "%s, %s databases"));
    private static final TextKey PACKAGES = TextKey.of("jsc.server.role.packages", "%s packages, %s GB");
    private static final CountText SHARED = new CountText(
            TextKey.of("jsc.server.role.shared_one", "One folder shared with the network"),
            TextKey.of("jsc.server.role.shared_many", "%s folders shared with the network"));
    private static final TextKey ON_PORT = TextKey.of("jsc.server.role.on_port", "%s on port %s");
    private static final TextKey RUNNING = TextKey.of("jsc.server.role.running", "%s, running");
    private static final TextKey STOPPED = TextKey.of("jsc.server.role.stopped", "%s, stopped");

    /* What the programs that serve others make of the machine they run on; one that is not here goes by its name. */
    private static final Map<String, TextKey> BY_PROGRAM = Map.ofEntries(Map.entry("mirror_server", MIRROR),
            Map.entry("messenger_service", MESSENGER), Map.entry("knothub", SOURCE), Map.entry("opensouk", SHOP),
            Map.entry("soundfoundry_server", MEDIA), Map.entry("mining_pool", MINING),
            Map.entry("staking_pool", STAKING), Map.entry("tensorserve", MODELS), Map.entry("vserve", MODELS),
            Map.entry("backup_service", BACKUP), Map.entry("automation_engine", AUTOMATION));
    /* The program each one is looked after with, where it has one with a window. */
    private static final Map<String, String> KEEPERS = Map.ofEntries(Map.entry("iqlengine", "isms"),
            Map.entry("nextgreiql", "nextgre_studio"), Map.entry("youriql", "youriql_workbench"),
            Map.entry("prophetdb", "prophet_console"), Map.entry("mirror_server", "mirror_server"),
            Map.entry("messenger_service", "messenger_service"), Map.entry("knothub", "knot"),
            Map.entry("opensouk", "shop_manager"), Map.entry("soundfoundry_server", "soundfoundry"),
            Map.entry("mining_pool", "mining_panel"), Map.entry("staking_pool", "staking_panel"),
            Map.entry("tensorserve", "neural_manager"), Map.entry("vserve", "neural_manager"),
            Map.entry("backup_service", "backup_console"), Map.entry("automation_engine", "automation_manager"));
    /* The Services window, which looks after everything that runs by itself. */
    private static final String SERVICES = "frames_services";
    private static final int MB_PER_GB = 1_024;

    private ServerRoles() {
    }

    /** What {@code machine} does for others: its engines, its services, its folders and what the player put on it. */
    public static List<Role> of(final IOsHost machine, final ServerLevel level) {
        final ComputerConsoleState console = machine.console();
        final List<Role> out = new ArrayList<>();
        if (console == null) {
            return out;
        }
        for (final ProgramSpec spec : OsRegistry.programs()) {
            if (spec.kind() == ProgramKind.NETWORK_ENGINE && console.isInstalled(spec.id().toString())) {
                final long held = databases(level, machine.networkUuid());
                final Text name = Text.literal(spec.displayName());
                out.add(new Role(spec.id().getPath(), DATABASE.text(), held == 1L ? ENGINE.one().with(name)
                        : ENGINE.many().with(name, held), keeper(console, spec)));
            }
        }
        for (final ProgramSpec spec : OpenBsdServices.installedServices(console)) {
            final TextKey role = BY_PROGRAM.get(spec.id().getPath());
            final Text name = Text.literal(spec.displayName());
            out.add(new Role(spec.id().getPath(), role == null ? name : role.text(), Programs.MIRROR_SERVER.equals(
                    spec.id()) ? mirrored(machine, level, name) : (machine.serviceRunning(spec) ? RUNNING : STOPPED)
                    .with(name), keeper(console, spec)));
        }
        final int shared = console.settings().shares().size();
        if (shared > 0) {
            out.add(new Role(Programs.FILES.getPath(), FILES.text(), SHARED.of(shared), Programs.FILES.getPath()));
        }
        for (final ServiceReport own : ServiceRunner.reports(machine)) {
            final Text name = Text.literal(own.unit().description());
            out.add(own.ports().isEmpty() ? new Role(SERVICES, APPLICATION.text(), (own.run().active() ? RUNNING
                    : STOPPED).with(name), SERVICES) : new Role("internet_expedition", WEB.text(),
                    ON_PORT.with(name, own.ports().getFirst()), SERVICES));
        }
        return out;
    }

    private static long databases(final ServerLevel level, final NetworkUuid network) {
        return network == null ? 0L : DatabaseStore.of(level.getServer()).on(network.value()).size();
    }

    /* How much of the software there is this mirror keeps, or that it is not up. */
    private static Text mirrored(final IOsHost machine, final ServerLevel level, final Text name) {
        final Optional<MirrorServers.Served> served = MirrorAdmin.servedBy(level, machine);
        if (served.isEmpty()) {
            return STOPPED.with(name);
        }
        final Collection<Map<String, MirrorIndex.Entry>> held = served.get().holdings(level).values();
        final long packages = held.stream().mapToLong(Map::size).sum();
        final long mb = held.stream().flatMap(one -> one.values().stream()).mapToLong(MirrorIndex.Entry::sizeMb).sum();
        return PACKAGES.with(packages, (mb + MB_PER_GB - 1) / MB_PER_GB);
    }

    /* The window that looks after a service: its own program's where that is on this machine too, or Services. */
    private static String keeper(final ComputerConsoleState console, final ProgramSpec spec) {
        final String own = KEEPERS.get(spec.id().getPath());
        return own != null && console.isInstalled(JsComputers.MODID + ":" + own) ? own : SERVICES;
    }

    /**
     * One role.
     *
     * @param program the program its picture is of
     * @param title   what it makes the machine
     * @param fact    what does it, and what it holds now
     * @param keeper  the program its window is opened to look after it
     */
    public record Role(String program, Text title, Text fact, String keeper) {
    }
}
