/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.engine.prophet;

import dev.jstech.computers.database.DatabaseFiles;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.os.fs.SafeSnbt;
import dev.jstech.computers.program.IqlEngine;
import dev.jstech.computers.program.iql.IqlCatalog;
import dev.jstech.computers.program.iql.IqlDefinition;
import dev.jstech.computers.program.iql.IqlSavedObject;
import dev.jstech.computers.program.iql.IqlTable;
import dev.jstech.computers.program.iql.query.IqlDialect;
import dev.jstech.core.team.CoreTeams;
import dev.jstech.core.text.Text;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import org.jetbrains.annotations.Nullable;

/**
 * Multitenant, the Prophet Database's pluggable catalogues (computers/docs/design/databases.md): one Mainframe running
 * it holds several, one per team, say, each with its own views, procedures and states. A session set in one creates
 * them there; closed, a catalogue's views and procedures leave the Mainframe's saved objects and its states stop being
 * held, all of it kept in the catalogue; unplugged, it is written to a file another network's Prophet Database plugs
 * in, taking its definitions and never its items.
 */
final class ProphetCatalogues {

    private static final List<String> COLUMNS = List.of("con_name", "team", "open_mode", "views", "states", "procs");
    private static final String ARCHIVE = ".pdb";

    private ProphetCatalogues() {
    }

    static IqlEngine.Outcome create(final ProphetContext ctx, final IProphetCommand.CreatePluggable create) {
        final ProphetEstate estate = ctx.estate();
        if (estate.catalogue(create.name()) != null) {
            return ProphetContext.fail(ProphetDbTexts.PDB_EXISTS.with(upper(create.name())));
        }
        if (estate.catalogues().size() >= ProphetEstate.MOST_CATALOGUES) {
            return ProphetContext.fail(ProphetDbTexts.PDB_TOO_MANY.with(ProphetEstate.MOST_CATALOGUES));
        }
        if (create.file().isEmpty()) {
            estate.addCatalogue(create.name(), create.team());
            ctx.save();
            return ProphetContext.ok(ProphetDbTexts.PDB_CREATED.with(upper(create.name())));
        }
        final Optional<NetworkHosts.Host> host = ctx.mainframeHost();
        final String path = host.map(on -> pathOf(on, create.file())).orElse(create.file());
        final String text = host.map(on -> DatabaseFiles.readText(ctx.level(), on, path)).orElse(null);
        final CompoundTag read = text == null ? null : parsed(text);
        if (read == null) {
            return ProphetContext.fail(ProphetDbTexts.PDB_FILE_UNREAD.with(path));
        }
        read.putString("Name", upper(create.name()));
        final ProphetEstate.Catalogue plugged = ProphetEstate.Catalogue.load(read);
        plugged.mode(ProphetEstate.OpenMode.MOUNTED);
        if (!create.team().isEmpty()) {
            plugged.team(create.team());
        }
        final ProphetEstate.Catalogue added = estate.addCatalogue(plugged.name(), plugged.team());
        if (added == null) {
            return ProphetContext.fail(ProphetDbTexts.PDB_EXISTS.with(plugged.name()));
        }
        added.asleep().addAll(plugged.asleep());
        added.sleeping().addAll(plugged.sleeping());
        ctx.save();
        return ProphetContext.ok(ProphetDbTexts.PDB_PLUGGED.with(added.name(), path,
                added.count(IqlDefinition.ObjectType.VIEW), added.count(IqlDefinition.ObjectType.PROCEDURE),
                added.states()));
    }

    static IqlEngine.Outcome alter(final ProphetContext ctx, final IProphetCommand.AlterPluggable alter) {
        final ProphetEstate.Catalogue catalogue = ctx.estate().catalogue(alter.name());
        if (catalogue == null) {
            return ProphetContext.fail(ProphetDbTexts.PDB_MISSING.with(upper(alter.name())));
        }
        return switch (alter.action()) {
            case OPEN, OPEN_READ_ONLY -> open(ctx, catalogue, alter.action() == IProphetCommand.AlterPluggable.Action
                    .OPEN_READ_ONLY ? ProphetEstate.OpenMode.READ_ONLY : ProphetEstate.OpenMode.READ_WRITE);
            case CLOSE -> {
                if (catalogue.mode() == ProphetEstate.OpenMode.MOUNTED) {
                    yield ProphetContext.fail(ProphetDbTexts.PDB_ALREADY_CLOSED.with(catalogue.name()));
                }
                sleep(ctx, catalogue);
                ctx.save();
                yield ProphetContext.ok(ProphetDbTexts.PDB_ALTERED.with(catalogue.name(),
                        ProphetDbTexts.MODE_CLOSED.text()));
            }
            case UNPLUG -> unplug(ctx, catalogue, alter.file());
        };
    }

