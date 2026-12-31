/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.crafting;

import dev.jstech.computers.block.part.CraftingInterfacePart;
import dev.jstech.computers.blockentity.CraftingComputerBlockEntity;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.client.ComputerTerminalScreen;
import dev.jstech.computers.client.os.CraftingManagerApp;
import dev.jstech.computers.crafting.BenchRecipes;
import dev.jstech.computers.crafting.CraftingDispatch;
import dev.jstech.computers.crafting.CraftingFloor;
import dev.jstech.computers.crafting.NetworkProcessingOperation;
import dev.jstech.computers.crafting.NetworkRecipe;
import dev.jstech.computers.hardware.CraftingCardSpec;
import dev.jstech.computers.operation.payload.ClientPayloadHandlers;
import dev.jstech.computers.operation.payload.ComputerAccess;
import dev.jstech.computers.operation.payload.CraftManagerStatePayload;
import dev.jstech.computers.operation.payload.DownloadToMediaPayload;
import dev.jstech.computers.operation.payload.LoadFromMediaPayload;
import dev.jstech.computers.operation.payload.MoveCraftPayload;
import dev.jstech.computers.operation.payload.RemoveRomCraftPayload;
import dev.jstech.computers.operation.payload.RequestCraftManagerPayload;
import dev.jstech.computers.operation.payload.SetCraftInterfacePayload;
import dev.jstech.computers.operation.payload.network.NetworkLookup;
import dev.jstech.computers.os.FilesystemKind;
import dev.jstech.computers.os.fs.CraftFile;
import dev.jstech.computers.os.fs.DiskFilesystem;
import dev.jstech.computers.os.fs.FileType;
import dev.jstech.computers.os.fs.FsPaths;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.computers.host.Hosts;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextBounds;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.jetbrains.annotations.Nullable;

import static dev.jstech.computers.operation.payload.crafting.CraftFilesOnDisk.mirror;
import static dev.jstech.computers.operation.payload.crafting.CraftFilesOnDisk.mirrorFileName;
import static dev.jstech.computers.operation.payload.crafting.CraftFilesOnDisk.reconcileCraftsFolder;
import static dev.jstech.computers.operation.payload.crafting.CraftFilesOnDisk.unmirror;

/**
 * The Crafting Manager's payloads: recipes loaded from media into a place of the Crafting Computer (a card's ROM or
 * an interface it drives), moved between places, written back to media or removed, and an interface set from the
 * Interfaces tab.
 */
public final class CraftManagerPayloads {

    private CraftManagerPayloads() {
    }

    /** Registers the payloads this class handles. */
    public static void register(final PayloadRegistrar registrar) {
        ComputerAccess.accept(registrar, RequestCraftManagerPayload.TYPE, RequestCraftManagerPayload.STREAM_CODEC,
                ComputerAccess.machineOrFace(RequestCraftManagerPayload::hostPos),
                CraftManagerPayloads::handleRequestCraftManager);
        registrar.playToClient(CraftManagerStatePayload.TYPE, CraftManagerStatePayload.STREAM_CODEC,
                ClientPayloadHandlers.onMainThread(CraftManagerPayloads::handleCraftManagerState));
        ComputerAccess.accept(registrar, LoadFromMediaPayload.TYPE, LoadFromMediaPayload.STREAM_CODEC,
                ComputerAccess.machine(LoadFromMediaPayload::hostPos), CraftManagerPayloads::handleLoadFromMedia);
        ComputerAccess.accept(registrar, DownloadToMediaPayload.TYPE, DownloadToMediaPayload.STREAM_CODEC,
                ComputerAccess.machine(DownloadToMediaPayload::hostPos), CraftManagerPayloads::handleDownloadToMedia);
        ComputerAccess.accept(registrar, RemoveRomCraftPayload.TYPE, RemoveRomCraftPayload.STREAM_CODEC,
                ComputerAccess.machine(RemoveRomCraftPayload::hostPos), CraftManagerPayloads::handleRemoveRomCraft);
        ComputerAccess.accept(registrar, MoveCraftPayload.TYPE, MoveCraftPayload.STREAM_CODEC,
                ComputerAccess.machine(MoveCraftPayload::hostPos), CraftManagerPayloads::handleMoveCraft);
        ComputerAccess.accept(registrar, SetCraftInterfacePayload.TYPE, SetCraftInterfacePayload.STREAM_CODEC,
                ComputerAccess.machine(SetCraftInterfacePayload::hostPos),
                CraftManagerPayloads::handleSetCraftInterface);
    }

