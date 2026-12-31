/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.neural;

import dev.jstech.computers.ai.ModelFile;
import dev.jstech.computers.ai.Offload;
import dev.jstech.computers.ai.WeightReading;
import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.RackUnitHost;
import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.hardware.DiskSpec;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.hardware.ThermalState;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.neural.CardUse;
import dev.jstech.computers.neural.Hx1Cards;
import dev.jstech.computers.neural.LoadOperation;
import dev.jstech.computers.neural.MachineWork;
import dev.jstech.computers.neural.ModelTalks;
import dev.jstech.computers.neural.NeuralFiles;
import dev.jstech.computers.neural.NeuralMachines;
import dev.jstech.computers.neural.NeuralState;
import dev.jstech.computers.neural.TokenLeases;
import dev.jstech.computers.operation.payload.neural.MachineRow.HeldRow;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * Reads off the machines of a network what their cards hold and how hard they work, and where one more model would go,
 * for the Neural Manager and the drivers' own command.
 */
@TextHolder
public final class MachineRows {

    public static final TextKey SOME_CARDS = TextKey.of("jsc.neural_manager.some_cards", "%s %s");
    public static final TextKey MIXED_CARDS = TextKey.of("jsc.neural_manager.mixed_cards", "%s graphics cards");
    public static final TextKey JOINED_SERVERS = TextKey.of("jsc.neural_manager.joined_servers",
            "%s AI Servers, joined by the Interconnect");
    public static final TextKey HARD_DISK = TextKey.of("jsc.neural_manager.drive.hard_disk", "%s hard disk");
    public static final TextKey SSD = TextKey.of("jsc.neural_manager.drive.ssd", "%s SSD");
    public static final TextKey NVME = TextKey.of("jsc.neural_manager.drive.nvme", "%s NVMe");
    public static final TextKey SLOW_DRIVE = TextKey.of("jsc.neural_manager.drive.other", "hard disk");

    private static final long MB = 1L << 20;
    private static final long TICKS_A_SECOND = 20L;

    private MachineRows() {
    }

    /** What {@code found}'s cards hold and how hard they work now. */
    public static MachineRow of(final ServerLevel level, final NeuralMachines.Found found,
                                @Nullable final MainframeBlockEntity mainframe) {
        final ServerLevel overworld = level.getServer().overworld();
        final long now = overworld.getGameTime();
        final NeuralState state = NeuralState.of(level.getServer());
        final List<LoadOperation> loads = mainframe == null ? List.of() : CardUse.loadsOf(mainframe);
        final List<NeuralMachines.Found> pool = NeuralMachines.pooledWith(level, found);
        final List<Integer> cards = new ArrayList<>();
        final List<HeldRow> held = new ArrayList<>();
        int first = 0;
        int own = 0;
        long screens = 0L;
        for (final NeuralMachines.Found each : pool) {
            final List<Integer> here = cardsMb(each.os());
            if (each.machine().node().equals(found.machine().node())) {
                first = cards.size();
                own = here.size();
            }
            cards.addAll(here);
            screens += CardUse.screensOf(each);
            hold(held, level, state, each, loads, now);
        }
        final NodeUuid node = found.machine().node();
        final ThermalState thermal = found.os().thermal();
        final List<Integer> work = new ArrayList<>();
        for (final int percent : MachineWork.lately(node, now)) {
            work.add(percent);
        }
        final int[] watts = watts(found.os());
        return new MachineRow(cardsText(found.os()), cards, first, own, screens, found.machine().memoryBytes(), held,
                work, found.machine().running() ? MachineWork.percentOf(node, now) : 0,
                MachineWork.tokensOf(node, now), watts[0], watts[1], thermal.known() ? thermal.celsius() : -1);
    }

