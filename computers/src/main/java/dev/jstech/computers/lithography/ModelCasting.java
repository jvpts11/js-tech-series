/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.lithography;

import dev.jstech.computers.ai.CastDie;
import dev.jstech.computers.ai.ModelFile;
import dev.jstech.computers.blockentity.AbstractComputerBlockEntity;
import dev.jstech.computers.chain.ChainChips;
import dev.jstech.computers.chain.machine.MaskWriting;
import dev.jstech.computers.chain.machine.WaferMachineBlockEntity;
import dev.jstech.computers.neural.CastModels;
import dev.jstech.computers.neural.Hx1Cards;
import dev.jstech.computers.neural.NeuralState;
import dev.jstech.computers.neural.NeuralWork;
import dev.jstech.computers.operation.payload.lithography.LithographyModelsPayload;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;

/**
 * The lithography program's Models tab (computers/docs/design/ai.md): a trained model of up to nine billion parameters
 * cast into a Tallas die, its weights written as the die's mask set from the model's file, on a station of the Exa,
 * the only lithography fine enough. The mask carries the model; the die made through it, and the Tallas HX1 card that
 * die goes on, serve that model and only it.
 */
@TextHolder
public final class ModelCasting {

    public static final TextKey NEEDS_EXA = TextKey.of("jsc.lithography.cast.needs_exa",
            "A Tallas die's mask set takes the Exa's lithography: link an Exa station");
    public static final TextKey TOO_BIG = TextKey.of("jsc.lithography.cast.too_big",
            "Too big for a Tallas die: it holds 9 B parameters at most");
    public static final TextKey UNTRAINED = TextKey.of("jsc.lithography.cast.untrained",
            "Only a trained model is cast: train it first");
    public static final TextKey GONE = TextKey.of("jsc.lithography.cast.gone",
            "That model is no longer on the network");

    private ModelCasting() {
    }

    /**
     * Lists the models on {@code computer}'s network that nothing has seen yet, as one copied off a USB stick by hand:
     * a look over its disks, for the tab as it opens and never for one only kept up to date.
     */
    public static void lookOver(final ServerLevel level, final AbstractComputerBlockEntity computer) {
        final NetworkUuid network = computer.networkUuid();
        if (network != null) {
            NeuralWork.lookOverDisks(level, network);
        }
    }

    /** The models on {@code computer}'s network, by their files' names, each with whether a die takes it. */
    public static List<LithographyModelsPayload.Row> rows(final ServerLevel level,
                                                          final AbstractComputerBlockEntity computer) {
        final List<LithographyModelsPayload.Row> out = new ArrayList<>();
        for (final NeuralState.ModelEntry entry : models(level, computer)) {
            final ModelFile model = entry.model();
            out.add(new LithographyModelsPayload.Row(fileName(entry.path()), model.parameters(), stateOf(model),
                    CastDie.areaMm2(model.parameters()), CastDie.layers(model.parameters())));
        }
        return out;
    }

    /** Whether {@code station} writes a Tallas die's mask set: a station of the Exa, with the die declared. */
    public static boolean casts(final Optional<WaferMachineBlockEntity> station) {
        final Era era = station.map(one -> one.machine().era()).orElse(null);
        return era != null && era.isAtLeast(HardwareEra.EXA) && CastModels.die().isPresent();
    }

    /**
     * Has the station {@code index} among those {@code computer} works for write the mask set of the model listed
     * {@code model}th; why it does not, when it does not.
     */
    public static Optional<TextKey> cast(final ServerLevel level, final AbstractComputerBlockEntity computer,
                                         final int index, final int model) {
        final Optional<WaferMachineBlockEntity> station = LithographyDesk.stationAt(level, computer, index);
        final Optional<ChainChips.Die> die = CastModels.die();
        if (!casts(station) || die.isEmpty()) {
            return Optional.of(NEEDS_EXA);
        }
        final List<NeuralState.ModelEntry> models = models(level, computer);
        if (model < 0 || model >= models.size()) {
            return Optional.of(GONE);
        }
        final ModelFile file = models.get(model).model();
        if (!file.trained()) {
            return Optional.of(UNTRAINED);
        }
        if (file.parameters() > Hx1Cards.MOST_PARAMETERS) {
            return Optional.of(TOO_BIG);
        }
        return MaskWriting.writeFrom(station.get(), computer.displayEra(), die.get().mask().get(), file.write());
    }

    /* The models on the computer's network, by their files' names, as the tab lists them. */
    private static List<NeuralState.ModelEntry> models(final ServerLevel level,
                                                       final AbstractComputerBlockEntity computer) {
        final NetworkUuid network = computer.networkUuid();
        if (network == null) {
            return List.of();
        }
        final List<NeuralState.ModelEntry> out = new ArrayList<>(NeuralState.of(level.getServer()).models(network));
        out.sort(Comparator.comparing(entry -> fileName(entry.path())));
        return out.subList(0, Math.min(out.size(), LithographyModelsPayload.MOST_MODELS));
    }

    private static int stateOf(final ModelFile model) {
        if (!model.trained()) {
            return LithographyModelsPayload.Row.UNTRAINED;
        }
        return model.parameters() > Hx1Cards.MOST_PARAMETERS ? LithographyModelsPayload.Row.TOO_BIG
                : LithographyModelsPayload.Row.FITS;
    }

    private static String fileName(final String path) {
        final int cut = Math.max(path.lastIndexOf('/'), path.lastIndexOf('\\'));
        return cut < 0 ? path : path.substring(cut + 1);
    }
}
