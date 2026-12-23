/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import dev.jstech.computers.api.machine.ComputerBehaviour;
import dev.jstech.computers.api.machine.IComputer;
import dev.jstech.computers.api.machine.IOwnComputer;
import dev.jstech.computers.hardware.ComputerBuild;
import dev.jstech.computers.hardware.IExpansionCardSpec;
import dev.jstech.computers.machine.OpenComputer;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.core.jstechseries.network.INetworkMember;
import dev.jstech.core.jstechseries.network.NetworkCategory;
import dev.jstech.core.jstechseries.network.NetworkMembers;
import dev.jstech.core.jstechseries.network.StateRows;
import dev.jstech.core.jstechseries.network.StateTable;
import dev.jstech.core.jstechseries.operation.IOperationArgs;
import dev.jstech.core.jstechseries.operation.OperationType;
import dev.jstech.core.jstechseries.peripheral.IPeripheralOwner;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Nameable;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * A small computer of another mod's that does something of its own (computers/docs/design/api.md): a small computer
 * in everything, carrying the behaviour the mod gave it, which its data network counts as a member and asks what the
 * behaviour answers.
 */
public final class BehavingComputerBlockEntity extends SmallComputerBlockEntity implements INetworkMember, Nameable,
        IOwnComputer {

    private final ComputerBehaviour behaviour;

    BehavingComputerBlockEntity(final BlockPos pos, final BlockState state,
                                final Function<IOwnComputer, ? extends ComputerBehaviour> made) {
        super(pos, state);
        this.behaviour = made.apply(this);
        NetworkMembers.keep(this);
    }

    /** What it does besides being a computer. */
    public ComputerBehaviour behaviour() {
        return behaviour;
    }

    @Override
    public BlockPos pos() {
        return worldPosition;
    }

    @Override
    @Nullable
    public Level level() {
        return level;
    }

    @Override
    public boolean running() {
        return isRunning();
    }

    @Override
    public String name() {
        return GameText.of(getName()).english();
    }

    @Override
    public List<IExpansionCardSpec> cards() {
        final ComputerBuild build = currentBuild();
        return build == null ? List.of() : List.copyOf(build.pcieCards());
    }

    @Override
    public IPeripheralOwner ports() {
        return this;
    }

    @Override
    public Optional<IComputer> opened() {
        return OpenComputer.of((IOsHost) this);
    }

    @Override
    public NetworkCategory category() {
        return behaviour.category();
    }

    @Override
    public List<OperationType<?>> carriesOut() {
        return behaviour.carriesOut();
    }

    @Override
    public List<StateTable> tables() {
        return behaviour.tables();
    }

    @Override
    public void fillRows(final StateTable table, final StateRows rows) {
        behaviour.fillRows(table, rows);
    }

    @Override
    @Nullable
    public Text refuses(final OperationType<?> type, final IOperationArgs args) {
        return behaviour.refuses(type, args);
    }

    /** What the network calls it: the name a player gave the computer, or its block's. */
    @Override
    public Component getName() {
        return hasCustomName() ? Component.literal(customName()) : getBlockState().getBlock().getName();
    }

    @Override
    public boolean hasCustomName() {
        return !customName().isEmpty();
    }

    @Override
    @Nullable
    public Component getCustomName() {
        return hasCustomName() ? Component.literal(customName()) : null;
    }

    @Override
    protected void tickNode(final ServerLevel server) {
        super.tickNode(server);
        behaviour.tick(server);
    }
}
