/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable;

import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextBounds;
import dev.jstech.core.text.TextCodecs;
import dev.jstech.core.text.TextTags;
import io.netty.buffer.ByteBuf;
import java.util.Objects;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * An alert a portable got (computers/docs/design/wireless.md): from its network, of one of the five kinds its Alerts
 * app takes, or from one of its apps, as an alarm going off or a message come in; what it says and the line under it,
 * the game time it came, and whether its player has seen it, which the badge on the app's icon counts.
 *
 * @param kind   the kind of the network's alert; {@link AlertKind#ITEMS} for an app's, which has none
 * @param app    the app it is from, by name: {@link #NETWORK} for the network's
 * @param title  what it says
 * @param detail the line under it
 * @param at     the game time it came
 * @param seen   whether its player has seen it
 */
public record PortableAlert(AlertKind kind, String app, Text title, Text detail, long at, boolean seen) {

    /** The app the network's own alerts are from: the Alerts app. */
    public static final String NETWORK = MobileApp.ALERTS.serializedName();
    /** The longest an app's name runs, one made by a player going by its package's. */
    public static final int MOST_APP = 64;

    public static final StreamCodec<ByteBuf, PortableAlert> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.stringUtf8(16).map(AlertKind::byName, AlertKind::serializedName), PortableAlert::kind,
            ByteBufCodecs.stringUtf8(MOST_APP), PortableAlert::app,
            TextCodecs.STREAM_CODEC, PortableAlert::title,
            TextCodecs.STREAM_CODEC, PortableAlert::detail,
            ByteBufCodecs.VAR_LONG, PortableAlert::at,
            ByteBufCodecs.BOOL, PortableAlert::seen,
            PortableAlert::new);

    public PortableAlert {
        Objects.requireNonNull(kind, "kind");
        Objects.requireNonNull(title, "title");
        Objects.requireNonNull(detail, "detail");
        app = TextBounds.clip(app, MOST_APP);
    }

    /** An alert of its network, of {@code kind}, come at {@code at} and not seen yet. */
    public static PortableAlert ofNetwork(final AlertKind kind, final Text title, final Text detail, final long at) {
        return new PortableAlert(kind, NETWORK, title, detail, at, false);
    }

    /** A notification of the app named {@code app}, come at {@code at} and not seen yet. */
    public static PortableAlert ofApp(final String app, final Text title, final Text detail, final long at) {
        return new PortableAlert(AlertKind.ITEMS, app, title, detail, at, false);
    }

    /** The alert read back from what {@link #write} wrote. */
    public static PortableAlert read(final CompoundTag tag) {
        return new PortableAlert(AlertKind.byName(tag.getString("Kind")),
                tag.contains("App") ? tag.getString("App") : NETWORK, TextTags.read(tag.getCompound("Title")),
                TextTags.read(tag.getCompound("Detail")), tag.getLong("At"), tag.getBoolean("Seen"));
    }

    /** Whether it is its network's, rather than one of its apps'. */
    public boolean fromNetwork() {
        return NETWORK.equals(app);
    }

    /** The same alert, seen. */
    public PortableAlert asSeen() {
        return seen ? this : new PortableAlert(kind, app, title, detail, at, true);
    }

    /** The alert as it is saved. */
    public CompoundTag write() {
        final CompoundTag tag = new CompoundTag();
        tag.putString("Kind", kind.serializedName());
        tag.putString("App", app);
        tag.put("Title", TextTags.write(title));
        tag.put("Detail", TextTags.write(detail));
        tag.putLong("At", at);
        tag.putBoolean("Seen", seen);
        return tag;
    }
}
