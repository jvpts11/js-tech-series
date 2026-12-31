/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import dev.jstech.computers.engine.EngineDef;
import dev.jstech.computers.engine.INetworkEngine;
import dev.jstech.computers.engine.NetworkEngines;
import dev.jstech.computers.eventlog.EventLevel;
import dev.jstech.computers.eventlog.NetworkEvents;
import dev.jstech.computers.mirror.OldMirror;
import dev.jstech.computers.operation.INetworkOperation;
import dev.jstech.computers.program.IqlEngine;
import dev.jstech.computers.program.IqlJobAgent;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.iql.IIqlView;
import dev.jstech.computers.program.iql.IqlCatalog;
import dev.jstech.computers.program.iql.IqlDefinition;
import dev.jstech.computers.program.iql.IqlSavedObject;
import dev.jstech.computers.program.iql.IqlWait;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.text.LongText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.BooleanSupplier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * The software a Mainframe has installed on it, and what that software holds.
 *
 * <p>Each piece is a thing a player installs, starts, stops and takes off again rather than a property of the
 * hardware: the Network Operations Engines, of which one at a time plans the network's work (a new Mainframe ships
 * with the Midsoft IQL Server installed and running, in the version of its age); and the Automation Engine, which
 * fires the saved jobs.
 *
 * <p>They are together because they behave alike. Each is on or off, each only serves while the machine it is
 * on has power, each is written down with the machine, and all of them go when the disk is formatted, because
 * software on a formatted disk is what they are.
 */
@TextHolder
final class MainframeServices {

    /* How often, in ticks, what a body waits on is looked at: its Operation, or the stock. */
    private static final long LOOK_EVERY = 10L;
    private static final TextKey TIMED_OUT = TextKey.of("jsc.event_log.wait_timed_out",
            "%s stopped at a WAIT: what it waited for did not come by its TIMEOUT");

    private final MainframeBlockEntity mainframe;

    /** The engines installed, by the package that installs each, with the version each was installed in. */
    private final Map<ResourceLocation, String> engines = new LinkedHashMap<>();

    /** The engine that plans the network's work, one of those installed; {@code null} leaves the network without. */
    @Nullable
    private ResourceLocation activeEngine;

    /** Whether the active engine is started; a stopped one plans nothing, as if there were none. */
    private boolean engineRunning = true;

    /** A replacement of the engine under way, or {@code null}; while one is, the network has no engine. */
    @Nullable
    private EngineReplacement replacement;

    /** The game time the running engine came up at, or {@code -1} while none runs. */
    private long engineStartedAt = -1L;

    /** The game time of the last tick, so a Mainframe that was off or unloaded starts its engine's clock again. */
    private long lastTickAt = -1L;

    /** The day, in game days, that {@link #plansToday} counts for. */
    private long plansDay = -1L;

    /** How many requests the engine planned on {@link #plansDay}. */
    private int plansToday;

    /** What each engine keeps on this Mainframe of its own, by the package that installs it. */
    private final Map<ResourceLocation, CompoundTag> engineData = new LinkedHashMap<>();

    /**
     * The saved views, procedures and jobs. It is kept whether or not the Engine is installed, because
     * taking the Engine off is not the same as throwing away what somebody wrote with it.
     */
    private final IqlCatalog catalog = new IqlCatalog();

    private final IqlJobAgent jobAgent = new IqlJobAgent();

    /** Jobs the player paused from the Processes tab (lowercased names); a paused job never fires. */
    private final Set<String> pausedJobs = new HashSet<>();

    /** The procedures, triggers and jobs left at a WAIT, each going on when its time comes. */
    private final List<IqlWait.Paused> waiting = new ArrayList<>();

    private boolean automationEngineInstalled;

    /** The Mirror it ran by itself when it was last saved by a version that had it so, until that has moved. */
    private final OldMirror oldMirror = new OldMirror();

    /** Each service by the program that installs it, the engines aside: those are looked up as they are asked for. */
    private final Map<ResourceLocation, IMainframeService> byProgram = Map.of(
            Programs.AUTOMATION_ENGINE, new Service(this::automationEngineInstalled, this::automationEngineActive,
                    this::installAutomationEngine, this::uninstallAutomationEngine));

    /* The most bodies a Mainframe keeps left at a WAIT at once. */
    private static final int MOST_WAITING = 256;

    MainframeServices(final MainframeBlockEntity mainframe) {
        this.mainframe = mainframe;
        shipFactoryEngine();
    }

