/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload.desktop;

import static dev.jstech.computers.operation.payload.network.NetworkLookup.networkLabel;

import dev.jstech.computers.hardware.MemorySize;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.os.FramesTree;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.Platform;
import dev.jstech.computers.os.ProgramKind;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.QuinceFamily;
import dev.jstech.computers.os.fs.ProgramFilesProjection;
import dev.jstech.computers.os.install.PartSetup;
import dev.jstech.computers.os.install.SetupGate;
import dev.jstech.computers.os.install.SetupRunner;
import dev.jstech.computers.os.install.SetupTiming;
import dev.jstech.computers.os.media.MediaFormat;
import dev.jstech.computers.os.media.MediaVolume;
import dev.jstech.computers.os.parts.ProgramPart;
import dev.jstech.computers.os.parts.ProgramParts;
import dev.jstech.computers.os.parts.SetupChoice;
import dev.jstech.computers.os.work.Workloads;
import dev.jstech.computers.program.ComputerConsoleState;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * A disc's setup that asks before it copies: the large programs' on Frames, whose wizard shows what the program needs
 * and lets the player choose its parts and its folder, and any program's on Quince OS X, where the disc's window waits
 * for the program to be dragged into Applications (computers/docs/design/programs.md).
 */
@TextHolder
public final class SetupOffers {

    private static final TextKey PROCESSOR = TextKey.of("jsc.setup_offer.processor", "Processor");
    private static final TextKey CORES = TextKey.of("jsc.setup_offer.cores", "Cores");
    private static final TextKey MEMORY = TextKey.of("jsc.setup_offer.memory", "Memory");
    private static final TextKey GRAPHICS = TextKey.of("jsc.setup_offer.graphics", "Graphics");
    private static final TextKey DISK = TextKey.of("jsc.setup_offer.disk", "Disk C:");
    private static final TextKey NETWORK = TextKey.of("jsc.setup_offer.network", "Network");
    private static final TextKey ASKS = TextKey.of("jsc.setup_offer.asks", "%s (asks %s)");
    private static final TextKey FREE = TextKey.of("jsc.setup_offer.free", "%s free (asks %s)");
    private static final TextKey ON_NETWORK = TextKey.of("jsc.setup_offer.on_network", "%s, %s servers");
    private static final TextKey NO_NETWORK = TextKey.of("jsc.setup_offer.no_network", "not on one yet");
    private static final TextKey MHZ = TextKey.of("jsc.setup_offer.mhz", "%s MHz");

    private SetupOffers() {
    }

    /** Whether the setup of that program on that machine asks something before it copies. */
    static boolean asks(final IOsHost host, final ProgramSpec spec) {
        return PartSetup.asks(host, spec) || dragged(host);
    }

    /**
     * Opens, on the desktop {@code player} has in front of them, the setup of a program the Mirror serves the machine,
     * as its installer downloaded from there opens; what is chosen in it is then copied from the Mirror.
     */
    public static void offerFromMirror(final IOsHost host, final ServerLevel level, final ServerPlayer player,
                                       final IHostAddress at, final ProgramSpec spec) {
        offer(host, level, player, at, new MediaVolume(0L, BeginSetupPayload.MIRROR), spec, null);
    }

    /** Sends the player at the machine what the disc's setup asks, or the Mirror's when there is no {@code medium}. */
    public static void offer(final IOsHost host, final ServerLevel level, final ServerPlayer player,
                             final IHostAddress at, final MediaVolume volume, final ProgramSpec spec,
                             @Nullable final MediaFormat medium) {
        final ComputerConsoleState console = host.console();
        final OsDef os = host.installedOs();
        if (console == null || os == null) {
            return;
        }
        final String id = spec.id().toString();
        final boolean split = PartSetup.asks(host, spec);
        final boolean installed = console.isInstalled(id);
        final Set<String> parts = !split ? Set.of() : installed ? PartSetup.present(console, id)
                : ProgramParts.usual(id);
        // What cannot be left out is the least the disk must take.
        final int least = split ? PartSetup.addedMb(console, id, new SetupChoice(ProgramParts.settled(id, List.of()),
                "")) : spec.minDiskMb();
        final Text refusal = SetupGate.refusal(host, spec, least, split).orElse(Text.EMPTY);
        final List<SetupOfferPayload.Blocked> blocked = new ArrayList<>();
        if (split) {
            for (final ProgramPart part : ProgramParts.of(id)) {
                PartSetup.refusal(host, part).ifPresent(why -> blocked.add(
                        new SetupOfferPayload.Blocked(part.id(), why)));
            }
        }
        final List<String> begin = parts.stream().filter(part -> blocked.stream()
                .noneMatch(one -> one.part().equals(part))).toList();
        final int usual = split ? PartSetup.sizeMb(id, begin) : spec.minDiskMb();
        final double rate = medium == null ? SetupTiming.NETWORK_MB_PER_SECOND : SetupTiming.rateOf(medium);
        PacketDistributor.sendToPlayer(player, new SetupOfferPayload(at, volume.readerPos(), volume.bay(), id,
                spec.displayName(), SetupRunner.sourceName(medium), checks(host, level, spec, usual), refusal,
                host.systemDiskFreeMb(), rate * SetupTiming.eraFactor(host.displayEra()),
                installed, begin, blocked, ProgramFilesProjection.folderOf(host, spec)));
    }

