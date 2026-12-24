/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.media;

import dev.jstech.computers.ai.ModelFile;
import dev.jstech.computers.neural.PretrainedModelFunction;
import dev.jstech.computers.os.fs.DiskFiles;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.core.format.UnitFormatter;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * What a medium carrying a model found in the world says of it (computers/docs/design/ai.md): the model's name and
 * file, its architecture and size, what it knows and how well, whether it learned from synthetic samples, and where
 * it is loaded from.
 */
@TextHolder
public final class ModelTooltip {

    public static final TextKey MODEL = TextKey.of("jsc.tooltip.model", "Model: %s (%s)");
    public static final TextKey SHAPE = TextKey.of("jsc.tooltip.model_shape", "%s, %s parameters");
    public static final TextKey KNOWS = TextKey.of("jsc.tooltip.model_knows", "Knows %s");
    public static final TextKey TALKS = TextKey.of("jsc.tooltip.model_talks", "Talks, with a context of %s tokens");
    public static final TextKey NON_SYNTHETIC = TextKey.of("jsc.tooltip.model_non_synthetic", "Non-synthetic");
    public static final TextKey SYNTHETIC = TextKey.of("jsc.tooltip.model_synthetic", "%s%% synthetic");
    public static final TextKey LOAD = TextKey.of("jsc.tooltip.model_load",
            "Load it from an AI Server's media slot");
    public static final TextKey LOAD_DISK = TextKey.of("jsc.tooltip.model_load_disk",
            "Load it from a computer or a server with this disk in it");

    private ModelTooltip() {
    }

    /** Adds the model's lines to {@code tooltip} when the medium in {@code stack} carries one. */
    public static void append(final ItemStack stack, final List<Component> tooltip) {
        append(stack, tooltip, LOAD);
    }

    /** The same for a disk, which is put in a machine rather than in a media slot. */
    public static void appendDisk(final ItemStack stack, final List<Component> tooltip) {
        append(stack, tooltip, LOAD_DISK);
    }

    private static void append(final ItemStack stack, final List<Component> tooltip, final TextKey load) {
        final String carried = stack.get(ComputingComponents.CARRIED_MODEL.get());
        // The model it came with may have been copied off and deleted since: it says so only while it holds one.
        final ModelFile model = carried == null || !DiskFiles.summary(stack).kinds()
                .containsKey(FileType.MDL.extension()) ? null : ModelFile.read(carried);
        if (model == null) {
            return;
        }
        final int colon = model.language().indexOf(':');
        final String file = model.speaks() ? model.language().substring(colon + 1)
                : PretrainedModelFunction.fileStem(model.known().isEmpty() ? model.name()
                        : model.known().getFirst().item(), model.architecture());
        tooltip.add(GameText.component(MODEL.with(model.name(), file)).withStyle(ChatFormatting.GRAY));
        tooltip.add(GameText.component(SHAPE.with(model.architecture().serializedName().toUpperCase(Locale.ROOT),
                UnitFormatter.forCurrentLocale().compact(model.parameters()))).withStyle(ChatFormatting.GRAY));
        tooltip.addAll(model.speaks() ? List.of(GameText.component(TALKS.with(UnitFormatter.forCurrentLocale()
                .compact(model.window()))).withStyle(ChatFormatting.GREEN)) : makes(model));
        tooltip.add(GameText.component(load.text()).withStyle(ChatFormatting.BLUE));
    }

    /* What a model that makes items says of itself: the items, and how much of what it learned from was made up. */
    private static List<Component> makes(final ModelFile model) {
        final List<String> knows = new ArrayList<>();
        for (final ModelFile.Known known : model.known()) {
            final int colon = known.item().indexOf(':');
            knows.add((colon < 0 ? known.item() : known.item().substring(colon + 1)) + " "
                    + known.accuracyBp() / 100 + "%");
        }
        return List.of(GameText.component(KNOWS.with(String.join(", ", knows))).withStyle(ChatFormatting.GREEN),
                GameText.component(model.syntheticBp() == 0 ? NON_SYNTHETIC.text()
                        : SYNTHETIC.with(model.syntheticBp() / 100)).withStyle(model.syntheticBp() >= 5_000
                        ? ChatFormatting.RED : ChatFormatting.GREEN));
    }
}
