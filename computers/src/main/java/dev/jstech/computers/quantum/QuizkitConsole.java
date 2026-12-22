/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.quantum;

import dev.jstech.computers.advancement.JscEvents;
import dev.jstech.computers.block.DataWires;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.blockentity.QuantumComputerBlockEntity;
import dev.jstech.computers.hardware.QpuSpec;
import dev.jstech.computers.machine.FileService;
import dev.jstech.computers.operation.INetworkOperation;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.ProgramVersions;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.program.cli.CliLine;
import dev.jstech.computers.program.cli.CliSpan;
import dev.jstech.computers.program.cli.CliStyle;
import dev.jstech.computers.teracoin.Coin;
import dev.jstech.computers.teracoin.TeracoinAddress;
import dev.jstech.computers.teracoin.TeracoinChain;
import dev.jstech.computers.teracoin.TeracoinState;
import dev.jstech.computers.teracoin.WalletFiles;
import dev.jstech.core.text.Text;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.random.RandomGenerator;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

/**
 * Quizkit as a computer's prompt reaches it (computers/docs/design/quantum.md): the quantum computers of its network
 * and their jobs, and the search for a wallet's key, whose answer it saves as a wallet's file on the computer that
 * asked. It waits for that answer while the computer is on; switched off, the search is let go of.
 */
public final class QuizkitConsole {

    private final IOsHost host;
    @Nullable
    private final BlockEntity machine;
    private final ServerLevel level;
    /* The name the network's log has for whoever asked. */
    private final String name;

    /* The columns of a quantum computer's line, name, qubits, gates, status and jobs, and of a job's. */
    private static final int[] BACKEND_COLUMNS = {0, 16, 25, 42, 56};
    private static final int[] JOB_COLUMNS = {0, 30, 40, 56, 70};
    /* The letters of an address a found wallet's file is named by, its start left out as every one has it. */
    private static final int NAMED_FROM = 5;
    private static final int NAMED_TO = 13;
    private static final RandomGenerator RANDOM = new SecureRandom();

    public QuizkitConsole(final IOsHost host, final @Nullable BlockEntity machine, final ServerLevel level,
                          final String name) {
        this.host = host;
        this.machine = machine;
        this.level = level;
        this.name = name;
    }

    /** The network's quantum computers, a line each. */
    public List<CliLine> backends() {
        final List<QuantumComputerBlockEntity> all = QuantumNetwork.of(level).on(host.networkUuid());
        if (all.isEmpty()) {
            return List.of(new CliLine(QuizkitTexts.NO_BACKENDS.text(), CliStyle.DIM));
        }
        final List<CliLine> out = new ArrayList<>();
        out.add(new CliLine(QuizkitTexts.BANNER.with(ProgramVersions.of(Programs.QUIZKIT)), CliStyle.CYAN));
        out.add(cells(BACKEND_COLUMNS, CliStyle.WARN, QuizkitTexts.NAME.text(), QuizkitTexts.QUBITS.text(),
                QuizkitTexts.GATES.text(), QuizkitTexts.STATUS.text(), QuizkitTexts.JOBS.text()));
        for (final QuantumComputerBlockEntity each : all) {
            final QpuSpec spec = each.spec();
            out.add(cells(BACKEND_COLUMNS, each.ready() ? CliStyle.OK : CliStyle.PLAIN, Text.literal(each.hostname()),
                    Text.literal(spec == null ? "-" : grouped(spec.logicalQubits())),
                    Text.literal(spec == null ? "-" : grouped(spec.gateBudget())), each.shown().word().text(),
                    Text.literal(Integer.toString(each.queued()))));
        }
        return out;
    }

    /** The problems they are on, a line each, as the network's log has them. */
    public List<CliLine> jobs() {
        final MainframeBlockEntity mainframe = mainframe();
        final List<CliLine> out = new ArrayList<>();
        if (mainframe != null) {
            for (final INetworkOperation operation : mainframe.liveOperations()) {
                if (operation instanceof QuantumOperation quantum) {
                    out.add(job(quantum));
                }
            }
        }
        if (out.isEmpty()) {
            return List.of(new CliLine(QuizkitTexts.NO_JOBS.text(), CliStyle.DIM));
        }
        out.addFirst(cells(JOB_COLUMNS, CliStyle.WARN, QuizkitTexts.PROBLEM.text(), QuizkitTexts.QUBITS.text(),
                QuizkitTexts.ON.text(), QuizkitTexts.STATUS.text(), QuizkitTexts.DONE.text()));
        return out;
    }

