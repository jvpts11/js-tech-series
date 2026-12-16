/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.network;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.wireless.NetworkWifi;
import dev.jstech.computers.wireless.WifiInReach;
import dev.jstech.computers.host.IHostAddress;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server to client: the Wi-Fi networks in reach of a computer's Wi-Fi card, as its system's Wi-Fi picker lists them
 * (computers/docs/design/wireless.md), the strongest first, and the network a password it was given did not open, if
 * one did not.
 *
 * @param hostPos  the computer
 * @param networks the Wi-Fi networks in reach
 * @param refused  the network, by its id, the password given did not open; empty when none was refused
 */
public record ComputerWifiPayload(IHostAddress hostPos, List<WifiInReach> networks, String refused)
        implements CustomPacketPayload {

    /** The most networks a list carries. */
    public static final int MOST = 16;

    public static final CustomPacketPayload.Type<ComputerWifiPayload> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "computer_wifi"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ComputerWifiPayload> STREAM_CODEC =
            StreamCodec.composite(
                    IHostAddress.STREAM_CODEC, ComputerWifiPayload::hostPos,
                    WifiInReach.STREAM_CODEC.apply(ByteBufCodecs.list(MOST)), ComputerWifiPayload::networks,
                    ByteBufCodecs.stringUtf8(WifiInReach.MOST_ID), ComputerWifiPayload::refused,
                    ComputerWifiPayload::new);

    public ComputerWifiPayload {
        networks = List.copyOf(networks.size() > MOST ? networks.subList(0, MOST) : networks);
    }

    @Override
    public CustomPacketPayload.Type<ComputerWifiPayload> type() {
        return TYPE;
    }

    /** Client to server: what is in reach of the computer's Wi-Fi card, asked by its open picker. */
    public record Request(IHostAddress hostPos) implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<Request> TYPE = new CustomPacketPayload.Type<>(
                ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "request_computer_wifi"));

        public static final StreamCodec<RegistryFriendlyByteBuf, Request> STREAM_CODEC = StreamCodec.composite(
                IHostAddress.STREAM_CODEC, Request::hostPos, Request::new);

        @Override
        public CustomPacketPayload.Type<Request> type() {
            return TYPE;
        }
    }

    /**
     * Client to server: join the computer's Wi-Fi card to {@code network} with {@code password}, empty for an open one
     * or one it knows; {@code remember} when it is to join it by itself from then on.
     */
    public record Join(IHostAddress hostPos, String network, String password, boolean remember)
            implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<Join> TYPE = new CustomPacketPayload.Type<>(
                ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "join_computer_wifi"));

        public static final StreamCodec<RegistryFriendlyByteBuf, Join> STREAM_CODEC = StreamCodec.composite(
                IHostAddress.STREAM_CODEC, Join::hostPos,
                ByteBufCodecs.stringUtf8(WifiInReach.MOST_ID), Join::network,
                ByteBufCodecs.stringUtf8(NetworkWifi.MOST_PASSWORD), Join::password,
                ByteBufCodecs.BOOL, Join::remember,
                Join::new);

        @Override
        public CustomPacketPayload.Type<Join> type() {
            return TYPE;
        }
    }

    /** Client to server: switch the computer's Wi-Fi radio on or off. */
    public record Radio(IHostAddress hostPos, boolean on) implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<Radio> TYPE = new CustomPacketPayload.Type<>(
                ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "computer_wifi_radio"));

        public static final StreamCodec<RegistryFriendlyByteBuf, Radio> STREAM_CODEC = StreamCodec.composite(
                IHostAddress.STREAM_CODEC, Radio::hostPos,
                ByteBufCodecs.BOOL, Radio::on,
                Radio::new);

        @Override
        public CustomPacketPayload.Type<Radio> type() {
            return TYPE;
        }
    }
}
