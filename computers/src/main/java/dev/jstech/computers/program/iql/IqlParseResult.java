/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql;

import dev.jstech.core.text.Text;

/**
 * The outcome of parsing one IQL statement: an {@link IqlOperation} to run, an {@link IqlDefinition} for
 * the IQL Engine to store/run (a CREATE/DROP/EXEC of a saved object), a setting, a request of another mod's kind of
 * Operation ({@link IqlRunStatement}), a statement of one of the blocks for other mods ({@link IqlDeviceStatement}),
 * a MOVE to another network ({@link IqlFederatedMove}), one of the AI's statements ({@link IqlAiStatement}), one of the
 * requests about the network's Operations and their upkeep ({@link IIqlRequest}: an Operation's life, MIGRATE, SCRUB,
 * RESTORE, EXPORT, CHECK CRAFT, a composed Operation), or an error message, read in the player's language. Never an
 * exception, so the surfaces (Command Prompt, the studio) print a clean diagnostic instead of a stack trace.
 *
 * <p>{@code position} is the 0-based index of the token where parsing stopped (it is {@link #NO_POSITION}
 * when there is no meaningful spot, e.g. an empty statement). Exactly one of {@code operation}/
 * {@code definition}/{@code error} and the rest is non-null on a given result; use {@link #isDefinition()} to tell an
 * action from a Layer-2 definition.
 */
public record IqlParseResult(IqlOperation operation, IqlDefinition definition, IqlBusStatement bus,
                             IqlRedstoneStatement redstone, IqlCraftingStatement crafting, IqlRunStatement run,
                             IqlPowerStatement power, IqlKineticsStatement kinetics, IqlDeviceStatement device,
                             IqlFederatedMove federated, IqlAiStatement ai, IIqlRequest request, Text error,
                             int position) {

    /** Sentinel for "no particular token" (empty input, or a whole-statement error). */
    public static final int NO_POSITION = -1;

    public static IqlParseResult ok(final IqlOperation operation) {
        return new IqlParseResult(operation, null, null, null, null, null, null, null, null, null, null, null, null,
                NO_POSITION);
    }

    public static IqlParseResult okDefinition(final IqlDefinition definition) {
        return new IqlParseResult(null, definition, null, null, null, null, null, null, null, null, null, null, null,
                NO_POSITION);
    }

    /** A {@code SET BUS} statement, which sets one of a bus's settings. */
    public static IqlParseResult okBus(final IqlBusStatement bus) {
        return new IqlParseResult(null, null, bus, null, null, null, null, null, null, null, null, null, null,
                NO_POSITION);
    }

    /** A {@code SET REDSTONE} statement, which makes one of the computer's Redstone Interfaces read or emit. */
    public static IqlParseResult okRedstone(final IqlRedstoneStatement redstone) {
        return new IqlParseResult(null, null, null, redstone, null, null, null, null, null, null, null, null, null,
                NO_POSITION);
    }

    /** A statement that sets a Crafting Interface or a Crafting Input Router. */
    public static IqlParseResult okCrafting(final IqlCraftingStatement crafting) {
        return new IqlParseResult(null, null, null, null, crafting, null, null, null, null, null, null, null, null,
                NO_POSITION);
    }

    /** A {@code RUN} statement, a request of another mod's kind of Operation for a machine of the network. */
    public static IqlParseResult okRun(final IqlRunStatement run) {
        return new IqlParseResult(null, null, null, null, null, run, null, null, null, null, null, null, null,
                NO_POSITION);
    }

    /** An {@code UPDATE power} statement, which switches the bays of the racks with a PDU on or off. */
    public static IqlParseResult okPower(final IqlPowerStatement power) {
        return new IqlParseResult(null, null, null, null, null, null, power, null, null, null, null, null, null,
                NO_POSITION);
    }

    /** An {@code UPDATE create_kinetics} statement, which sets the speed Rotation Speed Controllers aim at. */
    public static IqlParseResult okKinetics(final IqlKineticsStatement kinetics) {
        return new IqlParseResult(null, null, null, null, null, null, null, kinetics, null, null, null, null, null,
                NO_POSITION);
    }

    /** A statement of one of the blocks for other mods: a Rotational Interface, the trains, an uplink, an order. */
    public static IqlParseResult okDevice(final IqlDeviceStatement device) {
        return new IqlParseResult(null, null, null, null, null, null, null, null, device, null, null, null, null,
                NO_POSITION);
    }

    /** A MOVE to another network, which sends what this network keeps across a federation. */
    public static IqlParseResult okFederated(final IqlFederatedMove federated) {
        return new IqlParseResult(null, null, null, null, null, null, null, null, null, federated, null, null, null,
                NO_POSITION);
    }

    /** One of the AI's statements: a SAMPLE, a TRAIN, an INFER, a LOAD or an UNLOAD. */
    public static IqlParseResult okAi(final IqlAiStatement ai) {
        return new IqlParseResult(null, null, null, null, null, null, null, null, null, null, ai, null, null,
                NO_POSITION);
    }

    /** A request about the network's Operations or their upkeep: an Operation's life, the storage's, a composed one. */
    public static IqlParseResult okRequest(final IIqlRequest request) {
        return new IqlParseResult(null, null, null, null, null, null, null, null, null, null, null, request, null,
                NO_POSITION);
    }

    public static IqlParseResult error(final Text error, final int position) {
        return new IqlParseResult(null, null, null, null, null, null, null, null, null, null, null, null, error,
                position);
    }

    /** Whether this parsed to one of the AI's statements. */
    public boolean isAi() {
        return ai != null;
    }

    /** Whether this parsed to a MOVE to another network. */
    public boolean isFederated() {
        return federated != null;
    }

    /** Whether this parsed to an {@code UPDATE power} statement. */
    public boolean isPower() {
        return power != null;
    }

    /** Whether this parsed to an {@code UPDATE create_kinetics} statement. */
    public boolean isKinetics() {
        return kinetics != null;
    }

    /** Whether this parsed to a statement of one of the blocks for other mods. */
    public boolean isDevice() {
        return device != null;
    }

    /** Whether this parsed to a statement that sets a part of the crafting network. */
    public boolean isCrafting() {
        return crafting != null;
    }

    /** Whether this parsed to a {@code SET BUS} statement. */
    public boolean isBus() {
        return bus != null;
    }

    /** Whether this parsed to a {@code SET REDSTONE} statement. */
    public boolean isRedstone() {
        return redstone != null;
    }

    /** Whether this parsed to a {@code RUN} statement. */
    public boolean isRun() {
        return run != null;
    }

    /** Whether this parsed to a request about the network's Operations or their upkeep. */
    public boolean isRequest() {
        return request != null;
    }

    /**
     * Whether this parsed to an action that reads rows, a QUERY or a COUNT, rather than one that changes something; a
     * setting or a definition reads nothing, nor does a CHECK CRAFT, which answers in a line.
     */
    public boolean isRead() {
        return operation != null && (operation.verb() == IqlVerb.QUERY || operation.verb() == IqlVerb.COUNT);
    }

    public boolean ok() {
        return error == null;
    }

    /** Whether this parsed to a Layer-2 definition (CREATE/DROP/EXEC) rather than an immediate action. */
    public boolean isDefinition() {
        return definition != null;
    }
}
