/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.chain;

import com.google.common.base.Suppliers;
import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.chain.ChipClasses;
import dev.jstech.computers.chain.machine.ChainFaceWord;
import dev.jstech.computers.chain.machine.ChainFaces;
import dev.jstech.computers.chain.machine.ChainMachine;
import dev.jstech.computers.chain.machine.ChainMachineBlockEntity;
import dev.jstech.computers.chain.machine.ChainMachines;
import dev.jstech.computers.chain.machine.IJobMachine;
import dev.jstech.computers.chain.machine.PrebuilderBlockEntity;
import dev.jstech.computers.chain.machine.PreinstallerBlockEntity;
import dev.jstech.computers.client.CduRenderer;
import dev.jstech.computers.client.PrinterQueueTab;
import dev.jstech.computers.plant.CduBlockEntity;
import dev.jstech.computers.plant.CoolingPlant;
import dev.jstech.computers.printer.LargeScalePrinterBlockEntity;
import dev.jstech.core.client.machine.FaceArt;
import dev.jstech.core.client.machine.FaceWork;
import dev.jstech.core.client.machine.MachineChrome;
import dev.jstech.core.client.machine.MachineFaces;
import dev.jstech.core.client.machine.PictureFace;
import dev.jstech.core.client.recipeview.RecipeFaces;
import dev.jstech.core.machine.Byproduct;
import dev.jstech.core.machine.FacePicture;
import dev.jstech.core.machine.MachineBlockEntity;
import dev.jstech.core.machine.MachineScreenTexts;
import dev.jstech.core.machine.ProcessingRecipe;
import dev.jstech.core.text.GameText;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.function.Supplier;
import java.util.stream.IntStream;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * Each chain machine's Main tab as its own face (ChainFaces): the machine drawn from its best side and going through
 * its work as its model does, from textures/gui/machine/face/{@code <machine>}.png and the sheet of what moves of it
 * beside it, its few words in the player's language and its readings live; a machine without one keeps the standard
 * face.
 */
public final class ChainFaceScreens {

    /* The word of the printer's face the game puts the sheets in its feeder in for, on its counter. */
    private static final String SHEETS = "{sheets}";
    /* The words of the tags over what goes in and what comes out, which the Core has. */
    private static final String IN = "IN";
    private static final String OUT = "OUT";
    private static final String PRINTER = "large_scale_printer";
    private static final String MOULDER = "injection_moulder";
    private static final String VINTAGE_STATION = "lithography_vintage";
    private static final String CDU = "cdu";
    private static final int PERCENT = 100;

    private ChainFaceScreens() {
    }

    /**
     * Gives every machine with a face of its own that face, on its screen and on its recipes' pages in the recipe
     * viewers, once the game's client is set up.
     */
    public static void listen(final IEventBus modBus) {
        modBus.addListener(FMLClientSetupEvent.class, event -> event.enqueueWork(ChainFaceScreens::register));
    }

    /** A word written on a face in the player's language: its few words and its name plate; data as written. */
    public static String translated(final String written) {
        return switch (written) {
            case IN -> GameText.resolve(MachineScreenTexts.MODE_IN);
            case OUT -> GameText.resolve(MachineScreenTexts.MODE_OUT);
            default -> ChainFaceWord.of(written).map(word -> GameText.resolve(word.text().text())).orElse(written);
        };
    }

    private static void register() {
        for (final ChainMachine machine : ChainMachines.all()) {
            final Optional<FacePicture> picture = ChainFaces.of(machine);
            if (picture.isEmpty()) {
                continue;
            }
            final FaceArt art = art(machine.id());
            final PictureFace own = new PictureFace(art, picture.get(), ChainFaceScreens::say, ChainFaceScreens::work,
                    ghosts(machine));
            MachineFaces.register(ChainMachines.typeOf(machine), terminal -> own);
            if (machine.id().equals(PRINTER)) {
                // The printer's queue, pause, cancel and lever on a tab of its own after the five.
                MachineFaces.registerTabs(ChainMachines.typeOf(machine), List.of(PrinterQueueTab.tab()));
            }
            // The Vintage's tools and masks, made with no computer, picked on a tab of the machine's own.
            if (machine.id().equals(MOULDER)) {
                MachineFaces.registerTabs(ChainMachines.typeOf(machine), List.of(HandPickTab.pantograph(own)));
            }
            if (machine.id().equals(VINTAGE_STATION)) {
                MachineFaces.registerTabs(ChainMachines.typeOf(machine), List.of(HandPickTab.masks(own)));
            }
            recipeFaces(machine, picture.get(), art);
        }
        // The cooling plant's CDU, a big block rather than a chain machine, drawn on the same faces.
        ChainFaces.of(CDU).ifPresent(picture -> {
            final PictureFace own = new PictureFace(art(CDU), picture, ChainFaceScreens::say, ChainFaceScreens::work);
            MachineFaces.register(CoolingPlant.CDU_BE.get(), cdu -> own);
        });
    }

    /*
     * Lays each kind on the face of the first of its machines that has one, when that is {@code machine}: a bench's
     * kind, the bench having none, on its era's Assembly Line's.
     */
    private static void recipeFaces(final ChainMachine machine, final FacePicture picture, final FaceArt art) {
        final Item terminal = ChainMachines.terminalOf(machine).get().asItem();
        final Supplier<String> rating = rating(machine);
        for (final ChainMachines.Worked worked : ChainMachines.workedBy(machine)) {
            if (worked.kind().machines().stream().map(ItemLike::asItem).filter(ChainFaceScreens::hasFace).findFirst()
                    .filter(first -> first == terminal).isEmpty()) {
                continue;
            }
            RecipeFaces.register(worked.kind().id(), new RecipeFaces.RecipeFace(art, picture, machine.layout(),
                    picture.plate().orElse(machine.english()), rating, ChainFaceScreens::said,
                    recipe -> ChainChannels.of(machine.id(), ChainChannels.workOf(recipe))));
        }
    }

