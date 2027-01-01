/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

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
import dev.jstech.computers.client.chain.JobPlaces;
import dev.jstech.computers.client.chain.JobWork;
import dev.jstech.computers.registry.ComputingComponents;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.core.client.model.kit.IKitDriver;
import dev.jstech.core.client.model.kit.IKitExtras;
import dev.jstech.core.client.model.kit.KitBlockEntityRenderer;
import dev.jstech.core.client.model.kit.KitInstance;
import dev.jstech.core.model.JobClock.Moment;
import dev.jstech.core.model.ModelAnimator;
import dev.jstech.core.model.ModelPose;
import dev.jstech.core.model.WorkStages.Stage;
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
import org.joml.Vector3f;

/**
 * Draws the formed Large Preinstaller from its terminal (computers/docs/design/survival.md), as its approved mock draws
 * it: the machine comes out on its pallet between the two towers, the head comes down and plugs into it, a robot takes
 * the system's disc off its shelf across to the machine's own drive, rings of code turn round it while it is written,
 * and then all of it goes back. Its model moves all of it, by how far the job has gone; the machine is drawn by its own
 * renderer ({@link LargeBench}) where the model has brought it, on a pallet as wide as it is; and the console says
 * which machine it is, how far the firmware, the system and the programs are, and which of its disks have been written.
 */
