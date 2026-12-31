/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.os.parts;

import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.jetbrains.annotations.Nullable;

/**
 * The parts each large program comes in, which its setup lists for the player to choose from
 * (computers/docs/design/programs.md). A part that is left out takes no room and is not there: what the program does
 * with it says so instead. A program with no parts here goes in whole, with the small Setup window.
 */
@TextHolder
public final class ProgramParts {

    public static final String AUTODECK = "jsc:autodeck";
    public static final String IQL_SERVER = "jsc:iqlengine";
    public static final String VIRTUAL_STUDIO = "jsc:virtual_studio";
    public static final String PROPHET_DATABASE = "jsc:prophetdb";
    public static final String YOURIQL = "jsc:youriql";
    public static final String BORDERLINK = "jsc:borderlink";
    public static final String LITHOGRAPHY = "jsc:lithography";

    /** AutodeckCAD's blocks for FILL and WALL, its drawings to start from, and what drafts from a sentence. */
    public static final String BLOCKS = "blocks";
    public static final String SAMPLES = "samples";
    public static final String ASSIST = "assist";
    /** The Midsoft IQL Server's saved views and procedures, and its reference; its sample is a database of ores. */
    public static final String VIEWS = "views";
    public static final String BOOKS = "books";
    /** Virtual Studio's kinds of work. */
    public static final String SIGMA = "sigma";
    public static final String JOBS = "jobs";
    public static final String BLAZAR = "blazar";
    public static final String HTTP = "http";
    public static final String PHONES = "phones";
    public static final String GAMES = "games";
    /** The Prophet Database's options. */
    public static final String DATA_GUARD = "data_guard";
    public static final String RMAN = "rman";
    public static final String QUEUING = "queuing";
    /** What BorderLink adds to carrying a line. */
    public static final String FEDERATION = "federation";
    public static final String RELAY = "relay";
    /** What Lithography does beside masks. */
    public static final String MOULDS = "moulds";
    public static final String FILMS = "films";
    public static final String MODELS = "models";

    private static final int KB_PER_MB = 1_024;

    /** What a program says of a part it went without, by the part's name and its own. */
    public static final TextKey LEFT_OUT = TextKey.of("jsc.program_part.left_out",
            "%s is not installed. Run the setup of %s again, from its disc, to add it.");
    private static final TextKey PROGRAM_FILES = TextKey.of("jsc.program_part.program_files", "Program Files");
    private static final TextKey AUTODECK_FILES = TextKey.of("jsc.program_part.autodeck.files",
            "The drawing board, the bill of blocks and what sends a drawing to a projector.");
    private static final TextKey AUTODECK_BLOCKS = TextKey.of("jsc.program_part.autodeck.blocks", "Block Library");
    private static final TextKey AUTODECK_BLOCKS_ABOUT = TextKey.of("jsc.program_part.autodeck.blocks.about",
            "Blocks of this world, ready for the FILL and WALL commands.");
    private static final TextKey AUTODECK_SAMPLES = TextKey.of("jsc.program_part.autodeck.samples", "Sample Drawings");
    private static final TextKey AUTODECK_SAMPLES_ABOUT = TextKey.of("jsc.program_part.autodeck.samples.about",
            "A tower, a house and a gatehouse to open and change, in the Samples folder.");
    private static final TextKey AUTODECK_ASSIST = TextKey.of("jsc.program_part.autodeck.assist",
            "Assist (needs a model on the network)");
    private static final TextKey AUTODECK_ASSIST_ABOUT = TextKey.of("jsc.program_part.autodeck.assist.about",
            "Drafts a building from a sentence. The Exa's AutodeckCAD shows it.");

