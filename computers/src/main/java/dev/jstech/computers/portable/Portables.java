/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable;

import dev.jstech.computers.advancement.JscEvents;
import dev.jstech.computers.blockentity.AccessPointBlockEntity;
import dev.jstech.computers.machine.MirrorService;
import dev.jstech.computers.operation.payload.portable.PortableActionPayload;
import dev.jstech.computers.operation.payload.portable.PortableViewPayload;
import dev.jstech.computers.portable.app.AppInstalls;
import dev.jstech.computers.portable.app.AppPermission;
import dev.jstech.computers.portable.app.AppRuns;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.computers.storage.StorageKey;
import dev.jstech.computers.wireless.NetworkWifi;
import dev.jstech.computers.wireless.WirelessLink;
import dev.jstech.computers.wireless.WirelessStandard;
import dev.jstech.core.persistence.NetworkNames;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextBounds;
import dev.jstech.core.util.ShortId;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * What a portable device does while it is carried (computers/docs/design/wireless.md), on the server: it takes its
 * id and its state the first time, draws its battery while it is on, joins the network of the nearest access point
 * that reaches its player once a second, at the speed of the older end, and tells its player's game what it keeps
 * whenever that changes. A device whose battery goes flat switches off; it comes back on out of its dock.
 */
public final class Portables {

    /** A carried device on draws its battery this often, that many ticks' worth at once, so its bar moves in steps. */
    public static final int DRAW_EVERY = 100;
    /** A carried device on looks for its access point, and says what it keeps, this often. */
    public static final int LOOK_EVERY = 20;

    /* What each player's game was last told of each device it carries: its state's version and the Mirror's reach. */
    private static final Map<ServerPlayer, Map<UUID, Told>> TOLD = new WeakHashMap<>();
    /* The stack each device carried is, which tells it from a copy of its item. */
    private static final CarriedStacks CARRIED = new CarriedStacks(Portables::id);
    /* The longest name of a page its screen says it shows. */
    private static final int MOST_PAGE = 16;
    private static volatile Consumer<InteractionHand> opener = hand -> {
    };
    private static volatile Consumer<BlockPos> dockOpener = pos -> {
    };
    private static volatile Consumer<ItemStack> heldUpCheck = stack -> {
    };

    private Portables() {
    }

    /** Holds up the device in {@code hand}, on the player's game; the game says how, as it starts. */
    public static void open(final InteractionHand hand) {
        opener.accept(hand);
    }

    /** Says what holds a device up: the player's game does, once, as it starts. */
    public static void useOpener(final Consumer<InteractionHand> what) {
        opener = Objects.requireNonNull(what, "what");
    }

    /** Uses the device standing in the dock at {@code dock} where it stands, on the player's game. */
    public static void openDocked(final BlockPos dock) {
        dockOpener.accept(dock);
    }

    /** Says what uses a device in its dock: the player's game does, once, as it starts. */
    public static void useDockOpener(final Consumer<BlockPos> what) {
        dockOpener = Objects.requireNonNull(what, "what");
    }

    /**
     * Checks, on its player's game, that a device carried whose server keeps it held up still has its screen up there,
     * telling the server it was put down when it has not, as after the player left the world with it up.
     */
    public static void checkHeldUp(final ItemStack stack) {
        heldUpCheck.accept(stack);
    }

    /** Says what checks a carried device's screen is still up: the player's game does, once, as it starts. */
    public static void useHeldUpCheck(final Consumer<ItemStack> what) {
        heldUpCheck = Objects.requireNonNull(what, "what");
    }

    /** What the device's screen shows: as it was left, or locked for one never held up. */
    public static PortableShown shown(final ItemStack stack) {
        return stack.getOrDefault(ComputingComponents.PORTABLE_SHOWN.get(), PortableShown.NEW);
    }

    /**
     * Locks the device of {@code model} in {@code stack} when its screen has been closed for its auto-lock time at the
     * game time {@code now}; answers whether it locked now.
     */
    public static boolean autoLock(final ItemStack stack, final PortableModel model, final long now) {
        final PortableShown shown = stack.get(ComputingComponents.PORTABLE_SHOWN.get());
        if (shown == null || !shown.locksAt(model, now)) {
            return false;
        }
        stack.set(ComputingComponents.PORTABLE_SHOWN.get(), shown.lock());
        return true;
    }

