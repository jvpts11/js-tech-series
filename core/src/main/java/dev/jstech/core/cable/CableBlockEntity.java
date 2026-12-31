/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Core.
 */
package dev.jstech.core.cable;

import dev.jstech.core.blockentity.IFieldPart;
import dev.jstech.core.blockentity.PartField;
import dev.jstech.core.blockentity.SyncedBlockEntity;
import dev.jstech.core.connect.IFaceConnector;
import dev.jstech.core.connect.Neighbours;
import dev.jstech.core.grid.CoreGrids;
import dev.jstech.core.grid.EndMode;
import dev.jstech.core.grid.GridKind;
import dev.jstech.core.grid.GridPlace;
import dev.jstech.core.look.IDescribedAt;
import dev.jstech.core.moving.BlockMove;
import dev.jstech.core.multiblock.IMultiblockPortHost;
import dev.jstech.core.multiblock.MultiblockPartBlockEntity;
import dev.jstech.core.multiblock.MultiblockPorts;
import dev.jstech.core.multiblock.shape.FormedPort;
import dev.jstech.core.multipart.IFacePart;
import dev.jstech.core.multipart.IPartHost;
import dev.jstech.core.multipart.ISpaceHolder;
import dev.jstech.core.multipart.Microblock;
import dev.jstech.core.multipart.MicroblockLayout;
import dev.jstech.core.multipart.ModelLayout;
import dev.jstech.core.multipart.PartBox;
import dev.jstech.core.multipart.PartStates;
import dev.jstech.core.multipart.PartType;
import dev.jstech.core.multipart.PlacedModel;
import dev.jstech.core.multipart.SmallBlockLayout;
import dev.jstech.core.multipart.SpaceParts;
import dev.jstech.core.multipart.SpaceSlots;
import dev.jstech.core.text.Text;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

/**
 * The block entity of the Core's cable block: the wires running through it, each in its lane, the parts on its faces,
 * and which faces each wire crosses. A wire crosses a face where the block beyond holds a wire it joins, or is a device
 * that takes its line on that face; a wire of energy also plugs into any block that offers the game's energy there,
 * and a pipe into any block that holds fluids there. A part on a face closes it to wires.
 *
 * <p>Each wire is a place of the grid of its kind: it puts itself in as the block loads or as it is laid, joined to the
 * wires and devices it crosses to, and takes itself out as it is taken or the block goes. A wire of data keeps the
 * identity of its network in the save, so a run cut away from every network keeps it across a reload.
 *
 * <p>Which faces each wire crosses is worked out on the server when the block or a neighbour changes, kept in the save
 * and sent to the players who see the block, who draw and shape the wires from it.
 */
public final class CableBlockEntity extends SyncedBlockEntity implements IPartHost, ISpaceHolder, IDescribedAt {

    private final Bundle bundle = new Bundle(this::bundleChanged);
    private final SpaceParts parts = new SpaceParts(this);
    /*
     * Each lane's faces: the low six bits those its wire crosses, the six from bit 8 those it meets a device on, and the
     * six from bit 16 those it reaches a part on the next block over without joining it (an arm drawn, no link).
     */
    private final int[] links = new int[Lane.COUNT];
    /*
     * Each lane's faces its wire was plugged into a structure on, where no port is drawn, in a world of before a wire
     * was held to the port: it stays plugged there until it, or what it plugs into, is taken away.
     */
    private final int[] kept = new int[Lane.COUNT];
    /*
     * Where the port of the structure beyond each face is drawn, when its model says, which a wire plugging into it
     * ends on: three numbers to a face, in pixels from the block's middle, and a bit for each face that has one.
     */
    private final int[] spots = new int[Direction.values().length * 3];
    private int spotFaces;
    private final Map<Lane, NetworkUuid> savedNetworks = new EnumMap<>(Lane.class);
    private final PartField wiresField = fields().part(Bundle.KEY, this.bundle).save().toClient();
    private final PartField partsField = fields().part(SpaceParts.KEY, this.parts).save().toClient();
    private final PartField linksField = fields().part(LINKS, new LinksPart()).save().toClient();
    private final CableEnds ends = new CableEnds(this::endsChanged);
    private final PartField endsField = fields().part(CableEnds.KEY, this.ends).save().toClient();
    /* What each lane's wire carries, as its players see it: worked out by its line, never saved. */
    private final WireFlow[] flows = new WireFlow[Lane.COUNT];
    private final PartField flowsField = fields().part(FLOWS, new FlowsPart()).toClient();
    private boolean inGrids;
    /* Read without its faces (a cable a structure set down): it works them out on its first tick. */
    private boolean linksUnknown;
    private @Nullable BundleShape shape;
    private @Nullable VoxelShape voxels;
    /* The shape without the small blocks, which have no collision, worked out with the shape. */
    private @Nullable VoxelShape solid;

    private static final String LINKS = "Links";
    /* The faces kept from before; that it is there says the cable was saved with its wires held to the ports. */
    private static final String KEPT = "Kept";
    private static final String SPOTS = "Spots";
    private static final String FLOWS = "Flows";
    private static final String NETWORKS = "Networks";
    private static final String LANE = "Lane";
    private static final String NETWORK = "Network";
    private static final int FACE_BITS = 0x3F;
    private static final int PLUG_SHIFT = 8;
    private static final int MEET_SHIFT = 16;
    private static final double PIXEL = 1.0 / 16.0;