    /** The service that program installs, or {@code null} when it is not one a Mainframe runs. */
    @Nullable
    IMainframeService service(final ResourceLocation programId) {
        if (NetworkEngines.isEngine(programId)) {
            return new Service(() -> engines.containsKey(programId),
                    () -> programId.equals(activeEngine) && runningEngine() != null,
                    () -> installEngine(programId), () -> uninstallEngine(programId));
        }
        return byProgram.get(programId);
    }

    /** The engines installed, by the package that installs each, with the version each was installed in. */
    Map<ResourceLocation, String> installedEngines() {
        return Collections.unmodifiableMap(engines);
    }

    /** What the engine installed by {@code program} keeps of its own, made empty the first time it is asked for. */
    CompoundTag engineData(final ResourceLocation program) {
        return engineData.computeIfAbsent(program, id -> new CompoundTag());
    }

    /** The engine chosen to plan the network's work, started or not; {@code null} when none is. */
    @Nullable
    ResourceLocation activeEngine() {
        return activeEngine;
    }

    /** Whether the active engine is started and nothing ended it since, whether or not the Mainframe is on. */
    boolean engineRunning() {
        return engineRunning && (activeEngine == null || !mainframe.serviceEnded(activeEngine));
    }

    /**
     * The engine planning the network's work now: chosen, started, not being replaced, on a Mainframe that is running,
     * and not ended by its kernel for want of memory or by a signal to its process, which leaves it down until
     * somebody starts it again or the Mainframe starts over.
     */
    @Nullable
    INetworkEngine runningEngine() {
        if (activeEngine == null || !engineRunning() || replacement != null || !mainframe.isRunning()) {
            return null;
        }
        return NetworkEngines.get(activeEngine);
    }

    /** The replacement of the engine under way, or {@code null} when there is none. */
    @Nullable
    EngineReplacement replacement() {
        return replacement;
    }

    /**
     * Begins replacing the network's engine with {@code target}, which has to be installed; false when it is not,
     * when it is the engine running already, when a replacement is under way, or when the Mainframe is off. The
     * network has no engine until the replacement is over.
     */
    boolean replaceEngine(final ResourceLocation target, final long now, final int inFlight, final int itemTypes) {
        if (replacement != null || !engines.containsKey(target) || !mainframe.isRunning()
                || target.equals(activeEngine) && engineRunning()) {
            return false;
        }
        replacement = EngineReplacement.begin(activeEngine, target, now, inFlight, itemTypes);
        mainframe.setChanged();
        return true;
    }

    /** How long the running engine has been up at {@code now}, in ticks; none when no engine runs. */
    long engineUpTicks(final long now) {
        return engineStartedAt < 0 || runningEngine() == null ? 0L : Math.max(0L, now - engineStartedAt);
    }

    /** Counts one request the engine planned, on game day {@code day}. */
    void notePlanned(final long day) {
        if (day != plansDay) {
            plansDay = day;
            plansToday = 0;
        }
        plansToday++;
        mainframe.setChanged();
    }

    /** How many requests the engine planned on game day {@code day}. */
    int plansToday(final long day) {
        return day == plansDay ? plansToday : 0;
    }

    /**
     * Installs an engine in the version made for this Mainframe's age, and makes it the active one when the network
     * has none; false when it is installed already, is no engine, or was not made for a Mainframe of this age.
     */
    boolean installEngine(final ResourceLocation program) {
        final EngineDef def = NetworkEngines.def(program);
        final String version = def == null ? null : def.versionFor(mainframe.cabinetEra());
        if (version == null || engines.containsKey(program)) {
            return false;
        }
        engines.put(program, version);
        if (activeEngine == null) {
            activeEngine = program;
            engineRunning = true;
        }
        mainframe.setChanged();
        return true;
    }

    /** Takes an engine off; when it was the active one, the network is left without. False when not installed. */
    boolean uninstallEngine(final ResourceLocation program) {
        if (engines.remove(program) == null) {
            return false;
        }
        if (program.equals(activeEngine)) {
            activeEngine = null;
        }
        /*
         * Taking off the engine a replacement was bringing up ends the replacement; the engine it was replacing was
         * stopped on the way, and stays chosen and stopped until somebody starts it again.
         */
        if (replacement != null && program.equals(replacement.to())) {
            replacement = null;
            engineRunning = false;
        }
        mainframe.setChanged();
        return true;
    }

