/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.guide;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.ExaBoards;
import dev.jstech.computers.ExaGraphics;
import dev.jstech.computers.ExaModules;
import dev.jstech.computers.ExaProcessors;
import dev.jstech.computers.HardwareItems;
import dev.jstech.computers.client.AbstractComputerScreen;
import dev.jstech.computers.client.FirmwareScreen;
import dev.jstech.computers.client.firmware.SetupPage;
import dev.jstech.computers.client.firmware.StartupSecurityFace;
import dev.jstech.computers.gui.MonitorGlass;
import dev.jstech.computers.hardware.CpuSpec;
import dev.jstech.computers.hardware.DiskSize;
import dev.jstech.computers.hardware.DiskSpec;
import dev.jstech.computers.hardware.GpuSpec;
import dev.jstech.computers.hardware.Overclock;
import dev.jstech.computers.hardware.StorageTier;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.menu.MonitorSessionMenu;
import dev.jstech.computers.operation.payload.FirmwareStatePayload;
import dev.jstech.computers.os.FirmwareHouse;
import dev.jstech.computers.os.FirmwareKind;
import dev.jstech.computers.os.InstallMode;
import dev.jstech.computers.os.media.MediaDriveType;
import dev.jstech.computers.registry.HardwareRegistry;
import dev.jstech.core.api.client.IGuideBlockRenderer;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.EraCodecs;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import dev.jstech.core.text.Text;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import org.lwjgl.glfw.GLFW;

/**
 * The firmware's setup as a manual pictures it: the very screen a computer shows, in the face its board's age gives it,
 * built for an example machine of that age and drawn small in the room the page keeps. So the picture reads in the
 * reader's language and never falls behind the screen it shows.
 *
 * <p>An entry names the age in its data, {@code {"look": "vintage"}} to {@code "exa"}, and may name the page the setup
 * is on, {@code {"look": "exa", "page": "tuning"}}; without one it is the page the setup opens on. The names of the
 * three kinds of firmware ({@code "cli_bios"}, {@code "blue_bios"}, {@code "uefi"}) stand for the first age of each. A
 * maker's own firmware is named instead of an age, {@code {"house": "openboot"}} say.
 */
public final class FirmwarePictures implements IGuideBlockRenderer {

    /* The setups built so far, one a look and page. */
    private final FacePictures<AbstractComputerScreen<?>> pictures = new FacePictures<>();

    /** The kind of drawing a manual names to picture a firmware. */
    public static final ResourceLocation KIND = ResourceLocation.fromNamespaceAndPath("jsc", "firmware");

    private static final Map<String, Era> BY_KIND = Map.of("cli_bios", HardwareEra.VINTAGE, "blue_bios",
            HardwareEra.LEGACY, "uefi", HardwareEra.STANDARD);
    /* What an example's processor is cooled by, in watts. */
    private static final int COOLED = 250;

    @Override
    public void draw(final GuiGraphics graphics, final Font font, final int x, final int y, final int width,
                     final int height, final CompoundTag data, final int mouseX, final int mouseY) {
        final String look = data.getString("look");
        final String page = data.getString("page");
        final FirmwareHouse house = HouseFirmwareExamples.named(data.getString("house"));
        final AbstractComputerScreen<?> screen = house == null
                ? this.pictures.kept(look + "/" + page, () -> build(eraOf(look), page))
                : this.pictures.kept("house/" + house.id(), () -> build(house));
        if (screen != null) {
            FacePictures.drawScreen(graphics, x, y, width, height, FacePictures.zoomOf(data), screen);
        }
    }

    /** The firmware's description of the example machine of an era, which the pictures of its other screens read. */
    static FirmwareStatePayload stateFor(final Era era) {
        final Example example = example(era);
        final CpuSpec cpu = HardwareRegistry.cpu(new ItemStack(example.cpu().get()));
        final GpuSpec gpu = HardwareRegistry.gpu(new ItemStack(example.gpu().get()));
        final int mhz = cpu == null ? 0 : cpu.freqMhz();
        final int watts = cpu == null ? 0 : cpu.tdpWatts();
        final FirmwareStatePayload.Machine machine = new FirmwareStatePayload.Machine(text(example.computer()),
                text(example.cpu()), cpu == null ? 0 : cpu.cores(), mhz, cpu == null ? "" : cpu.isa().name(),
                cpu == null ? 0 : cpu.isa().bits(), "", text(example.board()), example.ramMb(), 2, 4,
                text(example.ram()), text(example.gpu()), 1, 4, era.text(), gpu == null ? 0 : gpu.vramMb());
        final FirmwareStatePayload.Tuning tuning = new FirmwareStatePayload.Tuning(0, 0, true, mhz, watts, -1, false,
                false, Text.EMPTY, COOLED, Overclock.STOCK, EraCodecs.placeOf(era), 0);
        return new FirmwareStatePayload(IHostAddress.NOWHERE, EraCodecs.placeOf(era), machine, 0, -1,
                example.entries(), FirmwareStatePayload.RaidInfo.ABSENT, null,
                new FirmwareStatePayload.Thermal(42, 2, 3, 0), null, tuning);
    }

