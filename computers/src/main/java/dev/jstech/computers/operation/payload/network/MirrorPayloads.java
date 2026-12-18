/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.network;

import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.client.os.MirrorServerApp;
import dev.jstech.computers.client.os.SoftwareSourcesApp;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.mirror.MirrorAdmin;
import dev.jstech.computers.mirror.MirrorChange;
import dev.jstech.computers.mirror.MirrorChoices;
import dev.jstech.computers.mirror.MirrorJobs;
import dev.jstech.computers.mirror.MirrorRepositories;
import dev.jstech.computers.mirror.MirrorRepository;
import dev.jstech.computers.mirror.MirrorServers;
import dev.jstech.computers.mirror.SourcesLists;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.os.PackageManagerKind;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/** The Mirror Server program on the server (computers/docs/design/internet.md): what its window asks and does. */
public final class MirrorPayloads {

    /* apt's sources list, which Mint's Software Sources writes. */
    private static final String APT_SOURCES = SourcesLists.fileOf(PackageManagerKind.APT, Platform.LINUX);

    private MirrorPayloads() {
    }

    /** Registers the payloads this class handles. */
    public static void register(final PayloadRegistrar registrar) {
        ComputerAccess.accept(registrar, MirrorPayload.Ask.TYPE, MirrorPayload.Ask.STREAM_CODEC,
                ComputerAccess.machine(MirrorPayload.Ask::hostPos), (p, player, level) -> view(p.hostPos(), player,
                        level));
        ComputerAccess.accept(registrar, MirrorPayload.Expand.TYPE, MirrorPayload.Expand.STREAM_CODEC,
                ComputerAccess.machine(MirrorPayload.Expand::hostPos), MirrorPayloads::expand);
        ComputerAccess.accept(registrar, MirrorPayload.OffersAsk.TYPE, MirrorPayload.OffersAsk.STREAM_CODEC,
                ComputerAccess.machine(MirrorPayload.OffersAsk::hostPos), MirrorPayloads::offers);
        ComputerAccess.accept(registrar, MirrorPayload.Act.TYPE, MirrorPayload.Act.STREAM_CODEC,
                ComputerAccess.machine(MirrorPayload.Act::hostPos), MirrorPayloads::act);
        registrar.playToClient(MirrorPayload.View.TYPE, MirrorPayload.View.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> MirrorServerApp.acceptView(payload)));
        registrar.playToClient(MirrorPayload.Missing.TYPE, MirrorPayload.Missing.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> MirrorServerApp.acceptMissing(payload)));
        registrar.playToClient(MirrorPayload.Offers.TYPE, MirrorPayload.Offers.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> MirrorServerApp.acceptOffers(payload)));
        ComputerAccess.accept(registrar, SourcesPayload.Ask.TYPE, SourcesPayload.Ask.STREAM_CODEC,
                ComputerAccess.machine(SourcesPayload.Ask::hostPos), (p, player, level) -> sources(p.hostPos(),
                        player, level));
        ComputerAccess.accept(registrar, SourcesPayload.Choose.TYPE, SourcesPayload.Choose.STREAM_CODEC,
                ComputerAccess.machine(SourcesPayload.Choose::hostPos), MirrorPayloads::choose);
        registrar.playToClient(SourcesPayload.View.TYPE, SourcesPayload.View.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> SoftwareSourcesApp.acceptView(payload)));
    }

    /* Mint's sources on {@code host} and the mirrors it can choose, sent to {@code player}. */
    private static void sources(final IHostAddress host, final ServerPlayer player, final ServerLevel level) {
        if (!(Hosts.at(level, host) instanceof AbstractComputerBlockEntity machine)
                || !(machine instanceof IComputerTerminalHost terminal)) {
            return;
        }
        final MirrorChoices.State now = MirrorChoices.current(new ServerCliComputer(terminal, level), APT_SOURCES);
        final List<SourcesPayload.Choice> choices = new ArrayList<>();
        for (final MirrorChoices.Choice choice : MirrorChoices.of(level, machine.networkUuid(),
                MirrorRepositories.MINT)) {
            choices.add(new SourcesPayload.Choice(choice.address(), choice.where(), choice.percent(),
                    choice.pingMs()));
        }
        PacketDistributor.sendToPlayer(player, new SourcesPayload.View(host, now.main(), now.base(),
                now.sourceCode(), now.debug(), choices));
    }

    private static void choose(final SourcesPayload.Choose payload, final ServerPlayer player,
                               final ServerLevel level) {
        if (!(Hosts.at(level, payload.hostPos()) instanceof IComputerTerminalHost terminal)) {
            return;
        }
        final ServerCliComputer shell = new ServerCliComputer(terminal, level);
        final MirrorChoices.State now = MirrorChoices.current(shell, APT_SOURCES);
        final boolean on = payload.address().equalsIgnoreCase("yes");
        final MirrorChoices.State next = switch (payload.line()) {
            case SourcesPayload.SOURCE_CODE -> new MirrorChoices.State(now.main(), now.base(), on, now.debug());
            case SourcesPayload.DEBUG -> new MirrorChoices.State(now.main(), now.base(), now.sourceCode(), on);
            default -> now.with(payload.line(), payload.address());
        };
        MirrorChoices.write(shell, APT_SOURCES, next);
        sources(payload.hostPos(), player, level);
    }

    /** The mirror on {@code host} as its window shows it, or one that serves nothing when it runs no Mirror Server. */
    public static MirrorPayload.View viewOf(final ServerLevel level, final IHostAddress host) {
        final Optional<MirrorServers.Served> served = served(level, host);
        if (served.isEmpty()) {
            return new MirrorPayload.View(host, false, "", "", "", List.of(), change(MirrorChange.NONE),
                    MirrorPayload.Job.NONE, "", MirrorPayload.Tape.NONE);
        }
        final MirrorAdmin.View view = MirrorAdmin.view(level, served.get());
        final List<MirrorPayload.Repo> repos = new ArrayList<>();
        for (final MirrorAdmin.RepoRow row : view.repositories()) {
            repos.add(new MirrorPayload.Repo(row.repository().id(), row.repository().name(),
                    row.repository().kind().id(), row.held(), row.total(), row.from().how().id(),
                    row.from().from()));
        }
        final MirrorJobs.Progress job = view.job();
        final MirrorAdmin.TapeFind tape = view.tape();
        return new MirrorPayload.View(host, true, view.address(), view.hostname(), view.ipv4(), repos,
                change(view.last()), job == null ? MirrorPayload.Job.NONE : new MirrorPayload.Job(
                        job.repository().name(), job.done(), job.total(), job.current(), job.how().id(),
                        job.from()), view.upstream(), tape == null ? MirrorPayload.Tape.NONE : new MirrorPayload.Tape(
                        tape.label(), tape.slot(), tape.repository().id(), tape.repository().name(),
                        MirrorRepositories.catalogue(tape.repository()).size()));
    }

    private static void view(final IHostAddress host, final ServerPlayer player, final ServerLevel level) {
        PacketDistributor.sendToPlayer(player, viewOf(level, host));
    }

    private static void expand(final MirrorPayload.Expand payload, final ServerPlayer player,
                               final ServerLevel level) {
        final Optional<MirrorServers.Served> served = served(level, payload.hostPos());
        final Optional<MirrorRepository> repository = MirrorRepositories.byId(payload.repository());
        if (served.isEmpty() || repository.isEmpty()) {
            return;
        }
        final MirrorAdmin.Missing missing = MirrorAdmin.missing(level, served.get(), repository.get());
        final List<MirrorPayload.Row> rows = new ArrayList<>();
        for (final MirrorAdmin.MissingRow row : missing.rows()) {
            rows.add(new MirrorPayload.Row(row.entry().name(), row.entry().version(), row.entry().section(),
                    row.entry().sizeMb(), row.where()));
        }
        PacketDistributor.sendToPlayer(player, new MirrorPayload.Missing(payload.hostPos(), payload.repository(),
                missing.missing(), missing.total(), missing.syncable(), missing.syncFrom(), rows));
    }

    private static void offers(final MirrorPayload.OffersAsk payload, final ServerPlayer player,
                               final ServerLevel level) {
        final Optional<MirrorServers.Served> served = served(level, payload.hostPos());
        final Optional<MirrorRepository> repository = MirrorRepositories.byId(payload.repository());
        if (served.isEmpty() || repository.isEmpty()) {
            return;
        }
        final MirrorAdmin.Offers offers = MirrorAdmin.offers(level, served.get(), repository.get());
        final List<MirrorPayload.Counted> computers = new ArrayList<>();
        for (final MirrorAdmin.Counted computer : offers.computers()) {
            computers.add(counted(computer));
        }
        PacketDistributor.sendToPlayer(player, new MirrorPayload.Offers(payload.hostPos(), payload.repository(),
                offers.drive() == null ? MirrorPayload.Counted.NONE : counted(offers.drive()), computers,
                offers.held(), offers.total()));
    }

    private static void act(final MirrorPayload.Act payload, final ServerPlayer player, final ServerLevel level) {
        final Optional<MirrorServers.Served> served = served(level, payload.hostPos());
        if (served.isEmpty()) {
            return;
        }
        final Optional<MirrorRepository> repository = MirrorRepositories.byId(payload.repository());
        switch (payload.action()) {
            case MirrorPayload.UPLOAD_MEDIUM -> repository.ifPresent(r -> MirrorAdmin.uploadMedium(level,
                    served.get(), r));
            case MirrorPayload.UPLOAD_COMPUTER -> repository.ifPresent(r -> MirrorAdmin.uploadComputer(level,
                    served.get(), r, payload.argument()));
            case MirrorPayload.SYNC_MISSING -> repository.ifPresent(r -> MirrorAdmin.syncMissing(level,
                    served.get(), r));
            case MirrorPayload.SYNC_FROM -> MirrorAdmin.syncFrom(level, served.get(), payload.argument());
            case MirrorPayload.SYNC_NOW -> MirrorAdmin.syncNow(level, served.get());
            case MirrorPayload.CANCEL -> MirrorJobs.cancel(served.get().machine());
            case MirrorPayload.RESTORE -> MirrorAdmin.restore(level, served.get());
            case MirrorPayload.NEW_REPO -> {
                final String[] parts = payload.argument().split("\n", 2);
                MirrorAdmin.newRepository(level, served.get(), payload.repository(), parts[0],
                        parts.length < 2 || !parts[1].trim().equalsIgnoreCase("no"));
            }
            default -> {
                return;
            }
        }
        view(payload.hostPos(), player, level);
    }

    private static Optional<MirrorServers.Served> served(final ServerLevel level, final IHostAddress host) {
        return Hosts.at(level, host) instanceof AbstractComputerBlockEntity machine
                ? MirrorAdmin.servedBy(level, machine) : Optional.empty();
    }

    private static MirrorPayload.Change change(final MirrorChange change) {
        return new MirrorPayload.Change(change.day(), change.minutes(), change.count(), change.how().id(),
                change.from());
    }

    private static MirrorPayload.Counted counted(final MirrorAdmin.Counted counted) {
        return new MirrorPayload.Counted(counted.label(), counted.carried(), counted.fresh(), counted.freshMb());
    }
}