    static IqlEngine.Outcome drop(final ProphetContext ctx, final IProphetCommand.DropPluggable drop) {
        final ProphetEstate.Catalogue catalogue = ctx.estate().catalogue(drop.name());
        if (catalogue == null) {
            return ProphetContext.fail(ProphetDbTexts.PDB_MISSING.with(upper(drop.name())));
        }
        if (catalogue.mode() != ProphetEstate.OpenMode.MOUNTED) {
            return ProphetContext.fail(ProphetDbTexts.PDB_NOT_CLOSED.with(catalogue.name()));
        }
        ctx.estate().removeCatalogue(catalogue.name());
        ctx.save();
        return ProphetContext.ok(ProphetDbTexts.PDB_DROPPED.with(catalogue.name()));
    }

    static IqlEngine.Outcome setContainer(final ProphetContext ctx, final IProphetCommand.SetContainer set) {
        if (ProphetEstate.ROOT.equalsIgnoreCase(set.name())) {
            ctx.estate().container(ctx.actor(), ProphetEstate.ROOT);
            return ProphetContext.ok(ProphetDbTexts.SESSION_ALTERED.with(ProphetEstate.ROOT));
        }
        final ProphetEstate.Catalogue catalogue = ctx.estate().catalogue(set.name());
        if (catalogue == null) {
            return ProphetContext.fail(ProphetDbTexts.PDB_MISSING.with(upper(set.name())));
        }
        if (catalogue.mode() == ProphetEstate.OpenMode.MOUNTED) {
            return ProphetContext.fail(ProphetDbTexts.NOT_OPEN.with(catalogue.name()));
        }
        if (!mayEnter(ctx, catalogue)) {
            return ProphetContext.fail(ProphetDbTexts.NO_RIGHTS.with(catalogue.name(), catalogue.team()));
        }
        ctx.estate().container(ctx.actor(), catalogue.name());
        return ProphetContext.ok(ProphetDbTexts.SESSION_ALTERED.with(catalogue.name()));
    }

    static IqlEngine.Outcome show(final ProphetContext ctx) {
        final List<List<Text>> rows = new ArrayList<>();
        int open = 0;
        for (final ProphetEstate.Catalogue catalogue : ctx.estate().catalogues()) {
            if (catalogue.mode() != ProphetEstate.OpenMode.MOUNTED) {
                open++;
            }
            rows.add(List.of(Text.literal(catalogue.name()), catalogue.team().isEmpty()
                            ? ProphetDbTexts.EVERYONE.text() : Text.literal(catalogue.team()), modeOf(catalogue),
                    number(catalogue.count(IqlDefinition.ObjectType.VIEW)), number(catalogue.states()),
                    number(catalogue.count(IqlDefinition.ObjectType.PROCEDURE))));
        }
        return new IqlEngine.Outcome(true, ProphetDbTexts.PDBS_LISTED.with(rows.size(), open), List.of(),
                new IqlTable(COLUMNS, rows));
    }

    /** A catalogue's open mode, as SHOW PDBS writes it. */
    static Text modeOf(final ProphetEstate.Catalogue catalogue) {
        return switch (catalogue.mode()) {
            case READ_WRITE -> ProphetDbTexts.MODE_READ_WRITE.text();
            case READ_ONLY -> ProphetDbTexts.MODE_READ_ONLY.text();
            case MOUNTED -> ProphetDbTexts.MODE_MOUNTED.text();
        };
    }

    /** Whether the session acting may set its container to {@code catalogue}: of its team, or a job's. */
    static boolean mayEnter(final ProphetContext ctx, final ProphetEstate.Catalogue catalogue) {
        if (catalogue.team().isEmpty()) {
            return true;
        }
        final UUID player = playerOf(ctx.actor());
        if (player == null) {
            return true;
        }
        final String team = CoreTeams.teamOf(ctx.level().getServer(), player);
        final String name = CoreTeams.teamName(ctx.level().getServer(), team).orElse(team);
        return catalogue.team().equalsIgnoreCase(team) || catalogue.team().equalsIgnoreCase(name);
    }

    /* Opens a closed catalogue: its views and procedures back among the Mainframe's, its states held again. */
    private static IqlEngine.Outcome open(final ProphetContext ctx, final ProphetEstate.Catalogue catalogue,
                                          final ProphetEstate.OpenMode mode) {
        if (catalogue.mode() != ProphetEstate.OpenMode.MOUNTED) {
            return ProphetContext.fail(ProphetDbTexts.PDB_ALREADY_OPEN.with(catalogue.name()));
        }
        final IqlCatalog saved = ctx.core().iqlCatalog();
        for (final IqlSavedObject object : catalogue.asleep()) {
            if (saved.contains(object.type(), object.name())) {
                return ProphetContext.fail(ProphetDbTexts.PDB_CLASH.with(object.name(), catalogue.name()));
            }
        }
        for (final IqlSavedObject object : catalogue.asleep()) {
            saved.put(object);
            catalogue.objects().add(ProphetEstate.Catalogue.key(object.type(), object.name()));
        }
        catalogue.asleep().clear();
        // Its states are declared again as its session would, so each is noted as the catalogue's own once more.
        catalogue.mode(ProphetEstate.OpenMode.READ_WRITE);
        final List<String> states = List.copyOf(catalogue.sleeping());
        catalogue.sleeping().clear();
        final String before = ctx.estate().container(ctx.actor());
        ctx.estate().container(ctx.actor(), catalogue.name());
        try {
            for (final String state : states) {
                if (!ctx.run(state).ok()) {
                    catalogue.sleeping().add(state);
                }
            }
        } finally {
            ctx.estate().container(ctx.actor(), before);
        }
        catalogue.mode(mode);
        ctx.core().markEngineDataChanged();
        ctx.save();
        return ProphetContext.ok(ProphetDbTexts.PDB_ALTERED.with(catalogue.name(), modeOf(catalogue)));
    }

