/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.database;

import dev.jstech.computers.program.iql.query.IqlDialect;
import dev.jstech.computers.program.iql.query.QueryTexts;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * A refusal of the databases as the running engine says it (computers/docs/design/databases.md), numbered as its
 * original numbers its errors: the Midsoft IQL Server's {@code Msg 3708:}, Prophet YourIQL's {@code ERROR 1044:}, the
 * Prophet Database's {@code ORA-01031:}, NextgreIQL's plain {@code ERROR:}.
 */
@TextHolder
public final class EngineMessages {

    private static final TextKey MIDSOFT = TextKey.of("jsc.database.msg.midsoft", "Msg %s: %s");
    private static final TextKey NEXTGRE = TextKey.of("jsc.database.msg.nextgre", "ERROR:  %s");
    private static final TextKey YOURIQL = TextKey.of("jsc.database.msg.youriql", "ERROR %s: %s");
    private static final TextKey PROPHET = TextKey.of("jsc.database.msg.prophet", "ORA-%s: %s");
    /* Each refusal's numbers: the Midsoft IQL Server's, Prophet YourIQL's and the Prophet Database's. */
    private static final Map<String, int[]> NUMBERS = new HashMap<>();

    static {
        number(DatabaseTexts.EXISTS, 1801, 1007, 1543);
        number(DatabaseTexts.NO_DATABASE, 911, 1049, 1918);
        number(DatabaseTexts.NO_SERVER, 5009, 1105, 1119);
        number(DatabaseTexts.LAST_MASTER_SERVER, 5014, 1105, 1119);
        number(DatabaseTexts.MASTER_DROP, 3708, 1044, 1031);
        number(DatabaseTexts.MASTER_TRUNCATE, 3708, 1044, 1031);
        number(DatabaseTexts.MASTER_ALTER, 3708, 1044, 1031);
        number(DatabaseTexts.HOLDS_ITEMS, 3730, 3730, 2449);
        number(DatabaseTexts.TABLE_HOLDS_ITEMS, 3730, 3730, 2449);
        number(DatabaseTexts.TABLE_EXISTS, 2714, 1050, 955);
        number(DatabaseTexts.NO_TABLE, 208, 1146, 942);
        number(DatabaseTexts.SYSTEM_TABLE, 4405, 1288, 1031);
        number(DatabaseTexts.ITEM_TABLE_ROWS, 4406, 1471, 1732);
        number(DatabaseTexts.NO_COLUMN, 207, 1054, 904);
        number(DatabaseTexts.KEY_COLUMN, 5074, 1829, 12992);
        number(DatabaseTexts.WRONG_COUNT, 213, 1136, 947);
        number(DatabaseTexts.WRONG_TYPE, 245, 1366, 1722);
        number(DatabaseTexts.NOT_NULL, 515, 1048, 1400);
        number(DatabaseTexts.PRIMARY_KEY, 2627, 1062, 1);
        number(DatabaseTexts.UNIQUE, 2627, 1062, 1);
        number(DatabaseTexts.NO_TRANSACTION, 3902, 1399, 1086);
        number(DatabaseTexts.ALREADY_IN_TRANSACTION, 3903, 1400, 1453);
        number(DatabaseTexts.ITEMS_IN_TRANSACTION, 3910, 1568, 1453);
        number(DatabaseTexts.NOT_IN_TRANSACTION, 226, 1568, 1453);
        number(DatabaseTexts.HAS_KEY, 1779, 1068, 2260);
        number(DatabaseTexts.SELECT_TAKES_ITEMS, 4100, 1064, 900);
        number(DatabaseTexts.NO_TRIGGER, 3701, 1360, 4080);
        number(DatabaseTexts.STATEMENT_UNDONE, 3609, 1442, 4088);
        number(DatabaseTexts.RECOVERY_PENDING, 945, 1812, 1157);
        number(DatabaseTexts.NO_ENGINE, 17, 2003, 12541);
        // What a query names that is not there: an object, a column or a function, and no mistake of its writing.
        number(QueryTexts.NO_SUCH_TABLE, 208, 1146, 942);
        number(QueryTexts.NO_SUCH_COLUMN, 207, 1054, 904);
        number(QueryTexts.AMBIGUOUS_COLUMN, 209, 1052, 918);
        number(QueryTexts.NO_SUCH_FUNCTION, 195, 1305, 904);
    }

    private EngineMessages() {
    }

    /** Whether the engines have a number of their own for {@code said}, which is then no mistake of the writing. */
    public static boolean numbered(final Text said) {
        return said instanceof Text.Translated translated && NUMBERS.containsKey(translated.key().key());
    }

    /** {@code said} as the engine of {@code dialect} says it: a refusal it numbers, numbered; the rest as it is. */
    public static Text said(final IqlDialect dialect, final Text said) {
        if (!(said instanceof Text.Translated translated)) {
            return said;
        }
        final int[] numbers = NUMBERS.get(translated.key().key());
        if (numbers == null) {
            return said;
        }
        return switch (dialect) {
            case MIDSOFT -> MIDSOFT.with(numbers[0], said);
            case NEXTGRE -> NEXTGRE.with(said);
            case YOURIQL -> YOURIQL.with(numbers[1], said);
            case PROPHET -> PROPHET.with(String.format(Locale.ROOT, "%05d", numbers[2]), said);
        };
    }

    private static void number(final TextKey key, final int midsoft, final int yourIql, final int prophet) {
        NUMBERS.put(key.key(), new int[] {midsoft, yourIql, prophet});
    }
}