    /**
     * Makes an installed engine the one that plans the network's work, and starts it; false when it is not installed
     * or is that one already, started, or while a replacement is under way. What the engine before it planned
     * carries on: an Operation belongs to the network once it is made, not to the engine that made it.
     */
    boolean activateEngine(final ResourceLocation program) {
        if (replacement != null || !engines.containsKey(program) || program.equals(activeEngine) && engineRunning()) {
            return false;
        }
        activeEngine = program;
        start();
        return true;
    }

    /**
     * Starts or stops the active engine; false when there is none, nothing to change, or a replacement is on. One its
     * kernel ended for want of memory, or a signal did, is down until this starts it: started again it runs, until the
     * memory runs short once more.
     */
    boolean setEngineRunning(final boolean running) {
        if (replacement != null || activeEngine == null || engineRunning() == running) {
            return false;
        }
        if (running) {
            start();
        } else {
            engineRunning = false;
            mainframe.setChanged();
        }
        return true;
    }

    IqlCatalog catalog() {
        return catalog;
    }

    /**
     * Runs the jobs whose moment has come, brings up the engine a replacement was bringing up once its time is
     * over, and keeps the running engine's clock.
     */
    void tick(final ServerLevel level) {
        final long now = level.getGameTime();
        if (replacement != null && replacement.done(now)) {
            activeEngine = replacement.to();
            replacement = null;
            engineStartedAt = now;
            start();
        }
        // A gap since the last tick means the Mainframe was off or unloaded, and its engine was down with it.
        if (runningEngine() == null) {
            engineStartedAt = -1L;
        } else if (engineStartedAt < 0 || now - lastTickAt > 1) {
            engineStartedAt = now;
        }
        lastTickAt = now;
        jobAgent.tick(mainframe, level);
        oldMirror.tick(mainframe, level);
        goOnWaiting(level, now);
        // The engine that plans the network's work gets its turn too: one that holds states reacts here.
        final INetworkEngine engine = runningEngine();
        if (engine != null) {
            engine.tick(mainframe, level);
        }
    }

    /**
     * Leaves {@code paused} to go on when its time comes; false when too many are waiting already, so a procedure
     * that waits in a loop cannot fill the Mainframe's memory.
     */
    boolean wait(final IqlWait.Paused paused) {
        if (waiting.size() >= MOST_WAITING) {
            return false;
        }
        waiting.add(paused);
        mainframe.setChanged();
        return true;
    }

    /** How many bodies are left at a WAIT. */
    int waitingCount() {
        return waiting.size();
    }

    /** Whether the rest of a body run for {@code actor} is left at a WAIT. */
    boolean waitsFor(final String actor) {
        for (final IqlWait.Paused paused : waiting) {
            if (paused.actor().equals(actor)) {
                return true;
            }
        }
        return false;
    }

    /*
     * Runs on what was left at a WAIT and whose time has come, or whose condition now holds, each as whoever it ran
     * for. One whose condition did not hold by its timeout stops there, and the event log says so.
     */
    private void goOnWaiting(final ServerLevel level, final long now) {
        if (waiting.isEmpty() || runningEngine() == null) {
            return;
        }
        final boolean look = now % LOOK_EVERY == 0L;
        final List<IqlWait.Paused> due = new ArrayList<>();
        final List<IqlWait.Paused> gaveUp = new ArrayList<>();
        waiting.removeIf(paused -> {
            if (paused.until() == null) {
                return paused.due() <= now && due.add(paused);
            }
            if (look && holds(paused.until())) {
                return due.add(paused);
            }
            return paused.due() <= now && gaveUp.add(paused);
        });
        if (due.isEmpty() && gaveUp.isEmpty()) {
            return;
        }
        mainframe.setChanged();
        for (final IqlWait.Paused paused : gaveUp) {
            NetworkEvents.record(level, mainframe.networkUuid(), EventLevel.WARN, mainframe.nodeUuid(),
                    mainframe.hostname(), TIMED_OUT.with(paused.name()));
            IqlEngine.ended(mainframe, paused.actor());
        }
        final IIqlView view = IqlEngine.viewOf(new ServerCliComputer(mainframe, level));
        for (final IqlWait.Paused paused : due) {
            final IqlEngine.Outcome outcome = IqlEngine.goOn(mainframe, view, paused);
            if (paused.actor().equals(IqlEngine.jobActor(paused.name()))) {
                jobAgent.ran(mainframe, level, paused.name(), outcome);
            }
        }
    }

    /* The active engine started, whatever ended it in this run of the Mainframe forgotten. */
    private void start() {
        engineRunning = true;
        mainframe.startService(activeEngine);
        mainframe.setChanged();
    }

