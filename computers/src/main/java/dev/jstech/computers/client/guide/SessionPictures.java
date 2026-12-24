/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Computers.
 */
package dev.jstech.computers.client.guide;

import dev.jstech.computers.client.AbstractComputerScreen;
import dev.jstech.computers.client.BootMenuScreen;
import dev.jstech.computers.client.BootSequenceScreen;
import dev.jstech.computers.client.CrashScreen;
import dev.jstech.computers.client.InstallerScreen;
import dev.jstech.computers.client.SystemBootScreen;
import dev.jstech.computers.gui.MonitorGlass;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.menu.MonitorSessionMenu;
import dev.jstech.computers.monitor.SessionOpenings;
import dev.jstech.computers.operation.payload.OpenInstallerPayload;
import dev.jstech.computers.operation.payload.crash.OpenCrashPayload;
import dev.jstech.computers.os.FirmwareKind;
import dev.jstech.computers.os.KernelNames;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.QuincePost;
import dev.jstech.computers.os.SystemProcesses;
import dev.jstech.computers.os.boot.BootLines;
import dev.jstech.computers.os.boot.BootMenu;
import dev.jstech.computers.os.boot.BootTiming;
import dev.jstech.computers.os.boot.DiskChecks;
import dev.jstech.computers.os.crash.CrashCause;
import dev.jstech.computers.os.crash.CrashPage;
import dev.jstech.computers.os.crash.CrashPages;
import dev.jstech.computers.os.crash.CrashStyle;
import dev.jstech.computers.os.install.InstallerFlow;
import dev.jstech.computers.os.install.InstallerPage;
import dev.jstech.computers.os.install.InstallerStyle;
import dev.jstech.computers.os.install.Installers;
import dev.jstech.core.api.client.GuideBlockRenderers;
import dev.jstech.core.api.client.IGuideBlockRenderer;
import dev.jstech.core.jstechseries.tier.Era;
import dev.jstech.core.jstechseries.tier.HardwareEra;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.Nullable;

/**
 * The screens a computer shows between its firmware and its desktop, as a manual pictures them: the power-on self
 * test, the boot menu or a system's own loader, a system coming up with its log, a system crashing, and a page of a
 * system's installer. Each is the very screen, built offscreen for an example machine ({@link PictureMachine}) whose
 * log, menu and installer the same code writes as a real machine's, so a picture never falls behind its screen.
 *
 * <p>An entry names the system in its data, {@code {"system": "jsc:openbsd"}}, and may add {@code "era"} (the machine's,
 * the system's own era by default), {@code "beside"} (systems installed with it, for a menu that chooses between them),
 * {@code "name"} (the machine's name), {@code "at"} (how far through a screen that moves, in percent), {@code "cause"}
 * (a crash's: {@code memory}, {@code hardware}, {@code init_killed}, {@code thermal_trip}, {@code power_supply} or
 * {@code unstable_power}), {@code "page"} (an installer's: {@code welcome}, {@code disk}, {@code name},
 * {@code components}, {@code copy} and the others its pages are called), and {@code "zoom"} and {@code "zoom_y"} (how
 * many times larger the left of the glass is shown, for lines too small to read at a page's size, and how far down).
 */
public final class SessionPictures implements IGuideBlockRenderer {

    private final FacePictures<AbstractComputerScreen<?>> pictures = new FacePictures<>();
    private final String kind;
    private final Function<CompoundTag, AbstractComputerScreen<?>> build;

    /** The kinds of drawing a manual names, one a screen. */
    public static final ResourceLocation POST = ResourceLocation.fromNamespaceAndPath("jsc", "post");
    public static final ResourceLocation BOOT_LOADER = ResourceLocation.fromNamespaceAndPath("jsc", "boot_loader");
    public static final ResourceLocation BOOT = ResourceLocation.fromNamespaceAndPath("jsc", "boot");
    public static final ResourceLocation CRASH = ResourceLocation.fromNamespaceAndPath("jsc", "crash");
    public static final ResourceLocation INSTALLER = ResourceLocation.fromNamespaceAndPath("jsc", "installer");
    /* How long a boot menu counts down, shown at its start. */
    private static final int COUNTDOWN = 100;
    /* How long an installer's copy takes, which its progress is a share of. */
    private static final int COPY_TICKS = 600;
    /* The machine's name when the entry gives none. */
    private static final String MACHINE_NAME = "computer";
    private static final int ALL = 100;
    /* How long the crashed program had run, and its process number, in a crash's picture. */
    private static final long UPTIME_TICKS = 20L * 60 * 25;
    private static final int PROGRAM_PID = 812;
    private static final int KILL_SIGNAL = 9;

    private SessionPictures(final String kind, final Function<CompoundTag, AbstractComputerScreen<?>> build) {
        this.kind = kind;
        this.build = build;
    }

