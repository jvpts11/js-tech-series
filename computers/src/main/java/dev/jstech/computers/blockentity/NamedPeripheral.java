/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.blockentity;

import com.mojang.serialization.Codec;
import dev.jstech.computers.PeripheralLinks;
import dev.jstech.core.blockentity.BlockEntityFields;
import dev.jstech.core.blockentity.BoolField;
import dev.jstech.core.blockentity.ValueField;
import dev.jstech.core.jstechseries.peripheral.IPeripheralOwner;
import dev.jstech.core.jstechseries.peripheral.PeripheralCableType;
import dev.jstech.core.jstechseries.peripheral.PeripheralLink;
import dev.jstech.core.text.TextKey;
import dev.jstech.core.util.Loaded;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Function;

/**
 * What every named device on a computer's peripheral cable keeps, as the Redstone Interface does: the link to its
 * computer, the name a program finds it by, whether a name being typed on its screen clashes with another device of
 * the same kind on that computer, and whether the computer disabled it. A device holds one and hands it its
 * endpoint's calls, so a kind of device adds only what it does.
 *
 * <p>The name is unique among the devices of one kind on one computer, whatever the case of its letters; a device
 * with no name answers to the word for its kind.
 */
public final class NamedPeripheral {

    private final BlockEntity self;
    private final TextKey defaultName;
    private final Function<BlockEntity, @Nullable NamedPeripheral> sameKind;
    private final PeripheralLink link;
    /** The name a player gave it; empty until one is given, when it answers to the word for its kind. */
    private final ValueField<String> name;
    /** Whether the name last asked for on its screen is one another device of its kind on its computer has. */
    private final BoolField clash;
    /** Whether its computer disabled it, which leaves it linked and holding its port but unpowered. */
    private final BoolField disabled;
    /** The name being typed on its screen, taken when the screen closes; null while nothing is being typed. */
    private @Nullable String asked;

    /** The longest name a device takes, as a Redstone Interface's. */
    public static final int MAX_NAME = 32;

    /**
     * The peripheral of {@code self}, whose fields are {@code fields}, answering to {@code defaultName} while it has no
     * name of its own; {@code sameKind} gives the peripheral of a block entity of the same kind, or null for any other,
     * which is how a clash of names is looked for.
     */
    public NamedPeripheral(final BlockEntityFields fields, final BlockEntity self, final TextKey defaultName,
                           final Function<BlockEntity, @Nullable NamedPeripheral> sameKind) {
        this.self = self;
        this.defaultName = defaultName;
        this.sameKind = sameKind;
        this.link = new PeripheralLink(fields, PeripheralCableType.COMPUTING, PeripheralLinks.COMPUTING);
        this.name = fields.value("DeviceName", Codec.STRING, "").save().toClient();
        this.clash = fields.flag("NameClash", false).toClient();
        this.disabled = fields.flag("Disabled", false).toClient();
    }

    /**
     * The device of the kind {@code of} picks out, linked to {@code owner}, that answers to {@code name} whatever the
     * case of its letters, or null: how a program finds one of its computer's devices. A disabled one is not found.
     */
    public static <T> @Nullable T linkedTo(final ServerLevel level, final IPeripheralOwner owner, final String name,
                                           final Function<BlockEntity, @Nullable T> of,
                                           final Function<T, NamedPeripheral> peripheralOf) {
        for (final T device : allLinkedTo(level, owner, of)) {
            if (peripheralOf.apply(device).answersTo().equalsIgnoreCase(name)) {
                return device;
            }
        }
        return null;
    }

    /** Every enabled device of the kind {@code of} picks out linked to {@code owner}, in the order it lists them. */
    public static <T> List<T> allLinkedTo(final ServerLevel level, final IPeripheralOwner owner,
                                          final Function<BlockEntity, @Nullable T> of) {
        final List<T> all = new ArrayList<>();
        for (final long endpoint : owner.enabledEndpoints()) {
            final BlockPos at = BlockPos.of(endpoint);
            final BlockEntity there = Loaded.blockEntity(level, at);
            final T device = there == null ? null : of.apply(there);
            if (device != null) {
                all.add(device);
            }
        }
        return all;
    }

