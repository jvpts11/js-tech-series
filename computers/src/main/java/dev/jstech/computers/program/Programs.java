/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.os.DesktopEnvironmentDef;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.ProgramSpec;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Well-known program ids and a thin CLI-facing view over the single program registry
 * ({@link OsRegistry}). The descriptors themselves (platforms, hardware minimums, host scope, display
 * name) live on {@link ProgramSpec} and are registered once through the addon API, so there is no longer
 * a second, parallel program store here. These constants are just the ids the mod's own code refers to.
 */
public final class Programs {

    /** The Command Prompt: the CLI that every computer ships with. */
    public static final ResourceLocation COMMAND_PROMPT =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "command_prompt");

    /** The Task Manager: what the machine is running and spending, reached by right-clicking the panel. */
    public static final ResourceLocation TASK_MANAGER =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "task_manager");

    /** The file manager every desktop ships, under whatever name that desktop gives it. */
    public static final ResourceLocation FILES =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "files");

    /** This PC, My Computer or whatever the desktop calls it: the file manager's window on the machine's drives. */
    public static final ResourceLocation THIS_PC =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "this_pc");

    /** Settings: the machine's own knobs, and the list of everything installed on it. */
    public static final ResourceLocation SETTINGS =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "settings");

    /** IQL Server Management Studio: the Midsoft IQL Server's console, installed by the player. */
    public static final ResourceLocation ISMS =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "isms");

    /**
     * The Midsoft IQL Server: the Network Operations Engine every Mainframe ships with (the network's "SQL Server").
     * The id is the one the package always had, which is also what the prompt's {@code iqlengine} command names.
     */
    public static final ResourceLocation IQL_ENGINE =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "iqlengine");

    /** NextgreIQL: the explicit engine, which shows how it plans and lets the player take part in it. */
    public static final ResourceLocation NEXTGRE_IQL =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "nextgreiql");

    /** Prophet YourIQL: the engine told what state to keep, which reacts to what changes. */
    public static final ResourceLocation YOURIQL =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "youriql");

    /** The Prophet Database: the enterprise engine, which keeps states, catalogues and its standby. */
    public static final ResourceLocation PROPHET_DATABASE =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "prophetdb");

    /** Prophet IQL Developer: the Prophet Database's studio, its catalogues, worksheets and standby. */
    public static final ResourceLocation PROPHET_DEVELOPER =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "prophet_developer");

    /** AutodeckCAD: draws a structure block by block, prices it against the stock and sends it to a projector. */
    public static final ResourceLocation AUTODECK =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "autodeck");

    /** Weather: the world's weather days ahead, as far as the compute that works it out sees. */
    public static final ResourceLocation WEATHER = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "weather");

    /** Seismic Viewer: a survey station's survey, the ores in 3D, the ground in slices, its map. */
    public static final ResourceLocation SEISMIC_VIEWER =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "seismic_viewer");

    /** Slurry: the supercomputers' job queue, at the prompt. */
    public static final ResourceLocation SLURRY = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "slurry");

    /** Prophet Reactive Console: Prophet YourIQL's own tool, where its states are declared and watched. */
    public static final ResourceLocation PROPHET_CONSOLE =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "prophet_console");

    /** Nextgre Planner Studio: NextgreIQL's own tool, where its plans are explained and its planner is tuned. */
    public static final ResourceLocation NEXTGRE_STUDIO =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "nextgre_studio");

    /** The Contraption Manager: every moving thing the network reaches, what is aboard it, and what it does by itself. */
    public static final ResourceLocation CONTRAPTION_MANAGER =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "contraption_manager");

    /** Visual Paradox: plans of production and the other diagrams, compared with what there is and sent to it. */
    public static final ResourceLocation VISUAL_PARADOX =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "visual_paradox");

    /** YourIQL Workbench: YourIQL's own tool, where its schemas are queried, changed and drawn as models. */
    public static final ResourceLocation YOURIQL_WORKBENCH =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "youriql_workbench");

    /**
     * The Crafting Manager: the desktop app that moves {@code .craft} recipe files between removable
     * media and a Crafting Computer's recipe store. It installs only on a Crafting Computer and needs a
     * Crafting Card to run its actions.
     */
    public static final ResourceLocation CRAFTING_MANAGER =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "crafting_manager");

    public static final ResourceLocation PATTERN_STUDIO =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "pattern_studio");

    /** Workshop: the personal-use cards of a Personal Computer, worked with the player's own items. */
    public static final ResourceLocation WORKSHOP =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "workshop");

    /** Cluster Manager: the Cluster Management Computer's front for every cluster on its network. */
    public static final ResourceLocation CLUSTER_MANAGER =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "cluster_manager");

    /** Gateway Manager: the host computer's front for the Network Gateways on its peripheral ports. */
    public static final ResourceLocation GATEWAY_MANAGER =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "gateway_manager");

    /** Nouvell BorderLink: what makes a WAN Gateway Computer carry its long-distance lines. */
    public static final ResourceLocation BORDERLINK =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "borderlink");

    /** Minesweeper: the classic game, installed by the player like any other add-on. */
    public static final ResourceLocation MINESWEEPER =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "minesweeper");

    /** Storage Insights: a dashboard over the network's contents (totals, top types, low stock). */
    public static final ResourceLocation STORAGE_INSIGHTS =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "storage_insights");

    /** Craft Planner: previews a craft's stages and ingredient bill before the player commits to it. */
    public static final ResourceLocation CRAFT_PLANNER =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "craft_planner");

    /** The Automation Engine: a Mainframe service (like the IQL Engine) that runs the saved jobs. */
    public static final ResourceLocation AUTOMATION_ENGINE =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "automation_engine");

    /** The Automation Manager: the desktop front-end that creates and manages jobs for the Engine. */
    public static final ResourceLocation AUTOMATION_MANAGER =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "automation_manager");

    /** The Mirror Server: serves the network's package managers what was brought to it, on any of its computers. */
    public static final ResourceLocation MIRROR_SERVER =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "mirror_server");

    /** The Messenger Service: keeps the network's conversations, on a server in a rack. */
    public static final ResourceLocation MESSENGER_SERVICE =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "messenger_service");

    /** 67ark: Vaultis's archiver, which packs files into one that weighs less, in a window or at the prompt. */
    public static final ResourceLocation ARK = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "ark");

    /** Knot: what pushes a file to the network's KnotHub and brings a revision back, in a window or at the prompt. */
    public static final ResourceLocation KNOT = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "knot");

    /** KnotHub: keeps the source a network is working on, revision by revision, on a server in a rack. */
    public static final ResourceLocation KNOT_HUB =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "knothub");

    /** The Crypto Wallet: Blockwright's program that makes Teracoin wallets, sends from them and prints with them. */
    public static final ResourceLocation CRYPTO_WALLET =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "crypto_wallet");

    /** The Mining Panel: Blockwright's program that watches the network's Mining Pools and their miners. */
    public static final ResourceLocation MINING_PANEL =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "mining_panel");

    /**
     * Lithography: Midsoft's program on the computer linked to a Lithography Station from the Legacy on, which shows
     * the station and writes its masks; a text screen on MC-DOS, a window on the desktops.
     */
    public static final ResourceLocation LITHOGRAPHY =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "lithography");

    /** The miner: Blockwright's program that spends a computer's hashrate on Teracoin, at the prompt. */
    public static final ResourceLocation MINER =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "miner");

    /** The Mining Pool: Blockwright's service that mines with its miners together, on a server in a rack. */
    public static final ResourceLocation MINING_POOL =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "mining_pool");

    /** The Staking Pool: Blockwright's service that stakes Ethera for those with less than 32 ETA, on a server. */
    public static final ResourceLocation STAKING_POOL =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "staking_pool");

    /** Shop Manager: what a network's Crypto Shop Terminals sell and buy, their log and their names. */
    public static final ResourceLocation SHOP_MANAGER =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "shop_manager");

    /** OpenSouk: the marketplace website a server keeps as a service, bought and sold in TRC. */
    public static final ResourceLocation OPENSOUK =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "opensouk");

    /** The Staking Panel: Blockwright's program that watches the network's Staking Pools and sets its own. */
    public static final ResourceLocation STAKING_PANEL =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "staking_panel");

    /** Lightkeep: Ethera's validator client, which signs for the validator keys its computer holds, at the prompt. */
    public static final ResourceLocation LIGHTKEEP =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "lightkeep");

    /** Quizkit: IMB's tool for the network's quantum computers, at the prompt. */
    public static final ResourceLocation QUIZKIT = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "quizkit");

    /** Neural Manager: JSC Technologies' AI management program of every era (computers/docs/design/ai.md). */
    public static final ResourceLocation NEURAL_MANAGER =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "neural_manager");

    /** NeuroSim: Stuttgard Lab's neural network simulator, the Vintage's AI framework. */
    public static final ResourceLocation NEUROSIM =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "neurosim");

    /** Lantern: Stuttgard Lab's AI framework of the Legacy. */
    public static final ResourceLocation LANTERN = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "lantern");

    /** Theia: Stuttgard Lab's AI framework of the Transition. */
    public static final ResourceLocation THEIA = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "theia");

    /** Espresso: Stuttgard Lab's AI framework of the Standard. */
    public static final ResourceLocation ESPRESSO =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "espresso");

    /** OpenCompute: the Chronos Group's toolkit, which puts any maker's graphics cards to AI work. */
    public static final ResourceLocation OPENCOMPUTE =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "opencompute");

    /** TensorStream: Doodle's AI framework of the Standard. */
    public static final ResourceLocation TENSORSTREAM =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "tensorstream");

    /** TensorServe: Doodle's inference service, which loads and serves models. */
    public static final ResourceLocation TENSORSERVE =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "tensorserve");

    /** PyLantern: Metta's AI framework of the Advanced, Lantern's heir. */
    public static final ResourceLocation PYLANTERN =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "pylantern");

    /** vServe: the open inference service of the Advanced. */
    public static final ResourceLocation VSERVE = ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "vserve");

    /** Predictive Cache: a server service that keeps its bay's most-wanted items staged, so reads come back sooner. */
    public static final ResourceLocation PREDICTIVE_CACHE =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "predictive_cache");

    /** Load Balancer: a server service that spreads writes over the bay's drives instead of filling them in turn. */
    public static final ResourceLocation LOAD_BALANCER =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "load_balancer");

    /** Integrity Monitor: a server service that re-reads its own bay after a drive is pulled while it runs. */
    public static final ResourceLocation INTEGRITY_MONITOR =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "integrity_monitor");

    /** Data Compressor: a server service whose drives hold more items, each read waiting longer for it. */
    public static final ResourceLocation DATA_COMPRESSOR =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "data_compressor");

    /** Backup Service: backs up and restores the network, on a server in a rack. */
    public static final ResourceLocation BACKUP_SERVICE =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "backup_service");

    /** The Media Player: every desktop's player of the machine's songs and image sequences. */
    public static final ResourceLocation MEDIA_PLAYER =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "media_player");

    /** Backup Console: the Backup Service's window, on any desktop computer. */
    public static final ResourceLocation BACKUP_CONSOLE =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "backup_console");

    /** Easy Disc Creator: Roxa's copier of media onto blanks, from Frames 95 on. */
    public static final ResourceLocation EASY_DISC_CREATOR =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "easy_disc_creator");

    /** Soundfoundry: Voidsoft's music player. */
    public static final ResourceLocation SOUNDFOUNDRY =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "soundfoundry");

    /** Soundfoundry Server: streams the catalogue and the network's own songs, on a server in a rack. */
    public static final ResourceLocation SOUNDFOUNDRY_SERVER =
            ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "soundfoundry_server");
    /* What a system ships for its own prompt, which runs with no desktop: the Unix editors. */
    private static final Set<String> AT_THE_PROMPT = Set.of("vi", "ee");
    /* The windows Sun's and Pakard's systems come with to run the machine itself, which no desktop brings. */
    private static final Set<String> SYSTEM_TOOLS = Set.of("chime", "zfs_admin", "container_manager", "smc",
            "sun_ray_admin", "integrity_vm_manager", "ignis_ux", "sam", "glanceplus");

    private Programs() {
    }

    /** The descriptor registered under {@code id}, or {@code null} when none is. */
    public static ProgramSpec get(final ResourceLocation id) {
        return id == null ? null : OsRegistry.getProgram(id);
    }

    /**
     * Whether a program is a tool its system ships whatever desktop is on it, Sun's and Pakard's own: a desktop lists
     * it in its menus beside what the desktop itself brings.
     */
    public static boolean isSystemTool(@Nullable final ResourceLocation id) {
        return id != null && id.getNamespace().equals(JsComputers.MODID) && SYSTEM_TOOLS.contains(id.getPath());
    }

    /**
     * Whether a desktop gives {@code program} a launcher: an app, a hybrid with its panel, and the Messenger Service,
     * which is a service in everything else and has a window for whoever keeps its server.
     */
    public static boolean launchedFromDesktop(final ProgramSpec program) {
        return program.kind().launchedFromDesktop() || MESSENGER_SERVICE.equals(program.id());
    }

    /** Every registered program descriptor. */
    public static List<ProgramSpec> all() {
        return List.copyOf(OsRegistry.programs());
    }

    /**
     * The program a player means by {@code typed}, in any case: its whole id ({@code jsc:minesweeper}), the name its
     * package goes by ({@code mines}), which is the one its disc's tooltip shows and its package manager installs it
     * by, the path of its id ({@code minesweeper}), or the name its window shows, its words apart or joined by a hyphen
     * ({@code automation-engine}); {@code null} when none is.
     */
    @Nullable
    public static ProgramSpec named(@Nullable final String typed) {
        return named(typed, OsRegistry.programs());
    }

    /**
     * The one of {@code among} a player means by {@code typed}. A package's name is looked for in all of them before
     * the path of any id: the window and the terminal program of one thing are two packages, and the id of the one may
     * be the name of the other.
     */
    @Nullable
    public static ProgramSpec named(@Nullable final String typed, final Collection<ProgramSpec> among) {
        final String wanted = typed == null ? "" : typed.strip();
        if (wanted.isEmpty()) {
            return null;
        }
        if (wanted.contains(":")) {
            final ProgramSpec whole = get(ResourceLocation.tryParse(wanted.toLowerCase(Locale.ROOT)));
            return whole != null && among.contains(whole) ? whole : null;
        }
        for (final ProgramSpec program : among) {
            if (program.commandName().equalsIgnoreCase(wanted)) {
                return program;
            }
        }
        for (final ProgramSpec program : among) {
            if (program.id().getPath().equalsIgnoreCase(wanted)) {
                return program;
            }
        }
        // Last what the rest of the mod calls it, so a message that names a program is enough to install it by.
        final String shown = hyphened(wanted);
        for (final ProgramSpec program : among) {
            if (hyphened(program.id().getPath()).equals(shown) || hyphened(program.displayName()).equals(shown)) {
                return program;
            }
        }
        return null;
    }

    /* A name in small letters, its words joined by one hyphen each, as packages are named. */
    private static String hyphened(final String name) {
        return name.toLowerCase(Locale.ROOT).replaceAll("[\\s_-]+", "-");
    }

    /**
     * The programs that came with the system {@code host} runs, with no install step: what its version of the system
     * brought for a machine of its kind, and of that what its desktop has a place for and what runs at its prompt.
     */
    public static List<ProgramSpec> shippedWith(final IOsHost host) {
        final List<ProgramSpec> out = new ArrayList<>();
        final OsDef system = host.installedOs();
        if (system == null) {
            return out;
        }
        final DesktopEnvironmentDef desktop = OsRegistry.getDesktop(host.installedDesktopId());
        for (final ProgramSpec program : OsRegistry.programs()) {
            if (OsRegistry.comesWith(system, program) && program.hostScope().admits(host.machine())
                    && (desktop != null && (desktop.bundles(program.id()) || isSystemTool(program.id()))
                            || AT_THE_PROMPT.contains(program.id().getPath()))) {
                out.add(program);
            }
        }
        return out;
    }
}
