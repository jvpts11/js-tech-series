/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.neural;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.ai.Architecture;
import dev.jstech.computers.ai.ContextWindow;
import dev.jstech.computers.ai.HitCounter;
import dev.jstech.computers.ai.ModelFile;
import dev.jstech.computers.ai.Offload;
import dev.jstech.computers.ai.TokenShares;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.operation.ComputingOperations;
import dev.jstech.computers.operation.IMachineWork;
import dev.jstech.computers.operation.IPersistentOperation;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.synthetic.SyntheticFlow;
import dev.jstech.core.jstechseries.operation.OperationFailure;
import dev.jstech.core.jstechseries.operation.OperationPriority;
import dev.jstech.core.persistence.SavedValue;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * INFER (computers/docs/design/ai.md): generates items with the models loaded on the network's machines. Only machines
 * with a loaded model that knows the item take part, each at its own speed (so a big INFER is split across several in
 * proportion to their speed), and a machine's tokens are shared among the INFERs it serves by their priority. Each
 * tick a machine makes {@code tokens x the architecture's factor / the item's tokens}; of what it makes, the model's
 * accuracy worth come out right (the expected hits of the batch, the remainder carried), the rest as AI Slop. What it
 * makes goes into the network's storage, into one server when it was told ({@code INTO srv-ai}), and is synthetic;
 * with no room, it waits. The work is the accelerators': it holds none of the Mainframe's queues. Saved with its
 * Mainframe, it goes on after a reload from what it had made.
 */
public final class InferOperation implements IMachineWork, IPersistentOperation {

    private final UUID operationId;
    private final ServerLevel level;
    private final NetworkUuid network;
    private final StorageKey key;
    private final String item;
    private final long demand;
    private final long tokensPerItem;
    @Nullable
    private final NodeUuid into;
    private final String intoName;
    @Nullable
    private final String modelName;
    private final String label;
    private final Map<NodeUuid, Serving> serving = new LinkedHashMap<>();
    /* How many each machine made, by its name, the ones that since went off too. */
    private final Map<String, Long> madeBy = new LinkedHashMap<>();
    private OperationPriority priority = OperationPriority.DEFAULT;
    private long made;
    private long slop;
    private long owed;
    private long ticks;
    private boolean waiting;
    private boolean done;
    private boolean cancelled;
    private byte status = OperationRecord.STATUS_PENDING;
    private OperationFailure cause = OperationFailure.NONE;

    public static final String KIND = "infer";

    /* How often it looks again for the machines that can serve it. */
    private static final int LOOK_EVERY = 20;
    /* The INFERs each machine's Tallas HX1 serves, on the card's own tokens, apart from its accelerators' work. */
    private static final TokenShares<NodeUuid> CARD_SHARES = new TokenShares<>();

    public InferOperation(final ServerLevel level, final NetworkUuid network, final StorageKey key, final long demand,
                          final long tokensPerItem, @Nullable final NodeUuid into, final String intoName,
                          @Nullable final String modelName, final String label) {
        this(UUID.randomUUID(), level, network, key, demand, tokensPerItem, into, intoName, modelName, label);
    }

    private InferOperation(final UUID operationId, final ServerLevel level, final NetworkUuid network,
                           final StorageKey key, final long demand, final long tokensPerItem,
                           @Nullable final NodeUuid into, final String intoName, @Nullable final String modelName,
                           final String label) {
        this.operationId = operationId;
        this.level = level;
        this.network = network;
        this.key = key;
        this.item = SyntheticFlow.nameOf(key);
        this.demand = Math.max(0L, demand);
        this.tokensPerItem = Math.max(1L, tokensPerItem);
        this.into = into;
        this.intoName = intoName == null ? "" : intoName;
        this.modelName = modelName;
        this.label = label;
    }

