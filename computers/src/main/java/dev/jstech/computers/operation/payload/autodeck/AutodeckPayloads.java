/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.autodeck;

import dev.jstech.computers.autodeck.AdkAssist;
import dev.jstech.computers.autodeck.AdkDrawing;
import dev.jstech.computers.autodeck.AdkFile;
import dev.jstech.computers.autodeck.AdkTexts;
import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.PrinterBlockEntity;
import dev.jstech.computers.client.os.AutodeckApp;
import dev.jstech.computers.engine.CraftRequest;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.integration.create.CreateComputers;
import dev.jstech.computers.integration.create.SchematicTags;
import dev.jstech.computers.operation.INetworkOperation;
import dev.jstech.computers.operation.MoveLabels;
import dev.jstech.computers.operation.NetworkStorage;
import dev.jstech.computers.operation.payload.AutodeckActionPayload;
import dev.jstech.computers.operation.payload.AutodeckPartPayload;
import dev.jstech.computers.operation.payload.AutodeckReplyPayload;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.autopilot.Autopilot;
import dev.jstech.computers.os.fs.StoredFile;
import dev.jstech.computers.os.install.PartSetup;
import dev.jstech.computers.os.parts.ProgramParts;
import dev.jstech.computers.printer.Printers;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.terminal.IComputerTerminalHost;
import dev.jstech.core.jstechseries.projector.ProjectedDrawing;
import dev.jstech.core.jstechseries.projector.ProjectorSettings;
import dev.jstech.core.jstechseries.projector.StructureProjectorBlockEntity;
import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.core.text.Text;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.util.Loaded;
import dev.jstech.core.util.ShortId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import static dev.jstech.computers.operation.payload.network.NetworkLookup.resolveMainframe;

/**
 * What the computer does for an AutodeckCAD window: it reads the network's stock of the blocks a drawing takes,
 * requests what is short as Operations (crafted, or fetched from a federated network that crafts for its orders),
 * lists the Structure Projectors on its peripheral cable, sends a drawing to one, drafts Assist's variants on the Exa's
 * neural processor, and prints a drawing as a Create schematic on the network's printer.
 */
public final class AutodeckPayloads {

    /* The most blocks a Request what is short asks for of one kind: what a drawing could take of it. */
    private static final long MOST_ASKED = AdkDrawing.MOST_BLOCKS;

    private AutodeckPayloads() {
    }

    /** Registers the payloads this class handles. */
    public static void register(final PayloadRegistrar registrar) {
        ComputerAccess.accept(registrar, AutodeckActionPayload.TYPE, AutodeckActionPayload.STREAM_CODEC,
                ComputerAccess.machine(AutodeckActionPayload::hostPos), AutodeckPayloads::handle);
        // A drawing's parts are kept for the player who sent them, at a machine they may use, until its action.
        ComputerAccess.accept(registrar, AutodeckPartPayload.TYPE, AutodeckPartPayload.STREAM_CODEC,
                ComputerAccess.machine(AutodeckPartPayload::hostPos), (part, player, level) -> AutodeckTransfers.part(
                        player.getUUID(), part.transfer(), part.index(), part.count(), part.bytes()));
        registrar.playToClient(AutodeckReplyPayload.TYPE, AutodeckReplyPayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread(AutodeckPayloads::handleReply));
    }

    /** What the computer at {@code payload}'s address answers, or null when there is no computer there. */
    @Nullable
    public static AutodeckReplyPayload answer(final ServerLevel level, final ServerPlayer player,
                                              final AutodeckActionPayload payload) {
        if (!(Hosts.at(level, payload.hostPos()) instanceof AbstractComputerBlockEntity computer)) {
            return null;
        }
        final AutodeckReplyPayload reply = switch (payload.action()) {
            case AutodeckActionPayload.STOCK -> stock(level, computer, payload);
            case AutodeckActionPayload.REQUEST -> request(level, computer, payload);
            case AutodeckActionPayload.PROJECTORS -> projectors(level, computer, payload);
            case AutodeckActionPayload.SEND -> send(level, player, computer, payload);
            case AutodeckActionPayload.ASSIST -> assist(level, computer, payload);
            case AutodeckActionPayload.PRINT_SCHEMATIC -> printSchematic(level, player, computer, payload);
            default -> null;
        };
        return reply == null ? null : reply.onNetwork(networkName(level, computer));
    }