    /* Whether what a body waits on holds now: its Operation settled, or the stock where it was waited for. */
    private boolean holds(final IqlWait.Until until) {
        return switch (until.kind()) {
            case OPERATION -> {
                if (mainframe.resumesOperations()) {
                    // Those saved with the world are not taken on again yet: one missing now has not settled.
                    yield false;
                }
                final String wanted = until.operation().strip().toLowerCase(Locale.ROOT);
                for (final INetworkOperation live : mainframe.liveOperations()) {
                    if (!wanted.isEmpty() && !live.isDone() && live.operationId().toString().startsWith(wanted)) {
                        yield false;
                    }
                }
                yield true;
            }
            case STOCK -> {
                final StorageKey key = StorageKey.byName(until.item());
                yield key != null && until.compare().holds(mainframe.networkIndex().grossAvailable(key, null),
                        until.amount());
            }
        };
    }

    boolean automationEngineInstalled() {
        return automationEngineInstalled;
    }

    /** Active when installed and the Mainframe is powered; lets the job agent fire, as the Engine does. */
    boolean automationEngineActive() {
        return automationEngineInstalled && mainframe.isRunning()
                && !mainframe.serviceEnded(Programs.AUTOMATION_ENGINE);
    }

    boolean installAutomationEngine() {
        if (automationEngineInstalled) {
            return false;
        }
        automationEngineInstalled = true;
        mainframe.setChanged();
        return true;
    }

    boolean uninstallAutomationEngine() {
        if (!automationEngineInstalled) {
            return false;
        }
        automationEngineInstalled = false;
        mainframe.setChanged();
        return true;
    }

    boolean jobPaused(final String jobName) {
        return pausedJobs.contains(jobName.toLowerCase(Locale.ROOT));
    }

    /**
     * Pauses a job (a resumable end): the agent stops firing it until it is restarted. Only a job the catalog holds
     * is paused: the name comes from a player's screen, and a list of names nothing answers to would only grow.
     */
    void pauseJob(final String jobName) {
        if (catalog.contains(IqlDefinition.ObjectType.JOB, jobName)
                && pausedJobs.add(jobName.toLowerCase(Locale.ROOT))) {
            mainframe.setChanged();
        }
    }

    /**
     * Drops a job from the catalog and forgets everything held about its name (its pause, its trigger state and what
     * of its body waits to go on), so a job created later under the same name starts fresh instead of inheriting a
     * pause nobody can see. Returns whether the job existed.
     */
    boolean deleteJob(final String jobName) {
        final boolean removed = catalog.remove(IqlDefinition.ObjectType.JOB, jobName);
        pausedJobs.remove(jobName.toLowerCase(Locale.ROOT));
        jobAgent.rearm(jobName);
        final String actor = IqlEngine.jobActor(jobName);
        if (waiting.removeIf(paused -> paused.actor().equalsIgnoreCase(actor))) {
            IqlEngine.jobEnded(mainframe, jobName);
        }
        mainframe.setChanged();
        return removed;
    }

    /** Hands the job agent a step the network's team reached. */
    void stepReached(final String axis, final String step) {
        jobAgent.reached(axis, step);
    }

    /** Restarts a job: resumes it if paused and re-arms its trigger so it reschedules from now. */
    void restartJob(final String jobName) {
        pausedJobs.remove(jobName.toLowerCase(Locale.ROOT));
        jobAgent.rearm(jobName);
        mainframe.setChanged();
    }


    /**
     * Takes every one off, the engines too, which is what formatting the disk they were on does.
     *
     * <p>What they held is not thrown away with them: the catalog and what each engine kept are still there if the
     * same services are installed again, the way the files on a second disk would be.
     */
    void eraseInstalls() {
        byProgram.values().forEach(IMainframeService::uninstall);
        engines.clear();
        activeEngine = null;
        replacement = null;
        mainframe.setChanged();
    }

