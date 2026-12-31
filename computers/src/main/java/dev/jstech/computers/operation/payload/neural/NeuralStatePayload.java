/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.neural;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextBounds;
import dev.jstech.core.text.TextCodecs;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * What the Neural Manager shows of a network's AI (computers/docs/design/ai.md), as the computer it runs on sees it:
 * the tokens of the last hour, the models with their names, icons, what they know and their lineage, the datasets with
 * their synthetic share, the trainings, each AI Server's cards painted by the model in them, the synthetic share in
 * storage and the outside balance, what needs a look, and, on a computer that runs models itself, its own page.
 *
 * @param hostPos    the computer it is the answer to, whose windows show it; {@link IHostAddress#NOWHERE} for none said
 * @param network    the network's name
 * @param framework  the newest AI framework on the computer, or empty
 * @param tokensNow  the tokens the network generates a second now
 * @param tokensHour the tokens generated each minute of the last hour, the oldest first
 * @param models     the models on the network's disks
 * @param datasets   the datasets on them
 * @param trainings  the trainings running
 * @param servers    the machines that train and serve
 * @param synthetic  the items with synthetic ones in storage, the most synthetic first
 * @param outside    how many of {@code outsideItem} are synthetic outside the networks
 * @param outsideItem the item with the largest outside balance, or empty
 * @param needs      what needs a look
 * @param pc         the computer's own page, empty on one that runs no models itself
 * @param machines   the machines a model can be loaded on and trained on, by name
 * @param stores     the servers items can be generated into and sampled from, by name
 * @param log        the network's last AI Operations, the newest last
 * @param trained    the network's last trainings that ended, the newest first
 * @param samples    the items on the AI's list the network holds, which a SAMPLE can read
 * @param refused    whether the last action was refused, which {@code note} then says why
 * @param note       what came of the last action, or empty
 */
public record NeuralStatePayload(IHostAddress hostPos, String network, String framework, long tokensNow,
                                 List<Long> tokensHour, List<ModelRow> models, List<DatasetRow> datasets,
                                 List<TrainingRow> trainings, List<ServerRow> servers, List<SyntheticRow> synthetic,
                                 long outside, String outsideItem, List<Text> needs, PcRow pc, List<String> machines,
                                 List<String> stores, List<LogRow> log, List<LogRow> trained, List<SampleRow> samples,
                                 boolean refused, Text note) implements CustomPacketPayload {

    public static final int MOST_MODELS = 64;
    public static final int MOST_DATASETS = 64;
    public static final int MOST_TRAININGS = 16;
    public static final int MOST_SERVERS = 32;
    public static final int MOST_CARDS = 16;
    public static final int MOST_ITEMS = 16;
    public static final int MOST_LINES = 8;
    public static final int MOST_NAMES = 64;
    public static final int MINUTES = 60;
    private static final int NAME = 64;
    private static final int PATH = 160;
    private static final int ITEM = 128;

    public static final CustomPacketPayload.Type<NeuralStatePayload> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "neural_state"));
    public static final StreamCodec<RegistryFriendlyByteBuf, NeuralStatePayload> STREAM_CODEC =
            StreamCodec.of(NeuralStatePayload::write, NeuralStatePayload::read);

    public NeuralStatePayload {
        network = TextBounds.clip(network, NAME);
        framework = TextBounds.clip(framework, NAME);
        tokensHour = capped(tokensHour, MINUTES);
        models = capped(models, MOST_MODELS);
        datasets = capped(datasets, MOST_DATASETS);
        trainings = capped(trainings, MOST_TRAININGS);
        servers = capped(servers, MOST_SERVERS);
        synthetic = capped(synthetic, MOST_ITEMS);
        outsideItem = TextBounds.clip(outsideItem, ITEM);
        needs = capped(needs, MOST_LINES);
        machines = capped(machines, MOST_NAMES).stream().map(name -> TextBounds.clip(name, NAME)).toList();
        stores = capped(stores, MOST_NAMES).stream().map(name -> TextBounds.clip(name, NAME)).toList();
        log = capped(log, MOST_LINES);
        trained = capped(trained, MOST_LINES);
        // Every item the server's list has and the network holds: as many as the server lists.
        samples = List.copyOf(samples);
    }

    /** The state as it stands, an answer to nobody yet. */
    public NeuralStatePayload(final String network, final String framework, final long tokensNow,
                              final List<Long> tokensHour, final List<ModelRow> models,
                              final List<DatasetRow> datasets, final List<TrainingRow> trainings,
                              final List<ServerRow> servers, final List<SyntheticRow> synthetic, final long outside,
                              final String outsideItem, final List<Text> needs, final PcRow pc,
                              final List<String> machines, final List<String> stores, final List<LogRow> log,
                              final List<LogRow> trained, final List<SampleRow> samples, final boolean refused,
                              final Text note) {
        this(IHostAddress.NOWHERE, network, framework, tokensNow, tokensHour, models, datasets, trainings, servers,
                synthetic, outside, outsideItem, needs, pc, machines, stores, log, trained, samples, refused, note);
    }

    /** The same state, as the answer to the computer at {@code host}. */
    public NeuralStatePayload answering(final IHostAddress host) {
        return new NeuralStatePayload(host, network, framework, tokensNow, tokensHour, models, datasets, trainings,
                servers, synthetic, outside, outsideItem, needs, pc, machines, stores, log, trained, samples, refused,
                note);
    }

    /** A state with nothing in it, for a computer that is not on a network. */
    public static NeuralStatePayload empty(final String network, final Text note) {
        return new NeuralStatePayload(network, "", 0L, List.of(), List.of(), List.of(), List.of(), List.of(),
                List.of(), 0L, "", List.of(), PcRow.NONE, List.of(), List.of(), List.of(), List.of(), List.of(),
                true, note);
    }

    @Override
    public CustomPacketPayload.Type<NeuralStatePayload> type() {
        return TYPE;
    }

    private static void write(final RegistryFriendlyByteBuf buf, final NeuralStatePayload state) {
        IHostAddress.write(buf, state.hostPos);
        buf.writeUtf(state.network, NAME);
        buf.writeUtf(state.framework, NAME);
        buf.writeVarLong(state.tokensNow);
        list(buf, state.tokensHour, FriendlyByteBuf::writeVarLong);
        list(buf, state.models, ModelRow::write);
        list(buf, state.datasets, DatasetRow::write);
        list(buf, state.trainings, TrainingRow::write);
        list(buf, state.servers, ServerRow::write);
        list(buf, state.synthetic, SyntheticRow::write);
        buf.writeVarLong(state.outside);
        buf.writeUtf(state.outsideItem, ITEM);
        list(buf, state.needs, (out, line) -> TextCodecs.STREAM_CODEC.encode(out, line));
        PcRow.write(buf, state.pc);
        list(buf, state.machines, (out, name) -> out.writeUtf(name, NAME));
        list(buf, state.stores, (out, name) -> out.writeUtf(name, NAME));
        list(buf, state.log, LogRow::write);
        list(buf, state.trained, LogRow::write);
        list(buf, state.samples, SampleRow::write);
        buf.writeBoolean(state.refused);
        TextCodecs.STREAM_CODEC.encode(buf, state.note);
    }

    private static NeuralStatePayload read(final RegistryFriendlyByteBuf buf) {
        return new NeuralStatePayload(IHostAddress.read(buf), buf.readUtf(NAME), buf.readUtf(NAME), buf.readVarLong(),
                list(buf, MINUTES, FriendlyByteBuf::readVarLong), list(buf, MOST_MODELS, ModelRow::read),
                list(buf, MOST_DATASETS, DatasetRow::read), list(buf, MOST_TRAININGS, TrainingRow::read),
                list(buf, MOST_SERVERS, ServerRow::read), list(buf, MOST_ITEMS, SyntheticRow::read),
                buf.readVarLong(), buf.readUtf(ITEM), list(buf, MOST_LINES, TextCodecs.STREAM_CODEC::decode),
                PcRow.read(buf), list(buf, MOST_NAMES, in -> in.readUtf(NAME)),
                list(buf, MOST_NAMES, in -> in.readUtf(NAME)), list(buf, MOST_LINES, LogRow::read),
                list(buf, MOST_LINES, LogRow::read), list(buf, Integer.MAX_VALUE, SampleRow::read),
                buf.readBoolean(), TextCodecs.STREAM_CODEC.decode(buf));
    }

    private static <T> List<T> capped(final List<T> list, final int most) {
        return List.copyOf(list.size() > most ? list.subList(0, most) : list);
    }

    private static <T> void list(final FriendlyByteBuf buf, final List<T> list,
                                 final BiConsumer<FriendlyByteBuf, T> one) {
        buf.writeVarInt(list.size());
        for (final T each : list) {
            one.accept(buf, each);
        }
    }

    private static <T> List<T> list(final FriendlyByteBuf buf, final int most,
                                    final Function<FriendlyByteBuf, T> one) {
        final int count = buf.readVarInt();
        if (count < 0 || count > most) {
            throw new IllegalArgumentException("a list of " + count + " is longer than the " + most + " it may be");
        }
        final List<T> out = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            out.add(one.apply(buf));
        }
        return out;
    }

    /** One item a model knows, and its accuracy on it in basis points. */
    public record KnownRow(String item, int bp) {

        public KnownRow {
            item = TextBounds.clip(item, ITEM);
        }

        static void write(final FriendlyByteBuf buf, final KnownRow row) {
            buf.writeUtf(row.item, ITEM);
            buf.writeVarInt(row.bp);
        }

        static KnownRow read(final FriendlyByteBuf buf) {
            return new KnownRow(buf.readUtf(ITEM), buf.readVarInt());
        }
    }

    /** One generation of a model's lineage: its file's name and its synthetic share. */
    public record LineageRow(String name, int syntheticBp) {

        public LineageRow {
            name = TextBounds.clip(name, NAME);
        }

        static void write(final FriendlyByteBuf buf, final LineageRow row) {
            buf.writeUtf(row.name, NAME);
            buf.writeVarInt(row.syntheticBp);
        }

        static LineageRow read(final FriendlyByteBuf buf) {
            return new LineageRow(buf.readUtf(NAME), buf.readVarInt());
        }
    }

    /**
     * One model.
     *
     * @param id           what it is, whatever its file is called
     * @param name         the name the player gave it
     * @param file         its file's name, without the extension
     * @param path         its file's path
     * @param icon         its icon, {@code item:<id>} or {@code symbol:<name>}
     * @param tile         its tile's colour, as #rrggbb
     * @param architecture what it is built on
     * @param parameters   how many parameters it has
     * @param bytes        what it weighs
     * @param syntheticBp  the synthetic share of what it learned
     * @param collapsed    whether it collapsed
     * @param writtenPermille how much of its weights is written
     * @param known        what it knows
     * @param loadedOn     the machines it is loaded on, by name, or empty
     * @param lineage      its generations, the first first, itself last
     * @param forecasts    whether it forecasts rather than generates
     * @param speaks       whether it is a language model, which comes trained and is taught nothing more
     * @param loadingOn    the machine it is being loaded on, or empty while no LOAD of it is under way
     * @param loadingPercent how much of it that LOAD has read, in whole percent
     * @param on           the machine whose disk its file is on, by name, or empty for one not known now
     */
    public record ModelRow(String id, String name, String file, String path, String icon, String tile,
                           String architecture, long parameters, long bytes, int syntheticBp, boolean collapsed,
                           int writtenPermille, List<KnownRow> known, String loadedOn, List<LineageRow> lineage,
                           boolean forecasts, boolean speaks, String loadingOn, int loadingPercent, String on) {

        public ModelRow {
            id = TextBounds.clip(id, NAME);
            name = TextBounds.clip(name, NAME);
            file = TextBounds.clip(file, NAME);
            path = TextBounds.clip(path, PATH);
            icon = TextBounds.clip(icon, ITEM);
            tile = TextBounds.clip(tile, NAME);
            architecture = TextBounds.clip(architecture, NAME);
            known = capped(known, MOST_ITEMS);
            loadedOn = TextBounds.clip(loadedOn, PATH);
            lineage = capped(lineage, MOST_LINES);
            loadingOn = TextBounds.clip(loadingOn, NAME);
            on = TextBounds.clip(on, NAME);
        }

        static void write(final FriendlyByteBuf buf, final ModelRow row) {
            buf.writeUtf(row.id, NAME);
            buf.writeUtf(row.name, NAME);
            buf.writeUtf(row.file, NAME);
            buf.writeUtf(row.path, PATH);
            buf.writeUtf(row.icon, ITEM);
            buf.writeUtf(row.tile, NAME);
            buf.writeUtf(row.architecture, NAME);
            buf.writeVarLong(row.parameters);
            buf.writeVarLong(row.bytes);
            buf.writeVarInt(row.syntheticBp);
            buf.writeBoolean(row.collapsed);
            buf.writeVarInt(row.writtenPermille);
            list(buf, row.known, KnownRow::write);
            buf.writeUtf(row.loadedOn, PATH);
            list(buf, row.lineage, LineageRow::write);
            buf.writeBoolean(row.forecasts);
            buf.writeBoolean(row.speaks);
            buf.writeUtf(row.loadingOn, NAME);
            buf.writeVarInt(row.loadingPercent);
            buf.writeUtf(row.on, NAME);
        }

        static ModelRow read(final FriendlyByteBuf buf) {
            return new ModelRow(buf.readUtf(NAME), buf.readUtf(NAME), buf.readUtf(NAME), buf.readUtf(PATH),
                    buf.readUtf(ITEM), buf.readUtf(NAME), buf.readUtf(NAME), buf.readVarLong(), buf.readVarLong(),
                    buf.readVarInt(), buf.readBoolean(), buf.readVarInt(), list(buf, MOST_ITEMS, KnownRow::read),
                    buf.readUtf(PATH), list(buf, MOST_LINES, LineageRow::read), buf.readBoolean(), buf.readBoolean(),
                    buf.readUtf(NAME), buf.readVarInt(), buf.readUtf(NAME));
        }

        /** Whether its weights are all written. */
        public boolean made() {
            return writtenPermille >= 1_000;
        }
    }

    /**
     * One dataset.
     *
     * @param file      its file's name
     * @param path      its file's path
     * @param item      its item, or the database of a plans dataset
     * @param samples   its samples, or a stock series' days
     * @param synthetic how many of its samples are synthetic
     * @param source    the server it was read from, empty for every server
     * @param kind      0 for items or an add-on's kind, 1 for a stock series, 2 for plans
     */
    public record DatasetRow(String file, String path, String item, long samples, long synthetic, String source,
                             int kind) {

        public DatasetRow {
            file = TextBounds.clip(file, NAME);
            path = TextBounds.clip(path, PATH);
            item = TextBounds.clip(item, ITEM);
            source = TextBounds.clip(source, NAME);
        }

        static void write(final FriendlyByteBuf buf, final DatasetRow row) {
            buf.writeUtf(row.file, NAME);
            buf.writeUtf(row.path, PATH);
            buf.writeUtf(row.item, ITEM);
            buf.writeVarLong(row.samples);
            buf.writeVarLong(row.synthetic);
            buf.writeUtf(row.source, NAME);
            buf.writeVarInt(row.kind);
        }

        static DatasetRow read(final FriendlyByteBuf buf) {
            return new DatasetRow(buf.readUtf(NAME), buf.readUtf(PATH), buf.readUtf(ITEM), buf.readVarLong(),
                    buf.readVarLong(), buf.readUtf(NAME), buf.readVarInt());
        }
    }

    /**
     * One training running.
     *
     * @param id              its Operation's short id
     * @param model           the model's name
     * @param icon            the model's icon
     * @param dataset         the dataset's file
     * @param item            the item it learns
     * @param machine         the machine it runs on
     * @param permille        how much is done
     * @param ticksLeft       how long it has to go, -1 while its machine is off
     * @param checkpointEvery how often it writes a checkpoint, in ticks
     * @param reachesBp       the accuracy it reaches on the item
     * @param samples         the dataset's samples
     * @param synthetic       how many of them are synthetic
     * @param paused          whether it is paused
     * @param waiting         whether it waits for its machine
     * @param cause           why it waits, or what went wrong last
     * @param validation      the model's accuracy on each item it knows, as it stands
     */
    public record TrainingRow(String id, String model, String icon, String dataset, String item, String machine,
                              int permille, long ticksLeft, long checkpointEvery, int reachesBp, long samples,
                              long synthetic, boolean paused, boolean waiting, Text cause, List<KnownRow> validation) {

        public TrainingRow {
            id = TextBounds.clip(id, NAME);
            model = TextBounds.clip(model, NAME);
            icon = TextBounds.clip(icon, ITEM);
            dataset = TextBounds.clip(dataset, NAME);
            item = TextBounds.clip(item, ITEM);
            machine = TextBounds.clip(machine, NAME);
            validation = capped(validation, MOST_ITEMS);
        }

        static void write(final FriendlyByteBuf buf, final TrainingRow row) {
            buf.writeUtf(row.id, NAME);
            buf.writeUtf(row.model, NAME);
            buf.writeUtf(row.icon, ITEM);
            buf.writeUtf(row.dataset, NAME);
            buf.writeUtf(row.item, ITEM);
            buf.writeUtf(row.machine, NAME);
            buf.writeVarInt(row.permille);
            buf.writeVarLong(row.ticksLeft + 1L);
            buf.writeVarLong(row.checkpointEvery);
            buf.writeVarInt(row.reachesBp);
            buf.writeVarLong(row.samples);
            buf.writeVarLong(row.synthetic);
            buf.writeBoolean(row.paused);
            buf.writeBoolean(row.waiting);
            TextCodecs.STREAM_CODEC.encode(buf, row.cause);
            list(buf, row.validation, KnownRow::write);
        }

        static TrainingRow read(final FriendlyByteBuf buf) {
            return new TrainingRow(buf.readUtf(NAME), buf.readUtf(NAME), buf.readUtf(ITEM), buf.readUtf(NAME),
                    buf.readUtf(ITEM), buf.readUtf(NAME), buf.readVarInt(), buf.readVarLong() - 1L,
                    buf.readVarLong(), buf.readVarInt(), buf.readVarLong(), buf.readVarLong(), buf.readBoolean(),
                    buf.readBoolean(), TextCodecs.STREAM_CODEC.decode(buf), list(buf, MOST_ITEMS, KnownRow::read));
        }
    }

    /** One card of a machine, and the model in its memory, empty when it holds none. */
    public record CardRow(int vramMb, String model, String icon, String tile) {

        public CardRow {
            model = TextBounds.clip(model, NAME);
            icon = TextBounds.clip(icon, ITEM);
            tile = TextBounds.clip(tile, NAME);
        }

        static void write(final FriendlyByteBuf buf, final CardRow row) {
            buf.writeVarInt(row.vramMb);
            buf.writeUtf(row.model, NAME);
            buf.writeUtf(row.icon, ITEM);
            buf.writeUtf(row.tile, NAME);
        }

        static CardRow read(final FriendlyByteBuf buf) {
            return new CardRow(buf.readVarInt(), buf.readUtf(NAME), buf.readUtf(ITEM), buf.readUtf(NAME));
        }
    }

    /**
     * One machine that trains or serves.
     *
     * @param name            its name
     * @param celsius         its temperature, below zero when not known
     * @param clockPercent    what its heat leaves of its speed
     * @param tokensPerSecond the tokens it generates a second at full work
     * @param aiServer        whether it is an AI Server
     * @param running         whether it is on
     * @param cards           its cards, each painted by the model in its memory
     * @param vramBytes       its video memory
     * @param memoryBytes     its system memory
     * @param rack            the AI Rack it sits in, counted from 1 across the network; 0 for none
     * @param cooled          the heat that rack's water carried away in the last second, in watts; below zero when
     *                        the rack holds no Rack CDU
     * @param shelf           the supply units of that rack's Power Shelf; 0 for no shelf
     * @param joined          the cards that rack's GPU Interconnect Switch joins into one; 0 for no switch
     * @param wafers          the Cerebrum CS-3s that rack holds, whose wafers its AI Servers share; 0 for none
     * @param machine         what its cards hold and how hard they work
     */
    public record ServerRow(String name, int celsius, int clockPercent, long tokensPerSecond, boolean aiServer,
                            boolean running, List<CardRow> cards, long vramBytes, long memoryBytes, int rack,
                            int cooled, int shelf, int joined, int wafers, MachineRow machine) {

        public ServerRow {
            name = TextBounds.clip(name, NAME);
            cards = capped(cards, MOST_CARDS);
        }

        static void write(final FriendlyByteBuf buf, final ServerRow row) {
            buf.writeUtf(row.name, NAME);
            buf.writeVarInt(row.celsius + 1_000);
            buf.writeVarInt(row.clockPercent);
            buf.writeVarLong(row.tokensPerSecond);
            buf.writeBoolean(row.aiServer);
            buf.writeBoolean(row.running);
            list(buf, row.cards, CardRow::write);
            buf.writeVarLong(row.vramBytes);
            buf.writeVarLong(row.memoryBytes);
            buf.writeVarInt(row.rack);
            buf.writeVarInt(row.cooled + 1);
            buf.writeVarInt(row.shelf);
            buf.writeVarInt(row.joined);
            buf.writeVarInt(row.wafers);
            MachineRow.STREAM_CODEC.encode(buf, row.machine);
        }

        static ServerRow read(final FriendlyByteBuf buf) {
            return new ServerRow(buf.readUtf(NAME), buf.readVarInt() - 1_000, buf.readVarInt(), buf.readVarLong(),
                    buf.readBoolean(), buf.readBoolean(), list(buf, MOST_CARDS, CardRow::read), buf.readVarLong(),
                    buf.readVarLong(), buf.readVarInt(), buf.readVarInt() - 1, buf.readVarInt(), buf.readVarInt(),
                    buf.readVarInt(), MachineRow.STREAM_CODEC.decode(buf));
        }
    }

    /** One item a SAMPLE can read: one on the AI's list, and how many of it the network holds. */
    public record SampleRow(String item, long held) {

        public SampleRow {
            item = TextBounds.clip(item, ITEM);
        }

        static void write(final FriendlyByteBuf buf, final SampleRow row) {
            buf.writeUtf(row.item, ITEM);
            buf.writeVarLong(row.held);
        }

        static SampleRow read(final FriendlyByteBuf buf) {
            return new SampleRow(buf.readUtf(ITEM), buf.readVarLong());
        }
    }

    /** One item in storage with synthetic ones: how many of it are synthetic, of how many. */
    public record SyntheticRow(String item, long synthetic, long total) {

        public SyntheticRow {
            item = TextBounds.clip(item, ITEM);
        }

        static void write(final FriendlyByteBuf buf, final SyntheticRow row) {
            buf.writeUtf(row.item, ITEM);
            buf.writeVarLong(row.synthetic);
            buf.writeVarLong(row.total);
        }

        static SyntheticRow read(final FriendlyByteBuf buf) {
            return new SyntheticRow(buf.readUtf(ITEM), buf.readVarLong(), buf.readVarLong());
        }

        /** Its synthetic share, in basis points. */
        public int shareBp() {
            return total <= 0L ? 0 : (int) Math.min(10_000L, synthetic * 10_000L / total);
        }
    }

    /**
     * One of the network's AI Operations, as the log keeps it.
     *
     * @param said   its statement
     * @param result what came of it: done, a share, what it made
     * @param tone   0 done, 1 running, 2 partly done, 3 failed
     */
    public record LogRow(String said, String result, int tone) {

        public LogRow {
            said = TextBounds.clip(said, PATH);
            result = TextBounds.clip(result, NAME);
        }

        static void write(final FriendlyByteBuf buf, final LogRow row) {
            buf.writeUtf(row.said, PATH);
            buf.writeUtf(row.result, NAME);
            buf.writeVarInt(row.tone);
        }

        static LogRow read(final FriendlyByteBuf buf) {
            return new LogRow(buf.readUtf(PATH), buf.readUtf(NAME), buf.readVarInt());
        }
    }


    /**
     * The computer's own page, where it runs models itself.
     *
     * @param serves   whether it loads and serves models, or runs them on its own neural processor or cast in a card
     * @param npuTops  its neural processors' TOPS: the processor's own and its neural processor cards'
     * @param npuCards how many neural processor cards it holds
     * @param hx1      the model cast into its Tallas HX1, or empty for none
     * @param name     what the network calls it, which a LOAD names it by
     * @param machine  what its memory holds and how hard it works
     */
    public record PcRow(boolean serves, int npuTops, int npuCards, String hx1, String name, MachineRow machine) {

        /** A computer that runs no models itself. */
        public static final PcRow NONE = new PcRow(false, 0, 0, "", "", MachineRow.NONE);

        public PcRow {
            hx1 = TextBounds.clip(hx1, NAME);
            name = TextBounds.clip(name, NAME);
        }

        /** Whether the computer runs models itself. */
        public boolean present() {
            return serves;
        }

        static void write(final FriendlyByteBuf buf, final PcRow row) {
            buf.writeBoolean(row.serves);
            buf.writeVarInt(row.npuTops);
            buf.writeVarInt(row.npuCards);
            buf.writeUtf(row.hx1, NAME);
            buf.writeUtf(row.name, NAME);
            MachineRow.STREAM_CODEC.encode(buf, row.machine);
        }

        static PcRow read(final FriendlyByteBuf buf) {
            return new PcRow(buf.readBoolean(), buf.readVarInt(), buf.readVarInt(), buf.readUtf(NAME),
                    buf.readUtf(NAME), MachineRow.STREAM_CODEC.decode(buf));
        }
    }
}
