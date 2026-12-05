/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.cli;

import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.storage.DataCompression;
import dev.jstech.computers.storage.ServerStore;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;

/**
 * {@code datacomp}: the Data Compressor at the prompt. {@code status} says whether it packs anything here: it acts on
 * the drives in a storage server's bays alone, so on a server with none it stays idle, and says so.
 */
@TextHolder
public final class DatacompCommand implements ICliCommand {

    /* The Data Compressor's package, by its id as text: a command's scope is read where no game is loaded. */
    private static final String PACKAGE = "jsc:data_compressor";

    private static final TextKey SUMMARY = TextKey.of("jsc.cli.datacomp.summary",
            "whether the Data Compressor packs this server's bay drives");
    private static final TextKey ABOUT = TextKey.of("jsc.cli.datacomp.about", "The Data Compressor packs the items"
            + " kept on a storage server's bay drives, a fifth more on each, at two ticks more for every read. It acts"
            + " on bay drives alone: on a server with no bays it is installed and stays idle.");
    private static final TextKey STATUS = TextKey.of("jsc.cli.datacomp.status", "Data Compressor on %s: %s");
    private static final TextKey PACKING = TextKey.of("jsc.cli.datacomp.packing", "packing");
    private static final TextKey IDLE = TextKey.of("jsc.cli.datacomp.idle", "idle");
    private static final TextKey BAY_DRIVES = TextKey.of("jsc.cli.datacomp.bay_drives", "bay drives");
    private static final TextKey NO_BAYS = TextKey.of("jsc.cli.datacomp.no_bays", "none (this server has no bays)");
    private static final TextKey IN_BAYS = TextKey.of("jsc.cli.datacomp.in_bays", "%s in its bays");
    private static final TextKey HOLDS = TextKey.of("jsc.cli.datacomp.holds", "holds");
    private static final TextKey MORE_ITEMS = TextKey.of("jsc.cli.datacomp.more_items",
            "a fifth more items on each bay drive");
    private static final TextKey COSTS = TextKey.of("jsc.cli.datacomp.costs", "costs");
    private static final TextKey MORE_TICKS = TextKey.of("jsc.cli.datacomp.more_ticks", "%s more ticks a read");
    private static final TextKey PACKED = TextKey.of("jsc.cli.datacomp.packed", "packed so far");
    private static final TextKey PACKED_OF = TextKey.of("jsc.cli.datacomp.packed_of", "%s of %s items");
    /** What installing it on a server with no bays says, after the package manager's own words. */
    public static final TextKey INSTALLED_NO_BAYS = TextKey.of("jsc.cli.datacomp.installed_no_bays",
            "datacomp: %s has no drive bays. The Data Compressor packs only the items kept on a storage server's"
                    + " bay drives; here it stays idle.");

    @Override
    public CommandScope scope() {
        return CommandScope.everywhere().fromPackage(PACKAGE);
    }

    @Override
    public String name() {
        return "datacomp";
    }

    @Override
    public CommandGroup group() {
        return CommandGroup.MACHINE;
    }

    @Override
    public Text summary() {
        return SUMMARY.text();
    }

    @Override
    public Text usage() {
        return Text.literal("status");
    }

    @Override
    public List<Text> description() {
        return List.of(ABOUT.text());
    }

    @Override
    public void run(final CliContext ctx) {
        if (!ctx.hasArgs() || !"status".equals(ctx.arg(0))) {
            ctx.out().error(CliTexts.USAGE.with(name(), usage()));
            return;
        }
        final ServerRackBlockEntity rack = ctx.computer().hostBlock() instanceof ServerRackBlockEntity at
                && at.soleComputerSlot() >= 0 ? at : null;
        final int slot = rack == null ? -1 : rack.soleComputerSlot();
        final int drives = rack == null ? 0 : rack.claimedDriveStacks(slot).size();
        final boolean packing = drives > 0 && DataCompression.on(rack, slot);
        ctx.out().styled(STATUS.with(ctx.computer().hostname(), packing ? PACKING.text() : IDLE.text()),
                packing ? CliStyle.OK : CliStyle.PLAIN);
        if (drives == 0) {
            ctx.out().row(BAY_DRIVES.text(), NO_BAYS.text());
            return;
        }
        final ServerStore store = rack.getServerStorage(slot);
        ctx.out().row(BAY_DRIVES.text(), IN_BAYS.with(drives));
        ctx.out().row(HOLDS.text(), MORE_ITEMS.text());
        ctx.out().row(COSTS.text(), MORE_TICKS.with(DataCompression.READ_WAIT_TICKS));
        ctx.out().row(PACKED.text(), PACKED_OF.with(CliText.group(store.used()), CliText.group(store.capacity())));
    }

    /** How many drives the server this prompt is on has in its bays: 0 for one with none, or no rack server. */
    static int bayDrives(final ICliComputer computer) {
        return computer.hostBlock() instanceof ServerRackBlockEntity rack && rack.soleComputerSlot() >= 0
                ? rack.claimedDriveStacks(rack.soleComputerSlot()).size() : 0;
    }
}
