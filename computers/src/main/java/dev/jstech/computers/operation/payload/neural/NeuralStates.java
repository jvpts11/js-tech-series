/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.neural;

import dev.jstech.computers.ai.DatasetFile;
import dev.jstech.computers.ai.ModelFile;
import dev.jstech.computers.blockentity.AbstractServerHostBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.RackUnitHost;
import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.hardware.CpuSpec;
import dev.jstech.computers.hardware.ExpansionCardKind;
import dev.jstech.computers.hardware.IExpansionCardSpec;
import dev.jstech.computers.hardware.NpuCardSpec;
import dev.jstech.computers.hardware.ThermalState;
import dev.jstech.computers.item.RackUnitItem;
import dev.jstech.computers.neural.AiMachine;
import dev.jstech.computers.neural.AiSettings;
import dev.jstech.computers.neural.AiSlop;
import dev.jstech.computers.neural.AiSoftware;
import dev.jstech.computers.neural.Hx1Cards;
import dev.jstech.computers.neural.LoadOperation;
import dev.jstech.computers.neural.NeuralFiles;
import dev.jstech.computers.neural.NeuralMachines;
import dev.jstech.computers.neural.NeuralState;
import dev.jstech.computers.neural.NeuralTexts;
import dev.jstech.computers.neural.NeuralWork;
import dev.jstech.computers.neural.TrainOperation;
import dev.jstech.computers.operation.INetworkOperation;
import dev.jstech.computers.operation.NetworkIndex;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.storage.ServerStore;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.synthetic.SyntheticBook;
import dev.jstech.computers.synthetic.SyntheticFlow;
import dev.jstech.core.format.UnitFormatter;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.jstechseries.network.ServerNode;
import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.util.ShortId;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * Builds what the Neural Manager shows (computers/docs/design/ai.md) out of the world's AI: the catalogue of models and
 * datasets, the machines and what each has loaded, the trainings in flight on the Mainframe, the synthetic counts of
 * the network's servers, the outside balance, and what needs a look.
 */
@TextHolder
public final class NeuralStates {

    public static final TextKey LOOK_COLLAPSED = TextKey.of("jsc.neural_manager.look.collapsed",
            "%s collapsed: %s%% of its samples were synthetic.");
    public static final TextKey LOOK_HELD = TextKey.of("jsc.neural_manager.look.held",
            "%s holds %s synthetic %s: sample from a server that holds none.");
    public static final TextKey LOOK_HOT = TextKey.of("jsc.neural_manager.look.hot",
            "%s runs at %s C and slows to %s%%: its rack wants its CDU.");
    public static final TextKey LOOK_SLOW = TextKey.of("jsc.neural_manager.look.slow",
            "%s runs at %s C and slows to %s%%.");
    public static final TextKey LOOK_WAFER_DRY = TextKey.of("jsc.neural_manager.look.wafer_dry",
            "The CS-3 in %s's rack sits idle: it is water-cooled, and the rack has no CDU.");
    public static final TextKey LOOK_WAITING = TextKey.of("jsc.neural_manager.look.waiting",
            "The training of %s waits: %s");

    /* The most generations a lineage goes back. */
    private static final int MOST_GENERATIONS = 8;
    private static final long MB = 1L << 20;
    private static final long TICKS_A_SECOND = 20L;

    private NeuralStates() {
    }

    /** What the Neural Manager on {@code computer} shows of {@code network}, with {@code note} as the last answer. */
    public static NeuralStatePayload build(final ServerLevel level, @Nullable final MainframeBlockEntity mainframe,
                                           final NetworkUuid network, final IOsHost computer, final Text note) {
        return build(level, mainframe, network, computer, false, note);
    }

