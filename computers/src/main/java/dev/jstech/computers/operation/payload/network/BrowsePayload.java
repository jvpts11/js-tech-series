/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.network;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.internet.web.WebLook;
import dev.jstech.core.text.TextBounds;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server to client: what came back of a page a window asked for (computers/docs/design/internet.md), a browser's or
 * Postie's: the URL it ended at after any redirects, the server's status, headers and body, or why nothing came.
 *
 * @param hostPos the computer the window runs on
 * @param window  which window asked, as the client numbers its windows
 * @param url     the URL the answer is for, after the redirects the window followed
 * @param status  the server's status, 0 when nothing answered
 * @param headers the server's headers
 * @param body    what it sent, cut at {@link #MOST_BODY}
 * @param refusal why nothing answered, by the name HttpRefusal gives it
 * @param error   the same in curl's words, which Postie shows
 * @param secure  whether it came over HTTPS from a server this computer trusts
 * @param took    how many ticks it took there and back
 * @param sheets  the style sheets the page asks for, one after another, for a window that knows styles
 */
public record BrowsePayload(IHostAddress hostPos, int window, String url, int status, List<String> headers,
                            String body, String refusal, String error, boolean secure, int took, String sheets)
        implements CustomPacketPayload {

    /** The longest URL a window sends or gets back. */
    public static final int MOST_URL = 512;
    /** The most of a page that crosses to the window; a bigger page is cut, as the reader cuts it anyway. */
    public static final int MOST_BODY = 32_000;
    /** The most of a page's style sheets that crosses with it, all of them together. */
    public static final int MOST_SHEETS = 32_000;
    /** The most headers that cross. */
    public static final int MOST_HEADERS = 32;
    /** The longest header. */
    public static final int MOST_HEADER = 256;
    /** The longest of the short words: a method, a refusal's name, an error. */
    public static final int MOST_WORD = 256;

    public static final CustomPacketPayload.Type<BrowsePayload> TYPE = new CustomPacketPayload.Type<>(
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "browse_page"));

    private static final StreamCodec<ByteBuf, List<String>> HEADERS =
            ByteBufCodecs.stringUtf8(MOST_HEADER).apply(ByteBufCodecs.list(MOST_HEADERS));

    public static final StreamCodec<RegistryFriendlyByteBuf, BrowsePayload> STREAM_CODEC = StreamCodec.of(
            (buf, page) -> {
                IHostAddress.STREAM_CODEC.encode(buf, page.hostPos());
                buf.writeVarInt(page.window());
                buf.writeUtf(page.url(), MOST_URL);
                buf.writeVarInt(page.status());
                HEADERS.encode(buf, page.headers());
                buf.writeUtf(page.body(), MOST_BODY);
                buf.writeUtf(page.refusal(), MOST_WORD);
                buf.writeUtf(page.error(), MOST_WORD);
                buf.writeBoolean(page.secure());
                buf.writeVarInt(page.took());
                buf.writeUtf(page.sheets(), MOST_SHEETS);
            },
            buf -> {
                final IHostAddress hostPos = IHostAddress.STREAM_CODEC.decode(buf);
                final int window = buf.readVarInt();
                final String url = buf.readUtf(MOST_URL);
                final int status = buf.readVarInt();
                final List<String> headers = HEADERS.decode(buf);
                return new BrowsePayload(hostPos, window, url, status, headers, buf.readUtf(MOST_BODY),
                        buf.readUtf(MOST_WORD), buf.readUtf(MOST_WORD), buf.readBoolean(), buf.readVarInt(),
                        buf.readUtf(MOST_SHEETS));
            });

    /** A page that asks for no style sheet. */
    public BrowsePayload(final IHostAddress hostPos, final int window, final String url, final int status,
                         final List<String> headers, final String body, final String refusal, final String error,
                         final boolean secure, final int took) {
        this(hostPos, window, url, status, headers, body, refusal, error, secure, took, "");
    }

    public BrowsePayload {
        sheets = TextBounds.clip(sheets, MOST_SHEETS);
        url = TextBounds.clip(url, MOST_URL);
        headers = headers.stream().limit(MOST_HEADERS).map(h -> TextBounds.clip(h, MOST_HEADER)).toList();
        body = TextBounds.clip(body, MOST_BODY);
        refusal = TextBounds.clip(refusal, MOST_WORD);
        error = TextBounds.clip(error, MOST_WORD);
    }

    @Override
    public CustomPacketPayload.Type<BrowsePayload> type() {
        return TYPE;
    }

    /**
     * Client to server: a window asks for a page.
     *
     * @param method the HTTP method: GET for a link, POST for a form that says so, any for Postie
     * @param body   what a POST sends
     * @param verify whether a server must be trusted over HTTPS; false once the player chose to go on anyway
     * @param look   how much of a page's look the window knows, which says what is fetched with it
     */
    public record Fetch(IHostAddress hostPos, int window, String method, String url, String body,
                        List<String> headers, boolean verify, WebLook look) implements CustomPacketPayload {

        public static final CustomPacketPayload.Type<Fetch> TYPE = new CustomPacketPayload.Type<>(
                ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "browse_fetch"));

        public static final StreamCodec<RegistryFriendlyByteBuf, Fetch> STREAM_CODEC = StreamCodec.of(
                (buf, fetch) -> {
                    IHostAddress.STREAM_CODEC.encode(buf, fetch.hostPos());
                    buf.writeVarInt(fetch.window());
                    buf.writeUtf(fetch.method(), MOST_WORD);
                    buf.writeUtf(fetch.url(), MOST_URL);
                    buf.writeUtf(fetch.body(), MOST_BODY);
                    HEADERS.encode(buf, fetch.headers());
                    buf.writeBoolean(fetch.verify());
                    buf.writeVarInt(fetch.look().id());
                },
                buf -> new Fetch(IHostAddress.STREAM_CODEC.decode(buf), buf.readVarInt(), buf.readUtf(MOST_WORD),
                        buf.readUtf(MOST_URL), buf.readUtf(MOST_BODY), HEADERS.decode(buf), buf.readBoolean(),
                        WebLook.byId(buf.readVarInt())));

        /** Asked for by what only reads what the page says. */
        public Fetch(final IHostAddress hostPos, final int window, final String method, final String url,
                     final String body, final List<String> headers, final boolean verify) {
            this(hostPos, window, method, url, body, headers, verify, WebLook.NONE);
        }

        public Fetch {
            method = TextBounds.clip(method, MOST_WORD);
            url = TextBounds.clip(url, MOST_URL);
            body = TextBounds.clip(body, MOST_BODY);
            headers = headers.stream().limit(MOST_HEADERS).map(h -> TextBounds.clip(h, MOST_HEADER)).toList();
        }

        @Override
        public CustomPacketPayload.Type<Fetch> type() {
            return TYPE;
        }
    }
}
