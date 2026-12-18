/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.command;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import dev.jstech.core.dimension.RuntimeDimensions;
import dev.jstech.core.progression.IAxisStep;
import dev.jstech.core.progression.PlayerProgress;
import dev.jstech.core.progression.ProgressionAxes;
import dev.jstech.core.progression.ProgressionAxis;
import dev.jstech.core.region.ChunkLoaders;
import dev.jstech.core.region.ChunkLoadingBalance;
import dev.jstech.core.region.LoadedChunkMarkers;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;

/**
 * The Core's own commands: {@code /jstech progress <players> <axis> [<step>]}, where players stand along a progression
 * axis and, with a step, putting them there; {@code /jstech chunks <players> [release]}, how many chunks their
 * machines keep loaded, where and why, and letting go of them; and {@code /jstech dimension create <id> <template>} and
 * {@code remove <id>}, a dimension made while the game runs and taken away again.
 */
@TextHolder
public final class CoreCommands {

    /* A player, the step they stand at, and the axis: "Alex is at Legacy (Hardware era)". */
    public static final TextKey PROGRESS_AT = TextKey.of("jscore.command.progress.at", "%s is at %s (%s)");
    public static final TextKey PROGRESS_SET = TextKey.of("jscore.command.progress.set", "%s is now at %s (%s)");
    public static final TextKey UNKNOWN_AXIS = TextKey.of("jscore.command.progress.unknown_axis",
            "There is no progression axis %s");
    public static final TextKey UNKNOWN_STEP = TextKey.of("jscore.command.progress.unknown_step",
            "That axis has no step %s");
    public static final TextKey CHUNKS_HELD = TextKey.of("jscore.command.chunks.held",
            "%s keeps %s chunks loaded");
    /* How many chunks one place keeps, where it is, and why: "9 at 12, 64, -30 in minecraft:overworld: ...". */
    public static final TextKey CHUNKS_SOURCE = TextKey.of("jscore.command.chunks.source",
            "%s at %s in %s: %s");
    public static final TextKey CHUNKS_RELEASED = TextKey.of("jscore.command.chunks.released",
            "Let go of the %s chunks %s kept loaded");
    public static final TextKey CHUNKS_SERVER = TextKey.of("jscore.command.chunks.server",
            "Every owner together keeps %s chunks loaded, of the server's %s");
    private static final TextKey CHUNKS_SERVER_UNCOUNTED = TextKey.of("jscore.command.chunks.server_uncounted",
            "Every owner together keeps %s chunks loaded; the server keeps no quota");
    public static final TextKey CHUNKS_MAPPED = TextKey.of("jscore.command.chunks.mapped",
            "Shown %s places keeping chunks loaded on your map");
    public static final TextKey CHUNKS_UNMAPPED = TextKey.of("jscore.command.chunks.unmapped",
            "Took the places keeping chunks loaded off your map");
    public static final TextKey DIMENSION_MADE = TextKey.of("jscore.command.dimension.made",
            "Made the dimension %s, a copy of %s");
    public static final TextKey DIMENSION_REMOVED = TextKey.of("jscore.command.dimension.removed",
            "Took away the dimension %s");
    public static final TextKey DIMENSION_NOT_MADE = TextKey.of("jscore.command.dimension.not_made",
            "%s is not a dimension made while the game runs");
    public static final TextKey NO_TEMPLATE = TextKey.of("jscore.command.dimension.no_template",
            "No dimension is declared as %s");
    public static final TextKey DIMENSION_EXISTS = TextKey.of("jscore.command.dimension.exists",
            "A dimension named %s already exists");