    void save(final CompoundTag tag) {
        final CompoundTag installed = new CompoundTag();
        engines.forEach((program, version) -> installed.putString(program.toString(), version));
        tag.put("Engines", installed);
        if (activeEngine != null) {
            tag.putString("ActiveEngine", activeEngine.toString());
        }
        tag.putBoolean("EngineRunning", engineRunning);
        if (replacement != null) {
            tag.put("EngineReplacement", replacement.save());
        }
        tag.putLong("EngineStartedAt", engineStartedAt);
        tag.putLong("EngineLastTick", lastTickAt);
        tag.putLong("PlansDay", plansDay);
        tag.putInt("PlansToday", plansToday);
        tag.putBoolean("AutomationEngineInstalled", automationEngineInstalled);
        oldMirror.save(tag);
        if (!catalog.isEmpty()) {
            final ListTag objects = new ListTag();
            for (final IqlSavedObject object : catalog.all()) {
                final CompoundTag entry = new CompoundTag();
                entry.putByte("Type", (byte) object.type().id());
                entry.putString("Name", object.name());
                LongText.put(entry, "Body", object.body());
                entry.putByte("Trigger", (byte) object.triggerKind().id());
                entry.putString("Spec", object.triggerSpec());
                objects.add(entry);
            }
            tag.put("IqlCatalog", objects);
        }
        // A job dropped from the catalog since it was paused is left out, so the list never outgrows the jobs.
        pausedJobs.removeIf(name -> !catalog.contains(IqlDefinition.ObjectType.JOB, name));
        if (!pausedJobs.isEmpty()) {
            final ListTag paused = new ListTag();
            for (final String name : pausedJobs) {
                paused.add(StringTag.valueOf(name));
            }
            tag.put("PausedJobs", paused);
        }
        if (!waiting.isEmpty()) {
            final ListTag left = new ListTag();
            for (final IqlWait.Paused paused : waiting) {
                final CompoundTag entry = new CompoundTag();
                entry.putLong("Due", paused.due());
                entry.putString("Name", paused.name());
                entry.putString("Actor", paused.actor());
                final ListTag statements = new ListTag();
                for (final String statement : paused.statements()) {
                    final CompoundTag one = new CompoundTag();
                    LongText.put(one, "Text", statement);
                    statements.add(one);
                }
                entry.put("Statements", statements);
                entry.putString("Last", paused.last());
                entry.putInt("Done", paused.done());
                final IqlWait.Until until = paused.until();
                if (until != null) {
                    final CompoundTag on = new CompoundTag();
                    on.putString("Kind", until.kind().serializedName());
                    on.putString("Operation", until.operation());
                    on.putString("Item", until.item());
                    on.putString("Compare", until.compare().serializedName());
                    on.putLong("Amount", until.amount());
                    entry.put("Until", on);
                }
                left.add(entry);
            }
            tag.put("Waiting", left);
        }
        final CompoundTag kept = new CompoundTag();
        engineData.forEach((program, data) -> {
            if (!data.isEmpty()) {
                kept.put(program.toString(), data.copy());
            }
        });
        if (!kept.isEmpty()) {
            tag.put("EngineData", kept);
        }
    }

    void load(final CompoundTag tag) {
        /*
         * A Mainframe saved before engines were software it holds has no such line; it keeps the engine it ships
         * with, the way a new one does.
         */
        if (tag.contains("Engines")) {
            engines.clear();
            final CompoundTag installed = tag.getCompound("Engines");
            for (final String program : installed.getAllKeys()) {
                final ResourceLocation id = ResourceLocation.tryParse(program);
                if (id != null) {
                    engines.put(id, installed.getString(program));
                }
            }
            final ResourceLocation active = ResourceLocation.tryParse(tag.getString("ActiveEngine"));
            activeEngine = active != null && engines.containsKey(active) ? active : null;
            engineRunning = tag.getBoolean("EngineRunning");
        }
        final EngineReplacement saved = tag.contains("EngineReplacement")
                ? EngineReplacement.load(tag.getCompound("EngineReplacement")) : null;
        replacement = saved != null && engines.containsKey(saved.to()) ? saved : null;
        engineStartedAt = tag.contains("EngineStartedAt") ? tag.getLong("EngineStartedAt") : -1L;
        lastTickAt = tag.contains("EngineLastTick") ? tag.getLong("EngineLastTick") : -1L;
        plansDay = tag.contains("PlansDay") ? tag.getLong("PlansDay") : -1L;
        plansToday = tag.getInt("PlansToday");
        automationEngineInstalled = tag.getBoolean("AutomationEngineInstalled");
        oldMirror.load(tag);
        engineData.clear();
        final CompoundTag kept = tag.getCompound("EngineData");
        for (final String program : kept.getAllKeys()) {
            final ResourceLocation id = ResourceLocation.tryParse(program);
            if (id != null) {
                engineData.put(id, kept.getCompound(program).copy());
            }
        }
        statesToProphet();
        catalog.clear();
        final ListTag objects = tag.getList("IqlCatalog", Tag.TAG_COMPOUND);
        for (int i = 0; i < objects.size(); i++) {
            final CompoundTag entry = objects.getCompound(i);
            catalog.put(new IqlSavedObject(
                    IqlDefinition.ObjectType.byId(entry.getByte("Type")),
                    entry.getString("Name"), LongText.get(entry, "Body"),
                    IqlDefinition.TriggerKind.byId(entry.getByte("Trigger")),
                    entry.getString("Spec")));
        }
        pausedJobs.clear();
        final ListTag paused = tag.getList("PausedJobs", Tag.TAG_STRING);
        for (int i = 0; i < paused.size(); i++) {
            pausedJobs.add(paused.getString(i));
        }
        waiting.clear();
        final ListTag left = tag.getList("Waiting", Tag.TAG_COMPOUND);
        for (int i = 0; i < left.size() && waiting.size() < MOST_WAITING; i++) {
            final CompoundTag entry = left.getCompound(i);
            final List<String> statements = new ArrayList<>();
            final ListTag rest = entry.getList("Statements", Tag.TAG_COMPOUND);
            for (int s = 0; s < rest.size(); s++) {
                statements.add(LongText.get(rest.getCompound(s), "Text"));
            }
            // One saved before places were kept has none, and counts from the WAIT as it did then.
            waiting.add(new IqlWait.Paused(entry.getLong("Due"), entry.getString("Name"), statements,
                    entry.getString("Actor"), untilOf(entry), entry.getString("Last"), entry.getInt("Done")));
        }
    }

