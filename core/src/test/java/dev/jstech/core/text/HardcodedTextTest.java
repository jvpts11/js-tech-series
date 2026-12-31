/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.text;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;

/**
 * No fixed words a player reads are written into the code.
 *
 * <p>Every sentence a player reads is declared as a {@link TextKey} and translated. Any other fixed text fails the
 * build, except in the files listed as data below, each with the number of pieces it holds and why they are not
 * words to translate: the names of the fictional software, the files of a virtual disk, what a player types.
 *
 * <p>What counts is a string literal that is either handed to something that puts words in front of a player (a
 * screen drawing, a message, a terminal line, the answer a command gives, the label of a button or a checkbox) and
 * has a word in it, two letters or more, or that reads as a sentence, two words or more. What does not count is
 * what is not for a player, or is data on purpose: a log line, an exception's message, an annotation, a sentence's
 * own English where it is declared (a {@code TextKey}, or the name and description something is declared with,
 * {@code .named(...)} and {@code .described(...)} chained on it), and words wrapped in {@code Text.literal}, which
 * is how data is marked so it can be found.
 */
class HardcodedTextTest {

    /** The mods whose text a player reads; the test mod is for development only. */
    private static final Set<String> MODULES = Set.of("core", "computers", "industrial", "space");

    /** Methods that put what they are handed in front of a player. */
    private static final Set<String> SINKS = Set.of("drawString", "drawCenteredString", "drawWordWrap",
            "text", "textS", "textRight", "textCenter", "textSRight", "textSCenter", "textCentered", "textScaled",
            "line", "error", "ok", "fail", "warn", "info", "dim", "accent", "header", "row", "entry", "say", "plain",
            "showBalloon", "raise", "displayClientMessage", "sendSystemMessage", "broadcastSystemMessage",
            "sendConsoleLine", "setTooltip", "withTooltip", "setPlaceholder", "submenu");

    /** The terminal font's own ways of writing a line, which put it in front of a player like any other sink. */
    private static final Set<String> TERMINAL_SINKS = Set.of("draw", "centred", "right");

    /**
     * What a declaration chains on to say its English: a thing's name, a biome's, what it does, a sound's subtitle,
     * and what a manual's chapter, section, entry or manual says, each written to the language file under a key of
     * its own.
     */
    private static final Set<String> DECLARATIONS = Set.of("named", "name", "described", "subtitle", "sectionNamed",
            "titled", "whatItIs", "whatItIsFor", "howToGetIt", "howToUseIt", "whatCanGoWrong", "ifSomethingGoesWrong",
            "paragraph", "subheading", "figure", "picture", "drawing", "table", "tableFrom", "property", "amount",
            "fixed",
            "warning", "define", "steps", "cover", "edition", "about", "note", "callout", "plan", "planPart",
            "planOptional", "scene", "balloon");

    /**
     * The names a manual's entry builder is kept under when part of an entry is declared in a method of its own, as a
     * scene of many blocks is: a declaration made on one is a declaration still.
     */
    private static final Set<String> ENTRY_BUILDERS = Set.of("entry", "page");

    /**
     * What a manual prints exactly as it is written, in every language: a listing's code and a session's prompts,
     * what was typed and what the system answered.
     */
    private static final Set<String> VERBATIM = Set.of("listing", "listingIn", "session", "typed", "answer");

    /**
     * What a cell of a manual's table holds: words written to the language file, or code and a unit's symbol printed
     * as they are.
     */
    private static final Set<String> CELLS = Set.of("words", "code", "amount");

    /** The toolkit's controls whose first words are the label a player reads on them. */
    private static final Set<String> LABELLED = Set.of("Button", "Label", "Checkbox", "Popup");

    /** What reads or writes a map or a tag by key. */
    private static final Set<String> KEY_ACCESSORS = Set.of("get", "getOrDefault", "getString", "getInt", "getLong",
            "getBoolean", "getCompound", "getList", "put", "putString", "putInt", "putLong", "putBoolean", "contains",
            "containsKey", "remove");

    /** A class that is an exception or an error, whose message goes to whoever reads the log. */
    private static final Pattern THROWABLE_CLASS = Pattern.compile("extends\\s+\\w*(Exception|Error)\\b");

    private static final String COMPUTERS = "computers/src/main/java/dev/jstech/computers/";

    private static final String ORIGIN = "the name an Operation's origin is logged under, an identifier of what asked";
    private static final String LOGO = "a product's name and maker, drawn as part of its logo";
    private static final String FIRMWARE = "the name and the maker a board's firmware signs its own setup with";
    private static final String PRESSED = "the names a page's keys go by among themselves, which nobody reads";
    private static final String QUERY = "statements of the query language, which read the same in every language";
    private static final String ANSWERS = "what a query answers in columns of its own, which read the same in every "
            + "language as a database's own answers do, so a query can compare against them";
    private static final String COMMANDS = "commands a player types, or that a program types at the shell";
    private static final String BUILD_LOG = "a data generator's name, for the build log";
    private static final String PRODUCTS = "names of fictional products, systems and makers";
    private static final String COMMIT_WORDS = "the message a commit made without one is kept with, in the repository";
    private static final String FILES = "folder names and the contents of files on a virtual disk";
    private static final String KERNEL_LOG = "what a kernel logs of itself as it comes up, which dmesg prints back:"
            + " no kernel ever logged in anything but its own words";
    private static final String SIGNATURES = "signatures of the programming language's own calls";
    private static final String SAVE_TAG = "the tag a machine's parts are saved under";
    private static final String SETTINGS_FILE = "a settings file's own comments, English like every comment in it";
    private static final String MODPACK_PAGES = "the dumps and the reference written for whoever builds a modpack, "
            + "pages of Markdown and of a website in English as the log and the data formats are, with the files' "
            + "own examples";
    private static final String MCP = "the Model Context Protocol's own words: HTTP's, JSON-RPC's and MCP's errors "
            + "and the server's instructions, which a client reads in English as the protocol is written";
    private static final String MCP_TOOLS = "what the MCP server's tools do and what their arguments are, which an "
            + "agent reads in English as the protocol is written, and the arguments' names";
    private static final String CORE = "core/src/main/java/dev/jstech/core/";
    private static final String DECLARED_WHAT = "what a declared kind or part is, named in the message of the error a "
            + "wrong declaration is refused with, which whoever made the mod reads in the log";
    private static final String MODIFIER_PROBLEMS = "what a datapack's worldgen modifier gets wrong, for the log and the "
            + "structures' dump, which whoever wrote the datapack reads";
    private static final String PARSER_WANTS = "what a model file's parser wanted where the file does not read, the "
            + "message of the exception its helper makes, for whoever reads the log";
    private static final String HTTP_WORDS = "HTTP's own words, its status lines and headers, which every server and"
            + " browser sends in English as the protocol is written";
    private static final String SHAPE_WORDS = "the words a diagram's file keeps what a shape is in, and what the drawings"
            + " a manual shows are filled with";
    private static final String DRAWN_CODE = "the programming language's own words, written into a project's source";
    private static final String BLAZAR_SOURCE = "the library and the classes a Blazar site is built with, in the"
            + " programming language's own words";

