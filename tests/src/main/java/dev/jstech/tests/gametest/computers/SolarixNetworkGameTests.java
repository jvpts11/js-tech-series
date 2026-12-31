/*
 * SPDX-License-Identifier: LGPL-3.0-only
 *
 * Copyright (C) 2026 jvpts11
 *
 * This file is part of J's Tech Series.
 */
package dev.jstech.tests.gametest.computers;

import dev.jstech.computers.ComputingModule;
import dev.jstech.computers.HardwareItems;
import dev.jstech.computers.HouseParts;
import dev.jstech.computers.JsComputers;
import dev.jstech.computers.blockentity.ComputerHardwareLayout;
import dev.jstech.computers.blockentity.PersonalComputerBlockEntity;
import dev.jstech.computers.blockentity.ServerRackBlockEntity;
import dev.jstech.computers.hardware.CpuSpec;
import dev.jstech.computers.host.IHostAddress;
import dev.jstech.computers.internet.NetworkHosts;
import dev.jstech.computers.machine.RemoteComputerService;
import dev.jstech.computers.operation.payload.FirmwareStatePayload;
import dev.jstech.computers.operation.payload.firmware.FirmwarePayloads;
import dev.jstech.computers.operation.payload.firmware.NetworkBoot;
import dev.jstech.computers.os.IOsHost;
import dev.jstech.computers.os.OsDef;
import dev.jstech.computers.os.OsRegistry;
import dev.jstech.computers.os.ProgramSpec;
import dev.jstech.computers.os.install.JumpStart;
import dev.jstech.computers.os.virt.GuestKey;
import dev.jstech.computers.os.virt.Zones;
import dev.jstech.computers.program.Programs;
import dev.jstech.computers.program.ServerCliComputer;
import dev.jstech.computers.program.cli.SshTerminal;
import dev.jstech.core.text.GameText;
import dev.jstech.tests.JsTests;
import dev.jstech.tests.testkit.TestCables;
import dev.jstech.tests.testkit.computers.TestShell;
import dev.jstech.tests.testkit.computers.TestWorldBuilder;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.ItemStackHandler;

/**
 * What Solarix machines do for each other on a network: one installs its system on the others with JumpStart, down to
 * a Vintage SPARKstation whose firmware boots from the network as no other of its age does; and one shares a folder
 * over NFS, with its paths written as a Unix writes them.
 */
@GameTestHolder(JsTests.MODID)
@PrefixGameTestTemplate(false)
public final class SolarixNetworkGameTests {

    private static final String ARENA = "empty";
    private static final int SETTLE = 10;
    private static final String SERVER = "sun-main";
    private static final String ZONE = "web";
    private static final BlockPos SERVER_AT = new BlockPos(5, 2, 2);
    private static final BlockPos CLIENT_AT = new BlockPos(5, 2, 3);
    private static final ResourceLocation SOLARIX_2 = id("solarix_2");
    private static final ResourceLocation SOLARIX_10 = id("solarix_10");