    public CableBlockEntity(final BlockPos pos, final BlockState state) {
        super(CoreCables.BLOCK_ENTITY.get(), pos, state);
        fields().whenNeighbourChanges((level, face) -> refreshLinks(false));
    }

    /**
     * A cable holding a wire of each of {@code types}, in no world yet: what a structure sets down. Parts may be added
     * to it before it is saved into the structure; once placed, it works out the faces its wires cross on its first
     * tick.
     */
    public static CableBlockEntity unsettled(final BlockPos pos, final List<CableType> types) {
        CoreCables.checkLanes();
        final CableBlockEntity cable = new CableBlockEntity(pos, CoreCables.BLOCK.get().defaultBlockState());
        for (final CableType type : types) {
            cable.bundle.add(Wire.of(type));
        }
        cable.linksUnknown = true;
        return cable;
    }

    /** Runs the parts' ticks, on the server. */
    public static void serverTick(final Level level, final BlockPos pos, final BlockState state,
                                  final CableBlockEntity cable) {
        cable.parts.tick();
    }

    // The wires

    /** The wires, lane by lane. */
    public List<Wire> wires() {
        return this.bundle.wires();
    }

    /** The wire of {@code type}, or null when the block holds none. */
    public @Nullable Wire wire(final CableType type) {
        return this.bundle.of(type);
    }

    /** Whether the block holds a wire of {@code type}. */
    public boolean holds(final CableType type) {
        return this.bundle.has(type);
    }

    /** Whether {@code wire} could be laid here. */
    public boolean takes(final Wire wire) {
        return this.bundle.takes(wire);
    }

    /** Whether the block holds nothing: no wire and no part. */
    public boolean isEmpty() {
        return pieces() == 0;
    }

    /** How many pieces the block holds: its wires and its parts. */
    public int pieces() {
        return this.bundle.size() + this.parts.count();
    }

    /** Lays {@code wire}, on the server; false when the block does not take it. */
    public boolean lay(final Wire wire) {
        CoreCables.checkLanes();
        if (!this.bundle.add(wire)) {
            return false;
        }
        refreshLinks(false);
        if (this.inGrids && this.level instanceof ServerLevel server) {
            enter(server, wire);
        }
        afterWiresChanged();
        return true;
    }

    /** Takes out the wire of {@code type}, on the server; false when there was none. */
    public boolean take(final CableType type) {
        final Wire wire = this.bundle.of(type);
        if (wire == null) {
            return false;
        }
        if (this.level instanceof ServerLevel server) {
            leave(server, wire);
            LineWear.forget(server, this.worldPosition, type);
        }
        this.bundle.remove(type);
        this.links[wire.slot().id()] = 0;
        this.kept[wire.slot().id()] = 0;
        this.savedNetworks.remove(wire.slot());
        this.ends.clear(wire.slot());
        // Its line never says again what it carries, so the next wire laid in the lane would show what this one did.
        showFlow(wire.slot(), WireFlow.EMPTY);
        if (isEmpty() && this.level != null && !this.level.isClientSide()) {
            // A cable block never stands empty: with its last piece taken out, it goes.
            this.level.removeBlock(this.worldPosition, false);
            return true;
        }
        refreshLinks(false);
        afterWiresChanged();
        return true;
    }

    /** Dyes the wire of {@code type}, on the server; false when there is none or it is that colour already. */
    public boolean dye(final CableType type, final DyeColor dye) {
        final Wire wire = this.bundle.of(type);
        if (wire == null || !this.bundle.dye(wire.dyed(dye))) {
            return false;
        }
        refreshLinks(false);
        if (this.inGrids && this.level instanceof ServerLevel server) {
            // Its colour is what it joins by: it goes back in its grid joined to what it joins now.
            leave(server, wire);
            enter(server, wire.dyed(dye));
        }
        afterWiresChanged();
        return true;
    }

    /** The wire in {@code lane}, or null when the lane is empty. */
    public @Nullable Wire wireIn(final Lane lane) {
        return this.bundle.at(lane);
    }

    /** The faces the wire in {@code lane} crosses, a bit for each in the order of the game's directions. */
    public int links(final Lane lane) {
        return this.links[lane.id()] & FACE_BITS;
    }

    /** The faces the wire in {@code lane} plugs into a device on, a bit for each in the game's order of directions. */
    public int plugs(final Lane lane) {
        return this.links[lane.id()] >> PLUG_SHIFT & FACE_BITS;
    }

    /** Whether the wire of {@code type} crosses {@code face}. */
    public boolean crosses(final CableType type, final Direction face) {
        final Wire wire = this.bundle.of(type);
        return wire != null && (links(wire.slot()) & 1 << face.get3DDataValue()) != 0;
    }

    /** The wires that cross {@code face}. */
    public List<Wire> wiresThrough(final Direction face) {
        final List<Wire> through = new ArrayList<>();
        for (final Wire wire : this.bundle.wires()) {
            if ((links(wire.slot()) & 1 << face.get3DDataValue()) != 0) {
                through.add(wire);
            }
        }
        return through;
    }

    /** How the wire of {@code type} meets what lies beyond {@code face}; the default when the block holds none. */
    public CableEnd end(final CableType type, final Direction face) {
        final Wire wire = this.bundle.of(type);
        return wire == null ? CableEnd.DEFAULT : this.ends.get(wire.slot(), face);
    }

    /** How the wire in {@code lane} meets what lies beyond {@code face}. */
    public CableEnd end(final Lane lane, final Direction face) {
        return this.ends.get(lane, face);
    }

