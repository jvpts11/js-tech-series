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
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Where a model may be loaded (computers/docs/design/ai.md): every machine of the network that serves models, how it
 * would sit on each, how fast it would answer there and how long its drive takes to read it.
 *
 * @param host      the computer whose Neural Manager asked
 * @param model     the model asked about, by its id
 * @param weights   what it weighs, in bytes
 * @param perToken  what each token of a conversation takes, in bytes; 0 for a model that holds none
 * @param window    the longest conversation it takes, in tokens; 0 for a model that holds none
 * @param readTicks how long reading it takes
 * @param drive     the drive it is on, "Exa NVMe"
 * @param machines  the machines, those with the most room first
 */
public record LoadPlacesPayload(IHostAddress host, String model, long weights, long perToken, long window,
                                long readTicks, Text drive, List<Place> machines) implements CustomPacketPayload {

    private static final int NAME = 64;

    public static final CustomPacketPayload.Type<LoadPlacesPayload> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "load_places"));
    private static final StreamCodec<RegistryFriendlyByteBuf, List<Place>> PLACES =
            StreamCodec.of(Place::write, Place::read).apply(ByteBufCodecs.list());
    public static final StreamCodec<RegistryFriendlyByteBuf, LoadPlacesPayload> STREAM_CODEC =
            StreamCodec.of(LoadPlacesPayload::write, LoadPlacesPayload::read);

    public LoadPlacesPayload {
        model = TextBounds.clip(model, NAME);
        machines = List.copyOf(machines);
    }

    @Override
    public CustomPacketPayload.Type<LoadPlacesPayload> type() {
        return TYPE;
    }

    private static void write(final RegistryFriendlyByteBuf buf, final LoadPlacesPayload payload) {
        IHostAddress.write(buf, payload.host);
        buf.writeUtf(payload.model, NAME);
        buf.writeVarLong(payload.weights);
        buf.writeVarLong(payload.perToken);
        buf.writeVarLong(payload.window);
        buf.writeVarLong(payload.readTicks);
        TextCodecs.STREAM_CODEC.encode(buf, payload.drive);
        PLACES.encode(buf, payload.machines);
    }

    private static LoadPlacesPayload read(final RegistryFriendlyByteBuf buf) {
        return new LoadPlacesPayload(IHostAddress.read(buf), buf.readUtf(NAME), buf.readVarLong(), buf.readVarLong(),
                buf.readVarLong(), buf.readVarLong(), TextCodecs.STREAM_CODEC.decode(buf), PLACES.decode(buf));
    }

    /**
     * One machine it may go on.
     *
     * @param name    the machine's name
     * @param what    its cards, or the servers an interconnect joins
     * @param vram    the video memory its models share, in bytes
     * @param memory  its system memory free, in bytes
     * @param held    what is on its cards already: each model's colour and what it takes, in bytes
     * @param coming  what of the model its video memory would take, in bytes
     * @param spills  what of it would sit in system memory, in bytes
     * @param fits    whether it fits at all
     * @param here    whether that model is on it already
     * @param room    how many tokens of conversation there is room for beside it
     * @param tokens  the tokens a second it would answer with
     */
    public record Place(String name, Text what, long vram, long memory, List<Part> held, long coming, long spills,
                        boolean fits, boolean here, long room, long tokens) {

        private static final StreamCodec<RegistryFriendlyByteBuf, List<Part>> PARTS =
                StreamCodec.of(Part::write, Part::read).apply(ByteBufCodecs.list());

        public Place {
            name = TextBounds.clip(name, NAME);
            held = List.copyOf(held);
        }

        private static void write(final RegistryFriendlyByteBuf buf, final Place place) {
            buf.writeUtf(place.name, NAME);
            TextCodecs.STREAM_CODEC.encode(buf, place.what);
            buf.writeVarLong(place.vram);
            buf.writeVarLong(place.memory);
            PARTS.encode(buf, place.held);
            buf.writeVarLong(place.coming);
            buf.writeVarLong(place.spills);
            buf.writeBoolean(place.fits);
            buf.writeBoolean(place.here);
            buf.writeVarLong(place.room);
            buf.writeVarLong(place.tokens);
        }

        private static Place read(final RegistryFriendlyByteBuf buf) {
            return new Place(buf.readUtf(NAME), TextCodecs.STREAM_CODEC.decode(buf), buf.readVarLong(),
                    buf.readVarLong(), PARTS.decode(buf), buf.readVarLong(), buf.readVarLong(), buf.readBoolean(),
                    buf.readBoolean(), buf.readVarLong(), buf.readVarLong());
        }
    }

    /** Something on a machine's cards already: its colour as #rrggbb, empty for the screens, and what it takes. */
    public record Part(String tile, long bytes) {

        public Part {
            tile = TextBounds.clip(tile, NAME);
        }

        private static void write(final RegistryFriendlyByteBuf buf, final Part part) {
            buf.writeUtf(part.tile, NAME);
            buf.writeVarLong(part.bytes);
        }

        private static Part read(final RegistryFriendlyByteBuf buf) {
            return new Part(buf.readUtf(NAME), buf.readVarLong());
        }
    }
}