    private static final TextKey IQL_ENGINE = TextKey.of("jsc.program_part.iql.engine", "Engine");
    private static final TextKey IQL_ENGINE_ABOUT = TextKey.of("jsc.program_part.iql.engine.about",
            "What plans the network's work and answers it in IQL. It answers at the prompt with nothing else "
                    + "installed.");
    private static final TextKey IQL_VIEWS = TextKey.of("jsc.program_part.iql.views", "Views and procedures");
    private static final TextKey IQL_VIEWS_ABOUT = TextKey.of("jsc.program_part.iql.views.about",
            "Queries and scripts kept on the Mainframe and run by name. Without it, CREATE VIEW and CREATE PROCEDURE "
                    + "are refused.");
    private static final TextKey IQL_TOOLS = TextKey.of("jsc.program_part.iql.tools", "Client tools");
    private static final TextKey IQL_TOOLS_ABOUT = TextKey.of("jsc.program_part.iql.tools.about",
            "The programs to work the engine from a desktop.");
    private static final TextKey IQL_STUDIO = TextKey.of("jsc.program_part.iql.studio", "Management Studio");
    private static final TextKey IQL_STUDIO_ABOUT = TextKey.of("jsc.program_part.iql.studio.about",
            "The windows for writing queries, seeing tables and following Operations. Without it the engine still "
                    + "answers at the prompt.");
    private static final TextKey IQL_INSIGHTS = TextKey.of("jsc.program_part.iql.insights", "Storage Insights");
    private static final TextKey IQL_INSIGHTS_ABOUT = TextKey.of("jsc.program_part.iql.insights.about",
            "Where the network's storage went: what takes most room, what runs low, how full each server is.");
    private static final TextKey IQL_BOOKS = TextKey.of("jsc.program_part.iql.books", "Books Online");
    private static final TextKey IQL_BOOKS_ABOUT = TextKey.of("jsc.program_part.iql.books.about",
            "The reference of IQL, a file for each statement, in the Books folder.");
    private static final TextKey IQL_SAMPLES = TextKey.of("jsc.program_part.iql.samples", "Sample database \"ores\"");
    private static final TextKey IQL_SAMPLES_ABOUT = TextKey.of("jsc.program_part.iql.samples.about",
            "A small database to try queries on: the ores of the world and how deep each lies.");

    private static final TextKey STUDIO_CORE = TextKey.of("jsc.program_part.studio.core", "Editor and debugger");
    private static final TextKey STUDIO_CORE_ABOUT = TextKey.of("jsc.program_part.studio.core.about",
            "The studio itself: solutions, the editor and the debugger.");
    private static final TextKey STUDIO_SIGMA = TextKey.of("jsc.program_part.studio.sigma", "Programs in Sigma#");
    private static final TextKey STUDIO_SIGMA_ABOUT = TextKey.of("jsc.program_part.studio.sigma.about",
            "Windows, consoles and services");
    private static final TextKey STUDIO_JOBS = TextKey.of("jsc.program_part.studio.jobs", "Network jobs");
    private static final TextKey STUDIO_JOBS_ABOUT = TextKey.of("jsc.program_part.studio.jobs.about",
            "IQL, Operations and the prompt");
    private static final TextKey STUDIO_BLAZAR = TextKey.of("jsc.program_part.studio.blazar", "Blazar sites");
    private static final TextKey STUDIO_BLAZAR_ABOUT = TextKey.of("jsc.program_part.studio.blazar.about",
            "Pages, forms and a server to try them on");
    private static final TextKey STUDIO_HTTP = TextKey.of("jsc.program_part.studio.http", "HTTP services");
    private static final TextKey STUDIO_HTTP_ABOUT = TextKey.of("jsc.program_part.studio.http.about",
            "APIs other networks can call");
    private static final TextKey STUDIO_PHONES = TextKey.of("jsc.program_part.studio.phones", "Phone apps");
    private static final TextKey STUDIO_PHONES_ABOUT = TextKey.of("jsc.program_part.studio.phones.about",
            "qOS, Droidix and Frames Pocket");
    private static final TextKey STUDIO_GAMES = TextKey.of("jsc.program_part.studio.games", "Games");
    private static final TextKey STUDIO_GAMES_ABOUT = TextKey.of("jsc.program_part.studio.games.about",
            "Sprites, sound and the arcade kit");