    /** The names of the {@code .craft} files on a medium, in listing order, capped to what a wire field carries. */
    public static List<String> craftFileListFromMedia(final ItemStack media) {
        final List<DiskFilesystem.FileEntry> entries = DiskFilesystem.list(media, "", FilesystemKind.HIERARCHICAL);
        final List<String> names = new ArrayList<>();
        for (final DiskFilesystem.FileEntry e : entries) {
            /*
             * A name the wire cannot carry would disconnect the player on every listing; the filesystem's own name
             * limit is the cap, so this only guards against a path the filesystem should never hold.
             */
            if (e.type() == FileType.CRAFT && names.size() < CraftManagerStatePayload.MAX_MEDIA_FILES
                    && e.path().length() <= FsPaths.MAX_NAME_LENGTH) {
                names.add(e.path());
            }
        }
        return names;
    }

    /**
     * Builds a full {@link CraftManagerStatePayload} for {@code cc} as a view that does not walk its disks first sees
     * it: the top of the disk the computer shows first (see {@link CraftSources#listing}), then what the computer
     * keeps by place and its interfaces.
     */
    public static CraftManagerStatePayload buildCraftManagerState(final CraftingComputerBlockEntity cc,
                                                                   final ServerLevel level) {
        return buildCraftManagerState(cc, level, CraftSources.listing(level, cc, "", ""), 0, Text.EMPTY, false);
    }

    /** What a place is called in a window: a card by its name and slot, an interface as {@code names} calls it. */
    public static Text placeTitle(final InterfaceNames names, final CraftPlaces.Place place) {
        if (place.isCard()) {
            return CraftTexts.CARD_PLACE.with(GameText.of(place.card().getHoverName()),
                    place.slot() - CraftingComputerBlockEntity.PCIE_SLOTS_START + 1);
        }
        return names.title(place.part(), place.site());
    }

    private static void handleRequestCraftManager(final RequestCraftManagerPayload payload, final ServerPlayer player,
                                                  final ServerLevel level) {
        if (!(Hosts.at(level, payload.hostPos()) instanceof CraftingComputerBlockEntity cc)) {
            return;
        }
        // Self-heal the crafts/ mirror against the cards' ROM before presenting the state.
        reconcileCraftsFolder(cc, level);
        PacketDistributor.sendToPlayer(player, buildCraftManagerState(cc, level,
                CraftSources.listing(level, cc, payload.source(), payload.folder()), payload.view(), Text.EMPTY,
                false));
    }

    /**
     * Routes the Crafting Manager state to whichever view asked for it: the desktop program, or the Patterns heading
     * of a network machine's space, which does the same work without a window.
     */
    private static void handleCraftManagerState(final CraftManagerStatePayload payload, final Player player) {
        if (!ComputerTerminalScreen.acceptCraftManager(payload)) {
            CraftingManagerApp.accept(payload);
        }
    }

    /**
     * What loading recipe files came to: how many went in, how many were recipes, whether one found no room, and the
     * first file that held no recipe of the game, or empty.
     */
    public record Loaded(int loaded, int parsed, boolean full, String refused) {

        /** The line the Manager says it in. */
        Text status() {
            if (full) {
                return CraftTexts.LOADED_ROM_FULL.with(loaded, parsed);
            }
            if (loaded > 0) {
                return (loaded == 1 ? CraftTexts.LOADED_ONE : CraftTexts.LOADED_MANY).with(loaded);
            }
            if (parsed == 0 && !refused.isEmpty()) {
                return CraftTexts.NO_RECIPE.with(refused);
            }
            return (parsed > 0 ? CraftTexts.ALREADY_LOADED : CraftTexts.NOTHING_TO_LOAD).text();
        }
    }