    /* Closes a catalogue: its views and procedures leave the Mainframe's saved objects and its states sleep. */
    private static void sleep(final ProphetContext ctx, final ProphetEstate.Catalogue catalogue) {
        final IqlCatalog saved = ctx.core().iqlCatalog();
        for (final String key : catalogue.objects()) {
            final int colon = key.indexOf(':');
            final IqlDefinition.ObjectType type = IqlDefinition.ObjectType.byId(Integer.parseInt(key.substring(0,
                    colon)));
            final IqlSavedObject object = saved.get(type, key.substring(colon + 1));
            if (object != null) {
                saved.remove(type, object.name());
                catalogue.asleep().add(object);
            }
        }
        catalogue.objects().clear();
        final ProphetStates states = ctx.mind().states();
        for (final Map.Entry<String, String> keep : catalogue.keeps().entrySet()) {
            letGo(ctx, catalogue, keep.getKey(), keep.getValue());
            catalogue.sleeping().add(keep.getValue());
        }
        for (final Map.Entry<Integer, String> watch : catalogue.watches().entrySet()) {
            states.forgetWatch(watch.getKey());
            catalogue.sleeping().add(watch.getValue());
        }
        catalogue.keeps().clear();
        catalogue.watches().clear();
        catalogue.mode(ProphetEstate.OpenMode.MOUNTED);
        ctx.estate().removeSessionsIn(catalogue.name());
        ctx.core().markEngineDataChanged();
    }

    /*
     * Lets go of the state {@code catalogue} declared for {@code item} as {@code written}. An item has one state, in
     * the band of whoever declared it last, so it only goes when nobody else holds it: another open catalogue that
     * keeps the item has its own band held again, and one declared since, by another or by no catalogue, stays.
     */
    private static void letGo(final ProphetContext ctx, final ProphetEstate.Catalogue catalogue, final String item,
                              final String written) {
        final ProphetStates states = ctx.mind().states();
        final ProphetStates.KeepState held = states.keepOf(item);
        if (held == null) {
            return;
        }
        final String now = ProphetEngine.written(held);
        String other = null;
        for (final ProphetEstate.Catalogue open : ctx.estate().catalogues()) {
            final String kept = open == catalogue ? null : open.keeps().get(item);
            if (kept != null && !now.equals(other)) {
                other = kept;
            }
        }
        if (other != null) {
            if (!now.equals(other) && now.equals(written)
                    && IProphetStatement.parse(other) instanceof IProphetStatement.Keep band) {
                states.keep(item, band.lower(), band.upper());
            }
            return;
        }
        if (now.equals(written) && states.forget(item)) {
            ctx.mind().forgetItem(item);
        }
    }

    /* Writes a closed catalogue to a file beside the engine's data, and lets it go from here. */
    private static IqlEngine.Outcome unplug(final ProphetContext ctx, final ProphetEstate.Catalogue catalogue,
                                            final String file) {
        if (catalogue.mode() != ProphetEstate.OpenMode.MOUNTED) {
            return ProphetContext.fail(ProphetDbTexts.PDB_NOT_CLOSED.with(catalogue.name()));
        }
        final Optional<NetworkHosts.Host> host = ctx.mainframeHost();
        final String name = file.isEmpty() ? catalogue.name().toLowerCase(Locale.ROOT) + ARCHIVE : file;
        final String path = host.map(on -> pathOf(on, name)).orElse(name);
        final boolean written = host.isPresent()
                && DatabaseFiles.writeText(ctx.level(), host.get(), path, catalogue.save().toString());
        if (!written) {
            return ProphetContext.fail(ProphetDbTexts.PDB_FILE_UNWRITTEN.with(path));
        }
        ctx.estate().removeCatalogue(catalogue.name());
        ctx.save();
        return ProphetContext.ok(ProphetDbTexts.PDB_UNPLUGGED.with(catalogue.name(), path));
    }

    /* A file named alone lies in the engine's data folder; one written with its folders lies where it says. */
    private static String pathOf(final NetworkHosts.Host host, final String file) {
        return file.contains("/") || file.contains("\\") ? file
                : DatabaseFiles.inDataFolder(host, IqlDialect.PROPHET, file);
    }

    @Nullable
    private static CompoundTag parsed(final String text) {
        return SafeSnbt.read(text).orElse(null);
    }

    @Nullable
    private static UUID playerOf(final String actor) {
        return IqlEngine.playerOf(actor).orElse(null);
    }

    private static Text number(final int value) {
        return Text.literal(Integer.toString(value));
    }

    private static String upper(final String name) {
        return name.toUpperCase(Locale.ROOT);
    }
}
