/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.portable;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.operation.payload.MessengerActionPayload;
import dev.jstech.computers.portable.PortableNotebook;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.core.id.IStableName;
import dev.jstech.core.id.StableNames;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Client to server: what a player did on a portable held in their hand, on its system or in one of its apps: installed
 * an app, looked at or let go its alerts, chose which alerts it takes and which items it watches, asked the network
 * for items into it, took them out or sent them back, deposited, crafted, kept and sent its pictures, talked on the
 * Messenger, or asked what its maps and its prospecting show.
 *
 * @param device the device's id
 * @param action what was done
 * @param named  what it was done to, by name: an app, a kind of alert, a room of the Messenger, a computer; empty for
 *               none
 * @param text   what was said on the Messenger; empty otherwise
 * @param key    the item it was about, for the actions on items
 * @param amount how many, the level of a watch, the inventory's slot of a deposit, or the number of a picture
 */
public record PortableActionPayload(UUID device, Action action, String named, String text, Optional<StorageKey> key,
                                    long amount) implements CustomPacketPayload {

    /** The longest a name runs on the wire: a conversation of the Messenger, named by the two whole addresses in it. */
    public static final int MOST_NAMED = MessengerActionPayload.MOST_ROOM;
    /** The longest a text runs on the wire: a note's whole text, or a picture to be known by on the Messenger. */
    public static final int MOST_TEXT = Math.max(MessengerActionPayload.MOST_LETTERS, PortableNotebook.MOST_TEXT);
    /** What an app asked for says when it is to go on the device's memory card. */
    public static final String CARD = "card";
    private static final int MOST_ACTION_NAME = 16;

    public static final CustomPacketPayload.Type<PortableActionPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "portable_action"));

    public static final StreamCodec<RegistryFriendlyByteBuf, PortableActionPayload> STREAM_CODEC =
            StreamCodec.composite(
                    UUIDUtil.STREAM_CODEC, PortableActionPayload::device,
                    ByteBufCodecs.stringUtf8(MOST_ACTION_NAME).map(Action::byName, Action::serializedName),
                    PortableActionPayload::action,
                    ByteBufCodecs.stringUtf8(MOST_NAMED), PortableActionPayload::named,
                    ByteBufCodecs.stringUtf8(MOST_TEXT), PortableActionPayload::text,
                    ByteBufCodecs.optional(StorageKey.STREAM_CODEC), PortableActionPayload::key,
                    ByteBufCodecs.VAR_LONG, PortableActionPayload::amount,
                    PortableActionPayload::new);

    /** An action about nothing in particular. */
    public static PortableActionPayload of(final UUID device, final Action action) {
        return new PortableActionPayload(device, action, "", "", Optional.empty(), 0L);
    }

    /** An action about something named. */
    public static PortableActionPayload named(final UUID device, final Action action, final String named) {
        return new PortableActionPayload(device, action, named, "", Optional.empty(), 0L);
    }

    /** An action on {@code amount} of an item. */
    public static PortableActionPayload item(final UUID device, final Action action, final StorageKey key,
                                             final long amount) {
        return new PortableActionPayload(device, action, "", "", Optional.of(key), amount);
    }

    /** An action on a number: an inventory's slot, a picture. */
    public static PortableActionPayload numbered(final UUID device, final Action action, final String named,
                                                 final long amount) {
        return new PortableActionPayload(device, action, named, "", Optional.empty(), amount);
    }

    /** An action with words: a note's title and its text, the text copied. */
    public static PortableActionPayload texted(final UUID device, final Action action, final String named,
                                               final String text, final long amount) {
        return new PortableActionPayload(device, action, named, text, Optional.empty(), amount);
    }

    @Override
    public CustomPacketPayload.Type<PortableActionPayload> type() {
        return TYPE;
    }

    /** What a player can do on a portable that the server keeps or answers. */
    public enum Action implements IStableName {
        /**
         * Asks for the app named from the store, served by the network's Mirror, or for its newer version; on the
         * memory card when the text says {@link #CARD}.
         */
        INSTALL("install"),
        /** Gives up the app named while it is on its way from the store. */
        INSTALL_CANCEL("install_cancel"),
        /** Marks every alert seen, as opening where they are listed does. */
        SEE_ALERTS("see_alerts"),
        /** Says the player unlocked the device: slid, swiped or tapped its lock open. */
        UNLOCK("unlock"),
        /** Lets every alert go. */
        CLEAR_ALERTS("clear_alerts"),
        /** Takes the kind of alert named, or stops taking it. */
        TOGGLE_ALERT("toggle_alert"),
        /** Watches the item at the level in {@code amount}, or moves its level. */
        WATCH("watch"),
        /** Stops watching the item. */
        UNWATCH("unwatch"),
        /** Asks for the network app's view: the network's stock, the device's storage, the crafts and the jobs. */
        NETWORK("network"),
        /** Requests {@code amount} of the item from the network into the device's own storage. */
        REQUEST("request"),
        /** Takes {@code amount} of the item from the device's storage into the inventory. */
        TAKE("take"),
        /** Returns {@code amount} of the item from the device's storage to the network. */
        RETURN("return"),
        /** Deposits the inventory's slot {@code amount} into the network. */
        DEPOSIT("deposit"),
        /** Deposits the whole of the inventory, but for what is held, into the network. */
        DEPOSIT_ALL("deposit_all"),
        /** Crafts {@code amount} of the item on the network. */
        CRAFT("craft"),
        /** Asks how the network would craft {@code amount} of the item. */
        PLAN("plan"),
        /** Asks for the gallery: its pictures and the computers they can be sent to. */
        GALLERY("gallery"),
        /** Sends the picture numbered {@code amount} to the computer named, by its node. */
        SEND_PICTURE("send_picture"),
        /** Deletes the picture numbered {@code amount}. */
        DELETE_PICTURE("delete_picture"),
        /** Marks the picture numbered {@code amount} as liked, or no longer. */
        LIKE_PICTURE("like_picture"),
        /** Cuts the video numbered {@code amount} into a new one, from and to the milliseconds {@code text} says. */
        CUT_VIDEO("cut_video"),
        /** Asks something of the Messenger about the room named: an act and its words, as the text has them. */
        MESSENGER("messenger"),
        /** Asks what the maps show round the device. */
        MAP("map"),
        /** Asks what the prospecting finds round the device. */
        PROSPECT("prospect"),
        /** Asks for the device's wallet: its balance and its history. */
        WALLET("wallet"),
        /** Makes the device's wallet, when it has none. */
        WALLET_CREATE("wallet_create"),
        /** Sends {@code amount} from the device's wallet to the address named. */
        WALLET_SEND("wallet_send"),
        /** Asks for the Wi-Fi networks in reach, as the device's Wi-Fi page lists them. */
        WIFI("wifi"),
        /** Joins the Wi-Fi of the network named, by its id, with the password in {@code text}. */
        WIFI_JOIN("wifi_join"),
        /** Says the page and the app its screen shows, named "PAGE" or "PAGE:app": its glass shows them elsewhere. */
        SHOWN("shown"),
        /** Locks it, by the Lock button beside its screen. */
        LOCK("lock"),
        /** Says its screen is held up. */
        RAISED("raised"),
        /** Says its screen was closed, which its auto-lock counts from. */
        PUT_DOWN("put_down"),
        /** Sets its auto-lock time to {@code amount} seconds, or never. */
        AUTO_LOCK("auto_lock"),
        /** Asks for the notes app: its notes, its clipboard and the computers a note is shared to. */
        NOTES("notes"),
        /** Writes the note numbered {@code amount}, or a new one for -1: its title named, its text in {@code text}. */
        NOTE_SAVE("note_save"),
        /** Deletes the note numbered {@code amount}. */
        NOTE_DELETE("note_delete"),
        /** Says the note numbered {@code amount} is open, or none for -1, which Continuity hands to a computer. */
        NOTE_OPEN("note_open"),
        /** Copies {@code text} to the device's clipboard. */
        COPY("copy"),
        /** Shares the note numbered {@code amount} to the computer named, by its node, as a text file. */
        NOTE_SHARE("note_share"),
        /** Asks for the music player: the songs on the device, the one playing, the computers to copy from. */
        MUSIC("music"),
        /** Plays the song at {@code amount}, or takes the paused one up again for -1. */
        MUSIC_PLAY("music_play"),
        /** Pauses the song playing. */
        MUSIC_PAUSE("music_pause"),
        /** Goes to the next song. */
        MUSIC_NEXT("music_next"),
        /** Goes to the song before, or the start of this one. */
        MUSIC_PREVIOUS("music_previous"),
        /** Copies the songs of the music folder of the computer named, by its node, onto the device. */
        MUSIC_FETCH("music_fetch"),
        /** Deletes the song at {@code amount}. */
        MUSIC_DELETE("music_delete"),
        /** Asks how the device is set up: its settings, its Clock, and what spent its battery. */
        SETTINGS("settings"),
        /** Sets the setting named to {@code amount}. */
        SET("set"),
        /** Has the app named notify, for an {@code amount} of one, or keep quiet, for none. */
        NOTIFY("notify"),
        /** Locks with the kind named from now on: {@code text} has a line for its secret now and one for the new. */
        SET_LOCK("set_lock"),
        /** Tries {@code text} on the lock. */
        OPEN_LOCK("open_lock"),
        /** Takes the lock off a device whose owner forgot what it asks for. */
        FORGOT_LOCK("forgot_lock"),
        /** Erases everything on the device. */
        ERASE("erase"),
        /** Takes the app named off the device. */
        UNINSTALL("uninstall"),
        /** Puts its home's icons in the order of the names in {@code text}, a comma between two. */
        ARRANGE("arrange"),
        /** Writes the alarm numbered {@code amount}, its label named, its minute and whether daily in {@code text}. */
        ALARM_SET("alarm_set"),
        /** Turns the alarm numbered {@code amount} on, named "on", or off. */
        ALARM_TURN("alarm_turn"),
        /** Deletes the alarm numbered {@code amount}. */
        ALARM_DELETE("alarm_delete"),
        /** Starts the timer for {@code amount} ticks. */
        TIMER_START("timer_start"),
        /** Pauses the timer, or lets the paused one run on. */
        TIMER_PAUSE("timer_pause"),
        /** Cancels the timer. */
        TIMER_CANCEL("timer_cancel"),
        /** Starts the stopwatch, or stops it. */
        STOPWATCH("stopwatch"),
        /** Marks a lap of the stopwatch, or puts the one standing still back to nought. */
        LAP("lap"),
        /** Something done in Soundfoundry: named by its {@code TunerAction}, to the song {@code text} names. */
        TUNER("tuner"),
        /** Asks for the apps made by players in the store. */
        SHELF("shelf"),
        /** Installs the app made by a player named, or its newer version, from the store. */
        OWN_INSTALL("own_install"),
        /** Opens the app made by a player named, or goes back to it. */
        OWN_OPEN("own_open"),
        /** Ends the app made by a player named, as throwing its card away does. */
        OWN_END("own_end"),
        /** Lets the app named have the permission in {@code text}, for an {@code amount} of one, or not, for none. */
        OWN_ALLOW("own_allow"),
        /** Asks for the picture {@code text} the app made by a player named brought. */
        OWN_PICTURE("own_picture"),
        /** Asks for the packages on the device and on the computer of node named, if any. */
        FILES("files"),
        /** Copies the package at the path in {@code text} of the computer of node named onto the device. */
        FILES_COPY("files_copy"),
        /** Installs the package named among the device's files. */
        FILES_INSTALL("files_install"),
        /** Deletes the package named among the device's files. */
        FILES_DELETE("files_delete"),
        /** Asks for the weather where the device is, now and to come. */
        WEATHER("weather");

        private final String serializedName;

        private static final StableNames<Action> NAMES = StableNames.of(Action.class);

        Action(final String serializedName) {
            this.serializedName = serializedName;
        }

        /** The action of that name; an unknown one only marks the alerts seen, which changes nothing harmful. */
        public static Action byName(final String name) {
            return NAMES.byName(name, SEE_ALERTS);
        }

        @Override
        public String serializedName() {
            return serializedName;
        }
    }
}