    /**
     * Why {@code model} cannot generate {@code item} at {@code tokensPerItem}, or null when it can: it forecasts only,
     * or the item's tokens do not fit its window.
     */
    @Nullable
    public static OperationFailure refusal(final NeuralState.Loaded model, final String item,
                                           final long tokensPerItem) {
        if (!model.model().architecture().generates()) {
            return OperationFailure.of(NeuralTexts.NOT_A_GENERATOR, model.model().name(),
                    model.model().architecture().serializedName().toUpperCase(Locale.ROOT));
        }
        if (!ContextWindow.fits(tokensPerItem, model.model().window())) {
            return OperationFailure.of(NeuralTexts.WINDOW_TOO_SMALL, item, Long.toString(tokensPerItem),
                    model.model().name(), Long.toString(model.model().window()));
        }
        return null;
    }

    /** An INFER saved by {@link #saveState}, or null when the item it makes no longer reads. */
    @Nullable
    public static InferOperation restore(final CompoundTag tag, final ServerLevel level, final NetworkUuid network,
                                         final HolderLookup.Provider registries) {
        final StorageKey key = !tag.contains("Item") ? null : SavedValue.readOr(StorageKey.CODEC.parse(
                RegistryOps.create(NbtOps.INSTANCE, registries), tag.get("Item")), JsComputers.LOGGER,
                "the item a saved INFER was making", null);
        if (key == null) {
            return null;
        }
        final InferOperation infer = new InferOperation(
                tag.hasUUID(ID_KEY) ? tag.getUUID(ID_KEY) : UUID.randomUUID(), level, network, key,
                tag.getLong("Demand"), tag.getLong("TokensPerItem"),
                tag.hasUUID("Into") ? new NodeUuid(tag.getUUID("Into")) : null, tag.getString("IntoName"),
                tag.contains("ModelName") ? tag.getString("ModelName") : null, tag.getString("Label"));
        infer.made = Math.max(0L, Math.min(infer.demand, tag.getLong("Made")));
        infer.owed = Math.max(0L, Math.min(infer.made, tag.getLong("Owed")));
        infer.slop = Math.max(0L, tag.getLong("Slop"));
        infer.priority = OperationPriority.byId(tag.getByte("Priority"));
        final CompoundTag makers = tag.getCompound("MadeBy");
        for (final String machine : makers.getAllKeys()) {
            infer.madeBy.put(machine, makers.getLong(machine));
        }
        return infer;
    }

    @Override
    public CompoundTag saveState(final HolderLookup.Provider registries) {
        final CompoundTag tag = new CompoundTag();
        tag.putString(KIND_KEY, KIND);
        tag.putUUID(ID_KEY, operationId);
        SavedValue.written(StorageKey.CODEC.encodeStart(RegistryOps.create(NbtOps.INSTANCE, registries), key),
                JsComputers.LOGGER, "the item an INFER makes").ifPresent(saved -> tag.put("Item", saved));
        tag.putLong("Demand", demand);
        tag.putLong("TokensPerItem", tokensPerItem);
        if (into != null) {
            tag.putUUID("Into", into.value());
        }
        tag.putString("IntoName", intoName);
        if (modelName != null) {
            tag.putString("ModelName", modelName);
        }
        tag.putString("Label", label);
        tag.putLong("Made", made);
        tag.putLong("Owed", owed);
        tag.putLong("Slop", slop);
        tag.putByte("Priority", (byte) priority.id());
        final CompoundTag makers = new CompoundTag();
        madeBy.forEach(makers::putLong);
        tag.put("MadeBy", makers);
        return tag;
    }

    @Override
    public UUID operationId() {
        return operationId;
    }

    @Override
    public String typeId() {
        return ComputingOperations.INFER;
    }

