/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.crafting;

import dev.jstech.computers.audio.SystemSound;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.client.os.CraftPlannerApp;
import dev.jstech.computers.client.os.NetworkCraftables;
import dev.jstech.computers.client.os.NetworkInteractorApp;
import dev.jstech.computers.client.portable.PortableApps;
import dev.jstech.computers.crafting.BenchRecipes;
import dev.jstech.computers.crafting.CraftPlanner;
import dev.jstech.computers.crafting.CraftPlanning;
import dev.jstech.computers.crafting.CraftingPattern;
import dev.jstech.computers.crafting.NetworkRecipe;
import dev.jstech.computers.crafting.ProcessingPattern;
import dev.jstech.computers.crafting.RecipeChoice;
import dev.jstech.computers.engine.CraftRequest;
import dev.jstech.computers.engine.ICraftPlanning;
import dev.jstech.computers.engine.NetworkOperationsService;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.menu.ComputerTerminalMenu;
import dev.jstech.computers.operation.INetworkOperation;
import dev.jstech.computers.operation.MoveLabels;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.operation.payload.CraftCatalogPayload;
import dev.jstech.computers.operation.payload.CraftPlanPayload;
import dev.jstech.computers.operation.payload.CraftPlanRequestPayload;
import dev.jstech.computers.operation.payload.CraftSubmitPayload;
import dev.jstech.computers.operation.payload.crafting.CraftPlanMath.PlanPreview;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.computers.wan.FederatedSupply;
import dev.jstech.core.jstechseries.operation.IOperationResult;
import dev.jstech.core.jstechseries.operation.OperationPriority;
import dev.jstech.core.jstechseries.operation.OperationStatus;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextBounds;
import dev.jstech.core.text.TextLists;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import java.util.function.IntUnaryOperator;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import java.util.List;

import static dev.jstech.computers.operation.payload.crafting.CraftPlanMath.estimateTicks;
import static dev.jstech.computers.operation.payload.crafting.CraftPlanMath.planMachineRecipe;
import static dev.jstech.computers.operation.payload.crafting.CraftPlanMath.planPreview;
import static dev.jstech.computers.operation.payload.crafting.CraftPlanMath.recipeChoices;
import static dev.jstech.computers.operation.payload.network.NetworkLookup.resolveMainframe;
import static dev.jstech.computers.operation.payload.operations.OperationsPayloads.dispatchActiveOperations;
import static dev.jstech.computers.operation.payload.operations.OperationsPayloads.dispatchTerminalOpsLog;
import static dev.jstech.computers.operation.payload.terminal.TerminalHosts.craftHost;

/**
 * The payloads that plan and submit a craft from a terminal and send the list of what the network can craft.
 */
public final class CraftingPayloads {

    /** How long a built catalog is reused at most, in ticks, however still the network looks. */
    static final long CATALOG_MAX_AGE_TICKS = 20L;
    /* How many results of a catalog are planned whole for their dot; past them, what is in stock says it. */
    private static final int MOST_PLANNED = 512;

    /* One network's catalog and what it was built from; reused while all of that is unchanged and it is fresh. */
    private record CachedCatalog(ServerLevel level, long builtAt, long indexVersion, List<CraftingPattern> patterns,
                                 List<NetworkRecipe> machineRecipes, List<CraftCatalogPayload.Entry> entries) {
    }

    private static final Map<NetworkUuid, CachedCatalog> CATALOGS = new HashMap<>();

    private CraftingPayloads() {
    }

    /** Hands the game's bus what this answers, once, from the mod's constructor. */
    public static void listen() {
        NeoForge.EVENT_BUS.addListener(ServerStoppedEvent.class, CraftingPayloads::onServerStopped);
    }

    /* The kept catalogs hold their level; a server that stops lets them go, so a world left is not kept alive. */
    public static void onServerStopped(final ServerStoppedEvent event) {
        CATALOGS.clear();
    }

    /** Registers the payloads this class handles. */
    public static void register(final PayloadRegistrar registrar) {
        registrar.playToClient(CraftCatalogPayload.TYPE, CraftCatalogPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread(CraftingPayloads::handleCraftCatalog));
        ComputerAccess.accept(registrar, CraftPlanRequestPayload.TYPE, CraftPlanRequestPayload.STREAM_CODEC,
                ComputerAccess.machine(CraftPlanRequestPayload::hostPos), CraftingPayloads::handleCraftPlanRequest);
        registrar.playToClient(CraftPlanPayload.TYPE, CraftPlanPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread(CraftingPayloads::handleCraftPlan));
        ComputerAccess.accept(registrar, CraftSubmitPayload.TYPE, CraftSubmitPayload.STREAM_CODEC,
                ComputerAccess.machine(CraftSubmitPayload::hostPos), CraftingPayloads::handleCraftSubmit);
    }

