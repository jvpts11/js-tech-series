/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.portable.app;

import dev.jstech.computers.advancement.JscEvents;
import dev.jstech.computers.audio.SongFiles;
import dev.jstech.computers.audio.SoundfoundryServers;
import dev.jstech.computers.blockentity.ServerServices;
import dev.jstech.computers.machine.MirrorService;
import dev.jstech.computers.operation.payload.portable.PortableFilesPayload;
import dev.jstech.computers.operation.payload.portable.PortableFilesPayload.FileRow;
import dev.jstech.computers.operation.payload.portable.PortableAppPicturePayload;
import dev.jstech.computers.operation.payload.portable.PortableShelfPayload;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.KernelDef;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.os.fs.FsPaths;
import dev.jstech.computers.os.fs.SystemLayout;
import dev.jstech.computers.portable.MobileApp;
import dev.jstech.computers.portable.MobileFamily;
import dev.jstech.computers.portable.MobileSetting;
import dev.jstech.computers.portable.PortableDevices;
import dev.jstech.computers.portable.PortableGallery;
import dev.jstech.computers.portable.PortableLinks;
import dev.jstech.computers.portable.PortableState;
import dev.jstech.computers.portable.PortableStore;
import dev.jstech.computers.portable.store.StoreListing;
import dev.jstech.computers.program.Programs;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * How an app made by a player gets on a portable (computers/docs/design/wireless.md): from its store, which its
 * network's Mirror serves; straight from Virtual Studio over the network; and, on Droidix with Unknown apps on, from a
 * package among its files, copied there from a computer. qOS takes one only from its store or from Virtual Studio.
 */
@TextHolder
public final class AppInstalls {

    public static final TextKey INSTALLED = TextKey.of("jsc.phone_app.installed", "%s is installed");
    static final TextKey UPDATED = TextKey.of("jsc.phone_app.updated", "%s is updated to %s");
    static final TextKey GONE = TextKey.of("jsc.phone_app.gone", "It is not in the store any more");
    static final TextKey UNREADABLE = TextKey.of("jsc.phone_app.unreadable", "This file is no app package");
    static final TextKey WRONG_FAMILY = TextKey.of("jsc.phone_app.wrong_family", "%s is made for %s, not for %s");
    static final TextKey WRONG_PROCESSOR = TextKey.of("jsc.phone_app.wrong_processor",
            "%s was not built for this device's processor");
    static final TextKey NO_ROOM = TextKey.of("jsc.phone_app.no_room", "No room on the device for %s");
    static final TextKey TOO_MANY = TextKey.of("jsc.phone_app.too_many", "The device has as many apps as it can");
    static final TextKey OTHER_MAKER = TextKey.of("jsc.phone_app.other_maker",
            "Another app called %s, made by %s, is on the device: uninstall it first");
    static final TextKey UNKNOWN_OFF = TextKey.of("jsc.phone_app.unknown_off",
            "For its safety, this device installs no unknown apps. Developer options have the switch");
    static final TextKey STUDIO_OFF = TextKey.of("jsc.phone_app.studio_off",
            "the device takes no apps from Virtual Studio: its Developer options have the switch");
    static final TextKey COPIED = TextKey.of("jsc.phone_app.copied", "%s is on the device");
    static final TextKey NOT_COPIED = TextKey.of("jsc.phone_app.not_copied", "%s could not be copied");

    /* Where a studio keeps its projects on a computer. */
    private static final String PROJECTS = "progs";
    private static final int MOST_FILES = PortableFilesPayload.MOST_FILES;

    private AppInstalls() {
    }

    /** Sends {@code player} the apps made by players in the store of the device, with what was last done there. */
    public static void shelf(final ServerPlayer player, final ServerLevel level, final UUID device,
                             final PortableState state, final Text note) {
        final Map<MobileApp, Integer> phones = PortableDevices.get(level.getServer()).installs();
        final List<PortableShelfPayload.Own> own = new ArrayList<>();
        final NetworkUuid network = networkOf(level, device);
        for (final MobileApp app : MobileApp.values()) {
            if (StoreListing.of(app) != null) {
                own.add(new PortableShelfPayload.Own(app.serializedName(), state.store().version(app),
                        phones.getOrDefault(app, 0), network != null && suits(level, network, app)));
            }
        }
        PacketDistributor.sendToPlayer(player, new PortableShelfPayload(device, cards(level, device, state), own,
                note));
    }

