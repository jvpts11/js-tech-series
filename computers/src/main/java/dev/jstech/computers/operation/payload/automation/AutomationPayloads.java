/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.automation;

import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.client.os.AutomationManagerApp;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.operation.payload.AutomationPayload;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.operation.payload.CreateAutomationJobPayload;
import dev.jstech.computers.operation.payload.JobActionPayload;
import dev.jstech.computers.operation.payload.RequestAutomationPayload;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.fs.DiskFiles;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.os.fs.StoredFile;
import dev.jstech.computers.program.IqlEngine;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.program.cli.CliTexts;
import dev.jstech.computers.program.iql.IqlDefinition;
import dev.jstech.computers.program.iql.IqlDuration;
import dev.jstech.computers.program.iql.IqlSavedObject;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import java.util.ArrayList;
import java.util.List;

import static dev.jstech.computers.operation.payload.network.NetworkLookup.resolveMainframe;
import static dev.jstech.computers.operation.payload.terminal.TerminalHosts.niHost;
import static dev.jstech.computers.operation.payload.terminal.TerminalHosts.shown;

/**
 * The Automation Manager's payloads: the jobs on the Mainframe, creating one and acting on one.
 */
public final class AutomationPayloads {

    /* One IQL word: no spaces, quotes or brackets, so it cannot change the statement it is spliced into. */
    private static final Pattern IQL_WORD = Pattern.compile("[A-Za-z0-9_:./#-]+");

    private AutomationPayloads() {
    }

    /** Registers the payloads this class handles. */
    public static void register(final PayloadRegistrar registrar) {
        ComputerAccess.accept(registrar, RequestAutomationPayload.TYPE, RequestAutomationPayload.STREAM_CODEC,
                ComputerAccess.machineOrFace(RequestAutomationPayload::host),
                AutomationPayloads::handleRequestAutomation);
        registrar.playToClient(AutomationPayload.TYPE, AutomationPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread(AutomationPayloads::handleAutomation));
        ComputerAccess.accept(registrar, CreateAutomationJobPayload.TYPE, CreateAutomationJobPayload.STREAM_CODEC,
                ComputerAccess.machine(CreateAutomationJobPayload::host), AutomationPayloads::handleCreateAutomationJob);
        ComputerAccess.accept(registrar, JobActionPayload.TYPE, JobActionPayload.STREAM_CODEC,
                ComputerAccess.machine(JobActionPayload::host), AutomationPayloads::handleJobAction);
    }

    private static void handleRequestAutomation(final RequestAutomationPayload payload, final ServerPlayer player,
                                                final ServerLevel level) {
        final var host = shown(level, payload.host());
        if (host != null && host.networkUuid() != null) {
            PacketDistributor.sendToPlayer(player,
                    buildAutomation(payload.host(), resolveMainframe(level, host.networkUuid())));
        }
    }

    private static void handleAutomation(final AutomationPayload payload, final Player player) {
        AutomationManagerApp.accept(payload);
    }

    private static AutomationPayload buildAutomation(final IHostAddress host, final MainframeBlockEntity mf) {
        if (mf == null) {
            return new AutomationPayload(host, false, AutomationPayload.NO_MAINFRAME.text(), List.of(),
                    List.of());
        }
        // Jobs are the Automation Engine's alone, whichever Network Operations Engine the network runs.
        final boolean online = mf.isAutomationEngineActive();
        // The engine goes by its program's name, which is data.
        final ProgramSpec engine = OsRegistry.getProgram(Programs.AUTOMATION_ENGINE);
        final Text label = mf.isAutomationEngineInstalled() && engine != null ? engine.name().text()
                : AutomationPayload.NO_ENGINE.text();
        final List<AutomationPayload.JobRow> rows = new ArrayList<>();
        for (final var job : mf.iqlCatalog().ofType(
                IqlDefinition.ObjectType.JOB)) {
            if (rows.size() >= AutomationPayload.MAX_JOBS) {
                break;
            }
            rows.add(new AutomationPayload.JobRow(job.name(), inferJobType(job.body(), job.triggerKind(),
                    job.triggerSpec()),
                    triggerSummary(job.triggerKind(), job.triggerSpec()), mf.isJobPaused(job.name())));
        }
        // The .iql scripts saved on the Mainframe's system disk, so an IQL-Script job can pick one.
        // Every script on it, in whatever folder: a listing of one folder would show only those at its root.
        final List<String> files = new ArrayList<>();
        final ItemStack sysDisk = mf.systemDisk();
        if (!sysDisk.isEmpty()) {
            for (final StoredFile file : DiskFiles.of(sysDisk).files().values()) {
                if (file.type() == FileType.IQL && files.size() < AutomationPayload.MAX_FILES) {
                    files.add(file.path());
                }
            }
        }
        return new AutomationPayload(host, online, label, rows, files);
    }