    private static final TextKey PROPHET_CORE = TextKey.of("jsc.program_part.prophet.core", "Prophet Database");
    private static final TextKey PROPHET_CORE_ABOUT = TextKey.of("jsc.program_part.prophet.core.about",
            "The engine, its states and its catalogues.");
    private static final TextKey PROPHET_GUARD = TextKey.of("jsc.program_part.prophet.guard", "Data Guard");
    private static final TextKey PROPHET_GUARD_ABOUT = TextKey.of("jsc.program_part.prophet.guard.about",
            "Keeps a standby Mainframe up to date, which takes over with everything the engine knows.");
    private static final TextKey PROPHET_RMAN = TextKey.of("jsc.program_part.prophet.rman", "Recovery Manager");
    private static final TextKey PROPHET_RMAN_ABOUT = TextKey.of("jsc.program_part.prophet.rman.about",
            "Backups that know the engine: a database written out whole and read back.");
    private static final TextKey PROPHET_QUEUING = TextKey.of("jsc.program_part.prophet.queuing", "Advanced Queuing");
    private static final TextKey PROPHET_QUEUING_ABOUT = TextKey.of("jsc.program_part.prophet.queuing.about",
            "Queues of messages between programs, kept by the database.");
    private static final TextKey PROPHET_DEVELOPER = TextKey.of("jsc.program_part.prophet.developer", "IQL Developer");
    private static final TextKey PROPHET_DEVELOPER_ABOUT = TextKey.of("jsc.program_part.prophet.developer.about",
            "The database's studio: its catalogues, worksheets with their plans, and its standby.");

    private static final TextKey YOUR_CORE = TextKey.of("jsc.program_part.youriql.core", "YourIQL Server");
    private static final TextKey YOUR_CORE_ABOUT = TextKey.of("jsc.program_part.youriql.core.about",
            "The engine told what to keep, which works towards it and holds it.");
    private static final TextKey YOUR_VIEWS_ABOUT = TextKey.of("jsc.program_part.youriql.views.about",
            "Queries and scripts kept on the Mainframe and run by name.");
    private static final TextKey YOUR_CONSOLE = TextKey.of("jsc.program_part.youriql.console", "Reactive Console");
    private static final TextKey YOUR_CONSOLE_ABOUT = TextKey.of("jsc.program_part.youriql.console.about",
            "The window where its states are declared and watched.");

    private static final TextKey BORDER_CORE = TextKey.of("jsc.program_part.borderlink.core", "Line carrier");
    private static final TextKey BORDER_CORE_ABOUT = TextKey.of("jsc.program_part.borderlink.core.about",
            "Carries this gateway's long-distance lines and extends the network over them.");
    private static final TextKey BORDER_FEDERATION = TextKey.of("jsc.program_part.borderlink.federation", "Federation");
    private static final TextKey BORDER_FEDERATION_ABOUT = TextKey.of("jsc.program_part.borderlink.federation.about",
            "Joins this network to one that has a Mainframe of its own, and says what each may do.");
    private static final TextKey BORDER_RELAY = TextKey.of("jsc.program_part.borderlink.relay", "Relay");
    private static final TextKey BORDER_RELAY_ABOUT = TextKey.of("jsc.program_part.borderlink.relay.about",
            "Passes what a far network asks on to the networks beyond this one.");

    private static final TextKey LITHO_CORE = TextKey.of("jsc.program_part.lithography.core", "Stations and masks");
    private static final TextKey LITHO_CORE_ABOUT = TextKey.of("jsc.program_part.lithography.core.about",
            "Shows the Lithography Stations linked to this computer and writes their masks.");
    private static final TextKey LITHO_MOULDS = TextKey.of("jsc.program_part.lithography.moulds", "Mould cutting");
    private static final TextKey LITHO_MOULDS_ABOUT = TextKey.of("jsc.program_part.lithography.moulds.about",
            "Cuts the mould of a plastic part at a linked moulding press.");
    private static final TextKey LITHO_FILMS = TextKey.of("jsc.program_part.lithography.films", "Photoplotter films");
    private static final TextKey LITHO_FILMS_ABOUT = TextKey.of("jsc.program_part.lithography.films.about",
            "Prints a board's film at a linked photoplotter.");
    private static final TextKey LITHO_MODELS = TextKey.of("jsc.program_part.lithography.models", "Models in silicon");
    private static final TextKey LITHO_MODELS_ABOUT = TextKey.of("jsc.program_part.lithography.models.about",
            "Writes the mask set of a trained model, for a chip that runs that model and nothing else.");