    /** Asks for the app {@code id} made by a player, which comes from its store as any other does. */
    public static void ask(final ServerPlayer player, final ServerLevel level, final UUID device,
                           final PortableState state, final String id) {
        for (final AppCard card : cards(level, device, state)) {
            if (card.id().equals(id)) {
                PortableStore.askOwn(player, level, device, state, card);
                return;
            }
        }
        shelf(player, level, device, state, GONE.text());
    }

    /* Whether {@code network} has what {@code app} is for: a pool that pays, songs to play, somebody to talk to. */
    private static boolean suits(final ServerLevel level, final NetworkUuid network, final MobileApp app) {
        return switch (app) {
            case CRYPTO_WALLET -> ServerServices.find(level, network, Programs.MINING_POOL) != null
                    || ServerServices.find(level, network, Programs.STAKING_POOL) != null;
            case SOUNDFOUNDRY -> !SoundfoundryServers.of(level, network).isEmpty();
            case MESSENGER -> ServerServices.find(level, network, Programs.MESSENGER_SERVICE) != null;
            default -> false;
        };
    }

    private static List<AppCard> cards(final ServerLevel level, final UUID device, final PortableState state) {
        final NetworkUuid network = networkOf(level, device);
        final List<AppCard> cards = new ArrayList<>();
        if (network != null) {
            cards.addAll(AppShelf.cards(level, network, state.model().system().family()));
            // The apps other mods bring come from the Mirror too, so without one there is nothing to get them from.
            if (MirrorService.servingOn(level, network)) {
                final Map<String, Integer> installs = PortableDevices.get(level.getServer()).installsOfOwn();
                for (final AppPackage app : BroughtPhoneApps.packagesFor(state.model())) {
                    cards.add(AppCard.of(app, app.chars(), installs.getOrDefault(app.id(), 0)));
                }
            }
        }
        return cards;
    }

    /** Installs the app {@code id} from the store, or its newer version over the one on the device. */
    public static void fromStore(final ServerPlayer player, final ServerLevel level, final UUID device,
                                 final PortableState state, final String id) {
        final NetworkUuid network = networkOf(level, device);
        final Optional<AppPackage> found = network == null ? Optional.empty()
                : BroughtPhoneApps.of(id).isEmpty() ? AppShelf.find(level, network, id)
                : MirrorService.servingOn(level, network) ? BroughtPhoneApps.packageFor(id, state.model())
                : Optional.empty();
        final Text said = found.map(app -> put(level, device, state, app)).orElse(GONE.text());
        if (found.isPresent() && isOn(state, found.get())) {
            JscEvents.award(player, JscEvents.PLAYER_APP_INSTALLED);
        }
        shelf(player, level, device, state, said);
    }

    /**
     * Installs {@code app} straight from Virtual Studio on a computer of its network; why it was not, or empty when it
     * was. A Droidix device takes one only while its Developer options let it.
     */
    public static Text fromStudio(final ServerLevel level, final UUID device, final PortableState state,
                                  final AppPackage app) {
        // A system with no such switch takes them as they come; Droidix wants its Developer options on too.
        final boolean lets = !MobileSetting.FROM_STUDIO.on(state.model())
                || state.settings().on(MobileSetting.FROM_STUDIO)
                && (state.model().system().family() != MobileFamily.DROIDIX
                || state.settings().on(MobileSetting.DEVELOPER));
        if (!lets) {
            return STUDIO_OFF.text();
        }
        final Text said = put(level, device, state, app);
        return isOn(state, app) ? Text.EMPTY : said;
    }

    /** Sends {@code player} the picture {@code file} the app {@code id} on the device brought, empty for none. */
    public static void picture(final ServerPlayer player, final UUID device, final PortableState state,
                               final String id, final String file) {
        final OwnApp app = state.own().find(id);
        PacketDistributor.sendToPlayer(player, new PortableAppPicturePayload(device, id, file, app == null ? ""
                : app.installed().pictures().getOrDefault(file, "")));
    }

    /** Sends {@code player} the packages on the device, its network's computers, and those on the one looked at. */
    public static void files(final ServerPlayer player, final ServerLevel level, final UUID device,
                             final PortableState state, final String looked, final Text note) {
        final List<FileRow> downloads = new ArrayList<>();
        state.own().downloads().forEach((name, text) -> downloads.add(new FileRow(name, text.length())));
        final List<FileRow> found = new ArrayList<>();
        final IOsHost computer = computer(level, device, looked);
        if (computer != null) {
            for (final String path : packagesOn(level, computer)) {
                SongFiles.content(level, computer, path).ifPresent(text -> found.add(new FileRow(path,
                        text.length())));
            }
        }
        PacketDistributor.sendToPlayer(player, new PortableFilesPayload(device, downloads,
                PortableGallery.targets(level, device), computer == null ? "" : looked, found, note));
    }

