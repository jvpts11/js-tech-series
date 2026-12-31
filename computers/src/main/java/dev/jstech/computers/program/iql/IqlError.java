/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program.iql;

import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;

/**
 * A statement the query language cannot read, and why.
 *
 * <p>The reason is a sentence, read in the player's language wherever a statement is typed; as a Java exception it
 * reads in English, the language the machine keeps its logs in. The language's own words (a verb, a clause, a
 * token that was typed) are data inside it and stay as they are.
 */
@TextHolder
public final class IqlError extends IllegalArgumentException {

    private final transient Text text;

    private static final long serialVersionUID = 1L;

    // A statement.
    static final TextKey EMPTY_STATEMENT = TextKey.of("jsc.iql.error.empty_statement", "empty statement");
    static final TextKey UNKNOWN_VERB = TextKey.of("jsc.iql.error.unknown_verb", "unknown verb: %s");
    static final TextKey NO_EXPLAIN = TextKey.of("jsc.iql.error.no_explain",
            "this engine does not explain its plans: NextgreIQL and the Prophet Database do");
    static final TextKey UNEXPECTED_TOKEN = TextKey.of("jsc.iql.error.unexpected_token", "unexpected token: %s");
    static final TextKey EXPECTED = TextKey.of("jsc.iql.error.expected", "expected %s");
    static final TextKey EXPECTED_GOT = TextKey.of("jsc.iql.error.expected_got", "expected %s, got: %s");
    static final TextKey PERCENTAGE = TextKey.of("jsc.iql.error.percentage",
            "percentage quantities are not supported yet: %s");
    static final TextKey UNKNOWN_PRIORITY = TextKey.of("jsc.iql.error.unknown_priority",
            "unknown priority level: %s (expected LOW, MEDIUM_LOW, MEDIUM, MEDIUM_HIGH or HIGH)");
    static final TextKey LIMIT_PERCENTAGE = TextKey.of("jsc.iql.error.limit_percentage",
            "LIMIT takes a row count, not a percentage: %s");
    static final TextKey DELETE_NEEDS_TO = TextKey.of("jsc.iql.error.delete_needs_to",
            "DELETE exports out of the network and needs a TO destination");
    static final TextKey MOVE_NEEDS_BOTH = TextKey.of("jsc.iql.error.move_needs_both",
            "MOVE is internal and needs both FROM and TO");
    static final TextKey NO_TO = TextKey.of("jsc.iql.error.no_to", "%s has no TO destination");
    static final TextKey INVENTORY_ONLY_INSERT = TextKey.of("jsc.iql.error.inventory_only_insert",
            "Only INSERT takes FROM INVENTORY: what you carry goes into the network");
    static final TextKey INVENTORY_ONLY_MOVE = TextKey.of("jsc.iql.error.inventory_only_move",
            "Only MOVE takes TO INVENTORY: what this computer holds comes to you");
    static final TextKey INVENTORY_FROM_THIS_COMPUTER = TextKey.of("jsc.iql.error.inventory_from_this_computer",
            "MOVE ... TO INVENTORY takes from this computer, with no FROM: a SELECT brings things here first");
    static final TextKey NOT_ON_READ = TextKey.of("jsc.iql.error.not_on_read", "%s is not valid on a read");

    // An UPDATE's SET.
    static final TextKey UPDATE_NEEDS_SET = TextKey.of("jsc.iql.error.update_needs_set",
            "UPDATE needs SET and what the card is to do, after the item");
    static final TextKey UNKNOWN_ACTION = TextKey.of("jsc.iql.error.unknown_action",
            "unknown action: %s (expected SMELT, ENCHANT, REPAIR, COMBINE or NAME)");
    static final TextKey OFFER_RANGE = TextKey.of("jsc.iql.error.offer_range", "an offer is 1, 2 or 3, not %s");
    static final TextKey NAME_TOO_LONG = TextKey.of("jsc.iql.error.name_too_long",
            "a name is at most %s characters long");
    static final TextKey CONDITION_TOO_DEEP = TextKey.of("jsc.iql.error.condition_too_deep",
            "a condition nests at most %s NOTs and brackets deep");
    static final TextKey CONDITION_TOO_LONG = TextKey.of("jsc.iql.error.condition_too_long",
            "a condition compares at most %s things");
    static final TextKey NO_WITH = TextKey.of("jsc.iql.error.no_with", "%s takes no WITH");
    static final TextKey COMBINE_NEEDS_WITH = TextKey.of("jsc.iql.error.combine_needs_with",
            "COMBINE needs WITH and the item it adds");

