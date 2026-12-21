/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.program;

import dev.jstech.computers.JsComputers;
import dev.jstech.computers.operation.payload.OperationRecord;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;

/**
 * The single per-type colour every Operations view uses, so an Operation reads the same across the desktop
 * apps: writes ({@code INSERT}/{@code UPDATE}) are amber, a {@code CRAFT} purple and a {@code RUN} teal,
 * destructive ops ({@code DELETE}/{@code DROP}) are
 * red, {@code MOVE} is green, the maintenance ops ({@code ANALYZE}/{@code REINDEX}/{@code VACUUM}) are grey,
 * and reads ({@code SELECT}) plus anything else take the blue accent. The colours mirror the network
 * terminal's own type palette so the whole mod agrees. Pure ARGB, no Minecraft type. The colours are the palette
 * {@code jsc:operation/types}, which a resource pack can recolour.
 */
@PaletteHolder
public final class OperationPalette {

    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "operation/types",
            new Colours(0xFFE0A020, 0xFFD1495B, 0xFF2EA043, 0xFF9098A8, 0xFF3A6AE0, 0xFF9A5CD0, 0xFF1F9E9E,
                    0xFF186EAA));

    private OperationPalette() {
    }

    /** The ARGB colour associated with an Operation of the given {@link OperationRecord} type. */
    public static int colorFor(final byte type) {
        final Colours c = PALETTE.get();
        // A craft and a machine's own kind of work each have a colour of their own: as writes they read as inserts.
        return switch (type) {
            // An INFER writes items in; a SAMPLE reads them away; a TRAIN and a LOAD are work on a machine.
            case OperationRecord.TYPE_INSERT, OperationRecord.TYPE_UPDATE, OperationRecord.TYPE_INFER -> c.write();
            case OperationRecord.TYPE_CRAFT -> c.craft();
            case OperationRecord.TYPE_RUN, OperationRecord.TYPE_TRAIN, OperationRecord.TYPE_LOAD -> c.run();
            case OperationRecord.TYPE_FETCH, OperationRecord.TYPE_STORE -> c.federated();
            case OperationRecord.TYPE_DELETE, OperationRecord.TYPE_DROP, OperationRecord.TYPE_SAMPLE -> c.destroy();
            case OperationRecord.TYPE_MOVE -> c.move();
            case OperationRecord.TYPE_ANALYZE, OperationRecord.TYPE_REINDEX, OperationRecord.TYPE_VACUUM -> c.upkeep();
            default -> c.read();
        };
    }

    /**
     * What a SubOperation row reads where it is shown as text alone: its kind's label before what it names, as the
     * Operations list shows an Operation's; what it names alone for a row with no kind of its own.
     */
    public static String rowText(final OperationRecord.SubRow row) {
        return row.type() == 0 ? row.server() : labelFor(row.type()) + " " + row.server();
    }

    /** The short upper-case label for an Operation type, matching the network terminal. */
    public static String labelFor(final byte type) {
        return switch (type) {
            case OperationRecord.TYPE_SELECT -> "SELECT";
            case OperationRecord.TYPE_INSERT -> "INSERT";
            case OperationRecord.TYPE_DELETE -> "DELETE";
            case OperationRecord.TYPE_MOVE -> "MOVE";
            case OperationRecord.TYPE_ANALYZE -> "ANALYZE";
            case OperationRecord.TYPE_REINDEX -> "REINDEX";
            case OperationRecord.TYPE_VACUUM -> "VACUUM";
            case OperationRecord.TYPE_DROP -> "DROP";
            case OperationRecord.TYPE_CRAFT -> "CRAFT";
            case OperationRecord.TYPE_UPDATE -> "UPDATE";
            case OperationRecord.TYPE_RUN -> "RUN";
            case OperationRecord.TYPE_FETCH -> "FETCH";
            case OperationRecord.TYPE_STORE -> "STORE";
            case OperationRecord.TYPE_SAMPLE -> "SAMPLE";
            case OperationRecord.TYPE_TRAIN -> "TRAIN";
            case OperationRecord.TYPE_INFER -> "INFER";
            case OperationRecord.TYPE_LOAD -> "LOAD";
            default -> "OP";
        };
    }

    /**
     * The colour of a write, of what destroys, of a move, of upkeep, of a read or anything else, of a craft, of
     * a machine's own kind of work, and of what crosses to a federated network for an order or for room.
     */
    private record Colours(int write, int destroy, int move, int upkeep, int read, int craft, int run,
                           int federated) {
    }
}
