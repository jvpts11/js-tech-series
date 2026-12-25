/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.PowerModuleBlockEntity;
import dev.jstech.computers.mainframe.ConsoleModuleBlockEntity;
import dev.jstech.computers.mainframe.IMainframeModule;
import dev.jstech.computers.mainframe.MainframeModuleKind;
import dev.jstech.computers.mainframe.MainframeStyle;
import dev.jstech.computers.mainframe.TapeModuleBlockEntity;
import dev.jstech.computers.plant.CoolingModuleBlockEntity;
import dev.jstech.computers.power.UpsGauge;
import dev.jstech.computers.power.UpsReading;
import dev.jstech.computers.power.UpsTexts;
import dev.jstech.core.client.model.kit.KitInstance;
import dev.jstech.core.format.UnitFormatter;
import dev.jstech.core.machine.MachineStatus;
import dev.jstech.core.model.ModelBone;
import dev.jstech.core.model.ModelData;
import dev.jstech.core.model.ModelPose;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

/**
 * What a Mainframe module's front tells of the machine as it stands: its green and amber lamps, the Power Module's
 * load and battery on its needles, its rows of lights or its glass, and the words on the displays of the Power, the
 * Cooling and the Tape Library Modules. Dark on a module that is docked nowhere or whose Mainframe is off, but for the
 * Power Module, which charges its battery on its own.
 *
 * <p>Its models mark where each of them goes: the lamps, the lights and the needles are bones shown, hidden and turned,
 * and the bone {@code words} is the top left of a display's glass.
 */
@PaletteHolder
@TextHolder
final class ModulePanels {

    /** The Power Module's load, on its status display and on its touch screen. */
    static final TextKey LOAD = TextKey.of("jsc.mainframe_module.panel.load", "Load");
    static final TextKey LOAD_PERCENT = TextKey.of("jsc.mainframe_module.panel.load_percent", "Load: %s%%");
    static final TextKey BATTERY = TextKey.of("jsc.mainframe_module.panel.battery", "Battery");
    static final TextKey NO_LINE = TextKey.of("jsc.mainframe_module.panel.no_line", "No line");
    /** The Cooling Module's: the heat it carries, the water it moves, and that it rests. */
    static final TextKey CARRIES = TextKey.of("jsc.mainframe_module.panel.carries", "Carrying %s");
    static final TextKey FLOW = TextKey.of("jsc.mainframe_module.panel.flow", "%s mB/s");
    static final TextKey STANDBY = TextKey.of("jsc.mainframe_module.panel.standby", "Standby");
    /** The Tape Library Module's: how many tapes are in, and its drive. */
    static final TextKey TAPES = TextKey.of("jsc.mainframe_module.panel.tapes", "Tapes %s/%s");
    static final TextKey DRIVE_BUSY = TextKey.of("jsc.mainframe_module.panel.drive_busy", "Drive busy");
    static final TextKey DRIVE_IDLE = TextKey.of("jsc.mainframe_module.panel.drive_idle", "Drive idle");

    /** The letters on a green display, those on a touch screen, and that screen's captions. */
    private static final Palette<Colours> PALETTE = Palettes.declare(JsComputers.MODID, "block/mainframe_module",
            new Colours(0xFF7CF09A, 0xFFE8F0F8, 0xFFA8B4C0));
    private static final ModelFacts<Marks> MARKS = new ModelFacts<>(Marks::of);
    private static final String LAMP_ON = "lamp_on";
    private static final String LAMP_WAIT = "lamp_wait";
    private static final String LINE_LIGHTS = "line";
    private static final String NEEDLE_LOAD = "needle_load";
    private static final String NEEDLE_BATTERY = "needle";
    private static final int MOST_LIGHTS = 10;
    private static final String[] LOAD_LIGHTS = DeviceLamps.numbered("load_", MOST_LIGHTS);
    private static final String[] BATTERY_LIGHTS = DeviceLamps.numbered("gauge_", MOST_LIGHTS);
    /* The Tape Library Module's tapes: on its shelves, on the way to its drive, and run between its reels. */
    private static final String[] TAPES_ON_SHELVES =
            DeviceLamps.numbered("tape_", MainframeModuleKind.TAPE_LIBRARY.places());
    private static final String[] TAPES_MOVING = {"picked", "cart"};
    private static final String[] TAPE_ON_REELS = {"reel0", "reel1", "thread"};
    private static final float PIXEL = 1.0F / 16.0F;
    /* How far a needle turns from one end of its meter to the other: half a circle. */
    private static final float HALF_TURN = 180.0F;
    private static final int WHOLE = 1_000;
    private static final int WATTS_A_KILOWATT = 1_000;
    /* The displays: how tall a pixel of the font stands, how far apart their lines are, how wide, in model pixels. */
    private static final Glass POWER_GLASS = new Glass(0.073F, 1.27F, 11.0F);
    private static final Glass COOLING_GLASS = new Glass(0.05F, 0.867F, 9.7F);
    private static final Glass TAPE_GLASS = new Glass(0.04F, 0.693F, 5.4F);

