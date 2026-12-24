/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.api.machine;

import dev.jstech.computers.api.web.IWebReply;
import dev.jstech.computers.hardware.IExpansionCardSpec;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.os.HostScope;
import dev.jstech.computers.os.OsDef;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.text.Text;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

/**
 * A computer in the world, on the server: a personal computer, a Mainframe, a server in a rack, a notebook.
 *
 * <p>It is a view of the machine as it is each time something is asked of it, so it may be kept for as long as the
 * work at hand takes and no longer: a computer whose block is gone or whose chunk was unloaded answers as one that is
 * switched off. {@link Computers} finds one again by its {@link #address}.
 */
public interface IComputer {

    /** Where it is found: the block it stands in, or the notebook it is. */
    IHostAddress address();

    /** The level it is in. */
    ServerLevel level();

    /** The name its player gave it, or its kind's mark with its id when it has none. */
    String name();

    /**
     * The id it is known by on every network, which stays its own wherever it is put: a rack's servers share the
     * rack's address, and this is what tells one of them from the next. Empty for one that has none yet.
     */
    @ApiStatus.Experimental
    Optional<NodeUuid> node();

    /** What kind of machine it is. */
    HostScope machine();

    /** The era of its motherboard, or empty when none is installed. */
    Optional<Era> era();

    /** Whether it is on, its parts making a computer. */
    boolean running();

    /** Whether it is on with its system up, past its start: when its programs run and its prompt answers. */
    boolean ready();

    /** The system installed on it, or empty when there is none. */
    Optional<OsDef> system();

    /** The ids of the programs installed on it, those its system came with among them. */
    List<ResourceLocation> programs();

    /** Whether the program of that id is on it. */
    boolean hasProgram(ResourceLocation program);

    /**
     * Starts putting the program of that id on it over the network, as its package manager would: it takes its time
     * and its room on the disk, whoever is at the computer sees it go, and it is there once it is done. What a package
     * manager asks before it (whether the network has a mirror that serves it) is for the asker to look at.
     *
     * @return why it cannot be installed, or empty when it began
     */
    Optional<Text> install(ResourceLocation program);

    /** Starts taking the program of that id off it, as its package manager would; answers as {@link #install}. */
    Optional<Text> remove(ResourceLocation program);

    /** What it has of memory, and what of it is free. */
    ComputerMemory memory();

    /** The cards in its slots, in the order they sit. */
    List<IExpansionCardSpec> cards();

    /**
     * What the mod that brought this computer has it do, when that is a {@code kind}; empty for a computer of another
     * kind.
     */
    <B extends ComputerBehaviour> Optional<B> behaviour(Class<B> kind);

    /** The data network it is on, or empty when it is on none. */
    Optional<NetworkUuid> network();

    /**
     * Its full name on its network, {@code pc-3fa2c1.ores-network.com}, by which every computer that reaches it finds
     * it; empty while it is on no network.
     */
    @ApiStatus.Experimental
    Optional<String> hostname();

    /**
     * Asks a site as a browser on this computer would: the name is looked up, and the firewalls, the gateways and
     * what a far network lets in stand in its way as they do for a player. {@code reply} is told what came of it, as
     * soon as the packets have made their way there and back.
     *
     * @param method  {@code GET}, {@code POST} and the rest, in capitals
     * @param url     what is asked: {@code http://pc-3fa2c1.ores-network.com:8080/status}
     * @param headers the headers sent beside the usual ones, a line to each
     * @param body    what is sent with it, empty for nothing
     */
    @ApiStatus.Experimental
    void ask(String method, String url, List<String> headers, String body, IWebReply reply);

    /** Its files. */
    IComputerFiles files();

    /**
     * A window of its prompt for a mod's program, which keeps standing in the folder it was left in for as long as
     * the computer is on.
     *
     * @param owner  the program whose window it is, by its id
     * @param player who is typing, which the words about the player need (handing an item over, for one) and to whom
     *               the Operations a line starts belong; null for nobody
     */
    IPrompt prompt(ResourceLocation owner, @Nullable ServerPlayer player);

    /**
     * The same, for a program that goes on working for the player of the id {@code acting} while they are not here:
     * what is typed counts as theirs, so a permission they do not have refuses it, and the Operations it starts belong
     * to them. Nothing is handed to them or taken from their hands.
     */
    @ApiStatus.Experimental
    IPrompt promptFor(ResourceLocation owner, UUID acting);

    /**
     * Whether its owner lets the other computers of its network work on it: what the remote programs setting says, by
     * {@code config remote} or in the system's own settings. A program that reaches it from another computer asks.
     */
    @ApiStatus.Experimental
    boolean remoteAllowed();

    /** The players at a screen of it now: its desktop, its prompt or its network terminal. */
    List<ServerPlayer> players();

    /**
     * Raises a notice on its desktop, for every player at it, as the system raises its own; nothing on a computer
     * whose players are at a prompt, or that has nobody at it.
     *
     * @param from  what it comes from, shown over the title where the system names it: the program's name
     * @param opens the program a click on it opens, or null when a click only puts it away
     */
    void announce(Text from, Text title, Text body, @Nullable ResourceLocation opens);

    /**
     * Hangs the picture at {@code path}, a {@link PaintPicture} on its system disk, as its desktop's wallpaper, for
     * everybody who sits at it; whether there is such a picture there to hang.
     */
    boolean hangWallpaper(String path);
}