    /** Loads the {@code .craft} files the player chose in a folder of a disk and shows them the Manager again. */
    private static void handleLoadFromMedia(final LoadFromMediaPayload payload, final ServerPlayer player,
                                            final ServerLevel level) {
        if (!(Hosts.at(level, payload.hostPos()) instanceof CraftingComputerBlockEntity cc)) {
            return;
        }
        final CraftSources.Volume volume = CraftSources.resolve(level, cc, payload.mediaVolumeKey());
        if (volume == null) {
            return;
        }
        final Loaded loaded = loadFromMedia(cc, level, volume, payload.folder(), payload.fileNames(), payload.place(),
                payload.allMissing());
        PacketDistributor.sendToPlayer(player, answer(cc, level, loaded.status(), loaded.full()));
    }

    /**
     * Loads {@code .craft} files from {@code folder} of {@code volume} into {@code cc}: a bench recipe into a card's
     * ROM, a processing or pipeline recipe into an interface, the place numbered {@code place} when the player chose
     * one of the recipe's kind, else the first with room. With {@code allMissing}, every file in the folder the
     * computer does not keep yet is loaded instead of {@code fileNames}.
     */
    public static Loaded loadFromMedia(final CraftingComputerBlockEntity cc, final ServerLevel level,
                                       final CraftSources.Volume volume, final String folder,
                                       final List<String> fileNames, final int place, final boolean allMissing) {
        final ItemStack media = volume.disk();
        final List<String> toLoad = new ArrayList<>();
        if (allMissing) {
            for (final DiskFilesystem.FileEntry e : DiskFilesystem.list(media, folder, volume.kind())) {
                if (e.type() == FileType.CRAFT) {
                    toLoad.add(e.path());
                }
            }
        } else {
            fileNames.forEach(name -> toLoad.add(FsPaths.join(folder, name)));
        }
        int loaded = 0;
        int parsed = 0;
        boolean full = false;
        String refused = "";
        // The places are live views of the card and the interfaces, so one built here stays right as recipes go in.
        final CraftPlaces places = CraftPlaces.of(cc, level);
        for (final String fileName : toLoad) {
            final Optional<String> content = DiskFilesystem.read(media, fileName);
            if (content.isEmpty()) {
                continue;
            }
            final NetworkRecipe recipe = parse(content.get(), level);
            if (recipe == null) {
                refused = refused.isEmpty() ? FsPaths.fileName(fileName) : refused;
                continue;
            }
            parsed++;
            final CraftPlaces.Place picked = places.at(place);
            final CraftPlaces.Place chosen = picked != null && picked.isCard() == recipe.bench().isPresent()
                    ? picked : null;
            /*
             * A recipe goes into a second interface when the player names that interface, so a second machine works it
             * too: then only the place it goes into must not hold it already. Put into the first place with room, a
             * recipe the computer keeps anywhere is left as it is.
             */
            if (chosen != null ? holds(chosen, recipe) : keeps(places, recipe)) {
                continue;
            }
            final CraftPlaces.Place into = chosen != null
                    ? chosen : recipe.bench().isPresent() ? places.cardWithRoom() : places.interfaceWithRoom();
            if (into == null || !into.put(recipe)) {
                full = true;
                continue;
            }
            loaded++;
            if (recipe.bench().isPresent()) {
                // A bench recipe is mirrored under crafts/ on the system disk, so it shows in the Files app.
                mirror(cc, recipe.bench().get(), level.registryAccess());
            }
        }
        cc.setChanged();
        cc.forgetFloor();
        return new Loaded(loaded, parsed, full, refused);
    }

    /** Removes the chosen recipes, highest first so an earlier removal does not move a later one. */
    private static void handleRemoveRomCraft(final RemoveRomCraftPayload payload, final ServerPlayer player,
                                             final ServerLevel level) {
        if (!(Hosts.at(level, payload.hostPos()) instanceof CraftingComputerBlockEntity cc)) {
            return;
        }
        // Each once: a recipe named twice would take off the one that moved into its place after the first.
        final List<Integer> refs = new ArrayList<>(new HashSet<>(payload.romIndices()));
        refs.sort(Comparator.reverseOrder());
        final CraftPlaces places = CraftPlaces.of(cc, level);
        for (final int ref : refs) {
            final CraftPlaces.Place place = places.at(CraftPlaces.placeOf(ref));
            final NetworkRecipe taken = place == null ? null : place.take(CraftPlaces.entryOf(ref));
            if (taken != null && taken.bench().isPresent()) {
                unmirror(cc, taken.bench().get(), level.registryAccess());
            }
        }
        cc.setChanged();
        PacketDistributor.sendToPlayer(player, answer(cc, level, Text.EMPTY, false));
    }