    private static void handleCraftCatalog(final CraftCatalogPayload payload, final Player player) {
        // A recipe viewer marks what the network crafts from it, whichever window asked.
        NetworkCraftables.accept(payload.entries());
        if (player.containerMenu instanceof ComputerTerminalMenu menu) {
            menu.setCraftCatalog(payload.entries());
        } else {
            // The desktop Craft Planner has no container menu; route the catalogue to it.
            CraftPlannerApp.acceptCatalog(payload.entries());
        }
    }

    private static void handleCraftPlan(final CraftPlanPayload payload, final Player player) {
        if (player.containerMenu instanceof ComputerTerminalMenu menu) {
            menu.setCraftPlan(payload);
        } else {
            // The desktop Network Interactor and a portable's network app have no container menu: both are told.
            NetworkInteractorApp.acceptCraftPlan(payload);
            PortableApps.take(payload);
        }
    }

    public static void dispatchCraftCatalog(final ServerPlayer player, final NetworkUuid net,
                                            final ServerLevel level) {
        PacketDistributor.sendToPlayer(player, new CraftCatalogPayload(buildCraftCatalog(level, net)));
    }

    /** The network's craft catalog (distinct ROM results + availability dots), shared by the terminal and the desktop. */
    public static List<CraftCatalogPayload.Entry> buildCraftCatalog(final ServerLevel level, final NetworkUuid net) {
        final MainframeBlockEntity mainframe = net == null ? null : resolveMainframe(level, net);
        // With no engine running the network crafts nothing, so it offers nothing to craft.
        final ICraftPlanning planner = mainframe == null ? null : mainframe.networkOperations().planner();
        if (planner == null) {
            return List.of();
        }
        // Planning every distinct result is the costly part, so the catalog is kept while the patterns, the machine
        // recipes and the storage index (the stock the dots are judged by) are as they were, and for 20 ticks at most.
        final long now = level.getGameTime();
        final List<CraftingPattern> heldPatterns = mainframe.networkPatterns();
        final List<NetworkRecipe> heldRecipes = mainframe.networkMachineRecipes();
        final long indexVersion = mainframe.networkIndex().version();
        final CachedCatalog cached = CATALOGS.get(net);
        if (cached != null && cached.level() == level && now >= cached.builtAt()
                && now - cached.builtAt() <= CATALOG_MAX_AGE_TICKS && cached.indexVersion() == indexVersion
                && cached.patterns().equals(heldPatterns) && cached.machineRecipes().equals(heldRecipes)) {
            return cached.entries();
        }
        CATALOGS.values().removeIf(old -> old.level() != level || now - old.builtAt() > CATALOG_MAX_AGE_TICKS
                || now < old.builtAt());
        final List<CraftCatalogPayload.Entry> built = assembleCraftCatalog(level, net, mainframe, planner);
        CATALOGS.put(net, new CachedCatalog(level, now, indexVersion, heldPatterns, heldRecipes, built));
        return built;
    }

