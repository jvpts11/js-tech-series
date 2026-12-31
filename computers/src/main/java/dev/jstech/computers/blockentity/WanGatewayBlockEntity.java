/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.block.DataWires;
import dev.jstech.computers.block.OpticalPort;
import dev.jstech.computers.block.WanGatewayBlock;
import dev.jstech.computers.block.WanGatewayStructure;
import dev.jstech.computers.eventlog.EventLevel;
import dev.jstech.computers.hardware.CaseCooling;
import dev.jstech.computers.hardware.ComputerDef;
import dev.jstech.computers.hardware.FormFactor;
import dev.jstech.computers.hardware.WanCardSpec;
import dev.jstech.computers.internet.Addresses;
import dev.jstech.computers.os.HostScope;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.computers.wan.BorderLink;
import dev.jstech.computers.wan.GatewayLinks;
import dev.jstech.computers.wan.PortSettings;
import dev.jstech.core.blockentity.DerivedInt;
import dev.jstech.core.blockentity.IFieldPart;
import dev.jstech.core.blockentity.IntField;
import dev.jstech.core.cable.Wire;
import dev.jstech.core.jstechseries.network.DataLine;
import dev.jstech.core.jstechseries.network.DataLink;
import dev.jstech.core.jstechseries.network.NetworkSystem;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.text.Text;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.uuid.NetworkUuid;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * The WAN Gateway Computer: a computer of a 4 x 2 x 2 cabinet at either end of a long-distance line
 * (computers/docs/design/network.md). It takes hardware like any computer and runs a system; what makes it a gateway is
 * its WAN Interface Cards, one for each of the four ports on its back, the n-th card in its slots taking port n.
 *
 * <p>It is no orchestrator: it reads its network off the cables at its sides as a Personal Computer does, never off a
 * long-distance line, which joins it to the far end and not to the network it stands on.
 */
public class WanGatewayBlockEntity extends AbstractModularCabinetBlockEntity {

    /* Each port's first six switches, as BorderLink sets them, six bits a port. */
    private final IntField ports = fields().integer("Ports", PortSettings.newPorts(WanGatewayStructure.PORTS)).save();
    /*
     * Each port's three switches for orders and overflow, three bits a port, kept apart from the six so a gateway
     * saved before them reads its ports as they were, with these off.
     */
    private final IntField orders = fields().integer("PortOrders", 0).save();
    /* Each port's switch for calling this network's servers, a bit a port, kept apart for the same reason. */
    private final IntField calls = fields().integer("PortCalls", 0).save();
    /* Which ports the network's log last said were up, a bit a port. */
    private final IntField toldUp = fields().integer("PortsToldUp", 0).save();
    /* What the lines do between the places they join, worked out once a tick on the server. */
    private final GatewayLinks links = new GatewayLinks(this);
    /* What each port's line is doing, two bits a port, for the cabinet's line modules and the screen's lamps. */
    private final DerivedInt lines = fields().derived("Lines", this::linesMask).toClient().toMenu();
    /* Whether it is on a network and whether its disks are at work, for its assembly menu. */
    private final DerivedInt assemblyNetworked = fields().derived("AssemblyNetworked",
            () -> networkUuid() != null).toMenu();
    private final DerivedInt assemblyDiskBusy = fields().derived("AssemblyDiskBusy", this::diskBusy).toMenu();
    /* What each port's Interdimensional Communication Interface dials, as typed in BorderLink; empty for nothing. */
    private final String[] iciTargets = new String[WanGatewayStructure.PORTS];