    private ModulePanels() {
    }

    /** Shows and hides a module's lamps and lights and turns its needles, its Mainframe {@code running} or not. */
    static void pose(final BlockEntity thing, final ModelPose pose, final boolean running) {
        if (thing instanceof PowerModuleBlockEntity power) {
            power(power, pose);
            return;
        }
        if (thing instanceof CoolingModuleBlockEntity cooling) {
            final boolean working = cooling.status() == MachineStatus.WORKING;
            DeviceLamps.show(pose, LAMP_ON, working);
            DeviceLamps.show(pose, LAMP_WAIT, running && !working);
            lights(pose, LOAD_LIGHTS, cooling.carriedWatts() * (long) WHOLE
                    / (CoolingModuleBlockEntity.MOST_A_SECOND * CoolingModuleBlockEntity.WATTS_A_MILLIBUCKET));
            return;
        }
        // The Console Module's lamp is its monitor's: lit with a picture on it.
        DeviceLamps.show(pose, LAMP_ON, thing instanceof ConsoleModuleBlockEntity console ? console.lit() : running);
        DeviceLamps.show(pose, LAMP_WAIT, thing instanceof TapeModuleBlockEntity tape && tape.working());
        if (thing instanceof TapeModuleBlockEntity tape) {
            tapes(tape, pose);
        }
    }

    /* The Tape Library Module: each tape in its place, one in the picker and the drive at work, a reel's tape. */
    private static void tapes(final TapeModuleBlockEntity tape, final ModelPose pose) {
        for (int place = 0; place < TAPES_ON_SHELVES.length; place++) {
            DeviceLamps.show(pose, TAPES_ON_SHELVES[place], !tape.tapes().getStackInSlot(place).isEmpty());
        }
        for (final String moving : TAPES_MOVING) {
            DeviceLamps.show(pose, moving, tape.working());
        }
        for (final String reel : TAPE_ON_REELS) {
            DeviceLamps.show(pose, reel, tape.held() > 0);
        }
    }

    /** Writes what {@code module}'s display says, where its model marks its glass. */
    static void words(final BlockEntity thing, final IMainframeModule module, final KitInstance instance,
                      final PoseStack poses, final MultiBufferSource buffers, final boolean running) {
        final Vector3f at = MARKS.of(instance.model().data()).words();
        if (at == null) {
            return;
        }
        final Colours c = PALETTE.get();
        if (thing instanceof PowerModuleBlockEntity power) {
            // The Advanced's is a touch screen, its captions beside its bars; the others' a green status display.
            final boolean touch = module.style() == MainframeStyle.ADVANCED;
            write(touch ? List.of(new Line(mode(power.reading()), c.touch()), new Line(LOAD.text(), c.caption()),
                            new Line(BATTERY.text(), c.caption()))
                    : List.of(new Line(mode(power.reading()), c.display()),
                            new Line(LOAD_PERCENT.with(power.loadPermille() * 100 / WHOLE), c.display()),
                            new Line(UpsTexts.battery(power.reading()), c.display())), POWER_GLASS, at, poses, buffers);
        } else if (thing instanceof CoolingModuleBlockEntity cooling && (running || cooling.carriedWatts() > 0)) {
            final int watts = cooling.carriedWatts();
            write(List.of(new Line(watts > 0 ? CARRIES.with(kilowatts(watts)) : STANDBY.text(), c.touch()),
                    new Line(FLOW.with(watts / CoolingModuleBlockEntity.WATTS_A_MILLIBUCKET), c.caption())),
                    COOLING_GLASS, at, poses, buffers);
        } else if (thing instanceof TapeModuleBlockEntity tape && running) {
            write(List.of(new Line(TAPES.with(tape.held(), MainframeModuleKind.TAPE_LIBRARY.places()), c.display()),
                    new Line((tape.working() ? DRIVE_BUSY : DRIVE_IDLE).text(), c.display())), TAPE_GLASS, at, poses,
                    buffers);
        }
    }

