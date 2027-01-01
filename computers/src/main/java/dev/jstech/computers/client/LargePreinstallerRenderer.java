/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.block.SubframeBlock;
import dev.jstech.computers.block.WanGatewayBlock;
import dev.jstech.computers.chain.machine.ChainMachine;
import dev.jstech.computers.chain.machine.ChainMachineBlockEntity;
import dev.jstech.computers.chain.machine.PreinstallerBlockEntity;
import dev.jstech.computers.chain.machine.PreinstallerTexts;
import dev.jstech.computers.client.chain.ChainMachineRenderer;
import dev.jstech.computers.client.chain.ChainRigs;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.core.client.model.kit.IKitDriver;
import dev.jstech.core.client.model.kit.IKitExtras;
import dev.jstech.core.client.model.kit.KitBlockEntityRenderer;
import dev.jstech.core.client.model.kit.KitClock;
import dev.jstech.core.client.model.kit.KitInstance;
import dev.jstech.core.model.ModelAnimator;
import dev.jstech.core.model.ModelPose;
import dev.jstech.core.palette.Palette;
import dev.jstech.core.palette.PaletteHolder;
import dev.jstech.core.palette.Palettes;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextKey;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.block.Block;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/**
 * Draws the formed Large Preinstaller from its terminal (computers/docs/design/survival.md), as its approved mock draws
 * it, moved by how far its job has gone: the shutter rolls up and the machine comes out on its pallet between the two
 * towers; the head comes down from the bridge and plugs into its front, its three cables bowing after it; the
 * library's lift brings the system's disc down to the reader, where it turns while it is read; the console says which
 * machine it is, how far the firmware, the system and the programs are, and which of its disks have been written; then
 * all of it goes back and the machine rolls in. What it works on is drawn by its own renderer ({@link LargeBench}).
 */
