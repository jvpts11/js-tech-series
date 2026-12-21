/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.operation.payload;

import dev.jstech.computers.program.iql.IqlDefinition;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.core.text.TextBounds;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Client to server: the Automation Manager's "New job" form. The server compiles the fields into a saved
 * IQL job (so no IQL is typed by the player): Restock below becomes {@code WHEN qty(item) < amount AS CRAFT
 * amount item}, Batch Craft becomes {@code EVERY interval AS CRAFT amount item}, and Periodic Move becomes
 * {@code EVERY interval AS MOVE amount item FROM from TO to}. Fields not used by a type are ignored.
 */
@TextHolder
public record CreateAutomationJobPayload(IHostAddress host, IHostAddress monitorPos, int jobType, String name,
                                         String item, long amount, String from, String to, String interval)
        implements CustomPacketPayload {

    /**
     * Crafts more when the network holds fewer than the amount. It does not count what is already on its way, so
     * it is a restock, not a stock kept: keeping a state is a Network Operations Engine's work.
     */
    public static final int TYPE_RESTOCK_BELOW = 0;
    public static final int TYPE_BATCH_CRAFT = 1;
    public static final int TYPE_PERIODIC_MOVE = 2;
    /** Runs a stored .iql script (its name in {@code item}) every {@code interval}. */
    public static final int TYPE_IQL_SCRIPT = 3;
    /**
     * Crafts {@code amount} of {@code item} before a forecasting model predicts its stock drops under it, looking
     * {@code interval} days ahead, one to three (computers/docs/design/ai.md).
     */
    public static final int TYPE_FORECAST = 4;
    /** The most days a Forecast job looks ahead. */
    public static final int MOST_FORECAST_DAYS = 3;

    // Why a form did not make a job.
    public static final TextKey NEEDS_NAME = TextKey.of("jsc.automation.error.needs_name", "Give the job a name.");
    public static final TextKey RESTOCK_NEEDS_ITEM =
            TextKey.of("jsc.automation.error.restock_needs_item", "Restock below needs an item.");
    public static final TextKey BATCH_CRAFT_NEEDS = TextKey.of("jsc.automation.error.batch_craft_needs",
            "Batch Craft needs an item and a valid interval (e.g. 30s, 5m).");
    public static final TextKey PERIODIC_MOVE_NEEDS = TextKey.of("jsc.automation.error.periodic_move_needs",
            "Periodic Move needs FROM, TO, and a valid interval (e.g. 30s).");
    public static final TextKey SCRIPT_JOB_NEEDS = TextKey.of("jsc.automation.error.script_job_needs",
            "An IQL Script job needs a .iql file and a valid interval (e.g. 30s).");
    public static final TextKey FORECAST_NEEDS = TextKey.of("jsc.automation.error.forecast_needs",
            "A Forecast job needs an item and how many days ahead it looks, 1 to 3.");
    public static final TextKey SCRIPT_NOT_FOUND =
            TextKey.of("jsc.automation.error.script_not_found", "Script not found on the Mainframe disk: %s");

    /*
     * What each field may hold. They arrive from a client and are kept in a job every viewer is sent again, so
     * each is held to a size a form fills in: a name, an item or script, a bus or server, and a period.
     */
    private static final int NAME_MOST = IqlDefinition.MAX_NAME;
    private static final int ITEM_MOST = 128;
    private static final int PLACE_MOST = 64;
    private static final int INTERVAL_MOST = 32;

    public static final CustomPacketPayload.Type<CreateAutomationJobPayload> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("jsc", "create_automation_job"));

    public static final StreamCodec<RegistryFriendlyByteBuf, CreateAutomationJobPayload> STREAM_CODEC =
            StreamCodec.of(CreateAutomationJobPayload::encode, CreateAutomationJobPayload::decode);

    public CreateAutomationJobPayload {
        name = TextBounds.clip(name, NAME_MOST);
        item = TextBounds.clip(item, ITEM_MOST);
        from = TextBounds.clip(from, PLACE_MOST);
        to = TextBounds.clip(to, PLACE_MOST);
        interval = TextBounds.clip(interval, INTERVAL_MOST);
    }

    private static void encode(final RegistryFriendlyByteBuf buf, final CreateAutomationJobPayload p) {
        IHostAddress.write(buf, p.host);
        IHostAddress.write(buf, p.monitorPos);
        buf.writeVarInt(p.jobType);
        buf.writeUtf(p.name, NAME_MOST);
        buf.writeUtf(p.item, ITEM_MOST);
        buf.writeVarLong(p.amount);
        buf.writeUtf(p.from, PLACE_MOST);
        buf.writeUtf(p.to, PLACE_MOST);
        buf.writeUtf(p.interval, INTERVAL_MOST);
    }

    private static CreateAutomationJobPayload decode(final RegistryFriendlyByteBuf buf) {
        final IHostAddress host = IHostAddress.read(buf);
        final IHostAddress monitorPos = IHostAddress.read(buf);
        final int type = buf.readVarInt();
        final String name = buf.readUtf(NAME_MOST);
        final String item = buf.readUtf(ITEM_MOST);
        final long amount = buf.readVarLong();
        final String from = buf.readUtf(PLACE_MOST);
        final String to = buf.readUtf(PLACE_MOST);
        final String interval = buf.readUtf(INTERVAL_MOST);
        return new CreateAutomationJobPayload(host, monitorPos, type, name, item, amount, from, to, interval);
    }

    @Override
    public CustomPacketPayload.Type<CreateAutomationJobPayload> type() {
        return TYPE;
    }
}