    private static final String PLAYERS = "players";
    private static final String AXIS = "axis";
    private static final String STEP = "step";
    private static final String DIMENSION = "dimension";
    private static final String TEMPLATE = "template";
    private static final DynamicCommandExceptionType NO_SUCH_TEMPLATE =
            new DynamicCommandExceptionType(id -> GameText.component(NO_TEMPLATE.with(String.valueOf(id))));
    private static final DynamicCommandExceptionType ALREADY_EXISTS =
            new DynamicCommandExceptionType(id -> GameText.component(DIMENSION_EXISTS.with(String.valueOf(id))));
    private static final DynamicCommandExceptionType NOT_MADE =
            new DynamicCommandExceptionType(id -> GameText.component(DIMENSION_NOT_MADE.with(String.valueOf(id))));
    private static final SuggestionProvider<CommandSourceStack> TEMPLATES = (context, builder) ->
            SharedSuggestionProvider.suggestResource(context.getSource().getServer().registryAccess()
                    .registryOrThrow(Registries.LEVEL_STEM).keySet(), builder);
    private static final SuggestionProvider<CommandSourceStack> MADE = (context, builder) ->
            SharedSuggestionProvider.suggestResource(RuntimeDimensions.made(context.getSource().getServer())
                    .keySet(), builder);
    private static final DynamicCommandExceptionType NO_AXIS =
            new DynamicCommandExceptionType(id -> GameText.component(UNKNOWN_AXIS.with(String.valueOf(id))));
    private static final DynamicCommandExceptionType NO_STEP =
            new DynamicCommandExceptionType(name -> GameText.component(UNKNOWN_STEP.with(String.valueOf(name))));
    private static final SuggestionProvider<CommandSourceStack> AXES = (context, builder) ->
            SharedSuggestionProvider.suggestResource(ProgressionAxes.all().stream().map(ProgressionAxis::id), builder);
    private static final SuggestionProvider<CommandSourceStack> STEPS = (context, builder) -> {
        final ProgressionAxis<?> axis = ProgressionAxes.byId(ResourceLocationArgument.getId(context, AXIS));
        return axis == null ? builder.buildFuture()
                : SharedSuggestionProvider.suggest(axis.steps().stream().map(IAxisStep::serializedName), builder);
    };

    private CoreCommands() {
    }

    /** Declares the commands, from the Core's constructor. */
    public static void declare() {
        CommandRoot.CORE.declare("progress", CommandRoot.GAME_MASTERS, (node, context) -> node
                .then(Commands.argument(PLAYERS, EntityArgument.players())
                        .then(Commands.argument(AXIS, ResourceLocationArgument.id()).suggests(AXES)
                                .executes(CoreCommands::showProgress)
                                .then(Commands.argument(STEP, StringArgumentType.word()).suggests(STEPS)
                                        .executes(CoreCommands::setProgress)))));
        CommandRoot.CORE.declare("chunks", CommandRoot.GAME_MASTERS, (node, context) -> node
                .executes(CoreCommands::showServerChunks)
                .then(Commands.literal("map").executes(CoreCommands::mapChunks)
                        .then(Commands.literal("hide").executes(CoreCommands::unmapChunks)))
                .then(Commands.argument(PLAYERS, EntityArgument.players())
                        .executes(CoreCommands::showChunks)
                        .then(Commands.literal("release").executes(CoreCommands::releaseChunks))));
        CommandRoot.CORE.declare("dimension", CommandRoot.ADMINS, (node, context) -> node
                .then(Commands.literal("create")
                        .then(Commands.argument(DIMENSION, ResourceLocationArgument.id())
                                .then(Commands.argument(TEMPLATE, ResourceLocationArgument.id()).suggests(TEMPLATES)
                                        .executes(CoreCommands::createDimension))))
                .then(Commands.literal("remove")
                        .then(Commands.argument(DIMENSION, ResourceLocationArgument.id()).suggests(MADE)
                                .executes(CoreCommands::removeDimension))));
    }

    private static int showProgress(final CommandContext<CommandSourceStack> context)
            throws CommandSyntaxException {
        final ProgressionAxis<?> axis = axis(context);
        final Collection<ServerPlayer> players = EntityArgument.getPlayers(context, PLAYERS);
        for (final ServerPlayer player : players) {
            final IAxisStep at = PlayerProgress.reached(context.getSource().getServer(), player.getUUID(), axis);
            context.getSource().sendSuccess(() -> GameText.component(PROGRESS_AT.with(player.getScoreboardName(),
                    at.text(), axis.text())), false);
        }
        return players.size();
    }

    private static int setProgress(final CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        return setTo(context, axis(context));
    }

    /* Typed by the axis, so the step put is one of its own. */
    private static <S extends IAxisStep> int setTo(final CommandContext<CommandSourceStack> context,
                                                   final ProgressionAxis<S> axis) throws CommandSyntaxException {
        final String name = StringArgumentType.getString(context, STEP);
        final S step = axis.byName(name);
        if (step == null) {
            throw NO_STEP.create(name);
        }
        final Collection<ServerPlayer> players = EntityArgument.getPlayers(context, PLAYERS);
        for (final ServerPlayer player : players) {
            PlayerProgress.set(context.getSource().getServer(), player.getUUID(), axis, step);
            context.getSource().sendSuccess(() -> GameText.component(PROGRESS_SET.with(player.getScoreboardName(),
                    step.text(), axis.text())), true);
        }
        return players.size();
    }

