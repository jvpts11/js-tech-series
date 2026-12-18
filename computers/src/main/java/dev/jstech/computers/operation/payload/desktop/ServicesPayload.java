/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.desktop;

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
 * Server to client: a Frames computer's services, for its Services window (computers/docs/design/internet.md): the
 * system's own, those a package installed, and the programs installed as services with {@code sc}.
 *
 * @param hostPos  the computer
 * @param services every service, the system's first
 */
public record ServicesPayload(IHostAddress hostPos, List<Service> services) implements CustomPacketPayload {

    /** The longest text a field carries. */
    public static final int MOST_TEXT = 128;
    /** The most services one window lists. */
    public static final int MOST_SERVICES = 64;

    public static final CustomPacketPayload.Type<ServicesPayload> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "services"));

    /**
     * A service as the window shows it.
     *
     * @param name        its name, as sc takes it
     * @param shown       the name the window lists it by
     * @param description what it is
     * @param path        the program it runs, empty for the system's own
     * @param state       running, starting or stopped
     * @param startup     auto, demand or disabled
     * @param restarts    whether it is started again when it falls
     * @param fixed       whether the system keeps it as it is, so its startup cannot be changed
     * @param pid         its process while it runs, 0 when it does not
     */
    public record Service(String name, Text shown, Text description, String path, String state, String startup,
                          boolean restarts, boolean fixed, int pid) {

        /** The state of one that runs. */
        public static final String RUNNING = "running";
        /** The state of one waiting to be started again after it fell. */
        public static final String STARTING = "starting";
        /** The state of one that does not run. */
        public static final String STOPPED = "stopped";

        public static final StreamCodec<RegistryFriendlyByteBuf, Service> STREAM_CODEC = StreamCodec.of(
                (buf, one) -> {
                    buf.writeUtf(one.name(), MOST_TEXT);
                    TextCodecs.STREAM_CODEC.encode(buf, one.shown());
                    TextCodecs.STREAM_CODEC.encode(buf, one.description());
                    buf.writeUtf(one.path(), MOST_TEXT);
                    buf.writeUtf(one.state(), MOST_TEXT);
                    buf.writeUtf(one.startup(), MOST_TEXT);
                    buf.writeBoolean(one.restarts());
                    buf.writeBoolean(one.fixed());
                    buf.writeVarInt(one.pid());
                },
                buf -> new Service(buf.readUtf(MOST_TEXT), TextCodecs.STREAM_CODEC.decode(buf),
                        TextCodecs.STREAM_CODEC.decode(buf), buf.readUtf(MOST_TEXT), buf.readUtf(MOST_TEXT),
                        buf.readUtf(MOST_TEXT), buf.readBoolean(), buf.readBoolean(), buf.readVarInt()));

        public Service {
            name = TextBounds.clip(name, MOST_TEXT);
            shown = shown == null ? Text.EMPTY : shown;
            description = description == null ? Text.EMPTY : description;
            path = TextBounds.clip(path, MOST_TEXT);
            state = TextBounds.clip(state, MOST_TEXT);
            startup = TextBounds.clip(startup, MOST_TEXT);
        }

        /** Whether it runs. */
        public boolean running() {
            return RUNNING.equals(state);
        }
    }

    public static final StreamCodec<RegistryFriendlyByteBuf, ServicesPayload> STREAM_CODEC = StreamCodec.composite(
            IHostAddress.STREAM_CODEC, ServicesPayload::hostPos,
            Service.STREAM_CODEC.apply(ByteBufCodecs.list(MOST_SERVICES)), ServicesPayload::services,
            ServicesPayload::new);

    public ServicesPayload {
        services = List.copyOf(services.size() > MOST_SERVICES ? services.subList(0, MOST_SERVICES) : services);
    }

    @Override
    public CustomPacketPayload.Type<ServicesPayload> type() {
        return TYPE;
    }

    /**
     * Client to server: the Services window of the computer at {@code hostPos} asks for its services.
     *
     * @param hostPos the computer
     */
    public record Request(IHostAddress hostPos) implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<Request> TYPE = new CustomPacketPayload.Type<>(
                ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "request_services"));

        public static final StreamCodec<RegistryFriendlyByteBuf, Request> STREAM_CODEC = StreamCodec.composite(
                IHostAddress.STREAM_CODEC, Request::hostPos, Request::new);

        @Override
        public CustomPacketPayload.Type<Request> type() {
            return TYPE;
        }
    }

    /**
     * Client to server: something done to a service in the Services window: {@code start}, {@code stop} or
     * {@code restart} it, set its {@code startup} to auto, demand or disabled, or its {@code recovery} on or off.
     *
     * @param hostPos the computer
     * @param verb    what is done
     * @param name    the service
     * @param arg     what it is set to, empty for start, stop and restart
     */
    public record Act(IHostAddress hostPos, String verb, String name, String arg) implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<Act> TYPE = new CustomPacketPayload.Type<>(
                ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "act_services"));

        public static final StreamCodec<RegistryFriendlyByteBuf, Act> STREAM_CODEC = StreamCodec.composite(
                IHostAddress.STREAM_CODEC, Act::hostPos,
                ByteBufCodecs.stringUtf8(MOST_TEXT), Act::verb,
                ByteBufCodecs.stringUtf8(MOST_TEXT), Act::name,
                ByteBufCodecs.stringUtf8(MOST_TEXT), Act::arg,
                Act::new);

        public Act {
            verb = TextBounds.clip(verb, MOST_TEXT);
            name = TextBounds.clip(name, MOST_TEXT);
            arg = TextBounds.clip(arg, MOST_TEXT);
        }

        @Override
        public CustomPacketPayload.Type<Act> type() {
            return TYPE;
        }
    }
}