    /** A port with no card in it. */
    public static final int LINE_NONE = 0;
    /* How often, in ticks, a gateway checks that its network was handed its public address. */
    private static final int PUBLIC_CHECK = 20;
    /**
     * A port whose line is up: both gateways run BorderLink with the port on, and both cards take the line laid
     * between them.
     */
    public static final int LINE_UP = 1;
    /** A port whose card has no line: nothing at the far end that answers, a line its card does not take, or off. */
    public static final int LINE_DOWN = 2;
    /** An interdimensional port that links nothing: no address set, or one no link may reach. */
    public static final int LINE_NO_LINK = 3;
    private static final String PRESS = "animation.wan_gateway.press_power";
    private static final int LINE_BITS = 2;
    private static final int LINE_MASK = 3;
    /** The longest address a port's link between dimensions dials. */
    public static final int MOST_ICI_TARGET = 253;
    /* What no address holds: control characters a client could send in its place. */
    private static final Pattern CONTROL = Pattern.compile("\\p{Cntrl}");

    public WanGatewayBlockEntity(final BlockPos pos, final BlockState state) {
        super(ComputingModule.WAN_GATEWAY_BE.get(), pos, state);
        Arrays.fill(iciTargets, "");
        fields().part("IciTargets", IFieldPart.of((tag, registries) -> {
            for (int port = 1; port <= iciTargets.length; port++) {
                if (!iciTargets[port - 1].isEmpty()) {
                    tag.putString("IciTarget" + port, iciTargets[port - 1]);
                }
            }
        }, (tag, registries) -> {
            for (int port = 1; port <= iciTargets.length; port++) {
                iciTargets[port - 1] = tag.getString("IciTarget" + port);
            }
        })).save();
    }

    /** What port {@code port}'s Interdimensional Communication Interface dials, empty for nothing. */
    public String iciTarget(final int port) {
        return port < 1 || port > iciTargets.length ? "" : iciTargets[port - 1];
    }

    /** Sets what port {@code port}'s Interdimensional Communication Interface dials; empty unlinks it. */
    public void setIciTarget(final int port, final String target) {
        if (port >= 1 && port <= iciTargets.length) {
            final String clean = target == null ? "" : CONTROL.matcher(target).replaceAll("").strip();
            iciTargets[port - 1] = clean.length() > MOST_ICI_TARGET ? clean.substring(0, MOST_ICI_TARGET) : clean;
            setChanged();
        }
    }

    /**
     * What a WAN Gateway Computer of {@code era} is: the MTX board of its own era, as the Mainframe it stands beside,
     * in a cabinet that cools as the Mainframe's does.
     */
    public static ComputerDef computer(final Era era) {
        return new ComputerDef(era, Set.of(FormFactor.MTX), HostScope.WAN_GATEWAY_COMPUTER, PARTS,
                CaseCooling.MAINFRAME);
    }

    /**
     * What Quince's WAN Gateway Computer of {@code era} is (computers/docs/design/quince.md): a gateway that takes
     * Quince's logic board for the Mainframe of its era, {@code board}, and no other.
     */
    public static ComputerDef quince(final Era era, final FormFactor board) {
        return new ComputerDef(era, Set.of(board), HostScope.WAN_GATEWAY_COMPUTER, PARTS, CaseCooling.MAINFRAME);
    }

    /**
     * What a maker's own WAN Gateway Computer of {@code era} is (computers/docs/design/network.md): a gateway that
     * takes its house's server board of its era, one of {@code boards}, as Sun's Netra and Pakard's Integrum cx did.
     */
    public static ComputerDef house(final Era era, final Set<FormFactor> boards) {
        return new ComputerDef(era, boards, HostScope.WAN_GATEWAY_COMPUTER, PARTS, CaseCooling.MAINFRAME);
    }

    public static void serverTick(final Level level, final BlockPos pos, final BlockState state,
                                  final WanGatewayBlockEntity be) {
        if (level instanceof ServerLevel serverLevel) {
            be.tickModules(serverLevel);
            be.tickNode(serverLevel);
            be.links.tick(serverLevel);
            // The server hands the network its public IPv4 when its first gateway is up, as an ISP does; once a
            // second, the address is handed already and both share it (computers/docs/design/internet.md).
            if (serverLevel.getGameTime() % PUBLIC_CHECK == 0 && be.networkUuid() != null
                    && Addresses.publicOf(serverLevel.getServer(), be.networkUuid()).isEmpty()) {
                Addresses.handPublic(serverLevel.getServer(), be.networkUuid());
            }
        }
    }