    /** The same, {@code refused} saying whether the last action came to nothing, which {@code note} says why. */
    public static NeuralStatePayload build(final ServerLevel level, @Nullable final MainframeBlockEntity mainframe,
                                           final NetworkUuid network, final IOsHost computer, final boolean refused,
                                           final Text note) {
        final NeuralState state = NeuralState.of(level.getServer());
        final long now = level.getGameTime();
        final String networkName = NetworkNames.of(level.getServer(), network).orElse("");
        final List<NeuralMachines.Found> machines = NeuralMachines.on(level, network);
        final Map<NodeUuid, String> names = new HashMap<>();
        machines.forEach(found -> names.put(found.machine().node(), found.name()));
        final long[] hour = state.tokensLastHour(network, now);
        final List<Long> tokensHour = new ArrayList<>(hour.length);
        for (final long minute : hour) {
            tokensHour.add(minute);
        }
        final long tokensNow = hour.length == 0 ? 0L : hour[hour.length - 1] / 60L;
        final List<NeuralStatePayload.ModelRow> models = models(state, network, names, mainframe == null ? List.of()
                : NeuralWork.loadsUnderWay(mainframe));
        final List<NeuralStatePayload.DatasetRow> datasets = new ArrayList<>();
        for (final NeuralState.DatasetEntry entry : state.datasets(network)) {
            final DatasetFile file = entry.dataset();
            datasets.add(new NeuralStatePayload.DatasetRow(NeuralFiles.stem(entry.path()) + "."
                    + DatasetFile.EXTENSION, entry.path(), file.item(), file.learnable(), file.synthetic(),
                    file.source(), kindOf(file.kind())));
        }
        final List<NeuralStatePayload.TrainingRow> trainings = trainings(mainframe);
        final List<NeuralStatePayload.ServerRow> servers = new ArrayList<>();
        // The AI Racks numbered as their first AI Server comes, so each server's row says its rack.
        final Map<AbstractServerHostBlockEntity, Integer> racks = new IdentityHashMap<>();
        for (final NeuralMachines.Found found : machines) {
            servers.add(server(level, mainframe, state, found, racks));
        }
        final Map<StorageKey, long[]> synthetic = new LinkedHashMap<>();
        final List<Text> needs = new ArrayList<>();
        stores(level, network, synthetic, needs);
        final List<NeuralStatePayload.SyntheticRow> syntheticRows = new ArrayList<>();
        synthetic.forEach((key, counts) -> syntheticRows.add(new NeuralStatePayload.SyntheticRow(
                SyntheticFlow.nameOf(key), counts[0], counts[1])));
        syntheticRows.sort(Comparator.comparingInt(NeuralStatePayload.SyntheticRow::shareBp).reversed());
        String outsideItem = "";
        long outside = 0L;
        for (final Map.Entry<String, Long> entry : SyntheticBook.of(level.getServer()).outside().all().entrySet()) {
            if (entry.getValue() > outside) {
                outside = entry.getValue();
                outsideItem = entry.getKey();
            }
        }
        for (final NeuralStatePayload.ModelRow model : models) {
            if (model.collapsed()) {
                needs.addFirst(LOOK_COLLAPSED.with(model.name(), model.syntheticBp() / 100));
            }
        }
        final Set<AbstractServerHostBlockEntity> idleWafers = new HashSet<>();
        for (final NeuralMachines.Found found : machines) {
            // A CS-3 with no CDU in its rack sits idle: say so once for its rack.
            if (found.os() instanceof RackUnitHost unit && found.machine().aiServer()
                    && unit.rack().holdsUnit(RackUnitItem.Kind.CEREBRUM_CS3)
                    && !unit.rack().holdsUnit(RackUnitItem.Kind.RACK_CDU) && idleWafers.add(unit.rack())) {
                needs.add(LOOK_WAFER_DRY.with(found.name()));
            }
            final ThermalState thermal = found.os().thermal();
            if (thermal.known() && thermal.clockPercent() < 100) {
                final boolean noCdu = found.os() instanceof RackUnitHost unit && found.machine().aiServer()
                        && !unit.rack().holdsUnit(RackUnitItem.Kind.RACK_CDU);
                needs.add((noCdu ? LOOK_HOT : LOOK_SLOW).with(found.name(), thermal.celsius(),
                        thermal.clockPercent()));
            }
        }
        for (final NeuralStatePayload.TrainingRow training : trainings) {
            if (training.waiting()) {
                needs.add(LOOK_WAITING.with(training.model(), training.cause()));
            }
        }
        stale(state, network, names, needs);
        final List<String> machineNames = new ArrayList<>();
        machines.stream().filter(found -> found.machine().serves() || found.machine().framework())
                .forEach(found -> machineNames.add(found.name()));
        final List<String> storeNames = new ArrayList<>();
        for (final ServerNode server : NetworkSystem.get(level).serversOf(network)) {
            final Optional<String> name = NeuralFiles.host(level, network, server.nodeUuid())
                    .map(host -> host.hostname());
            name.ifPresent(storeNames::add);
        }
        return new NeuralStatePayload(networkName, frameworkName(computer), tokensNow, tokensHour, models, datasets,
                trainings, servers, syntheticRows, outside, outsideItem, needs, pc(level, mainframe, network,
                computer), machineNames, storeNames, log(mainframe), trained(mainframe), samples(level, network),
                refused, note);
    }