    @Override
    public void tick(final long throughputBudget) {
        if (done) {
            return;
        }
        status = OperationRecord.STATUS_PROCESSING;
        if (ticks++ % LOOK_EVERY == 0) {
            look();
        }
        if (owed > 0L && store(owed) < owed) {
            return; // still no room for what it already made
        }
        if (serving.isEmpty()) {
            return;
        }
        final long now = level.getGameTime();
        for (final Serving each : serving.values()) {
            each.shares().ask(each.found.machine().node(), this, priority.id(), now);
        }
        final NeuralState state = NeuralState.of(level.getServer());
        long tokensUsed = 0L;
        for (final Serving each : serving.values()) {
            if (made >= demand) {
                break;
            }
            final long share = each.shares().shareOf(each.found.machine().node(), this, now);
            // The conversations with its language models hold theirs first, and the rest share what is left.
            final long full = each.onCard ? Hx1Cards.tokens() : Math.max(0L, each.found.machine().tokensFor(
                    each.model.model().bytes(), each.model.offload().memoryBp())
                    - TokenLeases.heldOn(each.found.machine().node()));
            final long tokens = share <= 0L ? 0L : BigInteger.valueOf(full).multiply(BigInteger.valueOf(share))
                    .divide(BigInteger.valueOf(TokenShares.WHOLE)).longValue();
            if (tokens <= 0L) {
                continue;
            }
            tokensUsed += tokens;
            state.countMachineTokens(each.found.machine().node(), now, tokens);
            NeuralMachines.worked(each.found, now, tokens, each.onCard ? Hx1Cards.tokens()
                    : each.found.machine().tokensFor(each.model.model().bytes(), each.model.offload().memoryBp()));
            each.carried = saturated(each.carried, saturatedTimes(tokens, each.model.model().architecture()
                    .factorMilli()));
            final long perItem = saturatedTimes(tokensPerItem, 1_000L);
            final long batch = Math.min(demand - made, each.carried / perItem);
            each.carried -= batch * perItem;
            if (batch <= 0L) {
                continue;
            }
            final long hits = each.hits.hits(batch, each.model.model().accuracyBp(item, ModelFile.Use.GENERATES),
                    each.model.model().architecture());
            final long stored = store(hits);
            madeBy.merge(each.found.name(), hits, Long::sum);
            made += hits;
            owed += hits - stored;
            makeSlop(batch - hits);
        }
        state.countTokens(network, now, tokensUsed);
        if (made >= demand && owed == 0L) {
            settle(OperationRecord.STATUS_COMPLETED, OperationFailure.NONE);
        }
    }

    @Override
    public boolean isDone() {
        return done;
    }

    @Override
    public boolean isWaiting() {
        return waiting && !done;
    }

    @Override
    public void abandon() {
        stop();
    }

    @Override
    public void cancel() {
        cancelled = true;
        stop();
    }

    @Override
    public OperationPriority priority() {
        return priority;
    }

    @Override
    public void setPriority(final OperationPriority priority) {
        this.priority = priority == null ? OperationPriority.DEFAULT : priority;
    }

    /*
     * The items it makes go into storage, into the server it was told when it was: that server leaving splits the
     * network under it. A machine serving it that goes only stops making for it.
     */
    @Override
    public boolean reaches(final NodeUuid node) {
        return node.equals(into);
    }

    @Override
    public String askedBy() {
        return label;
    }

    @Override
    public OperationRecord toRecord() {
        final List<OperationRecord.MoveRow> moves = new ArrayList<>();
        // Every machine that made some, the ones that since went off too.
        madeBy.forEach((machine, count) -> moves.add(new OperationRecord.MoveRow(machine, count,
                intoName.isEmpty() ? "network" : intoName)));
        if (slop > 0L) {
            moves.add(new OperationRecord.MoveRow("AI Slop", slop, intoName.isEmpty() ? "network" : intoName));
        }
        return new OperationRecord(operationId, OperationRecord.TYPE_INFER, key, demand, made, status, priority,
                moves, List.of(), 0L, 0L, cause).withQuery(AiStatements.infer(item, demand, intoName, modelName));
    }

