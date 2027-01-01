/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.chain.machine.ChainFaceWord;
import dev.jstech.computers.chain.machine.ChainFaces;
import dev.jstech.computers.chain.machine.ChainMachine;
import dev.jstech.computers.chain.machine.ChainMachineBlockEntity;
import dev.jstech.computers.chain.machine.ChainMachines;
import dev.jstech.computers.printer.LargeScalePrinterBlockEntity;
import dev.jstech.core.gui.layout.GuiLayout;
import dev.jstech.core.machine.FacePicture;
import dev.jstech.core.machine.FaceSlot;
import dev.jstech.core.machine.MachineScreenLayout;
import dev.jstech.core.material.MatterState;
import dev.jstech.tests.JsTests;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * The chain machines' own faces (computers/docs/design/survival.md) as the machines are: each face's ports show every
 * item slot of its machine once, inside the face and none over another, so the menu places every slot where the
 * picture lets it in; each feed shows a tank the machine has, no two the same; and each word the face writes is one a
 * player reads in their language, or data (a formula, a reading).
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class ChainFacesGameTests {

    private static final String ARENA = "empty";
    private static final int SLOT = 18;
    /*
     * What a face writes that is no word of its own: the Core's tags over what goes in and comes out, the formulas of
     * the gases over their empty tanks, which no language translates, and the reading the game puts in.
     */
    private static final Set<String> DATA = Set.of("IN", "OUT", "N", "O", "Ar", "Kr", "He", "{sheets}");
    /* The words a place for a computer hints while it is empty, which no face writes. */
    private static final Set<ChainFaceWord> HINTS = Set.of(ChainFaceWord.CASE, ChainFaceWord.WORK);
    /* The cooling plant's, a big block rather than a chain machine, on a face of the same kind. */
    private static final String CDU = "cdu";

    private ChainFacesGameTests() {
    }

    @GameTest(template = ARENA)
    public static void faces_showEverySlotOnceInsideTheFace(final GameTestHelper helper) {
        final List<String> wrong = new ArrayList<>();
        for (final ChainMachine machine : ChainMachines.all()) {
            if (ChainFaces.of(machine).isEmpty()) {
                continue;
            }
            final List<FaceSlot> slots = ChainFaces.slots(machine);
            final List<Integer> bins = ChainFaces.of(machine).get().tray().map(FacePicture.Tray::slots)
                    .orElse(List.of());
            final Set<Integer> shown = new HashSet<>();
            for (final FaceSlot slot : slots) {
                if (!shown.add(slot.index())) {
                    wrong.add(machine.id() + " shows slot " + slot.index() + " twice");
                }
                // A bin of the row under the window stands in that row, where the screen draws it, not on the face.
                if (bins.contains(slot.index())) {
                    final GuiLayout.SlotPosition at = MachineScreenLayout.traySlot(bins.indexOf(slot.index()));
                    if (slot.x() != at.x() || slot.y() != at.y()) {
                        wrong.add(machine.id() + "'s bin " + slot.index() + " stands outside its row");
                    }
                } else if (slot.x() - 1 < MachineScreenLayout.FACE_X || slot.y() - 1 < MachineScreenLayout.FACE_Y
                        || slot.x() - 1 + SLOT > MachineScreenLayout.FACE_X + MachineScreenLayout.FACE_WIDTH
                        || slot.y() - 1 + SLOT > MachineScreenLayout.FACE_Y + MachineScreenLayout.FACE_HEIGHT) {
                    wrong.add(machine.id() + "'s slot " + slot.index() + " stands outside its face");
                }
                for (final FaceSlot other : slots) {
                    if (other != slot && Math.abs(other.x() - slot.x()) < SLOT && Math.abs(other.y() - slot.y()) < SLOT
                            && other.index() > slot.index()) {
                        wrong.add(machine.id() + "'s slots " + slot.index() + " and " + other.index() + " overlap");
                    }
                }
            }
            final int items = machine.layout().firstUpgrade();
            for (int index = 0; index < items; index++) {
                if (!shown.contains(index) && !fedByItsInlet(machine, index)) {
                    wrong.add(machine.id() + " shows no port for slot " + index);
                }
            }
        }
        helper.assertTrue(wrong.isEmpty(), "every face shows its machine's slots: " + wrong);
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void faces_showOnlyTanksTheMachineHas(final GameTestHelper helper) {
        final List<String> wrong = new ArrayList<>();
        for (final ChainMachine machine : ChainMachines.all()) {
            final Optional<FacePicture> picture = ChainFaces.of(machine);
            if (picture.isEmpty()) {
                continue;
            }
            final int tanks = tanks(machine);
            final Set<Integer> shown = new HashSet<>();
            final Set<String> liquids = new HashSet<>();
            for (final FacePicture.Feed feed : picture.get().feeds()) {
                // A feed of a liquid shows it in whichever tank of its half (in, or out) holds it: a tank of that half
                // and a liquid no other feed of the half shows; any other feed a tank of its own.
                final boolean own = feed.fluid().map(fluid -> liquids.add(fluid + "@"
                        + (feed.tank() < machine.layout().inputTanks() ? "in" : "out")))
                        .orElseGet(() -> shown.add(feed.tank()));
                if (feed.tank() < 0 || feed.tank() >= tanks || !own) {
                    wrong.add(machine.id() + "'s feed of tank " + feed.tank() + " (it has " + tanks + ")");
                }
            }
        }
        helper.assertTrue(wrong.isEmpty(), "every feed shows a tank of its own: " + wrong);
        helper.succeed();
    }

    /* A machine with two inlets or outlets of a kind, one for each of its tanks, shows which tank is whose. */
    @GameTest(template = ARENA)
    public static void chemicalReactor_showsEveryTankOfItsLetters(final GameTestHelper helper) {
        final ChainMachine reactor = ChainMachines.byId("chemical_reactor").orElseThrow();
        final List<FacePicture.Feed> feeds = ChainFaces.of(reactor).orElseThrow().feeds();
        helper.assertValueEqual(feeds.size(), tanks(reactor), "feeds on the reactor's face");
        for (int tank = 0; tank < reactor.layout().inputTanks(); tank++) {
            final int shown = tank;
            final String letter = tank == 0 ? "LIQ A" : "LIQ B";
            helper.assertTrue(feeds.stream().anyMatch(feed -> feed.tank() == shown
                    && feed.name().filter(letter::equals).isPresent()), "tank " + tank + " is " + letter);
        }
        helper.succeed();
    }

    @GameTest(template = ARENA)
    public static void faces_writeOnlyWordsAPlayerReadsInTheirLanguage(final GameTestHelper helper) {
        final Map<String, FacePicture> faces = new TreeMap<>();
        ChainMachines.all().forEach(machine -> ChainFaces.of(machine).ifPresent(face -> faces.put(machine.id(), face)));
        ChainFaces.of(CDU).ifPresent(face -> faces.put(CDU, face));
        final Set<String> written = new TreeSet<>();
        final List<String> untranslated = new ArrayList<>();
        faces.forEach((id, face) -> {
            final List<String> said = new ArrayList<>(face.words().stream().map(FacePicture.Word::text).toList());
            face.plate().ifPresent(said::add);
            face.feeds().forEach(feed -> feed.name().ifPresent(said::add));
            written.addAll(said);
            said.stream().filter(word -> ChainFaceWord.of(word).isEmpty() && !DATA.contains(word))
                    .forEach(word -> untranslated.add(id + ": " + word));
        });
        helper.assertTrue(untranslated.isEmpty(), "every word on a face is translated or data: " + untranslated);
        final List<String> unused = Arrays.stream(ChainFaceWord.values()).filter(word -> !HINTS.contains(word))
                .map(word -> word.text().english()).filter(word -> !written.contains(word)).toList();
        helper.assertTrue(unused.isEmpty(), "every word of the faces is on one: " + unused);
        helper.succeed();
    }

    /* Whether slot {@code index} of {@code machine} is one its inlet fills, no port of its own: the printer's feeder. */
    private static boolean fedByItsInlet(final ChainMachine machine, final int index) {
        return machine.id().equals("large_scale_printer") && index > 0
                && index < LargeScalePrinterBlockEntity.INPUTS;
    }

    /* How many tanks {@code machine} has: its liquid tanks, then each state of matter's. */
    private static int tanks(final ChainMachine machine) {
        final ChainMachineBlockEntity made = ChainMachines.typeOf(machine).create(BlockPos.ZERO,
                ChainMachines.terminalOf(machine).get().defaultBlockState());
        if (made == null) {
            throw new IllegalStateException("no terminal for " + machine.id());
        }
        int count = made.layout().inputTanks() + made.layout().outputTanks();
        for (final MatterState state : MatterState.values()) {
            count += made.matter().inputs(state).size() + made.matter().outputs(state).size();
        }
        return count;
    }
}