    // What was expected where a statement stopped making sense.
    static final TextKey A_VERB = TextKey.of("jsc.iql.expected.verb", "a verb");
    static final TextKey AN_ITEM = TextKey.of("jsc.iql.expected.item", "an item");
    static final TextKey AN_OBJECT = TextKey.of("jsc.iql.expected.object", "an object to query");
    static final TextKey A_QUANTITY = TextKey.of("jsc.iql.expected.quantity", "a quantity");
    static final TextKey A_SOURCE = TextKey.of("jsc.iql.expected.source", "a location after FROM");
    static final TextKey A_DESTINATION = TextKey.of("jsc.iql.expected.destination", "a location after TO");
    static final TextKey A_SORT_FIELD = TextKey.of("jsc.iql.expected.sort_field", "a sort field after ORDER BY");
    static final TextKey A_LEVEL = TextKey.of("jsc.iql.expected.level",
            "a level after PRIORITY (LOW, MEDIUM_LOW, MEDIUM, MEDIUM_HIGH, HIGH)");
    static final TextKey A_ROW_COUNT = TextKey.of("jsc.iql.expected.row_count", "a row count after LIMIT");
    static final TextKey A_FIELD = TextKey.of("jsc.iql.expected.field", "a field name");
    static final TextKey AN_OPERATOR = TextKey.of("jsc.iql.expected.operator", "a comparison operator");
    static final TextKey A_VALUE = TextKey.of("jsc.iql.expected.value", "a value");
    static final TextKey AN_ACTION = TextKey.of("jsc.iql.expected.action",
            "an action after SET (SMELT, ENCHANT, REPAIR, COMBINE, NAME)");
    static final TextKey AN_OFFER = TextKey.of("jsc.iql.expected.offer", "an offer after OFFER (1, 2 or 3)");
    static final TextKey A_NAME = TextKey.of("jsc.iql.expected.name", "a name in quotes after NAME");
    static final TextKey A_PATTERN_NAME = TextKey.of("jsc.iql.expected.pattern_name",
            "a pattern's name in quotes after PATTERN");
    static final TextKey A_BACKUP_JOB = TextKey.of("jsc.iql.expected.backup_job", "the name of a backup job");
    static final TextKey WHAT_TO_SAY = TextKey.of("jsc.iql.expected.what_to_say", "what to say, in quotes");
    static final TextKey A_ROOM = TextKey.of("jsc.iql.expected.room", "a room's name in quotes after IN");
    static final TextKey AN_OPERATION_ID = TextKey.of("jsc.iql.expected.operation_id",
            "an Operation's id, as QUERY operations shows it, or *");
    static final TextKey A_NETWORK = TextKey.of("jsc.iql.expected.network", "a network's name after TO NETWORK");
    static final TextKey A_NETWORK_NAME = TextKey.of("jsc.iql.expected.network_name", "a network's name");
    static final TextKey A_LOCK_NAME = TextKey.of("jsc.iql.expected.lock_name", "a lock's name");
    static final TextKey A_MEMORY_MACHINE = TextKey.of("jsc.iql.expected.memory_machine",
            "the machine whose memory keeps the copy, after ON");
    static final TextKey A_BLOCK = TextKey.of("jsc.iql.expected.block", "the joining block's name after VIA");
    static final TextKey A_DURATION = TextKey.of("jsc.iql.expected.duration", "a time, as 30s, 10m or 2h");
    static final TextKey A_COMPARISON = TextKey.of("jsc.iql.expected.comparison",
            "a comparison: >=, >, <=, < or =");
    static final TextKey AN_ADDRESS = TextKey.of("jsc.iql.expected.address",
            "the address Create's packages are packed for, after ADDRESS");
    static final TextKey ADDRESS_CREATE_ONLY = TextKey.of("jsc.iql.error.address_create_only",
            "ADDRESS is said of a SEND TO CREATE only, whose packages carry one on their way out");