    private static void handle(final AutodeckActionPayload payload, final ServerPlayer player,
                               final ServerLevel level) {
        final AutodeckReplyPayload reply = answer(level, player, payload);
        if (reply != null) {
            PacketDistributor.sendToPlayer(player, reply);
        }
    }

    private static void handleReply(final AutodeckReplyPayload payload, final Player player) {
        AutodeckApp.accept(payload);
    }

    /* The network's count of each block named, by id, in the order asked. */
    private static AutodeckReplyPayload stock(final ServerLevel level, final AbstractComputerBlockEntity computer,
                                              final AutodeckActionPayload payload) {
        if (computer.networkUuid() == null) {
            return reply(payload, false, AdkTexts.NO_NETWORK.text(), List.of(), List.of());
        }
        final NetworkStorage storage = NetworkStorage.of(level, computer.networkUuid());
        final List<String> ids = new ArrayList<>();
        final List<Long> counts = new ArrayList<>();
        for (final String id : payload.arg().split(";")) {
            final Item item = itemOf(id);
            if (id.isBlank() || ids.size() >= AutodeckReplyPayload.MAX_ROWS) {
                continue;
            }
            ids.add(id);
            counts.add(item == Items.AIR ? 0L : storage.count(item));
        }
        return reply(payload, true, Text.EMPTY, ids, counts);
    }

    /*
     * Each short block requested as an Operation: crafted on this network, or else by a federated network that crafts
     * for its orders. The answer names the Operations queued.
     */
    private static AutodeckReplyPayload request(final ServerLevel level, final AbstractComputerBlockEntity computer,
                                                final AutodeckActionPayload payload) {
        final MainframeBlockEntity mainframe = computer.networkUuid() == null ? null
                : resolveMainframe(level, computer.networkUuid());
        if (mainframe == null) {
            return reply(payload, false, AdkTexts.NO_NETWORK.text(), List.of(), List.of());
        }
        final String label = computer instanceof IComputerTerminalHost terminal
                ? terminal.originLabel(MoveLabels.AUTODECK) : MoveLabels.AUTODECK;
        final List<String> queued = new ArrayList<>();
        for (final Map.Entry<String, Long> wanted : amounts(payload.arg()).entrySet()) {
            final Item item = itemOf(wanted.getKey());
            if (item == Items.AIR) {
                continue;
            }
            final long amount = Math.max(1L, Math.min(MOST_ASKED, wanted.getValue()));
            final INetworkOperation op = mainframe.networkOperations().craft(CraftRequest.of(StorageKey.of(item),
                    amount, true, label, () -> { }));
            if (op != null) {
                queued.add(ShortId.of(op.operationId().toString()));
            }
        }
        computer.reportLoad(1.0);
        if (queued.isEmpty()) {
            return reply(payload, false, AdkTexts.NOTHING_REQUESTED.text(), List.of(), List.of());
        }
        return reply(payload, true, AdkTexts.QUEUED.with(String.join(", ", queued)), queued, List.of());
    }

    /* The projectors on the computer's peripheral cable: each one's place, and how far it stands across and deep. */
    private static AutodeckReplyPayload projectors(final ServerLevel level, final AbstractComputerBlockEntity computer,
                                                   final AutodeckActionPayload payload) {
        final List<String> where = new ArrayList<>();
        final List<Long> places = new ArrayList<>();
        for (final StructureProjectorBlockEntity projector : linkedProjectors(level, computer)) {
            final BlockPos at = projector.getBlockPos();
            where.add((at.getX() - computer.getBlockPos().getX()) + "," + (at.getZ() - computer.getBlockPos().getZ()));
            places.add(at.asLong());
        }
        return reply(payload, !places.isEmpty(), places.isEmpty() ? AdkTexts.NO_PROJECTOR.text()
                : AdkTexts.PROJECTORS.with(places.size()), where, places);
    }