    @Override
    public OperationRecord liveRecord() {
        if (done) {
            return toRecord();
        }
        return toRecord().withStatus(waiting ? OperationRecord.STATUS_WAITING : OperationRecord.STATUS_PROCESSING);
    }

    /** How many came out right so far. */
    public long made() {
        return made;
    }

    /** How many came out as AI Slop so far. */
    public long slop() {
        return slop;
    }

    /* Finds again the machines whose loaded model knows the item and can make it; waits when there are none. */
    private void look() {
        final NeuralState state = NeuralState.of(level.getServer());
        final Map<NodeUuid, Serving> now = new LinkedHashMap<>();
        // A reason keeps only plain words, so an item goes in one as a player types it rather than by its whole id.
        OperationFailure why = OperationFailure.of(NeuralTexts.NO_LOADED_MODEL, AiStatements.itemWord(item));
        for (final NeuralMachines.Found found : NeuralMachines.on(level, network)) {
            if (!found.machine().running()) {
                continue;
            }
            NeuralState.Loaded best = null;
            for (final NeuralState.Loaded loaded : state.loaded(found.machine().node())) {
                if (modelName != null && !loaded.isCalled(modelName)) {
                    continue;
                }
                if (!loaded.model().generates(item)) {
                    if (modelName != null) {
                        // It may have learned the item since: the machine serves the copy it loaded.
                        why = OperationFailure.of(NeuralTexts.SERVES_AS_LOADED, modelName, found.name());
                    }
                    continue;
                }
                final OperationFailure refused = refusal(loaded, item, tokensPerItem);
                if (refused != null) {
                    why = refused;
                    continue;
                }
                if (best == null || goodPerTick(found, loaded) > goodPerTick(found, best)) {
                    best = loaded;
                }
            }
            // A Tallas HX1 serves the model cast into it, on its own tokens, whatever else is loaded.
            final NeuralState.Loaded cast = Hx1Cards.castIn(found.os()).filter(model -> serves(state, model))
                    .map(model -> new NeuralState.Loaded(network, found.machine().node(), "", model, Offload.NONE))
                    .filter(model -> refusal(model, item, tokensPerItem) == null).orElse(null);
            final boolean onCard = cast != null && (best == null
                    || Hx1Cards.tokens() > found.machine().tokensFor(best.model().bytes(),
                    best.offload().memoryBp()));
            if (onCard) {
                best = cast;
            }
            if (best != null) {
                final Serving before = serving.get(found.machine().node());
                final Serving next = new Serving(found, best, onCard);
                if (before != null && before.model.model().id().equals(best.model().id())) {
                    next.carried = before.carried;
                    next.hits = before.hits;
                }
                now.put(found.machine().node(), next);
            }
        }
        serving.clear();
        serving.putAll(now);
        if (owed == 0L) {
            waiting = now.isEmpty();
            cause = !waiting ? OperationFailure.NONE : cardWithNoService(state).map(host -> OperationFailure.of(
                    NeuralTexts.HX1_NEEDS_SERVICE, host, AiStatements.itemWord(item))).orElse(why);
        }
    }

    /* Whether {@code cast}, the model a Tallas HX1 holds, makes the item, and is the one asked for when one was. */
    private boolean serves(final NeuralState state, final ModelFile cast) {
        // Asked for by its file's name as much as by its own: a card is cast from a file, and is the same model.
        return cast.generates(item) && (modelName == null || cast.name().equalsIgnoreCase(modelName)
                || state.model(network, modelName).filter(entry -> entry.model().id().equals(cast.id())).isPresent());
    }

    /*
     * The computer whose Tallas HX1 would serve it but for having no service to answer with, by name: with nothing
     * installed it is no machine of the AI's, and nothing else would tell its player why the card sits idle.
     */
    private Optional<String> cardWithNoService(final NeuralState state) {
        for (final NetworkHosts.Host host : NetworkHosts.on(level, network)) {
            final IOsHost computer = host.osHost().orElse(null);
            if (computer != null && !AiSoftware.serves(computer)
                    && Hx1Cards.castIn(computer).filter(model -> serves(state, model)).isPresent()) {
                return Optional.of(host.hostname());
            }
        }
        return Optional.empty();
    }