    /* The condition a saved body waits on, or null for a timed wait, or one written by a version that knew none. */
    @Nullable
    private static IqlWait.Until untilOf(final CompoundTag entry) {
        if (!entry.contains("Until", Tag.TAG_COMPOUND)) {
            return null;
        }
        final CompoundTag on = entry.getCompound("Until");
        final IqlWait.Until.Kind kind = IqlWait.Until.Kind.named(on.getString("Kind"));
        final IqlWait.Compare compare = IqlWait.Compare.named(on.getString("Compare"));
        return kind == null || compare == null ? null : new IqlWait.Until(kind, on.getString("Operation"),
                on.getString("Item"), compare, on.getLong("Amount"));
    }

    /*
     * The engine that keeps declared states was Prophet YourIQL while it was the only one of Prophet's. A network that
     * declared any on it goes on holding them, with the engine that does so today, in the version of the Mainframe's
     * age; a YourIQL with none stays the plain engine it is now.
     */
    private void statesToProphet() {
        final ResourceLocation youriql = NetworkEngines.PROPHET_YOURIQL.program();
        final ResourceLocation prophet = NetworkEngines.PROPHET_DATABASE.program();
        final CompoundTag before = engineData.get(youriql);
        if (before == null || engineData.containsKey(prophet)
                || before.getList("Keeps", Tag.TAG_COMPOUND).isEmpty()
                && before.getList("Watches", Tag.TAG_COMPOUND).isEmpty()) {
            return;
        }
        engineData.put(prophet, engineData.remove(youriql));
        final String version = NetworkEngines.PROPHET_DATABASE.versionFor(mainframe.cabinetEra());
        if (version != null) {
            engines.putIfAbsent(prophet, version);
            if (youriql.equals(activeEngine)) {
                activeEngine = prophet;
            }
        }
    }

    /**
     * What a Mainframe comes with, whatever its age and its system: the Midsoft IQL Server, in the version of its
     * age, installed, chosen and started, so a new network works the moment it is built.
     */
    private void shipFactoryEngine() {
        final EngineDef midsoft = NetworkEngines.MIDSOFT_IQL_SERVER;
        final String version = midsoft.versionFor(mainframe.cabinetEra());
        if (version != null) {
            engines.put(midsoft.program(), version);
            activeEngine = midsoft.program();
            engineRunning = true;
        }
    }

    /** One service's four answers, read off the flags this class keeps for it. */
    private record Service(BooleanSupplier isInstalled, BooleanSupplier isActive, BooleanSupplier installer,
                           BooleanSupplier uninstaller) implements IMainframeService {

        @Override
        public boolean installed() {
            return isInstalled.getAsBoolean();
        }

        @Override
        public boolean active() {
            return isActive.getAsBoolean();
        }

        @Override
        public boolean install() {
            return installer.getAsBoolean();
        }

        @Override
        public boolean uninstall() {
            return uninstaller.getAsBoolean();
        }
    }
}