    /**
     * Sets how the wire of {@code type} meets what lies beyond {@code face}, on the server; false when the block holds
     * none or the end was set so already. An end turned off joins and plugs into nothing; the line's mover hears of
     * every change before its next tick.
     */
    public boolean setEnd(final CableType type, final Direction face, final CableEnd end) {
        final Wire wire = this.bundle.of(type);
        if (wire == null || !(this.level instanceof ServerLevel server) || !this.ends.set(wire.slot(), face, end)) {
            return false;
        }
        refreshLinks(true);
        CoreGrids.tapsChanged(server, type.grid());
        setChanged();
        Neighbours.portsChanged(server, this.worldPosition);
        return true;
    }

    /** What the wire in {@code lane} carries, as its line last said. */
    public WireFlow flow(final Lane lane) {
        final WireFlow flow = this.flows[lane.id()];
        return flow == null ? WireFlow.EMPTY : flow;
    }

    /** Shows what the wire in {@code lane} carries, on the server, telling the players who see it when it changed. */
    public void showFlow(final Lane lane, final WireFlow flow) {
        if (!flow(lane).equals(flow)) {
            this.flows[lane.id()] = flow;
            this.flowsField.changed();
        }
    }

    /** Where the wire of {@code type} stands in its grid. */
    public GridPlace place(final CableType type) {
        return GridPlace.wire(this.worldPosition.asLong(), Wire.of(type).slot().id());
    }

    /**
     * The network the wire of {@code type} is on, on the server: the one it reaches the owner of without crossing a run
     * longer than its cable reaches. Empty for none, or a wire of a grid that carries no network.
     */
    public Optional<NetworkUuid> network(final CableType type) {
        final OptionalLong number = dataNumber(type);
        return number.isEmpty() ? Optional.empty()
                : CoreGrids.networkOf((ServerLevel) this.level, number.getAsLong());
    }

    // The parts

    /** The parts standing in the block: the devices on its faces and its microblocks. */
    @Override
    public SpaceParts parts() {
        return this.parts;
    }

    /* A wire met before any part is no part: the wrench and the look-at tooltip leave it to the wire. */
    @Override
    public int aimedPart(final Vec3 start, final Vec3 end) {
        final Aim aim = aim(start, end);
        if (aim.microblock()) {
            return aim.micro();
        }
        return aim.part() == null ? NO_PART : SpaceSlots.face(aim.part().get3DDataValue());
    }

    /* The part a player looks at says what it is doing. */
    @Override
    public void describe(final List<Text> lines, final boolean details, final Player player) {
        final Vec3[] look = CableBlock.lookOf(player);
        final int slot = aimedPart(look[0], look[1]);
        if (slot != NO_PART) {
            this.parts.describe(slot, lines, details);
        }
    }

    /** Whether anything stands on {@code face}: a device or a microblock. */
    public boolean hasPart(final Direction face) {
        return this.parts.has(face);
    }

    public @Nullable PartType<?> partType(final Direction face) {
        return this.parts.type(face);
    }

    public @Nullable IFacePart getPart(final Direction face) {
        return this.parts.get(face);
    }

    /** Mounts {@code part} on {@code face}, when it fits there; whether it was. */
    public boolean addPart(final Direction face, final IFacePart part) {
        return this.parts.add(face, part);
    }

    public @Nullable IFacePart removePart(final Direction face) {
        return this.parts.remove(face);
    }

    public boolean hasAnyPart() {
        return this.parts.any();
    }

    /** Drops what every part holds, and leaves the parts on, as the block goes in a way that keeps them. */
    public void dropAllBuffers(final ServerLevel level) {
        this.parts.dropContents(level);
    }

    @Override
    public @Nullable Level partLevel() {
        return this.level;
    }

    @Override
    public BlockPos partPos() {
        return this.worldPosition;
    }

    @Override
    public void partChanged() {
        this.partsField.changed();
        this.voxels = null;
        /*
         * A part closes its face to wires, and taking it off opens it again; the neighbours hear of it, also when no
         * wire here changed, since a part may reach a neighbour's wire across the face it is on.
         */
        refreshLinks(true);
        if (this.level != null && !this.level.isClientSide()) {
            Neighbours.portsChanged(this.level, this.worldPosition);
        }
        if (this.level != null && !this.level.isClientSide()) {
            PartStates.show(this.level, this.worldPosition, this.parts);
        }
    }

    @Override
    public void partLooksChanged() {
        this.partsField.changed();
    }

    /* The wires and their junction box: only a part against a face may share their room. */
    @Override
    public List<PartBox> middle() {
        final List<PartBox> out = new ArrayList<>();
        for (final BundleShape.Piece piece : shape().pieces()) {
            if (piece.kind() == BundleShape.Kind.JACKET || piece.kind() == BundleShape.Kind.HOUSING) {
                final BundleShape.Box box = piece.box();
                final int x0 = clampPixel(Math.floor(box.minX()));
                final int y0 = clampPixel(Math.floor(box.minY()));
                final int z0 = clampPixel(Math.floor(box.minZ()));
                final int x1 = clampPixel(Math.ceil(box.maxX()));
                final int y1 = clampPixel(Math.ceil(box.maxY()));
                final int z1 = clampPixel(Math.ceil(box.maxZ()));
                if (x0 < x1 && y0 < y1 && z0 < z1) {
                    out.add(new PartBox(x0, y0, z0, x1, y1, z1));
                }
            }
        }
        return out;
    }


    // Shape, aim and drops