    private static int showChunks(final CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        int total = 0;
        for (final ServerPlayer player : EntityArgument.getPlayers(context, PLAYERS)) {
            final int held = ChunkLoaders.loadedBy(context.getSource().getServer(), player.getUUID());
            context.getSource().sendSuccess(() -> GameText.component(CHUNKS_HELD.with(player.getScoreboardName(),
                    held)), false);
            showSources(context.getSource(), player.getUUID());
            total += held;
        }
        return total;
    }

    /* One line for each place that keeps chunks loaded for that owner: where it is, how many, and why. */
    private static void showSources(final CommandSourceStack source, final UUID owner) {
        for (final ServerLevel level : source.getServer().getAllLevels()) {
            final Map<BlockPos, UUID> owners = ChunkLoaders.sources(level);
            final Map<BlockPos, TextKey> reasons = ChunkLoaders.reasons(level);
            for (final Map.Entry<BlockPos, Set<ChunkPos>> kept : ChunkLoaders.kept(level).entrySet()) {
                if (owner.equals(owners.get(kept.getKey()))) {
                    final BlockPos at = kept.getKey();
                    final TextKey reason = reasons.getOrDefault(at, ChunkLoaders.UNSAID);
                    source.sendSuccess(() -> GameText.component(CHUNKS_SOURCE.with(kept.getValue().size(),
                            at.toShortString(), level.dimension().location().toString(), reason)), false);
                }
            }
        }
    }

    private static int showServerChunks(final CommandContext<CommandSourceStack> context) {
        final int held = ChunkLoaders.loadedOnServer(context.getSource().getServer());
        context.getSource().sendSuccess(() -> GameText.component(ChunkLoadingBalance.quota()
                ? CHUNKS_SERVER.with(held, ChunkLoadingBalance.serverBudget())
                : CHUNKS_SERVER_UNCOUNTED.with(held)), false);
        return held;
    }

    private static int mapChunks(final CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        final int shown = LoadedChunkMarkers.showAll(context.getSource().getPlayerOrException());
        context.getSource().sendSuccess(() -> GameText.component(CHUNKS_MAPPED.with(shown)), false);
        return shown;
    }

    private static int unmapChunks(final CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        final int hidden = LoadedChunkMarkers.hideAll(context.getSource().getPlayerOrException());
        context.getSource().sendSuccess(() -> GameText.component(CHUNKS_UNMAPPED.text()), false);
        return hidden;
    }

    private static int releaseChunks(final CommandContext<CommandSourceStack> context)
            throws CommandSyntaxException {
        int total = 0;
        for (final ServerPlayer player : EntityArgument.getPlayers(context, PLAYERS)) {
            final int released = ChunkLoaders.releaseOwnedBy(context.getSource().getServer(), player.getUUID());
            context.getSource().sendSuccess(() -> GameText.component(CHUNKS_RELEASED.with(released,
                    player.getScoreboardName())), true);
            total += released;
        }
        return total;
    }

    private static int createDimension(final CommandContext<CommandSourceStack> context)
            throws CommandSyntaxException {
        final ResourceLocation id = ResourceLocationArgument.getId(context, DIMENSION);
        final ResourceLocation template = ResourceLocationArgument.getId(context, TEMPLATE);
        final MinecraftServer server = context.getSource().getServer();
        if (RuntimeDimensions.stemOf(server, template).isEmpty()) {
            throw NO_SUCH_TEMPLATE.create(template);
        }
        final ResourceKey<Level> key = ResourceKey.create(Registries.DIMENSION, id);
        if (server.getLevel(key) != null) {
            throw ALREADY_EXISTS.create(id);
        }
        RuntimeDimensions.getOrCreate(server, key, template);
        context.getSource().sendSuccess(() -> GameText.component(DIMENSION_MADE.with(id.toString(),
                template.toString())), true);
        return 1;
    }

    private static int removeDimension(final CommandContext<CommandSourceStack> context)
            throws CommandSyntaxException {
        final ResourceLocation id = ResourceLocationArgument.getId(context, DIMENSION);
        if (!RuntimeDimensions.remove(context.getSource().getServer(), ResourceKey.create(Registries.DIMENSION, id))) {
            throw NOT_MADE.create(id);
        }
        context.getSource().sendSuccess(() -> GameText.component(DIMENSION_REMOVED.with(id.toString())), true);
        return 1;
    }

    private static ProgressionAxis<?> axis(final CommandContext<CommandSourceStack> context)
            throws CommandSyntaxException {
        final ResourceLocation id = ResourceLocationArgument.getId(context, AXIS);
        final ProgressionAxis<?> axis = ProgressionAxes.byId(id);
        if (axis == null) {
            throw NO_AXIS.create(id);
        }
        return axis;
    }
}