    private static final Map<String, List<ProgramPart>> PARTS = Map.of(
            AUTODECK, List.of(
                    ProgramPart.needed("program", PROGRAM_FILES, AUTODECK_FILES, 4_096, "ADK.EXE", "ADK.OVL"),
                    ProgramPart.usual(BLOCKS, AUTODECK_BLOCKS, AUTODECK_BLOCKS_ABOUT, 2_560, "BLOCKS.LIB"),
                    ProgramPart.usual(SAMPLES, AUTODECK_SAMPLES, AUTODECK_SAMPLES_ABOUT, 1_024),
                    ProgramPart.extra(ASSIST, AUTODECK_ASSIST, AUTODECK_ASSIST_ABOUT, 512, "ASSIST.DLL")),
            IQL_SERVER, List.of(
                    ProgramPart.needed("engine", IQL_ENGINE, IQL_ENGINE_ABOUT, megabytes(28), "iqlservr.exe",
                            "master.mdf"),
                    ProgramPart.usual(VIEWS, IQL_VIEWS, IQL_VIEWS_ABOUT, megabytes(4), "procs.dll").under("engine"),
                    ProgramPart.usual("tools", IQL_TOOLS, IQL_TOOLS_ABOUT, 0),
                    ProgramPart.usual("studio", IQL_STUDIO, IQL_STUDIO_ABOUT, 0, "ManagementStudio.exe")
                            .under("tools").bringing("jsc:isms"),
                    ProgramPart.usual("insights", IQL_INSIGHTS, IQL_INSIGHTS_ABOUT, 0, "Insights.exe")
                            .under("tools").bringing("jsc:storage_insights"),
                    ProgramPart.extra(BOOKS, IQL_BOOKS, IQL_BOOKS_ABOUT, megabytes(6)),
                    ProgramPart.usual(SAMPLES, IQL_SAMPLES, IQL_SAMPLES_ABOUT, megabytes(2), "ores.mdf")),
            VIRTUAL_STUDIO, List.of(
                    ProgramPart.needed("core", STUDIO_CORE, STUDIO_CORE_ABOUT, megabytes(490), "devenv.exe",
                            "vsdebug.dll"),
                    ProgramPart.usual(SIGMA, STUDIO_SIGMA, STUDIO_SIGMA_ABOUT, megabytes(420), "sgsc.exe",
                            "Designer.dll"),
                    ProgramPart.usual(JOBS, STUDIO_JOBS, STUDIO_JOBS_ABOUT, megabytes(180), "IqlTools.dll"),
                    ProgramPart.extra(BLAZAR, STUDIO_BLAZAR, STUDIO_BLAZAR_ABOUT, megabytes(310), "Blazar.dll"),
                    ProgramPart.extra(HTTP, STUDIO_HTTP, STUDIO_HTTP_ABOUT, megabytes(90), "HttpServices.dll"),
                    ProgramPart.extra(PHONES, STUDIO_PHONES, STUDIO_PHONES_ABOUT, megabytes(640), "Emulator.exe"),
                    ProgramPart.extra(GAMES, STUDIO_GAMES, STUDIO_GAMES_ABOUT, megabytes(260), "ArcadeKit.dll")),
            PROPHET_DATABASE, List.of(
                    ProgramPart.needed("core", PROPHET_CORE, PROPHET_CORE_ABOUT, megabytes(48), "prophet.exe",
                            "system01.dbf"),
                    ProgramPart.usual(DATA_GUARD, PROPHET_GUARD, PROPHET_GUARD_ABOUT, megabytes(8), "dgmgrl.exe")
                            .under("core"),
                    ProgramPart.usual(RMAN, PROPHET_RMAN, PROPHET_RMAN_ABOUT, megabytes(6), "rman.exe").under("core"),
                    ProgramPart.extra(QUEUING, PROPHET_QUEUING, PROPHET_QUEUING_ABOUT, megabytes(4), "aq.dll")
                            .under("core"),
                    ProgramPart.usual("developer", PROPHET_DEVELOPER, PROPHET_DEVELOPER_ABOUT, 0, "sqldev.exe")
                            .bringing("jsc:prophet_developer")),
            YOURIQL, List.of(
                    ProgramPart.needed("core", YOUR_CORE, YOUR_CORE_ABOUT, megabytes(24), "yourd.exe", "ibdata1"),
                    ProgramPart.usual(VIEWS, IQL_VIEWS, YOUR_VIEWS_ABOUT, megabytes(4), "procs.dll").under("core"),
                    ProgramPart.usual("console", YOUR_CONSOLE, YOUR_CONSOLE_ABOUT, 0, "console.exe")
                            .bringing("jsc:prophet_console")),
            BORDERLINK, List.of(
                    ProgramPart.needed("core", BORDER_CORE, BORDER_CORE_ABOUT, megabytes(16), "BORDER.EXE",
                            "WANCARD.DRV"),
                    ProgramPart.usual(FEDERATION, BORDER_FEDERATION, BORDER_FEDERATION_ABOUT, megabytes(6),
                            "FEDERATE.DLL"),
                    ProgramPart.extra(RELAY, BORDER_RELAY, BORDER_RELAY_ABOUT, megabytes(2), "RELAY.DLL")
                            .under(FEDERATION)),
            LITHOGRAPHY, List.of(
                    ProgramPart.needed("core", LITHO_CORE, LITHO_CORE_ABOUT, 1_024, "LITHO.EXE", "MASKS.DAT"),
                    ProgramPart.usual(MOULDS, LITHO_MOULDS, LITHO_MOULDS_ABOUT, 512, "MOULDS.DLL"),
                    ProgramPart.usual(FILMS, LITHO_FILMS, LITHO_FILMS_ABOUT, 256, "FILMS.DLL"),
                    ProgramPart.extra(MODELS, LITHO_MODELS, LITHO_MODELS_ABOUT, 256, "MODELS.DLL")));

