/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload;

import dev.jstech.computers.os.boot.BootManager;
import dev.jstech.computers.os.boot.BootMenu;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextBounds;
import dev.jstech.core.text.TextCodecs;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

/**
 * Server to client: the machine has stopped at its boot manager, with these entries and this much of the wait
 * left.
 *
 * <p>Sent when the self-test hands over to a system that brings a boot manager, and again whenever a monitor is
 * opened on a machine still standing there. The entries were worked out on the server from the disks that really
 * carry a system, so the menu is an account of the machine rather than a list written in advance.
 */
public record OpenBootMenuPayload(IHostAddress hostPos, IHostAddress monitorPos, BootMenu menu,
                                  int remainingTicks) implements CustomPacketPayload {

    /** The longest an entry's name may be, which is wider than any disk's system and its device together. */
    public static final int MAX_LABEL = 64;
    /** And a line that says how it is not as another. */
    private static final int MAX_AGAINST = 120;

    public static final CustomPacketPayload.Type<OpenBootMenuPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "open_boot_menu"));

    public static final StreamCodec<RegistryFriendlyByteBuf, OpenBootMenuPayload> STREAM_CODEC =
            StreamCodec.of(OpenBootMenuPayload::encode, OpenBootMenuPayload::decode);

    @Override
    public CustomPacketPayload.Type<OpenBootMenuPayload> type() {
        return TYPE;
    }

    private static void encode(final RegistryFriendlyByteBuf buf, final OpenBootMenuPayload p) {
        IHostAddress.write(buf, p.hostPos());
        IHostAddress.write(buf, p.monitorPos());
        buf.writeVarInt(p.remainingTicks());
        buf.writeVarInt(p.menu().defaultIndex());
        buf.writeVarInt(p.menu().countdownTicks());
        // Whose menu it is, by name, since that decides how the screen draws it and which keys it takes.
        buf.writeUtf(p.menu().manager().serializedName(), MAX_LABEL);
        TextCodecs.STREAM_CODEC.encode(buf, cut(p.menu().title()));
        final List<BootMenu.Entry> entries = p.menu().entries();
        buf.writeVarInt(entries.size());
        for (final BootMenu.Entry entry : entries) {
            TextCodecs.STREAM_CODEC.encode(buf, cut(entry.label()));
            buf.writeVarInt(entry.slot());
            buf.writeUtf(TextBounds.clip(entry.osId(), MAX_LABEL), MAX_LABEL);
            buf.writeVarInt(entry.partition());
            buf.writeVarInt(entry.against().size());
            entry.against().forEach(line -> buf.writeUtf(TextBounds.clip(line, MAX_AGAINST), MAX_AGAINST));
        }
    }

    private static OpenBootMenuPayload decode(final RegistryFriendlyByteBuf buf) {
        final IHostAddress host = IHostAddress.read(buf);
        final IHostAddress monitor = IHostAddress.read(buf);
        final int remaining = buf.readVarInt();
        final int chosen = buf.readVarInt();
        final int countdown = buf.readVarInt();
        final BootManager manager = BootManager.named(buf.readUtf(MAX_LABEL));
        final Text title = TextCodecs.STREAM_CODEC.decode(buf);
        final int count = Math.min(buf.readVarInt(), BootMenu.MOST_ENTRIES);
        final List<BootMenu.Entry> entries = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            entries.add(new BootMenu.Entry(TextCodecs.STREAM_CODEC.decode(buf), buf.readVarInt(),
                    buf.readUtf(MAX_LABEL), buf.readVarInt(), against(buf)));
        }
        return new OpenBootMenuPayload(host, monitor, new BootMenu(manager, title, entries, chosen, countdown),
                remaining);
    }

    private static List<String> against(final RegistryFriendlyByteBuf buf) {
        final int count = Math.min(buf.readVarInt(), BootMenu.Entry.MOST_AGAINST);
        final List<String> out = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            out.add(buf.readUtf(MAX_AGAINST));
        }
        return out;
    }

    /*
     * Words that are data (a system's name, a disk's) are cut to the label's width; a declared sentence is put
     * together at the other end, and what goes into it is held to size by the text codec.
     */
    private static Text cut(final Text text) {
        return text instanceof Text.Literal literal && literal.value().length() > MAX_LABEL
                ? Text.literal(TextBounds.clip(literal.value(), MAX_LABEL)) : text;
    }
}