    private static Era eraOf(final String look) {
        for (final Era era : HardwareEra.SERIES) {
            if (era.path().equals(look)) {
                return era;
            }
        }
        return BY_KIND.getOrDefault(look, HardwareEra.STANDARD);
    }

    /* A maker's own firmware on an example machine of its own, with something typed at it when it is a prompt. */
    private static AbstractComputerScreen<?> build(final FirmwareHouse house) {
        final Minecraft minecraft = Minecraft.getInstance();
        final Era era = HouseFirmwareExamples.eraOf(house);
        StartupSecurityFace.openNextOn(house == FirmwareHouse.QUINCE_CHIP);
        FirmwareScreen.faceWith(FirmwareKind.forEra(era), HouseFirmwareExamples.stateOf(house));
        final MonitorSessionMenu menu = new MonitorSessionMenu(0, minecraft.player.getInventory(),
                IHostAddress.NOWHERE, IHostAddress.NOWHERE, era, MonitorSessionMenu.Phase.FIRMWARE);
        final AbstractComputerScreen<?> face = AbstractComputerScreen.face(() -> {
            final FirmwareScreen screen = new FirmwareScreen(menu, minecraft.player.getInventory(), Component.empty());
            for (final String line : HouseFirmwareExamples.typedAt(house)) {
                line.chars().forEach(letter -> screen.setup().face().typed((char) letter, screen.setup()));
                screen.setup().key(GLFW.GLFW_KEY_ENTER);
            }
            return screen;
        }, MonitorGlass.BESIDE, MonitorGlass.ABOVE_AND_BELOW);
        StartupSecurityFace.openNextOn(false);
        return face;
    }

    /* The setup of an example machine of the age, on that page, as its monitor would show it. */
    private static AbstractComputerScreen<?> build(final Era era, final String page) {
        final Minecraft minecraft = Minecraft.getInstance();
        FirmwareScreen.faceWith(FirmwareKind.forEra(era), stateFor(era));
        final MonitorSessionMenu menu = new MonitorSessionMenu(0, minecraft.player.getInventory(),
                IHostAddress.NOWHERE, IHostAddress.NOWHERE, era, MonitorSessionMenu.Phase.FIRMWARE);
        return AbstractComputerScreen.face(() -> {
            final FirmwareScreen screen = new FirmwareScreen(menu, minecraft.player.getInventory(), Component.empty());
            for (final SetupPage opened : SetupPage.values()) {
                if (opened.name().toLowerCase(Locale.ROOT).equals(page) && screen.pages().contains(opened)) {
                    screen.open(opened);
                }
            }
            return screen;
        }, MonitorGlass.BESIDE, MonitorGlass.ABOVE_AND_BELOW);
    }