    /**
     * The files whose fixed text is data, not words to translate, and how many pieces each holds. The count is exact,
     * so a sentence added next to them is still caught.
     */
    private static final Map<String, Data> DATA = Map.ofEntries(
            data(COMPUTERS + "client/os/ParadoxAutomationPage.java", 5, SHAPE_WORDS),
            data(COMPUTERS + "client/os/ParadoxClassesPage.java", 4, DRAWN_CODE),
            data(COMPUTERS + "client/os/ParadoxExamples.java", 15, SHAPE_WORDS),
            data(COMPUTERS + "client/os/ParadoxHome.java", 3, PRESSED),
            data(COMPUTERS + "client/os/ParadoxNetworkPage.java", 1, SHAPE_WORDS),
            data(COMPUTERS + "client/os/ParadoxPage.java", 2, PRESSED),
            data(COMPUTERS + "client/os/ParadoxPlanPage.java", 11, QUERY),
            data(COMPUTERS + "client/os/ParadoxPlanSide.java", 1, SHAPE_WORDS),
            data(COMPUTERS + "client/os/ParadoxRecent.java", 1, SHAPE_WORDS),
            data(COMPUTERS + "client/os/ParadoxRecipes.java", 1, SHAPE_WORDS),
            data(COMPUTERS + "client/os/ParadoxSendDialog.java", 3, QUERY),
            data(COMPUTERS + "client/os/ParadoxServerDialog.java", 2, QUERY),
            data(COMPUTERS + "client/os/ParadoxTablesPage.java", 2, QUERY),
            data(COMPUTERS + "diagram/Drawing.java", 1, SHAPE_WORDS),
            data(COMPUTERS + "diagram/automation/AutomationJobs.java", 6, QUERY),
            data(COMPUTERS + "diagram/classes/ClassDrawing.java", 4, DRAWN_CODE),
            data(COMPUTERS + "diagram/tables/TableDrawing.java", 6, QUERY),
            data(COMPUTERS + "program/install/ArchSteps.java", 1, FILES),
            data(COMPUTERS + "program/install/LiveInstallState.java", 1, PRODUCTS),
            data(COMPUTERS + "program/install/PartedTool.java", 1, "the two answers parted takes, as it writes them"),
            data(CORE + "datagen/FormedShapeProvider.java", 2, DECLARED_WHAT),
            data(CORE + "datagen/OtherModsPartsProvider.java", 1, BUILD_LOG),
            data(CORE + "jstechseries/energy/PortableEnergyInterfaces.java", 2,
                    "blocks' names in English, which the language file is written from"),
            data(COMPUTERS + "operation/MoveLabels.java", 4, ORIGIN),
            data(COMPUTERS + "engine/prophet/ProphetEngine.java", 1, ORIGIN),
            data(COMPUTERS + "client/BootSplashArt.java", 6, LOGO),
            data(COMPUTERS + "client/DiskCheckArt.java", 1, PRODUCTS),
            data(COMPUTERS + "client/CrashScreen.java", 3, "a kernel's own words on its console, and the one line"
                    + " the crash page's code carries, the same in every language"),
            data(COMPUTERS + "client/DesktopSplashArt.java", 2, LOGO),
            data(COMPUTERS + "client/portable/StorePreviews.java", 5,
                    "the songs a store's page shows playing, and who wrote them"),
            data(COMPUTERS + "client/os/ChromoAboutPage.java", 1, PRESSED),
            data(COMPUTERS + "client/os/LunaSettings.java", 2, PRESSED),
            data(COMPUTERS + "client/os/SettingsContents.java", 5, PRESSED),
            data(COMPUTERS + "client/os/EditorExamples.java", 6,
                    "the notes a manual's picture shows an editor with, and the files they are in"),
            data(COMPUTERS + "client/os/KnotHubCode.java", 2, COMMANDS),
            data(COMPUTERS + "database/EngineVoice.java", 14, QUERY),
            data(COMPUTERS + "client/os/DbScripts.java", 5, QUERY),
            data(COMPUTERS + "client/os/NextgrePlanPage.java", 1, QUERY),
            data(COMPUTERS + "client/os/NextgreStudioApp.java", 9, QUERY),
            data(COMPUTERS + "client/os/YourIqlAdminPage.java", 3, QUERY),
            data(COMPUTERS + "client/os/YourIqlWorkbenchApp.java", 6, QUERY),
            data(COMPUTERS + "gui/SettingsOutline.java", 294, PRESSED),
            data(COMPUTERS + "client/os/CdeSplashArt.java", 1, LOGO),
            data(COMPUTERS + "client/os/XSplashArt.java", 2, LOGO),
            data(COMPUTERS + "client/MaintenanceTerminalTab.java", 3, QUERY),
            data(COMPUTERS + "client/firmware/BootConsoleFace.java", 9, COMMANDS + ", at the console of a Hyperdome"),
            data(COMPUTERS + "client/firmware/AdvancedFace.java", 1, FIRMWARE),
            data(COMPUTERS + "client/firmware/LegacyFace.java", 1, FIRMWARE),
            data(COMPUTERS + "client/firmware/StandardFace.java", 2, FIRMWARE + ", and a unit's symbol"),
            data(COMPUTERS + "client/firmware/TransitionFace.java", 2, FIRMWARE),
            data(COMPUTERS + "client/firmware/VintageFace.java", 2, FIRMWARE),
            data(COMPUTERS + "client/os/IsmsTemplates.java", 33,
                    QUERY + ": the studio's templates, the statements its explorer writes, and its reference"),
            data(COMPUTERS + "client/os/IsmsDatabaseDialogs.java", 2,
                    QUERY + ": the CREATE DATABASE the studio's New Database writes for its Script"),
            data(COMPUTERS + "client/os/ProphetDeveloperApp.java", 22,
                    QUERY + ": the Prophet Database's statements its studio writes and runs, and the open modes its"
                            + " catalogues answer with"),
            data(COMPUTERS + "engine/prophet/ProphetVectors.java", 2,
                    QUERY + ": SHOW VECTOR INDEXES and the columns it answers with"),
            data(COMPUTERS + "program/iql/query/QueryEvaluator.java", 1, ANSWERS),
            data(COMPUTERS + "ai/ItemVectors.java", 3, ANSWERS + ": what made two items alike"),
            data(COMPUTERS + "program/iql/IqlAiStatement.java", 6,
                    QUERY + ": the AI's statements as the Operations log keeps them"),
            data(COMPUTERS + "machine/OperationsCalls.java", 9,
                    QUERY + ": the statements the Sigma calls run"),
            data(COMPUTERS + "machine/IqlRequests.java", 2,
                    QUERY + ": what an EXPORT asks of its table, and the note of what a RETRY tried again"),
            data(COMPUTERS + "operation/OperationStatements.java", 1,
                    QUERY + ": the note of what a RETRY tried again"),
            data(COMPUTERS + "program/iql/IqlParser.java", 6,
                    QUERY + ": the clauses an error names, and AI Slop as a DELETE may write it"),
            data(COMPUTERS + "integration/ForeignRequests.java", 1, "the names of the mods whose networks join ours"),
            data(COMPUTERS + "souk/SoukService.java", 1, HTTP_WORDS),
            data(COMPUTERS + "teracoin/ValidatorKeys.java", 1, FILES),
            data(COMPUTERS + "neural/InferOperation.java", 1, ORIGIN + ": AI Slop, where an INFER's misses came from"),
            data(COMPUTERS + "neural/AiStatements.java", 2,
                    QUERY + ": what a SAMPLE reads that is no item, and what a TRAIN on it teaches"),
            data(COMPUTERS + "operation/payload/neural/NeuralPayloads.java", 1, ORIGIN),
            data(COMPUTERS + "ai/ModelFile.java", 1, FILES),
            data(COMPUTERS + "ai/DatasetFile.java", 1, FILES),
            data(COMPUTERS + "ai/CheckpointFile.java", 1, FILES),
            data(COMPUTERS + "chain/ChainChips.java", 1,
                    "the English name a whole-wafer die is declared with, as the other dies are with named"),
            data(COMPUTERS + "database/DatabaseFiles.java", 2,
                    "the folders each engine keeps its files in on Frames, as its original installs them"),
            data(COMPUTERS + "database/RowRunner.java", 4,
                    QUERY + ": the statement a refusal names, as it was written"),
            data(COMPUTERS + "database/SystemTables.java", 11,
                    QUERY + ": the types, keys and DNS record kinds the system tables describe themselves by"),
            data(COMPUTERS + "contraption/ContraptionSigma.java", 22, "a contraption's rules written as a script, in the"
                    + " language's own code"),
            data(COMPUTERS + "diagram/DataModel.java", 9, QUERY),
            data(COMPUTERS + "engine/QueryPlan.java", 1, QUERY + ": a plan's steps, as an engine names them"),
            data(COMPUTERS + "engine/prophet/IProphetCommand.java", 4, QUERY),
            data(COMPUTERS + "autodeck/AdkAssist.java", 2, "the words Assist reads in a sentence, English as the"
                    + " sentences it is told are"),
            data(COMPUTERS + "autodeck/AdkCommands.java", 1, COMMANDS),
            data(COMPUTERS + "autodeck/AdkFile.java", 1, FILES + ": a drawing file's first line"),
            data(COMPUTERS + "client/os/AutopilotStart.java", 3, "what Autopilot is asked when its suggestion is"
                    + " pressed, in the English it reads"),
            data(COMPUTERS + "client/os/FramesAutopilot.java", 1, "the question about a file put to Autopilot, in the"
                    + " English it reads"),
            data(COMPUTERS + "client/os/ServerTasksApp.java", 1, COMMANDS),
            data(COMPUTERS + "internet/web/PageDresser.java", 1, "the style every browser starts a page with, in the"
                    + " language of style sheets"),
            data(COMPUTERS + "client/os/AutodeckApp.java", 1, FILES + ": the bill of materials' file name"),
            data(COMPUTERS + "client/os/AutodeckChrome.java", 2, COMMANDS),
            data(COMPUTERS + "engine/prophet/PlIql.java", 1, QUERY + ": the network's own procedure PL/IQL becomes"),
            data(COMPUTERS + "engine/prophet/ProphetEnterprise.java", 1,
                    QUERY + ": a blockchain table's CREATE TABLE as the network runs it"),
            data(COMPUTERS + "engine/prophet/ProphetFeature.java", 6,
                    "the names of the Prophet Database's features, as its maker names them"),
            data(COMPUTERS + "operation/payload/OperationRecord.java", 4,
                    QUERY + ": the statement an Operation a click made reads as"),
            data(COMPUTERS + "os/fs/DatabaseFile.java", 1, FILES),
            data(COMPUTERS + "program/iql/ConnectionString.java", 3,
                    "the keys of a connection string, as programs write them"),
            data(COMPUTERS + "operation/payload/terminal/TerminalPayloads.java", 3, QUERY),
            data(COMPUTERS + "engine/nextgre/NextgreStatement.java", 5, QUERY + ": the hints of NextgreIQL's dialect"),
            data(COMPUTERS + "engine/nextgre/NextgreEngine.java", 1, QUERY + ": a short QUERY written out in full"),
            data(COMPUTERS + "bus/BusScript.java", 15,
                    QUERY + ", writing a bus's or a router's settings as software sets them"),
            data(COMPUTERS + "crafting/InterfaceScript.java", 3,
                    QUERY + ", writing a Crafting Interface's settings as software sets them"),
            data(COMPUTERS + "program/RedstoneScript.java", 1,
                    QUERY + ", writing a Redstone Interface's setting as software sets it"),
            data(COMPUTERS + "program/UplinkScript.java", 3,
                    QUERY + ", writing what a Logistics Uplink's window does as software does it"),
            data(COMPUTERS + "client/os/CodeWorkspace.java", 3, "lines of code a stub is written with"),
            data(COMPUTERS + "client/os/DeskFiles.java", 1, PRODUCTS),
            data(COMPUTERS + "client/os/FilesApp.java", 3, PRODUCTS + ", and the names of a picture's example files"),
            data(COMPUTERS + "client/os/ExposureApp.java", 4, COMMANDS + ", and the folder a build goes into"),
            data(COMPUTERS + "client/os/VirtualStudioApp.java", 3, "the studio's own name"),
            data(COMPUTERS + "client/os/VirtualStudioBuild.java", 7, COMMANDS),
            data(COMPUTERS + "client/os/ProgramNames.java", 2, PRODUCTS + ": what a program answers to at Run"),
            data(COMPUTERS + "client/os/NetworkManagerApp.java", 2,
                    "the names players gave their phones, on the network a manual pictures"),
            data(COMPUTERS + "client/os/VirtualStudioCodeApp.java", 8, COMMANDS + "; and the editor's own name"),
            data(COMPUTERS + "client/os/VirtualStudioLoader.java", 1, FILES),
            data(COMPUTERS + "machine/ExternalCalls.java", 2, "the names of other mods, which are names in every"
                    + " language"),
            data(COMPUTERS + "machine/KernelHooks.java", 6, "the keys of a PC's keyboard, row by row, as its key"
                    + " codes number them"),
            data(COMPUTERS + "machine/MachineListing.java", 1, FILES),
            data(COMPUTERS + "machine/SystemImage.java", 1, FILES),
            data(COMPUTERS + "os/SystemdUnits.java", 8, "what systemd says of a unit, its description as the unit's"
                    + " file writes it"),
            data(COMPUTERS + "os/edit/project/SystemPartsTemplate.java", 16, "the source files a new system starts"
                    + " with"),
            data(COMPUTERS + "program/cli/SwapCommands.java", 6, "swapctl's columns, in its own words"),
            data(COMPUTERS + "program/cli/SystemPartsBuild.java", 1, FILES),
            data(COMPUTERS + "program/cli/SystemdCommands.java", 19, "systemctl's columns, the states of a unit and"
                    + " the words of its own commands, in its own words"),
            data(COMPUTERS + "sigma/KernelPrelude.java", 2, "the library a kernel is built with, in the language's"
                    + " own code"),
            data(COMPUTERS + "sigma/PhonePrelude.java", 2, "the library an app for a telephone is built with, in the"
                    + " language's own code"),
            data(COMPUTERS + "audio/SoundfoundryPlaylists.java", 1,
                    FILES + ": the liked songs' playlist, whose name is translated where it is shown"),
            data(COMPUTERS + "audio/SoundfoundryCovers.java", 1,
                    "the name of the covers' worker thread, which only a thread dump shows"),
            data(COMPUTERS + "hardware/IsaSpec.java", 1,
                    "the kind of thing an exception's message names when an id has no namespace"),
            data(COMPUTERS + "hardware/ExpansionCardKind.java", 2, DECLARED_WHAT),
            data(COMPUTERS + "hardware/FormFactor.java", 2, DECLARED_WHAT),
            data(COMPUTERS + "hardware/PcieGeneration.java", 2, DECLARED_WHAT),
            data(COMPUTERS + "hardware/RamGeneration.java", 2, DECLARED_WHAT),
            data(COMPUTERS + "hardware/HardwareCodecs.java", 4, DECLARED_WHAT),
            data(COMPUTERS + "registry/HardwareRegistry.java", 7, DECLARED_WHAT),
            data(COMPUTERS + "scripting/ScriptedHardware.java", 18, DECLARED_WHAT
                    + ", from a modpack's startup script"),
            data(COMPUTERS + "blockentity/AbstractComputerBlockEntity.java", 1, SAVE_TAG),
            data(COMPUTERS + "blockentity/AbstractCabinetComputerBlockEntity.java", 1, SAVE_TAG),
            data(COMPUTERS + "blockentity/UpsNotices.java", 2, "what the Unixes' UPS daemon broadcasts on every"
                    + " terminal, in its own words, as no daemon ever printed in anything but its own"),
            data(COMPUTERS + "client/os/ItemCategories.java", 13,
                    "a category's id, which a saved filter keeps; what it reads as is translated"),
            data(COMPUTERS + "client/os/TtyChrome.java", 1, "the mode line of a period editor, as the editor drew it"),
            data(COMPUTERS + "client/theme/MonitorFrameStyle.java", 1, "a monitor's model name on its bezel"),
            data(COMPUTERS + "HardwareItems.java", 17,
                    "the codenames of real chips (Santa Rosa, Summit Ridge, Storm Peak) and the name of the graphics"
                            + " on a chip's die, which are names in every language"),
            data(COMPUTERS + "ExaProcessors.java", 44,
                    "the codenames of the Exa's chips (Nova Lake-S, Diamond Rapids), which are names in every"
                            + " language"),
            data(COMPUTERS + "portable/MobileCatalogue.java", 277,
                    "the names of the notebooks' soldered processors and graphics (Integra Pentix M 1.6, Envya Vertex"
                            + " RTX 4090 Laptop) and of the graphics on a processor's die, which are names in every"
                            + " language"),
            data(COMPUTERS + "notebook/NotebookCatalogue.java", 256,
                    "the names of the notebooks (IMB ThinkPack T40), of the processors and graphics soldered in them"
                            + " and the maker's word printed under their glass, which are names in every language"),
            data(COMPUTERS + "datagen/recipe/NotebookRecipeTable.java", 938,
                    "the ids of the items a notebook's recipe takes and of the era whose bench makes it, which the"
                            + " data generator looks up"),
            data(COMPUTERS + "block/NotebookDock.java", 4,
                    "the English names the docks' blocks are declared with, which go to the language file as any"
                            + " block's name does"),
            data(COMPUTERS + "hardware/IsaTranslators.java", 2,
                    "the names of the Itanic's x86 emulation (IA-32 Execution Layer), which are names in every"
                            + " language"),
            data(COMPUTERS + "hardware/Microarchitectures.java", 38,
                    "the names of chip designs (Sandy Bridge, Ada Lovelace), which are names in every language"),
            data("core/src/main/java/dev/jstech/core/datagen/advancement/ConditionalAdvancementProvider.java", 1,
                    BUILD_LOG),
            data(COMPUTERS + "hardware/StorageTier.java", 3, PRODUCTS),
            data(COMPUTERS + "hardware/QuinceBoards.java", 17, PRODUCTS),
            data(COMPUTERS + "integration/jei/JscJeiPlugin.java", 1, "a description for the log"),
            data(COMPUTERS + "machine/MachinePrograms.java", 1, "a word for the log"),
            data(COMPUTERS + "machine/PortsTree.java", 2, FILES),
            data(COMPUTERS + "machine/SourceChains.java", 14, "build flags, as a source build prints and reads them"),
            data(COMPUTERS + "os/Branding.java", 15, PRODUCTS),
            data(COMPUTERS + "os/HardwareMaker.java", 6, PRODUCTS),
            data(COMPUTERS + "os/HouseMarks.java", 3, PRODUCTS),
            data(COMPUTERS + "os/boot/BootLines.java", 5, KERNEL_LOG),
            data(COMPUTERS + "os/boot/DiskCheck.java", 59, "what fsck prints as it checks a disk after a sudden"
                    + " shutdown: no fsck ever printed in anything but its own words"),
            data(COMPUTERS + "os/boot/BsdBootLines.java", 3, KERNEL_LOG),
            data(COMPUTERS + "os/boot/OpenBsdBootLines.java", 11, KERNEL_LOG),
            data(COMPUTERS + "os/boot/SysVBootLines.java", 3, KERNEL_LOG),
            data(COMPUTERS + "client/BootMenuScreen.java", 1, "what OpenBSD's boot program prints of the machine and"
                    + " of itself: no boot program ever printed in anything but its own words"),
            data(COMPUTERS + "os/crash/CrashPages.java", 135, "what a kernel prints as it panics, and where a"
                    + " crashed system says it failed: no kernel ever printed them in anything but its own words"),
            data(COMPUTERS + "os/crash/Debugger.java", 5, "the kernel debugger's commands and what it answers: no"
                    + " debugger ever answered in anything but its own words"),
            data(COMPUTERS + "program/cli/OpenBsdCommands.java", 25, "what OpenBSD's tools print: rc's (ok), the line"
                    + " syspatch fetches with, pf's rules and counters, doas's rule, and netstat's and bioctl's"
                    + " columns: no OpenBSD tool ever printed in anything but its own words"),
            data(COMPUTERS + "program/cli/DiskToolCommands.java", 27, "what the disk tools print, lsblk's and gpart's"
                    + " columns, OpenBSD's fdisk and disklabel, and mke2fs's banner: no such tool ever printed in"
                    + " anything but its own words"),
            data(COMPUTERS + "program/cli/LiveInstallCommands.java", 2, "what may follow a live medium's command on its"
                    + " line, which Tab reads to finish a word and nobody is shown"),
            data(COMPUTERS + "program/cli/tab/MachineNames.java", 1, "a blank of a command's usage, by the name the"
                    + " usage gives it"),
            data(COMPUTERS + "os/disk/PartitionNames.java", 15, "the names of partition types as fdisk prints them,"
                    + " the same in every language"),
            data(COMPUTERS + "program/install/LiveDisks.java", 2, "the names of partition types as fdisk prints"
                    + " them, the same in every language"),
            data(COMPUTERS + "program/cli/CliTexts.java", 1, COMMANDS),
            data(COMPUTERS + "os/service/ServiceFiles.java", 1, FILES + ": a line of an OpenRC script"),
            data(COMPUTERS + "program/cli/DiskpartProcess.java", 5, "diskpart's columns and its progress line, in"
                    + " its own words"),
            data(COMPUTERS + "program/cli/DosFdiskProcess.java", 2, "the partition types FDISK lists, in its own"
                    + " words"),
            data(COMPUTERS + "program/cli/SnapshotCommands.java", 15, COMMANDS + "; the subvolumes a btrfs installer"
                    + " lays out, and zpool's states, in its own words"),
            data(COMPUTERS + "os/defrag/FsckLines.java", 52, "what fsck prints as it repairs a corrupted disk: no"
                    + " fsck ever printed in anything but its own words"),
            data(COMPUTERS + "os/KernelNames.java", 8, "kernel names as a system reports them, and the files a"
                    + " system starts from"),
            data(COMPUTERS + "os/OsBootstrap.java", 23, PRODUCTS),
            data(COMPUTERS + "os/OsRegistry.java", 2, "the kind of entry a registration names in the log"),
            data(COMPUTERS + "os/SoftwareHouse.java", 78, PRODUCTS),
            data(COMPUTERS + "os/FileSystemType.java", 1, PRODUCTS),
            data(COMPUTERS + "os/UnixTree.java", 10, FILES),
            data(COMPUTERS + "os/FramesTree.java", 28, FILES + ", and the two files Frames 95 starts by"),
            data(COMPUTERS + "program/install/LiveFiles.java", 2, FILES + ": a long listing's modes and owners, as"
                    + " ls prints them on any system"),
            data(COMPUTERS + "machine/ProgramSettingsService.java", 1, FILES),
            data(COMPUTERS + "machine/SettingsFormat.java", 1, "the header of a property list, as Quince OS X"
                    + " writes one whatever the language"),
            data(COMPUTERS + "teracoin/Printer3DModel.java", 1, PRODUCTS),
            data(COMPUTERS + "teracoin/WalletFiles.java", 1, FILES),
            data(COMPUTERS + "os/boot/SystemIntegrity.java", 2, FILES + ", and what NonStop's loader prints when its"
                    + " image is gone"),
            data(COMPUTERS + "os/install/InstallerStyle.java", 1, FILES),
            data(COMPUTERS + "client/os/QuinceArt.java", 10, "small pictures drawn in characters"),
            data(COMPUTERS + "wireless/WirelessStandard.java", 4,
                    "the names of the Wi-Fi standards, which are names in every language"),
            data(COMPUTERS + "os/edit/NanoWords.java", 1, "an editor's name and version on its title row"),
            data(COMPUTERS + "os/edit/project/ProjectTemplate.java", 18,
                    "the source files a new project starts with, and the systems it is for"),
            data(COMPUTERS + "os/fs/InstallerLayout.java", 33, FILES),
            data(COMPUTERS + "os/fs/McDosTree.java", 7, FILES),
            data(COMPUTERS + "os/fs/ProgramFilesProjection.java", 13, FILES),
            data(COMPUTERS + "os/fs/SettingsFiles.java", 12, FILES + ": what a Unix keeps under /etc, as it is"),
            data(COMPUTERS + "os/fs/SystemTree.java", 15, FILES),
            data(COMPUTERS + "os/fs/TrashFolder.java", 1, FILES),
            data(COMPUTERS + "wireless/NetworkWifi.java", 2,
                    "the name a network's Wi-Fi goes by until its players name it, as a router's own does"),
            data(COMPUTERS + "program/KnotRepository.java", 2, "a revision's message as the repository stores it"),
            data(COMPUTERS + "program/cli/ConsoleGreeting.java", 25, PRODUCTS
                    + ", the pattern of the date a login line gives, and the systems' login lines in their own words"),
            data(COMPUTERS + "program/cli/DeviceCommands.java", 19,
                    "the PCI classes and the words of the device tools, which read the same in every language"),
            data(COMPUTERS + "program/cli/ICliFiles.java", 1, COMMANDS),
            data(COMPUTERS + "program/cli/ICliProcesses.java", 2, COMMANDS),
            data(COMPUTERS + "program/cli/ICliRemote.java", 3, COMMANDS),
            data(COMPUTERS + "program/cli/MachineFacts.java", 5, COMMANDS),
            data(COMPUTERS + "program/cli/interac/InteracCommand.java", 2, COMMANDS),
            data(COMPUTERS + "program/cli/ScreenfetchLogos.java", 26, "logos drawn in characters"),
            data(COMPUTERS + "sigma/LanguageLevel.java", 1, PRODUCTS),
            data("industrial/src/main/java/dev/jstech/industrial/integration/computers/MachineMonitor.java", 2,
                    PRODUCTS),
            data("space/src/main/java/dev/jstech/space/api/RocketKit.java", 5, "what is wrong with a rocket kit, in"
                    + " the error its data pack's file or its declaration is refused with, which its maker reads in"
                    + " the log"),
            data(COMPUTERS + "sigma/edit/SigmaCompletions.java", 3,
                    "the marks for who declares a candidate, which are never drawn"),
            data(COMPUTERS + "sigma/sem/BareFunctions.java", 69, SIGNATURES),
            data(COMPUTERS + "sigma/SigmaVersions.java", 32, SIGNATURES + ", keyed by the version they came in"),
            data(COMPUTERS + "vm/program/NumberFunctions.java", 4, SIGNATURES),
            data(COMPUTERS + "vm/program/Values.java", 2, "the names of the language's own types, as a value reads"),
            data(COMPUTERS + "vm/system/SystemApi.java", 2, SIGNATURES),
            data(COMPUTERS + "machine/IqlCalls.java", 1, SIGNATURES),
            data("core/src/main/java/dev/jstech/core/config/ConfigValidator.java", 13,
                    "why a configuration value was set aside, written to the log"),
            data("core/src/main/java/dev/jstech/core/config/ConfigKey.java", 1, SETTINGS_FILE),
            data(CORE + "jstechseries/operation/OperationDispatch.java", 1,
                    "a line for the log, when nobody gives the dispatcher a log of its own"),
            data("core/src/main/java/dev/jstech/core/font/CoreFonts.java", 4,
                    "a font's licence and who made it, named as its makers name them"),
            data("core/src/main/java/dev/jstech/core/optional/OptionalDependencyCheck.java", 3,
                    "what a mod's own test reports of an import in the wrong place, for its developer"),
            data("core/src/main/java/dev/jstech/core/gui/style/StyleFile.java", 3,
                    "why a style file is refused, written to the log for the resource pack's maker"),
            data("core/src/main/java/dev/jstech/core/client/gui/style/Styles.java", 1,
                    "what is wrong in the game's own style as a resource pack has it, written to the log"),
            data("core/src/main/java/dev/jstech/core/datagen/StaysPutTagsProvider.java", 1, BUILD_LOG),
            data("core/src/main/java/dev/jstech/core/gui/style/StyleFiles.java", 7,
                    "what is wrong in the styles the resource packs bring, written to the log for their makers"),
            data("core/src/main/java/dev/jstech/core/diagnostic/DiagnosticReports.java", 16,
                    "the diagnostic file and the crash report's section, written in English for whoever reads a bug "
                            + "report, as the log is"),
            data("core/src/main/java/dev/jstech/core/protection/ProtectionCommands.java", 12,
                    "the list of permissions written for a server's administrator, LuckPerms' console commands as "
                            + "LuckPerms reads them, and the pattern of the audit log's dates"),
            data("core/src/main/java/dev/jstech/core/model/FbxParser.java", 1,
                    "the words every binary FBX file starts with, by which it is told from one in text"),
            data("core/src/main/java/dev/jstech/core/model/FbxReader.java", 4,
                    "the names FBX gives a model's own properties, which every exporter writes as they are"),
            data("core/src/main/java/dev/jstech/core/model/StepFile.java", 7, PARSER_WANTS),
            data("core/src/main/java/dev/jstech/core/model/UsdaParser.java", 8, PARSER_WANTS),
            data("core/src/main/java/dev/jstech/core/model/ModelShaping.java", 4,
                    "what keeps a model from the triangles it says, which the data run stops with for the mod's "
                            + "maker"),
            data("core/src/main/java/dev/jstech/core/guide/GuideSite.java", 32,
                    "a manual's website: its pages' markup, its search's script and its style sheet, which a browser "
                            + "reads; every word on its pages comes from the manual's keys"),
            data("core/src/main/java/dev/jstech/core/modpack/ModpackDumps.java", 8, MODPACK_PAGES),
            data("core/src/main/java/dev/jstech/core/modpack/ReferenceSite.java", 8, MODPACK_PAGES),
            data("core/src/main/java/dev/jstech/core/modpack/References.java", 27, MODPACK_PAGES),
            data(CORE + "worldgen/structure/StructureReport.java", 11, MODPACK_PAGES),
            data(CORE + "worldgen/modify/DensityFunctionModifier.java", 1, MODIFIER_PROBLEMS),
            data(CORE + "worldgen/modify/StructureSetModifier.java", 3, MODIFIER_PROBLEMS),
            data(CORE + "developer/mcp/McpHttp.java", 29, MCP),
            data(CORE + "developer/mcp/McpGuard.java", 10, MCP),
            data(CORE + "developer/mcp/McpToolsPage.java", 22, "the page of the MCP servers' tools: its markup, its "
                    + "style and the words round the tools' own, which a developer reads in English as the tools "
                    + "are written"),
            data(CORE + "diagnostic/DiagnosticPage.java", 7, "the page beside a diagnostic file: its markup, its "
                    + "search's script, its style and the words its lines are marked by; every line it shows is "
                    + "the file's own"),
            data(CORE + "script/ScriptTypings.java", 10, "TypeScript declarations an editor reads to complete "
                    + "scripts with, and the comment that heads their file"),
            data(CORE + "developer/mcp/JsonRpc.java", 7, MCP),
            data(CORE + "developer/mcp/McpProtocol.java", 8, MCP),
            data(CORE + "developer/mcp/McpServer.java", 2, "the name of the MCP server's thread, which only a "
                    + "thread dump shows, and a header's name"),
            data(CORE + "developer/mcp/WorldTools.java", 47, MCP_TOOLS),
            data(CORE + "developer/mcp/CoreTools.java", 39, MCP_TOOLS),
            data(CORE + "developer/mcp/McpHold.java", 7, MCP_TOOLS),
            data(CORE + "client/studio/StudioMcpTools.java", 18, MCP_TOOLS),
            data(CORE + "client/mcp/PlaySeeing.java", 25, MCP_TOOLS),
            data(CORE + "client/mcp/PlayScene.java", 6, MCP_TOOLS),
            data(CORE + "client/mcp/PlayPlaces.java", 9, MCP_TOOLS),
            data(CORE + "client/mcp/PlayActing.java", 96, MCP_TOOLS),
            data(CORE + "client/mcp/PlayWorld.java", 22, MCP_TOOLS),
            data(CORE + "client/mcp/PlayWaiting.java", 22, MCP_TOOLS),
            data(CORE + "client/mcp/PlaySurvey.java", 8, MCP_TOOLS),
            data(CORE + "client/mcp/PlayRecipes.java", 10, MCP_TOOLS),
            data(COMPUTERS + "client/InstallerCalamares.java", 7, FILES
                    + ": the boot loader's name and the NixOS configuration file the installer writes"),
            data(COMPUTERS + "client/os/ChimeApp.java", 2, COMMANDS + ": the D scripts Chime runs for its traces"),
            data(COMPUTERS + "client/os/FramerConfigApp.java", 1, FILES + ": the extension of a Frames program's file"),
            data(COMPUTERS + "client/os/GlancePlusApp.java", 1, "the pattern of a row of the process list"),
            data(COMPUTERS + "client/os/HelmsmanDashboardApp.java", 1, "a node's role as the cluster names it"),
            data(COMPUTERS + "client/os/HyperDeckApp.java", 9,
                    "the script a new Order more button starts with, in HyperDeck's own language"),
            data(COMPUTERS + "client/os/ProcessTableView.java", 1, "the name the system gives its idle process"),
            data(COMPUTERS + "client/os/QuartzPressApp.java", 1, "the printer's point, written the same everywhere"),
            data(COMPUTERS + "client/os/SunRayAdminApp.java", 1, PRODUCTS),
            data(COMPUTERS + "client/os/SunWebBrowser.java", 1, "the scheme of the console's address"),
            data(COMPUTERS + "client/os/SigmaWords.java", 5, "what a window of a player's program shows, told in words"
                    + " to an agent that looks at it, which reads English as its tools are written"),
            data(COMPUTERS + "integration/ItemVariants.java", 1, "what tells one version of an item from another in a"
                    + " recipe viewer's own index, which nobody is shown"),
            data(COMPUTERS + "internet/SearchPages.java", 1, "the marks of a page of HTML"),
            data(COMPUTERS + "internet/web/PlainSite.java", 11, "the marks and the style of a page of HTML"),
            data(COMPUTERS + "internet/web/SiteWords.java", 2, "the tag a sentence of a site's stands in"),
            data(COMPUTERS + "machine/WebSearch.java", 1, HTTP_WORDS + ": an answer's header"),
            data(COMPUTERS + "os/journal/FramesEvent.java", 1, "the name a Frames' own service files its events under,"
                    + " the same in every language"),
            data(COMPUTERS + "program/cli/JournalCommands.java", 4, "what journalctl and last print of a start and a"
                    + " session, in their own words"),
            data(COMPUTERS + "program/cli/SigmaCommands.java", 1, COMMANDS),
            data(CORE + "unify/RemovalList.java", 11, "what a list of copies to take out says of itself at its top and"
                    + " what is wrong with a line of it, for the log, read by whoever makes a modpack"),
            data(COMPUTERS + "client/os/VmConsoleApp.java", 5, PRODUCTS
                    + ", and what the guests' firmware prints: no firmware ever printed in anything but its own words"),
            data(COMPUTERS + "hardware/X86Level.java", 1, FILES + ": the head of pacman's settings file"),
            data(COMPUTERS + "operation/payload/desktop/SettingsSnapshots.java", 1, PRODUCTS),
            data(COMPUTERS + "os/nix/NixActivation.java", 1, "the name NixOS gives a rule of the firewall"),
            data(COMPUTERS + "os/nix/NixGenerations.java", 2, FILES
                    + ": a generation's boot entry as systemd-boot names it"),
            data(COMPUTERS + "os/nix/NixMachine.java", 2, QUERY + ", and a folder's path"),
            data(COMPUTERS + "os/nix/NixOptions.java", 5, "the kinds of value as Nix itself names them"),
            data(COMPUTERS + "os/nix/NixWriter.java", 24, FILES
                    + ": the NixOS configuration file with its comments, English like every comment in a file"),
            data(COMPUTERS + "os/autopilot/Autopilot.java", 3, FILES),
            data(COMPUTERS + "os/autopilot/AutopilotIntents.java", 19,
                    COMMANDS + ": what a player asks Autopilot, by the words it listens for"),
            data(COMPUTERS + "os/boot/NetBsdBootLines.java", 12, KERNEL_LOG),
            data(COMPUTERS + "os/boot/PkUxBootLines.java", 18, KERNEL_LOG),
            data(COMPUTERS + "os/boot/SolarixBootLines.java", 8, KERNEL_LOG),
            data(COMPUTERS + "os/courier/Courier.java", 4, "the headings of a play's output, in Courier's own words"),
            data(COMPUTERS + "os/crash/UnixPanics.java", 68,
                    "what a kernel prints as it panics: no kernel ever printed them in anything but its own words"),
            data(COMPUTERS + "os/framer/FramerPrograms.java", 1, PRODUCTS),
            data(COMPUTERS + "os/harbor/HarborImages.java", 14,
                    "what the images' programs write to their logs, in their own words"),
            data(COMPUTERS + "os/hyper/HyperScript.java", 13,
                    "the words of HyperDeck's scripting language, which read the same in every language"),
            data(COMPUTERS + "os/press/PressDocument.java", 1, "the words a new publication starts with"),
            data(COMPUTERS + "os/proc/ProcessRosters.java", 158,
                    "the names and descriptions the systems give their own processes, and the accounts they run as"),
            data(COMPUTERS + "os/proc/ProcessTable.java", 8, "the names the systems give their own processes"),
            data(COMPUTERS + "os/virt/Hypervisor.java", 2, PRODUCTS + ", and the processes a guest runs as"),
            data(COMPUTERS + "program/ServerCliComputer.java", 3, COMMANDS + ", and cmviewcl's columns"),
            data(COMPUTERS + "program/cli/GlanceCommands.java", 11,
                    "what glance prints, its bars and columns: no glance ever printed in anything but its own words"),
            data(COMPUTERS + "os/StartFolder.java", 4, PRODUCTS + ": the folders their programs stand in"),
            data(COMPUTERS + "os/boot/BootManager.java", 2, PRODUCTS),
            data(COMPUTERS + "os/harbor/OwnImage.java", 1, FILES + ": the first line of an image's file"),
            data(COMPUTERS + "os/install/PartFiles.java", 3, FILES + ": the notes of a drawing's file"),
            data(COMPUTERS + "program/cli/DosOfflineCommand.java", 18, "what ipconfig and ping print with no network,"
                    + " in their own words"),
            data(COMPUTERS + "program/cli/DosSystemCommands.java", 28, "what systeminfo and its like print, their fields"
                    + " in their own words"),
            data(COMPUTERS + "program/cli/DpkgCommand.java", 14, "what dpkg prints, its columns and the fields of a"
                    + " package, in its own words"),
            data(COMPUTERS + "program/cli/KnotCommand.java", 1, COMMANDS),
            data(COMPUTERS + "program/cli/MegashellPipe.java", 1, COMMANDS),
            data(COMPUTERS + "program/cli/MsgsvcCommand.java", 1, COMMANDS),
            data(COMPUTERS + "program/cli/NetworkCommands.java", 1, "the unit a link's speed is told in"),
            data(COMPUTERS + "program/cli/PkuxCommands.java", 35, "what machinfo, ioscan and their like print, in"
                    + " their own words"),
            data(COMPUTERS + "writing/TextFace.java", 1, PRODUCTS + ": a typeface's name"),
            data(COMPUTERS + "program/cli/HarborerCommands.java", 16,
                    "what harborer prints, its columns and a container's status, in its own words"),
            data(COMPUTERS + "program/cli/HelmsmanCommands.java", 21,
                    "what helmsman prints, its columns and a node's or a pod's state, in its own words"),
            data(COMPUTERS + "program/cli/InternetCommands.java", 96, "what ipconfig, ip, ifconfig, ping, nslookup,"
                    + " dig, tracert and traceroute print, each in its own words"),
            data(COMPUTERS + "program/cli/JumpStartCommands.java", 1, "a JumpStart tool's own usage word"),
            data(COMPUTERS + "program/cli/MdadmCommands.java", 10,
                    "what mdadm --detail prints: no mdadm ever printed in anything but its own words"),
            data(COMPUTERS + "program/cli/NfsCommands.java", 3, "what the NFS tools print, in their own words"),
            data(COMPUTERS + "program/cli/ProcessToolCommands.java", 12,
                    "what htop, pstree, top and rc-status print: no such tool printed in anything but its own words"),
            data(COMPUTERS + "program/cli/ShellScripts.java", 3, COMMANDS),
            data(COMPUTERS + "program/cli/SunRayCommands.java", 2, "what utwho prints, in its own words"),
            data(COMPUTERS + "program/cli/VmCommands.java", 17,
                    "what the hypervisors' tools print, their columns and states, in their own words"),
            data(COMPUTERS + "program/cli/ZoneCommands.java", 8,
                    "what zoneadm prints, its columns and a zone's state, in its own words"),
            data(COMPUTERS + "dialup/DialUpConnection.java", 1,
                    "the name Dial-Up Networking gives a new connection, kept as that connection's name"),
            data(COMPUTERS + "hardware/ModemModel.java", 3, PRODUCTS),
            data(COMPUTERS + "internet/HttpHeaders.java", 1, "an HTTP header's own name"),
            data(COMPUTERS + "internet/NetworkCertificates.java", 1,
                    "the name a network's root certificate is issued under, as a certificate's subject is written"),
            data(COMPUTERS + "benchmark/MortonIndex.java", 5, PRODUCTS),
            data(COMPUTERS + "knot/KnotCommit.java", 1, COMMIT_WORDS),
            data(COMPUTERS + "knot/KnotHub.java", 1, COMMIT_WORDS),
            data(COMPUTERS + "knot/KnotService.java", 1, HTTP_WORDS),
            data(COMPUTERS + "machine/HarborSites.java", 7, HTTP_WORDS + ", and the pages the registry's images answer"),
            data(COMPUTERS + "gui/RequestSums.java", 1, QUERY),
            data(COMPUTERS + "internet/NftRules.java", 20,
                    "what nft prints, its rules and its errors: no nft ever printed in anything but its own words"),
            data(COMPUTERS + "internet/PfRules.java", 5, "pf's rules, as pfctl prints them, in its own words"),
            data(COMPUTERS + "internet/RootCertificates.java", 2, "the lines a PEM certificate file is framed by"),
            data(COMPUTERS + "os/service/ServiceRun.java", 3, "the states systemctl gives a unit, in its own words"),
            data(COMPUTERS + "program/cli/DialUpCommands.java", 9, "the modem's AT commands and answers, a device's"
                    + " path, and " + COMMANDS),
            data(COMPUTERS + "program/cli/FirewallCommands.java", 36, "what netsh advfirewall, nft and ipf print, their"
                    + " fields and messages, each in its own words"),
            data(COMPUTERS + "program/cli/PortCommands.java", 47, "what netstat and nc print, their columns, states"
                    + " and messages, each system's in its own words"),
            data(COMPUTERS + "program/cli/ScCommand.java", 21, "what sc prints, its fields, states and calls, in its"
                    + " own words"),
            data(COMPUTERS + "vm/program/HttpEvents.java", 5, "HTTP's own status lines and header, as a server answers"
                    + " them"),
            data(COMPUTERS + "machine/BlazarSites.java", 3, HTTP_WORDS),
            data(COMPUTERS + "internet/HttpReasons.java", 12, HTTP_WORDS + ": the reason phrases of its status codes"),
            data(COMPUTERS + "client/os/PostieApp.java", 2, HTTP_WORDS + ": the headers a request is sent with"),
            data(COMPUTERS + "api/web/WebAnswer.java", 4, HTTP_WORDS + ": an answer's header and its 404 page"),
            data(COMPUTERS + "client/os/web/BrowserEngine.java", 1, HTTP_WORDS + ": the header a form is sent with"),
            data(COMPUTERS + "client/os/MirrorServerApp.java", 1, HTTP_WORDS + ": the scheme of a mirror's address"),
            data(COMPUTERS + "operation/payload/network/BrowsePayloads.java", 5,
                    HTTP_WORDS + ": a server controller's page as it serves it, its maker's name its title and how"
                            + " its server stands"),
            data(COMPUTERS + "sigma/blazar/ReadySite.java", 2, "the ready-made sites' source files and sample"
                    + " content, which a player reads and edits as files"),
            data(COMPUTERS + "sigma/blazar/BlazarBuild.java", 17, BLAZAR_SOURCE),
            data(COMPUTERS + "sigma/blazar/BlazarRuntime.java", 1, BLAZAR_SOURCE),
            data(COMPUTERS + "sigma/blazar/BlazarTranspiler.java", 7, BLAZAR_SOURCE),
            data(COMPUTERS + "mirror/MirrorRepositories.java", 12, PRODUCTS + ": the repositories a mirror hosts"),
            data(COMPUTERS + "mirror/MirrorSite.java", 8, HTTP_WORDS + ", and the listing of a folder a web server"
                    + " writes"),
            data(COMPUTERS + "operation/payload/contraption/ContraptionPayloads.java", 1, ORIGIN),
            data(COMPUTERS + "mirror/MirrorChoices.java", 3, FILES + ": the lines of a sources list"),
            data(COMPUTERS + "mirror/SourcesLists.java", 3, FILES + ": the lines of a sources list"),
            data(COMPUTERS + "os/boot/NonStopBootLines.java", 2, KERNEL_LOG),
            data(COMPUTERS + "os/rescue/RescueStick.java", 1, PRODUCTS + ": the rescue system's name and version"),
            data(COMPUTERS + "program/cli/TaclCommands.java", 1, "the columns of TACL's process list, as NonStop"
                    + " prints them in its own words"),
            data(COMPUTERS + "remote/TeamPeeker.java", 9, FILES + ": a TeamPeeker licence file's fields and the"
                    + " companies the licences are made out to"),
            data(COMPUTERS + "seismic/SeismicViewFile.java", 10, FILES + ": a Seismic Viewer view file's heading"
                    + " and the names of its fields, the same in every language so a file opens anywhere"));