    // The clauses only some requests take.
    static final TextKey LOCK_ONLY = TextKey.of("jsc.iql.error.lock_only", "%s is said of a LOCK only");
    static final TextKey ON_NEEDS_NETWORK = TextKey.of("jsc.iql.error.on_needs_network",
            "ON names another network as ON NETWORK '%s'; a machine after ON is said of a LOCK IN MEMORY only");
    static final TextKey HELD_ONLY = TextKey.of("jsc.iql.error.held_only",
            "%s is said of a request that takes items only");
    static final TextKey USING_ONLY = TextKey.of("jsc.iql.error.using_only",
            "USING LOCK is said of a request that takes items only");
    static final TextKey MEMORY_ON_ONLY = TextKey.of("jsc.iql.error.memory_on_only",
            "ON a machine and FOR NETWORK are said of a LOCK IN MEMORY only");
    static final TextKey NO_PLACE_HERE = TextKey.of("jsc.iql.error.no_place_here",
            "%s reaches no network beyond its own");
    static final TextKey SEND_NEEDS_PLACE = TextKey.of("jsc.iql.error.send_needs_place",
            "SEND needs where to: TO NETWORK 'name', or TO AE2, RS or CREATE");
    static final TextKey RECEIVE_NEEDS_PLACE = TextKey.of("jsc.iql.error.receive_needs_place",
            "RECEIVE needs where from: FROM NETWORK 'name', FROM ANY NETWORK, or FROM AE2, RS or CREATE");
    static final TextKey FOREIGN_NOT_HERE = TextKey.of("jsc.iql.error.foreign_not_here",
            "another mod's network takes SEND, RECEIVE and QUERY only");

    // The requests worded their own way: an Operation's life, the storage's upkeep, a composed Operation.
    static final TextKey REQUEST_NOT_HERE = TextKey.of("jsc.iql.error.request_not_here",
            "this machine cannot ask that of the network: run it on a computer of the network or as a job");
    static final TextKey A_TIER = TextKey.of("jsc.iql.expected.tier", "a kind of disk after TIER: hdd, ssd or nvme");
    static final TextKey UNKNOWN_TIER = TextKey.of("jsc.iql.error.unknown_tier",
            "%s is no kind of disk: hdd, ssd or nvme");
    static final TextKey A_TABLE = TextKey.of("jsc.iql.expected.table", "a table after TABLE");
    static final TextKey A_FILE = TextKey.of("jsc.iql.expected.file", "a file after TO, in quotes");
    static final TextKey A_STEP = TextKey.of("jsc.iql.expected.step", "a step between THEN and THEN");
    static final TextKey TOO_MANY_STEPS = TextKey.of("jsc.iql.error.too_many_steps",
            "a composed Operation takes at most %s steps");
    static final TextKey PREP_ORDER = TextKey.of("jsc.iql.error.prep_order",
            "the verbs in front go LOCK, FETCH, CRAFT, each once, and CRAFT is not in front of a CRAFT");
    static final TextKey FETCH_NEEDS_REQUEST = TextKey.of("jsc.iql.error.fetch_needs_request",
            "FETCH brings what the request after it lacks, so it goes in front of one: FETCH CRAFT 64 torch");
    static final TextKey NOT_A_STEP = TextKey.of("jsc.iql.error.not_a_step",
            "%s is not a step: a step is a LOCK, SELECT, MOVE, SEND, RECEIVE, DELETE or CRAFT, and only CRAFT, "
                    + "SELECT, MOVE, SEND and DELETE take verbs in front");