    /** Puts in what a player chose, from the disc, or from the Mirror when there is no {@code medium}. */
    static void begin(final IOsHost host, final ServerLevel level, final IHostAddress at, final ProgramSpec spec,
                      @Nullable final MediaFormat medium, final BeginSetupPayload chosen) {
        final OsDef os = host.installedOs();
        if (os == null) {
            return;
        }
        if (!PartSetup.asks(host, spec)) {
            SetupRunner.begin(host, level, at, spec, medium, false);
            return;
        }
        final String id = spec.id().toString();
        final String folder = chosen.folder().isBlank() ? null
                : SetupChoice.folder(chosen.folder(), FramesTree.SYSTEM);
        final ComputerConsoleState console = host.console();
        final boolean there = console != null && console.isInstalled(id);
        // A program that is there already stays in its folder; the usual one is not written down, so it follows the
        // system the disk is moved to.
        final String kept = there ? console.copyOf(id).folder()
                : folder == null || folder.equalsIgnoreCase(ProgramFilesProjection.usualFolder(os, spec)) ? "" : folder;
        SetupRunner.begin(host, level, at, spec, medium, SetupChoice.of(id, chosen.parts().stream()
                .filter(part -> !refused(host, id, part)).toList(), kept), true);
    }

    /* Quince OS X and what came after it take a program dragged from its disc's window. */
    private static boolean dragged(final IOsHost host) {
        final OsDef os = host.installedOs();
        return os != null && os.platform() == Platform.QUINCE && !QuinceFamily.classic(os.familyRank());
    }

    private static boolean refused(final IOsHost host, final String program, final String part) {
        final ProgramPart known = ProgramParts.part(program, part);
        return known == null || PartSetup.refusal(host, known).isPresent();
    }

    /* What the program asks of the machine, each with what the machine has of it. */
    private static List<SetupOfferPayload.Check> checks(final IOsHost host, final ServerLevel level,
                                                        final ProgramSpec spec, final int sizeMb) {
        final List<SetupOfferPayload.Check> out = new ArrayList<>();
        final boolean quick = host.maxCpuMhz() >= spec.minCpuMhz();
        final Text chip = WelcomePayloads.cpuText(host);
        out.add(new SetupOfferPayload.Check(PROCESSOR.text(), quick ? chip
                : ASKS.with(MHZ.with(host.maxCpuMhz()), MHZ.with(spec.minCpuMhz())), quick));
        final int cores = Workloads.minCores(spec.id().toString());
        if (cores > 1) {
            out.add(new SetupOfferPayload.Check(CORES.text(), ASKS.with(host.cpuCores(), cores),
                    host.cpuCores() >= cores));
        }
        final int memory = spec.ramMbOn(host.displayEra());
        out.add(new SetupOfferPayload.Check(MEMORY.text(), ASKS.with(MemorySize.ofMegabytes(host.ramTotalMb()),
                MemorySize.ofMegabytes(memory)), host.ramTotalMb() >= memory));
        if (spec.minVramMb() > 0) {
            out.add(new SetupOfferPayload.Check(GRAPHICS.text(), ASKS.with(
                    MemorySize.ofMegabytes(host.totalVramMb()), MemorySize.ofMegabytes(spec.minVramMb())),
                    host.totalVramMb() >= spec.minVramMb()));
        }
        out.add(new SetupOfferPayload.Check(DISK.text(), FREE.with(MemorySize.ofMegabytes(host.systemDiskFreeMb()),
                MemorySize.ofMegabytes(sizeMb)), host.systemDiskFreeMb() >= sizeMb));
        if (spec.kind() == ProgramKind.NETWORK_ENGINE || spec.kind() == ProgramKind.HYBRID) {
            final NetworkUuid network = host.networkUuid();
            // A network may come later, so having none yet stops nothing.
            out.add(new SetupOfferPayload.Check(NETWORK.text(), network == null ? NO_NETWORK.text()
                    : ON_NETWORK.with(networkLabel(level, network), NetworkSystem.get(level).serversOf(network).size()),
                    true));
        }
        return out;
    }
}
