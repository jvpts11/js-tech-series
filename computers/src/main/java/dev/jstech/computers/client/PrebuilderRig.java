/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import com.google.gson.JsonObject;
import dev.jstech.computers.client.chain.ChainRigs;
import java.util.HashMap;
import java.util.Map;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * The rig of the Prebuilder or of the large one as its model's file writes it beside the model
 * (computers/docs/design/survival.md), read into its values once a file: everything in blocks from the middle of its
 * terminal's floor, the machine facing north.
 *
 * @param arms       the left arm and the right one
 * @param trays      the left tray (the left arm's) and the right one
 * @param drawnIn    the telescope's length drawn in, one stage long
 * @param stages     how many stages the telescope has
 * @param cup        the suction cup's radius as its model draws it
 * @param cupHead    the half size of the cup's head as its model draws it
 * @param jawSpan    the two-finger head's half span as its model draws it
 * @param finger     a finger's half length as its model draws it
 * @param reach      how far a finger reaches out of the head as its model draws it
 * @param open       how far each finger stands off when the gripper is open
 * @param caseAt     where the case stands while it is built: the middle of its floor, or of its front's foot in the
 *                   large one
 * @param caseTurn   how the case is turned there, its open side to the front
 * @param openSide   where the case's open side is along the machine's depth
 * @param away       from there to where the case waits and goes: down in the base, or back in the housing
 * @param hover      how far over a part the gripper waits before it goes down to it
 * @param gap        from the gripper's face to the face of the part it holds
 * @param clear      the height a carried part keeps above: the case, the back wall, the tower
 * @param rise       the share of the mock's loop the case takes to come
 * @param first      when in the mock's loop the first part is taken
 * @param each       the share of the mock's loop one part's trip takes
 * @param spacing    the share of the mock's loop between one arm's trip and the other's
 * @param leaving    the share of the mock's loop the finished computer takes to go
 * @param unit       what the arms' own drawing counts in, in blocks: a sixteenth, or two in the large one
 * @param bay        what only the large one has round its case; none for the small one
 */
record PrebuilderRig(Arm[] arms, Tray[] trays, float drawnIn, int stages, float cup, float cupHead, float jawSpan,
                     float finger, float reach, float open, Vector3f caseAt, Quaternionf caseTurn, float openSide,
                     Vector3f away, float hover, float gap, float clear, float rise, float first, float each,
                     float spacing, float leaving, float unit, @Nullable Bay bay) {

    /* Each machine's last file read, and its values. */
    private static final Map<String, Read> READ = new HashMap<>();
    /* What the small one's file leaves unsaid: its arms count in sixteenths, and how long its computer sinks. */
    private static final float SIXTEENTH = 1F / 16F;
    private static final float SINKING = 0.14F;

    /** The rig of the machine of {@code id}, or none while its file is missing. */
    static @Nullable PrebuilderRig of(final String id) {
        final JsonObject file = ChainRigs.of(id);
        final Read last = READ.get(id);
        if (last != null && last.file() == file) {
            return last.rig();
        }
        final PrebuilderRig rig = file.has("arms") ? parse(file) : null;
        READ.put(id, new Read(file, rig));
        return rig;
    }

    /** How long the scanner takes over a finished computer; 0 where none looks at it. */
    float scanning() {
        return bay == null ? 0 : bay.scan();
    }

    private static PrebuilderRig parse(final JsonObject file) {
        final JsonObject arms = file.getAsJsonObject("arms");
        final JsonObject trays = file.getAsJsonObject("trays");
        final JsonObject telescope = file.getAsJsonObject("telescope");
        final JsonObject heads = file.getAsJsonObject("heads");
        final JsonObject theCase = file.getAsJsonObject("case");
        final JsonObject reach = file.getAsJsonObject("reach");
        final JsonObject loop = file.getAsJsonObject("loop");
        final Bay bay = file.has("bay") ? Bay.of(file.getAsJsonObject("bay")) : null;
        return new PrebuilderRig(new Arm[] {Arm.of(arms.getAsJsonObject("a")), Arm.of(arms.getAsJsonObject("b"))},
                new Tray[] {Tray.of(trays.getAsJsonObject("left")), Tray.of(trays.getAsJsonObject("right"))},
                ChainRigs.number(telescope, "drawn_in"), (int) ChainRigs.number(telescope, "stages"),
                ChainRigs.number(heads, "cup"), ChainRigs.number(heads, "cup_head"),
                ChainRigs.number(heads, "jaw_span"), ChainRigs.number(heads, "finger"),
                ChainRigs.number(heads, "finger_reach"), ChainRigs.number(heads, "open"),
                ChainRigs.point(theCase, "at"), ChainRigs.turn(theCase, "turn"),
                ChainRigs.number(theCase, "open_side"),
                bay == null ? new Vector3f(0, -ChainRigs.number(theCase, "sink"), 0) : new Vector3f(0, 0, bay.roll()),
                ChainRigs.number(reach, "hover"), ChainRigs.number(reach, "gap"), ChainRigs.number(reach, "clear"),
                ChainRigs.number(loop, "rise"), ChainRigs.number(loop, "first"), ChainRigs.number(loop, "each"),
                ChainRigs.number(loop, "spacing"), bay == null ? SINKING : ChainRigs.number(loop, "sink"),
                file.has("unit") ? ChainRigs.number(file, "unit") : SIXTEENTH, bay);
    }

    /* A file read, and the rig in it. */
    private record Read(JsonObject file, @Nullable PrebuilderRig rig) {
    }

    /**
     * One arm: where its turret stands and its shoulder's pin, its upper arm's and forearm's lengths pin to pin,
     * where its wrist rests and the height it moves at empty; and its cylinders' and hose's ends, each in the frame
     * of the piece it hangs on (the turret's, the upper arm's, the forearm's), with the hose's length at rest.
     */
    record Arm(Vector3f foot, Vector3f shoulder, float upper, float fore, Vector3f home, float transit,
               Vector3f liftA, Vector3f liftB, Vector3f foreA, Vector3f foreB, Vector3f hoseA, Vector3f hoseB,
               float hoseRest) {

        static Arm of(final JsonObject arm) {
            return new Arm(ChainRigs.point(arm, "foot"), ChainRigs.point(arm, "shoulder"),
                    ChainRigs.number(arm, "upper"), ChainRigs.number(arm, "fore"), ChainRigs.point(arm, "home"),
                    ChainRigs.number(arm, "transit"), ChainRigs.point(arm, "lift_a"), ChainRigs.point(arm, "lift_b"),
                    ChainRigs.point(arm, "fore_a"), ChainRigs.point(arm, "fore_b"), ChainRigs.point(arm, "hose_a"),
                    ChainRigs.point(arm, "hose_b"), ChainRigs.number(arm, "hose_rest"));
        }
    }

    /** A kitting tray: its top's least corner and its most, up, and how far it sinks with a finished computer. */
    record Tray(Vector3f min, Vector3f max, float drop) {

        static Tray of(final JsonObject tray) {
            return new Tray(ChainRigs.point(tray, "min"), ChainRigs.point(tray, "max"),
                    ChainRigs.number(tray, "drop"));
        }
    }

    /**
     * What stands round the large one's case.
     *
     * @param roll          how far back in its housing the machine waits
     * @param shutter       the share of the loop its shutter takes to roll up
     * @param scan          the share of the loop its scanner takes over the finished machine, there and back
     * @param scannerTravel how far the scanner's bar goes to the front
     * @param lamps         how many lamps its sign has
     * @param pallet        how many blocks wide the machine its pallet is drawn for is
     * @param palletRim     how much wider than the machine the pallet is
     */
    record Bay(float roll, float shutter, float scan, float scannerTravel, int lamps, int pallet, float palletRim) {

        static Bay of(final JsonObject bay) {
            return new Bay(ChainRigs.number(bay, "roll"), ChainRigs.number(bay, "shutter"),
                    ChainRigs.number(bay, "scan"), ChainRigs.number(bay, "scanner_travel"),
                    (int) ChainRigs.number(bay, "lamps"), (int) ChainRigs.number(bay, "pallet"),
                    ChainRigs.number(bay, "pallet_rim"));
        }

        /** How much wider than it is drawn the pallet is under a machine {@code wide} blocks wide. */
        float palletFor(final int wide) {
            return (wide + palletRim) / (pallet + palletRim);
        }
    }
}
