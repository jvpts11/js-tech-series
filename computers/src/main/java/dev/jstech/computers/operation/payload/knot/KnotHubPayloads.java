/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.knot;

import dev.jstech.computers.client.os.KnotHubPage;
import dev.jstech.computers.host.Hosts;
import dev.jstech.computers.knot.KnotHistory;
import dev.jstech.computers.knot.KnotHub;
import dev.jstech.computers.knot.KnotPath;
import dev.jstech.computers.knot.KnotService;
import dev.jstech.computers.machine.MirrorService;
import dev.jstech.computers.messenger.MessengerAccount;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.operation.payload.social.MessengerPlace;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.fs.Archive;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.os.fs.StoredFile;
import dev.jstech.computers.sigma.pack.Manifest;
import dev.jstech.computers.sigma.pack.Packed;
import dev.jstech.computers.souk.SoukFiles;
import dev.jstech.computers.wan.FederatedSends;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.jetbrains.annotations.Nullable;

/**
 * The server's side of KnotHub's pages (computers/docs/design/programs.md): what a page asks goes to the hub the
 * browser reached, by the same way its HTTP went, and is done there for whoever sits at the computer; the answer is
 * the page after it.
 */
@TextHolder
public final class KnotHubPayloads {

    public static final TextKey SENDS_NOT = TextKey.of("jsc.knothub.no.sends_not",
            "That network lets yours look at its KnotHub, not write in it");
    public static final TextKey BAD_NAME = TextKey.of("jsc.knothub.no.bad_name",
            "A name has letters, digits, dots, dashes and underscores, and no spaces");
    public static final TextKey TAKEN = TextKey.of("jsc.knothub.no.taken", "There is one called that already");
    public static final TextKey NO_SUCH = TextKey.of("jsc.knothub.no.no_such", "That is not here any more");
    public static final TextKey NOT_YOURS = TextKey.of("jsc.knothub.no.not_yours", "That is not yours to change");
    public static final TextKey NO_FORKS = TextKey.of("jsc.knothub.no.no_forks", "Its owner takes no forks of it");
    public static final TextKey NOTHING = TextKey.of("jsc.knothub.no.nothing", "There is nothing in it");
    public static final TextKey UNSETTLED = TextKey.of("jsc.knothub.no.unsettled",
            "Both sides changed the same lines: merge it on a computer, settle them there and push");
    public static final TextKey MADE = TextKey.of("jsc.knothub.done.made", "%s is ready");
    public static final TextKey RELEASED = TextKey.of("jsc.knothub.done.released", "%s is out");
    public static final TextKey ON_THE_MIRROR = TextKey.of("jsc.knothub.done.on_the_mirror",
            "%s is out, and the Mirror has it: any computer installs %s with its package manager");
    public static final TextKey NOT_ON_THE_MIRROR = TextKey.of("jsc.knothub.done.not_on_the_mirror",
            "%s is out, but not on the Mirror: %s");
    public static final TextKey NO_PACKAGE = TextKey.of("jsc.knothub.done.no_package",
            "no package.cpk says what is in it");
    public static final TextKey MISSING_FILE = TextKey.of("jsc.knothub.done.missing_file",
            "its package.cpk names %s, which is not here");
    public static final TextKey NO_MIRROR = TextKey.of("jsc.knothub.done.no_mirror",
            "no Mirror of this network takes what you publish");
    public static final TextKey MERGED = TextKey.of("jsc.knothub.done.merged", "%s is in");
    public static final TextKey SAVED = TextKey.of("jsc.knothub.done.saved", "Saved");
    public static final TextKey DOWNLOADED = TextKey.of("jsc.knothub.done.downloaded", "Downloaded to %s");
    public static final TextKey NOT_DOWNLOADED = TextKey.of("jsc.knothub.no.downloaded",
            "This computer has no room for it");

    private KnotHubPayloads() {
    }

    /** Registers what KnotHub's pages say. */
    public static void register(final PayloadRegistrar registrar) {
        ComputerAccess.accept(registrar, KnotHubPayload.Ask.TYPE, KnotHubPayload.Ask.STREAM_CODEC,
                ComputerAccess.machine(KnotHubPayload.Ask::host), KnotHubPayloads::handle);
        registrar.playToClient(KnotHubPayload.View.TYPE, KnotHubPayload.View.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread((payload, player) -> KnotHubPage.accept(payload)));
    }

    private static void handle(final KnotHubPayload.Ask ask, final ServerPlayer player, final ServerLevel level) {
        final KnotHubPayload.View view = answer(ask, player.getGameProfile().getName(), level);
        if (view != null) {
            PacketDistributor.sendToPlayer(player, view);
        }
    }