    /** Once a tick on the server: keeps its link, and looks whether its computer disabled it. */
    public void tick(final ServerLevel level, final BlockPos pos) {
        link.tick(level, pos);
        final BlockPos owner = link.ownerPos();
        disabled.set(owner != null && Loaded.blockEntity(level, owner) instanceof IPeripheralOwner linkedTo
                && linkedTo.isDisabled(pos.asLong()));
    }

    public PeripheralCableType cableType() {
        return link.cableType();
    }

    public Optional<Long> linkedOwner() {
        return link.linkedOwner();
    }

    public void linked(final long ownerPos) {
        link.linked(ownerPos);
    }

    public void unlinked() {
        link.unlinked();
    }

    /** The computer it hangs from, or null. */
    public @Nullable BlockPos ownerPos() {
        return link.ownerPos();
    }

    /** Whether its computer powers it: whether it is linked to one that has not disabled it. */
    public boolean live() {
        return link.linkedOwner().isPresent() && !disabled.get();
    }

    /** The name a player gave it; empty while it has none. */
    public String name() {
        final String given = name.get();
        return given == null ? "" : given;
    }

    /** The name a program finds it by: the one a player gave it, or the word for its kind while it has none. */
    public String answersTo() {
        final String given = name();
        return given.isEmpty() ? defaultName.text().english() : given;
    }

    /**
     * Gives it {@code wanted} as its name, unless another device of its kind on its computer is already called that,
     * whatever the case of its letters; an empty name gives it back the word for its kind. Whether the name was taken.
     */
    public boolean rename(final String wanted) {
        final String clipped = clip(wanted);
        if (!clipped.isEmpty() && self.getLevel() instanceof ServerLevel server && anotherIsCalled(server, clipped)) {
            return false;
        }
        name.set(clipped);
        return true;
    }

    /**
     * The name being typed on its screen, looked at as it is typed: its screen says at once whether another device of
     * its kind on its computer already answers to it. Nothing is taken until the screen closes.
     */
    public void ask(final ServerLevel level, final String requested) {
        final String clipped = clip(requested);
        asked = clipped;
        clash.set(!clipped.isEmpty() && anotherIsCalled(level, clipped));
    }

    /** Takes the name asked for when its screen closes, unless it clashes; then it keeps the name it had. */
    public void takeAskedName() {
        final String wanted = asked;
        // The flag was worked out as the name was typed; the name is checked again at the moment it is given.
        if (wanted != null && !clash.get()
                && !(!wanted.isEmpty() && self.getLevel() instanceof ServerLevel server
                && anotherIsCalled(server, wanted))) {
            name.set(wanted);
        }
        asked = null;
        clash.set(false);
    }

    /** Whether the name last asked for on its screen is one another device of its kind on its computer has. */
    public boolean nameClashes() {
        return clash.get();
    }

    /** The name its computer goes by, and the description id of the computer's block: what its screen opens with. */
    public Computer computer(final ServerLevel level) {
        final BlockPos owner = link.ownerPos();
        if (owner != null && Loaded.blockEntity(level, owner) instanceof AbstractComputerBlockEntity computer) {
            return new Computer(computer.customName(), computer.getBlockState().getBlock().getDescriptionId());
        }
        return new Computer("", "");
    }

    private static String clip(final String wanted) {
        final String stripped = wanted.strip();
        return stripped.length() > MAX_NAME ? stripped.substring(0, MAX_NAME) : stripped;
    }

    private boolean anotherIsCalled(final ServerLevel level, final String wanted) {
        final BlockPos owner = link.ownerPos();
        if (owner == null || !(Loaded.blockEntity(level, owner) instanceof IPeripheralOwner linkedTo)) {
            return false;
        }
        final String folded = wanted.toLowerCase(Locale.ROOT);
        for (final long endpoint : linkedTo.linkedEndpoints()) {
            if (endpoint == self.getBlockPos().asLong()) {
                continue;
            }
            final BlockEntity there = Loaded.blockEntity(level, BlockPos.of(endpoint));
            final NamedPeripheral other = there == null ? null : sameKind.apply(there);
            if (other != null && other.answersTo().toLowerCase(Locale.ROOT).equals(folded)) {
                return true;
            }
        }
        return false;
    }

    /** A computer as a device's screen names it: its name and its block's description id; both empty without one. */
    public record Computer(String name, String kind) {
    }
}