    private static List<CraftCatalogPayload.Entry> assembleCraftCatalog(
            final ServerLevel level, final NetworkUuid net, final MainframeBlockEntity mainframe,
            final ICraftPlanning planner) {
        // What the order may draw on: the network's stock and what the networks it is federated with hold for it.
        final FederatedSupply.Offer offer = FederatedSupply.offer(mainframe);
        final var stock = FederatedSupply.withHoldings(NetworkStorage.of(level, net).query(), offer);
        // "Any" cells are judged against what the network holds, the way a craft would resolve them.
        final var patterns = BenchRecipes.resolveAll(level, mainframe.networkPatterns(), stock);
        // The machines' recipes too, as the plan the dot promises makes what the bench cannot with them.
        final var machines = mainframe.networkProcessingPatterns();
        final Map<StorageKey, CraftCatalogPayload.Entry> entries = new LinkedHashMap<>();
        for (final var pattern : patterns) {
            final StorageKey key = StorageKey.of(pattern.result());
            if (entries.containsKey(key)) {
                continue;
            }
            boolean any = false;
            boolean all = true;
            for (final var ingredient : pattern.ingredientTotals().entrySet()) {
                final long held = stock.getOrDefault(ingredient.getKey(), 0L);
                any |= held > 0L;
                all &= held >= ingredient.getValue();
            }
            // Planned whole only where its own ingredients do not say it already, and for so many of a long catalog.
            final byte dot;
            if (all || entries.size() < MOST_PLANNED
                    && planner.plan(key, 1, patterns, machines, stock).feasible()) {
                dot = CraftCatalogPayload.DOT_GREEN;
            } else {
                dot = any ? CraftCatalogPayload.DOT_AMBER : CraftCatalogPayload.DOT_RED;
            }
            entries.put(key, new CraftCatalogPayload.Entry(key, dot,
                    mainframe.hasMultiStageRecipe(key),
                    TextBounds.clip(pattern.name(), CraftCatalogPayload.MAX_LABEL)));
            if (entries.size() >= CraftCatalogPayload.MAX_ENTRIES) {
                break;
            }
        }
        /*
         * Machine recipes (processing / multi-stage) the network can run, shown by their primary result: an item, or
         * a liquid or gas, which is ordered in its own units as the network stores it.
         */
        for (final var recipe : mainframe.networkMachineRecipes()) {
            if (entries.size() >= CraftCatalogPayload.MAX_ENTRIES) {
                break;
            }
            final StorageKey key = recipe.resultKey();
            if (key == null || entries.containsKey(key)) {
                continue;
            }
            byte dot = CraftCatalogPayload.DOT_AMBER;
            if (recipe.proc().isPresent()) {
                boolean all = true;
                boolean any = false;
                for (final var in : recipe.proc().get().inputs()) {
                    if (stock.getOrDefault(in.key(), 0L) >= in.amount()) {
                        any = true;
                    } else {
                        all = false;
                    }
                }
                dot = all ? CraftCatalogPayload.DOT_GREEN
                        : (any ? CraftCatalogPayload.DOT_AMBER : CraftCatalogPayload.DOT_RED);
            }
            final String label = recipe.proc().map(p -> p.name()).orElse(recipe.multi().map(m -> m.name()).orElse(""));
            entries.put(key, new CraftCatalogPayload.Entry(key, dot, recipe.multi().isPresent(),
                    TextBounds.clip(label, CraftCatalogPayload.MAX_LABEL)));
        }
        /*
         * What another network makes for this one's orders: a network it is federated with that crafts for them, or
         * AE2 or Refined Storage joined to it. Each goes by the name of who makes it, and an order of it is made there.
         */
        for (final FederatedSupply.Source source : offer.sources()) {
            for (final StorageKey key : source.makes()) {
                if (entries.size() >= CraftCatalogPayload.MAX_ENTRIES) {
                    return List.copyOf(entries.values());
                }
                if (!entries.containsKey(key)) {
                    entries.put(key, new CraftCatalogPayload.Entry(key, CraftCatalogPayload.DOT_GREEN, false,
                            TextBounds.clip(source.name(), CraftCatalogPayload.MAX_LABEL)));
                }
            }
        }
        return List.copyOf(entries.values());
    }

    private static void handleCraftPlanRequest(final CraftPlanRequestPayload payload, final ServerPlayer player,
                                               final ServerLevel level) {
        final IComputerTerminalHost host = craftHost(player, level, payload.monitorPos(), payload.hostPos());
        if (host == null || host.networkUuid() == null) {
            return;
        }
        sendPlan(player, level, host.networkUuid(), payload.result(), payload.quantity(), payload.recipe(),
                count -> rememberedRecipe(host, payload.result(), count), payload.hostPos());
    }