    /** Where {@code entry} may be loaded, every machine that serves models told of. */
    public static LoadPlacesPayload places(final ServerLevel level, final NetworkUuid network,
                                           final NeuralState.ModelEntry entry, final IHostAddress asked) {
        final NeuralState state = NeuralState.of(level.getServer());
        final ModelFile model = entry.model();
        final long perToken = model.speaks() ? model.architecture().windowBytes(1L, model.parameters()) : 0L;
        final List<LoadPlacesPayload.Place> out = new ArrayList<>();
        for (final NeuralMachines.Found found : NeuralMachines.on(level, network)) {
            if (found.machine().serves() && found.machine().running()) {
                out.add(place(level, network, state, model, perToken, found));
            }
        }
        out.sort(Comparator.comparingLong(LoadPlacesPayload.Place::vram).reversed());
        final double pace = NeuralFiles.readingMbPerSecond(level, network, entry.via(), entry.path());
        return new LoadPlacesPayload(asked, model.id().toString(), model.bytes(), perToken,
                model.speaks() ? model.window() : 0L, WeightReading.ticks(model.bytes(), pace),
                driveText(NeuralFiles.driveAt(level, network, entry.via(), entry.path())), out);
    }

    /** What a machine's graphics cards are, by name and by number; empty for a machine with none. */
    public static Text cardsText(final IOsHost machine) {
        Text name = Text.EMPTY;
        int cards = 0;
        boolean mixed = false;
        for (final ItemStack stack : machine.hardwareStacks()) {
            if (HardwareRegistry.gpu(stack) != null) {
                final Text called = GameText.of(stack.getHoverName());
                mixed |= cards > 0 && !called.english().equals(name.english());
                name = cards == 0 ? called : name;
                cards++;
            }
        }
        return cards <= 1 ? name : mixed ? MIXED_CARDS.with(cards) : SOME_CARDS.with(cards, name);
    }

    /* The drive a model is read off, by its generation and its kind. */
    private static Text driveText(final ItemStack drive) {
        final DiskSpec disk = HardwareRegistry.disk(drive);
        if (disk == null) {
            return drive.isEmpty() ? SLOW_DRIVE.text() : GameText.of(drive.getHoverName());
        }
        final TextKey kind = disk.tier() == StorageTier.NVME ? NVME : disk.tier() == StorageTier.SSD ? SSD : HARD_DISK;
        return kind.with(disk.era().text());
    }

    private static LoadPlacesPayload.Place place(final ServerLevel level, final NetworkUuid network,
                                                 final NeuralState state, final ModelFile model, final long perToken,
                                                 final NeuralMachines.Found found) {
        final List<NeuralMachines.Found> pool = NeuralMachines.pooledWith(level, found);
        final List<LoadPlacesPayload.Part> held = new ArrayList<>();
        long screens = 0L;
        boolean here = false;
        for (final NeuralMachines.Found each : pool) {
            screens += CardUse.screensOf(each);
            for (final NeuralState.Loaded loaded : state.loaded(each.machine().node())) {
                if (loaded.model().id().equals(model.id()) && each.machine().node().equals(found.machine().node())) {
                    here = true;
                } else if (loaded.offload().vramBytes() > 0L) {
                    held.add(new LoadPlacesPayload.Part(loaded.model().tile(), loaded.offload().vramBytes()));
                }
            }
        }
        if (screens > 0L) {
            held.addFirst(new LoadPlacesPayload.Part("", screens));
        }
        final Offload free = NeuralMachines.freeFor(state, level, network, found, model.id());
        final long needs = CardUse.weighs(model, free);
        final Offload placed = Offload.place(needs, free.vramBytes(), free.memoryBytes());
        final long left = placed == null ? 0L : free.vramBytes() + free.memoryBytes() - placed.bytes();
        return new LoadPlacesPayload.Place(found.name(), pool.size() > 1 ? JOINED_SERVERS.with(pool.size())
                : cardsText(found.os()), found.machine().vramBytes(), free.memoryBytes(), held,
                placed == null ? Math.min(needs, free.vramBytes()) : placed.vramBytes(),
                placed == null ? needs - Math.min(needs, free.vramBytes()) : placed.memoryBytes(), placed != null,
                here, perToken <= 0L ? 0L : left / perToken, placed == null ? 0L
                : found.machine().tokensFor(model.bytes(), placed.memoryBp()) * TICKS_A_SECOND);
    }