    /* The models a machine serves as they were before their files learned more: only a LOAD takes the new ones in. */
    private static void stale(final NeuralState state, final NetworkUuid network, final Map<NodeUuid, String> names,
                              final List<Text> needs) {
        state.allLoaded().forEach((machine, loaded) -> {
            for (final NeuralState.Loaded one : loaded) {
                if (one.network().equals(network) && state.model(network, one.model().id())
                        .filter(entry -> !entry.model().known().equals(one.model().known())).isPresent()) {
                    needs.add(NeuralTexts.SERVES_AS_LOADED.with(one.model().name(),
                            names.getOrDefault(machine, ShortId.of(machine.value().toString()))));
                }
            }
        });
    }

    /* The items a SAMPLE can read: those on the AI's list the network holds, as the list has them. */
    private static List<NeuralStatePayload.SampleRow> samples(final ServerLevel level, final NetworkUuid network) {
        final NetworkStorage storage = NetworkStorage.of(level, network);
        final List<NeuralStatePayload.SampleRow> out = new ArrayList<>();
        for (final String item : AiSettings.list().all().keySet()) {
            final StorageKey key = StorageKey.byName(item);
            final long held = key == null ? 0L : storage.count(key);
            if (held > 0L) {
                out.add(new NeuralStatePayload.SampleRow(item, held));
            }
        }
        return out;
    }

    /* The network's last trainings that ended, the newest first, as the Operations log keeps them. */
    private static List<NeuralStatePayload.LogRow> trained(@Nullable final MainframeBlockEntity mainframe) {
        final List<NeuralStatePayload.LogRow> out = new ArrayList<>();
        final List<OperationRecord> records = mainframe == null ? List.of() : mainframe.recentOperations();
        for (int i = records.size() - 1; i >= 0 && out.size() < NeuralStatePayload.MOST_LINES; i--) {
            if (records.get(i).type() == OperationRecord.TYPE_TRAIN) {
                out.add(logRow(records.get(i)));
            }
        }
        return out;
    }

    /* The network's last AI Operations: the settled ones the log keeps, then the ones in flight. */
    private static List<NeuralStatePayload.LogRow> log(@Nullable final MainframeBlockEntity mainframe) {
        final List<NeuralStatePayload.LogRow> out = new ArrayList<>();
        if (mainframe == null) {
            return out;
        }
        final List<OperationRecord> records = new ArrayList<>();
        for (final OperationRecord record : mainframe.recentOperations()) {
            if (isAi(record.type())) {
                records.add(record);
            }
        }
        for (final INetworkOperation operation : mainframe.liveOperations()) {
            final OperationRecord live = operation.liveRecord();
            if (isAi(live.type())) {
                records.add(live);
            }
        }
        for (final OperationRecord record : records.subList(Math.max(0, records.size()
                - NeuralStatePayload.MOST_LINES), records.size())) {
            out.add(logRow(record));
        }
        return out;
    }

    private static NeuralStatePayload.LogRow logRow(final OperationRecord record) {
        final String said = record.query().isEmpty() ? OperationRecord.typeName(record.type()) + " "
                + record.requested() + " " + SyntheticFlow.nameOf(record.key()) : record.query();
        final int tone = switch (record.status()) {
            case OperationRecord.STATUS_COMPLETED -> 0;
            case OperationRecord.STATUS_PARTIAL -> 2;
            case OperationRecord.STATUS_FAILED, OperationRecord.STATUS_DISCARDED -> 3;
            default -> 1;
        };
        final String result = record.type() == OperationRecord.TYPE_TRAIN
                || record.type() == OperationRecord.TYPE_LOAD
                ? (tone == 1 ? record.moved() * 100L / Math.max(1L, record.requested()) + "%"
                : OperationRecord.statusName(record.status()))
                : tone == 1 || tone == 2 ? UnitFormatter.forCurrentLocale().compact(record.moved())
                : OperationRecord.statusName(record.status());
        return new NeuralStatePayload.LogRow(said, result, tone);
    }