    /**
     * Sends {@code player} how the network {@code network} would craft {@code quantity} of {@code result}: with the
     * recipe {@code asked}, or when that is none of them, the one {@code remembered} says out of how many there
     * are. A machine's dialog and a portable's network app ask it alike; {@code asking} is the computer whose dialog
     * the answer is for, {@link IHostAddress#NOWHERE} for a portable's.
     */
    public static void sendPlan(final ServerPlayer player, final ServerLevel level, final NetworkUuid network,
                                final StorageKey result, final long quantity, final int asked,
                                final IntUnaryOperator remembered, final IHostAddress asking) {
        final MainframeBlockEntity mainframe = quantity <= 0L ? null : resolveMainframe(level, network);
        if (mainframe == null) {
            return;
        }
        final StorageKey key = result;
        // A craft's plan is the network's engine's to make; with none running, the dialog is told so.
        final ICraftPlanning planner = mainframe.networkOperations().planner();
        if (planner == null) {
            PacketDistributor.sendToPlayer(player, new CraftPlanPayload(result, quantity, List.of(), false, 0L, 0,
                    0, List.of(), List.of(NetworkOperationsService.UNAVAILABLE.text()), 1, asking));
            return;
        }
        final var machines = mainframe.networkProcessingPatterns();
        /*
         * What the order may draw on besides the network's own stock: the networks it is federated with and another
         * mod's joined to it, as the order itself falls back on them. Read here, on the main thread.
         */
        final FederatedSupply.Offer offer = FederatedSupply.offer(mainframe);
        final var own = NetworkStorage.of(level, network).query();
        final var stock = FederatedSupply.withHoldings(own, offer);
        /*
         * Which recipe to plan with: the one asked for, else the one the machine asking remembers the
         * player picking for the item, else the first that can deliver, so a loop of patterns (zinc ingots from
         * zinc dust ground from zinc ingots) is never where the dialog starts. The reply carries every recipe that
         * makes the item when there is more than one, so the dialog can offer the choice.
         */
        final List<NetworkRecipe> recipes = mainframe.recipesFor(key);
        int chosen = asked;
        if (chosen < 0 || chosen >= recipes.size()) {
            chosen = remembered.applyAsInt(recipes.size());
        }
        final List<RecipeChoice> options = recipes.size() > 1
                ? recipeChoices(level, mainframe, planner, recipes, key, quantity, machines, stock) : List.of();
        // Planned only with a recipe the dialog is sent: one past the cards could not be shown as the one picked.
        if (chosen < 0 || chosen >= (options.isEmpty() ? recipes.size() : options.size())) {
            chosen = firstFeasible(options);
        }
        final NetworkRecipe recipe = recipes.isEmpty() ? null : recipes.get(chosen);
        // Planned as the craft of the chosen card runs: that recipe the only way the result itself is made.
        final CraftingPattern pickedBench = recipe == null ? null : recipe.bench().orElse(null);
        final ProcessingPattern pickedMachine = recipe == null ? null : recipe.proc().orElse(null);
        final var patterns = CraftPlanning.benchesFor(key, pickedBench, pickedMachine, mainframe.networkPatterns());
        final var pinned = CraftPlanning.machinesFor(key, pickedBench, pickedMachine, machines);
        final int recipeIndex = chosen;
        /*
         * A machine recipe plans by its own direct inputs, red where short, with a line per shortfall saying
         * what the network would craft to cover it (a processing run's whole tree covers it; a pipeline runs
         * on what is in stock). Otherwise the recursive planner expands bench and machine patterns alike, so
         * a machine-made ingredient shows up as the raw materials of its own recipe rather than as missing.
         */
        final var machinePlan = recipe == null || !recipe.usesMachine() ? null
                : planMachineRecipe(recipe, quantity, stock);
        if (machinePlan != null) {
            final Cover cover = coverShortfalls(planner, machinePlan.rows(), patterns, pinned, stock,
                    machinePlan.plainMachine(), plan -> estimateTicks(level, mainframe, plan));
            final boolean feasible = machinePlan.feasible()
                    || (machinePlan.plainMachine() && cover.covered()
                            && planner.plan(key, quantity, patterns, pinned, stock).feasible());
            // What the tree crafts first takes its own time before the machine's step runs.
            final int estimate = (int) Math.min(Integer.MAX_VALUE, machinePlan.estimateTicks() + cover.ticks());
            PacketDistributor.sendToPlayer(player, new CraftPlanPayload(
                    result, quantity, machinePlan.rows(), feasible,
                    feasible ? quantity : machinePlan.maxFeasible(), estimate,
                    recipeIndex, options, cover.lines(), machinePlan.stages(), asking));
            return;
        }
        /*
         * The recursive plan is CPU work over immutable inputs: it runs on a virtual thread and the reply
         * goes out from the main thread when it is ready (the dialog shows "planning..." meanwhile). Without
         * a dispatcher the plan is made here and now instead.
         */
        final Supplier<PlanPreview> preview =
                () -> planPreview(planner, key, quantity, patterns, pinned, own, offer);
        final Consumer<PlanPreview> reply = made ->
                PacketDistributor.sendToPlayer(player, new CraftPlanPayload(result, quantity, made.rows(),
                        made.feasible(), made.maxFeasible(), estimateTicks(level, mainframe, made.plan()),
                        recipeIndex, options, unmakeableLines(made.plan()), Math.max(1, made.plan().steps().size()),
                        asking));
        final boolean queued = mainframe.submitOperation(task -> {
            final PlanPreview made = preview.get();
            task.onMainThread(() -> reply.accept(made));
            return IOperationResult.success();
        }, OperationPriority.MEDIUM);
        if (!queued) {
            reply.accept(preview.get());
        }
    }