    // A condition.
    static final TextKey UNKNOWN_OPERATOR = TextKey.of("jsc.iql.error.unknown_operator", "unknown operator: %s");

    // A saved object.
    static final TextKey CREATE_WHAT =
            TextKey.of("jsc.iql.error.create_what", "CREATE makes a DATABASE, a TABLE, a VIEW, a PROCEDURE, a JOB, "
                    + "a TRIGGER or a VECTOR INDEX; a model is made in the Neural Manager, or trained by TRAIN MODEL");
    static final TextKey NEEDS_NAME_AND_BODY = TextKey.of("jsc.iql.error.needs_name_and_body",
            "CREATE %s needs a name and an AS body");
    static final TextKey EXPECTED_AS = TextKey.of("jsc.iql.error.expected_as", "expected AS after the %s name");
    static final TextKey NEEDS_BODY = TextKey.of("jsc.iql.error.needs_body", "CREATE %s needs a body after AS");
    static final TextKey JOB_NEEDS_TRIGGER = TextKey.of("jsc.iql.error.job_needs_trigger",
            "CREATE JOB needs a trigger: EVERY <duration> or WHEN <condition>");
    static final TextKey JOB_NEEDS_BODY = TextKey.of("jsc.iql.error.job_needs_body",
            "CREATE JOB needs a body before its trigger");
    static final TextKey TRIGGER_NEEDS_VALUE = TextKey.of("jsc.iql.error.trigger_needs_value",
            "CREATE JOB trigger needs a value");
    static final TextKey DROP_NEEDS_NAME = TextKey.of("jsc.iql.error.drop_needs_name", "DROP %s needs a name");
    static final TextKey EXEC_NEEDS_NAME = TextKey.of("jsc.iql.error.exec_needs_name", "EXEC needs a procedure name");

    // A procedure's parameters.
    static final TextKey PARAM_DECLARATION = TextKey.of("jsc.iql.error.param_declaration",
            "cannot read the parameter %s: write @name and its type, as @min INT");
    static final TextKey PARAM_TWICE = TextKey.of("jsc.iql.error.param_twice", "the parameter %s is declared twice");
    static final TextKey PARAM_MISSING = TextKey.of("jsc.iql.error.param_missing",
            "the procedure needs a value for %s");
    static final TextKey PARAM_UNKNOWN = TextKey.of("jsc.iql.error.param_unknown", "the procedure has no parameter %s");
    static final TextKey PARAM_TOO_MANY = TextKey.of("jsc.iql.error.param_too_many",
            "the procedure takes %s values, not more");
    static final TextKey PARAM_TYPE = TextKey.of("jsc.iql.error.param_type", "%s is not a value of type %s for %s");
    static final TextKey PARAM_QUOTE = TextKey.of("jsc.iql.error.param_quote",
            "the value for %s holds a double quote, which this statement cannot carry");
    static final TextKey CONNECTION_PIECE = TextKey.of("jsc.iql.error.connection_piece",
            "cannot read %s in the connection string: write Key=value, as Server=mainframe;Database=shop");
    static final TextKey CONNECTION_KEY = TextKey.of("jsc.iql.error.connection_key",
            "the connection string has no key %s: Server, Port, Database and User are the ones it takes");
    static final TextKey CONNECTION_SERVER = TextKey.of("jsc.iql.error.connection_server",
            "the connection string names no Server");
    static final TextKey CONNECTION_PORT = TextKey.of("jsc.iql.error.connection_port",
            "%s is no port: a port is a number from 1 to 65535");
    static final TextKey WAIT_NEEDS_TIME = TextKey.of("jsc.iql.error.wait_needs_time",
            "WAIT needs how long, as WAIT 30 (seconds), WAIT 100t (ticks) or WAIT 5m");