    /** What the gateway's lines do, as the last tick worked out. */
    public GatewayLinks links() {
        return links;
    }

    /** Port {@code port}'s switches, 1 to 4; a BorderLink set up without its Relay part relays nothing. */
    public PortSettings portSettings(final int port) {
        final PortSettings kept = PortSettings.ofPort(ports.get(), orders.get(), calls.get(), port);
        return kept.relay() && !BorderLink.relays(this) ? kept.withRelay(false) : kept;
    }

    /** Sets port {@code port}'s switches. */
    public void setPortSettings(final int port, final PortSettings settings) {
        ports.set(settings.intoFirst(ports.get(), port));
        orders.set(settings.intoLater(orders.get(), port));
        calls.set(settings.intoCalls(calls.get(), port));
    }

    /** Whether the network's log last said that port {@code port}'s line was up. */
    public boolean toldUp(final int port) {
        return (toldUp.get() >> (port - 1) & 1) != 0;
    }

    /** Notes that the network's log said port {@code port}'s line went {@code up}, or down. */
    public void tellUp(final int port, final boolean up) {
        final int bit = 1 << (port - 1);
        toldUp.set(up ? toldUp.get() | bit : toldUp.get() & ~bit);
    }

    /** What the gateway is called on the far side of its lines: the name a player gave it, else its id. */
    public String displayName() {
        return customName().isEmpty() ? machineId() : customName();
    }

    /** Writes {@code message} into the log of the gateway's network, under its name. */
    public void log(final ServerLevel level, final EventLevel what, final Text message) {
        logEvent(level, what, message);
    }

    /* A gateway taken down lets go of its modules and of every line it joined or federated. */
    @Override
    public void onBroken(final ServerLevel level) {
        releaseModules();
        links.leave(level);
        super.onBroken(level);
    }

    /** What port {@code port}'s line is doing, 1 to 4: {@link #LINE_NONE}, {@link #LINE_UP} or {@link #LINE_DOWN}. */
    public int line(final int port) {
        return (lines.getAsInt() >> (LINE_BITS * (port - 1))) & LINE_MASK;
    }

    /** How many of its ports hold a card. */
    public int cardedPorts() {
        int carded = 0;
        for (int port = 1; port <= WanGatewayStructure.PORTS; port++) {
            carded += line(port) == LINE_NONE ? 0 : 1;
        }
        return carded;
    }

    /** How many of its ports have their line up. */
    public int portsUp() {
        int up = 0;
        for (int port = 1; port <= WanGatewayStructure.PORTS; port++) {
            up += line(port) == LINE_UP ? 1 : 0;
        }
        return up;
    }

    /** The WAN Interface Cards in its slots, in slot order, then its modules': the first takes port 1. */
    public List<WanCardSpec> wanCards() {
        final List<WanCardSpec> cards = new ArrayList<>(WanGatewayStructure.PORTS);
        for (int k = 0; k < GPU_SLOTS; k++) {
            addWanCard(cards, getHardware().getStackInSlot(GPU_SLOTS_START + k));
        }
        for (final ItemStack stack : moduleCards()) {
            addWanCard(cards, stack);
        }
        return cards;
    }

    @Override
    public boolean isValidForSlot(final int slot, final ItemStack stack) {
        // A card for each of the four ports: a fifth would have no port to take.
        if (isWanCard(stack) && slot >= GPU_SLOTS_START && slot < GPU_SLOTS_START + GPU_SLOTS
                && wanCardsBesides(slot) >= WanGatewayStructure.PORTS) {
            return false;
        }
        return super.isValidForSlot(slot, stack);
    }

    @Override
    @Nullable
    public TextKey refusal(final int slot, final ItemStack stack) {
        final TextKey why = super.refusal(slot, stack);
        // The card itself fits; what keeps it out is that every port has one already.
        return why == PartRefusals.CARD_BUS && isWanCard(stack) && isValidPcieCard(stack)
                ? PartRefusals.FOUR_WAN_CARDS : why;
    }