    /** Who a line for the developer is written through. */
    private static final Set<String> LOGGERS = Set.of("LOGGER", "LOG", "logger", "log");

    /**
     * An advancement tab declaring its advancements on itself: the title and description handed in are the English the
     * language file is generated from, under keys the advancement is shown by.
     */
    private static final Set<String> ADVANCEMENT_DECLARATIONS = Set.of("root", "task", "goal", "challenge", "secret",
            "goalWith", "challengeOfAll");

    /** Two runs of letters with something between them: words, not an identifier. */
    private static final Pattern PROSE = Pattern.compile("[A-Za-z]{2,}[^A-Za-z]+[A-Za-z]{2,}");
    /** A word: two letters in a row, where a lone letter is a mark such as a tick's x. */
    private static final Pattern WORD = Pattern.compile("[A-Za-z]{2}");
    /** Capitalised words and nothing else, the shape of a title or a label. */
    private static final Pattern TITLE = Pattern.compile("[A-Z][a-z]+( [A-Za-z]+)*");
    /**
     * What stands after the name a window's field goes by among those of the machine, where the field is declared: how
     * it is read, a function and never words. Nobody is shown the name.
     */
    private static final Pattern READ_BY = Pattern.compile("\\s*,\\s*(?:\\(\\)\\s*->|[\\w.\\[\\]]+::)");