    /** Moves a recipe to another place of the same kind: a pattern to another interface, a bench recipe to a card. */
    private static void handleMoveCraft(final MoveCraftPayload payload, final ServerPlayer player,
                                        final ServerLevel level) {
        if (!(Hosts.at(level, payload.hostPos()) instanceof CraftingComputerBlockEntity cc)) {
            return;
        }
        final CraftPlaces places = CraftPlaces.of(cc, level);
        final CraftPlaces.Place from = places.at(CraftPlaces.placeOf(payload.ref()));
        final CraftPlaces.Place to = places.at(payload.place());
        final int entry = CraftPlaces.entryOf(payload.ref());
        Text status = Text.EMPTY;
        if (from != null && to != null && from != to && entry >= 0 && entry < from.recipes().size()) {
            final NetworkRecipe recipe = from.recipes().get(entry);
            final boolean fits = to.isCard() == recipe.bench().isPresent() && to.used() < to.capacity()
                    && to.recipes().stream().noneMatch(held -> held.sameRecipe(recipe));
            final boolean taken = fits && from.take(entry) != null;
            final InterfaceNames names = InterfaceNames.of(level, cc.floor());
            if (taken && to.put(recipe)) {
                status = CraftTexts.MOVED.with(recipe.displayText(), placeTitle(names, to));
            } else {
                // A place that would not take it, holding it on another card already, leaves it where it was.
                if (taken) {
                    from.put(recipe);
                }
                status = CraftTexts.NOT_MOVED.with(placeTitle(names, to));
            }
        }
        cc.setChanged();
        PacketDistributor.sendToPlayer(player, answer(cc, level, status, false));
    }

    /** Sets one thing of an interface from the Interfaces tab, as a hand in its own window would. */
    private static void handleSetCraftInterface(final SetCraftInterfacePayload payload, final ServerPlayer player,
                                                final ServerLevel level) {
        if (!(Hosts.at(level, payload.hostPos()) instanceof CraftingComputerBlockEntity cc)) {
            return;
        }
        final CraftPlaces.Place place = CraftPlaces.of(cc, level).at(payload.place());
        if (place != null && place.part() != null) {
            switch (payload.setting()) {
                case SetCraftInterfacePayload.PAUSED -> place.part().setPaused(payload.value() != 0, "");
                case SetCraftInterfacePayload.EXCLUSIVE -> place.part().setExclusive(payload.value() != 0, "");
                case SetCraftInterfacePayload.MAX_JOBS -> place.part().setMaxJobs(payload.value(), "");
                default -> {
                    return;
                }
            }
        }
        PacketDistributor.sendToPlayer(player, answer(cc, level, Text.EMPTY, false));
    }

    /** Writes the chosen recipes as {@code .craft} files into a folder of a disk the computer reads. */
    private static void handleDownloadToMedia(final DownloadToMediaPayload payload, final ServerPlayer player,
                                              final ServerLevel level) {
        if (!(Hosts.at(level, payload.hostPos()) instanceof CraftingComputerBlockEntity cc)) {
            return;
        }
        final CraftSources.Volume volume = CraftSources.resolve(level, cc, payload.mediaVolumeKey());
        if (volume == null) {
            return;
        }
        downloadTo(cc, level, volume, payload.folder(), payload.romIndices());
        PacketDistributor.sendToPlayer(player, answer(cc, level, Text.EMPTY, false));
    }