    /** How the wires lie, worked out from what the block holds. */
    public BundleShape shape() {
        if (this.shape == null) {
            this.shape = drawing().shape();
        }
        return this.shape;
    }

    /** The wires as the block's model draws them, each with its faces. */
    public CableDrawing drawing() {
        final List<Wire> wires = this.bundle.wires();
        final List<Integer> linked = new ArrayList<>(wires.size());
        for (final Wire wire : wires) {
            linked.add(this.links[wire.slot().id()]);
        }
        final List<BundleShape.Spot> drawn = new ArrayList<>();
        for (int face = 0; face < Direction.values().length; face++) {
            if ((this.spotFaces & 1 << face) != 0) {
                drawn.add(BundleShape.Spot.of(face, this.spots[face * 3], this.spots[face * 3 + 1],
                        this.spots[face * 3 + 2]));
            }
        }
        return new CableDrawing(wires, linked, drawn);
    }

    /** The block's shape: its wires, its junction box and its parts. */
    public VoxelShape voxelShape() {
        if (this.voxels == null) {
            VoxelShape wires = Shapes.empty();
            for (final BundleShape.Piece piece : shape().pieces()) {
                if (piece.kind() == BundleShape.Kind.JACKET || piece.kind() == BundleShape.Kind.HOUSING) {
                    wires = Shapes.or(wires, voxel(piece.box()));
                }
            }
            final VoxelShape made = Shapes.or(wires, this.parts.shape());
            final VoxelShape held = Shapes.or(wires, this.parts.solidShape());
            /*
             * A block just placed on a player's game has no wires until the server's word about them arrives, a tick
             * later: until then it outlines a wire's core, as a block with no entity yet does, never a whole block.
             */
            this.voxels = made.isEmpty() ? CableBlock.CORE : made.optimize();
            this.solid = held.isEmpty() ? CableBlock.CORE : held.optimize();
        }
        return this.voxels;
    }

    /** The block's shape without what has no collision, the small blocks on it. */
    public VoxelShape collisionShape() {
        voxelShape();
        return this.solid == null ? CableBlock.CORE : this.solid;
    }

    /**
     * What a ray from {@code start} to {@code end} picks in the block: the part or the wire it meets first. In a
     * junction box, a ray that meets the housing between the wires picks the wire nearest where it met it.
     */
    public Aim aim(final Vec3 start, final Vec3 end) {
        final BlockPos pos = this.worldPosition;
        double best = Double.MAX_VALUE;
        Aim picked = Aim.NOTHING;
        final SpaceParts.Hit part = this.parts.aim(pos, start, end);
        if (part != null) {
            best = part.distance();
            final Microblock block = this.parts.microblock(part.slot());
            picked = block != null ? new Aim(null, null, part.outline(), part.slot())
                    : new Aim(Direction.from3DDataValue(SpaceSlots.faceOf(part.slot())), null, part.outline());
        }
        final BundleShape bundleShape = shape();
        final List<Wire> wires = this.bundle.wires();
        for (int i = 0; i < wires.size(); i++) {
            final VoxelShape reach = reachShape(bundleShape, i);
            final BlockHitResult hit = reach.clip(start, end, pos);
            if (hit != null && start.distanceToSqr(hit.getLocation()) < best) {
                best = start.distanceToSqr(hit.getLocation());
                picked = new Aim(null, wires.get(i), reach);
            }
        }
        if (bundleShape.junction()) {
            final Aim housing = aimAtHousing(bundleShape, wires, start, end, best);
            if (housing != null) {
                picked = housing;
            }
        }
        return picked;
    }

    /** What breaking the whole block gives back: every wire's cable and every part. */
    public List<ItemStack> drops() {
        final List<ItemStack> out = new ArrayList<>();
        for (final Wire wire : this.bundle.wires()) {
            out.add(wire.type().stack());
        }
        out.addAll(this.parts.drops());
        return out;
    }

    // The grids

    @Override
    @ApiStatus.Internal
    public void onChunkUnloaded() {
        if (this.level instanceof ServerLevel server) {
            this.parts.unloaded(server);
        }
        super.onChunkUnloaded();
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (this.level instanceof ServerLevel server) {
            CoreCables.checkLanes();
            this.inGrids = true;
            for (final Wire wire : this.bundle.wires()) {
                enter(server, wire);
            }
            // A cable read from an older save, whose state does not show its parts, is set right on its first tick, and
            // so is one a structure set down, which has its wires but not yet the faces they cross.
            if (this.linksUnknown || !PartStates.showing(server, this.worldPosition, this.parts)) {
                server.scheduleTick(this.worldPosition, getBlockState().getBlock(), 1);
            }
        }
    }

    /**
     * Works out the faces its wires cross when it was read without them, on the server: a cable a structure set down,
     * saved with its wires and parts only, joins its neighbours on its first tick.
     */
    public void settleLinks() {
        // Faces it gained are told to its neighbours, as any other change of its faces is.
        if (this.linksUnknown) {
            this.linksUnknown = false;
            if (refreshLinks(true) && this.level != null) {
                Neighbours.portsChanged(this.level, this.worldPosition);
            }
        }
    }

    /** Takes every wire out of its grid, as the block goes, and forgets how worn each was. */
    public void leaveGrids(final ServerLevel server) {
        CoreGrids.leavingTogether(server, () -> {
            for (final Wire wire : this.bundle.wires()) {
                leave(server, wire);
                LineWear.forget(server, this.worldPosition, wire.type());
            }
        });
        this.inGrids = false;
    }

