/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.jstechseries.projector;

import dev.jstech.core.blockentity.BoolField;
import dev.jstech.core.blockentity.IntField;
import dev.jstech.core.blockentity.SyncedBlockEntity;
import dev.jstech.core.blockentity.ValueField;
import dev.jstech.core.jstechseries.peripheral.IPeripheralEndpoint;
import dev.jstech.core.jstechseries.peripheral.PeripheralCableType;
import dev.jstech.core.jstechseries.peripheral.PeripheralLink;
import dev.jstech.core.jstechseries.peripheral.PeripheralWorlds;
import dev.jstech.core.multiblock.IStructureShape;
import dev.jstech.core.multiblock.MultiblockPattern;
import dev.jstech.core.multiblock.Orientation;
import dev.jstech.core.multiblock.Projectables;
import dev.jstech.core.multiblock.ShapePreview;
import java.util.Collections;
import java.util.Optional;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * A Structure Projector: the multiblock it shows and how, saved and sent to the players who see it, and where it
 * shows it, beyond the projector from whoever placed it, its near side a block away, its middle across from it, its
 * bottom level with it. What is placed, missing or wrong is worked out on each player's side from the world they see,
 * so the projector does no work on the server.
 *
 * <p>It also takes the computing peripheral cable: a computer at the cable's other end may send it a drawing, its
 * {@link ProjectedDrawing projection source}, which it shows in place of a multiblock until another is sent or it is
 * switched off. It keeps working alone with no cable, and the Core never knows which mod's computer sent the drawing.
 */
public final class StructureProjectorBlockEntity extends SyncedBlockEntity implements IPeripheralEndpoint {

    private final ValueField<ResourceLocation> chosen =
            fields().nullable("Chosen", ResourceLocation.CODEC).save().toClient();
    private final IntField turn = fields().integer("Turn", 0).save().toClient();
    private final BoolField mirrored = fields().flag("Mirrored", false).save().toClient();
    private final IntField layer = fields().integer("Layer", 0).save().toClient();
    private final BoolField missingOnly = fields().flag("MissingOnly", false).save().toClient();
    private final BoolField on = fields().flag("On", true).save().toClient();
    private final ValueField<ProjectedDrawing> drawing =
            fields().nullable("Drawing", ProjectedDrawing.CODEC).save().toClient();
    private final PeripheralLink link = new PeripheralLink(fields(), PeripheralCableType.COMPUTING,
            PeripheralWorlds.of(PeripheralCableType.COMPUTING));
    /*
     * What it shows as last laid out, kept while it shows the same the same way: its screen and what draws its ghosts
     * ask many times a second, and a great multiblock takes milliseconds to lay out.
     */
    private @Nullable Laid laid;

