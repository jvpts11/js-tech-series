/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.quantum;

import dev.jstech.computers.operation.ComputingOperations;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.teracoin.TeracoinAddress;
import dev.jstech.computers.teracoin.TeracoinState;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import net.minecraft.server.level.ServerLevel;

/**
 * CRACK (computers/docs/design/quantum.md): the key of a wallet found from its public key by Shor's algorithm, on a
 * processor of enough logical qubits. The key is read off the chain only as the processor is done, so a search called
 * off finds nothing. Whoever asked waits for it as long as it takes, a warm computer included.
 */
public final class CrackOperation extends QuantumOperation {

    private final QuantumTarget target;
    private final BooleanSupplier wanted;
    private final Consumer<String> found;

    /**
     * @param target the wallet whose key is searched
     * @param label  who asked for it
     * @param wanted whether whoever asked still waits for the key; no longer, and the search is let go of
     * @param found  hears the key as the search settles, or nothing when it found none
     */
    public CrackOperation(final ServerLevel level, final NetworkUuid network, final QuantumTarget target,
                          final String label, final BooleanSupplier wanted, final Consumer<String> found) {
        super(OperationRecord.TYPE_CRACK, level, network, QuantumProblem.walletKey(), null, label, FOR_EVER);
        this.target = target;
        this.wanted = wanted;
        this.found = found;
    }

    /** The wallet whose key is searched. */
    public QuantumTarget target() {
        return target;
    }

    @Override
    public String typeId() {
        return ComputingOperations.CRACK;
    }

    @Override
    protected String about() {
        return super.about() + " " + TeracoinAddress.shortForm(target.address());
    }

    @Override
    protected boolean wanted() {
        return wanted.getAsBoolean();
    }

    @Override
    protected void settled(final boolean answered) {
        found.accept(answered ? TeracoinState.of(level().getServer()).chain(target.coin()).cracked(target.address())
                : "");
    }
}