    private ProgramParts() {
    }

    /** The parts of that program, in the order its setup lists them; none for a program that goes in whole. */
    public static List<ProgramPart> of(final String programId) {
        return PARTS.getOrDefault(programId, List.of());
    }

    /** The part of that name, or null when the program has none by it. */
    @Nullable
    public static ProgramPart part(final String programId, final String id) {
        for (final ProgramPart part : of(programId)) {
            if (part.id().equals(id)) {
                return part;
            }
        }
        return null;
    }

    /** Every part of it. */
    public static Set<String> whole(final String programId) {
        final Set<String> out = new LinkedHashSet<>();
        of(programId).forEach(part -> out.add(part.id()));
        return out;
    }

    /** What goes in when nobody chooses. */
    public static Set<String> usual(final String programId) {
        final Set<String> out = new LinkedHashSet<>();
        of(programId).stream().filter(ProgramPart::byDefault).forEach(part -> out.add(part.id()));
        return out;
    }

    /**
     * What {@code asked} comes to: the parts the program cannot go without are in whatever was asked, one whose parent
     * stays out stays out with it, and a name the program knows no part by is dropped. In the order the setup lists
     * them.
     */
    public static Set<String> settled(final String programId, final Collection<String> asked) {
        final Set<String> out = new LinkedHashSet<>();
        // A parent is listed before what stands under it, so it is settled by the time its children are looked at.
        for (final ProgramPart part : of(programId)) {
            final boolean wanted = part.required() || asked.contains(part.id());
            if (wanted && (part.parent().isEmpty() || out.contains(part.parent()))) {
                out.add(part.id());
            }
        }
        return out;
    }

    /** What the parts of those names take on the disk together, in kilobytes, the programs they bring aside. */
    public static int sizeKb(final String programId, final Collection<String> parts) {
        return of(programId).stream().filter(part -> parts.contains(part.id())).mapToInt(ProgramPart::sizeKb).sum();
    }

    /** The same in whole megabytes, a part of one counted as one. */
    public static int sizeMb(final String programId, final Collection<String> parts) {
        return (sizeKb(programId, parts) + KB_PER_MB - 1) / KB_PER_MB;
    }

    /** The parts not in {@code parts}, which is how an installed program remembers what it went without. */
    public static Set<String> without(final String programId, final Collection<String> parts) {
        final Set<String> out = whole(programId);
        out.removeAll(parts);
        return out;
    }

    private static int megabytes(final int count) {
        return count * KB_PER_MB;
    }
}