    /** The recipe index this machine remembers for {@code key} when it is still one of {@code count}, else -1. */
    private static int rememberedRecipe(final IComputerTerminalHost host, final StorageKey key, final int count) {
        if (host instanceof IOsHost computer && computer.console() != null) {
            final int remembered = computer.console().settings().recipeChoice(key.id());
            if (remembered >= 0 && remembered < count) {
                return remembered;
            }
        }
        return -1;
    }

    /** The first of {@code options} the network can deliver through, or the first of all when none can. */
    private static int firstFeasible(final List<RecipeChoice> options) {
        for (int i = 0; i < options.size(); i++) {
            if (options.get(i).feasible()) {
                return i;
            }
        }
        return 0;
    }

    /**
     * What the network would craft to cover the short rows, one line each, whether every one is coverable, and how
     * long crafting them first takes, in ticks.
     */
    private record Cover(List<Text> lines, boolean covered, long ticks) {
    }

    /**
     * One line per short row. A processing run's tree crafts what is short when a pattern makes it
     * ({@code treeCovers}), and the time {@code estimate} gives each of those plans adds up; a pipeline runs on what
     * is in stock, so its line says to request the thing first.
     */
    private static Cover coverShortfalls(final ICraftPlanning planner, final List<CraftPlanPayload.Row> rows,
                                         final List<CraftingPattern> patterns,
                                         final List<ProcessingPattern> machines,
                                         final Map<StorageKey, Long> stock, final boolean treeCovers,
                                         final ToIntFunction<CraftPlanner.Plan> estimate) {
        final List<Text> lines = new ArrayList<>();
        boolean covered = true;
        long ticks = 0L;
        for (final CraftPlanPayload.Row row : rows) {
            if (row.satisfied()) {
                continue;
            }
            final long shortfall = row.need() - row.have();
            final Text name = GameText.of(row.name());
            final var plan = planner.plan(row.key(), shortfall, patterns, machines, stock);
            if (plan.feasible() && !plan.steps().isEmpty()) {
                if (lines.size() < CraftPlanPayload.MAX_COVER) {
                    lines.add(treeCovers
                            ? CraftTexts.CRAFTED_FIRST.with(shortfall, name, rawSummary(plan),
                                    firstStepName(plan))
                            : CraftTexts.CRAFT_IT_FIRST.with(shortfall, name, firstStepName(plan)));
                }
                covered &= treeCovers;
                if (treeCovers) {
                    ticks += estimate.applyAsInt(plan);
                }
            } else {
                covered = false;
                // What is short is named by the raw thing behind it that nothing makes, not by what a pattern makes.
                final List<Text> raw = plan.unmakeable().isEmpty()
                        ? List.of(CraftTexts.NOTHING_MAKES_IT.with(shortfall, name)) : unmakeableLines(plan);
                for (final Text line : raw) {
                    if (lines.size() < CraftPlanPayload.MAX_COVER && !lines.contains(line)) {
                        lines.add(line);
                    }
                }
            }
        }
        return new Cover(List.copyOf(lines), covered, ticks);
    }

    /**
     * One line per raw thing a recursive plan falls short of and nothing on the network makes; where the shortage is
     * not of such a thing (a loop of patterns), one per thing it falls short of.
     */
    private static List<Text> unmakeableLines(final CraftPlanner.Plan plan) {
        final List<Text> lines = new ArrayList<>();
        final var shortOf = plan.unmakeable().isEmpty() ? plan.missing() : plan.unmakeable();
        for (final var missing : shortOf.entrySet()) {
            if (lines.size() >= CraftPlanPayload.MAX_COVER) {
                break;
            }
            lines.add(CraftTexts.NOTHING_MAKES_IT.with(missing.getValue(),
                    GameText.of(missing.getKey().displayName())));
        }
        return lines;
    }

