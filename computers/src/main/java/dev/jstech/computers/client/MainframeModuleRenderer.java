/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.jstech.computers.ComputingLooks;
import dev.jstech.computers.blockentity.MainframeBlockEntity;
import dev.jstech.computers.client.monitor.GlassFaces;
import dev.jstech.computers.hardware.BayDriveSpec;
import dev.jstech.computers.hardware.CaseGlass;
import dev.jstech.computers.hardware.FrontArea;
import dev.jstech.computers.mainframe.AbstractMainframeModuleBlockEntity;
import dev.jstech.computers.mainframe.ConsoleJumper;
import dev.jstech.computers.mainframe.ConsoleModuleBlockEntity;
import dev.jstech.computers.mainframe.IMainframeModule;
import dev.jstech.computers.mainframe.IoModuleBlockEntity;
import dev.jstech.computers.mainframe.MainframeModuleChain;
import dev.jstech.computers.mainframe.MainframeModuleKind;
import dev.jstech.computers.mainframe.MainframeModuleStructure;
import dev.jstech.computers.mainframe.MainframeSide;
import dev.jstech.computers.mainframe.MainframeStyle;
import dev.jstech.computers.mainframe.PartsModuleBlockEntity;
import dev.jstech.computers.mainframe.TapeModuleBlockEntity;
import dev.jstech.computers.os.media.DiscTray;
import dev.jstech.core.client.model.kit.IKitDriver;
import dev.jstech.core.client.model.kit.IKitExtras;
import dev.jstech.core.client.model.kit.KitBlockEntityRenderer;
import dev.jstech.core.client.model.kit.KitInstance;
import dev.jstech.core.gui.Tube;
import dev.jstech.core.model.ModelAnimator;
import dev.jstech.core.model.ModelPose;
import dev.jstech.core.util.Loaded;
import java.util.EnumMap;
import java.util.Map;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

/**
 * Draws a Mainframe module as the module of its style (computers/docs/design/computers.md): the blanking covers off on
 * the sides its row docks it by, and what it holds and does as the player sees it: the disks in the Storage Module's
 * bays and their lamps, the cards standing in the Card Expansion Module's slots (the real cards, each on its slot's
 * seat), its lamps, its blank plates and its cover, the Memory Expansion Module's bank lamps, the Tape Library's
 * accessor at work, the I/O Module's trays riding and its discs and stick, the console cable's halves, and the Console
 * Module's monitor showing its Mainframe's picture, live.
 */
public final class MainframeModuleRenderer<T extends BlockEntity> implements IKitDriver<T>, IKitExtras<T> {

    /* The Console Module's screen: on the front of its upper block, standing half a pixel out of it. */
    private static final CaseGlass CONSOLE_GLASS = new CaseGlass(new FrontArea(10, 24, 54, 58), 0, Tube.COLOUR);
    private static final int CONSOLE_PROUD = 2;
    private static final String CLIPS = "animation.mainframe_module.";
    private static final String[] DISKS = DeviceLamps.numbered("disk_", 6);
    private static final String[] DISK_LAMPS = DeviceLamps.numbered("disk_lamp_", 6);
    private static final String[] SLOT_LAMPS = DeviceLamps.numbered("slot_lamp_", 7);
    private static final String[] SLOT_BLANKS = DeviceLamps.numbered("slot_blank_", 7);
    private static final String[] TRAYS = {"tray_1", "tray_2"};
    /* The anchors on the I/O Module's trays that carry their discs. */
    private static final String[] DISCS = {"bay1_disc", "bay2_disc"};
    /* The I/O Module's bays' trays and lamps, by the bones they are, and the anchors of the sticks in its ports. */
    private static final String[] BAY_TRAYS = {"bay1_tray", "bay2_tray"};
    private static final String[] BAY_LAMPS = {"bay1_lamp", "bay2_lamp"};
    private static final String[] STICKS = DeviceLamps.numbered("usb_", IoModuleBlockEntity.PORTS);
    /* The parts' slot keys, past any machine's own, so a card drawn here is noted apart from a cabinet's. */
    private static final int CARD_KEYS = 1_000;
    /*
     * How each module that holds parts shows them: the Storage Module's disks and lamps, the Card Expansion Module's
     * lamps, plates and cover, the Memory Expansion Module's bank lamps.
     */
    private static final Map<MainframeModuleKind, IPartsPose> PARTS_POSES = new EnumMap<>(Map.of(
            MainframeModuleKind.STORAGE, MainframeModuleRenderer::moveDisks,
            MainframeModuleKind.CARD_EXPANSION, MainframeModuleRenderer::moveCards,
            MainframeModuleKind.MEMORY_EXPANSION, (parts, pose, running) -> DeviceLamps.show(pose, "lamps",
                    running && !parts.held().isEmpty())));