    @Test
    void fixedText_livesOnlyInTextKeysAndData() {
        final Map<String, List<Hit>> found = hitsByFile();
        final List<String> wrong = new ArrayList<>();
        found.forEach((file, hits) -> {
            final Data data = DATA.get(file);
            if (data != null && hits.size() == data.count()) {
                return;
            }
            wrong.add(data == null ? file + ": declare each as a TextKey, or wrap data in Text.literal"
                    : file + " holds " + hits.size() + " pieces, where " + data.count() + " are data (" + data.reason()
                            + "); new words a player reads are TextKeys, and fewer means the list is stale");
            for (final Hit hit : hits) {
                wrong.add("    line " + hit.line() + ": \"" + hit.text() + "\"");
            }
        });
        DATA.forEach((file, data) -> {
            if (!found.containsKey(file)) {
                wrong.add(file + " is listed as data but holds none; take it off the list");
            }
        });
        assertTrue(wrong.isEmpty(), () -> "fixed words a player reads are written into the code:\n"
                + String.join("\n", wrong));
    }

    /*
     * A scanner pointed at the wrong place reads nothing and finds none, which would pass for the wrong reason. What
     * is checked is that every mod's sources are there to be read.
     */
    @Test
    void everyModIsRead() {
        final Path root = Path.of("").toAbsolutePath().getParent();
        for (final String module : MODULES) {
            assertTrue(Files.isDirectory(root.resolve(module).resolve("src").resolve("main").resolve("java")),
                    () -> "the sources of " + module + " were not found");
        }
    }