    /**
     * Writes the recipes {@code refs} name as {@code .craft} files into {@code folder} of {@code volume}, or into its
     * top when that folder is not on it; returns how many were written.
     */
    public static int downloadTo(final CraftingComputerBlockEntity cc, final ServerLevel level,
                                 final CraftSources.Volume volume, final String folder, final List<Integer> refs) {
        final ItemStack media = volume.disk();
        final String into = volume.folderOf(folder);
        final CraftPlaces places = CraftPlaces.of(cc, level);
        int written = 0;
        for (final int ref : refs) {
            final CraftPlaces.Place place = places.at(CraftPlaces.placeOf(ref));
            final int entry = CraftPlaces.entryOf(ref);
            if (place == null || entry < 0 || entry >= place.recipes().size()) {
                continue;
            }
            final NetworkRecipe recipe = place.recipes().get(entry);
            final Optional<String> content = serialize(recipe, level);
            if (content.isEmpty()) {
                continue;
            }
            final String base = FsPaths.join(into, mirrorFileName(recipe));
            /*
             * A recipe already in the folder under this name is never overwritten: a different one gets the next free
             * suffix, the same one is simply there already. The encoder writes by the same rule.
             */
            final String fileName = DiskFilesystem.uniquePath(media, base, ".craft", content.get());
            if (DiskFilesystem.write(media, fileName, FileType.CRAFT, content.get(), volume.free(cc), volume.kind(),
                    level.getDayTime()) == DiskFilesystem.WriteResult.OK) {
                written++;
            }
        }
        // Kept by the computer for its own disk; by whatever holds a medium: a reader, a dock's tray, a drive or port.
        volume.commit(level, cc);
        return written;
    }

    /*
     * The answer to an action: what the computer keeps now and a status line, and whether that line warns, something
     * the player has to act on. It lists no folder; the view keeps the one it shows and asks for it again.
     */
    private static CraftManagerStatePayload answer(final CraftingComputerBlockEntity cc, final ServerLevel level,
                                                   final Text status, final boolean warns) {
        return buildCraftManagerState(cc, level, null, CraftManagerStatePayload.NO_LISTING, status, warns);
    }

    /* The state with {@code listing}, the folder it lists, or none, as the answer to the view numbered {@code view}. */
    private static CraftManagerStatePayload buildCraftManagerState(final CraftingComputerBlockEntity cc,
                                                                    final ServerLevel level,
                                                                    @Nullable final CraftSources.Listing listing,
                                                                    final int view, final Text status,
                                                                    final boolean warns) {
        final CraftPlaces places = CraftPlaces.of(cc, level);
        final List<CraftManagerStatePayload.WirePlace> wirePlaces = new ArrayList<>();
        final List<CraftManagerStatePayload.WireInterface> interfaces = new ArrayList<>();
        final MainframeBlockEntity mainframe = cc.networkUuid() == null ? null
                : NetworkLookup.resolveMainframe(level, cc.networkUuid());
        final CraftingFloor floor = cc.floor();
        final InterfaceNames names = InterfaceNames.of(level, floor);
        for (int p = 0; p < places.all().size(); p++) {
            final CraftPlaces.Place place = places.all().get(p);
            final List<CraftManagerStatePayload.WireRomEntry> entries = new ArrayList<>();
            final List<NetworkRecipe> recipes = place.recipes();
            for (int e = 0; e < recipes.size(); e++) {
                final NetworkRecipe recipe = recipes.get(e);
                final String fileName = TextBounds.clip(mirrorFileName(recipe) + ".craft", FsPaths.MAX_NAME_LENGTH);
                entries.add(new CraftManagerStatePayload.WireRomEntry(CraftPlaces.ref(p, e), recipe.displayText(),
                        fileName, recipe.bench().isPresent() ? CraftManagerStatePayload.BENCH
                                : recipe.multi().isPresent() ? CraftManagerStatePayload.PIPELINE
                                : CraftManagerStatePayload.PROCESSING));
            }
            final int drives = place.isCard() && HardwareRegistry.card(place.card()) instanceof CraftingCardSpec card
                    ? card.interfaces() : 0;
            wirePlaces.add(new CraftManagerStatePayload.WirePlace(place.isCard(), placeTitle(names, place),
                    place.used(), place.capacity(), drives, entries));
            if (!place.isCard() && floor != null) {
                interfaces.add(interfaceRow(level, names, p, place, floor, mainframe));
            }
        }
        final int waiting = floor == null ? 0 : floor.interfaces().size() - floor.driven().size();
        final boolean hasCard = cc.craftingCardFactor() > 0.0;
        final boolean cut = floor != null && floor.cut();
        if (listing == null) {
            return new CraftManagerStatePayload(cc.hostAddress(), CraftManagerStatePayload.NO_LISTING, List.of(), "",
                    Text.EMPTY, "", List.of(), List.of(), wirePlaces, hasCard, status, warns, interfaces,
                    cc.interfaceBudget(), Math.max(0, waiting), cut);
        }
        return new CraftManagerStatePayload(cc.hostAddress(), view, listing.sources(), listing.key(), listing.label(),
                listing.folder(), listing.folders(), listing.files(), wirePlaces, hasCard, status, warns, interfaces,
                cc.interfaceBudget(), Math.max(0, waiting), cut);
    }