    private SolarixNetworkGameTests() {
    }

    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void jumpStart_installsAVintageSunFromItsOwnFirmware(final GameTestHelper helper) {
        final PersonalComputerBlockEntity server = server(helper, SOLARIX_2);
        final PersonalComputerBlockEntity sun = sparkstation(helper);
        sun.setCustomName("Sparky");
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    helper.assertTrue(networkEntry(helper, sun).equals("no JumpStart server"),
                            "the SPARKstation's firmware offers the network, and says no server names it yet: "
                                    + networkEntry(helper, sun));
                    helper.assertTrue(NetworkBoot.boot(helper.getLevel(), sun, JumpStart.OFFER_PREFIX) != null,
                            "so booting from it gets no answer");
                    TestShell.shell(helper, server, "setup_install_server /export/install");
                    // With no system its hostname is an automatic one nobody sees: it is known by its given name.
                    TestShell.shell(helper, server, "add_install_client sparky sun4m");
                    helper.assertTrue(networkEntry(helper, sun).equals("JumpStart on " + SERVER),
                            "once it is named, its firmware names the server: " + networkEntry(helper, sun));
                    helper.assertTrue(NetworkBoot.boot(helper.getLevel(), sun, JumpStart.OFFER_PREFIX) == null,
                            "and boots the install from it");
                    helper.assertTrue(sun.installer() != null && sun.installer().handsOff(),
                            "which goes on with nobody at the keyboard");
                    helper.assertTrue(JumpStart.clientNamed(new RemoteComputerService(server, helper.getLevel())
                            .computers(), "Sparky").flatMap(NetworkHosts.Host::osHost).filter(sun::equals).isPresent(),
                            "the server's own list of installs finds it by that name");
                })
                .thenSucceed();
    }

    /** No Vintage board but Sun's boots from the network, so any other's firmware says nothing of it. */
    @GameTest(template = ARENA)
    public static void networkBoot_isOnNoOtherVintageFirmware(final GameTestHelper helper) {
        helper.setBlock(SERVER_AT, ComputingModule.VINTAGE_PERSONAL_COMPUTER.get());
        final PersonalComputerBlockEntity pc = helper.getBlockEntity(SERVER_AT);
        helper.assertTrue(networkEntry(helper, pc).isEmpty(),
                "a Vintage PC's firmware lists no network boot: " + networkEntry(helper, pc));
        helper.succeed();
    }

    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void nfs_writesItsPathsAsAUnixDoes(final GameTestHelper helper) {
        final PersonalComputerBlockEntity server = server(helper, SOLARIX_10);
        final PersonalComputerBlockEntity client = machine(helper, CLIENT_AT, SOLARIX_10);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    TestShell.shell(helper, server, "mkdir /export/home/pub");
                    TestShell.shell(helper, server, "share -F nfs -o rw /export/home/pub");
                    final List<String> shared = TestShell.shell(helper, server, "share");
                    helper.assertTrue(TestShell.says(shared, " /export/home/pub "),
                            "share lists the folder: " + shared);
                    final List<String> offered = TestShell.shell(helper, client, "dfshares " + SERVER);
                    helper.assertTrue(TestShell.says(offered, SERVER + ":/export/home/pub"),
                            "dfshares lists it from another machine: " + offered);
                    TestShell.shell(helper, client, "ls /net/" + SERVER + "/pub");
                    final List<String> mounted = TestShell.shell(helper, server, "showmount -a");
                    helper.assertTrue(TestShell.says(mounted, client.hostname() + ":/export/home/pub"),
                            "and showmount says who has it mounted: " + mounted);
                })
                .thenSucceed();
    }

    /** The far machine answers the ssh that reached it, so the next prompt is already its own. */
    @GameTest(template = ARENA, timeoutTicks = 400)
    public static void ssh_leavesTheFarMachinesPromptAtOnce(final GameTestHelper helper) {
        final PersonalComputerBlockEntity server = server(helper, SOLARIX_10);
        final PersonalComputerBlockEntity client = machine(helper, CLIENT_AT, SOLARIX_10);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final ServerCliComputer local = new ServerCliComputer(client, helper.getLevel());
                    final String own = SshTerminal.standing(client, helper.getLevel(), local).text();
                    helper.assertTrue(own.contains(client.hostname()) && !own.contains(SERVER),
                            "the prompt is the machine's own: " + own);
                    helper.assertTrue(local.sshConnect(SERVER).ok(), "ssh connects");
                    final String far = SshTerminal.standing(client, helper.getLevel(), local).text();
                    helper.assertTrue(far.contains(SERVER) && !far.contains(client.hostname()),
                            "and the far machine's from the first line on: " + far);
                    helper.assertTrue(server.isRunning(), "which is the server");
                })
                .thenSucceed();
    }

    @GameTest(template = ARENA)
    public static void df_showsTheFileSystemOfThePathAsked(final GameTestHelper helper) {
        final PersonalComputerBlockEntity machine = machine(helper, SERVER_AT, SOLARIX_10);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final List<String> all = TestShell.shell(helper, machine, "df -h");
                    final List<String> one = TestShell.shell(helper, machine, "df -h /etc");
                    helper.assertTrue(one.size() == 2 && all.containsAll(one),
                            "a path shows the one file system it is in: " + one + " of " + all);
                    final List<String> none = TestShell.shell(helper, machine, "df -h /nowhere");
                    helper.assertTrue(TestShell.says(none, "/nowhere") && !TestShell.says(none, "%"),
                            "and one that is not there is said, with none shown: " + none);
                })
                .thenSucceed();
    }

    /** A program is on a Solarix from the version that brought it, and not on the ones before. */
    @GameTest(template = ARENA)
    public static void programs_comeWithTheVersionThatBroughtThem(final GameTestHelper helper) {
        final ProgramSpec sunRay = OsRegistry.getProgram(id("sun_ray_admin"));
        final OsDef older = OsRegistry.getOs(SOLARIX_2);
        final OsDef newer = OsRegistry.getOs(SOLARIX_10);
        helper.assertTrue(!OsRegistry.comesWith(older, sunRay) && OsRegistry.comesWith(newer, sunRay),
                "Solarix 10 has the Sun Ray administration, and Solarix 2, from before it, has none");
        helper.assertValueEqual(GameText.resolve(OsRegistry.oldestFor(sunRay)),
                OsRegistry.getOs(id("solarix_8")).displayName(),
                "the system a message asks for, of the program's own family");
        final PersonalComputerBlockEntity machine = machine(helper, SERVER_AT, SOLARIX_10);
        helper.assertTrue(Programs.shippedWith(machine).contains(sunRay), "a machine with a desktop lists it");
        machine.console().uninstall(id("gnome").toString());
        helper.assertTrue(machine.installedDesktopId() == null && !Programs.shippedWith(machine).contains(sunRay),
                "and one with none lists nothing that needs one: " + Programs.shippedWith(machine));
        helper.succeed();
    }

    /**
     * A server in a rack is the computer a desk one is: its system comes with its desktop, it counts every core of its
     * processors, and a zone in it goes by the zone's own name.
     */
    @GameTest(template = ARENA)
    public static void rackServer_isTheComputerADeskOneIs(final GameTestHelper helper) {
        final ServerRackBlockEntity rack = TestWorldBuilder.forGameTest(helper).placeSeededRack(CLIENT_AT);
        TestWorldBuilder.takeSystem(rack, 0);
        helper.startSequence()
                .thenExecuteAfter(SETTLE, () -> {
                    final IOsHost server = rack.unitHost(0);
                    helper.assertTrue(server.installOs(SOLARIX_10), "Solarix 10 goes on the server");
                    helper.assertValueEqual(server.installedDesktopId(), id("gnome"), "the desktop it came with");
                    final int cores = server.currentBuild().cpus().stream().mapToInt(CpuSpec::cores).sum();
                    helper.assertTrue(cores > 1 && server.cpuCores() == cores, "it works with every core it has: "
                            + server.cpuCores() + " of " + cores);
                    for (final Zones.Verb verb : List.of(Zones.Verb.CREATE, Zones.Verb.INSTALL, Zones.Verb.BOOT)) {
                        helper.assertTrue(Zones.act(server, verb, ZONE, 0, -1).ok(), verb + " " + ZONE);
                    }
                    final GuestKey zone = GuestKey.zone(Zones.find(Zones.of(server), ZONE).number());
                    helper.assertValueEqual(rack.asUnit(0, () -> rack.asGuest(zone, rack::hostname)), ZONE,
                            "the hostname inside the zone");
                    helper.assertFalse(rack.asUnit(0, rack::hostname).equals(ZONE), "and the server keeps its own");
                    final List<String> pool = rack.asUnit(0, () -> TestShell.shell(helper, rack, "zpool status"));
                    helper.assertTrue(TestShell.says(pool, "c0t0d0s") && !TestShell.says(pool, "ada"),
                            "its pool names its disk as Solarix does: " + pool);
                })
                .thenSucceed();
    }

    /* The words of the firmware's network boot entry, or nothing when it lists none. */
    private static String networkEntry(final GameTestHelper helper, final PersonalComputerBlockEntity pc) {
        final FirmwareStatePayload.Entry entry = FirmwarePayloads.buildFirmwareState(helper.getLevel(), pc,
                IHostAddress.of(pc.getBlockPos())).network();
        return entry == null ? "" : GameText.resolve(entry.label());
    }

    /*
     * A network with a Mainframe at its head and a computer running that system, named as the server the tests ask, on
     * the Vintage's coax, which a machine of any era takes.
     */
    private static PersonalComputerBlockEntity server(final GameTestHelper helper, final ResourceLocation system) {
        TestWorldBuilder.forGameTest(helper).placeRunningMainframe(new BlockPos(1, 2, 2));
        TestCables.lay(helper, new BlockPos(2, 2, 2), ComputingModule.THICK_COAX_CABLE);
        helper.setBlock(new BlockPos(3, 2, 2), ComputingModule.VINTAGE_ROUTER.get());
        TestCables.lay(helper, new BlockPos(4, 2, 2), ComputingModule.THIN_COAX_CABLE);
        TestCables.lay(helper, new BlockPos(4, 2, 3), ComputingModule.THIN_COAX_CABLE);
        final PersonalComputerBlockEntity server = machine(helper, SERVER_AT, system);
        server.console().setChosenHostname(SERVER);
        return server;
    }

    private static PersonalComputerBlockEntity machine(final GameTestHelper helper, final BlockPos at,
                                                       final ResourceLocation system) {
        return TestWorldBuilder.forGameTest(helper).placeRunningPersonalComputer(at, system);
    }

    /* A SPARKstation 20 beside the server, whole and on, with an empty disk. */
    private static PersonalComputerBlockEntity sparkstation(final GameTestHelper helper) {
        final Block block = ComputingModule.SUN_SPARKSTATION_20.get();
        helper.setBlock(CLIENT_AT, block);
        TestWorldBuilder.forGameTest(helper).faceRearTowardCable(CLIENT_AT);
        final PersonalComputerBlockEntity sun = helper.getBlockEntity(CLIENT_AT);
        final ComputerHardwareLayout layout = sun.hardwareLayout();
        final ItemStackHandler hardware = sun.getHardware();
        hardware.setStackInSlot(layout.motherboardSlot(), new ItemStack(HouseParts.SUN_BOARD_MBUS.get()));
        hardware.setStackInSlot(layout.cpuSlot(0), new ItemStack(HouseParts.CPU_SUN_SUPERSPARK_II_85.get()));
        for (int i = 0; i < layout.ramCount(); i++) {
            hardware.setStackInSlot(layout.ramSlot(i), new ItemStack(HardwareItems.RAM_SIMM_16.get()));
        }
        hardware.setStackInSlot(layout.pcieStart(), new ItemStack(HouseParts.GPU_SUN_TURBOGX.get()));
        hardware.setStackInSlot(layout.psuSlot(), new ItemStack(HardwareItems.PSU_500B.get()));
        hardware.setStackInSlot(layout.diskStart(), new ItemStack(HardwareItems.DISK_TRENCH_200M.get()));
        sun.togglePower();
        return sun;
    }

    private static ResourceLocation id(final String path) {
        return ResourceLocation.fromNamespaceAndPath(JsComputers.MODID, path);
    }
}