    /**
     * Closes the screen of the device in {@code stack} at the game time {@code now} when it is still held up: it left
     * its user's hands, so its auto-lock time starts.
     */
    public static void putDown(final ItemStack stack, final long now) {
        final PortableShown shown = stack.get(ComputingComponents.PORTABLE_SHOWN.get());
        if (shown != null && shown.closedAt() == PortableShown.HELD_UP) {
            stack.set(ComputingComponents.PORTABLE_SHOWN.get(), shown.putDown(now));
        }
    }

    /** The id of the device in {@code stack}, or null for one never carried. */
    @Nullable
    public static UUID id(final ItemStack stack) {
        return stack.get(ComputingComponents.PORTABLE_ID.get());
    }

    /** What its battery holds, in millijoules: a device never carried is full. */
    public static int battery(final ItemStack stack, final PortableModel model) {
        final Integer stored = stack.get(ComputingComponents.PORTABLE_BATTERY.get());
        return stored == null ? PortableBattery.capacity(model) : stored;
    }

    /** Whether the device is on: switched on, its battery not flat. */
    public static boolean isOn(final ItemStack stack) {
        return stack.has(ComputingComponents.PORTABLE_ON_SINCE.get());
    }

    /** The game time the device was switched on, or -1 while it is off. */
    public static long onSince(final ItemStack stack) {
        final Long since = stack.get(ComputingComponents.PORTABLE_ON_SINCE.get());
        return since == null ? -1L : since;
    }

    /** Switches the device on at {@code now}, which plays its start, when its battery has anything in it. */
    public static void switchOn(final ItemStack stack, final PortableModel model, final long now) {
        if (battery(stack, model) > 0) {
            stack.set(ComputingComponents.PORTABLE_ON_SINCE.get(), now);
        }
    }

    /** Switches the device off: it leaves its network, its link goes, its players' apps end and it locks. */
    public static void switchOff(final ServerLevel level, final ItemStack stack) {
        stack.remove(ComputingComponents.PORTABLE_ON_SINCE.get());
        stack.remove(ComputingComponents.PORTABLE_LINK.get());
        stack.set(ComputingComponents.PORTABLE_SHOWN.get(), shown(stack).lock());
        final UUID id = id(stack);
        if (id != null) {
            AppRuns.endAll(id);
            PortableLinks.left(level, id);
        }
    }

    /** Sets what the device's battery holds, in millijoules, from none to full. */
    public static void setBattery(final ItemStack stack, final PortableModel model, final int millijoules) {
        stack.set(ComputingComponents.PORTABLE_BATTERY.get(),
                Math.max(0, Math.min(PortableBattery.capacity(model), millijoules)));
    }

