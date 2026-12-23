/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload;

import dev.jstech.computers.os.FileSystemType;
import dev.jstech.computers.os.boot.BootIdentity;
import dev.jstech.computers.os.boot.BootSequence;
import dev.jstech.computers.os.boot.BootSplash;
import dev.jstech.computers.os.boot.DiskCheck;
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
 * Server to client: the system is coming up on this machine, what it has to say while it does, and how much of it
 * is left.
 *
 * <p>Sent when the self-test hands over and again whenever a monitor is opened on a machine still coming up, so a
 * player who walked away and came back joins it where it has got to. Every line was worked out on the server from
 * the machine itself; the screen only decides when each one has been reached.
 *
 * <p>The same sequence carries a machine on its way down, where nothing follows it: {@code endsDark} says that
 * what comes after this is a dark monitor rather than a system, so the screen sees itself out.
 */
public record OpenSystemBootPayload(IHostAddress hostPos, IHostAddress monitorPos, int remainingTicks, int totalTicks,
                                    BootSequence sequence, boolean endsDark, BootSplash splash,
                                    BootIdentity who, DiskCheck check) implements CustomPacketPayload {

    /** The longest a name or a mark may be; anything past it is a sentence, not a name. */
    public static final int MAX_TEXT = 64;
    /**
     * The longest a line of the wall may be, a kernel's log line among them: OpenBSD's booting line runs past ninety
     * characters, and the screen wraps what does not fit rather than losing it.
     */
    public static final int MAX_LINE = 160;

    public static final CustomPacketPayload.Type<OpenSystemBootPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "open_system_boot"));

    public static final StreamCodec<RegistryFriendlyByteBuf, OpenSystemBootPayload> STREAM_CODEC =
            StreamCodec.of(OpenSystemBootPayload::encode, OpenSystemBootPayload::decode);

    public OpenSystemBootPayload {
        check = check == null ? DiskCheck.NONE : check;
    }

    /** The same, for a coming-up or a going-down that starts with no check of its disks. */
    public OpenSystemBootPayload(final IHostAddress hostPos, final IHostAddress monitorPos, final int remainingTicks,
                                 final int totalTicks, final BootSequence sequence, final boolean endsDark,
                                 final BootSplash splash, final BootIdentity who) {
        this(hostPos, monitorPos, remainingTicks, totalTicks, sequence, endsDark, splash, who, DiskCheck.NONE);
    }

    @Override
    public CustomPacketPayload.Type<OpenSystemBootPayload> type() {
        return TYPE;
    }

    private static void encode(final RegistryFriendlyByteBuf buf, final OpenSystemBootPayload p) {
        IHostAddress.write(buf, p.hostPos());
        IHostAddress.write(buf, p.monitorPos());
        buf.writeVarInt(p.remainingTicks());
        buf.writeVarInt(p.totalTicks());
        buf.writeUtf(p.splash().serializedName(), MAX_TEXT);
        TextCodecs.STREAM_CODEC.encode(buf, clip(p.sequence().title()));
        TextCodecs.STREAM_CODEC.encode(buf, clip(p.sequence().subtitle()));
        final List<BootSequence.Line> lines = p.sequence().lines();
        buf.writeVarInt(lines.size());
        for (final BootSequence.Line line : lines) {
            TextCodecs.STREAM_CODEC.encode(buf, clip(line.label()));
            TextCodecs.STREAM_CODEC.encode(buf, clip(line.value()));
            buf.writeUtf(clip(line.mark()), MAX_TEXT);
            buf.writeBoolean(line.good());
        }
        buf.writeBoolean(p.endsDark());
        buf.writeUtf(clip(p.who().desktopId()), MAX_TEXT);
        buf.writeUtf(clip(p.who().systemName()), MAX_TEXT);
        buf.writeUtf(clip(p.who().hostName()), MAX_TEXT);
        buf.writeUtf(clip(p.who().look()), MAX_TEXT);
        buf.writeUtf(clip(p.who().splash()), MAX_TEXT);
        buf.writeUtf(p.check().look().serializedName(), MAX_TEXT);
        buf.writeUtf(p.check().type().serializedName(), MAX_TEXT);
        buf.writeVarLong(p.check().usedMb());
        buf.writeVarLong(p.check().capacityMb());
        buf.writeVarInt(p.check().kinds());
        buf.writeVarInt(p.check().ticks());
    }

    private static OpenSystemBootPayload decode(final RegistryFriendlyByteBuf buf) {
        final IHostAddress host = IHostAddress.read(buf);
        final IHostAddress monitor = IHostAddress.read(buf);
        final int remaining = buf.readVarInt();
        final int total = buf.readVarInt();
        final BootSplash splash = BootSplash.byName(buf.readUtf(MAX_TEXT));
        final Text title = TextCodecs.STREAM_CODEC.decode(buf);
        final Text subtitle = TextCodecs.STREAM_CODEC.decode(buf);
        final int count = Math.min(buf.readVarInt(), BootSequence.MOST_LINES);
        final List<BootSequence.Line> lines = new ArrayList<>(count);
        for (int i = 0; i < count; i++) {
            lines.add(new BootSequence.Line(TextCodecs.STREAM_CODEC.decode(buf), TextCodecs.STREAM_CODEC.decode(buf),
                    buf.readUtf(MAX_TEXT), buf.readBoolean()));
        }
        final boolean endsDark = buf.readBoolean();
        final BootIdentity who = new BootIdentity(buf.readUtf(MAX_TEXT), buf.readUtf(MAX_TEXT), buf.readUtf(MAX_TEXT),
                buf.readUtf(MAX_TEXT), buf.readUtf(MAX_TEXT));
        final DiskCheck check = new DiskCheck(DiskCheck.Look.byName(buf.readUtf(MAX_TEXT)),
                FileSystemType.byName(buf.readUtf(MAX_TEXT)), buf.readVarLong(), buf.readVarLong(), buf.readVarInt(),
                buf.readVarInt());
        return new OpenSystemBootPayload(host, monitor, remaining, total, new BootSequence(title, subtitle, lines),
                endsDark, splash, who, check);
    }

    /*
     * Cut rather than refused: a machine that names a drive something enormous should still come up, and the cap
     * is wider than anything a step of a starting system has to say.
     */
    private static String clip(final String text) {
        return TextBounds.clip(text, MAX_TEXT);
    }

    /*
     * Words that are data are cut too, at a line's length. A declared sentence is not, since what it says is put
     * together at the other end; what goes into it is held to size by the text codec.
     */
    private static Text clip(final Text text) {
        return text instanceof Text.Literal literal ? Text.literal(TextBounds.clip(literal.value(), MAX_LINE)) : text;
    }
}