@PaletteHolder
public final class LargePreinstallerRenderer implements IKitDriver<ChainMachineBlockEntity>,
        IKitExtras<ChainMachineBlockEntity> {

    /** The console's glass and what it says on it. */
    public static final Palette<Glass> GLASS = Palettes.declare(JsComputers.MODID,
            "machine/large_preinstaller_screen", new Glass(0xFF1E1422, 0xFFE4AADC, 0xFF7D8A9C, 0xFFCDD6E2, 0xFF464E5A,
                    0xFF5FE07A, 0xFF1C222C, 0xFFF0B23A, 0xFF5FE07A, 0xFF46C8F0, 0xFF5FE07A, 0xFF5A626E));
    private static final String MACHINE = "large_preinstaller";
    private static final String PLACE = "chassis";
    private static final String PALLET = "pallet";
    private static final float SIXTEENTH = 1F / 16F;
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

    private LargePreinstallerRenderer() {
    }

    /** The renderer of the Large Preinstaller's terminal. */
    public static BlockEntityRenderer<ChainMachineBlockEntity> create(final ChainMachine machine) {
        final LargePreinstallerRenderer drawn = new LargePreinstallerRenderer();
        return KitBlockEntityRenderer.<ChainMachineBlockEntity>formedOnly(machine.modelId())
                .driver(drawn).extras(drawn).mostlyStill(ChainMachineRenderer::moving, terminal -> 0).build();
    }

    @Override
    public void drive(final ChainMachineBlockEntity terminal, final ModelAnimator animator, final double seconds) {
        JobWork.of(terminal).animate(animator, ChainRigs.of(MACHINE), seconds);
    }

    /* The pallet under the machine as wide as the machine is. */
    @Override
    public void move(final ChainMachineBlockEntity terminal, final ModelPose pose, final double seconds) {
        final JsonObject rig = ChainRigs.of(MACHINE);
        final int pallet = pose.index(PALLET);
        if (pallet >= 0 && rig.has("bay") && terminal instanceof PreinstallerBlockEntity preinstaller
                && !preinstaller.working().isEmpty()) {
            pose.multiplySize(pallet, PrebuilderRig.Bay.of(rig.getAsJsonObject("bay")).palletFor(LargeBench.wide(
                    terminal, preinstaller.working())), 1, 1);
        }
    }

    @Override
    public boolean movesBones() {
        return true;
    }

    /* The machine on its pallet, where the model has brought it, and the console's glass. */
    @Override
    public void draw(final ChainMachineBlockEntity terminal, final KitInstance instance, final PoseStack poses,
                     final MultiBufferSource buffers, final int light, final int overlay, final float partialTick) {
        final JsonObject rig = ChainRigs.of(MACHINE);
        if (!(terminal instanceof PreinstallerBlockEntity preinstaller) || !rig.has("screen")) {
            return;
        }
        final Moment now = JobWork.of(terminal).moment();
        final ItemStack work = preinstaller.working();
        final Matrix4f moved = now.stage() == Stage.REST || work.isEmpty() ? null
                : JobPlaces.moved(instance, PLACE, "");
        if (moved != null) {
            final Vector3f at = ChainRigs.point(rig.getAsJsonObject("case"), "at").add(LargeBench.corner(terminal,
                    work));
            poses.pushPose();
            poses.mulPose(moved);
            poses.translate(at.x(), at.y(), at.z());
            LargeBench.draw(terminal, work, slot -> true, false, poses, buffers, light, overlay, partialTick);
            poses.popPose();
        }
        glass(rig.getAsJsonObject("screen"), preinstaller, now, poses, buffers);
    }

    /*
     * The console's glass, read from the floor: which machine is docked, the three bars with what each has written, and
     * a lamp for each of its disks, green once that disk's share of the system is on it.
     */
    private static void glass(final JsonObject screen, final PreinstallerBlockEntity machine, final Moment now,
                              final PoseStack poses, final MultiBufferSource buffers) {
        final ItemStack work = machine.working();
        final boolean docked = now.stage() == Stage.WORKING || now.stage() == Stage.FINISH;
        final float firmware = machine.firmwareShare();
        final float system = Math.min(1, firmware + machine.systemShare());
        final float[] far = {PreinstallerRenderer.written(now.worked(), 0, firmware),
            PreinstallerRenderer.written(now.worked(), firmware, system),
            PreinstallerRenderer.written(now.worked(), system, 1)};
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
        final int[] inks = {colours.firmware(), colours.system(), colours.programs()};
        for (int bar = 0; bar < far.length; bar++) {
            final float y = BAR_Y + bar * BAR_PITCH + 1;
            // The track is drawn only past what is filled, so the two never lie on one plane.
            final float end = docked ? BAR_X + (wide - 6 - BAR_X) * far[bar] : BAR_X;
            if (end < wide - 6) {
                PreinstallerRenderer.rect(fill, face, end, y, wide - 6, y + 6, colours.track());
            }
            if (end > BAR_X) {
                PreinstallerRenderer.rect(fill, face, BAR_X, y, end, y + 6, inks[bar]);
            }
        }
        final int disks = now.stage() == Stage.REST ? 0 : disks(work);
        final int pitch = disks > ROOMY ? CLOSE_PITCH : DISK_PITCH;
        for (int disk = 0; disk < disks; disk++) {
            final float x = 4 + disk * pitch;
            PreinstallerRenderer.rect(fill, face, x, tall - 16, x + (disks > ROOMY ? CLOSE_WIDE : DISK_WIDE), tall - 4,
                    colours.track());
        }
        // The words go over what is lit, once all of it is.
        words(font, face, buffers, docked ? nameOf(work) : PreinstallerTexts.WAITING, 4, 2, 1,
                docked ? colours.name() : colours.waiting());
        if (now.stage() == Stage.FINISH) {
            final String done = GameText.resolve(PreinstallerTexts.DONE);
            PreinstallerRenderer.words(font, face, buffers, done, wide - 4 - font.width(done), 2, ABOVE, 1,
                    colours.done());
        }
        final TextKey[] labels = {PreinstallerTexts.FIRMWARE, PreinstallerTexts.SYSTEM, PreinstallerTexts.PROGRAMS};
        for (int bar = 0; bar < labels.length; bar++) {
            words(font, face, buffers, labels[bar], 4, BAR_Y + bar * BAR_PITCH, SMALL,
                    docked ? colours.word() : colours.unused());
        }
        for (int disk = 0; disk < disks; disk++) {
            final boolean written = docked && far[1] > disk / (float) disks;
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