    /*
     * Moved with a moving structure: its wires leave their grids where the cable stood, so nothing flows any more
     * through the place it left; they join them again where it is as it loads there.
     */
    @Override
    public void moved(final BlockPos was, final BlockMove move) {
        super.moved(was, move);
        if (move.from() instanceof ServerLevel left) {
            for (final Wire wire : this.bundle.wires()) {
                CoreGrids.remove(left, wire.type().grid(),
                        GridPlace.wire(was.asLong(), Wire.of(wire.type()).slot().id()));
            }
        }
    }

    /* The parts changed on the client: the render mesh and the collision and selection shape follow them. */
    @Override
    protected void afterClientUpdate() {
        this.shape = null;
        this.voxels = null;
        requestModelDataUpdate();
        if (this.level != null) {
            final BlockState state = getBlockState();
            this.level.sendBlockUpdated(this.worldPosition, state, state, Block.UPDATE_CLIENTS);
        }
    }

    /*
     * The cable's model draws its wires, their plugs and its parts from this, into the world's mesh. Which plug each
     * wire ends in is chosen by the model, from the world it is drawn in (CablePlugs).
     */
    @Override
    public ModelData getModelData() {
        final List<PlacedModel> parts = this.parts.layout().models();
        final List<Wire> wires = this.bundle.wires();
        final List<CablePlugs.Socket> sockets = new ArrayList<>();
        for (final BundleShape.Plug plug : shape().plugs()) {
            sockets.add(socket(wires.get(plug.strand()).type(), plug));
        }
        final List<WireFlow> shown = new ArrayList<>(wires.size());
        boolean windows = false;
        for (final Wire wire : wires) {
            shown.add(flow(wire.slot()));
            windows |= wire.type().window().isPresent();
        }
        return ModelData.builder()
                .with(ModelLayout.PROPERTY, parts.isEmpty() ? ModelLayout.EMPTY : new ModelLayout(parts))
                .with(MicroblockLayout.PROPERTY, MicroblockLayout.of(this.parts.microblocks()))
                .with(SmallBlockLayout.PROPERTY, SmallBlockLayout.of(this.parts))
                .with(CablePlugs.PROPERTY, sockets.isEmpty() ? CablePlugs.NONE : new CablePlugs(sockets))
                .with(CableDrawing.PROPERTY, drawing())
                .with(CableFlowView.PROPERTY, windows ? new CableFlowView(shown) : CableFlowView.NONE)
                .build();
    }

    /* Puts {@code wire} in its grid, joined to what it crosses to, and gives it back its saved network. */
    private void enter(final ServerLevel server, final Wire wire) {
        final GridPlace place = place(wire.type());
        final List<GridPlace> neighbours = new ArrayList<>();
        final int crossed = links(wire.slot());
        for (final Direction face : Direction.values()) {
            if ((crossed & 1 << face.get3DDataValue()) != 0) {
                final long next = this.worldPosition.relative(face).asLong();
                neighbours.add(GridPlace.wire(next, wire.slot().id()));
                neighbours.add(GridPlace.whole(next));
            }
        }
        CoreGrids.place(server, wire.type().grid(), place, wire.member(), neighbours);
        final NetworkUuid saved = this.savedNetworks.get(wire.slot());
        if (saved != null && wire.type().grid().carriesNetwork()) {
            CoreGrids.assignNetwork(server, CoreGrids.places(server).number(place), saved);
        }
    }

    private void leave(final ServerLevel server, final Wire wire) {
        CoreGrids.remove(server, wire.type().grid(), place(wire.type()));
    }

    /* The number the wire of {@code type} is known by in the data grid, on the server, for a data wire held here. */
    private OptionalLong dataNumber(final CableType type) {
        if (!(this.level instanceof ServerLevel server) || !type.grid().carriesNetwork() || !holds(type)) {
            return OptionalLong.empty();
        }
        return CoreGrids.places(server).find(place(type));
    }

    /*
     * Works out which faces each wire crosses, on the server. A neighbour that is not loaded keeps the face as it was.
     * When the block's own parts changed, a wire whose faces changed goes back in its grid joined to what it crosses
     * to now; a neighbour that changed puts itself in or takes itself out of the grids on its own.
     */
    private boolean refreshLinks(final boolean ownParts) {
        if (!(this.level instanceof ServerLevel server)) {
            return false;
        }
        boolean changed = false;
        boolean shapedFacesMoved = false;
        final Set<GridKind> plugsChanged = new HashSet<>();
        for (final Wire wire : this.bundle.wires()) {
            final int lane = wire.slot().id();
            final int before = this.links[lane];
            final int now = linksOf(server, wire, before);
            if (now != before) {
                this.links[lane] = now;
                changed = true;
                plugsChanged.add(wire.type().grid());
                // A wire that keeps a shape joins a neighbour only while both have room, so its faces can change
                // with that neighbour still standing: nobody else puts it back in its grid then.
                final boolean facesMoved = (now & FACE_BITS) != (before & FACE_BITS);
                final boolean shaped = keepsShape(wire.type());
                if (facesMoved && this.inGrids && (ownParts || shaped)) {
                    leave(server, wire);
                    enter(server, wire);
                }
                shapedFacesMoved |= facesMoved && shaped;
            }
        }
        // The cables beside it look again, or one would stay half joined: it gave up a face this block now takes.
        if (shapedFacesMoved) {
            Neighbours.portsChanged(server, this.worldPosition);
        }
        // The blocks a wire plugs into are not in its grid: the work that shares what the grid carries hears of them.
        for (final GridKind kind : plugsChanged) {
            CoreGrids.tapsChanged(server, kind);
        }
        changed |= refreshSpots(server);
        if (changed) {
            this.shape = null;
            this.voxels = null;
            this.linksField.changed();
        }
        return changed;
    }