    /* How long, in ticks, before it looks again whether the multiblock it shows is still the one of that id. */
    private static final int READ_AGAIN = 20;
    /* The projectors loaded on this player's side, for what draws their ghosts; never filled on a server. */
    private static final Set<StructureProjectorBlockEntity> SHOWN =
            Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));

    public StructureProjectorBlockEntity(final BlockPos pos, final BlockState state) {
        super(StructureProjector.ENTITY.get(), pos, state);
    }

    /** Once a tick on the server: links to the computer its peripheral cable reaches, or drops a broken link. */
    public static void serverTick(final Level level, final BlockPos pos, final BlockState state,
                                  final StructureProjectorBlockEntity projector) {
        if (level instanceof ServerLevel server) {
            projector.link.tick(server, pos);
        }
    }

    /** The projectors loaded on this player's side. */
    public static Set<StructureProjectorBlockEntity> shown() {
        synchronized (SHOWN) {
            return Set.copyOf(SHOWN);
        }
    }

    /** What it shows and how. */
    public ProjectorSettings settings() {
        return new ProjectorSettings(Optional.ofNullable(this.chosen.get()), this.turn.get(), this.mirrored.get(),
                this.layer.get(), this.missingOnly.get(), this.on.get());
    }

    /**
     * Shows as {@code to} says: a multiblock that cannot be shown is not chosen, and one that cannot mirror is not; a
     * sent drawing may be chosen while it holds one, and is let go when the projector is switched off.
     */
    public void apply(final ProjectorSettings to) {
        if (!to.on()) {
            this.drawing.set(null);
        }
        final ResourceLocation id = to.chosen().filter(this::showable).orElse(null);
        this.chosen.set(id);
        this.turn.set(to.turn());
        this.mirrored.set(to.mirrored() && id != null && this.mirrorsChosen(id));
        this.layer.set(to.layer());
        this.missingOnly.set(to.missingOnly());
        this.on.set(to.on());
    }

    /**
     * Takes a drawing from the computer at its cable's other end and shows it as {@code how} says (its turn, mirror,
     * layer and whether only what is missing), switched on, in place of whatever it showed.
     */
    public void project(final ProjectedDrawing sent, final ProjectorSettings how) {
        this.drawing.set(sent);
        this.apply(new ProjectorSettings(Optional.of(ProjectedDrawing.CHOSEN), how.turn(), how.mirrored(),
                how.layer(), how.missingOnly(), true));
    }

    /** The drawing a computer sent it, while it holds one. */
    public Optional<ProjectedDrawing> sentDrawing() {
        return Optional.ofNullable(this.drawing.get());
    }

    /** Whether what it shows now may be shown mirrored. */
    public boolean mirrors() {
        final ResourceLocation id = this.chosen.get();
        return id != null && this.mirrorsChosen(id);
    }

    /** The multiblock it shows, when one is chosen and can still be shown; nothing for a sent drawing. */
    public Optional<IStructureShape> shape() {
        return Optional.ofNullable(this.chosen.get()).flatMap(Projectables::get);
    }

    /** How the multiblock it shows stands: its turn, and mirrored when it is. */
    public Orientation orientation() {
        final int index = Math.floorMod(this.turn.get(), ProjectorSettings.TURNS);
        return this.mirrored.get() ? Orientation.turnsAndMirrors().get(ProjectorSettings.TURNS + index)
                : Orientation.turns().get(index);
    }

    /** What it shows laid out as it stands, every layer, its terminal's block in when known, when one is chosen. */
    public Optional<ShapePreview> preview() {
        final ResourceLocation id = this.chosen.get();
        if (id == null) {
            return Optional.empty();
        }
        final Laid kept = this.laid;
        final Orientation stands = orientation();
        final long now = this.level == null ? 0L : this.level.getGameTime();
        final boolean sent = ProjectedDrawing.CHOSEN.equals(id);
        final boolean same = kept != null && kept.id().equals(id) && kept.stands().equals(stands);
        if (same && !sent && now >= kept.readAt() && now - kept.readAt() < READ_AGAIN) {
            return kept.preview();
        }
        // The drawing or the shape itself says whether it is another: a data pack read again gives new ones.
        final Object from = sent ? this.drawing.get() : Projectables.get(id).orElse(null);
        final Optional<ShapePreview> preview = same && kept.from() == from ? kept.preview()
                : (sent ? this.sentDrawing().map(ProjectedDrawing::preview) : Projectables.preview(id, 0))
                        .map(found -> found.turned(stands));
        this.laid = new Laid(id, stands, from, preview, now);
        return preview;
    }

    /**
     * Where the terminal of what it shows stands: beyond it, away from whoever placed it. The projector turns to face
     * them as it is placed, so what it shows stands on its back side, in front of them and not behind them.
     */
    public BlockPos terminalOf(final ShapePreview preview) {
        final Direction facing = getBlockState().hasProperty(HorizontalDirectionalBlock.FACING)
                ? getBlockState().getValue(HorizontalDirectionalBlock.FACING) : Direction.SOUTH;
        final Direction away = facing.getOpposite();
        final int axis = away.getAxis() == Direction.Axis.X ? 0 : 2;
        final int sign = away.getAxisDirection().getStep();
        final int[] at = preview.anchor(this.worldPosition.getX(), this.worldPosition.getY(),
                this.worldPosition.getZ(), axis, sign);
        return new BlockPos(at[0], at[1], at[2]);
    }

    @Override
    public PeripheralCableType cableType() {
        return this.link.cableType();
    }

    @Override
    public Optional<Long> linkedOwner() {
        return this.link.linkedOwner();
    }

    @Override
    public void onOwnerLinked(final long ownerPos) {
        this.link.linked(ownerPos);
    }

    @Override
    public void onOwnerUnlinked() {
        this.link.unlinked();
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (this.level != null && this.level.isClientSide()) {
            SHOWN.add(this);
        }
    }

    @Override
    public void setRemoved() {
        super.setRemoved();
        SHOWN.remove(this);
    }

    /* Whether {@code id} can be shown now: a registered multiblock, or the sent drawing while one is held. */
    private boolean showable(final ResourceLocation id) {
        return ProjectedDrawing.CHOSEN.equals(id) ? this.drawing.get() != null : Projectables.get(id).isPresent();
    }

    /*
     * Whether what {@code id} names may be shown mirrored: a drawing always, as a player drew it freely; a pattern
     * that says so; a shape by rule is the same both ways.
     */
    private boolean mirrorsChosen(final ResourceLocation id) {
        if (ProjectedDrawing.CHOSEN.equals(id)) {
            return true;
        }
        return Projectables.get(id).filter(shape -> shape instanceof MultiblockPattern pattern && pattern.mirrors())
                .isPresent();
    }

    /*
     * What the projector shows laid out as it stands: what it is and how it stands, the shape or the drawing it was
     * laid out from, and when that was last looked at.
     */
    private record Laid(ResourceLocation id, Orientation stands, @Nullable Object from,
                        Optional<ShapePreview> preview, long readAt) {
    }
}
