/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.machine;

import dev.jstech.computers.mirror.MirrorDisk;
import dev.jstech.computers.mirror.MirrorRepository;
import dev.jstech.computers.mirror.MirrorServers;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.harbor.HarborImages;
import dev.jstech.computers.os.harbor.HarborSaid;
import dev.jstech.computers.os.harbor.Harborfile;
import dev.jstech.computers.os.harbor.OwnImage;
import dev.jstech.computers.program.cli.ICliComputer;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * The images a player builds for Harborer (computers/docs/design/virtual-machines.md): built from the Harborfile of a
 * folder into {@code /var/lib/harborer} on the machine, pushed to a player's repository of the network's Mirror, and
 * pulled from it onto any other machine. An image is its files and a manifest beside them.
 */
@TextHolder
public final class HarborStore {

    /** Where the engine keeps its images and its containers. */
    public static final String ROOT = "/var/lib/harborer";
    private static final String IMAGES = ROOT + "/images";
    private static final String CONTAINERS = ROOT + "/containers";
    /* The folder of an image's or a container's own files, beside its manifest, and that of a repository's images. */
    private static final String FILES = "rootfs";
    private static final String REPOSITORY = "images";
    /* What an image may start from that is nobody's image: Σ#'s runtime, which every machine runs programs with. */
    private static final List<String> BASES = List.of("sigma", "scratch");
    /* How deep a folder copied whole is walked, which no player's project comes near. */
    private static final int DEEPEST = 8;

    private static final TextKey NO_HARBORFILE = TextKey.of("jsc.harbor.store.no_harborfile",
            "failed to read Harborfile: there is none in the folder being built");
    private static final TextKey BAD_REF = TextKey.of("jsc.harbor.store.bad_ref",
            "invalid reference \"%s\": name an image as name:tag, shop:1.0");
    private static final TextKey REGISTRYS = TextKey.of("jsc.harbor.store.registrys",
            "%s is an image of the network registry: give yours another name");
    private static final TextKey NO_BASE = TextKey.of("jsc.harbor.store.no_base",
            "%s: no such image to start from: use FROM sigma, or an image on this machine");
    private static final TextKey NOT_FOUND = TextKey.of("jsc.harbor.store.not_found",
            "COPY failed: %s is not in the build's folder");
    private static final TextKey NO_PROGRAM = TextKey.of("jsc.harbor.store.no_program",
            "CMD names %s, which no COPY brought into the image");
    private static final TextKey NO_ROOM = TextKey.of("jsc.harbor.store.no_room",
            "no space left on the disk for %s");
    private static final TextKey STEP = TextKey.of("jsc.harbor.store.step", "[%s/%s] %s");
    private static final TextKey BUILT = TextKey.of("jsc.harbor.store.built", "Successfully built %s");
    private static final TextKey TAGGED = TextKey.of("jsc.harbor.store.tagged", "Successfully tagged %s");
    private static final TextKey NO_IMAGE = TextKey.of("jsc.harbor.store.no_image", "No such image: %s");
    private static final TextKey PUSHED = TextKey.of("jsc.harbor.store.pushed", "%s: pushed to %s");
    private static final TextKey PULLING = TextKey.of("jsc.harbor.store.pulling", "%s: pulling from %s");
    private static final TextKey PULLED = TextKey.of("jsc.harbor.store.pulled", "%s: pull complete");
    private static final TextKey NOT_SERVED = TextKey.of("jsc.harbor.store.not_served",
            "Unable to find image '%s' on this machine, on the network registry or on its Mirror");
    private static final TextKey UNTAGGED = TextKey.of("jsc.harbor.store.untagged", "Untagged: %s");

    private HarborStore() {
    }

    /** The images of a player's own on the machine, by name and tag, in the order its folders list them. */
    public static List<OwnImage> images(final IOsHost machine) {
        return onFiles(machine, List.of(), files -> imagesIn(files, IMAGES));
    }

    /** The image of a player's own the machine has that {@code ref} names; none when it has none. */
    public static Optional<OwnImage> find(final IOsHost machine, final String ref) {
        return OwnImage.ref(ref).flatMap(named -> onFiles(machine, Optional.empty(),
                files -> manifestIn(files, folderOf(IMAGES, named))));
    }

