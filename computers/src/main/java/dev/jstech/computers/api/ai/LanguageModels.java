/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.ai;

import dev.jstech.computers.api.machine.IComputer;
import dev.jstech.computers.api.network.INetwork;
import dev.jstech.computers.neural.SpokenModels;
import dev.jstech.core.text.Text;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.ApiStatus;

/**
 * The language models of other mods on the machines of a network (computers/docs/design/ai.md), on the server.
 *
 * <p>A model is a file on a disk, as any model is: write {@link #file} to a path ending in {@code .mdl}. The Neural
 * Manager then lists it, and it is loaded there by hand, or here, on a machine that runs an inference service, into
 * its video memory and, past that, its system memory. Once loaded it is found by every computer of the network, and
 * each conversation with it holds its tokens while it answers.
 */
@ApiStatus.Experimental
public final class LanguageModels {

    private LanguageModels() {
    }

    /** What asking a machine to load a model, or let one go, came to: whether it was taken on, and what it says. */
    public record Answer(boolean ok, Text said) {
    }

    /** The language model of that id, or empty when no mod brought it. */
    public static Optional<LanguageModelDef> get(final ResourceLocation id) {
        return SpokenModels.get(id);
    }

    /** Every language model there is, in the order they were declared. */
    public static List<LanguageModelDef> all() {
        return SpokenModels.all();
    }

    /**
     * What the file of {@code model} holds, for a copy of it with a context window of {@code window} tokens, held to
     * the longest it takes.
     */
    public static String file(final LanguageModelDef model, final long window) {
        return SpokenModels.file(model, window);
    }

    /**
     * That disk or stick with such a copy of {@code model} on it, in its folder of models, as a chest's loot gives one
     * ({@code jsc:pretrained_model}): for a creative tab, or a thing of the mod's own that hands models over.
     */
    public static ItemStack on(final ItemStack medium, final LanguageModelDef model, final long window) {
        return SpokenModels.on(medium, model, window);
    }

    /** How much memory {@code model} takes loaded with a window of {@code window} tokens, in megabytes. */
    public static long memoryMb(final LanguageModelDef model, final long window) {
        return SpokenModels.memoryMb(model, window);
    }

    /**
     * The longest window {@code model} can be loaded with on {@code computer} beside what is loaded there now; 0 when
     * its weights alone do not fit, or the computer runs no inference service.
     */
    public static long windowOn(final IComputer computer, final LanguageModelDef model) {
        return SpokenModels.windowOn(computer, model);
    }

    /**
     * Loads the model whose file {@code file} names, by its name or its file's, on {@code computer}, as LOAD does: an
     * Operation that takes the time its disk takes to read it.
     *
     * @param askedBy who asks, as the Operations log names them
     */
    public static Answer load(final INetwork network, final String file, final IComputer computer,
                              final String askedBy) {
        return SpokenModels.load(network, file, computer, askedBy);
    }

    /** Lets the model go from {@code computer}, at once; the conversations with it end. */
    public static Answer unload(final INetwork network, final String file, final IComputer computer) {
        return SpokenModels.unload(network, file, computer);
    }

    /** Every language model loaded on the network's machines now. */
    public static List<LoadedLanguageModel> loaded(final INetwork network) {
        return SpokenModels.loaded(network);
    }

    /**
     * Every language model a computer of the network may talk to: the ones loaded on its own machines, then the ones of
     * the networks it reaches that let its programs call their servers. Which network each is on, its computer says.
     */
    public static List<LoadedLanguageModel> reachable(final INetwork network) {
        return SpokenModels.reachable(network);
    }

    /**
     * Holds the tokens of one conversation with {@code loaded}; empty when the machine has no room for one more, or
     * the model is not there any more.
     *
     * @param holder who holds them, as the machine lists them
     */
    public static Optional<ITokenLease> hold(final LoadedLanguageModel loaded, final String holder) {
        return SpokenModels.hold(loaded, holder);
    }

    /**
     * Holds the tokens of an answer to {@code talk}, which the machine keeps on its cards from then on: beside the
     * weights while there is room, waiting in its memory while the ones spoken in since need the room, until it is
     * forgotten here, the model is let go or the machine goes off. Say how long it is as it grows with
     * {@link ITokenLease#reaches}; whatever the machine let go of it reads again, so nothing said is ever lost.
     */
    public static Optional<ITokenLease> hold(final LoadedLanguageModel loaded, final ModelConversation talk) {
        return SpokenModels.hold(loaded, talk);
    }

    /** Gives back what the conversation {@code id} takes on whatever machine holds it: it was cleared, or deleted. */
    public static void forget(final INetwork network, final UUID id) {
        SpokenModels.forget(network, id);
    }
}