    /** Does what {@code ask} asks for {@code me}, and the page after it; null when the computer asking is gone. */
    @Nullable
    public static KnotHubPayload.View answer(final KnotHubPayload.Ask ask, final String me, final ServerLevel level) {
        if (!(Hosts.at(level, ask.host()) instanceof IOsHost machine)) {
            return null;
        }
        final KnotService.Site site = KnotService.reached(level, machine, ask.urlHost(), ask.port()).orElse(null);
        final KnotService.Rights rights = site == null ? new KnotService.Rights(false, false)
                : KnotService.rights(level, machine.networkUuid(), site.network());
        if (site == null || !rights.see()) {
            return new KnotHubPayload.View(ask.host(), ask.urlHost(), ask.target(), "", me, Text.EMPTY, "", false,
                    KnotHubPayload.Page.EMPTY);
        }
        final KnotPath path = KnotPath.of(ask.target());
        final Asked asked = new Asked(level, machine, site, path, me, ask.words(), level.getDayTime());
        final Done done = ask.action() == KnotHubPayload.Action.VIEW ? Done.QUIETLY
                : ask.action() != KnotHubPayload.Action.DOWNLOAD && !rights.send() ? new Done(SENDS_NOT.text(), "")
                : act(ask.action(), asked);
        final String target = done.go().isEmpty() ? ask.target() : done.go();
        final MessengerPlace people = MessengerPlace.on(level, site.network());
        final KnotHubPayload.Page page = new KnotHubPages(site.hub(), me, name -> mail(people, name),
                level.getDayTime()).of(KnotPath.of(target), KnotHubPages.written(ask.urlHost(), ask.port()));
        return new KnotHubPayload.View(ask.host(), ask.urlHost(), target,
                FederatedSends.nameOf(level, site.network()), me, done.note(), done.go(), page != null,
                page == null ? KnotHubPayload.Page.EMPTY : page);
    }

    /** What came of something asked: what to say, and the page to go to, or empty for the same one. */
    private record Done(Text note, String go) {

        static final Done QUIETLY = new Done(Text.EMPTY, "");
    }

    /** Something asked of a hub: by whom, from which computer, on which page and with which words. */
    private record Asked(ServerLevel level, IOsHost machine, KnotService.Site site, KnotPath path, String me,
                         List<String> words, long at) {

        KnotHub hub() {
            return this.site.hub();
        }

        String word(final int which) {
            return which < this.words.size() ? this.words.get(which).strip() : "";
        }

        boolean yes(final int which) {
            return "1".equals(this.word(which));
        }

        int number() {
            final String typed = this.word(0);
            return !typed.isEmpty() && typed.length() < 9 && typed.chars().allMatch(Character::isDigit)
                    ? Integer.parseInt(typed) : this.path.number();
        }

        @Nullable
        KnotHub.Repo repo() {
            final KnotHub.Repo repo = this.hub().repo(this.path.owner(), this.path.repo());
            return repo == null || !KnotHub.reads(repo, this.me) ? null : repo;
        }
    }

    private static Done act(final KnotHubPayload.Action action, final Asked c) {
        final Done done = switch (action) {
            case CREATE -> {
                final KnotHub.Did did = c.hub().create(c.me(), c.word(0), new KnotHub.Start(c.word(1), c.yes(2),
                        c.yes(3), c.yes(4), c.yes(5)), c.at());
                yield after(did, MADE.with(c.word(0)), did.ok() ? "/" + did.repo().path() : "");
            }
            case ABOUT -> {
                c.hub().about(c.me(), c.word(0), c.at());
                yield new Done(SAVED.text(), "");
            }
            default -> {
                final KnotHub.Repo repo = c.repo();
                yield repo == null ? new Done(NO_SUCH.text(), "") : inside(action, c, repo);
            }
        };
        c.site().changed();
        return done;
    }

    private static Done inside(final KnotHubPayload.Action action, final Asked c, final KnotHub.Repo repo) {
        final KnotHub hub = c.hub();
        final String home = "/" + repo.path();
        return switch (action) {
            case STAR -> {
                hub.star(repo, c.me());
                yield Done.QUIETLY;
            }
            case FORK -> {
                final KnotHub.Did did = hub.fork(repo, c.me(), c.at());
                yield after(did, MADE.with(c.me() + "/" + repo.name()), did.ok() ? "/" + did.repo().path() : "");
            }
            case ISSUE -> {
                final KnotHub.Did did = hub.issue(repo, c.me(), c.word(0), c.word(1), c.at());
                yield after(did, Text.EMPTY, home + "/issues/" + did.number());
            }
            case ASK -> {
                final KnotHub.Repo from = hub.repo(c.word(1));
                final KnotHub.Did did = from == null || !KnotHub.reads(from, c.me()) ? null
                        : hub.ask(repo, c.me(), c.word(0), from, c.word(2), c.word(3), c.at());
                yield did == null ? new Done(NO_SUCH.text(), "")
                        : after(did, Text.EMPTY, home + "/merges/" + did.number());
            }
            case SAY -> after(hub.say(repo, c.number(), c.me(), c.word(1), c.at()), Text.EMPTY, "");
            case CLOSE -> after(hub.close(repo, c.number(), c.me(), false), Text.EMPTY, "");
            case REOPEN -> after(hub.close(repo, c.number(), c.me(), true), Text.EMPTY, "");
            case BRING -> after(hub.bring(repo, c.number(), c.me(), c.at()), MERGED.with(repo.asks().stream()
                    .filter(one -> one.number() == c.number()).map(KnotHub.Ask::branch).findFirst().orElse("")), "");
            case RELEASE -> release(c, repo);
            case SET -> after(hub.set(repo, c.me(), c.word(0), List.of(c.word(1).split("[ ,]+")), c.yes(2), c.yes(3),
                    c.yes(4)), SAVED.text(), "");
            case LET -> after(hub.lets(repo, c.me(), c.word(0), c.yes(1)), SAVED.text(), "");
            case DROP -> after(hub.drop(repo, c.me()), Text.EMPTY, "/" + repo.owner());
            case DOWNLOAD -> download(c, repo);
            case VIEW, CREATE, ABOUT -> Done.QUIETLY;
        };
    }