    /** The images on the players' repositories of {@code network}'s Mirror Servers, by name and tag. */
    public static Map<String, OwnImage> served(final ServerLevel level, @Nullable final NetworkUuid network) {
        final Map<String, OwnImage> out = new LinkedHashMap<>();
        for (final MirrorServers.Served served : MirrorServers.on(level, network)) {
            served.onIt(level, shell -> {
                final FileService files = filesOf(served.os());
                for (final MirrorRepository player : files == null ? List.<MirrorRepository>of()
                        : MirrorDisk.players(shell)) {
                    imagesIn(files, MirrorDisk.folder(shell, player) + "/" + REPOSITORY).forEach(image ->
                            out.putIfAbsent(image.ref(), image));
                }
                return true;
            });
        }
        return out;
    }

    /**
     * Builds the image {@code ref} from the Harborfile in {@code folder}, step by step as its lines say, written over
     * the one the machine had of that name and tag.
     */
    public static HarborSaid build(final IOsHost machine, final String folder, final String ref, final String author,
                                   final long day) {
        final Optional<OwnImage.Ref> named = OwnImage.ref(ref);
        if (named.isEmpty()) {
            return HarborSaid.no(BAD_REF.with(ref));
        }
        if (HarborImages.ALL.stream().anyMatch(image -> image.name().equals(named.get().name()))) {
            return HarborSaid.no(REGISTRYS.with(named.get().name()));
        }
        return onFiles(machine, HarborSaid.no(NO_IMAGE.with(ref)), files -> {
            final ICliComputer.FsResult text = files.readFile(folder + "/" + Harborfile.NAME);
            if (!text.ok()) {
                return HarborSaid.no(NO_HARBORFILE.text());
            }
            final Harborfile.Read read = Harborfile.read(text.message().english());
            return read.file() == null ? HarborSaid.no(read.wrong())
                    : build(files, folder, named.get(), read.file(), author, day);
        });
    }

    /** Takes the image {@code ref} off the machine; the containers made of it keep what they have. */
    public static HarborSaid remove(final IOsHost machine, final String ref) {
        return onFiles(machine, HarborSaid.no(NO_IMAGE.with(ref)), files -> {
            final Optional<OwnImage> image = OwnImage.ref(ref).flatMap(named ->
                    manifestIn(files, folderOf(IMAGES, named)));
            if (image.isEmpty()) {
                return HarborSaid.no(NO_IMAGE.with(ref));
            }
            delete(files, folderOf(IMAGES, new OwnImage.Ref(image.get().name(), image.get().tag())));
            files.removeDir(IMAGES + "/" + image.get().name());
            return HarborSaid.yes(List.of(UNTAGGED.with(image.get().ref())));
        });
    }

    /** Puts the image {@code ref} in the first player's repository of the network's Mirror that admits its author. */
    public static HarborSaid push(final IOsHost machine, final ServerLevel level, @Nullable final NetworkUuid network,
                                  final String ref) {
        final Whole whole = OwnImage.ref(ref).map(named -> onFiles(machine, (Whole) null,
                files -> wholeIn(files, folderOf(IMAGES, named)))).orElse(null);
        if (whole == null) {
            return HarborSaid.no(NO_IMAGE.with(ref));
        }
        for (final MirrorServers.Served served : MirrorServers.on(level, network)) {
            final Optional<Text> pushed = served.onIt(level, shell -> {
                final FileService files = filesOf(served.os());
                for (final MirrorRepository player : files == null ? List.<MirrorRepository>of()
                        : MirrorDisk.players(shell)) {
                    if (MirrorDisk.release(shell, player).admits(whole.image().author())
                            && write(files, folderOf(MirrorDisk.folder(shell, player) + "/" + REPOSITORY,
                            new OwnImage.Ref(whole.image().name(), whole.image().tag())), whole)) {
                        return Optional.of(PUSHED.with(whole.image().ref(), served.hostname() + player.path()));
                    }
                }
                return Optional.empty();
            });
            if (pushed.isPresent()) {
                return HarborSaid.yes(List.of(pushed.get()));
            }
        }
        return HarborSaid.no(MirrorService.NO_REPOSITORY.with(whole.image().author()));
    }

    /** Brings the image {@code ref} from the network's Mirror onto the machine. */
    public static HarborSaid pull(final IOsHost machine, final ServerLevel level, @Nullable final NetworkUuid network,
                                  final String ref) {
        final Optional<OwnImage.Ref> named = OwnImage.ref(ref);
        for (final MirrorServers.Served served : named.isEmpty() ? List.<MirrorServers.Served>of()
                : MirrorServers.on(level, network)) {
            final Optional<Whole> whole = served.onIt(level, shell -> {
                final FileService files = filesOf(served.os());
                for (final MirrorRepository player : files == null ? List.<MirrorRepository>of()
                        : MirrorDisk.players(shell)) {
                    final Whole found = wholeIn(files, folderOf(MirrorDisk.folder(shell, player) + "/" + REPOSITORY,
                            named.get()));
                    if (found != null) {
                        return Optional.of(found);
                    }
                }
                return Optional.empty();
            });
            if (whole.isPresent()) {
                return onFiles(machine, false, files -> write(files, folderOf(IMAGES, named.get()), whole.get()))
                        ? HarborSaid.yes(List.of(PULLING.with(named.get().whole(), served.hostname()),
                                PULLED.with(named.get().whole()))) : HarborSaid.no(NO_ROOM.with(named.get().whole()));
            }
        }
        return HarborSaid.no(NOT_SERVED.with(ref));
    }