    private static boolean isAi(final byte type) {
        return type == OperationRecord.TYPE_SAMPLE || type == OperationRecord.TYPE_TRAIN
                || type == OperationRecord.TYPE_INFER || type == OperationRecord.TYPE_LOAD;
    }

    private static List<NeuralStatePayload.ModelRow> models(final NeuralState state, final NetworkUuid network,
                                                          final Map<NodeUuid, String> names,
                                                          final List<LoadOperation> loads) {
        final Map<String, NeuralState.ModelEntry> byPath = new HashMap<>();
        for (final NeuralState.ModelEntry entry : state.models(network)) {
            byPath.put(entry.path(), entry);
        }
        final Map<String, Integer> writing = new HashMap<>();
        for (final NeuralState.Creation creation : state.creations()) {
            if (creation.network().equals(network)) {
                writing.put(creation.path(), creation.permille());
            }
        }
        final List<NeuralStatePayload.ModelRow> out = new ArrayList<>();
        for (final NeuralState.ModelEntry entry : state.models(network)) {
            final ModelFile model = entry.model();
            final List<NeuralStatePayload.KnownRow> known = new ArrayList<>();
            for (final ModelFile.Known each : model.known()) {
                known.add(new NeuralStatePayload.KnownRow(each.item(), each.accuracyBp()));
            }
            final List<String> loadedOn = new ArrayList<>();
            state.allLoaded().forEach((machine, loaded) -> {
                for (final NeuralState.Loaded one : loaded) {
                    if (one.model().id().equals(model.id())) {
                        loadedOn.add(names.getOrDefault(machine, ShortId.of(machine.value().toString())));
                    }
                }
            });
            final LoadOperation loading = loads.stream().filter(load ->
                    load.model().model().id().equals(model.id())).findFirst().orElse(null);
            out.add(new NeuralStatePayload.ModelRow(model.id().toString(), model.name(),
                    NeuralFiles.stem(entry.path()), entry.path(), model.icon(), model.tile(),
                    model.architecture().serializedName(), model.parameters(), model.bytes(), model.syntheticBp(),
                    model.collapsed(), writing.getOrDefault(entry.path(), model.writtenPermille()), known,
                    String.join(", ", loadedOn), lineage(entry, byPath), !model.architecture().generates(),
                    model.speaks(), loading == null ? "" : loading.machineName(),
                    loading == null ? 0 : loading.percent(), names.getOrDefault(entry.via(), "")));
        }
        return out;
    }

    /* The generations a model came from, following the files each was trained from, the first first. */
    private static List<NeuralStatePayload.LineageRow> lineage(final NeuralState.ModelEntry entry,
                                                              final Map<String, NeuralState.ModelEntry> byPath) {
        final List<NeuralStatePayload.LineageRow> backwards = new ArrayList<>();
        NeuralState.ModelEntry at = entry;
        for (int i = 0; i < MOST_GENERATIONS && at != null; i++) {
            backwards.add(new NeuralStatePayload.LineageRow(NeuralFiles.stem(at.path()), at.model().syntheticBp()));
            final String parent = at.model().parent();
            at = parent.isEmpty() || parent.equals(at.path()) ? null : byPath.get(parent);
        }
        final List<NeuralStatePayload.LineageRow> out = new ArrayList<>();
        for (int i = backwards.size() - 1; i >= 0; i--) {
            out.add(backwards.get(i));
        }
        return out;
    }