    @Test
    void theScannerTellsDataFromWordsAPlayerReads() {
        final String source = """
                class A {
                    void f() {
                        LOGGER.warn("a log line for developers");
                        throw new IllegalStateException("an exception message here");
                        Objects.requireNonNull(name, "a name is never missing here");
                        ctx.out().line("Shown to the player");
                        ctx.out().line(Text.literal("/usr/ports"));
                        final String label = "Low on memory";
                        tag.getString("History");
                        drawString(font, "Power", 1, 2);
                        // "a comment with words"
                        KEY = TextKey.of("jsc.key", "the English itself");
                        BLOCK = CONTENT.block("x", X::new)
                                .named("Electric Furnace").register();
                        SPEC = ProgramSpec.of(id, "x").described("Keeps the network's files");
                        this.task("first", "root", ICON, "First Steps", "Start the machine", on(EVENT));
                        builder.comment("Whether the machine asks first").define("ask", true);
                        layout.text("title", 4, 4, 15, 1.0f);
                        ok = add(new Button("OK", this::close));
                        twice = add(new Button("x2", this::twice));
                        g.drawString(font, "x", 1, 2, INK, false);
                        field.setPlaceholder("Search");
                        TermText.draw(g, font, "Disk full", 1, 2, INK, GROUND);
                        icons.draw(g, "folder", 1, 2);
                        read = add(new Button(GameText.resolve(READ), () -> set("share", path + " read")));
                        items = SavedValue.written(fresh, LOGGER, "what a server was storing here");
                        return DataResult.error(() -> "an empty key cannot be read back");
                        text(stroke.get("Kind"));
                        return "Calculator";
                        return "jsc:calculator";
                    }
                    @Deprecated(since = "the annotation text")
                    void g() { }
                    @Override
                    void h() { ctx.out().error("after a bare annotation"); }
                }
                """;
        final List<String> read = scan(source).stream().map(Hit::text).toList();
        assertTrue(read.equals(List.of("Shown to the player", "Low on memory", "Power", "OK", "Search", "Disk full",
                "Calculator", "after a bare annotation")), () -> "read " + read);
    }