    /** Registers each kind of drawing with the manuals, once, from the client's setup. */
    public static void register() {
        GuideBlockRenderers.register(POST, new SessionPictures("post", SessionPictures::post));
        GuideBlockRenderers.register(BOOT_LOADER, new SessionPictures("boot_loader", SessionPictures::bootLoader));
        GuideBlockRenderers.register(BOOT, new SessionPictures("boot", SessionPictures::boot));
        GuideBlockRenderers.register(CRASH, new SessionPictures("crash", SessionPictures::crash));
        GuideBlockRenderers.register(INSTALLER, new SessionPictures("installer", SessionPictures::installer));
    }

    @Override
    public void draw(final GuiGraphics graphics, final Font font, final int x, final int y, final int width,
                     final int height, final CompoundTag data, final int mouseX, final int mouseY) {
        final AbstractComputerScreen<?> screen = this.pictures.kept(this.kind + data, () -> this.build.apply(data));
        if (screen != null) {
            FacePictures.drawScreen(graphics, x, y, width, height, FacePictures.zoomOf(data), screen);
        }
    }

    /* The power-on self test of a machine of the era named, at the moment named. */
    @Nullable
    private static AbstractComputerScreen<?> post(final CompoundTag data) {
        final Era era = eraOf(data, HardwareEra.STANDARD);
        final int total = BootTiming.postTicks(2, 2, era);
        BootSequenceScreen.faceWith(FirmwareKind.forEra(era), MACHINE_NAME, remaining(data, total), false, "",
                QuincePost.NONE, "", FirmwarePictures.stateFor(era));
        return face(era, MonitorSessionMenu.Phase.POST,
                (menu, inventory) -> new BootSequenceScreen(menu, inventory, Component.empty()));
    }

    /* The boot menu the machine's firmware or its system's loader shows, choosing between what its disks hold. */
    @Nullable
    private static AbstractComputerScreen<?> bootLoader(final CompoundTag data) {
        final PictureMachine machine = machineOf(data, true);
        if (machine == null) {
            return null;
        }
        final BootMenu menu = BootLines.menuFor(machine, COUNTDOWN);
        if (menu.entries().isEmpty()) {
            return null;
        }
        BootMenuScreen.faceWith(menu, remaining(data, COUNTDOWN));
        return face(machine.installedEra(), MonitorSessionMenu.Phase.BOOT_MENU,
                (session, inventory) -> new BootMenuScreen(session, inventory, Component.empty()));
    }

    /* The system coming up behind its picture or printing its log, as far along as the entry says, the end by default. */
    @Nullable
    private static AbstractComputerScreen<?> boot(final CompoundTag data) {
        final PictureMachine machine = machineOf(data, true);
        if (machine == null) {
            return null;
        }
        final OsDef system = machine.installedOs();
        final int total = BootTiming.bootTicks(system.footprintMb(), 1, machine.installedEra(), false);
        SystemBootScreen.faceWith(BootLines.forMachine(machine, null), remaining(data, total), total, false,
                system.bootSplash(), SessionOpenings.identityOf(machine), DiskChecks.atBoot(machine));
        return face(machine.installedEra(), MonitorSessionMenu.Phase.SYSTEM_BOOT,
                (session, inventory) -> new SystemBootScreen(session, inventory, Component.empty()));
    }

    /* The system stopped by the cause named, on the page its system stops on. */
    @Nullable
    private static AbstractComputerScreen<?> crash(final CompoundTag data) {
        final PictureMachine machine = machineOf(data, true);
        if (machine == null) {
            return null;
        }
        final OsDef system = machine.installedOs();
        final CrashStyle style = CrashPages.styleFor(system.platform(), system.familyRank());
        if (style == null) {
            return null;
        }
        final CrashCause cause = causeOf(data.getString("cause"));
        final CrashPages.Moment moment = switch (cause) {
            case MEMORY -> CrashPages.Moment.memory(data.contains("program") ? data.getString("program") : "make",
                    PROGRAM_PID, List.of());
            case HARDWARE -> CrashPages.Moment.hardware("RAM");
            case INIT_KILLED -> CrashPages.Moment.initKilled("kill -9 1", KILL_SIGNAL);
            case THERMAL_TRIP, POWER_SUPPLY, UNSTABLE_POWER -> CrashPages.Moment.none();
        };
        final CrashPage page = CrashPages.of(style, system.platform(), cause, CrashPages.Facts.of(
                machine.customName(), system.displayName(),
                KernelNames.release(system.platform(), system.id().getPath()), "", "Integra",
                SystemProcesses.initName(system.platform(), system.packageManager()), UPTIME_TICKS,
                machine.ramTotalMb() * 1_048_576L, moment));
        CrashScreen.faceWith(new OpenCrashPayload(IHostAddress.NOWHERE, IHostAddress.NOWHERE, page, page.totalTicks(),
                page.holdsOnKey(), false), page.totalTicks());
        return face(machine.installedEra(), MonitorSessionMenu.Phase.SYSTEM_CRASH,
                (session, inventory) -> new CrashScreen(session, inventory, Component.empty()));
    }