    private MainframeModuleRenderer() {
    }

    /* How a module that holds parts shows them on its model. */
    @FunctionalInterface
    private interface IPartsPose {
        void show(PartsModuleBlockEntity parts, ModelPose pose, boolean running);
    }

    /** The renderer of every Mainframe module of one block entity type. */
    public static <T extends BlockEntity> BlockEntityRenderer<T> create(
            final BlockEntityRendererProvider.Context context) {
        final MainframeModuleRenderer<T> drawn = new MainframeModuleRenderer<>();
        return KitBlockEntityRenderer.<T>look(ComputingLooks.MAINFRAME_MODULE)
                .driver(drawn)
                .extras(drawn)
                .box(MainframeModuleRenderer::box)
                .build();
    }

    @Override
    public void drive(final T thing, final ModelAnimator animator, final double seconds) {
        if (!(thing instanceof IMainframeModule module)) {
            return;
        }
        final String model = CLIPS + ComputingLooks.mainframeModule(thing) + ".";
        final boolean running = running(thing, module);
        if (thing instanceof IoModuleBlockEntity io) {
            for (int bay = 0; bay < IoModuleBlockEntity.BAYS; bay++) {
                DeviceClips.play(animator, TRAYS[bay], bayClip(io, bay, model + "bay" + (bay + 1) + "_"), seconds);
            }
            return;
        }
        if (thing instanceof TapeModuleBlockEntity tape) {
            final boolean reels = module.style() == MainframeStyle.VINTAGE
                    || module.style() == MainframeStyle.STARFLARE;
            DeviceClips.play(animator, "work", tape.working() ? model + (reels ? "reels" : "picker") : null, seconds);
            return;
        }
        final boolean fans = module.kind() == MainframeModuleKind.CARD_EXPANSION
                || module.kind() == MainframeModuleKind.MEMORY_EXPANSION;
        DeviceClips.play(animator, "work", fans && running ? model + "fans" : null, seconds);
    }

    @Override
    public void move(final T thing, final ModelPose pose, final double seconds) {
        if (!(thing instanceof IMainframeModule module)) {
            return;
        }
        for (final MainframeSide side : MainframeSide.values()) {
            DeviceLamps.show(pose, side.cover(), !side.in(module.dockedSides()));
        }
        final boolean running = running(thing, module);
        ModulePanels.pose(thing, pose, running);
        if (thing instanceof PartsModuleBlockEntity parts) {
            moveParts(parts, pose, running);
        } else if (thing instanceof IoModuleBlockEntity io) {
            moveBays(io, pose);
        }
        if (thing instanceof ConsoleJumper.IJumpered jumpered
                && thing instanceof AbstractMainframeModuleBlockEntity own) {
            final boolean joined = thing.getLevel() != null && ConsoleJumper.partner(thing.getLevel(), own) != null;
            for (final MainframeSide side : MainframeSide.values()) {
                DeviceLamps.show(pose, side.jumper(), joined && jumpered.jumper() == side);
            }
        }
    }

    @Override
    public boolean movesBones() {
        return true;
    }

    @Override
    public void draw(final T thing, final KitInstance model, final PoseStack poses, final MultiBufferSource buffers,
                     final int light, final int overlay, final float partialTick) {
        if (thing instanceof PartsModuleBlockEntity parts && parts.kind() == MainframeModuleKind.CARD_EXPANSION) {
            final PartModels.Drawer drawer = new PartModels.Drawer(thing, running(thing, parts), poses, buffers,
                    light, overlay, partialTick);
            for (int slot = 0; slot < parts.places(); slot++) {
                final ItemStack card = parts.part(slot);
                if (!card.isEmpty()) {
                    drawer.slot(CARD_KEYS + slot, BuiltInRegistries.ITEM.getKey(card.getItem()), model,
                            "slot" + slot + "_t");
                }
            }
        }
        if (thing instanceof IoModuleBlockEntity io) {
            for (int bay = 0; bay < DISCS.length; bay++) {
                CaseFrontMedia.drawDisc(model, DISCS[bay], io.held(bay), io.getLevel(), poses, buffers, light,
                        overlay);
            }
            for (int port = 0; port < io.ports(); port++) {
                CaseFrontMedia.drawStick(model, STICKS[port], io.stick(port), io.getLevel(), poses, buffers, light,
                        overlay);
            }
        }
        if (thing instanceof IMainframeModule module) {
            ModulePanels.words(thing, module, model, poses, buffers, running(thing, module));
        }
        if (thing instanceof ConsoleModuleBlockEntity console && console.lit()) {
            poses.pushPose();
            poses.translate(0.0F, 1.0F, 0.0F);
            GlassFaces.drawProud(console.getBlockPos(), CONSOLE_GLASS, CONSOLE_PROUD, poses, buffers);
            poses.popPose();
        }
    }