    /** One fixed piece of text: the line it is on and what it says. */
    private record Hit(int line, String text) {
    }

    /** How many pieces of fixed text a data file holds, and why they are data. */
    private record Data(int count, String reason) {
    }

    /**
     * A call the scanner is inside: what it is called, what it is called on, what kind of call it is, which of its
     * arguments the scanner has reached, and whether a logger was handed to it.
     */
    private static final class Frame {

        private final String name;
        private final String receiver;
        private final boolean constructor;
        private final boolean quiet;
        /** Which argument the scanner is in, counted from nought by the commas it has passed. */
        private int argument;
        /** Whether a logger is one of the arguments: the words beside it are what the log line is about. */
        private boolean logged;

        Frame(final String name, final String receiver, final boolean constructor, final boolean quiet) {
            this.name = name;
            this.receiver = receiver;
            this.constructor = constructor;
            this.quiet = quiet;
        }

        boolean excludes() {
            return this.quiet
                    || this.logged
                    || (this.receiver != null && LOGGERS.contains(this.receiver))
                    // A codec's complaint is for the log of whoever loads the data, never for a player.
                    || ("DataResult".equals(this.receiver) && "error".equals(this.name))
                    // A key a map or a tag is read or written by is data, whatever it is handed to.
                    || (this.name != null && KEY_ACCESSORS.contains(this.name))
                    || (this.constructor && this.name != null
                            && (this.name.endsWith("Exception") || this.name.endsWith("Error")))
                    // A declaration's error is an exception's message too, made by its factory.
                    || ("DeclarationError".equals(this.receiver) && "of".equals(this.name))
                    // What a null check says when it fails is an exception's message, for whoever reads the log.
                    || ("Objects".equals(this.receiver) && "requireNonNull".equals(this.name))
                    || ("TextKey".equals(this.receiver) && "of".equals(this.name))
                    || (this.constructor && "TextKey".equals(this.name))
                    // A declaration's name or description, chained on it: the English the language file is made from.
                    || (this.name != null && DECLARATIONS.contains(this.name)
                            && (this.receiver == null || ENTRY_BUILDERS.contains(this.receiver)))
                    || (this.name != null && VERBATIM.contains(this.name) && this.receiver == null)
                    || ("GuideCell".equals(this.receiver) && CELLS.contains(this.name))
                    || ("this".equals(this.receiver) && ADVANCEMENT_DECLARATIONS.contains(this.name))
                    // A config value's comment is written into the config file above it: a file's words, in English.
                    // So is a section's, declared apart from the values in it.
                    || "comment".equals(this.name) || "sectionComment".equals(this.name)
                    // J's Industrial's switch of a consequence: its name and its comment, a config value's.
                    || ("Consequences".equals(this.receiver) && "of".equals(this.name))
                    // A layout's text element is named for its overlap report; the words drawn there come elsewhere.
                    || (("layout".equals(this.receiver) || "l".equals(this.receiver)) && "text".equals(this.name))
                    || ("Text".equals(this.receiver) && "literal".equals(this.name))
                    // What may follow a command on its line, which Tab reads to finish a word and nobody is shown.
                    || ("at".equals(this.receiver) && "following".equals(this.name))
                    // A command's example line or switch in its manual: what a player types, which is data.
                    || (this.constructor && ("Example".equals(this.name) || "Option".equals(this.name)));
        }