    // A bus's settings.
    static final TextKey BUS_NEEDS_NAME = TextKey.of("jsc.iql.error.bus_needs_name",
            "SET BUS needs the bus's name, in quotes when it has spaces");
    static final TextKey BUS_NEEDS_SETTING = TextKey.of("jsc.iql.error.bus_needs_setting",
            "SET BUS needs a setting: ON, OFF, MODE, FILTER, MATCH, KEEP, MAX, PRIORITY, WHEN, AFTER BUS or ACCESS");
    static final TextKey BUS_UNKNOWN_SETTING = TextKey.of("jsc.iql.error.bus_unknown_setting",
            "a bus has no setting %s");
    static final TextKey NOT_AN_HOUR = TextKey.of("jsc.iql.error.not_an_hour", "not an hour of the day: %s");

    // A Crafting Interface's settings, and a Crafting Input Router's.
    static final TextKey INTERFACE_NEEDS_NAME = TextKey.of("jsc.iql.error.interface_needs_name",
            "%s needs the interface's name, in quotes when it has spaces");
    static final TextKey INTERFACE_NEEDS_SETTING = TextKey.of("jsc.iql.error.interface_needs_setting",
            "SET INTERFACE needs a setting: EXCLUSIVE, MAX JOBS or ROUTE");
    static final TextKey INTERFACE_UNKNOWN_SETTING = TextKey.of("jsc.iql.error.interface_unknown_setting",
            "an interface has no setting %s");
    static final TextKey ROUTER_NEEDS_NAME = TextKey.of("jsc.iql.error.router_needs_name",
            "%s needs the router's name, in quotes when it has spaces");
    static final TextKey RENAME_NEEDS_TO = TextKey.of("jsc.iql.error.rename_needs_to",
            "RENAME needs TO and the new name");
    static final TextKey A_PATTERN = TextKey.of("jsc.iql.expected.pattern", "the pattern's name");
    static final TextKey AN_INPUT = TextKey.of("jsc.iql.expected.input", "one of the pattern's inputs");
    static final TextKey A_ROUTER = TextKey.of("jsc.iql.expected.router", "the router's name");

    // A Redstone Interface's mode.
    static final TextKey REDSTONE_NEEDS_NAME = TextKey.of("jsc.iql.error.redstone_needs_name",
            "SET REDSTONE needs the interface's name, in quotes when it has spaces");
    static final TextKey REDSTONE_NEEDS_MODE = TextKey.of("jsc.iql.error.redstone_needs_mode",
            "SET REDSTONE needs IN, or OUT and a strength from 0 to 15");
    static final TextKey NOT_A_STRENGTH = TextKey.of("jsc.iql.error.not_a_strength",
            "not a redstone strength, which runs from 0 to 15: %s");
    static final TextKey A_LIST = TextKey.of("jsc.iql.error.a_list", "a list of items");
    static final TextKey A_COUNT = TextKey.of("jsc.iql.error.a_count", "a count");

    // A RUN of another mod's kind of Operation.
    static final TextKey RUN_NEEDS_KIND = TextKey.of("jsc.iql.error.run_needs_kind",
            "RUN needs the id of a kind of Operation, as mod:kind");
    static final TextKey NOT_A_KIND = TextKey.of("jsc.iql.error.not_a_kind",
            "not the id of a kind of Operation, which is written mod:kind: %s");
    static final TextKey CLAUSE_TWICE = TextKey.of("jsc.iql.error.clause_twice", "%s is said twice");
    static final TextKey RUN_FIELD_NEEDS_VALUE = TextKey.of("jsc.iql.error.run_field_needs_value",
            "WITH needs each field as name = value, the next one after a comma: %s");
    static final TextKey FIELD_TWICE = TextKey.of("jsc.iql.error.field_twice", "the field %s is given twice");
    static final TextKey A_MACHINE = TextKey.of("jsc.iql.expected.machine", "the machine's name or position");

    // An UPDATE of the power of a rack's bays.
    static final TextKey POWER_NEEDS_ON = TextKey.of("jsc.iql.error.power_needs_on",
            "UPDATE power sets one column, on: SET on = yes, or SET on = no");