    private static Text inferJobType(final String body,
            final IqlDefinition.TriggerKind kind, final String spec) {
        final String b = body.trim().toUpperCase(Locale.ROOT);
        if (b.startsWith("MOVE")) {
            return AutomationPayload.PERIODIC_MOVE.text();
        }
        // A craft fired by what a forecasting model predicts is predictive autocrafting.
        if (b.startsWith("CRAFT") && kind == IqlDefinition.TriggerKind.WHEN
                && spec.trim().toLowerCase(Locale.ROOT).startsWith("forecast(")) {
            return AutomationPayload.FORECAST.text();
        }
        if (b.startsWith("CRAFT")) {
            return (kind == IqlDefinition.TriggerKind.WHEN ? AutomationPayload.RESTOCK_BELOW
                    : AutomationPayload.BATCH_CRAFT).text();
        }
        return AutomationPayload.CUSTOM.text();
    }

    /* A trigger is shown as its own clause, which is the query language's words; only "manual" is the game's. */
    private static Text triggerSummary(
            final IqlDefinition.TriggerKind kind,
            final String spec) {
        return switch (kind) {
            case EVERY -> Text.literal("every " + spec);
            case WHEN -> Text.literal(spec);
            default -> AutomationPayload.MANUAL.text();
        };
    }

    private static void handleCreateAutomationJob(final CreateAutomationJobPayload payload, final ServerPlayer player,
                                                  final ServerLevel level) {
        final MainframeBlockEntity mf = mainframeOf(player, level, payload.host(), payload.monitorPos());
        if (mf == null) {
            return;
        }
        if (!mf.isAutomationEngineInstalled()) {
            jobError(player, IqlEngine.JOBS_NEED_AUTOMATION.text());
            return;
        }
        final var def = compileJob(player, mf, payload);
        if (def != null) {
            // A job made again under a name it had starts afresh, as one deleted and made would: not paused, its
            // trigger armed from now.
            if (mf.iqlCatalog().put(IqlSavedObject.from(def))) {
                mf.restartJob(def.name());
            }
            mf.markIqlCatalogChanged();
            PacketDistributor.sendToPlayer(player, buildAutomation(payload.host(), mf));
        }
    }