@PaletteHolder
public final class LargePreinstallerRenderer implements IKitDriver<ChainMachineBlockEntity>,
        IKitExtras<ChainMachineBlockEntity> {

    private final ChainMachine machine;
    private final ChainMachineRenderer base;

    /** The console's glass and what it says on it. */
    public static final Palette<Glass> GLASS = Palettes.declare(JsComputers.MODID,
            "machine/large_preinstaller_screen", new Glass(0xFF1E1422, 0xFFE4AADC, 0xFF7D8A9C, 0xFFCDD6E2, 0xFF464E5A,
                    0xFF5FE07A, 0xFF1C222C, 0xFFF0B23A, 0xFF5FE07A, 0xFF46C8F0, 0xFF5FE07A, 0xFF5A626E));
    private static final String[] BARS = {"mast_0", "mast_1", "mast_2"};
    private static final String[] HEAD = {"trolley", "head", "head_lamps"};
    private static final float PIXELS = 16F;
    private static final float SIXTEENTH = 1F / PIXELS;
    /* The mast's stages at rest: how much lower each hangs than the one before, and what each keeps over the head. */
    private static final float MAST_STEP = 7F / 3F;
    private static final float MAST_FOOT = 3F;
    private static final float MAST_ROOM = 4F;
    /* Where the head's cables come down from, over the head's own height, and how far they bow, in sixteenths. */
    private static final float CABLE_TOP = 69.5F;
    private static final float CABLE_OUT = 1.2F;
    private static final float BOW = 5F;
    private static final float BOW_UP = 9F;
    private static final float BOW_ASIDE = 4F;
    private static final float BOW_DROP = 0.35F;
    /* The lift's hands reach the disc's place on its shelf this far across. */
    private static final float DISC_SPEED = 520F;
    private static final int BLINKS = 6;
    /* The console's glass is read at six dots a sixteenth, its words over its bars by a little. */
    private static final float DOTS = 6F;
    private static final float OUT = 0.05F;
    private static final float ABOVE = 0.03F;
    private static final float SMALL = 0.75F;
    private static final int HEADER = 11;
    private static final int BAR_X = 44;
    private static final int BAR_Y = 15;
    private static final int BAR_PITCH = 14;
    /* The disks' lamps along the foot: as wide as the mock has them, and closer together from four on. */
    private static final int DISK_PITCH = 25;
    private static final int DISK_WIDE = 22;
    private static final int CLOSE_PITCH = 20;
    private static final int CLOSE_WIDE = 18;
    private static final int ROOMY = 3;

    private LargePreinstallerRenderer(final ChainMachine machine) {
        this.machine = machine;
        this.base = ChainMachineRenderer.of(machine);
    }

    /** The renderer of the Large Preinstaller's terminal. */
    public static BlockEntityRenderer<ChainMachineBlockEntity> create(final ChainMachine machine) {
        final LargePreinstallerRenderer drawn = new LargePreinstallerRenderer(machine);
        return KitBlockEntityRenderer.<ChainMachineBlockEntity>formedOnly(machine.modelId())
                .driver(drawn).extras(drawn)
                .mostlyStill(ChainMachineRenderer::movingAroundBody, ChainMachineRenderer::look).build();
    }

    @Override
    public void drive(final ChainMachineBlockEntity terminal, final ModelAnimator animator, final double seconds) {
        base.drive(terminal, animator, seconds);
    }

    @Override
    public void move(final ChainMachineBlockEntity terminal, final ModelPose pose, final double seconds) {
        base.move(terminal, pose, seconds);
        final JsonObject rig = ChainRigs.of(machine.id());
        if (!(terminal instanceof PreinstallerBlockEntity preinstaller) || !rig.has("head")) {
            return;
        }
        final LargePreinstallerScene scene = scene(preinstaller);
        final PrebuilderRig.Bay bay = PrebuilderRig.Bay.of(rig.getAsJsonObject("bay"));
        final int pallet = pose.index("pallet");
        if (pallet >= 0) {
            pose.addMove(pallet, 0, 0, bay.roll() * (1 - scene.out()) * PIXELS);
            pose.multiplySize(pallet, bay.palletFor(scene.working() ? LargeBench.wide(terminal,
                    preinstaller.working()) : bay.pallet()), 1, 1);
        }
        final int shutter = pose.index("shutter");
        if (shutter >= 0) {
            pose.setHidden(shutter, scene.shutter() > 1 - SIXTEENTH);
            pose.multiplySize(shutter, 1, Math.max(SIXTEENTH, 1 - scene.shutter()), 1);
        }
        library(pose, rig.getAsJsonObject("lift"), scene, seconds);
        head(pose, rig.getAsJsonObject("head"), scene);
        PreinstallerRenderer.show(pose, "strip_idle", !scene.docked() && !scene.done());
        PreinstallerRenderer.show(pose, "strip_live", scene.docked() && !scene.done());
        PreinstallerRenderer.show(pose, "strip_done", scene.done());
    }

    @Override
    public boolean movesBones() {
        return true;
    }

    /* The machine on its pallet and the console's glass. */
    @Override
    public void draw(final ChainMachineBlockEntity terminal, final KitInstance instance, final PoseStack poses,
                     final MultiBufferSource buffers, final int light, final int overlay, final float partialTick) {
        final JsonObject rig = ChainRigs.of(machine.id());
        if (!(terminal instanceof PreinstallerBlockEntity preinstaller) || !rig.has("head")) {
            return;
        }
        final LargePreinstallerScene scene = scene(preinstaller);
        final ItemStack work = preinstaller.working();
        if (scene.working()) {
            final Vector3f at = ChainRigs.point(rig.getAsJsonObject("case"), "at").add(LargeBench.corner(terminal,
                    work));
            poses.pushPose();
            poses.translate(at.x(), at.y(), at.z() + ChainRigs.number(rig.getAsJsonObject("bay"), "roll")
                    * (1 - scene.out()));
            LargeBench.draw(terminal, work, slot -> true, false, poses, buffers, light, overlay, partialTick);
            poses.popPose();
        }
        glass(rig.getAsJsonObject("screen"), scene, work, KitClock.seconds(partialTick), poses, buffers);
    }

    /* The library's lift from its shelf to the reader, the disc in its hands and then turning behind the window. */
    private static void library(final ModelPose pose, final JsonObject lift, final LargePreinstallerScene scene,
                                final double seconds) {
        final float home = ChainRigs.number(lift, "home");
        final float shelf = ChainRigs.number(lift, "shelf");
        final float slot = ChainRigs.number(lift, "slot");
        final float up = scene.lowered() <= 0 ? (shelf - home) * scene.fetched()
                : shelf - home + (slot - shelf) * scene.lowered();
        final float reach = ChainRigs.number(lift, "reach") * scene.fetched() * PIXELS;
        PreinstallerRenderer.move(pose, "lift", 0, up * PIXELS, 0);
        PreinstallerRenderer.move(pose, "hands", reach, up * PIXELS, 0);
        PreinstallerRenderer.move(pose, "disc", reach, up * PIXELS, 0);
        PreinstallerRenderer.show(pose, "disc", scene.discOut() && !scene.discIn());
        PreinstallerRenderer.show(pose, "gap", scene.discOut());
        PreinstallerRenderer.show(pose, "platter", scene.discIn());
        PreinstallerRenderer.show(pose, "platter_marks", scene.discIn());
        PreinstallerRenderer.show(pose, "reader_lamp", scene.reading() && (int) (seconds * BLINKS) % 2 == 1);
        final int marks = pose.index("platter_marks");
        if (marks >= 0) {
            final float turn = scene.reading() ? (float) (seconds * DISC_SPEED % 360) : 0;
            pose.setTurn(marks, new Quaternionf().rotationZ((float) Math.toRadians(-turn)));
        }
    }

    /* The trolley along its bridge, the head down on its mast, and each plug's cable bowing between the two. */
    private static void head(final ModelPose pose, final JsonObject head, final LargePreinstallerScene scene) {
        final float down = ChainRigs.number(head, "down") * scene.lowerHead() * PIXELS;
        final float dock = ChainRigs.number(head, "dock") * scene.plugged() * PIXELS;
        for (final String bone : HEAD) {
            PreinstallerRenderer.move(pose, bone, 0, bone.equals(HEAD[0]) ? 0 : -down, dock);
        }
        PreinstallerRenderer.show(pose, HEAD[2], scene.docked());
        final float height = ChainRigs.number(head, "v") * PIXELS;
        final float top = ChainRigs.number(head, "mast_top") * PIXELS;
        final float rest = top - height - MAST_FOOT;
        for (int stage = 0; stage < BARS.length; stage++) {
            // Each stage hangs a third of the way lower than the one before, down to the head.
            final float drop = (top - (height - down) - MAST_ROOM) * stage / BARS.length;
            final float before = MAST_STEP * stage;
            PreinstallerRenderer.move(pose, BARS[stage], 0, before - drop, dock);
            final int at = pose.index(BARS[stage]);
            if (at >= 0) {
                pose.multiplySize(at, 1, (rest + down - drop) / (rest - before), 1);
            }
        }
        cables(pose, head, scene, down, dock, height);
    }

    private static void cables(final ModelPose pose, final JsonObject head, final LargePreinstallerScene scene,
                               final float down, final float dock, final float height) {
        final int pieces = (int) ChainRigs.number(head, "cables");
        final float length = ChainRigs.number(head, "cable");
        final float slack = BOW + BOW_UP * (1 - scene.lowerHead());
        final Vector3fc side = new Vector3f(1, 0, 0);
        final JsonArray plugs = head.getAsJsonArray("cable_at");
        for (int cable = 0; cable < plugs.size(); cable++) {
            final JsonArray at = plugs.get(cable).getAsJsonArray();
            final Vector3f plug = new Vector3f(at.get(0).getAsFloat(), at.get(1).getAsFloat(),
                    at.get(2).getAsFloat());
            Vector3f from = bow(plug, cable, 0, down, dock, height, slack);
            for (int piece = 0; piece < pieces; piece++) {
                final Vector3f to = bow(plug, cable, (piece + 1F) / pieces, down, dock, height, slack);
                final Vector3f way = new Vector3f(to).sub(from);
                final float span = way.length();
                PrebuilderRenderer.place(pose, "cable_" + cable + "_" + piece, PrebuilderRenderer.along(way, side),
                        from, 1, 1, span / length);
                from = to;
            }
        }
    }

    /* A point of a cable's bow, {@code q} of the way from its plug up to the trolley. */
    private static Vector3f bow(final Vector3fc plug, final int cable, final float q, final float down,
                                final float dock, final float height, final float slack) {
        final float bow = (float) Math.sin(Math.PI * q);
        final float up = -down + MAST_ROOM + (CABLE_TOP - (height - down) - MAST_ROOM) * q
                - bow * bow * slack * BOW_DROP;
        return new Vector3f(plug).add(-(cable - 1) * bow * BOW_ASIDE * SIXTEENTH, up * SIXTEENTH,
                (dock + CABLE_OUT - bow * slack) * SIXTEENTH);
    }

    /*
     * The console's glass, read from the floor: which machine is docked, the three bars with what each has written, and
     * a lamp for each of its disks, green once that disk's share of the system is on it.
     */
    private static void glass(final JsonObject screen, final LargePreinstallerScene scene, final ItemStack work,
                              final double seconds, final PoseStack poses, final MultiBufferSource buffers) {
        final Vector3f topLeft = ChainRigs.point(screen, "top_left");
        final float wide = ChainRigs.number(screen, "width") * DOTS;
        final float tall = ChainRigs.number(screen, "height") * DOTS;
        final Glass colours = GLASS.get();
        final Font font = Minecraft.getInstance().font;
        poses.pushPose();
        poses.translate(topLeft.x(), topLeft.y(), topLeft.z());
        poses.mulPose(Axis.YP.rotationDegrees(180));
        poses.scale(SIXTEENTH / DOTS, -SIXTEENTH / DOTS, SIXTEENTH);
        // Turned and flipped so, its dots run right and down as one stands before it, and out is +z.
        poses.translate(0, 0, OUT);
        final Matrix4f face = poses.last().pose();
        final VertexConsumer fill = buffers.getBuffer(RenderType.textBackground());
        PreinstallerRenderer.rect(fill, face, 0, 0, wide, HEADER, colours.header());
        final float[] far = {scene.firmware(), scene.system(), scene.programs()};
        final int[] inks = {colours.firmware(), colours.system(), colours.programs()};
        for (int bar = 0; bar < far.length; bar++) {
            final float y = BAR_Y + bar * BAR_PITCH + 1;
            // The track is drawn only past what is filled, so the two never lie on one plane.
            final float end = scene.docked() ? BAR_X + (wide - 6 - BAR_X) * far[bar] : BAR_X;
            PreinstallerRenderer.rect(fill, face, end, y, wide - 6, y + 6, colours.track());
            if (end > BAR_X) {
                PreinstallerRenderer.rect(fill, face, BAR_X, y, end, y + 6, inks[bar]);
            }
        }
        final int disks = scene.working() ? disks(work) : 0;
        final int pitch = disks > ROOMY ? CLOSE_PITCH : DISK_PITCH;
        for (int disk = 0; disk < disks; disk++) {
            final float x = 4 + disk * pitch;
            PreinstallerRenderer.rect(fill, face, x, tall - 16, x + (disks > ROOMY ? CLOSE_WIDE : DISK_WIDE), tall - 4,
                    colours.track());
        }
        // The words go over what is lit, once all of it is.
        words(font, face, buffers, scene.docked() ? nameOf(work) : PreinstallerTexts.WAITING, 4, 2, 1,
                scene.docked() ? colours.name() : colours.waiting());
        if (scene.done()) {
            final String done = GameText.resolve(PreinstallerTexts.DONE);
            PreinstallerRenderer.words(font, face, buffers, done, wide - 4 - font.width(done), 2, ABOVE, 1,
                    colours.done());
        }
        final TextKey[] labels = {PreinstallerTexts.FIRMWARE, PreinstallerTexts.SYSTEM, PreinstallerTexts.PROGRAMS};
        for (int bar = 0; bar < labels.length; bar++) {
            words(font, face, buffers, labels[bar], 4, BAR_Y + bar * BAR_PITCH, SMALL,
                    scene.docked() ? colours.word() : colours.unused());
        }
        for (int disk = 0; disk < disks; disk++) {
            final boolean written = scene.docked() && scene.system() > disk / (float) disks;
            PreinstallerRenderer.words(font, face, buffers, GameText.resolve(PreinstallerTexts.DRIVE.with(disk + 1)),
                    4 + disk * pitch + 3, tall - 13, ABOVE, SMALL, written ? colours.disk() : colours.diskOff());
        }
        poses.popPose();
    }

    private static void words(final Font font, final Matrix4f face, final MultiBufferSource buffers,
                              final TextKey text, final float x, final float y, final float size, final int argb) {
        PreinstallerRenderer.words(font, face, buffers, GameText.resolve(text), x, y, ABOVE, size, argb);
    }

    private static TextKey nameOf(final ItemStack work) {
        final Block block = Block.byItem(work.getItem());
        return block instanceof WanGatewayBlock ? PreinstallerTexts.GATEWAY
                : block instanceof SubframeBlock ? PreinstallerTexts.SUBFRAME : PreinstallerTexts.MAINFRAME;
    }

    /* How many disks the machine has. */
    private static int disks(final ItemStack work) {
        int disks = 0;
        for (final ItemStack part : work.getOrDefault(ComputingComponents.ASSEMBLED_HARDWARE.get(),
                ItemContainerContents.EMPTY).nonEmptyItems()) {
            disks += HardwareRegistry.disk(part) != null ? 1 : 0;
        }
        return disks;
    }

    private static LargePreinstallerScene scene(final PreinstallerBlockEntity preinstaller) {
        return !preinstaller.running() || preinstaller.working().isEmpty() ? LargePreinstallerScene.IDLE
                : LargePreinstallerScene.at(preinstaller.done(), preinstaller.firmwareShare(),
                        preinstaller.systemShare());
    }

    /**
     * The console's colours.
     *
     * @param header   the band its name is on
     * @param name     the name of the machine docked
     * @param waiting  WAITING
     * @param word     a bar's word while it writes
     * @param unused   a bar's word with nothing docked
     * @param done     DONE
     * @param track    a bar's track and a disk's lamp
     * @param firmware the firmware's bar
     * @param system   the system's bar
     * @param programs the programs' bar
     * @param disk     a disk's name once written
     * @param diskOff  a disk's name before that
     */
    public record Glass(int header, int name, int waiting, int word, int unused, int done, int track, int firmware,
                        int system, int programs, int disk, int diskOff) {
    }
}