    /* The Power Module: where its load is carried from, the load and the battery. */
    private static void power(final PowerModuleBlockEntity power, final ModelPose pose) {
        final UpsReading reading = power.reading();
        final boolean blink = DeviceLamps.blinkLit(power.getLevel());
        final boolean line = reading.mode() == UpsReading.Mode.ON_LINE
                || reading.mode() == UpsReading.Mode.BYPASS && blink;
        DeviceLamps.show(pose, LAMP_ON, line || reading.onBattery() && blink);
        DeviceLamps.show(pose, LINE_LIGHTS, line);
        lights(pose, LOAD_LIGHTS, power.loadPermille());
        lights(pose, BATTERY_LIGHTS, reading.permille());
        turn(pose, NEEDLE_LOAD, power.loadPermille());
        turn(pose, NEEDLE_BATTERY, reading.permille());
    }

    private static void lights(final ModelPose pose, final String[] names, final long permille) {
        int lights = 0;
        while (lights < names.length && pose.index(names[lights]) >= 0) {
            lights++;
        }
        final int lit = UpsGauge.lit((int) Math.min(WHOLE, permille), lights);
        for (int i = 0; i < lights; i++) {
            DeviceLamps.show(pose, names[i], i < lit);
        }
    }

    /* A needle of a round meter: from its left end for nothing to its right one for all of it. */
    private static void turn(final ModelPose pose, final String needle, final int permille) {
        final int bone = pose.index(needle);
        if (bone >= 0) {
            pose.addEuler(bone, 0, 0, HALF_TURN * (Math.clamp(permille, 0, WHOLE) / (float) WHOLE - 0.5F));
        }
    }

    private static Text mode(final UpsReading reading) {
        return reading.present() ? UpsTexts.mode(reading.mode()) : NO_LINE.text();
    }

    private static String kilowatts(final int watts) {
        return UnitFormatter.forCurrentLocale().decimal(watts / (double) WATTS_A_KILOWATT) + " kW";
    }

    private static void write(final List<Line> lines, final Glass glass, final Vector3f at, final PoseStack poses,
                              final MultiBufferSource buffers) {
        final Font font = Minecraft.getInstance().font;
        poses.pushPose();
        poses.translate(at.x() * PIXEL, at.y() * PIXEL, at.z() * PIXEL);
        poses.mulPose(Axis.YP.rotationDegrees(180));
        for (int i = 0; i < lines.size(); i++) {
            final String text = GameText.resolve(lines.get(i).text()).toUpperCase(Locale.ROOT);
            // One too long for the glass is written narrower, all of it there.
            final float wide = Math.min(1.0F, glass.width() / (glass.letter() * Math.max(1, font.width(text))));
            poses.pushPose();
            poses.translate(0, -i * glass.pitch() * PIXEL, 0);
            poses.scale(glass.letter() * wide * PIXEL, -glass.letter() * PIXEL, glass.letter() * PIXEL);
            font.drawInBatch(text, 0, 0, lines.get(i).colour(), false, poses.last().pose(), buffers,
                    Font.DisplayMode.POLYGON_OFFSET, 0, LightTexture.FULL_BRIGHT);
            poses.popPose();
        }
        poses.popPose();
    }

    private record Colours(int display, int touch, int caption) {
    }

    private record Line(Text text, int colour) {
    }

    private record Glass(float letter, float pitch, float width) {
    }

    /* Where a module's model marks its display's words, in the model's pixels; none on one with no such display. */
    private record Marks(@Nullable Vector3f words) {

        private static final String WORDS = "words";

        static Marks of(final ModelData model) {
            for (final ModelBone bone : model.bones()) {
                if (bone.name().equals(WORDS)) {
                    return new Marks(new Vector3f(bone.pivot()));
                }
            }
            return new Marks(null);
        }
    }
}