    /**
     * The device in {@code stack}, of {@code model}, carried by {@code player} this tick: given its id and its state
     * the first time; switched on when it is carried off with charge in it (new, or out of its dock); then drawn,
     * joined and its player told as often as each is due. A copy of a device's item is a device of its own from its
     * first tick beside the other.
     */
    public static void carried(final ServerPlayer player, final ItemStack stack, final PortableModel model) {
        final ServerLevel level = player.serverLevel();
        final long now = level.getGameTime();
        final PortableDevices devices = PortableDevices.get(level.getServer());
        final UUID named = id(stack);
        final UUID id = named == null || isCopy(player, stack, named) ? UUID.randomUUID() : named;
        if (!id.equals(named)) {
            stack.set(ComputingComponents.PORTABLE_ID.get(), id);
            if (named == null) {
                setBattery(stack, model, battery(stack, model));
            } else {
                devices.separate(named, id, level.registryAccess());
            }
        }
        CARRIED.carry(id, player, stack);
        putDownOutOfHand(player, stack, now);
        autoLock(stack, model, now);
        // A song playing on it follows it about in its carrier's pocket.
        PortableMusic.carried(player, id);
        final PortableState state = devices.of(id, model);
        // Whoever first carries a device is whose it is.
        devices.claim(id, player.getUUID(), player.getGameProfile().getName());
        // In an inventory, on or flat, it is not lost.
        if (now % LOOK_EVERY == 0 || state.seenAt() == 0L) {
            devices.seen(id, now, player.getUUID());
        }
        final boolean wasOn = isOn(stack);
        if (!wasOn) {
            switchOn(stack, model, now);
            if (!isOn(stack)) {
                return;
            }
        }
        // The apps made by players run on it wherever its carrier goes.
        if (stack.getItem() instanceof PortableItem item) {
            AppRuns.present(player, level, player.blockPosition(), stack, item);
        }
        // What its store is bringing comes in its carrier's pocket too, as long as its network reaches it.
        if (now % PortableStore.STEP_EVERY == 0) {
            PortableStore.step(player, level, id, state);
        }
        // Switched on this tick, it has been on for no time: the step of drawing waits for the next one due.
        if (wasOn && now % DRAW_EVERY == 0) {
            final int left = battery(stack, model) - PortableSystem.draw(devices, id, state, shown(stack), DRAW_EVERY);
            setBattery(stack, model, left);
            if (left <= 0) {
                switchOff(level, stack);
                return;
            }
        }
        if (now % LOOK_EVERY == 0) {
            final NetworkUuid network = join(level, player, stack, model, id, now);
            PortableSystem.ring(level, devices, id, state);
            tell(player, id, state, MirrorService.servingOn(level, network));
            // The Wi-Fi networks in reach, as its Wi-Fi page lists them, when they changed.
            PortableWifi.tell(player, level, stack, id, false);
        }
    }