    private int linksOf(final ServerLevel server, final Wire wire, final int before) {
        int linked = 0;
        for (final Direction face : Direction.values()) {
            final int bit = 1 << face.get3DDataValue();
            final BlockPos next = this.worldPosition.relative(face);
            if (this.parts.cutsLink(face) || this.ends.get(wire.slot(), face).mode() == EndMode.OFF) {
                continue;
            }
            if (!server.isLoaded(next)) {
                linked |= before & (bit | bit << PLUG_SHIFT | bit << MEET_SHIFT);
                continue;
            }
            // The block is read first: asking a place that holds no cable for its block entity costs a lookup for none.
            final BlockState state = server.getBlockState(next);
            if (state.getBlock() instanceof CableBlock) {
                if (server.getBlockEntity(next) instanceof CableBlockEntity other) {
                    final Wire there = other.bundle.of(wire.type());
                    if (there != null && wire.joins(there) && !other.parts.cutsLink(face.getOpposite())
                            && other.ends.get(there.slot(), face.getOpposite()).mode() != EndMode.OFF
                            && other.roomFor(wire.type(), face.getOpposite())) {
                        linked |= bit;
                    } else if (meets(other.parts.get(face.getOpposite()), wire.type())) {
                        linked |= bit << MEET_SHIFT;
                    }
                }
                continue;
            }
            if (state.getBlock() instanceof IFaceConnector device
                    && device.accepts(state, face.getOpposite(), wire.type().line())) {
                // A formed structure takes a wire where its port is drawn, never through the face beside it.
                final boolean port = MultiblockPorts.meets(server, next, face.getOpposite(),
                        (before & bit << PLUG_SHIFT) != 0);
                if (port || (this.kept[wire.slot().id()] & bit) != 0) {
                    linked |= bit | bit << PLUG_SHIFT;
                }
            } else if (wire.type().grid().policy().plugsInto(server, next, face.getOpposite())) {
                // A wire plugs into any block that takes what its grid carries: an energy wire into a block that
                // offers the game's energy on that face, a pipe into one that holds fluids.
                linked |= bit | bit << PLUG_SHIFT;
            }
        }
        // What was kept lasts no longer than the plug it kept.
        this.kept[wire.slot().id()] &= linked >> PLUG_SHIFT;
        return shaped(wire.type(), linked, before);
    }

    /*
     * Works out where the port is drawn on each face a wire plugs into a structure's port on, as the structure's
     * model says; true when that changed. The wire's arm and plug end there, on the port, not beside it.
     */
    private boolean refreshSpots(final ServerLevel server) {
        int plugged = 0;
        for (final Wire wire : this.bundle.wires()) {
            plugged |= plugs(wire.slot());
        }
        int faces = 0;
        final int[] now = new int[this.spots.length];
        for (final Direction face : Direction.values()) {
            final int bit = 1 << face.get3DDataValue();
            if ((plugged & bit) == 0) {
                continue;
            }
            final Optional<FormedPort.Spot> spot = portSpot(server, this.worldPosition.relative(face),
                    face.getOpposite());
            if (spot.isPresent()) {
                faces |= bit;
                final int at = face.get3DDataValue() * 3;
                now[at] = pixelsFromMiddle(spot.get().x());
                now[at + 1] = pixelsFromMiddle(spot.get().y());
                now[at + 2] = pixelsFromMiddle(spot.get().z());
            }
        }
        if (faces == this.spotFaces && Arrays.equals(now, this.spots)) {
            return false;
        }
        this.spotFaces = faces;
        System.arraycopy(now, 0, this.spots, 0, now.length);
        return true;
    }

    /* Where the port of a structure at {@code part} is drawn on its face {@code side}, as its terminal says. */
    private static Optional<FormedPort.Spot> portSpot(final ServerLevel server, final BlockPos part,
                                                      final Direction side) {
        if (!(server.getBlockEntity(part) instanceof MultiblockPartBlockEntity entry)) {
            return Optional.empty();
        }
        final BlockPos terminal = entry.terminalPos();
        return terminal != null && server.isLoaded(terminal)
                && server.getBlockEntity(terminal) instanceof IMultiblockPortHost host
                ? host.portSpot(part, side) : Optional.empty();
    }

    /* A point of a block, from 0 to 1, as whole pixels from the block's middle. */
    private static int pixelsFromMiddle(final double at) {
        return (int) Math.round((at - 0.5) / PIXEL);
    }

    /* Whether the wire of {@code type} here could join one more cable on {@code face} and keep its shape. */
    private boolean roomFor(final CableType type, final Direction face) {
        final Wire mine = this.bundle.of(type);
        if (mine == null) {
            return false;
        }
        final int joined = this.links[mine.slot().id()] & FACE_BITS;
        final int bit = 1 << face.get3DDataValue();
        return (joined & bit) != 0 || WireShape.allows(type.runsStraight(), type.mostJoins(), joined | bit);
    }

    /* Whether a wire of {@code type} keeps a shape: it runs straight, or it joins at most so many faces. */
    private static boolean keepsShape(final CableType type) {
        return type.runsStraight() || type.mostJoins() > 0;
    }