    /* Whether {@code terminal} is the terminal of a chain machine drawn on a face. */
    private static boolean hasFace(final Item terminal) {
        return ChainMachines.all().stream().anyMatch(machine -> ChainFaces.of(machine).isPresent()
                && ChainMachines.terminalOf(machine).get().asItem() == terminal);
    }

    /* What {@code machine}'s class plate says, read from a block entity of it made the first time it is asked. */
    private static Supplier<String> rating(final ChainMachine machine) {
        final Supplier<Optional<ChainMachineBlockEntity>> made = Suppliers.memoize(() -> Optional.ofNullable(
                ChainMachines.typeOf(machine).create(BlockPos.ZERO, ChainMachines.terminalOf(machine).get()
                        .defaultBlockState())));
        return () -> made.get().map(MachineChrome::rating).orElse("");
    }

    /** The drawing of the face {@code face}, as the machine's screen and its recipes' pages show it. */
    static FaceArt art(final String face) {
        return new FaceArt(texture(face, ""), texture(face, ".layers"), ChainFaces.layers(face));
    }

    private static ResourceLocation texture(final String face, final String part) {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, "textures/gui/machine/face/" + face + part
                + ".png");
    }

    /*
     * What the slots of {@code machine} hint while they are empty: the one a computer is built in or written in, and
     * the grade of each place the chips are sorted into.
     */
    private static List<PictureFace.Ghost> ghosts(final ChainMachine machine) {
        return switch (machine.id()) {
            case "packaging_line" -> IntStream.rangeClosed(0, ChipClasses.MOST).mapToObj(grade ->
                    new PictureFace.Ghost(machine.layout().laneOutput(0, grade), ItemStack.EMPTY,
                            GameText.component(grade == 0 ? ChipClasses.PLAIN_CHIPS.text()
                                    : ChipClasses.CHIPS_OF.with(ChipClasses.letter(grade))))).toList();
            case "prebuilder" -> List.of(ghost(PrebuilderBlockEntity.CASE_SLOT, ComputingModule.PERSONAL_COMPUTER
                    .get(), ChainFaceWord.CASE));
            case "large_prebuilder" -> List.of(ghost(PrebuilderBlockEntity.CASE_SLOT, ComputingModule.MAINFRAME
                    .get(), ChainFaceWord.CASE));
            case "preinstaller" -> List.of(ghost(PreinstallerBlockEntity.WORK_SLOT, ComputingModule.PERSONAL_COMPUTER
                    .get(), ChainFaceWord.WORK));
            case "large_preinstaller" -> List.of(ghost(PreinstallerBlockEntity.WORK_SLOT, ComputingModule.MAINFRAME
                    .get(), ChainFaceWord.WORK));
            default -> List.of();
        };
    }

    private static PictureFace.Ghost ghost(final int slot, final ItemLike shown, final ChainFaceWord name) {
        return new PictureFace.Ghost(slot, new ItemStack(shown), GameText.component(name.text()));
    }

    /* Where a machine is in its work, as its model is: in the one job it does, or in its loop. */
    private static FaceWork work(final MachineBlockEntity machine) {
        if (machine instanceof CduBlockEntity cdu) {
            return CduRenderer.work(cdu).face();
        }
        if (!(machine instanceof ChainMachineBlockEntity chain)) {
            return FaceWork.REST;
        }
        return machine instanceof IJobMachine ? JobWork.of(chain).face() : ChainWork.of(chain).face();
    }

    /*
     * What a word of a face says on {@code machine}: its words in the player's language, its data as written; over a
     * byproduct, the chance the recipe of what the machine holds gives it.
     */
    private static String say(final MachineBlockEntity machine, final String written) {
        if (written.equals(SHEETS)) {
            return machine instanceof LargeScalePrinterBlockEntity printer
                    ? String.format(Locale.ROOT, "%04d", printer.sheets()) : "";
        }
        return chanceOf(written, byproducts(machine)).orElseGet(() -> translated(written));
    }

    /*
     * What a word of a face says on a recipe viewer's page of {@code recipe}: its words in the player's language; over
     * a byproduct, the chance the recipe gives it; the printer's counter, nothing.
     */
    private static String said(final ProcessingRecipe recipe, final String written) {
        return written.equals(SHEETS) ? "" : chanceOf(written, recipe.byproducts())
                .orElseGet(() -> translated(written));
    }

    /* The chance a face asks for over one of {@code byproducts}, empty past the last; none for any other word. */
    private static Optional<String> chanceOf(final String written, final List<Byproduct> byproducts) {
        final OptionalInt asked = PictureFace.chanceAsked(written);
        if (asked.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(asked.getAsInt() >= byproducts.size() ? "" : String.format(Locale.ROOT, "%d%%",
                Math.round(byproducts.get(asked.getAsInt()).chance() * PERCENT)));
    }

    /* The byproducts of the recipe the machine's inputs make; none for one that makes none. */
    private static List<Byproduct> byproducts(final MachineBlockEntity machine) {
        final Level level = machine.getLevel();
        if (!(machine instanceof ChainMachineBlockEntity chain) || level == null) {
            return List.of();
        }
        for (final ChainMachines.Worked worked : ChainMachines.workedBy(chain.machine())) {
            final Optional<List<Byproduct>> byproducts = worked.kind().find(level, chain.input())
                    .map(holder -> holder.value().byproducts());
            if (byproducts.isPresent() && !byproducts.get().isEmpty()) {
                return byproducts.get();
            }
        }
        return List.of();
    }
}