        boolean shows() {
            if (this.name == null) {
                return false;
            }
            if (this.constructor) {
                // A control's label is its first argument; what comes after it is what the control does.
                return LABELLED.contains(this.name) && this.argument == 0;
            }
            if ("literal".equals(this.name)) {
                return "Component".equals(this.receiver);
            }
            // A line written in the terminal font, whose drawing calls have names too plain to list on their own.
            if ("TermText".equals(this.receiver)) {
                return TERMINAL_SINKS.contains(this.name);
            }
            // Map.entry builds a table, not a line on a terminal, whatever the two share in name.
            return SINKS.contains(this.name) && !("entry".equals(this.name) && "Map".equals(this.receiver));
        }
    }

    private static Map<String, List<Hit>> hitsByFile() {
        final Map<String, List<Hit>> out = new TreeMap<>();
        final Path root = Path.of("").toAbsolutePath().getParent();
        for (final String module : MODULES) {
            final Path main = root.resolve(module).resolve("src").resolve("main").resolve("java");
            if (!Files.isDirectory(main)) {
                continue;
            }
            try (Stream<Path> walk = Files.walk(main)) {
                for (final Path file : walk.filter(path -> path.toString().endsWith(".java")).sorted().toList()) {
                    final List<Hit> hits = scan(Files.readString(file, StandardCharsets.UTF_8));
                    if (!hits.isEmpty()) {
                        out.put(root.relativize(file).toString().replace('\\', '/'), hits);
                    }
                }
            } catch (final IOException e) {
                throw new UncheckedIOException(e);
            }
        }
        return out;
    }