    /* The drawing sent to the projector named, which shows it as the window chose until another is sent. */
    private static AutodeckReplyPayload send(final ServerLevel level, final ServerPlayer player,
                                             final AbstractComputerBlockEntity computer,
                                             final AutodeckActionPayload payload) {
        final String[] parts = payload.arg().split(";");
        final Optional<AdkDrawing> read = AutodeckTransfers.take(player.getUUID(), payload.transfer(),
                payload.cells());
        if (parts.length < 5 || read.isEmpty() || read.get().count() == 0) {
            return reply(payload, false, AdkTexts.UNREADABLE.text(), List.of(), List.of());
        }
        final long wanted;
        try {
            wanted = Long.parseLong(parts[0]);
        } catch (final NumberFormatException e) {
            return reply(payload, false, AdkTexts.NO_PROJECTOR.text(), List.of(), List.of());
        }
        for (final StructureProjectorBlockEntity projector : linkedProjectors(level, computer)) {
            if (projector.getBlockPos().asLong() != wanted) {
                continue;
            }
            final AdkDrawing drawing = read.get();
            final int turn = Math.floorMod(parse(parts[1]), ProjectorSettings.TURNS);
            final boolean layerByLayer = "1".equals(parts[3]);
            projector.project(projected(drawing), new ProjectorSettings(Optional.empty(), turn, "1".equals(parts[2]),
                    layerByLayer ? 1 : 0, "1".equals(parts[4]), true));
            computer.reportLoad(1.0);
            return reply(payload, true, AdkTexts.SENT.with(drawing.name()), List.of(), List.of());
        }
        return reply(payload, false, AdkTexts.NO_PROJECTOR.text(), List.of(), List.of());
    }

    /* Assist's three drafts of the sentence, on Frames 12 with a neural processor strong enough. */
    private static AutodeckReplyPayload assist(final ServerLevel level, final AbstractComputerBlockEntity computer,
                                               final AutodeckActionPayload payload) {
        if (!PartSetup.has(computer, ProgramParts.AUTODECK, ProgramParts.ASSIST)) {
            return reply(payload, false, PartSetup.leftOut(ProgramParts.AUTODECK, ProgramParts.ASSIST), List.of(),
                    List.of());
        }
        if (!Autopilot.runsOn(computer)) {
            return reply(payload, false, AdkTexts.ASSIST_OFF.with(Autopilot.LEAST_TOPS, Autopilot.tops(computer)),
                    List.of(), List.of());
        }
        final Map<String, Long> stock = new LinkedHashMap<>();
        if (computer.networkUuid() != null) {
            final NetworkStorage storage = NetworkStorage.of(level, computer.networkUuid());
            for (final String stone : AdkAssist.STONES) {
                stock.put(stone, storage.count(itemOf(stone)));
            }
            final AdkAssist.Request asked = AdkAssist.read(payload.arg());
            stock.put(asked.floor(), storage.count(itemOf(asked.floor())));
            stock.put("minecraft:glass", storage.count(Items.GLASS));
        }
        computer.reportLoad(1.0);
        final List<String> drawings = new ArrayList<>();
        final List<Long> shortBy = new ArrayList<>();
        for (final AdkAssist.Draft draft : AdkAssist.drafts(payload.arg(), stock)) {
            // A draft goes as a file's text and is saved as one, so one no file holds is left out rather than sent.
            final String file = AdkFile.write(draft.drawing());
            if (file.length() <= StoredFile.MOST_CHARS) {
                drawings.add(file);
                shortBy.add(draft.shortBy());
            }
        }
        if (drawings.isEmpty()) {
            return reply(payload, false, AdkTexts.TOO_LARGE.text(), List.of(), List.of());
        }
        return reply(payload, true, AdkTexts.DRAFTED.text(), drawings, shortBy);
    }