    /* The example machine of an age: its parts, and what it starts from. */
    private static Example example(final Era era) {
        final Text stick = MediaDriveType.USB_PORT.driveName();
        if (era.isAtMost(HardwareEra.VINTAGE)) {
            return new Example(ComputingModule.VINTAGE_PERSONAL_COMPUTER, HardwareItems.CPU_INTEGRA_486DX2,
                    HardwareItems.MOTHERBOARD_BABYAT_VINTAGE, HardwareItems.RAM_SIMM_4, 8, HardwareItems.GPU_VGA_256,
                    List.of(disk(0, "MC-DOS", HardwareItems.DISK_TRENCH_200M),
                            medium("MC-DOS", MediaDriveType.FLOPPY_DRIVE.driveName())));
        }
        if (era.isAtMost(HardwareEra.LEGACY)) {
            return new Example(ComputingModule.LEGACY_PERSONAL_COMPUTER, HardwareItems.CPU_INTEGRA_PENTIX_4_540,
                    HardwareItems.MOTHERBOARD_ATX_LEGACY_LGA775, HardwareItems.RAM_DDR_512, 1_024,
                    HardwareItems.GPU_VERTEX_6600_GT, List.of(disk(0, "Frames XP", HardwareItems.DISK_LINK_IDE_40G),
                            disk(1, "Debian", HardwareItems.DISK_LINK_IDE_20G)));
        }
        if (era.isAtMost(HardwareEra.TRANSITION)) {
            return new Example(ComputingModule.TRANSITION_PERSONAL_COMPUTER,
                    HardwareItems.CPU_INTEGRA_CENTRO_2_QUAD_Q6600, HardwareItems.MOTHERBOARD_ATX_TRANSITION_775,
                    HardwareItems.RAM_DDR2_2048, 4_096, HardwareItems.GPU_VERTEX_8800_GT,
                    List.of(disk(0, "Frames 7", drive(StorageTier.HDD, DiskSize.GB_500)),
                            medium("Fedora", MediaDriveType.DVD_DRIVE.driveName())));
        }
        if (era.isAtMost(HardwareEra.STANDARD)) {
            return new Example(ComputingModule.PERSONAL_COMPUTER, HardwareItems.CPU_INTEGRA_CENTRO_C5_4690K,
                    HardwareItems.MOTHERBOARD_ATX_STANDARD_LGA1150, ComputingModule.RAM_DDR3_8192, 16_384,
                    HardwareItems.GPU_VERTEX_GTX_970, List.of(disk(0, "Frames 10", drive(StorageTier.SSD,
                            DiskSize.TB_1)), disk(1, "Ubuntu", drive(StorageTier.HDD, DiskSize.TB_2)),
                            medium("Frames 10", stick)));
        }
        if (era.isAtMost(HardwareEra.ADVANCED)) {
            return new Example(ComputingModule.ADVANCED_PERSONAL_COMPUTER,
                    HardwareItems.CPU_VELOCION_AWAYKEN_7_9800X3D, HardwareItems.MOTHERBOARD_ATX_ADVANCED_AM5,
                    HardwareItems.RAM_DDR5_16384, 32_768, HardwareItems.GPU_VERTEX_RTX_5090,
                    List.of(disk(0, "Frames 11", drive(StorageTier.NVME, DiskSize.TB_4)),
                            disk(1, "Arch Linux", drive(StorageTier.NVME, DiskSize.TB_2)), medium("Fedora", stick)));
        }
        return new Example(ComputingModule.EXA_PERSONAL_COMPUTER, ExaProcessors.CPU_INTEGRA_CENTRO_ULTRA_C9_9970K,
                ExaBoards.MOTHERBOARD_ATX_EXA_1954, ExaModules.RAM_DDR6_131072, 262_144,
                ExaGraphics.GPU_VERTEX_RTX_11090, List.of(disk(0, "Frames 12", drive(StorageTier.NVME,
                        DiskSize.TB_64)), disk(1, "CachyOS", drive(StorageTier.NVME, DiskSize.TB_8)),
                        medium("Frames 12", stick)));
    }

    private static Supplier<? extends Item> drive(final StorageTier tier, final DiskSize size) {
        return () -> ComputingModule.disk(tier, size);
    }

    /* A disk entry whose size is the label the disk itself would show, as the real firmware screen writes it. */
    private static FirmwareStatePayload.Entry disk(final int slot, final String system,
                                                   final Supplier<? extends Item> device) {
        final DiskSpec spec = HardwareRegistry.disk(device.get());
        final String size = spec == null ? "" : DiskSpec.sizeLabel(spec.capacityMb());
        return new FirmwareStatePayload.Entry(FirmwareStatePayload.KIND_DISK, slot, "", Text.literal(system),
                text(device), size, Text.EMPTY, true, -1);
    }

    private static FirmwareStatePayload.Entry medium(final String system, final Text drive) {
        return new FirmwareStatePayload.Entry(FirmwareStatePayload.KIND_MEDIA, 1L, "", Text.literal(system), drive, "",
                Text.EMPTY, true, InstallMode.GUIDED.id());
    }

    /* A part named as its tooltip names it, in the reader's language. */
    private static Text text(final Supplier<? extends ItemLike> item) {
        return Text.literal(new ItemStack(item.get()).getHoverName().getString());
    }

    /** An example machine: the computer, its parts, its memory in megabytes, and what it starts from. */
    private record Example(Supplier<? extends ItemLike> computer, Supplier<? extends ItemLike> cpu,
                           Supplier<? extends ItemLike> board, Supplier<? extends ItemLike> ram, int ramMb,
                           Supplier<? extends ItemLike> gpu, List<FirmwareStatePayload.Entry> entries) {
    }
}