    /* The faces a wire that keeps a shape joins, out of those it could; its plugs follow the faces it keeps. */
    private static int shaped(final CableType type, final int linked, final int before) {
        if (!keepsShape(type)) {
            return linked;
        }
        final int faces = WireShape.select(type.runsStraight(), type.mostJoins(), linked & FACE_BITS,
                before & FACE_BITS);
        return faces | (linked & (faces << PLUG_SHIFT)) | (linked & (FACE_BITS << MEET_SHIFT));
    }

    /* Whether {@code part}, on the block beyond a face, draws a wire of {@code type} up to it without joining it. */
    private static boolean meets(@Nullable final IFacePart part, final CableType type) {
        return part != null && part.meetsWire(type);
    }

    private void endsChanged() {
        this.endsField.changed();
    }

    private void bundleChanged() {
        this.wiresField.changed();
        this.shape = null;
        this.voxels = null;
    }

    /* The wires changed: the neighbours see what this block now takes on its faces. */
    private void afterWiresChanged() {
        this.linksField.changed();
        setChanged();
        if (this.level != null && !this.level.isClientSide()) {
            Neighbours.portsChanged(this.level, this.worldPosition);
        }
    }

    /* The housing the ray meets before anything else picks the wire nearest the point it meets it at. */
    private @Nullable Aim aimAtHousing(final BundleShape bundleShape, final List<Wire> wires, final Vec3 start,
                                       final Vec3 end, final double best) {
        for (final BundleShape.Piece piece : bundleShape.pieces()) {
            if (piece.kind() != BundleShape.Kind.HOUSING) {
                continue;
            }
            final BlockHitResult hit = voxel(piece.box()).clip(start, end, this.worldPosition);
            if (hit == null || start.distanceToSqr(hit.getLocation()) >= best) {
                return null;
            }
            final Vec3 local = hit.getLocation().subtract(Vec3.atLowerCornerOf(this.worldPosition)).scale(16.0);
            int nearest = -1;
            double nearestDistance = Double.MAX_VALUE;
            for (int i = 0; i < wires.size(); i++) {
                for (final BundleShape.Box box : bundleShape.reach(i)) {
                    final double distance = box.distanceTo(local.x, local.y, local.z);
                    if (distance < nearestDistance) {
                        nearestDistance = distance;
                        nearest = i;
                    }
                }
            }
            return nearest < 0 ? null : new Aim(null, wires.get(nearest), reachShape(bundleShape, nearest));
        }
        return null;
    }

    private static VoxelShape reachShape(final BundleShape bundleShape, final int strand) {
        VoxelShape made = Shapes.empty();
        for (final BundleShape.Box box : bundleShape.reach(strand)) {
            made = Shapes.or(made, voxel(box));
        }
        return made;
    }

    private static int clampPixel(final double pixels) {
        return (int) Math.max(0, Math.min(PartBox.SIDE, pixels));
    }

    private static VoxelShape voxel(final BundleShape.Box box) {
        return Shapes.box(box.minX() * PIXEL, box.minY() * PIXEL, box.minZ() * PIXEL,
                box.maxX() * PIXEL, box.maxY() * PIXEL, box.maxZ() * PIXEL);
    }

    /* Where a wire's plug goes: turned to its face and moved to where the wire crosses it. */
    private static CablePlugs.Socket socket(final CableType type, final BundleShape.Plug plug) {
        final int axis = BundleShape.axis(plug.face());
        final float[] offset = new float[3];
        final int across = axis == 0 ? 2 : 0;
        final int up = axis == 1 ? 2 : 1;
        offset[across] = (float) plug.across();
        offset[up] = (float) plug.up();
        return new CablePlugs.Socket(type, Direction.from3DDataValue(plug.face()), offset[0], offset[1], offset[2]);
    }

    /**
     * What a player aims at in a cable block: a device on a face, a microblock, a wire, or nothing in it; and the
     * outline that shows it.
     *
     * @param part    the face whose device is aimed at, or null
     * @param wire    the wire aimed at, or null
     * @param outline the outline to draw, within the block
     * @param micro   the place of the microblock aimed at, or {@link #NO_MICROBLOCK}
     */
    public record Aim(@Nullable Direction part, @Nullable Wire wire, VoxelShape outline, int micro) {

        /** The mark of no microblock aimed at. */
        public static final int NO_MICROBLOCK = -1;
        /** Nothing in the block. */
        public static final Aim NOTHING = new Aim(null, null, Shapes.empty());

        /** A device or a wire aimed at, no microblock. */
        public Aim(@Nullable final Direction part, @Nullable final Wire wire, final VoxelShape outline) {
            this(part, wire, outline, NO_MICROBLOCK);
        }

        /** Whether it picks nothing. */
        public boolean isNothing() {
            return this.part == null && this.wire == null && this.micro == NO_MICROBLOCK;
        }

        /** Whether it picks a microblock. */
        public boolean microblock() {
            return this.micro != NO_MICROBLOCK;
        }
    }

    /** What each lane's wire carries, sent to the players who see the block and never saved. */
    private final class FlowsPart implements IFieldPart {

        @Override
        public void save(final CompoundTag tag, final HolderLookup.Provider registries) {
            // Worked out again by the lines as soon as the block loads.
        }

        @Override
        public void load(final CompoundTag tag, final HolderLookup.Provider registries) {
            // Nothing is saved.
        }