    /**
     * Has the image {@code ref} on the machine: nothing to do for one it has or one of the network registry, pulled
     * from the Mirror otherwise, with what that said.
     */
    public static HarborSaid ensure(final IOsHost machine, final ServerLevel level,
                                    @Nullable final NetworkUuid network, final String ref) {
        return HarborImages.find(ref).isPresent() || find(machine, ref).isPresent() ? HarborSaid.yes(List.of())
                : pull(machine, level, network, ref);
    }

    /** Gives the container numbered {@code id} files of its own, those of {@code image}; false with no room. */
    static boolean lay(final IOsHost machine, final OwnImage image, final String id) {
        return onFiles(machine, false, files -> {
            final Whole whole = wholeIn(files, folderOf(IMAGES, new OwnImage.Ref(image.name(), image.tag())));
            return whole != null && write(files, CONTAINERS + "/" + id, whole);
        });
    }

    /** What the container numbered {@code id} was made of, by the manifest beside its files. */
    static Optional<OwnImage> ofContainer(final IOsHost machine, final String id) {
        return onFiles(machine, Optional.empty(), files -> manifestIn(files, CONTAINERS + "/" + id));
    }

    /** The folder that is the whole disk of the container numbered {@code id}. */
    static String rootOf(final String id) {
        return CONTAINERS + "/" + id + "/" + FILES;
    }

    /** The file the lines a container wrote are kept in once it stopped. */
    static String logOf(final String id) {
        return CONTAINERS + "/" + id + "/log.txt";
    }

    /** Takes away the files of the container numbered {@code id}, with what it wrote. */
    static void discard(final IOsHost machine, final String id) {
        onFiles(machine, false, files -> {
            delete(files, CONTAINERS + "/" + id);
            return true;
        });
    }

    /** Does {@code work} with the machine's files, run as that machine; {@code none} for one with no files. */
    static <T> T onFiles(final IOsHost machine, final T none, final Function<FileService, T> work) {
        return machine.asItself(() -> {
            final FileService files = filesOf(machine);
            return files == null ? none : work.apply(files);
        });
    }

    private static HarborSaid build(final FileService files, final String folder, final OwnImage.Ref named,
                                    final Harborfile file, final String author, final long day) {
        final Map<String, String> brought = new LinkedHashMap<>();
        final String base = file.from().toLowerCase(Locale.ROOT);
        if (!BASES.contains(base.contains(":") ? base.substring(0, base.indexOf(':')) : base)) {
            final Whole under = OwnImage.ref(file.from()).map(ref -> wholeIn(files, folderOf(IMAGES, ref)))
                    .orElse(null);
            if (under == null) {
                return HarborSaid.no(NO_BASE.with(file.from()));
            }
            brought.putAll(under.files());
        }
        for (final Harborfile.Copy copy : file.copies()) {
            if (!bring(files, folder, copy, brought)) {
                return HarborSaid.no(NOT_FOUND.with(copy.source()));
            }
        }
        final String program = Harborfile.inside(file.workdir(), file.command().getFirst());
        if (!brought.containsKey(program)) {
            return HarborSaid.no(NO_PROGRAM.with(file.command().getFirst()));
        }
        long bytes = 0;
        for (final String text : brought.values()) {
            bytes += FileService.bytesOf(text);
        }
        final OwnImage image = new OwnImage(named.name(), named.tag(), author, day, file.workdir(), file.expose(),
                file.command(), List.copyOf(brought.keySet()), bytes);
        if (!write(files, folderOf(IMAGES, named), new Whole(image, brought))) {
            return HarborSaid.no(NO_ROOM.with(named.whole()));
        }
        final List<Text> said = new ArrayList<>();
        for (int i = 0; i < file.steps().size(); i++) {
            said.add(STEP.with(i + 1, file.steps().size(), file.steps().get(i)));
        }
        said.add(BUILT.with(image.id()));
        said.add(TAGGED.with(image.ref()));
        return HarborSaid.yes(said);
    }

