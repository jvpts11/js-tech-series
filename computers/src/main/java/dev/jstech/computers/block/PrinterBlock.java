/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.jstech.computers.ComputingLooks;
import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.blockentity.PrinterBlockEntity;
import dev.jstech.computers.item.CabinetBlockItem;
import dev.jstech.computers.menu.PrinterMenu;
import dev.jstech.computers.printer.PrinterModel;
import dev.jstech.core.connect.FacePorts;
import dev.jstech.core.connect.IFaceConnector;
import dev.jstech.core.content.BlockBuilder;
import dev.jstech.core.content.Device;
import dev.jstech.core.content.DeviceBlock;
import dev.jstech.core.content.IBlockLook;
import dev.jstech.core.content.IBlockModel;
import dev.jstech.core.content.IItemLook;
import dev.jstech.core.content.ModContent;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.EraCodecs;
import dev.jstech.core.text.GameText;
import dev.jstech.core.text.TextHolder;
import dev.jstech.core.text.TextKey;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * A printer, one for each era, generic: it prints whatever a program of its computer sends it. A click with paper fills
 * its tray; a plain click opens its window, with the tray, the job printing, the queue and the sheets that came out.
 * It links to a computer as a drive does, against it or on a peripheral cable of any era into the port on its back.
 */
@TextHolder
public class PrinterBlock extends DeviceBlock implements IFaceConnector, IEraChassisBlock {

    private final Era era;
    private final PrinterModel model;
    private final String drawnAs;

    public static final MapCodec<PrinterBlock> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            propertiesCodec(),
            EraCodecs.CODEC.fieldOf("era").forGetter(b -> b.era)
    ).apply(i, PrinterBlock::new));

    /** The printer's block entity, ticking its link and its pages, with its window as its menu. */
    private static final Device<PrinterBlockEntity> DEVICE = Device.of(() -> ComputingModule.PRINTER_BE.get())
            .ticks(PrinterBlockEntity::serverTick)
            .opensMenu(PrinterMenu::new);
    private static final TextKey TRAY_FULL = TextKey.of("block.jsc.printer.tray_full", "The paper tray is full");

    /* A printer's item in its slot, and what it shows there of its lamps and its paper: nothing. */
    private static final CabinetBlockItem.Fit FIT = new CabinetBlockItem.Fit(16.0F, 0.0F, -0.5F, 0.0F);
    private static final List<String> AT_REST = List.of(ComputingLooks.PRINTER_POWER_LAMP,
            ComputingLooks.PRINTER_BUSY_LAMP, ComputingLooks.PRINTER_PAPER);

    /** This mod's printer of {@code era}. */
    public PrinterBlock(final Properties properties, final Era era) {
        this(properties, PrinterModel.of(era), ComputingLooks.printer(era), era);
    }

    private PrinterBlock(final Properties properties, final PrinterModel model, final String drawnAs, final Era era) {
        super(properties, DEVICE);
        this.era = era;
        this.model = model;
        this.drawnAs = drawnAs;
    }

    /**
     * Starts the block {@code id} of the printer {@code model} in {@code content}, drawn from the model
     * {@code drawnAs}; its mod names it and shelves it.
     */
    public static BlockBuilder<PrinterBlock> declared(final ModContent content, final String id,
                                                      final PrinterModel model, final String drawnAs) {
        return content.block(id, properties -> new PrinterBlock(properties, model, drawnAs, model.era()))
                .properties(properties -> properties.mapColor(MapColor.COLOR_GRAY).strength(1.5F)
                        .sound(SoundType.METAL).noOcclusion())
                .look(IBlockLook.fixed(new IBlockModel.ParticleOnly(id + "_body",
                        ComputingLooks.particleOf(drawnAs, ""))))
                .geo(ComputingLooks.PRINTER)
                .item((block, properties) -> new CabinetBlockItem(block, properties, ComputingLooks.PRINTER, drawnAs,
                        FIT, AT_REST))
                .itemLook(IItemLook.DRAWN_BY_ENTITY);
    }

    /** The printer this block is. */
    public PrinterModel model() {
        return model;
    }

    /** The model it is drawn from, by its name among the printers'. */
    public String drawnAs() {
        return drawnAs;
    }

    public Era era() {
        return era;
    }

    @Override
    public Era chassisEra() {
        return era;
    }

    /* Its tooltip says whether it prints in color, which a player choosing one for a picture wants to know. */
    @Override
    public void appendHoverText(final ItemStack stack, final Item.TooltipContext context, final List<Component> lines,
                                final TooltipFlag flag) {
        super.appendHoverText(stack, context, lines, flag);
        lines.add(GameText.component(model().printsIn()).withStyle(ChatFormatting.GRAY));
    }

    /** The device port in the middle of its back, which takes every era's peripheral cable. */
    @Override
    public FacePorts ports() {
        return PeripheralSockets.back();
    }

    /** Another mod's is written as the block it is, since its model cannot be read back. */
    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return model == PrinterModel.of(era) ? CODEC : MapCodec.unit(this);
    }

    /** The printer is one model drawn by the block entity; the block itself paints nothing over it. */
    @Override
    protected RenderShape getRenderShape(final BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    /* Each printer stands on a base that fills its block, so the shape is the plain cube. */
    @Override
    protected VoxelShape getShape(final BlockState state, final BlockGetter level, final BlockPos pos,
                                  final CollisionContext context) {
        return Shapes.block();
    }

    /* Paper or empty maps in hand go into the tray, as much as it takes; anything else opens the window. */
    @Override
    protected ItemInteractionResult useItemOn(final ItemStack heldStack, final BlockState state, final Level level,
                                              final BlockPos pos, final Player player, final InteractionHand hand,
                                              final BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof PrinterBlockEntity tray)
                || !tray.paper().isItemValid(0, heldStack)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (level.isClientSide()) {
            return ItemInteractionResult.SUCCESS;
        }
        if (level.getBlockEntity(pos) instanceof PrinterBlockEntity printer) {
            final ItemStack left = printer.paper().insertItem(0, heldStack.copy(), false);
            if (left.getCount() == heldStack.getCount()) {
                // Nothing went in, so the click would otherwise look like it did nothing at all.
                player.displayClientMessage(GameText.component(TRAY_FULL), true);
            }
            heldStack.setCount(left.getCount());
        }
        return ItemInteractionResult.SUCCESS;
    }
}