        @Override
        public void writeClient(final CompoundTag tag, final HolderLookup.Provider registries) {
            final ListTag list = new ListTag();
            for (final Lane lane : Lane.values()) {
                final WireFlow flow = flow(lane);
                if (!flow.isEmpty()) {
                    final CompoundTag one = flow.write();
                    one.putString(LANE, lane.serializedName());
                    list.add(one);
                }
            }
            tag.put(FLOWS, list);
        }

        @Override
        public void readClient(final CompoundTag tag, final HolderLookup.Provider registries) {
            Arrays.fill(CableBlockEntity.this.flows, null);
            for (final Tag element : tag.getList(FLOWS, Tag.TAG_COMPOUND)) {
                final CompoundTag one = (CompoundTag) element;
                final Lane lane = Lane.byName(one.getString(LANE));
                if (lane != null) {
                    CableBlockEntity.this.flows[lane.id()] = WireFlow.read(one);
                }
            }
        }
    }

    /** Each lane's faces, kept in the save and sent to the players who see the block. */
    private final class LinksPart implements IFieldPart {

        @Override
        public void save(final CompoundTag tag, final HolderLookup.Provider registries) {
            // Faces not worked out yet stay so through a save: a structure's cable saved before its first tick.
            if (!CableBlockEntity.this.linksUnknown) {
                tag.putIntArray(LINKS, CableBlockEntity.this.links.clone());
                tag.putIntArray(KEPT, CableBlockEntity.this.kept.clone());
                writeSpots(tag);
            }
            final ListTag networks = new ListTag();
            if (CableBlockEntity.this.level instanceof ServerLevel server) {
                for (final Wire wire : CableBlockEntity.this.bundle.wires()) {
                    // What the wire is joined into is kept, reached or not: reaching is worked out again on load.
                    final OptionalLong number = dataNumber(wire.type());
                    final Optional<NetworkUuid> joined = number.isEmpty() ? Optional.empty()
                            : CoreGrids.joinedNetwork(server, number.getAsLong());
                    joined.ifPresent(network -> {
                        final CompoundTag entry = new CompoundTag();
                        entry.putString(LANE, wire.slot().serializedName());
                        entry.putString(NETWORK, network.asString());
                        networks.add(entry);
                    });
                }
            }
            if (!networks.isEmpty()) {
                tag.put(NETWORKS, networks);
            }
        }

        @Override
        public void load(final CompoundTag tag, final HolderLookup.Provider registries) {
            readLinks(tag);
            readKept(tag);
            CableBlockEntity.this.linksUnknown = !tag.contains(LINKS);
            // Read into a world it already stands in (a structure placed where the world is loaded), it heard of the
            // world before it read its wires: the faces are worked out on its first tick all the same.
            if (CableBlockEntity.this.linksUnknown && CableBlockEntity.this.level instanceof ServerLevel server) {
                server.scheduleTick(CableBlockEntity.this.worldPosition,
                        CableBlockEntity.this.getBlockState().getBlock(), 1);
            }
            CableBlockEntity.this.savedNetworks.clear();
            for (final Tag element : tag.getList(NETWORKS, Tag.TAG_COMPOUND)) {
                final CompoundTag entry = (CompoundTag) element;
                final Lane lane = Lane.byName(entry.getString(LANE));
                if (lane != null) {
                    // A damaged id is skipped so the cable keeps its other data; the network is found again on load.
                    NetworkUuid.parse(entry.getString(NETWORK))
                            .ifPresent(network -> CableBlockEntity.this.savedNetworks.put(lane, network));
                }
            }
        }

        @Override
        public void writeClient(final CompoundTag tag, final HolderLookup.Provider registries) {
            tag.putIntArray(LINKS, CableBlockEntity.this.links.clone());
            writeSpots(tag);
        }

        @Override
        public void readClient(final CompoundTag tag, final HolderLookup.Provider registries) {
            readLinks(tag);
        }

        private void readLinks(final CompoundTag tag) {
            final int[] read = tag.getIntArray(LINKS);
            for (int i = 0; i < CableBlockEntity.this.links.length; i++) {
                CableBlockEntity.this.links[i] = i < read.length ? read[i] : 0;
            }
            // The faces with a spot first, then each face's three numbers; none read means none.
            final int[] spots = tag.getIntArray(SPOTS);
            final int[] into = CableBlockEntity.this.spots;
            CableBlockEntity.this.spotFaces = spots.length == into.length + 1 ? spots[0] : 0;
            for (int i = 0; i < into.length; i++) {
                into[i] = spots.length == into.length + 1 ? spots[i + 1] : 0;
            }
            CableBlockEntity.this.shape = null;
            CableBlockEntity.this.voxels = null;
        }

        /* Every plug of a cable saved before its wires were held to the ports is kept; those on a port need it not. */
        private void readKept(final CompoundTag tag) {
            final boolean before = !tag.contains(KEPT);
            final int[] read = tag.getIntArray(KEPT);
            for (int i = 0; i < CableBlockEntity.this.kept.length; i++) {
                final int old = i < read.length ? read[i] : 0;
                CableBlockEntity.this.kept[i] = before ? CableBlockEntity.this.links[i] >> PLUG_SHIFT & FACE_BITS : old;
            }
        }

        private void writeSpots(final CompoundTag tag) {
            if (CableBlockEntity.this.spotFaces == 0) {
                return;
            }
            final int[] out = new int[CableBlockEntity.this.spots.length + 1];
            out[0] = CableBlockEntity.this.spotFaces;
            System.arraycopy(CableBlockEntity.this.spots, 0, out, 1, CableBlockEntity.this.spots.length);
            tag.putIntArray(SPOTS, out);
        }
    }
}