    /* The system's installer standing at the page named, its disks those of a machine the system is not on yet. */
    @Nullable
    private static AbstractComputerScreen<?> installer(final CompoundTag data) {
        final PictureMachine machine = machineOf(data, false);
        if (machine == null) {
            return null;
        }
        final OsDef system = machine.installedOs();
        final InstallerStyle style = system.installerStyle();
        final int stage = stageOf(style, data.getString("page"));
        final InstallerFlow flow = InstallerFlow.restored(style, system.id().toString(), system.displayName(),
                system.footprintMb(), COPY_TICKS, Installers.disksOf(machine, style), List.of(), "", stage, 0,
                machine.customName(), "", -1);
        flow.setFacts(Installers.factsFor(machine, system));
        InstallerScreen.faceWith(OpenInstallerPayload.of(IHostAddress.NOWHERE, IHostAddress.NOWHERE, flow,
                COPY_TICKS - remaining(data, COPY_TICKS)), FirmwarePictures.stateFor(machine.installedEra()));
        return face(machine.installedEra(), MonitorSessionMenu.Phase.INSTALLER,
                (session, inventory) -> new InstallerScreen(session, inventory, Component.empty()));
    }

    /* The screen built offscreen, laid out round the glass, for the player at no machine at all. */
    @Nullable
    private static AbstractComputerScreen<?> face(final Era era, final MonitorSessionMenu.Phase phase,
                                                  final Screens make) {
        final Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return null;
        }
        final Inventory inventory = minecraft.player.getInventory();
        final MonitorSessionMenu session = new MonitorSessionMenu(0, inventory, IHostAddress.NOWHERE,
                IHostAddress.NOWHERE, era, phase);
        final Supplier<AbstractComputerScreen<?>> built = () -> make.build(session, inventory);
        return AbstractComputerScreen.face(built, MonitorGlass.BESIDE, MonitorGlass.ABOVE_AND_BELOW);
    }

    /* The example machine the data names, or null when it names no system the game has. */
    @Nullable
    private static PictureMachine machineOf(final CompoundTag data, final boolean installed) {
        final OsDef system = systemOf(data.getString("system"));
        if (system == null) {
            return null;
        }
        final List<OsDef> beside = new ArrayList<>();
        for (final Tag id : data.getList("beside", Tag.TAG_STRING)) {
            final OsDef other = systemOf(id.getAsString());
            if (other != null) {
                beside.add(other);
            }
        }
        return new PictureMachine(eraOf(data, system.minEra()), system, beside,
                data.contains("name") ? data.getString("name") : MACHINE_NAME, installed);
    }

    @Nullable
    private static OsDef systemOf(final String id) {
        final ResourceLocation parsed = ResourceLocation.tryParse(id);
        return parsed == null ? null : OsRegistry.getOs(parsed);
    }

    private static Era eraOf(final CompoundTag data, final Era otherwise) {
        final Era named = data.contains("era") ? HardwareEra.seriesNamed(data.getString("era")) : null;
        return named == null ? otherwise : named;
    }

    /* The ticks left of a screen that takes {@code total}, at the share of it the entry names, the end by default. */
    private static int remaining(final CompoundTag data, final int total) {
        final int at = data.contains("at") ? Math.clamp(data.getInt("at"), 0, ALL) : ALL;
        return Math.max(1, total - total * at / ALL);
    }

    private static CrashCause causeOf(final String word) {
        return switch (word) {
            case "hardware" -> CrashCause.HARDWARE;
            case "init_killed" -> CrashCause.INIT_KILLED;
            case "thermal_trip" -> CrashCause.THERMAL_TRIP;
            case "power_supply" -> CrashCause.POWER_SUPPLY;
            case "unstable_power" -> CrashCause.UNSTABLE_POWER;
            default -> CrashCause.MEMORY;
        };
    }

    /* The stage of the installer showing the page named, its first when the installer has no such page. */
    private static int stageOf(final InstallerStyle style, final String page) {
        final List<InstallerStyle.Stage> stages = style.stages();
        for (int at = 0; at < stages.size(); at++) {
            if (wordOf(stages.get(at).page()).equals(page)) {
                return at;
            }
        }
        return 0;
    }

    /* A page as an entry names it. */
    private static String wordOf(final InstallerPage page) {
        return switch (page) {
            case WELCOME -> "welcome";
            case READ_ME -> "read_me";
            case LICENSE -> "license";
            case INSERT -> "insert";
            case HUB -> "hub";
            case DISK -> "disk";
            case ALONGSIDE -> "alongside";
            case FORMAT -> "format";
            case POOL -> "pool";
            case SETTINGS -> "settings";
            case NAME -> "name";
            case COMPONENTS -> "components";
            case MIRROR -> "mirror";
            case SERVICES -> "services";
            case DESKTOP -> "desktop";
            case COPY -> "copy";
            case DONE -> "done";
        };
    }

    /** Builds a session's screen for its menu and the player's inventory. */
    @FunctionalInterface
    private interface Screens {
        AbstractComputerScreen<?> build(MonitorSessionMenu session, Inventory inventory);
    }
}