    /*
     * The drawing kept as the player's uploaded Create schematic and printed on an Empty Schematic by the network's
     * printer, as Create's Schematic Table writes one; refused without Create.
     */
    private static AutodeckReplyPayload printSchematic(final ServerLevel level, final ServerPlayer player,
                                                       final AbstractComputerBlockEntity computer,
                                                       final AutodeckActionPayload payload) {
        if (!CreateComputers.on()) {
            return reply(payload, false, AdkTexts.NO_CREATE.text(), List.of(), List.of());
        }
        final Optional<AdkDrawing> read = AutodeckTransfers.take(player.getUUID(), payload.transfer(),
                payload.cells());
        if (read.isEmpty() || read.get().count() == 0) {
            return reply(payload, false, AdkTexts.UNREADABLE.text(), List.of(), List.of());
        }
        final String owner = player.getGameProfile().getName();
        final String file = SchematicTags.fileName(read.get().name());
        final PrinterBlockEntity printer = Printers.defaultOf(level, computer);
        final Printers.Result printed = Printers.printSchematic(level, printer, read.get().name(),
                Printers.machineName(computer), programName(), file, owner);
        if (printer == null || printed.job() == null) {
            return reply(payload, false, printed.message(), List.of(), List.of());
        }
        // Written once a printer took the job, so a print nobody makes leaves no file on the server; it prints later.
        if (!CreateComputers.schematics().keep(level, owner, file, SchematicTags.of(read.get()))) {
            printer.cancel(printed.job().id());
            return reply(payload, false, AdkTexts.UNREADABLE.text(), List.of(), List.of());
        }
        computer.reportLoad(1.0);
        return reply(payload, true, AdkTexts.PRINTING.with(file), List.of(), List.of());
    }

    /* The projectors linked to the computer over its peripheral cable, switched on or off. */
    private static List<StructureProjectorBlockEntity> linkedProjectors(final ServerLevel level,
                                                                        final AbstractComputerBlockEntity computer) {
        final List<StructureProjectorBlockEntity> found = new ArrayList<>();
        for (final long endpoint : computer.enabledEndpoints()) {
            final BlockEntity at = Loaded.blockEntity(level, BlockPos.of(endpoint));
            if (at instanceof StructureProjectorBlockEntity projector) {
                found.add(projector);
            }
        }
        return found;
    }

    /* A drawing as the projector keeps it: its blocks moved so its low corner is the origin, named by the program. */
    private static ProjectedDrawing projected(final AdkDrawing drawing) {
        final int[] box = drawing.bounds();
        final int[] cells = new int[drawing.count()];
        int i = 0;
        for (final Map.Entry<Integer, Integer> cell : drawing.cells().entrySet()) {
            cells[i++] = ProjectedDrawing.pack(AdkDrawing.xOf(cell.getKey()) - box[0],
                    AdkDrawing.yOf(cell.getKey()) - box[1], AdkDrawing.zOf(cell.getKey()) - box[2], cell.getValue());
        }
        return new ProjectedDrawing(drawing.name(), programName(), drawing.blocks(), cells);
    }

    private static String programName() {
        final ProgramSpec spec = Programs.get(Programs.AUTODECK);
        return spec == null ? MoveLabels.AUTODECK : spec.displayName();
    }

    /* The {@code id=amount} pairs of a request, by block id. */
    private static Map<String, Long> amounts(final String arg) {
        final Map<String, Long> amounts = new LinkedHashMap<>();
        for (final String pair : arg.split(";")) {
            final int equals = pair.indexOf('=');
            if (equals <= 0 || amounts.size() >= AutodeckReplyPayload.MAX_ROWS) {
                continue;
            }
            try {
                amounts.merge(pair.substring(0, equals), Long.parseLong(pair.substring(equals + 1)), Long::sum);
            } catch (final NumberFormatException e) {
                // A pair that is not one is passed over.
            }
        }
        return amounts;
    }

    private static Item itemOf(final String id) {
        final ResourceLocation key = ResourceLocation.tryParse(id.trim());
        return key == null ? Items.AIR : BuiltInRegistries.BLOCK.get(key).asItem();
    }

    private static int parse(final String number) {
        try {
            return Integer.parseInt(number.trim());
        } catch (final NumberFormatException e) {
            return 0;
        }
    }

    /* The computer's network by the name it was given, or its short id while it has none; empty off any network. */
    private static String networkName(final ServerLevel level, final AbstractComputerBlockEntity computer) {
        final NetworkUuid network = computer.networkUuid();
        return network == null ? "" : NetworkNames.of(level.getServer(), network)
                .orElse(ShortId.of(network.asString()));
    }

    private static AutodeckReplyPayload reply(final AutodeckActionPayload payload, final boolean ok,
                                              final Text message, final List<String> words, final List<Long> numbers) {
        return new AutodeckReplyPayload(payload.window(), payload.action(), ok, message, "", words, numbers);
    }
}