    /** "4 Logs, 2 Coal": the raw stock a plan consumes, at most three named. */
    private static Text rawSummary(final CraftPlanner.Plan plan) {
        final List<Text> parts = new ArrayList<>();
        for (final var raw : plan.rawConsumption().entrySet()) {
            if (parts.size() == 3) {
                parts.add(Text.literal("..."));
                break;
            }
            parts.add(CraftTexts.AMOUNT_OF.with(raw.getValue(), GameText.of(raw.getKey().displayName())));
        }
        return parts.isEmpty() ? CraftTexts.STOCK.text() : TextLists.join(", ", parts);
    }

    private static Text firstStepName(final CraftPlanner.Plan plan) {
        final var step = plan.steps().get(0);
        return step.isMachine() ? step.machine().displayText() : step.pattern().displayText();
    }

    private static void handleCraftSubmit(final CraftSubmitPayload payload, final ServerPlayer player,
                                          final ServerLevel level) {
        final IComputerTerminalHost host = craftHost(player, level, payload.monitorPos(), payload.hostPos());
        if (host == null || host.networkUuid() == null || payload.quantity() <= 0L) {
            return;
        }
        final NetworkUuid net = host.networkUuid();
        final MainframeBlockEntity mainframe = resolveMainframe(level, net);
        if (mainframe == null) {
            return;
        }
        final StorageKey resultKey = payload.result();
        final Runnable refresh = () -> {
            dispatchTerminalOpsLog(player, payload.hostPos(), net, level);
            dispatchActiveOperations(player, payload.hostPos(), net, level);
            dispatchCraftCatalog(player, net, level);
        };
        /*
         * The shared entry point runs a machine or multi-stage recipe directly, else plans a recursive
         * craft; onSettle refreshes the screen when it settles, and refresh.run() updates it now. A recipe
         * the dialog named runs as picked; without one, the multiStage flag picks the pipeline over the flat
         * recursive path when a result has both.
         */
        /*
         * A craft is a long task the player starts and walks away from, so the machine it was asked from sounds its
         * end the way its system sounds a notice or an error box: a notice when it made what it could, an error when
         * it made nothing.
         */
        final AtomicReference<INetworkOperation> asked = new AtomicReference<>();
        final Runnable settled = () -> {
            refresh.run();
            final INetworkOperation ended = asked.get();
            if (ended != null) {
                soundEnd(level, payload.hostPos(), ended);
            }
        };
        final CraftRequest request = CraftRequest.of(resultKey, payload.quantity(), payload.partial(),
                host.originLabel(MoveLabels.TERMINAL), settled);
        INetworkOperation op = mainframe.networkOperations().craft(payload.recipe() >= 0
                ? request.withRecipe(payload.recipe()) : request.preferringMultiStage(payload.multiStage()));
        /*
         * Nothing on this network makes it: a federated network that crafts for its orders makes it, or AE2, Refined
         * Storage or Create's logistics joined to this network does, as an order typed at a prompt goes.
         */
        if (op == null) {
            op = FederatedSupply.craftThere(mainframe, resultKey, payload.quantity());
        }
        if (op == null) {
            op = FederatedSupply.craftForeign(mainframe, resultKey, payload.quantity());
        }
        if (op != null) {
            op.setPriority(payload.priority());
            asked.set(op);
            // One that settled before it was handed back could not be heard then.
            if (op.isDone()) {
                soundEnd(level, payload.hostPos(), op);
            }
        }
        refresh.run();
    }

    private static void soundEnd(final ServerLevel level, final IHostAddress hostPos, final INetworkOperation op) {
        // A machine switched off since it asked has no system left to say anything.
        if (!(Hosts.at(level, hostPos) instanceof IOsHost machine) || !machine.isRunning()) {
            return;
        }
        final boolean made = OperationStatus.of(op.toRecord().status())
                .map(status -> status == OperationStatus.COMPLETED || status == OperationStatus.COMPLETED_PARTIAL)
                .orElse(false);
        machine.systemSound(level, made ? SystemSound.NOTIFY : SystemSound.ERROR);
    }
}