    /* One interface as the Interfaces tab lists it: its machine, how full it is, its mode and what it is doing. */
    private static CraftManagerStatePayload.WireInterface interfaceRow(
            final ServerLevel level, final InterfaceNames names, final int index, final CraftPlaces.Place place,
            final CraftingFloor floor, @Nullable final MainframeBlockEntity mainframe) {
        final CraftingInterfacePart part = place.part();
        final CraftingFloor.Reach reach = floor.reach(place.site());
        final List<NetworkProcessingOperation> running = mainframe == null ? List.of()
                : mainframe.craftJobsOn(part.id());
        final byte state;
        Text detail = Text.EMPTY;
        if (part.paused()) {
            state = CraftManagerStatePayload.PAUSED;
        } else if (reach.machine() == null) {
            state = CraftManagerStatePayload.NO_MACHINE;
        } else if (!running.isEmpty()) {
            state = CraftManagerStatePayload.RUNNING;
            detail = running.size() == 1 ? CraftTexts.RUNNING_ONE.with(jobText(running.get(0)))
                    : CraftTexts.RUNNING_MANY.with(running.size());
        } else if (!part.owed().isEmpty()) {
            state = CraftManagerStatePayload.DRAINING;
            detail = CraftTexts.DRAINING.text();
        } else {
            state = CraftManagerStatePayload.IDLE;
        }
        return new CraftManagerStatePayload.WireInterface(index, names.title(part, place.site()),
                part.patterns().size(), part.capacity(), CraftingDispatch.exclusive(level, part, reach), state, detail,
                part.maxJobs());
    }

    /** A job as a window names it: what it makes and how many, "Bronze Ingot x16". */
    public static Text jobText(final NetworkProcessingOperation job) {
        return CraftTexts.JOB.with(job.pattern().displayText(), job.requested());
    }

    /* Whether the computer keeps {@code recipe} already: a card's ROM, or an interface it drives. */
    private static boolean keeps(final CraftPlaces places, final NetworkRecipe recipe) {
        for (final CraftPlaces.Place place : places.all()) {
            if (holds(place, recipe)) {
                return true;
            }
        }
        return false;
    }

    private static boolean holds(final CraftPlaces.Place place, final NetworkRecipe recipe) {
        return place.recipes().stream().anyMatch(held -> held.sameRecipe(recipe));
    }

    @Nullable
    private static NetworkRecipe parse(final String content, final ServerLevel level) {
        return switch (CraftFile.typeOf(content)) {
            case "proc" -> CraftFile.parseProcessing(content, level.registryAccess())
                    .map(NetworkRecipe::ofProcessing).orElse(null);
            case "multi" -> CraftFile.parseMultiStage(content, level.registryAccess())
                    .map(pipeline -> BenchRecipes.real(level, pipeline)).map(NetworkRecipe::ofMultiStage).orElse(null);
            // Only a recipe of the game goes into a card: a file may say anything makes anything.
            default -> CraftFile.parse(content, level.registryAccess())
                    .map(pattern -> BenchRecipes.real(level, pattern)).map(NetworkRecipe::ofBench).orElse(null);
        };
    }

    private static Optional<String> serialize(final NetworkRecipe recipe, final ServerLevel level) {
        if (recipe.proc().isPresent()) {
            return CraftFile.serializeProcessing(recipe.proc().get(), level.registryAccess());
        }
        if (recipe.multi().isPresent()) {
            return CraftFile.serializeMultiStage(recipe.multi().get(), level.registryAccess());
        }
        return recipe.bench().isPresent() ? CraftFile.serialize(recipe.bench().get(), level.registryAccess())
                : Optional.empty();
    }
}