    /**
     * The fixed text in one source, read with just enough of Java to know where each literal stands: comments are
     * skipped, and every open call is kept on a stack with its name and what it is called on.
     */
    private static List<Hit> scan(final String source) {
        final List<Hit> hits = new ArrayList<>();
        final Deque<Frame> calls = new ArrayDeque<>();
        final int length = source.length();
        final boolean throwable = THROWABLE_CLASS.matcher(source).find();
        int line = 1;
        String lastWord = null;
        String receiver = null;
        String dotted = null;
        boolean afterNew = false;
        boolean afterAt = false;
        // Whether the last word read is an annotation's name, which only a bracket straight after it opens.
        boolean annotationWord = false;
        boolean wordLast = false;
        int i = 0;
        while (i < length) {
            final char c = source.charAt(i);
            if (c == '\n') {
                line++;
                i++;
                continue;
            }
            if (c == '/' && i + 1 < length && source.charAt(i + 1) == '/') {
                while (i < length && source.charAt(i) != '\n') {
                    i++;
                }
                continue;
            }
            if (c == '/' && i + 1 < length && source.charAt(i + 1) == '*') {
                final int end = source.indexOf("*/", i + 2);
                final int stop = end < 0 ? length : end + 2;
                line += count(source, i, stop);
                i = stop;
                continue;
            }
            if (c == '"') {
                final boolean block = source.startsWith("\"\"\"", i);
                final int start = i + (block ? 3 : 1);
                final int end = block ? source.indexOf("\"\"\"", start) : closing(source, start);
                final int stop = end < 0 ? length : end;
                final String text = source.substring(start, stop);
                // A method that hands back a capitalised word, the way a window's title does, is showing it.
                final boolean returned = wordLast && "return".equals(lastWord) && TITLE.matcher(text).matches()
                        && endsStatement(source, stop + (block ? 3 : 1));
                final boolean fieldsName = !calls.isEmpty() && "text".equals(calls.peek().name)
                        && READ_BY.matcher(source).region(Math.min(length, stop + 1), length).lookingAt();
                if (!fieldsName && (counts(text, calls) || returned && !excluded(calls))) {
                    hits.add(new Hit(line, text.strip()));
                }
                line += count(source, i, stop);
                i = stop + (block ? 3 : 1);
                wordLast = false;
                continue;
            }
            if (c == '\'') {
                i = closingQuote(source, i + 1) + 1;
                wordLast = false;
                continue;
            }
            if (Character.isJavaIdentifierStart(c)) {
                final int start = i;
                while (i < length && Character.isJavaIdentifierPart(source.charAt(i))) {
                    i++;
                }
                final String word = source.substring(start, i);
                if ("new".equals(word)) {
                    afterNew = true;
                    wordLast = false;
                    continue;
                }
                if (LOGGERS.contains(word) && !calls.isEmpty() && handedOver(source, i)) {
                    calls.peek().logged = true;
                }
                receiver = dotted;
                dotted = null;
                lastWord = word;
                annotationWord = afterAt;
                afterAt = false;
                wordLast = true;
                continue;
            }
            if (c == '.') {
                dotted = wordLast ? lastWord : null;
                wordLast = false;
                i++;
                continue;
            }
            if (c == '@') {
                afterAt = true;
                i++;
                continue;
            }
            if (c == '(') {
                // An exception's own message, handed up to the class it extends, is for the log as well.
                final boolean quiet = annotationWord || throwable && "super".equals(lastWord);
                calls.push(wordLast ? new Frame(lastWord, receiver, afterNew, quiet)
                        : new Frame(null, null, false, false));
                afterNew = false;
                annotationWord = false;
                wordLast = false;
                i++;
                continue;
            }
            if (c == ')') {
                if (!calls.isEmpty()) {
                    calls.pop();
                }
            } else if (c == ',' && !calls.isEmpty()) {
                calls.peek().argument++;
            } else if (!Character.isWhitespace(c) && c != '<' && c != '>' && c != ',' && c != '?') {
                // Anything else ends a qualified name and whatever an annotation or a constructor was about to open.
                afterNew = afterNew && (c == '[' || c == ']');
                afterAt = false;
                annotationWord = false;
                dotted = null;
            }
            if (!Character.isWhitespace(c)) {
                wordLast = false;
            }
            i++;
        }
        return hits;
    }

    /** Whether any of those calls keeps what is inside it from being words a player reads. */
    private static boolean excluded(final Deque<Frame> calls) {
        for (final Frame frame : calls) {
            if (frame.excludes()) {
                return true;
            }
        }
        return false;
    }

    /** Whether a literal standing inside those calls is fixed text a player reads. */
    private static boolean counts(final String text, final Deque<Frame> calls) {
        if (!WORD.matcher(text).find()) {
            return false;
        }
        boolean shown = false;
        for (final Frame frame : calls) {
            if (frame.excludes()) {
                return false;
            }
            shown |= frame.shows();
        }
        return shown || PROSE.matcher(text).find() && text.indexOf(' ') >= 0;
    }

    private static Map.Entry<String, Data> data(final String file, final int count, final String reason) {
        return Map.entry(file, new Data(count, reason));
    }

    /** Whether the statement ends at {@code from}: the literal before it is the whole of what is returned. */
    private static boolean endsStatement(final String source, final int from) {
        int i = from;
        while (i < source.length() && Character.isWhitespace(source.charAt(i))) {
            i++;
        }
        return i < source.length() && source.charAt(i) == ';';
    }

    /** Whether the word that ends at {@code end} is handed over as an argument: a comma or a bracket comes next. */
    private static boolean handedOver(final String source, final int end) {
        int i = end;
        while (i < source.length() && Character.isWhitespace(source.charAt(i))) {
            i++;
        }
        return i < source.length() && (source.charAt(i) == ',' || source.charAt(i) == ')');
    }

    private static int closing(final String source, final int from) {
        int i = from;
        while (i < source.length()) {
            final char c = source.charAt(i);
            if (c == '\\') {
                i += 2;
                continue;
            }
            if (c == '"' || c == '\n') {
                return i;
            }
            i++;
        }
        return source.length();
    }

    private static int closingQuote(final String source, final int from) {
        int i = from;
        while (i < source.length() && source.charAt(i) != '\'') {
            i += source.charAt(i) == '\\' ? 2 : 1;
        }
        return Math.min(i, source.length() - 1);
    }

    private static int count(final String source, final int from, final int to) {
        int lines = 0;
        for (int i = from; i < to && i < source.length(); i++) {
            if (source.charAt(i) == '\n') {
                lines++;
            }
        }
        return lines;
    }
}