    /**
     * What {@code player} did on the device in their hand that {@code payload} names: on its system, which changes
     * what it keeps, or in one of its apps, which asks the network or the world and is answered by that app. A device
     * switched off does nothing, and one whose lock asks for a secret does nothing but its lock's own until it is
     * given it.
     */
    public static void act(final PortableActionPayload payload, final ServerPlayer player, final ServerLevel level) {
        final ItemStack held = held(player, payload.device());
        if (held.isEmpty() || !(held.getItem() instanceof PortableItem item) || !isOn(held)) {
            return;
        }
        final UUID device = payload.device();
        final PortableDevices devices = PortableDevices.get(level.getServer());
        final PortableState state = devices.of(device, item.model());
        if (shut(held, state) && !PortableSystem.allowedLocked(payload.action())) {
            return;
        }
        // An app's work is done only on a device that has that app.
        final MobileApp needs = appOf(payload.action());
        if (needs != null && !state.installed().contains(needs)) {
            return;
        }
        // One that goes by where the device is learns nothing while its settings keep that from it.
        if (needs != null && needs.goesByPlace() && MobileSetting.LOCATION.on(item.model())
                && !state.settings().on(MobileSetting.LOCATION)) {
            return;
        }
        final PortableLinks.Joined joined = PortableLinks.of(level, device);
        final boolean mirror = joined != null && MirrorService.servingOn(level, joined.network());
        final StorageKey key = payload.key().orElse(null);
        final long amount = payload.amount();
        switch (payload.action()) {
            case INSTALL -> {
                final MobileApp app = MobileApp.byName(payload.named());
                if (app != null && mirror) {
                    PortableStore.ask(player, level, device, state, app, PortableActionPayload.CARD.equals(
                            payload.text()));
                }
            }
            case INSTALL_CANCEL -> PortableStore.cancel(player, level, device, state, payload.named());
            case WIFI -> PortableWifi.tell(player, level, held, device, true);
            case WIFI_JOIN -> PortableWifi.join(player, level, held, item.model(), device, payload.named(),
                    payload.text());
            case SEE_ALERTS -> devices.seeAll(device);
            case UNLOCK -> JscEvents.award(player, JscEvents.PORTABLE_UNLOCKED);
            case CLEAR_ALERTS -> devices.clearAlerts(device);
            case TOGGLE_ALERT -> devices.toggle(device, AlertKind.byName(payload.named()));
            case WATCH -> {
                if (key != null) {
                    devices.watch(device, key, amount);
                }
            }
            case UNWATCH -> {
                if (key != null) {
                    devices.unwatch(device, key);
                }
            }
            case NETWORK -> PortableNetwork.view(player, level, device, state);
            case REQUEST -> {
                if (key != null) {
                    PortableNetwork.request(player, level, device, state, key, amount);
                }
            }
            case TAKE -> {
                if (key != null) {
                    PortableNetwork.take(player, level, device, key, amount);
                }
            }
            case RETURN -> {
                if (key != null) {
                    PortableNetwork.giveBack(player, level, device, state, key, amount);
                }
            }
            // A slot and a picture are places on a list: one past an int's range is none, not one it wraps round to.
            case DEPOSIT -> PortableNetwork.deposit(player, level, device, state, place(amount));
            case DEPOSIT_ALL -> PortableNetwork.depositAll(player, level, device, state);
            case CRAFT -> {
                if (key != null) {
                    PortableNetwork.craft(player, level, device, state, key, amount);
                }
            }
            case PLAN -> {
                if (key != null) {
                    PortableNetwork.plan(player, level, device, key, amount);
                }
            }
            case GALLERY -> {
                if (shut(held, state)) {
                    PortableGallery.wallpaper(player, device, state);
                } else {
                    PortableGallery.view(player, level, device, state, Text.EMPTY);
                }
            }
            case SEND_PICTURE -> PortableGallery.send(player, level, device, state, place(amount), payload.named());
            case DELETE_PICTURE -> PortableGallery.delete(player, level, device, place(amount));
            case LIKE_PICTURE -> PortableGallery.like(player, level, device, place(amount));
            case CUT_VIDEO -> PortableGallery.cut(player, level, device, state, place(amount), payload.text());
            case MESSENGER -> PortableMessenger.act(player, level, device, held.getHoverName().getString(),
                    payload.named(), payload.text());
            case MAP -> PortableMaps.map(player, level, device);
            case PROSPECT -> PortableMaps.prospect(player, level, device);
            case WALLET, WALLET_CREATE, WALLET_SEND -> PortableWallet.act(player, level, devices, state, joined != null,
                    payload);
            case NOTES -> PortableNotes.view(player, level, device, state, Text.EMPTY);
            // Below zero it is a new note, each numbered on the player's side until the device numbers it.
            case NOTE_SAVE -> PortableNotes.save(player, level, device, state,
                    amount < 0L ? (int) Math.max(Integer.MIN_VALUE, amount) : place(amount), payload.named(),
                    payload.text());
            case NOTE_DELETE -> {
                devices.deleteNote(device, place(amount));
                PortableNotes.view(player, level, device, state, Text.EMPTY);
            }
            case NOTE_OPEN -> devices.openNote(device, place(amount), level.getGameTime());
            case COPY -> PortableNotes.copy(player, level, device, state, payload.text());
            case NOTE_SHARE -> PortableNotes.share(player, level, device, state, place(amount), payload.named());
            case MUSIC -> PortableMusic.view(player, level, device, state, Text.EMPTY);
            case MUSIC_PLAY, MUSIC_PAUSE, MUSIC_NEXT, MUSIC_PREVIOUS -> {
                PortableMusic.act(player, level, device, state, payload.action(), place(amount));
                PortableMusic.view(player, level, device, state, Text.EMPTY);
            }
            case TUNER -> {
                final TunerAction action = TunerAction.byName(payload.named());
                if (action != null && plays(item.model(), state)) {
                    PortableSoundfoundry.act(player, level, device, state, action, payload.text(), amount);
                }
            }
            case SHELF -> AppInstalls.shelf(player, level, device, state, Text.EMPTY);
            case OWN_INSTALL -> AppInstalls.ask(player, level, device, state, payload.named());
            case OWN_OPEN -> AppRuns.open(player, level, device, state, payload.named());
            case OWN_END -> AppRuns.end(device, payload.named());
            case OWN_ALLOW -> {
                final AppPermission permission = AppPermission.byName(payload.text());
                if (permission != null) {
                    AppRuns.answer(player, level, device, payload.named(), permission, amount > 0L);
                }
            }
            case OWN_PICTURE -> AppInstalls.picture(player, device, state, payload.named(), payload.text());
            case FILES -> AppInstalls.files(player, level, device, state, payload.named(), Text.EMPTY);
            case FILES_COPY -> AppInstalls.copy(player, level, device, state, payload.named(), payload.text());
            case FILES_INSTALL -> AppInstalls.fromFiles(player, level, device, state, payload.named());
            case FILES_DELETE -> {
                devices.own(device, own -> own.discard(payload.named()), true);
                AppInstalls.files(player, level, device, state, "", Text.EMPTY);
            }
            case MUSIC_FETCH -> PortableMusic.fetch(player, level, device, state, payload.named());
            case MUSIC_DELETE -> {
                PortableMusic.delete(level, device, state, place(amount));
                PortableMusic.view(player, level, device, state, Text.EMPTY);
            }
            case WEATHER -> PortableWeather.tell(player, level, device, state);
            case SETTINGS -> PortableSystem.tell(player, device, state);
            case SHOWN, LOCK, RAISED, PUT_DOWN, AUTO_LOCK -> {
                held.set(ComputingComponents.PORTABLE_SHOWN.get(), screen(shown(held), item.model(), payload,
                        level.getGameTime()));
                PortableDocking.changed(player, level, device);
            }
            case SET, NOTIFY, SET_LOCK, OPEN_LOCK, FORGOT_LOCK, ERASE, UNINSTALL, ARRANGE, ALARM_SET, ALARM_TURN,
                    ALARM_DELETE, TIMER_START, TIMER_PAUSE, TIMER_CANCEL, STOPWATCH, LAP -> {
                final PortableState after = PortableSystem.act(player, level, held, item.model(), payload);
                PortableDocking.changed(player, level, device);
                tell(player, device, after, mirror);
                return;
            }
        }
        tell(player, device, state, mirror);
    }