    private static List<NeuralStatePayload.TrainingRow> trainings(@Nullable final MainframeBlockEntity mainframe) {
        final List<NeuralStatePayload.TrainingRow> out = new ArrayList<>();
        if (mainframe == null) {
            return out;
        }
        for (final INetworkOperation operation : mainframe.liveOperations()) {
            if (!(operation instanceof TrainOperation training) || training.isDone()) {
                continue;
            }
            final ModelFile model = training.model().model();
            final DatasetFile dataset = training.dataset().dataset();
            final ModelFile reached = model.trainedOn(dataset, model.parent());
            final List<NeuralStatePayload.KnownRow> validation = new ArrayList<>();
            for (final ModelFile.Known each : reached.known()) {
                validation.add(new NeuralStatePayload.KnownRow(each.item(), each.accuracyBp()));
            }
            out.add(new NeuralStatePayload.TrainingRow(ShortId.of(training.operationId().toString()), model.name(),
                    model.icon(), NeuralFiles.stem(training.dataset().path()) + "." + DatasetFile.EXTENSION,
                    dataset.item(), training.machineName(), (int) training.permille(), training.ticksLeft(),
                    training.checkpointEvery(), reached.accuracyBp(dataset.item(),
                    ModelFile.Use.of(dataset.kind())), dataset.learnable(),
                    dataset.synthetic(), training.paused(), training.waiting(), training.causeText(), validation));
        }
        return out;
    }

    /* One machine, its cards painted by the models in their memory, in the order they were loaded. */
    private static NeuralStatePayload.ServerRow server(final ServerLevel level,
                                                       @Nullable final MainframeBlockEntity mainframe,
                                                       final NeuralState state, final NeuralMachines.Found found,
                                                       final Map<AbstractServerHostBlockEntity, Integer> racks) {
        final AiMachine machine = found.machine();
        final ThermalState thermal = found.os().thermal();
        final ComputerBuild build = found.os().currentBuild();
        final List<Integer> cards = new ArrayList<>();
        if (build != null) {
            for (final ComputerBuild.Graphics graphics : build.graphics()) {
                for (int i = 0; i < Math.max(1, graphics.cards()); i++) {
                    cards.add(graphics.card().vramMb());
                }
            }
        }
        final List<NeuralState.Loaded> loaded = state.loaded(machine.node());
        final List<NeuralStatePayload.CardRow> rows = new ArrayList<>();
        int model = 0;
        long left = loaded.isEmpty() ? 0L : loaded.getFirst().offload().vramBytes();
        for (final int vram : cards) {
            while (model < loaded.size() && left <= 0L) {
                model++;
                left = model < loaded.size() ? loaded.get(model).offload().vramBytes() : 0L;
            }
            if (model < loaded.size()) {
                final ModelFile file = loaded.get(model).model();
                rows.add(new NeuralStatePayload.CardRow(vram, file.name(), file.icon(), file.tile()));
                left -= (long) vram * MB;
            } else {
                rows.add(new NeuralStatePayload.CardRow(vram, "", "", ""));
            }
        }
        int rack = 0;
        int cooled = -1;
        int shelf = 0;
        int joined = 0;
        int wafers = 0;
        if (found.os() instanceof RackUnitHost unit && machine.aiServer()) {
            final AbstractServerHostBlockEntity cabinet = unit.rack();
            rack = racks.computeIfAbsent(cabinet, any -> racks.size() + 1);
            cooled = cabinet.holdsUnit(RackUnitItem.Kind.RACK_CDU) ? cabinet.liquidCooledWatts() : -1;
            shelf = cabinet.shelfUnits();
            joined = cabinet.holdsUnit(RackUnitItem.Kind.GPU_SWITCH) ? cardsOf(cabinet) : 0;
            wafers = cabinet.unitsHeld(RackUnitItem.Kind.CEREBRUM_CS3);
        }
        return new NeuralStatePayload.ServerRow(found.name(), thermal.known() ? thermal.celsius() : -1,
                thermal.known() ? thermal.clockPercent() : 100, machine.inferTokens() * 20L, machine.aiServer(),
                machine.running(), rows, machine.vramBytes(), machine.memoryBytes(), rack, cooled, shelf, joined,
                wafers, MachineRows.of(level, found, mainframe));
    }

    /* The graphics cards on the AI Servers of {@code cabinet}, which its GPU Interconnect Switch joins into one. */
    private static int cardsOf(final AbstractServerHostBlockEntity cabinet) {
        int cards = 0;
        for (int row = 0; row < AbstractServerHostBlockEntity.CAPACITY_U; row++) {
            final ComputerBuild build = cabinet.aiServerAt(row) ? cabinet.buildIn(row) : null;
            if (build != null) {
                for (final ComputerBuild.Graphics graphics : build.graphics()) {
                    cards += Math.max(1, graphics.cards());
                }
            }
        }
        return cards;
    }