    // An UPDATE of the speed a Rotation Speed Controller aims at.
    static final TextKey KINETICS_NEEDS_SPEED = TextKey.of("jsc.iql.error.kinetics_needs_speed",
            "UPDATE create_kinetics sets one column, target_speed: SET target_speed = and a speed in RPM");

    // The statements of the blocks for other mods.
    static final TextKey NOT_A_NUMBER = TextKey.of("jsc.iql.error.not_a_number", "not a whole number: %s");
    static final TextKey NOT_A_FLAG = TextKey.of("jsc.iql.error.not_a_flag", "not yes or no: %s");
    static final TextKey NOT_A_SPEED = TextKey.of("jsc.iql.error.not_a_speed",
            "not a speed from -256 to 256 RPM: %s");
    static final TextKey ROTATION_NEEDS_MODE = TextKey.of("jsc.iql.error.rotation_needs_mode",
            "SET ROTATION 'name' takes READ, or DRIVE and a speed in RPM, then its capacity in su if wanted");
    static final TextKey TRAINS_NEEDS_SET = TextKey.of("jsc.iql.error.trains_needs_set",
            "UPDATE create_trains sets held = yes or no, or at_platform = no to send a train on");
    static final TextKey SCHEDULE_NEEDS_WHAT = TextKey.of("jsc.iql.error.schedule_needs_what",
            "UPDATE create_schedule sets one column, what: SET what = and a station's name in quotes");
    static final TextKey ORDER_NEEDS_FROM = TextKey.of("jsc.iql.error.order_needs_from",
            "ORDER takes an amount, an item in quotes and FROM CREATE, then VIA and an uplink's name if wanted");
    static final TextKey UPLINK_NEEDS_SETTING = TextKey.of("jsc.iql.error.uplink_needs_setting",
            "SET UPLINK 'name' takes KEEP and a number, ORDERS TAKE or REFUSE, or CRAFTS ON or OFF");

    // The AI's statements (computers/docs/design/ai.md).
    static final TextKey SAMPLE_NEEDS_INTO = TextKey.of("jsc.iql.error.sample_needs_into",
            "SAMPLE takes an amount and an item, or STOCK OF or PLANS OF and a name, then INTO and a dataset's path");
    static final TextKey TRAIN_NEEDS_ON = TextKey.of("jsc.iql.error.train_needs_on",
            "TRAIN takes MODEL and a model's name, then ON and a dataset's path");
    static final TextKey INFER_NEEDS_ITEM = TextKey.of("jsc.iql.error.infer_needs_item",
            "INFER takes an amount and an item, then INTO a server or USING MODEL a model if wanted");
    static final TextKey LOAD_NEEDS_MACHINE = TextKey.of("jsc.iql.error.load_needs_machine",
            "%s takes MODEL and a model's name, then the machine it goes %s");
    static final TextKey CHECKPOINT_RANGE = TextKey.of("jsc.iql.error.checkpoint_range",
            "a checkpoint is written every 1 minute to 2 hours: %s");

    // A duration.
    static final TextKey EMPTY_DURATION = TextKey.of("jsc.iql.error.empty_duration", "empty duration");
    static final TextKey NOT_A_DURATION = TextKey.of("jsc.iql.error.not_a_duration", "not a duration: %s");
    static final TextKey NEGATIVE_DURATION = TextKey.of("jsc.iql.error.negative_duration",
            "duration must be >= 0: %s");
    static final TextKey UNKNOWN_UNIT = TextKey.of("jsc.iql.error.unknown_unit", "unknown duration unit '%s' in: %s");

    public IqlError(final Text text) {
        super(text.english());
        this.text = text;
    }

    /** Why the statement could not be read, in the player's language. */
    public Text text() {
        return this.text;
    }

    /** Says why, with {@code args} as the key's data. */
    static IqlError of(final TextKey key, final Object... args) {
        return new IqlError(key.with(args));
    }
}