    /* The good items a machine makes a tick with a model: its tokens, the factor, the item's tokens, the accuracy. */
    private long goodPerTick(final NeuralMachines.Found found, final NeuralState.Loaded loaded) {
        final long tokens = found.machine().tokensFor(loaded.model().bytes(), loaded.offload().memoryBp());
        final Architecture architecture = loaded.model().architecture();
        return BigInteger.valueOf(tokens).multiply(BigInteger.valueOf(architecture.factorMilli()))
                .multiply(BigInteger.valueOf(loaded.model().accuracyBp(item, ModelFile.Use.GENERATES)))
                .divide(BigInteger.valueOf(tokensPerItem)).min(BigInteger.valueOf(Long.MAX_VALUE)).longValue();
    }

    /* Puts {@code count} of the item into storage, synthetic; how many went in. */
    private long store(final long count) {
        if (count <= 0L) {
            return 0L;
        }
        final long stored = SyntheticFlow.generating(() -> storage().insert(key, count));
        if (stored < count) {
            waiting = true;
            cause = OperationFailure.of(NeuralTexts.STORAGE_FULL);
        } else if (owed > 0L) {
            waiting = false;
            cause = OperationFailure.NONE;
        }
        if (owed > 0L) {
            owed -= Math.min(owed, stored);
        }
        return stored;
    }

    /* The misses of a batch, as AI Slop where there is room, unless the server turned it off. */
    private void makeSlop(final long misses) {
        if (misses <= 0L) {
            return;
        }
        slop += misses;
        if (AiSettings.slop()) {
            SyntheticFlow.generating(() -> storage().insert(StorageKey.of(AiSlop.ITEM.get()), misses));
        }
    }

    private NetworkStorage storage() {
        return into == null ? NetworkStorage.of(level, network) : NetworkStorage.ofServers(level, Set.of(into));
    }

    /* Ends it with what it made: complete only when everything asked for came out right. */
    private void stop() {
        if (done) {
            return;
        }
        if (made >= demand && owed == 0L) {
            settle(OperationRecord.STATUS_COMPLETED, OperationFailure.NONE);
        } else if (made > 0L) {
            settle(OperationRecord.STATUS_PARTIAL, cause);
        } else {
            settle(cancelled ? OperationRecord.STATUS_DISCARDED : OperationRecord.STATUS_FAILED, cause);
        }
    }

    private void settle(final byte how, final OperationFailure why) {
        status = how;
        cause = why;
        done = true;
        waiting = false;
    }

    private static long saturated(final long a, final long b) {
        return a > Long.MAX_VALUE - b ? Long.MAX_VALUE : a + b;
    }

    private static long saturatedTimes(final long a, final long b) {
        return Math.multiplyHigh(a, b) != 0L || a * b < 0L ? Long.MAX_VALUE : a * b;
    }

    /** One machine making the item for this INFER, with the model it makes it with. */
    private static final class Serving {
        private final NeuralMachines.Found found;
        private final NeuralState.Loaded model;
        /* Whether it is the model cast into the machine's Tallas HX1, which works on the card's tokens. */
        private final boolean onCard;
        private HitCounter hits = new HitCounter();
        private long carried;

        private Serving(final NeuralMachines.Found found, final NeuralState.Loaded model, final boolean onCard) {
            this.found = found;
            this.model = model;
            this.onCard = onCard;
        }

        /* Where it asks for its share of the machine: of its accelerators, or of the card that serves it. */
        private TokenShares<NodeUuid> shares() {
            return onCard ? CARD_SHARES : NeuralMachines.SHARES;
        }
    }
}