    /* The synthetic counts of the network's servers, item by item, and the servers that hold too many. */
    private static void stores(final ServerLevel level, final NetworkUuid network,
                               final Map<StorageKey, long[]> synthetic, final List<Text> needs) {
        final List<Map<StorageKey, Long>> views = new ArrayList<>();
        final StorageKey slop = StorageKey.of(AiSlop.ITEM.get());
        for (final ServerNode server : NetworkSystem.get(level).serversOf(network)) {
            final ServerStore store = NetworkIndex.storeOf(level, server.nodeUuid());
            if (store == null) {
                continue;
            }
            final Map<StorageKey, Long> view = store.view();
            views.add(view);
            for (final Map.Entry<StorageKey, Long> entry : store.synthetic().entrySet()) {
                // All AI Slop there is was made by a model: its share says nothing, and nobody is after pure slop.
                if (entry.getKey().equals(slop)) {
                    continue;
                }
                final long held = view.getOrDefault(entry.getKey(), 0L);
                final long[] counts = synthetic.computeIfAbsent(entry.getKey(), any -> new long[2]);
                counts[0] += entry.getValue();
                if (held > 0L && entry.getValue() * 2L > held) {
                    needs.add(LOOK_HELD.with(NeuralFiles.host(level, network, server.nodeUuid())
                                    .map(host -> host.hostname()).orElse(ShortId.of(server.nodeUuid().value()
                                            .toString())),
                            UnitFormatter.forCurrentLocale().compact(entry.getValue()),
                            GameText.of(entry.getKey().displayName())));
                }
            }
        }
        // Counted once every server was seen: one before the first with a synthetic copy holds of that item as well.
        for (final Map.Entry<StorageKey, long[]> entry : synthetic.entrySet()) {
            for (final Map<StorageKey, Long> view : views) {
                entry.getValue()[1] += view.getOrDefault(entry.getKey(), 0L);
            }
        }
    }

    /* The computer's own page: on one that serves models, or runs them on a processor or a card of its own. */
    private static NeuralStatePayload.PcRow pc(final ServerLevel level, @Nullable final MainframeBlockEntity mainframe,
                                               final NetworkUuid network, final IOsHost computer) {
        final ComputerBuild build = computer.currentBuild();
        if (build == null || computer.nodeUuid() == null) {
            return NeuralStatePayload.PcRow.NONE;
        }
        int tops = 0;
        for (final CpuSpec cpu : build.cpus()) {
            tops += cpu.npuTops();
        }
        int npuCards = 0;
        for (final IExpansionCardSpec card : build.cardsOfKind(ExpansionCardKind.NPU)) {
            if (card instanceof NpuCardSpec npu && !Hx1Cards.isHx1(npu)) {
                tops += npu.tops();
                npuCards++;
            }
        }
        final String hx1 = Hx1Cards.castIn(computer).map(ModelFile::name).orElse("");
        final Optional<NeuralMachines.Found> found = NeuralMachines.at(level, network, computer.nodeUuid());
        final boolean serves = found.filter(each -> each.machine().serves()).isPresent();
        if (!serves && tops <= 0 && hx1.isEmpty()) {
            return NeuralStatePayload.PcRow.NONE;
        }
        return new NeuralStatePayload.PcRow(true, tops, npuCards, hx1, found.map(NeuralMachines.Found::name)
                .orElse(""), found.map(each -> MachineRows.of(level, each, mainframe)).orElse(MachineRow.NONE));
    }

    private static String frameworkName(final IOsHost computer) {
        final ResourceLocation framework = AiSoftware.framework(computer);
        if (framework == null) {
            return "";
        }
        final ProgramSpec spec = OsRegistry.getProgram(framework);
        return spec == null ? framework.getPath() : spec.displayName();
    }

    /* The number a dataset row carries for its kind, as the Neural Manager reads it: an add-on's reads as items. */
    private static int kindOf(final DatasetFile.Kind kind) {
        return switch (kind) {
            case STOCK -> 1;
            case PLANS -> 2;
            case ITEMS, CUSTOM -> 0;
        };
    }
}