    /** Asks the network for the key of {@code address}, and says what came of asking. */
    public CliLine shor(final String address) {
        final MainframeBlockEntity mainframe = mainframe();
        final String shown = TeracoinAddress.shortForm(address);
        final QuantumProblem search = QuantumProblem.walletKey();
        final Text barred = switch (WalletSearches.bar(level, mainframe, address)) {
            case NONE -> Text.EMPTY;
            case SWITCHED_OFF -> QuizkitTexts.SWITCHED_OFF.text();
            case NO_NETWORK -> QuizkitTexts.NO_NETWORK.text();
            case NO_WALLET -> QuizkitTexts.NO_WALLET.with(shown);
            case QUANTUM_SAFE -> QuizkitTexts.QUANTUM_SAFE.with(shown);
            case NOT_EXPOSED -> QuizkitTexts.NOT_EXPOSED.with(shown);
            case TOO_SMALL -> QuizkitTexts.TOO_SMALL.with(grouped(search.qubits()), grouped(search.gates()));
            case SEARCHED -> QuizkitTexts.SEARCHED.with(shown);
        };
        if (!barred.isEmpty() || mainframe == null) {
            return new CliLine(barred, CliStyle.ERROR);
        }
        final QuantumTarget target = new QuantumTarget(Coin.of(address), address);
        final CrackOperation sent = WalletSearches.search(mainframe, target, name, this::on, key -> keep(target, key));
        return sent == null ? new CliLine(QuizkitTexts.NO_NETWORK.text(), CliStyle.ERROR)
                : new CliLine(QuizkitTexts.SENT.with(shown, fileName(target) + WalletFiles.EXTENSION), CliStyle.OK);
    }

    /* Whether the computer that asked still runs. */
    private boolean on() {
        return (machine == null || !machine.isRemoved()) && host.isRunning();
    }

    /*
     * Saves the key found as a wallet's file. A wallet's file always has a Teracoin address: one found on Ethera's
     * chain is kept beside a new one.
     */
    private void keep(final QuantumTarget target, final String key) {
        if (key.isEmpty() || host.services() == null || host.services().files() == null) {
            return;
        }
        JscEvents.awardHost(host, JscEvents.WALLET_CRACKED, "");
        final FileService files = host.services().files();
        final TeracoinChain.Keys found = new TeracoinChain.Keys(target.address(), key);
        final boolean teracoin = target.coin() == Coin.TRC;
        final TeracoinState state = TeracoinState.of(level.getServer());
        final TeracoinChain.Keys kept = teracoin ? found : state.chain().createWallet(RANDOM);
        final String path = WalletFiles.write(files, WalletFiles.folder(host), fileName(target), kept, (char) 0);
        if (teracoin) {
            return;
        }
        state.setDirty();
        if (path == null) {
            state.chain().forget(kept.address());
        } else {
            WalletFiles.read(files, path).ifPresent(wallet -> WalletFiles.addEthera(files, wallet, found));
        }
    }

    private @Nullable MainframeBlockEntity mainframe() {
        return DataWires.mainframeOf(level, host.networkUuid());
    }

    private static String fileName(final QuantumTarget target) {
        return target.address().substring(NAMED_FROM, NAMED_TO);
    }

    private static CliLine job(final QuantumOperation quantum) {
        final OperationRecord record = quantum.liveRecord();
        final int done = (int) Math.floor(quantum.progress() * 100.0);
        return cells(JOB_COLUMNS, record.status() == OperationRecord.STATUS_PROCESSING ? CliStyle.PLAIN : CliStyle.DIM,
                Text.literal(record.moves().getFirst().from()), Text.literal(grouped(quantum.problem().qubits())),
                Text.literal(quantum.computerName().isEmpty() ? "-" : quantum.computerName()),
                OperationRecord.statusText(record.status()), Text.literal(done + "%"));
    }

    private static CliLine cells(final int[] columns, final CliStyle style, final Text... texts) {
        final List<CliSpan> spans = new ArrayList<>();
        for (int n = 0; n < texts.length; n++) {
            if (columns[n] > 0) {
                spans.add(CliSpan.pad(columns[n]));
            }
            spans.add(new CliSpan(texts[n], style));
        }
        return CliLine.of(spans.toArray(new CliSpan[0]));
    }

    private static String grouped(final long number) {
        return String.format(Locale.ROOT, "%,d", number);
    }
}