    /** Whether the device in {@code held} is locked and asks for a secret before it does anything. */
    public static boolean shut(final ItemStack held, final PortableState state) {
        return shown(held).locked() && state.lock().asks();
    }

    /**
     * The device lying in the world as {@code entity} is gone for good, burned, fallen into the void or despawned:
     * whoever lost it loses what was on it. When somebody still carries that device, what went was a copy of its item,
     * and nothing of the device goes with it.
     */
    public static void lost(final ItemEntity entity) {
        final UUID id = id(entity.getItem());
        if (id != null && entity.level() instanceof ServerLevel level
                && CARRIED.otherCarrier(level.getServer(), id, entity.getItem()) == null) {
            PortableDevices.get(level.getServer()).erase(id);
        }
    }

    /** The server stopped: nobody carries anything in it. */
    static void stopped() {
        CARRIED.clear();
    }

    /**
     * The device {@code device} where {@code player} may use it: in either of their hands, on the screen of the
     * computer they are at, or in the dock they are at; an empty stack anywhere else.
     */
    public static ItemStack held(final ServerPlayer player, final UUID device) {
        for (final InteractionHand hand : InteractionHand.values()) {
            final ItemStack stack = player.getItemInHand(hand);
            if (stack.getItem() instanceof PortableItem && device.equals(id(stack))) {
                return stack;
            }
        }
        final ItemStack mirrored = PortableMirrors.used(player, device);
        // Used where it stands in its dock, it is the dock's.
        return mirrored.isEmpty() ? PortableDocking.used(player, device) : mirrored;
    }

