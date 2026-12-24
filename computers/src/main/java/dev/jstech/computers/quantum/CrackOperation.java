/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.quantum;

import dev.jstech.computers.operation.ComputingOperations;
import dev.jstech.computers.operation.IPersistentOperation;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.computers.teracoin.Coin;
import dev.jstech.computers.teracoin.TeracoinAddress;
import dev.jstech.computers.teracoin.TeracoinSettings;
import dev.jstech.computers.teracoin.TeracoinState;
import dev.jstech.core.jstechseries.operation.OperationFailure;
import dev.jstech.core.jstechseries.operation.OperationPriority;
import dev.jstech.core.uuid.NetworkUuid;
import dev.jstech.core.uuid.NodeUuid;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

/**
 * CRACK (computers/docs/design/quantum.md): the key of a wallet found from its public key by Shor's algorithm, on a
 * processor of enough logical qubits. The key is read off the chain only as the processor is done, so a search called
 * off finds nothing. Whoever asked waits for it as long as it takes, a warm computer included; asked for by a computer
 * of the network, it is saved with the world and goes on from where it was.
 */
public final class CrackOperation extends QuantumOperation implements IPersistentOperation {

    private final QuantumTarget target;
    private final BooleanSupplier wanted;
    private final Consumer<String> found;
    /* The computer that asked, or null when it was no computer: such a search is not saved, its asker gone. */
    @Nullable
    private final KeyAsker asker;

    /** The kind it is saved under. */
    public static final String KIND = "crack";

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
        this.asker = null;
    }

    private CrackOperation(final UUID operationId, final double begun, final ServerLevel level,
                           final NetworkUuid network, final QuantumTarget target, final String label,
                           final KeyAsker asker) {
        super(operationId, begun, OperationRecord.TYPE_CRACK, level, network, QuantumProblem.walletKey(), null, label,
                FOR_EVER);
        this.target = target;
        this.wanted = asker::waits;
        // The computer that asked is handed the key before the search settles, which its disk may keep waiting.
        this.found = key -> {
        };
        this.asker = asker;
    }

    /** A search for the computer {@code node} of the network, which gets the key as a wallet's file. */
    static CrackOperation forComputer(final ServerLevel level, final NetworkUuid network, final QuantumTarget target,
                                      final String label, final NodeUuid node) {
        return new CrackOperation(UUID.randomUUID(), 0.0, level, network, target, label,
                new KeyAsker(level, network, node));
    }

    /** A search saved by {@link #saveState}, or null when what was saved no longer reads. */
    @Nullable
    public static CrackOperation restore(final CompoundTag tag, final ServerLevel level, final NetworkUuid network) {
        final String address = tag.getString("Address");
        final Coin coin = Coin.of(address);
        if (coin == null || !tag.hasUUID(ID_KEY) || !tag.hasUUID("Asker")) {
            return null;
        }
        final CrackOperation search = new CrackOperation(tag.getUUID(ID_KEY), tag.getDouble("Done"), level, network,
                new QuantumTarget(coin, address), tag.getString("Label"),
                new KeyAsker(level, network, new NodeUuid(tag.getUUID("Asker"))));
        search.setPriority(OperationPriority.byId(tag.getByte("Priority")));
        return search;
    }

    @Override
    public CompoundTag saveState(final HolderLookup.Provider registries) {
        final CompoundTag tag = new CompoundTag();
        tag.putString(KIND_KEY, KIND);
        tag.putUUID(ID_KEY, operationId());
        tag.putString("Address", target.address());
        tag.putString("Label", askedBy());
        tag.putDouble("Done", progress());
        tag.putByte("Priority", (byte) priority().id());
        if (asker != null) {
            tag.putUUID("Asker", asker.node().value());
        }
        return tag;
    }

    @Override
    public boolean isEphemeral() {
        return asker == null;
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

    /* A server that turns the attacks off lets go of those under way too: every wallet is safe from that moment. */
    @Override
    protected boolean wanted() {
        return TeracoinSettings.quantumAttacks() && wanted.getAsBoolean();
    }

    @Override
    protected OperationFailure delivered() {
        final String key = asker == null ? "" : cracked();
        return key.isEmpty() ? OperationFailure.NONE : asker.keep(target, key);
    }

    @Override
    protected void settled(final boolean answered) {
        found.accept(answered ? cracked() : "");
    }

    /* The key of the wallet searched, read off the chain; empty for a wallet it has no more, or with attacks off. */
    private String cracked() {
        return TeracoinSettings.quantumAttacks()
                ? TeracoinState.of(level().getServer()).chain(target.coin()).cracked(target.address()) : "";
    }
}
