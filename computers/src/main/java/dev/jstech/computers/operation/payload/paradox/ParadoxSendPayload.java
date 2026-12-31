/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.paradox;

import dev.jstech.computers.crafting.NetworkRecipe;
import dev.jstech.computers.host.IHostAddress;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Client to server: a plan of production for the network, its recipes for the machines that run them and its jobs; or
 * only the question of what sending it would come to.
 *
 * @param host    the computer the program is open on
 * @param plan    the plan's name
 * @param recipes its recipes
 * @param how     what is to be done with them
 * @param jobs    the statements that make its jobs
 */
public record ParadoxSendPayload(IHostAddress host, String plan, List<Recipe> recipes, How how, List<String> jobs)
        implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ParadoxSendPayload> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath("jsc", "paradox_send"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ParadoxSendPayload> STREAM_CODEC =
            StreamCodec.composite(
                    IHostAddress.STREAM_CODEC, ParadoxSendPayload::host,
                    ByteBufCodecs.STRING_UTF8, ParadoxSendPayload::plan,
                    Recipe.STREAM_CODEC.apply(ByteBufCodecs.list()), ParadoxSendPayload::recipes,
                    How.STREAM_CODEC, ParadoxSendPayload::how,
                    ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), ParadoxSendPayload::jobs,
                    ParadoxSendPayload::new);

    public ParadoxSendPayload {
        recipes = List.copyOf(recipes);
        jobs = List.copyOf(jobs);
    }

    @Override
    public CustomPacketPayload.Type<ParadoxSendPayload> type() {
        return TYPE;
    }

    /**
     * What is to be done.
     *
     * @param really   whether it is to be done at all, rather than only told
     * @param files    whether the recipes become .craft files on this computer rather than go into the machines
     * @param loadsNew whether machines that join later are given the recipes too
     * @param waits    whether the jobs wait for every machine the plan needs
     */
    public record How(boolean really, boolean files, boolean loadsNew, boolean waits) {

        static final StreamCodec<RegistryFriendlyByteBuf, How> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.BOOL, How::really,
                ByteBufCodecs.BOOL, How::files,
                ByteBufCodecs.BOOL, How::loadsNew,
                ByteBufCodecs.BOOL, How::waits,
                How::new);
    }

    /**
     * A recipe of the plan.
     *
     * @param machines the items that show the machines it runs in
     * @param needed   how many of them the plan needs
     */
    public record Recipe(List<String> machines, NetworkRecipe recipe, int needed) {

        static final StreamCodec<RegistryFriendlyByteBuf, Recipe> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.STRING_UTF8.apply(ByteBufCodecs.list()), Recipe::machines,
                NetworkRecipe.STREAM_CODEC, Recipe::recipe,
                ByteBufCodecs.VAR_INT, Recipe::needed,
                Recipe::new);

        public Recipe {
            machines = List.copyOf(machines);
        }
    }
}