    /*
     * Joins the device to the Wi-Fi it knows of those in reach of its player, through the nearest access point of
     * it, at the older end's speed, as a phone joins the networks it was joined to before; or takes it off every
     * network when it knows none in reach (computers/docs/design/wireless.md). The network it is on, or null.
     */
    @Nullable
    static NetworkUuid join(final ServerLevel level, final ServerPlayer player, final ItemStack stack,
                            final PortableModel model, final UUID id, final long now) {
        // With its Wi-Fi off in its settings, it joins none.
        final boolean on = PortableDevices.get(level.getServer()).of(id, model).settings().on(MobileSetting.WIFI);
        final AccessPointBlockEntity point = on ? PortableWifi.knownInReach(level, player.blockPosition(), stack)
                : null;
        final NetworkUuid network = point == null ? null : point.serving();
        if (point == null || network == null) {
            stack.remove(ComputingComponents.PORTABLE_LINK.get());
            PortableLinks.left(level, id);
            return null;
        }
        final WirelessStandard speed = WirelessStandard.older(model.wifi(), point.standard());
        // The network by the name it was given, as its settings and Messenger say it; by its short id until it has one.
        final String named = NetworkNames.of(level.getServer(), network).orElse(ShortId.of(network.asString()));
        final PortableLink link = new PortableLink(TextBounds.clip(named, PortableLink.MOST_NAME),
                AccessPointBlockEntity.hostname(point.nodeUuid()), speed,
                NetworkWifi.of(level.getServer(), network).name());
        final PortableLink was = stack.get(ComputingComponents.PORTABLE_LINK.get());
        if (!link.equals(was)) {
            stack.set(ComputingComponents.PORTABLE_LINK.get(), link);
            if (was == null) {
                JscEvents.award(player, JscEvents.ACCESS_POINT_JOINED);
            }
        }
        PortableLinks.seen(level, new PortableLinks.Joined(id, model, network,
                new WirelessLink(point.getBlockPos(), point.nodeUuid(), model.wifi(), point.standard()),
                onSince(stack), now, player.getGameProfile().getName(), player.blockPosition(),
                PortableBattery.percent(battery(stack, model), PortableBattery.capacity(model))));
        return network;
    }

    /*
     * Whether {@code stack}, which {@code player} carries, is a copy of the item of the device {@code id}, which
     * another stack in a player's inventory is now. Of two players' the one whose device it is keeps it, whoever
     * carried theirs first, since a copy has neither its items nor its wallet.
     */
    private static boolean isCopy(final ServerPlayer player, final ItemStack stack, final UUID id) {
        final UUID other = CARRIED.otherCarrier(player.server, id, stack);
        if (other == null || other.equals(player.getUUID())) {
            return other != null;
        }
        final PortableState state = PortableDevices.get(player.server).find(id);
        return state == null || !state.belongsTo(player.getUUID());
    }

    /*
     * A device held up but in neither of {@code player}'s hands now (another hotbar slot, the inventory, a logout with
     * it raised) has its screen closed, so it locks after its time and is no longer drawn held up. One on a computer's
     * screen is used from there, wherever it is carried.
     */
    private static void putDownOutOfHand(final ServerPlayer player, final ItemStack stack, final long now) {
        final UUID device = id(stack);
        if (stack != player.getMainHandItem() && stack != player.getOffhandItem()
                && (device == null || !PortableMirrors.uses(player, device))) {
            putDown(stack, now);
        }
    }

    /* A place on a list as the player's game sent it, or -1, which names none, for one past an int's range. */
    private static int place(final long sent) {
        return sent < 0L || sent > Integer.MAX_VALUE ? -1 : (int) sent;
    }

    /* Whether a device has Soundfoundry on it, whichever of its apps that is. */
    private static boolean plays(final PortableModel model, final PortableState state) {
        return state.installed().stream().anyMatch(app -> app.isSoundfoundry(model.system().family()));
    }