    private static IqlDefinition compileJob(
            final ServerPlayer player, final MainframeBlockEntity mf, final CreateAutomationJobPayload p) {
        final String name = p.name().trim();
        if (name.isEmpty()) {
            jobError(player, CreateAutomationJobPayload.NEEDS_NAME.text());
            return null;
        }
        final String item = p.item().trim();
        final long amount = Math.max(1, p.amount());
        final var type = IqlDefinition.ObjectType.JOB;
        final var every = IqlDefinition.TriggerKind.EVERY;
        final var when = IqlDefinition.TriggerKind.WHEN;
        switch (p.jobType()) {
            case CreateAutomationJobPayload.TYPE_RESTOCK_BELOW -> {
                if (!isIqlWord(item)) {
                    jobError(player, CreateAutomationJobPayload.RESTOCK_NEEDS_ITEM.text());
                    return null;
                }
                return IqlDefinition.create(
                        type, name, "CRAFT " + amount + " " + item, when, "qty(" + item + ") < " + amount);
            }
            // Predictive autocrafting: a craft before the stock a forecasting model predicts drops under the amount.
            case CreateAutomationJobPayload.TYPE_FORECAST -> {
                final int days = forecastDays(p.interval());
                if (!isIqlWord(item) || days <= 0) {
                    jobError(player, CreateAutomationJobPayload.FORECAST_NEEDS.text());
                    return null;
                }
                return IqlDefinition.create(type, name, "CRAFT " + amount + " " + item, when,
                        "forecast(" + item + ", " + days + ") < " + amount);
            }
            case CreateAutomationJobPayload.TYPE_BATCH_CRAFT -> {
                if (!isIqlWord(item) || !validInterval(p.interval())) {
                    jobError(player, CreateAutomationJobPayload.BATCH_CRAFT_NEEDS.text());
                    return null;
                }
                return IqlDefinition.create(
                        type, name, "CRAFT " + amount + " " + item, every, p.interval().trim());
            }
            case CreateAutomationJobPayload.TYPE_PERIODIC_MOVE -> {
                final String from = p.from().trim();
                final String to = p.to().trim();
                if (!isIqlWord(from) || !isIqlWord(to) || !(item.isEmpty() || isIqlWord(item))
                        || !validInterval(p.interval())) {
                    jobError(player, CreateAutomationJobPayload.PERIODIC_MOVE_NEEDS.text());
                    return null;
                }
                final String what = item.isEmpty() ? "*" : amount + " " + item;
                return IqlDefinition.create(
                        type, name, "MOVE " + what + " FROM " + from + " TO " + to, every, p.interval().trim());
            }
            case CreateAutomationJobPayload.TYPE_IQL_SCRIPT -> {
                // The chosen .iql filename rides in the item field; its content becomes the job body.
                if (item.isEmpty() || !validInterval(p.interval())) {
                    jobError(player, CreateAutomationJobPayload.SCRIPT_JOB_NEEDS.text());
                    return null;
                }
                final ItemStack sysDisk = mf.systemDisk();
                // An IQL file only: any other file named there, a book or a backup, is no script.
                final var content = sysDisk.isEmpty() ? Optional.<String>empty()
                        : DiskFilesystem.stored(sysDisk, item).filter(file -> file.type() == FileType.IQL)
                                .map(StoredFile::content);
                if (content.isEmpty() || content.get().isBlank()) {
                    jobError(player, CreateAutomationJobPayload.SCRIPT_NOT_FOUND.with(item));
                    return null;
                }
                // Nobody watches a job run: a script it could never read through is refused here, to whoever makes it.
                final Text wrong = mf.networkOperations().misread(
                        mf.networkOperations().statementsOf(content.get()), true);
                if (wrong != null) {
                    jobError(player, CliTexts.SAID_BY.with(item, wrong));
                    return null;
                }
                return IqlDefinition.create(
                        type, name, content.get(), every, p.interval().trim());
            }
            default -> {
                return null;
            }
        }
    }

    private static boolean isIqlWord(final String text) {
        return IQL_WORD.matcher(text).matches();
    }

    private static boolean validInterval(final String spec) {
        try {
            return IqlDuration.toTicks(spec.trim()) > 0;
        } catch (final RuntimeException e) {
            return false;
        }
    }

    /* The days a Forecast job looks ahead, one to three, or 0 for words that are not such a count. */
    private static int forecastDays(final String spec) {
        try {
            final int days = Integer.parseInt(spec.trim());
            return days >= 1 && days <= CreateAutomationJobPayload.MOST_FORECAST_DAYS ? days : 0;
        } catch (final NumberFormatException notDays) {
            return 0;
        }
    }

    /* The Mainframe the monitor's host answers to, or null when there is no such host or Mainframe. */
    private static MainframeBlockEntity mainframeOf(final ServerPlayer player, final ServerLevel level,
                                                     final IHostAddress hostPos, final IHostAddress monitorPos) {
        final var host = niHost(player, level, hostPos, monitorPos);
        if (host == null || host.networkUuid() == null) {
            return null;
        }
        return resolveMainframe(level, host.networkUuid());
    }

    private static void jobError(final ServerPlayer player, final Text message) {
        player.displayClientMessage(GameText.component(message), false);
    }

    private static void handleJobAction(final JobActionPayload payload, final ServerPlayer player,
                                        final ServerLevel level) {
        final MainframeBlockEntity mf = mainframeOf(player, level, payload.host(), payload.monitorPos());
        if (mf == null) {
            return;
        }
        switch (payload.action()) {
            case JobActionPayload.ACTION_PAUSE -> mf.pauseJob(payload.name());
            case JobActionPayload.ACTION_RESUME -> mf.restartJob(payload.name());
            case JobActionPayload.ACTION_DELETE -> {
                mf.deleteJob(payload.name());
                mf.markIqlCatalogChanged();
            }
            default -> { }
        }
        PacketDistributor.sendToPlayer(player, buildAutomation(payload.host(), mf));
    }
}