    /* Reads what one COPY brings from the build's folder, a file or every file of a folder; false when it is not. */
    private static boolean bring(final FileService files, final String folder, final Harborfile.Copy copy,
                                 final Map<String, String> into) {
        // Nothing from above the folder being built comes in, as a build's context ends at its folder.
        final String source = Harborfile.inside("", copy.source());
        final String from = source.isEmpty() ? folder : folder + "/" + source;
        if (files.folderExists(from)) {
            return walk(files, from, copy.target(), into, 0);
        }
        final ICliComputer.FsResult read = files.readFile(from);
        if (read.ok()) {
            into.put(copy.into() ? Harborfile.inside(copy.target(), source.substring(source.lastIndexOf('/') + 1))
                    : copy.target(), read.message().english());
        }
        return read.ok();
    }

    private static boolean walk(final FileService files, final String from, final String target,
                                final Map<String, String> into, final int depth) {
        boolean any = false;
        for (final String name : files.list(from)) {
            if (name.endsWith("/")) {
                final String inner = name.substring(0, name.length() - 1);
                any |= depth < DEEPEST && walk(files, from + "/" + inner, Harborfile.inside(target, inner), into,
                        depth + 1);
            } else if (!name.equals(Harborfile.NAME)) {
                final ICliComputer.FsResult read = files.readFile(from + "/" + name);
                if (read.ok()) {
                    into.put(Harborfile.inside(target, name), read.message().english());
                    any = true;
                }
            }
        }
        return any;
    }

    private static List<OwnImage> imagesIn(final FileService files, final String folder) {
        final List<OwnImage> out = new ArrayList<>();
        for (final String name : files.list(folder)) {
            for (final String tag : name.endsWith("/") ? files.list(folder + "/" + bare(name)) : List.<String>of()) {
                if (tag.endsWith("/")) {
                    manifestIn(files, folder + "/" + bare(name) + "/" + bare(tag)).ifPresent(out::add);
                }
            }
        }
        return out;
    }

    private static String bare(final String folder) {
        return folder.substring(0, folder.length() - 1);
    }

    private static String folderOf(final String shelf, final OwnImage.Ref ref) {
        return shelf + "/" + ref.name() + "/" + ref.tag();
    }

    private static Optional<OwnImage> manifestIn(final FileService files, final String folder) {
        final ICliComputer.FsResult read = files.readFile(folder + "/" + OwnImage.MANIFEST);
        return read.ok() ? OwnImage.read(read.message().english()) : Optional.empty();
    }

    /* An image with all its files read, or null when it is not there whole. */
    @Nullable
    private static Whole wholeIn(final FileService files, final String folder) {
        final OwnImage image = manifestIn(files, folder).orElse(null);
        if (image == null) {
            return null;
        }
        final Map<String, String> held = new LinkedHashMap<>();
        for (final String file : image.files()) {
            final ICliComputer.FsResult read = files.readFile(folder + "/" + FILES + "/" + file);
            if (!read.ok()) {
                return null;
            }
            held.put(file, read.message().english());
        }
        return new Whole(image, held);
    }

    /* Writes an image in place of what the folder held; what was written of one with no room for it goes again. */
    private static boolean write(final FileService files, final String folder, final Whole whole) {
        delete(files, folder);
        for (final Map.Entry<String, String> file : whole.files().entrySet()) {
            final String path = folder + "/" + FILES + "/" + file.getKey();
            makeFolders(files, path.substring(0, path.lastIndexOf('/')));
            if (!files.installFile(path, file.getValue()).ok()) {
                delete(files, folder);
                return false;
            }
        }
        return files.writeFile(folder + "/" + OwnImage.MANIFEST, whole.image().write()).ok();
    }

    /* Each folder down to that one, those there already left as they are. */
    private static void makeFolders(final FileService files, final String folder) {
        final String forward = folder.replace('\\', '/');
        for (int at = forward.indexOf('/', 1); at > 0; at = forward.indexOf('/', at + 1)) {
            files.makeFolder(forward.substring(0, at));
        }
        files.makeFolder(forward);
    }

    private static void delete(final FileService files, final String folder) {
        for (final String name : files.list(folder)) {
            if (name.endsWith("/")) {
                delete(files, folder + "/" + bare(name));
            } else {
                files.deleteFile(folder + "/" + name);
            }
        }
        files.removeDir(folder);
    }

    @Nullable
    private static FileService filesOf(final IOsHost machine) {
        final MachineServices services = machine.services();
        return services == null ? null : services.files();
    }

    /* An image and the text of each of its files, by its path from the container's root. */
    private record Whole(OwnImage image, Map<String, String> files) {
    }
}