    /** Copies the package at {@code path} of the computer of node {@code node} onto the device. */
    public static void copy(final ServerPlayer player, final ServerLevel level, final UUID device,
                            final PortableState state, final String node, final String path) {
        final IOsHost computer = computer(level, device, node);
        final String name = FsPaths.fileName(path);
        final Optional<String> text = computer == null || !packagesOn(level, computer).contains(path)
                ? Optional.empty() : SongFiles.content(level, computer, path);
        final boolean copied = text.isPresent() && text.get().length() <= AppPackage.MOST_CHARS
                && state.free() >= OwnApps.weightOf(state.model(), text.get().length())
                && PortableDevices.get(level.getServer()).own(device, own -> own.download(name, text.get()), true);
        files(player, level, device, state, node, (copied ? COPIED : NOT_COPIED).with(name));
    }

    /** Installs the package {@code name} among the files of the device, when it lets one be. */
    public static void fromFiles(final ServerPlayer player, final ServerLevel level, final UUID device,
                                 final PortableState state, final String name) {
        final Text said;
        if (!state.settings().on(MobileSetting.DEVELOPER) || !state.settings().on(MobileSetting.UNKNOWN_APPS)) {
            said = UNKNOWN_OFF.text();
        } else {
            said = AppPackage.read(state.own().downloads().get(name)).map(app -> put(level, device, state, app))
                    .orElse(UNREADABLE.text());
        }
        files(player, level, device, state, "", said);
    }

    /* Whether what the device has on it is {@code app} itself, as it is once that was installed. */
    private static boolean isOn(final PortableState state, final AppPackage app) {
        final OwnApp own = state.own().find(app.id());
        return own != null && own.installed().equals(app);
    }

    /* Puts the app on the device, or over an older one, and says how it went. */
    private static Text put(final ServerLevel level, final UUID device, final PortableState state,
                            final AppPackage app) {
        final MobileFamily family = state.model().system().family();
        final String title = app.facts().title();
        if (app.family() != family) {
            return WRONG_FAMILY.with(title, app.family().word().text(), family.word().text());
        }
        if (app.brought().isEmpty() && app.buildFor(state.model().isa()).isEmpty()) {
            return WRONG_PROCESSOR.with(title);
        }
        final OwnApp older = state.own().find(app.id());
        if (older != null && !older.takes(app)) {
            return OTHER_MAKER.with(title, older.facts().maker());
        }
        final long more = OwnApps.weightOf(state.model(), app.chars())
                - (older == null ? 0L : OwnApps.weightOf(state.model(), older.installed().chars()));
        if (more > state.free()) {
            return NO_ROOM.with(title);
        }
        if (!PortableDevices.get(level.getServer()).own(device, own -> own.install(app), true)) {
            return TOO_MANY.text();
        }
        // The version that ran before ends: the next time it is opened, it is this one.
        AppRuns.end(device, app.id());
        return older == null ? INSTALLED.with(title) : UPDATED.with(title, app.facts().version());
    }

    /* The app packages in the folders a player keeps files in on {@code computer}, and in its projects. */
    private static List<String> packagesOn(final ServerLevel level, final IOsHost computer) {
        final OsDef os = computer.installedOs();
        final KernelDef kernel = os == null ? null : OsRegistry.kernelOf(os);
        final Set<String> out = new LinkedHashSet<>();
        for (final String folder : List.of(SystemLayout.downloadsDirFor(os, kernel),
                SystemLayout.desktopDirFor(os, kernel), SystemLayout.documentsDirFor(os, kernel), PROJECTS)) {
            for (final String path : SongFiles.under(level, computer, folder, type -> type == FileType.APK)) {
                if (out.size() < MOST_FILES && path.length() <= PortableFilesPayload.MOST_PATH) {
                    out.add(path);
                }
            }
        }
        return List.copyOf(out);
    }

    @Nullable
    private static IOsHost computer(final ServerLevel level, final UUID device, final String node) {
        final PortableGallery.Named named = node.isEmpty() ? null : PortableGallery.computerNamed(level, device, node);
        return named == null ? null : named.computer();
    }

    @Nullable
    private static NetworkUuid networkOf(final ServerLevel level, final UUID device) {
        final PortableLinks.Joined joined = PortableLinks.of(level, device);
        return joined == null ? null : joined.network();
    }
}