    /* The app an action is the work of, or null for the system's own. */
    @Nullable
    private static MobileApp appOf(final PortableActionPayload.Action action) {
        return switch (action) {
            case INSTALL, INSTALL_CANCEL, SEE_ALERTS, UNLOCK, CLEAR_ALERTS -> null;
            case TOGGLE_ALERT, WATCH, UNWATCH -> MobileApp.ALERTS;
            case NETWORK, REQUEST, TAKE, RETURN, DEPOSIT, DEPOSIT_ALL, CRAFT, PLAN -> MobileApp.NETWORK;
            // The camera asks for the gallery too, for its last picture and its room, whether or not the app is there.
            case SEND_PICTURE, DELETE_PICTURE, LIKE_PICTURE, CUT_VIDEO -> MobileApp.GALLERY;
            // Soundfoundry is an app of its own, or a family's music player: its actions ask for either.
            case GALLERY, TUNER -> null;
            // The store is the system's own, and an app made by a player is on the device by its package's name.
            case SHELF, OWN_INSTALL, OWN_OPEN, OWN_END, OWN_ALLOW, OWN_PICTURE -> null;
            case FILES, FILES_COPY, FILES_INSTALL, FILES_DELETE -> MobileApp.FILES;
            case MESSENGER -> MobileApp.MESSENGER;
            case MAP -> MobileApp.MAPS;
            case PROSPECT -> MobileApp.PROSPECTING;
            case WALLET, WALLET_CREATE, WALLET_SEND -> MobileApp.CRYPTO_WALLET;
            case NOTES, NOTE_SAVE, NOTE_DELETE, NOTE_OPEN, COPY, NOTE_SHARE -> MobileApp.NOTES;
            case MUSIC, MUSIC_PLAY, MUSIC_PAUSE, MUSIC_NEXT, MUSIC_PREVIOUS, MUSIC_FETCH, MUSIC_DELETE ->
                    MobileApp.MUSIC;
            case WEATHER -> MobileApp.WEATHER;
            case ALARM_SET, ALARM_TURN, ALARM_DELETE, TIMER_START, TIMER_PAUSE, TIMER_CANCEL, STOPWATCH, LAP ->
                    MobileApp.CLOCK;
            // The system's own Wi-Fi page and settings, which every device has, and its screen and its lock.
            case WIFI, WIFI_JOIN, SHOWN, LOCK, RAISED, PUT_DOWN, AUTO_LOCK, SETTINGS, SET, NOTIFY, SET_LOCK, OPEN_LOCK,
                    FORGOT_LOCK, ERASE, UNINSTALL, ARRANGE -> null;
        };
    }

    /*
     * What its screen shows after what {@code payload} says its user did, at the game time {@code now}: the page and
     * the app it shows, its lock, held up or closed, or its auto-lock time, one its system offers.
     */
    private static PortableShown screen(final PortableShown was, final PortableModel model,
                                        final PortableActionPayload payload, final long now) {
        return switch (payload.action()) {
            case SHOWN -> shownAs(was, payload.named());
            case LOCK -> was.lock();
            case RAISED -> was.heldUp();
            case PUT_DOWN -> was.putDown(now);
            case AUTO_LOCK -> model.system().lockTimes().contains((int) payload.amount())
                    ? was.autoLockAfter((int) payload.amount()) : was;
            default -> was;
        };
    }

    /* Shown at the page named "PAGE" or "PAGE:app"; its lock page locks it, and a name too long is not a page. */
    private static PortableShown shownAs(final PortableShown was, final String named) {
        final int colon = named.indexOf(':');
        final String page = colon < 0 ? named : named.substring(0, colon);
        if (page.isEmpty() || page.length() > MOST_PAGE) {
            return was;
        }
        if ("LOCK".equals(page)) {
            return was.lock();
        }
        final String app = colon < 0 ? "" : named.substring(colon + 1);
        final int slash = app.indexOf('/');
        // An app made by a player is "player/" and its package's name.
        return was.on(page, Optional.ofNullable(MobileApp.byName(slash < 0 ? app : app.substring(0, slash))),
                slash < 0 ? "" : app.substring(slash + 1));
    }

    /* Tells {@code player}'s game what the device keeps, when that is not what it was last told. */
    private static void tell(final ServerPlayer player, final UUID id, final PortableState state,
                             final boolean mirror) {
        final Told now = new Told(state.version(), mirror);
        final Map<UUID, Told> told = TOLD.computeIfAbsent(player, any -> new HashMap<>());
        if (now.equals(told.get(id))) {
            return;
        }
        told.put(id, now);
        final List<PortableViewPayload.Watch> watched = new ArrayList<>();
        for (final Map.Entry<StorageKey, Long> watch : state.watched().entrySet()) {
            watched.add(new PortableViewPayload.Watch(watch.getKey(), watch.getValue()));
        }
        // How it is set up goes first, so an alert that comes in is heard as its settings say.
        PortableSystem.tell(player, id, state);
        PacketDistributor.sendToPlayer(player, new PortableViewPayload(id, state.installed(), state.alerts(), mirror,
                state.alertsOn(), watched, state.room(), state.own().all().stream()
                .map(PortableViewPayload.Own::of).toList()));
    }

    /* What a player's game was told of a device. */
    private record Told(int version, boolean mirror) {
    }
}