    /* What a module that holds parts shows of them; the other kinds show none. */
    private static void moveParts(final PartsModuleBlockEntity parts, final ModelPose pose, final boolean running) {
        final IPartsPose shows = PARTS_POSES.get(parts.kind());
        if (shows != null) {
            shows.show(parts, pose, running);
        }
    }

    /*
     * The clip an I/O Module's bay plays, its clips' names begun with {@code prefix}: a drive's tray riding out and in,
     * or standing out; a hot-swap bay's caddy riding in as its disk goes in and out as it comes out; none at rest.
     */
    @Nullable
    private static String bayClip(final IoModuleBlockEntity io, final int bay, final String prefix) {
        final BayDriveSpec.Kind kind = io.kind(bay);
        if (kind == null) {
            return null;
        }
        final DiscTray.Clips clips = new DiscTray.Clips(prefix + "open_tray", prefix + "close_tray",
                prefix + "tray_out");
        if (kind != BayDriveSpec.Kind.HOT_SWAP) {
            return io.tray(bay).playing(clips, io.getLevel());
        }
        if (!io.caddies().moving(bay, io.getLevel())) {
            return null;
        }
        return io.caddies().wentIn(bay) ? clips.closing() : clips.opening();
    }

    /*
     * The I/O Module's bays: a hot-swap bay shows its caddy only with a disk in it, and a bay's lamp blinks while the
     * Mainframe reads its disc or works its disk, as on a small computer's case.
     */
    private static void moveBays(final IoModuleBlockEntity io, final ModelPose pose) {
        final boolean blink = DeviceLamps.blinkLit(io.getLevel());
        for (int bay = 0; bay < IoModuleBlockEntity.BAYS; bay++) {
            DeviceLamps.show(pose, BAY_LAMPS[bay], blink && io.works(bay));
            DeviceLamps.show(pose, BAY_TRAYS[bay], io.kind(bay) != BayDriveSpec.Kind.HOT_SWAP
                    || io.caddies().shown(bay));
        }
    }

    /* The Storage Module's disks in their bays, each lamp lit while its disk is in and the Mainframe runs. */
    private static void moveDisks(final PartsModuleBlockEntity parts, final ModelPose pose, final boolean running) {
        for (int bay = 0; bay < DISKS.length; bay++) {
            final boolean held = !parts.part(bay).isEmpty();
            DeviceLamps.show(pose, DISKS[bay], held);
            DeviceLamps.show(pose, DISK_LAMPS[bay], held && running);
        }
    }

    /* The Card Expansion Module's slot lamps, the blank plates of its empty slots, and its cover while on. */
    private static void moveCards(final PartsModuleBlockEntity parts, final ModelPose pose, final boolean running) {
        for (int slot = 0; slot < SLOT_LAMPS.length; slot++) {
            final boolean held = !parts.part(slot).isEmpty();
            DeviceLamps.show(pose, SLOT_LAMPS[slot], held && running);
            DeviceLamps.show(pose, SLOT_BLANKS[slot], !held);
        }
        DeviceLamps.show(pose, "cardcover", parts.coverOn());
    }

    /* Whether the Mainframe the module's row docks it on runs, as its players see it. */
    private static boolean running(final BlockEntity thing, final IMainframeModule module) {
        if (thing.getLevel() == null || module.dockedSides() == 0) {
            return false;
        }
        final MainframeModuleChain.Docking docking = MainframeModuleChain.dockingOf(thing.getLevel(),
                thing.getBlockPos(), facing(thing), module.style());
        return docking != null && Loaded.blockEntity(thing.getLevel(), docking.mainframe())
                instanceof MainframeBlockEntity mainframe && mainframe.visualRunning();
    }

    /* The module's whole box, both its blocks up and both back, so it is drawn while any of it is in view. */
    private static AABB box(final BlockEntity thing) {
        AABB box = new AABB(thing.getBlockPos());
        for (final BlockPos block : MainframeModuleStructure.FOOTPRINT.allPositions(thing.getBlockPos(),
                facing(thing))) {
            box = box.minmax(new AABB(block));
        }
        return box;
    }

    private static Direction facing(final BlockEntity thing) {
        return thing.getBlockState().hasProperty(HorizontalDirectionalBlock.FACING)
                ? thing.getBlockState().getValue(HorizontalDirectionalBlock.FACING) : Direction.NORTH;
    }
}