    /* What one machine's memory holds: each model, what it keeps ready, its conversations; then what is on its way. */
    private static void hold(final List<HeldRow> out, final ServerLevel level, final NeuralState state,
                             final NeuralMachines.Found found, final List<LoadOperation> loads, final long now) {
        final NodeUuid node = found.machine().node();
        final Set<UUID> answering = TokenLeases.answeringOn(node);
        Hx1Cards.castIn(found.os()).ifPresent(cast -> out.add(new HeldRow(HeldRow.CAST, cast.id().toString(),
                cast.name(), Text.EMPTY, cast.tile(), Hx1Cards.tokens() * TICKS_A_SECOND, 0L, 0L, 0L, 0L)));
        for (final NeuralState.Loaded loaded : state.loaded(node)) {
            final ModelFile model = loaded.model();
            final String id = model.id().toString();
            final Offload whole = loaded.offload();
            final long weights = Math.min(whole.vramBytes(), model.bytes());
            final long spilled = Math.min(whole.memoryBytes(), model.bytes() - weights);
            out.add(new HeldRow(HeldRow.WEIGHTS, id, model.name(), Text.EMPTY, model.tile(), 0L, weights, spilled, 0L,
                    model.bytes()));
            final long window = whole.bytes() - weights - spilled;
            if (window > 0L) {
                out.add(new HeldRow(HeldRow.WINDOW, id, model.name(), Text.EMPTY, model.tile(), model.window(),
                        whole.vramBytes() - weights, whole.memoryBytes() - spilled, 0L, window));
            }
            for (final ModelTalks.Talk talk : state.talks().on(node)) {
                if (talk.model().equals(model.id())) {
                    out.add(new HeldRow(HeldRow.TALK, id, talk.title(), Text.literal(talk.holder()), model.tile(),
                            talk.tokens(), talk.offload().vramBytes(), talk.offload().memoryBytes(),
                            answering.contains(talk.id()) ? 0L : Math.max(1L, now - talk.spokenAt()), 0L));
                }
            }
        }
        for (final LoadOperation load : loads) {
            if (load.machine().equals(node)) {
                final NeuralState.ModelEntry model = load.model();
                final NetworkUuid network = found.os().networkUuid();
                out.add(new HeldRow(HeldRow.LOADING, model.model().id().toString(), model.model().name(),
                        network == null ? Text.EMPTY : driveText(NeuralFiles.driveAt(level, network, model.via(),
                                model.path())), model.model().tile(), load.mbPerSecond(),
                        load.read(load.offload().vramBytes()), load.read(load.offload().memoryBytes()),
                        load.ticksLeft(), load.offload().bytes()));
            }
        }
    }

    private static List<Integer> cardsMb(final IOsHost machine) {
        final List<Integer> out = new ArrayList<>();
        final ComputerBuild build = machine.currentBuild();
        if (build != null) {
            for (final ComputerBuild.Graphics graphics : build.graphics()) {
                for (int i = 0; i < Math.max(1, graphics.cards()); i++) {
                    out.add(graphics.card().vramMb());
                }
            }
        }
        return out;
    }

    /* What the machine's parts draw now and at full work, in watts. */
    private static int[] watts(final IOsHost machine) {
        final int rated = Optional.ofNullable(machine.currentBuild()).map(ComputerBuild::powerDraw).orElse(0);
        final double now = machine instanceof RackUnitHost unit ? unit.rack().drawnWatts(unit.row())
                : machine instanceof AbstractComputerBlockEntity computer ? computer.drawnWatts() : 0.0;
        return new int[] {(int) Math.round(now), rated};
    }
}