    public boolean assemblyNetworked() {
        return assemblyNetworked.isSet();
    }

    public boolean assemblyDiskBusy() {
        return assemblyDiskBusy.isSet();
    }

    @Override
    public boolean computerRunning() {
        return isRunning();
    }

    @Override
    public boolean computerBuildValid() {
        return buildValid();
    }

    @Override
    public int networkLinkState() {
        return networkUuid() != null ? 1 : 0;
    }

    @Override
    public long orchestrationCapacity() {
        return capacity();
    }

    @Override
    public int computerQueues() {
        return 1;
    }

    @Override
    public boolean isMainframeHost() {
        return false;
    }

    @Override
    protected void registerNode(final NetworkSystem system, final NetworkUuid network) {
        // On its network it is a computer with local storage, addressed as a PC is.
        system.registerPersonalComputer(new NetworkSystem.PersonalComputerNode(
                nodeUuid(), network, capacity(), worldPosition.asLong()));
    }

    @Override
    protected void unregisterNode(final NetworkSystem system, final NetworkUuid network) {
        system.unregisterPersonalComputer(network, nodeUuid());
    }

    /* The long-distance line joins the gateway to the far end, never to the network it stands on. */
    @Override
    protected boolean readsNetworkOff(final Wire wire) {
        final DataLink link = DataWires.linkOf(wire);
        return DataWires.isNetwork(wire) && link != null && link.line() != DataLine.LONG_DISTANCE;
    }

    /* An Optical Network Card put in or taken out, or an Exa board, opens or closes the fibre on every block. */
    @Override
    protected void partsChanged(final List<ResourceLocation> before) {
        super.partsChanged(before);
        if (level != null && !level.isClientSide() && getBlockState().getBlock() instanceof WanGatewayBlock block) {
            block.setOptical(level, worldPosition, OpticalPort.opens(currentBuild()));
        }
    }

    @Override
    protected List<BlockPos> cabinetBlocks(final Direction facing) {
        return WanGatewayStructure.allPositions(worldPosition, facing);
    }

    @Override
    protected String pressClip() {
        return PRESS;
    }

    /** A card for a port of the long-distance line only while one of the four has none. */
    @Override
    protected boolean takesModuleCard(final ItemStack stack) {
        return super.takesModuleCard(stack) && (!isWanCard(stack) || wanCardsBesides(-1) < WanGatewayStructure.PORTS);
    }

    /** What its Memory Expansion Modules hold is its own memory: it keeps no index to put it to. */
    @Override
    protected List<ItemStack> moduleMemory() {
        return modules().memory();
    }

    /* Each port's line, two bits a port, as the gateway's links last worked it out. */
    private int linesMask() {
        int mask = 0;
        for (int port = 1; port <= WanGatewayStructure.PORTS; port++) {
            mask |= links.state(port) << (LINE_BITS * (port - 1));
        }
        return mask;
    }

    /* How many WAN Interface Cards the card slots and its modules hold, but for {@code slot}. */
    private int wanCardsBesides(final int slot) {
        int cards = 0;
        for (int i = GPU_SLOTS_START; i < GPU_SLOTS_START + GPU_SLOTS; i++) {
            cards += i != slot && isWanCard(getHardware().getStackInSlot(i)) ? 1 : 0;
        }
        for (final ItemStack stack : moduleCards()) {
            cards += isWanCard(stack) ? 1 : 0;
        }
        return cards;
    }

    /* Puts the card {@code stack} is among {@code cards} when it takes a port, and one is left. */
    private static void addWanCard(final List<WanCardSpec> cards, final ItemStack stack) {
        if (cards.size() < WanGatewayStructure.PORTS && HardwareRegistry.card(stack) instanceof WanCardSpec card) {
            cards.add(card);
        }
    }

    private static boolean isWanCard(final ItemStack stack) {
        return HardwareRegistry.card(stack) instanceof WanCardSpec;
    }
}