    private static Done after(final KnotHub.Did did, final Text well, final String go) {
        if (did.ok()) {
            return new Done(well, go);
        }
        return new Done(switch (did.refusal()) {
            case BAD_NAME -> BAD_NAME.text();
            case TAKEN -> TAKEN.text();
            case NO_SUCH -> NO_SUCH.text();
            case NOT_YOURS -> NOT_YOURS.text();
            case NO_FORKS -> NO_FORKS.text();
            case NOTHING -> NOTHING.text();
            case UNSETTLED -> UNSETTLED.text();
        }, "");
    }

    /*
     * A version given out. One that is to go to the Mirror is the package its package.cpk describes, made from the
     * files of the same commit, so what somebody installs is what the release says.
     */
    private static Done release(final Asked c, final KnotHub.Repo repo) {
        final String tag = c.word(0);
        final KnotHub.Did did = c.hub().release(repo, c.me(), tag, c.word(1),
                c.word(2).isEmpty() ? repo.first() : c.word(2), c.at());
        final Done plain = after(did, RELEASED.with(tag), "");
        if (!did.ok() || !c.yes(3)) {
            return plain;
        }
        final KnotHistory history = new KnotHistory(repo.shelf());
        final String commit = repo.releases().getFirst().commit();
        final String described = history.text(commit, Manifest.FILE);
        if (described == null) {
            return new Done(NOT_ON_THE_MIRROR.with(tag, NO_PACKAGE), "");
        }
        final Manifest manifest = Manifest.read(described);
        final Map<String, String> files = new LinkedHashMap<>();
        for (final String named : manifest.files()) {
            final String text = history.text(commit, named);
            if (text == null) {
                return new Done(NOT_ON_THE_MIRROR.with(tag, MISSING_FILE.with(named)), "");
            }
            files.put(named, text);
        }
        final Packed packed = new Packed(manifest, files);
        final List<Text> wrong = packed.problemTexts();
        if (!wrong.isEmpty()) {
            return new Done(NOT_ON_THE_MIRROR.with(tag, wrong.getFirst()), "");
        }
        if (!MirrorService.keeps(c.level(), c.site().network(), packed)) {
            return new Done(NOT_ON_THE_MIRROR.with(tag, NO_MIRROR), "");
        }
        c.hub().mirrored(repo, tag);
        return new Done(ON_THE_MIRROR.with(tag, manifest.name()), "");
    }

    /* A branch as it stands, packed into one archive in the computer's own downloads. */
    private static Done download(final Asked c, final KnotHub.Repo repo) {
        final KnotHistory history = new KnotHistory(repo.shelf());
        final String at = repo.at(c.word(0).isEmpty() ? repo.first() : c.word(0));
        final List<StoredFile> files = new ArrayList<>();
        history.files(at).keySet().forEach(path -> files.add(new StoredFile(path,
                Optional.ofNullable(FileType.ofPath(path)).orElse(FileType.TXT), history.text(at, path))));
        if (files.isEmpty()) {
            return new Done(NOTHING.text(), "");
        }
        final String packed;
        try {
            packed = Archive.pack(files);
        } catch (final Archive.Refused refused) {
            return new Done(refused.text(), "");
        }
        final String written = c.machine().services() == null ? "" : SoukFiles.save(c.machine(),
                c.machine().services().files(), repo.name() + "." + Archive.EXTENSION, packed);
        return new Done(written.isEmpty() ? NOT_DOWNLOADED.text() : DOWNLOADED.with(written), "");
    }

    private static String mail(@Nullable final MessengerPlace people, final String name) {
        final MessengerAccount account = people == null ? null : people.book().openTo(name);
        return account == null ? "" : account.address() + "@" + people.domain();
    }
}
